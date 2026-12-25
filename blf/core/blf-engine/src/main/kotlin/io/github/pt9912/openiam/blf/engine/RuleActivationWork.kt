package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.loadRejection
import io.github.pt9912.openiam.blf.model.loadRejectionAuditUnavailable
import java.util.UUID

/**
 * Legt nach Initialisierung eine Gruppe aus einem Aktivierungsauftrag an (LH-FA-03.a Nr. 4, SPEC-486).
 * Die Transaktion sperrt zuerst den Rechtezähler und dann den Mandantensatz (SPEC-386 Nr. 6).
 */
class RuleActivationWork(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    jobs: RecalculationStore,
    objects: ObjectStoreReads,
    private val standAt: (Transaction, TenantId, String, Long) -> RuleStand?,
    private val clock: Clock,
    private val counters: CounterStore,
    private val initialized: () -> Boolean,
    private val audit: AuditWriter,
    private val groupSize: Int = DEFAULT_GROUP_SIZE,
) : BackgroundWorkPort {
    private val jobs = jobs.checked()
    private val objects = objects.checked()

    init {
        validateGroupSize(groupSize)
    }

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        if (work != BackgroundWork.RULE_ACTIVATION) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        }
        return when (scope) {
            is WorkScope.Tenant -> runTenant(scope.tenantId, unknownIsError = true)
            WorkScope.AllTenants -> allTenants()
            WorkScope.Installation ->
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
    }

    private fun allTenants(): WorkResult {
        val listed = execute(TransactionScope.Installation) { tenants.list(it, TenantState.ACTIVE) }
        var processed = 0
        var more = false
        var failed = false
        for (tenant in listed.sortedBy { it.tenantId.value }) {
            try {
                val result = runTenant(tenant.tenantId, unknownIsError = false)
                processed += result.processed
                more = more || result.more
            } catch (failure: BlfException) {
                if (failure.code != ErrorCode.PERSISTENCE_UNAVAILABLE) throw failure
                failed = true
            }
        }
        if (failed) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        return WorkResult(processed, more)
    }

    private fun runTenant(tenantId: TenantId, unknownIsError: Boolean): WorkResult = try {
        execute(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            val tenant = tenants.find(tx, tenantId, LockMode.SHARED)
            if (unknownIsError && (tenant == null || tenant.state == TenantState.DELETED)) {
                throw BlfException(ErrorCode.TENANT_UNKNOWN)
            }
            if (tenant?.state != TenantState.ACTIVE) return@execute WorkResult(0, false)
            val open = jobs.openActivations(tx, tenantId)
            val activation = open.minWithOrNull(activationOrder) ?: return@execute WorkResult(0, false)
            val result = materialize(tx, activation)
            result.copy(more = result.more || open.size > 1)
        }
    } catch (rejection: ActivationLoadRejected) {
        auditRejection(rejection.activation, rejection.failure)
        throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE, "Aktivierungsstand unverfügbar")
    }

    private fun auditRejection(activation: ActivationJob, failure: RejectedRulePackageLoad) {
        val tenantId = activation.tenantId
        val scope = TransactionScope.Tenant(tenantId)
        val key = CanonicalJson.bytes(listOf(
            "RULE_ACTIVATION", tenantId.value, activation.packageId, activation.sequence, activation.typeId,
        ))
        val correlation = UUID.nameUUIDFromBytes(key).toString()
        val event = failure.rejectedStand.loadRejection(
            tenantId, correlation, failure.code, clock.now(), UUID.randomUUID(),
        )
        try {
            execute(scope) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
                audit.append(tx, scope, listOf(event))
            }
        } catch (_: RuntimeException) {
            loadRejectionAuditUnavailable(failure.code)
        }
    }

    private fun materialize(tx: Transaction, activation: ActivationJob): WorkResult {
        val tenantId = activation.tenantId
        val stand = verifiedStand(tx, activation)
        val group = objects.page(tx, tenantId, activation.typeId, activation.cursor, groupSize)
        val cursor = group.lastOrNull()?.id ?: activation.cursor
        val completed = group.size < groupSize || objects.page(tx, tenantId, activation.typeId, cursor, 1).isEmpty()
        val next = activation.copy(
            cursor = cursor,
            completed = completed,
            version = activation.version + 1,
        )
        if (!jobs.updateActivation(tx, tenantId, next, activation.version)) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        val now = clock.now()
        val ruleVersion = RuleVersion(stand.packageId, stand.version)
        val cause = RecalculationCause.Activation(stand.packageId)
        for (target in group) {
            jobs.insert(tx, tenantId, RecalculationJob(
                tenantId, UUID.randomUUID(), target.id, activation.typeId, ruleVersion, cause, activation.sequence,
                activation.causes, RecalculationStatus.PENDING, 0, now, 0, null,
            ))
        }
        return WorkResult(group.size, !completed)
    }

    private fun verifiedStand(tx: Transaction, activation: ActivationJob): RuleStand {
        val stand = try {
            standAt(tx, activation.tenantId, activation.packageId, activation.sequence)
        } catch (failure: RejectedRulePackageLoad) {
            throw ActivationLoadRejected(activation, failure)
        } catch (failure: BlfException) {
            if (failure.code !in catalogFailures) throw failure
            throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE, "Aktivierungsstand unverfügbar")
        }
        return stand?.takeIf { it.packageId == activation.packageId && it.sequence == activation.sequence }
            ?: throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE, "Aktivierungsstand unverfügbar")
    }

    private class ActivationLoadRejected(val activation: ActivationJob, val failure: RejectedRulePackageLoad) :
        RuntimeException()

    private fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        val maximum = ObjectComponent.TRANSACTION_MAX_ATTEMPTS
        repeat(maximum) { attempt ->
            try {
                return unitOfWork.execute(scope, work)
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt + 1 == maximum) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
            }
        }
        error("Die Anzahl der Transaktionsversuche ist positiv")
    }

    companion object {
        /** `EVENT_CAUSES_CLEANUP_BATCH_SIZE` (SPEC-420), Höchstzahl der Objektaufträge einer Gruppe. */
        const val DEFAULT_GROUP_SIZE = 500

        /** Prüft die Gruppengröße beim Aufbau der Komposition (SPEC-420). */
        fun validateGroupSize(groupSize: Int) {
            if (groupSize < 1) {
                throw BlfException(ErrorCode.EVENT_CONFIGURATION_INVALID, "EVENT_CAUSES_CLEANUP_BATCH_SIZE")
            }
        }

        private val activationOrder = compareBy(ActivationJob::version, ActivationJob::sequence, ActivationJob::typeId)
        private val catalogFailures = setOf(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH)
    }
}
