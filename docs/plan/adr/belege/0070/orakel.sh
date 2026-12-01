#!/usr/bin/env bash
# orakel.sh — Probe zu ADR-0070: Gradle als Orakel fuer die Test-Einheiten von stempel.sh.
# Aufruf: orakel.sh <quelle> <arbeitsverzeichnis> [mutation ...]   (ohne Mutation: alle, Liste bei `mutationen`)
#         orakel.sh mutationen
# quelle ist ein git-Klon oder Arbeitsbaum; arbeitsverzeichnis darf nicht existieren und liegt ausserhalb jedes
# Repositorys. Das Skript klont quelle nach <arbeitsverzeichnis>/klon, legt .harness/state als Verknuepfung auf
# ORAKEL_STATE (Default /Development/open-iam/.harness/state), entfernt in build-logic `outputs.upToDateWhen { false }`
# und committet das im Klon, faehrt `tools/repo/gradle.sh test` zweimal und danach je Mutation:
# Hashes aller Einheiten (STEMPEL_DATEIEN versioniert und mit-neuen), Mutation anwenden, Hashes, Gradle-Lauf,
# Mutation mit `git reset --hard` und `git clean` zuruecknehmen, Gradle-Lauf zum Abgleich.
# Ausgabe: <arbeitsverzeichnis>/ergebnis/<mutation>.txt je Mutation und ergebnis/zusammenfassung.tsv mit den Spalten
# mutation, hash-geaendert (versioniert), hash-geaendert (mit-neuen), gradle-fuhr, befund, ueberapproximation,
# gradle-exit. Befund heisst: Gradle fuhr eine Einheit, deren Hash (versioniert) gleich blieb.
# Gefahren heisst: die Zeile `> Task <pfad>` ohne Zusatz oder mit FAILED; UP-TO-DATE und NO-SOURCE zaehlen nicht.
# Kopplung: stempel.sh liegt neben diesem Skript; die Mutationen nennen Pfade des Repositorys.
set -euo pipefail
export LC_ALL=C

