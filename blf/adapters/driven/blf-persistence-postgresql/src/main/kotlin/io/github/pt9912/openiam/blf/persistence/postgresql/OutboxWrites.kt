package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Instant
import java.util.UUID

internal const val OUTBOX_SENT_ORDER = "sent_at, COALESCE(sent_at_submicro, 0)"

/** Die gebundene Outbox meldet die physische Zeilenzahl jeder Anweisung. */
internal interface OutboxWriteAccess {
    fun markHandled(eventId: UUID, handledAt: Instant): Int
    fun markSent(eventId: UUID, sentAt: Instant): Int
    fun purgeSent(sentUntil: Instant, limit: Int): Int
    fun eraseTenant(limit: Int): Int
}

internal class OutboxWriter(private val writer: (Transaction, TenantId) -> OutboxWriteAccess) {
    fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean =
        writer(tx, tenantId).markHandled(eventId, handledAt) == 1

    fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Boolean =
        writer(tx, tenantId).markSent(eventId, sentAt) == 1

    fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Int =
        deleteBatch(writer(tx, tenantId), limit) { purgeSent(sentUntil, limit) }

    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        deleteBatch(writer(tx, tenantId), limit) { eraseTenant(limit) }

    /** Der Aufrufer bindet die Transaktion vor dieser Prüfung. */
    private inline fun deleteBatch(access: OutboxWriteAccess, limit: Int, delete: OutboxWriteAccess.() -> Int): Int {
        require(limit > 0) { "limit muss positiv sein" }
        return access.delete()
    }
}
