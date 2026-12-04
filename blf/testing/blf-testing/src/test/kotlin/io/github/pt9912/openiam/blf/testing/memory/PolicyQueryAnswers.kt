package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Explanation
import io.github.pt9912.openiam.blf.api.IdentityStatus
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyLimits
import io.github.pt9912.openiam.blf.api.QueryDecision
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QueryRequest
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ModelSeed
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures
import java.util.UUID

/** Der aktive Stand eines Mandanten: Kennung und Modell. */
internal class ActiveModel(val ref: PackageRef, val model: ModelSeed)

/** Konfiguration der Abfragen: `POLICY_BATCH_MAX`, `POLICY_QUERY_SCAN_SIZE`, `OBJECT_QUERY_MAX_LIMIT`. */
internal class AnswerConfig(val batchMax: Int, val scanSize: Int, val maxLimit: Int)

/** Was `check`, `explain` und die Listen teilen: Mandant, Berechtigung `policy.query` und die Entscheidung. */
internal class AnswerSupport(
    val defect: PolicyQueryAnswerDefect?,
    val world: QueryWorld,
    val decisions: PolicyQueryDecisions,
    val config: AnswerConfig,
) {
    fun d(wanted: PolicyQueryAnswerDefect) = defect == wanted

    fun invalid() = BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)

    fun tenantOf(context: SecurityContext) = TenantId(context.tenantId ?: throw invalid())

    /** Ob die Abfrage über [identityId] eine Frage über eine andere Identität als den Aufrufer ist. */
    fun isOther(context: SecurityContext, identityId: String) = identityId != context.identityId

    fun askedAbout(context: SecurityContext, subject: QuerySubject): String? = when (subject) {
        is QuerySubject.Self -> context.identityId
        is QuerySubject.Identity -> subject.identityId
    }

    /** Die Abfrage braucht `policy.query`, wenn sie über eine andere Identität fragt (SPEC-387 Nr. 4). */
    fun needsQuery(context: SecurityContext, subject: QuerySubject): Boolean {
        if (d(PolicyQueryAnswerDefect.QUERY_UNCHECKED)) return false
        val other = subject is QuerySubject.Identity && isOther(context, subject.identityId)
        return other || d(PolicyQueryAnswerDefect.QUERY_FOR_SELF)
    }

    /** Ob der Aufrufer `policy.query` an dem Objekt [objectId] des Typs [typeId] hält. */
    fun mayQuery(context: SecurityContext, active: ActiveModel?, typeId: String, objectId: UUID?): Boolean {
        if (active == null) return false
        val rules = if (d(PolicyQueryAnswerDefect.QUERY_PROHIBITION_IGNORED)) {
            active.model.rules.filter { it.effect == RuleEffect.ALLOWANCE }
        } else {
            active.model.rules
        }
        val asked = Asked(PolicyQueryFixtures.QUERY, typeId, objectId, context.identityId, absent = false)
        val decided = decisions.decide(tenantOf(context), ModelSeed(rules), asked)
        return decided.outcome == QueryOutcome.ALLOW
    }

    /** Der Stand, den eine Antwort nennt: der aktive, ohne aktives Modell keiner (SPEC-387 Nr. 9 f)). */
    fun modelOf(active: ActiveModel?, forgotten: PolicyQueryAnswerDefect): PackageRef? = when {
        active == null -> PackageRef("none", "0", "0").takeIf { d(PolicyQueryAnswerDefect.NO_MODEL_NAMES_MODEL) }
        d(forgotten) -> null
        else -> active.ref
    }
}

/** `check` und `explain` im Speicher (SPEC-387 Nr. 2 bis Nr. 6, Nr. 9, Nr. 10). */
internal class PolicyQueryAnswers(private val support: AnswerSupport) {
    private fun d(wanted: PolicyQueryAnswerDefect) = support.d(wanted)

    private fun modelRef(active: ActiveModel?) = support.modelOf(active, PolicyQueryAnswerDefect.DECISION_WITHOUT_MODEL)

