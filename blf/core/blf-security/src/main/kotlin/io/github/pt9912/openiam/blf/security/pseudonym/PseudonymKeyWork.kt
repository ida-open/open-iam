package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.TenantRun
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

/**
 * Fälliger Abgleich des Schlüsselbestands als Arbeit `PSEUDONYMIZATION_RUN` (SPEC-236 Nr. 4, SPEC-486). Die Fälligkeit
 * gilt je Instanz und Mandant: beim ersten Aufruf nach der Initialisierung, danach im Abstand [interval]. Auch ein
 * Abgleich, dessen Provider ausfällt, ist bearbeitet; scheitert die Datenhaltung, bleibt er fällig. `more` nennt
 * weitere fällige Gruppen. [objects] bindet die Läufe, [vault] den Tresor. [types] sind die registrierten Typen,
 * deren Attribute Läufe erhalten. Die Transaktion
 * sperrt zuerst den Rechtezähler, dann den Mandantensatz (SPEC-386 Nr. 6); der Abgleich liest den Provider vor ihr.
 * Ein [interval] außerhalb von 1 s bis 300 s (SPEC-495) weist der Bau als [InitializationFailed] mit
 * `PSEUDONYMIZATION_CONFIGURATION_INVALID` ab.
 */
class PseudonymKeyWork(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    private val counters: CounterStore,
    records: RecordStore,
    types: List<SchemaSnapshot>,
    private val keys: PseudonymKeyProvider,
    audit: AuditWriter,
    private val clock: Clock,
    private val initialized: () -> Boolean,
    private val interval: Duration = PSEUDONYM_KEY_CHECK_INTERVAL,
    observability: ObservabilityPort? = null,
    objects: ObjectStore? = null,
    batchSize: Int = 500,
    vault: PseudonymVault? = null,
) : BackgroundWorkPort {
    private val log = FrameworkLog(observability, clock, PseudonymKeyWork::class.java.name)
    private val groups = objects?.let {
        PseudonymizationGroups(
            unitOfWork, tenants, counters, records, it, RunEvents(audit, clock), clock, batchSize, interval,
            RekeyVault(it, vault, keys, RecordPseudonymKeyStore(records), batchSize, log),
        )
    }
    private val tenantRun = TenantRun(log, clock, "blf.work.tenant.failed")

    private val reconciliation = PseudonymKeyReconciliation(
        RecordPseudonymKeyStore(records), PseudonymizationRunRecords(records, types, clock), audit, clock,
    )
    private val reconciledAt = ConcurrentHashMap<TenantId, Instant>()

    init {
        validateInterval(interval)
        validateBatchSize(batchSize)
    }

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        if (work != BackgroundWork.PSEUDONYMIZATION_RUN) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        }
        return when (scope) {
            is WorkScope.Tenant -> tenantRun.one("PSEUDONYMIZATION_RUN", scope.tenantId) {
                single(it)
            }
            WorkScope.AllTenants -> allTenants()
            WorkScope.Installation ->
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
    }

    private fun single(tenantId: TenantId): WorkResult {
        val tenant = execute(TransactionScope.Tenant(tenantId)) { tenants.find(it, tenantId, LockMode.NONE) }
        if (tenant == null || tenant.state == TenantState.DELETED) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        return process(tenant)
    }

    private fun process(tenant: Tenant): WorkResult {
        val reconciled = if (reconcileDue(tenant)) 1 else 0
        if (tenant.state != TenantState.ACTIVE || groups == null) return WorkResult(reconciled, false)
        if (Thread.currentThread().isInterrupted) return WorkResult(reconciled, true)
        val work = try {
            groups.run(tenant.tenantId)
        } catch (failure: TransactionFailed) {
            throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE).also { it.initCause(failure) }
        }
        return WorkResult(reconciled + work.processed, work.more)
    }

    private fun allTenants(): WorkResult {
        val open = execute(TransactionScope.Installation) { tenants.list(it, null) }.filter { it.reconcilable() }
        val byId = open.associateBy(Tenant::tenantId)
        reconciledAt.keys.retainAll(byId.keys)
        // Der erste Error einer Einheit hat Vorrang vor den von TenantRun gemeldeten Ausfällen (SPEC-486 Nr. 1 b)).
        var firstError: Error? = null
        val result = try {
            tenantRun.all("PSEUDONYMIZATION_RUN", byId.keys.toList()) { tenantId ->
                val tenant = byId.getValue(tenantId)
                try {
                    process(tenant)
                } catch (fatal: VirtualMachineError) {
                    throw fatal
                } catch (failure: Error) {
                    firstError = firstError ?: failure
                    WorkResult(0, false)
                }
            }
        } catch (failure: BlfException) {
            if (failure.code != ErrorCode.PERSISTENCE_UNAVAILABLE || Thread.currentThread().isInterrupted) throw failure
            throw firstError ?: failure
        }
        firstError?.let { throw it }
        return result
    }

    /**
     * Ob dieser Aufruf den Abgleich bearbeitet hat; ein gleichzeitiger derselben Instanz übernimmt ihn nicht. Die
     * Fälligkeit steht vor der Uhrzeit fest, damit der Anspruch eines anderen Aufrufs dazwischen den eigenen aufhebt.
     */
    private fun reconcileDue(tenant: Tenant): Boolean {
        if (!tenant.reconcilable()) return false
        val tenantId = tenant.tenantId
        val former = reconciledAt[tenantId]
        val now = clock.now()
        if (former != null && now >= former && now < former + interval) return false
        if (!claim(tenantId, former, now)) return false
        var completed = false
        try {
            val worked = reconcile(tenantId)
            completed = true
            return worked
        } finally {
            if (!completed) release(tenantId, former, now)
        }
    }

    private fun claim(tenantId: TenantId, former: Instant?, now: Instant): Boolean =
        if (former == null) {
            reconciledAt.putIfAbsent(tenantId, now) == null
        } else {
            reconciledAt.replace(tenantId, former, now)
        }

    private fun release(tenantId: TenantId, former: Instant?, now: Instant) {
        if (former == null) reconciledAt.remove(tenantId, now) else reconciledAt.replace(tenantId, now, former)
    }

    private fun reconcile(tenantId: TenantId): Boolean {
        val view = PseudonymKeyView.read(keys, tenantId) ?: return true
        return execute(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            val open = tenants.find(tx, tenantId, LockMode.SHARED)?.reconcilable() == true
            if (open) reconciliation.apply(tx, tenantId, view)
            open
        }
    }

    private fun Tenant.reconcilable(): Boolean = state != TenantState.DELETED && erasureStartedAt == null

    private fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        repeat(TRANSACTION_MAX_ATTEMPTS) { attempt ->
            try {
                return unitOfWork.execute(scope, work)
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt + 1 == TRANSACTION_MAX_ATTEMPTS) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
            }
        }
        error("Die Anzahl der Transaktionsversuche ist positiv")
    }

    companion object {
        /** `PSEUDONYM_KEY_CHECK_INTERVAL` (SPEC-495). */
        val PSEUDONYM_KEY_CHECK_INTERVAL: Duration = Duration.ofSeconds(60)

        private val MIN_INTERVAL: Duration = Duration.ofSeconds(1)
        private val MAX_INTERVAL: Duration = Duration.ofSeconds(300)

        /** `PSEUDONYM_REKEY_BATCH_SIZE` (SPEC-248). */
        fun validateBatchSize(size: Int) {
            if (size <= 0) {
                throw InitializationFailed(
                    ErrorCode.PSEUDONYMIZATION_CONFIGURATION_INVALID, parameter = "PSEUDONYM_REKEY_BATCH_SIZE",
                )
            }
        }

        /** Weist einen Abstand außerhalb von 1 s bis 300 s ab. */
        fun validateInterval(interval: Duration) {
            if (interval !in MIN_INTERVAL..MAX_INTERVAL) {
                throw InitializationFailed(
                    ErrorCode.PSEUDONYMIZATION_CONFIGURATION_INVALID, parameter = "PSEUDONYM_KEY_CHECK_INTERVAL",
                )
            }
        }

        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        private const val TRANSACTION_MAX_ATTEMPTS = 5
    }
}
