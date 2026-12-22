package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ObservedCandidateStepInputs
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.access.AssignmentGate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue

/** Beobachtungsdaten der legitimen Testkomposition mit der tatsächlichen Transaktion des jeweiligen Aufrufs. */
internal class HerkunftsSpur {
    data class Auswertung(
        val tx: Transaction, val tenantId: TenantId, val ref: StepRef, val subject: CandidateSubject,
        val correlation: String, val observed: ObservedCandidateStepInputs,
    )

    data class Historie(
        val tx: Transaction, val tenantId: TenantId, val typeId: String, val objectId: UUID,
        val from: Long, val through: Long, val versions: List<ObjectVersionWithProvenance>,
    )

    data class Vorbereitung(
        val tx: Transaction, val context: ProcessCommandContext, val fields: Map<String, ObjectValue>,
        val prepared: PreparedProcessCommand,
    )

    data class Anwendung(val tx: Transaction, val prepared: PreparedProcessCommand, val result: CommandResult)
    data class Schreibung<T>(val tx: Transaction, val tenantId: TenantId, val value: T)
    data class Meldung(val identities: List<UUID>, val causes: CauseSet, val correlation: String)

    val evaluations = mutableListOf<Auswertung>()
    val histories = mutableListOf<Historie>()
    val preparations = mutableListOf<Vorbereitung>()
    val applications = mutableListOf<Anwendung>()
    val assignments = mutableListOf<Schreibung<Record>>()
    val commands = mutableListOf<Schreibung<CommandRecord>>()
    val audits = mutableListOf<Schreibung<AuditEventDraft>>()
    val notifications = mutableListOf<Schreibung<Meldung>>()
}

/** Der nach der Ausführung in einer eigenen Lesetransaktion festgestellte Speicherstand. */
internal data class HerkunftsSpeicherstand(
    val tx: Transaction,
    val version: ObjectVersionWithProvenance,
    val event: OutboxEntry,
    val instance: Record,
    val assignment: Record,
    val relation: RelationInstance,
    val command: CommandRecord,
    val audit: AuditEventDraft,
    val revision: Record,
    val assignmentCauses: CauseSet,
)

/** Unabhängige Sollbezüge des legitimen Fachfalls und die tatsächlich aus der regulären Anlage gebundene Kennung. */
internal data class HerkunftsSoll(
    val tenantId: TenantId,
    val stand: RuleStand,
    val subject: UUID,
    val version: Long,
    val instanceId: UUID,
    val role: UUID,
    val correlation: String,
)

/**
 * Der Prüfer ist ein Testorakel über beobachteten Aufrufen und lesbaren technischen Belegen der Speicherprobe.
 * Er nutzt die fachlichen Teilnehmer nur über deren tatsächlich aufgezeichnete Ergebnisse.
 */
internal object ProzessHerkunftPruefer {
    /** Technische Zuordnung muss eindeutig sein. Diese Formprüfung trägt auch getrennte neutrale Formfälle. */
    fun <T> eindeutig(values: List<T>, matches: (T) -> Boolean): T {
        val matching = values.filter(matches)
        assertEquals(1, matching.size, "technischer Beleg ist genau einmal zuordenbar")
        return matching.single()
    }

    fun pruefen(soll: HerkunftsSoll, spur: HerkunftsSpur, stand: HerkunftsSpeicherstand) {
        val prepared = spur.preparations.single()
        val applied = spur.applications.single()
        val context = prepared.context
        val decision = checkNotNull(context.decisionId)
        assertSame(prepared.tx, applied.tx)
        assertSame(prepared.prepared, applied.prepared)
        assertNotSame(applied.tx, stand.tx)
        assertEquals(CommandResult.Outcome.APPLIED, applied.result.outcome)
        val assignmentId = checkNotNull(applied.result.resourceId)
        assertEquals(soll.tenantId, context.tenantId)
        assertEquals(soll.instanceId, context.instanceId)
        assertEquals(soll.correlation, context.correlationId)
        assertEquals(soll.stand.packageId, context.process.packageId)
        assertEquals(soll.stand.version, context.process.definitionVersion)
        assertEquals(DEFINITION, context.process.definitionId)
        assertEquals(ASSIGN, context.stepId)
        auswertung(soll, spur, prepared, decision)
        historie(soll, spur, prepared, stand)
        speicherung(soll, spur, prepared, stand, assignmentId)
    }

