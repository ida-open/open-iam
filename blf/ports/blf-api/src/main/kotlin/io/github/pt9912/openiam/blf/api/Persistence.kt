package io.github.pt9912.openiam.blf.api

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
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
 * Mandantensatz nach SPEC-301 Nr. 1: [since] ist der Zeitpunkt des letzten Übergangs; [deletionDueAt],
 * [erasureStartedAt], [keyDestructionPending] und [recordedDestroyedKeys] fehlen (`null`), solange sie nicht gesetzt
 * sind. [recordedDestroyedKeys] führt die `keyId` der Schlüssel, für die der Stand `destroyedAt` trägt. [locks] führt
 * jeden Zeitraum der Sperre, Einträge entfallen nie. `insert` und `update` speichern jedes Feld unverändert
 * (SPEC-441 Nr. 3 d)).
 */
data class Tenant(
    val tenantId: TenantId,
    val state: TenantState,
    val version: Long,
    val since: Instant,
    val locks: List<TenantLock> = emptyList(),
    val deletionDueAt: Instant? = null,
    val erasureStartedAt: Instant? = null,
    val keyDestructionPending: Boolean? = null,
    val recordedDestroyedKeys: List<String>? = null,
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
    /** Gespeicherter Typ im Mandanten unabhängig von der aktuellen Registrierung, ohne Objekt `null`. */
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
        values: List<ObjectValue>,
        after: UUID?,
        limit: Int,
    ): List<ObjectEntry>
}

/** Schreiben der Objekte mit Historie und Gleichheitsformen (SPEC-441 Nr. 4); jede Operation trägt den Mandanten. */
interface ObjectStoreWrites {
    /**
     * Schreibt Objekt und Historie und ersetzt die Gleichheitsformen der in [equalityForms] genannten Attribute (je
     * `attributeId` die Formen, leer entfernt sie). Genannte Formen stehen zusätzlich unter der Form, die [instance]
     * für das Attribut trägt; vorhandene bleiben dort bei jeder späteren Mutation unverändert (SPEC-441 Nr. 4 a)).
     * Trägt [instance] dort keine Form, ist der Aufruf ein Programmfehler vor jedem Zugriff, in `update` auch bei
     * abweichender Version; dass ihre Form unter den genannten ist, stellt der Aufrufer sicher.
     * Eine verletzte Eindeutigkeit ist [StoreViolationCode.UNIQUENESS_VIOLATED]. Die Anlage legt die Urhaberträger der
     * Kennung und der gesetzten Eigenschaften im selben Commit an (SPEC-441 Nr. 4 g)).
     */
    fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
        causes: StandCauses,
    )

    /**
     * Schreibt allein bei gespeicherter Version = [expectedVersion], sonst `false`; [equalityForms] wie `insert`.
     * [writtenProperties] enthält die tatsächlich benannten Speicherwerte, auch gleiche Werte und `null` beim
     * Entfernen. [causes] bindet genau diese Positionen. Objekt, Historie und Standträger teilen den Commit.
     */
    fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
        writtenProperties: Map<String, ObjectValue?>,
        causes: StandCauses,
    ): Boolean

    /**
     * Entfernt Objekt, Historie und alle Gleichheitsformen, auch die früherer Werte, allein bei gespeicherter Version =
     * [expectedVersion], sonst `false`; solange das Objekt Quelle oder Ziel einer Relation ist, gilt
     * [StoreViolationCode.OBJECT_REFERENCED].
     */
    fun delete(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long): Boolean

    /**
     * Entfernt höchstens [limit] Gleichheitsformen des Schlüssels [keyId] und nennt ihre Zahl. Sie zählt die Formen des
     * geltenden Stands und die je Wert abgelegten zusammen; 0 heißt, dass beide leer sind (SPEC-441 Nr. 4 d)).
     */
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

/** Unter der Objektzeilensperre gelesener Bestand im Mandanten (SPEC-441 Nr. 4 a) (5)). */
data class ReplaySubject(val typeId: String, val relationTypeIds: Set<String>)

