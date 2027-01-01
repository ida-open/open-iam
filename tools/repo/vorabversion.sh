#!/usr/bin/env bash
# vorabversion.sh — legt die BLF-Module des committeten Stands als lokale Vorabversion ab (SPEC-1015, LH-FA-16).
# Aufruf: vorabversion.sh [<ablage>]   Vorgabe: ~/.local/share/open-iam/vorabversionen
# Zusage: Unter <ablage>/<version>/ erscheint die Version in einem Schritt und vollstaendig; gebaut wird in einem
# Zwischenverzeichnis <ablage>/.entwurf-*, das der Lauf entfernt. Eine vorhandene Version bleibt unveraendert. Die
# Module nennt die erste Spalte der Matrix SPEC-107 in spec/specification.md; welche davon Hauptquellen haben,
# entscheidet build-logic (openiam.vorabversion).
# Ausgabe: je Zeile eine Angabe; Meldungen von Gradle gehen nach stderr.
# Exit 0: abgelegt oder schon vorhanden. Exit 2: der Stand ist nicht vollstaendig committet, die Historie ist gekuerzt,
# die Ablage liegt im Checkout oder ein Werkzeug fehlt. Jeder andere Exit ist der von Gradle; abgelegt ist dann nichts.
# Grenze: Ein hart beendeter Lauf (SIGKILL) laesst sein Zwischenverzeichnis liegen, nie eine unvollstaendige Version.
set -euo pipefail

root="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"

die() {
	echo "vorabversion: $*" >&2
	exit 2
}

[ $# -le 1 ] || die "Aufruf: vorabversion.sh [<ablage>]"
ablage="${1:-}"
if [ -z "$ablage" ]; then
	[ -n "${HOME:-}" ] || die "HOME fehlt, und der Aufruf nennt keine Ablage"
	ablage="$HOME/.local/share/open-iam/vorabversionen"
fi
ablage="$(realpath -m -- "$ablage")"
case "$ablage/" in "$root"/*) die "die Ablage $ablage liegt im Checkout" ;; esac

# stand_pruefen: der Arbeitsbaum ist HEAD. Von den nicht versionierten Dateien zaehlen allein die nicht, die eine
# .gitignore des Repositorys nennt; core.excludesFile und .git/info/exclude nimmt die Abfrage nicht zur Kenntnis.
stand_pruefen() {
	local stand neu
	stand="$(git -C "$root" status --porcelain --untracked-files=no --ignore-submodules=none)" ||
		die "git status scheitert"
	neu="$(git -C "$root" ls-files --others --exclude-per-directory=.gitignore)" || die "git ls-files scheitert"
	[ -z "$stand$neu" ] || die "der Arbeitsbaum weicht vom Commit ab:"$'\n'"$stand${neu:+$'\n'nicht versioniert: $neu}"
}

stand_pruefen
[ "$(git -C "$root" rev-parse --is-shallow-repository)" = false ] || die "die Historie ist gekuerzt"
commit="$(git -C "$root" rev-parse --verify HEAD)" || die "kein Commit"
anzahl="$(git -C "$root" rev-list --count "$commit")" || die "git rev-list scheitert"
version="0.0.0-dev.$anzahl.g${commit:0:12}"
ziel="$ablage/$version"

vorhanden() {
	echo "Version: $version"
	echo "Schon vorhanden, unveraendert: $ziel"
	exit 0
}
[ ! -e "$ziel" ] || vorhanden

matrix="$(awk '/^### /{drin = /^### SPEC-107 /} drin && match($0, /^\| `blf-[a-z0-9-]+` \|/) {
	print substr($0, 4, RLENGTH - 6) }' "$root/spec/specification.md")"
[ -n "$matrix" ] || die "die Matrix SPEC-107 ist in spec/specification.md nicht lesbar"

mkdir -p -- "$ablage"
entwurf="$(mktemp -d "$ablage/.entwurf-XXXXXX")" || die "mktemp scheitert in $ablage"
trap 'rm -rf -- "$entwurf"' EXIT
mkdir "$entwurf/version"
bash "$root/tools/repo/gradle.sh" vorabversion "$version" "$entwurf/version" "${matrix//$'\n'/,}" \
	"$entwurf/ausgelassen" >&2

# Der Lauf hat den Arbeitsbaum gelesen; er gilt allein, wenn dieser bis hierher der Commit war.
stand_pruefen
[ "$(git -C "$root" rev-parse --verify HEAD)" = "$commit" ] || die "HEAD hat waehrend des Laufs gewechselt"
if ! mv -T -- "$entwurf/version" "$ziel"; then
	[ -e "$ziel" ] || die "die Version laesst sich nicht nach $ziel umbenennen"
	vorhanden
fi
echo "Version: $version"
echo "Abgelegt: $ziel"
while read -r modul; do echo "Ohne Hauptquelle, nicht abgelegt: $modul"; done <"$entwurf/ausgelassen"
