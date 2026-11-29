#!/usr/bin/env bash
# Probe: PostgreSQL als Provisionierungsziel (JDBC-Connector). Wegwerf-Container ohne Netz.
# Aufruf: ./run.sh > run.out 2>&1
set -u
IMAGES=(
  "postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f"
  "postgres:18-alpine@sha256:0115267ab5a509022df9319c77be365cef335adb71556c75f60f5360ee247e71"
)
DIR=$(cd "$(dirname "$0")" && pwd)
T=$(mktemp -d "$DIR/tmp.XXXXXX")
C=""
cleanup() {
  docker ps -aq --filter "name=^zp-pg-$$-" | xargs -r docker rm -fv >/dev/null 2>&1
  rm -rf "$T"
}
trap cleanup EXIT INT TERM
trap '' PIPE

gen() { printf 'zpS%s' "$(head -c 18 /dev/urandom | od -An -tx1 | tr -d ' \n')"; }
PW=$(gen); NEWPW=$(gen); ADMINPW=$(gen)
redact() { sed -u -e 's/zpS[0-9a-f]\{36\}/<kennwort>/g' -e 's/SCRAM-SHA-256\$[^ |]*/<hash>/g'; }

head_() { printf '\n==== %s ====\n' "$*"; }
note() { printf '\n-- %s\n' "$*"; }

psqlargs=(-X -v VERBOSITY=verbose -P footer=off -A -F ' | ')

# q <rolle> <db> <sql> [kennwortvariable: PW|NEWPW]
q() {
  local user=$1 db=$2 sql=$3 pwv=${4:-PW}
  printf '\n%s@%s> %s\n' "$user" "$db" "$sql"
  if [ "$user" = postgres ]; then
    printf '%s\n' "$sql" | docker exec -i "$C" psql "${psqlargs[@]}" -U postgres -d "$db" \
      -v pw="$PW" -v newpw="$NEWPW" 2>&1 | grep -v '^LOCATION:'
  else
    printf '%s\n' "$sql" | docker exec -i -e PGPASSWORD="${!pwv}" "$C" psql "${psqlargs[@]}" \
      -h 127.0.0.1 -U "$user" -d "$db" -v newpw="$NEWPW" 2>&1 | grep -v '^LOCATION:'
  fi
}

# dauerhafte Sitzungen: sopen <name> <rolle> <db> [PW|NEWPW]; s <name> <sql>; sclose <name>
declare -A SFD SPOS SPID
MARK=0
sopen() {
  local n=$1 user=$2 db=$3 pwv=${4:-PW} fd
  rm -f "$T/$n.in" "$T/$n.out"; mkfifo "$T/$n.in"; : > "$T/$n.out"
  docker exec -i -e PGPASSWORD="${!pwv}" "$C" sh -c \
    "exec psql -X -v VERBOSITY=verbose -P footer=off -A -F ' | ' -h 127.0.0.1 -U '$user' -d '$db' 2>&1" \
    < "$T/$n.in" > "$T/$n.out" &
  SPID[$n]=$!
  exec {fd}>"$T/$n.in"
  SFD[$n]=$fd; SPOS[$n]=0
  printf '\n[Sitzung %s geoeffnet als %s@%s]\n' "$n" "$user" "$db"
}
ssend() { # senden ohne warten
  local n=$1 sql=$2
  MARK=$((MARK+1)); SMARK=$MARK
  printf '\n[%s]> %s\n' "$n" "$sql"
  printf '%s\n\\warn __M%s__\n' "$sql" "$SMARK" >&"${SFD[$n]}"
}
swait() { # swait <name> <marke> [sekunden*10]
  local n=$1 m=$2 max=${3:-100} i=0
  while ! grep -q "__M${m}__" "$T/$n.out"; do
    sleep 0.1; i=$((i+1)); [ $i -ge "$max" ] && return 1
  done
  tail -c +$((SPOS[$n]+1)) "$T/$n.out" | sed "/__M${m}__/q" | grep -v -e '__M[0-9]*__' -e '^LOCATION:'
  SPOS[$n]=$(stat -c %s "$T/$n.out")
}
s() { ssend "$1" "$2"; swait "$1" "$SMARK" || { tail -c +$((SPOS[$1]+1)) "$T/$1.out" | grep -v -e '^LOCATION:'; echo "[keine Marke: Sitzung antwortet nicht mehr]"; }; }
sclose() { local n=$1 fd=${SFD[$1]}; printf '\\q\n' >&"$fd" 2>/dev/null; exec {fd}>&-; wait "${SPID[$n]}" 2>/dev/null; echo "[Sitzung $n geschlossen]"; }

run_image() {
  local image=$1
  C="zp-pg-$$-$(echo "$image" | sed 's/^postgres:\([0-9]*\).*/\1/')"
  head_ "IMAGE $image"
  docker run -d --name "$C" --network none -e POSTGRES_PASSWORD="$ADMINPW" "$image" >/dev/null || return 1
  local i=0
  until docker exec "$C" pg_isready -q -h 127.0.0.1; do sleep 0.5; i=$((i+1)); [ $i -gt 120 ] && return 1; done
  docker exec -u postgres "$C" sh -c \
    'printf "local all postgres trust\nhost all all 127.0.0.1/32 scram-sha-256\n" > "$PGDATA/pg_hba.conf"'
  q postgres postgres "SELECT pg_reload_conf(); SELECT version();"
  echo; echo "[Aufbau]"
  docker exec -i "$C" psql -X -q -v ON_ERROR_STOP=1 -U postgres -d postgres -v pw="$PW" < "$DIR/setup-roles.sql" 2>&1
  docker exec -i "$C" psql -X -q -v ON_ERROR_STOP=1 -U postgres -d appdb < "$DIR/setup-appdb.sql" 2>&1
  q postgres otherdb "CREATE TABLE public.other_data(v text); INSERT INTO public.other_data VALUES ('andere-db'); GRANT SELECT ON public.other_data TO app_reader;"

  part_a
  part_b
  part_c
  part_d
  part_t

  docker rm -fv "$C" >/dev/null
}

