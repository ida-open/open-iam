#!/bin/sh
# Probe P3: Namen mit 72 und 75 Byte, Datei gegen Datei, ohne Datenbank und ohne Netz (Image in dm.sh);
# Protokoll: run.out. schema migrate kennt --deterministic nicht.
set -u
cd "$(dirname "$0")"
./dm.sh --version
./dm.sh schema validate --source long.yaml; echo "validate $?"
./dm.sh schema generate --source long.yaml --target postgresql --deterministic --output long.sql --report long.report.yaml
echo "generate $?"
./dm.sh schema migrate --source long.yaml --target file:long.yaml --dialect postgresql --deterministic \
  --output M.sql --report M.report.yaml 2>&1 | tail -1
