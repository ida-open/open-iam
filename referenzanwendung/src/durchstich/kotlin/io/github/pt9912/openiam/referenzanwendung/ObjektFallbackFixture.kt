package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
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
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.iam.types.access.Role
import java.nio.ByteBuffer
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Aufbau der Fallback-Probe mit `UPDATE_OBJECT` (SPEC-401 Nr. 4 d) und h)) in einem Mandanten [name] der Datenbank [url],
 * die [install] vorbereitet hat. Die Prüfidentität führt [NAME] und das tokenisierte [SECRET] und zeigt über [LINK] auf
 * eine Identität. Das Modell erlaubt jedem das Schreiben am Subjekt und das Lesen eines Prüfobjekts, dessen [LINK] auf
 * die Identität des Handelnden zeigt und dessen [NAME] [OPEN] ist. Der Prozess [DEFINITION] setzt bei jeder Änderung eines
 * Subjekts am Prüfobjekt aus dessen `x_target` [NAME] auf [OPEN] und [SECRET] auf den gespeicherten Klartext [CLEAR].
 *
 * Die Identität [own] ist die des Principals von [operatorContext]; [otherContext] hat keine Identität. [probeOther]
 * zeigt auf die Identität [delegate], [probeOwn] auf [own]; beide tragen [NAME] [CLOSED] und ein eigenes Token mit
 * Referenzzahl 1, [probeOther] zum Klartext [CLEAR], [probeOwn] zu [CLEAR_OWN]: Ein Klartext hat im Mandanten ein Token.
 * Die Beziehung [SHARE] eines Subjekts gibt der Identität an ihrem Ende das Löschen des Subjekts.
 * Subjekt und Identitäten legt der Principal von [otherContext] an. [paket] ersetzt das Paket des Prozesses; ist es
 * `null`, aktiviert der Fall seines mit [activate]. Die Uhr steht.
 */
