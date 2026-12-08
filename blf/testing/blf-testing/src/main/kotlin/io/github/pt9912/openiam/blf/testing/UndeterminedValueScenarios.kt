package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluatedStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedPage
import io.github.pt9912.openiam.blf.api.UndeterminedValuePort
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant
import java.util.UUID

/** Ein unbestimmter Wert: das Attribut [attributeId] des Objekts [objectId] (SPEC-403 Nr. 2). */
data class UndeterminedSlot(val objectId: UUID, val attributeId: String)

/**
 * Ein Vermerk `RecalculationBlock` (SPEC-403 Nr. 1): [value] ist der Wert, den die Regel des Stands [ruleStand] ergibt
 * (`null`: sie setzt das Attribut nicht), [causedBy] die Principals der Urheber in `causes`, [causeUnknown] wahr, wenn
 * `causes` `unknown` trägt (SPEC-403 Nr. 4).
 */
data class UndeterminedSeed(
    val typeId: String,
    val slot: UndeterminedSlot,
    val since: Instant,
    val value: TypedValue?,
    val ruleStand: EvaluatedStand,
    val blockVersion: Long,
    val causedBy: Set<Actor> = emptySet(),
    val causeUnknown: Boolean = false,
)

/** Eine Eingabe des `previewDigest` (SPEC-403 Nr. 3), die die Fixture ändern kann. */
enum class DigestInput { VALUE, RULE_STAND, READ_VERSION, BLOCK_VERSION }

/** Ein erfasstes Ereignis `CALCULATION_CONFIRMATION` (SPEC-403 Nr. 4): `attributeId` und Regelstand, ohne Werte. */
data class ConfirmationRecord(val slot: UndeterminedSlot, val ruleStand: EvaluatedStand)

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen und zu lesen: Vermerke, Principals mit Rechten
 * je Objekt und Attribut, die Änderung einer Eingabe der Vorschau und der Zustand nach dem Aufruf. Principals mit
 * verschiedenem `issuer` sind verschiedenen Identitäten zugeordnet. Die Mandanten
 * [ContractTenants.A] und [ContractTenants.B] bestehen. Ein Principal der Fixture ist, wo die Identitätsverwaltung
 * eingebunden ist, einer Identität der Art `PERSON` zugeordnet (SPEC-348 Nr. 2).
 */
interface UndeterminedValueFixture {
    /** Legt den Vermerk im Mandanten an; der Wert des Attributs ist bis zur Bestätigung nicht gesetzt. */
    fun seed(tenantId: TenantId, seed: UndeterminedSeed)

    /**
     * Ein Principal `(issuer, principalId)` des Mandanten mit `calculated.value.read` an den Attributen [readOn],
     * `calculated.value.confirm` an [confirmOn], dem die Policy das Lesen von Objekt und Attribut an [policyReads]
     * erlaubt (`HIDE` ist nein), Deny-by-default sonst (SPEC-403 Nr. 2).
     */
    fun principal(
        tenantId: TenantId,
        principalId: String,
        readOn: Set<UndeterminedSlot>,
        confirmOn: Set<UndeterminedSlot>,
        policyReads: Set<UndeterminedSlot>,
        issuer: String = "contract-issuer",
    ): SecurityContext

    /** Ändert die Eingabe [input] der Vorschau des Vermerks so, dass die Regel einen anderen Stand liest. */
    fun alter(tenantId: TenantId, slot: UndeterminedSlot, input: DigestInput)

    /** Der Wert, den die Bestätigung geschrieben hat; `null`: nicht gesetzt. */
    fun valueOf(tenantId: TenantId, slot: UndeterminedSlot): TypedValue?

    /** Wahr, solange der Vermerk besteht. */
    fun hasMark(tenantId: TenantId, slot: UndeterminedSlot): Boolean

    /** Die erfassten Ereignisse `CALCULATION_CONFIRMATION` des Mandanten in der Reihenfolge ihrer Erfassung. */
    fun confirmations(tenantId: TenantId): List<ConfirmationRecord>
}

