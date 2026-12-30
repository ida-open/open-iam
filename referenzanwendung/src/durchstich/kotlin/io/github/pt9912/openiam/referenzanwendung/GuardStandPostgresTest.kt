package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.RecordValue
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
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.nio.file.Path
import java.util.UUID
import java.util.concurrent.CompletableFuture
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
                val principal = if (self) MutationRightsFixture.OTHER_PRINCIPAL else "dritter"
                test.app.unitOfWork.execute(test.scope) { tx ->
                    PostgresStandCauseStore(test.objects).unite(tx, test.tenant, StandKey.Link(test.otherIdentity),
                        author(principal))
                }
                process(test, if (self) ErrorCode.OWN_ADVANTAGE_REJECTED else null)
            }
        }
    }

    /**
     * Die Probe setzt den Urheber im Speicher. Die Entfernung einer Quelle trägt slice-510.
     *
     * @spec LH-FA-50 Boundary (Hintergrundverarbeitung) g) Eigener Vorteil abgewiesen, fremder Vorteil zugelassen.
     * @spec SPEC-402 Nr. 7 f) Die Prüfung berücksichtigt den eingetragenen Urheber des Schutzendes.
     */
    @Test
    fun `der Urheber der Schutzlage verhindert nur den eigenen Vorteil`() {
        for (self in listOf(false, true)) {
            fixture("protection-$self").use { test ->
                val principal = if (self) MutationRightsFixture.OTHER_PRINCIPAL else "dritter"
                val key = StandKey.Protection("identity", "x_department")
                test.app.unitOfWork.execute(test.scope) { tx ->
                    PostgresStandCauseStore(test.objects).unite(tx, test.tenant, key, author(principal))
                }
                process(test, if (self) ErrorCode.OWN_ADVANTAGE_REJECTED else null)
                val position = StandKey.Position("identity", test.otherIdentity, "x_department")
                assertEquals(!self, test.standCause(position).actors.any { it.principalId == principal })
            }
        }
    }

    /**
     * @spec LH-FA-50 g) Die erste Position führt den Auslöser des Befehls und den Urheber der Schutzlage.
     * @spec SPEC-402 Nr. 7 f) Eine neu angelegte Identität übernimmt die Schutzlage des verlangten Attributs.
     */
    @Test
    fun `die erste Position der neuen Identität trägt den Urheber der Schutzlage`() {
        MutationRightsFixture(url, "protection-create", archive.archive()).use { test ->
            val owner = MutationRightsFixture.OTHER_PRINCIPAL
            val key = StandKey.Protection("identity", "x_department")
            test.app.unitOfWork.execute(test.scope) { tx ->
                PostgresStandCauseStore(test.objects).unite(tx, test.tenant, key, author(owner))
            }
            val step = ProcessCommandContext(test.tenant, ProcessRef("paket", "fuehren", "1.0.0"), UUID.randomUUID(),
                "anlegen", "anlegen", null, author("operator"), UUID.randomUUID().toString(), emptyList())
            val result = test.app.unitOfWork.execute(test.scope) { tx ->
                PostgresCounterStore().lock(tx, test.tenant, CounterKey.Rights, CounterMode.EXCLUSIVE)
                test.app.boundProcessCommand("CREATE_OBJECT").execute(tx, step, mapOf(
                    "typeId" to TypedValue.Text("identity"), "properties.x_department" to TypedValue.Text(TEAM_VALUE),
                ))
            }
            val position = StandKey.Position("identity", checkNotNull(result.resourceId), "x_department")
            assertEquals(setOf(owner, "operator"), test.standCause(position).actors.map { it.principalId }.toSet())
        }
    }

    /** @spec SPEC-402 Nr. 7 i) Der angewandte Sperrvermerk gibt unbekannte Urheber an den Schritt weiter. */
    @Test
    fun `nach dem Entfernen durch den Archivvermerk fehlt die Herkunft im Prozess`() {
        fixture("guard-mark").use { test ->
            val source = link(test)
            test.applyUnlink(source.first)
            assertTrue(test.standCause(StandKey.Link(test.otherIdentity)).unknown)
            process(test, ErrorCode.CAUSES_MISSING)
        }
    }

    private fun process(test: MutationRightsFixture, rejection: ErrorCode?) {
        val holder = test.otherIdentity
        val before = checkNotNull(test.versionOf("identity", holder))
        val audits = test.updateAudits(holder)
        test.activateBytes(MutationRightsModel.linkCommand(holder))
        test.updateIdentity(test.actorIdentity, "x_given_name", "start", "ausloeser", test.context)
        test.drainProcesses()
        val state = if (rejection == null) "COMPLETED" else "FAILED"
        assertEquals(listOf(state), test.instances("abteilung_setzen", test.actorIdentity))
        assertEquals(if (rejection == null) before + 1 else before, test.versionOf("identity", holder))
        val department = if (rejection == null) TEAM_VALUE else "vertrieb"
        assertEquals(TypedValue.Text(department), test.calculated("identity", holder, "x_department").first)
        if (rejection != null) {
            assertEquals(listOf("REJECTED" to rejection.name), test.updateAudits(holder).drop(audits.size))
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

    private fun execute(test: MutationRightsFixture, snapshot: Boolean, backend: CompletableFuture<Int>? = null) {
        val step = ProcessCommandContext(
            test.tenant, ProcessRef("paket", "fuehren", "1.0.0"), UUID.randomUUID(), "setzen", "setzen", null,
            author("operator"), UUID.randomUUID().toString(), emptyList(),
        )
        val port = test.app.boundUpdateCommand()
        val connections = {
            test.connect().also { db ->
                if (backend != null) {
                    db.createStatement().use { statement ->
                        statement.executeQuery("SELECT pg_backend_pid()").use { rows ->
                            check(rows.next())
                            backend.complete(rows.getInt(1))
                        }
                    }
                }
            }
        }
        val work = if (snapshot) PostgresUnitOfWork.rightsSnapshot(connections) else PostgresUnitOfWork(connections)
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
            val backend = CompletableFuture<Int>()
            val work = FutureTask { execute(test, snapshot, backend) }
            try {
                val linkId = link(test).second
                test.app.unitOfWork.execute(test.scope) { tx ->
                    val change = Record(mapOf("revision" to TypedValue.Integer(2)))
                    check(test.records.update(tx, test.tenant, "iam_source_revision",
                        emptyList(), Record(emptyMap()), change))
                    check(test.records.delete(tx, test.tenant, "iam_source_link", listOf(RecordValue.Uuid(linkId)),
                        Record(mapOf("version" to TypedValue.Integer(1)))))
                    PostgresStandCauseStore(test.objects).unite(tx, test.tenant, StandKey.Link(test.otherIdentity),
                        author(MutationRightsFixture.OTHER_PRINCIPAL))
                    Thread(work).start()
                    awaitRevisionLock(test, backend.get(10, TimeUnit.SECONDS), work)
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

    private fun link(test: MutationRightsFixture): Pair<UUID, UUID> {
        val source = RecordValue.Uuid(UUID.randomUUID())
        val link = RecordValue.Uuid(UUID.randomUUID())
        val first = TypedValue.Integer(1)
        test.app.unitOfWork.execute(test.scope) { tx ->
            if (test.records.get(tx, test.tenant, "iam_source_revision", emptyList(), LockMode.EXCLUSIVE) == null) {
                test.records.insert(tx, test.tenant, "iam_source_revision", Record(mapOf("revision" to first)))
            }
            test.records.insert(tx, test.tenant, "iam_source", Record(mapOf(
                "source_id" to source, "state" to TypedValue.Text("ACTIVE"), "version" to first,
                "effective_version" to first,
            )))
            val columns = listOf(mapOf("column" to "name", "attributeId" to "x_given_name", "led" to true))
            test.records.insert(tx, test.tenant, "iam_source_configuration", Record(mapOf(
                "source_id" to source, "config_version" to first, "columns" to RecordValue.Json(CanonicalJson.write(columns)),
            )))
            test.records.insert(tx, test.tenant, "iam_source_link", Record(mapOf(
                "source_id" to source, "link_id" to link, "identity_id" to RecordValue.Uuid(test.otherIdentity),
                "key_id" to TypedValue.Text("active"), "correlation_mac" to TypedValue.Text("0".repeat(43)),
                "version" to first,
            )))
        }
        return source.value to link.value
    }

    /** Die gemeinsame Schlüsselsperre der Satztabelle liegt vor dem FOR SHARE der Zeile. */
    private fun awaitRevisionLock(test: MutationRightsFixture, backend: Int, work: FutureTask<Unit>) {
        val sql = "SELECT EXISTS (SELECT 1 FROM pg_stat_activity WHERE pid = ? " +
            "AND query LIKE '%pg_advisory_xact_lock_shared%' AND cardinality(pg_blocking_pids(pid)) > 0)"
        test.connect().use { db ->
            db.prepareStatement(sql).use { statement ->
                statement.setInt(1, backend)
                val limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
                while (System.nanoTime() < limit) {
                    if (statement.executeQuery().use { it.next() && it.getBoolean(1) }) return
                    if (work.isDone) work.get()
                    Thread.sleep(10)
                }
                error("Prozess wartet nicht auf die Verknüpfungslage")
            }
        }
    }
}
