package io.github.pt9912.openiam.blf.testing.architecture

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.isRegularFile

/** Der ungestempelte Lauf beobachtet die tatsächlich gebundenen Hauptquellsätze und dieselbe neutrale Prüfform. */
class WriterFitnessTest {
    private val input = readManifest(Path.of(checkNotNull(System.getProperty("openiam.writerFitness.input"))))

    /** @spec SPEC-082 ARCH-NEG-41 · tatsächliche Hauptquellen einschließlich Ressourcen. */
    @Test
    fun `Die gebundenen Hauptquellsätze sind vollständig geprüft und ohne Schreiberbefund`() {
        val actual = input.group("main")
        assertTrue(actual.sets.isNotEmpty(), "keine Hauptquellsätze ermittelt")
        assertTrue(actual.sets.groupBy { it.module }.values.all { sets ->
            sets.map { it.kind }.toSet() == setOf("kotlin", "java", "resources")
        })
        val result = checkWriters(actual)
        assertEquals(actual.files.toSet(), result.checked)
        assertEquals(emptyList<Finding>(), result.findings, result.findings.joinToString("\n"))
    }

    /** @spec SPEC-082 ARCH-NEG-42 · neutraler vollständiger Satz mit abgegrenzten Paket- und Schemaorten. */
    @Test
    fun `Neutrale Quellsätze halten die genaue Modul Wurzel Datei und Befundmenge`() {
        val fixture = input.group("fixture")
        val modules = setOf("open-iam-access", "open-iam-identity", "open-iam-governance", "empty")
        val kinds = setOf("kotlin", "java", "resources")
        assertEquals(modules.flatMap { module -> kinds.map { kind -> module to kind } }.toSet(),
            fixture.sets.map { it.module to it.kind }.toSet())
        val roots = fixture.roots.map { root -> Triple(root.module, root.kind, relative(fixture, root.module, root.path)) }.toSet()
        val expectedRoots = modules.flatMap { module -> kinds.map { kind -> Triple(module, kind, "src/main/$kind") } }.toSet() +
            Triple("open-iam-access", "kotlin", "additional/kotlin")
        assertEquals(expectedRoots, roots)
        val expected = fixtureFiles()
        assertEquals(expected, fixture.files.map { it.module to relative(fixture, it.module, it.path) }.toSet())
        val ignored = input.group("excluded")
        assertEquals(setOf("open-iam-access" to "src/test/kotlin/Excluded.kt"),
            ignored.files.map { it.module to relative(ignored, it.module, it.path) }.toSet())
        assertTrue(fixture.files.none { it.path in ignored.files.map(SourceFile::path) })
        val result = checkWriters(fixture)
        assertEquals(fixture.files.toSet(), result.checked)
        val found = result.findings.map { finding ->
            Triple(finding.file.module, relative(fixture, finding.file.module, finding.file.path), "${finding.line}: ${finding.rule}")
        }.toSet()
        val expectedFindings = setOf(
            Triple("open-iam-governance", "src/main/kotlin/Outside.kt", "1: ARCH-NEG-41"),
            Triple("open-iam-access", "src/main/kotlin/Outside.kt", "1: ARCH-NEG-41"),
            Triple("open-iam-access", "src/main/kotlin/Outside.kt", "2: ARCH-NEG-41"),
            Triple("open-iam-access", "src/main/kotlin/io/github/pt9912/openiam/iam/access/grantx/Neighbor.kt", "1: ARCH-NEG-41"),
            Triple("open-iam-access", "src/main/java/Outside.java", "1: ARCH-NEG-41"),
            Triple("open-iam-access", "additional/kotlin/Extra.kt", "1: ARCH-NEG-41"),
            Triple("open-iam-access", "src/main/resources/fixture.sql", "1: ARCH-NEG-41"),
            Triple("open-iam-access", "src/main/resources/META-INF/open-iam/schema/open-iam-access.yaml.extra.yaml", "1: ARCH-NEG-41"),
            Triple("open-iam-identity", "src/main/kotlin/Outside.kt", "1: ARCH-NEG-42"),
            Triple("open-iam-identity", "src/main/kotlin/Outside.kt", "2: ARCH-NEG-42"),
            Triple("open-iam-identity", "src/main/kotlin/Outside.kt", "3: ARCH-NEG-42"),
            Triple("open-iam-identity", "src/main/resources/fixture.sql", "1: ARCH-NEG-42"),
        )
        assertEquals(expectedFindings, found)
        assertEquals(expectedFindings.size, result.findings.size)
    }

    /** @spec SPEC-082 ARCH-NEG-41 und ARCH-NEG-42 · fehlende Eingaben und Lesefehler ergeben Fehler. */
    @Test
    fun `Fehlende Ermittlung und jede nicht lesbare geschuldete Quelle werden erkannt`() {
        val fixture = input.group("fixture")
        assertTrue(input.discoveryFailure)
        val first = fixture.files.first()
        val missing = first.copy(path = first.root.resolve("fehlende-neutrale-quelle.kt"))
        assertThrows<IllegalStateException> { checkWriters(fixture.copy(files = fixture.files + missing)) }
        assertThrows<IOException> {
            checkWriters(fixture) { file ->
                if (file == first.path) throw IOException("neutrale Lesefehlerprobe")
                Files.readAllLines(file)
            }
        }
        assertThrows<IllegalStateException> { checkWriters(fixture.copy(sets = emptyList())) }
    }

