#!/usr/bin/env bash
# solid-fixtures.sh — die Beispiele von solid-check (SPEC-077, SPEC-080, SPEC-082 ARCH-NEG-06 und ARCH-NEG-32,
# SPEC-111).
# Aufruf: solid-fixtures.sh
# Zusage: Exit 0 genau dann, wenn
#   (1) ein Lauf von tools/repo/solid-check.sh allein ueber tools/repo/solid/fixtures/beispiel/, mit den Ausnahmen
#       tools/repo/solid/fixtures/ausnahmen.txt, heute = 2030-06-15 und dem Beispiel Z04 als Traeger der Wanduhr, mit
#       Exit 1 endet, seine Befundzeilen
#       `pfad:zeile: regel ergebnis [exceptionId]` als Multimenge gleich denen in tools/repo/solid/fixtures/erwartet.txt
#       sind, solid-check.json und solid-check.xml darunter Status FAIL bzw. so viele failures wie FAIL-Zeilen tragen und
#       solid-check.json jeden Schluessel der Feldmenge im ganzen Bericht so oft traegt wie vorgesehen: gate, status und
#       befunde einmal, ruleId, modul, datei, zeile, ergebnis und exceptionId je einmal je Befundzeile; die Zaehlung
#       ordnet kein Vorkommen einem Befund zu und prueft weder Werte, Typen noch den Aufbau des JSON: ein Befund ohne und
#       ein anderer mit doppeltem Schluessel gleichen sich aus, ein zusaetzlicher Schluessel faellt nicht auf,
#   (2) jeder Fall in faelle_ausnahme und faelle_slice (an die Ausnahmen der Beispiele gehaengt) und in faelle_konfig (Aenderung von
#       tools/repo/solid/detekt.yml) fuer sich mit Exit 2 endet, ohne die Zeile `solid-check: Werkzeuge starten`, ebenso
#       eine Pruefmenge allein aus Java, und eine Konfiguration mit fall_fremde_regel nach den Werkzeugen mit Exit 2 und
#       der Meldung der unbekannten Regel endet; ein Fall in faelle_slice nennt Ausnahme und Grund; mit --nur-ausnahmen
#       enden die Ausnahmen der Beispiele, darunter abgelaufene, mit Exit 0 ohne die Zeile zu den Werkzeugen und
#       E10-DONE mit Exit 2, und beide lassen den Bericht aus (1) unveraendert, und
#   (3) erwartet.txt genau die Faelle der Dateien unter beispiel/ fuehrt: jede Datei beginnt mit einem Fall
#       <Buchstabe><zwei Ziffern>, und jeder Fall in erwartet.txt hat eine Datei, und
#   (4) ein Lauf aus einer Wurzel unter dem Arbeitsverzeichnis (Kopie der Dateien, die solid-check liest, samt
#       tools/repo/solid/detekt.yml, mit git init), deren Kotlin-Pfade als <Wurzel>/<Pfad>, mit ':' verbunden, mehr
#       als 131072 Bytes ergeben (eine Kopie von H02 und Dateien ohne Befund unter einem langen Verzeichnis; gemessen
#       an der Liste von git), mit Exit 1 endet und genau die Befundzeile von H02 aus (1) meldet, mit dem langen
#       Verzeichnis, und je ein Lauf mit einem Kotlin-Pfad mit Leerzeichen, Tab und Wagenruecklauf, einem Pfad mit ':',
#       einer Wurzel mit Leerzeichen, einer mit Tab und einer mit ':' mit Exit 2 vor den Werkzeugen und der Meldung
#       seines Grundes endet.
# Exit 2, wenn ein Werkzeug scheitert (solid-check Exit 2 in (1)), Beispiele oder erwartet.txt fehlen.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
pruefer="$root/tools/repo/solid-check.sh"
satz=tools/repo/solid/fixtures
heute=2030-06-15
# Schluessel der Feldmenge des JSON-Berichts (SPEC-081); gezaehlt wird je Schluessel im ganzen Bericht.
felder_kopf=(gate status befunde)
felder_befund=(ruleId modul datei zeile ergebnis exceptionId)
beispiel="$root/tools/repo/solid/fixtures/beispiel/src/main/kotlin/beispiel"
traeger="$satz/beispiel/src/test/kotlin/beispiel/Z04_Traeger.kt"
# Je Fall eine Zeile der Ausnahmedatei; jede endet vor dem ersten Werkzeug mit Exit 2.
faelle_ausnahme=(
	"E01-LEER|MAX_LINES_PER_FUNCTION|$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt||ohne Owner|Beispiel|2030-12-31|slice-901"
	"E02-SIEBEN|MAX_LINES_PER_FUNCTION|$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt|Beispiel|sieben Felder|Beispiel|2030-12-31"
	"E03-SUP|SOLID-SUP-01|$satz/beispiel/src/main/kotlin/beispiel/S01_Suppress.kt|Beispiel|Suppression hat keine Ausnahme|Beispiel|2030-12-31|slice-901"
	"E04-REGEL|LongMethod|$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt|Beispiel|Name von Detekt statt Schwelle|Beispiel|2030-12-31|slice-901"
	"E05-PFAD|MAX_LINES_PER_FUNCTION|$satz/beispiel/src/main/kotlin/beispiel/Fehlt.kt|Beispiel|Datei fehlt|Beispiel|2030-12-31|slice-901"
	"E06-FREMD|MAX_LINES_PER_FUNCTION|tools/repo/solid/detekt.yml|Beispiel|Datei ausserhalb der Pruefmenge|Beispiel|2030-12-31|slice-901"
	"E07-TAG|MAX_LINES_PER_FUNCTION|$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt|Beispiel|kein Tag|Beispiel|2030-02-30|slice-901"
	"A-GUELTIG|MAX_LINES_PER_CLASS|$satz/beispiel/src/main/kotlin/beispiel/H03_Klassenlaenge.kt|Beispiel|doppelte Kennung|Beispiel|2030-12-31|slice-901"
)
# Je Fall `exceptionId|reviewIssue|Meldung`: eine Ausnahme ohne offenen Slice (ADR-0221); die Plaene legt der Lauf an.
faelle_slice=(
	"E08-FORM|BEISPIEL-1|reviewIssue BEISPIEL-1 hat nicht die Form"
	"E09-FEHLT|slice-908|der Plan von slice-908 liegt nicht in"
	"E10-DONE|slice-904|slice-904 ist abgeschlossen (done/slice-904-beispiel.md)"
	"E11-ARCHIV|slice-905|slice-905 ist abgeschlossen (done/wave-beispiel/slice-905-beispiel.md)"
	"E12-PRAEFIX|slice-906|der Plan von slice-906 liegt nicht in"
	"E13-BEIDE|slice-907|slice-907 ist abgeschlossen (done/slice-907-beispiel.md)"
	"E14-TIEFER|slice-909|der Plan von slice-909 liegt nicht in"
	"E15-TITEL|slice-901-beispiel|reviewIssue slice-901-beispiel hat nicht die Form"
	"E16-PFAD|open/slice-901|reviewIssue open/slice-901 hat nicht die Form"
)
plaene=(open/slice-901 next/slice-902 in-progress/slice-903 done/slice-904 done/wave-beispiel/slice-905 open/slice-9061
	done/slice-9011 open/slice-907 done/slice-907 open/unterordner/slice-909)
