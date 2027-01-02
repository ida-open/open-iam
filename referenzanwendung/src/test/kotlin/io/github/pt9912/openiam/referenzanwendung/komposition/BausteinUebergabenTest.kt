package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.Freigabe
import io.github.pt9912.openiam.referenzanwendung.ModulstartDatenbank
import io.github.pt9912.openiam.referenzanwendung.Referenzschema
import io.github.pt9912.openiam.referenzanwendung.RuntimeBinding
import io.github.pt9912.openiam.referenzanwendung.TabellenDatenbank
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Angaben an die volle Anwendung, die erst in der Datenhaltung oder im Regelkatalog wirken. Jeder Fall stellt einen Wert
 * ein, der von der Vorgabe abweicht, und liest seine Wirkung an einem Port. Die Bestände liegen im Speicher.
 */
class BausteinUebergabenTest {
    private val tenant = TransactionScope.Tenant(TenantId("uebergaben"))
    private val signing = Freigabe()

    /** @spec SPEC-185 Anm. 2 Ein unversionierter Beleg lädt allein mit den Altschlüsseln seiner Unterschrift. */
    @Test
    fun `die Altschlüssel der Anwendung laden einen unversionierten Beleg`() {
        val database = database()
        val stand = app(database).use { app ->
            prepare(app)
            submit(app).also {
                app.rules.activate(caller(), it.packageId, it.version, it.digest)
                unversioned(app, it)
            }
        }

        app(database, legacy = signing.eintraege).use { assertEquals(stand, load(it, stand)) }
        app(database).use { app ->
            assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { load(app, stand) }
        }
    }

    /**
     * Ohne eigene Registry zielt ein Regelpaket allein auf `identity`, obwohl die Anwendung auch `org_unit` führt. Die
     * Wirkung ist `DECIDE`, weil die Regelprüfung `REJECT` auf einem verwalteten Typ immer abweist. Dem Schema fehlt
     * `blf_deletion_log`: Ohne Registry liest die Anwendung kein Löschprotokoll und startet mit dieser Tabelle nicht.
     */
    @Test
    fun `ohne übergebene Registry weist der Katalog ein Regelpaket auf org_unit ab`() {
        val file = """{"formatVersion":"1","packageId":"einheit","version":"1","schemaRefs":["org_unit"],"rules":[
            {"ruleId":"sitz","typeId":"org_unit","effect":{"kind":"DECIDE","decision":"SITZ","explanation":"Sitz"}}]}"""
            .toByteArray()
        val schema = Referenzschema.registry(Referenzwerte.registry()).toByteArray().decodeToString()
            .replace(Regex("(?m)^  blf_deletion_log:\n(?:    .*\n)+"), "").encodeToByteArray()
        app(TabellenDatenbank(schema), registry = null).use { app ->
            prepare(app)
            submit(app)
            assertCode(ErrorCode.RULE_PACKAGE_REJECTED) { submit(app, file) }
        }
        app(database()).use { app ->
            prepare(app)
            assertEquals("einheit", submit(app, file).packageId)
        }
    }

    @Test
    fun `die Registry der Anwendung beantwortet die Schemaabfrage`() {
        val registry = Referenzwerte.registry(listOf(ProbeTypes), "referenzanwendung")
        app(database(registry), registry, listOf(Grant("iam-admin", "schema.read", typeId = null))).use { app ->
            prepare(app)
            assertEquals(registry.snapshot("uebergabe"), app.schemaQueries.getType(caller(), "uebergabe"))
        }
    }

    @Test
    fun `die Berechtigungen der Anwendung entscheiden über die Übergabe eines Regelpakets`() {
        app(database(), grants = emptyList()).use { app ->
            prepare(app)
            assertCode(ErrorCode.ACCESS_DENIED) { submit(app) }
        }
    }

    /** @spec SPEC-428 Nr. 2 Vor dem Start, nach fehlgeschlagenem Start und nach dem Schließen */
    @Test
    fun `die Laufzeit der Anwendung antwortet allein zwischen Start und Ende und bindet einmal`() {
        val caller = caller()
        fun ask(port: RuntimeBinding) =
            port.analyzeDependencies(caller, DependencyRequest(tenant.tenantId, caller.correlationId))
        val failed = RuntimeBinding()
        assertThrows<InitializationFailed> { Basiskomposition({ error("kein Zugriff") }, runtime = failed) }
        assertCode(ErrorCode.NOT_INITIALIZED) { ask(failed) }
        val port = RuntimeBinding()
        app(database(), runtime = port).use { app ->
            prepare(app)
            assertCode(ErrorCode.ACCESS_DENIED) { ask(port) }
        }
        assertCode(ErrorCode.NOT_INITIALIZED) { ask(port) }
        for (bound in listOf(failed, port)) {
            assertThrows<IllegalStateException> { Basiskomposition({ error("Datenzugriff") }, runtime = bound) }
        }
    }

    /** @spec SPEC-042 h) Katalog und Schemaabfrage nehmen die Kennung in der Form der Installation an. */
    @Test
    fun `die Form der Korrelationskennung gilt für Katalog und Schemaabfrage`() {
        val grants = PACKAGE_GRANTS + Grant("iam-admin", "schema.read", typeId = null)
        app(database(), grants = grants, tokenLength = "40").use { app ->
            prepare(app)
            assertEquals("anzeigename", submit(app, correlationId = "antrag-7").packageId)
            assertEquals("identity", app.schemaQueries.getType(caller("antrag-8"), "identity")?.typeId)
        }
    }

