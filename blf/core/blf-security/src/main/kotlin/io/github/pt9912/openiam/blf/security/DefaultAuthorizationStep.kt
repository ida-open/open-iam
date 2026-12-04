package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

/**
 * Autorisierungsschritt (SPEC-382 Nr. 2): Mandant und Mandantenzustand in der Transaktion des Aufrufs, dann je Frage
 * der `PolicyPort`. `FAILED` weist mit seinem Code ab, `DENY` mit `ACCESS_DENIED`; `HIDE` gilt allein bei
 * `attribute.read`, bei jeder anderen Aktion wie `FAILED` mit `POLICY_UNAVAILABLE`; `FAILED` mit einem anderen Code als
 * `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED` ebenso (SPEC-382 Nr. 1 b)).
 *
 * Die Lesesicht bildet `policyData` in der Transaktion des Aufrufs für den Mandanten des Aufrufers.
 *
 * Grenze: ohne Zuordnung der Identität (SPEC-346), Systemrollen (`SystemRoleProvider`) und Rollen; `subject` trägt
 * allein den Principal.
 */
class DefaultAuthorizationStep(
    private val tenants: TenantRegistry,
    private val policy: PolicyPort,
    private val policyData: PolicyDataSource,
    private val clock: Clock,
) : AuthorizationStep {
    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
        if (context.issuer == SYSTEM_ISSUER) throw BlfException(ErrorCode.ACCESS_DENIED)
        val tenantId = TenantId(context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING))
        val tenant = tenants.find(tx, tenantId, lock)
        when (tenant?.state) {
            null, TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
            TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
            TenantState.ACTIVE -> Unit
        }
        return Caller(
            tenantId = tenantId,
            principal = Principal(context.issuer, context.principalId, context.principalType),
            call = Call(clock.now(), context.permissions, context.correlationId),
        )
    }

    override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
        // Der Adapter der Lesesicht kann beim Bilden der Sicht scheitern; das gilt wie eine nicht auswertbare Policy.
        val view = try {
            policyData.view(tx, TransactionScope.Tenant(caller.tenantId), null)
        } catch (failure: RuntimeException) {
            throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        }
        val subject = Subject(caller.principal, systemRoles = emptySet(), identity = caller.identity)
        val decisions = questions.map { question ->
            val request = PolicyRequest(caller.tenantId, question.action, subject, caller.call, question.resource)
            // Eine Umsetzung in Java kann null liefern; das gilt wie eine Ausnahme als unbekannte Antwort.
            val decision: PolicyDecision? = try {
                policy.decide(view, request)
            } catch (failure: RuntimeException) {
                null
            }
            decision ?: PolicyDecision(PolicyDecision.Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
        }
        questions.zip(decisions).forEach { (question, decision) ->
            when (decision.outcome) {
                PolicyDecision.Outcome.FAILED ->
                    throw BlfException(decision.code?.takeIf { it in FAILED_CODES } ?: ErrorCode.POLICY_UNAVAILABLE)
                PolicyDecision.Outcome.DENY -> throw BlfException(ErrorCode.ACCESS_DENIED)
                PolicyDecision.Outcome.HIDE ->
                    if (question.action != ATTRIBUTE_READ) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
                PolicyDecision.Outcome.ALLOW -> Unit
            }
        }
        return decisions
    }

    private companion object {
        const val SYSTEM_ISSUER = "system"
        const val ATTRIBUTE_READ = "attribute.read"

        /** Codes, die `FAILED` trägt; jeder andere gilt als unbekannte Antwort (SPEC-382 Nr. 1 b)). */
        val FAILED_CODES = setOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)
    }
}
