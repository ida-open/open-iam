#!/usr/bin/env bash
# Der Stand gehört zu den Kotlin-Hauptquellen der Port-Module (SPEC-532).
set -euo pipefail
export LC_ALL=C

here=$(cd "${BASH_SOURCE[0]%/*}" && pwd)
root=$(cd "$here/../../.." && pwd)
stand=tools/repo/ports/signaturstand.txt

die() {
    echo "port-signaturen: $*" >&2
    exit 2
}

werkzeug() { command -v "$1" >/dev/null || die "Werkzeug $1 fehlt"; }

manifest() {
    local mod path
    for mod in blf-api blf-provisioning-api open-iam-api; do
        case $mod in
            blf-api | blf-provisioning-api) path=blf/ports/$mod/src/main ;;
            open-iam-api) path=iam/ports/$mod/src/main ;;
        esac
        local files java
        if [[ -d $path/java ]]; then
            java=$(find "$path/java" ! -type d -print) || die "$path/java konnte nicht gelesen werden"
            [[ -z $java ]] || die "Hauptquelle unter $path/java"
        fi
        [[ -d $path/kotlin ]] || die "keine Hauptquelle in $mod"
        files=$(find "$path/kotlin" -type f -name '*.kt' -print | sort) || die "Quellen in $mod nicht lesbar"
        [[ -n $files ]] || die "keine Hauptquelle in $mod"
        printf 'modul %s\n%s\n' "$mod" "$files"
    done
}

ableiten() {
    local baum=$1 ziel=$2
    (cd "$baum" && manifest | awk -f "$here/signaturtext.awk") > "$ziel" || return 2
}

schreiben() {
    local baum=$1 neu
    mkdir -p "$baum/${stand%/*}" || return 2
    neu=$(mktemp "$baum/$stand.XXXXXX") || return 2
    if ! ableiten "$baum" "$neu" || ! mv -f "$neu" "$baum/$stand"; then
        rm -f "$neu"
        return 2
    fi
}

pruefen() {
    local baum=$1 format status=0
    werkzeug diff
    [[ -f $baum/$stand && -r $baum/$stand ]] || die "Stand fehlt oder ist nicht lesbar: $stand"
    IFS= read -r format < "$baum/$stand" || die "Formatzeile fehlt: $stand"
    [[ $format == 'format 1' ]] || die "unbekanntes Format: $format"
    ableiten "$baum" "$tmp/aktuell" || return 2
    diff -u "$baum/$stand" "$tmp/aktuell" || status=$?
    case $status in
        0) return 0 ;;
        1) echo 'make port-signaturen-schreiben'; return 1 ;;
        *) die "diff scheitert mit Exit $status" ;;
    esac
}

[[ $# == 1 ]] || die "Modus check oder schreiben erwartet"
for cmd in awk find sort mkdir mktemp mv rm; do werkzeug "$cmd"; done
case $1 in
    schreiben) schreiben "$root" ;;
    check)
        werkzeug diff
        tmp=$(mktemp -d) || die "kein Arbeitsverzeichnis"
        trap 'rm -rf -- "$tmp"' EXIT
        (
            set -E
            trap 'die "Aufbau der Selbstprobe scheitert"' ERR
            [[ -f $here/signaturprobe.sh && -r $here/signaturprobe.sh ]] || die "Selbstprobe fehlt oder ist nicht lesbar"
            source "$here/signaturprobe.sh" || die "Selbstprobe konnte nicht geladen werden"
            selbstprobe
        )
        pruefen "$root"
        ;;
    *) die "unbekannter Modus $1" ;;
esac
