package io.github.pt9912.openiam.iam.api

import java.time.Instant
import java.util.UUID

/** Posten einer Sammelanfrage: genau `roleId` oder `offerId` mit `targetId` (SPEC-436 Nr. 2). */
data class BundleItem(
    val roleId: UUID?,
    val offerId: UUID?,
    val targetId: UUID?,
    val validFrom: Instant?,
    val validTo: Instant?,
)

/** Sammelanfrage für eine Identität (SPEC-436 Nr. 1); jeder Posten ist eine Anfrage der Art `ASSIGN`. */
data class AccessBundle(val identityId: UUID, val justification: String, val items: List<BundleItem>)

/**
 * Fehler eines Postens in der Reihenfolge der Prüfung, jeder Code einmal (SPEC-436 Nr. 3). Die Codes stehen als Text:
 * `ErrorCode` führt nicht jeden.
 */
data class BundleItemErrors(val index: Int, val errors: List<String>)

/** Ergebnis der Vorschau (SPEC-436 Nr. 4): [admissible] ist wahr, wenn kein Posten einen Fehler trägt. */
data class BundlePreview(val admissible: Boolean, val items: List<BundleItemErrors>)

/** Die Anfrage, die ein Posten ergab (SPEC-436 Nr. 5). */
data class BundleRequestRef(val index: Int, val requestId: UUID)

/** Ergebnis des Einreichens (SPEC-436 Nr. 5). */
data class BundleSubmission(val bundleId: UUID, val requests: List<BundleRequestRef>)

/** Eine Anfrage, die das gemeinsame Zurückziehen nicht änderte, mit ihrem Zustand (SPEC-436 Nr. 7). */
data class BundleRequestState(val requestId: UUID, val state: AccessRequestState)

/**
 * Ergebnis des gemeinsamen Zurückziehens (SPEC-436 Nr. 7): [withdrawn] nennt die zurückgezogenen Anfragen,
 * [unchanged] die übrigen mit ihrem Zustand.
 *
 * Grenze: Die Spezifikation nennt `withdrawn[]` und `unchanged[]`, nicht ihre Elemente; [withdrawn] trägt
 * die `requestId`.
 */
data class BundleWithdrawal(val withdrawn: List<UUID>, val unchanged: List<BundleRequestState>)
