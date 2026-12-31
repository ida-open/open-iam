#!/usr/bin/env bash
# architecture-check.sh — das Gate `make architecture-check` (SPEC-076, SPEC-279; ADR-0069).
# Aufruf: architecture-check.sh [wurzel]  (ohne Argument: das Repository, in dem das Skript liegt)
# Zusage: a-check (Image A_CHECK_REF, netzlos, nur lesend, mit der UID des Aufrufers) prueft <wurzel> gegen
# <wurzel>/.a-check.yml; sein Exit ist der Exit des Gates (SPEC-121 Nr. 4: 0 ohne Befund, 1 bei einem Befund,
# 2 bei einem Werkzeugfehler). Ein Startfehler von docker (Exit 125 bis 127) und jeder andere Exit ist 2.
# Vor dem Start von a-check ist Exit 2, wenn .a-check.yml den Schluessel allow auf oberster Ebene,
# markers.ignore_symbols, ignore_configurations, acknowledge oder exceptions traegt, in jeder Schreibweise (SPEC-080;
# ADR-0069 Nr. 3 f), ADR-0074 Nr. 5); allow in einer einzeiligen shapes-Zeile ist die Allowlist und bleibt. Ebenso, wenn
# eine Zeile in Spalte 0 mit etwas anderem als einem Schluessel aus oberste_schluessel (SPEC-080, geschlossene Menge)
# beginnt, die erste Zeile mit Inhalt nicht genau `version: 1` lautet oder ein anderes Zeilenende als LF vorkommt,
# und wenn unter layers etwas anderes steht als eine Zeile je Schicht in der Form von schicht_zeile.
# Die Ausgabe von a-check (je Befund `pfad:zeile: regel: meldung`) steht auf stdout und unter
# <wurzel>/build/reports/architecture-check/a-check.txt, die Hinweise auf stderr und in a-check.err daneben.
# Kopplung: A_CHECK_REF setzt repo.mk aus a-check.mk; tools/repo/architecture-fixtures.sh ruft dieses Skript mit der
# Kopie seines Baums und verlangt je Schreibweise der Schluesselprobe die Meldung ihrer Pruefung; der Wortlaut nach dem
# Pfad der Konfiguration steht dort in `meldung`.
set -euo pipefail

