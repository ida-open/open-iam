package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import java.time.Duration
import java.time.Instant
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Grenzen der Auftragsbearbeitung mit den Werten der Spezifikation; die Tests nennen dieselben Werte. Das Schreibbudget
 * folgt den Zeitgrenzen der Bindung (`ProvisioningTargetBinding.timeouts`).
 */
object ProvisioningLimits {
    /** `ORDER_LEASE_DURATION` (SPEC-164). */
    val LEASE: Duration = Duration.ofSeconds(300)

    /** `PROVISIONING_MAX_ATTEMPTS` (SPEC-165). */
    const val MAX_ATTEMPTS = 8

    /** `PROVISIONING_MAX_READ_RETRIES` (SPEC-210). */
    const val MAX_READ_RETRIES = 8

    /**
     * `PROVISIONING_BACKOFF` (SPEC-166): 2 s, Faktor 2, Jitter ±20 % aus [random], höchstens 300 s auch nach dem
     * Jitter. Bei fester Quelle ist die Funktion rein.
     */
    fun backoff(retry: Int, random: Random): Duration {
        val seconds = 2L shl (retry - 1).coerceIn(0, 20)
        val base = seconds.coerceAtMost(HIGHEST_WAIT.seconds) * MILLIS_PER_SECOND
        val jittered = base * (1.0 + random.nextDouble(-JITTER, JITTER))
        return minOf(Duration.ofMillis(jittered.roundToLong()), HIGHEST_WAIT)
    }

    /**
     * Wartezeit vor der nächsten Wiederholung (SPEC-166): `min(max(jitter(Backoff), r), Höchstwartezeit)` mit dem
     * `Retry-After` `r` des Ziels. Ein `r` über der Höchstwartezeit ergibt genau sie; auf `r` liegt kein Jitter.
     */
    fun wait(retry: Int, retryAfter: Duration?, random: Random): Duration {
        val backoff = backoff(retry, random)
        return minOf(if (retryAfter == null) backoff else maxOf(backoff, retryAfter), HIGHEST_WAIT)
    }

    private const val JITTER = 0.2
    private const val MILLIS_PER_SECOND = 1000.0

    private val HIGHEST_WAIT: Duration = Duration.ofSeconds(300)
}

/**
 * Übergänge eines Auftrags nach SPEC-119 Nr. 3 als reine Funktionen; jeder erhöht `version`. Was gespeichert wird,
 * schreibt der Aufrufer per Compare-and-Set auf `leaseVersion` und `version` der Eingabe.
 */
object OrderStateMachine {
    const val SUPERSEDED = "SUPERSEDED"
    const val RETRIES_EXHAUSTED = "RETRIES_EXHAUSTED"
    const val VERIFICATION_MISMATCH = "VERIFICATION_MISMATCH"
    const val MATCH_AMBIGUOUS = "MATCH_AMBIGUOUS"
    const val SCOPE_VIOLATION = "SCOPE_VIOLATION"
    const val PRIVILEGE_EXCEEDED = "PRIVILEGE_EXCEEDED"
    const val MAPPING_VIOLATION = "MAPPING_VIOLATION"
    const val MATCH_VALUE_UNDETERMINED = "MATCH_VALUE_UNDETERMINED"
    const val TARGET_DEFINITION_MISSING = "TARGET_DEFINITION_MISSING"
    const val CONNECTOR_PERMANENT_FAILURE = "CONNECTOR_PERMANENT_FAILURE"

    /**
     * Fällig ist ein Auftrag in `PENDING`, `RETRYABLE`, `RECONCILING` oder `IN_PROGRESS` mit `nextRunAt` ≤ `now`
     * (SPEC-451 Nr. 5).
     */
    fun isDue(order: ProvisioningOrder, now: Instant): Boolean =
        order.state in DUE_STATES && !order.nextRunAt.isAfter(now)

    val DUE_STATES = listOf(OrderState.PENDING, OrderState.RETRYABLE, OrderState.RECONCILING, OrderState.IN_PROGRESS)

