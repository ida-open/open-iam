package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.RemovedRelation
import io.github.pt9912.openiam.blf.api.RemovalEffect
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.blf.api.AssignmentState
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.PlannedAssignmentChange
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.iam.api.AssignmentRevision
import io.github.pt9912.openiam.iam.api.DirectoryAssignee
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.api.IdentityKind
import java.time.Instant
import java.util.UUID

/**
 * Zuweisungsschranke (SPEC-309 Nr. 3) im Umfang der Befehle eines Prozesses: [assign] (`ASSIGN_ROLE`, Herkunft `RULE`)
 * und [end] (`END_ASSIGNMENT`, Ende mit `REVOKED`), je in der Transaktion des Schritts (SPEC-401 Nr. 3).
 *
 * Zuweisen: Ein `CauseSet` mit `unknown` ist `CAUSES_MISSING` (SPEC-402 Nr. 8). Sonst nimmt die Schranke den Zähler der
 * Zuordnungen ([people]) und erhöht die `assignmentRevision` der Identität und ihrer Person ([revision], a)). Geprüft
 * wird in dieser Reihenfolge: die Identität ist im Mandanten bekannt (`OBJECT_NOT_FOUND`), weder `DELETED` noch
 * `DISABLED` mit `LEFT`, als Dienstidentität mit wirksamer Verantwortlicher (b), `IDENTITY_NOT_ASSIGNABLE`); die Rolle
 * besteht (`OBJECT_NOT_FOUND`) und nennt die Art in `identityKinds` (c), `IDENTITY_KIND_NOT_ALLOWED`); sie verlangt
 * keine Genehmigung (d), `ROLE_APPROVAL_REQUIRED`). Die gebundenen Kennungs- und Zuweisungsstände gehen in die
 * effektive Urhebermenge ein. Danach h): Gehört die Identität zur Person eines auslösenden
 * Urhebers, ist das `OWN_ADVANTAGE_REJECTED`, auch bei bestehender Zuweisung. Auslösend ist jeder Eintrag ohne `onlyBy`
 * der Art `ACTIVATION` oder `TARGET_CHANGE` (SPEC-402 Nr. 9 e) und g)). Eine bestehende nicht beendete Zuweisung der
 * Rolle ergibt danach `NO_EFFECT` (e)). Eine neue Zuweisung ist `SCHEDULED` ohne Relation, solange die Identität nie
 * `ACTIVE` war, sonst `ACTIVE` mit Relation (Nr. 2).
 *
 * Beenden trifft allein eine nicht beendete Zuweisung mit Herkunft `RULE` aus dem Paket des Prozesses (SPEC-401
 * Nr. 1 b)), sonst `NO_EFFECT`. Ist [rights] gebunden, öffnet die Schranke die Prüfung vor `assignmentRevision` und
 * prüft das Beenden im Kontext `PROCESSING` mit den auslösenden Urhebereinträgen als Handelnde (SPEC-309 Nr. 5,
 * SPEC-386 Nr. 3 und Nr. 7 b)); eine Abweisung trägt den Code der Prüfung. Jede Abweisung ist [CommandRejected] mit
 * dem Ereignis `ROLE_ASSIGNMENT_CHANGE` und `REJECTED`, wenn der Fehler ein solches Audit verlangt.
 * Die vorhandenen Vertragsentitäten werden gebunden, bevor die Zuweisungslage gelesen wird. Eine reguläre
 * Anwendung vereinigt die Standursachen auch bei `NO_EFFECT`; die Vorbereitung liest ohne Vereinigung.
 *
 * Jedes Ereignis trägt in `governance` Identität und Rolle und `transition` (`CREATE` beim Zuweisen, auch bei einer
 * Abweisung, `END` beim Beenden mit `endReason` `REVOKED`), bei einer Wirkung die Zuweisung; die übrigen Felder nach
 * SPEC-314 Nr. 4 b) fehlen. Jede Wirkung schreibt gemeinsam die Zuweisung in `iam_role_assignment`, die Relation
 * `role_assignment` (sie besteht, solange die Zuweisung `ACTIVE` ist), `ROLE_ASSIGNMENT_CHANGE`,
 * `RoleAssignmentChanged.v1` und die Meldung an [desiredState] (SPEC-309 Nr. 3, SPEC-451 Nr. 6).
 *
 * Grenze: ohne Mehrnutzer- und Service-Account-Rechte, Gültigkeit und Höchstdauer, Funktionstrennung und Ausnahmen
 * (SPEC-309 Nr. 3 d) mit Nr. 8, f), g), j)); `onlyBy` der Art `OWN_ASSIGNMENT` zählt als auslösend. h) vergleicht die
 * heutige Person der Identität, nicht die beim Auslösen. Ein Beenden mit `unknown` läuft ohne die Bedingungen nach
 * SPEC-402 Nr. 8 zu Verboten, Konten und Zuordnungen.
 */
