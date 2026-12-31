package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotForm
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
    var now: Instant = Instant.parse("2026-12-01T10:00:00Z")
        private set

    fun advanceTo(instant: Instant) {
        require(instant >= now)
        now = instant
    }
    val clock = Clock { now }
    private val objectIds = mutableSetOf<UUID>()
    private val catalog = PackageCatalog(listOf(PERSON, TEAM))
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization,
        world.audit, catalog, emptyList(), clock, ledger = world.ledger(clock), counters = world.counters,
        standCauses = MemoryStandCauseStore(),
    )

    fun <T> inTenant(tenant: TenantId, work: (Transaction) -> T): T =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant), work)

    fun publish(tenant: TenantId, version: String = "1", displayOperator: String = "trim"): RuleStand =
        catalog.activate(tenant, """
            {"formatVersion":"1","packageId":"display","version":"$version","schemaRefs":["person"],"rules":[{
              "ruleId":"display","typeId":"person","effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"display",
                "value":{"op":"$displayOperator","args":[{"op":"attr","source":"resource","name":"name"}]}}}]}
        """.trimIndent())

    fun publishMixed(tenant: TenantId): RuleStand = catalog.activate(tenant, """
        {"formatVersion":"1","packageId":"mixed","version":"1","schemaRefs":["person"],"rules":[
          {"ruleId":"display","typeId":"person","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"display","value":{"op":"attr","source":"resource","name":"basis"}}},
          {"ruleId":"other","typeId":"person","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"other","value":{"op":"attr","source":"resource","name":"name"}}}]}
    """.trimIndent())

    fun publishBasis(tenant: TenantId): RuleStand = catalog.activate(tenant, """
        {"formatVersion":"1","packageId":"basis","version":"1","schemaRefs":["person"],"rules":[
          {"ruleId":"basis","typeId":"person","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"basis","value":{"op":"attr","source":"resource","name":"name"}}}]}
    """.trimIndent())

    fun storeObject(tenant: TenantId, number: Long, type: String = TYPE): UUID {
        val snapshot = checkNotNull(catalog.snapshot(type))
        val created = newObject(tenant, number, snapshot, "Ada")
        inTenant(tenant) { tx -> world.objects.insertFixture(tx, tenant, created) }
        return created.id
    }

    /** Die Erstberechnung setzt den Zielwert in Version 2. Der Eingangsname bestimmt die nächste Berechnung. */
    fun enqueue(tenant: TenantId, number: Long, stand: RuleStand, dueAt: Instant = now,
        inputName: String = " Ada ", previousCalculatedValues: Map<String, ObjectValue> = emptyMap(),
    ): RecalculationJob {
        val initial = newObject(tenant, number, PERSON, "Ada")
        val created = initial.copy(properties = initial.properties + previousCalculatedValues)
        val calculated = created.copy(version = 2, properties = created.properties + ("display" to TypedValue.Text("Ada")))
        val changed = calculated.copy(version = 3, properties = calculated.properties + ("name" to TypedValue.Text(inputName)))
        val attempts = if (dueAt.isAfter(now)) 1 else 0
        val job = RecalculationJob(
            tenant, UUID(1, number), changed.id, TYPE, RuleVersion(stand.packageId, stand.version), changed.id,
            changed.version, CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "ada"))),
            RecalculationStatus.PENDING, attempts, dueAt, attempts.toLong(), null,
        )
        inTenant(tenant) { tx ->
            world.objects.insertFixture(tx, tenant, created)
            check(world.objects.updateFixture(tx, tenant, calculated, created.version))
            check(world.objects.updateFixture(tx, tenant, changed, calculated.version))
            world.jobs.insert(tx, tenant, job)
        }
        return job
    }

    private fun newObject(tenant: TenantId, number: Long, snapshot: SchemaSnapshot, name: String): ObjectInstance {
        val id = UUID(0, number)
        check(objectIds.add(id))
        return ObjectInstance(tenant, id, snapshot.typeId, snapshot.version, 1, mapOf("name" to TypedValue.Text(name)))
    }

    fun restTenant(tenant: TenantId, state: TenantState, since: Instant = now) {
        world.memoryUnitOfWork.execute(TransactionScope.Installation) { tx ->
            val before = checkNotNull(world.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
            val current = before.copy(
                state = state, version = before.version + 1, since = since,
                locks = if (before.state == TenantState.ACTIVE) before.locks + TenantLock(since) else before.locks,
                deletionDueAt = since.plus(Duration.ofDays(30)).takeIf { state == TenantState.DELETION_PENDING },
            )
            check(world.tenants.update(tx, current, before.version))
        }
    }

    /** Der Löschlauf ist vollständig, die Installation führt noch den Mandantensatz und dessen Sperrzeitraum. */
    fun deletedTenant(tenant: TenantId) {
        world.memoryUnitOfWork.execute(TransactionScope.Installation) { tx ->
            world.tenants.insert(tx, Tenant(
                tenant, TenantState.DELETED, 3, now,
                locks = listOf(TenantLock(now.minus(Duration.ofDays(31)))),
                erasureStartedAt = now.minusSeconds(1),
            ))
        }
    }

    fun jobs(tenant: TenantId): List<RecalculationJob> =
        inTenant(tenant) { tx -> world.jobs.list(tx, tenant, null, null, null, 100) }

    fun runner(claimSize: Int, rights: RecalculationRightsSource = { _, _ -> RecalculationRights(null, emptyMap()) },
        guard: RightsChangeGuard? = null,
        checks: TenantFailureChecks? = null,
        maxAttempts: Int = RecalculationRunner.MAX_RECALC_ATTEMPTS,
        unit: UnitOfWork = world.memoryUnitOfWork,
        jobs: RecalculationStore = world.jobs,
    ): RecalculationRunner = RecalculationRunner(
        unit, checks?.failing(world.tenants) ?: world.tenants,
        jobs, world.objects, stands, component, clock, world.counters,
        rights, claimSize = claimSize, leaseDuration = LEASE, maxAttempts = maxAttempts, guard = guard,
        observability = checks,
    )

    companion object {
        const val TYPE = "person"
        val LEASE: Duration = Duration.ofSeconds(30)
        private val PERSON = SnapshotForm.derive(TYPE, listOf(
            PropertyDefinition("name", DataType.TEXT, required = true),
            PropertyDefinition("display", DataType.TEXT, calculated = true),
            PropertyDefinition("basis", DataType.TEXT, calculated = true),
            PropertyDefinition("other", DataType.TEXT, calculated = true),
        ), emptyList())
        private val TEAM = SnapshotForm.derive("team", listOf(
            PropertyDefinition("name", DataType.TEXT, required = true),
        ), emptyList())
    }
}
