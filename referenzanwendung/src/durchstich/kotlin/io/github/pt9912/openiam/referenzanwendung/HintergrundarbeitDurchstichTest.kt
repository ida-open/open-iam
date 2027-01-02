package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.referenzanwendung.beispiele.Hintergrundarbeit
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Das Beispiel [Hintergrundarbeit] an der vollen Anwendung: Es startet die Worker der Neuberechnung und der Prozesse. */
class HintergrundarbeitDurchstichTest {
    private val freigabe = Freigabe()

    /**
     * Beispiel der Anleitung in einer eigenen Datenbank: Die gestarteten Worker schließen die Aktivierung ab und
     * rechnen den Anzeigenamen. Das Beispiel beendet die Neuberechnung, die Komposition danach die Prozesse; dann läuft
     * keiner ihrer Fäden.
     *
     * @spec SPEC-026
     * @spec SPEC-279 Nr. 2 d)
     */
    @Test
    fun `das Beispiel zur Hintergrundarbeit rechnet einen Auftrag und beendet seine Faeden`(@TempDir work: Path) {
        val registry = Basiskomposition.registry()
        val url = installDerivedSchema("beispiel_hintergrundarbeit", Referenzschema.registry(registry), work)
        val before = Thread.getAllStackTraces().keys.toSet()
        fun started() = (Thread.getAllStackTraces().keys - before).map { it.name }
            .filter { it.startsWith("recalculation-") || it.startsWith("process-step-") }.sorted()
        Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive,
            identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { installed ->
            val tenant = "beispiel-hintergrundarbeit"
            installed.unitOfWork.execute(TransactionScope.Installation) { tx ->
                installed.tenants.insert(tx, Tenant(TenantId(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            installed.allowlistPort.apply(TransactionScope.Tenant(TenantId(tenant)), freigabe.eintraege)
            val file = Basiskomposition.anzeigename()
            val stand = installed.rules.submit(context(tenant), file, freigabe.nachweis(TenantId(tenant), file)).stand
            installed.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            val created = installed.commands.create(context(tenant), ObjectCreation("anlage-1", "identity", mapOf(
                "x_given_name" to TypedValue.Text("Ada"), "x_family_name" to TypedValue.Text("Lovelace"),
            )))
            fun displayName() =
                installed.queries.get(context(tenant), "identity", created.objectId).properties["x_display_name"]
            assertNull(displayName())

            Hintergrundarbeit(installed).use { arbeit ->
                arbeit.starten()
                assertEquals(listOf("process-step-0", "process-step-1", "recalculation-0"), started())
                val deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos()
                while (displayName() == null) {
                    check(System.nanoTime() < deadline) { "Kein Anzeigename; Fehler: ${arbeit.letzteFehler()}" }
                    Thread.sleep(20)
                }
                assertEquals(emptyList<Throwable>(), arbeit.letzteFehler())
            }
            assertEquals(TypedValue.Text("Ada Lovelace"), displayName())
            assertEquals(listOf("process-step-0", "process-step-1"), started())
        }
        assertEquals(emptyList<String>(), started())
    }

    private fun context(tenant: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant, identityId = null,
        permissions = setOf("iam-admin"), authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )
}
