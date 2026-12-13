package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.domain.IdentityKind
import io.github.pt9912.openiam.iam.domain.LifecycleReason
import io.github.pt9912.openiam.iam.domain.LifecycleState
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * [IdentityMutationParticipant] über die gebundenen Doubles ([IdentityWelt]) und eine [RecordSicht], die Sperren und
 * Schreibvorgänge festhält. Der Katalog nennt die Relationen der IAM-Typartefakte mit ihrer Kennzeichnung als verwaltet
 * (SPEC-253 Nr. 10 d)) und zwei Relationen eines Typmoduls: `probe_link` (nicht verwaltet, Ziel `identity`) und
 * `managed_probe` (verwaltet, Quelle `identity`).
 */
class MutationParticipantTest {
    private val now = Instant.parse("2099-12-13T08:00:00Z")
    private val welt = IdentityWelt()
    private val sicht = RecordSicht(welt.records)
    private val catalog = object : CatalogView {
        override fun snapshot(typeId: String) = null
        override fun relation(relationTypeId: String) = RELATIONS[relationTypeId]?.let { (source, target) ->
            RegisteredRelation(source, RelationDefinition(relationTypeId, target, 0, null))
        }
    }
    private val participant = IdentityMutationParticipant(
        sicht, welt.directory, welt.dormancy, RecordAssignmentRevision(sicht), catalog,
        { _, relationTypeId -> RelationPortAccess(managed = relationTypeId in MANAGED) }, Clock { now },
    )

    private fun lock(targets: MutationTargets) = welt.tx { participant.lock(it, welt.tenant, targets) }

    private fun applied(change: MutationChange) = welt.tx { participant.applied(it, welt.tenant, change) }

    private fun revision(table: String, identity: UUID? = null): Long? = welt.tx {
        val key = listOfNotNull(identity?.let { id -> RecordValue.Uuid(id) })
        (welt.records.get(it, welt.tenant, table, key, LockMode.NONE)?.fields?.get("revision") as TypedValue.Integer?)
            ?.value
    }

    /** Der Zähler steht nach den Änderungen des Falls mindestens auf [times], ausgehend von 0 bzw. ohne Zeile. */
    private fun raised(times: Long, value: Long?) = assertTrue((value ?: 0L) >= times, "Zähler $value, erwartet $times")

    private fun entries(): List<Record> =
        welt.tx { welt.records.pages(it, welt.tenant, RecordDormancy.TABLE, null, emptyList()).toList() }

    private fun instance(type: String, id: UUID = UUID.randomUUID()) =
        ObjectInstance(welt.tenant, id, type, "1", 1, emptyMap())

    /**
     * Die Anlage einer Einheit sperrt und erhöht den Organisationszähler schon in `lock`, vor dem ersten Lesen von
     * Objekten.
     *
     * @spec SPEC-337 Nr. 4
     * @spec SPEC-341 Nr. 5
     * @spec SPEC-341 Nr. 1 c)
     */
    @Test
    fun `die Anlage einer Einheit erhöht den Organisationszähler in lock`() {
        lock(MutationTargets(ORG_UNIT, createsObject = true))

        assertTrue(ORG to LockMode.EXCLUSIVE in sicht.locks())
        raised(1, revision(ORG))
    }

    /**
     * Das Löschen einer Einheit sperrt in `lock` den Organisationszähler ausschließlich; nach der ausgeführten Änderung
     * ist er erhöht. Eine Einheit hat keinen Zähler `assignmentRevision`.
     *
     * @spec SPEC-337 Nr. 4
     * @spec SPEC-341 Nr. 5
     */
    @Test
    fun `das Löschen einer Einheit sperrt und erhöht den Organisationszähler`() {
        val unit = instance(ORG_UNIT)
        lock(MutationTargets(ORG_UNIT, deletesObject = true))

        assertTrue(ORG to LockMode.EXCLUSIVE in sicht.locks())

        applied(MutationChange(objects = listOf(PlannedObjectChange(unit, null))))

        raised(1, revision(ORG))
        assertNull(revision(ASSIGNMENTS, unit.id))
    }

