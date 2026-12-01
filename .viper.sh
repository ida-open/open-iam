#!/usr/bin/env bash
# .viper.sh — richtet einen Rechner (Linux x86_64) mit den gepinnten Werkzeugen ein.
# Zusage: Exit 0 nur, wenn jedes Werkzeug aus tools/repo/tool-pins.txt ueber seine Verknuepfung in ~/.local/bin
# die gepinnte Version meldet, kein anderes Programm im PATH sie verdeckt und, sofern es das Target dcheck-fetch
# gibt, das abgelegte d-check die Version aus d-check.mk hat. Fremde Dateien in ~/.local/bin bleiben unberuehrt.
# Im Klon zeigt .harness/state/tools auf das Werkzeugverzeichnis, und was der Build bezieht, liegt darunter
# (`make build-fetch`). Kein Aufruf danach braucht eine Variable aus der Shell, in der dieses Skript lief.
# Der Traeger aus dem gepinnten Release liegt (`make traeger-fetch`, Pruefsumme dort), das Image von a-check unter
# seinem Digest (`make a-check-fetch`).
# In einem git-Arbeitsbaum ist danach der commit-msg-Hook aktiv (`make hooks-install`).
# Kopplung: Pins in tools/repo/tool-pins.txt; d-check holt `make dcheck-fetch`, den Traeger-Pin fuehrt repo.mk;
# tools/repo/gradle.sh liest .harness/state/tools und darunter die Verzeichnisse jdk<n>-<version>.
# Grenze: git, make, Docker mit Compose werden vorausgesetzt. brew installiert allein ein fehlendes curl.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
pins="${VIPER_PINS:-$root/tools/repo/tool-pins.txt}"
home="${VIPER_HOME:-$HOME/.local/share/open-iam-tools}"
bin="${VIPER_BIN:-$HOME/.local/bin}"
tmp=""
trap '[ -z "$tmp" ] || rm -rf "$tmp"' EXIT

die() {
	echo "viper: $*" >&2
	exit 1
}

[ "$(uname -sm)" = "Linux x86_64" ] || die "Pins gelten fuer Linux x86_64, hier: $(uname -sm)"
for cmd in git make docker tar sha256sum; do
	command -v "$cmd" >/dev/null 2>&1 || die "$cmd fehlt (Voraussetzung)"
done
docker compose version >/dev/null 2>&1 || die "'docker compose' fehlt (Voraussetzung)"
if ! command -v curl >/dev/null 2>&1; then
	command -v brew >/dev/null 2>&1 || die "curl und brew fehlen"
	brew install curl
fi
[ -r "$pins" ] || die "Pin-Datei fehlt: $pins"
mkdir -p "$home" "$bin"
home="$(cd "$home" && pwd)"

# version_of <name> <verzeichnis>: die gemeldete Version, leer wenn keine lesbar ist.
version_of() {
	case "$1" in
	jdk*) "$2/bin/java" -version 2>&1 | sed -n 's/^openjdk version "\([^"]*\)".*/\1/p' ;;
	maven) JAVA_HOME="$java_home" "$2/bin/mvn" -B -version 2>/dev/null | sed -n 's/^.*Apache Maven \([0-9][0-9.]*\).*/\1/p' ;;
	shellcheck) "$2/shellcheck" --version | sed -n 's/^version: //p' ;;
	bats) "$2/bin/bats" --version | sed -n 's/^Bats //p' ;;
	*) die "kein Versionsweg fuer $1" ;;
	esac 2>/dev/null || true
}

# link <programm> <name>: legt $bin/<name> an; ersetzt allein eine Verknuepfung, die in $home zeigt.
link() {
	local at="$bin/$2"
	if [ -e "$at" ] || [ -L "$at" ]; then
		case "$(readlink "$at" || true)" in
		"$home"/*) ;;
		*) die "$at gehoert nicht diesem Skript und wird nicht ueberschrieben" ;;
		esac
	fi
	ln -sfn "$1" "$at"
}

# linked_version <name>: die Version, die der Aufruf ueber $bin ohne JAVA_HOME meldet.
linked_version() {
	local run=(env -u JAVA_HOME "PATH=$bin:$PATH" "$bin/$1")
	case "$1" in
	java) "${run[@]}" -version 2>&1 | sed -n 's/^openjdk version "\([^"]*\)".*/\1/p' ;;
	mvn) "${run[@]}" -B -version 2>/dev/null | sed -n 's/^.*Apache Maven \([0-9][0-9.]*\).*/\1/p' ;;
	shellcheck) "${run[@]}" --version | sed -n 's/^version: //p' ;;
	bats) "${run[@]}" --version | sed -n 's/^Bats //p' ;;
	esac 2>/dev/null || true
}

