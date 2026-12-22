#!/usr/bin/env bash
# messlauf.sh — ein Lauf `make -j1 --trace gates` in einem Klon mit fester Stichprobe, jede Ausgabezeile mit
# Zeitstempel, Fremdlast alle 15 s. Aufruf: messlauf.sh <klon> <ausgabeverzeichnis> <name>
# Schreibt <name>.log (Sekunden seit Beginn, Tab, Zeile), <name>.last (Zeit, Last, freier Speicher, fremde make) und
# <name>.kopf (Commit, Beginn, Ende, Exit).
set -euo pipefail
klon="$1" aus="$2" name="$3"
cd "$klon"
export STICHPROBE="${STICHPROBE:-test-blf-catalog-jdk21,test-blf-rules-jdk21}" TZ=UTC
stempel_zeit() {
	local LC_ALL=C z t0="$1" t
	while IFS= read -r z; do
		t="$EPOCHREALTIME"
		printf '%d.%03d\t%s\n' "$((((${t/./} - t0)) / 1000000))" "$((((${t/./} - t0) / 1000) % 1000))" "$z"
	done
}
beginn="$(LC_ALL=C; echo "${EPOCHREALTIME/./}")"
(
	while :; do
		printf '%s\t%s\t%s\t%s\n' "$(date +%T)" "$(cut -d ' ' -f 1-3 /proc/loadavg)" \
			"$(awk '/MemAvailable/ { printf "%d MiB", $2 / 1024 }' /proc/meminfo)" \
			"$(for p in $(pgrep -x make); do d="$(readlink "/proc/$p/cwd" 2>/dev/null || true)"; [ "$d" = "$klon" ] || printf '%s;' "${d##*/}"; done)"
		sleep 15
	done
) >"$aus/$name.last" &
last=$!
trap 'kill "$last" 2>/dev/null || true' EXIT
printf 'commit %s\nstichprobe %s\nbeginn %s\n' "$(git rev-parse HEAD)" "$STICHPROBE" "$(date +'%F %T')" >"$aus/$name.kopf"
rc=0
{ systemd-run --user --scope -q -p MemoryMax=5G timeout 80m env LC_ALL=de_DE.UTF-8 make -j1 --trace gates 2>&1 || echo "messlauf-exit $?"; } |
	stempel_zeit "$beginn" >"$aus/$name.log"
rc="$(sed -n 's/^[0-9.]*\tmesslauf-exit //p' "$aus/$name.log")"
printf 'ende %s\nexit %s\n' "$(date +'%F %T')" "${rc:-0}" >>"$aus/$name.kopf"
