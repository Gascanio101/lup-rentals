# Lup Rentals

Formentera vehicle and boat rental Android prototype.

The app runs fully offline with in-memory fleet and booking data.

## What you can try

- Book in four steps: dates and pickup, vehicle, extras, then rules and confirm
- Open **Bookings** for the QR-style pass and booking code
- Use **Staff** to check in today's pickups and returns
- Switch light / dark / system theme and **ES / CA / EN** in Settings
- Use **Check for updates** in Settings; startup also checks GitHub Releases at most once every 30 minutes

Debug and sideload builds are signed with `app/lup-rentals-sideload.keystore`, so a newer APK installs over the previous one and keeps local data. The in-app updater reads `https://api.github.com/repos/Gascanio101/lup-rentals/releases/latest` (owner/repo live in `BuildConfig.GITHUB_OWNER` / `GITHUB_REPO`). Push a `v*` tag to run `.github/workflows/release-apk.yml` and attach the APK to the GitHub Release.

## Run

```bash
./gradlew installDebug
./gradlew assembleDebug testDebugUnitTest lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
The signed release APK is written to `app/build/outputs/apk/release/app-release.apk`.

Requires a full JDK 21+ (with `javac`) and the Android SDK. See `CLAUDE.md` for architecture.