    /**
     * Das Löschen einer Identität nimmt in `lock` den Organisationszähler und den Zähler der Zuordnungen
     * ausschließlich, danach den Quellenzähler, in der Sperrreihenfolge. Das ausgeführte Delta erhöht beide Zähler
     * und den Zähler `assignmentRevision` der gelöschten Identität.
     *
     * @spec SPEC-337 Nr. 4
     * @spec SPEC-346 Nr. 10
     * @spec SPEC-341 Nr. 9
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-341 Nr. 1 c)
     */
    @Test
    fun `das Löschen einer Identität sperrt und erhöht Organisations- und Zuordnungszähler`() {
        val identity = welt.identity()
        lock(MutationTargets(IDENTITY, deletesObject = true))

        assertEquals(listOf(ORG, PRINCIPALS, SOURCES), sicht.locks().map { it.first })
        assertEquals(listOf(LockMode.EXCLUSIVE, LockMode.EXCLUSIVE), sicht.locks().take(2).map { it.second })

        applied(MutationChange(objects = listOf(PlannedObjectChange(instance(IDENTITY, identity), null))))

        raised(1, revision(ORG))
        raised(1, revision(PRINCIPALS))
        raised(1, revision(ASSIGNMENTS, identity))
    }

    /**
     * Eine Relation der Organisation sperrt in `lock` den Organisationszähler ausschließlich. Jede der drei Änderungen
     * des Falls erhöht ihn: eine angelegte und eine entfernte Relation der Organisation, dazu die gelöschte Einheit;
     * die Relationen erhöhen die Zähler `assignmentRevision` ihrer Enden, die Identitäten sind.
     *
     * @spec SPEC-337 Nr. 4
     * @spec SPEC-341 Nr. 9
     */
    @Test
    fun `eine Relation der Organisation sperrt und erhöht den Organisationszähler`() {
        val person = welt.identity()
        val manager = welt.identity()
        val unit = UUID.randomUUID()
        lock(MutationTargets(null, setOf("identity_manager")))

        assertTrue(ORG to LockMode.EXCLUSIVE in sicht.locks())

        applied(MutationChange(addedRelations = listOf(RelationRef("identity_manager", person, manager))))
        applied(MutationChange(removedRelations = listOf(RelationRef("identity_unit", person, unit))))
        applied(MutationChange(objects = listOf(PlannedObjectChange(instance(ORG_UNIT, unit), null))))

        raised(3, revision(ORG))
        raised(2, revision(ASSIGNMENTS, person))
        raised(1, revision(ASSIGNMENTS, manager))
        assertNull(revision(ASSIGNMENTS, unit))
    }

    /**
     * Die Benennung einer Verantwortlichen sperrt in `lock` den Zähler der Zuordnungen ausschließlich und erhöht ihn
     * mit der Änderung, dazu `assignmentRevision` von Dienstidentität und Verantwortlicher.
     *
     * @spec SPEC-346 Nr. 10
     * @spec SPEC-341 Nr. 9
     */
    @Test
    fun `die Benennung einer Verantwortlichen sperrt und erhöht den Zähler der Zuordnungen`() {
        val responsible = welt.identity()
        val service = welt.identity(IdentityKind.SERVICE)
        lock(MutationTargets(null, setOf(RESPONSIBLE)))

        assertTrue(PRINCIPALS to LockMode.EXCLUSIVE in sicht.locks())

        welt.responsible(service, responsible)
        applied(MutationChange(addedRelations = listOf(RelationRef(RESPONSIBLE, service, responsible))))

        raised(1, revision(PRINCIPALS))
        raised(1, revision(ASSIGNMENTS, service))
        raised(1, revision(ASSIGNMENTS, responsible))
    }

    /**
     * Vor den Objektzeilen sperrt der Teilnehmer je Identität unter den Endpunkten den Zähler `assignmentRevision`
     * ausschließlich, einmal und aufsteigend nach `identityId`; andere Typen erhalten keinen Zähler.
     *
     * @spec SPEC-341 Nr. 11 b)
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-341 Nr. 1 c)
     */
    @Test
    fun `vor den Objektzeilen sperrt der Teilnehmer allein die Zähler der Identitäten, aufsteigend`() {
        val low = UUID.fromString("00000000-0000-4000-8000-000000000001")
        val high = UUID.fromString("00000000-0000-4000-8000-000000000002")
        val unit = UUID.fromString("00000000-0000-4000-8000-000000000000")
        welt.tx {
            participant.lockBeforeObjects(it, welt.tenant, listOf(
                MutationObjectReference(ORG_UNIT, unit), MutationObjectReference(IDENTITY, high),
                MutationObjectReference(IDENTITY, low), MutationObjectReference(IDENTITY, low),
            ))
        }

        val locked = sicht.calls.filter { it.operation == "get" }
        assertEquals(listOf(low, high).map { listOf(RecordValue.Uuid(it)) }, locked.map { it.key })
        assertEquals(setOf(ASSIGNMENTS to LockMode.EXCLUSIVE), locked.map { it.table to it.lock }.toSet())
    }

