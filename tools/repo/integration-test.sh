#!/usr/bin/env bash
# integration-test.sh — Laufskript einer Integrations- oder Generator-Einheit (SPEC-542 Anm. 10 Nr. 2 und Nr. 8 b)).
# Aufruf: integration-test.sh integration <projekt> <kennung> <projektverzeichnis>
#         integration-test.sh ddl <projektverzeichnis> <image>
#         integration-test.sh ddl-schreiben <projektverzeichnis> <neutrales-schema> <image>
#         integration-test.sh vergleich <bericht-integration> <bericht-contract-test> <ports>   (Probe)
# Aufrufer von integration und ddl ist tools/repo/stempel.sh integration, nach Formpruefung und Hash; von ddl-schreiben
# das Schreibtarget in repo.mk.
# integration: faehrt den Task integrationTest des Projekts ueber tools/repo/gradle.sh unter einem Compose-Projekt je
# Lauf (openiam-it-<pid>-<zufall>) mit allein der Datei src/integration/compose.yaml und ohne COMPOSE_FILE; die Faelle
# legen ihre Dienste an und starten sie, dieses Skript entfernt sie samt Volumes beim Ende, auch nach einem Fehler. Der
# Bericht der Faelle nach SPEC-081 liegt danach unter build/reports/integration-test/<kennung>/contract-test.json. PASS
# verlangt Gradle-Exit 0, einen Bericht mit Status PASS, genau die Ports aus src/integration/ports des Projekts und je
# Port dieselbe Menge der ruleId wie im Bericht von make contract-test (build/reports/contract-test/contract-test.json).
# ddl: erzeugt mit dem Image ohne Netz aus src/integration/fixtures/ddl/schema.yaml das DDL und vergleicht es Byte fuer
# Byte mit schema.sql. Vorher vergleicht es dasselbe Erzeugnis mit einer Kopie von schema.sql mit einem geaenderten Byte
# und verlangt Ungleichheit.
# ddl-schreiben: schreibt <neutrales-schema> als schema.yaml und das daraus erzeugte DDL als schema.sql; beide Dateien
# entstehen erst, wenn beide erzeugt sind.
# Exit 0 PASS, 1 FAIL (Vertragsfaelle weichen ab, Faelle rot, DDL weicht ab), 2 ERROR (Aufruf, Docker, Image, Werkzeug,
# Bericht fehlt, Gegenprobe des Vergleichs greift nicht).
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"

die() {
	echo "integration-test.sh: $*" >&2
	exit 2
}

# faelle <bericht> [<port>]: je Befund des Berichts `portId TAB ruleId`, sortiert und ohne Doppel; mit <port> allein
# dessen Befunde.
faelle() {
	LC_ALL=C awk -v port="${2:-}" '
		match($0, /"ruleId":"[^"]*","portId":"[^"]*"/) {
			t = substr($0, RSTART, RLENGTH)
			split(t, f, "\"")
			if (port == "" || f[8] == port) print f[8] "\t" f[4]
		}' "$1" | LC_ALL=C sort -u
}

# vergleich <bericht-integration> <bericht-contract-test> <ports>: Exit 0, wenn der erste Bericht genau die Ports der
# Datei <ports> nennt (je Zeile eine portId) und jeder dieselbe Menge der ruleId hat wie im zweiten; sonst 1 mit den
# abweichenden Ports und Faellen.
vergleich() {
	local port abweichung=0 ports soll
	[ -s "$3" ] || { echo "integration-test: $3 nennt keinen Port" >&2 && return 1; }
	ports="$(faelle "$1" | cut -f1 | LC_ALL=C sort -u)"
	soll="$(grep -v '^$' "$3" | LC_ALL=C sort -u)"
	if [ "$ports" != "$soll" ]; then
		echo "integration-test: Ports des Berichts weichen von $3 ab (< Bericht, > Soll):" >&2
		diff <(printf '%s\n' "$ports") <(printf '%s\n' "$soll") | grep '^[<>]' >&2 || true
		return 1
	fi
	while IFS= read -r port; do
		if ! diff <(faelle "$1" "$port") <(faelle "$2" "$port") >"$tmp/diff"; then
			echo "integration-test: Vertragsfaelle von $port weichen vom Fake-Lauf ab (< Integration, > make contract-test):" >&2
			grep '^[<>]' "$tmp/diff" >&2 || true
			abweichung=1
		fi
	done <<<"$ports"
	return "$abweichung"
}

