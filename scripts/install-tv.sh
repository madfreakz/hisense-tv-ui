#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Usage: $0 <TV_IP_ADDRESS> [--set-default]"
  exit 1
fi

TV_IP="$1"
SET_DEFAULT="${2:-}"
TARGET="$TV_IP:5555"

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
APK_PATH="$ROOT_DIR/android/app/build/outputs/apk/debug/app-debug.apk"

if [ ! -f "$APK_PATH" ]; then
  echo "APK not found at $APK_PATH"
  echo "Build it first with: cd android && ./gradlew assembleDebug"
  exit 1
fi

if [ -x "$HOME/Library/Android/sdk/platform-tools/adb" ]; then
  ADB_BIN="$HOME/Library/Android/sdk/platform-tools/adb"
elif command -v adb >/dev/null 2>&1; then
  ADB_BIN="$(command -v adb)"
else
  echo "adb not found at \$HOME/Library/Android/sdk/platform-tools/adb or on PATH"
  exit 1
fi

echo "Resetting local ADB server..."
"$ADB_BIN" kill-server >/dev/null 2>&1 || true

echo "Connecting to Google TV at $TARGET..."
CONNECT_OUTPUT="$("$ADB_BIN" connect "$TARGET" 2>&1 || true)"
echo "$CONNECT_OUTPUT"
if ! echo "$CONNECT_OUTPUT" | grep -qE "connected to|already connected to"; then
  echo "Failed to connect to $TARGET."
  echo "Make sure the TV is awake, USB/Network debugging is enabled, and you are running this from Apple's built-in Terminal app (or a terminal app granted Local Network access in macOS System Settings)."
  exit 1
fi

echo "Checking device authorization (accept 'Allow USB debugging' on TV if prompted)..."
"$ADB_BIN" -s "$TARGET" wait-for-device

echo "Installing APK..."
"$ADB_BIN" -s "$TARGET" install -r "$APK_PATH"

echo "Granting Notification Access for passive Spotify Now Playing..."
"$ADB_BIN" -s "$TARGET" shell cmd notification allow_listener com.livingroom.tvlauncher/.service.MediaNotificationListener || true

if [ "$SET_DEFAULT" = "--set-default" ]; then
  echo "Enabling clean Home redirect via AccessibilityService (keeping Google TV system packages enabled)..."
  "$ADB_BIN" -s "$TARGET" shell pm enable com.google.android.apps.tv.launcherx >/dev/null 2>&1 || true
  "$ADB_BIN" -s "$TARGET" shell pm enable com.google.android.tungsten.setupwraith >/dev/null 2>&1 || true
  "$ADB_BIN" -s "$TARGET" shell cmd role add-role-holder --user 0 android.app.role.HOME com.google.android.apps.tv.launcherx >/dev/null 2>&1 || true

  SERVICE="com.livingroom.tvlauncher/com.livingroom.tvlauncher.service.HomeRedirectAccessibilityService"
  EXISTING="$("$ADB_BIN" -s "$TARGET" shell settings get secure enabled_accessibility_services | tr -d '\r')"
  if [ -z "$EXISTING" ] || [ "$EXISTING" = "null" ]; then
    NEW_SERVICES="$SERVICE"
  elif echo "$EXISTING" | grep -qF "$SERVICE"; then
    NEW_SERVICES="$EXISTING"
  else
    NEW_SERVICES="$EXISTING:$SERVICE"
  fi
  "$ADB_BIN" -s "$TARGET" shell settings put secure enabled_accessibility_services "$NEW_SERVICES"
  "$ADB_BIN" -s "$TARGET" shell settings put secure accessibility_enabled 1

  "$ADB_BIN" -s "$TARGET" shell ping -c 1 -W 2 1.1.1.1 >/dev/null 2>&1 \
    && echo "TV internet check: OK" \
    || echo "TV internet check: offline (check TV Wi-Fi settings)"

  echo "Launching Living Room TV..."
  "$ADB_BIN" -s "$TARGET" shell am start -n com.livingroom.tvlauncher/.MainActivity
else
  echo "Launching Living Room TV in safe preview mode (stock Google TV Home remains untouched)..."
  "$ADB_BIN" -s "$TARGET" shell am start -n com.livingroom.tvlauncher/.MainActivity
  echo ""
  echo "Once verified, make it your default Home screen by running:"
  echo "  $0 $TV_IP --set-default"
fi
