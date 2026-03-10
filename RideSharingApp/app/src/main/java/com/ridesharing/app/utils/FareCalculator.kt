package com.ridesharing.app.utils

import com.ridesharing.app.data.model.FareDetails
import com.ridesharing.app.data.model.VehicleType
import kotlin.math.ceil

object FareCalculator {
    
    // Base fares for different vehicle types
    private val BASE_FARES = mapOf(
        VehicleType.ECONOMY to 50.0,
        VehicleType.PREMIUM to 100.0,
        VehicleType.SUV to 150.0,
        VehicleType.SHARED to 30.0
    )
    
    // Per kilometer rates
    private val PER_KM_RATES = mapOf(
        VehicleType.ECONOMY to 12.0,
        VehicleType.PREMIUM to 20.0,
        VehicleType.SUV to 25.0,
        VehicleType.SHARED to 8.0
    )
    
    // Per minute rates
    private val PER_MINUTE_RATES = mapOf(
        VehicleType.ECONOMY to 2.0,
        VehicleType.PREMIUM to 3.5,
        VehicleType.SUV to 4.0,
        VehicleType.SHARED to 1.5
    )
    
    // Service fee percentage
    private const val SERVICE_FEE_PERCENTAGE = 0.10 // 10%
    
    // Tax percentage
    private const val TAX_PERCENTAGE = 0.05 // 5%
    
    // Minimum fare
    private const val MINIMUM_FARE = 80.0
    
    /**
     * Calculate fare for a ride
     * @param vehicleType Type of vehicle
     * @param distanceInKm Distance in kilometers
     * @param durationInMinutes Duration in minutes
     * @param surgeMultiplier Surge pricing multiplier (1.0 = no surge)
     * @return FareDetails object with complete fare breakdown
     */
    fun calculateFare(
        vehicleType: VehicleType,
        distanceInKm: Double,
        durationInMinutes: Int,
        surgeMultiplier: Double = 1.0
    ): FareDetails {
        // Get base rates
        val baseFare = BASE_FARES[vehicleType] ?: BASE_FARES[VehicleType.ECONOMY]!!
        val perKmRate = PER_KM_RATES[vehicleType] ?: PER_KM_RATES[VehicleType.ECONOMY]!!
        val perMinuteRate = PER_MINUTE_RATES[vehicleType] ?: PER_MINUTE_RATES[VehicleType.ECONOMY]!!
        
        // Calculate distance fare
        val distanceFare = distanceInKm * perKmRate
        
        // Calculate time fare
        val timeFare = durationInMinutes * perMinuteRate
        
        // Calculate subtotal before surge
        var subtotal = baseFare + distanceFare + timeFare
        
        // Apply surge pricing
        val surgeFare = if (surgeMultiplier > 1.0) {
            subtotal * (surgeMultiplier - 1.0)
        } else {
            0.0
        }
        
        subtotal += surgeFare
        
        // Calculate service fee
        val serviceFee = subtotal * SERVICE_FEE_PERCENTAGE
        
        // Calculate tax
        val tax = (subtotal + serviceFee) * TAX_PERCENTAGE
        
        // Calculate total fare
        var totalFare = subtotal + serviceFee + tax
        
        // Apply minimum fare
        if (totalFare < MINIMUM_FARE) {
            totalFare = MINIMUM_FARE
        }
        
        // Round to 2 decimal places
        return FareDetails(
            baseFare = roundToTwoDecimals(baseFare),
            distanceFare = roundToTwoDecimals(distanceFare),
            timeFare = roundToTwoDecimals(timeFare),
            surgeFare = roundToTwoDecimals(surgeFare),
            serviceFee = roundToTwoDecimals(serviceFee),
            tax = roundToTwoDecimals(tax),
            totalFare = roundToTwoDecimals(totalFare),
            surgeMultiplier = surgeMultiplier
        )
    }
    
