package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.CalculationBrokerRole
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.MemoryBroker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class CalculationBrokerRoleTest {
    private val world = EngineWorld(TENANT, FOREIGN)
    private val observability = MemoryObservability(null)
    private val declarations = ProcessDeclarations(emptyList())
    private val packages = PackageCatalog(REGISTRY.snapshots).apply {
        activate(TENANT, rules())
        activate(FOREIGN, rules())
    }
    private val catalog = object : CatalogView by packages {
        override fun relation(relationTypeId: String): RegisteredRelation? = REGISTRY.snapshot(ROOT_TYPE)
            ?.relationDefinitions?.singleOrNull { it.relationId == relationTypeId }
            ?.let { RegisteredRelation(ROOT_TYPE, it) }
    }
    private val scheduler = RecalculationScheduler(
        RuleStands(catalog, declarations), world.jobs, { NOW }, relations = world.relations, brokerScheduling = true,
    )
    private val events = EventWriter { tx, tenant, event ->
        val schemaVersion = if (event.type == ObjectComponent.OBJECT_CHANGED) {
            checkNotNull(REGISTRY.snapshot(event.payload.getValue("typeId") as String)).version
        } else null
        world.outbox.append(tx, tenant, brokerEventRow(tenant, event, schemaVersion))
    }
    private val objects = ObjectComponent(
        world.memoryUnitOfWork, world.objects, events, world.authorization, world.audit,
        catalog, emptyList(), { NOW }, recalculation = scheduler, ledger = world.ledger { NOW }, counters = world.counters,
        relations = world.relations,
        standCauses = MemoryStandCauseStore(),
    )
    private val intake: BrokerMessageIntake

    /** Objekte des Nachrichteneingangs; [answer] ändert, was der Speicher zu einer Kennung liefert. */
    private var answer: (ObjectInstance?) -> ObjectInstance? = { it }
    private val sources = object : ObjectStoreReads by world.objects {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            answer(world.objects.find(tx, tenantId, typeId, objectId, forUpdate))
    }

    init {
        val lifecycle = LifecycleWorkAdmission().apply { transitionTo(LifecycleState.INITIALIZING) }
        val roles = mapOf(BrokerKernelRole.RECALCULATION to
            CalculationBrokerRole(world.counters, world.tenants, sources, scheduler))
        intake = BrokerMessageIntake(BrokerIntakeBinding(INSTALLATION, declarations, InitializationRequest(), roles),
            world.memoryUnitOfWork, world.outbox, { NOW }, observability, lifecycle)
        MemoryBroker(intake, null).use { broker ->
            assertEquals(BrokerVerdict.VERIFIED, intake.verifyBroker(broker, Durability.REQUIRED))
        }
        lifecycle.transitionTo(LifecycleState.READY)
        intake.startWorkers()
        seed(TENANT, OBJECTS)
        seed(FOREIGN, FOREIGN_OBJECTS)
    }

    @AfterEach
    fun close() = observability.close()

    /**
     * @spec SPEC-026 Auftragsanlage aus Objekt- und Relationsereignissen
     * @spec SPEC-300 Nr. 8
     * @spec SPEC-402 Nr. 3 a)
     * @spec SPEC-429 Nr. 3
     */
    @Test
    fun `Objektversion Relation und Mandant bestimmen die festgeschriebenen Auftragsursachen`() {
        val first = update(TENANT, OBJECTS.source, expected = 1, actor = "first")
        val next = update(TENANT, OBJECTS.source, expected = 2, actor = "next")
        val other = update(FOREIGN, FOREIGN_OBJECTS.source, expected = 1, actor = "other")
        assertTrue(world.state.jobs.isEmpty())
        assertEquals(IntakeResult.ACKNOWLEDGE, receive(next))
        assertEquals(IntakeResult.ACKNOWLEDGE, receive(first))
        assertEquals(IntakeResult.ACKNOWLEDGE, receive(other))

        assertEquals(IntakeResult.ACKNOWLEDGE, receive(unlink()))

        val committed = world.state.jobs.values.toList()
        assertEquals(4, committed.size)
        assertEquals(setOf(
            Cause(TENANT, OBJECTS.root, OBJECTS.source, 2, "first"),
            Cause(TENANT, OBJECTS.root, OBJECTS.source, 3, "next"),
            Cause(FOREIGN, FOREIGN_OBJECTS.root, FOREIGN_OBJECTS.source, 2, "other"),
            Cause(TENANT, OBJECTS.root, OBJECTS.edge, 2, "unlink"),
        ), committed.map(::cause).toSet())
        assertTrue(committed.all { it.ruleVersion == RULE && it.status == RecalculationStatus.PENDING })
    }

    /**
     * @spec SPEC-026 Deduplikation bei wiederholter Zustellung
     * @spec SPEC-094 Idempotenz am Broker-Eingang
     * @spec SPEC-429 Nr. 3
     */
    @Test
    fun `wiederholte Zustellung nutzt den abgeschlossenen Ursachenstand auch nach einer neuen Relation`() {
        val message = update(TENANT, OBJECTS.source, expected = 1, actor = "change")
        assertEquals(IntakeResult.ACKNOWLEDGE, receive(message))
        val committed = world.state.jobs
        assertEquals(OBJECTS.root, committed.values.single().objectId)
        val addition = objects.createRelation(caller(TENANT, "link"), RelationCreation("link", LINK, OBJECTS.otherRoot, OBJECTS.source))
        assertTrue(world.state.relations.containsKey(TENANT to addition.relationId))

        assertEquals(IntakeResult.ACKNOWLEDGE, receive(message))
        assertEquals(committed, world.state.jobs)
    }

    /**
     * @spec SPEC-026 Deduplikation bei wiederholter Zustellung
     * @spec SPEC-094 Idempotenz am Broker-Eingang
     * @spec SPEC-429 Nr. 3
     */
    @Test
    fun `wiederholte Relationslöschung erzeugt keinen Auftrag über einen neuen Pfad`() {
        val deletion = unlink()
        assertEquals(IntakeResult.ACKNOWLEDGE, receive(deletion))
        val committed = world.state.jobs
        assertEquals(OBJECTS.root, committed.values.single().objectId)
        val relation = objects.createRelation(caller(TENANT, "prefix"),
            RelationCreation("prefix", PREFIX, OBJECTS.otherRoot, OBJECTS.root))
        assertEquals(RelationInstance(TENANT, relation.relationId, PREFIX, OBJECTS.otherRoot, OBJECTS.root, 1),
            world.state.relations[TENANT to relation.relationId])

        assertEquals(IntakeResult.ACKNOWLEDGE, receive(deletion))
        assertEquals(committed, world.state.jobs)
    }

    /**
     * @spec SPEC-026 Atomare Auftragsanlage und Bindung an die Ursache
     * @spec SPEC-094 Erneute Zustellung nach Rollback
     * @spec SPEC-429 Nr. 6
     */
    @Test
    fun `gescheiterter Commit bleibt offen und die erneute Zustellung legt den Auftrag an`() {
        val message = update(TENANT, OBJECTS.source, expected = 1, actor = "change")
        val pending = world.state.openCauses.single()
        assertNull(pending.jobs)
        assertTrue(world.state.jobs.isEmpty())
        world.database.faults.failNextCommit(TransactionFailed.Kind.UNAVAILABLE)
        assertEquals(IntakeResult.RETRY, receive(message))
        assertTrue(world.state.jobs.isEmpty())
        assertEquals(listOf(pending), world.state.openCauses)
        observability.export()
        assertTrue(observability.received().isEmpty())

        assertEquals(IntakeResult.ACKNOWLEDGE, receive(message))
        val job = world.state.jobs.values.single()
        assertEquals(Cause(TENANT, OBJECTS.root, OBJECTS.source, 2, "change"), cause(job))
        assertEquals(listOf(job.jobId), world.state.openCauses.single().jobs)
    }

    /**
     * @spec SPEC-301 Nr. 6 a)
     * @spec SPEC-429 Nr. 6
     */
    @Test
    fun `im gesperrten Mandanten bleibt die Neuberechnung offen`() {
        val message = update(TENANT, OBJECTS.source, expected = 1, actor = "change")
        world.memoryUnitOfWork.execute(TransactionScope.Installation) { tx ->
            val current = checkNotNull(world.tenants.find(tx, TENANT, LockMode.EXCLUSIVE))
            world.tenants.update(tx, current.copy(state = TenantState.SUSPENDED, version = current.version + 1),
                current.version)
        }
        assertEquals(IntakeResult.RETRY, receive(message))
        assertTrue(world.state.jobs.isEmpty())
        assertNull(world.state.openCauses.single().jobs)
    }

    /**
     * R12: Liefert der Speicher zum geänderten Objekt die Zeile eines anderen Mandanten, gilt es als fehlend: Die
     * Eingabe ist ohne Auftrag erledigt und die Nachricht quittiert.
     *
     * @spec SPEC-300 Nr. 5 fremde Zeile am Nachrichteneingang
     */
    @Test
    fun `die Zeile eines anderen Mandanten legt am Nachrichteneingang keinen Auftrag an`() {
        val message = update(TENANT, OBJECTS.source, expected = 1, actor = "change")
        answer = { it?.copy(tenantId = FOREIGN) }
        assertEquals(IntakeResult.ACKNOWLEDGE, receive(message))
        assertTrue(world.state.jobs.isEmpty())
        assertTrue(world.state.openCauses.isEmpty())
    }

    private fun seed(tenant: TenantId, ids: GraphIds) = world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
        val root = checkNotNull(REGISTRY.snapshot(ROOT_TYPE))
        val source = checkNotNull(REGISTRY.snapshot(SOURCE_TYPE))
        for (id in listOf(ids.root, ids.otherRoot)) {
            world.objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, ROOT_TYPE, root.version, 1, emptyMap()))
        }
        world.objects.insertFixture(tx, tenant,
            ObjectInstance(tenant, ids.source, SOURCE_TYPE, source.version, 1, mapOf("name" to TypedValue.Text("alt"))))
        world.relations.insert(tx, tenant, RelationInstance(tenant, ids.edge, LINK, ids.root, ids.source, 1), fixtureOperationCauses)
    }

    private fun update(tenant: TenantId, source: UUID, expected: Long, actor: String): InboundMessage {
        val known = events(tenant).map { it.headers.getValue("messageId") }.toSet()
        objects.update(caller(tenant, actor), ObjectUpdate("update-$expected", SOURCE_TYPE, source, expected,
            mapOf("name" to TypedValue.Text("Stand ${expected + 1}"))))
        val message = events(tenant).single { it.headers.getValue("messageId") !in known }
        val eventId = UUID.fromString(message.headers.getValue("messageId"))
        assertEquals(expected + 1, world.state.objects[Triple(tenant, SOURCE_TYPE, source)]?.version)
        val entry = world.state.openCauses.single { it.tenantId == tenant && it.eventId == eventId }
        assertEquals(source, entry.causeId)
        assertEquals(expected + 1, entry.causeVersion)
        assertNull(entry.jobs)
        return message
    }

    private fun unlink(): InboundMessage {
        val priorEvents = events(TENANT).map { it.headers.getValue("messageId") }.toSet()
        val deleted = objects.deleteRelation(caller(TENANT, "unlink"), RelationDeletion("unlink", LINK, OBJECTS.edge, 1))
        assertEquals(2L, deleted.version)
        assertNull(world.state.relations[TENANT to OBJECTS.edge])
        return events(TENANT).single { it.headers.getValue("messageId") !in priorEvents }
            .also { assertEquals("RelationChanged.v2", it.type) }
    }

    private fun events(tenant: TenantId) = world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
        world.outbox.unsent(tx, tenant, null, 100).map { InboundMessage(it.type, it.headers, it.body) }
    }

    private fun receive(message: InboundMessage) = intake.receive(SUBSCRIPTION, message)

    private fun cause(job: RecalculationJob) = Cause(job.tenantId, job.objectId, job.causeId,
        job.causeVersion, job.causes.actors.single().principalId)
        .also { assertEquals(setOf(ActorRecord(ISSUER, it.actor)), job.causes.actors) }

    private data class Cause(val tenant: TenantId, val objectId: UUID, val id: UUID, val version: Long, val actor: String)

    private data class GraphIds(val root: UUID, val otherRoot: UUID, val source: UUID, val edge: UUID)

    private companion object {
        const val ROOT_TYPE = "broker_calc_root"
        const val SOURCE_TYPE = "broker_calc_source"
        const val LINK = "broker_calc_link"
        const val PREFIX = "broker_calc_prefix"
        const val INSTALLATION = "Calculation_Probe"
        const val SUBSCRIPTION = "blf_Calculation_Probe_recalculation"
        const val ISSUER = "https://idp.example"
        val TENANT = TenantId("calculation-probe")
        val FOREIGN = TenantId("calculation-foreign")
        val NOW: Instant = Instant.parse("2030-01-02T03:04:05Z")
        val OBJECTS = GraphIds(UUID(0, 1), UUID(0, 2), UUID(0, 3), UUID(0, 4))
        val FOREIGN_OBJECTS = GraphIds(UUID(0, 5), UUID(0, 6), UUID(0, 7), UUID(0, 8))
        val RULE = RuleVersion("broker-calculation", "1")
        val REGISTRY = TypeRegistry.register(listOf(object : TypeModuleProvider {
            override val types = listOf(Root::class.java, Source::class.java)
        }))

        fun rules() = """{"formatVersion":"1","packageId":"${RULE.packageId}","version":"${RULE.version}",
            "schemaRefs":["$ROOT_TYPE","$SOURCE_TYPE"],"rules":[{"ruleId":"display","typeId":"$ROOT_TYPE",
            "effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"display",
            "value":{"op":"attr","source":"resource","name":"name","path":["$LINK"]}}},
            {"ruleId":"summary","typeId":"$ROOT_TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"summary","value":{"op":"attr","source":"resource","name":"name",
            "path":["$PREFIX","$LINK"]}}}]}"""

        fun caller(tenant: TenantId, actor: String) = SecurityContext(
            principalId = actor, principalType = "USER", issuer = ISSUER, tenantId = tenant.value, identityId = null,
            permissions = setOf("object.read", "object.update", "relation.delete", "relation.create"),
            authenticatedAt = NOW, correlationId = UUID(0, 9).toString(),
        )
    }

    @ObjectType(ROOT_TYPE)
    @Relation(id = LINK, target = SOURCE_TYPE, max = 1)
    @Relation(id = PREFIX, target = ROOT_TYPE, max = 1)
    private data class Root(@Calculated val display: String?, @Calculated val summary: String?)

    @ObjectType(SOURCE_TYPE)
    private data class Source(val name: String)
}