# Je Fall eine Aenderung der Detekt-Konfiguration `art|zeile|neu`: nach setzt neu hinter die erste Zeile gleich zeile,
# statt ersetzt sie; jeder Fall endet vor dem ersten Werkzeug mit Exit 2.
faelle_konfig=(
	'nach|  LongMethod:|    excludes: ["**/H02_*"]'
	'statt|    active: true|    active: false'
	'statt|    allowedLines: 60|    allowedLines: 60\n    active: false'
	'nach|  CyclomaticComplexMethod:|    ignoreAnnotated: ["Generated"]'
	'statt|    allowedFunctionsPerClass: 2147483647|    allowedFunctionsPerClass: 11'
	'statt|    allowedFunctionsPerFile: 2147483647|    allowedFunctionsPerFile: 11'
	'statt|    allowedFunctionsPerObject: 2147483647|    allowedFunctionsPerObject: 11'
	'statt|    allowedFunctionsPerEnum: 2147483647|    allowedFunctionsPerEnum: 11'
	'nach|  LongMethod:|    includes: ["**/H01_*"]'
	'statt|  active: true|  active: false'
)
# Eine Regel ausserhalb der vier: Die Werkzeuge laufen, und Detekt meldet sie; solid-check endet danach mit Exit 2.
fall_fremde_regel='statt|complexity:|style:\n  active: true\n  MagicNumber:\n    active: true\ncomplexity:'

die() {
	echo "solid-fixtures: $*" >&2
	exit 2
}

