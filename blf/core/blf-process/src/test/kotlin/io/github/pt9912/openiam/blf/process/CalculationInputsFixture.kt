package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals

/**
 * Prozesskern nach einem eigenen `UPDATE_OBJECT`, der `angabe` schrieb. Sein Eintrag nennt als Urheber U, die Person
 * des auslösenden Objekts. `berechnet` trägt die Rolle; [answer] stellt, woraus es berechnet ist. [asked] hält die
 * Fragen nach den Eingängen fest.
 */
internal abstract class CalculationInputsFixture : ProcessRevocationFixture() {
    protected val asked = mutableListOf<Set<String>>()

    /** Antwort auf die Frage; die Vorgabe berechnet `berechnet` aus `angabe`. */
    protected var answer: (Set<String>) -> Set<String> = entering

    protected val roleId = attr("berechnet")
    protected val grant = assign("vergeben", identity, roleId, next = "halt")

    init {
        calculationInputs = { tx, owner, type, reads ->
            assertEquals(Triple(TransactionScope.Tenant(tenant), tenant, "identity"), Triple(tx.scope, owner, type))
            asked += reads
            answer(reads)
        }
    }

    protected val unknown = CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.OPERATION), setOf(p1), unknown = true)

    /** Instanz hinter dem eigenen Schreiben vor [route]; der Eintrag an `angabe` hat [author] als Urheber. */
    protected fun own(vararg route: String, author: CauseSet = causes(p1, p2)): UUID {
        steps = process(update("kopieren", "angabe" to attr("quelle")), *route)
        val id = first("quelle" to "alt", "angabe" to "0", "marke" to "0", "berechnet" to "$role")
        steps(id)
        storeEntries(id, entries(id).map { it.copy(causes = author) })
        clear()
        return id
    }

    /** Wie [own], `label` ist auf O offen. Die letzte Version ändert es auf N, geschrieben von [changedBy]. */
    protected fun ownOpen(
        vararg route: String, author: CauseSet = causes(p1, p2), changedBy: ActorRecord = p3,
    ): UUID {
        val unit = other(UUID(0, 7), 1, "zahl" to "1")
        reached = mapOf("einheit" to { listOf(unit) })
        steps = process(update("kopieren", "angabe" to attr("quelle"),
            "label" to call("max", attr("zahl", "einheit"), attr("quelle"))), *route)
        val properties = mapOf("quelle" to "3", "angabe" to "0", "marke" to "0", "label" to "0", "berechnet" to "$role")
        val id = first(*properties.toList().toTypedArray())
        version(2, properties + ("quelle" to "5"), p3)
        steps(id)
        storeEntries(id, entries(id).map { if (it.attributeId == "angabe") it.copy(causes = author) else it })
        related.clear()
        reached = mapOf("einheit" to { emptyList() })
        version(4, properties + ("quelle" to "5") + ("label" to "6"), changedBy)
        clear()
        return id
    }

    /** Die nächste Version mit `berechnet` gleich [value], geschrieben von [by]. */
    protected fun recalculated(value: String, vararg by: ActorRecord) =
        version(latest().version + 1, latest().properties.mapValues { (it.value as TypedValue.Text).value } +
            ("berechnet" to value), *by)

    protected fun clear() {
        listOf(applied, contexts, appended, trace, counted, logged, asked, prepared).forEach { it.clear() }
        rightsAdvances = 0
    }

    /** Der Kern ohne Instanzen und Versionen. */
    protected fun reset() {
        listOf(rows, commands, versions, related).forEach { it.clear() }
        answer = entering
        redefine()
        clear()
    }

    /** Wie [reset], auch ohne gestellte Abweisungen, Bedingungen und Urheber. */
    protected fun fresh() {
        reset()
        listOf(blocked, rejected).forEach { it.clear() }
        conditions = emptyMap()
        ruleCondition = null
    }

    /** Ein aktiver Stand, der gegen die Typen nicht prüfbar ist. */
    protected fun unloaded() = BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)

    /** Die Wartezeit von [id] ist abgelaufen. */
    protected fun due(id: UUID) = store(id, "next_run_at" to RecordValue.DateTime(now))

    /** Der nächste Durchlauf von [id] nach Ablauf seiner Wartezeit. */
    protected fun retry(id: UUID): StepOutcome {
        due(id)
        return stepAssign(id)
    }

    /** U darf das eigene Objekt schreiben; einen Entzug weisen allein die Urheber aus [rejected] ab. */
    override fun rejection(
        type: String, context: ProcessCommandContext, identity: UUID,
    ): CommandRejected? = when (type) {
        "UPDATE_OBJECT" -> null
        END_ASSIGNMENT -> CommandRejected("OWN_ADVANTAGE_REJECTED")
            .takeIf { context.causes.actors.any { it.principalId in rejected } }
        else -> super.rejection(type, context, identity)
    }

    protected fun authors() = contexts.last().causes.actors

    protected companion object {
        const val END_ASSIGNMENT = "END_ASSIGNMENT"

        /** `angabe` geht in `berechnet` ein. */
        val entering: (Set<String>) -> Set<String> = { if ("berechnet" in it) it + "angabe" else it }

        /** `berechnet` liest `marke`; `angabe` geht nicht ein. */
        val unrelated: (Set<String>) -> Set<String> = { if ("berechnet" in it) it + "marke" else it }
    }
}
