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
J=src/main/java/io/github/pt9912/openiam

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
#   qnd      `qualified_names: [kotlin]`, die vier constructs-Eintraege bleiben unveraendert
#   qnj      `qualified_names: [kotlin]`, die vier constructs-Eintraege bleiben und tragen zusaetzlich die Zone
#            /src/main/kotlin/: fuer Kotlin gilt allein qualified_names, fuer Java der Eintrag
#   qnjava   `qualified_names: [kotlin, java]`
#   ai       allowed_imports fuer die Schicht iam-types: genau die Typen aus SPEC-254, die ein Import voraussetzt
#            (BigDecimal, LocalDate, Instant, UUID; fuer Java dazu java.util.List)
#   sperr    die Pakete der Sperrliste der Typmodule als forbidden_constructs der Schicht iam-types statt als constructs
#   psp-fc   forbidden_constructs fuer ProcessStepPort an den Driving-Schichten
#   psp-c    constructs fuer ProcessStepPort mit Zone und composition_root: forbid
#   cycles   `cycles: fail`
#   coverage `coverage: fail` (ohne build_edges)
#   eng      das tech-Muster `datadog` als `^datadog\.` (match: regex)
#   be       build_edges (gradle-kotlin) ueber alle build.gradle.kts, ohne ignore_configurations
#   be-ign   wie be, dazu ignore_configurations: ["test*"] unter build_edges
#   ack      acknowledge: {port-scope: ...} an der Schicht kern-port
#   ack-app  acknowledge: {port-scope: ...} an der Schicht kern (Rolle app)
#   ign-top  ignore_configurations auf oberster Ebene
#   ack-top  acknowledge auf oberster Ebene
cat >"$arbeit/konfig.py" <<'PY'
import re, sys
ziel, modus = sys.argv[1], sys.argv[2].split('+')
zeilen = open(ziel).read().split('\n')
JDK = r"pattern: '\\b(java\\.sql|javax\\.sql|javax\\.naming|com\\.sun\\.jndi)\\\.'"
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
        if 'qn' in modus and re.search(JDK, z):
            continue
        if 'qnj' in modus and re.search(JDK, z):
            z = z[:-2] + ', /src/main/kotlin/]}'
        if 'sperr' in modus and z.startswith("  - {pattern: '\\b(java\\.sql|javax|java\\.io"):
            continue
        if 'strings' in modus:
            z = z[:-1] + ', strings: ignore}'
    if 'eng' in modus and z.startswith('  - {pattern: "datadog", adapter'):
        z = z.replace('{pattern: "datadog", adapter', "{pattern: '^datadog\\.', match: regex, adapter")
    if 'ack' in modus and z.startswith('  kern-port: {'):
        z = z[:-1] + ', acknowledge: {port-scope: "Probe"}}'
    if 'ack-app' in modus and z.startswith('  kern: {'):
        z = z[:-1] + ', acknowledge: {port-scope: "Probe"}}'
    aus.append(z)
t = '\n'.join(aus)
vor = ''
if 'qn' in modus or 'qnd' in modus or 'qnj' in modus:
    vor += 'qualified_names: [kotlin]\n'
if 'qnjava' in modus:
    vor += 'qualified_names: [kotlin, java]\n'
if 'ai' in modus:
    vor += ('allowed_imports:\n  iam-types: ["java.math.BigDecimal", "java.time.LocalDate", "java.time.Instant", '
            '"java.util.UUID", "java.util.List"]\n')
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
if 'be' in modus or 'be-ign' in modus:
    top += 'build_edges:\n  dialect: gradle-kotlin\n  files: ["**/build.gradle.kts"]\n'
    if 'be-ign' in modus:
        top += '  ignore_configurations: ["test*"]\n'
if 'ign-top' in modus:
    top += 'ignore_configurations: ["test*"]\n'
if 'ack-top' in modus:
    top += 'acknowledge: {port-scope: "Probe"}\n'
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
JKERN="blf/core/blf-engine/$J/blf/engine/probe"

NEU=strings+qnd+ai+coverage

# 1. Der Baum ohne Beispiele, bestehende und neue Konfiguration: Exit 0, 0 Befunde
kopie repo-alt - ; lauf repo-alt "$arbeit/repo-alt"
kopie repo-neu $NEU ; lauf repo-neu "$arbeit/repo-neu"

# 2. Die Beispiele (19 Dateien), bestehend und neu; neu dazu Beispiel 20 (ein Import ausserhalb der geschlossenen Liste),
#    Beispiel 21 (eine Quelldatei in keiner Schicht)
kopie beispiele-alt - beispiele ; lauf beispiele-alt "$arbeit/beispiele-alt"
kopie beispiele-neu $NEU beispiele
datei beispiele-neu "iam/types/open-iam-access-types/$K/iam/access/types/beispiel/B20Import.kt" \
'package io.github.pt9912.openiam.iam.access.types.beispiel

import java.util.concurrent.atomic.AtomicLong

