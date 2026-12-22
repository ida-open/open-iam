#!/usr/bin/env bash
# Probe zu ADR-0074: a-check v0.26.0 netzlos ueber Kopien des eingecheckten Baums (git archive HEAD).
# Aufruf: bash lauf.sh  (aus diesem Verzeichnis; `bash lauf.sh zeit` misst allein die Dauer);
# braucht Docker, git, python3 und bc. Schreibt <name>.out, .err und .exit neben dieses Skript sowie zeit.txt.
# Die .a-check.yml des Repositories und alle Dateien im Baum bleiben
# unberuehrt: jede Aenderung betrifft nur eine Kopie unter mktemp.
set -euo pipefail
IMAGE="ghcr.io/pt9912/a-check@sha256:dee4e097e106c1c2d2ab909ee8cec41e285b86a9a9ac19354d03b90b2cfa81db" # v0.26.0 (a-check.mk)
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
#   strings  `strings: ignore` an jedem Eintrag unter constructs, der ihn noch nicht traegt
#   qn       `qualified_names: [kotlin]`, dazu entfallen die vier constructs-Eintraege fuer java.sql, javax.sql,
#            javax.naming und com.sun.jndi
#   qnd      `qualified_names: [kotlin]`, die vier constructs-Eintraege bleiben unveraendert
#   qnj      `qualified_names: [kotlin]`, die vier constructs-Eintraege bleiben und tragen zusaetzlich die Zone
#            /src/main/kotlin/: fuer Kotlin gilt allein qualified_names, fuer Java der Eintrag
#   qnjava   `qualified_names: [kotlin, java]`
#   ai       allowed_imports fuer die Schicht iam-types: genau die Typen aus SPEC-254, die ein Import voraussetzt
#            (BigDecimal, LocalDate, Instant, UUID; fuer Java dazu java.util.List) und die Pakete von blf-api und der Typmodule
#   ai-ohne-api  wie ai ohne die beiden Pakete
#   sperr    die Pakete der Sperrliste der Typmodule als forbidden_constructs der Schicht iam-types statt als constructs
#   psp-fc   forbidden_constructs fuer ProcessStepPort an den Driving-Schichten
#   psp-c    constructs fuer ProcessStepPort mit Zone (mit der Verdrahtung der Referenzanwendung) und
#            composition_root: forbid
#   cycles   `cycles: fail`
#   strict   `strict: true` unter resolution.kotlin und resolution.java
#   lit      ein Muster, das die Literale "sslfactory" und "socketFactory" sucht; lit-strings: dazu strings: ignore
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
                       "blf/core/blf-process/, blf/testing/blf-testing/, blf/adapters/driven/blf-process-temporal/, "
                       "referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/], "
                       "composition_root: forbid}")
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
        if 'strings' in modus and 'strings:' not in z:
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
if 'ai' in modus or 'ai-ohne-api' in modus:
    vor += ('allowed_imports:\n  iam-types: ["java.math.BigDecimal", "java.time.LocalDate", "java.time.Instant", '
            '"java.util.UUID", "java.util.List"' + ('' if 'ai-ohne-api' in modus else ', "io.github.pt9912.openiam.blf.api.", '
            '"io.github.pt9912.openiam.iam.types."') + ']\n')
if 'strict' in modus:
    t = t.replace('\n    mode: fixed-root\n', '\n    mode: fixed-root\n    strict: true\n')
if 'lit' in modus or 'lit-strings' in modus:
    t = t.replace('\nconstructs:\n', '\nconstructs:\n  - {pattern: \'"(sslfactory|socketFactory)"\', match: regex, '
                  'adapter: [blf/adapters/]' + (', strings: ignore' if 'lit-strings' in modus else '') + '}\n', 1)
fc = []
if 'sperr' in modus:
    fc.append('  iam-types: ["java.sql.", "javax.", "java.io.", "java.nio.", "java.net.", "java.lang.reflect.", '
              '"java.lang.invoke.", "kotlin.reflect.full.", "jdk.", "sun.", "com.sun."]')
if 'psp-fc' in modus:
    fc += ['  driving: ["ProcessStepPort"]', '  blf-engine-driving: ["ProcessStepPort"]']
for z in fc:
    # eine Schicht, die schon eine Verbotsliste fuehrt, bekommt den Eintrag dazu
    schicht, liste = z.split(': [', 1)
    kopf = '\n' + schicht + ':\n    ['
    if kopf in t:
        t = t.replace(kopf, kopf + liste[:-1] + ', ', 1)
    else:
        t = t.replace('\nforbidden_constructs:\n', '\nforbidden_constructs:\n' + z + '\n', 1)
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
	git -C "$root" archive HEAD .a-check.yml settings.gradle.kts tools/repo/architecture-settings.gradle.kts \
		tools/repo/architecture-referenzanwendung.gradle.kts blf iam \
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

# Die neue Konfiguration laesst die Eintraege unter constructs, wie sie sind; NEUS setzt dazu strings: ignore (verworfen)
NEU=qnd+ai+coverage
NEUS=strings+$NEU

