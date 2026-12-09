package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessInstanceFilter
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StepOutcome
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.api.Endpoint
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Ein Prozess des Regelpakets weist die Rolle zu und entzieht sie (LH-FA-04, LH-FA-38), gegen PostgreSQL: Die Anlage einer
 * Identität der Abteilung `berichte` legt im Commit eine Instanz an, der Worker des Kerns führt sie aus, und die
 * Zuweisungsschranke schreibt Zuweisung, Relation, Audit, Outbox und über `DesiredStateParticipant` den Auftrag der
 * Provisionierung in einer Transaktion. Das Ziel der Provisionierung ruft kein Fall auf. Jeder Fall arbeitet in eigenen
 * Mandanten; die Uhr verschiebt [offset].
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val freigabe = Freigabe()
    private var offset: Duration = Duration.ZERO
    private val clock = Clock { Instant.now().plus(offset) }

    /** Provider, den kein Fall aufruft: Die Fälle prüfen den Auftrag, nicht seine Bearbeitung. */
    private val unused = SecretProvider { _ -> error("nicht aufgerufen") }

    private val mandanten = Mandanten(30)
    private val endpoint = Endpoint("https", "ziel.invalid", 443)

    private fun targetId(tenant: TenantId) = "keycloak-${tenant.value}"

    private fun secretRef(tenant: TenantId) = SecretRef("referenzanwendung", targetId(tenant))

    private fun app(participant: DesiredStateParticipant? = null) = Basiskomposition(
        connections,
        clock = clock,
        secrets = unused,
        targets = mandanten.all.map {
            Basiskomposition.keycloak(it, endpoint, targetId = targetId(it))
        },
        assignmentParticipant = participant,
    )

    private val app = app()

    @AfterAll
    fun closeApp() {
        app.close()
    }

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    private fun context(tenant: TenantId) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value, identityId = null,
        permissions = setOf("iam-admin"), authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )

    /** Mandant mit der Rolle des Pakets als Datensatz und dem aktiven Stand 1.1.0. */
    private fun tenant(approvalRequired: Boolean? = false): TenantId {
        val tenant = mandanten.next()
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        val binding = Basiskomposition.keycloakOperatorBinding(tenant, endpoint, secretRef(tenant), targetId(tenant))
        app.operatorBindings.apply(tenant, listOf(binding), emptyList())
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), freigabe.eintraege)
        connections().use { c ->
            c.prepareStatement(
                "INSERT INTO obj_role (tenant_id, id, schema_version, version, name, approval_required, permissions) " +
                    "VALUES (?, ?, '', 1, 'berichte', ?, '[\"reports.read\"]')",
            ).use {
                it.setString(1, tenant.value)
                it.setObject(2, Basiskomposition.ROLLE_BERICHTE)
                it.setObject(3, approvalRequired)
                it.executeUpdate()
            }
        }
        val file = Basiskomposition.anzeigenameMitRolle()
        val stand = app.rules.submit(context(tenant), file, freigabe.nachweis(tenant, file)).stand
        app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
        return tenant
    }

    private fun create(
        tenant: TenantId, department: String, commandId: String = "anlage-1", writer: Basiskomposition = app,
    ): UUID {
        val properties = mapOf(
            "x_given_name" to TypedValue.Text("Ada"),
            "x_family_name" to TypedValue.Text("Lovelace"),
            "x_email" to TypedValue.Text("ada-${UUID.randomUUID().toString().take(8)}@example.org"),
            "x_department" to TypedValue.Text(department),
        )
        return writer.commands.create(context(tenant), ObjectCreation(commandId, "identity", properties)).objectId
    }

    private fun runDue(app: Basiskomposition, tenant: TenantId) = app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant))

    /** Führt fällige Schritte aus, bis keiner mehr fällig ist. */
    private fun drain(tenant: TenantId, app: Basiskomposition = this.app) {
        repeat(20) { if (runDue(app, tenant).processed == 0) return }
        error("Schritte enden nicht")
    }

    private fun <T> query(sql: String, vararg args: Any, read: (ResultSet) -> T): List<T> = connections().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            args.forEachIndexed { index, arg -> statement.setObject(index + 1, arg) }
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    private fun count(sql: String, tenant: TenantId, vararg args: Any): Int = query(sql, tenant.value, *args) { it.getInt(1) }.single()

    private data class Instance(val definitionId: String, val status: String, val currentStep: String, val attempts: Long, val results: String)

    private fun instances(tenant: TenantId): List<Instance> =
        query("SELECT * FROM blf_process_instance WHERE tenant_id = ? ORDER BY definition_id", tenant.value) {
            Instance(it.getString("definition_id"), it.getString("status"), it.getString("current_step"), it.getLong("step_attempts"), it.getString("results"))
        }

    private data class Assignment(val state: String, val endReason: String?, val originKind: String, val packageId: String?, val decisionId: String?, val liveKey: String?)

    private fun assignments(tenant: TenantId): List<Assignment> =
        query("SELECT * FROM iam_role_assignment WHERE tenant_id = ?", tenant.value) {
            Assignment(
                it.getString("state"), it.getString("end_reason"), it.getString("origin_kind"), it.getString("origin_package_id"),
                it.getString("origin_decision_id"), it.getString("live_key"),
            )
        }

    private fun relations(tenant: TenantId) = count("SELECT count(*) FROM rel_role_assignment WHERE tenant_id = ?", tenant)

    private fun events(tenant: TenantId) =
        count("SELECT count(*) FROM blf_outbox WHERE tenant_id = ? AND type = 'RoleAssignmentChanged.v1'", tenant)

    private fun audits(tenant: TenantId, outcome: String) = count(
        "SELECT count(*) FROM blf_audit WHERE tenant_id = ? AND action = 'ROLE_ASSIGNMENT_CHANGE' AND outcome = ? " +
            "AND rule_package_id = 'anzeigename' AND rule_package_version = '1.1.0'",
        tenant, outcome,
    )

    /** `transition` der Ereignisse `ROLE_ASSIGNMENT_CHANGE` in der Reihenfolge der Kette. */
    private fun auditTransitions(tenant: TenantId) = query(
        "SELECT governance FROM blf_audit WHERE tenant_id = ? AND action = 'ROLE_ASSIGNMENT_CHANGE' ORDER BY sequence",
        tenant.value,
    ) { AuditJson.readGovernance(it.getString(1))?.transition }

    /** Der Inhalt der Ereignisse `RoleAssignmentChanged.v1` in der Reihenfolge der Ausgangsablage. */
    private fun eventBodies(tenant: TenantId) = query(
        "SELECT body FROM blf_outbox WHERE tenant_id = ? AND type = 'RoleAssignmentChanged.v1' ORDER BY occurred_at, event_id",
        tenant.value,
    ) { JsonReader.read(String(it.getBytes(1), Charsets.UTF_8)) as Map<*, *> }

    private fun orders(tenant: TenantId) = count("SELECT count(*) FROM iam_provisioning_order WHERE tenant_id = ?", tenant)

    private fun processCommands(tenant: TenantId) = count(
        "SELECT count(*) FROM blf_command WHERE tenant_id = ? AND operation = 'ProcessCommands.execute'", tenant,
    )

    @Test
    fun `Anlage einer zutreffenden Identitaet - der Worker weist die Rolle mit Herkunft RULE zu`() {
        val tenant = tenant()
        create(tenant, "berichte")
        assertEquals(listOf(Instance("rolle_bei_anlage", "RUNNING", "check", 0, "[]")), instances(tenant), "Instanz im Commit der Anlage")
        assertEquals(listOf("uuid", "uuid", "uuid", "timestamp with time zone", "timestamp with time zone", "jsonb"),
            query("SELECT pg_typeof(instance_id)::text, pg_typeof(trigger_event_id)::text, pg_typeof(subject_id)::text, " +
                "pg_typeof(trigger_occurred_at)::text, pg_typeof(next_run_at)::text, pg_typeof(results)::text " +
                "FROM blf_process_instance WHERE tenant_id = ?", tenant.value) { row ->
                (1..6).map(row::getString)
            }.single())
        assertEquals(listOf("blf_process_instance_due"),
            query("SELECT indexname FROM pg_indexes WHERE tablename = ? AND indexname = ?",
                "blf_process_instance", "blf_process_instance_due") { it.getString(1) })

        app.processWorker().start().use {
            val deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos()
            while (instances(tenant).single().status != "COMPLETED") {
                check(System.nanoTime() < deadline) { "Instanz nicht abgeschlossen: ${instances(tenant)}; ${it.lastFailure.get()}" }
                Thread.sleep(20)
            }
        }

        val assignment = assignments(tenant).single()
        assertEquals(listOf("ACTIVE", "RULE", "anzeigename"), listOf(assignment.state, assignment.originKind, assignment.packageId))
        assertEquals(true, instances(tenant).single().results.contains(assignment.decisionId!!), "decisionId der Auswertung")
        assertEquals(listOf(1, 1, 1, 1), listOf(relations(tenant), events(tenant), audits(tenant, "EXECUTED"), orders(tenant)))
        assertEquals(0, processCommands(tenant), "Befehlsaufzeichnungen entfallen im Abschluss-Commit")
    }

    @Test
    fun `ein scheiternder Teilnehmer hinterlaesst weder Zuweisung noch Relation, Audit, Outbox oder Auftrag`() {
        val failing = app(DesiredStateParticipant { _, _, _, _, _ -> error("Teilnehmer scheitert") })
        val tenant = tenant()
        create(tenant, "berichte")
        drain(tenant, failing)
        failing.close()

        assertEquals(listOf<Assignment>(), assignments(tenant))
        assertEquals(listOf(0, 0, 0, 0), listOf(relations(tenant), events(tenant), audits(tenant, "EXECUTED"), orders(tenant)))
        val instance = instances(tenant).single()
        assertEquals(listOf("RUNNING", "assign", 1L), listOf(instance.status, instance.currentStep, instance.attempts))
        assertEquals(0, processCommands(tenant))
    }

    @Test
    fun `trifft die Regel nach einer Aenderung nicht mehr zu, endet die Zuweisung mit REVOKED`() {
        val tenant = tenant()
        val identity = create(tenant, "berichte")
        drain(tenant)
        assertEquals("ACTIVE", assignments(tenant).single().state)

        app.commands.update(context(tenant), ObjectUpdate("aenderung-1", "identity", identity, 1, mapOf("x_department" to TypedValue.Text("vertrieb"))))
        drain(tenant)

        val ended = assignments(tenant).single()
        assertEquals(listOf("ENDED", "REVOKED"), listOf(ended.state, ended.endReason))
        assertNull(ended.liveKey)
        assertEquals(listOf(0, 2, 2), listOf(relations(tenant), events(tenant), orders(tenant)))
        assertEquals(listOf("COMPLETED", "COMPLETED"), instances(tenant).map { it.status })
        assertEquals(
            listOf("CREATE", "END"),
            auditTransitions(tenant),
            "Zuweisung und Entzug unterscheiden sich in transition",
        )
        val validFrom = query("SELECT valid_from FROM iam_role_assignment WHERE tenant_id = ?", tenant.value) { it.getString(1) }.single()
        assertEquals(
            listOf(AuditJson.timestamp(Instant.parse(validFrom)), AuditJson.timestamp(Instant.parse(validFrom))),
            eventBodies(tenant).map { (it["payload"] as Map<*, *>)["validFrom"] },
            "validFrom beider Ereignisse ist der Beginn der Zuweisung in der Form nach SPEC-268",
        )
    }

    @Test
    fun `gescheiterter Prozess-CAS rollt Entzug und überholten Auftrag vor dem Audit zurück`() {
        val tenant = tenant()
        val identity = create(tenant, "berichte")
        drain(tenant)
        app.commands.update(context(tenant), ObjectUpdate(
            "cas-end", "identity", identity, 1, mapOf("x_department" to TypedValue.Text("vertrieb")),
        ))
        assertEquals(1, runDue(app, tenant).processed)
        val claim = app.processes.claim(tenant).single()
        assertEquals("revoke", claim.currentStep)
        val before = count("SELECT count(*) FROM blf_audit WHERE tenant_id = ?", tenant)
        connections().use { c ->
            c.createStatement().use { statement -> statement.execute("""
                CREATE FUNCTION pruefe_audit_zeitpunkt() RETURNS trigger LANGUAGE plpgsql AS ${'$'}${'$'}
                BEGIN
                    IF NOT EXISTS (SELECT 1 FROM iam_provisioning_order
                                   WHERE tenant_id = OLD.tenant_id AND state = 'DISCARDED') THEN
                        RAISE EXCEPTION 'Auftrag wurde vor dem Prozess-CAS nicht überholt';
                    END IF;
                    IF (SELECT count(*) FROM blf_audit WHERE tenant_id = OLD.tenant_id) <> TG_ARGV[0]::bigint THEN
                        RAISE EXCEPTION 'Audit wurde vor dem Prozess-CAS geschrieben';
                    END IF;
                    RETURN NULL;
                END;
                ${'$'}${'$'};
                CREATE TRIGGER pruefe_audit_zeitpunkt BEFORE UPDATE ON blf_process_instance FOR EACH ROW
                    WHEN (OLD.tenant_id = '${tenant.value}' AND OLD.current_step = 'revoke' AND NEW.status = 'COMPLETED')
                    EXECUTE FUNCTION pruefe_audit_zeitpunkt('$before');
            """.trimIndent()) }
        }
        try {
            assertEquals(StepOutcome.DISCARDED, app.processes.step(claim))
        } finally {
            connections().use { c -> c.createStatement().use {
                it.execute("DROP TRIGGER pruefe_audit_zeitpunkt ON blf_process_instance; DROP FUNCTION pruefe_audit_zeitpunkt()")
            } }
        }
        assertEquals("ACTIVE", assignments(tenant).single().state)
        assertEquals(1, orders(tenant))
        assertEquals(0, processCommands(tenant))
        assertEquals(before, count("SELECT count(*) FROM blf_audit WHERE tenant_id = ?", tenant))

        assertEquals(StepOutcome.STEPPED, app.processes.step(claim))
        assertEquals("ENDED", assignments(tenant).single().state)
        assertEquals(2, orders(tenant))
        assertEquals(0, processCommands(tenant))
        assertEquals(before + 2, count("SELECT count(*) FROM blf_audit WHERE tenant_id = ?", tenant))
    }

    @Test
    fun `die Nachricht von RoleAssignmentChanged v1 ist der DomainEvent in Huellform, Zuweisung und Entzug`() {
        val tenant = tenant()
        val identity = create(tenant, "berichte")
        drain(tenant)
        app.commands.update(context(tenant), ObjectUpdate("aenderung-1", "identity", identity, 1, mapOf("x_department" to TypedValue.Text("vertrieb"))))
        drain(tenant)

        val assignment = query("SELECT assignment_id, valid_from FROM iam_role_assignment WHERE tenant_id = ?", tenant.value) { it.getString(1) to it.getString(2) }.single()
        // Die correlationId der Ereignisse ist die der Instanz, die den Befehl ausführt (SPEC-465 Nr. 1).
        val (aenderung, anlage) = query("SELECT correlation_id FROM blf_process_instance WHERE tenant_id = ? ORDER BY definition_id", tenant.value) { it.getString(1) }
        val rows = query(
            "SELECT event_id, occurred_at, message_key, body FROM blf_outbox WHERE tenant_id = ? AND type = 'RoleAssignmentChanged.v1' ORDER BY occurred_at, event_id",
            tenant.value,
        ) { listOf(it.getString(1), AuditJson.timestamp(it.getTimestamp(2).toInstant()), it.getString(3), String(it.getBytes(4), Charsets.UTF_8)) }
        fun expected(row: List<String>, version: Int, state: String, correlationId: String) = CanonicalJson.write(
            mapOf(
                "tenantId" to tenant.value, "eventId" to row[0], "type" to "RoleAssignmentChanged.v1", "aggregateId" to assignment.first,
                "aggregateVersion" to version, "occurredAt" to row[1], "correlationId" to correlationId,
                "payload" to mapOf(
                    "assignmentId" to assignment.first, "identityId" to identity.toString(), "roleId" to Basiskomposition.ROLLE_BERICHTE.toString(),
                    "state" to state, "validFrom" to AuditJson.timestamp(Instant.parse(assignment.second)),
                ),
            ),
        )

        assertEquals(2, rows.size)
        assertEquals(listOf(identity.toString(), identity.toString()), rows.map { it[2] }, "Nachrichtenschlüssel ist die Identität")
        assertEquals(
            listOf(expected(rows[0], 1, "ACTIVE", anlage), expected(rows[1], 2, "ENDED", aenderung)),
            rows.map { it[3] },
        )
    }

    @Test
    fun `eine Rollenzuweisung startet die wirksame Definition an der Identitaet`() {
        val tenant = tenant()
        val observer = """
            {"id": "observe_assignment", "trigger": {"eventType": "RoleAssignmentChanged.v1"},
             "steps": [{"stepId": "observe", "type": "EVALUATE_RULE", "ruleId": "observe"}]}
        """.trimIndent()
        fun activate(version: String, definition: String) = """
            {"formatVersion": "1", "packageId": "observer", "version": "$version", "schemaRefs": ["identity"],
             "rules": [{"ruleId": "observe", "typeId": "identity",
               "when": {"op": "literal", "type": "BOOLEAN", "value": true},
               "effect": {"kind": "DECIDE", "decision": "SEEN", "explanation": "observed"}}],
             "processes": [$definition]}
        """.trimIndent().toByteArray().let { file ->
            val stand = app.rules.submit(context(tenant), file, freigabe.nachweis(tenant, file)).stand
            app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            stand
        }
        val active = activate("1", observer)
        val identityId = create(tenant, "berichte")
        drain(tenant)

        val outbox = PostgresOutboxStore()
        val stored = app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            outbox.unsent(tx, tenant, after = null, limit = 100).single { it.type == "RoleAssignmentChanged.v1" }
        }
        assertNotEquals(identityId, stored.aggregateId)
        assertEquals(identityId.toString(), stored.key)
        fun observations() = query(
            "SELECT package_id, definition_version, package_digest, subject_id, trigger_event_id, status FROM " +
                "blf_process_instance WHERE tenant_id = ? AND definition_id = 'observe_assignment'",
            tenant.value,
        ) { row -> (1..6).map(row::getString) }
        val expected = listOf(
            listOf(active.packageId, active.version, active.digest, identityId.toString(), stored.eventId.toString(), "COMPLETED"),
        )
        assertEquals(expected, observations())

        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> app.processes.start(tx, tenant, stored) }
        assertEquals(expected, observations())

        activate("2", definition = "")
        create(tenant, "berichte", commandId = "anlage-2")
        drain(tenant)
        assertEquals(2, events(tenant))
        assertEquals(expected, observations())
    }

    @Test
    fun `ein doppelt zugestelltes Ereignis legt keine zweite Instanz an`() {
        val tenant = tenant()
        val identity = create(tenant, "berichte")
        val (row, body) = query(
            "SELECT event_id, occurred_at, body FROM blf_outbox WHERE tenant_id = ? AND aggregate_id = ? AND type = 'ObjectChanged.v2'",
            tenant.value, identity,
        ) { Triple(it.getObject(1, UUID::class.java), it.getTimestamp(2).toInstant(), it.getBytes(3)) }
            .single().let { (eventId, occurredAt, body) -> (eventId to occurredAt) to body }
        val again = OutboxEntry(
            row.first, identity, row.second, "ObjectChanged.v2", identity.toString(), emptyMap(), null, body,
            Sha256.hex(body), CAUSES,
        )

        repeat(2) { app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> app.processes.start(tx, tenant, again) } }

        assertEquals(1, instances(tenant).size)
    }

    @Test
    fun `ein wiederholter Schritt wirkt nicht erneut`() {
        val tenant = tenant()
        val identity = create(tenant, "berichte")
        drain(tenant)
        val context = ProcessCommandContext(
            tenant, ProcessRef("anzeigename", "rolle_bei_anlage", "1.1.0"), UUID.randomUUID(), "assign", "wiederholung", null, CAUSES,
            UUID.randomUUID().toString(),
        )
        val fields = mapOf("identityId" to TypedValue.Text(identity.toString()), "roleId" to TypedValue.Text(Basiskomposition.ROLLE_BERICHTE.toString()))

        val again = app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> app.access.assign.execute(tx, context, fields) }
        app.commands.update(context(tenant), ObjectUpdate("aenderung-1", "identity", identity, 1, mapOf("x_given_name" to TypedValue.Text("Ada A."))))
        drain(tenant)

        assertEquals(CommandResult.Outcome.NO_EFFECT, again.outcome)
        assertEquals(1, assignments(tenant).size)
        assertEquals(listOf(1, 1, 1, 1), listOf(relations(tenant), events(tenant), audits(tenant, "EXECUTED"), orders(tenant)))
        assertEquals(listOf("COMPLETED", "COMPLETED"), instances(tenant).map { it.status })
    }

    @Test
    fun `nach einem Abbruch setzt die Instanz am offenen Schritt fort`() {
        val tenant = tenant()
        create(tenant, "berichte")
        assertEquals(1, runDue(app, tenant).processed)
        val evaluated = instances(tenant).single()
        assertEquals("assign", evaluated.currentStep)

        assertEquals(1, app.processes.claim(tenant).size, "Übernahme ohne Schritt: Abbruch")
        assertEquals(0, runDue(app, tenant).processed, "die Lease gilt noch")
        offset = offset.plusSeconds(301)
        drain(tenant)

        val done = instances(tenant).single()
        assertEquals(listOf("COMPLETED", evaluated.results), listOf(done.status, done.results), "ohne erneute Auswertung")
        assertEquals(true, done.results.contains(assignments(tenant).single().decisionId!!))
    }

    @Test
    fun `eine Rolle mit Genehmigungskennzeichen weist die Schranke ab, die Instanz endet nach ihren Versuchen in FAILED`() {
        val tenant = tenant(approvalRequired = true)
        val identity = create(tenant, "berichte")
        repeat(1 + 8) {
            assertEquals("RUNNING", instances(tenant).single().status)
            runDue(app, tenant)
            offset = offset.plusSeconds(301)
        }

        val failed = instances(tenant).single()
        assertEquals(listOf("FAILED", "assign", 8L), listOf(failed.status, failed.currentStep, failed.attempts))
        assertEquals(listOf<Assignment>(), assignments(tenant))
        assertEquals(listOf(0, 0, 0), listOf(relations(tenant), events(tenant), orders(tenant)))
        assertEquals(8, count(
            "SELECT count(*) FROM blf_audit WHERE tenant_id = ? AND action = 'ROLE_ASSIGNMENT_CHANGE' AND outcome = 'REJECTED' " +
                "AND reason_code = 'ROLE_APPROVAL_REQUIRED'",
            tenant,
        ))
        val rejected = query(
            "SELECT DISTINCT object_kind, object_type_id, object_id, governance FROM blf_audit WHERE tenant_id = ? AND outcome = 'REJECTED'",
            tenant.value,
        ) { listOf(it.getString(1), it.getString(2), it.getString(3), AuditJson.readGovernance(it.getString(4))) }
        val governance = Governance("CREATE", identityId = identity.toString(), roleId = Basiskomposition.ROLLE_BERICHTE.toString())
        assertEquals(listOf(listOf("OBJECT", "identity", identity.toString(), governance)), rejected, "begünstigte Identität und Rolle")
    }

    @Test
    fun `ohne gesetztes Genehmigungskennzeichen weist die Schranke ab`() {
        val tenant = tenant(approvalRequired = null)
        create(tenant, "berichte")
        repeat(2) { runDue(app, tenant) }

        assertEquals(listOf<Assignment>(), assignments(tenant))
        assertEquals(1, count(
            "SELECT count(*) FROM blf_audit WHERE tenant_id = ? AND outcome = 'REJECTED' AND reason_code = 'ROLE_APPROVAL_REQUIRED'",
            tenant,
        ))
    }

    @Test
    fun `END_ASSIGNMENT beendet allein eine Zuweisung RULE desselben Pakets`() {
        // REQUEST mit dem Paket: eine durch eine Anfrage verlängerte Zuweisung aus einem Prozess (SPEC-401 Nr. 1 b)).
        listOf("DIRECT" to null, "REQUEST" to "anzeigename", "RULE" to "zugang").forEach { (kind, packageId) ->
            val tenant = tenant()
            val identity = create(tenant, "vertrieb")
            drain(tenant)
            val assignmentId = UUID.randomUUID()
            connections().use { c ->
                c.prepareStatement(
                    "INSERT INTO iam_role_assignment (tenant_id, assignment_id, identity_id, role_id, valid_from, state, origin_kind, " +
                        "origin_package_id, origin_causes, live_key, version) VALUES (?, ?, ?, ?, '2026-12-01T00:00:00Z', 'ACTIVE', ?, ?, '[]', ?, 1)",
                ).use {
                    listOf(tenant.value, assignmentId.toString(), identity.toString(), Basiskomposition.ROLLE_BERICHTE.toString(), kind, packageId,
                        "$identity|${Basiskomposition.ROLLE_BERICHTE}").forEachIndexed { index, value -> it.setObject(index + 1, value) }
                    it.executeUpdate()
                }
                c.prepareStatement("INSERT INTO rel_role_assignment (tenant_id, relation_id, source_id, target_id, version) VALUES (?, ?, ?, ?, 1)").use {
                    it.setString(1, tenant.value)
                    it.setObject(2, assignmentId)
                    it.setObject(3, Basiskomposition.ROLLE_BERICHTE)
                    it.setObject(4, identity)
                    it.executeUpdate()
                }
            }

            app.commands.update(context(tenant), ObjectUpdate("aenderung-1", "identity", identity, 1, mapOf("x_given_name" to TypedValue.Text("Ada A."))))
            drain(tenant)

            assertEquals(listOf("COMPLETED", "COMPLETED"), instances(tenant).map { it.status }, kind)
            assertEquals(listOf("ACTIVE"), assignments(tenant).map { it.state }, "$kind $packageId bleibt")
            assertEquals(listOf(1, 0), listOf(relations(tenant), events(tenant)), kind)
        }
    }

    @Test
    fun `bricht der letzte Versuch ab, endet die Instanz bei der naechsten Uebernahme in FAILED`() {
        val tenant = tenant(approvalRequired = true)
        create(tenant, "berichte")
        repeat(1 + 7) {
            runDue(app, tenant)
            offset = offset.plusSeconds(301)
        }
        assertEquals(1, app.processes.claim(tenant).size, "achter Versuch ohne Schritt: Abbruch")
        offset = offset.plusSeconds(301)

        assertEquals(0, runDue(app, tenant).processed)
        assertEquals(listOf("FAILED", 8L), instances(tenant).single().let { listOf(it.status, it.attempts) })
        assertEquals(7, count("SELECT count(*) FROM blf_audit WHERE tenant_id = ? AND outcome = 'REJECTED'", tenant))
    }

    @Test
    fun `der Aufruf fuer einen Mandanten fuehrt keine Instanz eines anderen aus`() {
        val first = tenant()
        val second = tenant()
        create(first, "berichte")

        assertEquals(0, runDue(app, second).processed)
        assertEquals(listOf("RUNNING" to "check"), instances(first).map { it.status to it.currentStep })
        assertEquals(listOf<Instance>(), instances(second))
        drain(first)
        assertEquals(1, assignments(first).size)
        assertEquals(listOf<Assignment>(), assignments(second))
    }

    @Test
    fun `der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter`() {
        val tenant = tenant()
        val foreign = tenant()
        val firstSubject = create(tenant, "berichte")
        val secondSubject = create(tenant, "einkauf", "anlage-2")
        val foreignSubject = create(foreign, "berichte")
        val grants = Basiskomposition.GRANTS + Grant("process-auditor", "process.read", null)
        Basiskomposition(connections, grants = grants, clock = clock).use { reads ->
            val withSubject = context(tenant).copy(permissions = setOf("process-auditor", "iam-admin"))
            val onlyProcess = withSubject.copy(permissions = setOf("process-auditor"))
            val filter = ProcessInstanceFilter(status = ProcessStatus.RUNNING)
            val read = reads.processQueries
            val before = count("SELECT count(*) FROM blf_audit WHERE tenant_id = ?", tenant)
            val first = read.list(withSubject, filter, limit = 1)
            val cursor = requireNotNull(first.nextCursor)
            val second = read.list(withSubject, filter, cursor = cursor, limit = 1)
            val ids = listOf(first.items.single(), second.items.single())
            assertEquals(setOf(firstSubject, secondSubject), ids.mapNotNull { it.subjectId }.toSet())
            assertEquals(ids.map { it.instanceId.toString() }.sorted(), ids.map { it.instanceId.toString() })
            assertNull(second.nextCursor)
            assertNull(read.get(onlyProcess, ids.first().instanceId).subjectId)
            val foreignInstance = query(
                "SELECT instance_id FROM blf_process_instance WHERE tenant_id = ? AND subject_id = ?",
                foreign.value, foreignSubject,
            ) { it.getObject(1, UUID::class.java) }.single()
            for (id in listOf(foreignInstance, UUID.randomUUID())) {
                assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { read.get(withSubject, id) }.code)
            }
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
                read.list(context(tenant), filter, limit = 0)
            }.code)
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
                read.list(withSubject, filter.copy(definitionId = "other"), cursor = cursor)
            }.code)
            val filtered = filter.copy(definitionId = ids.first().definitionId, correlationId = ids.first().correlationId)
            assertEquals(listOf(ids.first()), read.list(withSubject, filtered).items)
            assertEquals(before, count("SELECT count(*) FROM blf_audit WHERE tenant_id = ?", tenant))
            assertEquals(listOf("check", "check"), instances(tenant).map { it.currentStep })
        }
    }

    @Test
    fun `Adapter sieht eine festgeschriebene Wake-Vormerkung und advance fuehrt nur seine Instanz aus`() {
        val tenant = tenant()
        val seen = mutableListOf<ProcessExecutionRef>()
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                val pending = query("SELECT execution_pending FROM blf_process_instance WHERE tenant_id = ? AND instance_id = ?",
                    execution.tenantId.value, execution.instanceId) { it.getString(1) }.single()
                assertEquals("WAKE", pending)
                seen += execution
            }

            override fun cancel(execution: ProcessExecutionRef) = error("kein Abbruch")
        }
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { external ->
            for (seq in 1..2) create(tenant, "einkauf", "extern-$seq", external)
            assertEquals(emptyList<ProcessExecutionRef>(), seen)
            assertEquals(0, external.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed)
            assertEquals(2, external.processes.runDue(BackgroundWork.PROCESS_WAKE, WorkScope.Tenant(tenant)).processed)
            assertEquals(2, seen.size)
            assertEquals(0, external.processes.runDue(BackgroundWork.PROCESS_WAKE, WorkScope.Tenant(tenant)).processed)
            val response = external.processSteps.advance(seen.first())
            assertEquals(ProcessNext.DONE, response.next)
            assertEquals(setOf("RUNNING", "COMPLETED"), instances(tenant).map { it.status }.toSet())
        }
    }

    @Test
    fun `wartende Prozessinstanz verbraucht eine fruehe Vormerkung und bereinigt abgelaufene Eintraege`() {
        val tenant = tenant()
        val packageBytes = """
            {"formatVersion":"1","packageId":"warten","version":"1","schemaRefs":["identity"],"rules":[],
             "processes":[{"id":"warten","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
              "steps":[{"stepId":"anfang","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
                        "change":"UPDATED","timeoutSeconds":"60"},
                       {"stepId":"ende","type":"WAIT_FOR_TIMER","durationSeconds":"60"}]}]}
        """.trimIndent().toByteArray()
        val stand = app.rules.submit(context(tenant), packageBytes, freigabe.nachweis(tenant, packageBytes)).stand
        app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
        val correlation = UUID.randomUUID().toString()
        val subject = UUID.randomUUID()
        val triggerTime = clock.now().minusSeconds(1)
        val early = processEvent(subject, correlation, "UPDATED", triggerTime.plusMillis(100))
        val trigger = processEvent(subject, correlation, "CREATED", triggerTime)
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            app.processes.start(tx, tenant, early)
            app.processes.start(tx, tenant, trigger)
            app.processes.start(tx, tenant, early)
        }
        val ref = query(
            "SELECT instance_id FROM blf_process_instance WHERE tenant_id = ? AND definition_id = 'warten'", tenant.value,
        ) { ProcessExecutionRef(tenant, it.getObject(1, UUID::class.java), correlation) }.single()
        assertEquals(2, count("SELECT count(*) FROM blf_expected_event WHERE tenant_id = ?", tenant))
        assertEquals(ProcessNext.CONTINUE, app.processSteps.advance(ref).next)
        assertEquals(ProcessNext.WAIT, app.processSteps.advance(ref).next)
        val consumed = query(
            "SELECT awaited FROM blf_process_instance WHERE tenant_id = ? AND instance_id = ?", tenant.value, ref.instanceId,
        ) { JsonReader.read(it.getString(1)) as List<*> }.single().single() as Map<*, *>
        assertEquals(early.eventId.toString(), consumed["eventId"])
        assertEquals("anfang", consumed["consumedBy"])
        val previous = offset
        try {
            offset += Duration.ofDays(31)
            assertEquals(ProcessNext.DONE, app.processSteps.advance(ref).next)
            assertEquals(2, app.processes.runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.Tenant(tenant)).processed)
            assertEquals(0, count("SELECT count(*) FROM blf_expected_event WHERE tenant_id = ?", tenant))
        } finally {
            offset = previous
        }
    }

    @Test
    fun `spaete Wake-Quittung waescht die juengere Cancel-Vormerkung nicht aus`() {
        val tenant = tenant()
        val records = PostgresRecordStore()
        lateinit var external: Basiskomposition
        val wakes = mutableListOf<ProcessExecutionRef>()
        val cancels = mutableListOf<ProcessExecutionRef>()
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                wakes += execution
                external.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                    val changed = records.update(tx, tenant, "blf_process_instance",
                        listOf(RecordValue.Uuid(execution.instanceId)), Record(mapOf("status" to TypedValue.Text("RUNNING"))),
                        Record(mapOf("status" to TypedValue.Text("ABORTED"))))
                    check(changed)
                    external.processes.enqueueCancellation(tx, execution)
                }
            }

            override fun cancel(execution: ProcessExecutionRef) {
                cancels += execution
            }
        }
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { configured ->
            external = configured
            create(tenant, "einkauf", "cancel-1", configured)
            val work = WorkScope.Tenant(tenant)
            assertEquals(1, configured.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
            val ref = wakes.single()
            assertEquals("CANCEL", query(
                "SELECT execution_pending FROM blf_process_instance WHERE tenant_id = ? AND instance_id = ?",
                tenant.value, ref.instanceId,
            ) { it.getString(1) }.single())
            assertEquals(ProcessNext.DONE, configured.processSteps.advance(ref).next)
            assertEquals(1, configured.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
            assertEquals(listOf(ref), cancels)
            assertEquals(0, configured.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
        }
    }

    /** Gleichzeitige Worker übernehmen eine WAKE-Generation einmal, auch solange der Adapteraufruf wartet. */
    @Test
    fun `zwei Worker rufen dieselbe Wake-Generation einmal auf`() {
        val tenant = tenant()
        val called = CountDownLatch(1)
        val release = CountDownLatch(1)
        val seen = ConcurrentLinkedQueue<ProcessExecutionRef>()
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                seen += execution
                called.countDown()
                check(release.await(10, TimeUnit.SECONDS))
            }

            override fun cancel(execution: ProcessExecutionRef) = error("kein Abbruch")
        }
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { external ->
            create(tenant, "einkauf", "parallel-wake", external)
            val work = WorkScope.Tenant(tenant)
            Executors.newSingleThreadExecutor().use { worker ->
                val first = worker.submit<Int> {
                    external.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed
                }
                try {
                    assertTrue(called.await(5, TimeUnit.SECONDS))
                    assertEquals(0, external.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
                    assertEquals(1, seen.size)
                } finally {
                    release.countDown()
                }
                assertEquals(1, first.get(5, TimeUnit.SECONDS))
            }
            assertEquals(0, external.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
        }
    }

    /** Nach Verlust des Dispatch-Workers eröffnet die persistente Lease eine erneute Übernahme. */
    @Test
    fun `Wake bleibt nach Verlust des Workers bis zur Wiederaufnahme vorgemerkt`() {
        val tenant = tenant()
        var calls = 0
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                if (++calls == 1) throw DispatchWorkerLost()
            }

            override fun cancel(execution: ProcessExecutionRef) = error("kein Abbruch")
        }
        val work = WorkScope.Tenant(tenant)
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { external ->
            create(tenant, "einkauf", "lost-wake", external)
            assertThrows<DispatchWorkerLost> { external.processes.runDue(BackgroundWork.PROCESS_WAKE, work) }
        }
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { restarted ->
            assertEquals(0, restarted.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
            val previous = offset
            try {
                offset += ProcessKernel.STEP_TIMEOUT.plusSeconds(1)
                assertEquals(1, restarted.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
                assertEquals(2, calls)
                assertEquals(0, restarted.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
            } finally {
                offset = previous
            }
        }
    }

    private class DispatchWorkerLost : Error()

    /** Bei einem Speicherfehler eines Mandanten wird der nächste bereinigt, bevor der Lauf den Fehler meldet. */
    @Test
    fun `Cleanup bearbeitet den naechsten Mandanten trotz Speicherfehler`() {
        val (unavailable, healthy) = listOf(tenant(), tenant()).sortedBy { it.value }
        val event = processEvent(UUID.randomUUID(), UUID.randomUUID().toString(), "UPDATED", clock.now())
        app.unitOfWork.execute(TransactionScope.Tenant(healthy)) { tx -> app.processes.start(tx, healthy, event) }
        val seen = mutableListOf<TenantId>()
        val interruptedStorage = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (scope is TransactionScope.Tenant && scope.tenantId in listOf(unavailable, healthy)) {
                    seen += scope.tenantId
                    if (scope.tenantId == unavailable) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
                return app.unitOfWork.execute(scope, work)
            }
        }
        val cleaner = ProcessKernel(
            interruptedStorage, app.tenants, PostgresRecordStore(), CatalogView { null },
            { _, _, _, _, _, _ -> error("keine Schrittauswertung") }, emptyList(),
            ProcessStepAudit(object : AuditWriter {
                override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
                    error("kein Audit")
            }), clock,
            ledger = DefaultCommandLedger(PostgresCommandStore(), clock, 30),
            counters = PostgresCounterStore(),
        )
        val previous = offset
        try {
            offset += Duration.ofDays(31)
            val error = assertThrows<BlfException> { cleaner.runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.AllTenants) }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
            assertEquals(listOf(unavailable, healthy), seen)
            assertEquals(0, count("SELECT count(*) FROM blf_expected_event WHERE tenant_id = ?", healthy))
        } finally {
            offset = previous
        }
    }

    /** Ein Restart erhält den Zeitpunkt der Vormerkung auf beiden Seiten des Fristendes. */
    @Test
    fun `nur vor Frist vorgemerkte Ereignisse koennen einen Warteschritt nach Restart fortsetzen`() {
        val tenant = tenant()
        val packageBytes = """
            {"formatVersion":"1","packageId":"frist","version":"1","schemaRefs":["identity"],"rules":[],
             "processes":[{"id":"frist","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
              "steps":[{"stepId":"anfang","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
                        "change":"UPDATED","timeoutSeconds":"60"}]}]}
        """.trimIndent().toByteArray()
        val stand = app.rules.submit(context(tenant), packageBytes, freigabe.nachweis(tenant, packageBytes)).stand
        app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
        val timely = startWaiting(tenant)
        val late = startWaiting(tenant)
        markUpdate(timely)
        val previous = offset
        try {
            offset += Duration.ofSeconds(61)
            markUpdate(late)
            Basiskomposition(connections, clock = clock).use { restarted ->
                assertEquals(ProcessNext.DONE, restarted.processSteps.advance(timely).next)
                assertEquals(ProcessNext.DONE, restarted.processSteps.advance(late).next)
                assertWaitResult(timely, "COMPLETED", "anfang")
                assertWaitResult(late, "FAILED", null)
            }
        } finally {
            offset = previous
        }
    }

    private fun startWaiting(tenant: TenantId): ProcessExecutionRef {
        val correlation = UUID.randomUUID().toString()
        val trigger = processEvent(UUID.randomUUID(), correlation, "CREATED", clock.now())
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> app.processes.start(tx, tenant, trigger) }
        return query(
            "SELECT instance_id FROM blf_process_instance WHERE tenant_id = ? AND correlation_id = ?",
            tenant.value, correlation,
        ) { ProcessExecutionRef(tenant, it.getObject(1, UUID::class.java), correlation) }.single()
    }

    private fun markUpdate(ref: ProcessExecutionRef) {
        val event = processEvent(UUID.randomUUID(), ref.correlationId, "UPDATED", clock.now())
        app.unitOfWork.execute(TransactionScope.Tenant(ref.tenantId)) { tx ->
            app.processes.start(tx, ref.tenantId, event)
        }
    }

    private fun assertWaitResult(ref: ProcessExecutionRef, status: String, consumedBy: String?) {
        val actual = query(
            "SELECT status, awaited FROM blf_process_instance WHERE tenant_id = ? AND instance_id = ?",
            ref.tenantId.value, ref.instanceId,
        ) {
            val event = (JsonReader.read(it.getString(2)) as List<*>).single() as Map<*, *>
            it.getString(1) to event["consumedBy"]
        }.single()
        assertEquals(status to consumedBy, actual)
    }

    private fun processEvent(subject: UUID, correlation: String, change: String, occurredAt: Instant): OutboxEntry {
        val eventId = UUID.randomUUID()
        val body = CanonicalJson.bytes(mapOf(
            "correlationId" to correlation,
            "payload" to mapOf("typeId" to "identity", "change" to change),
        ))
        return OutboxEntry(eventId, subject, occurredAt, "ObjectChanged.v2", subject.toString(), emptyMap(),
            null, body, Sha256.hex(body), CAUSES)
    }

    private companion object {
        val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "zustellung")))
    }
}
