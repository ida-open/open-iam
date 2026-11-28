#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker, schreibt nur ausgabe.txt, räumt Container, Netz und Konfiguration ab.
# Passwörter entstehen je Lauf und werden nicht gespeichert.
set -u
cd "$(dirname "$0")"
IMG=nats@sha256:4b83414183aa5fb87cd164962c47eaffd214e84668dc4fa4f1d4c44a3e765ee8
BOX=natsio/nats-box@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f
P=adr-probe-nats
pw() { head -c 18 /dev/urandom | od -An -tx1 | tr -d ' \n'; }
APW=p$(pw); UPW=p$(pw); WPW=p$(pw); SPW=p$(pw)
CFG=$(mktemp -d); chmod 755 "$CFG"
cleanup() { docker rm -f $P-n1 $P-n2 $P-n3 $P-box >/dev/null 2>&1; docker network rm $P >/dev/null 2>&1; }
cleanup; trap 'cleanup; rm -rf "$CFG"' EXIT
docker network create $P >/dev/null
for n in 1 2 3; do
cat > "$CFG/n$n.conf" <<C
server_name: n$n
port: 4222
http_port: 8222
jetstream { store_dir: /data }
cluster { name: probe, port: 6222, routes: [nats://$P-n1:6222, nats://$P-n2:6222, nats://$P-n3:6222] }
accounts {
  APP { jetstream: enabled, users: [
    { user: admin, password: "$APW" }
    { user: adapter, password: "$UPW", permissions: { publish: ["ereignisse.>", "\$JS.API.STREAM.INFO.EREIGNISSE"], subscribe: ["_INBOX.>"] } }
    { user: schreiber, password: "$WPW", permissions: { publish: ["ereignisse.>"], subscribe: ["_INBOX.>"] } }
  ] }
  SYS { users: [ { user: sys, password: "$SPW" } ] }
}
system_account: SYS
C
chmod 644 "$CFG/n$n.conf"
docker run -d --name $P-n$n --hostname $P-n$n --network $P -v "$CFG/n$n.conf:/nats.conf:ro" $IMG -c /nats.conf >/dev/null
done
URLS=nats://$P-n1:4222,nats://$P-n2:4222,nats://$P-n3:4222
docker run -d --name $P-box --network $P $BOX sleep 900 >/dev/null
nc_() { local u=$1 p=$2; shift 2; docker exec $P-box timeout 30 nats --server $URLS --user $u --password $p --timeout 5s "$@" 2>&1 | head -n 30; }
adm() { nc_ admin $APW "$@"; }; usr() { nc_ adapter $UPW "$@"; }; wr() { nc_ schreiber $WPW "$@"; }
for i in $(seq 1 40); do adm account info 2>/dev/null | grep -q 'Streams' && break; sleep 2; done; sleep 5
felder() { grep -oE '"(num_replicas|storage|retention|discard|persist_mode|allow_direct|leader|sync_interval|sync_always)": ?("[^"]*"|[a-z0-9]+)' | tr '\n' ' '; echo; }
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), Server $IMG ($(docker run --rm $IMG --version)), Client $BOX"
echo; echo "== A  Stream über die API nur mit Name und Subjects angelegt"
adm req '$JS.API.STREAM.CREATE.VORGABE' '{"name":"VORGABE","subjects":["vorgabe.>"]}' --raw | felder
echo; echo "== B  Stream EREIGNISSE: 3 Kopien, Datei"
adm req '$JS.API.STREAM.CREATE.EREIGNISSE' '{"name":"EREIGNISSE","subjects":["ereignisse.>"],"num_replicas":3,"storage":"file"}' --raw | felder
echo "-- 3 Kopien mit persist_mode async:"
adm req '$JS.API.STREAM.CREATE.ASYNC' '{"name":"ASYNC","subjects":["async.>"],"num_replicas":3,"storage":"file","persist_mode":"async"}' --raw
echo "-- 1 Kopie mit persist_mode async:"
adm req '$JS.API.STREAM.CREATE.ASYNC1' '{"name":"ASYNC1","subjects":["async1.>"],"num_replicas":1,"storage":"file","persist_mode":"async"}' --raw | grep -oE '"persist_mode": ?"[a-z]+"|"error":.{0,200}'
sleep 3
echo; echo "== C  Benutzer schreiber ohne Leserecht auf den Stream"
echo "-- info:"; wr req '$JS.API.STREAM.INFO.EREIGNISSE' '' --raw
echo; echo "== D  Benutzer adapter mit Veröffentlichungsrecht auf \$JS.API.STREAM.INFO.EREIGNISSE"
usr req '$JS.API.STREAM.INFO.EREIGNISSE' '' --raw | tee /tmp/$P.info | felder
echo "-- Replikate laut Antwort:"; grep -oE '"replicas": ?\[[^]]*\]' /tmp/$P.info | head -c 300; echo
echo "-- Vorkommen von 'sync' in der Antwort: $(grep -c sync /tmp/$P.info)"; rm -f /tmp/$P.info
echo; echo "== E  Ist sync_interval für einen Client sichtbar?"
echo "-- adapter, \$SYS.REQ.SERVER.PING.VARZ:"; usr req '$SYS.REQ.SERVER.PING.VARZ' '' --raw
echo "-- admin (Anwendungskonto), \$SYS.REQ.SERVER.PING.VARZ:"; adm req '$SYS.REQ.SERVER.PING.VARZ' '' --raw
echo "-- Systemkonto, \$SYS.REQ.SERVER.PING.VARZ, sync-Felder der ersten Antwort:"; docker exec $P-box timeout 30 nats --server $URLS --user sys --password $SPW --timeout 5s req '$SYS.REQ.SERVER.PING.VARZ' '' --raw 2>&1 | grep -oE '"sync_[a-z]+": ?[a-z0-9]+' | head -3 || echo "(kein sync-Feld)"
echo "-- admin, \$JS.API.INFO, Vorkommen von 'sync': $(adm req '$JS.API.INFO' '' --raw | grep -c sync)"
echo "-- Überwachungsport /varz (nicht Teil des Client-Protokolls):"
docker exec $P-box wget -qO- http://$P-n1:8222/varz | grep -E '"sync_[a-z]+"' || echo "(kein sync-Feld)"
echo "-- Überwachungsport /jsz?config=true:"
docker exec $P-box wget -qO- "http://$P-n1:8222/jsz?config=true" | grep -E '"sync_[a-z]+"' || echo "(kein sync-Feld)"
echo; echo "== F  Versand als adapter, Antwort des Streams"
usr req ereignisse.a nachricht-1 --raw
L=$(adm req '$JS.API.STREAM.INFO.EREIGNISSE' '' --raw | grep -oE '"leader": ?"n[0-9]"' | grep -oE 'n[0-9]')
echo; echo "== G  führenden Knoten $L hart beenden, danach lesen"
docker kill $P-$L >/dev/null; sleep 12
adm req '$JS.API.STREAM.INFO.EREIGNISSE' '' --raw | felder
adm stream get EREIGNISSE 1 | grep -E 'Item|Subject|nachricht'
echo; echo "== H  zweiter Knoten beendet: Versand ohne Mehrheit"
O=; for n in n1 n2 n3; do [ $n != $L ] && [ -z "$O" ] && O=$n; done
docker kill $P-$O >/dev/null; sleep 12
echo "-- zweiter beendet: $O"; usr req ereignisse.a nachricht-2 --raw
} > ausgabe.txt
