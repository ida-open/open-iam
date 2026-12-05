package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Explanation
import io.github.pt9912.openiam.blf.api.IdentityResult
import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.ObjectResult
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyQueryPort
import io.github.pt9912.openiam.blf.api.QueryDecision
import io.github.pt9912.openiam.blf.api.QueryObject
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QueryRequest
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.RightsRelevant
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.SimulationActor
import io.github.pt9912.openiam.blf.api.SimulationRequest
import io.github.pt9912.openiam.blf.api.SimulationResult
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.testing.ModelSeed
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixture
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures
import io.github.pt9912.openiam.blf.testing.RuleSeed
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

/**
 * `PolicyQueryPort` im Speicher mit der Fixture dahinter, für `checkModel` und `simulate` (SPEC-387 Nr. 8, Nr. 9): Die
 * Modelle sind [ModelSeed]; eine Regel trifft zu, wenn Aktion und Typ gleich sind, und die Entscheidung folgt SPEC-385
 * Nr. 2, mit `DENY` für einen Typ ohne Regel. `check` und `explain` beantwortet [PolicyQueryAnswers], `objects` und
 * `identities` [PolicyQueryListings], je über die Objekte, Identitäten und Beziehungen der Fixture; eine Identität in
 * `simulate` wertet es wie `SELF`.
 */
