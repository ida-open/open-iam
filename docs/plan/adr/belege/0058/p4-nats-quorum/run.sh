#!/usr/bin/env bash
# Aufruf der Probe: braucht Docker, schreibt nur ausgabe.txt, räumt Container, Netz und Dateien ab.
# Die Knoten laufen ohne Anmeldung; die Daten liegen je Knoten in einem eigenen Verzeichnis des Hosts.
set -u
cd "$(dirname "$0")"
IMG=nats@sha256:4b83414183aa5fb87cd164962c47eaffd214e84668dc4fa4f1d4c44a3e765ee8
BOX=natsio/nats-box@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f
P=slice007-nats
D=$(mktemp -d); CFG=$D/cfg; mkdir -p "$CFG"; chmod 755 "$D" "$CFG"
URLS=nats://$P-n1:4222,nats://$P-n2:4222,nats://$P-n3:4222
cleanup() {
  docker rm -f $P-n1 $P-n2 $P-n3 $P-box >/dev/null 2>&1; docker network rm $P >/dev/null 2>&1
  docker run --rm -v "$D":/d $BOX sh -c 'rm -rf /d/*' >/dev/null 2>&1; rm -rf "$D"
}
cleanup_all() { cleanup; }
trap cleanup_all EXIT
docker network create $P >/dev/null
for n in 1 2 3; do
cat > "$CFG/n$n.conf" <<C
server_name: n$n
port: 4222
jetstream { store_dir: /data }
cluster { name: probe, port: 6222, routes: [nats://$P-n1:6222, nats://$P-n2:6222, nats://$P-n3:6222] }
C
chmod 644 "$CFG/n$n.conf"
done
docker run -d --name $P-box --network $P $BOX sleep 3000 >/dev/null
jq_() { docker exec -i $P-box jq "$@"; }
nc_() { docker exec $P-box timeout 40 nats --server $URLS --timeout 4s "$@" 2>&1; }
info() { nc_ stream info EV --json; }
start() { # $1 Knoten; legt den Container an oder startet ihn erneut
  if docker inspect $P-n$1 >/dev/null 2>&1; then docker start $P-n$1 >/dev/null
  else mkdir -p "$D/n$1"; docker run -d --name $P-n$1 --hostname $P-n$1 --network $P -v "$D/n$1":/data \
    -v "$CFG/n$1.conf":/nats.conf:ro $IMG -c /nats.conf >/dev/null; fi; }
kill_() { docker kill $P-n$1 >/dev/null; }
wipe() { docker rm -f $P-n1 $P-n2 $P-n3 >/dev/null 2>&1; docker run --rm -v "$D":/d $BOX sh -c 'rm -rf /d/n* /d/snap*'; }
snap() { docker run --rm -v "$D":/d $BOX sh -c "rm -rf /d/snap$1 && cp -a /d/n$1 /d/snap$1"; }
revert() { docker run --rm -v "$D":/d $BOX sh -c "rm -rf /d/n$1 && cp -a /d/snap$1 /d/n$1"; }
leader() { local i l; for i in $(seq 1 40); do l=$(info | jq_ -r '.cluster.leader // empty' 2>/dev/null); [ -n "$l" ] && { echo "$l"; return; }; sleep 1; done; echo "keiner"; }
zustand() { # eine Zeile: Führung, Nachrichten, letzte Folgenummer, Kopien mit Rückstand
  info | jq_ -c '{fuehrung: .cluster.leader, nachrichten: .state.messages, letzte_folge: .state.last_seq,
    kopien: [.cluster.replicas[]? | {name, current, lag}]}' 2>/dev/null || echo "(keine Antwort)"; }
pub() { local i; for i in $(seq 1 $2); do echo "  $1-$i: $(nc_ req ev.a "$1-$i" --raw | head -c 120)"; done; }
fresh() { wipe; for n in 1 2 3; do start $n; done
  for i in $(seq 1 40); do nc_ server list 2>/dev/null | grep -q n3 && break; sleep 1; done; sleep 6
  nc_ req '$JS.API.STREAM.CREATE.EV' '{"name":"EV","subjects":["ev.>"],"num_replicas":3,"storage":"file","retention":"limits","discard":"new"}' --raw \
    | jq_ -c '{stream: .config.name, kopien: .config.num_replicas, fehler: .error}'; leader >/dev/null; sleep 3; }
stamp() { docker exec $P-box cut -d" " -f1 /proc/uptime; }
diff_() { docker exec $P-box awk "BEGIN{printf \"%.1f\", $1-$2}"; }
{
echo "Lauf: $(date -u +%Y-%m-%dT%H:%M:%SZ), Server $IMG ($(docker run --rm $IMG --version)), Client $BOX"
echo "Die Knoten laufen mit der Vorgabe von sync_interval; der Stream hat drei Kopien, Datei, Verwerfen new."

echo; echo "== A  Bestätigung wartet auf die zweite Kopie"
fresh
L=$(leader); echo "führend: $L"
O=; for n in n1 n2 n3; do [ $n != $L ] && O="$O $n"; done; set -- $O; F1=$1; F2=$2
echo "-- Versand mit allen drei Knoten:"; pub alle 1
echo "-- beide Folgenden angehalten (docker pause), Versand mit Frist 8 s:"
docker pause $P-$F1 $P-$F2 >/dev/null
A0=$(docker exec $P-box timeout 20 nats --server $URLS --timeout 8s req ev.a ohne-mehrheit --raw 2>&1 | head -c 120; echo " Exit ${PIPESTATUS[0]}")
[ "${A0%% Exit*}" = "" ] && A0="keine Antwort (leere Ausgabe;$A0 )"
echo "  ohne Mehrheit: $A0"
echo "-- Versand mit Frist 40 s im Hintergrund, nach 6 s läuft $F1 weiter:"
T0=$(stamp)
( A=$(docker exec $P-box timeout 60 nats --server $URLS --timeout 40s req ev.a spaet --raw 2>&1 | head -c 120)
  echo "  Antwort nach $(diff_ $(stamp) $T0) s: $A" ) > $D/spaet.txt &
sleep 6; docker unpause $P-$F1 >/dev/null; echo "  $F1 läuft nach $(diff_ $(stamp) $T0) s weiter"
wait; cat $D/spaet.txt; docker unpause $P-$F2 >/dev/null 2>&1; sleep 5
echo "-- Zustand danach:"; zustand

for R in 1 2 3; do
echo; echo "== F$R  Führung ohne Lücke: Knoten n$R bleibt zurück"
fresh
kill_ $R; for i in $(seq 1 40); do l=$(leader); [ "$l" != "keiner" ] && [ "$l" != "n$R" ] && break; sleep 1; done; sleep 3
echo "-- n$R steht; Versand von 5 Ereignissen mit zwei Kopien:"; pub e 5
L=$(leader); echo "-- führend: $L; zustand:"; zustand
echo "-- $L beendet (hart), n$R startet: es lebt n$R mit Lücke und der dritte Knoten mit allen Ereignissen"
kill_ ${L#n}; start $R; sleep 4
echo "-- Führung:"; for i in 1 2 3; do echo "  $(leader)"; sleep 3; done
zustand
echo "-- Lesen von Folge 1 und 5:"; nc_ stream get EV 1 | grep -E 'Item|Subject' | head -2; nc_ stream get EV 5 | grep -E 'Item|Subject' | head -2
start ${L#n}; sleep 10; echo "-- alle drei laufen:"; zustand
done

echo; echo "== S1  Nachbildung Stromausfall eines Folgenden: Datenträger auf den Stand vor dem Versand"
fresh
L=$(leader); echo "führend: $L"
V=; for n in n1 n2 n3; do [ $n != $L ] && V=${n#n}; done
docker stop -t 10 $P-n$V >/dev/null; snap $V; start $V; sleep 8
echo "-- Versand von 10 Ereignissen:"; pub s1 10 | tail -2
echo "-- n$V hart beendet, Datenträger zurück auf den Stand vor dem Versand, Start:"
kill_ $V; revert $V; start $V; sleep 12
zustand

echo; echo "== S2  Nachbildung Stromausfall des Führenden"
fresh
L=$(leader); echo "führend: $L"; LN=${L#n}
docker stop -t 10 $P-n$LN >/dev/null; sleep 8; start $LN; sleep 8
L=$(leader); LN=${L#n}; echo "führend nach Neustart: $L"
docker stop -t 10 $P-n$LN >/dev/null; snap $LN; start $LN; sleep 8
echo "-- Versand von 10 Ereignissen:"; pub s2 10 | tail -2
echo "-- $L hart beendet, Datenträger zurück, Start:"
kill_ $LN; revert $LN; start $LN; sleep 15
echo "-- Führung: $(leader)"; zustand

echo; echo "== S3  Stromausfall eines Knotens, danach der gewöhnliche Ausfall des zweiten Knotens mit den Ereignissen"
fresh
L=$(leader); echo "führend: $L"
Z=; for n in n1 n2 n3; do [ $n != $L ] && Z="$Z ${n#n}"; done; set -- $Z; A=$1; B=$2
docker stop -t 10 $P-n$A >/dev/null; snap $A; start $A; sleep 8
echo "-- n$B steht; Versand von 10 Ereignissen an $L und n$A:"
docker stop -t 10 $P-n$B >/dev/null; sleep 6; pub s3 10 | tail -2
echo "-- n$A hart beendet, Datenträger zurück; dann $L beendet (Prozess, Daten bleiben); n$B und n$A starten:"
kill_ $A; revert $A; kill_ ${L#n}; start $B; start $A; sleep 15
echo "-- Führung: $(leader)"; zustand
echo "-- $L startet wieder:"; start ${L#n}; sleep 20; zustand
echo "-- Folge 1 lesbar: $(nc_ stream get EV 1 | grep -cE 'Item')"
echo; echo "== S4  Gegenprobe zu S3: dieselbe Folge ohne Zurücksetzen des Datenträgers von n2"
fresh
L=$(leader); echo "führend: $L"
Z=; for n in n1 n2 n3; do [ $n != $L ] && Z="$Z ${n#n}"; done; set -- $Z; A=$1; B=$2
docker stop -t 10 $P-n$A >/dev/null; start $A; sleep 8
echo "-- n$B steht; Versand von 10 Ereignissen an $L und n$A:"
docker stop -t 10 $P-n$B >/dev/null; sleep 6; pub s4 10 | tail -2
echo "-- n$A hart beendet (Daten bleiben); dann $L beendet; n$B und n$A starten:"
kill_ $A; kill_ ${L#n}; start $B; start $A; sleep 15
echo "-- Führung: $(leader)"; zustand
echo "-- $L startet wieder:"; start ${L#n}; sleep 20; zustand
echo "-- Folge 1 lesbar: $(nc_ stream get EV 1 | grep -cE 'Item')"
} > ausgabe.txt 2>&1
