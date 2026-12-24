package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.engine.Evaluator
import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Struktur der tatsächlich gebauten Hauptartefakte für die wertgebundene Kandidatengrundlage. */
internal class CandidateOriginStructureTest {
    private val engine = Evaluator::class.java
    private val evaluated = engine.declaredClasses.single { it.simpleName == "Evaluated" }
    private val processStep = processType("ProcessCommandStep")
    private val candidate = processType("CheckedProcessCandidate")
    private val historyOrigin = processType("CheckedHistoryOrigin")

    /** @spec SPEC-457 Nr. 5 e) */
    @Test
    fun `Werttraeger besitzt obligatorischen unveraenderlichen Positionsbezug`() {
        assertTrue(Modifier.isPrivate(evaluated.modifiers))
        assertEquals(emptySet<ValueFinding>(), valueFindings(evaluated))
        val calls = callsInModule(engine)
        assertConstructionSites(calls, evaluated, setOf(engine.name, evaluated.name))
        val result = engine.declaredClasses.single { it.simpleName == "CandidateValue" }
        assertConstructionSites(calls, result, setOf(engine.name, result.name))
    }

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `Vorbereitung verwendet obligatorisch die gepruefte Kandidatengrundlage`() {
        assertPrivateConstruction(candidate)
        assertPrivateConstruction(historyOrigin)
        val prepare = processStep.declaredMethods.single { it.name == "prepare" }
        assertTrue(Modifier.isPrivate(prepare.modifiers))
        assertTrue(candidate in prepare.parameterTypes)
        val calls = callsInModule(processStep)
        assertConstructionSites(calls, candidate, setOf(candidate.name, candidate.name + "\$Companion"))
        assertConstructionSites(calls, historyOrigin, setOf(historyOrigin.name, historyOrigin.name + "\$Companion"))
        val rawTarget = "io/github/pt9912/openiam/blf/api/ProcessCandidateCommandHandler.prepare:"
        assertEquals(emptySet<CallFinding>(), boundaryFindings(
            calls, Boundary(processStep.name, "prepare", candidate.name, rawTarget),
        ))
        val choose = processType("ProcessStandwahl")
        for ((factory, place) in listOf("original" to "originalCandidate", "locked" to "choose")) {
            assertEquals(emptySet<CallFinding>(), boundaryFindings(calls, Boundary(
                choose.name, place, null, candidate.name.replace('.', '/') + "\$Companion.$factory:",
            )))
        }
        assertEquals(emptySet<CallFinding>(), boundaryFindings(calls, Boundary(
            processType("ProcessVersionHistory").name, "checkedForeign", null,
            historyOrigin.name.replace('.', '/') + "\$Companion.verify:",
        )))
    }

    @Test
    fun `Strukturpruefung unterscheidet technische Werte und neutrale Aufrufformen`() {
        assertEquals(emptySet<ValueFinding>(), valueFindings(NeutralValue::class.java))
        assertEquals(setOf(ValueFinding.FIELD, ValueFinding.CONSTRUCTOR), valueFindings(NeutralUnboundValue::class.java))
        val target = NeutralReceiver::class.java.name.replace('.', '/') + ".record:"
        val bound = NeutralBoundCall::class.java
        assertEquals(emptySet<CallFinding>(), boundaryFindings(callsIn(bound), Boundary(
            bound.name, "prepare", NeutralCertificate::class.java.name, target,
        )))
        val unbound = NeutralUnboundCall::class.java
        assertEquals(setOf(CallFinding.SIGNATURE), boundaryFindings(callsIn(unbound), Boundary(
            unbound.name, "prepare", NeutralCertificate::class.java.name, target,
        )))
        assertEquals(setOf(CallFinding.OWNER), boundaryFindings(callsIn(bound), Boundary(
            unbound.name, "prepare", NeutralCertificate::class.java.name, target,
        )))
        val absent = NeutralAbsentCall::class.java
        assertEquals(setOf(CallFinding.COUNT), boundaryFindings(callsIn(absent), Boundary(
            absent.name, "prepare", NeutralCertificate::class.java.name, target,
        )))
        val repeated = NeutralRepeatedCall::class.java
        assertEquals(setOf(CallFinding.COUNT), boundaryFindings(callsIn(repeated), Boundary(
            repeated.name, "prepare", NeutralCertificate::class.java.name, target,
        )))
    }

    private fun assertPrivateConstruction(type: Class<*>) {
        val constructors = type.declaredConstructors.filterNot { it.isSynthetic }
        assertTrue(constructors.isNotEmpty())
        assertTrue(constructors.all { Modifier.isPrivate(it.modifiers) })
    }

    private fun assertConstructionSites(calls: List<Call>, type: Class<*>, owners: Set<String>) {
        val target = type.name.replace('.', '/') + ".\"<init>\":"
        val constructors = calls.filter { it.target.startsWith(target) }
        assertTrue(constructors.isNotEmpty())
        assertTrue(constructors.all { it.owner in owners })
    }

