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

if command -v adb >/dev/null 2>&1; then
  ADB_BIN="$(command -v adb)"
elif [ -x "$HOME/Library/Android/sdk/platform-tools/adb" ]; then
  ADB_BIN="$HOME/Library/Android/sdk/platform-tools/adb"
else
  echo "adb not found on PATH or at \$HOME/Library/Android/sdk/platform-tools/adb"
  exit 1
fi

echo "Connecting to Google TV at $TARGET..."
"$ADB_BIN" connect "$TARGET"

echo "Checking device authorization (accept 'Allow USB debugging' on TV if prompted)..."
"$ADB_BIN" -s "$TARGET" wait-for-device

echo "Installing APK..."
"$ADB_BIN" -s "$TARGET" install -r "$APK_PATH"

echo "Granting Notification Access for passive Spotify Now Playing..."
"$ADB_BIN" -s "$TARGET" shell cmd notification allow_listener com.livingroom.tvlauncher/.service.MediaNotificationListener || true

if [ "$SET_DEFAULT" = "--set-default" ]; then
  echo "Setting Living Room TV as default Home launcher (reversible via scripts/rollback-tv.sh)..."
  "$ADB_BIN" -s "$TARGET" shell pm disable-user --user 0 com.google.android.apps.tv.launcherx || true
  "$ADB_BIN" -s "$TARGET" shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
else
  echo "Launching Living Room TV in safe preview mode (stock Google TV Home remains untouched)..."
  "$ADB_BIN" -s "$TARGET" shell am start -n com.livingroom.tvlauncher/.MainActivity
  echo ""
  echo "Once verified, make it your default Home screen by running:"
  echo "  $0 $TV_IP --set-default"
fi
