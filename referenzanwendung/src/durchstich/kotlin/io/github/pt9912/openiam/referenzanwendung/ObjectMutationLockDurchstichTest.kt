package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Reale Befehls- und Objektzeilensperren zweier produktiver Objektbefehle (SPEC-386 Nr. 6). */
@ExtendWith(ReferenzStartarchiv::class)
class ObjectMutationLockDurchstichTest {
    @TempDir
    lateinit var work: Path
    private lateinit var url: String
    private lateinit var setup: Basiskomposition
    private val tenant = TenantId("mutation-lock")
    private val scope = TransactionScope.Tenant(tenant)
    private val registry = TypeRegistry.register("referenzanwendung", listOf(RegistryStoreTestTypes))
    private val values = mapOf("name" to TypedValue.Text("unchanged"))
    private val context = SecurityContext(
        "operator", "USER", "https://idp.example", tenant.value, null, setOf("write"),
        Instant.EPOCH, UUID.randomUUID().toString(),
    )
    private val grants = listOf("object.create", "object.update", "object.delete", "object.read", "relation.create")
        .map { Grant("write", it, TYPE) }
    private var now = Instant.parse("2030-01-01T00:00:00Z")

    @BeforeEach
    fun install() {
        url = installDerivedSchema("mutation_lock_${UUID.randomUUID().toString().replace("-", "")}",
            Referenzschema.registry(registry), work)
        setup = app("seed")
        addTenant(setup, tenant)
    }

    @AfterEach
    fun close() = setup.close()

    /**
     * @spec SPEC-386 Nr. 6 Sperrreihenfolge
     * @spec SPEC-443 Nr. 7 Ausgelaufener Befehl und Digestentzug
     */
    @Test
    fun `wartender abgelaufener Wertbefehl hält den Schlüssel ohne die Befehlszeile zu blockieren`() {
        val id = create("object")
        val past = ObjectUpdate("expired", TYPE, id, 1, values)
        assertEquals(1L, setup.commands.update(context, past).version)
        now = now.plus(Duration.ofDays(8))
        val recent = past.copy(commandId = "recent")
        setup.commands.update(context, recent)
        val commandPaused = Probe({ sql -> sql.startsWith("SELECT created_at") && "FROM blf_command" in sql })
        val deletePaused = Probe(::objectLock)
        app("update", commandPaused).use { updater ->
            app("delete", deletePaused).use { deleter ->
                Executors.newVirtualThreadPerTaskExecutor().use { threads ->
                    val update = threads.submit<ErrorCode> {
                        assertThrows<BlfException> { updater.commands.update(context, past) }.code
                    }
                    try {
                        commandPaused.await()
                        assertTrue(advisoryHeld("update"))
                        val deleted = threads.submit<Long> { delete(deleter, id) }
                        deletePaused.await()
                        commandPaused.resume()
                        awaitBlocked("update", "delete")
                        deletePaused.resume()
                        assertEquals(2L, deleted.get(TIMEOUT, TimeUnit.SECONDS))
                        assertEquals(ErrorCode.OBJECT_NOT_FOUND, update.get(TIMEOUT, TimeUnit.SECONDS))
                    } finally {
                        commandPaused.resume()
                        deletePaused.resume()
                    }
                }
            }
        }
        assertEquals(1, commandPaused.hits.get())
        assertEquals(1, deletePaused.hits.get())
        assertNull(recordDigest("expired"))
        assertNull(recordDigest("recent"))
        assertReplayConflict(recent)
    }

    /** @spec SPEC-443 Nr. 7 Digestentzug bei konkurrierender Planung */
    @Test
    fun `Digestentzug erfasst einen erst während der Löschplanung festgeschriebenen Wertbefehl`() {
        val id = create("object")
        val createdLater = ObjectUpdate("later", TYPE, id, 1, values)
        val updatePaused = Probe(::objectLock)
        val deleteProbe = Probe({ sql -> sql.startsWith("SELECT created_at") && "FROM blf_command" in sql }, false)
        app("update", updatePaused).use { updater ->
            app("delete", deleteProbe).use { deleter ->
                Executors.newVirtualThreadPerTaskExecutor().use { threads ->
                    val updated = threads.submit<Long> { updater.commands.update(context, createdLater).version }
                    try {
                        updatePaused.await()
                        val deleted = threads.submit<Long> { delete(deleter, id) }
                        awaitBlocked("delete", "update")
                        updatePaused.resume()
                        assertEquals(1L, updated.get(TIMEOUT, TimeUnit.SECONDS))
                        assertEquals(2L, deleted.get(TIMEOUT, TimeUnit.SECONDS))
                    } finally {
                        updatePaused.resume()
                    }
                }
            }
        }
        assertEquals(1, updatePaused.hits.get())
        assertEquals(1, deleteProbe.hits.get())
        assertNull(recordDigest("later"))
        assertReplayConflict(createdLater)
    }

