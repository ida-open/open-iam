package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.referenzanwendung.komposition.Basiskomposition
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/** Ablösung eines Regelpakets, dessen gespeicherter Inhalt geändert ist, in der Referenzanwendung gegen PostgreSQL. */
@ExtendWith(ReferenzStartarchiv::class)
class RegelpaketAbloesungDurchstichTest {
    private val tenant = TenantId("paket-abloesung")
    private val scope = TransactionScope.Tenant(tenant)
    private val keys = Freigabe()
    private val objekte = mapOf(ERSTES to UUID(0, 1), ZWEITES to UUID(0, 2), ANDERES to UUID(0, 3))

    /**
     * Paket A rechnet an zwei Typen, B an einem. Der gespeicherte Inhalt von A ist geändert: B ist abgewiesen, ein
     * Ereignis nennt den Stand von A. Der spätere Stand von A ist aktiv, sein Ereignis steht hinter dem zum abgelösten
     * Stand, und beide Attribute sind neu berechnet; danach gelingt B. Sind beide Inhalte geändert, sind beide
     * späteren Stände abgewiesen.
     *
     * @spec REG-E2E-021
     * @spec SPEC-041 f) (4) und (5)
     * @spec SPEC-041 i)
     */
    @Test
    fun `ein geaenderter Regelpaketstand wird abgeloest und sperrt allein andere Pakete`(@TempDir work: Path) {
        val registry = TypeRegistry.register("referenzanwendung", listOf(Typen()))
        val url = installDerivedSchema("regelpaket_abloesung", Referenzschema.registry(registry), work)
        Basiskomposition(
            { DriverManager.getConnection(url) }, registry = registry, identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        ).use { app ->
            bereite(app, registry)
            val a1 = app.submit(paket(A, "1", mapOf(ERSTES to "a1", ZWEITES to "gleich")))
            app.activate(a1)
            app.activate(app.submit(paket(B, "1", mapOf(ANDERES to "b1"))))
            rechne(app)
            assertEquals(listOf("a1", "gleich", "b1"), werte(app, registry))

            val a2 = app.submit(paket(A, "2", mapOf(ERSTES to "a2", ZWEITES to "gleich")))
            val b2 = app.submit(paket(B, "2", mapOf(ANDERES to "b2")))
            aendere(url, a1)
            weistAb(url, app, b2, a1, mapOf(A to "1", B to "1"))

            val vorher = paketEreignisse(app).size
            app.activate(a2)
            val neu = paketEreignisse(app).drop(vorher)
            assertEquals(listOf("REJECTED", "EXECUTED"), neu.map { it.outcome })
            assertEquals(listOf("LOADED", "1", a1.digest), angaben(neu.first()))
            assertEquals(mapOf(A to "2", B to "1"), aktive(url))
            assertEquals(setOf(ERSTES, ZWEITES).map(objekte::getValue).toSet(), rechne(app))
            assertEquals(listOf("a2", "gleich", "b1"), werte(app, registry))

            app.activate(b2)
            assertEquals(mapOf(A to "2", B to "2"), aktive(url))

            val a3 = app.submit(paket(A, "3", mapOf(ERSTES to "a3", ZWEITES to "gleich")))
            val b3 = app.submit(paket(B, "3", mapOf(ANDERES to "b3")))
            aendere(url, a2)
            aendere(url, b2)
            weistAb(url, app, a3, b2, mapOf(A to "2", B to "2"))
            weistAb(url, app, b3, a2, mapOf(A to "2", B to "2"))
        }
    }

