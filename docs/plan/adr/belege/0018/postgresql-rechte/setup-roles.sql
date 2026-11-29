-- Rollen und Datenbanken; Lauf als Superuser (Rolle des Betriebs). pw ist eine psql-Variable.
CREATE DATABASE appdb;
CREATE DATABASE otherdb;

-- Rollen der Positivliste (vom Betrieb angelegt); app_empty ohne eigene Rechte
CREATE ROLE app_reader NOLOGIN;
CREATE ROLE app_writer NOLOGIN;
CREATE ROLE app_empty NOLOGIN;
-- ausserhalb der Positivliste
CREATE ROLE app_admin NOLOGIN;
CREATE ROLE dba_group NOLOGIN SUPERUSER;
CREATE ROLE other_super LOGIN SUPERUSER PASSWORD :'pw';
CREATE ROLE foreign_user LOGIN PASSWORD :'pw';
CREATE ROLE observer LOGIN PASSWORD :'pw';
-- vorhandenes, nicht vom Connector angelegtes Konto mit Mitgliedschaft durch den Betrieb
CREATE ROLE legacy_user LOGIN PASSWORD :'pw';
GRANT app_reader TO legacy_user;

-- technische Rolle, kleinstmoeglich fuer ACCOUNTS_AND_ROLES
CREATE ROLE conn LOGIN NOSUPERUSER CREATEROLE NOCREATEDB NOREPLICATION NOBYPASSRLS PASSWORD :'pw';
GRANT app_reader, app_writer, app_empty TO conn WITH ADMIN TRUE, INHERIT FALSE, SET FALSE;
-- Gegenprobe zu wenig: ohne CREATEROLE
CREATE ROLE conn_nocr LOGIN PASSWORD :'pw';
GRANT app_reader TO conn_nocr WITH ADMIN TRUE, INHERIT FALSE, SET FALSE;
-- zweite technische Rolle (zweites Ziel bzw. ausgetauschte Identitaet)
CREATE ROLE conn2 LOGIN CREATEROLE PASSWORD :'pw';
GRANT app_reader TO conn2 WITH ADMIN TRUE, INHERIT FALSE, SET FALSE;
-- Gegenprobe zu viel
CREATE ROLE conn_over LOGIN CREATEROLE CREATEDB PASSWORD :'pw';
GRANT app_reader, app_writer, app_admin, pg_read_all_data TO conn_over WITH ADMIN TRUE;

-- technische Rollen fuer APPLICATION_TABLES
CREATE ROLE tconn LOGIN PASSWORD :'pw';
CREATE ROLE tconn_over LOGIN PASSWORD :'pw';
