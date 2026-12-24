#!/usr/bin/env bash
# solid-check.sh — das Gate `make solid-check` (SPEC-077, SPEC-080, SPEC-081, SPEC-111; ADR-0014).
# Aufruf: solid-check.sh [--quellen <verz>] [--ausnahmen <datei>] [--konfig <datei>] [--bericht <verz>]
#                        [--heute <JJJJ-MM-TT>] [--zeit-traeger <pfad>] [--planung <verz>] [--nur-ausnahmen]
# Pruefmenge: die Kotlin- und Java-Dateien aus `git ls-files -co --exclude-standard` ausser unter docs/, tools/ und
# .harness/; mit --quellen allein die unter <verz> (relativ zur Wurzel). Vorgaben: Ausnahmen tools/repo/solid/ausnahmen.txt,
# Detekt-Konfiguration tools/repo/solid/detekt.yml, Bericht build/reports/solid-check/, heute das Datum in UTC, Planung
# docs/plan/planning, Traeger der Wanduhr
# blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractClock.kt.
# Regeln: SOLID-SUP-01 (Kotlin: Konsist, tools/repo/solid/pruefer; Java: Textmuster @SuppressWarnings ausserhalb von
# Kommentaren, Zeichenketten und Textbloecken), SOLID-ZEIT-01 und die vier Schwellen aus SPEC-178 bis SPEC-181 (Detekt);
# die Regel-ID einer Schwelle ist ihr Name.
# SOLID-ZEIT-01 (ADR-0106 Nr. 3): in der Zone (Pfade mit /src/test/ und /src/testFixtures/, unter
# blf/testing/*/src/main/ und iam/testing/*/src/main/), ausser im Traeger der Wanduhr, ist jeder Aufruf von Thread.sleep, TimeUnit.<Einheit>.sleep,
# sleep auf einer statisch importierten Einheit, sleep ohne Empfaenger nach statischem Import aus Thread und
# settle ein Befund, ebenso await, get, poll, tryAcquire, tryLock und awaitTermination mit einem Argument, das den Namen
# TimeUnit oder Duration oder eine Einheit von TimeUnit traegt. Kotlin: Konsist (solid.Wartezeit); Java: dieselben
# Muster als Text ausserhalb von Kommentaren, Zeichenketten und Textbloecken. Gemeldet wird die Zeile des Aufrufs mit
# Empfaenger.
# Ausnahmen (SPEC-080): je Zeile exceptionId|ruleId|scope|owner|rationale|approvedBy|expiresAt|reviewIssue, Zeilen mit #
# und Leerzeilen zaehlen nicht. ruleId ist eine der vier Schwellen oder SOLID-ZEIT-01, scope eine Datei der Pruefmenge, expiresAt ein Tag
# JJJJ-MM-TT, gueltig bis einschliesslich. Eine gueltige Ausnahme deckt jeden Befund ihrer Regel in ihrer Datei
# (Ergebnis PASS), eine abgelaufene laesst ihn stehen (FAIL, mit exceptionId), auch neben einer gueltigen; ohne Befund
# steht sie als FAIL mit Zeile 0. reviewIssue ist die Kennung slice-<Nummer> des Slice, der sie aufloest (ADR-0221):
# offen, wenn sein Plan <Kennung>-*.md unmittelbar in open/, next/ oder in-progress/ der Planung liegt und keiner mit
# dieser Kennung in done/ oder darunter.
# --nur-ausnahmen: allein Pruefmenge und Ausnahmen, ohne Ablauf, Konfiguration und Werkzeuge; Exit 0 oder 2. Der letzte
# Bericht unter <bericht> bleibt, wie er ist. Aufrufer: tools/repo/d-check-gestempelt.sh.
# Zusage: Exit 0, wenn kein Befund FAIL ist; Exit 1 sonst; Exit 2 (SPEC-121 Nr. 4) vor dem Start der Werkzeuge, wenn eine
# Ausnahme ein leeres Feld, nicht acht Felder, eine fremde Regel, eine Datei ausserhalb der Pruefmenge, einen ungueltigen
# Tag, eine doppelte exceptionId oder keinen offenen Slice in reviewIssue traegt, wenn die Konfiguration excludes,
# includes oder ignoreAnnotated nennt, der Regelsatz complexity oder eine der vier Regeln nicht genau einmal active: true ist oder TooManyFunctions ausser
# Interfaces etwas begrenzt, wenn die Pruefmenge keine Kotlin-Datei, einen Pfad mit ':' oder Zeilenumbruch oder einen
# Kotlin-Pfad mit Leerraum fuehrt oder die Wurzel ':' oder Leerraum enthaelt; danach, wenn ein
# Werkzeug scheitert, keinen Bericht schreibt oder eine unbekannte Regel meldet. Vor dem Start der Werkzeuge steht auf stderr die Zeile `solid-check: Werkzeuge starten`.
# Bericht: je Befund eine Zeile `pfad:zeile: regel ergebnis [exceptionId]` auf stdout; unter <bericht> befunde.txt
# (regel|modul|datei|zeile|ergebnis|exceptionId), solid-check.json (gate, status und je Befund ruleId, modul, datei, zeile,
# ergebnis, exceptionId; SPEC-081) und solid-check.xml (JUnit), dazu die Rohberichte
# detekt.xml, suppression.txt und wartezeit.txt. Modul ist das Verzeichnis vor /src/ im Pfad, sonst das erste.
# Kopplung: tools/repo/gradle.sh solid faehrt die Werkzeuge; tools/repo/solid-fixtures.sh prueft dieses Skript.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
quellen=""
ausnahmen="$root/tools/repo/solid/ausnahmen.txt"
konfig="$root/tools/repo/solid/detekt.yml"
bericht="$root/build/reports/solid-check"
heute=""
planung="$root/docs/plan/planning"
nur_ausnahmen=""
traeger="blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractClock.kt"
schwellen=(MAX_CYCLOMATIC_COMPLEXITY MAX_LINES_PER_FUNCTION MAX_LINES_PER_CLASS MAX_FUNCTIONS_PER_INTERFACE)
# Regeln, fuer die eine Ausnahme gilt; SOLID-SUP-01 kennt keine.
ausnehmbar=("${schwellen[@]}" SOLID-ZEIT-01)
regeln=(CyclomaticComplexMethod LongMethod LargeClass TooManyFunctions)

