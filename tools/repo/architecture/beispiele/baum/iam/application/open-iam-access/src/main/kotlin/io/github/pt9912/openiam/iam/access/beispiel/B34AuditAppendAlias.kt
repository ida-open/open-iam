package io.github.pt9912.openiam.iam.access.beispiel

import io.github.pt9912.openiam.blf.api.AuditLog as AppendPort
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

fun appendDirectly(log: AppendPort, tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord) =
    log.append(tx, scope, seal)
