#!/usr/bin/env bash
# Probe am Baum dieses Repositories: a-check v0.25.0 netzlos ueber Kopien des eingecheckten Baums (git archive HEAD).
# Aufruf: bash lauf.sh  (aus diesem Verzeichnis); braucht Docker, git und python3. Schreibt <name>.out, .err und .exit
# neben dieses Skript. Das Original, .a-check.yml des Repositories und alle Dateien im Baum bleiben unberuehrt: jede
# Aenderung der Konfiguration betrifft nur eine Kopie unter mktemp.
set -euo pipefail
IMAGE="ghcr.io/pt9912/a-check@sha256:c7a81ebad61c6a9d134bc215288660a44334f22f908a2877867ade701231d776" # v0.25.0
ALT="ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7"    # v0.24.0
here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
root="$(git -C "$here" rev-parse --show-toplevel)"
arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT
K=src/main/kotlin/io/github/pt9912/openiam

# lauf <name> <verzeichnis> [image]: Ausgaben neben dieses Skript
lauf() {
	local name="$1" dir="$2" image="${3:-$IMAGE}"
	set +e
	docker run --rm --network none -v "$dir:/src:ro" "$image" /src >"$here/$name.out" 2>"$here/$name.err"
	echo $? >"$here/$name.exit"
	set -e
}
# menge <name>: die Befunde als Zeilen `pfad:zeile: regel`, sortiert
menge() { sed -n 's/^\([^:]*:[0-9][0-9]*: [a-z-]*\): .*/\1/p' "$here/$1.out" | sort; }
# kopie <name> <konfiguration>: eine Kopie des Baums mit anderer .a-check.yml
kopie() {
	rm -rf "$arbeit/$1"
	cp -r "$arbeit/basis" "$arbeit/$1"
	cp "$2" "$arbeit/$1/.a-check.yml"
}

mkdir "$arbeit/basis"
git -C "$root" archive HEAD | tar -x -C "$arbeit/basis"
cp "$arbeit/basis/.a-check.yml" "$arbeit/alt.yml"

# Konfigurationen: jede eine Ableitung der bestehenden
BE_OHNE='build_edges:
  dialect: gradle-kotlin
  files: ["**/build.gradle.kts"]'
# Drei Verzeichnisnamen (blf-api, open-iam-access, open-iam-provisioning) gibt es zweimal, weil das Beispielverzeichnis
# von architecture-fixtures sie wiederholt; a-check nennt sie sonst "ohne Modulverzeichnis".
MODULES='  modules: {":blf-api": "blf/ports/blf-api", ":open-iam-access": "iam/application/open-iam-access", ":open-iam-provisioning": "iam/application/open-iam-provisioning"}'
{ cat "$arbeit/alt.yml"; printf '%s\n' "$BE_OHNE"; } >"$arbeit/be-ohne-modules.yml"
{ cat "$arbeit/alt.yml"; printf '%s\n%s\n' "$BE_OHNE" "$MODULES"; } >"$arbeit/be.yml"
# ohne die Allowlists der Module (die Zeile fuer settings.gradle.kts bleibt)
grep -v '^  - {files: \["\(blf\|iam\)/' "$arbeit/be.yml" >"$arbeit/be-ohne-shapes.yml"
# Abdeckung als Befund und Zyklen; die Wurzel-Build-Datei verdrahtet nur und gehoert nach composition_root
sed 's#^composition_root: \["referenzanwendung/\*\*"\]#composition_root: ["referenzanwendung/**", "build.gradle.kts"]#' \
	"$arbeit/be.yml" >"$arbeit/abdeckung.yml"
printf 'coverage: fail\ncycles: fail\n' >>"$arbeit/abdeckung.yml"
awk '/^  kotlin:$/ {s=1} /^  java:$/ {s=2} {print} /^    mode: fixed-root$/ && s==1 {print "    strict: true"}' \
	"$arbeit/abdeckung.yml" >"$arbeit/strict-kotlin.yml"
awk '/^  kotlin:$/ {s=1} /^  java:$/ {s=2} {print} /^    mode: fixed-root$/ && s>=1 {print "    strict: true"}' \
	"$arbeit/abdeckung.yml" >"$arbeit/strict-kotlin-java.yml"
# strings: ignore an jedem Eintrag unter constructs, dazu qualified_names und implements
awk '/^constructs:/ {c=1; print; next} c && /^[^ #]/ {c=0} c && /^  - \{pattern:/ {sub(/\}$/, ", strings: ignore}")} {print}' \
	"$arbeit/abdeckung.yml" >"$arbeit/alles.yml"
printf 'qualified_names: [kotlin]\nimplements:\n  - {iface_layer: app, impl_layer: adapter}\n' >>"$arbeit/alles.yml"

