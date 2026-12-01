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

cleanup() {
	"${compose[@]}" down -v --remove-orphans >/dev/null 2>&1 || true
}
trap cleanup EXIT

"${compose[@]}" up -d --wait
address="$("${compose[@]}" port postgres 5432)"
[ -n "$address" ] || {
	echo "durchstich: kein Port fuer postgres" >&2
	exit 2
}
OPENIAM_DURCHSTICH_JDBC_URL="jdbc:postgresql://$address/durchstich?user=postgres" \
	bash "$root/tools/repo/gradle.sh" durchstich
