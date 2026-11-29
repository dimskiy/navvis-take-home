# NavVis Take Home App

An Android application built with Kotlin and Jetpack Compose.

## Requirements

Here i'm summarizing what is required to do and making some assumptions regarding the parts of the
description that are unclear.

1. Both backend API seems unavailable rn (error 404), so mocks are preferred way to test the
   solution. Mock-prod switch is to be implemented as Gradle build variant since this leaves the app
   clean while leaving testing/adaprtation flexibility in place.

2. The **numbers** endpoint supplies metadata required to position value from **inputs** properly.
   Index of **numbers** directly matches to indes of **inputs**. Since there is no 'position number'
   metadata, I assume we are talking just about array index.

3. Whole data processing works like this:
    - We receive data from both **numbers** and **inputs** endpoints separately and cache their
      values in memory with subsequent numbering (since there is no order number in data
      structures).

    - **number** value parsed like this:
        - Bits #0 and #1 in **Number** value represent Section 1-4
        - Bit #7 represents "show/hide result" flag (the doc clearly specifies possible values range
          as 0..255, so we are talking about 8-bit binary number). Receiving number > 255 will
          trigger instant error message (assuming it is extraordinary error backend reply). This
          error will not cancel API streaming.
        - Bits #2-#6 represent the value. Since bits amount is less than 6 pre-defined "items", I
          tend to treat them as decimal value that may be 0..31. What should happen if we got value
          more than 6 is unclear, I lean towards skipping this item in the respective Section and
          show error message. Should be fine for occasional errors like this.
        - If the whole number value is NULL, we will not add it to the table and just show error
          message. This may work if the case is exceptional. If it may happen often, another
          error-handling is to be discussed

    - **input** value parsed like this:
        - We take last 2 digits from its uint16 representation. If the number consist of >2 digits,
          we just take last 2; if there is <=2 digits - it will be padded with '0' (02).
        - if there is NULL instead of value, we will show "ERR" in the respective item field when
          the result is to be shown. If it is not intended to be shown - we ignore the NULL and show
          nothing.
    - Every API request will add their "input" values with "item" associated to the existing
      section, or create the new section if it was not populated yet. A row is shown as soon as its
      number arrives. If it needs a result and the input hasn't arrived, its input remains empty. If
      the inputs stream ends first with no data matching the row, it shows "ERR". This is not
      documented, so I'm making assumption here.
    - After every request completed, we will instantly place another one until backend returns ampty
      lists for both endpoints.
    - Pulling screen down (pull-to-refresh) will cancel the current session and start another one,
      so old table will be pre-emptied.

4. Backend API errors are to handled in the following manner:
    - every API call should have "catch" blocks in case of HTTP errors.
   - Timeout is also to be added to API calls. If the api is non-responsive, it will retry as few
     times and show the error if all retries unsuccessful.
    - every value in both endpoints is NULLable be default. We treat NULL here as part of API logic,
      not like general API error.

5. UI and architecture:
    - The app is about to be implemented using Clean Architecture approach, buit i'm going to skip
      layers that have no separate logic and just forwarding the call further (for example, this
      happens often with UseCases when the domain logic is non-existing). In such a cases I will,
      for example, connect ViewModel with Repository interface directly. It may require introducing
      UseCase later, but we are not over-engineering too much here.
   - I will use MVVM pattern with single actions receiver for presentation layer, because it helps
     with data flows debugging and overall integration with declarative and action driven style. I
     cannot call this approach pure MVI cose i'm using a few state flows for UI setup. IMO having
     only one flow with complex UI state model overcomplicates view model and makes it harder to
     read.
    - The data is to be sorted before showing to the user: sections are sorted by value, and rows by
      item and result.
   - Error messages are to be shown as standard snackbar message. It seems like major API errors
     (such as missing numbers or wrong numbers range for sections and items) are not part of
     expected behavior in production. So these errors flow should not be overwhelming. If it will -
     the separate errors list tab is to be considered.

## Features & Stack

- **UI Framework**: Jetpack Compose with Material 3 Theme
- **Minimum SDK**: 26 (Android 8.0)
- **Build System**: Gradle KTS with Version Catalog (`libs.versions.toml`)
- **Async & Reactive**: Kotlin Coroutines & Flow
- **Networking**: Retrofit 3 + Gson Converter
- **Testing**: JUnit 4

