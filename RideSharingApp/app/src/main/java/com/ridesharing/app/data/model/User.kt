package com.ridesharing.app.data.model

import android.os.Parcelable
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class User(
    var userId: String = "",
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var profileImage: String = "",
    var userType: UserType = UserType.USER,
    var rating: Double = 5.0,
    var totalRides: Int = 0,
    var totalRatings: Int = 0,
    @ServerTimestamp
    var createdAt: Date? = null,
    var savedLocations: SavedLocations? = SavedLocations(),
    var walletBalance: Double = 0.0,
    var isEmailVerified: Boolean = false,
    var isPhoneVerified: Boolean = false,
    var deviceToken: String = "",
    var preferences: UserPreferences = UserPreferences()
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
data class SavedLocations(
    var home: LocationData? = null,
    var work: LocationData? = null,
    var favorites: List<LocationData> = emptyList()
) : Parcelable

@Parcelize
data class LocationData(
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
data class UserPreferences(
    var language: String = "en",
    var currency: String = "USD",
    var notificationsEnabled: Boolean = true,
    var locationSharingEnabled: Boolean = true,
    var rideSharing: Boolean = false
) : Parcelable

enum class UserType {
    USER,
    DRIVER,
    BOTH
}
