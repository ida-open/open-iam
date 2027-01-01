package io.github.pt9912.openiam.blf.testing.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.EngineWorld
import io.github.pt9912.openiam.blf.testing.PackageCatalog
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class ObjectCommandTenantTest {
    /**
     * @spec SPEC-300 Nr. 3 b), d) und e) Die Vorprüfung weist vor Lesetransaktion und Rechtezähler ab.
     * @spec SPEC-302 TENANT_SUSPENDED bei gesperrtem Mandanten
     * @spec SPEC-440 Nr. 5 a) Kein Ermitteln der Sperrart für die fünf abgewiesenen Befehle
     */
    @Test
    fun `alle Objektbefehle lesen beim gesperrten Mandanten allein den Mandantensatz`() {
        checkRejections(TenantState.SUSPENDED, ErrorCode.TENANT_SUSPENDED)
    }

    /**
     * @spec SPEC-300 Nr. 3 b), d) und e) Die Vorprüfung weist vor Lesetransaktion und Rechtezähler ab.
     * @spec SPEC-302 TENANT_UNKNOWN bei fehlendem oder gelöschtem Mandanten
     */
    @Test
    fun `alle Objektbefehle weisen fehlende und gelöschte Mandanten vor der Sperrwahl ab`() {
        checkRejections(null, ErrorCode.TENANT_UNKNOWN)
        checkRejections(TenantState.DELETED, ErrorCode.TENANT_UNKNOWN)
    }

    /**
     * @spec SPEC-300 Nr. 3 b), d) und e) Die Vorprüfung weist vor Lesetransaktion und Rechtezähler ab.
     * @spec SPEC-302 TENANT_SUSPENDED bei Löschvormerkung
     */
    @Test
    fun `alle Objektbefehle weisen vorgemerkte Mandanten vor der Sperrwahl ab`() {
        checkRejections(TenantState.DELETION_PENDING, ErrorCode.TENANT_SUSPENDED)
    }

    /**
     * @spec SPEC-300 Nr. 3 e) Die Sperre geht dem Fehler beim Modellladen vor.
     */
    @Test
    fun `auch bei nicht verfügbarem Modell weist die Vorprüfung den gesperrten Mandanten ab`() {
        checkRejections(TenantState.SUSPENDED, ErrorCode.TENANT_SUSPENDED, broken = true)
        val active = TenantPath(TenantState.ACTIVE, CounterMode.ADVANCE, split = true, broken = true)
        val failure = assertThrows<BlfException> { active.run(Command.CREATE) }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
        assertEquals(listOf("Aufruf", "Mandant NONE", "Lesen", "Modell"), active.trace)
    }

    private fun checkRejections(status: TenantState?, code: ErrorCode, broken: Boolean = false) {
        for (command in Command.entries) {
            val path = TenantPath(status, CounterMode.ADVANCE, split = true, broken = broken)
            val before = path.world.state.snapshot()
            val failure = assertThrows<BlfException> { path.run(command) }
            assertEquals(code, failure.code)
            assertEquals(code.name, failure.message)
            assertEquals(listOf("Aufruf", "Mandant NONE"), path.trace)
            assertTrue(path.world.authorization.questions.isEmpty())
            assertEquals(before, path.world.state.snapshot())
        }
    }

    /**
     * @spec SPEC-300 Nr. 3 e) Erst NONE, dann Sperrwahl, nach dem Zähler SHARED vor den Versionslesungen
     * @spec SPEC-386 Nr. 6 Beide Zählermodi bei den Objekt- und Relationsbefehlen
     * @spec SPEC-440 Nr. 5 a) und b) Vorprüfung und erneute Prüfung über beide Autorisierungswege
     */
    @Test
    fun `aktive Mandanten durchlaufen bei allen Befehlen beide Prüfungen in Sperrfolge`() {
        for (split in listOf(false, true)) {
            for (mode in listOf(CounterMode.SHARED, CounterMode.ADVANCE)) {
                for (command in Command.entries) {
                    val path = TenantPath(TenantState.ACTIVE, mode, split)
                    path.run(command)
                    val stands = listOf("Abbildungen", "Modell", "Regeln")
                    assertEquals(listOf("Aufruf", "Mandant NONE", "Lesen"), path.trace.take(3))
                    assertEquals(stands, path.trace.subList(3, 6).sorted())
                    assertEquals(listOf("Aufruf", "Zähler $mode", "Mandant SHARED"), path.trace.subList(6, 9))
                    assertEquals(stands, path.trace.subList(9, 12).sorted())
                    assertEquals(1, path.trace.count { it == "Lesen" })
                    assertEquals(2, path.trace.count { it == "Aufruf" })
                    assertEquals(1, path.trace.count { it == "Mandant SHARED" })
                    assertEquals(split, "Principal" in path.trace)
                    assertTrue(path.world.events().isNotEmpty())
                }
            }
        }
    }
}

internal class ObjectMutationBindingTest {
    /**
     * @spec SPEC-300 Nr. 3 e) Die Sperrwahl am Objektport setzt die Möglichkeit der Vorprüfung voraus.
     */
    @Test
    fun `gebundene Sperrwahl braucht die Mandantenregistry`() {
        val path = TenantPath(TenantState.ACTIVE, CounterMode.SHARED, split = false)
        path.component()
        path.component(bound = false, tenants = null)
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, assertThrows<BlfException> { path.component(tenants = null) }.code)
    }
}

private enum class Command { CREATE, UPDATE, DELETE, ADD, REMOVE }

