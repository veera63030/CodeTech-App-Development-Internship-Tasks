package com.fittrack.app.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.util.Date

class Converters {
    @TypeConverter fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }
    @TypeConverter fun dateToTimestamp(date: Date?): Long? = date?.time
}

@Entity(tableName = "step_sessions")
@TypeConverters(Converters::class)
data class StepSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Date,
    val endTime: Date?          = null,
    val steps: Int              = 0,
    val distanceMeters: Float   = 0f,
    val caloriesBurned: Float   = 0f,
    val avgHeartRate: Int       = 0,
    val peakHeartRate: Int      = 0,
    val avgCadence: Int         = 0,
    val peakCadence: Int        = 0,
    val avgPaceSecPerKm: Int    = 0,
    val activeMinutes: Int      = 0,
    val elevationGainMeters: Float = 0f,
    val activityType: ActivityType = ActivityType.WALKING,
    val isCompleted: Boolean    = false,
    val notes: String           = ""
)

@Entity(tableName = "daily_summaries", primaryKeys = ["year", "month", "day"])
data class DailySummary(
    val year: Int,
    val month: Int,
    val day: Int,
    val totalSteps: Int              = 0,
    val totalDistanceMeters: Float   = 0f,
    val totalCaloriesBurned: Float   = 0f,
    val totalActiveMinutes: Int      = 0,
    val peakHeartRate: Int           = 0,
    val avgHeartRate: Int            = 0,
    val sessionCount: Int            = 0,
    val stepGoal: Int                = 10_000,
    val goalAchieved: Boolean        = false,
    val lastUpdated: Long            = System.currentTimeMillis()
)

@Entity(tableName = "hourly_steps", primaryKeys = ["dateEpochDay", "hour"])
data class HourlySteps(
    val dateEpochDay: Long,
    val hour: Int,
    val steps: Int          = 0,
    val calories: Float     = 0f,
    val distanceMeters: Float = 0f
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int              = 1,
    val name: String                     = "User",
    val weightKg: Float                  = 70f,
    val heightCm: Float                  = 170f,
    val age: Int                         = 30,
    val gender: Gender                   = Gender.UNSPECIFIED,
    val stepGoalDaily: Int               = 10_000,
    val calorieGoalDaily: Int            = 500,
    val distanceGoalDailyKm: Float       = 8f,
    val activeMinGoalDaily: Int          = 60,
    val strideLength: Float              = 0.762f,
    val notificationsEnabled: Boolean    = true,
    val goalReminderEnabled: Boolean     = true
) {
    fun effectiveStrideLength(): Float =
        if (strideLength > 0f) strideLength else heightCm * 0.415f / 100f
}

@Entity(tableName = "heart_rate_samples")
data class HeartRateSample(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val timestamp: Long        = System.currentTimeMillis(),
    val bpm: Int,
    val zone: HeartRateZone    = HeartRateZone.fromBpm(bpm)
)

enum class ActivityType(val label: String, val metValue: Float) {
    WALKING("Walking", 3.5f),
    RUNNING("Running", 7.0f),
    HIKING ("Hiking",  5.3f),
    CYCLING("Cycling", 6.8f)
}

enum class Gender { MALE, FEMALE, UNSPECIFIED }

enum class HeartRateZone(val label: String, val color: Long) {
    RESTING ("Resting",  0xFF6B7280),
    FAT_BURN("Fat Burn", 0xFF3B82F6),
    CARDIO  ("Cardio",   0xFFF59E0B),
    PEAK    ("Peak",     0xFFEF4444);
    companion object {
        fun fromBpm(bpm: Int) = when {
            bpm < 100 -> RESTING
            bpm < 140 -> FAT_BURN
            bpm < 160 -> CARDIO
            else      -> PEAK
        }
    }
}

data class LiveTrackingState(
    val isTracking: Boolean          = false,
    val currentSteps: Int            = 0,
    val sessionSteps: Int            = 0,
    val distanceMeters: Float        = 0f,
    val caloriesBurned: Float        = 0f,
    val heartRate: Int               = 0,
    val cadence: Int                 = 0,
    val paceSecPerKm: Int            = 0,
    val activeMinutes: Int           = 0,
    val sessionStartMs: Long         = 0L,
    val sensorAvailable: SensorAvailability = SensorAvailability(),
    val error: String?               = null
)

data class SensorAvailability(
    val stepCounter: Boolean   = false,
    val stepDetector: Boolean  = false,
    val heartRate: Boolean     = false,
    val gps: Boolean           = false,
    val accelerometer: Boolean = false
)
