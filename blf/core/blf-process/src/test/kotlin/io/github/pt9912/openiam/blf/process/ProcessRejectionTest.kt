package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditProcessSelection.Reason
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable

/**
 * Der Handler meldet Abweisungen bei der Vorbereitung. Die Anwendung hält die Befehlsfelder fest.
 * @spec SPEC-401 Nr. 4 k)
 */
class ProcessRejectionTest : OriginalStateFixture() {
    private val source = "quelle"
    private val write = update("kopie", "ziel" to attr(source))
    private val revoke = assign("entzug", lit("$subject"), lit("$role"), "END_ASSIGNMENT")
    private val assignment = assign("vergabe", lit("$subject"), attr(source))
    private val collision = ErrorCode.UNIQUENESS_VIOLATED.name
    private val advantage = ErrorCode.OWN_ADVANTAGE_REJECTED.name

    override fun rejection(type: String, context: ProcessCommandContext, identity: UUID) = null

    override fun relationCommands() = true

    private fun command(vararg commands: String) {
        steps = commands.joinToString(",", "[", "]")
    }

    private fun reject(code: String, context: ProcessCommandContext) = CommandRejected(code, AuditEventDraft(
        tenant, UUID.randomUUID(), Actor("system", "process"), "OBJECT_UPDATE",
        ObjectRef("OBJECT", "identity", "$subject", 2), now, context.correlationId, "REJECTED", code,
    ))

    private fun ensureSkipped(id: UUID, code: String?) {
        val selection = checkNotNull(selections().last().processSelection)
        assertEquals(Reason.REJECTED_FALLBACK, selection.basisReason)
        assertEquals(ProcessDecisionBasis.Candidate.O, selection.candidate)
        assertEquals(code, selection.rejectedCode)
        assertTrue(selection.omitted)
        assertEquals(0L, instance(id).stepAttempts)
        assertTrue(applied.isEmpty())
    }

    private fun finish(id: UUID) {
        steps(id)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertEquals(0L, instance(id).stepAttempts)
        assertEquals(listOf(TypedValue.Text("$role")), applied.mapNotNull { it["roleId"] })
    }

    private fun <T> each(cases: List<T>, run: ProcessRejectionTest.(T) -> Unit) =
        assertAll(cases.map { input -> Executable { ProcessRejectionTest().run(input) } })

    /**
     * R1, R2, R5b, R7 und R16b. Das Ziel nennt nach dem Auslassen noch den von Hand gesetzten Wert.
     * Die Vorbereitung weist beide Kandidaten ab. Nur die von N ist erforderlich.
     * @spec SPEC-124 originalState
     * @spec SPEC-123 Auswahl eines Prozessschritts
     */
    @Test
    fun `die Vorbereitung des gesperrten Werts scheitert und das Ziel bleibt erhalten`() {
        val codes = listOf(collision, "SCHEMA_VALIDATION_FAILED", "ATTRIBUTE_SOURCE_MANAGED", "VALIDATION_RULE_REJECTED")
        each(codes.flatMap { code -> listOf(code to false, code to true) }) { (code, mask) ->
            if (mask) masked += "ziel"
            command(write, revoke)
            val id = first(source to "frei", "ziel" to "alt")
            version(2, mapOf(source to "belegt", "ziel" to "alt"), p3)
            version(3, mapOf(source to "belegt", "ziel" to "hand"), p1)
            rejectFields = { ctx, _ -> if (ctx.stepId == "kopie") reject(code, ctx) else null }
            steps(id)
            ensureSkipped(id, code)
            assertEquals(1, contexts.size)
            assertTrue(appended.none { it.outcome == "REJECTED" })
            assertEquals(TypedValue.Text("hand"), latest().properties["ziel"])
            assertEquals(3L, latest().version)
            val entry = entries(id).single()
            assertTrue(entry.omitted)
            assertEquals(causes(p3), entry.adoptedCauses)
            finish(id)
        }
    }

