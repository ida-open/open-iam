#!/usr/bin/env bash
# durchstich-abdeckung.sh — das Werkzeug `make durchstich-abdeckung` (SPEC-540; ADR-0099 Nr. 9). Kein Gate.
# Aufruf: durchstich-abdeckung.sh (ohne Argument), nach einem gruenen make test auf demselben Stand.
# Ablauf: Prueft die Herkunft aus make test unter build/stempel/abdeckung/ (je Einheit PASS, Messdatei mit dem Kopf
# format 1, einheit, hash der Herkunft), faehrt dann nacheinander mit OPENIAM_DURCHSTICH_ABDECKUNG jede
# Integrationseinheit, deren Huelle make test unter build/stempel/integration/ ablegt, mit
# tools/repo/integration-test.sh (ohne Stempel, ohne Uebernahme), dann make e2e-embedded (tools/repo/durchstich.sh) und
# die zwei Laeufe von make keycloak-e2e-embedded (tools/repo/durchstich-keycloak.sh keycloak und ganzer-weg), je mit
# eigener Testumgebung. Je Lauf legt es die Messdatei build/durchstich-abdeckung/<Lauf>.abdeckung ab (Kopf format 1,
# einheit <Lauf>, hash -; Klassenzeilen aus dem Test-Task); <Lauf> ist die Kennung der Integrationseinheit,
# e2e-embedded, keycloak-e2e-embedded-keycloak oder keycloak-e2e-embedded-ganzer-weg. Danach wertet es mit
# openiam.abdeckung.Abdeckung gegen die Module aus make test dreimal aus: die Laeufe mit Testumgebung allein, die
# Messdateien der Herkunft allein, beide vereinigt.
# Zusage: Exit 0 mit Bericht unter build/reports/durchstich-abdeckung/ (bericht.tsv, roh-testumgebung.txt, roh-test.txt,
# roh-vereinigt.txt) und je Modul mit Hauptcode einer Zeile auf stdout. Exit 2 ohne bericht.tsv: falscher Aufruf;
# Herkunft, Module oder Werkzeug fehlen; eine Einheit der Herkunft ist nicht PASS, ihre Messdatei fehlt oder traegt
# einen anderen Kopf; die Herkunft nennt keine Einheit; eine Huelle einer Integrationseinheit nennt kein Projekt; ein
# Lauf endet nicht mit Exit 0; die Messdatei eines Laufs fehlt oder nennt keine Klasse; die Auswertung scheitert oder
# meldet einen Befund; die drei Auswertungen zaehlen fuer ein Modul verschiedene Gesamtwerte; die Laeufe mit
# Testumgebung decken zusammen keine Zeile.
# Kopplung: Die Form der Herkunft steht in SPEC-537 Anm. 8 Nr. 3, der Aufbau der Messdatei in
# harness/sensors/stempel-check.md; der Agent haengt an der
# Eigenschaft openiam.durchstich.abdeckung in build-logic (openiam.stempel), die tools/repo/gradle.sh setzt; die Form
# der Huelle (Zeile projekt mit Gradle-Pfad und Verzeichnis) schreibt build-logic (openiam.integration).
set -euo pipefail
# Kopplung: Die Laeufe erben die Locale des Aufrufs; ihre JVM braucht UTF-8 fuer Klassendateien mit Umlauten im Namen.

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
quelle="$root/build/stempel/abdeckung"
jdbc_ausnahmen="$root/tools/repo/coverage/jdbc-ausnahmen.tsv"
messung="$root/build/durchstich-abdeckung"
bericht="$root/build/reports/durchstich-abdeckung"

die() {
	echo "durchstich-abdeckung: $*" >&2
	exit 2
}

