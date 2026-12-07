# AI Test — Android Device Owner assistant (starter)

Kotlin/Jetpack Compose Android chat with a Room-backed local history and an OpenAI-compatible server proxy. This is a starter app; it does not claim Device Owner status and does not have unrestricted operating-system access.

## Requirements

- Android Studio with JDK 17
- Android 11 (API 30) or newer
- A backend that exposes an OpenAI-compatible `POST /v1/chat/completions` endpoint and keeps the OpenAI API key server-side

## Configure the proxy

Set a non-secret endpoint URL in your local `~/.gradle/gradle.properties` (or pass it on the command line):

```properties
AI_PROXY_URL=https://your-backend.example/v1/chat/completions
```

```bash
./gradlew :app:assembleDebug -PAI_PROXY_URL=https://your-backend.example/v1/chat/completions
```

Never put the OpenAI API key in the APK, `gradle.properties` committed to Git, or source code. The backend must authenticate clients and apply its own rate limits.

## Instrumentation runner arguments

The app Gradle module forwards the explicitly configured `android.testInstrumentationRunnerArguments.*` project properties as Android instrumentation arguments. For example:

```bash
./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.gold555a.aitest.ChatScreenInstrumentedTest \
  -Pandroid.testInstrumentationRunnerArguments.animationsScale=0
```

Supported keys: `class`, `notClass`, `package`, `size`, `annotation`, `notAnnotation`, `debug`, `log`, `coverage`, `coverageFile`, `clearPackageData`, `numShards`, `shardIndex`, `listener`, `animationsScale`, `screenOrientation`, and `timeout`.

These select/configure instrumentation tests; they are not credentials and do not grant system access. The app cannot read arbitrary applications' private data or unrestricted system logs. Device Owner enrollment requires a supported provisioning flow and is separate from instrumentation runner arguments.

## Current scope

- Compose chat UI
- Room persistence for messages
- OpenAI-compatible proxy request (no API key embedded)
- Instrumentation test scaffold and configurable runner arguments

Build and instrumentation tests should be run on an Android SDK-equipped machine or CI runner.
