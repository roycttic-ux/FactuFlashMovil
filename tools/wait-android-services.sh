#!/usr/bin/env bash
set -euo pipefail

for attempt in $(seq 1 60); do
  boot=$(timeout 2 adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)
  if [[ "$boot" == "1" ]]; then
    package=$(timeout 2 adb shell service check package 2>/dev/null || true)
    activity=$(timeout 2 adb shell service check activity 2>/dev/null || true)
    if grep -q "found" <<< "$package" && grep -q "found" <<< "$activity"; then
      echo "Android terminó de iniciar: servicios package y activity disponibles."
      exit 0
    fi
  fi
  echo "Esperando servicios de Android (intento $attempt/60)..."
  sleep 2
done

echo "El emulador informó el fin del arranque, pero package/activity no quedaron disponibles." >&2
exit 1
