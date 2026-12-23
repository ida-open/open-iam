#!/usr/bin/env bash
# coverage-fixtures.sh — die Beispiele von coverage-check (SPEC-537 Anm. 8 Nr. 9; ADR-0099 Nr. 10).
# Aufruf: coverage-fixtures.sh
# Aufbau: Das JDK und der Klassenpfad aus build/stempel/abdeckung/werkzeug (make test legt sie ab). javac uebersetzt
# tools/repo/coverage/fixtures/quelle/ in ein Wegwerfverzeichnis; Modul alpha ist beispiel.a (zwei Zeilen), Modul beta
# beispiel.b (zwei Zeilen), beispiel.Lauf ist die Testklasse. Lauf faehrt mit dem Agent von JaCoCo und fuehrt alpha ganz
# und beta zur Haelfte aus; openiam.abdeckung.Abdeckung umwandeln schreibt die Textform ohne die Testklasse, der Satz
# setzt den Kopf der Einheit test-beispiel-jdk21 davor. Die Faelle testkit und doppelt fahren mit eigener Liste der
# Module (beta als blf-testing; beispiel/b in alpha und beta), unvertraeglich, byte-ordnung, ohne-letztes-lf,
# zeilenende-crlf und fremde-einheit mit eigener Messdatei; fremde-einheit stellt die Messdatei eines
# Durchstichs (Kennung durchstich, hash -) neben die Einheit.
# Die JDBC-Faelle stellen die Ausnahmeliste, dazu gleichnamige Klassen in getrennten Paketen und ein fremdes Modul.
# Jeder Fall laeuft mit eigener Liste der Einheiten (EINHEITEN, sonst einheiten) und eigener Zieldatei (ZIELE, sonst
# ziele mit default=21 und sonder=25), nie mit build/stempel/einheiten oder gradle/jvm-targets.properties; die Faelle
# der Kennung stellen je eine Herkunftszeile mit kopierter Messdatei und passendem Kopf neben die Einheit. Die Faelle
# relativ und relativ-fehlt laufen im Arbeitsverzeichnis der Beispiele (IN) mit relativen Pfaden fuer beide Listen.
# Zusage: Exit 0 genau dann, wenn jeder Aufruf von `fall` mit seinem Exit endet und seine Ausgabe die genannte Zeile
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
hash2=0000000000000000000000000000000000000000000000000000000000000002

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
jdbc_projekt=blf-archive-postgresql
jdbc_hauptquellen="$jdbc_projekt/src/main/java"
jdbc_quelle="$jdbc_hauptquellen/beispiel/b/Teil.java"
mkdir -p "$k/alle" "$k/a/beispiel" "$k/b/beispiel" "$k/jdbc/beispiel" "$arbeit/agent" \
	"$arbeit/$jdbc_hauptquellen/beispiel/b" "$arbeit/$jdbc_hauptquellen/beispiel/jdbc"
cp -- "$quelle/beispiel/b/Teil.java" "$arbeit/$jdbc_quelle"
cp -- "$quelle/beispiel/jdbc/Teil.java" "$arbeit/$jdbc_hauptquellen/beispiel/jdbc/Teil.java"
"$java_home/bin/javac" -encoding UTF-8 -d "$k/alle" "$quelle/beispiel/a/Gedeckt.java" "$arbeit/$jdbc_quelle" \
	"$arbeit/$jdbc_hauptquellen/beispiel/jdbc/Teil.java" "$quelle/beispiel/Lauf.java" || die "javac scheitert"
mv "$k/alle/beispiel/a" "$k/a/beispiel/a"
mv "$k/alle/beispiel/b" "$k/b/beispiel/b"
mv "$k/alle/beispiel/jdbc" "$k/jdbc/beispiel/jdbc"
(cd "$arbeit/agent" && "$java_home/bin/jar" xf "$agent" jacocoagent.jar) || die "jacocoagent.jar fehlt in $agent"
"$java_home/bin/java" "-javaagent:$arbeit/agent/jacocoagent.jar=destfile=$arbeit/lauf.exec,includes=beispiel.*" \
	-cp "$k/alle:$k/a:$k/b" beispiel.Lauf || die "der Lauf der Beispiele scheitert"
