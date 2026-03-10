# RIDE SHARING APP - ARCHITECTURE & API DOCUMENTATION

## 📐 SYSTEM ARCHITECTURE

### High-Level Architecture
```
┌─────────────────────────────────────────────────────────────┐
│                     MOBILE APPLICATION                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │     UI       │  │  ViewModel   │  │  Repository  │      │
│  │  (Activities)│◄─┤   (Logic)    │◄─┤   (Data)     │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│         │                                      │             │
│         └──────────────┬───────────────────────┘             │
└────────────────────────┼─────────────────────────────────────┘
                         │
            ┌────────────┴────────────┐
            │                         │
    ┌───────▼────────┐       ┌───────▼────────┐
    │  FIREBASE      │       │  GOOGLE MAPS   │
    │  SERVICES      │       │     API        │
    ├────────────────┤       ├────────────────┤
    │ • Auth         │       │ • Maps SDK     │
    │ • Firestore    │       │ • Places       │
    │ • Realtime DB  │       │ • Directions   │
    │ • Storage      │       │ • Distance     │
    │ • FCM          │       │   Matrix       │
    │ • Cloud Funcs  │       └────────────────┘
    └────────────────┘
```

### MVVM Architecture Pattern
```
View (Activity/Fragment)
    ↕
ViewModel (Business Logic)
    ↕
Repository (Data Management)
    ↕
Data Source (Firebase/Local DB)
```

### Data Flow
```
User Action → View → ViewModel → Repository → Firebase
                ↑                                 ↓
                └─────── LiveData/Flow ←──────────┘
```

## 🗂️ PROJECT STRUCTURE

```
app/src/main/java/com/ridesharing/app/
├── data/
│   ├── model/              # Data classes
│   │   ├── User.kt
│   │   ├── Driver.kt
│   │   ├── Ride.kt
│   │   └── ...
│   ├── repository/         # Data access layer
│   │   ├── AuthRepository.kt
│   │   ├── RideRepository.kt
│   │   ├── DriverRepository.kt
│   │   └── UserRepository.kt
│   └── local/              # Local database (Room)
│       └── AppDatabase.kt
├── ui/
│   ├── auth/               # Authentication screens
│   ├── user/               # User screens
│   ├── driver/             # Driver screens
│   ├── common/             # Shared components
│   └── ...
├── viewmodel/              # ViewModels
│   ├── AuthViewModel.kt
│   ├── RideViewModel.kt
│   └── ...
├── service/                # Background services
│   ├── LocationTrackingService.kt
│   ├── RideTrackingService.kt
│   └── FCMService.kt
├── utils/                  # Utility classes
│   ├── AppUtils.kt
│   ├── FareCalculator.kt
│   ├── Constants.kt
│   └── PermissionUtils.kt
├── di/                     # Dependency Injection
│   └── AppModule.kt
└── RideSharingApplication.kt
```

## 🔥 FIREBASE DATA STRUCTURE

### Firestore Collections

#### 1. Users Collection
```javascript
users/{userId}
{
  userId: string,
  name: string,
  email: string,
  phone: string,
  profileImage: string,
  userType: "USER" | "DRIVER" | "BOTH",
  rating: number,
  totalRides: number,
  totalRatings: number,
  createdAt: timestamp,
  savedLocations: {
    home: {
      name: string,
      address: string,
      latitude: number,
      longitude: number
    },
    work: {...},
    favorites: [...]
  },
  walletBalance: number,
  isEmailVerified: boolean,
  isPhoneVerified: boolean,
  deviceToken: string,
  preferences: {
    language: string,
    currency: string,
    notificationsEnabled: boolean,
    locationSharingEnabled: boolean
  }
}
```

#### 2. Drivers Collection
```javascript
drivers/{driverId}
{
  driverId: string,
  userId: string,
  vehicleInfo: {
    type: "ECONOMY" | "PREMIUM" | "SUV" | "SHARED",
    model: string,
    brand: string,
    plateNumber: string,
    color: string,
    year: number,
    capacity: number
  },
  documents: {
    license: string (URL),
    licenseExpiry: timestamp,
    insurance: string (URL),
    insuranceExpiry: timestamp,
    registration: string (URL),
    registrationExpiry: timestamp,
    profilePhoto: string (URL),
    vehiclePhoto: string (URL),
    backgroundCheckStatus: "PENDING" | "APPROVED" | "REJECTED"
  },
  isApproved: boolean,
  isOnline: boolean,
  currentLocation: geopoint,
  bearing: number,
  rating: number,
  totalRides: number,
  totalRatings: number,
  earnings: {
    totalEarnings: number,
    todayEarnings: number,
    weekEarnings: number,
    monthEarnings: number,
    pendingEarnings: number,
    withdrawnEarnings: number
  },
  createdAt: timestamp,
  lastLocationUpdate: timestamp,
  currentRideId: string,
  availability: "AVAILABLE" | "BUSY" | "OFFLINE" | "ON_TRIP",
  bankDetails: {
    accountHolderName: string,
    accountNumber: string,
    bankName: string,
    ifscCode: string,
    isVerified: boolean
  }
}
```

