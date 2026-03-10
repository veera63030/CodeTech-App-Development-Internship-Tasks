package com.fittrack.app.utils

/**
 * Calorie burn calculations for different activity types.
 * Uses MET (Metabolic Equivalent of Task) values.
 */
object CalorieCalculator {

    /**
     * Calculate calories burned from steps.
     *
     * Formula: calories = MET × weight(kg) × duration(hours)
     * Where duration is estimated from steps and average cadence.
     *
     * @param steps     Number of steps taken
     * @param met       MET value for activity (Walking=3.5, Running=7.0, etc.)
     * @param weightKg  User weight in kilograms
     * @param cadenceSpm Average cadence in steps/minute (default 100)
     */
    fun calculate(
        steps:      Int,
        met:        Float = 3.5f,
        weightKg:   Float = 70f,
        cadenceSpm: Int   = 100
    ): Float {
        if (steps <= 0) return 0f
        val durationHours = steps.toFloat() / cadenceSpm.toFloat() / 60f
        return met * weightKg * durationHours
    }

    /**
     * Simpler per-step calculation used for quick estimates.
     */
    fun perStep(weightKg: Float, met: Float = 3.5f): Float {
        // Assuming average 100 steps/min
        return met * weightKg / 60f / 100f
    }

    /**
     * Calculate BMR (Basal Metabolic Rate) using Mifflin-St Jeor equation.
     */
    fun bmr(weightKg: Float, heightCm: Float, age: Int, isMale: Boolean): Float {
        return if (isMale)
            10f * weightKg + 6.25f * heightCm - 5f * age + 5f
        else
            10f * weightKg + 6.25f * heightCm - 5f * age - 161f
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Distance Calculator
// ─────────────────────────────────────────────────────────────────────────────
object DistanceCalculator {

    /**
     * Calculate distance in metres from steps and stride length.
     * Stride length is typically 40-45% of height.
     */
    fun fromSteps(steps: Int, strideLengthM: Float = 0.762f): Float {
        return steps * strideLengthM
    }

    /**
     * Estimate stride length from height.
     */
    fun estimatedStrideLength(heightCm: Float): Float {
        return heightCm * 0.415f / 100f  // ~0.70 m for 170 cm person
    }

    /**
     * Format metres to human-readable string.
     */
    fun format(metres: Float): String = when {
        metres < 1000f -> "${metres.toInt()} m"
        else           -> "%.2f km".format(metres / 1000f)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Pace Calculator
// ─────────────────────────────────────────────────────────────────────────────
object PaceCalculator {

    /**
     * Calculate pace in seconds per km.
     */
    fun secPerKm(elapsedMs: Long, distanceM: Float): Int {
        if (distanceM <= 0f || elapsedMs <= 0L) return 0
        val distanceKm = distanceM / 1000f
        return (elapsedMs / 1000f / distanceKm).toInt()
    }

    /**
     * Format seconds/km as "MM:SS min/km"
     */
    fun format(secPerKm: Int): String {
        if (secPerKm <= 0) return "--:--"
        val m = secPerKm / 60
        val s = secPerKm % 60
        return "$m:${s.toString().padStart(2, '0')}"
    }
}
