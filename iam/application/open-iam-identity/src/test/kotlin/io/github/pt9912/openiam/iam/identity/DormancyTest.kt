package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Ruhende Relationen und Stellungen über [RecordDormancy] mit den gebundenen Doubles ([IdentityWelt]): die Antwort an
 * die generische Auswertung, die Ruhe einer Stellung je Principal und das Schreiben des Ruheeintrags einer Relation.
 *
 * @spec SPEC-340 Nr. 2
 */
class DormancyTest {
    private val now = Instant.parse("2099-12-11T12:00:00Z")
    private val principal = Actor("https://idp.example", "a-person")
    private val welt = IdentityWelt()
    private val catalog = object : CatalogView {
        override fun snapshot(typeId: String) = null
        override fun relation(relationTypeId: String) = if (relationTypeId == "identity_manager")
            RegisteredRelation("identity", RelationDefinition(relationTypeId, "identity", 0, 1)) else null
    }
    private val writer = DormantRelationWriter(welt.records, welt.standCauses, catalog)
    private val a = UUID.randomUUID()
    private val b = UUID.randomUUID()
    private val c = UUID.randomUUID()

    private fun record(identity: UUID, relation: RelationRef, people: List<String>, at: Instant = now) = welt.tx {
        writer.record(it, welt.tenant, DormantRelationEntry(identity, relation, people, at), fixtureOperationCauses)
    }

    private fun restricted(vararg relations: RelationRef) =
        welt.tx { welt.dormancy.restricted(it, welt.tenant, relations.toList()) }

    private fun dormant(position: DormantPosition, ref: String, actor: Actor = principal) =
        welt.tx { welt.dormancy.isDormant(it, welt.tenant, position, ref, actor) }

    private fun entries(): List<Record> =
        welt.tx { welt.records.pages(it, welt.tenant, RecordDormancy.TABLE, null, emptyList()).toList() }

    /**
     * Eine Relation ruht allein, wenn Art, Quelle und Ziel dem Eintrag gleichen; je verschiedenem Merkmal ruht sie
     * nicht. Die Antwort folgt der Reihenfolge der Anfrage, eine leere Anfrage ergibt eine leere Antwort.
     *
     * @spec SPEC-341 Nr. 1 f)
     * @spec SPEC-340 Nr. 3
     * @spec LH-FA-32 Baustein der ruhenden Beziehungen: Antwort an die Auswertung
     */
    @Test
    fun `eine Relation ruht allein bei gleicher Art, Quelle und Ziel`() {
        val relation = RelationRef("identity_manager", a, b)
        record(a, relation, emptyList())

        assertEquals(
            listOf(false, false, false, true),
            restricted(
                RelationRef("identity_unit", a, b), RelationRef("identity_manager", c, b),
                RelationRef("identity_manager", a, c), relation,
            ),
        )
        assertEquals(emptyList<Boolean>(), restricted())
    }

    /**
     * Eine Stellung ruht für den Principal ihres Eintrags allein mit derselben Art und `ref`; sie ruht auch,
     * wenn ihm keine Identität zugeordnet ist.
     *
     * @spec SPEC-340 Nr. 3 c)
     * @spec LH-FA-32 Baustein der ruhenden Beziehungen: Ruhe einer Stellung
     */
    @Test
    fun `eine Stellung ruht je Art und ref, gleich ob dem Principal eine Identität zugeordnet ist`() {
        welt.position(DormantPosition.ROLE_APPROVER, "role-a", principal)

        assertTrue(dormant(DormantPosition.ROLE_APPROVER, "role-a"))
        assertFalse(dormant(DormantPosition.ROLE_OWNER, "role-a"))
        assertFalse(dormant(DormantPosition.ROLE_APPROVER, "role-b"))
        assertFalse(dormant(DormantPosition.ROLE_APPROVER, "role-a", Actor("https://idp.example", "another")))
    }

    /**
     * Ohne Eintrag der Stellung braucht die Ruhenssicht den Port nicht; auch wenn er nicht erreichbar ist, ruht
     * die Stellung nicht, ohne Fehler.
     *
     * @spec SPEC-346 Nr. 2 b)
     */
    @Test
    fun `ohne Eintrag ruht die Stellung nicht, auch ohne erreichbaren Port`() {
        welt.keys.setReachable(false)

        assertFalse(dormant(DormantPosition.REVIEWER, "campaign-1"))
    }

    /**
     * Unter 101 Einträgen der Stellung steht der des Principals nach 100 anderen auf der zweiten Seite; die
     * Stellung ruht für ihn.
     *
     * @spec SPEC-340 Nr. 3 c)
     */
    @Test
    fun `der Eintrag des Principals auf der zweiten Seite zählt`() {
        repeat(IDENTITY_PAGE_SIZE) {
            welt.position(DormantPosition.OFFER_APPROVER, "offer-1", Actor("https://idp.example", "other-$it"),
                entryId = UUID(0, it + 1L))
        }
        welt.position(DormantPosition.OFFER_APPROVER, "offer-1", principal, entryId = UUID(0, 1000))

        assertTrue(dormant(DormantPosition.OFFER_APPROVER, "offer-1"))
    }