# erzeugen <arbeit> <image>: <arbeit>/schema.sql aus <arbeit>/schema.yaml mit dem Generator, ohne Netz.
erzeugen() {
	docker image inspect "$2" >/dev/null 2>&1 || die "Image $2 fehlt lokal — docker pull $2"
	docker run --rm --pull never --network none --user "$(id -u):$(id -g)" \
		--mount "type=bind,source=$1,target=/schema" -w /schema "$2" schema generate \
		--source /schema/schema.yaml --target postgresql --output /schema/schema.sql --deterministic --strict \
		>"$1/generator.log" 2>&1 || { cat "$1/generator.log" >&2 && die "der Generator scheitert"; }
}

tmp="$(mktemp -d)" || die "mktemp scheitert"
trap 'rm -rf "$tmp"' EXIT

case "${1:-}" in
integration)
	[ $# -eq 4 ] || die "Aufruf: integration-test.sh integration <projekt> <kennung> <projektverzeichnis>"
	projekt="$2" kennung="$3" verz="$4"
	compose="$root/$verz/src/integration/compose.yaml"
	bericht="$root/build/reports/integration-test/$kennung"
	name="openiam-it-$$-$RANDOM"
	unset COMPOSE_FILE COMPOSE_PROJECT_NAME
	rm -rf "$bericht"
	mkdir -p "$bericht"
	trap 'docker compose -p "$name" -f "$compose" down -v --remove-orphans >/dev/null 2>&1 || true; rm -rf "$tmp"' EXIT
	rc=0
	bash "$root/tools/repo/gradle.sh" integration "$projekt" "$name" "$bericht" || rc=$?
	json="$bericht/contract-test.json"
	[ -f "$json" ] || die "Bericht $json fehlt (Gradle-Exit $rc)"
	[ "$rc" -eq 0 ] || { echo "integration-test: $kennung Gradle-Exit $rc" >&2 && exit 1; }
	head -n 1 "$json" | grep -q '^{"gate":"contract-test","status":"PASS"' ||
		{ echo "integration-test: $json traegt keinen Status PASS" >&2 && exit 1; }
	vergleich "$json" "$root/build/reports/contract-test/contract-test.json" "$root/$verz/src/integration/ports" || exit 1
	;;
ddl)
	[ $# -eq 3 ] || die "Aufruf: integration-test.sh ddl <projektverzeichnis> <image>"
	fixtures="$root/$2/src/integration/fixtures/ddl"
	cp "$fixtures/schema.yaml" "$tmp/schema.yaml"
	erzeugen "$tmp" "$3"
	erstes="$(head -c 1 "$fixtures/schema.sql")"
	ersatz=x
	[ "$erstes" != x ] || ersatz=y
	{ printf '%s' "$ersatz" && tail -c +2 "$fixtures/schema.sql"; } >"$tmp/gegenprobe.sql"
	if cmp -s "$tmp/schema.sql" "$tmp/gegenprobe.sql"; then
		die "Gegenprobe: eine Kopie des DDL mit geaendertem Byte gleicht dem Erzeugnis"
	fi
	cmp -s "$tmp/schema.sql" "$fixtures/schema.sql" ||
		{ echo "integration-test: DDL aus $fixtures/schema.yaml weicht von schema.sql ab — make integration-ddl-schreiben-<projekt>" >&2 && exit 1; }
	;;
ddl-schreiben)
	[ $# -eq 4 ] || die "Aufruf: integration-test.sh ddl-schreiben <projektverzeichnis> <neutrales-schema> <image>"
	fixtures="$root/$2/src/integration/fixtures/ddl"
	[ -f "$root/$3" ] || die "neutrales Schema $3 fehlt"
	cp "$root/$3" "$tmp/schema.yaml"
	erzeugen "$tmp" "$4"
	mkdir -p "$fixtures"
	cp "$tmp/schema.yaml" "$fixtures/schema.yaml.neu"
	cp "$tmp/schema.sql" "$fixtures/schema.sql.neu"
	mv "$fixtures/schema.yaml.neu" "$fixtures/schema.yaml"
	mv "$fixtures/schema.sql.neu" "$fixtures/schema.sql"
	echo "integration-test: $fixtures/schema.yaml und schema.sql geschrieben"
	;;
vergleich)
	[ $# -eq 4 ] || die "Aufruf: integration-test.sh vergleich <bericht-integration> <bericht-contract-test> <ports>"
	vergleich "$2" "$3" "$4" || exit 1
	;;
*) die "Aufruf: integration-test.sh integration|ddl|ddl-schreiben|vergleich ..." ;;
esac
