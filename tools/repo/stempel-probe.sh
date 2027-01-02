#!/usr/bin/env bash
# stempel-probe.sh — Faelle der Berichts- und Mess-Zweige von tools/repo/stempel.sh fuer die Testkit-Einheiten und
# die gemessenen Einheiten (ADR-0094, ADR-0099, ADR-0160; LH-FA-21, LH-QA-19).
# Aufruf: stempel-probe.sh
# Zusage: Je Fall liegt eine Kopie von stempel.sh in einem temporaeren git-Baum mit einer Testkit-Einheit (test-blf-
# testing-jdk21). `plan` uebernimmt die Einheit allein, wenn zum Stempel mit gleichem Hash beide Berichtsdateien als
# reguelaere Dateien liegen und der Kopf der JSON PASS nennt (bericht_vorhanden). `abschluss` legt den frischen
# Bericht nach PASS neben den Stempel, macht ein PASS ohne Bericht zu ERROR (bericht_status), vergleicht den Bericht
# der Stichprobe Byte fuer Byte (cmp), loescht bei einer Abweichung Stempel und Berichtsdateien und schreibt herkunft
# und build/reports/contract-test/. `check` weist jede Berichtsdatei ab, deren Stempel, zweite Datei oder Kopf PASS
# fehlt, oder die keiner Testkit-Einheit gehoert. Die Einheit ist zugleich gemessen (Uebersetzungsziel 21): `plan`
# uebernimmt sie allein mit stempel/<Kennung>.abdeckung zu Hash und Pruefsumme des Stempels (messung_vorhanden),
# `abschluss` legt die Textform aus <arbeit>/abdeckung.txt mit Kopf neben den Stempel, der ihre Pruefsumme nennt, macht
# ein PASS ohne Textform zu ERROR und schreibt build/stempel/abdeckung/herkunft. Eine Stichprobe mit PASS laesst die
# Beleggruppe liegen; ihre frische Messdatei liegt unter build/stempel/abdeckung/. `check` weist eine Messdatei ohne
# Stempel, mit anderer Pruefsumme, fremdem Kopf, fremder Zeile, einem Klassennamen ausserhalb von openiam, einer Klasse
# ohne Probe, doppelt oder ausser Byte-Ordnung, ohne letztes LF oder einer nicht gemessenen Einheit ab; `plan` laesst
# die Einheit in denselben Faellen fahren, dazu einen Stempel, dem eine Datei seiner Gruppe fehlt oder
# dessen Pruefsumme fehlt, unzulaessig ist oder eine andere Form hat. Jeder Fall prueft Exit UND einen Satz der
# Ausgabe oder den Zustand von stempel/. Fehlabschluesse vergleichen die vollstaendige alte Gruppe und die Herkunft des
# aktuellen Laufs. Die Fixture-Faelle halten die Git-Daten des Aufrufers und die Dateigrenze des Satzes.
# Die Saetze der vier Selbsttests (e2e-report-selbsttest, stempel-probe, integration-probe, lokaler-stempel-probe) und
# die Saetze fixtures-solid-check und fixtures-coverage-check fahren je mit einem Stellvertreter ihres Laufskripts:
# Uebernahme bei gleichem Eingang und nach jeder fremden Datei, Lauf nach jedem geaenderten Eingang, Stichprobe mit
# STICHPROBE und Uebernahme im Lauf danach, roter Ausgang mit und ohne Stichprobe. Ein weiterer Baum mit passendem
# Stempel jeder Einheit haelt die ganze Liste der Entscheidungen von `plan` (ADR-0210): Ohne STICHPROBE faehrt genau,
# was keinen passenden Stempel hat; eine Kennung ohne passenden Stempel ist Exit 2 ohne Plan. Die Kernprobe
# tools/repo/stempel-kernprobe.sh laeuft gegen stempel.sh und jede Mutation aus KERN_MUTATIONEN; rot faehrt kein Satz.
# Aufrufer: make stempel-probe als Satz fixtures-stempel-probe nach der Kernprobe; ein passender Stempel wird
# uebernommen.
# Exit 0: jeder Fall wie erwartet. Exit 1: mindestens ein Fall anders. Exit 2: der Aufbau scheitert.
# Grenze: Gradle laeuft nicht; die Dateien des Laufs (huelle, plan, arbeit, test-results) stellt die Probe. Dass die
# Test-Tasks den Bericht schreiben, belegt allein make test.
set -euo pipefail

wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
tmp="$(mktemp -d)"
fehler=0
faelle=0
# Exit 1 gilt allein einem roten Fall; jeder andere Abbruch ist ein Aufbau-Fehler mit Exit 2.
trap 'rc=$?; rm -rf "$tmp"; [ "$rc" -eq 0 ] && exit 0; [ "$rc" -eq 1 ] && [ "$fehler" -gt 0 ] && exit 1
	echo "stempel-probe: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT
export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null

kennung=test-blf-testing-jdk21
frischer=blf-testing-test/bericht/blf-testing/contract-test
kopf='{"gate":"contract-test","status":"PASS","befunde":['
json_a="$kopf"$'\n{"ruleId":"A-01","ergebnis":"PASS"}\n]}'
json_b="$kopf"$'\n{"ruleId":"B-01","ergebnis":"PASS"}\n]}'
xml='<testsuite name="contract-test" tests="1" failures="0" errors="0"/>'
text_a='klasse 0123456789abcdef io/github/pt9912/openiam/A 0110'
text_b='klasse 0123456789abcdef io/github/pt9912/openiam/A 0111'
# Textform, die frisch in das Arbeitsverzeichnis legt; leer heisst: keine.
text_frisch="$text_a"

# baum: ein frischer Baum mit stempel.sh, einer Quelldatei und leerem stempel/; $t ist seine Wurzel, $l der Lauf.
baum() {
	t="$tmp/baum"
	l="$tmp/lauf"
	rm -rf "$t" "$l"
	mkdir -p "$t/tools/repo" "$t/gradle" "$t/blf-testing/build/test-results/test" "$t/stempel" "$l/huelle"
	cp "$wurzel/tools/repo/stempel.sh" "$t/tools/repo/stempel.sh"
	printf 'default=21\nsupported=21\n' >"$t/gradle/jvm-targets.properties"
	printf 'build/\n' >"$t/.gitignore"
	printf 'quelle\n' >"$t/blf-testing/Quelle.kt"
	git -C "$t" init -q
	git -C "$t" add -A
	printf 'projekt\t:blf-testing\tblf-testing\nnutzt\t:blf-testing\neinheit\t%s\t:blf-testing:test\n' "$kennung" \
		>"$l/huelle/blf-testing"
	: >"$l/werte"
}

# stempel_datei <kennung> <hash>: der Stempel einer gemessenen Einheit mit der Pruefsumme der abgelegten Messdatei.
stempel_datei() {
	printf 'format 1\neinheit %s\nhash %s\nmessdatei %s\nergebnis PASS\n' "$1" "$2" \
		"$(pruefsumme "$t/stempel/$1.abdeckung")" >"$t/stempel/$1"
}

pruefsumme() { sha256sum <"$1" | cut -c1-64; }

# stempel_hash <hash>: die Messdatei der Einheit und stempel/<kennung> dazu.
stempel_hash() {
	messung "$kennung" "$1" "$text_a"
	stempel_datei "$kennung" "$1"
}

# gruppe_merken, gruppe_gleich <Name>: jede Datei der Beleggruppe ist seit dem Merken byte-gleich.
gruppe_merken() {
	rm -rf "$tmp/gruppe"
	mkdir "$tmp/gruppe"
	cp "$t/stempel/$kennung" "$t/stempel/$kennung.bericht.json" "$t/stempel/$kennung.bericht.xml" \
		"$t/stempel/$kennung.abdeckung" "$tmp/gruppe/"
}
gruppe_gleich() {
	local endung
	for endung in "" .bericht.json .bericht.xml .abdeckung; do
		ist "$1: $kennung$endung bytegleich" \
			"$(cmp -s "$tmp/gruppe/$kennung$endung" "$t/stempel/$kennung$endung" && echo ja || echo nein)" ja
	done
}

# messung <kennung> <hash> <text>: stempel/<kennung>.abdeckung mit Kopf und Text.
messung() {
	printf 'format 1\neinheit %s\nhash %s\n%s\n' "$1" "$2" "$3" >"$t/stempel/$1.abdeckung"
}

# berichte <json>: die abgelegten Berichtsdateien.
berichte() {
	printf '%s\n' "$1" >"$t/stempel/$kennung.bericht.json"
	printf '%s\n' "$xml" >"$t/stempel/$kennung.bericht.xml"
}

# frisch <json> <PASS|FAIL>: der frische Bericht des Test-Tasks und sein JUnit-Ergebnis.
frisch() {
	local d="$l/arbeit/blf-testing-test/bericht/blf-testing" fehlt=0
	if [ -n "$1" ]; then
		mkdir -p "$d"
		printf '%s\n' "$1" >"$d/contract-test.json"
		printf '%s\n' "$xml" >"$d/contract-test.xml"
	fi
	[ "$2" = PASS ] || fehlt=1
	mkdir -p "$l/arbeit/blf-testing-test"
	rm -f "$l/arbeit/blf-testing-test/abdeckung.txt"
	[ -z "$text_frisch" ] || printf '%s\n' "$text_frisch" >"$l/arbeit/blf-testing-test/abdeckung.txt"
	mkdir -p "$t/blf-testing/build/test-results/test"
	printf '<testsuite name="x" tests="1" failures="%s" errors="0"/>\n' "$fehlt" \
		>"$t/blf-testing/build/test-results/test/TEST-x.xml"
}

# plan_hash: rechnet den Plan ohne Stempel und nennt den Hash der Einheit.
plan_hash() {
	bash "$t/tools/repo/stempel.sh" plan "$l" >/dev/null
	awk -F '\t' -v k="$kennung" '$1 == k { print $5 }' "$l/plan"
}

# plan_entscheidung: die Entscheidung des Plans fuer die Einheit.
plan_entscheidung() {
	bash "$t/tools/repo/stempel.sh" plan "$l" >/dev/null
	awk -F '\t' -v k="$kennung" '$1 == k { print $4 }' "$l/plan"
}

# ist <Name> <Ist> <Soll>: ein Fall.
ist() {
	faelle=$((faelle + 1))
	[ "$2" = "$3" ] || { echo "stempel-probe: $1: \"$2\", erwartet \"$3\"" >&2; fehler=$((fehler + 1)); }
}

# vorhanden <Name> <Pfad> <ja|nein>: ein Fall ueber die Existenz einer Datei unter $t.
vorhanden() {
	local ist=nein
	[ ! -e "$t/$2" ] || ist=ja
	ist "$1" "$ist" "$3"
}

