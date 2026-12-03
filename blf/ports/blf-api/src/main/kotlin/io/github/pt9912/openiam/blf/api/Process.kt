package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/**
 * Ereignis der Outbox, für das im Commit seiner Mutation Prozessinstanzen entstehen (SPEC-454 Nr. 7, SPEC-492 Nr. 3):
 * Typ, bei `ObjectChanged.v2` `typeId` und `change` aus dem Inhalt, das auslösende Objekt und der Umschlag.
 */
data class TriggerEvent(
    val eventId: UUID,
    val type: String,
    val typeId: String?,
    val change: String?,
    val subjectId: UUID?,
    val occurredAt: Instant,
    val correlationId: String,
    val causes: CauseSet,
)

/** Legt in der Transaktion des Aufrufers die Instanzen an, die [TriggerEvent] auslöst; Umsetzung `blf-process`. */
fun interface ProcessStarter {
    fun start(tx: Transaction, tenantId: TenantId, event: TriggerEvent)
}

/** Gebundener Stand, Definition und Schritt einer Instanz (SPEC-457). */
data class StepRef(
    val packageId: String,
    val version: String,
    val digest: String,
    val definitionId: String,
    val stepId: String,
)

/**
 * Eingaben eines Schritts (SPEC-457): bei `EVALUATE_RULE` `matched` und `decisionId`, bei `APPLY_COMMAND` in `values`
 * die Felder des Befehls. Ein Wert des Typs `UUID` steht als Text in Kleinschreibung.
 */
data class StepInputs(val matched: Boolean?, val decisionId: UUID?, val values: Map<String, TypedValue>)

/**
 * Auswertung eines Schritts in der Transaktion des Aufrufers (SPEC-457 Nr. 1); Umsetzung `blf-engine`, Aufrufer
 * `blf-process`. Sie schreibt nichts und fragt die Policy nicht; ein Fehler ist [BlfException] mit einem Code nach
 * SPEC-457 Nr. 2.
 */
fun interface StepEvaluation {
    fun evaluate(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subjectId: UUID?,
        results: Map<String, Boolean>,
        correlationId: String,
    ): StepInputs
}

/** Feld eines Befehls mit Name, Typ und Pflicht (SPEC-401 Nr. 3). */
data class FieldDeclaration(val name: String, val type: AttributeType, val required: Boolean)

/** Befehlsart mit ihren Feldern, wie ein [ProcessCommandHandler] sie nennt. */
data class CommandDeclaration(val commandType: String, val fields: List<FieldDeclaration>)

/**
 * Was die Teilnehmer an Prozessdefinitionen deklarieren (SPEC-457), in der Teilmenge des Wegs: die Befehle mit ihren
 * Feldern, ohne `eventTypes` und `activities`. Die Prüfung der Definitionen liest die Felder der Befehle von hier.
 */
data class ProcessDeclarations(val commands: List<CommandDeclaration>) {
    fun command(commandType: String): CommandDeclaration? = commands.firstOrNull { it.commandType == commandType }

    companion object {
        /** Die Deklarationen der Handler, je Befehlsart höchstens eine. */
        fun of(handlers: List<ProcessCommandHandler>): ProcessDeclarations =
            ProcessDeclarations(handlers.map { CommandDeclaration(it.commandType, it.fields) }).also { declarations ->
                require(declarations.commands.map { it.commandType }.toSet().size == handlers.size) {
                    "je Befehlsart höchstens ein Handler"
                }
            }
    }
}

/** Prozess, aus dem ein Befehl stammt (SPEC-401 Nr. 3). */
data class ProcessRef(val packageId: String, val definitionId: String, val definitionVersion: String)

/**
 * Systemkontext eines Befehls (SPEC-401 Nr. 3 a)); allein das Framework erzeugt ihn. `decisionId` ist die des zuletzt
 * ausgeführten `EVALUATE_RULE`, ohne einen fehlt sie (SPEC-462 Nr. 4).
 */
data class ProcessCommandContext(
    val tenantId: TenantId,
    val process: ProcessRef,
    val instanceId: UUID,
    val stepId: String,
    val commandId: String,
    val decisionId: UUID?,
    val causes: CauseSet,
    val correlationId: String,
)

data class CommandResult(val outcome: Outcome, val resourceId: UUID? = null) {
    enum class Outcome { APPLIED, NO_EFFECT }
}

/**
 * Handler einer Befehlsart (SPEC-401 Nr. 3 b)), interner Vertrag: führt den Befehl in der Transaktion des Schritts aus.
 * `fields` sind die ausgewerteten Felder nach SPEC-462 Nr. 4. Eine Abweisung, die ein Audit-Ereignis verlangt, ist
 * [CommandRejected].
 */
interface ProcessCommandHandler {
    val commandType: String

    /** Felder des Befehls; aus ihnen entsteht [ProcessDeclarations] (SPEC-401 Nr. 3, SPEC-457). */
    val fields: List<FieldDeclaration>

    fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, TypedValue>): CommandResult
}

/**
 * Abweisung eines Befehls mit dem Code des Moduls (`reasonCode`) und dem Ereignis `REJECTED`, das das Framework nach
 * dem Zurückrollen in eigener Transaktion erfasst (SPEC-401 Nr. 2).
 */
class CommandRejected(val reasonCode: String, val event: AuditEventDraft) : RuntimeException(reasonCode)
