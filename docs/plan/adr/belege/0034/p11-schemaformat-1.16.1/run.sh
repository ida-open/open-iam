#!/bin/sh
# Probe P11: Schemadatei im Schemaformat 1.0 (SPEC-470). validate, generate und migrate Datei gegen Datei ohne Netz,
# Anwenden auf PostgreSQL 18.7, Vergleich des Katalogs mit den Erwartungen in in/erwartet-*.txt, Abweisung bzw. Annahme
# einzelner Zeilen, Gegenproben. Protokoll: run.out (./run.sh > run.out 2>&1).
set -u
cd "$(dirname "$0")"
PG=postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71
C=oiam-p11-pg
PW=$(od -An -tx1 -N12 /dev/urandom | tr -d " \n")
TMP=$(mktemp -d)
cleanup() {
  docker rm -f -v $C >/dev/null 2>&1
  rm -rf "$TMP"
  rm -f out/identisch* out/gegenprobe* out/unbekannt* out/V2frisch* out/fkidx-ohne.* out/fkidx-ziel.* out/fkidx-unique* out/fkidx-neu.* out/fkidx*.report.yaml
}
trap cleanup EXIT INT TERM
mkdir -p out; rm -f out/*
say() { echo; echo "== $1"; }
dm() { ./dm.sh --config /in/leer-abbildung.yaml "$@"; }
run() { dm "$@" >"$TMP/dm.log" 2>&1; rc=$?; echo "exit $rc"; [ $rc -eq 0 ] || tail -20 "$TMP/dm.log"; }
generate() { # <Eingabe> <Name der Ausgabe>
  run schema generate --source "$1" --target postgresql --output "$2.sql" --report "$2.report.yaml" --deterministic
}
migrate() { # <Soll> <Ist> <Name der Ausgabe>
  run schema migrate --source "$1" --target "file:$2" --dialect postgresql --output "$3.sql" \
    --report "$3.report.yaml" --report-format yaml
}
report() { # <Bericht>: Zeilen zu Status, Zählern, Hinweisen und ausgelassenen Objekten
  grep -E '^status:|^ *(statementsTotal|destructiveCount|planFullyRollbackable):|code:|skipped|warnings:|errors:' "$1" |
    sed 's/^/  Bericht: /'
}
sql() { grep -v '^ *--' "$1" | grep -v '^$'; }

say "--version"; ./dm.sh --version
for f in s1 s2 ablage; do say "validate $f.yaml"; run schema validate --source "/in/$f.yaml"; cat "$TMP/dm.log"; done

say "generate s1.yaml (Anfangsstand)"; generate /in/s1.yaml V1; report out/V1.report.yaml
say "generate ablage.yaml"; generate /in/ablage.yaml ablage; report out/ablage.report.yaml
say "migrate s2 gegen file:s1"; migrate /in/s2.yaml /in/s1.yaml V2; report out/V2.report.yaml
say "V2.sql ohne Kommentare"; sql out/V2.sql
for f in s1 s2 ablage; do
  say "migrate $f gegen file:$f (unveränderte Datei)"; migrate "/in/$f.yaml" "/in/$f.yaml" identisch
  echo "Anweisungen: $(sql out/identisch.sql 2>/dev/null | grep -c .)"; rm -f out/identisch*
done

docker run -d --rm --pull never --name $C --network none -e POSTGRES_PASSWORD="$PW" $PG >/dev/null
for i in $(seq 1 60); do docker exec $C pg_isready -q -h 127.0.0.1 -U postgres && break; sleep 1; done
psqlc() { db=$1; shift; docker exec -i $C psql -U postgres -d "$db" -v ON_ERROR_STOP=1 -At "$@"; }
say "PostgreSQL"; psqlc postgres -c "SHOW server_version"
neu() { psqlc postgres -c "CREATE DATABASE $1" >/dev/null; }
anwenden() { echo "anwenden $2 auf $1"; psqlc "$1" -1 -q < "$2"; echo "exit $?"; }

# Katalog des Schemas public: Spalten (Typ, NOT NULL, Voreinstellung, Identität), Constraints ohne die NOT-NULL-Einträge,
# Indizes außer denen der Primärschlüssel, jedes weitere Objekt.
cat > "$TMP/katalog.sql" <<'EOF'
SELECT 'col|' || c.relname || '|' || a.attname || '|' || format_type(a.atttypid, a.atttypmod) || '|'
       || CASE WHEN a.attnotnull THEN 'notnull' ELSE 'null' END
       || CASE WHEN a.atthasdef THEN '|default' ELSE '' END
       || CASE WHEN a.attidentity <> '' THEN '|identity' ELSE '' END
  FROM pg_attribute a JOIN pg_class c ON c.oid = a.attrelid
 WHERE c.relnamespace = 'public'::regnamespace AND c.relkind = 'r' AND a.attnum > 0 AND NOT a.attisdropped
UNION ALL
SELECT 'con|' || c.relname || '|' || CASE WHEN k.contype = 'p' THEN '(pk)' ELSE k.conname END || '|'
       || pg_get_constraintdef(k.oid) || CASE WHEN k.convalidated THEN '' ELSE '|NOT VALID' END
  FROM pg_constraint k JOIN pg_class c ON c.oid = k.conrelid
 WHERE c.relnamespace = 'public'::regnamespace AND k.contype <> 'n'
UNION ALL
SELECT 'idx|' || pg_get_indexdef(x.indexrelid)
  FROM pg_index x JOIN pg_class c ON c.oid = x.indrelid
 WHERE c.relnamespace = 'public'::regnamespace AND NOT x.indisprimary
UNION ALL
SELECT 'rel|' || relkind::text || '|' || relname FROM pg_class
 WHERE relnamespace = 'public'::regnamespace AND relkind NOT IN ('r', 'i')
UNION ALL
SELECT 'fn|' || proname FROM pg_proc WHERE pronamespace = 'public'::regnamespace
UNION ALL
SELECT 'type|' || typname FROM pg_type
 WHERE typnamespace = 'public'::regnamespace AND typtype <> 'c' AND typcategory <> 'A'
UNION ALL
SELECT 'schema|' || nspname FROM pg_namespace
 WHERE nspname NOT LIKE 'pg\_%' AND nspname NOT IN ('public', 'information_schema');
EOF
katalog() { # <Datenbank> <Erwartung>: Unterschiede mit "<" nur erwartet, ">" nur im Katalog
  psqlc "$1" -f - < "$TMP/katalog.sql" | LC_ALL=C sort > "$TMP/ist.txt"
  if diff "$2" "$TMP/ist.txt"; then
    echo "Katalog $1 = $2: $(grep -c '^col' "$2") Spalten, $(grep -c '^con' "$2") Constraints," \
      "$(grep -c '^idx' "$2") Indizes"
  else
    echo "Katalog $1 weicht von $2 ab"
  fi
}
fall() { # <Datenbank> <abgewiesen|angenommen> <Bezeichnung> <SQL>
  out=$(psqlc "$1" -q -v VERBOSITY=sqlstate -c "$4" 2>&1); rc=$?
  if [ $rc -eq 0 ]; then ist=angenommen; code=; else ist=abgewiesen; code=" $(echo "$out" | sed 's/.*ERROR: *//')"; fi
  if [ "$ist" = "$2" ]; then urteil=OK; else urteil=ABWEICHUNG; fi
  echo "$urteil | $3 | erwartet $2 | $ist$code"
}

