#!/usr/bin/env bash
# contract-test-probe.sh — Proben der Exit-Zweige von tools/repo/contract-test.sh (SPEC-081, SPEC-121 Nr. 4; LH-FA-21).
# Aufruf: contract-test-probe.sh
# Zusage: Je Fall liegt eine Kopie von contract-test.sh in einem temporaeren Baum, dessen gradle.sh ein Stub ist; der
# Stub schreibt den Bericht je Modul des Testkits (blf-testing, open-iam-testing) und endet mit dem Exit des Falls. Ein
# Fall prueft den Exit des Skripts UND einen Satz seiner Ausgabe, damit er nicht aus dem falschen Grund gruen ist, und
# wo er eine Zahl nennt, die Zahl der testcase im zusammengefuehrten JUnit XML. Die Faelle decken beide Module mit Fall,
# ein Modul ohne Fall (je Modul), beide ohne Fall, ein Modul rot (je Modul) bei Gradle gruen und rot, einen Fall mit
# art ERROR neben einem roten Modul, einen Bericht mit unbekanntem Status und ohne Kopf, den fehlenden Bericht je Modul
# (JSON oder XML fehlt) und einen Bericht aus einem frueheren Lauf.
# Exit 0: jeder Fall wie erwartet. Exit 1: mindestens ein Fall anders. Exit 2: der Aufbau scheitert.
# Grenze: Der Stub ersetzt Gradle; ob die Tests des Testkits ihren Bericht schreiben, belegt allein
# make contract-test; die Wirkung von --continue belegt kein Lauf.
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
# Stub: schreibt je Modul den Bericht aus STUB_BLF bzw. STUB_IAM (falls gesetzt) samt XML mit einem testcase je Befund
# und endet mit STUB_EXIT.
schreibe() {
	[ -n "$2" ] || return 0
	mkdir -p "$OPENIAM_CONTRACT_BERICHT/$1"
	printf '%s\n' "$2" > "$OPENIAM_CONTRACT_BERICHT/$1/contract-test.json"
	{
		echo '<testsuite name="contract-test">'
		grep '^{"ruleId"' <<<"$2" |
			sed -e 's/^{"ruleId":"\([^"]*\)".*"art":"ERROR".*/  <testcase name="\1"><error message="x"\/><\/testcase>/' \
				-e 's/^{"ruleId":"\([^"]*\)".*"ergebnis":"FAIL".*/  <testcase name="\1"><failure message="x"\/><\/testcase>/' \
				-e 's/^{"ruleId":"\([^"]*\)".*/  <testcase name="\1"\/>/' || true
		echo '</testsuite>'
	} > "$OPENIAM_CONTRACT_BERICHT/$1/contract-test.xml"
}
schreibe blf-testing "${STUB_BLF:-}"
schreibe open-iam-testing "${STUB_IAM:-}"
# STUB_OHNE=<Datei unter dem Berichtsverzeichnis>: diese Datei fehlt.
[ -z "${STUB_OHNE:-}" ] || rm -f "$OPENIAM_CONTRACT_BERICHT/$STUB_OHNE"
exit "${STUB_EXIT:-0}"
STUB

# kopf <Status> <Befund>...: ein Bericht, je Befund eine Zeile.
kopf() {
	local status="$1" befunde="" b
	shift
	for b in "$@"; do befunde="$befunde${befunde:+,$'\n'}$b"; done
	printf '{"gate":"contract-test","status":"%s","befunde":[\n%s\n]}' "$status" "$befunde"
}
pass='{"ruleId":"X-01","ergebnis":"PASS"}'
pass2='{"ruleId":"Y-01","ergebnis":"PASS"}'
fail='{"ruleId":"X-02","ergebnis":"FAIL"}'
fail2='{"ruleId":"Y-02","ergebnis":"FAIL"}'
nicht='{"ruleId":"Y-03","ergebnis":"FAIL","art":"ERROR"}'

