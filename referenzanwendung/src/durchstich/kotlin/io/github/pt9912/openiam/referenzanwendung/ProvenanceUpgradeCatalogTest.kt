package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der Upgrade-Umfang folgt den Versionsschlüsseln und der vollständigen installierten Historienmenge. */
class ProvenanceUpgradeCatalogTest {
    private val registry = TypeRegistry.register(listOf(Types()))
    private val schema = Referenzschema.registry(registry).toByteArray()

    @Test
    fun `Typ audit_history behält die Objekttabelle und ergänzt beide echten Historien`(@TempDir work: Path) {
        val databases = databases(work, "history_names", schema)
        val plan = Files.createDirectory(work.resolve("plan"))
        generateProvenanceUpgrade(plan, schema.decodeToString())
        ObjectVersionProvenanceUpgrade.prepare(plan, "history-names", databases.source, databases.target)
        ObjectVersionProvenanceUpgrade.install(plan, databases.source)
        assertEquals(histories, provenanceTables(databases.sourceUrl))
    }

    @Test
    fun `Teilplan für eine Historie wird gegen beide vollständigen Kataloge vor DDL abgewiesen`(@TempDir work: Path) {
        val installed = databases(work, "history_complete", schema)
        val partialSchema = schemaTables(schema, setOf("obj_audit_history_history"))
        val partial = databases(work, "history_partial", partialSchema)
        val plan = Files.createDirectory(work.resolve("plan"))
        generateProvenanceUpgrade(plan, partialSchema.decodeToString())
        ObjectVersionProvenanceUpgrade.prepare(plan, "history-partial", partial.source, partial.target)
        assertIncomplete {
            ObjectVersionProvenanceUpgrade.prepare(plan, "partial-source", installed.source, partial.target)
        }
        assertIncomplete {
            ObjectVersionProvenanceUpgrade.prepare(plan, "partial-target", partial.source, installed.target)
        }
        val previous = installed.source().use { RegistryTextUpgrade.catalogDigest(it, histories) }
        assertIncomplete { ObjectVersionProvenanceUpgrade.install(plan, installed.source) }
        assertEquals(previous, installed.source().use { RegistryTextUpgrade.catalogDigest(it, histories) })
        assertEquals(emptySet<String>(), provenanceTables(installed.sourceUrl))
        assertEquals(histories, provenanceTables(installed.targetUrl))
    }

    private fun assertIncomplete(action: () -> Unit) {
        val failure = assertThrows<IllegalStateException> { action() }
        assertEquals("Die Menge der Objekthistorien weicht vom Plan ab", failure.message)
    }

    private fun databases(work: Path, name: String, neutral: ByteArray): Databases {
        val old = neutral.decodeToString().replace("      provenance: { type: json }\n", "").encodeToByteArray()
        val source = generatePostgresDdl(Files.createDirectory(work.resolve("${name}_old")), old)
        val target = generatePostgresDdl(Files.createDirectory(work.resolve("${name}_new")), neutral)
        return Databases(installProbeDdl("${name}_old", source), installProbeDdl("${name}_new", target))
    }

    private fun provenanceTables(url: String): Set<String> = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(
            "SELECT table_name FROM information_schema.columns " +
                "WHERE table_schema = 'public' AND column_name = 'provenance'",
        ).use { statement ->
            statement.executeQuery().use { rows ->
                buildSet { while (rows.next()) add(rows.getString(1)) }
            }
        }
    }

    private data class Databases(val sourceUrl: String, val targetUrl: String) {
        val source = { DriverManager.getConnection(sourceUrl) }
        val target = { DriverManager.getConnection(targetUrl) }
    }

    class Types : TypeModuleProvider {
        override val types = listOf(AuditHistory::class.java, ReviewRecord::class.java)
    }

    @ObjectType("audit_history")
    class AuditHistory

    @ObjectType("review_record")
    class ReviewRecord

    private val histories = setOf("obj_audit_history_history", "obj_review_record_history")
}

internal fun generateProvenanceUpgrade(directory: Path, neutral: String) {
    ObjectVersionProvenanceUpgrade.project(directory, neutral)
    val status = runSchemaGenerator(directory, "migrate", "--source=/probe/target.yaml",
        "--target=file:/probe/source.yaml", "--dialect=postgresql", "--target-version=19", "--strict",
        "--output=/probe/up.sql", "--report=/probe/report.json", "--report-format=json")
    assertEquals(0, status, Files.readString(directory.resolve("generator.log")))
}
