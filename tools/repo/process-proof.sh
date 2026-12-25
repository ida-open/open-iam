#!/usr/bin/env bash
# Die tatsächlichen Main-Quellen und Klassen kommen aus Gradle; die Sollformen sind eingecheckt.
set -euo pipefail
root="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"
program="$root/tools/repo/process-proof"
report="$root/build/reports/process-proof"
input="$root/build/process-proof-input.tsv"

unset JAVA_TOOL_OPTIONS JDK_JAVA_OPTIONS _JAVA_OPTIONS
mkdir -p "$report"
for old in "$report"/jdk*; do
    if [ -d "$old" ]; then
        rm -f -- "$old"/{actual.tsv,findings.txt,neutral-findings.txt,neutral-forms.txt,expression-neutral-findings.txt,expression-neutral-forms.txt,authority-findings.txt,selection-findings.txt,selection-neutral-findings.txt,source-shapes.txt,jvm-bodies.txt}
    fi
done
rm -f -- "$input"
bash "$root/tools/repo/gradle.sh" process-proof-inputs || exit 2
[ -s "$input" ] || exit 2
supported="$(sed -n 's/^supported=//p' "$root/gradle/jvm-targets.properties")"
[ -n "$supported" ] || exit 2
IFS=, read -r -a jdks <<<"$supported"
result=0
for major in "${jdks[@]}"; do
    pin="$(awk -F'|' -v tool="jdk$major" '$1 == tool { print $2 }' "$root/tools/repo/tool-pins.txt")"
    [ -n "$pin" ] || exit 2
    jdk="$root/.harness/state/tools/jdk$major-$pin"
    if [ ! -x "$jdk/bin/java" ] || [ ! -x "$jdk/bin/javac" ] || [ ! -x "$jdk/bin/javap" ]; then exit 2; fi
    out="$report/jdk$major"
    mkdir -p "$out"
    classes="$(mktemp -d)"
    if ! "$jdk/bin/javac" -encoding UTF-8 -proc:none --release 21 -d "$classes" "$program"/*.java; then
        rm -rf -- "$classes"
        exit 2
    fi
    status=0
    "$jdk/bin/java" -Xmx768m -cp "$classes" ProcessProofFitness "$input" "$program" \
        "$program/fixtures" "$out" || status=$?
    rm -rf -- "$classes"
    if [ "$status" -gt "$result" ]; then result="$status"; fi
done
exit "$result"
