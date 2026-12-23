#!/usr/bin/env bash
# coverage-check.sh — das Gate `make coverage-check` (SPEC-537, SPEC-538, SPEC-539, SPEC-081; ADR-0099).
# Aufruf: coverage-check.sh [--herkunft <datei>] [--module <datei>] [--werkzeug <datei>] [--konfiguration <datei>]
#                           [--jdbc-ausnahmen <datei>] [--quellwurzel <verzeichnis>]
#                           [--einheiten <datei>] [--jvm-ziele <datei>] [--bericht <verz>]
# Vorgaben: herkunft, module und werkzeug unter build/stempel/abdeckung/ (make test schreibt sie, tools/repo/stempel.sh
# abschluss), Konfiguration tools/repo/coverage/untergrenzen.txt, Einheiten des letzten make test
# build/stempel/einheiten, Uebersetzungsziele gradle/jvm-targets.properties, Bericht build/reports/coverage-check/.
# Herkunft: je gemessener Einheit `<Kennung> TAB <Entscheidung> TAB <Hash oder -> TAB <Ergebnis> TAB <Messdatei>`; ein
# relativer Pfad gilt ab der Wurzel. Module: je Zeile Name, repo-relatives Projektverzeichnis und
# Klassenverzeichnisse, durch Tabulator getrennt. Werkzeug:
# Zeilen `java TAB <JDK>` und `klassenpfad TAB <Pfade>` der Auswertung openiam.abdeckung.Abdeckung. Ein relativer Pfad
# einer Option gilt ab dem Arbeitsverzeichnis des Aufrufs.
# Konfiguration: Zeilen mit # und Leerzeilen zaehlen nicht; genau eine Zeile `untergrenzen: <eintrag>, <eintrag>, ...`,
# je Eintrag `<modul> <ganze Zahl 0 bis 100>` oder `<modul> testkit`, aufsteigend nach Modul in Byte-Ordnung;
# testkit tragen allein blf-testing und open-iam-testing (TESTKITS). Hoechstens eine Zeile `ziele: <eintrag>, ...`, je
# Eintrag `<modul> <ganze Zahl 0 bis 100 ausser 80>`, aufsteigend nach Modul, nennt ein Modul mit eigenem Ziel; jedes
# andere Modul ausser testkit hat das Ziel 80. Jede der beiden Zeilen hat mindestens einen Eintrag und keinen leeren.
# Gezaehlt sind die Zeilen und Zweige des Quellsatzes main je Modul nach JaCoCo ueber alle Messdateien der Herkunft;
# Hauptcode hat ein Modul mit mindestens einer Zeile.
# Zusage: Exit 0, wenn jedes Modul ausser testkit seine Untergrenze haelt (gedeckt * 100 >= Untergrenze * gesamt);
# Exit 1, wenn eines darunter liegt, mit Modul, Ist und Untergrenze; Exit 2 (SPEC-121 Nr. 4), wenn eine Datei fehlt oder
# unlesbar ist, die Konfiguration nicht dieser Form folgt, ein anderes Modul als TESTKITS testkit traegt, eine Einheit
# der Herkunft keine gemessene Einheit ist (tools/repo/stempel.sh gemessen: test-<Projekt>-jdk<z>, <z> das
# Uebersetzungsziel des Projekts nach der Zieldatei) oder keine Einheit des letzten make test, oder nicht PASS ist, ihre Messdatei fehlt oder einen anderen Kopf (format 1,
# einheit, hash) traegt, die
# Herkunft leer ist, die Auswertung scheitert oder einen Befund meldet (unlesbare Messdatei, auch ausser Byte-Ordnung,
# fremde Klassen-Kennung, unvertraegliche Messdaten, Klasse in zwei Modulen), ein Modul mit Hauptcode keinen Eintrag hat
# oder ein Eintrag kein Modul mit Hauptcode nennt, oder ein Ziel kein Modul mit Hauptcode oder eines mit testkit.
# Bericht: je Modul eine Zeile auf stdout; unter <bericht> coverage-check.json (gate, status, ziel, befunde[] mit
# ruleId, modul, ergebnis, exceptionId, ausnahme, Zeilen und Zweige gedeckt und gesamt, untergrenze, ziel und
# abstandZiel des Moduls (null bei testkit),
# regelUntergrenze; einheiten[] mit einheit, herkunft, hash, ergebnis) und coverage-check.xml (JUnit), dazu roh.txt
# der Auswertung. Ergibt die Regel nach SPEC-539 eine hoehere Untergrenze als die geltende, nennt der Bericht sie als
# Hinweis, Exit 0.
# Kopplung: tools/repo/coverage-fixtures.sh prueft dieses Skript; das Ziel 80 und die eigenen Ziele stehen in SPEC-538,
# der Aufbau der Messdatei in harness/sensors/stempel-check.md.
set -euo pipefail
export LC_ALL=C

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
herkunft="$root/build/stempel/abdeckung/herkunft"
module="$root/build/stempel/abdeckung/module"
werkzeug="$root/build/stempel/abdeckung/werkzeug"
konfiguration="$root/tools/repo/coverage/untergrenzen.txt"
jdbc_ausnahmen="$root/tools/repo/coverage/jdbc-ausnahmen.tsv"
quellwurzel="$root"
jvm_ziele="$root/gradle/jvm-targets.properties"
einheiten="$root/build/stempel/einheiten"
bericht="$root/build/reports/coverage-check"
ziel=80
TESTKITS=" blf-testing open-iam-testing "
regel=COVERAGE_LINE_FLOOR

