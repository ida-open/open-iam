#!/bin/sh
# line-length-check.sh — Gate: Prosazeilen ueber 120 Zeichen in den Spec-, ADR- und Betriebsdokumenten.
#
# Aufruf: sh tools/harness/line-length-check.sh [datei ...]
# Ohne Argumente gilt der Pruefbereich spec/*.md, docs/plan/adr/*.md und docs/user/*.md, relativ zum
# Arbeitsverzeichnis (der Wurzel des Repos). make line-length-check faehrt das Skript im Container
# (POSIX-sh und BusyBox-awk, netzlos); es setzt nur sh und ein POSIX-awk voraus.
#
# Zusage: Exit 0 ohne Befund, Exit 1 mit mindestens einem Befund (je Befund eine Zeile
# datei:zeile: laenge), Exit 2 bei Bedien- oder Umgebungsfehler: unbekannte Option, nicht lesbare
# Datei, leerer Pruefbereich, fehlendes Pruefprogramm, fehlgeschlagene Selbstprobe oder ein Lauf,
# der nicht bis zum Ende kam.
#
# Die Zaehlregel und die Ausnahmen stehen im Kopf von line-length-check.awk. Die Schwelle steht
# hier als Konstante und hat keinen Parameter.
#
# Kopplung: die Selbstprobe unten haelt die Ausnahmen gegen feste Beispielzeilen. Wer eine Ausnahme
# in line-length-check.awk aendert, zieht die Probe und ihre Erwartung nach.
set -u

MAX=120
PRUEFBEREICH='spec/*.md docs/plan/adr/*.md docs/user/*.md'
PROG="$(dirname "$0")/line-length-check.awk"

LC_ALL=C
export LC_ALL

fehler() {
	echo "line-length-check: $*" >&2
	exit 2
}

[ -r "$PROG" ] || fehler "Pruefprogramm $PROG nicht lesbar"
command -v awk >/dev/null 2>&1 || fehler "kein awk im Pfad"

case "${1-}" in
-*) fehler "unbekannte Option $1 (Aufruf: line-length-check.sh [datei ...])" ;;
esac

# Selbstprobe: genau die Zeilen 1 und 12 sind Befunde. Zeile 3 (120 Umlaute, 240 Bytes) prueft
# die Zaehlung in Zeichen statt Bytes; die uebrigen Zeilen pruefen je eine Ausnahme.
lang=$(printf '%130s' '' | tr ' ' 'x')
umlaute=$(printf '%120s' '' | sed 's/ /ä/g')
erwartet='1 12 __ENDE__ 2'
probe=$(printf '%s\n' \
	"Prosa $lang" \
	"# Ueberschrift $lang" \
	"$umlaute" \
	"| Zelle $lang |" \
	'```mermaid' \
	"$lang" \
	'```' \
	"  ([\`SPEC-001\`](spezifikation.md#$lang))." \
	"\`Typ { feld: $lang }\`;" \
	"[marke]: https://example.org/$lang" \
	"<https://example.org/$lang>" \
	"Prosa mit \`code\` und [link](ziel) $lang" |
	awk -v max="$MAX" -v probe=1 -f "$PROG")
[ "$(echo $probe)" = "$erwartet" ] || fehler "Selbstprobe fehlgeschlagen (erwartet: $erwartet, erhalten: $(echo $probe))"

if [ "$#" -eq 0 ]; then
	# Ein Muster ohne Treffer bleibt als Wort stehen und faellt unten aus der Menge.
	set -- $PRUEFBEREICH
	for f in "$@"; do
		shift
		[ -e "$f" ] && set -- "$@" "$f"
	done
fi
[ "$#" -gt 0 ] || fehler "leerer Pruefbereich ($PRUEFBEREICH)"
for f in "$@"; do
	[ -f "$f" ] && [ -r "$f" ] || fehler "Datei nicht lesbar: $f"
done

ausgabe=$(awk -v max="$MAX" -f "$PROG" "$@")
rc=$?
ende=$(printf '%s\n' "$ausgabe" | tail -n 1)
case "$ende" in
__ENDE__\ *) anzahl=${ende#__ENDE__ } ;;
*) fehler "Pruefprogramm ohne Abschluss beendet (awk-Exit $rc)" ;;
esac
printf '%s\n' "$ausgabe" | sed '$d'
case "$rc:$anzahl" in
0:0)
	echo "line-length-check: $# Dateien geprueft, keine Zeile ueber $MAX Zeichen"
	exit 0
	;;
1:*)
	[ "$anzahl" -gt 0 ] || fehler "Pruefprogramm meldet Exit 1 ohne Befund"
	echo "line-length-check: $# Dateien geprueft, $anzahl Zeile(n) ueber $MAX Zeichen" >&2
	exit 1
	;;
*) fehler "Pruefprogramm endete mit Exit $rc" ;;
esac
