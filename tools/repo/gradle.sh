#!/usr/bin/env bash
# gradle.sh — ruft den Gradle-Wrapper mit den gepinnten JDKs auf.
# Aufruf: gradle.sh test|version|fetch|checksums|durchstich|keycloak|ganzer-weg|messung|schema|audit-chain-verify
#         gradle.sh solid <liste> <konfig> <bericht> <zeitliste>
#         gradle.sh integration <projekt> <compose-projekt> <bericht>
#         gradle.sh klassenauswahl <projekt> <compose-projekt> <bericht>
#         gradle.sh ddl-ableitung <projekt> <ausgabe>
#         gradle.sh gestellt <verzeichnis>
#         gradle.sh process-proof-inputs
#         gradle.sh vorabversion <version> <ablage> <matrix> <ausgelassen>
# Zusage: Die Werkzeuge findet der Aufruf ohne Umgebungsvariable ausser PATH. Alles folgt aus der Verknuepfung
# .harness/state/tools, die .viper.sh im Klon anlegt: je JDK `supported` aus gradle/jvm-targets.properties das
# Verzeichnis jdk<n>-<version> mit der Version aus tools/repo/tool-pins.txt. Das Gradle-User-Home ist .cache-gradle/.
# (Distribution, Caches, Daemon-Verzeichnis). Gradle laeuft auf der JDK `default`.
# JAVA_HOME, GRADLE_USER_HOME und VIPER_HOME der Umgebung werden nicht gelesen, Optionen an die JVM aus der Umgebung
# (Liste bei `unset`) werden entfernt, und die Pruefsummen der Abhaengigkeiten gelten ausser beim Schreiben streng.
# `durchstich` faehrt die Faelle von make e2e-embedded (Quellsatz durchstich der Referenzanwendung) gegen die Datenbank,
# deren JDBC-Adresse OPENIAM_DURCHSTICH_JDBC_URL nennt; tools/repo/durchstich.sh startet sie. `keycloak` faehrt die
# Tests mit dem Tag keycloak gegen dieselbe Datenbank und Keycloak unter OPENIAM_KEYCLOAK_URL (https, Zertifikat in
# OPENIAM_KEYCLOAK_CA_FILE);
# Compose-Projekt und -Dateien, deren Keycloak der Test anhaelt, nennen OPENIAM_KEYCLOAK_COMPOSE_PROJECT und
# OPENIAM_KEYCLOAK_COMPOSE_FILES. Das Client-Geheimnis OPENIAM_KEYCLOAK_CLIENT_SECRET erreicht den Test allein ueber die
# Umgebung, nie als Argument; die Datei mit den Zugangsdaten nennt OPENIAM_KEYCLOAK_SECRET_FILE (nur der Pfad ist
# Argument). tools/repo/durchstich-keycloak.sh setzt alles. `ganzer-weg` faehrt mit denselben Eingaben
# den Test mit dem Tag ganzer-weg.
# Nennt OPENIAM_DURCHSTICH_ABDECKUNG ein Verzeichnis, reichen `durchstich`, `keycloak`, `ganzer-weg` und `integration`
# es als Eigenschaft openiam.durchstich.abdeckung weiter: der Agent von JaCoCo misst den Test-Task (openiam.stempel);
# Aufrufer ist tools/repo/durchstich-abdeckung.sh.
# `messung` legt den Klassenpfad der Skalierungsmessung unter referenzanwendung/build/messung/lib ab und faehrt nichts;
# Aufrufer ist tools/repo/skalierungsmessung.sh.
# `ddl-ableitung` faehrt den Task ddlAbleitung des Projekts: je DDL-Fixture das abgeleitete neutrale Schema als
# <ausgabe>/<verzeichnis>/schema.yaml (SPEC-542 Anm. 10 Nr. 8); Aufrufer ist das Schreibtarget in repo.mk.
# `audit-chain-verify` bezieht den Klassenpfad und reicht den Status der Operator-JVM unveraendert weiter.
# `solid` faehrt den Build des Pruefers von make solid-check unter tools/repo/solid/pruefer (Task pruefen) ueber die
# Kotlin-Pfade in <liste> mit der Detekt-Konfiguration <konfig>, prueft die Pfade in <zeitliste> auf Wartezeiten der
# Wanduhr und legt die Berichte in <bericht> ab; Aufrufer ist tools/repo/solid-check.sh. `fetch` und `checksums` behandeln diesen Build mit.
# `test`, `version`, `durchstich`, `keycloak`, `ganzer-weg`, `messung` und `solid` holen nichts aus dem
# Netz: HTTP und HTTPS des Wrappers zeigen auf einen geschlossenen Port.
# `test` startet Gradle ohne Docker (SPEC-542 Anm. 10 Nr. 1 a)): PATH ist <lauf>/pfad, darin je Name die erste
# ausfuehrbare Datei des PATH als Verknuepfung, ausser Namen, die mit docker beginnen; DOCKER_HOST nennt den Socket
# <lauf>/kein-docker.sock, den es nicht gibt.
# tools/repo/integration-probe.sh prueft diese Umgebung an einem Stellvertreter von gradlew.
# `integration` faehrt den Task integrationTest des Projekts (openiam.integration) mit dem Compose-Projekt und dem
# Verzeichnis des Berichts als Eigenschaften, ohne Netz; Aufrufer ist tools/repo/integration-test.sh, das die
# Testumgebung entfernt.
# `klassenauswahl` schreibt mit denselben Eigenschaften die Vorgaben der Auswahl je Testklasse (Task
# klassenauswahlVorgabe) und faehrt keinen Test.
# `gestellt` konfiguriert den gestellten Build unter <verzeichnis> (Task help) ohne Netz mit strenger Pruefung der
# Pruefsummen; Aufrufer ist tools/repo/integration-probe.sh.
# `vorabversion` faehrt den gleichnamigen Task (openiam.vorabversion) mit seinen vier Angaben als Eigenschaften, ohne
# Netz; Aufrufer ist tools/repo/vorabversion.sh.
# `version` meldet die Gradle-Version, die der Wrapper startet. `fetch` holt, was `test` braucht, und uebersetzt dabei;
# die Test-Tasks laufen als Probelauf, kein Test wird ausgefuehrt.
# Exit 2: die Verknuepfung, eine JDK oder die Gradle-Distribution fehlt, oder das Wrapper-JAR passt nicht zu seiner
# Pruefsumme, oder das Gradle-User-Home traegt ein Init-Skript oder eine gradle.properties; `test` endet wie
# tools/repo/stempel.sh abschluss, jeder andere Aufruf mit dem Exit-Code von Gradle.
# Kopplung: .viper.sh legt die Verknuepfung und die JDKs unter diesen Namen an und ruft `fetch`.
# Grenze: distributionSha256Sum prueft der Wrapper allein beim Laden; das Zip bleibt danach nicht liegen.
set -euo pipefail