"$java_home/bin/java" -cp "$klassenpfad" openiam.abdeckung.Abdeckung umwandeln "$arbeit/lauf.exec" "$arbeit/text" \
	"$k/alle" || die "die Umwandlung scheitert"
messdatei="$arbeit/$kennung.abdeckung"
{ printf 'format 1\neinheit %s\nhash %s\n' "$kennung" "$hash" && cat "$arbeit/text"; } >"$messdatei"
printf 'alpha\talpha\t%s\nbeta\tbeta\t%s\n' "$k/a" "$k/b" >"$arbeit/module"
: >"$arbeit/jdbc-leer"
printf '%s\n' test-beispiel-jdk21 test-beispiel-jdk25 test-fehlt-jdk21 test-zweite-jdk21 test-sonder-jdk21 \
	test-sonder-jdk25 beispiel-jdk21 test-beispiel-jdk21x fixtures-coverage-check >"$arbeit/einheiten"
printf 'supported=21,25\ndefault=21\nsonder=25\n' >"$arbeit/ziele"

fehler=0
klassen="$(cut -d' ' -f3 "$arbeit/text" | tr '\n' ' ')"
if [ "$klassen" != "beispiel/a/Gedeckt beispiel/b/Teil " ]; then
	echo "coverage-fixtures: die Messdatei fuehrt '$klassen', erwartet beispiel/a/Gedeckt und beispiel/b/Teil"
	fehler=1
fi

# fall <name> <exit> <zeile> <untergrenzen> [<herkunft>]: ein Lauf von coverage-check mit den Beispielen; ohne
# <herkunft> die Einheit mit ihrer Messdatei, eine leere <herkunft> bleibt leer. MODULE nennt die Liste der Module, IN
# das Verzeichnis, in dem coverage-check laeuft (sonst das aktuelle). JDBC_AUSNAHMEN nennt die Ausnahmeliste, ZIELZEILE
# die Eintraege einer Zeile ziele, auch keine (gesetzt und leer); ungesetzt steht keine Zeile ziele.
fall() {
	local name="$1" soll="$2" zeile="$3" rc=0
	printf '# Fall %s\nuntergrenzen: %s\n' "$name" "$4" >"$arbeit/konfiguration"
	[ -z "${ZIELZEILE+x}" ] || printf 'ziele: %s\n' "$ZIELZEILE" >>"$arbeit/konfiguration"
	printf '%s' "${5-$kennung	gelaufen	$hash	PASS	$messdatei
}" >"$arbeit/herkunft"
	(cd "${IN:-.}" && bash "$pruefer" --herkunft "$arbeit/herkunft" --module "${MODULE:-$arbeit/module}" \
		--werkzeug "$werkzeug" --konfiguration "$arbeit/konfiguration" --einheiten "${EINHEITEN:-$arbeit/einheiten}" \
		--jvm-ziele "${ZIELE:-$arbeit/ziele}" --jdbc-ausnahmen "${JDBC_AUSNAHMEN:-$arbeit/jdbc-leer}" \
		--quellwurzel "$arbeit" --bericht "$arbeit/bericht") >"$arbeit/aus" 2>&1 || rc=$?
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
fall auf 0 "beta: Zeilen 50.0 % (1/2), Zweige - (0/0), Untergrenze 50 %, Abstand zum Ziel 80 %: 30.0 PASS" \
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
printf 'alpha\talpha\t%s\nblf-testing\tblf-testing\t%s\n' "$k/a" "$k/b" >"$arbeit/module-testkit"
MODULE="$arbeit/module-testkit" fall testkit 0 \
	"blf-testing: Zeilen 50.0 % (1/2), Zweige - (0/0), Ausnahme testkit, ohne Ziel PASS" "alpha 100, blf-testing testkit"
