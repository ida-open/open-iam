# Ein Treffer geht hinter `| grep -q` unter `pipefail` verloren

**Sub-Area:** `*`

Ein Wächter sucht mit `<Schreiber> | grep -q` unter `set -o pipefail`. `grep -q` endet beim ersten Treffer; schreibt der
Schreiber danach weiter, bricht er ab, und sein Status wird der Status der Pipe. Die Bedingung gilt als nicht erfüllt,
obwohl der Treffer da war, und zwar nur in einem Teil der Läufe. Abhilfe: aus einer Variable suchen
(`grep -q … <<<"$text"`). Nahe bei `exit-eines-gates-hinter-einer-pipe-verloren`, dort verdeckt das zweite Kommando den
Exit des ersten.