    /**
     * Übernahme durch einen Worker: `leaseVersion` steigt, die Lease gilt bis `now + LEASE`. Ein Auftrag mit
     * unbekanntem Ausgang und eine abgelaufene Lease in `IN_PROGRESS` lesen zuerst (`RECONCILING`); eine abgelaufene
     * Lease ohne gesendeten Aufruf zählt als lesende Wiederholung (SPEC-119 Nr. 3 a)).
     */
    fun claim(order: ProvisioningOrder, now: Instant): ProvisioningOrder = claim(order, now, emptyList())

    /** Eine Sperre ab Beginn und vor Ende der Lease unterbricht auch den letzten Versuch (SPEC-301 Nr. 6 a)). */
    internal fun claim(order: ProvisioningOrder, now: Instant, locks: List<TenantLock>): ProvisioningOrder {
        require(isDue(order, now)) { "Auftrag ist nicht fällig" }
        val inProgress = order.state == OrderState.IN_PROGRESS
        val interrupted = wasInterrupted(order.leaseUntil, locks)
        val sent = inProgress && order.outcomeUnknown
        val retryLast = sent && interrupted && order.attempts >= ProvisioningLimits.MAX_ATTEMPTS
        val counts = !interrupted && !sent && hadLease(order)
        val readRetries = if (counts) order.readRetries + 1 else order.readRetries
        if (readRetries > ProvisioningLimits.MAX_READ_RETRIES) {
            return quarantine(order, RETRIES_EXHAUSTED, null).copy(readRetries = readRetries)
        }
        val state = when {
            inProgress || order.outcomeUnknown || order.state == OrderState.RECONCILING -> OrderState.RECONCILING
            else -> OrderState.IN_PROGRESS
        }
        val leaseUntil = now.plus(ProvisioningLimits.LEASE)
        return order.copy(
            state = state,
            readRetries = readRetries,
            retryAfterSuspension = order.retryAfterSuspension || retryLast,
            leaseVersion = order.leaseVersion + 1,
            leaseUntil = leaseUntil,
            nextRunAt = leaseUntil,
            version = order.version + 1,
        )
    }

    private fun wasInterrupted(until: Instant?, locks: List<TenantLock>): Boolean =
        until != null && locks.any { it.from >= until.minus(ProvisioningLimits.LEASE) && it.from < until }

    private fun hadLease(order: ProvisioningOrder): Boolean =
        order.state == OrderState.IN_PROGRESS || order.state == OrderState.RECONCILING && order.leaseUntil != null

    /** Überholt (SPEC-225 Nr. 3 b)): ohne weitere Zielwirkung nach `DISCARDED`. */
    fun discard(order: ProvisioningOrder): ProvisioningOrder =
        order.copy(
            state = OrderState.DISCARDED,
            retryAfterSuspension = false,
            lastReasonCode = SUPERSEDED,
            leaseUntil = null,
            version = order.version + 1,
        )

    /** Der gelesene Istzustand entspricht der Vorgabe. */
    fun verified(order: ProvisioningOrder, verification: Verification): ProvisioningOrder = order.copy(
        state = OrderState.VERIFIED,
        retryAfterSuspension = false,
        outcomeUnknown = false,
        externalId = verification.externalId ?: order.externalId,
        verification = verification,
        visibleUntil = null,
        leaseUntil = null,
        version = order.version + 1,
    )

    /**
     * Fehler beim Lesen vor dem ersten schreibenden Aufruf dieses Versuchs, beim Klären eines Ausgangs oder nach
     * `ACCEPTED`.
     */
    fun readFailed(
        order: ProvisioningOrder,
        failure: ConnectorFailure,
        now: Instant,
        random: Random,
    ): ProvisioningOrder =
        when (failure.errorClass) {
            ErrorClass.PERMANENT -> quarantine(order, failure.reasonCode, CONNECTOR_PERMANENT_FAILURE)
            ErrorClass.AMBIGUOUS -> quarantine(order, MATCH_AMBIGUOUS, null)
            ErrorClass.RETRYABLE, ErrorClass.OUTCOME_UNKNOWN ->
                retryRead(order, OrderState.RETRYABLE, now, random, failure.retryAfter)
        }

