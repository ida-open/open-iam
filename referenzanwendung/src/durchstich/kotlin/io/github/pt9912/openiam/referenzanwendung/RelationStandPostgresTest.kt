package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.iam.types.access.AccessOffer
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Das Testprofil deklariert am Typ identity eine frei schreibbare Beziehung zur Mappe. */
class RelationStandPostgresTest {
    private val registry = TypeRegistry.register("referenzanwendung", listOf(ProbeTypes))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val stands = PostgresStandCauseStore(objects)
    private val records = PostgresRecordStore()
    private val tenant = TenantId("relation-stand")
    private val scope = TransactionScope.Tenant(tenant)
    private val keys = PgLookupKeys().apply { register(tenant) }
    private val identity = UUID.randomUUID()
    private val folder = UUID.randomUUID()
    private val linkId = RecordValue.Uuid(UUID.randomUUID())
    private val author = ActorRecord("https://idp.example", "unlink")
    private val trigger = ActorRecord("https://idp.example", "process")
    private lateinit var url: String

    private fun start(archive: ArchivePostgresFixture) = archive.archive().let { ports ->
        Basiskomposition({ DriverManager.getConnection(url) }, registry = registry, identityLookupKeys = keys,
            identityDeletionArchive = ports, identityMarkArchive = ports)
    }

    private fun prepare(app: Basiskomposition) = app.unitOfWork.execute(TransactionScope.Installation) { tx ->
        app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
    }

