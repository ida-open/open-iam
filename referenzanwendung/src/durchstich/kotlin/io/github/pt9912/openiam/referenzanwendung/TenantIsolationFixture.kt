package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.iam.types.access.Role
import org.junit.jupiter.api.assertThrows
import java.lang.reflect.Modifier
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID

/**
 * Basiskomposition mit zwei Mandanten, je mit aktivem [TenantIsolationModel]. [statements] zeichnet die Anweisungen der
 * Komposition an ihrer Verbindungsquelle auf. [rows] und [auditRows] lesen über eine eigene Verbindung daran vorbei.
 */
internal class TenantIsolationFixture(
    database: String, work: Path, messaging: CalculationMessaging? = null,
) : AutoCloseable {
    private val url = installDerivedSchema(database, Referenzschema.registry(registry), work)
    private val signing = Freigabe()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    val statements = StatementRecording()
    val app = Basiskomposition(
        ::connect, clock = Clock { NOW }, registry = registry, lease = statements::lease,
        identityLookupKeys = ReferenzStartarchiv.keys,
        identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        calculationMessaging = messaging,
    )

    init {
        listOf(A, B).forEach(::prepare)
    }

    private fun prepare(tenant: TenantId) {
        ReferenzStartarchiv.keys.register(tenant)
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, NOW))
        }
        val records = PostgresRecordStore()
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) {
            records.insert(it, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            records.insert(it, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to TypedValue.Text("UTC"))))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), signing.eintraege)
        activate(tenant, TenantIsolationModel.policy("1"))
    }

    fun activate(tenant: TenantId, bytes: ByteArray) {
        val caller = caller(tenant)
        val stand = app.rules.submit(caller, bytes, signing.nachweis(tenant, bytes)).stand
        app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
    }

    /** Aufrufer mit [permission] als einziger Berechtigung des Sicherheitskontexts. Ohne [tenant] fehlt `tenantId`. */
    fun caller(tenant: TenantId?, permission: String = TenantIsolationModel.SETUP) = SecurityContext(
        permission, "USER", ISSUER, tenant?.value, null, setOf(permission), NOW, UUID.randomUUID().toString(),
    )

    fun create(tenant: TenantId, type: String, values: Map<String, String>): ObjectWriteResult = app.commands.create(
        caller(tenant), ObjectCreation(command(), type, values.mapValues { text(it.value) }),
    )

    /** Legt ein Objekt ohne Befehl, Ereignis und Audit an. */
    fun seed(tenant: TenantId, type: String, values: Map<String, String>): UUID {
        val id = UUID.randomUUID()
        val version = checkNotNull(registry.snapshot(type)).version
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            val properties = values.mapValues { text(it.value) }
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, version, 1, properties))
        }
        return id
    }

    /** Legt [LINK] ohne Befehl, Ereignis und Audit an. */
    fun link(tenant: TenantId, source: UUID, target: UUID): RelationInstance {
        val relation = RelationInstance(tenant, UUID.randomUUID(), LINK, source, target, 1)
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) {
            app.relations.insert(it, tenant, relation, fixtureOperationCauses)
        }
        return relation
    }

    fun state(tenant: TenantId, state: TenantState) = app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
        val current = checkNotNull(app.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
        check(app.tenants.update(tx, current.copy(state = state, version = current.version + 1), current.version))
    }

    fun rights(tenant: TenantId): Long = app.unitOfWork.execute(TransactionScope.Tenant(tenant)) {
        PostgresCounterStore().lock(it, tenant, CounterKey.Rights, CounterMode.READ)
    }

    fun outbox(tenant: TenantId): List<OutboxEntry> = app.unitOfWork.execute(TransactionScope.Tenant(tenant)) {
        PostgresOutboxStore().unsent(it, tenant, null, 1_000)
    }

    /** Ereignisse der Kette des Mandanten in ihrer Reihenfolge. */
    fun chain(tenant: TenantId): List<AuditEvent> {
        val scope = TransactionScope.Tenant(tenant)
        return app.unitOfWork.execute(scope) { tx -> app.auditChain.records(tx, scope, null, 1_000).map { it.event } }
    }

    /** Jede Zeile des Audits, die [tenant] nennt, als Text. */
    fun auditRows(tenant: TenantId): List<String> = connect().use { connection ->
        connection.textRows("SELECT to_jsonb(entry)::text FROM blf_audit entry ORDER BY tenant_id, sequence")
    }.filter { it.names(tenant) }

    /**
     * Jede Zeile jeder Tabelle außer den Tabellen des Audits, je Tabelle geordnet. Das Feld `archived` des
     * Löschprotokolls fehlt: Es wechselt mit der Zustellung an die Ablage im Hintergrund.
     */
    fun rows(): Map<String, List<String>> = connect().use { it.rowsOutsideAudit() }

    /** Die nicht leeren Tabellen aus [rows] mit den Zeilen, die [tenant] nennen. */
    fun rows(tenant: TenantId): Map<String, List<String>> =
        rows().mapValues { (_, rows) -> rows.filter { it.names(tenant) } }.filterValues { it.isNotEmpty() }

    private fun String.names(tenant: TenantId) = "\"${tenant.value}\"" in this

    private fun connect() = DriverManager.getConnection(url)

    override fun close() = app.close()

    companion object {
        val A = TenantId("grenze-a")
        val B = TenantId("grenze-b")
        const val ISSUER = "https://idp.example"
        const val ITEM = "grenze_objekt"
        const val SOURCE = "grenze_quelle"
        const val TARGET = "grenze_ziel"
        const val LINK = "grenze_verweis"

        /** Typ, den allein der Aufbau lesen darf. */
        const val CLOSED = "grenze_geschlossen"

        /** Typ, zu dem das Modell keine Regel nennt. */
        const val UNRULED = "grenze_ohne_regel"
        val NOW: Instant = Instant.parse("2099-01-01T00:00:00Z")
        private val registry = Basiskomposition.registry(listOf(TenantIsolationTypes), "referenzanwendung")

        fun text(value: String): ObjectValue = TypedValue.Text(value)

        fun command() = UUID.randomUUID().toString()

        fun values(instance: ObjectInstance): Map<String, String> =
            instance.properties.mapValues { (_, value) -> (value as TypedValue.Text).value }

        /** Die Abweisung mit allem, was der Aufrufer an ihr lesen kann. */
        fun rejection(call: () -> Unit): Rejection =
            assertThrows<BlfException> { call() }.let { Rejection(it.code, it.message, details(it)) }

        /** Ursachen, unterdrückte Ausnahmen und die Felder einer Unterklasse von [BlfException]. */
        private fun details(failure: BlfException): List<String> {
            val own = generateSequence<Class<*>>(failure.javaClass) { it.superclass }
                .takeWhile { it != BlfException::class.java }.flatMap { it.declaredFields.asSequence() }
                .filterNot { Modifier.isStatic(it.modifiers) }
                .map { it.isAccessible = true; "${it.name}=${it.get(failure)}" }
            val causes = generateSequence(failure.cause) { it.cause } + failure.suppressed
            return (own + causes.map { it.toString() }).toList()
        }
    }

    /** Ohne weitere Angaben trägt eine Abweisung allein ihren Code, auch als Text. */
    data class Rejection(
        val code: ErrorCode, val message: String? = code.name, val details: List<String> = emptyList(),
    )
}

