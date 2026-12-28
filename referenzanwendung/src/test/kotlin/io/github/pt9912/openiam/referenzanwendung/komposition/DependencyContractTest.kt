package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DependencyGraph
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.DependencyAnalysis
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.testing.RuleCondition
import io.github.pt9912.openiam.blf.testing.RuntimeFixture
import io.github.pt9912.openiam.blf.testing.RuntimePackageSeed
import io.github.pt9912.openiam.blf.testing.RuntimeRuleSeed
import io.github.pt9912.openiam.blf.testing.RuntimeScenarios
import io.github.pt9912.openiam.blf.testing.RuntimeSubject
import io.github.pt9912.openiam.blf.testing.RuntimeWorld
import io.github.pt9912.openiam.blf.testing.Verdict
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import io.github.pt9912.openiam.blf.testing.memory.MemoryRuntime
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Der Durchlauf des Testkits bindet allein die Abhängigkeitsabfrage an die Engine. Die übrigen Operationen laufen am
 * Speicher-Doppel. Die Eingaben des Kits haben eigene Typnamen und die Korrelationsform für Token.
 */
internal class DependencyContractTest {
    /**
     * @spec SPEC-456 Nr. 7 BLR-SC-09 Auswahlversionen und Abhängigkeiten über den Vertragsaufbau
     */
    @Test
    fun `der Vertragsfall der Abhaengigkeiten erreicht die Engine`() {
        val report = RuntimeScenarios.run("engine-analysis") { subject() }
        val selection = report.cases.single { it.fixtureId == "BLR-SC-09" }
        assertEquals(Verdict.PASS, selection.verdict, selection.detail)
    }

    private fun subject(): RuntimeSubject {
        val memory = MemoryRuntime(null)
        val seeds = SeedCatalog(memory)
        val data = MemoryPersistence()
        val counters = data.counterStore()
        val analysis = DependencyAnalysis(
            counters.unitOfWork, SchemaPermission, RuleStands(seeds, ProcessDeclarations(emptyList())),
            object : AuditWriter {
                override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
                    error("unerwartetes Audit")
            }, counters.store, Clock { Instant.EPOCH }, { true }, correlationIds = CorrelationIdForm("64"),
        )
        val port = object : BusinessLogicRuntime by memory {
            override fun analyzeDependencies(context: SecurityContext, request: DependencyRequest): DependencyGraph {
                val graph = analysis.analyzeDependencies(context, request)
                return DependencyGraph(graph.rules.map { rule ->
                    rule.copy(reads = rule.reads.map { it.copy(typeId = RuntimeWorld.TYPE) },
                        writes = rule.writes?.copy(typeId = RuntimeWorld.TYPE))
                })
            }
        }
        return RuntimeSubject(port, seeds)
    }

    private object SchemaPermission : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) =
            Caller(TenantId(checkNotNull(context.tenantId)), Principal(context.issuer, context.principalId, null),
                Call(Instant.EPOCH, context.permissions, context.correlationId))

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>) = questions.map {
            if (it.action !in caller.call.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }

    private class SeedCatalog(memory: MemoryRuntime) : CatalogView, RuntimeFixture by memory {
        private val versions = mutableMapOf<Triple<TenantId, String, String>, RuleStandContent>()
        private val active = mutableMapOf<Pair<TenantId, String>, RuleStand>()
        private val snapshot = SchemaSnapshot(TYPE, listOf(
            AttributeDeclaration(RuntimeWorld.FLAG, AttributeType.BOOLEAN, required = false),
            AttributeDeclaration(RuntimeWorld.NOTE, AttributeType.TEXT, required = false, calculated = true),
        ).associateBy { it.attributeId })

        override fun snapshot(typeId: String) = snapshot.takeIf { typeId == TYPE }

        override fun activeStands(tx: Transaction, tenantId: TenantId) =
            active.filterKeys { it.first == tenantId }.values.toList()

        override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
            versions[Triple(tenantId, packageId, version)]

        override fun installPackage(tenantId: TenantId, pack: RuntimePackageSeed) {
            for ((index, seed) in pack.versions.withIndex()) {
                val rules = seed.rules.joinToString(",") { rule(it) }
                val bytes = """{"formatVersion":"1","packageId":"${pack.packageId}","version":"${seed.version}",
                    "schemaRefs":["$TYPE"],"rules":[$rules]}""".toByteArray()
                val envelope = PackageEnvelope.read(bytes)
                val stand = RuleStand(pack.packageId, seed.version, envelope.digest, index + 1L)
                versions[Triple(tenantId, pack.packageId, seed.version)] = RuleStandContent(stand, envelope.canonical)
                if (seed.version == pack.active) active[tenantId to pack.packageId] = stand
            }
        }

        /** Die unbedingte Aktion der Fixture hat wie die konstante Entscheidung keine Lese- und Schreibwege. */
        private fun rule(seed: RuntimeRuleSeed): String {
            val condition = if (seed.condition == RuleCondition.FLAG_SET) {
                """"when":{"op":"attr","source":"resource","name":"${RuntimeWorld.FLAG}"},"""
            } else ""
            val effect = when (seed.kind) {
                EffectKind.SET_CALCULATED_ATTRIBUTE -> """
                    {"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"${seed.attributeId}",
                     "value":{"op":"literal","type":"TEXT","value":"leer"}}
                """
                EffectKind.REJECT -> """{"kind":"REJECT","code":"DENY"}"""
                EffectKind.DECIDE, EffectKind.REQUEST_ACTION ->
                    """{"kind":"DECIDE","decision":"YES","explanation":"ok"}"""
            }
            return """{"ruleId":"${seed.ruleId}","typeId":"$TYPE",${condition}"effect":$effect}"""
        }
    }

    private companion object {
        const val TYPE = "contract_type"
    }
}
