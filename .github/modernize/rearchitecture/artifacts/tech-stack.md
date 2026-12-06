# Existing Tech Stack

## Application and language

- Project type: single-module Android client (`:app`).
- Source language: Java; five Java classes under `app/src/main/java/`.
- Build script language: Kotlin DSL (`*.gradle.kts`).
- No Kotlin source or Kotlin Gradle plugin is present.

## Runtime and build requirements

- Android Gradle Plugin: `9.4.1` (`gradle/libs.versions.toml`).
- Gradle wrapper: `9.6.0` (`gradle/wrapper/gradle-wrapper.properties`).
- Gradle daemon JVM toolchain: Java `25` (`gradle/gradle-daemon-jvm.properties`).
- Java source/target compatibility: Java `11` (`app/build.gradle.kts`).
- `compileSdk`: `37`; `targetSdk`: `37`; `minSdk`: `24`.
- Application version: `1` / `1.0`.

## Direct dependencies

| Dependency | Version | Role evidenced by configuration/source |
|---|---:|---|
| `androidx.activity:activity-ktx` | 1.13.0 | Android Activity support. |
| `androidx.appcompat:appcompat` | 1.8.0 | AppCompat Activity base classes. |
| `androidx.constraintlayout:constraintlayout` | 2.2.2 | ConstraintLayout used by the starter layout. |
| `com.google.android.material:material` | 1.14.0 | Material text fields, buttons, cards, and UI theme. |
| `junit:junit` | 4.13.2 | Local unit-test framework. |
| `androidx.test.ext:junit` | 1.3.0 | Instrumentation test integration with JUnit. |
| `androidx.test.espresso:espresso-core` | 3.7.0 | UI test interactions and assertions. |

## Architecture and integrations

- UI is built with Android Activities and XML layouts.
- Navigation uses explicit Android `Intent`s, including one class-name-based destination.
- No HTTP client, backend SDK, database/ORM, dependency-injection framework, or message broker dependency is declared.
- No runtime service configuration or environment-specific API endpoints are present in the inspected source.

## Maintenance observations

- The source tree references Activity types that are absent from this checkout; this is a source/build consistency issue, not an inferred deprecated API.
- The Gradle daemon JVM is configured for Java 25 while project Java compilation targets Java 11; these are separate settings.
- No deprecated or end-of-life APIs could be confirmed from the small checked-in source set.
