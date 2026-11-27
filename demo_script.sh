#!/usr/bin/env bash
# ==============================================================================
# NanoTriage — Master Demo Screen Recording & Device Automation Script
# ==============================================================================

echo "🚀 Starting 100-second NanoTriage screen recording on device..."

adb shell "screenrecord --time-limit 100 /sdcard/Download/nanotriage_guaranteed_master_demo.mp4 & PID=\$!; \
sleep 3 && input tap 300 700 && sleep 2 && input tap 540 1370 && sleep 3 && input swipe 540 1800 540 600 500 && \
sleep 2 && input tap 250 1200 && sleep 2 && input swipe 540 1800 540 800 500 && sleep 2 && input tap 540 2100 && \
sleep 3 && input swipe 540 600 540 2000 300 && sleep 2 && input tap 300 1100 && sleep 2 && input tap 540 1370 && \
sleep 3 && input swipe 540 1800 540 600 500 && sleep 3 && input swipe 540 600 540 2000 300 && sleep 2 && \
svc wifi disable && svc data disable && sleep 2 && input tap 750 700 && sleep 2 && input tap 540 1370 && \
sleep 3 && input swipe 540 1800 540 600 500 && sleep 3 && svc wifi enable && svc data enable && sleep 2 && \
input swipe 540 600 540 2000 300 && sleep 2 && input tap 900 260 && sleep 2 && input tap 350 1260 && \
sleep 2 && input tap 660 1690 && sleep 2 && input swipe 800 700 200 700 300 && sleep 2 && input tap 700 700 && \
sleep 2 && input tap 540 1370 && sleep 3 && input swipe 540 1800 540 600 500 && sleep 3 && \
input swipe 540 600 540 2000 300 && sleep 2 && input tap 850 880 && sleep 3 && input tap 540 1370 && \
sleep 3 && input swipe 540 1800 540 600 500 && sleep 4 && wait \$PID"

echo "📥 Pulling recorded MP4 video to project directory..."
adb pull /sdcard/Download/nanotriage_guaranteed_master_demo.mp4 ./nanotriage_demo.mp4

echo "✓ Master demo video saved successfully to ./nanotriage_demo.mp4"