    /** Nach dem Rollback des Übergangs nach VERIFIED zählt der nächste Abgleich als lesende Wiederholung. */
    fun verifiedNotWritten(
        order: ProvisioningOrder, writeSent: Boolean, now: Instant, random: Random,
    ): ProvisioningOrder {
        val state = if (order.state == OrderState.RECONCILING || writeSent) {
            OrderState.RECONCILING
        } else {
            OrderState.RETRYABLE
        }
        return retryRead(order, state, now, random, null)
    }

    private fun retryRead(
        order: ProvisioningOrder,
        state: OrderState,
        now: Instant,
        random: Random,
        retryAfter: Duration?,
    ): ProvisioningOrder {
        val retries = order.readRetries + 1
        if (retries > ProvisioningLimits.MAX_READ_RETRIES) {
            return quarantine(order, RETRIES_EXHAUSTED, null).copy(readRetries = retries)
        }
        return order.copy(
            state = state,
            readRetries = retries,
            nextRunAt = now.plus(ProvisioningLimits.wait(retries, retryAfter, random)),
            leaseUntil = null,
            version = order.version + 1,
        )
    }

    /**
     * Vor dem ersten schreibenden Aufruf eines Versuchs: der Versuch zählt, der Ausgang ist bis zum Lesen unbekannt.
     */
    fun writeStarted(order: ProvisioningOrder): ProvisioningOrder = order.copy(
        state = OrderState.IN_PROGRESS,
        attempts = Math.incrementExact(order.attempts),
        retryAfterSuspension = false,
        outcomeUnknown = true,
        version = order.version + 1,
    )

    /**
     * Verlängert die Lease während der Bearbeitung bis `now + LEASE` (SPEC-119 Nr. 3); fällig wird der Auftrag erst
     * danach.
     */
    fun renewed(order: ProvisioningOrder, now: Instant): ProvisioningOrder {
        val leaseUntil = now.plus(ProvisioningLimits.LEASE)
        return order.copy(leaseUntil = leaseUntil, nextRunAt = leaseUntil, version = order.version + 1)
    }

    /**
     * `apply` endete mit einem Fehler; [writeSent] sagt, ob in diesem Versuch ein schreibender Aufruf gesendet wurde.
     */
    fun applyFailed(
        order: ProvisioningOrder,
        failure: ConnectorFailure,
        writeSent: Boolean,
        now: Instant,
        random: Random,
    ): ProvisioningOrder =
        when (failure.errorClass) {
            ErrorClass.PERMANENT -> quarantine(order, failure.reasonCode, CONNECTOR_PERMANENT_FAILURE)
            ErrorClass.AMBIGUOUS -> quarantine(order, MATCH_AMBIGUOUS, null)
            ErrorClass.RETRYABLE ->
                if (!writeSent) {
                    readFailed(order, failure, now, random)
                } else {
                    retryAfterWrite(
                        order,
                        OrderState.RETRYABLE,
                        outcomeUnknown = false,
                        failure.retryAfter,
                        now,
                        random,
                    )
                }
            ErrorClass.OUTCOME_UNKNOWN ->
                if (!writeSent) {
                    readFailed(order, failure.copy(errorClass = ErrorClass.RETRYABLE), now, random)
                } else {
                    retryAfterWrite(
                        order,
                        OrderState.RECONCILING,
                        outcomeUnknown = true,
                        failure.retryAfter,
                        now,
                        random,
                    )
                }
        }

    /**
     * Ein Ziel mit verzögerter Sichtbarkeit zeigt die Wirkung des gesendeten Aufrufs noch nicht, und das Fenster läuft
     * (SPEC-138 Nr. 5): `RECONCILING` nach `RECONCILING`, der Ausgang bleibt unbekannt, kein erneutes `apply`, kein
     * Versuch. Der nächste Lauf liest nach dem gejitterten Backoff, spätestens am Ende des Fensters.
     */
    fun visibilityWait(order: ProvisioningOrder, now: Instant, random: Random): ProvisioningOrder = order.copy(
        state = OrderState.RECONCILING,
        outcomeUnknown = true,
        nextRunAt = minOf(order.visibleUntil ?: now, now.plus(ProvisioningLimits.backoff(1, random))),
        leaseUntil = null,
        version = order.version + 1,
    )

