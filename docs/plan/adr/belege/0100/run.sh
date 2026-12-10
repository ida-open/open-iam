#!/usr/bin/env bash
# Probe zu ADR-0100: Welche JaCoCo-Artefakte loest Gradle mit --offline --dependency-verification strict gegen
# gradle/verification-metadata.xml des Repos auf? Baut in einem leeren Verzeichnis ein Projekt ohne Quellen, kopiert
# Wrapper und verification-metadata.xml und fragt je Task eine Koordinate ab. Gradle-User-Home und JDK 21 wie
# tools/repo/gradle.sh; kein Netz (HTTP und HTTPS auf einen geschlossenen Port). Aufruf: run.sh <repo> <arbeitsverzeichnis>
set -uo pipefail
repo="$(cd "$1" && pwd)"
work="$2"
[ ! -e "$work" ] || { echo "run.sh: $work existiert" >&2; exit 2; }
mkdir -p "$work/gradle"
cp "$repo/gradle/verification-metadata.xml" "$work/gradle/"
cp -r "$repo/gradle/wrapper" "$work/gradle/"
cp "$repo/gradlew" "$work/"
echo 'rootProject.name = "probe"' >"$work/settings.gradle.kts"
cat >"$work/build.gradle.kts" <<'KTS'
repositories { mavenCentral() }
fun probe(name: String, coord: String) = tasks.register(name) {
    val cfg = configurations.detachedConfiguration(dependencies.create(coord))
    doLast { cfg.files.forEach { println("$name: ${it.name}") } }
}
probe("agent", "org.jacoco:org.jacoco.agent:0.8.15")
probe("core", "org.jacoco:org.jacoco.core:0.8.15")
probe("report", "org.jacoco:org.jacoco.report:0.8.15")
probe("ant", "org.jacoco:org.jacoco.ant:0.8.15")
KTS
tools="$(cd -P "$repo/.harness/state/tools" && pwd)"
export GRADLE_USER_HOME="$tools/gradle"
JAVA_HOME="$(ls -d "$tools"/jdk21-*)"
export JAVA_HOME
unset JAVA_OPTS JAVA_TOOL_OPTIONS JDK_JAVA_OPTIONS _JAVA_OPTIONS
export GRADLE_OPTS="-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=1 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=1"
echo "Stand: $(git -C "$repo" rev-parse --short HEAD), $(date -u +%Y-%m-%dT%H:%MZ)"
echo "Im Cache unter org.jacoco: $(cd "$GRADLE_USER_HOME/caches/modules-2/files-2.1/org.jacoco" && ls | tr '\n' ' ')"
for task in agent core report ant; do
	echo "== $task"
	"$work/gradlew" -p "$work" --no-daemon --console=plain --offline --dependency-verification strict -q "$task" 2>&1 |
		grep -v -e '^[[:space:]]*$' -e 'docs.gradle.org' -e '^\* Try:' -e '^> Run with' -e '^> Get more' -e '^BUILD FAILED' -e 'Open this report'
	echo "Exit ${PIPESTATUS[0]}"
done
