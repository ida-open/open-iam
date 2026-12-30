package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.KeyPurpose.MAC
import io.github.pt9912.openiam.blf.api.KeyPurpose.VAULT
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymizationRunKind
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus.COMPLETED
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus.PENDING
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus.QUARANTINED
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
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
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/** Die Instanzen teilen einen PostgreSQL-Bestand. Der Schlüsselprovider kann je Instanz einen anderen Stand melden. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class PseudonymRekeyDurchstichTest {
    private lateinit var url: String
    private lateinit var backup: String
    private val marker = "klarsicht-pruefwert-740"

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("pseudonym_rekey", Referenzschema.registry(registry), work)
        ProtectedValuesFixture.install(url)
        backup = createProbeDatabase("rekey_backup", "pseudonym_rekey")
    }

    private fun scenario(name: String, test: ProtectedValuesFixture.() -> Unit) =
        ProtectedValuesFixture(url, name).use { w ->
            val outputs = recordOutputs { w.test() }
            assertFalse(outputs.any { marker in it })
            assertFalse(w.logs.any { marker in it.toString() })
            assertFalse(w.signals().any { marker in it.toString() })
            assertFalse(w.rows().values.flatten().any { marker in it })
        }

    private fun ProtectedValuesFixture.select(attribute: String, on: Basiskomposition = app) =
        selectByText(attribute, marker, on)

    private fun ProtectedValuesFixture.introduce(id: String, purpose: KeyPurpose, seconds: Long = 1) =
        stand.introduce(tenant, id, purpose, 256, NOW.plusSeconds(seconds))

    private fun ProtectedValuesFixture.pin() = runsOf().single { it.attributeId == "pin" }

    private fun ProtectedValuesFixture.attempts() = position().first

    private fun ProtectedValuesFixture.position() = DriverManager.getConnection(url).use { db ->
        val sql = "SELECT attempts, cursor FROM blf_pseudonymization_run WHERE tenant_id = ? AND attribute_id = 'pin'"
        db.prepareStatement(sql).use {
            it.setString(1, tenant.value)
            it.executeQuery().use { rows ->
                check(rows.next())
                val position = rows.getInt(1) to rows.getString(2)
                check(!rows.next())
                position
            }
        }
    }

    private fun ProtectedValuesFixture.vaultRows() = rows().filterKeys { it.startsWith("blf_vault.") }

    /**
     * C1 · Während die erste Transaktion den Eintrag hält, blockiert die zweite an derselben Bindung.
     * @spec SPEC-236 Nr. 8 j)
     * @spec SPEC-241 Nr. 2 b)
     * @spec LH-FA-33 c) Umstellung des Zusatzwissens bei konkurrierender Anlage desselben Werts
     */
    @Test
    fun `Gruppe und Anlage warten in beiden Reihenfolgen auf den gebundenen Eintrag`() {
        for (writerFirst in listOf(true, false)) scenario("rekey-binding-$writerFirst") {
            val first = create("pin" to marker)
            step()
            introduce("mac-2", MAC)
            introduce("vault-2", VAULT)
            reconcile()
            pinFirst()
            observed({ _, sql ->
                if ("get_entry_for_update" in sql) throw SQLException("Bindung unterbrochen", "08000")
            }) { step() }
            assertEquals(PENDING, pin().status)
            assertEquals(1, attempts())
            now = now.plusSeconds(301)
            replica(keys).use { other ->
                var bound = false
                val migrate = {
                    observed({ _, sql ->
                        if ("get_entry_for_update" in sql) bound = true
                        if ("reseal_entry" in sql) assertTrue(bound)
                    }) { step() }
                }
                val second = if (writerFirst) {
                    val (next, waiting) = heldAtCommit({ create("pin" to marker, on = other) }) {
                        concurrently { migrate() }.also { awaitBlocked() }
                    }
                    waiting.get(30, TimeUnit.SECONDS)
                    next
                } else {
                    val (_, waiting) = heldAtCommit({ step() }, Regex("reseal_entry")) {
                        concurrently { create("pin" to marker, on = other) }.also { awaitBlocked() }
                    }
                    waiting.get(30, TimeUnit.SECONDS)
                }
                assertEquals(form(first, "pin"), form(second, "pin"))
                val entry = checkNotNull(entry(first, "pin"))
                assertEquals("vault-2", entry.sealKeyId)
                assertEquals(2L, entry.refCount)
                assertEquals(setOf("mac-1", "mac-2"), entry.lookups.map { it.keyId }.toSet())
                assertEquals(COMPLETED, pin().status)
            }
        }
    }

    /**
     * C3 · Das erste Replikat verliert die Übernahme vor dem Zugriff auf den ersten Eintrag der zweiten Gruppe.
     * @spec SPEC-241 Nr. 2 a), b), e)
     * @spec SPEC-239 Nr. 7
     * @spec SPEC-213
     * @spec LH-FA-33 Boundary (Wechsel des Schlüssels, rückführbar) · unveränderte Historie und Fortsetzung
     */
    @Test
    fun `die Übernahme wahrt alle Versionen und schreibt den Fortschritt nur einmal`() = scenario("rekey-fence") {
        val ids = (1..5).map { create("pin" to "zuvor-$it") }.sortedBy(UUID::toString)
        ids.forEachIndexed { index, id -> update(id, "pin" to if (index < 2) marker else "danach-$index") }
        val before = ids.associateWith { id -> app.unitOfWork.execute(scope) { objects.versions(it, tenant, TYPE, id) } }
        step()
        introduce("vault-2", VAULT)
        reconcile()
        pinFirst()
        replica(keys, batchSize = 2).use { holder ->
            replica(keys, batchSize = 2).use { other ->
                var changes = 0
                observed({ _, sql -> if ("reseal_entry" in sql) changes++ }) { step(holder) }
                assertEquals(3, changes)
                assertEquals(2L, pin().processed)
                assertEquals(5L, pin().total)
                val first = checkNotNull(entry(ids.first(), "pin"))
                var taken = false
                val stale = observed({ _, sql ->
                    if (!taken && "get_entry_for_update" in sql) {
                        taken = true
                        now = now.plusSeconds(301)
                        step(other)
                        assertEquals(4L, pin().processed)
                    }
                }) { step(holder) }
                assertTrue(taken)
                assertEquals(0, stale.processed)
                assertEquals(4L, pin().processed)
                assertEquals(5L, pin().total)
                finish(other)
                assertTrue(first.sealed.contentEquals(checkNotNull(entry(ids.first(), "pin")).sealed))
            }
        }
        assertEquals(COMPLETED, pin().status)
        assertEquals(5L, pin().processed)
        assertEquals(listOf(5L), grantEvents().map { it.reidentification?.objectCount })
        for ((id, versions) in before) {
            assertEquals(versions, app.unitOfWork.execute(scope) { objects.versions(it, tenant, TYPE, id) })
            for (version in versions) {
                val form = (version.properties.getValue("pin") as PseudonymizedValue).form
                assertEquals("vault-2", entry("pin", form)?.sealKeyId)
            }
        }
    }

    /**
     * C8 · Die eindeutige und die nicht eindeutige Spalte werden getrennt geprüft.
     * @spec PSEUDO-E2E-014 stabil, Auswahl und Eindeutigkeit
     * @spec SPEC-241 Nr. 3
     * @spec LH-FA-33 Boundary (Wechsel des Schlüssels, stabil) · Auswahl und Eindeutigkeit vor und nach Vernichtung
     */
    @Test
    fun `mit dem alten Suchschlüssel endet die frühere Auswahl und Eindeutigkeit`() = scenario("rekey-stable") {
        val first = create("mail" to marker, "nick" to marker)
        val old = form(first, "nick")
        step()
        introduce("mac-2", MAC)
        val stale = AbweichendeSicht(stand).apply { active = mapOf(MAC to "mac-1") }
        replica(stale).use { other ->
            assertEquals(ErrorCode.UNIQUENESS_VIOLATED, code { create("mail" to marker) })
            race("mail", marker, other, app, 0)
            race("mail", "fresh-$marker", other, app, 1)
        }
        val third = create("nick" to marker)
        val newer = form(third, "nick")
        assertTrue(newer.startsWith("D1.mac-2."))
        assertTrue(old.startsWith("D1.mac-1."))
        assertEquals(setOf(first, third), byForms("nick", listOf(EqualityForm("mac-1", old))).toSet())
        assertEquals(listOf(third), byForms("nick", listOf(EqualityForm("mac-2", newer))))
        assertEquals(setOf(first, third), select("nick"))
        reconcile()
        finish()
        val destroyed = AbweichendeSicht(stand).apply {
            shown = { if (it.keyId == "mac-1") it.copy(destroyedAt = NOW) else it }
        }
        replica(destroyed).use { other ->
            finish(other)
            val purges = runsOf().filter { it.kind == PseudonymizationRunKind.PURGE_KEY_FORMS }
            assertEquals(setOf("mail", "nick"), purges.map { it.attributeId }.toSet())
            assertTrue(purges.all { it.status == COMPLETED && it.destroyedKeyId == "mac-1" && it.total == null })
            assertEquals(setOf(third), select("nick", other))
            for (name in listOf("nick", "mail")) for (prefix in listOf("pfm", "pfv")) {
                val table = "${prefix}_${Sha256.hex("$TYPE.$name").take(16)}"
                DriverManager.getConnection(url).use { db ->
                    db.prepareStatement("SELECT count(*) FROM $table WHERE tenant_id = ? AND key_id = 'mac-1'").use {
                        it.setString(1, tenant.value)
                        it.executeQuery().use { rows -> check(rows.next()); assertEquals(0, rows.getInt(1)) }
                    }
                }
            }
            create("mail" to marker, on = other)
        }
    }

    private fun ProtectedValuesFixture.race(
        attribute: String, text: String, a: Basiskomposition, b: Basiskomposition, expected: Int,
    ): List<UUID> {
        val start = CyclicBarrier(2)
        val tasks = listOf(a, b).map { instance ->
            concurrently {
                start.await(30, TimeUnit.SECONDS)
                try {
                    create(attribute to text, on = instance)
                } catch (failure: BlfException) {
                    assertEquals(ErrorCode.UNIQUENESS_VIOLATED, failure.code)
                    null
                }
            }
        }
        val successes = tasks.mapNotNull { it.get(30, TimeUnit.SECONDS) }
        assertEquals(expected, successes.size)
        return successes
    }

    private fun ProtectedValuesFixture.concurrentWrites(text: String, a: Basiskomposition, b: Basiskomposition) {
        val (one, pending) = heldAtCommit({ create("pin" to text, on = a) }) {
            concurrently { create("pin" to text, on = b) }.also { awaitBlocked() }
        }
        val two = pending.get(30, TimeUnit.SECONDS)
        assertEquals(form(one, "pin"), form(two, "pin"))
        assertEquals(2L, entry(one, "pin")?.refCount)
        race("phone", text, a, b, 1)
    }

    /**
     * C9 · Vor und während des Laufs legen beide Instanzen gleichzeitig denselben neuen Wert an.
     * Die Instanz mit dem früheren aktiven MAC-Schlüssel schreibt während des Laufs auch den bekannten Wert.
     * @spec PSEUDO-E2E-014 rückführbar, gleicher und neuer Wert
     * @spec SPEC-241 Nr. 3
     * @spec LH-FA-33 Boundary (gleichzeitige Anlage beim Schlüsselwechsel, rückführbar) · MAC mit und ohne Eindeutigkeit
     */
    @Test
    fun `die Anlagen unter beiden aktiven Schlüsseln teilen ein Token auch während des Laufs`() {
        for (oldFirst in listOf(true, false)) scenario("rekey-token-$oldFirst") {
            val first = create("pin" to marker, "phone" to marker)
            step()
            introduce("mac-2", MAC)
            val stale = AbweichendeSicht(stand).apply { active = mapOf(MAC to "mac-1") }
            replica(stale).use { other ->
                val a = if (oldFirst) other else app
                val b = if (oldFirst) app else other
                assertEquals(ErrorCode.UNIQUENESS_VIOLATED, code { create("phone" to marker, on = a) })
                val next = create("pin" to marker, on = a)
                assertEquals(form(first, "pin"), form(next, "pin"))
                concurrentWrites("fresh-$marker", a, b)
                reconcile()
                replica(keys, batchSize = 1).use { small ->
                    pinFirst()
                    step(small)
                    assertEquals(PseudonymizationRunStatus.RUNNING, pin().status)
                    concurrentWrites("running-$marker", a, b)
                    val during = create("pin" to marker, on = other)
                    assertEquals(form(first, "pin"), form(during, "pin"))
                    assertEquals(ErrorCode.UNIQUENESS_VIOLATED, code { create("phone" to marker, on = other) })
                    finish(small)
                    assertEquals(3L, entry(first, "pin")?.refCount)
                    assertEquals(setOf(first, next, during), select("pin"))
                }
            }
        }
    }

    private fun ProtectedValuesFixture.checkSelectionOnB(first: UUID, stable: UUID, purpose: KeyPurpose): UUID {
        assertEquals(setOf(first), select("pin"))
        assertEquals(setOf(first, stable), select("nick"))
        val copy = create("pin" to marker, "nick" to marker)
        assertEquals(form(first, "pin"), form(copy, "pin"))
        assertEquals(form(stable, "nick"), form(copy, "nick"))
        val expectedKey = if (purpose == MAC) "mac-2" else "mac-1"
        assertTrue(form(copy, "nick").startsWith("D1.$expectedKey."))
        assertEquals(setOf(first, copy), select("pin"))
        assertEquals(setOf(first, stable, copy), select("nick"))
        return copy
    }

    private fun ProtectedValuesFixture.checkResumed(
        purpose: KeyPurpose, first: UUID, second: UUID, stable: UUID, copy: UUID,
    ) {
        assertEquals(0, attempts())
        assertNull(position().second)
        assertEquals(PENDING, pin().status)
        finish()
        val ids = listOf(first, second, stable, copy)
        val completed = pin()
        assertEquals(COMPLETED, completed.status)
        assertEquals(ids.size.toLong(), completed.processed)
        assertEquals(completed.processed, completed.total)
        assertEquals(0L, completed.unreadable)
        assertEquals(ids.maxOf { it.toString() }, position().second)
        assertEquals(form(first, "pin"), form(copy, "pin"))
        val seal = if (purpose == VAULT) "vault-2" else "vault-1"
        val macs = if (purpose == MAC) listOf("mac-1", "mac-2") else listOf("mac-1")
        for ((id, text) in listOf(first to marker, second to "earlier", copy to marker)) {
            val current = checkNotNull(entry(id, "pin"))
            assertEquals(seal, current.sealKeyId)
            assertEquals(macs, current.lookups.map { it.keyId }.sorted())
            assertEquals(if (id == second) 1L else 2L, current.refCount)
            assertEquals(ClearValue(text), recover(id, "pin"))
        }
        val after = vaultRows()
        assertEquals(2, after.getValue("blf_vault.blf_vault_entry").size)
        assertEquals(2 * macs.size, after.getValue("blf_vault.blf_vault_lookup").size)
    }

    /**
     * C10 und M1 · Der Abgleich auf B erkennt den Wechsel, A sieht ihn nicht und kann keine Gruppe abschließen.
     * @spec PSEUDO-E2E-014 Einführung, Auswahl und Gruppe bei fehlendem Schlüssel
     * @spec SPEC-236 Nr. 5
     * @spec SPEC-241 Nr. 2 b)
     * @spec LH-FA-33 Negative (neuer Schlüssel fehlt einer Instanz) · Lauf, Auswahl und Anlage
     * @spec LH-RB-12 · gespeicherte Zeilen und Ausgaben während der Umstellung
     */
    @Test
    fun `fehlende Schlüssel zählen und verhindern die Gruppe ohne die Auswahl der zweiten Instanz zu ändern`() {
        for (purpose in listOf(MAC, VAULT)) scenario("rekey-missing-${purpose.name.lowercase()}") {
            val first = create("nick" to marker, "pin" to marker)
            step()
            val old = if (purpose == MAC) "mac-1" else "vault-1"
            val next = if (purpose == MAC) "mac-2" else "vault-2"
            introduce(next, purpose)
            val view = AbweichendeSicht(stand).apply { active = mapOf(purpose to old) }
            replica(view).use { a ->
                reconcile(a)
                assertNull(recorded().single { it.keyId == next }.activatedAt)
                view.shown = { it.takeIf { key -> key.keyId != next } }
                val second = create("nick" to "earlier", "pin" to "earlier", on = a)
                reconcile()
                assertTrue(recorded().single { it.keyId == next }.activatedAt != null)
                pinFirst()
                val stable = create("nick" to marker)
                val original = pin()
                val cursor = position().second
                assertNull(cursor)
                val before = vaultRows()
                assertEquals(2, before.getValue("blf_vault.blf_vault_entry").size)
                assertTrue(before.getValue("blf_vault.blf_vault_lookup").size >= 2)
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { create("pin" to marker, on = a) })
                if (purpose == MAC) {
                    assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { select("nick", a) })
                    assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { select("pin", a) })
                    view.shown = { it }
                    step(a)
                    assertEquals(0 to cursor, position())
                    assertEquals(before, vaultRows())
                    assertEquals(original, pin())
                    now = now.plusSeconds(60)
                    view.shown = { it.takeIf { key -> key.keyId != next } }
                }
                repeat(8) { i ->
                    step(a)
                    assertEquals(i + 1 to cursor, position())
                    assertEquals(original.copy(status = if (i == 7) QUARANTINED else PENDING), pin())
                    assertEquals(before, vaultRows())
                    now = now.plusSeconds(301)
                }
                val last = app.unitOfWork.execute(scope) { tx ->
                    app.auditChain.records(tx, scope, null, 1000).map { it.event.draft }
                        .single { it.objectRef.id == original.runId.toString() && it.outcome == "QUARANTINED" }
                }
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE.name, last.reasonCode)
                val copy = checkSelectionOnB(first, stable, purpose)
                app.pseudonymizationRuns.resume(caller.copy(permissions = setOf("runs")), original.runId, "reopen")
                checkResumed(purpose, first, second, stable, copy)
            }
        }
    }

    /**
     * C10 · Eine Instanz sieht den Wechsel der Siegelzeile, der aktive Suchschlüssel fehlt ihr weiterhin.
     * @spec LH-FA-33 Negative (neuer Schlüssel fehlt einer Instanz) · Versuch zählt beim Wechsel der Siegelzeile
     * @spec PSEUDO-E2E-014 Gruppe aus dem Wechsel des Tresorschlüssels
     * @spec SPEC-241 Nr. 2 b)
     */
    @Test
    fun `der aktivierte MAC-Schlüssel ist auch beim Wechsel der Siegelzeile erforderlich`() = scenario("rekey-both") {
        create("pin" to marker)
        step()
        introduce("mac-2", MAC)
        introduce("vault-2", VAULT)
        reconcile()
        pinFirst()
        val missing = AbweichendeSicht(stand).apply {
            active = mapOf(MAC to "mac-1")
            shown = { it.takeUnless { key -> key.keyId == "mac-2" } }
        }
        replica(missing).use { a ->
            step(a)
            assertEquals(1, attempts())
            assertEquals("vault-2", pin().sealKeyId)
            assertEquals(PENDING, pin().status)
            assertNull(pin().total)
        }
    }

    private fun ProtectedValuesFixture.checkHistory(on: Basiskomposition, vararg states: Pair<String, Int>) {
        val runs = runsOf(on).filter { it.kind == PseudonymizationRunKind.REKEY_VAULT }
        assertEquals(states.toMap(), runs.groupingBy { it.sealKeyId }.eachCount())
        for ((key, count) in states) {
            val group = runs.filter { it.sealKeyId == key }
            val attributes = group.groupingBy { it.attributeId }.eachCount()
            assertEquals(mapOf("phone" to count / 2, "pin" to count / 2), attributes)
        }
    }

    private fun ProtectedValuesFixture.failUntilQuarantined(instance: Basiskomposition, runId: UUID) {
        repeat(9) {
            if (runsOf().any { it.status == PENDING }) {
                observed({ _, sql ->
                    if ("get_entry_for_update" in sql && runsOf().single { it.runId == runId }.status ==
                        PseudonymizationRunStatus.RUNNING) throw SQLException("Tresor", "08000")
                }) { step(instance) }
                now = now.plusSeconds(301)
            }
        }
    }

    /**
     * C11 · Die Aufträge je Schlüssel belegen den Wechsel, auch wenn später ein anderer Schlüssel aktiv ist.
     * @spec PSEUDO-E2E-020 a) bis g)
     * @spec SPEC-242 Scanner
     * @spec LH-QA-33 Rückführung nach der Vernichtung in der Basiskomposition
     * @spec SEC-116
     * @spec SPEC-241 Nr. 3
     * @spec SPEC-484 Nr. 3
     * @spec LH-FA-33 Boundary (Vernichtung nach dem Wechsel) · veraltete Anlage abgewiesen, Bestand rückführbar
     */
    @Test
    fun `die Laufansicht weist den frühesten abgeschlossenen Wechsel je Tresorschlüssel aus`() = scannedRekey(url, "rekey-line") { scan ->
        val objects = listOf(marker, "$marker-zwei").associateWith { text ->
            scan.create(mapOf("phone" to text, "pin" to text))
        }
        step()
        introduce("vault-2", VAULT)
        introduce("vault-3", VAULT, 2)
        introduce("mac-2", MAC)
        val aKeys = AbweichendeSicht(stand).apply { active = mapOf(VAULT to "vault-2") }
        val bKeys = AbweichendeSicht(stand).apply { active = mapOf(VAULT to "vault-1") }
        replica(aKeys).use { a ->
            replica(bKeys).use { b ->
                finish(b)
                checkHistory(b, "vault-1" to 2)
                assertTrue(runsOf().all { it.status == COMPLETED })
                reconcile(a)
                checkHistory(b, "vault-1" to 2, "vault-2" to 2)
                assertTrue(runsOf().filter { it.sealKeyId == "vault-2" }.all { it.status == PENDING })
                val stale = assertThrows<BlfException> { create("pin" to marker, on = b) }
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, stale.code)
                scan.error(stale)
                val y = runsOf().single { it.attributeId == "pin" && it.sealKeyId == "vault-2" }
                failUntilQuarantined(a, y.runId)
                assertEquals(QUARANTINED, runsOf().single { it.runId == y.runId }.status)
                assertTrue(runsOf().filterNot { it.runId == y.runId }.all { it.status == COMPLETED })
                a.pseudonymizationRuns.resume(caller.copy(permissions = setOf("runs")), y.runId, "again")
                finish(a)
                assertTrue(runsOf().all { it.status == COMPLETED })
                bKeys.active = aKeys.active
                introduce("mac-3", MAC, 2)
                reconcile(b)
                finish(b)
                checkHistory(b, "vault-1" to 2, "vault-2" to 4)
                assertTrue(runsOf().all { it.status == COMPLETED })
                aKeys.active = emptyMap()
                reconcile(a)
                checkHistory(b, "vault-1" to 2, "vault-2" to 4, "vault-3" to 2)
                assertTrue(runsOf().filter { it.sealKeyId == "vault-3" }.all { it.status == PENDING })
                finish(a)
                assertTrue(runsOf().all { it.status == COMPLETED })
                aKeys.shown = { if (it.keyId in setOf("mac-1", "vault-1", "vault-2")) it.copy(destroyedAt = now) else it }
                reconcile(a)
                finish(a)
                val purges = runsOf(a).filter { it.kind == PseudonymizationRunKind.PURGE_KEY_FORMS }
                assertEquals(2, purges.size)
                assertTrue(purges.all { it.sealKeyId == null && it.total == null && it.destroyedKeyId == "mac-1" })
                for ((text, id) in objects) for (attribute in listOf("phone", "pin")) {
                    assertEquals(ClearValue(text), recover(id, attribute, a))
                    assertEquals("vault-3", entry(id, attribute)?.sealKeyId)
                }
            }
        }
    }

    /**
     * C19 · Der erste Abgleich nach dem Restore sieht sowohl die Vernichtung als auch den späteren Schlüssel.
     * @spec PSEUDO-E2E-012 Teil VAULT
     * @spec SPEC-240 Nr. 3
     * @spec SPEC-241 Nr. 2 f)
     * @spec SPEC-484 Nr. 3
     * @spec LH-FA-33 a) Keine Rückführung unter dem nach Sicherung vernichteten Siegelschlüssel
     */
    @Test
    fun `der Restore zählt unlesbare Objekte und die übrigen bleiben rückführbar`() {
        ProtectedValuesFixture(backup, "rekey-restore").use { w ->
            with(w) {
                val first = create("pin" to marker)
                val second = create("pin" to marker)
                step()
                assertEquals("vault-1", sealKeyId())
                app.close()
                val restored = createProbeDatabase("rekey_restored", "rekey_backup")
                val notice = RestoreNotice("rekey-copy", NOW, mapOf(tenant.value to 0L), 0L)
                introduce("vault-2", VAULT)
                val lost = AbweichendeSicht(stand).apply {
                    shown = { if (it.keyId == "vault-1") it.copy(destroyedAt = NOW) else it }
                }
                replica(lost, destination = restored, notice = notice).use { other ->
                    reconcile(other)
                    val fresh = create("pin" to "frisch", on = other)
                    finish(other)
                    val runs = runsOf(other)
                    assertEquals(2, runs.size)
                    assertTrue(runs.all { it.sealKeyId == "vault-2" && it.status == COMPLETED && it.total == 3L })
                    assertEquals(mapOf("pin" to 2L, "phone" to 0L), runs.associate { it.attributeId to it.unreadable })
                    for (id in listOf(first, second)) {
                        assertEquals(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, code { recover(id, "pin", other) })
                    }
                    assertEquals(ClearValue("frisch"), recover(fresh, "pin", other))
                }
            }
        }
    }

    /**
     * C21 · Ausfall und Siegelungsgrenze treffen die Mutation, die Kompromittierung löst die Umsiegelung aus.
     * @spec SEC-25 a) bis d)
     * @spec SPEC-236 Nr. 5 und 8
     * @spec SPEC-246
     * @spec SPEC-241 Nr. 2 f)
     * @spec LH-RB-12 · Kein Klartext im Speicherbestand oder in der Ausgabe
     */
    @Test
    fun `Schlüsselausfall Grenze und Tresorausfall lassen keinen Schreibrest und die Kette bleibt prüfbar`() =
        scenario("rekey-failures") {
            val first = create("pin" to marker, "phone" to marker, "nick" to marker)
            step()
            val before = rows()
            keys.failing = "keys"
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { create("pin" to "neu-$marker") })
            keys.failing = null
            assertEquals(before, rows())
            val capped = object : PseudonymKeyProvider by stand {
                override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray =
                    throw IllegalStateException("Siegelungsgrenze")
            }
            replica(capped).use { other ->
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code { create("pin" to "neu-$marker", on = other) })
            }
            assertEquals(before, rows())
            val persistence = code {
                observed({ _, sql ->
                    if ("insert_entry" in sql) throw SQLException("Tresor", "08000")
                }) { create("pin" to "neu-$marker") }
            }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, persistence)
            assertEquals(before, rows())
            stand.compromise(tenant, "vault-1", NOW)
            introduce("vault-2", VAULT)
            reconcile()
            finish()
            assertTrue("vault-1 COMPROMISED" in keyEvents())
            for (name in listOf("phone", "pin")) {
                assertEquals("vault-2", entry(first, name)?.sealKeyId)
                assertEquals(ClearValue(marker), recover(first, name))
            }
            introduce("mac-2", MAC)
            val lost = AbweichendeSicht(stand).apply {
                shown = { if (it.keyId in setOf("vault-2", "mac-1")) it.copy(destroyedAt = NOW) else it }
            }
            replica(lost).use { other ->
                assertTrue(select("nick", other).isEmpty())
                assertEquals(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, code { recover(first, "pin", other) })
            }
            val snapshot = PostgresUnitOfWork.readOnlySnapshot { DriverManager.getConnection(url) }
            val verifier = StoredAuditVerifier(
                snapshot, app.auditChain, app.tenants, FixturePublicAuditKeys(), Basiskomposition.INSTALLATION_ID,
            ) { true }
            val result = verifier.verifyChain(tenant, null)
            assertEquals(VerificationResult.OK, result.result)
            assertTrue(result.checkedToAuditId != null)
        }
}

