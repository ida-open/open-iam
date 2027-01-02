package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.ReceivedSignal
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import java.math.BigDecimal
import java.sql.Connection
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows

/**
 * Mandant [name] der Datenbank [url], die [install] vorbereitet hat: Basiskomposition mit dem Typ [TYPE], einem
 * Schlüsselbestand aus `mac-1` und `vault-1` und Beobachtung der Verbindungen je Faden ([observed]).
 */
internal class ProtectedValuesFixture(
    private val url: String, name: String, private val physical: (Connection) -> Connection = { it },
    private val aufbau: Bauart? = null,
) : AutoCloseable {
    val tenant = TenantId(name)
    val scope = TransactionScope.Tenant(tenant)
    val caller = SecurityContext("operator", "USER", "https://idp.example", tenant.value, null, setOf("write"),
        NOW, UUID.randomUUID().toString())
    val stand = MemoryPseudonymKeys(null, confirmationRequired = false)
    val keys = FailingKeys(stand)
    private val stock = RecordPseudonymKeyStore(PostgresRecordStore(javaClass.classLoader, listOf("blf-security")))

    /** Uhr jeder Instanz dieses Mandanten. */
    @Volatile var now: Instant = NOW

    /** Zahl der Lesungen der Uhr. */
    val clockReads = AtomicInteger()
    val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val pauseAfterCommit = ThreadLocal<Boolean>()
    private val reconciliation = ThreadLocal<Int>()
    private val hook = ThreadLocal<(String, String) -> Unit>()
    val logs = CopyOnWriteArrayList<LogEntry>()
    private val receiver = PseudonymSignals()
    private val events = object : ObservabilityPort by receiver {
        override fun log(entry: LogEntry) {
            logs += entry
            receiver.log(entry)
        }
    }
    val app = replica(keys)
    private var commands = 0

    init {
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, NOW))
        }
        stand.introduce(tenant, "mac-1", KeyPurpose.MAC, 256, NOW.minusSeconds(100))
        stand.introduce(tenant, "vault-1", KeyPurpose.VAULT, 256, NOW.minusSeconds(100))
    }

    /** Eine weitere Instanz der Anwendung mit dem Schlüsselbestand [provider] und dem Abstand [interval]. */
    fun replica(
        provider: PseudonymKeyProvider, interval: Duration = PseudonymKeyWork.PSEUDONYM_KEY_CHECK_INTERVAL,
        policy: PolicyPort? = null, batchSize: Int = 500, destination: String = url, notice: RestoreNotice? = null,
        execution: ProcessExecution? = null,
    ): Aufbau {
        val basis = Grundlage(
            { physical(DriverManager.getConnection(destination.substringBefore('?'), RUNTIME_ROLE, "")) },
            registry, GRANTS, Clock { now.also { clockReads.incrementAndGet() } }, policy,
            observability = events, pseudonymKeys = provider, lease = { take -> { observe(take()) } },
        )
        return aufbau.start(basis) {
            Basiskomposition(
                basis.connections, basis.grants, basis.clock, registry = basis.registry, customPolicy = basis.policy,
                archiveObservability = basis.observability, engineObservability = basis.observability,
                processExecution = execution, restore = notice, auditKeys = notice?.let { FixturePublicAuditKeys() },
                identityLookupKeys = ReferenzStartarchiv.keys, identityDeletionArchive = ReferenzStartarchiv.archive,
                identityMarkArchive = ReferenzStartarchiv.archive, pseudonymKeys = basis.pseudonymKeys,
                pseudonymKeyCheckInterval = interval, pseudonymRekeyBatchSize = batchSize, lease = basis.lease,
            )
        }
    }

    /** Führt [work] aus; [events] erhält je Anweisung `prepare` mit ihrem Text, dazu `commit` und `rollback`. */
    fun <T> observed(events: (String, String) -> Unit, work: () -> T): T {
        hook.set(events)
        return try { work() } finally { hook.remove() }
    }

    /** Unterbricht einen fälligen Mandantenaufruf nach Mandantenlesung und Commit des Abgleichs (SPEC-087). */
    fun <T> beforeClaim(work: () -> T): T {
        reconciliation.set(0)
        return try {
            work()
        } finally {
            if (reconciliation.get() == 2) Thread.interrupted()
            reconciliation.remove()
        }
    }

    private fun observe(connection: Connection): Connection = object : Connection by connection {
        override fun prepareStatement(sql: String) = event("prepare", sql).let { connection.prepareStatement(sql) }

        override fun commit() {
            val after = pauseAfterCommit.get() == true
            if (!after) event("commit", "")
            connection.commit()
            if (after) event("commit", "")
            reconciliation.get()?.let {
                reconciliation.set(it + 1)
                if (it == 1) Thread.currentThread().interrupt()
            }
        }

        override fun rollback() = connection.rollback().also { event("rollback", "") }
    }

    private fun event(kind: String, sql: String) {
        hook.get()?.invoke(kind, sql)
    }

    /** Hält [first] für [during] am Commit der Schreibung [write] an, bei [after] direkt nach dem Festschreiben. */
    fun <A, B> heldAtCommit(
        first: () -> A, write: Regex = WRITE, after: Boolean = false, during: () -> B,
    ): Pair<A, B> {
        val paused = CountDownLatch(1)
        val release = CountDownLatch(1)
        val holder = concurrently {
            pauseAfterCommit.set(after)
            var written = false
            observed({ kind, sql ->
                written = written || write.containsMatchIn(sql)
                if (kind == "commit" && written) {
                    paused.countDown()
                    check(release.await(WAIT_SECONDS, TimeUnit.SECONDS)) { "Halter nicht freigegeben" }
                }
            }, first)
        }
        val result = try {
            val limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(WAIT_SECONDS)
            while (!paused.await(20, TimeUnit.MILLISECONDS)) {
                if (holder.isDone) {
                    holder.join()
                    error("Halter endete ohne Schreibung")
                }
                check(System.nanoTime() < limit) { "Halter erreicht keinen Commit" }
            }
            during()
        } finally {
            release.countDown()
        }
        return holder.get(WAIT_SECONDS, TimeUnit.SECONDS) to result
    }

    fun <T> concurrently(work: () -> T): CompletableFuture<T> = CompletableFuture<T>().also { result ->
        thread(isDaemon = true) {
            runCatching(work).fold(result::complete, result::completeExceptionally)
        }
    }

    /** Wartet, bis eine Transaktion der Datenbank auf eine andere wartet. */
    fun awaitBlocked() {
        val limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(WAIT_SECONDS)
        while (query("SELECT count(*)::text FROM pg_stat_activity WHERE datname = current_database() " +
                "AND cardinality(pg_blocking_pids(pid)) > 0").single() == "0") {
            check(System.nanoTime() < limit) { "Keine Transaktion wartet" }
            Thread.sleep(20)
        }
    }

    fun creation(vararg values: Pair<String, String>) = ObjectCreation("anlage-${UUID.randomUUID()}", TYPE,
        texts(*values) + ("name" to TypedValue.Text("probe")))

    fun change(id: UUID, vararg values: Pair<String, String?>) = ObjectUpdate("aenderung-${++commands}", TYPE, id,
        current(id).version, values.associate { (attribute, value) -> attribute to value?.let(TypedValue::Text) })

    fun create(vararg values: Pair<String, String>, on: Aufbau = app): UUID =
        on.commands.create(caller, creation(*values)).objectId

    fun update(id: UUID, vararg values: Pair<String, String?>): Long =
        app.commands.update(caller, change(id, *values)).version

    fun current(id: UUID): ObjectInstance = app.queries.get(caller, TYPE, id)

    fun form(id: UUID, attribute: String) = (current(id).properties.getValue(attribute) as PseudonymizedValue).form

    /** Die Objekte, die der Speicher über eine der Gleichheitsformen [forms] von [attribute] findet. */
    fun byForms(attribute: String, forms: List<EqualityForm>): List<UUID> = app.unitOfWork.execute(scope) { tx ->
        objects.pageByValue(tx, tenant, TYPE, attribute, ValueMatch.FORM_TABLE,
            forms.map { PseudonymizedValue(it.form) }, null, 10).map { it.id }
    }

    /** Der Eintrag des Tokens von [attribute] am Objekt [id]; `null`, wenn der Tresor es nicht führt. */
    fun entry(id: UUID, attribute: String): VaultEntry? = entry(attribute, form(id, attribute))

    fun entry(attribute: String, form: String): VaultEntry? = app.unitOfWork.execute(scope) { tx ->
        app.pseudonymVault.get(tx, tenant, AttributeContext(tenant, TYPE, attribute), form.removePrefix("T1."))
    }

    /** Führt [next] ein, löst [previous] ab und erfasst beide Zustände wie der Abgleich des Schlüsselbestands. */
    fun rotate(purpose: KeyPurpose, previous: String, next: String) {
        val at = stand.keyState(tenant, previous).validFrom.plusSeconds(1)
        stand.retire(tenant, previous, at)
        stand.introduce(tenant, next, purpose, 256, at)
        record(purpose, previous, next)
    }

    /** Erfasst [next] als aktiven und [previous] als abgelösten Schlüssel. */
    fun record(purpose: KeyPurpose, previous: String, next: String) = app.unitOfWork.execute(scope) { tx ->
        val old = stand.keyState(tenant, previous)
        val new = stand.keyState(tenant, next)
        check(stock.compareAndSetKey(tx, tenant, null, PseudonymKeyRecord(previous, purpose,
            activatedAt = old.validFrom, retiredAt = new.validFrom, version = 1)))
        check(stock.compareAndSetKey(tx, tenant, null,
            PseudonymKeyRecord(next, purpose, activatedAt = new.validFrom, version = 1)))
        if (purpose == KeyPurpose.VAULT) stock.readSeal(tx, tenant)?.let { seal ->
            check(stock.compareAndSetSeal(tx, tenant, seal, seal.copy(keyId = next, validFrom = new.validFrom)))
        }
    }

    fun code(what: String = "", call: () -> Any?): ErrorCode = assertThrows<BlfException>(what) { call() }.code

    /** Geltender Stand und Historie aller Objekte des Typs, einschließlich der gespeicherten Formen. */
    fun objectRows() = listOf("obj_$TYPE", "obj_${TYPE}_history").associateWith { table ->
        query("SELECT row_to_json(t)::text FROM $table AS t WHERE tenant_id = '${tenant.value}' ORDER BY 1")
    }

    /** Jede Zeile des Mandanten in jeder Tabelle der Anwendung und des Tresors. */
    fun rows(): Map<String, List<String>> {
        val tables = query("SELECT table_schema || '.' || table_name FROM information_schema.columns " +
            "WHERE column_name = 'tenant_id' AND table_schema IN ('public', 'blf_vault') ORDER BY 1")
        return tables.associateWith { table ->
            query("SELECT row_to_json(t)::text FROM $table AS t WHERE tenant_id = '${tenant.value}' ORDER BY 1")
        }
    }

    /** Leert den begrenzten Puffer des Testadapters zwischen den Aufrufen eines langen Szenarios. */
    fun exportSignals() = receiver.export()

    /** Alle Eingaben am Port einschließlich der Momentwerte dieses Exports. */
    fun capturedSignals(): List<String> {
        receiver.export()
        return receiver.captured()
    }

    fun signals(): List<ReceivedSignal> {
        receiver.export()
        return receiver.received()
    }

    /** Jede Lesung sieht den festgeschriebenen Stand über eine neue Verbindung. */
    fun grantStatus(grantId: UUID) = query(
        "SELECT status FROM blf_reidentification_grant WHERE tenant_id = '${tenant.value}' AND grant_id = '$grantId'",
    ).single()

    /** Verschiebt den unabhängigen Lauf für phone, damit genau der Lauf für pin zur Übernahme ansteht. */
    fun pinFirst() {
        DriverManager.getConnection(url).use { db ->
            db.prepareStatement("UPDATE blf_pseudonymization_run SET next_run_at = next_run_at + interval '1 day' " +
                "WHERE tenant_id = ? AND attribute_id = 'phone' AND status = 'PENDING'").use {
                it.setString(1, tenant.value)
                assertEquals(1, it.executeUpdate())
            }
        }
    }

    fun grantEvents(): List<AuditEventDraft> = app.unitOfWork.execute(scope) { tx ->
        app.auditChain.records(tx, scope, null, Int.MAX_VALUE).map { it.event.draft }.filter { it.action == "REIDENTIFICATION" }
    }

    /** Die Ereignisse `PSEUDONYM_KEY_CHANGE` als Kennung und Grund, in der Reihenfolge der Kette. */
    fun keyEvents(): List<String> = query("SELECT object_id || ' ' || reason_code FROM blf_audit WHERE tenant_id = " +
        "'${tenant.value}' AND action = 'PSEUDONYM_KEY_CHANGE' ORDER BY sequence")

    /** Die Läufe als Art, Attribut, Zustand und Schlüssel, geordnet. */
    fun runs(): List<String> = query("SELECT concat_ws(' ', kind, attribute_id, status, seal_key_id, " +
        "destroyed_key_id) FROM blf_pseudonymization_run WHERE tenant_id = '${tenant.value}' ORDER BY 1")

    /** Der erfasste Stand der Schlüssel, geordnet nach Kennung. */
    fun recorded(): List<PseudonymKeyRecord> = app.unitOfWork.execute(scope) { stock.readKeys(it, tenant) }

    fun sealKeyId(): String? = app.unitOfWork.execute(scope) { stock.readSeal(it, tenant)?.keyId }

    /** Ändert den Satz des Mandanten mit [change]. */
    fun tenant(change: (Tenant) -> Tenant) = app.unitOfWork.execute(TransactionScope.Installation) { tx ->
        val stored = checkNotNull(app.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
        check(app.tenants.update(tx, change(stored).copy(version = stored.version + 1), stored.version))
    }

    fun searchAudit() = query("SELECT concat_ws(' ', outcome, reason_code) FROM blf_audit " +
        "WHERE tenant_id = '${tenant.value}' AND action = 'PSEUDONYM_QUERY' ORDER BY sequence")

    fun runEvents() = query("SELECT object_id FROM blf_audit WHERE tenant_id = '${tenant.value}' " +
        "AND action = 'PSEUDONYMIZATION_RUN' AND outcome = 'EXECUTED' ORDER BY sequence")

    private fun query(sql: String): List<String> = DriverManager.getConnection(url).use { admin ->
        admin.createStatement().use { statement ->
            statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    override fun close() {
        app.close()
        receiver.close()
    }

    companion object {
        const val TYPE = "protected_probe"
        const val LINK = "protected_probe_link"
        private const val VAULT_OWNER = "protected_vault_owner"
        private const val RUNTIME_ROLE = "protected_app"
        private const val WAIT_SECONDS = 30L
        val NOW: Instant = Instant.parse("2099-01-01T00:00:00Z")
        val WRITE = Regex("^\\s*(INSERT|UPDATE|DELETE)|blf_vault\\.(insert_entry|add_ref|release_ref|reseal_entry)")
        val registry = TypeRegistry.register("referenzanwendung", listOf(ProtectedProbeTypes))
        private val GRANTS = listOf("object.create", "object.update", "object.read", "object.delete",
            "relation.create", "relation.read").map { Grant("write", it, TYPE) } + Grant("write", "schema.read", typeId = null) +
            Grant("query", "pseudonym.query", TYPE) +
            Grant("ask", "pseudonym.reidentify.request", TYPE) +
            Grant("readValues", "object.read", TYPE) +
            Grant("approve", "pseudonym.reidentify.approve", TYPE) +
            Grant("runs", "pseudonymization.run.read", typeId = null) +
            Grant("runs", "pseudonymization.run.resume", typeId = null)

        fun texts(vararg values: Pair<String, String>) = values.associate { (id, value) -> id to TypedValue.Text(value) }

        /** Legt den Tresor der Datenbank [url] an und die Rollen des Servers, soweit sie fehlen. */
        fun install(url: String) = DriverManager.getConnection(url).use { admin ->
            admin.createStatement().use { sql ->
                for (role in listOf("$VAULT_OWNER NOLOGIN", "$RUNTIME_ROLE LOGIN")) {
                    sql.execute("DO \$\$ BEGIN CREATE ROLE $role; EXCEPTION WHEN duplicate_object THEN NULL; END \$\$")
                }
                sql.execute(PostgresVaultSetup.sql(VAULT_OWNER, RUNTIME_ROLE))
                sql.execute("GRANT USAGE ON SCHEMA public TO $RUNTIME_ROLE")
                sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO $RUNTIME_ROLE")
            }
        }
    }
}

/** Schlüsselverwaltung, deren Aufruf [failing] scheitert. */
internal class FailingKeys(private val keys: PseudonymKeyProvider) : PseudonymKeyProvider by keys {
    @Volatile var failing: String? = null

    /** Ein Szenario kann die Folge der Zufallsbytes für seine Token vorgeben. */
    var tokenBytes: (Int) -> ByteArray = keys::randomBytes

    override fun randomBytes(n: Int) = tokenBytes(n)

    private fun <T> call(name: String, work: () -> T): T {
        check(name != failing) { "Schlüsselverwaltung nicht verfügbar" }
        return work()
    }

    override fun keys(tenantId: TenantId): List<PseudonymKeyState> = call("keys") { keys.keys(tenantId) }

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String =
        call("activeKeyId-$purpose") { keys.activeKeyId(tenantId, purpose) }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray =
        call("mac") { keys.mac(tenantId, keyId, input) }

    override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray =
        call("seal") { keys.seal(tenantId, keyId, plaintext, aad) }
}

private object ProtectedProbeTypes : TypeModuleProvider {
    override val types = listOf(ProtectedProbe::class.java)
}

private enum class ProbeStatus { OPEN, CLOSED }

@ObjectType(ProtectedValuesFixture.TYPE)
@Relation(id = ProtectedValuesFixture.LINK, target = ProtectedValuesFixture.TYPE, min = 0, max = 1)
private data class ProtectedProbe(
    @Indexed val name: String,
    @Calculated val label: String?,
    val code: String?,
    val uid: UUID?,
    val status: ProbeStatus?,
    val numbers: List<Long>?,
    @Decimal(precision = 8, scale = 2) val amounts: List<BigDecimal>?,
    @Indexed val level: Long?,
    @Indexed val flag: Boolean?,
    @Indexed val date: LocalDate?,
    @Indexed val stamp: Instant?,
    @Indexed @Decimal(precision = 8, scale = 2) val amount: BigDecimal?,
    val notes: List<String>?,
    @Unique @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val mail: String?,
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val nick: String?,
    @Unique @Pseudonymized(PseudonymizationMode.TOKENIZED) val phone: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val pin: String?,
)
