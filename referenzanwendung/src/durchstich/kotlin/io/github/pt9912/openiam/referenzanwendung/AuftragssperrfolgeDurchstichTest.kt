package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.provisioning.ProvisioningRecords
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

/**
 * Bearbeitung der Aufträge neben Änderungen, Zuweisungen und Sperren des Mandanten an PostgreSQL (SPEC-386 Nr. 6).
 * [Sperrhalt] kann eine Verbindung anhalten. [awaitBlocked] prüft mit `pg_blocking_pids`, wer auf wen wartet.
 * Bei der Sperre vor dem ersten Schreiben und während einer Anlage löst [Speicherziel] die Sperre im Zielaufruf aus.
 * Gleichzeitige Anlage und Entzug stimmen sich über Signale im Speicher ab. Jeder Fall führt eigene Mandanten.
 */
class AuftragssperrfolgeDurchstichTest {
    private val url = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
    private val run = UUID.randomUUID().toString().take(8)
    private val tenant = TenantId("sperrfolge-a-$run")
    private val behind = TenantId("sperrfolge-b-$run")
    private val endpoint = Endpoint("https", "ziel.invalid", 443)
    private val ziel = Speicherziel()
    private val freigabe = Freigabe()
    private val opened = mutableListOf<Basiskomposition>()
    private val bound = mutableListOf<TenantId>()
    private val threads: ExecutorService = Executors.newVirtualThreadPerTaskExecutor()

    @Volatile
    private var now = Instant.parse("2030-01-01T00:00:00Z")
    private val setup = app("vorbereitung")

    @AfterEach
    fun close() {
        threads.shutdownNow()
        opened.forEach(Basiskomposition::close)
    }

    /**
     * @spec SPEC-386 Nr. 6 Paar vor Auftrag: Das Überholen wartet am Paar, das die Übernahme hält
     * @spec SPEC-119 Nr. 3 der überholte Auftrag wirkt nicht im Ziel
     */
    @Test
    fun `die Übernahme hält an, das Überholen wartet am Paar und beide schreiben fest`() {
        val identity = identity(tenant)
        val worker = Sperrhalt(::firstRow).armed()
        val command = Sperrhalt(::firstRow)
        val committed = CountDownLatch(1)
        ziel.onRead = { check(committed.await(LIMIT, TimeUnit.SECONDS)) { "Das Überholen schreibt nicht fest" } }

        val run = work(app(WORKER, worker))
        worker.await()
        val change = threads.submit { rename(app(COMMAND, command), identity).also { committed.countDown() } }
        awaitBlocked(COMMAND, WORKER)
        worker.resume()

        change.get(LIMIT, TimeUnit.SECONDS)
        assertEquals(1, run.get(LIMIT, TimeUnit.SECONDS).processed)
        assertEquals(emptyList<String>(), worker.conflicts + command.conflicts)
        assertEquals(listOf("DISCARDED", "PENDING"), states(tenant))
        onlyNewestReachesTarget(listOf("DISCARDED", "VERIFIED"))
    }

    /** @spec SPEC-386 Nr. 6 Paar vor Auftrag: Die Übernahme wartet am Paar, das das Überholen hält */
    @Test
    fun `das Überholen hält an, die Übernahme wartet am Paar und findet den Auftrag verworfen`() {
        val identity = identity(tenant)
        val worker = Sperrhalt(::firstRow)
        val command = Sperrhalt(::firstRow).armed()

        val change = threads.submit { rename(app(COMMAND, command), identity) }
        command.await()
        val run = work(app(WORKER, worker))
        awaitBlocked(WORKER, COMMAND)
        command.resume()

        change.get(LIMIT, TimeUnit.SECONDS)
        assertEquals(0, run.get(LIMIT, TimeUnit.SECONDS).processed)
        assertEquals(emptyList<String>(), worker.conflicts + command.conflicts)
        assertEquals(listOf("DISCARDED", "PENDING"), states(tenant))
        assertEquals(0, ziel.calls)
        onlyNewestReachesTarget(listOf("DISCARDED", "VERIFIED"))
    }

