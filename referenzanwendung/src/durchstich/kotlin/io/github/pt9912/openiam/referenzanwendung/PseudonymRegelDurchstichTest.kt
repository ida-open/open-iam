package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
class PseudonymRegelDurchstichTest {
    private val now = Instant.parse("2099-01-01T00:00:00Z")
    private val tenant = TenantId("pseudonym-calculation")
    private val scope = TransactionScope.Tenant(tenant)
    private val registry = Basiskomposition.registry(listOf(ComparisonModule), "referenzanwendung")
    private val lookup = PgLookupKeys().apply { register(tenant) }
    private val signing = Freigabe()
    private val operator = Actor("https://idp.example", "operator")
    private val caller = SecurityContext(operator.principalId, "USER", operator.issuer, tenant.value, null,
        setOf("iam-admin"), now, UUID.randomUUID().toString())
    private val keys = MemoryPseudonymKeys(null, confirmationRequired = false)
    private var keysMissing = false
    private val filtered = object : PseudonymKeyProvider by keys {
        override fun keys(tenantId: TenantId) = keys.keys(tenantId).map {
            if (keysMissing && it.keyId == "mac-1") it.copy(destroyedAt = now) else it
        }
    }

    private val grants = Basiskomposition.GRANTS +
        listOf("object.create", "object.update", "object.read", "relation.create").map {
            Grant("iam-admin", it, "comparison")
        }
    private val requests = mutableListOf<PolicyRequest>()
    private val delegate = GrantPolicy(grants)
    private val policy = object : PolicyPort by delegate {
        override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>) =
            requests.map { decide(view, it) }