# plan <Name> <Soll>: der Plan mit dem Stand von stempel/ und die Entscheidung.
plan_fall() {
	ist "$1" "$(plan_entscheidung)" "$2"
}

# abschluss <rc>: fuehrt abschluss mit einem Plan der Einheit (Entscheidung in $E, Hash in $H); Ausgabe in $AUS,
# Exit in $RC.
abschluss() {
	{
		[ -z "${zweite_zeile:-}" ] || printf '%s\n' "$zweite_zeile"
		printf '%s\t:blf-testing:test\tblf-testing\t%s\t%s\t-\n' "$kennung" "$E" "$H"
	} >"$l/plan"
	RC=0
	AUS="$(bash "$t/tools/repo/stempel.sh" abschluss "$l" "$1" 2>&1)" || RC=$?
}

baum
h="$(plan_hash)"
[[ "$h" =~ ^[0-9a-f]{64}$ ]] || { echo "stempel-probe: kein Hash der Einheit im Plan" >&2; exit 2; }
ist "plan: ohne Stempel faehrt die Einheit" "$(plan_entscheidung)" gelaufen
stempel_hash "$h"
ist "plan: Stempel ohne Berichtsdateien faehrt" "$(plan_entscheidung)" gelaufen
berichte "$json_a"
ist "plan: Stempel mit beiden Berichtsdateien wird uebernommen" "$(plan_entscheidung)" uebernommen
rm "$t/stempel/$kennung.bericht.xml"
ist "plan: ohne .bericht.xml faehrt die Einheit" "$(plan_entscheidung)" gelaufen
berichte "${json_a/PASS/FAIL}"
ist "plan: Kopf der JSON ohne PASS faehrt die Einheit" "$(plan_entscheidung)" gelaufen
berichte "$json_a"
rm "$t/stempel/$kennung.bericht.json"
ln -s "$tmp/baum/stempel/$kennung" "$t/stempel/$kennung.bericht.json"
ist "plan: Berichtsdatei als Link faehrt die Einheit" "$(plan_entscheidung)" gelaufen
rm "$t/stempel/$kennung.bericht.json"
berichte "$json_a"
rm "$t/stempel/$kennung.abdeckung"
plan_fall "plan: gemessene Einheit ohne Messdatei faehrt" gelaufen
stempel_hash "$h"
plan_fall "plan: Messdatei mit Hash und Pruefsumme des Stempels wird uebernommen" uebernommen
messung "$kennung" "$h" "$text_b"
plan_fall "plan: Messdatei geaendert, Kopf gleich, faehrt" gelaufen
stempel_datei "$kennung" "$h"
plan_fall "plan: geaenderte Messdatei mit nachgetragener Pruefsumme wird uebernommen" uebernommen
# Kopf der Messdatei: Die Pruefsumme im Stempel passt je zu ihr.
kopf_formen() {
	printf '%s\n' "Formatversion|1s/.*/format 2/|nicht format 1" "Kennung|2s/.*/einheit test-andere-jdk21/|nicht einheit" \
		"Eingangs-Hash|3s/.*/hash $(printf '%064d' 7)/|nicht der Hash des Stempels"
}
while IFS='|' read -r form ausdruck _; do
	stempel_hash "$h"
	sed -i "$ausdruck" "$t/stempel/$kennung.abdeckung"
	stempel_datei "$kennung" "$h"
	plan_fall "plan: Messdatei mit anderer Angabe $form faehrt" gelaufen
done < <(kopf_formen)
# Klassenzeilen der Messdatei; die Pruefsumme im Stempel passt je zu ihr. Spalte 2 ist die Meldung von check.
klasse_b='klasse 0123456789abcdef io/github/pt9912/openiam/B 1'
klassen_formen() {
	local name
	printf '%s\n' "fremdem Feld|4: keine Zeile klasse|$text_a frei" "fremder Zeile|5: keine Zeile klasse|$text_a\\nfrei" \
		"einer Klasse ohne ausgefuehrte Probe|4: Klasse ohne ausgefuehrte Probe|${klasse_b% *} 0000" \
		"doppelter Klasse|5: Klasse doppelt|$text_a\\n$text_b" \
		"Namen ausser Byte-Ordnung|5: nicht in Byte-Ordnung|$klasse_b\\n$text_a" \
		"Kennungen ausser Byte-Ordnung|5: nicht in Byte-Ordnung|${text_a/0123/1123}\\n$text_a"
	for name in aaa io/github/pt9912/openiam io/github/pt9912/openiam/ io/github/pt9912/openiam//A \
		io/github/pt9912/openiamx/A x/io/github/pt9912/openiam/A io/github/pt9912/openiam/A.B; do
		printf '%s\n' "Klassenname $name|4: kein Klassenname|klasse 0123456789abcdef $name 1"
	done
}
while IFS='|' read -r form _ text; do
	messung "$kennung" "$h" "$(printf '%b' "$text")"
	stempel_datei "$kennung" "$h"
	plan_fall "plan: Messdatei mit $form faehrt" gelaufen
done < <(klassen_formen)
# ohne_lf <datei>: nimmt der Datei das letzte Byte.
ohne_lf() { truncate -s -1 "$1"; }
stempel_hash "$h"
ohne_lf "$t/stempel/$kennung.abdeckung"
stempel_datei "$kennung" "$h"
plan_fall "plan: Messdatei ohne letztes LF faehrt" gelaufen
stempel_hash "$h"
ohne_lf "$t/stempel/$kennung"
plan_fall "plan: Stempel ohne letztes LF faehrt" gelaufen
# Zeile der Pruefsumme im Stempel: Ohne sie und in jeder anderen Form passt er nicht. Spalte 3 ist die Meldung von check.
summen_formen() {
	printf '%s\n' "fehlt|4d|Zeile 4 ist nicht 'messdatei" "doppelt|4p|Zeile 5 ist nicht 'ergebnis PASS'" \
		"an falscher Stelle|3{h;d};4G|Zeile 3 ist nicht 'hash" "in Grossbuchstaben|4s/ .*/\\U&/|Zeile 4 ist nicht" \
		"mit 63 Ziffern|4s/.\$//|Zeile 4 ist nicht" "mit 65 Ziffern|4s/\$/0/|Zeile 4 ist nicht"
}
while IFS='|' read -r form ausdruck _; do
	stempel_hash "$h"
	sed -i "$ausdruck" "$t/stempel/$kennung"
	plan_fall "plan: Pruefsumme $form: Einheit faehrt" gelaufen
done < <(summen_formen)
stempel_hash "$h"
mv "$t/stempel/$kennung.abdeckung" "$tmp/messung"
ln -s "$tmp/messung" "$t/stempel/$kennung.abdeckung"
plan_fall "plan: Messdatei als Link faehrt" gelaufen

# abschluss
baum
E=gelaufen H="$h"
frisch "$json_a" PASS
abschluss 0
ist "abschluss gelaufen PASS: Exit" "$RC" 0
vorhanden "abschluss gelaufen PASS: Stempel" "stempel/$kennung" ja
gleich=$(cmp -s "$t/stempel/$kennung.bericht.json" "$l/arbeit/$frischer.json" && echo gleich || echo anders)
ist "abschluss gelaufen PASS: Bericht abgelegt" "$gleich" gleich
vorhanden "abschluss gelaufen PASS: XML abgelegt" "stempel/$kennung.bericht.xml" ja
herkunft="$t/build/reports/contract-test/herkunft"
ist "abschluss gelaufen PASS: herkunft" "$(cat "$herkunft")" "blf-testing $kennung gelaufen $h PASS"
vorhanden "abschluss gelaufen PASS: Bericht unter build" "build/reports/contract-test/blf-testing/contract-test.xml" ja

baum
E=gelaufen H="$h"
frisch "" PASS
abschluss 0
ist "abschluss PASS ohne Bericht: Exit" "$RC" 1
vorhanden "abschluss PASS ohne Bericht: kein Stempel" "stempel/$kennung" nein
ist "abschluss PASS ohne Bericht: herkunft ERROR" "$(cat "$herkunft")" "blf-testing $kennung gelaufen $h ERROR"

baum
E=gelaufen H="$h"
frisch "${json_a/PASS/FAIL}" PASS
abschluss 0
ist "abschluss PASS mit Kopf FAIL: Exit" "$RC" 1
vorhanden "abschluss PASS mit Kopf FAIL: kein Stempel" "stempel/$kennung" nein

baum
E=gelaufen H="$h"
frisch "$json_a" PASS
abschluss 1
ist "abschluss Gradle rot: Exit" "$RC" 1
vorhanden "abschluss Gradle rot: kein Stempel" "stempel/$kennung" nein
vorhanden "abschluss Gradle rot: keine Berichtsdatei" "stempel/$kennung.bericht.json" nein

baum
stempel_hash "$h"
berichte "$json_a"
E=stichprobe H="$h"
frisch "$json_a" PASS
abschluss 0
ist "abschluss Stichprobe, Bericht gleich: Exit" "$RC" 0
vorhanden "abschluss Stichprobe, Bericht gleich: Stempel bleibt" "stempel/$kennung" ja
vorhanden "abschluss Stichprobe, Bericht gleich: Bericht bleibt" "stempel/$kennung.bericht.json" ja

baum
stempel_hash "$h"
berichte "$json_a"
E=stichprobe H="$h"
frisch "$json_b" PASS
abschluss 0
ist "abschluss Stichprobe, Bericht weicht ab: Exit" "$RC" 1
ist "abschluss Stichprobe, Bericht weicht ab: Meldung" "$(grep -c 'Bericht weicht vom abgelegten ab' <<<"$AUS")" 1
vorhanden "abschluss Stichprobe, Bericht weicht ab: Stempel weg" "stempel/$kennung" nein
vorhanden "abschluss Stichprobe, Bericht weicht ab: JSON weg" "stempel/$kennung.bericht.json" nein
vorhanden "abschluss Stichprobe, Bericht weicht ab: XML weg" "stempel/$kennung.bericht.xml" nein

baum
stempel_hash "$h"
berichte "$json_a"
E=stichprobe H="$h"
frisch "$json_a" PASS
printf '<testsuite name="contract-test" tests="2" failures="0" errors="0"/>\n' >"$l/arbeit/$frischer.xml"
abschluss 0
ist "abschluss Stichprobe, XML weicht ab: Exit" "$RC" 1
vorhanden "abschluss Stichprobe, XML weicht ab: Stempel weg" "stempel/$kennung" nein

baum
stempel_hash "$h"
berichte "$json_a"
E=uebernommen H="$h"
abschluss 0
ist "abschluss uebernommen: Exit" "$RC" 0
ist "abschluss uebernommen: herkunft" "$(cat "$herkunft")" "blf-testing $kennung uebernommen $h PASS"
gleich=$(cmp -s "$t/stempel/$kennung.bericht.json" "$t/build/reports/contract-test/blf-testing/contract-test.json" &&
	echo gleich || echo anders)
