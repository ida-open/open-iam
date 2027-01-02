package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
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
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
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
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.iam.types.access.Role
import java.nio.ByteBuffer
import java.sql.DriverManager
import java.time.Instant
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Registrierte Komposition mit aktivem Modell und dem Regelpaket [paket] in einem Mandanten [name] der Datenbank [url],
 * die [install] vorbereitet hat. Ein [MEMBER] zeigt über [UNIT_LINK] auf eine [UNIT] und über [PERSON_LINK] auf eine
 * Identität, je höchstens einmal. Handelnde sind [u] mit der Identität [person], [v] und [x] ohne Identität. Das Modell
 * erlaubt jedem das Schreiben und Lesen dieser Typen und `object.delete` an einem [MEMBER] den Inhabern von
 * `reports.read`, auf deren Identität er zeigt. Die Uhr steht bis [afterBackoff].
 */
internal class ProzessUrheberFixture(
    private val url: String, name: String, archive: PostgresArchive, paket: ByteArray,
    reportCheck: Boolean = false, divisor: Long? = null, aufbau: Bauart? = null,
) : AutoCloseable {
    val tenant = TenantId(name)
    private val scope = TransactionScope.Tenant(tenant)
    private var now = Instant.parse("2099-01-01T00:00:00Z")
    private val lookup = PgLookupKeys()
    private val signing = Freigabe()
    private val records = PostgresRecordStore()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val keys = UrheberKeys(now)
    private val keyStock = RecordPseudonymKeyStore(PostgresRecordStore(javaClass.classLoader, listOf("blf-security")))
    private var commands = 0

    val u = context("u")
    val v = context("v")
    val x = context("x")

    private val basis = Grundlage(
        { DriverManager.getConnection(url.substringBefore('?'), RUNTIME_ROLE, "") }, registry,
        clock = Clock { now }, tenantModel = true, pseudonymKeys = keys,
    )
    val app = aufbau.start(basis) {
        Basiskomposition(
            basis.connections, basis.grants, basis.clock, registry = basis.registry, identityLookupKeys = lookup,
            identityDeletionArchive = archive, identityMarkArchive = archive, pseudonymKeys = basis.pseudonymKeys,
            assignmentParticipant = { _, _, _, _, _ -> },
        )
    }

    /** Die Identität von [u], angelegt von [x]. */
    val person: UUID

    init {
        seed()
        app.allowlistPort.apply(scope, signing.eintraege)
        submit(model(reportCheck))
        person = identity(x, divisor)
        link(person)
        submit(paket)
    }

    private fun context(principal: String) = SecurityContext(principal, "USER", ISSUER, tenant.value, null,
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
            val values = mapOf(
                "name" to text("berichte"), "description" to text("Berichte lesen"),
                "permissions" to ObjectValue.TextList(listOf(Basiskomposition.REPORTS_READ)),
                "owners" to ObjectValue.TextList(listOf("[\"$ISSUER\",\"x\"]")),
                "approvalRequired" to TypedValue.Bool(false),
                "approvalStages" to ObjectValue.TextList(listOf("OWNERS")),
                "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
            )
            val version = checkNotNull(registry.snapshot("role")).version
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, ROLE, "role", version, 1, values))
        }
    }

    private fun submit(bytes: ByteArray) {
        val stand = app.rules.submit(x, bytes, signing.nachweis(tenant, bytes)).stand
        app.rules.activate(x, stand.packageId, stand.version, stand.digest)
    }

    /** Ordnet den Principal [u] der Identität [identity] zu. */
    private fun link(identity: UUID) = app.unitOfWork.execute(scope) { tx ->
        val actor = Actor(ISSUER, u.principalId)
        records.insert(tx, tenant, "iam_principal_link", Record(PrincipalPair.records(actor).fields + mapOf(
            "link_id" to RecordValue.Uuid(LINK_ID), "identity_id" to RecordValue.Uuid(identity),
            "version" to TypedValue.Integer(1), "key_id" to text("active"),
            "principal_key" to text(lookup.digest(tenant, actor, "active")),
        )))
    }

    /** Ordnet den Principal [u] ab jetzt [identity] zu, ohne Anforderung und Zustimmung. */
    fun relink(identity: UUID) = app.unitOfWork.execute(scope) { tx ->
        check(records.update(tx, tenant, "iam_principal_state", emptyList(), Record(emptyMap()),
            Record(mapOf("revision" to TypedValue.Integer(1)))))
        check(records.update(tx, tenant, "iam_principal_link", listOf(RecordValue.Uuid(LINK_ID)),
            Record(emptyMap()), Record(mapOf("identity_id" to RecordValue.Uuid(identity)))))
    }

    /** Eine wirksame Zuweisung von [ROLE] an [identity] ohne Schritt, Auftrag und Audit. */
    fun seedRole(identity: UUID) = app.unitOfWork.execute(scope) { tx ->
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(ISSUER, "x")))
        records.insert(tx, tenant, "iam_role_assignment", Record(mapOf(
            "assignment_id" to text(UUID.randomUUID().toString()), "identity_id" to text(identity.toString()),
            "role_id" to text(ROLE.toString()), "valid_from" to text(now.minusSeconds(1).toString()),
            "state" to text("ACTIVE"), "origin_kind" to text("DIRECT"),
            "origin_causes" to text(CauseSetCodec.write(causes)), "live_key" to text("$identity|$ROLE"),
            "version" to TypedValue.Integer(1),
        )))
    }

    private fun command() = "befehl-${++commands}"

    fun identity(context: SecurityContext, divisor: Long? = null): UUID = app.commands.create(context,
        ObjectCreation(command(), "identity", buildMap {
            put("x_department", text("haus"))
            divisor?.let { put("x_teiler", TypedValue.Integer(it)) }
        })).objectId

    fun unit(context: SecurityContext, name: String): UUID =
        app.commands.create(context, ObjectCreation(command(), UNIT, mapOf("name" to text(name)))).objectId

    /**
     * Eine Identität, deren [SECRET] eine Quelle führt und als Token zum Klartext [CLEAR] unter dem ersten Schlüssel
     * abgelegt ist.
     */
    fun pseudonymIdentity(): UUID = app.unitOfWork.execute(scope) { tx ->
        val id = UUID.randomUUID()
        val version = checkNotNull(registry.snapshot("identity")).version
        objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, "identity", version, 1, mapOf(
            SECRET to PseudonymizedValue("T1.$TOKEN"),
        )))
        app.pseudonymVault.insert(tx, tenant, VaultEntry(AttributeContext(tenant, "identity", SECRET), TOKEN,
            listOf(VaultLookup(UrheberKeys.FIRST, keys.lookup(tenant, "identity", SECRET, CLEAR))), "seed-seal",
            ByteArray(32), 1))
        insertActiveLifecycle(tx, tenant, id, now)
        bindSource(tx, id)
        id
    }

    private fun bindSource(tx: Transaction, id: UUID) {
        val source = RecordValue.Uuid(UUID.randomUUID())
        val first = TypedValue.Integer(1)
        records.insert(tx, tenant, "iam_source_revision", Record(mapOf("revision" to first)))
        records.insert(tx, tenant, "iam_source", Record(mapOf(
            "source_id" to source, "state" to text("ACTIVE"), "version" to first, "effective_version" to first,
        )))
        records.insert(tx, tenant, "iam_source_configuration", Record(mapOf(
            "source_id" to source, "config_version" to first, "columns" to RecordValue.Json(CanonicalJson.write(
                listOf(mapOf("column" to SECRET, "attributeId" to SECRET, "led" to true)))),
        )))
        records.insert(tx, tenant, "iam_source_link", Record(mapOf(
            "source_id" to source, "link_id" to RecordValue.Uuid(UUID.randomUUID()),
            "identity_id" to RecordValue.Uuid(id), "key_id" to text("active"),
            "correlation_mac" to text("0".repeat(43)), "version" to first,
        )))
    }

    /** Wechselt den Schlüssel der Vergleichsform; der erste bleibt lesbar. */
    fun rotateKey() {
        app.unitOfWork.execute(scope) { tx ->
            check(keyStock.compareAndSetKey(tx, tenant, null, PseudonymKeyRecord(UrheberKeys.FIRST, KeyPurpose.MAC,
                activatedAt = now.minusSeconds(1), retiredAt = now, version = 1)))
        }
        keys.rotated = true
    }

    /** Ein [MEMBER] zu [person] und [unit]; ohne Angabe fehlt die Beziehung. */
    fun member(
        context: SecurityContext, person: UUID?, unit: UUID?, values: Map<String, String> = emptyMap(),
    ): UUID = app.commands.create(context, ObjectCreation(command(), MEMBER, values.mapValues { text(it.value) },
        relations = listOfNotNull(person?.let { RelationAddition(PERSON_LINK, it) },
            unit?.let { RelationAddition(UNIT_LINK, it) }))).objectId

    fun divisor(id: UUID, value: Long, author: SecurityContext = u) {
        app.commands.update(author, ObjectUpdate(command(), "identity", id, state("identity", id).version,
            mapOf("x_teiler" to TypedValue.Integer(value))))
    }

    fun write(context: SecurityContext, type: String, id: UUID, attribute: String, value: String) {
        app.commands.update(context, ObjectUpdate(command(), type, id, state(type, id).version,
            mapOf(attribute to text(value))))
    }

    /** Verlangt mit einem Objektbefehl die Beziehung [relation] von [source] zu [target]. */
    fun demand(context: SecurityContext, source: UUID, relation: String, target: UUID) {
        app.commands.update(context, ObjectUpdate(command(), MEMBER, source, state(MEMBER, source).version, emptyMap(),
            addRelations = listOf(RelationAddition(relation, target))))
    }

    fun relate(context: SecurityContext, source: UUID, relation: String, target: UUID) {
        app.commands.createRelation(context, RelationCreation(command(), relation, source, target))
    }

    fun unrelate(context: SecurityContext, source: UUID, relation: String) {
        val current = app.unitOfWork.execute(scope) { tx ->
            app.relations.bySource(tx, tenant, relation, source, null, 2).single()
        }
        app.commands.deleteRelation(context, RelationDeletion(command(), relation, current.relationId, current.version))
    }

    fun targets(source: UUID, relation: String): List<UUID> = app.unitOfWork.execute(scope) { tx ->
        app.relations.bySource(tx, tenant, relation, source, null, 10).map { it.targetId }
    }

    fun state(type: String, id: UUID): ObjectInstance = app.unitOfWork.execute(scope) { tx ->
        checkNotNull(objects.find(tx, tenant, type, id, forUpdate = false))
    }

    fun causes(stand: StandKey): CauseSet = app.unitOfWork.execute(scope) { tx ->
        PostgresStandCauseStore(objects).read(tx, tenant, stand, null)
    }

    /** Versetzt [MEMBER] in den Bestand vor der Einrichtung und richtet die Träger danach ein. */
    fun setUpMembers() {
        connect().use { connection ->
            connection.prepareStatement("DELETE FROM blf_stand_cause WHERE tenant_id = ? AND object_type_id = ?").use {
                it.setString(1, tenant.value)
                it.setString(2, MEMBER)
                check(it.executeUpdate() > 0) { "keine Träger entfernt" }
            }
        }
        app.unitOfWork.execute(scope) { tx ->
            val members = setOf("marke", "anstoss", "ziel", "vorher", "zwischen", "bereich", UNIT_LINK, PERSON_LINK)
            check(PostgresStandCauseStore(objects).recordSetupMarked(tx, tenant, MEMBER, members)) { "nichts" }
        }
    }

    /** Die Uhr steht nach dem ersten Versuch jenseits der zwei Sekunden samt Jitter. */
    fun afterBackoff() {
        now = now.plusSeconds(3)
    }

    /** Setzt die fälligen Instanzen nach Ereignisübernahme fort. */
    fun processEvents() {
        repeat(DRAIN_LIMIT) {
            if (!app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(tenant)).more) return
        }
        error("Ereignisse enden nicht")
    }

    /** Führt je fälliger Instanz einen Schritt aus. */
    fun step() {
        app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant))
    }

    fun delete(context: SecurityContext, type: String, id: UUID) {
        app.commands.delete(context, ObjectDeletion(command(), type, id, state(type, id).version))
    }

    /** Führt fällige Schritte aus, bis keiner mehr fällig ist. */
    fun drain() {
        repeat(DRAIN_LIMIT) {
            if (app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed == 0) return
        }
        error("Schritte enden nicht")
    }

    /** Schließt die fälligen Berechnungen ab. */
    fun calculate() {
        repeat(DRAIN_LIMIT) {
            val jobs = app.recalculation.claim(tenant).orEmpty()
            if (jobs.isEmpty()) return
            jobs.forEach(app.recalculation::process)
        }
        error("Berechnungen enden nicht")
    }

    /** Status und Versuche der Instanzen [definition] zu [subject]. */
    fun instances(definition: String, subject: UUID): List<Pair<String, Long>> = query(
        "SELECT status, step_attempts FROM blf_process_instance WHERE tenant_id = ? " +
            "AND definition_id = '$definition' AND subject_id = '$subject' ORDER BY status") {
        it.getString(1) to it.getLong(2)
    }

    /** Principals in den `causes` der Instanzen [definition] zu [subject]. */
    fun instanceActors(definition: String, subject: UUID): Set<String> = query(
        "SELECT causes FROM blf_process_instance WHERE tenant_id = ? AND definition_id = '$definition' " +
            "AND subject_id = '$subject'") { CauseSetCodec.read(it.getString(1)) }.flatMap(::actors).toSet()

    /** Belegt die wartende Instanz und ihre Korrelation vor dem Fremdereignis. */
    fun waiting(definition: String, subject: UUID): String = query(
        "SELECT correlation_id FROM blf_process_instance WHERE tenant_id = ? AND definition_id = '$definition' " +
            "AND subject_id = '$subject' AND status = 'RUNNING' AND wait_until IS NOT NULL") {
        it.getString(1)
    }.single()

    /** Urheber der wirksamen Zuweisung von [ROLE] an [identity]. */
    fun assignmentActors(identity: UUID): Set<String> = query(
        "SELECT origin_causes FROM iam_role_assignment WHERE tenant_id = ? AND identity_id = '$identity' " +
            "AND role_id = '$ROLE' AND state = 'ACTIVE'") { actors(CauseSetCodec.read(it.getString(1))) }.single()

    /** Identitäten mit wirksamer Zuweisung von [ROLE]. */
    fun assigned(): List<UUID> = query("SELECT identity_id FROM iam_role_assignment WHERE tenant_id = ? " +
        "AND state = 'ACTIVE' ORDER BY identity_id") { UUID.fromString(it.getString(1)) }

    /** Bestätigte Wahlen von O mit dem Grund für den Entzug im Zweifel. */
    fun revocationChoices() = query("SELECT payload FROM blf_audit WHERE tenant_id = ? " +
        "AND action = 'PROCESS_STEP_SELECTION' AND outcome = 'EXECUTED'") {
        it.getString(1).replace(" ", "")
    }.count { "\"basisReason\":\"REVOKED_IN_DOUBT\"" in it && "\"candidate\":\"O\"" in it }

    /** Ausgang und Grund der Audit-Ereignisse [action] des Prozesses. */
    fun audits(action: String): List<Pair<String, String?>> = query("SELECT outcome, reason_code FROM blf_audit " +
        "WHERE tenant_id = ? AND action = '$action' ORDER BY sequence") { it.getString(1) to it.getString(2) }

    private fun connect() = DriverManager.getConnection(url)

    private fun <T> query(sql: String, read: (java.sql.ResultSet) -> T): List<T> = connect().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    override fun close() = app.close()

    companion object {
        const val UNIT = "urheber_einheit"
        const val MEMBER = "urheber_mitglied"
        const val UNIT_LINK = "urheber_mitglied_einheit"
        const val PERSON_LINK = "urheber_mitglied_person"
        const val SECRET = "x_kennung"
        const val CLEAR = "geheim"
        val ROLE: UUID = Basiskomposition.ROLLE_BERICHTE
        private const val ISSUER = "https://idp.example"
        private const val VAULT_OWNER = "prozess_urheber_vault_owner"
        private const val RUNTIME_ROLE = "prozess_urheber_app"
        private const val DRAIN_LIMIT = 30
        private val LINK_ID = UUID.fromString("5b0c7f0e-54a1-4b7e-9d0b-2f5e6c1a7d10")
        private val TOKEN: String = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32) { 7 })
        private val registry = Basiskomposition.registry(listOf(ProzessUrheberTypes), "referenzanwendung")

        fun schema() = Referenzschema.registry(registry)

        /** Legt den Tresor der Datenbank [url] an, die Rollen beim ersten Aufruf je Server; einmal je Datenbank. */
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

        /** Principals der Menge [causes]. */
        fun actors(causes: CauseSet): Set<String> = causes.actors.map { it.principalId }.toSet()

        private fun text(value: String) = TypedValue.Text(value)

        private fun model(reportCheck: Boolean): ByteArray {
            fun rule(id: String, actions: List<String>, resource: Any) =
                mapOf("ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions, "resource" to resource)
            fun type(id: String) = mapOf("typeId" to id)
            val write = listOf("object.create", "object.update", "attribute.write", "object.read")
            val rules = listOf(
                rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
                rule("identity", if (reportCheck) write - "object.read" else write, type("identity")),
                rule("vorbereitung", listOf("object.read"), type("identity")) + ("condition" to mapOf(
                    "op" to "containsItem", "args" to listOf(
                        mapOf("op" to "attr", "source" to "call", "name" to "permissions"),
                        mapOf("op" to "literal", "type" to "TEXT", "value" to "vorbereitung"),
                    ),
                )),
                rule("berichte", listOf("object.read"), type("identity")) +
                    ("permission" to Basiskomposition.REPORTS_READ),
                rule("unit", write + "object.delete", type(UNIT)),
                rule("member", write, type(MEMBER)),
                rule("link", listOf("relation.create", "relation.delete"), type(MEMBER)) + ("target" to "ANY"),
                rule("leiten", listOf("object.delete"), type(MEMBER)) + mapOf(
                    "permission" to Basiskomposition.REPORTS_READ,
                    "path" to listOf(mapOf("relation" to PERSON_LINK, "direction" to "FORWARD", "repeat" to "ONCE")),
                ),
            )
            val objectId = "00000000-0000-0000-0000-000000000566"
            val case = mapOf("caseId" to "write", "expected" to "ALLOW",
                "state" to mapOf(
                    "identities" to emptyList<Any>(), "principals" to emptyList<Any>(),
                    "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
                    "objects" to listOf(type(UNIT) + mapOf("objectId" to objectId, "attributes" to
                        mapOf("name" to "haus"), "undetermined" to emptyList<String>())),
                ),
                "request" to mapOf(
                    "principal" to mapOf("issuer" to ISSUER, "principalId" to "probe"),
                    "action" to "object.update",
                    "resource" to type(UNIT) + mapOf("kind" to "OBJECT", "objectId" to objectId),
                ))
            val policy = mapOf("rules" to rules, "testCases" to listOf(case),
                "protectedAttributes" to emptyList<String>())
            return CanonicalJson.write(mapOf(
                "formatVersion" to "1", "packageId" to "urheber-policy", "version" to "1", "policyModel" to policy,
            )).toByteArray()
        }
    }
}

