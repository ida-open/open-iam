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

/** Zeitraum, in dem ein Mandant gesperrt war oder ist (SPEC-301 Nr. 1 f)); [until] fehlt, solange die Sperre gilt. */
data class TenantLock(val from: Instant, val until: Instant? = null)

/**
 * Mandantensatz, soweit der Weg ihn liest (SPEC-301 Nr. 1): ohne `since`, `deletionDueAt`, `erasureStartedAt`,
 * `keyDestructionPending` und `recordedDestroyedKeys`. [locks] führt jeden Zeitraum der Sperre, Einträge entfallen nie.
 */
data class Tenant(
    val tenantId: TenantId,
    val state: TenantState,
    val version: Long,
    val locks: List<TenantLock> = emptyList(),
)

/**
 * Programmfehler nach SPEC-441 Nr. 2 g): Der Mandant (oder Geltungsraum) einer Operation passt nicht zu dem der
 * Transaktion. Eine Ausnahme ohne Fehlercode; Meldung und Ausnahme nennen keine Kennung eines Mandanten.
 */
class ScopeViolation : IllegalArgumentException("der Mandant passt nicht zum Geltungsraum")

/** Code einer Verletzung der Datenhaltung (SPEC-441 Nr. 4). */
enum class StoreViolationCode { UNIQUENESS_VIOLATED, OBJECT_REFERENCED, RELATION_INVALID }

/** Verletzung, die ein Speicher an der auslösenden Operation meldet; ohne Werte und ohne fremde Kennungen. */
class StoreViolation(
    val code: StoreViolationCode,
    val typeId: String? = null,
    val attributeId: String? = null,
    val relationTypeId: String? = null,
) : RuntimeException(code.name)

/** Mandantensätze (SPEC-441 Nr. 3); Geltungsraum nach Nr. 3 f): ein anderer Aufruf ist eine [ScopeViolation]. */
interface TenantRegistry {
    fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant?

    fun insert(tx: Transaction, tenant: Tenant)

    /**
     * Ersetzt den Satz [Tenant.tenantId] feldweise unverändert, allein wenn die gespeicherte `version` gleich
     * [expectedVersion] ist; sonst `false` ohne Wirkung. Den Wert von `version` setzt der Aufrufer (SPEC-441 Nr. 3 d)).
     */
    fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean

    /**
     * Die Mandanten im Zustand [state], ohne [state] alle, auch die in `DELETED`; aufsteigend nach der Bytefolge der
     * Kennung in UTF-8 (SPEC-441 Nr. 3 e)). Was der Aufrufer nicht braucht, lässt er selbst aus.
     */
    fun list(tx: Transaction, state: TenantState?): List<Tenant>
}

/** Objekte mit Historie (SPEC-441 Nr. 4); jede Operation trägt den Mandanten. */
interface ObjectStore {
    fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean): ObjectInstance?

    fun insert(tx: Transaction, tenantId: TenantId, instance: ObjectInstance)

    /** Schreibt allein bei gespeicherter Version = [expectedVersion], sonst `false`. */
    fun update(tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long): Boolean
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

/**
 * Datensätze der Module (SPEC-446 Nr. 3). `key` sind die Werte des Primärschlüssels ohne `tenant_id` in dessen
 * Reihenfolge; `Record` führt `tenant_id` nicht.
 */
interface RecordStore {
    /** Mit `lock` ungleich `NONE` sperrt `get` den Datensatz bis zum Ende der Transaktion. */
    fun get(tx: Transaction, tenantId: TenantId, table: String, key: List<TypedValue>, lock: LockMode): Record?

    fun insert(tx: Transaction, tenantId: TenantId, table: String, record: Record)

    /**
     * Compare-and-Set (SPEC-446 Nr. 3 e)): ändert allein die Spalten in `changes`, wenn der Datensatz besteht und jede
     * Spalte in `expected` den genannten Wert hat; sonst `false` ohne Wirkung.
     */
    fun update(
        tx: Transaction,
        tenantId: TenantId,
        table: String,
        key: List<TypedValue>,
        expected: Record,
        changes: Record,
    ): Boolean