class MemoryPolicyQuery(
    private val defect: PolicyQueryDefect?,
    override val batchMax: Int = 1000,
    private val answerDefect: PolicyQueryAnswerDefect? = null,
    override val scanSize: Int = 1000,
    override val maxLimit: Int = 1000,
    override val maxDepth: Int = 16,
    override val maxEffort: Int = 10000,
) : PolicyQueryPort, PolicyQueryFixture {
    private class Stand(val ref: PackageRef, val scope: TenantId?, val model: ModelSeed?)

    private class Verdict(val outcome: TestOutcome, val code: ErrorCode?)

    private val stands = ArrayList<Stand>()
    private val active = LinkedHashMap<TenantId?, PackageRef>()
    private val world = QueryWorld()
    private val support = AnswerSupport(
        answerDefect, world, PolicyQueryDecisions(answerDefect, world, DecisionLimits(maxDepth, maxEffort)),
        AnswerConfig(batchMax, scanSize, maxLimit),
    )
    private val answers = PolicyQueryAnswers(support)
    private val listings = PolicyQueryListings(support)

    override fun addObject(tenantId: TenantId, typeId: String, objectId: UUID) =
        world.addObject(tenantId, typeId, objectId)

    override fun addIdentity(tenantId: TenantId, identityId: String, active: Boolean) {
        world.addObject(tenantId, PolicyQueryFixtures.IDENTITY_TYPE, UUID.fromString(identityId))
        world.addIdentity(tenantId, identityId, active)
    }

    override fun relate(tenantId: TenantId, relationId: String, fromId: UUID, toId: UUID) =
        world.relate(tenantId, Edge(relationId, fromId, toId))

    override fun principalFor(tenantId: TenantId, identityId: String) =
        principal(tenantId).copy(identityId = identityId)

    /** Der aktive Stand des Geltungsraums von [context]; mit [fallsBack] als Verletzung auch der eines anderen. */
    @Synchronized
    private fun activeOf(context: SecurityContext, fallsBack: PolicyQueryAnswerDefect): ActiveModel? {
        val scope = scopeOf(context)
        val fallback = answerDefect == fallsBack
        val ref = active[scope] ?: active.values.firstOrNull().takeIf { fallback } ?: return null
        val model = stands.first { it.ref == ref && (it.scope == scope || fallback) }.model ?: return null
        return ActiveModel(ref, model)
    }

    @Synchronized
    override fun submit(tenantId: TenantId?, model: ModelSeed, packageId: String, version: String): PackageRef {
        val ref = PackageRef(packageId, version, digestOf("$packageId|$version|$model"))
        stands += Stand(ref, tenantId, model)
        return ref
    }

    @Synchronized
    override fun submitRulePackage(tenantId: TenantId?): PackageRef {
        val ref = PackageRef("rule-package", "1", digestOf("rule-package|1|Regelpaket"))
        stands += Stand(ref, tenantId, null)
        return ref
    }

    @Synchronized
    override fun activate(tenantId: TenantId?, ref: PackageRef) {
        active[tenantId] = ref
    }

    @Synchronized
    override fun activeModel(tenantId: TenantId?): PackageRef? = active[tenantId]

    override fun principal(tenantId: TenantId?) = SecurityContext(
        "caller", "USER", "contract-issuer", tenantId?.value, null, emptySet(), Instant.parse("2030-06-01T00:00:00Z"),
        "corr-caller",
    )

    @Synchronized
    override fun checkModel(context: SecurityContext, packageRef: PackageRef): ModelCheckReport {
        support.refuseCaller(context, emptyList())
        val scope = scopeOf(context)
        val current = activeSeed(scope) ?: foreignSeed(scope, PolicyQueryDefect.CHECK_MODEL_FALLS_BACK, grants = false)
        if (defect == PolicyQueryDefect.CHECK_FORM_BEFORE_PERMISSION) resolve(scope, packageRef)
        val needsGrant = if (current != null) defect != PolicyQueryDefect.CHECK_PERMISSION_UNCHECKED else
            defect == PolicyQueryDefect.CHECK_PERMISSION_WITHOUT_ACTIVE
        if (needsGrant && !(current?.let(::granted) ?: false)) throw BlfException(ErrorCode.ACCESS_DENIED)
        val model = resolve(scope, packageRef)
        return ModelCheckReport(contentErrors(model), testResults(model), rightsRelevant(model))
    }

    @Synchronized
    override fun simulate(
        context: SecurityContext,
        packageRef: PackageRef,
        requests: List<SimulationRequest>,
    ): List<SimulationResult> {
        support.refuseCaller(context, emptyList())
        val scope = scopeOf(context)
        val current = activeSeed(scope) ?: foreignSeed(scope, PolicyQueryDefect.SIMULATE_FALLS_BACK, grants = true)
        if (defect == PolicyQueryDefect.SIMULATE_FORM_BEFORE_PERMISSION) resolve(scope, packageRef)
        if (defect == PolicyQueryDefect.SIMULATE_BATCH_BEFORE_PERMISSION && batchRejected(requests.size)) {
            throw invalid()
        }
        if (current == null) {
            if (defect != PolicyQueryDefect.SIMULATE_WITHOUT_ACTIVE) throw BlfException(ErrorCode.ACCESS_DENIED)
        } else if (defect != PolicyQueryDefect.SIMULATE_PERMISSION_UNCHECKED && !granted(current)) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        val draft = resolve(scope, packageRef)
        if (batchRejected(requests.size)) throw invalid()
        val results = requests.map { result(it, draft, packageRef, current, active[scope]) }
        if (defect == PolicyQueryDefect.SIM_ACTIVATES_DRAFT) active[scope] = packageRef
        return when (defect) {
            PolicyQueryDefect.SIM_REVERSED -> results.reversed()
            PolicyQueryDefect.SIM_DROPS_LAST -> results.dropLast(1)
            else -> results
        }
    }

    override fun check(context: SecurityContext, requests: List<QueryRequest>): List<QueryDecision> =
        answers.check(context, activeOf(context, PolicyQueryAnswerDefect.ACTIVE_FALLS_BACK_CHECK), requests)

    override fun explain(context: SecurityContext, request: QueryRequest): Explanation =
        answers.explain(context, activeOf(context, PolicyQueryAnswerDefect.ACTIVE_FALLS_BACK_EXPLAIN), request)

    override fun objects(
        context: SecurityContext,
        subject: QuerySubject,
        action: String,
        typeId: String,
        attributeId: String?,
        relationTypeId: String?,
        targetId: UUID?,
        cursor: String?,
        limit: Int?,
    ): ObjectResult = listings.objects(
        context, activeOf(context, PolicyQueryAnswerDefect.ACTIVE_FALLS_BACK_OBJECTS), subject,
        ListRequest(action, attributeId, relationTypeId, targetId, cursor, limit), typeId,
    )

    override fun identities(
        context: SecurityContext,
        action: String,
        resource: QueryObject,
        attributeId: String?,
        relationTypeId: String?,
        targetId: UUID?,
        cursor: String?,
        limit: Int?,
    ): IdentityResult = listings.identities(
        context, activeOf(context, PolicyQueryAnswerDefect.ACTIVE_FALLS_BACK_IDENTITIES), resource,
        ListRequest(action, attributeId, relationTypeId, targetId, cursor, limit),
    )

    private fun scopeOf(context: SecurityContext) = context.tenantId?.let(::TenantId)

    private fun digestOf(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }

    private fun activeSeed(scope: TenantId?): ModelSeed? =
        active[scope]?.let { ref -> stands.first { it.scope == scope && it.ref == ref }.model }

    /** Mit [fallsBack] als Verletzung ein aktiver Stand eines anderen Geltungsraums mit oder ohne die Erlaubnis. */
    private fun foreignSeed(scope: TenantId?, fallsBack: PolicyQueryDefect, grants: Boolean): ModelSeed? =
        if (defect != fallsBack) null else active.keys.filter { it != scope }.mapNotNull(::activeSeed)
            .firstOrNull { granted(it) == grants }

    private fun granted(model: ModelSeed): Boolean {
        val ignored = defect == PolicyQueryDefect.PERMISSION_PROHIBITION_IGNORED
        val rules = model.rules.filter { !ignored || it.isAllowance() }
        return verdict(ModelSeed(rules), null, PolicyQueryFixtures.SIMULATE, null).outcome == TestOutcome.ALLOW
    }

    private fun RuleSeed.isAllowance() = effect == RuleEffect.ALLOWANCE

    private fun invalid() = BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)

    private fun wellFormed(ref: PackageRef): Boolean {
        val form = when (defect) {
            PolicyQueryDefect.REF_LENGTH_SHORT -> Regex("[A-Za-z0-9._-]{1,63}")
            PolicyQueryDefect.REF_PATTERN_NARROW -> Regex("[A-Za-z0-9]{1,64}")
            else -> Regex("[A-Za-z0-9._-]{1,64}")
        }
        return form.matches(ref.packageId) && form.matches(ref.version)
    }

    private fun resolve(scope: TenantId?, ref: PackageRef): ModelSeed {
        if (!wellFormed(ref)) throw invalid()
        val found = stands.firstOrNull { matches(it, scope, ref) }
        if (found == null) {
            if (defect == PolicyQueryDefect.REF_UNKNOWN_ACCEPTED) return ModelSeed(emptyList())
            throw invalid()
        }
        val model = found.model
        if (model == null) {
            if (defect == PolicyQueryDefect.REF_RULE_PACKAGE_ACCEPTED) return ModelSeed(emptyList())
            throw invalid()
        }
        return model
    }

    private fun matches(stand: Stand, scope: TenantId?, ref: PackageRef) =
        (stand.scope == scope || defect == PolicyQueryDefect.REF_SCOPE_IGNORED) &&
            stand.ref.packageId == ref.packageId &&
            (stand.ref.version == ref.version || defect == PolicyQueryDefect.REF_VERSION_IGNORED) &&
            (stand.ref.digest == ref.digest || defect == PolicyQueryDefect.REF_DIGEST_IGNORED)

    private fun contentErrors(model: ModelSeed): List<ModelContentError> {
        if (defect == PolicyQueryDefect.ERRORS_DROPPED) return emptyList()
        return ContentErrorOrder.arrange(defect, model.faults.map {
            ModelContentError(
                if (defect == PolicyQueryDefect.ERRORS_CODE_GENERIC) ErrorCode.RULE_PACKAGE_REJECTED else it.code,
                it.ruleId.takeUnless { defect == PolicyQueryDefect.ERRORS_WITHOUT_RULE_ID },
                when (defect) {
                    PolicyQueryDefect.ERRORS_WITHOUT_FIELD_PATH -> null
                    PolicyQueryDefect.ERRORS_LEAK_VALUE -> "${it.fieldPath.orEmpty()}=${it.value}"
                    else -> it.fieldPath
                },
            )
        })
    }

    private fun testResults(model: ModelSeed): List<ModelTestResult> {
        if (model.faults.isNotEmpty() && defect != PolicyQueryDefect.RESULTS_WITH_CONTENT_ERRORS) return emptyList()
        val results = model.testCases.map {
            val verdict = verdict(model, null, it.action, it.typeId)
            val actual = actualOf(verdict.outcome, it.expected)
            ModelTestResult(it.caseId, it.expected, actual, passed(actual, it.expected))
        }
        return if (defect == PolicyQueryDefect.RESULTS_SORTED) results.sortedBy { it.caseId } else results
    }

    private fun actualOf(found: TestOutcome, expected: TestExpectation): TestOutcome = when {
        defect == PolicyQueryDefect.RESULTS_ACTUAL_IS_EXPECTED -> TestOutcome.valueOf(expected.name)
        found == TestOutcome.FAILED && defect == PolicyQueryDefect.RESULTS_FAILED_AS_DENY -> TestOutcome.DENY
        found == TestOutcome.HIDE && defect == PolicyQueryDefect.RESULTS_HIDE_AS_DENY -> TestOutcome.DENY
        else -> found
    }

    private fun passed(actual: TestOutcome, expected: TestExpectation) = when {
        defect == PolicyQueryDefect.RESULTS_PASSED_ALWAYS -> true
        actual == TestOutcome.HIDE && defect == PolicyQueryDefect.RESULTS_HIDE_PASSES -> true
        actual == TestOutcome.FAILED -> defect == PolicyQueryDefect.RESULTS_FAILED_PASSES
        else -> actual.name == expected.name
    }

    private fun rightsRelevant(model: ModelSeed): RightsRelevant {
        val rules = model.rules
        fun list(values: List<String>, missing: PolicyQueryDefect) = when (defect) {
            missing -> emptyList()
            PolicyQueryDefect.RIGHTS_UNSORTED -> values.distinct()
            PolicyQueryDefect.RIGHTS_DUPLICATES -> values.sorted()
            else -> values.distinct().sorted()
        }
        val sources = RightsSources.of(model, answerDefect)
        return RightsRelevant(
            list(sources.attributeIds, PolicyQueryDefect.RIGHTS_ATTRIBUTES_MISSING),
            list(sources.relationTypeIds, PolicyQueryDefect.RIGHTS_RELATIONS_MISSING),
            list(rules.mapNotNull { it.permission }, PolicyQueryDefect.RIGHTS_PERMISSIONS_MISSING),
        )
    }

    private fun batchRejected(size: Int) = when (defect) {
        PolicyQueryDefect.BATCH_UNLIMITED -> false
        PolicyQueryDefect.BATCH_REJECTS_MAX -> size >= batchMax
        PolicyQueryDefect.BATCH_MAX_PLUS_ONE -> size > batchMax + 1
        PolicyQueryDefect.BATCH_EMPTY_REJECTED -> size == 0 || size > batchMax
        else -> size > batchMax
    }

    private fun result(
        request: SimulationRequest,
        draft: ModelSeed,
        draftRef: PackageRef,
        current: ModelSeed?,
        activeRef: PackageRef?,
    ): SimulationResult {
        val process = (request.actor as? SimulationActor.Process)?.process
        val draftDecision = decision(draft, request, process, draftModel(draftRef, activeRef))
        val activeDecision = activeDecision(request, process, current, activeRef, draftDecision)
        val differs = when {
            defect == PolicyQueryDefect.SIM_DIFFERS_NEVER -> false
            defect == PolicyQueryDefect.SIM_DIFFERS_ALWAYS -> true
            activeDecision == null -> defect != PolicyQueryDefect.SIM_ABSENT_NOT_DIFFERS ||
                draftDecision.outcome != QueryOutcome.DENY
            else -> draftDecision.outcome != activeDecision.outcome
        }
        return SimulationResult(draftDecision, activeDecision, differs)
    }

    private fun draftModel(draftRef: PackageRef, activeRef: PackageRef?): PackageRef? = when (defect) {
        PolicyQueryDefect.SIM_DRAFT_WITHOUT_MODEL -> null
        PolicyQueryDefect.SIM_DRAFT_MODEL_IS_ACTIVE -> activeRef
        else -> draftRef
    }

    private fun activeDecision(
        request: SimulationRequest,
        process: PolicyProcess?,
        current: ModelSeed?,
        activeRef: PackageRef?,
        draftDecision: QueryDecision,
    ): QueryDecision? {
        if (current == null) return null
        val typeId = request.resource.typeId
        val failed = verdict(current, process, request.action, typeId).outcome == TestOutcome.FAILED
        val decided = when {
            defect == PolicyQueryDefect.SIM_ACTIVE_FROM_DRAFT -> draftDecision
            failed && defect == PolicyQueryDefect.SIM_ACTIVE_ALWAYS_PRESENT -> denied(activeRef)
            failed -> return null
            defect == PolicyQueryDefect.SIM_ACTIVE_ABSENT_WITHOUT_RULE && current.rules.none { it.typeId == typeId } ->
                return null
            else -> decision(current, request, process, activeRef)
        }
        return if (defect == PolicyQueryDefect.SIM_ACTIVE_WITHOUT_MODEL) decided.copy(model = null) else decided
    }

    private fun denied(activeRef: PackageRef?) = QueryDecision(QueryOutcome.DENY, null, true, emptyList(), activeRef)

    private fun decision(
        model: ModelSeed,
        request: SimulationRequest,
        process: PolicyProcess?,
        decidedBy: PackageRef?,
    ): QueryDecision {
        val found = verdict(model, process, request.action, request.resource.typeId)
        if (found.outcome == TestOutcome.FAILED && defect == PolicyQueryDefect.UNDECIDABLE_THROWS) {
            throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        }
        val outcome = when (found.outcome) {
            TestOutcome.ALLOW -> QueryOutcome.ALLOW
            TestOutcome.HIDE -> QueryOutcome.HIDE
            TestOutcome.DENY -> QueryOutcome.DENY
            TestOutcome.FAILED ->
                if (defect == PolicyQueryDefect.UNDECIDABLE_ALLOWS) QueryOutcome.ALLOW else QueryOutcome.DENY
        }
        val code = when {
            found.outcome != TestOutcome.FAILED -> null
            defect == PolicyQueryDefect.UNDECIDABLE_CODE_LOST -> null
            defect == PolicyQueryDefect.UNDECIDABLE_CODE_ACCESS_DENIED -> ErrorCode.ACCESS_DENIED
            else -> found.code
        }
        val complete = !(process != null && defect == PolicyQueryDefect.PROCESS_INCOMPLETE)
        return QueryDecision(outcome, code, complete, emptyList(), decidedBy)
    }

    /** Entscheidung nach SPEC-385 Nr. 2: Scheitern, Verbot, Erlaubnis, sonst `DENY`; `HIDE` bei `attribute.read`. */
    private fun verdict(model: ModelSeed, process: PolicyProcess?, action: String, typeId: String?): Verdict {
        val matching = model.rules.filter { it.action == action && it.typeId == typeId && applies(it, process) }
        val failing = matching.firstNotNullOfOrNull { it.fails }
        val shadowed = defect == PolicyQueryDefect.UNDECIDABLE_BEHIND_ALLOWANCE &&
            matching.any { it.isAllowance() && it.fails == null }
        if (failing != null && !shadowed) return Verdict(TestOutcome.FAILED, failing)
        return when {
            matching.any { it.effect == RuleEffect.PROHIBITION } ->
                Verdict(if (action == "attribute.read") TestOutcome.HIDE else TestOutcome.DENY, null)
            matching.any { it.effect == RuleEffect.ALLOWANCE } -> Verdict(TestOutcome.ALLOW, null)
            else -> Verdict(TestOutcome.DENY, null)
        }
    }

    /** Bei der Frage eines Prozesses passen eine Erlaubnis mit gleichem `process` und ein Verbot ohne oder mit ihm. */
    private fun applies(rule: RuleSeed, process: PolicyProcess?): Boolean {
        if (process == null) return rule.process == null || defect == PolicyQueryDefect.PROCESS_RULE_FOR_PRINCIPALS
        if (rule.effect == RuleEffect.PROHIBITION) return when (defect) {
            PolicyQueryDefect.PROCESS_PROHIBITION_SKIPPED -> false
            PolicyQueryDefect.PROCESS_PROHIBITION_ANY -> true
            else -> rule.process == null || rule.process == process
        }
        return rule.process == process ||
            (defect == PolicyQueryDefect.PROCESS_ANY && rule.process != null) ||
            (defect == PolicyQueryDefect.PROCESS_PLAIN_ALLOWANCE && rule.process == null)
    }
}
