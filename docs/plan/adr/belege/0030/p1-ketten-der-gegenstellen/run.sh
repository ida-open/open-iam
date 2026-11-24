#!/bin/sh
# Probe P1 zu ADR-0030: Schlüssel und Signaturverfahren der Zertifikatsketten fremder Endpunkte (Momentaufnahme).
# Netz erforderlich; je Endpunkt zwei Handshakes: ohne Einschränkung und mit Einschränkung auf ECDSA.
set -u
cd "$(dirname "$0")"
OPENSSL=alpine/openssl@sha256:9698e7956c08e713265da24c4587205beba3eaa6af2b319d73575d30a6ff033e
echo "# $(date -u +%Y-%m-%d)"
docker run --rm "$OPENSSL" version
for host in iam.amazonaws.com identitystore.eu-central-1.amazonaws.com graph.microsoft.com login.microsoftonline.com \
            admin.googleapis.com; do
  for mode in "ohne Einschränkung" "nur ECDSA"; do
    echo
    echo "== $host: $mode"
    if [ "$mode" = "nur ECDSA" ]; then SIG="-sigalgs ECDSA+SHA256:ECDSA+SHA384"; else SIG=""; fi
    # shellcheck disable=SC2086
    out=$(docker run --rm "$OPENSSL" s_client -connect "$host:443" -servername "$host" -showcerts $SIG </dev/null 2>&1)
    if echo "$out" | grep -q "error:\|no peer certificate available\|alert"; then echo "Handshake: gescheitert"; else echo "Handshake: zustande gekommen"; fi
    echo "$out" | grep -E "Peer signature type|Verify return code|no peer certificate available|alert|error:" | sed 's/^ *//' | head -6
    echo "$out" | grep -E "^ *[0-9] s:|^ *a:PKEY" | sed 's/^ *//'
  done
done