    private fun auswertung(
        soll: HerkunftsSoll, spur: HerkunftsSpur, prepared: HerkunftsSpur.Vorbereitung, decision: UUID,
    ) {
        val pairs = spur.evaluations.chunked(2)
        assertEquals(2, pairs.size)
        pairs.forEach { pair ->
            assertEquals(listOf(CHECK, ASSIGN), pair.map { it.ref.stepId })
            pair.forEach { evaluation ->
                assertSame(prepared.tx, evaluation.tx)
                assertEquals(soll.tenantId, evaluation.tenantId)
                assertEquals(soll.subject, evaluation.subject.instance.id)
                assertEquals(soll.version, evaluation.subject.inputObjectVersion)
                assertEquals(soll.version, evaluation.subject.instance.version)
                assertEquals(soll.correlation, evaluation.correlation)
                assertEquals(soll.stand.digest, evaluation.ref.digest)
                assertEquals(soll.stand.packageId, evaluation.ref.packageId)
                assertEquals(soll.stand.version, evaluation.ref.version)
                assertEquals(DEFINITION, evaluation.ref.definitionId)
            }
        }
        val selected = eindeutig(pairs) { it.first().observed.inputs.result.decisionId == decision }
        val rule = selected.first().observed
        val expectedRead = listOf(CandidateRead("identity", soll.subject, soll.version, ATTRIBUTE))
        assertEquals(true, rule.inputs.result.matched)
        assertEquals(expectedRead, rule.ruleReads)
        assertEquals(expectedRead, rule.inputs.ruleDependencies?.reads)
        val fields = selected.last().observed
        assertEquals(mapOf("identityId" to emptyList<CandidateRead>(), "roleId" to emptyList()), fields.fieldReads)
        val values = mapOf("identityId" to TypedValue.Text(soll.subject.toString()),
            "roleId" to TypedValue.Text(soll.role.toString()))
        assertEquals(values, fields.inputs.result.values)
        assertEquals(values, prepared.fields)
        assertEquals(fields.fieldReads, fields.inputs.fieldDependencies.mapValues { it.value.reads })
    }

    private fun historie(
        soll: HerkunftsSoll, spur: HerkunftsSpur, prepared: HerkunftsSpur.Vorbereitung, stand: HerkunftsSpeicherstand,
    ) {
        val history = spur.histories.single()
        assertSame(prepared.tx, history.tx)
        assertEquals(soll.tenantId, history.tenantId)
        assertEquals("identity", history.typeId)
        assertEquals(soll.subject, history.objectId)
        assertEquals(soll.version, history.from)
        assertEquals(soll.version, history.through)
        assertEquals(listOf(stand.version), history.versions)
        val version = stand.version.instance
        assertEquals(soll.subject, version.id)
        assertEquals(soll.version, version.version)
        val provenance = checkNotNull(stand.version.provenance)
        assertTrue(ATTRIBUTE in checkNotNull(provenance.changedAttributeIds))
        val origin = checkNotNull(provenance.objectEvent)
        assertEquals(stand.event.eventId, origin.eventId)
        assertEquals(stand.event.occurredAt, origin.occurredAt)
        assertEquals(soll.correlation, origin.correlationId)
        assertEquals(soll.subject, stand.event.aggregateId)
        assertEquals("ObjectChanged.v2", stand.event.type)
        assertEquals(stand.event.causes, provenance.causes)
        assertEquals(provenance.causes, prepared.context.causes)
        assertEquals(RecordValue.Uuid(origin.eventId), stand.instance.fields["trigger_event_id"])
        assertEquals(TypedValue.Integer(soll.version), stand.instance.fields["trigger_object_version"])
    }