    /** R4 und R16c. Die fehlende Eingabe verhindert jede Vorbereitung der Kopie. */
    @Test
    fun `die entfernte Angabe hinterlässt die fremde Herkunft am ausgelassenen Feld`() {
        command(write, revoke)
        val id = first(source to "frei")
        version(2, emptyMap(), p3)
        steps(id)
        ensureSkipped(id, "EVALUATION_ERROR")
        assertTrue(contexts.isEmpty())
        assertEquals(causes(p3), entries(id).single().adoptedCauses)
        finish(id)
    }

    /** p2 ist die betroffene Person. Bei einer Änderung durch p3 wird der Wert von N vorbereitet. */
    private fun expectField(value: String) {
        rejectFields = { ctx, fields ->
            if (ctx.stepId == "kopie") assertEquals(TypedValue.Text(value), fields["properties.ziel"])
            null
        }
    }

    /** R5a und R6. Weder der gleiche Wert noch eine fehlende Entziehung lösen die Fortsetzung aus. */
    @Test
    fun `gleiche Kandidaten oder fehlender Entzug bleiben beim gescheiterten Versuch`() = each(listOf(null, p2, p3)) { by ->
        if (by == null) command(write, revoke) else command(write)
        val id = first(source to "wert")
        if (by != null) version(2, mapOf(source to "neu"), by)
        expectField(if (by == p3) "neu" else "wert")
        prepareFailure = CommandRejected(collision)
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(1L, instance(id).stepAttempts)
        repeat(ProcessKernel.MAX_ATTEMPTS - 1) { index ->
            store(id, "next_run_at" to RecordValue.DateTime(now))
            val last = index == ProcessKernel.MAX_ATTEMPTS - 2
            assertEquals(if (last) StepOutcome.FAILED else StepOutcome.RETRY, stepAssign(id))
        }
        assertEquals(ProcessKernel.FAILED, instance(id).status)
        assertTrue(applied.isEmpty() && selections().isEmpty())
    }

    /** R6. Die eigene Versetzung ohne folgenden Entzug endet schon nach der ersten Abweisung. */
    @Test
    fun `ohne Entzug bleibt die Abweisung des eigenen Vorteils endgültig`() {
        command(assignment)
        val id = first(source to "$otherRole", by = p2)
        rejectFields = { ctx, _ -> reject(advantage, ctx) }
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(listOf(advantage), appended.mapNotNull { it.reasonCode })
        assertTrue(applied.isEmpty() && selections().isEmpty())
    }

    /** R9, R13. Die zulässige Änderung eines Dritten wirkt und löst keine zusätzliche Folgeinstanz aus. */
    @Test
    fun `die von einem Dritten geänderte Rolle wird genau einmal vergeben`() {
        command(assignment, revoke)
        val id = first(source to "$role")
        version(2, mapOf(source to "$otherRole"), p3)
        val later = start(2, p3, correlation = "eigener-ausloeser")
        steps(id, 2)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertEquals(listOf(TypedValue.Text("$otherRole"), TypedValue.Text("$role")), applied.map { it["roleId"] })
        assertTrue(followUps(id).isEmpty())
        assertEquals("vergabe", instance(later).currentStep)
    }

    /** R9, R9a und R13. Die Abweisung von O gilt auch bei gleichen Kandidaten und schon früher gesetzter Angabe. */
    @Test
    fun `der abgewiesene eigene Vorteil beendet die alte Rolle und auditiert die Abweisung`() {
        each(listOf("früher", "gleich", "neu")) { change ->
            command(assignment, revoke)
            readBy = { step, _ -> if (step == "vergabe") causes(p2) else null }
            val id = first(source to "$otherRole")
            if (change != "früher") {
                val value = if (change == "gleich") "$otherRole" else UUID(0, 9).toString()
                version(2, mapOf(source to value), p2)
            }
            rejectFields = { ctx, _ -> if (ctx.stepId == "vergabe" && p2 in ctx.causes.actors) reject(advantage, ctx) else null }
            steps(id)
            ensureSkipped(id, advantage)
            assertEquals(listOf(advantage), appended.filter { it.outcome == "REJECTED" }.map { it.reasonCode })
            assertEquals(if (change == "neu") 1 else 0, followUps(id).size)
            finish(id)
        }
    }

