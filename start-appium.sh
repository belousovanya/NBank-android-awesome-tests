#!/bin/bash
set -eu

cd "$(dirname "$0")"
mkdir -p build/appium
cd build/appium

if [ ! -x node_modules/.bin/appium ] || [ ! -d node_modules/appium-uiautomator2-driver ]; then
    npm install --prefix . --no-audit --no-fund appium@3.9.1 appium-uiautomator2-driver@6.9.3
fi

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
echo "Starting Appium at http://127.0.0.1:4723 (Ctrl+C to stop)"
exec ./node_modules/.bin/appium --address 127.0.0.1 --port 4723 --log-level warn