[ -d "$beispiel" ] && [ -r "$root/$satz/erwartet.txt" ] && [ -r "$root/$satz/ausnahmen.txt" ] ||
	die "$satz/beispiel, erwartet.txt oder ausnahmen.txt fehlt"
arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT

planung="$arbeit/planung"
for plan in "${plaene[@]}"; do
	mkdir -p "$planung/${plan%/*}" || die "Anlage der Planung scheitert"
	: >"$planung/$plan-beispiel.md"
done

# aendern <art|zeile|neu> <ein> <aus>: die Konfiguration <ein> mit dem Fall nach <aus>; awk -v macht \n in neu zum
# Zeilenumbruch.
aendern() {
	local art="${1%%|*}" rest="${1#*|}"
	awk -v art="$art" -v alt="${rest%%|*}" -v neu="${rest#*|}" '
		!fertig && $0 == alt { fertig = 1; if (art == "nach") print; print neu; next }
		{ print }
	' "$2" >"$3"
}

# (1) der eine Lauf mit den Werkzeugen
status=0
bash "$pruefer" --quellen "$satz/beispiel" --ausnahmen "$root/$satz/ausnahmen.txt" --bericht "$arbeit/bericht" \
	--heute "$heute" --zeit-traeger "$traeger" --planung "$planung" >"$arbeit/ausgabe" 2>"$arbeit/fehler" || status=$?
[ "$status" -ne 2 ] || { cat "$arbeit/fehler" >&2; die "solid-check endete mit Exit 2"; }
sort "$arbeit/ausgabe" >"$arbeit/ist"
sed -e '/^[[:space:]]*#/d' -e '/^[[:space:]]*$/d' "$root/$satz/erwartet.txt" >"$arbeit/soll-mit-fall"
grep -v '^[^ ]* -$' "$arbeit/soll-mit-fall" | sed 's/^[^ ]* //' | sort >"$arbeit/soll" || true

fehler=0
if [ "$status" -ne 1 ]; then
	echo "solid-fixtures: Lauf der Beispiele endete mit Exit $status, erwartet 1"
	fehler=1
fi
if ! diff "$arbeit/soll" "$arbeit/ist" >"$arbeit/unterschied"; then
	echo "solid-fixtures: Befundmenge weicht ab (< erwartet, > gemeldet):"
	sed 's/^/  /' "$arbeit/unterschied"
	fehler=1
fi
fails="$(grep -c ' FAIL' "$arbeit/ist" || true)"
grep -q '^{"gate":"solid-check","status":"FAIL",' "$arbeit/bericht/solid-check.json" 2>/dev/null ||
	{ echo "solid-fixtures: solid-check.json traegt nicht status FAIL"; fehler=1; }
grep -q "<testsuite name=\"solid-check\" tests=\"$(wc -l <"$arbeit/ist" | tr -d ' ')\" failures=\"$fails\"" \
	"$arbeit/bericht/solid-check.xml" 2>/dev/null ||
	{ echo "solid-fixtures: solid-check.xml nennt nicht $fails failures"; fehler=1; }
bericht_json="$arbeit/bericht/solid-check.json"
anzahl="$(wc -l <"$arbeit/ist" | tr -d ' ')"
for feld in "${felder_kopf[@]}"; do
	vorkommen="$(grep -o "\"$feld\":" "$bericht_json" 2>/dev/null | wc -l | tr -d ' ' || true)"
	if [ "$vorkommen" -ne 1 ]; then
		echo "solid-fixtures: solid-check.json fuehrt das Feld $feld $vorkommen-mal, erwartet einmal"
		fehler=1
	fi
done
for feld in "${felder_befund[@]}"; do
	vorkommen="$(grep -o "\"$feld\":" "$bericht_json" 2>/dev/null | wc -l | tr -d ' ' || true)"
	if [ "$vorkommen" -ne "$anzahl" ]; then
		echo "solid-fixtures: solid-check.json fuehrt das Feld $feld $vorkommen-mal, erwartet je Befund einmal ($anzahl)"
		fehler=1
	fi
done

