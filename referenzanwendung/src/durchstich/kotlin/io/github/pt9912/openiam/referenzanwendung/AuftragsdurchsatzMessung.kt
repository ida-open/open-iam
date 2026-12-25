package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.system.exitProcess
import org.junit.jupiter.api.Assertions.assertEquals

/**
 * Durchsatz der Aufträge an PostgreSQL mit [Speicherziel], je Lauf ein eigener Mandant mit [ORDERS] Aufträgen. Gemessen
 * sind ein und zwei Replikate, je mit neuen und mit unveränderten Konten, daneben ein Faden mit gewöhnlichen Änderungen.
 * Das Protokoll nennt je Lauf Aufträge und Änderungen je Sekunde sowie Warte- und Haltezeit am Rechtezähler.
 * `MESS_AUFTRAEGE` und `MESS_RUNDEN` setzen Aufträge je Lauf und Runden, ohne Angabe 230 und 2.
 * Der Lauf 0 wärmt die JVM und zählt nicht. Exit 0 nach dem letzten Lauf, 1 nach der ersten Ausnahme und nach [TOTAL]
 * Minuten. Aufruf über tools/repo/auftragsmessung.sh.
 * Grenze: Die Replikate sind zwei Kompositionen mit eigenem Vorrat an Verbindungen in einer JVM. Ein Zielwert besteht nicht.
 */
object AuftragsdurchsatzMessung {
    private val url = checkNotNull(System.getenv("OPENIAM_DURCHSTICH_JDBC_URL"))
    private val endpoint = Endpoint("https", "ziel.invalid", 443)
    private val protocol = File(checkNotNull(System.getenv("OPENIAM_AUFTRAGSMESSUNG_PROTOKOLL")))

    @JvmStatic
    fun main(args: Array<String>) {
        Thread.ofPlatform().daemon().start {
            Thread.sleep(TimeUnit.MINUTES.toMillis(TOTAL))
            System.err.println("Die Messung endet nach $TOTAL Minuten ohne Ergebnis")
            Runtime.getRuntime().halt(1)
        }
        val failure = runCatching(::measure).exceptionOrNull()
        failure?.printStackTrace()
        exitProcess(if (failure == null) 0 else 1)
    }

    private fun measure() {
        protocol.writeText("lauf\tkonten\treplikate\tauftraege_je_s\taenderungen_je_s\twarten_us\thalten_us\tsperren\n")
        run(0, unchanged = false, replicas = 2)
        for (round in 1..ROUNDS) for (unchanged in listOf(false, true)) for (replicas in 1..2) run(round, unchanged, replicas)
    }

    private fun run(round: Int, unchanged: Boolean, replicas: Int) {
        val scene = Scene()
        try {
            scene.seed(unchanged)
            protocol.appendText("$round\t${if (unchanged) "unverändert" else "neu"}\t$replicas\t${scene.measure(replicas)}\n")
        } finally {
            scene.close()
        }
    }

    private class Scene : AutoCloseable {
        private val tenant = TenantId("durchsatz-" + UUID.randomUUID().toString().take(8))
        private val scope = TransactionScope.Tenant(tenant)
        private val target = Speicherziel()
        private val opened = mutableListOf<Basiskomposition>()
        private val setup = app()
        private val identities = mutableListOf<UUID>()