grep -qF '"untergrenze":null,"ziel":null,"abstandZiel":null,' "$arbeit/bericht/coverage-check.json" ||
	{ echo "coverage-fixtures: testkit: coverage-check.json nennt fuer testkit Ziel oder Abstand"; fehler=1; }
fall testkit-fremd 2 "beta traegt testkit, die Ausnahme gilt allein fuer blf-testing open-iam-testing" \
	"alpha 100, beta testkit"
printf 'alpha\talpha\t%s\nblf-archive-postgresql\t%s\t%s\t%s\n' "$k/a" "$jdbc_projekt" "$k/b" "$k/jdbc" \
	>"$arbeit/module-jdbc"
printf 'blf-archive-postgresql\t%s\tträgt der Durchstich\n' "$jdbc_quelle" >"$arbeit/jdbc-ausnahme"
MODULE="$arbeit/module-jdbc" JDBC_AUSNAHMEN="$arbeit/jdbc-ausnahme" fall jdbc-ausnahme 0 \
	"JDBC-Ausnahme blf-archive-postgresql $jdbc_quelle (trägt der Durchstich), Zeilen 1/2, Zweige 0/0" \
	"alpha 100, blf-archive-postgresql 0"
if ! grep -Fxq $'modul\tblf-archive-postgresql\t0\t1\t0\t2' "$arbeit/bericht/roh.txt"; then
	echo "coverage-fixtures: jdbc-ausnahme: die gleichnamige Klasse im anderen Paket muss mit Zaehlern verbleiben"
	fehler=1
fi
if ! grep -Fq '"klassenausnahmen":[{"modul":"blf-archive-postgresql"' "$arbeit/bericht/coverage-check.json"; then
	echo "coverage-fixtures: jdbc-ausnahme: die Klasse fehlt im JSON-Bericht"
	fehler=1
fi
mv -- "$arbeit/$jdbc_quelle" "$arbeit/Teil.java"
MODULE="$arbeit/module-jdbc" JDBC_AUSNAHMEN="$arbeit/jdbc-ausnahme" fall jdbc-quelle-fehlt 2 \
	"jdbc-quelldatei-ungueltig" "alpha 100, blf-archive-postgresql 0"
mv -- "$arbeit/Teil.java" "$arbeit/$jdbc_quelle"
mkdir -p "$arbeit/fremd/$(dirname "$jdbc_quelle")"
cp -- "$arbeit/$jdbc_quelle" "$arbeit/fremd/$jdbc_quelle"
printf 'blf-archive-postgresql\tfremd/%s\tträgt der Durchstich\n' "$jdbc_quelle" >"$arbeit/jdbc-fremde-quelle"
MODULE="$arbeit/module-jdbc" JDBC_AUSNAHMEN="$arbeit/jdbc-fremde-quelle" fall jdbc-fremde-quelle 2 \
	"jdbc-projektpfad-falsch" "alpha 100, blf-archive-postgresql 0"
printf 'blf-archive-postgresql\tblf-archive-postgresql/src/main/java/beispiel/jdbc/Teil.java\tträgt der Durchstich\n' \
	>"$arbeit/jdbc-zweig"
MODULE="$arbeit/module-jdbc" JDBC_AUSNAHMEN="$arbeit/jdbc-zweig" fall jdbc-zweig 2 \
	"jdbc-klasse-hat-zweig" "alpha 100, blf-archive-postgresql 0"
printf 'package beispiel.b;\nfinal class Fehlt { }\n' >"$arbeit/$jdbc_hauptquellen/beispiel/b/Fehlt.java"
printf 'blf-archive-postgresql\tblf-archive-postgresql/src/main/java/beispiel/b/Fehlt.java\tträgt der Durchstich\n' \
	>"$arbeit/jdbc-fehlt"
MODULE="$arbeit/module-jdbc" JDBC_AUSNAHMEN="$arbeit/jdbc-fehlt" fall jdbc-fehlt 2 \
	"jdbc-klasse-fehlt" "alpha 100, blf-archive-postgresql 0"