#### 3. Rides Collection
```javascript
rides/{rideId}
{
  rideId: string,
  userId: string,
  driverId: string,
  pickupLocation: {
    name: string,
    address: string,
    latitude: number,
    longitude: number
  },
  dropoffLocation: {...},
  waypoints: [...],
  rideType: "ECONOMY" | "PREMIUM" | "SUV" | "SHARED",
  status: "REQUESTED" | "SEARCHING" | "ACCEPTED" | "DRIVER_ARRIVED" | "STARTED" | "COMPLETED" | "CANCELLED",
  fare: {
    baseFare: number,
    distanceFare: number,
    timeFare: number,
    surgeFare: number,
    serviceFee: number,
    tax: number,
    totalFare: number,
    surgeMultiplier: number
  },
  distance: number,
  estimatedDuration: number,
  actualDuration: number,
  paymentMethod: "CASH" | "CARD" | "WALLET" | "UPI",
  paymentStatus: "PENDING" | "PROCESSING" | "COMPLETED" | "FAILED",
  createdAt: timestamp,
  acceptedAt: timestamp,
  arrivedAt: timestamp,
  startedAt: timestamp,
  completedAt: timestamp,
  cancelledAt: timestamp,
  rating: number (1-5),
  review: string,
  driverRating: number,
  driverReview: string,
  cancelReason: string,
  cancelledBy: string,
  otp: string,
  promoCode: string,
  discount: number,
  tip: number,
  isScheduled: boolean,
  scheduledTime: timestamp
}
```

#### 4. Promo Codes Collection
```javascript
promo_codes/{promoId}
{
  promoId: string,
  code: string,
  discountType: "PERCENTAGE" | "FLAT" | "FIRST_RIDE",
  discountValue: number,
  minRideAmount: number,
  maxDiscount: number,
  validFrom: timestamp,
  validUntil: timestamp,
  usageLimit: number,
  usedCount: number,
  isActive: boolean,
  applicableVehicleTypes: [...],
  description: string
}
```

#### 5. Notifications Collection
```javascript
notifications/{notificationId}
{
  notificationId: string,
  userId: string,
  title: string,
  body: string,
  type: "RIDE_UPDATE" | "PAYMENT" | "PROMO" | "GENERAL",
  rideId: string,
  isRead: boolean,
  createdAt: timestamp,
  imageUrl: string
}
```

### Realtime Database Structure

```javascript
{
  "active_rides": {
    "{rideId}": {
      "driverLocation": {
        "lat": number,
        "lng": number,
        "bearing": number
      },
      "eta": number,
      "lastUpdated": timestamp
    }
  },
  "driver_locations": {
    "{driverId}": {
      "lat": number,
      "lng": number,
      "bearing": number,
      "timestamp": number
    }
  },
  "chats": {
    "{rideId}": {
      "messages": {
        "{messageId}": {
          "senderId": string,
          "message": string,
          "timestamp": number,
          "isRead": boolean
        }
      }
    }
  }
}
```

## 🔐 FIREBASE SECURITY RULES

