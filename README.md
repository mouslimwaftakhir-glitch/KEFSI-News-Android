# KEFSI News — Native Android

A native Android implementation of KEFSI News using Kotlin, Jetpack Compose and Material 3. This project is not a WebView wrapper.

## Included in this source package

- Native Compose UI with adaptive light/dark color schemes and Arabic RTL support.
- Native navigation with short fade/slide transitions.
- Home feed with a lead story, category discovery and latest headlines.
- 9 editorial categories matching the source website.
- Search across locally cached headlines, summaries and publishers.
- Saved stories stored locally with Room.
- Local news cache and stale/offline reading of previously fetched headlines.
- DataStore preferences for app language, feed language and dark mode.
- 28 RSS publisher definitions copied from the supplied `public/data/feeds.json`.
- RSS retrieval through RSS2JSON, bounded parallel requests, timeouts and failure isolation.
- Periodic background refresh using WorkManager when network connectivity is available.
- Story detail view with publisher attribution and an explicit link to the original publisher.

## Requirements

- Android Studio Ladybug (or newer)
- JDK 17
- Android SDK 35
- Gradle 8.11+ (Android Studio can provision the configured Gradle runtime)

Open this folder in Android Studio, allow Gradle Sync, then run the `app` configuration on an Android 7.0+ device or emulator.

## Build APK

In Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

Or from a terminal with Gradle installed:

```bash
gradle :app:assembleDebug
```

Debug APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

For a signed release APK/AAB, configure a release signing key in Android Studio. Never put signing passwords or API secrets in source control.

## News delivery and service limitations

The supplied archive contains the website's `public/` directory only. It does not include its Cloudflare Worker/backend, Firebase configuration, API credentials, notification server, or deployment secrets. The Android project therefore uses the public RSS2JSON conversion endpoint to retrieve the RSS feeds in the supplied feed catalog. RSS2JSON availability, rate limits, publisher feed changes and connectivity can affect refresh. Previously fetched stories remain in the local Room database.

No private API keys are embedded in this project. If the original KEFSI News Worker becomes available, a secure backend adapter should replace the client-side RSS2JSON path. Keep secret keys on the server, not in the APK.

## Source project scope

The Android app implements the core news experience and local persistence. Some website-only capabilities are not yet ported in this first native implementation: the Flow full-screen feed, AI summaries/translation, prayer/weather/currency widgets, Firebase account sync, push breaking-news delivery, newsletter, AdSense, text-to-speech briefing, advanced personalization/clustering and full privacy/terms screens. These require their original backend/configuration or separate native implementations; they are not silently represented as working features.

## Package structure

```text
app/src/main/java/com/kefsi/news/
  data/       RSS catalog, network repository, Room and DataStore
  domain/     Story model and editorial categories
  ui/         Compose screens, state holder and navigation
  ui/theme/   KEFSI color system
  worker/     Periodic background refresh
```

## Design direction

The app retains the supplied KEFSI identity: forest-green primary, mint accents, restrained neutral surfaces and editorial typography. The interface is rebuilt natively rather than copying the website's DOM/CSS. The Arabic layout is RTL; French and English use LTR.

## Build APK automatically on GitHub

This repository includes `.github/workflows/build-apk.yml`.

1. Create a GitHub repository.
2. Extract this ZIP and upload the **contents of the `KefsiNewsAndroid` folder** to the repository root (the `.github` folder must also be uploaded).
3. Push/commit the files to the `main` or `master` branch. GitHub Actions will start automatically. You can also open **Actions → Build KEFSI News APK → Run workflow**.
4. Open the completed workflow run, scroll to **Artifacts**, and download `KEFSI-News-debug-APK`.
5. Extract the downloaded artifact ZIP; it contains `app-debug.apk`.

This workflow produces a debug APK for testing. A production release APK/AAB must be signed with a private release keystore; do not commit the keystore or its passwords to GitHub.