    private fun speicherung(
        soll: HerkunftsSoll, spur: HerkunftsSpur, prepared: HerkunftsSpur.Vorbereitung,
        stand: HerkunftsSpeicherstand, assignmentId: UUID,
    ) {
        val context = prepared.context
        val written = spur.assignments.single()
        assertSame(prepared.tx, written.tx)
        assertEquals(soll.tenantId, written.tenantId)
        assertEquals(written.value, stand.assignment)
        assertEquals(TypedValue.Text("ACTIVE"), stand.assignment.fields["state"])
        assertEquals(TypedValue.Text(soll.role.toString()), stand.assignment.fields["role_id"])
        assertEquals(TypedValue.Text(soll.subject.toString()), stand.assignment.fields["identity_id"])
        assertEquals(TypedValue.Text(assignmentId.toString()), stand.assignment.fields["assignment_id"])
        assertEquals(TypedValue.Text(soll.stand.packageId), stand.assignment.fields["origin_package_id"])
        assertEquals(TypedValue.Text(soll.stand.version), stand.assignment.fields["origin_rule_package_version"])
        assertEquals(TypedValue.Text("RULE"), stand.assignment.fields["origin_kind"])
        assertEquals(TypedValue.Text(DEFINITION), stand.assignment.fields["origin_definition_id"])
        val effective = CauseSet.of(context.causes.origins + CauseOrigin.OPERATION, context.causes.actors)
        assertEquals(TypedValue.Text(CauseSetCodec.write(effective)), stand.assignment.fields["origin_causes"])
        assertEquals(effective, stand.assignmentCauses)
        assertEquals(TypedValue.Text(context.decisionId.toString()), stand.assignment.fields["origin_decision_id"])
        assertEquals(RelationInstance(soll.tenantId, assignmentId, AssignmentGate.ROLE_ASSIGNMENT,
            soll.role, soll.subject, 1), stand.relation)
        assertEquals(TypedValue.Integer(1), stand.revision.fields["revision"])
        befehl(soll, spur, prepared, stand.command, assignmentId)
        entscheidung(soll, stand.instance, checkNotNull(context.decisionId), stand.event.causes)
        benachrichtigung(soll, spur, prepared, stand.audit, assignmentId)
    }

    private fun befehl(
        soll: HerkunftsSoll, spur: HerkunftsSpur, prepared: HerkunftsSpur.Vorbereitung,
        stored: CommandRecord, assignmentId: UUID,
    ) {
        val record = spur.commands.single()
        assertSame(prepared.tx, record.tx)
        assertEquals(soll.tenantId, record.tenantId)
        assertEquals(record.value, stored)
        assertEquals(CommandKey(soll.tenantId, CommandCaller.Process(soll.instanceId), "ProcessCommands.execute",
            prepared.context.commandId), stored.key)
        assertEquals(mapOf("outcome" to "APPLIED", "resourceId" to assignmentId.toString()),
            JsonReader.read(stored.result))
    }

    private fun entscheidung(soll: HerkunftsSoll, record: Record, decision: UUID, causes: CauseSet) {
        assertEquals(RecordValue.Uuid(soll.instanceId), record.fields["instance_id"])
        assertEquals(TypedValue.Text("confirm"), record.fields["current_step"])
        val results = JsonReader.read((record.fields.getValue("results") as RecordValue.Json).value)
        assertEquals(listOf(mapOf("stepId" to CHECK, "matched" to true, "decisionId" to decision.toString(),
            "processBasis" to mapOf("candidate" to "O", "inputObjectVersion" to soll.version,
                "lockedObjectVersion" to soll.version, "ownOverlays" to emptyList<Any>()),
            // Die Regel liest das auslösende Objekt; seine Urheber sind die des anlegenden Aufrufs (SPEC-124).
            "causes" to JsonReader.read(CauseSetCodec.write(causes)))), results)
    }

    private fun benachrichtigung(
        soll: HerkunftsSoll, spur: HerkunftsSpur, prepared: HerkunftsSpur.Vorbereitung,
        audit: AuditEventDraft, assignmentId: UUID,
    ) {
        val notification = spur.notifications.single()
        assertSame(prepared.tx, notification.tx)
        assertEquals(soll.tenantId, notification.tenantId)
        val causes = prepared.context.causes
        val effective = CauseSet.of(causes.origins + CauseOrigin.OPERATION, causes.actors)
        assertEquals(HerkunftsSpur.Meldung(listOf(soll.subject), effective, soll.correlation), notification.value)
        val writtenAudit = spur.audits.single()
        assertSame(prepared.tx, writtenAudit.tx)
        assertEquals(soll.tenantId, writtenAudit.tenantId)
        assertEquals(writtenAudit.value, audit)
        assertEquals("EXECUTED", audit.outcome)
        assertEquals(soll.correlation, audit.correlationId)
        assertEquals(soll.stand.packageId, audit.rulePackageId)
        assertEquals(soll.stand.version, audit.rulePackageVersion)
        assertEquals(assignmentId.toString(), audit.objectRef.id)
        val governance = checkNotNull(audit.governance)
        assertEquals(soll.subject.toString(), governance.identityId)
        assertEquals(soll.role.toString(), governance.roleId)
        assertEquals(assignmentId.toString(), governance.assignmentId)
    }

    const val ATTRIBUTE = "x_department"
    const val DEFINITION = "regular_assignment"
    const val CHECK = "check"
    const val ASSIGN = "assign"
}
