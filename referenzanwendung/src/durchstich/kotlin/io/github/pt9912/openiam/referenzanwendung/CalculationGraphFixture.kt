package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessInstanceFilter
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.policy.Grant
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals

internal class CalculationGraphFixture(
    database: String, work: Path, val broker: Boolean, repeatedPrefix: Boolean = false, leafRule: Boolean = false,
    private val withProcess: Boolean = false,
    private val clock: Clock = Clock(Instant::now),
    retentionDays: Int = BrokerIntakeBinding.DEFAULT_RETENTION_DAYS,
    cleanupBatchSize: Int = 500,
    processExecution: ProcessExecution? = null,
    private val declaredEventTypes: List<String> = emptyList(),
    aufbau: Bauart? = null,
) : AutoCloseable {
    private val registry = TypeRegistry.register("referenzanwendung", listOf(Types))
    private val snapshot = checkNotNull(registry.snapshot(TYPE))
    private val store = PostgresRegisteredObjectStore(registry.snapshots)
    private val jobs = PostgresRecalculationStore()
    private val outbox = PostgresOutboxStore()
    private val approvals = mutableMapOf<TenantId, Freigabe>()
    private val url = installDerivedSchema(database, Referenzschema.registry(registry), work)
    val publisher = ProbeBrokerPublisher()
    val signals = BrokerSignalsProbe()
    private val basis = Grundlage(
        { DriverManager.getConnection(url) }, registry,
        grants = Basiskomposition.GRANTS + OPERATIONS.map { Grant("iam-admin", it, TYPE) } +
            listOf("object.create", "object.read").map { Grant("iam-admin", it, LEAF) } +
            if (withProcess) listOf(Grant("iam-admin", "process.read", typeId = null)) else emptyList(),
        clock = clock,
    )
    val app = aufbau.start(basis) {
        Basiskomposition(
            basis.connections, basis.grants, basis.clock, registry = basis.registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            processExecution = processExecution,
            calculationMessaging = if (broker) CalculationMessaging(publisher, signals, retentionDays) else null,
            eventCausesCleanupBatchSize = cleanupBatchSize, declaredEventTypes = declaredEventTypes,
        )
    }
    val commands = app.commands

    init {
        prepare(TENANT, repeatedPrefix, leafRule)
        prepare(FOREIGN, repeatedPrefix, leafRule)
    }

    private fun prepare(tenant: TenantId, repeated: Boolean, leafRule: Boolean) {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        val permission = Freigabe(deklarationen = Basiskomposition.prozessDeklarationen(declaredEventTypes))
        approvals[tenant] = permission
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), permission.eintraege)
        val file = rules(repeated, leafRule)
        val stand = app.rules.submit(caller(tenant = tenant), file, permission.nachweis(tenant, file)).stand
        app.rules.activate(caller(tenant = tenant), stand.packageId, stand.version, stand.digest)
        inTenant(tenant) { tx ->
            (1..7).forEach { number ->
                val props = if (number == 1) mapOf("name" to text("Wurzel"), "summary" to text("alt"), "copy" to text("alt"),
                    "alternate" to text("alt")) else mapOf("name" to text("alt"))
                store.insertFixture(tx, tenant, ObjectInstance(tenant, id(number), TYPE, snapshot.version, 1, props))
            }
            val links = listOf(
                Link(11, PREFIX, 1, 2), Link(12, DUPLICATE, 1, 2), Link(13, TAIL, 2, 3),
                Link(14, ALTERNATE, 1, 4), Link(15, TAIL, 4, 5), Link(16, SPARE, 6, 3),
            ) + if (repeated) listOf(Link(17, PREFIX, 2, 2)) else emptyList()
            links.forEach { link ->
                app.relations.insert(tx, tenant, RelationInstance(
                    tenant, id(link.number), link.type, id(link.source), id(link.target), 1,
                ), fixtureOperationCauses)
            }
        }
    }

    fun change(number: Int, name: String, actor: String) = commands.update(
        caller(actor), ObjectUpdate("change-$number", TYPE, id(number), 1, mapOf("name" to text(name)), snapshot.version),
    )

    fun deliveries(cause: UUID): List<OutboxEntry> = inTenant(TENANT) { tx ->
        outbox.unsent(tx, TENANT, null, 100).filter { it.aggregateId == cause }
    }

    fun deliver(row: OutboxEntry, sent: Boolean = true, subscription: String = SUBSCRIPTION): IntakeResult {
        if (sent) inTenant(TENANT) { tx -> outbox.markSent(tx, TENANT, row.eventId, clock.now()) }
        return checkNotNull(app.calculationIntake).receive(
            subscription, InboundMessage(row.type, row.headers, row.body),
        )
    }

    fun processes(tenant: TenantId = TENANT, definitionId: String = PROCESS) =
        app.processQueries.list(caller(tenant = tenant), ProcessInstanceFilter(definitionId = definitionId)).items

    fun activateAdditional(file: ByteArray, tenant: TenantId = TENANT) {
        val permission = approvals.getValue(tenant)
        val stand = app.rules.submit(caller(tenant = tenant), file, permission.nachweis(tenant, file)).stand
        app.rules.activate(caller(tenant = tenant), stand.packageId, stand.version, stand.digest)
    }

    fun connection() = DriverManager.getConnection(url)

    fun seedLeaf(number: Int) = inTenant(TENANT) { tx ->
        val leaf = checkNotNull(registry.snapshot(LEAF))
        store.insertFixture(tx, TENANT, ObjectInstance(TENANT, id(number), LEAF, leaf.version, 1, mapOf("name" to text("Blatt"))))
    }

    fun seedDetachedInput(source: Int, change: Int, relationType: String? = null, target: Int? = null) =
        inTenant(TENANT) { tx ->
            jobs.addOpenCause(tx, TENANT, OpenInputCause(
                tenantId = TENANT,
                changeId = id(change),
                objectId = id(source),
                attributeId = if (relationType == null) "name" else null,
                relationTypeId = relationType,
                targetId = target?.let(::id),
                causeId = if (relationType == null) id(source) else id(change),
                causeVersion = 2,
                eventId = id(change),
                causes = causes("nachholen"),
                jobs = null,
            ))
        }

    fun markSent(row: OutboxEntry, sentAt: Instant) = inTenant(TENANT) { tx ->
        outbox.markSent(tx, TENANT, row.eventId, sentAt)
    }

    fun purgeSent(sentUntil: Instant) = inTenant(TENANT) { tx -> outbox.purgeSent(tx, TENANT, sentUntil, 100) }

    fun suspendTenant(tenant: TenantId) = app.unitOfWork.execute(TransactionScope.Installation) { tx ->
        val current = checkNotNull(app.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
        app.tenants.update(tx, current.copy(state = TenantState.SUSPENDED, version = current.version + 1), current.version)
    }

    fun list(tenant: TenantId = TENANT) = inTenant(tenant) { tx -> jobs.list(tx, tenant, null, null, null, 100) }

    fun inputs(vararg sources: Int) = inputsOf(sources.map(::id))

    fun inputsOf(sources: List<UUID>) = inTenant(TENANT) { tx -> jobs.openCauses(tx, TENANT, sources) }

    fun value(number: Int, attribute: String, tenant: TenantId = TENANT) = inTenant(tenant) { tx ->
        checkNotNull(store.find(tx, tenant, TYPE, id(number), forUpdate = false)).properties[attribute]
    }

    fun writeBackAudit() = inTenant(TENANT) { tx ->
        app.auditChain.records(tx, TransactionScope.Tenant(TENANT), null, 100)
            .map { it.event.draft }
            .filter { it.actor.principalId == "recalculation" && it.objectRef.id == id(1).toString() }
    }

    fun drain() {
        var due = app.recalculation.claim(TENANT).orEmpty()
        while (due.isNotEmpty()) {
            due.forEach { assertEquals(JobOutcome.COMPLETED, app.recalculation.process(it)) }
            due = app.recalculation.claim(TENANT).orEmpty()
        }
    }

    private fun <T> inTenant(tenant: TenantId, work: (Transaction) -> T): T =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    override fun close() = app.close()

    private fun rules(repeated: Boolean, leafRule: Boolean): ByteArray {
        val summaryPath = if (repeated) listOf(PREFIX, PREFIX, TAIL) else listOf(PREFIX, TAIL)
        val assignments = if (repeated) mapOf("summary" to summaryPath) else mapOf(
            "summary" to summaryPath, "copy" to listOf(DUPLICATE, TAIL), "alternate" to listOf(ALTERNATE, TAIL),
        )
        val withLeaf = if (leafRule) assignments + ("leaf_value" to listOf(LEAF_LINK)) else assignments
        val rules = withLeaf.map { (attribute, path) ->
            val jsonPath = path.joinToString(",") { "\"$it\"" }
            """{"ruleId":"$attribute","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"$attribute","value":{"op":"attr","source":"resource","name":"name","path":[$jsonPath]}}}"""
        }
        val schemas = CanonicalJson.write(if (leafRule) listOf(TYPE, LEAF) else listOf(TYPE))
        val processes = if (withProcess) """
            ,"processes":[{"id":"$PROCESS","trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE","change":"UPDATED"},
              "steps":[{"stepId":"warten","type":"WAIT_FOR_TIMER","durationSeconds":"60"}]}]
        """.trimIndent() else ""
        return """{"formatVersion":"1","packageId":"route","version":"1","schemaRefs":$schemas,
          "rules":[${rules.joinToString(",")}]$processes}""".trimIndent().encodeToByteArray()
    }

    private data class Link(val number: Int, val type: String, val source: Int, val target: Int)

    private object Types : TypeModuleProvider {
        override val types: List<Class<*>> = listOf(Node::class.java, Leaf::class.java)
    }

    @ObjectType(TYPE)
    @Relation(id = PREFIX, target = TYPE, max = 1)
    @Relation(id = DUPLICATE, target = TYPE, max = 1)
    @Relation(id = ALTERNATE, target = TYPE, max = 1)
    @Relation(id = TAIL, target = TYPE, max = 1)
    @Relation(id = SPARE, target = TYPE, max = 1)
    @Relation(id = LEAF_LINK, target = LEAF, max = 1)
    private data class Node(
        val name: String, @Calculated val summary: String?, @Calculated val copy: String?,
        @Calculated val alternate: String?, @Calculated val leaf_value: String?,
    )

    @ObjectType(LEAF)
    private data class Leaf(val name: String?)

    companion object {
        const val TYPE = "calculationnode"
        const val PREFIX = "calc_prefix"
        const val DUPLICATE = "calc_duplicate"
        const val ALTERNATE = "calc_alternate"
        const val TAIL = "calc_tail"
        const val SPARE = "calc_spare"
        const val LEAF = "calculationleaf"
        const val LEAF_LINK = "calc_leaf"
        const val SUBSCRIPTION = "blf_referenzanwendung_recalculation"
        const val PROCESS_SUBSCRIPTION = "blf_referenzanwendung_process"
        private const val PROCESS = "route_broker"
        val TENANT = TenantId("berechnung")
        val FOREIGN = TenantId("andere_berechnung")
        private val OPERATIONS =
            listOf("object.read", "object.update", "object.delete", "relation.create", "relation.delete")

        fun id(number: Int) = UUID(0, number.toLong())

        fun text(value: String) = TypedValue.Text(value)

        fun causes(actor: String) = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", actor)))

        fun caller(actor: String = "admin", tenant: TenantId = TENANT) = SecurityContext(
            principalId = actor, principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
            identityId = null, permissions = setOf("iam-admin"), authenticatedAt = Instant.now(),
            correlationId = UUID.randomUUID().toString(),
        )
    }
}
