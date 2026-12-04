package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.CursorKeySubject
import io.github.pt9912.openiam.blf.testing.ObjectSeed
import io.github.pt9912.openiam.blf.testing.PolicyDataSourceSubject
import io.github.pt9912.openiam.blf.testing.PolicySubject
import io.github.pt9912.openiam.blf.testing.SystemRoleSubject

/**
 * Policy, Lesesicht, Systemrollen und Cursor-Schlüssel im Speicher; [defect] spielt eine Verletzung in den Port ein,
 * den sie betrifft. Die Lesesicht liest die Objekte und Beziehungen derselben Datenhaltung, in die die Fälle schreiben.
 */
class MemoryPolicySystem(private val defect: PolicyDefect?) {
    private val database = MemoryDatabase()
    private val unitOfWork = MemoryUnitOfWork(database)
    private val objects = MemoryObjectStore(null)
    private val relations = MemoryRelationStore(null)
    private val seed = ObjectSeed { tx, tenantId, instance -> objects.insert(tx, tenantId, instance) }
    private val determinations = MemoryDeterminations(defect)
    private val data = MemoryPolicyData(defect, determinations)

    fun policy() = PolicySubject(
        MemoryPolicy(determinations, defect), MemoryPolicy(determinations, defect), determinations, unitOfWork, data,
        seed,
    )

    fun dataSource() = PolicyDataSourceSubject(unitOfWork, data, objects, relations, seed)

    fun systemRoles() = MemorySystemRoles(defect).let { SystemRoleSubject(it.provider, it) }

    fun cursorKeys() = MemoryCursorKeys(defect).let { CursorKeySubject(it.provider, it) }
}
