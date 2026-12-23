#!/bin/bash
# Signs an unsigned release APK with the local key: scripts/sign-release.sh in.apk out.apk
set -euo pipefail
cd "$(dirname "$0")/.."
sdk="${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}"
tools="$(ls -d "$sdk"/build-tools/* | sort -V | tail -1)"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
"$tools/zipalign" -P 16 -f 4 "$1" "$tmp/aligned.apk"
"$tools/apksigner" sign --ks keys/yolovault.p12 --ks-key-alias yolovault \
  --ks-pass file:keys/password.txt --out "$2" "$tmp/aligned.apk"
"$tools/apksigner" verify --print-certs "$2" | head -2
