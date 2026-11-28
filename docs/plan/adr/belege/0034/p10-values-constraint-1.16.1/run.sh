#!/bin/sh
# Probe P10: values_constraint an einer Inline-Enum. Datei gegen Datei (Up, Down, Umbenennung, Fehler E126), dann gegen
# PostgreSQL mit lesender Rolle (compare, migrate --target db:). Protokoll: run.out (./run.sh > run.out 2>&1).
set -u
cd "$(dirname "$0")"
OWNPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n"); VERPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
cleanup() { docker rm -f k10pg >/dev/null 2>&1; docker network rm k10net >/dev/null 2>&1; rm -f in/ver.url in/own.url in/.d-migrate.yaml; }
trap cleanup EXIT INT TERM
sql() { grep -v "^--" "$1" | grep -v '^$'; }
echo "== --version"; ./dm.sh --version
echo "== generate e1 (Anfangsstand, benannter CHECK)"; ./dm.sh schema generate --source e1.yaml --target postgresql --deterministic --output V1.sql --report V1.report.yaml; echo "exit $?"; sql in/V1.sql
echo "== migrate e2 gegen file:e1 (Wert dazu)"; ./dm.sh schema migrate --source e2.yaml --target file:e1.yaml --dialect postgresql --output V2.sql --report V2.report.yaml --report-format yaml; echo "exit $?"; [ -f in/V2.sql ] && sql in/V2.sql; grep -E "code:|downBlocked|destructiveCount" in/V2.report.yaml
echo "== migrate e2 gegen file:e1 mit --generate-rollback"; ./dm.sh schema migrate --source e2.yaml --target file:e1.yaml --dialect postgresql --output V2g.sql --report V2g.report.yaml --report-format yaml --generate-rollback --rollback-output R2.sql; echo "exit $?"; grep -E "code:|downBlocked" in/V2g.report.yaml; [ -f in/R2.sql ] && sql in/R2.sql
echo "== migrate e1 gegen file:e2 (Ruecknahme als Vorwaertskorrektur, Wert weg)"; ./dm.sh schema migrate --source e1.yaml --target file:e2.yaml --dialect postgresql --output V3.sql --report V3.report.yaml --report-format yaml; echo "exit $?"; [ -f in/V3.sql ] && sql in/V3.sql; grep -E "code:|destructiveCount" in/V3.report.yaml
echo "== migrate e2r gegen file:e2 (Umordnung der Werte)"; ./dm.sh schema migrate --source e2r.yaml --target file:e2.yaml --dialect postgresql --output Vr.sql --report Vr.report.yaml --report-format yaml; echo "exit $?"; [ -f in/Vr.sql ] && sql in/Vr.sql | grep -c .
echo "== migrate e1n gegen file:e1 (anderer Name des CHECK)"; ./dm.sh schema migrate --source e1n.yaml --target file:e1.yaml --dialect postgresql --output Vn.sql --report Vn.report.yaml --report-format yaml; echo "exit $?"; [ -f in/Vn.sql ] && sql in/Vn.sql
echo "== validate an einer Textspalte (E126 erwartet)"; ./dm.sh schema validate --source bad-typ.yaml; echo "exit $?"
echo "== validate mit leerem Namen (E126 erwartet)"; ./dm.sh schema validate --source bad-leer.yaml; echo "exit $?"
docker network create --internal k10net >/dev/null
docker run -d --rm --name k10pg --network k10net -e POSTGRES_PASSWORD="$OWNPW" -e POSTGRES_USER=own -e POSTGRES_DB=d $PG >/dev/null
for i in $(seq 1 30); do docker exec k10pg pg_isready -U own -d d >/dev/null 2>&1 && break; sleep 1; done; sleep 2
q() { docker exec -i k10pg psql -U own -d d -v ON_ERROR_STOP=1 -At "$@"; }
checks() { q -c "SELECT conrelid::regclass||'|'||conname||'|'||pg_get_constraintdef(oid) FROM pg_constraint WHERE contype='c' ORDER BY 1"; }
echo "== V1 anwenden"; q -1 -q < in/V1.sql; echo "exit $?"; checks
q -q -c "CREATE ROLE ver LOGIN PASSWORD '$VERPW'; GRANT CONNECT ON DATABASE d TO ver; GRANT USAGE ON SCHEMA public TO ver; GRANT REFERENCES ON ALL TABLES IN SCHEMA public TO ver;"
echo "postgresql://ver:$VERPW@k10pg:5432/d" > in/ver.url; echo "postgresql://own:$OWNPW@k10pg:5432/d" > in/own.url
printf 'database:\n  connections:\n    verifier:\n      credentialRef: "file:/w/ver.url"\n    owner:\n      credentialRef: "file:/w/own.url"\n' > in/.d-migrate.yaml
export NET=k10net
echo "== compare file:e1 gegen db:verifier"; ./dm.sh schema compare --source file:e1.yaml --target db:verifier; echo "exit $?"
echo "== migrate e1 gegen db:verifier (geplante Anweisungen)"; ./dm.sh schema migrate --source e1.yaml --target db:verifier --dialect postgresql --output Vdb.sql --report Vdb.report.yaml --report-format yaml; echo "exit $?"; [ -f in/Vdb.sql ] && sql in/Vdb.sql | grep -c .
echo "== V2 anwenden (Wert dazu)"; q -1 -q < in/V2.sql; echo "exit $?"; checks
echo "== compare file:e2 gegen db:verifier nach V2"; ./dm.sh schema compare --source file:e2.yaml --target db:verifier; echo "exit $?"
echo "== compare file:e1 gegen db:verifier nach V2 (alter Stand, Abweichung erwartet)"; ./dm.sh schema compare --source file:e1.yaml --target db:verifier; echo "exit $?"
echo "== Zeile mit LOCKED, dann V3 (Wert weg) anwenden"; q -q -c "INSERT INTO obj_account VALUES (gen_random_uuid(), 'LOCKED')"; q -1 -q < in/V3.sql; echo "exit $?"; checks
echo "== Zeile loeschen, V3 erneut anwenden"; q -q -c "DELETE FROM obj_account"; q -1 -q < in/V3.sql; echo "exit $?"; checks
echo "== compare file:e1 gegen db:verifier nach V3"; ./dm.sh schema compare --source file:e1.yaml --target db:verifier; echo "exit $?"
