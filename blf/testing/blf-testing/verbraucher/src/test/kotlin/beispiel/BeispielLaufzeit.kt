package beispiel

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AffectedObject
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.AttributeWrite
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.DecisionTrace
import io.github.pt9912.openiam.blf.api.DependencyGraph
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.Effect
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.EvaluationResult
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.RuleDependencies
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.SchemaViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.api.ValidationResult
import io.github.pt9912.openiam.blf.testing.RuleCondition
import io.github.pt9912.openiam.blf.testing.RuntimePackageSeed
import io.github.pt9912.openiam.blf.testing.RuntimeRuleSeed
import io.github.pt9912.openiam.blf.testing.RuntimeScenarios
import io.github.pt9912.openiam.blf.testing.RuntimeSubject
import io.github.pt9912.openiam.blf.testing.RuntimeTypeReadFixture
import io.github.pt9912.openiam.blf.testing.RuntimeVersionSeed
import io.github.pt9912.openiam.blf.testing.RuntimeWorld
import java.time.Instant
import java.util.UUID

internal fun laufzeitbeleg(): String {
    val run = { violated: Boolean ->
        RuntimeScenarios.run("beispiel-laufzeit") {
            val runtime = BeispielLaufzeit(violated)
            RuntimeSubject(runtime, runtime)
        }
    }
    return beleg("OWN-ADAPTER-02", run(false), run(true), numbered("BLR-SC", 12), "BLR-SC-06")
}

private val allObjects = "read-all"
private val schemaRead = "schema.read"
private val typeRead = "type.read"
private val objectCreate = "object.create"
private val indexed = setOf(RuntimeWorld.KEY, RuntimeWorld.REF)
private val attributes = indexed + setOf(RuntimeWorld.FLAG, RuntimeWorld.NOTE)
private val evaluateByDefault = setOf(EffectKind.DECIDE, EffectKind.REQUEST_ACTION)
private val versionFormat = Regex("[A-Za-z0-9._-]{1,64}")

private class BeispielLaufzeit(private val leakPlainRejections: Boolean) : BusinessLogicRuntime, RuntimeTypeReadFixture {
    private data class Row(val version: Long, val values: Map<String, TypedValue>)
    private data class Space(
        val rows: Map<UUID, Row> = emptyMap(),
        val packages: Map<String, RuntimePackageSeed> = emptyMap(),
    )

    private data class Principal(val tenant: TenantId, val name: String)
    private val spaces = mutableMapOf<TenantId, Space>()
    private val persisted = mutableMapOf<TenantId, Long>()
    private val fixtureWrites = mutableMapOf<TenantId, Long>()
    private val objectReaders = mutableMapOf<Principal, Set<UUID>>()
    private var ready = true

    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    override fun schemaVersion() = "beispielschema-1"

    private fun space(tenant: TenantId) = spaces[tenant] ?: Space()

    private fun persist(tenant: TenantId, current: Space) {
        spaces[tenant] = current
        persisted[tenant] = persisted.getOrDefault(tenant, 0) + 1
    }

    private fun setUp(tenant: TenantId, current: Space) {
        persist(tenant, current)
        fixtureWrites[tenant] = fixtureWrites.getOrDefault(tenant, 0) + 1
    }

    override fun seedObject(tenantId: TenantId, id: UUID, version: Long, properties: Map<String, TypedValue>) {
        val space = space(tenantId)
        setUp(tenantId, space.copy(rows = space.rows + (id to Row(version, properties.toMap()))))
    }

    override fun installPackage(tenantId: TenantId, pack: RuntimePackageSeed) {
        val space = space(tenantId)
        setUp(tenantId, space.copy(packages = space.packages + (pack.packageId to pack)))
    }

    override fun writes(tenantId: TenantId): Long =
        persisted.getOrDefault(tenantId, 0) - fixtureWrites.getOrDefault(tenantId, 0)