    /** @spec SPEC-386 Nr. 6 Sperrordnung der Objektzeilen */
    @Test
    fun `gegenläufige Relationen warten am gleichen ersten Ende und beide Transaktionen wirken`() {
        val a = create("a")
        val b = create("b")
        val forward = Probe(::objectLock)
        val backward = Probe(::objectLock, false)
        app("forward", forward).use { left ->
            app("backward", backward).use { right ->
                Executors.newVirtualThreadPerTaskExecutor().use { threads ->
                    val one = threads.submit<Long> { link(left, a, b, "forward") }
                    try {
                        forward.await()
                        val two = threads.submit<Long> { link(right, b, a, "backward") }
                        awaitBlocked("backward", "forward")
                        assertEquals(minOf(a.toString(), b.toString()), forward.firstObject.toString())
                        assertEquals(forward.firstObject, backward.firstObject)
                        forward.resume()
                        assertEquals(1L, one.get(TIMEOUT, TimeUnit.SECONDS))
                        assertEquals(1L, two.get(TIMEOUT, TimeUnit.SECONDS))
                    } finally {
                        forward.resume()
                    }
                }
            }
        }
        assertEquals(2, forward.hits.get())
        assertEquals(2, backward.hits.get())
    }

    private fun create(commandId: String): UUID = setup.commands.create(context,
        ObjectCreation(commandId, TYPE, values)).objectId

    private fun delete(app: Basiskomposition, id: UUID): Long =
        app.commands.delete(context, ObjectDeletion("delete", TYPE, id, 1)).version

    private fun link(app: Basiskomposition, source: UUID, target: UUID, commandId: String): Long =
        app.commands.createRelation(context, RelationCreation(commandId, "contract_relation", source, target)).version

    private fun recordDigest(id: String): String? = setup.unitOfWork.execute(scope) { tx ->
        val key = CommandKey(tenant, CommandCaller.Principal(context.issuer, context.principalId),
            "ObjectCommandPort.update", id)
        checkNotNull(PostgresCommandStore().lock(tx, tenant, key)).digest
    }

    private fun assertReplayConflict(command: ObjectUpdate) {
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
            setup.commands.update(context, command)
        }.code)
    }

    private fun app(name: String, probe: Probe? = null) = Basiskomposition(
        { DriverManager.getConnection("$url&ApplicationName=$name") },
        grants = grants, registry = registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            pseudonymKeys = MemoryPseudonymKeys(null),
            clock = { now },
        lease = { take -> { take().let { probe?.observe(it) ?: it } } },
    )

    private fun addTenant(app: Basiskomposition, id: TenantId) = app.unitOfWork.execute(TransactionScope.Installation) {
        app.tenants.insert(it, Tenant(id, TenantState.ACTIVE, 1, Instant.EPOCH))
    }

    private fun objectLock(sql: String): Boolean = sql.startsWith("SELECT * FROM obj_contract_object ") &&
        sql.endsWith("FOR UPDATE")

    private fun advisoryHeld(name: String): Boolean = exists(
        "SELECT EXISTS (SELECT 1 FROM pg_locks JOIN pg_stat_activity USING (pid) " +
            "WHERE application_name = ? AND locktype = 'advisory' AND granted)", name,
    )

    private fun awaitBlocked(waiter: String, blocker: String) {
        val query = "SELECT EXISTS (SELECT 1 FROM pg_stat_activity w, pg_stat_activity b " +
            "WHERE w.application_name = ? AND b.application_name = ? " +
            "AND w.query LIKE 'SELECT * FROM obj_contract_object % FOR UPDATE' " +
            "AND b.pid = ANY(pg_blocking_pids(w.pid)))"
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT)
        while (System.nanoTime() < deadline) {
            if (exists(query, waiter, blocker)) return
            Thread.sleep(10)
        }
        error("PostgreSQL meldet $waiter nicht wartend auf $blocker")
    }

    private fun exists(sql: String, vararg names: String): Boolean = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(sql).use { statement ->
            names.forEachIndexed { index, name -> statement.setString(index + 1, name) }
            statement.executeQuery().use { rows -> rows.next() && rows.getBoolean(1) }
        }
    }

    private class Probe(private val match: (String) -> Boolean, pause: Boolean = true) {
        val hits = AtomicInteger()
        private val reached = CountDownLatch(1)
        private val release = CountDownLatch(if (pause) 1 else 0)
        @Volatile var firstObject: UUID? = null
            private set

        fun await() = assertTrue(reached.await(TIMEOUT, TimeUnit.SECONDS), "Sperrpunkt im JDBC-Aufruf fehlt")

        fun resume() = release.countDown()

        fun observe(connection: Connection): Connection = object : Connection by connection {
            override fun prepareStatement(sql: String): PreparedStatement {
                val statement = connection.prepareStatement(sql)
                if (!match(sql)) return statement
                return object : PreparedStatement by statement {
                    override fun setObject(index: Int, value: Any?) {
                        if (index == 2 && value is UUID && firstObject == null) firstObject = value
                        statement.setObject(index, value)
                    }

                    override fun executeQuery(): ResultSet {
                        val hit = hits.incrementAndGet()
                        val rows = statement.executeQuery()
                        if (hit == 1) {
                            reached.countDown()
                            check(release.await(TIMEOUT, TimeUnit.SECONDS)) { "JDBC-Sperrpunkt wurde nicht freigegeben" }
                        }
                        return rows
                    }
                }
            }
        }
    }

    private companion object {
        const val TYPE = "contract_object"
        const val TIMEOUT = 10L
    }
}
