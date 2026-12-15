#!/usr/bin/env bash
# stempel-probe.sh — Faelle der Berichts- und Mess-Zweige von tools/repo/stempel.sh fuer die Testkit-Einheiten und
# die gemessenen Einheiten (ADR-0094, ADR-0099; LH-FA-21, LH-QA-19).
# Aufruf: stempel-probe.sh
# Zusage: Je Fall liegt eine Kopie von stempel.sh in einem temporaeren git-Baum mit einer Testkit-Einheit (test-blf-
# testing-jdk21). `plan` uebernimmt die Einheit allein, wenn zum Stempel mit gleichem Hash beide Berichtsdateien als
# reguelaere Dateien liegen und der Kopf der JSON PASS nennt (bericht_vorhanden). `abschluss` legt den frischen
# Bericht nach PASS neben den Stempel, macht ein PASS ohne Bericht zu ERROR (bericht_status), vergleicht den Bericht
# der Stichprobe Byte fuer Byte (cmp), loescht bei einer Abweichung Stempel und Berichtsdateien und schreibt herkunft
# und build/reports/contract-test/. `check` weist jede Berichtsdatei ab, deren Stempel, zweite Datei oder Kopf PASS
# fehlt, oder die keiner Testkit-Einheit gehoert. Die Einheit ist zugleich gemessen (Uebersetzungsziel 21): `plan`
# uebernimmt sie allein mit stempel/<Kennung>.abdeckung zum Hash des Stempels (messung_vorhanden), `abschluss` legt die
# Textform aus <arbeit>/abdeckung.txt mit Kopf neben den Stempel, auch in der Stichprobe, macht ein PASS ohne Textform
# zu ERROR und schreibt build/stempel/abdeckung/herkunft; `check` weist eine Messdatei ohne Stempel, mit fremdem Kopf,
# fremder Zeile, ohne Byte-Ordnung oder einer nicht gemessenen Einheit ab. Jeder Fall prueft Exit UND einen Satz der
# Ausgabe oder den Zustand von stempel/. Fehlabschluesse vergleichen die vollstaendige alte Gruppe und die Herkunft des
# aktuellen Laufs. Die Fixture-Faelle halten die Git-Daten des Aufrufers und die Dateigrenze des Satzes.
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

# stempel_hash <hash>: stempel/<kennung> mit dem Hash und die Messdatei der Einheit dazu.
stempel_hash() {
	printf 'format 1\neinheit %s\nhash %s\nergebnis PASS\n' "$kennung" "$1" >"$t/stempel/$kennung"
	messung "$kennung" "$1" "$text_a"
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

# plan_entscheidung: die Entscheidung des Plans fuer die Einheit; bei so wenigen Einheiten mit passendem Stempel waehlt
# die Stichprobe jede, `stichprobe` heisst darum hier: der Stempel passt.
plan_entscheidung() {
	local e
	bash "$t/tools/repo/stempel.sh" plan "$l" >/dev/null
	e="$(awk -F '\t' -v k="$kennung" '$1 == k { print $4 }' "$l/plan")"
	echo "${e/stichprobe/uebernommen}"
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
ist "plan: der Stempel selbst bleibt vier Zeilen" "$(wc -l <"$t/stempel/$kennung")" 4
rm "$t/stempel/$kennung.bericht.json"
berichte "$json_a"
rm "$t/stempel/$kennung.abdeckung"
plan_fall "plan: gemessene Einheit ohne Messdatei faehrt" gelaufen
messung "$kennung" "$(printf '%064d' 7)" "$text_a"
plan_fall "plan: Messdatei mit anderem Hash faehrt" gelaufen
messung "$kennung" "$h" "$text_a"
plan_fall "plan: Messdatei mit dem Hash des Stempels wird uebernommen" uebernommen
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
abschluss 0
ist "abschluss Stichprobe, Messung weicht ab: Exit" "$RC" 0
ist "abschluss Stichprobe, Messung weicht ab: Messdatei neu" "$(tail -n 1 "$t/stempel/$kennung.abdeckung")" "$text_b"
vorhanden "abschluss Stichprobe, Messung weicht ab: Stempel bleibt" "stempel/$kennung" ja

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
	printf 'format 1\neinheit %s\nhash %s\nergebnis PASS\n' "$iam" "$h" >"$t/stempel/$iam"
	messung "$iam" "$h" "$text_a"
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
	alt="$t/stempel/test-unbeteiligt-jdk21"
	printf 'format 1\neinheit test-unbeteiligt-jdk21\nhash %s\nergebnis PASS\n' "$h" >"$alt"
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
vorhanden "blockierter Entzug: unbeteiligte Einheit ohne Vormerkung" "$entzug/test-unbeteiligt-jdk21" nein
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
messung "$kennung" "$(printf '%064d' 7)" "$text_a"
check_fall "check: Messdatei mit anderem Hash als der Stempel" 1 "nicht der Hash des Stempels"
check_baum
messung "$kennung" "$h" "$text_a frei"
check_fall "check: Messdatei mit fremdem Feld" 1 "keine Klasse mit ausgefuehrter Probe"
check_baum
messung "$kennung" "$h" "klasse 0123456789abcdef io/github/pt9912/openiam/A 0000"
check_fall "check: Messdatei mit einer Klasse ohne ausgefuehrte Probe" 1 "keine Klasse mit ausgefuehrter Probe"
check_baum
messung "$kennung" "$h" "klasse 0123456789abcdef io/github/pt9912/openiam/B 1
$text_a"
check_fall "check: Messdatei ausser Byte-Ordnung" 1 "nicht in Byte-Ordnung"
check_baum
printf '%s\n' test-blf-testing-jdk25 >>"$t/build/stempel/einheiten"
printf 'format 1\neinheit test-blf-testing-jdk25\nhash %s\nergebnis PASS\n' "$h" >"$t/stempel/test-blf-testing-jdk25"
messung test-blf-testing-jdk25 "$h" "$text_a"
check_fall "check: Messdatei einer nicht gemessenen Einheit" 1 "keiner gemessenen Einheit"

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

echo "stempel-probe: $faelle Faelle, $fehler anders als erwartet"
[ "$fehler" -eq 0 ] || exit 1