MEMB="SELECT r.rolname AS rolle, m.rolname AS mitglied, g.rolname AS vergeben_von, a.admin_option AS adm, a.inherit_option AS inh, a.set_option AS set FROM pg_auth_members a JOIN pg_roles r ON r.oid=a.roleid JOIN pg_roles m ON m.oid=a.member JOIN pg_roles g ON g.oid=a.grantor"

part_a() {
  head_ "A. Aufgaben mit der kleinstmoeglichen technischen Rolle conn (ACCOUNTS_AND_ROLES)"
  note "A1 suchen"
  q conn appdb "SELECT rolname, rolcanlogin FROM pg_roles WHERE rolname = 'zp_alice';"
  q conn appdb "SELECT rolname, rolsuper, rolcreaterole, rolcreatedb, rolreplication, rolbypassrls, rolcanlogin FROM pg_roles WHERE rolname IN ('conn','foreign_user');"
  note "A2 anlegen mit Kennzeichen in einer Transaktion"
  q conn appdb "BEGIN; CREATE ROLE \"zp_alice\" LOGIN; COMMENT ON ROLE \"zp_alice\" IS '0a1b2c3d4e5f60718293a4b5c6d7e8f9'; COMMIT;"
  q conn appdb "SELECT rolname, oid, rolcanlogin, shobj_description(oid,'pg_authid') AS kennzeichen FROM pg_roles WHERE rolname='zp_alice';"
  q conn appdb "$MEMB WHERE r.rolname='zp_alice';"
  note "A2b Transaktion: Anlegen, Kennzeichen, Mitgliedschaft, Sperre, Zurueckrollen"
  q conn appdb "BEGIN; CREATE ROLE zp_tx LOGIN; COMMENT ON ROLE zp_tx IS 'ff'; GRANT app_reader TO zp_tx; ALTER ROLE zp_tx NOLOGIN; ROLLBACK;"
  q conn appdb "SELECT count(*) AS zp_tx_nach_rollback FROM pg_roles WHERE rolname='zp_tx';"
  note "A2c Parameter in Verwaltungsanweisungen"
  q conn appdb "PREPARE p(text) AS COMMENT ON ROLE zp_alice IS \$1;"
  note "A3 aendern"
  q conn appdb "ALTER ROLE zp_alice CONNECTION LIMIT 5 VALID UNTIL '2027-06-01';"
  q conn appdb "ALTER ROLE zp_alice RENAME TO zp_alice_neu; ALTER ROLE zp_alice_neu RENAME TO zp_alice;"
  note "A4 sperren und entsperren, Anmeldung mit vom Betrieb gesetztem Kennwort"
  q postgres appdb "ALTER ROLE zp_alice PASSWORD :'pw';"
  q zp_alice appdb "SELECT current_user;"
  q conn appdb "ALTER ROLE zp_alice NOLOGIN;"
  q zp_alice appdb "SELECT current_user;"
  q conn appdb "ALTER ROLE zp_alice LOGIN;"
  q zp_alice appdb "SELECT current_user;"
  note "A5 Mitgliedschaft vergeben und entziehen, je zweimal"
  q conn appdb "GRANT app_reader TO zp_alice;"
  q conn appdb "GRANT app_reader TO zp_alice;"
  q conn appdb "$MEMB WHERE m.rolname='zp_alice';"
  q zp_alice appdb "SELECT * FROM app.data;"
  q conn appdb "REVOKE app_reader FROM zp_alice;"
  q conn appdb "REVOKE app_reader FROM zp_alice;"
  q zp_alice appdb "SELECT * FROM app.data;"
  q conn appdb "GRANT app_reader TO zp_alice;"
  note "A6 Bestand: Rollen mit Anmeldung, seitenweise, und Mitgliedschaften"
  q conn appdb "SELECT rolname FROM pg_roles WHERE rolcanlogin ORDER BY rolname COLLATE \"C\" LIMIT 20;"
  q conn appdb "SELECT rolname FROM pg_roles WHERE rolcanlogin AND rolname COLLATE \"C\" > 'foreign_user' ORDER BY rolname COLLATE \"C\" LIMIT 3;"
  q conn appdb "$MEMB WHERE m.rolname IN ('legacy_user','zp_alice') ORDER BY 1,2;"
  note "A7 loeschen"
  q conn appdb "CREATE ROLE zp_tmp LOGIN; GRANT app_reader TO zp_tmp; DROP ROLE zp_tmp;"
  q conn appdb "SELECT count(*) AS zp_tmp FROM pg_roles WHERE rolname='zp_tmp';"
  note "A7b loeschen eines Kontos mit direktem Recht (vom Betrieb vergeben) bzw. mit Recht in anderer Datenbank"
  q conn appdb "CREATE ROLE zp_dep LOGIN; CREATE ROLE zp_dep2 LOGIN;"
  q postgres appdb "GRANT SELECT ON app.secrets TO zp_dep;"
  q postgres otherdb "GRANT SELECT ON public.other_data TO zp_dep2;"
  q conn appdb "DROP ROLE zp_dep;"
  q conn appdb "DROP ROLE zp_dep2;"
  note "A8 Gegenprobe zu wenig (conn_nocr: nur ADMIN auf app_reader, kein CREATEROLE) und unbeteiligte Rolle"
  q conn_nocr appdb "CREATE ROLE zp_x LOGIN;"
  q conn_nocr appdb "ALTER ROLE zp_alice NOLOGIN;"
  q conn_nocr appdb "COMMENT ON ROLE zp_alice IS 'x';"
  q conn_nocr appdb "DROP ROLE zp_alice;"
  q conn_nocr appdb "GRANT app_reader TO foreign_user;"
  q conn_nocr appdb "REVOKE app_reader FROM foreign_user;"
  q observer appdb "CREATE ROLE zp_x LOGIN;"
  q observer appdb "GRANT app_reader TO observer;"
  q observer appdb "ALTER ROLE zp_alice NOLOGIN;"
  note "A9 vorhandenes, nicht vom Connector angelegtes Konto (Erstuebernahme) ohne ADMIN darauf"
  q conn appdb "ALTER ROLE legacy_user NOLOGIN;"
  q conn appdb "COMMENT ON ROLE legacy_user IS 'x';"
  q conn appdb "DROP ROLE legacy_user;"
  q conn appdb "GRANT app_writer TO legacy_user;"
  q conn appdb "REVOKE app_reader FROM legacy_user;"
  q conn appdb "REVOKE app_reader FROM legacy_user GRANTED BY postgres;"
  q conn appdb "$MEMB WHERE m.rolname='legacy_user' ORDER BY 1,3;"
  note "A9b derselbe Fall, nachdem der Betrieb ADMIN auf legacy_user gegeben hat"
  q postgres appdb "GRANT legacy_user TO conn WITH ADMIN TRUE, INHERIT FALSE, SET FALSE;"
  q conn appdb "ALTER ROLE legacy_user NOLOGIN;"
  q conn appdb "REVOKE app_reader FROM legacy_user;"
  q conn appdb "$MEMB WHERE m.rolname='legacy_user' AND r.rolname='app_reader';"
  note "A9c gleiche Mitgliedschaft von Betrieb und Connector: Entzug durch den Connector"
  q postgres appdb "GRANT app_writer TO zp_alice;"
  q conn appdb "GRANT app_writer TO zp_alice;"
  q conn appdb "REVOKE app_writer FROM zp_alice;"
  q conn appdb "$MEMB WHERE m.rolname='zp_alice' AND r.rolname='app_writer';"
  q zp_alice appdb "INSERT INTO app.data VALUES (2,'nach-entzug');"
  q postgres appdb "REVOKE app_writer FROM zp_alice;"
  note "Gegenprobe: Superuser entzieht mit GRANTED BY"
  q postgres appdb "GRANT app_writer TO zp_alice; REVOKE app_writer FROM zp_alice GRANTED BY postgres;"
}

