package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import java.math.BigDecimal
import java.sql.DriverManager
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** PostgreSQL liest alte und portable Vermerke über dieselbe Version, Seitenposition und Mandantengrenze. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PortableRecalculationBlocksIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    private val a = TenantId("portable-a")
    private val b = TenantId("portable-b")
    private val store = PostgresRecalculationStore()
    private val now = Instant.parse("2030-07-14T12:23:34.123456789Z")
    private val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

    /** @spec SPEC-441 Nr. 6 i) · gemeinsame Vermerke des skalaren und des portablen Zugangs */
    @Test
    fun `alte Zeilen bleiben im skalaren und im portablen Port lesbar`() {
        val database = database()
        val pseudonym = "D1.contract-key.c2VhbGVk"
        val existing: List<Pair<String?, TypedValue?>> = listOf(
            null to null,
            "true" to TypedValue.Bool(true),
            "9223372036854775807" to TypedValue.Integer(Long.MAX_VALUE),
            "\"$pseudonym\"" to TypedValue.Text(pseudonym),
            """{"pseudonymForm":"$pseudonym"}""" to PseudonymizedValue(pseudonym),
        )

        for ((index, entry) in existing.withIndex()) {
            val (encoded, baseline) = entry
            val block = row(index.toLong(), baseline)
            val key = block.key
            val scalar = RecalculationBlock(a, key.objectId, key.attributeId, baseline, block.inputs, causes,
                emptyList(), now, 1)
            database.inTenant(a) { assertTrue(store.putBlock(it, a, scalar, null)) }
            assertEquals(encoded, database.rawBaseline(key))
            database.setBaseline(key, encoded)
            database.inTenant(a) { tx ->
                assertEquals(scalar, store.findBlock(tx, a, key.objectId, key.attributeId))
                assertEquals(block, store.findPortableBlock(tx, a, key.objectId, key.attributeId))
            }
        }
        assertEquals(existing.size, database.inTenant(a) { store.blocks(it, a, null, 10).size })
    }

    /** @spec SPEC-441 Nr. 6 i) · portabler Rundlauf und Abweisung durch skalare Leser */
    @Test
    fun `alle portablen Werte bleiben typisiert und alte Leser weisen sie ab`() {
        val database = database()
        val forms = listOf(
            ObjectValue.Decimal(BigDecimal("12345678901234567890.1234567890")),
            ObjectValue.Date(LocalDate.parse("2030-07-14")),
            ObjectValue.DateTime(now),
            ObjectValue.TextList(listOf("eins\u0000zwei", "", "🚀")),
            ObjectValue.IntegerList(listOf(Long.MIN_VALUE, Long.MAX_VALUE)),
            ObjectValue.DecimalList(listOf(BigDecimal("1.40"), BigDecimal("-0.25"))),
            ObjectValue.TextList(emptyList()),
            ObjectValue.IntegerList(emptyList()),
            ObjectValue.DecimalList(emptyList()),
        )
        for ((index, baseline) in forms.withIndex()) {
            val block = row(index.toLong(), baseline)
            val key = block.key
            database.inTenant(a) { tx ->
                assertTrue(store.putPortableBlock(tx, a, block, null))
                assertEquals(block, store.findPortableBlock(tx, a, key.objectId, key.attributeId))
            }
            assertThrows<IllegalStateException> {
                database.inTenant(a) { store.findBlock(it, a, key.objectId, key.attributeId) }
            }
        }
        assertThrows<IllegalStateException> { database.inTenant(a) { store.blocks(it, a, null, 1) } }
        assertThrows<IllegalStateException> {
            database.inTenant(a) { store.blocksOf(it, a, row(0, null).key.objectId) }
        }
    }

    /** @spec SPEC-441 Nr. 6 i) · Erhalt des Dezimalwerts im Vermerk */
    @Test
    fun `zwei Dezimaldarstellungen gelten gleich und ungültige Form bleibt ein Fehler`() {
        val database = database()
        val decimal = row(10, ObjectValue.Decimal(BigDecimal("1.4")))
        val list = row(11, ObjectValue.DecimalList(listOf(BigDecimal("1.4"))))
        database.inTenant(a) { tx ->
            for (block in listOf(decimal, list)) assertTrue(store.putPortableBlock(tx, a, block, null))
        }
        database.setBaseline(decimal.key, """{"portableBaselineV1":"decimal","value":"1.400"}""")
        database.setBaseline(list.key, """{"portableBaselineV1":"decimalList","value":["1.400"]}""")
        database.inTenant(a) { tx ->
            assertEquals(listOf(decimal, list), store.portableBlocks(tx, a, null, 3))
        }

        assertThrows<IllegalArgumentException> {
            database.inTenant(a) { tx ->
                store.putPortableBlock(tx, a, decimal.copy(baseline = UndeterminedValue, version = 2), 1)
            }
        }
        assertEquals(decimal, database.read(decimal.key))
        database.setBaseline(decimal.key, """{"portableBaselineV1":"unknown","value":"1.4"}""")
        assertThrows<IllegalStateException> { database.read(decimal.key) }
    }

    /** @spec SPEC-441 Nr. 6 i) · gültige Unicode-Skalarwerte im portablen Vermerk */
    @Test
    fun `skalarer Objekttext erfordert gültige Unicode-Codepunkte`() {
        val database = database()
        val block = row(12, TypedValue.Text("eins\u0000🚀"))
        database.inTenant(a) { tx -> assertTrue(store.putPortableBlock(tx, a, block, null)) }
        assertEquals(block, database.read(block.key))
        database.setBaseline(block.key, "\"eins\\u0000\\uD83D\\uDE80\"")
        assertEquals(block, database.read(block.key))

        val malformed = block.copy(baseline = TypedValue.Text("\uD83D"), version = 2)
        val writeError = assertThrows<IllegalArgumentException> {
            database.inTenant(a) { tx -> store.putPortableBlock(tx, a, malformed, 1) }
        }
        assertEquals("Ausgangswert enthält ein einzelnes UTF-16-Surrogat", writeError.message)
        assertEquals(block, database.read(block.key))

        database.setBaseline(block.key, "\"\\uD83D\"")
        val readError = assertThrows<IllegalStateException> { database.read(block.key) }
        assertEquals("Ungültige Form des Ausgangswerts der Neuberechnung", readError.message)
    }

    /** @spec SPEC-441 Nr. 6 d) bis f) und i) · Compare-and-Set, Seiten und Mandantenbereinigung */
    @Test
    fun `Version Seitengrenze und Mandantenbereinigung gelten auch für portable Werte`() {
        val database = database()
        val first = row(20, TypedValue.Text("eins"))
        val second = row(20, ObjectValue.DateTime(now), attributeId = "z")
        val third = row(21, ObjectValue.TextList(listOf("drei")))
        val foreign = second.copy(key = second.key.copy(tenantId = b))
        database.inTenant(a) { tx ->
            for (block in listOf(third, second, first)) assertTrue(store.putPortableBlock(tx, a, block, null))
        }
        database.inTenant(b) { tx -> assertTrue(store.putPortableBlock(tx, b, foreign, null)) }
        val replacement = second.copy(baseline = ObjectValue.IntegerList(listOf(3, 5)), version = 2)

        database.inTenant(a) { tx ->
            assertEquals(listOf(first, second), store.portableBlocks(tx, a, null, 2))
            assertEquals(listOf(third), store.portableBlocks(tx, a, second.key, 1))
            assertThrows<ScopeViolation> { store.portableBlocks(tx, a, foreign.key, 1) }
            assertThrows<ScopeViolation> { store.putPortableBlock(tx, a, foreign, null) }
            assertFalse(store.putPortableBlock(tx, a, replacement, null))
            assertFalse(store.putPortableBlock(tx, a, replacement, 9))
            assertFalse(store.removeBlock(tx, a, second.key.objectId, second.key.attributeId, 9))
        }
        assertThrows<RollbackProbe> {
            database.inTenant(a) { tx ->
                assertTrue(store.putPortableBlock(tx, a, replacement, 1))
                throw RollbackProbe()
            }
        }
        assertEquals(second, database.read(second.key))
        database.inTenant(a) { tx ->
            assertTrue(store.putPortableBlock(tx, a, replacement, 1))
            assertFalse(store.removeBlock(tx, a, second.key.objectId, second.key.attributeId, 1))
            assertTrue(store.removeBlock(tx, a, second.key.objectId, second.key.attributeId, 2))
            assertEquals(listOf(third), store.portableBlocks(tx, a, second.key, 2))
            assertEquals(1, store.eraseTenant(tx, a, 1))
            assertEquals(listOf(third), store.portableBlocks(tx, a, null, 2))
            assertEquals(1, store.eraseTenant(tx, a, 2))
            assertEquals(0, store.eraseTenant(tx, a, 2))
        }
        assertNull(database.read(first.key))
        assertEquals(foreign, database.read(foreign.key))
    }

    private fun row(id: Long, baseline: ObjectValue?, attributeId: String = "value") = PortableRecalculationBlock(
        RecalculationBlockKey(a, UUID(0, id), attributeId), baseline,
        listOf(RecalculationBlockInput(UUID(0, 100), "source", null, null, true)), causes, emptyList(), now, 1,
    )

    private fun database(): Database = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))

    private inner class Database(private val url: String) {
        private val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }

        fun <T> inTenant(tenant: TenantId, action: (Transaction) -> T): T =
            unit.execute(TransactionScope.Tenant(tenant), action)

        fun read(key: RecalculationBlockKey): PortableRecalculationBlock? = inTenant(key.tenantId) {
            store.findPortableBlock(it, key.tenantId, key.objectId, key.attributeId)
        }

        fun rawBaseline(key: RecalculationBlockKey): String? = DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("SELECT baseline FROM blf_recalculation_block WHERE $KEY_FILTER").use { query ->
                query.setString(1, key.tenantId.value)
                query.setObject(2, key.objectId)
                query.setString(3, key.attributeId)
                query.executeQuery().use { rows ->
                    check(rows.next())
                    rows.getString(1)
                }
            }
        }

        fun setBaseline(key: RecalculationBlockKey, raw: String?) = DriverManager.getConnection(url).use { connection ->
            val update = "UPDATE blf_recalculation_block SET baseline = ? WHERE $KEY_FILTER"
            connection.prepareStatement(update).use { query ->
                query.setString(1, raw)
                query.setString(2, key.tenantId.value)
                query.setObject(3, key.objectId)
                query.setString(4, key.attributeId)
                assertEquals(1, query.executeUpdate())
            }
        }
    }

    private class RollbackProbe : RuntimeException()

    private companion object {
        const val KEY_FILTER = "tenant_id = ? AND object_id = ? AND attribute_id = ?"
    }
}
