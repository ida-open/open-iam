#!/usr/bin/env bash
cd /tmp/slice-486/kopie || exit 1
klassen() { find . -path './.cache-gradle' -prune -o -path '*/build/classes/kotlin/main/*' -name '*.class' -print0 | LC_ALL=C sort -z | xargs -0 sha256sum >"/tmp/slice-486/$1.klassen"; find . -path './.cache-gradle' -prune -o -path '*/build/classes/kotlin/main/*' -name '*.class' -print | tar -cf "/tmp/slice-486/$1.tar" -T -; }
lauf() { n=$1; shift; echo "$(date +%T) $n $(git rev-parse --short HEAD)"; env "$@" bash tools/repo/gradle.sh test >"/tmp/slice-486/$n.log" 2>&1; echo "Exit $?"; grep 'Stichprobe ' "/tmp/slice-486/$n.log"; bash tools/repo/coverage-check.sh >"/tmp/slice-486/$n.cov" 2>&1; echo "coverage Exit $?; fremd $(grep -c fremde-kennung /tmp/slice-486/$n.cov)"; git status --short | head; klassen "$n"; }
S=STICHPROBE=test-referenzanwendung-jdk21
lauf 1-alt-frisch A=1; git checkout -q -- stempel; git clean -fdq stempel
git checkout -q b049d1788 || exit 1
lauf 2-neu-inkrementell A=1; git diff >/tmp/slice-486/2.diff; git checkout -q -- stempel
find . -path ./.cache-gradle -prune -o -type d -name build -print | grep -v '/src/' | xargs rm -rf
lauf 3-neu-frisch $S; git diff >/tmp/slice-486/3.diff; git checkout -q -- stempel
lauf 4-gleich $S; git diff >/tmp/slice-486/4.diff; git checkout -q -- stempel
lauf 5-gleich $S; git diff >/tmp/slice-486/5.diff
echo fertig
