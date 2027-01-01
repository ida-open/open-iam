#!/usr/bin/env bash
# Ein Laufnachweis umfasst die Auswahl des Quellsatzes durchstich ohne keycloak und ganzer-weg.
# Der Budget-Runner bindet eine zweite Umgebung an seinen lebenden Scope und eine einmalige Reservierung.
# Jede Gruppe hat ein eigenes Compose-Projekt. Die erste trägt die Laufkennung.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
project="openiam-durchstich-$$-$RANDOM"
bash "$root/tools/repo/e2e-lauf.sh" beginn embedded e2e-embedded durchstichTest "$project"
base="$root/referenzanwendung/compose.yaml"
archive="$root/referenzanwendung/compose-archive.yaml"
work="$(mktemp -d)"
groups=1
started=0
# Auch die von Fixtures angelegten Archive und Hilfscontainer müssen vor dem Erfolg verschwunden sein.
verify_cleanup() {
	local names kind remaining
	names="$(docker ps -aq --filter "label=openiam.embedded=$project")" || return 2
	[ -z "$names" ] || return 2
	names="$(docker ps -a --filter label=com.docker.compose.project --format '{{.Label "com.docker.compose.project"}}')" ||
		return 2
	remaining="^${project}(-g2)?(-iam-[0-9a-f]{8})?(_|$)"
	if grep -Eq "$remaining" <<<"$names"; then return 2; fi
	for kind in network volume; do
		names="$(docker "$kind" ls --filter label=com.docker.compose.project --format '{{.Name}}')" || return 2
		if grep -Eq "$remaining" <<<"$names"; then return 2; fi
	done
}
# Compose-Projekte aller Container, Netze und Volumes, je Fund eine Zeile.
compose_projects() {
	local format='{{.Label "com.docker.compose.project"}}'
	docker ps -a --filter label=com.docker.compose.project --format "$format" &&
		docker network ls --filter label=com.docker.compose.project --format "$format" &&
		docker volume ls --filter label=com.docker.compose.project --format "$format"
}
# Beim Abbruch können eigenständige Archivdienste der Fixtures noch vorhanden sein, auch nur mit Netz oder Volume.
cleanup_group() {
	local group="$1" name resources child result=0
	name="$(<"$work/$group/project")"
	resources="$(compose_projects | sort -u)" || result=2
	while IFS= read -r child; do
		[[ "$child" =~ ^$name-iam-[0-9a-f]{8}$ ]] || continue
		OPENIAM_ARCHIVE_DIR="$work/$group/archive" docker compose -p "$child" -f "$base" -f "$archive" \
			down -v --remove-orphans || result=2
	done <<<"$resources"
	compose "$group" down -v --remove-orphans || result=2
	return "$result"
}

compose() {
	local group="$1" name
	shift
	name="$(<"$work/$group/project")"
	OPENIAM_ARCHIVE_DIR="$work/$group/archive" docker compose -p "$name" -f "$base" -f "$archive" "$@"
}

