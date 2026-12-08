package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.QUARANTINED
import io.github.pt9912.openiam.iam.api.ReleasableTarget
import io.github.pt9912.openiam.iam.api.ReleaseBasis
import java.util.UUID

private const val RELEASE = "provisioning.account.release"

private val OTHER_CODES = setOf(ErrorCode.ACCESS_DENIED, ErrorCode.IDENTITY_CONTEXT_MISSING,
    ErrorCode.FOUR_EYES_VIOLATION, ErrorCode.OBJECT_NOT_FOUND, ErrorCode.COMMAND_ID_CONFLICT)

/**
 * Der Aufbau der Szenarien von `releasableTargets` und `confirmAccountRelease`: [gone] ist eine Identität in `DELETED`
 * mit je einem Paar jeder Form (SPEC-483 Nr. 9 b)); freigebbar sind [releasable], aufsteigend nach Text.
 */
internal class ReleaseRun(val run: OrderRun) {
    val gone: UUID = uuid(0x900)
    val releasable = listOf("t-1", "t-10", "t-2")
    val bases = mapOf(
        "t-1" to ReleaseBasis.REMOVED, "t-10" to ReleaseBasis.REMOVED, "t-2" to ReleaseBasis.NEVER_MANAGED,
    )
    val kept = mapOf(
        "x-confirmed" to PairKind.CONFIRMED, "x-active" to PairKind.ACTIVE, "x-open" to PairKind.OPEN_ORDER,
        "x-regranted" to PairKind.REMOVED_AND_GRANTED_AGAIN, "x-confirmed-removed" to PairKind.CONFIRMED_AND_REMOVED,
    )
    private var next = 0x901L

    init {
        deleted(gone, "person-gone")
        run.fixture.pair(gone, "t-2", PairKind.NEVER_MANAGED)
        run.fixture.pair(gone, "t-10", PairKind.REMOVED)
        run.fixture.pair(gone, "t-1", PairKind.REMOVED_NEVER_MANAGED)
        kept.forEach { (target, kind) -> run.fixture.pair(gone, target, kind) }
    }

    /** Der Aufruf mit genau den Berechtigungen [permissions]. */
    fun context(vararg permissions: String, tenant: String = TENANT_A, identified: Boolean = true) =
        run.caller.context(*permissions, tenant = tenant, identified = identified)

    /** Der Aufruf mit `provisioning.account.release`. */
    fun allowed(tenant: String = TENANT_A, identified: Boolean = true) =
        context(RELEASE, tenant = tenant, identified = identified)

    private fun deleted(id: UUID, person: String) {
        run.fixture.identity(IdentitySeed(id, person))
        run.fixture.deleted(id)
    }

    /** Eine Identität in `DELETED` der [person] mit den Paaren [pairs] (Ziel, Form). */
    fun deletedWith(person: String, vararg pairs: Pair<String, PairKind>): UUID {
        val id = uuid(next++)
        deleted(id, person)
        pairs.forEach { (target, kind) -> run.fixture.pair(id, target, kind) }
        return id
    }

    fun list(identity: UUID = gone, ctx: SecurityContext = allowed()) = run.port.releasableTargets(ctx, identity)

    fun confirm(
        identity: UUID = gone,
        ids: List<String> = releasable,
        ctx: SecurityContext = allowed(),
        commandId: String = run.cmd(),
    ) = run.port.confirmAccountRelease(ctx, identity, ids, commandId)

    /** Die Freigaben der Identität [identity] zu den Zielen [targets], je Ziel `null`, wo keine gilt. */
    fun releases(identity: UUID, targets: Collection<String>) =
        targets.associateWith { run.fixture.release(identity, it) }

    /** Alle Ziele, die ein Fall anlegt. */
    val allTargets = releasable + kept.keys + (3..9).map { "t-$it" }

    fun noRelease(what: String, identity: UUID = gone) {
        oracle(releases(identity, allTargets).values.all { it == null }) { "$what legt eine Freigabe an" }
    }