private val ARCHIVED = Regex(""""archived": (true|false), """)

/**
 * Jede Zeile jeder Tabelle außer den Tabellen des Audits, je Tabelle geordnet, ohne das Feld `archived` des
 * Löschprotokolls.
 */
internal fun Connection.rowsOutsideAudit(): Map<String, List<String>> =
    textRows("SELECT tablename FROM pg_tables WHERE schemaname = current_schema() ORDER BY tablename")
        .filterNot { "audit" in it }
        .associateWith { table ->
            textRows("SELECT to_jsonb(entry)::text FROM \"$table\" entry").map { it.replace(ARCHIVED, "") }.sorted()
        }

/** Die erste Spalte jeder Zeile von [sql]. */
internal fun Connection.textRows(sql: String): List<String> = createStatement().use { statement ->
    statement.executeQuery(sql).use { result -> buildList { while (result.next()) add(result.getString(1)) } }
}

private object TenantIsolationTypes : TypeModuleProvider {
    override val types = listOf(
        Role::class.java, IsolatedItem::class.java, IsolatedSource::class.java, IsolatedTarget::class.java,
        ClosedItem::class.java, UnruledItem::class.java,
    )
}

@ObjectType(TenantIsolationFixture.ITEM)
private data class IsolatedItem(
    val title: String?, val area: String?, @Unique val code: String?, val secret: String?, @Indexed val label: String?,
)

@ObjectType(TenantIsolationFixture.SOURCE)
@Relation(id = TenantIsolationFixture.LINK, target = TenantIsolationFixture.TARGET)
private data class IsolatedSource(val area: String?)

@ObjectType(TenantIsolationFixture.TARGET)
private data class IsolatedTarget(val area: String?)

@ObjectType(TenantIsolationFixture.CLOSED)
private data class ClosedItem(val title: String?)

@ObjectType(TenantIsolationFixture.UNRULED)
private data class UnruledItem(val title: String?)
