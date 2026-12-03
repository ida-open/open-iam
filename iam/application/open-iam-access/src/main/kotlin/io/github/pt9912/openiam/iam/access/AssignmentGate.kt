package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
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
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import java.time.Instant
import java.util.UUID

/**
 * Zuweisungsschranke (SPEC-309 Nr. 3) im Umfang der Befehle eines Prozesses: [assign] (`ASSIGN_ROLE`, Herkunft `RULE`)
 * und [end] (`END_ASSIGNMENT`, Ende mit `REVOKED`), je in der Transaktion des Schritts (SPEC-401 Nr. 3).
 *
 * Zuweisen: Die Zeile der Identität wird gesperrt, sodass Änderungen an den Zuweisungen einer Identität nacheinander
 * laufen. Geprüft wird in dieser Reihenfolge: die Identität besteht (`IDENTITY_NOT_ASSIGNABLE`), die Rolle besteht
 * (`OBJECT_NOT_FOUND`), die Rolle verlangt keine Genehmigung (`approval_required`, sonst `ROLE_APPROVAL_REQUIRED`),
 * es besteht keine nicht beendete Zuweisung der Rolle (sonst `NO_EFFECT`). Eine Abweisung ist [CommandRejected] mit dem
 * Ereignis `ROLE_ASSIGNMENT_CHANGE` und `REJECTED`. Beenden trifft allein eine nicht beendete Zuweisung mit Herkunft
 * `RULE` aus dem Paket des Prozesses (SPEC-401 Nr. 1 b)), sonst `NO_EFFECT`. Jedes Ereignis trägt in `governance`
 * Identität und Rolle und `transition` (`CREATE` beim Zuweisen, auch bei einer Abweisung, `END` beim Beenden mit
 * `endReason` `REVOKED`), bei einer Wirkung die Zuweisung; die übrigen Felder nach SPEC-314 Nr. 4 b) fehlen.
 *
 * Jede Wirkung schreibt gemeinsam die Zuweisung in `iam_role_assignment`, die Relation `role_assignment` (sie besteht,
 * solange die Zuweisung `ACTIVE` ist), `ROLE_ASSIGNMENT_CHANGE`, `RoleAssignmentChanged.v1` und die Meldung an
 * [desiredState] (SPEC-309 Nr. 3, SPEC-451 Nr. 6).
 *
 * Grenze: ohne `assignmentRevision`, Lebenszyklus, `identityKinds`, Mehrnutzer- und Service-Account-Rechte, Gültigkeit
 * und Höchstdauer, Funktionstrennung, auslösende Personen und Ausnahmen (SPEC-309 Nr. 3 a) bis c), f) bis j)); eine
 * Zuweisung ist sofort `ACTIVE`.
 */