ist "abschluss uebernommen: Bericht aus dem Stempel" "$gleich" gleich
messherkunft="$t/build/stempel/abdeckung/herkunft"
ist "abschluss uebernommen: Herkunft der Messung" "$(cat "$messherkunft")" \
	"$kennung	uebernommen	$h	PASS	stempel/$kennung.abdeckung"

baum
E=gelaufen H="$h"
frisch "$json_a" PASS
abschluss 0
ist "abschluss gelaufen PASS: Messdatei mit Kopf" "$(cat "$t/stempel/$kennung.abdeckung")" \
	"$(printf 'format 1\neinheit %s\nhash %s\n%s' "$kennung" "$h" "$text_a")"
ist "abschluss gelaufen PASS: Stempel mit Pruefsumme der Messdatei" "$(cat "$t/stempel/$kennung")" \
	"$(printf 'format 1\neinheit %s\nhash %s\nmessdatei %s\nergebnis PASS' "$kennung" "$h" \
		"$(pruefsumme "$t/stempel/$kennung.abdeckung")")"
ist "abschluss gelaufen PASS: Herkunft der Messung" "$(cat "$messherkunft")" \
	"$kennung	gelaufen	$h	PASS	stempel/$kennung.abdeckung"

baum
E=gelaufen H="$h"
text_frisch="" frisch "$json_a" PASS
abschluss 0
ist "abschluss PASS ohne Textform: Exit" "$RC" 1
ist "abschluss PASS ohne Textform: Meldung" "$(grep -c 'Textform der Messung' <<<"$AUS")" 1
vorhanden "abschluss PASS ohne Textform: kein Stempel" "stempel/$kennung" nein
vorhanden "abschluss PASS ohne Textform: keine Herkunft der Messung" "build/stempel/abdeckung/herkunft" nein

baum
stempel_hash "$h"
berichte "$json_a"
E=stichprobe H="$h"
text_frisch="$text_b" frisch "$json_a" PASS
gruppe_merken
abschluss 0
ist "abschluss Stichprobe, Messung weicht ab: Exit" "$RC" 0
gruppe_gleich "abschluss Stichprobe, Messung weicht ab"
ist "abschluss Stichprobe, Messung weicht ab: Herkunft nennt die frische" "$(cat "$messherkunft")" \
	"$kennung	stichprobe	$h	PASS	build/stempel/abdeckung/$kennung.abdeckung"
ist "abschluss Stichprobe, Messung weicht ab: frische Messdatei" \
	"$(cat "$t/build/stempel/abdeckung/$kennung.abdeckung")" \
	"$(printf 'format 1\neinheit %s\nhash %s\n%s' "$kennung" "$h" "$text_b")"

# Stichprobe PASS neben einer roten Einheit bei Gradle-Exit 0.
baum
stempel_hash "$h"
berichte "$json_a"
E=stichprobe H="$h"
text_frisch="$text_b" frisch "$json_a" PASS
mkdir -p "$t/blf-api/build/test-results/test"
printf '<testsuite name="api" failures="1" errors="0"/>\n' >"$t/blf-api/build/test-results/test/TEST-api.xml"
gruppe_merken
zweite_zeile="test-blf-api-jdk21"$'\t:blf-api:test\tblf-api\tgelaufen\t'"$h"$'\t-' abschluss 0
ist "Stichprobe PASS, andere Einheit rot: Exit" "$RC" 1
gruppe_gleich "Stichprobe PASS, andere Einheit rot"
vorhanden "Stichprobe PASS, andere Einheit rot: keine Herkunft der Messung" build/stempel/abdeckung/herkunft nein

baum
E=nicht-stempelbar H=-
frisch "$json_a" PASS
abschluss 0
ist "abschluss nicht stempelbar PASS: Exit" "$RC" 0
vorhanden "abschluss nicht stempelbar PASS: keine Messdatei unter stempel/" "stempel/$kennung.abdeckung" nein
ist "abschluss nicht stempelbar PASS: Messdatei unter build/" \
	"$(head -n 3 "$t/build/stempel/abdeckung/$kennung.abdeckung" | tail -n 1)" "hash -"
ist "abschluss nicht stempelbar PASS: Herkunft der Messung" "$(cat "$messherkunft")" \
	"$kennung	nicht-stempelbar	-	PASS	build/stempel/abdeckung/$kennung.abdeckung"

# Ein früherer erfolgreich abgeschlossener Eingang H0 lässt sich vom aktuellen Eingang H1 unterscheiden.
anderer_eingang() {
	baum
	alt="$(plan_hash)"
	E=gelaufen H="$alt"
	frisch "$json_a" PASS
	abschluss 0
	ist "Vorbereitung Altbeleg: Exit" "$RC" 0
	mkdir -p "$tmp/alt"
	cp "$t/stempel/$kennung" "$t/stempel/$kennung.bericht.json" "$t/stempel/$kennung.bericht.xml" \
		"$t/stempel/$kennung.abdeckung" "$tmp/alt/"
	printf 'geaenderte Quelle\n' >"$t/blf-testing/Quelle.kt"
	neu="$(plan_hash)"
	ist "geaenderte Quelle: anderer Hash" "$([ "$alt" != "$neu" ] && echo ja || echo nein)" ja
	H="$neu"
	rm -rf "$l/arbeit"
}

gruppe_fehlt() {
	local endung
	for endung in "" .bericht.json .bericht.xml .abdeckung; do
		vorhanden "$1: $kennung$endung fehlt" "stempel/$kennung$endung" nein
	done
}

aktuell=build/reports/contract-test
xml_neu='<testsuite name="contract-test" tests="2" failures="0" errors="0"/>'
for status in FAIL ERROR PASS; do
	anderer_eingang
	if [ "$status" != ERROR ]; then
		frisch "$json_b" "$status"
		printf '%s\n' "$xml_neu" >"$l/arbeit/$frischer.xml"
	fi
	abschluss 17
	ist "Gradle rot, Task $status: Exit" "$RC" 1
	ist "Gradle rot, Task $status: laufstatus" "$(cat "$t/$aktuell/laufstatus")" 1
	for endung in "" .bericht.json .bericht.xml .abdeckung; do
		ist "Gradle rot, Task $status: Altbeleg$endung bytegleich" 			"$(cmp -s "$tmp/alt/$kennung$endung" "$t/stempel/$kennung$endung" && echo ja || echo nein)" ja
	done
	ist "Gradle rot, Task $status: herkunft zu H1" "$(cat "$herkunft")" "blf-testing $kennung gelaufen $neu $status"
	if [ "$status" = ERROR ]; then
		vorhanden "kein frischer JSON-Bericht" "$aktuell/blf-testing/contract-test.json" nein
		vorhanden "kein frischer XML-Bericht" "$aktuell/blf-testing/contract-test.xml" nein
	else
		ist "frischer JSON-Bericht zu H1" "$(cat "$t/$aktuell/blf-testing/contract-test.json")" "$json_b"
		ist "frischer XML-Bericht zu H1" "$(cat "$t/$aktuell/blf-testing/contract-test.xml")" "$xml_neu"
	fi
	printf 'quelle\n' >"$t/blf-testing/Quelle.kt"
	plan_fall "H0 ist nach Rueckkehr waehlig" uebernommen
	printf 'geaenderte Quelle\n' >"$t/blf-testing/Quelle.kt"
	plan_fall "H1 faehrt erneut" gelaufen
done

# Nach einem Fehllauf ersetzt ein erfolgreicher H1-Lauf die gesamte Gruppe.
frisch "$json_b" PASS
printf '%s\n' "$xml_neu" >"$l/arbeit/$frischer.xml"
abschluss 0
ist "H1 erfolgreich: Exit" "$RC" 0
ist "H1 erfolgreich: laufstatus" "$(cat "$t/$aktuell/laufstatus")" 0
ist "H1 erfolgreich: neuer Stempel" "$(sed -n 's/^hash //p' "$t/stempel/$kennung")" "$neu"
ist "H1 erfolgreich: neuer JSON-Bericht" "$(cat "$t/stempel/$kennung.bericht.json")" "$json_b"
ist "H1 erfolgreich: neuer XML-Bericht" "$(cat "$t/stempel/$kennung.bericht.xml")" "$xml_neu"

for status in FAIL ERROR PASS; do
	baum
	stempel_hash "$h"
	berichte "$json_a"
	E=stichprobe H="$h"
	[ "$status" = ERROR ] || frisch "$json_a" "$status"
	abschluss 17
	ist "Gradle rot, gleichhashige Stichprobe $status: Exit" "$RC" 1
	gruppe_fehlt "Gradle rot, gleichhashige Stichprobe $status"
done

for ausfall in FAIL ohne-Task-Bericht ohne-Vertragsbericht; do
	baum
	stempel_hash "$h"
	berichte "$json_a"
	E=stichprobe H="$h"
	case "$ausfall" in
	FAIL) frisch "$json_a" FAIL ;;
	ohne-Vertragsbericht) frisch "" PASS ;;
	esac
	abschluss 0
	ist "Gradle erfolgreich, Stichprobe $ausfall: Exit" "$RC" 1
	gruppe_fehlt "Gradle erfolgreich, Stichprobe $ausfall"
done

anderer_eingang
: >"$t/stempel/$kennung.bericht.xml"
abschluss 17
ist "historischer Bericht leer: Exit" "$RC" 1
gruppe_fehlt "historischer Bericht leer"

anderer_eingang
messung "$kennung" "$alt" "$text_b"
abschluss 17
ist "historische Messdatei mit anderer Pruefsumme: Exit" "$RC" 1
gruppe_fehlt "historische Messdatei mit anderer Pruefsumme"

anderer_eingang
stempel_hash "ungueltig"
abschluss 17
ist "historischer Hash ungueltig: Exit" "$RC" 1
gruppe_fehlt "historischer Hash ungueltig"

anderer_eingang
H=-
abschluss 17
ist "aktueller Hash unbekannt: Exit" "$RC" 1
gruppe_fehlt "aktueller Hash unbekannt"

anderer_eingang
E=nicht-stempelbar H=-
abschluss 17
ist "nicht stempelbar: Exit" "$RC" 1
ist "nicht stempelbar: herkunft des Laufs" "$(cat "$herkunft")" "blf-testing $kennung nicht-stempelbar - ERROR"
ist "nicht stempelbar: alter Stempel bleibt bytegleich" 	"$(cmp -s "$tmp/alt/$kennung" "$t/stempel/$kennung" && echo ja || echo nein)" ja

