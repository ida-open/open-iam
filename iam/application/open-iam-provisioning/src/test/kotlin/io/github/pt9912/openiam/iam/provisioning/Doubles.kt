package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.StandMember
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectStoreWrites
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.model.requireStoredObjectWrite
import io.github.pt9912.openiam.blf.model.storedObjectAfterWrite
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.DirectoryAssignee
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.api.WriteDecision
import java.time.Duration
import java.time.Instant
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random

/**
 * Feste Zufallsquelle für den Jitter: [fraction] in [0, 1] legt fest, wo im Band ±20 % die Wartezeit liegt (0 unterer
 * Rand, 0,5 Mitte, 1 oberer Rand); gelesen wird allein `nextDouble()`.
 */
class FixedRandom(private val fraction: Double) : Random() {
    /** Anzahl der Ziehungen; ein Übergang, der den Jitter rechnet, zieht genau einmal aus der übergebenen Quelle. */
    var draws = 0
        private set

    override fun nextBits(bitCount: Int): Int = 0

    override fun nextDouble(): Double {
        draws++
        return fraction
    }
}

/** Quelle in der Mitte des Bands: der Jitter ist 0, die Wartezeit der Basiswert. */
val NO_JITTER = FixedRandom(0.5)

class TestClock(var now: Instant = Instant.parse("2026-12-01T10:00:00Z")) : Clock {
    override fun now(): Instant = now

    fun advance(duration: Duration) {
        now = now.plus(duration)
    }
}

/** Eine Transaktion zur Zeit; eine Ausnahme aus `work` stellt den Stand davor wieder her. */
internal val fixtureOperationCauses = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

class MemoryUnitOfWork(private val stores: List<Snapshottable>) : UnitOfWork {
    /** Läuft nach jeder bestätigten Transaktion. */
    var committed: () -> Unit = {}

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        val result = transaction(scope, work)
        committed()
        return result
    }

    private fun <T> transaction(scope: TransactionScope, work: (Transaction) -> T): T = synchronized(this) {
        val restore = stores.map { it.snapshot() }
        try {
            work(object : Transaction {
                override val scope = scope
            })
        } catch (failure: Throwable) {
            restore.forEach { it() }
            throw failure
        }
    }
}

/**
 * Rechtezähler des Falls: `ADVANCE` erhöht den Stand des Mandanten. [onLock] läuft bei jeder Anforderung mit ihrer Art,
 * vor der Wirkung, etwa um eine Wartezeit an der Sperre zu stellen.
 */
class MemoryCounters : CounterStore, Snapshottable {
    var onLock: (CounterMode) -> Unit = {}
    private var rights = mutableMapOf<TenantId, Long>()

    override fun snapshot(): () -> Unit {
        val copy = rights.toMutableMap()
        return { rights = copy }
    }

    override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
        check(tx.scope == TransactionScope.Tenant(tenantId) && counter == CounterKey.Rights && expected == null)
        onLock(mode)
        if (mode == CounterMode.ADVANCE) rights[tenantId] = rights(tenantId) + 1
        return rights(tenantId)
    }

    fun rights(tenantId: TenantId): Long = rights[tenantId] ?: 0

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("kein Tilgungsfall")
}

/** Ein Verzeichnis, in dem die genannten Mandanten `ACTIVE` sind, für die Fälle, die den Zustand nicht prüfen. */
fun activeTenants(first: TenantId, second: TenantId? = null) =
    MemoryTenantRegistry(*listOfNotNull(first, second).map { Tenant(it, TenantState.ACTIVE, 1,
        Instant.EPOCH) }.toTypedArray())

/** Mandantensätze des Falls; `list` liefert die im Zustand, ohne Zustand alle, aufsteigend nach Kennung (SPEC-441 Nr. 3). */
class MemoryTenantRegistry(vararg initial: Tenant) : TenantRegistry {
    private val stored = initial.associateBy { it.tenantId }.toMutableMap()

    override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) = stored[tenantId]

    override fun insert(tx: Transaction, tenant: Tenant) {
        stored[tenant.tenantId] = tenant
    }

    override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean {
        if (stored[tenant.tenantId]?.version != expectedVersion) return false
        stored[tenant.tenantId] = tenant
        return true
    }

    override fun list(tx: Transaction, state: TenantState?) =
        stored.values.filter { state == null || it.state == state }.sortedBy { it.tenantId.value }
}

/** Suchschlüssel des Falls: HMAC-SHA-256 unter einem festen Schlüssel je `keyId`; nicht [available] wirft jeder Aufruf. */
class FakeLookupKeys(vararg keyIds: String) : LookupKeyProvider {
    private val ids = keyIds.toMutableSet()
    var available = true

    /** Ohne [keyId] ist er nicht lesbar, die übrigen bleiben es. */
    fun remove(keyId: String) {
        ids -= keyId
    }

    fun restore(keyId: String) {
        ids += keyId
    }

    override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String = readableKeyIds(tenantId, purpose).first()

    override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String> {
        check(available && purpose == LookupPurpose.ACCOUNT_EXEMPTION) { "Verwahrung nicht erreichbar" }
        return ids.toList()
    }

