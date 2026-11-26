# MediScan Android Application

MediScan is a native Android application built with **Jetpack Compose**, **Kotlin**, **CameraX**, and **Google ML Kit** for real-time verification of medicine authenticity, counterfeit detection, and safety alerts.

## Tech Stack & Architecture
- **Language**: Kotlin 1.9.24 / Java 17
- **UI Toolkit**: Jetpack Compose with Material 3 (modern slate & teal dark theme)
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern + Clean Architecture
- **Camera & Scanning**: CameraX 1.3.4 + Google ML Kit Barcode Scanning (QR Code, Data Matrix, Code 128, EAN-13, UPC)
- **Networking**: Retrofit 2.11.0 + OkHttp 4.12.0 with Logging Interceptor & Bearer Auth Interceptor
- **Data Persistence**: AndroidX DataStore Preferences (Secure JWT token & user session management)
- **Asynchronous**: Kotlin Coroutines & StateFlow / SharedFlow
- **Image Loading**: Coil Compose 2.6.0
- **Navigation**: Jetpack Navigation Compose

---

## Project Structure
```
mediscan-android/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/mediscan/
│       │   ├── data/
│       │   │   ├── api/          # Retrofit, ApiService, AuthInterceptor
│       │   │   ├── datastore/    # DataStore Preferences TokenManager
│       │   │   ├── dto/          # Data transfer objects for Auth, Verify, Scans, Reports, Alerts
│       │   │   └── repository/   # Repositories mediating network & storage
│       │   ├── navigation/       # Type-safe Screen routes & NavHost graph
│       │   ├── ui/
│       │   │   ├── alerts/       # Safety alerts screen & ViewModel
│       │   │   ├── auth/         # Login & Register screens & ViewModel
│       │   │   ├── components/   # Common components & StatusBadge
│       │   │   ├── history/      # Scan history screen & ViewModel
│       │   │   ├── home/         # Dashboard home screen
│       │   │   ├── manual/       # Manual verification entry screen
│       │   │   ├── report/       # Suspicious medicine report screen & photo picker
│       │   │   ├── result/       # Verification result screen with detailed breakdown
│       │   │   ├── scanner/      # CameraX live preview & ML Kit BarcodeAnalyzer
│       │   │   └── theme/        # Colors, Typography, and MediScanTheme
│       │   ├── utils/            # Constants & Resource wrapper
│       │   ├── viewmodel/        # VerificationViewModel & ViewModelFactory
│       │   └── MainActivity.kt   # Root ComponentActivity
│       └── res/                  # Strings, colors, styles
├── gradle/wrapper/               # Gradle wrapper 8.7
├── build.gradle.kts              # Root project build script
├── settings.gradle.kts           # Module & repository configuration
├── gradle.properties             # Build environment properties
└── local.properties              # Android SDK path configuration
```

---

## Configuration & Base URL
The backend API base URL is defined in `Constants.kt`:
```kotlin
const val BASE_URL = "http://10.0.2.2:5000/api/"
```
- **Android Emulator**: `http://10.0.2.2:5000/api/` connects automatically to localhost on the host development machine.
- **Physical Device**: Connect phone and computer to the same Wi-Fi network and change `10.0.2.2` to your computer's local IP address (e.g. `http://192.168.1.5:5000/api/`).
- **Production Server**: Replace with your deployed HTTPS API domain.

---

## Build & Test Instructions

### Prerequisites
- JDK 17
- Android SDK installed with `platforms;android-35` and `build-tools;35.0.0`

### Build Debug APK
Run via PowerShell or Command Prompt:
```powershell
cd C:\MediScan\mediscan-android
.\gradlew.bat assembleDebug
```
The compiled debug APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

### Install & Run on Device / Emulator
```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```
Or open the project in **Android Studio** and click **Run**.
