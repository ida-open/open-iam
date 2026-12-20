#!/usr/bin/env bash
# contract-test-probe.sh — Proben der Exit-Zweige von tools/repo/contract-test.sh (SPEC-081, SPEC-121 Nr. 4; LH-FA-21).
# Aufruf: contract-test-probe.sh
# Zusage: Je Fall liegt eine Kopie von contract-test.sh in einem temporaeren Baum mit dem, was tools/repo/stempel.sh
# abschluss hinterlaesst: je Modul des Testkits (blf-testing, open-iam-testing) der Bericht unter
# build/reports/contract-test/<modul>/, herkunft und laufstatus daneben und stempel/<Kennung>. Ein Fall prueft den Exit des
# Skripts UND einen Satz seiner Ausgabe, damit er nicht aus dem falschen Grund gruen ist, und wo er eine Zahl nennt, die
# Zahl der testcase im zusammengefuehrten JUnit XML. Die Faelle decken beide Module mit Fall, ein Modul ohne Fall (je
# Modul), ein Modul rot (je Modul), einen Fall mit art ERROR neben einem roten Modul, einen Bericht mit
# unbekanntem Status und ohne Kopf, den fehlenden Bericht je Modul (JSON oder XML fehlt), einen Bericht ohne herkunft,
# jede Entscheidung (gelaufen, stichprobe, uebernommen, nicht-stempelbar), das Ergebnis einer Einheit neben einem Bericht
# PASS, einen Hash der Zeile ungleich dem Stempel, einen fehlenden Stempel, eine fehlende und eine ungueltige Zeile von
# herkunft. Ohne erfolgreichen laufstatus sind auch vorhandene PASS-Berichte kein aktueller Summennachweis.
# Der Katalogabgleich liest je fehlenden Driven Port sowie Fehler der Linie, Kennung, Fallfolge und des Verzeichnisses.
# Exit 0: jeder Fall wie erwartet. Exit 1: mindestens ein Fall anders. Exit 2: der Aufbau scheitert.
# Grenze: Die gestellten Dateien ersetzen den Lauf von make test; ob stempel.sh den Bericht ablegt, uebernimmt und in
# der Stichprobe vergleicht und ob die Test-Tasks ihn schreiben, belegt allein make test.
set -euo pipefail

wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
tmp="$(mktemp -d)"
fehler=0
faelle=0
# Exit 1 gilt allein einem roten Fall; jeder andere Abbruch ist ein Aufbau-Fehler mit Exit 2.
trap 'rc=$?; rm -rf "$tmp"; [ "$rc" -eq 0 ] && exit 0; [ "$rc" -eq 1 ] && [ "$fehler" -gt 0 ] && exit 1
	echo "contract-test-probe: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT

mkdir -p "$tmp/tools/repo/ports"
cp "$wurzel/tools/repo/contract-test.sh" "$tmp/tools/repo/contract-test.sh"
cp "$wurzel/tools/repo/ports/"{driven.tsv,module.tsv,driving.tsv,katalogpruefung.awk} "$tmp/tools/repo/ports/"
soll="$tmp/tools/repo/ports"

# Je Driven Port steht ein gestellter Fall, je Modulvertrag die Pflichtfälle.
basis() {
	awk -F '\t' -v linie="$1" -v ausgabe="$2" '
		/^#/ || $1 != linie { next }
		{
			katalog = NF == 4 ? "module" : "driven"
			n = split(NF == 4 ? $4 : "PROBE-01", ids, " ")
			faelle = ""
			for (i = 1; i <= n; i++) {
				faelle = faelle (i == 1 ? "" : " ") $2 "/" ids[i] "/probe"
				if (ausgabe == "befunde") {
					printf "{\"ruleId\":\"%s\",\"portId\":\"%s\",\"modul\":\"probe\",\"ergebnis\":\"PASS\"},\n", ids[i], $2
				}
			}
			if (ausgabe == "kataloge") {
				printf "{\"katalog\":\"%s\",\"portId\":\"%s\",\"faelle\":\"%s\"},\n", katalog, $2, faelle
			}
		}
	' "$soll/driven.tsv" "$soll/module.tsv"
}

