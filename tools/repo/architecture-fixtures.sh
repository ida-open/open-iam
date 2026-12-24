#!/usr/bin/env bash
# architecture-fixtures.sh — Satz der negativen Beispiele von architecture-check (SPEC-082, ADR-0073 Nr. 1 und 2).
# Aufruf: architecture-fixtures.sh
# Zusage: Exit 0 genau dann, wenn
#   (1) ein Lauf von tools/repo/architecture-check.sh ueber eine Kopie des Arbeitsbaums, ueber die
#       tools/repo/architecture/beispiele/baum/ gelegt ist, mit Exit 1 endet und seine Befunde als Multimenge der Zeilen
#       `pfad:zeile: regel` gleich der Menge in tools/repo/architecture/beispiele/erwartet.txt sind, und
#   (2) dasselbe Skript fuer jede Schreibweise in schluessel (an das Ende und an den Anfang der Konfiguration
#       gesetzt), in schicht_schluessel (in die Zeile der Schicht kern-port gesetzt) und in schicht_zeilen (an die
#       Stelle dieser Zeile) vor dem Start von a-check mit Exit 2 und ohne Ausgabe von a-check endet (Schluesselprobe
#       der vier Schluessel nach SPEC-080; ein zweiter Lauf von a-check findet nicht statt), und
#   (3) erwartet.txt genau die Kennungen B01 bis B<beispiele> fuehrt, jede Datei B<nr>* im Beispielbaum eine dieser
#       Kennungen traegt, jede Build-Datei im Beispielbaum als Pfad einer erwarteten Zeile steht und jede Datei
#       mit der Zusage `pfad:0: ohne-befund` im Beispielbaum enthalten ist.
# Die Kopie enthaelt allein, was a-check liest: .a-check.yml, settings.gradle.kts, die beiden Sollformen
# und die versionierten und neuen Dateien unter blf/, iam/ und
# referenzanwendung/. Eine Build-Datei im Beispielbaum ersetzt die des Moduls ganz.
# erwartet.txt: je Zeile `B<nr> pfad:zeile: regel`; Leerzeilen und Zeilen mit # zaehlen nicht.
# Der Zeilenanker blf-testing in B39 steht fuer die Regelzeile dieses Moduls in .a-check.yml.
# Exit 1 bei einer Abweichung, Exit 2 bei einem Werkzeugfehler (A_CHECK_REF fehlt, Beispielbaum fehlt, a-check Exit 2).
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
beispiele="$root/tools/repo/architecture/beispiele"
pruefer="$root/tools/repo/architecture-check.sh"
# Vollstaendigkeit des Satzes: erwartet.txt fuehrt alle Kennungen von B01 bis beispiele_soll (ADR-0073 Nr. 2).
beispiele_soll=46
# Schreibweisen der Schluesselprobe, je Zeile ein YAML-Schnipsel, das der gepinnte a-check (a-check.mk) annimmt.
schluessel=(
	'allow: []'
	'"allow": []'
	"'allow': []"
	'"\x61llow": []'
	'markers: {ignore_symbols: []}'
	'"markers": {"ignore_symbols": []}'
	'build_edges: {dialect: gradle-kotlin, files: ["**/build.gradle.kts"], ignore_configurations: ["test*"]}'
	'build_edges: {dialect: gradle-kotlin, files: ["**/build.gradle.kts"], "ignore_configurations": ["test*"]}'
	"build_edges: {dialect: gradle-kotlin, files: ['**/build.gradle.kts'], 'ignore_configurations': ['test*']}"
	'build_edges: {dialect: gradle-kotlin, files: ["**/build.gradle.kts"], "\x69gnore_configurations": ["test*"]}'
	$'build_edges:\n  dialect: gradle-kotlin\n  files: ["**/build.gradle.kts"]\n  ignore_configurations:\n    - "test*"'
)
# Schreibweisen an einer Schicht: a-check nimmt acknowledge allein an einer Schicht mit der Rolle port an.
schicht_schluessel=(
	'acknowledge: {port-scope: "Probe"}'
	'"acknowledge": {port-scope: "Probe"}'
	"'acknowledge': {port-scope: 'Probe'}"
	'"\x61cknowledge": {port-scope: "Probe"}'
)
# Ganze Zeilen der Schicht kern-port: ein Apostroph in einem Wert vor und nach dem Escape, in doppelten
# Anfuehrungszeichen und ohne.
schicht_zeilen=(
	'  kern-port: {globs: ["blf/ports/blf-api/**", "it'"'"'s"], role: port, "\x61cknowledge": {port-scope: "it'"'"'s"}}'
	'  kern-port: {globs: ["blf/ports/blf-api/**", it'"'"'s], role: port, "\x61cknowledge": {port-scope: it'"'"'s}}'
)

