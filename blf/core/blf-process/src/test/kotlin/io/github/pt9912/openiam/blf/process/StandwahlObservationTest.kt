package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObservedCandidateStepInputs
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.Trigger
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Der tatsächlich verwendete interne Kandidatenpfad sammelt die Positionsdiagnose in neutralen NOTE-Abläufen. */
internal class StandwahlObservationTest {
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
    private val current = ProcessInstance(
        tenant, UUID(0, 1), "notes", "note_process", "1", "digest", UUID(0, 2),
        CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), "READY", "note", "note", emptyList(), 0, 0,
        triggerObjectVersion = 4,
    )
    private val note = Step.ApplyCommand("note", null, "NOTE", mapOf(
        "summary" to Expr.Attr("suffix", emptyList()),
        "remark" to Expr.Call("coalesce", listOf(Expr.Attr("missing", emptyList()), text("default"))),
        "literal" to text("constant"),
    ))
    private val definition = ProcessDefinition("note_process", Trigger("ObjectChanged.v2", "note", null), listOf(
        Step.EvaluateRule("first", null, "condition"),
        Step.Branch("route", "first", "second", "note"),
        Step.EvaluateRule("second", "note", "title_present"), note,
    ), null, null)
    private val subject = CandidateSubject(
        ObjectInstance(tenant, UUID(0, 2), "note", "1", 4, mapOf(
            "flag" to TypedValue.Bool(true), "title" to TypedValue.Text("Notiz"), "suffix" to TypedValue.Text("!"),
        )), 4, mapOf("title" to 3, "missing" to 2),
        evaluatedAttributes = emptySet(),
    )

    /** @spec SPEC-457 Nr. 5 c), d) bestehender und ergänzender Adapter je einmal pro zugehöriger Auswertung */
    @Test
    fun `Altadapter und beobachtender Adapter liefern gleiches normales Kandidatenergebnis`() {
        val ordinary = OrdinaryAdapter()
        val observed = ObservedAdapter()
        val original = candidate(ordinary)
        val result = candidate(observed)
        val steps = listOf("first", "second", "note")
        assertEquals(steps, ordinary.calls)
        assertEquals(emptyList<String>(), observed.ordinary.calls)
        assertEquals(steps, observed.calls)
        assertEquals(original.values, result.values)
        assertEquals(original.path, result.path)
        assertEquals(original.results, result.results)
        assertEquals(original.causes, result.causes)
        assertEquals(original.fieldProvenance, result.fieldProvenance)
        assertEquals(original.positionVersions, result.positionVersions)
        assertEquals(setOf("flag", "title", "suffix", "missing"), original.reads)
        assertEquals(original.reads, result.reads)
        assertEquals(CandidateObservationStatus.UNAVAILABLE, original.observation.status)
        assertEquals(emptySet<String>(), original.observation.attributes)
        assertEquals(CandidateObservationStatus.CONSISTENT, result.observation.status)
        assertEquals(result.reads, result.observation.attributes)
    }

    /** @spec SPEC-457 Nr. 5 d) hinzugekommene Beobachtungen gehören nur zum konkreten Kandidatenaufruf */
    @Test
    fun `getrennte regulaere Kandidatenwege behalten ihre eigene Lesemenge und Beobachtung`() {
        val adapter = ObservedAdapter()
        val first = candidate(adapter)
        val later = subject.copy(instance = subject.instance.copy(
            properties = subject.instance.properties + ("flag" to TypedValue.Bool(false)), version = 5,
        ), inputObjectVersion = 5, positionVersions = emptyMap())
        val second = candidate(adapter, later, ProcessDecisionBasis.Candidate.N)
        assertEquals(listOf("first", "second", "note", "first", "note"), adapter.calls)
        assertEquals(setOf("flag", "title", "suffix", "missing"), first.reads)
        assertEquals(setOf("flag", "suffix", "missing"), second.reads)
        assertEquals(first.reads, first.observation.attributes)
        assertEquals(second.reads, second.observation.attributes)
        assertEquals(CandidateObservationStatus.CONSISTENT, first.observation.status)
        assertEquals(CandidateObservationStatus.CONSISTENT, second.observation.status)
    }

    /** @spec SPEC-457 Nr. 5 d) abweichende Belegdaten ergeben allein einen Diagnosebefund */
    @Test
    fun `lokale Diagnoseabweichung aendert die bisherige Lesemenge und das NOTE-Ergebnis nicht`() {
        val ordinary = candidate(OrdinaryAdapter())
        val observed = candidate(ObservedAdapter(different = true))
        assertEquals(ordinary.reads, observed.reads)
        assertEquals(ordinary.values, observed.values)
        assertEquals(ordinary.results, observed.results)
        assertEquals(CandidateObservationStatus.DIFFERENT, observed.observation.status)
        assertEquals(setOf("flag", "suffix", "missing"), observed.observation.attributes)
    }

    /** @spec SPEC-457 Nr. 5 d) Kandidat ohne tatsächlich ausgeführten Aufruf */
    @Test
    fun `Kandidat ohne Auswertung hat keine Positionsbeobachtung`() {
        val adapter = ObservedAdapter()
        val noEvaluation = definition.copy(steps = listOf(Step.WaitForTimer("pause", "END", 1), note))
        val result = operator(adapter).candidate(tx, current, noEvaluation,
            ProcessDecisionBasis.Candidate.O, subject, 4)
        assertEquals(emptyList<String>(), adapter.calls)
        assertNull(result.values)
        assertEquals(emptySet<String>(), result.reads)
        assertEquals(CandidateObservationStatus.UNAVAILABLE, result.observation.status)
        assertEquals(emptySet<String>(), result.observation.attributes)
    }

    /** @spec SPEC-457 Nr. 5 d) direkte Einzelpositionsbeobachtung bei weiterem Ergebnisbezug */
    @Test
    fun `ausserhalb des direkten Ausdrucksprofils ist nur die Einzelpositionsdiagnose verfuegbar`() {
        val ordinary = OrdinaryAdapter(withResult = true)
        val adapter = ObservedAdapter(ordinary = ordinary)
        val result = candidate(adapter)
        val step = definition.step("second")
        val reference = current.stepRef(step.stepId)
        val single = evaluateCandidateWithObservation(adapter, tx, tenant, reference, step, subject,
            mapOf("first" to true), "note")
        assertEquals(CandidateObservationStatus.CONSISTENT, single.observation.status)
        assertEquals(setOf("title"), single.observation.attributes)
        assertEquals(listOf("first"), single.inputs.ruleDependencies?.resultSteps)
        assertEquals(setOf("flag", "title", "suffix", "missing"), result.reads)
        assertEquals(result.reads, result.observation.attributes)
        assertEquals(CandidateObservationStatus.UNAVAILABLE, result.observation.status)
        assertEquals(ordinary.fields(), result.values)
    }

    private fun candidate(
        adapter: ProcessCandidateEvaluation,
        candidate: CandidateSubject = subject,
        kind: ProcessDecisionBasis.Candidate = ProcessDecisionBasis.Candidate.O,
    ) = operator(adapter).candidate(tx, current, definition, kind, candidate, candidate.inputObjectVersion)

    private fun operator(adapter: ProcessCandidateEvaluation) = ProcessStandwahl(
        LockedObjects { _, _, _, _ -> error("keine Objektlesung im Kandidatenaufruf") }, history,
        withCandidateCauses(adapter) { ref, inputs ->
            subjectReads(definition.step(ref.stepId), inputs.ruleDependencies, inputs.fieldDependencies)
        }, ledger,
        historicalDefinition = { _, _, _ -> error("kein historischer Aufruf") },
    )

    private class OrdinaryAdapter(private val withResult: Boolean = false) : ProcessCandidateEvaluation {
        val calls = mutableListOf<String>()

        fun fields() = mapOf("summary" to TypedValue.Text("!"), "remark" to TypedValue.Text("default"),
            "literal" to TypedValue.Text("constant"))

        fun inputs(step: StepRef, subject: CandidateSubject): CandidateStepInputs = when (step.stepId) {
            "first" -> CandidateStepInputs(
                StepInputs((subject.instance.properties.getValue("flag") as TypedValue.Bool).value, UUID(0, 3), emptyMap()),
                CandidateDependencies(listOf(read(subject, "flag"))),
            )
            "second" -> CandidateStepInputs(
                StepInputs(true, UUID(0, 4), emptyMap()),
                CandidateDependencies(listOf(read(subject, "title")), if (withResult) listOf("first") else emptyList()),
            )
            "note" -> CandidateStepInputs(StepInputs(null, null, fields()), fieldDependencies = mapOf(
                "summary" to CandidateDependencies(listOf(read(subject, "suffix"))),
                "remark" to CandidateDependencies(listOf(read(subject, "missing"))),
                "literal" to CandidateDependencies(emptyList()),
            ))
            else -> error("neutraler Schritt ${step.stepId}")
        }

        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputs {
            calls += step.stepId
            return inputs(step, subject)
        }
    }

    private class ObservedAdapter(
        private val different: Boolean = false,
        val ordinary: OrdinaryAdapter = OrdinaryAdapter(),
    ) : ObservedProcessCandidateEvaluation {
        val calls = mutableListOf<String>()

        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputs = ordinary.evaluate(tx, tenantId, step, subject, results, correlationId)

        override fun evaluateObserved(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): ObservedCandidateStepInputs {
            calls += step.stepId
            val inputs = ordinary.inputs(step, subject)
            return when (step.stepId) {
                "first" -> ObservedCandidateStepInputs(inputs, listOf(read(subject, "flag")))
                "second" -> ObservedCandidateStepInputs(inputs,
                    if (different) emptyList() else listOf(read(subject, "title")))
                "note" -> ObservedCandidateStepInputs(inputs, fieldReads = mapOf(
                    "summary" to listOf(read(subject, "suffix")), "remark" to listOf(read(subject, "missing")),
                    "literal" to emptyList(),
                ))
                else -> error("neutraler Schritt ${step.stepId}")
            }
        }
    }

    private companion object {
        val tenant = TenantId("note")
        fun text(value: String) = Expr.Literal(AttributeType.TEXT, TypedValue.Text(value))
        fun read(subject: CandidateSubject, attribute: String) = CandidateRead(
            subject.instance.typeId, subject.instance.id, subject.positionVersions[attribute] ?: subject.inputObjectVersion,
            attribute,
        )
        val history = object : ObjectVersionProvenanceStore {
            override fun read(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
            ): List<io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance> = error("keine historische Lesung")
            override fun record(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
                provenance: ObjectVersionProvenance,
            ) = error("keine Schreibung")
        }
        val ledger = object : CommandLedger {
            override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?): CommandReplay? =
                error("kein Ledgerzugriff")
            override fun record(
                tx: Transaction, key: CommandKey, content: CommandDigest?, replay: CommandReplay, subjects: List<UUID>,
            ) = error("keine Schreibung")
            override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = error("kein Ledgerzugriff")
            override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) = error("kein Ledgerzugriff")
        }
    }
}
