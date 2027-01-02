package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.iam.types.access.AccessTypeModule
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.process.StepOutcome
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import java.security.MessageDigest
import java.time.Duration
import java.time.Instant
import java.util.HexFormat
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class GeschuetzteBerechnungTest {
    private val now = Instant.parse("2026-12-01T10:00:00Z")
    private val tenant = "vergleich"
    private val id = TenantId(tenant)
    private val freigabe = Freigabe()
    private val keys = MemoryPseudonymKeys(null)
    private val current = "D1.k1." + "A".repeat(43)
    private val seen = mutableListOf<String>()
    private val source = PolicyDataSource { tx, scope, restricted ->
        object : PolicyReadView by NoPolicyData.view(tx, scope, restricted) {
            override fun valueEqualityForms(
                typeId: String, objectId: UUID, attributeId: String, form: String,
            ): List<EqualityForm> {
                seen += form
                return listOf(EqualityForm("k1", current))
            }
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 a), e) Der Worker liest mit und ohne Modell ausschließlich lesbare Formen
     * @spec SPEC-388 Nr. 1 Bindung der Engine unabhängig von der Autorisierung
     */
    @Test
    fun `der Vergleich ueber eine Relation braucht einen lesbaren Schluessel`() {
        keys.introduce(id, "k1", KeyPurpose.MAC, 256, now.minusSeconds(30))
        keys.retire(id, "k1", now.minusSeconds(20))
        keys.introduce(id, "k2", KeyPurpose.MAC, 256, now.minusSeconds(20))
        for (model in listOf(false, true)) {
            exercise(model, keys, source, JobOutcome.COMPLETED)
        }
        val destroyed = object : PseudonymKeyProvider by keys {
            override fun keys(tenantId: TenantId) = keys.keys(tenantId).map {
                if (it.keyId == "k1") it.copy(destroyedAt = now) else it
            }
        }
        for (model in listOf(false, true)) {
            exercise(model, destroyed, source, JobOutcome.RETRY)
        }
    }

    /** @spec SPEC-238 Nr. 1 T1 führt den Worker auch ohne Quelle zum Ergebnis */
    @Test
    fun `ein Token benoetigt allein die eigene Form`() {
        keys.introduce(id, "k2", KeyPurpose.MAC, 256, now.minusSeconds(20))
        exercise(false, keys, null, JobOutcome.COMPLETED)
    }

    /** @spec SPEC-388 Nr. 1 Genau eine Policy bestimmt die Autorisierung. */
    @Test
    fun `eigener Port und Modell gemeinsam scheitern vor der ersten Verbindung`() {
        assertThrows<IllegalArgumentException> {
            val registry = Basiskomposition.registry(listOf(AccessTypeModule()))
            Basiskomposition({ error("Verbindung") }, registry = registry, customPolicy = GrantPolicy(emptyList()))
        }
    }

    /**
     * @spec SPEC-428 Nr. 2 Die Aktivierungsarbeit der vollen Anwendung hängt am Worker und an der Bereitschaft
     * @spec LH-FA-03.a Nr. 4 Ein vor der Aktivierung angelegtes Objekt wird neu berechnet
     */
    @Test
    fun `der Worker der vollen Anwendung rechnet ein vor der Aktivierung angelegtes Objekt neu`() {
        keys.introduce(id, "k2", KeyPurpose.MAC, 256, now.minusSeconds(20))
        val registry = Basiskomposition.registry(listOf(TokenTypes), "referenzanwendung")
        val db = installation(Referenzschema.registry(registry))
        val app = Basiskomposition(
            db::open, registry = registry, clock = Clock { now }, identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(), identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1), pseudonymKeys = keys,
        )
        app.use {
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(id, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            app.allowlistPort.apply(TransactionScope.Tenant(id), freigabe.eintraege)
            val subject = seed(app, registry, token = true)
            val stand = submit(app, tenant, COMPARISON.toByteArray())
            app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            fun known() = app.unitOfWork.execute(TransactionScope.Tenant(id)) { tx ->
                PostgresRegisteredObjectStore(registry.snapshots).find(tx, id, "comparison", subject, false)
            }?.properties?.get("known")
            assertEquals(null, known())

            app.worker(threads = 1, idleWait = Duration.ofMillis(5)).start().use { worker ->
                val end = System.nanoTime() + Duration.ofSeconds(30).toNanos()
                while (known() == null) {
                    check(System.nanoTime() < end) { "Nicht neu berechnet: ${worker.lastFailure.get()}" }
                    Thread.onSpinWait()
                }
            }
            assertEquals(TypedValue.Bool(true), known())
        }
        val ended = assertThrows<BlfException> {
            app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(id))
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, ended.code)
    }

    private fun exercise(
        model: Boolean, keys: PseudonymKeyProvider, source: PolicyDataSource?, expected: JobOutcome,
    ) {
        val token = source == null
        val types = if (token) TokenTypes else CalculationTypes
        val modules = if (model) listOf(AccessTypeModule(), types) else listOf(types)
        val registry = Basiskomposition.registry(modules, "referenzanwendung")
        val db = installation(Referenzschema.registry(registry))
        val grants = Basiskomposition.GRANTS + listOf("object.create", "object.read").map {
            Grant("iam-admin", it, "comparison")
        }
        seen.clear()
        fun openApp() = Basiskomposition(
            db::open, grants, registry = registry, clock = Clock { now },
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(), identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1), pseudonymKeys = keys,
            policyDataSource = { source },
        )
        val subject = openApp().use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(TenantId(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            app.allowlistPort.apply(TransactionScope.Tenant(TenantId(tenant)), freigabe.eintraege)
            if (model) {
                val stand = submit(app, tenant, Basiskomposition.zugangsmodell())
                app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            }
            val stand = submit(app, tenant, COMPARISON.toByteArray())
            val local = seed(app, registry, token)
            app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(id))
            local
        }
        openApp().use { app ->
            val claimed = checkNotNull(app.recalculation.claim(id)).single { it.objectId == subject }
            assertEquals(1, claimed.attempts)
            assertEquals(expected, app.recalculation.process(claimed))
            val stored = app.unitOfWork.execute(TransactionScope.Tenant(id)) {
                checkNotNull(PostgresRegisteredObjectStore(registry.snapshots).find(it, id, "comparison", subject, false))
            }
            if (expected == JobOutcome.RETRY) {
                val job = app.unitOfWork.execute(TransactionScope.Tenant(id)) {
                    checkNotNull(PostgresRecalculationStore().find(it, id, claimed.jobId, false))
                }
                assertEquals(RecalculationStatus.PENDING to 1, job.status to job.attempts)
            }
            val answer = TypedValue.Bool(true).takeIf { expected == JobOutcome.COMPLETED }
            assertEquals(answer, stored.properties["known"])
            if (token) assertEquals(emptyList<String>(), seen)
            else assertEquals(setOf(current), seen.toSet())
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 a), d), e) Der Schritt wertet über dieselbe dekorierte Sicht mit und ohne Modell aus.
     * @spec SPEC-457 Nr. 1 und 2
     */
    @Test
    fun `Regel und Befehlsfeld lesen in der laufenden Komposition nur Formen lesbarer Schluessel`() {
        keys.introduce(id, "k1", KeyPurpose.MAC, 256, now.minusSeconds(30))
        keys.retire(id, "k1", now.minusSeconds(20))
        keys.introduce(id, "k2", KeyPurpose.MAC, 256, now.minusSeconds(20))
        var destroyed = false
        val stock = object : PseudonymKeyProvider by keys {
            override fun keys(tenantId: TenantId) = keys.keys(tenantId).map {
                if (destroyed && it.keyId == "k1") it.copy(destroyedAt = now) else it
            }
        }
        for (model in listOf(false, true)) {
            for (step in listOf("rule", "field")) {
                destroyed = true
                process(model, stock, step, StepOutcome.FAILED)
                destroyed = false
                process(model, stock, step, StepOutcome.STEPPED)
            }
        }
    }

    private fun process(model: Boolean, stock: PseudonymKeyProvider, step: String, expected: StepOutcome) {
        val modules = if (model) listOf(AccessTypeModule(), CalculationTypes) else listOf(CalculationTypes)
        val registry = Basiskomposition.registry(modules, "referenzanwendung")
        val db = installation(Referenzschema.registry(registry))
        val data = PostgresPolicyDataSource(registry.snapshots)
        val input = PolicyDataSource { tx, scope, restricted ->
            object : PolicyReadView by data.view(tx, scope, restricted) {
                override fun valueEqualityForms(
                    typeId: String, objectId: UUID, attributeId: String, form: String,
                ): List<EqualityForm> {
                    seen += form
                    return listOf(EqualityForm("k1", current))
                }
            }
        }
        Basiskomposition(
            db::open, registry = registry, clock = Clock { now },
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(), identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1), pseudonymKeys = stock,
            policyDataSource = { input },
        ).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(TenantId(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            app.allowlistPort.apply(TransactionScope.Tenant(id), freigabe.eintraege)
            if (model) {
                val stand = submit(app, tenant, Basiskomposition.zugangsmodell())
                app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            }
            val stand = submit(app, tenant, processPackage(step))
            val local = seed(app, registry, token = false)
            app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            app.unitOfWork.execute(TransactionScope.Tenant(id)) { tx ->
                val body = """{"aggregateVersion":1,"correlationId":"prozess",
                    "payload":{"typeId":"comparison","change":"CREATED"}}""".toByteArray()
                app.processes.start(tx, id, OutboxEntry(
                    UUID(0, 7), local, now, "ObjectChanged.v2", local.toString(), emptyMap(), null, body,
                    HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(body)),
                    CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
                ))
            }
            seen.clear()
            val claimed = app.processes.claim(id).single()
            assertEquals(step, claimed.currentStep)
            assertEquals(1L, claimed.stepAttempts)
            assertEquals(expected, app.processes.step(claimed), "$step $expected $model")
            val answer = app.unitOfWork.execute(TransactionScope.Tenant(id)) { tx ->
                checkNotNull(PostgresRegisteredObjectStore(registry.snapshots).find(
                    tx, id, "comparison", local, false,
                ))
            }
            assertEquals(if (step == "field" && expected == StepOutcome.STEPPED) 2L else 1L, answer.version)
            assertEquals(setOf(current), seen.toSet(), "$step $expected $model")
            assertEquals(0, seen.size % 2, "$step $expected $model")
        }
    }

    private fun processPackage(step: String): ByteArray {
        val equal = """{"op":"eq","args":[{"op":"attr","source":"resource","name":"secret"},
            {"op":"attr","source":"resource","name":"secret","path":["manager"]}]}"""
        val rule = """{"ruleId":"probe","typeId":"comparison","when":$equal,
            "effect":{"kind":"DECIDE","decision":"YES","explanation":"ok"}}"""
        val action = if (step == "rule") """{"stepId":"rule","type":"EVALUATE_RULE","ruleId":"probe"}"""
            else """{"stepId":"field","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                "objectId":{"op":"attr","source":"resource","name":"${'$'}id"},
                "typeId":{"op":"literal","type":"TEXT","value":"comparison"},"properties":{"answer":$equal}}}"""
        return """{"formatVersion":"1","packageId":"probe","version":"1","schemaRefs":["comparison"],
            "rules":[$rule],"processes":[{"id":"test","retryPolicy":{"maxAttempts":"1"},
            "trigger":{"eventType":"ObjectChanged.v2","typeId":"comparison","change":"CREATED"},
            "steps":[$action]}]}""".toByteArray()
    }

    /**
     * @spec SPEC-238 Nr. 1 a), e) Der Dekorator filtert die Formen eines vernichteten Schlüssels vor der Validierung
     * @spec SPEC-461 Nr. 3 a), b) Die Validierung prüft den Wert am Ende des Pfads
     */
    @Test
    fun `Validierungen lesen in der Komposition nur Formen lesbarer Schluessel`() {
        keys.introduce(id, "k1", KeyPurpose.MAC, 256, now.minusSeconds(30))
        keys.retire(id, "k1", now.minusSeconds(20))
        keys.introduce(id, "k2", KeyPurpose.MAC, 256, now.minusSeconds(20))
        for (model in listOf(false, true)) {
            validatePair(model, token = false, same = true, destroyed = true)
            validatePair(model, token = false, same = true)
            validatePair(model, token = false, same = false)
        }
    }

    /** @spec SPEC-238 Nr. 1 Zwei Token werden auch in einer Komposition ohne Formenquelle verglichen */
    @Test
    fun `Validierungen vergleichen die Token ohne Quelle oder Modell`() {
        keys.introduce(id, "k2", KeyPurpose.MAC, 256, now.minusSeconds(20))
        validatePair(model = false, token = true, same = true)
        validatePair(model = false, token = true, same = false)
    }

    private fun validatePair(model: Boolean, token: Boolean, same: Boolean, destroyed: Boolean = false) {
        val stock = object : PseudonymKeyProvider by keys {
            override fun keys(tenantId: TenantId) = keys.keys(tenantId).map {
                if (destroyed && it.keyId == "k1") it.copy(destroyedAt = now) else it
            }
        }
        val type = if (token) TokenTypes else CalculationTypes
        val modules = if (model) listOf(AccessTypeModule(), type) else listOf(type)
        val registry = Basiskomposition.registry(modules, "referenzanwendung")
        val db = installation(Referenzschema.registry(registry))
        val data = PostgresPolicyDataSource(registry.snapshots)
        val input = PolicyDataSource { tx, scope, restricted ->
            object : PolicyReadView by data.view(tx, scope, restricted) {
                override fun valueEqualityForms(
                    typeId: String, objectId: UUID, attributeId: String, form: String,
                ): List<EqualityForm> {
                    seen += form
                    return listOf(EqualityForm("k1", form))
                }
            }
        }
        Basiskomposition(
            db::open, registry = registry, clock = Clock { now },
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(), identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1), pseudonymKeys = stock,
            policyDataSource = { input.takeUnless { token } },
        ).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(id, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            app.allowlistPort.apply(TransactionScope.Tenant(id), freigabe.eintraege)
            if (model) {
                val stand = submit(app, tenant, Basiskomposition.zugangsmodell())
                app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            }
            val file = """{"formatVersion":"1","packageId":"check","version":"1","schemaRefs":["comparison"],
                "rules":[{"ruleId":"pair","typeId":"comparison","when":{"op":"eq","args":[
                  {"op":"attr","source":"resource","name":"secret"},
                  {"op":"attr","source":"resource","name":"secret","path":["manager"]}]},
                  "effect":{"kind":"REJECT","code":"Equal"}}]}""".toByteArray()
            val stand = submit(app, tenant, file)
            val local = seed(app, registry, token, same)
            app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            seen.clear()
            fun update() = applyAnswer(app, local)
            when {
                destroyed -> assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { update() }.code)
                same -> assertEquals(ErrorCode.VALIDATION_RULE_REJECTED.name,
                    assertThrows<CommandRejected> { update() }.reasonCode)
                else -> assertEquals(CommandResult.Outcome.APPLIED, update().outcome)
            }
            assertEquals(if (token) 0 else 2, seen.size)
            val stored = app.unitOfWork.execute(TransactionScope.Tenant(id)) {
                checkNotNull(PostgresRegisteredObjectStore(registry.snapshots).find(it, id, "comparison", local, false))
            }
            assertEquals(TypedValue.Bool(true).takeUnless { same }, stored.properties["answer"])
        }
    }

    private fun applyAnswer(app: Basiskomposition, local: UUID) =
        app.unitOfWork.execute(TransactionScope.Tenant(id)) { tx ->
            val handler = app.objectCommands().single { it.commandType == "UPDATE_OBJECT" }
            val command = ProcessCommandContext(id, ProcessRef("probe", "apply", "1"), UUID(0, 7),
                "change", "change", null, CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), "check", emptyList())
            handler.execute(tx, command, mapOf("typeId" to TypedValue.Text("comparison"),
                "objectId" to TypedValue.Text(local.toString()), "properties.answer" to TypedValue.Bool(true)))
        }

    private fun seed(app: Basiskomposition, registry: TypeRegistry, token: Boolean, same: Boolean = true): UUID {
        val snapshot = checkNotNull(registry.snapshot("comparison"))
        val local = UUID(0, 3)
        val manager = UUID(0, 4)
        val cause = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        app.unitOfWork.execute(TransactionScope.Tenant(id)) { tx ->
            val objects = PostgresRegisteredObjectStore(registry.snapshots)
            for (objectId in listOf(local, manager)) {
                val basis = if (token) "T1." + "A".repeat(43) else current
                val form = if (same || objectId == local) basis else basis.dropLast(1) + "E"
                val stored = ObjectInstance(id, objectId, "comparison", snapshot.version, 1, mapOf(
                    "secret" to PseudonymizedValue(form),
                ))
                objects.insert(tx, id, stored, emptyMap(), mapOf("secret" to cause, "\$id" to cause))
                objects.record(tx, id, "comparison", objectId, 1, ObjectVersionProvenance(
                    cause, ObjectVersionEvent(UUID(0, objectId.leastSignificantBits + 4), now, "prozess"),
                    changedAttributeIds = setOf("secret"),
                ))
            }
            app.relations.insert(tx, id, RelationInstance(id, UUID(0, 5), "manager", local, manager, 1), cause)
        }
        return local
    }

    private fun context(tenant: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant, identityId = null,
        permissions = setOf("iam-admin"), authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )

    private fun submit(app: Basiskomposition, tenant: String, file: ByteArray, approval: ByteArray = file) =
        app.rules.submit(context(tenant), file, freigabe.nachweis(TenantId(tenant), approval)).stand

    private fun installation(schema: PostgresSchemaFile) = TabellenDatenbank(schema.toByteArray()).also { database ->
        val manifest = checkNotNull(schema.replayInventory).manifest
        val digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(manifest.toByteArray()))
        database.open().use { connection ->
            connection.prepareStatement(
                "INSERT INTO blf_installation_replay_catalog (singleton, manifest, digest) VALUES (TRUE, ?, ?)",
            ).use {
                it.setString(1, manifest)
                it.setString(2, digest)
                it.executeUpdate()
            }
        }
    }
}

/** Setzt `known`, wenn das Geheimnis dem der Beziehung `manager` gleicht. */
private const val COMPARISON = """{"formatVersion":"1","packageId":"probe","version":"1","schemaRefs":["comparison"],
    "rules":[{"ruleId":"probe","typeId":"comparison","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
    "attributeId":"known","value":{"op":"eq","args":[{"op":"attr","source":"resource","name":"secret"},
    {"op":"attr","source":"resource","name":"secret","path":["manager"]}]}}}]}"""

private object CalculationTypes : TypeModuleProvider {
    override val types = listOf(Comparison::class.java)
}

private object TokenTypes : TypeModuleProvider {
    override val types = listOf(TokenComparison::class.java)
}

@ObjectType("comparison")
@Relation(id = "manager", target = "comparison", min = 0, max = 1)
private data class Comparison(
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val secret: String?,
    val answer: Boolean?,
    @Calculated val known: Boolean?,
)

@ObjectType("comparison")
@Relation(id = "manager", target = "comparison", min = 0, max = 1)
private data class TokenComparison(
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val secret: String?,
    val answer: Boolean?,
    @Calculated val known: Boolean?,
)
