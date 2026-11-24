#!/bin/sh
set -u
cd "$(dirname "$0")"
OWNPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n"); VERPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
cleanup() { docker rm -f k9pg >/dev/null 2>&1; docker network rm k9net >/dev/null 2>&1; rm -f in/ver.url in/own.url; }
trap cleanup EXIT INT TERM
docker network create --internal k9net >/dev/null
docker run -d --rm --name k9pg --network k9net -e POSTGRES_PASSWORD="$OWNPW" -e POSTGRES_USER=own -e POSTGRES_DB=d $PG >/dev/null
for i in $(seq 1 30); do docker exec k9pg pg_isready -U own -d d >/dev/null 2>&1 && break; sleep 1; done
sleep 2
q() { docker exec -i k9pg psql -U own -d d -v ON_ERROR_STOP=1 -At "$@"; }
q -1 < in/V1.sql
q -c "CREATE ROLE ver LOGIN PASSWORD '$VERPW'; GRANT CONNECT ON DATABASE d TO ver; GRANT USAGE ON SCHEMA public TO ver;
      GRANT REFERENCES ON ALL TABLES IN SCHEMA public TO ver;"
echo "postgresql://ver:$VERPW@k9pg:5432/d" > in/ver.url; echo "postgresql://own:$OWNPW@k9pg:5432/d" > in/own.url
printf 'database:\n  connections:\n    verifier:\n      credentialRef: "file:/w/ver.url"\n    owner:\n      credentialRef: "file:/w/own.url"\n' > in/.d-migrate.yaml
export NET=k9net
echo "== --version"; ./dm.sh --version
echo "== A verifier vs s1.yaml (mit CHECKs)"; ./dm.sh schema compare --source file:s1.yaml --target db:verifier; echo "exit $?"
echo "== B verifier vs s1.verify.yaml (ohne CHECKs)"; ./dm.sh schema compare --source file:s1.verify.yaml --target db:verifier; echo "exit $?"
echo "== C owner vs s1.yaml"; ./dm.sh schema compare --source file:s1.yaml --target db:owner; echo "exit $?"
echo "== D owner migrate --target db: (gleichnamige ck_a_state)"; ./dm.sh schema migrate --source s1.yaml --target db:owner --dialect postgresql --output Vdb.sql --report Vdb.report.yaml --report-format yaml; echo "exit $?"; echo "-- Vdb.sql:"; cat in/Vdb.sql
echo "== E verifier migrate --target db:"; ./dm.sh schema migrate --source s1.yaml --target db:verifier --dialect postgresql --output Vdbv.sql --report Vdbv.report.yaml --report-format yaml; echo "exit $?"; cat in/Vdbv.sql
