package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

enum class ResourceKind { OBJECT, NEW, ALL_OF_TYPE, TENANT }

/** Gegenstand einer Frage (SPEC-382 Nr. 1 h)); `TENANT` (mandantenweit, SPEC-383) führt keinen Typ. */
data class Resource(val kind: ResourceKind, val typeId: String?, val objectId: UUID? = null) {
    init {
        require((kind == ResourceKind.TENANT) == (typeId == null)) { "allein TENANT führt keinen Typ" }
    }
}

data class Principal(val issuer: String, val principalId: String, val principalType: String?)

data class Subject(val principal: Principal?, val systemRoles: Set<String>)

data class Call(val time: Instant, val permissions: Set<String>, val correlationId: String)

data class PolicyRequest(
    val tenantId: TenantId,
    val action: String,
    val subject: Subject,
    val call: Call?,
    val resource: Resource,
)

data class PolicyDecision(val outcome: Outcome, val code: ErrorCode? = null) {
    enum class Outcome { ALLOW, DENY, HIDE, FAILED }
}

/** Lesesicht der Operation, aus der eine Umsetzung ohne eigenen Bestand liest (SPEC-382 Nr. 1 a)). */
interface PolicyReadView {
    val tenantId: TenantId
}

/** Driven Port der Entscheidung (SPEC-382 Nr. 1); ausgelieferte Umsetzung `blf-policy`. */
fun interface PolicyPort {
    fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision
}

/** Aufrufer nach Mandant und Principal (SPEC-440 Nr. 6). */
data class Caller(val tenantId: TenantId, val principal: Principal, val call: Call)

data class Question(val action: String, val resource: Resource)

/** Autorisierungsschritt (SPEC-382 Nr. 2, Umsetzung `blf-security`); eine Abweisung wirft [BlfException]. */
interface AuthorizationStep {
    fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller

    fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision>
}
