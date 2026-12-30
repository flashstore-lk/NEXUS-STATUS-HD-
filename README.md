# NEXUS STATUS HD

Native Android starter project using Kotlin and Jetpack Compose.

## Included in this ZIP

- Cyber-style dark home dashboard
- Bottom navigation
- HD Uploader screen with Android Photo Picker
- Share selected media using Android Sharesheet
- Status Saver folder picker using Android Storage Access Framework
- Basic settings UI
- GitHub Actions debug APK workflow

## Requirements

- Android Studio with JDK 17 support
- Android Gradle Plugin 8.13.2
- Gradle 8.13
- Android SDK Platform 36

## Build locally

Open this folder in Android Studio and allow Gradle sync.

Or, with Gradle 8.13 installed:

```bash
gradle assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Build with GitHub Actions

1. Upload the project files to the root of your GitHub repository.
2. Keep the workflow at `.github/workflows/android-build.yml`.
3. Push to `main`, or open Actions and run **Android APK Build** manually.
4. Download the `NEXUS-STATUS-HD-debug` artifact from the workflow run.

## Important implementation notes

This is the first buildable project foundation, not the completed product.

- The uploader currently selects media and shares the original URI. It does not yet implement Media3 video transcoding or custom bitrate/resolution controls.
- The Status Saver currently requests user-selected folder access through Android's Storage Access Framework. It does not bypass Android/WhatsApp private-folder restrictions and does not automatically discover every WhatsApp status.
- Downloads persistence, Room database, DataStore preferences, media editor, Lottie, Haze effects, and release signing are planned follow-up work.
- WhatsApp may apply its own server-side media processing; an app cannot guarantee zero WhatsApp recompression.

## Performance approach

- Compose state is kept local to the screen where possible.
- Lazy components should be used for future media galleries.
- Media processing should run off the main thread using WorkManager / Media3.
- Avoid decoding full-resolution images into memory for thumbnails.
- Use blur and complex animations sparingly on lower-end devices.
