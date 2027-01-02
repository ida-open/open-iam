package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.iam.types.access.Role
import java.sql.Connection
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Registrierte Komposition mit aktivem Modell, Rolle [ROLE] mit [rolePermissions] ohne Genehmigung, dem Paket [PACKAGE] mit
 * den Prozessen des Referenzpakets und dem Principal [operator], dessen Zuordnung auf die Identität [own] zeigt. Das
 * Modell erlaubt jedem das Schreiben von Identitäten und verbietet `object.delete` an Identitäten für Inhaber von
 * [forbidden]; nennt das Verbot nicht `reports.read`, nennt eine Erlaubnis `reports.read`. Mit [hold] wartet jede
 * Instanz nach ihrem Befehl in einem Zeitgeberschritt, sodass die Ablage des Befehls bis [repeat] besteht. Ist [paket]
 * gesetzt, ersetzt es das Paket [PACKAGE]. Identitäten führen neben den Attributen der Referenzanwendung `x_delegate`
 * vom Typ `UUID`. Bei [independentlyCreatedIdentity] liefert die zweite Person die Ausgangswerte.
 * [wrap] umhüllt jede Verbindung der Komposition, nicht die Abfragen der Fixture. Ein Fall je
 * Mandant; die Uhr steht, bis ein Fall [advance] ruft.
 */
