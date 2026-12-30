package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Beobachtete Regel- und Feldpositionen am tatsächlich geladenen neutralen Prozessstand. */
internal class ProcessPositionObservationTest {
    private val tenant = TenantId("notes")
    private val id = UUID(0, 12)
    private val decision = UUID(0, 34)
    private val state = InMemoryState().apply { tenants += tenant }
    private val catalog = StubCatalog(listOf(SNAPSHOT))
    private val stand = catalog.activate(tenant, PACKAGE, DECLARATIONS)
    private val evaluator = ProcessStepEvaluation(
        RuleStands(catalog, DECLARATIONS), InMemoryObjects(state), UnusedRelations, InMemoryStandCauses(state), ids = { decision },
    )
    private val candidate = CandidateSubject(
        ObjectInstance(tenant, id, TYPE, "1", 4, mapOf(
            "title" to TypedValue.Text("note"), "suffix" to TypedValue.Text("!"),
            "flag" to TypedValue.Bool(true), "unread" to TypedValue.Text("noise"),
        )),
        4, mapOf("title" to 3, "missing" to 2),
        evaluatedAttributes = emptySet(),
    )

    /** @spec SPEC-457 Nr. 1 und Nr. 5 a) bis c) */
    @Test
    fun `Regel und leere Regel tragen eigene unabhaengige Beobachtungen`() = transaction { tx ->
        val check = ref("check")
        val expected = listOf(read("flag", 4), read("title", 3))
        val observed = evaluator.evaluateObserved(tx, tenant, check, candidate, emptyMap(), "note")
        assertEquals(ordinary(tx, check, candidate), observed.inputs)
        assertEquals(true, observed.inputs.result.matched)
        assertEquals(decision, observed.inputs.result.decisionId)
        assertEquals(CandidateDependencies(expected), observed.inputs.ruleDependencies)
        assertEquals(expected, observed.ruleReads)
        assertEquals(emptyMap<String, List<CandidateRead>>(), observed.fieldReads)

        val unconditional = ref("unconditional")
        val empty = evaluator.evaluateObserved(tx, tenant, unconditional, candidate, emptyMap(), "note")
        assertEquals(ordinary(tx, unconditional, candidate), empty.inputs)
        assertEquals(CandidateDependencies(emptyList()), empty.inputs.ruleDependencies)
        assertEquals(emptyList<CandidateRead>(), empty.ruleReads)
        assertEquals(emptyMap<String, List<CandidateRead>>(), empty.fieldReads)
    }

    /**
     * @spec SPEC-457 Nr. 5 a) bis c)
     * @spec SPEC-460 Nr. 10 und Nr. 11
     */
    @Test
    fun `Befehlsfelder haben getrennte Lesesaetze mit fehlender Position und Ersatzversion`() = transaction { tx ->
        val ref = ref("describe")
        val observed = evaluator.evaluateObserved(tx, tenant, ref, candidate, emptyMap(), "note")
        val expected = mapOf(
            "first" to listOf(read("title", 3), read("suffix", 4)),
            "second" to listOf(read("missing", 2), read("title", 3)),
            "objectId" to emptyList(), "literal" to emptyList(),
        )
        assertEquals(ordinary(tx, ref, candidate), observed.inputs)
        assertEquals(mapOf(
            "first" to TypedValue.Text("note!note"), "second" to TypedValue.Text("note"),
            "objectId" to TypedValue.Text(id.toString()), "literal" to TypedValue.Text("constant"),
        ), observed.inputs.result.values)
        assertEquals(expected.mapValues { CandidateDependencies(it.value) }, observed.inputs.fieldDependencies)
        assertEquals(expected, observed.fieldReads)
        assertNull(observed.ruleReads)
    }

    /** @spec SPEC-457 Nr. 5 a) und b) */
    @Test
    fun `Positionssnapshot bleibt nach zweitem regulaeren Aufruf unveraendert`() = transaction { tx ->
        val ref = ref("describe")
        val first = evaluator.evaluateObserved(tx, tenant, ref, candidate, emptyMap(), "note")
        val later = candidate.copy(inputObjectVersion = 5, positionVersions = emptyMap())
        val second = evaluator.evaluateObserved(tx, tenant, ref, later, emptyMap(), "note")
        assertEquals(listOf(read("missing", 2), read("title", 3)), first.fieldReads.getValue("second"))
        assertEquals(listOf(read("missing", 5), read("title", 5)), second.fieldReads.getValue("second"))
        assertThrows<UnsupportedOperationException> {
            (first.fieldReads.getValue("second") as MutableList).add(read("unread", 4))
        }
        assertThrows<UnsupportedOperationException> { (first.fieldReads as MutableMap).clear() }
    }

    /**
     * @spec SPEC-457 Nr. 5 b)
     * @spec SPEC-340 Nr. 7
     * @spec SPEC-462 Nr. 4
     */
    @Test
    fun `gewoehnliche Auswertungsfehler bleiben am gleichen Eingang gleich`() = transaction { tx ->
        assertSameFailure(
            tx, "check", candidate.withValue("flag", UndeterminedValue), ErrorCode.EVALUATION_BASIS_DORMANT,
        )
        assertSameFailure(tx, "describe", candidate.withValue("title", UndeterminedValue), ErrorCode.EVALUATION_ERROR)
        assertSameFailure(tx, "missing_field", candidate, ErrorCode.EVALUATION_ERROR)
    }

