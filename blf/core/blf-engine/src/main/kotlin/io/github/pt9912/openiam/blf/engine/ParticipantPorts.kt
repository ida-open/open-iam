package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationParticipant

/** Der Teilnehmer bestimmt die Pflicht, die Komposition liefert die für ihn tatsächlich gebundenen Verträge. */
fun requireParticipantPorts(participant: InitializationParticipant, boundPorts: Set<String>) {
    val missing = participant.requiredPorts().firstOrNull { it !in boundPorts } ?: return
    throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = missing)
}

/** Eine fehlende Instanz erfüllt den angegebenen Vertrag in der gebundenen Komposition nicht. */
fun requireParticipantPorts(participant: InitializationParticipant, bindings: Map<String, Any?>) =
    requireParticipantPorts(participant, bindings.filterValues { it != null }.keys)
