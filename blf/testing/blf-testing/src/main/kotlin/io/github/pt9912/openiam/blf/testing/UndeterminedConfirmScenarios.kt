package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.UndeterminedValueScenarios.all
import io.github.pt9912.openiam.blf.testing.UndeterminedValueScenarios.seed
import io.github.pt9912.openiam.blf.testing.UndeterminedValueScenarios.slot
import io.github.pt9912.openiam.blf.testing.UndeterminedValueScenarios.stand
import java.util.UUID

/** Szenarien der Bestätigung (`confirm`) von `UndeterminedValuePort` (SPEC-403 Nr. 4); Kennungen `UVP-SC-07` ff. */
internal object UndeterminedConfirmScenarios {
    private const val MAX_COMMAND_ID = 128
    private val low = UUID(0L, 1L)
    private val mid = UUID(0L, 2L)
    private val cause = Actor("contract-issuer", "cause")

    private fun place(number: Long) = slot(UUID(0L, number))

    private fun UndeterminedValueSubject.digestOf(place: UndeterminedSlot, tenantId: TenantId = A) =
        port.preview(all(tenantId, listOf(place)), place.objectId, place.attributeId).previewDigest

    /** Der Vermerk besteht, der Wert ist nicht gesetzt und keine Bestätigung ist erfasst (außer [known] früheren). */
    private fun UndeterminedValueSubject.intact(what: String, place: UndeterminedSlot, known: Int = 0) {
        oracle(
            fixture.hasMark(A, place) &&
                fixture.valueOf(A, place) == null &&
                fixture.confirmations(A).size == known,
        ) {
            "$what lässt den Vermerk nicht, schreibt den Wert oder erfasst eine Bestätigung"
        }
    }

