#!/usr/bin/env bash
# auftragsmessung.sh <protokoll> — misst Provisionierungsauftraege: startet PostgreSQL und das Archiv aus den
# Compose-Dateien der E2E und misst den Durchsatz der Provisionierungsauftraege (AuftragsdurchsatzMessung).
# Zusage: <protokoll> fuehrt je Lauf eine Zeile mit Tabulatoren; das Skript nennt danach je Reihe den Median. Die
# Testumgebung wird beim Ende entfernt, auch nach einem Fehler, samt Volume. Kein Gate, kein Stempel, kein Laufnachweis.
# Der Task aus auftragsmessung.init.gradle.kts laeuft ohne Netz mit den gepinnten JDKs. Kopplung: JDKs, Gradle-Ablage und
# Schalter sind die von gradle.sh; durchstich-schema.sh ruft gradle.sh vorher und prueft dort Werkzeuge und Wrapper.
# MESS_AUFTRAEGE und MESS_RUNDEN aus der Umgebung setzen Auftraege je Lauf und Runden, ohne Angabe 230 und 2.
# Grenze: Das Messprogramm endet nach einer Ausnahme und nach 30 Minuten mit Exit 1.
# Exit: der von Gradle; 2, wenn <protokoll> fehlt oder PostgreSQL keinen Port nennt.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
[ -n "${1:-}" ] || {
	echo "Aufruf: auftragsmessung.sh <protokoll>" >&2
	exit 2
}
mkdir -p -- "$(dirname -- "$1")"
protokoll="$(cd "$(dirname -- "$1")" && pwd)/${1##*/}"
project="openiam-auftragsmessung-$$-$RANDOM"
base="$root/referenzanwendung/compose.yaml"
archive="$root/referenzanwendung/compose-archive.yaml"
compose=(docker compose -p "$project" -f "$base" -f "$archive")
work="$(mktemp -d)"
export OPENIAM_ARCHIVE_DIR="$work/archive"
mkdir "$OPENIAM_ARCHIVE_DIR"

cleanup() {
	"${compose[@]}" down -v --remove-orphans >/dev/null 2>&1 || true
	rm -rf "$work"
}
trap cleanup EXIT

generator="$(bash "$root/tools/repo/durchstich-schema.sh" "$work")"
"${compose[@]}" up -d --wait postgres
"${compose[@]}" exec -T postgres psql -v ON_ERROR_STOP=1 -1 -U postgres -d durchstich -f - \
	<"$work/durchstich.sql" >/dev/null
address="$("${compose[@]}" port postgres 5432)"
[ -n "$address" ] || {
	echo "auftragsmessung: kein Port fuer postgres" >&2
	exit 2
}
tools="$(cd -P "$root/.harness/state/tools" && pwd)"
jdks=""
for major in $(sed -n 's/^supported=//p' "$root/gradle/jvm-targets.properties" | tr ',' ' '); do
	version="$(sed -n "s/^jdk$major|\([^|]*\)|.*/\1/p" "$root/tools/repo/tool-pins.txt")"
	jdks="$jdks${jdks:+,}$tools/jdk$major-$version"
	[ "$major" != "$(sed -n 's/^default=//p' "$root/gradle/jvm-targets.properties")" ] ||
		export JAVA_HOME="$tools/jdk$major-$version"
done
unset JAVA_OPTS JAVA_TOOL_OPTIONS JDK_JAVA_OPTIONS _JAVA_OPTIONS
export GRADLE_USER_HOME="$root/.cache-gradle"
export GRADLE_OPTS="-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=1 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=1"
OPENIAM_DURCHSTICH_JDBC_URL="jdbc:postgresql://$address/durchstich?user=postgres" \
	OPENIAM_DURCHSTICH_SCHEMA_GENERATOR="$generator" \
	OPENIAM_ARCHIVE_COMPOSE_PROJECT="$project" \
	OPENIAM_ARCHIVE_COMPOSE_FILES="$base:$archive" \
	OPENIAM_AUFTRAGSMESSUNG_PROTOKOLL="$protokoll" \
	"$root/gradlew" -p "$root" --no-daemon --console=plain "-Dorg.gradle.java.installations.paths=$jdks" \
	-Pkotlin.compiler.execution.strategy=in-process --offline --dependency-verification strict \
	--init-script "$root/tools/repo/auftragsmessung.init.gradle.kts" :referenzanwendung:auftragsmessung

# Median je Konten und Replikaten; Lauf 0 waermt die JVM.
export LC_ALL=C
head -n1 "$protokoll" | cut -f2- | sed 's/^/median\t/'
for reihe in "neu	1" "neu	2" "unverändert	1" "unverändert	2"; do
	printf 'median\t%s' "$reihe"
	for spalte in 4 5 6 7 8; do
		awk -F '\t' -v r="$reihe" -v s="$spalte" '$1 > 0 && $2 "\t" $3 == r { print $s }' "$protokoll" | tr ',' '.' | sort -n |
			awk '{ w[NR] = $1 } END { printf "\t%s", (w[int((NR + 1) / 2)] + w[int(NR / 2) + 1]) / 2 }'
	done
	echo
done
