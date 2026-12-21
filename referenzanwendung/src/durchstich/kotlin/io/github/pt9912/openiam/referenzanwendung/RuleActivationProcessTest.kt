package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.referenzanwendung.RuleActivationPostgresTest.Companion.FIRST
import io.github.pt9912.openiam.referenzanwendung.RuleActivationPostgresTest.Companion.OTHER
import io.github.pt9912.openiam.referenzanwendung.RuleActivationPostgresTest.Companion.PACKAGE
import io.github.pt9912.openiam.referenzanwendung.RuleActivationPostgresTest.Companion.SECOND
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Teilbeleg zu E2E-053: Eine zweite JVM setzt die Arbeit beider Stände nach der ersten festgeschriebenen Gruppe fort. */
@ExtendWith(ReferenzStartarchiv::class)
class RuleActivationProcessTest {
    private val groupSize = 2
    private val firstIds = (1L..(groupSize + 1L)).map { UUID(0, it) }
    private val secondId = UUID(1, 0)
    private val tenant = TenantId("activation-process")
    private val scope = TransactionScope.Tenant(tenant)
    private val jobs = PostgresRecalculationStore()

    /** @spec LH-FA-03.a Nr. 4 Wiederaufnahme nach Prozessabbruch */
    @Test
    fun `neue JVM nimmt aktivierte Stände nach einem Prozessabbruch vollständig auf`(@TempDir work: Path) {
        val registry = activationRegistry()
        val schema = Referenzschema.registry(registry)
        val url = installDerivedSchema("rule_activation_restart", schema, work)
        val db = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val (first, second) = prepare(url, registry)
        fun <T> read(action: (Transaction) -> T): T = db.execute(scope, action)
        val openBefore = read { jobs.openActivations(it, tenant) }
        assertEquals(setOf(first.sequence to FIRST, first.sequence to SECOND, second.sequence to FIRST),
            openBefore.map { it.sequence to it.typeId }.toSet())
        assertTrue(openBefore.all { it.cursor == null })

        val partial = start(work, url, "first")
        try {
            val result = partial.awaitFirstGroup()
            assertEquals("${partial.process.pid()} $groupSize true", result)
            assertTrue(partial.process.isAlive)
            val open = read { jobs.openActivations(it, tenant) }
            val advanced = open.single { it.typeId == FIRST && it.sequence == first.sequence }
            assertEquals(firstIds[groupSize - 1], advanced.cursor)
            assertEquals(2L, advanced.version)
            assertEquals(openBefore.filterNot { it.typeId == FIRST && it.sequence == first.sequence }.toSet(),
                open.filterNot { it == advanced }.toSet())
            val saved = read { jobs.list(it, tenant, null, null, null, groupSize + 1) }
            assertEquals(groupSize, saved.size)
            assertEquals(firstIds.take(groupSize).toSet(), saved.map { it.objectId }.toSet())
            assertTrue(saved.all { it.causeVersion == first.sequence && it.ruleVersion.version == first.version })
            println("Erste JVM ${partial.process.pid()}, festgeschriebener Cursor ${advanced.cursor}, ${saved.size} Aufträge")
        } finally {
            partial.kill()
        }
        assertNotEquals(0, partial.process.exitValue())
        assertNotEquals(CHILD_TIMEOUT_EXIT, partial.process.exitValue(), "Die Kindfrist ist vor dem Prozessabbruch abgelaufen")

        val restarted = start(work, url, "restart")
        try {
            assertNotEquals(partial.process.pid(), restarted.process.pid())
            restarted.awaitCompletion()
        } finally {
            restarted.kill()
        }
        assertTrue(read { jobs.openActivations(it, tenant) }.isEmpty())
        val complete = read { jobs.list(it, tenant, null, null, null, 2 * firstIds.size + 2) }
        assertEquals(2 * firstIds.size + 1, complete.size)
        val expected = mapOf(
            Triple(first.sequence, first.version, FIRST) to firstIds.toSet(),
            Triple(first.sequence, first.version, SECOND) to setOf(secondId),
            Triple(second.sequence, second.version, FIRST) to firstIds.toSet(),
        )
        val actual = complete.groupBy { Triple(it.causeVersion, it.ruleVersion.version, it.typeId) }
            .mapValues { (_, rows) -> rows.map { it.objectId }.toSet() }
        assertEquals(expected, actual)
        assertTrue(complete.all { it.cause == RecalculationCause.Activation(PACKAGE) })
        println("Zweite JVM ${restarted.process.pid()}, ${complete.size} Aufträge, keine Aktivierung mehr offen")
    }