    private fun fixtureFiles(): Set<Pair<String, String>> = setOf(
        "open-iam-governance" to "src/main/kotlin/Outside.kt",
        "open-iam-access" to "src/main/kotlin/Outside.kt",
        "open-iam-access" to "src/main/kotlin/io/github/pt9912/openiam/iam/access/grant/Writer.kt",
        "open-iam-access" to "src/main/kotlin/io/github/pt9912/openiam/iam/access/grantx/Neighbor.kt",
        "open-iam-access" to "src/main/java/Outside.java",
        "open-iam-access" to "additional/kotlin/Extra.kt",
        "open-iam-access" to "src/main/resources/fixture.sql",
        "open-iam-access" to "src/main/resources/META-INF/open-iam/schema/open-iam-access.yaml",
        "open-iam-access" to "src/main/resources/META-INF/open-iam/schema/open-iam-access.yaml.extra.yaml",
        "open-iam-identity" to "src/main/kotlin/Outside.kt",
        "open-iam-identity" to "src/main/kotlin/io/github/pt9912/openiam/iam/identity/sourcelink/Writer.kt",
        "open-iam-identity" to "src/main/resources/fixture.sql",
        "open-iam-identity" to "src/main/resources/META-INF/open-iam/schema/open-iam-identity.yaml",
    )

    private fun relative(input: Inventory, module: String, path: Path): String =
        input.sets.first { it.module == module }.directory.relativize(path).toString().replace('\\', '/')
}

private data class SourceSetInput(val module: String, val directory: Path, val kind: String)
private data class SourceRoot(val module: String, val kind: String, val path: Path)
private data class SourceFile(val module: String, val kind: String, val root: Path, val path: Path)
private data class Inventory(val sets: List<SourceSetInput>, val roots: List<SourceRoot>, val files: List<SourceFile>)
private data class InputManifest(val groups: Map<String, Inventory>, val discoveryFailure: Boolean) {
    fun group(name: String): Inventory = checkNotNull(groups[name])
}
private data class Finding(val file: SourceFile, val line: Int, val rule: String) {
    override fun toString() = "${file.path}:$line: $rule"
}
private data class ScanResult(val checked: Set<SourceFile>, val findings: List<Finding>)

private fun readManifest(path: Path): InputManifest {
    val rows = Files.readAllLines(path).map { it.split('\t') }
    val failure = rows.singleOrNull { it.first() == "discovery-failure" } == listOf("discovery-failure", "true")
    val groups = rows.filter { it.first() != "discovery-failure" }.groupBy { it.first() }.mapValues { (_, entries) ->
        check(entries.all { it.size == if (it[1] == "file") 6 else 5 })
        val sets = entries.filter { it[1] == "set" }.map { SourceSetInput(it[2], Path.of(it[3]), it[4]) }
        val roots = entries.filter { it[1] == "root" }.map { SourceRoot(it[2], it[3], Path.of(it[4])) }
        val files = entries.filter { it[1] == "file" }.map { SourceFile(it[2], it[3], Path.of(it[4]), Path.of(it[5])) }
        check(sets.size + roots.size + files.size == entries.size)
        Inventory(sets, roots, files)
    }
    return InputManifest(groups, failure)
}

private data class WriterRule(val id: String, val name: String, val module: String, val packagePath: String, val schema: String) {
    val pattern = Regex("\\b${Regex.escape(name)}\\b", RegexOption.IGNORE_CASE)
}

private val rules = listOf(
    WriterRule("ARCH-NEG-41", "iam_access_grant", "open-iam-access", "io/github/pt9912/openiam/iam/access/grant", "open-iam-access.yaml"),
    WriterRule("ARCH-NEG-42", "iam_source_link", "open-iam-identity", "io/github/pt9912/openiam/iam/identity/sourcelink", "open-iam-identity.yaml"),
)

private fun checkWriters(input: Inventory, read: (Path) -> List<String> = { Files.readAllLines(it) }): ScanResult {
    check(input.sets.isNotEmpty()) { "Hauptquellsatz fehlt" }
    val sets = input.sets.associateBy { it.module to it.kind }
    check(sets.size == input.sets.size)
    check(input.roots.all { (it.module to it.kind) in sets })
    check(input.files.size == input.files.toSet().size)
    val checked = linkedSetOf<SourceFile>()
    val findings = mutableListOf<Finding>()
    for (file in input.files) {
        val set = checkNotNull(sets[file.module to file.kind])
        check(SourceRoot(file.module, file.kind, file.root) in input.roots && file.path.startsWith(file.root))
        check(file.path.isRegularFile()) { "Eingabedatei fehlt: ${file.path}" }
        val lines = read(file.path)
        checked += file
        for ((index, line) in lines.withIndex()) {
            for (rule in rules) {
                if (allowed(file, set, rule)) continue
                rule.pattern.findAll(line).forEach { findings += Finding(file, index + 1, rule.id) }
            }
        }
    }
    check(checked == input.files.toSet())
    return ScanResult(checked, findings)
}

private fun allowed(file: SourceFile, set: SourceSetInput, rule: WriterRule): Boolean {
    if (file.module != rule.module) return false
    if (file.kind == "resources") {
        return file.path == set.directory.resolve("src/main/resources/META-INF/open-iam/schema/${rule.schema}")
    }
    val relative = file.root.relativize(file.path)
    return file.kind in setOf("kotlin", "java") && relative.parent?.startsWith(Path.of(rule.packagePath)) == true
}
