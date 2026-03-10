package com.ridesharing.app.data.repository

import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.toObject
import com.ridesharing.app.data.model.*
import com.ridesharing.app.utils.Constants
import com.ridesharing.app.utils.FareCalculator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RideRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    /**
     * Create a new ride request
     */
    suspend fun createRideRequest(
        userId: String,
        pickupLocation: Location,
        dropoffLocation: Location,
        rideType: VehicleType,
        distance: Double,
        duration: Int,
        paymentMethod: PaymentMethod = PaymentMethod.CASH
    ): Result<Ride> {
        return try {
            val rideId = firestore.collection(Constants.COLLECTION_RIDES).document().id
            
            // Calculate fare
            val fare = FareCalculator.calculateFare(rideType, distance, duration)
            
            // Generate OTP for ride verification
            val otp = (1000..9999).random().toString()
            
            val ride = Ride(
                rideId = rideId,
                userId = userId,
                pickupLocation = pickupLocation,
                dropoffLocation = dropoffLocation,
                rideType = rideType,
                status = RideStatus.REQUESTED,
                fare = fare,
                distance = distance,
                estimatedDuration = duration,
                paymentMethod = paymentMethod,
                otp = otp,
                createdAt = Date()
            )
            
            // Save ride to Firestore
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .set(ride)
                .await()
            
            Result.success(ride)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Accept ride by driver
     */
    suspend fun acceptRide(rideId: String, driverId: String): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .update(
                    mapOf(
                        "driverId" to driverId,
                        "status" to RideStatus.ACCEPTED.name,
                        "acceptedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update ride status
     */
    suspend fun updateRideStatus(rideId: String, status: RideStatus): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to status.name
            )
            
            // Add timestamp based on status
            when (status) {
                RideStatus.DRIVER_ARRIVED -> updates["arrivedAt"] = FieldValue.serverTimestamp()
                RideStatus.STARTED -> updates["startedAt"] = FieldValue.serverTimestamp()
                RideStatus.COMPLETED -> updates["completedAt"] = FieldValue.serverTimestamp()
                RideStatus.CANCELLED -> updates["cancelledAt"] = FieldValue.serverTimestamp()
                else -> {}
            }
            
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .update(updates)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Cancel ride
     */
    suspend fun cancelRide(
        rideId: String,
        cancelledBy: String,
        reason: String
    ): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .update(
                    mapOf(
                        "status" to RideStatus.CANCELLED.name,
                        "cancelledBy" to cancelledBy,
                        "cancelReason" to reason,
                        "cancelledAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Complete ride
     */
    suspend fun completeRide(
        rideId: String,
        actualDuration: Int,
        actualDistance: Double
    ): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .update(
                    mapOf(
                        "status" to RideStatus.COMPLETED.name,
                        "actualDuration" to actualDuration,
                        "distance" to actualDistance,
                        "completedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Rate ride
     */
    suspend fun rateRide(
        rideId: String,
        rating: Int,
        review: String,
        isDriver: Boolean = false
    ): Result<Unit> {
        return try {
            val updates = if (isDriver) {
                mapOf(
                    "driverRating" to rating,
                    "driverReview" to review
                )
            } else {
                mapOf(
                    "rating" to rating,
                    "review" to review
                )
            }
            
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .update(updates)
                .await()
            
            // Update driver/user rating
            updateAverageRating(rideId, rating, isDriver)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update average rating
     */
    private suspend fun updateAverageRating(rideId: String, rating: Int, isForDriver: Boolean) {
        try {
            val ride = getRide(rideId).getOrNull() ?: return
            val targetId = if (isForDriver) ride.driverId else ride.userId
            targetId ?: return
            
            val collection = if (isForDriver) Constants.COLLECTION_DRIVERS else Constants.COLLECTION_USERS
            
            firestore.collection(collection)
                .document(targetId)
                .update(
                    mapOf(
                        "rating" to FieldValue.increment(rating.toDouble()),
                        "totalRatings" to FieldValue.increment(1)
                    )
                )
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Get ride by ID
     */
    suspend fun getRide(rideId: String): Result<Ride> {
        return try {
            val doc = firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .get()
                .await()
            
            val ride = doc.toObject<Ride>() ?: throw Exception("Ride not found")
            Result.success(ride)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get active ride for user
     */
    suspend fun getActiveRideForUser(userId: String): Result<Ride?> {
        return try {
            val querySnapshot = firestore.collection(Constants.COLLECTION_RIDES)
                .whereEqualTo("userId", userId)
                .whereIn("status", listOf(
                    RideStatus.REQUESTED.name,
                    RideStatus.ACCEPTED.name,
                    RideStatus.DRIVER_ARRIVED.name,
                    RideStatus.STARTED.name
                ))
                .limit(1)
                .get()
                .await()
            
            val ride = querySnapshot.documents.firstOrNull()?.toObject<Ride>()
            Result.success(ride)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get active ride for driver
     */
    suspend fun getActiveRideForDriver(driverId: String): Result<Ride?> {
        return try {
            val querySnapshot = firestore.collection(Constants.COLLECTION_RIDES)
                .whereEqualTo("driverId", driverId)
                .whereIn("status", listOf(
                    RideStatus.ACCEPTED.name,
                    RideStatus.DRIVER_ARRIVED.name,
                    RideStatus.STARTED.name
                ))
                .limit(1)
                .get()
                .await()
            
            val ride = querySnapshot.documents.firstOrNull()?.toObject<Ride>()
            Result.success(ride)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get ride history for user
     */
    suspend fun getRideHistory(
        userId: String,
        limit: Int = 20,
        lastRideId: String? = null
    ): Result<List<Ride>> {
        return try {
            var query = firestore.collection(Constants.COLLECTION_RIDES)
                .whereEqualTo("userId", userId)
                .whereIn("status", listOf(RideStatus.COMPLETED.name, RideStatus.CANCELLED.name))
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit.toLong())
            
            if (lastRideId != null) {
                val lastDoc = firestore.collection(Constants.COLLECTION_RIDES)
                    .document(lastRideId)
                    .get()
                    .await()
                query = query.startAfter(lastDoc)
            }
            
            val rides = query.get()
                .await()
                .documents
                .mapNotNull { it.toObject<Ride>() }
            
            Result.success(rides)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get driver ride history
     */
    suspend fun getDriverRideHistory(
        driverId: String,
        limit: Int = 20
    ): Result<List<Ride>> {
        return try {
            val rides = firestore.collection(Constants.COLLECTION_RIDES)
                .whereEqualTo("driverId", driverId)
                .whereEqualTo("status", RideStatus.COMPLETED.name)
                .orderBy("completedAt", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject<Ride>() }
            
            Result.success(rides)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Listen to ride updates in real-time
     */
    fun observeRide(rideId: String): Flow<Ride?> = callbackFlow {
        val subscription = firestore.collection(Constants.COLLECTION_RIDES)
            .document(rideId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val ride = snapshot?.toObject<Ride>()
                trySend(ride)
            }
        
        awaitClose { subscription.remove() }
    }
    
    /**
     * Apply promo code
     */
    suspend fun applyPromoCode(rideId: String, promoCode: String): Result<Double> {
        return try {
            // Get promo code details from Firestore
            val promoDoc = firestore.collection(Constants.COLLECTION_PROMO_CODES)
                .whereEqualTo("code", promoCode)
                .whereEqualTo("isActive", true)
                .limit(1)
                .get()
                .await()
                .documents
                .firstOrNull() ?: throw Exception("Invalid promo code")
            
            val discountType = promoDoc.getString("discountType") ?: "FLAT"
            val discountValue = promoDoc.getDouble("discountValue") ?: 0.0
            
            // Get ride
            val ride = getRide(rideId).getOrNull() ?: throw Exception("Ride not found")
            
            // Calculate discount
            val discount = when (discountType) {
                "PERCENTAGE" -> ride.fare.totalFare * (discountValue / 100.0)
                "FLAT" -> discountValue
                else -> 0.0
            }.coerceAtMost(ride.fare.totalFare * 0.5) // Max 50% discount
            
            // Update ride with discount
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .update(
                    mapOf(
                        "promoCode" to promoCode,
                        "discount" to discount
                    )
                )
                .await()
            
            Result.success(discount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add tip
     */
    suspend fun addTip(rideId: String, tipAmount: Double): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .update("tip", tipAmount)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Schedule ride
     */
    suspend fun scheduleRide(
        userId: String,
        pickupLocation: Location,
        dropoffLocation: Location,
        rideType: VehicleType,
        scheduledTime: Date,
        distance: Double,
        duration: Int
    ): Result<Ride> {
        return try {
            val rideId = firestore.collection(Constants.COLLECTION_RIDES).document().id
            val fare = FareCalculator.calculateFare(rideType, distance, duration)
            
            val ride = Ride(
                rideId = rideId,
                userId = userId,
                pickupLocation = pickupLocation,
                dropoffLocation = dropoffLocation,
                rideType = rideType,
                status = RideStatus.REQUESTED,
                fare = fare,
                distance = distance,
                estimatedDuration = duration,
                isScheduled = true,
                scheduledTime = scheduledTime,
                createdAt = Date()
            )
            
            firestore.collection(Constants.COLLECTION_RIDES)
                .document(rideId)
                .set(ride)
                .await()
            
            Result.success(ride)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
