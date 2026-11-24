#!/bin/sh
# line-length-check.sh — Gate: Prosazeilen ueber 120 Zeichen in den Spec-, ADR- und Betriebsdokumenten.
#
# Aufruf: sh tools/harness/line-length-check.sh [datei ...]
# Ohne Argumente gilt der Pruefbereich spec/*.md, docs/plan/adr/*.md und docs/user/*.md, relativ zum
# Arbeitsverzeichnis (der Wurzel des Repos). make line-length-check faehrt das Skript im Container
# (POSIX-sh und BusyBox-awk, netzlos). Grenze: geprueft ist es nur mit dem BusyBox-awk dieses
# Bildes; ein anderes awk muss Intervall-Ausdruecke ({m,n}) in regulaeren Ausdruecken kennen.
#
# Zusage: Exit 0 ohne Befund, Exit 1 mit mindestens einem Befund (je Befund eine Zeile
# datei:zeile: laenge), Exit 2 bei Bedien- oder Umgebungsfehler: unbekannte Option, nicht lesbare
# Datei, leerer Pruefbereich, fehlendes Pruefprogramm, fehlgeschlagene Selbstprobe oder ein Lauf,
# der nicht bis zum Ende kam.
#
# Rang-Zeiger: Pruefregel und Ausnahmen legt SPEC-286 fest (spec/spezifikation.md, Abschnitt 7);
# line-length-check.awk setzt sie um. Grenzen und Exit-Codes stehen in
# harness/sensors/line-length-check.md. Die Schwelle steht hier als Konstante und hat keinen Parameter.
#
# Kopplung: die Selbstprobe unten haelt Zaehlung und Ausnahmen gegen feste Beispielzeilen, in beide
# Richtungen: je Ausnahme eine Zeile, die frei bleibt, und eine Randform, die gemeldet wird, dazu
# Container (Zitat im Listenpunkt, Zaun im Zitat) und ein HTML-Block. Wer line-length-check.awk
# aendert, zieht die Probe und ihre Erwartung nach.
#
# Grenze: die Probe belegt nur die Formen, die die Liste ueber den Beispielzeilen nennt, nicht jeden
# Zweig von line-length-check.awk (etwa keinen mehrzeiligen Titel und keinen Tabulator); die Grenzen
# des Programms nennt harness/sensors/line-length-check.md.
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

# Selbstprobe: genau die Zeilen 1, 4, 14, 19, 20, 22, 23, 25, 29, 30, 32, 43 und 50 sind Befunde.
# Zaehlung: Zeile 3 (120 Umlaute, 240 Bytes) faengt eine Zaehlung in Bytes, Zeile 4 (100 ASCII
# und 21 Umlaute, 121 Zeichen) eine Zaehlung, die Umlaute zu gering zaehlt.
# Je Ausnahme frei und gemeldet:
# - Zaun: frei 6 bis 8 und 49 (Zaun im Zitat); gemeldet 19 und 20 (Backticks im Info-String
#   oeffnen keinen Zaun), 50 (der Zaun endet mit seinem Zitat).
# - Ueberschrift: frei 2 (ATX), 16 mit 17 (Setext), 34 mit 35 (Setext nach Trennlinie), 37 (ATX im
#   Zitat im Listenpunkt); gemeldet 25 mit 27 (Trennlinie nach Leerzeile), 29 (ATX ohne
#   Leerzeichen), 32 (die Trennlinie 33 beendet den Absatz, 35 unterstreicht ihn nicht).
# - Tabelle: frei 5; gemeldet 30 (| nicht am Zeilenanfang).
# - Link-Referenzdefinition: frei 12 (mit Titel), 45 mit 46 (lange Titelzeile auf der Folgezeile);
#   gemeldet 23 (eine Definition unterbricht keinen Absatz).
# - Ein-Element-Zeile: frei 9, 10, 13; gemeldet 14 (Prosa neben Code und Link).
# HTML-Block: gemeldet 43 (die Zaunzeile 40 im Block oeffnet keinen Zaun).
lang=$(printf '%130s' '' | tr ' ' 'x')
umlaute=$(printf '%120s' '' | sed 's/ /ä/g')
gemischt="$(printf '%100s' '' | tr ' ' 'a')$(printf '%21s' '' | sed 's/ /ä/g')"
erwartet='1 4 14 19 20 22 23 25 29 30 32 43 50 __ENDE__ 13'
probe=$(printf '%s\n' \
	"Prosa $lang" \
	"# Ueberschrift $lang" \
	"$umlaute" \
	"$gemischt" \
	"| Zelle $lang |" \
	'```mermaid' \
	"$lang" \
	'```' \
	"  ([\`SPEC-001\`](spezifikation.md#$lang))." \
	"\`Typ { feld: $lang }\`;" \
	'' \
	"[marke]: https://example.org/$lang \"Titel\"" \
	"<https://example.org/$lang>" \
	"Prosa mit \`code\` und [link](ziel) $lang" \
	'' \
	"Setext $lang" \
	'---' \
	'' \
	"\`\`\`a\` ist kein Zaun $lang" \
	"$lang" \
	'' \
	"Absatz $lang" \
	"[marke]: https://example.org/$lang" \
	'' \
	"Trennlinie $lang" \
	'' \
	'---' \
	'' \
	"#x keine Ueberschrift $lang" \
	"Prosa | keine Tabelle $lang |" \
	'' \
	"Absatz $lang" \
	'***' \
	"Setext $lang" \
	'---' \
	'' \
	"- > # Ueberschrift $lang" \
	'' \
	'<div>' \
	'```' \
	'</div>' \
	'' \
	"Prosa nach HTML $lang" \
	'' \
	"[marke]: https://example.org/$lang" \
	"  \"Titel $lang\"" \
	'' \
	'> ```' \
	"> $lang" \
	"Prosa nach Zaun $lang" |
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