        fun seed(unchanged: Boolean) {
            setup.unitOfWork.execute(TransactionScope.Installation) { tx ->
                setup.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            bind(setup)
            repeat(ORDERS) { identities += create(it) }
            if (!unchanged) return
            work(setup)
            for (identity in identities) update(identity, 1, "x_email", "neu-$identity@example.org")
        }

        /** Fährt [replicas] bis zum letzten Auftrag und prüft den Endstand. */
        fun measure(replicas: Int): String {
            val meters = List(replicas) { Zaehlermessung() }
            val workers = meters.map { app(it).also(::bind) }
            val done = AtomicBoolean()
            val changes = AtomicLong()
            val versions = identities.associateWith { versionOf(it) }.toMutableMap()
            Executors.newFixedThreadPool(replicas + 1).use { threads ->
                val ordinary = threads.submit {
                    while (!done.get()) {
                        val identity = identities[(changes.get() % identities.size).toInt()]
                        versions[identity] = update(identity, versions.getValue(identity), "x_given_name", "Ada ${changes.get()}")
                        changes.incrementAndGet()
                    }
                }
                val started = System.nanoTime()
                val running = workers.map { worker -> threads.submit { work(worker) } }
                val seconds = try {
                    running.forEach { it.get(LIMIT, TimeUnit.MINUTES) }
                    (System.nanoTime() - started) / 1e9
                } finally {
                    done.set(true)
                }
                ordinary.get(LIMIT, TimeUnit.MINUTES)
                assertEquals(mapOf("VERIFIED" to orders()), states())
                assertEquals(ORDERS, target.users.size)
                val locks = meters.sumOf { it.locks.get() }
                val each = { total: Long -> if (locks == 0L) 0 else total / locks / 1000 }
                return "%.1f\t%.1f\t%d\t%d\t%d".format(
                    ORDERS / seconds, changes.get() / seconds, each(meters.sumOf { it.waited.get() }),
                    each(meters.sumOf { it.held.get() }), locks,
                )
            }
        }

        override fun close() = opened.forEach(Basiskomposition::close)

        private fun bind(app: Basiskomposition) {
            val secret = SecretRef("referenzanwendung", "ziel-${tenant.value}")
            val binding = Basiskomposition.keycloakOperatorBinding(tenant, endpoint, secret, "ziel")
            app.operatorBindings.apply(tenant, listOf(binding), emptyList())
        }

        private fun orders() = states().values.sum()

        private fun app(meter: Zaehlermessung? = null) = Basiskomposition(
            { DriverManager.getConnection(url) },
            clock = Clock { Instant.now() },
            secrets = SecretProvider { _ -> error("Das Speicherziel liest keine Zugangsdaten") },
            targets = listOf(
                Basiskomposition.keycloak(tenant, endpoint, targetId = "ziel").mit { configured ->
                    val objects = configured.mapping.objects.map { it.copy(accountRule = AccountRule(AccountRule.Mode.ALL)) }
                    configured.copy(mapping = configured.mapping.copy(objects = objects), target = target)
                },
            ),
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
            lease = { take -> { take().let { meter?.observe(it) ?: it } } },
        ).also { opened += it }

        private fun context() = SecurityContext(
            "admin-1", "USER", "https://idp.example", tenant.value, null, setOf("iam-admin"), Instant.now(),
            UUID.randomUUID().toString(),
        )

        private fun create(number: Int): UUID {
            val values = mapOf(
                "x_given_name" to TypedValue.Text("Ada"), "x_family_name" to TypedValue.Text("Lovelace"),
                "x_email" to TypedValue.Text("ada-$number@${tenant.value}.example.org"),
            )
            return setup.commands.create(context(), ObjectCreation("anlage-$number", "identity", values)).objectId
        }

        private fun update(identity: UUID, version: Long, attribute: String, value: String): Long = setup.commands.update(
            context(),
            ObjectUpdate(UUID.randomUUID().toString(), "identity", identity, version, mapOf(attribute to TypedValue.Text(value))),
        ).version

        private fun versionOf(identity: UUID): Long = DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("SELECT version FROM obj_identity WHERE tenant_id = ? AND id = ?").use { statement ->
                statement.setString(1, tenant.value)
                statement.setObject(2, identity)
                statement.executeQuery().use { rows -> check(rows.next()); rows.getLong(1) }
            }
        }

        private fun states(): Map<String, Int> = DriverManager.getConnection(url).use { connection ->
            val sql = "SELECT state, count(*) FROM iam_provisioning_order WHERE tenant_id = ? GROUP BY state"
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, tenant.value)
                statement.executeQuery().use { rows -> buildMap { while (rows.next()) put(rows.getString(1), rows.getInt(2)) } }
            }
        }

        private fun work(app: Basiskomposition) {
            val end = System.nanoTime() + TimeUnit.MINUTES.toNanos(LIMIT)
            while (states().keys != setOf("VERIFIED")) {
                check(System.nanoTime() < end) { "Aufträge nach $LIMIT Minuten offen: ${states()}" }
                app.provisioningWork.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(scope.tenantId))
            }
        }
    }

    /** Wartezeit bis zur Sperre des Rechtezählers und Haltezeit bis zum Ende der Transaktion, in Nanosekunden. */
    private class Zaehlermessung {
        val locks = AtomicLong()
        val waited = AtomicLong()
        val held = AtomicLong()

        fun observe(connection: Connection): Connection = object : Connection by connection {
            private var since = 0L

            override fun prepareStatement(sql: String): PreparedStatement {
                val statement = connection.prepareStatement(sql)
                if ("/* rights:" !in sql) return statement
                return object : PreparedStatement by statement {
                    override fun execute(): Boolean {
                        val asked = System.nanoTime()
                        return statement.execute().also {
                            since = System.nanoTime()
                            waited.addAndGet(since - asked)
                            locks.incrementAndGet()
                        }
                    }
                }
            }

            override fun commit() = connection.commit().also { ended() }

            override fun rollback() = connection.rollback().also { ended() }

            private fun ended() {
                if (since != 0L) held.addAndGet(System.nanoTime() - since)
                since = 0L
            }
        }
    }

    private val ORDERS = System.getenv("MESS_AUFTRAEGE")?.toInt() ?: 230
    private val ROUNDS = System.getenv("MESS_RUNDEN")?.toInt() ?: 2
    private const val LIMIT = 3L
    private const val TOTAL = 30L
}
