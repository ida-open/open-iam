package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.RuleGraphCalculationPreview
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.PreviewContract.DEPENDENCY
import io.github.pt9912.openiam.blf.testing.PreviewContract.TYPE
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Test

class RuleGraphPreviewContractTest {
    /**
     * @spec SPEC-304 Nr. 1 Isolation und Schreibfreiheit der ausgelieferten Vorschau
     * @spec SPEC-388 Nr. 1 d) Ausgewertete Stände einschließlich Zeitablauf
     * @spec CVP-CT-01
     */
    @Test
    fun `die Vorschau der Engine besteht die Vertragsfaelle`() {
        CalculatedValuePreviewContract.run("blf-engine") { GraphWorld().subject() }.assertPassed()
    }
}

/** Die Selbstbeziehung mit mehrwertiger Obergrenze liefert die Liste der eigenen score-Werte. */
private class GraphWorld : PreviewWorld, PreviewStateReader {
    private val engine = EngineWorld(ContractTenants.A, ContractTenants.B)
    private val unit = engine.memoryUnitOfWork
    private val data = MemoryPolicyData(null, MemoryDeterminations())
    private val dormant = mutableSetOf<Pair<TenantId, RelationRef>>()
    private var accesses = 0L
    private var sequence = 0L
    private var firstPreviewTicks = 0
    private var remaining: Int? = null
    private var now = 0L
    private val catalog = PackageCatalog(listOf(
        SchemaSnapshot(TYPE, OBJECT_SCHEMA, listOf(
            PropertyDefinition("input", DataType.INTEGER),
            PropertyDefinition("score", DataType.INTEGER, calculated = true),
            PropertyDefinition("scores", DataType.LIST, elementType = DataType.INTEGER, calculated = true),
        ), listOf(RelationDefinition(DEPENDENCY, "identity", 0, null), RelationDefinition("self", TYPE, 0, null))),
        SchemaSnapshot("identity", OBJECT_SCHEMA, listOf(PropertyDefinition("input", DataType.INTEGER)), emptyList()),
    ))

    fun subject(): PreviewSubject {
        val limits = EngineLimits(maxDuration = 1) {
            if (accesses == 1L) firstPreviewTicks++
            remaining?.let {
                if (it == 0) now += 2_000_000
                remaining = it - 1
            }
            now
        }
        val preview = RuleGraphCalculationPreview(RuleStands(catalog, ProcessDeclarations(emptyList()), limits),
            catalog, engine.objects, engine.relations, engine.jobs, PolicyDataSource { tx, scope, restricted ->
                accesses++
                data.view(tx, scope, restricted)
            }, { _, tenant, refs -> refs.map { (tenant to it) in dormant } })
        return PreviewSubject(preview, this, unit, { accesses }, this)
    }

    override fun exceedDuration() {
        // Der erste Aufruf über dasselbe Delta hat zwei gleich große Bilder. Die zweite Startzeit zählt mit.
        check(firstPreviewTicks > 0 && firstPreviewTicks % 2 == 0)
        remaining = firstPreviewTicks / 2 + 1
    }

    override fun activateStand(tenantId: TenantId, factor: Long) {
        catalog.activate(tenantId, """
            {"formatVersion":"1","packageId":"preview","version":"$factor","schemaRefs":["$TYPE","identity"],
             "rules":[{"ruleId":"score","typeId":"$TYPE","effect":{
               "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"score","value":{"op":"add","args":[
                 {"op":"mul","args":[{"op":"attr","source":"resource","name":"input"},
                   {"op":"literal","type":"INTEGER","value":"$factor"}]},
                 {"op":"size","args":[{"op":"attr","source":"resource","name":"input","path":["$DEPENDENCY"]}]}
               ]}}},{"ruleId":"scores","typeId":"$TYPE","effect":{
               "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"scores","value":{
                 "op":"attr","source":"resource","name":"score","path":["self"]}}}]}
        """.trimIndent())
    }

    override fun addObject(instance: ObjectInstance, pending: Boolean) {
        val tenant = instance.tenantId
        unit.inTenant(tenant) { tx ->
            engine.objects.insertFixture(tx, tenant, instance)
            if (pending) engine.jobs.insert(tx, tenant, recalcJob(tenant, ++sequence).copy(
                typeId = TYPE, objectId = instance.id))
        }
        relate(tenant, RelationRef("self", instance.id, instance.id))
    }

    override fun addTarget(tenantId: TenantId, identityId: UUID) = unit.inTenant(tenantId) { tx ->
        engine.objects.insertFixture(tx, tenantId, ObjectInstance(tenantId, identityId, "identity", OBJECT_SCHEMA, 1,
            mapOf("input" to TypedValue.Integer(1))))
    }

    override fun link(tenantId: TenantId, sourceId: UUID, identityId: UUID, dormant: Boolean) {
        val ref = RelationRef(DEPENDENCY, sourceId, identityId)
        if (dormant) this.dormant += tenantId to ref
        relate(tenantId, ref)
    }

    private fun relate(tenant: TenantId, ref: RelationRef) = unit.inTenant(tenant) { tx ->
        engine.relations.insert(tx, tenant, RelationInstance(tenant, UUID(1, ++sequence), ref.relationTypeId,
            ref.sourceId, ref.targetId, 1), fixtureOperationCauses)
    }

    override fun addHistory(tenantId: TenantId, objectId: UUID) = unit.inTenant(tenantId) { tx ->
        val id = UUID(2, ++sequence)
        val row = outboxEntry(id, "change")
        engine.outbox.append(tx, tenantId, OutboxEntry(id, objectId, row.occurredAt, row.type, row.key,
            row.headers, row.traceContext, row.body, row.messageDigest, row.causes))
        val draft = AuditEventDraft(tenantId, id, Actor("fixture", "fixture"), "OBJECT_CHANGED",
            ObjectRef("OBJECT", TYPE, objectId.toString(), 1), Instant.EPOCH, "fixture", "SUCCESS")
        engine.audit.append(tx, tenantScope(tenantId), listOf(draft))
    }

    override fun snapshot(tenantId: TenantId) = PreviewState(
        engine.state.objects.values.filter { it.tenantId == tenantId }.toSet(),
        engine.state.jobs.values.filter { it.tenantId == tenantId }.toSet(),
        engine.outbox.rows.entries(tenantId).associate { it.eventId to it.messageDigest },
        engine.state.audit.filter { it.tenantId == tenantId }.map {
            AuditRecord(AuditEvent(it, "", it.auditId.toString()), it.occurredAt)
        },
    )
}
