package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.lang.reflect.Proxy
import java.sql.Connection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Reihenfolge der Tabellen von `eraseTenant` des Satzspeichers aus den deklarierten Verweisen (SPEC-446 Nr. 3 i)). */
class RecordErasureTest {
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

    @Test
    fun `ein Zyklus unter den deklarierten Verweisen lässt keine Reihenfolge zu, eraseTenant endet mit Ausnahme`() {
        val self = RecordErasure.of(mapOf("blf_tree" to table(reference("blf_tree"))))
        val pair = RecordErasure.of(
            mapOf("blf_one" to table(reference("blf_two")), "blf_two" to table(reference("blf_one"))),
        )
        for (erasure in listOf(self, pair)) {
            assertNull(erasure.order)
            val failure = assertThrows(IllegalStateException::class.java) {
                erasure.erase(untouched(), TenantId("a"), 1)
            }
            assertTrue(failure.message.orEmpty().contains("Zyklus"))
        }
    }

    @Test
    fun `limit unter 0 ist ein Programmfehler vor jedem Zugriff`() {
        val erasure = RecordErasure.of(mapOf("blf_one" to table()))
        assertThrows(IllegalArgumentException::class.java) { erasure.erase(untouched(), TenantId("a"), -1) }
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
