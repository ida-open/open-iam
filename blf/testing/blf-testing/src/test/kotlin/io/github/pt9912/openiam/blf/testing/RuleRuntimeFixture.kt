package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.ProposedChange
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.engine.AttributeSelection
import io.github.pt9912.openiam.blf.engine.DependencyAnalysis
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.QueryForms
import io.github.pt9912.openiam.blf.engine.RuleRuntime
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows

internal abstract class RuleRuntimeFixture {
    protected val tenant = TenantId("validation")
    private val world = EngineWorld(tenant)
    protected val state = world.state
    protected val context = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("object.create", "object.read"),
        authenticatedAt = Instant.EPOCH, correlationId = UUID(0, 77).toString(),
    )
    private val catalog = PackageCatalog(listOf(
        SchemaSnapshot("article", "", listOf(
            PropertyDefinition("blank", DataType.BOOLEAN), PropertyDefinition("code", DataType.TEXT, unique = true),
            PropertyDefinition("score", DataType.INTEGER),
            PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
            PropertyDefinition("token", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
        ), listOf(
            RelationDefinition("peer", "article", 0, 1), RelationDefinition("department", "unit", 0, 1),
            RelationDefinition("readers", "article", 0, 2),
        )),
        SchemaSnapshot("unit", "", listOf(PropertyDefinition("blank", DataType.BOOLEAN)), emptyList()),
    ))
    protected val dormant = mutableSetOf<RelationRef>()
    private val restricted = RestrictedRelationSource { _, _, asked -> asked.map { it in dormant } }
    protected val reads = mutableListOf<Pair<UUID, String>>()
    protected var views = 0
    private val data = MemoryPolicyData(null, MemoryDeterminations())
    private val observed = object : PolicyDataSource by data {
        override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView {
            views++
            val view = data.view(tx, scope, restricted)
            return object : PolicyReadView by view {
                override fun valueEqualityForms(
                    typeId: String, objectId: UUID, attributeId: String, form: String,
                ): List<EqualityForm>? {
                    reads += objectId to form
                    return view.valueEqualityForms(typeId, objectId, attributeId, form)
                }
            }
        }
    }

    protected val clear = TypedValue.Text("neu")
    protected val old = PseudonymizedValue("D1.k." + "A".repeat(43))
    protected val replacement = PseudonymizedValue("D1.k." + "B".repeat(42) + "A")
    protected val first = seed("article", 1, "blank" to yes(), "secret" to old, "code" to clear)
    protected val peer = seed("article", 2, "blank" to no(), "secret" to replacement, "code" to TypedValue.Text("x"))
    protected val allowed = context.copy(permissions = context.permissions + setOf("attribute.read", "pseudonym.query"))
    protected val input = ValidationRequest(tenant, context.correlationId, "article", first.id, null,
        emptyMap(), emptyList(), emptyList())
    protected val query = EvaluationRequest(tenant, context.correlationId,
        "pack", null, null, null, "article", first.id)
    protected val flag = attr("blank")
    protected val bad = call("eq", call("div", integer(1), integer(0)), integer(1))
    protected val deny = """{"kind":"REJECT","code":"Denied"}"""
    protected val decide = """{"kind":"DECIDE","decision":"YES","explanation":"ok"}"""
    protected val notify = """{"kind":"REQUEST_ACTION","action":"SEND"}"""
    protected val event = mutableListOf<String>()
    protected var failure: (Question) -> PolicyDecision? = { null }
    protected var suspended = false
    protected var offline = false
    protected var ready = true
    protected var limits = EngineLimits()
    protected var extra = emptyList<PropertyDefinition>()
    protected var requiredCode = false
    private val permissions = world.authorization

    /** Die Transaktion des Lesewegs und die Sperren von [runtime] in ihrer Folge; eine Objektzeile allein gesperrt. */
    protected val locks = mutableListOf<String>()

    private val rights = object : AuthorizationStep by permissions {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
            if (suspended) throw BlfException(ErrorCode.TENANT_SUSPENDED)
            if (offline) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            locks += "Mandant $lock"
            return permissions.resolve(tx, context, lock)
        }

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>) =
            questions.map { failure(it) ?: permissions.authorize(tx, caller, listOf(it)).single() }
    }

    private val source = object : CatalogView by catalog {
        override fun snapshot(typeId: String): SchemaSnapshot? {
            val snapshot = catalog.snapshot(typeId) ?: return null
            return if (typeId != "article") snapshot else snapshot.copy(
                propertyDefinitions = snapshot.propertyDefinitions.map {
                    if (it.attributeId == "code") it.copy(required = requiredCode) else it
                } + extra,
            )
        }
    }

    protected val runtime by lazy {
        val work = world.memoryUnitOfWork
        val audit = world.audit
        val counters = object : CounterStore by world.counters {
            override fun lock(
                tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
            ): Long {
                locks += "$counter $mode"
                return world.counters.lock(tx, tenantId, counter, mode, expected)
            }
        }
        val reading = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                locks += "Lesestand"
                return world.memoryUnitOfWork.execute(scope, work)
            }
        }
        val objects = object : ObjectStore by world.objects {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ): ObjectInstance? {
                if (forUpdate) locks += "Objektzeile"
                return world.objects.find(tx, tenantId, typeId, objectId, forUpdate)
            }
        }
        val rules = RuleStands(source, ProcessDeclarations(emptyList()), limits)
        val clock = Clock { Instant.EPOCH }
        val selection = AttributeSelection(work, world.objects, source, rights, audit, counters, clock, { ready })
        val dependencies = DependencyAnalysis(work, rights, rules, audit, counters, clock, { ready })
        RuleRuntime(work, source, rules, objects, world.relations, rights, audit, counters, clock,
            { ready }, dependencies, selection, reading, restricted = restricted, evaluation = observed,
            forms = QueryForms { _, attribute, mode, text ->
                event += attribute.attributeId
                assertEquals(clear, text)
                if (mode == Pseudonymization.TOKENIZED) emptySet() else setOf(replacement)
            })
    }

    protected fun seed(type: String, id: Long, vararg values: Pair<String, ObjectValue>): ObjectInstance {
        val instance = ObjectInstance(tenant, UUID(0, id), type, "", 1, mapOf(*values))
        val forms = values.mapNotNull { (name, value) ->
            (value as? PseudonymizedValue)?.let { name to listOf(EqualityForm("k", it.form)) }
        }.toMap()
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            world.objects.insertFixture(tx, tenant, instance, forms)
        }
        return instance
    }

    protected fun link(type: String, source: ObjectInstance, target: ObjectInstance, id: Long) {
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            world.relations.insert(tx, tenant, RelationInstance(tenant, UUID(1, id), type, source.id, target.id, 1),
                fixtureOperationCauses)
        }
    }

    protected fun remains() = state.snapshot().copy(audit = emptyList()) to state.history

    protected fun yes() = TypedValue.Bool(true)
    protected fun no() = TypedValue.Bool(false)

    protected fun attr(name: String, vararg path: String) =
        """{"op":"attr","source":"resource","name":"$name"${
            if (path.isEmpty()) "" else ""","path":[${path.joinToString { "\"$it\"" }}]"""
        }}"""

    protected fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    protected fun integer(value: Int) = """{"op":"literal","type":"INTEGER","value":"$value"}"""

    protected fun denied(packageId: String, ruleId: String, version: String = "1") =
        RuleRejection(packageId, version, ruleId, "Denied")

    /** Der Aufruf endet mit [code] und hinterlässt allein [events] Auditereignisse. */
    protected fun failed(code: ErrorCode, events: Int = 0, work: () -> Unit): BlfException {
        val before = remains()
        val audited = state.audit.size
        val failure = assertThrows<BlfException> { work() }
        assertEquals(code, failure.code)
        assertEquals(before, remains())
        assertEquals(audited + events, state.audit.size)
        return failure
    }

    protected fun rule(id: String, effect: String, condition: String? = null, type: String = "article"): String {
        val whenPart = condition?.let { """"when":$it,""" }.orEmpty()
        return """{"ruleId":"$id","typeId":"$type",${whenPart}"effect":$effect}"""
    }

    protected fun install(vararg rules: String, id: String = "pack", version: String = "1") {
        catalog.activate(tenant, """{"formatVersion":"1","packageId":"$id","version":"$version",
            "schemaRefs":["article","unit"],"rules":[${rules.joinToString()}]}""")
    }

    protected fun simulate(vararg properties: Pair<String, ObjectValue?>) =
        query.copy(simulate = true, change = ProposedChange(mapOf(*properties), emptyList(), emptyList()))

    protected fun checkBoth(code: ErrorCode, actor: SecurityContext = allowed,
        validation: ValidationRequest = input, evaluation: EvaluationRequest = query) {
        failed(code) { runtime.validate(actor, validation) }
        failed(code) { runtime.evaluate(actor, evaluation) }
    }
}
