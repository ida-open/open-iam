package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.DirectoryFacts
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.InstallationManifestRead
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.InstallationManifestWrite
import io.github.pt9912.openiam.blf.engine.BoundInitializationParticipant
import io.github.pt9912.openiam.blf.engine.ModuleBinding
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.engine.RegisteredComposition
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresInstallationManifestStore
import io.github.pt9912.openiam.referenzanwendung.komposition.IdentityArchiveStartup
import java.io.File
import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.opentest4j.AssertionFailedError

/** Struktur der tatsächlichen gebauten Erzeuger und Empfänger der Manifestbelege. */
class ManifestWiringTest {
    private val registry = ModuleRegistry::class.java
    private val registration = registry.declaredClasses.single { RegisteredComposition::class.java.isAssignableFrom(it) }
    private val emptyProof = EmptyModuleProof::class.java
    private val bound = BoundInitializationParticipant::class.java
    private val locations = checkNotNull(System.getProperty("openiam.manifest.runtimeClasspath"))
        .split(File.pathSeparator).map { Path.of(it).toAbsolutePath().normalize() }
        .filter { Files.isDirectory(it) || Files.isRegularFile(it) && it.toString().endsWith(".jar") }.distinct()

    /** @spec SPEC-076 · geschlossene Erzeugung und tatsächliche Empfänger der Modulevidenz */
    @Test
    fun `die Belegformen besitzen nur ihre gebundenen Erzeuger und Empfänger`() {
        assertTrue(Modifier.isPrivate(registration.modifiers))
        val anchors = listOf(registry, emptyProof, Basiskomposition::class.java, PostgresInstallationManifestStore::class.java)
        assertTrue(anchors.all { location(it) in locations }) { "Produktiver Klassenpfad: $locations" }
        for (type in listOf(emptyProof, bound)) {
            val constructors = type.declaredConstructors.filterNot { it.isSynthetic }
            assertTrue(constructors.isNotEmpty() && constructors.all { Modifier.isPrivate(it.modifiers) })
        }
        val remove = InstallationManifestWrite::class.java.declaredMethods.single { it.name == "remove" }
        assertEquals(listOf(emptyProof), remove.parameterTypes.toList())
        val start = registry.declaredMethods.single { it.name == "start" }
        assertEquals(RegisteredComposition::class.java, start.parameterTypes.first())
        val register = registry.declaredMethods.single { it.name == "register" }
        assertTrue(register.genericParameterTypes.single().typeName.contains(bound.name))

        val calls = callsTo(listOf(registry, registration, emptyProof, bound, InstallationManifestWrite::class.java))
        assertOnlyConstructedIn(calls, registration, setOf(registry.name, registration.name))
        assertOnlyConstructedIn(calls, emptyProof, setOf(emptyProof.name, emptyProof.name + "\$Companion"))
        assertOnlyConstructedIn(calls, bound, setOf(bound.name, bound.name + "\$Companion"))

        val starts = calls.filter { it.target.startsWith(internalName(registry) + ".start:") }
        assertEquals(setOf(Basiskomposition::class.java.name, BlfModelComposition::class.java.name), starts.map { it.owner }.toSet())
        assertEquals(3, starts.size)
        val helper = "io.github.pt9912.openiam.referenzanwendung.ReferenceModuleRegistryKt"
        val registrations = calls.filter { it.owner != registry.name && it.target.startsWith(internalName(registry) + ".register:") }
        assertEquals(listOf(helper), registrations.map { it.owner })
        val initializations = calls.filter { it.target.startsWith(helper.replace('.', '/') + ".registerForInitialization:") }
        assertEquals(setOf(IdentityArchiveStartup::class.java.name + "Kt", BlfModelComposition::class.java.name),
            initializations.map { it.owner }.toSet())
        assertEquals(3, initializations.size)
    }

