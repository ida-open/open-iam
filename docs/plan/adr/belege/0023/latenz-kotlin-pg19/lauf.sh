#!/usr/bin/env bash
# Baut den Prototyp im Maven-Image, faehrt die Umgebung hoch, fuehrt die Phasen des Lastgenerators aus und raeumt auf.
# Aufruf: bash lauf.sh <protokolldatei> <phase>...; Phasen: laden[:faeden], lauf:<name>:<relevant|nicht>:<s>:<warmup s>,
# abfragen:<s>:<warmup s>, stand. PROJEKT=<name> setzt eine stehende Umgebung fort (ohne Schema), BEHALTEN=1 laesst
# sie stehen. OBJEKTE setzt die Zahl der Objekte (Vorgabe 1000000).
set -euo pipefail

verzeichnis="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
protokoll="${1:?Protokolldatei}"
shift
maven="maven@sha256:61c60c5067000064367b5d0160e8be2f1b52c2b184237971d0503b21fe4b0af7"
java="eclipse-temurin@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d"
bau="$(mktemp -d)"
projekt="${PROJEKT:-s036-$$-${RANDOM}}"
export APP="$bau/target" SCHLUESSEL="$bau/schluessel"

compose() { docker compose -p "$projekt" -f "$verzeichnis/compose.yaml" "$@"; }
aufraeumen() {
  if [[ "${BEHALTEN:-0}" != 1 ]]; then compose --profile last down -v --remove-orphans >/dev/null 2>&1 || true; fi
  rm -rf "$bau"
}
trap aufraeumen EXIT
trap 'exit 130' INT TERM

# Gebaut wird in einem Verzeichnis ausserhalb des Repos. MAVEN_ABLAGE haelt Abhaengigkeiten ueber Laeufe hinweg.
ablage="${MAVEN_ABLAGE:-$bau/m2}"
mkdir -p "$ablage" "$SCHLUESSEL"
cp -r "$verzeichnis/pom.xml" "$verzeichnis/src" "$bau/"
docker run --rm -u "$(id -u):$(id -g)" -e HOME=/tmp -v "$bau:/bau" -v "$ablage:/m2" "$maven" \
  mvn -q -B -Dmaven.repo.local=/m2 -f /bau/pom.xml package
docker run --rm -u "$(id -u):$(id -g)" -v "$APP:/app:ro" -v "$SCHLUESSEL:/s" "$java" \
  java -cp "/app/classes:/app/lib/*" beleg.HauptKt schluessel /s
chmod a+r "$SCHLUESSEL"/*

neu=1
if [[ -n "${PROJEKT:-}" ]] && compose ps -q db | grep -q .; then neu=0; fi
compose up -d --wait db >/dev/null
if [[ "$neu" == 1 ]]; then compose exec -T db psql -q -U postgres -d messung -f /proto/schema.sql >/dev/null; fi
compose up -d --force-recreate anwendung >/dev/null

{
  echo "START $(date -u +%FT%TZ) projekt=$projekt neu=$neu phasen=$*"
  echo "RECHNER cpus=$(nproc) last=$(cut -d' ' -f1-3 /proc/loadavg) modell=$(sed -n 's/^model name[^:]*: //p' /proc/cpuinfo | head -1) speicher_gb=$(free -g | awk '/^Mem:/ {print $2}')"
  echo "ZUTEILUNG kerne_anwendung_db=${KERNE:-0,1,2} kern_last=${KERN_LAST:-3} pool=${POOL:-16} objekte=${OBJEKTE:-1000000}"
  compose exec -T db psql -At -U postgres -d messung -c "SELECT 'DATENBANK ' || version()" \
    -c "SELECT 'EINSTELLUNG ' || name || '=' || setting FROM pg_settings WHERE name IN ('shared_buffers', 'fsync', 'synchronous_commit', 'full_page_writes', 'wal_sync_method', 'max_wal_size', 'default_transaction_isolation')"
  compose --profile last run --rm -T last \
    java -Xmx512m -cp "/app/classes:/app/lib/*" beleg.HauptKt last "$@"
  compose logs --no-color anwendung | tail -n 40 | sed 's/^/ANWENDUNGSLOG /'
  echo "SCHLUSS $(date -u +%FT%TZ) last=$(cut -d' ' -f1-3 /proc/loadavg)"
} 2>&1 | tee "$protokoll"
