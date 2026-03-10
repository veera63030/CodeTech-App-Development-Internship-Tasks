package com.fittrack.app.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.hardware.*
import android.location.*
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.fittrack.app.R
import com.fittrack.app.models.*
import com.fittrack.app.repository.FitTrackRepository
import com.fittrack.app.ui.MainActivity
import com.fittrack.app.utils.CalorieCalculator
import com.google.android.gms.location.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar                          // FIX #13: explicit Calendar import
import java.util.concurrent.TimeUnit               // FIX #12: explicit TimeUnit import
import kotlin.math.sqrt
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.Priority

class TrackingService : LifecycleService() {

    companion object {
        private const val TAG = "TrackingService"
        const val ACTION_START   = "com.fittrack.ACTION_START"
        const val ACTION_PAUSE   = "com.fittrack.ACTION_PAUSE"
        const val ACTION_RESUME  = "com.fittrack.ACTION_RESUME"
        const val ACTION_STOP    = "com.fittrack.ACTION_STOP"
        const val EXTRA_ACTIVITY = "extra_activity_type"

        const val NOTIF_CHANNEL_ID = "fittrack_tracking"
        const val NOTIF_ID         = 101

        private val _liveState = MutableStateFlow(LiveTrackingState())
        val liveState: StateFlow<LiveTrackingState> = _liveState.asStateFlow()
    }

    private lateinit var repository: FitTrackRepository
    private lateinit var sensorManager: SensorManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var notifManager: NotificationManager

    private var stepCounterSensor: Sensor?   = null
    private var stepDetectorSensor: Sensor?  = null
    private var heartRateSensor: Sensor?     = null
    private var accelerometerSensor: Sensor? = null

    private var currentSessionId: Long    = -1L
    private var currentSession: StepSession? = null
    private var isTracking = false
    private var isPaused   = false

    private var stepCounterBaseline = -1
    private var sessionStepCount    = 0
    private var lastStepTimestampNs = 0L
    private val stepTimestamps      = ArrayDeque<Long>(10)

    private var latestHrBpm   = 0
    private var hrSampleCount = 0
    private var hrSampleSum   = 0

    private var lastLocation:   Location? = null
    private var totalDistanceM            = 0f
    private var sessionStartMs            = 0L

    private var lastAccelTimestamp  = 0L
    private var accelMagnitudePrev  = 0f
    private val accelStepThreshold  = 12f
    private val accelStepCooldownMs = 300L

    private val binder = LocalBinder()
    inner class LocalBinder : Binder() {
        fun getService() = this@TrackingService
    }
    override fun onBind(intent: Intent): IBinder {
        super.onBind(intent)
        return binder
    }

    override fun onCreate() {
        super.onCreate()
        repository          = (application as com.fittrack.app.FitTrackApplication).repository
        sensorManager       = getSystemService(SENSOR_SERVICE) as SensorManager
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        notifManager        = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        createNotificationChannel()
        initSensors()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        when (intent?.action) {
            ACTION_START  -> {
                val actType = intent.getStringExtra(EXTRA_ACTIVITY)
                    ?.let { ActivityType.valueOf(it) } ?: ActivityType.WALKING
                startTracking(actType)
            }
            ACTION_PAUSE  -> pauseTracking()
            ACTION_RESUME -> resumeTracking()
            ACTION_STOP   -> stopTracking()
        }
        return START_STICKY
    }

