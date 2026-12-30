# NEXUS STATUS HD

Neon cyber / liquid-glass Android media sharing companion.

## Features in this starter
- Kotlin + Jetpack Compose Material 3.
- Animated neon glow and page transitions.
- Custom glass-style cards and bottom navigation.
- Android Photo Picker for photos and videos.
- Reads media metadata off the main thread.
- Shares the selected original URI without app-side transcoding.
- Settings saved locally with SharedPreferences.
- Custom vector launcher icon.
- GitHub Actions debug APK workflow.

## Important WhatsApp limitation
Android does not provide a supported public API for a third-party app to silently publish a WhatsApp Status. This app shares the selected original media to Android's share sheet; the user must complete the Status selection and posting inside WhatsApp. WhatsApp may still resize or compress media after receiving it.

## Build
Use JDK 17 and Android SDK 36:
`gradle assembleDebug`

APK:
`app/build/outputs/apk/debug/app-debug.apk`