# Der Aufruf nennt das Skript mit Verzeichnisanteil.
root="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"
targets="$root/gradle/jvm-targets.properties"
wrapper="$root/gradle/wrapper"
pruefer="$root/tools/repo/solid/pruefer"

die() {
	echo "gradle.sh: $*" >&2
	exit 2
}

# ohne_docker <verzeichnis>: <verzeichnis>/pfad mit je Name des PATH der ersten ausfuehrbaren Datei als Verknuepfung,
# ausser docker*; der Socket <verzeichnis>/kein-docker.sock entsteht nie.
ohne_docker() {
	local ziel="$1/pfad" verz datei name
	local -a verzeichnisse=() dateien=()
	declare -A gesehen=()
	mkdir "$ziel" || die "mkdir $ziel scheitert"
	IFS=':' read -r -a verzeichnisse <<<"$PATH"
	for verz in "${verzeichnisse[@]}"; do
		[ -d "$verz" ] || continue
		for datei in "$verz"/*; do
			name="${datei##*/}"
			case "$name" in docker*) continue ;; esac
			[ -z "${gesehen[$name]+x}" ] && [ -f "$datei" ] && [ -x "$datei" ] || continue
			gesehen[$name]=1
			dateien+=("$datei")
		done
	done
	[ "${#dateien[@]}" -eq 0 ] || ln -s -t "$ziel" -- "${dateien[@]}" || die "ln scheitert"
}

