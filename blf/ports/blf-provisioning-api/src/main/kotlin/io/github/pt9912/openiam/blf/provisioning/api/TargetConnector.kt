package io.github.pt9912.openiam.blf.provisioning.api

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Duration
import java.util.UUID

/**
 * Driven Port der Provisionierungsbibliothek zu einem Zielsystem (SPEC-678). Die Umsetzung bildet technisch ab und
 * trifft keine fachliche Entscheidung; eine Operation, die ihr Deskriptor für die Klasse nicht nennt, weist sie mit
 * `CAPABILITY_MISSING` ab, ohne das Ziel aufzurufen.
 */
interface TargetConnector {
    /** Beschreibung dieser Umsetzung; jeder Aufruf liefert dieselbe. */
    fun descriptor(): ConnectorDescriptor

    /** Der Istzustand unter [resource]; ein nicht ganz gelesener Stand ist [ReadResult.Unreadable]. */
    fun read(session: TargetSession, resource: ResourceRef): ReadResult

    /** Eine Seite des Bestands der Klasse; [cursor] ist leer oder der `nextCursor` der Seite davor. */
    fun list(session: TargetSession, resourceClass: String, cursor: String?): InventoryPage

    /** Führt [operation] aus; unmittelbar vor jedem schreibenden Zielaufruf fragt die Umsetzung [guard]. */
    fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard): WriteOutcome
}

/** Rückfrage vor jedem schreibenden Zielaufruf; nach `STOP` sendet der Connector keinen mehr (SPEC-678 Nr. 1). */
fun interface WriteGuard {
    fun beforeWrite(): WritePermission
}

enum class WritePermission { PROCEED, STOP }

/**
 * Zugang eines Versuchs zu genau einer Bindung (SPEC-678 Nr. 1). [secrets] nennt allein Referenzen; die Werte löst der
 * Connector je Versuch über `SecretProvider` auf.
 */
data class TargetSession(
    val tenantId: TenantId,
    val binding: TargetBinding,
    val secrets: List<SecretRef>,
    val workloadIdentity: String?,
    val attemptId: UUID,
    val timeouts: ConnectorTimeouts,
)

/** Grenzen des Verbindungsaufbaus und des Zielaufrufs danach (SPEC-162, SPEC-163). */
data class ConnectorTimeouts(val connect: Duration, val request: Duration)

/** Inhalt eines Objekts, den seine Klasse in der Bindung nicht deklariert (SPEC-678 Nr. 1). */
enum class UndeclaredContent { NONE, PRESENT, UNDETERMINED }

/** Ob dasselbe Lesen nach einem Neustart des Ziels dasselbe zeigte (SPEC-678 Nr. 1). */
enum class Persistence { PERSISTED, TRANSIENT, UNDETERMINED }

/** Ergebnis von [TargetConnector.read]. Die Textform nennt weder Werte noch Mitglieder (SPEC-678 Nr. 3). */
sealed interface ReadResult {
    /** [active] steht allein bei einer Klasse mit `DISABLE`. */
    data class Found(
        val fields: Map<String, Set<TypedValue>>,
        val members: Set<String>,
        val active: Boolean?,
        val versionTag: String?,
        val ownershipMarker: Boolean?,
        val undeclared: UndeclaredContent,
        val persistence: Persistence,
    ) : ReadResult {
        override fun toString(): String = "Found(fields=${fields.keys}, members=${members.size}, active=$active)"
    }

    /** Das Objekt besteht nachweislich nicht. */
    data class Absent(val persistence: Persistence) : ReadResult

    data class Unreadable(val code: ErrorCode, val reasonCode: String?, val retryAfter: Duration?) : ReadResult
}

/** Ergebnis von [TargetConnector.list]. */
sealed interface InventoryPage {
    /** [complete] ist erst an der letzten Seite wahr und nur, wenn der ganze Bestand der Klasse gelesen ist. */
    data class Page(val items: List<InventoryItem>, val nextCursor: String?, val complete: Boolean) : InventoryPage {
        override fun toString(): String = "Page(items=${items.size}, complete=$complete)"
    }

    data class Unreadable(val code: ErrorCode, val reasonCode: String?) : InventoryPage
}

/** Ein Objekt des Bestands; [active] ist auch dann leer, wenn das Ziel es nicht nennt (SPEC-678 Nr. 1). */
data class InventoryItem(
    val externalKey: String,
    val fields: Map<String, Set<TypedValue>>,
    val members: Set<String>,
    val active: Boolean?,
    val versionTag: String?,
    val ownershipMarker: Boolean?,
    val undeclared: UndeclaredContent,
    val persistence: Persistence,
) {
    override fun toString(): String =
        "InventoryItem(fields=${fields.keys}, members=${members.size}, active=$active)"
}

