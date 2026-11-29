#!/usr/bin/env bash
# Wegwerf-Probe gegen Samba 4 AD DC. Ausgabe: run.out neben diesem Skript.
# Nutzt allein ein fertiges Image per Digest; es wird nichts gebaut.
set -euo pipefail
D=$(cd "$(dirname "$0")" && pwd)
IMG='diegogslomp/samba-ad-dc@sha256:9683e0d12957fbe90b2bf31fe2fb06c44caf58d355f6d74944531ee89e4a9bad'   # Tag 4.25.1
NET=zp-ad-net
SRV=zp-ad-dc
cleanup() {
  docker rm -f -v "$SRV" >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
}
trap cleanup EXIT
cleanup
docker network create --internal "$NET" >/dev/null
pw() { printf 'Aa1-%s' "$(od -An -N14 -tx1 /dev/urandom | tr -d ' \n')"; }
export PW_ADMIN=$(pw) PW_SVC=$(pw) PW_EXC=$(pw) PW_USER=$(pw) PW_NEW=$(pw)
ENVS=(-e PW_ADMIN -e PW_SVC -e PW_EXC -e PW_USER -e PW_NEW)
{
  echo "Image: $IMG (diegogslomp/samba-ad-dc:4.25.1, Drittanbieter-Image, AlmaLinux 9.8, Samba aus Quellen)"
  docker run -d --name "$SRV" --hostname dc1.zp.test --network "$NET" "${ENVS[@]}" \
    -v "$D/server.sh:/server.sh:ro" -v "$D/probe.py:/probe.py:ro" "$IMG" bash /server.sh >/dev/null
  for _ in $(seq 150); do
    if docker exec "$SRV" test -f /srv/ready 2>/dev/null; then break; fi
    if [ "$(docker inspect -f '{{.State.Running}}' "$SRV")" != true ]; then docker logs "$SRV" 2>&1 | tail -30; exit 1; fi
    sleep 1
  done
  docker exec "$SRV" python3 -I /probe.py
} 2>&1 | tee "$D/run.out"