    /**
     * Abfrage über den Index der Abfrage, ohne Angabe über den Primärschlüssel (SPEC-446 Nr. 3 f)): `equals` für die
     * ersten Spalten des Index, `to` für die nächste, geordnet nach den übrigen Spalten des Index und des
     * Primärschlüssels, höchstens `limit`.
     */
    fun find(tx: Transaction, tenantId: TenantId, table: String, query: RecordQuery): RecordPage
}

/** Grenze einer Abfrage für die Spalte nach den Werten aus `equals` (SPEC-446 Nr. 3 f)). */
data class Bound(val value: TypedValue, val inclusive: Boolean)

/** Abfrage in der Teilmenge des Wegs: ohne `from`, `after` und `descending`; ohne [index] gilt der Primärschlüssel. */
data class RecordQuery(
    val index: String? = null,
    val equals: List<TypedValue?> = emptyList(),
    val to: Bound? = null,
    val limit: Int,
    val lock: LockMode = LockMode.NONE,
)

data class RecordPage(val records: List<Record>)

/** Instanz einer Relation (SPEC-253 Nr. 2, SPEC-256 Nr. 3). */
data class RelationInstance(
    val tenantId: TenantId,
    val relationId: UUID,
    val relationTypeId: String,
    val sourceId: UUID,
    val targetId: UUID,
    val version: Long,
)

/** Relationen in `rel_<relationTypeId>` (SPEC-441 Nr. 4), in der Teilmenge des Wegs. */
interface RelationStore {
    fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance)

    /** Entfernt allein bei gespeicherter Version = [expectedVersion], sonst `false`. */
    fun delete(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        relationId: UUID,
        expectedVersion: Long,
    ): Boolean

    /**
     * Relationen mit dem Ziel [targetId], aufsteigend nach `relationId`, höchstens [limit].
     * Grenze: Die Signatur der Spezifikation führt dazu den Cursor `after?`, den `byTarget` nicht trägt. Auflösung: ein
     * Aufrufer von `byTarget` braucht mehr als eine Seite; Träger ist die Zeile `wave-003-persistenz` der Roadmap.
     */
    fun byTarget(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        targetId: UUID,
        limit: Int,
    ): List<RelationInstance>

    /**
     * Relationen mit der Quelle [sourceId], aufsteigend nach `relationId`, höchstens [limit]; mit [after] allein die
     * mit einer `relationId` hinter ihm (die letzte `relationId` der vorigen Seite), ohne [after] vom Anfang. Die
     * Ordnung der Kennung ist die vorzeichenlose Bytefolge ihrer 16 Bytes (SPEC-441 Nr. 4 e)), nicht `UUID.compareTo`.
     */
    fun bySource(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance>
}

/** Stand eines Regelpakets, nach dem ein Auftrag rechnet (SPEC-004 i)). */
data class RuleVersion(val packageId: String, val version: String)

/** Zustand eines Neuberechnungsauftrags (SPEC-004 a)). */
enum class RecalculationStatus { PENDING, IN_PROGRESS, COMPLETED, QUARANTINED }

/** Neuberechnungsauftrag (SPEC-004); `causeId`/`causeVersion` bezeichnen die Ursache (LH-FA-03.a Nr. 1). */
data class RecalculationJob(
    val tenantId: TenantId,
    val jobId: UUID,
    val objectId: UUID,
    val typeId: String,
    val ruleVersion: RuleVersion,
    val causeId: UUID,
    val causeVersion: Long,
    val causes: CauseSet,
    val status: RecalculationStatus,
    val attempts: Int,
    val nextRunAt: Instant,
    val leaseVersion: Long,
    val leaseUntil: Instant?,
)

/** Aufträge der Neuberechnung (SPEC-441 Nr. 6); jede Operation trägt den Mandanten. */
interface RecalculationStore {
    fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean): RecalculationJob?

    fun findByCause(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        ruleVersion: RuleVersion,
        causeId: UUID,
        causeVersion: Long,
        forUpdate: Boolean,
    ): RecalculationJob?

    fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob)

    /** Schreibt allein bei gespeicherter `leaseVersion` = [expectedLeaseVersion] (SPEC-213), sonst `false`. */
    fun update(tx: Transaction, tenantId: TenantId, job: RecalculationJob, expectedLeaseVersion: Long): Boolean

    /**
     * Fällige Aufträge: `PENDING` mit `nextRunAt` nicht nach [now] und `IN_PROGRESS` mit abgelaufener Lease, nach
     * `nextRunAt`, höchstens [limit]. Die gelieferten sind bis zum Ende der Transaktion gesperrt; ein von einer anderen
     * Transaktion gesperrter fehlt.
     */
    fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob>
}

