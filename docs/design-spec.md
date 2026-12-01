# Hisense 75U6N Living-Room TV Launcher: Design Specification

## 1. Product Summary & Target Hardware

A bespoke, zero-clutter Google TV home launcher built for a living-room setup, centered around six core apps (**Netflix**, **YouTube**, **Stremio**, **Prime Video**, **Spotify**, and **Les Mills+**), live Celsius weather for San Francisco and Palisades Tahoe, passive Spotify Now Playing integration, and an automatic seasonal backdrop engine.

### Target Device Profile
- **Model:** Hisense 75" Class U6 Series Mini-LED 4K UHD QLED Google TV (2024), manufacturer model `75U6N`
- **Physical Dimensions:** `65.9" W x 37.8" H` (display bezel), 75" diagonal class
- **SoC & Memory:** MediaTek `MT9603` (quad-core ARM Cortex-A53 up to 1.5 GHz + Mali GPU), **2 GB RAM**, ~8 GB internal flash storage
- **OS & Display Surface:** Google TV (Android TV 11/12), `1920x1080` logical UI buffer (`960dp x 540dp` at `xhdpi` / 2.0x density) upscaled to 4K 60 Hz over Mini-LED local dimming
- **Scalability Across TV Sizes:** All spatial geometry is authored in density-independent pixels (`dp`), text in `sp`, and proportional grids so the launcher scales cleanly across 55", 65", 75", and 85" 16:9 panels while being tuned optically for 10-foot viewing on the 75U6N.

---

## 2. Design Principles & Strict Exclusions

- **Visual Language:** Apple Liquid Glass minimalism with high-contrast thin typography, translucent dark-tinted cards, hairline `1dp` specular top borders, and generous open canvas for the backdrop.
- **Units:** All temperatures in **Celsius** (San Francisco weather and Palisades Tahoe summit). Palisades snowfall amounts remain in inches.
- **Confirmed Exclusions (Do Not Include):**
  - No manual backdrop switcher inside the TV UI
  - No custom user photo folder picker
  - No Cinema Dim toggle (replaced by automatic sunset luminance)
  - No Squircle icon row (Mid Band Full Tiles only)
  - No subtitles under app tiles (no labels such as "Training" or "Hi-Fi Room")
  - No branding or status footer text
  - No monospace UI font
  - No wind speed or freezing level inside the Palisades 5-day snow breakdown modal
  - No Spotify card visible when Spotify is paused or silent

---

## 3. Screen Architecture & Spatial Grid (`960dp x 540dp`)

Interactive reference mockup: `mockup/index.html`

```text
+-------------------------------------------------------------------+
| [====] Top Whisper Utility Handle (ArrowUp opens 5-item Drawer)   |
|                                                                   |
|  9:42 PM                                      +-----------------+ |
|  Monday, November 30 · San Francisco          | San Francisco   | |
|                                               | 13° Clear       | |
|                                               | 6-Hour Strip    | |
|                                               | 6-Day Forecast  | |
|                                               +-----------------+ |
|  +-----------------------------+              +-----------------+ |
|  | [Art] Time (You and I)      |              | Palisades Tahoe | |
|  |       Khruangbin · Mordechai|              | 24h 48h 7d Sum  | |
|  +-----------------------------+              +-----------------+ |
|  +--------+ +--------+ +--------+ +--------+ +--------+ +-------+ |
|  |NETFLIX | |YouTube | |stremio | | prime  | |Spotify | |LES M+ | |
|  +--------+ +--------+ +--------+ +--------+ +--------+ +-------+ |
|                                                                   |
+-------------------------------------------------------------------+
```

- **Outer Frame Padding:** `26dp` top, `36dp` horizontal, `68dp` bottom (`52px / 72px / 136px` at `1920x1080`)
- **Top-Left Architectural Clock:** `66sp` weight-200 tabular digits, `13sp` AM/PM suffix, `11sp` weekday, month, day, and `San Francisco` subtitle
- **Top-Right Stack (`224dp` wide):**
  - **San Francisco Weather Card:** Current Celsius temp (`27sp` light), condition, `H:/L:` summary, 1-line outlook, 6-hour strip, and 6-day forecast rows with temperature range bars scaled across weekly min/max.
  - **Palisades Tahoe Compact Card:** Focusable/clickable card showing `24h`, `48h`, `7-Day` snowfall in inches, `Summit` temp in Celsius, status dot (`Fresh Powder`, `Storm Incoming`, `Groomed`), and chevron opening the 5-day modal.
