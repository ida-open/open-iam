#!/usr/bin/env bash
# contract-test.sh — das Gate `make contract-test` (SPEC-081, SPEC-299 Nr. 2, SPEC-121 Nr. 4; LH-FA-21).
# Aufruf: contract-test.sh
# Zusage: tools/repo/gradle.sh contract faehrt die Tests der beiden Module des Testkits (blf-testing und
# open-iam-testing); der Test ContractGateTest jedes Moduls fuehrt die Faelle der Ports seiner Linie gegen deren
# vertragskonformes Testdouble aus und schreibt seinen Bericht nach build/reports/contract-test/<modul>/ (JSON und
# JUnit XML). Dieses Skript fuehrt beide Berichte zu build/reports/contract-test/contract-test.json (gate, status,
# befunde[] mit ruleId, portId, modul, ergebnis, art, teil, exceptionId) und contract-test.xml zusammen. `status` folgt
# aus der Summe der Befunde, nicht aus dem Kopf eines Moduls: ERROR bei einem Befund mit art ERROR oder ohne jeden
# Befund, sonst FAIL bei einem Befund mit ergebnis FAIL, sonst PASS. Ein Modul ohne Fall ist darum kein Fehler, solange
# das andere Faelle traegt. Ein Test des Testkits, der einen Fall unter eingespielter Verletzung nicht rot sieht, ist
# ein Befund.
# Exit 0: Bericht PASS und Gradle gruen. Exit 1: ein Fall FAIL, oder Gradle rot bei Bericht PASS. Exit 2: der Bericht
# eines Moduls fehlt oder traegt keinen Status PASS, FAIL oder ERROR, oder der zusammengefuehrte Status ist ERROR (kein
# Fall lief, ein Fall war nicht beobachtbar — Frist oder nicht erreichbare Infrastruktur —, Uebersetzung oder Gradle
# scheitern vor dem Bericht). Der schlechtere Zweig bestimmt den Exit.
# Probe der Zweige: tools/repo/contract-test-probe.sh (make contract-test-probe).
# Kopplung: die Liste `module` unten, die Tasks in tools/repo/gradle.sh (Kommando contract) und je Modul ein
# ContractGateTest unter src/test, der ueber die Umgebungsvariable OPENIAM_CONTRACT_BERICHT sein Unterverzeichnis
# beschreibt.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
bericht="$root/build/reports/contract-test"
json="$bericht/contract-test.json"
xml="$bericht/contract-test.xml"
module=(blf-testing open-iam-testing)

rm -rf "$bericht"
mkdir -p "$bericht"

rc=0
OPENIAM_CONTRACT_BERICHT="$bericht" bash "$root/tools/repo/gradle.sh" contract || rc=$?

zahlen=""
for m in "${module[@]}"; do
	if [ ! -s "$bericht/$m/contract-test.json" ] || [ ! -s "$bericht/$m/contract-test.xml" ]; then
		echo "contract-test: kein Bericht des Moduls $m unter $bericht/$m — Gradle Exit $rc" >&2
		exit 2
	fi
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
echo "contract-test: Status $status, $bestanden Faelle PASS, $gescheitert Faelle FAIL ($json);${zahlen%;}"
case "$status" in
PASS)
	[ "$rc" -eq 0 ] || { echo "contract-test: Bericht PASS, Gradle Exit $rc — ein Test des Testkits ist rot" >&2; exit 1; }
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
