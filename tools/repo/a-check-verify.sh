#!/usr/bin/env bash
# a-check-verify.sh — das Gate `make a-check-verify`: haelt den Pruefer von architecture-check gegen seinen Pin.
# Aufruf: a-check-verify.sh <version> <digest>, beide aus a-check.mk (SPEC-487 Anm. 4; ADR-0063).
# Zusage: Exit 0 nur, wenn das Image lokal unter genau dem Digest liegt und a-check daraus, ohne Netz mit --version
# gestartet, mit Exit 0 endet und auf stdout genau die Zeile `a-check <Version ohne fuehrendes v>` ausgibt. Nichts
# kommt aus dem Netz.
# Exit 1: das Image fehlt, a-check startet nicht, meldet eine andere Version oder keine in dieser Form.
# Exit 2: der Pin fehlt oder ist fehlerhaft, oder Docker ist nicht erreichbar.
# Jede rote Meldung nennt gepinnten Digest, gepinnte und gemeldete Version, soweit sie vorliegen.
# Grenze: gelesen wird stdout; was a-check oder docker auf stderr schreibt, geht unveraendert auf stderr.
set -euo pipefail
export LC_ALL=C

version="${1:-}"
digest="${2:-}"
gemeldet=""

ende() {
	echo "a-check-verify: $2 (Digest ${digest:-fehlt}, gepinnte Version ${version:-fehlt}," \
		"gemeldete Version ${gemeldet:-keine})" >&2
	exit "$1"
}
docker_erreichbar() { docker version --format '{{.Server.Version}}' >/dev/null 2>&1; }

[[ $version =~ ^v[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z.-]+)?$ ]] ||
	ende 2 "A_CHECK_VERSION in a-check.mk fehlt oder hat nicht die Form v<x>.<y>.<z>"
[[ $digest =~ ^sha256:[0-9a-f]{64}$ ]] ||
	ende 2 "A_CHECK_DIGEST in a-check.mk fehlt oder hat nicht die Form sha256:<64 Hex-Zeichen>"

ref="ghcr.io/pt9912/a-check@$digest"
if ! docker image inspect "$ref" >/dev/null 2>&1; then
	docker_erreichbar || ende 2 "Docker ist nicht erreichbar"
	ende 1 "das Image liegt nicht unter dem gepinnten Digest vor — make a-check-fetch"
fi

# Das angehaengte x haelt die Zeilenenden am Schluss; verglichen wird die ganze Ausgabe.
status=0
ausgabe="$(docker run --rm --pull never --network none "$ref" --version && printf x)" || status=$?
ausgabe="${ausgabe%x}"
if [[ ${ausgabe%%$'\n'*} =~ ^a-check\ ([^[:space:]]+)$ ]]; then gemeldet="${BASH_REMATCH[1]}"; fi
if [ "$status" -ne 0 ]; then
	docker_erreichbar || ende 2 "Docker ist nicht erreichbar"
	ende 1 "a-check startet nicht oder endet mit --version nicht mit Exit 0, sondern mit $status"
fi
[ "$ausgabe" = "a-check ${version#v}"$'\n' ] ||
	ende 1 "a-check --version gibt nicht genau die Zeile 'a-check ${version#v}' aus"
echo "a-check-verify: a-check $gemeldet unter $digest"
