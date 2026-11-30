#!/usr/bin/env bash
# Startet die Messumgebung, schreibt das Protokoll und raeumt auf.
# Aufruf: bash docs/plan/adr/belege/0023/audit-kette-pg19/lauf.sh [protokolldatei]; WDH und T_* wirken wie in messen.sh.
set -euo pipefail

hier=$(cd "${BASH_SOURCE[0]%/*}" && pwd)
protokoll=${1:-$hier/protokoll/messlauf.txt}
projekt="audit-kette-$$-$RANDOM"
dc=(docker compose -p "$projekt" -f "$hier/compose.yaml")

trap '"${dc[@]}" down -v --remove-orphans' EXIT
"${dc[@]}" up -d --wait

{
  echo "=== Rechner und Speicher"
  docker info --format 'Docker {{.ServerVersion}}, Kernel {{.KernelVersion}}, CPUs {{.NCPU}}, RAM {{.MemTotal}} Byte, Datenwurzel {{.DockerRootDir}}'
  echo "--- Dateisystem des Daten-Volumes (im Container)"
  "${dc[@]}" exec -T db sh -c 'df -PT /var/lib/postgresql; grep " /var/lib/postgresql " /proc/mounts'
  echo "--- Blockgeraete mit Modell (im Container, /sys)"
  "${dc[@]}" exec -T db sh -c 'for d in /sys/block/nvme*; do echo "${d##*/}: $(cat "$d/device/model")"; done'
  echo "--- Zuteilungen"
  "${dc[@]}" config | grep -E '^  [a-z]+:$|cpus|mem_limit|memswap_limit|image:'
  echo "--- pg_test_fsync auf dem Daten-Volume"
  "${dc[@]}" exec -T -u postgres db pg_test_fsync -s 1 -f /var/lib/postgresql/fsync.probe
  "${dc[@]}" exec -T -e WDH -e T_SPEEDUP -e T_MESSEN -e T_RATE -e T_LAST last bash /proto/messen.sh
} > "$protokoll" 2>&1

echo "Protokoll: $protokoll"