baum
stempel_hash "$h"
berichte "$json_a"
E=stichprobe H="$h"
frisch "$json_b" PASS
mkdir -p "$t/blf-api/build/test-results/test"
printf '<testsuite name="api" failures="0" errors="0"/>\n' >"$t/blf-api/build/test-results/test/TEST-api.xml"
zweite_zeile="test-blf-api-jdk21"$'\t:blf-api:test\tblf-api\tgelaufen\t'"$h"$'\t-' abschluss 0
ist "Gradle erfolgreich, Abschluss rot: Exit" "$RC" 1
ist "Gradle erfolgreich, Abschluss rot: laufstatus" "$(cat "$t/$aktuell/laufstatus")" 1
gruppe_fehlt "Gradle erfolgreich, Abschluss rot"
vorhanden "roter Abschluss schreibt keine frische PASS-Gruppe" "stempel/test-blf-api-jdk21" nein

# Eine blockierte Ausgabedatei im ersten Modul darf die Entwertung der zweiten Stichprobe nicht überspringen.
cp_befehl="$(command -v cp)"
mkdir -p "$tmp/kopierfehler"
cat >"$tmp/kopierfehler/cp" <<'PROBE_CP'
#!/usr/bin/env bash
case "${*: -1}" in
	*/build/reports/contract-test/blf-testing/contract-test.xml)
		mkdir -p "${*: -1}/contract-test.xml"
		printf 'blockiert\n' >"${*: -1}/contract-test.xml/eintrag"
		;;
	*/build/reports/contract-test/blf-testing/)
		mkdir -p "${*: -1}contract-test.xml"
		printf 'blockiert\n' >"${*: -1}contract-test.xml/eintrag"
		;;
esac
exec "$PROBE_CP" "$@"
PROBE_CP
chmod +x "$tmp/kopierfehler/cp"

for gradle_exit in 0 17; do
	anderer_eingang
	frisch "$json_b" PASS
	iam=test-open-iam-testing-jdk21
	messung "$iam" "$h" "$text_a"
	stempel_datei "$iam" "$h"
	printf '%s\n' "$json_a" >"$t/stempel/$iam.bericht.json"
	printf '%s\n' "$xml" >"$t/stempel/$iam.bericht.xml"
	mkdir -p "$t/open-iam-testing/build/test-results/test" "$l/arbeit/open-iam-testing-test/bericht/open-iam-testing"
	printf '%s\n' "$text_a" >"$l/arbeit/open-iam-testing-test/abdeckung.txt"
	printf '<testsuite name="iam" failures="0" errors="0"/>\n' >"$t/open-iam-testing/build/test-results/test/TEST-iam.xml"
	iam_bericht="$json_b"
	[ "$gradle_exit" -eq 0 ] || iam_bericht="$json_a"
	printf '%s\n' "$iam_bericht" >"$l/arbeit/open-iam-testing-test/bericht/open-iam-testing/contract-test.json"
	printf '%s\n' "$xml" >"$l/arbeit/open-iam-testing-test/bericht/open-iam-testing/contract-test.xml"
	iam_zeile="$iam"$'\t:open-iam-testing:test\topen-iam-testing\tstichprobe\t'"$h"$'\t-'
	printf '%s\t:blf-testing:test\tblf-testing\tgelaufen\t%s\t-\n%s\n' "$kennung" "$neu" "$iam_zeile" >"$l/plan"
	RC=0
	AUS="$(PATH="$tmp/kopierfehler:$PATH" PROBE_CP="$cp_befehl" bash "$t/tools/repo/stempel.sh" abschluss "$l" "$gradle_exit" 2>&1)" || RC=$?
	ist "Kopierfehler bei Gradle-Exit $gradle_exit vor roter Stichprobe: Exit" "$RC" 2
	ist "Kopierfehler bei Gradle-Exit $gradle_exit: Werkzeugdiagnose" "$(grep -c 'Vertragsberichte konnten nicht abgelegt werden' <<<"$AUS")" 1
	for endung in "" .bericht.json .bericht.xml .abdeckung; do
		vorhanden "Kopierfehler bei Gradle-Exit $gradle_exit: spaetere Stichprobe entwertet ($endung)" "stempel/$iam$endung" nein
		ist "Kopierfehler bei Gradle-Exit $gradle_exit: verschiedener Altbeleg bytegleich ($endung)" \
			"$(cmp -s "$tmp/alt/$kennung$endung" "$t/stempel/$kennung$endung" && echo ja || echo nein)" ja
	done
	vorhanden "Kopierfehler bei Gradle-Exit $gradle_exit: noch kopierbare Diagnose geschrieben" "$aktuell/open-iam-testing/contract-test.xml" ja
	vorhanden "Kopierfehler bei Gradle-Exit $gradle_exit: kein laufstatus" "$aktuell/laufstatus" nein
done

# Ein blockierter Bericht während der Veröffentlichung hinterlässt keine übernehmbare Teilgruppe.
mv_befehl="$(command -v mv)"
mkdir -p "$tmp/verschiebefehler"
cat >"$tmp/verschiebefehler/mv" <<'PROBE_MV'
#!/usr/bin/env bash
case "${PROBE_FEHLER:-bericht}:$1" in
	bericht:*/.abschluss.*/bericht.xml)
		printf '%s\n' "$1" >"$PROBE_PFAD"
		cp -R "${1%/*}" "${1%/*/*}.unterbrochen"
		exit 49
		;;
	messdatei:*/.abschluss.*/abdeckung) exit 49 ;;
	gruppe:*/test-open-iam-testing-jdk21/bericht.xml|status:*/laufstatus.neu)
		grep -Fxq "hash $PROBE_HASH" "$PROBE_ERSTE" && printf 'ja\n' >"$PROBE_PFAD"
		exit 49
		;;
	freigabe:*/build/stempel/entzug)
		if grep -Fxq "hash $PROBE_HASH" "$PROBE_ERSTE" && grep -Fxq 0 "$PROBE_STATUS"; then
			printf 'ja\n' >"$PROBE_PFAD"
		fi
		exit 49
		;;
esac
exec "$PROBE_MV" "$@"
PROBE_MV
chmod +x "$tmp/verschiebefehler/mv"

anderer_eingang
frisch "$json_b" PASS
printf '%s\n' "$xml_neu" >"$l/arbeit/$frischer.xml"
PATH="$tmp/verschiebefehler:$PATH" PROBE_MV="$mv_befehl" PROBE_PFAD="$l/ablagepfad" abschluss 0
ist "unterbrochene Veroeffentlichung: Exit" "$RC" 2
ist "Vorbereitung liegt im ignorierten build/stempel" 	"$(grep -cF "$t/build/stempel/.abschluss." "$l/ablagepfad")" 1
vorhanden "unterbrochene Veroeffentlichung: bisheriger Stempel entzogen" "stempel/$kennung" nein
vorhanden "unterbrochene Veroeffentlichung: erster Bericht zurueckgenommen" "stempel/$kennung.bericht.json" nein
vorhanden "unterbrochene Veroeffentlichung: zweiter Bericht fehlt" "stempel/$kennung.bericht.xml" nein
vorhanden "unterbrochene Veroeffentlichung: kein laufstatus" "$aktuell/laufstatus" nein
plan_fall "unterbrochene Veroeffentlichung: Einheit faehrt erneut" gelaufen
frisch "$json_b" PASS
abschluss 0
ist "Wiederholung trotz liegengebliebener Vorbereitung: Exit" "$RC" 0
ist "liegengebliebene Vorbereitung faellt nicht in die Stempelpruefung" 	"$(bash "$t/tools/repo/stempel.sh" check)" "stempel-check: Selbstprobe und Stempel gueltig"

# Scheitert das Verschieben der Messdatei, liegt noch kein Stempel.
anderer_eingang
frisch "$json_b" PASS
PATH="$tmp/verschiebefehler:$PATH" PROBE_MV="$mv_befehl" PROBE_FEHLER=messdatei abschluss 0
ist "Ablagefehler der Messdatei: Exit" "$RC" 2
gruppe_fehlt "Ablagefehler der Messdatei"
plan_fall "Ablagefehler der Messdatei: Einheit faehrt erneut" gelaufen

zwei_gruppen() {
	anderer_eingang
	frisch "$json_b" PASS
	iam=test-open-iam-testing-jdk21
	iam_frisch="$l/arbeit/open-iam-testing-test/bericht/open-iam-testing"
	mkdir -p "$iam_frisch" "$t/open-iam-testing/build/test-results/test"
	printf '%s\n' "$text_a" >"$l/arbeit/open-iam-testing-test/abdeckung.txt"
	printf '%s\n' "$json_b" >"$iam_frisch/contract-test.json"
	printf '%s\n' "$xml" >"$iam_frisch/contract-test.xml"
	printf '%s\n' "$xml" >"$t/open-iam-testing/build/test-results/test/TEST-iam.xml"
	iam_zeile="$iam"$'\t:open-iam-testing:test\topen-iam-testing\tgelaufen\t'"$neu"$'\t-'
	alt="$t/stempel/test-unbeteiligt-jdk25"
	printf 'format 1\neinheit test-unbeteiligt-jdk25\nhash %s\nergebnis PASS\n' "$h" >"$alt"
	cp "$alt" "$l/unbeteiligt"
}

for fehlerstelle in gruppe status freigabe; do
	zwei_gruppen
	zweite_zeile="$iam_zeile" PATH="$tmp/verschiebefehler:$PATH" PROBE_MV="$mv_befehl" PROBE_FEHLER="$fehlerstelle" \
		PROBE_ERSTE="$t/stempel/$kennung" PROBE_HASH="$neu" PROBE_PFAD="$l/begonnen" \
		PROBE_STATUS="$t/$aktuell/laufstatus" abschluss 0
	ist "Ablagefehler $fehlerstelle: Exit" "$RC" 2
	ist "Ablagefehler $fehlerstelle: erste Gruppe zuvor veroeffentlicht" "$(cat "$l/begonnen" 2>/dev/null || true)" ja
	for einheit in "$kennung" "$iam"; do
		for endung in "" .bericht.json .bericht.xml .abdeckung; do
			vorhanden "Ablagefehler $fehlerstelle: $einheit$endung entzogen" "stempel/$einheit$endung" nein
		done
	done
	vorhanden "Ablagefehler $fehlerstelle: kein laufstatus" "$aktuell/laufstatus" nein
	ist "Ablagefehler $fehlerstelle: unbeteiligter Altbeleg bytegleich" \
		"$(cmp -s "$alt" "$l/unbeteiligt" && echo ja || echo nein)" ja
	plan_fall "Ablagefehler $fehlerstelle: H1 faehrt erneut" gelaufen
done