command="${1:-}"
case "$command" in
klassenauswahl)
	[ $# -eq 4 ] || die "Aufruf: gradle.sh klassenauswahl <projekt> <compose-projekt> <bericht>"
	;;
integration) [ $# -eq 4 ] || die "Aufruf: gradle.sh integration <projekt> <compose-projekt> <bericht>" ;;
vorabversion) [ $# -eq 5 ] || die "Aufruf: gradle.sh vorabversion <version> <ablage> <matrix> <ausgelassen>" ;;
ddl-ableitung) [ $# -eq 3 ] || die "Aufruf: gradle.sh ddl-ableitung <projekt> <ausgabe>" ;;
gestellt) [ $# -eq 2 ] && [ -d "$2" ] || die "Aufruf: gradle.sh gestellt <verzeichnis>" ;;
test | version | fetch | checksums | durchstich | keycloak | ganzer-weg | messung | audit-chain-verify | process-proof-inputs) ;;
schema) [ $# -ge 2 ] && [ $# -le 3 ] || die "Aufruf: gradle.sh schema <pfad> [legacy|modell|replay-catalog|replay-catalog-upgrade|registry-upgrade-plan|registry-upgrade|recalculation-stand|recalculation-stand-upgrade|recalculation-block|recalculation-block-upgrade|process-activation|process-activation-upgrade|provenance-upgrade-projection|provenance-upgrade-plan|provenance-upgrade|value-form-upgrade-plan|value-form-upgrade|module-origin|module-origin-upgrade|module-origin-migrate]" ;;
solid) [ $# -eq 5 ] || die "Aufruf: gradle.sh solid <liste> <konfig> <bericht> <zeitliste>" ;;
*) die "Aufruf: gradle.sh test|version|fetch|checksums|durchstich|keycloak|ganzer-weg|messung|schema|solid" ;;
esac

# Ueber diese Variablen nimmt die JVM Optionen an, auch -Dorg.gradle.dependency.verification=off.
unset GRADLE_OPTS JAVA_OPTS JAVA_TOOL_OPTIONS JDK_JAVA_OPTIONS _JAVA_OPTIONS

# Der aktuelle Testlauf entzieht den vorigen Nachweis vor den Werkzeugprüfungen, auch die Herkunft der Messung.
if [ "$command" = test ]; then
	rm -f "$root/build/reports/contract-test/"{laufstatus,contract-test.json,contract-test.xml}
	rm -rf "$root/build/stempel/abdeckung"
fi

# Die Werkzeugbindung liefert die gepinnten JDKs. Der Gradle-Cache gehoert zum Arbeitsbaum.
tools="$(cd -P "$root/.harness/state/tools" 2>/dev/null && pwd)" ||
	die "$root/.harness/state/tools fehlt oder zeigt ins Leere — ./.viper.sh"
export GRADLE_USER_HOME="$root/.cache-gradle"
[ ! -L "$GRADLE_USER_HOME" ] || die "Gradle-Ablage muss ein lokales Verzeichnis sein: $GRADLE_USER_HOME"
# Rahmen der Laeufe (ADR-0070 Nr. 6): das Gradle-User-Home traegt kein Init-Skript und keine gradle.properties.
for name in init.gradle init.gradle.kts gradle.properties; do
	[ ! -e "$GRADLE_USER_HOME/$name" ] || die "$GRADLE_USER_HOME/$name liegt vor — Init-Skripte und Eigenschaften dort wirken auf jeden Lauf"
done
! compgen -G "$GRADLE_USER_HOME/init.d/*" >/dev/null || die "$GRADLE_USER_HOME/init.d/ traegt ein Init-Skript"

# pin <hauptversion>: die gepinnte Version der JDK.
pin() {
	local version
	version="$(sed -n "s/^jdk$1|\([^|]*\)|.*/\1/p" "$root/tools/repo/tool-pins.txt")"
	[ -n "$version" ] || die "kein Pin jdk$1 in tools/repo/tool-pins.txt"
	echo "$version"
}

