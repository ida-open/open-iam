package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Neuberechnung über den Pfad `peers`, von dessen zwei Relationen eine auf ein fehlendes oder fremdes Objekt zeigt. */
internal class RecalculationMissingEndTest : RecalculationFixture() {
    private val snapshot = checkNotNull(catalog.snapshot("identity")).copy(
        relationDefinitions = listOf(RelationDefinition("peers", "identity", 0, null)),
    )
    private val paths = StubCatalog(listOf(snapshot)).apply {
        activate(a, """{"formatVersion":"1","packageId":"pfad","version":"1","schemaRefs":["identity"],"rules":[
            {"ruleId":"zahl","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"display_name","value":{"op":"if","args":[{"op":"exists","args":[
                {"op":"attr","source":"resource","name":"given_name","path":["peers"]}]},
                {"op":"literal","type":"TEXT","value":"mit"},{"op":"literal","type":"TEXT","value":"ohne"}]}}}]}""")
    }
    private val edges = mutableListOf<RelationInstance>()
    private val links = object : RelationStore by UnusedRelations {
        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ) = edges.filter { it.sourceId == sourceId && (after == null || it.relationId.follows(after)) }.take(limit)

        override fun byTarget(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
        ) = edges.filter { it.targetId == targetId && (after == null || it.relationId.follows(after)) }.take(limit)
    }
    private val reads = mutableListOf<UUID>()
    private var onRead: (UUID) -> Unit = {}
    private val observed = object : ObjectStore by objects {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            objects.find(tx, tenantId, typeId, objectId, forUpdate).also {
                reads += objectId
                onRead(objectId)
            }
    }
    private val worker = RecalculationRunner(
        unitOfWork, InMemoryTenants(tenantStates), jobs, observed, RuleStands(paths, ProcessDeclarations(emptyList())),
        component, clock, SharedCounter, noRights, relations = links, provenanceOutbox = null,
    )

    private val lost = UUID(0, 77)

    private fun scheduled(): UUID {
        val (source, peer) = listOf(create(commandId = "quelle"), create(commandId = "ziel"))
        edges += RelationInstance(a, UUID(0, 1), "peers", source.objectId, peer.objectId, 1)
        edges += RelationInstance(a, UUID(0, 2), "peers", source.objectId, lost, 1)
        val row = state.objects.getValue(Triple(a, "identity", source.objectId))
        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            RecalculationScheduler(RuleStands(paths, ProcessDeclarations(emptyList())), jobs, clock, relations = links)
                .schedule(tx, a, null, row, SETUP_CAUSES)
        }
        return source.objectId
    }

    private fun calculate(source: UUID) =
        worker.process(checkNotNull(worker.claim(a)).single { it.objectId == source })

    /**
     * R6: Fehlt das Ende oder ist es fremd, gilt der Versuch des Auftrags nach der Höchstzahl der Transaktionen als
     * gescheitert, und der Wert bleibt.
     *
     * @spec SPEC-441 Nr. 1 b) Relation ohne Ende bei der Neuberechnung
     * @spec SPEC-461 Nr. 6
     */
    @Test
    fun `eine Relation ohne Ende laesst den Versuch des Auftrags scheitern`() {
        val source = scheduled()
        val before = state.objects.toMap()
        for (attempt in 1..2) {
            if (attempt == 2) state.objects[Triple(a, "identity", lost)] =
                before.getValue(Triple(a, "identity", source)).copy(tenantId = b, id = lost)
            now = now.plusSeconds(600)
            reads.clear()
            assertEquals(JobOutcome.RETRY, calculate(source))
            assertEquals(ObjectComponent.TRANSACTION_MAX_ATTEMPTS, reads.count { it == lost })
            val job = jobsOf(a).single { it.objectId == source }
            assertEquals(RecalculationStatus.PENDING to attempt, job.status to job.attempts)
            assertEquals(before.getValue(Triple(a, "identity", source)), state.objects[Triple(a, "identity", source)])
        }
    }

    /**
     * R9: Die zweite Vorbereitung findet auch die Relation nicht mehr; der Wert entsteht aus der übrigen.
     *
     * @spec SPEC-441 Nr. 1 b) Wiederholung nach gleichzeitigem Entfernen
     */
    @Test
    fun `eine mit ihrem Ende entfernte Relation laesst die Neuberechnung gelingen`() {
        val source = scheduled()
        onRead = { if (it == lost) edges.removeAll { edge -> edge.targetId == lost } }
        assertEquals(JobOutcome.COMPLETED, calculate(source))
        val written = state.objects.getValue(Triple(a, "identity", source))
        assertEquals(TypedValue.Text("mit"), written.properties["display_name"])
        assertEquals(1, reads.count { it == lost })
    }
}
