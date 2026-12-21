#!/usr/bin/env bash
# Die Belegansprüche gelten je Betriebssystemnutzer über Checkouts und Compose-Projekte hinweg.

messbelege_mutex() {
    local bis=$((SECONDS + 10))
    until mkdir -m 700 -- "$messbelege_basis/mutex" 2>/dev/null; do
        (( SECONDS < bis )) || return 2
        sleep 0.1
    done
    messbelege_hat_mutex=1
}

messbelege_freigeben() {
    local rc=0
    if [[ -n ${messbelege_anspruch:-} ]]; then
        if [[ ${messbelege_hat_mutex:-0} != 1 ]]; then messbelege_mutex || return 2; fi
        rm -f -- "$messbelege_anspruch" || rc=2
        messbelege_anspruch=
    fi
    if [[ ${messbelege_hat_mutex:-0} == 1 ]]; then
        rmdir -- "$messbelege_basis/mutex" || rc=2
        messbelege_hat_mutex=0
    fi
    return "$rc"
}

messbelege_kollision() {
    local a="$1" b="$2"
    [[ "$a" == "$b" || "$a" == "$b/"* || "$b" == "$a/"* || "$a" -ef "$b" ]]
}

messbelege_reservieren() {
    local protokoll="$1" ziel kanonisch vormerkung bekannt anzahl
    local -a ziele=() belegt=()
    messbelege_basis="/tmp/openiam-messbelege-$UID"
    if ! mkdir -m 700 -- "$messbelege_basis" 2>/dev/null; then
        [[ -d "$messbelege_basis" && ! -L "$messbelege_basis" && -O "$messbelege_basis" &&
            "$(stat -c '%a' -- "$messbelege_basis")" == 700 ]] || return 2
    fi
    messbelege_mutex || return 2
    for ziel in "$protokoll" "$protokoll.rechte.csv" "$protokoll.katalog.csv" "$protokoll.laeufe.tsv" "$protokoll.marken"; do
        IFS= read -r -d '' kanonisch < <(realpath -mz -- "$ziel") || return 2
        [[ "$kanonisch" != / ]] || return 2
        for bekannt in "$messbelege_basis" "${ziele[@]}"; do
            messbelege_kollision "$kanonisch" "$bekannt" && return 2
        done
        ziele+=("$kanonisch")
    done
    for vormerkung in "$messbelege_basis"/lauf.*; do
        [[ -e "$vormerkung" ]] || continue
        [[ -f "$vormerkung" && ! -L "$vormerkung" && -O "$vormerkung" ]] || return 2
        for ziel in "${ziele[@]}"; do [[ ! "$ziel" -ef "$vormerkung" ]] || return 2; done
        [[ "$(tail -c 1 -- "$vormerkung" | od -An -tu1)" =~ ^[[:space:]]*0$ ]] || return 2
        mapfile -d '' -t belegt <"$vormerkung" || return 2
        anzahl=${#belegt[@]}
        (( anzahl == 5 )) || return 2
        for bekannt in "${belegt[@]}"; do
            [[ "$bekannt" == /* ]] || return 2
            for ziel in "${ziele[@]}"; do
                messbelege_kollision "$ziel" "$bekannt" && return 2
            done
        done
    done
    messbelege_anspruch="$(mktemp "$messbelege_basis/lauf.XXXXXXXXXX")" || return 2
    printf '%s\0' "${ziele[@]}" >"$messbelege_anspruch" || return 2
    rmdir -- "$messbelege_basis/mutex" || return 2
    messbelege_hat_mutex=0
}