jdbc_persistenzquelle="blf-persistence-postgresql/src/main/java/beispiel/b/Teil.java"
mkdir -p "$arbeit/$(dirname "$jdbc_persistenzquelle")"
cp -- "$arbeit/$jdbc_quelle" "$arbeit/$jdbc_persistenzquelle"
printf 'blf-persistence-postgresql\t%s\tträgt der Durchstich\n' "$jdbc_persistenzquelle" \
	>"$arbeit/jdbc-falsch"
MODULE="$arbeit/module-jdbc" JDBC_AUSNAHMEN="$arbeit/jdbc-falsch" fall jdbc-falsch 2 \
	$'jdbc-modul-falsch\tblf-persistence-postgresql\tblf-archive-postgresql' "alpha 100, blf-archive-postgresql 0"
printf 'beta\tbeta/src/main/java/beispiel/b/Teil.java\tträgt der Durchstich\n' >"$arbeit/jdbc-unzulaessig"
JDBC_AUSNAHMEN="$arbeit/jdbc-unzulaessig" fall jdbc-unzulaessig 2 $'jdbc-modul-unzulaessig\tbeta' "alpha 100, beta 50"

ZIELZEILE="beta 60" fall ziel-eigen 0 \
	"beta: Zeilen 50.0 % (1/2), Zweige - (0/0), Untergrenze 50 %, Abstand zum Ziel 60 %: 10.0 PASS" "alpha 100, beta 50"
grep -qF 'alpha: Zeilen 100.0 % (2/2), Zweige - (0/0), Untergrenze 100 %, Abstand zum Ziel 80 %: 0.0 PASS' \
	"$arbeit/aus" || { echo "coverage-fixtures: ziel-eigen: alpha ohne Eintrag hat nicht das Ziel 80 %"; fehler=1; }
grep -qF '"modul":"beta",' "$arbeit/bericht/coverage-check.json" &&
	grep -qF '"untergrenze":50,"ziel":60,"abstandZiel":10.0,' "$arbeit/bericht/coverage-check.json" &&
	grep -qF '"untergrenze":100,"ziel":80,"abstandZiel":0.0,' "$arbeit/bericht/coverage-check.json" ||
	{ echo "coverage-fixtures: ziel-eigen: coverage-check.json nennt nicht Ziel und Abstand je Modul"; fehler=1; }
MODULE="$arbeit/module-testkit" ZIELZEILE="blf-testing 70" fall ziel-testkit 2 \
	"Ziel von blf-testing in $arbeit/konfiguration an einem Modul mit testkit" "alpha 100, blf-testing testkit"
ZIELZEILE="gamma 70" fall ziel-ohne-modul 2 "Ziel von gamma in $arbeit/konfiguration nennt kein Modul mit Hauptcode" \
	"alpha 100, beta 50"
ZIELZEILE="beta 101" fall ziel-ueber-100 2 "Ziel 101 von beta liegt nicht in 0 bis 100" "alpha 100, beta 50"
ZIELZEILE="beta 80" fall ziel-80 2 "Ziel 80 von beta ist das Ziel aller Module und steht nicht in ziele" \
	"alpha 100, beta 50"
ZIELZEILE="beta 60, alpha 70" fall ziel-ordnung 2 "Ziel von alpha steht nicht aufsteigend nach beta" \
	"alpha 100, beta 50"
ZIELZEILE="beta 60, beta 70" fall ziel-doppelt 2 "Ziel von beta steht doppelt" "alpha 100, beta 50"
ZIELZEILE=$'beta 60\nziele: beta 60' fall ziel-zwei-zeilen 2 "mehr als eine Zeile ziele" "alpha 100, beta 50"
ZIELZEILE="" fall ziel-leer 2 "Zeile ziele ohne Eintrag oder mit leerem Eintrag" "alpha 100, beta 50"
ZIELZEILE="beta 60," fall ziel-komma 2 "Zeile ziele ohne Eintrag oder mit leerem Eintrag" "alpha 100, beta 50"
ZIELZEILE="beta sechzig" fall ziel-form 2 "Ziel 'beta sechzig'" "alpha 100, beta 50"
fall untergrenzen-leer 2 "Zeile untergrenzen ohne Eintrag oder mit leerem Eintrag" ""
fall untergrenzen-komma 2 "Zeile untergrenzen ohne Eintrag oder mit leerem Eintrag" "alpha 100, beta 50,"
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
fall fremder-kopf 2 "Messdatei $messdatei traegt nicht den Kopf format 1, einheit $kennung, hash $hash2" \
	"alpha 100, beta 50" "$kennung	gelaufen	$hash2	PASS	$messdatei