    /**
     * Nach `ACCEPTED` weicht der gelesene Istzustand ab, oder er ist nicht lesbar ([readable] falsch). Läuft das
     * Sichtbarkeitsfenster noch, klärt die Abweichung den Ausgang nicht ([visibilityWait]). Ein nicht lesbarer
     * Istzustand ist eine lesende Wiederholung (SPEC-210), auch im Fenster: Er zählt gegen `MAX_READ_RETRIES`, wartet
     * das `Retry-After` des Ziels ab und endet danach mit `RETRIES_EXHAUSTED`.
     */
    fun mismatch(
        order: ProvisioningOrder,
        readable: Boolean,
        now: Instant,
        random: Random,
        retryAfter: Duration? = null,
    ): ProvisioningOrder = when {
        readable && order.visibleUntil?.isAfter(now) == true -> visibilityWait(order, now, random)
        order.attempts >= ProvisioningLimits.MAX_ATTEMPTS ->
            quarantine(order, if (readable) VERIFICATION_MISMATCH else RETRIES_EXHAUSTED, null)
        readable -> order.copy(
            state = OrderState.RECONCILING,
            outcomeUnknown = false,
            nextRunAt = now,
            leaseUntil = null,
            version = order.version + 1,
        )
        else -> unreadable(order, now, random, retryAfter)
    }

    private fun unreadable(
        order: ProvisioningOrder,
        now: Instant,
        random: Random,
        retryAfter: Duration?,
    ): ProvisioningOrder {
        val retries = order.readRetries + 1
        return if (retries > ProvisioningLimits.MAX_READ_RETRIES) {
            quarantine(order, RETRIES_EXHAUSTED, null).copy(readRetries = retries)
        } else {
            order.copy(
                state = OrderState.RECONCILING,
                readRetries = retries,
                outcomeUnknown = true,
                nextRunAt = now.plus(ProvisioningLimits.wait(order.attempts, retryAfter, random)),
                leaseUntil = null,
                version = order.version + 1,
            )
        }
    }

    /** `apply` endete mit `STOPPED`: Lease oder Überholung; der nächste Lauf liest zuerst. */
    fun stopped(order: ProvisioningOrder, now: Instant): ProvisioningOrder = order.copy(
        state = if (order.outcomeUnknown) OrderState.RECONCILING else OrderState.RETRYABLE,
        nextRunAt = now,
        leaseUntil = null,
        version = order.version + 1,
    )

    /** Dauerhafter Fehler ohne Wiederholung (SPEC-119 Nr. 3, Fehlercode nach SPEC-139). */
    fun quarantine(order: ProvisioningOrder, reasonCode: String?, errorCode: String?): ProvisioningOrder = order.copy(
        state = OrderState.QUARANTINED,
        retryAfterSuspension = false,
        lastReasonCode = reasonCode,
        lastErrorCode = errorCode,
        leaseUntil = null,
        version = order.version + 1,
    )

    private fun retryAfterWrite(
        order: ProvisioningOrder,
        state: OrderState,
        outcomeUnknown: Boolean,
        retryAfter: Duration?,
        now: Instant,
        random: Random,
    ): ProvisioningOrder =
        if (order.attempts >= ProvisioningLimits.MAX_ATTEMPTS) {
            quarantine(order, RETRIES_EXHAUSTED, null).copy(outcomeUnknown = outcomeUnknown)
        } else {
            order.copy(
                state = state,
                outcomeUnknown = outcomeUnknown,
                nextRunAt = now.plus(ProvisioningLimits.wait(order.attempts, retryAfter, random)),
                leaseUntil = null,
                version = order.version + 1,
            )
        }
}
