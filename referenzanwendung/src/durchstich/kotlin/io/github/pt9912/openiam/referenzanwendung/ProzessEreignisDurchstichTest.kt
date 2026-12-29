package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.process.StepOutcome
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Ein Prozess erzeugt mit `EMIT_EVENT` Ereignisse der Typen, die die Komposition deklariert, gegen PostgreSQL ohne
 * Broker: Die Anlage einer Identität startet ihn, der Worker des Kerns führt ihn aus. Jeder Fall arbeitet in eigenen
 * Mandanten; die Uhr verschiebt [offset].
 *
 * Kopplung: Die Klasse hat eine eigene Datenbank. Der Prozesskern einer Komposition ohne diese Deklarationen lädt die
 * aktiven Stände ihrer Mandanten nicht, und sein Lauf über alle Mandanten endet am ersten solchen.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessEreignisDurchstichTest {

    /** @spec SPEC-462 Nr. 6 d) */
    @Test
    fun `Ereignisverarbeitung hält die Korrelation vor der sendenden Instanz`() {
        val overlap = Festschreibungen()
        app(overlap = overlap).use { app ->
            val pause = WAIT.replace(MELDUNG, "ObjectChanged.v2")
            val start = prozess("quelle", "CREATED", "${emit("melden")},$pause")
            val target = listener("ziel", MELDUNG, emit("weiter", FREIGABE))
            val tenant = tenant(app, datei("1", start, target))
            val subject = create(app, tenant)
            processEvents(app, WorkScope.Tenant(tenant))
            send(app, tenant, subject)
            val claimed = app.processes.claim(tenant).single()
            val waited = overlap.run(url, "blf_expected_event", {
                processEvents(app, WorkScope.Tenant(tenant))
            }, {
                assertEquals(StepOutcome.STEPPED, app.processes.step(claimed))
            })
            assertTrue(waited)
            assertEquals(0, overlap.deadlockCount())
            val locks = overlap.secondLocks()
            assertEquals("blf_process_correlation", locks.first(), locks.toString())
            assertTrue("blf_process_instance" in locks, locks.toString())
            val states = instances(tenant)
            assertEquals(setOf("quelle", "ziel"), states.keys)
            assertEquals(0L, states.getValue("quelle").attempts)
            assertEquals(1, states.getValue("quelle").awaited)
        }
    }


    /**
     * @spec SPEC-440 Nr. 6 h)
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-492 Nr. 3 a)
     */
    @Test
    fun `ausgelöste Instanzen teilen den Commit und beginnen bei Wiederholung kein zweites Mal`() = app().use { app ->
        val source = prozess("quelle", "CREATED", emit("melden"))
        val middle = listener("mitte", MELDUNG, emit("weiter", FREIGABE))
        val last = listener("ziel", FREIGABE, WAIT, null)
        val otherType = listener("fremd", MELDUNG, emit("weiter", FREIGABE), "org_unit")
        val open = listener("offen", MELDUNG,
            """{"stepId":"zeit","type":"WAIT_FOR_TIMER","durationSeconds":"3600"}""", null)
        val packageFile = datei("1", source, middle, open, otherType, last)
        val tenant = tenant(app, packageFile)
        val other = tenant(app, packageFile)
        val subject = create(app, tenant)
        failingExit(tenant) {
            assertEquals(StepOutcome.RETRY, app.processes.step(app.processes.claim(tenant).single()))
        }
        assertEquals(setOf("quelle"), instances(tenant).keys)
        assertTrue(emitted(tenant).isEmpty())
        later {
            assertEquals(StepOutcome.STEPPED, app.processes.step(app.processes.claim(tenant).single()))
            assertEquals(setOf("quelle", "mitte", "offen"), instances(tenant).keys)
            assertEquals(listOf(MELDUNG), emitted(tenant).map { it.type })
            assertEquals(StepOutcome.STEPPED, app.processes.step(app.processes.claim(tenant).single()))
            assertEquals(setOf("quelle", "mitte", "offen", "ziel"), instances(tenant).keys)
            assertEquals(2, emitted(tenant).map { it.transaction }.distinct().size)
            processEvents(app, WorkScope.Tenant(tenant))
            processEvents(app, WorkScope.Tenant(tenant))
            val subjects = query("SELECT subject_id FROM blf_process_instance WHERE tenant_id = ?", tenant.value) {
                it.getObject(1, UUID::class.java)
            }
            assertEquals(List(4) { subject }, subjects)
            assertTrue(instances(other).isEmpty())
        }
    }

    private fun listener(id: String, from: String, steps: String, filter: String? = "identity"): String {
        val subject = filter?.let { ""","typeId":"$it"""" }.orEmpty()
        return """{"id":"$id","trigger":{"eventType":"$from"$subject},"steps":[$steps]}"""
    }

    private fun packageOf(name: String, vararg definitions: String) = datei("1", *definitions).decodeToString()
        .replace(""""packageId":"meldung"""", """"packageId":"$name"""").toByteArray()

    /**
     * @spec SPEC-005 Nr. 5 d)
     * @spec LH-FA-04 Negative Kreis über deklarierte Ereignisse
     * @spec REG-E2E-020
     */
    @Test
    fun `ein Zyklus über aktive Stände muss denselben Objekttyp durchgängig zulassen`() = app().use { app ->
        val first = listener("erster", MELDUNG, emit("einmal", FREIGABE))
        val tenant = tenant(app, packageOf("anfang", first))
        fun rejected(path: String, attempt: () -> Unit) {
            val failure = assertThrows<BlfException> { attempt() }
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code)
            assertTrue(failure.message.orEmpty().contains(path), failure.message)
            val scope = TransactionScope.Tenant(tenant)
            val last = app.unitOfWork.execute(scope) { tx -> app.auditChain.records(tx, scope, null, 100).last().event.draft }
            assertEquals("REJECTED", last.outcome)
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID.name, last.reasonCode)
        }
        fun active() = query(
            "SELECT package_id FROM blf_rule_package_state WHERE tenant_id = ? AND active_version IS NOT NULL " +
                "ORDER BY package_id", tenant.value,
        ) { it.getString(1) }
        fun receipts() = query("SELECT package_id FROM blf_rule_package_receipt WHERE tenant_id = ? ORDER BY package_id",
            tenant.value) { it.getString(1) }
        assertEquals(listOf("anfang"), active())
        val step = "$.processes[0].steps[0].eventType"
        for ((index, type) in listOf("identity", null).withIndex()) {
            val back = listener("zurueck", FREIGABE, emit("antwort"), type)
            rejected(step) { activate(app, tenant, packageOf("rueckweg$index", back)) }
            assertEquals(listOf("anfang"), active())
        }
        val loop = listener("selbst", MELDUNG, """{"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"gesehen"},
            {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"weiter","otherwise":"END"},
            ${emit("weiter")}""")
        rejected("$.processes[0].steps[2].eventType") { submit(app, tenant, packageOf("eigen", loop)) }
        val second = listener("zweiter", FREIGABE, emit("antwort"))
        val before = receipts()
        rejected(step) { submit(app, tenant, packageOf("beide", first, second)) }
        assertEquals(before, receipts())
        assertTrue(instances(tenant).isEmpty())
        activate(app, tenant, packageOf("wartend", prozess("wartet", "CREATED",
            WAIT.replace(MELDUNG, FREIGABE).replace("}", ""","next":"antwort"}""") + "," + emit("antwort"))))
        val disjoint = listener("anderertyp", FREIGABE, emit("antwort"), "org_unit")
        activate(app, tenant, packageOf("getrennt", disjoint))
        assertEquals(listOf("anfang", "getrennt", "wartend"), active())
        assertTrue(instances(tenant).isEmpty())
    }

    /**
     * @spec SPEC-005 Nr. 5 d)
     * @spec LH-FA-04 Negative Kreis über deklarierte Ereignisse
     * @spec REG-E2E-020
     */
    @Test
    fun `gleichzeitige Aktivierung lässt eine Richtung zu, getrennte Mandanten beide`() = app().use { app ->
        val a = packageOf("links", listener("hin", MELDUNG, emit("weiter", FREIGABE)))
        val b = packageOf("rechts", listener("zurueck", FREIGABE, emit("melden")))
        val left = tenant(app, a)
        val right = tenant(app, b)
        assertTrue(instances(left).isEmpty() && instances(right).isEmpty())
        val common = tenant(app, paket(emit("melden")))
        val drafts = listOf(submit(app, common, a), submit(app, common, b))
        val barrier = java.util.concurrent.CyclicBarrier(2)
        java.util.concurrent.Executors.newFixedThreadPool(2).use { pool ->
            val jobs = drafts.map { draft ->
                pool.submit<ErrorCode?> {
                    barrier.await(10, java.util.concurrent.TimeUnit.SECONDS)
                    try {
                        app.rules.activate(context(common), draft.packageId, draft.version, draft.digest)
                        null
                    } catch (failure: BlfException) {
                        failure.code
                    }
                }
            }
            val results = jobs.map { it.get(30, java.util.concurrent.TimeUnit.SECONDS) }
            assertEquals(1, results.count { it == null })
            assertEquals(1, results.count { it == ErrorCode.PROCESS_DEFINITION_INVALID })
        }
    }

    private lateinit var url: String
    private val connections = { DriverManager.getConnection(url) }
    private val registry = Basiskomposition.registry()

    /** Unterschreibt auch Pakete mit [FRAMEWORK] und [UNKNOWN], die die Komposition nicht deklariert. */
    private val freigabe = Freigabe(
        deklarationen = Basiskomposition.PROZESS_DEKLARATIONEN.copy(
            eventTypes = (DECLARED + FRAMEWORK + UNKNOWN).map { EventTypeDeclaration(it, declared = true) },
        ),
    )
    private var offset: Duration = Duration.ZERO
    private val clock = Clock { Instant.now().plus(offset) }
    private val mandanten = Mandanten(24)

    private fun app(declared: List<String> = DECLARED, overlap: Festschreibungen? = null) = Basiskomposition(
        { connections().let { overlap?.wrap(it) ?: it } }, clock = clock,
        secrets = SecretProvider { error("nicht aufgerufen") }, targets = emptyList(),
        identityLookupKeys = LegacyIdentityFixture.keys, identityDeletionArchive = LegacyIdentityFixture.archive,
        identityMarkArchive = LegacyIdentityFixture.archive, declaredEventTypes = declared, registry = registry,
    )

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_ereignis", Referenzschema.registry(registry), work)
    }

    private fun context(
        tenant: TenantId, correlation: String = UUID.randomUUID().toString(), principal: String = "admin-1",
    ) = SecurityContext(
        principalId = principal, principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("iam-admin"), authenticatedAt = Instant.now(),
        correlationId = correlation,
    )

    private fun submit(app: Basiskomposition, tenant: TenantId, file: ByteArray) =
        app.rules.submit(context(tenant), file, freigabe.nachweis(tenant, file)).stand

    private fun activate(app: Basiskomposition, tenant: TenantId, file: ByteArray) {
        val stand = submit(app, tenant, file)
        app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
    }

    private fun tenant(app: Basiskomposition, file: ByteArray): TenantId {
        val tenant = mandanten.next()
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            val known = LegacyIdentityFixture.provision(tenant)
            app.tenants.insert(tx, Tenant(known, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), freigabe.eintraege)
        activate(app, tenant, file)
        return tenant
    }

    private fun create(app: Basiskomposition, tenant: TenantId): UUID =
        app.commands.create(context(tenant, CORRELATION),
            ObjectCreation("anlage-${UUID.randomUUID()}", "identity", mapOf(
                "x_given_name" to TypedValue.Text("Ada"), "x_family_name" to TypedValue.Text("Lovelace"),
                "x_email" to TypedValue.Text("ada-${UUID.randomUUID()}@example.org"),
                "x_department" to TypedValue.Text("berichte"),
            ))).objectId

    private fun runDue(app: Basiskomposition, tenant: TenantId) =
        app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed

    /** Führt fällige Schritte aus, bis keiner bleibt, und ruft nach jedem Lauf [afterRun]; höchstens zwanzig Läufe. */
    private fun drain(app: Basiskomposition, tenant: TenantId, afterRun: () -> Unit = {}) {
        repeat(20) {
            if (runDue(app, tenant) == 0) return
            afterRun()
        }
        error("Schritte enden nicht")
    }

    private fun processEvents(app: Basiskomposition, scope: WorkScope) =
        app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, scope)

    /** Schritt, Versuche, Zahl der Vormerkungen und Urheber der Instanz jeder Definition. */
    private data class Waiting(val step: String, val attempts: Long, val awaited: Int, val actors: Set<String>)

    private fun instances(tenant: TenantId): Map<String, Waiting> = query("SELECT definition_id, current_step, " +
        "step_attempts, awaited, causes FROM blf_process_instance WHERE tenant_id = ?", tenant.value) {
        it.getString(1) to Waiting(it.getString(2), it.getLong(3), (JsonReader.read(it.getString(4)) as List<*>).size,
            CauseSetCodec.read(it.getString(5)).actors.map { actor -> actor.principalId }.toSet())
    }.also { rows ->
        assertEquals(rows.size, rows.distinctBy { it.first }.size, rows.toString())
    }.toMap()

    /** Zahl der festgehaltenen Ereignisse eines deklarierten Typs. */
    private fun expected(tenant: TenantId) = query("SELECT count(*) FROM blf_expected_event e JOIN blf_outbox o " +
        "USING (tenant_id, event_id) WHERE tenant_id = ? AND o.type = ?", tenant.value, MELDUNG) { it.getInt(1) }.single()

    /** Ein Mandant, in dem zwei Instanzen auf [MELDUNG] warten; ihren Sender löst erst [send] aus. */
    private fun waitingTenant(app: Basiskomposition): Pair<TenantId, UUID> {
        val pause = """{"stepId":"danach","type":"WAIT_FOR_TIMER","durationSeconds":"36000"}"""
        val file = datei("1", prozess("sender", "UPDATED", emit("melden")),
            prozess("eins", "CREATED", "$WAIT,$pause"), prozess("zwei", "CREATED", "$WAIT,$pause"))
        val tenant = tenant(app, file)
        val subject = create(app, tenant)
        drain(app, tenant)
        processEvents(app, WorkScope.Tenant(tenant))
        return tenant to subject
    }

    /** Eine zweite Person ändert die Identität unter derselben Korrelation und löst damit den Sender aus. */
    private fun send(app: Basiskomposition, tenant: TenantId, subject: UUID) = app.commands.update(
        context(tenant, CORRELATION, "admin-2"),
        ObjectUpdate("ausloesen", "identity", subject, 1, mapOf("x_family_name" to TypedValue.Text("King"))),
    )

    private fun <T> query(sql: String, vararg args: Any, read: (ResultSet) -> T): List<T> =
        connections().use { connection ->
            connection.prepareStatement(sql).use { statement ->
                args.forEachIndexed { index, arg -> statement.setObject(index + 1, arg) }
                statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
            }
        }

    /** Eine Zeile der Outbox eines deklarierten Typs, Rumpf in Base64url; [transaction] ist die, die sie schrieb. */
    private data class Emitted(val eventId: UUID, val type: String, val transaction: String, val body: Map<*, *>)

    private fun emitted(tenant: TenantId): List<Emitted> = query(
        "SELECT event_id, type, xmin::text, body FROM blf_outbox WHERE tenant_id = ? AND type IN (?, ?) " +
            "ORDER BY occurred_at, event_id", tenant.value, MELDUNG, FREIGABE,
    ) {
        Emitted(it.getObject(1, UUID::class.java), it.getString(2), it.getString(3),
            JsonReader.read(Base64.getUrlDecoder().decode(it.getString(4)).decodeToString()) as Map<*, *>)
    }

    /** Status, Schritt und gezählte Versuche der einzigen Instanz. */
    private fun instance(tenant: TenantId) = query(
        "SELECT status, current_step, step_attempts FROM blf_process_instance WHERE tenant_id = ?", tenant.value,
    ) { Triple(it.getString(1), it.getString(2), it.getLong(3)) }.single()

    private fun execute(sql: String) =
        connections().use { it.createStatement().use { statement -> statement.execute(sql) } }

    /**
     * Der Lauf geht über Regelschritt und `BRANCH` zu zwei Ereignissen; je Commit steht höchstens eines mehr in der
     * Outbox. Zwei Mandanten führen dieselbe Definition und dieselbe Korrelationskennung. Die Identität wechselt nach
     * dem Auslöser die Version; das Ereignis nennt die beim Schritt.
     *
     * @spec SPEC-462 Schritttabelle EMIT_EVENT
     * @spec SPEC-465 Nr. 1 und 4
     */
    @Test
    fun `der Prozess erzeugt je Schritt ein Ereignis im eigenen Mandanten`() = app().use { app ->
        val file = paket(steps = """{"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"gesehen"},
            {"stepId":"weg","type":"BRANCH","on":"pruefen","then":"erster","otherwise":"END"},
            ${emit("erster")},${emit("zweiter", FREIGABE)}""")
        val tenants = List(2) { tenant(app, file) }
        val subjects = tenants.map { tenant ->
            create(app, tenant).also {
                app.commands.update(context(tenant), ObjectUpdate("aenderung-1", "identity", it, 1,
                    mapOf("x_family_name" to TypedValue.Text("King"))))
            }
        }

        val counts = mutableListOf(0)
        drain(app, tenants[0]) { counts += emitted(tenants[0]).size }

        assertEquals(listOf(0, 1, 2), counts.distinct())
        val rows = emitted(tenants[0])
        assertEquals(setOf(MELDUNG, FREIGABE), rows.map { it.type }.toSet())
        assertEquals(listOf(2, 2), listOf(rows.map { it.eventId }, rows.map { it.transaction }).map { it.toSet().size })
        assertEquals("COMPLETED", instance(tenants[0]).first)
        assertEquals(emptyList<Emitted>(), emitted(tenants[1]))
        drain(app, tenants[1])
        for ((tenant, subject) in tenants zip subjects) for (row in emitted(tenant)) {
            assertEquals(listOf(tenant.value, "$subject", 2L), listOf("tenantId", "aggregateId", "aggregateVersion")
                .map(row.body::get))
            val payload = row.body["payload"] as Map<*, *>
            assertEquals(setOf("definitionId", "instanceId", "typeId"), payload.keys)
            assertEquals("ablauf" to "identity", payload["definitionId"] to payload["typeId"])
        }
        assertEquals(1, tenants.flatMap(::emitted).map { it.body["correlationId"] }.toSet().size)
    }

    /**
     * Der Fehler trifft das Schreiben des Schrittausgangs, nachdem die Zeile angehängt ist.
     *
     * @spec SPEC-462 Nr. 7
     */
    @Test
    fun `ein Fehler nach dem Anhängen hinterlässt keine Zeile und die Wiederholung genau eine`() = app().use { app ->
        val tenant = tenant(app, paket(emit("melden")))
        create(app, tenant)
        failingExit(tenant) {
            assertEquals(StepOutcome.RETRY, app.processes.step(app.processes.claim(tenant).single()))
        }
        assertEquals(emptyList<Emitted>(), emitted(tenant))
        assertEquals(Triple("RUNNING", "melden", 1L), instance(tenant))

        later { drain(app, tenant) }

        assertEquals(1, emitted(tenant).size)
        assertEquals("COMPLETED", instance(tenant).first)
    }

    /** Führt [work] aus, während jeder Schrittausgang des Mandanten hinter einer angehängten Zeile scheitert. */
    private fun failingExit(tenant: TenantId, work: () -> Unit) {
        execute("""CREATE FUNCTION prozessereignis_fehler() RETURNS trigger LANGUAGE plpgsql AS ${'$'}${'$'} BEGIN
            IF EXISTS (SELECT 1 FROM blf_outbox WHERE tenant_id = NEW.tenant_id AND type = '$MELDUNG') THEN
            RAISE EXCEPTION 'gestellt' USING ERRCODE = '58030'; END IF; RETURN NEW; END ${'$'}${'$'};
            CREATE TRIGGER prozessereignis_fehler BEFORE UPDATE ON blf_process_instance FOR EACH ROW
            WHEN (NEW.tenant_id = '${tenant.value}') EXECUTE FUNCTION prozessereignis_fehler()""")
        try {
            work()
        } finally {
            execute("DROP TRIGGER prozessereignis_fehler ON blf_process_instance")
            execute("DROP FUNCTION prozessereignis_fehler()")
        }
    }

    /**
     * W1 und E13: In beiden Mandanten warten je zwei Instanzen derselben Definitionen und Korrelation; der Sender läuft
     * in einem. Dort läuft jede einmal weiter und trägt die Person, die den Sender auslöste.
     *
     * @spec SPEC-462 Nr. 6 a) deklariertes Ereignis an zwei wartenden Instanzen
     * @spec SPEC-465 Nr. 1 Mandant der Zeile
     * @spec SPEC-492 Nr. 3 a) wartende Instanz eines anderen Mandanten
     */
    @Test
    fun `ein erzeugtes Ereignis setzt die Wartenden des eigenen Mandanten je einmal fort`() = app().use { app ->
        val (tenant, subject) = waitingTenant(app)
        val (other, _) = waitingTenant(app)
        val untouched = instances(other)
        assertEquals(mapOf("eins" to "warten", "zwei" to "warten"), untouched.mapValues { it.value.step })
        send(app, tenant, subject)
        drain(app, tenant)
        assertEquals(1, emitted(tenant).size)
        assertEquals(setOf(0), instances(tenant).values.map { it.awaited }.toSet())

        processEvents(app, WorkScope.AllTenants)
        drain(app, other)
        assertEquals(untouched, instances(other))
        drain(app, tenant)

        val woken = instances(tenant).filterKeys { it != "sender" }
        assertEquals(List(2) { Waiting("danach", 0, 1, setOf("admin-1", "admin-2")) }, woken.values.toList())
        assertEquals(0, processEvents(app, WorkScope.Tenant(tenant)).processed)
        drain(app, tenant)
        assertEquals(woken, instances(tenant).filterKeys { it != "sender" })
        assertEquals(1 to 0, expected(tenant) to expected(other))
    }

    /**
     * W3: Die Instanz erzeugt das Ereignis, auf das sie danach wartet.
     *
     * @spec SPEC-492 Nr. 3 a) eigenes deklariertes Ereignis
     * @spec SPEC-462 Nr. 6 a) eigener späterer Warteschritt
     */
    @Test
    fun `eine Instanz wartet auf das Ereignis das sie selbst erzeugt hat`() = app().use { app ->
        val tenant = tenant(app, paket("${emit("melden")},$WAIT"))
        create(app, tenant)

        assertEquals(1, runDue(app, tenant))
        assertEquals(1, emitted(tenant).size)
        assertEquals(Triple("RUNNING", "warten", 0L), instance(tenant))

        processEvents(app, WorkScope.Tenant(tenant))
        drain(app, tenant)
        assertEquals("COMPLETED", instance(tenant).first)
        assertEquals(1, emitted(tenant).size)
    }

    /**
     * R1: Nach dem Fehler hinter dem Anhängen ist auch für die wartenden Instanzen nichts festgehalten.
     *
     * @spec SPEC-492 Nr. 3 a) zurückgerolltes Ereignis
     */
    @Test
    fun `ein Fehler nach dem Anhängen hinterlässt keine Vormerkung`() = app().use { app ->
        val (tenant, subject) = waitingTenant(app)
        send(app, tenant, subject)
        val before = instances(tenant)
        failingExit(tenant) { assertEquals(1, runDue(app, tenant)) }
        processEvents(app, WorkScope.Tenant(tenant))

        assertEquals(before + ("sender" to before.getValue("sender").copy(attempts = 1)), instances(tenant))
        assertEquals(0, expected(tenant))

        later { drain(app, tenant) }
        processEvents(app, WorkScope.Tenant(tenant))
        assertEquals(1, expected(tenant))
        assertEquals(listOf(1, 1), listOf("eins", "zwei").map { instances(tenant).getValue(it).awaited })
    }

    /** @spec SPEC-454 Nr. 3 b) und c) */
    @Test
    fun `nach neuer Übernahme durch einen zweiten Knoten schreibt der erste nichts`() = app().use { first ->
        app().use { second ->
            val tenant = tenant(first, paket(emit("melden")))
            create(first, tenant)
            val stale = first.processes.claim(tenant).single()
            later {
                val taken = second.processes.claim(tenant).single()
                assertEquals(StepOutcome.DISCARDED, first.processes.step(stale))
                assertEquals(emptyList<Emitted>(), emitted(tenant))
                assertEquals(StepOutcome.STEPPED, second.processes.step(taken))
                assertEquals(StepOutcome.DISCARDED, first.processes.step(stale))
            }
            assertEquals(1, emitted(tenant).size)
        }
    }

    /** @spec SPEC-462 Nr. 7 Wiederanlauf */
    @Test
    fun `nach dem Neustart läuft die Instanz am nächsten Schritt weiter`() {
        val tenant = app().use { app ->
            tenant(app, paket("${emit("erster")},${emit("zweiter", FREIGABE)}")).also {
                create(app, it)
                assertEquals(StepOutcome.STEPPED, app.processes.step(app.processes.claim(it).single()))
            }
        }
        assertEquals("zweiter", instance(tenant).second)
        app().use { restarted -> drain(restarted, tenant) }

        assertEquals(listOf(MELDUNG, FREIGABE).sorted(), emitted(tenant).map { it.type }.sorted())
        assertEquals("COMPLETED", instance(tenant).first)
    }

    /**
     * Die Übergabe weist einen Typ ab, den die Komposition nicht deklariert, und die Aktivierung einen Stand, dessen
     * Typ nach dem Neustart nicht mehr deklariert ist. Der aktive Stand bleibt und führt seine Prozesse weiter aus.
     *
     * @spec SPEC-005 Nr. 5 b)
     * @spec E2E-013
     */
    @Test
    fun `ein nicht deklarierter Typ scheitert bei Übergabe und Aktivierung, die aktive Definition bleibt`() {
        val (tenant, later) = app().use { app ->
            val tenant = tenant(app, paket(emit("melden")))
            val wait = """{"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"$UNKNOWN","timeoutSeconds":"60"}"""
            for (step in listOf(emit("falsch", FRAMEWORK), emit("falsch", UNKNOWN), wait)) {
                val failure = assertThrows<BlfException>(step) {
                    submit(app, tenant, paket("${emit("melden")},$step", version = "2"))
                }
                assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code, step)
                assertTrue(failure.message.orEmpty().contains("$.processes[0].steps[1].eventType"), failure.message)
            }
            tenant to submit(app, tenant, paket(emit("freigeben", FREIGABE), version = "3"))
        }
        app(listOf(MELDUNG)).use { restarted ->
            val failure = assertThrows<BlfException> {
                restarted.rules.activate(context(tenant), later.packageId, later.version, later.digest)
            }
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code)
            create(restarted, tenant)
            drain(restarted, tenant)
        }
        assertEquals(listOf(MELDUNG), emitted(tenant).map { it.type })
        assertNotEquals("FAILED", instance(tenant).first)
    }

    /** Führt [work] eine Stunde später aus, hinter jeder Lease und Wartezeit eines Versuchs. */
    private fun later(work: () -> Unit) {
        offset = Duration.ofHours(1)
        try {
            work()
        } finally {
            offset = Duration.ZERO
        }
    }

    private fun emit(stepId: String, type: String = MELDUNG) =
        """{"stepId":"$stepId","type":"EMIT_EVENT","eventType":"$type"}"""

    private fun paket(steps: String, version: String = "1") = datei(version, prozess("ablauf", "CREATED", steps))

    private fun prozess(id: String, change: String, steps: String) = """{"id":"$id",
        "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"$change"},"steps":[$steps]}"""

    private fun datei(version: String, vararg processes: String) =
        """{"formatVersion":"1","packageId":"meldung","version":"$version","schemaRefs":["identity","org_unit"],
        "rules":[{"ruleId":"gesehen","typeId":"identity",
          "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
        "processes":[${processes.joinToString()}]}""".toByteArray()

    private companion object {
        const val MELDUNG = "Gemeldet.v1"
        const val FREIGABE = "Freigegeben.v1"
        const val FRAMEWORK = "RoleAssignmentChanged.v1"
        const val UNKNOWN = "Unbekannt.v1"
        const val WAIT = """{"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"$MELDUNG",
            "timeoutSeconds":"36000"}"""
        val CORRELATION = UUID.nameUUIDFromBytes("auftrag-1".toByteArray()).toString()
        val DECLARED = listOf(MELDUNG, FREIGABE)
    }
}