private object ProzessUrheberTypes : TypeModuleProvider {
    override val types = listOf(Role::class.java, UrheberEinheit::class.java, UrheberMitglied::class.java,
        UrheberIdentitaet::class.java)
}

/** `hinweis` nennt keine Anlage der Fixture. */
@ObjectType(ProzessUrheberFixture.UNIT)
private data class UrheberEinheit(val name: String?, val hinweis: String?)

/** `anstoss` liest keine Regel; sein Schreiben löst die Prozesse zu Objektänderungen aus. */
@ObjectType(ProzessUrheberFixture.MEMBER)
@Relation(id = ProzessUrheberFixture.UNIT_LINK, target = ProzessUrheberFixture.UNIT, min = 0, max = 1)
@Relation(id = ProzessUrheberFixture.PERSON_LINK, target = "identity", min = 0, max = 1)
private data class UrheberMitglied(
    val marke: String?, val anstoss: String?, val ziel: UUID?, val vorher: UUID?, @Calculated val zwischen: String?,
    @Calculated val bereich: String?,
)

/** Die Identität trägt ein tokenisiertes Attribut. */
@ExtendsType("identity")
private data class UrheberIdentitaet(@Pseudonymized(PseudonymizationMode.TOKENIZED) val x_kennung: String?, val x_teiler: Long?)

