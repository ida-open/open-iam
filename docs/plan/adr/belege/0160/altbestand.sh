#!/usr/bin/env bash
# Altbestand: inkrementell erzeugtes build/, dann die Einstellung in drei Stufen darueber. Welche loest die Uebersetzung aus?
export LC_NUMERIC=C
cd /tmp/slice-486/kopie || exit 1
W=/tmp/slice-486/altbestand; mkdir -p "$W"
T=$(cd -P .harness/state/tools && pwd) || exit 1
J21=$(ls -d "$T"/jdk21-* | head -1); J25=$(ls -d "$T"/jdk25-* | head -1)
export JAVA_HOME=$J21 GRADLE_USER_HOME=$PWD/.cache-gradle
sauber() { find . -path ./.cache-gradle -prune -o -type d -name build -print | grep -v '/src/' | xargs rm -rf; rm -rf .gradle .kotlin; }
ueb() {
  ./gradlew -p "$PWD" --no-daemon --console=plain "-Dorg.gradle.java.installations.paths=$J21,$J25" -Pkotlin.compiler.execution.strategy=in-process --offline --dependency-verification strict classes >"$W/$1.log" 2>&1
  local e=$?
  find . -path './.cache-gradle' -prune -o -path '*/build/classes/*/main/*' -name '*.class' -print0 | LC_ALL=C sort -z | xargs -0 sha256sum >"$W/$1.klassen"
  printf '%s Stand=%s Exit=%s :blf-engine:compileKotlin=%s compileJava=%s Uebersetzungen aktuell=%s ausgefuehrt=%s\n' "$1" "$(git rev-parse --short HEAD)" "$e" \
    "$(grep -E '^> Task :blf-engine:compileKotlin( |$)' "$W/$1.log" | sed 's/.*compileKotlin *//;s/^$/ausgefuehrt/')" "$(grep -E '^> Task :blf-engine:compileJava( |$)' "$W/$1.log" | sed 's/.*compileJava *//;s/^$/ausgefuehrt/')" \
    "$(grep -cE '^> Task :[a-z-]+:compile(Kotlin|Java) UP-TO-DATE$' "$W/$1.log")" "$(grep -cE '^> Task :[a-z-]+:compile(Kotlin|Java)$' "$W/$1.log")"; }
git checkout -q -f 7850d3dad && git clean -fdq stempel || exit 1
sauber; ueb 0-alt
git checkout -q b049d1788 || exit 1; ueb 1-folge
echo 'kotlin.incremental=false' >>gradle.properties; ueb 2-eigenschaft
B=build-logic/src/main/kotlin/openiam.library.gradle.kts
printf '\ntasks.compileJava { options.isIncremental = false }\n' >>$B; ueb 3-build-logic
printf '\ntasks.compileJava { inputs.property("openiam.inkrementell", false) }\ntasks.compileKotlin { inputs.property("openiam.inkrementell", false) }\n' >>$B; ueb 4-eingang
sauber; ueb 5-frisch
for n in 1-folge 2-eigenschaft 3-build-logic 4-eingang; do echo "Vergleich $n / 5-frisch: $(diff "$W/$n.klassen" "$W/5-frisch.klassen" | grep -c '^>') abweichende Klassen von $(wc -l <"$W/5-frisch.klassen")"; done
git checkout -q -f; echo fertig
