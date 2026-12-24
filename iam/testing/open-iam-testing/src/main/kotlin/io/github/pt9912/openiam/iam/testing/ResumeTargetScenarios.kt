package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.OrderDecision
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.DISCARDED
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.QUARANTINED
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.RECONCILING
import io.github.pt9912.openiam.iam.api.ProvisioningOrderView
import io.github.pt9912.openiam.iam.api.ResumeOutcome
import io.github.pt9912.openiam.iam.api.ResumeResult
import java.util.UUID

/** Der Aufruf von `resumeTarget` mit den Berechtigungen zum Lesen und Entscheiden und frischer `commandId`. */
internal fun OrderRun.resume(
    target: String = "t-1",
    ctx: SecurityContext = caller.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE),
    commandId: String = cmd(),
): ResumeResult = port.resumeTarget(ctx, target, commandId)

/** Die Abweisung lässt jeden der Aufträge unverändert. */
internal fun OrderRun.unchanged(what: String, vararg orders: ProvisioningOrderView) {
    for (order in orders) oracle(view(order.orderId) == order) { "$what ändert den Auftrag: ${view(order.orderId)}" }
}

private const val RETRIES_EXHAUSTED = "RETRIES_EXHAUSTED"
private const val TRANSPORT_NOT_SECURED = "TRANSPORT_NOT_SECURED"

/** Die Gründe der Menge von `resumeTarget` (SPEC-483 Nr. 6). */
private val RESUMABLE_REASONS = listOf(RETRIES_EXHAUSTED, TRANSPORT_NOT_SECURED)

/** Die übrigen Gründe eines Auftrags in `QUARANTINED` nach der Tabelle in SPEC-139. */
private val OTHER_REASONS = listOf(
    "CREDENTIALS_INVALID", "INSUFFICIENT_RIGHTS", "OPERATION_REJECTED", "OPERATION_UNSUPPORTED",
    "MATCH_VALUE_UNDETERMINED", "TARGET_DEFINITION_MISSING", "PRIVILEGE_EXCEEDED", "MAPPING_VIOLATION",
    "SCOPE_VIOLATION", "BINDING_VIOLATION", "MATCH_AMBIGUOUS", "VERIFICATION_MISMATCH",
)

/** Die Szenarien von `resumeTarget` (SPEC-483 Nr. 6, SPEC-119 Nr. 3 d) bis f)). */
internal object ResumeTargetScenarios {
    /**
     * Die Menge: Aufträge des Ziels in `QUARANTINED` mit `RETRIES_EXHAUSTED` oder `TRANSPORT_NOT_SECURED`; ihre
     * Wirkung; überholte Aufträge mit jedem der beiden Gründe.
     */
    fun effect(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        run.fixture.storedMapping("t-1")
        val third = run.cast.third.identityId
        val first = run.seed(id = UUID(Long.MIN_VALUE, 0x10), attempts = 3, readRetries = 2)
        val second = run.seed(id = UUID(1, 0x20), subject = third, reason = TRANSPORT_NOT_SECURED, attempts = 1,
            readRetries = 4)
        val outside = outsideTheSet(run)
        val stale = RESUMABLE_REASONS.map { run.seed(superseded = true, reason = it) }
        val staleIds = stale.map { it.orderId }
        val result = run.resume()
        oracle(result.items.map { it.orderId } == staleIds + listOf(second.orderId, first.orderId)) {
            "resumeTarget nennt allein die Aufträge der Menge, geordnet nach UUID-Bytes: $result"
        }
        val byId = result.items.associateBy { it.orderId }
        for (order in listOf(first, second)) {
            oracle(byId.getValue(order.orderId).let { it.result == ResumeOutcome.RESUMED && it.code == null }) {
                "resumeTarget nimmt ${order.orderId} auf: ${byId[order.orderId]}"
            }
            val after = run.view(order.orderId)
            oracle(after.state == RECONCILING && after.attempts == 0 && after.readRetries == 0 &&
                after.targetId == order.targetId && after.subjectId == order.subjectId &&
                after.version == order.version + 1) { "Wirkung: $after" }
        }
        oracle(staleIds.all { byId.getValue(it).result == ResumeOutcome.REJECTED }) { "überholte Aufträge: $result" }
        run.unchanged("resumeTarget", *(stale + outside).toTypedArray())
        oracle(!result.restrictedToReadable) { "restrictedToReadable ohne fehlenden Auftrag: $result" }
        val again = run.resume()
        oracle(again.items.map { it.orderId } == staleIds) { "zweiter Aufruf, Menge ohne Zugang: $again" }
        run.fixture.storedMapping("t-4")
        oracle(run.resume("t-4").items.isEmpty()) { "ein Ziel ohne Auftrag in der Menge" }
    }

