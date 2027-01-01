package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * `calculationInputs` an [ProcessStepEvaluation], gerufen über den Vertrag in `blf-api`. Jeder Aufruf an Objekt-,
 * Relations- und Urheberspeicher lässt den Fall scheitern.
 */
internal class CalculationInputsContractTest {
    private val a = TenantId("a")
    private val b = TenantId("b")
    private val catalog = StubCatalog(listOf(
        snapshot("t", "to_f", "f", setOf("k", "m", "z"), setOf("s", "d", "w")),
        snapshot("f", "to_t", "t", setOf("k", "m"), setOf("s")),
    ))

    /**
     * @spec SPEC-457 Nr. 6 i) Ergebnis nach den beim Aufruf aktiven Ständen
     * @spec SPEC-461 Nr. 2 a) gemeinsamer Graph der aktiven Stände
     */
    @Test
    fun `der Vertrag nennt die Eingaenge nach dem aktiven Stand`() {
        val inputs = contract()
        catalog.activate(a, rulePackage("target", rule("k", "s")))
        assertEquals(setOf("k", "s"), inputs.read(a, "k"))
        catalog.activate(a, rulePackage("target", rule("k", "w"), version = "2"))
        catalog.active.getValue(a).removeAt(0)
        assertEquals(setOf("k", "w"), inputs.read(a, "k"))
    }

    /** @spec SPEC-457 Nr. 6 i) gelesene Attribute ohne Regel, unabhängige Berechnung, Weg über einen anderen Typ */
    @Test
    fun `der Vertrag fuehrt jede Stufe auch ueber einen anderen Typ und behaelt die Lesungen`() {
        catalog.activate(a, rulePackage("paths", rule("k", "m", path = "to_f"), rule("m", "s", "f", "to_t"),
            rule("z", "w")))
        assertEquals(setOf("k", "s", "d"), contract().read(a, "k", "d"))
        assertEquals(setOf("d"), contract().read(a, "d"))
        assertEquals(emptySet<String>(), contract().read(a))
    }

    /** @spec SPEC-457 Nr. 6 i) Mandant und Typ des Aufrufs bestimmen die Eingänge */
    @Test
    fun `gleichnamige Attribute eines anderen Typs und Mandanten haben eigene Eingaenge`() {
        catalog.activate(a, rulePackage("own", rule("k", "s"), rule("k", "m", "f")))
        catalog.activate(b, rulePackage("own", rule("k", "d")))
        val inputs = contract()
        assertEquals(setOf("k", "s"), inputs.read(a, "k"))
        assertEquals(setOf("k", "m"), inputs.read(a, "k", type = "f"))
        assertEquals(setOf("k", "d"), inputs.read(b, "k"))
    }

    /**
     * Der defekte Stand gehört zu einem anderen Paket als die Regel von `k`; kein früherer Aufruf hat ihn geladen.
     *
     * @spec SPEC-457 Nr. 6 i) nie eine kleinere Menge
     * @spec SPEC-041 d) Code je Ursache
     */
    @Test
    fun `ein nicht ladbarer Stand eines anderen Pakets beendet den Aufruf`() {
        for (attribute in listOf("k", "d")) {
            val missing = assertThrows<RejectedRulePackageLoad> { broken(Defect.MISSING).read(a, attribute) }
            assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE to foreign(), missing.code to missing.rejectedStand)
            val digest = assertThrows<RejectedRulePackageLoad> { broken(Defect.DIGEST).read(a, attribute) }
            assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED to foreign(), digest.code to digest.rejectedStand)
            val typed = assertThrows<BlfException> { broken(Defect.TYPES).read(a, attribute) }
            assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, typed.code)
            assertFalse(typed is RejectedRulePackageLoad)
        }
    }

    private enum class Defect { MISSING, DIGEST, TYPES }

    private fun foreign(): RejectedStand = catalog.active.getValue(a).last().stand
        .let { RejectedStand(it.packageId, it.version, it.digest) }

    private fun broken(defect: Defect): ProcessCandidateCauseEvaluation {
        catalog.active.clear()
        catalog.activate(a, rulePackage("target", rule("k", "s")))
        catalog.activate(a, rulePackage("foreign", if (defect == Defect.TYPES) rule("s", "w") else rule("z", "w")))
        val view = object : CatalogView by catalog {
            override fun standContent(
                tx: Transaction, tenantId: TenantId, packageId: String, version: String,
            ): RuleStandContent? {
                val content = catalog.standContent(tx, tenantId, packageId, version)
                if (packageId != "foreign") return content
                return when (defect) {
                    Defect.MISSING -> null
                    Defect.DIGEST -> checkNotNull(content).copy(canonical = content.canonical.replace("\"w\"", "\"d\""))
                    Defect.TYPES -> content
                }
            }
        }
        return contract(view)
    }

    private fun contract(view: CatalogView = catalog): ProcessCandidateCauseEvaluation = ProcessStepEvaluation(
        RuleStands(view, ProcessDeclarations(emptyList())), untouched<ObjectStore>(), untouched<RelationStore>(),
        untouched<StandCauseStore>(),
    )

    private inline fun <reified T> untouched(): T = Proxy.newProxyInstance(
        T::class.java.classLoader, arrayOf(T::class.java),
        InvocationHandler { _, method, _ -> error("${T::class.simpleName}.${method.name} gerufen") },
    ) as T

    private fun ProcessCandidateCauseEvaluation.read(tenant: TenantId, vararg names: String, type: String = "t") =
        calculationInputs(object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        }, tenant, type, names.toSet())

    private fun snapshot(type: String, relation: String, target: String, calculated: Set<String>, simple: Set<String>) =
        SchemaSnapshot(type, (calculated + simple).associateWith {
            AttributeDeclaration(it, AttributeType.TEXT, required = false, calculated = it in calculated)
        }).copy(relationDefinitions = listOf(RelationDefinition(relation, target, 0, 1)))

    private fun rulePackage(id: String, vararg rules: String, version: String = "1") = """
        {"formatVersion":"1","packageId":"$id","version":"$version","schemaRefs":["t","f"],
         "rules":[${rules.joinToString(",")}]}"""

    private fun rule(output: String, input: String, type: String = "t", path: String? = null): String {
        val route = path?.let { ""","path":["$it"]""" }.orEmpty()
        return """{"ruleId":"${type}_$output","typeId":"$type","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"$output","value":{"op":"attr","source":"resource","name":"$input"$route}}}"""
    }
}
