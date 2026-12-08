#!/bin/bash
# Wiederholt P11 mit dem JVM-Image von d-migrate 1.17.0 und prüft #90 und #91.
set -euo pipefail
cd "$(dirname "$0")"
source_dir=../p11-schemaformat-1.16.1
work_dir=$(mktemp -d)
trap 'rm -rf "$work_dir"' EXIT
cp -R "$source_dir/in" "$work_dir/in"
sed "s/^C=oiam-p11-pg$/C=oiam-p11-pg-$$/" "$source_dir/run.sh" > "$work_dir/run.sh"
sed -e 's/1\.16\.1/1.17.0/g' \
  -e 's/b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08/ff2c2d8ce5f359ba0607d17ed3bd6d95b619941d31e456db7d557e5e75e39f2e/' \
  "$source_dir/dm.sh" > "$work_dir/dm.sh"
chmod +x "$work_dir/dm.sh"

bash "$work_dir/run.sh" | tee "$work_dir/p11.log"
grep -q '^Katalog stand = in/erwartet-s2.txt:' "$work_dir/p11.log"
grep -q '^Katalog frisch = in/erwartet-s2.txt:' "$work_dir/p11.log"
grep -q '^Katalog ablage = in/erwartet-ablage.txt:' "$work_dir/p11.log"
echo '#90: Folgestand stimmt mit dem erwarteten Katalog einschließlich ON DELETE RESTRICT überein.'

sed '/^schema_format: "1.0"$/a bogus_document: 1' "$work_dir/in/s1.yaml" > "$work_dir/in/unbekannt.yaml"
probe() {
  local expected=$1 status=0
  shift
  printf '\n== %s (erwarteter Exit %s)\n' "$*" "$expected"
  "$work_dir/dm.sh" --config /in/leer-abbildung.yaml "$@" > "$work_dir/cli.log" 2>&1 || status=$?
  cat "$work_dir/cli.log"
  echo "exit $status"
  test "$status" -eq "$expected"
  grep -q 'bogus_document' "$work_dir/cli.log"
}
probe 0 schema validate --source /in/unbekannt.yaml
probe 3 schema validate --source /in/unbekannt.yaml --strict
for expected in 0 3; do
  strict=()
  if [[ $expected == 3 ]]; then strict=(--strict); fi
  probe "$expected" schema generate --source /in/unbekannt.yaml --target postgresql --output unknown-generate.sql \
    --report unknown-generate.report.yaml "${strict[@]}"
  probe "$expected" schema migrate --source /in/unbekannt.yaml --target file:/in/s1.yaml --dialect postgresql \
    --output unknown-migrate.sql --report unknown-migrate.report.yaml --report-format yaml "${strict[@]}"
done
grep 'bogus_document' "$work_dir/out/unknown-generate.report.yaml" "$work_dir/out/unknown-migrate.report.yaml" |
  sed "s|$work_dir/out/||g"
echo '#91: Alle drei Befehle melden den Schlüssel, mit --strict jeweils Exit 3.'
