package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.LISTENOBJEKT
import java.math.BigDecimal
import java.sql.DriverManager
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Listen aus Text, Ganzzahl und Dezimalzahl im registrierten Objektspeicher auf einer Kopie des DDL-Fixtures
 * `listenobjekt` ohne Mandantenzeilen: Objektspalte und Historie speichern Dezimalzahlen als kanonische Strings, und
 * ein gespeicherter Wert außerhalb dieser Form macht den Objektstand unlesbar.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class DezimallistenIntegrationTest {
    private val objects = PostgresRegisteredObjectStore(DdlFixtureQuellen.listenobjektTypes)
    private val tenant = TenantId("listenpfade")
    private val scope = TransactionScope.Tenant(tenant)
    private lateinit var url: String
    private lateinit var unit: UnitOfWork

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        url = umgebung.datenbank(LISTENOBJEKT, mandanten = false)
        unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
    }

    /** @spec SPEC-254 Nr. 6 · kanonische Dezimalstrings auf Objektspalte und Historie */
    @Test
    fun `Objektspalte und Historie lesen nur kanonische Dezimalstrings und bewahren bestehende Listen`() {
        val id = UUID(0, 1)
        val stored = outputs(
            listOf("9", "10"), listOf(9L, 10L), listOf("0.00", "1000", "9007199254740992.01", "9007199254740992.02"),
        )
        unit.execute(scope) { tx -> objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, TYPE, "", 1, stored)) }
        assertVersions(id, listOf(stored))
        assertStoredJson(id)

        val malformed = listOf("\"-0\"", "\"1000\"", "\"-2.50\"", "1.25", "null")
        for (token in malformed) {
            val json = """["0",$token,"1E+3"]"""
            writeJson(id, """
                UPDATE obj_listenobjekt SET a_amounts = ?::jsonb WHERE tenant_id = ? AND id = ?
            """.trimIndent(), json)
            val live = assertThrows<IllegalStateException> {
                unit.execute(scope) { tx -> objects.find(tx, tenant, TYPE, id, forUpdate = false) }
            }
            assertEquals("gespeicherter Objektstand passt nicht zum registrierten Typ", live.message)
            writeJson(id, """
                UPDATE obj_listenobjekt_history SET state = ?::jsonb WHERE tenant_id = ? AND id = ?
            """.trimIndent(), """{"amounts":$json}""")
            val historical = assertThrows<IllegalStateException> {
                unit.execute(scope) { tx -> objects.versions(tx, tenant, TYPE, id) }
            }
            assertEquals(live.message, historical.message)
        }
    }

    /** @spec SPEC-441 Nr. 4 g) (2) · dieselbe numerische Liste in Postzustand und benannter Schreibmenge */
    @Test
    fun writesAValueEquivalentNamedDecimalListAndKeepsItsNeighbor() {
        val id = UUID(0, 3)
        val first = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val second = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://example.invalid", "writer")))
        val previous = ObjectInstance(tenant, id, TYPE, "", 1, outputs(listOf("text"), listOf(1), listOf("2.00")))
        val next = previous.copy(version = 2, properties = previous.properties +
            ("amounts" to ObjectValue.DecimalList(listOf(BigDecimal("1000.00"), BigDecimal("1.40")))))
        val named = ObjectValue.DecimalList(listOf(BigDecimal("1E+3"), BigDecimal("1.4")))
        val store = PostgresStandCauseStore(objects)
        unit.execute(scope) { tx ->
            objects.insert(tx, tenant, previous, causes = (previous.properties.keys + "\$id").associateWith { first })
            assertTrue(objects.update(tx, tenant, next, 1, emptyMap(), mapOf("amounts" to named),
                mapOf("amounts" to second)))
        }
        val later = next.copy(version = 3, properties = next.properties + mapOf(
            "amounts" to ObjectValue.DecimalList(listOf(BigDecimal("1000.000"), BigDecimal("1.400"))),
            "texts" to ObjectValue.TextList(listOf("edited")),
        ))
        unit.execute(scope) { tx ->
            assertTrue(objects.update(tx, tenant, later, 2, emptyMap(), mapOf("texts" to later.properties["texts"]),
                mapOf("texts" to first)))
        }
        assertVersions(id, listOf(previous.properties, next.properties, later.properties))
        unit.execute(scope) { tx ->
            val expected = CauseSet.of(first.origins + second.origins, first.actors + second.actors)
            assertEquals(expected, store.read(tx, tenant, StandKey.Position(TYPE, id, "amounts"), null))
            assertEquals(first, store.read(tx, tenant, StandKey.Position(TYPE, id, "texts"), null))
        }
    }

    private fun assertVersions(root: UUID, expected: List<Map<String, ObjectValue>>) = unit.execute(scope) { tx ->
        val stored = checkNotNull(objects.find(tx, tenant, TYPE, root, forUpdate = false))
        val history = objects.versions(tx, tenant, TYPE, root)
        assertEquals(expected.indices.map { it + 1L }, history.map { it.version })
        assertEquals(expected, history.map { it.properties - "refresh" - "integer_input" })
        assertEquals(expected.last(), stored.properties - "refresh" - "integer_input")
    }

    private fun assertStoredJson(id: UUID) = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement("""
            SELECT o.a_texts, o.a_numbers, o.a_amounts, h.state
            FROM obj_listenobjekt o JOIN obj_listenobjekt_history h USING (tenant_id, id, version)
            WHERE o.tenant_id = ? AND o.id = ?
        """.trimIndent()).use { statement ->
            statement.setString(1, tenant.value)
            statement.setObject(2, id)
            statement.executeQuery().use { rows ->
                assertTrue(rows.next())
                val expected = mapOf(
                    "texts" to listOf("9", "10"),
                    "numbers" to listOf(9L, 10L),
                    "amounts" to listOf("0", "1E+3", "9007199254740992.01", "9007199254740992.02"),
                )
                assertEquals(expected["texts"], JsonReader.read(rows.getString(1)))
                assertEquals(expected["numbers"], JsonReader.read(rows.getString(2)))
                assertEquals(expected["amounts"], JsonReader.read(rows.getString(3)))
                assertEquals(expected, JsonReader.read(rows.getString(4)))
            }
        }
    }

    private fun writeJson(id: UUID, update: String, json: String) = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(update).use {
            it.setString(1, json)
            it.setString(2, tenant.value)
            it.setObject(3, id)
            assertEquals(1, it.executeUpdate())
        }
    }

    private fun outputs(texts: List<String>, numbers: List<Long>, amounts: List<String>): Map<String, ObjectValue> =
        mapOf("texts" to ObjectValue.TextList(texts), "numbers" to ObjectValue.IntegerList(numbers),
            "amounts" to ObjectValue.DecimalList(amounts.map(::BigDecimal)))

    private companion object {
        const val TYPE = "listenobjekt"
    }
}
