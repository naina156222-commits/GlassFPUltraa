# GlassFP Ultra (Android project)

A privacy-first visual fingerprint animation simulator inspired by the screenshots supplied in the conversation.

## Compatibility
- `minSdk 29` (Android 10)
- Runs on Android 10 through Android 16. The project compiles against API 36 and targets API 35.
- Kotlin + Android Views; no third-party runtime libraries.

## Permissions
The only declared permission is `SYSTEM_ALERT_WINDOW`, used only when the user explicitly enables Floating mode. The app does **not** request Accessibility, Camera, Contacts, SMS, microphone, location, or Internet permissions. No biometric data is read or stored.

## Build
1. Install Android Studio with Android SDK Platform 36 and JDK 17.
2. Open this folder (`GlassFPUltra`) in Android Studio.
3. Allow Gradle sync to download Android Gradle Plugin 8.9.1 and Kotlin plugin 2.0.21.
4. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Important limitations of this starter build
- The scanner modes are visual simulations only; they do not unlock the device or access the real fingerprint sensor.
- The floating mode uses Android's explicit “Display over other apps” permission. The overlay can be closed with its Close control.
- Wallpaper export, importing custom GIFs, localization, draggable overlay positioning, and persistence of settings are not implemented in this first source build.
- Android 10–16 device coverage should be verified on physical devices before distribution.
