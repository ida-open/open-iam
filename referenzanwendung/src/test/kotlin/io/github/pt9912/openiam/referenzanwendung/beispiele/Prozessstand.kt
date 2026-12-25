package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.ProcessInstanceFilter
import io.github.pt9912.openiam.blf.api.ProcessInstanceQueryPort
import io.github.pt9912.openiam.blf.api.ProcessInstanceView
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.SecurityContext

/** Beispiel: liest seitenweise alle Instanzen mit [status], auf Wunsch allein die einer Korrelationskennung. */
fun prozessinstanzen(
    instanzen: ProcessInstanceQueryPort,
    kontext: SecurityContext,
    status: ProcessStatus,
    korrelationskennung: String? = null,
    jeSeite: Int = 50,
): List<ProcessInstanceView> {
    val filter = ProcessInstanceFilter(status = status, correlationId = korrelationskennung)
    val gefunden = mutableListOf<ProcessInstanceView>()
    var cursor: String? = null
    do {
        val seite = instanzen.list(kontext, filter, cursor, jeSeite)
        gefunden += seite.items
        cursor = seite.nextCursor
    } while (cursor != null)
    return gefunden
}
