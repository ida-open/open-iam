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
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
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
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/** Vorherbild und Rechteprüfung beim Neuberechnen mit offenen Urhebern, Vermerken und der Rückschreibentscheidung. */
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
    /**
     * Speicher der Vermerke: `putGranted` und `removeGranted` falsch sind ein verlorenes Compare-and-Set (`false`,
     * `SPEC-441` Nr. 6 d)); `written`, `removed` und `expected` halten die Aufrufe fest.
     */
    private val store = object : RecalculationStore by InMemoryJobs(state) {
        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
            open.filter { it.objectId in objectIds }

        override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = existing.toList()

        override fun putBlock(tx: Transaction, tenantId: TenantId, block: RecalculationBlock, expectedVersion: Long?) =
            expected.add(expectedVersion).let { if (putGranted) written.add(block) else false }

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
    /** Wächter der Rechte: `verdict` setzt das Ergebnis, `allowFor` erlaubt allein einen Handelnden (`SPEC-388` Nr. 1 a)). */
    private val guard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            seen += change.planned.objects.single().before
            seenActors += actors
            val only = allowFor
            if (only != null) return RightsCheck.Allow(actors.indices.filter { actors[it].principalId == only }.toSet(), emptyList())
            return verdict ?: RightsCheck.Allow(actors.indices.toSet(), emptyList())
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

    /**
     * Bei erstmaliger Bestimmung allein aus der Anlage fehlt das Vorherbild. Die Fälle variieren den unbestimmten
     * Ausgangswert und die Änderungskennung des Auftrags.
     *
     * @spec SPEC-386 Nr. 4 e) Satz 2 Rückschreiben der Erstbestimmung als Anlage
     */
    @Test
    fun `Erstbestimmung allein aus der Anlage prüft das Objekt als angelegt`() {
        assertNull(before())
        assertNull(before(stored = stored.copy(properties = stored.properties + ("summary" to UndeterminedValue))))
        assertNull(before(job.copy(cause = RecalculationCause.Change(UUID.randomUUID()))))
    }

    /**
     * Andere Urheber oder Herkunftsarten, eine spätere Version, ein bestimmter Vorwert sowie die Berechnung ohne
     * offenen Anlageursprung behalten das Vorherbild.
     *
     * @spec SPEC-386 Nr. 4 e) Satz 2 Grenzen der Anlageausnahme
     */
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
     * Mit dem Speicher für `TypedValue` wird der Einzelwert als Ausgangswert geschrieben. Ein Listenwert ergibt
     * `POLICY_UNAVAILABLE` ohne geschriebenen Vermerk.
     *
     * @spec SPEC-386 Nr. 9 a) Vermerk mit letztem bestimmten Wert nach Abweisung
     * @spec SPEC-441 Nr. 6 d) und i) Anlage mit leerer erwarteter Version, Grenze des nicht portablen Speichers
     */
    @Test
    fun `ein Speicher ohne portablen Zugang schreibt allein Vermerke mit einem Einzelwert`() {
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        val single = stored.copy(properties = stored.properties + ("summary" to TypedValue.Text("alt")))
        before(stored = single)
        val saved = written.single()
        assertEquals(
            RecalculationBlock(tenant, objectId, "summary", TypedValue.Text("alt"), emptyList(), creator,
                listOf(RecalculationBlockJob(jobId, creator)), Instant.EPOCH, 1),
            saved.copy(inputs = emptyList()),
        )
        val input = RecalculationBlockInput(objectId, "title", null, null, rewritten = false)
        val creationInput = RecalculationBlockInput(objectId, null, null, null, rewritten = false)
        assertEquals(mapOf(creationInput to 1, input to 1), saved.inputs.groupingBy { it }.eachCount())
        assertEquals(listOf<Long?>(null), expected)

        written.clear()
        val list = stored.copy(properties = stored.properties + ("summary" to ObjectValue.IntegerList(listOf(3, 5))))
        val failure = assertThrows(BlfException::class.java) { before(stored = list) }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
        assertEquals(emptyList<RecalculationBlock>(), written)
    }

    /**
     * Ohne portablen Zugang liest die Engine den bestehenden Vermerk mit allen Feldern und schreibt ihn mit seiner
     * `baseline`, `since`, den vereinigten Urhebern, den Eingaben samt Häufigkeit und `version` + 1 gegen dessen
     * `version` fort.
     *
     * @spec SPEC-386 Nr. 9 a) (2)
     * @spec SPEC-441 Nr. 6 d) und i)
     */
    @Test
    fun `ein Speicher ohne portablen Zugang führt einen bestehenden Vermerk mit allen Feldern fort`() {
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        val input = RecalculationBlockInput(objectId, "title", null, null, rewritten = false)
        val creationInput = RecalculationBlockInput(objectId, null, null, null, rewritten = false)
        val since = Instant.parse("2020-01-02T03:04:05Z")
        existing += RecalculationBlock(tenant, objectId, "summary", TypedValue.Text("alt"), listOf(input), other,
            emptyList(), since, 3)
        before()
        val expectedCauses = CauseSet.of(creator.origins + other.origins, creator.actors + other.actors)
        val saved = written.single()
        assertEquals(
            RecalculationBlock(tenant, objectId, "summary", TypedValue.Text("alt"), emptyList(), expectedCauses,
                listOf(RecalculationBlockJob(jobId, creator)), since, 4),
            saved.copy(inputs = emptyList()),
        )
        assertEquals(mapOf(input to 1, creationInput to 1), saved.inputs.groupingBy { it }.eachCount())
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
        attribute: String = "summary", version: Long = 3, causes: CauseSet = other,
        jobs: List<RecalculationBlockJob> = emptyList(),
    ) = RecalculationBlock(tenant, objectId, attribute, baseline as TypedValue?, inputs, causes, jobs, since, version)

    private fun checked(decision: RecalculationRightCheck.Decision) =
        decision.causes.actors.associate { it.principalId to it.checked }

    /**
     * Geprüft ist genau der Urheber, dessen Position die Prüfung nennt. Die vereinigten Urheber prüft der Fall allein
     * an `origins`, die Handelnden stehen in `checked`.
     *
     * @spec SPEC-388 Nr. 1 a)
     * @spec SPEC-402 Nr. 1
     */
    @Test
    fun `ein bestandenes Rueckschreiben markiert genau die geprueften Urheber`() {
        open[1] = open[1].copy(causes = other)
        allowFor = "fremd"
        val decision = decide()
        assertEquals(mapOf("anleger" to false, "fremd" to true), checked(decision))
        assertNull(decision.reason)
        assertEquals(TypedValue.Text("neu"), decision.changed?.properties?.get("summary"))
        allowFor = null
        verdict = RightsCheck.Allow(emptySet(), emptyList())
        assertEquals(mapOf("anleger" to false, "fremd" to false), checked(decide()))
        assertEquals(CauseSet.of(creator.origins, setOf(creator.actors.single(), other.actors.single())).origins,
            decision.causes.origins)
    }

    /**
     * Ein gleiches Berechnungsergebnis liefert keine Änderung zum Zurückschreiben. Ein abweichender Wert steht in der
     * Entscheidung zum Rückschreiben.
     *
     * @spec SPEC-004 j) Schreibentscheidung der Neuberechnung für gleichen und geänderten Wert
     */
    @Test
    fun `ein Ergebnis gleich dem gespeicherten Stand liefert keine Aenderung`() {
        val same = stored.copy(properties = stored.properties + ("summary" to TypedValue.Text("neu")))
        assertNull(decide(stored = same, after = same).changed)
        assertEquals(TypedValue.Text("neu"), decide().changed?.properties?.get("summary"))
    }

    /**
     * Ein Vermerk eines anderen als des berechneten Attributs bleibt unberührt.
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `ein Vermerk eines nicht relevanten Attributs bleibt unberuehrt`() {
        existing += block(attribute = "andere")
        val decision = decide()
        assertEquals(emptyList<Pair<String, Long>>(), removed)
        assertNull(decision.reason)
        assertEquals(TypedValue.Text("neu"), decision.changed?.properties?.get("summary"))
    }

    /**
     * Ist eine Eingabe des Vermerks nicht neu geschrieben und weicht die Berechnung von `baseline` ab, schreibt keine
     * Berechnung den Wert: `UndeterminedValue`, Auftrag mit `OWN_ADVANTAGE_REJECTED`, Vermerk bleibt.
     *
     * @spec SPEC-386 Nr. 9 a)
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

    /**
     * Eine einzige nicht neu geschriebene Eingabe unter mehreren hält den Wert zurück.
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `ein Vermerk mit einer nicht neu geschriebenen Eingabe unter mehreren haelt zurueck`() {
        existing += block(inputs = listOf(titleInput.copy(rewritten = true), titleInput.copy(attributeId = "x")))
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, decide().reason)
    }

    /**
     * Ein erneuter Vorteil ergänzt den bestehenden Vermerk: Seine Urheber bleiben, die der Berechnung kommen hinzu,
     * auch wenn alle Eingaben neu geschrieben sind.
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `ein erneuter Vorteil ergaenzt die Urheber des bestehenden Vermerks`() {
        existing += block(inputs = listOf(titleInput.copy(rewritten = true)))
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        decide()
        assertEquals(setOf("anleger", "fremd"), written.single().causes.actors.map { it.principalId }.toSet())
    }

    /**
     * Eine Eingabe steht im fortgeführten Vermerk genau einmal, auch wenn die Berechnung sie erneut liest.
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `ein fortgefuehrter Vermerk fuehrt dieselbe Eingabe genau einmal`() {
        existing += block(inputs = listOf(titleInput.copy(rewritten = true), titleInput.copy(attributeId = "x")))
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        decide()
        assertEquals(1, written.single().inputs.count { it.attributeId == "title" })
    }

    /**
     * Ist jede Eingabe neu geschrieben und besteht die Berechnung, endet der Vermerk mit dem Rückschreiben; er wird
     * mit seiner `version` entfernt.
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `ein Vermerk, dessen Eingaben alle neu geschrieben sind, endet mit dem Rueckschreiben`() {
        existing += block(inputs = listOf(titleInput.copy(rewritten = true)))
        val decision = decide()
        assertNull(decision.reason)
        assertEquals(TypedValue.Text("neu"), decision.changed?.properties?.get("summary"))
        assertEquals(listOf("summary" to 3L), removed)
    }

    /**
     * Bei `POLICY_UNAVAILABLE` meldet die Rechteprüfung den Code, ohne den vorhandenen Vermerk zu schreiben oder
     * zu entfernen. Bei Freigabe mit demselben Vermerk übernimmt sie den neuen Wert und entfernt den Vermerk
     * gegen seine gelesene Version.
     *
     * @spec SPEC-386 Nr. 9 a) (2) und (3) Freigabe nach geänderten Eingaben und Schreibfreiheit bei POLICY_UNAVAILABLE
     */
    @Test
    fun `bei nicht verfügbarer Policy bleibt der bestehende Vermerk zur erneuten Prüfung`() {
        val existingBlock = block(inputs = listOf(titleInput.copy(rewritten = true)))
        existing += existingBlock
        verdict = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList())

        val failure = assertThrows(BlfException::class.java) { decide() }

        assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
        assertEquals(emptyList<RecalculationBlock>(), written)
        assertEquals(emptyList<Pair<String, Long>>(), removed)

        verdict = RightsCheck.Allow(setOf(0), emptyList())
        val accepted = decide()
        assertNull(accepted.reason)
        assertEquals(TypedValue.Text("neu"), accepted.changed?.properties?.get("summary"))
        assertEquals(listOf(existingBlock.attributeId to existingBlock.version), removed)
    }

    /**
     * Der Vermerk endet mit einer Berechnung, die `baseline` ergibt.
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `ein Vermerk endet mit einer Berechnung gleich dem Ausgangswert`() {
        existing += block(baseline = TypedValue.Text("neu"))
        val decision = decide()
        assertNull(decision.reason)
        assertEquals(listOf("summary" to 3L), removed)
        assertEquals(emptyList<RecalculationBlock>(), written)
    }

    /**
     * Die Rechteprüfung gibt die gelesene Version an den Compare-and-Set-Aufruf. Der Speicher nimmt den Ersatz
     * bei negativem Ergebnis nicht auf.
     *
     * @spec SPEC-441 Nr. 6 d) Ersatz gegen gelesene Version
     */
    @Test
    fun `ein verlorenes Schreiben eines Vermerks bricht die Berechnung ab und schreibt keinen Vermerk`() {
        existing += block()
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        putGranted = false
        runCatching { decide() }
        assertEquals(listOf<Long?>(3L), expected)
        assertEquals(emptyList<RecalculationBlock>(), written)
    }

    /**
     * Bei `OWN_ADVANTAGE_REJECTED` und `POLICY_LIMIT_EXCEEDED` erhält das Attribut `UndeterminedValue` und einen
     * Vermerk; bei Ausfall und unbekannter Antwort meldet sie `POLICY_UNAVAILABLE` und schreibt nichts.
     *
     * @spec SPEC-388 Nr. 1 a) unbekannter Code
     *
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `eine Abweisung schreibt den Vermerk nur bei Vorteil und Grenze, jede andere wirft`() {
        for (code in listOf(ErrorCode.OWN_ADVANTAGE_REJECTED, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            written.clear()
            verdict = RightsCheck.Reject(code, emptyList())
            val decision = decide()
            assertEquals(code, decision.reason)
            assertEquals(UndeterminedValue, decision.changed?.properties?.get("summary"))
            assertEquals(1, written.size)
        }
        written.clear()
        for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.ACCESS_DENIED)) {
            verdict = RightsCheck.Reject(code, emptyList())
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows(BlfException::class.java) { decide() }.code)
        }
        assertEquals(emptyList<RecalculationBlock>(), written)
    }

    /**
     * Der Vergleich zählt die offenen Urheber einer Beziehung des Pfads, die die Berechnung las, und keine einer nicht
     * gelesenen.
     *
     * @spec SPEC-386 Nr. 8
     */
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

    /**
     * Der Vergleich zählt die offenen Urheber eines Attributs am Pfad nur, wenn die Berechnung es las.
     *
     * @spec SPEC-386 Nr. 8
     */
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

    /**
     * Der Vergleich zählt die offene Anlage-Ursache eines anderen Objekts am Pfad nicht, auch wenn die Berechnung das
     * Objekt las; allein die des berechneten Objekts zählt.
     *
     * @spec SPEC-386 Nr. 8
     */
    @Test
    fun `die offene Anlage eines anderen Pfadobjekts zaehlt nicht`() {
        val node = UUID.randomUUID()
        open += creation.copy(objectId = node, causes = other)
        decide(pathObjects = setOf(ReadObject("note", node)), readAttributes = setOf(objectId to "title", node to "x"))
        assertEquals(listOf("anleger"), seenActors.last().map { it.principalId })
    }

    /**
     * Eine Ausgabe, an der mehrere Zeilen beteiligt sind, vereinigt ihre `CauseSet`: Der Fall prüft die Herkunft und
     * die unbekannten Urheber (`unknown`); die Handelnden prüft er nicht.
     *
     * @spec SPEC-402 Nr. 3
     */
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

    /**
     * Zwei Vermerke mit verschiedenen Urhebern: Die Prüfung eines Attributs mit Vermerk zählt die Urheber des anderen
     * Vermerks stets, die des eigenen allein, wenn sie ihn nicht beendet. Die Prüfung der Attribute ohne Vermerk zählt
     * die Urheber beider.
     *
     * @spec SPEC-386 Nr. 9 a) (2) Urheber der Vermerke anderer Attribute
     */
    @Test
    fun `die Urheber des anderen Vermerks zaehlen in jeder Pruefung`() {
        val third = CauseSet.of(setOf(CauseOrigin.APPROVAL), setOf(ActorRecord("https://idp.example", "dritter")))
        val ending = listOf(titleInput.copy(rewritten = true))
        fun judged(inputs: List<RecalculationBlockInput>, relevant: Set<String>): List<Set<String>> {
            existing.clear()
            existing += block(inputs = inputs)
            existing += block(attribute = "andere", causes = third)
            seenActors.clear()
            decide(relevant = relevant)
            return seenActors.map { actors -> actors.map { it.principalId }.toSet() }
        }
        assertEquals(listOf(setOf("anleger", "dritter")), judged(ending, setOf("summary")))
        assertEquals(listOf("summary" to 3L), removed)
        assertEquals(listOf(setOf("anleger", "fremd", "dritter")), judged(listOf(titleInput), setOf("summary")))
        assertEquals(listOf(setOf("anleger", "fremd", "dritter")), judged(ending, setOf("frei")))
        assertEquals(listOf("summary" to 3L), removed)
    }
}
