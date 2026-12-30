package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceAttributes
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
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
import org.junit.jupiter.api.assertThrows

/**
 * [IdentityMutationParticipant] über die gebundenen Doubles ([IdentityWelt]) und eine [RecordSicht], die Sperren und
 * Schreibvorgänge festhält. Der Katalog nennt die Relationsarten von [IdentityWelt].
 */
class MutationParticipantTest {
    private val now = Instant.parse("2099-12-13T08:00:00Z")
    private val welt = IdentityWelt()
    private val sicht = RecordSicht(welt.records)
    private val observedRelationAccess = mutableListOf<String>()
    private val catalog = object : CatalogView {
        override fun snapshot(typeId: String) = null
        override fun relation(relationTypeId: String) = IdentityWelt.relation(relationTypeId)
    }
    private val participant = IdentityMutationParticipant(
        sicht, welt.directory, DormantRelationWriter(sicht, welt.standCauses, catalog),
        RecordAssignmentRevision(sicht), catalog,
        { typeId, relationTypeId ->
            observedRelationAccess += relationTypeId
            IdentityWelt.relationAccess(typeId, relationTypeId)
        }, Clock { now }, welt.standCauses,
    )

    private fun lock(targets: MutationTargets) = welt.tx { participant.lock(it, welt.tenant, targets) }

    private val fixtureCorrelation = "00000000-0000-0000-0000-000000000001"

