package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.memory.DrivingDefect.*
import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AffectedObject
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.AttributeWrite
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.DecisionRef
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
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.api.ValidationResult
import io.github.pt9912.openiam.blf.testing.RuntimePackageSeed
import io.github.pt9912.openiam.blf.testing.RuleCondition
import io.github.pt9912.openiam.blf.testing.RuntimeRuleSeed
import io.github.pt9912.openiam.blf.testing.RuntimeTypeReadFixture
import io.github.pt9912.openiam.blf.testing.RuntimeWorld
import io.github.pt9912.openiam.blf.testing.RuntimeVersionSeed
import java.time.Instant
import java.util.UUID

private const val SCHEMA = "contract-schema-1"
private const val READ = "object.read"
private const val READ_ALL = "object.read:all"
private const val CREATE = "object.create"
private const val SCHEMA_READ = "schema.read"
private const val TYPE_READ = "type.read"
private const val DEFAULT_LIMIT = 100
private const val MAX_LIMIT = 1000
private val STAND_VERSION = Regex("[A-Za-z0-9._-]{1,64}")

/**
 * `BusinessLogicRuntime` im Speicher mit der Fixture dahinter (SPEC-025, SPEC-456). Eine Regel hat die Bedingung
 * [RuleCondition]; die Rechte eines Principals trägt sein Sicherheitskontext als `object.read:<id>`, `object.create`,
 * `schema.read` und `type.read`.
 */
class MemoryRuntime(private val defect: DrivingDefect?) : BusinessLogicRuntime, RuntimeTypeReadFixture {
    private class Stored(
        val tenantId: TenantId,
        val id: UUID,
        val version: Long,
        var properties: Map<String, ObjectValue>,
    )

    private val objects = ArrayList<Stored>()
    private val packages = LinkedHashMap<TenantId, LinkedHashMap<String, RuntimePackageSeed>>()
    private val writes = HashMap<TenantId, Long>()
    private var ready = true

    @Synchronized
    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    override fun schemaVersion() = SCHEMA

    @Synchronized
    override fun seedObject(tenantId: TenantId, id: UUID, version: Long, properties: Map<String, TypedValue>) {
        objects += Stored(tenantId, id, version, properties)
    }

    @Synchronized
    override fun installPackage(tenantId: TenantId, pack: RuntimePackageSeed) {
        packages.getOrPut(tenantId) { LinkedHashMap() }[pack.packageId] = pack
    }

    override fun principal(
        tenantId: TenantId,
        principalId: String,
        readable: Set<UUID>,
        mayCreate: Boolean,
        mayReadSchema: Boolean,
        mayReadType: Boolean,
    ) = SecurityContext(
        principalId, "USER", "contract-issuer", tenantId.value, null,
        readable.map { "$READ:$it" }.toSet() + listOfNotNull(
            CREATE.takeIf { mayCreate }, SCHEMA_READ.takeIf { mayReadSchema }, TYPE_READ.takeIf { mayReadType },
        ),
        Instant.EPOCH, "corr",
    )

    override fun principalReadingAllObjects(tenantId: TenantId, principalId: String): SecurityContext {
        val reader = principal(tenantId, principalId, emptySet(), mayCreate = false,
            mayReadSchema = false, mayReadType = true)
        return reader.copy(permissions = reader.permissions + READ_ALL)
    }

    @Synchronized
    override fun writes(tenantId: TenantId): Long = writes[tenantId] ?: 0L

    private fun write(tenantId: TenantId) {
        writes[tenantId] = writes(tenantId) + 1
    }

    /** Der Mandant des Aufrufs; [tolerated] ist die Verletzung, die für diese Operation andere Mandanten annimmt. */
    private fun admit(context: SecurityContext, requested: TenantId, tolerated: DrivingDefect): TenantId {
        if (defect != RT_TENANT_BEFORE_READY) requireReady()
        val tenant = context.tenantId
            ?: if (defect == RT_TENANT_FROM_REQUEST) requested.value
            else throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (tenant != requested.value && defect != tolerated) throw BlfException(mismatch(context))
        if (defect == RT_TENANT_BEFORE_READY) requireReady()
        return TenantId(tenant)
    }

