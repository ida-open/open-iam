package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import java.nio.ByteBuffer
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der Quellwächter prüft den gesperrten Stand und verwendet die echte PostgreSQL-Tresorlesesicht. */
class SourcePseudonymEqualityDurchstichTest {
    private val now = Instant.parse("2099-12-11T00:00:00Z")
    private val tenant = TenantId("source-equality")
    private val identity = UUID(0, 1)
    private val scope = TransactionScope.Tenant(tenant)
    private val registry = Basiskomposition.registry(listOf(SourcePseudonymTypes), "referenzanwendung")
    private val store = PostgresRegisteredObjectStore(registry.snapshots)
    private val records = PostgresRecordStore()
    private val stock = RecordPseudonymKeyStore(PostgresRecordStore(javaClass.classLoader, listOf("blf-security")))
    private val lookups = PgLookupKeys().apply { register(tenant) }
    private val keys = SourceProbePseudonymKeys(tenant, now)
    private val caller = SecurityContext("operator", "USER", "https://idp.example", tenant.value, null,
        setOf("iam-admin"), now, UUID.randomUUID().toString())
    private val token = encoded(ByteArray(32) { 7 })
    private val prior = PseudonymizedValue(keys.deterministic(DETERMINISTIC, CLEAR_NFC))
    private val free = PseudonymizedValue(keys.deterministic(FREE, CLEAR_NFC))
    private val renewed = PseudonymizedValue(keys.deterministic(DETERMINISTIC, CLEAR_NFC, keys.currentId))
    private val renewedFree = PseudonymizedValue(keys.deterministic(FREE, CLEAR_NFC, keys.currentId))
    private val tokenized = PseudonymizedValue("T1.$token")
    private val applied = AppliedChanges()
    private val fields = mapOf(
        DETERMINISTIC to prior, FREE to free, TOKENIZED to tokenized, PLAIN to TypedValue.Text(PLAIN_ORIGINAL),
    )

