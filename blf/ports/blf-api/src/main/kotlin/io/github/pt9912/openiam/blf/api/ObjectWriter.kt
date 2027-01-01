package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Objektänderungen des internen Schreibpfads (SPEC-440 Nr. 6). Der Aufrufer führt Replay über seine `commandId`. */
sealed interface ObjectWriteChange {
    val typeId: String
    val schemaVersion: String?
    val properties: Map<String, ObjectValue?>

    data class Create(
        override val typeId: String,
        override val schemaVersion: String?,
        override val properties: Map<String, ObjectValue>,
    ) : ObjectWriteChange

    data class Update(
        override val typeId: String,
        val objectId: UUID,
        val expectedVersion: Long,
        override val schemaVersion: String?,
        override val properties: Map<String, ObjectValue?>,
    ) : ObjectWriteChange
}

enum class WritePath { OBJECT_COMMAND, LEADING_MODULE }

enum class WriteValidations { APPLY, NONE }

/** Fachlicher Kontext der Änderung (SPEC-440 Nr. 6). */
data class WriteContext(
    val tenantId: TenantId,
    val causes: CauseSet,
    val actors: List<ActorRecord>,
    val correlationId: String,
    val path: WritePath,
    val validations: WriteValidations,
    val evaluations: List<AuditEvaluation>? = null,
)

/** Bindung an die öffnende Transaktion. [before] liefert den Zustand für die Autorisierung des Aufrufers. */
interface WriteHandle {
    val before: ObjectInstance?
}

data class AppliedObjectWrite(val changed: Boolean, val result: ObjectWriteResult)

/** Der Aufrufer reicht [changes] an Mitschreibende, [subjects] an den Ledger und [auditEvents] an den AuditWriter. */
data class AppliedWrite(
    val results: List<AppliedObjectWrite>,
    val auditEvents: List<AuditEventDraft>,
    val subjects: List<UUID>,
    val changes: List<ObjectChange>,
)

/**
 * Interner Schreibvertrag (SPEC-440 Nr. 6). Autorisierung, verwaltete Typen, Ledger, Audit-Append und Commit
 * liegen beim Aufrufer.
 *
 * Ein Aufruf trägt mindestens eine Änderung und mindestens einen Eintrag in `WriteContext.actors`; der erste stellt
 * den `actor` jedes Audit-Ereignisses, alle gehen in Wächter und Rechteprüfung ein. [apply] nimmt ein Handle dieses
 * Schreibers genau einmal. Ein Verstoß ist `IllegalArgumentException` vor jedem Datenzugriff, ohne Fehlercode und
 * ohne Audit.
 *
 * Grenze des Baustands: Mehrere Änderungen je Aufruf (Träger slice-770) und `WriteValidations.NONE` auch auf den
 * Wegen, die es zulassen (Träger slice-705), weist die Umsetzung mit derselben Ausnahme ab.
 */
interface ObjectWriter {
    fun prepare(tx: Transaction, tenantId: TenantId, changes: List<ObjectWriteChange>): CounterMode
    fun open(tx: Transaction, write: WriteContext, changes: List<ObjectWriteChange>): WriteHandle
    fun apply(handle: WriteHandle): AppliedWrite
}
