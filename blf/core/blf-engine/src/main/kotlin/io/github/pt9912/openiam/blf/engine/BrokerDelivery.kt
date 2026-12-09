package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.TenantId
import java.util.UUID

/** Ausgewählte Transportfelder mit unveränderter Textform für den Prüfwert. */
internal class BrokerDelivery private constructor(
    val type: String,
    val tenantId: TenantId,
    val eventId: UUID,
    private val selectedHeaders: Map<String, String>,
    val body: ByteArray,
) {
    fun digest(): String = OutboxMessageDigest.hex(type, tenantId.value, selectedHeaders.getValue("messageId"), body)

    fun hull(): InboundMessage = InboundMessage(type, selectedHeaders.toMap(), body.copyOf())

    companion object {
        private val permittedHeaders = setOf("tenantId", "messageId", "traceparent", "tracestate")

        fun read(message: InboundMessage): BrokerDelivery {
            val headers = message.headers.filterKeys { it in permittedHeaders }
            val tenant = headers["tenantId"]
            if (tenant.isNullOrEmpty()) reject(IntakeRejection.TENANT_CONTEXT_MISSING)
            if (!TenantId.isValid(tenant)) reject(IntakeRejection.UNREADABLE)
            val messageId = headers["messageId"] ?: reject(IntakeRejection.UNREADABLE)
            val eventId = try {
                UUID.fromString(messageId)
            } catch (failure: IllegalArgumentException) {
                reject(IntakeRejection.UNREADABLE)
            }
            if (!eventId.toString().equals(messageId, ignoreCase = true)) reject(IntakeRejection.UNREADABLE)
            return BrokerDelivery(message.type, TenantId(tenant), eventId, headers, message.body.copyOf())
        }
    }
}

internal enum class IntakeRejection(val code: String) {
    TENANT_CONTEXT_MISSING("TENANT_CONTEXT_MISSING"),
    UNREADABLE("unreadable"),
    CAUSES_MISSING("CAUSES_MISSING"),
    EVENT_MESSAGE_MISMATCH("EVENT_MESSAGE_MISMATCH"),
}

internal class RejectedDelivery(val reason: IntakeRejection) : RuntimeException()

internal fun reject(reason: IntakeRejection): Nothing = throw RejectedDelivery(reason)
