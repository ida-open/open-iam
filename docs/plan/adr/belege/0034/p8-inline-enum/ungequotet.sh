#!/bin/sh
# Ungequotete Werte einer Inline-enum (OFF, ON), die YAML 1.1 als Wahrheitswerte liest; Image in dm.sh, ohne Netz.
set -u
cd "$(dirname "$0")"
echo "== --version"; ./dm.sh --version
echo "== schema validate e1-ungequotet.yaml"; ./dm.sh schema validate --source e1-ungequotet.yaml; echo "exit $?"
echo "== schema generate e1-ungequotet.yaml"; ./dm.sh schema generate --source e1-ungequotet.yaml --target postgresql --deterministic --output U1.sql; echo "exit $?"
[ -f in/U1.sql ] && echo "U1.sql entstanden" || echo "kein U1.sql"
echo "== schema validate e1.yaml (mit Anführungszeichen)"; ./dm.sh schema validate --source e1.yaml; echo "exit $?"
