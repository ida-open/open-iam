package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditProcessSelection.Reason
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis.Candidate
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Entzug auf möglichen Wegen bei offener Position auf O und bekanntem Wert am gesperrten Stand. */
internal class ProcessRevocationTest : ProcessRevocationFixture() {
    /**
     * @spec SPEC-401 Nr. 4 a) (5), e), f), h) drittens Z1
     * @spec SPEC-123 Z9 REVOKED_IN_DOUBT am Wegwechsel und am Entzug
     */
    @Test
    fun `nach Loeschung des Pfadziels beendet O die Rolle trotz der Aenderung von U`() {
        val id = startOpen(branch("frage", "entzug", "behalten"), end, keep)
        steps(id)
        val child = assertChosen(id)
        assertEnded(id, child)
        assertEquals(causes(p1, p2, p3), contexts.last().causes)
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (5), e) Z2 Entzug hinter dem Warten
     * @spec SPEC-124 Z2 results im Zweifel
     * @spec SPEC-123 Z9 REVOKED_IN_DOUBT vor BRANCH_CHANGE und ADDED_IDENTITY
     * @spec SPEC-441 Nr. 4 f) Z2 Feld- und Wegbeleg des festgehaltenen Resultats
     */
    @Test
    fun `der Weg zum Entzug wartet und traegt keine erfundene Entscheidung`() {
        val wait = """{"stepId":"warten","type":"WAIT_FOR_EVENT",
            "eventType":"RoleAssignmentChanged.v1","timeoutSeconds":"60"}"""
        val id = startOpen(branch("frage", "warten", "behalten"), wait,
            assign("entzug", identity, uuid(role), END, "schreiben"),
            update("schreiben", "marke" to lit("danach"), next = "halt"), keep)
        steps(id)
        val child = assertChosen(id)
        assertEquals("warten", instance(id).currentStep)
        assertEquals(listOf(ProcessInstance.BranchReturn("weg", "behalten", 4)), instance(id).branchReturns)
        val result = instance(id).results.single()
        assertEquals(ProcessInstance.StepResult("frage", true, null, causes = ResultCauses.Known(causes(p1, p2, p3))), result)
        kernel.process(object : Transaction { override val scope = TransactionScope.Tenant(tenant) }, tenant,
            Events.entry("RoleAssignmentChanged.v1", subject, mapOf("identityId" to "$subject"), "c-1", now))
        kernel.claim(tenant)
        store(id, "lease_until" to null, "next_run_at" to RecordValue.DateTime(now), "step_attempts" to TypedValue.Integer(0))
        assertEnded(id, child)
        val current = instance(id)
        val consumed = ResultCauses.Known(causes(p1, p2, p3, ActorRecord("test", "x")))
        assertEquals(result.copy(causes = consumed), current.results.single())
        assertNull(contexts.last().decisionId)
        assertEquals(listOf(AuditEvaluation("p", "1", null, emptyList())), contexts.last().evaluations)
        val step = definition.step(current.currentStep) as Step.ApplyCommand
        val fields = step.fields.keys.associateWith { CandidateDependencies(emptyList()) }
        val proof = ProcessFieldEvidence(current, definition, ProcessStandwahl.taken(definition, current),
            emptyMap(), fields, 4).properties(step).single()
        assertEquals(ProvenanceRuleState.NOT_EVALUATED, proof.decisions.single().ruleState)
        assertNull(proof.decisions.single().decisionId)
        assertEquals(ProvenanceRuleState.NOT_EVALUATED, proof.branches.single().ruleState)
        assertNull(proof.branches.single().decisionId)
        trace.clear()
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(listOf("frage@1", "frage@4"), trace.filter { it.startsWith("frage@") })
        assertEquals(Reason.PROVENANCE_MISSING, selections().last().processSelection?.basisReason)
        assertEquals(1, applied.size)
    }

    private fun two(first: String, second: String): UUID {
        conditions = mapOf("zweite" to equal("label", "4"))
        return startOpen(rule("zweite"), branch("frage", first, "anderer"),
            branch("zweite", second, "behalten", "anderer"), relation, end, keep, count = 2)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z3 Der erste Entzug nach then geht vor dem früher notierten zweiten. */
    @Test
    fun `bei zwei Zielen endet allein die Zuweisung aus then`() {
        val id = two("entzug", "loesen")
        steps(id)
        assertEquals(listOf("entzug"), contexts.map { it.stepId })
        assertEnded(id, assertChosen(id))
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z3 Die erste mögliche Relation geht der Zuweisung vor. */
    @Test
    fun `bei zwei Zielen endet allein die Relation aus then`() {
        val id = two("loesen", "entzug")
        steps(id)
        assertEnded(id, assertChosen(id), "loesen")
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z3 Ohne Zuweisung endet die Relation. */
    @Test
    fun `die Vorbereitung ohne Zuweisung wirkt nicht`() {
        missing += "entzug"
        val id = two("entzug", "loesen")
        steps(id)
        assertEquals(listOf("entzug", "loesen"), contexts.map { it.stepId })
        assertEnded(id, assertChosen(id, "anderer"), "loesen")
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z3 Ohne Relation endet die Zuweisung. */
    @Test
    fun `die Vorbereitung ohne Relation wirkt nicht`() {
        missing += "loesen"
        val id = two("loesen", "entzug")
        steps(id)
        assertEnded(id, assertChosen(id, "anderer"))
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z4 Kein bestehendes Ziel. */
    @Test
    fun `ohne bestehendes Ziel endet die Instanz mit fehlender Herkunft`() {
        missing += setOf("entzug", "loesen")
        val id = two("entzug", "loesen")
        assertFailed(id)
        assertEquals(listOf("entzug", "loesen"), contexts.map { it.stepId })
        assertEquals(followUps(id).single().instanceId, selections().single().processSelection?.followUpInstanceId)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z5 Nach Löschung des Pfadziels ist die Rollenkennung auf O offen. */
    @Test
    fun `die Rolle des Entzugs darf nicht aus einer offenen Position stammen`() {
        val prior = UUID(0, 0xb3)
        val unit = other(UUID(0, 7), 1, "rolle" to "$prior")
        reached = mapOf("einheit" to { listOf(unit) })
        val select = call("if", call("eq", attr("quelle"), lit("alt")), attr("rolle", "einheit"), uuid(otherRole))
        steps = process(update("kopieren", "rolle" to select), rule("frage"), branch("frage", "entzug", "behalten"),
            assign("entzug", identity, attr("rolle"), END, "halt"), keep)
        ruleCondition = call("eq", attr("rolle"), uuid(prior))
        conditions = mapOf("frage" to Expr.Call("eq", listOf(
            Expr.Attr("rolle"), Expr.Literal(AttributeType.UUID, TypedValue.Text("$prior")),
        )))
        val id = first("rolle" to "$role", "quelle" to "alt")
        version(2, mapOf("rolle" to "$role", "quelle" to "neu"), p3)
        steps(id)
        assertEquals(TypedValue.Text("$otherRole"), latest().properties["rolle"])
        val entry = entries(id).single()
        assertEquals("rolle", entry.attributeId)
        val inputs = entry.value as OriginalValue.Inputs
        related.clear()
        reached = mapOf("einheit" to { emptyList() })
        version(4, mapOf("rolle" to "$role", "quelle" to "neu"), p2)
        val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
        val own = versions.mapValues { it.value.instance }
        val original = OriginalStateValues(
            tx, instance(id), definition, own.getValue(1L), own, provenanceStore, candidates,
        )
        assertEquals(RecordedValue.Open, original.of(entry, inputs))
        assertEquals(role, UUID.fromString((latest().properties.getValue("rolle") as TypedValue.Text).value))
        steps(id)
        assertEquals("behalten", instance(id).currentStep)
        applied.clear()
        commands.clear()
        appended.clear()
        contexts.clear()
        lastPrepared = null
        assertFailed(id)
        assertTrue(contexts.isEmpty())
        assertNull(lastPrepared)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z6 Auch ein einschränkender Schreibbefehl wirkt nicht im Zweifel. */
    @Test
    fun `kein UPDATE_OBJECT im Zweifel`() {
        val id = startOpen(branch("frage", "sperren", "behalten"),
            update("sperren", "marke" to lit("gesperrt"), next = "halt"), keep)
        assertFailed(id)
        assertTrue(contexts.isEmpty())
        assertEquals(4L, latest().version)
    }

    /** @spec SPEC-401 Nr. 4 a) (5), d) Z6 Kein Urheber ist das Ziel des Schreibbefehls. */
    @Test
    fun `nach abgewiesener Vergabe bleibt auch ein erlaubtes UPDATE_OBJECT aus`() {
        val id = startOpen(branch("frage", "sperren", "behalten"),
            update("sperren", "marke" to lit("gesperrt"), next = "halt"), keep, changedBy = p3)
        denyGrant = true
        assertFailed(id)
        assertEquals(listOf("behalten"), contexts.map { it.stepId })
        assertEquals(4L, latest().version)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z7 Der zweite Branch ist auf O festgelegt. */
    @Test
    fun `eine bekannte Regel auf O geht am Entzug vorbei`() {
        conditions = mapOf("sicher" to equal("quelle", "5"))
        val id = startOpen(branch("frage", "sicher", "behalten"),
            rule("sicher"), branch("sicher", "entzug", "behalten", "fest"), end, keep)
        assertFailed(id)
        assertTrue(contexts.isEmpty())
    }

    private fun forbidden(by: ActorRecord) {
        rejected += by.principalId
        val id = two("entzug", "loesen")
        assertFailed(id)
        assertEquals(listOf("entzug"), contexts.map { it.stepId })
        val event = appended.single { it.action == "ROLE_ASSIGNMENT_CHANGE" }
        assertEquals("REJECTED", event.outcome)
        assertEquals("OWN_ADVANTAGE_REJECTED", event.reasonCode)
        assertEquals(followUps(id).single().instanceId, selections().single().processSelection?.followUpInstanceId)
    }

    /** @spec SPEC-401 Nr. 4 a) (5), d) Z8 Ein Verbot zu Gunsten eines Urhebers des Eintrags bleibt bestehen. */
    @Test
    fun `der Urheber allein der Kopie auf O verhindert den eigenen Vorteil`() {
        val author = actor("p4", UUID(0, 4))
        readBy = { step, version -> if (step == "kopieren" && version == 1L) causes(author) else null }
        forbidden(author)
    }

    /** @spec SPEC-401 Nr. 4 a) (5), d) Z8 Ein Verbot zu Gunsten eines Urhebers allein von N bleibt bestehen. */
    @Test
    fun `der Urheber allein von N verhindert den eigenen Vorteil`() = forbidden(p2)

    /** @spec SPEC-401 Nr. 4 a) (5) Z13 Ein noch nicht ausgeführtes EMIT_EVENT ist selbst die nächste Wirkung. */
    @Test
    fun `ein Entzug hinter einer Meldung wirkt nicht im Zweifel`() {
        val id = startOpen(branch("frage", "melden", "behalten"), emit, end, keep)
        assertFailed(id)
        assertTrue(emitted.isEmpty())
        assertTrue(contexts.isEmpty())
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z3 Auch bei gleichem Ziel zählt die erste Antwort für die Reihenfolge. */
    @Test
    fun `die erste Wahl mit gleichem Ziel bindet die wiederholte Verzweigung vor dem Entzug`() {
        conditions = mapOf("frage" to equal("label", "6"), "zweite" to equal("label", "6"))
        val id = startOpen(rule("zweite"), branch("frage", "wahl", "wahl"),
            branch("zweite", "nochmal", "loesen", "wahl"), branch("frage", "behalten", "entzug", "nochmal"),
            end, relation, keep, count = 2)
        steps(id)
        assertEquals(listOf("loesen"), contexts.map { it.stepId })
        val child = assertChosen(id, "wahl")
        assertEquals(true, instance(id).results.single { it.stepId == "frage" }.matched)
        assertEnded(id, child, "loesen")
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z3 Beide Antworten der ersten Regel erreichen dieselbe zweite Wahl. */
    @Test
    fun `die Reihenfolge nach gleichlautenden Zielen folgt der direkten Ausfuehrung`() {
        conditions = mapOf("frage" to equal("label", "3"), "zweite" to equal("label", "3"))
        steps = process(rule("frage"), rule("zweite"), branch("frage", "wahl", "wahl"),
            branch("zweite", "nochmal", "loesen", "wahl"), branch("frage", "behalten", "entzug", "nochmal"),
            end, relation, keep)
        val id = first("label" to "0")
        val answers = listOf(true, false)
        val paths = answers.flatMap { answer -> answers.map { definition.direct(answer, it) } }
        val ordered = paths.map { it.last() }.filter { it != "behalten" }.distinct()
        val chosen = selection(id, paths.last().last())
        assertEquals(ordered, chosen.paths.map { it.last() })
    }

    private fun third(limited: Boolean, possible: Boolean) {
        if (limited) conditions = mapOf("frage" to equal("label", "6"))
        val id = startOpen(branch("frage", "entzug", "behalten"),
            if (possible) end else assign("entzug", identity, uuid(role), next = "halt"), keep, changedBy = p3)
        denyGrant = !limited
        if (limited) {
            assertEquals("entzug", instance(id).currentStep)
            version(5, mapOf("label" to "7", "quelle" to "5", "marke" to "0"), p3)
            store(id, "branch_returns" to ProcessInstances.encodeBranchReturns(
                listOf(ProcessInstance.BranchReturn("weg", "behalten", 5))), "path_changes" to TypedValue.Integer(1))
        }
        if (possible) {
            steps(id)
            if (!limited) {
                assertEquals(0, rightsAdvances)
                steps(id)
            }
            assertEquals(Reason.REVOKED_IN_DOUBT, selections().last().processSelection?.basisReason)
            assertEquals(1, applied.size)
            assertEquals(1, rightsAdvances)
        } else assertFailed(id)
        assertTrue(followUps(id).isEmpty())
    }

    /** @spec SPEC-401 Nr. 4 a) (5), d), f) Z14 a), Z15 Abweisung ohne hinzugekommene betroffene Identität. */
    @Test
    fun `nach Abweisung von N wirkt der Entzug ohne Folgeinstanz`() = third(false, true)

    /** @spec SPEC-401 Nr. 4 a) (5), d) Z14 a) Abweisung ohne möglichen Entzug. */
    @Test
    fun `Abweisung ohne Entzug beendet die Instanz`() = third(false, false)

    /** @spec SPEC-401 Nr. 4 a) (5), e), f) Z14 b), Z15 Sperre ohne hinzugekommene betroffene Identität. */
    @Test
    fun `bei Rueckwechselsperre wirkt der Entzug ohne Folgeinstanz`() = third(true, true)

    /** @spec SPEC-401 Nr. 4 a) (5), e) Z14 b) Sperre ohne möglichen Entzug. */
    @Test
    fun `Rueckwechselsperre ohne Entzug beendet die Instanz`() = third(true, false)

    /** @spec SPEC-401 Nr. 4 a) (5) Z16 a) Auf beiden Wegen trägt O denselben Wert. */
    @Test
    fun `der gleiche Wert auf beiden Wegen bleibt bestimmt`() {
        conditions = mapOf("frage" to equal("label", "6"))
        val id = startOpen(branch("frage", "schreiben", "halt"),
            update("schreiben", "marke" to lit("alt")), changedBy = p3, initial = "alt")
        steps(id)
        assertEquals(OriginalValue.Version(4), entries(id).last().value)
        assertEquals(TypedValue.Text("alt"), latest().properties["marke"])
        assertEquals(Reason.FOREIGN_CHANGE, selections().single().processSelection?.basisReason)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z16 b) Eine Reihe von Zusammenläufen führt zu genau einem Entzug. */
    @Test
    fun `die Suche wertet jede Regel trotz Zusammenlauf einmal auf O aus`() {
        val chain = (1..10).flatMap { i ->
            val to = if (i == 10) "entzug" else "test${i + 1}"
            listOf(rule("test$i"), branch("test$i", "links$i", "rechts$i", "wahl$i"),
                rule("links$i", to), rule("rechts$i", to))
        }
        conditions = (1..10).associate { "test$it" to equal("label", "6") }
        val id = startOpen(branch("frage", "test1", "behalten"), *chain.toTypedArray(), end, keep)
        steps(id)
        val child = assertChosen(id)
        assertEquals(33, trace.count { it.endsWith("@1") })
        assertTrue(trace.filter { it.endsWith("@1") }.groupingBy { it }.eachCount().values.all { it == 1 })
        steps(id, 20)
        assertEnded(id, child)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z17 Die erste Kante zum Entzug führt über eine Meldung. */
    @Test
    fun `der direkte Weg bleibt neben der Meldung moeglich`() {
        conditions = mapOf("zweite" to equal("label", "4"))
        val id = startOpen(rule("zweite"), branch("frage", "wahl", "behalten"),
            branch("zweite", "melden", "entzug", "wahl"), emit, end, keep, count = 2)
        steps(id)
        assertEnded(id, assertChosen(id))
        assertTrue(emitted.isEmpty())
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z17 Beide möglichen Wege führen über eine Meldung. */
    @Test
    fun `wenn jeder Weg eine Meldung erzeugt bleibt der Entzug aus`() {
        conditions = mapOf("zweite" to equal("label", "4"))
        val id = startOpen(rule("zweite"), branch("frage", "wahl", "behalten"),
            branch("zweite", "melden", "andere", "wahl"), emit, emit.replace("melden", "andere"), end, keep, count = 2)
        assertFailed(id)
        assertTrue(emitted.isEmpty())
    }

    private fun afterEffect(action: String, emittedAlready: Boolean) {
        conditions = mapOf("zweite" to equal("label", "3"))
        val id = startOpen(branch("frage", "zusatz", "wirkung"), rule("zusatz"), action,
            rule("zweite"), branch("zweite", "entzug", "behalten", "wahl"), end, keep, changedBy = p3)
        assertEquals("wirkung", instance(id).currentStep)
        steps(id)
        val effects = if (emittedAlready) 1 else 0
        assertEquals(effects, emitted.size)
        version(5, mapOf("label" to "7", "quelle" to "5", "marke" to "0"), p2)
        applied.clear()
        commands.clear()
        appended.clear()
        steps(id, 2)
        assertEquals("entzug", instance(id).currentStep)
        assertTrue(applied.isEmpty())
        assertEquals("wahl", selections().single().processSelection?.branchStepId)
        steps(id)
        assertEquals(listOf(Reason.REVOKED_IN_DOUBT, Reason.REVOKED_IN_DOUBT),
            selections().map { it.processSelection?.basisReason })
        assertEquals(1, applied.size)
        assertEquals(effects, emitted.size)
        assertEquals(1, rightsAdvances)
        assertEquals(5L, followUps(id).single().triggerObjectVersion)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z17 Der kürzere gelaufene Weg bleibt vor der bestätigten Schreibung erhalten. */
    @Test
    fun `der gelaufene Weg fuehrt trotz laengerem then vor der Schreibung zum Entzug`() =
        afterEffect(update("wirkung", "marke" to lit("0")), false)

    /** @spec SPEC-401 Nr. 4 a) (5) Z17 Die bestätigte Meldung wirkt auf dem gelaufenen Weg genau einmal. */
    @Test
    fun `der gelaufene Weg fuehrt trotz laengerem then vor der Meldung zum Entzug`() =
        afterEffect(emit.replace("melden", "wirkung").replace("entzug", "zweite"), true)

    /** @spec SPEC-401 Nr. 4 a) (5), e) Z17 Nur der Weg über zusatz kann das wahre Ergebnis liefern. */
    @Test
    fun `ein fehlendes Regelergebnis fuehrt nur nach otherwise`() {
        conditions = mapOf("frage" to equal("label", "6"))
        val id = startOpen(branch("frage", "wahl", "zusatz"), rule("zusatz"),
            branch("zusatz", "entzug", "behalten", "wahl"), end, keep)
        steps(id)
        val child = assertChosen(id)
        assertEquals("zusatz", instance(id).currentStep)
        steps(id)
        assertEnded(id, child)
        val result = instance(id).results.single { it.stepId == "zusatz" }
        assertTrue(result.matched)
        assertTrue(result.decisionId != null)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z7 Keine Regel trifft auf demselben Weg zugleich zu und nicht zu. */
    @Test
    fun `zwei Verzweigungen derselben Regel treffen dieselbe Entscheidung`() {
        val id = startOpen(branch("frage", "wahl", "behalten"),
            branch("frage", "halt", "entzug", "wahl"), end, keep)
        assertFailed(id)
        assertTrue(contexts.isEmpty())
    }

    private fun mixedInputs(bothOpen: Boolean) {
        val author = actor("p4", UUID(0, 4))
        rejected += author.principalId
        readBy = { step, version -> if (step == "wissen" && version == 1L) causes(author) else null }
        val fields = if (bothOpen) listOf("label", "marke") else listOf("marke", "label")
        val arguments = fields.map { Expr.Attr(it) }
        conditions = mapOf("frage" to Expr.Call("eq", arguments))
        ruleCondition = call("eq", attr(fields.first()), attr(fields.last()))
        val unit = other(UUID(0, 7), 1, "zahl" to "1")
        reached = mapOf("einheit" to { listOf(unit) })
        val value = if (bothOpen) call("max", attr("zahl", "einheit"), attr("quelle")) else lit("klar")
        steps = process(update("wissen", "marke" to value), copy, rule("frage"),
            branch("frage", "entzug", "behalten"), end, keep)
        val id = first("label" to "0", "quelle" to "3", "marke" to "0")
        version(2, mapOf("label" to "0", "quelle" to "5", "marke" to "0"), p3)
        steps(id, 2)
        assertTrue(author in entries(id).first { it.attributeId == "marke" }.causes.actors)
        assertTrue(author !in entries(id).first { it.attributeId == "label" }.causes.actors)
        related.clear()
        reached = mapOf("einheit" to { emptyList() })
        version(5, mapOf("label" to "6", "quelle" to "5", "marke" to "7"), p2)
        steps(id)
        applied.clear()
        commands.clear()
        appended.clear()
        contexts.clear()
        assertFailed(id)
        assertTrue(author in contexts.single().causes.actors)
        assertEquals("OWN_ADVANTAGE_REJECTED", appended.single { it.action == "ROLE_ASSIGNMENT_CHANGE" }.reasonCode)
    }

    /** @spec SPEC-401 Nr. 4 a) (3), (5) Z8 Der Urheber des bekannten Eingangs verhindert den eigenen Vorteil. */
    @Test
    fun `auch der bekannte Eingang einer offenen Bedingung zaehlt`() = mixedInputs(false)

    /** @spec SPEC-401 Nr. 4 a) (3), (5) Z8 Beide offenen Eingänge der Bedingung zählen. */
    @Test
    fun `auch der zweite offene Eingang der Bedingung zaehlt`() = mixedInputs(true)

    /** @spec SPEC-401 Nr. 4 a) (5) Z8 Der neueste Träger gehört nur zur zweiten Bedingung auf O. */
    @Test
    fun `die nur auf O gelesene Regel nennt den neuesten Urheber ohne eigenen Eintrag`() {
        val author = actor("p4", UUID(0, 4))
        rejected += author.principalId
        readBy = { step, version -> if (step == "zweite" && version == 1L) causes(author) else null }
        conditions = mapOf("zweite" to Expr.Call("eq", listOf(Expr.Attr("marke"), Expr.Attr("label"))))
        val id = startOpen(branch("frage", "zweite", "behalten"), rule("zweite"),
            branch("zweite", "entzug", "behalten", "wahl"), end, keep)
        assertTrue(entries(id).none { it.attributeId == "marke" || author in it.causes.actors })
        assertFailed(id)
        assertEquals(listOf("zweite@1"), trace.filter { it.startsWith("zweite@") })
        assertTrue(author in contexts.single().causes.actors)
        assertEquals("OWN_ADVANTAGE_REJECTED", appended.single { it.action == "ROLE_ASSIGNMENT_CHANGE" }.reasonCode)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z16 b) Jede Kantenmenge gelangt einmal vom Graphen in die Suche. */
    @Test
    fun `spaetere Verzweigungen vervielfachen die Zusammenlaeufe vor dem Befehl nicht`() {
        val chain = (1..6).flatMap { i ->
            val to = if (i == 6) "entzug" else "test${i + 1}"
            listOf(rule("test$i"), branch("test$i", "links$i", "rechts$i", "wahl$i"),
                rule("links$i", to), rule("rechts$i", to))
        }
        val later = (1..6).map { i ->
            val to = if (i == 6) "halt" else "danach${i + 1}"
            branch("test$i", to, "halt", "danach$i")
        }
        steps = process(*chain.toTypedArray(), end.replace("halt", "danach1"), *later.toTypedArray())
        val id = first("label" to "0")
        val subject = CandidateSubject(latest(), 1, evaluatedAttributes = emptySet())
        val recorded = RecordedCauses.none(instance(id).causes)
        val routes = OpenRevocations(definition, instance(id), subject, emptyList(), recorded)
        val prefix = definition.steps.takeWhile { it.stepId != "entzug" }
        var scans = 0
        prefix.forEachIndexed { index, step ->
            val targets = if (step is Step.Branch) setOf(step.then, step.otherwise)
            else setOf(next(step) ?: definition.steps[index + 1].stepId)
            val counted = object : Set<String> by targets {
                override fun iterator(): Iterator<String> {
                    scans++
                    return targets.iterator()
                }
            }
            routes.extend(step, counted)
        }
        assertEquals(prefix.size, scans)
    }

    private fun afterJoins(effect: String?) {
        val chain = (1..6).flatMap { i ->
            val to = if (i < 6) "test${i + 1}" else if (effect == null) "zweite" else "wirkung"
            listOf(rule("test$i"), branch("test$i", "links$i", "rechts$i", "wahl$i"),
                rule("links$i", to), rule("rechts$i", to))
        }
        val tail = if (effect != null) listOf(effect, rule("zweite"), branch("zweite", "entzug", "behalten"))
        else listOf(rule("zweite"), branch("zweite", "nochmal", "behalten"),
            branch("zweite", "halt", "entzug", "nochmal"))
        steps = process(*(chain + tail).toTypedArray(), end, keep)
        conditions = ((1..6).map { "test$it" } + "zweite").associateWith { equal("label", "3") }
        val id = first("label" to "0", "marke" to "0")
        selection(id, "behalten", if (effect == null) "zweite" else "wirkung")
    }

    private class Selection(val commands: Set<String>, val paths: List<List<String>>, val results: Set<String>)

    private fun selection(id: UUID, due: String, observed: String? = null): Selection {
        val current = instance(id).copy(currentStep = due)
        val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
        val locked = CandidateSubject(latest(), 1, evaluatedAttributes = emptySet())
        val history = ProcessVersionHistory(versions, latest(), latest(), id, emptySet()) { emptySet() }
        val selector = ProcessStandwahl({ _, _, _, _ -> latest() }, provenanceStore, candidates, commandLedger) {
            _, _, _ -> null
        }
        val n = CheckedProcessCandidate.locked(tx, current, due,
            selector.candidate(tx, current, definition, Candidate.N, locked, 1), history)
        val values = object : Map<String, ObjectValue> by latest().properties {
            override fun get(key: String) = if (key == "label") throw OpenRead(key) else latest().properties[key]
        }
        val o = locked.copy(instance = latest().copy(properties = values))
        val steps = ObservedSteps(definition.steps, observed)
        val counted = definition.copy(steps = steps)
        val routes = OpenRoutes(counted, current, n.path, o, setOf("label"), emptyMap(),
            RecordedCauses(current.originalState.orEmpty(), current.causes) { it }) { step, results ->
            evaluateCandidateWithCauses(candidates, tx, definition, current, step, o, results)
        }
        routes.search()
        steps.inspections = 0
        val chosen = routes.possibleRevocations(n).toList()
        if (observed == "zweite") assertTrue(chosen.isEmpty())
        if (observed == "wirkung") assertEquals(n.path.dropLast(1) + "entzug", chosen.single().path)
        assertTrue(steps.inspections <= 1, "$observed bei der Auswahl ${steps.inspections}-mal aufgesucht")
        return Selection(routes.commands.keys, chosen.map { it.path }, routes.results.keys)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Z16 b) Nach den Zusammenläufen ist die Schreibung auf dem letzten Weg bestätigt. */
    @Test
    fun `die Auswahl nach den Zusammenlaeufen besucht die Schreibung hoechstens einmal`() =
        afterJoins(update("wirkung", "marke" to lit("0")))

    /** @spec SPEC-401 Nr. 4 a) (5) Z16 b) Nach den Zusammenläufen ist die Meldung auf dem letzten Weg bestätigt. */
    @Test
    fun `die Auswahl nach den Zusammenlaeufen besucht die Meldung hoechstens einmal`() =
        afterJoins(emit.replace("melden", "wirkung").replace("entzug", "zweite"))

    /** @spec SPEC-401 Nr. 4 a) (5) Z16 b) Dem Zusammenlauf folgt eine widersprüchliche Verzweigung. */
    @Test
    fun `die Auswahl prueft den Widerspruch hinter den Zusammenlaeufen hoechstens einmal`() = afterJoins(null)

    /** @spec SPEC-401 Nr. 4 a) (5), e) Z17 Die zutreffende Regel führt allein auf dem anderen Weg zur Vergabe. */
    @Test
    fun `der Entzug folgt otherwise auch bei zutreffender Regel im getrennten Zweig`() {
        conditions = mapOf("frage" to equal("label", "6"))
        val id = startOpen(branch("frage", "zusatz", "wahl"), rule("zusatz", "behalten"),
            branch("zusatz", "halt", "entzug", "wahl"), end, keep, count = 2)
        steps(id)
        val child = assertChosen(id)
        assertEquals(listOf("frage"), instance(id).results.map { it.stepId })
        assertEnded(id, child)
    }

    private fun compare(firstExtra: Boolean, onward: String, on: String, extra: Boolean, revokeIf: Boolean) {
        val initial = if (firstExtra) branch("frage", "zusatz", "wahl") else branch("frage", "wahl", "zusatz")
        val last = if (revokeIf) branch(on, "entzug", "behalten", "wahl") else branch(on, "behalten", "entzug", "wahl")
        steps = process(rule("frage"), initial, rule("zusatz", onward), last, end, keep)
        conditions = mapOf("frage" to equal("label", "3"), "zusatz" to equal("marke", if (extra) "0" else "1"))
        val id = first("label" to "0", "marke" to "0")
        val paths = listOf(definition.direct(true, extra), definition.direct(false, extra))
        val expected = paths.filter { it.last() == "entzug" }.take(1)
        val due = paths.last().last()
        val observed = selection(id, due)
        val context = "$initial / $on / $onward / $extra / $last"
        assertEquals(expected, observed.paths, context)
        assertEquals(paths.map { it.last() }.toSet(), observed.commands, context)
        assertEquals(paths.any { it.last() == due && "zusatz" in it }, "zusatz" in observed.results, context)
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (5) Z17 Befehle und erster Entzugsweg mit und ohne Zusammenlauf
     * @spec SPEC-462 Nr. 3 Z17 Bezugsregel auf keinem, einem oder beiden Wegen zur Verzweigung
     */
    @Test
    fun `die Suche stimmt fuer getrennte und zusammenlaufende Wege mit der direkten Ausfuehrung ueberein`() {
        val answers = listOf(true, false)
        for (firstExtra in answers) for (onward in listOf("behalten", "wahl")) {
            for (on in listOf("zusatz", "frage")) for (extra in answers) for (revokeIf in answers.reversed()) {
                ProcessRevocationTest().compare(firstExtra, onward, on, extra, revokeIf)
            }
        }
    }
}

private const val END = "END_ASSIGNMENT"
private const val DELETE = "DELETE_RELATION"

/** Schrittdefinitionen, Handler-Vorgaben und gemeinsame Prüfungen für den Entzug im Zweifel. */
internal abstract class ProcessRevocationFixture : OriginalStateFixture() {
    protected fun uuid(value: UUID) = """{"op":"literal","type":"UUID","value":"$value"}"""

    protected val identity = uuid(subject)
    protected val copy = update("kopieren", "label" to call("max", attr("zahl", "einheit"), attr("quelle")))
    protected val keep = assign("behalten", identity, uuid(otherRole), next = "halt")
    protected val end = assign("entzug", identity, uuid(role), END, "halt")
    protected val relation = """{"stepId":"loesen","type":"APPLY_COMMAND","commandType":"DELETE_RELATION",
        "next":"halt","fields":{"relationTypeId":${lit("gruppe")},"sourceId":$identity,"targetId":${uuid(OTHER)}}}"""
    protected val emit = """{"stepId":"melden","type":"EMIT_EVENT","eventType":"Gemeldet.v1","next":"entzug"}"""
    protected val missing = mutableSetOf<String>()
    protected val rejected = mutableSetOf<String>()
    protected var denyGrant = false
    override fun relationCommands() = true
    override fun advances(type: String) = type == DELETE || (denyGrant && type == "ASSIGN_ROLE")

    override fun rejection(type: String, context: ProcessCommandContext, identity: UUID): CommandRejected? {
        if (type != END && type != DELETE) {
            if (denyGrant && type == "ASSIGN_ROLE") return CommandRejected("OWN_ADVANTAGE_REJECTED")
            return super.rejection(type, context, identity)
        }
        if (context.causes.actors.none { it.principalId in rejected }) return null
        return CommandRejected("OWN_ADVANTAGE_REJECTED", AuditEventDraft(
            tenant, UUID.randomUUID(), ProcessCommandStep.PROCESS_ACTOR, "ROLE_ASSIGNMENT_CHANGE",
            ObjectRef("OBJECT", "identity", identity.toString(), null), now, context.correlationId,
            "REJECTED", "OWN_ADVANTAGE_REJECTED", "p", "1", evaluations = context.evaluations,
        ))
    }

    override fun outcomeOf(fields: Map<String, ObjectValue>): CommandResult.Outcome =
        if (contexts.last().stepId in missing) CommandResult.Outcome.NO_EFFECT else super.outcomeOf(fields)

    protected fun startOpen(
        vararg route: String, changedBy: ActorRecord = p2, count: Int = 1, initial: String = "0",
    ): UUID {
        val unit = other(UUID(0, 7), 1, "zahl" to "1")
        reached = mapOf("einheit" to { listOf(unit) })
        steps = process(copy, rule("frage"), *route)
        conditions = mapOf("frage" to equal("label", "3")) + conditions
        val id = first("label" to "0", "quelle" to "3", "marke" to initial)
        version(2, mapOf("label" to "0", "quelle" to "5", "marke" to initial), p3)
        steps(id)
        assertTrue(entries(id).single().value is OriginalValue.Inputs)
        related.clear()
        reached = mapOf("einheit" to { emptyList() })
        version(4, mapOf("label" to "6", "quelle" to "5", "marke" to initial), changedBy)
        steps(id, count)
        applied.clear()
        commands.clear()
        appended.clear()
        contexts.clear()
        trace.clear()
        rightsAdvances = 0
        return id
    }

    protected fun assertFailed(id: UUID) {
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(ProcessKernel.FAILED, instance(id).status)
        assertTrue(applied.isEmpty())
        assertTrue(commands.isEmpty())
        assertEquals(0, rightsAdvances)
        val audit = selections().single()
        assertEquals("REJECTED", audit.outcome)
        assertEquals("EVALUATION_ERROR", audit.reasonCode)
        assertEquals(Reason.PROVENANCE_MISSING, audit.processSelection?.basisReason)
        assertNull(audit.processSelection?.candidate)
    }

    protected fun assertChosen(id: UUID, branchId: String = "weg"): UUID {
        val child = followUps(id).single()
        assertEquals(ProcessInstance.FollowUpOf(id, "behalten"), child.followUpOf)
        assertEquals(4L, child.triggerObjectVersion)
        assertEquals(executedSelection(id, Candidate.O, Reason.REVOKED_IN_DOUBT, 4,
            child.instanceId, "behalten", branchId), observed())
        assertTrue(applied.isEmpty())
        assertTrue(commands.isEmpty())
        assertEquals(0, rightsAdvances)
        return child.instanceId
    }

    protected fun assertEnded(id: UUID, child: UUID, step: String = "entzug") {
        assertEquals(step, instance(id).currentStep)
        steps(id)
        assertEquals(1, rightsAdvances)
        assertEquals(step, contexts.last().stepId)
        assertEquals("$id:$step:1", commands.keys.single().commandId)
        assertEquals(child, followUps(id).single().instanceId)
        assertEquals(executedSelection(id, Candidate.O, Reason.REVOKED_IN_DOUBT, 4, step = step), observed().drop(1))
        assertEquals(1, applied.size)
        if (step == "entzug") assertEquals(TypedValue.Text("$role"), applied.single()["roleId"])
        else assertEquals(TypedValue.Text("$OTHER"), applied.single()["targetId"])
    }
}

/** Die direkte Ausführung kennt nur die Regeln des gerade gelaufenen Weges. */
private fun ProcessDefinition.direct(answer: Boolean, extra: Boolean): List<String> {
    val path = mutableListOf<String>()
    val matched = mutableMapOf<String, Boolean>()
    var step = steps.first()
    while (true) {
        if (step is Step.Branch) {
            step = this.step(if (matched[step.on] == true) step.then else step.otherwise)
            continue
        }
        path += step.stepId
        if (step is Step.ApplyCommand) return path
        check(step is Step.EvaluateRule)
        matched[step.stepId] = if (step.stepId == "frage") answer else extra
        step = this.step(next(step) ?: following(step))
    }
}

/** Die Schrittliste zählt ausschließlich Zugriffe auf den beobachteten Eintrag. */
private class ObservedSteps(
    private val source: List<Step>, private val observed: String?,
) : AbstractList<Step>() {
    var inspections = 0
    override val size get() = source.size
    override fun get(index: Int) = source[index].also { if (it.stepId == observed) inspections++ }
}
