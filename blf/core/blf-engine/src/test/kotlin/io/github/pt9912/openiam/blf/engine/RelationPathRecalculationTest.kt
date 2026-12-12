package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Der Läufer wertet einen vorhandenen Auftrag mit einem skalaren Relationspfad über Relationen im Speicher aus. */
internal class RelationPathRecalculationTest {
    private val tenant = TenantId("relationen")
    private val state = InMemoryState().apply { tenants += tenant }
    private val unitOfWork = InMemoryUnitOfWork(state)
    private val objects = InMemoryObjects(state)
    private val relations = InMemoryRelations(state)
    private val snapshot = SchemaSnapshot(TYPE, "", listOf(
        PropertyDefinition("name", DataType.TEXT, required = true),
        PropertyDefinition("summary", DataType.TEXT, calculated = true),
    ), listOf(RelationDefinition(RELATION, TYPE, 0, 1)))
    private val catalog = StubCatalog(listOf(snapshot)).apply {
        activate(tenant, """
            {"formatVersion":"1","packageId":"pfad","version":"1","schemaRefs":["$TYPE"],"rules":[
              {"ruleId":"summary","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"summary","value":{"op":"attr","source":"resource","name":"name",
                  "path":["$RELATION","$RELATION"]}}}
            ]}
        """.trimIndent())
    }
    private val now = Instant.parse("2026-12-01T10:00:00Z")
    private val jobs = InMemoryJobs(state)
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val component = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), catalog, emptyList(), { now }, ledger = InMemoryLedger(state), counters = SharedCounter,
        relations = relations,
    )

    /** Läuft einmal nach dem nächsten Commit des Läufers. */
    private var afterCommit: (() -> Unit)? = null
    private val observed = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
            unitOfWork.execute(scope, work).also { afterCommit?.let { run -> afterCommit = null; run() } }
    }
    private val runner = RecalculationRunner(
        observed, InMemoryTenants(mutableMapOf(tenant to TenantState.ACTIVE)), jobs, objects, stands, component, { now },
        SharedCounter, { _, _ -> RecalculationRights(null, emptyMap()) }, relations = relations,
    )

    @Test
    fun `zwei skalare Schritte lesen am Endobjekt und ein fehlender Schritt lässt den Wert entfallen`() {
        seed()
        val claimed = checkNotNull(runner.claim(tenant))
        assertEquals(setOf(id(1), id(4)), claimed.map { it.objectId }.toSet())
        claimed.forEach { assertEquals(JobOutcome.COMPLETED, runner.process(it)) }
        val complete = stored(1)
        val missing = stored(4)
        assertEquals(TypedValue.Text("Ende"), complete.properties["summary"])
        assertNull(missing.properties["summary"])
        assertEquals(2L, complete.version)
        assertEquals(2L, missing.version)
        claimed.forEach { assertEquals(RecalculationStatus.COMPLETED, state.jobs[tenant to it.jobId]?.status) }
    }

    @Test
    fun `Änderung des Endobjekts nach der Vorbereitung wird vor dem Rückschreiben berücksichtigt`() {
        seed()
        val job = checkNotNull(runner.claim(tenant)).single { it.objectId == id(1) }
        afterCommit = ::changeEnd
        assertEquals(JobOutcome.COMPLETED, runner.process(job))
        assertNull(afterCommit)
        val result = stored(1)
        assertEquals(TypedValue.Text("Nach Vorbereitung"), result.properties["summary"])
        assertEquals(2L, result.version)
    }

    private fun changeEnd() = unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
        val end = stored(3)
        val changed = end.copy(version = end.version + 1,
            properties = end.properties + ("name" to TypedValue.Text("Nach Vorbereitung")))
        assertTrue(objects.update(tx, tenant, changed, end.version))
    }

    private fun seed() = unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
        listOf("Quelle", "Mitte", "Ende", "Fehlend").forEachIndexed { index, name ->
            objects.insert(tx, tenant, ObjectInstance(tenant, id(index + 1), TYPE, "", 1,
                mapOf("name" to TypedValue.Text(name), "summary" to TypedValue.Text("alter Wert"))))
        }
        listOf(1 to 2, 2 to 3, 4 to 3).forEachIndexed { index, (source, target) ->
            relations.insert(tx, tenant, RelationInstance(tenant, id(index + 11), RELATION, id(source), id(target), 1))
        }
        for (index in listOf(1, 4)) {
            jobs.insert(tx, tenant, RecalculationJob(
                tenant, id(index + 100), id(index), TYPE, RuleVersion("pfad", "1"), id(index), 1,
                CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), RecalculationStatus.PENDING, 0, Instant.EPOCH, 0,
                null,
            ))
        }
    }

    private fun stored(number: Int) = checkNotNull(state.objects[Triple(tenant, TYPE, id(number))])

    private fun id(number: Int): UUID = UUID(0, number.toLong())

    private companion object {
        const val TYPE = "pfadperson"
        const val RELATION = "pfad_vertretung"
    }
}
