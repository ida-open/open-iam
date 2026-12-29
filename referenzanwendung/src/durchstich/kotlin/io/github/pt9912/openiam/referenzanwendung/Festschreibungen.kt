package io.github.pt9912.openiam.referenzanwendung

import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Überschneidung zweier Transaktionen am Commit. Die erste Seite hält in der Transaktion, die in ihre Tabelle einfügt,
 * unmittelbar vor dem Commit, bis PostgreSQL die zweite als wartend meldet oder diese geendet hat; [run] nennt,
 * welches von beiden zuerst eintrat. Die Seite ist an den Faden gebunden, den [run] startet.
 */
internal class Festschreibungen {
    private val holding = CountDownLatch(1)
    private val released = CountDownLatch(1)
    private val table = ThreadLocal<String?>()
    private val second = ThreadLocal<Boolean?>()
    private val lockOrder = mutableListOf<String>()
    private val deadlocks = AtomicInteger()

    fun deadlockCount(): Int = deadlocks.get()

    /** Die exklusiv gelesenen Prozesstabellen der zweiten Seite nach Abschluss beider Threads. */
    fun secondLocks(): List<String> = lockOrder.toList()

    @Volatile private var secondBackend: Int? = null

    fun wrap(connection: Connection): Connection = Watched(connection)

    /** Führt [first] mit Halt nach einem `INSERT` in [firstTable] und dazu [then] aus; liefert, ob [then] wartete. */
    fun run(url: String, firstTable: String, first: () -> Unit, then: () -> Unit): Boolean =
        Executors.newFixedThreadPool(2).use { threads ->
            val leading = threads.submit(Callable { table.set(firstTable); first() })
            try {
                check(holding.await(LIMIT, TimeUnit.SECONDS)) { "Die erste Seite erreicht ihren Commit nicht" }
                val following = threads.submit(Callable { second.set(true); then() })
                val waited = secondWaited(url, following)
                released.countDown()
                leading.get(LIMIT, TimeUnit.SECONDS)
                following.get(LIMIT, TimeUnit.SECONDS)
                waited
            } finally {
                released.countDown()
            }
        }

    private fun secondWaited(url: String, following: Future<*>): Boolean {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(LIMIT)
        DriverManager.getConnection(url).use { observer ->
            while (!waits(observer)) {
                if (following.isDone) return false
                check(System.nanoTime() < deadline) { "Die zweite Seite wartet nicht und endet nicht" }
                Thread.sleep(5)
            }
        }
        return true
    }

    private fun waits(observer: Connection): Boolean {
        val backend = secondBackend ?: return false
        return observer.prepareStatement("SELECT cardinality(pg_blocking_pids(?)) > 0").use { query ->
            query.setInt(1, backend)
            query.executeQuery().use { it.next() && it.getBoolean(1) }
        }
    }

    private inner class Watched(private val target: Connection) : Connection by target {
        private val backend: Int by lazy {
            target.createStatement().use { statement ->
                statement.executeQuery("SELECT pg_backend_pid()").use { rows ->
                    rows.next()
                    rows.getInt(1)
                }
            }
        }
        private var inserted = false
        private var advisory = false
        private val acquired = mutableListOf<String>()

        override fun prepareStatement(sql: String): PreparedStatement {
            if (second.get() == true) {
                secondBackend = backend
                if (advisory) {
                    listOf("blf_process_correlation", "blf_process_instance").firstOrNull { it in sql }?.let(acquired::add)
                }
                advisory = sql == "SELECT pg_advisory_xact_lock(?)"
            }
            if (table.get()?.let { sql.startsWith("INSERT") && it in sql } == true) inserted = true
            return Observed(target.prepareStatement(sql))
        }

        override fun commit() {
            if (inserted && holding.count > 0) {
                holding.countDown()
                check(released.await(LIMIT, TimeUnit.SECONDS)) { "Die Überschneidung wird nicht freigegeben" }
            }
            inserted = false
            if ("blf_process_correlation" in acquired) lockOrder.addAll(acquired)
            acquired.clear()
            advisory = false
            counted { target.commit() }
        }

        override fun rollback() {
            inserted = false
            acquired.clear()
            advisory = false
            target.rollback()
        }
    }

    private inner class Observed(private val statement: PreparedStatement) : PreparedStatement by statement {
        override fun execute(): Boolean = counted { statement.execute() }
        override fun executeQuery(): ResultSet = counted { statement.executeQuery() }
        override fun executeUpdate(): Int = counted { statement.executeUpdate() }
    }

    /** Beide Seiten melden Verklemmungen vor der Wiederholung durch den Kern. */
    private fun <T> counted(call: () -> T): T = try {
        call()
    } catch (failure: SQLException) {
        if (failure.sqlState == "40P01") deadlocks.incrementAndGet()
        throw failure
    }

    private companion object {
        const val LIMIT = 20L
    }
}