class AssignmentGate(
    private val objects: ObjectStore,
    private val relations: RelationStore,
    private val records: RecordStore,
    private val events: EventWriter,
    private val audit: AuditWriter,
    private val desiredState: DesiredStateParticipant?,
    private val clock: Clock,
    private val directory: IdentityDirectory,
    private val revision: AssignmentRevision,
    private val people: AssignmentPeople,
    private val rights: RightsChangeGuard? = null,
    private val ids: () -> UUID = UUID::randomUUID,
    accountRegistered: Boolean,
    private val standCauses: StandCauseStore,
) {
    constructor(
        objects: ObjectStore, relations: RelationStore, records: RecordStore, events: EventWriter, audit: AuditWriter,
        desiredState: DesiredStateParticipant, clock: Clock, directory: IdentityDirectory, revision: AssignmentRevision,
        people: AssignmentPeople, rights: RightsChangeGuard? = null, ids: () -> UUID = UUID::randomUUID,
        standCauses: StandCauseStore,
    ) : this(objects, relations, records, events, audit, desiredState, clock, directory, revision, people, rights, ids,
        accountRegistered = true, standCauses = standCauses)

    init {
        if (accountRegistered && desiredState == null) {
            throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "DesiredStateParticipant")
        }
    }

    val assign: ProcessCandidateCommandHandler = AssignHandler()

    val end: ProcessCandidateCommandHandler = EndHandler()

    /**
     * `END_ASSIGNMENT` mit Vorbereitung und Anwendung unter der Standwahl (SPEC-401 Nr. 3 b)): [prepare] öffnet die
     * Prüfung bzw. sperrt die Zuordnungen, sperrt die `assignmentRevision` mit `lock` (SPEC-341 Nr. 11 c)), liest die
     * Zuweisung gesperrt und prüft das Beenden, ohne zu schreiben; [apply] erhöht die `assignmentRevision` derselben
     * Identitäten und beendet die Zuweisung oder liefert das vorbereitete `NO_EFFECT` ohne Erhöhung. Beide gültigen
     * Anwendungen vereinigen die Standursachen. [execute] erhöht
     * die `assignmentRevision` vor dem Lesen der Zuweisung (SPEC-309 Nr. 3 a)).
     */
    private inner class EndHandler : ProcessCandidateCommandHandler {
        override val commandType = END_ASSIGNMENT_DECLARATION.commandType
        override val fields = END_ASSIGNMENT_DECLARATION.fields

        override fun execute(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, ObjectValue>,
        ): CommandResult {
            val identityId = uuid(fields, "identityId")
            val handle = openEnd(tx, context)
            serialize(tx, context, identityId)
            val roleId = uuid(fields, "roleId")
            val checked = checkedEnding(tx, context, handle, identityId, roleId)
            return applyEnd(tx, checked.context, identityId, roleId, checked.change)
        }

        override fun prepare(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            val identityId = uuid(fields, "identityId")
            val handle = openEnd(tx, context)
            val revised = revisionIds(tx, context, identityId)
            revision.lock(tx, context.tenantId, revised)
            val roleId = uuid(fields, "roleId")
            val checked = checkedEnding(tx, context, handle, identityId, roleId)
            return PreparedEnd(this, tx, checked.context, identityId, roleId, revised, checked.change)
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            val end = prepared as? PreparedEnd
            require(end != null && end.handler === this && end.tx === tx) { "fremd vorbereitet" }
            if (end.checked != null) revision.advance(tx, end.context.tenantId, end.revised)
            return applyEnd(tx, end.context, end.identityId, end.roleId, end.checked)
        }

        private fun uuid(fields: Map<String, ObjectValue>, name: String): UUID =
            UUID.fromString((fields.getValue(name) as TypedValue.Text).value)
    }

    /** Ein vorbereitetes `END_ASSIGNMENT` mit den gesperrten Zählern [revised]; [checked] fehlt bei `NO_EFFECT`. */
    private class PreparedEnd(
        val handler: ProcessCandidateCommandHandler,
        val tx: Transaction,
        val context: ProcessCommandContext,
        val identityId: UUID,
        val roleId: UUID,
        val revised: List<UUID>,
        val checked: CheckedEnd?,
    ) : PreparedProcessCommand {
        override val outcome =
            if (checked == null) CommandResult.Outcome.NO_EFFECT else CommandResult.Outcome.APPLIED
    }

    /** Die zu beendende Zuweisung nach den Prüfungen. */
    private class CheckedEnd(
        val assignmentId: UUID,
        val identityId: UUID,
        val roleId: UUID,
        val version: Long,
        val validFrom: Instant,
        val state: String,
    )

    /**
     * `ASSIGN_ROLE` mit Vorbereitung und Anwendung unter der Standwahl (SPEC-401 Nr. 3 b)): [prepare] nimmt die Sperren
     * von [execute] in dessen Reihenfolge, die `assignmentRevision` mit `lock` statt `advance` (SPEC-341 Nr. 11 c)),
     * prüft wie [execute] und schreibt nichts; [apply] erhöht die `assignmentRevision` derselben Identitäten und
     * schreibt die Zuweisung oder liefert das vorbereitete `NO_EFFECT` ohne Erhöhung. Beide gültigen Anwendungen
     * vereinigen die Standursachen.
     */
    private inner class AssignHandler : ProcessCandidateCommandHandler {
        override val commandType = ASSIGN_ROLE_DECLARATION.commandType
        override val fields = ASSIGN_ROLE_DECLARATION.fields

        override fun execute(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, ObjectValue>,
        ): CommandResult = assign(tx, context, uuid(fields, "identityId"), uuid(fields, "roleId"))

        override fun prepare(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            val identityId = uuid(fields, "identityId")
            val roleId = uuid(fields, "roleId")
            if (context.causes.unknown) throw rejected(context, identityId, roleId, "CAUSES_MISSING")
            people.lock(tx, context.tenantId)
            val revised = revisionIds(tx, context, identityId)
            revision.lock(tx, context.tenantId, revised)
            val checked = checkedAssignment(tx, context, identityId, roleId)
            return PreparedAssign(this, tx, checked.context, identityId, roleId, revised, checked.change)
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            val assign = prepared as? PreparedAssign
            require(assign != null && assign.handler === this && assign.tx === tx) { "fremd vorbereitet" }
            if (assign.checked != null) revision.advance(tx, assign.context.tenantId, assign.revised)
            return applyAssign(tx, assign.context, assign.identityId, assign.roleId, assign.checked)
        }

        private fun uuid(fields: Map<String, ObjectValue>, name: String): UUID =
            UUID.fromString((fields.getValue(name) as TypedValue.Text).value)
    }

    /** Ein vorbereitetes `ASSIGN_ROLE` mit den gesperrten Zählern [revised]; [checked] fehlt bei `NO_EFFECT`. */
    private class PreparedAssign(
        val handler: ProcessCandidateCommandHandler,
        val tx: Transaction,
        val context: ProcessCommandContext,
        val identityId: UUID,
        val roleId: UUID,
        val revised: List<UUID>,
        val checked: Checked?,
    ) : PreparedProcessCommand {
        override val outcome =
            if (checked == null) CommandResult.Outcome.NO_EFFECT else CommandResult.Outcome.APPLIED
    }

    /** Stand der neuen Zuweisung nach den Prüfungen: Zeitpunkt und Zustand. */
    private class Checked(val now: Instant, val state: String)

    /** Gelesene Stände und die daraus hervorgegangene, geprüfte Wirkung. */
    private class AssignmentCheck<T>(val context: ProcessCommandContext, val change: T?)

    private fun assign(tx: Transaction, context: ProcessCommandContext, identityId: UUID, roleId: UUID): CommandResult {
        val reject = { code: String -> rejected(context, identityId, roleId, code) }
        if (context.causes.unknown) throw reject("CAUSES_MISSING")
        people.lock(tx, context.tenantId)
        serialize(tx, context, identityId)
        val checked = checkedAssignment(tx, context, identityId, roleId)
        return applyAssign(tx, checked.context, identityId, roleId, checked.change)
    }

    /** Prüfungen von `ASSIGN_ROLE` ohne Schreiben; der Wirkungsstand fehlt bei bestehender Zuweisung. */
    private fun checkedAssignment(
        tx: Transaction,
        context: ProcessCommandContext,
        identityId: UUID,
        roleId: UUID,
    ): AssignmentCheck<Checked> {
        val reject = { code: String -> rejected(context, identityId, roleId, code) }
        val now = clock.now()
        val assignee = directory.assignee(tx, context.tenantId, identityId, now)
        val identity = objects.find(tx, context.tenantId, IDENTITY, identityId, forUpdate = true)
        if (assignee == null && identity == null) throw reject("OBJECT_NOT_FOUND")
        if (assignee == null || identity == null || !assignable(assignee)) throw reject("IDENTITY_NOT_ASSIGNABLE")
        val role = objects.find(tx, context.tenantId, ROLE, roleId, forUpdate = true)
            ?: throw reject("OBJECT_NOT_FOUND")
        if (assignee.kind.name !in identityKinds(role)) throw reject("IDENTITY_KIND_NOT_ALLOWED")
        if (attribute(role, "approvalRequired", APPROVAL_REQUIRED) != TypedValue.Bool(false))
            throw reject("ROLE_APPROVAL_REQUIRED")
        val situation = readSituation(tx, context, identityId, roleId)
        val current = situation.current
        val effective = situation.context
        if (effective.causes.unknown) throw rejected(effective, identityId, roleId, "CAUSES_MISSING")
        if (triggeredBy(tx, effective, identityId)) throw rejected(effective, identityId, roleId, "OWN_ADVANTAGE_REJECTED")
        val change = if (current != null) null else Checked(now, if (assignee.everActive) ACTIVE else SCHEDULED)
        return AssignmentCheck(effective, change)
    }

    /** Der geschuldete Stand wird auch ohne neue Zuweisung geschrieben (SPEC-309 Nr. 3 k)). */
    private fun applyAssign(
        tx: Transaction, context: ProcessCommandContext, identityId: UUID, roleId: UUID, checked: Checked?,
    ): CommandResult {
        val effective = propagated(context, ending = false)
        standCauses.unite(tx, context.tenantId, StandKey.Assignments(identityId, roleId), effective.causes)
        return if (checked == null) CommandResult(CommandResult.Outcome.NO_EFFECT)
        else write(tx, effective, identityId, roleId, checked)
    }

    private fun write(
        tx: Transaction,
        context: ProcessCommandContext,
        identityId: UUID,
        roleId: UUID,
        checked: Checked,
    ): CommandResult {
        val assignmentId = ids()
        val state = checked.state
        val now = checked.now
        records.insert(tx, context.tenantId, TABLE, created(context, assignmentId, identityId, roleId, state, now))
        if (state == ACTIVE) {
            relations.insert(
                tx,
                context.tenantId,
                RelationInstance(context.tenantId, assignmentId, ROLE_ASSIGNMENT, roleId, identityId, 1),
                context.causes,
            )
        }
        changed(tx, context, Change(assignmentId, identityId, roleId, state, 1, now, CREATE))
        return CommandResult(CommandResult.Outcome.APPLIED, assignmentId)
    }

    private fun created(
        context: ProcessCommandContext,
        assignmentId: UUID,
        identityId: UUID,
        roleId: UUID,
        state: String,
        now: Instant,
    ) = Record(
        mapOf(
            "assignment_id" to text(assignmentId),
            "identity_id" to text(identityId),
            "role_id" to text(roleId),
            "valid_from" to TypedValue.Text(now.toString()),
            "state" to TypedValue.Text(state),
            "end_reason" to null,
            "origin_kind" to TypedValue.Text(RULE),
            "origin_package_id" to TypedValue.Text(context.process.packageId),
            "origin_definition_id" to TypedValue.Text(context.process.definitionId),
            "origin_rule_package_version" to TypedValue.Text(context.process.definitionVersion),
            "origin_decision_id" to TypedValue.Text(context.decisionId?.toString() ?: context.commandId),
            "origin_causes" to TypedValue.Text(CauseSetCodec.write(context.causes)),
            "live_key" to TypedValue.Text(liveKey(identityId, roleId)),
            "version" to TypedValue.Integer(1),
        ),
    )

    /** Erhöht die `assignmentRevision` der Identität und, ist sie eine andere, der Identität ihrer Person (a)). */
    private fun serialize(tx: Transaction, context: ProcessCommandContext, identityId: UUID) {
        revision.advance(tx, context.tenantId, revisionIds(tx, context, identityId))
    }

    /** Die Identität und, ist sie eine andere, die Identität ihrer Person: die Zähler nach a). */
    private fun revisionIds(tx: Transaction, context: ProcessCommandContext, identityId: UUID): List<UUID> {
        val persons = directory.personIds(tx, context.tenantId, identityId).map(UUID::fromString)
        return (listOf(identityId) + persons).distinct()
    }

    /** Geprüfte Zuweisungslage der Zielidentität und die Urheber aller an der Lesung beteiligten Stände. */
    private class Situation(val current: Record?, val context: ProcessCommandContext)

    /** Verwendete Objektkennungen und Zuweisungslagen aller gebundenen Identitäten der Person (SPEC-402 Nr. 7 f)). */
    private fun readSituation(
        tx: Transaction, context: ProcessCommandContext, identityId: UUID, roleId: UUID,
    ): Situation {
        val tenant = context.tenantId
        val members = directory.personIds(tx, tenant, identityId).flatMap { person ->
            directory.members(tx, tenant, UUID.fromString(person))
        }.toSet() + identityId
        val ordered = members.sortedBy(UUID::toString)
        val current = ordered.associateWith { member -> live(tx, context, member, roleId) }
        val stands = listOf(StandKey.Position(IDENTITY, identityId), StandKey.Position(ROLE, roleId)) +
            ordered.map { StandKey.Assignments(it, roleId) }
        val causes = stands.map { standCauses.read(tx, tenant, it, null) } + context.causes
        val effective = context.copy(causes = CauseSet.of(causes.flatMap { it.origins }.toSet(),
            causes.flatMap { it.actors }.toSet(), causes.any { it.unknown }))
        return Situation(current[identityId], effective)
    }

    /** Gebundene Kennzeichen der tatsächlich ausgeführten Zuweisungswirkung (SPEC-402 Nr. 9 d)). */
    private fun propagated(context: ProcessCommandContext, ending: Boolean): ProcessCommandContext {
        val causes = context.causes
        val actors = causes.actors.map { actor ->
            actor.copy(checked = false, onlyBy = actor.onlyBy.takeUnless { ending && it is OnlyBy.OwnAssignment })
        }.toSet()
        return context.copy(causes = CauseSet.of(causes.origins, actors, causes.unknown))
    }

    /** b): `PLANNED` ist zuweisbar; eine Dienstidentität verlangt eine wirksame Verantwortliche. */
    private fun assignable(assignee: DirectoryAssignee): Boolean {
        val lifecycle = assignee.lifecycle
        val gone = lifecycle.state == DirectoryState.DELETED ||
            lifecycle.state == DirectoryState.DISABLED && lifecycle.reason == DirectoryReason.LEFT
        return !gone && (assignee.kind == IdentityKind.PERSON || assignee.responsibleEffective)
    }

    /** `identityKinds` der Rolle; ohne Angabe `[PERSON]` (SPEC-308 Nr. 1). */
    private fun identityKinds(role: ObjectInstance): List<String> =
        (role.properties["identityKinds"] as? ObjectValue.TextList)?.values ?: listOf(IdentityKind.PERSON.name)

    /** h): Ein für die Identität auslösender Urheber gehört zu ihrer Person. */
    private fun triggeredBy(tx: Transaction, context: ProcessCommandContext, identityId: UUID): Boolean =
        triggering(context).any { people.belongs(tx, context.tenantId, it, identityId) }

    /**
     * Die für jede Identität auslösenden Urhebereinträge: ohne `onlyBy` `ACTIVATION` oder `TARGET_CHANGE` (SPEC-402
     * Nr. 9 e) und g)). Zuweisen und Beenden lesen dieselbe Auswahl.
     */
    private fun triggering(context: ProcessCommandContext): List<ActorRecord> =
        context.causes.actors.filter { it.onlyBy !is OnlyBy.Activation && it.onlyBy !is OnlyBy.TargetChange }

    /** Öffnet die Prüfung des Beendens; ohne gebundene Prüfung sperrt es die Zuordnungen. */
    private fun openEnd(tx: Transaction, context: ProcessCommandContext): RightsChangeHandle? {
        val handle = rights?.open(tx, context.tenantId)
        if (handle == null) people.lock(tx, context.tenantId)
        return handle
    }

    /** Die Vertragsentitäten eines Entzugs müssen im gegebenen Typ und Mandanten vorhanden sein. */
    private fun checkedEnding(
        tx: Transaction, context: ProcessCommandContext, handle: RightsChangeHandle?, identityId: UUID, roleId: UUID,
    ): AssignmentCheck<CheckedEnd> {
        val tenantId = context.tenantId
        if (objects.find(tx, tenantId, IDENTITY, identityId, forUpdate = true) == null ||
            objects.find(tx, tenantId, ROLE, roleId, forUpdate = true) == null) {
            throw CommandRejected(ErrorCode.OBJECT_NOT_FOUND.name)
        }
        val situation = readSituation(tx, context, identityId, roleId)
        return checkEnd(tx, situation.context, handle, identityId, roleId, situation.current)
    }

    /** Prüfungen von `END_ASSIGNMENT` ohne Schreiben, bei Wirkung mit den Ständen des Wächters. */
    private fun checkEnd(
        tx: Transaction,
        context: ProcessCommandContext,
        handle: RightsChangeHandle?,
        identityId: UUID,
        roleId: UUID,
        current: Record?,
    ): AssignmentCheck<CheckedEnd> {
        val assignment = current?.takeIf { it.fields["origin_kind"] == TypedValue.Text(RULE) }
            ?.takeIf { it.fields["origin_package_id"] == TypedValue.Text(context.process.packageId) }
            ?: return AssignmentCheck(context, null)
        val assignmentId = UUID.fromString((assignment.fields.getValue("assignment_id") as TypedValue.Text).value)
        val version = (assignment.fields.getValue("version") as TypedValue.Integer).value
        val validFrom = Instant.parse((assignment.fields.getValue("valid_from") as TypedValue.Text).value)
        val state = (assignment.fields.getValue("state") as TypedValue.Text).value
        val checked = CheckedEnd(assignmentId, identityId, roleId, version, validFrom, state)
        if (handle != null) {
            val before = AssignmentState(identityId, roleId.toString(), validFrom, validTo(assignment), ended = false)
            val change = RightsChange(
                clock.now(), RightsCheckContext.PROCESSING, context.causes.unknown,
                PlannedChange(emptyList(), emptyList()), emptyList(),
                listOf(PlannedAssignmentChange(assignmentId.toString(), before, before.copy(ended = true))),
                emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null,
            )
            val check = checkNotNull(rights).check(tx, handle, change, triggering(context))
            val evaluated = context.copy(evaluations = (context.evaluations + check.evaluations)
                .sortedWith(compareBy({ it.packageId }, { it.rulePackageVersion })))
            if (check is RightsCheck.Reject) {
                val ref = ObjectRef("ROLE_ASSIGNMENT", null, assignmentId.toString(), version)
                val governance = Governance(
                    END, identityId = identityId.toString(), roleId = roleId.toString(),
                    assignmentId = assignmentId.toString(),
                )
                val code = check.reason().name
                throw CommandRejected(code, event(evaluated, ref, governance, "REJECTED", code))
            }
            return AssignmentCheck(evaluated, checked)
        }
        return AssignmentCheck(context, checked)
    }

    private fun applyEnd(
        tx: Transaction, context: ProcessCommandContext, identityId: UUID, roleId: UUID, checked: CheckedEnd?,
    ): CommandResult {
        val effective = propagated(context, ending = true)
        standCauses.unite(tx, context.tenantId, StandKey.Assignments(identityId, roleId), effective.causes)
        return if (checked == null) CommandResult(CommandResult.Outcome.NO_EFFECT)
        else writeEnd(tx, effective, checked)
    }

    private fun writeEnd(tx: Transaction, context: ProcessCommandContext, checked: CheckedEnd): CommandResult {
        val assignmentId = checked.assignmentId
        val version = checked.version
        val ended = endRecord(tx, context.tenantId, assignmentId, version, REVOKED)
        check(ended) { "Zuweisung änderte sich trotz Sperre" }
        if (checked.state == ACTIVE) {
            check(relations.delete(tx, context.tenantId, ROLE_ASSIGNMENT, assignmentId, 1, context.causes)) {
                "Relation der Zuweisung fehlt"
            }
        }
        changed(
            tx, context,
            Change(
                assignmentId, checked.identityId, checked.roleId, ENDED, version + 1, checked.validFrom, END, REVOKED,
            ),
        )
        return CommandResult(CommandResult.Outcome.APPLIED, assignmentId)
    }

    /** Der Datensatzübergang gehört in dieselbe Transaktion wie die Urheberfortschreibung. */
    private fun endRecord(tx: Transaction, tenantId: TenantId, assignmentId: UUID, version: Long,
        reason: String): Boolean =
        records.update(tx, tenantId, TABLE, listOf(text(assignmentId)),
            Record(mapOf("version" to TypedValue.Integer(version))), Record(mapOf(
                "state" to TypedValue.Text(ENDED), "end_reason" to TypedValue.Text(reason), "live_key" to null,
                "version" to TypedValue.Integer(version + 1),
            )))

    /** Rollen-Endungen benötigen die Revision der tatsächlichen Zuweisungsidentitäten vor den Objektzeilen. */
    internal fun lockReplayAssignments(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>,
        additionalIdentities: List<UUID> = emptyList(),
    ) {
        requireAccessScope(tx, tenantId)
        val ids = objects.filter { it.typeId == ROLE }.flatMap { item ->
            records.accessRows(tx, tenantId, TABLE, ROLE_INDEX, item.objectId)
                .filter { it.accessText("state") != ENDED }.map { UUID.fromString(it.accessText("identity_id")) }
                .toList()
        }
        val identities = ids + additionalIdentities + objects.filter { it.typeId == IDENTITY }.map { it.objectId }
        if (identities.isNotEmpty()) revision.lock(tx, tenantId, identities)
    }

    internal fun advanceGrantRevisions(tx: Transaction, tenantId: TenantId, identities: List<UUID>) {
        if (identities.isNotEmpty()) revision.advance(tx, tenantId, identities)
    }

    /** Die Wirkungen gehen an den gebundenen Archivstart. Die Object-Komponente verarbeitet die Relationsentfernung. */
    internal fun replayAssignments(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
        causes: CauseSet, correlationId: String,
    ): RemovalEffect {
        requireAccessScope(tx, tenantId)
        val index = when (typeId) {
            IDENTITY -> IDENTITY_INDEX
            ROLE -> ROLE_INDEX
            else -> return RemovalEffect()
        }
        val reason = if (typeId == IDENTITY) "LIFECYCLE" else REVOKED
        val rows = records.accessRows(tx, tenantId, TABLE, index, objectId).toList()
        val endings = rows.mapNotNull { row -> replayEnd(tx, tenantId, row, reason, causes, correlationId) }
        if (typeId == ROLE) {
            val identities = endings.groupBy { it.identityId }
                .filterValues { ended -> ended.none { it.removed != null } }.keys.toList()
            if (identities.isNotEmpty()) revision.advance(tx, tenantId, identities)
        }
        return RemovalEffect(relations = endings.mapNotNull(ReplayEnding::removed),
            auditEvents = endings.map(ReplayEnding::audit))
    }

    private fun replayEnd(tx: Transaction, tenantId: TenantId, candidate: Record, reason: String,
        causes: CauseSet, correlationId: String,
    ): ReplayEnding? {
        val id = UUID.fromString(candidate.accessText("assignment_id"))
        val row = records.get(tx, tenantId, TABLE, listOf(text(id)), LockMode.EXCLUSIVE) ?: return null
        val state = row.accessText("state")
        if (state == ENDED) return null
        val identityId = UUID.fromString(row.accessText("identity_id"))
        val roleId = UUID.fromString(row.accessText("role_id"))
        check(candidate.accessText("identity_id") == identityId.toString() &&
            candidate.accessText("role_id") == roleId.toString())
        val version = (row.fields.getValue("version") as TypedValue.Integer).value
        if (!endRecord(tx, tenantId, id, version, reason)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        standCauses.unite(tx, tenantId, StandKey.Assignments(identityId, roleId), causes)
        val changed =
            Change(id, identityId, roleId, ENDED, version + 1, Instant.parse(row.accessText("valid_from")), END, reason)
        publishAssignmentChange(tx, tenantId, correlationId, causes, changed)
        val auditEvent = AuditEventDraft(tenantId, ids(), Actor("system", "bootstrap"), ROLE_ASSIGNMENT_CHANGE,
            ObjectRef("ROLE_ASSIGNMENT", null, id.toString(), version + 1), clock.now(), correlationId, "EXECUTED",
            governance = Governance(END, identityId = identityId.toString(), roleId = roleId.toString(),
                assignmentId = id.toString(), endReason = reason))
        val removed = if (state == ACTIVE) RemovedRelation(RelationRef(ROLE_ASSIGNMENT, roleId, identityId), true)
            else null
        return ReplayEnding(identityId, removed, auditEvent)
    }

    private data class ReplayEnding(val identityId: UUID, val removed: RemovedRelation?, val audit: AuditEventDraft)

    private fun validTo(assignment: Record): Instant? =
        (assignment.fields["valid_to"] as RecordValue.DateTime?)?.value

    /** Die nicht beendete Zuweisung der Rolle an die Identität, gesperrt (SPEC-309 Nr. 1 b)). */
    private fun live(tx: Transaction, context: ProcessCommandContext, identityId: UUID, roleId: UUID): Record? =
        records.find(
            tx,
            context.tenantId,
            TABLE,
            RecordQuery(
                LIVE_INDEX,
                listOf(TypedValue.Text(liveKey(identityId, roleId))),
                limit = 1,
                lock = LockMode.EXCLUSIVE,
            ),
        ).records.singleOrNull()

    /** Eine Änderung der Zuweisung: Stand danach, Gültigkeitsbeginn und Übergang nach SPEC-314 Nr. 4 b). */
    private class Change(
        val assignmentId: UUID,
        val identityId: UUID,
        val roleId: UUID,
        val state: String,
        val version: Long,
        val validFrom: Instant,
        val transition: String,
        val endReason: String? = null,
    )

    /** Audit, Ereignis über [events] und Meldung des Sollzustands einer Änderung der Zuweisung. */
    private fun changed(tx: Transaction, context: ProcessCommandContext, change: Change) {
        val assignmentId = change.assignmentId
        val identityId = change.identityId
        val roleId = change.roleId
        publishAssignmentChange(tx, context.tenantId, context.correlationId, context.causes, change)
        desiredState?.changed(tx, context.tenantId, listOf(identityId), context.causes, context.correlationId)
        val ref = ObjectRef("ROLE_ASSIGNMENT", null, assignmentId.toString(), change.version)
        val governance = Governance(
            transition = change.transition,
            identityId = identityId.toString(),
            roleId = roleId.toString(),
            assignmentId = assignmentId.toString(),
            endReason = change.endReason,
        )
        audit.append(
            tx,
            TransactionScope.Tenant(context.tenantId),
            listOf(event(context, ref, governance, "EXECUTED", null)),
        )
    }

    private fun publishAssignmentChange(tx: Transaction, tenantId: TenantId, correlationId: String,
        causes: CauseSet, change: Change,
    ) {
        val assignmentId = change.assignmentId
        val identityId = change.identityId
        val roleId = change.roleId
        val now = clock.now()
        events.append(
            tx,
            tenantId,
            EventDraft(
                eventId = ids(),
                type = ROLE_ASSIGNMENT_CHANGED,
                aggregateId = assignmentId,
                aggregateVersion = change.version,
                occurredAt = now,
                correlationId = correlationId,
                key = identityId.toString(),
                payload = mapOf(
                    "assignmentId" to assignmentId.toString(),
                    "identityId" to identityId.toString(),
                    "roleId" to roleId.toString(),
                    "state" to change.state,
                    "validFrom" to AuditJson.timestamp(change.validFrom),
                ),
                causes = causes,
            ),
        )
    }

    /**
     * Abweisung ohne Datensatz der Governance: `objectRef` `OBJECT` nennt die begünstigte Identität, `governance` sie
     * und die Rolle (SPEC-314 Nr. 4 a) und b)).
     */
    private fun rejected(
        context: ProcessCommandContext,
        identityId: UUID,
        roleId: UUID,
        reasonCode: String,
    ): CommandRejected {
        val ref = ObjectRef("OBJECT", IDENTITY, identityId.toString(), null)
        val governance = Governance(CREATE, identityId = identityId.toString(), roleId = roleId.toString())
        return CommandRejected(reasonCode, event(context, ref, governance, "REJECTED", reasonCode))
    }

    private fun event(
        context: ProcessCommandContext,
        ref: ObjectRef,
        governance: Governance,
        outcome: String,
        reasonCode: String?,
    ) = AuditEventDraft(
        tenantId = context.tenantId,
        auditId = ids(),
        actor = PROCESS_ACTOR,
        action = ROLE_ASSIGNMENT_CHANGE,
        objectRef = ref,
        occurredAt = clock.now(),
        correlationId = context.correlationId,
        outcome = outcome,
        reasonCode = reasonCode,
        rulePackageId = context.process.packageId,
        rulePackageVersion = context.process.definitionVersion,
        decisionId = context.decisionId,
        evaluations = context.evaluations.takeIf { it.isNotEmpty() },
        governance = governance,
    )

    private fun text(id: UUID) = TypedValue.Text(id.toString())

    /**
     * Wert eines Attributs der Rolle: Der registrierte Objektspeicher nennt es beim Attributnamen, der Speicher ohne
     * Registry bei der Spalte.
     */
    private fun attribute(role: ObjectInstance, name: String, column: String): ObjectValue? =
        role.properties[name] ?: role.properties[column]

    private fun liveKey(identityId: UUID, roleId: UUID) = "$identityId|$roleId"

    companion object {
        private val FIELDS = listOf(
            FieldDeclaration("identityId", AttributeType.UUID, required = true),
            FieldDeclaration("roleId", AttributeType.UUID, required = true),
        )
        private val ASSIGN_ROLE_DECLARATION = CommandDeclaration("ASSIGN_ROLE", FIELDS, candidate = true)
        private val END_ASSIGNMENT_DECLARATION = CommandDeclaration("END_ASSIGNMENT", FIELDS, candidate = true)

        /** Die Befehle von [assign] und [end] sowie die Ereignistypen des Moduls (SPEC-465 Nr. 4). */
        val DECLARATIONS = ProcessDeclarations(
            listOf(ASSIGN_ROLE_DECLARATION, END_ASSIGNMENT_DECLARATION),
            eventTypes = listOf(
                ROLE_ASSIGNMENT_CHANGED, "RoleChanged.v1", "AccessOfferChanged.v1", "AccessGrantChanged.v1",
            ).map { EventTypeDeclaration(it, declared = false) },
        )

        const val TABLE = "iam_role_assignment"
        const val LIVE_INDEX = "iam_role_assignment_live_key"
        private const val ROLE_INDEX = "iam_role_assignment_role_id"
        private const val IDENTITY_INDEX = "iam_role_assignment_identity_id"
        const val ROLE_ASSIGNMENT = "role_assignment"
        const val ROLE_ASSIGNMENT_CHANGE = "ROLE_ASSIGNMENT_CHANGE"
        const val ROLE_ASSIGNMENT_CHANGED = "RoleAssignmentChanged.v1"
        const val IDENTITY = "identity"
        const val ROLE = "role"

        /** Spalte des Attributs `approvalRequired` (SPEC-253 Nr. 10 a)) im Objektspeicher ohne Registry. */
        const val APPROVAL_REQUIRED = "approval_required"

        /** Handelnder eines Befehls aus einem Prozess im Systemkontext (SPEC-401 Nr. 3 a)). */
        val PROCESS_ACTOR = Actor("system", "process")

        private const val ACTIVE = "ACTIVE"
        private const val SCHEDULED = "SCHEDULED"
        private const val ENDED = "ENDED"
        private const val CREATE = "CREATE"
        private const val END = "END"
        private const val RULE = "RULE"
        private const val REVOKED = "REVOKED"
    }
}
