# Jarvis — Personal AI Voice Assistant (Android)

Native Kotlin + Jetpack Compose Android voice assistant with Tamil, English, and Tanglish support, custom assistant naming, animated Arc-Reactor HUD, local Room memory, and device control.

## Install from GitHub Releases

1. Open the **Releases** section on the right side of this GitHub repository (or `/releases/latest`).
2. Under **Assets**, download **`app-debug.apk`** to your Android phone.
3. Tap the downloaded APK, allow **Install unknown apps** if prompted, and tap **Install**.

## Automatic APK Builds (GitHub Actions)

Every push to `main` (or manual run from the **Actions** tab) runs `.github/workflows/build-apk.yml`, builds the native Android APK directly with Gradle, and publishes `app-debug.apk` as the **Latest** GitHub Release.