# jdk_dir <hauptversion>: das Verzeichnis der gepinnten JDK.
jdk_dir() {
	local version
	version="$(pin "$1")"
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

dist="$(sed -n 's|^distributionUrl=.*/\([^/]*\)\.zip$|\1|p' "$wrapper/gradle-wrapper.properties")"
if [ "$command" = test ] || [ "$command" = version ] || [ "$command" = durchstich ] ||
	[ "$command" = keycloak ] || [ "$command" = ganzer-weg ] || [ "$command" = messung ] ||
	[ "$command" = schema ] || [ "$command" = solid ] || [ "$command" = audit-chain-verify ] ||
	[ "$command" = integration ] || [ "$command" = gestellt ] || [ "$command" = ddl-ableitung ] ||
	[ "$command" = process-proof-inputs ] || [ "$command" = vorabversion ] || [ "$command" = klassenauswahl ]; then
	compgen -G "$GRADLE_USER_HOME/wrapper/dists/$dist/*/$dist.zip.ok" >/dev/null ||
		die "Gradle-Distribution $dist fehlt unter $GRADLE_USER_HOME — make build-fetch"
	# Der Name allein trennt zwei Adressen nicht; ein Abruf des Wrappers endet am geschlossenen Port.
	export GRADLE_OPTS="-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=1 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=1"
fi

if [ "$command" = version ]; then
	exec "$root/gradlew" -p "$root" --version
fi

# Kein Daemon bleibt stehen, auch kein Kotlin-Daemon: zwei Klone teilen keinen Prozess.
args=(-p "$root" --no-daemon --console=plain
	"-Dorg.gradle.java.installations.paths=$paths" -Pkotlin.compiler.execution.strategy=in-process)
case "$command" in
test) args+=(--offline --dependency-verification strict jvmMatrixTest) ;;
process-proof-inputs) args+=(--offline --dependency-verification strict prozessStrukturEingang) ;;
vorabversion)
	args+=(--offline --dependency-verification strict :vorabversion "-Popeniam.vorabversion=$2"
		"-Popeniam.vorabversion.ablage=$3" "-Popeniam.vorabversion.matrix=$4" "-Popeniam.vorabversion.ausgelassen=$5")
	;;
durchstich)
	[ -n "${OPENIAM_DURCHSTICH_JDBC_URL:-}" ] || die "OPENIAM_DURCHSTICH_JDBC_URL fehlt — make e2e-embedded"
	args+=(--offline --dependency-verification strict :referenzanwendung:durchstichTest
		"-Popeniam.durchstich.jdbcUrl=$OPENIAM_DURCHSTICH_JDBC_URL")
	;;
keycloak | ganzer-weg)
	task=keycloakTest
	[ "$command" = keycloak ] || task=ganzerWegTest
	for name in OPENIAM_DURCHSTICH_JDBC_URL OPENIAM_KEYCLOAK_URL OPENIAM_KEYCLOAK_CA_FILE OPENIAM_KEYCLOAK_CLIENT_SECRET \
		OPENIAM_KEYCLOAK_SECRET_FILE OPENIAM_KEYCLOAK_COMPOSE_PROJECT OPENIAM_KEYCLOAK_COMPOSE_FILES; do
		[ -n "${!name:-}" ] || die "$name fehlt — make keycloak-e2e-embedded"
	done
	args+=(--offline --dependency-verification strict ":referenzanwendung:$task"
		"-Popeniam.durchstich.jdbcUrl=$OPENIAM_DURCHSTICH_JDBC_URL"
		"-Popeniam.keycloak.url=$OPENIAM_KEYCLOAK_URL"
		"-Popeniam.keycloak.caFile=$OPENIAM_KEYCLOAK_CA_FILE"
		"-Popeniam.keycloak.secretFile=$OPENIAM_KEYCLOAK_SECRET_FILE"
		"-Popeniam.keycloak.composeProject=$OPENIAM_KEYCLOAK_COMPOSE_PROJECT"
		"-Popeniam.keycloak.composeFiles=$OPENIAM_KEYCLOAK_COMPOSE_FILES")
	;;
audit-chain-verify) args+=(--offline --dependency-verification strict :referenzanwendung:auditVerifikationKlassenpfad) ;;
integration)
	args+=(--offline --dependency-verification strict ":$2:integrationTest"
		"-Popeniam.integration.composeProjekt=$3" "-Popeniam.integration.bericht=$4")
	;;
klassenauswahl)
	args+=(--offline --dependency-verification strict ":$2:klassenauswahlVorgabe"
		"-Popeniam.integration.composeProjekt=$3" "-Popeniam.integration.bericht=$4")
	;;
messung) args+=(--offline --dependency-verification strict :referenzanwendung:messungKlassenpfad) ;;
ddl-ableitung) args+=(--offline --dependency-verification strict ":$2:ddlAbleitung" "-Popeniam.ddl.ausgabe=$3") ;;
gestellt) args=(-p "$2" --no-daemon --console=plain --offline --dependency-verification strict
	"-Dorg.gradle.java.installations.paths=$paths" -Pkotlin.compiler.execution.strategy=in-process help) ;;
schema) args+=(--offline --dependency-verification strict :referenzanwendung:referenzschema
    "-Popeniam.schema.ausgabe=$2" "-Popeniam.schema.profil=${3:-legacy}") ;;
