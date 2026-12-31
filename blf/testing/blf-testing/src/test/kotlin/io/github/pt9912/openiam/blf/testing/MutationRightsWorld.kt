package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ModelRecalculationRights
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationModelSource
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import java.time.Instant
import java.util.UUID

/**
 * Objektport und Läufer der Neuberechnung mit Rechteprüfung der Befehle und des Rückschreibens: Sperrwahl über
 * `ObjectMutationRights`, Rechtevergleich über den Guard des Testkits. Das aktive Modell liest `summary` am Prüftyp
 * über [LINK]; das Regelpaket berechnet `summary` aus `x_given_name` der Identität am Ende von [LINK].
 */
internal class MutationRightsWorld {
    val world = EngineWorld(TENANT)
    private val now = Instant.parse("2099-01-01T00:00:00Z")
    private val packages = PackageCatalog(SNAPSHOTS).apply { activate(TENANT, CALCULATION) }
    private val catalog: CatalogView = object : CatalogView by packages {
        override fun relation(relationTypeId: String) = SNAPSHOTS.flatMap { snapshot ->
            snapshot.relationDefinitions.map { RegisteredRelation(snapshot.typeId, it) }
        }.singleOrNull { it.definition.relationId == relationTypeId }
    }
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val model = ObjectMutationModelSource { _, _ ->
        ObjectMutationModel(MODEL, setOf(CalculatedAttributeRef(TYPE, "summary")), setOf(LINK))
    }
    private val rights = RecalculationRightsSource { _, _ ->
        RecalculationRights(ModelRecalculationRights(MODEL, mapOf(TYPE to setOf("summary"))), emptyMap())
    }
    private val guards = MemoryPolicySystem(null).rightsGuard()

    /** Jede Rechteänderung, die der Guard prüft, in der Reihenfolge der Prüfung. */
    val checked = mutableListOf<RightsChange>()

    /** Ist es gesetzt, wirft das Öffnen der Rechteprüfung des Läufers diese Ausnahme. */
    var runnerOpenFailure: RuntimeException? = null