/** Aufbau der Szenarien von `UndeterminedValuePort`: der Driving Port und die Fixture dahinter. */
class UndeterminedValueSubject(val port: UndeterminedValuePort, val fixture: UndeterminedValueFixture)

/**
 * Szenarien des Driving Ports `UndeterminedValuePort` (SPEC-403 Nr. 1 bis Nr. 4, soweit am Port sichtbar); `portId`
 * [PORT_ID]. Die Fixture-Kennung `UVP-SC-nn` zählt die Szenarien des Abschnitts. Die Prüfung der Bestätigung in der
 * Reihenfolge nach Nr. 4 liegt in [UndeterminedConfirmScenarios].
 */
object UndeterminedValueScenarios {
    const val PORT_ID = "undetermined-value"
    private const val MAX_LIMIT = 1000
    private const val DEFAULT_LIMIT = 100
    private const val SEEN = "ohne die Bedingung nach SPEC-348 Nr. 2, die Person eines Urhebers und einen gebundenen " +
        "Urheber (FOUR_EYES_VIOLATION), OWN_ADVANTAGE_REJECTED, die Audit-Ereignisse der Abweisungen, die Folgen " +
        "(Nr. 5), Restore (Nr. 6), die kanonische Eingabe von previewDigest und die Initialisierung, " +
        "weitere Mandantenzustände, " +
        "getrennte Policy-Entscheide für Objekt und Attribut und den Principal im produktiven Bestätigungs-Audit"
    private val digestForm = Regex("[0-9a-f]{64}")
    private val low = UUID(0L, 1L)
    private val mid = UUID(0L, 2L)
    private val high = UUID(Long.MIN_VALUE, 3L)

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> UndeterminedValueSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("UVP-SC-01", SEEN, ::listsAscendingInPages),
        ContractCase("UVP-SC-02", SEEN, ::limitsThePageAndChecksTheCursor),
        ContractCase("UVP-SC-03", SEEN, ::listsWhatThePrincipalMayRead),
        ContractCase("UVP-SC-04", SEEN, ::previewsWithoutWriting),
        ContractCase("UVP-SC-05", SEEN, ::bindsTheDigestToItsInputs),
        ContractCase("UVP-SC-06", SEEN, ::refusesAPreview),
        ContractCase("UVP-SC-07", SEEN, UndeterminedConfirmScenarios::requiresDigestAndCommandId),
        ContractCase("UVP-SC-08", SEEN, UndeterminedConfirmScenarios::confirmsAndRepeats),
        ContractCase("UVP-SC-09", SEEN, UndeterminedConfirmScenarios::refusesInTheOrderOfTheChecks),
        ContractCase("UVP-SC-10", SEEN, UndeterminedConfirmScenarios::refusesTheCauses),
        ContractCase("UVP-SC-11", SEEN, UndeterminedConfirmScenarios::refusesAChangedValue),
    )

    internal val stand = EvaluatedStand("contract-package", "2", "digest-2")

    internal fun slot(object_: UUID, attribute: String = "a") = UndeterminedSlot(object_, attribute)

    internal fun seed(number: Long, slot: UndeterminedSlot, value: TypedValue? = TypedValue.Text("v$number")) =
        UndeterminedSeed(
            "contract-type", slot, Instant.EPOCH.plusSeconds(number), value, stand, blockVersion = 7L + number,
        )

    internal fun UndeterminedValueSubject.all(
        tenantId: TenantId,
        slots: Collection<UndeterminedSlot>,
        id: String = "operator",
    ): SecurityContext = fixture.principal(tenantId, id, slots.toSet(), slots.toSet(), slots.toSet())

    private fun UndeterminedValueSubject.pages(
        context: SecurityContext,
        limit: Int?,
        start: String? = null,
    ): List<UndeterminedPage> {
        val pages = ArrayList<UndeterminedPage>()
        var cursor = start
        do {
            val page = port.list(context, cursor, limit)
            pages += page
            cursor = page.nextCursor
            oracle(pages.size <= MAX_LIMIT + 2) { "die Seiten von list enden nicht" }
        } while (cursor != null)
        return pages
    }

    private fun UndeterminedPage.slots() = items.map { UndeterminedSlot(it.objectId, it.attributeId) }

    /** `list` aufsteigend nach `objectId` (vorzeichenlos), dann `attributeId`; `nextCursor`, wenn einer folgt. */
    private fun listsAscendingInPages(subject: UndeterminedValueSubject) = with(subject) {
        val highLowBits = UUID(0L, Long.MIN_VALUE)
        val order = listOf(slot(low), slot(low, "aB"), slot(low, "aa"), slot(low, "b"), slot(mid),
            slot(highLowBits), slot(high))
        order.reversed().forEach { fixture.seed(A, seed(1, it)) }
        fixture.seed(B, seed(2, slot(low)))
        val context = all(A, order)
        val whole = pages(context, null).single()
        oracle(whole.slots() == order) {
            "list nennt ${whole.slots()} statt ${order} (objectId vorzeichenlos, attributeId)"
        }
        oracle(
            whole.items.first().typeId == "contract-type" &&
                whole.items.first().since == Instant.EPOCH.plusSeconds(1),
        ) {
            "ein Eintrag von list nennt typeId oder since nicht"
        }
        val split = pages(context, 2)
        oracle(split.map { it.slots() } == order.chunked(2)) { "list mit limit 2 verschiebt die Seitenfolge" }
        val cursors = listOf("$low/aB", "$low/b", "$highLowBits/a", null)
        oracle(split.map { it.nextCursor } == cursors) {
            "nextCursor ist ${split.map { it.nextCursor }} statt $cursors"
        }
        oracle(pages(context, order.size).map { it.slots() } == listOf(order)) {
            "list mit limit gleich der Zahl der Einträge bildet nicht genau eine Seite ohne nextCursor"
        }
        oracle(pages(context, 1).map { it.slots() } == order.chunked(1)) {
            "list mit limit 1 verschiebt die Einzelfolge"
        }
        oracle(pages(context, 10, start = "$low/aB").single().slots() == order.drop(2)) {
            "list ab dem Cursor nennt den Eintrag des Cursors oder lässt einen folgenden aus"
        }
        oracle(pages(context, 2).none { it.restrictedToReadable }) {
            "list meldet restrictedToReadable ohne fehlenden Eintrag"
        }
    }

    /** `limit` nach SPEC-288: 1 und 1000 gelten, 0, 1001 und -1 sind `SCHEMA_VALIDATION_FAILED`, Voreinstellung 100. */
    private fun limitsThePageAndChecksTheCursor(subject: UndeterminedValueSubject) = with(subject) {
        val slots = (1L..DEFAULT_LIMIT + 1L).map { slot(UUID(0L, it)) }
        slots.forEach { fixture.seed(A, seed(it.objectId.leastSignificantBits, it)) }
        val context = all(A, slots)
        oracle(pages(context, 1).size == slots.size) { "list mit limit 1 bildet nicht eine Seite je Eintrag" }
        oracle(pages(context, MAX_LIMIT).single().items.size == slots.size) {
            "list mit limit $MAX_LIMIT weist ab oder kürzt"
        }
        for (limit in listOf(0, MAX_LIMIT + 1, -1)) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list mit limit $limit") { port.list(context, null, limit) }
        }
        oracle(pages(context, null).map { it.items.size } == listOf(DEFAULT_LIMIT, 1)) {
            "list ohne limit bildet nicht die Seiten zu 100 und 1 Eintrag (Voreinstellung 100, SPEC-288)"
        }
        val longest = "aB".repeat(20)
        val invalidCursors = listOf(
            "garbage", "$low", "not-a-uuid/a", "/a", "$low/", "$low/a/b",
            "0-0-0-0-1/a", "$low/Ab", "$low/a-b", "$low/${longest}a",
        )
        for (cursor in invalidCursors) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list mit cursor '$cursor'") {
                port.list(context, cursor, 10)
            }
        }
        for (attribute in listOf("aB", longest)) {
            val after = port.list(context, "$low/$attribute", 1)
            oracle(after.slots() == listOf(slot(mid)) && after.nextCursor == "$mid/a") {
                "list mit Cursor hinter '$low/$attribute' nennt nicht den nächsten Eintrag"
            }
        }
    }

    /** Lesbar ist ein Eintrag mit `calculated.value.read` an Objekt und Attribut und Leseerlaubnis der Policy. */
    private fun listsWhatThePrincipalMayRead(subject: UndeterminedValueSubject) = with(subject) {
        val first = slot(low)
        val sameObject = slot(low, "b")
        val second = slot(mid)
        val third = slot(UUID(0L, 3L))
        val fourth = slot(UUID(0L, 4L))
        listOf(first, sameObject, second, third, fourth).forEach { fixture.seed(A, seed(1, it)) }
        val mixed = fixture.principal(
            A, "mixed", readOn = setOf(first, second, third), confirmOn = emptySet(),
            policyReads = setOf(first, second, fourth, sameObject),
        )
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "list mit Leserecht ohne Mandanten") {
            port.list(mixed.copy(tenantId = null), null, 10)
        }
        val whole = pages(mixed, 10).single()
        oracle(whole.slots() == listOf(first, second) && whole.restrictedToReadable) {
            "list nennt ${whole.slots()} (restrictedToReadable ${whole.restrictedToReadable}) statt die beiden lesbaren"
        }
        val byOne = pages(mixed, 1)
        oracle(byOne.map { it.slots() } == listOf(listOf(first), listOf(second))) {
            "list mit limit 1 zählt einen nicht lesbaren Eintrag mit oder nennt ihn: ${byOne.map { it.slots() }}"
        }
        oracle(byOne.first().nextCursor == "$low/a" && byOne.last().nextCursor == null) {
            "nextCursor steht nicht allein, wenn ein weiterer lesbarer Eintrag folgt: ${byOne.map { it.nextCursor }}"
        }
        val early = fixture.principal(A, "early", setOf(first), emptySet(), setOf(first))
        val lastReadable = port.list(early, null, 1)
        oracle(lastReadable.slots() == listOf(first) && lastReadable.nextCursor == null) {
            "list nennt einen Cursor hinter dem letzten lesbaren Eintrag"
        }
        val later = fixture.principal(A, "later", setOf(second), emptySet(), setOf(second))
        val laterPages = pages(later, 1)
        oracle(
            laterPages.size == 1 &&
                laterPages.single().slots() == listOf(second) &&
                laterPages.single().restrictedToReadable,
        ) {
            "list mit limit 1 liefert nicht den ersten lesbaren Eintrag hinter nicht lesbaren"
        }
        val none = fixture.principal(A, "none", emptySet(), emptySet(), emptySet())
        val empty = pages(none, 10).single()
        oracle(empty.items.isEmpty() && empty.nextCursor == null && empty.restrictedToReadable) {
            "list ohne Rechte liefert nicht eine leere Seite mit restrictedToReadable"
        }
        oracle(pages(all(A, listOf(first, sameObject, second, third, fourth)), 10).single().items.size == 5) {
            "list mit allen Rechten nennt nicht alle Einträge"
        }
        val permissionOnly = fixture.principal(A, "permission", setOf(first), emptySet(), emptySet())
        val policyOnly = fixture.principal(A, "policy", emptySet(), emptySet(), setOf(first))
        oracle(pages(permissionOnly, 10).single().items.isEmpty() && pages(policyOnly, 10).single().items.isEmpty()) {
            "list nennt einen Eintrag mit allein der Berechtigung oder allein der Leseerlaubnis der Policy"
        }
    }

    /** Die Vorschau nennt Wert, Regelstand, `blockVersion` und `previewDigest` und schreibt nichts. */
    private fun previewsWithoutWriting(subject: UndeterminedValueSubject) = with(subject) {
        val withValue = slot(low)
        val withoutValue = slot(mid)
        fixture.seed(A, seed(1, withValue))
        fixture.seed(A, seed(2, withoutValue, value = null))
        fixture.seed(B, seed(3, slot(low)))
        val context = all(A, listOf(withValue, withoutValue))
        val preview = port.preview(context, low, "a")
        oracle(preview.objectId == low && preview.attributeId == "a") { "preview nennt Objekt oder Attribut nicht" }
        oracle(preview.value == TypedValue.Text("v1") && preview.ruleStand == stand && preview.blockVersion == 8L) {
            "preview nennt Wert ${preview.value}, Regelstand ${preview.ruleStand}, blockVersion ${preview.blockVersion}"
        }
        oracle(digestForm.matches(preview.previewDigest)) {
            "previewDigest ist kein SHA-256-Text mit 64 kleingeschriebenen Hexadezimalzeichen"
        }
        oracle(port.preview(context, low, "a").previewDigest == preview.previewDigest) {
            "zwei Vorschauen ohne Änderung der Eingaben nennen nicht denselben previewDigest"
        }
        val absent = port.preview(context, mid, "a")
        oracle(absent.value == null) { "preview nennt einen Wert, den die Regel nicht setzt" }
        oracle(digestForm.matches(absent.previewDigest)) { "previewDigest ohne value hat nicht die SHA-256-Textform" }
        oracle(
            fixture.valueOf(A, withValue) == null &&
                fixture.hasMark(A, withValue) &&
                fixture.confirmations(A).isEmpty(),
        ) {
            "preview schreibt den Wert, entfernt den Vermerk oder erfasst eine Bestätigung"
        }
        oracle(pages(context, 10).single().items.size == 2 && fixture.hasMark(B, slot(low))) {
            "preview ändert die Liste oder den Vermerk eines anderen Mandanten"
        }
    }

    /** `previewDigest` hängt an Wert, Regelstand, gelesenen Versionen und `blockVersion`. */
    private fun bindsTheDigestToItsInputs(subject: UndeterminedValueSubject) = with(subject) {
        for ((index, input) in DigestInput.entries.withIndex()) {
            val place = slot(UUID(0L, 10L + index))
            fixture.seed(A, seed(1, place))
            val context = all(A, listOf(place))
            val before = port.preview(context, place.objectId, "a")
            fixture.alter(A, place, input)
            val after = port.preview(context, place.objectId, "a")
            oracle(after.previewDigest != before.previewDigest) {
                "die Änderung von $input ändert den previewDigest nicht"
            }
            oracle(input != DigestInput.VALUE || after.value != before.value) {
                "die Änderung von VALUE ändert den Wert nicht"
            }
        }
    }

    /** Berechtigung und Lesbarkeit vor dem Vermerk: `ACCESS_DENIED`, sonst ohne Vermerk `..._INVALID`. */
    private fun refusesAPreview(subject: UndeterminedValueSubject) = with(subject) {
        val place = slot(low)
        val other = slot(low, "b")
        val unknown = slot(mid)
        fixture.seed(A, seed(1, place))
        fixture.seed(B, seed(2, unknown))
        val denied = mapOf(
            "ohne Rechte" to fixture.principal(A, "p1", emptySet(), emptySet(), emptySet()),
            "mit der Berechtigung an einem anderen Attribut" to
                fixture.principal(A, "p2", setOf(other), emptySet(), setOf(place)),
            "mit Berechtigung, ohne Leseerlaubnis der Policy" to
                fixture.principal(A, "p3", setOf(place), emptySet(), emptySet()),
            "mit calculated.value.confirm statt read" to
                fixture.principal(A, "p4", emptySet(), setOf(place), setOf(place)),
        )
        for ((what, context) in denied) {
            expectCode(ErrorCode.ACCESS_DENIED, "preview $what") { port.preview(context, low, "a") }
        }
        val rights = all(A, listOf(place, unknown, slot(low, "c")))
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "preview mit Leserecht ohne Mandanten") {
            port.preview(rights.copy(tenantId = null), low, "a")
        }
        val missing = "preview ohne Vermerk"
        expectCode(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID, missing) { port.preview(rights, mid, "a") }
        expectCode(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID, "$missing, Attribut ohne Vermerk") {
            port.preview(rights, low, "c")
        }
        expectCode(ErrorCode.ACCESS_DENIED, "$missing ohne Rechte (Berechtigung vor Vermerk)") {
            port.preview(denied.getValue("ohne Rechte"), mid, "a")
        }
        oracle(fixture.hasMark(A, place) && fixture.hasMark(B, unknown)) {
            "eine abgewiesene Vorschau ändert einen Vermerk"
        }
    }
}
