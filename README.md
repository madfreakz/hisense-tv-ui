# Hisense 75U6N Living-Room TV Launcher

A minimal, zero-clutter native **Kotlin + Jetpack Compose for TV** (`androidx.tv:tv-material`) home launcher designed for a 75" **Hisense 75U6N** Mini-LED Google TV (`2 GB RAM`, MediaTek `MT9603`), scaled cleanly across 55" through 85" 16:9 displays.

![Hisense 75U6N Living-Room TV Launcher Preview](docs/screenshots/launcher-preview.jpg)
*Living-room TV layout with Auto Sunset Luminance, live Celsius San Francisco Weather + Palisades Tahoe snow & webcams, slim resting Spotify Live Activity pill, and the 6-app Mid Band.*

### Interactive Widget Views

| Spotify Live Activity (Expanded on D-Pad Focus) | Palisades Tahoe Snow Report + Live 1080p Webcam |
| :---: | :---: |
| ![Spotify Live Activity Expanded](docs/screenshots/spotify-live-activity.jpg) | ![Palisades Snow Report and Live 1080p Webcam Modal](docs/screenshots/palisades-webcam-modal.jpg) |
| *Pressing Up reveals circular Previous / Play-Pause / Next controls (`Open Spotify ›` on header click).* | *38% Snow Report (`Base / Mid / Summit`, `Lifts / Trails`, 5-day snow) + 62% live 1080p HLS webcam carousel.* |

---

## Key Features

- **Mid Band 1x6 Full Tiles & 2D D-Pad Navigation:** Six dedicated app tiles (**Netflix**, **YouTube**, **Stremio**, **Prime Video**, **Spotify**, **Les Mills+**) sitting cleanly in the lower-middle band with subtle focus click audio and soft ambient elevation glow.
  - Pressing **Up** moves directly into the interactive widgets (expanding **Spotify Live Activity** on the left, or **Palisades Tahoe** then **San Francisco Weather** on the right); pressing **Up** again opens the 5-item Whisper Top Utility Drawer (**All Apps**, **HDMI 1**, **HDMI 2**, **Bluetooth Audio**, **TV Settings**).
  - Pressing **Down** from the app tiles reveals a hidden frosted **Continue Watching** shelf (`watch_next_program`) for resuming in-progress shows from supported apps.
- **San Francisco Weather Card + Full 7-Day Popup (Celsius):** The home card stays streamlined with current Celsius temperature, `H / L`, and a 6-hour strip. Selecting it opens a full weekly modal showing **UV Index**, **Feels Like**, **Humidity**, **Wind**, **Sunrise / Sunset**, an 8-hour breakdown with rain probability, and all **7 days** (`Today` + next 6 days).
- **Palisades Tahoe Snow Card + Split 38% / 62% Live 1080p Webcam Modal:** The home card pairs status + Summit `°C` in the header with a balanced **2x3 grid** (`24h / 48h / 7-Day` snowfall above live `Base / Mid / Summit` snowpack). Selecting it opens a wide split popup:
  - **Left (38%):** Live **Base / Mid / Summit** snowpack, **Lifts Open**, **Trails Open**, **24h Snow**, surface conditions, Summit wind, and 5-day snowfall bars from the official Palisades Tahoe mountain report and Open-Meteo.
  - **Right (62%):** A 1-at-a-time **live 1080p HLS webcam carousel** across all 7 official Palisades & Alpine cameras (**Palisades Base Area**, **High Camp**, **Top of Siberia Express**, **Far East Top**, **Alpine Lodge Base Area**, **Alpine Race**, **Alpine Chalet**) streamed natively via AndroidX Media3 (`ExoPlayer` HLS) with instant 1080p snapshot fallback and automatic 5-minute session renewal. Use **Left / Right** to switch cameras, press **Select / OK** to blast the live webcam to **fullscreen** (where **Select / OK** toggles the subtle corner HUD), and press **Back** to return to the split report.
- **iPhone Live Activity Style Spotify Widget:** Powered by Android `MediaSessionManager` and `NotificationListenerService` with zero Spotify OAuth tokens required. Shows album art, track/artist, ambient `Palette` tint, live animated waveform, and progress bar while unfocused; smoothly expands circular **Previous / Play-Pause / Next** controls when focused (and opens Spotify when clicking the header). Remains visible for 3 minutes when paused before auto-hiding.
- **Automatic Seasonal Preloaded Backdrops (26 Assets, 30s Continuous Loop):** Offline WebP photography with endless Fisher-Yates shuffle (zero back-to-back repeats across cycles, zero manual TV backdrop switcher):
  - **Winter (`Nov 1` to `Apr 30`):** Rotates all **26** scenes (16 Ski + 10 San Francisco) continuously every **30 seconds**.
  - **Non-Winter (`May 1` to `Oct 31`):** Rotates the **10** San Francisco scenes only.
  - Ski pool spans 9 resorts: Palisades Tahoe (x2), Alpine Meadows (x2), Banff Sunshine Village (x4), Lake Louise (x2), Mammoth Mountain (x2), Breckenridge, Vail, Telluride, and Mt Buller (Australia).
  - San Francisco pool covers Golden Gate Twilight (sole Golden Gate Bridge shot), Bay Bridge Moonrise Sunset, Palace of Fine Arts Night, Powell & Mason Cable Car, Twin Peaks Panorama, Ferry Building Dusk, Dolores Park Palms & Skyline, Sutro Baths Pacific Twilight, Financial District Sunset, and Alamo Square Painted Ladies.
