# Vangari Bhai

Vangari Bhai is a Dhaka-focused Android marketplace for household scrap, verified collector pickups, and community recycling campaigns.

## Features

- Seller and verified collector roles with an in-app **EN | বাংলা** toggle.
- Public timeline with fuzzy locations, material filters, campaign tags, and three post states: available, reserved, and collected.
- Community campaign hero cards and live Dhaka reference-rate ticker.
- Private deal chat, collector gate pass, address reveal control, and four-digit handover PIN.
- Collector KYC review view and an offline mock data fallback for pitch demos.

## Android architecture

The app uses Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coroutines, and `StateFlow`.

- `ui/viewmodel/MainViewModel.kt` owns role, language, and local app state.
- `ui/components/` contains the Compose screens, scaffold, header, timeline, sheets, and KYC view.
- `ui/LocalizedText.kt` exposes a composition-local translation layer so the language toggle recomposes all UI copy immediately.
- `data/repository/ScrapRepository.kt` uses Retrofit for FastAPI calls and retains local mock posts if the server is unavailable.
- `backend/` provides the FastAPI, SQLAlchemy, and PostgreSQL service.

## Setup

1. Open the project in Android Studio with JDK 17 and Android SDK 35 installed.
2. Build the app:

   ```bash
   ./gradlew assembleDebug
   ```

3. Install the generated APK from `app/build/outputs/apk/debug/`.

To run the optional API locally, create a PostgreSQL database, set `DATABASE_URL`, then run:

```bash
cd backend
python -m pip install -r requirements.txt
uvicorn main:app --reload
```

Android emulators use `http://10.0.2.2:8000/` by default. The app keeps its local mock data when that service is offline.