    /**
     * Der erste Eintrag einer Relation trägt `version` 1, Art `RELATION`, Art, Quelle und Ziel und die Personen
     * ohne Doppel. Erneut geschrieben bleibt es ein Eintrag mit `version` 2 und den neuen Personen; für eine zweite
     * Identität entsteht ein eigener Eintrag derselben Beziehung.
     *
     * @spec SPEC-340 Nr. 1
     */
    @Test
    fun `je Identität und Beziehung ein Eintrag, erneut geschrieben mit höherer Version`() {
        val relation = RelationRef("identity_manager", a, b)
        record(a, relation, listOf(a.toString(), b.toString(), a.toString()))
        val first = entries().single()
        assertEquals(TypedValue.Integer(1), first.fields["version"])
        assertEquals(TypedValue.Text("RELATION"), first.fields["kind"])
        assertEquals(
            listOf(TypedValue.Text("identity_manager"), RecordValue.Uuid(a), RecordValue.Uuid(b)),
            listOf(first.fields["relation_type_id"], first.fields["source_id"], first.fields["target_id"]),
        )
        assertEquals(setOf(a.toString(), b.toString()), people(first).toSet())
        assertEquals(2, people(first).size)

        record(a, relation, listOf(a.toString(), c.toString()), now.plusSeconds(60))
        val renewed = entries().single()
        assertEquals(TypedValue.Integer(2), renewed.fields["version"])
        assertEquals(setOf(a.toString(), c.toString()), people(renewed).toSet())
        assertEquals(2, people(renewed).size)

        record(b, relation, listOf(a.toString(), b.toString()))
        val identities = entries().map { it.fields["identity_id"] }.toSet()
        assertEquals(setOf(RecordValue.Uuid(a), RecordValue.Uuid(b)), identities)
    }

    /**
     * Meldet die Datenhaltung beim Erneuern, dass der gesperrte Eintrag nicht die erwartete Version trägt, endet
     * das Schreiben mit `TransactionFailed` `CONFLICT`. Die Sicht von `RecordStore` reicht jeden Aufruf an das Double
     * weiter und antwortet auf `update` mit `false`.
     *
     * @spec SPEC-441 Nr. 2 c)
     */
    @Test
    fun `ein verlorenes Compare-and-Set beim Erneuern ist CONFLICT`() {
        val relation = RelationRef("identity_manager", a, b)
        record(a, relation, emptyList())
        val lost = object : RecordStore by welt.records {
            override fun update(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
                changes: Record,
            ) = false
        }
        val failedWriter = DormantRelationWriter(lost, welt.standCauses, catalog)

        val failure = assertThrows(TransactionFailed::class.java) {
            welt.tx { failedWriter.record(it, welt.tenant, DormantRelationEntry(a, relation, emptyList(), now),
                fixtureOperationCauses) }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
    }

    /** @spec SPEC-402 Nr. 7 b) (2) Anlage, Erneuerung und Entfernung eines Ruheeintrags vereinigen die Kantenurheber. */
    @Test
    fun `Ruheeintrag und Kantenursache werden gemeinsam fortgeschrieben`() {
        val relation = RelationRef("identity_manager", a, b)
        val entry = DormantRelationEntry(a, relation, listOf(a.toString(), b.toString()), now)
        val stand = StandKey.Edges("identity", a, relation.relationTypeId)
        val first = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(principal.issuer, principal.principalId)))
        val second = CauseSet.of(setOf(CauseOrigin.APPROVAL), setOf(ActorRecord(principal.issuer, "renewed")))
        val third = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN), setOf(ActorRecord(principal.issuer, "removed")))
        val before = welt.tx { welt.standCauses.read(it, welt.tenant, stand) }
        val afterCreate = CauseSet.of(before.origins + first.origins, before.actors + first.actors, before.unknown)
        val afterRenew = CauseSet.of(afterCreate.origins + second.origins, afterCreate.actors + second.actors,
            afterCreate.unknown)
        val afterRemove = CauseSet.of(afterRenew.origins + third.origins, afterRenew.actors + third.actors,
            afterRenew.unknown)
        welt.tx { writer.write(it, welt.tenant, entry, DormantRelationChange.CREATE, first) }
        assertEquals(listOf(true), restricted(relation))
        assertEquals(afterCreate, welt.tx { welt.standCauses.read(it, welt.tenant, stand) })
        assertEquals(TypedValue.Integer(1), entries().single().fields["version"])
        welt.tx { writer.write(it, welt.tenant, entry, DormantRelationChange.RENEW, second) }
        assertEquals(listOf(true), restricted(relation))
        assertEquals(TypedValue.Integer(2), entries().single().fields["version"])
        assertEquals(afterRenew, welt.tx { welt.standCauses.read(it, welt.tenant, stand) })
        welt.tx { writer.write(it, welt.tenant, entry, DormantRelationChange.REMOVE, third) }
        assertEquals(listOf(false), restricted(relation))
        assertTrue(entries().isEmpty())
        assertEquals(afterRemove, welt.tx { welt.standCauses.read(it, welt.tenant, stand) })
    }

    private fun people(entry: Record): List<Any?> =
        JsonReader.read((entry.fields.getValue("party_person_ids") as RecordValue.Json).value) as List<*>
}