    /** Läuft zu Beginn jedes `mac`, etwa um die Uhr vorzustellen. */
    var onMac: () -> Unit = {}

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        onMac()
        check(available && keyId in ids) { "Schlüssel nicht lesbar" }
        return hmac(keyId, input)
    }

    companion object {
        fun hmac(keyId: String, input: ByteArray): ByteArray = Mac.getInstance("HmacSHA256")
            .apply { init(SecretKeySpec("schluessel-$keyId".toByteArray(), "HmacSHA256")) }.doFinal(input)
    }
}

/** Ein Aufruf von `PROVISIONING_ORDER` für einen Mandanten. */
fun IamBackgroundWorkPort.runProvisioning(tenantId: TenantId): WorkResult =
    runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenantId))

/** `snapshot` liefert die Funktion, die den Stand dieses Augenblicks wiederherstellt. */
fun interface Snapshottable {
    fun snapshot(): () -> Unit
}

/** Datensätze mit den Schlüsseln und Indizes, die die Tabellen des Moduls deklarieren. */
class MemoryRecordStore : RecordStore, Snapshottable {
    private val keys = mapOf(
        ProvisioningRecords.ORDER_TABLE to listOf("order_id"),
        ProvisioningRecords.PAIR_TABLE to listOf("target_id", "subject_id"),
        ProvisioningRecords.CREATION_TABLE to listOf("target_id", "object_id"),
        RecordAccountExemptions.TABLE to listOf("exemption_id"),
    )
    private val indexes = mapOf(
        ProvisioningRecords.DUE_INDEX to listOf("state", "next_run_at"),
        "iam_provisioning_order_subject_id" to listOf("subject_id"),
        "iam_target_pair_subject_id" to listOf("subject_id"),
        "iam_account_exemption_account_mac" to listOf("target_id", "key_id", "account_mac"),
    )
    private var rows = mutableMapOf<Triple<TenantId, String, List<RecordValue>>, Record>()

    override fun snapshot(): () -> Unit {
        val copy = rows.toMap()
        return { rows = copy.toMutableMap() }
    }

    fun all(tenantId: TenantId, table: String): List<Record> = rows.filterKeys { it.first == tenantId && it.second == table }.values.toList()

    override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode): Record? =
        rows[Triple(requireNotNull(tenantId), table, key)]

    override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
        val key = Triple(requireNotNull(tenantId), table, keys.getValue(table).map { record.fields.getValue(it)!! })
        check(key !in rows) { "primary_key" }
        rows[key] = record
    }

    /** Jedes `update`, dessen Änderung diese Funktion mit einer Ausnahme beantwortet, scheitert damit. */
    var failUpdateWhen: (Record) -> RuntimeException? = { null }

    override fun update(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record, changes: Record): Boolean {
        failUpdateWhen(changes)?.let { throw it }
        val id = Triple(requireNotNull(tenantId), table, key)
        val current = rows[id] ?: return false
        if (expected.fields.any { (column, value) -> current.fields[column] != value }) return false
        rows[id] = Record(current.fields + changes.fields)
        return true
    }

    override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
        throw UnsupportedOperationException()

    override fun delete(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
    ): Boolean {
        val id = Triple(requireNotNull(tenantId), table, key)
        val current = rows[id] ?: return false
        if (expected.fields.any { (column, value) -> current.fields[column] != value }) return false
        rows.remove(id)
        return true
    }

    override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long =
        throw UnsupportedOperationException()

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        throw UnsupportedOperationException()

    override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
        val columns = query.index?.let(indexes::getValue) ?: keys.getValue(table)
        val hits = all(requireNotNull(tenantId), table).filter { record ->
            query.equals.withIndex().all { (i, value) -> record.fields[columns[i]] == value } &&
                (query.to == null || compare(record.fields[columns[query.equals.size]], query.to!!.value).let { if (query.to!!.inclusive) it <= 0 else it < 0 })
        }
        return RecordPage(hits.take(query.limit))
    }

    private fun compare(a: RecordValue?, b: RecordValue): Int = when (a) {
        is TypedValue.Integer -> a.value.compareTo((b as TypedValue.Integer).value)
        is RecordValue.DateTime -> a.value.compareTo((b as RecordValue.DateTime).value)
        is TypedValue.Text -> a.value.compareTo((b as TypedValue.Text).value)
        else -> 1
    }
}

/** Audit-Schreiber, der die angefügten Ereignisse in der Reihenfolge des Anfügens hält; ein zurückgerollter Anfügevorgang verschwindet mit der Transaktion. */
class RecordingAuditWriter : AuditWriter, Snapshottable {
    var events = listOf<AuditEventDraft>()
        private set

    /** Jeder `append` scheitert mit dieser Ausnahme, bis sie `null` ist. */
    var failAppends: RuntimeException? = null

    override fun snapshot(): () -> Unit {
        val copy = events
        return { events = copy }
    }

    /** Das Anfügen eines Ereignisses scheitert mit der Ausnahme, die diese Funktion für es liefert. */
    var failOn: (AuditEventDraft) -> RuntimeException? = { null }

    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        failAppends?.let { throw it }
        events.firstNotNullOfOrNull(failOn)?.let { throw it }
        check(scope == tx.scope) { "Kette eines anderen Mandanten" }
        this.events = this.events + events
    }

    /** Die Ereignisse der Aktion [action]. */
    fun of(action: String) = events.filter { it.action == action }
}