java_home=""
checks=()
while IFS='|' read -r name version url sum; do
	case "$name" in '' | '#'*) continue ;; esac
	case "$name" in jdk* | maven | shellcheck | bats) ;; *) die "unbekanntes Werkzeug in $pins: $name" ;; esac
	dir="$home/$name-$version"
	if [ "$(version_of "$name" "$dir")" = "$version" ]; then
		echo "viper: $name $version vorhanden"
	else
		tmp="$(mktemp -d "$home/.tmp.XXXXXX")"
		echo "viper: $name $version laden"
		curl -fsSL --retry 3 -o "$tmp/archive" "$url" || die "$name: Download gescheitert"
		echo "$sum  $tmp/archive" | sha256sum -c --status || die "$name: Pruefsumme passt nicht, nichts abgelegt"
		mkdir "$tmp/x"
		tar -xzf "$tmp/archive" -C "$tmp/x" --strip-components=1
		rm -rf "$dir"
		mv "$tmp/x" "$dir"
		rm -rf "$tmp"
		tmp=""
		have="$(version_of "$name" "$dir")"
		[ "$have" = "$version" ] || die "$name meldet '$have', gepinnt ist '$version'"
	fi
	case "$name" in
	jdk*)
		# Jede JDK hat den festen Ort $home/<name>; die erste Zeile stellt java und javac.
		ln -sfn "$dir" "$home/$name"
		if [ -z "$java_home" ]; then
			java_home="$dir"
			for tool in java javac jar javadoc; do link "$dir/bin/$tool" "$tool"; done
			checks+=("java $version")
		fi
		;;
	maven)
		link "$dir/bin/mvn" mvn
		checks+=("mvn $version")
		;;
	shellcheck)
		link "$dir/shellcheck" shellcheck
		checks+=("shellcheck $version")
		;;
	bats)
		link "$dir/bin/bats" bats
		checks+=("bats $version")
		;;
	esac
done <"$pins"

for entry in "${checks[@]}"; do
	read -r tool version <<<"$entry"
	have="$(linked_version "$tool")"
	[ "$have" = "$version" ] || die "$bin/$tool meldet '$have', gepinnt ist '$version'"
done

case ":$PATH:" in
*":$bin:"*)
	for entry in "${checks[@]}"; do
		read -r tool version <<<"$entry"
		first="$(command -v "$tool" || true)"
		[ "$first" = "$bin/$tool" ] || die "$tool wird verdeckt von $first; $bin muss im PATH davor stehen"
	done
	;;
*) echo "viper: $bin steht noch nicht im PATH: neu anmelden oder eintragen" >&2 ;;
esac
if [ -n "${JAVA_HOME:-}" ] && [ "$(readlink -f "$JAVA_HOME")" != "$(readlink -f "$java_home")" ]; then
	echo "viper: JAVA_HOME zeigt auf $JAVA_HOME und geht der Verknuepfung vor" >&2
fi

if make -C "$root" -n dcheck-fetch >/dev/null 2>&1; then
	make -C "$root" dcheck-fetch
	image="$(sed -n 's/^DCHECK_IMAGE ?= //p' "$root/d-check.mk")"
	"$root/.harness/state/bin/d-check" --print-mk | grep -qxF "DCHECK_IMAGE ?= $image" ||
		die "abgelegtes d-check ist nicht $image"
	echo "viper: d-check passt zu $image"
else
	echo "viper: d-check uebersprungen, Target dcheck-fetch fehlt" >&2
fi

# Den Traeger brauchen `make archive-welle`, `make span-report` und die Erfassung.
make -C "$root" traeger-fetch

# Das Image von a-check braucht `make architecture-check`; Digest in a-check.mk.
make -C "$root" a-check-fetch

# core.hooksPath ist Einstellung des Klons und kommt nicht mit ihm.
if git -C "$root" rev-parse --git-dir >/dev/null 2>&1; then
	make -C "$root" hooks-install
else
	echo "viper: kein git-Arbeitsbaum, commit-msg-Hook nicht aktiviert" >&2
fi

# Ueber diese Verknuepfung findet tools/repo/gradle.sh die JDKs; build-fetch legt die Gradle-Caches darunter ab.
# Der Schritt steht zuletzt: er holt und uebersetzt, und sein Scheitern laesst die uebrige Einrichtung bestehen.
mkdir -p "$root/.harness/state"
ln -sfn "$home" "$root/.harness/state/tools"
make -C "$root" build-fetch

echo "viper: fertig. Werkzeuge verknuepft in $bin"
