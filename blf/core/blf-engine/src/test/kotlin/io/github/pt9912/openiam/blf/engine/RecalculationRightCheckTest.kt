package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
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
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * Objekt im Delta des Rückschreibens nach SPEC-386 Nr. 4 e) Satz 2: Die erste Bestimmung eines berechneten Attributs
 * aus der Anlage, deren Urheber allein die der Anlage sind, geht ohne Vorherbild in die Prüfung, jede andere mit.
 */
class RecalculationRightCheckTest {
    private val tenant = TenantId("a")
    private val state = InMemoryState().apply { tenants += tenant }
    private val unitOfWork = InMemoryUnitOfWork(state)
    private val objectId = UUID.randomUUID()
    private val change = UUID.randomUUID()
    private val jobId = UUID.randomUUID()
    private val creator = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "anleger")))
    private val other = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "fremd")))
    private val creation = OpenInputCause(
        tenant, change, objectId, null, null, null, objectId, 1, change, creator, listOf(jobId),
    )
    private val open = mutableListOf(creation, creation.copy(attributeId = "title"))
    private val store = object : RecalculationStore by InMemoryJobs(state) {
        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
            open.filter { it.objectId in objectIds }

        override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = existing.toList()

        override fun putBlock(tx: Transaction, tenantId: TenantId, block: RecalculationBlock, expectedVersion: Long?) =
            written.add(block).also { expected += expectedVersion }
    }
    private val written = mutableListOf<RecalculationBlock>()
    private val expected = mutableListOf<Long?>()
    private val existing = mutableListOf<RecalculationBlock>()
    private var verdict: RightsCheck? = null
    private val seen = mutableListOf<ObjectInstance?>()
    private val guard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            seen += change.planned.objects.single().before
            return verdict ?: RightsCheck.Allow(actors.indices.toSet())
        }
    }
    private val check = RecalculationRightCheck(guard, store, { Instant.EPOCH })
    private val stored = ObjectInstance(tenant, objectId, "note", "", 1, mapOf("title" to TypedValue.Text("t")))
    private val job = RecalculationJob(
        tenant, jobId, objectId, "note", RuleVersion("calc", "1"), RecalculationCause.Change(objectId), 1, creator,
        RecalculationStatus.IN_PROGRESS, 0, Instant.EPOCH, 1, null,
    )

    private fun before(
        job: RecalculationJob = this.job,
        stored: ObjectInstance = this.stored,
    ): ObjectInstance? {
        val after = stored.copy(properties = stored.properties + ("summary" to TypedValue.Text("neu")))
        val prepared = RecalculationPreparation.Prepared(
            null, stored.version, after, CounterMode.ADVANCE, relevant = setOf("summary"),
            readAttributes = setOf(objectId to "title"),
        )
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            check.check(tx, job, check.open(tx, job), stored, after, prepared)
        }
        return seen.last()
    }

    /** Rot, wenn das Rückschreiben die Ausnahme nicht kennt; auch der Auftrag einer eingebetteten Relation zählt. */
    @Test
    fun `Erstbestimmung allein aus der Anlage prüft das Objekt als angelegt`() {
        assertNull(before())
        assertNull(before(stored = stored.copy(properties = stored.properties + ("summary" to UndeterminedValue))))
        assertNull(before(job.copy(cause = RecalculationCause.Change(UUID.randomUUID()))))
    }

    /** Rot, wenn die Ausnahme fremde Urheber oder Herkunftsarten, spätere Versionen oder bestimmte Vorwerte erfasst. */
    @Test
    fun `jede andere Berechnung prüft das Objekt als bestehendes`() {
        open[1] = open[1].copy(causes = other)
        assertEquals(stored, before())
        open[1] = open[1].copy(causes = CauseSet.of(setOf(CauseOrigin.APPROVAL), creator.actors))
        assertEquals(stored, before())
        open[1] = open[1].copy(causes = creator)
        val second = stored.copy(version = 2)
        assertEquals(second, before(job.copy(causeVersion = 2), second))
        val determined = stored.copy(properties = stored.properties + ("summary" to TypedValue.Text("alt")))
        assertEquals(determined, before(stored = determined))
        open.removeAt(0)
        assertEquals(stored, before())
    }

    /**
     * Ein Speicher ohne `PortableRecalculationBlocks` führt allein `TypedValue` (SPEC-441 Nr. 6 i)): Das Schreiben
     * eines Vermerks mit einem anderen Ausgangswert endet mit `POLICY_UNAVAILABLE`, ohne dass ein Vermerk entsteht.
     * Die Wahl nennt SPEC-441 Nr. 6 i). Rot, wenn die Engine den Ausgangswert verkürzt oder den Vermerk ohne den Wert
     * schreibt.
     */
    @Test
    fun `ein Speicher ohne portablen Zugang schreibt allein Vermerke mit einem Einzelwert`() {
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED)
        val single = stored.copy(properties = stored.properties + ("summary" to TypedValue.Text("alt")))
        before(stored = single)
        assertEquals(listOf<ObjectValue?>(TypedValue.Text("alt")), written.map { it.baseline })
        val input = RecalculationBlockInput(objectId, "title", null, null, rewritten = false)
        val creationInput = RecalculationBlockInput(objectId, null, null, null, rewritten = false)
        assertEquals(
            listOf(RecalculationBlock(tenant, objectId, "summary", TypedValue.Text("alt"), listOf(creationInput, input),
                creator, Instant.EPOCH, 1)),
            written,
        )
        assertEquals(listOf<Long?>(null), expected)

        written.clear()
        val list = stored.copy(properties = stored.properties + ("summary" to ObjectValue.IntegerList(listOf(3, 5))))
        val failure = assertThrows(BlfException::class.java) { before(stored = list) }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
        assertEquals(emptyList<RecalculationBlock>(), written)
    }

    /**
     * Ohne portablen Zugang liest die Engine den bestehenden Vermerk mit allen Feldern und schreibt ihn mit seiner
     * `baseline`, `since`, den vereinigten Urhebern und `version` + 1 gegen dessen `version` fort. Rot, wenn die
     * Lesung ein Feld des Vermerks verliert oder ändert.
     */
    @Test
    fun `ein Speicher ohne portablen Zugang führt einen bestehenden Vermerk mit allen Feldern fort`() {
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED)
        val input = RecalculationBlockInput(objectId, "title", null, null, rewritten = false)
        val creationInput = RecalculationBlockInput(objectId, null, null, null, rewritten = false)
        val since = Instant.parse("2020-01-02T03:04:05Z")
        existing += RecalculationBlock(tenant, objectId, "summary", TypedValue.Text("alt"), listOf(input), other,
            since, 3)
        before()
        val expectedCauses = CauseSet.of(creator.origins + other.origins, creator.actors + other.actors)
        assertEquals(
            listOf(RecalculationBlock(tenant, objectId, "summary", TypedValue.Text("alt"), listOf(input, creationInput),
                expectedCauses, since, 4)),
            written,
        )
        assertEquals(listOf<Long?>(3L), expected)
    }
}
