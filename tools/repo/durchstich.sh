#!/usr/bin/env bash
# durchstich.sh — startet PostgreSQL aus referenzanwendung/compose.yaml und faehrt den Durchstich-Test dagegen.
# Zusage: Projektname je Lauf (openiam-durchstich-<pid>-<zufall>), Port vom Host vergeben; zwei Klone stoeren einander
# nicht. Die Umgebung wird beim Ende entfernt, auch nach einem Fehler, samt Volume. Exit-Code ist der von gradle.sh.
# Kopplung: Das Image ist per Digest gepinnt (make compose-pin-check); fehlt es lokal, holt Compose es beim Start.
set -euo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
project="openiam-durchstich-$$-$RANDOM"
compose=(docker compose -p "$project" -f "$root/referenzanwendung/compose.yaml")
schema_generator=ghcr.io/pt9912/d-migrate:1.17.0@sha256:ff2c2d8ce5f359ba0607d17ed3bd6d95b619941d31e456db7d557e5e75e39f2e

cleanup() {
	"${compose[@]}" down -v --remove-orphans >/dev/null 2>&1 || true
}
trap cleanup EXIT

if ! docker image inspect "$schema_generator" >/dev/null 2>&1; then
	docker pull "$schema_generator"
fi
"${compose[@]}" up -d --wait
address="$("${compose[@]}" port postgres 5432)"
[ -n "$address" ] || {
	echo "durchstich: kein Port fuer postgres" >&2
	exit 2
}
OPENIAM_DURCHSTICH_JDBC_URL="jdbc:postgresql://$address/durchstich?user=postgres" \
	OPENIAM_DURCHSTICH_SCHEMA_GENERATOR="$schema_generator" \
	bash "$root/tools/repo/gradle.sh" durchstich