/** MAC-Schlüssel für alle Mandanten: bis [rotated] ist [FIRST] aktiv, danach der zweite. Der Siegelschlüssel bleibt. */
private class UrheberKeys(private val now: Instant) : PseudonymKeyProvider {
    var rotated = false

    override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
        val since = now.minusSeconds(1)
        val vault = PseudonymKeyState(VAULT, KeyPurpose.VAULT, 256, since)
        if (!rotated) return listOf(PseudonymKeyState(FIRST, KeyPurpose.MAC, 256, since), vault)
        return listOf(vault, PseudonymKeyState(FIRST, KeyPurpose.MAC, 256, since, retiredAt = now),
            PseudonymKeyState(SECOND, KeyPurpose.MAC, 256, now))
    }

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
        if (purpose == KeyPurpose.VAULT) return VAULT
        return if (rotated) SECOND else FIRST
    }

    override fun keyState(tenantId: TenantId, keyId: String) = keys(tenantId).single { it.keyId == keyId }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        val seed = if (keyId == FIRST) 4.toByte() else 8.toByte()
        return Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(ByteArray(32) { seed }, "HmacSHA256"))
        }.doFinal(input)
    }

    /** Suchform von [clear] für [attribute] des Typs [typeId] unter [FIRST]. */
    fun lookup(tenant: TenantId, typeId: String, attribute: String, clear: String): ByteArray {
        val fields = listOf("open-iam/pseudonym/v1", "L", tenant.value, typeId, attribute, clear)
            .map { it.toByteArray(Charsets.UTF_8) }
        val bytes = ByteBuffer.allocate(fields.sumOf { it.size + Int.SIZE_BYTES })
        fields.forEach { field ->
            bytes.putInt(field.size)
            bytes.put(field)
        }
        return mac(tenant, FIRST, bytes.array())
    }

    override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray =
        if (keyId == VAULT) ByteArray(32) else error("Ablage allein unter dem Siegelschlüssel")
    override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) = error("keine Öffnung")
    override fun randomBytes(n: Int) = error("kein Zufall erforderlich")
    override fun destroyKeys(tenantId: TenantId) = error("keine Vernichtung")

    companion object {
        const val FIRST = "erster"
        private const val SECOND = "zweiter"
        private const val VAULT = "siegel"
    }
}