    /**
     * Ein geführter Wert, auf denselben Klartext gesetzt, wird nach einem Schlüsselwechsel zugelassen und neu gebildet:
     * Objektzustand und `applied` tragen die Form des aktiven Schlüssels, mit einer Version und einem Audit.
     *
     * @spec SPEC-443 Nr. 3 und Nr. 4 Wiederholung eines geschützten Werts
     * @spec SPEC-356 Nr. 7 Gleicher oder geänderter geführter Wert am Objektport
     * @spec SPEC-366 Nr. 1 a)
     * @spec SPEC-235 Nr. 7 c)
     * @spec SPEC-441 Nr. 4 f) (5) Positionsmengen frischer Fremdschreibungen nach der Outbox-Bereinigung
     */
    @Test
    fun `geführte gleiche Klartexte tragen die Form des aktiven Schlüssels und belegen jede frische Schreibung`(
        @TempDir work: Path,
    ) {
        val url = installDerivedSchema("source_pseudonym_equality", Referenzschema.registry(registry), work)
        installVault(url)
        ArchivePostgresFixture(work.resolve("source-equality-archive")).use { archive ->
            val checked = archive.archive()
            val missing = assertThrows<InitializationFailed> {
                Basiskomposition({ error("Datenhaltung erreicht") }, registry = registry, identityLookupKeys = lookups,
                    identityDeletionArchive = checked, identityMarkArchive = checked)
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
            assertEquals("PseudonymKeyProvider", missing.port)
            Basiskomposition(
                { DriverManager.getConnection(url.substringBefore('?'), RUNTIME_ROLE, "") },
                registry = registry, clock = Clock { now }, identityLookupKeys = lookups,
                identityDeletionArchive = checked, identityMarkArchive = checked, pseudonymKeys = keys,
                furtherParticipants = listOf(applied),
            ).use { app ->
                seed(app)
                verifySourceWrites(app, url)
                verifyWrittenState(app, url)
                verifyRetainedReference(app)
                verifyCommittedPositions(app)
            }
        }
    }

    private fun verifySourceWrites(app: Basiskomposition, url: String) {
        fun change(commandId: String, attribute: String, text: String?, version: Long = 4) =
            app.commands.update(caller, ObjectUpdate(
                commandId, TYPE, identity, version, mapOf(attribute to text?.let { TypedValue.Text(it) }),
            ))
        assertEquals(2L, change("same-deterministic", DETERMINISTIC, CLEAR_DECOMPOSED, 1).version)
        val written = applied.objects.single()
        assertEquals(prior to renewed, written.before?.properties?.get(DETERMINISTIC) to
            written.after?.properties?.get(DETERMINISTIC))
        assertEquals(listOf("OBJECT_UPDATE"), auditActions(url))
        assertEquals(2L, change("same-deterministic", DETERMINISTIC, CLEAR_NFC, 1).version)
        assertEquals(3L, change("same-token", TOKENIZED, CLEAR_NFC, 2).version)
        assertEquals(3L, change("same-plain", PLAIN, PLAIN_ORIGINAL, 3).version)
        assertEquals(4L, change("not-led", FREE, CLEAR_NFC, 3).version)
        rejected(ErrorCode.COMMAND_ID_CONFLICT) { change("same-deterministic", DETERMINISTIC, DIFFERENT, 1) }
        rejected(ErrorCode.ATTRIBUTE_SOURCE_MANAGED) { change("different", DETERMINISTIC, DIFFERENT) }
        rejected(ErrorCode.ATTRIBUTE_SOURCE_MANAGED) { change("remove", TOKENIZED, null) }
        app.unitOfWork.execute(scope) { tx ->
            val missing = PseudonymKeyRecord("unavailable", KeyPurpose.MAC,
                activatedAt = now.minusSeconds(2), retiredAt = now, version = 1)
            assertTrue(stock.compareAndSetKey(tx, tenant, null, missing))
        }
        rejected(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) { change("missing-key", DETERMINISTIC, CLEAR_NFC) }
    }

    private fun auditActions(url: String): List<String> = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement("SELECT action FROM blf_audit WHERE tenant_id = ?").use { query ->
            query.setString(1, tenant.value)
            query.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    private fun verifyWrittenState(app: Basiskomposition, url: String) {
        app.unitOfWork.execute(scope) { tx ->
            val stored = checkNotNull(store.find(tx, tenant, TYPE, identity, forUpdate = false))
            assertEquals(4L, stored.version)
            assertTrue(stored.properties == fields + mapOf(DETERMINISTIC to renewed, FREE to renewedFree))
            assertEquals(listOf(1L, 2L, 3L, 4L), store.versions(tx, tenant, TYPE, identity).map { it.version })
            val entry = app.pseudonymVault.get(tx, tenant, AttributeContext(tenant, TYPE, TOKENIZED), token)
            assertEquals(4L to "seal", entry?.refCount to entry?.sealKeyId)
        }
        val unsafe = listOf(CLEAR_NFC, CLEAR_DECOMPOSED, DIFFERENT, prior.form, free.form, tokenized.form,
            renewed.form, renewedFree.form)
        DriverManager.getConnection(url).use { connection ->
            val sql = "SELECT reason_code, row_to_json(entry)::text FROM blf_audit AS entry WHERE tenant_id = ?"
            connection.prepareStatement(sql).use { query ->
                query.setString(1, tenant.value)
                query.executeQuery().use { rows ->
                    val reasons = buildList {
                        while (rows.next()) {
                            add(rows.getString(1))
                            val record = rows.getString(2)
                            assertFalse(unsafe.any(record::contains))
                        }
                    }
                    assertEquals(2, reasons.count { it == ErrorCode.ATTRIBUTE_SOURCE_MANAGED.name })
                    assertFalse(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE.name in reasons)
                }
            }
        }
    }

    private fun verifyRetainedReference(app: Basiskomposition) {
        val update = ObjectUpdate("plain-change", TYPE, identity, 4, mapOf(PLAIN to TypedValue.Text(PLAIN_CHANGED)))
        assertEquals(5L, app.commands.update(caller, update).version)
        assertEquals(5L, app.commands.update(caller, update).version)
        app.unitOfWork.execute(scope) { tx ->
            val versions = store.versions(tx, tenant, TYPE, identity)
            assertEquals(listOf(1L, 2L, 3L, 4L, 5L), versions.map { it.version })
            assertTrue(versions.all { it.properties[TOKENIZED] == tokenized })
            val entry = app.pseudonymVault.get(tx, tenant, AttributeContext(tenant, TYPE, TOKENIZED), token)
            assertEquals(5L, entry?.refCount)
        }
    }

    private fun verifyCommittedPositions(app: Basiskomposition) {
        val outbox = PostgresOutboxStore()
        val eventIds = app.unitOfWork.execute(scope) { tx ->
            val events = outbox.unsent(tx, tenant, null, 20).filter {
                it.type == "ObjectChanged.v2" && it.aggregateId == identity
            }
            assertEquals(4, events.size)
            events.forEach { assertTrue(outbox.markSent(tx, tenant, it.eventId, now)) }
            assertEquals(4, outbox.purgeSent(tx, tenant, now.plusSeconds(1), 20))
            events.map { it.eventId }.toSet()
        }
        app.unitOfWork.execute(scope) { tx ->
            val history = store.read(tx, tenant, TYPE, identity, 2, 5)
            assertEquals(listOf(setOf(DETERMINISTIC), setOf(TOKENIZED), setOf(FREE), setOf(PLAIN)),
                history.map { it.provenance?.changedAttributeIds })
            assertTrue(history.all {
                it.instance.properties[DETERMINISTIC] == renewed && it.provenance?.processWrite == null
            })
            assertEquals(eventIds, history.map { it.provenance?.objectEvent?.eventId }.toSet())
            assertTrue(eventIds.all { outbox.trace(tx, tenant, it) == null })
        }
    }

    private fun seed(app: Basiskomposition) {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        app.unitOfWork.execute(scope) { tx ->
            val previous = PseudonymKeyRecord(keys.previousId, KeyPurpose.MAC,
                activatedAt = now.minusSeconds(1), retiredAt = now, version = 1)
            assertTrue(stock.compareAndSetKey(tx, tenant, null, previous))
            records.insert(tx, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            records.insert(tx, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to TypedValue.Text("UTC"))))
            val snapshot = checkNotNull(registry.snapshot(TYPE))
            store.insertFixture(tx, tenant, ObjectInstance(tenant, identity, TYPE, snapshot.version, 1, fields), mapOf(
                DETERMINISTIC to listOf(EqualityForm(keys.previousId, prior.form)),
                FREE to listOf(EqualityForm(keys.previousId, free.form)),
            ))
            val attribute = AttributeContext(tenant, TYPE, TOKENIZED)
            app.pseudonymVault.insert(tx, tenant, VaultEntry(attribute, token,
                listOf(VaultLookup(keys.previousId, keys.lookup(TOKENIZED, CLEAR_NFC))), "seed-seal", ByteArray(32), 1))
            insertActiveLifecycle(tx, tenant, identity, now)
            bindSource(tx)
        }
    }

    private fun bindSource(tx: Transaction) {
        val source = RecordValue.Uuid(UUID(0, 20))
        val initial = TypedValue.Integer(1)
        records.insert(tx, tenant, "iam_source_revision", Record(mapOf("revision" to initial)))
        records.insert(tx, tenant, "iam_source", Record(mapOf(
            "source_id" to source, "state" to TypedValue.Text("ACTIVE"), "version" to initial, "effective_version" to initial,
        )))
        records.insert(tx, tenant, "iam_source_configuration", Record(mapOf(
            "source_id" to source, "config_version" to initial,
            "columns" to RecordValue.Json(CanonicalJson.write(listOf(DETERMINISTIC, TOKENIZED).map { attribute ->
                mapOf("column" to attribute, "attributeId" to attribute, "led" to true)
            })),
        )))
        records.insert(tx, tenant, "iam_source_link", Record(mapOf(
            "source_id" to source, "link_id" to RecordValue.Uuid(UUID(0, 21)),
            "identity_id" to RecordValue.Uuid(identity), "key_id" to TypedValue.Text("active"),
            "correlation_mac" to TypedValue.Text("0".repeat(43)), "version" to initial,
        )))
    }

    private fun installVault(url: String) {
        DriverManager.getConnection(url).use { admin ->
            admin.createStatement().use { sql ->
                sql.execute("CREATE ROLE $VAULT_OWNER NOLOGIN; CREATE ROLE $RUNTIME_ROLE LOGIN")
                sql.execute(PostgresVaultSetup.sql(VAULT_OWNER, RUNTIME_ROLE))
                sql.execute("GRANT USAGE ON SCHEMA public TO $RUNTIME_ROLE")
                sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO $RUNTIME_ROLE")
            }
        }
    }

    private fun rejected(code: ErrorCode, operation: () -> Unit) {
        val failure = assertThrows<BlfException>(operation)
        assertEquals(code, failure.code)
        val message = failure.message.orEmpty()
        assertFalse(listOf(CLEAR_NFC, CLEAR_DECOMPOSED, DIFFERENT, prior.form, free.form, tokenized.form)
            .any(message::contains))
    }

    /** Alle Objektänderungen, die ein Teilnehmer über `applied` erhält. */
    private class AppliedChanges : MutationParticipant {
        val objects = mutableListOf<PlannedObjectChange>()
        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit
        override fun applied(
            tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String,
        ) {
            objects += change.objects
        }
    }

    private companion object {
        const val TYPE = "identity"
        const val DETERMINISTIC = "x_managed_deterministic"
        const val TOKENIZED = "x_managed_token"
        const val FREE = "x_free_pseudonym"
        const val PLAIN = "x_plain"
        const val PLAIN_ORIGINAL = "Initialzustand"
        const val PLAIN_CHANGED = "Geänderter Zustand"
        const val CLEAR_NFC = "Å-Wert"
        const val CLEAR_DECOMPOSED = "A\u030a-Wert"
        const val DIFFERENT = "Anderer Wert"
        const val VAULT_OWNER = "source_equality_vault_owner"
        const val RUNTIME_ROLE = "source_equality_app"
    }
}

@ExtendsType("identity")
private data class SourcePseudonymFields(
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val x_managed_deterministic: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val x_managed_token: String?,
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val x_free_pseudonym: String?,
    val x_plain: String?,
)

private object SourcePseudonymTypes : TypeModuleProvider {
    override val types = listOf(SourcePseudonymFields::class.java)
}

internal class SourceProbePseudonymKeys(private val tenant: TenantId, now: Instant) : PseudonymKeyProvider {
    private val previous = PseudonymKeyState("previous", KeyPurpose.MAC, 256, now.minusSeconds(1), retiredAt = now)
    private val active = PseudonymKeyState("current", KeyPurpose.MAC, 256, now)
    val previousId: String get() = previous.keyId
    val currentId: String get() = active.keyId
    private val sealing = PseudonymKeyState("seal", KeyPurpose.VAULT, 256, now.minusSeconds(1))

