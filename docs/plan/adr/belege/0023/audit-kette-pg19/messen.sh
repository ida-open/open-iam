#!/usr/bin/env bash
# Messlauf im Container "last". Gibt Rohausgabe und Zusammenfassung auf stdout aus.
# WDH, T_SPEEDUP, T_MESSEN, T_RATE, T_LAST: Wiederholungen und Dauer je Lauf in Sekunden.
set -euo pipefail

WDH=${WDH:-5}
T_SPEEDUP=${T_SPEEDUP:-8}
T_MESSEN=${T_MESSEN:-6}
T_RATE=${T_RATE:-6}
T_LAST=${T_LAST:-30}
ARBEIT=$(mktemp -d)
cd "$ARBEIT"
: > zeilen.txt
NR=0

sql() { psql -X -v ON_ERROR_STOP=1 "$@"; }

# bank <clients> <sekunden> <exklusiv> <c_us> <messen> [weitere pgbench-Argumente]
bank() {
  local c=$1 t=$2 x=$3 us=$4 m=$5
  shift 5
  pgbench -n -M prepared -c "$c" -j 1 -T "$t" -D exklusiv="$x" -D c_us="$us" -D messen="$m" \
    -D lauf="$NR" -D ohne_sperre=0 "$@"
}

# perzentile <datei mit einem Wert je Zeile>: n p50 p95 p99 mittel
perzentile() {
  sort -n "$1" | awk '{v[NR]=$1; s+=$1}
    function p(q,  i) { i=int(q*NR); if (i<q*NR) i++; if (i<1) i=1; return v[i] }
    END { if (NR==0) { print "0 - - - -"; exit }
          printf "%d %.3f %.3f %.3f %.3f\n", NR, p(0.50), p(0.95), p(0.99), s/NR }'
}

tps_von() { awk '/^tps = /{print $3}' "$1"; }
fehlfrei() { grep -q '^number of failed transactions: 0 ' "$1"; }

# ein_lauf <phase> <modus> <c_ms> <worker> <wdh> <sekunden> <messen>
ein_lauf() {
  local phase=$1 modus=$2 cms=$3 w=$4 r=$5 t=$6 m=$7 x=0
  [ "$modus" = exklusiv ] && x=1
  NR=$((NR + 1))
  echo "--- lauf=$NR phase=$phase modus=$modus c_ms=$cms worker=$w wdh=$r loadavg=$(cut -d' ' -f1-3 /proc/loadavg)"
  bank "$w" "$t" "$x" "$((cms * 1000))" "$m" -f /proto/mutation.sql > aus.txt 2>&1 || { cat aus.txt; exit 1; }
  grep -E '^(number of|latency average|tps)' aus.txt
  fehlfrei aus.txt || { echo "Fehlerhafte Transaktionen"; exit 1; }
  local tps
  tps=$(tps_von aus.txt)
  echo "$phase $modus $cms $w tps $tps" >> zeilen.txt
  if [ "$m" = 1 ]; then
    local name
    for name in "warten:(t1-t0)" "halten_bis_commit:(t2-t1)" "commit:(t3-t2)" "seriell:(t3-t1)"; do
      sql -Atc "SELECT ${name#*:} * 1000 FROM messung WHERE lauf = $NR" > werte.txt
      read -r n p50 p95 p99 mittel < <(perzentile werte.txt)
      echo "ms ${name%%:*}: n=$n p50=$p50 p95=$p95 p99=$p99 mittel=$mittel"
      echo "$phase $modus $cms $w ${name%%:*}_p50 $p50" >> zeilen.txt
      echo "$phase $modus $cms $w ${name%%:*}_p95 $p95" >> zeilen.txt
      echo "$phase $modus $cms $w ${name%%:*}_mittel $mittel" >> zeilen.txt
    done
  fi
}

echo "=== Umgebung"
date -u +%Y-%m-%dT%H:%M:%SZ
echo "CPUs des Rechners: $(nproc); loadavg: $(cat /proc/loadavg)"
pgbench --version
sql -Atc "SELECT version()"
sql -Atc "SELECT name || '=' || current_setting(name) FROM pg_settings WHERE name IN
  ('fsync','synchronous_commit','full_page_writes','wal_sync_method','shared_buffers','max_wal_size',
   'default_transaction_isolation','data_directory') ORDER BY name"

echo "=== Schema und Bestand (100000 Objekte)"
sql -q -f /proto/schema.sql
echo "=== Warmlauf"
bank 2 10 0 0 0 -f /proto/mutation.sql 2>&1 | grep -E '^(number of|tps)'

echo "=== Beschleunigung (ohne Messzeilen)"
for r in $(seq "$WDH"); do
  for cms in 0 2 5 10 20; do
    for w in 1 2; do ein_lauf speedup geteilt "$cms" "$w" "$r" "$T_SPEEDUP" 0; done
  done
  for cms in 0 5; do
    for w in 1 2; do ein_lauf speedup exklusiv "$cms" "$w" "$r" "$T_SPEEDUP" 0; done
  done
done