# (2) die Faelle mit Exit 2, je fuer sich
fall_exit2() {
	local name="$1" rc=0
	shift
	bash "$pruefer" --quellen "$satz/beispiel" --bericht "$arbeit/bericht-e" --heute "$heute" \
		--planung "$planung" "$@" \
		>"$arbeit/ausgabe-e" 2>"$arbeit/fehler-e" || rc=$?
	if [ "$rc" -ne 2 ] || grep -q '^solid-check: Werkzeuge starten' "$arbeit/fehler-e"; then
		echo "solid-fixtures: $name: Exit $rc, erwartet 2 vor dem Start der Werkzeuge"
		sed 's/^/  /' "$arbeit/fehler-e"
		fehler=1
	fi
}
for zeile in "${faelle_ausnahme[@]}"; do
	cp "$root/$satz/ausnahmen.txt" "$arbeit/ausnahmen"
	printf '%s\n' "$zeile" >>"$arbeit/ausnahmen"
	fall_exit2 "Ausnahme ${zeile%%|*}" --ausnahmen "$arbeit/ausnahmen"
done
for fall in "${faelle_slice[@]}"; do
	IFS='|' read -r id slice meldung <<<"$fall"
	cp "$root/$satz/ausnahmen.txt" "$arbeit/ausnahmen-$id"
	printf '%s|MAX_LINES_PER_FUNCTION|%s|Beispiel|kein offener Slice|Beispiel|2030-12-31|%s\n' "$id" \
		"$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt" "$slice" >>"$arbeit/ausnahmen-$id"
	fall_exit2 "Ausnahme $id" --ausnahmen "$arbeit/ausnahmen-$id"
	grep -qF -- "Ausnahme $id: $meldung" "$arbeit/fehler-e" || {
		echo "solid-fixtures: Ausnahme $id: Meldung fehlt: $meldung"
		sed 's/^/  /' "$arbeit/fehler-e"
		fehler=1
	}
done
# --nur-ausnahmen: der Weg von make docs-check-host.
cp -R "$arbeit/bericht" "$arbeit/bericht-davor" || die "Kopie des Berichts scheitert"
fall_exit2 "--nur-ausnahmen mit E10-DONE" --ausnahmen "$arbeit/ausnahmen-E10-DONE" --bericht "$arbeit/bericht" \
	--nur-ausnahmen
rc=0
bash "$pruefer" --quellen "$satz/beispiel" --bericht "$arbeit/bericht" --heute "$heute" --planung "$planung" \
	--ausnahmen "$root/$satz/ausnahmen.txt" --nur-ausnahmen >"$arbeit/ausgabe-e" 2>"$arbeit/fehler-e" || rc=$?
if [ "$rc" -ne 0 ] || grep -q '^solid-check: Werkzeuge starten' "$arbeit/fehler-e"; then
	echo "solid-fixtures: --nur-ausnahmen: Exit $rc, erwartet 0 ohne Start der Werkzeuge"
	sed 's/^/  /' "$arbeit/fehler-e"
	fehler=1
fi
diff -r "$arbeit/bericht-davor" "$arbeit/bericht" >"$arbeit/unterschied" ||
	{ echo "solid-fixtures: --nur-ausnahmen aendert den Bericht"; fehler=1; }
for ausdruck in "${faelle_konfig[@]}"; do
	aendern "$ausdruck" "$root/tools/repo/solid/detekt.yml" "$arbeit/detekt.yml"
	cmp -s "$arbeit/detekt.yml" "$root/tools/repo/solid/detekt.yml" && die "Konfigurationsfall aendert nichts: $ausdruck"
	fall_exit2 "Konfiguration $ausdruck" --ausnahmen "$root/$satz/ausnahmen.txt" --konfig "$arbeit/detekt.yml"
done

# Pruefmenge ohne Kotlin-Datei: Exit 2 vor den Werkzeugen.
fall_exit2 "Pruefmenge ohne Kotlin" --ausnahmen "$root/$satz/ausnahmen.txt" --quellen "$satz/beispiel/src/main/java"
# Fremde Regel: Exit 2 nach den Werkzeugen, mit der Meldung der unbekannten Regel.
aendern "$fall_fremde_regel" "$root/tools/repo/solid/detekt.yml" "$arbeit/detekt.yml"
rc=0
bash "$pruefer" --quellen "$satz/beispiel" --bericht "$arbeit/bericht-e" --heute "$heute" --planung "$planung" \
	--ausnahmen "$root/$satz/ausnahmen.txt" --konfig "$arbeit/detekt.yml" >"$arbeit/ausgabe-e" 2>"$arbeit/fehler-e" || rc=$?
if [ "$rc" -ne 2 ] || ! grep -q '^solid-check: Detekt meldet die unbekannte Regel detekt.MagicNumber' "$arbeit/fehler-e"
then
	echo "solid-fixtures: fremde Regel: Exit $rc, erwartet 2 mit der unbekannten Regel"
	sed 's/^/  /' "$arbeit/fehler-e" | grep -v '^  \s*\[' | tail -5
	fehler=1
