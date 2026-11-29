#!/usr/bin/env bash
# Startet Vault im Dev-Modus als Wegwerf-Container, laesst probe.py laufen und raeumt auf.
# Braucht Docker, curl, openssl und python3. Root-Token, Kennwoerter und JWT-Schluessel entstehen im Lauf.
set -euo pipefail

image='hashicorp/vault:2.2.2@sha256:dfa48c2fa2b0099ccb47681ec5c4804bf5aec9d6879ecfee07ad4b92a5427ad6'
here="$(cd "$(dirname "$0")" && pwd)"
name="zp-vault2-$$"
keys="$(mktemp -d "$here/keys.XXXXXX")"
trap 'docker rm -f -v "$name" >/dev/null 2>&1 || true; rm -rf "$keys"' EXIT
openssl genrsa -out "$keys/jwt.key" 3072 2>/dev/null
openssl rsa -in "$keys/jwt.key" -pubout -out "$keys/jwt.pub" 2>/dev/null
VAULT_ROOT="$(openssl rand -hex 24)" USER_PASSWORD="$(openssl rand -hex 24)"
export VAULT_ROOT USER_PASSWORD KEYS="$keys"

docker run -d --name "$name" -p 127.0.0.1::8200 -e VAULT_DEV_ROOT_TOKEN_ID="$VAULT_ROOT" \
	-e VAULT_DEV_LISTEN_ADDRESS=0.0.0.0:8200 "$image" >/dev/null
port="$(docker port "$name" 8200/tcp | head -n1 | sed 's/.*://')"
export API="http://127.0.0.1:$port"
for _ in $(seq 1 60); do
	curl -fsS -o /dev/null "$API/v1/sys/health" 2>/dev/null && break
	sleep 1
done
curl -fsS -o /dev/null "$API/v1/sys/health"

echo "Image: $image"
python3 -I -u "$here/probe.py"
