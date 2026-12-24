package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditChainMaintenance
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditRecovery
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.FrameworkLog
import java.time.Instant
import java.util.UUID

/**
 * Erfasst einen Restore in der gespeicherten Kette (SPEC-222 Nr. 5). Je Kette laufen Lesen, `AUDIT_RESTORE` und
 * Prüfpunkt in einer Transaktion unter der Sperre des Kettenkopfs; gleichzeitige Instanzen ergeben so ein Ereignis und
 * einen Prüfpunkt. Ein nicht erreichbarer Schlüssel lässt allein den Prüfpunkt ausstehen.
 *
 * Grenze: Jeder Aufruf liest die Kette vom Anfang an.
 */
class StoredAuditRecovery(
    private val unitOfWork: UnitOfWork,
    private val chain: AuditChainStore,
    private val tenants: TenantRegistry,
    private val audit: AuditWriter,
    keys: AuditKeyProvider,
    private val installationId: String?,
    private val clock: Clock,
    observer: ObservabilityPort?,
) : AuditRecovery {
    private val checkpoints = AuditCheckpointCreation(chain, audit, keys, clock)
    private val log = FrameworkLog(observer, clock, "open-iam.audit")

    /**
     * Ob die Kette der Installation erfasst und geprüft wird; vor dem Erfassen der Mandanten zu rufen. Ohne
     * `INSTALLATION_ID` und ohne Kettenkopf entfällt sie, mit Kettenkopf scheitert die Initialisierung (SPEC-222 Nr. 5
     * (a), SPEC-354).
     */
    fun includesInstallation(): Boolean {
        if (installationId != null) return true
        val head = attempt { unitOfWork.execute(TransactionScope.Installation) { chain.readHead(it, it.scope) } }
        if (head.auditId == null) return false
        throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "INSTALLATION_ID")
    }

    override fun recordRestore(
        tenantId: TenantId, restoreId: String, restoredAt: Instant, lastKnownSequence: Long?,
    ): Boolean = record(AuditChainId.tenant(tenantId), ChainRestore(restoreId, restoredAt, lastKnownSequence))

    override fun recordInstallationRestore(restoreId: String, restoredAt: Instant, lastKnownSequence: Long?) {
        val id = installationId ?: throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
        record(AuditChainId.installation(id), ChainRestore(restoreId, restoredAt, lastKnownSequence))
    }

    private fun record(chainId: AuditChainId, restore: ChainRestore): Boolean {
        val outcome = attempt { unitOfWork.execute(chainId.scope) { tx -> record(tx, chainId, restore) } }
        val fields = FrameworkLog.scopeFields(chainId.scope)
        when (outcome) {
            is Outcome.Checkpoint -> {
                val attributes = fields + ("sequence" to outcome.sequence.toString())
                log.count("blf.audit.checkpoint", attributes)
                log.log(LogLevel.INFO, "Audit-Prüfpunkt erzeugt", attributes)
            }
            Outcome.Pending -> log.log(LogLevel.WARN, "Audit-Prüfpunkt steht aus: Schlüssel nicht erreichbar", fields)
            Outcome.Deviating -> log.log(
                LogLevel.WARN, "Audit-Prüfpunkt steht aus: Restore-Angabe passt nicht zum Stand der Kette", fields,
            )
            Outcome.Unchanged, Outcome.StartedAfter -> Unit
        }
        return outcome != Outcome.StartedAfter
    }

    private fun record(tx: Transaction, chainId: AuditChainId, restore: ChainRestore): Outcome {
        val tenant = chainId.tenantId?.let {
            tenants.find(tx, it, LockMode.NONE) ?: throw BlfException(ErrorCode.TENANT_UNKNOWN)
        }
        val stand = RestoredChain.read(tx, chain, chainId)
        if (tenant?.state == TenantState.DELETED && stand.empty) return Outcome.Unchanged
        if (tenant != null && stand.startedAfter(restore.restoredAt, chainId.root)) return Outcome.StartedAfter
        val computed = stand.gap(restore)
        val correlationId = UUID.randomUUID().toString()
        val gap = if (stand.recorded(restore.restoreId)) {
            pendingGap(stand, restore.restoreId, computed)
                ?: return if (stand.checkpointPending) Outcome.Deviating else Outcome.Unchanged
        } else {
            if (computed == null) throw exhausted(chainId)
            val maintenance =
                AuditChainMaintenance(restoreId = restore.restoreId, gap = computed, headAuditId = stand.head.auditId)
            val event = chainId.event(RestoredChain.RESTORE, ACTOR, computed.toSequence + 1, clock.now(), correlationId)
            audit.append(tx, chainId.scope, listOf(event.copy(chainMaintenance = maintenance)))
            computed
        }
        val checkpoint = checkpoints.create(tx, chainId, gap, correlationId) ?: return Outcome.Pending
        return Outcome.Checkpoint(checkpoint.sequence)
    }

    /**
     * Die Lücke des ausstehenden Prüfpunkts. Sie steht allein am jüngsten `AUDIT_RESTORE`, und die vorliegende Angabe
     * ergibt an der jetzigen Kette dieselben Nummern und denselben Zeitpunkt [computed]; mit vorhandenem Prüfpunkt
     * beginnt [computed] hinter ihm oder fehlt und weicht ab (SPEC-222 Nr. 5 (g)).
     */
    private fun pendingGap(stand: RestoredChain, restoreId: String, computed: AuditGap?): AuditGap? {
        if (computed == null) return null
        val newest = stand.newestRestore?.takeIf { it.restoreId == restoreId }?.gap ?: return null
        return newest.takeIf {
            it.fromSequence == computed.fromSequence && it.toSequence == computed.toSequence && it.to == computed.to
        }
    }

    /** Hinter der gespeicherten Nummer lässt sich keine höhere vergeben (SPEC-222 Nr. 5 (d)). */
    private fun exhausted(chainId: AuditChainId) =
        InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE, parameter = "sequence", tenantId = chainId.tenantId)

    private fun <T> attempt(work: () -> T): T {
        var attempt = 1
        while (true) {
            try {
                return work()
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt >= TRANSACTION_MAX_ATTEMPTS) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                attempt++
            }
        }
    }

    private sealed interface Outcome {
        data class Checkpoint(val sequence: Long) : Outcome

        data object Pending : Outcome

        /** Der Prüfpunkt des jüngsten Restores steht aus, und die vorliegende Angabe holt ihn nicht nach. */
        data object Deviating : Outcome

        data object Unchanged : Outcome

        data object StartedAfter : Outcome
    }

    companion object {
        /** Höchstzahl vollständiger Transaktionsversuche bei einem Konflikt (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5
        private val ACTOR = Actor("system", "restore")
    }
}