"
fall leere-herkunft 2 "nennt keine gemessene Einheit" "alpha 100, beta 50" ""
printf 'alpha\talpha\t%s\t%s\nbeta\tbeta\t%s\n' "$k/a" "$k/b" "$k/b" >"$arbeit/module-doppelt"
MODULE="$arbeit/module-doppelt" fall doppelt 2 "Befund der Auswertung: doppelt	beispiel/b/Teil	alpha	beta" \
	"alpha 100, beta 50"
zweite="$arbeit/test-zweite-jdk21.abdeckung"
{
	printf 'format 1\neinheit test-zweite-jdk21\nhash %s\n' "$hash"
	awk '$3 == "beispiel/a/Gedeckt" { $4 = $4 "1"; print }' "$arbeit/text"
} >"$zweite"
fall unvertraeglich 2 "Befund der Auswertung: unvertraeglich	$zweite	beispiel/a/Gedeckt" "alpha 100, beta 50" \
	"$kennung	gelaufen	$hash	PASS	$messdatei
test-zweite-jdk21	gelaufen	$hash	PASS	$zweite
"
umgekehrt="$arbeit/umgekehrt.abdeckung"
{ head -n 3 "$messdatei" && tail -n +4 "$messdatei" | sort -r; } >"$umgekehrt"
fall byte-ordnung 2 "steht nicht in Byte-Ordnung nach der vorigen" "alpha 100, beta 50" \
	"$kennung	gelaufen	$hash	PASS	$umgekehrt
"
ohne_lf="$arbeit/ohne-lf.abdeckung"
head -c -1 "$messdatei" >"$ohne_lf"
fall ohne-letztes-lf 2 "Befund der Auswertung: unlesbar	$ohne_lf	letzte Zeile ohne LF" "alpha 100, beta 50" \
	"$kennung	gelaufen	$hash	PASS	$ohne_lf
"
mit_cr="$arbeit/mit-cr.abdeckung"
{ head -n 3 "$messdatei" && tail -n +4 "$messdatei" | sed 's/$/\r/'; } >"$mit_cr"
fall zeilenende-crlf 2 "Befund der Auswertung: unlesbar	$mit_cr	Zeile 4 ist keine Klasse" "alpha 100, beta 50" \
	"$kennung	gelaufen	$hash	PASS	$mit_cr
"
fall ohne-modul 2 "Eintrag gamma" "alpha 100, beta 50, gamma 10"
durchstich="$arbeit/durchstich.abdeckung"
{ printf 'format 1\neinheit durchstich\nhash -\n' && tail -n +4 "$messdatei"; } >"$durchstich"
fall fremde-einheit 2 "durchstich ist keine gemessene Einheit aus make test" "alpha 100, beta 50" \
	"$kennung	gelaufen	$hash	PASS	$messdatei
