#!/usr/bin/env bash
# lokaler-stempel.sh — lokaler Stempel von make build-tools-verify und make docs-check-host: Merkmal bilden,
# vergleichen, schreiben (SPEC-513 Anm. 6 Nr. 11; ADR-0211).
# Aufruf: lokaler-stempel.sh vorher <pruefung>             (vor dem Lauf der Pruefung)
#         lokaler-stempel.sh nachher <pruefung> <merkmal>  (allein nach ihrem Exit 0)
# <pruefung>: build-tools-verify | docs-check-host.
# Zusage: vorher endet mit 0 und nennt auf stdout die Uebernahme, wenn .harness/state/lokaler-stempel/<pruefung> das
# Merkmal des Arbeitsbaums traegt. Sonst entfernt es diesen Stempel, endet mit 1 und gibt auf stdout das Merkmal aus;
# leer heisst: Es liess sich nicht bilden. nachher schreibt den Stempel allein, wenn das Merkmal weiter <merkmal> ist,
# und endet immer mit 0: Der Exit der Pruefung haengt nicht am Stempel.
# Kopplung: Liest eine Pruefung eine weitere Datei, kommt sie in merkmal_build_tools; das Merkmal der Dokumente ist der
# ganze Arbeitsbaum. Aufrufer: tools/repo/build-tools-verify.sh und tools/repo/d-check-gestempelt.sh.
# Grenze: Ein Werkzeug mit anderem Inhalt bei gleichem Namen, gleicher Groesse und gleichen Zeiten, eine Aenderung
# ausserhalb der Werkzeugverzeichnisse, eine von git ignorierte Datei, die ein Dokument verlinkt oder d-check liest, und
# den Wegfall eines verlinkten Verzeichnisses ohne versionierte und ohne neue, nicht ignorierte Datei sieht er nicht.
set -uo pipefail
export LC_ALL=C

root="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)" && cd "$root" || exit 1
FORMAT=1

melden() { echo "lokaler-stempel: $*" >&2; }

# repo_dateien <pfad>...: je Datei Modus und Pfad, dann Pruefsumme und Pfad; ein fehlender Pfad steht als fehlend da.
repo_dateien() {
	local pfad
	local -a da=()
	for pfad in "$@"; do
		if [ -e "$pfad" ] || [ -L "$pfad" ]; then da+=("$pfad"); else printf 'fehlt %s\0' "$pfad"; fi
	done
	stat --printf '%f %n\0' -- "${da[@]}" && sha256sum -z -- "${da[@]}"
}

# dateien_unter <verzeichnis>: setzt UNTER auf jede Datei darunter, leer ohne das Verzeichnis.
dateien_unter() {
	UNTER=()
	[ -e "$1" ] || return 0
	mapfile -d '' UNTER < <(find -L "$1" -type f -print0 | sort -z) && wait "$!"
}

# ablage <verzeichnis>: der aufgeloeste Pfad und je Eintrag Art, Rechte, Groesse, Aenderungszeit, Zeit der
# Statusaenderung und Name; ein Unterverzeichnis steht mit Art, Rechten und Name da.
ablage() {
	local pfad
	pfad="$(readlink -e -- "$1")" || { printf 'fehlt %s\0' "$1" && return 0; }
	printf 'ablage %s %s\0' "$1" "$pfad" &&
		find "$pfad" -type d -printf '%y %m %P\0' -o -printf '%y %m %s %T@ %C@ %P\0' | sort -z
}