    /**
     * Calculate estimated fare for all vehicle types
     */
    fun calculateFareForAllTypes(
        distanceInKm: Double,
        durationInMinutes: Int,
        surgeMultiplier: Double = 1.0
    ): Map<VehicleType, FareDetails> {
        return VehicleType.values().associateWith { vehicleType ->
            calculateFare(vehicleType, distanceInKm, durationInMinutes, surgeMultiplier)
        }
    }
    
    /**
     * Calculate surge multiplier based on demand
     * This is a simplified version - in production, you'd use real-time data
     */
    fun calculateSurgeMultiplier(
        activeRides: Int,
        availableDrivers: Int,
        timeOfDay: Int // 0-23 hour
    ): Double {
        // Base surge on supply-demand ratio
        val demandRatio = if (availableDrivers > 0) {
            activeRides.toDouble() / availableDrivers.toDouble()
        } else {
            2.0
        }
        
        // Peak hours multiplier (7-9 AM and 5-8 PM)
        val peakHoursMultiplier = when (timeOfDay) {
            in 7..9, in 17..20 -> 1.3
            else -> 1.0
        }
        
        // Calculate final surge
        var surge = when {
            demandRatio < 0.5 -> 1.0 // Low demand
            demandRatio < 1.0 -> 1.2 // Normal demand
            demandRatio < 1.5 -> 1.5 // High demand
            demandRatio < 2.0 -> 1.8 // Very high demand
            else -> 2.0 // Extreme demand
        }
        
        surge *= peakHoursMultiplier
        
        // Cap at 3x
        return minOf(surge, 3.0)
    }
    
    /**
     * Calculate discount from promo code
     */
    fun applyPromoCode(
        fareDetails: FareDetails,
        promoType: PromoType,
        promoValue: Double
    ): Double {
        return when (promoType) {
            PromoType.PERCENTAGE -> {
                val discount = fareDetails.totalFare * (promoValue / 100.0)
                minOf(discount, fareDetails.totalFare * 0.5) // Max 50% off
            }
            PromoType.FLAT -> {
                minOf(promoValue, fareDetails.totalFare * 0.5) // Max 50% off
            }
            PromoType.FIRST_RIDE -> {
                minOf(promoValue, fareDetails.totalFare) // Can be 100% off
            }
        }
    }
    
    /**
     * Calculate driver earnings (after commission)
     */
    fun calculateDriverEarnings(totalFare: Double, commissionRate: Double = 0.20): Double {
        val commission = totalFare * commissionRate
        return roundToTwoDecimals(totalFare - commission)
    }
    
    /**
     * Estimate duration based on distance
     * Assumes average speed of 30 km/h in city
     */
    fun estimateDuration(distanceInKm: Double): Int {
        val averageSpeedKmh = 30.0
        val hours = distanceInKm / averageSpeedKmh
        return ceil(hours * 60).toInt() // Convert to minutes
    }
    
    private fun roundToTwoDecimals(value: Double): Double {
        return (value * 100).toLong() / 100.0
    }
    
    enum class PromoType {
        PERCENTAGE,
        FLAT,
        FIRST_RIDE
    }
}

/**
 * Extension function to format fare breakdown
 */
fun FareDetails.getBreakdownText(): String {
    return buildString {
        appendLine("Base Fare: ${AppUtils.formatCurrency(baseFare)}")
        appendLine("Distance Fare: ${AppUtils.formatCurrency(distanceFare)}")
        appendLine("Time Fare: ${AppUtils.formatCurrency(timeFare)}")
        if (surgeFare > 0) {
            appendLine("Surge (${surgeMultiplier}x): ${AppUtils.formatCurrency(surgeFare)}")
        }
        appendLine("Service Fee: ${AppUtils.formatCurrency(serviceFee)}")
        appendLine("Tax: ${AppUtils.formatCurrency(tax)}")
        appendLine("─────────────────")
        appendLine("Total: ${AppUtils.formatCurrency(totalFare)}")
    }
}
