package com.fittrack.app.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.*
import com.fittrack.app.FitTrackApplication
import com.fittrack.app.models.*
import com.fittrack.app.repository.FitTrackRepository
import com.fittrack.app.service.TrackingService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.time.LocalDate

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FitTrackApplication
    private val repository: FitTrackRepository = app.repository

    // ── Live tracking state from service ─────────────────────────────────────
    val liveState: StateFlow<LiveTrackingState> = TrackingService.liveState

    // ── Today ─────────────────────────────────────────────────────────────────
    val todaySteps: StateFlow<Int> = repository.getTodayStepsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todaySummary: StateFlow<DailySummary?> = flow {
        while (true) {
            emit(repository.getTodaySummary())
            delay(30_000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ── Weekly data ───────────────────────────────────────────────────────────
    val recentDailySummaries: StateFlow<List<DailySummary>> =
        repository.getRecentDailySummaries(7)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyAggregate = repository.getWeeklyAggregate()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ── Hourly chart data ─────────────────────────────────────────────────────
    val hourlySteps: StateFlow<List<HourlySteps>> =
        repository.getHourlySteps(LocalDate.now().toEpochDay())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── All sessions ─────────────────────────────────────────────────────────
    val allSessions: StateFlow<List<StepSession>> =
        repository.getAllSessions()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSessions: StateFlow<List<StepSession>> =
        repository.getRecentSessions(7)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── User profile ──────────────────────────────────────────────────────────
    val userProfile: StateFlow<UserProfile> =
        repository.getUserProfile()
            .filterNotNull()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    // ── Achievements ──────────────────────────────────────────────────────────
    val goalAchievedCount: StateFlow<Int> =
        repository.getGoalAchievedCount()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bestDaySteps: StateFlow<Int?> =
        repository.getBestDay()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val averageSteps: StateFlow<Float?> =
        repository.getAverageSteps()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ── UI state ──────────────────────────────────────────────────────────────
    private val _selectedTab = MutableStateFlow(Tab.DASHBOARD)
    val selectedTab: StateFlow<Tab> = _selectedTab.asStateFlow()

    private val _permissionsGranted = MutableStateFlow(false)
    val permissionsGranted: StateFlow<Boolean> = _permissionsGranted.asStateFlow()

    private val _showPermissionRationale = MutableStateFlow(false)
    val showPermissionRationale: StateFlow<Boolean> = _showPermissionRationale.asStateFlow()

    private val _selectedActivityType = MutableStateFlow(ActivityType.WALKING)
    val selectedActivityType: StateFlow<ActivityType> = _selectedActivityType.asStateFlow()

    // ─────────────────────────────────────────────────────────────────────────
    // Actions
    // ─────────────────────────────────────────────────────────────────────────

    fun startTracking() {
        val intent = Intent(app, TrackingService::class.java).apply {
            action = TrackingService.ACTION_START
            putExtra(TrackingService.EXTRA_ACTIVITY, _selectedActivityType.value.name)
        }
        app.startForegroundService(intent)
    }

    fun pauseTracking() {
        val intent = Intent(app, TrackingService::class.java)
            .setAction(TrackingService.ACTION_PAUSE)
        app.startService(intent)
    }

    fun resumeTracking() {
        val intent = Intent(app, TrackingService::class.java)
            .setAction(TrackingService.ACTION_RESUME)
        app.startService(intent)
    }

    fun stopTracking() {
        val intent = Intent(app, TrackingService::class.java)
            .setAction(TrackingService.ACTION_STOP)
        app.startService(intent)
    }

    fun selectTab(tab: Tab) { _selectedTab.value = tab }

    fun setActivityType(type: ActivityType) { _selectedActivityType.value = type }

    fun setPermissionsGranted(granted: Boolean) { _permissionsGranted.value = granted }

    fun setShowPermissionRationale(show: Boolean) { _showPermissionRationale.value = show }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch { repository.saveUserProfile(profile) }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch { repository.deleteSession(id) }
    }

    // ── Computed helpers ──────────────────────────────────────────────────────

    fun formatPace(secPerKm: Int): String {
        if (secPerKm <= 0) return "--:--"
        val mins = secPerKm / 60
        val secs = secPerKm % 60
        return "$mins:${secs.toString().padStart(2, '0')}"
    }

    fun formatDistance(meters: Float): String {
        return if (meters < 1000f) "${meters.toInt()}m"
        else String.format("%.2f km", meters / 1000f)
    }

    fun formatDuration(startMs: Long): String {
        if (startMs == 0L) return "00:00"
        val elapsed = (System.currentTimeMillis() - startMs) / 1000L
        val h = elapsed / 3600
        val m = (elapsed % 3600) / 60
        val s = elapsed % 60
        return if (h > 0) "${h}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
        else "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    }

    fun getHeartRateZoneColor(bpm: Int): Long {
        return HeartRateZone.fromBpm(bpm).color
    }

    // ── Weekly chart data (for BarChart) ──────────────────────────────────────
    val weeklyChartData: StateFlow<List<WeeklyChartEntry>> = recentDailySummaries.map { summaries ->
        val today = LocalDate.now()
        (0..6).map { daysBack ->
            val date = today.minusDays(daysBack.toLong())
            val summary = summaries.find {
                it.year == date.year && it.month == date.monthValue && it.day == date.dayOfMonth
            }
            WeeklyChartEntry(
                dayLabel    = date.dayOfWeek.name.take(3),
                steps       = summary?.totalSteps ?: 0,
                calories    = summary?.totalCaloriesBurned ?: 0f,
                distanceKm  = (summary?.totalDistanceMeters ?: 0f) / 1000f,
                activeMin   = summary?.totalActiveMinutes ?: 0,
                goalAchieved = summary?.goalAchieved ?: false
            )
        }.reversed()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

data class WeeklyChartEntry(
    val dayLabel: String,
    val steps: Int,
    val calories: Float,
    val distanceKm: Float,
    val activeMin: Int,
    val goalAchieved: Boolean
)

enum class Tab { DASHBOARD, STATS, HISTORY, PROFILE }

class MainViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java))
            return MainViewModel(application) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