    /** Die Abweisung mit [code] ändert nichts. */
    fun refused(code: ErrorCode, what: String, identity: UUID = gone, call: () -> Any?) {
        expectCode(code, what, call)
        noRelease(what, identity)
    }

    /**
     * Die Abweisung nach SPEC-483 Nr. 9 b): Der Code `ACCOUNT_RELEASE_INVALID` fehlt in `ErrorCode`, der Fall verlangt
     * jede Abweisung, deren Code keiner der fünf in [OTHER_CODES] ist.
     */
    fun invalid(what: String, identity: UUID = gone, call: () -> Any?): BlfException {
        val failure = expectRejected(what, call)
        oracle(failure.code !in OTHER_CODES) {
            "$what endet mit ${failure.code}, erwartet die Abweisung nach SPEC-483 Nr. 9 b)"
        }
        noRelease(what, identity)
        return failure
    }
}

/** Die Szenarien von `releasableTargets` und `confirmAccountRelease` (SPEC-483 Nr. 9 und Nr. 10). */
internal object AccountReleaseScenarios {
    /** SPEC-483 Nr. 10, Nr. 9 b): genau die Ziele mit Grundlage, aufsteigend nach `targetId`, sonst leer. */
    fun lists(subject: ProvisioningOrderSubject) {
        val r = ReleaseRun(OrderRun(subject))
        val expected = listOf(
            ReleasableTarget("t-1", ReleaseBasis.REMOVED), ReleasableTarget("t-10", ReleaseBasis.REMOVED),
            ReleasableTarget("t-2", ReleaseBasis.NEVER_MANAGED),
        )
        oracle(r.list().targets == expected) { "releasableTargets: ${r.list()}, erwartet $expected" }
        val active = r.run.cast.member("active", "person-active")
        val left = uuid(0x990)
        r.run.fixture.identity(IdentitySeed(left, "person-left", assignable = false))
        val planned = uuid(0x992)
        r.run.fixture.identity(IdentitySeed(planned, "person-planned", everActive = false))
        for (id in listOf(active.identityId, left, planned)) {
            r.run.fixture.pair(id, "t-1", PairKind.REMOVED)
            r.run.fixture.pair(id, "t-2", PairKind.NEVER_MANAGED)
            oracle(r.list(id).targets.isEmpty()) { "releasableTargets einer Identität ohne DELETED: ${r.list(id)}" }
        }
        oracle(r.list(r.deletedWith("person-bare")).targets.isEmpty()) { "releasableTargets ohne Paar" }
        val other = r.deletedWith("person-other", "t-7" to PairKind.NEVER_MANAGED)
        val onlyOne = listOf(ReleasableTarget("t-7", ReleaseBasis.NEVER_MANAGED))
        oracle(r.list(other).targets == onlyOne) { "releasableTargets einer anderen Identität" }
        oracle(r.list().targets == expected) { "releasableTargets nennt Ziele einer anderen Identität" }
        r.noRelease("releasableTargets")
        listsUtf8(r)
    }

    /** SPEC-483 Nr. 10: Zielkennungen in aufsteigender UTF-8-Byteordnung. */
    private fun listsUtf8(r: ReleaseRun) {
        val supplementary = "u-\uD800\uDC00"
        val bmp = "u-\uE000"
        val identity = r.deletedWith("person-utf8", supplementary to PairKind.REMOVED, bmp to PairKind.NEVER_MANAGED)
        oracle(r.list(identity).targets.map { it.targetId } == listOf(bmp, supplementary)) {
            "releasableTargets ordnet die Kennungen nach UTF-8-Bytes"
        }
    }

