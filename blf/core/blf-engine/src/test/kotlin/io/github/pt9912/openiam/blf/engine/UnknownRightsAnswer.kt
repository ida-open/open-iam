package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows

/**
 * Was der Rechtevergleich neben einer unbekannten Abweisung meldet: nichts bzw. eine Regel der Vorschau und das Modell.
 */
internal val REPORTED_WITH_UNKNOWN: List<List<AuditEvaluation>> = listOf(
    emptyList(),
    listOf(
        AuditEvaluation("calc", "3", matchedRuleIds = listOf("compute")),
        AuditEvaluation("policy", "1", matchedRuleIds = emptyList()),
    ),
)

/** Der Aufrufer am Objektport sieht allein den Code ohne Stand und Ursache. */
internal fun assertUnavailableAtPort(label: String, call: () -> Any) {
    val failure = assertThrows<BlfException>(label) { call() }
    assertEquals(BlfException::class.java, failure.javaClass, label)
    assertEquals(
        listOf(ErrorCode.POLICY_UNAVAILABLE, "POLICY_UNAVAILABLE", null),
        listOf(failure.code, failure.message, failure.cause), label,
    )
}

/** Das Ereignis der Abweisung nennt die gemeldeten Auswertungen und ergänzt keine. */
internal fun assertReported(event: AuditEventDraft?, action: String, reported: List<AuditEvaluation>, label: String) {
    checkNotNull(event)
    assertEquals(
        listOf(action, "REJECTED", "POLICY_UNAVAILABLE", reported.takeIf { it.isNotEmpty() }),
        listOf(event.action, event.outcome, event.reasonCode, event.evaluations), label,
    )
}
