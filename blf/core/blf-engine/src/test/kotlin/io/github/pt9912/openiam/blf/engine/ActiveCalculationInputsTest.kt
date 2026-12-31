package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * @spec SPEC-401 Nr. 4 a) (4) Auswahl der Positionen am Auslösertyp nach dem aktiven Graphen
 * @spec SPEC-461 Nr. 2 b) Eingänge aus den Attributlesungen
 */
internal class ActiveCalculationInputsTest {
    private val a = TenantId("a")
    private val b = TenantId("b")
    private val catalog = StubCatalog(listOf(
        snapshot("t", "to_f", "f", setOf("k", "m", "z"), setOf("s", "d", "w")),
        snapshot("f", "to_t", "t", setOf("m"), emptySet()),
    ))
    private val inputs = ActiveCalculationInputs(RuleStands(catalog, ProcessDeclarations(emptyList())))

    @Test
    fun `Direkte Lesungen bleiben erhalten und die unabhängige Berechnung bleibt außen vor`() {
        catalog.activate(a, rulePackage("both", rule("k", "s"), rule("z", "w")))
        assertEquals(setOf("k", "s", "d"), read(a, "k", "d"))
        assertEquals(setOf("d"), read(a, "d"))
    }

    @Test
    fun `Ein Paket enthält beide Stufen`() {
        catalog.activate(a, rulePackage("chain", rule("k", "m"), rule("m", "s")))
        assertEquals(setOf("k", "m", "s"), read(a, "k"))
    }

    /**
     * @spec SPEC-461 Nr. 2 a) gemeinsamer Graph der aktiven Pakete
     */
    @Test
    fun `Ziel vor Zwischenwert in zwei Paketen`() {
        catalog.activate(a, rulePackage("target", rule("k", "m")))
        catalog.activate(a, rulePackage("middle", rule("m", "s")))
        assertEquals(setOf("k", "m", "s"), read(a, "k"))
    }

    /**
     * @spec SPEC-461 Nr. 2 a) gemeinsamer Graph der aktiven Pakete
     */
    @Test
    fun `Zwischenwert vor Ziel in zwei Paketen`() {
        catalog.activate(a, rulePackage("middle", rule("m", "s")))
        catalog.activate(a, rulePackage("target", rule("k", "m")))
        assertEquals(setOf("k", "m", "s"), read(a, "k"))
    }

    @Test
    fun `Der Weg über einen fremden Typ erreicht nur den Eingang am Auslösertyp`() {
        catalog.activate(a, rulePackage("paths",
            rule("k", "m", path = "to_f"),
            rule("m", "s", type = "f", path = "to_t"),
            rule("m", "w"),
        ))
        assertEquals(setOf("k", "s"), read(a, "k"))
    }

    /**
     * @spec SPEC-461 Nr. 2 a) aktive Stände je Mandant
     */
    @Test
    fun `Derselbe Lader folgt dem Standwechsel und trennt die Mandanten`() {
        catalog.activate(a, rulePackage("target", rule("k", "s")))
        catalog.activate(b, rulePackage("target", rule("k", "d")))
        assertEquals(setOf("k", "s"), read(a, "k"))
        catalog.activate(a, rulePackage("target", rule("k", "w"), version = "2"))
        catalog.active.getValue(a).removeAt(0)
        assertEquals(setOf("k", "w"), read(a, "k"))
        assertEquals(setOf("k", "d"), read(b, "k"))
        assertEquals(setOf("k", "w"), read(a, "k"))
    }

    private fun read(tenant: TenantId, vararg names: String): Set<String> {
        val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
        return inputs.forReads(tx, tenant, "t", names.toSet())
    }

    private fun snapshot(type: String, relation: String, target: String, calculated: Set<String>, simple: Set<String>) =
        SchemaSnapshot(type, (calculated + simple).associateWith {
            AttributeDeclaration(it, AttributeType.TEXT, required = false, calculated = it in calculated)
        }).copy(relationDefinitions = listOf(RelationDefinition(relation, target, 0, 1)))

    private fun rulePackage(id: String, vararg rules: String, version: String = "1") = """
        {"formatVersion":"1","packageId":"$id","version":"$version","schemaRefs":["t","f"],
         "rules":[${rules.joinToString(",")}]}
    """.trimIndent()

    private fun rule(output: String, input: String, type: String = "t", path: String? = null): String {
        val route = if (path == null) "" else ""","path":["$path"]"""
        return """
            {"ruleId":"${type}_$output","typeId":"$type","effect":{
             "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"$output",
             "value":{"op":"attr","source":"resource","name":"$input"$route}}}
        """.trimIndent()
    }
}
