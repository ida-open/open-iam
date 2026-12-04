package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyModelCompiler
import io.github.pt9912.openiam.blf.api.RightsRelevant
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.testing.ModelSeed
import io.github.pt9912.openiam.blf.testing.ModelStands
import java.security.MessageDigest

/**
 * Modellstände je Mandant und ihre Prüfung im Speicher: Der Bericht folgt den Verstößen, Regeln und Prüffällen des
 * Stands; ein Prüffall ist `ALLOW`, wenn eine Erlaubnis und kein Verbot für Aktion und Typ besteht, sonst `DENY`.
 * [defect] spielt eine Verletzung ein.
 */
class MemoryModelCompiler(private val defect: PolicyDefect?) : ModelStands, PolicyModelCompiler {
    private class Stand(val tenantId: TenantId, val ref: PackageRef, val seed: ModelSeed)

    private val stands = ArrayList<Stand>()

    @Synchronized
    override fun submit(tenantId: TenantId, model: ModelSeed, packageId: String, version: String): PackageRef {
        val digest = MessageDigest.getInstance("SHA-256").digest(model.toString().toByteArray())
            .joinToString("") { "%02x".format(it) }
        return PackageRef(packageId, version, digest).also { stands += Stand(tenantId, it, model) }
    }

    @Synchronized
    override fun check(tx: Transaction, tenantId: TenantId, packageRef: PackageRef): ModelCheckReport? {
        val found = stands.firstOrNull { matches(it, tenantId, packageRef) }
        if (found == null) {
            val foreign = stands.any { it.tenantId != tenantId && it.ref == packageRef }
            check(!(foreign && defect == PolicyDefect.COMPILER_FOREIGN_STAND_REJECTED)) {
                "Stand gehört einem anderen Mandanten"
            }
            return null
        }
        val seed = found.seed
        val contentErrors = seed.faults.map { ModelContentError(it.code, it.ruleId, it.fieldPath) }
        val testResults = if (contentErrors.isEmpty()) results(seed) else emptyList()
        return ModelCheckReport(contentErrors, testResults, rights(found))
    }

    private fun matches(stand: Stand, tenantId: TenantId, ref: PackageRef): Boolean {
        val sameTenant = stand.tenantId == tenantId || defect == PolicyDefect.COMPILER_IGNORES_SCOPE
        val sameDigest = stand.ref.digest == ref.digest || defect == PolicyDefect.COMPILER_IGNORES_DIGEST
        return sameTenant && stand.ref.packageId == ref.packageId && stand.ref.version == ref.version && sameDigest
    }

    private fun results(seed: ModelSeed) = seed.testCases.map { case ->
        val matching = seed.rules.filter { it.action == case.action && it.typeId == case.typeId }
        val allowed = matching.any { it.effect == RuleEffect.ALLOWANCE } &&
            matching.none { it.effect == RuleEffect.PROHIBITION }
        val actual = if (allowed) TestOutcome.ALLOW else TestOutcome.DENY
        ModelTestResult(case.caseId, case.expected, actual, actual.name == case.expected.name)
    }

    private fun rights(stand: Stand): RightsRelevant {
        val seeds = if (defect == PolicyDefect.COMPILER_RIGHTS_FROM_OTHER_TENANT) {
            stands.filter { it.ref.packageId == stand.ref.packageId }.map { it.seed }
        } else {
            listOf(stand.seed)
        }
        val rules = seeds.flatMap { it.rules }
        return RightsRelevant(
            rules.flatMap { it.attributeIds }.distinct().sorted(),
            rules.flatMap { it.relationTypeIds }.distinct().sorted(),
            rules.mapNotNull { it.permission }.distinct().sorted(),
        )
    }
}
