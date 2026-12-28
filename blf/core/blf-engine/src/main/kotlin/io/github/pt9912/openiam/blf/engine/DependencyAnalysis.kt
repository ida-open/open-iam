package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeWrite
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DependencyGraph
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleDependencies
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.util.UUID

/**
 * Lesezugang zum Regelkatalog für die Abhängigkeitsanalyse (SPEC-456 Nr. 7).
 * Autorisierung und Auswahl teilen eine Transaktion. Eine Abweisung beim Laden schreibt das Audit nach Rollback.
 */
class DependencyAnalysis(
    unitOfWork: UnitOfWork,
    private val authorization: AuthorizationStep,
    private val stands: RuleStands,
    audit: AuditWriter,
    counters: CounterStore,
    clock: Clock,
    private val initialized: () -> Boolean,
    private val readUnitOfWork: UnitOfWork = unitOfWork,
    private val correlationIds: CorrelationIdForm = CorrelationIdForm(),
) {
    private val transactions = ObjectTransactions(
        unitOfWork, counters, audit, ObjectMutationHooks(emptyList(), emptyList()),
        ObjectComponent.TRANSACTION_MAX_ATTEMPTS, clock, UUID::randomUUID,
    )

    fun analyzeDependencies(context: SecurityContext, request: DependencyRequest): DependencyGraph {
        val tenant = checkRequest(context, request)
        return transactions.execute(tenant, request.correlationId, readUnitOfWork) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            val read = Question("schema.read", Resource(ResourceKind.TENANT, null))
            authorization.authorize(tx, caller, listOf(read))
            val selected = stands.selected(tx, tenant, request.packageId, request.rulePackageVersion)
            DependencyGraph(selected.flatMap { it.dependencies() })
        }
    }

    private fun checkRequest(context: SecurityContext, request: DependencyRequest): TenantId {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        if (tenant != request.tenantId.value) throw BlfException(ErrorCode.TENANT_CONTEXT_AMBIGUOUS)
        correlationIds.check(context.correlationId)
        correlationIds.check(request.correlationId)
        val id = request.packageId
        val version = request.rulePackageVersion
        if (id != null && !RulePackageReader.isPackageId(id) ||
            version != null && (id == null || !RulePackageReader.isPackageId(version))
        ) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        return request.tenantId
    }
}

/** Der Berechnungsgraph enthält allein schreibende Regeln. Bedingungen liefern die übrigen Lesewege. */
private fun LoadedStand.dependencies(): List<RuleDependencies> {
    val calculations = graph.associateBy { it.ruleId }
    return rules.sortedBy { it.ruleId }.map { rule ->
        val id = rule.ruleId
        val calculation = calculations[id]
        val reads = calculation?.readPaths ?: validationReads[id] ?: decisionReads[id].orEmpty()
        val target = calculation?.writes?.let { AttributeWrite(it.typeId, it.attributeId) }
        RuleDependencies(stand.packageId, stand.version, id, reads.map { it.copy(path = it.path.toList()) }, target)
    }
}
