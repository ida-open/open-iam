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
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TransactionFailed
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
            if (putGranted) written.add(block).also { expected += expectedVersion } else false

        override fun removeBlock(
            tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String, expectedVersion: Long,
        ): Boolean {
            removed += attributeId to expectedVersion
            return removeGranted
        }
    }
    private var putGranted = true
    private var removeGranted = true
    private val removed = mutableListOf<Pair<String, Long>>()
    private var allowFor: String? = null
    private val seenActors = mutableListOf<List<ActorRecord>>()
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
            seenActors += actors
            val only = allowFor
            if (only != null) return RightsCheck.Allow(actors.indices.filter { actors[it].principalId == only }.toSet())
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

    private fun decide(
        stored: ObjectInstance = this.stored,
        after: ObjectInstance = stored.copy(properties = stored.properties + ("summary" to TypedValue.Text("neu"))),
        relevant: Set<String> = setOf("summary"),
        pathRelations: Set<RelationRef> = emptySet(),
        pathObjects: Set<ReadObject> = emptySet(),
        readAttributes: Set<Pair<UUID, String>> = setOf(objectId to "title"),
        job: RecalculationJob = this.job,
    ): RecalculationRightCheck.Decision {
        val prepared = RecalculationPreparation.Prepared(
            null, stored.version, after, CounterMode.ADVANCE, relevant = relevant, pathObjects = pathObjects,
            pathRelations = pathRelations, readAttributes = readAttributes,
        )
        return unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            check.check(tx, job, check.open(tx, job), stored, after, prepared)
        }
    }

    private val titleInput = RecalculationBlockInput(objectId, "title", null, null, rewritten = false)
    private val since = Instant.parse("2020-01-02T03:04:05Z")

    private fun block(
        baseline: ObjectValue? = TypedValue.Text("alt"), inputs: List<RecalculationBlockInput> = listOf(titleInput),
        attribute: String = "summary", version: Long = 3,
    ) = RecalculationBlock(tenant, objectId, attribute, baseline as TypedValue?, inputs, other, since, version)

    private fun checked(decision: RecalculationRightCheck.Decision) =
        decision.causes.actors.associate { it.principalId to it.checked }

    /** SPEC-388 Nr. 1 a): Geprüft ist genau der Eintrag, dessen Position `evaluatedActorIndexes` nennt. */
    @Test
    fun `ein bestandenes Rueckschreiben markiert genau die geprueften Urheber`() {
        open[1] = open[1].copy(causes = other)
        allowFor = "fremd"
        val decision = decide()
        assertEquals(mapOf("anleger" to false, "fremd" to true), checked(decision))
        assertNull(decision.reason)
        assertEquals(TypedValue.Text("neu"), decision.changed?.properties?.get("summary"))
        allowFor = null
        verdict = RightsCheck.Allow(emptySet())
        assertEquals(mapOf("anleger" to false, "fremd" to false), checked(decide()))
        assertEquals(CauseSet.of(creator.origins, setOf(creator.actors.single(), other.actors.single())).origins,
            decision.causes.origins)
    }

    /** LH-FA-03.a: Wiederholung ist idempotent; ein Ergebnis gleich dem Gespeicherten schreibt nichts. */
    @Test
    fun `ein Ergebnis gleich dem gespeicherten Stand liefert keine Aenderung`() {
        val same = stored.copy(properties = stored.properties + ("summary" to TypedValue.Text("neu")))
        assertNull(decide(stored = same, after = same).changed)
        assertEquals(TypedValue.Text("neu"), decide().changed?.properties?.get("summary"))
    }

    /** SPEC-386 Nr. 9 a) (2): Ohne Vermerk zu einem anderen als dem relevanten Attribut bleibt jener unberührt. */
    @Test
    fun `ein Vermerk eines nicht relevanten Attributs bleibt unberuehrt`() {
        existing += block(attribute = "andere")
        val decision = decide()
        assertEquals(emptyList<Pair<String, Long>>(), removed)
        assertNull(decision.reason)
        assertEquals(TypedValue.Text("neu"), decision.changed?.properties?.get("summary"))
    }

    /**
     * SPEC-386 Nr. 9 a) (2) und (3): Ein Vermerk mit einem Ausgangswert, der von der Berechnung abweicht, und einer
     * nicht neu geschriebenen Eingabe hält den Wert zurück: `UndeterminedValue`, Auftrag mit `OWN_ADVANTAGE_REJECTED`.
     */
    @Test
    fun `ein bestehender Vermerk mit abweichendem Ausgangswert haelt den Wert als unbestimmt zurueck`() {
        existing += block()
        val decision = decide()
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, decision.reason)
        assertEquals(UndeterminedValue, decision.changed?.properties?.get("summary"))
        assertEquals(emptyList<Pair<String, Long>>(), removed)
        assertEquals(setOf(stored.properties["title"]), setOf(decision.changed?.properties?.get("title")))
    }

    /** SPEC-386 Nr. 9 a) (2): Ohne Eingaben endet der Vermerk allein mit einer Berechnung, die `baseline` ergibt. */
    @Test
    fun `ein Vermerk ohne Eingaben haelt zurueck, solange die Berechnung vom Ausgangswert abweicht`() {
        existing += block(inputs = emptyList())
        val decision = decide()
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, decision.reason)
        assertEquals(UndeterminedValue, decision.changed?.properties?.get("summary"))
    }

    /** SPEC-386 Nr. 9 a) (2): Eine einzige nicht neu geschriebene Eingabe genügt, um den Wert zurückzuhalten. */
    @Test
    fun `ein Vermerk mit einer nicht neu geschriebenen Eingabe unter mehreren haelt zurueck`() {
        existing += block(inputs = listOf(titleInput.copy(rewritten = true), titleInput.copy(attributeId = "x")))
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, decide().reason)
    }

    /**
     * SPEC-386 Nr. 9 a) (2): Ist jede Eingabe neu geschrieben und besteht die Berechnung, endet der Vermerk; die
     * Transaktion entfernt ihn mit seiner `version`.
     */
    @Test
    fun `ein Vermerk, dessen Eingaben alle neu geschrieben sind, endet mit dem Rueckschreiben`() {
        existing += block(inputs = listOf(titleInput.copy(rewritten = true)))
        val decision = decide()
        assertNull(decision.reason)
        assertEquals(TypedValue.Text("neu"), decision.changed?.properties?.get("summary"))
        assertEquals(listOf("summary" to 3L), removed)
    }

    /** SPEC-386 Nr. 9 a) (2): Der Vermerk endet mit einer Berechnung, die `baseline` ergibt. */
    @Test
    fun `ein Vermerk endet mit einer Berechnung gleich dem Ausgangswert`() {
        existing += block(baseline = TypedValue.Text("neu"))
        val decision = decide()
        assertNull(decision.reason)
        assertEquals(listOf("summary" to 3L), removed)
        assertEquals(emptyList<RecalculationBlock>(), written)
    }

    /** SPEC-441 Nr. 2: Ein verlorenes Compare-and-Set beim Entfernen ist `CONFLICT` mit Rollback und Wiederholung. */
    @Test
    fun `ein verlorenes Entfernen eines Vermerks ist CONFLICT`() {
        existing += block(baseline = TypedValue.Text("neu"))
        removeGranted = false
        assertEquals(TransactionFailed.Kind.CONFLICT, assertThrows(TransactionFailed::class.java) { decide() }.kind)
    }

    /** SPEC-441 Nr. 2: Ein verlorenes Compare-and-Set beim Schreiben eines Vermerks ist `CONFLICT`. */
    @Test
    fun `ein verlorenes Schreiben eines Vermerks ist CONFLICT`() {
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED)
        putGranted = false
        assertEquals(TransactionFailed.Kind.CONFLICT, assertThrows(TransactionFailed::class.java) { decide() }.kind)
        assertEquals(emptyList<RecalculationBlock>(), written)
    }

    /**
     * SPEC-386 Nr. 9 a) (3): Bei `OWN_ADVANTAGE_REJECTED` und `POLICY_LIMIT_EXCEEDED` entsteht ein Vermerk mit
     * `UndeterminedValue` im Ergebnis, bei `POLICY_UNAVAILABLE` und jedem anderen Code schreibt die Berechnung nichts.
     */
    @Test
    fun `eine Abweisung schreibt den Vermerk nur bei Vorteil und Grenze, jede andere wirft`() {
        for (code in listOf(ErrorCode.OWN_ADVANTAGE_REJECTED, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            written.clear()
            verdict = RightsCheck.Reject(code)
            val decision = decide()
            assertEquals(code, decision.reason)
            assertEquals(UndeterminedValue, decision.changed?.properties?.get("summary"))
            assertEquals(1, written.size)
        }
        written.clear()
        for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.ACCESS_DENIED)) {
            verdict = RightsCheck.Reject(code)
            assertEquals(code, assertThrows(BlfException::class.java) { decide() }.code)
        }
        assertEquals(emptyList<RecalculationBlock>(), written)
    }

    /** SPEC-386 Nr. 4 f): Der Vergleich liest die Eingaben der Pfadbeziehungen, die die Berechnung las. */
    @Test
    fun `offene Urheber einer gelesenen Pfadbeziehung zaehlen, die einer nicht gelesenen nicht`() {
        val target = UUID.randomUUID()
        open += creation.copy(attributeId = null, relationTypeId = "link", targetId = target, causes = other)
        decide()
        assertEquals(listOf("anleger"), seenActors.last().map { it.principalId })
        decide(pathRelations = setOf(RelationRef("link", objectId, target)))
        assertEquals(listOf("anleger", "fremd"), seenActors.last().map { it.principalId }.sorted())
        decide(pathRelations = setOf(RelationRef("link", objectId, UUID.randomUUID())))
        assertEquals(listOf("anleger"), seenActors.last().map { it.principalId })
    }

    /** SPEC-386 Nr. 8 e): Die Eingabe eines Objekts am Pfad zählt, wenn die Berechnung ihr Attribut las. */
    @Test
    fun `offene Urheber eines Pfadobjekts zaehlen allein fuer ein gelesenes Attribut`() {
        val node = UUID.randomUUID()
        open += creation.copy(objectId = node, attributeId = "x", causes = other)
        val onPath = setOf(ReadObject("note", node))
        decide(pathObjects = onPath, readAttributes = setOf(objectId to "title", node to "x"))
        assertEquals(listOf("anleger", "fremd"), seenActors.last().map { it.principalId }.sorted())
        decide(pathObjects = onPath)
        assertEquals(listOf("anleger"), seenActors.last().map { it.principalId })
        decide(readAttributes = setOf(objectId to "title", node to "x"))
        assertEquals(listOf("anleger"), seenActors.last().map { it.principalId })
    }

    /** SPEC-402 Nr. 3: Eine Ausgabe, an der mehrere Zeilen beteiligt sind, vereinigt ihre `CauseSet`, auch `unknown`. */
    @Test
    fun `die Urheber vereinigen Herkunft, Handelnde und unbekannte Urheber der Eingaben`() {
        assertEquals(false, decide().causes.unknown)
        open[1] = open[1].copy(causes = CauseSet.of(setOf(CauseOrigin.APPROVAL), emptySet(), unknown = true))
        val decision = decide()
        assertEquals(true, decision.causes.unknown)
        assertEquals(setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL), decision.causes.origins)
        val unknownJob = job.copy(causes = CauseSet.of(setOf(CauseOrigin.COMMAND), emptySet(), unknown = true))
        open.clear()
        assertEquals(true, decide(job = unknownJob).causes.unknown)
    }
}
