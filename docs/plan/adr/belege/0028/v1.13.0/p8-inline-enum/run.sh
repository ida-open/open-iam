#!/bin/sh
set -u
cd "$(dirname "$0")"
OWNPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n"); VERPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
cleanup() { docker rm -f k9epg >/dev/null 2>&1; docker network rm k9enet >/dev/null 2>&1; rm -f in/ver.url in/own.url; }
trap cleanup EXIT INT TERM
echo "== --version"; ./dm.sh --version
echo "== generate e1"; ./dm.sh schema generate --source e1.yaml --target postgresql --deterministic --output V1.sql --report V1.report.yaml; echo "exit $?"; grep -v "^--" in/V1.sql
echo "== migrate e2 gegen file:e1 (Wert dazu)"; ./dm.sh schema migrate --source e2.yaml --target file:e1.yaml --dialect postgresql --output V2.sql --report V2.report.yaml --report-format yaml; echo "exit $?"; [ -f in/V2.sql ] && grep -v "^--" in/V2.sql; grep -E "code:|downBlocked|destructiveCount" in/V2.report.yaml
echo "== migrate e2 gegen file:e1 mit --generate-rollback"; ./dm.sh schema migrate --source e2.yaml --target file:e1.yaml --dialect postgresql --output V2g.sql --report V2g.report.yaml --report-format yaml --generate-rollback --rollback-output R2.sql; echo "exit $?"; grep -E "code:|downBlocked" in/V2g.report.yaml
echo "== migrate e1 gegen file:e2 (Ruecknahme als Vorwaertskorrektur, Wert weg)"; ./dm.sh schema migrate --source e1.yaml --target file:e2.yaml --dialect postgresql --output V3.sql --report V3.report.yaml --report-format yaml; echo "exit $?"; grep -v "^--" in/V3.sql; grep -E "code:|destructiveCount" in/V3.report.yaml
echo "== migrate e2r gegen file:e2 (Umordnung)"; ./dm.sh schema migrate --source e2r.yaml --target file:e2.yaml --dialect postgresql --output Vr.sql --report Vr.report.yaml --report-format yaml; echo "exit $?"; grep -v "^--" in/Vr.sql | grep -c .
docker network create --internal k9enet >/dev/null
docker run -d --rm --name k9epg --network k9enet -e POSTGRES_PASSWORD="$OWNPW" -e POSTGRES_USER=own -e POSTGRES_DB=d $PG >/dev/null
for i in $(seq 1 30); do docker exec k9epg pg_isready -U own -d d >/dev/null 2>&1 && break; sleep 1; done; sleep 2
q() { docker exec -i k9epg psql -U own -d d -v ON_ERROR_STOP=1 -At "$@"; }
echo "== V1 anwenden"; q -1 -q < in/V1.sql; echo "exit $?"
q -c "SELECT conrelid::regclass||'|'||conname||'|'||pg_get_constraintdef(oid) FROM pg_constraint WHERE contype='c' ORDER BY 1"
q -q -c "CREATE ROLE ver LOGIN PASSWORD '$VERPW'; GRANT CONNECT ON DATABASE d TO ver; GRANT USAGE ON SCHEMA public TO ver; GRANT REFERENCES ON ALL TABLES IN SCHEMA public TO ver;"
echo "postgresql://ver:$VERPW@k9epg:5432/d" > in/ver.url; echo "postgresql://own:$OWNPW@k9epg:5432/d" > in/own.url
printf 'database:\n  connections:\n    verifier:\n      credentialRef: "file:/w/ver.url"\n    owner:\n      credentialRef: "file:/w/own.url"\n' > in/.d-migrate.yaml
export NET=k9enet
for r in owner verifier; do echo "== compare file:e1 gegen db:$r"; ./dm.sh schema compare --source file:e1.yaml --target db:$r; echo "exit $?"; echo "== migrate e1 gegen db:$r"; ./dm.sh schema migrate --source e1.yaml --target db:$r --dialect postgresql --output Vdb_$r.sql --report Vdb_$r.report.yaml --report-format yaml; echo "exit $?"; grep -v "^--" in/Vdb_$r.sql | grep -c .; done
echo "== V2 anwenden"; q -1 -q < in/V2.sql; echo "exit $?"
q -c "SELECT conrelid::regclass||'|'||conname||'|'||pg_get_constraintdef(oid) FROM pg_constraint WHERE contype='c' ORDER BY 1"
echo "== compare file:e2 gegen db:verifier nach V2"; ./dm.sh schema compare --source file:e2.yaml --target db:verifier; echo "exit $?"
echo "== Zeile mit LOCKED, dann V3 (Wert weg) anwenden"; q -q -c "INSERT INTO obj_account VALUES (gen_random_uuid(), 'LOCKED')"; q -1 -q < in/V3.sql; echo "exit $?"
q -c "SELECT conrelid::regclass||'|'||conname||'|'||pg_get_constraintdef(oid) FROM pg_constraint WHERE contype='c' ORDER BY 1"