### Firestore Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper functions
    function isAuthenticated() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    // Users collection
    match /users/{userId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated() && isOwner(userId);
      allow update: if isAuthenticated() && isOwner(userId);
      allow delete: if isAuthenticated() && isOwner(userId);
    }
    
    // Drivers collection
    match /drivers/{driverId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated();
      allow update: if isAuthenticated() && 
                      (isOwner(resource.data.userId) || 
                       request.auth.token.admin == true);
      allow delete: if request.auth.token.admin == true;
    }
    
    // Rides collection
    match /rides/{rideId} {
      allow read: if isAuthenticated() && 
                    (isOwner(resource.data.userId) || 
                     request.auth.uid == resource.data.driverId);
      allow create: if isAuthenticated();
      allow update: if isAuthenticated() && 
                      (isOwner(resource.data.userId) || 
                       request.auth.uid == resource.data.driverId);
      allow delete: if false; // Prevent deletion
    }
    
    // Promo codes collection
    match /promo_codes/{promoId} {
      allow read: if isAuthenticated();
      allow write: if request.auth.token.admin == true;
    }
    
    // Notifications collection
    match /notifications/{notificationId} {
      allow read: if isAuthenticated() && isOwner(resource.data.userId);
      allow create: if request.auth.token.admin == true;
      allow update: if isAuthenticated() && isOwner(resource.data.userId);
      allow delete: if isAuthenticated() && isOwner(resource.data.userId);
    }
  }
}
```

### Realtime Database Rules
```json
{
  "rules": {
    "active_rides": {
      "$rideId": {
        ".read": "auth != null",
        ".write": "auth != null"
      }
    },
    "driver_locations": {
      "$driverId": {
        ".read": "auth != null",
        ".write": "auth != null && auth.uid == $driverId"
      }
    },
    "chats": {
      "$rideId": {
        ".read": "auth != null",
        ".write": "auth != null"
      }
    }
  }
}
```

## 🗺️ GOOGLE MAPS API INTEGRATION

### Required APIs
1. **Maps SDK for Android**
   - Display maps
   - Show markers
   - Draw polylines
   
2. **Places API**
   - Location search
   - Autocomplete
   - Place details

3. **Directions API**
   - Route calculation
   - Turn-by-turn navigation
   - Multiple waypoints

4. **Distance Matrix API**
   - Distance calculation
   - ETA estimation
   - Fare estimation

### API Usage Examples

#### Get Directions
```kotlin
// Using Retrofit
interface DirectionsAPI {
    @GET("directions/json")
    suspend fun getDirections(
        @Query("origin") origin: String,
        @Query("destination") destination: String,
        @Query("key") apiKey: String,
        @Query("mode") mode: String = "driving"
    ): DirectionsResponse
}
```

#### Calculate Distance Matrix
```kotlin
interface DistanceMatrixAPI {
    @GET("distancematrix/json")
    suspend fun getDistanceMatrix(
        @Query("origins") origins: String,
        @Query("destinations") destinations: String,
        @Query("key") apiKey: String,
        @Query("mode") mode: String = "driving"
    ): DistanceMatrixResponse
}
```

## 📡 API ENDPOINTS (If using custom backend)

### Authentication
```
POST   /api/auth/register
POST   /api/auth/login
POST   /api/auth/logout
POST   /api/auth/refresh-token
POST   /api/auth/forgot-password
```

### User Management
```
GET    /api/users/{userId}
PUT    /api/users/{userId}
DELETE /api/users/{userId}
POST   /api/users/{userId}/upload-image
```

### Ride Management
```
POST   /api/rides
GET    /api/rides/{rideId}
PUT    /api/rides/{rideId}
DELETE /api/rides/{rideId}
GET    /api/rides/user/{userId}
GET    /api/rides/driver/{driverId}
POST   /api/rides/{rideId}/cancel
POST   /api/rides/{rideId}/rate
```

### Driver Management
```
POST   /api/drivers
GET    /api/drivers/{driverId}
PUT    /api/drivers/{driverId}
GET    /api/drivers/nearby
PUT    /api/drivers/{driverId}/location
PUT    /api/drivers/{driverId}/status
```

### Payment
```
POST   /api/payments/process
GET    /api/payments/{paymentId}
POST   /api/payments/refund
GET    /api/wallet/{userId}/balance
POST   /api/wallet/{userId}/add-funds
```

## 🔔 PUSH NOTIFICATION TYPES

### Ride Notifications
- Driver found
- Driver arriving
- Driver arrived
- Trip started
- Trip completed
- Ride cancelled

### Payment Notifications
- Payment successful
- Payment failed
- Wallet credited
- Promo code applied

### General Notifications
- New promo available
- Documents expiring soon (driver)
- Account verification complete

## 🎯 PERFORMANCE OPTIMIZATION

### Best Practices Implemented
1. **Image Loading**: Glide with caching
2. **Database Queries**: Pagination and indexing
3. **Location Updates**: Smart throttling
4. **Memory Management**: ViewModel lifecycle
5. **Background Tasks**: WorkManager
6. **Network Calls**: Coroutines with timeout
7. **UI Updates**: DiffUtil for RecyclerView

### Caching Strategy
- User profile: In-memory + SharedPreferences
- Ride history: Room database
- Driver locations: Realtime Database
- Maps tiles: Google Maps SDK caching

## 📊 ANALYTICS EVENTS

### User Events
- `screen_view`
- `user_signup`
- `user_login`
- `profile_updated`
- `location_shared`

### Ride Events
- `ride_requested`
- `ride_cancelled`
- `ride_completed`
- `driver_rated`
- `payment_completed`

### Driver Events
- `driver_registered`
- `driver_online`
- `driver_offline`
- `ride_accepted`
- `earnings_withdrawn`

## 🔒 SECURITY CONSIDERATIONS

### Implemented Security Measures
1. **API Key Protection**: local.properties
2. **SSL Pinning**: OkHttp interceptor
3. **ProGuard**: Code obfuscation
4. **Firebase Rules**: Strict access control
5. **Data Encryption**: At rest and in transit
6. **Input Validation**: All user inputs
7. **Rate Limiting**: API calls throttled

---

**Document Version:** 1.0  
**Last Updated:** February 2026  
**Maintained By:** Development Team