merkmal_build_tools() {
	local tools name version rest dist pfad
	local -a dateien=(tools/repo/build-tools-verify.sh tools/repo/lokaler-stempel.sh tools/repo/tool-pins.txt
		tools/repo/gradle.sh gradlew gradle/jvm-targets.properties gradle/gradle-daemon-jvm.properties
		gradle.properties)
	for pfad in gradle/wrapper .mvn; do
		dateien_unter "$pfad" || return 1
		dateien+=("${UNTER[@]}")
	done
	repo_dateien "${dateien[@]}" || return 1
	tools="$(readlink -e .harness/state/tools)" || return 1
	while IFS='|' read -r name version rest || [ -n "$name" ]; do
		case "$name" in '' | '#'*) continue ;; esac
		ablage "$tools/$name-$version" || return 1
	done <tools/repo/tool-pins.txt
	dist="$(sed -n 's|^distributionUrl=.*/\([^/]*\)\.zip$|\1|p' gradle/wrapper/gradle-wrapper.properties)"
	[ -n "$dist" ] || return 1
	ablage ".cache-gradle/wrapper/dists/$dist" || return 1
	[ ! -L .cache-gradle ] || printf 'verweis .cache-gradle\0'
	for pfad in .cache-gradle/init.gradle .cache-gradle/init.gradle.kts .cache-gradle/gradle.properties \
		.cache-gradle/init.d/*; do
		[ ! -e "$pfad" ] && [ ! -L "$pfad" ] || printf 'abgewiesen %s\0' "$pfad"
	done
}

# git_menge: jede versionierte und jede neue, nicht ignorierte Datei, je einmal; git sucht sein Repository am
# Arbeitsbaum, nicht in der Umgebung des Aufrufers (Push-Hook).
git_menge() {
	local namen name
	namen="$(git rev-parse --local-env-vars)" || return 1
	while IFS= read -r name; do unset "$name"; done <<<"$namen"
	unset GIT_LITERAL_PATHSPECS GIT_GLOB_PATHSPECS GIT_NOGLOB_PATHSPECS GIT_ICASE_PATHSPECS
	git ls-files -co --exclude-standard -z | sort -zu
}

# merkmal_docs: Ein Verzeichnis in der Menge ist ein eigenes git-Repository; seine Dateien nennt git nicht, d-check
# liest sie. Das Merkmal ist dann nicht bildbar.
merkmal_docs() {
	local pfad
	local -a menge=() da=() inhalt=()
	mapfile -d '' menge < <(git_menge) && wait "$!" && [ "${#menge[@]}" -gt 0 ] || return 1
	for pfad in "${menge[@]}"; do
		if [ -L "$pfad" ]; then
			da+=("$pfad")
			printf 'verweis %s %s\0' "$pfad" "$(readlink -- "$pfad")"
		elif [ -d "$pfad" ]; then
			return 1
		elif [ -e "$pfad" ]; then
			da+=("$pfad")
			case "$pfad" in stempel/*) continue ;; esac
			inhalt+=("$pfad")
		fi
	done
	printf '%s\0' "${da[@]}" | xargs -0 stat --printf '%f %n\0' -- || return 1
	printf '%s\0' "${inhalt[@]}" .harness/state/bin/d-check | xargs -0 sha256sum -z --
}

# merkmal: setzt MERKMAL auf die Pruefsumme ueber Format, Pruefung und Angaben; leer, wenn eine sich nicht lesen laesst.
merkmal() {
	MERKMAL="$({ printf '%s %s\0' "$FORMAT" "$pruefung" && "$angaben"; } | sha256sum)" || MERKMAL=""
	MERKMAL="${MERKMAL%% *}"
	[[ "$MERKMAL" =~ ^[0-9a-f]{64}$ ]] || MERKMAL=""
}

# inhalt <merkmal>: der ganze Stempel.
inhalt() { printf 'format %s\npruefung %s\nmerkmal %s\nergebnis PASS\n' "$FORMAT" "$pruefung" "$1"; }

vorher() {
	merkmal
	if [ -n "$MERKMAL" ] && inhalt "$MERKMAL" | cmp -s - "$stempel"; then
		echo "$pruefung: uebernommen PASS (${stempel}, $MERKMAL)"
		return 0
	fi
	rm -f -- "$stempel" || melden "$stempel laesst sich nicht entfernen"
	[ -n "$MERKMAL" ] || melden "$pruefung: Merkmal nicht bildbar, die Pruefung faehrt ohne Stempel"
	printf '%s\n' "$MERKMAL"
	return 1
}

nachher() {
	local neu
	[ -n "$1" ] || return 0
	merkmal
	if [ "$MERKMAL" != "$1" ]; then
		melden "$pruefung: Merkmal waehrend des Laufs geaendert, kein Stempel"
		return 0
	fi
	mkdir -p "${stempel%/*}" && neu="$(mktemp "$stempel.XXXXXX")" && inhalt "$1" >"$neu" && mv -fT "$neu" "$stempel" ||
		melden "$stempel laesst sich nicht schreiben"
	return 0
}

pruefung="${2:-}"
case "$pruefung" in
build-tools-verify) angaben=merkmal_build_tools ;;
docs-check-host) angaben=merkmal_docs ;;
*) melden "fremde Pruefung: $pruefung" && exit 1 ;;
esac
stempel=".harness/state/lokaler-stempel/$pruefung"
case "${1:-}" in
vorher) vorher ;;
nachher) nachher "${3:-}" ;;
*) melden "Aufruf: lokaler-stempel.sh vorher|nachher <pruefung> [<merkmal>]" && exit 1 ;;
esac
