#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker, schreibt nur ausgabe.txt, räumt Container ab. Ohne Netz nach außen, ohne Zugang.
set -u
cd "$(dirname "$0")"
KAFKA=apache/kafka@sha256:77e3df9054047a88b520d0cc46e16696d3b22022e1d580aeccd2632df6532837
NATS=nats@sha256:4b83414183aa5fb87cd164962c47eaffd214e84668dc4fa4f1d4c44a3e765ee8
BOX=natsio/nats-box@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f
P=adr-probe-namen
cleanup() { docker rm -f $P-kafka $P-nats $P-box >/dev/null 2>&1; docker network rm $P >/dev/null 2>&1; }
cleanup; trap cleanup EXIT
docker network create --internal $P >/dev/null
# Kennung der Installation mit 64 Zeichen (mit '-' und '_'), längste Rolle, Kurzname des Ziels mit 32 Zeichen
ID="Prod_eu-1$(printf 'x%.0s' $(seq 1 55))"
ABO="blf_${ID}_recalculation"
ZIEL="objects-$(printf 'z%.0s' $(seq 1 24))"
CONS="${ABO}_${ZIEL}"
docker run -d --name $P-kafka --network $P --hostname $P-kafka $KAFKA >/dev/null
docker run -d --name $P-nats --network $P $NATS -js >/dev/null
docker run -d --name $P-box --network $P $BOX sleep 600 >/dev/null
K=/opt/kafka/bin
kf() { docker exec -i $P-kafka timeout 60 $K/"$1" --bootstrap-server localhost:9092 "${@:2}" 2>&1; }
n() { docker exec $P-box timeout 30 nats --server nats://$P-nats:4222 --timeout 5s "$@" 2>&1; }
for i in $(seq 1 60); do kf kafka-broker-api-versions.sh | grep -q 'id:' && break; sleep 2; done
for i in $(seq 1 30); do n account info | grep -q 'Streams' && break; sleep 1; done
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ)"
echo "Kafka: $KAFKA ($(docker exec $P-kafka $K/kafka-topics.sh --version))"
echo "NATS:  $NATS ($(docker exec $P-nats nats-server --version)), Client $BOX"
echo "Kennung ${#ID} Zeichen, Abonnement ${#ABO}, Consumer ${#CONS}"
echo "Abonnement: $ABO"
echo "Consumer:   $CONS"
echo; echo "== A  Kafka: Consumer-Gruppe mit dem Abonnementnamen"
kf kafka-topics.sh --create --topic ereignisse --partitions 1 | grep -v WARN
echo eins | kf kafka-console-producer.sh --topic ereignisse >/dev/null
echo "-- gelesen als Gruppe:"; kf kafka-console-consumer.sh --topic ereignisse --group "$ABO" --from-beginning --max-messages 1 --timeout-ms 30000
echo "-- Gruppen:"; kf kafka-consumer-groups.sh --list
echo; echo "== B  NATS: dauerhafter Pull-Consumer mit dem Consumer-Namen"
n req '$JS.API.STREAM.CREATE.EREIGNISSE' '{"name":"EREIGNISSE","subjects":["ereignisse.>"],"storage":"file"}' --raw | grep -oE '"(name|error)": ?[^,}]+' | head -2
req="{\"stream_name\":\"EREIGNISSE\",\"config\":{\"durable_name\":\"$CONS\",\"name\":\"$CONS\",\"ack_policy\":\"explicit\",\"deliver_policy\":\"all\",\"filter_subject\":\"ereignisse.a\"}}"
echo "-- anlegen:"; n req "\$JS.API.CONSUMER.CREATE.EREIGNISSE.$CONS.ereignisse.a" "$req" --raw | grep -oE '"(name|durable_name|description|err_code)": ?("[^"]*"|[0-9]+)' | sort -u
n req ereignisse.a eins --raw >/dev/null
echo "-- abholen:"; n consumer next EREIGNISSE "$CONS" --ack
echo; echo "== C  Gegenprobe: Punkt im Consumer-Namen"
P1="blf.prod.recalculation"
n req "\$JS.API.CONSUMER.CREATE.EREIGNISSE.$P1" "{\"stream_name\":\"EREIGNISSE\",\"config\":{\"durable_name\":\"$P1\",\"ack_policy\":\"explicit\"}}" --raw
echo; echo "-- Consumer danach:"; n consumer ls EREIGNISSE --names
} > ausgabe.txt
