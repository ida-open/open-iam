package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Art des Gegenstands einer Frage (SPEC-382 Nr. 1 h), SPEC-383). */
enum class ResourceKind { OBJECT, NEW, ALL_OF_TYPE, ANY_OF_TYPE, RECORD, TENANT }

/** Geschlossene Menge der Datensatzarten (SPEC-383 Nr. 2). */
enum class RecordKind { ASSIGNMENT, ACCESS_REQUEST, CAMPAIGN }

/** Vorgeschlagene Beziehung einer Anlage (SPEC-382 Nr. 1: `proposedRelations`). */
data class ProposedRelation(val relationTypeId: String, val targetId: UUID)

/** Ein Prüfender einer Kampagne (SPEC-383 Nr. 2: `reviewers`). */
data class Reviewer(val identityId: String, val dormant: Boolean)

/**
 * Verknüpfte Personen und Gegenstände eines Datensatzes (SPEC-383 Nr. 2: `links`); was die Art nicht nennt, bleibt
 * `null` bzw. leer.
 */
data class RecordLinks(
    val beneficiary: String? = null,
    val requestedRole: String? = null,
    val requestedTarget: String? = null,
    val reviewers: List<Reviewer> = emptyList(),
)

/**
 * Gegenstand einer Frage (SPEC-382 Nr. 1 h)). `OBJECT` braucht Typ und Objekt, `NEW` einen Typ und
 * wahlweise ein Objekt. `ALL_OF_TYPE` und `ANY_OF_TYPE` führen nur den Typ, `TENANT` und `RECORD` keines
 * dieser beiden Felder. Andere Kombinationen weist der Konstruktor mit [IllegalArgumentException] ab.
 */
data class Resource(
    val kind: ResourceKind,
    val typeId: String?,
    val objectId: UUID? = null,
    val proposed: Map<String, ObjectValue>? = null,
    val proposedProtected: Set<String>? = null,
    val proposedRelations: List<ProposedRelation>? = null,
    val attributeId: String? = null,
    val explicit: Boolean = false,
    val relationTypeId: String? = null,
    val targetId: UUID? = null,
    val recordKind: RecordKind? = null,
    val recordId: String? = null,
    val fields: Map<String, String>? = null,
    val links: RecordLinks? = null,
) {
    init {
        require((kind in TYPED_KINDS) == (typeId != null)) { "allein TENANT und RECORD führen keinen Typ" }
        when (kind) {
            ResourceKind.OBJECT -> requireNotNull(objectId) { "OBJECT verlangt eine Objektkennung" }
            ResourceKind.NEW -> Unit
            ResourceKind.ALL_OF_TYPE, ResourceKind.ANY_OF_TYPE, ResourceKind.TENANT, ResourceKind.RECORD ->
                require(objectId == null) { "Diese Ressourcenart führt keine Objektkennung" }
        }
    }

    private companion object {
        val TYPED_KINDS = setOf(
            ResourceKind.OBJECT, ResourceKind.NEW, ResourceKind.ALL_OF_TYPE, ResourceKind.ANY_OF_TYPE,
        )
    }
}

data class Principal(val issuer: String, val principalId: String, val principalType: String?)

enum class IdentityKind { PERSON, SERVICE }

/** Identität eines Principals im Mandanten (SPEC-382 Nr. 1 c)); [active] ist nach c) bestimmt, nicht vom Port. */
data class CallerIdentity(val identityId: String, val kind: IdentityKind, val active: Boolean)

/** Nicht beendete Zuweisung einer Rolle mit den freigegebenen Berechtigungen der Rolle (SPEC-382 Nr. 1 c)). */
data class RoleGrant(val roleId: String, val assignmentId: String, val permissions: Set<String>)

/** Prozess, der statt eines Principals fragt (SPEC-382 Nr. 1 i)). */
data class PolicyProcess(val packageId: String, val definitionId: String)

data class Subject(
    val principal: Principal?,
    val systemRoles: Set<SystemRole>,
    val identity: CallerIdentity? = null,
    val roles: List<RoleGrant> = emptyList(),
    val process: PolicyProcess? = null,
)

data class Call(val time: Instant, val permissions: Set<String>, val correlationId: String)

/** Vorgesehene Beziehung, die mitzählt: allein ein Prüfender beim Anlegen einer Kampagne (SPEC-382 Nr. 1 f)). */
data class AssumedRelation(val kind: Kind, val campaignId: String, val identityId: String) {
    enum class Kind { REVIEWER }
}