    /**
     * @spec SPEC-401 Nr. 1 e) (4) und (5)
     * @spec SPEC-457 Nr. 5
     */
    @Test
    fun `neutrales Objektfeld behält den gelesenen Sonderwert und dessen Position`() = transaction { tx ->
        val ref = ref("prepare_note")
        val values = listOf(TypedValue.Text("note"), UndeterminedValue, PseudonymizedValue("synthetic-form"))
        val expected = mapOf("typeId" to emptyList(), "objectId" to emptyList(),
            "properties.title" to listOf(read("title", 3)))
        for (value in values) {
            val subject = candidate.withValue("title", value)
            val observed = evaluator.evaluateObserved(tx, tenant, ref, subject, emptyMap(), "note")
            assertEquals(ordinary(tx, ref, subject), observed.inputs)
            assertEquals(value, observed.inputs.result.values.getValue("properties.title"))
            assertEquals(expected, observed.fieldReads)
        }
    }

    private fun CandidateSubject.withValue(name: String, value: ObjectValue) =
        copy(instance = instance.copy(properties = instance.properties + (name to value)))

    private fun assertSameFailure(tx: Transaction, step: String, subject: CandidateSubject, code: ErrorCode) {
        val ref = ref(step)
        val ordinary = assertThrows<BlfException> { ordinary(tx, ref, subject) }
        val observed = assertThrows<BlfException> { evaluator.evaluateObserved(tx, tenant, ref, subject, emptyMap(), "note") }
        assertEquals(code, ordinary.code)
        assertEquals(code, observed.code)
        assertEquals(ordinary.message, observed.message)
    }

    private fun ref(step: String) = StepRef(stand.packageId, stand.version, stand.digest, "note_process", step)
    private fun read(attribute: String, version: Long) = CandidateRead(TYPE, id, version, attribute)
    private fun ordinary(tx: Transaction, step: StepRef, subject: CandidateSubject) =
        evaluator.evaluate(tx, tenant, step, subject, emptyMap(), "note")
    private fun transaction(block: (Transaction) -> Unit) =
        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant), block)

    private companion object {
        const val TYPE = "note"
        val SNAPSHOT = SchemaSnapshot(TYPE, "", listOf(
            PropertyDefinition("title", DataType.TEXT), PropertyDefinition("suffix", DataType.TEXT),
            PropertyDefinition("missing", DataType.TEXT), PropertyDefinition("flag", DataType.BOOLEAN),
            PropertyDefinition("unread", DataType.TEXT),
        ), emptyList())
        val DECLARATIONS = ProcessDeclarations(listOf(CommandDeclaration("NOTE", listOf(
            FieldDeclaration("first", AttributeType.TEXT, true), FieldDeclaration("second", AttributeType.TEXT, true),
            FieldDeclaration("objectId", AttributeType.UUID, true),
            FieldDeclaration("literal", AttributeType.TEXT, true),
        ), candidate = true), CommandDeclaration("UPDATE_OBJECT", listOf(
            FieldDeclaration("typeId", AttributeType.TEXT, true), FieldDeclaration("objectId", AttributeType.UUID, true),
        ), candidate = true)))
        val PACKAGE = """
            {"formatVersion":"1","packageId":"observation","version":"1","schemaRefs":["note"],"rules":[
               {"ruleId":"ordinary","typeId":"note","when":{"op":"and","args":[
                 {"op":"attr","source":"resource","name":"flag"},
                 {"op":"exists","args":[{"op":"attr","source":"resource","name":"title"}]}]},
                 "effect":{"kind":"DECIDE","decision":"NOTE","explanation":"Notiz"}},
               {"ruleId":"always","typeId":"note","effect":{"kind":"DECIDE","decision":"NOTE","explanation":"Notiz"}}],
             "processes":[{"id":"note_process","trigger":{"eventType":"ObjectChanged.v2","typeId":"note"},"steps":[
               {"stepId":"check","type":"EVALUATE_RULE","ruleId":"ordinary"},
               {"stepId":"unconditional","type":"EVALUATE_RULE","ruleId":"always"},
               {"stepId":"describe","type":"APPLY_COMMAND","commandType":"NOTE","fields":{
                 "first":{"op":"concat","args":[{"op":"attr","source":"resource","name":"title"},
                   {"op":"attr","source":"resource","name":"suffix"},{"op":"attr","source":"resource","name":"title"}]},
                 "second":{"op":"coalesce","args":[{"op":"attr","source":"resource","name":"missing"},
                   {"op":"attr","source":"resource","name":"title"}]},
                 "objectId":{"op":"attr","source":"resource","name":"${'$'}id"},
                 "literal":{"op":"literal","type":"TEXT","value":"constant"}}},
               {"stepId":"missing_field","type":"APPLY_COMMAND","commandType":"NOTE","fields":{
                 "first":{"op":"attr","source":"resource","name":"missing"},
                 "second":{"op":"literal","type":"TEXT","value":"constant"},
                 "objectId":{"op":"attr","source":"resource","name":"${'$'}id"},
                 "literal":{"op":"literal","type":"TEXT","value":"constant"}}},
               {"stepId":"prepare_note","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                 "typeId":{"op":"literal","type":"TEXT","value":"note"},
                 "objectId":{"op":"attr","source":"resource","name":"${'$'}id"},
                 "properties":{"title":{"op":"attr","source":"resource","name":"title"}}}}]}]}
        """.trimIndent()
    }
}
