#!/usr/bin/env bash
# Erzeugt die neutrale Tabellenergänzung und installiert sie mit der Prüfung des Altbestands.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
: "${OPENIAM_RECALCULATION_UPGRADE_JDBC_URL:?OPENIAM_RECALCULATION_UPGRADE_JDBC_URL fehlt}"
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
bash "$root/tools/repo/durchstich-schema.sh" "$work" recalculation-stand >/dev/null
bash "$root/tools/repo/gradle.sh" schema "$work/ergaenzung.sql" recalculation-stand-upgrade
