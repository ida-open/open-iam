#!/usr/bin/env bash
# neu.sh <name>: frischer Klon von quelle (4294f29) mit eigenem State
set -euo pipefail
S=/tmp/claude-1000/-Development-open-iam/5ef2dd97-ee69-4652-b7a8-aeff0e0302f1/scratchpad/stempel
k=$S/k/$1
rm -rf "$k"; mkdir -p $S/k
git clone -q $S/quelle "$k"
git -C "$k" checkout -q -B probe 4294f29
ln -s $S/state "$k/.harness/state"
echo .harness/state >>"$k/.git/info/exclude"
git -C "$k" config user.name w3; git -C "$k" config user.email w3@invalid
echo "$k"
