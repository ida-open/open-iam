package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPortAccess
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
import io.github.pt9912.openiam.iam.domain.IdentityKind
import io.github.pt9912.openiam.iam.domain.IdentityLifecycle
import io.github.pt9912.openiam.iam.domain.LifecycleReason
import io.github.pt9912.openiam.iam.domain.LifecycleState
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue

/**
 * Aufbau des Mandanten [tenant], weiterer über [open], über die gebundenen Doubles von `RecordStore`, `RelationStore`,
 * `UnitOfWork` und `LookupKeyProvider`: der Zähler der Zuordnungen, die Zeitzone des Mandanten und der lesbare
 * Schlüssel `active`.
 * Identitäten entstehen als Datensatz des Lebenszyklus (SPEC-224 Nr. 1), Zuordnungen als Zeile nach SPEC-346 Nr. 1.
 * Die Relationsarten kommen aus [relation] und [relationAccess]: die der IAM-Typartefakte mit ihrer Kennzeichnung als
 * verwaltet (SPEC-253 Nr. 10 d)) und drei eines Typmoduls: `probe_link` (nicht verwaltet, Ziel `identity`), `peer_link`
 * (nicht verwaltet, beide Enden `identity`) und `managed_probe` (verwaltet, Quelle `identity`).
 * [lookupKeys] ersetzt den Port, den Auflösung und Ruhenssicht sehen; der Aufbau rechnet Schlüssel stets über [keys].
 */
