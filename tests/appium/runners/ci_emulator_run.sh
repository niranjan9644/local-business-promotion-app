#!/usr/bin/env bash
set -euo pipefail

adb wait-for-device
adb install -r app/build/outputs/apk/debug/app-debug.apk

nohup appium --address 127.0.0.1 --port 4723 --relaxed-security > appium_server.log 2>&1 &
APPIUM_PID=$!
trap 'kill "${APPIUM_PID}" 2>/dev/null || true' EXIT

APPIUM_READY=0
for i in $(seq 1 30); do
  if curl -sf http://127.0.0.1:4723/status > /dev/null; then
    echo "Appium server healthy (attempt ${i})"
    APPIUM_READY=1
    break
  fi
  sleep 2
done

if [ "${APPIUM_READY}" -ne 1 ]; then
  echo "Appium failed to become healthy:"
  cat appium_server.log || true
  exit 1
fi

curl -sf http://127.0.0.1:4723/status
echo ""

export TEST_ENV="GitHub-Actions"
export APPIUM_REPORT_DIR="${GITHUB_WORKSPACE}/Test Results/appium"
python tests/appium/runners/run_appium_suite.py
