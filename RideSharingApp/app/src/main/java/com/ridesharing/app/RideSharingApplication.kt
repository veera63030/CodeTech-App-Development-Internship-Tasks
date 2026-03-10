package com.ridesharing.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RideSharingApplication : Application() {

    companion object {
        const val CHANNEL_ID_RIDE = "ride_channel"
        const val CHANNEL_ID_LOCATION = "location_channel"
        const val CHANNEL_ID_GENERAL = "general_channel"
        const val CHANNEL_ID_CHAT = "chat_channel"
        
        lateinit var instance: RideSharingApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Create notification channels
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Ride Updates Channel
            val rideChannel = NotificationChannel(
                CHANNEL_ID_RIDE,
                "Ride Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for ride updates and status changes"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }

            // Location Tracking Channel
            val locationChannel = NotificationChannel(
                CHANNEL_ID_LOCATION,
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing location tracking notification"
                enableLights(false)
                enableVibration(false)
                setShowBadge(false)
            }

            // General Notifications Channel
            val generalChannel = NotificationChannel(
                CHANNEL_ID_GENERAL,
                "General Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General app notifications"
                enableLights(true)
                enableVibration(true)
            }

            // Chat Messages Channel
            val chatChannel = NotificationChannel(
                CHANNEL_ID_CHAT,
                "Chat Messages",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Chat messages from drivers/riders"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }

            val notificationManager = ContextCompat.getSystemService(
                this,
                NotificationManager::class.java
            )
            
            notificationManager?.apply {
                createNotificationChannel(rideChannel)
                createNotificationChannel(locationChannel)
                createNotificationChannel(generalChannel)
                createNotificationChannel(chatChannel)
            }
        }
    }
}
