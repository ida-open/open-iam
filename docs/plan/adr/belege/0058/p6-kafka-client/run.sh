#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker und beim ersten Lauf Netz (Maven Central, nur für fetch.sh), schreibt nur ausgabe.txt.
# Die Bibliotheken kommen mit fetch.sh in ein Wegwerfverzeichnis und werden gegen jars.sha256 geprüft.
# Kennwörter entstehen je Lauf und werden nicht gespeichert.
set -u
cd "$(dirname "$0")"
HERE=$PWD
IMG=apache/kafka@sha256:77e3df9054047a88b520d0cc46e16696d3b22022e1d580aeccd2632df6532837
JDK=eclipse-temurin@sha256:c861c938f5ca89b5f2c22ac53d1dc270a1b029bace4fbccb6aa7966d569656d0
P=slice007-kafka
K=/opt/kafka/bin
pw() { head -c 18 /dev/urandom | od -An -tx1 | tr -d ' \n'; }
APW=p$(pw); UPW=p$(pw)
LIB=$(mktemp -d); chmod 755 "$LIB"
BOOT=$P-b1:9092,$P-b2:9092,$P-b3:9092
cleanup() { docker rm -f $P-c $P-b1 $P-b2 $P-b3 >/dev/null 2>&1; docker network rm $P >/dev/null 2>&1; rm -rf "$LIB"; }
trap cleanup EXIT
./fetch.sh "$LIB" >&2 || { echo "Bibliotheken nicht verfügbar" > ausgabe.txt; exit 1; }
JAAS="org.apache.kafka.common.security.plain.PlainLoginModule required username=\"admin\" password=\"$APW\" user_admin=\"$APW\""
for u in adapter u1 u2 u3 u4 u5; do JAAS="$JAAS user_$u=\"$UPW\""; done; JAAS="$JAAS;"
common=(--network $P -e CLUSTER_ID=5L6g3nShT-eMCtK--X86sw
  -e KAFKA_CONTROLLER_QUORUM_VOTERS=1@$P-c:9093 -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER
  -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,INTERNAL:PLAINTEXT,CLIENT:SASL_PLAINTEXT
  -e KAFKA_AUTHORIZER_CLASS_NAME=org.apache.kafka.metadata.authorizer.StandardAuthorizer
  -e "KAFKA_SUPER_USERS=User:admin;User:ANONYMOUS")
broker() { docker run -d --name $P-b$1 --hostname $P-b$1 "${common[@]}" -e KAFKA_NODE_ID=$(($1+1)) -e KAFKA_PROCESS_ROLES=broker \
    -e KAFKA_LISTENERS=INTERNAL://:19092,CLIENT://:9092 \
    -e KAFKA_ADVERTISED_LISTENERS=INTERNAL://$P-b$1:19092,CLIENT://$P-b$1:9092 \
    -e KAFKA_INTER_BROKER_LISTENER_NAME=INTERNAL -e KAFKA_SASL_ENABLED_MECHANISMS=PLAIN \
    -e "KAFKA_LISTENER_NAME_CLIENT_PLAIN_SASL_JAAS_CONFIG=$JAAS" \
    -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=3 $IMG >/dev/null; }
