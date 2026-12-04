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

/** Kennung und `version` eines Objekts, Eintrag einer Seite von `page` und `pageByValue` (SPEC-441 Nr. 4). */
data class ObjectEntry(val id: UUID, val version: Long)

/** Gleichheitsform eines Klartexts unter dem `MAC`-Schlüssel [keyId] (SPEC-235 Nr. 7, SPEC-256 Nr. 9). */
data class EqualityForm(val keyId: String, val form: String)

/** Wo `pageByValue` sucht: in der Spalte des Attributs oder in der Formtabelle (SPEC-256 Nr. 4 und Nr. 9). */
enum class ValueMatch { COLUMN, FORM_TABLE }

/**
 * Lesen der Objekte (SPEC-441 Nr. 4); jede Operation trägt den Mandanten. Eine Kennung ordnet als vorzeichenlose Folge
 * ihrer 16 Bytes (Nr. 4 e)); `after` einer Seite nennt die Kennung des letzten gelesenen Eintrags, die Seite beginnt
 * dahinter.
 */
interface ObjectStoreReads {
    /** Der Typ des Objekts mit dieser Kennung im Mandanten, ohne Objekt `null`. */
    fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String?

    fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean): ObjectInstance?

    /**
     * Jede gespeicherte Version des Objekts, auch die aktuelle, aufsteigend nach `version`; ein Objekt ohne Historie,
     * auch ein gelöschtes oder eines anderen Typs bei dieser Kennung, liefert die leere Liste (SPEC-441 Nr. 4 e) (2)).
     */
    fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance>

    /**
     * Die Objekte des Typs, aufsteigend nach Kennung, höchstens [limit]. [after] muss kein Objekt tragen: die Seite
     * beginnt hinter der nächstgrößeren Kennung (SPEC-441 Nr. 4 e) (1)).
     */
    fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int): List<ObjectEntry>

    /**
     * Die Objekte des Typs, deren Attribut [attributeId] einen der [values] trägt, aufsteigend nach Kennung, höchstens
     * [limit]: mit [ValueMatch.COLUMN] gleich dem Wert der Spalte, mit [ValueMatch.FORM_TABLE] gleich einer Form der
     * Formtabelle, wobei ein `Text` und eine `PseudonymizedValue` ihren Text als Form nennen.
     */
    fun pageByValue(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        match: ValueMatch,
        values: List<TypedValue>,
        after: UUID?,
        limit: Int,
    ): List<ObjectEntry>
}

/** Schreiben der Objekte mit Historie und Gleichheitsformen (SPEC-441 Nr. 4); jede Operation trägt den Mandanten. */
interface ObjectStoreWrites {
    /**
     * Schreibt Objekt und Historie und ersetzt die Gleichheitsformen der in [equalityForms] genannten Attribute (je
     * `attributeId` die Formen, leer entfernt sie). Eine verletzte Eindeutigkeit ist
     * [StoreViolationCode.UNIQUENESS_VIOLATED].
     */
    fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    )

    /** Schreibt allein bei gespeicherter Version = [expectedVersion], sonst `false`; [equalityForms] wie `insert`. */
    fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    ): Boolean

    /**
     * Entfernt Objekt, Historie und Gleichheitsformen allein bei gespeicherter Version = [expectedVersion], sonst
     * `false`; ein Objekt mit eingehender Relation ist [StoreViolationCode.OBJECT_REFERENCED].
     */
    fun delete(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long): Boolean

    /** Entfernt höchstens [limit] Gleichheitsformen des Schlüssels [keyId] und nennt ihre Zahl. */
    fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ): Int

    /**
     * Entfernt höchstens [limit] Objekte des Mandanten, jedes mit Historie und Gleichheitsformen, und nennt ihre Zahl
     * (nicht die der Versionen und Formen); 0 heißt, dass keines mehr besteht. Löschprotokoll und ausstehende Einträge
     * bleiben (SPEC-441 Nr. 4 d) (1)).
     */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}

/** Löschprotokoll und ausstehende Einträge der Ablage (SPEC-441 Nr. 4 a), SPEC-411 Nr. 2). */
interface ObjectStoreDeletions {
    /**
     * Führt Löschprotokoll und ausstehenden Eintrag der Ablage, auch den eines Mandanten ohne `objectId`. Ein Eintrag,
     * den das Löschprotokoll führt, ist durch `(tenantId, objectId)` bestimmt: ein weiterer Aufruf ist ohne Wirkung,
     * der erste `deletedAt` bleibt, und ein bestätigter Eintrag wird nicht erneut ausstehend (SPEC-441 Nr. 4 a) (4)).
     */
    fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry)

    /**
     * Die ausstehenden Einträge der Ablage, aufsteigend nach `deletedAt`, bei Gleichstand nach `objectId` (der Eintrag
     * des Mandanten ohne `objectId` zuerst), höchstens [limit] (SPEC-441 Nr. 4 e) (3)).
     */
    fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int): List<DeletionEntry>

    /** Entfernt den ausstehenden Eintrag [entry], fehlt er, ohne Wirkung; das Löschprotokoll behält ihn. */
    fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry)
}

/**
 * Objekte mit Historie (SPEC-441 Nr. 4). Die Operationen stehen in drei Rollen, damit keine Schnittstelle mehr
 * Funktionen trägt als `MAX_FUNCTIONS_PER_INTERFACE` (SPEC-181) zulässt; der Port ist ihre Vereinigung.
 */
interface ObjectStore : ObjectStoreReads, ObjectStoreWrites, ObjectStoreDeletions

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

/**
 * Relationen in `rel_<relationTypeId>` (SPEC-441 Nr. 4). Eine Kennung ordnet als vorzeichenlose Folge ihrer 16 Bytes
 * (Nr. 4 e)); `after` einer Seite nennt die `relationId` der letzten gelesenen Relation, die Seite beginnt dahinter.
 */
interface RelationStore {
    fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID): RelationInstance?

    /** Die Relation zwischen Quelle und Ziel, ohne sie `null`. */
    fun between(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID,
        targetId: UUID,
    ): RelationInstance?

    /**
     * Schreibt die Relation; ein fehlendes Ziel im Mandanten und eine zweite Relation bei `max` 1 sind
     * [StoreViolationCode.RELATION_INVALID].
     */
    fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance)

    /** Entfernt allein bei gespeicherter Version = [expectedVersion], sonst `false`. */
    fun delete(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        relationId: UUID,
        expectedVersion: Long,
    ): Boolean

    /** Relationen mit der Quelle [sourceId], aufsteigend nach `relationId`, höchstens [limit]; ab hinter [after]. */
    fun bySource(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance>

    /** Relationen mit dem Ziel [targetId], aufsteigend nach `relationId`, höchstens [limit]; ab hinter [after]. */
    fun byTarget(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        targetId: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance>

    /** Entfernt höchstens [limit] Relationen des Mandanten und nennt ihre Zahl; 0 heißt, dass keine mehr besteht. */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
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
