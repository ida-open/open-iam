package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.FrameworkLog
import java.util.UUID

/** Einstellungen der Ablage nach dem Restore und vor dem Anwenden (SPEC-428 Nr. 3 e)). */
class ArchiveState(
    private val work: UnitOfWork,
    private val records: RecordStore,
    private val audit: AuditWriter,
    private val chain: AuditChainStore,
    private val installationId: String,
    private val clock: Clock,
    observer: ObservabilityPort?,
) {
    private val log = FrameworkLog(observer, clock, "open-iam.initialization")

    /** Der Schlüssel ist auch bei leerer Tabelle gesperrt. Die Warnung folgt dem Commit von Zustand und Audit. */
    fun record(decision: AuditDecisionJustification?): ArchiveReport {
        val report = try {
            work.execute(TransactionScope.Installation) { tx ->
                val row = records.get(tx, null, TABLE, KEY, LockMode.EXCLUSIVE)
                if (decision == null) enable(tx, row) else disable(tx, row, decision)
            }
        } catch (failure: BlfException) {
            val parameter = "INSTALLATION_ID".takeIf { failure.code == ErrorCode.INSTALLATION_CONFIGURATION_INVALID }
            throw InitializationFailed(failure.code, parameter = parameter).also { it.initCause(failure) }
        } catch (failure: TransactionFailed) {
            throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE).also { it.initCause(failure) }
        }
        when (report) {
            is ArchiveReport.Disabled -> log.log(LogLevel.WARN, "Ablage abgeschaltet", emptyMap())
            is ArchiveReport.Enabled -> if (report.reenabled) {
                log.log(LogLevel.WARN, "Ablage wieder eingeschaltet", emptyMap())
            }
        }
        return report
    }

    private fun enable(tx: Transaction, row: Record?): ArchiveReport.Enabled {
        if (row != null) {
            chain.readHead(tx, TransactionScope.Installation)
            if (!records.delete(tx, null, TABLE, KEY, row)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        return ArchiveReport.Enabled(reenabled = row != null)
    }

    private fun disable(tx: Transaction, row: Record?, decision: AuditDecisionJustification): ArchiveReport.Disabled {
        val at = clock.now()
        val fields = mapOf(
            "disabled_at" to RecordValue.DateTime(at),
            "justification" to TypedValue.Text(decision.justification),
        )
        if (row == null) {
            records.insert(tx, null, TABLE, Record(fields + ("state_key" to KEY.single())))
        } else if (!records.update(tx, null, TABLE, KEY, row, Record(fields))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        val event = AuditEventDraft(
            tenantId = null, installationId = installationId, auditId = UUID.randomUUID(),
            actor = Actor("system", "bootstrap"), action = "ARCHIVE_DISABLED",
            objectRef = ObjectRef("ARCHIVE", null, installationId, null), archiveChange = decision,
            occurredAt = at, correlationId = UUID.randomUUID().toString(), outcome = "EXECUTED",
        )
        audit.append(tx, TransactionScope.Installation, listOf(event))
        return ArchiveReport.Disabled(decision.justification)
    }

    private companion object {
        const val TABLE = "blf_installation_archive_state"
        val KEY = listOf(TypedValue.Text("archive"))
    }
}