/** Zähler mit eigener Sperre (SPEC-441 Nr. 3 b)): der Rechtezähler und die Sperre je Regelpaket. */
sealed interface CounterKey {
    data object Rights : CounterKey

    data class Package(val packageId: String) : CounterKey
}

/**
 * Art der Sperre: `READ` sperrt nicht, `SHARED` und `EXCLUSIVE` sperren bis zum Ende der Transaktion, `ADVANCE` sperrt
 * ausschließlich und erhöht um 1 (SPEC-441 Nr. 3 a)).
 */
enum class CounterMode { READ, SHARED, EXCLUSIVE, ADVANCE }

/** Zähler des Rechtezählers und der Regelpakete (SPEC-441 Nr. 3); jede Operation trägt den Mandanten. */
interface CounterStore {
    /**
     * Der Stand des Zählers, ein noch nie erhöhter steht auf 0. Weicht der Stand vor einer Erhöhung von [expected] ab,
     * ist das [TransactionFailed.Kind.CONFLICT] ohne Wirkung. Nach `ADVANCE` ist es der Stand nach der Erhöhung, den
     * dieselbe Transaktion danach mit `READ` liest (SPEC-441 Nr. 3 a)).
     */
    fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long? = null): Long

    /** Entfernt höchstens [limit] Zähler des Mandanten und nennt ihre Zahl; 0 heißt, dass keiner mehr besteht. */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}

/** Wer einen Befehl aufruft (SPEC-443 Nr. 8): ein Principal, eine Prozessinstanz oder der Lauf einer Quelle. */
sealed interface CommandCaller {
    data class Principal(val issuer: String, val principalId: String) : CommandCaller

    data class Process(val instanceId: UUID) : CommandCaller

    data class SourceRun(val runId: UUID) : CommandCaller
}

/** Schlüssel einer Aufzeichnung: je Mandant, Aufrufer, Operation und Kennung (SPEC-443 Nr. 2). */
data class CommandKey(
    val tenantId: TenantId,
    val caller: CommandCaller,
    val operation: String,
    val commandId: String,
)

/**
 * Aufzeichnung einer `commandId` (SPEC-443 Nr. 8). [result] ist die Antwort als kanonisches JSON ohne Attributwerte;
 * [subjects] nennt die Objekte, deren Werte in [digest] eingegangen sind (SPEC-443 Nr. 7).
 */
data class CommandRecord(
    val key: CommandKey,
    val createdAt: Instant,
    val digest: String?,
    val macKeyId: String?,
    val questions: List<Question>,
    val result: String,
    val subjects: List<UUID>,
)

/**
 * Aufzeichnungen der `commandId` (SPEC-441 Nr. 8); jede Operation trägt den Mandanten, und der Mandant eines
 * Schlüssels oder einer Aufzeichnung ist `tenantId`, sonst [ScopeViolation].
 */
interface CommandStore {
    /** Sperrt den Schlüssel bis zum Ende der Transaktion, auch ohne Aufzeichnung, und liefert die festgeschriebene. */
    fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey): CommandRecord?

    fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord)

    /**
     * Entfernt `digest` und `macKeyId` jeder Aufzeichnung, in deren [CommandRecord.subjects] [objectId] steht, und
     * ändert nichts sonst; eine Wiederholung ist ohne Wirkung (SPEC-441 Nr. 8 b)).
     */
    fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID)

    /** Entfernt jede Aufzeichnung des Aufrufers [caller]. */
    fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller)

    /**
     * Entfernt höchstens [limit] Aufzeichnungen eines Principals, deren `createdAt` vor [createdUntil] liegt; eine von
     * genau [createdUntil] bleibt (SPEC-441 Nr. 8 a)).
     */
    fun purge(tx: Transaction, tenantId: TenantId, createdUntil: Instant, limit: Int): Int

    /** Entfernt höchstens [limit] Aufzeichnungen des Mandanten und nennt ihre Zahl; 0 heißt, dass keine besteht. */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}
