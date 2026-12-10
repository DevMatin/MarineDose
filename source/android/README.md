# MarineDose Android

Native Android app for the MarineDose controller (Kotlin, Jetpack Compose).

## Build

```bash
export JAVA_HOME=<path-to-jdk-17>
export ANDROID_HOME=<path-to-android-sdk>
./gradlew :app:assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. Release signing is not configured in the repository.

Contract tests:

```bash
cd android-api-contract && ../gradlew test
```

## Projects

- `app/`: Android app (`com.marinedose.app`)
- `android-api-contract/`: API models, validation, and Retrofit client (`com.marinedose.api`), included as a composite build

## Requirements

- Minimum SDK 26, target/compile SDK 36
- Java 17
