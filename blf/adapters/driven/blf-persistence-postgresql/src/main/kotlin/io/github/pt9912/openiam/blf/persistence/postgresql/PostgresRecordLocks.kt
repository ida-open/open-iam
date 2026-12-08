package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.sql.Connection

/** Alle RecordStore-Operationen verwenden den vollständigen Schlüssel im selben Sperrnamensraum. */
internal class RecordLocks(
    private val connection: Connection,
    private val tenantId: TenantId?,
    private val table: String,
) {
    fun acquire(key: List<RecordValue>, mode: LockMode) {
        if (mode == LockMode.NONE) return
        val identity = CanonicalJson.write(
            listOf("open-iam/record/v1", table, tenantId?.value, key.map(::recordLockValue)),
        )
        val number = Sha256.hex(identity).take(16).toULong(16).toLong()
        val function = if (mode == LockMode.SHARED) "pg_advisory_xact_lock_shared" else "pg_advisory_xact_lock"
        connection.prepareStatement("SELECT $function(?)").use {
            it.setLong(1, number)
            it.execute()
        }
    }

    /** Liefert die Seite nach Sperre ihrer fortbestehenden Schlüssel in der gewählten Reihenfolge. */
    fun page(mode: LockMode, columns: List<String>, read: () -> List<Record>): List<Record> {
        if (mode == LockMode.NONE) return read()
        repeat(PAGE_ATTEMPTS) {
            val candidates = read().map { key(it, columns) }
            if (candidates.isEmpty()) return emptyList()
            val savepoint = connection.setSavepoint()
            candidates.forEach { acquire(it, mode) }
            val verified = read()
            if (verified.map { key(it, columns) } == candidates) {
                connection.releaseSavepoint(savepoint)
                return verified
            }
            connection.rollback(savepoint)
            connection.releaseSavepoint(savepoint)
        }
        throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

    private fun key(record: Record, columns: List<String>): List<RecordValue> =
        columns.map { requireNotNull(record.fields[it]) { "Fehlender Primärschlüsselwert" } }

    private companion object {
        const val PAGE_ATTEMPTS = 3
    }
}