    override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
        check(tenantId == tenant)
        return listOf(previous, active, sealing)
    }

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
        check(tenantId == tenant)
        return if (purpose == KeyPurpose.MAC) active.keyId else sealing.keyId
    }

    override fun keyState(tenantId: TenantId, keyId: String) = keys(tenantId).single { it.keyId == keyId }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        val key = keyState(tenantId, keyId)
        val seed = if (key == previous) 4.toByte() else 8.toByte()
        return Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(ByteArray(32) { seed }, "HmacSHA256"))
        }.doFinal(input)
    }

    fun deterministic(attribute: String, clear: String, keyId: String = previousId) =
        "D1.$keyId.${encoded(form("D", attribute, clear, keyId))}"

    fun lookup(attribute: String, clear: String) = form("L", attribute, clear, previousId)

    private fun form(label: String, attribute: String, clear: String, keyId: String): ByteArray {
        val fields = listOf("open-iam/pseudonym/v1", label, tenant.value, "identity", attribute, clear)
            .map { it.toByteArray(Charsets.UTF_8) }
        val bytes = ByteBuffer.allocate(fields.sumOf { it.size + Int.SIZE_BYTES })
        fields.forEach { field ->
            bytes.putInt(field.size)
            bytes.put(field)
        }
        return mac(tenant, keyId, bytes.array())
    }

    override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray =
        if (keyId == sealing.keyId) ByteArray(32) else error("Ablage allein unter dem Siegelschlüssel")
    override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) = error("keine Öffnung")
    override fun randomBytes(n: Int) = error("kein Zufall erforderlich")
    override fun destroyKeys(tenantId: TenantId) = error("keine Vernichtung")
}

private fun encoded(bytes: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
