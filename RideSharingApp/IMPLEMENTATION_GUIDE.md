# REMAINING IMPLEMENTATION FILES - COMPLETE GUIDE

This document contains all remaining essential code files needed to complete the Ride Sharing App. Copy each section to its respective file path.

## 1. LOCATION TRACKING SERVICE
**Path:** `app/src/main/java/com/ridesharing/app/service/LocationTrackingService.kt`

```kotlin
package com.ridesharing.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import com.ridesharing.app.R
import com.ridesharing.app.RideSharingApplication
import com.ridesharing.app.data.repository.DriverRepository
import com.ridesharing.app.utils.AppUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LocationTrackingService : Service() {
    
    @Inject
    lateinit var driverRepository: DriverRepository
    
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var driverId: String? = null
    private var lastLocation: Location? = null
    
    companion object {
        const val EXTRA_DRIVER_ID = "driver_id"
        private const val NOTIFICATION_ID = 12345
        private const val LOCATION_UPDATE_INTERVAL = 5000L // 5 seconds
        private const val FASTEST_LOCATION_UPDATE_INTERVAL = 2000L // 2 seconds
    }
    
    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    onLocationUpdate(location)
                }
            }
        }
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        driverId = intent?.getStringExtra(EXTRA_DRIVER_ID)
        
        if (driverId == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        
        startForeground(NOTIFICATION_ID, createNotification())
        startLocationUpdates()
        
        return START_STICKY
    }
    
    private fun startLocationUpdates() {
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_UPDATE_INTERVAL
        ).apply {
            setMinUpdateIntervalMillis(FASTEST_LOCATION_UPDATE_INTERVAL)
            setMaxUpdateDelayMillis(LOCATION_UPDATE_INTERVAL)
        }.build()
        
        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
    
    private fun onLocationUpdate(location: Location) {
        val currentDriverId = driverId ?: return
        
        // Calculate bearing if we have a previous location
        val bearing = lastLocation?.let { prev ->
            AppUtils.calculateBearing(
                LatLng(prev.latitude, prev.longitude),
                LatLng(location.latitude, location.longitude)
            )
        } ?: location.bearing
        
        // Update location in Firebase
        serviceScope.launch {
            driverRepository.updateDriverLocation(
                currentDriverId,
                LatLng(location.latitude, location.longitude),
                bearing
            )
        }
        
        lastLocation = location
    }
    
    private fun createNotification(): Notification {
        val notificationIntent = packageManager.getLaunchIntentForPackage(packageName)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        return NotificationCompat.Builder(this, RideSharingApplication.CHANNEL_ID_LOCATION)
            .setContentTitle("You're online")
            .setContentText("Location tracking is active")
            .setSmallIcon(R.drawable.ic_location)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}
```

## 2. FCM SERVICE
**Path:** `app/src/main/java/com/ridesharing/app/service/FCMService.kt`

```kotlin
package com.ridesharing.app.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ridesharing.app.R
import com.ridesharing.app.RideSharingApplication
import com.ridesharing.app.ui.user.UserMainActivity

class FCMService : FirebaseMessagingService() {
    
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        remoteMessage.notification?.let { notification ->
            showNotification(
                notification.title ?: "Ride Update",
                notification.body ?: "",
                remoteMessage.data
            )
        }
    }
    
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Save token to SharedPreferences or send to server
    }
    
    private fun showNotification(title: String, message: String, data: Map<String, String>) {
        val intent = Intent(this, UserMainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtras(android.os.Bundle().apply {
                data.forEach { (key, value) ->
                    putString(key, value)
                }
            })
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val notification = NotificationCompat.Builder(this, RideSharingApplication.CHANNEL_ID_RIDE)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_notification)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
```

## 3. HILT MODULES
**Path:** `app/src/main/java/com/ridesharing/app/di/AppModule.kt`

```kotlin
package com.ridesharing.app.di

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    
    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
    
    @Provides
    @Singleton
    fun provideRealtimeDatabase(): FirebaseDatabase = FirebaseDatabase.getInstance()
    
    @Provides
    @Singleton
    fun provideStorage(): FirebaseStorage = FirebaseStorage.getInstance()
    
    @Provides
    @Singleton
    fun provideFusedLocationClient(
        @ApplicationContext context: Context
    ): FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(context)
    }
}
```

