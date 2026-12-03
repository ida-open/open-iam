package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.RejectedRevocation

/**
 * Fehler der Entzüge eines `apply`. Eine dauerhafte Abweisung durch das Ziel und ein unbekannter Ausgang werden
 * gesammelt; jeder andere Fehler bricht ab. Zu jeder Abweisung führt sie die Entzüge, die der Aufruf deckte, in der
 * Reihenfolge der Aufrufe (SPEC-450 Nr. 2 h)).
 */
internal class Collected {
    private val items = mutableListOf<Failed>()
    private val rejections = mutableListOf<Pair<Difference, String?>>()

    /** Führt [write] aus, der die Entzüge [revoked] deckt. */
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
        if (!rejected && error.errorClass !in TEMPORARY) throw failure
        if (rejected) revoked.forEach { rejections += it to error.reasonCode }
        items += failure
    }

    /** Der erste Fehler, der nicht dauerhaft war (der Auftrag wiederholt), sonst die erste Abweisung. */
    fun outcome(): Failed? = items.firstOrNull { it.failure.errorClass != ErrorClass.PERMANENT } ?: items.firstOrNull()

    /**
     * Wie [outcome], mit [read], dem Fehler des Lesens vor den Entzügen als letztem Eintrag: Er hält einen Auftrag
     * offen.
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
