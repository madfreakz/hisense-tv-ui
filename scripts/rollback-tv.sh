#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Usage: $0 <TV_IP_ADDRESS>"
  exit 1
fi

TV_IP="$1"
TARGET="$TV_IP:5555"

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
"$ADB_BIN" -s "$TARGET" wait-for-device

echo "Re-enabling stock Google TV Home launcher..."
"$ADB_BIN" -s "$TARGET" shell pm enable com.google.android.apps.tv.launcherx
"$ADB_BIN" -s "$TARGET" shell am start -n com.google.android.apps.tv.launcherx/.MainActivity >/dev/null 2>&1 || true

echo "Rollback complete."
