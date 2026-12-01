#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Usage: $0 <TV_IP_ADDRESS>"
  exit 1
fi

TV_IP="$1"
TARGET="$TV_IP:5555"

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
"$ADB_BIN" -s "$TARGET" wait-for-device

echo "Disabling Home redirect AccessibilityService and restoring stock Google TV Home..."
SERVICE="com.livingroom.tvlauncher/com.livingroom.tvlauncher.service.HomeRedirectAccessibilityService"
EXISTING="$("$ADB_BIN" -s "$TARGET" shell settings get secure enabled_accessibility_services | tr -d '\r')"
if [ -n "$EXISTING" ] && [ "$EXISTING" != "null" ]; then
  REMAINING="$(printf '%s' "$EXISTING" | tr ':' '\n' | { grep -vxF "$SERVICE" || true; } | paste -sd: -)"
  if [ -z "$REMAINING" ]; then
    "$ADB_BIN" -s "$TARGET" shell settings delete secure enabled_accessibility_services >/dev/null 2>&1 || true
    "$ADB_BIN" -s "$TARGET" shell settings put secure accessibility_enabled 0
  else
    "$ADB_BIN" -s "$TARGET" shell settings put secure enabled_accessibility_services "$REMAINING"
  fi
fi

"$ADB_BIN" -s "$TARGET" shell pm enable com.google.android.apps.tv.launcherx >/dev/null 2>&1 || true
"$ADB_BIN" -s "$TARGET" shell pm enable com.google.android.tungsten.setupwraith >/dev/null 2>&1 || true
"$ADB_BIN" -s "$TARGET" shell cmd role add-role-holder --user 0 android.app.role.HOME com.google.android.apps.tv.launcherx >/dev/null 2>&1 || true
"$ADB_BIN" -s "$TARGET" shell am start -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null 2>&1 || true

echo "Rollback complete."