internal class ProzessRechteFixture(
    private val url: String,
    name: String,
    private val archive: PostgresArchive,
    private val forbidden: String = Basiskomposition.REPORTS_READ,
    private val hold: Boolean = false,
    private val paket: ByteArray? = null,
    private val rolePermissions: List<String> = listOf(Basiskomposition.REPORTS_READ),
    private val independentlyCreatedIdentity: Boolean = false,
    private val wrap: (Connection) -> Connection = { it },
    private val aufbau: Bauart? = null,
) : AutoCloseable {
    val tenant = TenantId(name)
    private val scope = TransactionScope.Tenant(tenant)
    private var now = Instant.parse("2099-01-01T00:00:00Z")
    private val lookup = PgLookupKeys()
    private val signing = Freigabe()
    private val records = PostgresRecordStore()
    private val outbox = PostgresOutboxStore()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val operator = Actor("https://idp.example", "operator")
    private val operatorLink = UUID.randomUUID()

    /** Meldungen an den Sollzustand; [failNext] lässt die nächste scheitern. */
    val reported = mutableListOf<List<UUID>>()
    var failNext = false

    val operatorContext = context(operator)

    /** Ein Principal ohne Zuordnung zu einer Identität. */
    val otherContext = context(Actor("https://idp.example", "zweiter"))

    val own: UUID = seed()
    val app = composition().also {
        it.allowlistPort.apply(scope, signing.eintraege)
        submit(it, model(forbidden))
        submit(it, paket ?: processes(hold))
    }

    private fun context(actor: Actor) = SecurityContext(actor.principalId, "USER", actor.issuer, tenant.value, null,
        setOf("iam-admin"), now, UUID.randomUUID().toString())

    /** Eine weitere Komposition auf demselben Bestand mit derselben Uhr und der Gruppe [groupSize]. */
    fun replica(groupSize: Int) = composition(groupSize)

    private fun composition(groupSize: Int = ProcessKernel.EVENT_CAUSES_CLEANUP_BATCH_SIZE): Aufbau {
        val basis = Grundlage({ wrap(connect()) }, registry, clock = Clock { now }, tenantModel = true)
        return aufbau.start(basis) {
            Basiskomposition(
                basis.connections, basis.grants, basis.clock, eventCausesCleanupBatchSize = groupSize,
                registry = basis.registry, identityLookupKeys = lookup, identityDeletionArchive = archive,
                identityMarkArchive = archive,
                assignmentParticipant = DesiredStateParticipant { _, _, identityIds, _, _ ->
                    if (failNext) {
                        failNext = false
                        error("Sollzustand nicht erreichbar")
                    }
                    reported += identityIds
                },
            )
        }
    }

    private fun connect() = DriverManager.getConnection(url)

    private fun seed(): UUID = composition().use { setup ->
        lookup.register(tenant)
        setup.unitOfWork.execute(TransactionScope.Installation) {
            setup.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        setup.unitOfWork.execute(scope) {
            records.insert(it, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            records.insert(it, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to text("UTC"))))
        }
        val creator = if (independentlyCreatedIdentity) otherContext else operatorContext
        val own = UUID.randomUUID()
        setup.unitOfWork.execute(scope) { tx ->
            val schema = checkNotNull(registry.snapshot("identity")).version
            val fields = mapOf("x_department" to text("vertrieb"))
            val causes = CauseSet.of(setOf(CauseOrigin.COMMAND),
                setOf(ActorRecord(checkNotNull(creator.issuer), creator.principalId)))
            objects.insert(tx, tenant, ObjectInstance(tenant, own, "identity", schema, 1, fields), emptyMap(),
                (fields.keys + "\$id").associateWith { causes })
            insertActiveLifecycle(tx, tenant, own, now)
            val values = mapOf(
                "name" to text("berichte"), "description" to text("Berichte lesen"),
                "permissions" to ObjectValue.TextList(rolePermissions),
                "owners" to ObjectValue.TextList(listOf("[\"https://idp.example\",\"operator\"]")),
                "approvalRequired" to TypedValue.Bool(false), "approvalStages" to ObjectValue.TextList(listOf("OWNERS")),
                "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
            )
            val version = checkNotNull(registry.snapshot("role")).version
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, ROLE, "role", version, 1, values))
            records.insert(tx, tenant, "iam_principal_link", Record(PrincipalPair.records(operator).fields + mapOf(
                "link_id" to RecordValue.Uuid(operatorLink), "identity_id" to RecordValue.Uuid(own),
                "version" to TypedValue.Integer(1), "key_id" to text("active"),
                "principal_key" to text(lookup.digest(tenant, operator, "active")),
            )))
        }
        own
    }

    /** Reicht das Regelpaket [bytes] ein und aktiviert es. */
    fun activate(bytes: ByteArray) = submit(app, bytes)

    /** Objektereignisse der Prozessschritte in der Reihenfolge der Kette. */
    fun processAudits(): List<AuditEventDraft> = app.unitOfWork.execute(scope) { tx ->
        app.auditChain.records(tx, scope, null, 1_000).map { it.event.draft }
            .filter { it.actor.principalId == "process" && it.action == "OBJECT_UPDATE" }
    }

    /** Status und gescheiterte Versuche der Instanz [instance]. */
    fun instanceAttempts(instance: UUID): Pair<String, Long> =
        query("SELECT status, step_attempts FROM blf_process_instance WHERE tenant_id = ? " +
            "AND instance_id = '$instance'") { it.getString(1) to it.getLong(2) }.single()

    private fun submit(app: Aufbau, bytes: ByteArray) {
        val stand = app.rules.submit(operatorContext, bytes, signing.nachweis(tenant, bytes)).stand
        app.rules.activate(operatorContext, stand.packageId, stand.version, stand.digest)
    }

    /** Legt eine Identität mit [department] an; [context] ist der auslösende Principal. */
    fun create(context: SecurityContext, department: String, command: String): UUID =
        app.commands.create(context, ObjectCreation(command, "identity", mapOf("x_department" to text(department))))
            .objectId

    /** Setzt die Abteilung von [identity]; [context] ist der auslösende Principal. */
    fun move(context: SecurityContext, identity: UUID, department: String, command: String) =
        update(context, identity, "x_department", department, command)

    /** Setzt `x_delegate` von [identity] auf [target]; [context] ist der auslösende Principal. */
    fun delegate(context: SecurityContext, identity: UUID, target: UUID, command: String) =
        update(context, identity, "x_delegate", target.toString(), command)

    /** Schreibt Ausgangs- und Folgeposition in einer Version für den Prozess mit Eigenkopie. */
    fun copyInput(context: SecurityContext, subject: UUID, target: UUID, marker: String? = null) {
        val version = objectState(subject).version
        val properties = buildMap {
            put("x_delegate", text(target.toString()))
            put("x_copy", text(target.toString()))
            marker?.let { put("x_marker", text(it)) }
        }
        app.commands.update(context, ObjectUpdate("ausgang", "identity", subject, version, properties))
    }

    /** Aktuelle Version und Attribute des Prüfobjekts im Mandanten. */
    fun objectState(subject: UUID) = app.unitOfWork.execute(scope) { tx ->
        checkNotNull(objects.find(tx, tenant, "identity", subject, forUpdate = false))
    }

    /** Die übrigen Bezüge der Version bleiben beim Nachstellen einer fehlenden Feldherkunft lesbar. */
    fun removeCopyProof(subject: UUID, version: Long) = connect().use { connection ->
        connection.prepareStatement(
            "UPDATE obj_identity_history SET provenance = jsonb_set(provenance::jsonb, '{processWrite,fields}', " +
                "(SELECT coalesce(jsonb_agg(f), '[]'::jsonb) FROM jsonb_array_elements(" +
                "provenance::jsonb #> '{processWrite,fields}') f WHERE f->>'attributeId' <> 'x_copy')) " +
                "WHERE tenant_id = ? AND id = ? AND version = ?",
        ).use { statement ->
            statement.setString(1, tenant.value)
            statement.setObject(2, subject)
            statement.setLong(3, version)
            check(statement.executeUpdate() == 1)
        }
    }

    /** Stellt für die Wiederholung [before] als aktuellen Schritt einer noch laufenden Instanz her. */
    fun replayStep(instance: UUID, before: String, after: String) {
        app.unitOfWork.execute(scope) { tx ->
            check(records.update(tx, tenant, "blf_process_instance", listOf(RecordValue.Uuid(instance)),
                Record(mapOf("current_step" to text(after), "status" to text("RUNNING"))),
                Record(mapOf("current_step" to text(before)))))
        }
    }

    /**
     * Schreibt das berechnete `x_display_name` von [identity] mit Beleg und [context] als Urheber direkt im Speicher,
     * ohne Neuberechnung und ohne Ereignis; `null` ist der unbestimmte Wert.
     */
    fun calculated(context: SecurityContext, identity: UUID, value: String?) = app.unitOfWork.execute(scope) { tx ->
        val name = "x_display_name"
        val old = checkNotNull(objects.find(tx, tenant, "identity", identity, forUpdate = true))
        val written: ObjectValue = value?.let(::text) ?: UndeterminedValue
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND),
            setOf(ActorRecord(checkNotNull(context.issuer), context.principalId)))
        val next = old.copy(version = old.version + 1, properties = old.properties + (name to written))
        check(objects.update(tx, tenant, next, old.version, emptyMap(), mapOf(name to written), mapOf(name to causes)))
        objects.record(tx, tenant, "identity", identity, next.version,
            ObjectVersionProvenance(causes, changedAttributeIds = setOf(name)))
    }

    private fun update(context: SecurityContext, identity: UUID, attribute: String, value: String, command: String) {
        val version = app.unitOfWork.execute(scope) { tx ->
            checkNotNull(objects.find(tx, tenant, "identity", identity, forUpdate = false)).version
        }
        app.commands.update(context, ObjectUpdate(command, "identity", identity, version, mapOf(attribute to text(value))))
    }

    /**
     * Ordnet den Principal [operator] heute [identity] zu: Die Zeile der Zuordnung und der Zähler der Zuordnungen
     * (SPEC-346 Nr. 10) ändern sich direkt im Speicher, ohne Anforderung und Zustimmung nach SPEC-346 Nr. 5.
     */
    fun relinkOperator(identity: UUID) = app.unitOfWork.execute(scope) { tx ->
        val state = checkNotNull(records.get(tx, tenant, "iam_principal_state", emptyList(), LockMode.EXCLUSIVE))
        val revision = (state.fields.getValue("revision") as TypedValue.Integer).value
        check(records.update(tx, tenant, "iam_principal_state", emptyList(),
            Record(mapOf("revision" to TypedValue.Integer(revision))),
            Record(mapOf("revision" to TypedValue.Integer(revision + 1)))))
        check(records.update(tx, tenant, "iam_principal_link", listOf(RecordValue.Uuid(operatorLink)),
            Record(emptyMap()), Record(mapOf("identity_id" to RecordValue.Uuid(identity)))))
    }

    /** Setzt die Instanzen fort, die auf ein geschriebenes Ereignis warten (`EVENT_PROCESSING`). */
    fun processEvents() {
        repeat(DRAIN_LIMIT) {
            if (!app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(tenant)).more) return
        }
        error("Ereignisse enden nicht")
    }

    /** Führt fällige Schritte aus, bis keiner mehr fällig ist. */
    fun drain() {
        repeat(DRAIN_LIMIT) {
            if (app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed == 0) return
        }
        error("Schritte enden nicht")
    }

    /**
     * Setzt die Instanz [definition] zu [subject] auf ihren Schritt [step] zurück und lässt ihn erneut laufen: derselbe
     * Schritt mit derselben `commandId`.
     */
    fun repeat(definition: String, subject: UUID, step: String) {
        val instance = query("SELECT instance_id FROM blf_process_instance WHERE tenant_id = ? AND definition_id = " +
            "'$definition' AND subject_id = '$subject'") { UUID.fromString(it.getString(1)) }.single()
        app.unitOfWork.execute(scope) { tx ->
            check(records.update(tx, tenant, "blf_process_instance", listOf(RecordValue.Uuid(instance)),
                Record(mapOf("current_step" to text(HOLD))),
                Record(mapOf("current_step" to text(step), "wait_until" to null,
                    "next_run_at" to RecordValue.DateTime(now))))) { "Instanz wartet nicht" }
        }
        drain()
    }

    /** Führt fällige Schritte aus, bis die laufende Instanz [instance] auf ihrem Schritt [step] steht. */
    fun stepUntil(instance: UUID, step: String) {
        repeat(DRAIN_LIMIT) {
            val (status, current) = query("SELECT status, current_step FROM blf_process_instance WHERE tenant_id = ? " +
                "AND instance_id = '$instance'") { it.getString(1) to it.getString(2) }.single()
            check(status == "RUNNING") { "Instanz $instance ist $status" }
            if (current == step) return
            check(app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed > 0) {
                "Instanz $instance steht auf $current"
            }
        }
        error("Instanz $instance erreicht $step nicht")
    }

    /** Herkunftsbeleg der Version [version] von [identity] aus ihrer Historie; ohne Zeile keiner. */
    fun provenance(identity: UUID, version: Long): String? =
        query("SELECT provenance FROM obj_identity_history WHERE tenant_id = ? AND id = '$identity' " +
            "AND version = $version") { it.getString(1) }.singleOrNull()

    /** Die laufenden Instanzen [definition] zu [subject], geordnet nach der Version ihres Ereignisses. */
    fun running(definition: String, subject: UUID): List<UUID> =
        query("SELECT instance_id FROM blf_process_instance WHERE tenant_id = ? AND definition_id = '$definition' " +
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

    /** Ausgänge der Audit-Ereignisse [action] des Mandanten. */
    fun outcomes(action: String): List<String> =
        query("SELECT outcome FROM blf_audit WHERE tenant_id = ? AND action = '$action' ORDER BY sequence") {
            it.getString(1)
        }

    /** Zustand der Instanz [instance]. */
    fun instanceStatus(instance: UUID): String =
        query("SELECT status FROM blf_process_instance WHERE tenant_id = ? AND instance_id = '$instance'") {
            it.getString(1)
        }.single()

    /** Payloads der Audit-Ereignisse [action] des Mandanten. */
    fun payloads(action: String): List<String?> =
        query("SELECT payload FROM blf_audit WHERE tenant_id = ? AND action = '$action' ORDER BY sequence") {
            it.getString(1)
        }

    /** Stand des Rechtezählers (`blf_policy_revision`) und des Zählers der Principal-Zuordnungen des Mandanten. */
    fun counters(): Map<String, Long> =
        query("SELECT revision FROM blf_policy_revision WHERE tenant_id = ?") { "rechte" to it.getLong(1) }.toMap() +
            query("SELECT revision FROM iam_principal_state WHERE tenant_id = ?") { "principals" to it.getLong(1) }
                .toMap()

    /** Adresse der Instanz [instance] für `processSteps.advance`. */
    fun ref(instance: UUID): ProcessExecutionRef =
        query("SELECT correlation_id FROM blf_process_instance WHERE tenant_id = ? AND instance_id = '$instance'") {
            ProcessExecutionRef(tenant, instance, it.getString(1))
        }.single()

    /** Wegwechselzahl, `branch_returns` als JSON ohne Leerzeichen und Status der Instanz [instance]. */
    fun wege(instance: UUID): Triple<Long, String, String> =
        query("SELECT path_changes, branch_returns, status FROM blf_process_instance WHERE tenant_id = ? " +
            "AND instance_id = '$instance'") {
            Triple(it.getLong(1), it.getString(2).replace(" ", ""), it.getString(3))
        }.single()

    /** Die Folgeinstanzen der Elterninstanz [parent]. */
    fun followUps(parent: UUID): List<UUID> =
        query("SELECT instance_id FROM blf_process_instance WHERE tenant_id = ? " +
            "AND follow_up_of IS NOT NULL AND follow_up_of::text LIKE '%$parent%'") { UUID.fromString(it.getString(1)) }

    /** Ereignisversion der Instanz [instance]. */
    fun triggerVersion(instance: UUID): Long =
        query("SELECT trigger_object_version FROM blf_process_instance WHERE tenant_id = ? " +
            "AND instance_id = '$instance'") { it.getLong(1) }.single()

    /** Setzt per SQL den Herkunftsbeleg der Version [version] von [identity] in ihrer Historie auf `NULL`. */
    fun dropProvenance(identity: UUID, version: Long) = connect().use { connection ->
        connection.prepareStatement(
            "UPDATE obj_identity_history SET provenance = NULL WHERE tenant_id = ? AND id = ? AND version = ?",
        ).use { statement ->
            statement.setString(1, tenant.value)
            statement.setObject(2, identity)
            statement.setLong(3, version)
            check(statement.executeUpdate() == 1) { "Version $version von $identity fehlt" }
        }
    }

    /**
     * Löscht [identity] in ihrem Speicher samt Versionen. Grenze: Die Basiskomposition führt keinen Löschbefehl für
     * Identitäten; der Objektbefehl weist den Typ mit Pflichtteilnehmer mit `POLICY_UNAVAILABLE` ab.
     */
    fun remove(identity: UUID) {
        app.unitOfWork.execute(scope) { tx ->
            val version = checkNotNull(objects.find(tx, tenant, "identity", identity, forUpdate = true)).version
            check(objects.delete(tx, tenant, "identity", identity, version)) { "$identity nicht gelöscht" }
        }
    }

    /** Markiert jeden Eintrag der Outbox des Mandanten als gesendet und entfernt ihn mit `purgeSent`. */
    fun purgeOutbox(): Int {
        val ids = query("SELECT event_id FROM blf_outbox WHERE tenant_id = ?") { UUID.fromString(it.getString(1)) }
        return app.unitOfWork.execute(scope) { tx ->
            ids.forEach { check(outbox.markSent(tx, tenant, it, now)) { "Eintrag $it nicht markiert" } }
            outbox.purgeSent(tx, tenant, now.plusSeconds(1), ids.size + 1)
        }
    }

    /** Gespeicherter Schreibbeleg der regulär ausgeführten Objektänderung. */
    fun processWrite(identity: UUID, version: Long): Map<*, *> =
        (JsonReader.read(checkNotNull(provenance(identity, version))) as Map<*, *>)["processWrite"] as Map<*, *>

    /** Der erwartete Stand einer Eingangsposition oder Zuweisungslage wird vor dem Befehl gelesen. */
    fun standCause(stand: StandKey): CauseSet = app.unitOfWork.execute(scope) { tx ->
        PostgresStandCauseStore(objects).read(tx, tenant, stand, null)
    }

    /** Tatsächlich geschriebene Urheber der gebundenen Prüfversion. */
    fun versionCauses(identity: UUID, version: Long): CauseSet = CauseSetCodec.read(query(
        "SELECT provenance->>'causes' FROM obj_identity_history WHERE tenant_id = ? AND id = '$identity' " +
            "AND version = $version",
    ) { it.getString(1) }.single())

    /** Urheber der festgeschriebenen Prozessgrundlage. */
    fun instanceCauses(instance: UUID): CauseSet = CauseSetCodec.read(query(
        "SELECT causes FROM blf_process_instance WHERE tenant_id = ? AND instance_id = '$instance'",
    ) { it.getString(1) }.single())

    /** Gespeicherte Urheber der regulären Prüfrolle. */
    fun assignmentCauses(identity: UUID): CauseSet = CauseSetCodec.read(query(
        "SELECT origin_causes FROM iam_role_assignment WHERE tenant_id = ? AND identity_id = '$identity' " +
            "AND role_id = '$ROLE'",
    ) { it.getString(1) }.single())

    /** Kandidat und Empfänger der über Regelentscheidung und Ausführungsaudit belegten Rollenzuweisung. */
    fun assignedCandidate(instance: UUID): Pair<String, UUID> = query("""
        SELECT result->'processBasis'->>'candidate', a.identity_id
        FROM blf_process_instance p
        CROSS JOIN LATERAL jsonb_array_elements(p.results) AS steps(result)
        JOIN iam_role_assignment a ON a.tenant_id = p.tenant_id AND a.origin_decision_id = result->>'decisionId'
        JOIN blf_audit audit ON audit.tenant_id = p.tenant_id AND audit.correlation_id = p.correlation_id
            AND audit.object_kind = 'ROLE_ASSIGNMENT' AND audit.object_id = a.assignment_id
        WHERE p.tenant_id = ? AND p.instance_id = '$instance' AND result->>'stepId' = 'pruefen'
            AND a.role_id = '$ROLE' AND audit.action = 'ROLE_ASSIGNMENT_CHANGE' AND audit.outcome = 'EXECUTED'
    """.trimIndent()) { it.getString(1) to UUID.fromString(it.getString(2)) }.single()

    /** Rückt die Uhr um [by], ohne Angabe über den Backoff eines Versuchs. */
    fun advance(by: Duration = Duration.ofHours(1)) {
        now = now.plus(by)
    }

    data class Assignment(val identity: UUID, val state: String, val endReason: String?, val origin: String)

    data class Instance(val definition: String, val subject: UUID, val status: String, val attempts: Long)

    data class Audit(val outcome: String, val reason: String?, val transition: String?)

    /** Zuweisungen, Relationen, Ereignisse, Audit, Instanzen und `assignmentRevision` des Mandanten. */
    data class State(
        val assignments: List<Assignment>,
        val relations: List<UUID>,
        val events: List<String>,
        val audits: List<Audit>,
        val instances: List<Instance>,
        val revisions: Map<UUID, Long>,
    )

    fun state(): State = State(
        query("SELECT identity_id, state, end_reason, origin_kind FROM iam_role_assignment WHERE tenant_id = ? " +
            "ORDER BY assignment_id") {
            Assignment(UUID.fromString(it.getString(1)), it.getString(2), it.getString(3), it.getString(4))
        },
        query("SELECT target_id FROM rel_role_assignment WHERE tenant_id = ? ORDER BY target_id") {
            UUID.fromString(it.getString(1))
        },
        query("SELECT body FROM blf_outbox WHERE tenant_id = ? AND type = 'RoleAssignmentChanged.v1' " +
            "ORDER BY occurred_at, event_id") { it.getString(1) },
        query("SELECT outcome, reason_code, governance FROM blf_audit WHERE tenant_id = ? " +
            "AND action = 'ROLE_ASSIGNMENT_CHANGE' ORDER BY sequence") {
            Audit(it.getString(1), it.getString(2), it.getString(3)?.let { g -> TRANSITION.find(g)?.groupValues?.get(1) })
        },
        query("SELECT definition_id, subject_id, status, step_attempts FROM blf_process_instance WHERE tenant_id = ? " +
            "ORDER BY definition_id, subject_id, status") {
            Instance(it.getString(1), UUID.fromString(it.getString(2)), it.getString(3), it.getLong(4))
        },
        query("SELECT identity_id, revision FROM iam_assignment_revision WHERE tenant_id = ?") {
            UUID.fromString(it.getString(1)) to it.getLong(2)
        }.toMap(),
    )

    private fun <T> query(sql: String, read: (java.sql.ResultSet) -> T): List<T> = connect().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    override fun close() = app.close()

    companion object {
        val ROLE: UUID = Basiskomposition.ROLLE_BERICHTE
        const val PACKAGE = "prozessrolle"
        const val HOLD = "halten"
        private const val DRAIN_LIMIT = 20
        private val TRANSITION = Regex("\"transition\":\"([A-Z_]+)\"")
        private val registry = Basiskomposition.registry(listOf(ProzessRechteTypes), "referenzanwendung")
        fun schema() = Referenzschema.registry(registry)

        private fun text(value: String) = TypedValue.Text(value)

        /**
         * Modell: Paketsteuerung und Identitäten für alle; `object.delete` an Identitäten verboten mit [forbidden].
         * Ist [forbidden] nicht `reports.read`, erlaubt `lesen` Inhabern von `reports.read` das Lesen von Identitäten.
         */
        fun model(forbidden: String): ByteArray {
            fun rule(id: String, actions: List<String>, resource: Any, effect: String = "ALLOWANCE") =
                mapOf("ruleId" to id, "effect" to effect, "actions" to actions, "resource" to resource)
            val identity = mapOf("typeId" to "identity")
            val rules = listOf(
                rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
                rule("write", listOf("object.create", "object.update", "attribute.write", "object.read"), identity),
                rule("verbot", listOf("object.delete"), identity, "PROHIBITION") + ("permission" to forbidden),
            ) + listOfNotNull((rule("lesen", listOf("object.read"), identity) +
                ("permission" to Basiskomposition.REPORTS_READ)).takeIf { forbidden != Basiskomposition.REPORTS_READ })
            val objectId = "00000000-0000-0000-0000-000000000300"
            val case = mapOf("caseId" to "write", "expected" to "ALLOW",
                "state" to mapOf(
                    "identities" to emptyList<Any>(), "principals" to emptyList<Any>(),
                    "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
                    "objects" to listOf(identity + mapOf("objectId" to objectId, "attributes" to
                        mapOf("x_department" to "vertrieb"), "undetermined" to emptyList<String>())),
                ),
                "request" to mapOf(
                    "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
                    "action" to "object.update", "resource" to identity + mapOf("kind" to "OBJECT", "objectId" to objectId),
                ))
            val policy = mapOf("rules" to rules, "testCases" to listOf(case), "protectedAttributes" to emptyList<String>())
            return CanonicalJson.write(mapOf(
                "formatVersion" to "1", "packageId" to "prozess-policy", "version" to "1", "policyModel" to policy,
            )).toByteArray()
        }

        /**
         * Die Regel `in_berichte` und die Prozesse des Referenzpakets 1.1.0, ohne berechnetes Attribut. Mit [hold] folgt
         * jedem Befehl der Zeitgeberschritt [HOLD] über einen Tag.
         */
        fun processes(hold: Boolean): ByteArray {
            val source = String(Basiskomposition.anzeigenameMitRolle())
            val start = source.indexOf("    {\n      \"ruleId\": \"display_name\"")
            val end = source.indexOf("    {\n      \"ruleId\": \"in_berichte\"")
            check(start in 0 until end) { "Aufbau des Referenzpakets geändert" }
            val text = (source.substring(0, start) + source.substring(end))
                .replace("\"packageId\": \"anzeigename\"", "\"packageId\": \"$PACKAGE\"")
                .replace("\"version\": \"1.1.0\"", "\"version\": \"1.0.0\"")
            if (!hold) return text.toByteArray()
            val pkg = entries(JsonReader.read(text))
            val processes = (pkg["processes"] as List<*>).map { process ->
                val fields = entries(process)
                val steps = (fields["steps"] as List<*>).map { step ->
                    val entry = entries(step)
                    if (entry["type"] == "APPLY_COMMAND") entry + ("next" to HOLD) else entry
                } + mapOf("stepId" to HOLD, "type" to "WAIT_FOR_TIMER", "durationSeconds" to "86400", "next" to "END")
                fields + ("steps" to steps)
            }
            return CanonicalJson.write(pkg + ("processes" to processes)).toByteArray()
        }

        private fun entries(value: Any?): Map<String, Any?> =
            (value as Map<*, *>).entries.associate { (key, entry) -> key as String to entry }
    }
}

private object ProzessRechteTypes : TypeModuleProvider {
    override val types = listOf(Role::class.java, ProzessDelegat::class.java)
}

/** Zwei Identitätsbezüge und ein Text für die Schreib- und Lesepositionen der Prozesse. */
@ExtendsType("identity")
private data class ProzessDelegat(val x_delegate: UUID?, val x_copy: UUID?, val x_marker: String?)
