# Shree Bake Bihari Library — Android App

Native Android application (Kotlin + Jetpack Compose + Material 3 + Firebase Firestore + Google Sign-In) for managing the 80-seat library floor plan, live GPS attendance, fee approvals, notices, and AI Study Mentor.

- **Admin Account:** `rohitprajspati4@gmail.com` (Google Sign-In)
- **Library GPS Location:** `26.563462, 78.807245` (`HR73+3V6, Ambedkar Nagar, Bhind, Madhya Pradesh 477001`, 100m radius)

## Build Debug APK via GitHub Actions (One-Time Setup)

Keep this repository **Private**. For security, Firebase config and signing keystore files are intentionally **not** committed to GitHub — add them once as **Repository secrets**:

1. Open **Settings → Secrets and variables → Actions → Repository secrets → New repository secret**.
2. Add **`GOOGLE_SERVICES_JSON`**
   - Copy the full contents of `app/google-services.json` from AI Studio and paste it as the secret value.
3. Add **`DEBUG_KEYSTORE_BASE64`**
   - Copy the full contents of `debug.keystore.base64` from AI Studio and paste it as the secret value.
   - This keeps the exact SHA-1/SHA-256 fingerprint registered in Firebase so Google Sign-In works immediately on all 80 student phones and future APK updates install cleanly over existing versions.
4. Go to **Actions → Build Android APK → Run workflow** (or push to `main`).
5. Wait ~3–4 minutes for the green checkmark, open **Artifacts**, and download **`ShreeBakeBihariLibrary-APK`**.

> Make sure both secrets are created under **Repository secrets** (not Environment secrets) with exact uppercase names.

## Install on Admin & Student Phones

1. Extract `app-debug.apk` from the downloaded `.zip`.
2. Share `app-debug.apk` through your **WhatsApp group** or **Google Drive**.
3. On each Android phone, tap the APK, allow **Install unknown apps** if prompted, and tap **Install**.
4. Students sign in with their own Gmail via **Sign in with Google**. Admin signs in with **`rohitprajspati4@gmail.com`**. All seats, attendance, fees, and notices stay synced live in Firebase Cloud.
