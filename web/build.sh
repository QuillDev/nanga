#!/usr/bin/env bash
# Builds the site and its server into OUT (build/web).
set -euo pipefail
cd "$(dirname "$0")/.."
out=${1:-build/web}
export BLOOD=${BLOOD:-$HOME/.blood/toolchains/v0.0.24/blood}
rm -rf "$out"; mkdir -p "$out/site"
bash quickjs/fetch.sh
sh nako-native/scripts/build-wasm.sh nanga.web "$out/site"
cp web/site/* "$out/site/"
cp -r extensions "$out/extensions"
"$BLOOD" build nanga.server.main -o "$out/nanga-server"
