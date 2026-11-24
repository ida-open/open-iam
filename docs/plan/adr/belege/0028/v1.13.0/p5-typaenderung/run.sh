#!/bin/sh
# Probe P5: Typänderung einer Spalte, Datei gegen Datei, ohne Datenbank und ohne Netz (Image in dm.sh).
# m <Bezeichnung> <Ausgangsstand> <Zielstand> <Ausgabename> [Optionen]: schema migrate, ein Aufruf je Zeile des Protokolls.
set -u
cd "$(dirname "$0")"
m() {
  label=$1; from=$2; to=$3; out=$4; shift 4
  ./dm.sh schema migrate --source "$to.yaml" --target "file:$from.yaml" --dialect postgresql \
    --output "$out.sql" --report "$out.report.yaml" --report-format yaml "$@" >/dev/null 2>&1
  rc=$?
  echo "== $label: exit $rc"
  grep -E "^status:|destructiveCount|planFullyRollbackable|- code:" "in/$out.report.yaml" | sed 's/^/   /'
  case "$*" in *--generate-rollback*) grep -E "downBlocked" "in/$out.report.yaml" | sed 's/^/   /';; esac
  [ -f "in/$out.sql" ] && grep -v '^--' "in/$out.sql" | grep . | sed 's/^/   up:   /'
  [ -f "in/$out.down.sql" ] && grep -v '^--' "in/$out.down.sql" | grep . | sed 's/^/   down: /'
  return 0
}
echo "== --version"; ./dm.sh --version
m "decimal (12,4) -> (14,4)"          d1 dw  V_d1_dw
m "decimal (12,4) -> (14,4) mit Rückweg" d1 dw V_d1_dw_rb --generate-rollback --rollback-output V_d1_dw_rb.down.sql
m "decimal (12,4) -> (14,6)"          d1 dws V_d1_dws
m "decimal (12,4) -> (10,4)"          d1 dp  V_d1_dp
m "decimal (12,4) -> (12,2)"          d1 ds  V_d1_ds
m "decimal (12,4) -> (12,6)"          d1 dsw V_d1_dsw
m "decimal (14,4) -> (12,4)"          dw d1  V_dw_d1
m "decimal (14,6) -> (12,4)"          dws d1 V_dws_d1
m "text max_length 64 -> 128"         t1 tw  V_t1_tw
m "text max_length 64 -> 128 mit Rückweg" t1 tw V_t1_tw_rb --generate-rollback --rollback-output V_t1_tw_rb.down.sql
m "text max_length 64 -> ohne"        t1 tu  V_t1_tu
m "text max_length 64 -> 32"          t1 tn  V_t1_tn
m "text ohne max_length -> 64"        tu t1  V_tu_t1
m "text max_length 128 -> 64"         tw t1  V_tw_t1
