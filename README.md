# Pulse Music Player

An advanced Android music player built with Kotlin, Jetpack Compose (Material 3), Media3 ExoPlayer, Room, DataStore, Coil, and Coroutines/Flow.

## Features
- Scans device audio via MediaStore with `READ_MEDIA_AUDIO` (Android 13+) / `READ_EXTERNAL_STORAGE` (older) permission handling
- Full playback: queue, play/pause, next/previous, seek, shuffle, repeat Off/All/One, playback speed (0.5x–2.0x)
- MediaSessionService with media notification, audio focus and becoming-noisy handling
- Sleep timer with live countdown
- Search and sort by title, artist, album, duration, or date added
- Favorites and Recently Played (Room)
- Playlists: create, rename, delete, add/remove songs (Room with cross-ref table)
- Synced lyrics: `.lrc` sidecar parser and highlighting lyrics view
- Equalizer: Android `AudioEffect` Equalizer attached to the player's audio session, band sliders, presets, and Bass Boost
- Mini player bar, dynamic-color Material 3 theme, dark/light/system setting via DataStore
- Settings screen persisted with DataStore Preferences

## Screenshots
> Placeholder — add screenshots to `docs/screenshots/` after running on a device.
> Library | Now Playing | Playlists | Equalizer (placeholders)

## Tech Stack
Kotlin 2.0.20, AGP 8.5.2, Gradle 8.7, minSdk 26, target/compileSdk 35, JDK 17.

## Build Locally
```bash
# If gradle-wrapper.jar is missing (it is not included in this text-only export):
gradle wrapper --gradle-version 8.7   # or use gradle/actions/setup-gradle in CI
chmod +x ./gradlew
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Download the APK from GitHub
### From Actions artifacts
1. Push this repo to GitHub (`git init`, commit, push to `main` — see below).
2. Open the repo → **Actions** → **Build APK** → latest run.
3. Download the **PulseMusicPlayer-debug-apk** artifact and unzip it to get the APK.

### From Releases (manual run)
1. Actions → Build APK → **Run workflow** (`workflow_dispatch`).
2. When it finishes, open **Releases** — a release tagged `apk-<run_number>` will have the APK attached.

### Push to GitHub (do this yourself)
```bash
cd pulse-music-player
git init && git add . && git commit -m "Pulse Music Player"
git branch -M main
git remote add origin https://github.com/<you>/pulse-music-player.git
git push -u origin main
```

## Permissions
Audio access, notifications, and foreground service (media playback) — declared in `AndroidManifest.xml`.

## License
MIT
