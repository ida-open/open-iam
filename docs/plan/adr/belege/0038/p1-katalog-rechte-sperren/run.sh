#!/bin/sh
# Probe P1 zu ADR-0038: Katalog, Rechte und Sperren von PostgreSQL 18, ohne Netz.
# Alle Sitzungen laufen über den lokalen Socket im Container; der Container hat kein Netz.
set -u
cd "$(dirname "$0")"
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
NAME=k10pg
cleanup() { docker rm -f "$NAME" >/dev/null 2>&1; }
trap cleanup EXIT INT TERM
SUPERPW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
docker run -d --rm --name "$NAME" --network none -e POSTGRES_PASSWORD="$SUPERPW" -e POSTGRES_USER=own -e POSTGRES_DB=d "$PG" >/dev/null
for i in $(seq 1 30); do docker exec "$NAME" pg_isready -U own -d d >/dev/null 2>&1 && break; sleep 1; done
sleep 2
q() { docker exec -i "$NAME" psql -U "${ROLE:-own}" -d d -X -P pager=off "$@"; }
say() { echo; echo "== $1"; }

say "Version"
q -At -c "SELECT version();" | cut -c1-40

q -q <<'SQL'
CREATE ROLE eig LOGIN;
GRANT CONNECT ON DATABASE d TO eig;
GRANT USAGE, CREATE ON SCHEMA public TO eig;
CREATE ROLE ver LOGIN;
GRANT CONNECT ON DATABASE d TO ver;
GRANT USAGE ON SCHEMA public TO ver;
CREATE ROLE other LOGIN;
GRANT CONNECT ON DATABASE d TO other;
GRANT USAGE ON SCHEMA public TO other;
SQL
# Die Tabellen gehören der Rolle eig (kein Superuser), die Schema-App der Referenz hat dieselbe Stellung.
ROLE=eig q -q <<'SQL'
CREATE TABLE obj_a (id uuid PRIMARY KEY, a_state text, a_x text,
  CONSTRAINT ck_a_state CHECK (a_state IN ('ON', 'OFF')));
CREATE TABLE obj_b (id uuid PRIMARY KEY, a_state text NOT NULL,
  CONSTRAINT ck_a_state CHECK (a_state IN ('ON', 'OFF', 'AUTO')));
SQL

say "pg_constraint: derselbe CHECK-Name in zwei Tabellen (conname ist nicht eindeutig), NOT NULL als contype n"
q -c "SELECT conrelid::regclass AS tabelle, conname, contype FROM pg_constraint
      WHERE conrelid IN ('obj_a'::regclass, 'obj_b'::regclass) ORDER BY 1, 2, 3;"

say "pg_get_constraintdef: Werteliste als = ANY (ARRAY[...]) trotz IN (...) in der Anweisung"
q -At -c "SELECT conrelid::regclass, pg_get_constraintdef(oid) FROM pg_constraint
          WHERE conname = 'ck_a_state' ORDER BY 1;"

say "ALTER TABLE verlangt das Eigentum (Rolle other)"
ROLE=other q -c "ALTER TABLE obj_a ADD COLUMN a_y text;" 2>&1

say "Der Eigentümer entzieht sich ein Recht und erteilt es sich wieder"
ROLE=eig q -At -c "REVOKE SELECT ON obj_a FROM eig;" 2>&1
ROLE=eig q -At -c "SELECT count(*) FROM obj_a;" 2>&1
ROLE=eig q -At -c "GRANT SELECT ON obj_a TO eig;" 2>&1
ROLE=eig q -At -c "SELECT count(*) FROM obj_a;" 2>&1

say "CHECK ohne NOT VALID: Sperre und Prüfung jeder Zeile"
ROLE=eig q -q -c "ALTER TABLE obj_a DROP CONSTRAINT ck_a_state;"
ROLE=eig q -q -c "INSERT INTO obj_a (id, a_state) VALUES (gen_random_uuid(), 'AUTO');"
ROLE=eig q <<'SQL'
BEGIN;
ALTER TABLE obj_a ADD CONSTRAINT ck_a_state2 CHECK (a_state IN ('ON', 'OFF', 'AUTO'));
SELECT mode, granted FROM pg_locks WHERE relation = 'obj_a'::regclass AND pid = pg_backend_pid() AND locktype = 'relation'
  ORDER BY mode;