fi

# (3) der Bestand der Beispiele
cut -d' ' -f1 "$arbeit/soll-mit-fall" | sort -u >"$arbeit/faelle"
(cd "$root/$satz/beispiel" && git ls-files -co --exclude-standard) | sed 's|.*/||' | sort >"$arbeit/dateien"
while IFS= read -r name; do
	if [[ ! "$name" =~ ^([A-Z][0-9]{2})_ ]]; then
		echo "solid-fixtures: $name beginnt nicht mit einem Fall"
		fehler=1
	elif ! grep -qxF "${BASH_REMATCH[1]}" "$arbeit/faelle"; then
		echo "solid-fixtures: $name gehoert zu keinem Fall in erwartet.txt"
		fehler=1
	fi
done <"$arbeit/dateien"
while IFS= read -r fall; do
	grep -q "^${fall}_" "$arbeit/dateien" || { echo "solid-fixtures: Fall $fall hat keine Datei"; fehler=1; }
done <"$arbeit/faelle"

# (4) Uebergabe ueber der Grenze eines Arguments: eine Wurzel aus den Dateien, die solid-check liest, darin unter einem
# langen Verzeichnis die Kopie von H02 und Dateien ohne Befund, bis die Kotlin-Pfade als <Wurzel>/<Pfad>, mit ':'
# verbunden, mehr als grenze Bytes ergeben.
grenze=131072
wurzel="$arbeit/wurzel"
mkdir -p "$wurzel/.harness/state" || die "mkdir scheitert"
git -C "$root" ls-files -co --exclude-standard -z -- tools/repo/solid-check.sh tools/repo/gradle.sh \
	tools/repo/bind-worktree-tools.sh \
	tools/repo/tool-pins.txt tools/repo/solid/pruefer tools/repo/solid/detekt.yml gradle/libs.versions.toml \
	gradle/jvm-targets.properties gradle/wrapper gradlew gradle.properties \
	>"$arbeit/wurzeldateien" || die "git ls-files scheitert"
(cd "$root" && tar --null -T "$arbeit/wurzeldateien" -cf -) | tar -xf - -C "$wurzel" || die "Kopie der Wurzel scheitert"
werkzeuge="$(cd -P "$root/.harness/state/tools" && pwd)" || die "$root/.harness/state/tools fehlt"
(cd "$wurzel" && bash tools/repo/bind-worktree-tools.sh "$werkzeuge" "$root/.cache-gradle") ||
	die "Werkzeugbindung der Grenzprobe scheitert"
