#!/usr/bin/env bash
# Wegwerf-Probe: refint beim Loeschen des einzigen Mitglieds, OpenLDAP. Ausgabe: run.out neben diesem Skript.
set -euo pipefail
D=$(cd "$(dirname "$0")" && pwd)
BASE_IMAGE='fedora@sha256:a7d72ba2745b100a3351087472e5ee7b2450af7cf331e7673007e3817612839c'   # Fedora 45
PKG='openldap-servers-2.6.16-1.fc45 openldap-clients-2.6.16-1.fc45 python3-ldap3-2.9.1-18.fc45'
IMG=zp-ldapref-img
NET=zp-ldapref-net
SRV=zp-ldapref-srv
cleanup() {
  docker rm -f "$SRV" zp-ldapref-probe >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
}
trap cleanup EXIT
cleanup
printf 'FROM %s\nRUN dnf -q -y install %s >/dev/null\n' "$BASE_IMAGE" "$PKG" | docker build -q -t "$IMG" - >/dev/null
docker network create --internal "$NET" >/dev/null
pw() { od -An -N18 -tx1 /dev/urandom | tr -d ' \n'; }
export PW_ROOT=$(pw) PW_CFG=$(pw) PW_SVC=$(pw) PW_EXC=$(pw) PW_USER=$(pw) PW_NEW=$(pw)
ENVS=(-e PW_ROOT -e PW_CFG -e PW_SVC -e PW_EXC -e PW_USER -e PW_NEW)
{
  echo "Basis-Image: $BASE_IMAGE"
  echo "Pakete: $PKG"
  docker run -d --name "$SRV" --network "$NET" --ulimit nofile=1024:1024 "${ENVS[@]}" -v "$D/server.sh:/server.sh:ro" "$IMG" bash /server.sh >/dev/null
  docker run --rm --name zp-ldapref-probe --network "$NET" "${ENVS[@]}" -e SRV="$SRV" -v "$D/probe.py:/probe.py:ro" "$IMG" python3 -I /probe.py
} 2>&1 | tee "$D/run.out"
