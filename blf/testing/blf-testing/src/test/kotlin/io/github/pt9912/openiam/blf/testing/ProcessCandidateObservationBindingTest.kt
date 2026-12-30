package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObservedCandidateStepInputs
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.process.CandidateEvaluationResult
import io.github.pt9912.openiam.blf.process.CandidateObservationStatus
import io.github.pt9912.openiam.blf.process.evaluateCandidateWithObservation
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die gebundene reale Engine liefert ihre Beobachtung über die tatsächlich verwendete Aufrufoperation des Prozesskerns. */
internal class ProcessCandidateObservationBindingTest {
    private val tenant = TenantId("notes")
    private val world = EngineWorld(tenant)
    private val catalog = PackageCatalog(listOf(SNAPSHOT), DECLARATIONS)
    private val stand = catalog.activate(tenant, PACKAGE)
    private val definition = RulePackageReader.read(PACKAGE.toByteArray(), DECLARATIONS).content.processes.single()
    private val decision = UUID(0, 7)
    private val engine = ProcessStepEvaluation(
        RuleStands(catalog, DECLARATIONS), world.objects, world.relations, world.standCauses,
    ) { decision }
    private val adapter = CountingAdapter(engine)
    private val subject = CandidateSubject(
        ObjectInstance(tenant, UUID(0, 4), "note", "1", 4, mapOf(
            "title" to TypedValue.Text("Notiz"), "suffix" to TypedValue.Text("!"),
            "flag" to TypedValue.Bool(true), "unread" to TypedValue.Text("nur Groessenrechnung"),
        )), 4, mapOf("title" to 3, "missing" to 2),
        evaluatedAttributes = emptySet(),
    )

    /** @spec SPEC-457 Nr. 5 a) bis d) tatsächlich gebundene Regel, vollständige Versionszuordnung und einmalige Auswertung */
    @Test
    fun `gebundener Regelaufruf hat seine beobachteten Positionen und lokalen Befund`() = transaction { tx ->
        val result = evaluate(tx, "check", subject)
        assertEquals(true, result.inputs.result.matched)
        assertEquals(decision, result.inputs.result.decisionId)
        val expected = listOf(read("flag", 4), read("title", 3))
        val observation = checkNotNull(adapter.observed)
        assertEquals(expected, observation.ruleReads)
        assertEquals(emptyMap<String, List<CandidateRead>>(), observation.fieldReads)
        assertEquals(expected, result.inputs.ruleDependencies?.reads)
        assertEquals(regular(tx, "check", subject), result.inputs)
        assertSame(observation.inputs, result.inputs)
        assertEquals(setOf("flag", "title"), result.observation.attributes)
        assertEquals(CandidateObservationStatus.CONSISTENT, result.observation.status)
        assertOneCall(tx)
    }

    /** @spec SPEC-457 Nr. 5 b), d) tatsächlich beobachtete leere Regelliste */
    @Test
    fun `Regel ohne Lesung hat tatsaechlich beobachtete leere Liste`() = transaction { tx ->
        val result = evaluate(tx, "unconditional", subject)
        assertEquals(regular(tx, "unconditional", subject), result.inputs)
        assertEquals(emptyList<CandidateRead>(), checkNotNull(adapter.observed).ruleReads)
        assertEquals(emptySet<String>(), result.observation.attributes)
        assertEquals(CandidateObservationStatus.CONSISTENT, result.observation.status)
        assertOneCall(tx)
    }

    /** @spec SPEC-457 Nr. 5 a) bis d) gebundene Befehlsfelder, gelesene Abwesenheit und Ersatzversion */
    @Test
    fun `neutrale Befehlsfelder liefern getrennt ihre tatsaechlichen Lesungen und ihre Werte`() = transaction { tx ->
        val result = evaluate(tx, "describe", subject)
        val expected = mapOf(
            "first" to listOf(read("title", 3), read("suffix", 4)),
            "remark" to listOf(read("missing", 2), read("title", 3)),
            "objectId" to emptyList(), "literal" to emptyList(),
        )
        val observation = checkNotNull(adapter.observed)
        assertNull(observation.ruleReads)
        assertEquals(expected, observation.fieldReads)
        assertEquals(expected, result.inputs.fieldDependencies.mapValues { it.value.reads })
        assertEquals(mapOf(
            "first" to TypedValue.Text("Notiz!Notiz"), "remark" to TypedValue.Text("Notiz"),
            "objectId" to TypedValue.Text(subject.instance.id.toString()), "literal" to TypedValue.Text("constant"),
        ), result.inputs.result.values)
        assertEquals(regular(tx, "describe", subject), result.inputs)
        assertSame(observation.inputs, result.inputs)
        assertEquals(CandidateObservationStatus.CONSISTENT, result.observation.status)
        assertEquals(setOf("title", "suffix", "missing"), result.observation.attributes)
        assertOneCall(tx)
    }

