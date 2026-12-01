#!/usr/bin/env bash
# architektur.sh — Probe zu ADR-0070: Eingaenge von architecture-check und eines Fixtures, die der Hash nicht erfasst.
# Aufruf: architektur.sh <quelle> <arbeitsverzeichnis>
# quelle ist ein git-Klon oder Arbeitsbaum; arbeitsverzeichnis darf nicht existieren. Das Skript klont quelle nach
# <arbeitsverzeichnis>/klon, legt .harness/state als Verknuepfung auf ORAKEL_STATE (Default
# /Development/open-iam/.harness/state) und faehrt je Fall architecture-check und das Fixture ARCH-NEG-02 einmal ohne
# und einmal mit der Mutation. Je Fall: Hash von architecture-check und fixture-ARCH-NEG-02 (versioniert und
# mit-neuen) vorher und nachher, Exit und Ergebniszeilen beider Laeufe.
# Ausgabe: <arbeitsverzeichnis>/ergebnis/<fall>.txt und ergebnis/zusammenfassung.tsv.
# A_CHECK_REF kommt aus a-check.mk des Klons; das Image liegt lokal vor (make a-check-fetch).
set -euo pipefail
export LC_ALL=C

hier="$(cd "${BASH_SOURCE[0]%/*}" && pwd)"
stempel="$hier/stempel.sh"

die() {
	echo "architektur.sh: $*" >&2
	exit 2
}

[ "$#" -eq 2 ] || die "Aufruf: architektur.sh <quelle> <arbeitsverzeichnis>"
quelle="$1"
arbeit="$2"
[ ! -e "$arbeit" ] || die "$arbeit existiert schon"
klon="$arbeit/klon"
ergebnis="$arbeit/ergebnis"
mkdir -p "$ergebnis"
git clone -q "$quelle" "$klon"
ln -s "${ORAKEL_STATE:-/Development/open-iam/.harness/state}" "$klon/.harness/state"
# Die Verknuepfung ist kein Verzeichnis, `state/` in .harness/.gitignore greift nicht; ohne den Eintrag kopiert
# architecture-fixtures.sh sie als neue Datei und bricht ab.
echo .harness/state >>"$klon/.git/info/exclude"
A_CHECK_REF="$(sed -n 's/^A_CHECK_DIGEST ?= //p' "$klon/a-check.mk")"
export A_CHECK_REF="ghcr.io/pt9912/a-check@$A_CHECK_REF"

faelle=(ohne spec-279 rollen untracked-kt fremdes-build)

anwenden() {
	case "$1" in
	ohne) ;;
	spec-279) sed -i '/^   | Kern | `blf-api`/s/, `blf-policy`//' spec/specification.md ;;
	rollen) sed -i '/^blf-rules|/d' tools/repo/architecture/rollen.txt ;;
	untracked-kt)
		cp -R tools/repo/architecture/fixtures/ARCH-NEG-01-spring/baum/. .
		;;
	fremdes-build)
		mkdir -p blf/core/blf-fremd
		printf 'plugins {\n    id("openiam.library")\n}\n' >blf/core/blf-fremd/build.gradle.kts
		git add blf/core/blf-fremd/build.gradle.kts
		;;
	*) die "unbekannter Fall '$1'" ;;
	esac
}

hash_von() {
	STEMPEL_DATEIEN="$1" bash "$stempel" -C "$klon" hash "$2"
}

zeilen() {
	sed -n 's/^architecture-check: \(FAIL\|PASS\|ERROR\) /\1 /p' "$1" | grep -v '^PASS ' | sort | tr '\n' ';'
}

cd "$klon"
printf 'fall\tarch-hash-versioniert\tarch-hash-mit-neuen\tarch-exit\tfixture-hash-versioniert\tfixture-exit\n' \
	>"$ergebnis/zusammenfassung.tsv"
for f in "${faelle[@]}"; do
	t="$ergebnis/$f"
	av="$(hash_von versioniert architecture-check)"
	an="$(hash_von mit-neuen architecture-check)"
	fv="$(hash_von versioniert fixture-ARCH-NEG-02)"
	anwenden "$f"
	av2="$(hash_von versioniert architecture-check)"
	an2="$(hash_von mit-neuen architecture-check)"
	fv2="$(hash_von versioniert fixture-ARCH-NEG-02)"
	s=0
	bash tools/repo/architecture-check.sh "$klon" >"$t.arch.log" 2>&1 || s=$?
	fs=0
	bash tools/repo/architecture-fixtures.sh ARCH-NEG-02 >"$t.fixture.log" 2>&1 || fs=$?
	gleich() { [ "$1" = "$2" ] && echo gleich || echo geaendert; }
	{
		echo "fall: $f"
		echo "git status: $(git status --short | grep -v '\.harness/state' | tr '\n' ' ')"
		echo "hash architecture-check (versioniert): $(gleich "$av" "$av2")"
		echo "hash architecture-check (mit-neuen): $(gleich "$an" "$an2")"
		echo "hash fixture-ARCH-NEG-02 (versioniert): $(gleich "$fv" "$fv2")"
		echo "architecture-check exit: $s"
		echo "architecture-check Befunde: $(zeilen "$t.arch.log")"
		echo "fixture ARCH-NEG-02 exit: $fs"
		echo "fixture ARCH-NEG-02 Urteil: $(grep -E '^(OK|ABWEICHUNG|FEHLT) ' "$t.fixture.log" | tr '\n' ';')"
	} >"$t.txt"
	printf '%s\t%s\t%s\t%s\t%s\t%s\n' "$f" "$(gleich "$av" "$av2")" "$(gleich "$an" "$an2")" "$s" \
		"$(gleich "$fv" "$fv2")" "$fs" >>"$ergebnis/zusammenfassung.tsv"
	git reset -q --hard HEAD
	git clean -fdq -e .harness/state
done
cat "$ergebnis/zusammenfassung.tsv"
