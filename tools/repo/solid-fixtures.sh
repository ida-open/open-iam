#!/usr/bin/env bash
# solid-fixtures.sh — die Beispiele von solid-check (SPEC-077, SPEC-080, SPEC-082 ARCH-NEG-06, SPEC-111).
# Aufruf: solid-fixtures.sh
# Zusage: Exit 0 genau dann, wenn
#   (1) ein Lauf von tools/repo/solid-check.sh allein ueber tools/repo/solid/fixtures/beispiel/, mit den Ausnahmen
#       tools/repo/solid/fixtures/ausnahmen.txt und heute = 2030-06-15, mit Exit 1 endet, seine Befundzeilen
#       `pfad:zeile: regel ergebnis [exceptionId]` als Multimenge gleich denen in tools/repo/solid/fixtures/erwartet.txt
#       sind, solid-check.json und solid-check.xml darunter Status FAIL bzw. so viele failures wie FAIL-Zeilen tragen und
#       solid-check.json jeden Schluessel der Feldmenge im ganzen Bericht so oft traegt wie vorgesehen: gate, status und
#       befunde einmal, ruleId, modul, datei, zeile, ergebnis und exceptionId je einmal je Befundzeile; die Zaehlung
#       ordnet kein Vorkommen einem Befund zu und prueft weder Werte, Typen noch den Aufbau des JSON: ein Befund ohne und
#       ein anderer mit doppeltem Schluessel gleichen sich aus, ein zusaetzlicher Schluessel faellt nicht auf,
#   (2) jeder Fall in faelle_ausnahme (an die Ausnahmen der Beispiele gehaengt) und in faelle_konfig (Aenderung von
#       tools/repo/solid/detekt.yml) fuer sich mit Exit 2 endet, ohne die Zeile `solid-check: Werkzeuge starten`, ebenso
#       eine Pruefmenge allein aus Java, und eine Konfiguration mit fall_fremde_regel nach den Werkzeugen mit Exit 2 und
#       der Meldung der unbekannten Regel endet, und
#   (3) erwartet.txt genau die Faelle der Dateien unter beispiel/ fuehrt: jede Datei beginnt mit einem Fall
#       <Buchstabe><zwei Ziffern>, und jeder Fall in erwartet.txt hat eine Datei.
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
# Je Fall eine Zeile der Ausnahmedatei; jede endet vor dem ersten Werkzeug mit Exit 2.
faelle_ausnahme=(
	"E01-LEER|MAX_LINES_PER_FUNCTION|$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt||ohne Owner|Beispiel|2030-12-31|BEISPIEL-3"
	"E02-SIEBEN|MAX_LINES_PER_FUNCTION|$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt|Beispiel|sieben Felder|Beispiel|2030-12-31"
	"E03-SUP|SOLID-SUP-01|$satz/beispiel/src/main/kotlin/beispiel/S01_Suppress.kt|Beispiel|Suppression hat keine Ausnahme|Beispiel|2030-12-31|BEISPIEL-3"
	"E04-REGEL|LongMethod|$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt|Beispiel|Name von Detekt statt Schwelle|Beispiel|2030-12-31|BEISPIEL-3"
	"E05-PFAD|MAX_LINES_PER_FUNCTION|$satz/beispiel/src/main/kotlin/beispiel/Fehlt.kt|Beispiel|Datei fehlt|Beispiel|2030-12-31|BEISPIEL-3"
	"E06-FREMD|MAX_LINES_PER_FUNCTION|tools/repo/solid/detekt.yml|Beispiel|Datei ausserhalb der Pruefmenge|Beispiel|2030-12-31|BEISPIEL-3"
	"E07-TAG|MAX_LINES_PER_FUNCTION|$satz/beispiel/src/main/kotlin/beispiel/H02_Funktionslaenge.kt|Beispiel|kein Tag|Beispiel|2030-02-30|BEISPIEL-3"
	"A-GUELTIG|MAX_LINES_PER_CLASS|$satz/beispiel/src/main/kotlin/beispiel/H03_Klassenlaenge.kt|Beispiel|doppelte Kennung|Beispiel|2030-12-31|BEISPIEL-3"
)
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
	--heute "$heute" >"$arbeit/ausgabe" 2>"$arbeit/fehler" || status=$?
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
	bash "$pruefer" --quellen "$satz/beispiel" --bericht "$arbeit/bericht-e" --heute "$heute" "$@" \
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
bash "$pruefer" --quellen "$satz/beispiel" --bericht "$arbeit/bericht-e" --heute "$heute" \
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

if [ "$fehler" -eq 0 ]; then
	echo "solid-fixtures: $(wc -l <"$arbeit/faelle" | tr -d ' ') Beispiele, $(wc -l <"$arbeit/ist" | tr -d ' ') Befunde" \
		"wie erwartet; ${#faelle_ausnahme[@]} Ausnahme-, ${#faelle_konfig[@]} Konfigurationsfaelle und Pruefmenge ohne" \
		"Kotlin Exit 2 vor den Werkzeugen, fremde Regel Exit 2 danach"
fi
exit "$fehler"