    private fun insert(tx: Transaction, type: String, id: UUID, fields: Map<String, ObjectValue> = emptyMap()) {
        val version = checkNotNull(registry.snapshot(type)).version
        objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, version, 1, fields))
    }

    /**
     * Die Probe liest die Angebotslagen. Die Prüfung am folgenden Relationsbefehl trägt slice-750.
     *
     * @spec LH-FA-50 m) Nach Anwendung des Löschprotokolls tragen beide Angebotslagen unbekannte Urheber.
     * @spec SPEC-423 Nr. 4 b) Die Löschung vereinigt in beide Lagen bei weiter bestehendem zweitem Angebot.
     */
    @Test
    fun `der Neustart vereinigt das Löschprotokoll in beide Angebotslagen`(@TempDir work: Path) {
        url = installDerivedSchema("offer_restart", Referenzschema.registry(registry), work)
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        ArchivePostgresFixture(work.resolve("archiv")).use { archive ->
            start(archive).use { app ->
                prepare(app)
                app.unitOfWork.execute(scope) { tx ->
                    insert(tx, "access_offer", first, offer("membership"))
                    insert(tx, "access_offer", second, offer("backup"))
                }
            }
            archive.archive().append(DeletionEntry(tenant, first, Instant.EPOCH))
            start(archive).use { app ->
                app.unitOfWork.execute(scope) { tx ->
                    assertNull(objects.find(tx, tenant, "access_offer", first, false))
                    assertEquals(second, objects.find(tx, tenant, "access_offer", second, false)?.id)
                    val deleted = CauseSet.of(setOf(CauseOrigin.OPERATION, CauseOrigin.DELETION), emptySet(), unknown = true)
                    assertEquals(deleted, stands.read(tx, tenant, StandKey.Offers("membership"), null))
                    assertEquals(deleted, stands.read(tx, tenant, StandKey.Offers("owner"), null))
                    assertEquals(false, stands.read(tx, tenant, StandKey.Offers("backup"), null).unknown)
                }
            }
        }
    }

    private fun offer(relation: String) = mapOf(
        "name" to TypedValue.Text(relation), "description" to TypedValue.Text("Zugriff"),
        "relationTypeId" to TypedValue.Text(relation), "responsibleRelationTypeId" to TypedValue.Text("owner"),
        "approvalRequired" to TypedValue.Bool(true), "approvalStages" to ObjectValue.TextList(listOf("OWNERS")),
        "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
    )

    /**
     * @spec LH-FA-50 g) Die Kante übernimmt allein den Auslöser des Befehls.
     * @spec SPEC-402 Nr. 7 f) An der Zielidentität zählt die Verknüpfungslage nicht zum Relationsbefehl.
     */
    @Test
    fun `die Verknüpfung allein am Ziel trägt keine Urheber zur Kante bei`(@TempDir work: Path) {
        url = installDerivedSchema("relation_target", Referenzschema.registry(registry), work)
        ArchivePostgresFixture(work.resolve("archiv")).use { archive ->
            start(archive).use { app ->
                prepare(app)
                app.unitOfWork.execute(scope, ::seed)
                app.unitOfWork.execute(scope, ::unlink)
                app.unitOfWork.execute(scope) { tx -> create(app, tx, "owner", folder, identity) }
                app.unitOfWork.execute(scope) { tx ->
                    assertEquals(setOf(author), stands.read(tx, tenant, StandKey.Link(identity), null).actors)
                    assertEquals(setOf(trigger), stands.read(tx, tenant, StandKey.Edges("folder", folder, "owner"), null).actors)
                }
            }
        }
    }

    /**
     * @spec LH-FA-50 g) Die Kante führt auch den Urheber der vorangegangenen Entknüpfung an der Quelle.
     * @spec SPEC-402 Nr. 7 d) und f) Der wartende Prozess liest den Entknüpfenden nach der Sperre.
     */
    @Test
    fun `Entknüpfen zuerst bringt den Urheber in die Kantenmenge`(@TempDir work: Path) = compete(work, true)

    /**
     * @spec LH-FA-50 g) Die Kante bleibt ohne den Urheber der nachfolgenden Entknüpfung an der Quelle.
     * @spec SPEC-440 Nr. 5 d) Der Relationsbefehl hält die Quellsperre bis zum Commit.
     */
    @Test
    fun `Entknüpfen wartet auf den Commit des Relationsbefehls`(@TempDir work: Path) = compete(work, false)

    private fun compete(work: Path, unlinkFirst: Boolean) {
        url = installDerivedSchema("relation_lock_$unlinkFirst", Referenzschema.registry(registry), work)
        ArchivePostgresFixture(work.resolve("archiv")).use { archive ->
            start(archive).use { app ->
                prepare(app)
                app.unitOfWork.execute(scope, ::seed)
                fun step(tx: Transaction, removing: Boolean) {
                    if (removing) unlink(tx) else create(app, tx)
                }
                val backend = CompletableFuture<Int>()
                val waiting = FutureTask<Unit> {
                    val unit = PostgresUnitOfWork({
                        DriverManager.getConnection(url).also { db ->
                            db.createStatement().use { statement ->
                                statement.executeQuery("SELECT pg_backend_pid()").use { rows ->
                                    check(rows.next())
                                    backend.complete(rows.getInt(1))
                                }
                            }
                        }
                    })
                    unit.execute(scope) { tx -> step(tx, !unlinkFirst) }
                }
                try {
                    app.unitOfWork.execute(scope) { tx ->
                        step(tx, unlinkFirst)
                        Thread(waiting).start()
                        awaitLock(backend.get(10, TimeUnit.SECONDS), waiting, unlinkFirst)
                    }
                    waiting.get(15, TimeUnit.SECONDS)
                } finally {
                    waiting.cancel(true)
                }
                app.unitOfWork.execute(scope) { tx ->
                    val edge = stands.read(tx, tenant, StandKey.Edges("identity", identity, "membership"), null)
                    assertEquals(if (unlinkFirst) setOf(trigger, author) else setOf(trigger), edge.actors)
                    assertEquals(setOf(author), stands.read(tx, tenant, StandKey.Link(identity), null).actors)
                }
            }
        }
    }

    private fun awaitLock(pid: Int, waiting: FutureTask<Unit>, shared: Boolean) {
        val lock = if (shared) "pg_advisory_xact_lock_shared" else "pg_advisory_xact_lock"
        val sql = "SELECT EXISTS (SELECT 1 FROM pg_stat_activity WHERE pid = ? " +
            "AND query LIKE '%$lock(%' AND cardinality(pg_blocking_pids(pid)) > 0)"
        DriverManager.getConnection(url).use { db ->
            db.prepareStatement(sql).use { statement ->
                statement.setInt(1, pid)
                val limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
                while (System.nanoTime() < limit) {
                    if (statement.executeQuery().use { it.next() && it.getBoolean(1) }) return
                    if (waiting.isDone) error("Zweite Transaktion lief durch: ${waiting.get()}")
                    Thread.sleep(10)
                }
                error("Keine blockierte Quellsperre")
            }
        }
    }

    private fun seed(tx: Transaction) {
        insert(tx, "identity", identity)
        insertActiveLifecycle(tx, tenant, identity, Instant.EPOCH)
        insert(tx, "folder", folder)
        val one = TypedValue.Integer(1)
        records.insert(tx, tenant, "iam_source_revision", Record(mapOf("revision" to one)))
        val source = RecordValue.Uuid(UUID.randomUUID())
        records.insert(tx, tenant, "iam_source", Record(mapOf(
            "source_id" to source, "state" to TypedValue.Text("ACTIVE"), "version" to one, "effective_version" to one,
        )))
        records.insert(tx, tenant, "iam_source_link", Record(mapOf(
            "source_id" to source, "link_id" to linkId, "identity_id" to RecordValue.Uuid(identity),
            "key_id" to TypedValue.Text("active"), "correlation_mac" to TypedValue.Text("0".repeat(43)), "version" to one,
        )))
    }

    private fun unlink(tx: Transaction) {
        check(records.update(tx, tenant, "iam_source_revision", emptyList(), Record(emptyMap()),
            Record(mapOf("revision" to TypedValue.Integer(2)))))
        check(records.delete(tx, tenant, "iam_source_link", listOf(linkId), Record(mapOf("version" to TypedValue.Integer(1)))))
        stands.unite(tx, tenant, StandKey.Link(identity), CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(author)))
    }

    private fun create(
        app: Basiskomposition, tx: Transaction, relation: String = "membership",
        source: UUID = identity, target: UUID = folder,
    ) {
        PostgresCounterStore().lock(tx, tenant, CounterKey.Rights, CounterMode.EXCLUSIVE)
        val step = ProcessCommandContext(tenant, ProcessRef("paket", "zuordnen", "1.0.0"), UUID.randomUUID(),
            "ausfuehren", "zuordnen", null, CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(trigger)), UUID.randomUUID().toString(), emptyList())
        val result = app.boundProcessCommand("CREATE_RELATION").execute(tx, step, mapOf(
            "relationTypeId" to TypedValue.Text(relation), "sourceId" to TypedValue.Text(source.toString()),
            "targetId" to TypedValue.Text(target.toString()),
        ))
        assertEquals(CommandResult.Outcome.APPLIED, result.outcome)
    }

    private object ProbeTypes : TypeModuleProvider {
        override val types = listOf(Identity::class.java, Folder::class.java, AccessOffer::class.java)
    }

    @ObjectType("identity")
    @Relation(id = "membership", target = "folder", min = 0)
    @Relation(id = "backup", target = "folder", min = 0)
    private class Identity

    @ObjectType("folder")
    @Relation(id = "owner", target = "identity", min = 0)
    private class Folder
}
