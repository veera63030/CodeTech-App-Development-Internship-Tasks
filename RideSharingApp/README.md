# Ride Sharing App - Complete Android Application

## 🚗 Overview
A full-featured ride-sharing Android application with real-time location tracking, ride requests, driver matching, and payment integration.

## ✨ Features

### User Features
- **User Authentication** (Email/Password, Google Sign-In, Phone OTP)
- **Real-time Location Tracking** with Google Maps
- **Ride Booking** with fare estimation
- **Multiple Ride Types** (Economy, Premium, Shared)
- **Driver Tracking** in real-time
- **Ride History** and receipts
- **Ratings & Reviews** for drivers
- **In-app Chat** with drivers
- **Multiple Payment Methods** (Card, Wallet, Cash)
- **Promo Codes** and discounts
- **Saved Locations** (Home, Work, Favorites)
- **Ride Scheduling** for future trips
- **SOS Emergency Button**

### Driver Features
- **Driver Registration** with document verification
- **Accept/Reject Ride Requests**
- **Navigation to Pickup/Drop-off**
- **Earnings Dashboard**
- **Availability Toggle** (Online/Offline)
- **Trip History** and analytics
- **In-app Navigation**

### Admin Features
- **User/Driver Management**
- **Ride Monitoring**
- **Fare Configuration**
- **Analytics Dashboard**

## 🏗️ Architecture

### Technology Stack
- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **Backend**: Firebase (Firestore, Authentication, Storage, Cloud Functions)
- **Maps**: Google Maps SDK
- **Networking**: Retrofit + OkHttp
- **Dependency Injection**: Hilt/Dagger
- **Image Loading**: Glide
- **Real-time Communication**: Firebase Realtime Database
- **Push Notifications**: Firebase Cloud Messaging (FCM)

### Project Structure
```
app/
├── data/
│   ├── model/          # Data models
│   ├── repository/     # Repository pattern
│   └── api/           # API interfaces
├── ui/
│   ├── auth/          # Authentication screens
│   ├── user/          # User screens
│   ├── driver/        # Driver screens
│   └── common/        # Shared UI components
├── viewmodel/         # ViewModels
├── utils/             # Utility classes
└── service/           # Background services
```

## 📋 Prerequisites

### 1. Google Maps API Key
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing
3. Enable these APIs:
   - Maps SDK for Android
   - Places API
   - Directions API
   - Geocoding API
   - Distance Matrix API
4. Create API Key with Android app restrictions

### 2. Firebase Setup
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project
3. Add Android app with your package name
4. Download `google-services.json`
5. Enable Authentication methods (Email, Google, Phone)
6. Create Firestore Database
7. Set up Storage for profile images and documents
8. Configure FCM for notifications

### 3. Payment Gateway (Optional)
- Stripe/Razorpay API keys for payment processing

## 🚀 Setup Instructions

### Step 1: Clone and Configure
```bash
git clone <repository-url>
cd RideSharingApp
```

### Step 2: Add Configuration Files

#### `local.properties`
```properties
sdk.dir=/path/to/android/sdk
MAPS_API_KEY=your_google_maps_api_key
```

#### `google-services.json`
- Place in `app/` directory (downloaded from Firebase)

### Step 3: Update Firebase Configuration
In `app/build.gradle`, verify:
```gradle
apply plugin: 'com.google.gms.google-services'
```

### Step 4: Build and Run
```bash
./gradlew clean build
```

## 📱 Firebase Structure

### Firestore Collections

#### users
```json
{
  "userId": "string",
  "name": "string",
  "email": "string",
  "phone": "string",
  "profileImage": "string (URL)",
  "userType": "USER/DRIVER",
  "rating": "double",
  "totalRides": "int",
  "createdAt": "timestamp",
  "savedLocations": {
    "home": "LatLng",
    "work": "LatLng"
  },
  "walletBalance": "double"
}
```

