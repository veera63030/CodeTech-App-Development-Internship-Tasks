package com.ridesharing.app.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.snackbar.Snackbar
import com.ridesharing.app.data.model.VehicleType
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

object AppUtils {
    
    // Date formatting
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    
    fun formatDate(date: Date?): String {
        return date?.let { dateFormat.format(it) } ?: ""
    }
    
    fun formatTime(date: Date?): String {
        return date?.let { timeFormat.format(it) } ?: ""
    }
    
    fun formatDateTime(date: Date?): String {
        return date?.let { dateTimeFormat.format(it) } ?: ""
    }
    
    // Distance formatting
    fun formatDistance(distanceInKm: Double): String {
        return if (distanceInKm < 1.0) {
            "${(distanceInKm * 1000).toInt()} m"
        } else {
            "${DecimalFormat("#.##").format(distanceInKm)} km"
        }
    }
    
    // Duration formatting
    fun formatDuration(minutes: Int): String {
        return when {
            minutes < 60 -> "$minutes min"
            minutes < 1440 -> {
                val hours = minutes / 60
                val mins = minutes % 60
                if (mins > 0) "${hours}h ${mins}m" else "${hours}h"
            }
            else -> {
                val days = minutes / 1440
                val hours = (minutes % 1440) / 60
                if (hours > 0) "${days}d ${hours}h" else "${days}d"
            }
        }
    }
    
    // Currency formatting
    fun formatCurrency(amount: Double): String {
        return "$${DecimalFormat("#,##0.00").format(amount)}"
    }
    
    // Calculate distance between two LatLng points (Haversine formula)
    fun calculateDistance(start: LatLng, end: LatLng): Double {
        val earthRadius = 6371.0 // km
        
        val dLat = Math.toRadians(end.latitude - start.latitude)
        val dLng = Math.toRadians(end.longitude - start.longitude)
        
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(start.latitude)) * cos(Math.toRadians(end.latitude)) *
                sin(dLng / 2) * sin(dLng / 2)
        
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return earthRadius * c
    }
    
    // Calculate bearing between two points
    fun calculateBearing(start: LatLng, end: LatLng): Float {
        val lat1 = Math.toRadians(start.latitude)
        val lat2 = Math.toRadians(end.latitude)
        val dLng = Math.toRadians(end.longitude - start.longitude)
        
        val y = sin(dLng) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
        
        val bearing = Math.toDegrees(atan2(y, x))
        return ((bearing + 360) % 360).toFloat()
    }
    
    // Get address from coordinates
    fun getAddressFromLatLng(context: Context, latLng: LatLng): String? {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var result: String? = null
                geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1) { addresses ->
                    result = addresses.firstOrNull()?.getAddressLine(0)
                }
                result
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                addresses?.firstOrNull()?.getAddressLine(0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    // Get LatLng from address
    fun getLatLngFromAddress(context: Context, address: String): LatLng? {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var result: LatLng? = null
                geocoder.getFromLocationName(address, 1) { addresses ->
                    addresses.firstOrNull()?.let {
                        result = LatLng(it.latitude, it.longitude)
                    }
                }
                result
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(address, 1)
                addresses?.firstOrNull()?.let {
                    LatLng(it.latitude, it.longitude)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    // Generate OTP
    fun generateOTP(): String {
        return (1000..9999).random().toString()
    }
    
    // Hide keyboard
    fun hideKeyboard(activity: Activity) {
        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val view = activity.currentFocus ?: View(activity)
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }
    
    // Show toast
    fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    
    // Show snackbar
    fun showSnackbar(view: View, message: String) {
        Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show()
    }
    
    // Phone number validation
    fun isValidPhoneNumber(phone: String): Boolean {
        val phonePattern = "^[+]?[0-9]{10,15}$"
        return phone.matches(phonePattern.toRegex())
    }
    
    // Email validation
    fun isValidEmail(email: String): Boolean {
        val emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"
        return email.matches(emailPattern.toRegex())
    }
    
    // Get vehicle icon resource
    fun getVehicleIcon(vehicleType: VehicleType): Int {
        return when (vehicleType) {
            VehicleType.ECONOMY -> android.R.drawable.ic_menu_directions
            VehicleType.PREMIUM -> android.R.drawable.ic_menu_directions
            VehicleType.SUV -> android.R.drawable.ic_menu_directions
            VehicleType.SHARED -> android.R.drawable.ic_menu_directions
        }
    }
}

object PermissionUtils {
    
    const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    const val CAMERA_PERMISSION_REQUEST_CODE = 1002
    const val STORAGE_PERMISSION_REQUEST_CODE = 1003
    const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1004
    const val CALL_PERMISSION_REQUEST_CODE = 1005
    
    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
    
    fun requestLocationPermission(activity: Activity) {
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }
    
    fun requestCameraPermission(activity: Activity) {
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_REQUEST_CODE
        )
    }
    
    fun requestNotificationPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                NOTIFICATION_PERMISSION_REQUEST_CODE
            )
        }
    }
}

object Constants {
    // Shared Preferences
    const val PREF_NAME = "RideSharingPrefs"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_TYPE = "user_type"
    const val KEY_IS_LOGGED_IN = "is_logged_in"
    const val KEY_DEVICE_TOKEN = "device_token"
    const val KEY_FIRST_TIME = "first_time"
    
    // Firebase Collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_DRIVERS = "drivers"
    const val COLLECTION_RIDES = "rides"
    const val COLLECTION_RIDE_REQUESTS = "ride_requests"
    const val COLLECTION_NOTIFICATIONS = "notifications"
    const val COLLECTION_PROMO_CODES = "promo_codes"
    const val COLLECTION_SUPPORT = "support_tickets"
    
    // Realtime Database paths
    const val PATH_ACTIVE_RIDES = "active_rides"
    const val PATH_DRIVER_LOCATIONS = "driver_locations"
    const val PATH_CHAT = "chats"
    
    // Map constants
    const val DEFAULT_ZOOM = 15f
    const val DRIVER_LOCATION_UPDATE_INTERVAL = 5000L // 5 seconds
    const val DRIVER_SEARCH_RADIUS = 5000.0 // 5 km
    const val MAX_RIDE_REQUEST_TIMEOUT = 300000L // 5 minutes
    
    // Ride constants
    const val MIN_RIDE_DISTANCE = 0.5 // km
    const val MAX_RIDE_DISTANCE = 100.0 // km
    
    // Request codes
    const val REQUEST_CHECK_SETTINGS = 2001
    const val REQUEST_ENABLE_GPS = 2002
}
