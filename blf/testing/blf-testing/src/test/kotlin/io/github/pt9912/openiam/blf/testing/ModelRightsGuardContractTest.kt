package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** `ModelRightsChangeGuard` durch die Vertragsfälle des Testkits. */
class ModelRightsGuardContractTest {
    /**
     * Von `RCG-CT-01` weicht allein (f) ab: Ohne unbekannte Urheber zählt ein Eintrag mit `onlyBy` wie jeder andere
     * bekannte. Jede andere Zeile bis (i) besteht, und die Isolation (`ISO-01`) besteht ganz. Zeile (j) prüft der Fall
     * vor dem ersten Modell; mit Modell belegt sie `UnknownCausesGuardTest`.
     *
     * @spec SPEC-304 Nr. 1
     * @spec SPEC-386 Nr. 3
     * @spec SPEC-388 Nr. 1 b) (1)
     */
    @Test
    fun `der ausgelieferte Guard weicht allein bei der Ausnahme ohne unbekannte Urheber ab`() {
        val cases = RightsChangeGuardContract.run("blf-policy") { ModelRightsGuardWorld().subject() }.cases
        assertEquals(listOf("ISO-01", "RCG-CT-01"), cases.map { it.fixtureId })
        assertEquals(
            listOf("PASS", "FAIL"), cases.map { it.verdict.name }, cases.joinToString("\n") { it.detail.orEmpty() },
        )
        assertEquals(
            "RCG-CT-01 weicht ab: (f) liefert Reject(code=OWN_ADVANTAGE_REJECTED, evaluations=[AuditEvaluation(" +
                "packageId=contract, rulePackageVersion=1, decisionId=null, matchedRuleIds=[])]), erwartet Allow",
            cases.last().detail,
        )
    }

    /**
     * @spec SPEC-388 Nr. 1 a) Eigene Wächter dürfen Stände weglassen, ein nicht aktiver Stand ist falsch.
     */
    @Test
    fun `ein eigener Waechter darf seine Staende weglassen aber keinen fremden Stand nennen`() {
        fun run(entries: List<AuditEvaluation>) = RightsChangeGuardContract.run("eigener") {
            val system = MemoryPolicySystem(null).rightsGuard()
            val own = object : RightsChangeGuard by system.guard {
                override fun check(
                    tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
                ): RightsCheck = when (val result = system.guard.check(tx, handle, change, actors)) {
                    is RightsCheck.Allow -> result.copy(evaluations = entries)
                    is RightsCheck.Reject -> result.copy(evaluations = entries)
                }
            }
            RightsChangeGuardSubject(own, system.otherGuard, system.models, system.unitOfWork, system.locks,
                system.accesses)
        }
        run(emptyList()).assertPassed()
        val invalid = run(listOf(AuditEvaluation("fremd", "7", matchedRuleIds = emptyList())))
        assertEquals(listOf("ISO-01", "RCG-CT-01"), invalid.failures.map { it.fixtureId })
    }

    /**
     * A3 und R4 am ausgelieferten Guard: Eine Seite der Beziehungen außer der Ordnung bzw. mit doppelter Kennung ist
     * `POLICY_UNAVAILABLE`. Eine fremde Zeile in derselben Seite ändert die Entscheidung nicht.
     *
     * @spec SPEC-441 Nr. 1 a) vertragswidrige Lesesicht bei der Prüfung auf Vorteile
     * @spec SPEC-300 Nr. 5
     */
    @Test
    fun `eine vertragswidrige Lesesicht ist POLICY_UNAVAILABLE, eine fremde Zeile ohne Wirkung`() {
        val pages = mapOf<(List<ViewRelation>) -> List<ViewRelation>, RightsCheck>(
            { page: List<ViewRelation> -> page } to RightsCheck.Allow(setOf(0), listOf(AuditEvaluation("contract", "1", matchedRuleIds = emptyList()))),
            { page: List<ViewRelation> -> page.map { if (it == page.first()) foreign(it) else it } } to
                RightsCheck.Allow(setOf(0), listOf(AuditEvaluation("contract", "1", matchedRuleIds = emptyList()))),
            { page: List<ViewRelation> -> page.reversed() } to RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, listOf(AuditEvaluation("contract", "1", matchedRuleIds = emptyList()))),
            { page: List<ViewRelation> -> page.take(1) + page } to RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, listOf(AuditEvaluation("contract", "1", matchedRuleIds = emptyList()))),
        )
        for ((page, expected) in pages) {
            var read = 0
            val world = ModelRightsGuardWorld { view ->
                object : PolicyReadView by view {
                    override fun relations(
                        relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
                    ) = view.relations(relationTypeId, nodeId, end, after, limit).let {
                        if (it.size < 2) it else page(it).also { read++ }
                    }
                }
            }
            val (actor, other) = listOf(1L, 2L).map(::contractId).map {
                ActorRecord("contract-issuer", "person-$it", identityId = it, personId = it)
            }
            val (changed, kept) = listOf(8L, 9L).map {
                ObjectInstance(A, contractId(it), OBJECT_TYPE, OBJECT_SCHEMA, 1, state("offen"))
            }
            listOf(changed, kept).forEach(world::addInstance)
            for (holder in listOf(actor, other)) {
                world.addActor(A, holder)
                for (held in listOf(changed, kept)) {
                    world.addRelation(A, RelationRef(HOLDER, held.id, checkNotNull(holder.identityId)))
                }
            }
            world.allowReadWhen(A, RightsReadCondition("contract_state", "offen", HOLDER))
            val closed = changed.copy(version = 2, properties = state("zu"))
            val change = RightsChange(
                Instant.EPOCH, RightsCheckContext.COMMAND, false,
                PlannedChange(listOf(PlannedObjectChange(changed, closed, emptyMap())), emptyList()),
                emptyList(), emptyList(), emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null,
            )
            val subject = world.subject()
            val actual = subject.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                subject.guard.check(tx, subject.guard.open(tx, A), change, listOf(actor))
            }
            assertEquals(expected, actual)
            assertTrue(read > 0)
        }
    }

    private fun foreign(row: ViewRelation) = row.copy(relation = row.relation.copy(tenantId = ContractTenants.B))

    private fun state(value: String) = mapOf("contract_state" to TypedValue.Text(value))

    private companion object {
        val A = ContractTenants.A
        const val HOLDER = "contract_holder"
    }
}
