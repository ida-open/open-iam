package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PolicyModelCompiler
import io.github.pt9912.openiam.blf.api.RightsRelevant
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.CompilerModelSeed
import io.github.pt9912.openiam.blf.testing.ModelStands
import io.github.pt9912.openiam.blf.testing.PreparedModelStand
import java.security.MessageDigest

/** Wertet die Regeln auf dem eingebetteten Prüffall aus und hält Entwürfe getrennt von entgegengenommenen Ständen. */
internal class MemoryModelCompiler(private val defect: PolicyDefect?, private val accesses: ModuleMemoryAccess) :
    ModelStands, PolicyModelCompiler {
    private data class Stand(val scope: TransactionScope, val prepared: PreparedModelStand, val seed: CompilerModelSeed?)

    private val prepared = HashMap<String, Stand>()
    private val received = ArrayList<Stand>()

    override fun prepare(
        scope: TransactionScope,
        packageId: String,
        version: String,
        model: CompilerModelSeed?,
    ): PreparedModelStand {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$scope:$packageId:$version:$model".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val content = """{"fixture":"$digest"}"""
        return PreparedModelStand(PackageRef(packageId, version, digest), content).also {
            prepared[content] = Stand(scope, it, model)
        }
    }

    override fun receive(scope: TransactionScope, stand: PreparedModelStand) {
        received += prepared.getValue(stand.canonicalContent)
    }

    override fun check(tx: Transaction, scope: TransactionScope, packageRef: PackageRef): ModelCheckReport? {
        accesses.requireScope("compiler.check", tx, scope)
        accesses.touch()
        val found = received.firstOrNull { matches(it, scope, packageRef) }
        if (found == null) {
            val foreign = received.any { it.scope != scope && it.prepared.ref == packageRef }
            check(!(foreign && defect == PolicyDefect.COMPILER_FOREIGN_STAND_REJECTED)) {
                "Stand gehört einem anderen Mandanten"
            }
            return null
        }
        return found.seed?.let { report(found, it) }
    }

    override fun checkCandidate(
        tx: Transaction,
        scope: TransactionScope,
        packageRef: PackageRef,
        canonicalContent: String,
    ): ModelCheckReport {
        accesses.requireScope("compiler.checkCandidate", tx, scope)
        accesses.touch()
        val stand = if (defect == PolicyDefect.COMPILER_REQUIRES_RECEIPT) {
            received.first { it.scope == scope && it.prepared.ref == packageRef }
        } else {
            prepared.getValue(canonicalContent)
        }
        if (defect == PolicyDefect.COMPILER_PERSISTS_CANDIDATE) received += stand
        return report(stand, requireNotNull(stand.seed))
    }

    private fun matches(stand: Stand, scope: TransactionScope, ref: PackageRef): Boolean {
        val actual = stand.prepared.ref
        val sameScope = stand.scope == scope || defect == PolicyDefect.COMPILER_IGNORES_SCOPE
        val sameDigest = actual.digest == ref.digest || defect == PolicyDefect.COMPILER_IGNORES_DIGEST
        return sameScope && actual.packageId == ref.packageId && actual.version == ref.version && sameDigest
    }

    private fun report(stand: Stand, seed: CompilerModelSeed): ModelCheckReport =
        ModelCheckReport(emptyList(), listOf(result(seed)), rights(stand, seed))

    private fun result(seed: CompilerModelSeed): ModelTestResult {
        val case = seed.test
        val matching = seed.rules.filter { rule ->
            val step = rule.path?.single()
            val pathMatches = step == null ||
                (step.direction == PathDirection.FORWARD && step.relationId == seed.relation?.relationTypeId)
            rule.action == case.action && rule.typeId == case.typeId && pathMatches
        }
        val allowed = matching.any { it.effect == RuleEffect.ALLOWANCE } &&
            matching.none { it.effect == RuleEffect.PROHIBITION }
        val actual = if (allowed) TestOutcome.ALLOW else TestOutcome.DENY
        return ModelTestResult(case.caseId, case.expected, actual, actual.name == case.expected.name)
    }

    private fun rights(stand: Stand, seed: CompilerModelSeed): RightsRelevant {
        val seeds = if (defect == PolicyDefect.COMPILER_RIGHTS_FROM_OTHER_TENANT) {
            received.filter { it.prepared.ref.packageId == stand.prepared.ref.packageId }.mapNotNull { it.seed }
        } else {
            listOf(seed)
        }
        val rules = seeds.flatMap { it.rules }
        return RightsRelevant(
            rules.flatMap { it.attributeIds }.distinct().sorted(),
            rules.flatMap { rule -> rule.path.orEmpty().map { it.relationId } }.distinct().sorted(),
            rules.mapNotNull { it.permission }.distinct().sorted(),
        )
    }
}