cleanup() {
	local group result=0
	for ((group = 1; group <= started; group++)); do
		cleanup_group "$group" || result=2
	done
	verify_cleanup || result=2
	rm -rf "$work" || result=2
	return "$result"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

# Die Buchung aus embedded.py gehört dem lebenden Steuerprozess und genau seinem Zwei-Gruppen-Profil.
valid_booking() {
	local stat expected limits
	local -a fields
	[[ -s "$state/$slot.json" && -r "/proc/$owner/stat" ]] || return 1
	stat="$(<"/proc/$owner/stat")" || return 1
	# Nach dem geklammerten Prozessnamen folgen Zustand (Feld 3) und Startzeit (Feld 22).
	read -r -a fields <<<"${stat##*) }"
	[[ "${fields[0]}" != Z && "${fields[0]}" != X && "${fields[19]}" =~ ^[0-9]+$ ]] || return 1
	limits="${OPENIAM_EMBEDDED_LIMITS:-}"
	[[ "$limits" =~ ^[1-9][0-9]*,\ [1-9][0-9]*$ ]] || return 1
	printf -v expected '{"owner": [%s, %s, "%s"], "limits": [%s], "kind": "embedded"}' \
		"$owner" "${fields[19]}" "$(< /proc/sys/kernel/random/boot_id)" "$limits"
	[[ "$(<"$state/$slot.json")" == "$expected" ]]
}

# Die Freigabe gehört genau einem Target im gestarteten Scope. Eine Kopie des Namens genügt nicht.
slot="${OPENIAM_EMBEDDED_SLOT:-}"
control="${OPENIAM_EMBEDDED_CONTROL:-}"
if [ -n "${OPENIAM_DURCHSTICH_ABDECKUNG:-}" ]; then
	echo "durchstich: seriell für die Abdeckungsmessung"
elif [ -n "$slot" ]; then
	[[ "$slot" =~ ^embedded-([0-9]+)-[0-9]+$ ]] || exit 2
	owner="${BASH_REMATCH[1]}"
	state="${XDG_RUNTIME_DIR:?}/adr239-host"
	[[ "$slot" = "$control" && "$(< /proc/self/cgroup)" == *"/$slot.scope" ]] &&
		valid_booking &&
		[[ "$(<"$state/$slot.grant")" == "$root" ]] &&
		mkdir "$state/$slot.used" || {
		echo "durchstich: ungültige Gruppenfreigabe" >&2
		exit 2
	}
	groups=2
	echo "durchstich: zwei Gruppen im reservierten Scope $slot"
else
	echo "durchstich: seriell ohne zweite reservierte Umgebung"
fi
echo "$groups" >"$work/groups"
mkdir "$work/jvm"
# Die JVM speichert den Startwert von java.io.tmpdir. Schreibzugriff gibt es nur in den Gruppenverzeichnissen.
if [ "$groups" = 2 ]; then
	chmod 0555 "$work/jvm"
	[ ! -w "$work/jvm" ] || exit 2
fi
if [ -n "$control" ]; then
	[[ "$control" =~ ^embedded-[0-9]+-[0-9]+$ && "$(< /proc/self/cgroup)" == *"/$control.scope" ]] || exit 2
	echo "$work" >"${XDG_RUNTIME_DIR:?}/adr239-host/$control.work"
fi
export OPENIAM_EMBEDDED_PROJECT="$project"
evidence="$root/build/e2e/embedded/durchstichTest"
export OPENIAM_EMBEDDED_GENERATORS="$evidence/generators"
export OPENIAM_EMBEDDED_ARCHIVES="$evidence/archives"
mkdir "$OPENIAM_EMBEDDED_GENERATORS" "$OPENIAM_EMBEDDED_ARCHIVES"
schema_generator="$(bash "$root/tools/repo/durchstich-schema.sh" "$work")"
for ((group = 1; group <= groups; group++)); do
	dir="$work/$group"
	mkdir -p "$dir/archive" "$dir/tmp"
	name="$project"
	if [ "$group" -gt 1 ]; then name="$project-g$group"; fi
	echo "$name" >"$dir/project"
	started="$group"
	compose "$group" up -d --wait postgres
	compose "$group" exec -T postgres psql -v ON_ERROR_STOP=1 -1 -U postgres -d durchstich -f - \
		<"$work/durchstich.sql" >/dev/null
	address="$(compose "$group" port postgres 5432)"
	[ -n "$address" ] || exit 2
	echo "jdbc:postgresql://$address/durchstich?user=postgres" >"$dir/url"
done
rc=0
OPENIAM_EMBEDDED_RUN="$work" \
	OPENIAM_DURCHSTICH_JDBC_URL="$(<"$work/1/url")" \
	OPENIAM_DURCHSTICH_SCHEMA_GENERATOR="$schema_generator" \
	OPENIAM_ARCHIVE_COMPOSE_FILES="$base:$archive" \
	bash "$root/tools/repo/gradle.sh" durchstich || rc=$?
if [ "$rc" = 0 ] && [ ! -f "$work/verified" ]; then
	echo "durchstich: Prüfung des Fallbestands fehlt" >&2
	rc=2
fi
for ((group = 1; group <= groups; group++)); do
	if [ -s "$work/$group/events" ]; then
		cp "$work/$group/events" "$evidence/group-$group.tsv"
	else
		echo "durchstich: Ereignisse der Gruppe $group fehlen" >&2
		if [ "$rc" = 0 ]; then rc=2; fi
	fi
done
trap - EXIT
cleanup || rc=2
bash "$root/tools/repo/e2e-lauf.sh" ende embedded durchstichTest "$rc"
exit "$rc"
