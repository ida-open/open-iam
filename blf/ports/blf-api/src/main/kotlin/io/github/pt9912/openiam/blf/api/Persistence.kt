package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Geltungsraum einer Transaktion (SPEC-441 Nr. 2). */
sealed interface TransactionScope {
    data class Tenant(val tenantId: TenantId) : TransactionScope

    data object Installation : TransactionScope
}

/** Undurchsichtige Transaktion; gültig allein in `work` und im ausführenden Thread (SPEC-441 Nr. 2 b)). */
interface Transaction {
    val scope: TransactionScope
}

/** Scheitern der Transaktion; bei `CONFLICT` und `UNAVAILABLE` ist nichts festgeschrieben (SPEC-441 Nr. 2 d)). */
class TransactionFailed(val kind: Kind, cause: Throwable? = null) : RuntimeException(kind.name, cause) {
    enum class Kind { CONFLICT, UNAVAILABLE, OUTCOME_UNKNOWN }
}

/** Transaktionsklammer; der Adapter wiederholt nichts (SPEC-441 Nr. 2 e)). */
interface UnitOfWork {
    fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T
}

enum class LockMode { NONE, SHARED, EXCLUSIVE }

enum class TenantState { ACTIVE, SUSPENDED, DELETION_PENDING, DELETED }

/** Mandantensatz, soweit der Weg ihn liest (SPEC-301 Nr. 1). */
data class Tenant(val tenantId: TenantId, val state: TenantState, val version: Long)

/** Mandantensätze (SPEC-441 Nr. 3). */
interface TenantRegistry {
    fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant?

    fun insert(tx: Transaction, tenant: Tenant)
}

/** Objekte mit Historie (SPEC-441 Nr. 4); jede Operation trägt den Mandanten. */
interface ObjectStore {
    fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean): ObjectInstance?

    fun insert(tx: Transaction, tenantId: TenantId, instance: ObjectInstance)

    /** Schreibt allein bei gespeicherter Version = [expectedVersion], sonst `false`. */
    fun update(tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long): Boolean
}

/** Urheber eines Eintrags; leer lässt er sich nicht bilden (SPEC-402 Nr. 5). */
class CauseSet private constructor(val causes: List<Cause>) {
    data class Cause(val kind: String, val id: String)

    companion object {
        fun of(first: Cause, vararg more: Cause): CauseSet = CauseSet(listOf(first, *more))
    }

    override fun equals(other: Any?): Boolean = other is CauseSet && other.causes == causes

    override fun hashCode(): Int = causes.hashCode()

    override fun toString(): String = "CauseSet$causes"
}

/** Zeile der Outbox; den Prüfwert bildet der Kern, der Speicher gibt alle Werte unverändert zurück. */
class OutboxEntry(
    val eventId: UUID,
    val aggregateId: UUID,
    val occurredAt: Instant,
    val type: String,
    val key: String,
    val headers: Map<String, String>,
    val body: ByteArray,
    val messageDigest: String,
    val causes: CauseSet,
)

/** Outbox (SPEC-441 Nr. 5). */
interface OutboxStore {
    fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry)
}

/** Datensatz eines Moduls: Spaltenname auf Wert (SPEC-446 Nr. 3). */
data class Record(val fields: Map<String, TypedValue?>)

/** Datensätze der Module (SPEC-446 Nr. 3). */
interface RecordStore {
    fun insert(tx: Transaction, tenantId: TenantId, table: String, record: Record)
}
