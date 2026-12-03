# StackOverflow KMP

A Kotlin Multiplatform app that searches Stack Overflow and shows questions with their answers. Android uses Compose, iOS uses SwiftUI. The business logic lives in the shared module so both platforms render the same state.

## Functional requirements

- Search Stack Overflow questions by keyword or phrase
- Display question list with title, body preview, and author
- Navigate to question detail with full body and answers
- Network connectivity detection with custom error dialog
- Portrait layout that scales across all device sizes
- Sharing of business logic between Android and iOS

## Non-functional requirements

- Accessibility labels for VoiceOver and TalkBack
- Dynamic font support respecting system text size settings
- LeakCanary integration to detect retain cycles in debug builds
- CI pipeline for automated app releases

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

- [StackOverflow-v1.2.0-debug.apk](releases/StackOverflow-v1.2.0-debug.apk) - debug build with LeakCanary
- [StackOverflow-v1.2.0-release.apk](releases/StackOverflow-v1.2.0-release.apk) - signed release build

Or build from source (see Running it below).

### iOS

iOS requires building from source. See the iOS section under Running it.

## Architecture

![Architecture](docs/architecture.png)

I followed Clean Architecture with MVVM and unidirectional data flow. The shared module has three layers: data, domain, and presentation. Domain has no Ktor or serialization imports, it just defines the models and use cases. The state holders live in presentation and expose a `StateFlow` per screen. The platform apps collect that state and forward user actions back. They don't do logic.

## Why I built it this way

**State holders in shared, not platform ViewModels.** The holders are plain Kotlin with no AndroidX dependency. Each platform owns the coroutine scope through its own ViewModel. The cost is a small wrapper on each side that mostly forwards calls, but the business logic is tested once in commonTest.

**kotlin-inject for DI.** The graph is built at compile time so a missing binding fails the build instead of crashing at runtime. KSP setup is more work than Koin but the safety is worth it.

**HTML parsing in shared code.** Stack Overflow returns HTML in bodies. Rather than embed a WebView (heavy, poor accessibility, no native styling), I parse the HTML into typed blocks (paragraph, code, image) in shared code. Both platforms render these blocks with native components, the parser is tested in commonTest, and iOS doesn't need WebKit.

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

The Xcode build phase runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode` to compile the shared framework. Gradle 8.9 has to run on JDK 17 or 21. Android Studio's current bundled runtime is Java 25 (`25.0.4.1`). Gradle's embedded Kotlin compiler cannot parse that version string and fails with `IllegalArgumentException: 25.0.4.1`, which is all Xcode shows. The script skips a JDK newer than 21 and picks 17 or 21 from `JAVA_HOME`, `/usr/libexec/java_home`, or `~/.gradle/jdks`.

This was the hardest part of the project. It looks like a Kotlin/Native or Xcode failure, but the build dies while compiling the Gradle scripts, before any Swift or Kotlin/Native code is compiled.

If you build from the terminal, point `JAVA_HOME` at a JDK 21 install. The Xcode script does this on its own.

```bash
export JAVA_HOME=/path/to/jdk-21
```

The first build is slow because Gradle downloads dependencies and compiles the shared framework. Later builds use the Gradle cache.

## Tests

### Unit Tests

```bash
./gradlew :shared:allTests
```

Covers use cases, state holders, and the HTML parser. Tests use fakes for the repository and network monitor. No network calls.

### UI Tests (Android)

```bash
./gradlew :androidApp:connectedDebugAndroidTest
```

Compose UI tests for the search screen. Requires a connected device or emulator running API 34 or lower. API 35+ has a known Espresso compatibility issue with InputManager reflection.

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

## Known limitations

- Answers limited to 100 per question. The Stack Exchange API caps page size at 100 items. Most questions have fewer answers than that, so I didn't add pagination for answers.
- No caching. Users search for different questions each time, and answers change as new ones get posted or voted. Caching stale results didn't seem worth the complexity.
- iOS CI missing. Android builds in GitHub Actions, but iOS builds are manual from Xcode.

## Tech stack

- **shared**: Kotlin 2.1, Coroutines, Ktor, kotlinx.serialization, kotlin-inject
- **android**: Compose, Material 3, Coil, Navigation Compose
- **ios**: SwiftUI, SKIE for StateFlow collection
- **build**: Gradle 8.9, KSP
- **ci**: GitHub Actions

## Git strategy

develop is the working branch. main is release. Features go to develop through PRs, then develop merges to main.
