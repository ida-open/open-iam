package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.memory.Defect

/** Gegenantworten am Testkit-Eingang: Lesestand, Bestätigende, Versionsgrenze, Installation und Zählung. */
internal object StandCauseContractProbe {
    fun subject(subject: StandCauseStoreSubject, defect: Defect?): StandCauseStoreSubject {
        val store = ProbeStore(subject.store, defect)
        return StandCauseStoreSubject(subject.unitOfWork, store, subject.objects, subject.relations, subject.timing,
            subject.legacyObject)
    }

    private class ProbeStore(private val actual: StandCauseStore, private val defect: Defect?) : StandCauseStore by actual {
        override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet {
            val version = if (defect == Defect.STAND_CAUSE_IGNORES_VERSION) null else usedVersion
            val result = actual.read(tx, tenantId, stand, version)
            if (defect != Defect.STAND_CAUSE_CONSERVATIVE_READ || tx.scope == TransactionScope.Installation) return result
            return CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        }

        override fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): List<ActorRecord> {
            val result = actual.confirmers(tx, tenantId, keys)
            if (defect != Defect.STAND_CAUSE_ALL_ACTORS_CONFIRM || result.isEmpty()) return result
            return keys.flatMap { actual.read(tx, tenantId, it, null).actors }.distinct()
        }

        override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) {
            if (defect == Defect.STAND_CAUSE_REFUSES_INSTALLATION && tx.scope == TransactionScope.Installation) {
                throw ScopeViolation()
            }
            actual.unite(tx, tenantId, stand, causes)
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
            val removed = actual.eraseTenant(tx, tenantId, limit)
            return if (defect == Defect.ERASE_COUNT_IS_LIMIT) limit else removed
        }
    }
}
