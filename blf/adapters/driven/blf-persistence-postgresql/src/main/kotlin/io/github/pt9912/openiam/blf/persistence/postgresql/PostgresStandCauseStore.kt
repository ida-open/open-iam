package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction

/** Der Objektport liefert den Bestand für die einmalige Einrichtung; jede Operation nutzt dieselbe Transaktion. */
class PostgresStandCauseStore(private val objects: ObjectStoreReads) : StandCauseStore {
    override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) =
        JdbcStandCauses(tx.jdbc(tenantId), tenantId).unite(stand, causes)

    override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey): CauseSet =
        JdbcStandCauses(tx.jdbc(tenantId), tenantId).read(stand)

    override fun recordSetup(tx: Transaction, tenantId: TenantId, typeId: String, members: Set<String>) {
        recordSetupMarked(tx, tenantId, typeId, members)
    }

    /** Der Einrichter erhält den tatsächlichen Befund mindestens einer neu gekennzeichneten Objektposition. */
    fun recordSetupMarked(tx: Transaction, tenantId: TenantId, typeId: String, members: Set<String>): Boolean {
        val access = JdbcStandCauses(tx.jdbc(tenantId), tenantId)
        return access.recordSetup(typeId, members) { after ->
            objects.page(tx, tenantId, typeId, after, PAGE_SIZE).map { it.id }
        }
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        require(limit > 0) { "limit muss positiv sein" }
        return JdbcStandCauses(tx.jdbc(tenantId), tenantId).eraseTenant(limit)
    }

    private companion object {
        const val PAGE_SIZE = 200
    }
}
