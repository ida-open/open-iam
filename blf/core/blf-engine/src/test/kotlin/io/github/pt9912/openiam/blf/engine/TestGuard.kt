package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.WriteContext

internal fun testGuard(
    keys: (MutationChange) -> List<StandKey> = { emptyList() },
    decide: (Transaction, WriteContext, MutationChange) -> MutationVerdict,
): MutationGuard = object : MutationGuard {
    override fun stands(tenantId: TenantId, change: MutationChange): List<StandKey> = keys(change)

    override fun check(tx: Transaction, context: WriteContext, change: MutationChange) = decide(tx, context, change)
}
