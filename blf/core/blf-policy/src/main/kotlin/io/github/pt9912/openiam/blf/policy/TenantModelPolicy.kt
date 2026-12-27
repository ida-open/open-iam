package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyModelCompiler
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RightsRelevant
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.JsonValue
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.PackageJson
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.util.Arrays
import java.util.concurrent.TimeUnit

/** Modellprüfung und Entscheidung des mandantenbezogenen BLF-Profils (SPEC-384 und SPEC-385). */
class TenantModelPolicy private constructor(
    private val catalog: () -> CatalogView,
    snapshot: (String) -> SchemaSnapshot?,
    private val candidate: (Transaction, TransactionScope, PackageRef) -> String?,
    snapshots: Collection<SchemaSnapshot>,
    private val removeModel: (TenantId) -> Unit,
    /** Monotone Zeit in Nanosekunden; aussagekräftig ist allein die Differenz zweier Werte. */
    internal val nanoTime: () -> Long,
    internal val maxValueBytes: Long = 1_048_576L,
) : PolicyPort, PolicyModelCompiler {
    constructor(
        catalog: () -> CatalogView,
        snapshot: (String) -> SchemaSnapshot?,
        candidate: (Transaction, TransactionScope, PackageRef) -> String?,
        snapshots: Collection<SchemaSnapshot>,
        removeModel: (TenantId) -> Unit,
    ) : this(catalog, snapshot, candidate, snapshots, removeModel, System::nanoTime)

    /** Bindung mit Modelllöschung über [removeModel]. */
    constructor(
        catalog: () -> CatalogView,
        snapshot: (String) -> SchemaSnapshot?,
        candidate: (Transaction, TransactionScope, PackageRef) -> String?,
        snapshots: Collection<SchemaSnapshot>,
        maxValueBytes: Long,
        removeModel: (TenantId) -> Unit,
    ) : this(catalog, snapshot, candidate, snapshots, removeModel, System::nanoTime, maxValueBytes)

    /** Lese- und Compilerbindung ohne Speicher für die Modelllöschung. */
    constructor(
        catalog: () -> CatalogView,
        snapshot: (String) -> SchemaSnapshot?,
        candidate: (Transaction, TransactionScope, PackageRef) -> String?,
        snapshots: Collection<SchemaSnapshot> = emptyList(),
    ) : this(catalog, snapshot, candidate, snapshots, removeModel = { throw BlfException(ErrorCode.PORT_NOT_CONFIGURED) })

    private val reader = ModelPackageReader(snapshot, snapshots, maxValueBytes)
    private val relationEnds = snapshots.flatMap { type ->
        type.relationDefinitions.map { it.relationId to (type.typeId to it.targetTypeId) }
    }.toMap()

    /** Typ von Quelle und Ziel einer registrierten Relationsart; für eine unbekannte nichts. */
    internal fun relationEnds(relationTypeId: String): Pair<String, String>? = relationEnds[relationTypeId]

    override fun check(tx: Transaction, scope: TransactionScope, packageRef: PackageRef): ModelCheckReport? {
        checkScope(tx, scope)
        val content = candidate(tx, scope, packageRef) ?: return null
        return checkCandidate(tx, scope, packageRef, content)
    }

    override fun checkCandidate(
        tx: Transaction, scope: TransactionScope, packageRef: PackageRef, canonicalContent: String,
    ): ModelCheckReport {
        checkScope(tx, scope)
        val tenantId = (scope as? TransactionScope.Tenant)?.tenantId ?: throw ScopeViolation()
        val violations = ModelViolations()
        val envelope = try {
            header(canonicalContent, violations) ?: return invalid(violations, null)
            checkedEnvelope(canonicalContent, packageRef)
        } catch (failure: PackageFormatException) {
            violations.add(REJECTED, failure.path)
            return invalid(violations, null)
        }
        val (rules, cases) = reader.read(envelope, violations) ?: return invalid(violations, envelope)
        val tests = cases.map { case ->
            val result = evaluate(rules, case.request(tenantId), case.view(tx, tenantId))
            val actual = TestOutcome.valueOf(result.outcome.name)
            ModelTestResult(case.caseId, case.expected, actual, actual.name == case.expected.name)
        }
        return ModelCheckReport(emptyList(), tests, rules.relevance())
    }

    /**
     * Form der Datei und Kopf vor dem Abgleich (SPEC-387 Nr. 9 b) (3) und (4)): ein Verstoß der Form allein, im Kopf
     * jeder Verstoß an `formatVersion`, `packageId` und `version`; mit einem davon `null`.
     */
    private fun header(content: String, violations: ModelViolations): JsonValue.Obj? {
        val root = PackageJson.parse(content.toByteArray(Charsets.UTF_8)) as? JsonValue.Obj
            ?: throw PackageFormatException("$", "kein Objekt")
        if (root.fields["formatVersion"] != JsonValue.Str("1")) violations.add(REJECTED, "$.formatVersion")
        for (field in listOf("packageId", "version")) {
            val id = (root.fields[field] as? JsonValue.Str)?.value
            if (id == null || !RulePackageReader.isPackageId(id)) violations.add(REJECTED, "$.$field")
        }
        return root.takeIf { violations.isEmpty() }
    }

    override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision = try {
        decideForAuthorization(view, request)
    } catch (failure: RejectedModelLoad) {
        PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE, rejectedStand = failure.stand)
    }

    /** Der Autorisierungsschritt übernimmt den genauen Ladegrund für sein Abweisungsereignis. */
    fun decideForAuthorization(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
        val scope = TransactionScope.Tenant(request.tenantId)
        if (view.scope != scope) throw ScopeViolation()
        checkScope(view.transaction, scope)
        return attempt {
            val rows = view.checked(request.tenantId)
            if (view is BudgetedPolicyReadView) {
                view.withinPolicyBudget(MAX_DURATION_MILLIS) { decideFromActive(rows, request, scope) }
            } else decideFromActive(rows, request, scope)
        }
    }

    private fun decideFromActive(
        view: PolicyReadView, request: PolicyRequest, scope: TransactionScope.Tenant,
    ): PolicyDecision {
        val active = try {
            checkedActive(view.transaction, scope)
        } catch (failure: RejectedModelLoad) {
            throw LoadRejected(failure)
        }
        val (stand, rules) = active ?: return PolicyDecision(Outcome.DENY)
        return evaluate(rules, request, view).copy(model = stand)
    }

    /**
     * Abweisung beim Laden durch Katalog oder Prüfung des Stands. Allein sie verlässt [attempt] als
     * `RejectedModelLoad`; dieselbe Ausnahme aus Sicht oder `withinPolicyBudget` ist ein Ausfall beim Lesen
     * (SPEC-382 Nr. 1 b)).
     */
    private class LoadRejected(val failure: RejectedModelLoad) : RuntimeException()

    /**
     * Verifizierter Stand und je Typ die Attribute, die eine Bedingung als `resource.*`, `subject.*` oder `target.*`
     * liest (SPEC-386 Nr. 1), im TX des Workers.
     */
    fun activeReadReferences(
        tx: Transaction, scope: TransactionScope.Tenant,
    ): Pair<ModelStand, Map<String, Set<String>>>? {
        checkScope(tx, scope)
        val (stand, rules) = checkedActive(tx, scope) ?: return null
        val byType = rules.rules.flatMap(::mutationAttributes)
            .groupBy({ it.typeId }, { it.attributeId }).mapValues { it.value.toSet() }
        return stand to byType
    }

    /** Typisierte Eingaben für die Sperrwahl des Objektpfads. */
    fun mutationModel(tx: Transaction, tenantId: TenantId): ObjectMutationModel? {
        val scope = TransactionScope.Tenant(tenantId)
        checkScope(tx, scope)
        val (stand, model) = checkedActive(tx, scope) ?: return null
        val references = model.rules.flatMap(::mutationAttributes).toSet()
        val relations = model.rules.flatMap { rule -> (rule.path + rule.target?.path.orEmpty()).map { it.relationId } }
        return ObjectMutationModel(stand, references, relations.toSet())
    }

    internal fun mutationAttributes(rule: ModelRule): List<CalculatedAttributeRef> {
        val resourceType = rule.typeId
        val targetTypes = rule.target?.typeId?.let(::setOf) ?: resourceType?.let { type ->
            catalog().snapshot(type)?.relationDefinitions.orEmpty()
                .filter { rule.relationTypes == null || it.relationId in rule.relationTypes }
                .mapTo(mutableSetOf()) { it.targetTypeId }
        }.orEmpty()
        return (names(rule.condition) + names(rule.target?.condition)).flatMap { name ->
            val types = when {
                name.startsWith("subject.") -> setOf("identity")
                name.startsWith("target.") -> targetTypes
                '.' !in name -> setOfNotNull(resourceType)
                else -> emptySet()
            }
            types.map { CalculatedAttributeRef(it, name.substringAfter('.')) }
        }
    }

    internal fun calculatedSubjectAttributes(): Set<String> =
        catalog().snapshot("identity")?.propertyDefinitions.orEmpty()
            .filter { it.calculated }.mapTo(mutableSetOf()) { it.attributeId }

    private fun names(expr: Expr?): List<String> = when (expr) {
        is Expr.Attr -> listOf(expr.name)
        is Expr.Call -> expr.args.flatMap(::names)
        else -> emptyList()
    }

    /**
     * Aktiver Stand mit seinen Regeln. Ist der Inhalt kein lesbares Objekt in kanonischer Form, weichen sein Digest,
     * `packageId` oder `version` vom Stand ab, ist das `RejectedModelLoad` mit dem Stand und
     * `RULE_PACKAGE_INTEGRITY_FAILED` (SPEC-041 d), e) und i)). Weist das Lesen der Regeln den Inhalt ab, gilt
     * dasselbe, wenn eine Verletzung eine Operation betrifft oder die Regeln irgendwo eine nicht zugelassene
     * Operation nennen ([RulePackageReader.containsForeignPolicyOperation]); sonst ist es eine
     * `PackageFormatException` ohne Stand.
     */
    internal fun checkedActive(tx: Transaction, scope: TransactionScope.Tenant): Pair<ModelStand, ModelRules>? {
        val active = catalog().activeModel(tx, scope) ?: return null
        val stand = active.stand
        val rejected = RejectedStand(stand.packageId, stand.version, stand.digest)
        val checked = try {
            checkedEnvelope(active.canonical, stand.ref())
        } catch (_: PackageFormatException) {
            throw RejectedModelLoad(rejected, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        }
        val violations = ModelViolations()
        val (rules) = reader.read(checked, violations, includeCases = false) ?: run {
            if (violations.all.any { it.operation } || foreignOperation(checked)) {
                throw RejectedModelLoad(rejected, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            }
            throw PackageFormatException(violations.all.first().path, "Inhalt des aktiven Stands")
        }
        return ModelStand(stand.packageId, stand.version, stand.sequence) to rules
    }

    private fun foreignOperation(envelope: PackageEnvelope): Boolean {
        val model = envelope.root.fields["policyModel"] as? JsonValue.Obj ?: return false
        return model.fields["rules"]?.let(RulePackageReader::containsForeignPolicyOperation) == true
    }

    override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>) = requests.map { decide(view, it) }

    override fun decideInstallation(view: PolicyReadView, request: InstallationPolicyRequest) =
        PolicyDecision(Outcome.DENY)

    override fun deleteTenant(tenantId: TenantId) = removeModel(tenantId)

    private fun checkScope(tx: Transaction, scope: TransactionScope) {
        if (tx.scope != scope) throw ScopeViolation()
    }

    private fun checkedEnvelope(content: String, ref: PackageRef): PackageEnvelope {
        val envelope = PackageEnvelope.read(content.toByteArray(Charsets.UTF_8))
        if (envelope.packageId != ref.packageId || envelope.version != ref.version ||
            envelope.digest != ref.digest || content != envelope.canonical
        ) throw PackageFormatException("$", "Inhalt gehört nicht zum Stand")
        return envelope
    }

    /** Bericht mit jedem Verstoß, ohne Doppel, geordnet nach `ruleId`, Feldpfad und Code (SPEC-387 Nr. 10 c)). */
    private fun invalid(violations: ModelViolations, envelope: PackageEnvelope?): ModelCheckReport =
        ModelCheckReport(
            violations.all.map { ModelContentError(it.code, ruleId(it.path, envelope), it.path) }.distinct()
                .sortedWith(CONTENT_ERROR_ORDER),
            emptyList(), RightsRelevant(emptyList(), emptyList(), emptyList()),
        )

    private fun ruleId(path: String, envelope: PackageEnvelope?): String? {
        val index = RULE_PATH.find(path)?.groupValues?.get(1)?.toIntOrNull() ?: return null
        val model = envelope?.root?.fields?.get("policyModel") as? JsonValue.Obj
        val rules = model?.fields?.get("rules") as? JsonValue.Arr
        val rule = rules?.items?.getOrNull(index) as? JsonValue.Obj
        return (rule?.fields?.get("ruleId") as? JsonValue.Str)?.value
    }

    private fun ModelRules.relevance(): RightsRelevant = RightsRelevant(
        rules.flatMap { references(it.condition) + references(it.target?.condition) }.distinct().sorted(),
        rules.flatMap { rule -> (rule.path + rule.target?.path.orEmpty()).map { it.relationId } }.distinct().sorted(),
        rules.mapNotNull { it.permission }.distinct().sorted(),
    )

    private fun references(expr: Expr?): List<String> = when (expr) {
        is Expr.Attr -> if (expr.name.startsWith("call.") || expr.name.startsWith("principal.")) emptyList()
            else listOf(expr.name.substringAfter('.'))
        is Expr.Call -> expr.args.flatMap(::references)
        else -> emptyList()
    }

    private fun RuleStand.ref() = PackageRef(packageId, version, digest)

    private fun evaluate(
        rules: ModelRules, request: PolicyRequest, view: PolicyReadView,
    ): PolicyDecision = attempt { PolicyDecision(rules.decide(request, view)) }

    private fun attempt(work: () -> PolicyDecision): PolicyDecision {
        val started = nanoTime()
        return try {
            val decision = work()
            if (nanoTime() - started > MAX_DURATION) PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
            else decision
        } catch (rejected: LoadRejected) {
            throw rejected.failure
        } catch (failure: ScopeViolation) {
            throw failure
        } catch (failure: TransactionFailed) {
            throw failure
        } catch (_: PolicyLimitExceeded) {
            PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_LIMIT_EXCEEDED)
        } catch (_: RuntimeException) {
            PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
        }
    }

    /** Lese- und Compilerbindung ohne Speicher für die Modelllöschung mit gegebener Zeitquelle. */
    internal object WithNanoTime {
        fun create(
            catalog: () -> CatalogView,
            snapshot: (String) -> SchemaSnapshot?,
            candidate: (Transaction, TransactionScope, PackageRef) -> String?,
            snapshots: Collection<SchemaSnapshot>,
            nanoTime: () -> Long,
        ) = TenantModelPolicy(
            catalog, snapshot, candidate, snapshots, { throw BlfException(ErrorCode.PORT_NOT_CONFIGURED) }, nanoTime,
        )
    }

    private companion object {
        const val MAX_DURATION_MILLIS = 1_000L
        val MAX_DURATION = TimeUnit.MILLISECONDS.toNanos(MAX_DURATION_MILLIS)
        val RULE_PATH = Regex("""^\$\.policyModel\.rules\[(\d+)]""")

        /** Text nach der Bytefolge in UTF-8, ein fehlender Wert vor jedem vorhandenen (SPEC-387 Nr. 10 c)). */
        val TEXT_ORDER = Comparator<String?> { left, right ->
            when {
                left == null || right == null -> compareValues(left != null, right != null)
                else -> Arrays.compareUnsigned(left.toByteArray(Charsets.UTF_8), right.toByteArray(Charsets.UTF_8))
            }
        }
        val CONTENT_ERROR_ORDER: Comparator<ModelContentError> =
            compareBy<ModelContentError, String?>(TEXT_ORDER) { it.ruleId }
                .thenBy(TEXT_ORDER) { it.fieldPath }.thenBy(TEXT_ORDER) { it.code.name }
    }
}
