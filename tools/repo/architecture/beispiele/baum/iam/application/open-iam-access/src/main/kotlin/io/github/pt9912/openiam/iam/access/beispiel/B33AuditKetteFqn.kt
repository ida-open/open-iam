package io.github.pt9912.openiam.iam.access.beispiel

import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID

fun archiveFromUseCase(chain: io.github.pt9912.openiam.blf.api.AuditChainStore, tx: Transaction, scope: TransactionScope, id: UUID) =
    chain.archive(tx, scope, id)
