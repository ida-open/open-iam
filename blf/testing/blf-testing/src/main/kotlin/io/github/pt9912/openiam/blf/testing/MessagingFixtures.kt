package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.OutboundMessage
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Ersatz von `MessageIntakePort` mit vorgegebenen Antworten und Aufrufjournal: Je Nachricht (Header `messageId`) und
 * auf Wunsch je Abonnement bestimmt eine Antwortfolge, was die Zustellung mit der laufenden Nummer (ab 1; je Abonnement
 * die Nummer unter seinen Zustellungen) liefert; sie darf werfen (Abbruch). Ohne Folge lautet die Antwort
 * `ACKNOWLEDGE`. Nach [forwardTo] reicht er jede Zustellung an die Umsetzung weiter und führt deren Antwort im Journal.
 */
class RecordingIntake : MessageIntakePort {
    /**
     * Eine Zustellung an die Verarbeitung: das Abonnement und die Nachricht, wie der Adapter sie lieferte; [answer] ist
     * die Antwort der Umsetzung nach [forwardTo], sonst und bei einer Ausnahme der Umsetzung `null`.
     */
    class Delivery(val subscription: String, val message: InboundMessage, val answer: IntakeResult? = null)

    private val answers = ConcurrentHashMap<String, (Int) -> IntakeResult>()
    private val subscriptionAnswers = ConcurrentHashMap<Pair<String, String>, (Int) -> IntakeResult>()
    private val journal = ConcurrentHashMap<String, CopyOnWriteArrayList<Delivery>>()

    @Volatile
    private var target: MessageIntakePort? = null

    fun respond(messageId: UUID, answer: (deliveryNumber: Int) -> IntakeResult) {
        answers[messageId.toString()] = answer
    }

    fun respond(messageId: UUID, subscription: String, answer: (deliveryNumber: Int) -> IntakeResult) {
        subscriptionAnswers[messageId.toString() to subscription] = answer
    }

    /** Reicht ab jetzt jede Zustellung an [port] weiter; dessen Antwort geht an den Adapter. */
    fun forwardTo(port: MessageIntakePort) {
        target = port
    }

    fun deliveries(messageId: UUID): List<Delivery> = journal[messageId.toString()]?.toList().orEmpty()

    override fun receive(subscription: String, message: InboundMessage): IntakeResult {
        val id = message.headers[MessagingContract.MESSAGE_ID_HEADER].orEmpty()
        val list = journal.computeIfAbsent(id) { CopyOnWriteArrayList() }
        target?.let { port ->
            val answer = try {
                port.receive(subscription, message)
            } catch (failure: RuntimeException) {
                list.add(Delivery(subscription, message))
                throw failure
            }
            list.add(Delivery(subscription, message, answer))
            return answer
        }
        val (number, own) = synchronized(list) {
            list.add(Delivery(subscription, message))
            list.size to list.count { it.subscription == subscription }
        }
        subscriptionAnswers[id to subscription]?.let { return it(own) }
        return answers[id]?.invoke(number) ?: IntakeResult.ACKNOWLEDGE
    }
}

/**
 * Mittel des Aufrufers für `MSG-CT-15` (SPEC-429 Nr. 11 f) und i)): die Umsetzung von `MessageIntakePort` aus
 * `blf-engine` und eine Verarbeitung, die unter einer `eventId` ansteht. Fehlt es am [MessagingSubject], ist der Fall
 * nicht ausführbar und steht im Bericht als `ERROR`.
 */
interface PendingIntake {
    /** Die Umsetzung aus `blf-engine`; der Ersatz [RecordingIntake] reicht ihr im Fall jede Zustellung weiter. */
    val intake: MessageIntakePort

    /** Die Typen, die die Rolle der anstehenden Verarbeitung verarbeitet; mindestens zwei. */
    val types: List<String>

    /**
     * Prüft den Broker über die Umsetzung mit [publisher] und [durability] und gibt ihren Empfang frei
     * (SPEC-429 Nr. 9).
     */
    fun ready(publisher: MessagePublisher, durability: Durability)

    /** Lässt eine Verarbeitung unter einer neuen `eventId` anstehen; liefert die Nachricht, wie sie versandt wird. */
    fun pending(): OutboundMessage

    /** Zahl der festgeschriebenen Wirkungen der Verarbeitung unter [eventId]. */
    fun effects(eventId: UUID): Int

    /** Zahl der Abweisungen mit [code] im Zähler `blf.events.rejected` (SPEC-421). */
    fun rejections(code: String): Int
}

/** Eine Bedingung der Dauerhaftigkeit, die der Adapter an einer Einstellung eines Ziels prüft (SPEC-429 Nr. 11 a)). */
data class TargetViolation(val target: String, val setting: String)

