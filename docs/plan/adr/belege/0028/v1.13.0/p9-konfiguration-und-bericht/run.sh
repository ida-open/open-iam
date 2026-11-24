#!/bin/sh
# Probe P9: Vorrang der Konfiguration, Form des Berichts von schema migrate, Exit 3 und 7 ohne Bericht,
# Name eines Fremdschlüssels. Datei gegen Datei, ohne Datenbank und ohne Netz.
set -u
cd "$(dirname "$0")"
trap 'rm -f in/.d-migrate.yaml in/V?.sql in/V?.report.yaml' EXIT INT TERM
say() { echo; echo "== $1"; }
rm -f in/V?.sql in/V?.report.yaml
printf 'ddl:\n  postgresql:\n    default_schema: app\n' > in/.d-migrate.yaml

say "--version"; ./dm.sh --version
say "A generate mit ./.d-migrate.yaml (default_schema: app) im Arbeitsverzeichnis"
./dm.sh schema generate --source s.yaml --target postgresql --output Va.sql --report Va.report.yaml --deterministic >/dev/null 2>&1
echo "exit $?"; grep 'CREATE TABLE' in/Va.sql
say "B generate mit --config leer-abbildung.yaml (Inhalt {}): die Datei im Arbeitsverzeichnis wirkt nicht"
./dm.sh --config leer-abbildung.yaml schema generate --source s.yaml --target postgresql --output Vb.sql --report Vb.report.yaml --deterministic >/dev/null 2>&1
echo "exit $?"; grep 'CREATE TABLE' in/Vb.sql
say "C generate mit D_MIGRATE_CONFIG=leer-abbildung.yaml, ohne --config: die Datei im Arbeitsverzeichnis wirkt nicht"
DM_ENV="-e D_MIGRATE_CONFIG=/w/leer-abbildung.yaml" ./dm.sh schema generate --source s.yaml --target postgresql --output Vc.sql --report Vc.report.yaml --deterministic >/dev/null 2>&1
echo "exit $?"; grep 'CREATE TABLE' in/Vc.sql
say "D generate mit --config leer.yaml (0 Byte)"
./dm.sh --config leer.yaml schema generate --source s.yaml --target postgresql --output Vd.sql --report Vd.report.yaml --deterministic 2>&1 | tail -2
./dm.sh --config leer.yaml schema generate --source s.yaml --target postgresql --output Vd.sql --report Vd.report.yaml --deterministic >/dev/null 2>&1; echo "exit $?"

say "E migrate (s0 nach s2, eine neue Tabelle): summary im Bericht"
./dm.sh --config leer-abbildung.yaml schema migrate --source s2.yaml --target file:s0.yaml --dialect postgresql --output Ve.sql --report Ve.report.yaml --report-format yaml >/dev/null 2>&1
echo "exit $?"; grep -E '^  (operationsTotal|statementsTotal|destructiveCount|planFullyRollbackable):' in/Ve.report.yaml
say "F migrate (s0 nach s): Tabelle other entfällt, ohne --allow-destructive"
./dm.sh --config leer-abbildung.yaml schema migrate --source s.yaml --target file:s0.yaml --dialect postgresql --output Vf.sql --report Vf.report.yaml --report-format yaml >/dev/null 2>&1
echo "exit $?"; grep -E '^status:|^exitCode:|^  primaryBlockedReason:|^diagnostics:' in/Vf.report.yaml; sed -n '/^blockers:/,/^diagnostics:/p' in/Vf.report.yaml

say "G generate mit precision 0 (bad3.yaml): Exit und Bericht"
./dm.sh --config leer-abbildung.yaml schema generate --source bad3.yaml --target postgresql --output Vg.sql --report Vg.report.yaml --deterministic 2>&1 | grep -E 'E010|error' | head -2
./dm.sh --config leer-abbildung.yaml schema generate --source bad3.yaml --target postgresql --output Vg.sql --report Vg.report.yaml --deterministic >/dev/null 2>&1; echo "exit $?"
ls in/Vg.report.yaml 2>&1 | sed 's/^/Bericht: /'
say "H generate ohne precision (bad7.yaml): Exit und Bericht"
./dm.sh --config leer-abbildung.yaml schema generate --source bad7.yaml --target postgresql --output Vh.sql --report Vh.report.yaml --deterministic >/dev/null 2>&1; echo "exit $?"
ls in/Vh.report.yaml 2>&1 | sed 's/^/Bericht: /'
say "I migrate mit precision 0 (bad3.yaml): Exit und Bericht"
./dm.sh --config leer-abbildung.yaml schema migrate --source bad3.yaml --target file:s0.yaml --dialect postgresql --output Vi.sql --report Vi.report.yaml --report-format yaml >/dev/null 2>&1; echo "exit $?"
grep -E '^status:|^exitCode:' in/Vi.report.yaml 2>&1 | sed 's/^/Bericht: /'
say "J validate mit bad7.yaml (ohne precision)"
./dm.sh --config leer-abbildung.yaml schema validate --source bad7.yaml >/dev/null 2>&1; echo "bad7 validate exit $?"

say "K Fremdschlüssel: generate nennt fk_<Tabelle>_<Spalte>, migrate lässt ihn unbenannt"
./dm.sh --config leer-abbildung.yaml schema generate --source fk1.yaml --target postgresql --output Vk.sql --report Vk.report.yaml --deterministic >/dev/null 2>&1
echo "exit $?"; grep -i -E 'CONSTRAINT|REFERENCES' in/Vk.sql
./dm.sh --config leer-abbildung.yaml schema migrate --source fk1.yaml --target file:fk0.yaml --dialect postgresql --output Vl.sql --report Vl.report.yaml --report-format yaml >/dev/null 2>&1
echo "exit $?"; grep -i -E 'CONSTRAINT|REFERENCES' in/Vl.sql
