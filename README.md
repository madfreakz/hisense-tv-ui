# Hisense 75U6N Living-Room TV Launcher

A minimal, zero-clutter native **Kotlin + Jetpack Compose for TV** (`androidx.tv:tv-material`) home launcher designed for a 75" **Hisense 75U6N** Mini-LED Google TV (`2 GB RAM`, MediaTek `MT9603`), scalable across 55" through 85" 16:9 TVs.

---

## Key Features

- **Mid Band 1x6 Full Tiles:** Six dedicated app tiles (**Netflix**, **YouTube**, **Stremio**, **Prime Video**, **Spotify**, **Les Mills+**) sitting cleanly in the lower-middle band. Monochrome vector logos at rest lift to bright frosted white cards revealing authentic brand accents on D-pad focus.
- **San Francisco Weather + Palisades Tahoe Snow (Celsius):** Keyless live Open-Meteo forecasts showing current Celsius conditions, 6-hour strip, and 6-day bars for San Francisco, plus a compact Palisades Tahoe card (`24h`, `48h`, `7-Day`, `Summit °C`) that opens an expandable **5-day snowfall breakdown** modal.
- **Passive Spotify Now Playing:** Uses Android `MediaSessionManager` and `NotificationListenerService` with zero Spotify OAuth tokens required. Only appears when Spotify playback is active, extracts ambient card tint from album art via `androidx.palette:palette-ktx`, and hides smoothly when paused or stopped.
- **Automatic Seasonal Preloaded Backdrops (26 Assets):** Bundled offline WebP gallery with zero manual TV backdrop switcher:
  - **Winter (`Nov 1` to `Apr 30`):** Shuffles all **26** scenes (16 Ski + 10 San Francisco) without repeat.
  - **Non-Winter (`May 1` to `Oct 31`):** Shuffles the **10** San Francisco scenes only.
  - Ski pool covers snow & skiing scenes across: Palisades Tahoe (x2), Alpine Meadows (x2), Banff Sunshine Village (x4), Lake Louise (x2), Mammoth Mountain (x2), Breckenridge, Vail, Telluride, and Mt Buller (Australia).
  - San Francisco pool covers: Golden Gate Twilight (the sole Golden Gate Bridge shot), Bay Bridge Blue Hour, Palace of Fine Arts Night, Powell & Mason Cable Car, Twin Peaks Panorama, Ferry Building Dusk, Dolores Park Palms & Skyline, Sutro Baths Pacific Twilight, Financial District Sunset, and Alamo Square Painted Ladies.
- **Auto Sunset Luminance:** Computes local San Francisco solar elevation continuously (`Day`, `Sunset`, `Night`) to soften Mini-LED night contrast without manual toggles.
- **Whisper Top Utility Drawer & All Apps Modal:** Pressing `ArrowUp` from the Mid Band opens a 5-item bar (**All Apps**, **HDMI 1**, **HDMI 2**, **Bluetooth Audio**, **TV Settings**). Selecting **All Apps** reveals an alphabetical 4-column modal of all installed TV and sideloaded apps.
- **Panel Care:** Subtle `±3dp` periodic HUD pixel-shift every 60 seconds during ambient or music sessions.
- **2 GB RAM Budget:** No heavy live GPU `RenderEffect` blur passes; single-frame Coil decoding calibrated to run comfortably under 60 MB RSS on `MT9603`.

---

## Preview the Mockups

- **To-Scale Living-Room TV Simulator:** Open `mockup/index.html` in Chrome to preview the `1920x1080` logical UI to scale on `55"`, `65"`, `75" (75U6N)`, and `85"` frames above an `84"` media console.
- **20-Backdrop Approval Contact Sheet:** Open `mockup/gallery.html` in Chrome to inspect all 20 bundled backdrops in one view.

---

## Build From Source

### Prerequisites
- JDK 17 (`openjdk@17`)
- Android SDK Platform 34 & Build-Tools `34.0.0`
- `ffmpeg` (optional, for converting custom `assets/backdrops/` JPEGs to bundled Android WebP assets)

### Sync Backdrops & Compile APK

```bash
# Convert assets/backdrops/{sf,ski}/*.jpg into optimized WebP assets for the Android APK
./scripts/sync-backdrops.sh

# Run unit tests and build the debug APK
cd android
./gradlew testDebugUnitTest assembleDebug
```

Output APK: `android/app/build/outputs/apk/debug/app-debug.apk`

---

## Sideloading & Safe Rollback (ADB over Wi-Fi)

1. On your Google TV, enable **Developer Options** (Settings -> System -> About -> click **Android TV OS build** 7 times), then enable **USB / Network Debugging**.
2. Connect and install from your Mac:

```bash
adb connect <TV_IP_ADDRESS>:5555
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

3. Grant **Notification Access** for the launcher (required so Android `MediaSessionManager` can display passive Spotify Now Playing state):

```bash
adb shell cmd notification allow_listener com.livingroom.tvlauncher/.service.MediaNotificationListener
```

4. Disable the stock Google TV Home screen per-user so pressing Home launches directly into the custom UI:

```bash
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
```

5. **Instant 1-Command Rollback:** Re-enable the stock Google TV launcher at any time without root or factory reset:

```bash
adb shell pm enable com.google.android.apps.tv.launcherx
```

---

## Project Structure

```text
assets/backdrops/       # 20 master 1920x1080 JPEG backdrops (sf/ and ski/)
docs/design-spec.md     # Hardware targets, UI grid, and system architecture
mockup/index.html       # Interactive 16:9 Chrome prototype with scale switcher
mockup/gallery.html     # 20-image contact sheet for backdrop review
scripts/sync-backdrops.sh
android/                # Native Kotlin + Jetpack Compose for TV Gradle project
```

---

## Attribution & License

- Backdrop photography sourced from Unsplash (Unsplash License) and Wikimedia Commons (Creative Commons licensed landscape photography).
- Weather data provided by Open-Meteo (`https://open-meteo.com/`).
- Source code released under the [MIT License](LICENSE).
