package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.TenantId
import java.util.UUID

/** Die Cursor liefern Rohwerte der aktuellen Zeile und gelten während des Callbacks. */
internal interface OutboxReadAccess {
    fun <T> unsentFromStart(tenantId: TenantId, limit: Int, consume: (OutboxPendingCursor) -> T): T

    fun <T> unsentAfter(
        tenantId: TenantId,
        after: OutboxPosition,
        limit: Int,
        consume: (OutboxPendingCursor) -> T,
    ): T

    fun <T> unhandled(tenantId: TenantId, limit: Int, consume: (OutboxPendingCursor) -> T): T

    fun <T> trace(tenantId: TenantId, eventId: UUID, consume: (OutboxTraceCursor) -> T): T
}

internal interface OutboxReadCursor {
    fun next(): Boolean
    val occurredAt: PostgresTimestamp?
    val causes: OutboxCauseValue
}

internal interface OutboxPendingCursor : OutboxReadCursor {
    val eventId: UUID
    val aggregateId: UUID
    val type: String
    val key: String
    val headers: OutboxHeaderValue
    val traceContext: String?
    val body: OutboxBodyValue
    val messageDigest: String
    val handledAt: PostgresTimestamp?
}

internal interface OutboxTraceCursor : OutboxReadCursor {
    val sentAt: PostgresTimestamp?
    val optionalMessageDigest: String?
}

internal data class OutboxCauseValue(val text: String, val isTextColumn: Boolean)

internal data class OutboxHeaderValue(val text: String, val textWithByteaBody: Boolean)

internal sealed interface OutboxBodyValue {
    class Bytes(val value: ByteArray) : OutboxBodyValue
    class Base64Url(val value: String) : OutboxBodyValue
}
