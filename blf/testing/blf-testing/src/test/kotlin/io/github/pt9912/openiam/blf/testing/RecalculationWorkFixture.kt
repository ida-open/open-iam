package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RuleStands
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Ausgangsbestand mit gebundenen Speichern, festen Zeitpunkten und lesbarem Regelstand. */
internal class RecalculationWorkFixture(vararg tenantIds: TenantId) {
    val world = EngineWorld(*tenantIds)
    val now: Instant = Instant.parse("2026-12-01T10:00:00Z")
    val clock = Clock { now }
    private val catalog = PackageCatalog(listOf(PERSON, TEAM))
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization,
        world.audit, catalog, emptyList(), clock, ledger = world.ledger(clock), counters = world.counters,
    )

    fun <T> inTenant(tenant: TenantId, work: (Transaction) -> T): T =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant), work)

    fun publish(tenant: TenantId, version: String = "1"): RuleStand =
        catalog.activate(tenant, """
            {"formatVersion":"1","packageId":"display","version":"$version","schemaRefs":["person"],"rules":[{
              "ruleId":"display","typeId":"person","effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"display",
                "value":{"op":"attr","source":"resource","name":"name"}}}]}
        """.trimIndent())

    fun storeObject(tenant: TenantId, number: Long, type: String = TYPE): UUID {
        val id = UUID(0, number)
        val (snapshot, values) = when (type) {
            TYPE -> PERSON to VALUES
            "team" -> TEAM to mapOf("name" to TypedValue.Text("Betrieb"))
            else -> error("Unbekannter Typ im Testaufbau")
        }
        inTenant(tenant) { tx ->
            world.objects.insert(tx, tenant, ObjectInstance(tenant, id, type, snapshot.version, 1, values))
        }
        return id
    }

    /** Ein Auftrag mit [dueAt] nach der Testuhr wartet nach einem Versuch bis zum nächsten Aufruf. */
    fun enqueue(tenant: TenantId, number: Long, stand: RuleStand, dueAt: Instant = now): RecalculationJob {
        val objectId = storeObject(tenant, number)
        val attempts = if (dueAt.isAfter(now)) 1 else 0
        val job = RecalculationJob(
            tenant, UUID(1, number), objectId, TYPE, RuleVersion(stand.packageId, stand.version), objectId, 1,
            CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "ada"))),
            RecalculationStatus.PENDING, attempts, dueAt, attempts.toLong(), null,
        )
        inTenant(tenant) { tx -> world.jobs.insert(tx, tenant, job) }
        return job
    }

    fun jobs(tenant: TenantId): List<RecalculationJob> =
        inTenant(tenant) { tx -> world.jobs.list(tx, tenant, null, null, null, 100) }

    fun runner(claimSize: Int): RecalculationRunner = RecalculationRunner(
        world.memoryUnitOfWork, world.tenants, world.jobs, world.objects, stands, component, clock, world.counters,
        { _, _ -> RecalculationRights(null, emptyMap()) }, claimSize = claimSize, leaseDuration = LEASE,
    )

    companion object {
        const val TYPE = "person"
        val LEASE: Duration = Duration.ofSeconds(30)
        private val PERSON = SchemaSnapshot(TYPE, listOf(
            AttributeDeclaration("name", AttributeType.TEXT, required = true),
            AttributeDeclaration("display", AttributeType.TEXT, required = false, calculated = true),
        ).associateBy { it.attributeId })
        private val TEAM = SchemaSnapshot("team", mapOf("name" to AttributeDeclaration("name", AttributeType.TEXT, true)))
        private val VALUES = mapOf("name" to TypedValue.Text("Ada"), "display" to TypedValue.Text("Ada"))
    }
}