    private fun processType(name: String): Class<*> =
        Class.forName("io.github.pt9912.openiam.blf.process.$name", false, javaClass.classLoader)

    private fun valueFindings(type: Class<*>): Set<ValueFinding> = buildSet {
        val field = type.declaredFields.singleOrNull { it.name == "reads" }
        if (field == null || !Modifier.isFinal(field.modifiers) || field.type != List::class.java) {
            add(ValueFinding.FIELD)
        }
        if (type.declaredConstructors.isEmpty() ||
            type.declaredConstructors.any { List::class.java !in it.parameterTypes }
        ) add(ValueFinding.CONSTRUCTOR)
    }

    private fun boundaryFindings(calls: List<Call>, boundary: Boundary): Set<CallFinding> = buildSet {
        val matches = calls.filter { it.target.startsWith(boundary.target) }
        if (matches.size != 1) add(CallFinding.COUNT)
        for (call in matches) {
            if (call.owner != boundary.owner || !call.method.contains(" ${boundary.method}(")) add(CallFinding.OWNER)
            if (boundary.parameter != null && !call.method.contains(boundary.parameter)) add(CallFinding.SIGNATURE)
        }
    }

    private fun callsInModule(anchor: Class<*>): List<Call> {
        val root = location(anchor)
        val entries = if (Files.isDirectory(root)) {
            Files.walk(root).use { files ->
                files.filter { Files.isRegularFile(it) }.map { root.relativize(it).toString() }.toList()
            }
        } else {
            ZipFile(root.toFile()).use { archive -> archive.entries().asSequence().map { it.name }.toList() }
        }
        val names = entries.filter { it.startsWith("io/github/pt9912/openiam/") && it.endsWith(".class") }
            .map { it.removeSuffix(".class").replace('/', '.') }.sorted()
        assertTrue(names.isNotEmpty())
        return inspect(root, names)
    }

    private fun callsIn(type: Class<*>): List<Call> = inspect(location(type), listOf(type.name))

    private fun location(type: Class<*>) = Path.of(type.protectionDomain.codeSource.location.toURI())

    private fun inspect(root: Path, names: List<String>): List<Call> {
        val executable = Path.of(System.getProperty("java.home"), "bin", "javap")
        assertTrue(Files.isExecutable(executable))
        val output = Files.createTempFile("openiam-jvm-structure-", ".txt")
        try {
            val process = ProcessBuilder(listOf(executable.toString(), "-p", "-c", "-s", "-classpath", root.toString()) + names)
                .redirectErrorStream(true).redirectOutput(output.toFile()).start()
            if (!process.waitFor(45, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                error("JVM-Strukturprüfung hat die Laufzeitgrenze überschritten")
            }
            assertEquals(0, process.exitValue(), "JDK-Strukturprüfung")
            return readCalls(Files.readAllLines(output))
        } finally {
            Files.deleteIfExists(output)
        }
    }

    private fun readCalls(lines: List<String>): List<Call> {
        val calls = mutableListOf<Call>()
        var owner = ""
        var method = ""
        for (line in lines) {
            if (!line.startsWith(' ')) {
                val declaration = OWNER.find(line)
                if (declaration != null) {
                    owner = declaration.groupValues[1]
                    method = ""
                }
            } else if (line.startsWith("  ") && !line.startsWith("    ") && line.endsWith(';') && '(' in line) {
                method = line.trim()
            }
            val comment = line.substringAfter("// ", "")
            if (comment.startsWith("Method ") || comment.startsWith("InterfaceMethod ")) {
                val symbol = comment.substringAfter(' ')
                val target = if (symbol.substringBefore(':').contains('.')) symbol
                    else owner.replace('.', '/') + ".$symbol"
                calls += Call(owner, method, target)
            }
        }
        return calls
    }

    private data class Call(val owner: String, val method: String, val target: String)
    private data class Boundary(val owner: String, val method: String, val parameter: String?, val target: String)
    private enum class CallFinding { COUNT, OWNER, SIGNATURE }
    private enum class ValueFinding { FIELD, CONSTRUCTOR }

    private class NeutralValue(val value: String, val reads: List<String>)
    private class NeutralUnboundValue(val value: String)
    private class NeutralCertificate(val value: String)
    private interface NeutralReceiver { fun record(value: String) }
    private class NeutralBoundCall {
        fun prepare(receiver: NeutralReceiver, proof: NeutralCertificate) = receiver.record(proof.value)
    }
    private class NeutralUnboundCall {
        fun prepare(receiver: NeutralReceiver, value: String) = receiver.record(value)
    }

    private class NeutralAbsentCall {
        fun prepare(proof: NeutralCertificate): String = proof.value
    }
    private class NeutralRepeatedCall {
        fun prepare(receiver: NeutralReceiver, proof: NeutralCertificate) {
            receiver.record(proof.value)
            receiver.record(proof.value)
        }
    }

    private companion object {
        val OWNER = Regex("(?:class|interface) ([A-Za-z0-9_.$]+)")
    }
}
