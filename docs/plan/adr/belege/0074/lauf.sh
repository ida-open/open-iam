#!/usr/bin/env bash
# Probe zu ADR-0074: a-check v0.25.0 netzlos ueber Kopien des eingecheckten Baums (git archive HEAD).
# Aufruf: bash lauf.sh  (aus diesem Verzeichnis); braucht Docker, git, python3 und bc. Schreibt <name>.out, .err und
# .exit neben dieses Skript sowie zeit.txt. Die .a-check.yml des Repositories und alle Dateien im Baum bleiben
# unberuehrt: jede Aenderung betrifft nur eine Kopie unter mktemp.
set -euo pipefail
IMAGE="ghcr.io/pt9912/a-check@sha256:c7a81ebad61c6a9d134bc215288660a44334f22f908a2877867ade701231d776" # v0.25.0
here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
root="$(git -C "$here" rev-parse --show-toplevel)"
arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT
K=src/main/kotlin/io/github/pt9912/openiam

# lauf <name> <verzeichnis>: Ausgaben neben dieses Skript
lauf() {
	set +e
	docker run --rm --network none -v "$2:/src:ro" "$IMAGE" /src >"$here/$1.out" 2>"$here/$1.err"
	echo $? >"$here/$1.exit"
	set -e
}

# konfig <ziel> <modus>: leitet die .a-check.yml der Kopie <ziel> von der bestehenden ab. Modus, durch + verbunden:
#   strings  `strings: ignore` an jedem Eintrag unter constructs
#   qn       `qualified_names: [kotlin]`, dazu entfallen die vier constructs-Eintraege fuer java.sql, javax.sql,
#            javax.naming und com.sun.jndi
#   ai       allowed_imports fuer die Schicht iam-types: genau die JDK-Datentypen aus SPEC-254
#   sperr    die Pakete der Sperrliste der Typmodule als forbidden_constructs der Schicht iam-types statt als constructs
#   psp-fc   forbidden_constructs fuer ProcessStepPort an den Driving-Schichten
#   psp-c    constructs fuer ProcessStepPort mit Zone und composition_root: forbid
#   cycles   `cycles: fail`
#   coverage `coverage: fail` (ohne build_edges)
cat >"$arbeit/konfig.py" <<'PY'
import re, sys
ziel, modus = sys.argv[1], sys.argv[2].split('+')
zeilen = open(ziel).read().split('\n')
aus, inc = [], False
for z in zeilen:
    if z.startswith('constructs:'):
        inc = True
        aus.append(z)
        if 'psp-c' in modus:
            aus.append("  - {pattern: '\\bProcessStepPort\\b', match: regex, adapter: [blf/ports/blf-api/, "
                       "blf/core/blf-process/, blf/adapters/driven/blf-process-temporal/], composition_root: forbid}")
        continue
    if inc and z and not z.startswith(' '):
        inc = False
    if inc and z.startswith('  - {pattern:'):
        if 'qn' in modus and re.search(r"pattern: '\\b(java\\.sql|javax\\.sql|javax\\.naming|com\\.sun\\.jndi)\\\.'", z):
            continue
        if 'sperr' in modus and z.startswith("  - {pattern: '\\b(java\\.sql|javax|java\\.io"):
            continue
        if 'strings' in modus:
            z = z[:-1] + ', strings: ignore}'
    aus.append(z)
t = '\n'.join(aus)
vor = ''
if 'qn' in modus:
    vor += 'qualified_names: [kotlin]\n'
if 'ai' in modus:
    vor += 'allowed_imports:\n  iam-types: ["java.math.BigDecimal", "java.time.LocalDate", "java.time.Instant", "java.util.UUID"]\n'
fc = []
if 'sperr' in modus:
    fc.append('  iam-types: ["java.sql.", "javax.", "java.io.", "java.nio.", "java.net.", "java.lang.reflect.", '
              '"java.lang.invoke.", "kotlin.reflect.full.", "jdk.", "sun.", "com.sun."]')
if 'psp-fc' in modus:
    fc += ['  driving: ["ProcessStepPort"]', '  blf-engine-driving: ["ProcessStepPort"]']
if fc:
    vor += 'forbidden_constructs:\n' + '\n'.join(fc) + '\n'
