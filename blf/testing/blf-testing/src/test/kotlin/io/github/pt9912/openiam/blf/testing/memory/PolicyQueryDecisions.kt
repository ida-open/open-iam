package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExplanationReason
import io.github.pt9912.openiam.blf.api.MatchedRule
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PathStep
import io.github.pt9912.openiam.blf.api.PolicyLimits
import io.github.pt9912.openiam.blf.api.QueryDecision
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ModelSeed
import io.github.pt9912.openiam.blf.testing.RuleLimit
import io.github.pt9912.openiam.blf.testing.RuleSeed
import java.util.UUID

/**
 * Die Frage einer Abfrage: [action] an [objectId] des Typs [typeId], gestellt für die Identität [identityId]; [absent]
 * ist wahr, wenn sie nicht der Aufrufer ist (SPEC-387 Nr. 2).
 */
internal class Asked(
    val action: String,
    val typeId: String,
    val objectId: UUID?,
    val identityId: String?,
    val absent: Boolean,
)

/** Ergebnis der Entscheidung einer Frage mit dem, was `explain` zusätzlich nennt. */
internal class Decided(
    val outcome: QueryOutcome,
    val code: ErrorCode?,
    val complete: Boolean,
    val unconsidered: List<String>,
    val matched: List<MatchedRule>,
    val limits: PolicyLimits,
    val notActive: Boolean = false,
    val reason: ExplanationReason? = null,
) {
    fun toDecision(model: PackageRef?) = QueryDecision(outcome, code, complete, unconsidered, model)
}

/** Grenzen der Konfiguration, die die Entscheidung kennt (SPEC-390, SPEC-391). */
internal class DecisionLimits(val maxDepth: Int, val maxEffort: Int)

/**
 * Entscheidung nach SPEC-385 Nr. 2 und SPEC-387 Nr. 2, Nr. 6, Nr. 9, Nr. 10 über [ModelSeed]: Eine Regel trifft zu,
 * wenn Aktion, Typ, Objekt, Identität und Weg passen. Mit einer [PolicyQueryAnswerDefect] bricht sie genau die
 * Zusage, die der Name nennt.
 */
