package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ModelRecalculationRights
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleGraphCalculationPreview
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.ModelRightsChangeGuard
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import java.lang.reflect.Proxy
import java.time.Instant
import java.util.UUID

/**
 * Objektport und Läufer der Neuberechnung mit ausgeliefertem Wächter, ausgelieferter Vorschau und ausgeliefertem
 * Autorisierungsschritt über einem Modell. Die Stufe der Akte ist der größte Wert ihrer Teile; das Modell gibt ab
 * Stufe 2 Leserecht. Der Handelnde hält es vor und nach jeder Änderung. [failing] nennt je Lesung an einer
 * [Place], womit sie scheitert.
 */
internal class RightsReadFailureWorld {
    enum class Place { GUARD, PREVIEW, DECISION }

    /** Womit die Lesung an der Stelle scheitert; `null` liest. */
    var failing: (Place) -> TransactionFailed? = { null }

    /** Jede Lesung an einer Stelle, auch die gescheiterte. */
    val reads = mutableListOf<Place>()
    val now: Instant = Instant.parse("2099-01-01T00:00:00Z")
    private val world = EngineWorld(TENANT)
    private val catalog = PackageCatalog(TYPES).apply { activate(TENANT, CALCULATION) }
    private val models = object : CatalogView by catalog {
        override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent = MODEL
    }
    private val policy = TenantModelPolicy({ models }, catalog::snapshot, { _, _, _ -> null }, TYPES)
    private val memory = MemoryPolicyData(null, MemoryDeterminations())
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val rights = RecalculationRightsSource { _, _ ->
        RecalculationRights(ModelRecalculationRights(STAND, mapOf("akte" to setOf("stufe"))), emptyMap())
    }
    private val guard = ModelRightsChangeGuard(
        policy, { tx, scope, restricted -> memory.view(tx, scope, restricted) }, persons(),
        RuleGraphCalculationPreview(stands, catalog, world.objects, world.relations, world.jobs, data(Place.PREVIEW),
            { _, _, refs -> refs.map { false } }),
        roles(), port<PlannedRelationSource>("planned") { emptyList<Any>() }, { _, _, refs -> refs.map { false } },
        lockAssignments = { _, _ -> },
    )
    private val deciding = object : PolicyPort by policy {
        override fun decide(view: PolicyReadView, request: PolicyRequest) = policy.decideForAuthorization(view, request)
    }
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox),
        DefaultAuthorizationStep(world.tenants, deciding, data(Place.DECISION), { now }), world.audit, catalog,
        emptyList(), { now },
        recalculation = RecalculationScheduler(
            stands, world.jobs, { now }, trackOpenInputs = true, commandRights = rights, relations = world.relations,
        ),
        ledger = world.ledger { now }, counters = world.counters, relations = world.relations,
        rightsMutation = ObjectMutationRights(stands, { _, _ ->
            ObjectMutationModel(STAND, setOf(CalculatedAttributeRef("akte", "stufe")), setOf("akte_teil"))
        }, rights, guard),
        tenants = world.tenants, standCauses = world.standCauses,
    )
    private val runner = RecalculationRunner(
        world.memoryUnitOfWork, world.tenants, world.jobs, world.objects, stands, component, { now }, world.counters,
        rights, relations = world.relations, guard = guard,
    )
    private val context = SecurityContext(
        principalId = PERSON.principalId, principalType = "USER", issuer = PERSON.issuer, tenantId = TENANT.value,
        identityId = null, permissions = emptySet(), authenticatedAt = now, correlationId = UUID(0, 9).toString(),
    )

    init {
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            insert(tx, PERSON_ID, "identity", emptyMap())
            insert(tx, FILE, "akte", mapOf("stufe" to TypedValue.Integer(2)))
            for ((part, value) in listOf(FIRST to 1L, SECOND to 2L)) {
                insert(tx, part, "teil", mapOf("wert" to TypedValue.Integer(value)))
                world.relations.insert(tx, TENANT, RelationInstance(TENANT, UUID(1, value), "akte_teil", FILE, part, 1),
                    CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(PERSON)))
            }
        }
    }

    private fun insert(tx: Transaction, id: UUID, type: String, values: Map<String, TypedValue>) =
        world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, id, type, "", 1, values))

    /** Der Befehl setzt den Wert des zweiten Teils auf 5; die Stufe der Akte folgt mit der Neuberechnung. */
    fun update(): Long =
        component.update(
            context, ObjectUpdate("aendern", "teil", SECOND, 1, mapOf("wert" to TypedValue.Integer(5))),
        ).version

    /** Übernimmt den einen fälligen Auftrag und bearbeitet ihn. */
    fun calculate(): JobOutcome = runner.process(runner.claim(TENANT).orEmpty().single())

    /** Rechteprüfung eines Befehls ohne geplante Änderung, im Rahmen des Aufrufers allein über den Wächter. */
    fun check(): RightsCheck = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
        guard.check(tx, guard.open(tx, TENANT), RightsChange(
            now, RightsCheckContext.COMMAND, false, PlannedChange(emptyList(), emptyList()), emptyList(), emptyList(),
            emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null,
        ), listOf(PERSON))
    }

    fun snapshot() = world.state.snapshot()

    fun part(): ObjectInstance = world.state.objects.getValue(Triple(TENANT, "teil", SECOND))

    fun file(): ObjectInstance = world.state.objects.getValue(Triple(TENANT, "akte", FILE))

    fun job(): RecalculationJob = world.state.jobs.values.single()

    /** Aktion und Ausgang jedes Audit-Ereignisses. */
    fun audit(): List<Pair<String, String>> = world.state.audit.map { it.action to it.outcome }

    private fun read(place: Place) {
        reads += place
        failing(place)?.let { throw it }
    }

    /** Lesesicht, deren Suche nach einem Teil eine Lesung an [place] ist. */
    private fun data(place: Place) = PolicyDataSource { tx, scope, restricted ->
        val view = memory.view(tx, scope, restricted)
        object : PolicyReadView by view {
            override fun find(typeId: String, objectId: UUID): ObjectInstance? {
                if (typeId == "teil") read(place)
                return view.find(typeId, objectId)
            }
        }
    }

    /** Jede Identität hält die Berechtigung der Erlaubnis. */
    private fun roles() = port<EffectiveRoleSource>("unended") {
        read(Place.GUARD)
        listOf(RoleAssignmentCandidate.Assignment("zuweisung", "rolle", setOf("akte.lesen"), Instant.EPOCH, null))
    }

    private fun persons() = port<PrincipalIdentity>("identitiesOfActors") { arguments ->
        val own = mapOf(PERSON_ID to setOf(PERSON_ID))
        (arguments[2] as List<*>).map { ActorIdentities(own, own) }
    }

    private inline fun <reified T> port(
        method: String, crossinline answer: (Array<Any?>) -> Any,
    ) = Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, called, arguments ->
        check(called.name.substringBefore('-') == method) { "${called.name} ist nicht Teil der Prüfung" }
        answer(arguments)
    } as T

    companion object {
        private val TENANT = TenantId("akten")
        private val FILE = UUID(0, 1)
        private val FIRST = UUID(0, 2)
        private val SECOND = UUID(0, 3)
        private val PERSON_ID = UUID(0, 4)
        private val PERSON = ActorRecord("https://idp.example", "person", identityId = PERSON_ID, personId = PERSON_ID)
        private val STAND = ModelStand("modell", "1", 1)
        private val TYPES = listOf(
            SchemaSnapshot("akte", "", listOf(PropertyDefinition("stufe", DataType.INTEGER, calculated = true)),
                listOf(RelationDefinition("akte_teil", "teil", 0, null))),
            SchemaSnapshot("teil", "", listOf(PropertyDefinition("wert", DataType.INTEGER)), emptyList()),
            SchemaSnapshot("identity", "", emptyList(), emptyList()),
        )
        private val CALCULATION = """
            {"formatVersion":"1","packageId":"stufe","version":"1","schemaRefs":["akte","teil"],"rules":[
              {"ruleId":"stufe","typeId":"akte","effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"stufe",
                "value":{"op":"max","args":[{"op":"attr","source":"resource","name":"wert","path":["akte_teil"]}]}}}]}
        """.trimIndent()

        /** `object.read` an der Akte ab Stufe 2 mit `akte.lesen`, am Teil Lesen und Ändern ohne Bedingung. */
        private val MODEL: RuleStandContent = CanonicalJson.write(JsonReader.read("""
            {"formatVersion":"1","packageId":"modell","version":"1","policyModel":{"testCases":[],
             "protectedAttributes":[],"rules":[{"ruleId":"lesen","effect":"ALLOWANCE","permission":"akte.lesen",
               "actions":["object.read"],"resource":{"typeId":"akte"},"condition":{"op":"ge","args":[
                 {"op":"attr","source":"resource","name":"stufe"},{"op":"literal","type":"INTEGER","value":"2"}]}},
               {"ruleId":"teil","effect":"ALLOWANCE","actions":["object.read","object.update"],
                "resource":{"typeId":"teil"}}]}}
        """.trimIndent()) as Map<*, *>)
            .let { RuleStandContent(RuleStand("modell", "1", "sha256:" + Sha256.hex(it), 1), it) }
    }
}
