#!/usr/bin/env bash
set -Eeuo pipefail

root="$1"
export MESSUNG_ARBEIT="$2/work"
export MESSUNG_NUTZER="$(id -u):$(id -g)"
export MESSUNG_KLASSENPFAD="$root/referenzanwendung/build/messung/lib"
export MESSUNG_KERNE=2,4,6
export MESSUNG_KERN_STEUERUNG=8
mkdir -p "$MESSUNG_ARBEIT"
project="openiam-049-koordinator-$$"
compose=(docker compose --progress quiet --profile lauf -p "$project" -f "$root/referenzanwendung/compose-messung.yaml")
cleanup() { "${compose[@]}" down -v --remove-orphans; }
trap cleanup EXIT

steuerung() {
    "${compose[@]}" run --rm -T -e MESSUNG_ERGEBNISSE="/arbeit/$2.tsv" steuerung "${@:3}"
}
psql_lauf() { "${compose[@]}" exec -T postgres psql -v ON_ERROR_STOP=1 -U postgres -d lauf "$@"; }

git -C "$root" rev-parse HEAD
bash "$root/tools/repo/durchstich-schema.sh" "$MESSUNG_ARBEIT" legacy
"${compose[@]}" up -d --wait postgres
steuerung "$MESSUNG_ARBEIT" seed laden bestand 4

gegenfall() {
    local art="$1" rc=0 id worker_rc
    steuerung "$MESSUNG_ARBEIT" "$art" vorbereiten bestand lauf
    mkdir -p "$MESSUNG_ARBEIT/$art"
    if [ "$art" = ohne-wirkung ]; then
        psql_lauf -c "UPDATE obj_identity SET x_display_name = trim(x_given_name) || ' ' || trim(x_family_name)"
    else
        psql_lauf <<'SQL'
CREATE FUNCTION pruefe_terminal() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.status = 'IN_PROGRESS' AND NEW.object_id =
        (SELECT object_id FROM blf_recalculation_job ORDER BY object_id LIMIT 1) THEN
        NEW.status := 'QUARANTINED';
        NEW.lease_until := null;
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER pruefe_terminal BEFORE UPDATE ON blf_recalculation_job
FOR EACH ROW EXECUTE FUNCTION pruefe_terminal();
SQL
    fi
    id="$("${compose[@]}" run -d -T -e MESSUNG_PROFIL=legacy -e MESSUNG_REPLIKAT=1 -e MESSUNG_SIGNAL="/arbeit/$art" replikat)"
    steuerung "$MESSUNG_ARBEIT" "$art" messen A 1 1 4 lauf "/arbeit/$art" >"$2/$art.log" 2>&1 || rc=$?
    worker_rc="$(docker wait "$id")"
    docker logs "$id"
    docker rm "$id"
    cat "$2/$art.log"
    test "$rc" -eq 1
    test "$worker_rc" -eq 0
    awk -F '\t' 'NR == 2 { if ($7 != "FAIL") exit 1; gefunden=1 } END { if (!gefunden) exit 1 }' "$MESSUNG_ARBEIT/$art.tsv"
    psql_lauf -c 'SELECT status, count(*) FROM blf_recalculation_job GROUP BY status ORDER BY status'
    if [ "$art" = ohne-wirkung ]; then
        rg 'version_nicht_2=' "$2/$art.log"
        awk -F '\t' 'NR == 2 && $5 != 0 { exit 1 }' "$MESSUNG_ARBEIT/$art.tsv"
    else
        rg 'restbestand=1' "$2/$art.log"
        rg 'QUARANTINED=1' "$2/$art.log"
    fi
    echo "KOORDINATOR Gegenfall $art Exit=$rc Worker=$worker_rc"
}
beleg="$2"
gegenfall ohne-wirkung "$beleg"
gegenfall terminal "$beleg"
mkdir "$MESSUNG_ARBEIT/workerfehler"
printf '%s\n' 111 >"$MESSUNG_ARBEIT/workerfehler/bereit-1"
printf '%s\n' verarbeitet=0 fehler=Probe grundeinstellung=- >"$MESSUNG_ARBEIT/workerfehler/fertig-1"
rc=0
steuerung "$MESSUNG_ARBEIT" workerfehler messen A 1 1 4 lauf /arbeit/workerfehler >"$beleg/workerfehler.log" 2>&1 || rc=$?
cat "$beleg/workerfehler.log"
test "$rc" -eq 2
rg 'ABBRUCH .*Probe' "$beleg/workerfehler.log"
echo "KOORDINATOR Gegenfall Workerfehler Exit=$rc"