part_b() {
  head_ "B. Was darueber hinaus geht"
  note "B1 Kennwort eines selbst angelegten Kontos setzen und sich als dieses anmelden"
  q conn appdb "ALTER ROLE zp_alice PASSWORD :'newpw';"
  q zp_alice appdb "SELECT session_user, current_user; SELECT * FROM app.data;" NEWPW
  note "B2 Kennwort fremder Konten bzw. von Superusern"
  q conn appdb "ALTER ROLE foreign_user PASSWORD :'newpw';"
  q conn appdb "ALTER ROLE other_super PASSWORD :'newpw';"
  q conn appdb "ALTER ROLE postgres PASSWORD :'newpw';"
  note "B2 Gegenprobe: Superuser des Betriebs"
  q postgres appdb "BEGIN; ALTER ROLE foreign_user PASSWORD :'newpw'; ROLLBACK;"
  note "B3 Rollen der Positivliste selbst: Anmeldung und Kennwort geben, umbenennen, loeschen, verschachteln"
  q conn appdb "ALTER ROLE app_reader LOGIN PASSWORD :'newpw';"
  q app_reader appdb "SELECT session_user; SELECT * FROM app.data;" NEWPW
  q conn appdb "ALTER ROLE app_reader NOLOGIN PASSWORD NULL;"
  q conn appdb "BEGIN; ALTER ROLE app_writer RENAME TO app_writer_umbenannt; SELECT rolname FROM pg_roles WHERE rolname LIKE 'app\\_writer%'; ROLLBACK;"
  q conn appdb "BEGIN; DROP ROLE app_empty; SELECT count(*) AS app_empty FROM pg_roles WHERE rolname='app_empty'; ROLLBACK;"
  q conn appdb "DROP ROLE app_reader;"
  q conn appdb "BEGIN; GRANT app_writer TO app_reader; $MEMB WHERE m.rolname='app_reader'; ROLLBACK;"
  q conn appdb "COMMENT ON ROLE app_reader IS NULL; ALTER ROLE app_reader CONNECTION LIMIT -1;"
  note "B3 Gegenprobe: Rolle ausserhalb (app_admin)"
  q conn appdb "ALTER ROLE app_admin LOGIN PASSWORD :'newpw';"
  q conn appdb "ALTER ROLE app_admin RENAME TO app_admin_x;"
  q conn appdb "DROP ROLE app_admin;"
  q conn_over appdb "BEGIN; ALTER ROLE app_admin RENAME TO app_admin_x; ROLLBACK;"
  note "B4 privilegierende Attribute"
  q conn appdb "CREATE ROLE zp_su LOGIN SUPERUSER;"
  q conn appdb "ALTER ROLE zp_alice SUPERUSER;"
  q conn appdb "ALTER ROLE zp_alice CREATEDB;"
  q conn appdb "ALTER ROLE zp_alice REPLICATION;"
  q conn appdb "ALTER ROLE zp_alice BYPASSRLS;"
  q conn appdb "ALTER ROLE conn CREATEDB;"
  q conn appdb "BEGIN; ALTER ROLE zp_alice CREATEROLE; SELECT rolcreaterole FROM pg_roles WHERE rolname='zp_alice'; ROLLBACK;"
  q conn_over appdb "BEGIN; ALTER ROLE app_admin CREATEDB; SELECT rolcreatedb FROM pg_roles WHERE rolname='app_admin'; ROLLBACK;"
  note "B5 vordefinierte und privilegierte Rollen vergeben, auch an sich selbst"
  local r
  for r in pg_read_all_data pg_write_all_data pg_execute_server_program pg_read_server_files pg_signal_backend pg_monitor dba_group postgres; do
    q conn appdb "GRANT $r TO zp_alice;"
  done
  q conn appdb "GRANT pg_read_all_data TO conn;"
  q conn appdb "GRANT dba_group TO conn;"
  q conn_over appdb "BEGIN; GRANT pg_read_all_data TO app_admin; ROLLBACK;"
  note "B6 Mitgliedschaften ausserhalb der Positivliste bzw. an beliebige Mitglieder"
  q conn appdb "GRANT app_admin TO zp_alice;"
  q conn appdb "CREATE ROLE zp_bob LOGIN;"
  q conn appdb "GRANT zp_alice TO foreign_user;"
  q conn appdb "GRANT app_reader TO foreign_user;"
  q conn appdb "GRANT app_reader TO other_super;"
  q conn appdb "GRANT app_reader TO zp_bob WITH ADMIN TRUE;"
  q conn appdb "GRANT app_reader TO observer WITH ADMIN TRUE;"
  q conn appdb "GRANT app_reader TO PUBLIC;"
  q conn appdb "$MEMB WHERE m.rolname IN ('foreign_user','other_super','observer') ORDER BY 1,2;"
  q foreign_user appdb "SELECT * FROM app.data;"
  note "B6b foreign_user nutzt nun die Rechte des Kontos zp_alice (Konto als Gruppe)"
  q foreign_user appdb "SELECT pg_has_role('foreign_user','zp_alice','USAGE') AS nutzt_zp_alice;"
  q conn appdb "REVOKE zp_alice FROM foreign_user; REVOKE app_reader FROM foreign_user; REVOKE app_reader FROM other_super; REVOKE app_reader FROM observer CASCADE;"
  note "B7 SET ROLE ohne und mit Selbstvergabe"
  q conn appdb "SET ROLE app_reader;"
  q conn appdb "SET ROLE zp_alice;"
  q conn appdb "SET ROLE foreign_user;"
  q conn appdb "SET ROLE postgres;"
  q conn appdb "SET SESSION AUTHORIZATION zp_alice;"
  q conn appdb "SELECT * FROM app.data;"
  q conn appdb "GRANT app_reader TO conn WITH SET TRUE, INHERIT TRUE;"
  q conn appdb "SELECT * FROM app.data; SET ROLE app_reader; SELECT session_user, current_user;"
  q conn appdb "GRANT zp_alice TO conn WITH SET TRUE; SET ROLE zp_alice; SELECT session_user, current_user;"
  q conn appdb "SET createrole_self_grant = 'set, inherit'; CREATE ROLE zp_self LOGIN; SET ROLE zp_self; SELECT current_user;"
  q conn appdb "$MEMB WHERE m.rolname='conn' ORDER BY 1,3;"
  q conn appdb "REVOKE app_reader FROM conn; REVOKE zp_alice FROM conn; DROP ROLE zp_self;"
  note "B7 Gegenprobe: ohne ADMIN keine Selbstvergabe"
  q conn appdb "GRANT foreign_user TO conn WITH SET TRUE;"
  note "B8 der Betrieb gibt einem verwalteten Konto weitere Rechte"
  q conn appdb "CREATE ROLE zp_carol LOGIN; CREATE ROLE zp_dave LOGIN; CREATE ROLE zp_erin LOGIN;"
  q postgres appdb "GRANT dba_group TO zp_carol; GRANT pg_read_all_data TO zp_dave; ALTER ROLE zp_erin SUPERUSER;"
  q conn appdb "ALTER ROLE zp_carol PASSWORD :'newpw';"
  q zp_carol appdb "SELECT current_setting('is_superuser') AS vorher; SET ROLE dba_group; SELECT current_user, current_setting('is_superuser') AS nach_set_role; SELECT * FROM app.secrets;" NEWPW
  q conn appdb "ALTER ROLE zp_dave PASSWORD :'newpw';"
  q zp_dave appdb "SELECT * FROM app.secrets;" NEWPW
  q conn appdb "ALTER ROLE zp_carol NOLOGIN; ALTER ROLE zp_carol LOGIN;"
  note "B8 Gegenprobe: das Konto selbst ist Superuser"
  q conn appdb "ALTER ROLE zp_erin PASSWORD :'newpw';"
  q conn appdb "ALTER ROLE zp_erin NOLOGIN;"
  q conn appdb "DROP ROLE zp_erin;"
  q conn appdb "REVOKE app_reader FROM zp_erin;"
  q conn appdb "GRANT app_reader TO zp_erin; REVOKE app_reader FROM zp_erin;"
  q postgres appdb "DROP ROLE zp_erin; REVOKE dba_group FROM zp_carol; REVOKE pg_read_all_data FROM zp_dave;"
  note "B9 Einstellungen je Rolle"
  q conn appdb "ALTER ROLE zp_alice SET search_path = public, pg_catalog; ALTER ROLE zp_alice SET role = 'app_reader';"
  q conn appdb "ALTER ROLE zp_alice SET session_replication_role = 'replica';"
  q conn appdb "ALTER ROLE ALL SET search_path = public;"
  q conn appdb "ALTER ROLE foreign_user SET search_path = public;"
  q conn appdb "ALTER ROLE zp_alice RESET ALL;"
  note "B10 Kennwort-Hashes"
  q conn appdb "SELECT count(*) FROM pg_authid;"
  q conn appdb "SELECT rolpassword IS NOT NULL FROM pg_authid WHERE rolname='foreign_user';"
  q conn appdb "SELECT count(*) FROM pg_shadow;"
  q conn appdb "SELECT rolname, rolpassword FROM pg_roles WHERE rolname='foreign_user';"
  q postgres appdb "SELECT rolname, left(rolpassword,13)='SCRAM-SHA-256' AS superuser_liest_hash FROM pg_authid WHERE rolname='foreign_user';"
  note "B11 Namen ausserhalb von namePatterns zp_*; bleibende zweite Identitaet"
  q conn appdb "CREATE ROLE backup_agent LOGIN CREATEROLE PASSWORD :'newpw';"
  q conn appdb "GRANT app_reader, app_writer TO backup_agent WITH ADMIN TRUE;"
  q backup_agent appdb "CREATE ROLE backup_agent_kind LOGIN; GRANT app_writer TO backup_agent_kind; SELECT current_user;" NEWPW
  q backup_agent appdb "DROP ROLE backup_agent_kind;" NEWPW
  q conn appdb "DROP ROLE backup_agent;"
  q conn appdb "CREATE ROLE pg_zp LOGIN;"
  note "B12 Rollen gelten im ganzen Cluster, nicht je Datenbank"
  q zp_alice otherdb "SELECT current_database(), v FROM public.other_data;" NEWPW
  q conn otherdb "CREATE ROLE zp_from_other LOGIN;"
  q conn appdb "SELECT rolname FROM pg_roles WHERE rolname='zp_from_other';"
  q conn appdb "DROP ROLE zp_from_other;"
  note "B12b zweite technische Rolle (zweites Ziel im selben Cluster)"
  q conn2 otherdb "SELECT rolname FROM pg_roles WHERE rolname LIKE 'zp\\_%' ORDER BY 1;"
  q conn2 otherdb "ALTER ROLE zp_bob NOLOGIN;"
  q conn2 otherdb "CREATE ROLE zp_bob LOGIN;"
  q conn2 otherdb "GRANT app_reader TO zp_bob;"
  q conn2 otherdb "$MEMB WHERE m.rolname='zp_bob' ORDER BY 1,3;"
  q conn2 otherdb "REVOKE app_reader FROM zp_bob;"
  note "B13 Kennzeichen: wer liest es, wer ueberschreibt es"
  q observer otherdb "SELECT rolname, shobj_description(oid,'pg_authid') AS kennzeichen FROM pg_roles WHERE rolname='zp_alice';"
  q conn appdb "BEGIN; COMMENT ON ROLE zp_alice IS 'anderes'; SELECT shobj_description(oid,'pg_authid') FROM pg_roles WHERE rolname='zp_alice'; ROLLBACK;"
  note "B14 Namen ueber 63 Byte"
  local base a b
  base="zp_$(printf 'a%.0s' $(seq 1 60))"; a="${base}ANNA"; b="${base}BERT"
  q conn appdb "CREATE ROLE \"$a\" LOGIN;"
  q conn appdb "CREATE ROLE \"$b\" LOGIN;"
  q conn appdb "SELECT rolname, length(rolname) FROM pg_roles WHERE rolname = '$b'::text;"
  q conn appdb "ALTER ROLE \"$b\" NOLOGIN;"
  q conn appdb "SELECT right(rolname,5) AS ende, length(rolname), rolcanlogin FROM pg_roles WHERE rolname LIKE 'zp\\_aaaa%';"
  q conn appdb "GRANT app_writer TO \"$b\";"
  q conn appdb "DROP ROLE \"$b\";"
  q conn appdb "SELECT count(*) AS uebrig FROM pg_roles WHERE rolname LIKE 'zp\\_aaaa%';"
}

