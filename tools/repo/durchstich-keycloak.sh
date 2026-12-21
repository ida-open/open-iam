#!/usr/bin/env bash
# durchstich-keycloak.sh — Laufskript von make keycloak-e2e-embedded: startet PostgreSQL und Keycloak aus
# referenzanwendung/compose.yaml und compose-keycloak.yaml und faehrt Tests dagegen; das Target ruft es je Aufruf einmal.
# Aufruf: durchstich-keycloak.sh [keycloak|ganzer-weg] — `keycloak` (Vorgabe) faehrt die Tests der Provisionierung (Tag
# keycloak), `ganzer-weg` den ganzen Weg der Referenzanwendung (Tag ganzer-weg); das Argument geht an gradle.sh.
# Zusage: Projektname je Lauf (openiam-keycloak-<pid>-<zufall>), Ports vom Host vergeben; zwei Klone stoeren einander
# nicht. Je Lauf entstehen das Client-Geheimnis der technischen Identitaet, die Datei mit seinen Zugangsdaten (Art
# CLIENT_CREDENTIALS), das Kennwort des Keystores und ein selbstsigniertes Zertifikat fuer 127.0.0.1 (keytool aus dem
# Keycloak-Image); keines davon liegt im Repo, der Test erhaelt Geheimnis, Datei und Zertifikat aus der Umgebung
# (ADR-0063 Nr. 4). Den SecretProvider der Komposition speist die Datei, das Geheimnis allein die Kontrolle des Tests.
# Die Umgebung wird beim Ende entfernt, auch nach einem Fehler, samt Volume, Datei und Zertifikat. Exit-Code ist der
# von gradle.sh; scheitert e2e-lauf.sh vor oder nach gradle.sh, ist er 2.
# Laufnachweis: tools/repo/e2e-lauf.sh legt ihn vor dem Start unter build/e2e/embedded/<Task>/ an (Task keycloakTest bzw.
# ganzerWegTest, runId ist der Projektname) und schliesst ihn nach gradle.sh mit dessen Exit und den JUnit-Berichten;
# bricht der Lauf vorher ab, fehlt die Zeile exit.
# Kopplung: Im Aufruf `keycloak` haelt ein Test den Dienst keycloak dieses Projekts mit `docker compose pause` an und setzt
# ihn fort; Projekt und Compose-Dateien bekommt er ueber gradle.sh. Im Aufruf `ganzer-weg` haelt kein Test Keycloak an. Die Images sind per Digest gepinnt (make compose-pin-check); fehlt eines
# lokal, holt Compose es beim Start.
set -euo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
aufruf="${1:-keycloak}"
case "$aufruf" in
keycloak | ganzer-weg) ;;
*)
	echo "durchstich-keycloak: Aufruf: durchstich-keycloak.sh [keycloak|ganzer-weg]" >&2
	exit 2
	;;
esac
project="openiam-keycloak-$$-$RANDOM"
task=keycloakTest
[ "$aufruf" = keycloak ] || task=ganzerWegTest
bash "$root/tools/repo/e2e-lauf.sh" beginn embedded keycloak-e2e-embedded "$task" "$project"
base="$root/referenzanwendung/compose.yaml"
extra="$root/referenzanwendung/compose-keycloak.yaml"
archive="$root/referenzanwendung/compose-archive.yaml"
compose=(docker compose -p "$project" -f "$base" -f "$extra" -f "$archive")

# random: 32 Zeichen aus [A-Za-z0-9] aus /dev/urandom.
random() (
	set +o pipefail
	LC_ALL=C tr -dc 'A-Za-z0-9' </dev/urandom | {
		read -r -N 32 value
		printf '%s' "$value"
	}
)

tls="$(mktemp -d)"
OPENIAM_ARCHIVE_DIR="$tls/archive"
mkdir "$OPENIAM_ARCHIVE_DIR"
export OPENIAM_ARCHIVE_DIR
cleanup() {
	"${compose[@]}" down -v --remove-orphans >/dev/null 2>&1 || true
	rm -rf "$tls"
}
trap cleanup EXIT
chmod 755 "$tls"

