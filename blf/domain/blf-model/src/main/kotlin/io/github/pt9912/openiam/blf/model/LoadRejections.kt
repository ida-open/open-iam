package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import java.util.Collections
import java.util.IdentityHashMap

/**
 * Abweisungen, die ein Ladevertrag im laufenden Vorgang geworfen hat (SPEC-041 i)). Eine Fangstelle öffnet den
 * Vorgang mit [within]; ein Aufruf eines Ladevertrags in [rules] bzw. [model] vermerkt dort die Abweisung seiner Art.
 * Allein eine vermerkte Abweisung ist an der Fangstelle eine Abweisung beim Laden ([noted]); dieselben Typen aus einem
 * anderen Vertrag sind ihr eine Ausnahme ohne Stand.
 *
 * Grenze: Der Vorgang gilt im Faden des Aufrufs von [within]. Außerhalb davon vermerkt kein Aufruf etwas. Gibt ein
 * anderer Vertrag die vermerkte Abweisung eines Ladevertrags weiter, den er selbst aufruft, bleibt sie vermerkt.
 * Kopplung: Die Bindung an den Faden setzt `ARCH-NEG-40` (SPEC-082) voraus; die Regel in `.a-check.yml` weist eine
 * Hauptquelle unter `blf/` außerhalb der Zonen ohne Befund ab, die eines ihrer Muster für Coroutine, Thread oder
 * Executor nennt. Eine Abgabe über ein anderes Konstrukt und eine Prüfung beim Laden auf einem anderen Thread in
 * einer Zone ohne Befund sieht sie nicht.
 */
object LoadRejections {
    private val noted = ThreadLocal<MutableSet<BlfException>?>()

    /** Führt [block] als Vorgang aus; ein schon offener Vorgang des Fadens schließt [block] ein. */
    fun <T> within(block: () -> T): T {
        if (noted.get() != null) return block()
        noted.set(Collections.newSetFromMap(IdentityHashMap()))
        try {
            return block()
        } finally {
            noted.remove()
        }
    }

    /** Aufruf eines Ladevertrags für Regelpakete; seine [RejectedRulePackageLoad] wird vermerkt. */
    fun <T> rules(load: () -> T): T = try {
        load()
    } catch (failure: RejectedRulePackageLoad) {
        throw note(failure)
    }

    /** Aufruf eines Ladevertrags für das Berechtigungsmodell; seine [RejectedModelLoad] wird vermerkt. */
    fun <T> model(load: () -> T): T = try {
        load()
    } catch (failure: RejectedModelLoad) {
        throw note(failure)
    }

    /** Wahr, wenn ein Ladevertrag im offenen Vorgang genau diese Abweisung geworfen hat. */
    fun noted(failure: BlfException): Boolean = noted.get()?.contains(failure) == true

    private fun <E : BlfException> note(failure: E): E = failure.also { noted.get()?.add(it) }
}

/** [failure] ohne Stand, mit Code und Nachricht. */
fun withoutStand(failure: BlfException): BlfException =
    BlfException(failure.code, failure.message ?: failure.code.name)