[ $# -eq 0 ] || die "Aufruf ohne Argument: durchstich-abdeckung.sh"
cd "$root"
SECONDS=0
rm -rf "$messung" "$bericht" || die "rm scheitert"
mkdir -p "$messung" "$bericht" || die "mkdir scheitert"

# (1) Herkunft, Module und Werkzeug aus make test
for datei in herkunft module werkzeug; do
	[ -f "$quelle/$datei" ] || die "$quelle/$datei fehlt — make test (ein gruener Lauf legt es ab)"
done
[ -f "$jdbc_ausnahmen" ] && [ -r "$jdbc_ausnahmen" ] || die "$jdbc_ausnahmen fehlt oder ist unlesbar"
java_home="$(awk -F '\t' '$1 == "java" { print $2 }' "$quelle/werkzeug")"
klassenpfad="$(awk -F '\t' '$1 == "klassenpfad" { print $2 }' "$quelle/werkzeug")"
[ -x "$java_home/bin/java" ] && [ -n "$klassenpfad" ] || die "$quelle/werkzeug nennt kein JDK oder keinen Klassenpfad"
declare -a test_dateien=()
while IFS=$'\t' read -r kennung entscheidung hash ergebnis datei rest || [ -n "${kennung:-}" ]; do
	[ -n "$kennung" ] && [ -n "${datei:-}" ] && [ -z "${rest:-}" ] || die "$quelle/herkunft: Zeile ohne fuenf Felder"
	[ "$ergebnis" = PASS ] || die "$kennung ist $ergebnis, nicht PASS ($entscheidung)"
	[[ "$datei" == /* ]] || datei="$root/$datei"
	[ -f "$datei" ] && [ ! -L "$datei" ] || die "$kennung: Messdatei $datei fehlt"
	[ "$(head -n 3 "$datei")" = "$(printf 'format 1\neinheit %s\nhash %s' "$kennung" "$hash")" ] ||
		die "$kennung: Messdatei $datei traegt nicht den Kopf format 1, einheit $kennung, hash $hash"
	test_dateien+=("$datei")
done <"$quelle/herkunft"
[ "${#test_dateien[@]}" -gt 0 ] || die "$quelle/herkunft nennt keine gemessene Einheit"

# (2) Integrationseinheiten und E2E-Targets mit Agent, je mit eigener Testumgebung
export OPENIAM_DURCHSTICH_ABDECKUNG="$messung"
declare -a durchstich_dateien=() laeufe=()
for huelle in "$root"/build/stempel/integration/integration-*; do
	[ -f "$huelle" ] || continue
	kennung="${huelle##*/}"
	zeile="$(awk -F '\t' '$1 == "projekt" { print $2 "\t" $3; exit }' "$huelle")"
	projekt="${zeile%%$'\t'*}" verz="${zeile#*$'\t'}"
	[ -n "$zeile" ] && [ -n "$verz" ] || die "$huelle nennt kein Projekt"
	projekt="${projekt##*:}"
	laeufe+=("$kennung:$projekt-integrationTest:integration $projekt $kennung $verz")
done
laeufe+=("e2e-embedded:referenzanwendung-durchstichTest:durchstich"
	"keycloak-e2e-embedded-keycloak:referenzanwendung-keycloakTest:keycloak"
	"keycloak-e2e-embedded-ganzer-weg:referenzanwendung-ganzerWegTest:ganzer-weg")
for eintrag in "${laeufe[@]}"; do
	lauf="${eintrag%%:*}" rest="${eintrag#*:}"
	ausgabe="${rest%%:*}" art="${rest#*:}"
	case "$art" in
	durchstich) aufruf=(bash "$root/tools/repo/durchstich.sh") ;;
	keycloak | ganzer-weg) aufruf=(bash "$root/tools/repo/durchstich-keycloak.sh" "$art") ;;
	integration\ *)
		read -r -a teile <<<"$art"
		aufruf=(bash "$root/tools/repo/integration-test.sh" "${teile[@]}")
		;;
	esac
	echo "durchstich-abdeckung: $lauf mit Agent" >&2
	rc=0
	"${aufruf[@]}" || rc=$?
	[ "$rc" -eq 0 ] || die "$lauf endet mit Exit $rc — kein Bericht ueber einen roten Lauf"
	text="$messung/$ausgabe.txt"
	[ -f "$text" ] || die "$lauf: keine Ausfuehrungsdaten unter $text — der Agent lief nicht"
	grep -q '^klasse ' "$text" || die "$lauf: $text nennt keine Klasse — der Agent erfasste nichts"
	{
		printf 'format 1\neinheit %s\nhash -\n' "$lauf"
		cat "$text"
	} >"$messung/$lauf.abdeckung" || die "$messung/$lauf.abdeckung nicht geschrieben"
	durchstich_dateien+=("$messung/$lauf.abdeckung")
done

# (3) Auswertung: Laeufe mit Testumgebung allein, make test allein, vereinigt
auswerten() {
	local name="$1"
	shift
	"$java_home/bin/java" -cp "$klassenpfad" openiam.abdeckung.Abdeckung auswerten "$quelle/module" \
		"$bericht/roh-$name.txt" "$jdbc_ausnahmen" "$root" "$@" >"$messung/java-$name.log" 2>&1 || {
		cat "$messung/java-$name.log" >&2
		die "die Auswertung $name scheiterte"
	}
	if grep -q '^befund' "$bericht/roh-$name.txt"; then
		grep '^befund' "$bericht/roh-$name.txt" | cut -f2- | sed "s/^/durchstich-abdeckung: Befund ($name): /" >&2
		die "die Auswertung $name meldet Befunde"
	fi
}
auswerten testumgebung "${durchstich_dateien[@]}"
auswerten test "${test_dateien[@]}"
auswerten vereinigt "${durchstich_dateien[@]}" "${test_dateien[@]}"

