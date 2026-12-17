package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.ResponsibilitySource
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.iam.identity.RecordDormancy
import java.time.Instant
import java.util.UUID

/** An die Betreiberverwahrung gebundener Lesepfad der Identitätskomposition. */
class ReferenceIdentityReads internal constructor(
    val principals: PrincipalIdentity,
    val dormancy: RecordDormancy,
    val objects: ObjectQueryPort,
)

/** Zugriffsdaten im gleichen Mandantenlesestand wie die Policy-Aufrufe. */
class ReferenceAccessReads internal constructor(
    val roles: EffectiveRoleSource,
    val planned: PlannedRelationSource,
    val responsibilities: ResponsibilitySource,
)

internal class IdentityReadAuthorization(
    private val delegate: AuthorizationStep,
    private val resolveActor: (Transaction, TenantId, Actor, String?, Instant) -> Pair<CallerIdentity?, ActorRecord>,
) : AuthorizationStep by delegate, MutationAuthorizationStep {
    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller =
        completeMutation(tx, context, delegate.resolve(tx, context, lock)).caller

    override fun beginMutation(tx: Transaction, context: SecurityContext): Caller =
        delegate.resolve(tx, context, LockMode.SHARED)

    override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller {
        val actor = Actor(caller.principal.issuer, caller.principal.principalId)
        val (identity, actorRecord) = try {
            resolveActor(tx, caller.tenantId, actor, context.identityId, caller.call.time)
        } catch (rejection: BlfException) {
            when (rejection.code) {
                ErrorCode.IDENTITY_CONTEXT_MISMATCH, ErrorCode.ACCESS_DENIED ->
                    throw contextRejection(caller, actor, context.identityId, rejection.code)
                else -> throw rejection
            }
        }
        return MutationCaller(caller.copy(identity = identity), actorRecord)
    }

    private fun contextRejection(caller: Caller, actor: Actor, claimed: String?, code: ErrorCode) =
        AuditedAuthorizationRejection(code, AuditEventDraft(
            tenantId = caller.tenantId,
            auditId = UUID.randomUUID(),
            actor = actor,
            action = "IDENTITY_CONTEXT_REJECTED",
            objectRef = ObjectRef("TENANT", null, caller.tenantId.value, null),
            occurredAt = caller.call.time,
            correlationId = caller.call.correlationId,
            outcome = "REJECTED",
            reasonCode = code.name,
            principalLink = AuditPrincipalLink.ContextRejected(claimed?.let(::canonicalUuid)),
        ))

    private fun canonicalUuid(text: String): UUID? = try {
        UUID.fromString(text).takeIf { it.toString() == text }
    } catch (_: IllegalArgumentException) {
        null
    }
}
