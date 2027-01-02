package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.process.ProcessInstance
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealState
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteForms
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteValue
import io.github.pt9912.openiam.blf.security.pseudonym.ReadableEqualityForms
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.iam.types.access.Role
import java.sql.DriverManager
import java.sql.Connection
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/**
 * Ein Mandant [name] der Datenbank [url], in dem ein Prozess neue pseudonymisierte Werte schreibt. Ein Auftrag nennt
 * Ziel, Wert und Weg; seine Anlage löst den Prozess aus. Die auslösende Person hat die Identität [own] und ändert den
 * Auftrag mit [change], bevor ein Schritt läuft. Das Modell erlaubt das Löschen einer Identität, deren [ALIAS], [CARD]
 * oder [TEAM] dem Wert der handelnden Person gleicht; ein solcher Wert am Ziel ist ihr eigener Vorteil.
 */
internal class ProzessPseudonymFixture(
    private val url: String, name: String, private val archive: PostgresArchive, paket: String = SETZEN,
    transactionAttempts: Int = ProcessKernel.TRANSACTION_MAX_ATTEMPTS,
    declaredEventTypes: List<String> = emptyList(),
    private val aufbau: Bauart? = null,
) : AutoCloseable {
    val tenant = TenantId(name)
    val db = PseudonymVergleichSpeicher(url, tenant)
    private val scope = TransactionScope.Tenant(tenant)
    private val start = Instant.parse("2099-01-01T00:00:00Z")
    val time: Instant get() = now
    private var now = start
    private val lookup = PgLookupKeys().apply { register(tenant) }
    private val signing = Freigabe(deklarationen = Basiskomposition.prozessDeklarationen(declaredEventTypes))
    private val records = PostgresRecordStore()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val stock = RecordPseudonymKeyStore(PostgresRecordStore(javaClass.classLoader, listOf("blf-security")))
    private val operator = Actor("https://idp.example", "operator")
    internal val caller = SecurityContext(operator.principalId, "USER", operator.issuer, tenant.value, null,
        setOf("iam-admin"), start, UUID.randomUUID().toString())
    private var commands = 0
    val keys = GestellteSchluessel()

    /** Die Signale der Komposition. */
    val signals = BrokerSignalsProbe()
    private val receiver = PseudonymSignals()
    private val events = object : ObservabilityPort by receiver {
        override fun log(entry: LogEntry) {
            signals.log(entry)
            receiver.log(entry)
        }

        override fun count(name: String, delta: Long, attributes: Map<String, String>) {
            signals.count(name, delta, attributes)
            receiver.count(name, delta, attributes)
        }
    }

    private val basis = grundlage(events) { it }
    val app = aufbau.start(basis) {
        Basiskomposition(
            basis.connections, basis.grants, basis.clock, registry = basis.registry, identityLookupKeys = lookup,
            identityDeletionArchive = archive, identityMarkArchive = archive, pseudonymKeys = basis.pseudonymKeys,
            assignmentParticipant = { _, _, _, _, _ -> }, processTransactionAttempts = transactionAttempts,
            archiveObservability = basis.observability, declaredEventTypes = declaredEventTypes,
        )
    }

    /** Neuer Prozesskern mit eigenen Verbindungen über dem gespeicherten Stand des Mandanten. */
    fun replica(wrap: (Connection) -> Connection = { it }): Aufbau {
        val basis = grundlage(null, wrap)
        return aufbau.start(basis) {
            Basiskomposition(
                basis.connections, basis.grants, basis.clock, registry = basis.registry, identityLookupKeys = lookup,
                identityDeletionArchive = archive, identityMarkArchive = archive, pseudonymKeys = basis.pseudonymKeys,
                assignmentParticipant = { _, _, _, _, _ -> },
            )
        }
    }

    private fun grundlage(observability: ObservabilityPort?, wrap: (Connection) -> Connection) = Grundlage(
        { wrap(DriverManager.getConnection(url.substringBefore('?'), runtimeRole(url), "")) }, registry,
        clock = Clock { now }, tenantModel = true, observability = observability, pseudonymKeys = keys,
    )

    init {
        keys.material.introduce(tenant, "mac-1", KeyPurpose.MAC, 256, start.minusSeconds(100))
        keys.material.introduce(tenant, "vault-1", KeyPurpose.VAULT, 256, start.minusSeconds(100))
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, start))
        }
        app.unitOfWork.execute(scope) { tx ->
            records.insert(tx, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            records.insert(tx, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to text("UTC"))))
        }
        app.allowlistPort.apply(scope, signing.eintraege)
        for (bytes in listOf(model(), paket.toByteArray())) {
            val stand = app.rules.submit(caller, bytes, signing.nachweis(tenant, bytes)).stand
            app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
        }
    }

    /** Der Partnerauftrag weist dem Inhaber die Rolle zu. */
    fun grant(holder: UUID, nextRole: UUID? = null, furtherRole: UUID? = null): UUID {
        connectPrincipal(Actor(operator.issuer, "inhaber"), holder)
        app.unitOfWork.execute(scope) { tx ->
            val values = mapOf(
                "name" to text("berichte"), "description" to text("Berichte lesen"),
                "permissions" to ObjectValue.TextList(listOf(Basiskomposition.REPORTS_READ)),
                "owners" to ObjectValue.TextList(listOf("[\"${operator.issuer}\",\"x\"]")),
                "approvalRequired" to TypedValue.Bool(false),
                "approvalStages" to ObjectValue.TextList(listOf("OWNERS")),
                "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
            )
            val version = checkNotNull(registry.snapshot("role")).version
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, ROLE, "role", version, 1, values))
            if (nextRole != null) {
                objects.insertFixture(tx, tenant, ObjectInstance(tenant, nextRole, "role", version, 1,
                    values + ("name" to text("zusatz"))))
            }
            if (furtherRole != null) {
                objects.insertFixture(tx, tenant, ObjectInstance(tenant, furtherRole, "role", version, 1,
                    values + ("name" to text("wechsel"))))
            }
        }
        val fields = texts("x_target" to holder.toString(), "x_way" to "geben", CARD to "partner")
        return app.commands.create(caller, ObjectCreation("partner", ORDER, fields)).objectId
    }

    /** Der Inhaber setzt den Wert des zweiten Auftrags vor der ersten Schreibung auf den des Partners. */
    fun revoke(holder: UUID, partner: UUID): UUID {
        val fields = texts("x_target" to holder.toString(), "x_way" to "nehmen", "x_value" to "ohne_eintrag")
        val id = app.commands.create(caller, ObjectCreation("entzug", ORDER, fields,
            relations = listOf(RelationAddition("x_partner", partner)))).objectId
        app.commands.update(caller.copy(principalId = "inhaber"),
            ObjectUpdate("wechsel", ORDER, id, 1, texts("x_value" to "partner")))
        return id
    }

    fun assignment(holder: UUID): String = query(
        "SELECT state FROM iam_role_assignment WHERE tenant_id = ? AND identity_id = '$holder' AND role_id = '$ROLE'",
    ) { it.getString(1) }.single()

    fun transitions(): List<String?> = query(
        "SELECT governance FROM blf_audit WHERE tenant_id = ? AND action = 'ROLE_ASSIGNMENT_CHANGE' ORDER BY sequence",
    ) { AuditJson.readGovernance(it.getString(1))?.transition }

    data class AssignmentAudit(
        val transition: String, val holder: String?, val role: String?, val outcome: String, val reason: String?,
    )

    /** Jede Zuweisung und jeder abgewiesene Versuch in der Reihenfolge des Audits. */
    fun assignmentAudit(): List<AssignmentAudit> = query(
        "SELECT governance, outcome, reason_code FROM blf_audit WHERE tenant_id = ? " +
            "AND action = 'ROLE_ASSIGNMENT_CHANGE' ORDER BY sequence",
    ) {
        val event = checkNotNull(AuditJson.readGovernance(it.getString(1)))
        AssignmentAudit(event.transition, event.identityId, event.roleId, it.getString(2), it.getString(3))
    }

    fun assignedRoles(holder: UUID): List<String> = query(
        "SELECT role_id FROM iam_role_assignment WHERE tenant_id = ? AND identity_id = '$holder'",
    ) { it.getString(1) }

    fun statuses(order: UUID): List<String> = query(
        "SELECT status FROM blf_process_instance WHERE tenant_id = ? AND subject_id = '$order'",
    ) { it.getString(1) }

    /** Legt eine Identität mit [values] an. */
    fun identity(vararg values: Pair<String, String>): UUID = app.commands.create(caller,
        ObjectCreation("identitaet-${++commands}", TYPE, texts(*values))).objectId

    /** Legt die Identität der auslösenden Person mit [values] an. */
    fun own(vararg values: Pair<String, String>): UUID = identity(*values).also { own ->
        connectPrincipal(operator, own)
    }

    /** Zwei Principals können im Freigabefall dieselbe Person vertreten. */
    internal fun connectPrincipal(operator: Actor, own: UUID) {
        app.unitOfWork.execute(scope) { tx ->
            records.insert(tx, tenant, "iam_principal_link", Record(PrincipalPair.records(operator).fields + mapOf(
                "link_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(own),
                "version" to TypedValue.Integer(1), "key_id" to text("active"),
                "principal_key" to text(lookup.digest(tenant, operator, "active")),
            )))
        }
    }

    /** Verknüpft [id] mit einer Quelle, die [attribute] führt. */
    fun lead(id: UUID, attribute: String) = app.unitOfWork.execute(scope) { tx ->
        val source = RecordValue.Uuid(UUID.randomUUID())
        val revision = TypedValue.Integer(1)
        records.insert(tx, tenant, "iam_source_revision", Record(mapOf("revision" to revision)))
        records.insert(tx, tenant, "iam_source", Record(mapOf(
            "source_id" to source, "state" to text("ACTIVE"), "version" to revision,
            "effective_version" to revision,
        )))
        records.insert(tx, tenant, "iam_source_configuration", Record(mapOf(
            "source_id" to source, "config_version" to revision,
            "columns" to RecordValue.Json(CanonicalJson.write(listOf(mapOf(
                "column" to attribute, "attributeId" to attribute, "led" to true,
            )))),
        )))
        records.insert(tx, tenant, "iam_source_link", Record(mapOf(
            "source_id" to source, "link_id" to RecordValue.Uuid(UUID.randomUUID()),
            "identity_id" to RecordValue.Uuid(id), "key_id" to text("active"),
            "correlation_mac" to text("0".repeat(43)), "version" to revision,
        )))
    }

    /** Löst `mac-1` durch `mac-2` ab; `mac-1` bleibt lesbar. */
    fun rotate() {
        val at = start.minusSeconds(50)
        keys.material.retire(tenant, "mac-1", at)
        keys.material.introduce(tenant, "mac-2", KeyPurpose.MAC, 256, at)
        app.unitOfWork.execute(scope) { tx ->
            check(stock.compareAndSetKey(tx, tenant, null, PseudonymKeyRecord("mac-1", KeyPurpose.MAC,
                activatedAt = start.minusSeconds(100), retiredAt = at, version = 1)))
        }
    }

    /** Legt einen Auftrag an [target] an; [way] ist das Attribut, das der Prozess setzt. */
    fun order(target: UUID, way: String, value: String): UUID = app.commands.create(caller, ObjectCreation(
        "auftrag-${++commands}", ORDER, texts("x_target" to target.toString(), "x_way" to way, "x_value" to value),
    )).objectId

    /** Die auslösende Person ändert den Auftrag. */
    fun change(order: UUID, vararg values: Pair<String, String>) {
        app.commands.update(caller, ObjectUpdate("aenderung-${++commands}", ORDER, order, stored(ORDER, order).version,
            texts(*values)))
    }

    fun stored(id: UUID): ObjectInstance = stored(TYPE, id)

    fun stored(type: String, id: UUID): ObjectInstance = app.unitOfWork.execute(scope) { tx ->
        checkNotNull(objects.find(tx, tenant, type, id, forUpdate = false))
    }

    /** Die Identitäten des Mandanten mit einem gespeicherten [ALIAS]. */
    fun withAlias(): List<UUID> = query("SELECT table_name FROM information_schema.columns WHERE " +
        "table_schema = 'public' AND column_name = 'a_$ALIAS' AND ? <> ''") { it.getString(1) }.flatMap { table ->
        query("SELECT id FROM \"$table\" WHERE tenant_id = ? AND a_$ALIAS IS NOT NULL") {
            it.getObject(1, UUID::class.java)
        }
    }

    fun form(id: UUID, attribute: String): String? = (stored(id).properties[attribute] as? PseudonymizedValue)?.form

    /** Führt fällige Schritte aus, bis keiner mehr fällig ist. */
    fun drain() {
        repeat(DRAIN_LIMIT) {
            if (app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed == 0) return
        }
        error("Schritte enden nicht")
    }

    /** Stellt die Uhr hinter jede Wartezeit eines gescheiterten Versuchs. */
    fun later() {
        now = now.plus(Duration.ofHours(1))
    }

    /** Status und gezählte Versuche der einzigen Instanz zum Auftrag [order]. */
    fun instance(order: UUID): Pair<String, Long> = query(
        "SELECT status, step_attempts FROM blf_process_instance WHERE tenant_id = ? AND subject_id = '$order'",
    ) { it.getString(1) to it.getLong(2) }.single()

    fun runs(order: UUID): Map<String, Pair<String, Long>> = query(
        "SELECT instance_id, status, step_attempts FROM blf_process_instance WHERE tenant_id = ? " +
            "AND subject_id = '$order'",
    ) { it.getString(1) to (it.getString(2) to it.getLong(3)) }.toMap()

    /** Aufeinanderfolgende Durchläufe ohne Versuch der einzigen Instanz zum Auftrag [order]. */
    fun deferrals(order: UUID): Long = query(
        "SELECT step_deferrals FROM blf_process_instance WHERE tenant_id = ? AND subject_id = '$order'",
    ) { it.getLong(1) }.single()

    /** Grund jeder Auswahl eines Schritts in ihrer Reihenfolge. */
    fun selections(): List<String> =
        query("SELECT payload FROM blf_audit WHERE tenant_id = ? AND action = 'PROCESS_STEP_SELECTION' " +
            "ORDER BY sequence") {
            val payload = it.getString(1).replace(" ", "")
            val reason = checkNotNull(Regex("\"basisReason\":\"(\\w+)\"").find(payload)).groupValues[1]
            val candidate = checkNotNull(Regex("\"candidate\":\"(\\w)\"").find(payload)).groupValues[1]
            "$reason $candidate"
        }

    /** Grund jeder Abweisung an einem Objekt vom Typ [TYPE]. */
    fun rejections(): List<String> =
        query("SELECT reason_code FROM blf_audit WHERE tenant_id = ? AND outcome = 'REJECTED' ORDER BY sequence") {
            it.getString(1)
        }

    /** Rumpf (Spalte in Base64url), Header und Schlüssel jeder Zeile des Typs [type] als Text, daneben ihre Urheber. */
    fun events(type: String): List<Pair<String, String>> =
        query("SELECT body, headers::text || message_key || aggregate_id::text, causes::text " +
            "FROM blf_outbox WHERE tenant_id = ? AND type = '$type'") {
            Base64.getUrlDecoder().decode(it.getString(1)).decodeToString() + it.getString(2) to it.getString(3)
        }

    /** Kennung der handelnden Person. */
    val person: String get() = operator.principalId

    /** Zahl der Verweise des Tokens von [CARD] an [id]. */
    fun references(id: UUID, type: String = TYPE): Long? {
        val token = (stored(type, id).properties.getValue(CARD) as PseudonymizedValue).form.removePrefix("T1.")
        return app.unitOfWork.execute(scope) { tx ->
            app.pseudonymVault.get(tx, tenant, AttributeContext(tenant, type, CARD), token)?.refCount
        }
    }

    /** Der Auswertungsport zeigt den Fehlercode, den der Prozesskern als Fehlversuch bucht. */
    fun compare(instance: ProcessInstance, event: ObjectInstance): Boolean? {
        val stands = RuleStands(app.rules as CatalogView, app.processes.declarations)
        val evaluation = ProcessStepEvaluation(stands, objects, app.relations, PostgresStandCauseStore(objects),
            ReadableEqualityForms(PostgresPolicyDataSource(registry.snapshots), keys))
        val step = StepRef(instance.packageId, instance.definitionVersion, instance.packageDigest,
            instance.definitionId, instance.currentStep)
        check(instance.triggerObjectVersion == event.version && instance.subjectId == event.id)
        return app.unitOfWork.execute(scope) {
            val subject = CandidateSubject(event, event.version, evaluatedAttributes = emptySet())
            evaluation.evaluate(it, tenant, step, subject, emptyMap(), instance.correlationId).result.matched
        }
    }

    /** Fehlerinjektion und Berichtigung allein an der gelesenen Form im aktuellen Objekt (SPEC-087). */
    fun replaceForm(id: UUID, form: String) = DriverManager.getConnection(url).use { admin ->
        admin.prepareStatement("UPDATE obj_$PROBE SET a_merkmal = ? WHERE tenant_id = ? AND id = ?").use {
            it.setString(1, form)
            it.setString(2, tenant.value)
            it.setObject(3, id)
            check(it.executeUpdate() == 1)
        }
    }

    /** Prüft nach jedem Durchlauf Status, Zähler und Fälligkeit und stellt die Uhr auf den nächsten Termin. */
    fun deferred(id: UUID, unchanged: () -> Unit) {
        val expected = BrokerSignalsProbe.Count("blf.process.step.deferred",
            mapOf("code" to "PSEUDONYMIZATION_UNAVAILABLE"))
        repeat(ProcessKernel.MAX_ATTEMPTS + 2) { index ->
            drain()
            check(instance(id) == ("RUNNING" to 0L))
            check(deferrals(id) == index + 1L)
            check(signals.counts.filter { it.name == expected.name } == List(index + 1) { expected })
            val next = query("SELECT next_run_at FROM blf_process_instance WHERE tenant_id = ? AND subject_id = '$id'") {
                it.getTimestamp(1).toInstant()
            }.single()
            val base = minOf(2_000L shl index, 300_000L)
            val delay = Duration.between(now, next).toMillis()
            check(delay in base * 8 / 10..minOf(base * 12 / 10, 300_000L)) { "Wartezeit $index: $delay ms" }
            unchanged()
            now = next
        }
    }

    fun scan(vararg otherValues: String) {
        for (draw in keys.drawn) db.remember("T1." + Base64.getUrlEncoder().withoutPadding().encodeToString(draw))
        receiver.export()
        db.scan(listOf(PseudonymVergleichSpeicher.K, PseudonymVergleichSpeicher.L, *otherValues),
            receiver.captured() + receiver.received())
    }

    fun vaultEntries(): Long =
        query("SELECT count(*) FROM blf_vault.blf_vault_entry WHERE tenant_id = ?") { it.getLong(1) }.single()

    /** Legt die Zeile des Siegelschlüssels an, wie eine andere Transaktion, die zuerst festschreibt. */
    fun seal() = app.unitOfWork.execute(scope) { tx ->
        check(stock.compareAndSetSeal(tx, tenant, null, PseudonymSealState("vault-1", start.minusSeconds(100))))
    }

    /** Schreibt den Eintrag zu [value] an [CARD], wie eine andere Transaktion, die zuerst festschreibt. */
    fun entry(value: String) {
        val writes = PseudonymWriteForms(keys.tokens, app.pseudonymVault, stock)
        val clear = PseudonymWriteValue(Pseudonymization.TOKENIZED, TypedValue.Text(value))
        app.unitOfWork.execute(scope) { writes.formsForVersion(it, tenant, TYPE, mapOf(CARD to clear), emptyMap()) }
    }

    /** Die konkurrierende Transaktion schreibt eine Version des Partners samt Tresoreintrag und Urheber. */
    fun writePartner(id: UUID, value: String) = app.unitOfWork.execute(scope) { tx ->
        val old = checkNotNull(objects.find(tx, tenant, PROBE, id, forUpdate = true))
        check(old.version == 1L && old.properties["kennung"] is PseudonymizedValue)
        val writes = PseudonymWriteForms(keys, app.pseudonymVault, stock)
        val attribute = AttributeContext(tenant, PROBE, "kennung")
        val written = writes.formForVersion(tx, attribute, Pseudonymization.TOKENIZED, TypedValue.Text(value)).value
        val changes = mapOf("kennung" to written)
        val next = old.copy(version = old.version + 1L, properties = old.properties + changes)
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(operator.issuer, operator.principalId)))
        check(objects.update(tx, tenant, next, old.version, emptyMap(), changes, mapOf("kennung" to causes)))
        objects.record(tx, tenant, PROBE, id, next.version,
            ObjectVersionProvenance(causes, changedAttributeIds = changes.keys))
    }

    fun sealed(): Boolean = app.unitOfWork.execute(scope) { stock.readSeal(it, tenant) != null }

    /** Schlüssel und Form der gespeicherten Gleichheitsformen an [id]. */
    fun equalityForms(id: UUID): List<Pair<String, String>> {
        val tables = "SELECT table_name FROM information_schema.columns " +
            "WHERE table_schema = 'public' AND column_name = "
        val names = query("$tables'form' EXCEPT ${tables}'value_form' EXCEPT SELECT ? WHERE false") { it.getString(1) }
        return names.flatMap { table ->
            query("SELECT key_id, form FROM \"$table\" WHERE tenant_id = ? AND id = '$id' ORDER BY key_id") {
                it.getString(1) to it.getString(2)
            }
        }
    }

    /** Während [work] endet jeder Aufruf der Tresorfunktion [function] mit einem Fehler, der kein Konflikt ist. */
    fun <T> withoutFunction(function: String, work: () -> T): T {
        val definition = query("SELECT pg_get_functiondef(p.oid) FROM pg_proc p JOIN pg_namespace n ON " +
            "n.oid = p.pronamespace WHERE n.nspname = 'blf_vault' AND p.proname = '$function' AND ? <> ''") {
            it.getString(1)
        }.single()
        val body = Regex("AS \\\$function\\\$.*\\\$function\\\$", RegexOption.DOT_MATCHES_ALL)
        val failing = definition.replace("LANGUAGE sql", "LANGUAGE plpgsql").replace(body) {
            "AS \$function\$ BEGIN RAISE EXCEPTION 'gestellt' USING ERRCODE = '58030'; END \$function\$"
        }
        execute(failing)
        try {
            return work()
        } finally {
            execute(definition)
        }
    }

    fun executions(id: UUID): Long = query(
        "SELECT count(*) FROM blf_audit WHERE tenant_id = ? AND action = 'REIDENTIFICATION' AND outcome = 'EXECUTED' " +
            "AND payload::jsonb #>> '{reidentification,phase}' = 'EXECUTED' " +
            "AND payload::jsonb #>> '{reidentification,grantId}' = '$id'",
    ) { it.getLong(1) }.single()

    fun disable(id: UUID) = execute(
        "UPDATE iam_identity_lifecycle SET state = 'DISABLED', reason = 'SECURITY_HOLD' " +
            "WHERE tenant_id = '${tenant.value}' AND identity_id = '$id'",
    )

    private fun execute(sql: String) = DriverManager.getConnection(url).use { admin ->
        admin.createStatement().use { it.execute(sql) }
    }

    private fun <T> query(sql: String, read: (ResultSet) -> T): List<T> =
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, tenant.value)
                statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
            }
        }

    override fun close() {
        receiver.use { app.close() }
    }

    companion object {
        const val PROBE = "vergleich"
        const val TYPE = "identity"
        const val ORDER = "pseudonym_auftrag"
        const val ALIAS = "x_alias"
        const val CARD = "x_card"
        const val TEAM = "x_team"
        const val NOTE = "x_note"
        private fun runtimeRole(url: String) = url.substringBefore('?').substringAfterLast('/') + "_app"
        private const val DRAIN_LIMIT = 20
        private val registry = Basiskomposition.registry(listOf(ProzessPseudonymTypes), "referenzanwendung")

        fun schema() = Referenzschema.registry(registry)

        /** Legt die Rollen und den Tresor der Datenbank [url] an; einmal je Datenbank. */
        fun install(url: String) = DriverManager.getConnection(url).use { admin ->
            val runtime = runtimeRole(url)
            val owner = runtime + "_vault_owner"
            admin.createStatement().use { sql ->
                sql.execute("CREATE ROLE $owner NOLOGIN; CREATE ROLE $runtime LOGIN")
                sql.execute(PostgresVaultSetup.sql(owner, runtime))
                sql.execute("GRANT USAGE ON SCHEMA public TO $runtime")
                sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO $runtime")
            }
        }

        private fun text(value: String): TypedValue = TypedValue.Text(value)

        private fun texts(vararg values: Pair<String, String>): Map<String, ObjectValue> =
            values.associate { (id, value) -> id to text(value) }

        private fun own(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""

        private fun literal(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""

        private fun rule(way: String) = """{"ruleId":"ist_$way","typeId":"$ORDER",
            "when":{"op":"eq","args":[${own("x_way")},${literal(way)}]},
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"Weg"}}"""

        private fun update(step: String, properties: String, next: String = "END") =
            """{"stepId":"$step","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","next":"$next","fields":{
                "typeId":${literal(TYPE)},"objectId":${own("x_target")},"properties":{$properties}}}"""

        private fun paket(rules: List<String>, steps: List<String>) = """
            {"formatVersion":"1","packageId":"prozess-pseudonym","version":"1","schemaRefs":["$ORDER","$TYPE"],
             "rules":[${rules.joinToString(",")}],
             "processes":[{"id":"pflegen",
               "trigger":{"eventType":"ObjectChanged.v2","typeId":"$ORDER","change":"CREATED"},
               "steps":[${steps.joinToString(",")}]}]}
        """.trimIndent()

        private val ROLE = Basiskomposition.ROLLE_BERICHTE

        private fun role(id: String, kind: String) =
            """{"stepId":"$id","type":"APPLY_COMMAND","commandType":"$kind","next":"END","fields":{
              "identityId":${own("x_target")},"roleId":{"op":"literal","type":"UUID","value":"$ROLE"}}}"""

        /** Ein Partnerauftrag gibt eine Rolle. Der zweite Auftrag beendet sie bei abweichender Karte. */
        val ENTZUG = paket(listOf(rule("geben"), """{"ruleId":"abweichung","typeId":"$ORDER",
            "when":{"op":"ne","args":[${own(CARD)},{"op":"attr","source":"resource","name":"$CARD",
              "path":["x_partner"]}]},"effect":{"kind":"DECIDE","decision":"JA","explanation":"Karte"}}"""),
            listOf(
                """{"stepId":"start","type":"EVALUATE_RULE","ruleId":"ist_geben"}""",
                """{"stepId":"weg","type":"BRANCH","on":"start","then":"geben","otherwise":"setzen"}""",
                role("geben", "ASSIGN_ROLE"),
                """{"stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                    "typeId":${literal(ORDER)},"objectId":${own("\$id")},"properties":{"$CARD":${own("x_value")}}}}""",
                """{"stepId":"lesen","type":"EVALUATE_RULE","ruleId":"abweichung"}""",
                """{"stepId":"wahl","type":"BRANCH","on":"lesen","then":"nehmen","otherwise":"behalten"}""",
                role("nehmen", "END_ASSIGNMENT"),
                update("behalten", """"$NOTE":${literal("bleibt")}"""),
            ))

        /** Setzt je nach Weg [CARD], [ALIAS] oder [CARD] samt [TEAM] auf den Wert des Auftrags, sonst allein [NOTE]. */
        val SETZEN = listOf(CARD, ALIAS, TEAM).let { ways ->
            val set = mapOf(CARD to """"$CARD":${own("x_value")}""", ALIAS to """"$ALIAS":${own("x_value")}""",
                TEAM to """"$CARD":${own("x_value")},"$TEAM":${literal("team")}""")
            paket(ways.map(::rule), ways.flatMapIndexed { index, way ->
                val otherwise = ways.getOrNull(index + 1)?.let { "pruefen_$it" } ?: "sonst"
                listOf("""{"stepId":"pruefen_$way","type":"EVALUATE_RULE","ruleId":"ist_$way"}""",
                    """{"stepId":"wahl_$way","type":"BRANCH","on":"pruefen_$way","then":"setzen_$way",
                        "otherwise":"$otherwise"}""")
            } + ways.map { update("setzen_$it", set.getValue(it)) } +
                update("sonst", """"$NOTE":${literal("unbeteiligt")}"""))
        }

        /** Legt eine Identität mit [CARD] und [ALIAS] aus dem Wert des Auftrags an. */
        val ANLEGEN = paket(emptyList(), listOf("""{"stepId":"anlegen","type":"APPLY_COMMAND",
            "commandType":"CREATE_OBJECT","fields":{"typeId":${literal(TYPE)},
            "properties":{"$CARD":${own("x_value")},"$ALIAS":${own("x_value")}}}}"""))

        /** Meldet die Anlage einer Identität mit einem Ereignis des Typs [type]. */
        fun melden(type: String) = """{"formatVersion":"1","packageId":"prozess-pseudonym","version":"1",
            "schemaRefs":["$TYPE"],"rules":[],"processes":[{"id":"melden",
            "trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE","change":"CREATED"},
            "steps":[{"stepId":"melden","type":"EMIT_EVENT","eventType":"$type"}]}]}"""

        /** Der Auftrag liefert den zweiten Teil des neuen Werts. Der erste kommt aus dem Ausdruck. */
        fun setzenMitVergleich(nebenlaeufig: Boolean): String {
            val value = """{"op":"concat","args":[${literal("canary-")},${own("x_value")}]}"""
            val target = if (nebenlaeufig) PROBE else TYPE
            val attribute = if (nebenlaeufig) "kennung" else CARD
            val other = """{"op":"attr","source":"resource","name":"$attribute","path":["partner"]}"""
            val unequal = """{"op":"ne","args":[${own(attribute)},$other]}"""
            val validation = """{"ruleId":"verschieden","typeId":"$PROBE","when":{"op":"coalesce","args":[
                {"op":"not","args":[$unequal]},{"op":"literal","type":"BOOLEAN","value":false}]},
                "effect":{"kind":"REJECT","code":"Equal"}}"""
            return """{"formatVersion":"1","packageId":"prozess-pseudonym","version":"1",
                "schemaRefs":["$ORDER","$target"],"rules":[${if (nebenlaeufig) validation else ""}],
                "processes":[{"id":"setzen","trigger":{"eventType":"ObjectChanged.v2","typeId":"$ORDER","change":"CREATED"},
                "steps":[{"stepId":"schreiben","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                "typeId":${literal(target)},"objectId":${own("x_target")},"properties":{"$attribute":$value}}}]}]}"""
        }

        private fun model(): ByteArray {
            val identity = mapOf("typeId" to TYPE)
            val order = mapOf("typeId" to ORDER)
            fun rule(id: String, actions: List<String>, resource: Any) =
                mapOf("ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions, "resource" to resource)
            val writing = listOf("object.create", "object.update", "attribute.write", "object.read")
            val probe = mapOf("typeId" to PROBE)
            val rules = listOf(
                rule("write_probe", writing + "object.delete", probe),
                rule("link_probe", listOf("relation.create", "relation.delete"), probe) + ("target" to "ANY"),
                rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
                rule("write_identity", writing, identity), rule("write_order", writing, order),
                rule("link", listOf("relation.create"), order) + ("target" to "ANY"),
                rule("reidentify", listOf("pseudonym.reidentify.request", "pseudonym.reidentify.approve",
                    "attribute.read"), identity),
            ) + listOf(ALIAS, CARD, TEAM).map { attribute ->
                rule("same_$attribute", listOf("object.delete"), identity) + mapOf(
                    "condition" to mapOf("op" to "eq", "args" to listOf("resource", "subject").map { source ->
                        mapOf("op" to "attr", "source" to source, "name" to attribute)
                    }),
                )
            }
            val objectId = "00000000-0000-0000-0000-000000000301"
            val case = mapOf("caseId" to "write", "expected" to "ALLOW",
                "state" to mapOf(
                    "identities" to emptyList<Any>(), "principals" to emptyList<Any>(),
                    "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
                    "objects" to listOf(order + mapOf("objectId" to objectId, "attributes" to emptyMap<String, Any>(),
                        "undetermined" to emptyList<String>())),
                ),
                "request" to mapOf(
                    "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
                    "action" to "object.update",
                    "resource" to order + mapOf("kind" to "OBJECT", "objectId" to objectId),
                ))
            val policy = mapOf("rules" to rules, "testCases" to listOf(case),
                "protectedAttributes" to emptyList<String>())
            return CanonicalJson.write(mapOf(
                "formatVersion" to "1", "packageId" to "prozess-pseudonym-policy", "version" to "1",
                "policyModel" to policy,
            )).toByteArray()
        }
    }
}

/**
 * Schlüssel aus [material]. [onActiveSeal] und [onSeal] laufen je einmal beim nächsten Aufruf, vor dessen Ergebnis und
 * in einem eigenen Thread, also in einer anderen Transaktion. [drawn] hält die über diesen Provider gezogenen Tokenbytes fest.
 */
internal class GestellteSchluessel(
    val material: MemoryPseudonymKeys = MemoryPseudonymKeys(null, confirmationRequired = false),
) : PseudonymKeyProvider by material {
    var onActiveSeal: (() -> Unit)? = null
    var onSeal: (() -> Unit)? = null
    val tokens = FailingKeys(material).apply {
        val random = Random(242)
        tokenBytes = { random.nextBytes(it) }
    }
    val drawn = mutableListOf<ByteArray>()
    @Volatile var unavailable = false
    @Volatile var destroyed: Instant? = null
    var vaultUnavailable = false
    val sealReads = ThreadLocal.withInitial { 0 }

    private fun elsewhere(work: () -> Unit) {
        FutureTask(work, Unit).also { Thread(it).start() }.get(20, TimeUnit.SECONDS)
    }

    override fun keys(tenantId: TenantId) = material.keys(tenantId).map {
        check(!unavailable)
        if (it.keyId == "mac-1" && destroyed != null) it.copy(destroyedAt = destroyed) else it
    }

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
        if (purpose == KeyPurpose.VAULT) {
            sealReads.set(sealReads.get() + 1)
            check(!vaultUnavailable)
        }
        if (purpose == KeyPurpose.VAULT) onActiveSeal.also { onActiveSeal = null }?.let(::elsewhere)
        return material.activeKeyId(tenantId, purpose)
    }

    override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray {
        onSeal.also { onSeal = null }?.let(::elsewhere)
        return material.seal(tenantId, keyId, plaintext, aad)
    }

    override fun randomBytes(n: Int): ByteArray = tokens.randomBytes(n).also { drawn += it }
}

private object ProzessPseudonymTypes : TypeModuleProvider {
    override val types = listOf(Role::class.java, PseudonymAuftrag::class.java, PseudonymPerson::class.java,
        Vergleichsobjekt::class.java)
}

@ObjectType(ProzessPseudonymFixture.ORDER)
@Relation(id = "x_partner", target = ProzessPseudonymFixture.ORDER, min = 0, max = 1)
private data class PseudonymAuftrag(
    val x_target: UUID?, val x_way: String?, val x_value: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val x_card: String?,
    @Unique val x_unique: String?,
    @Unique @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val x_hash: String?,
    @Unique @Pseudonymized(PseudonymizationMode.TOKENIZED) val x_token: String?,
    val x_other: UUID?, val x_divisor: Long?,
)

@ObjectType(ProzessPseudonymFixture.PROBE)
@Relation(id = "partner", target = ProzessPseudonymFixture.PROBE, min = 0, max = 1)
@Relation(id = "zugang", target = ProzessPseudonymFixture.PROBE, min = 0, max = 1)
private data class Vergleichsobjekt(
    val inhaber: UUID?,
    val ziel: UUID?,
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val merkmal: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val kennung: String?,
)

@ExtendsType(ProzessPseudonymFixture.TYPE)
private data class PseudonymPerson(
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val x_alias: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val x_card: String?,
    val x_team: String?,
    val x_note: String?,
)