/** Logger, der die Meldungen und Ausnahmen festhält. */
class RecordingLogger : System.Logger {
    data class Entry(val level: System.Logger.Level, val message: String, val thrown: Throwable?)

    val entries = mutableListOf<Entry>()

    override fun getName() = "test"

    override fun isLoggable(level: System.Logger.Level) = true

    override fun log(level: System.Logger.Level, bundle: java.util.ResourceBundle?, msg: String?, thrown: Throwable?) {
        entries += Entry(level, msg.orEmpty(), thrown)
    }

    override fun log(level: System.Logger.Level, bundle: java.util.ResourceBundle?, format: String?, params: Array<out Any?>?) {
        entries += Entry(level, format.orEmpty(), null)
    }
}

/** Ordnung der Kennung nach SPEC-441 Nr. 4 e): die vorzeichenlose Bytefolge der 16 Bytes, nicht `UUID.compareTo`. */
val UUID_BYTES: Comparator<UUID> = Comparator<UUID> { a, b ->
    java.lang.Long.compareUnsigned(a.mostSignificantBits, b.mostSignificantBits).takeIf { it != 0 }
        ?: java.lang.Long.compareUnsigned(a.leastSignificantBits, b.leastSignificantBits)
}

class MemoryRelationStore(private val standCauses: ProvisioningStandCauses = ProvisioningStandCauses()) :
    RelationStore, Snapshottable {
    private var relations = mutableListOf<RelationInstance>()

    override fun snapshot(): () -> Unit {
        val copy = relations.toList()
        val restoreCauses = standCauses.snapshot()
        return {
            relations = copy.toMutableList()
            restoreCauses()
        }
    }

    override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
        throw UnsupportedOperationException()

    override fun between(tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, targetId: UUID) =
        throw UnsupportedOperationException()

    override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
        relations += relation
        standCauses.unite(tx, tenantId, stand(relation), causes)
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = throw UnsupportedOperationException()

    override fun delete(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
        causes: CauseSet,
    ): Boolean {
        val stored = relations.singleOrNull { it.tenantId == tenantId && it.relationId == relationId &&
            it.relationTypeId == relationTypeId && it.version == expectedVersion } ?: return false
        relations.remove(stored)
        standCauses.unite(tx, tenantId, stand(stored), causes)
        return true
    }

    private fun stand(relation: RelationInstance): StandKey.Edges = StandKey.Edges(
        when (relation.relationTypeId) {
            "role_assignment" -> "role"
            "account_of" -> "account"
            else -> error("Relationsart im Auftrags-Testaufbau")
        }, relation.sourceId, relation.relationTypeId,
    )

    override fun byTarget(tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int): List<RelationInstance> =
        relations.filter {
            it.tenantId == tenantId && it.relationTypeId == relationTypeId && it.targetId == targetId && (after == null || UUID_BYTES.compare(it.relationId, after) > 0)
        }.sortedWith(compareBy(UUID_BYTES) { it.relationId }).take(limit)

    override fun bySource(tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int): List<RelationInstance> =
        relations.filter {
            it.tenantId == tenantId && it.relationTypeId == relationTypeId && it.sourceId == sourceId && (after == null || UUID_BYTES.compare(it.relationId, after) > 0)
        }.sortedWith(compareBy(UUID_BYTES) { it.relationId }).take(limit)
}

class ProvisioningStandCauses : StandCauseStore, Snapshottable {
    private var standCauses = mutableMapOf<Pair<TenantId, StandKey>, CauseSet>()

    override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet {
        val anchor = when (stand) {
            is StandKey.Position -> StandKey.Position(stand.typeId, stand.objectId)
            is StandKey.Edges -> StandKey.Position(stand.typeId, stand.sourceId)
            is StandKey.Assignments -> StandKey.Position("identity", stand.identityId)
            is StandKey.Offers, is StandKey.Protection -> return standCauses[tenantId to stand] ?: fixtureOperationCauses
            is StandKey.Link -> StandKey.Position("identity", stand.identityId)
        }
        return standCauses[tenantId to stand] ?: standCauses[tenantId to anchor] ?: fixtureOperationCauses
    }

    fun initialize(instance: ObjectInstance, causes: StandCauses) {
        standCauses[instance.tenantId to StandKey.Position(instance.typeId, instance.id)] = causes.getValue("\$id")
        instance.properties.keys.forEach { attribute ->
            standCauses[instance.tenantId to StandKey.Position(instance.typeId, instance.id, attribute)] = causes.getValue(attribute)
        }
    }

    override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) {
        val existing = read(tx, tenantId, stand, null)
        standCauses[tenantId to stand] = CauseSet.of(existing.origins + causes.origins,
            existing.actors + causes.actors, existing.unknown || causes.unknown)
    }

    override fun unknownSubjects(tx: Transaction, tenantId: TenantId, after: CauseSubject?, limit: Int) =
        error("keine Bestätigung im Test")
    override fun unknownStands(
        tx: Transaction, tenantId: TenantId, subject: CauseSubject, members: Set<StandMember>,
    ) = error("keine Bestätigung im Test")
    override fun lockForConfirm(tx: Transaction, tenantId: TenantId, keys: List<StandKey>) =
        error("keine Bestätigung im Test")
    override fun confirm(
        tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
        confirmedFrom: ConfirmedFrom, expected: CauseSet,
    ) = error("keine Bestätigung im Test")
    override fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>) =
        error("keine Bestätigung im Test")

    override fun recordSetup(tx: Transaction, tenantId: TenantId, typeId: String, members: Set<String>) =
        error("kein Einrichtungsfall")

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("kein Tilgungsfall")

    override fun snapshot(): () -> Unit {
        val causes = standCauses.toMap()
        return { standCauses = causes.toMutableMap() }
    }
}

