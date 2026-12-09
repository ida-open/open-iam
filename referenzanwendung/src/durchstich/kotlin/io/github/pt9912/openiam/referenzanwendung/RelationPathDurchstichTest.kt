package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Der Produktionsläufer wertet einen vorhandenen Auftrag in einem abgeleiteten PostgreSQL-Schema aus. */
class RelationPathDurchstichTest {
    private val registry = TypeRegistry.register(listOf(Types))
    private val snapshot = checkNotNull(registry.snapshot(TYPE))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val jobs = PostgresRecalculationStore()
    private val tenant = TenantId("relationen")
    private val scope = TransactionScope.Tenant(tenant)
    private val freigabe = Freigabe()

    @Test
    fun `zwei skalare Schritte lesen am Endobjekt und ein fehlender Schritt lässt den Wert entfallen`(@TempDir work: Path) {
        val url = installDerivedSchema("skalare_relationspfade", Referenzschema.registry(registry), work)
        Basiskomposition({ DriverManager.getConnection(url) }, registry = registry).use { app ->
            val pinned = activate(app)
            seed(app, pinned)
            val claimed = checkNotNull(app.recalculation.claim(tenant))
            assertEquals(setOf(id(1), id(4)), claimed.map { it.objectId }.toSet())
            claimed.forEach { assertEquals(JobOutcome.COMPLETED, app.recalculation.process(it)) }
            app.unitOfWork.execute(scope) { tx ->
                val complete = checkNotNull(objects.find(tx, tenant, TYPE, id(1), forUpdate = false))
                val missing = checkNotNull(objects.find(tx, tenant, TYPE, id(4), forUpdate = false))
                assertEquals(TypedValue.Text("Ende"), complete.properties["summary"])
                assertNull(missing.properties["summary"])
                assertEquals(2L, complete.version)
                assertEquals(2L, missing.version)
                claimed.forEach { assertEquals(RecalculationStatus.COMPLETED,
                    jobs.find(tx, tenant, it.jobId, forUpdate = false)?.status) }
            }
        }
    }

    @Test
    fun `Änderung des Endobjekts nach der Vorbereitung wird vor dem Rückschreiben berücksichtigt`(@TempDir work: Path) {
        val url = installDerivedSchema("skalare_relationspfade_neustand", Referenzschema.registry(registry), work)
        val afterCommit = AtomicReference<(() -> Unit)?>()
        Basiskomposition({ observedConnection(url, afterCommit) }, registry = registry).use { app ->
            seed(app, activate(app))
            val job = checkNotNull(app.recalculation.claim(tenant)).single { it.objectId == id(1) }
            afterCommit.set { changeEnd(url) }
            assertEquals(JobOutcome.COMPLETED, app.recalculation.process(job))
            assertNull(afterCommit.get())
            app.unitOfWork.execute(scope) { tx ->
                val result = checkNotNull(objects.find(tx, tenant, TYPE, job.objectId, forUpdate = false))
                assertEquals(TypedValue.Text("Nach Vorbereitung"), result.properties["summary"])
                assertEquals(2L, result.version)
            }
        }
    }

    private fun observedConnection(url: String, afterCommit: AtomicReference<(() -> Unit)?>): Connection {
        val connection = DriverManager.getConnection(url)
        return object : Connection by connection {
            override fun commit() {
                connection.commit()
                afterCommit.getAndSet(null)?.invoke()
            }
        }
    }

    private fun changeEnd(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }.execute(scope) { tx ->
        val end = checkNotNull(objects.find(tx, tenant, TYPE, id(3), forUpdate = true))
        val changed = end.copy(version = end.version + 1,
            properties = end.properties + ("name" to TypedValue.Text("Nach Vorbereitung")))
        assertTrue(objects.update(tx, tenant, changed, end.version))
    }

    private fun activate(app: Basiskomposition): RuleVersion {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(scope, freigabe.eintraege)
        val context = SecurityContext(
            principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
            identityId = null, permissions = setOf("iam-admin"), authenticatedAt = Instant.now(),
            correlationId = id(20).toString(),
        )
        val file = """
            {"formatVersion":"1","packageId":"pfad","version":"1","schemaRefs":["$TYPE"],"rules":[
              {"ruleId":"summary","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"summary","value":{"op":"attr","source":"resource","name":"name",
                  "path":["$RELATION","$RELATION"]}}}
            ]}
        """.trimIndent().toByteArray()
        val stand = app.rules.submit(context, file, freigabe.nachweis(tenant, file)).stand
        app.rules.activate(context, stand.packageId, stand.version, stand.digest)
        return RuleVersion(stand.packageId, stand.version)
    }

    private fun seed(app: Basiskomposition, pinned: RuleVersion) = app.unitOfWork.execute(scope) { tx ->
        listOf("Quelle", "Mitte", "Ende", "Fehlend").forEachIndexed { index, name ->
            objects.insert(tx, tenant, ObjectInstance(tenant, id(index + 1), TYPE, snapshot.version, 1,
                mapOf("name" to TypedValue.Text(name), "summary" to TypedValue.Text("alter Wert"))))
        }
        listOf(1 to 2, 2 to 3, 4 to 3).forEachIndexed { index, (source, target) ->
            app.relations.insert(tx, tenant, RelationInstance(tenant, id(index + 11), RELATION, id(source), id(target), 1))
        }
        for (index in listOf(1, 4)) {
            jobs.insert(tx, tenant, RecalculationJob(
                tenant, id(index + 100), id(index), TYPE, pinned, id(index), 1,
                CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), RecalculationStatus.PENDING, 0, Instant.EPOCH, 0, null,
            ))
        }
    }

    private fun id(number: Int): UUID = UUID(0, number.toLong())

    private object Types : TypeModuleProvider {
        override val types: List<Class<*>> = listOf(PathPerson::class.java)
    }

    @ObjectType(TYPE)
    @Relation(id = RELATION, target = TYPE, max = 1)
    private data class PathPerson(val name: String, @Calculated val summary: String?)

    private companion object {
        const val TYPE = "pfadperson"
        const val RELATION = "pfad_vertretung"
    }
}
