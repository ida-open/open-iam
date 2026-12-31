package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.iam.types.access.Role
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Basiskomposition mit den Typen [ITEM] und [TARGET] und dem Mandanten [tenant]: mit [own] und ohne den Typ `role`
 * gilt die eigene Umsetzung [policy], sonst das Mandantenmodell, das ein Fall mit [activate] einspielt.
 * [statements] nennt den Haltepunkt eines Falls an den Anweisungen der Komposition, [onLease] läuft vor jeder geliehenen
 * Verbindung im Faden, der sie leiht.
 */
internal class ReadRightsFixture(database: String, work: Path, val own: Boolean) : AutoCloseable {
    private val registry = if (own) OWN_REGISTRY else MODEL_REGISTRY
    private val url = installDerivedSchema(database, Referenzschema.registry(registry), work)
    private val signing = Freigabe()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)

    @Volatile
    var onLease: () -> Unit = {}

    @Volatile
    var statements: Sperrhalt? = null
    val policy = RecordingPolicy(PostgresPolicyDataSource(registry.snapshots))
    val tenant = TenantId("leserecht")
    val scope = TransactionScope.Tenant(tenant)
    val app = Basiskomposition(
        ::connect, clock = Clock { NOW }, registry = registry, customPolicy = policy.takeIf { own }, lease = ::lease,
        identityLookupKeys = ReferenzStartarchiv.keys,
        identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
    )

    init {
        prepare(tenant)
    }

    private fun lease(take: () -> Connection): () -> Connection = {
        onLease()
        take().let { connection -> statements?.observe(connection) ?: connection }
    }

    private fun prepare(tenant: TenantId) {
        ReferenzStartarchiv.keys.register(tenant)
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, NOW))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), signing.eintraege)
    }

    fun activate(bytes: ByteArray) {
        val setup = caller(ReadRights.SETUP)
        val stand = app.rules.submit(setup, bytes, signing.nachweis(tenant, bytes)).stand
        app.rules.activate(setup, stand.packageId, stand.version, stand.digest)
    }

    /** Der Aufrufer [principal] mit [permissions]; dieselbe Person kann in zwei Aufrufen verschiedene haben. */
    fun caller(permissions: Set<String>, principal: String = "aufrufer") = SecurityContext(
        principal, "USER", TenantIsolationFixture.ISSUER, tenant.value, null, permissions, NOW,
        UUID.randomUUID().toString(),
    )

    fun create(type: String, values: Map<String, String>): UUID = app.commands.create(
        caller(ReadRights.SETUP), ObjectCreation(command(), type, values.mapValues { text(it.value) }),
    ).objectId

    /** Ändert als Aufbau ein Objekt im Stand [ObjectInstance.version] seiner gespeicherten Zeile. */
    fun change(type: String, id: UUID, vararg values: Pair<String, String?>): ObjectWriteResult = app.commands.update(
        caller(ReadRights.SETUP, "aufbau"),
        ObjectUpdate(command(), type, id, stored(type, id).version, values.associate { (name, value) ->
            name to value?.let(::text)
        }),
    )

    /** Der gespeicherte Stand, am Port vorbei gelesen. */
    fun stored(type: String, id: UUID): ObjectInstance = app.unitOfWork.execute(scope) { tx ->
        checkNotNull(objects.find(tx, tenant, type, id, forUpdate = false))
    }

    fun evaluation(pack: String, id: UUID) =
        EvaluationRequest(tenant, command(), pack, null, null, null, ITEM, id)

    fun validation(id: UUID) = ValidationRequest(tenant, command(), ITEM, id, null, emptyMap(), emptyList(), emptyList())

    fun query(value: String) = AttributeQuery(tenant, ITEM, MARK, text(value), AddressUse.NONE, null, null,
        checkNotNull(registry.snapshot(ITEM)).version, command())

    /** Jede Zeile jeder Tabelle außer den Tabellen des Audits. */
    fun rows(): Map<String, List<String>> = connect().use { it.rowsOutsideAudit() }

    fun auditRows(): List<String> =
        connect().use { it.textRows("SELECT to_jsonb(entry)::text FROM blf_audit entry ORDER BY sequence") }

    /** Nimmt der Aufzeichnung von [commandId] jede Frage [action], als hätte ein früherer Stand sie geschrieben. */
    fun forget(commandId: String, action: String) = connect().use { connection ->
        connection.prepareStatement("UPDATE blf_command SET questions = (SELECT coalesce(jsonb_agg(q), '[]'::jsonb) FROM " +
            "jsonb_array_elements(questions) q WHERE q->>'action' <> ?) WHERE command_id = ?").use { statement ->
            statement.setString(1, action)
            statement.setString(2, commandId)
            check(statement.executeUpdate() == 1)
        }
    }

    /**
     * Wartet, bis genau eine Sitzung an einer anderen wartet, die in ihrer Transaktion ruht, und nennt ihre
     * Anweisung. PostgreSQL liest den Text der Anweisung vor der Sperre; erst zwei gleiche Ablesungen nacheinander
     * gehören zusammen. Läuft [LIMIT_MILLIS] ab, scheitert der Fall.
     */
    fun awaitBlocked(): String = connect().use { connection ->
        val end = System.nanoTime() + LIMIT_MILLIS * NANOS
        var previous = emptyList<String>()
        while (System.nanoTime() < end) {
            val waiting = connection.textRows(BLOCKED)
            if (waiting.size == 1 && waiting == previous) return waiting.single()
            previous = waiting
            Thread.sleep(POLL_MILLIS)
        }
        error("Keine Sitzung wartet an einer anderen")
    }

    private fun connect() = DriverManager.getConnection(url)

    override fun close() = app.close()

    companion object {
        const val ITEM = "leserecht_objekt"
        const val TARGET = "leserecht_ziel"
        const val LINK = "leserecht_verweis"

        /** Von [TARGET] auf [ITEM]. */
        const val BACK = "leserecht_rueckverweis"

        /** Das Attribut A der Fälle, an beiden Typen; an [ITEM] mit Index und eindeutig. */
        const val MARK = "mark"
        const val STATUS = "status"
        const val LIMIT_MILLIS = 20_000L
        private const val NANOS = 1_000_000L
        private const val POLL_MILLIS = 20L
        private const val BLOCKED = "SELECT waiting.query FROM pg_stat_activity waiting JOIN pg_stat_activity " +
            "holding ON holding.pid = ANY (pg_blocking_pids(waiting.pid)) WHERE waiting.datname = current_database() " +
            "AND holding.state = 'idle in transaction'"
        private val NOW = TenantIsolationFixture.NOW
        private val OWN_REGISTRY = TypeRegistry.register("referenzanwendung", listOf(OwnReadRightsTypes))
        private val MODEL_REGISTRY = Basiskomposition.registry(listOf(ModelReadRightsTypes), "referenzanwendung")

        fun text(value: String): ObjectValue = TypedValue.Text(value)

        fun command() = UUID.randomUUID().toString()
    }
}