/**
 * Frage an den Port (SPEC-382 Nr. 1). Eine Anfrage, deren [resource] `explicit` bei einer Aktion außerhalb von
 * `attribute.*` und `relation.*` trägt oder der bei `relation.*` `relationTypeId` oder `targetId` fehlt, lässt sich
 * nicht bilden (`IllegalArgumentException`, SPEC-382 Nr. 1 h)).
 */
data class PolicyRequest(
    val tenantId: TenantId,
    val action: String,
    val subject: Subject,
    val call: Call?,
    val resource: Resource,
    val assumed: List<AssumedRelation>? = null,
) {
    init {
        val relation = action.startsWith("relation.")
        require(!resource.explicit || relation || action.startsWith("attribute.")) {
            "explicit allein bei attribute.* und relation.*"
        }
        require(!relation || resource.relationTypeId != null && resource.targetId != null) {
            "relation.* nennt relationTypeId und targetId"
        }
    }
}

/** Frage der Installation (SPEC-382 Nr. 1): ohne Mandant, ohne Rollen und Identität. */
data class InstallationPolicyRequest(val action: String, val principal: Principal, val call: Call)

/** Stand des Modells, nach dem entschieden wurde (SPEC-382 Nr. 1). */
data class ModelStand(val packageId: String, val version: String, val sequence: Long)

/** Stand, dessen Prüfung beim Laden scheiterte (SPEC-382 Nr. 1 b)). */
data class RejectedStand(val packageId: String, val version: String, val digest: String)

/**
 * Entscheidung der Policy (SPEC-382 Nr. 1). Bei `DENY` sind alle Felder für eine fremde und eine unbekannte
 * Objektkennung bei sonst gleicher Anfrage gleich. [model] bezeichnet den ausgewerteten Stand im Geltungsraum
 * der Anfrage und folgt den Sichtbarkeitsregeln der Operation. [rejectedStand] gehört zum Ladefehler bei `FAILED`.
 */
data class PolicyDecision(
    val outcome: Outcome,
    val code: ErrorCode? = null,
    val model: ModelStand? = null,
    val rejectedStand: RejectedStand? = null,
) {
    enum class Outcome { ALLOW, DENY, HIDE, FAILED }
}

/**
 * Driven Port der Entscheidung (SPEC-382 Nr. 1); ausgelieferte Umsetzung `blf-policy`. Eine Umsetzung ohne eigenen
 * Bestand liest allein [PolicyReadView]; die Zusagen jeder Umsetzung hält `POL-CT` (SPEC-382 Nr. 8).
 */
interface PolicyPort {
    fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision

    /** Gleich viele Entscheidungen in der Reihenfolge der Anfragen; jede gleicht [decide] bei gleicher Sicht. */
    fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>): List<PolicyDecision>

    /** Entscheidung der Installation: allein `tenant.manage`, `rulepackage.submit` und `policy.model.simulate`. */
    fun decideInstallation(view: PolicyReadView, request: InstallationPolicyRequest): PolicyDecision

    /** Entfernt alle Festlegungen des Mandanten; idempotent (SPEC-382 Nr. 1 g)). */
    fun deleteTenant(tenantId: TenantId)
}

/** Verneinte Frage; [model] ist der Stand, nach dem die Policy entschieden hat (SPEC-123, SPEC-382 Nr. 1). */
class AuthorizationDenied(val model: ModelStand?) : BlfException(ErrorCode.ACCESS_DENIED)

/** Abweisung mit Audit nach dem Rollback durch den Anwendungsfall (SPEC-442). */
class AuditedAuthorizationRejection(code: ErrorCode, val event: AuditEventDraft) : BlfException(code)

/** Aufrufer nach Mandant, Principal und zugeordneter Identität (SPEC-440 Nr. 6). */
data class Caller(
    val tenantId: TenantId,
    val principal: Principal,
    val call: Call,
    val identity: CallerIdentity? = null,
)

data class Question(val action: String, val resource: Resource)

/** Autorisierungsschritt (SPEC-382 Nr. 2, Umsetzung `blf-security`); eine Abweisung wirft [BlfException]. */
interface AuthorizationStep {
    fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller

    fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision>
}

/** Der aufgelöste Aufrufer und sein fachlicher Urheber für die Mutation. */
data class MutationCaller(val caller: Caller, val actor: ActorRecord)

/** Mandant und Principal lassen sich um Ledger- und Teilnehmersperren herum getrennt auflösen (SPEC-440 Nr. 5). */
interface MutationAuthorizationStep : AuthorizationStep {
    fun beginMutation(tx: Transaction, context: SecurityContext): Caller

    fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller
}