durchstich	nicht-stempelbar	-	PASS	$durchstich
"
# kennung <name> <exit> <zeile> <kennung>: die Einheit und daneben <kennung> mit einer Kopie ihrer Messdaten.
kennung() {
	local d="$arbeit/kennung-$1.abdeckung"
	{ printf 'format 1\neinheit %s\nhash -\n' "$4" && tail -n +4 "$messdatei"; } >"$d"
	fall "$1" "$2" "$3" "alpha 100, beta 50" "$kennung	gelaufen	$hash	PASS	$messdatei
$4	nicht-stempelbar	-	PASS	$d
"
}
kennung gibtsnicht 2 "test-gibtsnicht-jdk21 ist keine Einheit des letzten make test" test-gibtsnicht-jdk21
kennung test-durchstich 2 "test-durchstich-jdk21 ist keine Einheit des letzten make test" test-durchstich-jdk21
kennung falsches-jdk 2 "test-beispiel-jdk25 ist keine gemessene Einheit aus make test" test-beispiel-jdk25
kennung ziel-je-projekt 0 "; 2 Messdateien;" test-sonder-jdk25
kennung default-statt-ziel 2 "test-sonder-jdk21 ist keine gemessene Einheit aus make test" test-sonder-jdk21
kennung ohne-praefix 2 "beispiel-jdk21 ist keine gemessene Einheit aus make test" beispiel-jdk21
kennung angehaengt 2 "test-beispiel-jdk21x ist keine gemessene Einheit aus make test" test-beispiel-jdk21x
kennung satz 2 "fixtures-coverage-check ist keine gemessene Einheit aus make test" fixtures-coverage-check
printf 'supported=21,25\nsonder=25\n' >"$arbeit/ziele-ohne-default"
ZIELE="$arbeit/ziele-ohne-default" kennung ohne-ziel 2 "stempel.sh gemessen scheitert fuer test-beispiel-jdk21" test-gibtsnicht-jdk21
ZIELE="$arbeit/keine-ziele" fall ohne-zieldatei 2 "keine-ziele fehlt" "alpha 100, beta 50"
EINHEITEN="$arbeit/keine-einheiten" fall ohne-einheiten 2 "keine-einheiten fehlt" "alpha 100, beta 50"
IN="$arbeit" EINHEITEN=einheiten ZIELE=ziele kennung relativ 0 "; 2 Messdateien;" test-sonder-jdk25
IN="$arbeit" EINHEITEN=einheiten ZIELE=keine-ziele fall relativ-fehlt 2 "$arbeit/keine-ziele fehlt" "alpha 100, beta 50"
IN="$arbeit" EINHEITEN=keine-einheiten ZIELE=ziele fall relativ-fehlt 2 "$arbeit/keine-einheiten fehlt" \
	"alpha 100, beta 50"

if [ "$fehler" -eq 0 ]; then
	echo "coverage-fixtures: Messdatei mit beispiel/a/Gedeckt und beispiel/b/Teil; unter der Untergrenze Exit 1," \
		"auf ihr, mit Hinweis und mit Ausnahme testkit Exit 0; testkit an einem anderen Modul, ohne Messdatei, fremde" \
		"Klassen-Kennung, ohne PASS, Modul ohne Eintrag, Eintrag ohne Modul, fremder Kopf, leere Herkunft, Klasse in" \
		"zwei Modulen, unvertraegliche Messdaten, Messdatei ausser Byte-Ordnung, ohne letztes LF oder mit" \
		"CRLF, eine Kennung, die keine gemessene" \
		"Einheit ist (Form, Praefix, Anhang, falsches JDK, Ziel je Projekt, Satz) oder keine Einheit des letzten" \
		"make test, kein Uebersetzungsziel, Zieldatei oder Liste der Einheiten fehlt, Exit 2; Ziel je Projekt" \
		"angenommen, auch mit relativen Pfaden der Listen ab dem Arbeitsverzeichnis, Exit 0; fehlt eine relativ" \
		"genannte Liste, nennt der Abbruch ihren absoluten Pfad"
	echo "coverage-fixtures: JDBC-Ausnahme mit gleichnamiger Klasse im anderen Paket Exit 0." \
		"Zweig, fehlende Klasse, fehlende Quelle, falscher Projektpfad sowie falsches und unzulaessiges Modul je Exit 2."
	echo "coverage-fixtures: Zeile ziele mit eigenem Ziel und Abstand dazu in Ausgabe und Bericht Exit 0; Ziel ohne" \
		"Modul mit Hauptcode, an testkit, ueber 100, gleich 80, ausser Ordnung, doppelt, in zwei Zeilen," \
		"ohne oder mit leerem Eintrag und in falscher Form je Exit 2; untergrenzen ohne oder mit leerem Eintrag Exit 2."
fi
exit "$fehler"
