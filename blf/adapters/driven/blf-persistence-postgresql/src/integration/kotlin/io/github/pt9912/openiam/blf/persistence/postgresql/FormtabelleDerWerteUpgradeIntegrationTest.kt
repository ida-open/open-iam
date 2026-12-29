package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.FORMTABELLEN_VORHER
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.hinweg
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.Connection
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Übernahme des Bestands in die Formtabellen der Werte ([PostgresValueFormUpgrade]) auf einer Kopie des DDL-Fixtures
 * `formtabellen-vorher` mit den Hinwegen der Migrationspaare `formtabelle-*`. Jeder Fall legt Objekte, Historie und
 * geltende Formen mit SQL an. Die Kürzel stehen für Formen: `a1` ist die des Werts `a` unter dem Schlüssel `k1`.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class FormtabelleDerWerteUpgradeIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private lateinit var url: String
    private val tenant = ContractTenants.A
    private val other = ContractTenants.B
    private val id = UUID(0, 1)
    private val neighbour = UUID(0, 2)

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    @BeforeEach
    fun datenbank() {
        url = umgebung.datenbank(FORMTABELLEN_VORHER)
    }

    /**
     * Beide Attribute führen zwei Formen je Objekt. Version 1 des ersten Objekts trägt `mobilePhone` zusätzlich klein
     * geschrieben mit einer eigenen Form.
     *
     * @spec SPEC-256 Nr. 9 f) · Zeilen aus `pfm_` unter der Form des geltenden Werts
     * @spec SPEC-256 Nr. 9 · Hexziffern aus der `attributeId` wie deklariert
     */
    @Test
    fun `Die geltenden Formen stehen unter der Form des Werts, auch bei Großbuchstaben im Attribut`() {
        store(id, mapOf(EMAIL to "a1", PHONE to "c1", "mobilephone" to "x1"), mapOf(EMAIL to "a1", PHONE to "c1"))
        store(neighbour, mapOf(EMAIL to "b2", PHONE to "d2"))
        current(EMAIL, id, "a1", "a2")
        current(EMAIL, neighbour, "b1", "b2")
        current(PHONE, id, "c1", "c2")
        current(PHONE, neighbour, "d1", "d2")

        assertEquals(ALL, install().installed)

        assertEquals(setOf("1 a1 k1 a1", "1 a1 k2 a2", "2 b2 k1 b1", "2 b2 k2 b2"), values(EMAIL))
        assertEquals(setOf("1 c1 k1 c1", "1 c1 k2 c2", "2 d2 k1 d1", "2 d2 k2 d2"), values(PHONE))
    }

    /**
     * Geltend ist `b2`; `a1` steht in zwei früheren Versionen, `b2` auch in Version 2 und `c3` in Version 4. Das zweite
     * Objekt führt heute keinen Wert.
     *
     * @spec SPEC-256 Nr. 9 f) · jede Form einer früheren Version unter sich selbst
     * @spec SPEC-235 Nr. 7 e) · Formen je Wert unter der Form der Version
     */
    @Test
    fun `Jede frühere Form steht einmal unter sich selbst neben den Formen des geltenden Werts`() {
        store(id, *listOf("a1", "b2", "a1", "c3", "b2").map { mapOf(EMAIL to it) }.toTypedArray())
        current(EMAIL, id, "b1", "b2")
        store(neighbour, mapOf(EMAIL to "d1"), emptyMap())

        install()

        assertEquals(setOf("1 b2 k1 b1", "1 b2 k2 b2", "1 a1 k1 a1", "1 c3 k3 c3", "2 d1 k1 d1"), values(EMAIL))
        val stored = rows("SELECT id, key_id, form FROM pfm_$EMAIL_HEX WHERE tenant_id = ?")
        assertEquals(setOf("1 k1 b1", "1 k2 b2"), stored)
    }

    /**
     * Version 1 hat keinen Wert, Version 2 und 3 führen Klartext aus der Zeit vor der Deklaration, einer davon mit dem
     * Anfang `D1.`; das Token steht in jeder Version. Der zweite Mandant führt dieselbe Kennung mit weniger Versionen;
     * die eigene Form seines geltenden Werts steht nicht mehr in `pfm_` und entsteht nicht neu.
     *
     * @spec SPEC-237 Nr. 3 · allein `D1.<keyId>.<mac>` ist eine Form
     * @spec SPEC-241 Nr. 1 · Klartext vor der Deklaration bleibt, wo er steht
     * @spec SPEC-256 Nr. 9 e) · Zeilen je Mandant
     */
    @Test
    fun `Klartext, Token und fehlende Werte ergeben keine Zeile und Mandanten bleiben getrennt`() {
        val token = mapOf("token" to "T1." + "t".repeat(42) + "A")
        val states = listOf("$PLAIN klar", "$PLAIN D1.k1.kurz", "a1").map { token + (EMAIL to it) }
        store(id, token, *states.toTypedArray())
        current(EMAIL, id, "a1")
        store(id, mapOf(EMAIL to "b1"), mapOf(EMAIL to "c1"), owner = other)
        current(EMAIL, id, "c2", owner = other)
        // Klartext im geltenden Stand ist auch neben einer Zeile in pfm_ keine Ablageform.
        store(neighbour, mapOf(EMAIL to "$PLAIN klar"), mapOf(EMAIL to "$PLAIN klar"))
        current(EMAIL, neighbour, "d1")

        install()

        assertEquals(setOf("1 a1 k1 a1"), values(EMAIL))
        assertEquals(setOf("1 b1 k1 b1", "1 c1 k2 c2"), values(EMAIL, other))
        assertEquals(emptySet<String>(), values(PHONE) + values(PHONE, other))
    }

    /** @spec SPEC-256 Nr. 9 f) · Abbruch ohne Wirkung bei einer Prozessinstanz in `RUNNING` */
    @Test
    fun `Laufende Prozessinstanzen brechen vor jeder Wirkung ab, beendete nicht`() {
        history()
        for (status in listOf("COMPLETED", "FAILED", "ABORTED", "RUNNING")) sql(instance(status))
        sql(instance("RUNNING", other))

        assertAborted("2 laufende Prozessinstanzen (RUNNING), 0 offene Ereignisse (ObjectChanged.v2)")

        sql("DELETE FROM blf_process_instance WHERE status = 'RUNNING'")
        assertEquals(ALL, install().installed)
        assertEquals(setOf("1 a1 k1 a1", "1 b1 k1 b1"), values(EMAIL))
    }

    /**
     * Die versandten Ereignisse führen keinen Typ mehr. Eines steht eine Nanosekunde vor dem Ende seiner Frist, und zu
     * einem Ereignis gibt es ein Merkmal allein im anderen Mandanten.
     *
     * @spec SPEC-256 Nr. 9 f) · Abbruch ohne Wirkung bei einem `ObjectChanged.v2` ohne abgeschlossene Verarbeitung
     * @spec SPEC-402 Nr. 3 c) · vor dem Ende der Frist ist ein versandtes Ereignis nicht abgewiesen
     */
    @Test
    fun `Jedes offene Ereignis einer Objektänderung bricht vor jeder Wirkung ab`() {
        val cases = mapOf(
            "ohne Merkmal" to { event(OPEN) },
            "versandt innerhalb der Frist" to { event(OPEN, type = null, sentAt = NOW.minusSeconds(1)) },
            "versandt am Ende der Frist" to
                { event(OPEN, type = null, sentAt = NOW.minus(RETENTION).plusNanos(1)) },
            "vermerkt im anderen Mandanten" to { event(OPEN) + ";" + expected(OPEN, other) },
        )
        history()
        for ((case, given) in cases) {
            sql(given())
            assertAborted("0 laufende Prozessinstanzen (RUNNING), 1 offene Ereignisse (ObjectChanged.v2)", case)
            sql("DELETE FROM blf_outbox; DELETE FROM blf_expected_event")
        }
        assertEquals(ALL, install().installed)
    }

    /**
     * @spec SPEC-462 Nr. 6 c) · verarbeitet mit dem Eintrag des erwarteten Ereignisses
     * @spec SPEC-492 Nr. 3 a) · verarbeitet mit `handled_at`
     * @spec SPEC-402 Nr. 3 c) · ab dem Ende der Frist weist der Empfang das Ereignis ab
     */
    @Test
    fun `Verarbeitete und abgelaufene Ereignisse und andere Arten brechen nicht ab`() {
        val cases = mapOf(
            "erwartetes Ereignis" to event(OPEN) + ";" + expected(OPEN),
            "allein handled_at" to event(OPEN, handledAt = NOW.minusSeconds(5)),
            "Frist erreicht" to event(OPEN, type = null, sentAt = NOW.minus(RETENTION)),
            "andere Art" to event(OPEN, type = "RoleAssignmentChanged.v1"),
        )
        for ((case, given) in cases) {
            datenbank()
            history()
            sql(given)
            assertEquals(ALL, install().installed, case)
            assertEquals(setOf("1 a1 k1 a1", "1 b1 k1 b1"), values(EMAIL), case)
        }
    }

    /**
     * Nach dem ersten Lauf fallen die Formen unter `k1` weg, danach läuft eine Prozessinstanz.
     *
     * @spec SPEC-256 Nr. 9 f) · ein Typ ohne Objekte erhält die leere Tabelle
     * @spec SPEC-240 Nr. 3 · entfernte Formen entstehen nicht neu
     */
    @Test
    fun `Ein zweiter Lauf endet ohne Prüfung und Wirkung und legt entfernte Formen nicht neu an`() {
        history()
        assertEquals(ValueFormUpgradeResult(ALL, emptyList()), install())
        assertEquals(emptySet<String>(), rows("SELECT form FROM pfv_$CODE_HEX WHERE tenant_id = ?"))
        assertTrue(values(EMAIL).isNotEmpty())

        sql("DELETE FROM pfv_$EMAIL_HEX WHERE key_id = 'k1'")
        sql(instance("RUNNING"))
        assertEquals(ValueFormUpgradeResult(emptyList(), emptyList()), install())
        assertEquals(emptySet<String>(), values(EMAIL))
    }

    /**
     * Der Lauf legt die Tabellen in der Folge ihrer Namen an. Die Übernahme der letzten scheitert an einer Prüfung,
     * die ihr DDL hier zusätzlich trägt; im zweiten Aufruf legt es eine andere Tabelle an.
     */
    @Test
    fun `Ein Fehler in der Übernahme der letzten Tabelle hinterlässt keine der vorigen`() {
        val last = tables().maxBy { it.name }
        assertEquals("pfv_$CODE_HEX", last.name)
        store(id, mapOf("code" to "a1"), mapOf("code" to "b1"), type = "contract_other_object")
        history()
        val check = "ALTER TABLE ${last.name} ADD CHECK (key_id = 'k9');"
        val failing = last.copy(generatedDdl = "${last.generatedDdl}\n$check")
        assertThrows<java.sql.SQLException> { install(tables().filter { it != last } + failing) }
        assertEquals(emptySet<String>(), installed())

        val foreign = last.copy(generatedDdl = "CREATE TABLE fremd (id uuid)")
        val failure = assertThrows<IllegalStateException> { install(tables().filter { it != last } + foreign) }
        assertEquals("Das DDL legte ${last.name} nicht an.", failure.message)
        assertEquals(emptySet<String>(), installed())
    }

    /**
     * Eine zweite Verbindung schreibt die Instanz, bevor der Lauf beginnt, und schreibt sie fest, während er wartet.
     * Die Sitzung des Laufs beginnt einmal mit der Vorgabe des Dienstes und einmal mit `REPEATABLE READ`.
     *
     * @spec SPEC-256 Nr. 9 f) · Abbruch bei einer Prozessinstanz in `RUNNING`
     */
    @Test
    fun `Der Lauf wartet auf einen offenen Schreiber und sieht dessen Prozessinstanz`() {
        assertSeesWriter(Connection.TRANSACTION_READ_COMMITTED)
        datenbank()
        assertSeesWriter(Connection.TRANSACTION_REPEATABLE_READ)
    }

    private fun assertSeesWriter(isolation: Int) {
        history()
        val runner = Executors.newSingleThreadExecutor()
        try {
            DriverManager.getConnection(url).use { writer ->
                writer.autoCommit = false
                writer.createStatement().use { it.execute(instance("RUNNING")) }
                val run = runner.submit(Callable { install(isolation = isolation) })
                val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(30)
                while (waiting() == 0) {
                    check(!run.isDone) { "Der Lauf wartete nicht auf den Schreiber" }
                    check(System.nanoTime() < until) { "PostgreSQL meldet den Lauf nicht als wartend" }
                    Thread.sleep(10)
                }
                writer.commit()
                val failure = assertThrows<ExecutionException> { run.get(30, TimeUnit.SECONDS) }.cause
                assertEquals("Übernahme abgebrochen, der Bestand ist unverändert: 1 laufende Prozessinstanzen " +
                    "(RUNNING), 0 offene Ereignisse (ObjectChanged.v2)", failure?.message, "Isolationsstufe $isolation")
            }
        } finally {
            runner.shutdownNow()
        }
        assertEquals(emptySet<String>(), installed())
    }

    /** @spec SPEC-256 Nr. 9 · die Hexziffern gehören zu genau einer `attributeId` */
    @Test
    fun `Geltende Formen ohne ihr Attribut in der Historie brechen vor jeder Wirkung ab`() {
        store(id, mapOf(EMAIL to "a1", "mobilephone" to "c1"), columns = mapOf(EMAIL to "a1", PHONE to "c1"))
        current(EMAIL, id, "a1")
        current(PHONE, id, "c1", "c2")

        val failure = assertThrows<IllegalStateException> { install() }

        assertEquals("Übernahme abgebrochen, der Bestand ist unverändert: 2 Formen in pfm_$PHONE_HEX ohne ihr " +
            "Attribut in obj_contract_object_history", failure.message)
        assertEquals(emptySet<String>(), installed())
    }

    /** @spec SPEC-256 Nr. 9 e) und f) · allein die fehlende Tabelle entsteht und füllt sich */
    @Test
    fun `Eine vorhandene Formtabelle bleibt unverändert neben der neu gefüllten`() {
        store(id, mapOf(EMAIL to "a1", PHONE to "c1"), mapOf(EMAIL to "b1", PHONE to "d1"))
        current(EMAIL, id, "b1", "b2")
        current(PHONE, id, "d1", "d2")
        sql(hinweg("formtabelle-email"))

        assertEquals(ALL - "pfv_$EMAIL_HEX", install().installed)

        assertEquals(emptySet<String>(), values(EMAIL))
        assertEquals(setOf("1 c1 k1 c1", "1 d1 k1 d1", "1 d1 k2 d2"), values(PHONE))
    }

    /**
     * Erst fehlt die geltende Formtabelle von `mobilePhone`, dann auch die Objekttabelle des Typs ohne Objekte; die
     * Historie führt `mobilePhone` als Klartext. Am Ende steht allein noch, was die übrige Migration einrichtet.
     *
     * @spec SPEC-256 Nr. 9 f) · die Bereitstellung, die `pfv_` an einem Typ mit Objekten einrichtet
     */
    @Test
    fun `Ein Attribut ohne geltende Formtabelle bleibt der übrigen Migration und wird genannt`() {
        store(id, mapOf(EMAIL to "a1", PHONE to "$PLAIN klar"), mapOf(EMAIL to "b1"))
        current(EMAIL, id, "b1", "b2")
        sql("DROP TABLE pfm_$PHONE_HEX")
        sql("DROP TABLE pfm_$CODE_HEX, obj_contract_other_object, obj_contract_other_object_history")
        val deferred = listOf("pfv_$PHONE_HEX", "pfv_$CODE_HEX")

        assertEquals(ValueFormUpgradeResult(listOf("pfv_$EMAIL_HEX"), deferred), install())

        assertEquals(setOf("1 a1 k1 a1", "1 b1 k1 b1", "1 b1 k2 b2"), values(EMAIL))
        assertEquals(setOf("pfv_$EMAIL_HEX"), installed())
        assertEquals(ValueFormUpgradeResult(emptyList(), deferred), install())
        assertEquals(setOf("pfv_$EMAIL_HEX"), installed())
    }

    /** @spec SPEC-256 Nr. 9 f) · Formen der Historie gehen nicht ohne Meldung verloren */
    @Test
    fun `Formen in der Historie ohne geltende Formtabelle brechen vor jeder Wirkung ab`() {
        store(id, mapOf(EMAIL to "a1", PHONE to "c1"), mapOf(EMAIL to "a1", PHONE to "d1"), mapOf(EMAIL to "a1"))
        current(EMAIL, id, "a1")
        sql("DROP TABLE pfm_$PHONE_HEX")

        val failure = assertThrows<IllegalStateException> { install() }

        assertEquals("Übernahme abgebrochen, der Bestand ist unverändert: 2 Formen in der Historie ohne die " +
            "Formtabelle pfm_$PHONE_HEX oder die Tabelle obj_contract_object", failure.message)
        assertEquals(emptySet<String>(), installed())
    }

    /** Ohne das Prozessmodul fehlen dessen Tabellen; ein offenes Ereignis der Outbox zählt weiterhin. */
    @Test
    fun `Eine Installation ohne das Prozessmodul übernimmt ihren Bestand`() {
        history()
        sql("DROP TABLE blf_process_instance, blf_expected_event")
        sql(event(OPEN))
        assertAborted("0 laufende Prozessinstanzen (RUNNING), 1 offene Ereignisse (ObjectChanged.v2)")
        sql("UPDATE blf_outbox SET handled_at = now()")
        assertEquals(ALL, install().installed)
        assertEquals(setOf("1 a1 k1 a1", "1 b1 k1 b1"), values(EMAIL))
    }

    /** Ein Objekt mit einem früheren und einem geltenden Wert von `email`. */
    /**
     * @spec SPEC-256 Nr. 9 e), f)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `Erst nach Übernahme der früheren Formen bestätigt der Speicher die leere Gruppe`() {
        history()
        current(EMAIL, id, "b2")
        val objects = PostgresRegisteredObjectStore(DdlFixtureQuellen.registryStoreTypes)
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        fun remove(limit: Int) = unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.removeForms(tx, tenant, "contract_object", EMAIL, "k1", limit)
        }
        fun remaining() = rows("SELECT id, key_id, form FROM pfm_$EMAIL_HEX WHERE tenant_id = ?")

        assertThrows<TransactionFailed> { remove(2) }
        assertEquals(setOf("1 k1 b1", "1 k2 b2"), remaining())
        assertEquals(1, remove(1))
        assertThrows<TransactionFailed> { remove(1) }
        assertEquals(setOf("1 k2 b2"), remaining())
        install()
        assertEquals(setOf("1 a1 k1 a1", "1 b1 k2 b2"), values(EMAIL))
        assertEquals(1, remove(1))
        assertEquals(0, remove(1))
        assertEquals(setOf("1 b1 k2 b2"), values(EMAIL))
        assertEquals(setOf("1 k2 b2"), remaining())
    }

    private fun history() {
        store(id, mapOf(EMAIL to "a1"), mapOf(EMAIL to "b1"))
        current(EMAIL, id, "b1")
    }

    private fun assertAborted(counts: String, case: String = counts) {
        val failure = assertThrows<IllegalStateException>(case) { install() }
        assertEquals("Übernahme abgebrochen, der Bestand ist unverändert: $counts", failure.message, case)
        assertEquals(emptySet<String>(), installed(), case)
    }

    private fun install(
        tables: List<ValueFormTable> = tables(), isolation: Int = Connection.TRANSACTION_READ_COMMITTED,
    ): ValueFormUpgradeResult = connected { connection ->
        connection.transactionIsolation = isolation
        PostgresValueFormUpgrade.install(connection, tables, RETENTION, NOW)
    }

    private fun tables() = DdlFixtureQuellen.FORMTABELLEN.map { (pair, name) ->
        val type = if (pair == "formtabelle-code") "contract_other_object" else "contract_object"
        ValueFormTable(name, "obj_$type", hinweg(pair))
    }

    /**
     * Schreibt die Versionen [versions] eines Objekts und als Objektzeile die letzte, [columns] an ihrer Stelle. Ein
     * Wert ist ein Kürzel oder nach [PLAIN] ein Text, wie er dasteht.
     */
    private fun store(
        objectId: UUID, vararg versions: Map<String, String>, owner: TenantId = tenant,
        type: String = "contract_object", columns: Map<String, String> = versions.last(),
    ) = connected { connection ->
        val written = columns + if (type == "contract_object") mapOf("name" to "$PLAIN \"n\"") else emptyMap()
        val names = written.keys.map { "a_${it.lowercase()}" }
        val marks = names.joinToString { if (it == "a_name") "?::jsonb" else "?" }
        connection.prepareStatement("INSERT INTO obj_$type (tenant_id, id, schema_version, version, " +
            "${names.joinToString()}) VALUES (?, ?, '', ?, $marks)").use { insert ->
            insert.setString(1, owner.value)
            insert.setObject(2, objectId)
            insert.setLong(3, versions.size.toLong())
            written.values.forEachIndexed { index, value -> insert.setString(index + 4, stored(value)) }
            insert.executeUpdate()
        }
        versions.forEachIndexed { index, state ->
            connection.prepareStatement("INSERT INTO obj_${type}_history (tenant_id, id, schema_version, version, " +
                "state) VALUES (?, ?, '', ?, ?::jsonb)").use { insert ->
                insert.setString(1, owner.value)
                insert.setObject(2, objectId)
                insert.setLong(3, index + 1L)
                insert.setString(4, CanonicalJson.write(state.mapValues { stored(it.value) }))
                insert.executeUpdate()
            }
        }
    }

    /** Schreibt [forms] als geltende Formen von [attribute]. */
    private fun current(attribute: String, objectId: UUID, vararg forms: String, owner: TenantId = tenant) =
        connected { connection ->
            for (short in forms) {
                connection.prepareStatement("INSERT INTO pfm_${hex(attribute)} (tenant_id, id, key_id, form) " +
                    "VALUES (?, ?, ?, ?)").use { insert ->
                    insert.setString(1, owner.value)
                    insert.setObject(2, objectId)
                    insert.setString(3, "k${short[1]}")
                    insert.setString(4, stored(short))
                    insert.executeUpdate()
                }
            }
        }

    /** Zeilen von `pfv_` als `<Objekt> <Ablageform> <keyId> <Form>`. */
    private fun values(attribute: String, owner: TenantId = tenant) =
        rows("SELECT id, value_form, key_id, form FROM pfv_${hex(attribute)} WHERE tenant_id = ?", owner)

    private fun rows(select: String, owner: TenantId = tenant): Set<String> = connected { connection ->
        connection.prepareStatement(select).use { query ->
            query.setString(1, owner.value)
            query.executeQuery().use { rows ->
                val found = buildList {
                    val columns = 1..rows.metaData.columnCount
                    while (rows.next()) add(columns.joinToString(" ") { short(rows.getString(it)) })
                }
                found.toSet().also { assertEquals(found.size, it.size, "doppelte Zeile in $found") }
            }
        }
    }

    private fun installed(): Set<String> =
        connected(PostgresCatalogDigest::tables).filter { it.startsWith("pfv_") || it == "fremd" }.toSet()

    private fun waiting(): Int = connected { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT count(*) FROM pg_stat_activity WHERE datname = current_database() " +
                "AND cardinality(pg_blocking_pids(pid)) > 0").use { rows -> check(rows.next()).let { rows.getInt(1) } }
        }
    }

    private fun sql(statement: String) = umgebung.sql(url, statement)

    private fun <T> connected(work: (Connection) -> T): T = DriverManager.getConnection(url).use(work)

    private fun instance(status: String, owner: TenantId = tenant): String =
        "INSERT INTO blf_process_instance (tenant_id, instance_id, causes, correlation_id, current_step, " +
            "definition_id, definition_version, lease_version, next_run_at, package_digest, package_id, results, " +
            "status, step_attempts, trigger_event_id, trigger_occurred_at) VALUES ('${owner.value}', " +
            "gen_random_uuid(), '{}', gen_random_uuid()::text, 's', 'd', '1', 1, now(), 'x', 'p', '{}', " +
            "'$status', 0, gen_random_uuid(), now())"

    private fun event(
        eventId: UUID, type: String? = "ObjectChanged.v2", sentAt: Instant? = null, handledAt: Instant? = null,
    ): String {
        fun moment(at: Instant?) =
            at?.let { "'${it.truncatedTo(ChronoUnit.MICROS)}', ${it.nano % 1_000}" } ?: "NULL, NULL"
        val kind = type?.let { "'$it'" } ?: "NULL"
        return "INSERT INTO blf_outbox (tenant_id, event_id, occurred_at, causes, message_digest, type, sent_at, " +
            "sent_at_submicro, handled_at, handled_at_submicro) VALUES ('${tenant.value}', '$eventId', " +
            "'2030-01-01T00:00:00Z', '{}', 'x', $kind, ${moment(sentAt)}, ${moment(handledAt)})"
    }

    private fun expected(eventId: UUID, owner: TenantId = tenant): String =
        "INSERT INTO blf_expected_event (tenant_id, event_id, causes, correlation_id, expires_at, occurred_at, type) " +
            "VALUES ('${owner.value}', '$eventId', '{}', 'c', now(), now(), 'ObjectChanged.v2')"

    private fun hex(attribute: String) = if (attribute == EMAIL) EMAIL_HEX else PHONE_HEX

    /** Das Kürzel `a1` als Form `D1.k1.<43 Zeichen>`; ein Text nach [PLAIN] und ein Token stehen unverändert da. */
    private fun stored(value: String): String = when {
        value.startsWith(PLAIN) -> value.removePrefix("$PLAIN ")
        value.startsWith("T1.") -> value
        else -> "D1.k${value[1]}." + value[0].toString().repeat(42) + "A"
    }

    private fun short(value: String): String = when {
        value.startsWith("D1.") -> value.split('.').let { (_, keyId, tag) -> "${tag[0]}${keyId[1]}" }
        value.length == UUID_LENGTH -> UUID.fromString(value).leastSignificantBits.toString()
        else -> value
    }

    private companion object {
        const val EMAIL = "email"
        const val PHONE = "mobilePhone"
        const val EMAIL_HEX = "5cf046f4c2662027"
        const val PHONE_HEX = "1eac591393b67cac"
        const val CODE_HEX = "f1a6d5bd07066fc7"
        const val PLAIN = "text:"
        const val UUID_LENGTH = 36
        val ALL = listOf("pfv_$PHONE_HEX", "pfv_$EMAIL_HEX", "pfv_$CODE_HEX")
        val RETENTION: Duration = Duration.ofDays(30)
        val NOW: Instant = Instant.parse("2030-06-01T12:00:00.123456789Z")
        val OPEN = UUID(0, 9)
    }
}
