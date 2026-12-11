# TamilWave (dummy prototype)

Kotlin + Jetpack Compose + Media3 (ExoPlayer).

## Run
1. Open this folder in Android Studio (Ladybug or newer) and let Gradle sync.
2. Run on a device/emulator (Android 6.0+).
3. Tap any item, then press Home or lock the screen: audio keeps playing and
   you get a notification / lock-screen controls.

## What is dummy
- All items in `DummyData.kt` play public demo MP3s.
- "Sign in with Google" just flips a flag.

## Next steps
1. Replace radio entries with real stream URLs (radio-browser.info).
2. Load podcasts from RSS / Podcast Index.
3. Real Google Sign-In + YouTube Data API for playlists.
4. Apply your UI design in MainActivity.kt (screens are plain Compose).
