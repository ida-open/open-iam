#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker und beim ersten Lauf Netz (Maven Central, nur für fetch.sh), schreibt nur ausgabe.txt.
# Die Bibliotheken kommen mit fetch.sh in ein Wegwerfverzeichnis und werden gegen jars.sha256 geprüft.
# Kennwörter entstehen je Lauf und werden nicht gespeichert.
set -u
cd "$(dirname "$0")"
HERE=$PWD
IMG=nats@sha256:4b83414183aa5fb87cd164962c47eaffd214e84668dc4fa4f1d4c44a3e765ee8
BOX=natsio/nats-box@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f
JDK=eclipse-temurin@sha256:c861c938f5ca89b5f2c22ac53d1dc270a1b029bace4fbccb6aa7966d569656d0
P=slice007-natsc
pw() { head -c 18 /dev/urandom | od -An -tx1 | tr -d ' \n'; }
APW=p$(pw); UPW=p$(pw)
D=$(mktemp -d); CFG=$D/cfg; LIB=$D/lib; mkdir -p "$CFG" "$LIB"; chmod 755 "$D" "$CFG" "$LIB"
URLS=nats://$P-n1:4222,nats://$P-n2:4222,nats://$P-n3:4222
cleanup() {
  docker rm -f $P-n1 $P-n2 $P-n3 $P-box >/dev/null 2>&1; docker network rm $P >/dev/null 2>&1
  docker run --rm -v "$D":/d $BOX sh -c 'rm -rf /d/n*' >/dev/null 2>&1; rm -rf "$D"
}
trap cleanup EXIT
./fetch.sh "$LIB" >&2 || { echo "Bibliotheken nicht verfügbar" > ausgabe.txt; exit 1; }
docker network create $P >/dev/null
PUBS='"ev.a", "$JS.API.STREAM.INFO.EV", "$JS.API.CONSUMER.CREATE.EV.C1.ev.a", "$JS.API.CONSUMER.INFO.EV.C1", "$JS.API.CONSUMER.MSG.NEXT.EV.C1", "$JS.ACK.EV.C1.>"'
for n in 1 2 3; do
cat > "$CFG/n$n.conf" <<C
server_name: n$n
port: 4222
jetstream { store_dir: /data }
cluster { name: probe, port: 6222, routes: [nats://$P-n1:6222, nats://$P-n2:6222, nats://$P-n3:6222] }
accounts {
  APP { jetstream: enabled, users: [
    { user: admin, password: "$APW" }
    { user: adapter, password: "$UPW", permissions: { publish: [$PUBS], subscribe: ["_INBOX.adapter.>"] } }
    { user: zwei, password: "$UPW", permissions: { publish: [$PUBS], subscribe: ["_INBOX.zwei.>"] } }
    { user: schreiber, password: "$UPW", permissions: { publish: ["ev.a"], subscribe: ["_INBOX.schreiber.>"] } }
    { user: leser, password: "$UPW", permissions: { publish: ["\$JS.API.STREAM.INFO.EV"], subscribe: ["_INBOX.leser.>"] } }
  ] }
}
no_sys_acc: true
C
chmod 644 "$CFG/n$n.conf"
done
start() { if docker inspect $P-n$1 >/dev/null 2>&1; then docker start $P-n$1 >/dev/null
  else mkdir -p "$D/n$1"; docker run -d --name $P-n$1 --hostname $P-n$1 --network $P -v "$D/n$1":/data \
    -v "$CFG/n$1.conf":/nats.conf:ro $IMG -c /nats.conf >/dev/null; fi; }
docker run -d --name $P-box --network $P $BOX sleep 3000 >/dev/null
for n in 1 2 3; do start $n; done
jq_() { docker exec -i $P-box jq "$@"; }
nc_() { docker exec $P-box timeout 40 nats --server $URLS --user admin --password $APW --timeout 4s "$@" 2>&1; }
java_() { # $1 Nutzer, $2 Präfix, danach Modus und Argumente
  local u=$1 p=$2; shift 2
  docker run --rm --network $P -v "$HERE":/p:ro -v "$LIB":/jars:ro -e SERVERS=$URLS -e NUTZER=$u -e KENNWORT=$([ $u = admin ] && echo $APW || echo $UPW) \
    -e PRAEFIX=$p $JDK timeout 300 java -cp '/jars/*' /p/Probe.java "$@" 2>&1; }
leader() { local i l; for i in $(seq 1 40); do l=$(nc_ stream info EV --json | jq_ -r '.cluster.leader // empty' 2>/dev/null); [ -n "$l" ] && { echo "$l"; return; }; sleep 1; done; echo keiner; }
for i in $(seq 1 40); do nc_ account info 2>/dev/null | grep -q Streams && break; sleep 2; done; sleep 6
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), Server $IMG ($(docker run --rm $IMG --version)), Client jnats 2.27.0 (jars.sha256), JDK $JDK"
echo; echo "== A  Stream mit drei Kopien"
nc_ req '$JS.API.STREAM.CREATE.EV' '{"name":"EV","subjects":["ev.>"],"num_replicas":3,"storage":"file","retention":"limits","discard":"new"}' --raw \
  | jq_ -c '{stream: .config.name, kopien: .config.num_replicas, fehler: .error}'
leader >/dev/null; sleep 3
echo; echo "== B  Rechte nach SPEC-431 Nr. 6 mit eigenem Antwortpräfix (Nutzer adapter, Präfix _INBOX.adapter.)"
java_ adapter _INBOX.adapter. rechte
echo; echo "== C  zweite Dienstidentität (Präfix _INBOX.zwei.) abonniert das Präfix der ersten"
java_ zwei _INBOX.zwei. fremdes-praefix
echo; echo "== D  Zuordnung einer Verletzung der Berechtigung beim Lesen des Streams"
echo "-- Nutzer schreiber: Recht auf \$JS.API.STREAM.INFO.EV fehlt"
java_ schreiber _INBOX.schreiber. zuordnung
echo "-- Nutzer leser: Recht zum Lesen vorhanden, aber Antwortpräfix des Clients (_INBOX.anders.) nicht abonnierbar"
java_ leser _INBOX.anders. zuordnung
echo; echo "== E  Zurückweisen mit Frist, unbegrenzte Zustellungen, Höchstzahl unbestätigter Nachrichten"
java_ admin "" nak
echo; echo "== F  Antworten, solange JetStream nicht bereit ist"
echo "-- alle Knoten laufen"; java_ admin "" bereit
echo "-- zwei Knoten hart beendet (keine Mehrheit)"
L=$(leader); O=; for n in n1 n2 n3; do [ $n != $L ] && O="$O ${n#n}"; done
for n in $O; do docker kill $P-n$n >/dev/null; done; sleep 2
echo "führend war $L; es läuft allein $L"
URLS_ALT=nats://$P-$L:4222
SAVE=$URLS; URLS=$URLS_ALT
java_ admin "" bereit
echo "-- beide Knoten starten wieder, Aufrufe im Abstand von 3 s"
URLS=$SAVE
for n in $O; do docker start $P-n$n >/dev/null; done
for i in 1 2 3 4; do echo "-- Aufruf $i nach dem Start (Abstand etwa 3 s)"; java_ admin "" bereit | head -12; sleep 1; done
sleep 10
echo; echo "== G  Verlust eines Knotens samt Datenträger bei laufender Zustellung"
nc_ stream purge EV -f >/dev/null; nc_ consumer rm EV F1 -f >/dev/null 2>&1
L=$(leader); echo "führend: $L"
( java_ admin "" fluss 80 > $D/fluss.txt ) &
sleep 12
echo "-- $L samt Datenträger entfernt (docker rm -f, Verzeichnis gelöscht)"
docker rm -f $P-$L >/dev/null; docker run --rm -v "$D":/d $BOX sh -c "rm -rf /d/$L"
wait; cat $D/fluss.txt | grep -vE 'empfangen bis'
echo "-- Zustand des Streams nach dem Lauf:"
nc_ stream info EV --json | jq_ -c '{fuehrung: .cluster.leader, nachrichten: .state.messages, kopien: [.cluster.replicas[]? | {name, current, offline}]}'
echo "-- Consumer F1:"; nc_ consumer info EV F1 --json | jq_ -c '{zugestellt: .delivered.stream_seq, bestaetigt: .ack_floor.stream_seq, unbestaetigt: .num_ack_pending, offen: .num_pending, fuehrung: .cluster.leader}'
echo "-- Knoten ${L} mit leerem Datenträger startet unter demselben Namen:"
start ${L#n}; sleep 25
nc_ stream info EV --json | jq_ -c '{fuehrung: .cluster.leader, kopien: [.cluster.replicas[]? | {name, current, offline, lag}]}'
} > ausgabe.txt 2>&1