git -C "$wurzel" init -q || die "git init scheitert"
segment="$(printf 'x%.0s' {1..200})"
lang="lang/$segment/$segment/$segment"
h02=H02_Funktionslaenge.kt
{ mkdir -p "$wurzel/$lang" && cp "$beispiel/$h02" "$wurzel/$lang/"; } || die "Anlage des langen Verzeichnisses scheitert"
laenge=$((${#wurzel} + 1 + ${#lang} + 1 + ${#h02}))
n=0
while [ "$laenge" -le "$grenze" ]; do
	n=$((n + 1))
	name="$(printf 'F%04d_Fuell.kt' "$n")"
	printf 'package beispiel\n' >"$wurzel/$lang/$name" || die "$name scheitert"
	laenge=$((laenge + 1 + ${#wurzel} + 1 + ${#lang} + 1 + ${#name}))
done
# Gemessen an der Liste, die git liefert, nicht an der Rechnung darueber.
gemessen="$(git -C "$wurzel" ls-files -co --exclude-standard -- lang |
	LC_ALL=C awk -v r="$wurzel" '{ s += length(r) + 1 + length($0) + 1 } END { print s - 1 }')"
if [ "$gemessen" -le "$grenze" ]; then
	echo "solid-fixtures: Uebergabe ueber der Grenze: $gemessen Bytes, erwartet mehr als $grenze"
	fehler=1
fi
grep "/$h02:" "$arbeit/ist" | sed "s|^.*/$h02|$lang/$h02|" >"$arbeit/soll-lang" || true
: >"$arbeit/leer"
rc=0
bash "$wurzel/tools/repo/solid-check.sh" --quellen lang --ausnahmen "$arbeit/leer" --bericht "$arbeit/bericht-l" \
	--heute "$heute" >"$arbeit/ausgabe-l" 2>"$arbeit/fehler-l" || rc=$?
if [ "$rc" -ne 1 ] || [ ! -s "$arbeit/soll-lang" ] || ! cmp -s "$arbeit/soll-lang" "$arbeit/ausgabe-l"; then
	echo "solid-fixtures: Uebergabe ueber der Grenze ($gemessen Bytes): Exit $rc, erwartet 1 mit dem Befund von H02"
	sed 's/^/  /' "$arbeit/ausgabe-l"
	grep -v '^[[:space:]]*\[' "$arbeit/fehler-l" | tail -5 | sed 's/^/  /'
	fehler=1
fi
# fall_wurzel <name> <skript> <quellen> <meldung>: Exit 2 vor dem Start der Werkzeuge, stderr enthaelt
# `solid-check: <meldung>`.
fall_wurzel() {
	local rc=0
	bash "$2" --quellen "$3" --ausnahmen "$arbeit/leer" --bericht "$arbeit/bericht-e" --heute "$heute" \
		>"$arbeit/ausgabe-e" 2>"$arbeit/fehler-e" || rc=$?
	if [ "$rc" -ne 2 ] || grep -q '^solid-check: Werkzeuge starten' "$arbeit/fehler-e" ||
		! grep -qF -- "solid-check: $4" "$arbeit/fehler-e"; then
		echo "solid-fixtures: $1: Exit $rc, erwartet 2 vor dem Start der Werkzeuge mit: $4"
		sed 's/^/  /' "$arbeit/fehler-e"
		fehler=1
	fi
}
{
	mkdir -p "$wurzel/leerraum" "$wurzel/tab" "$wurzel/wagenruecklauf" "$wurzel/doppelpunkt" &&
		printf 'package beispiel\n' >"$wurzel/leerraum/Mit Leerraum.kt" &&
		printf 'package beispiel\n' >"$wurzel/tab/Mit"$'\t'"Tab.kt" &&
		printf 'package beispiel\n' >"$wurzel/wagenruecklauf/Mit"$'\r'"Wagenruecklauf.kt" &&
		printf 'package beispiel\n' >"$wurzel/doppelpunkt/Mit:Doppelpunkt.kt" &&
		ln -s "$wurzel" "$arbeit/wurzel mit leerraum" && ln -s "$wurzel" "$arbeit/wurzel"$'\t'"tab" &&
		ln -s "$wurzel" "$arbeit/wurzel:doppelpunkt"
} || die "Anlage der Faelle zu Leerraum und ':' scheitert"
fall_wurzel "Kotlin-Pfad mit Leerraum" "$wurzel/tools/repo/solid-check.sh" leerraum "Kotlin-Pfad mit Leerraum:"
fall_wurzel "Kotlin-Pfad mit Tab" "$wurzel/tools/repo/solid-check.sh" tab "Kotlin-Pfad mit Leerraum:"
fall_wurzel "Kotlin-Pfad mit Wagenruecklauf" "$wurzel/tools/repo/solid-check.sh" wagenruecklauf "Kotlin-Pfad mit Leerraum:"
fall_wurzel "Pfad mit ':'" "$wurzel/tools/repo/solid-check.sh" doppelpunkt "Pfad mit ':' oder Zeilenumbruch:"
fall_wurzel "Wurzel mit Leerraum" "$arbeit/wurzel mit leerraum/tools/repo/solid-check.sh" lang \
	"Wurzel mit ':' oder Leerraum:"
fall_wurzel "Wurzel mit Tab" "$arbeit/wurzel"$'\t'"tab/tools/repo/solid-check.sh" lang "Wurzel mit ':' oder Leerraum:"
fall_wurzel "Wurzel mit ':'" "$arbeit/wurzel:doppelpunkt/tools/repo/solid-check.sh" lang "Wurzel mit ':' oder Leerraum:"

if [ "$fehler" -eq 0 ]; then
	echo "solid-fixtures: $(wc -l <"$arbeit/faelle" | tr -d ' ') Beispiele, $(wc -l <"$arbeit/ist" | tr -d ' ') Befunde" \
		"wie erwartet; $((${#faelle_ausnahme[@]} + ${#faelle_slice[@]})) Ausnahme-, ${#faelle_konfig[@]} Konfigurationsfaelle und Pruefmenge ohne" \
		"Kotlin Exit 2 vor den Werkzeugen, fremde Regel Exit 2 danach; Uebergabe ueber $grenze Bytes ($gemessen) mit dem" \
		"Befund von H02, Leerraum und ':' in Pfad und Wurzel Exit 2 vor den Werkzeugen"
fi
exit "$fehler"