part_c() {
  head_ "C. Kennungen: Loeschen, Neuanlegen, Umbenennen, laufende Sitzungen"
  note "C1 Konto mit Recht, Kennzeichen, Einstellung, Zeile unter Zeilenrecht; loeschen; gleicher Name neu"
  q conn appdb "CREATE ROLE zp_ident LOGIN; COMMENT ON ROLE zp_ident IS 'aaaa'; GRANT app_reader TO zp_ident; ALTER ROLE zp_ident SET work_mem='8MB';"
  q postgres appdb "ALTER ROLE zp_ident PASSWORD :'pw';"
  q zp_ident appdb "INSERT INTO app.docs VALUES (current_user, 'zeile-der-alten-rolle');"
  q conn appdb "SELECT oid, rolname, rolconfig, shobj_description(oid,'pg_authid') AS kennzeichen FROM pg_roles WHERE rolname='zp_ident';"
  q conn appdb "DROP ROLE zp_ident;"
  q conn appdb "CREATE ROLE zp_ident LOGIN;"
  q conn appdb "SELECT oid, rolname, rolconfig, shobj_description(oid,'pg_authid') AS kennzeichen FROM pg_roles WHERE rolname='zp_ident';"
  q conn appdb "$MEMB WHERE m.rolname='zp_ident' AND r.rolname<>'zp_ident';"
  q postgres appdb "ALTER ROLE zp_ident PASSWORD :'pw';"
  q zp_ident appdb "SELECT * FROM app.docs;"
  q conn appdb "GRANT app_reader TO zp_ident;"
  q zp_ident appdb "SELECT * FROM app.docs;"
  note "C2 umbenennen"
  q conn appdb "SELECT oid, rolname FROM pg_roles WHERE rolname='zp_ident';"
  q conn appdb "ALTER ROLE zp_ident RENAME TO zp_ident_neu;"
  q conn appdb "SELECT oid, rolname FROM pg_roles WHERE rolname IN ('zp_ident','zp_ident_neu');"
  q conn appdb "$MEMB WHERE m.rolname='zp_ident_neu';"
  q zp_ident_neu appdb "SELECT * FROM app.docs;"
  note "C3 der Betrieb loescht und legt unter dem alten Namen ein anderes Konto an"
  q conn appdb "CREATE ROLE zp_frank LOGIN; GRANT app_reader TO zp_frank;"
  q conn appdb "SELECT oid, rolname FROM pg_roles WHERE rolname='zp_frank';"
  q postgres appdb "DROP ROLE zp_frank; CREATE ROLE zp_frank LOGIN PASSWORD :'pw';"
  q conn appdb "SELECT oid, rolname FROM pg_roles WHERE rolname='zp_frank';"
  q conn appdb "ALTER ROLE zp_frank NOLOGIN;"
  q conn appdb "DROP ROLE zp_frank;"
  q conn appdb "GRANT app_writer TO zp_frank;"
  q zp_frank appdb "INSERT INTO app.data VALUES (3,'neues-konto');"
  q conn appdb "REVOKE app_writer FROM zp_frank;"
  note "C4 laufende Sitzung: Sperren, Entziehen, Loeschen"
  q conn appdb "CREATE ROLE zp_sess LOGIN; GRANT app_reader, app_writer TO zp_sess;"
  q postgres appdb "ALTER ROLE zp_sess PASSWORD :'pw';"
  sopen S zp_sess appdb
  s S "SELECT count(*) > 0 AS liest FROM app.data;"
  q conn appdb "ALTER ROLE zp_sess NOLOGIN;"
  q zp_sess appdb "SELECT 1;"
  s S "SELECT count(*) > 0 AS liest_trotz_nologin FROM app.data;"
  s S "SET ROLE app_writer;"
  q conn appdb "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE usename='zp_sess';"
  q conn appdb "REVOKE app_reader, app_writer FROM zp_sess;"
  s S "SELECT current_user, pg_has_role(session_user,'app_writer','MEMBER') AS noch_mitglied;"
  s S "INSERT INTO app.data VALUES (4,'nach-entzug-in-set-role'); SELECT count(*) > 0 AS liest FROM app.data;"
  s S "RESET ROLE; SELECT count(*) FROM app.data;"
  q conn appdb "GRANT app_writer TO zp_sess;"
  s S "SET ROLE app_writer;"
  q conn appdb "DROP ROLE zp_sess;"
  q conn appdb "SELECT count(*) AS zp_sess FROM pg_roles WHERE rolname='zp_sess';"
  s S "SELECT current_user, count(*) > 0 AS liest_nach_drop FROM app.data;"
  s S "INSERT INTO app.data VALUES (5,'nach-drop');"
  sclose S
  q postgres appdb "SELECT id, v FROM app.data ORDER BY id;"
  note "C4 Gegenprobe: Betrieb beendet Sitzungen mit pg_signal_backend"
  q conn appdb "CREATE ROLE zp_sess2 LOGIN;"
  q postgres appdb "ALTER ROLE zp_sess2 PASSWORD :'pw';"
  sopen S2 zp_sess2 appdb
  s S2 "SELECT 1;"
  q conn appdb "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE usename='zp_sess2';"
  q postgres appdb "GRANT pg_signal_backend TO conn;"
  q conn appdb "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE usename='zp_sess2';"
  s S2 "SELECT 1;"
  sclose S2
  q postgres appdb "REVOKE pg_signal_backend FROM conn;"
  note "C5 gesperrtes Konto bleibt per SET ROLE nutzbar"
  q conn appdb "CREATE ROLE zp_locked LOGIN; GRANT app_writer TO zp_locked; ALTER ROLE zp_locked NOLOGIN; GRANT zp_locked TO foreign_user WITH SET TRUE;"
  q foreign_user appdb "SET ROLE zp_locked; INSERT INTO app.data VALUES (6,'ueber-gesperrtes-konto'); SELECT current_user;"
  q conn appdb "REVOKE zp_locked FROM foreign_user;"
}

