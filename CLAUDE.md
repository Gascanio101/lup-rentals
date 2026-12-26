# Project conventions

Single-activity Android app: Kotlin, Jetpack Compose, Material 3, Koin, type-safe Navigation.
Package: `com.starter.template`.

## Build and verify

- Requires a full JDK 21 (javac included). If the default `java` is a JRE, prefix commands with
  `JAVA_HOME=/path/to/jdk-21`.
- `./gradlew assembleDebug testDebugUnitTest lintDebug`: run this before calling a change done.
- `./gradlew installDebug`: install on the connected device or emulator.

## Modules

- `:app`: screens, navigation, DI, data. Package by feature.
- `:styles`: the design system (theme, tokens, shared components, preview helpers). Has no app
  logic, and `:app` depends on it.
- `build-logic/`: convention plugins. SDK levels, Java version and Compose setup live here once.
  A new module only needs `alias(libs.plugins.starter.android.library)` and a `namespace`.
- All versions are in `gradle/libs.versions.toml`. Never hard-code a version in a build file.

## App structure (`:app`)

```
MainActivity / MainViewModel   theme mode + splash, hosts AppRoot
ui/AppRoot.kt                  Scaffold with bottom navigation + AppNavHost
navigation/                    Routes.kt (@Serializable routes), AppNavHost, TopLevelDestination (tabs)
feature/<name>/                <Name>Screen.kt + <Name>ViewModel.kt
domain/model/                  plain Kotlin models used by UI and data
data/<area>/                   repository interface + implementations
di/                            Koin modules, all included from AppModule
```

## Adding a screen

1. `feature/foo/FooViewModel.kt`: expose `StateFlow<FooUiState>`, where `FooUiState` is a sealed
   interface (Loading / Success / Error). Constructor-inject repositories.
2. `feature/foo/FooScreen.kt`: a stateful `FooScreen(viewModel = koinViewModel())` that collects
   state with `collectAsStateWithLifecycle()` and calls a stateless `FooContent(state, callbacks)`.
   Previews target `FooContent`, using `@ScreenPreviews` + `ScreenPreview { }`.
3. Wrap the screen in `AppScaffold(title, onBack)`. It handles the top bar and the top insets.
4. Add `@Serializable data object FooRoute` (or a `data class` with arguments) to `Routes.kt` and a
   `composable<FooRoute> { }` entry in `AppNavHost`. For a bottom tab, add an entry to
   `TopLevelDestination`.
5. Register the ViewModel in `di/ViewModelModule.kt` with `viewModelOf(::FooViewModel)`. Navigation
   arguments are read with `savedStateHandle.toRoute<FooRoute>()`.
6. Add a unit test for the ViewModel (see `FleetViewModelTest`, which uses `MainDispatcherRule`).
   `KoinModulesTest` fails if a dependency is missing from DI.

## Data

- ViewModels depend on repository **interfaces**. Bind the implementation in `di/DataModule.kt`.
- Repositories return `Result<T>`. They catch their own errors and never throw into the UI.
- Network: define a Retrofit interface, then `single { get<Retrofit>().create(MyApi::class.java) }`
  in `NetworkModule`. DTOs are `@Serializable` and are mapped to `domain/model` types in the
  repository.
- The base URL and secrets come from `local.properties` (`api.baseUrl`, `api.key`), exposed as
  `BuildConfig.API_BASE_URL` / `BuildConfig.API_KEY`. Never commit keys.
- This branch is the Lup Rentals prototype: `InMemoryFleetRepository` and
  `InMemoryBookingRepository` supply demo data so the app runs with no backend.

## Design system rules (`:styles`)

- Read values from `AppTheme`: `AppTheme.color.*`, `AppTheme.typography.*`,
  `AppTheme.spacing.*`, `AppTheme.shape.*`, `AppTheme.iconSize.*`. No raw `Color(0x...)`, `16.dp`
  or `16.sp` in feature code.
- Colors are semantic roles (`primary`, `surface`, `onSurface`, `danger`...). To rebrand, edit
  `tokens/ColorTokens.kt`. To change what a role maps to in light/dark, edit `theme/Schemes.kt`.
- Text styles carry no color. Always pass a `color` that pairs with the background (`onSurface`
  on `surface`, and so on).
- `AppTheme` also configures `MaterialTheme`, so stock Material 3 components already match. Prefer
  them over custom ones.
- A component used by more than one feature goes in `styles/components/`, with `@ThemePreviews`.
- User-facing text goes in `strings.xml` (`:app`), never hard-coded in composables.