    override fun principal(
        tenantId: TenantId,
        principalId: String,
        readable: Set<UUID>,
        mayCreate: Boolean,
        mayReadSchema: Boolean,
        mayReadType: Boolean,
    ): SecurityContext {
        objectReaders[Principal(tenantId, principalId)] = readable.toSet()
        val permissions = buildSet {
            if (mayCreate) add(objectCreate)
            if (mayReadSchema) add(schemaRead)
            if (mayReadType) add(typeRead)
        }
        return SecurityContext(
            principalId, "USER", "beispiel-aussteller", tenantId.value, null, permissions, Instant.EPOCH, "beispiel",
        )
    }

    override fun principalReadingAllObjects(tenantId: TenantId, principalId: String): SecurityContext =
        principal(tenantId, principalId, emptySet(), false, false, true).let {
            it.copy(permissions = it.permissions + allObjects)
        }

    private fun admit(context: SecurityContext, tenant: TenantId): Space {
        guard(ready, ErrorCode.NOT_INITIALIZED)
        guard(context.tenantId != null, ErrorCode.TENANT_CONTEXT_MISSING)
        guard(context.tenantId == tenant.value, ErrorCode.TENANT_CONTEXT_AMBIGUOUS)
        return space(tenant)
    }

    private fun canRead(context: SecurityContext, tenant: TenantId, id: UUID, space: Space): Boolean =
        allObjects in context.permissions ||
            (id in space.rows && id in objectReaders[Principal(tenant, context.principalId)].orEmpty())

    private fun checkSchema(version: String?) {
        guard(version == null || version == schemaVersion(), ErrorCode.UNSUPPORTED_CONTRACT_VERSION)
    }

    override fun validate(context: SecurityContext, request: ValidationRequest): ValidationResult {
        val space = admit(context, request.tenantId)
        val id = request.objectId
        val permitted = if (id == null) objectCreate in context.permissions else canRead(context, request.tenantId, id, space)
        guard(permitted, ErrorCode.ACCESS_DENIED)
        checkSchema(request.schemaVersion)
        val stored = if (id == null) emptyMap() else row(space, id).values
        val violations = request.properties.mapNotNull { (attribute, value) ->
            val code = when {
                attribute !in attributes -> "UNKNOWN_ATTRIBUTE"
                value != null && !fits(attribute, value) -> "TYPE_MISMATCH"
                else -> return@mapNotNull null
            }
            SchemaViolation("properties.$attribute", code)
        }
        val rejected = rejections(space, changed(stored, request.properties))
        return ValidationResult(violations.isEmpty() && rejected.isEmpty(), violations, rejected, emptyList())
    }

    override fun evaluate(context: SecurityContext, request: EvaluationRequest): EvaluationResult {
        val space = admit(context, request.tenantId)
        guard(canRead(context, request.tenantId, request.objectId, space), ErrorCode.ACCESS_DENIED)
        checkSchema(request.schemaVersion)
        val stored = row(space, request.objectId)
        guard(request.simulate || request.change == null, ErrorCode.SCHEMA_VALIDATION_FAILED)
        guard(request.rulePackageVersion?.let(versionFormat::matches) != false, ErrorCode.SCHEMA_VALIDATION_FAILED)
        val version = stand(pack(space, request.packageId), request.rulePackageVersion)
        guard(request.ruleId == null || version.rules.any { it.ruleId == request.ruleId && it.kind in evaluateByDefault },
            ErrorCode.SCHEMA_VALIDATION_FAILED)
        val values = changed(stored.values, request.change?.properties.orEmpty())
        val rules = version.rules.filter { rule ->
            matches(rule, values) && (request.ruleId?.let { it == rule.ruleId } ?: (rule.kind in evaluateByDefault))
        }
        val effects = rules.map {
            Effect(request.packageId, it.ruleId, it.kind, it.attributeId, it.code, it.decision, it.explanation, it.action)
        }
        val trace = DecisionTrace(
            UUID.randomUUID(), request.packageId, version.version, stored.version, rules.map { it.ruleId }, effects,
            request.correlationId, false,
        )
        val affected = if (request.simulate) listOf(AffectedObject(request.typeId, request.objectId)) else emptyList()
        val rejected = if (request.simulate || leakPlainRejections) rejections(space, values) else emptyList()
        return EvaluationResult(trace, affected, false, rejected)
    }