# Der erste Beleg ist veröffentlicht, wenn die nächste Gruppe scheitert. rm kann seinen Entzug erst später ausführen.
rm_befehl="$(command -v rm)"
cat >"$tmp/verschiebefehler/rm" <<'PROBE_RM'
#!/usr/bin/env bash
if [ -n "${PROBE_RM_SPERRE:-}" ] && grep -Fxq "hash $PROBE_HASH" "$PROBE_RM_SPERRE"; then
	for datei in "$@"; do
		case "$datei" in "$PROBE_RM_SPERRE"|"$PROBE_RM_SPERRE".bericht.*|"$PROBE_RM_SPERRE".abdeckung) exit 48 ;; esac
	done
fi
exec "$PROBE_RM" "$@"
PROBE_RM
chmod +x "$tmp/verschiebefehler/rm"

zwei_gruppen
entzug=build/stempel/entzug
zweite_zeile="$iam_zeile" PATH="$tmp/verschiebefehler:$PATH" PROBE_MV="$mv_befehl" PROBE_FEHLER=gruppe \
	PROBE_ERSTE="$t/stempel/$kennung" PROBE_HASH="$neu" PROBE_PFAD="$l/begonnen" \
	PROBE_RM="$rm_befehl" PROBE_RM_SPERRE="$t/stempel/$kennung" abschluss 0
ist "Ablage und Entzug blockiert: Exit" "$RC" 2
ist "Ablage und Entzug blockiert: erste Gruppe zuvor veroeffentlicht" "$(cat "$l/begonnen")" ja
ist "Ablage und Entzug blockiert: Vormerkung gemeldet" "$(grep -c 'offener Belegentzug bleibt vorgemerkt' <<<"$AUS")" 1
for endung in "" .bericht.json .bericht.xml .abdeckung; do
	vorhanden "blockierter Entzug: erste Gruppe$endung liegt noch" "stempel/$kennung$endung" ja
	vorhanden "moeglicher Entzug: zweite Gruppe$endung fehlt" "stempel/$iam$endung" nein
done
vorhanden "blockierter Entzug: Vormerkung der ersten Gruppe" "$entzug/$kennung" ja
vorhanden "blockierter Entzug: unbeteiligte Einheit ohne Vormerkung" "$entzug/test-unbeteiligt-jdk25" nein
vorhanden "blockierter Entzug: kein laufstatus" "$aktuell/laufstatus" nein

rm "$l/plan"
RC=0
AUS="$(PATH="$tmp/verschiebefehler:$PATH" PROBE_RM="$rm_befehl" PROBE_HASH="$neu" \
	PROBE_RM_SPERRE="$t/stempel/$kennung" bash "$t/tools/repo/stempel.sh" plan "$l" 2>&1)" || RC=$?
ist "Entzug weiter blockiert: Plan-Exit" "$RC" 2
ist "Entzug weiter blockiert: Diagnose" "$(grep -c 'offener Belegentzug konnte nicht abgeschlossen werden' <<<"$AUS")" 1
ist "Entzug weiter blockiert: kein Plan" "$([ ! -e "$l/plan" ] && echo ja || echo nein)" ja
vorhanden "Entzug weiter blockiert: Vormerkung bleibt" "$entzug/$kennung" ja
plan_fall "Entzug wieder moeglich: Einheit faehrt" gelaufen
gruppe_fehlt "Entzug wieder moeglich"
vorhanden "Entzug wieder moeglich: Vormerkung erledigt" "$entzug" nein
ist "Entzug wieder moeglich: unbeteiligter Altbeleg bytegleich" \
	"$(cmp -s "$alt" "$l/unbeteiligt" && echo ja || echo nein)" ja

# Ein Hindernis am Journalpfad blockiert die Veröffentlichung vor der ersten Änderung des Altbelegs.
mkdir_befehl="$(command -v mkdir)"
mkdir -p "$tmp/vormerkfehler"
cat >"$tmp/vormerkfehler/mkdir" <<'PROBE_MKDIR'
#!/usr/bin/env bash
"$PROBE_MKDIR" "$@" || exit $?
case "$1" in
	*/build/stempel/entzug) "$PROBE_MKDIR" "$1/$PROBE_KENNUNG" ;;
esac
PROBE_MKDIR
chmod +x "$tmp/vormerkfehler/mkdir"

anderer_eingang
frisch "$json_b" PASS
PATH="$tmp/vormerkfehler:$PATH" PROBE_MKDIR="$mkdir_befehl" PROBE_KENNUNG="$kennung" abschluss 0
ist "Vormerkung kann nicht geschrieben werden: Exit" "$RC" 2
ist "Vormerkung kann nicht geschrieben werden: Ablagefehler gemeldet" \
	"$(grep -c 'Beleggruppe oder Abschlussstatus konnte nicht abgelegt werden' <<<"$AUS")" 1
for endung in "" .bericht.json .bericht.xml .abdeckung; do
	ist "Vormerkung kann nicht geschrieben werden: Altbeleg$endung bytegleich" \
		"$(cmp -s "$tmp/alt/$kennung$endung" "$t/stempel/$kennung$endung" && echo ja || echo nein)" ja
done
vorhanden "Vormerkung kann nicht geschrieben werden: kein laufstatus" "$aktuell/laufstatus" nein

baum
stempel_hash "$h"
berichte "$json_a"
E=uebernommen H="$h"
abschluss 0
cp "$wurzel/tools/repo/gradle.sh" "$t/tools/repo/gradle.sh"
RC=0
AUS="$(bash "$t/tools/repo/gradle.sh" test 2>&1)" || RC=$?
ist "Test bricht bei Vorprüfung ab: Exit" "$RC" 2
ist "Test bricht bei Vorprüfung ab: Werkzeuge fehlen" "$(grep -c 'fehlt oder zeigt ins Leere' <<<"$AUS")" 1
vorhanden "Test bricht bei Vorprüfung ab: voriger laufstatus entzogen" "$aktuell/laufstatus" nein
printf '0\n' >"$t/$aktuell/laufstatus"
rm "$l/plan"
RC=0
AUS="$(bash "$t/tools/repo/stempel.sh" abschluss "$l" 17 2>&1)" || RC=$?
ist "kein Plan: Exit" "$RC" 2
ist "kein Plan: Diagnose" "$(grep -c 'kein Plan' <<<"$AUS")" 1
vorhanden "kein Plan: kein aktuelles Berichtsverzeichnis" "$aktuell" nein
vorhanden "kein Plan: Altbeleg bleibt" "stempel/$kennung" ja

# check: die Liste der Einheiten des letzten Laufs ist build/stempel/einheiten.
check_baum() {
	baum
	mkdir -p "$t/build/stempel"
	printf '%s\n' "$kennung" >"$t/build/stempel/einheiten"
	stempel_hash "$h"
	berichte "$json_a"
}
check_fall() {
	local rc=0 aus
	aus="$(bash "$t/tools/repo/stempel.sh" check 2>&1)" || rc=$?
	ist "$1: Exit" "$rc" "$2"
	[ -z "$3" ] || ist "$1: Meldung" "$(grep -qF -- "$3" <<<"$aus" && echo ja || echo nein)" ja
}
check_baum
check_fall "check: Stempel mit beiden Berichtsdateien" 0 ""
check_baum
rm "$t/stempel/$kennung"
check_fall "check: Berichtsdatei ohne Stempel" 1 "ohne Stempel"
check_baum
rm "$t/stempel/$kennung.bericht.xml"
check_fall "check: zweite Berichtsdatei fehlt" 1 "fehlt"
check_baum
: >"$t/stempel/$kennung.bericht.xml"
check_fall "check: XML leer" 1 "ist leer"
check_baum
berichte "${json_a/PASS/FAIL}"
check_fall "check: Kopf der JSON ohne PASS" 1 "keinen Status PASS"
check_baum
cp "$t/stempel/$kennung.bericht.json" "$t/stempel/test-andere-jdk21.bericht.json"
cp "$t/stempel/$kennung" "$t/stempel/test-andere-jdk21"
check_fall "check: Berichtsdatei einer anderen Einheit" 1 "gehoert zu keiner Testkit-Einheit"
check_baum
printf '%s\n' "$json_a" >"$t/stempel/$kennung.bericht.txt"
check_fall "check: fremde Endung unter stempel/" 1 "kein Stempel einer Einheit"
check_baum
rm "$t/stempel/$kennung" "$t/stempel/$kennung.bericht.json" "$t/stempel/$kennung.bericht.xml"
check_fall "check: Messdatei ohne Stempel" 1 "ohne gueltigen Stempel"
check_baum
messung "$kennung" "$h" "$text_b"
check_fall "check: Messdatei mit anderer Pruefsumme" 1 "stempel/$kennung.abdeckung hat eine andere Pruefsumme"
check_baum
rm "$t/stempel/$kennung.abdeckung"
check_fall "check: Stempel ohne Messdatei" 1 "stempel/$kennung ohne stempel/$kennung.abdeckung"
check_baum
rm "$t/stempel/$kennung.bericht.json" "$t/stempel/$kennung.bericht.xml"
check_fall "check: Stempel ohne beide Berichtsdateien" 1 "stempel/$kennung ohne stempel/$kennung.bericht.json"
while IFS='|' read -r form ausdruck meldung; do
	check_baum
	sed -i "$ausdruck" "$t/stempel/$kennung.abdeckung"
	stempel_datei "$kennung" "$h"
	check_fall "check: Messdatei mit anderer Angabe $form" 1 "stempel/$kennung.abdeckung Zeile ${ausdruck%%s*}: $meldung"
done < <(kopf_formen)
while IFS='|' read -r form zeile text; do
	check_baum
	messung "$kennung" "$h" "$(printf '%b' "$text")"
	stempel_datei "$kennung" "$h"
	check_fall "check: Messdatei mit $form" 1 "stempel/$kennung.abdeckung Zeile $zeile"
done < <(klassen_formen)
check_baum
ohne_lf "$t/stempel/$kennung.abdeckung"
stempel_datei "$kennung" "$h"
check_fall "check: Messdatei ohne letztes LF" 1 "stempel/$kennung.abdeckung: letzte Zeile ohne LF"
check_baum
ohne_lf "$t/stempel/$kennung"
check_fall "check: Stempel ohne letztes LF" 1 "stempel/$kennung: letzte Zeile ohne LF"
check_baum
messung "$kennung" "$h" "$text_a
${text_a/0123/1123}
$klasse_b"
stempel_datei "$kennung" "$h"
check_fall "check: Messdatei mit gleichem Namen und zwei Kennungen in Ordnung" 0 ""
while IFS='|' read -r form ausdruck meldung; do
	check_baum
	sed -i "$ausdruck" "$t/stempel/$kennung"
	check_fall "check: Pruefsumme $form" 1 "stempel/$kennung: $meldung"