internal class ObjektFallbackFixture(
    private val url: String,
    name: String,
    private val archive: PostgresArchive,
    paket: String? = PACKAGE,
    aufbau: Bauart? = null,
) : AutoCloseable {
    val tenant = TenantId(name)
    private val scope = TransactionScope.Tenant(tenant)
    private val now = Instant.parse("2099-01-01T00:00:00Z")
    private val lookup = PgLookupKeys()
    private val signing = Freigabe()
    private val records = PostgresRecordStore()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val keys = FallbackKeys(now)
    private val keyStock = RecordPseudonymKeyStore(PostgresRecordStore(javaClass.classLoader, listOf("blf-security")))
    private val operator = Actor("https://idp.example", "operator")

    val operatorContext = context(operator)

    /** Ein Principal ohne Zuordnung zu einer Identität. */
    val otherContext = context(Actor("https://idp.example", "zweiter"))

    private val basis = Grundlage(
        { DriverManager.getConnection(url.substringBefore('?'), RUNTIME_ROLE, "") }, registry,
        clock = Clock { now }, tenantModel = true, pseudonymKeys = keys,
    )
    val app = aufbau.start(basis) {
        Basiskomposition(
            basis.connections, basis.grants, basis.clock, registry = basis.registry, identityLookupKeys = lookup,
            identityDeletionArchive = archive, identityMarkArchive = archive, pseudonymKeys = basis.pseudonymKeys,
        )
    }
    val own: UUID
    val delegate: UUID
    val subject: UUID
    val probeOther: UUID
    val probeOwn: UUID

    init {
        seed()
        app.allowlistPort.apply(scope, signing.eintraege)
        activate(model())
        paket?.let { activate(it.toByteArray()) }
        own = linkOperator(create("eigen"))
        delegate = create("delegat")
        subject = createSubject("subjekt")
        probeOther = probe(delegate, TOKEN_OTHER, CLEAR)
        app.unitOfWork.execute(scope) { bindSource(it, probeOther) }
        probeOwn = probe(own, TOKEN_OWN, CLEAR_OWN)
    }

    private fun context(actor: Actor) = SecurityContext(actor.principalId, "USER", actor.issuer, tenant.value, null,
        setOf("iam-admin"), now, UUID.randomUUID().toString())

    private fun seed() {
        lookup.register(tenant)
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        app.unitOfWork.execute(scope) { tx ->
            records.insert(tx, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            records.insert(tx, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to text("UTC"))))
            val previous = PseudonymKeyRecord(FallbackKeys.PREVIOUS, KeyPurpose.MAC,
                activatedAt = now.minusSeconds(1), retiredAt = now, version = 1)
            check(keyStock.compareAndSetKey(tx, tenant, null, previous))
        }
    }

    /** Ordnet den Principal von [operatorContext] der Identität [own] zu. */
    private fun linkOperator(own: UUID): UUID {
        app.unitOfWork.execute(scope) { tx ->
            records.insert(tx, tenant, "iam_principal_link", Record(PrincipalPair.records(operator).fields + mapOf(
                "link_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(own),
                "version" to TypedValue.Integer(1), "key_id" to text("active"),
                "principal_key" to text(lookup.digest(tenant, operator, "active")),
            )))
        }
        return own
    }

    /** Legt eine Identität an, deren [NAME] gleich [command] ist. */
    fun create(command: String): UUID =
        app.commands.create(otherContext, ObjectCreation(command, "identity", mapOf("x_department" to text(command))))
            .objectId

    /** Legt ein Subjekt mit dem Text [label] an. */
    fun createSubject(label: String): UUID = app.commands.create(otherContext,
        ObjectCreation("subjekt-$label", SUBJECT_TYPE, mapOf("x_label" to text(label)))).objectId

    /** Setzt [NAME] von [identity] auf [value]; [context] ist der Aufrufer, hier mit [RENAME]. */
    fun rename(context: SecurityContext, identity: UUID, value: String) {
        val version = app.unitOfWork.execute(scope) { tx ->
            checkNotNull(objects.find(tx, tenant, TYPE, identity, forUpdate = false)).version
        }
        app.commands.update(context.copy(permissions = context.permissions + RENAME),
            ObjectUpdate("name-$value", TYPE, identity, version, mapOf(NAME to text(value))))
    }

    /**
     * Prüfobjekt mit [NAME] [CLOSED], [SECRET] als Token [token] samt Tresoreintrag zum Klartext [clear] und [LINK] auf
     * [identity].
     */
    private fun probe(identity: UUID, token: String, clear: String): UUID = app.unitOfWork.execute(scope) { tx ->
        val id = UUID.randomUUID()
        val version = checkNotNull(registry.snapshot(TYPE)).version
        objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, TYPE, version, 1, mapOf(
            NAME to text(CLOSED), SECRET to PseudonymizedValue("T1.$token"),
        )))
        insertActiveLifecycle(tx, tenant, id, now)
        val attribute = AttributeContext(tenant, TYPE, SECRET)
        app.pseudonymVault.insert(tx, tenant, VaultEntry(attribute, token,
            listOf(VaultLookup(FallbackKeys.PREVIOUS, keys.lookup(tenant, TYPE, SECRET, clear))), FallbackKeys.SEAL,
            ByteArray(32), 1))
        app.relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), LINK, id, identity, 1), fixtureOperationCauses)
        id
    }

    private fun bindSource(tx: Transaction, id: UUID) {
        val source = RecordValue.Uuid(UUID.randomUUID())
        val revision = TypedValue.Integer(1)
        records.insert(tx, tenant, "iam_source_revision", Record(mapOf("revision" to revision)))
        records.insert(tx, tenant, "iam_source", Record(mapOf(
            "source_id" to source, "state" to text("ACTIVE"), "version" to revision, "effective_version" to revision,
        )))
        records.insert(tx, tenant, "iam_source_configuration", Record(mapOf(
            "source_id" to source, "config_version" to revision,
            "columns" to RecordValue.Json(CanonicalJson.write(listOf(mapOf(
                "column" to SECRET, "attributeId" to SECRET, "led" to true,
            )))),
        )))
        records.insert(tx, tenant, "iam_source_link", Record(mapOf(
            "source_id" to source, "link_id" to RecordValue.Uuid(UUID.randomUUID()),
            "identity_id" to RecordValue.Uuid(id), "key_id" to text("active"),
            "correlation_mac" to text("0".repeat(43)), "version" to revision,
        )))
    }

    /** Reicht das Regelpaket [bytes] ein und aktiviert es. */
    fun activate(bytes: ByteArray) {
        val stand = app.rules.submit(operatorContext, bytes, signing.nachweis(tenant, bytes)).stand
        app.rules.activate(operatorContext, stand.packageId, stand.version, stand.digest)
    }

    /** Setzt `x_target` von [subject] auf [probe]; [context] ist der auslösende Principal. */
    fun target(context: SecurityContext, probe: UUID, command: String) {
        val version = app.unitOfWork.execute(scope) { tx ->
            checkNotNull(objects.find(tx, tenant, SUBJECT_TYPE, subject, forUpdate = false)).version
        }
        app.commands.update(context, ObjectUpdate(command, SUBJECT_TYPE, subject, version,
            mapOf("x_target" to text(probe.toString()))))
    }

    /** Die laufenden Instanzen [DEFINITION] zu [subject], geordnet nach der Version ihres Ereignisses. */
    fun running(): List<UUID> =
        query("SELECT instance_id FROM blf_process_instance WHERE tenant_id = ? AND definition_id = '$DEFINITION' " +
            "AND subject_id = '$subject' AND status = 'RUNNING' ORDER BY trigger_object_version") {
            UUID.fromString(it.getString(1))
        }

    /** Verschiebt den nächsten Schritt der laufenden Instanz [instance] um eine halbe Stunde. */
    fun postpone(instance: UUID) {
        app.unitOfWork.execute(scope) { tx ->
            check(records.update(tx, tenant, "blf_process_instance", listOf(RecordValue.Uuid(instance)),
                Record(mapOf("status" to text("RUNNING"))),
                Record(mapOf("next_run_at" to RecordValue.DateTime(now.plus(Duration.ofMinutes(30))))))) {
                "Instanz läuft nicht"
            }
        }
    }

    /** Führt fällige Schritte aus, bis keiner mehr fällig ist. */
    fun drain() {
        repeat(DRAIN_LIMIT) {
            if (app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed == 0) return
        }
        error("Schritte enden nicht")
    }

    /** Status und gescheiterte Versuche der Instanz [instance]. */
    fun instanceAttempts(instance: UUID): Pair<String, Long> =
        query("SELECT status, step_attempts FROM blf_process_instance WHERE tenant_id = ? " +
            "AND instance_id = '$instance'") { it.getString(1) to it.getLong(2) }.single()

    /** Ziele der Beziehung [SHARE] von [source]. */
    fun shares(source: UUID): List<UUID> =
        query("SELECT target_id FROM rel_$SHARE WHERE tenant_id = ? AND source_id = '$source'") {
            UUID.fromString(it.getString(1))
        }

    /** Ereignisse der Befehle des Prozesses in der Reihenfolge der Kette. */
    fun processAudits(): List<AuditEventDraft> = app.unitOfWork.execute(scope) { tx ->
        app.auditChain.records(tx, scope, null, 1_000).map { it.event.draft }.filter {
            it.actor.principalId == "process" && it.action in setOf("OBJECT_UPDATE", "RELATION_CREATE")
        }
    }

    fun instanceStatus(instance: UUID): String =
        query("SELECT status FROM blf_process_instance WHERE tenant_id = ? AND instance_id = '$instance'") {
            it.getString(1)
        }.single()

    /** Ausgang und Grund der Audit-Ereignisse [action] des Mandanten, nach `sequence`. */
    fun audits(action: String): List<Pair<String, String?>> =
        query("SELECT outcome, reason_code FROM blf_audit WHERE tenant_id = ? AND action = '$action' " +
            "ORDER BY sequence") { it.getString(1) to it.getString(2) }

    /** Payloads der Audit-Ereignisse [action] des Mandanten, nach `sequence`. */
    fun payloads(action: String): List<String?> =
        query("SELECT payload FROM blf_audit WHERE tenant_id = ? AND action = '$action' ORDER BY sequence") {
            it.getString(1)
        }

    /** Stand des Rechtezählers des Mandanten. */
    fun rights(): Long = query("SELECT revision FROM blf_policy_revision WHERE tenant_id = ?") { it.getLong(1) }.single()

    /** Zahl der Einträge der Outbox des Mandanten. */
    fun outboxSize(): Int = query("SELECT count(*) FROM blf_outbox WHERE tenant_id = ?") { it.getInt(1) }.single()

    /** Version, [NAME], gespeicherte Form von [SECRET] und Referenzzahl des Tokens [token] am Prüfobjekt [probe]. */
    fun probeState(probe: UUID, token: String): ProbeState = app.unitOfWork.execute(scope) { tx ->
        val stored = checkNotNull(objects.find(tx, tenant, TYPE, probe, forUpdate = false))
        val entry = app.pseudonymVault.get(tx, tenant, AttributeContext(tenant, TYPE, SECRET), token)
        ProbeState(stored.version, stored.properties[NAME], stored.properties[SECRET], entry?.refCount)
    }

    private fun <T> query(sql: String, read: (java.sql.ResultSet) -> T): List<T> = connect().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    private fun connect() = DriverManager.getConnection(url)

    override fun close() = app.close()

    data class ProbeState(val version: Long, val name: ObjectValue?, val secret: ObjectValue?, val refCount: Long?)

    companion object {
        const val SUBJECT_TYPE = "standwahl_subjekt"
        const val TYPE = "identity"
        const val NAME = "x_department"
        const val LINK = "identity_manager"
        const val SECRET = "x_secret"

        /** Beziehung eines Subjekts zur Identität, die es nach dem Modell löschen darf. */
        const val SHARE = "standwahl_freigabe"
        const val DEFINITION = "objekt_fallback"
        const val OPEN = "offen"

        /** Angabe in `call.permissions`, mit der ein Aufrufer Identitäten zum Umbenennen liest. */
        const val RENAME = "umbenennen"
        const val CLOSED = "zu"
        const val CLEAR = "geheim"
        const val CLEAR_OWN = "eigen"
        val TOKEN_OTHER: String = encoded(ByteArray(32) { 7 })
        val TOKEN_OWN: String = encoded(ByteArray(32) { 9 })
        private const val VAULT_OWNER = "standwahl_objekt_vault_owner"
        private const val RUNTIME_ROLE = "standwahl_objekt_app"
        private const val DRAIN_LIMIT = 20
        private val registry = Basiskomposition.registry(listOf(ObjektFallbackTypes), "referenzanwendung")

        fun schema() = Referenzschema.registry(registry)

        /**
         * Legt den Tresor der Datenbank [url] an, einmal je Datenbank, und die Rollen, wenn der Server sie nicht führt.
         */
        fun install(url: String) {
            DriverManager.getConnection(url).use { admin ->
                admin.createStatement().use { sql ->
                    for ((role, login) in listOf(VAULT_OWNER to "NOLOGIN", RUNTIME_ROLE to "LOGIN")) {
                        val known = sql.executeQuery("SELECT 1 FROM pg_roles WHERE rolname = '$role'").use { it.next() }
                        if (!known) sql.execute("CREATE ROLE $role $login")
                    }
                    sql.execute(PostgresVaultSetup.sql(VAULT_OWNER, RUNTIME_ROLE))
                    sql.execute("GRANT USAGE ON SCHEMA public TO $RUNTIME_ROLE")
                    sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO $RUNTIME_ROLE")
                }
            }
        }

        val PACKAGE = """
            {"formatVersion":"1","packageId":"objekt-fallback","version":"1","schemaRefs":["$SUBJECT_TYPE","$TYPE"],
             "rules":[],
             "processes":[{"id":"$DEFINITION",
               "trigger":{"eventType":"ObjectChanged.v2","typeId":"$SUBJECT_TYPE","change":"UPDATED"},
               "steps":[{"stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                 "typeId":{"op":"literal","type":"TEXT","value":"$TYPE"},
                 "objectId":{"op":"attr","source":"resource","name":"x_target"},
                 "properties":{
                   "$NAME":{"op":"literal","type":"TEXT","value":"$OPEN"},
                   "$SECRET":{"op":"literal","type":"TEXT","value":"$CLEAR"}}}}]}]}
        """.trimIndent()

        /**
         * Modell: Paketsteuerung, Anlage und Änderung von Identitäten und Subjektänderungen; `object.read` an einem
         * Prüfobjekt, dessen [LINK] auf die Identität des Handelnden zeigt und dessen [NAME] [OPEN] ist.
         */
        private fun model(): ByteArray {
            fun rule(id: String, actions: List<String>, resource: Any) =
                mapOf("ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions, "resource" to resource)
            val identity = mapOf("typeId" to TYPE)
            val subjectType = mapOf("typeId" to SUBJECT_TYPE)
            val rules = listOf(
                rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
                rule("identity_write", listOf("object.create", "object.update", "attribute.write"), identity),
                rule("umbenennen", listOf("object.read"), identity) + ("condition" to mapOf(
                    "op" to "containsItem", "args" to listOf(
                        mapOf("op" to "attr", "source" to "call", "name" to "permissions"),
                        mapOf("op" to "literal", "type" to "TEXT", "value" to RENAME),
                    ))),
                rule("write", listOf("object.create", "object.update", "attribute.write", "object.read"),
                    subjectType),
                rule("freigabe", listOf("object.delete"), subjectType) + mapOf(
                    "path" to listOf(mapOf("relation" to SHARE, "direction" to "FORWARD", "repeat" to "ONCE")),
                ),
                rule("offen", listOf("object.read"), mapOf("typeId" to TYPE)) + mapOf(
                    "path" to listOf(mapOf("relation" to LINK, "direction" to "FORWARD", "repeat" to "ONCE")),
                    "condition" to mapOf("op" to "eq", "args" to listOf(
                        mapOf("op" to "attr", "source" to "resource", "name" to NAME),
                        mapOf("op" to "literal", "type" to "TEXT", "value" to OPEN),
                    )),
                ),
            )
            val objectId = "00000000-0000-0000-0000-000000000301"
            val case = mapOf("caseId" to "write", "expected" to "ALLOW",
                "state" to mapOf(
                    "identities" to emptyList<Any>(), "principals" to emptyList<Any>(),
                    "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
                    "objects" to listOf(subjectType + mapOf("objectId" to objectId, "attributes" to
                        mapOf("x_label" to "subjekt"), "undetermined" to emptyList<String>())),
                ),
                "request" to mapOf(
                    "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
                    "action" to "object.update", "resource" to subjectType + mapOf("kind" to "OBJECT", "objectId" to objectId),
                ))
            val policy = mapOf("rules" to rules, "testCases" to listOf(case), "protectedAttributes" to emptyList<String>())
            return CanonicalJson.write(mapOf(
                "formatVersion" to "1", "packageId" to "objekt-fallback-policy", "version" to "1", "policyModel" to policy,
            )).toByteArray()
        }

        private fun text(value: String) = TypedValue.Text(value)

        private fun encoded(bytes: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
}

/** Rollen für die Mandantenrichtlinie der Komposition, dazu `x_target` und das Prüfobjekt. */
private object ObjektFallbackTypes : TypeModuleProvider {
    override val types = listOf(Role::class.java, ObjektFallbackZiel::class.java, ObjektFallbackProbe::class.java)
}

/** Das auslösende Subjekt trägt die Kennung des Ziels in `x_target`. */
@ObjectType(ObjektFallbackFixture.SUBJECT_TYPE)
@Relation(id = ObjektFallbackFixture.SHARE, target = "identity", min = 0, max = 1)
private data class ObjektFallbackZiel(val x_target: UUID?, val x_label: String?)

/** Die Prüfidentität trägt ein tokenisiertes Attribut. */
@ExtendsType(ObjektFallbackFixture.TYPE)
private data class ObjektFallbackProbe(
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val x_secret: String?,
)

/**
 * Schlüssel für alle Mandanten: der frühere MAC-Schlüssel [PREVIOUS], der die Tresorsuche trägt, der aktive und der
 * Siegelschlüssel [SEAL] der angelegten Einträge.
 */
private class FallbackKeys(now: Instant) : PseudonymKeyProvider {
    private val previous = PseudonymKeyState(PREVIOUS, KeyPurpose.MAC, 256, now.minusSeconds(1), retiredAt = now)
    private val active = PseudonymKeyState("current", KeyPurpose.MAC, 256, now)
    private val seal = PseudonymKeyState(SEAL, KeyPurpose.VAULT, 256, now)

    override fun keys(tenantId: TenantId): List<PseudonymKeyState> = listOf(previous, active, seal)

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String = when (purpose) {
        KeyPurpose.MAC -> active.keyId
        KeyPurpose.VAULT -> seal.keyId
    }

    override fun keyState(tenantId: TenantId, keyId: String) = keys(tenantId).single { it.keyId == keyId }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        val seed = if (keyId == PREVIOUS) 4.toByte() else 8.toByte()
        return Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(ByteArray(32) { seed }, "HmacSHA256"))
        }.doFinal(input)
    }

    /** Suchform von [clear] für [attribute] des Typs [typeId] unter [PREVIOUS]. */
    fun lookup(tenant: TenantId, typeId: String, attribute: String, clear: String): ByteArray {
        val fields = listOf("open-iam/pseudonym/v1", "L", tenant.value, typeId, attribute, clear)
            .map { it.toByteArray(Charsets.UTF_8) }
        val bytes = ByteBuffer.allocate(fields.sumOf { it.size + Int.SIZE_BYTES })
        fields.forEach { field ->
            bytes.putInt(field.size)
            bytes.put(field)
        }
        return mac(tenant, PREVIOUS, bytes.array())
    }

    override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray) = error("keine Ablage")
    override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) = error("keine Öffnung")
    override fun randomBytes(n: Int) = error("kein Zufall erforderlich")
    override fun destroyKeys(tenantId: TenantId) = error("keine Vernichtung")

    companion object {
        const val PREVIOUS = "previous"
        const val SEAL = "siegel"
    }
}
