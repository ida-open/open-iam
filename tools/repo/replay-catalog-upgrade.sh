#!/usr/bin/env bash
# Installiert den Bestandsnachweis anhand beider getrennt zugeordneten Migrationsunterlagen.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
: "${OPENIAM_REPLAY_CATALOG_JDBC_URL:?OPENIAM_REPLAY_CATALOG_JDBC_URL fehlt}"
: "${OPENIAM_BACKUP_LAYOUT_MANIFEST:?OPENIAM_BACKUP_LAYOUT_MANIFEST fehlt}"
: "${OPENIAM_MIGRATION_LAYOUT_MANIFEST:?OPENIAM_MIGRATION_LAYOUT_MANIFEST fehlt}"
if [[ "$OPENIAM_BACKUP_LAYOUT_MANIFEST" -ef "$OPENIAM_MIGRATION_LAYOUT_MANIFEST" ]]; then
    echo "Sicherungsinventar und Migrationsunterlage müssen getrennt vorliegen" >&2
    exit 2
fi
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
bash "$root/tools/repo/durchstich-schema.sh" "$work" replay-catalog >/dev/null
bash "$root/tools/repo/gradle.sh" schema "$work/ergaenzung.sql" replay-catalog-upgrade
