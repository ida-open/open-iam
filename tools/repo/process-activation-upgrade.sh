#!/usr/bin/env bash
# Erzeugt die neutrale Tabellenergänzung und installiert sie mit der Prüfung des Altbestands.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
: "${OPENIAM_PROCESS_ACTIVATION_UPGRADE_JDBC_URL:?OPENIAM_PROCESS_ACTIVATION_UPGRADE_JDBC_URL fehlt}"
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
bash "$root/tools/repo/durchstich-schema.sh" "$work" process-activation >/dev/null
bash "$root/tools/repo/gradle.sh" schema "$work/ergaenzung.sql" process-activation-upgrade
