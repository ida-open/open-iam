package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.CursorKeySubject
import io.github.pt9912.openiam.blf.testing.ObjectSeed
import io.github.pt9912.openiam.blf.testing.PolicyDataSourceSubject
import io.github.pt9912.openiam.blf.testing.PolicySubject
import io.github.pt9912.openiam.blf.testing.SystemRoleSubject
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/**
 * Policy, Lesesicht, Systemrollen und Cursor-Schlüssel im Speicher; [defect] spielt eine Verletzung in den Port ein,
 * den sie betrifft. Die Lesesicht liest die Objekte und Beziehungen derselben Datenhaltung, in die die Fälle schreiben.
 */
class MemoryPolicySystem(private val defect: PolicyDefect?) {
    private val database = MemoryDatabase()
    private val determinations = MemoryDeterminations(defect)
    private val unitOfWork = OutageUnitOfWork(MemoryUnitOfWork(database), determinations, defect)
    private val objects = MemoryObjectStore(null)
    private val relations = MemoryRelationStore(null)
    private val seed = ObjectSeed { tx, tenantId, instance -> objects.insert(tx, tenantId, instance) }
    private val data = MemoryPolicyData(defect, determinations)

    fun policy() = PolicySubject(
        MemoryPolicy(determinations, defect), MemoryPolicy(determinations, defect), determinations, unitOfWork, data,
        seed,
    )

    fun dataSource() = PolicyDataSourceSubject(unitOfWork, data, objects, relations, seed)

    fun systemRoles() = MemorySystemRoles(defect).let { SystemRoleSubject(it.provider, it) }

    fun cursorKeys() = MemoryCursorKeys(defect).let { CursorKeySubject(it.provider, it) }
}

/** `UnitOfWork`; mit [PolicyDefect.POLICY_TRANSACTION_FAILS_ON_OUTAGE] wirft sie bei Ausfall der Festlegungen. */
private class OutageUnitOfWork(
    private val delegate: UnitOfWork,
    private val determinations: MemoryDeterminations,
    private val defect: PolicyDefect?,
) : UnitOfWork {
    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        val failing = defect == PolicyDefect.POLICY_TRANSACTION_FAILS_ON_OUTAGE && !determinations.available
        check(!failing) { "Transaktion nicht erreichbar" }
        return delegate.execute(scope, work)
    }
}
