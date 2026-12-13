package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.lang.reflect.Proxy
import java.sql.Connection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Reihenfolge der Tabellen von `eraseTenant` des Satzspeichers aus den deklarierten Verweisen. */
class RecordErasureTest {
    /** @spec SPEC-446 Nr. 3 i) */
    @Test
    fun `verweisende Mandantentabellen stehen vor den verwiesenen, ohne Installationstabellen und fremde Ziele`() {
        val tables = mapOf(
            "blf_c_parent" to table(),
            "blf_a_child" to table(reference("blf_b_middle")),
            "blf_b_middle" to table(reference("blf_c_parent")),
            "blf_d_other" to table(reference("blf_object")),
            "blf_installation_x" to SchemaTable(mapOf("id" to text), listOf("id")),
            "blf_without_tenant" to SchemaTable(mapOf("id" to text), listOf("id")),
        )
        val expected = listOf("blf_a_child", "blf_b_middle", "blf_c_parent", "blf_d_other")
        assertEquals(expected, RecordErasure.of(tables).order)
        val reversed = mapOf(
            "blf_a_parent" to table(),
            "blf_z_child" to table(reference("blf_a_parent")),
        )
        assertEquals(listOf("blf_z_child", "blf_a_parent"), RecordErasure.of(reversed).order)
    }

    /**
     * Dass die Ausnahme eine `IllegalArgumentException` mit dem Wort „Zyklus“ ist, gilt so im Code; die Spezifikation
     * nennt den Programmfehler beim Binden.
     *
     * @spec SPEC-446 Nr. 3 i)
     */
    @Test
    fun `ein Zyklus unter den deklarierten Verweisen ist schon beim Bau ein Programmfehler`() {
        val self = mapOf("blf_tree" to table(reference("blf_tree")))
        val pair = mapOf("blf_one" to table(reference("blf_two")), "blf_two" to table(reference("blf_one")))
        for (tables in listOf(self, pair)) {
            val failure = assertThrows(IllegalArgumentException::class.java) { RecordErasure.of(tables) }
            assertTrue(failure.message.orEmpty().contains("Zyklus"))
        }
    }

    /**
     * Ein `limit` unter 1 ergibt eine `IllegalArgumentException` ohne Zugriff. SPEC-236 g) verlangt das für den
     * Tresor, SPEC-441 Nr. 4 d) nennt „jedes Speichers“ und SPEC-446 Nr. 3 i) kein Minimum; ob der Satz des Tresors
     * für den Satzspeicher gilt, steht offen.
     */
    @Test
    fun `limit 0 und darunter ist ein Programmfehler vor jedem Zugriff`() {
        val erasure = RecordErasure.of(mapOf("blf_one" to table()))
        for (limit in listOf(0, -1)) {
            assertThrows(IllegalArgumentException::class.java) { erasure.erase(untouched(), TenantId("a"), limit) }
        }
    }

    private val text = SchemaColumn(SchemaColumnType.TEXT, required = true)

    private fun reference(target: String) =
        SchemaConstraint.ForeignKey("fk_$target", listOf("tenant_id", "ref"), target, listOf("tenant_id", "id"))

    private fun table(vararg constraints: SchemaConstraint) = SchemaTable(
        mapOf("tenant_id" to text, "id" to text, "ref" to text), listOf("tenant_id", "id"),
        constraints = constraints.toList(),
    )

    /** Eine Verbindung, deren jeder Aufruf scheitert: Der Fall belegt, dass keiner stattfindet. */
    private fun untouched(): Connection = Proxy.newProxyInstance(
        javaClass.classLoader, arrayOf(Connection::class.java),
    ) { _, method, _ -> throw AssertionError("Zugriff auf die Verbindung: ${method.name}") } as Connection
}
