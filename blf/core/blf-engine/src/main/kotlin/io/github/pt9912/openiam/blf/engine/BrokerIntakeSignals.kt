package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.model.JsonReader

/** Kontrollierte Abweisungs- und Zustellsignale (SPEC-421 und SPEC-492 Nr. 8 e)). */
internal class BrokerIntakeSignals(private val observer: ObservabilityPort, private val clock: Clock) {
    fun rejected(type: String, reason: IntakeRejection) {
        val attributes = mapOf("event_type" to type, "code" to reason.code)
        observer.count("blf.events.rejected", 1, attributes)
        observer.log(LogEntry(LogLevel.WARN, clock.now(), "Brokerzustellung abgewiesen", attributes))
    }

    fun deliveryFailed(consumer: String, event: VerifiedBrokerEvent) {
        val attributes = mapOf("consumer" to consumer, "event_type" to event.type)
        observer.count("blf.events.delivery.failed", 1, attributes)
        val fields = attributes + mapOf("event_id" to event.eventId.toString(), "tenant_id" to event.tenantId.value)
        val correlation = correlationId(event)
        val logged = if (correlation == null) fields else fields + ("correlation_id" to correlation)
        observer.log(LogEntry(LogLevel.WARN, clock.now(), "Brokerverbraucher hat nicht bestätigt", logged))
    }

    private fun correlationId(event: VerifiedBrokerEvent): String? {
        val content = runCatching { JsonReader.read(event.body.decodeToString()) as? Map<*, *> }.getOrNull()
        return (content?.get("correlationId") as? String)?.takeIf(CORRELATION_ID::matches)
    }

    private companion object {
        val CORRELATION_ID = Regex("[A-Za-z0-9._:-]{1,128}")
    }
}