ROLLBACK;
SQL
echo "-- die Zeile 'AUTO' verletzt den engeren CHECK:"
ROLE=eig q -c "ALTER TABLE obj_a ADD CONSTRAINT ck_a_state3 CHECK (a_state IN ('ON', 'OFF'));" 2>&1
echo "-- mit NOT VALID wird die vorhandene Zeile nicht geprüft:"
ROLE=eig q -c "ALTER TABLE obj_a ADD CONSTRAINT ck_a_state3 CHECK (a_state IN ('ON', 'OFF')) NOT VALID;" 2>&1
ROLE=eig q -q -c "ALTER TABLE obj_a DROP CONSTRAINT ck_a_state3;"
ROLE=eig q -q -c "ALTER TABLE obj_a ADD CONSTRAINT ck_a_state CHECK (a_state IN ('ON', 'OFF', 'AUTO'));"

say "Rolle ver ohne Tabellenrecht: information_schema zeigt nichts, pg_catalog liest sie"
ROLE=ver q -At -c "SELECT 'tables', count(*) FROM information_schema.tables WHERE table_name = 'obj_a';" \
  -c "SELECT 'columns', count(*) FROM information_schema.columns WHERE table_name = 'obj_a';" \
  -c "SELECT 'pg_constraint contype c', count(*) FROM pg_constraint WHERE conrelid = 'obj_a'::regclass AND contype = 'c';"
say "Rolle ver mit REFERENCES: information_schema zeigt Tabelle und Spalten, keine Zeile lesbar"
ROLE=eig q -q -c "GRANT REFERENCES ON obj_a, obj_b TO ver;"
ROLE=ver q -At -c "SELECT 'tables', count(*) FROM information_schema.tables WHERE table_name = 'obj_a';" \
  -c "SELECT 'columns', count(*) FROM information_schema.columns WHERE table_name = 'obj_a';" \
  -c "SELECT 'pg_constraint contype c', count(*) FROM pg_constraint WHERE conrelid = 'obj_a'::regclass AND contype = 'c';"
ROLE=ver q -c "SELECT * FROM obj_a;" 2>&1
ROLE=ver q -c "INSERT INTO obj_a (id) VALUES (gen_random_uuid());" 2>&1
ROLE=ver q -c "CREATE TABLE obj_c (id int);" 2>&1
say "Rechte über PUBLIC (Rolle ver): TEMPORARY auf der Datenbank, CREATE auf Datenbank und Schema"
q -At -c "SELECT has_database_privilege('ver', 'd', 'TEMPORARY'), has_database_privilege('ver', 'd', 'CREATE'),
          has_schema_privilege('ver', 'public', 'CREATE');"
say "Fremdschlüssel zwischen temporärer und dauerhafter Tabelle (beide Richtungen)"
ROLE=ver q -c "CREATE TEMP TABLE t_tmp (id uuid REFERENCES obj_a (id));" 2>&1
ROLE=eig q <<'SQL' 2>&1
CREATE TEMP TABLE t_tmp2 (id uuid PRIMARY KEY);
CREATE TABLE obj_d (id uuid REFERENCES t_tmp2 (id));
SQL

say "Advisory Lock: zweite Sitzung erhält die Sperre nicht"
(docker exec "$NAME" psql -U own -d d -X -At -c "SELECT pg_advisory_lock(42);" -c "SELECT pg_sleep(4);" >/dev/null 2>&1 &)
sleep 1.5
q -At -c "SELECT pg_try_advisory_lock(42);"
sleep 4

say "archive_timeout"
q -At -c "SHOW archive_timeout;"
q -q -c "ALTER SYSTEM SET archive_timeout = '60s';" -c "SELECT pg_reload_conf();" >/dev/null
sleep 1
q -At -c "SHOW archive_timeout;" -c "SELECT context FROM pg_settings WHERE name = 'archive_timeout';"
