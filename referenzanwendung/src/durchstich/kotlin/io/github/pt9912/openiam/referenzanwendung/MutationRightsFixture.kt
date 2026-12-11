package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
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
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.iam.types.access.Role
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.GROUP
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.GROUP_MEMBER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.GROUP_OWNS
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.OTHER_LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.PERMISSION
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.REPORT
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.REPORT_EMPLOYEE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.REPORT_MANAGER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.Source
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_PERMISSION
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_PROCESS
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_ROLE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TYPE
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.time.Instant
import java.util.UUID

internal class MutationRightsFixture(
    private val url: String,
    name: String,
    private val archive: PostgresArchive,
) : AutoCloseable {
    private val tenant = TenantId(name)
    private val scope = TransactionScope.Tenant(tenant)
    private val now = Instant.parse("2099-01-01T00:00:00Z")
    private val principal = Actor("https://idp.example", "operator")
    private val lookup = PgLookupKeys()
    private val signing = Freigabe()
    private val records = PostgresRecordStore()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val jobs = PostgresRecalculationStore()
    private val outbox = PostgresOutboxStore()
    private val counter = PostgresCounterStore()
    val context = contextOf(principal.principalId)

    /**
     * Identitäten jeder Meldung der Zuweisungsschranke an den Sollzustand. Die Komposition bindet diesen Teilnehmer
     * statt des `DesiredStateRecorder`, der `permissions` der registrierten Rolle als Text liest.
     */
    val reported = mutableListOf<List<UUID>>()

    private val ids = seed()
    val app = replica().also { it.allowlistPort.apply(scope, signing.eintraege) }

    fun replica(probe: MutationRightsLockProbe? = null) = composition(true, probe)

    private fun composition(enabled: Boolean, probe: MutationRightsLockProbe? = null) = Basiskomposition(
        ::connect, Basiskomposition.GRANTS + Grant("iam-admin", "object.create", TYPE), clock = Clock { now },
        registry = registry, identityLookupKeys = lookup, identityDeletionArchive = archive, identityMarkArchive = archive,
        tenantPolicyEnabled = enabled, lease = { take -> { take().let { probe?.observe(it) ?: it } } },
        assignmentParticipant = DesiredStateParticipant { _, _, identityIds, _, _ -> reported += identityIds },
    )

    private fun connect() = DriverManager.getConnection(url)

    private fun seed(): TestIds = composition(false).use { setup ->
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
        val identity = setup.commands.create(context, ObjectCreation("seed-identity", "identity", values)).objectId
        val resource = setup.commands.create(context, ObjectCreation("seed-object", TYPE, mapOf("name" to text("vorher"))))
        val other = setup.commands.create(context, ObjectCreation("seed-other", "identity", values)).objectId
        val employee = setup.commands.create(context, ObjectCreation("seed-employee", "identity", values)).objectId
        val service = setup.commands.create(context, ObjectCreation("seed-service", "identity", values)).objectId
        setup.unitOfWork.execute(scope) {
            seedAssignments(it, listOf(identity, other, service))
            seedLink(it, principal, identity)
            seedLink(it, Actor(principal.issuer, SECOND_PRINCIPAL), identity)
            seedLink(it, Actor(principal.issuer, SERVICE_PRINCIPAL), service)
            check(records.update(it, tenant, "iam_identity_lifecycle", listOf(text(service.toString())),
                Record(emptyMap()), Record(mapOf("kind" to text("SERVICE")))))
            setup.relations.insert(it, tenant,
                RelationInstance(tenant, UUID.randomUUID(), "identity_responsible", service, identity, 1))
        }
        TestIds(identity, resource.objectId, other, employee, service)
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
        objects.insert(tx, tenant, ObjectInstance(tenant, role, "role", version, 1, roleValues))
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(principal.issuer, principal.principalId)))
        for (identity in identities) records.insert(tx, tenant, "iam_role_assignment", Record(mapOf(
            "assignment_id" to text(UUID.randomUUID().toString()), "identity_id" to text(identity.toString()),
            "role_id" to text(role.toString()), "valid_from" to text(now.minusSeconds(1).toString()),
            "state" to text("ACTIVE"), "origin_kind" to text("DIRECT"), "origin_causes" to text(CauseSetCodec.write(causes)),
            "live_key" to text("rights-probe-$identity"), "version" to TypedValue.Integer(1),
        )))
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
        setOf("iam-admin"), now, UUID.randomUUID().toString())

    fun submit(
        version: String, readAllowedAfter: Boolean?, plainRead: Boolean = false, group: Boolean = false,
        prohibitions: Boolean = false,
    ): RuleStand = submitBytes(MutationRightsModel.bytes(version, readAllowedAfter, plainRead, group, prohibitions))

    /**
     * Aktiviert ein Modell, in dem die Regel der Quelle [source] die einzige mit Berechtigung ist, mit [prohibition] als
     * Verbot, sonst als Erlaubnis, und das Regelpaket der Quellen.
     */
    fun activateSource(source: Source, prohibition: Boolean) {
        activate(submitBytes(MutationRightsModel.bytes("1", null, source = source, prohibition = prohibition)))
        val bytes = MutationRightsModel.sourceCalculation()
        activate(app.rules.submit(context, bytes, signing.nachweis(tenant, bytes)).stand)
    }

    private fun submitBytes(bytes: ByteArray): RuleStand =
        app.rules.submit(context, bytes, signing.nachweis(tenant, bytes)).stand

    fun activate(stand: RuleStand) = app.rules.activate(context, stand.packageId, stand.version, stand.digest)

    fun activate(version: String, readAllowedAfter: Boolean?) = activate(submit(version, readAllowedAfter))

    fun installCalculation() {
        val bytes = MutationRightsModel.calculation()
        val stand = app.rules.submit(context, bytes, signing.nachweis(tenant, bytes)).stand
        activate(stand)
    }

    /**
     * Die Identität des Handelnden, die zweite Identität, die unterstellte Identität, die vom Handelnden verantwortete
     * Dienstidentität und das Objekt des Prüftyps aus dem Aufbau.
     */
    val actorIdentity: UUID get() = ids.identity
    val otherIdentity: UUID get() = ids.other
    val employeeIdentity: UUID get() = ids.employee
    val serviceIdentity: UUID get() = ids.service
    val probe: UUID get() = ids.resource

    /** Legt ein Objekt des Prüftyps ohne Befehl, Auftrag und Audit an. */
    fun seedProbe(name: String): UUID = seedObject(TYPE, name)

    /** Legt ein Objekt des Typs [type] ohne Befehl, Auftrag und Audit an. */
    fun seedObject(type: String, name: String): UUID = app.unitOfWork.execute(scope) { tx ->
        val id = UUID.randomUUID()
        val version = checkNotNull(registry.snapshot(type)).version
        objects.insert(tx, tenant, ObjectInstance(tenant, id, type, version, 1, mapOf("name" to text(name))))
        id
    }

    /** Legt eine Relation ohne Befehl, Auftrag und Audit an. */
    fun seedRelation(type: String, source: UUID, target: UUID): RelationInstance = app.unitOfWork.execute(scope) { tx ->
        RelationInstance(tenant, UUID.randomUUID(), type, source, target, 1)
            .also { app.relations.insert(tx, tenant, it) }
    }

    fun createRelation(type: String, source: UUID, target: UUID, actor: SecurityContext = context) =
        app.commands.createRelation(actor, RelationCreation(RELATION_COMMAND, type, source, target))

    fun deleteRelation(relation: RelationInstance, actor: SecurityContext = context) = app.commands.deleteRelation(
        actor, RelationDeletion(RELATION_COMMAND, relation.relationTypeId, relation.relationId, relation.version))

    fun deleteProbe(id: UUID) = deleteObject(TYPE, id)

    fun deleteObject(type: String, id: UUID, actor: SecurityContext = context) =
        app.commands.delete(actor, ObjectDeletion(RELATION_COMMAND, type, id, 1))

    /** Objektbefehl auf Version 1 des Objekts [id] mit [properties], [add] und dem Entfernen von [remove]. */
    fun updateObject(
        type: String, id: UUID, properties: Map<String, ObjectValue?>, add: List<RelationAddition> = emptyList(),
        remove: List<RelationInstance> = emptyList(), actor: SecurityContext = context,
    ) = app.commands.update(actor, ObjectUpdate(RELATION_COMMAND, type, id, 1, properties, addRelations = add,
        removeRelations = remove.map { RelationToRemove(it.relationTypeId, it.relationId, it.version) }))

    /** Bestand wie bei [holdingsOf] mit Objekten des Prüftyps. */
    fun holdings(probes: List<UUID>, relations: List<Triple<String, UUID, UUID>>): Holdings =
        holdingsOf(probes.map { TYPE to it }, relations)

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

    fun createLinked() = ObjectCreation(CREATE_COMMAND, TYPE, mapOf("name" to text("neu")),
        relations = listOf(RelationAddition(LINK, ids.identity)))

    /** Neues Objekt, das über [LINK] auf die zweite Identität und über [OTHER_LINK] auf den Handelnden zeigt. */
    fun createGroup() = ObjectCreation(CREATE_COMMAND, TYPE, mapOf("name" to text("gruppe")),
        relations = listOf(RelationAddition(LINK, ids.other), RelationAddition(OTHER_LINK, ids.identity)))

    /** Grund des einzigen abgewiesenen Anlegens der Korrelation; das Seeding legt nur zulässig an. */
    fun createRejection() = single("SELECT reason_code FROM blf_audit WHERE tenant_id = ? AND correlation_id = ? " +
        "AND action = 'OBJECT_CREATE' AND outcome = 'REJECTED'", context.correlationId)

    /** Wert und Vermerk von `summary` am Objekt [objectId] nach der Neuberechnung. */
    fun summary(objectId: UUID): Pair<ObjectValue?, Boolean> = app.unitOfWork.execute(scope) { tx ->
        objects.find(tx, tenant, TYPE, objectId, forUpdate = false)?.properties?.get("summary") to
            (jobs.findBlock(tx, tenant, objectId, "summary") != null)
    }

    /** Anzahl der Objekte des Prüftyps im Mandanten, gelesen ohne Autorisierung. */
    fun probeObjects(): Int = app.unitOfWork.execute(scope) { tx -> objects.page(tx, tenant, TYPE, null, 100).size }

    fun createCommand() =
        single("SELECT digest FROM blf_command WHERE tenant_id = ? AND command_id = ?", CREATE_COMMAND)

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

    fun addOpenEdgeCauses() = app.unitOfWork.execute(scope) { tx ->
        app.relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), OTHER_LINK, ids.resource, ids.identity, 1))
        for ((type, author) in listOf(LINK to READ_AUTHOR, OTHER_LINK to OTHER_AUTHOR)) {
            val change = UUID.randomUUID()
            val cause = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(principal.issuer, author)))
            jobs.addOpenCause(tx, tenant, OpenInputCause(
                tenant, change, ids.resource, null, type, ids.identity, ids.resource, 1, null, cause, null,
            ))
        }
    }

    /**
     * Offener Urheber [READ_END_AUTHOR] an dem Attribut des Endobjekts, das die Berechnung liest, und
     * [OTHER_AUTHOR] an demselben Attribut eines Objekts, das sie nicht liest.
     */
    fun addOpenEndCauses() = app.unitOfWork.execute(scope) { tx ->
        for ((objectId, author) in listOf(ids.identity to READ_END_AUTHOR, UUID.randomUUID() to OTHER_AUTHOR)) {
            val cause = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(principal.issuer, author)))
            jobs.addOpenCause(tx, tenant, OpenInputCause(
                tenant, UUID.randomUUID(), objectId, "x_given_name", null, null, objectId, 2, null, cause, null,
            ))
        }
    }

    /**
     * Aufbau der Hintergrundverarbeitung: die Rolle [TEAM_ROLE] mit [TEAM_PERMISSION] für Personen, ohne Genehmigung
     * und ohne Zuweisung, der Principal [OTHER_PRINCIPAL] auf der zweiten Identität, je ein Objekt des Prüftyps mit
     * [LINK] auf den Handelnden und auf die zweite Identität, danach das Modell und das Regelpaket der
     * Hintergrundverarbeitung, beide aktiviert.
     */
    fun prepareBackground(): Background {
        app.unitOfWork.execute(scope) { tx ->
            val values = mapOf(
                "name" to text("team"), "description" to text("Prozessrolle"),
                "permissions" to ObjectValue.TextList(listOf(TEAM_PERMISSION)),
                "owners" to ObjectValue.TextList(listOf("[\"https://idp.example\",\"operator\"]")),
                "approvalRequired" to TypedValue.Bool(false),
                "approvalStages" to ObjectValue.TextList(listOf("OWNERS")),
                "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
            )
            val version = checkNotNull(registry.snapshot("role")).version
            objects.insert(tx, tenant, ObjectInstance(tenant, TEAM_ROLE, "role", version, 1, values))
            seedLink(tx, Actor(principal.issuer, OTHER_PRINCIPAL), ids.other)
        }
        val own = seedProbe("eigen").also { seedRelation(LINK, it, ids.identity) }
        val foreign = seedProbe("fremd").also { seedRelation(LINK, it, ids.other) }
        activate(submitBytes(MutationRightsModel.background()))
        activate(submitBytes(MutationRightsModel.backgroundRules()))
        return Background(own, foreign)
    }

    /** Setzt [attribute] der Identität [identity] auf [value], auf ihre gespeicherte Version, als [actor]. */
    fun updateIdentity(identity: UUID, attribute: String, value: String, command: String, actor: SecurityContext) {
        val version = app.unitOfWork.execute(scope) { tx ->
            checkNotNull(objects.find(tx, tenant, "identity", identity, forUpdate = false)).version
        }
        val values = mapOf(attribute to text(value))
        app.commands.update(actor, ObjectUpdate(command, "identity", identity, version, values))
    }

    /** Führt fällige Prozessschritte aus, bis keiner mehr fällig ist. */
    fun drainProcesses() {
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

    fun calculate(): JobOutcome {
        val job = app.recalculation.claim(tenant).orEmpty().single()
        return app.recalculation.process(job)
    }

    fun eventActors(eventIds: Set<UUID>): Set<String> = app.unitOfWork.execute(scope) { tx ->
        outbox.unhandled(tx, tenant, 100).filter { it.eventId in eventIds }
            .flatMap { event -> event.causes.actors.map { it.principalId } }.toSet()
    }

    fun outcome() = single("SELECT outcome FROM blf_audit WHERE tenant_id = ? AND correlation_id = ? " +
        "AND action = 'OBJECT_UPDATE'", context.correlationId)

    fun createOutcome(objectId: UUID) = single("SELECT outcome FROM blf_audit WHERE tenant_id = ? " +
        "AND object_id::text = ? AND action = 'OBJECT_CREATE'", objectId.toString())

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

    private data class TestIds(
        val identity: UUID, val resource: UUID, val other: UUID, val employee: UUID, val service: UUID,
    )

    companion object {
        const val READ_AUTHOR = "author-read"
        const val READ_END_AUTHOR = "author-read-end"
        const val OTHER_AUTHOR = "author-unread"

        /** Zweiter Principal der Identität des Handelnden. */
        const val SECOND_PRINCIPAL = "operator-zweit"

        /** Principal der vom Handelnden verantworteten Dienstidentität. */
        const val SERVICE_PRINCIPAL = "operator-dienst"

        /** Principal der zweiten Identität; [prepareBackground] ordnet ihn zu. */
        const val OTHER_PRINCIPAL = "operator-andere"
        private const val DRAIN_LIMIT = 20
        private const val COMMAND = "update-with-relation"
        private const val CREATE_COMMAND = "create-with-relation"
        private const val RELATION_COMMAND = "rights-command"
        private val registry = Basiskomposition.registry(listOf(MutationRightsTypes))
        fun schema() = Referenzschema.registry(registry)
    }
}