class MemoryObjectStore(private var objects: MutableMap<UUID, ObjectInstance> = mutableMapOf()) : ObjectStore, Snapshottable {
    val standCauses = ProvisioningStandCauses()

    fun put(instance: ObjectInstance) {
        objects[instance.id] = instance
    }

    fun get(typeId: String, objectId: UUID): ObjectInstance? = objects[objectId]?.takeIf { it.typeId == typeId }

    override fun snapshot(): () -> Unit {
        val copy = objects.toMap()
        val restoreCauses = standCauses.snapshot()
        return {
            objects = copy.toMutableMap()
            restoreCauses()
        }
    }

    override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean): ObjectInstance? =
        objects[objectId]?.takeIf { it.typeId == typeId }

    /** Der nächste `insert` scheitert mit dieser Ausnahme. */
    var failNextInsert: RuntimeException? = null

    /** Jeder `insert` scheitert mit dieser Ausnahme, bis sie `null` ist. */
    var failInserts: RuntimeException? = null

    override fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
        causes: StandCauses,
    ) {
        require(causes.keys == instance.properties.keys + "\$id") { "Abweichende Anlageursachen" }
        failInserts?.let { throw it }
        failNextInsert?.let {
            failNextInsert = null
            throw it
        }
        put(instance)
        standCauses.initialize(instance, causes)
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>,
        writtenProperties: Map<String, ObjectValue?>,
        causes: StandCauses,
    ): Boolean {
        requireStoredObjectWrite(instance, writtenProperties, causes)
        val stored = objects[instance.id] ?: return false
        if (stored.version != expectedVersion) return false
        val next = storedObjectAfterWrite(stored, instance, writtenProperties)
        put(next)
        for ((attribute, cause) in causes) {
            standCauses.unite(tx, tenantId, StandKey.Position(next.typeId, next.id, attribute), cause)
        }
        return true
    }

    override fun lockReplaySubject(tx: Transaction, tenantId: TenantId, objectId: UUID): ReplaySubject? =
        error("Bestandslesung außerhalb dieses Testaufbaus")
    override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? =
        throw UnsupportedOperationException()

    override fun delete(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long) =
        throw UnsupportedOperationException()

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
        throw UnsupportedOperationException()

    override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) =
        throw UnsupportedOperationException()

    override fun pageByValue(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        match: ValueMatch,
        values: List<ObjectValue>,
        after: UUID?,
        limit: Int,
    ) = throw UnsupportedOperationException()

    override fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ) = throw UnsupportedOperationException()

    override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
        throw UnsupportedOperationException()

    override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int) =
        throw UnsupportedOperationException()

    override fun countPendingDeletions(tx: Transaction, tenantId: TenantId) =
        throw UnsupportedOperationException()

    override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
        throw UnsupportedOperationException()

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = throw UnsupportedOperationException()
}

/** Lesender Vertrag auf die Identitätsverwaltung (SPEC-341 Nr. 1 a)): Jede Identität ist `ACTIVE`, solange der Test es nicht ändert. */
class FakeDirectory : IdentityDirectory {
    private val lifecycles = mutableMapOf<UUID, DirectoryLifecycle?>()
    val persons = mutableMapOf<UUID, List<String>>()

    fun set(identityId: UUID, state: DirectoryState, reason: DirectoryReason? = null) {
        lifecycles[identityId] = DirectoryLifecycle(state, reason)
    }

    /** Die Identität führt keinen Datensatz des Lebenszyklus. */
    fun absent(identityId: UUID) {
        lifecycles[identityId] = null
    }

    override fun lifecycle(tx: Transaction, tenantId: TenantId, identityId: UUID): DirectoryLifecycle? =
        if (identityId in lifecycles) lifecycles[identityId] else DirectoryLifecycle(DirectoryState.ACTIVE, null)

    override fun personIds(tx: Transaction, tenantId: TenantId, identityId: UUID): List<String> =
        persons[identityId] ?: listOf(identityId.toString())

    override fun members(tx: Transaction, tenantId: TenantId, personId: UUID): Set<UUID> =
        persons.filterValues { personId.toString() in it }.keys + personId

    override fun assignee(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): DirectoryAssignee? =
        lifecycle(tx, tenantId, identityId)?.let { DirectoryAssignee(IdentityKind.PERSON, it, true, false) }
}