- **Idle Ambient Art / Clock Mode & Panel Care:** After 2 minutes with no remote input, app tiles and weather cards gently fade out while backdrops keep rotating every 30 seconds, leaving the crisp clock and a quiet bottom-left music pill (any remote key wakes the HUD cleanly without launching anything). Paired with **Auto Sunset Luminance** (`Day`, `Sunset`, `Night` via local SF solar elevation) and subtle `±3px` periodic pixel-shift every 60 seconds.
- **Locked `960dp x 540dp` Canvas & 2 GB RAM Budget:** Pins display density and `fontScale = 1f` for exact 1:1 living-room proportions regardless of TV DPI/font settings, decodes single-frame offline WebPs via Coil without GPU `RenderEffect` bloat, and releases the Media3 video player immediately when closing the webcam modal.

---

## Remote Controls Quick Reference

| Remote Key | Action |
| :--- | :--- |
| **Left / Right** | Navigate app tiles, Spotify controls, or cycle live Palisades webcams inside the Snow modal |
| **Up** | Move from tiles into Spotify / Palisades -> SF Weather -> open top Utility Drawer |
| **Down** | Open hidden **Continue Watching** shelf from the app row, or return down from widgets/drawer |
| **Select / Center** | Launch app tile, toggle Spotify controls / header, open SF / Palisades popups, or expand webcam fullscreen / toggle corner HUD |
| **Back** | Step back from fullscreen webcam -> split modal -> Home (never exits root Home); exits running apps back to Living Room TV |

---

## Preview the Mockups

- **To-Scale Living-Room TV Simulator:** Open `mockup/index.html` in Chrome to preview the `1920x1080` layout to scale on `55"`, `65"`, `75" (75U6N)`, and `85"` frames above an `84"` media console.
- **26-Backdrop Contact Sheet:** Open `mockup/gallery.html` in Chrome to inspect all 26 active backdrops in one view.

---

## Build From Source

### Prerequisites
- JDK 17 (`openjdk@17`)
- Android SDK Platform 34 & Build-Tools `34.0.0`
- `cwebp` (`webp`) or `ffmpeg` (optional, for converting custom `assets/backdrops/` JPEGs to bundled Android WebP assets)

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

Default Home replacement uses a **non-destructive `AccessibilityService` redirect** (`HomeRedirectAccessibilityService`). All stock Google TV packages stay enabled so Wi-Fi, system dialogs, Settings, and Back-button app exits work normally, while **Home** redirects straight to **Living Room TV**.

> **macOS note:** Run these commands from Apple's built-in **Terminal** app (or grant your third-party terminal **Local Network** permission under *System Settings -> Privacy & Security -> Local Network*).

1. On your Google TV, enable **Developer Options** (`Settings -> System -> About -> Android TV OS build` 7 times), then turn on **USB / Network Debugging**.
2. Install and launch in safe preview mode first (leaves stock Home untouched):

```bash
./scripts/install-tv.sh <TV_IP_ADDRESS>
```

3. Enable Living Room TV as your default Home screen (grants Notification Access for Spotify + enables non-destructive Home redirect):

```bash
./scripts/install-tv.sh <TV_IP_ADDRESS> --set-default
```

4. **Instant 1-Command Rollback:** Restore stock Google TV Home cleanly at any time without root or factory reset:

```bash
./scripts/rollback-tv.sh <TV_IP_ADDRESS>
```

---

## Project Structure

```text
assets/backdrops/        # 26 master 1920x1080 JPEG backdrops (sf/ and ski/)
docs/design-spec.md      # Hardware targets, UI grid, and system architecture
docs/screenshots/        # README screenshots (home, Spotify Live Activity, Palisades webcams)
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
- Weather forecasts provided by Open-Meteo (`https://open-meteo.com/`).
- Live mountain snowpack, lifts/trails status, and 1080p webcam feeds sourced from Palisades Tahoe (`palisadestahoe.com`) and Ozolio (`relay.ozolio.com`).
- Source code released under the [MIT License](LICENSE).
