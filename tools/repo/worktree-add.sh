#!/usr/bin/env bash
# worktree-add.sh — legt einen parallelen Worktree mit eigenem Gradle-Cache an.
# Zusage: Exit 0 bestaetigt Worktree, Cache-Bindung, bereitgestellten d-check und Werkzeugpruefung.
set -euo pipefail

die() {
    printf 'worktree-add: %s\n' "$*" >&2
    exit 1
}

[ "$#" -ge 2 ] && [ "$#" -le 3 ] ||
    die 'Aufruf: bash tools/repo/worktree-add.sh <Worktree-Pfad> <neuer Zweig> [Basis]'
root="$(cd -P -- "${BASH_SOURCE[0]%/*}/../.." && pwd)"
source_tools="$(cd -P -- "$root/.harness/state/tools" && pwd)" ||
    die "bereitgestellte Werkzeugablage fehlt im Quell-Worktree: $root"
dcheck="${DCHECK_CARRIER:-$root/.harness/state/bin/d-check}"
case "$dcheck" in /*) ;; *) dcheck="$root/$dcheck" ;; esac
[ -x "$dcheck" ] || die "bereitgestellter d-check fehlt: $dcheck"

target="${1%/}"
target_name="${target##*/}"
case "$target_name" in '' | . | ..) die "ungueltiger Worktree-Pfad: $1" ;; esac
target_parent="$(cd -P -- "$(dirname -- "$target")" && pwd)"
[ "$target_parent" = "${root%/*}" ] || die "Worktree muss neben dem Quell-Worktree liegen: $target"
worktree="$target_parent/$target_name"
[ ! -e "$worktree" ] && [ ! -L "$worktree" ] || die "Worktree-Pfad ist belegt: $worktree"
seed="$root/.cache-gradle"
[ -d "$seed" ] && [ ! -L "$seed" ] || die "lokaler Gradle-Quellcache fehlt: $seed"

base="$(git -C "$root" rev-parse --verify --end-of-options "${3:-HEAD}^{commit}")"
git -C "$root" cat-file -e "$base:gradle/wrapper/gradle-wrapper.properties" ||
    die "die Basis enthaelt keinen Gradle-Wrapper-Pin: $base"
git -C "$root" worktree add -b "$2" "$worktree" "$base"
cd -- "$worktree"
if ! git check-ignore -q -- .cache-gradle/; then
    # Aeltere Basen erhalten dieselbe Wurzelregel im lokalen Git-Ausschluss des Klons.
    exclude="$(git rev-parse --path-format=absolute --git-path info/exclude)"
    printf '\n/.cache-gradle/\n' >> "$exclude"
    git check-ignore -q -- .cache-gradle/ || die 'der lokale Gradle-Cache ist in Git nicht ignoriert'
fi
bash "$root/tools/repo/bind-worktree-tools.sh" "$source_tools" "$seed"
mkdir -p .harness/state/bin
ln -s -- "$dcheck" .harness/state/bin/d-check
make DCHECK_CARRIER=.harness/state/bin/d-check environment-check-repo d-check-verify build-tools-verify
printf 'Worktree bereit: %s\n' "$worktree"
