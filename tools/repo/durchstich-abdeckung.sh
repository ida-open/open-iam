#!/usr/bin/env bash
# durchstich-abdeckung.sh — das Werkzeug `make durchstich-abdeckung` (SPEC-540; ADR-0099 Nr. 9). Kein Gate.
# Aufruf: durchstich-abdeckung.sh (ohne Argument), nach einem gruenen make test auf demselben Stand.
# Ablauf: Prueft die Herkunft aus make test unter build/stempel/abdeckung/ (je Einheit PASS, Messdatei mit dem Kopf
# format 1, einheit, hash der Herkunft), faehrt dann nacheinander tools/repo/durchstich.sh,
# tools/repo/durchstich-keycloak.sh und tools/repo/durchstich-keycloak.sh ganzer-weg, je mit eigener Testumgebung und
# mit OPENIAM_DURCHSTICH_ABDECKUNG, und legt je Target die Messdatei build/durchstich-abdeckung/<Target>.abdeckung ab
# (Kopf format 1, einheit <Target>, hash -; Klassenzeilen aus dem Test-Task). Danach wertet es mit
# openiam.abdeckung.Abdeckung gegen die Module aus make test dreimal aus: die Durchstiche allein, die Messdateien der
# Herkunft allein, beide vereinigt.
# Zusage: Exit 0 mit Bericht unter build/reports/durchstich-abdeckung/ (bericht.tsv, roh-durchstiche.txt, roh-test.txt,
# roh-vereinigt.txt) und je Modul mit Hauptcode einer Zeile auf stdout. Exit 2 ohne bericht.tsv: falscher Aufruf;
# Herkunft, Module oder Werkzeug fehlen; eine Einheit der Herkunft ist nicht PASS, ihre Messdatei fehlt oder traegt
# einen anderen Kopf; die Herkunft nennt keine Einheit; ein Durchstich endet nicht mit Exit 0; die Messdatei eines
# Durchstichs fehlt oder nennt keine Klasse; die Auswertung scheitert oder meldet einen Befund; die drei Auswertungen
# zaehlen fuer ein Modul verschiedene Gesamtwerte; die Durchstiche decken zusammen keine Zeile.
# Kopplung: Die Form der Herkunft und der Messdatei steht in SPEC-537 Anm. 8 Nr. 2 und 3; der Agent haengt an der
# Eigenschaft openiam.durchstich.abdeckung in build-logic (openiam.stempel), die tools/repo/gradle.sh setzt.
set -euo pipefail
# Kopplung: Die Durchstiche erben die Locale des Aufrufs; ihre JVM braucht UTF-8 fuer Klassendateien mit Umlauten im Namen.

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
quelle="$root/build/stempel/abdeckung"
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

# (2) Die drei Durchstiche mit Agent, je mit eigener Testumgebung
export OPENIAM_DURCHSTICH_ABDECKUNG="$messung"
declare -a durchstich_dateien=()
for eintrag in "durchstich:durchstichTest" "durchstich-keycloak:keycloakTest" "durchstich-ganzer-weg:ganzerWegTest"; do
	target="${eintrag%%:*}" task="${eintrag#*:}"
	case "$target" in
	durchstich) aufruf=(bash "$root/tools/repo/durchstich.sh") ;;
	durchstich-keycloak) aufruf=(bash "$root/tools/repo/durchstich-keycloak.sh") ;;
	*) aufruf=(bash "$root/tools/repo/durchstich-keycloak.sh" ganzer-weg) ;;
	esac
	echo "durchstich-abdeckung: $target mit Agent" >&2
	rc=0
	"${aufruf[@]}" || rc=$?
	[ "$rc" -eq 0 ] || die "$target endet mit Exit $rc — kein Bericht ueber einen roten Lauf"
	text="$messung/referenzanwendung-$task.txt"
	[ -f "$text" ] || die "$target: keine Ausfuehrungsdaten unter $text — der Agent lief nicht"
	grep -q '^klasse ' "$text" || die "$target: $text nennt keine Klasse — der Agent erfasste nichts"
	{
		printf 'format 1\neinheit %s\nhash -\n' "$target"
		cat "$text"
	} >"$messung/$target.abdeckung" || die "$messung/$target.abdeckung nicht geschrieben"
	durchstich_dateien+=("$messung/$target.abdeckung")
done

# (3) Auswertung: Durchstiche allein, make test allein, vereinigt
auswerten() {
	local name="$1"
	shift
	"$java_home/bin/java" -cp "$klassenpfad" openiam.abdeckung.Abdeckung auswerten "$quelle/module" \
		"$bericht/roh-$name.txt" "$@" >"$messung/java-$name.log" 2>&1 || {
		cat "$messung/java-$name.log" >&2
		die "die Auswertung $name scheiterte"
	}
	if grep -q '^befund' "$bericht/roh-$name.txt"; then
		grep '^befund' "$bericht/roh-$name.txt" | cut -f2- | sed "s/^/durchstich-abdeckung: Befund ($name): /" >&2
		die "die Auswertung $name meldet Befunde"
	fi
}
auswerten durchstiche "${durchstich_dateien[@]}"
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
	}' "$bericht/roh-durchstiche.txt" "$bericht/roh-test.txt" "$bericht/roh-vereinigt.txt" >"$tabelle"
! grep -q '^UNGLEICH' "$tabelle" || die "die drei Auswertungen zaehlen verschieden: $(grep '^UNGLEICH' "$tabelle" | cut -f2)"
gedeckt="$(awk -F '\t' '{ s += $3 } END { print s + 0 }' "$tabelle")"
[ "$gedeckt" -gt 0 ] || die "die Durchstiche decken zusammen keine Zeile — der Agent erfasste nichts"

{
	printf '# stand\t%s\t%s\n' "$stand" "$sauber"
	printf '# messdateien\t%s durchstiche\t%s make-test\n' "${#durchstich_dateien[@]}" "${#test_dateien[@]}"
	printf 'modul\tzeilen_gesamt\tzeilen_durchstiche\tzeilen_test\tzeilen_vereinigt'
	printf '\tzweige_gesamt\tzweige_durchstiche\tzweige_test\tzweige_vereinigt\n'
	cat "$tabelle"
} >"$bericht/bericht.tsv.neu"
mv "$bericht/bericht.tsv.neu" "$bericht/bericht.tsv" || die "bericht.tsv nicht geschrieben"

while IFS=$'\t' read -r m lt ld lte lv bt bd bte bv; do
	printf '%s: Zeilen durchstiche %s, make test %s, vereinigt %s (von %s); Zweige durchstiche %s, make test %s,' \
		"$m" "$(prozent "$ld" "$lt")" "$(prozent "$lte" "$lt")" "$(prozent "$lv" "$lt")" "$lt" \
		"$(prozent "$bd" "$bt")" "$(prozent "$bte" "$bt")"
	printf ' vereinigt %s (von %s)\n' "$(prozent "$bv" "$bt")" "$bt"
done <"$tabelle"
echo "durchstich-abdeckung: Stand $stand ($sauber), $(wc -l <"$tabelle") Module, ${SECONDS} s;" \
	"Bericht unter ${bericht#"$root"/}" >&2
