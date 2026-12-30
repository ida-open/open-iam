package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObservedCandidateStepInputs
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Reine Positionsbelegdiagnose bei neutralen Regeln und NOTE-Feldern. */
internal class ProcessCandidateObservationTest {
    private val tenant = TenantId("note")
    private val subject = CandidateSubject(
        ObjectInstance(tenant, UUID(0, 5), "note", "1", 4, mapOf("title" to TypedValue.Text("note"))),
        4, mapOf("title" to 3),
        evaluatedAttributes = emptySet(),
    )
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
    private val title = read("title", 3)
    private val other = read("other", 4)
    private val rule = Step.EvaluateRule("rule", null, "note_rule")
    private val command = Step.ApplyCommand("note", null, "NOTE", mapOf(
        "first" to Expr.Attr("title", emptyList()),
        "literal" to Expr.Literal(AttributeType.TEXT, TypedValue.Text("constant")),
    ))

    /** @spec SPEC-457 Nr. 5 d) vorhandene leere oder gefüllte Regellisten */
    @Test
    fun `Regelbeobachtung stimmt je Positionsmenge einschliesslich leerer Liste`() {
        diagnose(rule, ruleObservation(listOf(title, other), listOf(other, title)), CandidateObservationStatus.CONSISTENT)
        diagnose(rule, ruleObservation(emptyList(), emptyList()), CandidateObservationStatus.CONSISTENT)
    }

    /** @spec SPEC-457 Nr. 5 d) Regelzuordnung */
    @Test
    fun `fehlende oder zusaetzliche Regelzuordnung ist abweichende Belegform`() {
        val input = ruleInputs(listOf(title))
        val noRule = input.copy(ruleDependencies = null)
        val withFields = input.copy(fieldDependencies = mapOf("extra" to CandidateDependencies(emptyList())))
        val cases = listOf(
            ObservedCandidateStepInputs(input, null), ObservedCandidateStepInputs(noRule, listOf(title)),
            ObservedCandidateStepInputs(withFields, listOf(title)),
            ObservedCandidateStepInputs(input, listOf(title), mapOf("extra" to emptyList())),
        )
        cases.forEach { diagnose(rule, it, CandidateObservationStatus.DIFFERENT) }
    }

    /** @spec SPEC-457 Nr. 5 d) vollständige Tupel, Mengenvergleich und einmalige Beobachtung je Position */
    @Test
    fun `abweichende technische Positionsbelege bleiben reine lokale Diagnose`() {
        val input = ruleInputs(listOf(title))
        val deviations = listOf(
            emptyList(), listOf(title, other), listOf(title, title),
            listOf(title.copy(typeId = "other")), listOf(title.copy(objectId = UUID(0, 6))),
            listOf(title.copy(version = 4)), listOf(title.copy(attributeId = "other")),
        )
        deviations.forEach { diagnose(rule, ObservedCandidateStepInputs(input, it), CandidateObservationStatus.DIFFERENT) }
        val notAttribute = read(Expr.Attr.ID, 4)
        diagnose(rule, ruleObservation(listOf(notAttribute), listOf(notAttribute)), CandidateObservationStatus.DIFFERENT)
    }

    /** @spec SPEC-457 Nr. 5 d) Feldzuordnung */
    @Test
    fun `gebundene Befehlsfelder haben genau ihre getrennten Positionslisten`() {
        val fields = mapOf("first" to listOf(title), "literal" to emptyList())
        val input = fieldInputs(fields)
        diagnose(command, ObservedCandidateStepInputs(input, fieldReads = fields), CandidateObservationStatus.CONSISTENT)
        val empty = fields.mapValues { emptyList<CandidateRead>() }
        diagnose(command, ObservedCandidateStepInputs(fieldInputs(empty), fieldReads = empty),
            CandidateObservationStatus.CONSISTENT)
        val deviations = listOf(
            ObservedCandidateStepInputs(input, fieldReads = fields - "literal"),
            ObservedCandidateStepInputs(input, fieldReads = fields + ("extra" to emptyList())),
            ObservedCandidateStepInputs(input, fieldReads = mapOf("first" to emptyList(), "literal" to listOf(title))),
            ObservedCandidateStepInputs(input, fieldReads = fields + ("first" to listOf(title, title))),
            ObservedCandidateStepInputs(input, ruleReads = emptyList(), fieldReads = fields),
            ObservedCandidateStepInputs(input.copy(ruleDependencies = CandidateDependencies(emptyList())), fieldReads = fields),
            ObservedCandidateStepInputs(fieldInputs(fields - "literal"), fieldReads = fields),
            ObservedCandidateStepInputs(fieldInputs(fields + ("extra" to emptyList())), fieldReads = fields),
        )
        deviations.forEach { diagnose(command, it, CandidateObservationStatus.DIFFERENT) }
    }