    @Test
    fun `die größte Ausdruckstiefe der Anwendung begrenzt ein übergebenes Regelpaket`() {
        app(database(), limits = EngineLimits(maxDepth = 1)).use { app ->
            prepare(app)
            assertCode(ErrorCode.RULE_PACKAGE_REJECTED) { submit(app) }
        }
    }

    /** @spec SPEC-336 Nr. 3 Das Ereignis der Installation nennt ihre Kennung und die Zeit der gestellten Uhr. */
    @Test
    fun `Kennung und Uhr der Anwendung stehen im Ereignis der Schlüsselübernahme`() {
        app(database(), installationId = "werk-9").use { app ->
            app.allowlistPort.apply(TransactionScope.Installation, signing.eintraege)
            val event = app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.auditChain.records(tx, TransactionScope.Installation, null, 100).map { it.event.draft }
                    .single { it.action == "ALLOWLIST_CHANGE" }
            }
            assertEquals(listOf("werk-9", "werk-9", NOW),
                listOf(event.installationId, event.objectRef.id, event.occurredAt))
        }
    }

    private fun app(
        database: TabellenDatenbank,
        registry: TypeRegistry? = Referenzwerte.registry(),
        grants: Collection<Grant> = PACKAGE_GRANTS,
        legacy: List<AllowlistEntry> = emptyList(),
        limits: EngineLimits = EngineLimits(),
        tokenLength: String? = null,
        installationId: String? = null,
        runtime: RuntimeBinding = RuntimeBinding(),
    ) = Basiskomposition(
        database::open, grants, registry = registry, clock = Clock { NOW }, allowlist = { legacy },
        engineLimits = limits, correlationIdTokenMaxLength = tokenLength, installationId = installationId,
        persistence = PersistenceSettings(connections = 1), identityLookupKeys = ModulstartDatenbank.lookupKeys,
        identityDeletionArchive = ModulstartDatenbank.archive(), identityMarkArchive = ModulstartDatenbank.archive(),
        runtime = runtime,
    )

    private fun database(registry: TypeRegistry = Referenzwerte.registry()) =
        TabellenDatenbank(Referenzschema.registry(registry).toByteArray())

    private fun prepare(app: Basiskomposition) {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant.tenantId, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(tenant, signing.eintraege)
    }

    private fun submit(
        app: Basiskomposition, file: ByteArray = Referenzwerte.anzeigename(),
        correlationId: String = UUID.randomUUID().toString(),
    ): RuleStand = app.rules.submit(caller(correlationId), file, signing.nachweis(tenant.tenantId, file)).stand

    private fun load(app: Basiskomposition, stand: RuleStand): RuleStand = app.unitOfWork.execute(tenant) { tx ->
        val catalog = app.rules as CatalogView
        checkNotNull(catalog.standContent(tx, tenant.tenantId, stand.packageId, stand.version)).stand
    }

    /** Nimmt den Unterschriften des Belegs zu [stand] die Version der Schlüsselliste. */
    private fun unversioned(app: Basiskomposition, stand: RuleStand) = app.unitOfWork.execute(tenant) { tx ->
        val records = PostgresRecordStore()
        val key = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
        val row = checkNotNull(records.get(tx, tenant.tenantId, RECEIPTS, key, LockMode.EXCLUSIVE))
        val stored = row.fields.getValue("signatures") as TypedValue.Text
        val receipt = (JsonReader.read(stored.value) as Map<*, *>).entries.associate { it.key as String to it.value }
        val signatures = (receipt["signatures"] as List<*>).map { signature ->
            (signature as Map<*, *>).entries.associate { it.key as String to it.value } - "allowlistVersion"
        }
        val changed = TypedValue.Text(CanonicalJson.write(receipt + ("signatures" to signatures)))
        check(records.update(tx, tenant.tenantId, RECEIPTS, key,
            Record(mapOf("signatures" to stored)), Record(mapOf("signatures" to changed))))
    }

    private fun caller(correlationId: String = UUID.randomUUID().toString()) = SecurityContext(
        principalId = "admin", principalType = "USER", issuer = "https://idp.example",
        tenantId = tenant.tenantId.value, identityId = null, permissions = setOf("iam-admin"),
        authenticatedAt = NOW, correlationId = correlationId,
    )

    private fun assertCode(code: ErrorCode, work: () -> Any?) {
        assertEquals(code, assertThrows<BlfException> { work() }.code)
    }

    private companion object {
        const val RECEIPTS = "blf_rule_package_receipt"

        /** `iam-admin` übergibt und aktiviert Regelpakete. */
        val PACKAGE_GRANTS =
            listOf("rulepackage.submit", "rulepackage.activate").map { Grant("iam-admin", it, typeId = null) }
        val NOW: Instant = Instant.parse("2026-12-08T12:00:00Z")
    }
}

private object ProbeTypes : TypeModuleProvider {
    override val types = listOf(Uebergabe::class.java)
}

@ObjectType("uebergabe")
private data class Uebergabe(val name: String?)
