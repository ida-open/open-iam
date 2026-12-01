#!/usr/bin/env bash
# Baut den Prototyp im Maven-Image, faehrt die Umgebung hoch, laeuft einen Plan und raeumt auf.
# Aufruf: bash lauf.sh <plandatei> <protokolldatei>; die Plandatei liegt in diesem Verzeichnis.
set -euo pipefail

verzeichnis="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
plan="${1:?Plandatei in diesem Verzeichnis}"
protokoll="${2:?Protokolldatei}"
maven="maven@sha256:61c60c5067000064367b5d0160e8be2f1b52c2b184237971d0503b21fe4b0af7"
bau="$(mktemp -d)"
projekt="s1p2-$$-${RANDOM}"
export APP="$bau/target"

compose() { docker compose -p "$projekt" -f "$verzeichnis/compose.yaml" "$@"; }
aufraeumen() {
  compose --profile steuerung down -v --remove-orphans >/dev/null 2>&1 || true
  rm -rf "$bau"
}
trap aufraeumen EXIT
trap 'exit 130' INT TERM

# Gebaut wird in einem Verzeichnis ausserhalb des Repos. MAVEN_ABLAGE haelt Abhaengigkeiten ueber Laeufe hinweg.
ablage="${MAVEN_ABLAGE:-$bau/m2}"
mkdir -p "$ablage"
cp -r "$verzeichnis/pom.xml" "$verzeichnis/src" "$bau/"
docker run --rm -u "$(id -u):$(id -g)" -e HOME=/tmp -v "$bau:/bau" -v "$ablage:/m2" "$maven" \
  mvn -q -B -Dmaven.repo.local=/m2 -f /bau/pom.xml package

compose up -d --wait db >/dev/null
compose exec -T db psql -q -U postgres -d messung -f /proto/schema.sql >/dev/null
compose up -d worker1 worker2 >/dev/null

{
  echo "START $(date -u +%FT%TZ) plan=$plan"
  echo "RECHNER cpus=$(nproc) last=$(cut -d' ' -f1-3 /proc/loadavg) modell=$(sed -n 's/^model name[^:]*: //p' /proc/cpuinfo | head -1)"
  echo "ZUTEILUNG kerne_db_worker=${KERNE:-0,2,4} kern_steuerung=${KERN_STEUERUNG:-6}"
  sed 's/^/PLAN /' "$verzeichnis/$plan"
  sleep 3
  compose --profile steuerung run --rm -T steuerung \
    java -Xmx256m -cp "/app/classes:/app/lib/*" beleg.ModellKt steuerung "/proto/$plan"
  compose logs --no-color worker1 worker2 | tail -n 40 | sed 's/^/WORKERLOG /'
  echo "SCHLUSS $(date -u +%FT%TZ) last=$(cut -d' ' -f1-3 /proc/loadavg)"
} 2>&1 | tee "$protokoll"
