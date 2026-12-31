package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.EvaluationResult
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.api.ValidationResult
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.checked
import java.util.UUID

/**
 * Lokaler Leseport (SPEC-456). Regel- und Objektlesungen eines Versuchs laufen in einer gemeinsamen Transaktion.
 * Das Audit der Gleichheitsabfragen ist vor der Antwort festgeschrieben.
 */
class RuleRuntime(
    unitOfWork: UnitOfWork,
    private val catalog: CatalogView,
    private val stands: RuleStands,
    objects: ObjectStore,
    relations: RelationStore,
    private val authorization: AuthorizationStep,
    private val audit: AuditWriter,
    private val counters: CounterStore,
    private val clock: Clock,
    private val initialized: () -> Boolean,
    private val dependencies: DependencyAnalysis,
    private val selection: AttributeSelection,
    private val readUnitOfWork: UnitOfWork = unitOfWork,
    private val correlationIds: CorrelationIdForm = CorrelationIdForm(),
    private val modelAttributeChecks: Boolean = true,
    private val restricted: RestrictedRelationSource? = null,
    evaluation: PolicyDataSource? = null,
    forms: QueryForms? = null,
) : BusinessLogicRuntime {
    private val objects = objects.checked()
    private val relations = relations.checked()
    private val views = ProcessEqualityViews(stands, evaluation, forms)
    private val transactions = ObjectTransactions(
        unitOfWork, counters, audit, ObjectMutationHooks(emptyList(), emptyList()),
        ObjectComponent.TRANSACTION_MAX_ATTEMPTS, clock, UUID::randomUUID,
    )

    override fun analyzeDependencies(context: SecurityContext, request: DependencyRequest) =
        dependencies.analyzeDependencies(context, request)

    override fun findByAttribute(context: SecurityContext, query: AttributeQuery) =
        selection.findByAttribute(context, query)

    override fun validate(context: SecurityContext, request: ValidationRequest): ValidationResult =
        read(context, request) { tx, access, before, schema ->
            val active = stands.selected(tx, request.tenantId, null, null)
            val image = image(tx, access, before, schema, request, active)
            image.check(emptyList())
            val rejected = image.validations()
            ValidationResult(image.findings.isEmpty() && rejected.isEmpty(), image.findings, rejected, emptyList())
        }

    override fun evaluate(context: SecurityContext, request: EvaluationRequest): EvaluationResult {
        val change = request.change
        val proposal = ValidationRequest(
            request.tenantId, request.correlationId, request.typeId, request.objectId, request.schemaVersion,
            change?.properties.orEmpty(), change?.addRelations.orEmpty(), change?.removeRelations.orEmpty(),
        )
        return read(context, proposal) { tx, access, before, schema ->
            if (!request.simulate && change != null) invalidRequest()
            val version = request.rulePackageVersion
            if (version != null && !RulePackageReader.isPackageId(version)) invalidRequest()
            val stand = stands.selected(tx, request.tenantId, request.packageId, version).single()
            val rules = stand.rules.filter {
                it.typeId == request.typeId && it.effect is Effect.Decision &&
                    (request.ruleId == null || request.ruleId == it.ruleId)
            }
            if (request.ruleId != null && rules.isEmpty()) invalidRequest()
            val active = if (request.simulate) stands.selected(tx, request.tenantId, null, null) else emptyList()
            val image = image(tx, access, before, schema, proposal, active)
            image.check(rules.map { stand to it }, request.simulate)
            image.result(request, stand, rules)
        }
    }

    private fun image(
        tx: Transaction, access: RuntimeAccess, before: ObjectInstance?, schema: SchemaSnapshot,
        request: ValidationRequest, active: List<LoadedStand>,
    ): RuntimeImage {
        val change = RuntimeChange(tx, objects, relations, access, before, schema, request)
        return RuntimeImage(tx, catalog, stands, access, change, active, restricted,
            views.equality(tx, request.tenantId))
    }

    private fun <T> read(
        context: SecurityContext, request: ValidationRequest,
        run: (Transaction, RuntimeAccess, ObjectInstance?, SchemaSnapshot) -> T,
    ): T {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        if (tenant != request.tenantId.value) throw BlfException(ErrorCode.TENANT_CONTEXT_AMBIGUOUS)
        correlationIds.check(context.correlationId)
        correlationIds.check(request.correlationId)
        val queries = linkedSetOf<String>()
        val result = try {
            transactions.execute(request.tenantId, request.correlationId, readUnitOfWork) { tx ->
                queries.clear()
                if (modelAttributeChecks) counters.lock(tx, request.tenantId, CounterKey.Rights, CounterMode.SHARED)
                val caller = authorization.resolve(tx, context, LockMode.SHARED)
                val access = RuntimeAccess(tx, caller, authorization, modelAttributeChecks, queries)
                val snapshot = catalog.snapshot(request.typeId)
                val stored = request.objectId?.let { id ->
                    snapshot?.let { objects.find(tx, request.tenantId, request.typeId, id, forUpdate = false) }
                }
                access.admit(request, stored, snapshot)
                run(tx, access, stored, checkNotNull(snapshot))
            }
        } catch (failure: BlfException) {
            if (failure.code != ErrorCode.PERSISTENCE_UNAVAILABLE) record(context, request, queries, failure.code)
            throw failure
        }
        record(context, request, queries, null)
        return result
    }

    private fun record(context: SecurityContext, request: ValidationRequest, queries: Set<String>, code: ErrorCode?) {
        if (queries.isEmpty()) return
        val events = queries.map {
            queryEvent(context, request.tenantId, request.correlationId, request.typeId, it, clock, code)
        }
        transactions.execute(request.tenantId, request.correlationId) { tx ->
            counters.lock(tx, request.tenantId, CounterKey.Rights, CounterMode.SHARED)
            audit.append(tx, TransactionScope.Tenant(request.tenantId), events)
        }
    }
}

internal fun invalidRequest(): Nothing = throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