# Zeit: Wandzeit eines Laufs ueber den Baum ohne Beispiele, zwoelf Laeufe je Fall, abwechselnd: bestehende und neue
# Konfiguration, dazu der Baum des Commits 7a7216217 (Pin v0.26.0, 2026-12-02) mit seiner eigenen Konfiguration als
# Vergleich unter derselben Last. Kopf: Rechner und Last vor und nach der Messung
zeit() {
	mkdir "$arbeit/repo-1202"
	git -C "$root" archive 7a7216217 .a-check.yml settings.gradle.kts tools/repo/architecture-settings.gradle.kts blf iam \
		referenzanwendung | tar -x -C "$arbeit/repo-1202"
	[ -d "$arbeit/repo-alt" ] || kopie repo-alt -
	[ -d "$arbeit/repo-neu" ] || kopie repo-neu $NEU
	echo "# Sekunden je Lauf von docker run, abwechselnd, zwoelf Laeufe je Fall; $(date +%F), $(nproc) Kerne"
	echo "# Last vorher: $(cat /proc/loadavg); laufende make: $(pgrep -cx make || true)"
	for _ in $(seq 12); do
		for fall in repo-1202 repo-alt repo-neu; do
			a=$(date +%s.%N)
			docker run --rm --network none -v "$arbeit/$fall:/src:ro" "$IMAGE" /src >/dev/null 2>&1 || true
			b=$(date +%s.%N)
			echo "$fall $(echo "$b - $a" | bc)"
		done
	done
	echo "# Last nachher: $(cat /proc/loadavg); laufende make: $(pgrep -cx make || true)"
}
[ "${1:-}" != zeit ] || { zeit >"$here/zeit.txt"; exit 0; }

# 1. Der Baum ohne Beispiele, bestehende und neue Konfiguration: Exit 0, 0 Befunde
kopie repo-alt - ; lauf repo-alt "$arbeit/repo-alt"
kopie repo-neu $NEU ; lauf repo-neu "$arbeit/repo-neu"
kopie repo-schalter $NEUS ; lauf repo-schalter "$arbeit/repo-schalter"

# 2. Die Beispiele des Bestands, bestehend und neu; neu dazu Beispiel 42 (ein Import ausserhalb der geschlossenen Liste),
#    Beispiel 43 (eine Quelldatei in keiner Schicht)
kopie beispiele-alt - beispiele ; lauf beispiele-alt "$arbeit/beispiele-alt"
kopie beispiele-neu $NEU beispiele
datei beispiele-neu "iam/types/open-iam-access-types/$K/iam/access/types/beispiel/B42Import.kt" \
'package io.github.pt9912.openiam.iam.access.types.beispiel

import java.util.concurrent.atomic.AtomicLong

data class B42Import(val zaehler: AtomicLong)'
datei beispiele-neu "werkzeuge/neu/$K/beispiel/B43OhneSchicht.kt" \
'package io.github.pt9912.openiam.beispiel

class B43OhneSchicht'
lauf beispiele-neu "$arbeit/beispiele-neu"
kopie beispiele-schalter $NEUS beispiele ; lauf beispiele-schalter "$arbeit/beispiele-schalter"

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
	datei "$1" "iam/types/open-iam-access-types/$K/iam/types/access/art/ProbeArt.kt" 'package io.github.pt9912.openiam.iam.types.access.art

enum class ProbeArt { A, B }'
	datei "$1" "iam/types/open-iam-access-types/$J/iam/types/access/JavaEigen.java" 'package io.github.pt9912.openiam.iam.types.access;

import io.github.pt9912.openiam.iam.types.access.art.ProbeArt;

public record JavaEigen(ProbeArt a) {}'
	datei "$1" "$TYP/ApiWildcard.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

import io.github.pt9912.openiam.blf.api.*

class ApiWildcard'
	datei "$1" "$TYP/Stdlib.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

import java.util.*
import kotlin.collections.List
import kotlin.jvm.JvmInline

@JvmInline
value class Stdlib(val a: List<String>)'
}
kopie typmodul-liste $NEU ; liste typmodul-liste ; lauf typmodul-liste "$arbeit/typmodul-liste"

kopie typmodul-liste-ohne-api qnd+ai-ohne-api+coverage ; liste typmodul-liste-ohne-api
lauf typmodul-liste-ohne-api "$arbeit/typmodul-liste-ohne-api"

# 3c. Ein Import in einer Java-Datei des Kerns auf eine Kotlin-Klasse der IAM-Anwendungsschicht, dieselbe Zeile in Kotlin
kopie java-kante $NEU
datei java-kante "$JKERN/JavaKante.java" 'package io.github.pt9912.openiam.blf.engine.probe;

import io.github.pt9912.openiam.iam.access.RoleResponsibilities;

public class JavaKante { }'
datei java-kante "$KERN/KotlinKante.kt" 'package io.github.pt9912.openiam.blf.engine.probe

import io.github.pt9912.openiam.iam.access.RoleResponsibilities'
lauf java-kante "$arbeit/java-kante"

