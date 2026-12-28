#!/usr/bin/env bash
# Builds the debug APK.
set -euo pipefail
cd "$(dirname "$0")/.."
lib=android/blood/build/lib/arm64-v8a
export ANDROID_HOME=${ANDROID_HOME:-$HOME/.local/share/android-toolchain/sdk}
mkdir -p "$lib"
bash quickjs/android.sh "$lib/libnanga_plugin.so" ${PLUGIN_TARGET:-}
bash nako-native/android-view/build.sh nanga.android "$lib"
android/gradlew -p android assembleDebug