- **Spotify Now Playing (`252dp` wide):** Positioned directly above the left edge of the Mid Band (`grid-area: spotify`, bottom-aligned to sit cleanly above Netflix/YouTube).
- **Mid Band (`1x6` Full Tiles):** Stretches across the lower-middle band cleanly below the upper atmospheric zone while leaving comfortable bottom breathing room above the TV bezel.

---

## 4. Feature Specifications

### 4.1 Six-App Mid Band (`1x6` Full Tiles)
1. **Apps & Target Packages:**
   - **Netflix:** `com.netflix.ninja`
   - **YouTube:** `com.google.android.youtube.tv`
   - **Stremio:** `com.stremio.one`
   - **Prime Video:** `com.amazon.amazonvideo.livingroom`
   - **Spotify:** `com.spotify.tv.android`
   - **Les Mills+:** `com.lesmills.ondemand` (with dynamic `PackageManager` label lookup fallback matching `"les mills"` in case of regional/ATV package ID variants)
2. **Rest vs Focus State:**
   - Rest: `53dp` tall translucent dark glass pill (`rgba(18, 22, 30, 0.44)`), monochrome crisp SVG wordmark (`86%` white), zero subtitle text.
   - D-pad Focus: `1.07x` scale lift, bright frosted white pill (`rgba(255, 255, 255, 0.95)`), authentic brand accent color revealed cleanly on the vector mark.

### 4.2 Spotify Now Playing (Auto-Hide + Ambient Album Tint)
- **Live Playback Source:** Uses Android `MediaSessionManager` paired with a bound `NotificationListenerService` scoped specifically to Spotify (`com.spotify.tv.android` / `com.spotify.music`) or active Spotify Connect cast sessions on Google TV. No Spotify Developer OAuth flow is required.
- **Visibility Rule:** Rendered only when `PlaybackState.STATE_PLAYING` is active. Fades/slides out smoothly whenever paused, stopped, or idle so dead cards never occupy living-room canvas.
- **Ambient Tint:** Extracts dominant warm/muted swatches from `METADATA_KEY_ALBUM_ART` via `androidx.palette:palette-ktx` to tint the card gradient, border glow, and ambient halo.
- **Layout:** `54dp x 54dp` rounded album cover (`8dp` radius), track title, artist/album subtitle, Spotify badge, progress bar, and elapsed/remaining timestamps.

