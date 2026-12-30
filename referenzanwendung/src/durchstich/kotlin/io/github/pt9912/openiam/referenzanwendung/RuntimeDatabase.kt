package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProposedChange
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows

internal class RuntimeDatabase(val test: ProtectedValuesFixture) : AutoCloseable {
    private val signing = Freigabe()
    val tenant = test.tenant
    val caller = test.caller
    private val type = ProtectedValuesFixture.TYPE
    val link = ProtectedValuesFixture.LINK
    var hide: (PolicyRequest) -> Boolean = { false }
    val effects = mutableListOf<ProcessExecutionRef>()
    private val process = object : ProcessExecution {
        override fun wake(execution: ProcessExecutionRef) { effects += execution }
        override fun cancel(execution: ProcessExecutionRef) { effects += execution }
    }
    private val policy = object : PolicyPort by GrantPolicy(Basiskomposition.GRANTS) {
        override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>) =
            requests.map { decide(view, it) }

        override fun decide(view: PolicyReadView, request: PolicyRequest) =
            PolicyDecision(when {
                !hide(request) -> PolicyDecision.Outcome.ALLOW
                request.action == "attribute.read" -> PolicyDecision.Outcome.HIDE
                else -> PolicyDecision.Outcome.DENY
            })
    }
    val app = test.replica(test.keys, policy = policy, execution = process)
    val runtime = app.runtime
    val reject = """{"kind":"REJECT","code":"Refused"}"""
    val decide = """{"kind":"DECIDE","decision":"YES","explanation":"ok"}"""
    val follow = """{"kind":"REQUEST_ACTION","action":"SEND"}"""

    init {
        app.allowlistPort.apply(test.scope, signing.eintraege)
    }

    override fun close() = app.close()

    fun create(vararg values: Pair<String, ObjectValue>) = app.commands.create(caller,
        test.creation().run { copy(properties = properties + values) }).objectId

    fun connect(source: UUID, target: UUID) =
        app.commands.createRelation(caller, RelationCreation("pair-$source", link, source, target)).relationId

    fun validation(id: UUID?, values: Map<String, ObjectValue?> = emptyMap()) =
        ValidationRequest(tenant, UUID.randomUUID().toString(), type, id, null, values, emptyList(), emptyList())

    fun query(id: UUID) = EvaluationRequest(tenant, UUID.randomUUID().toString(), "pack", null, null, null, type, id)

    fun simulation(input: ValidationRequest) = query(checkNotNull(input.objectId)).copy(simulate = true,
        change = ProposedChange(input.properties, input.addRelations, input.removeRelations))

    fun attr(name: String, path: Boolean = false): String {
        val suffix = if (path) ""","path":["$link"]""" else ""
        return """{"op":"attr","source":"resource","name":"$name"$suffix}"""
    }

    fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    fun rule(id: String, effect: String, condition: String? = null): String {
        val guard = condition?.let { """"when":$it,""" }.orEmpty()
        return """{"ruleId":"$id","typeId":"$type",${guard}"effect":$effect}"""
    }

    fun install(vararg rules: String, version: String = "1", id: String = "pack", active: Boolean = true) =
        """{"formatVersion":"1","packageId":"$id","version":"$version","schemaRefs":["$type"],
            "rules":[${rules.joinToString()}]}""".toByteArray().let { bytes ->
            val stand = app.rules.submit(caller, bytes, signing.nachweis(tenant, bytes)).stand
            if (active) app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
            stand
        }

    fun audit() = app.unitOfWork.execute(test.scope) { tx ->
        app.auditChain.records(tx, test.scope, null, 1_000).map { it.event.draft }
    }

    fun fails(code: ErrorCode, run: () -> Any?) {
        assertEquals(code, test.code(call = run))
    }

    fun denied(run: () -> Any?) {
        val failure = assertThrows<BlfException> { run() }
        assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
        assertEquals(BlfException(ErrorCode.ACCESS_DENIED).message, failure.message)
    }
}
