package com.ridesharing.app.data.repository

import android.net.Uri
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.storage.FirebaseStorage
import com.ridesharing.app.data.model.Driver
import com.ridesharing.app.data.model.DriverAvailability
import com.ridesharing.app.data.model.VehicleType
import com.ridesharing.app.utils.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

@Singleton
class DriverRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val realtimeDatabase: FirebaseDatabase,
    private val storage: FirebaseStorage
) {
    
    /**
     * Register as driver
     */
    suspend fun registerDriver(driver: Driver): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_DRIVERS)
                .document(driver.driverId)
                .set(driver)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get driver details
     */
    suspend fun getDriver(driverId: String): Result<Driver> {
        return try {
            val doc = firestore.collection(Constants.COLLECTION_DRIVERS)
                .document(driverId)
                .get()
                .await()
            
            val driver = doc.toObject<Driver>() ?: throw Exception("Driver not found")
            Result.success(driver)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get driver by user ID
     */
    suspend fun getDriverByUserId(userId: String): Result<Driver?> {
        return try {
            val querySnapshot = firestore.collection(Constants.COLLECTION_DRIVERS)
                .whereEqualTo("userId", userId)
                .limit(1)
                .get()
                .await()
            
            val driver = querySnapshot.documents.firstOrNull()?.toObject<Driver>()
            Result.success(driver)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update driver location
     */
    suspend fun updateDriverLocation(
        driverId: String,
        location: LatLng,
        bearing: Float
    ): Result<Unit> {
        return try {
            val geoPoint = GeoPoint(location.latitude, location.longitude)
            
            // Update in Firestore
            firestore.collection(Constants.COLLECTION_DRIVERS)
                .document(driverId)
                .update(
                    mapOf(
                        "currentLocation" to geoPoint,
                        "bearing" to bearing,
                        "lastLocationUpdate" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            
            // Update in Realtime Database for faster access
            realtimeDatabase.getReference(Constants.PATH_DRIVER_LOCATIONS)
                .child(driverId)
                .setValue(
                    mapOf(
                        "lat" to location.latitude,
                        "lng" to location.longitude,
                        "bearing" to bearing,
                        "timestamp" to System.currentTimeMillis()
                    )
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Toggle driver online/offline status
     */
    suspend fun toggleDriverStatus(
        driverId: String,
        isOnline: Boolean
    ): Result<Unit> {
        return try {
            val availability = if (isOnline) 
                DriverAvailability.AVAILABLE 
            else 
                DriverAvailability.OFFLINE
            
            firestore.collection(Constants.COLLECTION_DRIVERS)
                .document(driverId)
                .update(
                    mapOf(
                        "isOnline" to isOnline,
                        "availability" to availability.name
                    )
                )
                .await()
            
            // Remove from realtime database if going offline
            if (!isOnline) {
                realtimeDatabase.getReference(Constants.PATH_DRIVER_LOCATIONS)
                    .child(driverId)
                    .removeValue()
                    .await()
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Find nearby drivers
     */
    suspend fun findNearbyDrivers(
        location: LatLng,
        vehicleType: VehicleType,
        radiusInMeters: Double = 5000.0
    ): Result<List<Driver>> {
        return try {
            // Get all online drivers of the requested vehicle type
            val driversSnapshot = firestore.collection(Constants.COLLECTION_DRIVERS)
                .whereEqualTo("isOnline", true)
                .whereEqualTo("availability", DriverAvailability.AVAILABLE.name)
                .whereEqualTo("vehicleInfo.type", vehicleType.name)
                .get()
                .await()
            
            val drivers = driversSnapshot.documents
                .mapNotNull { it.toObject<Driver>() }
                .filter { driver ->
                    driver.currentLocation?.let { driverLocation ->
                        val distance = calculateDistance(
                            location,
                            LatLng(driverLocation.latitude, driverLocation.longitude)
                        )
                        distance <= radiusInMeters
                    } ?: false
                }
                .sortedBy { driver ->
                    // Sort by distance
                    driver.currentLocation?.let {
                        calculateDistance(
                            location,
                            LatLng(it.latitude, it.longitude)
                        )
                    } ?: Double.MAX_VALUE
                }
            
            Result.success(drivers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Calculate distance between two points (in meters)
     */
    private fun calculateDistance(start: LatLng, end: LatLng): Double {
        val earthRadius = 6371000.0 // meters
        
        val dLat = Math.toRadians(end.latitude - start.latitude)
        val dLng = Math.toRadians(end.longitude - start.longitude)
        
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(start.latitude)) * cos(Math.toRadians(end.latitude)) *
                sin(dLng / 2) * sin(dLng / 2)
        
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return earthRadius * c
    }
    
    /**
     * Update driver availability
     */
    suspend fun updateDriverAvailability(
        driverId: String,
        availability: DriverAvailability
    ): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_DRIVERS)
                .document(driverId)
                .update("availability", availability.name)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Upload driver document
     */
    suspend fun uploadDocument(
        driverId: String,
        documentType: String,
        uri: Uri
    ): Result<String> {
        return try {
            val fileName = "${driverId}_${documentType}_${System.currentTimeMillis()}.jpg"
            val storageRef = storage.reference
                .child("driver_documents")
                .child(driverId)
                .child(fileName)
            
            storageRef.putFile(uri).await()
            val downloadUrl = storageRef.downloadUrl.await()
            
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update driver earnings
     */
    suspend fun updateEarnings(
        driverId: String,
        amount: Double
    ): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_DRIVERS)
                .document(driverId)
                .update(
                    mapOf(
                        "earnings.totalEarnings" to FieldValue.increment(amount),
                        "earnings.todayEarnings" to FieldValue.increment(amount),
                        "earnings.weekEarnings" to FieldValue.increment(amount),
                        "earnings.monthEarnings" to FieldValue.increment(amount),
                        "earnings.pendingEarnings" to FieldValue.increment(amount)
                    )
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Withdraw earnings
     */
    suspend fun withdrawEarnings(
        driverId: String,
        amount: Double
    ): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_DRIVERS)
                .document(driverId)
                .update(
                    mapOf(
                        "earnings.pendingEarnings" to FieldValue.increment(-amount),
                        "earnings.withdrawnEarnings" to FieldValue.increment(amount)
                    )
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Observe driver location updates
     */
    fun observeDriverLocation(driverId: String): Flow<LatLng?> = callbackFlow {
        val listener = realtimeDatabase.getReference(Constants.PATH_DRIVER_LOCATIONS)
            .child(driverId)
            .addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val lat = snapshot.child("lat").getValue(Double::class.java)
                    val lng = snapshot.child("lng").getValue(Double::class.java)
                    
                    if (lat != null && lng != null) {
                        trySend(LatLng(lat, lng))
                    } else {
                        trySend(null)
                    }
                }
                
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    close(error.toException())
                }
            })
        
        awaitClose {
            realtimeDatabase.getReference(Constants.PATH_DRIVER_LOCATIONS)
                .child(driverId)
                .removeEventListener(listener)
        }
    }
    
    /**
     * Update current ride
     */
    suspend fun updateCurrentRide(
        driverId: String,
        rideId: String?
    ): Result<Unit> {
        return try {
            firestore.collection(Constants.COLLECTION_DRIVERS)
                .document(driverId)
                .update("currentRideId", rideId)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
