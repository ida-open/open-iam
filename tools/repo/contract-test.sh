#!/usr/bin/env bash
# contract-test.sh — das Gate `make contract-test` (SPEC-081, SPEC-299 Nr. 2, SPEC-121 Nr. 4; LH-FA-21).
# Aufruf: contract-test.sh
# Zusage: Das Gate faehrt nichts. Es liest den Bericht, den der Test ContractGateTest jedes Moduls des Testkits
# (blf-testing, open-iam-testing) im Test-Task von make test schreibt, entweder aus dem Lauf oder aus dem Stempel der
# Einheit (tools/repo/stempel.sh abschluss legt ihn nach build/reports/contract-test/<modul>/ als JSON und JUnit XML
# und schreibt herkunft und laufstatus daneben). Die Faelle jedes Ports laufen dort gegen deren vertragskonformes
# Testdouble. Dieses Skript verlangt je Modul beide Berichtsdateien und genau eine Zeile in herkunft, bei einem
# Ergebnis PASS der Einheit mit Entscheidung gelaufen, stichprobe oder uebernommen den Hash der Zeile als Hash von
# stempel/<Kennung>, und fuehrt die Berichte zu build/reports/contract-test/contract-test.json (gate, status,
# befunde[] mit ruleId, portId, modul, ergebnis, art, teil, exceptionId) und contract-test.xml zusammen. `status`
# folgt aus der Summe der Befunde, nicht aus dem Kopf eines Moduls: ERROR bei einem Befund mit art ERROR oder ohne
# jeden Befund, sonst FAIL bei einem Befund mit ergebnis FAIL, sonst PASS. Die Katalogprüfung vor dem Summenbericht
# vergleicht Driven-Ports und Modulverträge mit den geschlossenen Soll-Registern (SPEC-299). Ein Test des Testkits,
# der einen Fall unter eingespielter Verletzung nicht rot sieht, ist ein Befund.
# Ein aktueller laufstatus 1 ergibt Exit 1 ohne Summenbericht. Ein offener Belegentzug oder ein fehlender oder
# ungueltiger Status ergibt Exit 2.
# Exit 0: laufstatus 0, Bericht PASS und das Ergebnis jeder Einheit PASS. Exit 1: ein Fall FAIL, oder eine Einheit nicht PASS bei
# Bericht PASS. Exit 2: der Bericht oder die Zeile in herkunft eines Moduls fehlt, ein Hash passt nicht zum Stempel
# (bei einem Ergebnis nicht PASS einer Einheit gilt Exit 1), ein Bericht traegt keinen Status PASS, FAIL oder ERROR,
# der Abgleich der Kataloge scheitert oder der zusammengefuehrte Status ist ERROR (kein Fall lief, ein Fall war nicht
# beobachtbar — Frist oder nicht erreichbare Infrastruktur). Der schlechtere Zweig bestimmt den Exit.
# Probe der Zweige: tools/repo/contract-test-probe.sh (make contract-test-probe).
# Kopplung: die Liste `module` unten, Berichtspfad und Zeilenform von herkunft in tools/repo/stempel.sh (Funktion
# abschluss), je Modul ein ContractGateTest unter src/test, und die Ordnungskante `contract-test: | test` in repo.mk.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
bericht="$root/build/reports/contract-test"
json="$bericht/contract-test.json"
xml="$bericht/contract-test.xml"
module=(blf-testing open-iam-testing)

rm -f "$json" "$xml"
entzug="$root/build/stempel/entzug"
if [ -e "$entzug" ] || [ -L "$entzug" ]; then
	echo "contract-test: offener Belegentzug — make test" >&2
	exit 2
fi
laufstatus="$bericht/laufstatus"
if ! [ -f "$laufstatus" ] || [ -L "$laufstatus" ]; then
	echo "contract-test: $laufstatus fehlt oder ist ungueltig — make test" >&2
	exit 2
fi
if cmp -s "$laufstatus" <(printf '1\n'); then
	echo "contract-test: aktueller Testabschluss ist fehlgeschlagen" >&2
	exit 1
fi
if ! cmp -s "$laufstatus" <(printf '0\n'); then
	echo "contract-test: $laufstatus ist ungueltig — make test" >&2
	exit 2
fi
herkunft="$bericht/herkunft"
[ -s "$herkunft" ] || { echo "contract-test: $herkunft fehlt — make test" >&2; exit 2; }

