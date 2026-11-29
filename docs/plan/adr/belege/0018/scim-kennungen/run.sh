#!/usr/bin/env bash
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
SCIM2='ghcr.io/python-scim/scim2-server:0.8.7@sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f'
I2='independentid/i2scim-universal:0.10.7@sha256:4e64a85970ce57024cfa6d4508e7ae7f7e6340c51935d0e1146292321d094c6c'
SIGN='motoserver/moto:5.2.6@sha256:344e076f31ad1f5ff1ec4492f741e7d42911d1c7a1ef9b1590f56c340b968513'
NET=zp-scim-net
keys=$here/keys.tmp
cleanup() {
  docker rm -f zp-scim-scim2 zp-scim-i2 zp-scim-client >/dev/null 2>&1 || true
  docker network rm "$NET" >/dev/null 2>&1 || true
  rm -rf "$keys"
}
trap cleanup EXIT
cleanup
docker network create --internal "$NET" >/dev/null
rand() { head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n'; }
export TOKEN=$(rand) ROOT_PW=$(rand)
mkdir -p "$keys/pub" "$keys/priv"
# Wegwerf-Schluesselpaar je Lauf, nur fuer Tokens an i2scim
docker run --rm --network none --name zp-scim-client --user "$(id -u):$(id -g)" -v "$keys:/k" --entrypoint python "$SIGN" -I -c '
from cryptography.hazmat.primitives import serialization as s
from cryptography.hazmat.primitives.asymmetric import rsa
k = rsa.generate_private_key(public_exponent=65537, key_size=3072)
open("/k/priv/private.pem","wb").write(k.private_bytes(s.Encoding.PEM, s.PrivateFormat.PKCS8, s.NoEncryption()))
open("/k/pub/public.pem","wb").write(k.public_key().public_bytes(s.Encoding.PEM, s.PublicFormat.SubjectPublicKeyInfo))'
chmod 755 "$keys" "$keys/pub"; chmod 644 "$keys/pub/public.pem"
echo "# Client-Image: $SIGN (nur Python und cryptography)"
echo "# Images: $SCIM2 ; $I2"
echo "# scim2-server --help (Optionen)"
docker run --rm --network none --name zp-scim-client "$SCIM2" --help
docker run -d --name zp-scim-scim2 --network "$NET" -v "$here/cfg:/cfg:ro" "$SCIM2" \
  --port 8080 --bearer-token "$TOKEN" --service-provider-config /cfg/spc.json >/dev/null
start_i2() {
  docker rm -f zp-scim-i2 >/dev/null 2>&1 || true
  docker run -d --name zp-scim-i2 --network "$NET" -v "$here/cfg:/cfg:ro" \
  -v "$keys/pub:/jwt:ro" -e SCIM_SECURITY_ROOT_PASSWORD="$ROOT_PW" -e SCIM_SECURITY_ACIS=/cfg/acis.json \
  -e MP_JWT_VERIFY_PUBLICKEY_LOCATION=/jwt/public.pem "$I2" >/dev/null
}
start_i2
client() {
  docker run --rm --name zp-scim-client --network "$NET" --user "$(id -u):$(id -g)" -v "$here/probe.py:/probe/probe.py:ro" \
    -v "$keys/priv:/keys:ro" -e TOKEN -e ROOT_PW --entrypoint python "$SIGN" -I /probe/probe.py "$@"
}
client scim2 http://zp-scim-scim2:8080 || echo "# scim2 probe exit $?"
client i2 http://zp-scim-i2:8080 || echo "# i2 probe exit $?"
for role in conn narrow fewattr norole; do
  echo "# i2scim frisch gestartet fuer Rolle $role"
  start_i2
  client "i2-$role" http://zp-scim-i2:8080 || echo "# i2-$role probe exit $?"
done
echo "# i2scim Log: Zeilen zu ACI"
docker logs zp-scim-i2 2>&1 | grep -iE 'aci|ERROR|Exception' | head -12 | cut -c1-200 || true
