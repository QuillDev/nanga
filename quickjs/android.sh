#!/bin/bash
# android.sh OUT [TARGET]: builds the program that runs extensions on Android.
set -euo pipefail
out=$(realpath -m "$1"); target=${2:-aarch64-linux-android29}
cd "$(dirname "$0")"
want=755a7a2f1c432402e31d7b7e903be09ce30d73a3be6ed4c9f219e1c0621946c7
sdk=${ANDROID_HOME:-$HOME/.local/share/android-toolchain/sdk}
ndk=${ANDROID_NDK_HOME:-$(ls -1d "$sdk"/ndk/* | sort -V | tail -n 1)}
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
curl -fsSL --max-time 120 -o "$tmp/a.zip" https://github.com/quickjs-ng/quickjs/releases/download/v0.19.0/quickjs-amalgam.zip
echo "$want  $tmp/a.zip" | sha256sum -c --quiet
unzip -q -j "$tmp/a.zip" '*quickjs-amalgam.c' '*quickjs.h' -d "$tmp"
mkdir -p "$(dirname "$out")"
"$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/clang" "--target=$target" -O2 -D_GNU_SOURCE -fPIE -pie -fstack-protector-strong -w -Wl,-z,max-page-size=16384 -Wl,-s -I "$tmp" "$tmp/quickjs-amalgam.c" plugin.c -lm -o "$out"