/**
 * Ziel als Testdouble mit Benutzern, ihrem Zustand, Realm-Rollen und Zuordnungen anderer Art (`other`); dieselbe
 * Differenzregel und Reihenfolge wie der Keycloak-Connector: Deaktivieren, Entzüge, Aktivieren, neue Zuordnungen; ohne
 * `assignments` keine Änderung der Zuordnungen; verglichen wird die Zuordnung, nicht ihr Name. Fehler lassen sich je Aufruf
 * einstellen; `writes` zählt die schreibenden Aufrufe, die Wirkung hatten, `applied` hält die Zielvorgabe jedes `apply`.
 * Ein Entzug, der fehlschlägt, hält die übrigen Entzüge nicht auf, neue Rechte folgen ihm nie; das Ergebnis trägt den ersten
 * unbekannten Ausgang, sonst den ersten vorübergehenden Fehler, sonst die erste Abweisung (SPEC-137 Nr. 11 c) (3)); `STOPPED`
 * trägt den ersten unbekannten Ausgang (SPEC-450 Nr. 6 b)). Es nennt die dauerhaft abgewiesenen Entzüge (`rejectedRevocations`,
 * in der Reihenfolge der Entzüge, je mit dem `reasonCode` der Abweisung); mit [reportsRejections] falsch liefert es die Angabe nicht.
 */
class FakeTarget(private val now: () -> Instant = { Instant.EPOCH }) : ProvisioningTarget {
    data class User(
        val id: String,
        val username: String,
        var enabled: Boolean,
        val roles: MutableSet<String>,
        val other: MutableSet<TargetGrant> = mutableSetOf(),
        val marker: String? = null,
        val stableId: String? = null,
    ) {
        fun held(): List<TargetGrant> = roles.sorted().map { TargetGrant("REALM_ROLE", it) } + other.sortedBy { "${it.kind}/${it.qualifier}/${it.name}" }
    }

    override var targetType = "fake"

    /** Das Ziel vergleicht Rollennamen ohne Groß-/Kleinschreibung (die Vergleichsregeln des Ziels, SPEC-138 Nr. 7). */
    var grantsIgnoreCase = false

    override fun sameGrant(a: TargetGrant, b: TargetGrant): Boolean =
        if (grantsIgnoreCase) a.kind == b.kind && a.qualifier == b.qualifier && a.name.equals(b.name, ignoreCase = true) else a == b

    /** Die Vergleichsregel des Ziels; ihre Kennung ist die Vergleichskennung (SPEC-450 Nr. 1 a)). */
    var comparisonRule = "genau"

    /** Die Vergleichsform eines Abgleichswerts nach der Vergleichsregel des Ziels. */
    var matchForm: (String) -> String = { it }

    /** `matchKey` liefert `UNAVAILABLE` mit diesem Fehler. */
    var matchKeyFailure: ConnectorFailure? = null

    /** Die Kennungen der Benutzer, deren Abgleichswert das Lesen nicht bestimmen kann. */
    val undetermined = mutableSetOf<String>()

    override fun matchKey(target: TargetRef, objectMapping: ObjectMapping, matchValue: TypedValue?): MatchKeyResult =
        matchKeyFailure?.let { MatchKeyResult.Unavailable(it) }
            ?: MatchKeyResult.Known(comparisonId(comparisonRule),
                if (matchValue is TypedValue.Text) TypedValue.Text(matchForm(matchValue.value)) else matchValue)

    fun comparisonId(rule: String): String = Sha256.hex("fake:$rule")

    val users = mutableMapOf<String, User>()
    val applied = mutableListOf<TargetObject>()

    /** Das `TargetRef` jedes Aufrufs von `readState` und `apply` in der Reihenfolge der Aufrufe. */
    val refs = mutableListOf<TargetRef>()
    var writes = 0
    var unavailable = false

    /** `Retry-After` der Antwort, mit der `readState` bei [unavailable] scheitert. */
    var unavailableRetryAfter: Duration? = null

    /** Jeder lesende Aufruf (`read`) und jeder gesendete schreibende (`write:<Schlüssel>`, `create`) in der Reihenfolge der Aufrufe. */
    val calls = mutableListOf<String>()
    val decisions = mutableListOf<WriteDecision>()

    /** Zwischen einer abgelehnten Freigabe und der Rückgabe von STOPPED. */
    var afterStop: () -> Unit = {}

    private fun stopped(session: ApplySession): Boolean {
        val decision = session.beforeWrite()
        decisions += decision
        if (decision == WriteDecision.STOP) afterStop()
        return decision == WriteDecision.STOP
    }

    /** Der letzte lesende Aufruf liegt nach dem letzten schreibenden, und es gab einen schreibenden. */
    fun lastCallIsRead(): Boolean = calls.lastOrNull() == "read" && calls.any { it != "read" }

    /** Die nächste Antwort eines schreibenden Aufrufs geht verloren, nachdem er gewirkt hat. */
    var loseNextWriteResponse = false

    /** Die Antwort der nächsten Anlage geht verloren, nachdem der Benutzer entstanden ist: Die Kennung erreicht den Aufrufer nie. */
    var loseCreateAnswer = false

    /** Übernimmt die Antwort der Anlage; ohne Angabe trifft sie sofort ein. Das Ziel ruft danach nichts mehr. */
    var delayedAnswer: ((deliver: () -> Unit) -> Unit)? = null

    /** Das nächste Lesen findet keinen Benutzer, obwohl er besteht (etwa weil er noch nicht sichtbar ist). */
    var hideNextRead = false

