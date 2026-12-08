package io.github.pt9912.openiam.iam.access.beispiel

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

fun appendAsUseCase(writer: AuditWriter, tx: Transaction, scope: TransactionScope, drafts: List<AuditEventDraft>) =
    writer.append(tx, scope, drafts)
