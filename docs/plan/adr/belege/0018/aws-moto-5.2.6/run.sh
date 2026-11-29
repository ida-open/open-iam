#!/usr/bin/env bash
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
MOTO='motoserver/moto:5.2.6@sha256:344e076f31ad1f5ff1ec4492f741e7d42911d1c7a1ef9b1590f56c340b968513'
NET=zp-aws-net
cleanup() {
  docker rm -f zp-aws-moto zp-aws-client >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
}
trap cleanup EXIT
cleanup
docker network create --internal "$NET" >/dev/null
rand() { head -c 20 /dev/urandom | od -An -tx1 | tr -d ' \n'; }
# Dummy-Werte nur fuer die Nachbildung, je Lauf neu; das Netz ist --internal
export DUMMY_AK="zpdummy$(rand | head -c 12)" DUMMY_SK="$(rand)"
echo "# Image (Server und Client): $MOTO"
docker run -d --name zp-aws-moto --network "$NET" "$MOTO" >/dev/null
docker run --rm --name zp-aws-client --network "$NET" -v "$here/probe.py:/probe/probe.py:ro" \
  -e DUMMY_AK -e DUMMY_SK -e AWS_EC2_METADATA_DISABLED=true --entrypoint python "$MOTO" -I /probe/probe.py http://zp-aws-moto:5000
echo "# Server-Log moto: Ausnahmen, gezaehlt"
docker logs zp-aws-moto 2>&1 | grep -E '^[A-Za-z]+(Error|Exception):' | sort | uniq -c | cut -c1-200
