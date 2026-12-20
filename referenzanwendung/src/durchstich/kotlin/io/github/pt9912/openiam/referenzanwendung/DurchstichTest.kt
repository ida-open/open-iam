package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows

/**
 * Durchstich gegen PostgreSQL (LH-FA-02, LH-FA-06, LH-FA-36): Identität anlegen und ändern über die Driving Ports der
 * Basiskomposition; Objekt, Historie, Outbox, Kettenglied und Datensatz des Lebenszyklus entstehen gemeinsam oder gar
 * nicht. Die Adresse der Datenbank nennt `openiam.durchstich.jdbcUrl`; jeder Fall arbeitet in eigenen Mandanten.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DurchstichTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val app = Basiskomposition(connections,
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
    )

    private val tables = listOf("obj_identity", "obj_identity_history", "blf_outbox", "blf_audit", "iam_identity_lifecycle")

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    @AfterAll
    fun closeApp() {
        app.close()
    }

    @Test
    fun `Legacy-Löschung prüft Berechtigung und Pflichtteilnehmer ohne versuchte Relationstabellenabfrage`() {
        val tenantId = tenant()
        val principal = context(tenantId)
        val created = app.commands.create(principal, ObjectCreation(
            "legacy-deletion-seed", "identity", mapOf("x_given_name" to TypedValue.Text("Ada")),
        ))
        connections().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT to_regclass('rel_identity_manager') IS NULL").use { rows ->
                    assertTrue(rows.next() && rows.getBoolean(1))
                }
            }
        }
        val command = ObjectDeletion("legacy-delete", "identity", created.objectId, created.version)
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
            app.commands.delete(principal, command)
        }.code)
        val deletionGrant = Grant("iam-admin", "object.delete", "identity")
        Basiskomposition(connections, grants = Basiskomposition.GRANTS + deletionGrant,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { granted ->
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> {
                granted.commands.delete(principal, command)
            }.code)
            assertEquals(created.version, granted.queries.get(principal, "identity", created.objectId).version)
        }
    }

    /** @spec SPEC-042 h) Korrelationskennung */
    @Test
    fun `gebundener Schemaport verwendet die konfigurierte Kennungsform`() {
        val readSchema = Grant("iam-admin", "schema.read", typeId = null)
        Basiskomposition(connections, grants = Basiskomposition.GRANTS + readSchema,
            correlationIdTokenMaxLength = "40",
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { configured ->
            val caller = context(tenant()).copy(correlationId = "a".repeat(40))
            assertEquals(Basiskomposition.IDENTITY, configured.schemaQueries.getType(caller, "identity"))
            val tooLong = caller.copy(correlationId = "a".repeat(41))
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
                configured.schemaQueries.listTypes(tooLong)
            }.code)
        }
    }

    private fun tenant(state: TenantState = TenantState.ACTIVE): String {
        val id = "t-" + UUID.randomUUID().toString().take(8)
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(TenantId(id)), state, 1, Instant.EPOCH))
        }
        return id
    }

    private fun context(tenant: String, permission: String = "iam-admin") = SecurityContext(
        principalId = "admin-1",
        principalType = "USER",
        issuer = "https://idp.example",
        tenantId = tenant,
        identityId = null,
        permissions = setOf(permission),
        authenticatedAt = Instant.now(),
        correlationId = UUID.randomUUID().toString(),
    )

    private fun names(given: String, family: String) =
        mapOf("x_given_name" to TypedValue.Text(given), "x_family_name" to TypedValue.Text(family))

    private fun ada(tenant: String): ObjectWriteResult =
        app.commands.create(context(tenant), ObjectCreation("anlage-1", "identity", names("Ada", "Lovelace")))

    private fun email(value: String) = mapOf("x_email" to TypedValue.Text(value))

    private fun <T> query(sql: String, vararg args: Any, read: (ResultSet) -> T): List<T> = connections().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            args.forEachIndexed { index, arg -> statement.setObject(index + 1, arg) }
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    private fun count(table: String, tenant: String): Int =
        query("SELECT count(*) FROM $table WHERE tenant_id = ?", tenant) { it.getInt(1) }.single()

    /** Liest die Kette eines Mandanten und prüft Wurzel, Verknüpfung und jeden Hash (SPEC-249). */
    private fun chain(tenant: String): List<AuditEventDraft> {
        val rows = query(
            "SELECT audit_id, actor_issuer, actor_principal_id, action, object_kind, object_type_id, object_id, " +
                "object_version, occurred_at, correlation_id, outcome, reason_code, previous_hash, event_hash, drift " +
                "FROM blf_audit WHERE tenant_id = ? ORDER BY sequence",
            tenant,
        ) {
            val version = it.getLong(8).takeUnless { _ -> it.wasNull() }
            val draft = AuditEventDraft(
                TenantId(tenant),
                it.getObject(1, UUID::class.java),
                Actor(it.getString(2), it.getString(3)),
                it.getString(4),
                ObjectRef(it.getString(5), it.getString(6), it.getString(7), version),
                Instant.parse(it.getString(9)),
                it.getString(10),
                it.getString(11),
                it.getString(12),
                drift = AuditJson.readDrift(it.getString(15)),
            )
            Triple(draft, it.getString(13), it.getString(14))
        }
        rows.forEachIndexed { index, (draft, previous, hash) ->
            assertEquals(if (index == 0) Sha256.hex(tenant) else rows[index - 1].third, previous)
            assertEquals(ChainedAuditWriter.eventHash(draft, previous), hash)
        }
        return rows.map { it.first }
    }

    /** @spec SPEC-382 Nr. 2 c) Leseabweisung bei inaktiver Identität */
    @Test
    fun `Objektlesen mit inaktiver Identitaet wird im Log und ohne Audit abgewiesen`() {
        val tenant = tenant()
        val created = ada(tenant)
        val before = count("blf_audit", tenant)
        val read = context(tenant)
        val policy = GrantPolicy(Basiskomposition.GRANTS)
        val authorization = DefaultAuthorizationStep(app.tenants, policy, { _, _, _ ->
            throw AssertionError("Abweisung entsteht vor der Lesesicht")
        }) { Instant.EPOCH }
        val identity = CallerIdentity("inactive", IdentityKind.PERSON, false)
        val queries = ObjectComponent(
            app.unitOfWork, PostgresObjectStore(), { _, _, _ -> error("Lesen schreibt kein Ereignis") },
            object : AuthorizationStep by authorization {
                override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) =
                    authorization.resolve(tx, context, lock).copy(identity = identity)
            },
            ChainedAuditWriter(PostgresAuditLog()) { Instant.EPOCH }, { Basiskomposition.IDENTITY }, emptyList(),
            { Instant.EPOCH }, ledger = DefaultCommandLedger(PostgresCommandStore(), { Instant.EPOCH }),
            counters = PostgresCounterStore(),
        )
        val logger = Logger.getLogger("open-iam.authorization")
        val records = mutableListOf<LogRecord>()
        val handler = object : Handler() {
            override fun publish(record: LogRecord) { records += record }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(handler)
        try {
            val failure = assertThrows<BlfException> { queries.get(read, "identity", created.objectId) }
            assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
        } finally {
            logger.removeHandler(handler)
        }
        val log = records.single { it.message.contains("\"correlation_id\":\"${read.correlationId}\"") }.message
        assertTrue(log.contains("\"action\":\"object.read\""))
        assertTrue(log.contains("\"code\":\"ACCESS_DENIED\""))
        assertEquals(before, count("blf_audit", tenant))
    }

    /** @spec SPEC-443 Nr. 3 und Nr. 4 Inhalt und erneute Berechtigung */
    @Test
    fun `Principal wiederholt Anlage und Änderung nach Inhaltsvergleich und erneuter Erlaubnis`() {
        val tenant = tenant()
        val writer = context(tenant)
        val create = ObjectCreation("create-replay", "identity", names("Ada", "Lovelace"))
        val created = app.commands.create(writer, create)
        assertEquals(created, app.commands.create(context(tenant), create))
        val update = ObjectUpdate("update-replay", "identity", created.objectId, 1, email("ada@example.org"))
        val changed = app.commands.update(writer, update)
        assertEquals(changed, app.commands.update(context(tenant), update))
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
            app.commands.update(context(tenant, "keine"), update)
        }.code)
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
            app.commands.update(writer, update.copy(expectedVersion = 2))
        }.code)
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
            app.commands.create(writer, create.copy(properties = names("Andere", "Person")))
        }.code)
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
            app.commands.update(writer, update.copy(properties = mapOf("x_email" to null)))
        }.code)
        assertEquals(1, count("obj_identity", tenant))
        assertEquals(2, count("blf_outbox", tenant))
        assertEquals(2, count("blf_audit", tenant))
        assertEquals(2, count("blf_command", tenant))
    }

    /** @spec SPEC-443 Nr. 7 Zeitgrenze der Aufbewahrung */
    @Test
    fun `gebundene Command-Aufbewahrung gilt einschließlich ihrer Zeitgrenze`() {
        val tenant = tenant()
        var now = Instant.parse("2026-12-01T10:00:00Z")
        val request = ObjectCreation("retention", "identity", names("Ada", "Lovelace"))
        Basiskomposition(connections, clock = Clock { now }, commandRetentionDays = 2,
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { configured ->
            val first = configured.commands.create(context(tenant), request)
            now = now.plus(Duration.ofDays(2))
            assertEquals(first, configured.commands.create(context(tenant), request))
            now = now.plusNanos(1)
            val fresh = configured.commands.create(context(tenant), request)
            assertNotEquals(first.objectId, fresh.objectId)
        }
        assertEquals(2, count("obj_identity", tenant))
        assertEquals(1, count("blf_command", tenant))
    }

    /** @spec SPEC-443 Nr. 5 Abweisung vor der Aufzeichnung */
    @Test
    fun `abgewiesener Erstaufruf verbraucht seine Command-ID nicht`() {
        val tenant = tenant()
        val first = ObjectCreation("retry-after-denial", "identity", names("Ada", "Lovelace"))
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
            app.commands.create(context(tenant, "keine"), first)
        }.code)
        assertEquals(0, count("blf_command", tenant))
        val changed = first.copy(properties = names("Alicia", "Boole"))
        val accepted = app.commands.create(context(tenant), changed)
        assertEquals(changed.properties, app.queries.get(context(tenant), "identity", accepted.objectId).properties)
        assertEquals(1, count("blf_command", tenant))
    }

    /**
     * @spec SPEC-249 Verkettung und Hash beim Schreiben
     * @spec LH-FA-02 Happy Der PostgreSQL-Objektport liest Version 5 und speichert die erlaubte Änderung als Version 6.
     */
    @Test
    fun `Identitaet anlegen und aendern bis zur Datenbank`() {
        val tenant = tenant()
        val created = ada(tenant)
        val changed = app.commands.update(
            context(tenant),
            ObjectUpdate("aenderung-1", "identity", created.objectId, 1, email("ada@example.org")),
        )
        assertEquals(1L, created.version)
        assertEquals(2L, changed.version)
        for (version in 2L..4L) {
            val next = app.commands.update(
                context(tenant),
                ObjectUpdate("aenderung-$version", "identity", created.objectId, version, email("ada-$version@example.org")),
            )
            assertEquals(version + 1, next.version)
        }

        val previous = app.queries.get(context(tenant), "identity", created.objectId)
        assertEquals(5L, previous.version)
        assertEquals(names("Ada", "Lovelace") + email("ada-4@example.org"), previous.properties)

        val updated = app.commands.update(
            context(tenant),
            ObjectUpdate("aenderung-5", "identity", created.objectId, 5, email("ada-neu@example.org")),
        )
        assertEquals(created.objectId, updated.objectId)
        assertEquals(6L, updated.version)
        val stored = app.queries.get(context(tenant), "identity", created.objectId)
        assertEquals(6L, stored.version)
        assertEquals(names("Ada", "Lovelace") + email("ada-neu@example.org"), stored.properties)
        assertEquals(
            (1L..6L).toList(),
            query("SELECT version FROM obj_identity_history WHERE tenant_id = ? ORDER BY version", tenant) { it.getLong(1) },
        )

        val outbox = query("SELECT event_id, type, body, message_digest FROM blf_outbox WHERE tenant_id = ?", tenant) {
            val type = it.getString("type")
            val expected = independentBrokerDigest(type, tenant, it.getString("event_id"), it.getBytes("body"))
            Triple(type, expected, it.getString("message_digest"))
        }
        assertEquals(6, outbox.size)
        outbox.forEach { (type, expected, digest) ->
            assertEquals("ObjectChanged.v2", type)
            assertEquals(expected, digest)
        }

        val chain = chain(tenant)
        assertEquals(listOf("OBJECT_CREATE") + List(5) { "OBJECT_UPDATE" }, chain.map { it.action })
        assertEquals(List(6) { "EXECUTED" }, chain.map { it.outcome })

        val lifecycle = query(
            "SELECT identity_id, kind, state, ever_active, version FROM iam_identity_lifecycle WHERE tenant_id = ?",
            tenant,
        ) { listOf(it.getString(1), it.getString(2), it.getString(3), it.getBoolean(4), it.getLong(5)) }
        assertEquals(listOf(listOf(created.objectId.toString(), "PERSON", "ACTIVE", true, 1L)), lifecycle)
    }

    /** @spec SPEC-441 Nr. 2 a) und c) Rollback nach Fehler des Mutationsteilnehmers */
    @Test
    fun `ein Fehler nach dem Schreiben hinterlaesst nichts, eine Abweisung ebenso`() {
        val tenant = tenant()
        val failing = MutationParticipant { _: Transaction, _: TenantId, _: List<ObjectChange> ->
            error("Ausfall nach dem Schreiben")
        }
        Basiskomposition(connections, furtherParticipants = listOf(failing),
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { broken ->
            assertThrows<IllegalStateException> {
                broken.commands.create(context(tenant), ObjectCreation("anlage-1", "identity", names("A", "B")))
            }
        }
        val denied = assertThrows<BlfException> {
            app.commands.create(context(tenant, "keine"), ObjectCreation("anlage-2", "identity", names("A", "B")))
        }
        assertEquals(ErrorCode.ACCESS_DENIED, denied.code)
        tables.forEach { assertEquals(0, count(it, tenant), it) }
        assertEquals(0, count("blf_audit_head", tenant))
    }

    /** @spec SPEC-300 Nr. 6 Fremdes Objekt wirkt wie unbekannt */
    @Test
    fun `ein zweiter Mandant kann die Identitaet weder lesen noch aendern`() {
        val owner = tenant()
        val other = tenant()
        val created = ada(owner)
        val read = assertThrows<BlfException> { app.queries.get(context(other), "identity", created.objectId) }
        val change = assertThrows<BlfException> {
            app.commands.update(
                context(other),
                ObjectUpdate("aenderung-1", "identity", created.objectId, 1, names("Eve", "Mallory")),
            )
        }
        assertEquals(ErrorCode.OBJECT_NOT_FOUND, read.code)
        assertEquals(ErrorCode.OBJECT_NOT_FOUND, change.code)
        assertEquals(
            listOf("Ada" to 1L),
            query("SELECT x_given_name, version FROM obj_identity WHERE id = ?", created.objectId) {
                it.getString(1) to it.getLong(2)
            },
        )
        (tables - "blf_audit").forEach { assertEquals(0, count(it, other), it) }
        val rejected = chain(other).single()
        assertEquals(
            listOf("OBJECT_UPDATE", "REJECTED", "OBJECT_NOT_FOUND", created.objectId.toString()),
            listOf(rejected.action, rejected.outcome, rejected.reasonCode, rejected.objectRef.id),
        )
        assertEquals(1, chain(owner).size)
    }

    /**
     * @spec SPEC-440 Nr. 5 h) Schemaverletzung bei Anlage
     * @spec SPEC-249 Verkettung und Hash der Abweisung
     */
    @Test
    fun `eine unbekannte Attributkennung weist die Anlage ab und erfasst die Abweisung`() {
        val tenant = tenant()
        val error = assertThrows<BlfException> {
            app.commands.create(
                context(tenant),
                ObjectCreation("anlage-1", "identity", names("A", "B") + mapOf("kind" to TypedValue.Text("SERVICE"))),
            )
        }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, error.code)
        (tables - "blf_audit").forEach { assertEquals(0, count(it, tenant), it) }
        val rejected = chain(tenant).single()
        assertEquals(listOf("OBJECT_CREATE", "REJECTED", "SCHEMA_VALIDATION_FAILED"), listOf(rejected.action, rejected.outcome, rejected.reasonCode))
    }

    /** @spec SPEC-302 Abweisung eines gesperrten oder unbekannten Mandanten */
    @Test
    fun `gesperrter und unbekannter Mandant werden vor jedem Schreiben abgewiesen`() {
        val suspended = tenant(TenantState.SUSPENDED)
        val codes = listOf(suspended, "t-unbekannt").map { tenant -> assertThrows<BlfException> { ada(tenant) }.code }
        assertEquals(listOf(ErrorCode.TENANT_SUSPENDED, ErrorCode.TENANT_UNKNOWN), codes)
        tables.forEach { assertEquals(0, count(it, suspended), it) }
    }

    /** @spec SPEC-440 Nr. 3 und Nr. 5 g) Versionskonflikt am Objektport */
    @Test
    fun `zwei gleichzeitige Aenderungen derselben Version - eine gelingt, die andere ist OBJECT_VERSION_CONFLICT`() {
        val tenant = tenant()
        val created = ada(tenant)
        val barrier = CyclicBarrier(2)
        val pool = Executors.newFixedThreadPool(2)
        try {
            val outcomes = listOf("a@example.org", "b@example.org").map { value ->
                pool.submit(
                    Callable {
                        barrier.await()
                        runCatching {
                            app.commands.update(
                                context(tenant),
                                ObjectUpdate("aenderung-${value.first()}", "identity", created.objectId, 1, email(value)),
                            )
                        }
                    },
                )
            }.map { it.get() }
            assertEquals(1, outcomes.count { it.isSuccess })
            val failure = outcomes.single { it.isFailure }.exceptionOrNull()
            assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, (failure as BlfException).code)
            assertEquals(2, count("obj_identity_history", tenant))
            assertEquals(2, count("blf_audit", tenant))
        } finally {
            pool.shutdownNow()
        }
    }
}