/** Löschprotokoll und ausstehende Einträge der Ablage (SPEC-441 Nr. 4 a), SPEC-411 Nr. 2). */
interface ObjectStoreDeletions {
    /** Sperrt das vorhandene Objekt und liest alle beteiligten Relationsarten unabhängig von der Registrierung. */
    fun lockReplaySubject(tx: Transaction, tenantId: TenantId, objectId: UUID): ReplaySubject?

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

    /** Vollständige Anzahl der ausstehenden Einträge des Mandanten (SPEC-441 Nr. 4 e) (4)). */
    fun countPendingDeletions(tx: Transaction, tenantId: TenantId): Long

    /** Entfernt den ausstehenden Eintrag [entry], fehlt er, ohne Wirkung; das Löschprotokoll behält ihn. */
    fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry)
}

/**
 * Objekte mit Historie (SPEC-441 Nr. 4). Die Operationen stehen in drei Rollen, damit keine Schnittstelle mehr
 * Funktionen trägt als `MAX_FUNCTIONS_PER_INTERFACE` (SPEC-181) zulässt; der Port ist ihre Vereinigung.
 */
interface ObjectStore : ObjectStoreReads, ObjectStoreWrites, ObjectStoreDeletions

/**
 * Zeile der Outbox; den Prüfwert bildet der Kern, der Speicher gibt alle Werte unverändert zurück und ändert den
 * Inhalt einer Zeile nie, außer dass `markSent` ihn entfernt (SPEC-402 Nr. 3 b)).
 * [handledAt] setzt allein `markHandled`, `append` nicht (SPEC-441 Nr. 5).
 */
class OutboxEntry(
    val eventId: UUID,
    val aggregateId: UUID,
    val occurredAt: Instant,
    val type: String,
    val key: String,
    val headers: Map<String, String>,
    val traceContext: TraceContext?,
    val body: ByteArray,
    val messageDigest: String,
    val causes: CauseSet,
    val handledAt: Instant? = null,
)

/** Stelle einer Zeile in der Ordnung der Outbox: `occurredAt`, bei Gleichstand `eventId` (SPEC-441 Nr. 5). */
data class OutboxPosition(val occurredAt: Instant, val eventId: UUID)

/**
 * Was von einer Zeile nach dem Versand bleibt (SPEC-402 Nr. 3 b)); [causes] fehlt bei einer Zeile ohne gültiges
 * `CauseSet`, [sentAt] und [messageDigest] fehlen bei einer Zeile, die nicht versandt ist.
 */
data class OutboxTrace(
    val eventId: UUID,
    val occurredAt: Instant,
    val causes: CauseSet?,
    val sentAt: Instant?,
    val messageDigest: String?,
)

/**
 * Outbox (SPEC-441 Nr. 5); jede Operation trägt den Mandanten. „Älteste zuerst“ ordnet nach `occurredAt`, bei
 * Gleichstand nach `eventId` als vorzeichenlose Folge ihrer 16 Bytes (Nr. 4 e)).
 */
interface OutboxStore {
    fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry)

    /**
     * Die Zeilen ohne `sentAt`, auch die mit `handledAt`, älteste zuerst, höchstens [limit]; [after] liefert die
     * Zeilen, die in dieser Ordnung folgen, nicht die Zeile an [after]. Eine Zeile ohne gültiges `CauseSet` kann
     * der Eintrag nicht tragen (`causes` ist Pflicht); ob sie hier steht, legt die Spezifikation nicht fest, lesbar ist
     * sie über [trace].
     */
    fun unsent(tx: Transaction, tenantId: TenantId, after: OutboxPosition?, limit: Int): List<OutboxEntry>

    /** Die Zeilen ohne `handledAt` und ohne `sentAt`, älteste zuerst, höchstens [limit]. */
    fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry>

    /**
     * Setzt `handledAt` allein beim ersten Mal (`true`); sonst `false` ohne Wirkung und ohne Ausnahme, auch bei einer
     * [eventId], die allein ein anderer Mandant führt (SPEC-441 Nr. 5 b)).
     */
    fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean

    /**
     * Compare-and-Set: setzt `sentAt` allein beim ersten Mal (`true`) und entfernt dabei den Nutzinhalt
     * (`type`, `key`, `headers`, `traceContext`, `body`); `eventId`, `occurredAt`, `causes`, `sentAt` und
     * `messageDigest` bleiben. Sonst `false` ohne Wirkung und ohne Ausnahme, auch bei unbekannter [eventId].
     */
    fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Boolean

    /** Was die Zeile führt, auch nach dem Versand; ohne Zeile `null`. */
    fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace?

    /**
     * Entfernt höchstens [limit] Zeilen mit `sentAt` nicht nach [sentUntil], auch die mit `sentAt` gleich [sentUntil],
     * nie eine ohne `sentAt`, und nennt ihre Zahl (SPEC-441 Nr. 5 a)).
     */
    fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Int

    /** Entfernt höchstens [limit] Zeilen des Mandanten und nennt ihre Zahl; 0 heißt, dass keine mehr besteht. */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}