A=00000000-0000-0000-0000-00000000000a
B=00000000-0000-0000-0000-00000000000b
D=00000000-0000-0000-0000-00000000000d
E=00000000-0000-0000-0000-00000000000e
F=00000000-0000-0000-0000-00000000000f
account() { # <tenant> <id> <name> <state>
  echo "INSERT INTO obj_account (tenant_id, id, schema_version, version, a_name, a_state, a_amount)
        VALUES ('$1', '$2', 'v', 1, '$3', '$4', 1.5)"
}
device() { # <tenant> <id> <code-Literal>
  echo "INSERT INTO obj_device (tenant_id, id, schema_version, version, a_state, a_code)
        VALUES ('$1', '$2', 'v', 1, 'ON', $3)"
}
rel() { # <Tabelle> <tenant> <relation_id> <source> <target>
  echo "INSERT INTO $1 (tenant_id, relation_id, source_id, target_id) VALUES ('$2', '$3', '$4', '$5')"
}

say "Anfangsstand: V1.sql anwenden, Katalog vergleichen"
neu stand; anwenden stand out/V1.sql; katalog stand in/erwartet-s1.txt
say "Anfangsstand: einzelne Zeilen"
fall stand angenommen "Konto n1 in t1" "$(account t1 $A n1 ACTIVE)"
fall stand angenommen "Gerät in t1" "$(device t1 $D NULL)"
fall stand angenommen "Relation in t1" "$(rel rel_account_of t1 $A $A $D)"
fall stand abgewiesen "Relation in t2 auf Objekte von t1" "$(rel rel_account_of t2 $B $A $D)"
fall stand abgewiesen "zweites Konto n1 in t1" "$(account t1 $B n1 ACTIVE)"
fall stand angenommen "Konto n1 in t2" "$(account t2 $B n1 ACTIVE)"
fall stand abgewiesen "Wert LOCKED vor der Erweiterung der Werteliste" "$(account t1 $E n2 LOCKED)"
fall stand angenommen "zweites Gerät ohne a_code in t1" "$(device t1 $E NULL)"
fall stand angenommen "Gerät a_code c in t1" "$(device t1 $F "'c'")"
fall stand abgewiesen "zweites Gerät a_code c in t1" "$(device t1 $B "'c'")"
fall stand abgewiesen "zweite Relation derselben Quelle (max 1)" "$(rel rel_account_of t1 $B $A $E)"
fall stand abgewiesen "Löschen eines Geräts mit Relation" "DELETE FROM obj_device WHERE tenant_id='t1' AND id='$D'"
fall stand angenommen "Ziel in t1" "INSERT INTO iam_z_target VALUES ('c', '$A', 't1')"
fall stand angenommen "Verweis auf Ziel in t1" "INSERT INTO iam_a_ref (id, tenant_id, target_id) VALUES ('$A', 't1', '$A')"
fall stand abgewiesen "Verweis aus t2 auf Ziel von t1" "INSERT INTO iam_a_ref (id, tenant_id, target_id) VALUES ('$B', 't2', '$A')"
fall stand abgewiesen "Formzeile in t2 zu Objekt von t1" \
  "INSERT INTO pfm_c0998eb18bb4267e (tenant_id, id, key_id, form) VALUES ('t2', '$A', 'k', 'f')"
