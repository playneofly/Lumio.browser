#!/usr/bin/env bash
set -euo pipefail

# Bootstrap a real Chromium Android ARM64 checkout and build Content Shell.
# Run this on a Linux machine with substantial free disk space and RAM.
# This intentionally does NOT replace Vortex's current engine yet.

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WORK_DIR="${CHROMIUM_WORK_DIR:-$ROOT_DIR/.chromium-work}"
DEPOT_TOOLS_DIR="${DEPOT_TOOLS_DIR:-$WORK_DIR/depot_tools}"
SRC_DIR="${CHROMIUM_SRC_DIR:-$WORK_DIR/src}"
OUT_DIR="${CHROMIUM_OUT_DIR:-$SRC_DIR/out/VortexArm64}"

mkdir -p "$WORK_DIR"

if [[ ! -d "$DEPOT_TOOLS_DIR/.git" ]]; then
  git clone https://chromium.googlesource.com/chromium/tools/depot_tools.git "$DEPOT_TOOLS_DIR"
fi

export PATH="$DEPOT_TOOLS_DIR:$PATH"

# First invocation bootstraps depot_tools' bundled Python runtime and helpers.
# Do this before calling fetch; fetch itself cannot run until bootstrap completes.
gclient --version
export DEPOT_TOOLS_UPDATE=0

if [[ ! -d "$SRC_DIR/.git" ]]; then
  if [[ -d "$SRC_DIR" && -n "$(ls -A "$SRC_DIR")" ]]; then
    echo "Chromium source directory exists but is not a Git checkout: $SRC_DIR" >&2
    exit 1
  fi
  cd "$WORK_DIR"
  fetch --nohooks android
fi

cd "$SRC_DIR"

# Sync Chromium's pinned third-party dependencies and Android build tools.
gclient sync --no-history

# ARM64 Android release-style configuration. Content Shell is a build
# validation target; it is not yet the Vortex browser host/embedder.
mkdir -p "$(dirname "$OUT_DIR")"
gn gen "$OUT_DIR" --args='target_os="android" target_cpu="arm64" is_debug=false is_component_build=false symbol_level=0'

autoninja -C "$OUT_DIR" content_shell_apk

APK_PATH="$OUT_DIR/apks/ContentShell.apk"
if [[ ! -f "$APK_PATH" ]]; then
  echo "Build completed but expected APK was not found at: $APK_PATH" >&2
  exit 1
fi

echo "Chromium Content Shell APK: $APK_PATH"