    /** Was nicht zur Menge gehört: anderes Ziel und jeder andere Zustand, je mit beiden Gründen; andere Gründe. */
    private fun outsideTheSet(run: OrderRun): List<ProvisioningOrderView> {
        run.fixture.storedMapping("t-2")
        val otherTarget = RESUMABLE_REASONS.map { run.seed(target = "t-2", reason = it) }
        val reasons = OTHER_REASONS.map { run.seed(reason = it) }
        val states = ProvisioningOrderState.entries.filter { it != QUARANTINED }.flatMap { state ->
            RESUMABLE_REASONS.map { run.seed(state = state, reason = it) }
        }
        return otherTarget + reasons + states
    }

    /** Berechtigung je Ziel und je Auftrag; Mandant B; die Sicht der Aufträge. */
    fun permission(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        val denied = ErrorCode.ACCESS_DENIED
        run.fixture.storedMapping("t-1")
        val order = run.seed()
        val read = run.caller.context(ORDER_READ)
        expectCode(denied, "resumeTarget ohne provisioning.order.decide") { run.resume(ctx = read) }
        expectCode(denied, "resumeTarget ohne Berechtigung") { run.resume(ctx = run.caller.context()) }
        expectCode(denied, "resumeTarget im Mandanten B") {
            run.resume(ctx = run.caller.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE, tenant = TENANT_B))
        }
        run.fixture.storedMappingInTenantB("t-1")
        val inB = run.resume(ctx = run.caller.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE, tenant = TENANT_B))
        oracle(inB.items.isEmpty() && !inB.restrictedToReadable) { "resumeTarget im Mandanten B, eigene Abbildung: $inB" }
        val withoutMapping = run.seed(target = "t-3")
        expectCode(denied, "resumeTarget eines Ziels ohne Abbildung") { run.resume("t-3") }
        expectCode(denied, "resumeTarget eines unbekannten Ziels mit Berechtigung") { run.resume("t-9") }
        expectCode(denied, "resumeTarget eines unbekannten Ziels ohne Berechtigung") { run.resume("t-9", read) }
        run.fixture.storedMapping("t-4")
        expectCode(denied, "resumeTarget bei leerer Menge ohne Berechtigung") { run.resume("t-4", read) }
        run.unchanged("resumeTarget", order, withoutMapping)
        perOrder(run)
        usesTypesFromMapping(run)
        permitsMappedSourceWithoutOrders(OrderRun(subject))
    }

    private fun usesTypesFromMapping(run: OrderRun) {
        val fixture = run.typeFixture()
        val target = "typed-target"
        val source = uuid(0x198)
        fixture.storedMapping(target, setOf("project"))
        val seed = OrderSeed(uuid(0x199), target, source, QUARANTINED, reasonCode = RETRIES_EXHAUSTED)
        val eligible = fixture.order(seed, "project")
        val actor = Actor(run.caller.issuer, run.caller.name)
        fixture.allow(actor, ORDER_DECIDE, ResourceRef.Object(source))
        fixture.storedMapping(target, setOf("identity"))
        expectCode(ErrorCode.ACCESS_DENIED, "resumeTarget ohne ANY_OF_TYPE an einem Quelltyp der Abbildung") {
            run.resume(target, run.reading())
        }
        run.unchanged("resumeTarget ohne ANY_OF_TYPE an einem Quelltyp der Abbildung", eligible)
        fixture.storedMapping(target, setOf("project"))
        val result = run.resume(target, run.reading())
        oracle(result.items.map { it.orderId } == listOf(eligible.orderId) &&
            run.view(eligible.orderId).state == RECONCILING) { "resumeTarget mit objektgebundenem ANY_OF_TYPE: $result" }
    }

    private fun permitsMappedSourceWithoutOrders(run: OrderRun) {
        val fixture = run.typeFixture()
        val source = uuid(0x19a)
        fixture.source(source, "project")
        fixture.storedMapping("empty-typed", setOf("project"))
        val caller = run.caller
        fixture.allow(Actor(caller.issuer, caller.name), ORDER_DECIDE, ResourceRef.Object(source))
        val result = run.resume("empty-typed", caller.context())
        oracle(result.items.isEmpty() && !result.restrictedToReadable) {
            "resumeTarget mit ANY_OF_TYPE ohne Aufträge des Quelltyps: $result"
        }
    }

    /** `SPEC-483` Nr. 6 b), c), e): je Auftrag die Berechtigung, die Sicht nennt allein lesbare Aufträge. */
    private fun perOrder(run: OrderRun) {
        run.fixture.storedMapping("t-5")
        val noneA = run.seed(target = "t-5", decidable = false)
        val noneB = run.seed(target = "t-5", decidable = false)
        expectCode(ErrorCode.ACCESS_DENIED, "resumeTarget ohne Berechtigung für jeden Auftrag") { run.resume("t-5") }
        run.unchanged("resumeTarget ohne Berechtigung für jeden Auftrag", noneA, noneB)
        run.fixture.storedMapping("t-6")
        val allowed = run.seed(target = "t-6")
        val refused = run.seed(target = "t-6", decidable = false)
        val mixed = run.resume("t-6").items.associateBy { it.orderId }
        oracle(mixed.keys == setOf(allowed.orderId, refused.orderId)) { "Aufträge ohne Berechtigung: $mixed" }
        oracle(mixed.getValue(allowed.orderId).result == ResumeOutcome.RESUMED) { "erlaubter Auftrag: $mixed" }
        val item = mixed.getValue(refused.orderId)
        val refusedByPolicy = item.result == ResumeOutcome.REJECTED && item.code == ErrorCode.ACCESS_DENIED
        oracle(refusedByPolicy) { "ohne Berechtigung: $item" }
        run.unchanged("resumeTarget ohne Berechtigung für den Auftrag", refused)
        oracle(run.view(allowed.orderId).state == RECONCILING) { "resumeTarget nimmt den erlaubten Auftrag auf" }
        hidden(run)
    }

    private fun hidden(run: OrderRun) {
        run.fixture.storedMapping("t-7")
        val shown = run.seed(target = "t-7")
        val hidden = run.seed(target = "t-7", readable = false, decidable = false)
        val result = run.resume("t-7")
        oracle(result.items.map { it.orderId } == listOf(shown.orderId) && result.restrictedToReadable) {
            "resumeTarget nennt allein lesbare Aufträge: $result"
        }
        oracle(run.fixture.orderState(hidden.orderId) == QUARANTINED) { "ein nicht lesbarer Auftrag ohne Berechtigung" }
        val accepted = run.seed(target = "t-7")
        val withoutRead = run.resume("t-7", run.caller.context(ORDER_DECIDE))
        oracle(withoutRead.items.isEmpty() && withoutRead.restrictedToReadable &&
            run.view(accepted.orderId).state == RECONCILING) { "Aufnahme ohne Leserecht: $withoutRead" }
    }

    /** SPEC-119 Nr. 3 b), e), SPEC-483 Nr. 6 d), f): Bedingung, eigene Person, ihre Reihenfolge. */
    fun conditionAndPerson(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        run.fixture.storedMapping("t-1")
        val order = run.seed()
        condition(run, order)
        ownPerson(run)
        ownPersonMixed(run)
        emptyNeedsAnIdentity(run)
    }

    private fun emptyNeedsAnIdentity(run: OrderRun) {
        run.fixture.storedMapping("empty")
        val unidentified = run.caller.context(identified = false)
        expectCode(ErrorCode.ACCESS_DENIED, "resumeTarget prüft auch bei leerer Menge zuerst die Berechtigung") {
            run.resume("empty", unidentified)
        }
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "resumeTarget braucht auch bei leerer Menge eine Identität") {
            run.resume("empty", run.caller.context(ORDER_DECIDE, identified = false))
        }
        val empty = run.resume("empty")
        oracle(empty.items.isEmpty() && !empty.restrictedToReadable) { "leere Auftragsmenge: $empty" }
    }

    private fun condition(run: OrderRun, order: ProvisioningOrderView) {
        val unidentified = run.caller.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE, identified = false)
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "resumeTarget ohne Identität des Principals") {
            run.resume(ctx = unidentified)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "resumeTarget ohne Berechtigung und ohne Identität") {
            run.resume(ctx = run.caller.context(identified = false))
        }
        val service = run.cast.member("svc", "person-svc", IdentityKind.SERVICE)
        val left = run.cast.member("left", "person-left")
        run.fixture.identity(IdentitySeed(left.identityId, left.person, assignable = false))
        val never = run.cast.member("never", "person-never")
        run.fixture.identity(IdentitySeed(never.identityId, never.person, everActive = false))
        for ((label, m) in listOf("der Art SERVICE" to service, "in DISABLED mit LEFT" to left,
            "die nie ACTIVE war" to never)) {
            expectCode(ErrorCode.ACCESS_DENIED, "resumeTarget durch eine Identität $label") {
                run.resume(ctx = m.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE))
            }
        }
        run.unchanged("resumeTarget ohne erfüllte Bedingung", order)
    }

    private fun ownPerson(run: OrderRun) {
        run.fixture.storedMapping("t-2")
        val own = run.seed(target = "t-2", subject = run.caller.identityId)
        val twin = Member("caller-twin", run.caller.identityId, run.caller.person)
        run.fixture.link(twin.actor, twin.identityId)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "resumeTarget mit allein Aufträgen zur eigenen Person") {
            run.resume("t-2")
        }
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "resumeTarget zur Person durch einen anderen Principal") {
            run.resume("t-2", twin.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE))
        }
        run.fixture.storedMapping("t-3")
        val ownStale = run.seed(target = "t-3", subject = run.caller.identityId, superseded = true)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "resumeTarget zur eigenen Person mit überholtem Auftrag") {
            run.resume("t-3")
        }
        val service = run.cast.member("svc-own", "person-svc-own", IdentityKind.SERVICE)
        run.fixture.storedMapping("t-4")
        val ownOfService = run.seed(target = "t-4", subject = service.identityId)
        expectCode(ErrorCode.ACCESS_DENIED, "resumeTarget zur eigenen Identität der Art SERVICE") {
            run.resume("t-4", service.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE))
        }
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "resumeTarget zur eigenen Person ohne Identität im Kontext") {
            run.resume("t-2", run.caller.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE, identified = false))
        }
        run.unchanged("resumeTarget zur eigenen Person", own, ownStale, ownOfService)
    }

    /** Betrifft nicht jeder Auftrag die eigene Person, wirkt der Aufruf auf die übrigen (SPEC-119 Nr. 3 e)). */
    private fun ownPersonMixed(run: OrderRun) {
        run.fixture.storedMapping("t-5")
        val own = run.seed(target = "t-5", subject = run.caller.identityId)
        val ownStale = run.seed(target = "t-5", subject = run.caller.identityId, superseded = true)
        val ownDenied = run.seed(target = "t-5", subject = run.caller.identityId, decidable = false)
        val foreign = run.seed(target = "t-5")
        val items = run.resume("t-5").items.associateBy { it.orderId }
        val expected = setOf(own.orderId, ownStale.orderId, ownDenied.orderId, foreign.orderId)
        oracle(items.keys == expected) { "Aufträge der Menge: $items" }
        val denied = items.getValue(ownDenied.orderId)
        oracle(denied.result == ResumeOutcome.REJECTED && denied.code == ErrorCode.ACCESS_DENIED) {
            "Auftrag zur eigenen Person ohne Berechtigung: $denied"
        }
        oracle(items.getValue(foreign.orderId).result == ResumeOutcome.RESUMED) { "Auftrag zu einer anderen Person" }
        for (order in listOf(own, ownStale)) {
            val item = items.getValue(order.orderId)
            oracle(item.result == ResumeOutcome.REJECTED && item.code == ErrorCode.FOUR_EYES_VIOLATION) {
                "Auftrag zur eigenen Person: $item"
            }
        }
        run.unchanged("resumeTarget zur eigenen Person", own, ownStale, ownDenied)
        oracle(run.view(foreign.orderId).state == RECONCILING) { "die übrigen Aufträge werden aufgenommen" }
    }

    /** SPEC-443 Nr. 1 bis 4 für `resumeTarget`: Wiederholung, Inhalt, Berechtigung, Principal, Operation, Form. */
    fun commandId(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        run.fixture.storedMapping("t-1")
        run.fixture.storedMapping("t-2")
        val order = run.seed()
        val first = run.resume(commandId = "dup")
        oracle(first.items.map { it.orderId } == listOf(order.orderId)) { "erster Aufruf: $first" }
        val second = run.seed()
        oracle(run.resume(commandId = "dup") == first) { "die Wiederholung liefert das erste Ergebnis" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "resumeTarget mit anderem Inhalt") {
            run.resume("t-2", commandId = "dup")
        }
        val read = run.caller.context(ORDER_READ)
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von resumeTarget ohne Berechtigung") {
            run.resume(ctx = read, commandId = "dup")
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "resumeTarget mit anderem Inhalt ohne Berechtigung") {
            run.resume("t-2", read, "dup")
        }
        otherScopes(run, second)
    }

    private fun otherScopes(run: OrderRun, pending: ProvisioningOrderView) {
        val other = run.cast.third.context(ORDER_READ, ORDER_OBJECT_READ, ORDER_DECIDE)
        oracle(run.resume(ctx = other, commandId = "dup").items.map { it.orderId } == listOf(pending.orderId)) {
            "dieselbe commandId eines anderen Principals"
        }
        val decided = run.seed(target = "t-2")
        run.decide(decided, OrderDecision.DISCARD, commandId = "dup")
        oracle(run.view(decided.orderId).state == DISCARDED) { "dieselbe commandId einer anderen Operation" }
        val kept = run.seed()
        for (bad in listOf("", "a b", "x".repeat(129))) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "resumeTarget mit commandId der Länge ${bad.length}") {
                run.resume(commandId = bad)
            }
        }
        run.unchanged("resumeTarget mit falscher commandId", kept)
        for (good in listOf("x".repeat(128), "A-z_0.9:")) run.resume(commandId = good)
        oracle(run.view(kept.orderId).state == RECONCILING) { "resumeTarget mit gültiger commandId" }
    }
}
