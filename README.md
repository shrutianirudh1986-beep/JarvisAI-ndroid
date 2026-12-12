# J.A.R.V.I.S. — Just A Rather Very Intelligent System

**Current state: Phase 1 (foundation).** The app connects securely to your backend and reports its
status. It does not chat, listen or see yet. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

> The Android code in this release has **not been compiled yet**. The backend and the pure Kotlin
> logic have been tested. The first build below is the real check for the app.

## Get a debug APK

**Option A — GitHub (no Android Studio needed)**
1. Create a private repository and push this folder to it.
2. Open **Actions → build**. When it finishes, download `jarvis-preview-apk` (smaller and faster, best for low-end phones) and unzip it.
3. Copy `app-preview.apk` to the phone and open it (allow installing from that source).

Each CI build is signed with a new debug key, so uninstall the old app before installing a newer one.

**Option B — Android Studio**
1. Open this folder in a current Android Studio and let it sync. Install SDK platform 37.1 if asked.
2. Run the `app` configuration on a phone with Android 8.0 or newer.
3. From a terminal: `./gradlew :core:domain:test :app:assembleDebug`
   (APK in `app/build/outputs/apk/debug/`).

## Run the backend

Python 3.11 or newer.

```bash
cd backend
python -m venv .venv
source .venv/bin/activate          # Windows: .venv\Scripts\activate
pip install -r requirements-dev.txt
cp .env.example .env               # fill in APP_ACCESS_TOKEN (32+ characters)
python -m pytest -q
uvicorn --factory app.main:create_app --host 0.0.0.0 --port 8000
```

`GEMINI_API_KEY` is optional until Phase 3. Create one in Google AI Studio.

## Connect the app

In **Connection settings** enter the address and the same access token.

| Where the app runs | Address |
|---|---|
| Emulator | `http://10.0.2.2:8000` |
| Phone on the same Wi-Fi (debug or preview build) | `http://<computer's LAN IP>:8000` |
| Anywhere / release build | `https://your-domain` |

Plain HTTP sends the token unencrypted, so use it only on a network you trust.

## Release APK

Release signing is set up in Phase 10. Until then, use debug or preview builds.
Never commit a keystore or `.env`.