at() { docker exec -i $1 timeout 40 $K/$2 --bootstrap-server $1:9092 "${@:3}" 2>&1; }
cut_() { grep -vE '^\s*at ' | sed -E 's/(password=)"[^"]*"/\1"***"/g' | head -n "${1:-20}"; }
fresh() {
  docker rm -f $P-c $P-b1 $P-b2 $P-b3 >/dev/null 2>&1; docker network rm $P >/dev/null 2>&1; docker network create $P >/dev/null
  docker run -d --name $P-c --hostname $P-c "${common[@]}" -e KAFKA_NODE_ID=1 -e KAFKA_PROCESS_ROLES=controller \
    -e KAFKA_LISTENERS=CONTROLLER://:9093 $IMG >/dev/null
  for n in 1 2 3; do broker $n; done
  for n in 1 2 3; do docker exec -i $P-b$n sh -c "cat > /tmp/admin.properties" <<PR
security.protocol=SASL_PLAINTEXT
sasl.mechanism=PLAIN
sasl.jaas.config=org.apache.kafka.common.security.plain.PlainLoginModule required username="admin" password="$APW";
PR
  done
  for i in $(seq 1 60); do at $P-b1 kafka-broker-api-versions.sh --command-config /tmp/admin.properties | grep -c "$P-b" | grep -qx 3 && break; sleep 2; done
  adm kafka-topics.sh --create --topic ereignisse --partitions 1 --replication-factor 3 --config min.insync.replicas=2 --config unclean.leader.election.enable=false | cut_ 2
  adm kafka-topics.sh --create --topic fremd --partitions 1 --replication-factor 3 | cut_ 2
}
adm() { at $P-b1 "$1" --command-config /tmp/admin.properties "${@:2}"; }
acl() { adm kafka-acls.sh --add --allow-principal User:$1 "${@:2}" >/dev/null 2>&1; }
java_() { # $1 Nutzer, $2 Gruppe, danach Modus und Argumente
  local u=$1 g=$2; shift 2
  docker run --rm --network $P -v "$HERE":/p:ro -v "$LIB":/jars:ro -e BOOTSTRAP=$BOOT -e NUTZER=$u -e GRUPPE=$g \
    -e KENNWORT=$([ $u = admin ] && echo $APW || echo $UPW) $JDK timeout 280 java -cp '/jars/*' /p/Probe.java "$@" 2>&1; }
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), Image $IMG, Kafka $(docker run --rm $IMG $K/kafka-topics.sh --version), Client kafka-clients 4.3.1 (jars.sha256), JDK $JDK"
fresh; sleep 5

echo; echo "== A  Lesen der Werte nach SPEC-430 Nr. 7 mit den Rechten nach Nr. 5 (Nutzer adapter)"
acl adapter --operation Write --operation Describe --operation DescribeConfigs --topic ereignisse; sleep 3
echo "-- Topic ereignisse (Rechte Write, Describe, DescribeConfigs):"; java_ adapter G1 werte ereignisse
echo "-- Topic fremd (keine Rechte):"; java_ adapter G1 werte fremd
echo "-- Topic nirgends (nicht vorhanden):"; java_ adapter G1 werte nirgends
echo "-- Versand mit denselben Rechten (acks=all, Idempotenz):"; java_ adapter G1 senden ereignisse 20
echo "-- falsches Kennwort:"; docker run --rm --network $P -v "$HERE":/p:ro -v "$LIB":/jars:ro -e BOOTSTRAP=$BOOT -e NUTZER=adapter -e GRUPPE=G1 \
  -e KENNWORT=falsch $JDK timeout 120 java -cp '/jars/*' /p/Probe.java werte ereignisse 2>&1

echo; echo "== B  Rechte zum Empfang (SPEC-430 Nr. 5): Anlegen der Gruppe, Empfang, Festschreiben"
echo "-- u1: Topic Read+Describe, Gruppe Read+Describe"
acl u1 --operation Read --operation Describe --topic ereignisse; acl u1 --operation Read --operation Describe --group g-u1; sleep 3
java_ u1 g-u1 empfang ereignisse 5
echo "-- u2: Topic Read+Describe, Gruppe nur Read"
acl u2 --operation Read --operation Describe --topic ereignisse; acl u2 --operation Read --group g-u2; sleep 3
java_ u2 g-u2 empfang ereignisse 5
echo "-- u3: Topic Read+Describe, kein Recht auf die Gruppe"
acl u3 --operation Read --operation Describe --topic ereignisse; sleep 3
java_ u3 g-u3 empfang ereignisse 5
echo "-- u4: Topic nur Read ohne Describe, Gruppe Read+Describe"
acl u4 --operation Read --topic ereignisse; acl u4 --operation Read --operation Describe --group g-u4; sleep 3
java_ u4 g-u4 empfang ereignisse 5
echo "-- u5: Topic nur Read, Gruppe nur Read (ohne Describe)"
acl u5 --operation Read --topic ereignisse; acl u5 --operation Read --group g-u5; sleep 3
java_ u5 g-u5 empfang ereignisse 5
echo "-- Gruppe g-u1 bei erneutem Empfang setzt hinter dem festgeschriebenen Offset fort:"
java_ u1 g-u1 empfang ereignisse 5