    /** @spec SPEC-457 Nr. 5 d) abgegrenzte Beobachtung je Aufruf */
    @Test
    fun `vorherige Beobachtung bleibt von spaeterer regulaerer Auswertung getrennt`() = transaction { tx ->
        val first = evaluate(tx, "describe", subject)
        val prior = checkNotNull(adapter.observed)
        val later = subject.copy(instance = subject.instance.copy(version = 5), inputObjectVersion = 5,
            positionVersions = emptyMap())
        val second = evaluate(tx, "describe", later)
        assertEquals(2, adapter.observedCalls)
        assertEquals(0, adapter.ordinaryCalls)
        assertEquals(listOf(read("missing", 2), read("title", 3)), prior.fieldReads.getValue("remark"))
        assertEquals(listOf(read("missing", 5), read("title", 5)), checkNotNull(adapter.observed).fieldReads.getValue("remark"))
        assertEquals(CandidateObservationStatus.CONSISTENT, first.observation.status)
        assertEquals(CandidateObservationStatus.CONSISTENT, second.observation.status)
    }

    /** @spec SPEC-457 Nr. 2 und Nr. 5 d) unveränderter Fehler und kein abgeschlossenes Beobachtungsergebnis */
    @Test
    fun `Fehler der regulaeren neutralen Auswertung bleibt am Aufruf unveraendert`() = transaction { tx ->
        val dormant = subject.copy(instance = subject.instance.copy(
            properties = subject.instance.properties + ("flag" to UndeterminedValue),
        ))
        val ordinary = assertThrows<BlfException> { regular(tx, "check", dormant) }
        val observed = assertThrows<BlfException> { evaluate(tx, "check", dormant) }
        assertEquals(ErrorCode.EVALUATION_BASIS_DORMANT, ordinary.code)
        assertEquals(ordinary.code, observed.code)
        assertEquals(ordinary.message, observed.message)
        assertNull(adapter.observed)
        assertOneCall(tx)
    }

    private fun assertOneCall(tx: Transaction) {
        assertEquals(1, adapter.observedCalls)
        assertEquals(0, adapter.ordinaryCalls)
        assertSame(tx, adapter.transaction)
        assertEquals(emptyList<UUID>(), world.events())
        assertEquals(emptyList<ObjectInstance>(), world.versions(tenant, subject.instance.id))
    }

    private fun evaluate(tx: Transaction, step: String, candidate: CandidateSubject): CandidateEvaluationResult =
        evaluateCandidateWithObservation(adapter, tx, tenant, ref(step), definition.step(step), candidate,
            emptyMap(), "note")
    private fun regular(tx: Transaction, step: String, candidate: CandidateSubject) =
        engine.evaluate(tx, tenant, ref(step), candidate, emptyMap(), "note")
    private fun read(name: String, version: Long) = CandidateRead("note", subject.instance.id, version, name)
    private fun ref(step: String) = StepRef(stand.packageId, stand.version, stand.digest, definition.id, step)
    private fun transaction(block: (Transaction) -> Unit) = world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant), block)

    private class CountingAdapter(private val engine: ObservedProcessCandidateEvaluation) : ObservedProcessCandidateEvaluation {
        var ordinaryCalls = 0
            private set
        var observedCalls = 0
            private set
        var observed: ObservedCandidateStepInputs? = null
            private set
        var transaction: Transaction? = null
            private set

        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputs {
            ordinaryCalls++
            return engine.evaluate(tx, tenantId, step, subject, results, correlationId)
        }

        override fun evaluateObserved(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): ObservedCandidateStepInputs {
            observedCalls++
            transaction = tx
            observed = null
            return engine.evaluateObserved(tx, tenantId, step, subject, results, correlationId).also { observed = it }
        }
    }

    private companion object {
        val SNAPSHOT = SchemaSnapshot("note", "", listOf(
            PropertyDefinition("title", DataType.TEXT), PropertyDefinition("suffix", DataType.TEXT),
            PropertyDefinition("missing", DataType.TEXT), PropertyDefinition("flag", DataType.BOOLEAN),
            PropertyDefinition("unread", DataType.TEXT),
        ), emptyList())
        val DECLARATIONS = ProcessDeclarations(listOf(CommandDeclaration("NOTE", listOf(
            FieldDeclaration("first", AttributeType.TEXT, true), FieldDeclaration("remark", AttributeType.TEXT, true),
            FieldDeclaration("objectId", AttributeType.UUID, true), FieldDeclaration("literal", AttributeType.TEXT, true),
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
                 "remark":{"op":"coalesce","args":[{"op":"attr","source":"resource","name":"missing"},
                   {"op":"attr","source":"resource","name":"title"}]},
                 "objectId":{"op":"attr","source":"resource","name":"${'$'}id"},
                 "literal":{"op":"literal","type":"TEXT","value":"constant"}}}]}]}
        """.trimIndent()
    }
}