hier="$(cd "${BASH_SOURCE[0]%/*}" && pwd)"
stempel="$hier/stempel.sh"

die() {
	echo "orakel.sh: $*" >&2
	exit 2
}

alle_mutationen=(blf-api-haupt blf-engine-test testressource testressource-md build-logic libs-versions
	verification-metadata jvm-targets gradle-properties settings doku tools gradlew projekt-md
	open-iam-domain-haupt testklasse-umbenannt testklasse-geloescht ausfuehrbar crlf untracked-test tz)

if [ "${1:-}" = mutationen ]; then
	printf '%s\n' "${alle_mutationen[@]}"
	exit 0
fi
[ "$#" -ge 2 ] || die "Aufruf: orakel.sh <quelle> <arbeitsverzeichnis> [mutation ...]"
quelle="$1"
arbeit="$2"
shift 2
mutationen=("$@")
[ "${#mutationen[@]}" -gt 0 ] || mutationen=("${alle_mutationen[@]}")
[ ! -e "$arbeit" ] || die "$arbeit existiert schon"

klon="$arbeit/klon"
ergebnis="$arbeit/ergebnis"
mkdir -p "$ergebnis"
git clone -q "$quelle" "$klon"
ln -s "${ORAKEL_STATE:-/Development/open-iam/.harness/state}" "$klon/.harness/state"
sed -i '/outputs.upToDateWhen { false }/d' "$klon/build-logic/src/main/kotlin/openiam.library.gradle.kts"
git -C "$klon" -c user.name=orakel -c user.email=orakel@invalid commit -qam "Probe: upToDateWhen entfernt"

engine="blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine"
security="blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security"
errors="blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt"
domain="iam/domain/open-iam-domain/src/main/kotlin/io/github/pt9912/openiam/iam/domain/IdentityLifecycle.kt"
umgebung=()

# anwenden <mutation>: aendert den Klon; Arbeitsverzeichnis ist der Klon.
anwenden() {
	case "$1" in
	blf-api-haupt) printf '\n/** Probe. */\nconst val STEMPEL_PROBE: Int = 1\n' >>"$errors" ;;
	blf-engine-test) printf '\nprivate const val STEMPEL_PROBE = 1\n' >>"$engine/ObjectComponentTest.kt" ;;
	testressource)
		mkdir -p blf/core/blf-engine/src/test/resources
		echo probe >blf/core/blf-engine/src/test/resources/stempel-probe.txt
		git add blf/core/blf-engine/src/test/resources/stempel-probe.txt
		;;
	testressource-md)
		mkdir -p blf/core/blf-engine/src/test/resources
		echo probe >blf/core/blf-engine/src/test/resources/notiz.md
		git add blf/core/blf-engine/src/test/resources/notiz.md
		;;
	build-logic) printf '// Probe\n' >>build-logic/src/main/kotlin/openiam.library.gradle.kts ;;
	libs-versions) printf '# Probe\n' >>gradle/libs.versions.toml ;;
	verification-metadata) printf '<!-- Probe -->\n' >>gradle/verification-metadata.xml ;;
	jvm-targets) printf '# Probe\n' >>gradle/jvm-targets.properties ;;
	gradle-properties) printf '# Probe\n' >>gradle.properties ;;
	settings) printf '// Probe\n' >>settings.gradle.kts ;;
	doku) printf '\nProbe.\n' >>docs/plan/adr/README.md ;;
	tools) printf '# Probe\n' >>tools/repo/compose-pin-check.sh ;;
	gradlew) printf '# Probe\n' >>gradlew ;;
	projekt-md)
		echo probe >blf/core/blf-engine/NOTIZ.md
		git add blf/core/blf-engine/NOTIZ.md
		;;
	open-iam-domain-haupt) printf '\n/** Probe. */\ninternal const val STEMPEL_PROBE: Int = 1\n' >>"$domain" ;;
	testklasse-umbenannt)
		git mv "$security/SecurityTest.kt" "$security/SicherheitTest.kt"
		sed -i 's/^class SecurityTest /class SicherheitTest /' "$security/SicherheitTest.kt"
		;;
	testklasse-geloescht) rm "$engine/ObjectComponentTest.kt" ;;
	ausfuehrbar) chmod +x "$errors" ;;
	crlf) sed -i 's/$/\r/' "$errors" ;;
	untracked-test)
		cat >"$security/StempelProbeTest.kt" <<-'EOF'
			package io.github.pt9912.openiam.blf.security

			import org.junit.jupiter.api.Test

			class StempelProbeTest {
			    @Test
			    fun probe() {
			    }
			}
		EOF
		;;
	tz) umgebung=(TZ=Pacific/Kiritimati LANG=tr_TR.UTF-8 LC_ALL=tr_TR.UTF-8) ;;
	*) die "unbekannte Mutation '$1'" ;;
	esac
}

gradle_lauf() {
	local protokoll="$1" status=0
	(
		[ "${#umgebung[@]}" -eq 0 ] || export "${umgebung[@]}"
		bash tools/repo/gradle.sh test
	) >"$protokoll" 2>&1 || status=$?
	echo "$status"
}

# ohne <a> <b>: Zeilen aus a, die b nicht fuehrt.
ohne() {
	awk -v b="$2" 'BEGIN { while ((getline z <b) > 0) s[z] = 1 } !($0 in s)' "$1"
}

# gefahren <protokoll>: die Gradle-Pfade der gefahrenen Test-Tasks, sortiert.
gefahren() {
	sed -n 's/^> Task \(:[^ ]*:test\(Jdk[0-9]*\)\{0,1\}\)\( FAILED\)\{0,1\}$/\1/p' "$1" | sort -u
}

hashes() {
	STEMPEL_DATEIEN="$1" bash "$stempel" -C "$klon" hashes
}

# geaendert <vorher> <nachher>: Kennungen mit anderem Hash, neu oder entfallen.
geaendert() {
	awk 'NR == FNR { a[$1] = $2; next }
		{ s[$1] = 1; if (!($1 in a) || a[$1] != $2) print $1 }
		END { for (k in a) if (!(k in s)) print k }' "$1" "$2" | sort
}

