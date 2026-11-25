#!/bin/sh
# Probe P1: Datei gegen Datei, ohne Datenbank und ohne Netz (Image in dm.sh); Protokoll: gen.out.
# Ein Aufruf je Zeile von gen.out (Bezeichnung und Exit-Code).
set -u
cd "$(dirname "$0")"
m() { # <Bezeichnung> <Soll> <Ist> <Ausgabe> [Optionen]
  label=$1; to=$2; from=$3; out=$4; shift 4
  ./dm.sh schema migrate --source "$to.yaml" --target "file:$from.yaml" --dialect postgresql \
    --output "$out.sql" --report "$out.report.yaml" --report-format yaml "$@" >/dev/null 2>&1
  echo "$label $?"
}
./dm.sh schema generate --source s1.yaml --target postgresql --deterministic --output V1.sql --report V1.report.yaml
echo "V1 $?"
m V2 s2 s1 V2 --generate-rollback --rollback-output R2.sql
m Vrev s2rev s2 Vrev
m V3 s3 s2 V3 --generate-rollback --rollback-output R3.sql
m V4 s4 s3 V4 --generate-rollback --rollback-output R4.sql
m V5 s5 s4 V5
m V5 s5 s4 V5 --allow-destructive
m V2 s2 s1 V2b
cmp -s in/V2.sql in/V2b.sql && echo "V2 zweimal byte-gleich"
