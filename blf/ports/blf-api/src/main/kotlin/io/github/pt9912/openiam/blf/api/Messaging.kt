package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Ergebnis von [MessagePublisher.verify]; eine abweisende Antwort ist nie `UNREACHABLE` (SPEC-429 Nr. 9 b)). */
enum class BrokerVerdict { VERIFIED, UNREACHABLE }

/** `DEVIATION` bewertet die Dauerhaftigkeit nach SPEC-429 Nr. 12 nicht (SPEC-429 Nr. 13 b)). */
enum class Durability { REQUIRED, DEVIATION }

/** Abonnement einer Verbraucherrolle: fester Name und die Ereignistypen (SPEC-429 Nr. 5). */
data class SubscriptionRequest(val name: String, val types: List<String>)

data class BrokerVerification(val subscriptions: List<SubscriptionRequest>, val durability: Durability)

/** Nachricht zum Broker; `messageId` ist die `eventId`, `type` der versionierte Ereignisname (SPEC-429 Nr. 1). */
class OutboundMessage(
    val messageId: UUID,
    val tenantId: TenantId,
    val type: String,
    val key: String,
    val headers: Map<String, String>,
    val body: ByteArray,
)

/** Nachricht vom Broker; `type`, Header `tenantId` und `messageId` und `body` byte-gleich (SPEC-429 Nr. 4). */
class InboundMessage(val type: String, val headers: Map<String, String>, val body: ByteArray)

/** Antwort der Verarbeitung: `ACKNOWLEDGE` quittiert beim Broker, `RETRY` stellt erneut zu (SPEC-429 Nr. 6). */
enum class IntakeResult { ACKNOWLEDGE, RETRY }

/**
 * Driven Port des Versands (SPEC-429 Nr. 1). Ein Prozess bindet höchstens einen Adapter. `publish` gelingt erst, wenn
 * der Broker die Speicherung bestätigt hat, sonst ist der Aufruf ein Fehler (SPEC-429 Nr. 2); `verify` liefert bei
 * verletzter Einstellung `MESSAGING_CONFIGURATION_INVALID` mit Ziel und Einstellung als [BlfException]
 * (SPEC-429 Nr. 9 a)).
 */
interface MessagePublisher {
    fun verify(request: BrokerVerification): BrokerVerdict

    fun publish(message: OutboundMessage)
}

/** Driving Port des Empfangs (SPEC-429 Nr. 1); Umsetzung `blf-engine`. */
fun interface MessageIntakePort {
    fun receive(subscription: String, message: InboundMessage): IntakeResult
}

/** Angemeldeter Anwendungsverbraucher nach SPEC-492 Nr. 1 und 8. Die Hülle enthält keine Urheber. */
interface LocalEventConsumer {
    val consumerId: String
    val types: Set<String>

    fun receive(message: InboundMessage): IntakeResult
}
