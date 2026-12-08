package io.github.pt9912.openiam.iam.access.beispiel

import io.github.pt9912.openiam.blf.api.AuditChainStore as Chain
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID

fun removeFromUseCase(chain: Chain, tx: Transaction, scope: TransactionScope, id: UUID) = chain.remove(tx, scope, id)

fun removeFromList(values: MutableList<UUID>, id: UUID) = values.remove(id)