done < <(summen_formen)
check_baum
printf '%s\n' test-blf-testing-jdk25 >>"$t/build/stempel/einheiten"
printf 'format 1\neinheit test-blf-testing-jdk25\nhash %s\nergebnis PASS\n' "$h" >"$t/stempel/test-blf-testing-jdk25"
messung test-blf-testing-jdk25 "$h" "$text_a"
check_fall "check: Messdatei einer nicht gemessenen Einheit" 1 "keiner gemessenen Einheit"

# Pruefsumme an einer nicht gemessenen Einheit: eine andere JDK und ein Fixture-Satz.
baum
andere=test-blf-testing-jdk25
printf 'einheit\t%s\t:blf-testing:testJdk25\n' "$andere" >>"$l/huelle/blf-testing"
bash "$t/tools/repo/stempel.sh" plan "$l" >/dev/null
hash_andere="$(awk -F '\t' -v k="$andere" '$1 == k { print $5 }' "$l/plan")"
mkdir -p "$t/build/stempel"
printf '%s\n' "$andere" fixtures-umzugsbilanz >"$t/build/stempel/einheiten"
for fall in "ohne Pruefsumme|uebernommen|0|" "mit Pruefsumme|gelaufen|1|Zeile 4 ist nicht 'ergebnis PASS'"; do
	IFS='|' read -r form entscheidung rc_soll meldung <<<"$fall"
	printf 'format 1\neinheit %s\nhash %s\n%sergebnis PASS\n' "$andere" "$hash_andere" \
		"$([ "$form" = "ohne Pruefsumme" ] || printf 'messdatei %064d\n.' 1)" | sed 's/^\.//' >"$t/stempel/$andere"
	ist "plan: andere JDK $form" "$(kennung="$andere" plan_entscheidung)" "$entscheidung"
	check_fall "check: andere JDK $form" "$rc_soll" "$meldung"
done

# satz_fall <Name> <gelaufen|uebernommen>: Ausgang und Entscheidung des gestellten Fixture-Satzes.
satz_fall() {
	local meldung="$1" entscheidung="$2" rc=0 aus
	aus="$(bash "$t/tools/repo/stempel.sh" satz "$fixture_satz" 2>&1)" || rc=$?
	ist "$meldung: Exit" "$rc" 0
	ist "$meldung: Entscheidung" "$(grep -cF -- "stempel: $fixture_satz $entscheidung PASS" <<<"$aus" || true)" 1
}

baum
fixture_satz=fixtures-spec-abdeckung-selbsttest
printf 'echo gestellter Satzlauf\n' >"$t/tools/repo/spec-abdeckung-selbsttest.sh"
aufrufer="$tmp/aufrufer"
vorlage="$tmp/git-vorlage"
mkdir -p "$aufrufer" "$vorlage/info"
git -C "$aufrufer" init -q --template=
printf 'Aufruferdatei\n' >"$aufrufer/aufrufer.txt"
git -C "$aufrufer" add aufrufer.txt
cp "$aufrufer/.git/index" "$tmp/aufrufer-index-vorher"

GIT_INDEX_FILE="$aufrufer/.git/index" satz_fall "Satz mit geerbtem Index" gelaufen
ist "Satz mit geerbtem Index: Aufruferindex bytegleich" \
	"$(cmp -s "$aufrufer/.git/index" "$tmp/aufrufer-index-vorher" && echo ja || echo nein)" ja

printf 'p/src/eins.txt\n' >"$vorlage/info/exclude"
GIT_TEMPLATE_DIR="$vorlage" satz_fall "Satz mit geerbter Git-Vorlage" uebernommen
GIT_DIR="$aufrufer/.git" GIT_WORK_TREE="$aufrufer" GIT_INDEX_FILE="$aufrufer/.git/index" \
	GIT_CONFIG_COUNT=ungueltig GIT_LITERAL_PATHSPECS=1 GIT_ICASE_PATHSPECS=1 \
	satz_fall "Satz mit fremdem Git-Kontext" uebernommen
ist "Satz mit fremdem Git-Kontext: Aufruferindex bytegleich" \
	"$(cmp -s "$aufrufer/.git/index" "$tmp/aufrufer-index-vorher" && echo ja || echo nein)" ja

cp "$t/stempel/$fixture_satz" "$tmp/fixture-stempel-vorher"
mkdir "$tmp/sha-grenze"
sha_befehl="$(command -v sha256sum)"
cat >"$tmp/sha-grenze/sha256sum" <<'PROBE_SHA'
#!/usr/bin/env bash
for eingang in "$@"; do
	if [ "$eingang" = blf-testing/Quelle.kt ]; then
		echo "Unbeteiligte Projektquelle als Pruefsummen-Eingang" >&2
		exit 2
	fi
done
exec "$PROBE_SHA" "$@"
PROBE_SHA
chmod +x "$tmp/sha-grenze/sha256sum"
chmod 000 "$t/blf-testing/Quelle.kt"
PATH="$tmp/sha-grenze:$PATH" PROBE_SHA="$sha_befehl" \
	satz_fall "Satz mit unlesbarer unbeteiligter Projektquelle" uebernommen
chmod u+rw "$t/blf-testing/Quelle.kt"
ist "Unbeteiligte Projektquelle: Stempel bytegleich" \
	"$(cmp -s "$t/stempel/$fixture_satz" "$tmp/fixture-stempel-vorher" && echo ja || echo nein)" ja

# Die Saetze der vier Selbsttests in make gates (SPEC-513 Anm. 6 Nr. 1, 3, 6 und 7), dazu fixtures-solid-check, dessen
# Lauf wie integration-probe gradlew der Wurzel startet, und fixtures-coverage-check, der es nicht tut. Je Satz ein eigener Baum mit allen
# Dateien aus ZELLEN_DATEIEN; sein Laufskript ist ein Stellvertreter, der seinen Namen vermerkt und mit dem gestellten
# Ausgang endet. zellen_eingaenge nennt die Eingaenge unabhaengig von SATZ_EINGANG in stempel.sh.
ZELLEN_SAETZE=(fixtures-e2e-report-selbsttest fixtures-stempel-probe fixtures-integration-probe
	fixtures-lokaler-stempel-probe fixtures-solid-check fixtures-coverage-check)
ZELLEN_DATEIEN=(build-logic/Plugin.kt gradle/jvm-targets.properties gradle/libs.versions.toml
	gradle/verification-metadata.xml gradle/wrapper/gradle-wrapper.properties gradlew
	tools/harness/working-tree-hash.sh tools/repo/e2e-lauf.sh tools/repo/e2e-report-selbsttest.sh
	tools/repo/e2e-report.sh tools/repo/e2e-report/beispiele.sh tools/repo/gradle.sh tools/repo/integration-probe.sh
	tools/repo/integration-test.sh tools/repo/stempel-kernprobe.sh tools/repo/stempel-probe.sh tools/repo/stempel.sh
	tools/repo/tool-pins.txt gradle.properties settings.gradle.kts build.gradle.kts
	tools/repo/bind-worktree-tools.sh tools/repo/solid-check.sh tools/repo/solid-fixtures.sh
	tools/repo/solid/detekt.yml tools/repo/solid/fixtures/Beispiel.kt tools/repo/solid/pruefer/build.gradle.kts
	tools/repo/coverage-check.sh tools/repo/coverage-fixtures.sh tools/repo/coverage/fixtures/beispiel.txt
	blf-testing/Quelle.kt docs/Seite.md referenzanwendung/build.gradle.kts repo.mk tools/repo/e2e-report/laeufe.tsv
	tools/repo/umzugsbilanz.sh Makefile a-check.mk harness/mk/doc-gate.mk tools/repo/build-tools-verify.sh
	tools/repo/d-check-gestempelt.sh tools/repo/lokaler-stempel.sh tools/repo/lokaler-stempel-probe.sh
	tools/repo/klassenauswahl.sh)
# ZELLEN_START: Eingaenge jedes Satzes, dessen Lauf gradlew der Wurzel startet.
ZELLEN_START=(tools/repo/gradle.sh gradlew gradle/wrapper/gradle-wrapper.properties gradle.properties
	gradle/jvm-targets.properties tools/repo/tool-pins.txt)
zellen_eingaenge() {
	case "$1" in
	fixtures-e2e-report-selbsttest)
		printf 'tools/repo/%s\n' e2e-report-selbsttest.sh e2e-report.sh e2e-lauf.sh e2e-report/beispiele.sh stempel.sh
		echo tools/harness/working-tree-hash.sh
		;;
	fixtures-stempel-probe) printf 'tools/repo/%s\n' stempel-probe.sh stempel-kernprobe.sh gradle.sh stempel.sh ;;
	fixtures-integration-probe)
		printf 'tools/repo/%s\n' integration-probe.sh integration-test.sh klassenauswahl.sh stempel.sh
		printf '%s\n' "${ZELLEN_START[@]}" build-logic/Plugin.kt gradle/libs.versions.toml gradle/verification-metadata.xml
		;;
	fixtures-lokaler-stempel-probe)
		printf 'tools/repo/%s\n' lokaler-stempel-probe.sh lokaler-stempel.sh d-check-gestempelt.sh build-tools-verify.sh \
			stempel.sh
		printf '%s\n' Makefile a-check.mk repo.mk harness/mk/doc-gate.mk
		;;
	fixtures-solid-check)
		printf 'tools/repo/%s\n' solid-check.sh solid-fixtures.sh bind-worktree-tools.sh stempel.sh solid/detekt.yml \
			solid/fixtures/Beispiel.kt solid/pruefer/build.gradle.kts
		printf '%s\n' "${ZELLEN_START[@]}" gradle/libs.versions.toml
		;;
	fixtures-coverage-check)
		printf 'tools/repo/%s\n' coverage-check.sh coverage-fixtures.sh coverage/fixtures/beispiel.txt tool-pins.txt \
			stempel.sh
		printf '%s\n' build-logic/Plugin.kt gradle/libs.versions.toml gradle/verification-metadata.xml \
			gradle/jvm-targets.properties
		;;
	esac
}

# satz_skript <Kennung>: der Name des Laufskripts, unabhaengig von SATZ_LAUF in stempel.sh.
satz_skript() {
	case "$1" in
	fixtures-architecture-check) echo architecture-fixtures.sh ;;
	fixtures-coverage-check) echo coverage-fixtures.sh ;;
	fixtures-e2e-report-selbsttest) echo e2e-report-selbsttest.sh ;;
	fixtures-integration-probe) echo integration-probe.sh ;;
	fixtures-lokaler-stempel-probe) echo lokaler-stempel-probe.sh ;;
	fixtures-solid-check) echo solid-fixtures.sh ;;
	fixtures-spec-abdeckung-selbsttest) echo spec-abdeckung-selbsttest.sh ;;
	fixtures-stempel-probe) echo stempel-probe.sh ;;
	fixtures-umzugsbilanz) echo umzugsbilanz-fixtures.sh ;;
	*) echo "ohne Laufskript: $1" ;;
	esac
}