echo "=== Aufteilung: Warten, Halten, Commit (mit Messzeilen)"
for r in $(seq "$WDH"); do
  for cms in 0 5 20; do
    for w in 1 2; do ein_lauf aufteilung geteilt "$cms" "$w" "$r" "$T_MESSEN" 1; done
  done
done

echo "=== Hoechste Append-Rate eines Mandanten (geteilt, c=0)"
for r in $(seq "$WDH"); do
  for w in 1 2 8 32; do ein_lauf rate geteilt 0 "$w" "$r" "$T_RATE" 0; done
done
for r in $(seq "$WDH"); do
  for w in 8 32; do ein_lauf rate_aufteilung geteilt 0 "$w" "$r" "$T_RATE" 1; done
done

echo "=== 100 Requests/s, 10 % Schreiben, 8 Verbindungen"
for r in $(seq "$WDH"); do
  for modus in geteilt exklusiv; do
    x=0; [ "$modus" = exklusiv ] && x=1
    NR=$((NR + 1))
    echo "--- lauf=$NR phase=last modus=$modus wdh=$r loadavg=$(cut -d' ' -f1-3 /proc/loadavg)"
    rm -f tx.*
    bank 8 "$T_LAST" "$x" 0 0 -R 100 -l --log-prefix=tx -f /proto/lesen.sql@9 -f /proto/mutation.sql@1 \
      > aus.txt 2>&1 || { cat aus.txt; exit 1; }
    grep -E '^(number of|latency average|rate limit|tps)' aus.txt
    fehlfrei aus.txt || { echo "Fehlerhafte Transaktionen"; exit 1; }
    # Log-Spalten: client nr latenz_us skript epoche us verzug; Latenz zaehlt ab dem geplanten Start.
    for art in lesen:0 schreiben:1; do
      cat tx.* | awk -v s="${art#*:}" '$4 == s {print $3 / 1000}' > werte.txt
      read -r n p50 p95 p99 mittel < <(perzentile werte.txt)
      echo "ms ${art%%:*}: n=$n p50=$p50 p95=$p95 p99=$p99 mittel=$mittel"
      for k in "p50 $p50" "p95 $p95" "p99 $p99"; do
        echo "last $modus 0 8 ${art%%:*}_${k% *} ${k#* }" >> zeilen.txt
      done
    done
  done
done

echo "=== Kette pruefen nach allen Laeufen"
sql -f /proto/pruefen.sql

echo "=== Gegenprobe 1: ohne Sperre am Kettenkopf (muss scheitern)"
if pgbench -n -M prepared -c 4 -j 1 -t 200 -D exklusiv=0 -D c_us=0 -D messen=0 -D lauf=0 \
  -D ohne_sperre=1 -f /proto/mutation.sql > aus.txt 2>&1; then
  echo "GEGENPROBE 1 NICHT ROT"; exit 1
fi
grep -m 2 -E 'ERROR|error' aus.txt
grep -E '^number of (transactions actually|failed)' aus.txt || true

echo "=== Gegenprobe 2: ein veraendertes Ereignis (hash_falsch muss 1 sein)"
sql -c "UPDATE audit_event SET inhalt = jsonb_set(inhalt, '{outcome}', '\"REJECTED\"') WHERE sequence = 10"
sql -f /proto/pruefen.sql

echo "=== Zusammenfassung: phase modus c_ms worker groesse n median min max"
sort -k1,1 -k2,2 -k3,3n -k4,4n -k5,5 -k6,6g zeilen.txt | awk '
  function aus() { if (n) { m = (n % 2) ? v[(n+1)/2] : (v[n/2] + v[n/2+1]) / 2
                   printf "SUMME %s %d %.3f %.3f %.3f\n", key, n, m, v[1], v[n] } }
  { k = $1 " " $2 " " $3 " " $4 " " $5; if (k != key) { aus(); key = k; n = 0 } v[++n] = $6 }
  END { aus() }' | tee summe.txt

echo "=== Beschleunigung: modus c_ms median_1 median_2 quote"
awk '$2 == "speedup" && $6 == "tps" { m[$3 " " $4 " " $5] = $8; k[$3 " " $4] = 1 }
  END { for (i in k) printf "QUOTE %s %.1f %.1f %.3f\n", i, m[i " 1"], m[i " 2"], m[i " 2"] / m[i " 1"] }' \
  summe.txt | sort -k2,2 -k3,3n
echo "=== Streuung der Quote je Wiederholung: modus c_ms n min max"
awk '$1 == "speedup" { k = $2 " " $3; if ($4 == 1) a[k, ++i[k]] = $6; else b[k, ++j[k]] = $6 }
  END { for (k in i) { lo = 99; hi = 0
          for (r = 1; r <= i[k]; r++) { q = b[k, r] / a[k, r]; if (q < lo) lo = q; if (q > hi) hi = q }
          printf "STREUUNG %s %d %.3f %.3f\n", k, i[k], lo, hi } }' zeilen.txt | sort -k2,2 -k3,3n
echo "loadavg am Ende: $(cat /proc/loadavg)"
date -u +%Y-%m-%dT%H:%M:%SZ
rm -rf "$ARBEIT"