# liste <datei>: die Zeilen durch Komma getrennt, `-` fuer keine.
liste() {
	awk 'BEGIN { ORS = "" } { print (NR > 1 ? "," : "") $0 } END { print (NR == 0 ? "-\n" : "\n") }' "$1"
}

cd "$klon"
gradle_lauf "$ergebnis/grundlauf-1.log" >/dev/null
[ "$(gradle_lauf "$ergebnis/grundlauf-2.log")" = 0 ] || die "Grundlauf rot, siehe $ergebnis/grundlauf-2.log"
[ -z "$(gefahren "$ergebnis/grundlauf-2.log")" ] || die "zweiter Grundlauf fuhr Test-Tasks: Orakel nicht stabil"
hashes versioniert >"$ergebnis/grund-versioniert"
hashes mit-neuen >"$ergebnis/grund-mit-neuen"

# Zuordnung Gradle-Pfad zu Einheit.
while read -r e _; do
	case "$e" in test-*) echo "$(bash "$stempel" -C "$klon" task "$e") $e" ;; esac
done <"$ergebnis/grund-versioniert" | sort >"$ergebnis/zuordnung"

printf 'mutation\thash-versioniert\thash-mit-neuen\tgradle-fuhr\tbefund\tueberapproximation\tgradle-exit\n' \
	>"$ergebnis/zusammenfassung.tsv"
for m in "${mutationen[@]}"; do
	t="$ergebnis/$m"
	umgebung=()
	anwenden "$m"
	hashes versioniert >"$t.versioniert"
	hashes mit-neuen >"$t.mit-neuen"
	status="$(gradle_lauf "$t.log")"
	geaendert "$ergebnis/grund-versioniert" "$t.versioniert" >"$t.h-versioniert"
	geaendert "$ergebnis/grund-mit-neuen" "$t.mit-neuen" >"$t.h-mit-neuen"
	gefahren "$t.log" |
		awk 'NR == FNR { e[$1] = $2; next } { print ($1 in e) ? e[$1] : "ohne-Einheit:" $1 }' \
			"$ergebnis/zuordnung" - | sort >"$t.gefahren"
	{ grep '^test-' "$t.h-versioniert" || true; } >"$t.h-test"
	ohne "$t.gefahren" "$t.h-test" >"$t.befund"
	ohne "$t.h-test" "$t.gefahren" >"$t.ueber"
	{
		echo "mutation: $m"
		echo "git status: $(git status --short | grep -v '\.harness/state' | tr '\n' ' ')"
		echo "umgebung: ${umgebung[*]:-}"
		echo "hash geaendert (versioniert): $(liste "$t.h-versioniert")"
		echo "hash geaendert (mit-neuen): $(liste "$t.h-mit-neuen")"
		echo "gradle fuhr: $(liste "$t.gefahren")"
		echo "gradle exit: $status"
		echo "befund (gefahren, Hash gleich): $(liste "$t.befund")"
		echo "ueberapproximation (Hash anders, nicht gefahren): $(liste "$t.ueber")"
	} >"$t.txt"
	printf '%s\t%s\t%s\t%s\t%s\t%s\t%s\n' "$m" "$(wc -l <"$t.h-versioniert")" "$(wc -l <"$t.h-mit-neuen")" \
		"$(liste "$t.gefahren")" "$(liste "$t.befund")" "$(wc -l <"$t.ueber")" "$status" \
		>>"$ergebnis/zusammenfassung.tsv"
	git reset -q --hard HEAD
	git clean -fdq -e .harness/state
	umgebung=()
	gradle_lauf "$t.abgleich.log" >/dev/null
	hashes versioniert | cmp -s - "$ergebnis/grund-versioniert" || die "$m: Hash nach Ruecknahme nicht wie vorher"
	rm -f "$t.versioniert" "$t.mit-neuen"
done
cat "$ergebnis/zusammenfassung.tsv"