hash_blf="$(printf 'a%.0s' {1..64})"
hash_iam="$(printf 'b%.0s' {1..64})"
hash_fremd="$(printf 'c%.0s' {1..64})"

# schreibe <modul> <Bericht>: JSON und XML des Moduls mit einem testcase je Befund.
schreibe() {
	local ziel="$tmp/build/reports/contract-test/$1" basis="" befunde zusatz="" lokal="" port
	case "$1" in
	blf-testing) port=business-logic-runtime ;;
	open-iam-testing) port=driving-adapter ;;
	esac
	[ -n "$2" ] || return 0
	mkdir -p "$ziel"
	if [ "${OHNE_KATALOG:-}" != "$1" ]; then
		basis="$(basis "$1" befunde)"
		zusatz="$(basis "$1" kataloge)"
	fi
	befunde="$(grep '^{"ruleId"' <<<"$2" || true)"
	if [ -n "$befunde" ]; then
		lokal="$(awk -F '"' '{printf "%s%s/%s/%s", (NR > 1 ? " " : ""), $8, $4, $12}' <<<"$befunde")"
		zusatz="$zusatz${zusatz:+$'\n'}{\"katalog\":\"driving\",\"portId\":\"$port\",\"faelle\":\"$lokal\"},"
	fi
	if [ -n "$basis" ]; then
		befunde="$basis${befunde:+$'\n'}$befunde"
	fi
	{
		head -1 <<<"$2"
		sed '$s/,$//' <<<"$befunde"
		printf '],"kataloge":[\n'
		sed '$s/,$//' <<<"$zusatz"
		printf ']}\n'
	} >"$ziel/contract-test.json"
	{
		echo '<testsuite name="contract-test">'
		grep '^{"ruleId"' <<<"$befunde" |
			sed -e 's/^{"ruleId":"\([^"]*\)".*"art":"ERROR".*/  <testcase name="\1"><error message="x"\/><\/testcase>/' \
				-e 's/^{"ruleId":"\([^"]*\)".*"ergebnis":"FAIL".*/  <testcase name="\1"><failure message="x"\/><\/testcase>/' \
				-e 's/^{"ruleId":"\([^"]*\)".*/  <testcase name="\1"\/>/' || true
		echo '</testsuite>'
	} >"$ziel/contract-test.xml"
}

# kopf <Status> <Befund>...: ein Bericht, je Befund eine Zeile.
kopf() {
	local status="$1" befunde="" b
	shift
	for b in "$@"; do befunde="$befunde${befunde:+,$'\n'}$b"; done
	printf '{"gate":"contract-test","status":"%s","befunde":[\n%s\n]}' "$status" "$befunde"
}
pass='{"ruleId":"X-01","portId":"business-logic-runtime","modul":"probe","ergebnis":"PASS"}'
pass2='{"ruleId":"Y-01","portId":"driving-adapter","modul":"probe","ergebnis":"PASS"}'
fail='{"ruleId":"X-02","portId":"business-logic-runtime","modul":"probe","ergebnis":"FAIL"}'
fail2='{"ruleId":"Y-02","portId":"driving-adapter","modul":"probe","ergebnis":"FAIL"}'
nicht='{"ruleId":"Y-03","portId":"driving-adapter","modul":"probe","ergebnis":"FAIL","art":"ERROR"}'