internal class PolicyQueryDecisions(
    private val defect: PolicyQueryAnswerDefect?,
    private val world: QueryWorld,
    private val limits: DecisionLimits,
) {
    private val zero = PolicyLimits(0, 0)

    private fun d(wanted: PolicyQueryAnswerDefect) = defect == wanted

    fun decide(tenantId: TenantId, model: ModelSeed, asked: Asked): Decided {
        val notActive = asked.identityId?.let { world.isActive(tenantId, it) } == false
        if (notActive && !d(PolicyQueryAnswerDefect.INACTIVE_IGNORED)) return inactive()
        val candidates = model.rules.filter {
            it.action == asked.action && it.typeId == asked.typeId && it.process == null
        }
        val skipped = skippedRules(model, asked)
        val considered = if (asked.absent && !d(PolicyQueryAnswerDefect.ABSENT_CALLER_RULES_CONSIDERED)) {
            candidates.filterNot { it.readsCaller }
        } else {
            candidates
        }
        val applicable = considered.filter { applies(tenantId, it, asked) }
        val failing = applicable.firstOrNull { it.fails != null }
        val read = Reading(tenantId, asked, skipped, applicable, considered)
        return if (failing != null) failed(failing, read) else decided(read)
    }

    private fun inactive() = Decided(
        QueryOutcome.DENY, ErrorCode.ACCESS_DENIED.takeIf { d(PolicyQueryAnswerDefect.INACTIVE_CODE) }, true,
        emptyList(), emptyList(), zero, notActive = true,
        reason = ExplanationReason.NO_PERMIT.takeIf { d(PolicyQueryAnswerDefect.INACTIVE_REASON) },
    )

    /** Regeln, die für eine abwesende Identität unberücksichtigt bleiben (SPEC-387 Nr. 10 e)). */
    private fun skippedRules(model: ModelSeed, asked: Asked): List<RuleSeed> {
        if (!asked.absent || d(PolicyQueryAnswerDefect.ABSENT_CALLER_RULES_CONSIDERED)) return emptyList()
        val rules = model.rules.filter { it.readsCaller && it.process == null && listed(it, asked) }
        return if (d(PolicyQueryAnswerDefect.UNCONSIDERED_PROHIBITION_MISSING)) {
            rules.filter { it.effect == RuleEffect.ALLOWANCE }
        } else {
            rules
        }
    }

    private fun listed(rule: RuleSeed, asked: Asked) =
        (rule.action == asked.action || d(PolicyQueryAnswerDefect.UNCONSIDERED_OTHER_ACTIONS)) &&
            (rule.typeId == asked.typeId || d(PolicyQueryAnswerDefect.UNCONSIDERED_OTHER_TYPES))

    private fun applies(tenantId: TenantId, rule: RuleSeed, asked: Asked, anyObject: Boolean = false): Boolean {
        val objectFits = anyObject || rule.objects.admits(asked.objectId)
        return objectFits && rule.identities.admits(asked.identityId) && holds(tenantId, rule, asked)
    }

    private fun <T : Any> Set<T>?.admits(value: T?) = this == null || (value != null && value in this)

    private fun holds(tenantId: TenantId, rule: RuleSeed, asked: Asked) =
        rule.path == null || d(PolicyQueryAnswerDefect.PATH_NOT_REQUIRED) || walk(tenantId, rule, asked) != null

    /** Der erste Weg über die Schritte der Regel vom Objekt zur Identität, oder `null`. */
    private fun walk(tenantId: TenantId, rule: RuleSeed, asked: Asked): List<PathStep>? {
        val identity = asked.identityId?.let(UUID::fromString) ?: return null
        var current = asked.objectId ?: return null
        val steps = ArrayList<PathStep>()
        val edges = world.edgesOf(tenantId)
        for (step in rule.path.orEmpty()) {
            val forward = step.direction == PathDirection.FORWARD
            val edge = edges.firstOrNull {
                it.relationId == step.relationId && (if (forward) it.from else it.to) == current
            } ?: return null
            val next = if (forward) edge.to else edge.from
            steps += PathStep(step.relationId, step.direction, current, next)
            current = next
        }
        return steps.takeIf { current == identity || d(PolicyQueryAnswerDefect.PATH_END_NOT_CHECKED) }
    }

    private fun failed(failing: RuleSeed, read: Reading): Decided {
        val base = limitsOf(read)
        val depth = when {
            failing.exceeds != RuleLimit.DEPTH -> base.depth
            d(PolicyQueryAnswerDefect.LIMIT_DEPTH_OFF_BY_ONE) -> limits.maxDepth + 1
            else -> limits.maxDepth
        }
        val effort = when {
            failing.exceeds != RuleLimit.EFFORT -> base.effort
            d(PolicyQueryAnswerDefect.LIMIT_EFFORT_OFF_BY_ONE) -> limits.maxEffort - 1
            else -> limits.maxEffort
        }
        val outcome = if (d(PolicyQueryAnswerDefect.LIMIT_FAILED_ALLOWS)) QueryOutcome.ALLOW else QueryOutcome.DENY
        val code = failing.fails.takeUnless { d(PolicyQueryAnswerDefect.LIMIT_CODE_LOST) }
        return Decided(outcome, code, true, emptyList(), matchedOf(read), PolicyLimits(depth, effort))
    }

    private fun limitsOf(read: Reading): PolicyLimits {
        val walked = read.applicable.filter { it.path != null }.map { walk(read.tenantId, it, read.asked)?.size ?: 0 }
        val longest = walked.maxOrNull() ?: 0
        val depth = when {
            d(PolicyQueryAnswerDefect.DEPTH_ZERO) -> 0
            d(PolicyQueryAnswerDefect.DEPTH_PLUS_ONE) && walked.isNotEmpty() -> longest + 1
            else -> longest
        }
        return PolicyLimits(depth, read.considered.size + walked.sum())
    }

    /** Alles, was die Entscheidung einer Frage ohne Scheitern liest. */
    private class Reading(
        val tenantId: TenantId,
        val asked: Asked,
        val skipped: List<RuleSeed>,
        val applicable: List<RuleSeed>,
        val considered: List<RuleSeed>,
    )

    private fun decided(read: Reading): Decided {
        val prohibited = read.applicable.any { it.effect == RuleEffect.PROHIBITION }
        val allowed = read.applicable.any { it.effect == RuleEffect.ALLOWANCE }
        val hidden = read.asked.action == "attribute.read" && !d(PolicyQueryAnswerDefect.DECISION_HIDE_AS_DENY)
        val denied = if (hidden) QueryOutcome.HIDE else QueryOutcome.DENY
        val base = when {
            allowed && d(PolicyQueryAnswerDefect.DECISION_ALLOWANCE_BEATS_PROHIBITION) -> QueryOutcome.ALLOW
            prohibited -> denied
            allowed -> QueryOutcome.ALLOW
            else -> QueryOutcome.DENY
        }
        val ids = read.skipped.map { it.ruleId }
        val sorted = if (d(PolicyQueryAnswerDefect.UNCONSIDERED_UNSORTED)) ids else ids.sorted()
        val outcome = absentOutcome(read, base, prohibited)
        val matched = matchedOf(read)
        val limits = limitsOf(read)
        val complete = holdsBack(read).isEmpty() || d(PolicyQueryAnswerDefect.ABSENT_COMPLETE)
        return Decided(outcome, null, complete, sorted, matched, limits, reason = reasonOf(outcome, prohibited))
    }

    /** Die unberücksichtigten Regeln, nach denen `complete` und `POSSIBLE` gelten: Erlaubnis und Verbot (Nr. 2). */
    private fun holdsBack(read: Reading) = if (d(PolicyQueryAnswerDefect.UNCONSIDERED_PROHIBITION_KEEPS_ALLOW)) {
        read.skipped.filter { it.effect == RuleEffect.ALLOWANCE }
    } else {
        read.skipped
    }

    private fun absentOutcome(read: Reading, base: QueryOutcome, prohibited: Boolean): QueryOutcome {
        if (!read.asked.absent) return base
        val keepsAllow = holdsBack(read).isEmpty() || d(PolicyQueryAnswerDefect.ABSENT_ALLOW_STAYS)
        return when {
            base == QueryOutcome.ALLOW && !keepsAllow -> QueryOutcome.POSSIBLE
            base == QueryOutcome.DENY && !prohibited && d(PolicyQueryAnswerDefect.UNCONSIDERED_ALLOWANCE_COUNTS) &&
                read.skipped.any { it.effect == RuleEffect.ALLOWANCE } -> QueryOutcome.POSSIBLE
            else -> base
        }
    }

    private fun reasonOf(outcome: QueryOutcome, prohibited: Boolean): ExplanationReason? = when {
        d(PolicyQueryAnswerDefect.REASON_NEVER) -> null
        d(PolicyQueryAnswerDefect.REASON_ALWAYS) && outcome == QueryOutcome.DENY -> ExplanationReason.NO_PERMIT
        d(PolicyQueryAnswerDefect.REASON_ON_ALLOW) && outcome == QueryOutcome.ALLOW -> ExplanationReason.NO_PERMIT
        outcome == QueryOutcome.DENY && !prohibited -> ExplanationReason.NO_PERMIT
        else -> null
    }

    private fun matchedOf(read: Reading): List<MatchedRule> {
        var rules = if (d(PolicyQueryAnswerDefect.MATCHED_OBJECT_IGNORED)) {
            read.considered.filter { applies(read.tenantId, it, read.asked, anyObject = true) }
        } else {
            read.applicable
        }
        if (d(PolicyQueryAnswerDefect.MATCHED_ONLY_DECIDING)) {
            val banned = rules.filter { it.effect == RuleEffect.PROHIBITION }
            rules = banned.ifEmpty { rules }
        }
        if (d(PolicyQueryAnswerDefect.MATCHED_FIRST_ONLY)) rules = rules.take(1)
        return rules.map { MatchedRule(it.ruleId, it.effect, path = pathOf(read.tenantId, it, read.asked)) }
    }

    private fun pathOf(tenantId: TenantId, rule: RuleSeed, asked: Asked): List<PathStep>? {
        if (d(PolicyQueryAnswerDefect.PATH_MISSING)) return null
        if (rule.path == null) return emptyList<PathStep>().takeIf { d(PolicyQueryAnswerDefect.PATH_ON_PLAIN) }
        val steps = walk(tenantId, rule, asked) ?: return null
        return when {
            d(PolicyQueryAnswerDefect.PATH_FROM_IDENTITY) -> steps.reversed()
            d(PolicyQueryAnswerDefect.PATH_DIRECTION_LOST) -> steps.map { it.copy(direction = PathDirection.FORWARD) }
            else -> steps
        }
    }
}
