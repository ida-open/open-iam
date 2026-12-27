package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.random.Random

internal abstract class RecalculationFixture {
    protected val a = TenantId("a")
    protected val b = TenantId("b")
    protected val state = InMemoryState().apply { tenants += a; tenants += b }
    protected val tenantStates = mutableMapOf(a to TenantState.ACTIVE, b to TenantState.ACTIVE)
    protected val unitOfWork = InMemoryUnitOfWork(state)
    protected val objects = InMemoryObjects(state)

    /** Ist es gesetzt, wirft `find` des Objektspeichers des Läufers diese Ausnahme. */
    protected var objectFindFailure: RuntimeException? = null
    private val runnerObjects = object : ObjectStore by objects {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            objectFindFailure?.let { throw it } ?: objects.find(tx, tenantId, typeId, objectId, forUpdate)
    }
    protected val audit = InMemoryAudit(state)
    protected val catalog = StubCatalog(
        listOf(
            SchemaSnapshot(
                "identity",
                listOf(
                    AttributeDeclaration("given_name", AttributeType.TEXT, required = true),
                    AttributeDeclaration("family_name", AttributeType.TEXT, required = true),
                    AttributeDeclaration("email", AttributeType.TEXT, required = false),
                    AttributeDeclaration("display_name", AttributeType.TEXT, required = false, calculated = true),
                    AttributeDeclaration("search_name", AttributeType.TEXT, required = false, calculated = true),
                ).associateBy { it.attributeId },
            ),
            NUMBERS,
        ),
    )
    protected var now = Instant.parse("2026-12-01T10:00:00Z")
    protected val clock = io.github.pt9912.openiam.blf.api.Clock { now }
    protected val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    protected val jobs = InMemoryJobs(state)
    protected val noRights = RecalculationRightsSource { tx, tenant ->
        requireOwnTenant(tx, tenant)
        RecalculationRights(null, emptyMap())
    }
    protected val scheduler = RecalculationScheduler(stands, jobs, clock)
    protected val component = component(ObjectComponent.TRANSACTION_MAX_ATTEMPTS)

    protected fun component(maxAttempts: Int) = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state), audit, catalog,
        emptyList(), clock, recalculation = scheduler, maxAttempts = maxAttempts,
        ledger = InMemoryLedger(state), counters = SharedCounter, standCauses = InMemoryStandCauses(state),
    )

    protected fun runner(
        maxAttempts: Int = RecalculationRunner.MAX_RECALC_ATTEMPTS,
        rights: RecalculationRightsSource = noRights,
        counter: CounterStore = SharedCounter,
        ruleStands: RuleStands = stands,
        relations: RelationStore? = null,
        claimSize: Int = RecalculationRunner.RECALCULATION_CLAIM_SIZE,
        transactionAttempts: Int = ObjectComponent.TRANSACTION_MAX_ATTEMPTS,
        jobStore: RecalculationStore = jobs,
        beforeFind: (TenantId) -> Unit = {},
    ) = RecalculationRunner(
        unitOfWork, InMemoryTenants(tenantStates, beforeFind), jobStore, runnerObjects, ruleStands, component, clock, counter,
        rights, relations = relations,
        leaseDuration = Duration.ofSeconds(30), maxAttempts = maxAttempts, random = Random(7), claimSize = claimSize,
        transactionAttempts = transactionAttempts,
    )

    protected fun runnerWithDefaults(
        jobStore: RecalculationStore = jobs,
        random: Random = Random(7),
    ) = RecalculationRunner(
        unitOfWork, InMemoryTenants(tenantStates), jobStore, objects, stands, component, clock, SharedCounter, noRights,
        random = random,
    )

    protected val anzeige = """
        {"formatVersion": "1", "packageId": "anzeige", "version": "1.0.0", "schemaRefs": ["identity"],
         "rules": [{"ruleId": "display_name", "typeId": "identity",
           "effect": {"kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "display_name",
             "value": {"op": "concat", "args": [{"op": "attr", "source": "resource", "name": "given_name"},
               {"op": "literal", "type": "TEXT", "value": " "}, {"op": "attr", "source": "resource", "name": "family_name"}]}}}]}
    """.trimIndent()

    protected fun managerStand(limits: EngineLimits = EngineLimits(), observer: ObservabilityPort? = null): RuleStands {
        val snapshot = checkNotNull(catalog.snapshot("identity")).copy(
            relationDefinitions = listOf(RelationDefinition("manager", "identity", 0, 1)),
        )
        val withPaths = StubCatalog(listOf(snapshot)).apply {
            activate(a, """
                {"formatVersion":"1","packageId":"pfad","version":"1","schemaRefs":["identity"],"rules":[
                  {"ruleId":"managername","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                    "attributeId":"display_name","value":{"op":"attr","source":"resource","name":"given_name",
                      "path":["manager"]}}}
                ]}
            """.trimIndent())
        }
        return RuleStands(withPaths, ProcessDeclarations(emptyList()), limits, observer)
    }

    protected fun context(tenant: TenantId) = SecurityContext(
        principalId = "p1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value, identityId = null,
        permissions = setOf("object.create", "object.update", "object.read"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )

    protected fun names(given: String, family: String) =
        mapOf("given_name" to TypedValue.Text(given), "family_name" to TypedValue.Text(family))

    protected fun create(tenant: TenantId = a, commandId: String = "c-1"): ObjectWriteResult =
        component.create(context(tenant), ObjectCreation(commandId, "identity", names("Ada", "Lovelace")))

    protected fun stored(id: ObjectWriteResult, tenant: TenantId = a) = state.objects.getValue(Triple(tenant, "identity", id.objectId))

    protected fun jobsOf(tenant: TenantId) = state.jobs.values.filter { it.tenantId == tenant }
}

/** Typ mit Zahlen und dem berechneten Attribut `total` vom Typ `DECIMAL`; `amount` setzt kein Befehl. */
internal val NUMBERS = SchemaSnapshot("zaehler", "", listOf(
    PropertyDefinition("rank", DataType.INTEGER),
    PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(20, 2)),
    PropertyDefinition("total", DataType.DECIMAL, decimal = DecimalDefinition(30, 2), calculated = true),
), emptyList())
