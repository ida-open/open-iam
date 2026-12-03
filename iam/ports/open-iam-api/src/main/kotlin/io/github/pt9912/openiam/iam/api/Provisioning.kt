package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Duration
import java.util.UUID

/** Zuordnung in einem Ziel (SPEC-450 Nr. 2); gleich bei gleichem `kind`, `name` und `qualifier`. */
data class TargetGrant(val kind: String, val name: String, val qualifier: String? = null)

/**
 * Abbildung eines Ziels (SPEC-452 Nr. 1) in der Teilmenge des Wegs: eine `ObjectMapping` je Quelltyp, die Zuordnungen
 * je Berechtigung und die Positivliste.
 */
data class TargetMapping(
    val schemaVersion: Int = 1,
    val scope: Map<String, List<String>>,
    val objects: List<ObjectMapping>,
    val entitlements: List<EntitlementGrants>,
    val positiveList: List<TargetGrant>,
    val allowDelete: Boolean = false,
)

/**
 * `ownershipMarker` nennt das Feld des Ziels, das das Kennzeichen der Anlage trägt (SPEC-365 Nr. 3 c)); ohne Angabe
 * schreibt ein Connector, der es braucht, nichts.
 */
data class ObjectMapping(
    val sourceTypeId: String,
    val objectClass: String,
    val accountRule: AccountRule,
    val correlation: Correlation,
    val ownershipMarker: String? = null,
)

data class AccountRule(val mode: Mode) {
    enum class Mode { ALL, ENTITLED }
}

/** Abgleichsmerkmal mit seinem Quellattribut (SPEC-452 Nr. 2 b)). */
data class Correlation(val target: String, val sourceAttributeId: String)

data class EntitlementGrants(val entitlement: String, val grants: List<TargetGrant>)

data class Endpoint(val scheme: String, val host: String, val port: Int)

/** Gegenstellen und Referenzen der Zugangsdaten einer Bindung (SPEC-450 Nr. 2, SPEC-357); nie ein Wert. */
data class TargetAccess(
    val bindingId: String,
    val endpoints: List<Endpoint>,
    val secretRefs: List<SecretRef>,
    val settings: Map<String, List<String>> = emptyMap(),
)

/**
 * Zeitgrenzen der Aufrufe eines Ziels: `TARGET_CONNECT_TIMEOUT` (SPEC-162) für den Verbindungsaufbau und
 * `TARGET_REQUEST_TIMEOUT` (SPEC-163) je Aufruf, in der Voreinstellung mit den Werten der Spezifikation; beide größer
 * null. Ein schreibender Aufruf geht nur, solange die Lease des Auftrags noch [writeBudget] gilt (SPEC-119 Nr. 3).
 * Kopplung: Die Komposition übergibt dieselbe Instanz dem Connector und `open-iam-provisioning`.
 */
data class TargetTimeouts(
    val connect: Duration = Duration.ofSeconds(5),
    val request: Duration = Duration.ofSeconds(30),
) {
    init {
        require(connect > Duration.ZERO && request > Duration.ZERO) { "Zeitgrenzen eines Ziels sind größer null" }
    }

    /** Summe beider Zeitgrenzen. */
    val writeBudget: Duration get() = connect.plus(request)
}

data class TargetRef(
    val tenantId: TenantId,
    val targetId: String,
    val mappingVersion: Long,
    val mapping: TargetMapping,
    val access: TargetAccess,
)

enum class TargetObjectState { ACTIVE, DISABLED, DELETED }

/**
 * Nachweis der Anlage eines Zielobjekts (SPEC-365 Nr. 3): ein Kennzeichen mit mindestens 128 Bit Zufall, das der
 * Connector vor dem Senden wählt und mit der Anlage ins Ziel schreibt.
 */
data class CreationProof(val marker: String)

/**
 * Zielvorgabe eines Zielobjekts (SPEC-450 Nr. 2 c)). Ein fehlendes `state` oder `assignments` heißt: nicht ändern und
 * nicht vergleichen; `assignments` ist sonst die vollständige Menge innerhalb der Positivliste. Ein fehlendes
 * `matchValue` heißt: Das Quellattribut des Abgleichsmerkmals hat keinen Wert (SPEC-340 Nr. 7 d)). `creation` setzt das
 * Framework je Versuch aus dem gespeicherten Nachweis der Anlage; es ist nicht Teil der Zielvorgabe des Auftrags
 * (SPEC-451 Nr. 1).
 */
data class TargetObject(
    val subjectId: UUID,
    val objectClass: String,
    val matchValue: TypedValue?,
    val externalId: String? = null,
    val state: TargetObjectState? = null,
    val assignments: List<TargetGrant>? = null,
    val creation: List<CreationProof> = emptyList(),
)

enum class FoundBy { EXTERNAL_ID, MATCH_VALUE }

enum class DifferenceKind { ATTRIBUTE, ASSIGN, REVOKE, ACTIVATE, DEACTIVATE, DELETE }

/**
 * Abweichung des Istzustands vom Sollzustand (SPEC-450 Nr. 5). `grant` führt bei `ASSIGN` und `REVOKE` die Zuordnung
 * mit Art und `qualifier`, bei den übrigen Arten fehlt es; `old` und `new` sind die Werte eines Felds vor und nach der
 * Änderung.
 */
data class Difference(
    val kind: DifferenceKind,
    val name: String,
    val grant: TargetGrant? = null,
    val old: List<TypedValue>? = null,
    val new: List<TypedValue>? = null,
)