## Getting Started

### Prerequisites

- Android Studio Ladybug or newer
- JDK 17 / Android SDK 37

### Building & Running

Mock API version:
```bash
./gradlew assembleMockApiDebug
```

Prod API version:

```bash
./gradlew assembleProdApiDebug
```
---

## AI usage

Project documentation is *partially* generated by AI and fine-tuned by the user. All the logic
written manually, but i delegated most of biolerplate/tests harness to AI, like in real life.

"Requirements" section were created **manually** after task reading and then checked with AI against
original doc to fill up possible gaps/blindspots.

I also used AGENTS.md to instruct AI to log every code generation happening in this project. The
log:
- **Component**: Gradle Build Configuration (`build.gradle.kts`, `settings.gradle.kts`,
  `app/build.gradle.kts`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`)
    - **Intention**: Set up modern Kotlin KTS Gradle project structure with Version Catalog and
      dependencies for Compose BOM, Retrofit2, Coroutines/Flow, and JUnit.
    - **Result**: Complete Gradle setup with `minSdk = 26`, `compileSdk = 35`, and clean dependency
      management.

- **Component**: Application Theme & Activity Harness (`MainActivity.kt`, `Theme.kt`, `themes.xml`,
  `AndroidManifest.xml`)
    - **Intention**: Create an empty `ComponentActivity` entry point setting `NavVisTheme` expecting
      a composable screen `MainScreen()`.
    - **Result**: Functional Android application harness with Material3 theme setup.

- **Component**: Unit Test Harness (`ExampleUnitTest.kt`)
    - **Intention**: Provide baseline JUnit test setup.
    - **Result**: Created sample unit test class.

- **Component**: Hilt Dependencies (`gradle/libs.versions.toml`, `build.gradle.kts`,
  `app/build.gradle.kts`)
    - **Intention**: Add Hilt and KSP dependencies and plugin definitions to the version catalog and
      Gradle build scripts.
    - **Result**: Integrated Hilt dependencies (`hilt-android`, `hilt-compiler`,
      `hilt-navigation-compose`) with KSP in the project build scripts.

- **Component**: Timber Logging Setup (`gradle/libs.versions.toml`, `app/build.gradle.kts`,
  `NavVisApplication.kt`, `AndroidManifest.xml`)
    - **Intention**: Add Timber dependency and initialize `Timber.DebugTree()` in
      `NavVisApplication`.
    - **Result**: Integrated Timber logging dependency and registered `NavVisApplication` with
      planted `DebugTree`.

- **Component**: Pull-To-Refresh UI
  (`app/src/main/java/com/navvis/takehome/presentation/screens/MainScreen.kt`)
    - **Intention**: Integrate Material 3 `PullToRefreshBox` around the list content to support
      user-driven pull-to-refresh actions.
    - **Result**: Wrapped list content in `PullToRefreshBox` dispatching `UserAction.Refresh` to
      `MainScreenViewModel`.

- **Component**: ViewModel Unit Tests
  (`app/src/test/java/com/navvis/takehome/presentation/viewmodel/MainScreenViewModelTest.kt`)
    - **Intention**: Create unit tests verifying data parsing, section/item sorting, error state
      emissions, and refresh user actions according to specs.
    - **Result**: Implemented unit tests verifying section/item sorting, null handling error
      emissions, and `UserAction.Refresh` stream fetching.

- **Component**: Unit Test Suite (`MainScreenViewModelTest.kt`, `DataRepositoryTest.kt`)
    - **Intention**: Update unit tests to align with domain and repository signature changes
      returning `Result` types (`Result<DataReadingModel?>`, `Result<Int?>`) and ensure error state
      handling test passes.
    - **Result**: Refactored test stream mocks to emit `Result.success` and `Result.failure`, added
      error emission test cases, and confirmed all 12 unit tests pass.

- **Component**: Domain Unit Tests (`GetInputsCaseTest.kt`, `GetSectionsCaseTest.kt`)
    - **Intention**: Implement unit tests for `GetInputsCase` and `GetSectionsCase` achieving close
      to 100% code coverage.
    - **Result**: Created unit tests covering valid input/number processing, modulo mapping, bitwise
      section/item extraction, boundary conditions (>255), null values, and failure results.
