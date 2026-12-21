#!/usr/bin/env bash
# Prüft ausschließlich Artefakte des eigenen Compose-Projekts mit dessen temporären Testdaten.
messarchiv_muster() {
    local privat="$MESSUNG_PRIVAT" muster="$MESSUNG_PRIVAT/setup/pruefmuster"
    [[ -s "$privat/server/admin.password" ]] || return 2
    {
        cat "$privat/server/admin.password" && echo
        head -n 1 "$privat/setup/writer.input"
        head -n 1 "$privat/setup/purger.input"
        awk -F '"' '{print $8}' "$privat/setup/falscher-purger.json"
        awk -F '\t' '{print $5}' "$privat/client/lookup.tsv"
        awk '!/^-----/ && length($0) >= 32 {print; exit}' "$privat/server/server.key"
    } > "$muster" || return 2
    awk 'length < 32 {exit 1} END {if (NR < 6) exit 1}' "$muster" || return 2
    # Derselbe Filter erhält eine synthetische Eingabe mit dem frisch erzeugten Prüfkennwort.
    messarchiv_filter < "$privat/setup/writer.input" && return 2
    [[ $? == 1 ]]
}

messarchiv_filter() {
    local rc=0
    grep -aFf "$MESSUNG_PRIVAT/setup/pruefmuster" >/dev/null || rc=$?
    case "$rc" in 0) return 1;; 1) return 0;; *) return 2;; esac
}

messarchiv_ausgaben_pruefen() {
    local id ids datei rc=0
    [[ -f "$MESSUNG_PRIVAT/setup/pruefmuster" ]] || return 2
    ids="$(docker ps -aq --filter "label=com.docker.compose.project=$project")" || return 2
    for id in $ids; do
        docker inspect "$id" | messarchiv_filter || rc=2
        docker logs "$id" 2>&1 | messarchiv_filter || rc=2
        if [[ "$(docker inspect -f '{{.State.Running}}' "$id")" == true ]]; then
            docker top "$id" -eww -o pid,args e | messarchiv_filter || rc=2
        fi
    done
    for datei in "$protokoll" "$rechte_csv" "$katalog_csv" "$laeufe_tsv"; do
        if [[ -f "$datei" ]]; then messarchiv_filter < "$datei" || rc=2; fi
    done
    local -a baeume=("$MESSUNG_ARBEIT")
    if [[ -d "$marken" ]]; then baeume+=("$marken"); fi
    local liste="$MESSUNG_PRIVAT/setup/pruefliste"
    find "${baeume[@]}" -type f -print0 > "$liste" || return 2
    while IFS= read -r -d '' datei; do
        messarchiv_filter < "$datei" || rc=2
    done < "$liste"
    return "$rc"
}
