package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandReadContribution
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.EvaluationBudgetExceeded
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import java.math.BigDecimal
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der gespeicherte Stand hat zwei frühere Regeln. Das auslösende Objekt besteht nicht mehr. */
internal class ProcessResultEvaluationTest {
    private val tenant = TenantId("notes")
    private val id = UUID(0, 7)
    private val subject = ObjectInstance(tenant, id, "note", "1", 1, emptyMap())
    private val candidate = CandidateSubject(subject, 1, evaluatedAttributes = emptySet())
    private val world = EngineWorld(tenant)

    private val snapshot = SchemaSnapshot("note", "1", listOf(
        PropertyDefinition("flag", DataType.BOOLEAN), PropertyDefinition("second", DataType.BOOLEAN),
        PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(10, 2)),
    ), emptyList())
    private val declarations = ProcessDeclarations(listOf(CommandDeclaration("UPDATE_OBJECT", listOf(
        FieldDeclaration("typeId", AttributeType.TEXT, true), FieldDeclaration("objectId", AttributeType.UUID, true),
    ), candidate = true)))
    private val one = """{"op":"literal","type":"INTEGER","value":"1"}"""
    private val zero = """{"op":"literal","type":"INTEGER","value":"0"}"""
    private val no = """{"op":"literal","type":"BOOLEAN","value":false}"""
    private val first = """{"op":"result","stepId":"first"}"""
    private val second = """{"op":"result","stepId":"second"}"""
    private val yes = mapOf("first" to true)
    private val flag = "properties.flag"

    private fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    private inner class Run(properties: String, limits: EngineLimits = EngineLimits()) {
        val catalog = PackageCatalog(listOf(snapshot), declarations)
        val stand = catalog.activate(tenant, """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["note"],
            "rules":[{"ruleId":"test","typeId":"note","effect":{"kind":"DECIDE","decision":"YES","explanation":"ok"}}],
            "processes":[{"id":"note_process","trigger":{"eventType":"ObjectChanged.v2","typeId":"note"},"steps":[
            {"stepId":"first","type":"EVALUATE_RULE","ruleId":"test"},
            {"stepId":"second","type":"EVALUATE_RULE","ruleId":"test"},
            {"stepId":"write","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
            "typeId":{"op":"literal","type":"TEXT","value":"note"},
            "objectId":{"op":"literal","type":"UUID","value":"$id"},"properties":{$properties}}}]}]}""")
        val step = StepRef("p", "1", stand.digest, "note_process", "write")
        val engine = ProcessStepEvaluation(RuleStands(catalog, declarations, limits), world.objects,
            world.relations, world.standCauses)

        fun stored(tx: Transaction, results: Map<String, Boolean>) =
            engine.evaluate(tx, tenant, step, id, results, "notes").values

        fun recorded(tx: Transaction, results: Map<String, Boolean>) =
            engine.evaluateRecorded(tx, tenant, step, flag,
                RecordedFieldInputs(subject, emptyMap(), results, evaluatedAttributes = emptySet()))
    }

    private fun transaction(block: (Transaction) -> Unit) =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant), block)

    private fun failure(block: () -> Unit) =
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { block() }.code)

    /**
     * @spec SPEC-457 Nr. 6 h)
     * @spec SPEC-460 Nr. 10
     * @spec SPEC-462 Nr. 2 c), 3 und 4
     */
    @Test
    fun `Schritt und erneute Auswertung unterscheiden wahr falsch und fehlend ohne Objekt`() = transaction { tx ->
        val direct = Run(""""flag":$first""")
        val fallback = Run(""""flag":${call("coalesce", first, no)}""")
        for (matched in listOf(true, false, null)) {
            val result = matched?.let { mapOf("first" to it) }.orEmpty()
            if (matched == null) {
                failure { direct.stored(tx, result) }
                failure { direct.recorded(tx, result) }
            } else {
                assertEquals(TypedValue.Bool(matched), direct.stored(tx, result)[flag])
                assertEquals(TypedValue.Bool(matched), direct.recorded(tx, result))
            }
            val expected = TypedValue.Bool(matched ?: false)
            assertEquals(expected, fallback.stored(tx, result)[flag])
            assertEquals(expected, fallback.recorded(tx, result))
        }
        failure { fallback.recorded(tx, mapOf("second" to true)) }
        failure { fallback.recorded(tx, yes + ("unbekannt" to true)) }
        val attribute = """{"op":"attr","source":"resource","name":"second"}"""
        failure { Run(""""flag":${call("coalesce", first, attribute)}""").stored(tx, yes) }
    }

    /** @spec SPEC-460 Nr. 5 und 10 b) */
    @Test
    fun `die Auswahl weitet die ganze Zahl und wertet auch den fehlerhaften Gegenzweig aus`() = transaction { tx ->
        val decimal = """{"op":"literal","type":"DECIMAL","value":"2.5"}"""
        fun run(other: String) = Run(""""amount":${call("if", first, one, other)}""")
        assertEquals(ObjectValue.Decimal(BigDecimal.ONE), run(decimal).stored(tx, yes)["properties.amount"])
        failure { run(call("div", one, zero)).stored(tx, yes) }
    }

    /**
     * @spec SPEC-457 Nr. 5 b), d) und 6 c)
     * @spec SPEC-460 Nr. 10 b)
     */
    @Test
    fun `jeder Aufruf bindet nur die tatsächlich im Feld gelesenen Ergebnisse in erster Reihenfolge`() = transaction { tx ->
        val choice = call("if", first, first, call("coalesce", second, first))
        val run = Run(""""flag":$choice,"second":$first""")
        val steps = mapOf("typeId" to emptyList(), "objectId" to emptyList(),
            flag to listOf("first", "second"), "properties.second" to listOf("first"))
        for (value in listOf(true, false)) {
            val results = mapOf("first" to value)
            val actual = run.engine.evaluateWithCauses(tx, tenant, run.step, id, results, "notes")
            assertEquals(TypedValue.Bool(value), actual.result.values[flag])
            assertEquals(StandReadContribution.KnownEmpty, actual.readCauses.subject)
            assertEquals(steps, actual.readCauses.fields.mapValues { it.value.resultSteps })
            val observed = run.engine.evaluateObserved(tx, tenant, run.step, candidate, results, "notes")
            assertEquals(steps.mapValues { emptyList<CandidateRead>() }, observed.fieldReads)
            val full = run.engine.evaluateWithCauses(tx, tenant, run.step, candidate, results, "notes")
            assertEquals(steps, full.readCauses.fields.mapValues { it.value.resultSteps })
            val plain = run.engine.evaluate(tx, tenant, run.step, candidate, results, "notes")
            for (inputs in listOf(plain, observed.inputs, checkNotNull(full.observed).inputs)) {
                assertEquals(steps, inputs.fieldDependencies.mapValues { it.value.resultSteps })
                assertEquals(actual.result.values, inputs.result.values)
            }
        }
    }

    /**
     * @spec SPEC-043 f)
     * @spec SPEC-460 Nr. 11
     */
    @Test
    fun `beide Vorkommen des Regelbezugs zählen neben den zwei Literalen und dem Aufruf`() = transaction { tx ->
        fun evaluate(maxSteps: Int) = Run(""""flag":${call("and", first, first)}""", EngineLimits(maxSteps = maxSteps))
            .stored(tx, yes)
        assertEquals(TypedValue.Bool(true), evaluate(5)[flag])
        assertEquals("maxSteps", assertThrows<EvaluationBudgetExceeded> { evaluate(4) }.limit)
    }
}