echo; echo "== C  Zwischenzustände beim Neustart eines Brokers (Antworten von Admin-Aufrufen im Abstand von 2 s)"
docker restart -t 0 $P-b2 >/dev/null
for i in 1 2 3 4 5 6 7 8; do echo "-- $((i*2)) s nach dem Neustart von b2:"; java_ adapter G1 werte ereignisse | cut -c1-230; sleep 2; done

echo; echo "== D  Verlust eines Brokers samt Datenträger bei laufender Zustellung"
for ROLE in leader koordinator; do
  echo "-- $ROLE:"
  fresh; sleep 5
  acl adapter --operation Write --operation Describe --operation DescribeConfigs --operation Read --topic ereignisse >/dev/null
  acl adapter --operation Read --operation Describe --group G2 >/dev/null; sleep 3
  ( java_ adapter G2 fluss ereignisse 80 > $LIB/fluss.txt ) &
  sleep 14
  if [ $ROLE = leader ]; then X=$(adm kafka-topics.sh --describe --topic ereignisse | grep -oE 'Leader: [0-9]+' | awk '{print $2}'); X=$((X-1))
  else X=$(adm kafka-consumer-groups.sh --describe --group G2 --state | grep -oE '\([0-9]+\)' | head -1 | tr -dc 0-9); X=$((X-1)); fi
  if [ "$X" -lt 1 ] 2>/dev/null; then echo "Broker nicht bestimmbar, Fall abgebrochen"; wait; continue; fi
  echo "betroffen: Broker b$X (Knotenkennung $((X+1))), samt Datenträger entfernt (docker rm -f, ohne Volume)"
  docker rm -f $P-b$X >/dev/null
  wait; grep -vE 'empfangen bis' $LIB/fluss.txt
  R=1; [ $X = 1 ] && R=2
  echo "-- Zustand des Topics und der Gruppe:"
  at $P-b$R kafka-topics.sh --command-config /tmp/admin.properties --describe --topic ereignisse | cut_ 3
  at $P-b$R kafka-consumer-groups.sh --command-config /tmp/admin.properties --describe --group G2 --state | cut_ 3
  echo "-- Ersatz mit leerem Datenträger unter derselben Knotenkennung:"
  broker $X; sleep 40
  at $P-b$R kafka-topics.sh --command-config /tmp/admin.properties --describe --topic ereignisse | cut_ 3
done

echo; echo "== E  Admin-Aufrufe ohne Antwort und ohne Listener"
echo "-- alle drei Broker angehalten (docker pause): Verbindungen bleiben offen, keine Antwort"
docker pause $P-b1 $P-b2 $P-b3 >/dev/null
java_ adapter G1 werte ereignisse
docker unpause $P-b1 $P-b2 $P-b3 >/dev/null; sleep 10
echo "-- Broker laufen wieder:"; java_ adapter G1 werte ereignisse
echo "-- Bootstrap-Adresse ohne Listener (Controller, Port 9092): Verbindung abgewiesen"
docker run --rm --network $P -v "$HERE":/p:ro -v "$LIB":/jars:ro -e BOOTSTRAP=$P-c:9092 -e NUTZER=adapter -e GRUPPE=G1 \
  -e KENNWORT=$UPW $JDK timeout 120 java -cp '/jars/*' /p/Probe.java werte ereignisse 2>&1
} > ausgabe.txt 2>&1