die() {
	echo "solid-check: $*" >&2
	if [ -d "$bericht" ]; then
		printf '{"gate":"solid-check","status":"ERROR","befunde":[]}\n' >"$bericht/solid-check.json"
	fi
	exit 2
}

while [ $# -gt 0 ]; do
	if [ "$1" = --nur-ausnahmen ]; then
		nur_ausnahmen=1
		shift
		continue
	fi
	[ $# -ge 2 ] || die "Option $1 ohne Wert"
	case "$1" in
	--quellen) quellen="$2" ;;
	--ausnahmen) ausnahmen="$2" ;;
	--konfig) konfig="$2" ;;
	--bericht) bericht="$2" ;;
	--heute) heute="$2" ;;
	--zeit-traeger) traeger="$2" ;;
	--planung) planung="$2" ;;
	*) die "unbekannte Option $1" ;;
	esac
	shift 2
done
arbeit="$(mktemp -d)" || die "mktemp scheitert"
trap 'rm -rf "$arbeit"' EXIT
[ -z "$nur_ausnahmen" ] || bericht="$arbeit/bericht"
for name in ausnahmen konfig bericht planung; do
	[[ "${!name}" == /* ]] || printf -v "$name" '%s/%s' "$PWD" "${!name}"
done

# tag_gueltig <wert>: Exit 0, wenn <wert> ein Tag JJJJ-MM-TT des gregorianischen Kalenders ist.
tag_gueltig() {
	[[ "$1" =~ ^([0-9]{4})-([0-9]{2})-([0-9]{2})$ ]] || return 1
	local j=$((10#${BASH_REMATCH[1]})) m=$((10#${BASH_REMATCH[2]})) t=$((10#${BASH_REMATCH[3]})) max=31
	[ "$m" -ge 1 ] && [ "$m" -le 12 ] && [ "$t" -ge 1 ] || return 1
	case "$m" in
	4 | 6 | 9 | 11) max=30 ;;
	2) if [ $((j % 4)) -eq 0 ] && { [ $((j % 100)) -ne 0 ] || [ $((j % 400)) -eq 0 ]; }; then max=29; else max=28; fi ;;
	esac
	[ "$t" -le "$max" ]
}

[ -n "$heute" ] || heute="$(date -u +%Y-%m-%d)" || die "date scheitert"
tag_gueltig "$heute" || die "--heute $heute ist kein Tag JJJJ-MM-TT"
rm -rf "$bericht" || die "rm $bericht scheitert"
mkdir -p "$bericht" || die "mkdir $bericht scheitert"

# (1) die Pruefmenge; Detekt liest die Kotlin-Pfade als <Wurzel>/<Pfad>, mit ':' verbunden, aus einer Argumentdatei, deren
# Zeilen an Leerraum getrennt werden.
case "$root" in
*:* | *[[:space:]]*) die "Wurzel mit ':' oder Leerraum: $root" ;;
esac
if [ -n "$quellen" ]; then
	[ -d "$root/$quellen" ] || die "--quellen $quellen ist kein Verzeichnis unter $root"
	git -C "$root" ls-files -co --exclude-standard -z -- "$quellen" >"$arbeit/alle" || die "git ls-files scheitert"
else
	git -C "$root" ls-files -co --exclude-standard -z -- . ':(exclude)docs' ':(exclude)tools' ':(exclude).harness' \
		>"$arbeit/alle" || die "git ls-files scheitert"
fi
: >"$arbeit/kotlin"
: >"$arbeit/java"
while IFS= read -r -d '' pfad; do
	[ -f "$root/$pfad" ] || continue
	case "$pfad" in
	*:* | *$'\n'*) die "Pfad mit ':' oder Zeilenumbruch: $pfad" ;;
	*[[:space:]]*.kt) die "Kotlin-Pfad mit Leerraum: $pfad" ;;
	*.kt) printf '%s\n' "$pfad" >>"$arbeit/kotlin" ;;
	*.java) printf '%s\n' "$pfad" >>"$arbeit/java" ;;
	esac
done <"$arbeit/alle"
[ -s "$arbeit/kotlin" ] || die "die Pruefmenge fuehrt keine Kotlin-Datei"
sort -o "$arbeit/kotlin" "$arbeit/kotlin"
sort -o "$arbeit/java" "$arbeit/java"
cat "$arbeit/kotlin" "$arbeit/java" >"$arbeit/menge"
# Die Zone von SOLID-ZEIT-01 ohne den Traeger der Wanduhr.
zone() {
	grep -E '(^|/)src/(test|testFixtures)/|^(blf|iam)/testing/[^/]+/src/main/' "$1" | grep -vxF -- "$traeger" || true
}
zone "$arbeit/kotlin" >"$arbeit/zeit-kotlin"
zone "$arbeit/java" >"$arbeit/zeit-java"

# (2) die Ausnahmen, vor der Konfiguration und dem ersten Werkzeug
# slice_offen <kennung> <stelle>: endet mit Exit 2, wenn der aufloesende Slice nicht offen ist (SPEC-080). done/ zaehlt
# zuerst: Ein Plan dort schliesst den Slice ab, auch neben einem offenen.
slice_offen() {
	local -a offen=() fertig=()
	[[ "$1" =~ ^slice-[0-9]{3,}$ ]] || die "$2: reviewIssue $1 hat nicht die Form slice-<Nummer> (SPEC-080)"
	[ -d "$planung" ] || die "$planung ist kein Verzeichnis"
	shopt -s nullglob globstar
	fertig=("$planung"/done/**/"$1"-*.md)
	offen=("$planung"/{open,next,in-progress}/"$1"-*.md)
	shopt -u nullglob globstar
	[ "${#fertig[@]}" -eq 0 ] || die "$2: $1 ist abgeschlossen (${fertig[0]#"$planung"/}), die Ausnahme gilt nicht (SPEC-080)"
	[ "${#offen[@]}" -gt 0 ] || die "$2: der Plan von $1 liegt nicht in open/, next/ oder in-progress/ (SPEC-080)"
}
[ -r "$ausnahmen" ] || die "$ausnahmen fehlt"
: >"$arbeit/ausnahmen"
declare -A GESEHEN=()
nr=0
while IFS= read -r zeile || [ -n "$zeile" ]; do
	nr=$((nr + 1))
	[[ "$zeile" =~ ^[[:space:]]*(#|$) ]] && continue
	IFS='|' read -r -a feld <<<"$zeile|"
	[ "${#feld[@]}" -eq 8 ] || die "$ausnahmen:$nr: ${#feld[@]} Felder, erwartet 8 (SPEC-080)"
	for i in "${!feld[@]}"; do
		feld[i]="$(printf '%s' "${feld[i]}" | sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//')"
		[ -n "${feld[i]}" ] || die "$ausnahmen:$nr: Feld $((i + 1)) ist leer — die Ausnahme ist unvollstaendig (SPEC-080)"
	done
	id="${feld[0]}" regel="${feld[1]}" scope="${feld[2]}" ablauf="${feld[6]}"
	[ -z "${GESEHEN[$id]+x}" ] || die "$ausnahmen:$nr: exceptionId $id steht doppelt"
	GESEHEN[$id]=1
	case " ${ausnehmbar[*]} " in
	*" $regel "*) ;;
	*) die "$ausnahmen:$nr: Regel $regel ist keine Schwelle von solid-check und nicht SOLID-ZEIT-01; SOLID-SUP-01 kennt keine Ausnahme (SPEC-111)" ;;
	esac
	grep -qxF -- "$scope" "$arbeit/menge" || die "$ausnahmen:$nr: $scope ist keine Datei der Pruefmenge (scope-fremd)"
	tag_gueltig "$ablauf" || die "$ausnahmen:$nr: expiresAt $ablauf ist kein Tag JJJJ-MM-TT"
	slice_offen "${feld[7]}" "$ausnahmen:$nr: Ausnahme $id"
	printf '%s|%s|%s|%s\n' "$id" "$regel" "$scope" "$ablauf" >>"$arbeit/ausnahmen"
done <"$ausnahmen"
[ -z "$nur_ausnahmen" ] || {
	echo "solid-check: ${#GESEHEN[@]} Ausnahme(n) ohne Verstoss, Ablauf nicht geprueft" >&2
	exit 0
}

# (3) die Detekt-Konfiguration: Eine Ueberschreitung geht allein ueber eine Ausnahme durch, nie ueber den Linter.
[ -r "$konfig" ] || die "$konfig fehlt"
if grep -Ev '^[[:space:]]*(#|$)' "$konfig" | grep -Eq '(^|[[:space:]{,])["'"'"']?(excludes|includes|ignoreAnnotated[A-Za-z]*)["'"'"']?[[:space:]]*:'; then
	die "$konfig nennt excludes, includes oder ignoreAnnotated — eine Ausnahme steht allein in $ausnahmen"
fi
# block <regel>: die Zeilen des Blocks `  <regel>:` unter complexity, ohne Kommentare.
block() {
	awk -v r="  $1:" '
		/^[^ #]/ { in_c = ($0 == "complexity:") ; in_r = 0; next }
		in_c && /^  [^ #]/ { in_r = ($0 == r); next }
		in_r && /^    [^ #]/ { print }
	' "$konfig"
}
[ "$(awk '/^[^ #]/ { in_c = ($0 == "complexity:"); next } in_c && /^  active:/ { print }' "$konfig")" = '  active: true' ] ||
	die "$konfig: der Regelsatz complexity ist nicht genau einmal active: true"
for regel in "${regeln[@]}"; do
	[ "$(block "$regel" | grep '^    active:' || true)" = '    active: true' ] ||
		die "$konfig: $regel ist nicht genau einmal active: true"
done
for art in File Class Object Enum; do
	block TooManyFunctions | grep -qx "    allowedFunctionsPer$art: 2147483647" ||
		die "$konfig: TooManyFunctions begrenzt allowedFunctionsPer$art; die Regel zaehlt allein Interfaces (SPEC-181)"
done

# (4) die Werkzeuge
echo "solid-check: Werkzeuge starten ($(wc -l <"$arbeit/kotlin" | tr -d ' ') Kotlin-, $(wc -l <"$arbeit/java" |
	tr -d ' ') Java-Dateien)" >&2
bash "$root/tools/repo/gradle.sh" solid "$arbeit/kotlin" "$konfig" "$bericht" "$arbeit/zeit-kotlin" \
	>"$arbeit/gradle.log" 2>&1 || {
	cat "$arbeit/gradle.log" >&2
	die "der Lauf von Detekt und Konsist scheiterte"
}
[ -f "$bericht/detekt.xml" ] || die "Detekt schrieb keinen Bericht"
[ -f "$bericht/suppression.txt" ] && [ -f "$bericht/wartezeit.txt" ] || die "Konsist schrieb keinen Bericht"

# Befunde als regel|datei|zeile
: >"$arbeit/roh"
awk '
	function wert(s, k,    m) { if (match(s, k "=\"[^\"]*\"")) { m = substr(s, RSTART + length(k) + 2, RLENGTH - length(k) - 3); gsub(/&quot;/, "\"", m); gsub(/&apos;/, "'"'"'", m); gsub(/&lt;/, "<", m); gsub(/&gt;/, ">", m); gsub(/&amp;/, "\\&", m); return m } return "" }
	/<file / { datei = wert($0, "name") }
	/<error / { print wert($0, "source") "|" datei "|" wert($0, "line") }
' "$bericht/detekt.xml" >"$arbeit/detekt" || die "awk scheitert"
while IFS='|' read -r quelle datei zeile; do
	regel=""
	for i in "${!regeln[@]}"; do
		[ "$quelle" != "detekt.${regeln[i]}" ] || regel="${schwellen[i]}"
	done
	[ -n "$regel" ] || die "Detekt meldet die unbekannte Regel $quelle in $datei:$zeile"
	grep -qxF -- "$datei" "$arbeit/kotlin" || die "Detekt meldet $datei ausserhalb der Pruefmenge"
	printf '%s|%s|%s\n' "$regel" "$datei" "$zeile" >>"$arbeit/roh"
done <"$arbeit/detekt"
while IFS= read -r ort; do
	[[ "$ort" =~ ^(.+):([0-9]+)$ ]] || die "Konsist meldet eine fremde Zeile: $ort"
	printf 'SOLID-SUP-01|%s|%s\n' "${BASH_REMATCH[1]}" "${BASH_REMATCH[2]}" >>"$arbeit/roh"
done <"$bericht/suppression.txt"
while IFS= read -r ort; do
	[[ "$ort" =~ ^(.+):([0-9]+)$ ]] || die "Konsist meldet eine fremde Zeile: $ort"
	grep -qxF -- "${BASH_REMATCH[1]}" "$arbeit/zeit-kotlin" || die "Konsist meldet ${BASH_REMATCH[1]} ausserhalb der Zone"
	printf 'SOLID-ZEIT-01|%s|%s\n' "${BASH_REMATCH[1]}" "${BASH_REMATCH[2]}" >>"$arbeit/roh"
done <"$bericht/wartezeit.txt"
# Java: Ein Vorlauf ersetzt Kommentare, Zeichenketten, Zeichen und Textbloecke durch Leerzeichen und laesst die
# Zeilenumbrueche stehen; die Muster laufen ueber den bereinigten Text.
# rein <datei>: der bereinigte Text von <datei> auf stdout.
rein() {
	awk '
		{ text = text $0 "\n" }
		END {
			n = length(text); st = 0; i = 1; rein = ""
			# st: 0 Code, 1 Zeilenkommentar, 2 Blockkommentar, 3 Zeichenkette, 4 Zeichen, 5 Textblock
			while (i <= n) {
				c = substr(text, i, 1); c2 = substr(text, i, 2); c3 = substr(text, i, 3)
				if (st == 0) {
					if (c2 == "//") { st = 1; rein = rein "  "; i += 2; continue }
					if (c2 == "/*") { st = 2; rein = rein "  "; i += 2; continue }
					if (c3 == "\"\"\"") { st = 5; rein = rein "   "; i += 3; continue }
					if (c == "\"") { st = 3; rein = rein " "; i++; continue }
					if (c == "'"'"'") { st = 4; rein = rein " "; i++; continue }
					rein = rein c; i++; continue
				}
				if (c == "\n") { rein = rein "\n"; if (st == 1) st = 0; i++; continue }
				if (st == 2 && c2 == "*/") { st = 0; rein = rein "  "; i += 2; continue }
				if (st >= 3 && c == "\\" && substr(text, i + 1, 1) != "\n") { rein = rein "  "; i += 2; continue }
				if ((st == 3 && c == "\"") || (st == 4 && c == "'"'"'")) st = 0
				if (st == 5 && c3 == "\"\"\"") { st = 0; rein = rein "   "; i += 3; continue }
				rein = rein " "; i++
			}
			printf "%s", rein
		}
	' "$1"
}
# SOLID-SUP-01: @SuppressWarnings, auch voll qualifiziert und mit Leerraum oder Zeilenumbruch zwischen den Teilen;
# gemeldet wird die Zeile des @.
while IFS= read -r datei; do
	rein "$root/$datei" >"$arbeit/rein" || die "awk scheitert an $datei"
	awk -v d="$datei" '
		{ rein = rein $0 "\n" }
		END {
			n = length(rein); zeile = 1
			for (i = 1; i <= n; i++) {
				c = substr(rein, i, 1)
				if (c == "\n") zeile++
				if (c != "@") continue
				# Name hinter dem @: Teile und Punkte, Leerraum dazwischen ohne Grenze der Laenge.
				name = ""
				for (j = i + 1; j <= n; j++) {
					c = substr(rein, j, 1)
					if (c ~ /[ \t\r\n]/) continue
					if (c !~ /[A-Za-z0-9_$.]/) break
					name = name c
				}
				if (name ~ /^(java\.lang\.)?SuppressWarnings$/) print "SOLID-SUP-01|" d "|" zeile
			}
		}
	' "$arbeit/rein" >>"$arbeit/roh" || die "awk scheitert an $datei"
done <"$arbeit/java"
# SOLID-ZEIT-01 in Java: ein Name, Leerraum, dann die Klammer, ohne Typ davor (sonst eine Deklaration). sleep
# trifft auf Thread, TimeUnit.<Einheit> und eine statisch importierte Einheit, ohne Empfaenger nach
# import static java.lang.Thread.sleep oder java.lang.Thread.*; settle immer; die Namen mit Frist, wenn ein Argument bis
# zur schliessenden Klammer einen Fristnamen traegt. Gemeldet wird die Zeile des Anfangs des Empfaengers.
while IFS= read -r datei; do
	rein "$root/$datei" >"$arbeit/rein" || die "awk scheitert an $datei"
	awk -v d="$datei" '
		{ rein = rein $0 "\n" }
		END {
			n = length(rein)
			statisch = (rein ~ /import[ \t\r\n]+static[ \t\r\n]+java\.lang\.Thread\.(sleep|\*)[ \t\r\n]*;/)
			for (i = 1; i <= n; i++) {
				if (substr(rein, i, 1) != "(") continue
				# Name vor der Klammer
				j = i - 1
				while (j >= 1 && substr(rein, j, 1) ~ /[ \t\r\n]/) j--
				e = j
				while (j >= 1 && substr(rein, j, 1) ~ /[A-Za-z0-9_$]/) j--
				name = substr(rein, j + 1, e - j)
				if (name == "") continue
				# Eine Deklaration: vor dem Namen steht ein Typ (Bezeichner ausser einem Schluesselwort, oder >).
				v = j
				while (v >= 1 && substr(rein, v, 1) ~ /[ \t\r\n]/) v--
				if (v >= 1 && substr(rein, v, 1) == ">" && substr(rein, v - 1, 1) != "-") continue
				if (v >= 1 && substr(rein, v, 1) ~ /[A-Za-z0-9_$]/) {
					w = v
					while (w >= 1 && substr(rein, w, 1) ~ /[A-Za-z0-9_$]/) w--
					if (substr(rein, w + 1, v - w) !~ /^(return|throw|else|case|yield|assert)$/) continue
				}
				# Empfaenger: Teile und Punkte davor, Leerraum dazwischen
				k = j; empf = ""
				while (k >= 1) {
					m = k
					while (m >= 1 && substr(rein, m, 1) ~ /[ \t\r\n]/) m--
					if (m < 1 || substr(rein, m, 1) != ".") break
					m--
					while (m >= 1 && substr(rein, m, 1) ~ /[ \t\r\n]/) m--
					t = m
					while (m >= 1 && substr(rein, m, 1) ~ /[A-Za-z0-9_$]/) m--
					if (t == m) break
					empf = substr(rein, m + 1, t - m) (empf == "" ? "" : "." empf)
					k = m
				}
				treffer = 0
				if (name == "settle") treffer = 1
				if (name == "sleep" && empf ~ /^((java\.lang\.)?Thread|(java\.util\.concurrent\.)?TimeUnit\.[A-Z]+|NANOSECONDS|MICROSECONDS|MILLISECONDS|SECONDS|MINUTES|HOURS|DAYS)$/) treffer = 1
				if (name == "sleep" && empf == "" && statisch) treffer = 1
				if (name ~ /^(await|get|poll|tryAcquire|tryLock|awaitTermination)$/) {
					tiefe = 1; arg = ""
					for (p = i + 1; p <= n && tiefe > 0; p++) {
						c = substr(rein, p, 1)
						if (c == "(") tiefe++
						if (c == ")") tiefe--
						if (tiefe > 0) arg = arg c
					}
					if (arg ~ /(^|[^A-Za-z0-9_$])(TimeUnit|Duration|NANOSECONDS|MICROSECONDS|MILLISECONDS|SECONDS|MINUTES|HOURS|DAYS)([^A-Za-z0-9_$]|$)/) treffer = 1
				}
				if (!treffer) continue
				anfang = (empf == "" ? j + 1 : k + 1)
				while (substr(rein, anfang, 1) ~ /[ \t\r\n]/) anfang++
				zeile = 1
				for (p = 1; p < anfang; p++) if (substr(rein, p, 1) == "\n") zeile++
				print "SOLID-ZEIT-01|" d "|" zeile
			}
		}
	' "$arbeit/rein" >>"$arbeit/roh" || die "awk scheitert an $datei"
done <"$arbeit/zeit-java"

# (5) Ausnahmen anwenden: gueltig deckt (PASS), abgelaufen laesst stehen (FAIL mit exceptionId). Eine abgelaufene
# Ausnahme ohne Befund blockiert ebenso (SPEC-080): Sie steht als FAIL mit Zeile 0 im Bericht.
: >"$bericht/befunde.txt"
fail=0
while IFS='|' read -r id regel scope ablauf; do
	[[ "$ablauf" < "$heute" ]] || continue
	cut -d'|' -f1,2 "$arbeit/roh" | grep -qxF -- "$regel|$scope" || printf '%s|%s|0\n' "$regel" "$scope" >>"$arbeit/roh"
done <"$arbeit/ausnahmen"
sort -t'|' -k2,2 -k3,3n -k1,1 -u "$arbeit/roh" >"$arbeit/roh.sortiert" || die "sort scheitert"
while IFS='|' read -r regel datei zeile; do
	ergebnis=FAIL ausnahme=""
	# Eine abgelaufene Ausnahme blockiert auch neben einer gueltigen fuer dieselbe Regel und Datei (SPEC-080).
	abgelaufen=""
	while IFS='|' read -r id a_regel a_scope ablauf; do
		[ "$a_regel" = "$regel" ] && [ "$a_scope" = "$datei" ] || continue
		if [[ "$ablauf" < "$heute" ]]; then
			[ -n "$abgelaufen" ] || abgelaufen="$id"
		elif [ -z "$ausnahme" ]; then
			ergebnis=PASS ausnahme="$id"
		fi
	done <"$arbeit/ausnahmen"
	[ -z "$abgelaufen" ] || ergebnis=FAIL ausnahme="$abgelaufen"
	[ "$ergebnis" = PASS ] || fail=1
	modul="${datei%%/src/*}"
	if [ "$modul" = "$datei" ]; then modul="${datei%%/*}"; else modul="${modul##*/}"; fi
	printf '%s|%s|%s|%s|%s|%s\n' "$regel" "$modul" "$datei" "$zeile" "$ergebnis" "$ausnahme" >>"$bericht/befunde.txt"
done <"$arbeit/roh.sortiert"

# (6) Bericht
json() {
	local s="$1"
	s="${s//\\/\\\\}"
	s="${s//\"/\\\"}"
	printf '"%s"' "$s"
}
xml() {
	local s="$1"
	s="${s//&/&amp;}"
	s="${s//</&lt;}"
	s="${s//>/&gt;}"
	s="${s//\"/&quot;}"
	printf '%s' "$s"
}
status=PASS
[ "$fail" -eq 0 ] || status=FAIL
anzahl=0 fehler=0
{
	printf '{"gate":"solid-check","status":"%s","befunde":[' "$status"
	trenner=""
	while IFS='|' read -r regel modul datei zeile ergebnis ausnahme; do
		printf '%s{"ruleId":%s,"modul":%s,"datei":%s,"zeile":%s,"ergebnis":"%s","exceptionId":%s}' "$trenner" \
			"$(json "$regel")" "$(json "$modul")" "$(json "$datei")" "$zeile" "$ergebnis" \
			"$([ -n "$ausnahme" ] && json "$ausnahme" || printf null)"
		trenner=","
	done <"$bericht/befunde.txt"
	printf ']}\n'
} >"$bericht/solid-check.json"
{
	while IFS='|' read -r regel modul datei zeile ergebnis ausnahme; do
		anzahl=$((anzahl + 1))
		printf '  <testcase classname="%s" name="%s %s:%s">' "$(xml "$modul")" "$(xml "$regel")" "$(xml "$datei")" "$zeile"
		[ -z "$ausnahme" ] || printf '<properties><property name="exceptionId" value="%s"/></properties>' "$(xml "$ausnahme")"
		if [ "$ergebnis" = FAIL ]; then
			fehler=$((fehler + 1))
			printf '<failure message="%s"/>' "$(xml "$regel in $datei:$zeile${ausnahme:+, Ausnahme $ausnahme abgelaufen}")"
		fi
		printf '</testcase>\n'
	done <"$bericht/befunde.txt"
	printf '%s\n' "$anzahl $fehler" >"$arbeit/zahlen"
} >"$arbeit/faelle"
read -r anzahl fehler <"$arbeit/zahlen"
{
	printf '<?xml version="1.0" encoding="UTF-8"?>\n'
	printf '<testsuite name="solid-check" tests="%s" failures="%s" errors="0">\n' "$anzahl" "$fehler"
	cat "$arbeit/faelle"
	printf '</testsuite>\n'
} >"$bericht/solid-check.xml"

while IFS='|' read -r regel modul datei zeile ergebnis ausnahme; do
	printf '%s:%s: %s %s%s\n' "$datei" "$zeile" "$regel" "$ergebnis" "${ausnahme:+ $ausnahme}"
done <"$bericht/befunde.txt"
echo "solid-check: $anzahl Befund(e), davon $fehler FAIL; Bericht unter ${bericht#"$root"/}" >&2
[ "$fail" -eq 0 ] || exit 1
