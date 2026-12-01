#!/usr/bin/env bash
# determinismus.sh — Probe zu ADR-0070 Nr. 6: byte-gleiche Stempel aus zwei frischen Klonen desselben Commits.
# Aufruf: determinismus.sh <quelle> <arbeitsverzeichnis>
# Klont quelle dreimal: a und b mit der umask des Aufrufs, c mit umask 077. Schreibt je Klon die Stempel aller Einheiten,
# setzt danach in b die Zeit jeder Datei ausserhalb von .git auf 2030-01-01 und schreibt erneut. Vergleicht a mit b,
# b nach touch und c; danach `entscheide` jeder Einheit in b gegen die Stempel aus a.
# Exit 0, wenn alle Stempel byte-gleich sind und jede Einheit `uebernehmen` ergibt; sonst 1.
set -euo pipefail
export LC_ALL=C

hier="$(cd "${BASH_SOURCE[0]%/*}" && pwd)"
stempel="$hier/stempel.sh"
[ "$#" -eq 2 ] || { echo "Aufruf: determinismus.sh <quelle> <arbeitsverzeichnis>" >&2; exit 2; }
quelle="$1"
arbeit="$2"
[ ! -e "$arbeit" ] || { echo "determinismus.sh: $arbeit existiert schon" >&2; exit 2; }
mkdir -p "$arbeit"

schreibe_alle() {
	local e
	for e in $(bash "$stempel" -C "$1" einheiten); do bash "$stempel" -C "$1" schreibe "$e" "$2"; done
}

git clone -q "$quelle" "$arbeit/a"
git clone -q "$quelle" "$arbeit/b"
(umask 077 && git clone -q "$quelle" "$arbeit/c")
schreibe_alle "$arbeit/a" "$arbeit/stempel-a"
schreibe_alle "$arbeit/b" "$arbeit/stempel-b"
schreibe_alle "$arbeit/c" "$arbeit/stempel-c"
find "$arbeit/b" -path "$arbeit/b/.git" -prune -o -type f -exec touch -d 2030-01-01 {} +
schreibe_alle "$arbeit/b" "$arbeit/stempel-b-touch"

fehler=0
echo "commit: $(git -C "$arbeit/a" rev-parse HEAD)"
echo "einheiten: $(find "$arbeit/stempel-a" -type f | wc -l)"
for v in stempel-b stempel-b-touch stempel-c; do
	if diff -r "$arbeit/stempel-a" "$arbeit/$v" >/dev/null; then echo "stempel-a = $v: byte-gleich"; else
		echo "stempel-a = $v: ABWEICHUNG"
		fehler=1
	fi
done
for e in $(bash "$stempel" -C "$arbeit/b" einheiten); do
	bash "$stempel" -C "$arbeit/b" entscheide "$e" "$arbeit/stempel-a"
done | awk '{ n[$0]++ } END { for (k in n) print "entscheide b gegen a: " n[k] " " k }' | sort
echo "beispiel stempel-a/test-blf-api-jdk21:"
sed 's/^/  /' "$arbeit/stempel-a/test-blf-api-jdk21"
exit "$fehler"
