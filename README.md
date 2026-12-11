<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# iOS Launcher

Android launcher bergaya iOS dengan Compose, widget launcher, wallpaper, dan desain PDF.

View your app in AI Studio: https://ai.studio/apps/192dee9f-03b9-4d3e-8201-ecaeca4b0e64

## Build lokal

Prasyarat: Android Studio atau Android SDK command-line tools, JDK 21, Android SDK Platform 37, dan Build Tools 36.0.0.

```bash
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME=$HOME/Android/Sdk
export ANDROID_SDK_ROOT=$ANDROID_HOME
sdkmanager "platform-tools" "platforms;android-37" "build-tools;36.0.0"
yes | sdkmanager --licenses
chmod +x ./gradlew
./gradlew clean assembleDebug
```

APK debug akan dibuat di `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

Workflow [`.github/workflows/build.yaml`](.github/workflows/build.yaml) otomatis memakai JDK 21, memasang Android SDK 37 dan Build Tools 36.0.0, membuat debug keystore sementara, lalu mengunggah APK sebagai artifact `ios-launcher-debug-apk`.

Workflow berjalan pada push ke `main`/`master`, pull request, atau dapat dijalankan manual melalui `workflow_dispatch`.

## Android Studio

Buka folder proyek ini di Android Studio. File `local.properties`, `debug.keystore`, `.env`, dan folder hasil build sengaja tidak disertakan dalam source repository; semuanya dibuat lokal atau oleh workflow sesuai kebutuhan.
