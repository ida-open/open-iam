package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectStoreDeletions
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectStoreWrites
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ValueMatch
import java.util.UUID

/**
 * Der Speicher, wie ihn die Anwendungsfälle lesen und schreiben: Eine Zeile eines anderen Mandanten ist verworfen, eine
 * vertragswidrige Antwort endet mit `PERSISTENCE_UNAVAILABLE` (SPEC-300 Nr. 5, SPEC-441 Nr. 1 a) und Nr. 4 c)).
 *
 * Grenze: `typeOf`, die Einträge von `page` und `pageByValue` und das Ergebnis einer schreibenden Operation tragen
 * keinen Mandanten; eine fremde Zeile dahinter ist nicht erkennbar. `RelationStore.between` liest hier niemand, es
 * geht ungeprüft durch.
 */
fun ObjectStore.checked(): ObjectStore = this as? CheckedObjectStore ?: CheckedObjectStore(this)

fun ObjectStoreReads.checked(): ObjectStoreReads = when (this) {
    is CheckedObjectStore, is CheckedObjectReads -> this
    else -> CheckedObjectReads(this)
}

fun RelationStore.checked(): RelationStore = this as? CheckedRelationStore ?: CheckedRelationStore(this)

/**
 * Die Versionsherkunft, wie sie der Prozess liest: Eine Version eines anderen Mandanten ist verworfen und fehlt damit
 * im Bereich. Eine Version eines anderen Objekts, außerhalb des angefragten Bereichs oder außer der aufsteigenden Folge
 * endet mit `PERSISTENCE_UNAVAILABLE` (SPEC-300 Nr. 5, SPEC-441 Nr. 1 a) und Nr. 4 f) (1)).
 */
fun ObjectVersionProvenanceStore.checked(): ObjectVersionProvenanceStore =
    this as? CheckedProvenanceStore ?: CheckedProvenanceStore(this)

private class CheckedProvenanceStore(
    private val store: ObjectVersionProvenanceStore,
) : ObjectVersionProvenanceStore by store {
    override fun read(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
    ): List<ObjectVersionWithProvenance> {
        val rows = store.read(tx, tenantId, typeId, objectId, fromVersion, throughVersion)
        val own = StoreAnswers.own(tenantId, rows) { it.instance.tenantId }
        val instances = own.map { it.instance }
        StoreAnswers.require(StoreAnswers.isHistory(typeId, objectId, instances) &&
            instances.all { it.version in fromVersion..throughVersion })
        return own
    }
}

private class CheckedObjectStore(store: ObjectStore) : ObjectStore,
    ObjectStoreReads by CheckedObjectReads(store),
    ObjectStoreWrites by CheckedObjectWrites(store),
    ObjectStoreDeletions by store

private class CheckedObjectReads(private val store: ObjectStoreReads) : ObjectStoreReads by store {
    override fun find(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
    ): ObjectInstance? =
        StoreAnswers.ownObject(tenantId, typeId, objectId, store.find(tx, tenantId, typeId, objectId, forUpdate))

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance> {
        val own = StoreAnswers.own(tenantId, store.versions(tx, tenantId, typeId, objectId), ObjectInstance::tenantId)
        StoreAnswers.require(StoreAnswers.isHistory(typeId, objectId, own))
        return own
    }

    override fun page(
        tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int,
    ): List<ObjectEntry> = store.page(tx, tenantId, typeId, after, limit)
        .also { StoreAnswers.requirePage(it.map(ObjectEntry::id), after, limit) }

    override fun pageByValue(
        tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, match: ValueMatch,
        values: List<ObjectValue>, after: UUID?, limit: Int,
    ): List<ObjectEntry> = store.pageByValue(tx, tenantId, typeId, attributeId, match, values, after, limit)
        .also { StoreAnswers.requirePage(it.map(ObjectEntry::id), after, limit) }
}

