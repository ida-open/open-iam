#!/usr/bin/env bash
# gradle.sh — ruft den Gradle-Wrapper mit den gepinnten JDKs auf. Aufruf: gradle.sh test|fetch|checksums
# Zusage: Die Werkzeuge findet der Aufruf ohne Umgebungsvariable ausser PATH. Alles folgt aus der Verknuepfung
# .harness/state/tools, die .viper.sh im Klon anlegt: je JDK `supported` aus gradle/jvm-targets.properties das
# Verzeichnis jdk<n>-<version> mit der Version aus tools/repo/tool-pins.txt, und darin gradle/ als Gradle-User-Home
# (Distribution, Caches, Daemon-Verzeichnis). Gradle laeuft auf der JDK `default`. `test` holt nichts aus dem Netz.
# JAVA_HOME, GRADLE_USER_HOME und VIPER_HOME der Umgebung werden nicht gelesen.
# Exit 2: die Verknuepfung, eine JDK oder die Gradle-Distribution fehlt, oder das Wrapper-JAR passt nicht zu seiner
# Pruefsumme; sonst der Exit-Code von Gradle.
# Kopplung: .viper.sh legt die Verknuepfung und die JDKs unter diesen Namen an und ruft `fetch`.
# Grenze: Geprueft wird das Verzeichnis der gepinnten Version, nicht die Version, die die JDK meldet.
set -euo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
targets="$root/gradle/jvm-targets.properties"
wrapper="$root/gradle/wrapper"

die() {
	echo "gradle.sh: $*" >&2
	exit 2
}

case "${1:-}" in
test) mode=(--offline) ;;
fetch) mode=() ;;
checksums) mode=(--write-verification-metadata sha256) ;;
*) die "Aufruf: gradle.sh test|fetch|checksums" ;;
esac

# Physischer Pfad: die Caches liegen ausserhalb des Repositorys.
tools="$(cd -P "$root/.harness/state/tools" 2>/dev/null && pwd)" ||
	die "$root/.harness/state/tools fehlt oder zeigt ins Leere — ./.viper.sh"
export GRADLE_USER_HOME="$tools/gradle"

# jdk_dir <hauptversion>: das Verzeichnis der gepinnten JDK.
jdk_dir() {
	local version
	version="$(sed -n "s/^jdk$1|\([^|]*\)|.*/\1/p" "$root/tools/repo/tool-pins.txt")"
	[ -n "$version" ] || die "kein Pin jdk$1 in tools/repo/tool-pins.txt"
	[ -x "$tools/jdk$1-$version/bin/java" ] || die "JDK $version fehlt unter $tools/jdk$1-$version — ./.viper.sh"
	echo "$tools/jdk$1-$version"
}

default="$(sed -n 's/^default=//p' "$targets")"
supported="$(sed -n 's/^supported=//p' "$targets")"
[ -n "$default" ] && [ -n "$supported" ] || die "default oder supported fehlt in $targets"

paths=""
IFS=',' read -r -a majors <<<"$supported"
for major in "${majors[@]}"; do
	dir="$(jdk_dir "$major")"
	paths="$paths${paths:+,}$dir"
done
JAVA_HOME="$(jdk_dir "$default")"
export JAVA_HOME

(cd "$wrapper" && sha256sum -c --status gradle-wrapper.jar.sha256) ||
	die "gradle/wrapper/gradle-wrapper.jar passt nicht zu seiner Pruefsumme"

if [ "$1" = test ]; then
	# Ohne abgelegte Distribution laedt der Wrapper sie aus dem Netz, auch mit --offline.
	dist="$(sed -n 's|^distributionUrl=.*/\([^/]*\)\.zip$|\1|p' "$wrapper/gradle-wrapper.properties")"
	compgen -G "$GRADLE_USER_HOME/wrapper/dists/$dist/*/$dist.zip.ok" >/dev/null ||
		die "Gradle-Distribution $dist fehlt unter $GRADLE_USER_HOME — make build-fetch"
fi

# Kein Daemon bleibt stehen, auch kein Kotlin-Daemon: zwei Klone teilen keinen Prozess.
exec "$root/gradlew" -p "$root" --no-daemon --console=plain \
	"-Dorg.gradle.java.installations.paths=$paths" -Pkotlin.compiler.execution.strategy=in-process \
	"${mode[@]}" jvmMatrixTest
