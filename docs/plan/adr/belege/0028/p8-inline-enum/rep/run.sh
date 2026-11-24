#!/bin/sh
set -u
cd "$(dirname "$0")"
PW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
./dm.sh --version
./dm.sh schema generate --source a.yaml --target postgresql --deterministic --output a.sql
./dm.sh schema migrate --source b.yaml --target file:a.yaml --dialect postgresql --output up.sql --report up.report.yaml --report-format yaml; echo "migrate exit $?"
echo "-- up.sql:"; grep -v "^--" in/up.sql | grep .
grep -E "^status:|destructiveCount|diagnostics" in/up.report.yaml
docker network create --internal k8rep >/dev/null
docker run -d --rm --name k8rpg --network k8rep -e POSTGRES_PASSWORD="$PW" -e POSTGRES_DB=d $PG >/dev/null
for i in $(seq 1 30); do docker exec k8rpg pg_isready -d d >/dev/null 2>&1 && break; sleep 1; done; sleep 2
q() { docker exec -i k8rpg psql -U postgres -d d -v ON_ERROR_STOP=1 -At "$@"; }
q -1 -q < in/a.sql; q -1 -q < in/up.sql; echo "a.sql und up.sql angewendet: exit $?"
echo "-- pg_constraint:"; q -c "SELECT conname||'|'||pg_get_constraintdef(oid) FROM pg_constraint WHERE conrelid='t_a'::regclass AND contype='c' ORDER BY 1"
echo "-- INSERT LOCKED:"; q -c "INSERT INTO t_a VALUES (1, 'LOCKED')" 2>&1; echo "exit $?"
docker rm -f k8rpg >/dev/null; docker network rm k8rep >/dev/null
