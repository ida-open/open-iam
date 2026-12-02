#!/usr/bin/env bash
# tausch.sh — Probe zu ADR-0037 Nr. 9: Sieht ein laufender Container den Tausch einer Datei per Umbenennen auf dem Host,
# wenn die Datei einzeln (wie bei Compose-Secrets) bzw. ihr Verzeichnis eingebunden ist? Die Werte sind Platzhalter.
# Aufruf: tausch.sh; braucht Docker und das Image unten (Digest wie in referenzanwendung/compose.yaml).
set -euo pipefail
IMAGE="postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f"
dir="$(mktemp -d)"
name="tausch-$$"
trap 'docker rm -f "$name-datei" "$name-verzeichnis" >/dev/null 2>&1 || true; rm -rf "$dir"' EXIT
mkdir -p "$dir/secrets"
chmod 755 "$dir" "$dir/secrets"
printf 'alt' >"$dir/secrets/wert"
chmod 644 "$dir/secrets/wert"
docker run -d --name "$name-datei" -v "$dir/secrets/wert:/run/secrets/wert:ro" --entrypoint sleep "$IMAGE" 60 >/dev/null
docker run -d --name "$name-verzeichnis" -v "$dir/secrets:/run/secrets:ro" --entrypoint sleep "$IMAGE" 60 >/dev/null
echo "vorher  datei=$(docker exec "$name-datei" cat /run/secrets/wert) verzeichnis=$(docker exec "$name-verzeichnis" cat /run/secrets/wert)"
printf 'neu' >"$dir/secrets/wert.tmp"
chmod 644 "$dir/secrets/wert.tmp"
mv "$dir/secrets/wert.tmp" "$dir/secrets/wert"
echo "nachher datei=$(docker exec "$name-datei" cat /run/secrets/wert) verzeichnis=$(docker exec "$name-verzeichnis" cat /run/secrets/wert)"
echo "docker $(docker version --format '{{.Server.Version}}'), $(date -u +%Y-%m-%dT%H:%M:%SZ)"