# (4) Bericht: je Modul mit Hauptcode die drei Werte nebeneinander
prozent() {
	local g="$1" t="$2"
	if [ "$t" -eq 0 ]; then printf -- '-'; else printf '%d.%d %%' $((g * 1000 / t / 10)) $((g * 1000 / t % 10)); fi
}
stand="$(git -C "$root" rev-parse HEAD 2>/dev/null || echo unbekannt)"
sauber=geaendert
[ -n "$(git -C "$root" status --porcelain 2>/dev/null || echo x)" ] || sauber=sauber
tabelle="$messung/tabelle"
awk -F '\t' '
	FNR == 1 { quelle++ }
	$1 == "modul" { lt[quelle, $2] = $4; bt[quelle, $2] = $6; lc[quelle, $2] = $3; bc[quelle, $2] = $5; if (quelle == 1) namen[++n] = $2 }
	END {
		for (i = 1; i <= n; i++) {
			m = namen[i]
			if (lt[1, m] != lt[2, m] || lt[1, m] != lt[3, m] || bt[1, m] != bt[2, m] || bt[1, m] != bt[3, m]) { print "UNGLEICH\t" m; continue }
			if (lt[1, m] == 0) continue
			print m "\t" lt[1, m] "\t" lc[1, m] "\t" lc[2, m] "\t" lc[3, m] "\t" bt[1, m] "\t" bc[1, m] "\t" bc[2, m] "\t" bc[3, m]
		}
	}' "$bericht/roh-testumgebung.txt" "$bericht/roh-test.txt" "$bericht/roh-vereinigt.txt" >"$tabelle"
! grep -q '^UNGLEICH' "$tabelle" || die "die drei Auswertungen zaehlen verschieden: $(grep '^UNGLEICH' "$tabelle" | cut -f2)"
gedeckt="$(awk -F '\t' '$1 == "modul" { s += $3 } $1 == "jdbc-ausnahme" { s += $5 }
	END { print s + 0 }' "$bericht/roh-testumgebung.txt")"
[ "$gedeckt" -gt 0 ] || die "die Laeufe mit Testumgebung decken zusammen keine Zeile — der Agent erfasste nichts"

{
	printf '# stand\t%s\t%s\n' "$stand" "$sauber"
	printf '# messdateien\t%s testumgebung\t%s make-test\n' "${#durchstich_dateien[@]}" "${#test_dateien[@]}"
	printf 'modul\tzeilen_gesamt\tzeilen_testumgebung\tzeilen_test\tzeilen_vereinigt'
	printf '\tzweige_gesamt\tzweige_testumgebung\tzweige_test\tzweige_vereinigt\n'
	cat "$tabelle"
} >"$bericht/bericht.tsv.neu"
mv "$bericht/bericht.tsv.neu" "$bericht/bericht.tsv" || die "bericht.tsv nicht geschrieben"

while IFS=$'\t' read -r m lt ld lte lv bt bd bte bv; do
	printf '%s: Zeilen Testumgebung %s, make test %s, vereinigt %s (von %s); Zweige Testumgebung %s, make test %s,' \
		"$m" "$(prozent "$ld" "$lt")" "$(prozent "$lte" "$lt")" "$(prozent "$lv" "$lt")" "$lt" \
		"$(prozent "$bd" "$bt")" "$(prozent "$bte" "$bt")"
	printf ' vereinigt %s (von %s)\n' "$(prozent "$bv" "$bt")" "$bt"
done <"$tabelle"
for name in testumgebung test vereinigt; do
	while IFS=$'\t' read -r art modul quelle_klasse grund lc lt bc bt; do
		[ "$art" = jdbc-ausnahme ] || continue
		printf 'durchstich-abdeckung: JDBC-Ausnahme (%s) %s %s (%s), Zeilen %s/%s, Zweige %s/%s\n' \
			"$name" "$modul" "$quelle_klasse" "$grund" "$lc" "$lt" "$bc" "$bt"
	done <"$bericht/roh-$name.txt"
done
echo "durchstich-abdeckung: Stand $stand ($sauber), $(wc -l <"$tabelle") Module, ${SECONDS} s;" \
	"Bericht unter ${bericht#"$root"/}" >&2
