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
import java.util.Arrays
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
        val read = reading(tenantId, model, asked)
        if (notActive && !d(PolicyQueryAnswerDefect.INACTIVE_IGNORED)) return inactive(read)
        val failing = read.applicable.firstOrNull { it.fails != null }
        return if (failing != null) failed(failing, read) else decided(read)
    }

    private fun reading(tenantId: TenantId, model: ModelSeed, asked: Asked): Reading {
        val candidates = model.rules.filter {
            it.action == asked.action && it.typeId == asked.typeId && it.process == null
        }
        val considered = if (asked.absent && !d(PolicyQueryAnswerDefect.ABSENT_CALLER_RULES_CONSIDERED)) {
            candidates.filterNot { it.readsCaller }
        } else {
            candidates
        }
        val applicable = considered.filter { applies(tenantId, it, asked) }
        return Reading(tenantId, asked, skippedRules(model, asked), applicable, considered)
    }

    /** `complete` folgt allein dem Handelnden (SPEC-387 Nr. 11 a)); [broken] nennt die Verletzung, die es bricht. */
    private fun completeOf(asked: Asked, broken: PolicyQueryAnswerDefect) = !asked.absent || d(broken)

    private fun inactive(read: Reading) = Decided(
        QueryOutcome.DENY, ErrorCode.ACCESS_DENIED.takeIf { d(PolicyQueryAnswerDefect.INACTIVE_CODE) },
        completeOf(read.asked, PolicyQueryAnswerDefect.INACTIVE_COMPLETE),
        read.skipped.map { it.ruleId }.sorted().takeUnless { d(PolicyQueryAnswerDefect.INACTIVE_UNCONSIDERED_EMPTY) }
            .orEmpty(),
        if (d(PolicyQueryAnswerDefect.INACTIVE_MATCHED)) matchedOf(read) else emptyList(),
        if (d(PolicyQueryAnswerDefect.INACTIVE_LIMITS)) PolicyLimits(1, 1) else zero, notActive = true,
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
        rule.path == null || d(PolicyQueryAnswerDefect.PATH_NOT_REQUIRED) || walk(tenantId, rule, asked).steps != null

    /** Die Suche nach dem Weg der Regel vom Objekt zur Identität (SPEC-385 Nr. 5). */
    private fun walk(tenantId: TenantId, rule: RuleSeed, asked: Asked): PathResult {
        val identity = asked.identityId?.let(UUID::fromString)
        return PathSearch(world.edgesOf(tenantId), defect).search(rule.path.orEmpty(), asked.objectId, identity)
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
        val skipped = read.skipped.map { it.ruleId }.takeUnless { d(PolicyQueryAnswerDefect.FAILED_UNCONSIDERED_EMPTY) }
        val matched = if (d(PolicyQueryAnswerDefect.FAILED_MATCHED)) matchedOf(read) else emptyList()
        val reason = ExplanationReason.NO_PERMIT.takeIf { d(PolicyQueryAnswerDefect.FAILED_REASON) }
        return Decided(
            outcome, code, completeOf(read.asked, PolicyQueryAnswerDefect.FAILED_COMPLETE), skipped.orEmpty().sorted(),
            matched, PolicyLimits(depth, effort), reason = reason,
        )
    }

    private fun limitsOf(read: Reading): PolicyLimits {
        val walked = read.considered.filter { it.path != null }.map { walk(read.tenantId, it, read.asked) }
        val longest = walked.maxOfOrNull { it.depth } ?: 0
        val depth = when {
            d(PolicyQueryAnswerDefect.DEPTH_ZERO) -> 0
            d(PolicyQueryAnswerDefect.DEPTH_PLUS_ONE) && walked.isNotEmpty() -> longest + 1
            d(PolicyQueryAnswerDefect.DEPTH_IS_PATH_LENGTH) -> walked.maxOfOrNull { it.steps?.size ?: 0 } ?: 0
            else -> longest
        }
        return PolicyLimits(depth, read.considered.size + walked.sumOf { it.examined })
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
        val complete = !incomplete(read) || d(PolicyQueryAnswerDefect.ABSENT_COMPLETE)
        return Decided(outcome, null, complete, sorted, matched, limits, reason = reasonOf(outcome, prohibited))
    }

    /** Die unberücksichtigten Regeln, nach denen `complete` und `POSSIBLE` gelten: Erlaubnis und Verbot (Nr. 2). */
    private fun holdsBack(read: Reading) = if (d(PolicyQueryAnswerDefect.UNCONSIDERED_PROHIBITION_KEEPS_ALLOW)) {
        read.skipped.filter { it.effect == RuleEffect.ALLOWANCE }
    } else {
        read.skipped
    }

    /** Das Ergebnis über eine abwesende Identität ist auch ohne unberücksichtigte Regel unvollständig (Nr. 11 a)). */
    private fun incomplete(read: Reading): Boolean {
        if (!read.asked.absent) return false
        val needsARule = d(PolicyQueryAnswerDefect.ABSENT_WITHOUT_RULE_COMPLETE) ||
            d(PolicyQueryAnswerDefect.UNCONSIDERED_PROHIBITION_KEEPS_ALLOW)
        return !needsARule || holdsBack(read).isNotEmpty()
    }

    private fun absentOutcome(read: Reading, base: QueryOutcome, prohibited: Boolean): QueryOutcome {
        if (!read.asked.absent) return base
        val keepsAllow = !incomplete(read) || d(PolicyQueryAnswerDefect.ABSENT_ALLOW_STAYS)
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
        if (d(PolicyQueryAnswerDefect.MATCHED_UNCONSIDERED_LISTED)) rules = rules + read.skipped
        rules = arranged(rules)
        if (d(PolicyQueryAnswerDefect.MATCHED_PER_PERMISSION)) rules = rules.distinctBy { it.permission ?: it.ruleId }
        if (d(PolicyQueryAnswerDefect.MATCHED_FIRST_ONLY)) rules = rules.take(1)
        return rules.map { entryOf(read, it) }
    }

    private fun entryOf(read: Reading, rule: RuleSeed) = MatchedRule(
        rule.ruleId, rule.effect,
        roleId = "role".takeIf { rule.permission == null && d(PolicyQueryAnswerDefect.MATCHED_ROLE_ON_PLAIN) },
        permission = when {
            d(PolicyQueryAnswerDefect.MATCHED_PERMISSION_LOST) -> null
            d(PolicyQueryAnswerDefect.MATCHED_PERMISSION_INVENTED) -> rule.permission ?: "none"
            else -> rule.permission
        },
        path = pathOf(read.tenantId, rule, read.asked),
    )

    /** `matched` steht aufsteigend nach `ruleId` in der Bytefolge von UTF-8 (SPEC-387 Nr. 11 c)). */
    private fun arranged(rules: List<RuleSeed>) = when {
        d(PolicyQueryAnswerDefect.MATCHED_UNSORTED) -> rules
        d(PolicyQueryAnswerDefect.MATCHED_CASE_INSENSITIVE) -> rules.sortedBy { it.ruleId.lowercase() }
        d(PolicyQueryAnswerDefect.MATCHED_UTF16_ORDER) -> rules.sortedBy { it.ruleId }
        else -> rules.sortedWith { a, b ->
            Arrays.compareUnsigned(a.ruleId.toByteArray(Charsets.UTF_8), b.ruleId.toByteArray(Charsets.UTF_8))
        }
    }

    private fun pathOf(tenantId: TenantId, rule: RuleSeed, asked: Asked): List<PathStep>? {
        if (d(PolicyQueryAnswerDefect.PATH_MISSING)) return null
        if (rule.path == null) return emptyList<PathStep>().takeIf { d(PolicyQueryAnswerDefect.PATH_ON_PLAIN) }
        val steps = walk(tenantId, rule, asked).steps ?: return null
        return when {
            d(PolicyQueryAnswerDefect.PATH_FROM_IDENTITY) -> steps.reversed()
            d(PolicyQueryAnswerDefect.PATH_DIRECTION_LOST) -> steps.map { it.copy(direction = PathDirection.FORWARD) }
            d(PolicyQueryAnswerDefect.PATH_REVERSE_SWAPPED) -> steps.map {
                if (it.direction == PathDirection.REVERSE) it.copy(fromId = it.toId, toId = it.fromId) else it
            }
            else -> steps
        }
    }
}