    /** R10. Ausfälle zählen keinen Versuch, alle übrigen Fehler behalten ihre Zählung. */
    @Test
    fun `Ausfälle und ausgenommene Abweisungen lassen den Schritt offen oder scheitern endgültig`() {
        val deferred = listOf("POLICY_UNAVAILABLE", "POLICY_LIMIT_EXCEEDED", "PSEUDONYMIZATION_UNAVAILABLE")
        val codes = deferred + listOf("CAUSES_MISSING", "PORT_NOT_CONFIGURED", "OBJECT_VERSION_CONFLICT")
        each(codes.flatMap { listOf(it to p2, it to p3) }) { (code, by) ->
            command(write, revoke)
            val id = first(source to "alt")
            version(2, mapOf(source to "neu"), by)
            expectField(if (by == p3) "neu" else "alt")
            prepareFailure = CommandRejected(code)
            val terminal = code == "CAUSES_MISSING"
            assertEquals(if (terminal) StepOutcome.FAILED else StepOutcome.RETRY, stepAssign(id), code)
            if (!terminal) assertEquals(if (code in deferred) 0L else 1L, instance(id).stepAttempts, code)
            assertTrue(applied.isEmpty() && selections().isEmpty(), code)
        }
    }

    /** R12. Die Anwendung meldet die Kollision zunächst beim Schreiben und erst beim nächsten Durchlauf vorher. */
    @Test
    fun `erst eine Abweisung der Vorbereitung löst das Auslassen aus`() = each(listOf(p2, p3)) { by ->
        command(write, revoke)
        val id = first(source to "frei")
        version(2, mapOf(source to "belegt"), by)
        expectField(if (by == p3) "belegt" else "frei")
        applyFailure = CommandRejected(collision)
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(1L, instance(id).stepAttempts)
        assertTrue(commands.isEmpty() && entries(id).isEmpty() && applied.isEmpty() && selections().isEmpty())
        store(id, "next_run_at" to RecordValue.DateTime(now))
        applyFailure = null
        rejectFields = { ctx, _ -> if (ctx.stepId == "kopie") reject(collision, ctx) else null }
        steps(id)
        ensureSkipped(id, collision)
        finish(id)
    }

    /** R8 und Z5. Nur N scheitert. Ein fremdes Ziel hat keine Einträge im auslösenden Objekt. */
    @Test
    fun `ein ausgelassener Befehl erzeugt weder Zuweisung noch Objekt oder Beziehung`() {
        val create = """{"stepId":"anlegen","type":"APPLY_COMMAND","commandType":"CREATE_OBJECT","fields":{
            "typeId":${lit("identity")},"properties":{"merkmal":${attr(source)}}}}"""
        each(listOf(assignment, relation("CREATE_RELATION"), create,
            update("anderes", "ziel" to attr(source), at = lit("$OTHER")))) { json ->
            command(json, revoke)
            val id = first(source to "$otherRole")
            val missing = UUID(0, 100).toString()
            version(2, mapOf(source to missing), p3)
            rejectFields = { ctx, fields ->
                if (TypedValue.Text(missing) in fields.values) reject("OBJECT_NOT_FOUND", ctx) else null
            }
            steps(id)
            ensureSkipped(id, "OBJECT_NOT_FOUND")
            assertEquals(1, contexts.size)
            assertTrue(entries(id).isEmpty())
            finish(id)
        }
    }

    /** R16a. Der frühere Urheber steht im gelesenen Stand, eine spätere Änderung liegt nicht vor. */
    @Test
    fun `bei gleichem Wert hat der Eintrag keine übernommenen Urheber`() {
        command(write, revoke)
        readBy = { step, _ -> if (step == "kopie") causes(p2) else null }
        val id = first(source to "alt")
        rejectFields = { ctx, _ -> if (p2 in ctx.causes.actors) reject(advantage, ctx) else null }
        steps(id)
        ensureSkipped(id, advantage)
        assertTrue(entries(id).single().omitted)
        assertEquals(null, entries(id).single().adoptedCauses)
        finish(id)
    }

