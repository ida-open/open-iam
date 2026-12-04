#!/usr/bin/env bash
# contract-test-probe.sh — Proben der Exit-Zweige von tools/repo/contract-test.sh (SPEC-081, SPEC-121 Nr. 4; LH-FA-21).
# Aufruf: contract-test-probe.sh
# Zusage: Je Fall liegt eine Kopie von contract-test.sh in einem temporaeren Baum, dessen gradle.sh ein Stub ist; der
# Stub schreibt den Bericht des Falls und endet mit dem Exit des Falls. Ein Fall prueft den Exit des Skripts UND einen
# Satz seiner Ausgabe, damit er nicht aus dem falschen Grund gruen ist. Die Faelle decken Bericht PASS und FAIL mit
# Gradle gruen und rot, einen Bericht mit Status ERROR, mit unbekanntem Status und ohne Kopf, einen fehlenden Bericht
# und einen Bericht aus einem frueheren Lauf.
# Exit 0: jeder Fall wie erwartet. Exit 1: mindestens ein Fall anders. Exit 2: der Aufbau scheitert.
# Grenze: Der Stub ersetzt Gradle; ob die Tests des Testkits den Bericht schreiben, belegt allein make contract-test.
set -euo pipefail

wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
tmp="$(mktemp -d)"
fehler=0
faelle=0
# Exit 1 gilt allein einem roten Fall; jeder andere Abbruch ist ein Aufbau-Fehler mit Exit 2.
trap 'rc=$?; rm -rf "$tmp"; [ "$rc" -eq 0 ] && exit 0; [ "$rc" -eq 1 ] && [ "$fehler" -gt 0 ] && exit 1
	echo "contract-test-probe: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT

mkdir -p "$tmp/tools/repo"
cp "$wurzel/tools/repo/contract-test.sh" "$tmp/tools/repo/contract-test.sh"
cat > "$tmp/tools/repo/gradle.sh" <<'STUB'
#!/usr/bin/env bash
# Stub: schreibt den Bericht aus STUB_BERICHT (falls gesetzt) und endet mit STUB_EXIT.
if [ -n "${STUB_BERICHT:-}" ]; then
	printf '%s\n' "$STUB_BERICHT" > "$OPENIAM_CONTRACT_BERICHT/contract-test.json"
fi
exit "${STUB_EXIT:-0}"
STUB

kopf() { printf '{"gate":"contract-test","status":"%s","befunde":[\n%s\n]}' "$1" "$2"; }
pass='{"ruleId":"X-01","ergebnis":"PASS"}'
fail='{"ruleId":"X-02","ergebnis":"FAIL"}'

# fall <Name> <erwarteter Exit> <Satz der Ausgabe> <STUB_EXIT> <Bericht oder leer>; $ALT ist ein Bericht eines
# frueheren Laufs.
fall() {
	local name="$1" erwartet="$2" satz="$3" gradle="$4" bericht="$5" rc=0 ausgabe
	faelle=$((faelle + 1))
	rm -rf "$tmp/build"
	if [ -n "${ALT:-}" ]; then
		mkdir -p "$tmp/build/reports/contract-test"
		printf '%s\n' "$ALT" > "$tmp/build/reports/contract-test/contract-test.json"
	fi
	ausgabe="$(STUB_EXIT="$gradle" STUB_BERICHT="$bericht" bash "$tmp/tools/repo/contract-test.sh" 2>&1)" || rc=$?
	if [ "$rc" -ne "$erwartet" ]; then
		echo "contract-test-probe: $name: Exit $rc, erwartet $erwartet" >&2
		fehler=$((fehler + 1))
	elif ! grep -qF -- "$satz" <<<"$ausgabe"; then
		echo "contract-test-probe: $name: Ausgabe ohne \"$satz\": $ausgabe" >&2
		fehler=$((fehler + 1))
	fi
}

fall "PASS, Gradle gruen" 0 "Status PASS" 0 "$(kopf PASS "$pass")"
fall "PASS, Gradle rot" 1 "ein Test des Testkits ist rot" 1 "$(kopf PASS "$pass")"
fall "FAIL, Gradle rot" 1 '"ergebnis":"FAIL"' 1 "$(kopf FAIL "$pass,$fail")"
fall "FAIL, Gradle gruen" 1 '"ergebnis":"FAIL"' 0 "$(kopf FAIL "$pass,$fail")"
fall "ERROR" 2 "Status ERROR ist weder PASS noch FAIL" 1 "$(kopf ERROR "")"
fall "Status unbekannt" 2 "Status XYZ ist weder PASS noch FAIL" 0 "$(kopf XYZ "$pass")"
fall "Bericht ohne Kopf" 2 "ist weder PASS noch FAIL" 0 '{"befunde":[]}'
fall "kein Bericht, Gradle rot" 2 "kein Bericht" 1 ""
fall "kein Bericht, Gradle gruen" 2 "kein Bericht" 0 ""
ALT="$(kopf PASS "$pass")" fall "Bericht eines frueheren Laufs" 2 "kein Bericht" 0 ""

echo "contract-test-probe: $faelle Faelle, $fehler anders als erwartet"
[ "$fehler" -eq 0 ] || exit 1