/** Datensatz eines Moduls: Spaltenname auf Wert (SPEC-446 Nr. 3). */
data class Record(val fields: Map<String, RecordValue?>)

/** RecordStore-Werte verwenden skalare [TypedValue]-Varianten und native Persistenzformen (SPEC-446 Nr. 3). */
sealed interface RecordValue {
    data class Decimal(val value: BigDecimal) : RecordValue

    data class Date(val value: LocalDate) : RecordValue

    data class DateTime(val value: Instant) : RecordValue

    data class Uuid(val value: UUID) : RecordValue

    /** Kanonischer JSON-Text einschließlich des JSON-Werts `null`. */
    data class Json(val value: String) : RecordValue
}

/**
 * Verletzung der Datenhaltung durch ein Schreiben in den `RecordStore` (SPEC-446 Nr. 3 g)): [constraint] ist der Name
 * des Index bzw. des Constraints, `primary_key` für den Primärschlüssel und der Spaltenname für `required`. Die
 * Ausnahme trägt allein Tabelle und Constraint.
 */
class RecordViolation(val table: String, val constraint: String) : RuntimeException("$table: $constraint")

/**
 * Datensätze der Module (SPEC-446 Nr. 3). `key` sind die Werte des Primärschlüssels ohne `tenant_id` in dessen
 * Reihenfolge; `Record` führt `tenant_id` nicht. Tabellen mit dem Präfix `blf_installation_` verwenden
 * `tenantId = null` und sind aus jeder Transaktion erreichbar. Für andere Tabellen gilt der Mandant im Geltungsraum
 * der Transaktion. Ein Schreiben, das Primärschlüssel, einen eindeutigen Index, Fremdschlüssel oder `required`
 * verletzt, wirft [RecordViolation]; `insertIfAbsent` liefert bei belegtem Primärschlüssel `false`.
 */
interface RecordStore {
    /** Mit `lock` ungleich `NONE` sperrt `get` den Schlüssel bis zum Ende der Transaktion, auch ohne Datensatz. */
    fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode): Record?

    fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record)

    /** Legt den Datensatz an und liefert `true`; ist der Primärschlüssel belegt, `false` ohne Wirkung. */
    fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean

    /**
     * Compare-and-Set (SPEC-446 Nr. 3 e)): ändert allein die Spalten in `changes`, wenn der Datensatz besteht und jede
     * Spalte in `expected` den genannten Wert hat; sonst `false` ohne Wirkung.
     */
    fun update(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
        changes: Record,
    ): Boolean

    /** Entfernt den Datensatz unter denselben Bedingungen wie [update]; sonst `false` ohne Wirkung. */
    fun delete(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record): Boolean

    /**
     * Abfrage über den Index der Abfrage, ohne Angabe über den Primärschlüssel (SPEC-446 Nr. 3 f)): `equals` für die
     * ersten Spalten des Index, `from` und `to` für die nächste, geordnet nach den übrigen Spalten des Index und des
     * Primärschlüssels, aufsteigend und mit fehlenden Werten zuletzt, höchstens `limit`. [RecordPage.next] steht genau
     * dann, wenn weitere Datensätze folgen.
     */
    fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage

    /** Die Zahl der Datensätze, die `find` ohne `after`, `limit`, `descending` und `lock` lieferte. */
    fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long

    /**
     * Entfernt höchstens [limit] Datensätze des Mandanten aus allen deklarierten Tabellen, verweisende vor den
     * Datensätzen, auf die sie verweisen, und nennt ihre Zahl (SPEC-446 Nr. 3 i)).
     */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}

