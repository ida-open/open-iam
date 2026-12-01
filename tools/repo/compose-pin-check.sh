#!/usr/bin/env bash
# compose-pin-check.sh — prueft die Images der Testumgebungen auf Digest-Pins (ADR-0063 Nr. 4).
# Zusage: Exit 0 nur, wenn jede Zeile `image:` jeder versionierten Compose-Datei (git ls-files, Name compose*.yaml,
# compose*.yml, docker-compose*.yaml oder docker-compose*.yml) ein Image mit `@sha256:` und 64 Hex-Zeichen nennt.
# Nichts kommt aus dem Netz.
# Exit 1: eine Zeile ohne Digest-Pin; die Ausgabe nennt Datei und Zeile.
# Exit 2: das Verzeichnis ist kein git-Arbeitsbaum.
# Grenze: geprueft wird die Form des Pins, nicht, ob der Digest zum Tag passt oder das Image erreichbar ist; ein Image,
# das ausserhalb einer Compose-Datei steht (Make-Fragment, Dockerfile), sieht die Pruefung nicht.
set -euo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"

files="$(git -C "$root" ls-files -- '*compose*.yaml' '*compose*.yml')" || {
	echo "compose-pin-check: $root ist kein git-Arbeitsbaum" >&2
	exit 2
}

status=0
checked=0
while IFS= read -r file; do
	[ -n "$file" ] || continue
	case "${file##*/}" in
	compose*.yaml | compose*.yml | docker-compose*.yaml | docker-compose*.yml) ;;
	*) continue ;;
	esac
	while IFS= read -r hit; do
		line="${hit%%:*}"
		value="${hit#*:}"
		checked=$((checked + 1))
		if ! printf '%s\n' "$value" | grep -Eq '^[[:space:]]*-?[[:space:]]*image:[[:space:]]*"?[^[:space:]"]+@sha256:[0-9a-f]{64}"?[[:space:]]*(#.*)?$'; then
			echo "$file:$line	image ohne Digest-Pin" >&2
			status=1
		fi
	done < <(grep -nE '^[[:space:]]*-?[[:space:]]*image:' "$root/$file" || true)
done <<<"$files"

echo "compose-pin-check: $checked Image-Zeile(n) geprueft"
exit "$status"
