#!/bin/sh
# Probe P4: erzeugte Anweisungen (V1, V2, R2 aus P1, erzeugt mit d-migrate 1.16.1) in PostgreSQL 18, ohne Netz.
# Protokoll: run.out. Der Container hat kein Netz; die Skripte liegen schreibgeschützt unter /w.
set -u
cd "$(dirname "$0")"
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
NAME=k10pg4
cleanup() { docker rm -f "$NAME" >/dev/null 2>&1; }
trap cleanup EXIT INT TERM
PW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
docker run -d --rm --name "$NAME" --network none -v "$PWD:/w:ro" -e POSTGRES_PASSWORD="$PW" -e POSTGRES_USER=own \
  -e POSTGRES_DB=d "$PG" >/dev/null
for i in $(seq 1 30); do docker exec "$NAME" pg_isready -U own -d d >/dev/null 2>&1 && break; sleep 1; done
sleep 2
q() { docker exec -i "$NAME" psql -U own -d d -v ON_ERROR_STOP=1 -At "$@"; }
echo "## version"; q -c "SELECT version();"
echo "## V1"; q -1 -q -f /w/V1.sql && echo ok
echo "## V2"; q -1 -q -f /w/V2.sql && echo ok
echo "## Bestand"
q -c "INSERT INTO obj_account (id, schema_version, version, a_name, a_state)
      VALUES (gen_random_uuid(), '1', 1, 'n', 'LOCKED');"
echo "## R2 (Verengung gegen Bestand)"
q -1 -q -f /w/R2.sql; echo "exit=$?"
echo "## CHECK danach"
q -c "SELECT pg_get_constraintdef(oid) FROM pg_constraint WHERE conname = 'ck_a_state' AND conrelid = 'obj_account'::regclass;"
