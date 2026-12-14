#!/usr/bin/env bash
# lebenszeichen.sh [Minuten] — je Agent das letzte Ereignis aus .harness/state/spans, jüngste zuerst.
# Zeigt Alter (Änderungszeit der Datei), Zeitstempel, Rolle und Werkzeug; entscheidet nichts.
# Vorgabe: Dateien der letzten 45 Minuten. Liest nur, ändert nichts.
set -u
minuten=${1:-45}
wurzel=$(git rev-parse --show-toplevel 2>/dev/null) || { echo "kein git-Arbeitsbaum" >&2; exit 2; }
spans="$wurzel/.harness/state/spans"
[ -d "$spans" ] || { echo "kein Span-Bestand: $spans" >&2; exit 2; }
jetzt=$(date -u +%s)
echo "jetzt $(date -u +%H:%M:%S) UTC"
find "$spans" -name '*.jsonl' -mmin -"$minuten" | while read -r datei; do
  name=${datei##*/}; name=${name%.jsonl}
  letzte=$(tail -n1 "$datei")
  feld() { printf '%s' "$letzte" | sed -n "s/.*\"$1\":\"\\([^\"]*\\)\".*/\\1/p"; }
  alter=$((jetzt - $(date -r "$datei" +%s)))
  printf '%d\t%s\t%s\t%s\t%s\tn=%s\n' "$alter" "$(printf '%s' "${name##*-}" | cut -c1-9)" \
    "$(feld ts | cut -c12-19)" "$(feld agent_type)" "$(feld tool)" "$(wc -l < "$datei")"
done | sort -n | awk -F'\t' '{ printf "%6ds seit der letzten Änderung  %s  %s  %-12s %s  %s\n", $1, $2, $3, $4, $5, $6 }'
