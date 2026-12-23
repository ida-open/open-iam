package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.RejectedRevocation

/**
 * Fehler der Entzüge eines `apply`. Eine dauerhafte Abweisung durch das Ziel, ein vorübergehender Fehler und ein
 * unbekannter Ausgang werden gesammelt; jeder andere Fehler bricht ab. Zu jeder Abweisung führt sie die Entzüge, die
 * der Aufruf deckte, in der Reihenfolge der Aufrufe (SPEC-450 Nr. 2 h)).
 */
internal class Collected {
    private val items = mutableListOf<Failed>()
    private val rejections = mutableListOf<Pair<Difference, String?>>()

    /**
     * Führt [write] aus, der die Entzüge [revoked] deckt. Ohne Verbindung oder Anmeldung endet der Aufruf mit einer
     * Ausnahme: mit dem früheren unbekannten oder vorübergehenden Ausgang ([open]), sonst mit diesem Fehler (SPEC-137
     * Nr. 11 c) (3) und d)).
     */
    fun attempt(revoked: List<Difference>, write: () -> Unit) {
        try {
            write()
        } catch (failure: Failed) {
            record(revoked, failure)
        }
    }

    private fun record(revoked: List<Difference>, failure: Failed) {
        val error = failure.failure
        val rejected = error.errorClass == ErrorClass.PERMANENT && error.reasonCode !in NOT_REJECTIONS
        if (!rejected && error.errorClass !in TEMPORARY) throw open() ?: failure
        if (rejected) revoked.forEach { rejections += it to error.reasonCode }
        items += failure
    }

    /**
     * Der erste Fehler mit unbekanntem Ausgang, sonst der erste vorübergehende, sonst die erste Abweisung (SPEC-137 Nr.
     * 11 c) (3)); sein `retryAfter` ist das dieser Antwort.
     */
    fun outcome(): Failed? = open() ?: items.firstOrNull()

    /** Der erste unbekannte Ausgang; nach `STOP` nennt ihn das Ergebnis `STOPPED` (SPEC-450 Nr. 6 b)). */
    fun unknown(): ConnectorFailure? = first(ErrorClass.OUTCOME_UNKNOWN)?.failure

    /** Der Fehler, der den Auftrag offen hält: der erste unbekannte Ausgang, sonst der erste vorübergehende. */
    private fun open(): Failed? = first(ErrorClass.OUTCOME_UNKNOWN) ?: first(ErrorClass.RETRYABLE)

    private fun first(errorClass: ErrorClass): Failed? = items.firstOrNull { it.failure.errorClass == errorClass }

    /**
     * Wie [outcome], mit [read], dem Fehler des Lesens der Zuordnungen nach dem Deaktivieren, als letztem Eintrag:
     * vorübergehend geht er einer Abweisung vor, dauerhaft zählt er wie eine.
     */
    fun outcome(read: Failed): Failed {
        items += read
        return checkNotNull(outcome())
    }

    /**
     * Die abgewiesenen Entzüge, angegeben auch leer; `null`, wenn der `reasonCode` einer Abweisung fehlt oder ein
     * `REVOKE` seine Zuordnung nicht nennt (SPEC-450 Nr. 2 h)).
     */
    fun rejected(): List<RejectedRevocation>? {
        val named = rejections.map { (difference, code) ->
            code?.takeUnless { difference.kind == DifferenceKind.REVOKE && difference.grant == null }
                ?.let { RejectedRevocation(difference.kind, difference.name, it, difference.grant) }
        }
        return named.takeIf { null !in it }?.filterNotNull()
    }

    private companion object {
        /** Dauerhafte Fehler, die keine Abweisung eines Entzugs durch das Ziel sind (SPEC-137 Nr. 11 d)). */
        val NOT_REJECTIONS = setOf("CREDENTIALS_INVALID", "TRANSPORT_NOT_SECURED")

        /**
         * Fehlerklassen eines schreibenden Aufrufs, nach denen die übrigen Entzüge dennoch gesendet werden (SPEC-137
         * Nr. 11 c) (2)).
         */
        val TEMPORARY = setOf(ErrorClass.OUTCOME_UNKNOWN, ErrorClass.RETRYABLE)
    }
}