data class B20Import(val zaehler: AtomicLong)'
datei beispiele-neu "werkzeuge/neu/$K/beispiel/B21OhneSchicht.kt" \
'package io.github.pt9912.openiam.beispiel

class B21OhneSchicht'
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
kopie typmodul-neu $NEU ; fuenf typmodul-neu ; lauf typmodul-neu "$arbeit/typmodul-neu"
kopie typmodul-sperr $NEU+sperr ; fuenf typmodul-sperr ; lauf typmodul-sperr "$arbeit/typmodul-sperr"

# 3b. Die geschlossene Liste: ein Typmodul in Kotlin und eines in Java mit allen Typen aus SPEC-254 (Kotlin: List, Long
#     und enum ohne Import; Java: dazu java.util.List), ein Kotlin-Typmodul mit Importen aus der Standardbibliothek
#     und mit Wildcard, dazu eine Java-Datei mit einem Import ausserhalb der Liste
liste() {
	datei "$1" "$TYP/Spec254.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class Art { A, B }

data class Spec254(
    val a: String, val b: Long, val c: Int, val d: Short, val e: Boolean, val f: BigDecimal, val g: LocalDate,
    val h: Instant, val i: UUID, val j: Art, val k: List<String>, val l: List<Long>,
)'
	datei "$1" "iam/types/open-iam-access-types/$J/probe/Spec254Java.java" 'package io.github.pt9912.openiam.probe;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record Spec254Java(String a, long b, BigDecimal c, LocalDate d, Instant e, UUID f, List<String> g, List<Long> h) {}'
	datei "$1" "iam/types/open-iam-access-types/$J/probe/JavaUnlisted.java" 'package io.github.pt9912.openiam.probe;

import java.util.Map;

public record JavaUnlisted(Map<String, String> a) {}'
	datei "$1" "iam/types/open-iam-access-types/$J/probe/JavaApi.java" 'package io.github.pt9912.openiam.probe;

import io.github.pt9912.openiam.blf.api.SchemaSnapshot;

public record JavaApi(SchemaSnapshot a) {}'
	datei "$1" "$TYP/Stdlib.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

import java.util.*
import kotlin.collections.List
import kotlin.jvm.JvmInline

@JvmInline
value class Stdlib(val a: List<String>)'
}
kopie typmodul-liste $NEU ; liste typmodul-liste ; lauf typmodul-liste "$arbeit/typmodul-liste"

# 4. Eine Zeichenkette im Kern: ein Name im Fehlertext und Class.forName mit einem JDK-Namen
treiber() {
	datei "$1" "$KERN/Treiber.kt" 'package io.github.pt9912.openiam.blf.engine.probe

class Treiber {
    val k = Class.forName("java.sql.Driver")
    val m = "Fehler bei java.sql.Connection"
}'
}
kopie zeichenkette-alt - ; treiber zeichenkette-alt ; lauf zeichenkette-alt "$arbeit/zeichenkette-alt"
kopie zeichenkette-neu $NEU ; treiber zeichenkette-neu ; lauf zeichenkette-neu "$arbeit/zeichenkette-neu"

# 4b. Ausgeschriebene Namen einer JDK-Technik im Kern: in Kotlin als Typ, in einem Vorlagen-Ausdruck (`${...}`) und mit einer
#     Technik ohne eigenen Eintrag unter constructs (Kafka), in Java als Feld. Fuenf Konfigurationen: bestehend;
#     qualified_names ohne die vier Eintraege fuer die JDK-Technik; qualified_names mit den vier Eintraegen unveraendert
#     (neu); qualified_names mit den vier Eintraegen und der Zone /src/main/kotlin/; qualified_names auch fuer Java
jdk() {
	datei "$1" "$KERN/K.kt" 'package io.github.pt9912.openiam.blf.engine.probe

class K(val c: java.sql.Connection, val d: javax.naming.Context)
class KV { val t = "${java.sql.Types.INTEGER}" }'
	datei "$1" "$KERN/V.kt" 'package io.github.pt9912.openiam.blf.engine.probe

class V { val t = "${org.apache.kafka.clients.producer.KafkaProducer::class}" }'
	datei "$1" "$JKERN/J.java" 'package io.github.pt9912.openiam.blf.engine.probe;

public class J { java.sql.Connection c; javax.naming.Context d; }'
}
kopie java-alt - ; jdk java-alt ; lauf java-alt "$arbeit/java-alt"
kopie java-ohne-eintraege strings+qn+ai+coverage ; jdk java-ohne-eintraege
lauf java-ohne-eintraege "$arbeit/java-ohne-eintraege"
kopie java-doppelt $NEU ; jdk java-doppelt ; lauf java-doppelt "$arbeit/java-doppelt"
kopie java-zone strings+qnj+ai+coverage ; jdk java-zone ; lauf java-zone "$arbeit/java-zone"
kopie qualified-names-java strings+qnjava+ai+coverage ; lauf qualified-names-java "$arbeit/qualified-names-java"

