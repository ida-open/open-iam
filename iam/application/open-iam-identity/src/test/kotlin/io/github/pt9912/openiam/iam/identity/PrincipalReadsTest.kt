package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryLookupKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.domain.IdentityLifecycle
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * [RecordPrincipalIdentity] und [RecordDormancy] über den gebundenen Doubles von `RecordStore`, `RelationStore`,
 * `UnitOfWork` und `LookupKeyProvider`; die Tabellen kommen aus der Schemaressource des Moduls. Identitäten entstehen
 * als Datensatz des Lebenszyklus wie bei der Anlage über die Objektports.
 */
class PrincipalReadsTest {
    private val now = Instant.parse("2099-12-11T00:00:00Z")
    private val principal = Actor("https://idp.example", "a-person")
    private val unitOfWork = MemoryUnitOfWork(MemoryDatabase())
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val keys = MemoryLookupKeys(null)
    private val directory = RecordIdentityDirectory(records, MemoryRelationStore(null))
    private val principals = RecordPrincipalIdentity(records, directory, keys)
    private val dormancy = dormancy(keys)
    private val withoutKeys = dormancy(MemoryLookupKeys(null))
    private val principalKeys = PrincipalKeys(keys)

    /**
     * Vorbedingung: der Principal hängt an `first`; Ruheeinträge der Stellung `role-a` mit seinem Schlüssel, der
     * Stellung `role-c` mit seinem Schlüssel unter `active` (vordere `entry_id`) und einem unter dem nicht lesbaren
     * Schlüssel `retired` und einer der Relation `first → second`. Ausgeführt: Umhängen der Zuordnung auf `second`,
     * dann `actorRecord`, `restricted` und `isDormant`. Folge: die Zuordnung zeigt auf `second`, `restricted`
     * antwortet je Eingabe in deren Reihenfolge, `role-a` ist für den Principal ruhend, eine andere Stellung nicht und
     * für einen anderen Principal nicht; `role-c` ergibt `PRINCIPAL_KEY_UNAVAILABLE`, obwohl der Eintrag unter
     * `active` passt, und ohne lesbaren Schlüssel des Mandanten ebenso.
     */
    @Test
    fun `Ruhenssicht bewahrt die Stellung nach dem Umhängen und liefert Relationen in Eingabereihenfolge`() {
        val tenant = tenant("tenant-dormancy", zone = "UTC")
        val first = identity(tenant)
        val second = identity(tenant)
        val link = seedLink(tenant, first)
        val relation = RelationRef("identity_responsible", first, second)
        val reversed = RelationRef("identity_responsible", second, first)
        seedDormancy(tenant, first, relation)
        assertTrue(reassign(tenant, link, second))
        tx(tenant) {
            assertEquals(second, principals.actorRecord(it, tenant, principal, now).identityId)
            assertEquals(listOf(false, true, true, false), dormancy.restricted(
                it, tenant, listOf(reversed, relation, relation, reversed),
            ))
            assertTrue(dormancy.isDormant(it, tenant, DormantPosition.ROLE_OWNER, "role-a", principal))
            assertFalse(dormancy.isDormant(it, tenant, DormantPosition.ROLE_OWNER, "role-b", principal))
            assertFalse(dormancy.isDormant(
                it, tenant, DormantPosition.ROLE_OWNER, "role-a", Actor("https://idp.example", "another-person"),
            ))
            rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) {
                dormancy.isDormant(it, tenant, DormantPosition.ROLE_OWNER, "role-c", principal)
            }
            rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) {
                withoutKeys.isDormant(it, tenant, DormantPosition.ROLE_OWNER, "role-a", principal)
            }
        }
    }

    /**
     * Vorbedingung: ein Mandant ohne Datensatz in `iam_tenant_time_zone`, der Principal hängt an einer aktiven Person.
     * Ausgeführt: `resolve` mit dieser Person als behaupteter Identität. Folge: `PERSISTENCE_UNAVAILABLE`.
     */
    @Test
    fun `Principal-Auflösung verlangt die erfasste Mandantenzeitzone`() {
        val tenant = tenant("tenant-without-zone", zone = null)
        val person = identity(tenant)
        seedLink(tenant, person)
        tx(tenant) {
            rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) {
                principals.resolve(it, tenant, principal, person.toString(), now)
            }
        }
    }

    @Test
    fun `das Double lädt die Schemaressource des Moduls mit den vier Einzelsatz-Tabellen`() {
        val tables = RecordDeclarations.load().tables
        val single = listOf(
            "iam_org_revision", PrincipalRecords.REVISION_TABLE, "iam_tenant_time_zone", "iam_source_revision",
        )
        single.forEach { assertEquals(emptyList<String>(), tables.getValue(it).key, it) }
    }

    private fun dormancy(lookupKeys: MemoryLookupKeys) =
        RecordDormancy(records, lookupKeys, directory, IdentityWelt::relation, IdentityWelt::relationAccess)

    private fun tenant(id: String, zone: String?): TenantId = TenantId(id).also { tenant ->
        keys.activate(tenant, LookupPurpose.PRINCIPAL_LINK, "active")
        tx(tenant) {
            records.insert(it, tenant, PrincipalRecords.REVISION_TABLE, Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            if (zone != null) {
                records.insert(it, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to TypedValue.Text(zone))))
            }
        }
    }

    private fun identity(tenant: TenantId): UUID = UUID.randomUUID().also { id ->
        tx(tenant) {
            records.insert(it, tenant, IdentityLifecycleRecorder.TABLE,
                IdentityLifecycleRecorder.record(IdentityLifecycle.createdViaObjectPorts(id, now)))
        }
    }

    private fun seedLink(tenant: TenantId, identity: UUID): UUID {
        val link = UUID.randomUUID()
        tx(tenant) {
            records.insert(it, tenant, PrincipalRecords.TABLE, Record(PrincipalPair.records(principal).fields + mapOf(
                "link_id" to RecordValue.Uuid(link), "identity_id" to RecordValue.Uuid(identity),
                "version" to TypedValue.Integer(1), "key_id" to TypedValue.Text("active"),
                "principal_key" to TypedValue.Text(principalKeys.key(tenant, principal, "active")),
            )))
        }
        return link
    }

    private fun seedDormancy(tenant: TenantId, identity: UUID, relation: RelationRef) = tx(tenant) { tx ->
        val common = mapOf(
            "identity_id" to RecordValue.Uuid(identity), "party_person_ids" to RecordValue.Json("[]"),
            "since" to RecordValue.DateTime(now), "version" to TypedValue.Integer(1),
        )
        records.insert(tx, tenant, RecordDormancy.TABLE, Record(common + mapOf(
            "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "kind" to TypedValue.Text("ROLE_OWNER"),
            "ref" to TypedValue.Text("role-a"), "link_key" to TypedValue.Text("role-entry"),
            "key_id" to TypedValue.Text("active"),
            "principal_key" to TypedValue.Text(principalKeys.key(tenant, principal, "active")),
        )))
        records.insert(tx, tenant, RecordDormancy.TABLE, Record(common + mapOf(
            "entry_id" to RecordValue.Uuid(UUID(0, 1)), "kind" to TypedValue.Text("ROLE_OWNER"),
            "ref" to TypedValue.Text("role-c"), "link_key" to TypedValue.Text("readable-entry"),
            "key_id" to TypedValue.Text("active"),
            "principal_key" to TypedValue.Text(principalKeys.key(tenant, principal, "active")),
        )))
        records.insert(tx, tenant, RecordDormancy.TABLE, Record(common + mapOf(
            "entry_id" to RecordValue.Uuid(UUID(0, 2)), "kind" to TypedValue.Text("ROLE_OWNER"),
            "ref" to TypedValue.Text("role-c"), "link_key" to TypedValue.Text("retired-entry"),
            "key_id" to TypedValue.Text("retired"), "principal_key" to TypedValue.Text("unreadable"),
        )))
        records.insert(tx, tenant, RecordDormancy.TABLE, Record(common + mapOf(
            "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "kind" to TypedValue.Text("RELATION"),
            "relation_type_id" to TypedValue.Text(relation.relationTypeId),
            "link_key" to TypedValue.Text("relation-entry"),
            "source_id" to RecordValue.Uuid(relation.sourceId), "target_id" to RecordValue.Uuid(relation.targetId),
        )))
    }

    private fun reassign(tenant: TenantId, link: UUID, target: UUID): Boolean = tx(tenant) {
        check(records.update(it, tenant, PrincipalRecords.REVISION_TABLE, emptyList(), Record(mapOf(
            "revision" to TypedValue.Integer(0),
        )), Record(mapOf("revision" to TypedValue.Integer(1)))))
        records.update(it, tenant, PrincipalRecords.TABLE, listOf(RecordValue.Uuid(link)), Record(emptyMap()),
            Record(mapOf("identity_id" to RecordValue.Uuid(target))))
    }

    private fun rejected(code: ErrorCode, run: () -> Unit) =
        assertEquals(code, assertThrows(BlfException::class.java) { run() }.code)

    private fun <T> tx(tenant: TenantId, run: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenant), run)
}