    /** @spec SPEC-386 Nr. 6 `VERIFIED` mit neuem Konto sperrt den Rechtezähler vor jeder Zeile und hält das Überholen auf */
    @Test
    fun `VERIFIED mit neuem Konto hält an und das Überholen wartet am Rechtezähler`() {
        val identity = identity(tenant)
        val worker = Sperrhalt(::firstRow)
        val command = Sperrhalt(::firstRow)
        ziel.onRead = { if (ziel.writes > 0) worker.armed() }

        val run = work(app(WORKER, worker))
        worker.await()
        val change = threads.submit { rename(app(COMMAND, command), identity) }
        awaitBlocked(COMMAND, WORKER)
        assertFalse(worker.haltedMode == "SHARED", "ein neues Konto verlangt die erhöhende Sperre")
        worker.resume()

        change.get(LIMIT, TimeUnit.SECONDS)
        assertEquals(1, run.get(LIMIT, TimeUnit.SECONDS).processed)
        assertEquals(emptyList<String>(), worker.conflicts + command.conflicts)
        assertEquals(listOf("VERIFIED", "PENDING"), states(tenant))
        assertEquals(1, accounts())
        ziel.onRead = {}
        assertEquals(listOf("VERIFIED", "VERIFIED"), drained())
    }

    /** @spec SPEC-386 Nr. 6 `VERIFIED` mit neuem Konto wartet, bis das Überholen festschreibt */
    @Test
    fun `das Überholen hält an und VERIFIED mit neuem Konto wartet`() {
        val identity = identity(tenant)
        val worker = Sperrhalt(::firstRow)
        val command = Sperrhalt(::firstRow).armed()
        val changer = app(COMMAND, command)
        var change: Future<Unit>? = null
        ziel.onRead = {
            if (ziel.writes > 0 && change == null) {
                change = threads.submit<Unit> { rename(changer, identity) }
                command.await()
            }
        }

        val run = work(app(WORKER, worker))
        command.await()
        awaitBlocked(WORKER, COMMAND)
        assertEquals(listOf("IN_PROGRESS"), states(tenant))
        command.resume()

        assertEquals(1, run.get(LIMIT, TimeUnit.SECONDS).processed)
        checkNotNull(change).get(LIMIT, TimeUnit.SECONDS)
        assertEquals(emptyList<String>(), worker.conflicts + command.conflicts)
        assertEquals(listOf("VERIFIED", "PENDING"), states(tenant))
        assertEquals(1, accounts())
        assertEquals(listOf("VERIFIED", "VERIFIED"), drained())
    }

    /** @spec SPEC-386 Nr. 6 der Worker sperrt den Rechtezähler auch beim Übergang nach `VERIFIED` */
    @Test
    fun `VERIFIED wartet auf eine Transaktion, die den Rechtezähler ausschließlich hält`() {
        identity(tenant)
        val holder = app(HOLDER)
        val held = CountDownLatch(1)
        val release = CountDownLatch(1)
        var holding: Future<Unit>? = null
        ziel.onRead = {
            if (ziel.writes > 0 && holding == null) {
                holding = threads.submit<Unit> {
                    holder.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                        PostgresCounterStore().lock(tx, tenant, CounterKey.Rights, CounterMode.EXCLUSIVE)
                        held.countDown()
                        check(release.await(LIMIT, TimeUnit.SECONDS)) { "Der Rechtezähler wird nicht freigegeben" }
                    }
                }
                check(held.await(LIMIT, TimeUnit.SECONDS)) { "Der Rechtezähler wird nicht gesperrt" }
            }
        }
        val worker = Sperrhalt(::firstRow)

        val run = work(app(WORKER, worker))
        assertTrue(held.await(LIMIT, TimeUnit.SECONDS), "Der Zielaufruf erreicht das Lesen nach dem Schreiben nicht")
        try {
            awaitBlocked(WORKER, HOLDER)
            assertEquals(listOf("IN_PROGRESS"), states(tenant))
        } finally {
            release.countDown()
        }