    /**
     * Mit der Anlage einer Identität entsteht in derselben Transaktion ihr Datensatz des Lebenszyklus, ohne andere
     * Angabe im Zustand `ACTIVE`; die Anlage einer Einheit schreibt keinen.
     *
     * @spec SPEC-224 Nr. 2
     * @spec SPEC-341 Nr. 1 c)
     */
    @Test
    fun `die Anlage einer Identität schreibt ihren Datensatz des Lebenszyklus`() {
        val identity = instance(IDENTITY)
        val unit = instance(ORG_UNIT)
        applied(MutationChange(objects = listOf(PlannedObjectChange(null, identity), PlannedObjectChange(null, unit))))

        assertEquals(DirectoryState.ACTIVE, welt.tx { welt.directory.lifecycle(it, welt.tenant, identity.id) }?.state)
        assertNull(welt.tx { welt.directory.lifecycle(it, welt.tenant, unit.id) })
    }

    /**
     * Entsteht eine Relation, während eine beteiligte Identität `DISABLED` mit `LEFT` oder `DELETED` ist, schreibt die
     * Transaktion je solcher Identität den Ruheeintrag mit den Personen der beteiligten Identitäten und dem Zeitpunkt
     * der Uhr. Eine Identität in `ACTIVE`, `PLANNED` oder `DISABLED` mit `SECURITY_HOLD` bzw. `TEMPORARY_ABSENCE`
     * erhält keinen Eintrag; ebenso keine entfernte Relation, keine Zuordnung `role_assignment` und kein `account_of`.
     *
     * @spec SPEC-340 Nr. 1
     * @spec SPEC-340 Nr. 2
     * @spec LH-FA-32 Baustein der ruhenden Beziehungen: Entstehen eines Ruheeintrags
     */
    @Test
    fun `eine Relation zu einer ausgetretenen oder gelöschten Identität ruht ab ihrer Anlage`() {
        val left = welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.LEFT)
        val deleted = welt.identity(state = LifecycleState.DELETED, reason = LifecycleReason.LEFT)
        val active = welt.identity()
        val others = listOf(
            active, welt.identity(state = LifecycleState.PLANNED),
            welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.SECURITY_HOLD),
            welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.TEMPORARY_ABSENCE),
        )
        val probe = UUID.randomUUID()
        val toLeft = RelationRef("peer_link", active, left)
        val toDeleted = RelationRef("probe_link", probe, deleted)
        val none = others.map { RelationRef("probe_link", probe, it) } + listOf(
            RelationRef("role_assignment", left, UUID.randomUUID()), RelationRef("account_of", probe, deleted),
        )
        applied(MutationChange(
            addedRelations = listOf(toLeft, toDeleted) + none,
            removedRelations = listOf(RelationRef("probe_link", UUID.randomUUID(), left)),
        ))

        val written = entries().associateBy { it.uuid("identity_id") }
        assertEquals(setOf(left, deleted), written.keys)
        assertEntry(written.getValue(left), toLeft, listOf(active, left))
        assertEntry(written.getValue(deleted), toDeleted, listOf(deleted))
    }

    /**
     * Für die Relationen der Organisation `identity_unit` und `identity_manager` und jede nicht verwaltete Relation
     * entsteht der Ruheeintrag; eine andere verwaltete Relation erhält keinen. Bei `identity_responsible` gilt der
     * Eintrag allein der Verantwortlichen, nicht der Dienstidentität.
     *
     * @spec SPEC-340 Nr. 1 a)
     * @spec SPEC-340 Nr. 1 d)
     * @spec LH-FA-32 Baustein der ruhenden Beziehungen: Relationen mit Ruheeintrag
     */
    @Test
    fun `ruhen können Organisation, nicht verwaltete Relationen und die Verantwortliche`() {
        val left = welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.LEFT)
        val manager = welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.LEFT)
        val service = welt.identity(IdentityKind.SERVICE, LifecycleState.DISABLED, LifecycleReason.LEFT)
        val responsible = welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.LEFT)
        val unit = UUID.randomUUID()
        welt.responsible(service, responsible)
        val relations = listOf(
            RelationRef("identity_unit", left, unit), RelationRef("identity_manager", left, manager),
            RelationRef("managed_probe", left, UUID.randomUUID()), RelationRef(RESPONSIBLE, service, responsible),
        )
        applied(MutationChange(addedRelations = relations))

        val written = entries().map { it.uuid("identity_id") to it.text("relation_type_id") }.toSet()
        assertEquals(setOf(
            left to "identity_unit", left to "identity_manager", manager to "identity_manager",
            responsible to RESPONSIBLE,
        ), written)
        val people = entries().single { it.text("relation_type_id") == RESPONSIBLE }.fields.getValue(PARTIES)
        assertEquals(listOf(responsible.toString()), JsonReader.read((people as RecordValue.Json).value))
    }

    /**
     * Die Abweisung eines direkten Schreibversuchs auf eine Einheit oder eine Relation der Organisation ersetzt der
     * Teilnehmer durch `ORGANISATION_CHANGE`, auf `identity_responsible` durch `RESPONSIBLE_CHANGE`, je mit
     * `transition` `MANAGED_WRITE` und ohne Felder eines angestrebten Stands; Ergebnis, Code und Objektbezug bleiben.
     * Ein Entwurf zu einem anderen Typ bleibt unverändert.
     *
     * @spec SPEC-341 Nr. 3 b)
     * @spec SPEC-341 Nr. 1 c)
     */
    @Test
    fun `die Abweisung eines verwalteten Schreibversuchs erhält die Aktion seines Typs`() {
        fun draft(type: String) = AuditEventDraft(
            welt.tenant, UUID.randomUUID(), Actor("https://idp.example", "writer"), "OBJECT_CHANGE",
            ObjectRef("OBJECT", type, UUID.randomUUID().toString(), null), now, "corr", "REJECTED",
            "MANAGED_TYPE_WRITE_REJECTED",
        )
        fun rejected(event: AuditEventDraft) = welt.tx { participant.rejected(it, welt.tenant, event) }

        val expected = mapOf(
            ORG_UNIT to "ORGANISATION_CHANGE", "org_unit_parent" to "ORGANISATION_CHANGE",
            "identity_unit" to "ORGANISATION_CHANGE", "identity_manager" to "ORGANISATION_CHANGE",
            RESPONSIBLE to "RESPONSIBLE_CHANGE",
        )
        for ((type, action) in expected) {
            val event = draft(type)
            val result = rejected(event)
            assertEquals(action, result.action, type)
            assertEquals("MANAGED_WRITE", result.organisation?.transition, type)
            assertNull(result.organisation?.parentUnitId, type)
            assertNull(result.organisation?.managerId, type)
            assertNull(result.organisation?.responsibleId, type)
            assertEquals(event.copy(action = result.action, organisation = result.organisation), result, type)
        }
        val role = draft("role")
        assertEquals(role, rejected(role))
    }

    private fun assertEntry(entry: Record, relation: RelationRef, people: List<UUID>) {
        assertEquals(relation.relationTypeId, entry.text("relation_type_id"))
        assertEquals(relation.sourceId, entry.uuid("source_id"))
        assertEquals(relation.targetId, entry.uuid("target_id"))
        assertEquals(RecordValue.DateTime(now), entry.fields["since"])
        val parties = JsonReader.read((entry.fields.getValue(PARTIES) as RecordValue.Json).value) as List<*>
        assertTrue(parties.toSet() == people.map(UUID::toString).toSet() && parties.size == people.size, "$parties")
    }

    private companion object {
        const val IDENTITY = "identity"
        const val ORG_UNIT = "org_unit"
        const val RESPONSIBLE = "identity_responsible"
        const val ORG = "iam_org_revision"
        const val PRINCIPALS = PrincipalRecords.REVISION_TABLE
        const val SOURCES = RecordSourceAttributes.REVISION_TABLE
        const val ASSIGNMENTS = "iam_assignment_revision"
        const val PARTIES = "party_person_ids"
        val RELATIONS = mapOf(
            "identity_unit" to (IDENTITY to ORG_UNIT), "identity_manager" to (IDENTITY to IDENTITY),
            RESPONSIBLE to (IDENTITY to IDENTITY), "org_unit_parent" to (ORG_UNIT to ORG_UNIT),
            "role_assignment" to (IDENTITY to "role"), "account_of" to ("account" to IDENTITY),
            "probe_link" to ("probe" to IDENTITY), "peer_link" to (IDENTITY to IDENTITY),
            "managed_probe" to (IDENTITY to "probe"),
        )
        val MANAGED = setOf(
            "identity_unit", "identity_manager", RESPONSIBLE, "org_unit_parent", "role_assignment", "account_of",
            "managed_probe",
        )
    }
}
