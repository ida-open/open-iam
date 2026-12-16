package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.Files
import java.nio.file.Path
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

class ObjectVersionProvenanceUpgradePlanTest {
    /**
     * @spec SPEC-256 Nr. 2 c) Die Zielprojektion der Messpersonenhistorie ergänzt die nullbare JSON-Herkunft.
     * Der fachlich passende Plan erreicht den Lieferanten des Ausgangskatalogs.
     */
    @Test
    fun `Die vorbereitete Herkunftsergänzung erreicht den Bezug des Ausgangskatalogs`(@TempDir directory: Path) {
        val schema = BlfModelComposition.schema().toByteArray().decodeToString()
        ObjectVersionProvenanceUpgrade.project(directory, schema)
        val source = Files.readString(directory.resolve("source.yaml"))
        val target = Files.readString(directory.resolve("target.yaml"))
        val column = "      provenance: { type: json }\n"
        assertTrue(target.contains(column))
        val sourceColumns = historyColumns(source)
        val targetColumns = historyColumns(target)
        assertEquals(mapOf("type" to "json"), targetColumns["provenance"])
        assertEquals(sourceColumns, targetColumns.filterKeys { it != "provenance" })
        assertEquals(source, target.replace(column, ""))

        val ddl = "ALTER TABLE public.obj_blf_messperson_history ADD COLUMN provenance jsonb;"
        Files.writeString(directory.resolve("up.sql"), ddl)
        Files.writeString(directory.resolve("report.json"), """
            {
              "status": "ok",
              "dialect": "POSTGRESQL",
              "summary": {"planHasImplicitCommitDdl": false},
              "operations": [{"kind": "AddColumn", "rendered": true, "skipped": false}],
              "statements": [{"sql": "$ddl"}]
            }
        """.trimIndent())

        val atConnection = SQLException("Messgrenze beim Bezug des Ausgangskatalogs")
        var sourceRequests = 0
        val failure = assertThrows<SQLException> {
            ObjectVersionProvenanceUpgrade.prepare(
                directory,
                "messperson-provenance-1",
                sourceConnections = {
                    sourceRequests++
                    throw atConnection
                },
                targetConnections = { throw AssertionError("Der Zielkatalog folgt auf den Ausgangskatalog") },
            )
        }

        assertSame(atConnection, failure)
        assertEquals(1, sourceRequests)
        assertFalse(Files.exists(directory.resolve("upgrade.properties")))
    }

    private fun historyColumns(schema: String): Map<*, *> {
        val parser = Load(LoadSettings.builder().setSchema(CoreSchema()).build())
        val document = parser.loadFromString(schema) as Map<*, *>
        val tables = document["tables"] as Map<*, *>
        val history = tables["obj_blf_messperson_history"] as Map<*, *>
        return history["columns"] as Map<*, *>
    }
}