    /** Z5. Eine Änderung der Beziehung hat keinen Kandidaten O. Der Befehl folgt dem gewöhnlichen Fehlerpfad. */
    @Test
    fun `eine geänderte Beziehung setzt nach einer Abweisung nicht fort`() {
        trigger = """{"eventType":"RelationChanged.v2"}"""
        command(assign("vergabe", lit("$subject"), lit("$otherRole")), revoke)
        val event = Events.entry("RelationChanged.v2", UUID.randomUUID(), mapOf(
            "relationTypeId" to "gruppe", "change" to "CREATED", "sourceId" to "$subject", "targetId" to "$role",
        ), "gruppe", now)
        version(1, emptyMap(), p1)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        val id = UUID.fromString(rows.keys.single())
        rejectFields = { ctx, _ -> reject(collision, ctx) }
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(1L, instance(id).stepAttempts)
        assertTrue(prepared.isEmpty() && applied.isEmpty() && executed.isEmpty() && selections().isEmpty())
    }

    /** Z5. Der Entzug dahinter ersetzt die fehlende Ereignisversion nicht. */
    @Test
    fun `eine fehlende Ereignisgrundlage sperrt auch bei ausstehendem Entzug die Fortsetzung`() {
        command(write, revoke)
        val id = first(source to "frei")
        dropEventVersion(id)
        version(2, mapOf(source to "belegt"), p3)
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(Reason.PROVENANCE_MISSING, selections().single().processSelection!!.basisReason)
        assertTrue(prepared.isEmpty() && applied.isEmpty() && executed.isEmpty())
    }

    /** Z5. Die frühere Feldform trägt keine Liste und lässt den abgewiesenen Befehl dennoch aus. */
    @Test
    fun `ohne Liste entfällt allein der Eintrag`() {
        val grant = assign("lesen", lit("$otherRole"), attr("ziel"))
        command(write, grant, revoke)
        val id = first(source to "alt", "ziel" to "$role")
        store(id, "original_state" to null)
        version(2, mapOf(source to "neu", "ziel" to "$otherRole"), p3)
        rejectFields = { ctx, _ -> if (ctx.stepId == "kopie") reject(collision, ctx) else null }
        steps(id)
        ensureSkipped(id, collision)
        assertEquals(null, instance(id).originalState)
        steps(id)
        assertEquals(TypedValue.Text("$otherRole"), applied.single()["roleId"])
        assertEquals(Reason.FOREIGN_CHANGE, selections().last().processSelection?.basisReason)
        steps(id)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertEquals(0L, instance(id).stepAttempts)
        assertEquals(TypedValue.Text("$role"), applied.last()["roleId"])
    }