    /** @spec SPEC-457 Nr. 5 d) abgelöste, unveränderliche Zusatzbezüge */
    @Test
    fun `Snapshot haelt Regelliste Feldlisten und Feldzuordnung fest`() {
        val ruleReads = mutableListOf(title)
        val fieldReads = mutableListOf(other)
        val fields = mutableMapOf<String, List<CandidateRead>>("first" to fieldReads)
        val snapshot = ObservedCandidateStepInputs(ruleInputs(listOf(title)), ruleReads, fields)
        ruleReads.clear()
        fieldReads.clear()
        fields.clear()
        assertEquals(listOf(title), snapshot.ruleReads)
        assertEquals(mapOf("first" to listOf(other)), snapshot.fieldReads)
        assertThrows<UnsupportedOperationException> { (checkNotNull(snapshot.ruleReads) as MutableList).clear() }
        assertThrows<UnsupportedOperationException> { (snapshot.fieldReads.getValue("first") as MutableList).clear() }
        assertThrows<UnsupportedOperationException> { (snapshot.fieldReads as MutableMap).clear() }
    }

    /** @spec SPEC-457 Nr. 2 und Nr. 5 b), d) unveränderter Fehlerausgang */
    @Test
    fun `Fehler der regulaeren Auswertung bleibt derselbe Fehler`() {
        val failure = BlfException(ErrorCode.EVALUATION_ERROR, "Notiz fehlt")
        val adapter = Adapter { throw failure }
        val caught = assertThrows<BlfException> { evaluateCandidateWithObservation(
            adapter, tx, tenant, ref(rule), rule, subject, emptyMap(), "note",
        ) }
        assertSame(failure, caught)
        assertEquals(1, adapter.calls)
    }

    private fun read(name: String, version: Long) = CandidateRead("note", subject.instance.id, version, name)
    private fun ref(step: Step) = StepRef("notes", "1", "digest", "process", step.stepId)
    private fun ruleInputs(reads: List<CandidateRead>) = CandidateStepInputs(
        StepInputs(true, UUID(0, 9), emptyMap()), CandidateDependencies(reads),
    )
    private fun ruleObservation(declared: List<CandidateRead>, actual: List<CandidateRead>) =
        ObservedCandidateStepInputs(ruleInputs(declared), actual)
    private fun fieldInputs(fields: Map<String, List<CandidateRead>>) = CandidateStepInputs(
        StepInputs(null, null, mapOf("first" to TypedValue.Text("note"), "literal" to TypedValue.Text("constant"))),
        fieldDependencies = fields.mapValues { CandidateDependencies(it.value) },
    )

    private fun diagnose(step: Step, observed: ObservedCandidateStepInputs, expected: CandidateObservationStatus) {
        val adapter = Adapter { observed }
        val result = evaluateCandidateWithObservation(adapter, tx, tenant, ref(step), step, subject, emptyMap(), "note")
        assertEquals(1, adapter.calls)
        assertSame(observed.inputs, result.inputs)
        assertEquals(expected, result.observation.status)
    }

    private class Adapter(private val observed: () -> ObservedCandidateStepInputs) : ObservedProcessCandidateEvaluation {
        var calls = 0
            private set

        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputs = error("Ergänzend gebundener Aufruf")

        override fun evaluateObserved(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): ObservedCandidateStepInputs {
            calls++
            return observed()
        }
    }
}