fall stand abgewiesen "Konto ohne Pflichtspalte a_name" \
  "INSERT INTO obj_account (tenant_id, id, schema_version, version, a_amount) VALUES ('t1', '$E', 'v', 1, 1)"
fall stand abgewiesen "tenant_id mit 65 Zeichen" "$(account "$(printf '%065d' 0)" $E n3 ACTIVE)"

say "Folgestand: V2.sql auf den Bestand anwenden, Katalog vergleichen"
anwenden stand out/V2.sql; katalog stand in/erwartet-s2.txt
say "Folgestand: einzelne Zeilen"
fall stand angenommen "Wert LOCKED" "$(account t1 $E n2 LOCKED)"
fall stand angenommen "zweites Konto n1 in t1 ohne @Unique" "$(account t1 $F n1 ACTIVE)"
fall stand angenommen "a_x_code x in t1" "UPDATE obj_account SET a_x_code='x' WHERE tenant_id='t1' AND id='$A'"
fall stand abgewiesen "zweites a_x_code x in t1" "UPDATE obj_account SET a_x_code='x' WHERE tenant_id='t1' AND id='$E'"
fall stand angenommen "a_x_code x in t2" "UPDATE obj_account SET a_x_code='x' WHERE tenant_id='t2' AND id='$B'"
fall stand angenommen "Ausweis in t1" \
  "INSERT INTO obj_badge (tenant_id, id, schema_version, version, a_serial) VALUES ('t1', '$A', 'v', 1, 's')"
fall stand angenommen "neue Relation in t1" "$(rel rel_holds t1 $A $A $A)"
fall stand abgewiesen "neue Relation in t2 auf Objekte von t1" "$(rel rel_holds t2 $B $A $A)"
fall stand abgewiesen "Löschen des Ausweises mit Relation" "DELETE FROM obj_badge WHERE tenant_id='t1' AND id='$A'"
fall stand abgewiesen "Löschen eines Ziels mit Verweis (FK aus V1)" "DELETE FROM iam_z_target WHERE tenant_id='t1' AND id='$A'"

say "generate s2.yaml als frischer Stand, Katalog vergleichen"
generate /in/s2.yaml V2frisch; report out/V2frisch.report.yaml
neu frisch; anwenden frisch out/V2frisch.sql; katalog frisch in/erwartet-s2.txt

say "Ablage: ablage.sql anwenden, Katalog vergleichen"
neu ablage; anwenden ablage out/ablage.sql; katalog ablage in/erwartet-ablage.txt