### 4.3 Live Weather, Snowpack & Palisades 5-Day Snow Modal
- **Data Providers:** Keyless Open-Meteo Forecast API + Palisades Tahoe official mountain report snowpack feed (`mtnpowder.com`) refreshed every 30 minutes (`WorkManager` / coroutine ticker) with local `SharedPreferences` JSON cache so boot renders instantaneously offline.
- **Endpoints & Units:**
  - SF (`37.7749, -122.4194`): `temperature_unit=celsius&wind_speed_unit=mph&timezone=America%2FLos_Angeles`
  - Palisades Tahoe Forecast (`39.1969, -120.2356`, `elevation=2500`): `temperature_unit=celsius&precipitation_unit=inch&past_days=2&forecast_days=7`
  - Palisades Tahoe Snowpack (`Base`, `Mid-Mountain`, `Summit`): `BaseArea.BaseIn` (6200'), `MidMountainArea.BaseIn` (8000'), and `SummitArea.BaseIn` (Siberia Crest 8700'), displayed directly beneath the 4-column forecast strip.
- **Expandable Modal:** Pressing `Center/OK` on the Palisades card opens a centered `310dp`-wide frosted dialog titled `Palisades Tahoe · 5-Day Snow` showing total 5-day inches badge and 5 daily rows (day name, snow/sun icon, horizontal snow bar, inch total). Strictly excludes wind speed and freezing level.

### 4.4 Automatic Seasonal Preloaded Backdrops (26 Assets)
- **Preloaded Catalog (`assets/backdrops/`):**
  - `assets/backdrops/ski/ski-01` .. `ski-16`: 16 winter snow & skiing scenes across 9 resorts: Palisades Tahoe (x2), Alpine Meadows (x2), Banff Sunshine Village (x4), Lake Louise (x2), Mammoth Mountain (x2), Breckenridge, Vail, Telluride, and Mt Buller (Victoria, Australia).
  - `assets/backdrops/sf/sf-01` .. `sf-10`: 10 diverse San Francisco scenes with Golden Gate Twilight (`sf-01`) as the sole Golden Gate Bridge photo, paired with Bay Bridge Moonrise Sunset, Palace of Fine Arts Night, Powell & Mason Cable Car, Twin Peaks Panorama, Ferry Building Dusk, Dolores Park Palms & Skyline, Sutro Baths Pacific Twilight, Financial District Sunset, and Alamo Square Painted Ladies.
  - In the mockup: 26 local `1920x1080` JPEGs.
  - In the production Android APK: transcoded with `cwebp` / `ffmpeg` via `scripts/sync-backdrops.sh` to `1920x1080` WebP (`~7-8 MB` total APK asset footprint) so all 26 load instantaneously offline with zero network dependency.
- **Automatic Seasonal Selection:**
  - **Winter (`Nov 1` through `Apr 30`, months `11, 12, 1, 2, 3, 4`):** Shuffles all **26** backdrops (`16` Ski + `10` San Francisco).
  - **Non-Winter (`May 1` through `Oct 31`, months `5` through `10`):** Shuffles **10** San Francisco backdrops only.
- **Rotation Algorithm:** Fisher-Yates shuffle-without-repeat deck persisted across cycles, guarding against back-to-back repeats across deck boundaries (`deck[0] != lastShownId`). Cross-fades automatically every 15 minutes (`30s` in interactive mockup preview) and advances cleanly on TV wake if >15 minutes have elapsed. No manual backdrop control appears anywhere on the TV UI.

### 4.5 Auto Sunset Luminance
- Computes local solar phase (`Day`, `Sunset`, `Night`) for San Francisco (`37.7749, -122.4194`) using local date and time without external location permissions:
  - **Day:** Bright clear backdrop pass-through with subtle top/bottom legibility scrim.
  - **Sunset (`~35 min` before sunset through `~40 min` after):** Warm dusk scrim and `88%` backdrop luminance.
  - **Night:** `70%` backdrop luminance with deeper `90%` bottom scrim so Mini-LED highlights stay comfortable in a dark living room without blooming.

### 4.6 Whisper Top Utility Drawer & Frosted All Apps Grid
- Pressing `ArrowUp` from the Mid Band opens the compact top drawer with **strictly 5 actions**:
  1. `All Apps` (opens 4-column frosted modal listing all installed TV & sideloaded launchable apps alphabetically)
  2. `HDMI 1` (switches input via Android `TvInputManager` / TV input URI)
  3. `HDMI 2` (switches input via `TvInputManager`)
  4. `Bluetooth Audio` (launches Android TV Bluetooth / Accessory settings intent)
  5. `TV Settings` (`android.settings.SETTINGS`)
- Pressing `ArrowDown` or `Back` closes the drawer back to the Mid Band.

### 4.7 Panel Care (Subtle Pixel Shift)
- Shifts the HUD container periodically every 60 seconds along a gentle `±3dp x ±2dp` (`3px x 2px` @ 1x / `6px x 4px` scaled appropriately) orbit when idle or during long Spotify sessions, preventing static-element persistence without perceptible movement.

---

## 5. Native Android TV Implementation & Sideloading Plan

- **Stack:** Kotlin + Jetpack Compose for TV (`androidx.tv:tv-material`), Coroutines + Ktor/OkHttp, Coil (`coil-compose`), `androidx.palette:palette-ktx`, AndroidX Leanback Intent (`CATEGORY_HOME` + `CATEGORY_DEFAULT`).
- **2 GB RAM Optimization (Hisense MT9603):**
  - Target steady-state RSS **under 60 MB** (compared to 200+ MB for WebView-based launchers or stock Google TV Home).
  - Decode strictly one active + one cross-fading `1920x1080` WebP bitmap in `RGB_565` or hardware bitmap (`~4-8 MB` each); evict prior frame immediately after cross-fade completion.
  - Emulate translucent liquid-glass surfaces with layered alpha fills, radial gradients, and `1dp` top specular strokes instead of expensive real-time `RenderEffect` blur passes on Android 11/12 Mali GPUs.
- **Deployment & Safe Rollback via ADB over Wi-Fi:**
  1. Enable **Developer Options** and **Network/USB Debugging** on the Hisense 75U6N.
  2. Connect from Mac (`adb connect <tv-ip>:5555`) and sideload APK (`adb install -r hisense-launcher.apk`).
  3. Set home handler or disable default launcher cleanly per-user (reversible without root):
     - Disable default: `adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx`
     - Instant 1-command rollback if needed: `adb shell pm enable com.google.android.apps.tv.launcherx`
