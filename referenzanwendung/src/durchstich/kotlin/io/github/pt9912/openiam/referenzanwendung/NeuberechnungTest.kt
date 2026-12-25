package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.referenzanwendung.beispiele.Hintergrundarbeit
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.nio.file.Path
import java.util.Properties
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Regelpaket und dauerhafte Neuberechnung gegen PostgreSQL (LH-FA-03): Das Paket der Referenzanwendung wird übergeben
 * und aktiviert, Anlage und Änderung einer Identität legen im Commit Aufträge an, der Worker schreibt `x_display_name`
 * zurück. Jeder Fall arbeitet in eigenen Mandanten.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class NeuberechnungTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val freigabe = Freigabe()
    private val app = Basiskomposition(connections,
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
    )

    private val catalogTables = listOf(
        "blf_rule_package_receipt", "blf_rule_package_lifecycle", "blf_rule_package_state", "blf_rule_package_sequence",
    )

    @AfterAll
    fun closeApp() {
        app.close()
    }

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    private fun tenant(): String {
        val id = "t-" + UUID.randomUUID().toString().take(8)
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(TenantId(id)), TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(TenantId(id)), freigabe.eintraege)
        return id
    }

    private fun context(tenant: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant, identityId = null,
        permissions = setOf("iam-admin"), authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )

    /**
     * @spec SPEC-460 Nr. 9
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `Neuberechnung speichert den Monatstag als typisiertes Datum`(@TempDir work: Path) {
        val registry = TypeRegistry.register("referenzanwendung", listOf(DateCalculationTypes))
        val url = installDerivedSchema("calculation_date", Referenzschema.registry(registry), work)
        val grants = Basiskomposition.GRANTS + listOf("object.create", "object.read").map {
            Grant("iam-admin", it, "date_calculation")
        }
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { installed ->
            val tenant = "date-calculation"
            installed.unitOfWork.execute(TransactionScope.Installation) { tx ->
                installed.tenants.insert(tx, Tenant(TenantId(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            installed.allowlistPort.apply(TransactionScope.Tenant(TenantId(tenant)), freigabe.eintraege)
            val file = """{"formatVersion":"1","packageId":"date","version":"1","schemaRefs":["date_calculation"],
                "rules":[{"ruleId":"date","typeId":"date_calculation","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"due","value":{"op":"dateAdd","args":[
                {"op":"attr","source":"resource","name":"start"},
                {"op":"literal","type":"INTEGER","value":"1"},
                {"op":"literal","type":"TEXT","value":"MONTHS"}]}}}]}""".toByteArray()
            val stand = submit(installed, tenant, file)
            installed.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            finishEmptyActivation(installed, tenant)
            val created = installed.commands.create(context(tenant), ObjectCreation("create-date", "date_calculation",
                mapOf("start" to ObjectValue.Date(LocalDate.parse("2026-01-31")))))
            val claimed = checkNotNull(installed.recalculation.claim(TenantId(tenant)))
            assertEquals(listOf(created.objectId), claimed.map { it.objectId })
            claimed.forEach { assertEquals(JobOutcome.COMPLETED, installed.recalculation.process(it)) }
            val stored = installed.queries.get(context(tenant), "date_calculation", created.objectId)
            assertEquals(ObjectValue.Date(LocalDate.parse("2026-02-28")), stored.properties["due"])
        }
    }

    /**
     * Beispiel der Anleitung in einer eigenen Datenbank: Die gestarteten Worker schließen die Aktivierung ab und
     * rechnen den Anzeigenamen. Das Beispiel beendet die Neuberechnung, die Komposition danach die Prozesse; dann läuft
     * keiner ihrer Fäden.
     *
     * @spec SPEC-026
     * @spec SPEC-279 Nr. 2 d)
     */
    @Test
    fun `das Beispiel zur Hintergrundarbeit rechnet einen Auftrag und beendet seine Faeden`(@TempDir work: Path) {
        val registry = Basiskomposition.registry()
        val url = installDerivedSchema("beispiel_hintergrundarbeit", Referenzschema.registry(registry), work)
        val before = Thread.getAllStackTraces().keys.toSet()
        fun started() = (Thread.getAllStackTraces().keys - before).map { it.name }
            .filter { it.startsWith("recalculation-") || it.startsWith("process-step-") }.sorted()
        Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive,
            identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { installed ->
            val tenant = "beispiel-hintergrundarbeit"
            installed.unitOfWork.execute(TransactionScope.Installation) { tx ->
                installed.tenants.insert(tx, Tenant(TenantId(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            installed.allowlistPort.apply(TransactionScope.Tenant(TenantId(tenant)), freigabe.eintraege)
            install(installed, tenant)
            val created = create(installed, tenant)
            fun displayName() =
                installed.queries.get(context(tenant), "identity", created.objectId).properties["x_display_name"]
            assertNull(displayName())

            Hintergrundarbeit(installed).use { arbeit ->
                arbeit.starten()
                assertEquals(listOf("process-step-0", "process-step-1", "recalculation-0"), started())
                val deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos()
                while (displayName() == null) {
                    check(System.nanoTime() < deadline) { "Kein Anzeigename; Fehler: ${arbeit.letzteFehler()}" }
                    Thread.sleep(20)
                }
                assertEquals(emptyList<Throwable>(), arbeit.letzteFehler())
            }
            assertEquals(TypedValue.Text("Ada Lovelace"), displayName())
            assertEquals(listOf("process-step-0", "process-step-1"), started())
        }
        assertEquals(emptyList<String>(), started())
    }

    /** Schließt die Aktivierung im leeren Mandanten für Fälle ab, die spätere Objektänderungen beobachten. */
    private fun finishEmptyActivation(app: Basiskomposition, tenant: String) {
        val scope = WorkScope.Tenant(TenantId(tenant))
        assertEquals(WorkResult(0, false), app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, scope))
    }

    private fun names(given: String, family: String) =
        mapOf("x_given_name" to TypedValue.Text(given), "x_family_name" to TypedValue.Text(family))

    private fun submit(app: Basiskomposition, tenant: String, file: ByteArray, approval: ByteArray = file) =
        app.rules.submit(context(tenant), file, freigabe.nachweis(TenantId(tenant), approval)).stand

    private fun install(app: Basiskomposition, tenant: String) {
        val stand = submit(app, tenant, Basiskomposition.anzeigename())
        app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
    }

    private fun create(
        app: Basiskomposition, tenant: String, given: String = "Ada", family: String = "Lovelace",
        commandId: String = "anlage-1",
    ): ObjectWriteResult = app.commands.create(context(tenant), ObjectCreation(commandId, "identity", names(given, family)))

    private fun <T> query(sql: String, vararg args: Any, read: (ResultSet) -> T): List<T> = connections().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            args.forEachIndexed { index, arg -> statement.setObject(index + 1, arg) }
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    private fun count(table: String, tenant: String): Int =
        query("SELECT count(*) FROM $table WHERE tenant_id = ?", tenant) { it.getInt(1) }.single()

    private fun jobs(tenant: String): List<Pair<String, Long>> =
        query("SELECT status, cause_version FROM blf_recalculation_job WHERE tenant_id = ? ORDER BY cause_version", tenant) {
            it.getString(1) to it.getLong(2)
        }

    private fun identity(tenant: String, id: UUID): Pair<String?, Long> =
        query("SELECT x_display_name, version FROM obj_identity WHERE tenant_id = ? AND id = ?", tenant, id) {
            it.getString(1) to it.getLong(2)
        }.single()

    private fun awaitCompleted(vararg tenants: String) {
        val deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos()
        while (tenants.any { tenant -> jobs(tenant).any { it.first != "COMPLETED" } }) {
            check(System.nanoTime() < deadline) { "Aufträge nicht abgeschlossen: ${tenants.map(::jobs)}" }
            Thread.sleep(20)
        }
    }

    /** Liest die Kette eines Mandanten und prüft Wurzel, Verknüpfung und jeden Hash (SPEC-249), samt Stand der Regel. */
    private fun chain(tenant: String): List<AuditEventDraft> {
        val rows = query(
            "SELECT audit_id, actor_issuer, actor_principal_id, action, object_kind, object_type_id, object_id, " +
                "object_version, occurred_at, correlation_id, outcome, reason_code, rule_package_id, rule_package_version, " +
                "previous_hash, event_hash, drift, payload FROM blf_audit WHERE tenant_id = ? ORDER BY sequence",
            tenant,
        ) {
            val version = it.getLong(8).takeUnless { _ -> it.wasNull() }
            val header = AuditJson.StoredHeader(
                TenantId(tenant), null, it.getObject(1, UUID::class.java), it.getString(4),
                Instant.parse(it.getString(9)), it.getString(10), it.getString(11),
            )
            val body = AuditJson.InstallationPayload(
                Actor(it.getString(2), it.getString(3)),
                ObjectRef(it.getString(5), it.getString(6), it.getString(7), version),
                it.getString(12), it.getString(13), it.getString(14),
                null, AuditJson.readDrift(it.getString(17)), null,
            )
            val draft = AuditJson.readTenantDraft(header, body, it.getString(18))
            Triple(draft, it.getString(15), it.getString(16))
        }
        rows.forEachIndexed { index, (draft, previous, hash) ->
            assertEquals(if (index == 0) Sha256.hex(tenant) else rows[index - 1].third, previous)
            assertEquals(ChainedAuditWriter.eventHash(draft, previous), hash)
        }
        return rows.map { it.first }
    }

    /**
     * @spec LH-FA-03.a Nr. 2 Neuer Anzeigename nach Änderung des gelesenen Familiennamens
     * @spec SPEC-249 Verkettung und Hash des Rückschreibens
     */
    @Test
    fun `Paket aktivieren, dann rechnen Anlage und Aenderung eines gelesenen Attributs den Anzeigenamen neu`() {
        val tenant = tenant()
        install(app, tenant)
        finishEmptyActivation(app, tenant)
        val created = create(app, tenant)
        assertEquals(listOf("PENDING" to 1L), jobs(tenant))
        app.worker(idleWait = Duration.ofMillis(20)).start().use { worker ->
            awaitCompleted(tenant)
            assertEquals("Ada Lovelace" to 2L, identity(tenant, created.objectId))

            app.commands.update(context(tenant), ObjectUpdate("u-1", "identity", created.objectId, 2, mapOf("x_email" to TypedValue.Text("ada@example.org"))))
            assertEquals(1, jobs(tenant).size)
            app.commands.update(context(tenant), ObjectUpdate("u-2", "identity", created.objectId, 3, mapOf("x_family_name" to TypedValue.Text("Byron"))))
            awaitCompleted(tenant)
            assertEquals("Ada Byron" to 5L, identity(tenant, created.objectId))
            assertNull(worker.lastFailure.get())
        }
        val stored = app.queries.get(context(tenant), "identity", created.objectId)
        assertEquals(TypedValue.Text("Ada Byron"), stored.properties["x_display_name"])

        val chain = chain(tenant)
        assertEquals(
            listOf("ALLOWLIST_CHANGE", "RULE_PACKAGE_CHANGE", "RULE_PACKAGE_CHANGE", "OBJECT_CREATE", "OBJECT_UPDATE", "OBJECT_UPDATE", "OBJECT_UPDATE", "OBJECT_UPDATE"),
            chain.map { it.action },
        )
        val writeBacks = chain.filter { it.rulePackageId != null }
        assertEquals(listOf(2L, 5L), writeBacks.map { it.objectRef.version })
        assertEquals(setOf(Actor("system", "recalculation") to ("anzeigename" to "1.0.0")), writeBacks.map { it.actor to (it.rulePackageId to it.rulePackageVersion) }.toSet())
        assertEquals(5, count("blf_outbox", tenant))
    }

    /**
     * @spec SPEC-460 Nr. 8 Zeichenintervall und Begrenzung auf die Textlänge
     * @spec SPEC-460 Nr. 10 a) Fehlendes Argument ergibt einen fehlenden Wert
     * @spec SPEC-461 Nr. 2 Fehlender berechneter Wert bleibt ungesetzt
     */
    @Test
    fun `Textregel schneidet Codepunkte aus und laesst fehlende Werte ungesetzt`() {
        val tenant = tenant()
        val file = """
            {
              "formatVersion": "1",
              "packageId": "textprobe",
              "version": "1.0.0",
              "schemaRefs": ["identity"],
              "rules": [{
                "ruleId": "display_name", "typeId": "identity",
                "effect": {
                  "kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "x_display_name",
                  "value": {"op": "substring", "args": [
                    {"op": "attr", "source": "resource", "name": "x_given_name"},
                    {"op": "literal", "type": "INTEGER", "value": "1"},
                    {"op": "literal", "type": "INTEGER", "value": "3"}
                  ]}
                }
              }]
            }
        """.trimIndent().encodeToByteArray()
        val stand = submit(app, tenant, file)
        app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
        finishEmptyActivation(app, tenant)
        val exact = create(app, tenant, "A😀字", commandId = "text-exakt")
        val clamped = create(app, tenant, "A😀", commandId = "text-begrenzt")
        val missing = app.commands.create(context(tenant), ObjectCreation(
            "text-fehlend", "identity", mapOf("x_family_name" to TypedValue.Text("Lovelace")),
        ))

        val claimed = checkNotNull(app.recalculation.claim(TenantId(tenant)))
        assertEquals(setOf(exact.objectId, clamped.objectId, missing.objectId), claimed.map { it.objectId }.toSet())
        claimed.forEach { assertEquals(JobOutcome.COMPLETED, app.recalculation.process(it)) }
        assertEquals("😀字" to 2L, identity(tenant, exact.objectId))
        assertEquals("😀" to 2L, identity(tenant, clamped.objectId))
        assertEquals(null to 1L, identity(tenant, missing.objectId))
    }

    /**
     * @spec SPEC-461 Zyklischer Entwurf
     * @spec SPEC-249 Verkettung und Hash der Ablehnungen
     */
    @Test
    fun `ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der Kette`() {
        val tenant = tenant()
        val cycle = Basiskomposition.anzeigename().decodeToString().replace("\"name\": \"x_given_name\"", "\"name\": \"x_display_name\"")
        val number = Basiskomposition.anzeigename().decodeToString().replace("\"version\": \"1.0.0\"", "\"version\": 1")
        val codes = listOf(cycle, number).map { file ->
            assertThrows<BlfException> { submit(app, tenant, file.toByteArray(), Basiskomposition.anzeigename()) }.code
        }
        assertEquals(listOf(ErrorCode.RULE_CYCLE_DETECTED, ErrorCode.RULE_PACKAGE_REJECTED), codes)
        catalogTables.forEach { assertEquals(0, count(it, tenant), it) }
        assertEquals(
            listOf("REJECTED" to "RULE_CYCLE_DETECTED", "REJECTED" to "RULE_PACKAGE_REJECTED"),
            chain(tenant).filter { it.action == "RULE_PACKAGE_CHANGE" }.map { it.outcome to it.reasonCode },
        )
        create(app, tenant)
        assertEquals(0, count("blf_recalculation_job", tenant))
    }

    /**
     * @spec SPEC-041 Freigabe und unbekannte Schlüssel
     * @spec SPEC-249 Verkettung und Hash der Ablehnungen
     */
    @Test
    fun `ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette`() {
        val tenant = tenant()
        val file = Basiskomposition.anzeigename()
        val foreign = Freigabe().nachweis(TenantId(tenant), file)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, assertThrows<BlfException> { app.rules.submit(context(tenant), file, foreign) }.code)
        val stand = app.rules.submit(context(tenant), file, freigabe.nachweis(TenantId(tenant), file, freigabe = false)).stand
        val code = assertThrows<BlfException> { app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest) }.code
        assertEquals(ErrorCode.RULE_PACKAGE_NOT_APPROVED, code)
        assertEquals(0L, rightsRevision(tenant), "eine abgewiesene Aktivierung erhöht den Zähler nicht")
        assertEquals(
            listOf("REJECTED" to "RULE_PACKAGE_INTEGRITY_FAILED", "EXECUTED" to null, "REJECTED" to "RULE_PACKAGE_NOT_APPROVED"),
            chain(tenant).filter { it.action == "RULE_PACKAGE_CHANGE" }.map { it.outcome to it.reasonCode },
        )
        create(app, tenant)
        assertEquals(0, count("blf_recalculation_job", tenant))
    }

    /**
     * @spec SPEC-004 j) Parallele Übernahme und einmaliges Rückschreiben
     * @spec SPEC-249 Verkettung und Hash paralleler Rückschreiben
     */
    @Test
    fun `zwei Replikate auf einer Datenbank - jede Identitaet genau einmal zurueckgeschrieben`() {
        val tenant = tenant()
        val replicas = listOf(Basiskomposition(connections, claimSize = 4,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ), Basiskomposition(connections, claimSize = 4,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ))
        install(replicas[0], tenant)
        finishEmptyActivation(replicas[0], tenant)
        val created = (1..40).map { create(replicas[it % 2], tenant, "Ada$it", "Lovelace", commandId = "anlage-$it") }
        replicas.map { it.worker(idleWait = Duration.ofMillis(10)).start() }.let { workers ->
            try {
                awaitCompleted(tenant)
                workers.forEach { assertNull(it.lastFailure.get()) }
            } finally {
                workers.forEach { it.close() }
            }
        }
        replicas.forEach { it.close() }
        created.forEachIndexed { index, id -> assertEquals("Ada${index + 1} Lovelace" to 2L, identity(tenant, id.objectId)) }
        assertEquals(80, count("obj_identity_history", tenant))
        assertEquals(40, chain(tenant).count { it.rulePackageId != null })
        assertEquals(
            List(40) { 1 },
            query("SELECT attempts FROM blf_recalculation_job WHERE tenant_id = ?", tenant) { it.getInt(1) },
        )
    }

    /** @spec SPEC-386 Nr. 6 Geteilte Worker und Vorrang wartender Aktivierung */
    @Test
    fun `PostgreSQL laesst geteilte Worker parallel laufen und die wartende Aktivierung hat Vorrang`() {
        val tenant = tenant()
        install(app, tenant)
        val replacementFile = Basiskomposition.anzeigename().decodeToString()
            .replace("\"version\": \"1.0.0\"", "\"version\": \"1.0.1\"").encodeToByteArray()
        val replacement = submit(app, tenant, replacementFile)
        val previous = listOf("Ada", "Grace", "Katherine").mapIndexed { index, given ->
            create(app, tenant, given, "Lovelace", "sperre-$index")
        }
        val jobs = app.recalculation.claim(TenantId(tenant))!!.associateBy { it.objectId }
        val notified = CountDownLatch(1)
        val release = CountDownLatch(1)
        val participant = MutationParticipant { _, _, changes ->
            if (changes.single().after.id == previous.first().objectId) {
                notified.countDown()
                check(release.await(30, TimeUnit.SECONDS)) { "Freigabe der haltenden Transaktion fehlt" }
            }
        }
        val label = "recalc-$tenant"
        val rollbacks = AtomicInteger()
        Basiskomposition(connections, furtherParticipants = listOf(participant),
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { holder ->
            namedReplica("$label-activate").use { activator ->
                namedReplica("$label-stale", rollbacks).use { stale ->
                    // Der Start wendet Vermerke der gemeinsamen Ablage an; ein schon wirksamer rollt zurück und zählt nicht mit.
                    rollbacks.set(0)
                    Executors.newVirtualThreadPerTaskExecutor().use { threads ->
                        val held = threads.submit(Callable { holder.recalculation.process(jobs.getValue(previous[0].objectId)) })
                        try {
                            assertTrue(notified.await(10, TimeUnit.SECONDS), "erster Worker hält die geteilte Sperre")
                            val parallel = threads.submit(Callable { app.recalculation.process(jobs.getValue(previous[1].objectId)) })
                            assertEquals(JobOutcome.COMPLETED, parallel.get(10, TimeUnit.SECONDS))
                            val activate = threads.submit(Callable {
                                activator.rules.activate(context(tenant), replacement.packageId, replacement.version, replacement.digest)
                            })
                            awaitAdvisoryWait("$label-activate", "ExclusiveLock")
                            val last = threads.submit(Callable { stale.recalculation.process(jobs.getValue(previous[2].objectId)) })
                            awaitAdvisoryWait("$label-stale", "ShareLock")
                            release.countDown()
                            assertEquals(replacement, activate.get(10, TimeUnit.SECONDS))
                            assertEquals(JobOutcome.COMPLETED, last.get(10, TimeUnit.SECONDS))
                            assertEquals(JobOutcome.COMPLETED, held.get(10, TimeUnit.SECONDS))
                        } finally {
                            release.countDown()
                        }
                    }
                }
            }
        }
        assertEquals(1, rollbacks.get(), "der mit alter Paketliste vorbereitete Schreibversuch rollt zurück")
        assertEquals(2L, rightsRevision(tenant))
        assertEquals(listOf("Ada Lovelace", "Grace Lovelace", "Katherine Lovelace"), previous.map {
            assertEquals(2L, identity(tenant, it.objectId).second)
            identity(tenant, it.objectId).first
        })
        assertEquals(replacement, app.rules.activate(context(tenant), replacement.packageId, replacement.version, replacement.digest))
        assertEquals(2L, rightsRevision(tenant), "idempotente Aktivierung hält die bisherige Revision")
    }

    private fun rightsRevision(tenant: String): Long =
        query("SELECT revision FROM blf_policy_revision WHERE tenant_id = ?", tenant) { it.getLong(1) }.singleOrNull() ?: 0L

    private fun awaitAdvisoryWait(name: String, mode: String) {
        val deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos()
        val sql = "SELECT EXISTS (SELECT 1 FROM pg_locks l JOIN pg_stat_activity a ON a.pid = l.pid " +
            "WHERE a.application_name = ? AND l.locktype = 'advisory' AND l.mode = ? AND NOT l.granted)"
        while (!query(sql, name, mode) { it.getBoolean(1) }.single()) {
            check(System.nanoTime() < deadline) { "PostgreSQL meldet keinen wartenden $mode für $name" }
            Thread.sleep(10)
        }
    }

    private fun namedReplica(name: String, rollbacks: AtomicInteger? = null) = Basiskomposition(
        { namedConnection(name, rollbacks) },
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive,
        identityMarkArchive = LegacyIdentityFixture.archive,
    )

    private fun namedConnection(name: String, rollbacks: AtomicInteger? = null): Connection {
        val connection = DriverManager.getConnection(jdbcUrl, Properties().apply { setProperty("ApplicationName", name) })
        if (rollbacks == null) return connection
        var writeAttempt = false
        return Proxy.newProxyInstance(Connection::class.java.classLoader, arrayOf(Connection::class.java)) { _, method, args ->
            try {
                val result = method.invoke(connection, *(args ?: emptyArray()))
                when (method.name) {
                    "prepareStatement" -> if ((args?.firstOrNull() as? String)?.contains("/* rights:") == true) {
                        writeAttempt = true
                    }
                    "commit" -> writeAttempt = false
                    "rollback" -> if (writeAttempt) {
                        rollbacks.incrementAndGet()
                        writeAttempt = false
                    }
                }
                result
            } catch (failure: InvocationTargetException) {
                throw failure.targetException
            }
        } as Connection
    }

    /** @spec SPEC-004 d) und j) Neue Lease nach Fristablauf */
    @Test
    fun `nach Ablauf der Lease rechnet das zweite Replikat, das erste verwirft sein Ergebnis`() {
        val now = AtomicReference(Instant.parse("2026-12-01T10:00:00Z"))
        val clock = Clock { now.get() }
        val first = Basiskomposition(connections, clock = clock,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        )
        val second = Basiskomposition(connections, clock = clock,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        )
        val tenant = tenant()
        install(first, tenant)
        val created = create(first, tenant)

        val stale = first.recalculation.claim(TenantId(tenant))!!.single()
        assertEquals(emptyList<Any>(), second.recalculation.claim(TenantId(tenant)))
        now.set(now.get().plusSeconds(301))
        assertEquals(1, second.recalculation.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(TenantId(tenant))).processed)
        assertEquals(JobOutcome.DISCARDED, first.recalculation.process(stale))

        first.close()
        second.close()
        assertEquals("Ada Lovelace" to 2L, identity(tenant, created.objectId))
        assertEquals(1, chain(tenant).count { it.rulePackageId != null })
        assertEquals(
            listOf(listOf<Any>("COMPLETED", 2, 2L)),
            query("SELECT status, attempts, lease_version FROM blf_recalculation_job WHERE tenant_id = ?", tenant) {
                listOf(it.getString(1), it.getInt(2), it.getLong(3))
            },
        )
    }

    /** @spec SPEC-004 j) Kein Rückschreiben ohne aktuelle Lease */
    @Test
    fun `wer die Lease verloren hat, schreibt nicht zurueck, auch bevor der neue Halter verarbeitet`() {
        val now = AtomicReference(Instant.parse("2026-12-01T10:00:00Z"))
        val clock = Clock { now.get() }
        val first = Basiskomposition(connections, clock = clock,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        )
        val second = Basiskomposition(connections, clock = clock,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        )
        val tenant = tenant()
        install(first, tenant)
        val created = create(first, tenant)

        val stale = first.recalculation.claim(TenantId(tenant))!!.single()
        now.set(now.get().plusSeconds(301))
        val current = second.recalculation.claim(TenantId(tenant))!!.single()
        assertEquals(JobOutcome.DISCARDED, first.recalculation.process(stale))
        assertEquals(null to 1L, identity(tenant, created.objectId))
        assertEquals(JobOutcome.COMPLETED, second.recalculation.process(current))
        first.close()
        second.close()
        assertEquals("Ada Lovelace" to 2L, identity(tenant, created.objectId))
        assertEquals(1, chain(tenant).count { it.rulePackageId != null })
    }

    /** @spec SPEC-301 Nr. 6 a) Übernommener Auftrag ruht bei Mandantensperre */
    @Test
    fun `nach der Sperre des Mandanten schreibt ein uebernommener Auftrag nicht zurueck`() {
        val tenant = tenant()
        install(app, tenant)
        val created = create(app, tenant)
        val taken = app.recalculation.claim(TenantId(tenant))!!.single()
        connections().use { it.prepareStatement("UPDATE blf_tenant SET state = 'SUSPENDED' WHERE tenant_id = ?").use { s -> s.setString(1, tenant); s.executeUpdate() } }
        assertEquals(JobOutcome.RESTING, app.recalculation.process(taken))
        assertEquals(null to 1L, identity(tenant, created.objectId))
        assertEquals(listOf("IN_PROGRESS" to 1L), jobs(tenant))
        assertEquals(0, chain(tenant).count { it.rulePackageId != null })
    }

    /** @spec SPEC-041 g) (1) Übergabereihenfolge */
    @Test
    fun `zwei gleichzeitige erste Uebergaben in einem neuen Mandanten gelingen beide`() {
        val tenant = tenant()
        val barrier = CyclicBarrier(2)
        val pool = Executors.newFixedThreadPool(2)
        try {
            val results = listOf("1.0.0", "1.0.1").map { version ->
                val file = Basiskomposition.anzeigename().decodeToString().replace("\"version\": \"1.0.0\"", "\"version\": \"$version\"")
                pool.submit(
                    Callable {
                        barrier.await()
                        runCatching { submit(app, tenant, file.toByteArray()).sequence }
                    },
                )
            }.map { it.get() }
            assertEquals(listOf(1L, 2L), results.map { it.getOrThrow() }.sorted())
        } finally {
            pool.shutdownNow()
        }
        assertEquals(2, count("blf_rule_package_receipt", tenant))
    }

    /** @spec SPEC-004 k) Auftragsanlage im Mutationscommit */
    @Test
    fun `der Auftrag entsteht im Commit der Mutation - scheitert sie, bleibt auch kein Auftrag`() {
        val tenant = tenant()
        install(app, tenant)
        val failing = MutationParticipant { _: Transaction, _: TenantId, _: List<ObjectChange> -> error("Ausfall nach der Anlage") }
        Basiskomposition(connections, furtherParticipants = listOf(failing),
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { broken ->
            assertThrows<IllegalStateException> { create(broken, tenant) }
        }
        assertEquals(0, count("obj_identity", tenant))
        assertEquals(0, count("blf_recalculation_job", tenant))
        create(app, tenant)
        assertEquals(1, count("blf_recalculation_job", tenant))
    }

    /** @spec SPEC-300 Isolation von Aufträgen und Paketen */
    @Test
    fun `Auftraege und Pakete bleiben im Mandanten`() {
        val owner = tenant()
        val other = tenant()
        install(app, owner)
        create(app, other)
        val created = create(app, owner)
        assertEquals(0, count("blf_recalculation_job", other))
        catalogTables.forEach { assertEquals(0, count(it, other), it) }

        val store = PostgresRecalculationStore()
        val job = app.unitOfWork.execute(TransactionScope.Tenant(TenantId(owner))) { tx ->
            store.findByCause(tx, TenantId(owner), created.objectId, RuleVersion("anzeigename", "1.0.0"), created.objectId, 1, false)
        }!!
        app.unitOfWork.execute(TransactionScope.Tenant(TenantId(other))) { tx ->
            assertNull(store.find(tx, TenantId(other), job.jobId, forUpdate = true))
            assertNull(store.findByCause(tx, TenantId(other), created.objectId, job.ruleVersion, created.objectId, 1, false))
            assertEquals(emptyList<Any>(), store.due(tx, TenantId(other), Instant.now().plusSeconds(3600), 100))
            val foreign = job.copy(tenantId = TenantId(other), status = RecalculationStatus.COMPLETED)
            assertEquals(false, store.update(tx, TenantId(other), foreign, job.leaseVersion))
        }
        assertEquals(0, app.recalculation.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(TenantId(other))).processed)
        assertEquals(listOf("PENDING" to 1L), jobs(owner))
        assertEquals(1, app.recalculation.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(TenantId(owner))).processed)
        assertEquals("Ada Lovelace" to 2L, identity(owner, created.objectId))
    }
}


private object DateCalculationTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(DateCalculation::class.java)
}

@ObjectType("date_calculation")
private data class DateCalculation(val start: LocalDate?, @Calculated val due: LocalDate?)
