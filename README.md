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

## Update-safe APK signing

The Android application ID is fixed as `com.example.hospitalpatient`. Keep this value unchanged for all future builds. The app version code must increase for every published APK.

GitHub Actions signs every distributable debug APK with the same persistent keystore. Configure these four GitHub repository Actions secrets:

- `HOSPITAL_KEYSTORE_BASE64`: Base64-encoded contents of the persistent `hospital-patient.jks` keystore.
- `HOSPITAL_KEYSTORE_PASSWORD`: keystore password.
- `HOSPITAL_KEY_ALIAS`: key alias inside the keystore.
- `HOSPITAL_KEY_PASSWORD`: key password.

The workflow now fails instead of silently producing an APK with a temporary signing certificate when any secret is missing. Do not regenerate or replace this keystore after distributing an APK; all future updates must use the exact same signing key.

If an older APK was installed using a different or runner-generated debug certificate, Android cannot update it in place. That older installation must be removed once before installing the first APK signed with the persistent key. After that one-time migration, subsequent APKs signed with this keystore install as normal updates and retain app data.

## Future FastAPI backend

The existing `backend/` Python/FastAPI source is retained in this repository for later integration. It is not packaged or started by the current Android APK. The separate `Hospital-Backend` repository is not changed by this work.