    private fun prepare(url: String, registry: TypeRegistry): Pair<RuleStand, RuleStand> =
        activationComposition(url, registry, groupSize).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.now()))
            }
            val store = PostgresRegisteredObjectStore(registry.snapshots)
            app.unitOfWork.execute(scope) { tx ->
                for (id in firstIds) store.insertFixture(tx, tenant, objectAt(registry, id, FIRST, "old"))
                store.insertFixture(tx, tenant, objectAt(registry, secondId, SECOND, "fixed"))
                store.insertFixture(tx, tenant, objectAt(registry, UUID(2, 0), OTHER, "untouched"))
            }
            val keys = Freigabe()
            app.allowlistPort.apply(scope, keys.eintraege)
            fun activate(version: String, firstRule: String): RuleStand {
                val context = SecurityContext(
                    "operator", "USER", Freigabe.ISSUER, tenant.value, null, setOf("iam-admin"),
                    Instant.now(), UUID.randomUUID().toString(),
                )
                val file = RuleActivationPostgresTest.packageFile(version, "old", false, true, firstRule)
                val submitted = app.rules.submit(context, file, keys.nachweis(tenant, file)).stand
                return app.rules.activate(context, submitted.packageId, submitted.version, submitted.digest)
            }
            activate("1", FIRST) to activate("2", "first_updated")
        }

    private fun objectAt(registry: TypeRegistry, id: UUID, type: String, value: String) =
        ObjectInstance(
            tenant, id, type, checkNotNull(registry.snapshot(type)).version, 1, mapOf("label" to TypedValue.Text(value)),
        )

    private fun start(work: Path, url: String, phase: String): Child {
        val java = Path.of(System.getProperty("java.home"), "bin", "java")
        val classpath = checkNotNull(System.getProperty("openiam.durchstich.childClasspath"))
        val marker = work.resolve("$phase.ready")
        val log = work.resolve("$phase.log")
        val process = ProcessBuilder(
            java.toString(), "-Xms24m", "-Xmx192m", "-XX:ActiveProcessorCount=2", "-cp", classpath,
            RuleActivationChild::class.java.name, phase, tenant.value, marker.toString(), groupSize.toString(),
        ).redirectErrorStream(true).redirectOutput(log.toFile())
        ReferenzStartarchiv.bindChild(process)
        process.environment()["OPENIAM_ACTIVATION_PROBE_JDBC"] = url
        return Child(process.start(), marker, log)
    }

    private class Child(val process: Process, private val marker: Path, private val log: Path) {
        fun awaitFirstGroup(): String {
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(90)
            while (process.isAlive && !Files.exists(marker) && System.nanoTime() < deadline) Thread.sleep(25)
            check(Files.exists(marker)) { "Die erste Gruppe wurde nicht bestätigt. ${Files.readString(log)}" }
            return Files.readString(marker)
        }

        fun awaitCompletion() {
            check(process.waitFor(90, TimeUnit.SECONDS)) { "Der Aktivierungsworker endete nicht. ${Files.readString(log)}" }
            assertEquals(0, process.exitValue(), Files.readString(log))
        }

        fun kill() {
            if (process.isAlive) {
                process.destroyForcibly()
                check(process.waitFor(10, TimeUnit.SECONDS)) { "Die Test-JVM wurde nicht beendet" }
            }
        }
    }
}

/** Kindprozess des Durchstichs. Beide Starts verwenden denselben vorhandenen PostgreSQL-Bestand. */
object RuleActivationChild {
    @JvmStatic
    fun main(args: Array<String>) {
        enforceDeadline()
        val (phase, tenantKey, markerFile, configuredGroupSize) = args
        val url = checkNotNull(System.getenv("OPENIAM_ACTIVATION_PROBE_JDBC"))
        val tenant = TenantId(tenantKey)
        activationComposition(url, activationRegistry(), configuredGroupSize.toInt()).use { app ->
            when (phase) {
                "first" -> {
                    val group = app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant))
                    val marker = Path.of(markerFile)
                    val temporary = marker.resolveSibling("${marker.fileName}.tmp")
                    Files.writeString(temporary, "${ProcessHandle.current().pid()} ${group.processed} ${group.more}")
                    Files.move(temporary, marker, StandardCopyOption.ATOMIC_MOVE)
                    CountDownLatch(1).await(CHILD_DEADLINE_SECONDS, TimeUnit.SECONDS)
                    error("Der Elternprozess hat die erste JVM nicht beendet")
                }
                "restart" -> finish(app, tenant)
                else -> error("Unbekannte Phase $phase")
            }
        }
    }

    private fun enforceDeadline() {
        // Die Frist gilt auch beim Blockieren eines JDBC-Aufrufs oder beim Schließen des Workers.
        Thread({
            TimeUnit.SECONDS.sleep(CHILD_DEADLINE_SECONDS)
            Runtime.getRuntime().halt(CHILD_TIMEOUT_EXIT)
        }, "activation-probe-deadline").apply {
            isDaemon = true
            start()
        }
    }

    private fun finish(app: Basiskomposition, tenant: TenantId) {
        val jobs = PostgresRecalculationStore()
        val scope = TransactionScope.Tenant(tenant)
        check(app.unitOfWork.execute(scope) { app.tenants.find(it, tenant, LockMode.NONE)?.state } == TenantState.ACTIVE)
        app.worker(idleWait = Duration.ofMillis(20)).start().use { worker ->
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(80)
            while (app.unitOfWork.execute(scope) { jobs.openActivations(it, tenant).isNotEmpty() }) {
                check(System.nanoTime() < deadline) { "Offene Aktivierung nach Neustart: ${worker.lastFailure.get()}" }
                Thread.sleep(25)
            }
            worker.lastFailure.get()?.let { throw it }
        }
    }

    private const val CHILD_DEADLINE_SECONDS = 120L
}

private const val CHILD_TIMEOUT_EXIT = 124

private fun activationRegistry(): TypeRegistry = TypeRegistry.register("referenzanwendung", listOf(RuleActivationPostgresTest.Types()))

private fun activationComposition(url: String, registry: TypeRegistry, groupSize: Int) =
    Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
        identityLookupKeys = ReferenzStartarchiv.keys,
        identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        eventCausesCleanupBatchSize = groupSize)
