#!/usr/bin/env bash
# build-tools-verify.sh — vergleicht die gepinnten Build-Werkzeuge mit ihrem Pin.
# Zusage: Exit 0 nur, wenn jeder Eintrag von tools/repo/tool-pins.txt unter .harness/state/tools/<name>-<version> liegt
# und genau die gepinnte Version meldet (ganze Zeichenkette) und der Wrapper die Gradle-Version startet, die
# distributionUrl nennt. Das Soll stammt allein aus diesen beiden Pin-Stellen. Nichts kommt aus dem Netz.
# Bei unveraendertem Merkmal uebernimmt es sein letztes gruenes Ergebnis mit Exit 0, ohne ein Werkzeug zu starten
# (tools/repo/lokaler-stempel.sh, ADR-0211).
# Exit 1: ein Werkzeug fehlt, meldet eine andere Version oder hat hier keinen Pruefweg, oder gradle.sh bricht ab.
# Exit 2: die Verknuepfung oder die Pin-Datei fehlt, hat keinen Eintrag oder eine Zeile in falscher Form.
# Kopplung: .viper.sh legt die Verzeichnisse an; ein neuer Name in der Pin-Datei braucht in `reported` einen Pruefweg.
# Liest dieses Skript eine weitere Datei, kommt sie in merkmal_build_tools von lokaler-stempel.sh.
# Grenze: geprueft wird die Ablage im Werkzeugverzeichnis, nicht, was im PATH liegt.
set -euo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
pins="$root/tools/repo/tool-pins.txt"

die() {
	echo "build-tools-verify: $*" >&2
	exit 2
}

# Kein Merkmal oder kein Stempel heisst fahren; merkmal traegt dann, was nach Exit 0 gestempelt wird.
if merkmal="$(bash "$root/tools/repo/lokaler-stempel.sh" vorher build-tools-verify)"; then
	echo "$merkmal"
	exit 0
fi

[ -r "$pins" ] || die "Pin-Datei fehlt: $pins"
tools="$(cd -P "$root/.harness/state/tools" 2>/dev/null && pwd)" ||
	die "$root/.harness/state/tools fehlt oder zeigt ins Leere — binde die bereitgestellte gepinnte Werkzeugablage ein"

# Optionen und Startdateien der Umgebung aendern die Ausgabe oder die benutzte JDK.
unset JAVA_TOOL_OPTIONS JDK_JAVA_OPTIONS _JAVA_OPTIONS MAVEN_OPTS MAVEN_ARGS
export MAVEN_SKIP_RC=true

findings=0
finding() {
	echo "build-tools-verify: $*" >&2
	findings=1
}

# reported <name> <verzeichnis>: die gemeldete Version, leer wenn keine lesbar ist. Exit 1: kein Pruefweg.
maven_jdk=""
reported() {
	case "$1" in
	jdk*) "$2/bin/java" -version 2>&1 | sed -n 's/^openjdk version "\([^"]*\)".*/\1/p' || true ;;
	maven) JAVA_HOME="$maven_jdk" "$2/bin/mvn" -B -version 2>/dev/null | sed -n 's/^.*Apache Maven \([^ ]*\).*/\1/p' || true ;;
	shellcheck) "$2/shellcheck" --version 2>/dev/null | sed -n 's/^version: //p' || true ;;
	bats) "$2/bin/bats" --version 2>/dev/null | sed -n 's/^Bats //p' || true ;;
	*) return 1 ;;
	esac
}

entries=0
while IFS='|' read -r name version url sum rest || [ -n "$name" ]; do
	case "$name" in '' | '#'*) continue ;; esac
	{ [ -n "$version" ] && [ -n "$url" ] && [ -n "$sum" ] && [ -z "$rest" ]; } ||
		die "Zeile nicht in der Form name|version|adresse|sha256: $name"
	entries=$((entries + 1))
	dir="$tools/$name-$version"
	# Maven laeuft auf der ersten gepinnten JDK, wie .viper.sh.
	case "$name" in jdk*) [ -n "$maven_jdk" ] || maven_jdk="$dir" ;; esac
	if ! reported "$name" /nonexistent >/dev/null 2>&1; then
		finding "$name: kein Pruefweg"
	elif [ ! -d "$dir" ]; then
		finding "$name $version fehlt unter $dir — pruefe die bereitgestellte gepinnte Werkzeugablage"
	else
		have="$(reported "$name" "$dir")"
		if [[ "$name" == jdk* ]]; then
			if [ ! -x "$dir/bin/javap" ] || [ "$("$dir/bin/javap" -version 2>/dev/null)" != "$version" ]; then
				finding "$name: javap fehlt oder meldet eine abweichende Version"
			fi
			if [ ! -x "$dir/bin/javac" ] || [ "$("$dir/bin/javac" -version 2>/dev/null)" != "javac $version" ]; then
				finding "$name: javac fehlt oder meldet eine abweichende Version"
			fi
		fi
		if [ "$have" = "$version" ]; then
			echo "build-tools-verify: $name $have"
		else
			finding "$name meldet '$have', gepinnt ist '$version'"
		fi
	fi
done <"$pins"
[ "$entries" -gt 0 ] || die "Pin-Datei ohne Eintrag: $pins"

properties="$root/gradle/wrapper/gradle-wrapper.properties"
expected="$(sed -n 's|^distributionUrl=.*/gradle-\(.*\)-[a-z]*\.zip$|\1|p' "$properties")"
[ -n "$expected" ] || die "distributionUrl ohne lesbare Version: $properties"
if output="$(bash "$root/tools/repo/gradle.sh" version 2>&1)"; then
	have="$(sed -n 's/^Gradle \([^ ]*\)$/\1/p' <<<"$output")"
	if [ "$have" = "$expected" ]; then
		echo "build-tools-verify: gradle $have"
	else
		finding "gradle meldet '$have', distributionUrl nennt '$expected'"
	fi
else
	detail="$(grep -m1 -E '^gradle\.sh:|^Downloading|Exception' <<<"$output" || true)"
	case "$detail" in
		*' — ./.viper.sh' | *' — make build-fetch')
			detail="${detail% — *} — pruefe die bereitgestellte gepinnte Werkzeugablage"
			;;
	esac
	finding "gradle startet nicht: $detail"
fi

[ "$findings" -eq 0 ] || exit 1
bash "$root/tools/repo/lokaler-stempel.sh" nachher build-tools-verify "$merkmal"