/**
 * `marker` ist das Kennzeichen der Anlage, das das Objekt im Ziel trägt (SPEC-365 Nr. 3 c)); ohne eines `null`.
 * `stableId` ist die stabile Kennung, die das Ziel neben `externalId` führt (SPEC-450 Nr. 2); ohne eine `null`.
 */
data class ObservedObject(
    val externalId: String,
    val matchValue: TypedValue?,
    val foundBy: FoundBy,
    val state: TargetObjectState?,
    val assignments: List<TargetGrant>,
    val differences: List<Difference>,
    val marker: String? = null,
    val stableId: String? = null,
)

/** Antwort des Ziels als Wert, nicht als Ausnahme (SPEC-450 Nr. 7). */
data class ConnectorFailure(
    val errorClass: ErrorClass,
    val reasonCode: String? = null,
    val retryAfter: Duration? = null,
) {
    enum class ErrorClass { RETRYABLE, OUTCOME_UNKNOWN, PERMANENT, AMBIGUOUS }
}

/** Istzustand; bei einem Fehler ist `failure` gesetzt und `matches` leer (SPEC-450 Nr. 5). */
data class TargetState(val matches: List<ObservedObject>, val failure: ConnectorFailure? = null)

data class ProvisioningCommand(
    val commandId: String,
    val correlationId: String,
    val target: TargetRef,
    val obj: TargetObject,
)

/**
 * Stellt das Framework je `apply` bereit (SPEC-450 Nr. 2); der Connector ruft `beforeWrite` vor jedem schreibenden
 * Aufruf.
 */
interface ApplySession {
    fun beforeWrite(): WriteDecision

    /**
     * Meldet die vom Ziel gelieferte Kennung eines angelegten Objekts vor jedem weiteren Aufruf (SPEC-450 Nr. 6 c)).
     */
    fun recordDelivered(externalId: String)

    /**
     * Speichert den Nachweis der Anlage, bevor der anlegende Aufruf geht (SPEC-365 Nr. 3 c)); scheitert er, geht
     * keiner.
     */
    fun recordCreation(proof: CreationProof)
}

enum class WriteDecision { PROCEED, STOP }

/**
 * Ein Entzug des Aufrufs, den das Ziel dauerhaft abwies: `kind`, `name` und `grant` wie in `differences`, dazu der
 * `reasonCode` der Abweisung. Bei `REVOKE` ist `grant` gesetzt (SPEC-450 Nr. 2 h)).
 */
data class RejectedRevocation(
    val kind: DifferenceKind,
    val name: String,
    val reasonCode: String,
    val grant: TargetGrant? = null,
)

/**
 * Ergebnis von `apply` (SPEC-450 Nr. 2). `rejectedRevocations` nennt die abgewiesenen Entzüge in der Reihenfolge der
 * Entzüge im `apply`, angegeben auch leer; `null` heißt: Das Ziel liefert die Angabe nicht, oder es kann den
 * `reasonCode` eines abgewiesenen Entzugs nicht nennen (SPEC-450 Nr. 2 h)).
 */
data class ProvisioningResult(
    val outcome: Outcome,
    val externalId: String? = null,
    val failure: ConnectorFailure? = null,
    val rejectedRevocations: List<RejectedRevocation>? = null,
) {
    enum class Outcome { ACCEPTED, ALREADY_PRESENT, STOPPED, FAILED }
}

/**
 * Driven Port eines Provisionierungsziels (SPEC-093, SPEC-450), in der Teilmenge des Wegs: `readState` liest allein,
 * `apply` schreibt allein die Differenz zur Zielvorgabe. `ACCEPTED` ist kein Erfolgsnachweis; den gibt erst das Lesen
 * danach.
 */
interface ProvisioningTarget {
    val targetType: String

    /**
     * Das Maß zweier Zuordnungen, das der Connector bereitstellt (SPEC-450 Nr. 1, SPEC-138 Nr. 7, SPEC-452 Nr. 2 e));
     * das Framework vergleicht Zuordnungen allein darüber. Die Voreinstellung vergleicht Art, Name und `qualifier`
     * genau wie [TargetGrant].
     */
    fun sameGrant(a: TargetGrant, b: TargetGrant): Boolean = a == b

    fun readState(target: TargetRef, obj: TargetObject): TargetState

    fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult
}

/**
 * Meldung einer Änderung des Sollzustands, die kein Objekt schreibt (SPEC-451 Nr. 6), in der Transaktion des Aufrufers;
 * Umsetzung `open-iam-provisioning`. `correlationId` ist die der Änderung; die Aufträge tragen sie weiter.
 */
fun interface DesiredStateParticipant {
    fun changed(tx: Transaction, tenantId: TenantId, identityIds: List<UUID>, causes: CauseSet, correlationId: String)
}

data class WorkResult(val processed: Int, val more: Boolean)

/**
 * Driving Port der fälligen Provisionierungsaufträge eines Mandanten; Umsetzung `open-iam-provisioning`, Aufrufer ist
 * der Worker. `runDue` bearbeitet höchstens eine Gruppe; gleichzeitige Aufrufe wirken über Lease und Compare-and-Set je
 * Auftrag einmal (SPEC-119 Nr. 3).
 */
fun interface ProvisioningWorkPort {
    fun runDue(tenantId: TenantId): WorkResult
}
