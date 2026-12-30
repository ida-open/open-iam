package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AffectedObject
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.Effect
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProposedChange
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.AttributeSelection
import io.github.pt9912.openiam.blf.engine.DependencyAnalysis
import io.github.pt9912.openiam.blf.engine.RuleRuntime
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Unabhängiger Verbraucher mit dem Katalog und den gebundenen Speicherdoubles des BLF. */
internal class LocalRuntimeTest {
    /**
     * @spec LH-FA-09 Happy eigener Typ, veröffentlichtes Paket und lokale Auswertung ohne Netzwerk
     * @spec LH-FA-12 Happy Zuweisung der Redaktionsrolle nach Prüfung, Abhängigkeit, Wirkung und Zustand
     * @spec LH-QA-11 veröffentlichte Regelversion, Abhängigkeit und Erklärung in der Simulation
     * @spec SPEC-029 Entscheidung und angeforderte Zuweisung ohne gespeicherten Trace
     * @spec SPEC-033 validate und evaluate am lokalen Driving Port
     * @spec SPEC-025 Prüfung und wiederholte Auswertung
     */
    @Test
    fun `das Framework liefert am eigenen Typ reproduzierbar dieselbe Entscheidung`() {
        val registry = TypeRegistry.register(listOf(object : TypeModuleProvider {
            override val types = listOf(Article::class.java)
        }))
        val snapshot = checkNotNull(registry.snapshot("article"))
        val world = KatalogWelt()
        val scope = world.tenant()
        val tenant = scope.tenantId
        val installation = world.Instanz(snapshots = registry.snapshots)
        val signing = Freigabe()
        installation.allowlist.apply(scope, signing.eintraege)
        val bytes = """{"formatVersion":"1","packageId":"review","version":"1","schemaRefs":["article"],
            "rules":[{"ruleId":"publish","typeId":"article",
            "when":{"op":"attr","source":"resource","name":"checked"},
            "effect":{"kind":"DECIDE","decision":"GRANT_EDITOR","explanation":"reviewed"}},
            {"ruleId":"assign","typeId":"article",
            "when":{"op":"attr","source":"resource","name":"checked"},
            "effect":{"kind":"REQUEST_ACTION","action":"ASSIGN_EDITOR"}}]}""".toByteArray()
        installation.activate(scope, installation.submit(scope, bytes, signing.nachweis(tenant, bytes)))
        val objects = MemoryObjectStore(null)
        val id = UUID.randomUUID()
        world.unit.execute(scope) {
            objects.insertFixture(it, tenant, ObjectInstance(tenant, id, snapshot.typeId, snapshot.version, 1,
                mapOf("checked" to TypedValue.Bool(false))))
        }
        val rights = PermissionAuthorization(setOf(tenant))
        val stands = RuleStands(installation.view, ProcessDeclarations(emptyList()))
        val counters = world.welt.counters
        val analysis = DependencyAnalysis(world.unit, rights, stands, world.audit, counters, world.clock, { true })
        val selection = AttributeSelection(world.unit, objects, installation.view, rights, world.audit, counters,
            world.clock, { true })
        val runtime: BusinessLogicRuntime = RuleRuntime(world.unit, installation.view, stands, objects,
            MemoryRelationStore(null), rights, world.audit, counters, world.clock, { true }, analysis, selection)
        val actor = world.context(scope).copy(permissions = setOf("object.read", "attribute.read", "schema.read"))
        val request = EvaluationRequest(tenant, actor.correlationId, "review", null, null, null, snapshot.typeId, id)
        assertTrue(runtime.validate(actor, ValidationRequest(tenant, actor.correlationId, snapshot.typeId, id,
            snapshot.version, emptyMap(), emptyList(), emptyList())).valid)
        val graph = runtime.analyzeDependencies(actor, DependencyRequest(tenant, actor.correlationId, "review", null))
        assertEquals(listOf("assign", "publish"), graph.rules.map { it.ruleId })
        assertTrue(graph.rules.all { it.reads.single().attributeId == "checked" })
        val change = ProposedChange(mapOf("checked" to TypedValue.Bool(true)), emptyList(), emptyList())
        repeat(2) {
            val result = runtime.evaluate(actor, request.copy(simulate = true, change = change))
            assertEquals(listOf(AffectedObject("article", id)), result.affectedObjects)
            assertEquals(false, result.trace.persisted)
            assertEquals("1", result.trace.rulePackageVersion)
            assertEquals(listOf("publish", "assign"), result.trace.matchedRuleIds)
            assertEquals(listOf(Effect("review", "publish", EffectKind.DECIDE,
                decision = "GRANT_EDITOR", explanation = "reviewed"),
                Effect("review", "assign", EffectKind.REQUEST_ACTION, action = "ASSIGN_EDITOR")), result.trace.effects)
        }
        val original = runtime.evaluate(actor, request).trace
        assertTrue(original.effects.isEmpty())
        assertEquals(1L, original.inputObjectVersion)
    }

    @ObjectType("article")
    private data class Article(val checked: Boolean)
}