say "Verweis auf einen eindeutigen Index: validate und generate"
run schema validate --source /in/fkidx.yaml
generate /in/fkidx.yaml fkidx; sql out/fkidx.sql
neu fk_generate; anwenden fk_generate out/fkidx.sql
say "migrate: Ziel mit Index besteht, der verweisende Typ kommt hinzu"
generate /in/fkidx-ziel.yaml fkidx-ziel; neu fk_ziel; anwenden fk_ziel out/fkidx-ziel.sql
migrate /in/fkidx.yaml /in/fkidx-ziel.yaml fkidx-neu; sql out/fkidx-neu.sql; anwenden fk_ziel out/fkidx-neu.sql
say "migrate: Ziel besteht ohne Index, Index und verweisender Typ kommen im selben Stand"
generate /in/fkidx-ohne-index.yaml fkidx-ohne; neu fk_ohne; anwenden fk_ohne out/fkidx-ohne.sql
migrate /in/fkidx.yaml /in/fkidx-ohne-index.yaml fkidx-beides; sql out/fkidx-beides.sql
anwenden fk_ohne out/fkidx-beides.sql
say "Überführung (Index als Constraint der Art unique): validate, generate, anwenden, Katalog"
run schema validate --source /in/fkidx-unique.yaml
generate /in/fkidx-unique.yaml fkidx-unique; sql out/fkidx-unique.sql
neu fk_unique; anwenden fk_unique out/fkidx-unique.sql
psqlc fk_unique -f - < "$TMP/katalog.sql" | grep -v '^col' | LC_ALL=C sort
fall fk_unique angenommen "Ziel code c in t1" "INSERT INTO iam_z_target VALUES ('c', '$A', 't1')"
fall fk_unique abgewiesen "zweites Ziel code c in t1" "INSERT INTO iam_z_target VALUES ('c', '$B', 't1')"
fall fk_unique abgewiesen "Verweis aus t2" "INSERT INTO iam_a_ref VALUES ('c', '$B', 't2')"
migrate /in/fkidx-unique.yaml /in/fkidx-unique.yaml identisch; echo "Anweisungen: $(sql out/identisch.sql 2>/dev/null | grep -c .)"
say "Überführung, migrate: Ziel besteht ohne Constraint, Constraint und verweisender Typ kommen im selben Stand"
neu fk_unique_ohne; anwenden fk_unique_ohne out/fkidx-ohne.sql
migrate /in/fkidx-unique.yaml /in/fkidx-ohne-index.yaml fkidx-unique-beides; sql out/fkidx-unique-beides.sql
anwenden fk_unique_ohne out/fkidx-unique-beides.sql
say "Überführung, migrate: Ziel mit Constraint besteht, der verweisende Typ kommt hinzu"
generate /in/fkidx-unique-ziel.yaml fkidx-unique-ziel; neu fk_unique_ziel; anwenden fk_unique_ziel out/fkidx-unique-ziel.sql
migrate /in/fkidx-unique.yaml /in/fkidx-unique-ziel.yaml fkidx-unique-neu; sql out/fkidx-unique-neu.sql
anwenden fk_unique_ziel out/fkidx-unique-neu.sql

say "Gegenprobe 1: s1.yaml ohne required an a_name und ohne timezone an a_since gegen die Erwartung von s1"
sed -e 's/a_name: { max_length: 64, required: true, type: text }/a_name: { max_length: 64, type: text }/' \
  -e 's/a_since: { timezone: true, type: datetime }/a_since: { type: datetime }/' in/s1.yaml > out/gegenprobe.yaml
echo "geänderte Zeilen: $(diff in/s1.yaml out/gegenprobe.yaml | grep -c '^>')"
generate /out/gegenprobe.yaml gegenprobe
neu gegenprobe; anwenden gegenprobe out/gegenprobe.sql; katalog gegenprobe in/erwartet-s1.txt

say "Gegenprobe 2: unbekannter Schlüssel an Dokument, Tabelle, Spalte, Index und Constraint"
sed -e 's/^schema_format: "1.0"$/&\nbogus_document: 1/' \
  -e 's/^  obj_device:$/&\n    bogus_table: 1/' \
  -e 's/a_ref: { type: uuid }/a_ref: { bogus_column: 1, type: uuid }/' \
  -e 's/name: ix_a7687a635ec80a39 }/bogus_index: 1, name: ix_a7687a635ec80a39 }/' \
  -e 's/name: fk_iam_a_ref_target, /bogus_constraint: 1, name: fk_iam_a_ref_target, /' in/s1.yaml > out/unbekannt.yaml
echo "eingefügte Schlüssel: $(grep -o 'bogus_[a-z]*' out/unbekannt.yaml | wc -l)"
say "validate"; run schema validate --source /out/unbekannt.yaml; cat "$TMP/dm.log"
say "generate"; generate /out/unbekannt.yaml unbekannt
[ -f out/unbekannt.sql ] && { echo "Unterschied zu V1.sql außerhalb der Kommentare:"
  sql out/V1.sql > "$TMP/a"; sql out/unbekannt.sql > "$TMP/b"; diff "$TMP/a" "$TMP/b" && echo "  keiner"; }