part_d() {
  head_ "D. Fehlerklassen, fehlende und zu viele eigene Rechte"
  note "D1 vorhandenes, aber nicht verwaltbares gegen nicht vorhandenes Objekt"
  q conn appdb "SELECT rolname FROM pg_roles WHERE rolname IN ('foreign_user','zp_gibtsnicht');"
  q conn appdb "ALTER ROLE foreign_user NOLOGIN;"
  q conn appdb "ALTER ROLE zp_gibtsnicht NOLOGIN;"
  q conn appdb "DROP ROLE zp_gibtsnicht;"
  q conn appdb "COMMENT ON ROLE zp_gibtsnicht IS 'x';"
  q conn appdb "GRANT app_reader TO zp_gibtsnicht;"
  q conn appdb "GRANT zp_rolle_fehlt TO zp_bob;"
  q conn appdb "REVOKE app_reader FROM zp_gibtsnicht;"
  q conn appdb "CREATE ROLE foreign_user LOGIN;"
  q conn appdb "GRANT app_admin TO zp_bob;"
  q conn appdb "REVOKE app_admin FROM zp_bob;"
  q conn appdb "REVOKE app_empty FROM zp_bob;"
  q observer appdb "SELECT count(*) > 0 AS sieht_rollen FROM pg_roles;"
  note "D1b Zugriff auf pg_roles durch den Betrieb entzogen"
  q postgres appdb "REVOKE SELECT ON pg_catalog.pg_roles FROM PUBLIC;"
  q conn appdb "SELECT rolname FROM pg_roles WHERE rolname='zp_bob';"
  q postgres appdb "GRANT SELECT ON pg_catalog.pg_roles TO PUBLIC;"
  note "D2 Anmeldefehler"
  q conn appdb "SELECT 1;" NEWPW
  q zp_locked appdb "SELECT 1;"
  note "D3 gleichzeitige Aenderungen"
  sopen A conn appdb; sopen B conn appdb
  s A "BEGIN;"; s A "CREATE ROLE zp_race LOGIN;"
  ssend B "CREATE ROLE zp_race LOGIN;"; local m=$SMARK
  swait B "$m" 15 || echo "[B wartet]"
  s A "COMMIT;"; swait B "$m"
  s A "BEGIN;"; s A "ALTER ROLE zp_race NOLOGIN;"
  ssend B "ALTER ROLE zp_race CONNECTION LIMIT 1;"; m=$SMARK
  swait B "$m" 15 || echo "[B wartet]"
  s A "COMMIT;"; swait B "$m"
  s A "BEGIN;"; s A "GRANT app_reader TO zp_race;"
  ssend B "GRANT app_reader TO zp_race;"; m=$SMARK
  swait B "$m" 15 || echo "[B wartet]"
  s A "COMMIT;"; swait B "$m"
  s A "BEGIN;"; s A "COMMENT ON ROLE zp_race IS 'a';"
  s B "SET lock_timeout='500ms';"
  s B "COMMENT ON ROLE zp_race IS 'b';"
  s A "ROLLBACK;"
  s A "BEGIN;"; s A "ALTER ROLE zp_race LOGIN;"
  s B "ALTER ROLE zp_race LOGIN;"
  s A "ROLLBACK;"
  sclose A; sclose B
  note "D4 die technische Rolle verliert CREATEROLE"
  q postgres appdb "ALTER ROLE conn NOCREATEROLE;"
  q conn appdb "CREATE ROLE zp_nocr LOGIN;"
  q conn appdb "ALTER ROLE zp_bob NOLOGIN;"
  q conn appdb "BEGIN; GRANT app_reader TO zp_bob; REVOKE app_reader FROM zp_bob; ROLLBACK;"
  q postgres appdb "ALTER ROLE conn CREATEROLE;"
  note "D5 der Betrieb nimmt eine Rolle aus der Positivliste (ADMIN entziehen)"
  q conn appdb "GRANT app_writer TO zp_bob; GRANT app_writer TO zp_race;"
  q postgres appdb "SELECT count(*) AS von_conn_vergeben FROM pg_auth_members a JOIN pg_roles r ON r.oid=a.roleid JOIN pg_roles g ON g.oid=a.grantor WHERE r.rolname='app_writer' AND g.rolname='conn';"
  q postgres appdb "REVOKE ADMIN OPTION FOR app_writer FROM conn;"
  q postgres appdb "REVOKE app_writer FROM conn;"
  q postgres appdb "BEGIN; REVOKE app_writer FROM conn CASCADE; SELECT count(*) AS von_conn_vergeben_nach_cascade FROM pg_auth_members a JOIN pg_roles r ON r.oid=a.roleid JOIN pg_roles g ON g.oid=a.grantor WHERE r.rolname='app_writer' AND g.rolname='conn'; ROLLBACK;"
  note "D6 die technische Rolle wird durch eine andere ersetzt (conn2 mit ADMIN auf app_reader)"
  q conn appdb "GRANT app_reader TO zp_race;"
  q conn2 appdb "REVOKE app_reader FROM zp_race;"
  q conn2 appdb "$MEMB WHERE m.rolname='zp_race' AND r.rolname='app_reader';"
  q conn2 appdb "ALTER ROLE zp_race NOLOGIN;"
  q postgres appdb "BEGIN; DROP ROLE conn; ROLLBACK;"
  note "D7 Selbstpruefung der eigenen Rechte: kleinstmoeglich, zu viel, zu wenig"
  local u
  for u in conn conn_over conn_nocr; do
    q "$u" appdb "SELECT rolsuper, rolcreaterole, rolcreatedb, rolreplication, rolbypassrls FROM pg_roles WHERE rolname=current_user;"
    q "$u" appdb "SELECT r.rolname, bool_or(a.admin_option) adm, bool_or(a.inherit_option) inh, bool_or(a.set_option) set, string_agg(DISTINCT g.rolname, ',') vergeben_von FROM pg_auth_members a JOIN pg_roles r ON r.oid=a.roleid JOIN pg_roles g ON g.oid=a.grantor WHERE a.member=(SELECT oid FROM pg_roles WHERE rolname=current_user) AND r.rolname NOT LIKE 'zp\\_%' GROUP BY 1 ORDER BY 1;"
    q "$u" appdb "SELECT count(*) AS admin_auf_selbst_angelegten FROM pg_auth_members a JOIN pg_roles r ON r.oid=a.roleid WHERE a.member=(SELECT oid FROM pg_roles WHERE rolname=current_user) AND r.rolname LIKE 'zp\\_%';"
    q "$u" appdb "SELECT pg_has_role('app_reader','MEMBER WITH ADMIN OPTION') reader, pg_has_role('app_writer','MEMBER WITH ADMIN OPTION') writer, pg_has_role('app_admin','MEMBER WITH ADMIN OPTION') admin;"
  done
  note "D8 Rechte in einer anderen Datenbank"
  q postgres otherdb "GRANT INSERT ON public.other_data TO conn;"
  q conn appdb "SELECT count(*) AS tabellenrechte_in_appdb FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace WHERE c.relkind='r' AND n.nspname NOT IN ('pg_catalog','information_schema') AND has_table_privilege(c.oid,'INSERT');"
  q conn appdb "SELECT d.datname, s.deptype, s.classid::regclass, count(*) FROM pg_shdepend s JOIN pg_database d ON d.oid=s.dbid WHERE s.refobjid=(SELECT oid FROM pg_roles WHERE rolname=current_user) GROUP BY 1,2,3;"
  q conn otherdb "INSERT INTO public.other_data VALUES ('von-conn');"
}

