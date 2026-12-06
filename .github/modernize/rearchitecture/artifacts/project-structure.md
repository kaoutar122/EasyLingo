# Project Structure

## Project classification

Android mobile application, implemented as a single `:app` module. It is a frontend client; no server or backend module is present in this repository.

## Modules and layers

| Area | Files | Responsibility |
|---|---:|---|
| Android application module | 1 Gradle module (`app`) | Packages the app and declares Android SDK settings and dependencies. |
| Activity/UI layer | 5 Java classes in `app/src/main/java/com/example/easylingo/` | Authentication form, language and level selection, learning hub, and an unused starter activity. |
| Layout layer | 5 XML layouts in `app/src/main/res/layout/` | One layout per Java Activity. |
| Android resources | `values/`, `values-night/`, `drawable/`, `mipmap-*/`, `xml/` | Strings, themes/styles, icons, backup and data-extraction rules. |
| Tests | 1 local JVM test and 2 instrumentation tests | A placeholder arithmetic test and Android navigation/UI tests. |

There is no distinct service, repository, domain, or persistence layer. Activities contain UI event handling, validation, navigation, and the small amount of lesson data currently present.

## Functional areas

- **Sign-in form:** `AuthentificationActivity` validates email syntax and non-empty password locally. It does not authenticate against a server.
- **Learning setup:** `ChoixLangueActivity` offers English, French, Spanish, and German; `ChoixNiveauActivity` presents beginner, intermediate, and advanced options.
- **Learning hub:** `ApprentissageActivity` builds four hard-coded lesson entries and exposes lesson, exercise, quiz, dictionary, progression, language/level change, and sign-out actions. Several destination classes referenced by these actions are not present in the checked-out source.
- **Starter screen:** `MainActivity` and `activity_main.xml` are the default Hello World scaffold and are not the launcher.

## Entry points and navigation

- `AuthentificationActivity` is the only `MAIN`/`LAUNCHER` Activity in `app/src/main/AndroidManifest.xml`.
- The manifest also declares `ChoixLangueActivity` and `MainActivity`.
- `ChoixNiveauActivity` and `ApprentissageActivity` have source and layouts but are not declared in the manifest. Android Activity navigation to them is therefore not configured.
- The authentication screen starts language selection. Language selection attempts to open the level screen by class-name string. The language extra sent by that screen does not use the key read by the level screen.
- The hub references `LeconActivity`, `ExercicesActivity`, `QuizActivity`, `DictionnaireActivity`, and `ProgressionActivity`; no corresponding source classes are present in this checkout.

## Source file counts

Counts are from tracked-style source directories in this checkout; generated/build output is excluded.

| Directory/layer | Count |
|---|---:|
| `app/src/main/java/com/example/easylingo/` | 5 Java files |
| `app/src/main/res/layout/` | 5 XML layouts |
| `app/src/test/` | 1 Java test |
| `app/src/androidTest/` | 2 Java tests |
| Gradle modules | 1 (`app`) |

## Configuration and resources

- `settings.gradle.kts` names the project and includes `:app`.
- Root `build.gradle.kts` makes the Android application plugin available to subprojects.
- `app/build.gradle.kts` defines namespace/application ID, SDK levels, Java compatibility, release configuration, and dependencies.
- `gradle/libs.versions.toml` centralizes plugin and library versions.
- `gradle/wrapper/gradle-wrapper.properties` pins the Gradle wrapper distribution.
- `gradle/gradle-daemon-jvm.properties` requests a Gradle daemon toolchain version.
- `app/src/main/AndroidManifest.xml` declares the application, backup rules, theme, and Activity registration/launcher.
- `app/src/main/res/values/strings.xml` contains sign-in and language-selection strings and language/code arrays.