# 3d. Eine erlaubte Modulkante mit falscher Rolle: ein Driving Adapter der Governance nennt die Hauptrolle von
#     open-iam-access, in Java und in Kotlin
kopie java-rolle $NEU
datei java-rolle "iam/application/open-iam-governance/$J/iam/governance/adapter/driving/JavaRolle.java" \
'package io.github.pt9912.openiam.iam.governance.adapter.driving;

import io.github.pt9912.openiam.iam.access.RoleResponsibilities;

public class JavaRolle { }'
datei java-rolle "iam/application/open-iam-governance/$K/iam/governance/adapter/driving/KotlinRolle.kt" \
'package io.github.pt9912.openiam.iam.governance.adapter.driving

import io.github.pt9912.openiam.iam.access.RoleResponsibilities'
lauf java-rolle "$arbeit/java-rolle"

# 4. Namen in Zeichenketten: im Kern Reflexion auf JDK-Technik und auf ein Paket der zweiten Rolle und ein Fehlertext, im
#    Typmodul Reflexion auf das Netz und Class.forName; bestehend, neu und neu mit strings: ignore an jedem Eintrag
treiber() {
	datei "$1" "$KERN/Treiber.kt" 'package io.github.pt9912.openiam.blf.engine.probe

class Treiber {
    val a = Class.forName("java.sql.DriverManager")
    val b = Class.forName("javax.naming.InitialContext")
    val c = Class.forName("io.github.pt9912.openiam.blf.engine.adapter.driving.Worker")
    val d = "Fehler bei java.sql.Connection"
}'
	datei "$1" "$TYP/Netz.kt" 'package io.github.pt9912.openiam.iam.access.types.probe

class Netz {
    val a = Netz::class.java.classLoader.loadClass("java.net.Socket")
    val b = Class.forName("java.io.File")
}'
}
kopie zeichenkette-alt - ; treiber zeichenkette-alt ; lauf zeichenkette-alt "$arbeit/zeichenkette-alt"
kopie zeichenkette-neu $NEU ; treiber zeichenkette-neu ; lauf zeichenkette-neu "$arbeit/zeichenkette-neu"
kopie zeichenkette-schalter $NEUS ; treiber zeichenkette-schalter
lauf zeichenkette-schalter "$arbeit/zeichenkette-schalter"

# 4a. Ein Muster, das ein Literal in Anfuehrungszeichen sucht, ohne und mit strings: ignore
literal() {
	datei "$1" "$KERN/Literal.kt" 'package io.github.pt9912.openiam.blf.engine.probe

val eigenschaft = "sslfactory"'
}
kopie literal-ohne $NEU+lit ; literal literal-ohne ; lauf literal-ohne "$arbeit/literal-ohne"
kopie literal-mit $NEU+lit-strings ; literal literal-mit ; lauf literal-mit "$arbeit/literal-mit"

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
kopie java-ohne-eintraege qn+ai+coverage ; jdk java-ohne-eintraege
lauf java-ohne-eintraege "$arbeit/java-ohne-eintraege"
kopie java-doppelt $NEU ; jdk java-doppelt ; lauf java-doppelt "$arbeit/java-doppelt"
kopie java-zone qnj+ai+coverage ; jdk java-zone ; lauf java-zone "$arbeit/java-zone"
kopie qualified-names-java qnjava+ai+coverage ; lauf qualified-names-java "$arbeit/qualified-names-java"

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

# 6. Zyklen als Schalter: ueber den Baum und ueber die Beispiele des Bestands (neue Konfiguration, dazu der Schalter)
kopie zyklen-repo $NEU+cycles ; lauf zyklen-repo "$arbeit/zyklen-repo"
kopie zyklen-beispiele $NEU+cycles beispiele ; lauf zyklen-beispiele "$arbeit/zyklen-beispiele"

# 6a. strict und build_edges ueber den Baum
kopie strict-repo $NEU+strict ; lauf strict-repo "$arbeit/strict-repo"
kopie build-edges-repo $NEU+be ; lauf build-edges-repo "$arbeit/build-edges-repo"

# 6b. Abdeckung: eine Quelldatei in einem Verzeichnis ohne Schicht, mit dem Schalter und ohne ihn
kopie abdeckung-ohne-schicht $NEU
datei abdeckung-ohne-schicht "werkzeuge/neu/$K/X.kt" 'package io.github.pt9912.openiam

class X'
lauf abdeckung-ohne-schicht "$arbeit/abdeckung-ohne-schicht"
kopie ohne-schicht-ohne-schalter qnd+ai
datei ohne-schicht-ohne-schalter "werkzeuge/neu/$K/X.kt" 'package io.github.pt9912.openiam

class X'
lauf ohne-schicht-ohne-schalter "$arbeit/ohne-schicht-ohne-schalter"

# 7. Schluessel, die etwas aus der Pruefung nehmen: Fundort und Wirkung in a-check v0.26.0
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

# 8. Zeit
zeit >"$here/zeit.txt"