    private fun applied(change: MutationChange, causes: CauseSet = fixtureOperationCauses) =
        welt.tx { participant.applied(it, welt.tenant, change, causes, fixtureCorrelation) }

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
     * Der Teilnehmer sperrt und erhöht den Organisationszähler für den Anlageanlass bereits in `lock`.
     * `applied` lässt seine drei Mandantenzähler danach bestehen.
     *
     * @spec SPEC-337 Nr. 4, Organisationszähler für den Anlageanlass
     * @spec SPEC-341 Nr. 1 c), Schreibwirkung des Teilnehmers in lock
     */
    @Test
    fun `die Anlage einer Einheit erhöht den Organisationszähler in lock`() {
        val unit = instance(ORG_UNIT)
        welt.tx { tx ->
            participant.lock(tx, welt.tenant, MutationTargets(ORG_UNIT, createsObject = true))
            assertEquals(listOf(
                RecordSicht.Call("get", ORG, emptyList(), LockMode.EXCLUSIVE),
                RecordSicht.Call("insertIfAbsent", ORG, emptyList(), null),
            ), sicht.calls)
            assertEquals(1L, revision(tx, ORG))
            val creation = MutationChange(objects = listOf(PlannedObjectChange(null, unit, emptyMap())))
            participant.applied(tx, welt.tenant, creation, fixtureOperationCauses, fixtureCorrelation)
        }

        assertEquals(2, sicht.calls.size)
        assertEquals(listOf(1L, 0L, null), tenantRevisions())
        assertNull(revision(ASSIGNMENTS, unit.id))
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

        applied(MutationChange(objects = listOf(PlannedObjectChange(unit, null, emptyMap()))))

        raised(1, revision(ORG))
        assertNull(revision(ASSIGNMENTS, unit.id))
    }

    /**
     * Der eindeutig typisierte Löschanlass erhöht die drei Mandantenzähler vor dem Lesen. Das Delta mit
     * entfernten Organisations- und Verantwortungsrelationen erhöht diese Zeilen kein zweites Mal.
     *
     * @spec SPEC-341 Nr. 1 c), Reihenfolge und einmalige Erhöhung der drei Mandantenzähler vor dem Lesen
     * @spec SPEC-362 Nr. 4, ausschließliche Erhöhung des Quellenzählers beim Löschanlass
     */
    @Test
    fun `das Löschen einer Identität sperrt und erhöht Organisations- und Zuordnungszähler`() {
        val objects = MemoryObjectStore(null)
        val identity = instance(IDENTITY)
        val second = instance(IDENTITY)
        welt.tx { tx -> listOf(identity, second).forEach { objects.insertFixture(tx, welt.tenant, it) } }
        for ((i, target) in listOf(identity, second).withIndex()) {
            sicht.calls.clear()
            welt.tx { tx ->
                participant.lock(tx, welt.tenant, MutationTargets(IDENTITY, deletesObject = true))
                val next = i.toLong() + 1
                assertEquals(listOf(next, next, next), TENANT_REVISIONS.map { revision(tx, it) })
                assertEquals(
                    expectedDeletionWrites(if (i == 0) "insertIfAbsent" else "update"),
                    sicht.calls,
                )
                val before = checkNotNull(objects.find(tx, welt.tenant, IDENTITY, target.id, true))
                assertTrue(objects.delete(tx, welt.tenant, IDENTITY, target.id, before.version))
                val relations = listOf(
                    RelationRef("identity_unit", before.id, UUID.randomUUID()),
                    RelationRef(RESPONSIBLE, UUID.randomUUID(), before.id),
                )
                participant.applied(tx, welt.tenant, MutationChange(
                    objects = listOf(PlannedObjectChange(before, null, emptyMap())), removedRelations = relations,
                ), fixtureOperationCauses, fixtureCorrelation)
                assertEquals(listOf(next, next, next), TENANT_REVISIONS.map { revision(tx, it) })
                assertEquals(expectedDeletionWrites(if (i == 0) "insertIfAbsent" else "update"),
                    sicht.calls.filter { it.table in TENANT_REVISIONS })
            }
            assertEquals(1L, revision(ASSIGNMENTS, target.id))
        }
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
        applied(MutationChange(objects = listOf(PlannedObjectChange(instance(ORG_UNIT, unit), null, emptyMap()))))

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
     * Der Endpunkthook sperrt je Identität unter den Endpunkten den Zähler `assignmentRevision` ausschließlich,
     * einmal und in vorzeichenloser Reihenfolge.
     *
     * @spec SPEC-341 Nr. 1 c), Erwerb der Endpunktsperren im Identitätsteilnehmer
     */
    @Test
    fun `der Endpunkthook sperrt allein die Zähler der Identitäten in vorzeichenloser Reihenfolge`() {
        val low = UUID.fromString("7fffffff-0000-4000-8000-000000000001")
        val high = UUID.fromString("80000000-0000-4000-8000-000000000002")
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
        applied(
            MutationChange(
                objects = listOf(
                    PlannedObjectChange(null, identity, emptyMap()), PlannedObjectChange(null, unit, emptyMap()),
                ),
            ),
        )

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
     * Die Kantenmenge trägt schon die Urheber der Anlage. Der Ruheeintrag vereinigt die des Aufrufs dazu; an der
     * Relation zu einer aktiven Identität entsteht keiner, und ihre Kantenmenge bleibt.
     *
     * @spec SPEC-402 Nr. 7 b) (2) Ruheeintrag bei Anlage einer Relation
     */
    @Test
    fun `der Ruheeintrag einer neuen Relation vereinigt die Urheber des Aufrufs in ihre Kantenmenge`() {
        val left = welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.LEFT)
        val deleted = welt.identity(state = LifecycleState.DELETED, reason = LifecycleReason.LEFT)
        val relations = listOf(left, deleted, welt.identity()).map { RelationRef("peer_link", welt.identity(), it) }
        val stands = relations.map { StandKey.Edges(IDENTITY, it.sourceId, it.relationTypeId) }
        val creation = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN), setOf(ActorRecord("https://idp.example", "anlage")))
        val call = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "aufruf")))
        fun causes() = welt.tx { tx -> stands.map { welt.standCauses.read(tx, welt.tenant, it, null) } }
        welt.tx { tx -> stands.forEach { welt.standCauses.unite(tx, welt.tenant, it, creation) } }
        val before = causes()

        applied(MutationChange(addedRelations = relations), call)

        assertEquals(setOf(left, deleted), entries().map { it.uuid("identity_id") }.toSet())
        val united = before.map { CauseSet.of(it.origins + call.origins, it.actors + call.actors, it.unknown) }
        assertEquals(listOf(united[0], united[1], before[2]), causes())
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
            val relationType = result.organisation?.relationTypeId
            val unitId = result.organisation?.unitId
            if (type == ORG_UNIT) {
                assertNull(relationType, type)
                unitId?.let { assertEquals(event.objectRef.id, it.toString(), type) }
            } else {
                relationType?.let { assertEquals(type, it, type) }
                assertNull(unitId, type)
            }
            assertNull(result.organisation?.identityId, type)
            assertNull(result.organisation?.linkSourceId, type)
            assertNull(result.organisation?.linkTargetId, type)
            assertNull(result.organisation?.parentUnitId, type)
            assertNull(result.organisation?.managerId, type)
            assertNull(result.organisation?.responsibleId, type)
            assertEquals(event.copy(action = result.action, organisation = result.organisation), result, type)
        }
        val role = draft("role")
        assertEquals(role, rejected(role))
    }

    /** @spec SPEC-341 Nr. 1 c), Tenant-Grenze der Audit-Umformung des Identitätsmoduls */
    @Test
    fun `der Audit-Teilnehmer prüft den Tenant auch ohne Schreibzugriff`() {
        fun draft(type: String) = AuditEventDraft(
            welt.tenant, UUID.randomUUID(), Actor("https://idp.example", "writer"), "OBJECT_CHANGE",
            ObjectRef("OBJECT", type, UUID.randomUUID().toString(), null), now, "corr", "REJECTED",
            "MANAGED_TYPE_WRITE_REJECTED",
        )
        for (type in listOf(ORG_UNIT, "role")) {
            for (scope in listOf(TransactionScope.Tenant(TenantId("foreign")), TransactionScope.Installation)) {
                assertThrows<ScopeViolation> {
                    welt.unitOfWork.execute(scope) { participant.rejected(it, welt.tenant, draft(type)) }
                }
            }
        }
        assertTrue(sicht.calls.isEmpty())
    }

    /** @spec SPEC-340 Nr. 1 a) und Absatz nach d), Anlage einer Relation zu einer bereits ausgetretenen Identität */
    @Test
    fun `eine neue deklarierte unverwaltete Relation zu einer bereits ausgetretenen Identität ruht`() {
        val left = welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.LEFT)
        val ordinary = RelationRef("probe_link", UUID.randomUUID(), left)
        val undeclared = RelationRef("undeclared", UUID.randomUUID(), left)
        val managed = RelationRef("managed_probe", left, UUID.randomUUID())
        val system = RelationRef("account_of", UUID.randomUUID(), left)

        applied(MutationChange(addedRelations = listOf(ordinary, undeclared, managed, system)))

        assertEntry(entries().single(), ordinary, listOf(left))
        assertEquals(listOf("probe_link", "managed_probe"), observedRelationAccess)
    }

    /**
     * Je Relationsart, auch einer unbekannten, und je Zustand der Identität an Quelle oder Ziel: Die Ruhenssicht nennt
     * vor der Änderung genau die Relationen, für die der Teilnehmer danach einen Eintrag schreibt.
     *
     * @spec SPEC-341 Nr. 1 f) eine noch nicht bestehende Beziehung, deren Anlage einen Ruheeintrag schreibt
     * @spec SPEC-340 Nr. 1
     */
    @Test
    fun `die Ruhenssicht nennt vorher genau die Relationen, die ab ihrer Anlage ruhen`() {
        val states = listOf(LifecycleState.ACTIVE to null, LifecycleState.PLANNED to null) +
            LifecycleReason.entries.map { LifecycleState.DISABLED to it } +
            (LifecycleState.DELETED to LifecycleReason.LEFT)
        val relations = states.flatMap { (state, reason) ->
            (IdentityWelt.RELATIONS.keys + "undeclared").flatMap { type ->
                val end = welt.identity(state = state, reason = reason)
                val other = welt.identity()
                listOf(RelationRef(type, end, other), RelationRef(type, other, end))
            }
        }
        val before = welt.tx { welt.dormancy.restricted(it, welt.tenant, relations) }

        applied(MutationChange(addedRelations = relations))

        val written = entries().map {
            RelationRef(it.text("relation_type_id"), it.uuid("source_id"), it.uuid("target_id"))
        }.toSet()
        assertEquals(relations.map { it in written }, before)
        assertEquals(setOf(false, true), before.toSet())
    }

    /**
     * @spec SPEC-341 Nr. 9 und Nr. 11 b), Zählerschreibung je benannter Identität in vorzeichenloser UUID-Reihenfolge
     */
    @Test
    fun `advance schreibt tatsächliche Revisionen genau einmal in vorzeichenloser Reihenfolge`() {
        val low = UUID.fromString("7fffffff-0000-4000-8000-000000000001")
        val high = UUID.fromString("80000000-0000-4000-8000-000000000002")
        val assignment = RecordAssignmentRevision(sicht)
        welt.tx { assignment.advance(it, welt.tenant, listOf(high)) }
        sicht.calls.clear()

        welt.tx { assignment.advance(it, welt.tenant, listOf(high, low, high)) }

        assertEquals(listOf(
            RecordSicht.Call("get", ASSIGNMENTS, listOf(RecordValue.Uuid(low)), LockMode.EXCLUSIVE),
            RecordSicht.Call("insertIfAbsent", ASSIGNMENTS, emptyList(), null),
            RecordSicht.Call("get", ASSIGNMENTS, listOf(RecordValue.Uuid(high)), LockMode.EXCLUSIVE),
            RecordSicht.Call("update", ASSIGNMENTS, listOf(RecordValue.Uuid(high)), null),
        ), sicht.calls)
        assertEquals(1L, revision(ASSIGNMENTS, low))
        assertEquals(2L, revision(ASSIGNMENTS, high))
    }

    /**
     * Das Testskript übergibt den Löschanlass an den Teilnehmer und hält den Wiederholungsschlüssel im Befehlsspeicher.
     * Ein Abbruch im Skript lässt die frühen Zählererhöhungen in der gebundenen Transaktion zurückrollen.
     *
     * @spec SPEC-362 Nr. 4, Quellenzähler des Löschanlasses
     * @spec SPEC-441 Nr. 2 a), Rücknahme der Zählerschreibungen
     */
    @Test
    fun `isolierte Löschung schreibt keine Zähler bei Abweisung Rücknahme und Replay`() {
        val objects = MemoryObjectStore(null)
        val commands = MemoryCommandStore(null)
        val identity = instance(IDENTITY)
        val key = CommandKey(welt.tenant, CommandCaller.Principal("https://idp.example", "writer"), "delete", "one")
        welt.tx { objects.insertFixture(it, welt.tenant, identity) }

        fun delete(refusal: Boolean = false, rollback: Boolean = false) = welt.tx { tx ->
            commands.lock(tx, welt.tenant, key)?.let { return@tx it.result }
            participant.lock(tx, welt.tenant, MutationTargets(IDENTITY, deletesObject = true))
            assertEquals(listOf(1L, 1L, 1L), TENANT_REVISIONS.map { revision(tx, it) })
            val stored = checkNotNull(objects.find(tx, welt.tenant, IDENTITY, identity.id, true))
            if (refusal) throw RefusedDeletion()
            assertTrue(objects.delete(tx, welt.tenant, IDENTITY, identity.id, stored.version))
            participant.applied(tx, welt.tenant,
                MutationChange(objects = listOf(PlannedObjectChange(stored, null, emptyMap()))), fixtureOperationCauses, fixtureCorrelation)
            val result = "{}"
            commands.put(tx, welt.tenant, CommandRecord(key, now, "digest", null, emptyList(), result, emptyList()))
            if (rollback) throw RefusedDeletion()
            result
        }

        assertThrows<RefusedDeletion> { delete(refusal = true) }
        assertEquals(listOf(null, 0L, null), tenantRevisions())
        assertThrows<RefusedDeletion> { delete(rollback = true) }
        assertEquals(listOf(null, 0L, null), tenantRevisions())
        assertNull(revision(ASSIGNMENTS, identity.id))
        assertEquals("{}", delete())
        sicht.calls.clear()
        assertEquals("{}", delete())
        assertTrue(sicht.calls.isEmpty())
        assertEquals(listOf(1L, 1L, 1L), tenantRevisions())
        assertEquals(1L, revision(ASSIGNMENTS, identity.id))
    }

    /**
     * @spec SPEC-341 Nr. 1 c), geteilte Zählersperren vor dem Lesen der Schutzvorgaben
     */
    @Test
    fun `vor der Quellabfrage sperrt nur die Änderung beide bestehenden Vorgaben geteilt`() {
        val identity = welt.identity()
        val source = UUID.randomUUID()
        val sourceKey = RecordValue.Uuid(source)
        val configurationKey = listOf(sourceKey, TypedValue.Integer(1))
        welt.tx { tx ->
            welt.records.insert(tx, welt.tenant, "iam_source", Record(mapOf(
                "source_id" to sourceKey, "state" to TypedValue.Text("ACTIVE"),
                "effective_version" to TypedValue.Integer(1), "version" to TypedValue.Integer(1),
            )))
            welt.records.insert(tx, welt.tenant, "iam_source_configuration", Record(mapOf(
                "source_id" to sourceKey, "config_version" to TypedValue.Integer(1),
                "columns" to sourceColumns("mail"),
            )))
            welt.records.insert(tx, welt.tenant, "iam_source_link", Record(mapOf(
                "source_id" to sourceKey, "link_id" to RecordValue.Uuid(UUID.randomUUID()),
                "identity_id" to RecordValue.Uuid(identity), "key_id" to TypedValue.Text("k"),
                "correlation_mac" to TypedValue.Text("M".repeat(43)), "version" to TypedValue.Integer(1),
            )))
        }
        lock(MutationTargets(IDENTITY, createsObject = true))
        assertTrue(sicht.calls.isEmpty())
        val sources = RecordSourceAttributes(sicht)
        fun checkSource(attribute: String) = welt.tx { tx ->
            sicht.calls.clear()
            participant.lock(tx, welt.tenant, MutationTargets(IDENTITY))
            assertEquals(setOf(attribute), sources.led(tx, welt.tenant, identity))
            assertEquals(listOf(
                RecordSicht.Call("get", PRINCIPALS, emptyList(), LockMode.SHARED),
                RecordSicht.Call("get", SOURCES, emptyList(), LockMode.SHARED),
                RecordSicht.Call("find", "iam_source_link", emptyList(), LockMode.NONE),
                RecordSicht.Call("get", "iam_source", listOf(sourceKey), LockMode.NONE),
                RecordSicht.Call("get", "iam_source_configuration", configurationKey, LockMode.NONE),
            ), sicht.calls)
        }

        checkSource("mail")
        welt.tx { tx ->
            advanceRevision(welt.records, tx, welt.tenant, SOURCES, emptyList())
            assertTrue(welt.records.update(tx, welt.tenant, "iam_source_configuration", configurationKey,
                Record(mapOf("columns" to sourceColumns("mail"))), Record(mapOf("columns" to sourceColumns("name")))))
        }
        checkSource("name")
        assertEquals(listOf(null, 0L, 1L), tenantRevisions())
    }

    private fun sourceColumns(attribute: String) =
        RecordValue.Json("[{\"attributeId\":\"$attribute\",\"led\":true}]")

    private fun expectedDeletionWrites(writeOperation: String) = TENANT_REVISIONS.flatMap { table ->
        val operation = if (table == PRINCIPALS) "update" else writeOperation
        listOf(RecordSicht.Call("get", table, emptyList(), LockMode.EXCLUSIVE),
            RecordSicht.Call(operation, table, emptyList(), null))
    }

    private fun tenantRevisions() = welt.tx { tx -> TENANT_REVISIONS.map { revision(tx, it) } }

    private fun revision(tx: Transaction, table: String): Long? =
        (welt.records.get(tx, welt.tenant, table, emptyList(), LockMode.NONE)?.fields?.get("revision")
            as TypedValue.Integer?)?.value

    private class RefusedDeletion : RuntimeException()

    /**
     * Der Teilnehmer erhält nach den Sperraufrufen ein bereits leeres Delta.
     *
     * @spec SPEC-341 Nr. 1 c), Zählersperren des Teilnehmers ohne Schreibwirkung des Deltas
     */
    @Test
    fun `Endpunktsperren für leeres Relationsdelta erhöhen keine Revision`() {
        val source = welt.identity()
        val target = welt.identity()
        welt.tx { tx ->
            participant.lock(tx, welt.tenant, MutationTargets(IDENTITY, setOf("identity_manager")))
            participant.lockBeforeObjects(tx, welt.tenant, listOf(
                MutationObjectReference(IDENTITY, source), MutationObjectReference(IDENTITY, target),
            ))
            participant.applied(tx, welt.tenant, MutationChange(), fixtureOperationCauses, fixtureCorrelation)
        }

        assertEquals(listOf(null, 0L, null), tenantRevisions())
        assertNull(revision(ASSIGNMENTS, source))
        assertNull(revision(ASSIGNMENTS, target))
        assertTrue(sicht.calls.all { it.operation == "get" })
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
        val TENANT_REVISIONS = listOf(ORG, PRINCIPALS, SOURCES)
    }
}