# 1. die bestehende Konfiguration, v0.25.0 und zum Vergleich v0.24.0
kopie alt "$arbeit/alt.yml"
lauf repo-alt "$arbeit/alt"
lauf repo-alt-v0.24 "$arbeit/alt" "$ALT"
# 2. build_edges, ohne und mit modules
kopie be-ohne-modules "$arbeit/be-ohne-modules.yml"
lauf repo-build-edges-ohne-modules "$arbeit/be-ohne-modules"
kopie be "$arbeit/be.yml"
lauf repo-build-edges "$arbeit/be"
# 3. Abdeckung, Zyklen, strict
kopie abdeckung "$arbeit/abdeckung.yml"
lauf repo-abdeckung "$arbeit/abdeckung"
kopie strict-kotlin "$arbeit/strict-kotlin.yml"
lauf repo-strict-kotlin "$arbeit/strict-kotlin"
kopie strict-kotlin-java "$arbeit/strict-kotlin-java.yml"
lauf repo-strict-kotlin-java "$arbeit/strict-kotlin-java"
# 4. alles zusammen
kopie alles "$arbeit/alles.yml"
lauf repo-alles "$arbeit/alles"

# 5. die Beispiele von architecture-fixtures, wie tools/repo/architecture-fixtures.sh sie legt: nur was a-check liest
beispiele() { # <name> <konfiguration>
	rm -rf "$arbeit/$1"
	mkdir -p "$arbeit/$1/tools/repo"
	cp -r "$arbeit/basis/blf" "$arbeit/basis/iam" "$arbeit/basis/referenzanwendung" "$arbeit/basis/settings.gradle.kts" \
		"$arbeit/$1/"
	cp "$arbeit/basis/tools/repo/architecture-settings.gradle.kts" "$arbeit/$1/tools/repo/"
	cp -r "$arbeit/basis/tools/repo/architecture/beispiele/baum/." "$arbeit/$1/"
	cp "$2" "$arbeit/$1/.a-check.yml"
}
beispiele bsp-alt "$arbeit/alt.yml"
lauf beispiele-alt "$arbeit/bsp-alt"
beispiele bsp-be "$arbeit/be.yml"
lauf beispiele-build-edges "$arbeit/bsp-be"
beispiele bsp-ohne-shapes "$arbeit/be-ohne-shapes.yml"
lauf beispiele-build-edges-ohne-shapes "$arbeit/bsp-ohne-shapes"
# Sperrliste der Typmodule als forbidden_constructs der Schicht iam-types statt als Zone der constructs
grep -v -e '(java\\.sql|javax|java\\.io' -e '(Thread|Runtime|ProcessBuilder' "$arbeit/be.yml" >"$arbeit/sperrliste.yml"
cat >>"$arbeit/sperrliste.yml" <<'YML'
forbidden_constructs:
  iam-types: ["java.sql.", "javax.", "java.io.", "java.nio.", "java.net.", "java.lang.reflect.", "java.lang.invoke.",
    "kotlin.reflect.full.", "jdk.", "sun.", "com.sun.", "Thread.", "Thread(", "Runtime.", "ProcessBuilder", "System.",
    "ClassLoader", "Class.forName"]
YML
beispiele bsp-sperrliste "$arbeit/sperrliste.yml"
lauf beispiele-sperrliste "$arbeit/bsp-sperrliste"
# Die vier Muster der JDK-Technik ohne Import aus constructs, dafuer qualified_names (die Muster stehen schon in tech)
grep -v -F -e "{pattern: '\\bjava\\.sql\\.'" -e "{pattern: '\\bjavax\\.sql\\.'" \
	-e "{pattern: '\\bjavax\\.naming\\.'" -e "{pattern: '\\bcom\\.sun\\.jndi\\.'" "$arbeit/be.yml" >"$arbeit/ohne-jdk.yml"
printf 'qualified_names: [kotlin]\n' >>"$arbeit/ohne-jdk.yml"
beispiele bsp-ohne-jdk "$arbeit/ohne-jdk.yml"
lauf beispiele-ohne-jdk-constructs "$arbeit/bsp-ohne-jdk"
{
	echo "erwartet.txt gegen beispiele-alt (Befund-Zeilen als Multimenge); leer heisst gleich:"
	diff <(sed -e '/^[[:space:]]*#/d' -e '/^[[:space:]]*$/d' -e 's/^[^ ]* //' \
		"$arbeit/basis/tools/repo/architecture/beispiele/erwartet.txt" | sort) <(menge beispiele-alt) || true
	echo
	echo "beispiele-alt gegen beispiele-build-edges (< nur alt, > nur mit build_edges):"
	diff <(menge beispiele-alt) <(menge beispiele-build-edges) || true
	echo
	echo "beispiele-build-edges gegen beispiele-build-edges-ohne-shapes (< nur mit shapes, > nur ohne):"
	diff <(menge beispiele-build-edges) <(menge beispiele-build-edges-ohne-shapes) || true
	echo
	echo "beispiele-build-edges gegen beispiele-sperrliste (< nur mit constructs, > nur mit forbidden_constructs):"
	diff <(menge beispiele-build-edges) <(menge beispiele-sperrliste) || true
	echo
	echo "beispiele-build-edges gegen beispiele-ohne-jdk-constructs (< nur mit constructs, > nur mit qualified_names):"
	diff <(menge beispiele-build-edges) <(menge beispiele-ohne-jdk-constructs) || true
} >"$here/beispiele-vergleich.txt"