private class TenantPath(status: TenantState?, mode: CounterMode, val split: Boolean, broken: Boolean = false) {
    val world = EngineWorld()
    val trace = mutableListOf<String>()
    private val scope = TransactionScope.Tenant(A)
    private val source = UUID(0, 3)
    private val target = UUID(0, 2)
    private val linked = RelationInstance(A, UUID(0, 11), "link", source, target, 1)
    private val guards = MemoryPolicySystem(null).rightsGuard()
    private val policy = MemoryPolicySystem(null).policy()
    private val clock = io.github.pt9912.openiam.blf.api.Clock { Instant.EPOCH }
    private val actor = SecurityContext("writer", "USER", "https://idp.example", A.value, null,
        setOf("object.create", "object.read", "object.update", "object.delete", "attribute.write",
            "relation.create", "relation.delete"), Instant.EPOCH, UUID(0, 9).toString())

    init {
        val active = Tenant(A, TenantState.ACTIVE, 1, Instant.EPOCH)
        val since = Instant.EPOCH.plusSeconds(1)
        val due = since.plusSeconds(86400)
        val suspended = Tenant(A, TenantState.SUSPENDED, 2, since, listOf(TenantLock(since)))
        val pending = suspended.copy(state = TenantState.DELETION_PENDING, deletionDueAt = due)
        val tenant = when (status) {
            null -> null
            TenantState.ACTIVE -> active
            TenantState.SUSPENDED -> suspended
            TenantState.DELETION_PENDING -> pending
            TenantState.DELETED -> pending.copy(state = status, version = 3, since = due, deletionDueAt = null,
                erasureStartedAt = due, recordedDestroyedKeys = emptyList())
        }
        world.memoryUnitOfWork.execute(scope) { tx ->
            if (tenant != null) world.tenants.insert(tx, tenant)
            if (status == TenantState.ACTIVE) {
                world.objects.insertFixture(tx, A, ObjectInstance(A, source, "note", "", 1,
                    mapOf("title" to TypedValue.Text("Alt"))))
                world.objects.insertFixture(tx, A, ObjectInstance(A, target, "person", "", 1,
                    mapOf("name" to TypedValue.Text("Ada"))))
                guards.models.addObject(A, source)
                guards.models.addActor(A, ActorRecord(actor.issuer, "target", identityId = target))
            }
        }
    }

    private val registry = object : TenantRegistry by world.tenants {
        override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
            assertEquals(A, tenantId)
            assertEquals(scope, tx.scope)
            trace += "Mandant $lock"
            return world.tenants.find(tx, tenantId, lock)
        }
    }
    private val resolver = DefaultAuthorizationStep(registry, policy.policy, policy.dataSource, clock)
    private val basic = object : AuthorizationStep by world.authorization {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) =
            resolver.resolve(tx, context, lock)
    }
    private val twoSteps = object : AuthorizationStep by basic, MutationAuthorizationStep {
        override fun beginMutation(tx: Transaction, context: SecurityContext) = basic.resolve(tx, context, LockMode.SHARED)

        override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller {
            trace += "Principal"
            return MutationCaller(caller, ActorRecord(caller.principal.issuer, caller.principal.principalId))
        }
    }
    private val revisions = object : CounterStore by world.counters {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
            assertEquals(CounterKey.Rights, counter)
            trace += "Zähler $mode"
            return world.counters.lock(tx, tenantId, counter, mode, expected)
        }
    }
    private val schemas = PackageCatalog(listOf(
        SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)),
            listOf(RelationDefinition("link", "person", 0, null))),
        SchemaSnapshot("person", "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList()),
    ))
    private val catalog = object : CatalogView by schemas {
        override fun deletionDeclarations(typeId: String) = DeletionDeclarations(false, emptyList())

        override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> {
            trace += "Regeln"
            return schemas.activeStands(tx, tenantId)
        }
    }
    private val counted = mode == CounterMode.ADVANCE
    private val binding = ObjectMutationRights(
        RuleStands(catalog, ProcessDeclarations(emptyList())),
        { _, _ ->
            trace += "Modell"
            if (broken) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            ObjectMutationModel(ModelStand("policy", "1", 1),
                if (counted) setOf(CalculatedAttributeRef("note", "title")) else emptySet(),
                if (counted) setOf("link") else emptySet())
        },
        { _, _ -> trace += "Abbildungen"; RecalculationRights(null, emptyMap()) },
        guards.guard,
    )

    private fun access(name: String) = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            assertEquals(this@TenantPath.scope, scope)
            trace += name
            return world.memoryUnitOfWork.execute(scope, work)
        }
    }

    fun component(bound: Boolean = true, tenants: TenantRegistry? = registry) = ObjectComponent(
        access("Aufruf"), world.objects, OutboxEventWriter(world.outbox), if (split) twoSteps else basic,
        world.audit, catalog, emptyList(), clock, ledger = world.ledger(clock), counters = revisions,
        readUnitOfWork = access("Lesen"), rightsMutation = if (bound) binding else null,
        tenants = tenants, relations = world.relations, versionProvenance = world.objects, standCauses = world.standCauses,
        relationAccess = { _, _ -> RelationPortAccess(managed = false) },
    )

    fun run(command: Command) {
        if (command == Command.REMOVE && world.state.objects.isNotEmpty()) {
            world.memoryUnitOfWork.execute(scope) { tx ->
                world.relations.insert(tx, A, linked, CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()))
            }
        }
        val port = component()
        val values = mapOf("title" to TypedValue.Text("Neu"))
        when (command) {
            Command.CREATE -> port.create(actor, ObjectCreation("create", "note", values))
            Command.UPDATE -> port.update(actor, ObjectUpdate("update", "note", source, 1, values))
            Command.DELETE -> port.delete(actor, ObjectDeletion("delete", "note", source, 1))
            Command.ADD -> port.createRelation(actor, RelationCreation("add", "link", source, target))
            Command.REMOVE -> port.deleteRelation(actor, RelationDeletion("remove", "link", linked.relationId, 1))
        }
    }
}