# fall <Name> <erwarteter Exit> <Satz der Ausgabe> <Bericht blf-testing oder leer> <Bericht open-iam-testing oder leer>
# [<tests>/<failures>/<errors> des zusammengefuehrten XML]. Die Umgebung des Falls bestimmt, was stempel.sh
# hinterlaesst: E_BLF und E_IAM sind `<Entscheidung> <Ergebnis>` der Zeile von herkunft (Vorgabe `gelaufen PASS`);
# HASH_BLF ersetzt den Hash der Zeile von blf-testing; OHNE_STEMPEL nennt die Module ohne stempel/<Kennung>;
# OHNE_ZEILE nennt das Modul ohne Zeile in herkunft; OHNE_HERKUNFT=1 laesst die Datei weg; ZEILE_BLF ersetzt die Zeile
# von blf-testing; OHNE_DATEI nennt eine Berichtsdatei unter build/reports/contract-test/, die fehlt; $ALT ist ein Bericht eines frueheren Laufs (JSON und XML je Modul und zusammengefuehrt).
fall() {
	local name="$1" erwartet="$2" satz="$3" blf="$4" iam="$5" zahl="${6:-}" rc=0 ausgabe xml kopf d m
	local e_blf="${E_BLF:-gelaufen PASS}" e_iam="${E_IAM:-gelaufen PASS}" h_blf="${HASH_BLF:-$hash_blf}"
	faelle=$((faelle + 1))
	[ "${e_blf%% *}" != nicht-stempelbar ] || h_blf=-
	rm -rf "$tmp/build" "$tmp/stempel"
	mkdir -p "$tmp/build/reports/contract-test" "$tmp/stempel"
	if [ -n "${ALT:-}" ]; then
		mkdir -p "$tmp/build/reports/contract-test/blf-testing" "$tmp/build/reports/contract-test/open-iam-testing"
		for d in "" blf-testing/ open-iam-testing/; do
			printf '%s\n' "$ALT" >"$tmp/build/reports/contract-test/${d}contract-test.json"
			printf '%s\n' "$ALTXML" >"$tmp/build/reports/contract-test/${d}contract-test.xml"
		done
	fi
	schreibe blf-testing "$blf"
	schreibe open-iam-testing "$iam"
	if [ "${OHNE_HERKUNFT:-}" != 1 ]; then
		{
			[ "${OHNE_ZEILE:-}" = blf-testing ] || echo "${ZEILE_BLF:-blf-testing test-blf-testing-jdk21 ${e_blf% *} $h_blf ${e_blf#* }}"
			[ "${OHNE_ZEILE:-}" = open-iam-testing ] ||
				echo "open-iam-testing test-open-iam-testing-jdk21 ${e_iam% *} $hash_iam ${e_iam#* }"
		} >"$tmp/build/reports/contract-test/herkunft"
	fi
	if [ "${LAUFSTATUS:-0}" != fehlt ]; then
		printf '%s\n' "${LAUFSTATUS:-0}" >"$tmp/build/reports/contract-test/laufstatus"
	fi
	if [ "${ENTZUG_OFFEN:-0}" = 1 ]; then
		mkdir -p "$tmp/build/stempel/entzug"
		: >"$tmp/build/stempel/entzug/test-blf-testing-jdk21"
	fi
	[ -z "${OHNE_DATEI:-}" ] || rm -f "$tmp/build/reports/contract-test/$OHNE_DATEI"
	for m in blf-testing:$hash_blf open-iam-testing:$hash_iam; do
		case " ${OHNE_STEMPEL:-} " in *" ${m%%:*} "*) continue ;; esac
		printf 'format 1\neinheit test-%s-jdk21\nhash %s\nergebnis PASS\n' "${m%%:*}" "${m##*:}" \
			>"$tmp/stempel/test-${m%%:*}-jdk21"
	done
	if [ -n "${KATALOG_PROBE:-}" ]; then
		local datei="$tmp/build/reports/contract-test/${KATALOG_LINIE:-blf-testing}/contract-test.json"
		sed "$KATALOG_PROBE" "$datei" >"$tmp/geaendert"
		mv "$tmp/geaendert" "$datei"
	fi
	ausgabe="$(bash "$tmp/tools/repo/contract-test.sh" 2>&1)" || rc=$?
	xml="$tmp/build/reports/contract-test/contract-test.xml"
	if [ "$rc" -ne "$erwartet" ]; then
		echo "contract-test-probe: $name: Exit $rc, erwartet $erwartet: $ausgabe" >&2
		fehler=$((fehler + 1))
	elif ! grep -qF -- "$satz" <<<"$ausgabe"; then
		echo "contract-test-probe: $name: Ausgabe ohne \"$satz\": $ausgabe" >&2
		fehler=$((fehler + 1))
	elif [ -n "$zahl" ]; then
		local anzahl
		anzahl=$(( $(basis blf-testing befunde | wc -l) + $(basis open-iam-testing befunde | wc -l) + ${zahl%%/*} ))
		kopf="tests=\"$anzahl\" failures=\"$(cut -d/ -f2 <<<"$zahl")\" errors=\"${zahl##*/}\""
		if ! grep -qF -- "<testsuite name=\"contract-test\" $kopf>" "$xml" ||
			[ "$(grep -c '<testcase' "$xml" || true)" != "$anzahl" ]; then
			echo "contract-test-probe: $name: XML ohne $kopf oder mit anderer Zahl testcase: $(head -2 "$xml")" >&2
			fehler=$((fehler + 1))
		fi
	fi
	if { [ "${LAUFSTATUS:-0}" != 0 ] || [ "${ENTZUG_OFFEN:-0}" = 1 ]; } &&
		{ [ -e "$xml" ] || [ -e "${xml%.xml}.json" ]; }; then
		echo "contract-test-probe: $name: Summenbericht ohne erfolgreichen Testabschluss" >&2
		fehler=$((fehler + 1))
	fi
}

fall "beide Module PASS, gelaufen" 0 "Status PASS" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")" 2/0/0
E_BLF="uebernommen PASS" E_IAM="uebernommen PASS" fall "beide Module uebernommen" 0 \
	"blf-testing uebernommen; open-iam-testing uebernommen" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")" 2/0/0
E_BLF="stichprobe PASS" E_IAM="uebernommen PASS" fall "Stichprobe neben uebernommen" 0 \
	"blf-testing stichprobe; open-iam-testing uebernommen" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")" 2/0/0
E_BLF="nicht-stempelbar PASS" OHNE_STEMPEL=blf-testing fall "nicht stempelbar ohne Stempel" 0 \
	"blf-testing nicht-stempelbar" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")" 2/0/0
OHNE_KATALOG=open-iam-testing fall "open-iam-testing ohne Fall" 2 "identity-source fehlt" "$(kopf PASS "$pass")" "$(kopf ERROR)"
OHNE_KATALOG=blf-testing fall "blf-testing ohne Fall" 2 "secret fehlt" "$(kopf ERROR)" "$(kopf PASS "$pass2")"
E_IAM="gelaufen FAIL" fall "Bericht PASS, Ergebnis der Einheit FAIL" 1 "ein Test des Testkits ist rot" \
	"$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
E_BLF="gelaufen FAIL" fall "blf-testing rot" 1 '"ruleId":"X-02"' "$(kopf FAIL "$pass" "$fail")" "$(kopf PASS "$pass2")" 3/1/0
E_IAM="stichprobe FAIL" fall "open-iam-testing rot in der Stichprobe" 1 '"ruleId":"Y-02"' "$(kopf PASS "$pass")" \
	"$(kopf FAIL "$pass2" "$fail2")" 3/1/0
fall "open-iam-testing rot, Ergebnis der Einheit PASS" 1 '"ruleId":"Y-02"' "$(kopf PASS "$pass")" "$(kopf FAIL "$fail2")" 2/1/0
E_BLF="gelaufen FAIL" OHNE_KATALOG=open-iam-testing fall "Modul rot neben Modul ohne Fall" 2 \
	"identity-source fehlt" "$(kopf FAIL "$fail")" "$(kopf ERROR)"
E_BLF="gelaufen FAIL" E_IAM="gelaufen ERROR" fall "Modul rot, anderes mit nicht beobachtbarem Fall" 2 \
	"Status ERROR ist weder PASS noch FAIL" "$(kopf FAIL "$pass" "$fail")" "$(kopf ERROR "$nicht")" 3/1/1
fall "Status unbekannt" 2 "Status XYZ ist weder PASS noch FAIL" "$(kopf PASS "$pass")" "$(kopf XYZ "$pass2")"
fall "Bericht ohne Kopf" 2 "ist weder PASS noch FAIL" '{"befunde":[]}' "$(kopf PASS "$pass2")"
E_IAM="gelaufen ERROR" fall "kein Bericht von open-iam-testing" 2 "kein Bericht des Moduls open-iam-testing" \
	"$(kopf PASS "$pass")" ""
fall "kein Bericht von blf-testing" 2 "kein Bericht des Moduls blf-testing" "" "$(kopf PASS "$pass2")"
E_BLF="gelaufen ERROR" E_IAM="gelaufen ERROR" fall "kein Bericht" 2 "kein Bericht des Moduls blf-testing" "" ""
OHNE_DATEI=open-iam-testing/contract-test.xml fall "XML von open-iam-testing fehlt" 2 \
	"kein Bericht des Moduls open-iam-testing" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
OHNE_DATEI=blf-testing/contract-test.json fall "JSON von blf-testing fehlt" 2 \
	"kein Bericht des Moduls blf-testing" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
HASH_BLF="$hash_fremd" fall "Hash der Zeile ungleich dem Stempel" 2 "ist nicht der von stempel/test-blf-testing-jdk21" \
	"$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
E_BLF="gelaufen FAIL" OHNE_STEMPEL=open-iam-testing fall "Modul rot, Stempel des anderen vom roten Lauf geloescht" 1 \
	'"ruleId":"X-02"' "$(kopf FAIL "$pass" "$fail")" "$(kopf PASS "$pass2")" 3/1/0
E_BLF="uebernommen PASS" OHNE_STEMPEL=blf-testing fall "uebernommen ohne Stempel" 2 \
	"ist nicht der von stempel/test-blf-testing-jdk21" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
OHNE_ZEILE=open-iam-testing fall "Zeile von open-iam-testing fehlt in herkunft" 2 \
	"nennt das Modul open-iam-testing nicht genau einmal" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
E_BLF="uebernommen FAIL" fall "uebernommen mit Ergebnis FAIL" 2 "ist ungueltig" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
E_BLF="eigenmaechtig PASS" fall "unbekannte Entscheidung" 2 "ist ungueltig" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
ZEILE_BLF="blf-testing test-blf-testing-jdk21 gelaufen $hash_blf PASS zuviel" fall "Zeile mit fuenftem Feld" 2 \
	"ist ungueltig" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
OHNE_HERKUNFT=1 fall "Bericht ohne herkunft" 2 "herkunft fehlt" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
ALT="$(kopf PASS "$pass")" ALTXML='<testsuite name="contract-test" tests="1" failures="0" errors="0">
  <testcase name="alt"/>
</testsuite>' OHNE_HERKUNFT=1 fall "Bericht eines frueheren Laufs" 2 "herkunft fehlt" "" ""

LAUFSTATUS=1 E_BLF="uebernommen PASS" E_IAM="uebernommen PASS" ALT="$(kopf PASS "$pass")" ALTXML='<testsuite/>' 	fall "roter Testabschluss mit zwei übernommenen PASS" 1 "aktueller Testabschluss ist fehlgeschlagen" 	"$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
LAUFSTATUS=fehlt ALT="$(kopf PASS "$pass")" ALTXML='<testsuite/>' 	fall "vorhandene Berichte ohne laufstatus" 2 "laufstatus fehlt" "" ""
LAUFSTATUS=2 fall "ungültiger laufstatus" 2 "laufstatus ist ungueltig" "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"

ENTZUG_OFFEN=1 ALT="$(kopf PASS "$pass")" ALTXML='<testsuite/>' \
	fall "offener Belegentzug mit vorhandenem PASS" 2 "offener Belegentzug" \
	"$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"

valid_blf="$(kopf PASS "$pass")"
valid_iam="$(kopf PASS "$pass2")"
while IFS=$'\t' read -r linie id name; do
	[[ $linie != \#* ]] || continue
	KATALOG_LINIE="$linie" KATALOG_PROBE="/^{\"katalog\":\"driven\",\"portId\":\"$id\"/d" \
		fall "OWN-ADAPTER-05 $name" 2 "$id fehlt ($name)" "$valid_blf" "$valid_iam"
done <"$soll/driven.tsv"

KATALOG_PROBE='/^{"katalog":"driven","portId":"secret",/s|"faelle":"[^"]*"|"faelle":""|' \
	fall "Driven-Katalog ohne Fall" 2 "secret ohne Fall" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"driven","portId":"secret",/s/"secret"/"fremd"/' \
	fall "fremde Driven-Kennung" 2 "fremd hat keine Kennung" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"driven","portId":"secret",/p' \
	fall "doppelter Driven-Katalog" 2 "secret ist doppelt registriert" "$valid_blf" "$valid_iam"
KATALOG_PROBE=$'/^{"katalog":"driven","portId":"secret",/s|secret/PROBE-01/probe|& secret/PROBE-01/zweiter|\n/^{"ruleId":"PROBE-01","portId":"secret",/{p;s/"probe"/"zweiter"/;}' \
	fall "dieselbe Fixture mit zwei Adapterkennungen" 2 "secret führt Fixture PROBE-01 mehrfach" "$valid_blf" "$valid_iam"
KATALOG_PROBE= \/^{"katalog":"driven","portId":"secret",/s/}/,"weitereAdapter":"zweiter"}/\n/^{"ruleId":"PROBE-01","portId":"secret",/{p;s/"probe"/"zweiter"/;}' \
	fall "vollständiger zusätzlicher Lauf desselben Katalogs" 0 "Status PASS" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"driven","portId":"secret",/s/}/,"weitereAdapter":"zweiter"}/' \
	fall "fehlender Fall im zusätzlichen Lauf" 2 "secret/PROBE-01/zweiter weicht vom Fallbericht ab" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"driving","portId":"business-logic-runtime",/p' \
	fall "doppelter Driving-Katalog" 2 "business-logic-runtime ist doppelt registriert" "$valid_blf" "$valid_iam"
KATALOG_PROBE='s/business-logic-runtime/port-ohne-vertrag/g' \
	fall "unbekannte Driving-Kennung mit zugehörigem Befund" 2 "port-ohne-vertrag hat keine Kennung" "$valid_blf" "$valid_iam"
KATALOG_LINIE=open-iam-testing KATALOG_PROBE='/^{"katalog":"driven","portId":"identity-source",/s/identity-source/secret/g' \
	fall "Driven-Katalog in falscher Linie" 2 "secret gehört nach blf-testing/driven" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"module","portId":"rights-change-guard",/d' \
	fall "fehlender Modulvertrag" 2 "rights-change-guard fehlt" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"module","portId":"rights-change-guard",/p' \
	fall "doppelter Modulvertrag" 2 "rights-change-guard ist doppelt registriert" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"module","portId":"rights-change-guard",/s/"rights-change-guard"/"fremd"/' \
	fall "fremder Modulvertrag" 2 "fremd hat keine Kennung" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"module","portId":"calculated-value-preview",/s| calculated-value-preview/CVP-CT-01/probe||' \
	fall "fehlender Pflichtfall" 2 "calculated-value-preview ohne Pflichtfall CVP-CT-01" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"module","portId":"calculated-value-preview",/s|CVP-CT-01/probe|& calculated-value-preview/CVP-CT-01/probe|' \
	fall "doppelter Pflichtfall" 2 "calculated-value-preview führt Pflichtfall CVP-CT-01 mehrfach" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"module","portId":"rights-change-guard",/s/"module"/"driven"/' \
	fall "Modulvertrag im Driven-Verzeichnis" 2 "rights-change-guard gehört nach blf-testing/module" "$valid_blf" "$valid_iam"
KATALOG_PROBE='/^{"katalog":"driven","portId":"secret",/s|secret/PROBE-01|clock/PROBE-01|' \
	fall "Fall eines anderen Runners" 2 "secret führt den Fall PROBE-01 eines anderen Ports clock" "$valid_blf" "$valid_iam"

echo "contract-test-probe: $faelle Faelle, $fehler anders als erwartet"
[ "$fehler" -eq 0 ] || exit 1
