package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditBindingChange
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.OperatorBindingPort
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TargetRemovalParticipant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.ActingPrincipal
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.FrameworkLog
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.withLock
import kotlin.concurrent.write

/** Übernimmt den vollständigen Stand des Betreibers gemäß SPEC-357. */
class AdoptOperatorBindings(
    private val unitOfWork: UnitOfWork,
    records: RecordStore,
    private val tenants: TenantRegistry,
    private val counters: CounterStore,
    private val audit: AuditWriter,
    private val clock: Clock,
    sourceProfiles: Map<String, OperatorSourceProfile> = emptyMap(),
    private val targetRemoval: TargetRemovalParticipant? = null,
    private val targetPath: Boolean = true,
    private val maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
) : OperatorBindingPort, InitializationParticipant {
    /** Die laufende Komposition gibt den Betreiberzugang frei. Die Wiederherstellung gehört zum Start. */
    constructor(
        unitOfWork: UnitOfWork,
        records: RecordStore,
        tenants: TenantRegistry,
        counters: CounterStore,
        audit: AuditWriter,
        clock: Clock,
        sourceProfiles: Map<String, OperatorSourceProfile>,
        targetRemoval: TargetRemovalParticipant?,
        initialized: () -> Boolean,
    ) : this(unitOfWork, records, tenants, counters, audit, clock, sourceProfiles, targetRemoval) {
        this.initialized = initialized
    }

    private var initialized: () -> Boolean = { true }
    private val store = OperatorBindingRecords(records)
    private val validation = OperatorBindingValidation(sourceProfiles)
    private val ready = ConcurrentHashMap.newKeySet<TenantId>()
    private val tenantAdoptions = ConcurrentHashMap<TenantId, ReentrantLock>()
    private val restoreGate = ReentrantReadWriteLock()
    private val log = System.getLogger(AdoptOperatorBindings::class.java.name)
    private val frameworkLog = FrameworkLog(null, clock, AdoptOperatorBindings::class.java.name)
    private val barrier = ActivityBarrier(frameworkLog)

    init {
        if (maxAttempts < 1) throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
    }

    override fun apply(
        tenantId: TenantId,
        bindings: List<OperatorBinding>,
        removedBindingIds: List<String>,
        changedBy: Actor?,
    ) {
        val principal = ActingPrincipal.of(changedBy)
        if (changedBy != null && principal == null) warnActor(tenantId)
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        barrier.check("applyOperatorBindings", TransactionScope.Tenant(tenantId))
        restoreGate.read {
            tenantAdoptions.computeIfAbsent(tenantId) { ReentrantLock() }.withLock {
                applyLocked(tenantId, bindings, removedBindingIds, principal)
            }
        }
    }

    private fun applyLocked(
        tenantId: TenantId,
        bindings: List<OperatorBinding>,
        removedBindingIds: List<String>,
        principal: Actor?,
    ) {
        val removed = removedBindingIds.toSet()
        val correlation = UUID.randomUUID().toString()
        val adoption = Adoption(tenantId, bindings.associateBy { it.bindingId }, removed, principal, correlation)
        try {
            inTenant(tenantId) { requireActiveTenant(it, tenantId, LockMode.NONE) }
            validation.check(tenantId, bindings, removed)
            retryConflicts { adopt(adoption) }
        } catch (_: AcceptedNoChange) {
            // Die im No-op angelegte Versionszeile ist zurückgerollt.
        } catch (_: InvalidOperatorBinding) {
            reject(adoption, ErrorCode.OPERATOR_BINDING_INVALID)
        } catch (_: MissingRemovalActor) {
            reject(adoption, ErrorCode.OPERATOR_BINDING_ACTOR_MISSING)
        } catch (failure: TenantUnavailable) {
            ready.remove(tenantId)
            throw failure
        } catch (_: RuntimeException) {
            unavailable(tenantId)
        }
        ready.add(tenantId)
        warnDeclarations(bindings)
    }

    /** Liefert den letzten persistent übernommenen Vollstand, auch vor der lokalen Freigabe. */
    fun adopted(tenantId: TenantId): List<OperatorBinding> = inTenant(tenantId) {
        store.stand(it, tenantId, LockMode.SHARED).bindings.values.toList()
    }

    /** Der Zugang setzt eine erfolgreiche lokale Übergabe und den aktuellen Stand des Ziels voraus. */
    fun activeTarget(tenantId: TenantId, targetId: String, bindingId: String, adapterType: String): OperatorBinding? =
        restoreGate.read {
            if (tenantId !in ready) return@read null
            val stand = inTenant(tenantId) { tx ->
                if (tenants.find(tx, tenantId, LockMode.SHARED)?.state != TenantState.ACTIVE) return@inTenant null
                store.stand(tx, tenantId, LockMode.SHARED)
            } ?: return@read null
            if (stand.version == 0L || tenantId !in ready) return@read null
            stand.bindings[bindingId]?.takeIf { it.kind == BindingKind.TARGET && it.targetId == targetId && it.adapterType == adapterType }
                ?: throw BlfException(ErrorCode.CONNECTOR_CONFIGURATION_INVALID)
        }

    /** Freigabe für den Löschlauf, dessen Transaktion auch die zugehörigen Mandantendatensätze entfernt. */
    fun releaseClaims(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val scope = tx.scope
        if (scope is TransactionScope.Tenant && scope.tenantId != tenantId) throw ScopeViolation()
        return store.releaseClaims(tx, tenantId, limit)
    }

    /**
     * Setzt Stand und Belegungen der wiederhergestellten Mandanten zurück, je `restoreId` und Mandant einmal über alle
     * Instanzen. Scheitert der Schritt, besteht in dieser Instanz kein Zugang. Die geteilte Sperre der Mandantensätze
     * hält ihren Zustand bis zum Commit; sie steht für alle Mandanten vor der ersten Zeile (SPEC-386 Nr. 6).
     */
    override fun applyRestore(restore: RestoreNotice, restoredTenants: Set<TenantId>) {
        restoreGate.write {
            val open = ready.toSet()
            ready.clear()
            val reset = retryConflicts {
                unitOfWork.execute(TransactionScope.Installation) { tx ->
                    val locked = restoredTenants.sortedBy { it.value }
                        .map { it to tenants.find(tx, it, LockMode.SHARED)?.state }
                    locked.filter { (id, state) -> reset(tx, id, state, restore.restoreId) }.map { it.first }
                }
            }
            ready.addAll(open - reset.toSet())
        }
    }

    /** Ein Mandant in `DELETED` führt keine Zeile mehr; bei ihm entsteht auch keine über den Restore. */
    private fun reset(tx: Transaction, tenantId: TenantId, state: TenantState?, restoreId: String): Boolean {
        if (state != TenantState.DELETED && !store.markRestored(tx, tenantId, restoreId)) return false
        store.resetStand(tx, tenantId)
        store.resetClaims(tx, tenantId)
        return true
    }

    private fun adopt(adoption: Adoption) {
        val tenantId = adoption.tenantId
        val plan = inTenant(tenantId) { tx ->
            val stand = store.stand(tx, tenantId, LockMode.SHARED)
            val changes = adoption.changes(stand)
            Plan(stand.version, changes.mode(changes.removals(tx, tenantId, targetRemoval, targetPath)))
        }
        inTenant(tenantId) { tx -> adopt(tx, adoption, plan) }
    }

    private fun adopt(tx: Transaction, adoption: Adoption, plan: Plan) {
        val tenantId = adoption.tenantId
        counters.lock(tx, tenantId, CounterKey.Rights, plan.mode)
        requireActiveTenant(tx, tenantId, LockMode.SHARED)
        val initialized = store.initialize(tx, tenantId)
        val stand = store.stand(tx, tenantId, LockMode.EXCLUSIVE)
        if (stand.version != plan.version) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        val changes = adoption.changes(stand)
        val removals = changes.removals(tx, tenantId, targetRemoval, targetPath)
        if (changes.mode(removals) != plan.mode) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        if (!changes.effective(removals)) {
            if (initialized) throw AcceptedNoChange()
            return
        }
        store.claims(tx, tenantId, claimKeys(stand.bindings.values), claimKeys(adoption.bindings.values))
        if (removals.isNotEmpty() && adoption.principal == null) throw MissingRemovalActor()
        store.change(tx, tenantId, stand, adoption.bindings)
        notifyRemoval(tx, adoption, removals)
        audit.append(tx, tx.scope, listOf(event(adoption, changes.audit(removals))))
    }

    private fun OperatorBindingChanges.mode(removals: List<OperatorBindingChanges.Removal>) =
        if (advancesRights(removals)) CounterMode.ADVANCE else CounterMode.SHARED

    private fun notifyRemoval(tx: Transaction, adoption: Adoption, removals: List<OperatorBindingChanges.Removal>) {
        if (removals.isEmpty()) return
        val actors = listOfNotNull(adoption.principal?.let { ActorRecord(it.issuer, it.principalId) }).toSet()
        val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), actors)
        for (targetId in removals.map { it.targetId }.distinct().sorted()) {
            checkNotNull(targetRemoval).removed(tx, adoption.tenantId, targetId, causes)
        }
    }

    /** Meldet eine Angabe `changedBy` ohne handelnden Principal, ohne ihren Wert, auch vor jeder Abweisung (SPEC-357 Nr. 2). */
    private fun warnActor(tenantId: TenantId) = frameworkLog.log(
        LogLevel.WARN, "changedBy nennt keinen handelnden Principal",
        FrameworkLog.scopeFields(TransactionScope.Tenant(tenantId)) + ("operation" to "applyOperatorBindings"),
    )

    private fun warnDeclarations(bindings: List<OperatorBinding>) {
        for (binding in bindings) {
            val declaration = binding.singleHolder ?: continue
            log.log(System.Logger.Level.WARNING, "singleHolder targetId={0} objectClass={1}",
                binding.targetId, declaration.objectClass)
        }
    }

    private fun reject(adoption: Adoption, code: ErrorCode): Nothing {
        try {
            retryConflicts {
                inTenant(adoption.tenantId) { tx ->
                    counters.lock(tx, adoption.tenantId, CounterKey.Rights, CounterMode.SHARED)
                    requireActiveTenant(tx, adoption.tenantId, LockMode.SHARED)
                    audit.append(tx, tx.scope, listOf(event(adoption, null, code)))
                }
            }
        } catch (failure: TenantUnavailable) {
            ready.remove(adoption.tenantId)
            throw failure
        } catch (_: RuntimeException) {
            unavailable(adoption.tenantId)
        }
        throw BlfException(code)
    }

    /** Eine Abweisung trägt [rejection] und kein [change]. */
    private fun event(adoption: Adoption, change: AuditBindingChange?, rejection: ErrorCode? = null) = AuditEventDraft(
        tenantId = adoption.tenantId,
        auditId = UUID.randomUUID(),
        actor = adoption.principal ?: SYSTEM_ACTOR,
        action = "OPERATOR_BINDING_CHANGE",
        objectRef = ObjectRef("OPERATOR_BINDING", null, adoption.tenantId.value, null),
        occurredAt = clock.now(),
        correlationId = adoption.correlation,
        outcome = if (rejection != null) "REJECTED" else "EXECUTED",
        reasonCode = rejection?.name,
        bindingChange = change,
    )

    private fun requireActiveTenant(tx: Transaction, tenantId: TenantId, lock: LockMode) {
        when (tenants.find(tx, tenantId, lock)?.state) {
            TenantState.ACTIVE -> Unit
            null, TenantState.DELETED -> throw TenantUnavailable(ErrorCode.TENANT_UNKNOWN)
            TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw TenantUnavailable(ErrorCode.TENANT_SUSPENDED)
        }
    }

    private fun unavailable(tenantId: TenantId): Nothing {
        ready.remove(tenantId)
        throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private fun <T> inTenant(tenantId: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenantId), work)

    private fun <T> retryConflicts(work: () -> T): T {
        var attempt = 1
        while (true) {
            try {
                return work()
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt >= maxAttempts) throw failure
                attempt++
            }
        }
    }

    private data class Adoption(
        val tenantId: TenantId,
        val bindings: Map<String, OperatorBinding>,
        val removed: Set<String>,
        val principal: Actor?,
        val correlation: String,
    ) {
        fun changes(stand: OperatorBindingRecords.Stand) = OperatorBindingChanges(stand.bindings, bindings, removed)
    }

    private data class Plan(val version: Long, val mode: CounterMode)

    private class AcceptedNoChange : RuntimeException()

    /** Die sonst gültige Übergabe entfernt ein Ziel und nennt keinen handelnden Principal (SPEC-357 Nr. 2). */
    private class MissingRemovalActor : RuntimeException()

    private class TenantUnavailable(code: ErrorCode) : BlfException(code)

    companion object {
        /** Höchstzahl vollständiger Transaktionsversuche bei einem Konflikt (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5
        private val SYSTEM_ACTOR = Actor("system", "operator-binding")
    }
}