# stellvertreter <Laufskript> <Ablage>: schreibt seinen Dateinamen nach <Ablage>/marke und endet mit der Zahl in
# <Ablage>/ausgang.
stellvertreter() {
	printf 'echo "%s" >>"%s/marke"\nread -r ausgang <"%s/ausgang"\nexit "$ausgang"\n' "${1##*/}" "$2" "$2" >"$1"
}

# satz_lauf <Kennung> <Ausgang des Laufskripts>: Ausgabe in $AUS, Exit in $RC, in $MARKE das gestartete
# Laufskript oder nein.
satz_lauf() {
	RC=0 MARKE=nein
	rm -f "$tmp/marke"
	printf '%s\n' "$2" >"$tmp/ausgang"
	AUS="$(bash "$t/tools/repo/stempel.sh" satz "$1" 2>&1)" || RC=$?
	[ ! -e "$tmp/marke" ] || MARKE="$(<"$tmp/marke")"
}

# satz_ist <Name> <Exit> <gefahren> <Stempel danach> <Zeile der Ausgabe>: gefahren heisst, das Laufskript des Satzes
# startete, und nur es.
satz_ist() {
	local skript="$3"
	[ "$3" = nein ] || skript="$(satz_skript "$satz")"
	ist "$1: Exit, gefahrenes Laufskript" "$RC $MARKE" "$2 $skript"
	vorhanden "$1: Stempel" "stempel/$satz" "$4"
	ist "$1: Ausgabe" "$(grep -cF -- "$5" <<<"$AUS" || true)" 1
}

satz_hash() { sed -n 's/^hash //p' "$t/stempel/$satz"; }

# make_test [<Kennung>[,<Kennung>]]: plan und abschluss von make test mit diesem Wert von STICHPROBE. PLAN nennt je
# Einheit `<Kennung>=<Entscheidung>`, RC den Exit des ersten roten Schritts, AUS beide Ausgaben. Scheitert plan, laeuft
# abschluss wie in gradle.sh trotzdem, sein Exit steht in RC_ABSCHLUSS.
make_test() {
	rm -f "$l/stichprobe" "$l/plan"
	[ -z "${1:-}" ] || printf '%s\n' "$1" >"$l/stichprobe"
	RC=0 RC_ABSCHLUSS=0 PLAN=""
	AUS="$(bash "$t/tools/repo/stempel.sh" plan "$l" 2>&1)" || RC=$?
	[ ! -f "$l/plan" ] || PLAN="$(awk -F '\t' '{ printf "%s%s=%s", (NR > 1 ? " " : ""), $1, $4 }' "$l/plan")"
	frisch "$json_a" PASS
	AUS+=$'\n'"$(bash "$t/tools/repo/stempel.sh" abschluss "$l" "$RC" 2>&1)" || RC_ABSCHLUSS=$?
	[ "$RC" -ne 0 ] || RC="$RC_ABSCHLUSS"
}

# anders_im_plan <Entscheidung>: die Einheiten in PLAN ohne diese Entscheidung.
anders_im_plan() { tr ' ' '\n' <<<"$PLAN" | grep -v "=$1\$" | tr '\n' ' ' | sed 's/ $//' || true; }

# zellen <Kennung>: die Staende eines Satzes. Laeuft in einer Subshell mit eigenem $tmp.
zellen() {
	local satz="$1" datei s vorher eingaenge
	baum
	for datei in "${ZELLEN_DATEIEN[@]}"; do
		mkdir -p "$t/$(dirname "$datei")"
		[ -e "$t/$datei" ] || printf '# %s\n' "$datei" >"$t/$datei"
	done
	for s in e2e-report-selbsttest stempel-probe integration-probe lokaler-stempel-probe solid-fixtures \
		coverage-fixtures; do
		stellvertreter "$t/tools/repo/$s.sh" "$tmp"
	done
	eingaenge="$(zellen_eingaenge "$satz")"

	satz_lauf "$satz" 0
	satz_ist "$satz ohne Stempel" 0 ja ja "stempel: $satz gelaufen PASS"
	satz_lauf "$satz" 0
	sed '3a messdatei '"$(printf '%064d' 1)" "$t/stempel/$satz" >"$tmp/mit-summe"
	cp "$t/stempel/$satz" "$tmp/ohne-summe"
	mkdir -p "$t/build/stempel"
	printf '%s\n' "$satz" >"$t/build/stempel/einheiten"
	check_fall "check: $satz ohne Pruefsumme" 0 ""
	cp "$tmp/mit-summe" "$t/stempel/$satz"
	check_fall "check: $satz mit Pruefsumme" 1 "stempel/$satz: Zeile 4 ist nicht 'ergebnis PASS'"
	satz_lauf "$satz" 0
	satz_ist "$satz, Stempel mit Pruefsumme" 0 ja ja "stempel: $satz gelaufen PASS"
	ist "$satz, Stempel mit Pruefsumme: neu ohne sie" "$(cmp -s "$tmp/ohne-summe" "$t/stempel/$satz" && echo ja || echo nein)" ja
	satz_lauf "$satz" 0
	satz_ist "$satz, gleicher Eingang" 0 nein ja "stempel: $satz uebernommen PASS (stempel/$satz, $(satz_hash))"
	for datei in "${ZELLEN_DATEIEN[@]}"; do
		vorher="$(satz_hash)"
		printf '# geaendert\n' >>"$t/$datei"
		satz_lauf "$satz" 0
		if grep -qxF -- "$datei" <<<"$eingaenge"; then
			satz_ist "$satz, Eingang $datei geaendert" 0 ja ja "stempel: $satz gelaufen PASS"
			ist "$satz, Eingang $datei geaendert: Hash" "$([ "$(satz_hash)" = "$vorher" ] && echo gleich || echo anders)" anders
		else
			satz_ist "$satz, fremde Datei $datei geaendert" 0 nein ja "stempel: $satz uebernommen PASS"
			ist "$satz, fremde Datei $datei geaendert: Hash" "$(satz_hash)" "$vorher"
		fi
	done

	make_test "$satz"
	ist "$satz, STICHPROBE: allein er faehrt" "$(tr ' ' '\n' <<<"$PLAN" | grep '=stichprobe$')" "$satz=stichprobe"
	ist "$satz, STICHPROBE: Ausgabe" "$(grep -c "Stichprobe nach STICHPROBE: $satz\$" <<<"$AUS" || true)" 1
	touch -d 2020-01-01 "$t/stempel/$satz"
	vorher="$(stat -c '%i %Y' "$t/stempel/$satz")"
	satz_lauf "$satz" 0
	ist "$satz, STICHPROBE: Stempel nicht neu geschrieben" "$(stat -c '%i %Y' "$t/stempel/$satz")" "$vorher"
	satz_ist "$satz, STICHPROBE" 0 ja ja "stempel: $satz stichprobe PASS"
	make_test
	satz_lauf "$satz" 0
	satz_ist "$satz, Lauf ohne STICHPROBE danach" 0 nein ja "stempel: $satz uebernommen PASS"
	make_test "$satz"

	cp "$t/stempel/$satz" "$tmp/alt"
	vorher="$(satz_hash)"
	satz_lauf "$satz" 1
	satz_ist "$satz, Stichprobe mit Exit 1" 1 ja nein \
		"stempel: Stichprobe $satz ist FAIL; Stempel stempel/$satz ($vorher) geloescht"
	cp "$tmp/alt" "$t/stempel/$satz"
	satz_lauf "$satz" 2
	satz_ist "$satz, Stichprobe mit Exit 2" 1 ja nein \
		"stempel: Stichprobe $satz ist ERROR; Stempel stempel/$satz ($vorher) geloescht"

	printf '# rot\n' >>"$t/tools/repo/stempel.sh"
	cp "$tmp/alt" "$t/stempel/$satz"
	satz_lauf "$satz" 1
	satz_ist "$satz, geaenderter Eingang mit Exit 1" 1 ja nein "stempel: $satz ist FAIL; Stempel stempel/$satz geloescht"
	cp "$tmp/alt" "$t/stempel/$satz"
	satz_lauf "$satz" 2
	satz_ist "$satz, geaenderter Eingang mit Exit 2" 2 ja nein "stempel: $satz ist ERROR; Stempel stempel/$satz geloescht"
}