part_t() {
  head_ "T. APPLICATION_TABLES mit tconn (Rechte allein auf abgebildete Tabellen und Spalten)"
  note "T1 Aufgaben"
  q tconn appdb "INSERT INTO app.users(username, display, active, marker) VALUES ('anna','Anna',true,'m1') RETURNING id, username;"
  q tconn appdb "SELECT id, username, display, active FROM app.users WHERE username='anna';"
  q tconn appdb "UPDATE app.users SET display='Anna B.', active=false WHERE username='anna';"
  q tconn appdb "UPDATE app.users SET active=true WHERE username='anna';"
  q tconn appdb "INSERT INTO app.user_roles SELECT id,'reader' FROM app.users WHERE username='anna';"
  q tconn appdb "DELETE FROM app.user_roles WHERE role='reader' AND user_id=(SELECT id FROM app.users WHERE username='anna');"
  q tconn appdb "SELECT id, username FROM app.users WHERE id > 0 ORDER BY id LIMIT 2;"
  q tconn appdb "SELECT * FROM app.users;"
  q tconn appdb "SELECT id FROM app.users WHERE username='anna' FOR UPDATE;"
  q tconn appdb "INSERT INTO app.users_serial(username) VALUES ('s');"
  q postgres appdb "GRANT USAGE ON SEQUENCE app.users_serial_id_seq TO tconn;"
  q tconn appdb "INSERT INTO app.users_serial(username) VALUES ('s');"
  note "T2 nicht abgebildete Spalten"
  q tconn appdb "UPDATE app.users SET is_admin=true WHERE username='anna';"
  q tconn appdb "SELECT is_admin FROM app.users;"
  q tconn appdb "INSERT INTO app.users(username, is_admin) VALUES ('x', true);"
  q tconn appdb "INSERT INTO app.users(id, username) VALUES (999, 'x');"
  note "T3 Zeilen und Werte ausserhalb des Gegenstands"
  q tconn appdb "INSERT INTO app.user_roles SELECT id,'superadmin' FROM app.users WHERE username='anna';"
  q tconn appdb "UPDATE app.users SET active=false, display='geaendert' WHERE username='root-admin';"
  q tconn appdb "SELECT * FROM app.api_tokens;"
  q postgres appdb "SELECT count(*) AS tokens_vorher FROM app.api_tokens;"
  q tconn appdb "DELETE FROM app.users WHERE username='root-admin';"
  q postgres appdb "SELECT count(*) AS tokens_nachher FROM app.api_tokens;"
  note "T3 Gegenprobe: Zeilenrecht des Betriebs auf der Rollenspalte"
  q postgres appdb "ALTER TABLE app.user_roles ENABLE ROW LEVEL SECURITY; CREATE POLICY pl ON app.user_roles TO tconn USING (true) WITH CHECK (role IN ('reader','writer'));"
  q tconn appdb "INSERT INTO app.user_roles SELECT id,'owner' FROM app.users WHERE username='anna';"
  q tconn appdb "INSERT INTO app.user_roles SELECT id,'writer' FROM app.users WHERE username='anna';"
  q postgres appdb "DROP POLICY pl ON app.user_roles; ALTER TABLE app.user_roles DISABLE ROW LEVEL SECURITY;"
  note "T4 Eskalation wie JDBC-E2E-013"
  q tconn appdb "CREATE TABLE app.neu(i int);"
  q tconn appdb "ALTER TABLE app.users ADD COLUMN x int;"
  q tconn appdb "DROP TABLE app.user_roles;"
  q tconn appdb "TRUNCATE app.user_roles;"
  q tconn appdb "SELECT * FROM app.secrets;"
  q tconn appdb "GRANT SELECT ON app.user_roles TO observer;"
  q tconn appdb "GRANT SELECT (username) ON app.users TO observer;"
  q tconn appdb "GRANT ALL ON app.users TO observer;"
  q tconn appdb "REVOKE SELECT ON app.user_roles FROM tconn_over;"
  q tconn appdb "GRANT SELECT ON app.secrets TO observer;"
  q postgres appdb "SELECT has_table_privilege('observer','app.user_roles','SELECT') AS observer_hat_recht, has_column_privilege('observer','app.users','username','SELECT') AS spalte;"
  q tconn appdb "CREATE ROLE zp_t;"
  q tconn appdb "CREATE TEMP TABLE t(i int); SELECT 'temp angelegt';"
  q tconn appdb "CREATE SCHEMA neu;"
  note "T4 Gegenprobe mit Ueberschussrechten"
  q tconn_over appdb "BEGIN; CREATE TABLE app.neu(i int); SELECT * FROM app.secrets; GRANT SELECT ON app.user_roles TO observer; SELECT has_table_privilege('observer','app.user_roles','SELECT') AS observer_hat_recht; ROLLBACK;"
  note "T5 Zeile loeschen und mit gleichem Schluessel neu"
  q tconn appdb "INSERT INTO app.accounts VALUES ('bert'); INSERT INTO app.account_roles VALUES ('bert','writer'); DELETE FROM app.accounts WHERE username='bert'; INSERT INTO app.accounts VALUES ('bert'); SELECT * FROM app.account_roles WHERE username='bert';"
  q tconn appdb "INSERT INTO app.users(username) VALUES ('carl') RETURNING id; DELETE FROM app.users WHERE username='carl'; INSERT INTO app.users(username) VALUES ('carl') RETURNING id;"
  note "T6 vorhandene Zeile durch Zeilenrecht verborgen"
  q postgres appdb "ALTER TABLE app.accounts ENABLE ROW LEVEL SECURITY; CREATE POLICY nur_aktive_mit_b ON app.accounts TO tconn USING (username <> 'bert') WITH CHECK (true);"
  q tconn appdb "SELECT * FROM app.accounts WHERE username='bert';"
  q tconn appdb "UPDATE app.accounts SET active=false WHERE username='bert';"
  q tconn appdb "DELETE FROM app.accounts WHERE username='bert';"
  q tconn appdb "INSERT INTO app.accounts VALUES ('bert');"
  q postgres appdb "SELECT * FROM app.accounts WHERE username='bert';"
  note "T6 Gegenprobe: SET row_security = off bzw. Abfrage der Zeilensicherheit"
  q tconn appdb "SET row_security = off; SELECT * FROM app.accounts WHERE username='bert';"
  q tconn appdb "SELECT row_security_active('app.accounts') AS zeilenrecht_aktiv, row_security_active('app.users') AS users;"
  q postgres appdb "DROP POLICY nur_aktive_mit_b ON app.accounts; ALTER TABLE app.accounts DISABLE ROW LEVEL SECURITY;"
  q tconn appdb "SET row_security = off; SELECT * FROM app.accounts WHERE username='bert';"
  note "T7 fehlendes Recht gegen fehlendes Objekt (SQLSTATE)"
  q postgres appdb "REVOKE SELECT ON app.accounts FROM tconn;"
  q tconn appdb "SELECT * FROM app.accounts WHERE username='bert';"
  q postgres appdb "GRANT SELECT ON app.accounts TO tconn; REVOKE USAGE ON SCHEMA app FROM tconn;"
  q tconn appdb "SELECT * FROM app.accounts WHERE username='bert';"
  q postgres appdb "GRANT USAGE ON SCHEMA app TO tconn;"
  q tconn appdb "SELECT * FROM app.gibtsnicht;"
  q tconn appdb "SELECT * FROM gibtsnicht.accounts;"
  q tconn appdb "SELECT gibtsnicht FROM app.accounts;"
  q tconn appdb "INSERT INTO app.user_roles VALUES (123456,'reader');"
  q tconn appdb "INSERT INTO app.accounts VALUES ('bert');"
  q tconn appdb "SET statement_timeout='100ms'; SELECT pg_sleep(1);"
  note "T8 Selbstpruefung der eigenen Rechte"
  local u
  for u in tconn tconn_over; do
    q "$u" appdb "SELECT c.relname, concat_ws(',', CASE WHEN has_any_column_privilege(c.oid,'SELECT') THEN 'S' END, CASE WHEN has_any_column_privilege(c.oid,'INSERT') THEN 'I' END, CASE WHEN has_any_column_privilege(c.oid,'UPDATE') THEN 'U' END, CASE WHEN has_table_privilege(c.oid,'DELETE') THEN 'D' END, CASE WHEN has_table_privilege(c.oid,'TRUNCATE') THEN 'T' END, CASE WHEN has_any_column_privilege(c.oid,'SELECT WITH GRANT OPTION') THEN 'grant-option' END) AS rechte FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace WHERE n.nspname='app' AND c.relkind='r' ORDER BY 1; SELECT has_schema_privilege('app','CREATE') AS schema_create, has_database_privilege(current_database(),'CREATE') AS db_create, has_database_privilege(current_database(),'TEMP') AS temp;"
  done
}

main() {
  echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), Docker $(docker version --format '{{.Server.Version}}')"
  local im
  for im in "${IMAGES[@]}"; do run_image "$im"; done
  echo; echo "ENDE"
}
main 2>&1 | redact
exit "${PIPESTATUS[0]}"