    /** Z1. Beide noch unentschiedenen Ziele zählen, ebenso der Weg hinter Warten und Meldung. */
    @Test
    fun `die Suche erfasst einen späteren Entzug auch hinter der nächsten Wirkung`() {
        val timer = """{"stepId":"pause","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
        val emit = """{"stepId":"meldung","type":"EMIT_EVENT","eventType":"Gemeldet.v1"}"""
        val questions = listOf("entzug" to "END", "END" to "entzug").map { (yes, no) ->
            listOf(rule("frage"), branch("frage", yes, no))
        }
        each(questions + listOf(listOf(timer), listOf(emit))) { between ->
            command(write, *between.toTypedArray(), revoke)
            val id = first(source to "alt")
            version(2, mapOf(source to "neu"), p3)
            prepareFailure = CommandRejected(collision)
            steps(id)
            ensureSkipped(id, collision)
        }
    }

    /** Z1. Selbst ein einschränkendes Feld ist kein Entzug einer Rolle oder Beziehung. */
    @Test
    fun `ein nachfolgendes UPDATE_OBJECT genügt nicht als Entzug`() {
        command(write, update("sperre", "zustand" to lit("gesperrt")))
        val id = first(source to "frei")
        version(2, mapOf(source to "belegt"), p3)
        prepareFailure = CommandRejected(collision)
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(1L, instance(id).stepAttempts)
        assertTrue(applied.isEmpty() && selections().isEmpty())
    }

    /** Z2. Eine Policy ohne Antwort bei der Vorbereitung des Entzugs verschiebt den ganzen Versuch. */
    @Test
    fun `der Ausfall bei der Vorbereitung auf O zählt keinen Versuch`() {
        command(relation("DELETE_RELATION"))
        val id = first(source to "$otherRole")
        version(2, mapOf(source to "$role"), p3)
        rejectFields = { ctx, fields ->
            reject(if (fields["targetId"] == TypedValue.Text("$role")) "RELATION_INVALID" else "POLICY_UNAVAILABLE", ctx)
        }
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(0L, instance(id).stepAttempts)
        assertEquals(1L, instance(id).stepDeferrals)
        assertTrue(applied.isEmpty() && selections().isEmpty())
    }

    /** R15d. O braucht die gelöschte Pfadposition, der gesperrte Stand würde zur Zuweisung führen. */
    @Test
    fun `ein gelöschtes Pfadziel des ausgelassenen Felds sperrt die Vergabe`() {
        val unit = other(OTHER, 1, "name" to "a")
        reached = mapOf("einheit" to { listOf(unit) })
        val copy = update("kopie", "ziel" to call("concat", attr(source), attr("name", "einheit")))
        command(copy, rule("frage"), branch("frage", "vergabe", "END"), assignment, revoke)
        conditions = mapOf("frage" to equal("ziel", "alt"))
        ruleCondition = call("eq", attr("ziel"), lit("alt"))
        val id = first(source to "$role", "ziel" to "alt")
        version(2, mapOf(source to "$otherRole", "ziel" to "alt"), p3)
        rejectFields = { ctx, _ -> if (ctx.stepId == "kopie") reject(collision, ctx) else null }
        steps(id)
        ensureSkipped(id, collision)
        related.clear()
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(Reason.PROVENANCE_MISSING, selections().last().processSelection!!.basisReason)
        assertTrue(applied.isEmpty())
    }

    private fun relation(command: String = "REPLACE_RELATION"): String {
        val previous = if (command == "REPLACE_RELATION") """, "previousTargetId":${lit("${UUID(0, 76)}")}""" else ""
        return """{"stepId":"wechsel","type":"APPLY_COMMAND","commandType":"$command","fields":{
            "relationTypeId":${lit("gruppe")},"sourceId":${lit("$role")},"targetId":${attr(source)}$previous}}"""
    }

    /** R3. Der Handler prüft O mit beiden Urhebermengen und meldet das Bestehen der bisherigen Beziehung. */
    @Test
    fun `die Ersetzung auf O verlangt die bisherige Beziehung`() {
        each(listOf("OBJECT_NOT_FOUND", "RELATION_INVALID").flatMap { listOf(it to true, it to false) }) { (code, exists) ->
            command(relation(), revoke)
            val id = first(source to "$otherRole")
            val missing = TypedValue.Text(UUID(0, 100).toString())
            version(2, mapOf(source to missing.value), p2)
            previousRelation = exists
            rejectFields = { ctx, fields -> if (fields["targetId"] == missing) reject(code, ctx) else null }
            steps(id)
            assertEquals(causes(p1, p2), contexts.last().causes)
            assertEquals(if (exists) listOf(TypedValue.Text("$otherRole")) else emptyList(),
                applied.mapNotNull { it["targetId"] })
            val choice = selections().single().processSelection!!
            assertEquals(Reason.REJECTED_FALLBACK, choice.basisReason)
            assertEquals(!exists, choice.omitted)
            assertEquals(code, choice.rejectedCode)
            finish(id)
        }
    }

    /** R3 und R9b. Vor dem späteren Entzug bleibt die Ersetzung aus. Nur der eigene Vorteil erhält ein Ereignis. */
    @Test
    fun `die auf beiden Ständen abgewiesene Ersetzung lässt den späteren Entzug zu`() =
        each(listOf(advantage, "OBJECT_NOT_FOUND")) { code ->
            command(relation(), revoke)
            val id = first(source to "$otherRole")
            version(2, mapOf(source to UUID(0, 99).toString()), p2)
            previousRelation = true
            rejectFields = { ctx, fields ->
                when (fields["targetId"]) {
                    null -> null
                    TypedValue.Text("$otherRole") -> reject(code, ctx)
                    else -> reject("RELATION_INVALID", ctx)
                }
            }
            steps(id)
            ensureSkipped(id, "RELATION_INVALID")
            assertEquals(2, contexts.size)
            assertEquals(causes(p1, p2), contexts.last().causes)
            val rejected = appended.filter { it.outcome == "REJECTED" }.map { it.reasonCode }
            assertEquals(if (code == advantage) listOf(advantage) else emptyList(), rejected)
            finish(id)
        }

    /**
     * R3 und R9b. Ein Fehler ohne CommandRejected bei der Ersetzung von O lässt sie nicht aus.
     * @spec SPEC-401 Nr. 4 k) (2), (6)
     */
    @Test
    fun `ein Auswertungsfehler der Ersetzung auf O zählt trotz eines späteren Entzugs`() {
        command(relation(), revoke)
        val id = first(source to "$otherRole")
        version(2, mapOf(source to UUID(0, 99).toString()), p2)
        previousRelation = true
        rejectFields = { ctx, fields ->
            if (fields["targetId"] == TypedValue.Text("$otherRole")) throw BlfException(ErrorCode.EVALUATION_ERROR)
            reject("RELATION_INVALID", ctx)
        }
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(1L, instance(id).stepAttempts)
        assertEquals(2, contexts.size)
        assertTrue(applied.isEmpty() && selections().isEmpty())
        assertEquals(listOf("RELATION_INVALID"), appended.mapNotNull { it.reasonCode })
    }

    /** R9b und Z2. Die eigene Begünstigung auf O erfasst das Audit zusätzlich, der Fehler von N zählt. */
    @Test
    fun `der letzte Entzug behält bei einem zweiten Fehler den ersten Fehler und zählt einen Versuch`() {
        each(listOf("REPLACE_RELATION", "DELETE_RELATION", "END_ASSIGNMENT")) { kind ->
            val end = assign("wechsel", lit("$role"), attr(source), kind)
            command(if (kind == "END_ASSIGNMENT") end else relation(kind))
            val id = first(source to "$otherRole")
            version(2, mapOf(source to UUID(0, 99).toString()), p2)
            rejectFields = { ctx, fields ->
                val target = fields["targetId"] ?: fields["roleId"]
                reject(if (target == TypedValue.Text("$otherRole")) advantage else "RELATION_INVALID", ctx)
            }
            assertEquals(StepOutcome.RETRY, stepAssign(id))
            assertEquals(1L, instance(id).stepAttempts)
            assertEquals(causes(p1, p2), contexts.last().causes)
            assertTrue(applied.isEmpty() && selections().isEmpty())
            assertEquals(setOf("RELATION_INVALID", advantage), appended.mapNotNull { it.reasonCode }.toSet())
        }
    }

    /**
     * Z2. END_ASSIGNMENT und DELETE_RELATION sind auch vor dem nächsten Entzug nicht auslassbar.
     * @spec SPEC-401 Nr. 4 k) (2), (6)
     */
    @Test
    fun `der abgewiesene Entzug vor einem weiteren Entzug zählt einen Versuch`() =
        each(listOf("DELETE_RELATION", "END_ASSIGNMENT")) { kind ->
            val end = assign("wechsel", lit("$role"), attr(source), kind)
            command(if (kind == "END_ASSIGNMENT") end else relation(kind), revoke)
            val id = first(source to "$otherRole")
            version(2, mapOf(source to UUID(0, 99).toString()), p2)
            rejectFields = { ctx, fields ->
                val target = fields["targetId"] ?: fields["roleId"]
                reject(if (target == TypedValue.Text("$otherRole")) advantage else "RELATION_INVALID", ctx)
            }
            assertEquals(StepOutcome.RETRY, stepAssign(id))
            assertEquals(1L, instance(id).stepAttempts)
            assertEquals(2, contexts.size)
            assertTrue(applied.isEmpty() && selections().isEmpty())
            assertEquals(setOf("RELATION_INVALID", advantage), appended.mapNotNull { it.reasonCode }.toSet())
        }

    /**
     * Z4 und Z7. N fehlt eine ausgelassene Pflichtangabe. O ist auswertbar, wird aber abgewiesen.
     * @spec SPEC-401 Nr. 4 k) (5), (6)
     * @spec SPEC-123 Auswahl beim Weiterlaufen und zusätzliche Abweisung
     */
    @Test
    fun `bei ausgelassener Angabe zählt der Fehler von N und die Ablehnung von O steht daneben`() {
        command(write, assign("nehmen", lit("$subject"), attr("ziel"), "END_ASSIGNMENT"))
        val id = first(source to "$otherRole")
        version(2, mapOf(source to "$role"), p3)
        rejectFields = { ctx, _ -> reject(if (ctx.stepId == "kopie") collision else advantage, ctx) }
        steps(id)
        ensureSkipped(id, collision)
        val before = appended.size
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(1L, instance(id).stepAttempts)
        assertEquals("nehmen", instance(id).currentStep)
        assertTrue(applied.isEmpty())
        assertEquals(1, selections().size)
        val failed = appended.drop(before)
        assertEquals(listOf(advantage), failed.filter { it.outcome == "REJECTED" }.map { it.reasonCode })
        assertEquals(listOf(advantage), failed.mapNotNull { it.reasonCode })
    }

    /** Z3. Allein eine Fremdänderung auf N macht den letzten Entzug zum eigenen Vorteil. */
    @Test
    fun `die fehlende Eingabe auf N behält den Urheber bei der Prüfung von O`() {
        each(listOf("DELETE_RELATION", "REPLACE_RELATION", "END_ASSIGNMENT")) { kind ->
            val end = assign("wechsel", lit("$role"), attr(source), kind)
            command(if (kind == "END_ASSIGNMENT") end else relation(kind))
            val id = first(source to "$otherRole")
            version(2, emptyMap(), p2)
            rejectFields = { ctx, _ -> if (p2 in ctx.causes.actors) reject(advantage, ctx) else null }
            assertEquals(StepOutcome.RETRY, stepAssign(id))
            assertEquals(1L, instance(id).stepAttempts)
            assertEquals(causes(p1, p2), contexts.single().causes)
            assertTrue(applied.isEmpty() && selections().isEmpty())
            assertTrue(appended.any { it.outcome == "REJECTED" && it.reasonCode == advantage })
        }
    }

    /** Z3. Allein der zusätzliche Zweig von N liest den von der begünstigten Person gesetzten Stand. */
    @Test
    fun `nach einem Wegwechsel verhindert der Urheber des anderen Wegs den eigenen Vorteil`() {
        each(listOf("DELETE_RELATION", "REPLACE_RELATION", "END_ASSIGNMENT")) { kind ->
            val end = assign("wechsel", lit("$role"), attr(source), kind)
            command(rule("frage"), branch("frage", "zusatz", "wechsel"), rule("zusatz"),
                branch("zusatz", "wechsel", "END", "mehr"), if (kind == "END_ASSIGNMENT") end else relation(kind))
            val newer = UUID(0, 98).toString()
            conditions = listOf("frage", "zusatz").associateWith { equal(source, newer) }
            ruleCondition = call("eq", attr(source), lit(newer))
            readBy = { step, _ -> if (step == "zusatz") causes(p2) else null }
            val id = first(source to "$otherRole")
            version(2, mapOf(source to newer), p3)
            steps(id, 2)
            rejectFields = { ctx, fields ->
                when {
                    (fields["targetId"] ?: fields["roleId"]) == TypedValue.Text(newer) -> reject("RELATION_INVALID", ctx)
                    p2 in ctx.causes.actors -> reject(advantage, ctx)
                    else -> null
                }
            }
            steps(id)
            assertTrue(instance(id).branchReturns.single().afterRejection)
            assertEquals(StepOutcome.FAILED, stepAssign(id))
            assertTrue(p2 in contexts.last().causes.actors)
            assertTrue(applied.isEmpty())
            assertTrue(appended.any { it.outcome == "REJECTED" && it.reasonCode == advantage })
        }
    }

    /** Z8. Die Abweisung von O nach der Vorteileprüfung von N zählt auch bei einem späteren Entzug. */
    @Test
    fun `die endgültige Abweisung nach Rückgriff auf O liefert den Fehlercode`() = each(listOf(true, false)) { later ->
        if (later) command(write, revoke) else command(write)
        val id = first(source to "frei")
        version(2, mapOf(source to "belegt"), p3)
        val validation = ErrorCode.VALIDATION_RULE_REJECTED.name
        rejectFields = { ctx, fields ->
            when (fields["properties.ziel"]) {
                TypedValue.Text("belegt") -> reject(advantage, ctx)
                TypedValue.Text("frei") -> reject(validation, ctx)
                else -> null
            }
        }
        if (later) {
            steps(id)
            ensureSkipped(id, validation)
            finish(id)
        } else {
            assertEquals(StepOutcome.RETRY, stepAssign(id))
            assertEquals(listOf(validation), appended.mapNotNull { it.reasonCode })
        }
    }

    /** R11 und Z7. Der verlassene Weg bleibt nach dem Wechsel gesperrt. Die Zuweisung dort würde gelingen. */
    @Test
    fun `nach einem Rückwechsel bleibt die Zuweisung bis zum Entzug ausgelassen`() {
        command(rule("frage"), branch("frage", "kopie", "vergabe"),
            update("kopie", "ziel" to attr(source), next = "END"), assignment, revoke)
        conditions = mapOf("frage" to equal(source, "neu"))
        ruleCondition = call("eq", attr(source), lit("neu"))
        val id = first(source to "$otherRole")
        version(2, mapOf(source to "neu"), p3)
        steps(id)
        assertEquals("kopie", instance(id).currentStep)
        rejectFields = { ctx, _ -> if (ctx.stepId == "kopie") reject(collision, ctx) else null }
        steps(id)
        assertEquals("vergabe", instance(id).currentStep)
        assertTrue(instance(id).branchReturns.single().afterRejection)
        val switch = selections().single().processSelection!!
        assertEquals(Reason.REJECTED_FALLBACK, switch.basisReason)
        assertEquals("weg", switch.branchStepId)
        assertEquals(collision, switch.rejectedCode)
        assertEquals(false, switch.omitted)
        steps(id)
        val skipped = selections().last().processSelection!!
        assertEquals(Reason.RETURN_LIMIT, skipped.basisReason)
        assertEquals(null, skipped.rejectedCode)
        assertTrue(skipped.omitted && applied.isEmpty())
        finish(id)
    }

    /** R15 und Z4. O führt zur Zuweisung vor dem Entzug. Eine neue Änderung hebt das Auslassen auf. */
    @Test
    fun `das ausgelassene Feld sperrt die Zuweisung und erhält den Weg zum Entzug`() {
        each(listOf("Entzug", "Ende", "geändert")) { case ->
            val end = case == "Ende"
            val give = assign("dritte", lit("$otherRole"), lit("$otherRole"), next = if (end) "END" else null)
            command(write, rule("frage"), branch("frage", "dritte", if (end) "entzug" else "END"), give, revoke)
            conditions = mapOf("frage" to equal("ziel", "frei"))
            ruleCondition = call("eq", attr("ziel"), lit("frei"))
            val id = first(source to "frei", "ziel" to "alt")
            version(2, mapOf(source to "belegt", "ziel" to "alt"), p3)
            rejectFields = { ctx, _ -> if (ctx.stepId == "kopie") reject(collision, ctx) else null }
            steps(id)
            ensureSkipped(id, collision)
            if (case == "geändert") version(3, mapOf(source to "belegt", "ziel" to "hand"), p2)
            steps(id)
            if (case == "geändert") {
                assertEquals(1, selections().size)
            } else {
                assertEquals("dritte", instance(id).currentStep)
                assertEquals(Reason.REJECTED_FALLBACK, selections().last().processSelection!!.basisReason)
                steps(id)
                ensureSkipped(id, null)
                if (case == "Entzug") finish(id)
            }
            assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        }
    }
}
