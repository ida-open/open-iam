#!/usr/bin/env bash
# architecture-check.sh — das Gate `make architecture-check` (SPEC-076, SPEC-279; ADR-0069).
# Aufruf: architecture-check.sh [wurzel]  (ohne Argument: das Repository, in dem das Skript liegt)
# Zusage: a-check (Image A_CHECK_REF, netzlos, nur lesend, mit der UID des Aufrufers) prueft <wurzel> gegen
# <wurzel>/.a-check.yml; sein Exit ist der Exit des Gates (SPEC-121 Nr. 4: 0 ohne Befund, 1 bei einem Befund,
# 2 bei einem Werkzeugfehler). Ein Startfehler von docker (Exit 125 bis 127) und jeder andere Exit ist 2.
# Vor dem Start von a-check ist Exit 2, wenn .a-check.yml den Schluessel allow auf oberster Ebene oder
# markers.ignore_symbols traegt, in jeder Schreibweise (ADR-0069 Nr. 3 f)); allow in einer einzeiligen shapes-Zeile ist
# die Allowlist und bleibt.
# Die Ausgabe von a-check (je Befund `pfad:zeile: regel: meldung`) steht auf stdout und unter
# <wurzel>/build/reports/architecture-check/a-check.txt, die Hinweise auf stderr und in a-check.err daneben.
# Kopplung: A_CHECK_REF setzt repo.mk aus a-check.mk; tools/repo/architecture-fixtures.sh ruft dieses Skript mit der
# Kopie seines Baums und prueft die Meldung der Schluesselprobe.
set -euo pipefail

root="$(cd "${1:-${BASH_SOURCE[0]%/*}/../..}" && pwd)"
konfig="$root/.a-check.yml"
bericht="$root/build/reports/architecture-check"

die() {
	echo "architecture-check: $*" >&2
	exit 2
}

[ -n "${A_CHECK_REF:-}" ] || die "A_CHECK_REF fehlt — Aufruf ueber make architecture-check"
[ -r "$konfig" ] || die "$konfig fehlt"
# Die Pruefung liest Zeilen ohne Kommentarzeile und haelt jede YAML-Form, in der a-check einen Schluessel annimmt:
# ein Schluessel allow in jeder Quotung ausserhalb einer einzeiligen shapes-Zeile (`  - {files: ...}`), jedes
# ignore_symbols, ein Escape in doppelten Anfuehrungszeichen, ein komplexer Schluessel (`? `), Anker, Alias und Merge.
# Jede dieser Formen ist Exit 2, auch wo sie keinen Schluessel verbirgt.
zeilen="$(grep -Ev '^[[:space:]]*(#|$)' "$konfig" || true)"
if printf '%s\n' "$zeilen" | grep -Ev '^  - \{files: ' | grep -Eq '(^|[^A-Za-z0-9_-])["'"'"']?allow["'"'"']?[[:space:]]*:'; then
	die "$konfig traegt den Schluessel allow auf oberster Ebene — architecture-check kennt keine Ausnahme"
fi
if printf '%s\n' "$zeilen" | grep -q 'ignore_symbols'; then
	die "$konfig traegt markers.ignore_symbols — architecture-check kennt keine Ausnahme"
fi
# Zeichenketten in einfachen Anfuehrungszeichen kennen kein Escape; sie fallen vor der letzten Pruefung weg.
if printf '%s\n' "$zeilen" | sed "s/'[^']*'//g" |
	grep -Eq '"[^"]*\\|^[[:space:]]*[?]([[:space:]]|$)|(^|[[:space:],{[])[&*][A-Za-z0-9_]|<<[[:space:]]*:'; then
	die "$konfig traegt ein Escape in Anfuehrungszeichen, einen komplexen Schluessel, einen Anker oder Alias — sie koennen allow oder ignore_symbols verbergen"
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