/**
 * Grenze einer Abfrage für die Spalte nach den Werten aus `equals` (SPEC-446 Nr. 3 f)); `from` ist die untere, `to`
 * die obere Grenze des Werts, ein Datensatz ohne Wert in der Spalte liegt außerhalb.
 */
data class Bound(val value: RecordValue, val inclusive: Boolean)

/**
 * Stelle, hinter der die nächste Seite einer Abfrage beginnt: die Werte der Ordnungsspalten des letzten gelieferten
 * Datensatzes in der Reihenfolge der Ordnung, ein fehlender Wert als `null`. Sie gilt für die Abfrage, die sie
 * lieferte.
 */
data class RecordCursor(val position: List<RecordValue?>)

/**
 * Abfrage (SPEC-446 Nr. 3 f)): ohne [index] gilt der Primärschlüssel; [descending] kehrt die Ordnung um, [after] ist
 * das [RecordPage.next] derselben Abfrage.
 */
data class RecordQuery(
    val index: String? = null,
    val equals: List<RecordValue?> = emptyList(),
    val from: Bound? = null,
    val to: Bound? = null,
    val descending: Boolean = false,
    val after: RecordCursor? = null,
    val limit: Int,
    val lock: LockMode = LockMode.NONE,
)

data class RecordPage(val records: List<Record>, val next: RecordCursor? = null)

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
     * Schreibt die Relation; Quelle und Ziel müssen im Mandanten mit dem jeweils deklarierten Typ bestehen.
     * Ein fehlendes Ende und eine zweite Relation bei `max` 1 sind [StoreViolationCode.RELATION_INVALID].
     * Die Urheber werden im Träger der Kantenmenge im selben Commit vereinigt (SPEC-441 Nr. 4 g)).
     */
    fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet)

    /** Entfernt allein bei gespeicherter Version = [expectedVersion], sonst `false`. Bei Erfolg wächst die Kantenmenge. */
    fun delete(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        relationId: UUID,
        expectedVersion: Long,
        causes: CauseSet,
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
enum class RecalculationStatus { PENDING, IN_PROGRESS, COMPLETED, QUARANTINED, DISCARDED }

/** Typ der Ursache eines Neuberechnungsauftrags (SPEC-004). */
sealed interface RecalculationCause {
    data class Change(val id: UUID) : RecalculationCause

    data class Activation(val packageId: String) : RecalculationCause {
        init {
            require(PACKAGE_ID.matches(packageId)) { "Ungültige Paketkennung" }
        }

        private companion object {
            val PACKAGE_ID = Regex("[A-Za-z0-9._-]{1,64}")
        }
    }
}

/** Neuberechnungsauftrag; Ursache und Ursachenfolge bezeichnen gemeinsam die Auslösung (SPEC-004). */
data class RecalculationJob(
    val tenantId: TenantId,
    val jobId: UUID,
    val objectId: UUID,
    val typeId: String,
    val ruleVersion: RuleVersion,
    val cause: RecalculationCause,
    val causeVersion: Long,
    val causes: CauseSet,
    val status: RecalculationStatus,
    val attempts: Int,
    val nextRunAt: Instant,
    val leaseVersion: Long,
    val leaseUntil: Instant?,
) {
    init {
        require(cause !is RecalculationCause.Activation || cause.packageId == ruleVersion.packageId) {
            "Aktivierungsursache gehört nicht zum Regelpaket"
        }
    }

    /** Die Ursachenkennung von Änderungsaufträgen. Für Aktivierungen liefert [cause] die Paketkennung. */
    val causeId: UUID
        get() = checkNotNull((cause as? RecalculationCause.Change)?.id) {
            "Die Aktivierungsursache führt eine Paketkennung"
        }

    constructor(
        tenantId: TenantId,
        jobId: UUID,
        objectId: UUID,
        typeId: String,
        ruleVersion: RuleVersion,
        causeId: UUID,
        causeVersion: Long,
        causes: CauseSet,
        status: RecalculationStatus,
        attempts: Int,
        nextRunAt: Instant,
        leaseVersion: Long,
        leaseUntil: Instant?,
    ) : this(tenantId, jobId, objectId, typeId, ruleVersion, RecalculationCause.Change(causeId), causeVersion,
        causes, status, attempts, nextRunAt, leaseVersion, leaseUntil)

    /** Kopiert einen Änderungsauftrag mit einer UUID-Ursache. */
    fun copy(
        tenantId: TenantId = this.tenantId,
        jobId: UUID = this.jobId,
        objectId: UUID = this.objectId,
        typeId: String = this.typeId,
        ruleVersion: RuleVersion = this.ruleVersion,
        causeId: UUID,
        causeVersion: Long = this.causeVersion,
        causes: CauseSet = this.causes,
        status: RecalculationStatus = this.status,
        attempts: Int = this.attempts,
        nextRunAt: Instant = this.nextRunAt,
        leaseVersion: Long = this.leaseVersion,
        leaseUntil: Instant? = this.leaseUntil,
    ): RecalculationJob = RecalculationJob(tenantId, jobId, objectId, typeId, ruleVersion, causeId, causeVersion,
        causes, status, attempts, nextRunAt, leaseVersion, leaseUntil)
}

/**
 * Aktivierungsauftrag je `(tenantId, packageId, sequence, typeId)` (SPEC-441 Nr. 6, LH-FA-03.a Nr. 4); [cursor] ist die
 * Kennung des zuletzt behandelten Objekts, [version] die des Auftrags für das Compare-and-Set.
 */
data class ActivationJob(
    val tenantId: TenantId,
    val packageId: String,
    val sequence: Long,
    val typeId: String,
    val causes: CauseSet,
    val cursor: UUID?,
    val completed: Boolean,
    val version: Long,
)

/**
 * Offener Urheber je geänderter Eingabe eines berechneten Attributs (SPEC-386 Nr. 8 e)). [jobs] fehlt (`null`), solange
 * die Aufträge der Änderung nicht angelegt sind; eine leere Liste lässt den Eintrag entfallen.
 */
data class OpenInputCause(
    val tenantId: TenantId,
    val changeId: UUID,
    val objectId: UUID,
    val attributeId: String?,
    val relationTypeId: String?,
    val targetId: UUID?,
    val causeId: UUID,
    val causeVersion: Long,
    val eventId: UUID?,
    val causes: CauseSet,
    val jobs: List<UUID>?,
)

/** Eingabe eines Vermerks; [rewritten] ist wahr, wenn sie neu geschrieben ist (SPEC-386 Nr. 9 a) (1)). */
data class RecalculationBlockInput(
    val objectId: UUID,
    val attributeId: String?,
    val relationTypeId: String?,
    val targetId: UUID?,
    val rewritten: Boolean,
)

/** Auftrag, der zu einem Vermerk beitrug, mit den [causes], die er dabei trug (SPEC-386 Nr. 9 a)). */
data class RecalculationBlockJob(val jobId: UUID, val causes: CauseSet)

/**
 * Vermerk eines abgewiesenen berechneten Attributs (SPEC-386 Nr. 9 a)); [baseline] ist der letzte bestimmte Wert,
 * [jobs] nennt jeden beitragenden Auftrag einmal.
 */
data class RecalculationBlock(
    val tenantId: TenantId,
    val objectId: UUID,
    val attributeId: String,
    val baseline: TypedValue?,
    val inputs: List<RecalculationBlockInput>,
    val causes: CauseSet,
    val jobs: List<RecalculationBlockJob>,
    val since: Instant,
    val version: Long,
)

/**
 * Aufträge der Neuberechnung (SPEC-441 Nr. 6); jede Operation trägt den Mandanten. Ein Auftrag, ein
 * Aktivierungsauftrag, ein offener Urheber und ein Vermerk tragen selbst einen Mandanten; er gleicht dem des Aufrufs
 * (Nr. 2 g) (3)).
 */
interface RecalculationStoreJobs {
    fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean): RecalculationJob?

    /** Sucht Änderungsaufträge mit [causeId] als UUID. */
    fun findByCause(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        ruleVersion: RuleVersion,
        causeId: UUID,
        causeVersion: Long,
        forUpdate: Boolean,
    ): RecalculationJob?

    /**
     * Eine Wiederholung desselben Ursachentupels ändert den Auftrag nicht. Eine belegte Jobkennung für ein anderes
     * Ursachentupel führt zu [TransactionFailed.Kind.CONFLICT].
     */
    fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob)

    /** Schreibt allein bei gespeicherter `leaseVersion` = [expectedLeaseVersion] (SPEC-213), sonst `false`. */
    fun update(tx: Transaction, tenantId: TenantId, job: RecalculationJob, expectedLeaseVersion: Long): Boolean

    /**
     * Fällige Aufträge: `PENDING` mit `nextRunAt` nicht nach [now] und `IN_PROGRESS` mit abgelaufener Lease, nach
     * `nextRunAt`, bei Gleichstand nach `jobId`, höchstens [limit]. Die gelieferten sind bis zum Ende der Transaktion
     * gesperrt; ein von einer anderen Transaktion gesperrter fehlt.
     */
    fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob>

    /** Die Zahl der Aufträge in `PENDING` je Stand der Regeln, nicht die in `IN_PROGRESS` (Metrik SPEC-015). */
    fun countPending(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long>

    /** Die Zahl der Aufträge in `QUARANTINED` je Stand der Regeln, nicht die in `IN_PROGRESS` (Metrik SPEC-490). */
    fun countQuarantined(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long>

    /**
     * Die Aufträge der Objekte [objectIds] in `PENDING`, `IN_PROGRESS` und `QUARANTINED`, nicht die in `COMPLETED` und
     * `DISCARDED` (SPEC-441 Nr. 6 b)).
     */
    fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<RecalculationJob>

    /**
     * Die Aufträge mit [status] und [objectId], soweit genannt, aufsteigend nach `jobId` (vorzeichenlose Folge der
     * Bytes), höchstens [limit]; ohne [status] jeden Zustand, auch `COMPLETED` und `DISCARDED`. [after] nennt die
     * `jobId` des letzten gelesenen Auftrags, die Seite beginnt dahinter.
     */
    fun list(
        tx: Transaction,
        tenantId: TenantId,
        status: RecalculationStatus?,
        objectId: UUID?,
        after: UUID?,
        limit: Int,
    ): List<RecalculationJob>

    /**
     * Nimmt [jobId] aus `jobs` jedes Eintrags der offenen Urheber; ein Eintrag mit leerer Liste entfällt, ein Eintrag
     * ohne `jobs` bleibt. Es setzt keinen Zustand und entfernt keinen Auftrag; eine unbekannte Kennung und die
     * Wiederholung bleiben ohne Wirkung (SPEC-441 Nr. 6 a)).
     */
    fun completeJob(tx: Transaction, tenantId: TenantId, jobId: UUID)
}

/** Aktivierungsaufträge, offene Urheber und das Löschen des Mandanten (SPEC-441 Nr. 6). */
interface RecalculationStoreInputs {
    /** Legt den Aktivierungsauftrag an; ein zweiter für `(packageId, sequence, typeId)` bleibt ohne Wirkung. */
    fun insertActivation(tx: Transaction, tenantId: TenantId, activation: ActivationJob)

    /** Die Aktivierungsaufträge aller Typen mit `completed` falsch. */
    fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob>

    /** Ersetzt allein den Auftrag dieses Typs bei gespeicherter `version` = [expectedVersion], sonst `false`. */
    fun updateActivation(tx: Transaction, tenantId: TenantId, activation: ActivationJob, expectedVersion: Long): Boolean

    /** Legt den Eintrag an; einen, den der Speicher unter demselben Schlüssel führt, lässt es unverändert. */
    fun addOpenCause(tx: Transaction, tenantId: TenantId, cause: OpenInputCause)

    /** Die offenen Urheber der Objekte [objectIds]. */
    fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause>

    /** Entfernt jeden offenen Urheber des Objekts. */
    fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID)

    /** Setzt `jobs` der Einträge der Änderung [changeId] allein, solange es fehlt; leer lässt sie entfallen. */
    fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>)

    /**
     * Die Einträge ohne `jobs`, höchstens [limit], aufsteigend nach `(changeId, objectId, attributeId, relationTypeId,
     * targetId)`: eine Kennung vorzeichenlos, ein Text als Bytefolge in UTF-8, ein fehlendes Feld zuerst. [after] ist
     * der zuletzt gelesene Eintrag, allein sein Schlüssel zählt; die Seite beginnt hinter dieser Position, auch wenn
     * kein Eintrag mehr sie trägt (SPEC-441 Nr. 6 e)).
     */
    fun unattachedCauses(tx: Transaction, tenantId: TenantId, after: OpenInputCause?, limit: Int): List<OpenInputCause>

    /**
     * Entfernt höchstens [limit] Datensätze des Mandanten und nennt ihre Zahl; 0 heißt, dass keiner mehr besteht. Ein
     * Datensatz ist ein Auftrag, ein Aktivierungsauftrag, ein offener Eintrag mit seinen `jobs` und ein Vermerk mit
     * seinen `inputs`; die Kennungen darin zählen nicht, und kein Datensatz bleibt halb (SPEC-441 Nr. 6 f)).
     */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}

