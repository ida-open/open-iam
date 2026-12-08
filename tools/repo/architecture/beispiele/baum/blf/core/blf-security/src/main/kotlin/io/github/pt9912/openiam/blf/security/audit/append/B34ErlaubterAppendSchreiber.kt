package io.github.pt9912.openiam.blf.security.beispiel

import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

class B34ErlaubterAppendSchreiber(private val log: AuditLog) {
    fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord) = log.append(tx, scope, seal)
}