    /** @spec SPEC-428 Nr. 8 · gebundene Kern- und Wirkungsnachweise auf dem tatsächlichen Aufrufweg */
    @Test
    fun `der tatsächliche Engine-Empfänger verwendet die nachgewiesenen Kernfunktionen`() {
        val statements = inspect(location(registry), listOf(registry.name))
        val binding = ModuleBinding::class.java
        assertTrue(binding.isSealed)
        assertEquals(setOf(ModuleBinding.Complete::class.java, ModuleBinding.Missing::class.java,
            ModuleBinding.Unreadable::class.java), binding.permittedSubclasses.toSet())
        val unreadable = internalName(ModuleBinding.Unreadable::class.java) + ".\"<init>\":"
        assertOrderedCalls(statements, registry.name, "activeBinding(", listOf(
            internalName(InstallationManifestStore::class.java) + ".read:",
            internalName(InstallationManifestRead::class.java) + ".readComplete:",
            internalName(DirectoryFacts::class.java) + ".getArtifactNames:",
            "io/github/pt9912/openiam/blf/engine/ModuleBindingKernel.missing:",
            "java/util/Set.isEmpty:",
            internalName(ModuleBinding.Complete::class.java) + ".INSTANCE:",
            internalName(ModuleBinding.Missing::class.java) + ".\"<init>\":",
        ))
        assertOrderedCalls(statements, registry.name, "binding(", listOf(
            "io/github/pt9912/openiam/blf/api/UnitOfWork.execute:", unreadable,
        ))
        assertOrderedCalls(statements, registry.name, "requireReplayBinding(", listOf(
            internalName(registry) + ".activeBinding:", unreadable,
        ))
        val factsKernel = "io/github/pt9912/openiam/blf/engine/ManifestFactsKernel.completeEmpty:"
        val proofFactory = internalName(emptyProof) + "\$Companion.proveEmpty:"
        val remove = internalName(InstallationManifestWrite::class.java) + ".remove:"
        val exclusion = "io/github/pt9912/openiam/blf/api/ModuleUseStore.tryExclude:"
        val inspect = internalName(InstallationManifestWrite::class.java) + ".inspect:"
        val path = listOf(exclusion, inspect, "io/github/pt9912/openiam/blf/api/ModuleUseStore.provenEmpty:",
            factsKernel, proofFactory, remove)
        assertOrderedCalls(statements, registry.name, "deregister", path)
        assertThrows<AssertionFailedError> {
            assertOrderedCalls(statements.filterNot { it.target.startsWith(exclusion) }, registry.name, "deregister", path)
        }
        assertOrderedCalls(statements, registry.name, "register(", listOf(
            internalName(registry) + ".requireParticipants:",
            "io/github/pt9912/openiam/blf/api/UnitOfWork.execute:",
            internalName(registration) + ".\"<init>\":",
        ))
        val startWork = statements.filter { it.owner == registry.name && it.method.contains(" start(") }
        assertOrderedCalls(startWork, registry.name, "start", listOf(internalName(registry) + ".requireParticipants:", "kotlin/jvm/functions/Function0.invoke:"))
        val bindingOwner = bound.name + "\$Companion"
        val bindCalls = inspect(location(bound), listOf(bindingOwner))
        assertOrderedCalls(bindCalls, bindingOwner, "bind", listOf(
            "io/github/pt9912/openiam/blf/engine/ManifestPortKernel.active:",
            internalName(bound) + ".\"<init>\":",
        ))
    }

    @Test
    fun `neutrale deklarierte Schritte belegen die Empfänger- und Reihenfolgeprüfung`() {
        val receiver = NeutralSteps::class.java
        val owner = NeutralSequence::class.java
        val target = internalName(receiver)
        val expected = listOf("$target.label:", "$target.display:")
        val calls = inspect(location(owner), listOf(owner.name))
        assertOrderedCalls(calls, owner.name, "arrange", expected)
        assertThrows<AssertionFailedError> { assertOrderedCalls(calls, receiver.name, "arrange", expected) }
        assertThrows<AssertionFailedError> { assertOrderedCalls(calls, owner.name, "arrange", expected.reversed()) }
    }

    @Test
    fun `neutrale Resultatform belegt die symbolische Feld- und Erzeugerprüfung`() {
        val owner = NeutralFactory::class.java
        val calls = inspect(location(owner), listOf(owner.name))
        val expected = listOf(internalName(NeutralLabel::class.java) + ".INSTANCE:",
            internalName(NeutralDisplay::class.java) + ".\"<init>\":")
        assertOrderedCalls(calls, owner.name, "build", expected)
        assertThrows<AssertionFailedError> { assertOrderedCalls(calls, owner.name, "build", expected.reversed()) }
    }

    private data object NeutralLabel
    private class NeutralDisplay(val label: NeutralLabel)
    private class NeutralFactory {
        fun build() = NeutralDisplay(NeutralLabel)
    }

    private class NeutralSteps {
        fun label(): String = "Probe"
        fun display(): String = "Anzeige"
    }