        assertEquals(1, run.get(LIMIT, TimeUnit.SECONDS).processed)
        checkNotNull(holding).get(LIMIT, TimeUnit.SECONDS)
        assertEquals(emptyList<String>(), worker.conflicts)
        assertEquals(listOf("VERIFIED"), states(tenant))
        assertEquals(1, accounts())
    }

    /**
     * Die Gegenseite sperrt wie das Löschen des Quellobjekts erst das Konto, dann das Paar, unter geteiltem Rechtezähler.
     *
     * @spec SPEC-386 Nr. 6 Objektzeile vor Paar bei unverändertem Konto, der Worker hält an
     */
    @Test
    fun `VERIFIED mit unverändertem Konto hält am Konto an und die Gegenseite wartet dort`() {
        val identity = managedRename()
        val worker = Sperrhalt(::firstRow)
        val other = Sperrhalt(::firstRow)
        ziel.onRead = { worker.armed() }

        val run = work(app(WORKER, worker))
        worker.await()
        assertEquals("SHARED", worker.haltedMode)
        val holder = app(HOLDER, other)
        val locking = threads.submit { accountThenPair(holder, identity) }
        awaitBlocked(HOLDER, WORKER)
        worker.resume()

        locking.get(LIMIT, TimeUnit.SECONDS)
        assertEquals(1, run.get(LIMIT, TimeUnit.SECONDS).processed)
        assertEquals(emptyList<String>(), worker.conflicts + other.conflicts)
        assertEquals(listOf("VERIFIED", "VERIFIED"), states(tenant))
    }

    /** @spec SPEC-386 Nr. 6 Objektzeile vor Paar bei unverändertem Konto, die Gegenseite hält an */
    @Test
    fun `die Gegenseite hält am Konto an und VERIFIED mit unverändertem Konto wartet dort`() {
        val identity = managedRename()
        val worker = Sperrhalt(::firstRow)
        val other = Sperrhalt(::firstRow).armed()
        val holder = app(HOLDER, other)
        var locking: Future<Unit>? = null
        ziel.onRead = {
            if (locking == null) {
                locking = threads.submit<Unit> { accountThenPair(holder, identity) }
                other.await()
            }
        }

        val run = work(app(WORKER, worker))
        other.await()
        awaitBlocked(WORKER, HOLDER)
        other.resume()

        assertEquals(1, run.get(LIMIT, TimeUnit.SECONDS).processed)
        checkNotNull(locking).get(LIMIT, TimeUnit.SECONDS)
        assertEquals(emptyList<String>(), worker.conflicts + other.conflicts)
        assertEquals(listOf("VERIFIED", "VERIFIED"), states(tenant))
    }

    /** @spec SPEC-441 Nr. 2 f) kein Aufruf des Ziels in einer Transaktion */
    @ParameterizedTest
    @EnumSource(Zielpunkt::class)
    fun `ein angehaltener Zielaufruf hält Zuweisung, Aktivierung und Überholen nicht auf`(punkt: Zielpunkt) {
        val identity = identity(tenant)
        val other = app(COMMAND)
        val file = Basiskomposition.anzeigename()
        val stand = other.rules.submit(context(), file, freigabe.nachweis(tenant, file)).stand
        var halted = false
        val halt = {
            if (!halted) {
                halted = true
                noHeldTransaction(WORKER)
                during { assign(other, identity) }
                during { other.rules.activate(context(), stand.packageId, stand.version, stand.digest) }
                during { rename(other, identity) }
                assertEquals(3, states(tenant).size, "alles ist festgeschrieben, der Zielaufruf läuft noch")
            }
        }
        when (punkt) {
            Zielpunkt.LESEN -> ziel.onRead = halt
            Zielpunkt.SCHREIBEN -> ziel.onApply = halt
            Zielpunkt.ANTWORT -> ziel.afterCreate = halt
        }

        val worker = Sperrhalt(::firstRow)
        assertEquals(1, work(app(WORKER, worker)).get(LIMIT * 3, TimeUnit.SECONDS).processed)

        assertTrue(halted)
        assertEquals(emptyList<String>(), worker.conflicts)
        if (punkt != Zielpunkt.ANTWORT) assertEquals(0, ziel.writes, "der überholte Sollzustand wirkt nicht")
        val end = drained()
        assertEquals(listOf("DISCARDED", "VERIFIED"), end.drop(1))
        assertTrue(end.first() == "DISCARDED" || punkt == Zielpunkt.ANTWORT && end.first() == "VERIFIED", "$end")
        assertEquals(1, ziel.users.size)
        assertEquals(setOf("viewer"), ziel.users.values.single().grants.map { it.name }.toSet())
    }

    /** @spec SPEC-441 Nr. 2 f) Gegenprobe: Eine unter dem Namen des Workers gehaltene Transaktion fällt auf */
    @Test
    fun `eine gehaltene Transaktion des Workers scheitert mit Zustand und Abfrage, eine beendete nicht`() {
        DriverManager.getConnection("$url&ApplicationName=$WORKER-$run").use { connection ->
            connection.autoCommit = false
            connection.createStatement().use { it.execute("SELECT 'gehalten'") }

            val failure = assertThrows(AssertionError::class.java) { noHeldTransaction(WORKER, Duration.ofMillis(300)) }
            assertTrue("idle in transaction: SELECT 'gehalten'" in failure.message.orEmpty(), failure.message)

            connection.commit()
            noHeldTransaction(WORKER)
        }
    }

    /** @spec SPEC-301 Nr. 6 a) keine Übernahme im Mandanten, der nach der Auswahl gesperrt wurde */
    @ParameterizedTest
    @EnumSource(TenantState::class, names = ["SUSPENDED", "DELETION_PENDING"])
    fun `nach der Auswahl gesperrt bleibt der Auftrag unberührt und läuft nach dem Aufheben`(state: TenantState) {
        identity(tenant)
        identity(behind)
        val before = rows(tenant)
        val selected = Sperrhalt(
            { sql, mode, values -> mode == null && ORDERS in sql && tenant.value in values }, afterCommit = true,
        ).armed()

        val run = work(app(WORKER, selected), WorkScope.AllTenants)
        selected.await()
        change(setup, tenant, state)
        selected.resume()
        run.get(LIMIT * 3, TimeUnit.SECONDS)

        assertEquals(before, rows(tenant))
        assertEquals(listOf("VERIFIED"), states(behind))
        assertEquals(setOf(mail(behind)), ziel.users.values.map { it.username }.toSet())
        assertEquals(WorkResult(0, false), work(setup).get(LIMIT, TimeUnit.SECONDS))
        change(setup, tenant, TenantState.ACTIVE)
        assertEquals(listOf("VERIFIED"), drained())
        assertEquals(setOf(mail(behind), mail(tenant)), ziel.users.values.map { it.username }.toSet())
    }

    /** @spec SPEC-301 Nr. 6 a) die Übernahme hält die Sperre des Mandanten auf, bis sie festschreibt */
    @Test
    fun `die Sperre des Mandanten wartet auf eine laufende Übernahme`() {
        identity(tenant)
        val worker = Sperrhalt({ sql, mode, _ -> mode != null && "FROM blf_tenant" in sql })
        val claiming = app(WORKER, worker)
        worker.armed()

        val run = work(claiming)
        worker.await()
        val holder = app(HOLDER)
        val locking = threads.submit { change(holder, tenant, TenantState.SUSPENDED) }
        awaitBlocked(HOLDER, WORKER)
        assertEquals(listOf("PENDING"), states(tenant))
        worker.resume()

        locking.get(LIMIT, TimeUnit.SECONDS)
        assertEquals(1, run.get(LIMIT, TimeUnit.SECONDS).processed)
        assertEquals(emptyList<String>(), worker.conflicts)
        assertEquals(
            listOf("1"), query("SELECT lease_version::text FROM iam_provisioning_order WHERE tenant_id = ?", tenant.value),
            "die Übernahme steht vor der Sperre",
        )
        change(setup, tenant, TenantState.ACTIVE)
        assertEquals(listOf("VERIFIED"), drained())
    }

    /**
     * @spec SEC-31 (c) Sperre nach dem Lesen und vor der ersten Schreibfreigabe
     * @spec SPEC-301 Nr. 6 a) (1) der Auftrag wartet und liest bei der Fortsetzung
     * @spec LH-FA-37 Boundary der Mandant ruht während der Sperre
     */
    @ParameterizedTest
    @EnumSource(TenantState::class, names = ["SUSPENDED", "DELETION_PENDING"])
    fun `der erste Schreibaufruf wartet auf das Aufheben`(state: TenantState) {
        ziel.withMarker = false
        identity(tenant)
        lateinit var before: List<String>
        ziel.onApply = {
            before = rows(tenant)
            change(setup, tenant, state)
        }

        assertEquals(1, work(setup).get(LIMIT, TimeUnit.SECONDS).processed)

        assertEquals(before, rows(tenant))
        assertEquals(0, ziel.writes)
        assertEquals(2, ziel.calls)
        assertEquals(1, ziel.stops)
        assertEquals(0, accounts())
        ziel.onApply = {}
        change(setup, tenant, TenantState.ACTIVE)
        assertEquals(listOf("VERIFIED"), drained())
        assertEquals(1, ziel.users.size)
    }

    /**
     * @spec LH-FA-37 Boundary Sperre während einer Anlage ohne Kennzeichen und eines Entzugs
     * @spec SEC-31 (c) die zweite Zuordnung besteht während der Sperre fort
     * @spec SPEC-301 Nr. 6 a) (1) und (2) Aufträge unverändert und gelieferte Kennung am Nachweis
     */
    @ParameterizedTest
    @EnumSource(TenantState::class, names = ["SUSPENDED", "DELETION_PENDING"])
    fun `die Antwort ohne Kennzeichen belegt die Anlage und der zweite Entzug wartet`(state: TenantState) {
        ziel.withMarker = false
        interruptBoth(state, ad = false)
    }

    /**
     * @spec LH-FA-37 Boundary Sperre während einer Anlage und eines Entzugs
     * @spec SEC-31 (c) die zweite Zuordnung besteht während der Sperre fort
     * @spec SPEC-253 Nr. 10 b) Merkmal der Aktivierung nach der Verifikation am Konto
     * @spec SPEC-319 Nr. 6 Das Merkmal bleibt über die erste Anlage hinaus gesetzt
     * @spec SPEC-301 Nr. 6 a) (2) Active Directory hält auch das ausstehende Aktivieren am Paar fest
     */
    @ParameterizedTest
    @EnumSource(TenantState::class, names = ["SUSPENDED", "DELETION_PENDING"])
    fun `das Speicherziel mit Active Directory hält die ausstehende Aktivierung für die Fortsetzung fest`(
        state: TenantState,
    ) {
        ziel.targetType = "active-directory"
        interruptBoth(state, ad = true)
    }

    /** Der erste Worker wartet nach einem Entzug am Ziel, der zweite erhält die Antwort erst während der Sperre. */
    private fun interruptBoth(state: TenantState, ad: Boolean) {
        val subject = identity(tenant)
        assertEquals(listOf("VERIFIED"), drained())
        val existing = ziel.users.values.single()
        existing.grants += TargetGrant("REALM_ROLE", "viewer")
        existing.grants += TargetGrant("GROUP", "/berichte")
        rename(setup, subject)
        val first = CountDownLatch(1)
        val release = CountDownLatch(1)
        ziel.afterRevocation = {
            first.countDown()
            check(release.await(LIMIT * 3, TimeUnit.SECONDS))
        }
        val revocation = work(app(WORKER))
        assertTrue(first.await(LIMIT, TimeUnit.SECONDS))
        val created = createIdentity(tenant, "zweite-anlage", "grace-$run@example.org")
        lateinit var before: List<String>
        var calls = 0
        ziel.afterCreate = {
            before = rows(tenant)
            calls = ziel.calls
            change(setup, tenant, state)
        }
        try {
            assertEquals(1, work(setup).get(LIMIT, TimeUnit.SECONDS).processed)
        } finally {
            release.countDown()
        }
        assertEquals(1, revocation.get(LIMIT, TimeUnit.SECONDS).processed)
        assertEquals(2, states(tenant).count { it == "IN_PROGRESS" })
        assertEquals(before, rows(tenant))
        assertEquals(calls, ziel.calls)
        assertEquals(1, ziel.stops)
        assertEquals(1, existing.grants.size)
        assertEquals(1, accounts())
        val id = ziel.users.keys.single { it != existing.id }
        assertEquals(listOf(id), query(
            "SELECT coalesce(delivered_id, '') FROM iam_account_creation WHERE tenant_id = ? AND object_id = ?",
            tenant.value, created.toString(),
        ))
        assertEquals(listOf(ad.toString()), query(
            "SELECT activation_pending::text FROM iam_target_pair WHERE tenant_id = ? AND subject_id = ?",
            tenant.value, created.toString(),
        ))
        val writes = ziel.writes
        ziel.afterCreate = {}
        change(setup, tenant, TenantState.ACTIVE)
        assertEquals(List(3) { "VERIFIED" }, drained())
        assertTrue(existing.grants.isEmpty())
        assertEquals(writes + 1, ziel.writes)
        assertEquals(setOf(existing.id, id), ziel.users.keys)
        verifiedAccounts(ad, id, created)
    }

    private fun verifiedAccounts(ad: Boolean, id: String, created: UUID) {
        assertEquals(2, accounts())
        val pending = if (ad) "true" else "fehlt"
        assertEquals(List(2) { pending }, query(
            "SELECT coalesce(activation_pending::text, 'fehlt') FROM $ACCOUNTS WHERE tenant_id = ?",
            tenant.value,
        ))
        assertEquals(listOf(id), query(
            "SELECT coalesce(external_id, '') FROM iam_target_pair WHERE tenant_id = ? AND subject_id = ?",
            tenant.value, created.toString(),
        ))
    }

    enum class Zielpunkt { LESEN, SCHREIBEN, ANTWORT }

    private fun app(name: String, probe: Sperrhalt? = null): Basiskomposition = Basiskomposition(
        { DriverManager.getConnection("$url&ApplicationName=$name-$run") },
        clock = Clock { now },
        secrets = SecretProvider { _ -> error("Das Speicherziel liest keine Zugangsdaten") },
        targets = listOf(tenant, behind).map { id ->
            Basiskomposition.keycloak(id, endpoint, targetId = targetId(id)).mit { configured ->
                val objects = configured.mapping.objects.map { it.copy(accountRule = AccountRule(AccountRule.Mode.ALL)) }
                configured.copy(mapping = configured.mapping.copy(objects = objects), target = ziel)
            }
        },
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        lease = { take -> { take().let { probe?.observe(it) ?: it } } },
    ).also { app ->
        opened += app
        bound.forEach { bind(app, it) }
    }

    /** Jede Instanz übernimmt die Bindung selbst; erst danach reicht sie Aufrufe an das Ziel weiter. */
    private fun bind(app: Basiskomposition, id: TenantId) {
        val secret = SecretRef("referenzanwendung", targetId(id))
        val binding = Basiskomposition.keycloakOperatorBinding(id, endpoint, secret, targetId(id))
        app.operatorBindings.apply(id, listOf(binding.copy(adapterType = ziel.targetType)), emptyList())
    }

    private fun targetId(id: TenantId) = "ziel-${id.value}"

    private fun mail(id: TenantId) = "${id.value}@example.org"

    private fun context(id: TenantId = tenant) = SecurityContext(
        "admin-1", "USER", "https://idp.example", id.value, null, setOf("iam-admin"), now, UUID.randomUUID().toString(),
    )

    /** Mandant [id] mit Bindung, Rolle und einer Identität, zu der ein Auftrag in `PENDING` steht. */
    private fun identity(id: TenantId): UUID {
        setup.unitOfWork.execute(TransactionScope.Installation) { tx ->
            setup.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(id), TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        bind(setup, id)
        bound += id
        setup.allowlistPort.apply(TransactionScope.Tenant(id), freigabe.eintraege)
        setup.unitOfWork.execute(TransactionScope.Tenant(id)) { tx ->
            insertLegacyRole(tx, id, Basiskomposition.ROLLE_BERICHTE, "berichte", Basiskomposition.REPORTS_READ, false)
        }
        val created = createIdentity(id, "anlage", mail(id))
        assertEquals(listOf("PENDING"), states(id))
        return created
    }

    private fun createIdentity(id: TenantId, command: String, email: String): UUID {
        val values = mapOf(
            "x_given_name" to TypedValue.Text("Ada"), "x_family_name" to TypedValue.Text("Lovelace"),
            "x_email" to TypedValue.Text(email),
        )
        return setup.commands.create(context(id), ObjectCreation(command, "identity", values)).objectId
    }

    /** Überholt den Auftrag: Das Abgleichsmerkmal der Identität erhält einen neuen Wert. */
    private fun rename(app: Basiskomposition, identity: UUID) {
        app.commands.update(
            context(), ObjectUpdate("aenderung", "identity", identity, 1, mapOf("x_email" to TypedValue.Text(RENAMED + run))),
        )
    }

    /** Ein verwaltetes Konto und ein zweiter Auftrag, der am Konto nichts ändert. */
    private fun managedRename(): UUID {
        val identity = identity(tenant)
        assertEquals(listOf("VERIFIED"), drained())
        rename(setup, identity)
        assertEquals(listOf("VERIFIED", "PENDING"), states(tenant))
        return identity
    }

    private fun assign(app: Basiskomposition, identity: UUID) {
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "zuweisung")))
        val step = ProcessCommandContext(
            tenant, ProcessRef("anzeigename", "rolle_bei_anlage", "1.1.0"), UUID.randomUUID(), "assign", "zuweisung", null,
            causes, UUID.randomUUID().toString(), emptyList(),
        )
        val fields = mapOf(
            "identityId" to TypedValue.Text(identity.toString()),
            "roleId" to TypedValue.Text(Basiskomposition.ROLLE_BERICHTE.toString()),
        )
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            PostgresCounterStore().lock(tx, tenant, CounterKey.Rights, CounterMode.EXCLUSIVE)
            app.access.assign.execute(tx, step, fields)
        }
    }

    private fun change(app: Basiskomposition, id: TenantId, state: TenantState) =
        app.unitOfWork.execute(TransactionScope.Tenant(id)) { tx ->
            val previous = checkNotNull(app.tenants.find(tx, id, LockMode.EXCLUSIVE))
            val locks = if (state == TenantState.ACTIVE)
                previous.locks.dropLast(1) + previous.locks.last().copy(until = now)
                else previous.locks + TenantLock(now)
            check(app.tenants.update(tx, previous.copy(
                state = state, version = previous.version + 1, since = now, locks = locks,
            ), previous.version))
        }

    private fun accountThenPair(app: Basiskomposition, identity: UUID) =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            PostgresCounterStore().lock(tx, tenant, CounterKey.Rights, CounterMode.SHARED)
            val account = UUID.fromString(query("SELECT id::text FROM $ACCOUNTS WHERE tenant_id = ?", tenant.value).single())
            checkNotNull(PostgresObjectStore().find(tx, tenant, "account", account, true))
            val key = ProvisioningRecords.pairKey(targetId(tenant), identity)
            checkNotNull(PostgresRecordStore().get(tx, tenant, ProvisioningRecords.PAIR_TABLE, key, LockMode.EXCLUSIVE))
            Unit
        }

    private fun work(app: Basiskomposition, scope: WorkScope = WorkScope.Tenant(tenant)): Future<WorkResult> =
        threads.submit<WorkResult> { app.provisioningWork.runDue(IamBackgroundWork.PROVISIONING_ORDER, scope) }

    /** Bearbeitet die Aufträge mit vorgestellter Uhr, bis jeder ein Ende hat, und nennt ihre Zustände. */
    private fun drained(): List<String> {
        repeat(DRAINS) {
            now = now.plus(Duration.ofHours(1))
            work(setup).get(LIMIT, TimeUnit.SECONDS)
            val states = states(tenant)
            if (states.all { it == "VERIFIED" || it == "DISCARDED" }) return states
        }
        error("Aufträge bleiben offen: ${states(tenant)}")
    }

    private fun onlyNewestReachesTarget(expected: List<String>) {
        assertEquals(0, ziel.writes, "der überholte Auftrag wirkt nicht")
        ziel.onRead = {}
        assertEquals(expected, drained())
        assertEquals(listOf(RENAMED + run), ziel.users.values.map { it.username })
        assertEquals(1, accounts())
    }

    /** Führt [action] neben dem angehaltenen Zielaufruf aus; ohne Ende in der Zeitgrenze scheitert der Fall. */
    private fun during(action: () -> Unit) {
        try {
            threads.submit(action).get(LIMIT, TimeUnit.SECONDS)
        } catch (failure: Exception) {
            throw AssertionError("neben dem Zielaufruf nicht festgeschrieben", failure)
        }
    }

    /** Führende Zeile einer Folge: Konto unter `FOR UPDATE`, Paar oder Auftrag in einer Transaktion am Rechtezähler. */
    private fun firstRow(sql: String, mode: String?, values: List<Any?>): Boolean = mode != null && tenant.value in values &&
        (ACCOUNTS in sql && sql.endsWith("FOR UPDATE") || "FROM ${ProvisioningRecords.PAIR_TABLE}" in sql || ORDERS in sql)

    private fun states(id: TenantId) =
        query("SELECT state FROM iam_provisioning_order WHERE tenant_id = ? ORDER BY desired_version", id.value)

    private fun rows(id: TenantId) =
        query("SELECT to_jsonb(o)::text FROM iam_provisioning_order o WHERE tenant_id = ? ORDER BY order_id", id.value)

    private fun accounts() = query("SELECT id::text FROM $ACCOUNTS WHERE tenant_id = ?", tenant.value).size

    /**
     * Jede bei der ersten Abfrage offene Transaktion der Sitzungen [name] endet innerhalb von [limit]. Der Faden
     * `archive-delivery` der Komposition teilt deren Vorrat und führt nach dem Start je Mandant kurze Transaktionen;
     * wiedererkannt wird eine Transaktion deshalb an Prozess und Beginn.
     */
    private fun noHeldTransaction(name: String, limit: Duration = HELD) {
        val deadline = System.nanoTime() + limit.toNanos()
        var held = openTransactions(name)
        while (held.isNotEmpty()) {
            if (System.nanoTime() >= deadline) throw AssertionError("$name hält eine Transaktion: ${held.values}")
            Thread.sleep(POLL)
            held = openTransactions(name).filterKeys(held::containsKey)
        }
    }

    /** Die offenen Transaktionen der Sitzungen [name]: Prozess und Beginn, dazu Zustand und letzte Abfrage. */
    private fun openTransactions(name: String): Map<String, String> = query(
        "SELECT pid || ' seit ' || xact_start || '|' || coalesce(state, '-') || ': ' || query FROM pg_stat_activity " +
            "WHERE application_name = ? AND xact_start IS NOT NULL",
        "$name-$run",
    ).associate { it.substringBefore('|') to it.substringAfter('|') }

    private fun awaitBlocked(waiter: String, blocker: String) {
        val sql = "SELECT w.pid::text FROM pg_stat_activity w JOIN pg_stat_activity b ON b.pid = ANY(pg_blocking_pids(w.pid)) " +
            "WHERE w.application_name = ? AND b.application_name = ?"
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(LIMIT)
        while (System.nanoTime() < deadline) {
            if (query(sql, "$waiter-$run", "$blocker-$run").isNotEmpty()) return
            Thread.sleep(POLL)
        }
        error("PostgreSQL meldet $waiter nicht wartend auf $blocker")
    }

    private fun query(sql: String, vararg values: String): List<String> = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(sql).use { statement ->
            values.forEachIndexed { index, value -> statement.setString(index + 1, value) }
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    private companion object {
        const val WORKER = "auftrag"
        const val COMMAND = "aenderung"
        const val HOLDER = "gegenseite"
        const val ACCOUNTS = "obj_account"
        const val ORDERS = "FROM iam_provisioning_order"
        const val RENAMED = "neu@"
        const val LIMIT = 10L
        const val POLL = 10L
        const val DRAINS = 8
        val HELD: Duration = Duration.ofSeconds(5)
    }
}
