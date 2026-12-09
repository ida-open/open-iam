package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Signierte Modellübernahme durch die produktive BLF-Komposition im neutral abgeleiteten PostgreSQL-Schema. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantModelPostgresTest {
    private lateinit var url: String
    private lateinit var app: BlfModelComposition
    private lateinit var tenant: TenantId
    private lateinit var scope: TransactionScope.Tenant
    private lateinit var keys: Freigabe
    private lateinit var context: SecurityContext
    private val receiptRead = AtomicReference<(() -> Unit)?>()
    private val rightsAdvance = AtomicReference<((Connection) -> Unit)?>()
    private val now = Instant.parse("2099-01-01T00:00:00Z")

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("tenant_model_probe", BlfModelComposition.schema(), work)
    }

    @BeforeEach
    fun prepare() {
        tenant = TenantId("t-" + UUID.randomUUID().toString().take(8))
        scope = TransactionScope.Tenant(tenant)
        keys = Freigabe(INSTALLATION)
        app = BlfModelComposition(::connect, INSTALLATION, lease = { take -> { observeCatalog(take()) } }) { now }
        app.initialize(Tenant(tenant, TenantState.ACTIVE, 1, now))
        app.allowlist.apply(scope, keys.eintraege)
        context = SecurityContext("operator", "USER", "https://idp.example", tenant.value, null, emptySet(), now, UUID.randomUUID().toString())
    }

    @AfterEach
    fun closePool() = app.close()

    @Test
    fun `ausgeliefertes Modell und Compiler entscheiden mit dem echten Objektwert`() {
        seed()
        rejected(ErrorCode.ACCESS_DENIED) { app.objects.get(context, TYPE, OBJECT_ID) }
        val model = install(packageBytes("modell-aktiv"))
        val grant = context.copy(permissions = setOf("read"))
        assertEquals(mapOf("x_display_name" to TypedValue.Text("Ada Lovelace")), app.objects.get(grant, TYPE, OBJECT_ID).properties)
        rejected(ErrorCode.ACCESS_DENIED) { app.objects.get(context, TYPE, OBJECT_ID) }
        assertEquals(model, active())
        assertTrue(app.unitOfWork.execute(scope) { app.catalog.activeStands(it, tenant).isEmpty() })
        val report = app.unitOfWork.execute(scope) {
            app.policy.check(it, scope, PackageRef(model.packageId, model.version, model.digest))
        }
        assertEquals(listOf("read-ok", "read-no-call", "read-missing", "read-unknown", "hide-mail"), report?.testResults?.map { it.caseId })
        assertTrue(report!!.testResults.all { it.passed })
        assertEquals(listOf("x_display_name"), report.rightsRelevant.attributeIds)
        val approvals = events().mapNotNull { it.ruleApproval }
        assertEquals(listOf(RuleApprovalTransition.RECEIVED, RuleApprovalTransition.ACTIVATED), approvals.map { it.transition })
        assertTrue(approvals.all { it.author?.principalId == Freigabe.ERSTELLER && it.approver?.principalId == Freigabe.FREIGEBER })
    }

    @Test
    fun `Schemaport der Modellkomposition verwendet die konfigurierte Kennungsform`() {
        val allowSchema = rule("schemalesen", "schema.read", "TENANT", permits("read"))
        val cases = listOf(
            case("schema-erlaubt", "schema.read", "ALLOW", kind = "TENANT"),
            case("schema-fehlt", "schema.read", "DENY", kind = "TENANT", permissions = emptyList()),
        )
        install(encodeModel("schema-lesen", listOf(allowSchema), cases))
        BlfModelComposition(::connect, INSTALLATION, correlationIdTokenMaxLength = "40") { now }.use { configured ->
            configured.attach(tenant)
            val reader = context.copy(permissions = setOf("read"), correlationId = "b".repeat(40))
            assertEquals(TYPE, configured.schemaQueries.getType(reader, TYPE)?.typeId)
            rejected(ErrorCode.SCHEMA_VALIDATION_FAILED) {
                configured.schemaQueries.listTypes(reader.copy(correlationId = "b".repeat(41)))
            }
        }
    }

    @Test
    fun `Mandant Signatur Paketart und hoechste Aktivierungssequenz bleiben an ihren Geltungsraum gebunden`() {
        val older = submit(packageBytes("frueher"))
        val current = install(packageBytes("spaeter"))
        val revision = revision()
        val invalid = packageBytes("fremd")
        val own = keys.nachweis(tenant, invalid)
        val foreign = own.copy(scope = TransactionScope.Tenant(TenantId("foreign")))
        rejected(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH) { app.catalog.submit(context, invalid, foreign) }
        val bad = own.author!!.copy(signature = "AA==")
        rejected(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { app.catalog.submit(context, invalid, own.copy(author = bad)) }
        rejected(ErrorCode.RULE_PACKAGE_SUPERSEDED) { activate(older) }
        val superseded = events().single { it.reasonCode == ErrorCode.RULE_PACKAGE_SUPERSEDED.name }
        assertEquals(older.version, superseded.ruleApproval?.version)
        assertEquals(older.digest, superseded.ruleApproval?.digest)
        assertEquals(RuleApprovalTransition.ACTIVATED, superseded.ruleApproval?.transition)
        val rule = """{"formatVersion":"1","packageId":"spaeter","version":"2"}""".toByteArray()
        val privileged = install(packageBytes("management", allowSubmit = true))
        rejected(ErrorCode.RULE_PACKAGE_REJECTED) {
            app.catalog.submit(context.copy(permissions = setOf("submit")), rule, keys.nachweis(tenant, rule))
        }
        val before = packageBytes("autor")
        rejected(ErrorCode.ACCESS_DENIED) { app.catalog.submit(context, before, keys.nachweis(tenant, before, false)) }
        assertEquals(privileged, active())
        assertTrue(revision() > revision)
        assertFalse(current.packageId == privileged.packageId)
    }

    @Test
    fun `Fehler bei Prueffaellen Identitaet und Audit aendern den Modellstand nicht`() {
        val current = install(packageBytes("laeuft"))
        val version = revision()
        val missing = packageBytes("ohne-fall", caseCount = 0)
        val failing = packageBytes("mit-fehler", fail = true)
        val wrongType = packageBytes("schlechter-typ", conditionAttribute = "unbekannt")
        rejected(ErrorCode.POLICY_MODEL_TESTS_FAILED) { submit(missing) }
        rejected(ErrorCode.POLICY_MODEL_TESTS_FAILED) { submit(failing) }
        rejected(ErrorCode.RULE_PACKAGE_REJECTED) { submit(wrongType) }
        val next = submit(packageBytes("wartet"))
        val identity = context.copy(identityId = UUID.randomUUID().toString(), permissions = setOf("submit"))
        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) { activate(next, identity) }
        val claimed = events().single { it.action == "IDENTITY_CONTEXT_REJECTED" }
        assertEquals(Actor(context.issuer, context.principalId), claimed.actor)
        assertEquals(AuditPrincipalLink.ContextRejected(UUID.fromString(identity.identityId)), claimed.principalLink)
        withAuditFailure("tenant_model_block_activate",
            "NOT (tenant_id = '${tenant.value}' AND action = 'RULE_PACKAGE_CHANGE' AND outcome = 'EXECUTED')") {
            rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { activate(next) }
        }
        assertEquals(current, active())
        assertEquals(version, revision())
        activate(next)
        assertEquals(next, active())
    }

    @Test
    fun `ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit`() {
        seed()
        val active = install(packageBytes("kaputter-stand"))
        val caller = context.copy(permissions = setOf("read"), correlationId = UUID.randomUUID().toString())
        val replacement = Freigabe(INSTALLATION)
        app.allowlist.apply(scope, replacement.eintraege)
        assertEquals(active, active())
        connect().use { c ->
            c.prepareStatement("UPDATE blf_rule_package_receipt SET content = '{}' WHERE tenant_id = ? AND package_id = ?")
                .use { s -> s.setString(1, tenant.value); s.setString(2, active.packageId); assertEquals(1, s.executeUpdate()) }
        }
        rejected(ErrorCode.POLICY_UNAVAILABLE) { app.objects.get(caller, TYPE, OBJECT_ID) }
        val loaded = events().single { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals(caller.correlationId, loaded.correlationId)
        assertEquals(Actor("system", "catalog"), loaded.actor)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, loaded.reasonCode)
        assertEquals(active.digest, loaded.ruleApproval?.digest)
        assertEquals(active.digest, storedActiveDigest())
        assertNull(loaded.ruleApproval?.author)
        withAuditFailure("tenant_model_block_load", "NOT (tenant_id = '${tenant.value}' AND outcome = 'REJECTED')") {
            rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { app.objects.get(caller, TYPE, OBJECT_ID) }
        }
        assertEquals(1, events().count { it.ruleApproval?.transition == RuleApprovalTransition.LOADED })
    }

    @Test
    fun `Compiler prueft historische Signaturen eines reinen Autorenentwurfs vor der Auswertung`() {
        val bytes = packageBytes("autorenentwurf")
        val approval = keys.nachweis(tenant, bytes, freigabe = false)
        val stand = app.catalog.submit(context, bytes, approval).stand
        val ref = PackageRef(stand.packageId, stand.version, stand.digest)
        assertTrue(app.unitOfWork.execute(scope) { app.policy.check(it, scope, ref) }!!.testResults.all { it.passed })
        val sql = "UPDATE blf_rule_package_receipt SET signatures = replace(signatures, ?, ?) WHERE tenant_id = ?"
        connect().use { c ->
            c.prepareStatement(sql).use { s ->
                s.setString(1, checkNotNull(approval.author).signature)
                s.setString(2, "AA==")
                s.setString(3, tenant.value)
                assertEquals(1, s.executeUpdate())
            }
        }
        val denied = assertThrows<RejectedModelLoad> { app.unitOfWork.execute(scope) { app.policy.check(it, scope, ref) } }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, denied.code)
        assertEquals(ref.digest, denied.stand.digest)
        assertNull(active())
    }

    @Test
    fun `regulärer Objektport behält den Modelllesestand bis zum Ende des Aufrufs`() {
        seed()
        install(packageBytes("lesestand"))
        val reader = context.copy(permissions = setOf("read"))
        receiptRead.set { replaceReceiptScope() }
        try {
            assertEquals(properties.getValue("x_display_name"), app.objects.get(reader, TYPE, OBJECT_ID).properties["x_display_name"])
            assertNull(receiptRead.get())
        } finally {
            receiptRead.set(null)
        }
        rejected(ErrorCode.POLICY_UNAVAILABLE) { app.objects.get(reader, TYPE, OBJECT_ID) }
    }

    @Test
    fun `wartende Liste sieht den Rechteentzug nach der regulären exklusiven Sperre`() =
        assertReaderSeesRevocation(initialCounter = true)

    @Test
    fun `wartende Liste sieht Rechteentzug auch beim ersten Eintrag des Rechtezählers`() =
        assertReaderSeesRevocation(initialCounter = false)

    private fun assertReaderSeesRevocation(initialCounter: Boolean) {
        seed()
        install(packageBytes("vor-dem-entzug"))
        val reader = context.copy(permissions = setOf("read"))
        assertEquals(1, app.objects.list(reader, TYPE, null, null).items.size)
        val denied = encodeModel("nach-dem-entzug", listOf(rule("verbiete", "object.read", mapOf("typeId" to TYPE),
            prohibited = true)), listOf(case("entzug", "object.read", "DENY")))
        val unpublished = submit(denied)
        if (!initialCounter) deleteRightsCounter()
        assertEquals(initialCounter, revision() > 0)

        val heldBy = ArrayBlockingQueue<Int>(1)
        val release = CountDownLatch(1)
        rightsAdvance.set { connection ->
            heldBy.add(backendPid(connection))
            check(release.await(6, TimeUnit.SECONDS)) { "Testschreiber wurde nicht freigegeben" }
        }
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val writer = threads.submit { activate(unpublished) }
            try {
                val blocker = checkNotNull(heldBy.poll(4, TimeUnit.SECONDS)) { "Rechtefortschreibung hat nicht begonnen" }
                val listing = threads.submit<ErrorCode?> {
                    val result = runCatching { app.objects.list(reader, TYPE, null, null) }
                    (result.exceptionOrNull() as? BlfException)?.code
                }
                assertTrue(waitingOnRights(blocker), "reguläre Liste wartet nicht auf den exklusiven Rechtezähler")
                release.countDown()
                writer.get(5, TimeUnit.SECONDS)
                assertEquals(ErrorCode.ACCESS_DENIED, listing.get(5, TimeUnit.SECONDS))
            } finally {
                release.countDown()
                rightsAdvance.set(null)
            }
        }
        rejected(ErrorCode.ACCESS_DENIED) { app.objects.get(reader, TYPE, OBJECT_ID) }
    }

    private fun deleteRightsCounter() = connect().use { connection ->
        connection.prepareStatement("DELETE FROM blf_policy_revision WHERE tenant_id = ?").use { statement ->
            statement.setString(1, tenant.value)
            assertEquals(1, statement.executeUpdate())
        }
    }

    private fun backendPid(connection: Connection): Int = connection.createStatement().use { statement ->
        statement.executeQuery("SELECT pg_backend_pid()").use { rows ->
            check(rows.next())
            rows.getInt(1)
        }
    }

    private fun waitingOnRights(blocker: Int): Boolean = connect().use { connection ->
        val sql = "SELECT EXISTS (SELECT 1 FROM pg_stat_activity WHERE ? = ANY(pg_blocking_pids(pid)) " +
            "AND query LIKE '%advisory%rights:SHARED%')"
        connection.prepareStatement(sql).use { statement ->
            statement.setInt(1, blocker)
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3)
            while (System.nanoTime() < deadline) {
                if (statement.executeQuery().use { rows -> rows.next() && rows.getBoolean(1) }) return true
                Thread.sleep(25)
            }
        }
        false
    }

    @Test
    fun `kalter Modellkatalog verwendet nach verzögerter Metadatenabfrage nur seine Restfrist`() {
        seed()
        install(packageBytes("kalt"))
        val reader = context.copy(permissions = setOf("read"))
        val delayed = AtomicBoolean()
        val modelSelect = AtomicBoolean()
        BlfModelComposition(::connect, INSTALLATION, lease = { take ->
            { observeColdModel(take(), delayed, modelSelect) }
        }) { now }.use { cold ->
            cold.attach(tenant)
            withModelTableLocked {
                val start = System.nanoTime()
                rejected(ErrorCode.POLICY_UNAVAILABLE) { cold.objects.get(reader, TYPE, OBJECT_ID) }
                val elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)
                assertTrue(delayed.get(), "die kalte Schlüsselabfrage ist vollständig zurückgekehrt")
                assertTrue(modelSelect.get(), "der Modell-SELECT wurde danach ausgeführt")
                assertTrue(elapsed < 1_475, "REST-Budget ergibt höchstens 1475 ms, benötigt: $elapsed ms")
            }
            assertEquals(properties.getValue("x_display_name"), cold.objects.get(reader, TYPE, OBJECT_ID).properties["x_display_name"])
        }
    }

    private fun observeColdModel(connection: Connection, delayed: AtomicBoolean, modelSelect: AtomicBoolean): Connection =
        object : Connection by connection {
            override fun prepareStatement(sql: String): PreparedStatement {
                val statement = connection.prepareStatement(sql)
                return object : PreparedStatement by statement {
                    private var keyTable: String? = null

                    override fun setString(parameterIndex: Int, x: String?) {
                        if (parameterIndex == 1) keyTable = x
                        statement.setString(parameterIndex, x)
                    }

                    override fun executeQuery(): ResultSet {
                        if (sql.startsWith("SELECT a.attname FROM pg_index") && keyTable == "blf_rule_package_state") {
                            connection.createStatement().use { it.execute("SELECT pg_sleep(0.75)") }
                            val rows = statement.executeQuery()
                            delayed.set(true)
                            return rows
                        }
                        if (sql.startsWith("SELECT * FROM blf_rule_package_state")) modelSelect.set(true)
                        return statement.executeQuery()
                    }
                }
            }
        }

    private fun withModelTableLocked(work: () -> Unit) {
        val held = CountDownLatch(1)
        val release = CountDownLatch(1)
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val holder = threads.submit {
                connect().use { connection ->
                    connection.autoCommit = false
                    connection.createStatement().use {
                        it.execute("LOCK TABLE blf_rule_package_state IN ACCESS EXCLUSIVE MODE")
                    }
                    held.countDown()
                    release.await(5, TimeUnit.SECONDS)
                    connection.rollback()
                }
            }
            try {
                assertTrue(held.await(4, TimeUnit.SECONDS), "Modelltabelle wurde nicht gesperrt")
                work()
            } finally {
                release.countDown()
                holder.get(3, TimeUnit.SECONDS)
            }
        }
    }

    private fun observeCatalog(connection: Connection): Connection = object : Connection by connection {
        override fun prepareStatement(sql: String): PreparedStatement {
            if (sql.startsWith("SELECT * FROM blf_rule_package_receipt WHERE")) receiptRead.getAndSet(null)?.invoke()
            if (sql.startsWith("INSERT INTO blf_policy_revision")) rightsAdvance.getAndSet(null)?.invoke(connection)
            val statement = connection.prepareStatement(sql)
            if (rightsAdvance.get() != null && sql.startsWith("SELECT pg_advisory_xact_lock(?) /* rights:ADVANCE */")) {
                statement.queryTimeout = 8
            }
            return statement
        }
    }

    private fun replaceReceiptScope() {
        val sql = "UPDATE blf_rule_package_receipt SET signatures = replace(signatures, ?, ?) WHERE tenant_id = ?"
        connect().use { c ->
            c.prepareStatement(sql).use { s ->
                s.setString(1, tenantFragment(tenant.value))
                s.setString(2, tenantFragment("fremder-mandant"))
                s.setString(3, tenant.value)
                assertEquals(1, s.executeUpdate())
            }
        }
    }

    @Test
    fun `ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit`() {
        seed()
        val active = install(packageBytes("fremder-nachweis"))
        replaceReceiptScope()
        val decision = app.unitOfWork.execute(scope) { tx ->
            val view = app.policyData.view(tx, scope, null)
            app.policy.decide(view, PolicyRequest(tenant, "object.read",
                Subject(Principal(context.issuer, context.principalId, context.principalType), emptySet()),
                null, Resource(ResourceKind.OBJECT, TYPE, OBJECT_ID)))
        }
        assertEquals(Outcome.FAILED, decision.outcome)
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, decision.code)
        assertEquals(active.digest, decision.rejectedStand?.digest)
        val caller = context.copy(correlationId = UUID.randomUUID().toString())
        rejected(ErrorCode.POLICY_UNAVAILABLE) { app.objects.get(caller, TYPE, OBJECT_ID) }
        val loaded = events().single { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH.name, loaded.reasonCode)
        assertEquals(caller.correlationId, loaded.correlationId)
        val schemaCaller = caller.copy(correlationId = UUID.randomUUID().toString())
        rejected(ErrorCode.POLICY_UNAVAILABLE) { app.schemaQueries.listTypes(schemaCaller) }
        val loadAudits = events().filter { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals(listOf(caller.correlationId, schemaCaller.correlationId), loadAudits.map { it.correlationId })
        assertEquals(listOf(loaded.ruleApproval, loaded.ruleApproval), loadAudits.map { it.ruleApproval })
        assertEquals(active.digest, storedActiveDigest())
    }

    @Test
    fun `Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt`() {
        val adminModel = install(packageBytes("administration", allowSubmit = true))
        rejected(ErrorCode.ACCESS_DENIED) { app.catalog.activate(context, "??", "??", "??") }
        val claimed = context.copy(identityId = UUID.randomUUID().toString())
        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) { app.catalog.activate(claimed, "??", "??", "??") }
        val permitted = context.copy(permissions = setOf("submit"))
        rejected(ErrorCode.SCHEMA_VALIDATION_FAILED) { app.catalog.activate(permitted, "??", "??", "??") }
        rejected(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
            app.catalog.activate(context, adminModel.packageId, "unbekannt", adminModel.digest)
        }
        val invalid = packageBytes("falscher-nachweis")
        val bad = keys.nachweis(tenant, invalid).copy(approvalPolicyVersion = "kein gültiger Nachweis")
        rejected(ErrorCode.SCHEMA_VALIDATION_FAILED) { app.catalog.submit(context, invalid, bad) }
        val received = events().single { it.reasonCode == ErrorCode.SCHEMA_VALIDATION_FAILED.name }
        assertEquals(RuleApprovalTransition.RECEIVED, received.ruleApproval?.transition)
        assertEquals(bad.digest, received.ruleApproval?.digest)
        assertEquals(adminModel, active())
    }

    @Test
    fun `Typfragen und konkretes Verbot haben in Compiler und Policy dieselbe Praezedenz`() {
        seed()
        val onType = mapOf("typeId" to TYPE)
        val rules = listOf(
            rule("unbedingt_lesen", "object.read", onType),
            rule("objektverbot", "object.read", onType, operation("exists", attr("resource", "x_display_name")),
                prohibited = true),
            rule("typ_unbekannt", "object.update", onType, operation("isNull", attr("resource", "x_display_name"))),
        )
        val cases = listOf(
            case("objektverbot", "object.read", "DENY"),
            case("typverbot", "object.read", "DENY", kind = "ALL_OF_TYPE"),
            case("moeglich", "object.read", "ALLOW", kind = "ANY_OF_TYPE"),
            case("kein_typrecht", "object.update", "DENY", kind = "ALL_OF_TYPE"),
        )
        install(encodeModel("typfragen", rules, cases))
        rejected(ErrorCode.ACCESS_DENIED) { app.objects.get(context, TYPE, OBJECT_ID) }
        assertEquals(Outcome.DENY, typeDecision("object.read", ResourceKind.ALL_OF_TYPE))
        assertEquals(Outcome.ALLOW, typeDecision("object.read", ResourceKind.ANY_OF_TYPE))
        assertEquals(Outcome.DENY, typeDecision("object.update", ResourceKind.ALL_OF_TYPE))
    }

    @Test
    fun `Auswertungsgrenze hat nach einer Erlaubnis Vorrang in Compiler und Policy`() {
        seed()
        val onType = mapOf("typeId" to TYPE)
        val rules = listOf(rule("erlaubt", "object.read", onType), rule("zweite_regel", "object.read", onType, permits("read")))
        val permissions = (0..10_000).map { "p-$it" }
        val trial = encodeModel("limit-probe", rules, listOf(case("limit", "object.read", "ALLOW", permissions = permissions)))
        val envelope = PackageEnvelope.read(trial)
        val ref = PackageRef(envelope.packageId, envelope.version, envelope.digest)
        val report = app.unitOfWork.execute(scope) { app.policy.checkCandidate(it, scope, ref, envelope.canonical) }
        assertEquals(TestOutcome.FAILED, report.testResults.single().actual)
        assertFalse(report.testResults.single().passed)
        val accepted = encodeModel("limit-aktiv", rules, listOf(case("klein", "object.read", "ALLOW")))
        install(accepted)
        rejected(ErrorCode.POLICY_LIMIT_EXCEEDED) {
            app.objects.get(context.copy(permissions = permissions.toSet()), TYPE, OBJECT_ID)
        }
    }

    private fun typeDecision(action: String, kind: ResourceKind) = app.unitOfWork.execute(scope) { tx ->
        val view = app.policyData.view(tx, scope, null)
        app.policy.decide(view, PolicyRequest(tenant, action,
            Subject(Principal(context.issuer, context.principalId, context.principalType), emptySet()),
            null, Resource(kind, TYPE))).outcome
    }

    private fun tenantFragment(id: String) = CanonicalJson.write(mapOf("tenantId" to id)).removeSurrounding("{", "}")

    private fun storedActiveDigest(): String = connect().use { c ->
        c.prepareStatement("SELECT active_digest FROM blf_rule_package_state WHERE tenant_id = ? AND state_key = ?")
            .use { s ->
                s.setString(1, tenant.value)
                s.setString(2, "tenant-policy-model")
                s.executeQuery().use { rows -> check(rows.next()); rows.getString(1) }
            }
    }

    private fun connect() = DriverManager.getConnection(url)

    private fun seed() {
        app.unitOfWork.execute(scope) { tx ->
            val snapshot = BlfModelComposition.snapshot
            val store = PostgresRegisteredObjectStore(listOf(snapshot))
            store.insert(tx, tenant, ObjectInstance(tenant, OBJECT_ID, TYPE, snapshot.version, 1, properties))
        }
    }

    private fun <T> withAuditFailure(name: String, check: String, work: () -> T): T {
        connect().use { c -> c.createStatement().use { it.execute("ALTER TABLE blf_audit ADD CONSTRAINT $name CHECK ($check) NOT VALID") } }
        return try {
            work()
        } finally {
            connect().use { c -> c.createStatement().use { it.execute("ALTER TABLE blf_audit DROP CONSTRAINT $name") } }
        }
    }

    private fun install(bytes: ByteArray) = submit(bytes).also { activate(it) }

    private fun submit(bytes: ByteArray) = app.catalog.submit(context, bytes, keys.nachweis(tenant, bytes)).stand

    private fun activate(stand: RuleStand, caller: SecurityContext = context) =
        app.catalog.activate(caller, stand.packageId, stand.version, stand.digest)

    private fun active() = app.unitOfWork.execute(scope) { app.catalog.activeModel(it, scope)?.stand }

    private fun revision() = app.unitOfWork.execute(scope) {
        PostgresCounterStore().lock(it, tenant, CounterKey.Rights, CounterMode.READ)
    }

    private fun events() = app.unitOfWork.execute(scope) { tx ->
        app.auditChain.records(tx, scope, null, 100).map { it.event.draft }
    }

    private fun rejected(code: ErrorCode, operation: () -> Unit) =
        assertEquals(code, assertThrows<BlfException>(operation).code)

    private companion object {
        const val INSTALLATION = "modell-probe"
        const val TYPE = BlfModelComposition.TYPE
        val OBJECT_ID: UUID = UUID.fromString("00000000-0000-0000-0000-000000000123")
        val properties = mapOf("x_display_name" to TypedValue.Text("Ada Lovelace"), "x_email" to TypedValue.Text("probe"))

        fun packageBytes(
            packageId: String,
            allowSubmit: Boolean = false,
            caseCount: Int = 5,
            fail: Boolean = false,
            conditionAttribute: String = "x_display_name",
        ): ByteArray {
            val allowRead = rule("objektlesen", "object.read", mapOf("typeId" to TYPE), callAndResource(conditionAttribute))
            val admin = listOf("rulepackage.submit", "rulepackage.activate").mapIndexed { index, action ->
                rule("katalog_$index", action, "TENANT", permits("submit"))
            }
            val rules = if (allowSubmit) listOf(allowRead) + admin else listOf(allowRead)
            val cases = listOf(
                case("read-ok", "object.read", if (fail) "DENY" else "ALLOW"),
                case("read-no-call", "object.read", "DENY", call = false),
                case("read-missing", "object.read", "DENY", state = emptyMap()),
                case("read-unknown", "object.read", "DENY", state = emptyMap(), undetermined = listOf("x_display_name")),
                case("hide-mail", "attribute.read", "HIDE", attribute = "x_email"),
            )
            return encodeModel(packageId, rules, cases.take(caseCount))
        }

        private fun encodeModel(packageId: String, rules: List<Map<String, Any>>, cases: List<Map<String, Any>>): ByteArray {
            val model = mapOf("rules" to rules, "testCases" to cases, "protectedAttributes" to
                listOf(mapOf("typeId" to TYPE, "attributeId" to "x_email", "onDenied" to "HIDE")))
            return CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to packageId, "version" to "1",
                "policyModel" to model)).toByteArray()
        }

        private fun rule(id: String, action: String, resource: Any, condition: Any? = null, prohibited: Boolean = false):
            Map<String, Any> {
            val fields = mapOf("ruleId" to id, "effect" to if (prohibited) "PROHIBITION" else "ALLOWANCE",
                "actions" to listOf(action), "resource" to resource)
            return if (condition == null) fields else fields + ("condition" to condition)
        }

        private fun callAndResource(attribute: String) = operation("and", permits("read"),
            operation("eq", attr("resource", attribute), text("Ada Lovelace")))

        private fun permits(permission: String) = operation("containsItem", attr("call", "permissions"), text(permission))

        private fun attr(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)

        private fun text(value: String) = mapOf("op" to "literal", "type" to "TEXT", "value" to value)

        private fun operation(op: String, vararg args: Any) = mapOf("op" to op, "args" to args.toList())

        private fun case(
            id: String, action: String, expected: String, call: Boolean = true,
            state: Map<String, String> = mapOf("x_display_name" to "Ada Lovelace"),
            undetermined: List<String> = emptyList(),
            attribute: String? = null,
            kind: String = "OBJECT",
            permissions: List<String> = listOf("read"),
        ): Map<String, Any> {
            val objectId = OBJECT_ID.toString()
            val obj = mapOf("typeId" to TYPE, "objectId" to objectId, "attributes" to state, "undetermined" to undetermined)
            val resource = when (kind) {
                "TENANT" -> mapOf("kind" to kind)
                "OBJECT" -> mapOf("kind" to kind, "typeId" to TYPE, "objectId" to objectId)
                else -> mapOf("kind" to kind, "typeId" to TYPE)
            }
            val request = mapOf("action" to action,
                "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
                "resource" to resource,
            ) + if (attribute == null) emptyMap() else mapOf("attributeId" to attribute)
            val body = mapOf("caseId" to id, "expected" to expected, "state" to mapOf("objects" to listOf(obj)), "request" to request)
            return if (!call) body else body + ("call" to mapOf("time" to "2099-01-01T00:00:00Z", "permissions" to permissions))
        }
    }
}