internal class IdentityWelt(
    zone: String? = "UTC",
    lookupKeys: ((MemoryLookupKeys) -> LookupKeyProvider)? = null,
) {
    val tenant = TenantId("t-1")
    val unitOfWork = MemoryUnitOfWork(MemoryDatabase())
    val records = MemoryRecordStore(null, RecordDeclarations.load())
    val relations = MemoryRelationStore(null, declaredSourceTypes = mapOf("identity_responsible" to "identity"))
    val keys = MemoryLookupKeys(null)
    private val seen: LookupKeyProvider = lookupKeys?.invoke(keys) ?: keys
    val directory = RecordIdentityDirectory(records, relations)
    val principals = RecordPrincipalIdentity(records, directory, seen)
    val dormancy = RecordDormancy(records, seen, directory, Companion::relation, Companion::relationAccess)
    val standCauses = MemoryStandCauseStore()
    private val setupKeys = PrincipalKeys(keys)

    init {
        open(tenant, zone)
    }

    /** Legt in [tenantId] Schlüssel, Zähler der Zuordnungen und Zeitzone an, wie für [tenant] beim Aufbau. */
    fun open(tenantId: TenantId, zone: String? = "UTC") {
        keys.activate(tenantId, LookupPurpose.PRINCIPAL_LINK, ACTIVE_KEY)
        tx(tenantId) {
            records.insert(it, tenantId, PrincipalRecords.REVISION_TABLE, Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            if (zone != null) {
                records.insert(it, tenantId, "iam_tenant_time_zone", Record(mapOf("zone" to TypedValue.Text(zone))))
            }
        }
    }

    fun <T> tx(tenantId: TenantId = tenant, run: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenantId), run)

    fun identity(
        kind: IdentityKind = IdentityKind.PERSON,
        state: LifecycleState = LifecycleState.ACTIVE,
        reason: LifecycleReason? = null,
        id: UUID = UUID.randomUUID(),
        tenantId: TenantId = tenant,
    ): UUID {
        val everActive = state != LifecycleState.PLANNED
        tx(tenantId) {
            records.insert(it, tenantId, IdentityLifecycleRecorder.TABLE, IdentityLifecycleRecorder.record(
                IdentityLifecycle(id, kind, state, everActive, Instant.EPOCH, 1, reason),
            ))
        }
        return id
    }

    fun service(responsible: UUID?, tenantId: TenantId = tenant): UUID =
        identity(IdentityKind.SERVICE, tenantId = tenantId).also { service ->
            if (responsible != null) responsible(service, responsible, tenantId = tenantId)
        }

    fun responsible(
        service: UUID, target: UUID, relationId: UUID = UUID.randomUUID(), tenantId: TenantId = tenant,
    ) = tx(tenantId) {
        relations.insert(
            it, tenantId, RelationInstance(tenantId, relationId, "identity_responsible", service, target, 1),
            fixtureOperationCauses,
        )
    }

    fun exitDate(identity: UUID, date: LocalDate) = tx {
        val key = listOf<RecordValue>(TypedValue.Text(identity.toString()))
        val changes = Record(mapOf("exit_date" to RecordValue.Date(date)))
        assertTrue(records.update(it, tenant, IdentityLifecycleRecorder.TABLE, key, Record(emptyMap()), changes))
    }

    /** Zeile mit Aussteller und Kennung (SPEC-346 Nr. 1 c)), Suchschlüssel unter [ACTIVE_KEY]. */
    fun link(principal: Actor, identity: UUID, tenantId: TenantId = tenant): UUID {
        val link = UUID.randomUUID()
        tx(tenantId) {
            records.insert(it, tenantId, PrincipalRecords.TABLE, Record(PrincipalPair.records(principal).fields + mapOf(
                "link_id" to RecordValue.Uuid(link), "identity_id" to RecordValue.Uuid(identity),
                "version" to TypedValue.Integer(1), "key_id" to TypedValue.Text(ACTIVE_KEY),
                "principal_key" to TypedValue.Text(setupKeys.key(tenantId, principal, ACTIVE_KEY)),
            )))
        }
        return link
    }

    /**
     * Zeile ohne Aussteller und Kennung nach dem Löschen der Identität (SPEC-346 Nr. 1 c)): `personId` statt einer
     * vorhandenen Identität. [principalKey] ist sonst der Suchschlüssel unter [keyId]; [linkId] bestimmt die
     * Reihenfolge der Seiten.
     */
    fun detached(
        principal: Actor, personId: UUID, keyId: String = ACTIVE_KEY, principalKey: String? = null,
        linkId: UUID = UUID.randomUUID(),
    ) = tx {
        records.insert(it, tenant, PrincipalRecords.TABLE, Record(mapOf(
            "link_id" to RecordValue.Uuid(linkId), "identity_id" to RecordValue.Uuid(UUID.randomUUID()),
            "person_id" to RecordValue.Uuid(personId), "version" to TypedValue.Integer(1),
            "key_id" to TypedValue.Text(keyId),
            "principal_key" to TypedValue.Text(principalKey ?: setupKeys.key(tenant, principal, keyId)),
        )))
    }

    /** Ruheeintrag einer Stellung für [principal] unter [keyId] (SPEC-340 Nr. 2). */
    fun position(
        kind: DormantPosition, ref: String, principal: Actor, keyId: String = ACTIVE_KEY,
        entryId: UUID = UUID.randomUUID(), principalKey: String? = null,
    ) = tx {
        records.insert(it, tenant, RecordDormancy.TABLE, Record(mapOf(
            "entry_id" to RecordValue.Uuid(entryId), "identity_id" to RecordValue.Uuid(UUID.randomUUID()),
            "kind" to TypedValue.Text(kind.name), "ref" to TypedValue.Text(ref),
            "link_key" to TypedValue.Text("$kind/$ref/$entryId"), "key_id" to TypedValue.Text(keyId),
            "principal_key" to TypedValue.Text(principalKey ?: setupKeys.key(tenant, principal, keyId)),
            "party_person_ids" to RecordValue.Json("[]"), "since" to RecordValue.DateTime(Instant.EPOCH),
            "version" to TypedValue.Integer(1),
        )))
    }

    companion object {
        const val ACTIVE_KEY = "active"
        private const val IDENTITY = "identity"
        private const val ORG_UNIT = "org_unit"

        /** Quell- und Zieltyp je Relationsart. */
        val RELATIONS = mapOf(
            "identity_unit" to (IDENTITY to ORG_UNIT), "identity_manager" to (IDENTITY to IDENTITY),
            "identity_responsible" to (IDENTITY to IDENTITY), "org_unit_parent" to (ORG_UNIT to ORG_UNIT),
            "role_assignment" to (IDENTITY to "role"), "account_of" to ("account" to IDENTITY),
            "probe_link" to ("probe" to IDENTITY), "peer_link" to (IDENTITY to IDENTITY),
            "managed_probe" to (IDENTITY to "probe"),
        )
        private val MANAGED = RELATIONS.keys - setOf("probe_link", "peer_link")

        fun relation(relationTypeId: String): RegisteredRelation? = RELATIONS[relationTypeId]?.let { (source, target) ->
            RegisteredRelation(source, RelationDefinition(relationTypeId, target, 0, null))
        }

        fun relationAccess(typeId: String, relationTypeId: String): RelationPortAccess? =
            RelationPortAccess(managed = relationTypeId in MANAGED)
                .takeIf { RELATIONS[relationTypeId]?.first == typeId }

        fun rejected(code: ErrorCode, run: () -> Unit) =
            assertEquals(code, assertThrows(BlfException::class.java) { run() }.code)
    }
}
