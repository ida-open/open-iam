package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.KeyPurpose.MAC
import io.github.pt9912.openiam.blf.api.KeyPurpose.VAULT
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.NOW
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.WRITE
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.registry
import java.nio.file.Path
import java.sql.SQLException
import java.time.Duration
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Abgleich des Schlüsselbestands in der Basiskomposition gegen PostgreSQL: gleichzeitige und abgebrochene Abgleiche,
 * mehrere Instanzen mit verschiedenen Sichten und der Worker. Die Läufe entstehen in `PENDING` und bleiben dort. Je
 * Fall ein eigener Mandant.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class PseudonymSchluesselabgleichDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("pseudonym_reconciliation", Referenzschema.registry(registry), work)
        ProtectedValuesFixture.install(url)
    }

    private fun world(name: String, test: (ProtectedValuesFixture) -> Unit) =
        ProtectedValuesFixture(url, name).use(test)

    /**
     * Zwei Instanzen gleichen denselben Wechsel ab: Die zweite wartet auf die erste und findet danach nichts mehr. Je
     * Schlüssel steht ein Datensatz, je Änderung ein Ereignis und je Attribut ein Lauf, bei der ersten Erfassung und
     * beim Wechsel.
     *
     * @spec SPEC-236 Nr. 4 a)
     * @spec SPEC-236 Nr. 4 c)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `zwei gleichzeitige Abgleiche erfassen je Änderung einmal`() = world("abgleich-zugleich") { world ->
        world.replica(world.keys).use { other ->
            simultaneous(world, world.app, other)
            assertEquals(FIRST_EVENTS, world.keyEvents())
            assertEquals(emptyList<String>(), world.runs())
            world.next(MAC, "mac-1", "mac-2")
            world.next(VAULT, "vault-1", "vault-2")
            simultaneous(world, world.app, other)
        }
        val changes = listOf("mac-1 RETIRED", "mac-2 INTRODUCED", "vault-1 RETIRED", "vault-2 INTRODUCED")
        assertEquals(FIRST_EVENTS + changes, world.keyEvents())
        assertEquals(mapOf("mac-1" to 2L, "mac-2" to 1L, "vault-1" to 2L, "vault-2" to 1L),
            world.recorded().associate { it.keyId to it.version })
        assertEquals("vault-2", world.sealKeyId())
        assertEquals(rekey("vault-2"), world.runs())
    }

    /**
     * Scheitert nach irgendeinem Schreiben des Abgleichs die nächste Anweisung oder der Commit, bleibt jede Zeile des
     * Mandanten unverändert, auch Läufe und Ereignisse; der Abgleich bleibt fällig und erfasst danach alles.
     *
     * @spec SPEC-236 Nr. 4 c)
     */
    @Test
    fun `ein Abbruch nach jedem Schreiben hinterlässt weder Stand noch Ereignis noch Lauf`() =
        world("abgleich-abbruch") { world ->
            reconcile(world, world.app)
            world.next(MAC, "mac-1", "mac-2")
            world.next(VAULT, "vault-1", "vault-2")
            world.now = world.now.plusSeconds(60)
            val before = world.rows()
            var allowed = 0
            while (abortAfter(world, allowed + 1)) {
                allowed++
                assertEquals(before, world.rows(), "nach $allowed Schreiben")
            }
            assertTrue(allowed >= 8) { "Abbrüche: $allowed" }
            assertEquals(rekey("vault-2"), world.runs())
            assertEquals(FIRST_EVENTS.size + 4, world.keyEvents().size)
        }

    /**
     * Beginnt eine andere Transaktion den Löschlauf, während der Abgleich offen ist, wartet sie, bis er festgeschrieben
     * ist; der nächste Abgleich erfasst nichts mehr.
     *
     * @spec SPEC-236 Nr. 4 a)
     */
    @Test
    fun `der Beginn des Löschlaufs wartet auf den offenen Abgleich`() = world("abgleich-loeschlauf") { world ->
        val (first, erasing) = world.heldAtCommit({ reconcile(world, world.app) }) {
            world.concurrently {
                world.tenant { it.copy(state = TenantState.DELETION_PENDING, erasureStartedAt = world.now) }
            }.also { world.awaitBlocked() }
        }
        erasing.get(30, TimeUnit.SECONDS)
        assertEquals(WorkResult(1, false), first)
        assertEquals(FIRST_EVENTS, world.keyEvents())
        world.next(MAC, "mac-1", "mac-2")
        val rows = world.rows()
        assertEquals(WorkResult(0, false), reconcile(world, world.app))
        assertEquals(rows, world.rows())
    }

    /**
     * Nach Widerruf und nach Kompromittierung von `mac-1` gilt die Eindeutigkeit weiter, neue Formen stehen unter
     * `mac-2`, und das neue Objekt ist über die Formen beider Schlüssel zu finden. Nennt die Schlüsselverwaltung den
     * markierten oder einen Schlüssel mit 64 Bit als aktiven oder lässt sie `mac-2` weg, endet eine Mutation ohne
     * Teilzustand. Der Klartext steht in keiner Zeile des Mandanten. Grenze: ohne Gleichheitsauswahl und Regel.
     *
     * @spec PSEUDO-E2E-015
     * @spec SPEC-236 Nr. 3 a)
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `Widerruf und Kompromittierung eines MAC-Schlüssels`() {
        val marks = mapOf<String, (ProtectedValuesFixture) -> Unit>(
            "REVOKED" to { it.stand.revoke(it.tenant, "mac-1", NOW) },
            "COMPROMISED" to { it.stand.compromise(it.tenant, "mac-1", NOW) },
        )
        for ((reason, mark) in marks) world("abgleich-${reason.lowercase()}") { world ->
            val first = world.create("mail" to CANARY, "nick" to CANARY)
            val held = world.form(first, "nick")
            reconcile(world, world.app)
            world.stand.introduce(world.tenant, "mac-2", MAC, 256, NOW.minusSeconds(50))
            mark(world)
            reconcile(world, world.app)
            assertEquals(FIRST_EVENTS + listOf("mac-1 $reason", "mac-2 INTRODUCED"), world.keyEvents())
            assertEquals(rekey("vault-1"), world.runs())

            assertEquals(ErrorCode.UNIQUENESS_VIOLATED, world.code { world.create("mail" to CANARY) })
            val second = world.create("nick" to CANARY)
            val form = world.form(second, "nick")
            assertTrue(form.startsWith("D1.mac-2."), form)
            assertEquals(setOf(first, second), world.byForms("nick", listOf(EqualityForm("mac-1", held))).toSet())
            assertEquals(listOf(second), world.byForms("nick", listOf(EqualityForm("mac-2", form))))

            assertRefusedViews(world)
            for ((table, rows) in world.rows()) assertFalse(rows.any { CANARY in it }, table)
        }
    }

    /** Drei Sichten, mit denen keine Mutation eine Form bildet: markiert, zu kurz und ohne den bekannten `mac-2`. */
    private fun assertRefusedViews(world: ProtectedValuesFixture) {
        val view = AbweichendeSicht(world.stand)
        world.replica(view).use { replica ->
            world.stand.introduce(world.tenant, "mac-short", MAC, 64, NOW.minusSeconds(10))
            world.stand.introduce(world.tenant, "mac-other", MAC, 256, NOW.minusSeconds(90))
            val views = listOf<Triple<String, String, (PseudonymKeyState) -> PseudonymKeyState?>>(
                Triple("markiert", "mac-1") { it },
                Triple("zu kurz", "mac-short") { it },
                Triple("fehlt", "mac-other") { state -> state.takeIf { it.keyId != "mac-2" } },
            )
            for ((what, active, shown) in views) {
                view.active = mapOf(MAC to active)
                view.shown = shown
                val rows = world.rows()
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
                    world.code(what) { world.create("nick" to "neu", on = replica) }, what)
                assertEquals(rows, world.rows(), what)
            }
            view.active = emptyMap()
            view.shown = { it }
            world.create("nick" to "neu", on = replica)
        }
    }

    /**
     * Zwei Instanzen, von denen eine die abgelösten Schlüssel ohne Marke als aktive nennt, gleichen abwechselnd und
     * gleichzeitig ab, für einen aktiven, einen gesperrten und einen vorgemerkten Mandanten: je Änderung genau ein
     * Ereignis; die ältere Sicht ändert Stand und Siegelzeile nicht zurück und legt keinen Lauf an. Ein Abstand von
     * 301 s wird abgewiesen.
     *
     * @spec PSEUDO-E2E-015
     * @spec SPEC-236 Nr. 4 a)
     * @spec SPEC-236 Nr. 4 b)
     * @spec SPEC-495
     */
    @Test
    fun `eine Instanz mit älterer Sicht ändert den Stand in keinem Zustand des Mandanten`() {
        for (state in listOf(TenantState.ACTIVE, TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            world("abgleich-${state.name.lowercase().replace('_', '-')}") { world ->
                val stale = AbweichendeSicht(world.stand).apply {
                    active = mapOf(MAC to "mac-1", VAULT to "vault-1")
                    shown = { it.copy(retiredAt = null) }
                }
                world.replica(stale).use { other -> assertStaleView(world, other, state) }
                val failure = assertThrows<InitializationFailed> {
                    world.replica(world.keys, Duration.ofSeconds(301)).close()
                }
                assertEquals(ErrorCode.PSEUDONYMIZATION_CONFIGURATION_INVALID, failure.code)
            }
        }
    }

    private fun assertStaleView(world: ProtectedValuesFixture, other: Basiskomposition, state: TenantState) {
        world.tenant { it.copy(state = state) }
        val expected = FIRST_EVENTS.toMutableList()
        reconcile(world, world.app)
        world.next(MAC, "mac-1", "mac-2")
        reconcile(world, world.app)
        expected += listOf("mac-1 RETIRED", "mac-2 INTRODUCED")
        assertEquals(expected, world.keyEvents(), "$state")
        assertEquals(rekey("vault-1"), world.runs(), "$state")
        val rows = world.rows()
        for (app in listOf(other, world.app, other)) {
            assertEquals(WorkResult(1, false), reconcile(world, app), "$state")
            assertEquals(rows, world.rows(), "$state")
        }

        world.next(VAULT, "vault-1", "vault-2")
        simultaneous(world, world.app, other)
        expected += listOf("vault-1 RETIRED", "vault-2 INTRODUCED")
        assertEquals(expected, world.keyEvents(), "$state")
        world.next(VAULT, "vault-2", "vault-3")
        simultaneous(world, other, world.app)
        expected += listOf("vault-3 INTRODUCED", "vault-2 RETIRED")
        assertEquals(expected, world.keyEvents(), "$state")
        assertEquals("vault-3", world.sealKeyId(), "$state")
        assertEquals((rekey("vault-1") + rekey("vault-2") + rekey("vault-3")).sorted(), world.runs(), "$state")
    }

    /**
     * Der Worker erfasst den Bestand nach dem Start und einen Schlüsselwechsel im laufenden Betrieb, sobald der Abstand
     * von 60 s abgelaufen ist, eine Nanosekunde davor nicht.
     *
     * @spec SPEC-236 Nr. 4
     * @spec SPEC-495
     */
    @Test
    fun `der Worker gleicht nach dem Start und im Abstand ab`() = world("abgleich-worker") { world ->
        checkNotNull(world.app.pseudonymizationWorker(Duration.ofMillis(5))).start().use { worker ->
            await("erste Erfassung") { world.keyEvents() == FIRST_EVENTS }
            awaitRounds(world)
            world.next(MAC, "mac-1", "mac-2")
            world.now = NOW.plusSeconds(60).minusNanos(1)
            awaitRounds(world)
            assertEquals(FIRST_EVENTS, world.keyEvents())
            world.now = NOW.plusSeconds(60)
            await("Wechsel") { world.runs() == rekey("vault-1") }
            assertEquals(FIRST_EVENTS + listOf("mac-1 RETIRED", "mac-2 INTRODUCED"), world.keyEvents())
            assertEquals(null, worker.lastFailure.get())
        }
    }

    /**
     * Eine Komposition mit einem Abstand von 10 s gleicht nach 10 s erneut ab, eine Nanosekunde davor nicht.
     *
     * @spec SPEC-495
     */
    @Test
    fun `der eingestellte Abstand gilt in der Komposition`() = world("abgleich-abstand") { world ->
        world.replica(world.keys, Duration.ofSeconds(10)).use { app ->
            assertEquals(WorkResult(1, false), run(world, app))
            world.next(MAC, "mac-1", "mac-2")
            world.now = NOW.plusSeconds(10).minusNanos(1)
            assertEquals(WorkResult(0, false), run(world, app))
            assertEquals(FIRST_EVENTS, world.keyEvents())
            world.now = NOW.plusSeconds(10)
            assertEquals(WorkResult(1, false), run(world, app))
            assertEquals(FIRST_EVENTS + listOf("mac-1 RETIRED", "mac-2 INTRODUCED"), world.keyEvents())
        }
    }

    /** Wartet, bis der Worker nach diesem Aufruf mindestens zwei Durchgänge begonnen und einen beendet hat. */
    private fun awaitRounds(world: ProtectedValuesFixture) {
        val tenants = world.app.unitOfWork.execute(TransactionScope.Installation) {
            world.app.tenants.list(it, null).size
        }
        val reads = world.clockReads.get()
        await("Durchgänge") { world.clockReads.get() > reads + 2 * tenants }
    }

    private fun await(what: String, reached: () -> Boolean) {
        val limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(30)
        while (!reached()) {
            check(System.nanoTime() < limit) { "$what nicht erreicht" }
            Thread.sleep(10)
        }
    }

    /** Ein fälliger Abgleich des Mandanten durch [app]. */
    private fun reconcile(world: ProtectedValuesFixture, app: Basiskomposition): WorkResult {
        world.now = world.now.plusSeconds(60)
        return run(world, app)
    }

    private fun run(world: ProtectedValuesFixture, app: Basiskomposition): WorkResult =
        checkNotNull(app.pseudonymizationWork)
            .runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(world.tenant))

    /** Hält den Abgleich von [first] vor dem Commit, bis der von [second] auf ihn wartet. */
    private fun simultaneous(world: ProtectedValuesFixture, first: Basiskomposition, second: Basiskomposition) {
        world.now = world.now.plusSeconds(60)
        val (result, waiting) = world.heldAtCommit({ run(world, first) }) {
            world.concurrently { run(world, second) }.also { world.awaitBlocked() }
        }
        assertEquals(WorkResult(1, false), result)
        assertEquals(WorkResult(1, false), waiting.get(30, TimeUnit.SECONDS))
    }

    /** Ob der Abgleich an der Anweisung oder am Commit nach dem Schreiben Nummer [allowed] abbrach. */
    private fun abortAfter(world: ProtectedValuesFixture, allowed: Int): Boolean {
        var written = 0
        var failed = false
        val failure = runCatching {
            world.observed({ kind, sql ->
                if (written == allowed && !failed && kind != "rollback") {
                    failed = true
                    throw SQLException("Abbruch", "08000")
                }
                if (kind == "prepare" && WRITE.containsMatchIn(sql)) written++
            }) { run(world, world.app) }
        }.exceptionOrNull()
        if (failure != null) {
            assertTrue(failed) { "Scheitert ohne den Abbruch: $failure" }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, (failure as BlfException).code)
        }
        return failed
    }

    /** Führt [next] ein und löst [previous] ab, allein in der Schlüsselverwaltung. */
    private fun ProtectedValuesFixture.next(purpose: KeyPurpose, previous: String, next: String) {
        val at = stand.keyState(tenant, previous).validFrom.plusSeconds(1)
        stand.retire(tenant, previous, at)
        stand.introduce(tenant, next, purpose, 256, at)
    }

    private fun rekey(sealKeyId: String) = listOf("phone", "pin").map { "REKEY_VAULT $it PENDING $sealKeyId" }

    private companion object {
        const val CANARY = "canary-7f3a@example.org"
        val FIRST_EVENTS = listOf("mac-1 INTRODUCED", "vault-1 INTRODUCED")
    }
}

/** Sicht einer Instanz auf [keys]: [shown] je Schlüssel, ohne Ergebnis fehlt er; [active] ersetzt den aktiven. */
private class AbweichendeSicht(private val keys: PseudonymKeyProvider) : PseudonymKeyProvider by keys {
    @Volatile var active: Map<KeyPurpose, String> = emptyMap()
    @Volatile var shown: (PseudonymKeyState) -> PseudonymKeyState? = { it }

    override fun keys(tenantId: TenantId): List<PseudonymKeyState> = keys.keys(tenantId).mapNotNull { shown(it) }

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String =
        active[purpose] ?: keys.activeKeyId(tenantId, purpose)
}
