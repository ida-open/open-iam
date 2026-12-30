package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.iam.api.SourceBlockKind
import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceLinks
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die Folgen einer archivierten Löschung im Identity-Modul über [IdentityMutationParticipant.replayDeletion]. */
class ArchivedIdentityDeletionTest {
    private val now = Instant.parse("2099-12-13T08:00:00Z")
    private val welt = IdentityWelt()
    private val sicht = RecordSicht(welt.records)
    private val catalog = object : CatalogView {
        override fun snapshot(typeId: String) = null
        override fun relation(relationTypeId: String) = if (relationTypeId == MANAGER)
            RegisteredRelation("identity", RelationDefinition(relationTypeId, "identity", 0, 1)) else null
    }
    private val dormancy = DormantRelationWriter(sicht, welt.standCauses, catalog)
    private val participant = IdentityMutationParticipant(sicht, welt.directory, dormancy, RecordAssignmentRevision(sicht),
        catalog, { _, _ -> RelationPortAccess(managed = true) }, Clock { now }, welt.standCauses)
    private val ledger = RecordDurableMarkLedger(welt.records)

    private fun replay(type: String, id: UUID, causes: CauseSet = fixtureOperationCauses) = welt.tx {
        participant.replayDeletion(it, welt.tenant, type, id, causes, CORRELATION)
    }

    private fun row(table: String, vararg key: RecordValue) =
        welt.tx { welt.records.get(it, welt.tenant, table, key.toList(), LockMode.NONE) }

    private fun firstPerson(id: UUID) = welt.tx {
        assertTrue(welt.records.update(it, welt.tenant, PrincipalRecords.REVISION_TABLE, emptyList(), Record(emptyMap()),
            Record(mapOf("first_person_id" to RecordValue.Uuid(id)))))
    }

    /**
     * Der Principal verliert Aussteller und Kennung und behält Suchwert und Person; Lebenszyklus und erste Person
     * entfallen. Eine Wiederholung und der Bestand einer anderen Identität bleiben ohne Änderung.
     *
     * @spec SPEC-125 g) · SPEC-346 Nr. 1 c) · Ablösung bei archivierter Löschung einer Identität
     */
    @Test
    fun `Die archivierte Löschung löst den Principal ab und entfernt Lebenszyklus und erste Person`() {
        val responsible = welt.identity()
        val service = welt.service(responsible)
        val link = welt.link(Actor("https://idp.example", "dienst"), service)
        val kept = welt.link(Actor("https://idp.example", "person"), responsible)
        val search = row(PrincipalRecords.TABLE, RecordValue.Uuid(link))?.fields?.get("principal_key")
        firstPerson(service)

        val effect = replay("identity", service)

        val detached = checkNotNull(row(PrincipalRecords.TABLE, RecordValue.Uuid(link)))
        assertNull(detached.fields["principal_pair"])
        assertNull(detached.fields["principal_pair_lookup"])
        assertEquals(RecordValue.Uuid(responsible), detached.fields["person_id"])
        assertEquals(search, detached.fields["principal_key"])
        assertEquals(TypedValue.Integer(2), detached.fields["version"])
        assertNotNull(row(PrincipalRecords.TABLE, RecordValue.Uuid(kept))?.fields?.get("principal_pair"))
        assertNull(row(IdentityLifecycleRecorder.TABLE, TypedValue.Text(service.toString())))
        assertNotNull(row(IdentityLifecycleRecorder.TABLE, TypedValue.Text(responsible.toString())))
        assertNull(row(PrincipalRecords.REVISION_TABLE)?.fields?.get("first_person_id"))
        val event = effect.auditEvents.single()
        assertEquals("PRINCIPAL_LINK_CHANGE" to CORRELATION, event.action to event.correlationId)
        assertEquals(link.toString(), event.objectRef.id)

        assertTrue(replay("identity", service).auditEvents.isEmpty())
        firstPerson(responsible)
        replay("identity", service)
        assertEquals(RecordValue.Uuid(responsible), row(PrincipalRecords.REVISION_TABLE)?.fields?.get("first_person_id"))
    }

    /** @spec SPEC-125 g) · Ein verlorener Vergleich beim Ablösen bricht die Transaktion als Konflikt ab. */
    @Test
    fun `Ein gleichzeitig geänderter Principal bricht die archivierte Löschung ab`() {
        val person = welt.identity()
        val link = welt.link(Actor("https://idp.example", "person"), person)
        sicht.lostUpdate = true

        val failure = assertThrows<TransactionFailed> { replay("identity", person) }

        assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
        assertNotNull(row(PrincipalRecords.TABLE, RecordValue.Uuid(link))?.fields?.get("principal_pair"))
        assertNotNull(row(IdentityLifecycleRecorder.TABLE, TypedValue.Text(person.toString())))
    }

