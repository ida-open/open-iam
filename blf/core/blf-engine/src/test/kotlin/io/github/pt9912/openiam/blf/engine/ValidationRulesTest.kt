package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Rule
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ValidationRulesTest {
    private val tenant = TenantId("validation")
    private val article = SchemaSnapshot("article", "", listOf(PropertyDefinition("blank", DataType.BOOLEAN)),
        listOf(RelationDefinition("department", "department", 0, 1)))
    private val department = SchemaSnapshot("department", "",
        listOf(PropertyDefinition("blank", DataType.BOOLEAN)), emptyList())
    private val resource = ObjectInstance(tenant, UUID(0, 1), "article", "", 1, emptyMap())
    private val target = ObjectInstance(tenant, UUID(0, 2), "department", "", 1,
        mapOf("blank" to TypedValue.Bool(true)))
    private val direct = """{"op":"attr","source":"resource","name":"blank"}"""
    private val related = """{"op":"attr","source":"resource","name":"blank","path":["department"]}"""
    private val yes = """{"op":"literal","type":"BOOLEAN","value":true}"""
    private val no = """{"op":"literal","type":"BOOLEAN","value":false}"""

    private fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    private fun rule(id: String, condition: String? = null, type: String = "article") =
        """{"ruleId":"$id","typeId":"$type","effect":{"kind":"REJECT","code":"CheckArticle"}${
            condition?.let { ",\"when\":$it" }.orEmpty()
        }}"""

    private fun file(id: String, version: String, vararg rules: String) =
        """{"formatVersion":"1","packageId":"$id","version":"$version",
            "schemaRefs":["article","department"],"rules":[${rules.joinToString()}]}"""

    private fun loaded(vararg packages: String): List<LoadedStand> {
        val catalog = StubCatalog(listOf(article, department))
        for (file in packages) catalog.activate(tenant, file)
        val state = InMemoryState().apply { tenants += tenant }
        return InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            RuleStands(catalog, ProcessDeclarations(emptyList())).active(tx, tenant)
        }
    }

    /** @spec SPEC-043 f) Die Validierung bindet das Schrittbudget der Komposition. */
    @Test
    fun `eine Validierung darf die eingestellte Schrittzahl nicht überschreiten`() {
        val rules = loaded(file("check", "1", rule("count", call("not", yes))))
        val failure = assertThrows<EvaluationBudgetExceeded> {
            ValidationRules.evaluate(
                rules, resource, emptySet(), { _, _ -> ValidationViews(emptyMap()) }, {}, EngineLimits(maxSteps = 1),
            )
        }
        assertEquals("maxSteps", failure.limit)
    }

    private fun rejection(pkg: String, version: String, id: String) = RuleRejection(pkg, version, id, "CheckArticle")
    private fun evaluated(pkg: String, version: String, vararg matched: String) =
        AuditEvaluation(pkg, version, matchedRuleIds = matched.toList())

    private fun evaluate(
        stands: List<LoadedStand>, input: ObjectInstance = resource,
        views: (LoadedStand, Rule) -> ValidationViews = { _, _ -> ValidationViews(emptyMap()) },
    ): ValidationFindings {
        val observed = mutableListOf<AuditEvaluation>()
        val result = ValidationRules.evaluate(stands, input, emptySet(), views, observed::add)
        assertEquals(result.evaluations, observed)
        return result
    }

    /**
     * @spec SPEC-461 Nr. 3 b)
     * @spec SPEC-460 Nr. 10 e)
     * @spec SPEC-123 Ausgewertete Regeln a) und b)
     */
    @Test
    fun `alle Regeln fuer den Typ werden ausgewertet und die Abweisungen sind nach Paket und Regel sortiert`() {
        val stands = loaded(
            file("z", "4", rule("yes", yes), rule("no", no)),
            file("a", "2", rule("missing", direct), rule("any"), rule("other", yes, "department")),
        )
        val findings = evaluate(stands)
        assertEquals(
            listOf(rejection("a", "2", "any"), rejection("a", "2", "missing"), rejection("z", "4", "yes")),
            findings.rejections,
        )
        assertEquals(
            listOf(evaluated("a", "2", "any"), evaluated("a", "2", "missing"),
                evaluated("z", "4"), evaluated("z", "4", "yes")),
            findings.evaluations,
        )
        val withFalse = resource.copy(properties = mapOf("blank" to TypedValue.Bool(false)))
        assertEquals(
            listOf(rejection("a", "2", "any"), rejection("z", "4", "yes")),
            evaluate(stands, withFalse).rejections,
        )
    }

    /** @spec SPEC-123 Ausgewertete Regeln a) und b) */
    @Test
    fun `ein ausgewerteter Stand auch ohne Treffer wird beobachtet`() {
        val stands = loaded(file("allowed", "1", rule("no", no)),
            file("irrelevant", "3", rule("other", yes, "department")))
        val result = evaluate(stands)
        assertEquals(emptyList<RuleRejection>(), result.rejections)
        assertEquals(listOf(evaluated("allowed", "1")), result.evaluations)
    }

    /**
     * @spec SPEC-340 Nr. 3 d) (2)
     * @spec SPEC-123 Ausgewertete Regeln a)
     */
    @Test
    fun `eine Ablehnung in einer der beiden Lesesichten lehnt ab und steht als eine Auswertung im Audit`() {
        val stands = loaded(file("check", "1", rule("all", call("exists", related)),
            rule("without", call("not", call("exists", related)))))
        val path = listOf("department")
        val all = ResolvedRelationPath(listOf(target), ExpressionBudget.sizeOf(target, emptySet()))
        val without = ResolvedRelationPath(emptyList(), 0)
        val result = evaluate(stands) { _, _ ->
            ValidationViews(mapOf(path to all), mapOf(path to without))
        }
        assertEquals(listOf(rejection("check", "1", "all"), rejection("check", "1", "without")), result.rejections)
        assertEquals(listOf(evaluated("check", "1", "all"), evaluated("check", "1", "without")), result.evaluations)
    }

    /**
     * Die eine Lesesicht lehnt ab, der anderen fehlt der vorbereitete Pfad, in beiden Folgen.
     *
     * @spec SPEC-123 Ausgewertete Regeln a) und b)
     * @spec SPEC-461 Nr. 6
     */
    @Test
    fun `ein Fehler in einer der beiden Lesesichten ergibt einen Eintrag ohne Treffer`() {
        val stands = loaded(file("check", "1", rule("without", call("not", call("exists", related)))))
        val rejecting = mapOf(listOf("department") to ResolvedRelationPath(emptyList(), 0))
        for (views in listOf(ValidationViews(rejecting, emptyMap()), ValidationViews(emptyMap(), rejecting))) {
            val observed = mutableListOf<AuditEvaluation>()
            val failure = assertThrows<BlfException> {
                ValidationRules.evaluate(stands, resource, emptySet(), { _, _ -> views }, observed::add)
            }
            assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
            assertEquals(listOf(evaluated("check", "1")), observed)
        }
    }

    /** @spec SPEC-461 Nr. 6 ein fehlender vorbereiteter Pfad */
    @Test
    fun `ein gelesener und nicht vorbereiteter Pfad ist ein Auswertungsfehler`() {
        val stands = loaded(file("check", "1", rule("all", call("exists", related))))
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { evaluate(stands) }.code)
    }

    /**
     * @spec SPEC-460 Nr. 10 b)
     * @spec SPEC-461 Nr. 3 b)
     */
    @Test
    fun `ein regulaerer Auswertungsfehler bleibt ein Fehler auch nach einer Abweisung`() {
        val one = """{"op":"literal","type":"INTEGER","value":"1"}"""
        val zero = """{"op":"literal","type":"INTEGER","value":"0"}"""
        val wrong = call("eq", call("div", one, zero), one)
        val stands = loaded(file("checks", "3", rule("first", yes), rule("second", wrong)))
        val evaluations = mutableListOf<AuditEvaluation>()
        val failure = assertThrows<BlfException> {
            ValidationRules.evaluate(stands, resource, emptySet(), { _, _ -> ValidationViews(emptyMap()) },
                evaluations::add)
        }
        assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
        assertEquals(listOf(evaluated("checks", "3", "first"), evaluated("checks", "3")), evaluations)
    }

    /** Wertet eine Regel am Typ [type] aus, mit den UUID-Attributen seines Snapshots. */
    private fun evaluateAt(
        type: SchemaSnapshot, values: Map<String, ObjectValue>, condition: String,
    ): ValidationFindings {
        val catalog = StubCatalog(listOf(type))
        catalog.activate(tenant, """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["${type.typeId}"],
            "rules":[${rule("r", condition, type.typeId)}]}""")
        val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
        val state = InMemoryState().apply { tenants += tenant }
        return InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            val input = ObjectInstance(tenant, UUID(0, 1), type.typeId, "", 1, values)
            ValidationRules.evaluate(stands.active(tx, tenant), input, stands.uuidAttributes(type.typeId),
                { _, _ -> ValidationViews(emptyMap()) }, {})
        }
    }

    /** @spec SPEC-460 Nr. 5 `coalesce` vom Typ `DECIMAL` gibt den gewählten `INTEGER` als `DECIMAL` weiter */
    @Test
    fun `ein als DECIMAL gewaehlter groesster INTEGER rechnet in der Bedingung ohne Ueberlauf`() {
        val one = """{"op":"literal","type":"INTEGER","value":"1"}"""
        fun number(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""
        val sum = call("add", call("coalesce", number("rank"), number("amount")), one)
        val values = mapOf("rank" to TypedValue.Integer(Long.MAX_VALUE))
        assertEquals(emptyList<RuleRejection>(), evaluateAt(NUMBERS, values, call("lt", sum, one)).rejections)
        assertEquals(listOf("r"), evaluateAt(NUMBERS, values, call("gt", sum, one)).rejections.map { it.ruleId })
    }

    /** @spec SPEC-460 Nr. 4 Größe für die Grenzen mit 16 Bytes je `UUID` */
    @Test
    fun `ein UUID-Attribut zaehlt an der Eingabegrenze sechzehn Bytes`() {
        val type = SchemaSnapshot("large", "", listOf(
            PropertyDefinition("body", DataType.TEXT), PropertyDefinition("ref", DataType.UUID),
        ), emptyList())
        fun values(bytes: Int) = mapOf(
            "body" to TypedValue.Text("x".repeat(bytes)), "ref" to TypedValue.Text(UUID(0, 1).toString()),
        )
        val limit = 1_048_576 - 16
        assertEquals(emptyList<RuleRejection>(), evaluateAt(type, values(limit), no).rejections)
        val failure = assertThrows<BlfException> { evaluateAt(type, values(limit + 1), no) }
        assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure.code)
    }

    /** @spec SPEC-461 Nr. 3 b) eine Validierung endet nie mit `EVALUATION_BASIS_DORMANT` */
    @Test
    fun `ein unbestimmtes Ergebnis der Bedingung endet mit EVALUATION_ERROR`() {
        val stands = loaded(file("check", "1", rule("open", direct)))
        val undetermined = resource.copy(properties = mapOf("blank" to UndeterminedValue))
        val failure = assertThrows<BlfException> { evaluate(stands, undetermined) }
        assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
    }
}
