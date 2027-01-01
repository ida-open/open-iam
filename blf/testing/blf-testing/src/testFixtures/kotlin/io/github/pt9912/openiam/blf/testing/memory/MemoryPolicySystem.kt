package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.CursorKeySubject
import io.github.pt9912.openiam.blf.testing.EffectiveRoleSubject
import io.github.pt9912.openiam.blf.testing.ObjectSeed
import io.github.pt9912.openiam.blf.testing.PlannedRelationSubject
import io.github.pt9912.openiam.blf.testing.PolicyDataSourceSubject
import io.github.pt9912.openiam.blf.testing.PolicyModelCompilerSubject
import io.github.pt9912.openiam.blf.testing.PolicySubject
import io.github.pt9912.openiam.blf.testing.PreviewSubject
import io.github.pt9912.openiam.blf.testing.ResponsibilitySubject
import io.github.pt9912.openiam.blf.testing.RightsChangeGuardSubject
import io.github.pt9912.openiam.blf.testing.RightsGuardLocks
import io.github.pt9912.openiam.blf.testing.SystemRoleSubject
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/**
 * Policy, Lesesicht, Systemrollen und Cursor-Schlüssel im Speicher; [defect] spielt eine Verletzung in den Port ein,
 * den sie betrifft. Die Lesesicht liest die Objekte und Beziehungen derselben Datenhaltung, in die die Fälle schreiben.
 */
internal class MemoryPolicySystem(
    private val defect: PolicyDefect?, scopeFault: ModuleScopeFault? = null, objectDefect: Defect? = null,
) {
    private val accesses = ModuleMemoryAccess(scopeFault)
    private val database = MemoryDatabase()
    private val determinations = MemoryDeterminations(defect)
    private val unitOfWork = OutageUnitOfWork(MemoryUnitOfWork(database), determinations, defect)
    private val objects = MemoryObjectStore(objectDefect)
    private val relations = MemoryRelationStore(null, declaredSourceTypes = mapOf(
        "contract-link" to "contract_node", "contract-other-link" to "contract_node",
    ))
    private val seed = ObjectSeed { tx, tenantId, instance -> objects.insertFixture(tx, tenantId, instance) }
    private val data = MemoryPolicyData(defect, determinations)

    fun policy() = PolicySubject(
        MemoryPolicy(determinations, defect), MemoryPolicy(determinations, defect), determinations, unitOfWork, data,
        seed,
    )

    fun dataSource() = PolicyDataSourceSubject(unitOfWork, data, objects, relations, seed)

    fun systemRoles() = MemorySystemRoles(defect).let { SystemRoleSubject(it.provider, it) }

    fun cursorKeys() = MemoryCursorKeys(defect).let { CursorKeySubject(it.provider, it) }

    fun effectiveRoles() = MemoryRoleAssignments(defect, accesses).let { EffectiveRoleSubject(it, it, unitOfWork, accesses) }

    fun plannedRelations() = MemoryPlannedAccess(defect, accesses).let { PlannedRelationSubject(it, it, unitOfWork, accesses) }

    fun responsibilities() =
        MemoryResponsibilities(defect, accesses).let { ResponsibilitySubject(it, it, unitOfWork, accesses) }

    fun rightsGuard(): RightsChangeGuardSubject {
        val models = MemoryRightsModels()
        val guard = MemoryRightsGuard(models, accesses, defect)
        val other = MemoryRightsGuard(models, accesses, defect)
        // Die Doubles verwenden einen pro Fall exklusiven Bestand.
        val locks = RightsGuardLocks { _, _ -> }
        return RightsChangeGuardSubject(guard, other, models, unitOfWork, locks, accesses, reportsModel = true)
    }

    fun modelCompiler() =
        MemoryModelCompiler(defect, accesses).let { PolicyModelCompilerSubject(it, it, unitOfWork, accesses) }

    fun preview() = MemoryPreview(defect, accesses).let { PreviewSubject(it, it, unitOfWork, accesses, it) }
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

/** Derselbe Rechte-Guard wie im Vertragslauf für speichergebundene Kompositionsproben. */
fun memoryRightsChangeGuard(): RightsChangeGuard = MemoryPolicySystem(null).rightsGuard().guard
