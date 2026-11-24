#!/bin/sh
set -u
cd "$(dirname "$0")"
OWNPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n"); VERPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
docker network create --internal k7rep >/dev/null
docker run -d --rm --name k7rpg --network k7rep -e POSTGRES_PASSWORD="$OWNPW" -e POSTGRES_USER=own -e POSTGRES_DB=d $PG >/dev/null
for i in $(seq 1 30); do docker exec k7rpg pg_isready -U own -d d >/dev/null 2>&1 && break; sleep 1; done; sleep 2
export NET=k7rep
./dm.sh schema generate --source s.yaml --target postgresql --deterministic --output s.sql
docker exec -i k7rpg psql -U own -d d -v ON_ERROR_STOP=1 -1 -q < in/s.sql
docker exec k7rpg psql -U own -d d -q -c "CREATE ROLE ver LOGIN PASSWORD '$VERPW'; GRANT CONNECT ON DATABASE d TO ver; GRANT USAGE ON SCHEMA public TO ver; GRANT REFERENCES ON ALL TABLES IN SCHEMA public TO ver;"
echo "postgresql://ver:$VERPW@k7rpg:5432/d" > in/ver.url; echo "postgresql://own:$OWNPW@k7rpg:5432/d" > in/own.url
printf 'database:\n  connections:\n    verifier:\n      credentialRef: "file:/w/ver.url"\n    owner:\n      credentialRef: "file:/w/own.url"\n' > in/.d-migrate.yaml
for r in owner verifier; do echo "== compare $r"; ./dm.sh schema compare --source file:s.yaml --target db:$r; echo "exit $?"
echo "== migrate $r"; ./dm.sh schema migrate --source s.yaml --target db:$r --dialect postgresql --output up_$r.sql --report up_$r.report.yaml --report-format yaml; echo "exit $?"; wc -c < in/up_$r.sql; done
docker rm -f k7rpg >/dev/null; docker network rm k7rep >/dev/null; rm -f in/ver.url in/own.url
