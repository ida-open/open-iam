package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.time.Duration
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * `EVENT_PROCESSING` ohne Messaging-Adapter gegen PostgreSQL: Objektbefehle schreiben die Ereignisse, die Verarbeitung
 * setzt die wartenden Instanzen in eigener Transaktion fort. Die Befehle eines Principals tragen dieselbe
 * `correlationId`.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EreignisverarbeitungDurchstichTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("ereignisverarbeitung", ProzessRechteFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("ereignisverarbeitung-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * I1: `handledAt` und der festgehaltene Eintrag stammen aus derselben Datenbanktransaktion; eine wartende und eine
     * noch nicht wartende Instanz laufen je einmal weiter.
     *
     * @spec SPEC-492 Nr. 3 a) Verarbeitung nach dem Commit gegen PostgreSQL
     * @spec SPEC-492 Nr. 4
     */
    @Test
    fun `wartende Instanzen laufen nach dem Commit des Objektbefehls je einmal weiter`() =
        fixture("ereignis-weiter", WAITING).use { test ->
            val event = waitingEvent(test)
            val before = instances(test)
            assertEquals(mapOf("spaeter" to 0, "wartet" to 0), before.mapValues { it.value.awaited.size })

            assertEquals(WorkResult(1, false), test.app.process(test))
            assertEquals(listOf(true), test.rows(
                "SELECT o.xmin::text = e.xmin::text AND o.handled_at IS NOT NULL FROM blf_outbox o " +
                    "JOIN blf_expected_event e USING (tenant_id, event_id) WHERE tenant_id = ? AND event_id = '$event'",
            ) { it.getBoolean(1) })
            assertEquals(WorkResult(0, false), test.app.process(test))
            assertEquals(setOf(listOf(event)), instances(test).values.map { it.awaited }.toSet())

            test.drain()
            assertEquals(mapOf("spaeter" to "RUNNING", "wartet" to "COMPLETED"), statuses(test))
            test.advance()
            test.drain()
            assertEquals(mapOf("spaeter" to "COMPLETED", "wartet" to "COMPLETED"), statuses(test))
            val actor = ActorRecord(checkNotNull(test.otherContext.issuer), test.otherContext.principalId)
            for (instance in instances(test).values) assertTrue(actor in test.instanceCauses(instance.id).actors)
        }

    /**
     * I2 (a): Endet der Worker vor dem Commit, bleibt die Zeile offen und wirkt im nächsten Lauf einmal.
     *
     * @spec SPEC-492 Nr. 3 a) Abbruch vor dem Commit
     * @spec SPEC-441 Nr. 5
     */
    @Test
    fun `Abbruch vor dem Commit laesst das Ereignis fuer den naechsten Lauf offen`() {
        val lost = AtomicBoolean()
        fixture("ereignis-abbruch", WAITING) { LosingConnection(it, lost) }.use { test ->
            val event = waitingEvent(test)
            lost.set(true)
            assertThrows<WorkerLost> { test.app.process(test) }
            assertEquals(listOf(event), open(test))
            assertEquals(0, expected(test, event))
            assertEquals(WorkResult(1, false), test.app.process(test))
            assertProcessedOnce(test, event)
        }
    }

    /**
     * I2 (b): Zwei Worker haben dieselbe offene Zeile gelesen, bevor einer sie verarbeitet.
     *
     * @spec SPEC-492 Nr. 3 a) zwei Worker mit derselben Zeile
     * @spec SPEC-441 Nr. 5
     */
    @Test
    fun `zwei Worker setzen eine wartende Instanz einmal fort`() {
        val both = CyclicBarrier(2)
        val armed = AtomicBoolean()
        fixture("ereignis-zwei-worker", WAITING) { MeetingConnection(it, both, armed) }.use { test ->
            val event = waitingEvent(test)
            armed.set(true)
            val results = Executors.newFixedThreadPool(2).use { workers ->
                List(2) { workers.submit(Callable { test.app.process(test) }) }
                    .map { it.get(LIMIT, TimeUnit.SECONDS) }
            }
            armed.set(false)
            assertEquals(1, results.sumOf { it.processed })
            assertProcessedOnce(test, event)
        }
    }

    /**
     * I6: Der Befehl mit Standwahl weist die Rolle zu, der ohne Standwahl beendet sie; je danach wartet die eigene
     * Instanz auf `RoleAssignmentChanged.v1`.
     *
     * @spec SPEC-492 Nr. 3
     * @spec SPEC-454 Nr. 7
     */
    @Test
    fun `Befehl mit und ohne Standwahl meldet das Ereignis seines eigenen Warteschritts`() =
        fixture("ereignis-eigen", OWN).use { test ->
            val y = test.create(test.operatorContext, "berichte", "y")
            test.drain()
            assertEquals(listOf(y to "ENDED"), test.state().assignments.map { it.identity to it.state })
            assertEquals(2, test.state().events.size)
            assertTrue(test.state().instances.all { it.attempts == 0L && it.status == "RUNNING" })

            test.processEvents()
            test.drain()
            val instances = test.state().instances
            assertEquals(listOf("COMPLETED"), instances.filter { it.definition == "eigen" }.map { it.status })
            assertTrue(instances.any { it.definition == "folge" && it.status == "COMPLETED" }, "$instances")
            assertTrue(instances.all { it.attempts == 0L })
            assertEquals(2, test.state().events.size)
        }

    /**
     * I8: Schritt und Verarbeitung derselben Korrelation überschneiden sich in beiden Reihenfolgen. Der Befehl legt
     * über sein Ereignis eine Instanz an.
     *
     * @spec SPEC-462 Nr. 6 d) Sperrfolge von Befehl und Ereignisverarbeitung
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Befehl mit neuer Instanz und Verarbeitung derselben Korrelation verklemmen nicht`() {
        for (first in Side.entries) {
            val crossing = Crossing(first)
            fixture("ereignis-sperre-befehl-${first.name.lowercase()}", OWN, crossing::wrap).use { test ->
                test.processEvents()
                val y = test.create(test.operatorContext, "berichte", "y")
                val instance = test.running("eigen", y).single()
                crossing.run(url,
                    step = { assertEquals(ProcessNext.WAIT, advanceOnce(test, instance)) },
                    events = { assertTrue(test.app.process(test).processed > 0) },
                )
                assertEquals(0, crossing.deadlocks.get(), "$first zuerst")
                assertEquals("RUNNING" to 0L, test.instanceAttempts(instance))
                assertEquals(1, test.state().assignments.count { it.identity == y })
                assertEquals(1, test.state().instances.count { it.definition == "folge" })
                test.processEvents()
                assertEquals(ProcessNext.DONE, test.app.processSteps.advance(test.ref(instance)).next)
            }
        }
    }

    /**
     * I8: Der Wegwechsel ohne Befehl legt die Folgeinstanz an, während die Verarbeitung ein Ereignis der Korrelation
     * der Elterninstanz hält oder erhält.
     *
     * @spec SPEC-462 Nr. 6 d) Sperrfolge von Wegwechsel und Ereignisverarbeitung
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Wegwechsel mit Folgeinstanz und Verarbeitung derselben Korrelation verklemmen nicht`() {
        for (first in Side.entries) {
            val crossing = Crossing(first)
            fixture("ereignis-sperre-weg-${first.name.lowercase()}", ProzessStandwahlPostgresTest.K1, crossing::wrap)
                .use { test ->
                    val z = test.create(test.operatorContext, "vertrieb", "z")
                    val y = test.create(test.operatorContext, "berichte", "y")
                    test.drain()
                    test.delegate(test.otherContext, test.own, y, "p1-delegat")
                    test.move(test.operatorContext, test.own, "berichte", "p2-berichte")
                    val (parent, other) = test.running(ProzessStandwahlPostgresTest.K1_DEFINITION, test.own)
                    test.postpone(other)
                    val ref = test.ref(parent)
                    while (test.app.processSteps.advance(ref).next == ProcessNext.CONTINUE) continue
                    test.move(test.otherContext, z, "einkauf", "p1-warteereignis")
                    test.processEvents()
                    assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
                    test.move(test.otherContext, z, "vertrieb", "p1-danach")

                    crossing.run(url,
                        step = { assertEquals(ProcessNext.DONE, test.app.processSteps.advance(ref).next) },
                        events = { assertEquals(WorkResult(1, false), test.app.process(test)) },
                    )
                    assertEquals(0, crossing.deadlocks.get(), "$first zuerst")
                    assertEquals("COMPLETED" to 0L, test.instanceAttempts(parent))
                    assertEquals(1, test.followUps(parent).size)
                }
        }
    }

    /**
     * I16: `y` entsteht mit wartenden Instanzen, während ein Ereignis derselben Korrelation verarbeitet wird. Die
     * zweite Seite wartet auf den Commit der ersten; danach ist das Ereignis an den neuen Instanzen vorgemerkt.
     *
     * @spec SPEC-462 Nr. 6 d) Sperre der Korrelation bei Anlage und Verarbeitung
     * @spec SPEC-462 Nr. 6 c)
     */
    @Test
    fun `Anlage und Verarbeitung derselben Korrelation verlieren kein Ereignis`() {
        for (creationFirst in listOf(true, false)) {
            val overlap = Festschreibungen()
            fixture("ereignis-anlage-$creationFirst", WAITING, overlap::wrap).use { test ->
                val event = waitingEvent(test)
                var created: UUID? = null
                val creation = { created = test.create(test.otherContext, "vertrieb", "y") }
                val processing = { assertEquals(WorkResult(1, false), test.app.process(test)) }
                val waited = if (creationFirst) overlap.run(url, "blf_process_instance", creation, processing)
                else overlap.run(url, "blf_expected_event", processing, creation)

                val awaited = instances(test, created).mapValues { it.value.awaited }
                assertEquals(mapOf("spaeter" to listOf(event), "wartet" to listOf(event)), awaited, "$creationFirst")
                assertTrue(waited, "Anlage zuerst: $creationFirst")
                assertEquals(1, expected(test, event))
                val waiting = test.ref(instances(test, created).getValue("wartet").id)
                assertEquals(ProcessNext.DONE, test.app.processSteps.advance(waiting).next)
            }
        }
    }

    /**
     * I10: Die Komposition endet nach dem Commit des Ereignisses; der Worker der nächsten verarbeitet es.
     *
     * @spec SPEC-492 Nr. 6 Neustart vor der Verarbeitung
     */
    @Test
    fun `Worker setzt nach Neustart das offene Ereignis einmal fort`() =
        fixture("ereignis-neustart", WAITING).use { test ->
            val event = waitingEvent(test)
            test.app.close()
            test.replica(GROUP).use { restarted ->
                assertEquals(listOf(event), open(test))
                restarted.worker(idleWait = Duration.ofMillis(20)).start().use { worker ->
                    val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(LIMIT)
                    while (open(test).isNotEmpty()) {
                        check(System.nanoTime() < deadline) { "Ereignis bleibt offen: ${worker.lastFailure.get()}" }
                        Thread.sleep(20)
                    }
                }
                assertEquals(WorkResult(0, false), restarted.process(test))
                assertEquals(1, expected(test, event))
                val waiting = instances(test).getValue("wartet")
                assertEquals(listOf(event), waiting.awaited)
                assertEquals(ProcessNext.DONE, restarted.processSteps.advance(test.ref(waiting.id)).next)
            }
        }

    /**
     * I12: Zeilen, deren Ereignis schon in der Instanz steht, ohne `handledAt`; ihre Einträge bestehen oder sind
     * abgelaufen und entfernt.
     *
     * @spec SPEC-492 Nr. 3 a) Altbestand gegen PostgreSQL
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `Altbestand erhaelt in Gruppen handledAt ohne zweite Vormerkung`() {
        val outbox = PostgresOutboxStore()
        for (expired in listOf(false, true)) {
            fixture("ereignis-altbestand-$expired", FOUR).use { test ->
                val z = createWaiting(test)
                for (department in listOf("einkauf", "vertrieb", "berichte")) {
                    test.move(test.otherContext, z, department, "alt-$department")
                }
                val scope = TransactionScope.Tenant(test.tenant)
                val rows = test.app.unitOfWork.execute(scope) { outbox.unhandled(it, test.tenant, 10) }
                assertEquals(3, rows.size)
                for (row in rows) test.app.unitOfWork.execute(scope) { test.app.processes.process(it, test.tenant, row) }
                test.drain()
                val events = rows.map { it.eventId }
                if (expired) {
                    test.advance(Duration.ofDays(31))
                    test.app.processes.runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.Tenant(test.tenant))
                }
                assertEquals(if (expired) 0 else 3, events.sumOf { expected(test, it) })
                val before = instances(test)
                assertEquals(events.toSet(), before.getValue("wartet").awaited.toSet())

                test.replica(2).use { grouped ->
                    assertEquals(WorkResult(2, true), grouped.process(test))
                    assertEquals(WorkResult(1, false), grouped.process(test))
                    assertEquals(WorkResult(0, false), grouped.process(test))
                }
                assertEquals(before, instances(test))
                assertEquals(emptyList<UUID>(), open(test))
            }
        }
    }

    private fun fixture(name: String, paket: ByteArray, wrap: (Connection) -> Connection = { it }) =
        ProzessRechteFixture(url, name, archive.archive(), paket = paket, wrap = wrap)

    /** Legt eine Identität an, auf deren Anlage die Prozesse des Pakets starten, und verarbeitet alle Ereignisse. */
    private fun createWaiting(test: ProzessRechteFixture): UUID {
        val z = test.create(test.otherContext, "vertrieb", "z")
        test.processEvents()
        assertEquals(emptyList<UUID>(), open(test))
        return z
    }

    /** Wartende Instanzen und danach ihr noch offenes Ereignis. */
    private fun waitingEvent(test: ProzessRechteFixture): UUID {
        val z = createWaiting(test)
        test.move(test.otherContext, z, "einkauf", "warteereignis")
        return open(test).single()
    }

    private fun assertProcessedOnce(test: ProzessRechteFixture, event: UUID) {
        assertEquals(emptyList<UUID>(), open(test))
        assertEquals(1, expected(test, event))
        assertEquals(listOf(event), instances(test).getValue("wartet").awaited)
        assertEquals(WorkResult(0, false), test.app.process(test))
        test.drain()
        assertEquals("COMPLETED", statuses(test).getValue("wartet"))
    }

    private fun Basiskomposition.process(test: ProzessRechteFixture): WorkResult =
        eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(test.tenant))

    /** Führt den fälligen Schritt der Instanz aus; ein Warteschritt danach gibt `WAIT`. */
    private fun advanceOnce(test: ProzessRechteFixture, instance: UUID): ProcessNext {
        val ref = test.ref(instance)
        val next = test.app.processSteps.advance(ref).next
        return if (next == ProcessNext.CONTINUE) test.app.processSteps.advance(ref).next else next
    }

    private data class Waiting(val id: UUID, val status: String, val awaited: List<UUID>)

    /** Die Instanzen je Definition; mit [subject] allein die zu diesem Objekt. */
    private fun instances(test: ProzessRechteFixture, subject: UUID? = null): Map<String, Waiting> = test.rows(
        "SELECT definition_id, instance_id, status, awaited FROM blf_process_instance WHERE tenant_id = ? " +
            subject?.let { "AND subject_id = '$it' " }.orEmpty() + "ORDER BY definition_id",
    ) { row ->
        val awaited = (JsonReader.read(row.getString(4)) as List<*>).map {
            UUID.fromString((it as Map<*, *>)["eventId"] as String)
        }
        row.getString(1) to Waiting(row.getObject(2, UUID::class.java), row.getString(3), awaited)
    }.toMap()

    private fun statuses(test: ProzessRechteFixture) = instances(test).mapValues { it.value.status }

    private fun open(test: ProzessRechteFixture): List<UUID> = test.rows(
        "SELECT event_id FROM blf_outbox WHERE tenant_id = ? AND handled_at IS NULL AND sent_at IS NULL",
    ) { it.getObject(1, UUID::class.java) }

    private fun expected(test: ProzessRechteFixture, event: UUID): Int = test.rows(
        "SELECT count(*) FROM blf_expected_event WHERE tenant_id = ? AND event_id = '$event'",
    ) { it.getInt(1) }.single()

    private fun <T> ProzessRechteFixture.rows(sql: String, read: (ResultSet) -> T): List<T> =
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, tenant.value)
                statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
            }
        }

    private class WorkerLost : Error()

    /** Verliert den Worker am Commit der ersten Transaktion, die ein Ereignis festhält, solange [armed] gilt. */
    private class LosingConnection(private val target: Connection, private val armed: AtomicBoolean) :
        Connection by target {
        private var recorded = false

        override fun prepareStatement(sql: String): PreparedStatement {
            if (sql.startsWith("INSERT") && "blf_expected_event" in sql) recorded = true
            return target.prepareStatement(sql)
        }

        override fun commit() {
            if (recorded && armed.compareAndSet(true, false)) {
                target.rollback()
                throw WorkerLost()
            }
            target.commit()
            recorded = false
        }

        override fun rollback() {
            target.rollback()
            recorded = false
        }
    }

    /** Hält jeden Worker am Ende seiner Lesung der offenen Zeilen, bis beide sie gelesen haben. */
    private class MeetingConnection(
        private val target: Connection, private val both: CyclicBarrier, private val armed: AtomicBoolean,
    ) : Connection by target {
        private var selected = false

        override fun prepareStatement(sql: String): PreparedStatement {
            if (sql.startsWith("SELECT") && "blf_outbox" in sql && "handled_at IS NULL" in sql) selected = true
            return target.prepareStatement(sql)
        }

        override fun commit() {
            target.commit()
            if (selected && armed.get()) both.await(LIMIT, TimeUnit.SECONDS)
            selected = false
        }
    }

    private enum class Side { STEP, EVENTS }

    /**
     * Überschneidung eines Prozessschritts mit der Verarbeitung. Die Seite [first] hält nach ihrer ersten Sperre auf
     * eine Korrelation oder Instanz, bis PostgreSQL die andere als wartend meldet oder diese ihre erste solche Sperre
     * hat. Beim Schritt zählt die Transaktion, die den Befehl nachschlägt, nicht die der Übernahme.
     *
     * Kopplung: Der Satzspeicher sperrt mit `pg_advisory_xact_lock` und liest danach die Zeile derselben Tabelle.
     */
    private class Crossing(private val first: Side) {
        val deadlocks = AtomicInteger()
        private val holding = CountDownLatch(1)
        private val otherLocked = CountDownLatch(1)
        private val released = CountDownLatch(1)
        private val sides = ThreadLocal<Side?>()

        @Volatile private var otherBackend: Int? = null

        fun wrap(connection: Connection): Connection = Watched(connection)

        fun run(url: String, step: () -> Unit, events: () -> Unit) {
            val work = mapOf(Side.STEP to step, Side.EVENTS to events)
            Executors.newFixedThreadPool(2).use { threads ->
                fun submit(side: Side) = threads.submit(Callable {
                    sides.set(side)
                    try {
                        work.getValue(side)()
                    } finally {
                        sides.remove()
                    }
                })
                val leading = submit(first)
                try {
                    check(holding.await(LIMIT, TimeUnit.SECONDS)) { "$first erreicht seine erste Sperre nicht" }
                    val following = submit(Side.entries.single { it != first })
                    awaitOther(url)
                    released.countDown()
                    leading.get(LIMIT, TimeUnit.SECONDS)
                    following.get(LIMIT, TimeUnit.SECONDS)
                } finally {
                    released.countDown()
                }
            }
        }

        private fun awaitOther(url: String) {
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(LIMIT)
            DriverManager.getConnection(url).use { observer ->
                while (otherLocked.count > 0 && !otherWaits(observer)) {
                    check(System.nanoTime() < deadline) { "Die zweite Seite wartet nicht und hält keine Sperre" }
                    Thread.sleep(5)
                }
            }
        }

        private fun otherWaits(observer: Connection): Boolean {
            val backend = otherBackend ?: return false
            return observer.prepareStatement("SELECT cardinality(pg_blocking_pids(?)) > 0").use { query ->
                query.setInt(1, backend)
                query.executeQuery().use { it.next() && it.getBoolean(1) }
            }
        }

        private fun locked(side: Side) {
            if (side != first) return otherLocked.countDown()
            if (holding.count == 0L) return
            holding.countDown()
            check(released.await(LIMIT, TimeUnit.SECONDS)) { "Die Überschneidung wird nicht freigegeben" }
        }

        private inner class Watched(private val target: Connection) : Connection by target {
            private var relevant = false
            private var exclusive = false

            override fun prepareStatement(sql: String): PreparedStatement {
                val side = sides.get()
                val statement = target.prepareStatement(sql)
                if (side == null) return statement
                if (side == Side.EVENTS || "blf_command" in sql) relevant = true
                val lock = sql == "SELECT pg_advisory_xact_lock(?)"
                if (exclusive && relevant && LOCKED.any { it in sql }) locked(side)
                exclusive = lock
                return Counting(statement, announce = lock && relevant && side != first)
            }

            override fun commit() = counted { target.commit() }.also { ended() }

            override fun rollback() = target.rollback().also { ended() }

            private fun ended() {
                relevant = false
                exclusive = false
            }

            private inner class Counting(private val statement: PreparedStatement, private val announce: Boolean) :
                PreparedStatement by statement {
                override fun execute(): Boolean = observed { statement.execute() }
                override fun executeQuery(): ResultSet = observed { statement.executeQuery() }
                override fun executeUpdate(): Int = observed { statement.executeUpdate() }

                private fun <T> observed(call: () -> T): T {
                    if (announce) otherBackend = backend()
                    return counted(call)
                }
            }

            private fun backend(): Int = target.createStatement().use { statement ->
                statement.executeQuery("SELECT pg_backend_pid()").use { rows ->
                    rows.next()
                    rows.getInt(1)
                }
            }
        }

        private fun <T> counted(call: () -> T): T = try {
            call()
        } catch (failure: SQLException) {
            if (failure.sqlState == "40P01") deadlocks.incrementAndGet()
            throw failure
        }

        private companion object {
            val LOCKED = listOf("blf_process_correlation", "blf_process_instance")
        }
    }

    private companion object {
        const val LIMIT = 20L
        const val GROUP = 500

        private const val CREATED = """{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"}"""

        private fun wait(id: String) = """{"stepId":"$id","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
            "change":"UPDATED","timeoutSeconds":"315360000"}"""

        private fun paket(vararg processes: String) =
            """{"formatVersion":"1","packageId":"ereignis","version":"1","schemaRefs":["identity"],"rules":[],
                "processes":[${processes.joinToString()}]}""".toByteArray()

        /** `wartet` steht sofort auf dem Warteschritt, `spaeter` erst nach einem Zeitgeber über eine Minute. */
        val WAITING = paket(
            """{"id":"wartet","trigger":$CREATED,"steps":[${wait("warten")}]}""",
            """{"id":"spaeter","trigger":$CREATED,"steps":[
                {"stepId":"frist","type":"WAIT_FOR_TIMER","durationSeconds":"60"},${wait("warten")}]}""",
        )

        /** Vier Warteschritte: Drei Ereignisse erfüllen drei, der vierte bleibt offen. */
        val FOUR = paket("""{"id":"wartet","trigger":$CREATED,
            "steps":[${wait("a")},${wait("b")},${wait("c")},${wait("d")}]}""")

        private fun command(id: String, type: String) = """{"stepId":"$id","type":"APPLY_COMMAND","commandType":"$type",
            "fields":{"identityId":{"op":"attr","source":"resource","name":"${'$'}id"},
            "roleId":{"op":"literal","type":"UUID","value":"${ProzessRechteFixture.ROLE}"}}}"""

        private const val ROLE_WAIT = """{"stepId":"warten","type":"WAIT_FOR_EVENT",
            "eventType":"RoleAssignmentChanged.v1","timeoutSeconds":"86400"}"""

        /** `eigen` weist mit Standwahl zu, `folge` beendet ohne Standwahl; beide warten auf ihr eigenes Ereignis. */
        val OWN = paket(
            """{"id":"eigen","trigger":$CREATED,"steps":[${command("zuweisen", "ASSIGN_ROLE")},$ROLE_WAIT]}""",
            """{"id":"folge","trigger":{"eventType":"RoleAssignmentChanged.v1","typeId":"identity"},
                "steps":[${command("beenden", "END_ASSIGNMENT")},$ROLE_WAIT]}""",
        )
    }
}