## 4. SHARED PREFERENCES MANAGER
**Path:** `app/src/main/java/com/ridesharing/app/utils/PreferenceManager.kt`

```kotlin
package com.ridesharing.app.utils

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        Constants.PREF_NAME,
        Context.MODE_PRIVATE
    )
    
    var userId: String?
        get() = prefs.getString(Constants.KEY_USER_ID, null)
        set(value) = prefs.edit().putString(Constants.KEY_USER_ID, value).apply()
    
    var userType: String?
        get() = prefs.getString(Constants.KEY_USER_TYPE, null)
        set(value) = prefs.edit().putString(Constants.KEY_USER_TYPE, value).apply()
    
    var isLoggedIn: Boolean
        get() = prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(Constants.KEY_IS_LOGGED_IN, value).apply()
    
    var deviceToken: String?
        get() = prefs.getString(Constants.KEY_DEVICE_TOKEN, null)
        set(value) = prefs.edit().putString(Constants.KEY_DEVICE_TOKEN, value).apply()
    
    var isFirstTime: Boolean
        get() = prefs.getBoolean(Constants.KEY_FIRST_TIME, true)
        set(value) = prefs.edit().putBoolean(Constants.KEY_FIRST_TIME, value).apply()
    
    fun clear() {
        prefs.edit().clear().apply()
    }
}
```

## 5. MAIN ACTIVITIES STRUCTURE

### User Main Activity
**Path:** `app/src/main/java/com/ridesharing/app/ui/user/UserMainActivity.kt`

```kotlin
package com.ridesharing.app.ui.user

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.ridesharing.app.R
import com.ridesharing.app.databinding.ActivityUserMainBinding
import com.ridesharing.app.utils.Constants
import com.ridesharing.app.utils.PermissionUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class UserMainActivity : AppCompatActivity(), OnMapReadyCallback {
    
    private lateinit var binding: ActivityUserMainBinding
    private lateinit var googleMap: GoogleMap
    private val viewModel: UserMainViewModel by viewModels()
    
    @Inject
    lateinit var fusedLocationClient: FusedLocationProviderClient
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupMap()
        setupListeners()
        observeViewModel()
        checkLocationPermission()
    }
    
    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }
    
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        
        if (PermissionUtils.hasLocationPermission(this)) {
            enableMyLocation()
        }
    }
    
    private fun enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            googleMap.uiSettings.isMyLocationButtonEnabled = true
            
            // Move camera to current location
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val currentLatLng = LatLng(it.latitude, it.longitude)
                    googleMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(currentLatLng, Constants.DEFAULT_ZOOM)
                    )
                }
            }
        }
    }
    
    private fun checkLocationPermission() {
        if (!PermissionUtils.hasLocationPermission(this)) {
            PermissionUtils.requestLocationPermission(this)
        }
    }
    
    private fun setupListeners() {
        binding.fabRequestRide.setOnClickListener {
            // Open ride request bottom sheet
        }
    }
    
    private fun observeViewModel() {
        // Observe LiveData from ViewModel
    }
}
```

### Activity Layout
**Path:** `app/src/main/res/layout/activity_user_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <fragment
        android:id="@+id/map"
        android:name="com.google.android.gms.maps.SupportMapFragment"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabRequestRide"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="16dp"
        android:src="@android:drawable/ic_input_add"
        app:tint="@android:color/white" />

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

## 6. ADDITIONAL REQUIRED FILES

### strings.xml
**Path:** `app/src/main/res/values/strings.xml`

```xml
<resources>
    <string name="app_name">Ride Sharing</string>
    <string name="welcome">Welcome to Ride Sharing</string>
    <string name="login">Login</string>
    <string name="register">Register</string>
    <string name="email">Email</string>
    <string name="password">Password</string>
    <string name="name">Full Name</string>
    <string name="phone">Phone Number</string>
    <string name="request_ride">Request Ride</string>
    <string name="pickup_location">Pickup Location</string>
    <string name="dropoff_location">Dropoff Location</string>
    <string name="select_vehicle">Select Vehicle Type</string>
    <string name="confirm_ride">Confirm Ride</string>
    <string name="cancel">Cancel</string>
    <string name="searching_driver">Searching for nearby drivers...</string>
    <string name="driver_found">Driver Found!</string>
    <string name="ride_completed">Ride Completed</string>
    <string name="rate_driver">Rate your driver</string>
    <string name="location_permission_required">Location permission is required</string>
