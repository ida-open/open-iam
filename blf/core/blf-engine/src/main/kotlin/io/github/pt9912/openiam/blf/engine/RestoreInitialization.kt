package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditRecovery
import io.github.pt9912.openiam.blf.api.AuditVerifier
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.FrameworkLog

/**
 * Schritte der Initialisierung mit Restore-Angabe (SPEC-428 Nr. 3 d) und g)). Der Aufrufer führt [record] nach dem
 * Eintragen der Module und vor jedem anderen Schreiben aus und [verify] nach dem Anwenden der Ablage; ohne Angabe ruft
 * er beides nicht.
 *
 * [includesInstallation] entscheidet vor dem ersten `AUDIT_RESTORE`, ob die Kette der Installation teilnimmt, und
 * beendet die Initialisierung, wenn ihre Kennung fehlt, obwohl die Kette besteht (SPEC-222 Nr. 5 (a)).
 */
class RestoreInitialization(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    private val recovery: AuditRecovery,
    private val includesInstallation: () -> Boolean,
    private val verifier: AuditVerifier,
    observer: ObservabilityPort?,
    clock: Clock,
) {
    /** Ergebnis von [record]; allein damit läuft [verify]. */
    class Recorded internal constructor(internal val installation: Boolean)

    private val log = FrameworkLog(observer, clock, "open-iam.initialization")

    /**
     * Erfasst den Restore je Mandant aufsteigend und zuletzt für die Installation und ruft danach jeden Teilnehmer mit
     * den Mandanten, für die `recordRestore` in diesem Lauf `true` geliefert hat.
     */
    fun record(restore: RestoreNotice, participants: List<InitializationParticipant>): Recorded = initializing {
        val installation = includesInstallation()
        val listed = tenantIds()
        warnUnknown(restore, listed)
        val restored = listed.filterTo(linkedSetOf()) {
            recovery.recordRestore(it, restore.restoreId, restore.restoredAt, restore.lastKnownSequences[it.value])
        }
        if (installation) {
            recovery.recordInstallationRestore(restore.restoreId, restore.restoredAt, restore.installationSequence)
        }
        participants.forEach { it.applyRestore(restore, restored) }
        Recorded(installation)
    }

    /**
     * Prüft jede Kette ohne letzte bekannte Nummer, die der Installation zuletzt (SPEC-482 Nr. 5). Ein Befund lässt die
     * Initialisierung nicht scheitern; jeder `MANIPULATION` und jedes `NOT_EXECUTED` steht als `ERROR` im Log.
     */
    fun verify(recorded: Recorded): List<ChainVerification> = initializing {
        val chains = tenantIds().map { verifier.verifyChain(it, lastKnownSequence = null) } +
            listOfNotNull(if (recorded.installation) verifier.verifyInstallationChain(null) else null)
        chains.onEach(::report)
    }

    private fun warnUnknown(restore: RestoreNotice, listed: List<TenantId>) {
        for (unknown in (restore.lastKnownSequences.keys - listed.map { it.value }.toSet()).sorted()) {
            log.log(LogLevel.WARN, "Restore-Angabe nennt einen nicht geführten Mandanten", mapOf("tenant_id" to unknown))
        }
    }

    private fun report(chain: ChainVerification) {
        val manipulated = chain.findings.filter { it.severity == FindingSeverity.MANIPULATION }.map { it.code.name }
        val failed = listOf(chain.result.name).filter { chain.result == VerificationResult.NOT_EXECUTED }
        val scope = chain.tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
        for (code in failed + manipulated) {
            log.log(LogLevel.ERROR, "Prüfung der Audit-Kette nach dem Restore",
                FrameworkLog.scopeFields(scope) + ("code" to code))
        }
    }

    private fun tenantIds(): List<TenantId> =
        unitOfWork.execute(TransactionScope.Installation) { tx -> tenants.list(tx, null) }.map { it.tenantId }

    private fun <T> initializing(step: () -> T): T = try {
        step()
    } catch (failure: InitializationFailed) {
        throw failure
    } catch (failure: BlfException) {
        throw InitializationFailed(failure.code).also { it.initCause(failure) }
    } catch (failure: TransactionFailed) {
        throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE).also { it.initCause(failure) }
    }
}
