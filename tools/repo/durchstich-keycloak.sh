#!/usr/bin/env bash
# durchstich-keycloak.sh — startet PostgreSQL und Keycloak aus referenzanwendung/compose.yaml (Profil keycloak) und faehrt
# die Tests der Provisionierung gegen Keycloak (Tag keycloak).
# Zusage: Projektname je Lauf (openiam-keycloak-<pid>-<zufall>), Ports vom Host vergeben; zwei Klone stoeren einander
# nicht. Die Umgebung wird beim Ende entfernt, auch nach einem Fehler, samt Volume. Exit-Code ist der von gradle.sh.
# Kopplung: Der Test haelt den Dienst keycloak dieses Projekts mit `docker compose pause` an und setzt ihn fort; Projekt
# und Compose-Datei bekommt er ueber gradle.sh. Die Images sind per Digest gepinnt (make compose-pin-check); fehlt eines
# lokal, holt Compose es beim Start.
set -euo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
project="openiam-keycloak-$$-$RANDOM"
file="$root/referenzanwendung/compose.yaml"
compose=(docker compose -p "$project" -f "$file" --profile keycloak)

cleanup() {
	"${compose[@]}" down -v --remove-orphans >/dev/null 2>&1 || true
}
trap cleanup EXIT

"${compose[@]}" up -d --wait
postgres="$("${compose[@]}" port postgres 5432)"
keycloak="$("${compose[@]}" port keycloak 8080)"
[ -n "$postgres" ] && [ -n "$keycloak" ] || {
	echo "durchstich-keycloak: kein Port fuer postgres oder keycloak" >&2
	exit 2
}
OPENIAM_DURCHSTICH_JDBC_URL="jdbc:postgresql://$postgres/durchstich?user=postgres" \
	OPENIAM_KEYCLOAK_URL="http://$keycloak" \
	OPENIAM_KEYCLOAK_COMPOSE_PROJECT="$project" \
	OPENIAM_KEYCLOAK_COMPOSE_FILE="$file" \
	bash "$root/tools/repo/gradle.sh" keycloak
