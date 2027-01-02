# messung.sh <name> <ordner> : make integration-test im Ordner, Zeit, CPU, Speicherspitze und Last nach n/mess-<name>.*
N=${ABLAGE:?}; n=$1; cd "$2"
(while :; do echo "$(date +%T) $(cut -d' ' -f1 /proc/loadavg) $(free -m | awk 'NR==2{print $7}') $(docker ps -q | wc -l)"; sleep 10; done >$N/mess-$n.last) & l=$!
c=/sys/fs/cgroup$(cut -d: -f3 /proc/self/cgroup); a=$(awk '$1=="usage_usec"{print $2}' $c/cpu.stat); t=$(date +%s)
make integration-test >$N/mess-$n.aus 2>&1; rc=$?
e=$(date +%s); kill $l
echo "$n Exit $rc Wand $((e-t)) s CPU $(( ($(awk '$1=="usage_usec"{print $2}' $c/cpu.stat)-a)/1000000 )) s Spitze $(( $(cat $c/memory.peak)/1048576 )) MiB Last $(awk '{s+=$2;n++}END{printf "%.1f",s/n}' $N/mess-$n.last) Commit $(git rev-parse --short HEAD)" | tee -a $N/mess.log
