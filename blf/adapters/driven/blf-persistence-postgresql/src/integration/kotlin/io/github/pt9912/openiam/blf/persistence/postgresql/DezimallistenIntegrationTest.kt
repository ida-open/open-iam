package io.github.pt9912.openiam.blf.persistence.postgresql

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
