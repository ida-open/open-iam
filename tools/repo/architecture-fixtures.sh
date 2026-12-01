#!/usr/bin/env bash
# architecture-fixtures.sh — die negativen Beispiele von architecture-check (SPEC-082; ADR-0069 Nr. 4).
# Aufruf: architecture-fixtures.sh
# Zusage: Exit 0 genau dann, wenn
#   (1) ein Lauf von tools/repo/architecture-check.sh ueber eine Kopie des Arbeitsbaums, ueber die
#       tools/repo/architecture/beispiele/baum/ gelegt ist, mit Exit 1 endet und seine Befunde als Multimenge der Zeilen
#       `pfad:zeile: regel` gleich der Menge in tools/repo/architecture/beispiele/erwartet.txt sind, und
#   (2) dasselbe Skript mit einer Konfiguration, die `allow: []` auf oberster Ebene traegt, vor dem Start von a-check mit
#       Exit 2 und seiner Meldung zum Schluessel allow endet (Schluesselprobe; ein zweiter Lauf von a-check findet nicht
#       statt).
# Die Kopie enthaelt allein, was a-check liest: .a-check.yml, settings.gradle.kts, die Sollform
# tools/repo/architecture-settings.gradle.kts und die versionierten und neuen Dateien unter blf/, iam/ und
# referenzanwendung/. Eine Build-Datei im Beispielbaum ersetzt die des Moduls ganz.
# erwartet.txt: je Zeile `B<nr> pfad:zeile: regel`; Leerzeilen und Zeilen mit # zaehlen nicht.
# Exit 1 bei einer Abweichung, Exit 2 bei einem Werkzeugfehler (A_CHECK_REF fehlt, Beispielbaum fehlt, a-check Exit 2).
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
beispiele="$root/tools/repo/architecture/beispiele"
pruefer="$root/tools/repo/architecture-check.sh"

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
	tools/repo/architecture-settings.gradle.kts blf iam referenzanwendung)
(cd "$root" && tar --null -T "$arbeit/dateien" -cf -) | tar -xf - -C "$kopie"
cp -R "$beispiele/baum/." "$kopie/"

# (1) der eine Lauf von a-check
status=0
bash "$pruefer" "$kopie" >"$arbeit/ausgabe" 2>"$arbeit/fehler" || status=$?
[ "$status" -ne 2 ] || { cat "$arbeit/fehler" >&2; die "architecture-check endete mit Exit 2"; }
sed -n 's/^\([^:]*:[0-9][0-9]*: [a-z-]*\): .*/\1/p' "$arbeit/ausgabe" | sort >"$arbeit/ist"
sed -e '/^[[:space:]]*#/d' -e '/^[[:space:]]*$/d' "$beispiele/erwartet.txt" | sort -k2 >"$arbeit/soll-mit-kennung"
sed 's/^[^ ]* //' "$arbeit/soll-mit-kennung" | sort >"$arbeit/soll"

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

# (2) die Schluesselprobe
printf '%s\n' 'allow: []' >>"$kopie/.a-check.yml"
status=0
bash "$pruefer" "$kopie" >"$arbeit/ausgabe-allow" 2>"$arbeit/fehler-allow" || status=$?
if [ "$status" -ne 2 ] || ! grep -q 'traegt den Schluessel allow auf oberster Ebene' "$arbeit/fehler-allow" ||
	[ -s "$arbeit/ausgabe-allow" ]; then
	echo "architecture-fixtures: Schluesselprobe: Exit $status, erwartet 2 vor dem Start von a-check"
	sed 's/^/  /' "$arbeit/fehler-allow"
	fehler=1
fi

anzahl="$(cut -d' ' -f1 "$arbeit/soll-mit-kennung" | sort -u | wc -l | tr -d ' ')"
if [ "$fehler" -eq 0 ]; then
	echo "architecture-fixtures: $anzahl Beispiele, $(wc -l <"$arbeit/soll" | tr -d ' ') Befunde wie erwartet; Schluesselprobe Exit 2"
fi
exit "$fehler"
