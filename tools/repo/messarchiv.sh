#!/usr/bin/env bash
# Dienstaufbau und Archivproben liegen vor dem ersten Messfenster.
messarchiv_kerne() {
    local liste teil erster letzter
    [[ "$MESSUNG_KERN_ARCHIV" =~ ^(0|[1-9][0-9]*)$ ]] || return 2
    for liste in "$MESSUNG_KERNE" "$MESSUNG_KERN_STEUERUNG"; do
        [[ "$liste" =~ ^[0-9]+(-[0-9]+)?(,[0-9]+(-[0-9]+)?)*$ ]] || return 2
        for teil in ${liste//,/ }; do
            erster=${teil%-*}
            letzter=${teil##*-}
            (( 10#$erster <= 10#$letzter )) || return 2
            (( MESSUNG_KERN_ARCHIV < 10#$erster || MESSUNG_KERN_ARCHIV > 10#$letzter )) || return 2
        done
    done
    [[ -d /sys/devices/system/cpu/cpu$MESSUNG_KERN_ARCHIV ]]
}

messarchiv_psql() {
    "${compose[@]}" exec -T -u postgres messarchiv psql -X -qAt -v ON_ERROR_STOP=1 -U postgres -d archive "$@"
}

messarchiv_installieren() {
    local generator=ghcr.io/pt9912/d-migrate:1.18.0@sha256:efa3c192dce8b9788dcd20c57c29ef3f814a6038f251054cfee6959ff090aa10
    local schema="$MESSUNG_PRIVAT/setup" role
    "${compose[@]}" exec -T -u postgres messarchiv createdb -U postgres archive || return 2
    docker image inspect "$generator" >/dev/null 2>&1 || docker pull "$generator" >/dev/null 2>&1 || return 2
    docker run --rm --pull never --network none --user "$MESSUNG_NUTZER" \
        --mount "type=bind,source=$schema/ddl,target=/schema" -w /schema "$generator" schema generate \
        --source /schema/schema.yaml --target postgresql --output /schema/archiv.sql --deterministic --strict || return 2
    {
        cat <<'DDL'
BEGIN;
CREATE ROLE archive_owner NOLOGIN;
CREATE ROLE archive_writer LOGIN NOINHERIT;
CREATE ROLE archive_purger LOGIN NOINHERIT;
REVOKE ALL ON DATABASE archive FROM PUBLIC;
GRANT CONNECT ON DATABASE archive TO archive_writer, archive_purger;
CREATE SCHEMA abl AUTHORIZATION archive_owner;
SET ROLE archive_owner;
SET search_path = abl;
DDL
        cat -- "$schema/ddl/archiv.sql" || return 2
        if [[ "$diagnose" == einrichtungsfehler ]]; then echo 'CREATE SCHEMA abl;'; fi
        cat <<'DDL'
GRANT USAGE ON SCHEMA abl TO archive_writer, archive_purger;
GRANT SELECT, INSERT ON abl.blf_archive_deletion, abl.blf_archive_mark TO archive_writer;
GRANT SELECT, DELETE ON abl.blf_archive_mark TO archive_purger;
COMMIT;
DDL
    } | messarchiv_psql || return 2
    for role in writer purger; do
        messarchiv_psql -c "\\password archive_$role" <"$schema/$role.input" || return 2
    done
}

messarchiv_schritt() {
    local name="$1" rc
    shift
    if "$@" >/dev/null 2>&1; then
        echo "ARCHIV schritt=$name exit=0"
    else
        rc=$?
        die "ARCHIV schritt=$name exit=$rc"
    fi
}

messarchiv_signal() {
    local ziel="$MESSUNG_PRIVAT/setup/$1" bis=$((SECONDS + 30))
    until [[ -f "$ziel" ]]; do
        (( SECONDS < bis )) || return 2
        sleep 0.1
    done
}

messarchiv_probe() {
    local name="$1"
    shift
    messarchiv_schritt "$name" "${compose[@]}" run --rm -T "$@" --entrypoint java steuerung-a -Xmx256m -cp "/messung/lib/*" io.github.pt9912.openiam.referenzanwendung.messung.MessArchivProbe "$name"
}

messarchiv_rechte() {
    local rechte
    rechte="$(messarchiv_psql <"$root/tools/repo/messarchiv-rechte.sql")" && [[ "$rechte" == t ]]
}

messarchiv_lookup() {
    local service="$1" digest
    digest="$("${compose[@]}" run --rm -T --entrypoint java "$service" -Xmx128m -cp '/messung/lib/*' \
        io.github.pt9912.openiam.referenzanwendung.messung.MessArchivProbe lookup 2>/dev/null)" || return 2
    [[ "$digest" =~ ^[0-9a-f]{64}$ ]] || return 2
    if [[ -f "$MESSUNG_PRIVAT/setup/lookup.sha256" ]]; then
        [[ "$digest" == "$(<"$MESSUNG_PRIVAT/setup/lookup.sha256")" ]]
    else
        printf '%s\n' "$digest" >"$MESSUNG_PRIVAT/setup/lookup.sha256"
    fi
}

messarchiv_rechte_gegenprobe() {
    local rechte
    rechte="$({
        echo "BEGIN; REVOKE INSERT ON abl.blf_archive_mark FROM archive_writer;"
        cat "$root/tools/repo/messarchiv-rechte.sql"
        echo "ROLLBACK;"
    } | messarchiv_psql)" && [[ "$rechte" == f ]]
}

messarchiv_clientrechte() {
    local datei service
    for datei in "$MESSUNG_PRIVAT/client"/{lookup.tsv,writer.json,purger.json,trust.pem}; do
        [[ -O "$datei" && -f "$datei" && ! -L "$datei" && "$(stat -c '%a' "$datei")" == 600 ]] || return 2
    done
    for service in steuerung-a replikat-a; do
        "${compose[@]}" run --rm -T --entrypoint sh "$service" -ec '
            set -- /messung/identity/*
            test "$#" -eq 4 && test ! -w /messung/identity && test ! -e /einrichtung && test ! -e /eingang
        ' || return 2
    done
    for service in steuerung replikat; do
        "${compose[@]}" run --rm --no-deps -T --entrypoint sh "$service" -ec '
            test ! -e /messung/identity && test ! -e /einrichtung && test ! -e /eingang
        ' || return 2
    done
}

messarchiv_starten() {
    local privat="$MESSUNG_PRIVAT"
    messarchiv_schritt dienst "${compose[@]}" up -d --wait messhilfe messarchiv
    echo "ZUTEILUNG archiv und statusdienst"
    zuteilung "$("${compose[@]}" ps -q messarchiv)" "$("${compose[@]}" ps -q messhilfe)"
    messarchiv_schritt pruefmuster messarchiv_muster
    messarchiv_schritt clientrechte messarchiv_clientrechte
    messarchiv_schritt schema-und-rollen messarchiv_installieren
    messarchiv_schritt rechte messarchiv_rechte
    messarchiv_schritt rechte-gegenprobe messarchiv_rechte_gegenprobe
    touch "$privat/setup/ocsp-beginn"
    messarchiv_schritt ocsp-beginn messarchiv_signal ocsp-bereit
    messarchiv_probe verbindung
    touch "$privat/setup/ocsp-ende"
    messarchiv_schritt ocsp-delta messarchiv_signal ocsp-ok
    messarchiv_probe fremder-anker -v "$privat/setup/fremder-anker.pem:/messung/identity/trust.pem:ro"
    messarchiv_schritt lookup-steuerung messarchiv_lookup steuerung-a
    messarchiv_schritt lookup-replikat messarchiv_lookup replikat-a
    messarchiv_probe lookup-fehlt -v "$privat/setup/leer:/messung/identity:ro"
    messarchiv_probe setzen
    messarchiv_probe lesen
    messarchiv_probe entfernen
    messarchiv_probe leer
    messarchiv_probe falscher-purger -v "$privat/setup/falscher-purger.json:/messung/identity/purger.json:ro"
    messarchiv_probe lesen
    messarchiv_probe entfernen
    messarchiv_probe leer
}