# fall <Name> <erwarteter Exit> <Satz der Ausgabe> <STUB_EXIT> <Bericht blf-testing oder leer>
# <Bericht open-iam-testing oder leer> [<tests>/<failures>/<errors> des zusammengefuehrten XML]; $ALT ist der Bericht
# eines frueheren Laufs (JSON und XML je Modul und zusammengefuehrt).
fall() {
	local name="$1" erwartet="$2" satz="$3" gradle="$4" blf="$5" iam="$6" zahl="${7:-}" rc=0 ausgabe xml kopf
	faelle=$((faelle + 1))
	rm -rf "$tmp/build"
	if [ -n "${ALT:-}" ]; then
		mkdir -p "$tmp/build/reports/contract-test/blf-testing" "$tmp/build/reports/contract-test/open-iam-testing"
		for d in "" blf-testing/ open-iam-testing/; do
			printf '%s\n' "$ALT" > "$tmp/build/reports/contract-test/${d}contract-test.json"
			printf '%s\n' "$ALTXML" > "$tmp/build/reports/contract-test/${d}contract-test.xml"
		done
	fi
	ausgabe="$(STUB_EXIT="$gradle" STUB_BLF="$blf" STUB_IAM="$iam" bash "$tmp/tools/repo/contract-test.sh" 2>&1)" || rc=$?
	xml="$tmp/build/reports/contract-test/contract-test.xml"
	if [ "$rc" -ne "$erwartet" ]; then
		echo "contract-test-probe: $name: Exit $rc, erwartet $erwartet" >&2
		fehler=$((fehler + 1))
	elif ! grep -qF -- "$satz" <<<"$ausgabe"; then
		echo "contract-test-probe: $name: Ausgabe ohne \"$satz\": $ausgabe" >&2
		fehler=$((fehler + 1))
	elif [ -n "$zahl" ]; then
		kopf="tests=\"${zahl%%/*}\" failures=\"$(cut -d/ -f2 <<<"$zahl")\" errors=\"${zahl##*/}\""
		if ! grep -qF -- "<testsuite name=\"contract-test\" $kopf>" "$xml" ||
			[ "$(grep -c '<testcase' "$xml" || true)" != "${zahl%%/*}" ]; then
			echo "contract-test-probe: $name: XML ohne $kopf oder mit anderer Zahl testcase: $(head -2 "$xml")" >&2
			fehler=$((fehler + 1))
		fi
	fi
}

fall "beide Module PASS, Gradle gruen" 0 "Status PASS" 0 "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")" 2/0/0
fall "open-iam-testing ohne Fall" 0 "Status PASS" 0 "$(kopf PASS "$pass")" "$(kopf ERROR)" 1/0/0
fall "blf-testing ohne Fall" 0 "Status PASS" 0 "$(kopf ERROR)" "$(kopf PASS "$pass2")" 1/0/0
fall "beide Module ohne Fall" 2 "Status ERROR ist weder PASS noch FAIL" 0 "$(kopf ERROR)" "$(kopf ERROR)" 0/0/0
fall "PASS, Gradle rot" 1 "ein Test des Testkits ist rot" 1 "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
fall "blf-testing rot, Gradle rot" 1 '"ruleId":"X-02"' 1 "$(kopf FAIL "$pass" "$fail")" "$(kopf PASS "$pass2")" 3/1/0
fall "open-iam-testing rot, Gradle rot" 1 '"ruleId":"Y-02"' 1 "$(kopf PASS "$pass")" \
	"$(kopf FAIL "$pass2" "$fail2")" 3/1/0
fall "open-iam-testing rot, Gradle gruen" 1 '"ruleId":"Y-02"' 0 "$(kopf PASS "$pass")" "$(kopf FAIL "$fail2")" 2/1/0
fall "Modul rot neben Modul ohne Fall" 1 '"ruleId":"X-02"' 1 "$(kopf FAIL "$fail")" "$(kopf ERROR)" 1/1/0
fall "Modul rot, anderes mit nicht beobachtbarem Fall" 2 "Status ERROR ist weder PASS noch FAIL" 1 \
	"$(kopf FAIL "$pass" "$fail")" "$(kopf ERROR "$nicht")" 3/1/1
fall "Status unbekannt" 2 "Status XYZ ist weder PASS noch FAIL" 0 "$(kopf PASS "$pass")" "$(kopf XYZ "$pass2")"
fall "Bericht ohne Kopf" 2 "ist weder PASS noch FAIL" 0 '{"befunde":[]}' "$(kopf PASS "$pass2")"
fall "kein Bericht von open-iam-testing, Gradle rot" 2 "kein Bericht des Moduls open-iam-testing" 1 \
	"$(kopf PASS "$pass")" ""
fall "kein Bericht von blf-testing, Gradle gruen" 2 "kein Bericht des Moduls blf-testing" 0 "" \
	"$(kopf PASS "$pass2")"
fall "kein Bericht, Gradle rot" 2 "kein Bericht des Moduls blf-testing" 1 "" ""
STUB_OHNE=open-iam-testing/contract-test.xml fall "XML von open-iam-testing fehlt" 2 \
	"kein Bericht des Moduls open-iam-testing" 0 "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
STUB_OHNE=blf-testing/contract-test.json fall "JSON von blf-testing fehlt" 2 \
	"kein Bericht des Moduls blf-testing" 0 "$(kopf PASS "$pass")" "$(kopf PASS "$pass2")"
ALT="$(kopf PASS "$pass")" ALTXML='<testsuite name="contract-test" tests="1" failures="0" errors="0">
  <testcase name="alt"/>
</testsuite>' fall "Bericht eines frueheren Laufs" 2 "kein Bericht des Moduls blf-testing" 0 "" ""

echo "contract-test-probe: $faelle Faelle, $fehler anders als erwartet"
[ "$fehler" -eq 0 ] || exit 1