solid)
	args=(-p "$pruefer" --no-daemon --console=plain --quiet --offline --parallel --dependency-verification strict pruefen
		"-Psolid.wurzel=$root" "-Psolid.liste=$2" "-Psolid.konfig=$3" "-Psolid.bericht=$4" "-Psolid.zeitliste=$5")
	;;
fetch)
	args+=(--dependency-verification strict test --test-dry-run)
	# testJdk<n> gibt es fuer jede JDK ueber dem Uebersetzungsziel.
	for major in "${majors[@]}"; do
		[ "$major" -le "$default" ] || args+=("testJdk$major" --test-dry-run)
	done
	# Der Durchstich-Test loest den Laufzeit-Klassenpfad der Referenzanwendung samt JDBC-Treiber auf;
	# abdeckungWerkzeug loest Agent und Auswertung von JaCoCo auf.
	args+=(jvmMatrixTest :referenzanwendung:durchstichTest --test-dry-run abdeckungWerkzeug)
	;;
checksums)
	args+=(--write-verification-metadata sha256 jvmMatrixTest :referenzanwendung:durchstichTest --test-dry-run
		abdeckungWerkzeug)
	;;
esac
case "$command" in
durchstich | keycloak | ganzer-weg | integration)
	[ -z "${OPENIAM_DURCHSTICH_ABDECKUNG:-}" ] ||
		args+=("-Popeniam.durchstich.abdeckung=$OPENIAM_DURCHSTICH_ABDECKUNG")
	;;
esac
# Der Build des Pruefers von make solid-check hat eigene Pruefsummen; fetch und checksums holen ihn nach dem Build der
# Artefakte.
pruefer_args=(-p "$pruefer" --no-daemon --console=plain --dependency-verification strict aufloesen)
case "$command" in
audit-chain-verify)
    "$root/gradlew" "${args[@]}" --quiet || exit 2
    exec "$JAVA_HOME/bin/java" -cp "$root/referenzanwendung/build/audit-chain-verify/lib/*" \
        io.github.pt9912.openiam.referenzanwendung.AuditChainVerification
    ;;
fetch)
    "$root/gradlew" "${args[@]}"
	exec "$root/gradlew" "${pruefer_args[@]}"
	;;
checksums)
	"$root/gradlew" "${args[@]}"
	exec "$root/gradlew" "${pruefer_args[@]}" --write-verification-metadata sha256
	;;
esac
# `test` (ADR-0070): Gradle mit fester Umgebung und --continue, Laufverzeichnis ausserhalb des Arbeitsbaums; Hash
# und Uebernahme entscheidet tools/repo/stempel.sh plan im Lauf, Stempel und Bericht stempel.sh abschluss.
# STICHPROBE=<Kennung>[,<Kennung>] nennt Einheiten, die trotz passendem Stempel fahren (ADR-0210). Die Werte der
# Fixture-Saetze (etwa A_CHECK_REF) legt stempel.sh werte vor Gradle im Laufverzeichnis ab; Gradle selbst erhaelt sie
# nicht. Exit wie stempel.sh abschluss.
if [ "$command" = test ]; then
	lauf="$(mktemp -d)" || die "mktemp scheitert"
	trap 'rm -rf "$lauf"' EXIT
	case "$lauf/" in "$root"/*) die "Laufverzeichnis $lauf liegt im Arbeitsbaum" ;; esac
	[ -z "${STICHPROBE:-}" ] || printf '%s\n' "$STICHPROBE" >"$lauf/stichprobe"
	bash "$root/tools/repo/stempel.sh" werte "$lauf"
	ohne_docker "$lauf"
	rc=0
	env -i PATH="$lauf/pfad" DOCKER_HOST="unix://$lauf/kein-docker.sock" HOME="${HOME:-}" TZ=UTC LANG=C.UTF-8 JAVA_HOME="$JAVA_HOME" GRADLE_USER_HOME="$GRADLE_USER_HOME" \
		GRADLE_OPTS="$GRADLE_OPTS" "$root/gradlew" "${args[@]}" --continue "-Popeniam.stempel.lauf=$lauf" || rc=$?
	rc2=0
	bash "$root/tools/repo/stempel.sh" abschluss "$lauf" "$rc" || rc2=$?
	exit "$rc2"
fi

exec "$root/gradlew" "${args[@]}"
