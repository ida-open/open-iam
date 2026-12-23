#!/usr/bin/env bash
# Gegenprobe: Uebersetzung alt -> neu ohne Loeschen gegen frisch, je mit und ohne inkrementellen Kotlin-Lauf.
cd /tmp/slice-486/kopie || exit 1
until grep -q '^fertig' /tmp/slice-486/probe.txt; do sleep 10; done
W=/tmp/slice-486/gegen; mkdir -p "$W"
T=$(cd -P .harness/state/tools && pwd) || exit 1
J21=$(ls -d "$T"/jdk21-* | head -1); J25=$(ls -d "$T"/jdk25-* | head -1)
export JAVA_HOME=$J21 GRADLE_USER_HOME=$PWD/.cache-gradle
sauber() { find . -path ./.cache-gradle -prune -o -type d -name build -print | grep -v '/src/' | xargs rm -rf; rm -rf .gradle .kotlin; }
klassen() { find . -path './.cache-gradle' -prune -o -path '*/build/classes/*/main/*' -name '*.class' -print0 | LC_ALL=C sort -z | xargs -0 sha256sum >"$W/$1.klassen"; }
ueb() { # name inkrementell
  local a; a=$(date +%s.%N)
  ./gradlew -p "$PWD" --no-daemon --console=plain "-Dorg.gradle.java.installations.paths=$J21,$J25" -Pkotlin.compiler.execution.strategy=in-process "-Pkotlin.incremental=$2" --offline --dependency-verification strict classes >"$W/$1.log" 2>&1
  local e=$?; printf '%s inkrementell=%s Stand=%s Exit=%s Sekunden=%.0f\n' "$1" "$2" "$(git rev-parse --short HEAD)" "$e" "$(echo "$(date +%s.%N) - $a" | bc)"
  klassen "$1"; }
git checkout -q -f 7850d3dad && git clean -fdq stempel || exit 1
for i in true false; do
  git checkout -q 7850d3dad; sauber; ueb "alt-$i" $i
  git checkout -q b049d1788; ueb "folge-$i" $i
  ueb "nichts-$i" $i
  sauber; ueb "frisch-$i" $i
done
for p in "folge-true frisch-true" "folge-false frisch-false" "frisch-true frisch-false"; do set -- $p
  echo "Vergleich $1 / $2: $(diff "$W/$1.klassen" "$W/$2.klassen" | grep -c '^>') abweichende Klassen von $(wc -l <"$W/$2.klassen")"; done
echo gegenfertig