die() {
	echo "architecture-fixtures: $*" >&2
	exit 2
}

[ -n "${A_CHECK_REF:-}" ] || die "A_CHECK_REF fehlt — Aufruf ueber make architecture-fixtures"
[ -d "$beispiele/baum" ] && [ -r "$beispiele/erwartet.txt" ] || die "$beispiele/baum oder erwartet.txt fehlt"

arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT
kopie="$arbeit/baum"
mkdir -p "$kopie"

# Was git kennt und im Arbeitsbaum liegt; eine geloeschte, noch versionierte Datei faellt heraus.
: >"$arbeit/dateien"
while IFS= read -r -d '' datei; do
	[ -e "$root/$datei" ] && printf '%s\0' "$datei" >>"$arbeit/dateien"
done < <(cd "$root" && git ls-files -z -co --exclude-standard -- .a-check.yml settings.gradle.kts \
	tools/repo/architecture-settings.gradle.kts tools/repo/architecture-referenzanwendung.gradle.kts \
	blf iam referenzanwendung)
(cd "$root" && tar --null -T "$arbeit/dateien" -cf -) | tar -xf - -C "$kopie"
# Aus dem Beispielbaum genau die Dateien, die git kennt (wie der Hash des Stempels, ADR-0070 Nr. 4 b)).
(cd "$beispiele/baum" && git ls-files -z -co --exclude-standard -- . >"$arbeit/beispieldateien") ||
	die "git ls-files im Beispielbaum scheitert"
(cd "$beispiele/baum" && tar --null -T "$arbeit/beispieldateien" -cf -) | tar -xf - -C "$kopie"

# B41 weicht allein an der Konfiguration der zusaetzlichen Testkante von der Sollform ab.
referenz_soll="$root/tools/repo/architecture-referenzanwendung.gradle.kts"
referenz_beispiel="$beispiele/baum/referenzanwendung/build.gradle.kts"
testkante='    testImplementation(testFixtures(project(":blf-testing")))'
[ "$(grep -Fxc "$testkante" "$referenz_soll")" = 1 ] || die "B41: Testkante in Sollform nicht eindeutig"
if ! awk -v testkante="$testkante" '$0 == testkante { sub("testImplementation", "implementation") } { print }' \
	"$referenz_soll" | cmp -s - "$referenz_beispiel"; then
	die "B41: Beispiel unterscheidet sich ausserhalb der erlaubten Testkantenprobe von Sollform"
fi

# (1) der eine Lauf von a-check
status=0
bash "$pruefer" "$kopie" >"$arbeit/ausgabe" 2>"$arbeit/fehler" || status=$?
[ "$status" -ne 2 ] || { cat "$arbeit/fehler" >&2; die "architecture-check endete mit Exit 2"; }
sed -n 's/^\([^:]*:[0-9][0-9]*: [a-z-]*\): .*/\1/p' "$arbeit/ausgabe" | sort >"$arbeit/ist"
blf_testing_zeile="$(awk '
	index($0, "files: [\"blf/testing/blf-testing/build.gradle.kts\"]") { print NR; treffer++ }
	END { if (treffer != 1) exit 1 }
' "$kopie/.a-check.yml")" || die "Regelzeile fuer blf-testing ist nicht eindeutig"
sed -e '/^[[:space:]]*#/d' -e '/^[[:space:]]*$/d' \
	-e "s|^B39 \\.a-check\\.yml:blf-testing: shape-unused$|B39 .a-check.yml:$blf_testing_zeile: shape-unused|" \
	"$beispiele/erwartet.txt" | sort -k2 >"$arbeit/soll-mit-kennung"
sed -e '/:0: ohne-befund$/d' -e 's/^[^ ]* //' "$arbeit/soll-mit-kennung" | sort >"$arbeit/soll"

fehler=0
if [ "$status" -ne 1 ]; then
	echo "architecture-fixtures: Lauf der Beispiele endete mit Exit $status, erwartet 1"
	fehler=1
