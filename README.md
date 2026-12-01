# Hisense 75U6N Living-Room TV Launcher

A minimal, zero-clutter native **Kotlin + Jetpack Compose for TV** (`androidx.tv:tv-material`) home launcher designed for a 75" **Hisense 75U6N** Mini-LED Google TV (`2 GB RAM`, MediaTek `MT9603`), scalable across 55" through 85" 16:9 TVs.

![Hisense 75U6N Living-Room TV Launcher Preview](docs/screenshots/launcher-preview.jpg)
*Home screen at night with Auto Sunset Luminance, live Celsius Open-Meteo forecasts for San Francisco and Palisades Tahoe, passive Spotify Now Playing, and the 6-app Mid Band.*

---

## Key Features

- **Mid Band 1x6 Full Tiles:** Six dedicated app tiles (**Netflix**, **YouTube**, **Stremio**, **Prime Video**, **Spotify**, **Les Mills+**) sitting cleanly in the lower-middle band. Monochrome vector logos at rest lift to bright frosted white cards revealing authentic brand accents on D-pad focus.
- **San Francisco Weather + Palisades Tahoe Snow & Snowpack (Celsius):** Keyless live Open-Meteo forecasts showing current Celsius conditions, 6-hour strip, and 6-day bars for San Francisco, plus a compact Palisades Tahoe card (`24h`, `48h`, `7-Day`, `Summit °C` forecast + live **Base / Mid-Mountain / Summit** mountain-report snowpack depths) that opens an expandable **5-day snowfall breakdown** modal.
- **Passive Spotify Now Playing:** Uses Android `MediaSessionManager` and `NotificationListenerService` with zero Spotify OAuth tokens required. Only appears when Spotify playback is active, extracts ambient card tint from album art via `androidx.palette:palette-ktx`, and hides smoothly when paused or stopped.
- **Automatic Seasonal Preloaded Backdrops (26 Assets):** Bundled offline WebP gallery with zero manual TV backdrop switcher:
  - **Winter (`Nov 1` to `Apr 30`):** Shuffles all **26** scenes (16 Ski + 10 San Francisco) without repeat.
  - **Non-Winter (`May 1` to `Oct 31`):** Shuffles the **10** San Francisco scenes only.
  - Ski pool covers snow & skiing scenes across: Palisades Tahoe (x2), Alpine Meadows (x2), Banff Sunshine Village (x4), Lake Louise (x2), Mammoth Mountain (x2), Breckenridge, Vail, Telluride, and Mt Buller (Australia).
  - San Francisco pool covers: Golden Gate Twilight (the sole Golden Gate Bridge shot), Bay Bridge Moonrise Sunset, Palace of Fine Arts Night, Powell & Mason Cable Car, Twin Peaks Panorama, Ferry Building Dusk, Dolores Park Palms & Skyline, Sutro Baths Pacific Twilight, Financial District Sunset, and Alamo Square Painted Ladies.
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

1. On your Google TV, enable **Developer Options** (`Settings -> System -> About -> Android TV OS build` 7 times), then turn on **USB / Network Debugging**.
2. Install and launch in safe preview mode first (leaves stock Google TV Home untouched):

```bash
./scripts/install-tv.sh <TV_IP_ADDRESS>
```

3. Once verified, make it your default Home screen:

```bash
./scripts/install-tv.sh <TV_IP_ADDRESS> --set-default
```

4. **Instant 1-Command Rollback:** Restore stock Google TV Home at any time without root or factory reset:

```bash
./scripts/rollback-tv.sh <TV_IP_ADDRESS>
```

---

## Project Structure

```text
assets/backdrops/        # 26 master 1920x1080 JPEG backdrops (sf/ and ski/)
docs/design-spec.md      # Hardware targets, UI grid, and system architecture
docs/screenshots/        # README sample screenshot
mockup/index.html        # Interactive 16:9 Chrome prototype with scale switcher
mockup/gallery.html      # 26-image contact sheet of all active backdrops
scripts/sync-backdrops.sh
scripts/install-tv.sh
scripts/rollback-tv.sh
android/                 # Native Kotlin + Jetpack Compose for TV Gradle project
```

---

## Attribution & License

- Backdrop photography sourced from Unsplash (Unsplash License) and Wikimedia Commons (Creative Commons licensed landscape photography).
- Weather data provided by Open-Meteo (`https://open-meteo.com/`).
- Source code released under the [MIT License](LICENSE).