    /** Die Anlage meldet das Kennzeichen nicht und schreibt es nicht (ein Connector ohne Eigentumsnachweis). */
    var ignoresMarker = false

    /** Die stabile Kennung, die ein angelegter Benutzer trägt; ohne Angabe führt er keine. */
    var stableIdOnCreate: String? = null

    /** Das Ziel verwirft das Kennzeichen (das Feld fehlt im Ziel): Der Connector meldet es, der Benutzer trägt es nicht. */
    var dropsMarker = false

    /** Änderungen werden erst nach dieser Dauer lesbar (Ziel mit verzögerter Sichtbarkeit, SPEC-138 Nr. 5). */
    var visibilityDelay: Duration = Duration.ZERO
    private val pending = mutableListOf<Pair<Instant, () -> Unit>>()

    /** `apply` meldet `ACCEPTED`, schreibt aber nichts. */
    var acceptWithoutEffect = false

    /**
     * Schreibende Aufrufe, die scheitern: `disable`, `revoke:<kind>:<name>`, `enable` oder `assign:<kind>:<name>`; eine
     * scheiternde neue Zuordnung beendet den Aufruf, ein scheiternder Entzug nicht. Mit [failedWritesTakeEffect]
     * hat der Aufruf trotz des Fehlers gewirkt (die Antwort ging verloren).
     */
    val failOn = mutableMapOf<String, ConnectorFailure>()
    var failedWritesTakeEffect = false

    /** Dauer, nach der ein nach [failOn] gescheiterter Aufruf doch noch wirkt (das Ziel führt ihn verspätet aus), je Aufruf. */
    val lateEffects = mutableMapOf<String, Duration>()

    /** Falsch: `STOPPED` nennt einen früheren unbekannten Ausgang nicht. */
    var stoppedNamesUnknown = true

    /** Fehler, mit dem `readState` nach dem ersten `apply` scheitert (etwa ein Grund, der erst das Lesen danach trifft). */
    var readFailureAfterApply: ConnectorFailure? = null

    /** `apply` endet vor jedem schreibenden Aufruf mit diesem Fehler. */
    var rejectApply: ConnectorFailure? = null

    /** Lesen nach dem ersten `apply` liefert den Treffer zweimal (zwei Zielobjekte tragen das Abgleichsmerkmal). */
    var duplicateMatchAfterApply = false

    /** Nach dem ersten `apply` findet das Lesen das Konto allein über die Kennung, nicht über das Abgleichsmerkmal. */
    var readsByIdAfterApply = false

    /** `apply` endet nach seinen Aufrufen mit `FAILED` ohne Fehler statt mit `ACCEPTED`. */
    var failsWithoutError = false

    /** Falsch: Das Ziel liefert `rejectedRevocations` nicht (`null`), sonst nennt jedes Ergebnis die dauerhaft abgewiesenen Entzüge. */
    var reportsRejections = true
    private val rejectedNow = mutableListOf<RejectedRevocation>()

    /** Falsch ist der Normalfall; wahr: Das Ziel nennt bei `REVOKE` kein `grant` und liefert deshalb `null` für `rejectedRevocations`. */
    var omitsGrant = false

    /** Differenzen, die `readState` zusätzlich zeigt (etwa `ATTRIBUTE`); das Double führt keine Felder. */
    var extraDifferences: List<Difference> = emptyList()

    private fun grantOf(grant: TargetGrant): TargetGrant? = grant.takeUnless { omitsGrant }

    /**
     * Eine Zuordnung, die das Ziel in einer Vorgabe wie der Keycloak-Connector die Standard-Rolle beantwortet: `readState`
     * endet mit `MAPPING_VIOLATION` (dauerhaft). Ein `apply` mit ihr zeichnet [applied] auf.
     */
    var violatingGrant: TargetGrant? = null

    /** Die Zielvorgabe jedes `readState` in der Reihenfolge der Aufrufe. */
    val read = mutableListOf<TargetObject>()

    private fun violates(obj: TargetObject): Boolean = violatingGrant?.let { it in obj.assignments.orEmpty() } == true