fi
if ! diff "$arbeit/soll" "$arbeit/ist" >"$arbeit/unterschied"; then
	echo "architecture-fixtures: Befundmenge weicht ab (< erwartet, > gemeldet):"
	sed 's/^/  /' "$arbeit/unterschied"
	fehler=1
fi

# (2) die Schluesselprobe, je Schreibweise auf der unveraenderten Konfiguration
cp "$kopie/.a-check.yml" "$arbeit/konfiguration"
schluesselprobe() {
	local form="$1" status=0
	bash "$pruefer" "$kopie" >"$arbeit/ausgabe-allow" 2>"$arbeit/fehler-allow" || status=$?
	if [ "$status" -ne 2 ] || ! grep -q '^architecture-check: ' "$arbeit/fehler-allow" || [ -s "$arbeit/ausgabe-allow" ]
	then
		echo "architecture-fixtures: Schluesselprobe $form: Exit $status, erwartet 2 vor dem Start von a-check"
		sed 's/^/  /' "$arbeit/fehler-allow"
		fehler=1
	fi
}
for form in "${schluessel[@]}"; do
	cp "$arbeit/konfiguration" "$kopie/.a-check.yml"
	printf '%s\n' "$form" >>"$kopie/.a-check.yml"
	schluesselprobe "$form (am Ende)"
	{ printf '%s\n' "$form"; cat "$arbeit/konfiguration"; } >"$kopie/.a-check.yml"
	schluesselprobe "$form (am Anfang)"
done
for form in "${schicht_schluessel[@]}" "${schicht_zeilen[@]}"; do
	FORM="$form" awk '
		/^  kern-port: \{.*\}$/ {
			treffer++
			if (ENVIRON["FORM"] ~ /^  kern-port: /) print ENVIRON["FORM"]
			else print substr($0, 1, length($0) - 1) ", " ENVIRON["FORM"] "}"
			next
		}
		{ print }
		END { if (treffer != 1) exit 1 }
	' "$arbeit/konfiguration" >"$kopie/.a-check.yml" || die "Zeile der Schicht kern-port ist nicht eindeutig"
	schluesselprobe "$form"
done

# (3) der Bestand der Beispiele
kennungen="$(cut -d' ' -f1 "$arbeit/soll-mit-kennung" | sort -u)"
soll_kennungen="$(for ((n = 1; n <= beispiele_soll; n++)); do printf 'B%02d\n' "$n"; done)"
if [ "$kennungen" != "$soll_kennungen" ]; then
	echo "architecture-fixtures: erwartet.txt fuehrt nicht genau B01 bis B$beispiele_soll:"
	diff <(printf '%s\n' "$soll_kennungen") <(printf '%s\n' "$kennungen") | sed 's/^/  /'
	fehler=1
fi
tr '\0' '\n' <"$arbeit/beispieldateien" | sort >"$arbeit/beispieldateien-zeilen"
while IFS= read -r datei; do
	if ! grep -Fxq -- "$datei" "$arbeit/beispieldateien-zeilen"; then
		echo "architecture-fixtures: Gegenprobe ohne Befund fehlt: $datei"
		fehler=1
	fi
done < <(sed -n 's/^[^ ]* \(.*\):0: ohne-befund$/\1/p' "$arbeit/soll-mit-kennung")
while IFS= read -r datei; do
	name="${datei##*/}"
	case "$name" in
	B[0-9][0-9]*)
		grep -qx "${name:0:3}" <<<"$kennungen" ||
			{ echo "architecture-fixtures: $datei gehoert zu keiner Kennung in erwartet.txt"; fehler=1; }
		;;
	build.gradle.kts)
		grep -q " $datei:" "$arbeit/soll-mit-kennung" ||
			{ echo "architecture-fixtures: $datei steht in keiner erwarteten Zeile"; fehler=1; }
		;;
	*) echo "architecture-fixtures: $datei ist weder B<nr>* noch build.gradle.kts"; fehler=1 ;;
	esac
done <"$arbeit/beispieldateien-zeilen"

if [ "$fehler" -eq 0 ]; then
	echo "architecture-fixtures: $beispiele_soll Beispiele, $(wc -l <"$arbeit/soll" | tr -d ' ') Befunde wie erwartet;" \
		"Schluesselprobe in $((${#schluessel[@]} + ${#schicht_schluessel[@]} + ${#schicht_zeilen[@]})) Schreibweisen Exit 2"
fi
exit "$fehler"
