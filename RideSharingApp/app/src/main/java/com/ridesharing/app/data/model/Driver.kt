package com.ridesharing.app.data.model

import android.os.Parcelable
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Driver(
    var driverId: String = "",
    var userId: String = "",
    var vehicleInfo: VehicleInfo = VehicleInfo(),
    var documents: DriverDocuments = DriverDocuments(),
    var isApproved: Boolean = false,
    var isOnline: Boolean = false,
    var currentLocation: GeoPoint? = null,
    var bearing: Float = 0f,
    var rating: Double = 5.0,
    var totalRides: Int = 0,
    var totalRatings: Int = 0,
    var earnings: DriverEarnings = DriverEarnings(),
    @ServerTimestamp
    var createdAt: Date? = null,
    @ServerTimestamp
    var lastLocationUpdate: Date? = null,
    var currentRideId: String? = null,
    var availability: DriverAvailability = DriverAvailability.AVAILABLE,
    var bankDetails: BankDetails? = null
) : Parcelable {
    
    fun getAverageRating(): Double {
        return if (totalRatings > 0) {
            rating / totalRatings
        } else {
            5.0
        }
    }
}

@Parcelize
data class VehicleInfo(
    var type: VehicleType = VehicleType.ECONOMY,
    var model: String = "",
    var brand: String = "",
    var plateNumber: String = "",
    var color: String = "",
    var year: Int = 2020,
    var capacity: Int = 4
) : Parcelable

@Parcelize
data class DriverDocuments(
    var license: String = "",
    var licenseExpiry: Date? = null,
    var insurance: String = "",
    var insuranceExpiry: Date? = null,
    var registration: String = "",
    var registrationExpiry: Date? = null,
    var profilePhoto: String = "",
    var vehiclePhoto: String = "",
    var backgroundCheckStatus: String = "PENDING"
) : Parcelable

@Parcelize
data class DriverEarnings(
    var totalEarnings: Double = 0.0,
    var todayEarnings: Double = 0.0,
    var weekEarnings: Double = 0.0,
    var monthEarnings: Double = 0.0,
    var pendingEarnings: Double = 0.0,
    var withdrawnEarnings: Double = 0.0
) : Parcelable

@Parcelize
data class BankDetails(
    var accountHolderName: String = "",
    var accountNumber: String = "",
    var bankName: String = "",
    var ifscCode: String = "",
    var isVerified: Boolean = false
) : Parcelable

enum class VehicleType(val displayName: String, val capacity: Int) {
    ECONOMY("Economy", 4),
    PREMIUM("Premium", 4),
    SUV("SUV", 6),
    SHARED("Shared", 4)
}

enum class DriverAvailability {
    AVAILABLE,
    BUSY,
    OFFLINE,
    ON_TRIP
}