    /** @spec SPEC-125 g) · SPEC-340 Nr. 2 · Ruheeinträge enden mit einer der beiden Seiten ihrer Relation. */
    @Test
    fun `Die archivierte Löschung entfernt allein die Ruheeinträge ihrer Relationen`() {
        val (a, b, c) = List(3) { welt.identity() }
        listOf(a to b, b to c, c to a).forEach { (from, to) ->
            welt.tx { dormancy.record(it, welt.tenant,
                DormantRelationEntry(from, RelationRef(MANAGER, from, to), emptyList(), now), fixtureOperationCauses) }
        }
        fun sources() = welt.tx { tx ->
            welt.records.pages(tx, welt.tenant, RecordDormancy.TABLE, null, emptyList()).map { it.uuid("source_id") }.toSet()
        }

        replay("org_unit", a)
        assertEquals(setOf(a, b, c), sources())
        replay("identity", a)
        assertEquals(setOf(b), sources())
    }

    /**
     * Die archivierte Löschung des Ziels beendet den Ruheeintrag ohne Bestätigung; die Kantenmenge der fortbestehenden
     * Quelle trägt danach auch die Urheber der Löschung. Eine Relation ohne die gelöschte Identität behält ihre Menge.
     *
     * @spec SPEC-402 Nr. 7 b) (2) Ende eines Ruheeintrags ohne Bestätigung
     */
    @Test
    fun `Die archivierte Löschung des Ziels vereinigt ihre Urheber in die Kantenmenge der Quelle`() {
        val target = welt.identity()
        val relations = listOf(target, welt.identity()).map { RelationRef(MANAGER, welt.identity(), it) }
        val creation = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "anlage")))
        val deletion = CauseSet.of(setOf(CauseOrigin.APPROVAL), setOf(ActorRecord("https://idp.example", "loeschung")))
        fun causes() = welt.tx { tx ->
            relations.map { welt.standCauses.read(tx, welt.tenant, StandKey.Edges("identity", it.sourceId, MANAGER), null) }
        }
        welt.tx { tx -> relations.forEach {
            dormancy.record(tx, welt.tenant, DormantRelationEntry(it.targetId, it, emptyList(), now), creation)
        } }
        val before = causes()

        replay("identity", target, deletion)

        val remaining = welt.tx { tx ->
            welt.records.pages(tx, welt.tenant, RecordDormancy.TABLE, null, emptyList())
                .map { it.uuid("target_id") }.toList()
        }
        assertEquals(listOf(relations[1].targetId), remaining)
        val united = before[0].let {
            CauseSet.of(it.origins + deletion.origins, it.actors + deletion.actors, it.unknown)
        }
        assertEquals(listOf(united, before[1]), causes())
    }

    /**
     * Ein Sperrvermerk der gelöschten Identität wird `DELETED` und steht zur Archivierung an; ist der Vermerk der
     * Verknüpfung schon beendet, endet allein die Verknüpfung.
     *
     * @spec SPEC-362 Nr. 4 b) und 5 · vorhandener Vermerk und beendeter Vermerk bei der Löschung
     */
    @Test
    fun `Die Löschung wandelt vorhandene Sperrvermerke um und achtet beendete`() {
        val (converted, ended) = List(2) { welt.identity() }
        val marks = RecordSourceMarks(welt.records, RecordSourceLinks(welt.records, welt.standCauses), ledger)
        fun block(id: UUID, identity: UUID) =
            SourceBlockRecord(id, SourceBlockKind.UNLINKED, SOURCE, identity, "probe-key", "A".repeat(43), now)
        val stored = block(UUID(0, 1), converted)
        val closed = block(UUID(0, 2), ended).entry(welt.tenant, now).copy(op = MarkOp.CLEAR, payload = null)
        welt.tx { tx ->
            assertEquals(MarkEffect.Kind.CHANGED,
                marks.apply(tx, welt.tenant, stored.entry(welt.tenant, now), fixtureOperationCauses).kind)
            assertEquals(MarkEffect.Kind.CLOSED, marks.apply(tx, welt.tenant, closed, fixtureOperationCauses).kind)
            welt.records.insert(tx, welt.tenant, "iam_source_link", Record(mapOf("source_id" to RecordValue.Uuid(SOURCE),
                "identity_id" to RecordValue.Uuid(ended), "link_id" to RecordValue.Uuid(UUID(0, 2)),
                "key_id" to TypedValue.Text("probe-key"), "correlation_mac" to TypedValue.Text("A".repeat(43)),
                "version" to TypedValue.Integer(1))))
        }

        assertEquals(listOf("SOURCE_LINK_CHANGE"), replay("identity", converted).auditEvents.map { it.action })
        assertEquals(listOf("SOURCE_LINK_CHANGE"), replay("identity", ended).auditEvents.map { it.action })

        assertEquals(TypedValue.Text("DELETED"),
            row("iam_source_block", RecordValue.Uuid(stored.id))?.fields?.get("kind"))
        assertNull(row("iam_source_block", RecordValue.Uuid(UUID(0, 2))))
        welt.tx { tx ->
            assertEquals(0, welt.records.pages(tx, welt.tenant, "iam_source_link", null, emptyList()).count())
            assertEquals(listOf(stored.id.toString()), ledger.pending(tx, welt.tenant, 10).map { it.markId })
        }
        assertTrue(replay("identity", converted).auditEvents.isEmpty())
    }

    private companion object {
        const val MANAGER = "identity_manager"
        const val CORRELATION = "00000000-0000-0000-0000-000000000001"
        val SOURCE = UUID(0, 9)
    }
}
