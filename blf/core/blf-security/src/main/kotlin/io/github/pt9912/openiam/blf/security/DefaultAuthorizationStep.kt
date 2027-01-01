package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationDenied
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
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.SystemRoleProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.loadRejection
import io.github.pt9912.openiam.blf.security.frist.SystemRolesAtDecision
import java.util.UUID

/**
 * Autorisierungsschritt (SPEC-382 Nr. 2): Mandant und Mandantenzustand in der Transaktion des Aufrufs, dann je Frage
 * der `PolicyPort`. `FAILED` weist mit seinem Code ab, `DENY` mit `ACCESS_DENIED`; `HIDE` gilt allein bei
 * `attribute.read`, bei jeder anderen Aktion wie `FAILED` mit `POLICY_UNAVAILABLE`; `FAILED` mit einem anderen Code als
 * `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED` ebenso (SPEC-382 Nr. 1 b)).
 *
 * Die Lesesicht bildet `policyData` in der Transaktion des Aufrufs für den Mandanten des Aufrufers. Eine
 * `RejectedModelLoad`, eine andere `Exception` außer `TransactionFailed` und `ScopeViolation` oder kein Ergebnis weist
 * dabei mit `POLICY_UNAVAILABLE` ohne Stand ab; den Stand trägt allein die Prüfung beim Laden, die `PolicyPort.decide`
 * meldet (SPEC-382 Nr. 1 b)). `TransactionFailed`, `ScopeViolation` und ein `Error` erreichen den Aufrufer unverändert.
 *
 * Die gebundene Systemrolle wird je Entscheidung bestimmt. Die Zuordnung der Identität und der Katalogrollen
 * erfolgen außerhalb dieses Schritts.
 */
class DefaultAuthorizationStep(
    private val tenants: TenantRegistry,
    private val policy: PolicyPort,
    private val policyData: PolicyDataSource,
    private val clock: Clock,
    systemRoleProvider: SystemRoleProvider?,
) : AuthorizationStep {
    constructor(tenants: TenantRegistry, policy: PolicyPort, policyData: PolicyDataSource, clock: Clock) :
        this(tenants, policy, policyData, clock, null)

    private val systemRoles = systemRoleProvider?.let { SystemRolesAtDecision(it, clock) }

    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
        if (context.issuer == SYSTEM_ISSUER) throw BlfException(ErrorCode.ACCESS_DENIED)
        val tenantId = TenantId(context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING))
        val tenant = tenants.find(tx, tenantId, lock)
        if (tenant != null && tenant.tenantId != tenantId) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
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
        if (caller.identity?.active == false) {
            val started = System.nanoTime()
            runCatching { AuthorizationLog.inactiveIdentity(caller, questions.firstOrNull()?.action, clock.now(), started) }
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        if (questions.isEmpty()) return emptyList()
        val requests = questions.map { request(caller, it) }
        val view = try {
            policyAttempt(caller, requests.first().action) {
                policyData.view(tx, TransactionScope.Tenant(caller.tenantId), null)
            }
        } catch (_: RejectedModelLoad) {
            null
        } ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        return requests.map { request ->
            val decision = try {
                policyAttempt(caller, request.action) { policy.decide(view, request) }
                    ?: PolicyDecision(PolicyDecision.Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
            } catch (failure: RejectedModelLoad) {
                val stand = failure.stand
                rejectModel(caller, ErrorCode.POLICY_UNAVAILABLE, stand, failure.code)
            }
            requirePermission(caller, request.action, decision)
            decision
        }
    }

    private fun request(caller: Caller, question: Question): PolicyRequest {
        val roles = if (caller.principal.issuer == SYSTEM_ISSUER) emptySet()
        else systemRoles?.read(caller, question.action).orEmpty()
        if (question.action in RESERVED && SystemRole.SECURITY_OFFICER !in roles) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        val subject = Subject(caller.principal, systemRoles = roles, identity = caller.identity)
        return PolicyRequest(caller.tenantId, question.action, subject, caller.call, question.resource)
    }

    private fun requirePermission(caller: Caller, action: String, decision: PolicyDecision) {
        when (decision.outcome) {
            PolicyDecision.Outcome.FAILED -> rejectDecision(caller, decision)
            PolicyDecision.Outcome.DENY -> throw AuthorizationDenied(decision.model)
            PolicyDecision.Outcome.HIDE ->
                if (action != ATTRIBUTE_READ) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            PolicyDecision.Outcome.ALLOW -> Unit
        }
    }

    private fun rejectDecision(caller: Caller, decision: PolicyDecision): Nothing {
        val code = decision.code?.takeIf { it in FAILED_CODES } ?: ErrorCode.POLICY_UNAVAILABLE
        val stand = decision.rejectedStand ?: throw BlfException(code)
        rejectModel(caller, code, stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
    }

    private fun rejectModel(caller: Caller, code: ErrorCode, stand: RejectedStand, loadCode: ErrorCode): Nothing {
        throw AuditedAuthorizationRejection(code, stand.loadRejection(caller, loadCode, clock.now(), UUID.randomUUID()))
    }

    private inline fun <T> policyAttempt(caller: Caller, action: String, attempt: () -> T?): T? {
        val started = System.nanoTime()
        return try {
            attempt()
        } catch (failure: RejectedModelLoad) {
            throw failure
        } catch (failure: TransactionFailed) {
            throw failure
        } catch (failure: ScopeViolation) {
            throw failure
        } catch (failure: Error) {
            // Auch bei einem Fehler beim Loggen erreicht der ursprüngliche Laufzeitfehler den Aufrufer.
            runCatching { AuthorizationLog.aborted(caller, action, clock.now(), started) }
            throw failure
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            null
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val SYSTEM_ISSUER = "system"
        const val ATTRIBUTE_READ = "attribute.read"

        /** Die in SPEC-383 mit S gekennzeichneten Aktionen. */
        val RESERVED = setOf(
            "identity.lifecycle.release-hold",
            "identity.lifecycle.amend-due-exit",
            "sod.exception.approve",
            "recertification.escalation.decide",
        )

        /** Codes, die `FAILED` trägt; jeder andere gilt als unbekannte Antwort (SPEC-382 Nr. 1 b)). */
        val FAILED_CODES = setOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)
    }
}