    private fun violation() = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "MAPPING_VIOLATION")

    /** Läuft zu Beginn jedes `apply`, etwa um die Uhr vorzustellen. */
    var onApply: () -> Unit = {}

    /** Läuft zu Beginn jedes `readState`. */
    var onRead: () -> Unit = {}

    /** Läuft nach jedem schreibenden Aufruf mit Wirkung. */
    var afterWrite: () -> Unit = {}

    /** Läuft mit seinem Schlüssel nach jedem gesendeten schreibenden Aufruf am Konto, auch nach einem gescheiterten. */
    var afterCall: (String?) -> Unit = {}

    fun user(username: String): User? = users.values.firstOrNull { it.username == username }

    private fun effect(action: () -> Unit) {
        if (visibilityDelay.isZero) action() else pending += now().plus(visibilityDelay) to action
    }

    private fun applyDue() {
        val due = pending.filter { !it.first.isAfter(now()) }
        pending.removeAll(due)
        due.forEach { it.second() }
    }

    override fun readState(target: TargetRef, obj: TargetObject): TargetState {
        calls += "read"
        refs += target
        read += obj
        if (violates(obj)) return TargetState(emptyList(), violation())
        onRead()
        applyDue()
        if (unavailable) return TargetState(emptyList(), ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE, retryAfter = unavailableRetryAfter))
        if (hideNextRead) {
            hideNextRead = false
            return TargetState(emptyList())
        }
        if (applied.isNotEmpty()) readFailureAfterApply?.let { return TargetState(emptyList(), it) }
        val byId = obj.externalId?.let { users[it] }
        val username = (obj.matchValue as TypedValue.Text?)?.value
        if (username == null && byId == null) {
            return TargetState(emptyList(), ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "MAPPING_VIOLATION"))
        }
        val user = byId ?: lookupByName(username) ?: return TargetState(emptyList())
        val (revokes, enable, assigns) = plan(target, obj, user)
        val differences = revokes.map { Difference(DifferenceKind.REVOKE, it.name, grantOf(it)) } +
            listOfNotNull(enable?.let { Difference(if (it) DifferenceKind.ACTIVATE else DifferenceKind.DEACTIVATE, "enabled") }) +
            assigns.map { Difference(DifferenceKind.ASSIGN, it.name, grantOf(it)) } + extraDifferences +
            listOfNotNull(Difference(DifferenceKind.DELETE, "state").takeIf { obj.state == TargetObjectState.DELETED })
        val observed = ObservedObject(
            externalId = user.id,
            matchValue = TypedValue.Text(user.username).takeUnless { user.id in undetermined },
            foundBy = if (byId != null) FoundBy.EXTERNAL_ID else FoundBy.MATCH_VALUE,
            state = if (user.enabled) TargetObjectState.ACTIVE else TargetObjectState.DISABLED,
            assignments = user.held(),
            differences = differences,
            marker = user.marker,
            stableId = user.stableId,
            matchValueUndetermined = user.id in undetermined,
        )
        return TargetState(matchesOf(observed))
    }

    private fun lookupByName(username: String?): User? =
        username?.takeUnless { readsByIdAfterApply && applied.isNotEmpty() }?.let(::user)

    private fun answer(user: User) =
        ProvisioningResult(if (failsWithoutError) ProvisioningResult.Outcome.FAILED else ProvisioningResult.Outcome.ACCEPTED, user.id)

    private fun matchesOf(observed: ObservedObject): List<ObservedObject> =
        if (duplicateMatchAfterApply && applied.isNotEmpty()) listOf(observed, observed) else listOf(observed)

    /** Entzüge, Ziel von `enabled` (ohne Änderung `null`) und neue Zuordnungen für [obj]. */
    private fun plan(target: TargetRef, obj: TargetObject, user: User): Triple<List<TargetGrant>, Boolean?, List<TargetGrant>> {
        val enable = when (obj.state) {
            TargetObjectState.ACTIVE -> true
            TargetObjectState.DISABLED -> false
            else -> null
        }?.takeIf { it != user.enabled && !(it && obj.activationPending == true) }
        val want = obj.assignments?.toSet() ?: return Triple(emptyList(), enable, emptyList())
        val positive = target.mapping.positiveList.toSet()
        val held = user.held()
        return Triple(held.filter { it in positive && it !in want }, enable, want.filter { it !in held }.sortedBy { it.name })
    }

    /** Der Fehler, mit dem `apply` vor jedem schreibenden Aufruf endet: [rejectApply] oder, ohne Verbindung, vorübergehend. */
    private fun earlyFailure(): ConnectorFailure? =
        rejectApply ?: ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE).takeIf { unavailable }

    override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
        rejectedNow.clear()
        val result = applyCalls(command, session)
        val named = rejectedNow.takeUnless { omitsGrant && it.any { entry -> entry.kind == DifferenceKind.REVOKE } }
        return if (reportsRejections) result.copy(rejectedRevocations = named?.toList()) else result
    }

    private fun applyCalls(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
        applyDue()
        onApply()
        refs += command.target
        applied += command.obj
        earlyFailure()?.let { return ProvisioningResult(ProvisioningResult.Outcome.FAILED, failure = it) }
        val obj = command.obj
        val user = obj.externalId?.let { users[it] } ?: when (val created = create(obj, session)) {
            is ProvisioningResult -> return created
            else -> created as User
        }
        val (revokes, enable, assigns) = plan(command.target, obj, user)
        val removals = listOfNotNull(enable?.takeIf { !it }?.let { "disable" to { user.enabled = false } }) +
            revokes.map { grant -> revokeKey(grant) to { remove(user, grant) } } +
            listOfNotNull(("delete" to { users -= user.id }).takeIf { obj.state == TargetObjectState.DELETED })
        val additions = listOfNotNull(enable?.takeIf { it }?.let { "enable" to { user.enabled = true } }) +
            assigns.map { grant -> "assign:${grant.kind}:${grant.name}" to { add(user, grant) } }
        val failures = mutableListOf<ConnectorFailure>()
        for ((key, change) in removals) write(key, change, session, user, failures)?.let { return it }
        if (failures.isNotEmpty()) {
            return ProvisioningResult(ProvisioningResult.Outcome.FAILED, user.id, determining(failures))
        }
        for ((key, change) in additions) {
            write(key, change, session, user, failures)?.let { return it }
            if (failures.isNotEmpty()) return ProvisioningResult(ProvisioningResult.Outcome.FAILED, user.id, failures.first())
        }
        return answer(user)
    }

    /** Der Fehler, der das Ergebnis bestimmt, wenn mehrere Entzüge scheitern. */
    private fun determining(failures: List<ConnectorFailure>): ConnectorFailure = firstUnknown(failures)
        ?: failures.firstOrNull { it.errorClass != ConnectorFailure.ErrorClass.PERMANENT } ?: failures.first()

    private fun firstUnknown(failures: List<ConnectorFailure>): ConnectorFailure? =
        failures.firstOrNull { it.errorClass == ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN }

    /** Legt das Konto an; ein Ergebnis statt des Kontos, wenn der Aufruf dort endet. */
    private fun create(obj: TargetObject, session: ApplySession): Any {
        val marker = if (ignoresMarker) null else obj.creation.firstOrNull()?.marker ?: UUID.randomUUID().toString()
        if (marker != null && obj.creation.isEmpty()) session.recordCreation(CreationProof(marker))
        if (stopped(session)) return ProvisioningResult(ProvisioningResult.Outcome.STOPPED)
        calls += "create"
        val username = (obj.matchValue as TypedValue.Text).value
        user(username)?.let { return ProvisioningResult(ProvisioningResult.Outcome.ALREADY_PRESENT) }
        val created = User(UUID.randomUUID().toString(), username, obj.state != TargetObjectState.DISABLED && targetType != "active-directory", mutableSetOf(), marker = marker.takeUnless { dropsMarker }, stableId = stableIdOnCreate)
        if (acceptWithoutEffect) return ProvisioningResult(ProvisioningResult.Outcome.ACCEPTED, created.id)
        effect { users[created.id] = created }
        writes++
        if (loseCreateAnswer) {
            loseCreateAnswer = false
            return failed(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)
        }
        val delayed = delayedAnswer
        if (delayed != null) {
            delayedAnswer = null
            delayed { session.recordDelivered(created.id) }
            return created
        }
        session.recordDelivered(created.id)
        return created
    }

    /** Ein schreibender Aufruf; ein Ergebnis, wenn der Aufruf dort endet, sonst `null`. [key] nennt die Fehler, die er trifft. */
    private fun write(
        key: String?,
        change: () -> Unit,
        session: ApplySession,
        user: User,
        failures: MutableList<ConnectorFailure>,
    ): ProvisioningResult? {
        if (stopped(session)) {
            return ProvisioningResult(ProvisioningResult.Outcome.STOPPED, user.id, firstUnknown(failures).takeIf { stoppedNamesUnknown })
        }
        calls += "write:$key"
        if (acceptWithoutEffect) return null
        val failure = key?.let { failOn[it] }
        if (failure == null || failedWritesTakeEffect) {
            effect(change)
            writes++
            afterWrite()
        } else {
            lateEffects.remove(key)?.let { pending += now().plus(it) to change }
        }
        afterCall(key)
        if (failure != null) failures += failure
        if (failure != null && failure.errorClass == ConnectorFailure.ErrorClass.PERMANENT) rejection(key)?.let { rejectedNow += RejectedRevocation(it.first, it.second, failure.reasonCode.orEmpty(), it.third) }
        if (!loseNextWriteResponse) return null
        loseNextWriteResponse = false
        return failed(ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN)
    }

    /** Der Schlüssel des Entzugs einer Zuordnung: `revoke:<Art>:<Name>`, mit Client `revoke:<Art>:<Name>@<Client>`; `failOn` nennt ihn so. */
    private fun revokeKey(grant: TargetGrant) = "revoke:${grant.kind}:${grant.name}" + (grant.qualifier?.let { "@$it" } ?: "")

    /** Art, Name und Zuordnung des Entzugs, den der Schlüssel [key] eines schreibenden Aufrufs nennt; `null` für einen Aufruf, der kein Entzug ist. */
    private fun rejection(key: String?): Triple<DifferenceKind, String, TargetGrant?>? = when {
        key == "disable" -> Triple(DifferenceKind.DEACTIVATE, "enabled", null)
        key != null && key.startsWith("revoke:") -> {
            val kind = key.removePrefix("revoke:").substringBefore(':')
            val name = key.removePrefix("revoke:$kind:").substringBefore('@')
            Triple(DifferenceKind.REVOKE, name, TargetGrant(kind, name, key.substringAfter('@', "").ifEmpty { null }))
        }
        else -> null
    }

    private fun remove(user: User, grant: TargetGrant) {
        if (grant.kind == "REALM_ROLE") user.roles -= grant.name else user.other -= grant
    }

    private fun add(user: User, grant: TargetGrant) {
        if (grant.kind == "REALM_ROLE") user.roles += grant.name else user.other += grant
    }

    private fun failed(errorClass: ConnectorFailure.ErrorClass) =
        ProvisioningResult(ProvisioningResult.Outcome.FAILED, failure = ConnectorFailure(errorClass))
}

/** Fachobjekt des Prüfaufbaus mit einer angegebenen Anlageursache. */
internal fun ObjectStoreWrites.insertFixture(
    tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
    equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    causeSet: CauseSet = fixtureOperationCauses,
) = insert(tx, tenantId, instance, equalityForms,
    (instance.properties.keys + "\$id").associateWith { causeSet })
