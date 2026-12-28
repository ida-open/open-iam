package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.engine.AttributeSelection
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Vertragsaufbau nur für die Gleichheitsauswahl. Andere Operationen des Portvertrags haben hier keinen Treiber. */
internal class AttributeContractTest : RuntimeFixture {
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
    private val unitOfWork = MemoryUnitOfWork(MemoryDatabase())
    private val stored = mutableListOf<ObjectInstance>()
    private val rights = object : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) = Caller(
            TenantId(checkNotNull(context.tenantId)),
            Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )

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

    private val records = object : ObjectStore by MemoryObjectStore(null) {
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
    ) = stored.filter {
        it.tenantId == tenant && it.typeId == typeId && accepts(it) && (after == null || it.id.toString() > after.toString())
    }.sortedBy { it.id.toString() }.take(limit).map { ObjectEntry(it.id, it.version) }

    private val selection = AttributeSelection(
        unitOfWork, records, CatalogView { model }, rights, object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
                error("Auswahl eines Klartextattributs")
        }, MemoryCounterStore(null), Clock { Instant.EPOCH }, { true },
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
    override fun writes(tenantId: TenantId) = stored.size.toLong()

    override fun seedObject(tenantId: TenantId, id: UUID, version: Long, properties: Map<String, TypedValue>) {
        stored += ObjectInstance(tenantId, id, type, model.version, version, properties)
    }

    override fun installPackage(tenantId: TenantId, pack: RuntimePackageSeed) = Unit

    override fun principal(
        tenantId: TenantId, principalId: String, readable: Set<UUID>, mayCreate: Boolean, mayReadSchema: Boolean,
        mayReadType: Boolean,
    ): SecurityContext {
        val permissions = readable.map { it.toString() }.toSet()
        return SecurityContext(
            principalId = principalId, principalType = "USER", issuer = "https://idp.example", tenantId = tenantId.value,
            identityId = null, permissions = if (mayReadType) permissions + "type" else permissions,
            authenticatedAt = Instant.EPOCH, correlationId = UUID.randomUUID().toString(),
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
