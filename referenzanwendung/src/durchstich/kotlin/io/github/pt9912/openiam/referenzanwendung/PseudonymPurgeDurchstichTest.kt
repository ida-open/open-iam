package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationRunKind
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.StoredAuditVerifier
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.NOW
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.TYPE
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.registry
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.SQLException
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestMethodOrder
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/** PostgreSQL, echte Lauftransaktionen, extern gesteuerter Schlüsselbestand (SPEC-242). */
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class PseudonymPurgeDurchstichTest {
    private lateinit var url: String
    private lateinit var directory: Path
    private lateinit var restoreSource: String
    private val suffix = Sha256.hex("$TYPE.nick").take(16)

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("pseudonym_purge", Referenzschema.registry(registry), work)
        directory = work
        ProtectedValuesFixture.install(url)
        restoreSource = createProbeDatabase("purge_source", "pseudonym_purge")
    }

    /**
     * @spec PSEUDO-E2E-008
     * @spec LH-FA-33 Boundary Löschen und Vernichten
     * @spec PSEUDO-E2E-012 erster Abgleich nach der Wiederherstellung des Stands vor der Vernichtung
     * @spec SPEC-240 Nr. 1 bis 4
     * @spec SPEC-241 Nr. 2 b), d)
     */
    @Test
    fun `der erste Abgleich räumt beide Ablagen auf auch bei unerreichbarem Provider nach Anlage`() {
        ProtectedValuesFixture(url, "purge-restore").use { w ->
            w.deleteToken()
            val id = w.create("nick" to "zuerst", "mail" to "member@example.org")
            val old = w.form(id, "nick")
            w.update(id, "nick" to "danach")
            val earlier = w.form(id, "nick")
            w.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            val another = w.create("nick" to "danach")
            val before = w.current(id)
            assertEquals(2, w.byForms("nick", listOf(EqualityForm("mac-1", earlier))).size)
            val intact = forms(w, "mac-2")
            assertTrue(intact.isNotEmpty())
            assertTrue(old in forms(w, "mac-1"))
            assertTrue(earlier in forms(w, "mac-1"))
            w.verifyCandidate(id, another)
            assertTrue(earlier in forms(w, "mac-1"))
            w.removeAfterRestore()
            assertTrue(forms(w, "mac-1").isEmpty())
            assertEquals(intact, forms(w, "mac-2"))
            assertEquals(before, w.current(id))
            assertTrue(w.byForms("nick", listOf(EqualityForm("mac-1", earlier))).isEmpty())
            assertEquals(listOf(another), w.byForms("nick", listOf(EqualityForm("mac-2", w.form(another, "nick")))))
            w.verifyAudit()
        }
    }

    /**
     * @spec SPEC-240 Nr. 2
     * @spec SPEC-241 Nr. 2 d)
     */
    @Test
    fun `auch der Stand ohne Suchformen führt den Lauf genau einmal aus`() {
        ProtectedValuesFixture(url, "purge-empty").use { w ->
            w.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            w.removeAfterRestore()
            assertTrue(w.list().all { it.processed == 0L })
            val before = w.runs()
            w.replica(w.destroyed()).use { repeated ->
                checkNotNull(repeated.pseudonymizationWork).runDue(
                    BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(w.tenant),
                )
            }
            assertEquals(before, w.runs())
        }
    }

    /**
     * @spec SPEC-256 Nr. 1, 9 e), f)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    @Order(1)
    fun `die Übernahme macht den quarantänisierten Lauf nach Freigabe abschließbar`() {
        ProtectedValuesFixture(url, "purge-upgrade").use { w ->
            val id = w.create("nick" to "zuvor")
            w.update(id, "nick" to "aktuell")
            w.app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(w.tenant))
            w.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            sql("DROP TABLE pfv_$suffix")
            val schema = prepareUpgrade()
            val scope = WorkScope.Tenant(w.tenant)
            val runId = w.replica(w.destroyed()).use { restored ->
                val work = checkNotNull(restored.pseudonymizationWork)
                w.deferVault(restored)
                repeat(9) {
                    work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope)
                    w.now = w.now.plusSeconds(301)
                }
                val run = w.list().single { it.attributeId == "nick" }
                assertEquals(PseudonymizationRunStatus.QUARANTINED, run.status)
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE.name, reason(w))
                val blocked = assertThrows(IllegalStateException::class.java) { upgrade(schema) }
                assertEquals("Modulbestand belegt", blocked.message)
                run.runId
            }
            w.app.close()
            upgrade(schema)
            assertTrue(forms(w, "mac-1").isNotEmpty())
            w.replica(w.destroyed()).use { restarted ->
                val work = checkNotNull(restarted.pseudonymizationWork)
                val principal = w.caller.copy(permissions = setOf("runs"))
                val runs = restarted.pseudonymizationRuns
                runs.resume(principal, runId, "restart")
                repeat(3) { work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope) }
                val resumed = runs.list(principal, null, null).items.single { it.runId == runId }
                assertEquals(PseudonymizationRunStatus.COMPLETED, resumed.status)
                assertTrue(forms(w, "mac-1").isEmpty())
            }
        }
    }

    /**
     * @spec PSEUDO-E2E-012
     * @spec SPEC-240 Nr. 2
     */
    @Test
    fun `die Datenbankkopie von vor der Vernichtung wird allein beim ersten Abgleich bereinigt`() {
        ProtectedValuesFixture(restoreSource, "purge-backup").use { w ->
            val id = w.create("nick" to "vorher")
            w.update(id, "nick" to "nachher")
            w.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            val before = forms(w, "mac-1", restoreSource)
            assertTrue(before.isNotEmpty())
            w.app.close()
            createProbeDatabase("purge_snapshot", "purge_source")
            val restored = createProbeDatabase("purge_restored", "purge_snapshot")
            val notice = RestoreNotice("purge-once", NOW, mapOf(w.tenant.value to 0L), 0L)
            val principal = w.caller.copy(permissions = setOf("runs"))
            val scope = WorkScope.Tenant(w.tenant)
            w.replica(w.destroyed(), destination = restored, notice = notice).use { instance ->
                val port = instance.pseudonymizationRuns
                assertTrue(port.list(principal, null, null).items.isEmpty())
                val worker = checkNotNull(instance.pseudonymizationWork)
                w.beforeClaim { worker.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope) }
                assertEquals(2, port.list(principal, null, null).items.count { it.destroyedKeyId == "mac-1" })
                repeat(6) { worker.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope) }
                val all = port.list(principal, null, null).items
                assertTrue(all.all { it.status == PseudonymizationRunStatus.COMPLETED })
                assertEquals(before.size.toLong(), all.filter { it.destroyedKeyId == "mac-1" }.sumOf { it.processed })
                assertTrue(forms(w, "mac-1", restored).isEmpty())
            }
            assertEquals(before, forms(w, "mac-1", restoreSource))
            w.replica(w.destroyed(), destination = restored, notice = notice).use { repeated ->
                checkNotNull(repeated.pseudonymizationWork).runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope)
                val runs = repeated.pseudonymizationRuns.list(principal, null, null).items
                assertEquals(2, runs.count { it.destroyedKeyId == "mac-1" })
                assertEquals(2, runs.count { it.kind == PseudonymizationRunKind.REKEY_VAULT })
            }
        }
    }

    private fun sql(statement: String) = DriverManager.getConnection(url).use { admin ->
        admin.createStatement().use { it.execute(statement) }
    }

    private fun reason(w: ProtectedValuesFixture) = DriverManager.getConnection(url).use { admin ->
        admin.prepareStatement("SELECT reason_code FROM blf_audit WHERE tenant_id = ? AND reason_code = ?").use {
            it.setString(1, w.tenant.value)
            it.setString(2, ErrorCode.PERSISTENCE_UNAVAILABLE.name)
            it.executeQuery().use { rows -> check(rows.next()); rows.getString(1) }
        }
    }

    private fun prepareUpgrade(): String {
        val schema = directory.resolve("schema.yaml").toString()
        ValueFormUpgradeFixture.prepare(directory, schema)
        val tables = java.nio.file.Files.list(directory).use { paths ->
            paths.filter { it.fileName.toString().startsWith("pfv_") }.toList()
        }
        for (table in tables) {
            val status = runSchemaGenerator(table, "migrate", "--source=/probe/after.yaml",
                "--target=file:/probe/before.yaml", "--dialect=postgresql", "--target-version=19", "--strict",
                "--output=/probe/up.sql", "--report=/probe/report.json", "--report-format=json")
            assertEquals(0, status)
        }
        return schema
    }

    private fun upgrade(schema: String) {
        ValueFormUpgradeFixture.install(directory, schema, url, Clock { NOW })
        sql("GRANT SELECT, INSERT, UPDATE, DELETE ON pfv_$suffix TO protected_app")
    }

    /**
     * @spec SPEC-241 Nr. 2 a)
     * @spec SPEC-240 Nr. 2
     */
    @Test
    fun `das zweite Replikat übernimmt nach Ablauf und allein sein Fortschritt bleibt`() {
        ProtectedValuesFixture(url, "purge-lease").use { w ->
            w.create("nick" to "zuerst", "mail" to "person@example.org")
            val count = forms(w, "mac-1").size.toLong()
            assertTrue(count > 0)
            w.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            w.replica(w.destroyed()).use { first ->
                val work = checkNotNull(first.pseudonymizationWork)
                val scope = WorkScope.Tenant(w.tenant)
                w.deferVault(first)
                var taken = false
                val result = w.observed({ _, sql ->
                    if (!taken && sql.contains("DELETE FROM pfm_")) {
                        taken = true
                        w.now = NOW.plusSeconds(301)
                        w.replica(w.destroyed()).use { other ->
                            val second = checkNotNull(other.pseudonymizationWork)
                            repeat(4) { second.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope) }
                        }
                    }
                }) { work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope) }
                assertTrue(taken)
                assertEquals(0, result.processed)
                val runs = w.list()
                assertEquals(count, runs.single { it.attributeId == "nick" }.processed)
                assertTrue(runs.all { it.status == PseudonymizationRunStatus.COMPLETED })
                assertEquals(runs.associate { it.runId.toString() to 2 }, w.runEvents().groupingBy { it }.eachCount())
            }
        }
    }

    /**
     * @spec SPEC-241 Nr. 2 a)
     * @spec SPEC-240 Nr. 2
     */
    @Test
    fun `Abbruch in Gruppe zwei erhält den ersten Fortschritt bis zur Wiederaufnahme`() {
        ProtectedValuesFixture(url, "purge-retry").use { w ->
            val id = w.create("nick" to "zuvor")
            w.update(id, "nick" to "aktuell")
            w.create("nick" to "weiter")
            assertEquals(5, forms(w, "mac-1").size)
            w.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            w.replica(w.destroyed(), batchSize = 2).use { restored ->
                val work = checkNotNull(restored.pseudonymizationWork)
                val scope = WorkScope.Tenant(w.tenant)
                w.deferVault(restored)
                repeat(2) { work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope) }
                assertEquals(2L, w.list().single { it.attributeId == "nick" }.processed)
                val before = forms(w, "mac-1")
                repeat(8) {
                    var deleted = false
                    w.observed({ _, sql ->
                        if (sql.contains("DELETE FROM pfv_$suffix")) deleted = true
                        if (deleted && sql.contains("UPDATE blf_pseudonymization_run")) {
                            deleted = false
                            throw SQLException("Gruppenfehler", "08000")
                        }
                    }) { work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope) }
                    w.now = w.now.plusSeconds(301)
                }
                val run = w.list().single { it.attributeId == "nick" }
                assertEquals(PseudonymizationRunStatus.QUARANTINED, run.status)
                assertEquals(before, forms(w, "mac-1"))
                assertEquals(2L, run.processed)
                w.app.pseudonymizationRuns.resume(w.caller.copy(permissions = setOf("runs")), run.runId, "restart")
                repeat(4) { work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope) }
                assertEquals(5L, w.list().single { it.runId == run.runId }.processed)
                assertTrue(forms(w, "mac-1").isEmpty())
            }
        }
    }

    /** Löschung des von zwei Objekten genutzten Tokens. */
    private fun ProtectedValuesFixture.deleteToken() {
        val first = create("pin" to "gemeinsam")
        val second = create("pin" to "gemeinsam")
        val value = form(first, "pin")
        assertEquals(value, form(second, "pin"))
        assertEquals(2L, entry("pin", value)?.refCount)
        app.commands.delete(caller, ObjectDeletion("delete-1", TYPE, first, current(first).version))
        assertEquals(1L, entry("pin", value)?.refCount)
        app.commands.delete(caller, ObjectDeletion("delete-2", TYPE, second, current(second).version))
        assertNull(entry("pin", value))
        assertTrue(rows().filterKeys { it.startsWith("blf_vault.") }.values.flatten().isEmpty())
    }

    private fun ProtectedValuesFixture.verifyAudit() {
        val snapshot = PostgresUnitOfWork.readOnlySnapshot { DriverManager.getConnection(url) }
        val verifier = StoredAuditVerifier(
            snapshot, app.auditChain, app.tenants, FixturePublicAuditKeys(), Basiskomposition.INSTALLATION_ID,
        ) { true }
        val result = verifier.verifyChain(tenant, null)
        assertEquals(VerificationResult.OK, result.result)
        assertFalse(result.checkedToAuditId == null)
    }

    private fun ProtectedValuesFixture.verifyCandidate(first: UUID, second: UUID) {
        val reader = caller.copy(permissions = setOf("write", "query"))
        val query = AttributeQuery(
            tenant, TYPE, "nick", TypedValue.Text("danach"), AddressUse.NONE, null, null,
            checkNotNull(registry.snapshot(TYPE)).version, caller.correlationId,
        )
        val original = app.selection.findByAttribute(reader, query)
        assertEquals(listOf(first, second).sortedBy(UUID::toString), original.items.map { it.id })

        val provider = destroyed()
        val used = mutableSetOf<String>()
        val observed = object : PseudonymKeyProvider by provider {
            override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
                used += keyId
                return provider.mac(tenantId, keyId, input)
            }
        }
        replica(observed).use { after ->
            used.clear()
            val selected = after.selection.findByAttribute(reader, query)
            assertEquals(listOf(second), selected.items.map { it.id })
            assertEquals(setOf("mac-2"), used)
        }
    }

    private fun ProtectedValuesFixture.destroyed() = object : PseudonymKeyProvider by stand {
        override fun keys(tenantId: TenantId): List<PseudonymKeyState> = this@destroyed.keys.keys(tenantId).map {
            if (it.keyId == "mac-1") it.copy(destroyedAt = NOW) else it
        }
    }

    /** Der Löschfall stellt nur die Fälligkeit der konkurrierenden Tresorläufe um einen Tag zurück (SPEC-087). */
    private fun ProtectedValuesFixture.deferVault(instance: Basiskomposition) {
        val work = checkNotNull(instance.pseudonymizationWork)
        beforeClaim { work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(tenant)) }
        sql("UPDATE blf_pseudonymization_run SET next_run_at = next_run_at + interval '1 day' " +
            "WHERE tenant_id = '${tenant.value}' AND kind = 'REKEY_VAULT' AND status = 'PENDING'")
    }

    private fun ProtectedValuesFixture.removeAfterRestore() {
        replica(destroyed()).use { restored ->
            val work = checkNotNull(restored.pseudonymizationWork)
            val scope = WorkScope.Tenant(tenant)
            deferVault(restored)
            val result = work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope)
            assertTrue(result.more)
            assertEquals(setOf("mail", "nick"), list().map { it.attributeId }.toSet())
            keys.failing = "keys"
            try {
                while (work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope).more) {
                    check(list().size == 2)
                }
            } finally {
                keys.failing = null
            }
            val dormant = app.pseudonymizationRuns.list(caller.copy(permissions = setOf("runs")), null, null).items
                .filter { it.kind == PseudonymizationRunKind.REKEY_VAULT }
            assertEquals(2, dormant.size)
            assertTrue(dormant.all { it.status == PseudonymizationRunStatus.PENDING && it.processed == 0L })
            val finished = list()
            assertEquals(2, finished.size)
            for (run in finished) {
                assertEquals(PseudonymizationRunKind.PURGE_KEY_FORMS, run.kind)
                assertEquals("mac-1", run.destroyedKeyId)
                assertNull(run.total)
                assertNull(run.sealKeyId)
                assertEquals(PseudonymizationRunStatus.COMPLETED, run.status)
            }
        }
    }

    private fun ProtectedValuesFixture.list() =
        app.pseudonymizationRuns.list(caller.copy(permissions = setOf("runs")), null, null).items
            .filter { it.kind == PseudonymizationRunKind.PURGE_KEY_FORMS }

    private fun forms(w: ProtectedValuesFixture, key: String, database: String = url) =
        DriverManager.getConnection(database).use { admin ->
            val tables = listOf("pfm_$suffix", "pfv_$suffix")
            tables.flatMap { table ->
                admin.prepareStatement("SELECT form FROM $table WHERE tenant_id = ? AND key_id = ?").use { query ->
                    query.setString(1, w.tenant.value)
                    query.setString(2, key)
                    query.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
                }
            }.sorted()
        }
}