# 4c. Eigenschaftsketten im Kern, deren Teil ein tech-Muster trifft; dazu ein Import aus dem Paket datadog. Neue
#     Konfiguration, und mit dem Muster datadog als ^datadog\. (match: regex)
kette() {
	datei "$1" "$KERN/Kette.kt" 'package io.github.pt9912.openiam.blf.engine.probe

import datadog.trace.api.Tracer

class Org(val h2: Int)
class X(val org: Org)
class Cfg(val datadog: Boolean)
class Settings(val datadog: Cfg)

fun f(settings: Settings, x: X, mydatadogClient: List<Int>, t: Tracer) {
    val a = settings.datadog.datadog
    val b = x.org.h2
    val c = mydatadogClient.size
}'
}
kopie eigenschaftskette-neu $NEU ; kette eigenschaftskette-neu ; lauf eigenschaftskette-neu "$arbeit/eigenschaftskette-neu"
kopie eigenschaftskette-eng $NEU+eng ; kette eigenschaftskette-eng ; lauf eigenschaftskette-eng "$arbeit/eigenschaftskette-eng"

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
kopie processstepport-forbidden $NEU+psp-fc ; psp processstepport-forbidden
lauf processstepport-forbidden "$arbeit/processstepport-forbidden"
kopie processstepport-constructs $NEU+psp-c ; psp processstepport-constructs
lauf processstepport-constructs "$arbeit/processstepport-constructs"

# 6. Zyklen als Schalter: ueber den Baum und ueber die 19 Beispiele (neue Konfiguration, dazu der Schalter)
kopie zyklen-repo $NEU+cycles ; lauf zyklen-repo "$arbeit/zyklen-repo"
kopie zyklen-beispiele $NEU+cycles beispiele ; lauf zyklen-beispiele "$arbeit/zyklen-beispiele"

# 6b. Abdeckung: eine Quelldatei in einem Verzeichnis ohne Schicht, mit dem Schalter und ohne ihn
kopie abdeckung-ohne-schicht $NEU
datei abdeckung-ohne-schicht "werkzeuge/neu/$K/X.kt" 'package io.github.pt9912.openiam

class X'
lauf abdeckung-ohne-schicht "$arbeit/abdeckung-ohne-schicht"
kopie ohne-schicht-ohne-schalter strings+qnd+ai
datei ohne-schicht-ohne-schalter "werkzeuge/neu/$K/X.kt" 'package io.github.pt9912.openiam

class X'
lauf ohne-schicht-ohne-schalter "$arbeit/ohne-schicht-ohne-schalter"

# 7. Schluessel, die etwas aus der Pruefung nehmen: Fundort und Wirkung in a-check v0.25.0
#    ignore_configurations: unter build_edges; eine Kante aus einer Test-Konfiguration ist ohne den Schluessel ein
#    wrong-direction, mit ihm nicht; auf oberster Ebene Exit 2 (Feld unbekannt)
#    acknowledge: nur an einer Schicht mit der Rolle port, Form {port-scope: <Begruendung>}; an einer Schicht mit der
#    Rolle app und auf oberster Ebene Exit 2
kante() {
	printf 'dependencies { testImplementation(project(":open-iam-identity")) }\n' \
		>>"$arbeit/$1/blf/core/blf-rules/build.gradle.kts"
}
kopie schluessel-ignore-ohne $NEU+be ; kante schluessel-ignore-ohne
lauf schluessel-ignore-ohne "$arbeit/schluessel-ignore-ohne"
kopie schluessel-ignore-mit $NEU+be-ign ; kante schluessel-ignore-mit
lauf schluessel-ignore-mit "$arbeit/schluessel-ignore-mit"
kopie schluessel-ignore-oben $NEU+ign-top ; lauf schluessel-ignore-oben "$arbeit/schluessel-ignore-oben"
kopie schluessel-ack-port $NEU+ack ; lauf schluessel-ack-port "$arbeit/schluessel-ack-port"
kopie schluessel-ack-app $NEU+ack-app ; lauf schluessel-ack-app "$arbeit/schluessel-ack-app"
kopie schluessel-ack-oben $NEU+ack-top ; lauf schluessel-ack-oben "$arbeit/schluessel-ack-oben"

# 8. Zeit: Wandzeit eines Laufs ueber den Baum ohne Beispiele, warm, zwoelf Laeufe je Konfiguration, abwechselnd
{
	echo "# Sekunden je Lauf von docker run ueber repo-alt und repo-neu, abwechselnd, zwoelf Laeufe je Fall"
	for _ in $(seq 12); do
		for fall in repo-alt repo-neu; do
			a=$(date +%s.%N)
			docker run --rm --network none -v "$arbeit/$fall:/src:ro" "$IMAGE" /src >/dev/null 2>&1 || true
			b=$(date +%s.%N)
			echo "$fall $(echo "$b - $a" | bc)"
		done
	done
} >"$here/zeit.txt"
