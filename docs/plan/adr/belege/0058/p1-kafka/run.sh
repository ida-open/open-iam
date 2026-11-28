#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker, schreibt nur ausgabe.txt, räumt Container und Netz ab.
# Passwörter entstehen je Lauf und werden nicht gespeichert.
set -u
cd "$(dirname "$0")"
IMG=apache/kafka@sha256:77e3df9054047a88b520d0cc46e16696d3b22022e1d580aeccd2632df6532837
P=adr-probe-kafka
APW=$(head -c 18 /dev/urandom | od -An -tx1 | tr -d ' \n')
UPW=$(head -c 18 /dev/urandom | od -An -tx1 | tr -d ' \n')
cleanup() { docker rm -f $P-c $P-b1 $P-b2 $P-b3 >/dev/null 2>&1; docker network rm $P >/dev/null 2>&1; }
cleanup; trap cleanup EXIT
docker network create $P >/dev/null
JAAS="org.apache.kafka.common.security.plain.PlainLoginModule required username=\"admin\" password=\"$APW\" user_admin=\"$APW\" user_adapter=\"$UPW\";"
common=(--network $P -e CLUSTER_ID=5L6g3nShT-eMCtK--X86sw
  -e KAFKA_CONTROLLER_QUORUM_VOTERS=1@$P-c:9093 -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER
  -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,INTERNAL:PLAINTEXT,CLIENT:SASL_PLAINTEXT
  -e KAFKA_AUTHORIZER_CLASS_NAME=org.apache.kafka.metadata.authorizer.StandardAuthorizer
  -e "KAFKA_SUPER_USERS=User:admin;User:ANONYMOUS")
docker run -d --name $P-c --hostname $P-c "${common[@]}" -e KAFKA_NODE_ID=1 -e KAFKA_PROCESS_ROLES=controller \
  -e KAFKA_LISTENERS=CONTROLLER://:9093 $IMG >/dev/null
for n in 1 2 3; do
  docker run -d --name $P-b$n --hostname $P-b$n "${common[@]}" -e KAFKA_NODE_ID=$((n+1)) -e KAFKA_PROCESS_ROLES=broker \
    -e KAFKA_LISTENERS=INTERNAL://:19092,CLIENT://:9092 \
    -e KAFKA_ADVERTISED_LISTENERS=INTERNAL://$P-b$n:19092,CLIENT://$P-b$n:9092 \
    -e KAFKA_INTER_BROKER_LISTENER_NAME=INTERNAL -e KAFKA_SASL_ENABLED_MECHANISMS=PLAIN \
    -e "KAFKA_LISTENER_NAME_CLIENT_PLAIN_SASL_JAAS_CONFIG=$JAAS" \
    -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=3 $IMG >/dev/null
done
client() { # $1 Container, $2 Benutzer, $3 Passwort
  docker exec -i $1 sh -c "cat > /tmp/$2.properties" <<P
security.protocol=SASL_PLAINTEXT
sasl.mechanism=PLAIN
sasl.jaas.config=org.apache.kafka.common.security.plain.PlainLoginModule required username="$2" password="$3";
P
}
for n in 1 2 3; do client $P-b$n admin "$APW"; client $P-b$n adapter "$UPW"; done
K=/opt/kafka/bin
at() { docker exec -i $1 timeout 40 $K/$2 --bootstrap-server $1:9092 "${@:3}" 2>&1; }
for i in $(seq 1 60); do
  at $P-b1 kafka-broker-api-versions.sh --command-config /tmp/admin.properties | grep -c "$P-b" | grep -qx 3 && break; sleep 2