    override fun analyzeDependencies(context: SecurityContext, request: DependencyRequest): DependencyGraph {
        val space = admit(context, request.tenantId)
        guard(schemaRead in context.permissions, ErrorCode.ACCESS_DENIED)
        guard(request.packageId != null || request.rulePackageVersion == null, ErrorCode.SCHEMA_VALIDATION_FAILED)
        val packs = request.packageId?.let { listOf(pack(space, it)) } ?: space.packages.values
        val dependencies = packs.sortedBy { it.packageId }.flatMap { pack ->
            val stand = stand(pack, request.rulePackageVersion)
            stand.rules.sortedBy { it.ruleId }.map { rule ->
                val reads = if (rule.condition == RuleCondition.FLAG_SET) {
                    listOf(AttributeRead(RuntimeWorld.TYPE, RuntimeWorld.FLAG, emptyList()))
                } else emptyList()
                val writes = rule.attributeId?.takeIf { rule.kind == EffectKind.SET_CALCULATED_ATTRIBUTE }
                    ?.let { AttributeWrite(RuntimeWorld.TYPE, it) }
                RuleDependencies(pack.packageId, stand.version, rule.ruleId, reads, writes)
            }
        }
        return DependencyGraph(dependencies)
    }

    override fun findByAttribute(context: SecurityContext, query: AttributeQuery): ObjectPage {
        val space = admit(context, query.tenantId)
        guard(typeRead in context.permissions && query.attributeId in attributes, ErrorCode.ACCESS_DENIED)
        guard(query.addressUse != AddressUse.OTHER, ErrorCode.SCHEMA_VALIDATION_FAILED)
        guard(query.attributeId in indexed, ErrorCode.QUERY_ATTRIBUTE_NOT_INDEXED)
        val limit = query.limit ?: 100
        guard(limit in 1..1000 && fits(query.attributeId, query.value), ErrorCode.SCHEMA_VALIDATION_FAILED)
        val after = query.cursor?.let {
            runCatching { UUID.fromString(it) }.getOrElse { throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED) }
                .toString()
        }
        checkSchema(query.schemaVersion)
        val page = space.rows.entries
            .filter { (id, row) ->
                (after == null || id.toString() > after) && row.values[query.attributeId] == query.value &&
                    canRead(context, query.tenantId, id, space)
            }
            .sortedBy { it.key.toString() }
            .take(limit + 1)
        val items = page.take(limit).map { ObjectPageItem(it.key, it.value.version) }
        return ObjectPage(items, items.lastOrNull()?.id?.toString()?.takeIf { page.size > limit })
    }

    private fun row(space: Space, id: UUID): Row = space.rows[id] ?: throw BlfException(ErrorCode.OBJECT_NOT_FOUND)

    private fun pack(space: Space, id: String): RuntimePackageSeed =
        space.packages[id] ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)

    private fun stand(pack: RuntimePackageSeed, version: String?): RuntimeVersionSeed =
        pack.versions.firstOrNull { it.version == (version ?: pack.active) }
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)

    private fun rejections(space: Space, state: Map<String, ObjectValue>): List<RuleRejection> =
        space.packages.values.flatMap { pack ->
            val active = stand(pack, null)
            active.rules.filter { it.kind == EffectKind.REJECT && matches(it, state) }.map {
                RuleRejection(pack.packageId, active.version, it.ruleId, it.code.orEmpty())
            }
        }

    private fun matches(rule: RuntimeRuleSeed, state: Map<String, ObjectValue>): Boolean =
        rule.condition == RuleCondition.ALWAYS || state[RuntimeWorld.FLAG] == TypedValue.Bool(true)

    private fun fits(attribute: String, value: ObjectValue): Boolean =
        if (attribute == RuntimeWorld.FLAG) value is TypedValue.Bool else value is TypedValue.Text

    private fun changed(original: Map<String, ObjectValue>, changes: Map<String, ObjectValue?>): Map<String, ObjectValue> =
        (original - changes.keys) + changes.mapNotNull { (key, value) -> value?.let { key to it } }

    private fun guard(passes: Boolean, code: ErrorCode) {
        if (!passes) throw BlfException(code)
    }
}