    private fun bereite(app: Basiskomposition, registry: TypeRegistry) {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.now()))
        }
        val store = PostgresRegisteredObjectStore(registry.snapshots)
        app.unitOfWork.execute(scope) { tx ->
            objekte.forEach { (type, id) ->
                val version = checkNotNull(registry.snapshot(type)).version
                store.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, version, 1, emptyMap()))
            }
        }
        app.allowlistPort.apply(scope, keys.eintraege)
    }

    /** Die Aktivierung von [stand] endet mit dem Code zu [kaputt] und einem Ereignis, das ihn nennt. */
    private fun weistAb(
        url: String, app: Basiskomposition, stand: RuleStand, kaputt: RuleStand, aktiv: Map<String, String>,
    ) {
        val vorher = paketEreignisse(app).size
        val code = assertThrows<BlfException> { app.activate(stand) }.code
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code)
        val ereignis = paketEreignisse(app).drop(vorher).single()
        assertEquals(kaputt.packageId to "REJECTED", ereignis.objectRef.id to ereignis.outcome)
        assertEquals(listOf("LOADED", kaputt.version, kaputt.digest), angaben(ereignis))
        assertEquals(aktiv, aktive(url))
    }

    private fun angaben(event: AuditEventDraft) =
        event.ruleApproval?.let { listOf(it.transition.name, it.version, it.digest) }

    private fun paketEreignisse(app: Basiskomposition): List<AuditEventDraft> = app.unitOfWork.execute(scope) { tx ->
        app.auditChain.records(tx, scope, null, 1_000).map { it.event.draft }
    }.filter { it.action == "RULE_PACKAGE_CHANGE" }

    /** Fährt Aktivierungsarbeit und Neuberechnung bis ohne Rest und nennt die neu berechneten Objekte. */
    private fun rechne(app: Basiskomposition): Set<UUID> {
        while (app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant)).more) Unit
        return buildSet {
            while (true) {
                val jobs = app.recalculation.claim(tenant).orEmpty()
                if (jobs.isEmpty()) break
                jobs.forEach {
                    assertEquals(JobOutcome.COMPLETED, app.recalculation.process(it))
                    add(it.objectId)
                }
            }
        }
    }

    private fun werte(app: Basiskomposition, registry: TypeRegistry): List<String?> {
        val store = PostgresRegisteredObjectStore(registry.snapshots)
        return app.unitOfWork.execute(scope) { tx ->
            objekte.map { (type, id) ->
                (store.find(tx, tenant, type, id)?.properties?.get("label") as? TypedValue.Text)?.value
            }
        }
    }

    private fun aktive(url: String): Map<String, String> = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(
            "SELECT package_id, active_version FROM blf_rule_package_state WHERE tenant_id = ?",
        ).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows ->
                buildMap { while (rows.next()) put(rows.getString(1), rows.getString(2)) }
            }
        }
    }

    private fun Basiskomposition.submit(file: ByteArray): RuleStand =
        rules.submit(context(), file, keys.nachweis(tenant, file)).stand

    private fun Basiskomposition.activate(stand: RuleStand): RuleStand =
        rules.activate(context(), stand.packageId, stand.version, stand.digest)

    private fun context() = SecurityContext(
        "operator", "USER", Freigabe.ISSUER, tenant.value, null, setOf("iam-admin"), Instant.now(),
        UUID.randomUUID().toString(),
    )

    private fun aendere(url: String, stand: RuleStand) = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(
            "UPDATE blf_rule_package_receipt SET content = content || ' ' WHERE tenant_id = ? AND digest = ?",
        ).use { statement ->
            statement.setString(1, tenant.value)
            statement.setString(2, stand.digest)
            assertEquals(1, statement.executeUpdate())
        }
    }

    private fun paket(id: String, version: String, werte: Map<String, String>): ByteArray {
        val rules = werte.entries.joinToString { (type, value) ->
            """{"ruleId":"$type","typeId":"$type","effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"label",
                "value":{"op":"literal","type":"TEXT","value":"$value"}}}"""
        }
        return """{"formatVersion":"1","packageId":"$id","version":"$version",
            "schemaRefs":[${werte.keys.joinToString { "\"$it\"" }}],"rules":[$rules],"processes":[]}""".toByteArray()
    }

    class Typen : TypeModuleProvider {
        override val types = listOf(Erstes::class.java, Zweites::class.java, Anderes::class.java)
    }

    @ObjectType(ERSTES)
    data class Erstes(@Calculated val label: String?)

    @ObjectType(ZWEITES)
    data class Zweites(@Calculated val label: String?)

    @ObjectType(ANDERES)
    data class Anderes(@Calculated val label: String?)

    private companion object {
        const val A = "paket.a"
        const val B = "paket.b"
        const val ERSTES = "abloesung_erstes"
        const val ZWEITES = "abloesung_zweites"
        const val ANDERES = "abloesung_anderes"
    }
}
