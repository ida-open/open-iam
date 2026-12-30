package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Herkunft von `unknown`, Eingaben des Vermerks und die Folge der Prüfungen bei bestehenden Vermerken. */
class RecalculationRightCheckUnknownTest {
    private val tenant = TenantId("a")
    private val state = InMemoryState().apply { tenants += tenant }
    private val unitOfWork = InMemoryUnitOfWork(state)
    private val objectId = UUID(0, 1)
    private val target = UUID(0, 2)
    private val jobId = UUID(0, 3)
    private val known = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "bekannt")))
    private val unknown = CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true)
    private val stored = ObjectInstance(tenant, objectId, "note", "", 1,
        mapOf("title" to TypedValue.Text("t"), "summary" to TypedValue.Text("alt")))
    private val open = mutableListOf<OpenInputCause>()
    private val existing = mutableListOf<RecalculationBlock>()
    private val written = mutableListOf<RecalculationBlock>()
    private val removed = mutableListOf<String>()
    private val seen = mutableListOf<RightsChange>()
    private var verdict: (RightsChange) -> RightsCheck = { RightsCheck.Allow(emptySet(), emptyList()) }

    private val store = object : RecalculationStore by InMemoryJobs(state) {
        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
            open.filter { it.objectId in objectIds }

        override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = existing.toList()

        override fun putBlock(tx: Transaction, tenantId: TenantId, block: RecalculationBlock, expectedVersion: Long?) =
            written.add(block)

        override fun removeBlock(
            tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String, expectedVersion: Long,
        ) = removed.add(attributeId)
    }

    /** Ein Handle gilt für genau eine Prüfung. */
    private val guard = object : RightsChangeGuard {
        private val handles = mutableSetOf<RightsChangeHandle>()

        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle =
            object : RightsChangeHandle {}.also { handles += it }

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            assertTrue(handles.remove(handle), "Handle zweimal verwendet")
            seen += change
            return verdict(change)
        }
    }
    private val check = RecalculationRightCheck(guard, store, { Instant.EPOCH })

    private fun input(attribute: String?, relation: String? = null, end: UUID? = null) =
        RecalculationBlockInput(objectId, attribute, relation, end, rewritten = false)

    private fun openCause(attribute: String?, causes: CauseSet, relation: String? = null, work: List<UUID>? = null) =
        OpenInputCause(tenant, UUID.randomUUID(), objectId, attribute, relation, relation?.let { target }, objectId, 1,
            null, causes, work)

    private fun block(attribute: String, causes: CauseSet, rewritten: Boolean = false) = RecalculationBlock(
        tenant, objectId, attribute, TypedValue.Text("alt"), listOf(input("title").copy(rewritten = rewritten)),
        causes, emptyList(), Instant.EPOCH, 3,
    )

    private fun decide(
        causes: CauseSet = known, attributes: Set<String> = setOf("summary"),
        read: Set<String> = setOf("title"), relations: Set<RelationRef> = emptySet(), value: String = "neu",
        stored: ObjectInstance = this.stored,
    ): RecalculationRightCheck.Decision {
        val after = stored.copy(properties = stored.properties + attributes.associateWith { TypedValue.Text(value) })
        val prepared = RecalculationPreparation.Prepared(
            null, stored.version, after, CounterMode.ADVANCE, relevant = attributes, attributes = attributes,
            readAttributes = read.map { objectId to it }.toSet(), pathRelations = relations,
        )
        val job = RecalculationJob(tenant, jobId, objectId, "note", RuleVersion("calc", "1"),
            RecalculationCause.Change(UUID(0, 9)), 1, causes, RecalculationStatus.IN_PROGRESS, 0, Instant.EPOCH, 1, null)
        return unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            check.check(tx, job, check.open(tx, job), stored, after, prepared)
        }
    }

    /**
     * `unknown` steht in der geprüften Änderung, wenn es allein der Auftrag, ein offener Eintrag einer gelesenen
     * Eingabe, der haltende Vermerk des Werts oder der eines anderen Werts trägt.
     *
     * @spec SPEC-388 Nr. 1 b) Herkunft von unknown
     * @spec SPEC-386 Nr. 8 b) Vereinigung der Urheber
     * @spec SPEC-386 Nr. 9 a) (2) Urheber jedes bestehenden Vermerks
     */
    @Test
    fun `unbekannte Urheber aus Auftrag, gelesener Eingabe und Vermerk gelangen in die Pruefung`() {
        decide(causes = unknown)
        assertTrue(seen.single().unknown, "Auftrag")
        open += openCause("title", unknown)
        decide()
        assertTrue(seen.last().unknown, "gelesene Eingabe")
        open.clear()
        for (attribute in listOf("summary", "label")) {
            existing.clear()
            existing += block(attribute, unknown)
            decide()
            assertTrue(seen.last().unknown, "Vermerk an $attribute")
        }
        assertEquals(4, seen.size)
    }

    /**
     * Ein offener Eintrag, den die Berechnung nicht liest, bringt sein `unknown` nicht in die Prüfung.
     *
     * @spec SPEC-386 Nr. 8 b) Urheber der gelesenen Eingaben
     */
    @Test
    fun `unbekannte Urheber einer nicht gelesenen Eingabe bleiben ausserhalb der Pruefung`() {
        open += openCause("andere", unknown)
        decide()
        assertEquals(listOf(false), seen.map { it.unknown })
    }

    /**
     * Mit unbekannten Urhebern führt der Vermerk jede gelesene Eingabe, Attribute wie Beziehungen, auch ohne offenen
     * Eintrag; ohne sie allein die offenen.
     *
     * @spec SPEC-402 Nr. 8 Eingaben des Vermerks
     */
    @Test
    fun `der Vermerk mit unbekannten Urhebern fuehrt jede gelesene Eingabe`() {
        verdict = { RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList()) }
        open += openCause("title", known)
        val relation = RelationRef("link", objectId, target)
        val read = setOf("title", "body", "\$id")
        decide(causes = unknown, read = read, relations = setOf(relation))
        val all = setOf(input("title"), input("body"), input(null, "link", target))
        assertEquals(all, written.last().inputs.toSet())
        assertEquals(all.size, written.last().inputs.size)
        decide(read = read, relations = setOf(relation))
        assertEquals(listOf(input("title")), written.last().inputs)
    }

    /**
     * Die entfernte Beziehung, deren Entfernen den Auftrag auslöste, steht unter den Eingaben, obwohl die Berechnung
     * sie nicht mehr liest; die eines anderen Auftrags nicht.
     *
     * @spec SPEC-386 Nr. 9 a) Änderungen der Auftragsursachen als Eingaben
     */
    @Test
    fun `der Vermerk fuehrt die entfernte Beziehung des Auftrags`() {
        verdict = { RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList()) }
        open += openCause(null, known, relation = "link", work = listOf(jobId))
        open += openCause(null, known, relation = "other", work = listOf(UUID(0, 77)))
        decide()
        assertEquals(listOf(input(null, "link", target)), written.single().inputs)
    }

    /**
     * Gibt erst der neue Wert beider Attribute zusammen einen Vorteil, bleibt der Vermerk: Seine Prüfung vergleicht
     * mit dem schon angenommenen Wert des anderen Attributs und dessen `baseline`.
     *
     * @spec SPEC-386 Nr. 4 f) baseline als Wert vorher
     * @spec SPEC-386 Nr. 9 a) (2) Vergleich gegen baseline
     */
    @Test
    fun `ein Vorteil aus zwei Attributen zusammen laesst den Vermerk bestehen`() {
        val held = stored.copy(properties = stored.properties + ("summary" to UndeterminedValue))
        existing += block("summary", known, rewritten = true)
        fun both(instance: ObjectInstance?) =
            listOf("label", "summary").all { instance?.properties?.get(it) == TypedValue.Text("neu") }
        verdict = { change ->
            val entry = change.planned.objects.single()
            if (both(entry.after) && !both(entry.before)) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
            else RightsCheck.Allow(emptySet(), emptyList())
        }
        val decision = decide(attributes = setOf("summary", "label"), stored = held)
        assertEquals(emptyList<String>(), removed)
        assertEquals(TypedValue.Text("neu"), decision.changed?.properties?.get("label"))
        assertEquals(UndeterminedValue, decision.changed?.properties?.get("summary"))
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, decision.reason)
        val summaries = seen.map { it.planned.objects.single().before?.properties?.get("summary") }
        assertEquals(listOf(TypedValue.Text("alt"), TypedValue.Text("alt")), summaries)
    }
}