rc=0
hashfehler=0
zahlen=""
entscheidungen=""
for m in "${module[@]}"; do
	if [ ! -s "$bericht/$m/contract-test.json" ] || [ ! -s "$bericht/$m/contract-test.xml" ]; then
		echo "contract-test: kein Bericht des Moduls $m unter $bericht/$m" >&2
		exit 2
	fi
	if [ "$(grep -c "^$m " "$herkunft" || true)" -ne 1 ]; then
		echo "contract-test: $herkunft nennt das Modul $m nicht genau einmal" >&2
		exit 2
	fi
	read -r _ kennung entscheidung hash ergebnis rest <<<"$(grep "^$m " "$herkunft")"
	case "$entscheidung:$ergebnis" in
	gelaufen:* | stichprobe:* | nicht-stempelbar:*) ;;
	uebernommen:PASS) ;;
	*) entscheidung="" ;;
	esac
	if [ -z "$entscheidung" ] || [ -n "$rest" ] || [[ ! "$ergebnis" =~ ^(PASS|FAIL|ERROR)$ ]]; then
		echo "contract-test: Zeile des Moduls $m in $herkunft ist ungueltig: $(grep "^$m " "$herkunft")" >&2
		exit 2
	fi
	if [ "$entscheidung" != nicht-stempelbar ] && [ "$ergebnis" = PASS ] &&
		[ "$(sed -n 's/^hash //p' "$root/stempel/$kennung" 2>/dev/null)" != "$hash" ]; then
		echo "contract-test: Hash $hash der Einheit $kennung ($m) ist nicht der von stempel/$kennung" >&2
		hashfehler=1
	fi
	[ "$ergebnis" = PASS ] || rc=1
	entscheidungen="$entscheidungen $m $entscheidung;"
	kopf="$(sed -n 's/^{"gate":"contract-test","status":"\([A-Z]*\)".*/\1/p' "$bericht/$m/contract-test.json")"
	case "$kopf" in
	PASS | FAIL | ERROR) ;;
	*)
		echo "contract-test: Bericht des Moduls $m: Status $kopf ist weder PASS noch FAIL noch ERROR" >&2
		exit 2
		;;
	esac
	zahlen="$zahlen $m: $(grep -c '^{"ruleId"' "$bericht/$m/contract-test.json" || true) Faelle;"
done

# Ein fehlgeschlagener Einheitsnachweis bleibt rot, auch wenn zu einer PASS-Zeile der passende Stempel fehlt.
[ "$hashfehler" -eq 0 ] || [ "$rc" -ne 0 ] || exit 2
ports="$root/tools/repo/ports"
awk -f "$ports/katalogpruefung.awk" "$ports/driven.tsv" "$ports/module.tsv" "$ports/driving.tsv" \
	"$bericht/blf-testing/contract-test.json" "$bericht/open-iam-testing/contract-test.json" || exit 2
befunde="$(for m in "${module[@]}"; do sed -n '/^{"ruleId"/{s/,$//;p}' "$bericht/$m/contract-test.json"; done)"
if [ -z "$befunde" ] || grep -q '"art":"ERROR"' <<<"$befunde"; then
	status=ERROR
elif grep -q '"ergebnis":"FAIL"' <<<"$befunde"; then
	status=FAIL
else
	status=PASS
fi
{
	printf '{"gate":"contract-test","status":"%s","befunde":[\n' "$status"
	if [ -n "$befunde" ]; then sed '$!s/$/,/' <<<"$befunde"; else echo; fi
	printf ']}\n'
} >"$json"

faelle="$(for m in "${module[@]}"; do sed -n '/^  <testcase/p' "$bericht/$m/contract-test.xml"; done)"
{
	printf '<?xml version="1.0" encoding="UTF-8"?>\n'
	printf '<testsuite name="contract-test" tests="%s" failures="%s" errors="%s">\n' \
		"$(grep -c '^  <testcase' <<<"$faelle" || true)" "$(grep -c '<failure ' <<<"$faelle" || true)" \
		"$(grep -c '<error ' <<<"$faelle" || true)"
	if [ -n "$faelle" ]; then printf '%s\n' "$faelle"; fi
	printf '</testsuite>\n'
} >"$xml"

bestanden="$(grep -c '"ergebnis":"PASS"' "$json" || true)"
gescheitert="$(grep -c '"ergebnis":"FAIL"' "$json" || true)"
echo "contract-test: Status $status, $bestanden Faelle PASS, $gescheitert Faelle FAIL ($json);${zahlen%;};${entscheidungen%;}"
case "$status" in
PASS)
	[ "$rc" -eq 0 ] || { echo "contract-test: Bericht PASS, Ergebnis einer Einheit nicht PASS — ein Test des Testkits ist rot" >&2; exit 1; }
	;;
FAIL)
	grep '"ergebnis":"FAIL"' "$json" >&2 || true
	exit 1
	;;
*)
	grep '"ergebnis":"FAIL"' "$json" >&2 || true
	echo "contract-test: Status $status ist weder PASS noch FAIL" >&2
	exit 2
	;;
esac
