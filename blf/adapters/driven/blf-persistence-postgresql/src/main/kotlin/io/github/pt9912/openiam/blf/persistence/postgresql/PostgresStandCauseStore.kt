package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.StandMember
import io.github.pt9912.openiam.blf.api.stands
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

    override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet =
        JdbcStandCauses(tx.jdbc(tenantId), tenantId).read(stand, usedVersion)

    override fun lockForConfirm(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): Map<StandKey, CauseSet> =
        JdbcStandCauses(tx.jdbc(tenantId), tenantId).lockForConfirm(tx as JdbcTransaction, keys)

    override fun confirm(
        tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
        confirmedFrom: ConfirmedFrom, expected: CauseSet,
    ) = JdbcStandCauses(tx.jdbc(tenantId), tenantId)
        .confirm(tx as JdbcTransaction, stand, actors, confirmedFrom, expected)

    override fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): List<ActorRecord> =
        JdbcStandCauses(tx.jdbc(tenantId), tenantId).confirmers(keys)

    override fun unknownSubjects(
        tx: Transaction, tenantId: TenantId, after: CauseSubject?, limit: Int,
    ): List<CauseSubject> = JdbcUnknownStands(tx.jdbc(tenantId), tenantId).page(after, limit)

    override fun unknownStands(
        tx: Transaction, tenantId: TenantId, subject: CauseSubject, members: Set<StandMember>,
    ): List<StandKey> {
        val connection = tx.jdbc(tenantId)
        val own = JdbcUnknownStands(connection, tenantId).carrierKeys(subject)
        val access = JdbcStandCauses(connection, tenantId)
        return subject.stands(own, members).filter { access.read(it, null).unknown }
    }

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