/**
 * Eigene Umsetzung des Policy-Ports: antwortet nach [answer] und zeichnet jede Frage auf, bevor sie antwortet. [before]
 * läuft zwischen Aufzeichnung und Antwort; dort hält ein Fall den Aufruf an. Sie meldet nichts als geschützt.
 *
 * Die Basiskomposition ohne Rolle reicht eine Lesesicht ohne Objekte. Die Umsetzung liest daher über [data] in der
 * Transaktion der gereichten Sicht, also im Lesestand des Aufrufs.
 */
internal class RecordingPolicy(private val data: PolicyDataSource) : PolicyPort by GrantPolicy(emptyList()) {
    private val requests = CopyOnWriteArrayList<PolicyRequest>()

    @Volatile
    var before: (PolicyRequest) -> Unit = {}

    @Volatile
    var answer: (PolicyReadView, PolicyRequest) -> Outcome = ReadRights::decide

    override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
        requests += request
        before(request)
        return PolicyDecision(answer(data.view(view.transaction, view.scope, null), request))
    }

    override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>) = requests.map { decide(view, it) }

    /** Die Fragen, die [work] auslöst. */
    fun during(work: () -> Unit): List<PolicyRequest> {
        requests.clear()
        work()
        return requests.toList()
    }
}

@ObjectType(ReadRightsFixture.ITEM)
@Relation(id = ReadRightsFixture.LINK, target = ReadRightsFixture.TARGET)
private data class ReadRightsItem(
    val title: String?, val code: String?, val status: String?, @Indexed @Unique val mark: String?, val ref: UUID?,
)

@ObjectType(ReadRightsFixture.TARGET)
@Relation(id = ReadRightsFixture.BACK, target = ReadRightsFixture.ITEM)
private data class ReadRightsTarget(val title: String?, val status: String?, val mark: String?)

private object OwnReadRightsTypes : TypeModuleProvider {
    override val types = listOf(ReadRightsItem::class.java, ReadRightsTarget::class.java)
}

private object ModelReadRightsTypes : TypeModuleProvider {
    override val types = OwnReadRightsTypes.types + Role::class.java
}