</resources>
```

### colors.xml
**Path:** `app/src/main/res/values/colors.xml`

```xml
<resources>
    <color name="purple_200">#FFBB86FC</color>
    <color name="purple_500">#FF6200EE</color>
    <color name="purple_700">#FF3700B3</color>
    <color name="teal_200">#FF03DAC5</color>
    <color name="teal_700">#FF018786</color>
    <color name="black">#FF000000</color>
    <color name="white">#FFFFFFFF</color>
    
    <!-- App Colors -->
    <color name="primary">#2196F3</color>
    <color name="primary_dark">#1976D2</color>
    <color name="accent">#FF5722</color>
    <color name="background">#F5F5F5</color>
    <color name="text_primary">#212121</color>
    <color name="text_secondary">#757575</color>
</resources>
```

### themes.xml
**Path:** `app/src/main/res/values/themes.xml`

```xml
<resources>
    <style name="Theme.RideSharingApp" parent="Theme.MaterialComponents.DayNight.NoActionBar">
        <item name="colorPrimary">@color/primary</item>
        <item name="colorPrimaryDark">@color/primary_dark</item>
        <item name="colorAccent">@color/accent</item>
    </style>
    
    <style name="Theme.RideSharingApp.Splash" parent="Theme.MaterialComponents.DayNight.NoActionBar">
        <item name="android:windowBackground">@color/primary</item>
    </style>
</resources>
```

### proguard-rules.pro
**Path:** `app/proguard-rules.pro`

```
# Firebase
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Google Maps
-keep class com.google.android.gms.maps.** { *; }
-keep interface com.google.android.gms.maps.** { *; }

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}

# Kotlin
-dontwarn kotlin.**
-keepclassmembers class **$WhenMappings {
    <fields>;
}
```

## FIREBASE CLOUD FUNCTIONS (Optional - Deploy separately)

```javascript
const functions = require('firebase-functions');
const admin = require('firebase-admin');
admin.initializeApp();

// Send notification when ride is accepted
exports.sendRideAcceptedNotification = functions.firestore
    .document('rides/{rideId}')
    .onUpdate(async (change, context) => {
        const newData = change.after.data();
        const previousData = change.before.data();
        
        if (newData.status === 'ACCEPTED' && previousData.status === 'REQUESTED') {
            const userDoc = await admin.firestore()
                .collection('users')
                .doc(newData.userId)
                .get();
            
            const deviceToken = userDoc.data().deviceToken;
            
            if (deviceToken) {
                const message = {
                    notification: {
                        title: 'Driver Found!',
                        body: 'A driver has accepted your ride request'
                    },
                    token: deviceToken
                };
                
                await admin.messaging().send(message);
            }
        }
    });
```

## TESTING FILES

### Unit Test Example
**Path:** `app/src/test/java/com/ridesharing/app/FareCalculatorTest.kt`

```kotlin
package com.ridesharing.app

import com.ridesharing.app.data.model.VehicleType
import com.ridesharing.app.utils.FareCalculator
import org.junit.Assert.*
import org.junit.Test

class FareCalculatorTest {
    
    @Test
    fun calculateFare_economy_correctCalculation() {
        val fare = FareCalculator.calculateFare(
            VehicleType.ECONOMY,
            10.0, // 10 km
            30 // 30 minutes
        )
        
        assertTrue(fare.totalFare > 0)
        assertEquals(50.0, fare.baseFare, 0.01)
    }
    
    @Test
    fun calculateFare_withSurge_correctCalculation() {
        val fare = FareCalculator.calculateFare(
            VehicleType.ECONOMY,
            10.0,
            30,
            2.0 // 2x surge
        )
        
        assertEquals(2.0, fare.surgeMultiplier, 0.01)
        assertTrue(fare.surgeFare > 0)
    }
}
```

This completes the essential structure. Each file can be created and implemented based on these templates.