top = ''
if 'cycles' in modus:
    top += 'cycles: fail\n'
if 'coverage' in modus:
    top += 'coverage: fail\n'
if top:
    t = t.replace('\nlayers:', '\n' + top + 'layers:', 1)
if vor:
    t = t.replace('\ntech:\n', '\n' + vor + 'tech:\n', 1)
open(ziel, 'w').write(t)
PY

# kopie <name> <modus> [mit-beispielen]: eine Kopie des Baums, Konfiguration abgeleitet; mit Beispielen liegt der
# Beispielbaum darueber, wie in tools/repo/architecture-fixtures.sh
kopie() {
	mkdir "$arbeit/$1"
	git -C "$root" archive HEAD .a-check.yml settings.gradle.kts tools/repo/architecture-settings.gradle.kts blf iam \
		referenzanwendung | tar -x -C "$arbeit/$1"
	[ "${3:-}" = beispiele ] && cp -r "$root/tools/repo/architecture/beispiele/baum/." "$arbeit/$1/"
	[ "$2" = - ] || python3 "$arbeit/konfig.py" "$arbeit/$1/.a-check.yml" "$2"
	return 0
}
# datei <kopie> <pfad> <inhalt>: eine Quelldatei in die Kopie
datei() {
	mkdir -p "$arbeit/$1/$(dirname "$2")"
	printf '%s\n' "$3" >"$arbeit/$1/$2"
}
TYP="iam/types/open-iam-access-types/$K/probe"
KERN="blf/core/blf-engine/$K/blf/engine/probe"

# 1. Der Baum ohne Beispiele, bestehende und neue Konfiguration: Exit 0, 0 Befunde
kopie repo-alt - ; lauf repo-alt "$arbeit/repo-alt"
kopie repo-neu strings+qn+ai ; lauf repo-neu "$arbeit/repo-neu"

# 2. Die Beispiele (19 Dateien), bestehend und neu; neu dazu Beispiel 20: ein Import ausserhalb der geschlossenen Liste
kopie beispiele-alt - beispiele ; lauf beispiele-alt "$arbeit/beispiele-alt"
kopie beispiele-neu strings+qn+ai beispiele
datei beispiele-neu "iam/types/open-iam-access-types/$K/iam/access/types/beispiel/B20Import.kt" \
'package io.github.pt9912.openiam.iam.access.types.beispiel

import java.util.concurrent.atomic.AtomicLong

data class B20Import(val zaehler: AtomicLong)'
lauf beispiele-neu "$arbeit/beispiele-neu"

# 3. Ein Typmodul mit fuenf Dateien: erlaubte Importe, ein Import ausserhalb der Liste, gesperrte Importe, ausgeschriebene
#    Namen, eine Zeichenkette. Dazu Variante `sperr` (Pakete als forbidden_constructs).
fuenf() {
	datei "$1" "$TYP/Erlaubt.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import io.github.pt9912.openiam.blf.api.Foo

data class Erlaubt(val a: BigDecimal, val b: Instant, val c: LocalDate, val d: UUID, val e: Foo)'
	datei "$1" "$TYP/Unlisted.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

import java.util.concurrent.atomic.AtomicLong

data class Unlisted(val a: AtomicLong)'
	datei "$1" "$TYP/Gesperrt.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

import java.io.File
import kotlin.reflect.full.memberProperties
import kotlin.io.path.Path

data class Gesperrt(val a: File)'
	datei "$1" "$TYP/Fqn.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

data class Fqn(val a: java.sql.Connection, val b: java.util.concurrent.Executor)'
	datei "$1" "$TYP/Zeichen.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

data class Zeichen(val a: String = "java.net.URI und java.io.File")'
}
kopie typmodul-alt - ; fuenf typmodul-alt ; lauf typmodul-alt "$arbeit/typmodul-alt"
kopie typmodul-neu strings+qn+ai ; fuenf typmodul-neu ; lauf typmodul-neu "$arbeit/typmodul-neu"
kopie typmodul-sperr strings+qn+ai+sperr ; fuenf typmodul-sperr ; lauf typmodul-sperr "$arbeit/typmodul-sperr"

