# StackOverflow KMP

Kotlin Multiplatform app that searches Stack Overflow and shows questions with their answers. Android uses Compose, iOS uses SwiftUI. The business logic lives in the shared module so both platforms render the same state.

<!-- TODO: add screenshots
| Android | iOS |
|---------|-----|
| ![Search](docs/screenshots/android-search.png) | ![Search](docs/screenshots/ios-search.png) |
| ![Detail](docs/screenshots/android-detail.png) | ![Detail](docs/screenshots/ios-detail.png) |
-->

## Architecture

![Architecture](docs/architecture.png)

The shared module is split into three layers: data, domain, and presentation. Domain has no Ktor or serialization imports. The state holders live in presentation and expose a `StateFlow` per screen (SearchUiState, DetailUiState). The platform apps collect that state and forward user actions back. They don't do logic.

## Decisions

**State holders in shared, not platform ViewModels.** The holders are plain Kotlin with no AndroidX dependency. Each platform owns the coroutine scope through its own ViewModel. The cost is a small wrapper on each side that mostly forwards calls, but the business logic is tested once in commonTest.

**kotlin-inject for DI.** The graph is built at compile time so a missing binding fails the build instead of crashing at runtime. KSP setup is more work than Koin but the safety is worth it. Each platform only supplies the network monitor.

**HTML parsing in shared code.** Stack Overflow returns HTML in bodies. I parse it into typed blocks (paragraph, code, image) in shared code so both apps render the same content and the parser is tested in commonTest. iOS doesn't need WebKit to show text. Trade-off: bold, links, and lists come through as plain text.

**Network check before the API call.** The use case checks connectivity and returns NetworkUnavailable before making the request. The screen shows a dialog instead of a generic error. If the network drops mid-request the IOException still maps to the same offline state.

**Pagination deduplication.** Search is sorted by activity so a question can shift pages while scrolling. Appended results are deduplicated by question id to prevent Compose from crashing on duplicate keys.

## Run it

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

Open `iosApp/iosApp.xcodeproj` and run `iosApp` on a simulator.

The build phase compiles the shared framework with Gradle. Needs JDK 17 or 21. The script looks for Android Studio's JDK at `/Applications/Android Studio.app/Contents/jbr/Contents/Home`. If that's missing, set `JAVA_HOME` yourself.

## Tests

```bash
./gradlew :shared:allTests
```

Covers use cases, state holders, and the HTML parser. Tests use fakes for the repository and network monitor. No network calls.

## CI

GitHub Actions runs on push and PR to main and develop:

1. runs `./gradlew :shared:allTests` and uploads test reports
2. builds debug APK and uploads it
3. builds signed release APK if secrets are configured

iOS builds are not in CI. I run those from Xcode.

## API

Stack Exchange 2.3. The brief showed 2.2 but the endpoints are the same and 2.3 is current.

- `GET /2.3/search/advanced` - search questions by title
- `GET /2.3/questions/{id}` - fetch question detail
- `GET /2.3/questions/{id}/answers` - fetch answers

Search fires on submit, not on keystroke. No debounce needed and the anonymous quota doesn't get spent while typing.

## Not done

These are scope cuts for a time-boxed assessment:

- answers pagination stops at 100, doesn't follow has_more
- no disk cache
- bold, links, lists are plain text
- no API key, runs on anonymous quota

## Tech

- **shared**: Kotlin 2.1, Coroutines, Ktor, kotlinx.serialization, kotlin-inject
- **android**: Compose, Material 3, Coil, Navigation Compose
- **ios**: SwiftUI, SKIE for StateFlow collection
- **build**: Gradle 8.9, KSP
- **ci**: GitHub Actions

## Git

develop is the working branch. main is release. Features go to develop through PRs, then develop merges to main.