        override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
            this@PseudonymRegelDurchstichTest.requests += request
            return delegate.decide(view, request)
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 d), e) PostgreSQL-Vergleich am Einzelpfad bei Rotation und ohne gemeinsamen Schlüssel
     * @spec SPEC-004 d) Ein gescheiterter Versuch schreibt keinen Wert
     */
    @Test
    fun `der Vergleich vor und nach Schluesselwechsel braucht einen lesbaren gemeinsamen Schluessel`(
        @TempDir work: Path,
    ) {
        val url = installDerivedSchema("pseudonym_calculation", Referenzschema.registry(registry), work)
        install(url)
        Basiskomposition(
            { DriverManager.getConnection(url.substringBefore('?'), RUNTIME_ROLE, "") }, grants,
            clock = Clock { now }, registry = registry, identityLookupKeys = lookup,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            customPolicy = policy, pseudonymKeys = filtered,
        ).use { app ->
            seed(app)
            val manager = create(app, "vorher")
            val local = create(app, "lokal")
            calculate(app)
            app.commands.createRelation(caller, RelationCreation("kante", "manager", local, manager))
            calculate(app)
            assertEquals(TypedValue.Bool(true), stored(app, local).properties["known"])
            rotate(app)
            val changed = stored(app, manager)
            app.commands.update(caller, ObjectUpdate("wechsel", TYPE, manager, changed.version,
                mapOf("secret" to TypedValue.Text("klar"))))
            assertNotEquals(stored(app, local).properties["secret"], stored(app, manager).properties["secret"])
            calculate(app)
            assertEquals(TypedValue.Bool(true), stored(app, local).properties["known"])
            val before = stored(app, local)
            val moved = stored(app, manager)
            app.commands.update(caller, ObjectUpdate("dritte", TYPE, manager, moved.version,
                mapOf("secret" to TypedValue.Text("dritte"))))
            val claimed = checkNotNull(app.recalculation.claim(tenant))
            val job = claimed.single { it.objectId == local }
            keysMissing = true
            assertEquals(JobOutcome.RETRY, app.recalculation.process(job))
            assertEquals(before, stored(app, local))
        }
    }

    /**
     * @spec SPEC-235 Nr. 1 Zwei Arten werden an Zahl und berechnetem Text abgewiesen
     * @spec PSEUDO-E2E-005 Typregistrierung vor der Datenhaltung
     */
    @Test
    fun `der Typ scheitert an Zahlen und an berechnetem Text mit Pfad`() {
        val invalid = listOf(
            InvalidNumber::class.java, InvalidTokenNumber::class.java, InvalidText::class.java, InvalidTokenText::class.java,
        )
        for (type in invalid) {
            val module = object : TypeModuleProvider { override val types = listOf(type) }
            val failure = assertThrows<BlfException> { Basiskomposition.registry(listOf(module), "referenzanwendung") }
            assertEquals(ErrorCode.TYPE_REGISTRATION_INVALID, failure.code)
            assertTrue(failure.message.orEmpty().startsWith("invalid.secret: "), failure.message)
        }
    }

    /**
     * @spec PSEUDO-E2E-005 Anlage und Wiederholung ohne Klartext und Form am Policy-Port
     * @spec SPEC-235 Nr. 4 Autorisierung vor der Pseudonymisierung
     * @spec SPEC-238 Nr. 1 T1 und Relationsvergleich am Worker
     */
    @Test
    fun `die Policy erfaehrt bei Anlage und Wiederholung nur die belegten geschuetzten Namen`(@TempDir work: Path) {
        val url = installDerivedSchema("pseudonym_contract", Referenzschema.registry(registry), work)
        install(url)
        Basiskomposition(
            { DriverManager.getConnection(url.substringBefore('?'), RUNTIME_ROLE, "") }, grants,
            clock = Clock { now }, registry = registry, identityLookupKeys = lookup,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            customPolicy = policy, pseudonymKeys = filtered,
        ).use { app ->
            seed(app)
            val manager = create(app, "chef")
            val local = create(app, "mitarbeiter")
            calculate(app)
            app.commands.createRelation(caller, RelationCreation("kante", "manager", local, manager))
            calculate(app)
            assertEquals(TypedValue.Bool(true), stored(app, local).properties["token_known"])
            for (field in listOf("secret", "card")) {
                val command = ObjectCreation("neu-$field", TYPE, mapOf(field to TypedValue.Text("klar-$field")))
                requests.clear()
                val created = app.commands.create(caller, command)
                val issued = requests.toList()
                val form = (stored(app, created.objectId).properties.getValue(field) as PseudonymizedValue).form
                verifyRequests(field, form, issued)
                requests.clear()
                val replay = app.commands.create(caller, command)
                assertEquals(created.objectId, replay.objectId)
                verifyRequests(field, form)
            }
        }
    }

    private fun verifyRequests(field: String, form: String, requests: List<PolicyRequest> = this.requests) {
        assertTrue(requests.isNotEmpty())
        assertTrue(requests.any { it.action == "object.create" })
        for (question in requests) {
            assertEquals(setOf(field), question.resource.proposedProtected)
            assertTrue(question.resource.proposed.orEmpty().isEmpty())
            assertFalse("klar-$field" in question.toString())
            assertFalse(form in question.toString())
        }
    }

    private fun calculate(app: Basiskomposition) {
        val batch = checkNotNull(app.recalculation.claim(tenant))
        for (job in batch) assertEquals(JobOutcome.COMPLETED, app.recalculation.process(job))
    }

    private fun stored(app: Basiskomposition, id: UUID) = app.queries.get(caller, TYPE, id)

    private fun create(app: Basiskomposition, command: String) = app.commands.create(caller,
        ObjectCreation(command, TYPE, mapOf(
            "secret" to TypedValue.Text("klar"), "card" to TypedValue.Text("klar"),
        ))).objectId

    private fun seed(app: Basiskomposition) {
        keys.introduce(tenant, "mac-1", KeyPurpose.MAC, 256, now.minusSeconds(100))
        keys.introduce(tenant, "vault-1", KeyPurpose.VAULT, 256, now.minusSeconds(100))
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        app.allowlistPort.apply(scope, signing.eintraege)
        val model = calculations()
        val stand = app.rules.submit(caller, model, signing.nachweis(tenant, model)).stand
        app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
        finishEmptyActivation(app)
    }

    private fun calculations(): ByteArray {
        fun rule(id: String, name: String): String {
            val home = """{"op":"attr","source":"resource","name":"$name"}"""
            val related = """{"op":"attr","source":"resource","name":"$name","path":["manager"]}"""
            return """{"ruleId":"$id","typeId":"comparison","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"$id","value":{"op":"eq","args":[$home,$related]}}}"""
        }
        val fields = listOf(rule("known", "secret"), rule("token_known", "card")).joinToString()
        return """{"formatVersion":"1","packageId":"vergleich","version":"1","schemaRefs":["comparison"],
            "rules":[$fields]}""".toByteArray()
    }

    private fun finishEmptyActivation(app: Basiskomposition) {
        val scope = WorkScope.Tenant(tenant)
        assertEquals(WorkResult(0, false), app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, scope))
    }

    private fun rotate(app: Basiskomposition) {
        val at = now.minusSeconds(50)
        keys.retire(tenant, "mac-1", at)
        keys.introduce(tenant, "mac-2", KeyPurpose.MAC, 256, at)
        val stock = RecordPseudonymKeyStore(PostgresRecordStore(javaClass.classLoader, listOf("blf-security")))
        app.unitOfWork.execute(scope) { tx ->
            check(stock.compareAndSetKey(tx, tenant, null, PseudonymKeyRecord("mac-1", KeyPurpose.MAC,
                activatedAt = now.minusSeconds(100), retiredAt = at, version = 1)))
        }
    }

    private fun install(url: String) = DriverManager.getConnection(url).use { admin ->
        admin.createStatement().use { sql ->
            for (role in listOf("$VAULT_OWNER NOLOGIN", "$RUNTIME_ROLE LOGIN")) {
                sql.execute("DO \$\$ BEGIN CREATE ROLE $role; EXCEPTION WHEN duplicate_object THEN NULL; END \$\$")
            }
            sql.execute(PostgresVaultSetup.sql(VAULT_OWNER, RUNTIME_ROLE))
            sql.execute("GRANT USAGE ON SCHEMA public TO $RUNTIME_ROLE")
            sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO $RUNTIME_ROLE")
        }
    }

    private companion object {
        const val TYPE = "comparison"
        const val VAULT_OWNER = "case_vault_owner"
        const val RUNTIME_ROLE = "compare_app"
    }
}

private object ComparisonModule : TypeModuleProvider {
    override val types = listOf(ProbeComparison::class.java)
}

@ObjectType("comparison")
@Relation(id = "manager", target = "comparison", min = 0, max = 1)
private data class ProbeComparison(
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val secret: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val card: String?,
    @Calculated val known: Boolean?,
    @Calculated val token_known: Boolean?,
)

@ObjectType("invalid")
private data class InvalidNumber(@Pseudonymized(PseudonymizationMode.DETERMINISTIC) val secret: Long?)

@ObjectType("invalid")
private data class InvalidTokenNumber(@Pseudonymized(PseudonymizationMode.TOKENIZED) val secret: Long?)

@ObjectType("invalid")
private data class InvalidText(@Calculated @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val secret: String?)

@ObjectType("invalid")
private data class InvalidTokenText(@Calculated @Pseudonymized(PseudonymizationMode.TOKENIZED) val secret: String?)