/**
 * Eine Änderung an einer Ressource (SPEC-678 Nr. 1). [fields] nennt je Feld den ganzen zu schreibenden Wert: Eine leere
 * Menge entfernt ihn, ein nicht genanntes Feld bleibt. [members] nennt bei `CREATE` alle Mitglieder, bei `ADD_MEMBER`
 * und `REMOVE_MEMBER` allein die betroffenen, sonst keine.
 */
data class WriteOperation(
    val resource: ResourceRef,
    val op: Operation,
    val fields: Map<String, Set<TypedValue>>,
    val members: Set<String>,
    val idempotencyKey: String,
    val expectedVersionTag: String?,
    val targetIdentity: String?,
    val confirmedState: ConfirmedState?,
) {
    override fun toString(): String = "WriteOperation(resource=$resource, op=$op, fields=${fields.keys}, " +
        "members=${members.size}, confirmed=${confirmedState != null})"
}

/** Inhalt eines Objekts ohne Felder mit `secret` (SPEC-675 Nr. 1). */
data class ContentState(
    val fields: Map<String, Set<TypedValue>>,
    val members: Set<String>,
    val active: Boolean?,
) {
    override fun toString(): String = "ContentState(fields=${fields.keys}, members=${members.size}, active=$active)"
}

/** Der Stand, an den eine Operation gebunden ist (SPEC-678 Nr. 1, „Bestätigter Stand“). */
data class ConfirmedState(
    val content: ContentState,
    val identity: String?,
    val ownershipMarker: Boolean?,
    val versionTag: String?,
) {
    override fun toString(): String = "ConfirmedState(content=$content, ownershipMarker=$ownershipMarker)"
}

/** Ergebnis von [TargetConnector.apply]; `reasonCode` stammt aus [ConnectorDescriptor.reasonCodes]. */
sealed interface WriteOutcome {
    data class Applied(val versionTag: String?) : WriteOutcome {
        override fun toString(): String = "Applied"
    }

    /** Eine Anlage traf auf ein vorhandenes Objekt und änderte nichts daran. */
    data object AlreadyPresent : WriteOutcome

    data class Stopped(val reasonCode: String?, val retryAfter: Duration?) : WriteOutcome

    data class Rejected(val code: ErrorCode, val reasonCode: String?) : WriteOutcome

    data class Retryable(val code: ErrorCode, val reasonCode: String?, val retryAfter: Duration?) : WriteOutcome

    /** Der Ausgang mindestens eines gesendeten Aufrufs ist nicht bekannt. */
    data class Unknown(val code: ErrorCode, val reasonCode: String?, val retryAfter: Duration?) : WriteOutcome
}

/** Beschreibung einer Umsetzung (SPEC-678 Nr. 2); [connectorVersion] ist eine vollständige Version nach SemVer 2.0. */
data class ConnectorDescriptor(
    val targetKind: String,
    val connectorId: String,
    val connectorVersion: String,
    val classes: List<ConnectorClass>,
    val retrySafety: RetrySafety,
    val lateEffectBound: Duration?,
    val readAfterWrite: ReadAfterWrite,
    val inventory: InventoryCoverage,
    val ownershipMarker: Boolean,
    val concurrency: Concurrency,
    val reasonCodes: Set<String>,
)

enum class RetrySafety { CONVERGENT_SET, IDEMPOTENCY_KEY, CONDITIONAL_WRITE, NONE }

enum class ReadAfterWrite { STRONG, BOUNDED, NONE }

enum class InventoryCoverage { COMPLETE, PARTIAL }

enum class Concurrency { NONE, VERSION_TAG }

/**
 * Eine Klasse im Deskriptor. [fields] nennt allein Felder, deren Inhalt `read` vollständig zeigt; [membersWhenEmpty]
 * ist genau dann leer, wenn [operations] weder `ADD_MEMBER` noch `REMOVE_MEMBER` nennt (SPEC-678 Nr. 2).
 */
data class ConnectorClass(
    val resourceClass: String,
    val operations: Set<Operation>,
    val fields: List<ConnectorField>,
    val membersWhenEmpty: EmptyMeaning?,
    val partsGuarded: Boolean,
    val initialSecret: Boolean,
    val identityField: String?,
)

data class ConnectorField(val name: String, val whenEmpty: EmptyMeaning)

/** Was im Ziel gilt, wenn dort kein Eintrag steht (SPEC-678 Nr. 2, „Leeren“). */
enum class EmptyMeaning {
    /** Das Objekt kann dann etwas zulassen, das es mit einem Eintrag nicht zuließe. */
    UNRESTRICTED,

    /** Das ist ausgeschlossen, auch weil das Ziel ein Leeren nicht zulässt. */
    NOT_UNRESTRICTED,

    /** Die Umsetzung kann keines von beiden zusagen. */
    UNKNOWN,
}
