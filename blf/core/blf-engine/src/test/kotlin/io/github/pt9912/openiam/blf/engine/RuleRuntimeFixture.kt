package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.ProposedChange
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals

internal abstract class RuleRuntimeFixture : ObjectValidationFixture(probe = ValidationData()) {
    protected val data = checkNotNull(probe)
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
    protected var former: RuleStandContent? = null
    private val permissions = PermissionAuthorization(state)

    private val rights = object : AuthorizationStep by permissions {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
            if (suspended) throw BlfException(ErrorCode.TENANT_SUSPENDED)
            if (offline) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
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

        override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
            former?.takeIf { it.stand.packageId == packageId && it.stand.version == version }
                ?: catalog.standContent(tx, tenantId, packageId, version)
    }

    protected val runtime by lazy {
        val work = InMemoryUnitOfWork(state)
        val audit = InMemoryAudit(state)
        val rules = RuleStands(source, ProcessDeclarations(emptyList()), limits)
        val clock = Clock { Instant.EPOCH }
        val selection = AttributeSelection(work, runtimeObjects, source, rights, audit, SharedCounter, clock, { ready })
        val dependencies = DependencyAnalysis(work, rights, rules, audit, SharedCounter, clock, { ready })
        RuleRuntime(work, source, rules, runtimeObjects, runtimeRelations, rights, audit, SharedCounter, clock,
            { ready }, dependencies, selection, restricted = restricted, evaluation = data.source,
            forms = QueryForms { _, attribute, mode, text ->
                event += attribute.attributeId
                assertEquals(clear, text)
                if (mode == Pseudonymization.TOKENIZED) emptySet() else setOf(replacement)
            })
    }

    init {
        data.forms[old.form] = listOf(EqualityForm("k", old.form))
        data.forms[replacement.form] = listOf(EqualityForm("k", replacement.form))
    }

    protected fun rule(id: String, effect: String, condition: String? = null, type: String = "article"): String {
        val whenPart = condition?.let { """"when":$it,""" }.orEmpty()
        return """{"ruleId":"$id","typeId":"$type",${whenPart}"effect":$effect}"""
    }

    protected fun install(vararg rules: String, id: String = "pack", version: String = "1") {
        stub.activate(tenant, """{"formatVersion":"1","packageId":"$id","version":"$version",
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