done
adm() { at $P-b1 "$1" --command-config /tmp/admin.properties "${@:2}"; }
usr() { at $P-b1 "$1" --command-config /tmp/adapter.properties "${@:2}"; }
cut_() { grep -vE '^\s*at ' | sed -E 's/(password=)"[^"]*"/\1"***"/g' | head -n "${1:-20}"; }
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), Image $IMG, Kafka $(docker run --rm $IMG $K/kafka-topics.sh --version)"
echo; echo "== A  Topic mit Standardwerten (nur Partitionen angegeben)"
adm kafka-topics.sh --create --topic vorgabe --partitions 1 | cut_
adm kafka-topics.sh --describe --topic vorgabe | cut_
adm kafka-configs.sh --describe --all --entity-type topics --entity-name vorgabe | grep -E 'min.insync.replicas|unclean.leader.election.enable' | cut_
echo; echo "== B  Topic ereignisse: 3 Kopien, min.insync.replicas=2, unclean=false"
adm kafka-topics.sh --create --topic ereignisse --partitions 1 --replication-factor 3 --config min.insync.replicas=2 --config unclean.leader.election.enable=false | cut_
echo; echo "== C  Benutzer adapter ohne Rechte"
echo "-- describe";  usr kafka-topics.sh --describe --topic ereignisse | cut_ 4
echo "-- configs";   usr kafka-configs.sh --describe --all --entity-type topics --entity-name ereignisse | cut_ 4
echo; echo "== D  nur Write und Describe"
adm kafka-acls.sh --add --allow-principal User:adapter --operation Write --operation Describe --topic ereignisse >/dev/null
sleep 3
echo "-- describe";  usr kafka-topics.sh --describe --topic ereignisse | cut_ 6
echo "-- configs";   usr kafka-configs.sh --describe --all --entity-type topics --entity-name ereignisse | grep -E 'min.insync|unclean|Exception|rror' | cut_ 4
echo; echo "== E  zusätzlich DescribeConfigs auf das Topic"
adm kafka-acls.sh --add --allow-principal User:adapter --operation DescribeConfigs --topic ereignisse >/dev/null
sleep 3
usr kafka-configs.sh --describe --all --entity-type topics --entity-name ereignisse | grep -E 'min.insync.replicas|unclean.leader.election.enable|Exception|rror' | cut_ 6
echo "-- Kopien je Partition:"
usr kafka-topics.sh --describe --topic ereignisse | cut_ 4
echo "-- Cluster-Rechte fehlen weiterhin (Broker-Konfiguration):"
usr kafka-configs.sh --describe --entity-type brokers --entity-name 2 | cut_ 3
send() { echo "$1" | docker exec -i $P-b$2 timeout 60 $K/kafka-console-producer.sh --bootstrap-server $P-b$2:9092 --topic ereignisse --command-config /tmp/adapter.properties --command-property acks=all --command-property delivery.timeout.ms=15000 --command-property request.timeout.ms=5000 2>&1 | cut_ 6; echo "(Ende Versand $1)"; }
echo; echo "== F  Versand als adapter mit acks=all (Idempotenz ist Vorgabe des Clients)"
send nachricht-1 1
echo; echo "== G  führenden Broker hart beenden, danach lesen"
LEADER=$(adm kafka-topics.sh --describe --topic ereignisse | grep -oE 'Leader: [0-9]+' | awk '{print $2}')
L=$((LEADER-1)); echo "führend war Knoten $LEADER ($P-b$L)"
docker kill $P-b$L >/dev/null; sleep 15
R=1; [ $L = 1 ] && R=2
at $P-b$R kafka-topics.sh --command-config /tmp/admin.properties --describe --topic ereignisse | cut_ 4
at $P-b$R kafka-console-consumer.sh --command-config /tmp/admin.properties --topic ereignisse --partition 0 --offset 0 --max-messages 1 --timeout-ms 20000 | cut_ 4
echo; echo "== H  zweiter Broker beendet: nur noch eine Kopie aktuell"
O=1; for n in 1 2 3; do [ $n != $L ] && [ $n != $R ] && O=$n; done
docker kill $P-b$O >/dev/null; sleep 15
at $P-b$R kafka-topics.sh --command-config /tmp/admin.properties --describe --topic ereignisse | cut_ 4
send nachricht-2 $R | grep -E 'NOT_ENOUGH|NotEnough|Timeout|Ende Versand' | sort | uniq -c | cut_ 6
} > ausgabe.txt
