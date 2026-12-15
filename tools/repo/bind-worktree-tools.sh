#!/usr/bin/env bash
# bind-worktree-tools.sh — bindet die bereitgestellten Werkzeuge und den lokalen Gradle-Cache an diesen Checkout.
# Kopplung: gradle.sh und build-tools-verify.sh lesen .harness/state/tools; gradle/ verweist auf .cache-gradle/.
# Zusage: Der Werkzeuglink wechselt erst nach vollstaendiger Anlage des Caches und der Werkzeuglinks.
set -euo pipefail

die() {
    printf 'bind-worktree-tools: %s\n' "$*" >&2
    exit 1
}

[ "$#" -ge 1 ] && [ "$#" -le 2 ] ||
    die 'Aufruf: bash tools/repo/bind-worktree-tools.sh <bereitgestellte Werkzeugablage> [Gradle-Quellcache]'
root="$(pwd -P)"
[ -r "$root/tools/repo/tool-pins.txt" ] && [ -r "$root/gradle/wrapper/gradle-wrapper.properties" ] ||
    die 'Aufruf muss in der Wurzel eines Open-IAM-Checkouts erfolgen'
source_tools="$(cd -P -- "$1" && pwd)" || die "Werkzeugablage fehlt: $1"
seed=""
if [ "$#" -eq 2 ]; then
    seed="$(cd -P -- "$2" && pwd)" || die "Gradle-Quellcache fehlt: $2"
fi

state="$root/.harness/state"
link="$state/tools"
cache="$root/.cache-gradle"
[ ! -L "$state" ] || die "Laufzustand muss lokal im Worktree liegen: $state"
[ ! -L "$cache" ] || die "Gradle-Cache muss ein lokales Verzeichnis sein: $cache"
[ ! -e "$link" ] || [ -L "$link" ] || die "vorhandene Werkzeugablage ist kein Symlink: $link"

dist="$(sed -n 's|^distributionUrl=.*/\([^/]*\)\.zip$|\1|p' "$root/gradle/wrapper/gradle-wrapper.properties")"
[ -n "$dist" ] || die 'Gradle-Distribution fehlt im Wrapper-Pin'
cache_ready() {
    [ -d "$1/caches/modules-2" ] &&
        compgen -G "$1/wrapper/dists/$dist/*/$dist.zip.ok" >/dev/null
}

mkdir -p -- "$state"
lock="$state/.bind-worktree-tools"
mkdir -- "$lock" || die "Werkzeugbindung ist belegt: $lock"
tools=""
created_cache=0
cleanup() {
    if [ -n "$tools" ] && [ "$(readlink -- "$link" || true)" != "$tools" ]; then
        rm -rf -- "$tools"
        if [ "$created_cache" -eq 1 ]; then
            rm -rf -- "$cache"
        fi
    fi
    rm -rf -- "$lock"
}
trap cleanup EXIT

tools="$(mktemp -d "$state/worktree-tools.XXXXXX")"
while IFS='|' read -r name version _; do
    case "$name" in '' | '#'*) continue ;; esac
    tool="$(cd -P -- "$source_tools/$name-$version" && pwd)" ||
        die "gepinntes Werkzeug fehlt: $source_tools/$name-$version"
    ln -s -- "$tool" "$tools/$name-$version"
    case "$name" in jdk*) ln -s -- "$name-$version" "$tools/$name" ;; esac
done < "$root/tools/repo/tool-pins.txt"

if [ ! -e "$cache" ]; then
    if [ -n "$seed" ]; then
        cache_ready "$seed" || die "Abhaengigkeitscache oder gepinntes $dist fehlt unter $seed"
    fi
    mkdir -- "$cache"
    created_cache=1
    if [ -n "$seed" ]; then
        # Der Startbestand umfasst den transportierbaren Abhaengigkeitscache und die Wrapper-Distribution.
        tar -C "$seed" --exclude='*.lock' --exclude='*.lck' --exclude='gc.properties' \
            -cf - -- caches/modules-2 "wrapper/dists/$dist" | tar -C "$cache" -xf -
    fi
fi
[ -d "$cache" ] && [ ! -L "$cache" ] || die "Gradle-Cache muss ein lokales Verzeichnis sein: $cache"
if [ -n "$seed" ]; then
    cache_ready "$cache" || die "Abhaengigkeitscache oder gepinntes $dist fehlt unter $cache"
fi
cache_link="$(find "$cache" -type l -print)" || die "Gradle-Cache ist nicht lesbar: $cache"
[ -z "$cache_link" ] || die "Gradle-Cache enthaelt einen Symlink: $cache_link"

ln -s -- "$cache" "$tools/gradle"
ln -sfn -- "$tools" "$link"
printf 'Gradle-User-Home: %s\n' "$cache"
