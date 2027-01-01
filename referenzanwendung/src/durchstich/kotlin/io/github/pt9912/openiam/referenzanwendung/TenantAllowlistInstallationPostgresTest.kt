package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TransactionScope.Installation
import io.github.pt9912.openiam.referenzanwendung.komposition.KatalogAusschnitt
import io.github.pt9912.openiam.referenzanwendung.komposition.Referenzwerte
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Übernahme der Freigeberschlüssel der Installation über Datenhaltung und Regelkatalog der Basiskomposition, je Fall in
 * einer leeren Datenbank.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantAllowlistInstallationPostgresTest {
    private val keys = freigabe().eintraege
    private val others = freigabe().eintraege.map { it.copy(keyId = "neu-" + it.keyId) }

    @BeforeAll
    fun schema(@TempDir work: Path) {
        installDerivedSchema(TEMPLATE, Referenzschema.registry(Referenzwerte.registry()), work)
    }

    /**
     * @spec SPEC-336 Nr. 3
     * @spec SPEC-336 Nr. 4
     * @spec SPEC-352 Nr. 1
     */
    @Test
    fun `eine Aenderung steht in der Kette der Installation und gilt in jeder Instanz`() {
        val url = createProbeDatabase("installation_allowlist_change", TEMPLATE)
        app(url).use { first ->
            app(url).use { second ->
                val tenant = TransactionScope.Tenant(TenantId("installation-allowlist"))
                first.unitOfWork.execute(Installation) { tx ->
                    first.tenants.insert(tx, Tenant(tenant.tenantId, TenantState.ACTIVE, 1, Instant.EPOCH))
                }
                assertEquals(AllowlistState(1, true), first.allowlistPort.apply(Installation, keys))
                assertEquals(AllowlistState(1, false), first.allowlistPort.apply(Installation, keys))
                assertEquals(AllowlistState(1, false), second.allowlistPort.apply(Installation, keys))
                assertEquals(AllowlistState(2, true), second.allowlistPort.apply(Installation, keys.take(1)))
                assertEquals(AllowlistState(2, false), first.allowlistPort.apply(Installation, keys.take(1)))

                val events = events(first)
                assertEquals(
                    listOf(
                        AllowlistChange(ids(keys), emptyList(), emptyList()),
                        AllowlistChange(emptyList(), ids(keys.drop(1)), emptyList()),
                    ),
                    events.map { it.allowlistChange },
                )
                assertEquals(
                    listOf(1L, 2L).map { ObjectRef("ALLOWLIST", null, Basiskomposition.INSTALLATION_ID, it) },
                    events.map { it.objectRef },
                )
                assertEquals(List(2) { null to Basiskomposition.INSTALLATION_ID }, events.map { it.tenantId to it.installationId })
                assertEquals(emptyList<AuditEventDraft>(), events(first, tenant))
            }
        }
    }

    /**
     * @spec SPEC-336 Nr. 3
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `scheitert das Erfassen, bleiben Stand und Kette der Installation`() {
        val url = createProbeDatabase("installation_allowlist_failure", TEMPLATE)
        app(url).use { application ->
            val port = application.allowlistPort
            port.apply(Installation, keys)
            execute(url, "ALTER TABLE blf_installation_audit_event ADD CONSTRAINT probe " +
                "CHECK (action <> 'ALLOWLIST_CHANGE') NOT VALID")
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { port.apply(Installation, others) })
            execute(url, "ALTER TABLE blf_installation_audit_event DROP CONSTRAINT probe")

            assertEquals(listOf(1L), events(application).map { it.objectRef.version })
            assertEquals(AllowlistState(1, false), port.apply(Installation, keys))
        }
    }

    /** @spec SPEC-336 Nr. 3 */
    @Test
    fun `zwei Instanzen uebernehmen gleichzeitig dieselbe Liste einmal`() {
        val url = createProbeDatabase("installation_allowlist_equal", TEMPLATE)
        concurrently(url, keys, keys.reversed()) { first, second, application ->
            assertEquals(AllowlistState(1, true) to AllowlistState(1, false), first to second.getOrThrow())
            assertEquals(listOf(1L), events(application).map { it.objectRef.version })
        }
    }

    /** @spec SPEC-336 Nr. 3 */
    @Test
    fun `zwei Instanzen uebernehmen gleichzeitig verschiedene Listen nacheinander`() {
        val url = createProbeDatabase("installation_allowlist_distinct", TEMPLATE)
        concurrently(url, keys, others) { first, second, application ->
            assertEquals(AllowlistState(1, true) to AllowlistState(2, true), first to second.getOrThrow())
            assertEquals(
                listOf(
                    AllowlistChange(ids(keys), emptyList(), emptyList()),
                    AllowlistChange(ids(others), ids(keys), emptyList()),
                ),
                events(application).map { it.allowlistChange },
            )
        }
    }

    /** @spec SPEC-336 Nr. 1 */
    @Test
    fun `eine Abweisung waehrend einer Uebernahme nennt deren Version`() {
        val url = createProbeDatabase("installation_allowlist_rejection", TEMPLATE)
        concurrently(url, keys, keys + keys) { first, second, application ->
            assertEquals(AllowlistState(1, true), first)
            assertEquals(ErrorCode.ALLOWLIST_INVALID, (second.exceptionOrNull() as? BlfException)?.code)
            val events = events(application)
            assertEquals(listOf("EXECUTED" to 1L, "REJECTED" to 1L), events.map { it.outcome to it.objectRef.version })
            assertNull(events.last().allowlistChange)
            assertEquals(AllowlistState(1, false), application.allowlistPort.apply(Installation, keys))
        }
    }

    /**
     * Eine Instanz hält ihre Übernahme von [held] unmittelbar vor dem Commit an; die zweite übergibt [waiting]. Erst wenn
     * deren Verbindung an einer Sperre der Datenbank wartet, schreibt die erste fest.
     */
    private fun concurrently(
        url: String,
        held: List<AllowlistEntry>,
        waiting: List<AllowlistEntry>,
        verify: (AllowlistState, Result<AllowlistState>, KatalogAusschnitt) -> Unit,
    ) {
        val hold = CommitHold()
        app(url, lease = hold::wrap).use { first ->
            app(url, WAITING).use { second ->
                Executors.newVirtualThreadPerTaskExecutor().use { pool ->
                    hold.armed = true
                    val adopting = pool.submit(Callable { first.allowlistPort.apply(Installation, held) })
                    val following = try {
                        check(hold.reached.await(SECONDS, TimeUnit.SECONDS)) { "kein Commit der ersten Übernahme" }
                        pool.submit(Callable { runCatching { second.allowlistPort.apply(Installation, waiting) } })
                            .also { awaitLock(url) }
                    } finally {
                        hold.release.countDown()
                    }
                    verify(adopting.get(SECONDS, TimeUnit.SECONDS), following.get(SECONDS, TimeUnit.SECONDS), second)
                }
            }
        }
    }

    /** Hält den ersten Commit nach [armed] an, bis [release] fällt. */
    private class CommitHold {
        val reached = CountDownLatch(1)
        val release = CountDownLatch(1)

        @Volatile
        var armed = false

        fun wrap(lease: () -> Connection): () -> Connection = {
            val connection = lease()
            Proxy.newProxyInstance(Connection::class.java.classLoader, arrayOf(Connection::class.java)) { _, method, args ->
                if (method.name == "commit" && armed) {
                    armed = false
                    reached.countDown()
                    check(release.await(SECONDS, TimeUnit.SECONDS)) { "Commit nicht freigegeben" }
                }
                try {
                    method.invoke(connection, *(args ?: emptyArray()))
                } catch (failure: InvocationTargetException) {
                    throw failure.targetException
                }
            } as Connection
        }
    }

    private fun awaitLock(url: String) = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(
            "SELECT EXISTS (SELECT 1 FROM pg_stat_activity WHERE application_name = ? " +
                "AND wait_event_type = 'Lock' AND datname = current_database())",
        ).use { query ->
            query.setString(1, WAITING)
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(SECONDS)
            while (!query.executeQuery().use { it.next(); it.getBoolean(1) }) {
                check(System.nanoTime() < deadline) { "die zweite Übergabe wartet nicht auf die erste" }
                Thread.sleep(10)
            }
        }
    }

    private fun app(
        url: String,
        application: String = "installation-allowlist",
        lease: (() -> Connection) -> () -> Connection = { it },
    ) = KatalogAusschnitt(
        { DriverManager.getConnection(url).apply { setClientInfo("ApplicationName", application) } }, lease = lease,
    ).start()

    private fun freigabe() = Freigabe(Basiskomposition.INSTALLATION_ID, ProcessDeclarations(emptyList()))

    private fun events(application: KatalogAusschnitt, scope: TransactionScope = Installation): List<AuditEventDraft> =
        application.unitOfWork.execute(scope) { tx ->
            application.auditChain.records(tx, scope, null, 100).map { it.event.draft }
                .filter { it.action == "ALLOWLIST_CHANGE" }
        }

    private fun ids(entries: List<AllowlistEntry>) = entries.map { it.keyId }.sorted()

    private fun execute(url: String, statement: String) = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { it.execute(statement) }
    }

    private fun code(work: () -> Any?) = assertThrows<BlfException> { work() }.code

    private companion object {
        const val TEMPLATE = "installation_allowlist"
        const val WAITING = "installation-allowlist-waiting"
        const val SECONDS = 30L
    }
}
