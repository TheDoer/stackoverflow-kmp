# StackOverflow KMP

A Kotlin Multiplatform app that searches Stack Overflow and shows questions with their answers. Android uses Compose, iOS uses SwiftUI. The business logic lives in the shared module so both platforms render the same state.

## Screenshots

### Android

| Search | Detail |
|--------|--------|
| ![Android Search](screenshots/android_search.png) | ![Android Detail](screenshots/android_detail.png) |

### iOS

| Search | Detail |
|--------|--------|
| ![iOS Search](screenshots/ios_search.png) | ![iOS Detail](screenshots/ios_detail.png) |

## Download

### Android

Download the APK from the [releases](releases/) folder:

- [StackOverflow-debug.apk](releases/StackOverflow-debug.apk) - debug build with LeakCanary
- [StackOverflow-release.apk](releases/StackOverflow-release.apk) - signed release build

Or build from source (see Running it below).

### iOS

iOS requires building from source. See the iOS section under Running it.

## Architecture

![Architecture](docs/architecture.png)

The shared module has three layers: data, domain, and presentation. Domain has no Ktor or serialization imports, it just defines the models and use cases. The state holders live in presentation and expose a `StateFlow` per screen. The platform apps collect that state and forward user actions back. They don't do logic.

## Why I built it this way

**State holders in shared, not platform ViewModels.** The holders are plain Kotlin with no AndroidX dependency. Each platform owns the coroutine scope through its own ViewModel. The cost is a small wrapper on each side that mostly forwards calls, but the business logic is tested once in commonTest.

**kotlin-inject for DI.** The graph is built at compile time so a missing binding fails the build instead of crashing at runtime. KSP setup is more work than Koin but the safety is worth it.

**HTML parsing in shared code.** Stack Overflow returns HTML in bodies. I parse it into typed blocks (paragraph, code, image) in shared code so both apps render the same content and the parser is tested in commonTest. iOS doesn't need WebKit to show text.

**Network check before the API call.** The use case checks connectivity and returns NetworkUnavailable before making the request. The screen shows a custom dialog instead of a generic error.

**Pagination deduplication.** Search is sorted by activity so a question can shift pages while scrolling. Appended results are deduplicated by question ID to prevent Compose from crashing on duplicate keys.

## Running it

### Android

Open in Android Studio and run `androidApp`. Or from terminal:

```bash
./gradlew :androidApp:assembleDebug
```

APK lands at `androidApp/build/outputs/apk/debug/StackOverflow-v{version}-debug.apk`. Debug builds include LeakCanary.

For a signed release build:

```bash
./gradlew :androidApp:assembleRelease
```

Release APK lands at `androidApp/build/outputs/apk/release/StackOverflow-v{version}-release.apk`.

Versioning is automatic: versionName comes from the latest git tag (e.g. `v1.0.0`), versionCode is the commit count.

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run `iosApp` on a simulator or device.

**Requirements:**

- Xcode 15 or later
- JDK 17 or 21 (for compiling the shared Kotlin framework)

**Setup:**

1. Clone the repository
2. Open `iosApp/iosApp.xcodeproj` in Xcode
3. Select a simulator or your device
4. Click Run

The build phase compiles the shared Kotlin framework with Gradle. The script looks for Android Studio's JDK at `/Applications/Android Studio.app/Contents/jbr/Contents/Home`. If you don't have Android Studio, set `JAVA_HOME` to your JDK installation:

```bash
export JAVA_HOME=/path/to/your/jdk
```

**Troubleshooting:**

- If the build fails with a Java error, verify `JAVA_HOME` is set correctly
- First build takes longer because Gradle downloads dependencies and compiles the shared framework
- Subsequent builds are faster due to Gradle caching

## Tests

```bash
./gradlew :shared:allTests
```

Covers use cases, state holders, and the HTML parser. Tests use fakes for the repository and network monitor. No network calls.

## CI

GitHub Actions runs on push and PR to main and develop:

1. Runs `./gradlew :shared:allTests` and uploads test reports
2. Builds debug APK and uploads it
3. Builds signed release APK if secrets are configured

iOS builds are not in CI. I run those from Xcode.

## API

Stack Exchange 2.3. The brief showed 2.2 but the endpoints are the same and 2.3 is current.

- `GET /2.3/search/advanced` - search questions by title
- `GET /2.3/questions/{id}/answers` - fetch answers for a question

The search endpoint returns question bodies with `filter=withbody`, so the detail screen already has the question. Only the answers need a second call.

Search fires on submit, not on keystroke. No debounce needed and the anonymous quota doesn't get spent while typing.

## Scope cuts

These are intentional cuts for a time-boxed assessment:

- Answers pagination stops at 100, doesn't follow has_more
- No disk cache
- No API key, runs on anonymous quota

## Tech stack

- **shared**: Kotlin 2.1, Coroutines, Ktor, kotlinx.serialization, kotlin-inject
- **android**: Compose, Material 3, Coil, Navigation Compose
- **ios**: SwiftUI, SKIE for StateFlow collection
- **build**: Gradle 8.9, KSP
- **ci**: GitHub Actions

## Git strategy

develop is the working branch. main is release. Features go to develop through PRs, then develop merges to main.