/** Eine bestätigte Nachricht, wie der Broker sie führt: Schlüssel und Kopien (SPEC-429 Nr. 2 und Nr. 3). */
class StoredMessage(val type: String, val key: String, val headers: Map<String, String>, val copies: Int)

/**
 * Mittel des Aufrufers hinter dem Messaging-Adapter (SPEC-429 Nr. 11 e)): ein Broker mit [NODES] Knoten, ein Ziel, das
 * Nr. 12 erfüllt, je geprüfter Einstellung ein verletzendes Ziel und eine Identität, deren Leserecht entfällt.
 */
interface BrokerFixture {
    /** Je geprüfter Einstellung ein verletzendes Ziel; für eine Bedingung ohne Einstellung gibt es keines. */
    val violations: List<TargetViolation>

    /** Stellt das Ziel der Verletzung auf den verletzenden Wert, die anderen Ziele auf den vertragskonformen. */
    fun violate(violation: TargetViolation)

    /** Stellt alle Ziele auf den vertragskonformen Wert. */
    fun restoreTargets()

    fun setReachable(reachable: Boolean)

    fun setStorageFull(full: Boolean)

    /** Hält einen Knoten an oder startet ihn; seine Kopien bleiben auf dem Datenträger. */
    fun setNodeRunning(index: Int, running: Boolean)

    /** Entfernt einen Knoten samt Datenträger dauerhaft. */
    fun removeNode(index: Int)

    /** Hält alle Verbraucher des Adapters an oder startet sie (Nr. 11: Ausfall aller Consumer). */
    fun setConsumersRunning(running: Boolean)

    /** Nimmt der Identität des Adapters das Leserecht auf die Ziele oder gibt es zurück. */
    fun setReadRight(granted: Boolean)

    /** Die Nachricht unter [messageId], wie der Broker sie führt, sonst `null`. */
    fun stored(messageId: UUID): StoredMessage?

    /** Der Zustand von Zielen und Abonnements beim Broker; zwei gleiche Texte heißen: nichts angelegt oder geändert. */
    fun state(): String

    /** Der Knoten, der die Nachrichten eines Ziels führt. */
    val leaderNode: Int

    companion object {
        const val NODES = 3
    }
}

/** Eine Ausnahme aus der Steuerung des Brokers ist ein Fehler des Aufbaus (SPEC-087). */
internal class BrokerControls(private val broker: BrokerFixture) : BrokerFixture {
    override val violations get() = fixtureCall { broker.violations }
    override val leaderNode get() = fixtureCall { broker.leaderNode }
    override fun violate(violation: TargetViolation) = fixtureCall { broker.violate(violation) }
    override fun restoreTargets() = fixtureCall { broker.restoreTargets() }
    override fun setReachable(reachable: Boolean) = fixtureCall { broker.setReachable(reachable) }
    override fun setStorageFull(full: Boolean) = fixtureCall { broker.setStorageFull(full) }
    override fun setNodeRunning(index: Int, running: Boolean) = fixtureCall { broker.setNodeRunning(index, running) }
    override fun removeNode(index: Int) = fixtureCall { broker.removeNode(index) }
    override fun setConsumersRunning(running: Boolean) = fixtureCall { broker.setConsumersRunning(running) }
    override fun setReadRight(granted: Boolean) = fixtureCall { broker.setReadRight(granted) }
    override fun stored(messageId: UUID) = fixtureCall { broker.stored(messageId) }
    override fun state() = fixtureCall { broker.state() }
}

/**
 * Aufbau der Fälle von `MessagePublisher`: der Adapter, dessen Empfang die Verarbeitung des übergebenen Ersatzes ruft,
 * und der Broker dahinter. [satisfiesDurability] ist falsch, wenn der Broker Nr. 12 nicht erfüllen kann; dann scheitert
 * `verify` mit `REQUIRED` stets (SPEC-429 Nr. 14 b)). Der Aufrufer stellt den Adapter mit einem Backoff nach `RETRY`
 * von höchstens 100 ms ein (SPEC-429 Nr. 11 h)). [pendingIntake] ist das Mittel von `MSG-CT-15` (`null`: fehlt).
 * [onClose] beendet Adapter und Broker nach dem Fall.
 */
class MessagingSubject(
    val publisher: MessagePublisher,
    val broker: BrokerFixture,
    val satisfiesDurability: Boolean = true,
    val timing: ContractTiming = ContractTiming(),
    private val onClose: () -> Unit = {},
    val pendingIntake: PendingIntake? = null,
) : AutoCloseable {
    override fun close() = onClose()
}
