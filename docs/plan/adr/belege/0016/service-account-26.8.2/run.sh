#!/usr/bin/env bash
# Startet Keycloak als Wegwerf-Container, laesst probe.py laufen und raeumt auf. Braucht Docker, curl und python3.
set -euo pipefail

image='quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3'
here="$(cd "$(dirname "$0")" && pwd)"
name="kc-service-account-probe-$$"
KC_ADMIN_PASSWORD="$(python3 -I -c 'import secrets; print(secrets.token_urlsafe(24))')"
export KC_ADMIN_PASSWORD
trap 'docker rm -f "$name" >/dev/null 2>&1 || true' EXIT

docker run -d --name "$name" -p 127.0.0.1::8080 \
	-e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD="$KC_ADMIN_PASSWORD" \
	"$image" start-dev >/dev/null
port="$(docker port "$name" 8080/tcp | head -n1 | sed 's/.*://')"
export KC_BASE="http://127.0.0.1:$port"

for _ in $(seq 1 90); do
	curl -fsS -o /dev/null "$KC_BASE/realms/master" 2>/dev/null && break
	sleep 2
done
curl -fsS -o /dev/null "$KC_BASE/realms/master"

echo "Image: $image"
python3 -I "$here/probe.py"
