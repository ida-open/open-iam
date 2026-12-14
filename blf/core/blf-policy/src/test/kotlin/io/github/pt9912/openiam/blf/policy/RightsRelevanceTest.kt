package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.tx
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Was aus dem aktiven Modell eines Mandanten rechterelevant ist (SPEC-386 Nr. 1), in den Zusammenfassungen von
 * [TenantModelPolicy]: `mutationModel` für die Sperrwahl vor der Sperre (SPEC-386 Nr. 6) und `activeReadReferences`
 * für die Neuberechnung. Das Modell kommt aus dem Katalog der [GuardWorld].
 *
 * @spec SPEC-386 Nr. 1 Attributquellen aus dem aktiven Modell
 */
class RightsRelevanceTest {
    private val ownerPath = listOf(step("document_owner"))
    private val read = rule("read_named", "object.read") + mapOf(
        "permission" to PERMISSION, "path" to ownerPath,
        "condition" to op("and", op("eq", attr("resource", "name"), text("x")),
            op("eq", attr("subject", "department"), text("it"))),
    )
    private val relate = rule("relate_unit", "relation.create") + mapOf(
        "relationTypes" to listOf("document_unit"),
        "target" to mapOf("path" to listOf(step("identity_unit", "REVERSE")),
            "condition" to op("eq", attr("target", "name"), text("y"))),
    )
    private val called = rule("read_called", "object.read") +
        ("condition" to op("containsItem", attr("call", "permissions"), text("p")))

    /**
     * T1: SPEC-386 Nr. 1 und 6 — `mutationModel` nennt die Relationsarten der Wege, auch der Ziele, und die als
     * `resource.*`, `subject.*` und `target.*` gelesenen Attribute je Typ, nicht die offenen Quellen `call.*`; ohne
     * aktives Modell ist nichts rechterelevant. Eine Transaktion eines anderen Mandanten ist `ScopeViolation`.
     *
     * @spec SPEC-386 Nr. 1 aus dem aktiven Modell gelesene Eingaben für die Sperrwahl
     */
    @Test
    fun `mutationModel nennt Wege und gelesene Attribute je Typ`() {
        val world = GuardWorld(listOf(read, relate, called))
        val model = checkNotNull(world.policy.mutationModel(tx(), TENANT))
        assertEquals(setOf("document_owner", "identity_unit"), model.relations)
        assertEquals(
            setOf(
                CalculatedAttributeRef("document", "name"), CalculatedAttributeRef("identity", "department"),
                CalculatedAttributeRef("org_unit", "name"),
            ),
            model.attributes,
        )
        assertNull(GuardWorld(null).policy.mutationModel(tx(), TENANT))
        assertThrows<ScopeViolation> { world.policy.mutationModel(tx(OTHER_TENANT), TENANT) }
    }

    /**
     * T2 und E7: SPEC-386 Nr. 1 — `activeReadReferences` nennt je Typ jedes Attribut, das eine Bedingung als
     * `resource.*`, `subject.*` oder `target.*` liest: das der Ressource, der Identität und des Ziels, nicht die
     * offenen Quellen `call.*`; ohne aktives Modell gibt es keinen Stand. Eine Transaktion eines anderen Mandanten ist
     * `ScopeViolation`.
     */
    @Test
    fun `activeReadReferences nennt die gelesenen Attribute von Ressource Identitaet und Ziel je Typ`() {
        val scope = TransactionScope.Tenant(TENANT)
        val world = GuardWorld(listOf(read, relate, called))
        val (_, byType) = checkNotNull(world.policy.activeReadReferences(tx(), scope))
        assertEquals(
            mapOf("document" to setOf("name"), "identity" to setOf("department"), "org_unit" to setOf("name")), byType,
        )
        assertNull(GuardWorld(null).policy.activeReadReferences(tx(), scope))
        assertThrows<ScopeViolation> { GuardWorld(listOf(read)).policy.activeReadReferences(tx(OTHER_TENANT), scope) }
    }
}
