package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_VALUE
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.util.UUID
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit

/** Prozessprüfung der Verknüpfungslage im Kontext einer aktiven Rolle (SPEC-402 Nr. 7 f)). */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GuardStandPostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("guard_stand", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("guard-stand-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /** @spec SPEC-402 Nr. 7 f) Der Urheber der Verknüpfungslage überschreibt den Stand nicht zu eigenen Gunsten. */
    @Test
    fun `nur der Urheber der Verknuepfung sperrt seinen Vorteil`() {
        for (self in listOf(false, true)) {
            fixture("stand-guard-$self").use { test ->
                val before = test.versionOf("identity", test.otherIdentity)
                test.app.unitOfWork.execute(test.scope) { tx ->
                    PostgresStandCauseStore(test.objects).unite(tx, test.tenant, StandKey.Link(test.otherIdentity),
                        author(if (self) MutationRightsFixture.OTHER_PRINCIPAL else "dritter"))
                }
                if (self) {
                    rejected(test)
                    assertEquals(before, test.versionOf("identity", test.otherIdentity))
                } else {
                    execute(test, false)
                    assertEquals(checkNotNull(before) + 1, test.versionOf("identity", test.otherIdentity))
                }
            }
        }
    }

    /** @spec SPEC-402 Nr. 7 d) READ COMMITTED liest nach der Sperre den festgeschriebenen Urheber. */
    @Test
    fun `die Sperre des Quellstands geht der Lesung der Verknuepfung vor`() =
        inParallel(false)

    /** @spec SPEC-402 Nr. 7 d) REPEATABLE READ verlangt einen neuen Versuch nach Fortschreibung. */
    @Test
    fun `im Rechtesnapshot endet der Befehl ohne Wirkung und die Wiederholung sieht die Verknuepfung`() =
        inParallel(true)

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive()).also { test ->
        test.prepareBackground()
        val holder = test.otherIdentity
        test.updateIdentity(holder, "x_department", TEAM_VALUE, "team", test.context)
        test.drainProcesses()
        test.calculateAll()
        test.drainProcesses()
        test.calculateAll()
        test.updateIdentity(holder, "x_department", "vertrieb", "wechsel", test.context)
        test.drainProcesses()
        test.calculateAll()
        assertEquals(listOf(Triple(holder, "ACTIVE", "RULE")), test.teamAssignments())
    }

    private fun author(principalId: String) = CauseSet.of(setOf(CauseOrigin.COMMAND),
        setOf(ActorRecord("https://idp.example", principalId)))

    private fun execute(test: MutationRightsFixture, snapshot: Boolean) {
        val step = ProcessCommandContext(
            test.tenant, ProcessRef("paket", "fuehren", "1.0.0"), UUID.randomUUID(), "setzen", "setzen", null,
            author("operator"), UUID.randomUUID().toString(),
        )
        val port = test.app.boundUpdateCommand()
        val work = if (snapshot) PostgresUnitOfWork.rightsSnapshot(test::connect) else test.app.unitOfWork
        work.execute(test.scope) { tx ->
            if (!snapshot) PostgresCounterStore().lock(tx, test.tenant, CounterKey.Rights, CounterMode.EXCLUSIVE)
            port.execute(tx, step, mapOf(
                "typeId" to TypedValue.Text("identity"), "objectId" to TypedValue.Text(test.otherIdentity.toString()),
                "properties.x_department" to TypedValue.Text(TEAM_VALUE),
            ))
        }
    }

    private fun rejected(test: MutationRightsFixture) {
        val rejected = assertThrows<CommandRejected> { execute(test, false) }
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED.name, rejected.reasonCode)
    }

    private fun inParallel(snapshot: Boolean) {
        fixture("guard-lock-$snapshot").use { test ->
            val before = test.versionOf("identity", test.otherIdentity)
            val work = FutureTask { execute(test, snapshot) }
            try {
                test.app.unitOfWork.execute(test.scope) { tx ->
                    val table = "iam_source_revision"
                    val revision = Record(mapOf("revision" to TypedValue.Integer(1)))
                    if (test.records.get(tx, test.tenant, table, emptyList(), LockMode.EXCLUSIVE) == null) {
                        test.records.insert(tx, test.tenant, table, revision)
                    }
                }
                test.app.unitOfWork.execute(test.scope) { tx ->
                    val change = Record(mapOf("revision" to TypedValue.Integer(2)))
                    check(test.records.update(tx, test.tenant, "iam_source_revision",
                        emptyList(), Record(emptyMap()), change))
                    PostgresStandCauseStore(test.objects).unite(tx, test.tenant, StandKey.Link(test.otherIdentity),
                        author(MutationRightsFixture.OTHER_PRINCIPAL))
                    Thread(work).start()
                    awaitRevisionLock(test)
                }
                val failure = assertThrows<ExecutionException> { work.get(15, TimeUnit.SECONDS) }.cause
                if (snapshot) {
                    assertEquals(TransactionFailed.Kind.CONFLICT, (failure as TransactionFailed).kind)
                    rejected(test)
                } else {
                    assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED.name, (failure as CommandRejected).reasonCode)
                }
                assertEquals(before, test.versionOf("identity", test.otherIdentity))
            } finally {
                work.cancel(true)
            }
        }
    }

    private fun awaitRevisionLock(test: MutationRightsFixture) {
        test.connect().use { db ->
            val sql = "SELECT EXISTS (SELECT 1 FROM pg_stat_activity WHERE datname=current_database() " +
                "AND query LIKE '%iam_source_revision%FOR SHARE%' AND cardinality(pg_blocking_pids(pid)) > 0)"
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
            db.prepareStatement(sql).use { statement ->
                while (System.nanoTime() < deadline) {
                    if (statement.executeQuery().use { it.next() && it.getBoolean(1) }) return
                    Thread.sleep(10)
                }
            }
            error("Prozess wartet nicht auf die Verknüpfungslage")
        }
    }
}
