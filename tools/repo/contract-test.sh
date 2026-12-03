#!/usr/bin/env bash
# contract-test.sh — das Gate `make contract-test` (SPEC-081, SPEC-299 Nr. 2, SPEC-121 Nr. 4; LH-FA-21).
# Aufruf: contract-test.sh
# Zusage: tools/repo/gradle.sh contract faehrt die Tests des Testkits (Projekt blf-testing); der Test ContractGateTest
# fuehrt die Faelle jedes registrierten Ports gegen dessen vertragskonformes Testdouble aus und schreibt den Bericht
# build/reports/contract-test/contract-test.json (gate, status, befunde[] mit ruleId, portId, modul, ergebnis, art,
# teil, exceptionId) und contract-test.xml (JUnit). Ein Test des Testkits, der einen Fall unter eingespielter
# Verletzung nicht rot sieht, ist ein Befund.
# Exit 0: Bericht PASS und Gradle gruen. Exit 1: ein Fall FAIL, oder Gradle rot bei Bericht PASS. Exit 2: der Bericht
# fehlt oder traegt keinen Status PASS oder FAIL (kein Fall lief, ein Fall war nicht beobachtbar — Frist oder nicht
# erreichbare Infrastruktur, Status ERROR —, Uebersetzung oder Gradle scheitern vor dem Bericht).
# Probe der Zweige: tools/repo/contract-test-probe.sh (make contract-test-probe).
# Kopplung: der Bericht entsteht in blf/testing/blf-testing/src/test (ContractGateTest) ueber die Umgebungsvariable
# OPENIAM_CONTRACT_BERICHT; Aufruf von Gradle in tools/repo/gradle.sh (Kommando contract).
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
bericht="$root/build/reports/contract-test"
json="$bericht/contract-test.json"

rm -rf "$bericht"
mkdir -p "$bericht"

rc=0
OPENIAM_CONTRACT_BERICHT="$bericht" bash "$root/tools/repo/gradle.sh" contract || rc=$?

if [ ! -s "$json" ]; then
	echo "contract-test: kein Bericht unter $bericht — Gradle Exit $rc" >&2
	exit 2
fi
status="$(sed -n 's/^{"gate":"contract-test","status":"\([A-Z]*\)".*/\1/p' "$json")"
bestanden="$(grep -c '"ergebnis":"PASS"' "$json" || true)"
gescheitert="$(grep -c '"ergebnis":"FAIL"' "$json" || true)"
echo "contract-test: Status $status, $bestanden Faelle PASS, $gescheitert Faelle FAIL ($json)"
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
