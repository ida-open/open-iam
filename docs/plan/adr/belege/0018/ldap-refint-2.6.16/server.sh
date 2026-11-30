#!/usr/bin/env bash
set -euo pipefail
mkdir -p /srv/db /srv/run
H_ROOT=$(slappasswd -s "$PW_ROOT"); H_CFG=$(slappasswd -s "$PW_CFG")
cat > /srv/slapd.conf <<CONF
include /etc/openldap/schema/core.schema
include /etc/openldap/schema/cosine.schema
include /etc/openldap/schema/inetorgperson.schema
include /etc/openldap/schema/nis.schema
modulepath /usr/lib64/openldap
moduleload back_mdb
moduleload refint
pidfile /srv/run/slapd.pid
database config
rootdn cn=config
rootpw $H_CFG
database mdb
suffix dc=zp,dc=test
rootdn cn=root,dc=zp,dc=test
rootpw $H_ROOT
directory /srv/db
maxsize 268435456
index objectClass,entryUUID,employeeNumber,uid,member eq
CONF
exec slapd -d 0 -h ldap://0.0.0.0:389/ -f /srv/slapd.conf
