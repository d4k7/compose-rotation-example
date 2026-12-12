# Rotation lab

Companion to [Why My Android Application Forgot Everything When I Rotated My Phone](https://badassdave.com/posts/android-compose-rotation/) on badassdave.

One synthetic reading per second, two ways to remember the last 60. Both views run at once. Switching chips changes only which list you see. No sensors, network, storage, or permissions are required.

## Run

Use JDK 17 or 21, Android SDK Platform 36, Build Tools 35.0.0 and an API 26+ phone or emulator. Set ANDROID_HOME to the SDK directory or configure sdk.dir in local.properties. Open this directory in Android Studio or connect one device and run:

```sh
./gradlew installDebug
adb shell am start -n dev.example.rotation/.MainActivity
```

Use gradlew.bat on Windows. The first build downloads Gradle and the dependencies.

## Try it

1. Start in Broken mode, wait for at least three rows, then tap Pause.
2. Rotate the phone with auto-rotate enabled. The list goes empty. If the device handles rotation without recreating the Activity, use the instrumentation test below.
3. Tap Fixed. The original IDs and values are still there. Rotate back and check again.
4. Resume and rotate repeatedly. Each new ID should appear once in descending order. After 60 readings, each new row displaces the oldest.

The Activity owns a StreamModel through by viewModels(). Its coroutine emits numbered events with no replay and also updates a StateFlow snapshot. Broken accumulates events inside remember and loses the list on recreation. Fixed renders the snapshot. The chip choice uses rememberSaveable. Finishing the Activity or killing the process ends this in-memory session.

## Test

```sh
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

The JVM tests check immutable updates and eviction. Instrumentation pauses the source to isolate recreation, then exercises repeated recreation with a live stream. ActivityScenario.recreate() tests the lifecycle boundary independently of device rotation settings. Repeat the manual steps to exercise actual orientation changes.
