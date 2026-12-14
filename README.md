# Hospital Patient App

Native Android patient app built with Kotlin, Jetpack Compose, and a **bundled device-local SQLite backend**.

## Standalone Android mode (current)

The Android app no longer calls a remote API. Its local backend is packaged in the APK and runs in-process using Android SQLite. No PC, internet connection, Python installation, FastAPI server, or cloud hosting is required for the current demo.

### Demo sign-in

- Mobile number: `9876543210`
- OTP: `123456`

The demo account and sample doctors/medical record are created automatically when the app first opens its local database. Login is deliberately restricted to this demo account for now; this is not production OTP delivery.

### Data behavior

- Patient data is stored in the app's private SQLite database on the device.
- The login session is retained until the user explicitly logs out.
- Uninstalling the app or clearing its app data removes the local database.
- Data is **not synchronized** with another phone or hospital staff device. A shared multi-device system will require a hosted backend later.

## Build

Open the project in Android Studio and sync Gradle, or build a debug APK with Gradle 8.9 and JDK 17:

```shell
gradle assembleDebug
```

The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds the debug APK on pushes to `main` or `master`, pull requests, and manual workflow runs. It uploads the `hospital-patient-debug-apk` artifact.

## Future FastAPI backend

The existing `backend/` Python/FastAPI source is retained in this repository for later integration. It is not packaged or started by the current Android APK. The separate `Hospital-Backend` repository is not changed by this work.
