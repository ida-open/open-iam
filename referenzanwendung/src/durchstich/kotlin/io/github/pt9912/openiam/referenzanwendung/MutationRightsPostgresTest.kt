package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Objekt- und Relationsbefehle und Modellwechsel über die produktive Komposition und PostgreSQL. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MutationRightsPostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("mutation_rights", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("mutation-rights-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /** @spec SPEC-386 Nr. 6 Neue Sperrauswahl nach Modellwechsel */
    @Test
    fun `Modellwechsel zwischen Vorbereitung und Sperre wiederholt den Befehl mit neuer Sperrwahl`() {
        fixture("rights-model-switch").use { test ->
            test.activate("1", null)
            test.installCalculation()
            val candidate = test.submit("2", false)
            val probe = MutationRightsLockProbe { if (it == 0) test.activate(candidate) }
            val before = test.state()
            test.replica(probe).use { writer ->
                assertEquals(2L, writer.commands.update(test.context, test.update()).version)
            }
            assertEquals(listOf("SHARED", "ADVANCE", "SHARED", "SHARED"), probe.modes)
            val after = test.state()
            assertEquals(before.revision + 2, after.revision)
            assertNotNull(after.relation)
            assertTrue((after.jobs - before.jobs).isNotEmpty())
            assertTrue((after.outbox - before.outbox).isNotEmpty())
            assertNotNull(after.command)
            assertEquals("EXECUTED", test.outcome())
        }
    }

    /** @spec SPEC-386 Nr. 6 Wiederholung nach Paketaktivierung */
    @Test
    fun `Aktivierung eines Regelpakets zwischen Vorbereitung und Sperre wiederholt den Befehl`() {
        fixture("rights-rule-switch").use { test ->
            test.activate("1", false)
            val probe = MutationRightsLockProbe { if (it == 0) test.installCalculation() }
            val before = test.state()
            test.replica(probe).use { writer ->
                assertEquals(2L, writer.commands.update(test.context, test.update()).version)
            }
            assertEquals(listOf("ADVANCE", "ADVANCE", "SHARED", "SHARED"), probe.modes)
            val after = test.state()
            assertEquals(before.revision + 2, after.revision)
            assertNotNull(after.relation)
            assertTrue((after.jobs - before.jobs).isNotEmpty())
            assertTrue((after.outbox - before.outbox).isNotEmpty())
            assertEquals("EXECUTED", test.outcome())
        }
    }

    /** @spec SPEC-386 Nr. 6 Neuer Versuch nach erkanntem Standwechsel ohne Fachschreibvorgang */
    @Test
    fun `wiederholter Standwechsel endet an der Versuchsschranke ohne Fachschreibvorgang`() {
        fixture("rights-attempts").use { test ->
            test.activate("1", null)
            val limit = ObjectComponent.TRANSACTION_MAX_ATTEMPTS
            val candidates = (2..limit + 1).map { test.submit(it.toString(), false) }
            val probe = MutationRightsLockProbe { test.activate(candidates[it]) }
            val before = test.state()
            test.replica(probe).use { writer ->
                val error = assertThrows<BlfException> { writer.commands.update(test.context, test.update()) }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
            }
            assertEquals(listOf("SHARED") + List(limit - 1) { "ADVANCE" }, probe.modes)
            assertEquals(before.copy(revision = before.revision + limit), test.state())
            assertNull(test.outcome())
        }
    }

    /**
     * @spec POL-E2E-006 Identitätsloser Principal mit und ohne Aufrufrecht vor und nach der Aktivierung
     * @spec SPEC-384 Nr. 5, 6 und 7 Erster signierter Stand, keine Rechte durch den Start
     * @spec LH-FA-50 a) und b) Erlaubnis am Sicherheitskontext, Verweigerung ohne Modell
     */
    @Test
    fun `das signierte Beispiel regelt die Anlage erst nach expliziter Aktivierung`() {
        fixture("modellstart").use { test ->
            val bytes = Basiskomposition.zugangsmodell()
            val admin = test.bootstrap.copy(permissions = setOf("iam-admin"))
            val command = ObjectCreation("erstes-konto", "identity", mapOf("x_email" to TypedValue.Text("probe")))
            val before = test.rowsOutsideAudit()
            assertTrue(!test.hasModel())
            assertTrue(test.auditDrafts().none { it.ruleApproval != null })
            for (actor in listOf(test.bootstrap, admin)) {
                val failure = assertThrows<BlfException> { test.app.commands.create(actor, command) }
                assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
                assertEquals(before, test.rowsOutsideAudit())
            }
            val stand = test.submitExample(bytes, true)
            assertTrue(!test.hasModel())
            test.app.rules.activate(test.bootstrap, stand.packageId, stand.version, stand.digest)
            assertTrue(test.hasModel())
            assertEquals(listOf("RECEIVED", "ACTIVATED"),
                test.auditDrafts().mapNotNull { it.ruleApproval?.transition?.name })
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
                test.app.commands.create(test.bootstrap, command)
            }.code)
            val id = test.app.commands.create(admin, command).objectId
            assertEquals(1L, test.versionOf("identity", id))
        }
    }

    /**
     * @spec SPEC-384 Nr. 6 Eine Unterschrift oder eine gesperrte Identität trägt die Einrichtung nicht
     * @spec SPEC-382 Nr. 2 c) Principal mit nicht aktiver Identität
     */
    @Test
    fun `gesperrte Identität und fehlende zweite Freigabe bleiben mit Audit ohne Modell`() {
        for (blocked in listOf(false, true)) fixture("modell-abweisung-$blocked").use { test ->
            val bytes = Basiskomposition.zugangsmodell()
            val stand = test.submitExample(bytes, blocked)
            if (blocked) {
                test.disableBootstrapIdentity()
                val count = test.auditDrafts().size
                val inactive = assertThrows<BlfException> { test.submitExample(bytes, true) }
                assertEquals(ErrorCode.ACCESS_DENIED, inactive.code)
                val event = test.auditDrafts().drop(count).single()
                assertEquals(ErrorCode.ACCESS_DENIED.name, event.reasonCode)
                val details = checkNotNull(event.ruleApproval)
                assertEquals("RECEIVED", details.transition.name)
                assertEquals(stand.version to stand.digest, details.version to details.digest)
            }
            val before = test.auditDrafts().size
            val failure = assertThrows<BlfException> {
                test.app.rules.activate(test.bootstrap, stand.packageId, stand.version, stand.digest)
            }
            val expected = if (blocked) ErrorCode.ACCESS_DENIED else ErrorCode.RULE_PACKAGE_NOT_APPROVED
            assertEquals(expected, failure.code)
            val event = test.auditDrafts().drop(before).single()
            assertEquals(expected.name, event.reasonCode)
            val details = checkNotNull(event.ruleApproval)
            assertEquals("ACTIVATED", details.transition.name)
            assertEquals(stand.version to stand.digest, details.version to details.digest)
            assertTrue(!test.hasModel())
        }
    }

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())
}
