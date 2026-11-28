#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker, schreibt nur ausgabe.txt, räumt Container, Netz und Zwischendateien ab.
# Je Knoten ein Beiwagen mit strace: ohne Netz, nur im Prozessraum des Test-Servers, mit SYS_PTRACE.
# Der Cluster läuft ohne Anmeldung und nur im eigenen Netz.
set -u
cd "$(dirname "$0")"
IMG=nats@sha256:558394a23dd3c36f2d3a64b51865fd09908010e80a542cea5e75c2af543ed62a
BOX=natsio/nats-box@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f
P=adr-probe-fsync
MARKE=marke-4711-nutzlast
STRACE=nicolaka/netshoot@sha256:7c6d613e96cbd29bc74f2d1d35035eeb2ec5e7b1cfbbc3277bd697bc3db7b40a
TMP=$(mktemp -d); chmod 755 "$TMP"
cleanup() { docker rm -f $P-s1 $P-s2 $P-s3 $P-n1 $P-n2 $P-n3 $P-box >/dev/null 2>&1; docker network rm $P >/dev/null 2>&1; }
cleanup; trap 'cleanup; rm -rf "$TMP"' EXIT

lauf() { # $1 Name, $2 zusätzliche jetstream-Zeile
  cleanup; docker network create $P >/dev/null
  for n in 1 2 3; do
    printf 'server_name: n%s\nport: 4222\nhttp_port: 8222\njetstream {\n  store_dir: /data\n  %s\n}\ncluster { name: probe, port: 6222, routes: [nats://%s-n1:6222, nats://%s-n2:6222, nats://%s-n3:6222] }\n' \
      $n "$2" $P $P $P > "$TMP/n$n.conf"; chmod 644 "$TMP/n$n.conf"
    docker run -d --name $P-n$n --hostname $P-n$n --network $P -v "$TMP/n$n.conf:/nats.conf:ro" --entrypoint nats-server $IMG -c /nats.conf >/dev/null
  done
  docker run -d --name $P-box --network $P $BOX sleep 600 >/dev/null
  N() { docker exec $P-box timeout 30 nats --server nats://$P-n1:4222,nats://$P-n2:4222,nats://$P-n3:4222 --timeout 5s "$@" 2>&1; }
  sleep 8
  N req '$JS.API.STREAM.CREATE.EREIGNISSE' '{"name":"EREIGNISSE","subjects":["ereignisse.>"],"num_replicas":3,"storage":"file"}' --raw >/dev/null
  sleep 5
  for n in 1 2 3; do
    docker run -d --name $P-s$n --network none --pid=container:$P-n$n --cap-add SYS_PTRACE -v "$TMP:/out" --entrypoint strace \
      $STRACE -f -p 1 -tt -y -s 400 -e trace=write,pwrite64,writev,fsync,fdatasync -o /out/$1-n$n.strace >/dev/null
  done
  sleep 3
  echo; echo "== Lauf $1 (jetstream: ${2:-ohne Angabe})"
  echo "-- /varz von n1:"; docker exec $P-box wget -qO- http://$P-n1:8222/varz | grep -E '"sync_[a-z]+"'
  echo "-- führender Knoten des Streams: $(N req '$JS.API.STREAM.INFO.EREIGNISSE' '' --raw | grep -oE '"leader": ?"n[0-9]"' | grep -oE 'n[0-9]')"
  echo "-- Antwort an den Absender: $(N req ereignisse.a $MARKE --raw | tr -d '\n')"
  sleep 3
  for n in 1 2 3; do docker stop -t 5 $P-s$n >/dev/null 2>&1; done
  echo "-- Zeitfolge über alle Knoten bis zum PubAck:"
  for n in 1 2 3; do sed "s/^/n$n /" "$TMP/$1-n$n.strace"; done | sort -s -k3,3 | awk -v marke=$MARKE -f auswerten.awk | head -n 40
}
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), Server $IMG ($(docker run --rm --entrypoint nats-server $IMG --version)), Client $BOX"
lauf vorgabe ""
lauf always "sync_interval: always"
} > ausgabe.txt