# 4. Eine Zeichenkette im Kern: ein Name im Fehlertext und Class.forName mit einem JDK-Namen
treiber() {
	datei "$1" "$KERN/Treiber.kt" 'package io.github.pt9912.openiam.blf.engine.probe

class Treiber {
    val k = Class.forName("java.sql.Driver")
    val m = "Fehler bei java.sql.Connection"
}'
}
kopie zeichenkette-alt - ; treiber zeichenkette-alt ; lauf zeichenkette-alt "$arbeit/zeichenkette-alt"
kopie zeichenkette-neu strings+qn+ai ; treiber zeichenkette-neu ; lauf zeichenkette-neu "$arbeit/zeichenkette-neu"

# 5. ProcessStepPort: ein Driving Adapter im Modul, die Referenzanwendung (composition_root) und der Worker des
#    Prozess-Adapters; einmal als forbidden_constructs je Driving-Schicht, einmal als constructs mit Zone
psp() {
	datei "$1" "blf/adapters/driving/blf-spring-boot-starter/$K/blf/spring/probe/Rest.kt" \
'package io.github.pt9912.openiam.blf.spring.probe

class Rest(val p: io.github.pt9912.openiam.blf.api.ProcessStepPort)'
	datei "$1" "referenzanwendung/$K/probe/RestRef.kt" \
'package io.github.pt9912.openiam.probe

class RestRef(val p: io.github.pt9912.openiam.blf.api.ProcessStepPort)'
	datei "$1" "blf/adapters/driven/blf-process-temporal/$K/blf/process/temporal/adapter/driving/Worker.kt" \
'package io.github.pt9912.openiam.blf.process.temporal.adapter.driving

class Worker(val p: io.github.pt9912.openiam.blf.api.ProcessStepPort)'
}
kopie processstepport-forbidden strings+qn+ai+psp-fc ; psp processstepport-forbidden
lauf processstepport-forbidden "$arbeit/processstepport-forbidden"
kopie processstepport-constructs strings+qn+ai+psp-c ; psp processstepport-constructs
lauf processstepport-constructs "$arbeit/processstepport-constructs"

# 6. Zyklen und Abdeckung als Schalter: ueber den Baum und ueber die Beispiele (neue Konfiguration, dazu der Schalter);
#    Abdeckung dazu mit einem Modul, das Quelltext hat und in keiner Schicht liegt
kopie zyklen-repo strings+qn+ai+cycles ; lauf zyklen-repo "$arbeit/zyklen-repo"
kopie zyklen-beispiele strings+qn+ai+cycles beispiele ; lauf zyklen-beispiele "$arbeit/zyklen-beispiele"
kopie abdeckung-repo strings+qn+ai+coverage ; lauf abdeckung-repo "$arbeit/abdeckung-repo"
kopie abdeckung-beispiele strings+qn+ai+coverage beispiele ; lauf abdeckung-beispiele "$arbeit/abdeckung-beispiele"
kopie abdeckung-ohne-schicht strings+qn+ai+coverage
datei abdeckung-ohne-schicht "werkzeuge/neu/$K/X.kt" 'package io.github.pt9912.openiam

class X'
lauf abdeckung-ohne-schicht "$arbeit/abdeckung-ohne-schicht"
kopie ohne-schicht-ohne-schalter strings+qn+ai
datei ohne-schicht-ohne-schalter "werkzeuge/neu/$K/X.kt" 'package io.github.pt9912.openiam

class X'
lauf ohne-schicht-ohne-schalter "$arbeit/ohne-schicht-ohne-schalter"

# 7. Zeit: Wandzeit eines Laufs ueber den Baum ohne Beispiele, warm, zwoelf Laeufe je Konfiguration
{
	echo "# Sekunden je Lauf von docker run ueber repo-alt und repo-neu, in dieser Reihenfolge, zwoelf Laeufe je Fall"
	for fall in repo-alt repo-neu; do
		for _ in $(seq 12); do
			a=$(date +%s.%N)
			docker run --rm --network none -v "$arbeit/$fall:/src:ro" "$IMAGE" /src >/dev/null 2>&1 || true
			b=$(date +%s.%N)
			echo "$fall $(echo "$b - $a" | bc)"
		done
	done
} >"$here/zeit.txt"