internal class MutationRightsLockProbe(private val beforeLock: (Int) -> Unit) {
    val modes = mutableListOf<String>()

    fun observe(connection: Connection): Connection = object : Connection by connection {
        override fun prepareStatement(sql: String): PreparedStatement {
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
        Role::class.java, MutationRightsProbe::class.java, MutationRightsGroup::class.java,
        MutationRightsReport::class.java,
    )
}

@ObjectType(TYPE)
@Relation(id = LINK, target = "identity", min = 0, max = 1)
@Relation(id = OTHER_LINK, target = "identity", min = 0, max = 1)
private data class MutationRightsProbe(val name: String, @Calculated val summary: String?)

/** Gruppe: hält über [GROUP_OWNS] ein Objekt des Prüftyps; das Ziel von [GROUP_MEMBER] ist ihr Mitglied. */
@ObjectType(GROUP)
@Relation(id = GROUP_OWNS, target = TYPE, min = 0, max = 1)
@Relation(id = GROUP_MEMBER, target = "identity", min = 0, max = 1)
private data class MutationRightsGroup(val name: String, @Calculated val summary: String?)

/** Unterstellung: Das Ziel von [REPORT_MANAGER] ist Vorgesetzte des Ziels von [REPORT_EMPLOYEE]. */
@ObjectType(REPORT)
@Relation(id = REPORT_EMPLOYEE, target = "identity", min = 0, max = 1)
@Relation(id = REPORT_MANAGER, target = "identity", min = 0, max = 1)
private data class MutationRightsReport(val name: String, @Calculated val summary: String?)
