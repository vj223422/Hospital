# Hospital Patient App

A native Android starter app for one hospital, built with Kotlin and Jetpack Compose, plus a FastAPI backend that stores data in SQLite.

## Current screen

The app starts on a mobile number sign-in screen. The API provides OTP sign-in, patient records, doctor listings, and appointment booking. The Android screen is not connected to the API yet.

The hospital name and branding are placeholders and can be replaced with the hospital's details.

## Build

Open the project in Android Studio and sync Gradle, or build a debug APK with Gradle 8.9 and JDK 17:

```shell
gradle assembleDebug
```

The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions runs the same build on pushes to `main` or `master`, pull requests, and manual workflow runs. It uploads the debug APK as the `hospital-patient-debug-apk` artifact.

## Backend

The backend is in `backend/` and uses SQLCipher-encrypted SQLite. To run it locally with Python 3.11 or newer:

```shell
cd backend
python -m venv .venv
# Activate the virtual environment, then:
pip install -r requirements.txt
python seed_demo.py
uvicorn app:app --reload
```

The API documentation is available at `https://127.0.0.1:8000/docs`. The API requires HTTPS in every environment. For local development, create a local certificate and key (for example with `openssl req -x509 -newkey rsa:2048 -nodes -keyout dev-key.pem -out dev-cert.pem -days 365 -subj "/CN=localhost"`), then run `uvicorn app:app --reload --ssl-certfile dev-cert.pem --ssl-keyfile dev-key.pem`. A self-signed certificate is for local development only. Request an OTP at `POST /auth/request-otp`; the code is printed in the server console. Seed a demo patient first. The local development database key is fixed and is only for demo data. OTP requests are disabled outside development until an SMS provider is configured.

The API requires unique `APP_SECRET` and `DATABASE_KEY` values, each at least 32 bytes, outside development. Keep both in a secrets manager, never in source control or the APK. For direct TLS, start Uvicorn with `--ssl-certfile /path/fullchain.pem --ssl-keyfile /path/privkey.pem`. Behind a TLS reverse proxy, enable Uvicorn proxy headers and set `--forwarded-allow-ips` to that proxy's exact IP so the API can verify the original HTTPS scheme. Use encrypted backups and restrict database file access. Existing unencrypted SQLite files need a controlled migration before they can be opened with SQLCipher.

The main endpoints are `POST /auth/request-otp`, `POST /auth/verify-otp`, `GET /patient/me`, `GET /patient/records`, `GET /doctors`, `GET /appointments`, and `POST /appointments`. HTTPS encrypts the full HTTP request and response in transit. OTP verification returns a seven-day HS256 JWT; the token is signed, not itself encrypted, and is transported only over HTTPS outside development.