private class CheckedObjectWrites(private val store: ObjectStoreWrites) : ObjectStoreWrites by store {
    override fun insert(
        tx: Transaction, tenantId: TenantId, instance: ObjectInstance, equalityForms: Map<String, List<EqualityForm>>,
        causes: StandCauses,
    ) = StoreAnswers.reporting(StoreViolationCode.UNIQUENESS_VIOLATED) {
        store.insert(tx, tenantId, instance, equalityForms, causes)
    }

    override fun update(
        tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>, writtenProperties: Map<String, ObjectValue?>,
        causes: StandCauses,
    ): Boolean = StoreAnswers.reporting(StoreViolationCode.UNIQUENESS_VIOLATED) {
        store.update(tx, tenantId, instance, expectedVersion, equalityForms, writtenProperties, causes)
    }

    override fun delete(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
    ): Boolean = StoreAnswers.reporting(StoreViolationCode.OBJECT_REFERENCED) {
        store.delete(tx, tenantId, typeId, objectId, expectedVersion)
    }
}

private class CheckedRelationStore(private val store: RelationStore) : RelationStore by store {
    override fun find(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID,
    ): RelationInstance? {
        val found = store.find(tx, tenantId, relationTypeId, relationId) ?: return null
        return StoreAnswers.own(tenantId, listOf(found), RelationInstance::tenantId)
            .onEach { StoreAnswers.require(it.relationTypeId == relationTypeId && it.relationId == relationId) }
            .singleOrNull()
    }

    override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) =
        StoreAnswers.reporting(StoreViolationCode.RELATION_INVALID, StoreViolationCode.UNIQUENESS_VIOLATED) {
            store.insert(tx, tenantId, relation, causes)
        }

    override fun delete(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
        causes: CauseSet,
    ): Boolean = StoreAnswers.reporting {
        store.delete(tx, tenantId, relationTypeId, relationId, expectedVersion, causes)
    }

    override fun bySource(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
    ): List<RelationInstance> = page(
        tenantId, after, limit, { it.relationTypeId == relationTypeId && it.sourceId == sourceId },
    ) { cursor, size -> store.bySource(tx, tenantId, relationTypeId, sourceId, cursor, size) }

    override fun byTarget(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
    ): List<RelationInstance> = page(
        tenantId, after, limit, { it.relationTypeId == relationTypeId && it.targetId == targetId },
    ) { cursor, size -> store.byTarget(tx, tenantId, relationTypeId, targetId, cursor, size) }

    private fun page(
        tenantId: TenantId, after: UUID?, limit: Int, selected: (RelationInstance) -> Boolean,
        fetch: (UUID?, Int) -> List<RelationInstance>,
    ): List<RelationInstance> = StoreAnswers.ownPage(
        tenantId, after, limit, RelationInstance::tenantId, RelationInstance::relationId,
    ) { cursor, size ->
        fetch(cursor, size).also { StoreAnswers.requirePage(it.map(RelationInstance::relationId), cursor, size) }
    }.onEach { StoreAnswers.require(selected(it)) }
}

/** Prüfung gelieferter Antworten; Logeinträge nennen weder Werte noch Kennungen. */
object StoreAnswers {
    const val FOREIGN_ROW = "Die Datenhaltung lieferte Zeilen eines anderen Mandanten; sie sind verworfen"
    const val BROKEN = "Die Datenhaltung antwortete vertragswidrig"
    private val LOG: System.Logger = System.getLogger(StoreAnswers::class.java.name)

    /** Die Zeilen des Mandanten [tenantId]; für eine Antwort mit fremden entsteht ein Logeintrag. */
    fun <T> own(tenantId: TenantId, rows: List<T>, tenantOf: (T) -> TenantId?): List<T> {
        val own = rows.filter { tenantOf(it) == tenantId }
        if (own.size < rows.size) {
            LOG.log(System.Logger.Level.WARNING, FOREIGN_ROW)
        }
        return own
    }

