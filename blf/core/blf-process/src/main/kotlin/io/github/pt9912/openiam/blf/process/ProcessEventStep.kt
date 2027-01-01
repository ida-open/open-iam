package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.Trigger
import io.github.pt9912.openiam.blf.model.checked
import java.util.UUID

/**
 * Fälliger `EMIT_EVENT` des Kerns (SPEC-462, SPEC-465 Nr. 4): hängt in der Transaktion des Schritts genau ein Ereignis
 * des deklarierten Typs an. `aggregateId` und Schlüssel sind das Objekt der Instanz, ohne eines die `instanceId`;
 * `aggregateVersion` ist die Version des Objekts beim Schritt, ohne bestehendes Objekt 1. Das Objekt liest der Schritt
 * ohne Sperre; ein Objekt eines anderen Mandanten gilt als nicht bestehend (SPEC-300 Nr. 5). `payload` trägt allein
 * `definitionId`, `instanceId` und `typeId`, keinen Attributwert. `typeId` ist der Typ des bestehenden Objekts,
 * nach dessen Löschen der, den der Auslöser der Definition festlegt; legt er keinen fest oder fehlt das Objekt der
 * Instanz, fehlt das Feld. [sourceType] nennt den Quelltyp einer Relationsart.
 *
 * Die Urheber sind die der Instanz, vereinigt mit denen der Regelresultate jedes `BRANCH` auf dem gelaufenen Weg
 * (SPEC-402 Nr. 7 e)). Jeder Aufruf bildet eine neue `eventId`; dass ein Schritt ein Ereignis erzeugt, hält der
 * gemeinsame Commit mit seinem Ausgang.
 *
 * Kopplung: Der Vergleich der eigenen Instanz nach dem Anhängen gilt dem ganzen Stand. [EventWriter] ändert in der
 * Transaktion deshalb keine bestehende Instanz; wartende, auch die eigene, setzt die Verarbeitung nach dem Commit fort
 * (SPEC-492 Nr. 3 a)).
 */
internal class ProcessEventStep private constructor(
    private val writer: EventWriter,
    private val objects: ObjectStoreReads,
    private val clock: Clock,
    private val sourceType: (String) -> String?,
) {
    /** Hängt das Ereignis an und nennt den folgenden Schritt. */
    fun emit(continuation: ContinueProcess, step: Step.EmitEvent): String {
        val tx = continuation.tx
        val current = continuation.current
        val definition = continuation.definition
        val typeId = fixedType(definition.trigger)
        val stored = current.subjectId?.let { stored(tx, current, typeId, it) }
        val aggregateId = current.subjectId ?: current.instanceId
        writer.append(tx, current.tenantId, EventDraft(
            eventId = UUID.randomUUID(),
            type = step.eventType,
            aggregateId = aggregateId,
            aggregateVersion = stored?.version ?: 1,
            occurredAt = clock.now(),
            correlationId = current.correlationId,
            key = aggregateId.toString(),
            payload = buildMap {
                put("definitionId", current.definitionId)
                put("instanceId", current.instanceId.toString())
                current.subjectId?.let { stored?.typeId ?: typeId }?.let { put("typeId", it) }
            },
            causes = ProcessStandwahl.union(
                current.causes, ProcessStandwahl.taken(definition, current).branchCauses(definition),
            ),
        ))
        return step.next ?: definition.following(step)
    }

    /** Der Objekttyp, den [trigger] festlegt (SPEC-465 Nr. 4); `null`, wenn erst das Ereignis ihn bestimmt. */
    private fun fixedType(trigger: Trigger): String? =
        trigger.typeId ?: trigger.relationTypeId?.let(sourceType)

    private fun stored(tx: Transaction, current: ProcessInstance, typeId: String?, objectId: UUID): ObjectInstance? =
        (typeId ?: objects.typeOf(tx, current.tenantId, objectId))
            ?.let { objects.find(tx, current.tenantId, it, objectId, forUpdate = false) }

    companion object {
        /** Ohne [writer] oder [objects] endet der Aufbau mit `PORT_NOT_CONFIGURED`. */
        fun of(writer: EventWriter?, objects: ObjectStoreReads?, clock: Clock, catalog: CatalogView): ProcessEventStep {
            if (writer == null || objects == null) throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
            return ProcessEventStep(writer, objects.checked(), clock) { catalog.relation(it)?.sourceTypeId }
        }
    }
}