#### drivers
```json
{
  "driverId": "string",
  "userId": "string",
  "vehicleInfo": {
    "type": "ECONOMY/PREMIUM",
    "model": "string",
    "plateNumber": "string",
    "color": "string",
    "year": "int"
  },
  "documents": {
    "license": "string (URL)",
    "insurance": "string (URL)",
    "registration": "string (URL)"
  },
  "isApproved": "boolean",
  "isOnline": "boolean",
  "currentLocation": "GeoPoint",
  "rating": "double",
  "totalRides": "int",
  "earnings": "double"
}
```

#### rides
```json
{
  "rideId": "string",
  "userId": "string",
  "driverId": "string",
  "pickupLocation": {
    "lat": "double",
    "lng": "double",
    "address": "string"
  },
  "dropoffLocation": {
    "lat": "double",
    "lng": "double",
    "address": "string"
  },
  "rideType": "ECONOMY/PREMIUM/SHARED",
  "status": "REQUESTED/ACCEPTED/ARRIVED/STARTED/COMPLETED/CANCELLED",
  "fare": "double",
  "distance": "double",
  "duration": "int",
  "paymentMethod": "CARD/CASH/WALLET",
  "createdAt": "timestamp",
  "startedAt": "timestamp",
  "completedAt": "timestamp",
  "rating": "int",
  "review": "string"
}
```

#### active_rides (Real-time Database)
```json
{
  "rideId": {
    "driverLocation": {
      "lat": "double",
      "lng": "double",
      "bearing": "float"
    },
    "eta": "int",
    "lastUpdated": "timestamp"
  }
}
```

### Security Rules

#### Firestore Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == userId;
    }
    
    match /drivers/{driverId} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == resource.data.userId;
    }
    
    match /rides/{rideId} {
      allow read: if request.auth != null && 
        (request.auth.uid == resource.data.userId || 
         request.auth.uid == resource.data.driverId);
      allow create: if request.auth != null;
      allow update: if request.auth != null && 
        (request.auth.uid == resource.data.userId || 
         request.auth.uid == resource.data.driverId);
    }
  }
}
```

## 🔧 Configuration

### Fare Calculation
Located in `app/src/main/java/com/ridesharing/utils/FareCalculator.kt`

Base formula:
```
Fare = Base Fare + (Distance * Per KM Rate) + (Time * Per Minute Rate)
```

Customize rates in Firebase Remote Config or hardcode:
```kotlin
BASE_FARE_ECONOMY = 50.0
PER_KM_ECONOMY = 12.0
PER_MINUTE_ECONOMY = 2.0
```

### Geofencing
Adjust search radius for nearby drivers in `DriverMatchingService.kt`:
```kotlin
const val DRIVER_SEARCH_RADIUS = 5000.0 // meters
```

## 🧪 Testing

### Unit Tests
```bash
./gradlew test
```

### UI Tests
```bash
./gradlew connectedAndroidTest
```

## 🔒 Security Considerations

1. **API Key Security**: Store in `local.properties`, never commit
2. **Firebase Rules**: Implement strict read/write permissions
3. **Data Encryption**: Enable Firestore encryption at rest
4. **SSL Pinning**: Implement for API calls
5. **ProGuard**: Enable code obfuscation for release builds

## 📊 Performance Optimization

1. **Location Updates**: Implement smart throttling
2. **Image Caching**: Use Glide with disk cache
3. **Pagination**: Implement for ride history
4. **Background Services**: Use WorkManager for scheduled tasks
5. **Memory Leaks**: Use LeakCanary for detection

## 🚀 Deployment

### Release Build
```bash
./gradlew assembleRelease
```

### Signing Configuration
Add to `app/build.gradle`:
```gradle
android {
    signingConfigs {
        release {
            storeFile file("keystore.jks")
            storePassword "your_store_password"
            keyAlias "your_key_alias"
            keyPassword "your_key_password"
        }
    }
}
```

## 📝 License
MIT License - See LICENSE file for details

## 🤝 Contributing
Pull requests are welcome. For major changes, please open an issue first.

## 📞 Support
For issues and questions, please create an issue in the repository.

## 🔄 Version History
- v1.0.0 - Initial release with core features
- v1.1.0 - Added ride scheduling and promo codes
- v1.2.0 - Enhanced driver matching algorithm
