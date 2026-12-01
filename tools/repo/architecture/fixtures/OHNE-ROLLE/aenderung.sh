#!/usr/bin/env bash
# Ein Modul der Matrizen verliert seine Rolle.
sed -i '/^open-iam-bom|/d' tools/repo/architecture/rollen.txt
