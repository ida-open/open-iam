#!/usr/bin/env bash
# werte-check.sh — prueft die Listen wechselnder Werte der Aufzeichnung (LH-QA-20).
# Aufruf: werte-check.sh [<liste>...]; ohne Angabe jede wechselnd*.tsv neben diesem Skript.
# Zusage: Exit 0, wenn openiam.aufzeichnung.sonde.Wechselnd jede Liste liest: Form, Regel, Muster, Ersatz, Grund, und
# kein Name, der ein Geheimnis benennt (Passwort, Secret, Token, Key), unter der Regel wert oder verzeichnis. Diese
# Regeln legen den Wert lesbar in die Konfiguration einer weiteren JVM.
# Exit 2: ein Befund mit Liste, Zeile und Grund, eine Liste oder das JDK fehlt, oder die Selbstprobe davor scheitert: je
# Art von Geheimnis eine Liste, die abgewiesen wird, und eine gueltige.
# Grenze: Ein Geheimnis unter einem anderen Namen sieht die Pruefung nicht. Ohne Build und ohne Netz.
set -euo pipefail

ort="$(cd "${BASH_SOURCE[0]%/*}" && pwd)"
root="$(cd "$ort/../../.." && pwd)"
java="$root/.harness/state/tools/jdk21/bin/java"

die() {
	echo "werte-check: $*" >&2
	exit 2
}

[ -x "$java" ] || die "$java fehlt — ./.viper.sh"
probe="$(mktemp -d)"
trap 'rm -rf "$probe"' EXIT
# lesen <liste>...: die Sonde liest die Listen wie beim Start eines Testprozesses.
lesen() {
	"$java" -Xmx256m -XX:TieredStopAtLevel=1 "$root/build-logic/src/main/java/openiam/aufzeichnung/sonde/Wechselnd.java" "$@"
}

printf '%s\twert\tab\t<a>\tProbe\n' PROBE_KEYCLOAK_PROJEKT >"$probe/gueltig.tsv"
printf '%s\tteil\tab\t<a>\tProbe\n' PROBE_CLIENT_SECRET >>"$probe/gueltig.tsv"
lesen "$probe/gueltig.tsv" || die "Selbstprobe: eine gueltige Liste wird abgewiesen"
for name in wert:PROBE_PASSWORD wert:probe.clientSecret wert:PROBE_KEYS wert:probe.token wert:PROBE_KEYCLOAK_KEY \
	verzeichnis:PROBE_SECRET; do
	regel="${name%%:*}" name="${name#*:}"
	printf '%s\t%s\tab\t<a>\tProbe\n' "$name" "$regel" >"$probe/geheim.tsv"
	rc=0
	meldung="$(lesen "$probe/geheim.tsv" 2>&1)" || rc=$?
	[[ "$rc" -eq 2 && "$meldung" == "geheim.tsv:1: $name benennt ein Geheimnis"* ]] ||
		die "Selbstprobe: $name unter $regel wird nicht abgewiesen"
done

if [ "$#" -eq 0 ]; then
	shopt -s nullglob
	set -- "$ort"/wechselnd*.tsv
fi
for liste in "$@"; do [ -f "$liste" ] || die "$liste fehlt"; done
lesen "$@" || exit 2
echo "werte-check: $# Liste(n) geprueft"