die() {
	echo "coverage-check: $*" >&2
	if [ -d "$bericht" ]; then
		printf '{"gate":"coverage-check","status":"ERROR","ziel":%s,"befunde":[],"klassenausnahmen":[],"einheiten":[]}\n' "$ziel" \
			>"$bericht/coverage-check.json"
	fi
	exit 2
}

while [ $# -gt 0 ]; do
	[ $# -ge 2 ] || die "Option $1 ohne Wert"
	case "$1" in
	--herkunft) herkunft="$2" ;;
	--module) module="$2" ;;
	--werkzeug) werkzeug="$2" ;;
	--konfiguration) konfiguration="$2" ;;
	--jdbc-ausnahmen) jdbc_ausnahmen="$2" ;;
	--quellwurzel) quellwurzel="$2" ;;
	--einheiten) einheiten="$2" ;;
	--jvm-ziele) jvm_ziele="$2" ;;
	--bericht) bericht="$2" ;;
	*) die "unbekannte Option $1" ;;
	esac
	shift 2
done
for name in herkunft module werkzeug konfiguration jdbc_ausnahmen quellwurzel einheiten jvm_ziele bericht; do
	[[ "${!name}" == /* ]] || printf -v "$name" '%s/%s' "$PWD" "${!name}"
done
rm -rf "$bericht" || die "rm $bericht scheitert"
mkdir -p "$bericht" || die "mkdir $bericht scheitert"
arbeit="$(mktemp -d)" || die "mktemp scheitert"
trap 'rm -rf "$arbeit"' EXIT

# (1) Konfiguration: UNTERGRENZE[modul] ist eine Zahl oder testkit, ZIEL[modul] ein eigenes Ziel ausser ziel.
[ -f "$konfiguration" ] && [ -r "$konfiguration" ] || die "$konfiguration fehlt oder ist nicht lesbar"
declare -A UNTERGRENZE=() ZIEL=()
zeile_gesehen=0 ziele_gesehen=0
while IFS= read -r zeile || [ -n "$zeile" ]; do
	[[ "$zeile" =~ ^[[:space:]]*(#|$) ]] && continue
	if [[ "$zeile" == "ziele: "* ]]; then
		[ "$ziele_gesehen" -eq 0 ] || die "$konfiguration: mehr als eine Zeile ziele"
		ziele_gesehen=1
		vorher=""
		[ -n "${zeile#ziele: }" ] && [[ "$zeile" != *, ]] ||
			die "$konfiguration: Zeile ziele ohne Eintrag oder mit leerem Eintrag"
		IFS=',' read -r -a eintraege <<<"${zeile#ziele: }"
		for eintrag in "${eintraege[@]}"; do
			eintrag="${eintrag# }"
			[[ "$eintrag" =~ ^([a-z0-9][a-z0-9.-]*)\ ([0-9]+)$ ]] || die "$konfiguration: Ziel '$eintrag'"
			m="${BASH_REMATCH[1]}" w="${BASH_REMATCH[2]}"
			[[ "$w" =~ ^(0|[1-9][0-9]?|100)$ ]] || die "$konfiguration: Ziel $w von $m liegt nicht in 0 bis 100"
			[ "$w" != "$ziel" ] || die "$konfiguration: Ziel $w von $m ist das Ziel aller Module und steht nicht in ziele"
			[ -z "${ZIEL[$m]+x}" ] || die "$konfiguration: Ziel von $m steht doppelt"
			[ -z "$vorher" ] || [[ "$vorher" < "$m" ]] || die "$konfiguration: Ziel von $m steht nicht aufsteigend nach $vorher"
			vorher="$m"
			ZIEL[$m]="$w"
		done
		continue
	fi
	[[ "$zeile" == "untergrenzen: "* ]] || die "$konfiguration: fremde Zeile: $zeile"
	[ "$zeile_gesehen" -eq 0 ] || die "$konfiguration: mehr als eine Zeile untergrenzen"
	zeile_gesehen=1
	vorher=""
	rest="${zeile#untergrenzen: }"
	[ -n "$rest" ] && [[ "$rest" != *, ]] ||
		die "$konfiguration: Zeile untergrenzen ohne Eintrag oder mit leerem Eintrag"
	IFS=',' read -r -a eintraege <<<"$rest"
	for eintrag in "${eintraege[@]}"; do
		eintrag="${eintrag# }"
		[[ "$eintrag" =~ ^([a-z0-9][a-z0-9.-]*)\ (testkit|[0-9]+)$ ]] || die "$konfiguration: Eintrag '$eintrag'"
		m="${BASH_REMATCH[1]}" w="${BASH_REMATCH[2]}"
		if [ "$w" = testkit ]; then
			[[ "$TESTKITS" == *" $m "* ]] ||
				die "$konfiguration: $m traegt testkit, die Ausnahme gilt allein fuer$TESTKITS"
		else
			[[ "$w" =~ ^(0|[1-9][0-9]?|100)$ ]] || die "$konfiguration: Untergrenze $w von $m liegt nicht in 0 bis 100"
		fi
		[ -z "$vorher" ] || [[ "$vorher" < "$m" ]] || die "$konfiguration: $m steht nicht aufsteigend nach $vorher"
		vorher="$m"
		UNTERGRENZE[$m]="$w"
	done
done <"$konfiguration"
[ "$zeile_gesehen" -eq 1 ] || die "$konfiguration: keine Zeile untergrenzen"

# (2) Werkzeug der Auswertung
[ -f "$werkzeug" ] || die "$werkzeug fehlt — make test"
java_home="$(awk -F '\t' '$1 == "java" { print $2 }' "$werkzeug")"
klassenpfad="$(awk -F '\t' '$1 == "klassenpfad" { print $2 }' "$werkzeug")"
[ -x "$java_home/bin/java" ] && [ -n "$klassenpfad" ] || die "$werkzeug nennt kein JDK oder keinen Klassenpfad"
[ -f "$module" ] || die "$module fehlt — make test"

# (3) Herkunft: jede Einheit eine gemessene aus make test, PASS, mit Messdatei ihres Hashs.
[ -f "$jvm_ziele" ] || die "$jvm_ziele fehlt"
[ -f "$einheiten" ] || die "$einheiten fehlt — make test"
[ -f "$herkunft" ] || die "$herkunft fehlt — make test (ein gruener Lauf legt sie ab)"
: >"$arbeit/einheiten"
declare -a messdateien=()
LC_ALL=C sort "$herkunft" >"$arbeit/herkunft"
while IFS=$'\t' read -r kennung entscheidung hash ergebnis datei rest || [ -n "${kennung:-}" ]; do
	[ -n "$kennung" ] && [ -n "$datei" ] && [ -z "${rest:-}" ] || die "$herkunft: Zeile ohne fuenf Felder: $kennung"
	case "$entscheidung" in gelaufen | stichprobe | uebernommen | nicht-stempelbar) ;;
	*) die "$herkunft: $kennung mit unbekannter Entscheidung $entscheidung" ;;
	esac
	rc=0
	bash "$root/tools/repo/stempel.sh" gemessen "$kennung" "$jvm_ziele" || rc=$?
	case "$rc" in
	0) ;;
	1) die "$herkunft: $kennung ist keine gemessene Einheit aus make test (test-<Projekt>-jdk<Uebersetzungsziel>)" ;;
	*) die "$herkunft: stempel.sh gemessen scheitert fuer $kennung" ;;
	esac
	grep -qxF -- "$kennung" "$einheiten" || die "$herkunft: $kennung ist keine Einheit des letzten make test ($einheiten)"
	[ "$ergebnis" = PASS ] || die "$kennung ist $ergebnis, nicht PASS — gemessen ist nur eine Einheit mit PASS"
	[[ "$datei" == /* ]] || datei="$root/$datei"
	[ -f "$datei" ] && [ ! -L "$datei" ] || die "$kennung: Messdatei $datei fehlt"
	[ "$(head -n 3 "$datei")" = "$(printf 'format 1\neinheit %s\nhash %s' "$kennung" "$hash")" ] ||
		die "$kennung: Messdatei $datei traegt nicht den Kopf format 1, einheit $kennung, hash $hash"
	messdateien+=("$datei")
	printf '%s\t%s\t%s\t%s\n' "$kennung" "$entscheidung" "$hash" "$ergebnis" >>"$arbeit/einheiten"
done <"$arbeit/herkunft"
[ "${#messdateien[@]}" -gt 0 ] || die "$herkunft nennt keine gemessene Einheit"

# (4) Auswertung
"$java_home/bin/java" -cp "$klassenpfad" openiam.abdeckung.Abdeckung auswerten "$module" "$bericht/roh.txt" \
	"$jdbc_ausnahmen" "$quellwurzel" "${messdateien[@]}" >"$arbeit/java.log" 2>&1 || {
	cat "$arbeit/java.log" >&2
	die "die Auswertung scheiterte"
}
if grep -q '^befund' "$bericht/roh.txt"; then
	grep '^befund' "$bericht/roh.txt" | cut -f2- | sed 's/^/coverage-check: Befund der Auswertung: /' >&2
	die "die Auswertung meldet Befunde"
fi

# (5) Module gegen die Konfiguration
declare -A GESEHEN=()
: >"$arbeit/ergebnis"
grep '^modul' "$bericht/roh.txt" >"$arbeit/module" || true
fail=0
while IFS=$'\t' read -r art name lc lt bc bt; do
	[ "$art" = modul ] || die "fremde Zeile der Auswertung: $art"
	[ "$lt" -gt 0 ] || continue
	GESEHEN[$name]=1
	[ -n "${UNTERGRENZE[$name]+x}" ] || die "Modul $name hat Hauptcode, aber keinen Eintrag in $konfiguration"
	untergrenze="${UNTERGRENZE[$name]}"
	modulziel="${ZIEL[$name]:-$ziel}"
	p10=$((lc * 1000 / lt))
	abstand=0
	[ "$p10" -ge $((modulziel * 10)) ] || abstand=$((modulziel * 10 - p10))
	if [ "$untergrenze" = testkit ]; then
		[ -z "${ZIEL[$name]+x}" ] || die "Ziel von $name in $konfiguration an einem Modul mit testkit"
		modulziel=- abstand=-
	fi
	nach_regel=0
	[ "$lc" -eq 0 ] || nach_regel=$((5 * ((lc * 20 + lt - 1) / lt - 1)))
	if [ "$untergrenze" = testkit ]; then
		ergebnis=PASS
	elif [ $((lc * 100)) -ge $((untergrenze * lt)) ]; then
		ergebnis=PASS
	else
		ergebnis=FAIL
		fail=1
	fi
	printf '%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\n' "$name" "$ergebnis" "$untergrenze" "$lc" "$lt" "$bc" "$bt" \
		"$modulziel" "$abstand" "$nach_regel" >>"$arbeit/ergebnis"
done <"$arbeit/module"
for name in "${!UNTERGRENZE[@]}"; do
	[ -n "${GESEHEN[$name]+x}" ] || die "Eintrag $name in $konfiguration nennt kein Modul mit Hauptcode"
done
for name in "${!ZIEL[@]}"; do
	[ -n "${GESEHEN[$name]+x}" ] || die "Ziel von $name in $konfiguration nennt kein Modul mit Hauptcode"
done

# (6) Bericht
prozent() {
	local g="$1" t="$2"
	if [ "$t" -eq 0 ]; then printf -- '-'; else printf '%d.%d %%' $((g * 1000 / t / 10)) $((g * 1000 / t % 10)); fi
}
zehntel() { printf '%d.%d' $(($1 / 10)) $(($1 % 10)); }
status=PASS
[ "$fail" -eq 0 ] || status=FAIL
anzahl=0 fehler=0
{
	printf '{"gate":"coverage-check","status":"%s","ziel":%s,"befunde":[' "$status" "$ziel"
	trenner=""
	while IFS=$'\t' read -r name ergebnis untergrenze lc lt bc bt modulziel abstand nach_regel; do
		ausnahme=null grenze="$untergrenze" hoeher=null modulziel_json="$modulziel" abstand_json=
		if [ "$untergrenze" = testkit ]; then
			ausnahme='"testkit"' grenze=null modulziel_json=null abstand_json=null
		elif [ "$nach_regel" -gt "$untergrenze" ]; then
			hoeher="$nach_regel"
		fi
		printf '%s{"ruleId":"%s","modul":"%s","ergebnis":"%s","exceptionId":null,"ausnahme":%s,' "$trenner" "$regel" \
			"$name" "$ergebnis" "$ausnahme"
		printf '"zeilenGedeckt":%s,"zeilenGesamt":%s,"zweigeGedeckt":%s,"zweigeGesamt":%s,' "$lc" "$lt" "$bc" "$bt"
		[ -n "$abstand_json" ] || abstand_json="$(zehntel "$abstand")"
		printf '"untergrenze":%s,"ziel":%s,"abstandZiel":%s,"regelUntergrenze":%s}' "$grenze" "$modulziel_json" \
			"$abstand_json" "$hoeher"
		trenner=","
	done <"$arbeit/ergebnis"
	printf '],"klassenausnahmen":['
	trenner=""
	while IFS=$'\t' read -r art name quelle grund lc lt bc bt; do
		[ "$art" = jdbc-ausnahme ] || continue
		printf '%s{"modul":"%s","quelle":"%s","grund":"%s",' "$trenner" "$name" "$quelle" "$grund"
		printf '"zeilenGedeckt":%s,"zeilenGesamt":%s,"zweigeGedeckt":%s,"zweigeGesamt":%s}' "$lc" "$lt" "$bc" "$bt"
		trenner=","
	done <"$bericht/roh.txt"
	printf '],"einheiten":['
	trenner=""
	while IFS=$'\t' read -r kennung entscheidung hash ergebnis; do
		printf '%s{"einheit":"%s","herkunft":"%s","hash":"%s","ergebnis":"%s"}' "$trenner" "$kennung" "$entscheidung" \
			"$hash" "$ergebnis"
		trenner=","
	done <"$arbeit/einheiten"
	printf ']}\n'
} >"$bericht/coverage-check.json"
{
	while IFS=$'\t' read -r name ergebnis untergrenze lc lt bc bt modulziel abstand nach_regel; do
		anzahl=$((anzahl + 1))
		printf '  <testcase classname="%s" name="%s">' "$name" "$regel"
		if [ "$ergebnis" = FAIL ]; then
			fehler=$((fehler + 1))
			printf '<failure message="%s: Zeilen %s unter der Untergrenze %s %%"/>' "$name" "$(prozent "$lc" "$lt")" \
				"$untergrenze"
		fi
		printf '</testcase>\n'
	done <"$arbeit/ergebnis"
	printf '%s\n' "$anzahl $fehler" >"$arbeit/zahlen"
} >"$arbeit/faelle"
read -r anzahl fehler <"$arbeit/zahlen"
{
	printf '<?xml version="1.0" encoding="UTF-8"?>\n'
	printf '<testsuite name="coverage-check" tests="%s" failures="%s" errors="0">\n' "$anzahl" "$fehler"
	cat "$arbeit/faelle"
	printf '</testsuite>\n'
} >"$bericht/coverage-check.xml"

while IFS=$'\t' read -r name ergebnis untergrenze lc lt bc bt modulziel abstand nach_regel; do
	if [ "$untergrenze" = testkit ]; then
		grenze="Ausnahme testkit, ohne Ziel"
	else
		grenze="Untergrenze $untergrenze %, Abstand zum Ziel $modulziel %: $(zehntel "$abstand")"
	fi
	printf '%s: Zeilen %s (%s/%s), Zweige %s (%s/%s), %s %s\n' "$name" \
		"$(prozent "$lc" "$lt")" "$lc" "$lt" "$(prozent "$bc" "$bt")" "$bc" "$bt" "$grenze" "$ergebnis"
	if [ "$ergebnis" = FAIL ]; then
		echo "coverage-check: $name Zeilen $(prozent "$lc" "$lt") unter der Untergrenze $untergrenze %" >&2
	elif [ "$untergrenze" != testkit ] && [ "$nach_regel" -gt "$untergrenze" ]; then
		echo "coverage-check: Hinweis: $name — nach der Regel waere die Untergrenze $nach_regel %, sie ist $untergrenze %"
	fi
done <"$arbeit/ergebnis"
while IFS=$'\t' read -r art name quelle grund lc lt bc bt; do
	[ "$art" = jdbc-ausnahme ] || continue
	printf 'coverage-check: JDBC-Ausnahme %s %s (%s), Zeilen %s/%s, Zweige %s/%s\n' \
		"$name" "$quelle" "$grund" "$lc" "$lt" "$bc" "$bt"
done <"$bericht/roh.txt"
echo "coverage-check: $anzahl Module, davon $fehler unter der Untergrenze; ${#messdateien[@]} Messdateien;" \
	"Bericht unter ${bericht#"$root"/}" >&2
[ "$fail" -eq 0 ] || exit 1