root="$(cd "${1:-${BASH_SOURCE[0]%/*}/../..}" && pwd)"
konfig="$root/.a-check.yml"
bericht="$root/build/reports/architecture-check"
oberste_schluessel="version|languages|exclude|composition_root|coverage|layers|edges|forbidden_constructs"
oberste_schluessel+="|qualified_names|allowed_imports|tech|constructs|shapes|resolution"
glob='"[^"\\]+"'
schicht_zeile="^  [a-z][a-z0-9-]*: \{globs: \[$glob(, $glob)*\], role: (app|port|adapter)"
schicht_zeile+="(, direction: (driving|driven))?\}\$"

die() {
	echo "architecture-check: $*" >&2
	exit 2
}

[ -n "${A_CHECK_REF:-}" ] || die "A_CHECK_REF fehlt — Aufruf ueber make architecture-check"
[ -r "$konfig" ] || die "$konfig fehlt"
# a-check beendet eine Zeile, auch einen Kommentar, an CR, U+0085, U+2028 und U+2029; die Pruefungen darunter an LF.
if LC_ALL=C grep -Fq -e $'\r' -e $'\xc2\x85' -e $'\xe2\x80\xa8' -e $'\xe2\x80\xa9' "$konfig"; then
	die "$konfig traegt ein anderes Zeilenende als LF (CR, U+0085, U+2028, U+2029) — das verbirgt Schluessel"
fi
# Die Suchen nach den Schluesseln lesen Zeilen ohne Kommentarzeile, jede fuer sich. In einer Zeile finden sie
# den Schluessel allow in jeder Quotung ausserhalb einer einzeiligen shapes-Zeile (`  - {files: ...}`), jedes
# ignore_symbols, ignore_configurations, acknowledge und exceptions an jeder Stelle, ein Escape in doppelten
# Anfuehrungszeichen, einen komplexen Schluessel (`? `), Anker, Alias und Merge. Jede dieser Formen ist Exit 2, auch wo
# sie keinen Schluessel verbirgt. Eine Zeichenkette ueber einen Zeilenumbruch lesen sie nicht als solche; unter layers,
# dem einzigen Ort von acknowledge, schliesst schicht_zeile sie aus.
zeilen="$(grep -Ev '^[[:space:]]*(#|$)' "$konfig" || true)"
# Jede Suche liest aus einer Variable, nicht aus einer Pipe: grep -q endet beim ersten Treffer, und unter pipefail ist
# der Abbruch des schreibenden Endes der Status der Pipe, auch bei einem Treffer.
ohne_shapes="$(grep -Ev '^  - \{files: ' <<<"$zeilen" || true)"
if grep -Eq '(^|[^A-Za-z0-9_-])["'"'"']?allow["'"'"']?[[:space:]]*:' <<<"$ohne_shapes"; then
	die "$konfig traegt den Schluessel allow auf oberster Ebene — architecture-check kennt keine Ausnahme"
fi
if grep -q 'ignore_symbols' <<<"$zeilen"; then
	die "$konfig traegt markers.ignore_symbols — architecture-check kennt keine Ausnahme"
fi
if grep -q 'ignore_configurations' <<<"$zeilen"; then
	die "$konfig traegt ignore_configurations — architecture-check kennt keine Ausnahme"
fi
if grep -q 'acknowledge' <<<"$zeilen"; then
	die "$konfig traegt acknowledge — architecture-check kennt keine Ausnahme"
fi
if grep -q 'exceptions' <<<"$zeilen"; then
	die "$konfig traegt exceptions — architecture-check kennt keine Ausnahme"
fi
# Zeichenketten in einfachen Anfuehrungszeichen kennen kein Escape. Sie fallen vor der letzten Pruefung allein in den
# Listenzeilen (`  - {...}`) weg, die Muster tragen und keinen der Schluessel fuehren koennen; jede andere Zeile wird
# ganz gelesen, damit ein Apostroph in einem Wert keinen Schluessel verdeckt.
ohne_einfache="$(sed "/^  - {/s/'[^']*'//g" <<<"$zeilen")"
if grep -Eq '"[^"]*\\|^[[:space:]]*[?]([[:space:]]|$)|(^|[[:space:],{[])[&*][A-Za-z0-9_]|<<[[:space:]]*:' \
	<<<"$ohne_einfache"; then
	die "$konfig traegt ein Escape, einen komplexen Schluessel, einen Anker oder Alias — das kann eine Ausnahme verbergen"
fi
# Eine Zeile in Spalte 0 beginnt mit einem Schluessel der Liste, ohne Anfuehrungszeichen. Zusammen mit `version: 1` als
# erster Zeile ist die Wurzel ein Block-Mapping in Spalte 0; eine eingerueckte Zeile traegt darin keinen obersten
# Schluessel.
fremd="$(grep -Ev "^([[:space:]]|($oberste_schluessel):([[:space:]]|\$))" <<<"$zeilen" || true)"
if [ -n "$fremd" ]; then
	die "$konfig fuehrt auf oberster Ebene mehr als die Schluessel nach SPEC-080: ${fremd%%$'\n'*}"
fi
if [ "${zeilen%%$'\n'*}" != "version: 1" ]; then
	die "$konfig beginnt nicht mit der Zeile version: 1 — ein Schluessel oberster Ebene kann eingerueckt stehen"
fi
# layers steht allein in seiner Zeile, darunter bis zur naechsten Zeile in Spalte 0 je Zeile eine ganze Schicht.
schichten="$(awk '
	/^[^[:space:]]/ { unter = /^layers:/; if (unter && $0 != "layers:") print; next }
	unter
' <<<"$zeilen")"
fremd="$(grep -Ev "$schicht_zeile" <<<"$schichten" || true)"
if [ -n "$fremd" ]; then
	die "$konfig fuehrt unter layers mehr als eine einzeilige Schicht je Zeile: ${fremd%%$'\n'*}"
fi

rm -rf "$bericht"
mkdir -p "$bericht"
status=0
docker run --rm --network none --user "$(id -u):$(id -g)" -v "$root:/src:ro" "$A_CHECK_REF" /src \
	>"$bericht/a-check.txt" 2>"$bericht/a-check.err" || status=$?
cat "$bericht/a-check.txt"
cat "$bericht/a-check.err" >&2
case "$status" in
0 | 1 | 2) exit "$status" ;;
125 | 126 | 127) die "a-check lief nicht (docker Exit $status) — make a-check-fetch" ;;
*) die "a-check endete mit Exit $status" ;;
esac