/** Vermerke abgewiesener berechneter Attribute (SPEC-441 Nr. 6, SPEC-386 Nr. 9 a)). */
interface RecalculationStoreBlocks {
    fun findBlock(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String): RecalculationBlock?

    fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock>

    /**
     * Schreibt jedes Feld des Vermerks unverändert; `version` setzt der Aufrufer. Ohne [expectedVersion] legt es ihn
     * an; besteht für `(objectId, attributeId)` schon einer, ist es `false` ohne Wirkung. Mit [expectedVersion]
     * ersetzt es ihn allein bei gespeicherter `version` gleich diesem Wert, sonst `false`, auch wenn keiner besteht
     * (SPEC-441 Nr. 6 d)).
     */
    fun putBlock(tx: Transaction, tenantId: TenantId, block: RecalculationBlock, expectedVersion: Long?): Boolean

    /** Entfernt den Vermerk allein bei gespeicherter `version` = [expectedVersion], sonst `false`. */
    fun removeBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
        expectedVersion: Long,
    ): Boolean

    /**
     * Die Vermerke, höchstens [limit], aufsteigend nach `(objectId, attributeId)` wie bei `unattachedCauses`; [after]
     * ist der zuletzt gelesene Vermerk, die Seite beginnt hinter seiner Position, auch wenn kein Vermerk
     * sie mehr trägt.
     */
    fun blocks(tx: Transaction, tenantId: TenantId, after: RecalculationBlock?, limit: Int): List<RecalculationBlock>
}

/** Festgeschriebene Berechnungsstände der Neuberechnung nach SPEC-004 j). */
interface RecalculationStoreStands {
    /** Höchste festgeschriebene Aktivierungsfolge je Attribut desselben Pakets am Objekt. */
    fun completedSequences(tx: Transaction, tenantId: TenantId, objectId: UUID, packageId: String): Map<String, Long>

    /**
     * Schreibt [sequence] für [attributes] fort. Der Aufrufer hält die Objektsperre bis zum Commit. Ein höherer
     * gespeicherter Stand führt zu [TransactionFailed.Kind.CONFLICT]; gleiche Folgen sind wiederholbar.
     */
    fun recordCompletedSequence(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        packageId: String,
        attributes: Set<String>,
        sequence: Long,
    )
}

/**
 * Aufträge, offene Urheber, Vermerke und Stände der Neuberechnung (SPEC-441 Nr. 6). Der Port vereinigt seine
 * Teile nach der Schnittstellengrenze (SPEC-181) und deklariert keine Funktion selbst.
 */
interface RecalculationStore :
    RecalculationStoreJobs, RecalculationStoreInputs, RecalculationStoreBlocks, RecalculationStoreStands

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
