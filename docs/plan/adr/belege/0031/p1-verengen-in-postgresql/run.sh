#!/bin/sh
# Probe P1 zu ADR-0031: Was PostgreSQL 18 beim Verengen einer Spalte mit Bestand tut, ohne Netz.
# Anweisungsform wie das Rücknahme-Skript des Generators der Referenz (P5 in ADR-0034): ALTER COLUMN ... TYPE.
set -u
cd "$(dirname "$0")"
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
NAME=k10pg31
cleanup() { docker rm -f "$NAME" >/dev/null 2>&1; }
trap cleanup EXIT INT TERM
PW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
docker run -d --rm --name "$NAME" --network none -e POSTGRES_PASSWORD="$PW" -e POSTGRES_USER=own -e POSTGRES_DB=d "$PG" >/dev/null
for i in $(seq 1 30); do docker exec "$NAME" pg_isready -U own -d d >/dev/null 2>&1 && break; sleep 1; done
sleep 2
q() { docker exec -i "$NAME" psql -U own -d d -X -P pager=off "$@"; }
say() { echo; echo "== $1"; }

say "Fixture: obj_t(a_amount numeric(15,6)) mit drei Zeilen 1.234567, 1.234500, 123456789.5; a_text varchar(10)"
q -q <<'SQL'
CREATE TABLE obj_t (id int PRIMARY KEY, a_amount numeric(15,6), a_text varchar(10));
INSERT INTO obj_t VALUES (1, 1.234567, 'abcdefghij'), (2, 1.234500, 'abc'), (3, 123456789.5, 'x');
SQL
q -c "SELECT id, a_amount FROM obj_t ORDER BY id;"

say "Verengen von scale ohne Überlauf (Zeilen 1 und 2, scale 6 nach 4): PostgreSQL rundet still, Exit 0"
q <<'SQL'
BEGIN;
DELETE FROM obj_t WHERE id = 3;
ALTER TABLE obj_t ALTER COLUMN a_amount TYPE numeric(15,4);
SELECT id, a_amount FROM obj_t ORDER BY id;
ROLLBACK;
SQL

say "Verengen der Stellen vor dem Komma von 9 auf 8 mit Bestand (Zeile 3): Fehler, Zustand unverändert"
q -c "ALTER TABLE obj_t ALTER COLUMN a_amount TYPE numeric(14,6);" 2>&1
q -c "SELECT id, a_amount FROM obj_t ORDER BY id;"

say "Verengen einer Textlänge unter die Länge einer vorhandenen Zeile: Fehler"
q -c "ALTER TABLE obj_t ALTER COLUMN a_text TYPE varchar(5);" 2>&1
