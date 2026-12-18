#!/usr/bin/env bash
# Compila la web (frontend/) y la copia a la app Android (app/src/main/assets/web). Córrelo antes de generar el APK.
set -euo pipefail
cd "$(dirname "$0")/../../frontend"
yarn build
rm -rf ../android-native/app/src/main/assets/web
mkdir -p ../android-native/app/src/main/assets
cp -r build ../android-native/app/src/main/assets/web