OPENIAM_KEYCLOAK_CLIENT_SECRET="$(random)"
OPENIAM_KEYCLOAK_KEYSTORE_PASSWORD="$(random)"
OPENIAM_KEYCLOAK_TLS_DIR="$tls"
export OPENIAM_KEYCLOAK_CLIENT_SECRET OPENIAM_KEYCLOAK_KEYSTORE_PASSWORD OPENIAM_KEYCLOAK_TLS_DIR

# Datei des Betriebs fuer den SecretProvider der Referenzanwendung (ADR-0037 Nr. 9): ein JSON-Objekt der Art
# CLIENT_CREDENTIALS, Rechte 0600, im Verzeichnis des Laufs (das Verzeichnis ist in keytool und Keycloak eingebunden).
secret_file="$tls/keycloak-zugang.json"
(
	umask 077
	printf '{"clientId":"openiam-provisioning","clientSecret":"%s"}' "$OPENIAM_KEYCLOAK_CLIENT_SECRET" >"$secret_file"
)
chmod 600 "$secret_file"

keytool=("${compose[@]}" run --rm --no-deps --user "$(id -u):$(id -g)" -v "$tls:/tls" --entrypoint keytool keycloak)
"${keytool[@]}" -genkeypair -alias keycloak -keyalg EC -groupname secp256r1 -sigalg SHA256withECDSA -dname CN=localhost \
	-ext SAN=ip:127.0.0.1,dns:localhost -validity 1 -storetype PKCS12 -keystore /tls/server.p12 \
	-storepass:env KC_HTTPS_KEY_STORE_PASSWORD -keypass:env KC_HTTPS_KEY_STORE_PASSWORD >/dev/null 2>&1
"${keytool[@]}" -exportcert -rfc -alias keycloak -keystore /tls/server.p12 \
	-storepass:env KC_HTTPS_KEY_STORE_PASSWORD -file /tls/server.pem >/dev/null 2>&1

schema_work="$tls/schema"
mkdir "$schema_work"
schema_generator="$(bash "$root/tools/repo/durchstich-schema.sh" "$schema_work")"
"${compose[@]}" up -d --wait postgres keycloak
"${compose[@]}" exec -T postgres psql -v ON_ERROR_STOP=1 -1 -U postgres -d durchstich -f - \
	<"$schema_work/durchstich.sql" >/dev/null
postgres="$("${compose[@]}" port postgres 5432)"
keycloak="$("${compose[@]}" port keycloak 8443)"
[ -n "$postgres" ] && [ -n "$keycloak" ] || {
	echo "durchstich-keycloak: kein Port fuer postgres oder keycloak" >&2
	exit 2
}
rc=0
OPENIAM_DURCHSTICH_SCHEMA_GENERATOR="$schema_generator" \
OPENIAM_ARCHIVE_COMPOSE_PROJECT="$project" \
OPENIAM_ARCHIVE_COMPOSE_FILES="$base:$archive" \
OPENIAM_DURCHSTICH_JDBC_URL="jdbc:postgresql://$postgres/durchstich?user=postgres" \
	OPENIAM_KEYCLOAK_URL="https://$keycloak" \
	OPENIAM_KEYCLOAK_CA_FILE="$tls/server.pem" \
	OPENIAM_KEYCLOAK_SECRET_FILE="$secret_file" \
	OPENIAM_KEYCLOAK_COMPOSE_PROJECT="$project" \
	OPENIAM_KEYCLOAK_COMPOSE_FILES="$base:$extra" \
	bash "$root/tools/repo/gradle.sh" "$aufruf" || rc=$?
bash "$root/tools/repo/e2e-lauf.sh" ende embedded "$task" "$rc"
exit "$rc"
