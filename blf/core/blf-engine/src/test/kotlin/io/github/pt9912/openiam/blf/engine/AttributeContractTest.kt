package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.testing.RuntimeFixture
import io.github.pt9912.openiam.blf.testing.RuntimePackageSeed
import io.github.pt9912.openiam.blf.testing.RuntimeScenarios
import io.github.pt9912.openiam.blf.testing.RuntimeSubject
import io.github.pt9912.openiam.blf.testing.RuntimeWorld
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Vertragsaufbau nur für die Gleichheitsauswahl. Andere Operationen des Portvertrags haben hier keinen Treiber. */
internal class AttributeContractTest : RecalculationFixture(), RuntimeFixture {
    private val type = RuntimeWorld.TYPE
    private val model = SchemaSnapshot(
        type, "1",
        listOf(
            PropertyDefinition(RuntimeWorld.REF, DataType.TEXT, indexed = true),
            PropertyDefinition(RuntimeWorld.KEY, DataType.TEXT, indexed = true, unique = true),
            PropertyDefinition(RuntimeWorld.FLAG, DataType.BOOLEAN),
            PropertyDefinition(RuntimeWorld.NOTE, DataType.TEXT),
        ),
        emptyList(),
    )
    private val base = PermissionAuthorization(state)
    private val rights = object : AuthorizationStep by base {
        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
            for (question in questions) {
                val resource = question.resource
                val hasType = "type" in caller.call.permissions
                val allowed = when (resource.kind) {
                    ResourceKind.OBJECT -> resource.objectId.toString() in caller.call.permissions
                    ResourceKind.ANY_OF_TYPE -> hasType
                    else -> false
                }
                if (!allowed) throw BlfException(ErrorCode.ACCESS_DENIED)
            }
            return questions.map { PolicyDecision(PolicyDecision.Outcome.ALLOW) }
        }
    }

    private val records = object : ObjectStore by objects {
        override fun page(
            tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int,
        ) = entries(tenantId, typeId, after, limit) { true }

        override fun pageByValue(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, match: ValueMatch,
            values: List<ObjectValue>, after: UUID?, limit: Int,
        ): List<ObjectEntry> {
            check(match == ValueMatch.COLUMN)
            return entries(tenantId, typeId, after, limit) { it.properties[attributeId] in values }
        }
    }

    private fun entries(
        tenant: TenantId, typeId: String, after: UUID?, limit: Int, accepts: (ObjectInstance) -> Boolean,
    ) = state.objects.values.filter {
        it.tenantId == tenant && it.typeId == typeId && accepts(it) && (after == null || it.id.toString() > after.toString())
    }.sortedBy { it.id.toString() }.take(limit).map { ObjectEntry(it.id, it.version) }

    private val selection = AttributeSelection(
        unitOfWork, records, CatalogView { model }, rights, audit, SharedCounter, clock, { true },
        correlationIds = CorrelationIdForm("128"),
    )

    private val runtime = object : BusinessLogicRuntime {
        override fun findByAttribute(context: SecurityContext, query: AttributeQuery) =
            selection.findByAttribute(context, query)

        override fun evaluate(context: SecurityContext, request: EvaluationRequest): Nothing =
            error("andere Operation")

        override fun analyzeDependencies(context: SecurityContext, request: DependencyRequest): Nothing =
            error("andere Operation")

        override fun validate(context: SecurityContext, request: ValidationRequest): Nothing =
            error("andere Operation")
    }

    override fun setReady(ready: Boolean) = check(ready)
    override fun schemaVersion() = model.version
    override fun writes(tenantId: TenantId) = state.writes.size.toLong()

    override fun seedObject(tenantId: TenantId, id: UUID, version: Long, properties: Map<String, TypedValue>) {
        state.tenants += tenantId
        state.objects[Triple(tenantId, type, id)] = ObjectInstance(tenantId, id, type, model.version, version, properties)
    }

    override fun installPackage(tenantId: TenantId, pack: RuntimePackageSeed) = Unit

    override fun principal(
        tenantId: TenantId, principalId: String, readable: Set<UUID>, mayCreate: Boolean, mayReadSchema: Boolean,
        mayReadType: Boolean,
    ): SecurityContext {
        val permissions = readable.map { it.toString() }.toSet()
        return context(tenantId).copy(
            principalId = principalId, permissions = if (mayReadType) permissions + "type" else permissions,
        )
    }

    /** @spec SPEC-238 Nr. 3 c) Vertragsfälle BLR-SC-11 und BLR-SC-12 mit echten Seiten und Prüfungen */
    @Test
    fun `die Auswahl erfuellt die zwei Lesevertraege des Testkits`() {
        val report = RuntimeScenarios.runSelection("attribute-selection") {
            val sample = AttributeContractTest()
            RuntimeSubject(sample.runtime, sample)
        }
        assertEquals(listOf("BLR-SC-11", "BLR-SC-12"), report.cases.map { it.fixtureId })
        report.assertPassed()
    }
}
