package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/**
 * Ein Ereignis, wie ein Modul es meldet: Umschlag und `payload` nach SPEC-003 und SPEC-465 Nr. 1 und 4. `key` ist der
 * Nachrichtenschlüssel (SPEC-465 Nr. 4), `payload` hat nur gesetzte Felder (kein `null`) mit Werten des kanonischen
 * JSON; `tenantId` und `occurredAt` stehen allein im Umschlag, den [EventWriter] bildet.
 */
class EventDraft(
    val eventId: UUID,
    val type: String,
    val aggregateId: UUID,
    val aggregateVersion: Long,
    val occurredAt: Instant,
    val correlationId: String,
    val key: String,
    val payload: Map<String, Any>,
    val causes: CauseSet,
)

/**
 * Hängt ein Ereignis in der Transaktion der Änderung an (SPEC-440 Nr. 6 h)); Umsetzung `blf-engine`, Aufrufer jedes
 * Modul, das Ereignisse schreibt. Der Schreiber kennt den Prozesskern nicht.
 */
fun interface EventWriter {
    fun append(tx: Transaction, tenantId: TenantId, event: EventDraft)
}