    /** SPEC-483 Nr. 10: Berechtigung vor Existenz, Mandant B, keine entscheidende Handlung. */
    fun listPermission(subject: ProvisioningOrderSubject) {
        val r = ReleaseRun(OrderRun(subject))
        val denied = ErrorCode.ACCESS_DENIED
        val unknown = uuid(0x777)
        expectCode(denied, "releasableTargets ohne Berechtigung") { r.list(ctx = r.context()) }
        expectCode(denied, "releasableTargets mit den Berechtigungen der Aufträge") {
            r.list(ctx = r.context(ORDER_READ, ORDER_DECIDE))
        }
        expectCode(denied, "releasableTargets einer unbekannten Identität ohne Berechtigung") {
            r.list(unknown, r.context())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "releasableTargets einer unbekannten Identität") { r.list(unknown) }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "releasableTargets im Mandanten B") {
            r.list(ctx = r.context(RELEASE, tenant = TENANT_B))
        }
        expectCode(denied, "releasableTargets im Mandanten B ohne Berechtigung") {
            r.list(ctx = r.context(tenant = TENANT_B))
        }
        val expected = r.list().targets
        oracle(r.list(ctx = r.context(RELEASE, identified = false)).targets == expected) {
            "releasableTargets ohne Identität des Principals"
        }
        val service = r.run.cast.member("svc", "person-svc", IdentityKind.SERVICE)
        oracle(r.list(ctx = service.context(RELEASE)).targets == expected) { "releasableTargets einer Dienstidentität" }
        val own = r.deletedWith(r.run.caller.person, "t-3" to PairKind.NEVER_MANAGED)
        oracle(r.list(own).targets == listOf(ReleasableTarget("t-3", ReleaseBasis.NEVER_MANAGED))) {
            "releasableTargets der eigenen Person"
        }
        val caller = r.run.caller
        val actor = Actor(caller.issuer, caller.name)
        r.run.fixture.allow(actor, RELEASE, ResourceRef.Object(r.gone))
        oracle(r.list(ctx = caller.context()).targets == expected) {
            "objektbezogene Erlaubnis gibt die freigabefähigen Ziele frei"
        }
        expectCode(ErrorCode.ACCESS_DENIED, "releasableTargets mit eingeschränkter Erlaubnis bei unbekannter Kennung") {
            r.list(uuid(0x9ff), caller.context())
        }
    }

    /** SPEC-483 Nr. 9 d), e): je Ziel eine Freigabe mit Grundlage; Ziele, Aufträge und Paare bleiben. */
    fun effect(subject: ProvisioningOrderSubject) {
        val r = ReleaseRun(OrderRun(subject))
        val order = r.run.seed(target = "t-10", subject = r.gone)
        val other = r.deletedWith("person-other", "t-3" to PairKind.NEVER_MANAGED, "t-1" to PairKind.REMOVED)
        val observation = r.run.fixture as? ProvisioningReleaseObservation
        val before = observation?.let { releaseSnapshots(r, it) }.orEmpty()
        r.confirm(ids = r.releasable.reversed())
        for ((target, basis) in r.bases) {
            val record = r.run.fixture.release(r.gone, target)
            oracle(record == ReleaseRecord(basis, r.run.caller.name, FIXED_NOW)) { "Freigabe zu $target: $record" }
            observation?.let { seen ->
                val caller = r.run.caller
                val expected = ActorRecord(caller.issuer, caller.name, caller.identityId, caller.identityId)
                oracle(seen.confirmedBy(r.gone, target) == expected) { "gespeicherter ActorRecord zu $target" }
                oracle(before[target] != null && seen.releasePairSnapshot(r.gone, target) == before[target]) {
                    "confirmAccountRelease ändert Ziel-, Paar- oder Kontodaten zu $target"
                }
            }
        }
        oracle(r.list().targets.isEmpty()) { "wirksame Freigaben werden nicht erneut angeboten" }
        val first = r.releases(r.gone, r.releasable)
        expectRejected("Bestätigung der bereits freigegebenen Ziele mit anderer commandId") { r.confirm() }
        oracle(r.releases(r.gone, r.releasable) == first) { "die erneute Bestätigung überschreibt Freigaben" }
        oracle(r.releases(r.gone, r.kept.keys).values.all { it == null }) { "Freigabe zu einem Ziel, das nicht zählt" }
        r.run.unchanged("confirmAccountRelease", order)
        oracle(r.run.fixture.orderState(order.orderId) == QUARANTINED) { "confirmAccountRelease ändert einen Auftrag" }
        val unreleased = r.releases(other, listOf("t-3", "t-1")).values.all { it == null }
        oracle(unreleased) { "Freigabe zu einer anderen Identität mit einem Paar zu einem genannten Ziel" }
    }

    private fun releaseSnapshots(
        r: ReleaseRun,
        observation: ProvisioningReleaseObservation,
    ): Map<String, ReleasePairSnapshot?> {
        val snapshots = r.releasable.associateWith { observation.releasePairSnapshot(r.gone, it) }
        val managed = snapshots["t-10"]
        val account = managed?.account
        oracle(managed != null && account != null && account.externalId.isNotBlank() &&
            account.externalId == managed.pairExternalId && account.stableId == managed.pairStableId &&
            managed.everManaged) {
            "Aufbau: t-10 hat ein account mit der Kennung seines verwalteten Paars"
        }
        val neverManaged = snapshots["t-2"]
        oracle(neverManaged != null && neverManaged.targetBindingId != null && !neverManaged.everManaged &&
            neverManaged.account == null) { "Aufbau: t-2 hat eine Zielbindung und ein nie verwaltetes Paar" }
        return snapshots
    }

    /** SPEC-483 Nr. 9 b): `targetIds` nennt genau die Ziele; die Identität ist `DELETED`; vor der Bedingung. */
    fun invalid(subject: ProvisioningOrderSubject) {
        val r = ReleaseRun(OrderRun(subject))
        val all = r.releasable
        for (missing in all) r.invalid("confirmAccountRelease ohne $missing") { r.confirm(ids = all - missing) }
        for (extra in r.kept.keys + "t-nope") {
            r.invalid("confirmAccountRelease mit $extra") { r.confirm(ids = all + extra) }
        }
        r.invalid("confirmAccountRelease mit doppelt genannter Kennung") { r.confirm(ids = all + all.first()) }
        r.invalid("confirmAccountRelease ohne Ziel") { r.confirm(ids = emptyList()) }
        r.invalid("confirmAccountRelease allein mit einem bestätigten Ziel") { r.confirm(ids = listOf("x-confirmed")) }
        val bare = r.deletedWith("person-bare", "x-active" to PairKind.ACTIVE)
        r.invalid("confirmAccountRelease einer Identität ohne freigebbares Ziel", bare) {
            r.confirm(bare, emptyList())
        }
        val left = uuid(0x991)
        r.run.fixture.identity(IdentitySeed(left, "person-left", assignable = false))
        val active = r.run.cast.member("active", "person-active")
        val planned = uuid(0x992)
        r.run.fixture.identity(IdentitySeed(planned, "person-planned", everActive = false))
        for (id in listOf(active.identityId, left, planned)) {
            r.run.fixture.pair(id, "t-1", PairKind.REMOVED)
            r.run.fixture.pair(id, "t-2", PairKind.NEVER_MANAGED)
            r.invalid("confirmAccountRelease einer Identität, die nicht DELETED ist", id) {
                r.confirm(id, listOf("t-1", "t-2"))
            }
        }
        beforeCondition(r)
    }

    private fun beforeCondition(r: ReleaseRun) {
        val own = r.deletedWith(r.run.caller.person, "t-3" to PairKind.NEVER_MANAGED)
        r.invalid("confirmAccountRelease zur eigenen Person mit falschen Zielen", own) { r.confirm(own, emptyList()) }
        r.invalid("confirmAccountRelease ohne Identität mit falschen Zielen") {
            r.confirm(ids = emptyList(), ctx = r.allowed(identified = false))
        }
    }

    /** SPEC-483 Nr. 9 a), c): Berechtigung, Existenz, Bedingung, eigene Person nach `subjectPersonIds`. */
    fun conditionAndPerson(subject: ProvisioningOrderSubject) {
        val r = ReleaseRun(OrderRun(subject))
        permissionAndExistence(r)
        condition(r)
        ownPerson(r)
        personsOfTheOrders(r)
        checksScopedPermission(r)
    }

    private fun checksScopedPermission(r: ReleaseRun) {
        val caller = r.run.caller
        val actor = Actor(caller.issuer, caller.name)
        val target = "t-8"
        val identity = r.deletedWith("person-scoped-release", target to PairKind.REMOVED)
        r.run.fixture.allow(actor, RELEASE, ResourceRef.Object(identity))
        val scoped = caller.context()
        val unknown = uuid(0x9ff)
        val what = "confirmAccountRelease bei unbekannter Kennung mit beschränkter Erlaubnis"
        r.refused(ErrorCode.ACCESS_DENIED, what, unknown) { r.confirm(unknown, listOf(target), scoped) }
        r.confirm(identity, listOf(target), scoped)
        oracle(r.run.fixture.release(identity, target) != null) { "die objektbezogene Erlaubnis trägt die Freigabe" }
    }

    private fun permissionAndExistence(r: ReleaseRun) {
        val denied = ErrorCode.ACCESS_DENIED
        val unknown = uuid(0x777)
        r.refused(denied, "confirmAccountRelease ohne Berechtigung") { r.confirm(ctx = r.context()) }
        r.refused(denied, "confirmAccountRelease mit den Berechtigungen der Aufträge") {
            r.confirm(ctx = r.context(ORDER_READ, ORDER_DECIDE))
        }
        r.refused(denied, "confirmAccountRelease einer unbekannten Identität ohne Berechtigung") {
            r.confirm(unknown, ctx = r.context())
        }
        r.refused(ErrorCode.OBJECT_NOT_FOUND, "confirmAccountRelease einer unbekannten Identität") {
            r.confirm(unknown)
        }
        r.refused(ErrorCode.OBJECT_NOT_FOUND, "confirmAccountRelease im Mandanten B") {
            r.confirm(ctx = r.context(RELEASE, tenant = TENANT_B))
        }
        r.refused(denied, "confirmAccountRelease im Mandanten B ohne Berechtigung") {
            r.confirm(ctx = r.context(tenant = TENANT_B))
        }
        r.refused(denied, "confirmAccountRelease ohne Berechtigung und ohne Identität") {
            r.confirm(ctx = r.context(identified = false))
        }
    }

    private fun condition(r: ReleaseRun) {
        r.refused(ErrorCode.IDENTITY_CONTEXT_MISSING, "confirmAccountRelease ohne Identität des Principals") {
            r.confirm(ctx = r.context(RELEASE, identified = false))
        }
        val service = r.run.cast.member("svc", "person-svc", IdentityKind.SERVICE)
        val left = r.run.cast.member("left", "person-left")
        r.run.fixture.identity(IdentitySeed(left.identityId, left.person, assignable = false))
        val never = r.run.cast.member("never", "person-never")
        r.run.fixture.identity(IdentitySeed(never.identityId, never.person, everActive = false))
        for ((label, m) in listOf("der Art SERVICE" to service, "in DISABLED mit LEFT" to left,
            "die nie ACTIVE war" to never)) {
            r.refused(ErrorCode.ACCESS_DENIED, "confirmAccountRelease durch eine Identität $label") {
                r.confirm(ctx = m.context(RELEASE))
            }
        }
    }

    private fun ownPerson(r: ReleaseRun) {
        val own = r.deletedWith(r.run.caller.person, "t-3" to PairKind.NEVER_MANAGED)
        val twin = r.run.cast.member("caller-b", r.run.caller.person)
        val callers = listOf("derselbe Principal" to r.allowed(), "ein anderer Principal" to twin.context(RELEASE))
        for ((label, ctx) in callers) {
            r.refused(ErrorCode.FOUR_EYES_VIOLATION, "confirmAccountRelease zur eigenen Person: $label", own) {
                r.confirm(own, listOf("t-3"), ctx)
            }
        }
        val service = r.run.cast.member("svc-own", "person-svc-own", IdentityKind.SERVICE)
        val ofService = r.deletedWith(service.person, "t-4" to PairKind.NEVER_MANAGED)
        val what = "confirmAccountRelease zur eigenen Person durch eine Dienstidentität"
        r.refused(ErrorCode.ACCESS_DENIED, what, ofService) {
            r.confirm(ofService, listOf("t-4"), service.context(RELEASE))
        }
    }

    private fun personsOfTheOrders(r: ReleaseRun) {
        val own = r.run.caller.person
        val mine = r.deletedWith("person-d2")
        r.run.fixture.pair(mine, "t-5", PairKind.REMOVED, orderPersons = setOf(own))
        r.refused(ErrorCode.FOUR_EYES_VIOLATION, "confirmAccountRelease mit einem Auftrag zur eigenen Person", mine) {
            r.confirm(mine, listOf("t-5"))
        }
        r.confirm(mine, listOf("t-5"), r.run.cast.third.context(RELEASE))
        oracle(r.run.fixture.release(mine, "t-5")?.confirmedBy == r.run.cast.third.name) {
            "confirmAccountRelease einer anderen Person: ${r.run.fixture.release(mine, "t-5")}"
        }
        r.run.fixture.pair(r.gone, "x-confirmed", PairKind.CONFIRMED, orderPersons = setOf(own))
        r.confirm()
        oracle(r.releases(r.gone, r.releasable).values.all { it != null }) { "ein Auftrag eines nicht genannten Paars" }
    }

    /** SPEC-443 Nr. 1 bis 4 für `confirmAccountRelease`: Wiederholung, Inhalt, Berechtigung, Principal, Operation. */
    fun commandId(subject: ProvisioningOrderSubject) {
        val r = ReleaseRun(OrderRun(subject))
        val second = r.deletedWith("person-second", "t-5" to PairKind.REMOVED)
        r.confirm(commandId = "dup")
        val first = r.releases(r.gone, r.releasable)
        r.run.fixture.pair(r.gone, "t-10", PairKind.CONFIRMED)
        r.confirm(commandId = "dup")
        oracle(r.releases(r.gone, r.releasable) == first) { "die Wiederholung ändert die Freigaben" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "confirmAccountRelease mit umgestellter Liste") {
            r.confirm(ids = r.releasable.reversed(), commandId = "dup")
        }
        r.refused(ErrorCode.COMMAND_ID_CONFLICT, "confirmAccountRelease mit anderem Inhalt", second) {
            r.confirm(second, listOf("t-5"), commandId = "dup")
        }
        val without = r.context(ORDER_DECIDE)
        r.refused(ErrorCode.ACCESS_DENIED, "Wiederholung von confirmAccountRelease ohne Berechtigung", second) {
            r.confirm(ctx = without, commandId = "dup")
        }
        r.refused(ErrorCode.COMMAND_ID_CONFLICT, "confirmAccountRelease mit anderem Inhalt ohne Berechtigung", second) {
            r.confirm(second, listOf("t-5"), without, "dup")
        }
        otherScopes(r, second)
    }

    private fun otherScopes(r: ReleaseRun, second: UUID) {
        r.confirm(second, listOf("t-5"), r.run.cast.third.context(RELEASE), "dup")
        oracle(r.run.fixture.release(second, "t-5") != null) { "dieselbe commandId eines anderen Principals" }
        val third = r.deletedWith("person-third", "t-6" to PairKind.REMOVED)
        r.run.fixture.storedMapping("t-8")
        r.run.resume("t-8", commandId = "xop")
        r.confirm(third, listOf("t-6"), commandId = "xop")
        oracle(r.run.fixture.release(third, "t-6") != null) { "dieselbe commandId einer anderen Operation" }
        val last = r.deletedWith("person-last", "t-9" to PairKind.REMOVED)
        for (bad in listOf("", "a b", "x".repeat(129))) {
            val what = "confirmAccountRelease mit commandId der Länge ${bad.length}"
            r.refused(ErrorCode.SCHEMA_VALIDATION_FAILED, what, last) {
                r.confirm(last, listOf("t-9"), commandId = bad)
            }
        }
        for ((n, good) in listOf("x".repeat(128), "A-z_0.9:").withIndex()) {
            val id = r.deletedWith("person-good-$n", "t-9" to PairKind.REMOVED)
            r.confirm(id, listOf("t-9"), commandId = good)
            oracle(r.run.fixture.release(id, "t-9") != null) { "confirmAccountRelease mit gültiger commandId $n" }
        }
    }
}