    private fun requireReady() {
        if (!ready && defect != RT_READY_UNCHECKED) throw BlfException(ErrorCode.NOT_INITIALIZED)
    }

    private fun mismatch(context: SecurityContext) = when {
        defect == RT_TENANT_MISMATCH_AS_MISSING -> ErrorCode.TENANT_CONTEXT_MISSING
        defect == RT_TENANT_MISMATCH_AFTER_ACCESS && context.permissions.isEmpty() -> ErrorCode.ACCESS_DENIED
        else -> ErrorCode.TENANT_CONTEXT_AMBIGUOUS
    }

    private fun missing() =
        if (defect == RT_OBJECT_MISSING_AS_DENIED) ErrorCode.ACCESS_DENIED else ErrorCode.OBJECT_NOT_FOUND

    private fun mayRead(context: SecurityContext, id: UUID) = "$READ:$id" in context.permissions

    private fun mayReadObject(tenantId: TenantId, context: SecurityContext, id: UUID): Boolean =
        READ_ALL in context.permissions ||
            (mayRead(context, id) && (find(tenantId, id) != null || defect == RT_OBJECT_SCOPE_DISCLOSES_MISSING))

    private fun find(tenantId: TenantId, id: UUID): Stored? = objects.firstOrNull {
        it.id == id && (it.tenantId == tenantId || defect == RT_OBJECT_OF_OTHER_TENANT_VISIBLE)
    }

    private fun checkSchemaVersion(version: String?, unchecked: DrivingDefect) {
        val wrong = version != null && version != SCHEMA
        if ((wrong && defect != unchecked) || (version == null && defect == RT_SCHEMA_VERSION_NULL_REFUSED)) {
            throw BlfException(ErrorCode.UNSUPPORTED_CONTRACT_VERSION)
        }
    }

    private fun requireStored(tenantId: TenantId, objectId: UUID) =
        find(tenantId, objectId) ?: throw BlfException(missing())

    private fun beforeAccess(tenantId: TenantId, objectId: UUID?, version: String?, unchecked: DrivingDefect) {
        when (defect) {
            RT_SCHEMA_BEFORE_ACCESS -> checkSchemaVersion(version, unchecked)
            RT_EXISTENCE_BEFORE_ACCESS -> objectId?.let { requireStored(tenantId, it) }
            else -> Unit
        }
    }

    private fun afterAccess(tenantId: TenantId, objectId: UUID?, version: String?, unchecked: DrivingDefect): Stored? {
        val early = if (defect == RT_EXISTENCE_BEFORE_SCHEMA) objectId?.let { requireStored(tenantId, it) } else null
        checkSchemaVersion(version, unchecked)
        return early ?: objectId?.let { requireStored(tenantId, it) }
    }

    private fun matches(rule: RuntimeRuleSeed, state: Map<String, ObjectValue>) =
        rule.condition == RuleCondition.ALWAYS || state[RuntimeWorld.FLAG] == TypedValue.Bool(true)