internal fun ProtectedValuesFixture.step(instance: Basiskomposition = app) =
    checkNotNull(instance.pseudonymizationWork).runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(tenant))
        .also { exportSignals() }

internal fun ProtectedValuesFixture.finish(instance: Basiskomposition = app) {
    repeat(40) { if (!step(instance).more) return }
    error("Der Worker meldet weiter Arbeit")
}

internal fun ProtectedValuesFixture.reconcile(instance: Basiskomposition = app) {
    now = now.plusSeconds(60)
    val result = beforeClaim { step(instance) }
    assertEquals(1, result.processed)
    assertTrue(result.more)
}

internal fun ProtectedValuesFixture.runsOf(instance: Basiskomposition = app): List<PseudonymizationRunView> {
    val operator = caller.copy(permissions = setOf("runs"))
    val port = instance.pseudonymizationRuns
    return port.list(operator, null, null).items.onEach { assertEquals(it, port.read(operator, it.runId)) }
}

internal fun ProtectedValuesFixture.selectByText(attribute: String, text: String, on: Basiskomposition = app): Set<UUID> {
    val actor = caller.copy(permissions = setOf("write", "query"))
    val query = AttributeQuery(tenant, TYPE, attribute, TypedValue.Text(text), AddressUse.NONE, null, null,
        checkNotNull(registry.snapshot(TYPE)).version, actor.correlationId)
    return on.selection.findByAttribute(actor, query).items.map { it.id }.toSet()
}

internal fun ProtectedValuesFixture.recover(id: UUID, attribute: String, on: Basiskomposition = app): ClearValue {
    val from = caller.copy(principalId = "a", permissions = setOf("ask", "readValues"))
    val by = caller.copy(principalId = "b", permissions = setOf("approve"))
    val port = on.reidentification
    val grant = port.request(from, TYPE, id, listOf(attribute), ReidentificationPurpose.DATA_SUBJECT_REQUEST,
        UUID.randomUUID().toString())
    port.decide(by, grant, GrantDecision.APPROVE, UUID.randomUUID().toString())
    return port.execute(from, grant).values.getValue(attribute).also { exportSignals() }
}