    private class NeutralSequence {
        fun arrange(steps: NeutralSteps): String = steps.label() + steps.display()
    }

    private fun assertOnlyConstructedIn(calls: List<ManifestCall>, type: Class<*>, owners: Set<String>) {
        val constructors = calls.filter { it.target.startsWith(internalName(type) + ".\"<init>\":") }
        assertTrue(constructors.isNotEmpty()) { type.name }
        assertTrue(constructors.all { it.owner in owners }) { constructors.toString() }
    }

    private fun assertOrderedCalls(calls: List<ManifestCall>, owner: String, methodFragment: String, targets: List<String>) {
        val candidates = calls.filter { it.owner == owner && it.method.contains(methodFragment) }
        val groups = candidates.groupBy { it.method }.values
        assertTrue(groups.any { group ->
            val positions = targets.map { target -> group.indexOfFirst { it.target.startsWith(target) } }
            targets.all { target -> group.count { it.target.startsWith(target) } == 1 } &&
                positions.zipWithNext().all { (first, next) -> first < next }
        }) { "$owner $methodFragment: $candidates" }
    }

    private fun callsTo(types: List<Class<*>>): List<ManifestCall> {
        val targets = types.map(::internalName)
        return locations.flatMap { root ->
            val names = matchingClasses(root, targets)
            if (names.isEmpty()) emptyList() else inspect(root, names)
        }
    }

    private fun matchingClasses(root: Path, targets: List<String>): List<String> {
        // Konstantenpool-Vorauswahl: der tatsächliche symbolische Empfängertyp steht im Classfile.
        fun relevant(bytes: ByteArray): Boolean = bytes.toString(Charsets.ISO_8859_1).let { contents -> targets.any { it in contents } }
        val names = if (Files.isDirectory(root)) {
            val projectClasses = root.resolve("io/github/pt9912/openiam")
            if (!Files.isDirectory(projectClasses)) return emptyList()
            Files.walk(projectClasses).use { files ->
                files.filter { Files.isRegularFile(it) && it.toString().endsWith(".class") }
                    .filter { relevant(Files.readAllBytes(it)) }
                    .map { root.relativize(it).toString() }.toList()
            }
        } else {
            ZipFile(root.toFile()).use { archive ->
                archive.entries().asSequence().filter { it.name.startsWith("io/github/pt9912/openiam/") && it.name.endsWith(".class") }
                    .filter { entry -> archive.getInputStream(entry).use { relevant(it.readBytes()) } }
                    .map { it.name }.toList()
            }
        }
        return names.map { it.removeSuffix(".class").replace('/', '.') }.sorted()
    }

    private fun inspect(root: Path, names: List<String>): List<ManifestCall> {
        val executable = Path.of(System.getProperty("java.home"), "bin", "javap")
        assertTrue(Files.isExecutable(executable))
        val output = Files.createTempFile("openiam-manifest-jvm-", ".txt")
        try {
            val process = ProcessBuilder(listOf(executable.toString(), "-p", "-c", "-s", "-classpath", root.toString()) + names)
                .redirectErrorStream(true).redirectOutput(output.toFile()).start()
            if (!process.waitFor(45, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                error("Manifeststrukturprüfung hat die Laufzeitgrenze überschritten")
            }
            assertEquals(0, process.exitValue(), Files.readString(output))
            return readCalls(Files.readAllLines(output))
        } finally {
            Files.deleteIfExists(output)
        }
    }

    private fun readCalls(lines: List<String>): List<ManifestCall> {
        val calls = mutableListOf<ManifestCall>()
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
            if (comment.startsWith("Method ") || comment.startsWith("InterfaceMethod ") || comment.startsWith("Field ")) {
                val symbol = comment.substringAfter(' ')
                val target = if (symbol.substringBefore(':').contains('.')) symbol
                    else owner.replace('.', '/') + ".$symbol"
                calls += ManifestCall(owner, method, target)
            }
        }
        return calls
    }

    private fun location(type: Class<*>) = Path.of(type.protectionDomain.codeSource.location.toURI()).toAbsolutePath().normalize()
    private fun internalName(type: Class<*>) = type.name.replace('.', '/')

    private data class ManifestCall(val owner: String, val method: String, val target: String)

    private companion object {
        val OWNER = Regex("(?:class|interface) ([A-Za-z0-9_$.]+)")
    }
}
