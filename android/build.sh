#!/usr/bin/env bash
# Builds the debug APK. Needs nako-native's Android libraries and arm64 OpenSSL in NAKO_ANDROID_DEPS.
set -euo pipefail
cd "$(dirname "$0")/.."
lib=android/blood/build/lib/arm64-v8a
deps=${NAKO_ANDROID_DEPS:-$HOME/.cache/nako-android-deps}
export ANDROID_HOME=${ANDROID_HOME:-$HOME/.local/share/android-toolchain/sdk}
mkdir -p "$lib"
cp "$deps"/lib/lib{ssl,crypto}.a "$lib/"
bash quickjs/android.sh "$lib/libnanga_plugin.so" ${PLUGIN_TARGET:-}
bash nako-native/android-view/build.sh nanga.android "$lib"
android/gradlew -p android assembleDebug