    fun check(context: SecurityContext, active: ActiveModel?, requests: List<QueryRequest>): List<QueryDecision> {
        if (batchRejected(requests.size)) throw support.invalid()
        val results = requests.map { entry(context, active, it) }
        return when {
            d(PolicyQueryAnswerDefect.CHECK_REVERSED) -> results.reversed()
            d(PolicyQueryAnswerDefect.CHECK_DROPS_LAST) -> results.dropLast(1)
            else -> results
        }
    }

    private fun batchRejected(size: Int) = when {
        d(PolicyQueryAnswerDefect.CHECK_BATCH_UNLIMITED) -> false
        d(PolicyQueryAnswerDefect.CHECK_BATCH_REJECTS_MAX) -> size >= support.config.batchMax
        d(PolicyQueryAnswerDefect.CHECK_BATCH_MAX_PLUS_ONE) -> size > support.config.batchMax + 1
        d(PolicyQueryAnswerDefect.CHECK_BATCH_EMPTY_REJECTED) -> size == 0 || size > support.config.batchMax
        else -> size > support.config.batchMax
    }

    private fun entry(context: SecurityContext, active: ActiveModel?, request: QueryRequest): QueryDecision {
        if (active == null) return withoutModel()
        val denied = refused(context, active, request)
        if (denied && d(PolicyQueryAnswerDefect.QUERY_FAILS_THE_CALL)) throw BlfException(ErrorCode.ACCESS_DENIED)
        if (denied) return QueryDecision(QueryOutcome.DENY, ErrorCode.ACCESS_DENIED, true, emptyList(), active.ref)
        return answer(context, active, request).toDecision(modelRef(active))
    }

    private fun withoutModel(): QueryDecision {
        val outcome = if (d(PolicyQueryAnswerDefect.NO_MODEL_ALLOWS)) QueryOutcome.ALLOW else QueryOutcome.DENY
        return QueryDecision(outcome, null, true, emptyList(), modelRef(null))
    }

    private fun refused(context: SecurityContext, active: ActiveModel, request: QueryRequest): Boolean {
        if (!support.needsQuery(context, request.subject)) return false
        val identity = support.askedAbout(context, request.subject)
        return !support.mayQuery(context, active, PolicyQueryFixtures.IDENTITY_TYPE, identity?.let(UUID::fromString))
    }

    private fun answer(context: SecurityContext, active: ActiveModel, request: QueryRequest): Decided {
        val identity = support.askedAbout(context, request.subject)
        val other = request.subject is QuerySubject.Identity && support.isOther(context, identity.orEmpty())
        val absent = other || when (request.subject) {
            is QuerySubject.Identity -> d(PolicyQueryAnswerDefect.ASK_OWN_AS_ABSENT)
            is QuerySubject.Self -> d(PolicyQueryAnswerDefect.SELF_AS_ABSENT)
        }
        val resource = request.resource
        val asked = Asked(request.action, resource.typeId.orEmpty(), resource.objectId, identity, absent)
        return support.decisions.decide(support.tenantOf(context), active.model, asked)
    }

    fun explain(context: SecurityContext, active: ActiveModel?, request: QueryRequest): Explanation {
        if (active == null) return Explanation(withoutModel(), limits = PolicyLimits(0, 0))
        if (refused(context, active, request)) throw BlfException(ErrorCode.ACCESS_DENIED)
        val found = answer(context, active, request)
        val status = when {
            found.notActive && !d(PolicyQueryAnswerDefect.INACTIVE_STATUS_MISSING) -> IdentityStatus.NOT_ACTIVE
            d(PolicyQueryAnswerDefect.INACTIVE_STATUS_ON_ACTIVE) -> IdentityStatus.NOT_ACTIVE
            else -> null
        }
        val decision = found.toDecision(modelRef(active))
        return Explanation(decision, status, found.reason, found.matched, found.limits)
    }
}
