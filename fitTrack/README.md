# FitTrack – Android Step Tracker

A production-grade Android fitness app built with **Kotlin + Jetpack Compose + Material 3**.

---

## 📱 Features

| Feature | Details |
|---|---|
| **Step Counting** | Uses `Sensor.TYPE_STEP_COUNTER` (battery-efficient), falls back to `TYPE_STEP_DETECTOR`, then accelerometer |
| **Distance** | Calculated from steps × stride length; refined via GPS `FusedLocationProviderClient` |
| **Calories** | MET-based calculation; personalised to weight/activity type |
| **Heart Rate** | `Sensor.TYPE_HEART_RATE` (Wear OS / select phones); shows zone (Fat Burn / Cardio / Peak) |
| **Cadence** | Steps-per-minute calculated from `TYPE_STEP_DETECTOR` timestamps |
| **Pace** | Real-time min/km; computed from elapsed time + distance |
| **Charts** | MPAndroidChart — 7-day bar, hourly area, weekly line charts |
| **Background** | Foreground service with persistent notification; survives screen-off |
| **Persistence** | Room database: sessions, daily summaries, hourly steps, heart rate samples |
| **Profile** | Weight, height, age, gender; personalises calorie & stride calculations |
| **Widget** | Home-screen widget showing today's step count + progress ring |
| **Goals** | Configurable daily step/calorie/distance goals with progress bars |
| **History** | Full session log with delete capability |
| **Midnight Reset** | `AlarmManager` schedules daily counter reset; re-schedules after reboot |

---

## 🏗️ Architecture

```
com.fittrack.app
├── FitTrackApplication.kt          ← Initialises DB + Repository
├── models/
│   └── Models.kt                   ← Data classes, enums (StepSession, DailySummary, etc.)
├── data/
│   └── FitTrackDatabase.kt         ← Room DB with 5 entities + 5 DAOs
├── repository/
│   └── FitTrackRepository.kt       ← Single source of truth
├── service/
│   └── TrackingService.kt          ← Foreground service: sensors + location
│       BootReceiver                ← Re-arm midnight alarm on reboot
│       MidnightResetReceiver       ← Nightly alarm
├── viewmodel/
│   └── MainViewModel.kt            ← StateFlows, actions, formatting helpers
├── utils/
│   └── Calculators.kt              ← Calorie / Distance / Pace calculators
└── ui/
    ├── SplashActivity.kt
    ├── MainActivity.kt             ← Sets Compose content; requests permissions
    ├── theme/Theme.kt              ← Material 3 dark/light colour schemes
    ├── components/Components.kt    ← StepRing, GoalProgressRow, LiveMetricCard, etc.
    ├── widget/StepWidgetProvider   ← Home-screen widget
    └── screens/
        ├── MainScaffold.kt         ← BottomNavigationBar
        ├── DashboardScreen.kt      ← Live tracking, step ring, controls
        ├── StatsScreen.kt          ← MPAndroidChart visualisations
        └── HistoryAndProfile.kt    ← Session history + user profile editor
```

---

## 📡 Sensor Strategy

```
1. Sensor.TYPE_STEP_COUNTER   → most accurate, hardware-debounced, persists across reboots
   └─ baseline subtraction per session (counter is global since last reboot)
2. Sensor.TYPE_STEP_DETECTOR  → fires per step; used for cadence calculation
3. Accelerometer fallback     → peak-detection algorithm for devices with no step sensor
```

**Heart Rate** (`Sensor.TYPE_HEART_RATE`) is available on:
- Pixel Watch / Samsung Galaxy Watch (Wear OS)
- Some Samsung Galaxy phones (S-series)
- OnePlus, Xiaomi Mi-series

**GPS** uses `FusedLocationProviderClient` with:
- `Priority.PRIORITY_HIGH_ACCURACY`
- 5-second intervals, minimum 5-metre displacement
- Jitter filtering (distances < 1 m discarded)

---

## 🔒 Permissions

| Permission | Purpose | Android |
|---|---|---|
| `ACTIVITY_RECOGNITION` | Step sensor access | API 29+ |
| `ACCESS_FINE_LOCATION` | GPS distance | All |
| `BODY_SENSORS` | Heart rate sensor | API 31+ |
| `FOREGROUND_SERVICE` | Keep service alive | All |
| `FOREGROUND_SERVICE_HEALTH` | Health foreground type | API 34 |
| `POST_NOTIFICATIONS` | Live tracking notification | API 33+ |
| `RECEIVE_BOOT_COMPLETED` | Restore alarm after reboot | All |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- Minimum device: Android 8.0 (API 26)

### Build

```bash
git clone https://github.com/your-org/fittrack.git
cd fittrack
./gradlew assembleDebug
```

Install on device:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Run Tests

```bash
./gradlew test                          # Unit tests
./gradlew connectedAndroidTest          # Instrumented tests
```

---

## 📊 Database Schema

```sql
step_sessions         -- one row per tracked session
daily_summaries       -- aggregated per calendar day (y/m/d PK)
hourly_steps          -- per-hour breakdown (epochDay + hour PK)
user_profile          -- single row (id=1)
heart_rate_samples    -- timestamped BPM readings per session
```

Room migration from v1→v2 adds `hourly_steps` table without wiping data.

---

## 🔋 Battery Optimisation

- `TYPE_STEP_COUNTER` runs in hardware; **zero CPU cost** when screen off
- GPS uses batched updates (5-second intervals) to minimise radio wake-ups  
- Foreground service uses `SENSOR_DELAY_NORMAL` (not FASTEST)
- `WorkManager` not needed — step counter persists through process death

---

## 🧪 Testing Coverage

- `CalorieCalculatorTest` – 4 unit tests for calorie formula
- `DistanceCalculatorTest` – 5 unit tests for distance / formatting
- `PaceCalculatorTest` – 4 unit tests for pace calculation / formatting
- Room in-memory DB tests (add with `room-testing` artifact)

---

## 📝 Licence

MIT © 2024 FitTrack
