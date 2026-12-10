#!/usr/bin/env bash
# coverage-fixtures.sh — die Beispiele von coverage-check (SPEC-537 Nr. 9; ADR-0099 Nr. 10).
# Aufruf: coverage-fixtures.sh
# Aufbau: Das JDK und der Klassenpfad aus build/stempel/abdeckung/werkzeug (make test legt sie ab). javac uebersetzt
# tools/repo/coverage/fixtures/quelle/ in ein Wegwerfverzeichnis; Modul alpha ist beispiel.a (zwei Zeilen), Modul beta
# beispiel.b (zwei Zeilen), beispiel.Lauf ist die Testklasse. Lauf faehrt mit dem Agent von JaCoCo und fuehrt alpha ganz
# und beta zur Haelfte aus; openiam.abdeckung.Abdeckung umwandeln schreibt die Textform ohne die Testklasse, der Satz
# setzt den Kopf der Einheit test-beispiel-jdk21 davor.
# Zusage: Exit 0 genau dann, wenn jeder Fall in `faelle` mit seinem Exit endet und seine Ausgabe die genannte Zeile
# traegt, die Messdatei genau die Klassen beispiel/a/Gedeckt und beispiel/b/Teil fuehrt und der JSON-Bericht des Falls
# unter der Untergrenze status FAIL, der XML-Bericht einen failure traegt. Exit 1 sonst. Exit 2, wenn der Aufbau
# scheitert (Werkzeug fehlt, javac, Lauf oder Umwandlung scheitern).
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
pruefer="$root/tools/repo/coverage-check.sh"
quelle="$root/tools/repo/coverage/fixtures/quelle"
werkzeug="$root/build/stempel/abdeckung/werkzeug"
kennung=test-beispiel-jdk21
hash=0000000000000000000000000000000000000000000000000000000000000001

die() {
	echo "coverage-fixtures: $*" >&2
	exit 2
}

[ -f "$werkzeug" ] || die "$werkzeug fehlt — make test"
java_home="$(awk -F '\t' '$1 == "java" { print $2 }' "$werkzeug")"
klassenpfad="$(awk -F '\t' '$1 == "klassenpfad" { print $2 }' "$werkzeug")"
agent="$(awk -F '\t' '$1 == "agent" { print $2 }' "$werkzeug")"
[ -x "$java_home/bin/javac" ] && [ -n "$klassenpfad" ] && [ -f "$agent" ] || die "$werkzeug ist unvollstaendig"
arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT

# Aufbau: uebersetzen, mit dem Agent fahren, umwandeln.
k="$arbeit/klassen"
mkdir -p "$k/alle" "$k/a/beispiel" "$k/b/beispiel" "$arbeit/agent"
"$java_home/bin/javac" -encoding UTF-8 -d "$k/alle" "$quelle/beispiel/a/Gedeckt.java" "$quelle/beispiel/b/Teil.java" \
	"$quelle/beispiel/Lauf.java" || die "javac scheitert"
mv "$k/alle/beispiel/a" "$k/a/beispiel/a"
mv "$k/alle/beispiel/b" "$k/b/beispiel/b"
(cd "$arbeit/agent" && "$java_home/bin/jar" xf "$agent" jacocoagent.jar) || die "jacocoagent.jar fehlt in $agent"
"$java_home/bin/java" "-javaagent:$arbeit/agent/jacocoagent.jar=destfile=$arbeit/lauf.exec,includes=beispiel.*" \
	-cp "$k/alle:$k/a:$k/b" beispiel.Lauf || die "der Lauf der Beispiele scheitert"
"$java_home/bin/java" -cp "$klassenpfad" openiam.abdeckung.Abdeckung umwandeln "$arbeit/lauf.exec" "$arbeit/text" \
	"$k/alle" || die "die Umwandlung scheitert"
messdatei="$arbeit/$kennung.abdeckung"
{ printf 'format 1\neinheit %s\nhash %s\n' "$kennung" "$hash" && cat "$arbeit/text"; } >"$messdatei"
printf 'alpha\t%s\nbeta\t%s\n' "$k/a" "$k/b" >"$arbeit/module"

fehler=0
klassen="$(cut -d' ' -f3 "$arbeit/text" | tr '\n' ' ')"
if [ "$klassen" != "beispiel/a/Gedeckt beispiel/b/Teil " ]; then
	echo "coverage-fixtures: die Messdatei fuehrt '$klassen', erwartet beispiel/a/Gedeckt und beispiel/b/Teil"
	fehler=1