# plan_ist <Name> <Einheit, die faehrt>...: ohne STICHPROBE faehrt nach PLAN genau das Genannte, alles Uebrige ist
# uebernommen, die Ausgabe nennt keine Stichprobe und die Zahl der uebernommenen.
plan_ist() {
	local name="$1" n
	shift
	n=$((${#UEBERNAHME_EINHEITEN[@]} - $#))
	make_test
	ist "$name: gelaufen" "$(anders_im_plan uebernommen)" "$([ $# -eq 0 ] || printf '%s=gelaufen ' "$@" | sed 's/ $//')"
	ist "$name: keine Stichprobe in der Ausgabe" "$(grep -ci stichprobe <<<"$AUS" || true)" 0
	ist "$name: Zahl der uebernommenen" "$(grep -c \
		"^stempel: $n von ${#UEBERNAHME_EINHEITEN[@]} stempelbaren Einheiten uebernommen\$" <<<"$AUS" || true)" 1
}

# stempel_zurueck: stempel/ mit einem passenden Stempel jeder Einheit; die Eingaenge sind die von uebernahme_faelle.
stempel_zurueck() {
	rm -rf "$t/stempel"
	cp -R "$tmp/alle-stempel" "$t/stempel"
}

# uebernahme_faelle: der Plan ueber alle Einheiten mit passendem Stempel (ADR-0210). Laeuft in einer Subshell.
uebernahme_faelle() {
	local satz="" datei s inhalt vorher wahl form
	local -a fahrend=()
	local -a UEBERNAHME_EINHEITEN=(fixtures-architecture-check fixtures-coverage-check fixtures-e2e-report-selbsttest
		fixtures-integration-probe fixtures-lokaler-stempel-probe fixtures-solid-check fixtures-spec-abdeckung-selbsttest fixtures-stempel-probe
		fixtures-umzugsbilanz "$kennung")
	baum
	for datei in "${ZELLEN_DATEIEN[@]}"; do
		mkdir -p "$t/$(dirname "$datei")"
		[ -e "$t/$datei" ] || printf '# %s\n' "$datei" >"$t/$datei"
	done
	for s in architecture-fixtures coverage-fixtures e2e-report-selbsttest integration-probe lokaler-stempel-probe solid-fixtures \
		spec-abdeckung-selbsttest stempel-probe umzugsbilanz-fixtures; do
		stellvertreter "$t/tools/repo/$s.sh" "$tmp"
	done
	bash "$t/tools/repo/stempel.sh" werte "$l"
	plan_ist "Uebernahme, kein Stempel" "${UEBERNAHME_EINHEITEN[@]}"
	for s in "${UEBERNAHME_EINHEITEN[@]}"; do
		[ "$s" != "$kennung" ] || continue
		satz_lauf "$s" 0
		satz="$s" satz_ist "Uebernahme, erster Lauf $s" 0 ja ja "stempel: $s gelaufen PASS"
	done
	cp -R "$t/stempel" "$tmp/alle-stempel"

	plan_ist "Uebernahme, alle Stempel passen"
	vorher="$(cat "$l/plan")"
	for s in "${UEBERNAHME_EINHEITEN[@]}"; do
		[ "$s" != "$kennung" ] || continue
		satz_lauf "$s" 0
		satz="$s" satz_ist "Uebernahme, alle Stempel passen, $s" 0 nein ja "stempel: $s uebernommen PASS"
	done
	for inhalt in 1 2 3 4 5 6; do
		printf '%s\n' "$inhalt" >"$t/docs/Seite.md"
		plan_ist "Uebernahme, Datei unter docs/ mit Inhalt $inhalt"
		ist "Uebernahme, Datei unter docs/ mit Inhalt $inhalt: Plan gleich" "$(cat "$l/plan")" "$vorher"
	done

	# Ein und zwei passende Stempel; die uebrigen Einheiten haben keinen.
	for wahl in fixtures-umzugsbilanz "$kennung" "fixtures-umzugsbilanz $kennung" \
		"fixtures-solid-check fixtures-umzugsbilanz"; do
		stempel_zurueck
		fahrend=()
		for s in "${UEBERNAHME_EINHEITEN[@]}"; do
			case " $wahl " in *" $s "*) ;; *) fahrend+=("$s") && rm -f "$t/stempel/$s" "$t/stempel/$s".* ;; esac
		done
		plan_ist "Uebernahme, allein Stempel $wahl" "${fahrend[@]}"
	done

	# Je ein Eingang geaendert, danach beide; ein geaenderter Eingang faehrt auch neben STICHPROBE.
	stempel_zurueck
	cp "$t/blf-testing/Quelle.kt" "$tmp/quelle"
	printf 'geaendert\n' >>"$t/blf-testing/Quelle.kt"
	plan_ist "Uebernahme, Eingang der Test-Einheit geaendert" "$kennung"
	stempel_zurueck
	cp "$tmp/quelle" "$t/blf-testing/Quelle.kt"
	printf '# geaendert\n' >>"$t/tools/repo/e2e-lauf.sh"
	plan_ist "Uebernahme, Eingang eines Satzes geaendert" fixtures-e2e-report-selbsttest
	printf 'geaendert\n' >>"$t/blf-testing/Quelle.kt"
	plan_ist "Uebernahme, beide Eingaenge geaendert" fixtures-e2e-report-selbsttest "$kennung"
	stempel_zurueck
	make_test fixtures-umzugsbilanz
	ist "Geaenderte Eingaenge neben STICHPROBE" "$(anders_im_plan uebernommen)" \
		"fixtures-e2e-report-selbsttest=gelaufen fixtures-umzugsbilanz=stichprobe $kennung=gelaufen"

	# STICHPROBE mit einer Kennung ohne passenden Stempel: Exit 2, kein Plan, der Abschluss endet mit 2.
	stempel_zurueck
	rm "$t/stempel/fixtures-solid-check"
	for form in "Satz ohne Stempel|fixtures-solid-check" "Test-Einheit mit geaendertem Eingang|$kennung" \
		"unbekannte Kennung|fixtures-fremd" "passende neben unpassender|fixtures-umzugsbilanz,fixtures-solid-check"; do
		make_test "${form#*|}"
		ist "STICHPROBE, ${form%|*}: Exit von plan und abschluss, Plan" \
			"$RC $RC_ABSCHLUSS $([ -e "$l/plan" ] && echo ja || echo nein)" "2 2 nein"
		ist "STICHPROBE, ${form%|*}: Meldung" "$(grep -c "${form##*[|,]} hat keinen passenden Stempel" <<<"$AUS" || true)" 1
	done
	cp "$tmp/quelle" "$t/blf-testing/Quelle.kt"
	sed -i '$d' "$t/tools/repo/e2e-lauf.sh"

	# Je Einheit ein Stempel, der fehlt oder dessen Form nicht gilt.
	for s in "$kennung" fixtures-umzugsbilanz; do
		for form in "fehlt|" "ohne PASS|s/^ergebnis PASS\$/ergebnis FAIL/" "fremdes Feld|\$a frei"; do
			stempel_zurueck
			if [ -n "${form#*|}" ]; then sed -i "${form#*|}" "$t/stempel/$s"; else rm "$t/stempel/$s"; fi
			plan_ist "Uebernahme, Stempel $s: ${form%|*}" "$s"
		done
	done
}

# Mutationen von stempel.sh, je Zeile `<Name>|<sed-Ausdruck>` (SPEC-513 Anm. 6 Nr. 10): Die Kernprobe endet mit 1, und
# die Rezeptzeile von make stempel-probe faehrt keinen Satz und laesst den Stempel stehen.
KERN_MUTATIONEN='vergleich-fehlt|s/ \[ "$STEMPEL_HASH" = "$hash" \]; then/ true; then/
eingang-ohne-stempel|/\[fixtures-stempel-probe\]="/,/"$/s/tools\/repo\/stempel\.sh"/"/
summen-fehlen|s/ "${ART\[$pfad\]}" "${SUMME\[$pfad\]}")/ "${ART[$pfad]}")/
summen-und-selbstprobe-fehlen|s/ "${ART\[$pfad\]}" "${SUMME\[$pfad\]}")/ "${ART[$pfad]}")/;s/^selbstprobe() {$/&\n\treturn 0/
exit-1-ist-pass|s/ 1) status=FAIL ;; \*) status=ERROR ;; esac/ 1) status=PASS ;; *) status=ERROR ;; esac/
exit-verworfen|s/^\tbash "$root\/${SATZ_LAUF\[$kennung\]}" || rc=$?/\tbash "$root\/${SATZ_LAUF[$kennung]}" || true/
fail-endet-mit-0|s/^\tFAIL) exit 1 ;;/\tFAIL) exit 0 ;;/
error-endet-mit-0|s/ = stichprobe \] && exit 1 || exit 2 ;;/ = stichprobe ] \&\& exit 1 || exit 0 ;;/
fremder-exit-ist-pass|s/ 1) status=FAIL ;; \*) status=ERROR ;; esac/ 1) status=FAIL ;; 2) status=ERROR ;; *) status=PASS ;; esac/
alter-stempel-bleibt|s/^\t\t\tloeschen "$kennung" "$entscheidung" "$hash" "ist $status"/\t\t\t:/
rote-stichprobe-endet-mit-0|s/^\tFAIL) exit 1 ;;/\tFAIL) [ "$entscheidung" = stichprobe ] \&\& exit 0 || exit 1 ;;/'

# rezeptzeile: die Zeile der Kernprobe in repo.mk im Baum $t; Exit in $RC, Marke in $MARKE, Stempel gegen $tmp/alt.
rezeptzeile() {
	RC=0 MARKE=nein
	rm -f "$tmp/marke"
	(cd "$t" && bash tools/repo/stempel-kernprobe.sh && bash tools/repo/stempel.sh satz fixtures-stempel-probe) \
		>/dev/null 2>&1 || RC=$?
	[ ! -e "$tmp/marke" ] || MARKE="$(<"$tmp/marke")"
}

# kern_mutante <Name> <sed-Ausdruck>: laeuft in einer Subshell mit eigenem $tmp; `intakt` faehrt ohne Mutation.
kern_mutante() {
	local satz=fixtures-stempel-probe
	baum
	cp "$wurzel/tools/repo/stempel-kernprobe.sh" "$t/tools/repo/stempel-kernprobe.sh"
	printf '#\n' >"$t/tools/repo/gradle.sh"
	stellvertreter "$t/tools/repo/stempel-probe.sh" "$tmp"
	satz_lauf "$satz" 0
	cp "$t/stempel/$satz" "$tmp/alt"
	if [ "$1" = intakt ]; then
		printf '# geaendert\n' >>"$t/tools/repo/stempel.sh"
		rezeptzeile
		ist "Kernprobe $1: Exit, Satz gefahren" "$RC $MARKE" "0 stempel-probe.sh"
		return 0
	fi
	sed -e "$2" "$wurzel/tools/repo/stempel.sh" >"$t/tools/repo/stempel.sh"
	ist "Kernprobe, Mutation $1 greift" \
		"$(cmp -s "$wurzel/tools/repo/stempel.sh" "$t/tools/repo/stempel.sh" && echo nein || echo ja)" ja
	rezeptzeile
	ist "Kernprobe, Mutation $1: Exit, Satz gefahren" "$RC $MARKE" "1 nein"
	ist "Kernprobe, Mutation $1: Stempel bytegleich" \
		"$(cmp -s "$t/stempel/$satz" "$tmp/alt" && echo ja || echo nein)" ja
}

# nebenher <Name> <Funktion> [<Argument>]...: faehrt die Funktion in einer Subshell mit eigenem $tmp und legt ihre
# Zaehler ab; ohne Zaehler ist der Aufbau gescheitert.
nebenher() {
	local name="$1"
	shift
	NEBENHER+=("$name")
	mkdir "$tmp/n-$name"
	(
		tmp="$tmp/n-$name" faelle=0 fehler=0
		"$@"
		printf '%s %s\n' "$faelle" "$fehler" >"$tmp/zaehler"
	) &
}

NEBENHER=()
for s in "${ZELLEN_SAETZE[@]}"; do nebenher "$s" zellen "$s"; done
nebenher uebernahme uebernahme_faelle
nebenher intakt kern_mutante intakt
while IFS='|' read -r name ausdruck; do
	nebenher "$name" kern_mutante "$name" "$ausdruck"
done <<<"$KERN_MUTATIONEN"
wait
for name in "${NEBENHER[@]}"; do
	[ -s "$tmp/n-$name/zaehler" ] || { echo "stempel-probe: $name ohne Ergebnis" >&2; exit 2; }
	read -r n_faelle n_fehler <"$tmp/n-$name/zaehler"
	faelle=$((faelle + n_faelle)) fehler=$((fehler + n_fehler))
done

echo "stempel-probe: $faelle Faelle, $fehler anders als erwartet"
[ "$fehler" -eq 0 ] || exit 1