    /** Fehlt `previewDigest` oder `commandId`, ist es `SCHEMA_VALIDATION_FAILED`, vor allen Prüfungen. */
    fun requiresDigestAndCommandId(subject: UndeterminedValueSubject) = with(subject) {
        val first = place(1)
        val second = place(2)
        fixture.seed(A, seed(1, first))
        fixture.seed(A, seed(2, second))
        val nobody = fixture.principal(A, "nobody", emptySet(), emptySet(), emptySet())
        val missing = UUID(0L, 9L)
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "confirm ohne previewDigest, ohne Rechte, ohne Vermerk") {
            port.confirm(nobody, missing, "a", "", "cmd-1")
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "confirm ohne commandId, ohne Rechte, ohne Vermerk") {
            port.confirm(nobody, missing, "a", "digest", "")
        }
        val unmarked = all(A, listOf(slot(missing)))
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "confirm ohne previewDigest mit Rechten, ohne Vermerk") {
            port.confirm(unmarked, missing, "a", "", "cmd-1")
        }
        val context = all(A, listOf(first, second))
        val digest = digestOf(first)
        for (commandId in listOf("", "a b", "ä", "a".repeat(MAX_COMMAND_ID + 1), "a/b", "a;b")) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "confirm mit commandId '${commandId.take(8)}…'") {
                port.confirm(context, low, "a", digest, commandId)
            }
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "confirm ohne previewDigest mit Rechten und Vermerk") {
            port.confirm(context, low, "a", "", "cmd-2")
        }
        intact("eine abgewiesene Bestätigung", first)
        port.confirm(context, low, "a", digest, "a".repeat(MAX_COMMAND_ID))
        port.confirm(context, mid, "a", digestOf(second), "Az09_.:-")
        oracle(!fixture.hasMark(A, first) && !fixture.hasMark(A, second)) {
            "eine commandId mit 128 Zeichen oder aus allen erlaubten Zeichenarten wird abgewiesen"
        }
    }

    /** Eine Bestätigung schreibt den Wert, entfernt den Vermerk und erfasst ein Ereignis; eine Wiederholung nicht. */
    fun confirmsAndRepeats(subject: UndeterminedValueSubject) = with(subject) {
        val first = place(1)
        val second = place(2)
        fixture.seed(A, seed(1, first))
        fixture.seed(A, seed(2, second))
        val context = all(A, listOf(first, second))
        val reader = fixture.principal(A, "preview-reader", setOf(first), emptySet(), setOf(first))
        val digest = port.preview(reader, low, "a").previewDigest
        val confirmer = fixture.principal(A, context.principalId, emptySet(), setOf(first), setOf(first))
        expectCode(ErrorCode.ACCESS_DENIED, "preview für den Principal mit Bestätigungsaktion") {
            port.preview(confirmer, low, "a")
        }
        val inaccessible = port.list(confirmer, null, null)
        oracle(inaccessible.items.isEmpty() && inaccessible.nextCursor == null) {
            "list zeigt dem bestätigenden Principal einen Eintrag ohne calculated.value.read"
        }
        port.confirm(confirmer, low, "a", digest, "cmd-1")
        oracle(!fixture.hasMark(A, first) && fixture.valueOf(A, first) == TypedValue.Text("v1")) {
            "confirm schreibt den Wert nicht oder entfernt den Vermerk nicht"
        }
        oracle(fixture.confirmations(A) == listOf(ConfirmationRecord(first, stand))) {
            "confirm erfasst ${fixture.confirmations(A)} statt einer Bestätigung mit Attribut und Regelstand"
        }
        oracle(port.list(context, null, null).items.map { it.objectId } == listOf(mid)) {
            "list nennt den bestätigten Eintrag oder lässt den anderen aus"
        }
        expectCode(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID, "preview nach der Bestätigung") {
            port.preview(context, low, "a")
        }
        port.confirm(confirmer, low, "a", digest, "cmd-1")
        oracle(fixture.confirmations(A).size == 1 && fixture.valueOf(A, first) == TypedValue.Text("v1")) {
            "die Wiederholung derselben commandId wirkt ein zweites Mal"
        }
        conflicts(subject, digest, digestOf(second))
        independent(subject, second)
    }

    /** Dieselbe `commandId` mit anderem Inhalt ist `COMMAND_ID_CONFLICT`, auch wenn allein ein Feld abweicht. */
    private fun conflicts(subject: UndeterminedValueSubject, digest: String, otherDigest: String) = with(subject) {
        val second = place(2)
        val attribute = slot(low, "b")
        fixture.seed(A, seed(4, attribute))
        val context = all(A, listOf(place(1), second, attribute))
        val differing = mapOf(
            "objectId und Digest" to Triple(mid, "a", otherDigest),
            "allein die objectId" to Triple(mid, "a", digest),
            "allein die attributeId" to Triple(low, "b", digest),
            "allein der Digest" to Triple(low, "a", "other-digest"),
        )
        for ((what, call) in differing) {
            expectCode(ErrorCode.COMMAND_ID_CONFLICT, "confirm mit derselben commandId, abweichend $what") {
                port.confirm(context, call.first, call.second, call.third, "cmd-1")
            }
            intact("COMMAND_ID_CONFLICT ($what)", second, known = 1)
            intact("COMMAND_ID_CONFLICT ($what)", attribute, known = 1)
        }
    }

    /** Eine `commandId` gilt je Mandant und je Aufrufer `(issuer, principalId)`, unabhängig von den übrigen. */
    private fun independent(subject: UndeterminedValueSubject, second: UndeterminedSlot) = with(subject) {
        val third = place(3)
        val foreign = place(5)
        fixture.seed(A, seed(3, third))
        fixture.seed(ContractTenants.B, seed(5, foreign))
        val otherPrincipal = all(A, listOf(second), "second")
        port.confirm(otherPrincipal, mid, "a", digestOf(second), "cmd-1")
        oracle(!fixture.hasMark(A, second) && fixture.confirmations(A).size == 2) {
            "dieselbe commandId eines anderen Principals ist nicht unabhängig"
        }
        val rights = setOf(third)
        val otherIssuer = fixture.principal(A, "operator", rights, rights, rights, issuer = "other-issuer")
        port.confirm(otherIssuer, third.objectId, "a", digestOf(third), "cmd-1")
        oracle(!fixture.hasMark(A, third) && fixture.confirmations(A).size == 3) {
            "dieselbe commandId desselben principalId eines anderen issuer ist nicht unabhängig"
        }
        val inOther = all(ContractTenants.B, listOf(foreign))
        port.confirm(inOther, foreign.objectId, "a", digestOf(foreign, ContractTenants.B), "cmd-1")
        oracle(!fixture.hasMark(ContractTenants.B, foreign) && fixture.confirmations(ContractTenants.B).size == 1) {
            "dieselbe commandId desselben Principals in einem anderen Mandanten ist nicht unabhängig"
        }
    }

    /** Berechtigung und Lesbarkeit, dann Vermerk, dann Vergleich des Digest; jede Abweisung lässt den Vermerk. */
    fun refusesInTheOrderOfTheChecks(subject: UndeterminedValueSubject) = with(subject) {
        val kept = place(1)
        val other = slot(low, "b")
        val unknown = place(3)
        fixture.seed(A, seed(1, kept))
        val digest = digestOf(kept)
        val full = all(A, listOf(kept, unknown))
        val nobody = fixture.principal(A, "p1", emptySet(), emptySet(), emptySet())
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "confirm mit Bestätigungsrecht ohne Mandanten") {
            port.confirm(full.copy(tenantId = null), low, "a", digest, "cmd-no-tenant")
        }
        intact("confirm ohne Mandanten", kept)
        val denied = mapOf(
            "ohne Rechte" to nobody,
            "mit allein calculated.value.read" to fixture.principal(A, "p2", setOf(kept), emptySet(), setOf(kept)),
            "ohne Leseerlaubnis der Policy" to fixture.principal(A, "p3", emptySet(), setOf(kept), emptySet()),
            "mit der Berechtigung an einem anderen Attribut" to
                fixture.principal(A, "p4", emptySet(), setOf(other), setOf(kept)),
        )
        for ((index, entry) in denied.entries.withIndex()) {
            val (what, context) = entry
            expectCode(ErrorCode.ACCESS_DENIED, "confirm $what") {
                port.confirm(context, low, "a", digest, "cmd-$index")
            }
            intact("confirm $what", kept)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "confirm ohne Rechte und ohne Vermerk") {
            port.confirm(nobody, unknown.objectId, "a", digest, "cmd-x")
        }
        expectCode(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID, "confirm ohne Vermerk") {
            port.confirm(full, unknown.objectId, "a", digest, "cmd-y")
        }
        expectCode(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID, "confirm ohne Vermerk mit falschem previewDigest") {
            port.confirm(full, unknown.objectId, "a", "other-digest", "cmd-z")
        }
        val foreign = place(4)
        fixture.seed(ContractTenants.B, seed(2, foreign))
        expectCode(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID, "confirm für den Vermerk eines anderen Mandanten") {
            port.confirm(all(A, listOf(foreign)), foreign.objectId, "a", digest, "cmd-w")
        }
        oracle(fixture.hasMark(ContractTenants.B, foreign) && fixture.confirmations(ContractTenants.B).isEmpty()) {
            "confirm für den Vermerk eines anderen Mandanten ändert diesen"
        }
        intact("confirm ohne Vermerk", kept)
    }

    /** Kein Urheber bestätigt selbst; `unknown` unter den Urhebern verbietet jede Bestätigung. */
    fun refusesTheCauses(subject: UndeterminedValueSubject) = with(subject) {
        val byCause = place(1)
        val unknownCause = place(2)
        val byOther = place(3)
        val none = place(4)
        val ordered = place(5)
        val otherIssuer = place(6)
        val slots = listOf(byCause, unknownCause, byOther, none, ordered, otherIssuer)
        fixture.seed(A, seed(1, byCause).copy(causedBy = setOf(cause)))
        fixture.seed(A, seed(2, unknownCause).copy(causeUnknown = true))
        fixture.seed(A, seed(3, byOther).copy(causedBy = setOf(Actor("contract-issuer", "someone"))))
        fixture.seed(A, seed(4, none))
        fixture.seed(A, seed(5, ordered).copy(causedBy = setOf(cause)))
        fixture.seed(A, seed(6, otherIssuer).copy(causedBy = setOf(cause)))
        val self = all(A, slots, "cause")
        val reviewer = all(A, slots, "reviewer")
        val digests = slots.associateWith { digestOf(it) }
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "confirm durch den Urheber") {
            port.confirm(self, byCause.objectId, "a", digests.getValue(byCause), "cmd-1")
        }
        intact("confirm durch den Urheber", byCause)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "confirm bei unbekanntem Urheber") {
            port.confirm(reviewer, unknownCause.objectId, "a", digests.getValue(unknownCause), "cmd-2")
        }
        intact("confirm bei unbekanntem Urheber", unknownCause)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "confirm durch den Urheber mit falschem previewDigest") {
            port.confirm(self, ordered.objectId, "a", "other-digest", "cmd-3")
        }
        intact("confirm durch den Urheber mit falschem previewDigest", ordered)
        port.confirm(reviewer, byCause.objectId, "a", digests.getValue(byCause), "cmd-4")
        val all = slots.toSet()
        val sameName = fixture.principal(A, "cause", all, all, all, issuer = "other-issuer")
        port.confirm(sameName, otherIssuer.objectId, "a", digests.getValue(otherIssuer), "cmd-7")
        port.confirm(self, byOther.objectId, "a", digests.getValue(byOther), "cmd-5")
        port.confirm(self, none.objectId, "a", digests.getValue(none), "cmd-6")
        oracle(slots.filter { fixture.hasMark(A, it) } == listOf(unknownCause, ordered)) {
            "eine Bestätigung ohne Verstoß gegen das Vier-Augen-Prinzip wird abgewiesen"
        }
    }

    /** Der Digest einer früheren Vorschau ist `UNDETERMINED_VALUE_CHANGED`, wenn sich eine Eingabe geändert hat. */
    fun refusesAChangedValue(subject: UndeterminedValueSubject) = with(subject) {
        for ((index, input) in DigestInput.entries.withIndex()) {
            val place = place(10L + index)
            fixture.seed(A, seed(1, place))
            val context = all(A, listOf(place))
            val earlier = digestOf(place)
            fixture.alter(A, place, input)
            expectCode(ErrorCode.UNDETERMINED_VALUE_CHANGED, "confirm mit dem Digest vor der Änderung von $input") {
                port.confirm(context, place.objectId, "a", earlier, "cmd-$index")
            }
            intact("confirm nach der Änderung von $input", place, known = index)
            val current = port.preview(context, place.objectId, "a")
            port.confirm(context, place.objectId, "a", current.previewDigest, "cmd-$index-2")
            oracle(!fixture.hasMark(A, place) && fixture.valueOf(A, place) == current.value) {
                "confirm mit dem Digest der aktuellen Vorschau nach $input schreibt nicht deren Wert"
            }
        }
        val last = place(20)
        fixture.seed(A, seed(1, last))
        expectCode(ErrorCode.UNDETERMINED_VALUE_CHANGED, "confirm mit einem Digest ohne Vorschau") {
            port.confirm(all(A, listOf(last)), last.objectId, "a", "0".repeat(64), "cmd-last")
        }
        intact("confirm mit einem Digest ohne Vorschau", last, known = DigestInput.entries.size)
    }
}
