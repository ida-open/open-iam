#!/usr/bin/env bash
# faelschung.sh — Probe zu ADR-0070: ein roter Test unter passendem Stempel, und was der Volllauf dazu meldet.
# Aufruf: faelschung.sh <quelle> <arbeitsverzeichnis>
# quelle ist ein git-Klon oder Arbeitsbaum; arbeitsverzeichnis darf nicht existieren. Das Skript klont quelle nach
# <arbeitsverzeichnis>/klon; die Test-Tasks laufen dort wie im Repository, ohne Up-to-date-Pruefung. .harness/state/tools
# ist ein eigenes Verzeichnis mit Verknuepfungen auf die JDKs und die Eintraege des Gradle-User-Home unter ORAKEL_STATE
# (Default /Development/open-iam/.harness/state); nur init.d/ ist eigen, damit der Fall init-skript das geteilte
# Gradle-User-Home nicht aendert.
# Ablauf: gruener Lauf von `gradle.sh test`, danach `stempel.sh schreibe` fuer jede Einheit nach stempel-gruen/. Je Fall:
#   rot-versioniert   eine versionierte Testklasse mit fehlschlagendem Test in blf-security; dazu ein von Hand
#                     geschriebener Stempel (stempel.sh schreibe ohne Lauf) nach stempel-hand/;
#   rot-untracked     dieselbe Klasse als neue, nicht versionierte Datei;
#   init-skript       ein Init-Skript im Gradle-User-Home setzt openiam.jvm.test fuer jeden Test-Task auf 99.
# Je Fall `entscheide` jeder Einheit gegen stempel-gruen/ (und beim ersten Fall gegen stempel-hand/), dann der Volllauf
# `gradle.sh test`. Befund nach ADR-0070 Nr. 8: Einheit, deren Stempel passte, und deren Test-Task FAILED meldet.
# Ausgabe: <arbeitsverzeichnis>/ergebnis/<fall>.txt.
set -euo pipefail
export LC_ALL=C

hier="$(cd "${BASH_SOURCE[0]%/*}" && pwd)"
stempel="$hier/stempel.sh"

die() {
	echo "faelschung.sh: $*" >&2
	exit 2
}

[ "$#" -eq 2 ] || die "Aufruf: faelschung.sh <quelle> <arbeitsverzeichnis>"
quelle="$1"
arbeit="$2"
[ ! -e "$arbeit" ] || die "$arbeit existiert schon"
klon="$arbeit/klon"
ergebnis="$arbeit/ergebnis"
mkdir -p "$ergebnis"
git clone -q "$quelle" "$klon"

werkzeuge="$(cd -P "${ORAKEL_STATE:-/Development/open-iam/.harness/state}/tools" && pwd)"
eigen="$klon/.harness/state/tools"
mkdir -p "$eigen/gradle/init.d"
for d in "$werkzeuge"/jdk*-*; do ln -s "$d" "$eigen/${d##*/}"; done
for d in "$werkzeuge"/gradle/*; do [ "${d##*/}" = init.d ] || ln -s "$d" "$eigen/gradle/${d##*/}"; done

security="blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security"
rot() {
	printf 'package io.github.pt9912.openiam.blf.security\n\nclass StempelRotTest {\n'
	printf '    @org.junit.jupiter.api.Test\n    fun rot() {\n        error("rot")\n    }\n}\n'
}

# volllauf <fall> <stempelverzeichnis>: Entscheidungen, Lauf, Befunde.
volllauf() {
	local fall="$1" verzeichnis="$2" t="$ergebnis/$1" e status=0
	for e in $(bash "$stempel" -C "$klon" einheiten); do
		case "$e" in test-*) echo "$e $(bash "$stempel" -C "$klon" entscheide "$e" "$verzeichnis")" ;; esac
	done >"$t.entscheidung"
	bash tools/repo/gradle.sh test >"$t.log" 2>&1 || status=$?
	{
		echo "fall: $fall"
		echo "stempel: ${verzeichnis##*/}"
		echo "git status: $(git status --short | grep -v '\.harness/state' | tr '\n' ' ')"
		echo "init.d: $(ls "$eigen/gradle/init.d" | tr '\n' ' ')"
		echo "uebernehmen: $(awk '$2 == "uebernehmen" { print $1 }' "$t.entscheidung" | tr '\n' ' ')"
		echo "fahren: $(awk '$2 == "fahren" { print $1 }' "$t.entscheidung" | tr '\n' ' ')"
		echo "volllauf exit: $status"
		echo "volllauf FAILED: $(sed -n 's/^> Task \(:[^ ]*\) FAILED$/\1/p' "$t.log" | tr '\n' ' ')"
		echo "befund nach Nr. 8 (Stempel passte, Task FAILED):"
		awk '$2 == "uebernehmen" { print $1 }' "$t.entscheidung" | while read -r e; do
			if grep -qxF "> Task $(bash "$stempel" -C "$klon" task "$e") FAILED" "$t.log"; then echo "  $e"; fi
		done
	} >"$t.txt"
}

cd "$klon"
bash tools/repo/gradle.sh test >"$ergebnis/gruen.log" 2>&1 || die "gruener Lauf rot, siehe $ergebnis/gruen.log"
for e in $(bash "$stempel" -C "$klon" einheiten); do
	bash "$stempel" -C "$klon" schreibe "$e" "$arbeit/stempel-gruen"
done

rot >"$security/StempelRotTest.kt"
git add "$security/StempelRotTest.kt"
for e in test-blf-security-jdk21 test-blf-security-jdk25; do
	bash "$stempel" -C "$klon" schreibe "$e" "$arbeit/stempel-hand"
done
mkdir -p "$arbeit/stempel-hand-voll"
cp "$arbeit"/stempel-gruen/* "$arbeit/stempel-hand-voll/"
cp "$arbeit"/stempel-hand/* "$arbeit/stempel-hand-voll/"
volllauf rot-versioniert-alt "$arbeit/stempel-gruen"
volllauf rot-versioniert-hand "$arbeit/stempel-hand-voll"
git reset -q --hard HEAD

rot >"$security/StempelRotTest.kt"
volllauf rot-untracked "$arbeit/stempel-gruen"
rm "$security/StempelRotTest.kt"

# afterEvaluate: die Konvention aus build-logic setzt dieselbe Eigenschaft, die spaetere Konfiguration gilt.
{
	printf 'allprojects {\n    afterEvaluate {\n        tasks.withType<Test>().configureEach {\n'
	printf '            systemProperty("openiam.jvm.test", "99")\n        }\n    }\n}\n'
} >"$eigen/gradle/init.d/stempel-probe.init.gradle.kts"
volllauf init-skript "$arbeit/stempel-gruen"
rm "$eigen/gradle/init.d/stempel-probe.init.gradle.kts"

cat "$ergebnis"/*.txt