    /** Die Zeile [row], wenn sie dem Mandanten [tenantId] gehört. */
    fun <T : Any> ownRow(tenantId: TenantId, row: T?, tenantOf: (T) -> TenantId): T? =
        own(tenantId, listOfNotNull(row), tenantOf).singleOrNull()

    /** Das Objekt [row] zu [typeId] und [objectId]; eines anderer Kennung oder anderen Typs ist vertragswidrig. */
    fun ownObject(tenantId: TenantId, typeId: String, objectId: UUID, row: ObjectInstance?): ObjectInstance? =
        ownRow(tenantId, row, ObjectInstance::tenantId)
            ?.also { require(it.typeId == typeId && it.id == objectId) }

    /** [versions] gehören dem Objekt [objectId] des Typs [typeId] und steigen in ihrer Nummer. */
    internal fun isHistory(typeId: String, objectId: UUID, versions: List<ObjectInstance>): Boolean =
        versions.all { it.typeId == typeId && it.id == objectId } &&
            versions.zipWithNext().all { (first, second) -> first.version < second.version }

    /**
     * Bis zu [limit] eigene Zeilen hinter [after]. Kürzer als [limit] ist die Seite allein am Ende des Speichers: Es
     * folgt aus der Zahl der gelieferten Zeilen, und die nächste Lesung beginnt hinter der letzten gelieferten, auch
     * einer fremden. Sie verlangt nur die noch fehlenden, sodass eine volle Seite mit einer eigenen Zeile endet und
     * keine Zeile zweimal gelesen wird. Mehr Zeilen als verlangt und eine Lesung, die zu einem Cursor zurückkehrt,
     * sind vertragswidrig.
     */
    fun <T, C : Any> ownPage(
        tenantId: TenantId, after: C?, limit: Int, tenantOf: (T) -> TenantId, positionOf: (T) -> C,
        fetch: (C?, Int) -> List<T>,
    ): List<T> {
        val own = ArrayList<T>()
        var cursor = after
        val cursors = hashSetOf(after)
        do {
            val missing = limit - own.size
            val rows = fetch(cursor, missing)
            val last = rows.lastOrNull()?.let(positionOf)
            require(rows.size <= missing && (last == null || cursors.add(last)))
            own += own(tenantId, rows, tenantOf)
            cursor = last
        } while (rows.size == missing && own.size < limit)
        return own
    }

    fun isPage(ids: List<UUID>, after: UUID?, limit: Int): Boolean =
        ids.size <= limit && (listOfNotNull(after) + ids).zipWithNext().all { (first, second) -> second.follows(first) }

    fun requirePage(ids: List<UUID>, after: UUID?, limit: Int) = require(isPage(ids, after, limit))

    /** Ein verletzter Vertrag ist [code]; bei einer Prüfung auf Vorteile `POLICY_UNAVAILABLE`. */
    fun require(kept: Boolean, code: ErrorCode = ErrorCode.PERSISTENCE_UNAVAILABLE) {
        if (!kept) throw broken(code)
    }

    /** Führt [operation] aus, die nach ihrem Vertrag allein [codes] meldet. */
    fun <T> reporting(vararg codes: StoreViolationCode, operation: () -> T): T = try {
        operation()
    } catch (violation: StoreViolation) {
        throw if (violation.code in codes) violation else broken(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private fun broken(code: ErrorCode): BlfException {
        LOG.log(System.Logger.Level.WARNING, BROKEN)
        return BlfException(code)
    }
}

/** Ordnung der Kennungen als vorzeichenlose Folge ihrer 16 Bytes (SPEC-441 Nr. 4 e)). */
fun UUID.follows(other: UUID): Boolean {
    val high = java.lang.Long.compareUnsigned(mostSignificantBits, other.mostSignificantBits)
    return high > 0 || high == 0 && java.lang.Long.compareUnsigned(leastSignificantBits, other.leastSignificantBits) > 0
}
