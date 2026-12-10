#!/bin/bash
set -u
W=<wegwerfkopie>; S=<scratchpad>; L=$S/cov/run.log
cd <repo> && git worktree add -q --detach $W HEAD || exit 1
cd $W
export GRADLE_USER_HOME=<werkzeuge>/gradle JAVA_HOME=<werkzeuge>/jdk21-21.0.13.1
unset GRADLE_OPTS JAVA_OPTS JAVA_TOOL_OPTIONS
G="./gradlew --no-daemon --dependency-verification lenient --console=plain -Dorg.gradle.java.installations.paths=<werkzeuge>/jdk21-21.0.13.1,<werkzeuge>/jdk25-25.0.5.1 -Pkotlin.compiler.execution.strategy=in-process"
$G testClasses > $S/cov/warm.log 2>&1; echo "warm exit=$?" >> $L
$G -I $S/cov/jacoco.init.gradle.kts :blf-api:dependencies --configuration jacocoAgent > $S/cov/fetch.log 2>&1; echo "fetch exit=$?" >> $L
s=$(date +%s); $G --continue test > $S/cov/base.log 2>&1; echo "base exit=$? sek=$(( $(date +%s)-s ))" >> $L
find . -path '*/build/test-results/test' -type d -prune -exec rm -rf {} +
s=$(date +%s); $G --continue -I $S/cov/jacoco.init.gradle.kts test > $S/cov/jacoco.log 2>&1; echo "jacoco exit=$? sek=$(( $(date +%s)-s ))" >> $L
find . -path '*/build/reports/jacoco/test/jacocoTestReport.xml' > $S/cov/reports.txt
echo done >> $L