    /** Der Stand [version] des Pakets: der aktive ohne Angabe, sonst ein früher aktivierter oder der aktive. */
    private fun stand(
        tenantId: TenantId,
        pack: RuntimePackageSeed,
        version: String?,
        ignoresVersion: Boolean,
        acceptsUnknown: Boolean = defect == RT_STAND_UNKNOWN_ACCEPTED,
    ): RuntimeVersionSeed {
        val named = version?.takeUnless { ignoresVersion } ?: pack.active
        val known = pack.versions.firstOrNull { it.version == named }
        val earlier = named != pack.active && defect == RT_STAND_ACTIVE_ONLY
        return when {
            known != null && !earlier -> known
            acceptsUnknown -> pack.versions.first { it.version == pack.active }
            else -> throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "stand $named of ${tenantId.value}")
        }
    }

    private fun packagesOf(tenantId: TenantId): Map<String, RuntimePackageSeed> =
        if (defect == RT_PACKAGES_ACROSS_TENANTS) {
            LinkedHashMap<String, RuntimePackageSeed>().also { all -> packages.values.forEach { all.putAll(it) } }
        } else {
            packages[tenantId].orEmpty()
        }

    private fun activeStands(tenantId: TenantId): List<Pair<RuntimePackageSeed, RuntimeVersionSeed>> =
        packagesOf(tenantId).values.map { pack ->
            pack to pack.versions.first { it.version == pack.active }
        }

    // evaluate

    @Synchronized
    override fun evaluate(context: SecurityContext, request: EvaluationRequest): EvaluationResult {
        val tenantId = admit(context, request.tenantId, RT_EVALUATE_TENANT_MISMATCH_ACCEPTED)
        val unchecked = RT_EVALUATE_SCHEMA_VERSION_UNCHECKED
        beforeAccess(tenantId, request.objectId, request.schemaVersion, unchecked)
        val denied = !mayReadObject(tenantId, context, request.objectId) && defect != RT_EVALUATE_ACCESS_UNCHECKED &&
            !(defect == RT_EVALUATE_SCHEMA_READ_SUFFICES && SCHEMA_READ in context.permissions)
        if (denied) throw BlfException(ErrorCode.ACCESS_DENIED)
        val stored = requireNotNull(afterAccess(tenantId, request.objectId, request.schemaVersion, unchecked))
        if (request.change != null && !request.simulate && defect != RT_CHANGE_WITHOUT_SIMULATE_ACCEPTED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        if (request.simulate && defect == RT_SIMULATE_WRITES) write(tenantId)
        val state = stateOf(stored, request)
        val (pack, used) = evaluatedStand(tenantId, request)
        return result(request, stored, state, pack, used, tenantId)
    }

    private fun evaluatedStand(tenantId: TenantId, request: EvaluationRequest):
        Pair<RuntimePackageSeed, RuntimeVersionSeed> {
        val version = request.rulePackageVersion
        if (defect != RT_PACKAGE_LOOKUP_BEFORE_STAND_FORM) requireStandForm(version)
        val pack = packagesOf(tenantId)[request.packageId]
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
        if (defect == RT_PACKAGE_LOOKUP_BEFORE_STAND_FORM) requireStandForm(version)
        return pack to stand(tenantId, pack, version, defect == RT_STAND_IGNORES_VERSION)
    }

    private fun requireStandForm(version: String?) {
        if (version != null && !STAND_VERSION.matches(version) && defect != RT_STAND_FORM_UNCHECKED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    private fun stateOf(stored: Stored, request: EvaluationRequest): Map<String, ObjectValue> {
        val change = request.change?.takeIf { request.simulate && defect != RT_SIMULATE_IGNORES_CHANGE }
        val state = stored.properties.toMutableMap()
        change?.properties?.forEach { (key, value) -> if (value == null) state.remove(key) else state[key] = value }
        if (change != null && defect == RT_SIMULATE_CHANGES_STATE) stored.properties = state
        return state
    }

    private fun result(
        request: EvaluationRequest,
        stored: Stored,
        state: Map<String, ObjectValue>,
        pack: RuntimePackageSeed,
        used: RuntimeVersionSeed,
        tenantId: TenantId,
    ): EvaluationResult {
        val kinds = setOf(EffectKind.DECIDE, EffectKind.REQUEST_ACTION)
        if (request.ruleId != null && used.rules.none { it.ruleId == request.ruleId && it.kind in kinds }) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val chosen = used.rules.filter { rule ->
            val selected = if (request.ruleId != null && defect != RT_EVALUATE_IGNORES_RULE_ID) {
                rule.ruleId == request.ruleId
            } else {
                rule.kind in kinds || defect == RT_EVALUATE_ALL_KINDS
            }
            selected && matches(rule, state)
        }
        val trace = traceFor(request, stored, pack, used, chosen)
        val rejections = if (request.simulate || defect == RT_REJECTIONS_WITHOUT_SIMULATION) {
            rejections(tenantId, state).takeUnless { defect == RT_SIMULATE_REJECTIONS_DROPPED }.orEmpty()
        } else {
            emptyList()
        }
        val affected = if (request.simulate && defect != RT_SIMULATE_AFFECTED_EMPTY) {
            listOf(AffectedObject(request.typeId, stored.id))
        } else {
            emptyList()
        }
        return EvaluationResult(trace, affected, request.simulate && defect == RT_SIMULATE_RESTRICTED, rejections)
    }

    private fun traceFor(
        request: EvaluationRequest,
        stored: Stored,
        pack: RuntimePackageSeed,
        used: RuntimeVersionSeed,
        chosen: List<RuntimeRuleSeed>,
    ): DecisionTrace {
        val version = if (defect == RT_TRACE_VERSION_FIRST) pack.versions.first().version else used.version
        val matchedIds = chosen.map { it.ruleId }.let {
            if (defect == RT_TRACE_MATCHED_RULES_SORTED) it.sorted() else it
        }
        val effects = when (defect) {
            RT_EFFECTS_DROPPED -> emptyList()
            RT_TRACE_EFFECTS_SORTED -> chosen.sortedBy { it.ruleId }.map { effect(pack.packageId, it) }
            else -> chosen.map { effect(pack.packageId, it) }
        }
        return DecisionTrace(
            UUID.randomUUID(), pack.packageId, version,
            if (defect == RT_TRACE_INPUT_VERSION_ZERO) 0L else stored.version,
            matchedIds,
            effects,
            if (defect == RT_TRACE_CORRELATION_DROPPED) "" else request.correlationId,
            defect == RT_TRACE_PERSISTED,
            ProcessDecisionBasis(ProcessDecisionBasis.Candidate.O, stored.version, emptyList(), stored.version)
                .takeIf { defect == RT_TRACE_PROCESS_BASIS },
        )
    }

    private fun effect(packageId: String, rule: RuntimeRuleSeed): Effect {
        val dropped = defect == RT_EFFECT_FIELDS_DROPPED
        return Effect(
            packageId, rule.ruleId, rule.kind, rule.attributeId, rule.code,
            rule.decision.takeUnless { dropped }, rule.explanation.takeUnless { dropped },
            rule.action.takeUnless { dropped },
        )
    }

    private fun rejections(
        tenantId: TenantId,
        state: Map<String, ObjectValue>,
        earlierStands: Boolean = false,
    ): List<RuleRejection> {
        val stands = if (earlierStands) {
            packagesOf(tenantId).values.flatMap { pack -> pack.versions.map { pack to it } }
        } else {
            activeStands(tenantId)
        }
        return stands.flatMap { (pack, version) ->
            version.rules.filter { it.kind == EffectKind.REJECT && matches(it, state) }
                .map { RuleRejection(pack.packageId, version.version, it.ruleId, it.code.orEmpty()) }
        }
    }

    // validate

    @Synchronized
    override fun validate(context: SecurityContext, request: ValidationRequest): ValidationResult {
        val tenantId = admit(context, request.tenantId, RT_VALIDATE_TENANT_MISMATCH_ACCEPTED)
        val existing = request.objectId.takeUnless { defect == RT_VALIDATE_IGNORES_OBJECT }
        val unchecked = RT_VALIDATE_SCHEMA_VERSION_UNCHECKED
        beforeAccess(tenantId, existing, request.schemaVersion, unchecked)
        requireValidationRight(tenantId, context, existing)
        val base = afterAccess(tenantId, existing, request.schemaVersion, unchecked)?.properties.orEmpty()
        val violations = violations(tenantId, request, existing)
        val state = base.toMutableMap<String, ObjectValue>()
        request.properties.forEach { (key, value) -> if (value == null) state.remove(key) else state[key] = value }
        val earlier = defect == RT_VALIDATE_EARLIER_STANDS
        val rejections = if (defect == RT_VALIDATE_IGNORES_RULES) emptyList() else rejections(tenantId, state, earlier)
        if (defect == RT_VALIDATE_WRITES) write(tenantId)
        val valid = violations.isEmpty() && (rejections.isEmpty() || defect == RT_VALIDATE_REJECTIONS_KEEP_VALID)
        val decisions = if (defect == RT_VALIDATE_RETURNS_DECISIONS) {
            listOf(DecisionRef(UUID.randomUUID(), "contract-package", "2"))
        } else {
            emptyList()
        }
        return ValidationResult(valid, violations, rejections, decisions)
    }

    private fun requireValidationRight(tenantId: TenantId, context: SecurityContext, objectId: UUID?) {
        val allowed = if (objectId != null) {
            defect == RT_VALIDATE_READ_UNCHECKED || mayReadObject(tenantId, context, objectId) ||
                (defect == RT_VALIDATE_CREATE_SUFFICES_FOR_OBJECT && CREATE in context.permissions)
        } else {
            defect == RT_VALIDATE_CREATE_UNCHECKED || CREATE in context.permissions
        }
        if (!allowed) throw BlfException(ErrorCode.ACCESS_DENIED)
    }

    private fun violations(tenantId: TenantId, request: ValidationRequest, objectId: UUID?): List<SchemaViolation> =
        request.properties.flatMap { (attribute, value) ->
            val declared = attribute in attributes
            val unknown = !declared && defect != RT_VALIDATE_ACCEPTS_UNKNOWN_ATTRIBUTE
            val wrongType = declared && value != null && !fits(attribute, value) &&
                defect != RT_VALIDATE_ACCEPTS_WRONG_TYPE
            val removal = value == null && defect == RT_VALIDATE_REMOVAL_INVALID
            val duplicate = attribute == RuntimeWorld.KEY && defect == RT_VALIDATE_CHECKS_UNIQUENESS &&
                objects.any { it.tenantId == tenantId && it.id != objectId && it.properties[attribute] == value }
            listOf(
                unknown to "UNKNOWN_ATTRIBUTE", wrongType to "TYPE_MISMATCH", removal to "NOT_NULLABLE",
                duplicate to "NOT_UNIQUE",
            )
                .filter { it.first }.map { (_, code) ->
                    val path = if (defect == RT_VALIDATE_WRONG_VIOLATION_PATH) attribute else "properties.$attribute"
                    SchemaViolation(path, if (defect == RT_VALIDATE_WRONG_VIOLATION_CODE) "INVALID" else code)
                }
        }

    /** Ein deklariertes Attribut: Wahrheitswert oder Text, mit `@Indexed` oder `@Unique` (SPEC-253 Nr. 3) oder ohne. */
    private class Declared(val boolean: Boolean, val indexed: Boolean)

    private val attributes = mapOf(
        RuntimeWorld.FLAG to Declared(boolean = true, indexed = false),
        RuntimeWorld.KEY to Declared(boolean = false, indexed = true),
        RuntimeWorld.REF to Declared(boolean = false, indexed = true),
        RuntimeWorld.NOTE to Declared(boolean = false, indexed = false),
    )

    private fun fits(attribute: String, value: ObjectValue) =
        if (attributes[attribute]?.boolean == true) value is TypedValue.Bool else value is TypedValue.Text

    // analyzeDependencies

    @Synchronized
    override fun analyzeDependencies(context: SecurityContext, request: DependencyRequest): DependencyGraph {
        val tenantId = admit(context, request.tenantId, RT_ANALYZE_TENANT_MISMATCH_ACCEPTED)
        if (SCHEMA_READ !in context.permissions && defect != RT_ANALYZE_ACCESS_UNCHECKED) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        if (request.packageId == null && request.rulePackageVersion != null &&
            defect != RT_ANALYZE_VERSION_WITHOUT_PACKAGE_ACCEPTED
        ) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        if (defect == RT_ANALYZE_WRITES) write(tenantId)
        val stands = selected(tenantId, request)
        val rules = stands.flatMap { (pack, version) ->
            version.rules.map { dependencies(pack.packageId, version.version, it) }
        }
        val ordered = if (defect == RT_ANALYZE_UNSORTED) rules
        else rules.sortedWith(compareBy({ it.packageId }, { it.ruleId }))
        return DependencyGraph(ordered)
    }

    private fun selected(
        tenantId: TenantId,
        request: DependencyRequest,
    ): List<Pair<RuntimePackageSeed, RuntimeVersionSeed>> {
        val all = packagesOf(tenantId).values
        if (defect == RT_ANALYZE_ALL_STANDS) return all.flatMap { pack -> pack.versions.map { pack to it } }
        val chosen = request.packageId?.takeUnless { defect == RT_ANALYZE_PACKAGE_FILTER_IGNORED }
            ?.let { id ->
                val found = all.firstOrNull { it.packageId == id }
                    ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
                listOf(found)
            }
            ?: all.toList()
        val version = request.rulePackageVersion.takeUnless { defect == RT_ANALYZE_VERSION_IGNORED }
        return chosen.map { pack ->
            pack to stand(tenantId, pack, version, false, acceptsUnknown = defect == RT_ANALYZE_VERSION_UNCHECKED)
        }
    }

    private fun dependencies(packageId: String, version: String, rule: RuntimeRuleSeed): RuleDependencies {
        val reads = if (rule.condition == RuleCondition.FLAG_SET && defect != RT_ANALYZE_READS_DROPPED) {
            listOf(AttributeRead(RuntimeWorld.TYPE, RuntimeWorld.FLAG, emptyList()))
        } else {
            emptyList()
        }
        val writes = when {
            defect == RT_ANALYZE_WRITES_DROPPED -> null
            defect == RT_ANALYZE_WRITES_ALWAYS -> AttributeWrite(RuntimeWorld.TYPE, RuntimeWorld.NOTE)
            rule.kind == EffectKind.SET_CALCULATED_ATTRIBUTE ->
                rule.attributeId?.let { AttributeWrite(RuntimeWorld.TYPE, it) }
            else -> null
        }
        return RuleDependencies(packageId, version, rule.ruleId, reads, writes)
    }

    // findByAttribute

    @Synchronized
    override fun findByAttribute(context: SecurityContext, query: AttributeQuery): ObjectPage {
        val tenantId = admit(context, query.tenantId, RT_FIND_TENANT_MISMATCH_ACCEPTED)
        requireQueryAllowed(context, query)
        if (defect == RT_FIND_WRITES) write(tenantId)
        val order = if (defect == RT_FIND_SIGNED_ORDER) Comparator.naturalOrder() else unsignedUuidOrder
        val hits = objects.filter { it.tenantId == tenantId || defect == RT_FIND_IGNORES_TENANT }
            .filter { it.properties[query.attributeId] == query.value }
        val sorted = if (defect == RT_FIND_UNSORTED) hits else hits.sortedWith { l, r -> order.compare(l.id, r.id) }
        val after = query.cursor?.let { runCatching { UUID.fromString(it) }.getOrNull() }
        val inclusive = defect == RT_FIND_CURSOR_INCLUSIVE
        val rest = if (after == null) sorted else sorted.filter {
            order.compare(it.id, after).let { c -> if (inclusive) c >= 0 else c > 0 }
        }
        val defaultSize = if (defect == RT_FIND_DEFAULT_LIMIT_WRONG) DEFAULT_LIMIT / 2 else DEFAULT_LIMIT
        val size = if (defect == RT_FIND_IGNORES_LIMIT) rest.size else query.limit ?: defaultSize
        return page(context, rest, size)
    }

    /** Die Prüfreihenfolge: Rechte für Typ und Attribut, Adressverwendung, Index und übrige Eingaben (SPEC-238 Nr. 3 c)). */
    private fun requireQueryAllowed(context: SecurityContext, query: AttributeQuery) {
        if (defect == RT_FIND_ACCESS_AFTER_INPUT) checkInput(query)
        if (defect == RT_FIND_INDEX_BEFORE_TYPE_READ && query.attributeId in attributes) checkIndex(query)
        val typeRead = TYPE_READ in context.permissions || defect == RT_FIND_TYPE_READ_UNCHECKED
        if (!typeRead) throw BlfException(ErrorCode.ACCESS_DENIED)
        if (defect == RT_FIND_INDEX_BEFORE_DECLARATION) checkIndex(query)
        val declared = query.attributeId in attributes || defect == RT_FIND_UNDECLARED_ATTRIBUTE_ALLOWED
        if (!declared) throw BlfException(ErrorCode.ACCESS_DENIED)
        if (defect != RT_FIND_ACCESS_AFTER_INPUT) checkInput(query)
    }

    private fun checkIndex(query: AttributeQuery) {
        if (attributes[query.attributeId]?.indexed == true || defect == RT_FIND_NOT_INDEXED_ACCEPTED) return
        val code = if (defect == RT_FIND_NOT_INDEXED_AS_INVALID) {
            ErrorCode.SCHEMA_VALIDATION_FAILED
        } else {
            ErrorCode.QUERY_ATTRIBUTE_NOT_INDEXED
        }
        throw BlfException(code)
    }

    private fun checkInput(query: AttributeQuery) {
        if (defect != RT_FIND_INDEX_BEFORE_ADDRESS) checkAddress(query)
        val steps = listOf(::checkLimit, ::checkCursor, ::checkValueType)
        val first = when (defect) {
            RT_FIND_INDEX_AFTER_LIMIT -> ::checkLimit
            RT_FIND_INDEX_AFTER_CURSOR -> ::checkCursor
            RT_FIND_INDEX_AFTER_VALUE_TYPE -> ::checkValueType
            else -> null
        }
        first?.invoke(query)
        checkIndex(query)
        if (defect == RT_FIND_INDEX_BEFORE_ADDRESS) checkAddress(query)
        steps.forEach { it(query) }
    }

    private fun checkLimit(query: AttributeQuery) {
        val limit = query.limit
        if (limit != null && limit !in limitRange() && defect != RT_FIND_LIMIT_UNCHECKED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    private fun checkCursor(query: AttributeQuery) {
        val badCursor = query.cursor != null && runCatching { UUID.fromString(query.cursor) }.isFailure
        if (badCursor && defect != RT_FIND_CURSOR_UNCHECKED) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    private fun checkValueType(query: AttributeQuery) {
        if (!fits(query.attributeId, query.value) && defect != RT_FIND_VALUE_TYPE_UNCHECKED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    private fun checkAddress(query: AttributeQuery) {
        if (query.addressUse == AddressUse.OTHER && defect != RT_FIND_OTHER_ADDRESS_ACCEPTED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    private fun limitRange(): IntRange {
        val low = when (defect) {
            RT_FIND_LIMIT_ONE_REFUSED -> 2
            RT_FIND_LIMIT_ZERO_ACCEPTED -> 0
            else -> 1
        }
        val high = when (defect) {
            RT_FIND_LIMIT_MAX_EXCLUSIVE -> MAX_LIMIT - 1
            RT_FIND_LIMIT_ABOVE_MAX_ACCEPTED -> MAX_LIMIT + 1
            else -> MAX_LIMIT
        }
        return low..high
    }

    private fun page(context: SecurityContext, rest: List<Stored>, size: Int): ObjectPage {
        fun visible(hit: Stored) = mayRead(context, hit.id) || defect == RT_FIND_SHOWS_UNREADABLE
        val items = ArrayList<Stored>()
        var traversed = 0
        var counted = 0
        for (hit in rest) {
            if (counted == size) break
            traversed++
            if (visible(hit)) items += hit
            if (visible(hit) || defect == RT_FIND_HIDDEN_COUNTS) counted++
        }
        val tail = rest.drop(traversed)
        val follows = when (defect) {
            RT_FIND_CURSOR_ALWAYS -> true
            RT_FIND_CURSOR_FOR_HIDDEN -> tail.isNotEmpty()
            else -> tail.any(::visible)
        }
        val cursor = items.lastOrNull()?.takeIf { follows }?.id?.toString()
        val version = { hit: Stored -> if (defect == RT_FIND_VERSION_ZERO) 0L else hit.version }
        return ObjectPage(items.map { ObjectPageItem(it.id, version(it)) }, cursor)
    }
}
