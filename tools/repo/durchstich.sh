#!/usr/bin/env bash
# durchstich.sh — Laufskript von make e2e-embedded: startet PostgreSQL aus referenzanwendung/compose.yaml und faehrt die
# Faelle des Quellsatzes durchstich ohne die Tags keycloak und ganzer-weg dagegen.
# Zusage: Projektname je Lauf (openiam-durchstich-<pid>-<zufall>), Port vom Host vergeben; zwei Klone stoeren einander
# nicht. Die Umgebung wird beim Ende entfernt, auch nach einem Fehler, samt Volume. Exit-Code ist der von gradle.sh;
# scheitert e2e-lauf.sh vor oder nach gradle.sh, ist er 2.
# Laufnachweis: tools/repo/e2e-lauf.sh legt ihn vor dem Start unter build/e2e/embedded/durchstichTest/ an (runId ist der
# Projektname) und schliesst ihn nach gradle.sh mit dessen Exit und den JUnit-Berichten; bricht der Lauf vorher ab, fehlt
# die Zeile exit.
# Kopplung: Das Image ist per Digest gepinnt (make compose-pin-check); fehlt es lokal, holt Compose es beim Start.
set -euo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
project="openiam-durchstich-$$-$RANDOM"
bash "$root/tools/repo/e2e-lauf.sh" beginn embedded e2e-embedded durchstichTest "$project"
base="$root/referenzanwendung/compose.yaml"
archive="$root/referenzanwendung/compose-archive.yaml"
compose=(docker compose -p "$project" -f "$base" -f "$archive")
schema_work="$(mktemp -d)"
OPENIAM_ARCHIVE_DIR="$schema_work/archive"
mkdir "$OPENIAM_ARCHIVE_DIR"
export OPENIAM_ARCHIVE_DIR

cleanup() {
	"${compose[@]}" down -v --remove-orphans >/dev/null 2>&1 || true
	rm -rf "$schema_work"
}
trap cleanup EXIT

schema_generator="$(bash "$root/tools/repo/durchstich-schema.sh" "$schema_work")"
"${compose[@]}" up -d --wait postgres
"${compose[@]}" exec -T postgres psql -v ON_ERROR_STOP=1 -1 -U postgres -d durchstich -f - \
	<"$schema_work/durchstich.sql" >/dev/null
address="$("${compose[@]}" port postgres 5432)"
[ -n "$address" ] || {
	echo "durchstich: kein Port fuer postgres" >&2
	exit 2
}
rc=0
OPENIAM_DURCHSTICH_JDBC_URL="jdbc:postgresql://$address/durchstich?user=postgres" \
	OPENIAM_DURCHSTICH_SCHEMA_GENERATOR="$schema_generator" \
	OPENIAM_ARCHIVE_COMPOSE_PROJECT="$project" \
	OPENIAM_ARCHIVE_COMPOSE_FILES="$base:$archive" \
	bash "$root/tools/repo/gradle.sh" durchstich || rc=$?
bash "$root/tools/repo/e2e-lauf.sh" ende embedded durchstichTest "$rc"
exit "$rc"
