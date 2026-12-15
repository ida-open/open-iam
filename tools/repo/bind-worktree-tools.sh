#!/usr/bin/env bash
# bind-worktree-tools.sh — bindet eine eigene Werkzeugablage an diesen Worktree.
# Kopplung: gradle.sh und build-tools-verify.sh lesen .harness/state/tools.
# Zusage: Der Link wechselt erst nach dem Kopieren der Gradle-Abhaengigkeiten und der gepinnten Distribution.
set -euo pipefail

die() {
    printf 'bind-worktree-tools: %s\n' "$*" >&2
    exit 1
}

[ "$#" -eq 2 ] || die 'Aufruf: bash tools/repo/bind-worktree-tools.sh <bereitgestellte Werkzeugablage> <neues Ziel>'
root="$(cd -P -- "${BASH_SOURCE[0]%/*}/../.." && pwd)"
source_tools="$(cd -P -- "$1" && pwd)" || die "Werkzeugablage fehlt: $1"
target_argument="${2%/}"
target_name="${target_argument##*/}"
case "$target_name" in '' | . | ..) die "ungueltiges Ziel: $2" ;; esac
target_parent="$(cd -P -- "$(dirname -- "$target_argument")" && pwd)" || die "Elternverzeichnis des Ziels fehlt: $2"
target="$target_parent/$target_name"
case "$target/" in
    "$root/"* | "$source_tools/"*) die "Ziel muss ausserhalb des Worktrees und der Quellablage liegen: $target" ;;
esac

state="$root/.harness/state"
link="$state/tools"
[ ! -L "$state" ] || die "Laufzustand muss lokal im Worktree liegen: $state"
[ ! -e "$link" ] || [ -L "$link" ] || die "vorhandene Werkzeugablage ist kein Symlink: $link"

dist="$(sed -n 's|^distributionUrl=.*/\([^/]*\)\.zip$|\1|p' "$root/gradle/wrapper/gradle-wrapper.properties")"
[ -n "$dist" ] || die 'Gradle-Distribution fehlt im Wrapper-Pin'
cache_ready() {
    [ -d "$1/gradle/caches/modules-2" ] &&
        compgen -G "$1/gradle/wrapper/dists/$dist/*/$dist.zip.ok" >/dev/null
}

cache_isolated() {
    local cache_link
    cache_link="$(find "$1/gradle" -type l -print)" || die "Gradle-Cache ist nicht lesbar: $1/gradle"
    [ -z "$cache_link" ] || die "Gradle-Cache enthaelt einen Symlink: $cache_link"
}

current="$(cd -P -- "$link" 2>/dev/null && pwd)" || current=
if [ "$current" = "$target" ]; then
    [ -f "$target/.open-iam-worktree" ] && [ "$(<"$target/.open-iam-worktree")" = "$root" ] ||
        die "Ziel ist nicht fuer diesen Worktree eingerichtet: $target"
    cache_ready "$target" || die "bestehende Werkzeugbindung traegt den gepinnten Gradle-Cache nicht: $target"
    cache_isolated "$target"
    printf 'Gradle-User-Home: %s/gradle\n' "$target"
    exit 0
fi

cache_ready "$source_tools" || die "Abhaengigkeitscache oder gepinntes $dist fehlt unter $source_tools/gradle"

mkdir -p -- "$state"
mkdir -- "$target" || die "Ziel muss neu sein: $target"
cleanup() {
    # Ein bereits veroeffentlichter Link behaelt seine Ablage auch bei einem spaeten Abbruch.
    if [ "$(readlink -- "$link" || true)" != "$target" ]; then
        rm -rf -- "$target"
    fi
}
trap cleanup EXIT

while IFS='|' read -r name version _; do
    case "$name" in '' | '#'*) continue ;; esac
    [ -n "$version" ] && [ -d "$source_tools/$name-$version" ] ||
        die "gepinntes Werkzeug fehlt: $source_tools/$name-$version"
    ln -s -- "$source_tools/$name-$version" "$target/$name-$version"
    case "$name" in jdk*) ln -s -- "$name-$version" "$target/$name" ;; esac
done < "$root/tools/repo/tool-pins.txt"

mkdir -- "$target/gradle"
# Der Startbestand umfasst den transportierbaren Abhaengigkeitscache und die Wrapper-Distribution.
tar -C "$source_tools/gradle" --exclude='*.lock' --exclude='*.lck' --exclude='gc.properties' \
    -cf - -- caches/modules-2 "wrapper/dists/$dist" | tar -C "$target/gradle" -xf -
cache_ready "$target" || die "kopierter Gradle-Cache ist unvollstaendig: $target/gradle"
cache_isolated "$target"
printf '%s\n' "$root" > "$target/.open-iam-worktree"

ln -sfn -- "$target" "$link"
trap - EXIT
printf 'Gradle-User-Home: %s/gradle\n' "$target"
