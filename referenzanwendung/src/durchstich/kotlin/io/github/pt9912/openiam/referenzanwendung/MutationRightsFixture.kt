package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.Attribute
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.iam.types.access.Role
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.BLOCKER_TYPE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LINK_PROCESS
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LOCKED
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.OBJECT_PROCESS
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.OTHER_LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.PERMISSION
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.PLANNED
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.RESTORE_BLOCKER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.RESTORE_KEEPER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.RESTORE_OWNER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.RESTORE_PEER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.RESTORE_TYPE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_PERMISSION
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_PROCESS
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_ROLE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_VALUE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TYPE
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.time.Instant
import java.util.UUID

internal class MutationRightsFixture(
    private val url: String,
    name: String,
    private val archive: PostgresArchive,
    schemaRead: Boolean = false,
    private val messaging: CalculationMessaging? = null,
    private val aufbau: Bauart? = null,
) : AutoCloseable {
    val tenant = TenantId(name)
    val scope = TransactionScope.Tenant(tenant)
    var now = Instant.parse("2099-01-01T00:00:00Z")
        private set

    fun advance(duration: java.time.Duration) {
        now = now.plus(duration)
    }

    private val principal = Actor("https://idp.example", "operator")
    private val lookup = PgLookupKeys()
    private val signing =
        Freigabe(deklarationen = Basiskomposition.prozessDeklarationen(listOf(MutationRightsModel.DECLARED_EVENT)))
    val records = PostgresRecordStore()
    val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val jobs = PostgresRecalculationStore()
    private val outbox = PostgresOutboxStore()
    private val counter = PostgresCounterStore()
    val context = contextOf(if (schemaRead) "schema-reader" else principal.principalId)

    /**
     * Identitäten jeder Meldung der Zuweisungsschranke an den Sollzustand; der Teilnehmer der Komposition zeichnet sie
     * hier auf und leitet keinen Sollzustand ab.
     */
    val reported = mutableListOf<List<UUID>>()

    private val ids = seed()
    val app = replica().also { it.allowlistPort.apply(scope, signing.eintraege) }

    init {
        if (schemaRead) activateBytes(MutationRightsModel.schemaPolicy())
    }

    fun replica(probe: MutationRightsLockProbe? = null) = composition(probe)

    /** Komposition mit mandantenweitem Leserecht für die Abfrage des Regelgraphen. */
    fun schemaReader(sql: MutableList<String> = mutableListOf()) =
        composition(MutationRightsLockProbe(sql) {})

    private fun composition(probe: MutationRightsLockProbe? = null): Aufbau {
        val basis = Grundlage(
            ::connect, registry, clock = Clock { now }, tenantModel = true,
            lease = { take -> { take().let { probe?.observe(it) ?: it } } },
        )
        return aufbau.start(basis) {
            Basiskomposition(
                basis.connections, clock = basis.clock, registry = basis.registry, identityLookupKeys = lookup,
                identityDeletionArchive = archive, identityMarkArchive = archive, lease = basis.lease,
                declaredEventTypes = listOf(MutationRightsModel.DECLARED_EVENT), calculationMessaging = messaging,
                assignmentParticipant = DesiredStateParticipant { _, _, identityIds, _, _ -> reported += identityIds },
            )
        }
    }

    fun connect() = DriverManager.getConnection(url)

    private fun seed(): TestIds = composition().use { setup ->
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
        val values = mapOf("x_given_name" to text("nachher"), "x_department" to text("gesperrt"))
        val identity = UUID.randomUUID()
        val resource = UUID.randomUUID()
        val other = UUID.randomUUID()
        val employee = UUID.randomUUID()
        val service = UUID.randomUUID()
        setup.unitOfWork.execute(scope) {
            val version = checkNotNull(registry.snapshot("identity")).version
            for (id in listOf(identity, other, employee, service)) {
                objects.insertFixture(it, tenant, ObjectInstance(tenant, id, "identity", version, 1, values))
                insertActiveLifecycle(it, tenant, id, now, if (id == service) "SERVICE" else "PERSON")
            }
            val schema = checkNotNull(registry.snapshot(TYPE)).version
            objects.insertFixture(it, tenant, ObjectInstance(tenant, resource, TYPE, schema, 1,
                mapOf("name" to text("vorher"))))
            seedAssignments(it, listOf(identity, other, service))
            seedLink(it, principal, identity)
            seedLink(it, Actor(principal.issuer, SECOND_PRINCIPAL), identity)
            seedLink(it, Actor(principal.issuer, SERVICE_PRINCIPAL), service)
            setup.relations.insert(it, tenant,
                RelationInstance(tenant, UUID.randomUUID(), "identity_responsible", service, identity, 1), fixtureOperationCauses)
        }
        TestIds(identity, resource, other, employee, service)
    }

    /** Eine Rolle mit [PERMISSION] für Personen und Dienstidentitäten, je [identities] eine aktive Zuweisung. */
    private fun seedAssignments(tx: Transaction, identities: List<UUID>) {
        val role = UUID.randomUUID()
        val roleValues = mapOf(
            "name" to text("Leser"), "description" to text("Prüfrolle"), "permissions" to ObjectValue.TextList(listOf(PERMISSION)),
            "owners" to ObjectValue.TextList(listOf("[\"https://idp.example\",\"operator\"]")),
            "approvalRequired" to TypedValue.Bool(true), "approvalStages" to ObjectValue.TextList(listOf("OWNERS")),
            "identityKinds" to ObjectValue.TextList(listOf("PERSON", "SERVICE")),
        )
        val version = checkNotNull(registry.snapshot("role")).version
        objects.insertFixture(tx, tenant, ObjectInstance(tenant, role, "role", version, 1, roleValues))
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(principal.issuer, principal.principalId)))
        for (identity in identities) records.insert(tx, tenant, "iam_role_assignment", Record(mapOf(
            "assignment_id" to text(UUID.randomUUID().toString()), "identity_id" to text(identity.toString()),
            "role_id" to text(role.toString()), "valid_from" to text(now.minusSeconds(1).toString()),
            "state" to text("ACTIVE"), "origin_kind" to text("DIRECT"), "origin_causes" to text(CauseSetCodec.write(causes)),
            "live_key" to text("rights-probe-$identity"), "version" to TypedValue.Integer(1),
        )))
    }

    /** Die Rolle [TEAM_ROLE] mit [TEAM_PERMISSION] für Personen, ohne Genehmigung. */
    private fun insertTeamRole(tx: Transaction) {
        val values = mapOf(
            "name" to text("team"), "description" to text("Prozessrolle"),
            "permissions" to ObjectValue.TextList(listOf(TEAM_PERMISSION)),
            "owners" to ObjectValue.TextList(listOf("[\"https://idp.example\",\"operator\"]")),
            "approvalRequired" to TypedValue.Bool(false),
            "approvalStages" to ObjectValue.TextList(listOf("OWNERS")),
            "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
        )
        val version = checkNotNull(registry.snapshot("role")).version
        objects.insertFixture(tx, tenant, ObjectInstance(tenant, TEAM_ROLE, "role", version, 1, values))
    }

    private fun seedLink(tx: Transaction, linked: Actor, identity: UUID) {
        records.insert(tx, tenant, "iam_principal_link", Record(PrincipalPair.records(linked).fields + mapOf(
            "link_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(identity),
            "version" to TypedValue.Integer(1), "key_id" to text("active"),
            "principal_key" to text(lookup.digest(tenant, linked, "active")),
        )))
    }

    /** Sicherheitskontext des Principals [principalId] des Ausstellers im Mandanten. */
    fun contextOf(principalId: String) = SecurityContext(principalId, "USER", principal.issuer, tenant.value, null,
        setOf(MutationRightsModel.CHANGER), now, UUID.randomUUID().toString())

    fun submit(
        version: String, readAllowedAfter: Boolean?, plainRead: Boolean = false, group: Boolean = false,
        prohibitions: Boolean = false,
    ): RuleStand = submitBytes(MutationRightsModel.bytes(version, readAllowedAfter, plainRead, group, prohibitions))

    /** Principal ohne fachliche Berechtigungen für das erste Mandantenmodell. */
    val bootstrap get() = contextOf("einrichtung").copy(permissions = emptySet())

    /** Die Übergabe des ersten Modells kann mit einem oder beiden Schlüsseln erfolgen. */
    fun submitExample(bytes: ByteArray, approved: Boolean) =
        app.rules.submit(bootstrap, bytes, signing.nachweis(tenant, bytes, approved)).stand

    fun hasModel() = connect().use { connection ->
        connection.prepareStatement(
            "SELECT active_sequence FROM blf_rule_package_state WHERE tenant_id = ? AND active_sequence IS NOT NULL",
        ).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { it.next() }
        }
    }

    fun disableBootstrapIdentity() {
        app.unitOfWork.execute(scope) { tx ->
            seedLink(tx, Actor(principal.issuer, bootstrap.principalId), ids.other)
        }
        otherIdentityLeft()
    }

    fun submitBytes(bytes: ByteArray): RuleStand =
        app.rules.submit(context, bytes, signing.nachweis(tenant, bytes)).stand

    /** Übergibt ein unterschriebenes Paket und aktiviert seinen Stand. */
    fun activateBytes(bytes: ByteArray): RuleStand = submitBytes(bytes).also { activate(it) }

    fun activate(stand: RuleStand) = app.rules.activate(context, stand.packageId, stand.version, stand.digest)

    fun activate(version: String, readAllowedAfter: Boolean?) = activate(submit(version, readAllowedAfter))

    /** Eine weitere fachliche Berechnungsfassung nimmt den ordentlichen Freigabe- und Aktivierungsweg. */
    fun activateBackgroundRevision(actor: SecurityContext): RuleStand {
        val bytes = MutationRightsModel.backgroundRules(version = "2", summaryInput = "x_given_name")
        val stand = app.rules.submit(actor, bytes, signing.nachweis(tenant, bytes)).stand
        return app.rules.activate(actor, stand.packageId, stand.version, stand.digest)
    }

    /** Materialisiert alle regulär vorhandenen Aktivierungsaufträge. */
    fun drainActivations() {
        repeat(DRAIN_LIMIT) {
            if (!app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant)).more) return
        }
        error("Aktivierungsaufträge bleiben offen")
    }

    /** Schließt die noch fälligen regulären Berechnungen und ihre Prozessschritte ab. */
    fun drainCalculations() {
        repeat(DRAIN_LIMIT) {
            val result = calculateAll()
            drainProcesses()
            if (result.isEmpty()) return
        }
        error("Berechnungsaufträge bleiben offen")
    }

    fun jobsFor(objectId: UUID): List<RecalculationJob> = app.unitOfWork.execute(scope) { tx ->
        jobs.list(tx, tenant, null, objectId, null, 100)
    }

    fun standCause(key: StandKey): CauseSet = app.unitOfWork.execute(scope) { tx ->
        PostgresStandCauseStore(objects).read(tx, tenant, key, null)
    }

    fun updateAudits(objectId: UUID): List<Pair<String, String?>> = rows(
        "SELECT outcome, reason_code FROM blf_audit WHERE tenant_id = ? AND action = 'OBJECT_UPDATE' " +
            "AND object_id = ? ORDER BY sequence", objectId.toString(),
    ) { it.getString(1) to it.getString(2) }


    fun installCalculation() {
        val bytes = MutationRightsModel.calculation()
        val stand = app.rules.submit(context, bytes, signing.nachweis(tenant, bytes)).stand
        activate(stand)
    }

    /** Das Objekt des Prüftyps aus dem Aufbau. */
    val probe: UUID get() = ids.resource

    /** Legt den Ruheeintrag der Beziehung [LINK] vom Objekt des Aufbaus zur Identität des Handelnden an. */
    fun dormantLink() = app.unitOfWork.execute(scope) { tx ->
        records.insert(tx, tenant, "iam_dormant_link", Record(mapOf(
            "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(ids.identity),
            "kind" to text("RELATION"), "link_key" to text("$LINK/${ids.resource}/${ids.identity}"),
            "party_person_ids" to RecordValue.Json("[]"), "relation_type_id" to text(LINK),
            "source_id" to RecordValue.Uuid(ids.resource), "target_id" to RecordValue.Uuid(ids.identity),
            "since" to RecordValue.DateTime(now), "version" to TypedValue.Integer(1),
        )))
    }

    /** Setzt die zweite Identität auf den Zustand nach einem Austritt; Ruheeinträge entstehen dabei keine. */
    fun otherIdentityLeft() = app.unitOfWork.execute(scope) { tx ->
        check(records.update(tx, tenant, "iam_identity_lifecycle", listOf(text(ids.other.toString())),
            Record(emptyMap()), Record(mapOf("state" to text("DISABLED"), "reason" to text("LEFT")))))
    }

    /** Ereignisse der Kette des Mandanten in ihrer Reihenfolge. */
    fun auditDrafts(): List<AuditEventDraft> = app.unitOfWork.execute(scope) { tx ->
        app.auditChain.records(tx, scope, null, 1_000).map { it.event.draft }
    }

    /** Ersetzt den gespeicherten Inhalt der Stände von [packageId]; ihr Digest passt danach nicht mehr. */
    fun corruptPackage(packageId: String) = connect().use { connection ->
        connection.prepareStatement(
            "UPDATE blf_rule_package_receipt SET content = '{}' WHERE tenant_id = ? AND package_id = ?",
        ).use { statement ->
            statement.setString(1, tenant.value)
            statement.setString(2, packageId)
            check(statement.executeUpdate() > 0) { "Kein Stand von $packageId" }
        }
    }

    /** Jede gespeicherte Zeile des Audits als Text, in der Reihenfolge der Kette. */
    fun auditRows(): List<String> = connect().use { connection ->
        connection.textRows("SELECT to_jsonb(entry)::text FROM blf_audit entry ORDER BY tenant_id, sequence")
    }

    /** Jede Zeile jeder Tabelle außer den Tabellen des Audits, je Tabelle geordnet. */
    fun rowsOutsideAudit(): Map<String, List<String>> = connect().use { connection ->
        connection.textRows("SELECT tablename FROM pg_tables WHERE schemaname = current_schema() ORDER BY tablename")
            .filterNot { "audit" in it }
            .associateWith { connection.textRows("SELECT to_jsonb(entry)::text FROM \"$it\" entry ORDER BY 1") }
    }

    private fun Connection.textRows(sql: String): List<String> = createStatement().use { statement ->
        statement.executeQuery(sql).use { result -> buildList { while (result.next()) add(result.getString(1)) } }
    }

    /** Die Identität des Handelnden und die zweite Identität aus dem Aufbau. */
    val actorIdentity: UUID get() = ids.identity
    val otherIdentity: UUID get() = ids.other

    /** Legt ein Objekt des Prüftyps ohne Befehl, Auftrag und Audit an. */
    fun seedProbe(name: String): UUID = seedObject(TYPE, name)

    /** Legt ein Objekt des Typs [type] ohne Befehl, Auftrag und Audit an. */
    fun seedObject(type: String, name: String, id: UUID = UUID.randomUUID()): UUID = app.unitOfWork.execute(scope) { tx ->
        val version = checkNotNull(registry.snapshot(type)).version
        objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, version, 1, mapOf("name" to text(name))))
        id
    }

    /** Legt eine Relation ohne Befehl, Auftrag und Audit an. */
    fun seedRelation(type: String, source: UUID, target: UUID): RelationInstance = app.unitOfWork.execute(scope) { tx ->
        RelationInstance(tenant, UUID.randomUUID(), type, source, target, 1)
            .also { app.relations.insert(tx, tenant, it, fixtureOperationCauses) }
    }

    /**
     * Bestand zu [objectRefs] (Typ, Kennung) und den Relationen [relations] (Art, Quelle, Ziel), dazu Rechtezähler,
     * Aufträge, Outbox und die Aufzeichnung des Befehls dieser Fälle.
     */
    fun holdingsOf(objectRefs: List<Pair<String, UUID>>, relations: List<Triple<String, UUID, UUID>>): Holdings =
        app.unitOfWork.execute(scope) { tx ->
            Holdings(
                counter.lock(tx, tenant, CounterKey.Rights, CounterMode.READ),
                objectRefs.map { (type, id) -> objects.find(tx, tenant, type, id, forUpdate = false) },
                relations.map { (type, source, target) -> app.relations.between(tx, tenant, type, source, target) },
                jobs.list(tx, tenant, null, null, null, 100).map { it.jobId }.toSet(),
                outbox.unhandled(tx, tenant, 100).map { it.eventId }.toSet(),
                single("SELECT digest FROM blf_command WHERE tenant_id = ? AND command_id = ?", RELATION_COMMAND),
            )
        }

    /** Ausgang und Grund jedes Audit-Ereignisses der Aktion [action] im Mandanten. */
    fun audit(action: String): List<Pair<String, String?>> = connect().use { connection ->
        connection.prepareStatement("SELECT outcome, reason_code FROM blf_audit WHERE tenant_id = ? AND action = ? " +
            "ORDER BY occurred_at, audit_id").use { statement ->
            statement.setString(1, tenant.value)
            statement.setString(2, action)
            statement.executeQuery().use { result ->
                buildList { while (result.next()) add(result.getString(1) to result.getString(2)) }
            }
        }
    }

    fun update() = ObjectUpdate(COMMAND, TYPE, ids.resource, 1, mapOf("name" to text("nachher")),
        addRelations = listOf(RelationAddition(LINK, ids.identity)))

    /** Wert und Vermerk von `summary` am Objekt [objectId] nach der Neuberechnung. */
    fun summary(objectId: UUID): Pair<ObjectValue?, Boolean> = app.unitOfWork.execute(scope) { tx ->
        objects.find(tx, tenant, TYPE, objectId, forUpdate = false)?.properties?.get("summary") to
            (jobs.findBlock(tx, tenant, objectId, "summary") != null)
    }

    fun state(): State = app.unitOfWork.execute(scope) { tx ->
        State(
            counter.lock(tx, tenant, CounterKey.Rights, CounterMode.READ),
            objects.find(tx, tenant, TYPE, ids.resource, forUpdate = false),
            app.relations.between(tx, tenant, LINK, ids.resource, ids.identity),
            jobs.list(tx, tenant, null, null, null, 100).map { it.jobId }.toSet(),
            outbox.unhandled(tx, tenant, 100).map { it.eventId }.toSet(),
            single("SELECT digest FROM blf_command WHERE tenant_id = ? AND command_id = ?", COMMAND),
        )
    }

    /**
     * Aufbau der Hintergrundverarbeitung: die Rolle [TEAM_ROLE] mit [TEAM_PERMISSION] für Personen, ohne Genehmigung
     * und ohne Zuweisung, der Principal [OTHER_PRINCIPAL] auf der zweiten Identität, je ein Objekt des Prüftyps mit
     * [LINK] auf den Handelnden und auf die zweite Identität, danach das Modell und das Regelpaket der
     * Hintergrundverarbeitung, beide aktiviert.
     */
    fun prepareBackground(): Background {
        app.unitOfWork.execute(scope) { tx ->
            insertTeamRole(tx)
            seedLink(tx, Actor(principal.issuer, OTHER_PRINCIPAL), ids.other)
        }
        val own = seedProbe("eigen").also { seedRelation(LINK, it, ids.identity) }
        val foreign = seedProbe("fremd").also { seedRelation(LINK, it, ids.other) }
        activate(submitBytes(MutationRightsModel.background()))
        activate(submitBytes(MutationRightsModel.backgroundRules()))
        return Background(own, foreign)
    }

    /**
     * Aufbau des Entzugs nach abgewiesener Berechnung: Rolle und [OTHER_PRINCIPAL] wie bei [prepareBackground], das
     * Modell mit der Regel `eigen`, `x_display_name` aus `x_department` berechnet und das Regelpaket
     * [MutationRightsModel.revocationRules]. Alle Berechnungen und Prozessschritte sind danach ausgeführt.
     */
    fun prepareRevocation() {
        app.unitOfWork.execute(scope) { tx ->
            insertTeamRole(tx)
            seedLink(tx, Actor(principal.issuer, OTHER_PRINCIPAL), ids.other)
        }
        activate(submitBytes(MutationRightsModel.background(ownName = true)))
        activate(submitBytes(MutationRightsModel.nameCalculation("1", "x_department")))
        activate(submitBytes(MutationRightsModel.revocationRules()))
        drainActivations()
        drainCalculations()
    }

    /** Übergibt und aktiviert die zweite Fassung der Namensberechnung, aus `x_given_name`, als [actor]. */
    fun activateNameRevision(actor: SecurityContext): RuleStand {
        val bytes = MutationRightsModel.nameCalculation("2", "x_given_name")
        val stand = app.rules.submit(actor, bytes, signing.nachweis(tenant, bytes)).stand
        return app.rules.activate(actor, stand.packageId, stand.version, stand.digest)
    }

    /** Führt Prozessschritte aus, bis genau eine laufende Instanz von [definition] zu [subject] auf [step] steht. */
    fun stepUntil(definition: String, subject: UUID, step: String): UUID {
        repeat(DRAIN_LIMIT) {
            val (instance, current) = rows("SELECT instance_id, current_step FROM blf_process_instance " +
                "WHERE tenant_id = ? AND subject_id::text = ? AND status = 'RUNNING' AND definition_id = " +
                "'$definition'", subject.toString()) { UUID.fromString(it.getString(1)) to it.getString(2) }.single()
            if (current == step) return instance
            check(app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed > 0)
        }
        error("$definition erreicht $step nicht")
    }

    /** Status und gescheiterte Versuche der Instanz [instance]. */
    fun attempts(instance: UUID): Pair<String, Long> = rows("SELECT status, step_attempts FROM blf_process_instance " +
        "WHERE tenant_id = ? AND instance_id::text = ?", instance.toString(),
    ) { it.getString(1) to it.getLong(2) }.single()

    /** Ereignisversion und Auslöser jeder Folgeinstanz von [parent]. */
    fun followUps(parent: UUID): List<Pair<Long, UUID>> = rows("SELECT trigger_object_version, trigger_event_id " +
        "FROM blf_process_instance WHERE tenant_id = ? AND strpos(follow_up_of::text, ?) > 0", parent.toString(),
    ) { it.getLong(1) to UUID.fromString(it.getString(2)) }

    /** `processSelection` jeder Auswahl eines Prozessschritts mit diesem [outcome], als JSON ohne Leerzeichen. */
    fun selections(outcome: String): List<String> = rows("SELECT payload FROM blf_audit WHERE tenant_id = ? " +
        "AND action = 'PROCESS_STEP_SELECTION' AND outcome = ? ORDER BY sequence", outcome,
    ) { it.getString(1).replace(" ", "") }

    /** Herkunftsbeleg der Version [version] der Identität [identity]. */
    fun provenance(identity: UUID, version: Long): ObjectVersionProvenance? = app.unitOfWork.execute(scope) { tx ->
        objects.read(tx, tenant, "identity", identity, version, version).single().provenance
    }

    /**
     * Aufbau der Hintergrundverarbeitung mit Relationsbefehl: die Rolle [TEAM_ROLE] wie bei [prepareBackground], dem
     * Handelnden und der zweiten Identität aktiv zugewiesen, der Principal [OTHER_PRINCIPAL] auf der zweiten Identität,
     * ein Objekt des Prüftyps ohne Relation, danach das Modell der Hintergrundverarbeitung und das Regelpaket
     * [MutationRightsModel.backgroundLinkRules] zu diesem Objekt, beide aktiviert. Liefert das Objekt des Prüftyps.
     */
    fun prepareLinkBackground(): UUID {
        seedTeamBackground()
        val probe = seedProbe("unverknuepft")
        activate(submitBytes(MutationRightsModel.background()))
        activate(submitBytes(MutationRightsModel.backgroundLinkRules(probe)))
        return probe
    }

    /** Das gesonderte Auslöseobjekt trägt keine Verknüpfung zur begünstigten Identität. */
    fun prepareBenefit(path: MutationRightsModel.PathToLink): EmittedLink {
        seedTeamBackground()
        app.unitOfWork.execute(scope) { tx ->
            seedLink(tx, Actor(principal.issuer, UNINVOLVED_PRINCIPAL), ids.employee)
        }
        val probe = UUID.randomUUID()
        activateBytes(MutationRightsModel.background("name", probeUpdate = true))
        activateBytes(MutationRightsModel.benefitRules(path, probe, ids.other, ids.employee))
        drainActivations()
        drainCalculations()
        val link = EmittedLink(seedObject(TYPE, TEAM_VALUE, probe), seedProbe("start"), ids.employee)
        if (path == MutationRightsModel.PathToLink.RECALCULATE) seedRelation(LINK, link.trigger, link.subject)
        return link
    }

    /** Die Leseregel auf dem Namen und das Löschrecht über die berechnete Abteilung sind beide aktiv. */
    fun prepareBenefitCalculation() {
        seedTeamBackground(listOf(ids.other))
        activateBytes(MutationRightsModel.background("name", ownName = true))
        activateBytes(MutationRightsModel.nameCalculation("1", "x_department"))
        drainActivations()
        drainCalculations()
    }

    /** Beschädigt allein den signierten Inhalt der Policy für einen fälligen Prozessschritt im kalten Katalog. */
    fun deferLink(instance: UUID): Pair<Long, Long> {
        val policy = "background-policy"
        val bytes = rows("SELECT content FROM blf_rule_package_receipt WHERE tenant_id = ? AND package_id = ?",
            policy) { it.getString(1) }.single()
        corruptPackage(policy)
        try {
            replica().use { drainProcesses(it) }
            return rows("SELECT step_attempts, step_deferrals FROM blf_process_instance " +
                "WHERE tenant_id = ? AND instance_id::text = ? AND status = 'RUNNING' AND current_step = 'link'",
                instance.toString()) { it.getLong(1) to it.getLong(2) }.single()
        } finally {
            connect().use { connection ->
                val sql = "UPDATE blf_rule_package_receipt SET content = ? WHERE tenant_id = ? AND package_id = ?"
                connection.prepareStatement(sql).use { stmt ->
                    stmt.setString(1, bytes)
                    stmt.setString(2, tenant.value)
                    stmt.setString(3, policy)
                    check(stmt.executeUpdate() == 1)
                }
            }
            advance(java.time.Duration.ofSeconds(60))
        }
    }

    /**
     * Aufbau zu [MutationRightsModel.emittedLinkRules]: Rolle, Zuweisungen und Principal wie bei
     * [prepareLinkBackground], der Principal [UNINVOLVED_PRINCIPAL] auf einer Identität ohne die Rolle, das Modell mit
     * der Bedingung auf `name` und ein Objekt des Prüftyps, das sie erfüllt. Die Beziehung des Prozesses gäbe der zweiten
     * Identität das Leserecht an ihm.
     */
    fun prepareEmittedLink(): EmittedLink {
        seedTeamBackground()
        app.unitOfWork.execute(scope) { tx ->
            seedLink(tx, Actor(principal.issuer, UNINVOLVED_PRINCIPAL), ids.employee)
        }
        val links = EmittedLink(probe = seedProbe(TEAM_VALUE), trigger = seedProbe("ausloeser"), subject = ids.employee)
        activate(submitBytes(MutationRightsModel.background("name", probeUpdate = true)))
        activate(submitBytes(MutationRightsModel.emittedLinkRules(links.probe, ids.other)))
        return links
    }

    /** Setzt `name` des Objekts [probe] des Prüftyps als [actor]. */
    fun renameProbe(probe: UUID, name: String, command: String, actor: SecurityContext) {
        app.commands.update(actor, ObjectUpdate(command, TYPE, probe, 1, mapOf("name" to text(name))))
    }

    /** Setzt die Instanzen fort, die auf offene Ereignisse der Outbox warten. */
    fun processEvents() = app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(tenant))

    /** Status, Schritt und Urheber jeder Instanz von [definition]. */
    fun progress(definition: String): List<Triple<String, String, Set<String>>> = rows(
        "SELECT status, current_step, causes FROM blf_process_instance WHERE tenant_id = ? AND definition_id = ?",
        definition,
    ) { row ->
        Triple(row.getString(1), row.getString(2),
            CauseSetCodec.read(row.getString(3)).actors.map { it.principalId }.toSet())
    }

    /**
     * Aufbau der Hintergrundverarbeitung mit Objektbefehlen: Rolle, Zuweisungen und Principal wie bei
     * [prepareLinkBackground], ein Objekt des Prüftyps mit [LINK] auf [linked], danach das Modell der
     * Hintergrundverarbeitung mit der Bedingung auf `name` und das Regelpaket [MutationRightsModel.backgroundObjectRules]
     * zu diesem Objekt, beide aktiviert. Liefert das Objekt des Prüftyps.
     */
    fun prepareObjectBackground(linked: UUID): UUID {
        seedTeamBackground()
        val probe = seedProbe("vorher").also { seedRelation(LINK, it, linked) }
        activate(submitBytes(MutationRightsModel.background("name")))
        activate(submitBytes(MutationRightsModel.backgroundObjectRules(probe)))
        return probe
    }

    /**
     * Bestand vor der erneut angewendeten Löschung: ein Objekt des Typs [RESTORE_TYPE] der zweiten Identität, dessen
     * [attributes] aus der Beziehung zum Objekt `blocker` berechnet sind, und ein weiteres, das sie über
     * [RESTORE_KEEPER] hält. Allein mit [PLANNED] besteht ein vorgemerkter Zugriff, der den Handelnden zur
     * Dienstidentität der zweiten machte: Die Prüfung nimmt jede Identität mit einem vorgemerkten Zugriff auf.
     */
    fun prepareRestore(attributes: List<String>, commands: Boolean): Restored {
        app.unitOfWork.execute(scope) { tx ->
            seedLink(tx, Actor(principal.issuer, OTHER_PRINCIPAL), ids.other)
            if (PLANNED in attributes) seedPlannedResponsibility(tx)
        }
        val blocker = seedObject(BLOCKER_TYPE, LOCKED)
        val target = seedObject(RESTORE_TYPE, "ziel")
        val hold = seedRelation(RESTORE_BLOCKER, target, blocker)
        seedRelation(RESTORE_OWNER, target, ids.other)
        seedRelation(RESTORE_KEEPER, seedObject(RESTORE_TYPE, "nachbar"), ids.other)
        activate(submitBytes(MutationRightsModel.restorePolicy(commands)))
        for (attribute in attributes) activate(submitBytes(MutationRightsModel.restoreCalculation(attribute)))
        drainActivations()
        drainCalculations()
        return Restored(target, blocker, hold)
    }

    private fun seedPlannedResponsibility(tx: Transaction) {
        val id = UUID.randomUUID().toString()
        records.insert(tx, tenant, "iam_access_grant", Record(mapOf(
            "grant_id" to text(id), "identity_id" to text(ids.identity.toString()),
            "target_id" to text(ids.other.toString()),
            "offer_id" to text(UUID.randomUUID().toString()), "relation_type_id" to text("identity_responsible"),
            "state" to text("SCHEDULED"), "valid_from" to RecordValue.DateTime(now), "origin_kind" to text("REQUEST"),
            "origin_causes" to text(CauseSetCodec.write(fixtureOperationCauses)),
            "version" to TypedValue.Integer(1), "live_key" to text(id),
        )))
    }

    /** Die Ablage führt die Löschung von [objectId], die Datenhaltung das Objekt; ein Start wendet sie an. */
    fun restartWithArchivedDeletion(objectId: UUID) {
        archive.append(DeletionEntry(tenant, objectId, now))
        replica().close()
    }

    /** Die zweite Komposition spielt die archivierte Trennung der zweiten Identität ein. */
    fun applyUnlink(source: UUID) {
        val payload = CanonicalJson.write(mapOf(
            "sourceId" to source.toString(), "identityId" to otherIdentity.toString(),
            "kind" to "UNLINKED", "keyId" to "active", "mac" to "0".repeat(43),
        ))
        archive.append(MarkEntry(tenant, MarkCategory.SOURCE_BLOCK, UUID.randomUUID().toString(), MarkOp.SET, payload, now))
        replica().close()
    }

    /** Version des Objekts [objectId] im Typ [type]; `null`, wenn es fehlt. */
    fun versionOf(type: String, objectId: UUID): Long? = app.unitOfWork.execute(scope) { tx ->
        objects.find(tx, tenant, type, objectId, forUpdate = false)?.version
    }

    /** Vermerk zu [attribute] am Objekt [objectId]. */
    fun block(objectId: UUID, attribute: String): RecalculationBlock? = app.unitOfWork.execute(scope) { tx ->
        jobs.findBlock(tx, tenant, objectId, attribute)
    }

    /** `name` jedes Objekts des Prüftyps, nach Kennung. */
    fun probeNames(): Map<UUID, ObjectValue?> = app.unitOfWork.execute(scope) { tx ->
        objects.page(tx, tenant, TYPE, null, 50).associate { entry ->
            entry.id to objects.find(tx, tenant, TYPE, entry.id, forUpdate = false)?.properties?.get("name")
        }
    }

    /** Status der Instanzen des Prozesses [OBJECT_PROCESS] zu [subject], aufsteigend sortiert. */
    fun objectInstances(subject: UUID): List<String> = rows(
        "SELECT status FROM blf_process_instance WHERE tenant_id = ? AND definition_id = '$OBJECT_PROCESS' " +
            "AND subject_id::text = ? ORDER BY status", subject.toString(),
    ) { it.getString(1) }

    /** Aktive Rolle [TEAM_ROLE] für [holders] und Zuordnung der zweiten Identität zu [OTHER_PRINCIPAL]. */
    private fun seedTeamBackground(holders: List<UUID> = listOf(ids.identity, ids.other)) {
        app.unitOfWork.execute(scope) { tx ->
            insertTeamRole(tx)
            seedLink(tx, Actor(principal.issuer, OTHER_PRINCIPAL), ids.other)
            val actor = ActorRecord(principal.issuer, principal.principalId)
            val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor))
            for (identity in holders) {
                records.insert(tx, tenant, "iam_role_assignment", Record(mapOf(
                    "assignment_id" to text(UUID.randomUUID().toString()), "identity_id" to text(identity.toString()),
                    "role_id" to text(TEAM_ROLE.toString()), "valid_from" to text(now.minusSeconds(1).toString()),
                    "state" to text("ACTIVE"), "origin_kind" to text("DIRECT"),
                    "origin_causes" to text(CauseSetCodec.write(causes)),
                    "live_key" to text("team-$identity"), "version" to TypedValue.Integer(1),
                )))
            }
        }
    }

    /** Ziele der Relationen [LINK] vom Objekt [probe] des Prüftyps. */
    fun probeLinks(probe: UUID): List<UUID> = app.unitOfWork.execute(scope) { tx ->
        app.relations.bySource(tx, tenant, LINK, probe, null, 10).map { it.targetId }
    }

    /** Status der Instanzen des Prozesses [LINK_PROCESS] zu [subject], aufsteigend sortiert. */
    fun linkInstances(subject: UUID): List<String> = rows(
        "SELECT status FROM blf_process_instance WHERE tenant_id = ? AND definition_id = '$LINK_PROCESS' " +
            "AND subject_id::text = ? ORDER BY status", subject.toString(),
    ) { it.getString(1) }

    /** Status der Instanzen zu [subject], deren Prozess mit [prefix] beginnt, aufsteigend sortiert. */
    fun instances(prefix: String, subject: UUID): List<String> = rows(
        "SELECT status FROM blf_process_instance WHERE tenant_id = ? AND starts_with(definition_id, '$prefix') " +
            "AND subject_id::text = ? ORDER BY status", subject.toString(),
    ) { it.getString(1) }

    /** Setzt [attribute] der Identität [identity] auf [value], auf ihre gespeicherte Version, als [actor]. */
    fun updateIdentity(identity: UUID, attribute: String, value: String, command: String, actor: SecurityContext) {
        val version = app.unitOfWork.execute(scope) { tx ->
            checkNotNull(objects.find(tx, tenant, "identity", identity, forUpdate = false)).version
        }
        val values = mapOf(attribute to text(value))
        app.commands.update(actor, ObjectUpdate(command, "identity", identity, version, values))
    }

    /** Führt fällige Prozessschritte an [app] aus, bis keiner mehr fällig ist. */
    fun drainProcesses(app: Aufbau = this.app) {
        repeat(DRAIN_LIMIT) {
            if (app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed == 0) return
        }
        error("Prozessschritte enden nicht")
    }

    /** Identität, Zustand und Herkunft jeder Zuweisung der Rolle [TEAM_ROLE]. */
    fun teamAssignments(): List<Triple<UUID, String, String>> = rows(
        "SELECT identity_id, state, origin_kind FROM iam_role_assignment WHERE tenant_id = ? AND role_id = ? " +
            "ORDER BY identity_id", TEAM_ROLE.toString(),
    ) { Triple(UUID.fromString(it.getString(1)), it.getString(2), it.getString(3)) }

    /** Ziele der Relationen `role_assignment` der Rolle [TEAM_ROLE]. */
    fun teamRelations(): List<UUID> = rows(
        "SELECT target_id FROM rel_role_assignment WHERE tenant_id = ? AND source_id::text = ? ORDER BY target_id",
        TEAM_ROLE.toString(),
    ) { UUID.fromString(it.getString(1)) }

    /** Status der Instanzen des Prozesses [TEAM_PROCESS] zu [subject], aufsteigend sortiert. */
    fun instances(subject: UUID): List<String> = rows(
        "SELECT status FROM blf_process_instance WHERE tenant_id = ? AND definition_id = '$TEAM_PROCESS' " +
            "AND subject_id::text = ? ORDER BY status", subject.toString(),
    ) { it.getString(1) }

    /** Wert des Attributs [attribute] am Objekt [objectId] des Typs [type] und ob ein Vermerk dazu besteht. */
    fun calculated(type: String, objectId: UUID, attribute: String): Pair<ObjectValue?, Boolean> =
        app.unitOfWork.execute(scope) { tx ->
            objects.find(tx, tenant, type, objectId, forUpdate = false)?.properties?.get(attribute) to
                (jobs.findBlock(tx, tenant, objectId, attribute) != null)
        }

    /** Bearbeitet alle fälligen Aufträge und nennt die Ergebnisse je Objekt. */
    fun calculateAll(): Map<UUID, List<JobOutcome>> = app.recalculation.claim(tenant).orEmpty()
        .groupBy({ it.objectId }) { app.recalculation.process(it) }

    fun eventActors(eventIds: Set<UUID>): Set<String> = app.unitOfWork.execute(scope) { tx ->
        outbox.unhandled(tx, tenant, 100).filter { it.eventId in eventIds }
            .flatMap { event -> event.causes.actors.map { it.principalId } }.toSet()
    }

    fun outcome() = single("SELECT outcome FROM blf_audit WHERE tenant_id = ? AND correlation_id = ? " +
        "AND action = 'OBJECT_UPDATE'", context.correlationId)

    private fun <T> rows(sql: String, argument: String, read: (java.sql.ResultSet) -> T): List<T> =
        connect().use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, tenant.value)
                statement.setString(2, argument)
                statement.executeQuery().use { result -> buildList { while (result.next()) add(read(result)) } }
            }
        }

    private fun single(sql: String, argument: String) = connect().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, tenant.value)
            statement.setString(2, argument)
            statement.executeQuery().use { result ->
                if (!result.next()) null else result.getString(1).also { check(!result.next()) }
            }
        }
    }

    override fun close() = app.close()

    private fun text(value: String) = TypedValue.Text(value)

    data class State(
        val revision: Long, val value: ObjectInstance?, val relation: RelationInstance?, val jobs: Set<UUID>,
        val outbox: Set<UUID>, val command: String?,
    )

    data class Holdings(
        val revision: Long, val objects: List<ObjectInstance?>, val relations: List<RelationInstance?>,
        val jobs: Set<UUID>, val outbox: Set<UUID>, val command: String?,
    )

    /** Objekte des Prüftyps mit [LINK] auf den Handelnden ([own]) und auf die zweite Identität ([foreign]). */
    data class Background(val own: UUID, val foreign: UUID)

    /** Prüfobjekt der Beziehung, Objekt, dessen Änderung den wartenden Prozess auslöst, und Identität des ersten. */
    data class EmittedLink(val probe: UUID, val trigger: UUID, val subject: UUID)

    /** Das berechnete Objekt, das haltende Objekt und die Beziehung zwischen beiden. */
    data class Restored(val target: UUID, val blocker: UUID, val hold: RelationInstance)

    private data class TestIds(
        val identity: UUID, val resource: UUID, val other: UUID, val employee: UUID, val service: UUID,
    )

    companion object {
        /** Zweiter Principal der Identität des Handelnden. */
        const val SECOND_PRINCIPAL = "operator-zweit"

        /** Principal der vom Handelnden verantworteten Dienstidentität. */
        const val SERVICE_PRINCIPAL = "operator-dienst"

        /** Principal der zweiten Identität; [prepareBackground] ordnet ihn zu. */
        const val OTHER_PRINCIPAL = "operator-andere"

        /** Principal einer Identität ohne Rolle; [prepareEmittedLink] ordnet ihn zu. */
        const val UNINVOLVED_PRINCIPAL = "operator-unbeteiligt"
        private const val DRAIN_LIMIT = 20
        private const val COMMAND = "update-with-relation"
        private const val RELATION_COMMAND = "rights-command"
        private val registry = Basiskomposition.registry(listOf(MutationRightsTypes), "referenzanwendung")
        fun schema() = Referenzschema.registry(registry)
    }
}