# 6. ein ausgeschriebener Name ohne Import: Kern nennt einen IAM-Typ voll qualifiziert
fqn() { # <name> <konfiguration>
	kopie "$1" "$2"
	mkdir -p "$arbeit/$1/blf/core/blf-engine/$K/blf/engine/beispiel" \
		"$arbeit/$1/iam/application/open-iam-identity/$K/iam/identity/beispiel"
	printf 'package io.github.pt9912.openiam.blf.engine.beispiel\n\nclass FqnOhneImport(\n    val ziel: io.github.pt9912.openiam.iam.identity.beispiel.B07Ziel? = null,\n)\n' \
		>"$arbeit/$1/blf/core/blf-engine/$K/blf/engine/beispiel/FqnOhneImport.kt"
	printf 'package io.github.pt9912.openiam.iam.identity.beispiel\n\nclass B07Ziel\n' \
		>"$arbeit/$1/iam/application/open-iam-identity/$K/iam/identity/beispiel/B07Ziel.kt"
}
fqn fqn-alt "$arbeit/alt.yml"
lauf repo-fqn-alt "$arbeit/fqn-alt"
fqn fqn-alles "$arbeit/alles.yml"
lauf repo-fqn-alles "$arbeit/fqn-alles"

# 7. Allowlists gegen build_edges: je Modul alle anderen Module als Abhaengigkeit
python3 -I "$here/allowlist-vergleich.py" "$arbeit/basis" "$arbeit/vergleich" "$arbeit/be-ohne-shapes.yml" "$IMAGE" \
	>"$here/allowlist-vergleich.txt"

# 8. Zeit, warm: zwoelf Laeufe je Fall, die ersten zwei verworfen, Median
median() { sort -n | awk '{a[NR]=$1} END {print (NR % 2 ? a[(NR+1)/2] : (a[NR/2]+a[NR/2+1])/2)}'; }
zeit() { # <bezeichnung> <image> <verzeichnis>
	local i a b werte=""
	for i in $(seq 1 12); do
		a=$(date +%s%N)
		docker run --rm --network none -v "$3:/src:ro" "$2" /src >/dev/null 2>&1 || true
		b=$(date +%s%N)
		[ "$i" -gt 2 ] && werte="$werte$(( (b - a) / 1000000 ))
"
	done
	printf '%s: Median %s ms, kleinster %s ms, groesster %s ms\n' "$1" "$(printf '%s' "$werte" | median)" \
		"$(printf '%s' "$werte" | sort -n | head -1)" "$(printf '%s' "$werte" | sort -n | tail -1)"
}
mkdir "$arbeit/leer"
printf 'version: 1\nlanguages:\n  kotlin: ["**/*.kt"]\nlayers:\n  a: ["a/**"]\nedges: []\n' >"$arbeit/leer/.a-check.yml"
{
	zeit "v0.25.0, leerer Baum (Start des Containers)" "$IMAGE" "$arbeit/leer"
	zeit "v0.24.0, bestehende Konfiguration" "$ALT" "$arbeit/alt"
	zeit "v0.25.0, bestehende Konfiguration" "$IMAGE" "$arbeit/alt"
	zeit "v0.25.0, mit build_edges" "$IMAGE" "$arbeit/be"
	zeit "v0.25.0, mit build_edges, Abdeckung, Zyklen" "$IMAGE" "$arbeit/abdeckung"
	zeit "v0.25.0, alles zusammen" "$IMAGE" "$arbeit/alles"
	echo "gescannte Dateien: $(find "$arbeit/alt" \( -name '*.kt' -o -name '*.java' \) -not -path '*/src/test/*' \
		-not -path "$arbeit/alt/tools/*" -not -path "$arbeit/alt/docs/*" -not -path "$arbeit/alt/build-logic/*" \
		-not -path "$arbeit/alt/.harness/*" | wc -l) Quelldateien, $(find "$arbeit/alt" -name build.gradle.kts \
		-not -path "$arbeit/alt/tools/*" -not -path "$arbeit/alt/docs/*" -not -path "$arbeit/alt/build-logic/*" \
		-not -path "$arbeit/alt/.harness/*" | wc -l) Build-Dateien"
} >"$here/zeit.txt"
