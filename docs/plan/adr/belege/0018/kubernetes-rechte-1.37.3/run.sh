#!/usr/bin/env bash
# Startet etcd und kube-apiserver als Wegwerf-Container, laesst probe.py laufen und raeumt auf.
# Braucht Docker, openssl, curl und python3. Schluessel, Zertifikate und Tokens entstehen im Lauf.
set -euo pipefail

apiserver='registry.k8s.io/kube-apiserver:v1.37.3@sha256:1a00343a748fe98faed757d719c4836465dfc63c96a6d3d07f2fc20397971773'
etcd='registry.k8s.io/etcd:3.7.0-0@sha256:6ecefbe2510c4a30573a62a4d6dd175acf881ca67003fcd91849a16df7a724d5'
here="$(cd "$(dirname "$0")" && pwd)"
name="zp-k8s-$$"
pki="$(mktemp -d "$here/pki.XXXXXX")"
trap 'docker rm -f -v "$name-api" "$name-etcd" >/dev/null 2>&1 || true; docker network rm "$name" >/dev/null 2>&1 || true; rm -rf "$pki"' EXIT

cd "$pki"
openssl req -x509 -newkey rsa:3072 -nodes -days 1 -subj '/CN=probe-ca' -addext 'keyUsage=critical,keyCertSign,cRLSign' -keyout ca.key -out ca.crt 2>/dev/null
issue() { # <datei> <subject> <erweiterung>
	openssl req -newkey rsa:3072 -nodes -subj "$2" -keyout "$1.key" -out "$1.csr" 2>/dev/null
	openssl x509 -req -in "$1.csr" -CA ca.crt -CAkey ca.key -CAcreateserial -days 1 \
		-extfile <(printf '%s\nauthorityKeyIdentifier=keyid\n' "$3") -out "$1.crt" 2>/dev/null
}
issue server '/CN=apiserver' 'subjectAltName=IP:127.0.0.1,DNS:localhost'
issue sacert '/CN=system:serviceaccount:app:app-sa' 'extendedKeyUsage=clientAuth'
openssl genrsa -out sa.key 3072 2>/dev/null
openssl rsa -in sa.key -pubout -out sa.pub 2>/dev/null
random() { openssl rand -hex 24; }
ADMIN_TOKEN="$(random)" TOKEN_FAKE_SA="$(random)" TOKEN_UPPER="$(random)" TOKEN_ANY="$(random)"
export ADMIN_TOKEN TOKEN_FAKE_SA TOKEN_UPPER TOKEN_ANY
{
	printf '%s,admin,uid-admin,"system:masters"\n' "$ADMIN_TOKEN"
	printf '%s,system:serviceaccount:app:app-sa,uid-fake\n' "$TOKEN_FAKE_SA"
	printf '%s,System:serviceaccount:app:victim,uid-upper\n' "$TOKEN_UPPER"
	printf '%s,irgendwer,uid-any\n' "$TOKEN_ANY"
} >tokens.csv

docker network create "$name" >/dev/null
docker run -d --name "$name-etcd" --network "$name" --network-alias etcd "$etcd" \
	etcd --listen-client-urls=http://0.0.0.0:2379 --advertise-client-urls=http://etcd:2379 >/dev/null
docker run -d --name "$name-api" --network "$name" -p 127.0.0.1::6443 -v "$pki:/pki:ro" "$apiserver" \
	kube-apiserver --etcd-servers=http://etcd:2379 --secure-port=6443 --authorization-mode=RBAC \
	--client-ca-file=/pki/ca.crt --token-auth-file=/pki/tokens.csv \
	--tls-cert-file=/pki/server.crt --tls-private-key-file=/pki/server.key \
	--service-account-issuer=https://kubernetes.default.svc \
	--service-account-key-file=/pki/sa.pub --service-account-signing-key-file=/pki/sa.key >/dev/null
port="$(docker port "$name-api" 6443/tcp | head -n1 | sed 's/.*://')"
export API="https://127.0.0.1:$port" PKI="$pki"

for _ in $(seq 1 90); do
	curl -fsS --cacert ca.crt -H "Authorization: Bearer $ADMIN_TOKEN" "$API/readyz" >/dev/null 2>&1 && break
	sleep 2
done
curl -fsS --cacert ca.crt -H "Authorization: Bearer $ADMIN_TOKEN" "$API/readyz" >/dev/null

echo "Images: $apiserver ; $etcd"
python3 -I "$here/probe.py"