internal class MutationRightsLockProbe(
    private val statements: MutableList<String>? = null,
    private val beforeLock: (Int) -> Unit,
) {
    val modes = mutableListOf<String>()

    private val requester = Thread.currentThread()

    fun observe(connection: Connection): Connection = object : Connection by connection {
        override fun prepareStatement(sql: String): PreparedStatement {
            if (Thread.currentThread() === requester) statements?.add(sql)
            val statement = connection.prepareStatement(sql)
            if (!sql.startsWith("SELECT pg_advisory_xact_lock") || "/* rights:" !in sql) return statement
            return object : PreparedStatement by statement {
                override fun execute(): Boolean {
                    modes += sql.substringAfter("/* rights:").substringBefore(" */")
                    beforeLock(modes.lastIndex)
                    return statement.execute()
                }
            }
        }
    }
}

private object MutationRightsTypes : TypeModuleProvider {
    override val types = listOf(
        Role::class.java, MutationRightsProbe::class.java, RestoreProbe::class.java, RestoreBlocker::class.java,
    )
}

@ObjectType(TYPE)
@Relation(id = LINK, target = "identity", min = 0, max = 1)
@Relation(id = OTHER_LINK, target = "identity", min = 0, max = 1)
private data class MutationRightsProbe(val name: String, @Calculated val summary: String?)

@ObjectType(BLOCKER_TYPE)
private data class RestoreBlocker(val name: String)

@ObjectType(RESTORE_TYPE)
@Relation(id = RESTORE_BLOCKER, target = BLOCKER_TYPE, min = 0, max = 1)
@Relation(id = RESTORE_OWNER, target = "identity", min = 0, max = 1)
@Relation(id = RESTORE_KEEPER, target = "identity", min = 0, max = 1)
@Relation(id = RESTORE_PEER, target = RESTORE_TYPE, min = 0, max = 1)
private data class RestoreProbe(
    val name: String,
    @Calculated @Attribute("via_path") val viaPath: String?,
    @Calculated val neutral: String?,
    @Calculated val pathless: String?,
    @Calculated @Attribute("via_target") val viaTarget: String?,
    @Calculated @Attribute("via_planned") val viaPlanned: String?,
)
