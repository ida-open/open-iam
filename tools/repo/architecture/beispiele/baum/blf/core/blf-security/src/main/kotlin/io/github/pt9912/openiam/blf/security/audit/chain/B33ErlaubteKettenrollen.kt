package io.github.pt9912.openiam.blf.security.beispiel

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID

class B33ErlaubteKettenrollen(private val chain: AuditChainStore) {
    fun issuerRecords(tx: Transaction, scope: TransactionScope) = chain.records(tx, scope, null, 20)
    fun verifyCheckpoints(tx: Transaction, scope: TransactionScope) = chain.checkpoints(tx, scope)
    fun archivePrefix(tx: Transaction, scope: TransactionScope, id: UUID) = chain.archive(tx, scope, id)
    fun removeExpiredPrefix(tx: Transaction, scope: TransactionScope, id: UUID) = chain.remove(tx, scope, id)
}
