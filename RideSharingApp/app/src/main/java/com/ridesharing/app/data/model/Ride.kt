package com.ridesharing.app.data.model

import android.os.Parcelable
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Ride(
    var rideId: String = "",
    var userId: String = "",
    var driverId: String? = null,
    var pickupLocation: Location = Location(),
    var dropoffLocation: Location = Location(),
    var waypoints: List<Location> = emptyList(),
    var rideType: VehicleType = VehicleType.ECONOMY,
    var status: RideStatus = RideStatus.REQUESTED,
    var fare: FareDetails = FareDetails(),
    var distance: Double = 0.0, // in kilometers
    var estimatedDuration: Int = 0, // in minutes
    var actualDuration: Int = 0,
    var paymentMethod: PaymentMethod = PaymentMethod.CASH,
    var paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    @ServerTimestamp
    var createdAt: Date? = null,
    @ServerTimestamp
    var acceptedAt: Date? = null,
    @ServerTimestamp
    var arrivedAt: Date? = null,
    @ServerTimestamp
    var startedAt: Date? = null,
    @ServerTimestamp
    var completedAt: Date? = null,
    @ServerTimestamp
    var cancelledAt: Date? = null,
    var rating: Int = 0,
    var review: String = "",
    var driverRating: Int = 0,
    var driverReview: String = "",
    var cancelReason: String = "",
    var cancelledBy: String = "",
    var otp: String = "",
    var promoCode: String = "",
    var discount: Double = 0.0,
    var tip: Double = 0.0,
    var isScheduled: Boolean = false,
    var scheduledTime: Date? = null
) : Parcelable {
    
    fun getTotalFare(): Double {
        return fare.totalFare - discount + tip
    }
    
    fun isActive(): Boolean {
        return status in listOf(
            RideStatus.REQUESTED,
            RideStatus.ACCEPTED,
            RideStatus.DRIVER_ARRIVED,
            RideStatus.STARTED
        )
    }
}

@Parcelize
data class Location(
    var name: String = "",
    var address: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0
) : Parcelable {
    fun toGeoPoint(): GeoPoint {
        return GeoPoint(latitude, longitude)
    }
}

@Parcelize
data class FareDetails(
    var baseFare: Double = 0.0,
    var distanceFare: Double = 0.0,
    var timeFare: Double = 0.0,
    var surgeFare: Double = 0.0,
    var serviceFee: Double = 0.0,
    var tax: Double = 0.0,
    var totalFare: Double = 0.0,
    var surgeMultiplier: Double = 1.0
) : Parcelable {
    
    fun calculateTotal() {
        totalFare = baseFare + distanceFare + timeFare + surgeFare + serviceFee + tax
    }
}

enum class RideStatus {
    REQUESTED,          // User requested ride
    SEARCHING,          // Looking for driver
    ACCEPTED,           // Driver accepted
    DRIVER_ARRIVED,     // Driver at pickup location
    STARTED,            // Trip started
    COMPLETED,          // Trip completed
    CANCELLED           // Trip cancelled
}

enum class PaymentMethod {
    CASH,
    CARD,
    WALLET,
    UPI,
    NET_BANKING
}

enum class PaymentStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    REFUNDED
}

@Parcelize
data class RideRequest(
    var requestId: String = "",
    var userId: String = "",
    var pickupLocation: Location = Location(),
    var dropoffLocation: Location = Location(),
    var rideType: VehicleType = VehicleType.ECONOMY,
    var fare: FareDetails = FareDetails(),
    var distance: Double = 0.0,
    var duration: Int = 0,
    @ServerTimestamp
    var createdAt: Date? = null,
    var expiresAt: Date? = null,
    var nearbyDrivers: List<String> = emptyList(),
    var rejectedDrivers: List<String> = emptyList()
) : Parcelable
