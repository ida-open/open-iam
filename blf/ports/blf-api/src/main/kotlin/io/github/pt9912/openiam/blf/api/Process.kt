package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * Legt in der Transaktion des Aufrufers die Instanzen an, die das Ereignis auslöst; Umsetzung `blf-process`.
 * [entry] ist die Zeile, wie sie in der Outbox steht: Das auslösende Objekt, `typeId` und `change` bestimmt die
 * Umsetzung aus Umschlag und Inhalt nach SPEC-465 Nr. 4 (SPEC-440 Nr. 6 h)).
 */
fun interface ProcessStarter {
    fun start(tx: Transaction, tenantId: TenantId, entry: OutboxEntry)
}

/**
 * Setzt in der Transaktion von `EVENT_PROCESSING` die Instanzen fort, die auf das Ereignis warten; Umsetzung
 * `blf-process`. Der Aufruf hält das Ereignis fest, führt einen festgelegten Abbruch aus und legt keine Instanz an.
 * [entry] ist die Zeile, wie sie in der Outbox steht. Ein schon festgehaltenes Ereignis bleibt ohne Wirkung
 * (SPEC-440 Nr. 6 h), SPEC-492 Nr. 3 a)).
 */
fun interface WaitingProcesses {
    fun process(tx: Transaction, tenantId: TenantId, entry: OutboxEntry)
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
 * die Felder des Befehls, je Attribut von `properties` das Feld `properties.<attributeId>` (SPEC-401 Nr. 1 e) (4)).
 * Ein Wert steht in der Form nach SPEC-001 (SPEC-401 Nr. 1 e) (5)), einer des Typs `UUID` als Text in Kleinschreibung.
 */
data class StepInputs(val matched: Boolean?, val decisionId: UUID?, val values: Map<String, ObjectValue>)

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

/**
 * Befehlsart mit ihren Feldern, wie ein [ProcessCommandHandler] sie nennt. [candidate] ist wahr, wenn für die
 * Befehlsart ein [ProcessCandidateCommandHandler] unter der Standwahl gebunden ist (SPEC-401 Nr. 3 b)).
 */
data class CommandDeclaration(
    val commandType: String,
    val fields: List<FieldDeclaration>,
    val candidate: Boolean = false,
) {
    /** JVM-Konstruktor der Form ohne [candidate]. */
    constructor(commandType: String, fields: List<FieldDeclaration>) : this(commandType, fields, candidate = false)

    /** `copy` und `copy$default` der Form ohne [candidate]; [candidate] bleibt. */
    @Deprecated("Frühere Feldform", level = DeprecationLevel.HIDDEN)
    @JvmName("copy")
    fun copyOhneCandidate(
        commandType: String = this.commandType,
        fields: List<FieldDeclaration> = this.fields,
    ): CommandDeclaration = CommandDeclaration(commandType, fields, candidate)
}

/** Ereignistyp der Komposition. [declared] ist wahr bei einem von der Anwendung deklarierten Typ (SPEC-005 Nr. 5). */
data class EventTypeDeclaration(val type: String, val declared: Boolean)

/** Befehlsfelder und Ereignistypen für die Prüfung von Prozessdefinitionen (SPEC-457). */
data class ProcessDeclarations(
    val commands: List<CommandDeclaration>,
    val eventTypes: List<EventTypeDeclaration> = emptyList(),
) {
    fun command(commandType: String): CommandDeclaration? = commands.firstOrNull { it.commandType == commandType }

    fun emitsFrameworkEvent(type: String): Boolean = eventTypes.any { it.type == type && !it.declared }

    companion object {
        /** Die Deklarationen der Handler, je Befehlsart höchstens eine; `candidate` je Kandidaten-Handler. */
        fun of(handlers: List<ProcessCommandHandler>): ProcessDeclarations =
            ProcessDeclarations(handlers.map {
                CommandDeclaration(it.commandType, it.fields, candidate = it is ProcessCandidateCommandHandler)
            }).also { declarations ->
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
 * ausgeführten `EVALUATE_RULE`, sofern vorhanden (SPEC-462 Nr. 4). [evaluations] nennt die Resultate auf dem
 * gewählten Weg bis zum Befehl in Schrittfolge. Der Handler übernimmt sie in jedes Audit des Befehls.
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
    val evaluations: List<AuditEvaluation>,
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

    fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>): CommandResult
}

/**
 * Abweisung eines Befehls mit dem Code der Abweisung (`reasonCode`) und, wo sie eines verlangt, dem Ereignis
 * `REJECTED`, das das Framework nach dem Zurückrollen in eigener Transaktion erfasst (SPEC-401 Nr. 3 e)). [event]
 * fehlt, wenn `MutationParticipant.rejected` bereits eines erfasst hat oder SPEC-123 e) für den Code keines verlangt.
 */
class CommandRejected(val reasonCode: String, val event: AuditEventDraft? = null) : RuntimeException(reasonCode)