    private fun initSensors() {
        stepCounterSensor   = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        stepDetectorSensor  = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        heartRateSensor     = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)
        accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        _liveState.value = _liveState.value.copy(
            sensorAvailable = SensorAvailability(
                stepCounter   = stepCounterSensor  != null,
                stepDetector  = stepDetectorSensor != null,
                heartRate     = heartRateSensor    != null,
                accelerometer = accelerometerSensor != null,
                gps           = true
            )
        )
    }

    private fun startTracking(activityType: ActivityType) {
        if (isTracking) return
        isTracking      = true
        isPaused        = false
        sessionStartMs  = System.currentTimeMillis()
        stepCounterBaseline = -1
        sessionStepCount    = 0
        totalDistanceM      = 0f

        lifecycleScope.launch {
            currentSessionId = repository.startSession(activityType)
            currentSession   = repository.getActiveSession()
        }

        registerSensorListeners()
        startLocationUpdates()
        startForeground(NOTIF_ID, buildNotification(0, 0f))

        _liveState.value = _liveState.value.copy(
            isTracking     = true,
            sessionStartMs = sessionStartMs
        )

        lifecycleScope.launch {
            while (isTracking && !isPaused) {
                delay(10_000L)
                persistLiveState()
                updateNotification()
            }
        }
    }

    private fun pauseTracking() {
        if (!isTracking || isPaused) return
        isPaused = true
        unregisterSensorListeners()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        _liveState.value = _liveState.value.copy(isTracking = false)
    }

    private fun resumeTracking() {
        if (!isTracking || !isPaused) return
        isPaused = false
        registerSensorListeners()
        startLocationUpdates()
        _liveState.value = _liveState.value.copy(isTracking = true)
    }

    private fun stopTracking() {
        isTracking = false
        isPaused   = false
        unregisterSensorListeners()
        fusedLocationClient.removeLocationUpdates(locationCallback)

        lifecycleScope.launch {
            currentSession?.let { session ->
                val (avgHr, peakHr) = repository.getSessionHrStats(currentSessionId)
                val completed = session.copy(
                    steps          = sessionStepCount,
                    distanceMeters = totalDistanceM,
                    caloriesBurned = calculateCalories(sessionStepCount),
                    avgHeartRate   = avgHr?.toInt() ?: 0,
                    peakHeartRate  = peakHr ?: 0,
                    avgCadence     = _liveState.value.cadence,
                    activeMinutes  = ((System.currentTimeMillis() - sessionStartMs) / 60_000L).toInt()
                )
                repository.completeSession(completed)
            }
            _liveState.value = LiveTrackingState()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    // ── Sensor Listener ───────────────────────────────────────────────────────
    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            when (event.sensor.type) {
                Sensor.TYPE_STEP_COUNTER  -> handleStepCounter(event)
                Sensor.TYPE_STEP_DETECTOR -> handleStepDetector(event)
                Sensor.TYPE_HEART_RATE    -> handleHeartRate(event)
                Sensor.TYPE_ACCELEROMETER -> handleAccelerometer(event)
            }
        }
        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
            Log.d(TAG, "Sensor accuracy: ${sensor.name} = $accuracy")
        }
    }

    private fun registerSensorListeners() {
        // FIX #11: registerListener 3-arg form; removed invalid SENSOR_STATUS_ACCURACY_HIGH flag
        stepCounterSensor?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        stepDetectorSensor?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_FASTEST)
        } ?: run {
            // Fallback: accelerometer-based detection if no hardware step detector
            if (stepCounterSensor == null) {
                accelerometerSensor?.let {
                    sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_GAME)
                }
            }
        }
        heartRateSensor?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    private fun unregisterSensorListeners() {
        sensorManager.unregisterListener(sensorListener)
    }

    private fun handleStepCounter(event: SensorEvent) {
        val totalSteps = event.values[0].toInt()
        if (stepCounterBaseline < 0) {
            stepCounterBaseline = totalSteps
        }
        sessionStepCount = totalSteps - stepCounterBaseline

        val distance   = sessionStepCount * cachedStrideLength
        val calories   = calculateCalories(sessionStepCount)
        val elapsedMin = (System.currentTimeMillis() - sessionStartMs) / 60_000f

        _liveState.value = _liveState.value.copy(
            sessionSteps   = sessionStepCount,
            distanceMeters = distance,
            caloriesBurned = calories,
            paceSecPerKm   = if (distance > 0f)
                ((elapsedMin * 60f) / (distance / 1000f)).toInt()
            else 0
        )
    }

    private fun handleStepDetector(event: SensorEvent) {
        val now = event.timestamp
        stepTimestamps.addLast(now)
        if (stepTimestamps.size > 8) stepTimestamps.removeFirst()

        if (stepTimestamps.size >= 2) {
            val windowNs       = stepTimestamps.last() - stepTimestamps.first()
            val stepsInWindow  = stepTimestamps.size - 1
            if (windowNs > 0) {
                // FIX #12: TimeUnit.MINUTES.toNanos is available via explicit import
                val cadenceSpm = (stepsInWindow * TimeUnit.MINUTES.toNanos(1) / windowNs).toInt()
                _liveState.value = _liveState.value.copy(cadence = cadenceSpm.coerceIn(0, 250))
            }
        }
    }

    private fun handleHeartRate(event: SensorEvent) {
        if (event.accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE) return
        val bpm = event.values[0].toInt()
        if (bpm in 30..250) {
            latestHrBpm   = bpm
            hrSampleSum  += bpm
            hrSampleCount++
            _liveState.value = _liveState.value.copy(heartRate = bpm)
            lifecycleScope.launch {
                if (currentSessionId >= 0) repository.insertHeartRateSample(currentSessionId, bpm)
            }
        }
    }

    private fun handleAccelerometer(event: SensorEvent) {
        if (stepCounterSensor != null) return  // only used as fallback

        val x = event.values[0]; val y = event.values[1]; val z = event.values[2]
        val magnitude = sqrt(x * x + y * y + z * z)
        val delta     = magnitude - accelMagnitudePrev
        accelMagnitudePrev = magnitude

        val now = System.currentTimeMillis()
        if (delta > accelStepThreshold && (now - lastAccelTimestamp) > accelStepCooldownMs) {
            lastAccelTimestamp = now
            sessionStepCount++
            val distance = sessionStepCount * cachedStrideLength
            _liveState.value = _liveState.value.copy(
                sessionSteps   = sessionStepCount,
                distanceMeters = distance,
                caloriesBurned = calculateCalories(sessionStepCount)
            )
        }
    }

    // ── Location ──────────────────────────────────────────────────────────────
    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { loc ->
                lastLocation?.let { prev ->
                    val dist = prev.distanceTo(loc)
                    if (dist > 1f) totalDistanceM += dist
                }
                lastLocation = loc
                _liveState.value = _liveState.value.copy(distanceMeters = totalDistanceM)
            }
        }
    }

    @Suppress("MissingPermission")
    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000L)
            .setMinUpdateDistanceMeters(5f)
            .setWaitForAccurateLocation(false)
            .build()
        try {
            fusedLocationClient.requestLocationUpdates(request, locationCallback, mainLooper)
        } catch (e: SecurityException) {
            Log.w(TAG, "Location permission not granted: ${e.message}")
        }
    }

    private var cachedStrideLength = 0.762f

    private fun calculateCalories(steps: Int): Float {
        val met      = currentSession?.activityType?.metValue ?: 3.5f
        val weightKg = 70f
        return CalorieCalculator.calculate(steps, met, weightKg)
    }

    private suspend fun persistLiveState() {
        currentSession?.let { session ->
            val state = _liveState.value
            repository.updateSession(
                session.copy(
                    steps          = state.sessionSteps,
                    distanceMeters = state.distanceMeters,
                    caloriesBurned = state.caloriesBurned,
                    avgCadence     = state.cadence
                )
            )
        }
    }

    // ── Notification ──────────────────────────────────────────────────────────
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            NOTIF_CHANNEL_ID,
            "FitTrack Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description  = "Live step tracking notification"
            setShowBadge(false)
        }
        notifManager.createNotificationChannel(channel)
    }

    private fun buildNotification(steps: Int, calories: Float): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val pauseIntent = PendingIntent.getService(
            this, 1,
            Intent(this, TrackingService::class.java).setAction(ACTION_PAUSE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 2,
            Intent(this, TrackingService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_footprint)
            .setContentTitle("FitTrack — Tracking Active")
            .setContentText("$steps steps · ${String.format("%.0f", calories)} kcal")
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.ic_pause, "Pause", pauseIntent)
            .addAction(R.drawable.ic_stop,  "Stop",  stopIntent)
            .setOngoing(true)
            .setSilent(true)
            .setCategory(Notification.CATEGORY_WORKOUT)
            .build()
    }

    private fun updateNotification() {
        val state = _liveState.value
        notifManager.notify(NOTIF_ID, buildNotification(state.sessionSteps, state.caloriesBurned))
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterSensorListeners()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Boot Receiver
// ─────────────────────────────────────────────────────────────────────────────
class BootReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            MidnightResetReceiver.schedule(context)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Midnight Reset Receiver
// ─────────────────────────────────────────────────────────────────────────────
class MidnightResetReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        schedule(context)
    }

    companion object {
        fun schedule(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = PendingIntent.getBroadcast(
                context, 0,
                Intent("com.fittrack.ACTION_MIDNIGHT_RESET"),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            // FIX #13: Calendar is now explicitly imported above
            val midnight = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE,      0)
                set(Calendar.SECOND,      0)
                set(Calendar.MILLISECOND, 100)
            }
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                midnight.timeInMillis,
                pendingIntent
            )
        }
    }
}