class AssignmentGate(
    private val objects: ObjectStore,
    private val relations: RelationStore,
    private val records: RecordStore,
    private val outbox: OutboxStore,
    private val audit: AuditWriter,
    private val desiredState: DesiredStateParticipant,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
) {
    val assign: ProcessCommandHandler = Handler(ASSIGN_ROLE_DECLARATION, ::assign)

    val end: ProcessCommandHandler = Handler(END_ASSIGNMENT_DECLARATION, ::end)

    private class Handler(
        declaration: CommandDeclaration,
        private val run: (Transaction, ProcessCommandContext, UUID, UUID) -> CommandResult,
    ) : ProcessCommandHandler {
        override val commandType = declaration.commandType
        override val fields = declaration.fields

        override fun execute(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, TypedValue>,
        ): CommandResult =
            run(tx, context, uuid(fields, "identityId"), uuid(fields, "roleId"))

        private fun uuid(fields: Map<String, TypedValue>, name: String): UUID =
            UUID.fromString((fields.getValue(name) as TypedValue.Text).value)
    }

    private fun assign(tx: Transaction, context: ProcessCommandContext, identityId: UUID, roleId: UUID): CommandResult {
        objects.find(tx, context.tenantId, IDENTITY, identityId, forUpdate = true)
            ?: throw rejected(context, identityId, roleId, "IDENTITY_NOT_ASSIGNABLE")
        val role = objects.find(tx, context.tenantId, ROLE, roleId, forUpdate = false)
            ?: throw rejected(context, identityId, roleId, "OBJECT_NOT_FOUND")
        if (role.properties[APPROVAL_REQUIRED] != TypedValue.Bool(false))
            throw rejected(context, identityId, roleId, "ROLE_APPROVAL_REQUIRED")
        if (live(tx, context, identityId, roleId) != null) return CommandResult(CommandResult.Outcome.NO_EFFECT)
        val assignmentId = ids()
        val now = clock.now()
        records.insert(
            tx,
            context.tenantId,
            TABLE,
            Record(
                mapOf(
                    "assignment_id" to text(assignmentId),
                    "identity_id" to text(identityId),
                    "role_id" to text(roleId),
                    "valid_from" to TypedValue.Text(now.toString()),
                    "state" to TypedValue.Text(ACTIVE),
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
            ),
        )
        relations.insert(
            tx,
            context.tenantId,
            RelationInstance(context.tenantId, assignmentId, ROLE_ASSIGNMENT, roleId, identityId, 1),
        )
        changed(tx, context, Change(assignmentId, identityId, roleId, ACTIVE, 1, now, CREATE))
        return CommandResult(CommandResult.Outcome.APPLIED, assignmentId)
    }

    private fun end(tx: Transaction, context: ProcessCommandContext, identityId: UUID, roleId: UUID): CommandResult {
        val assignment = live(tx, context, identityId, roleId)
            ?.takeIf { it.fields["origin_kind"] == TypedValue.Text(RULE) }
            ?.takeIf { it.fields["origin_package_id"] == TypedValue.Text(context.process.packageId) }
            ?: return CommandResult(CommandResult.Outcome.NO_EFFECT)
        val assignmentId = UUID.fromString((assignment.fields.getValue("assignment_id") as TypedValue.Text).value)
        val version = (assignment.fields.getValue("version") as TypedValue.Integer).value
        val ended = records.update(
            tx,
            context.tenantId,
            TABLE,
            listOf(text(assignmentId)),
            Record(mapOf("version" to TypedValue.Integer(version))),
            Record(
                mapOf(
                    "state" to TypedValue.Text(ENDED),
                    "end_reason" to TypedValue.Text(REVOKED),
                    "live_key" to null,
                    "version" to TypedValue.Integer(version + 1),
                ),
            ),
        )
        check(ended) { "Zuweisung änderte sich trotz Sperre" }
        check(relations.delete(tx, context.tenantId, ROLE_ASSIGNMENT, assignmentId, expectedVersion = 1)) {
            "Relation der Zuweisung fehlt"
        }
        val validFrom = Instant.parse((assignment.fields.getValue("valid_from") as TypedValue.Text).value)
        changed(tx, context, Change(assignmentId, identityId, roleId, ENDED, version + 1, validFrom, END, REVOKED))
        return CommandResult(CommandResult.Outcome.APPLIED, assignmentId)
    }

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

    /** Audit, Outbox und Meldung des Sollzustands einer Änderung der Zuweisung. */
    private fun changed(tx: Transaction, context: ProcessCommandContext, change: Change) {
        val assignmentId = change.assignmentId
        val identityId = change.identityId
        val roleId = change.roleId
        val now = clock.now()
        val eventId = ids()
        val body = CanonicalJson.bytes(
            mapOf(
                "eventId" to eventId.toString(),
                "tenantId" to context.tenantId.value,
                "type" to ROLE_ASSIGNMENT_CHANGED,
                "assignmentId" to assignmentId.toString(),
                "identityId" to identityId.toString(),
                "roleId" to roleId.toString(),
                "state" to change.state,
                "validFrom" to AuditJson.timestamp(change.validFrom),
                "version" to change.version,
                "occurredAt" to now.toString(),
                "correlationId" to context.correlationId,
            ),
        )
        outbox.append(
            tx,
            context.tenantId,
            OutboxEntry(
                eventId = eventId,
                aggregateId = assignmentId,
                occurredAt = now,
                type = ROLE_ASSIGNMENT_CHANGED,
                key = identityId.toString(),
                headers = mapOf("tenantId" to context.tenantId.value),
                body = body,
                messageDigest = Sha256.hex(body),
                causes = context.causes,
            ),
        )
        desiredState.changed(tx, context.tenantId, listOf(identityId), context.causes, context.correlationId)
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
        governance = governance,
    )

    private fun text(id: UUID) = TypedValue.Text(id.toString())

    private fun liveKey(identityId: UUID, roleId: UUID) = "$identityId|$roleId"

    companion object {
        private val FIELDS = listOf(
            FieldDeclaration("identityId", AttributeType.UUID, required = true),
            FieldDeclaration("roleId", AttributeType.UUID, required = true),
        )
        private val ASSIGN_ROLE_DECLARATION = CommandDeclaration("ASSIGN_ROLE", FIELDS)
        private val END_ASSIGNMENT_DECLARATION = CommandDeclaration("END_ASSIGNMENT", FIELDS)

        /** Die Befehle von [assign] und [end] mit ihren Feldern; Katalog und Typprüfung der Komposition lesen sie. */
        val DECLARATIONS = ProcessDeclarations(listOf(ASSIGN_ROLE_DECLARATION, END_ASSIGNMENT_DECLARATION))

        const val TABLE = "iam_role_assignment"
        const val LIVE_INDEX = "iam_role_assignment_live_key"
        const val ROLE_ASSIGNMENT = "role_assignment"
        const val ROLE_ASSIGNMENT_CHANGE = "ROLE_ASSIGNMENT_CHANGE"
        const val ROLE_ASSIGNMENT_CHANGED = "RoleAssignmentChanged.v1"
        const val IDENTITY = "identity"
        const val ROLE = "role"

        /** Spalte des Attributs `approvalRequired` (SPEC-253 Nr. 10 a)). */
        const val APPROVAL_REQUIRED = "approval_required"

        /** Handelnder eines Befehls aus einem Prozess im Systemkontext (SPEC-401 Nr. 3 a)). */
        val PROCESS_ACTOR = Actor("system", "process")

        private const val ACTIVE = "ACTIVE"
        private const val ENDED = "ENDED"
        private const val CREATE = "CREATE"
        private const val END = "END"
        private const val RULE = "RULE"
        private const val REVOKED = "REVOKED"
    }
}