fi

# fall <name> <exit> <zeile> <untergrenzen> [<herkunft>]: ein Lauf von coverage-check mit den Beispielen.
fall() {
	local name="$1" soll="$2" zeile="$3" rc=0
	printf '# Fall %s\nuntergrenzen: %s\n' "$name" "$4" >"$arbeit/konfiguration"
	printf '%s' "${5:-$kennung	gelaufen	$hash	PASS	$messdatei
}" >"$arbeit/herkunft"
	bash "$pruefer" --herkunft "$arbeit/herkunft" --module "$arbeit/module" --werkzeug "$werkzeug" \
		--konfiguration "$arbeit/konfiguration" --bericht "$arbeit/bericht" >"$arbeit/aus" 2>&1 || rc=$?
	if [ "$rc" -ne "$soll" ] || ! grep -qF -- "$zeile" "$arbeit/aus"; then
		echo "coverage-fixtures: $name: Exit $rc, erwartet $soll mit der Zeile '$zeile'"
		sed 's/^/  /' "$arbeit/aus"
		fehler=1
	fi
}

fall unter 1 "coverage-check: beta Zeilen 50.0 % unter der Untergrenze 55 %" "alpha 100, beta 55"
grep -q '^{"gate":"coverage-check","status":"FAIL",' "$arbeit/bericht/coverage-check.json" ||
	{ echo "coverage-fixtures: unter: coverage-check.json traegt nicht status FAIL"; fehler=1; }
grep -q '<testsuite name="coverage-check" tests="2" failures="1"' "$arbeit/bericht/coverage-check.xml" ||
	{ echo "coverage-fixtures: unter: coverage-check.xml nennt nicht 2 Faelle mit einem failure"; fehler=1; }
fall auf 0 "beta: Zeilen 50.0 % (1/2), Zweige - (0/0), Untergrenze 50 %, Abstand zum Ziel 30.0 PASS" \
	"alpha 100, beta 50"
if grep -q 'Hinweis' "$arbeit/aus"; then
	echo "coverage-fixtures: auf: Hinweis ohne hoehere Untergrenze nach der Regel"
	fehler=1
fi
fall hinweis 0 "coverage-check: Hinweis: beta — nach der Regel waere die Untergrenze 45 %, sie ist 40 %" \
	"alpha 95, beta 40"
if grep -q 'Hinweis: alpha' "$arbeit/aus"; then
	echo "coverage-fixtures: hinweis: alpha bei 100 % mit Untergrenze 95 % hat keinen Hinweis"
	fehler=1
fi
fall testkit 0 "beta: Zeilen 50.0 % (1/2), Zweige - (0/0), Ausnahme testkit" "alpha 100, beta testkit"
fall ohne-messdatei 2 "test-fehlt-jdk21: Messdatei" "alpha 100, beta 50" \
	"$kennung	gelaufen	$hash	PASS	$messdatei
test-fehlt-jdk21	uebernommen	$hash	PASS	$arbeit/fehlt.abdeckung
"
fremd="$arbeit/fremd.abdeckung"
awk '$3 == "beispiel/a/Gedeckt" { $2 = "0000000000000001" } { print }' "$messdatei" >"$fremd"
fall fremde-kennung 2 "fremde-kennung" "alpha 100, beta 50" "$kennung	gelaufen	$hash	PASS	$fremd
"
fall ohne-pass 2 "$kennung ist FAIL, nicht PASS" "alpha 100, beta 50" "$kennung	gelaufen	$hash	FAIL	$messdatei
"
fall ohne-eintrag 2 "Modul beta hat Hauptcode, aber keinen Eintrag" "alpha 100"
fall ohne-modul 2 "Eintrag gamma" "alpha 100, beta 50, gamma 10"

if [ "$fehler" -eq 0 ]; then
	echo "coverage-fixtures: Messdatei mit beispiel/a/Gedeckt und beispiel/b/Teil; unter der Untergrenze Exit 1," \
		"auf ihr, mit Hinweis und mit Ausnahme Exit 0; ohne Messdatei, fremde Klassen-Kennung, ohne PASS, Modul ohne" \
		"Eintrag und Eintrag ohne Modul Exit 2"
fi
exit "$fehler"