    /** Der Guard des Testkits; die Objekte einer geprüften Änderung führt er als vorhanden. */
    private val guard = object : RightsChangeGuard by guards.guard {
        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            checked += change
            change.planned.objects.mapNotNull { it.after?.id }.forEach { guards.models.addObject(TENANT, it) }
            return guards.guard.check(tx, handle, change, actors)
        }
    }
    val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization, world.audit,
        catalog, emptyList(), { now },
        recalculation = RecalculationScheduler(
            stands, world.jobs, { now }, trackOpenInputs = true, commandRights = rights, relations = world.relations,
        ),
        ledger = world.ledger { now }, counters = world.counters, relations = world.relations,
        rightsMutation = ObjectMutationRights(stands, model, rights, guard),
        tenants = world.tenants,
        standCauses = MemoryStandCauseStore(),
    )
    private val runnerGuard = object : RightsChangeGuard by guard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle =
            runnerOpenFailure?.let { throw it } ?: guard.open(tx, tenantId)
    }
    private val runner = RecalculationRunner(
        world.memoryUnitOfWork, world.tenants, world.jobs, world.objects, stands, component, { now }, world.counters,
        rights, relations = world.relations, guard = runnerGuard,
    )
    val identity: UUID = UUID(0, 1)
    val resource: UUID = UUID(0, 2)
    val context = SecurityContext(
        principalId = "operator", principalType = "USER", issuer = ISSUER, tenantId = TENANT.value, identityId = null,
        permissions = setOf("object.create", "object.read", "object.update", "relation.create", "attribute.write"),
        authenticatedAt = now, correlationId = UUID(0, 9).toString(),
    )

    init {
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, identity, IDENTITY, "", 1,
                mapOf("x_given_name" to TypedValue.Text("nachher"))))
            world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, resource, TYPE, "", 1,
                mapOf("name" to TypedValue.Text("vorher"))))
        }
        guards.models.addObject(TENANT, resource)
        guards.models.addActor(TENANT, ActorRecord(ISSUER, "operator", identityId = identity))
    }

    fun update() = ObjectUpdate(COMMAND, TYPE, resource, 1, mapOf("name" to TypedValue.Text("nachher")),
        addRelations = listOf(RelationAddition(LINK, identity)))

    fun createLinked() = ObjectCreation("create-with-relation", TYPE, mapOf("name" to TypedValue.Text("neu")),
        relations = listOf(RelationAddition(LINK, identity)))

    data class State(
        val revision: Long, val value: ObjectInstance?, val relation: RelationInstance?, val jobs: Set<UUID>,
        val outbox: Set<UUID>, val command: String?,
    )

    fun state(): State = State(
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) {
            world.counters.lock(it, TENANT, CounterKey.Rights, CounterMode.READ)
        },
        world.state.objects[Triple(TENANT, TYPE, resource)],
        world.state.relations.values.singleOrNull {
            it.relationTypeId == LINK && it.sourceId == resource && it.targetId == identity
        },
        world.state.jobs.values.map { it.jobId }.toSet(),
        world.events().toSet(),
        world.state.commands.values.singleOrNull { it.key.commandId == COMMAND }?.digest,
    )

    /** Ausgang jedes Audit-Ereignisses `OBJECT_UPDATE`. */
    fun outcomes() = world.state.audit.filter { it.action == "OBJECT_UPDATE" }.map { it.outcome }

    /** Offene Urheber [READ_AUTHOR] an der Kante [LINK] und [OTHER_AUTHOR] an der Kante [OTHER_LINK]. */
    fun addOpenEdgeCauses() = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
        world.relations.insert(tx, TENANT, RelationInstance(TENANT, UUID(0, 3), OTHER_LINK, resource, identity, 1), fixtureOperationCauses)
        for ((type, author) in listOf(LINK to READ_AUTHOR, OTHER_LINK to OTHER_AUTHOR)) {
            world.jobs.addOpenCause(tx, TENANT, OpenInputCause(
                TENANT, UUID.randomUUID(), resource, null, type, identity, resource, 1, null, causes(author), null,
            ))
        }
    }

    /**
     * Offener Urheber [READ_END_AUTHOR] an dem Attribut des Endobjekts, das die Berechnung liest, [OTHER_AUTHOR]
     * an demselben Attribut eines Objekts, das sie nicht liest, und [OTHER_END_AUTHOR] an einem Attribut des
     * Endobjekts, das sie nicht liest.
     */
    fun addOpenEndCauses() = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
        val inputs = listOf(
            Triple(identity, "x_given_name", READ_END_AUTHOR), Triple(UUID(0, 4), "x_given_name", OTHER_AUTHOR),
            Triple(identity, "x_family_name", OTHER_END_AUTHOR),
        )
        for ((objectId, attribute, author) in inputs) {
            world.jobs.addOpenCause(tx, TENANT, OpenInputCause(
                TENANT, UUID.randomUUID(), objectId, attribute, null, null, objectId, 2, null, causes(author), null,
            ))
        }
    }

    /** Bearbeitet alle fälligen Aufträge und nennt die Ergebnisse je Objekt. */
    fun calculateAll(): Map<UUID, List<JobOutcome>> =
        runner.claim(TENANT).orEmpty().groupBy({ it.objectId }) { runner.process(it) }

    fun calculate(): JobOutcome = runner.process(runner.claim(TENANT).orEmpty().single())

    /** Principals der Urheber der Ereignisse [eventIds]. */
    fun eventActors(eventIds: Set<UUID>): Set<String> = world.memoryUnitOfWork
        .execute(TransactionScope.Tenant(TENANT)) {
        world.outbox.unhandled(it, TENANT, 100).filter { event -> event.eventId in eventIds }
            .flatMap { event -> event.causes.actors.map(ActorRecord::principalId) }.toSet()
    }

    /** Wert von `summary` am Objekt [objectId] und ob ein Vermerk dazu besteht. */
    fun summary(objectId: UUID): Pair<Any?, Boolean> =
        world.state.objects[Triple(TENANT, TYPE, objectId)]?.properties?.get("summary") to
            world.state.blocks.any { it.key.objectId == objectId && it.key.attributeId == "summary" }

    private fun causes(author: String) =
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(ISSUER, author)))

    companion object {
        const val TYPE = "rechteprobe"
        const val IDENTITY = "identity"
        const val LINK = "rechteprobe_identitaet"
        const val OTHER_LINK = "rechteprobe_zweite"
        const val READ_AUTHOR = "author-read"
        const val READ_END_AUTHOR = "author-read-end"
        const val OTHER_AUTHOR = "author-unread"
        const val OTHER_END_AUTHOR = "author-unread-end"
        private const val COMMAND = "update-with-relation"
        private const val ISSUER = "https://idp.example"
        val TENANT = TenantId("rechte")
        private val MODEL = ModelStand("mutation-policy", "1", 1)
        private val SNAPSHOTS = listOf(
            SchemaSnapshot(TYPE, "", listOf(
                PropertyDefinition("name", DataType.TEXT),
                PropertyDefinition("summary", DataType.TEXT, calculated = true),
            ), listOf(RelationDefinition(LINK, IDENTITY, 0, 1), RelationDefinition(OTHER_LINK, IDENTITY, 0, 1))),
            SchemaSnapshot(IDENTITY, "", listOf(
                PropertyDefinition("x_given_name", DataType.TEXT), PropertyDefinition("x_family_name", DataType.TEXT),
            ), emptyList()),
        )
        private val CALCULATION = """
            {"formatVersion":"1","packageId":"relation-preview","version":"1","schemaRefs":["$TYPE","$IDENTITY"],
             "rules":[{"ruleId":"summary","typeId":"$TYPE","effect":{
               "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
               "value":{"op":"attr","source":"resource","name":"x_given_name","path":["$LINK"]}
             }}]}
        """.trimIndent()
    }
}
