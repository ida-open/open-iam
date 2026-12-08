package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.OrderDecision
import io.github.pt9912.openiam.iam.api.OrderFilter
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.DISCARDED
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.PENDING
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.QUARANTINED
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.RECONCILING
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.VERIFIED
import io.github.pt9912.openiam.iam.api.ProvisioningOrderView
import java.time.Duration
import java.util.UUID

private const val READ = "provisioning.order.read"
private const val DECIDE = "provisioning.order.decide"

private const val NO_CODES = "ohne die Codes PROVISIONING_ORDER_STATE_INVALID und PROVISIONING_RESUME_REJECTED, die " +
    "ErrorCode nicht führt; ohne Audit (PROVISIONING_DECISION) und Ereignis"

private const val NO_RESUME = "ohne den Code PROVISIONING_RESUME_REJECTED beim überholten Auftrag, den " +
    "ErrorCode nicht führt; ohne Audit (PROVISIONING_DECISION)"

private const val NO_RELEASE = "ohne Audit (ACCOUNT_RELEASE)"

private const val NO_PLAIN = "ohne die Entscheidung ohne Identitätsverwaltung (SPEC-119 Nr. 3 b)) und ohne " +
    "Systemkontext (SPEC-382 Nr. 4)"

/** Szenarien für den Driving Port `ProvisioningOrderPort` (`portId` [PORT_ID]) nach SPEC-483 und SPEC-119 Nr. 3. */
object ProvisioningOrderContract {
    const val PORT_ID = "provisioning-order"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ProvisioningOrderSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, orderCases() + resumeCases() + releaseCases())

    /** Die Szenarien von `read`, `list` und `decide`. */
    private fun orderCases() = listOf(
        ContractCase("POR-SC-01", ::reads).partial(
            "ohne die Sicht auf Aufträge mit unbekanntem Ausgang und nextRunAt: der Aufbau kennt sie nicht; " +
                "ohne lastErrorCode; ohne die Policy auf Typebene bei gelöschtem Quellobjekt (SPEC-126)",
        ),
        ContractCase("POR-SC-02", ::filtersAndOrders),
        ContractCase("POR-SC-03", ::pagesTheList),
        ContractCase("POR-SC-04", ::decides).partial(
            "$NO_CODES; ohne die " +
                "Wirkung der Wiederaufnahme auf das Ziel (zuerst lesen, SPEC-119 Nr. 3), ohne die " +
                "Voraussetzungen von RENEW über das jüngste Paar hinaus (Quellobjekt, Ziel entfernt)",
        ),
        ContractCase("POR-SC-05", ::checksTheOrder).partial(
            "$NO_CODES; $NO_PLAIN; ohne den Code einer unbekannten Kennung mit Berechtigung bei decide, ohne die " +
                "Personen beim Anlegen (subjectPersonIds)",
        ),
        ContractCase("POR-SC-06", ::repeatsByCommandId).partial(
            "ohne die Geltung je Operation: allein decide ist gefahren; ohne die Bedingung nach SPEC-348 Nr. 2 " +
                "bei der Wiederholung und ohne Wiederholung nach einer Abweisung (SPEC-443 Nr. 4, 5)",
        ),
    )

    /** Die Szenarien von `resumeTarget`. */
    private fun resumeCases() = listOf(
        ContractCase("POR-SC-07", ResumeTargetScenarios::effect).partial(
            "$NO_RESUME; ohne die Wirkung auf das Ziel (zuerst lesen)",
        ),
        ContractCase("POR-SC-08", ResumeTargetScenarios::permission).partial(NO_RESUME),
        ContractCase("POR-SC-09", ResumeTargetScenarios::conditionAndPerson).partial(
            "$NO_RESUME; $NO_PLAIN; ohne die Personen beim Anlegen " +
                "(subjectPersonIds); „betrifft“ nach SPEC-119 Nr. 3 e) (auch Konto und Zuordnung, die der Auftrag " +
                "ändert, und das Paar) ist allein als Quellobjekt gefahren",
        ),
        ContractCase("POR-SC-10", ResumeTargetScenarios::commandId).partial(
            "ohne die Bedingung nach SPEC-348 Nr. 2 bei der Wiederholung und ohne Wiederholung nach einer " +
                "Abweisung (SPEC-443 Nr. 4, 5)",
        ),
    )

    /** Die Szenarien von `releasableTargets` und `confirmAccountRelease`. */
    private fun releaseCases() = listOf(
        ContractCase("POR-SC-11", AccountReleaseScenarios::lists).partial(
            "$NO_RELEASE; ohne ein Paar mit AccountCreation oder outcomeUnknown (SPEC-125 i) (3))",
        ),
        ContractCase("POR-SC-12", AccountReleaseScenarios::listPermission).partial(NO_RELEASE),
        ContractCase("POR-SC-13", partialWhen = { subject ->
            val base = "$NO_RELEASE; ohne removedVersion und Ende der Freigabe beim Übergang aus DELETED"
            val fields = "die Beobachtung der Zielbindung, Paarfelder und Felder des account"
            if (subject.fixture is ProvisioningReleaseObservation) {
                "$base; ohne übrige Werte der Zielkonfiguration und des Paars, account_of und erweiterte Attribute"
            } else {
                "$base; ohne vollständigen ActorRecord und ohne $fields"
            }
        }, body = AccountReleaseScenarios::effect),
        ContractCase("POR-SC-14", AccountReleaseScenarios::invalid).partial(
            "$NO_RELEASE; ohne den Code ACCOUNT_RELEASE_INVALID, den ErrorCode nicht führt: " +
                "der Fall prüft die Abweisung ohne Freigabe",
        ),
        ContractCase("POR-SC-15", AccountReleaseScenarios::conditionAndPerson).partial(
            "$NO_RELEASE; $NO_PLAIN; ohne die Personen eines früheren Verantwortlichen einer Dienstidentität " +
                "(identity_responsible)",
        ),
        ContractCase("POR-SC-16", AccountReleaseScenarios::commandId).partial(
            "$NO_RELEASE; ohne die Bedingung nach SPEC-348 Nr. 2 bei der Wiederholung und ohne Wiederholung " +
                "nach einer Abweisung (SPEC-443 Nr. 4, 5)",
        ),
    )


    /** SPEC-483 Nr. 1 bis 3: die Sicht; unbekannt, fremder Mandant und nicht erlaubt sind nicht unterscheidbar. */
    private fun reads(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        val first = run.seed(QUARANTINED, "t-1", reason = "RETRIES_EXHAUSTED")
        val second = run.seed(VERIFIED, "t-2", run.cast.third.identityId, reason = null, superseded = true,
            attempts = 2, readRetries = 1)
        oracle(first.state == QUARANTINED && first.lastReasonCode == "RETRIES_EXHAUSTED" && first.targetId == "t-1" &&
            first.version == 1L) {
            "Aufbau der Fixture: $first"
        }
        val observed = run.view(first.orderId)
        oracle(observed == first && observed.version == 1L) { "read: $observed, erwartet $first mit Version 1" }
        oracle(run.view(second.orderId) == second) { "read: ${run.view(second.orderId)}, erwartet $second" }
        val denied = ErrorCode.ACCESS_DENIED
        val hidden = run.seed(readable = false)
        expectCode(denied, "read ohne Berechtigung") { run.port.read(run.caller.context(), first.orderId) }
        expectCode(denied, "read mit der Berechtigung zum Entscheiden") {
            run.port.read(run.caller.context(DECIDE), first.orderId)
        }
        expectCode(denied, "read einer unbekannten Kennung ohne Berechtigung") {
            run.port.read(run.caller.context(), uuid(0x777))
        }
        expectCode(denied, "read einer unbekannten Kennung") { run.port.read(run.reading(), uuid(0x777)) }
        expectCode(denied, "read eines nicht erlaubten Auftrags") { run.port.read(run.reading(), hidden.orderId) }
        expectCode(denied, "read im Mandanten B") {
            run.port.read(run.caller.context(READ, ORDER_OBJECT_READ, tenant = TENANT_B), first.orderId)
        }
    }

    /** SPEC-483 Nr. 4: Filter gelten zugleich; Reihenfolge der Kennungen; nicht erlaubte fehlen. */
    private fun filtersAndOrders(subject: ProvisioningOrderSubject) {
        listsForTheSharedSourceType(OrderRun(subject))
        listsWithoutAnOrderForTheSourceType(OrderRun(subject))
        val run = OrderRun(subject)
        val other = run.cast.third.identityId
        val keys = listOf(UUID(0L, 9L), UUID(0L, -1L), UUID(-1L, 3L), UUID(Long.MIN_VALUE, 1L), UUID(0L, 2L))
        val a = run.seed(QUARANTINED, "t-1", id = keys[0])
        val b = run.seed(PENDING, "t-1", other, null, id = keys[1])
        val c = run.seed(QUARANTINED, "t-2", other, id = keys[2])
        val d = run.seed(QUARANTINED, "t-1", other, id = keys[3])
        val hidden = run.seed(QUARANTINED, "t-1", id = keys[4], readable = false)
        fun idsOf(filter: OrderFilter) = run.list(filter).items.map { it.orderId }
        fun sorted(vararg v: ProvisioningOrderView) = v.map { it.orderId }.sortedWith(UNSIGNED_ID_ORDER)
        val all = run.list()
        val unfiltered = all.items.map { it.orderId } == sorted(a, b, c, d)
        oracle(unfiltered && all.nextCursor == null && all.restrictedToReadable) { "list ohne Filter: $all" }
        oracle(idsOf(OrderFilter("t-1", null, null)) == sorted(a, b, d)) { "Filter targetId" }
        oracle(idsOf(OrderFilter(null, QUARANTINED, null)) == sorted(a, c, d)) { "Filter state" }
        oracle(idsOf(OrderFilter(null, null, other)) == sorted(b, c, d)) { "Filter subjectId" }
        oracle(idsOf(OrderFilter("t-1", QUARANTINED, null)) == sorted(a, d)) { "Filter targetId und state" }
        oracle(idsOf(OrderFilter("t-1", null, other)) == sorted(b, d)) { "Filter targetId und subjectId" }
        oracle(idsOf(OrderFilter(null, QUARANTINED, other)) == sorted(c, d)) { "Filter state und subjectId" }
        oracle(idsOf(OrderFilter("t-1", QUARANTINED, other)) == listOf(d.orderId)) { "Filter aller drei" }
        oracle(idsOf(OrderFilter("t-3", null, null)).isEmpty() && idsOf(OrderFilter(null, DISCARDED, null)).isEmpty()) {
            "Filter ohne Treffer"
        }
        val ofT2 = run.list(OrderFilter("t-2", null, null))
        oracle(ofT2.items.map { it.orderId } == listOf(c.orderId) && !ofT2.restrictedToReadable) {
            "restrictedToReadable ohne fehlenden Auftrag: $ofT2"
        }
        oracle(hidden.orderId !in idsOf(OrderFilter(null, null, null))) { "list nennt einen nicht erlaubten Auftrag" }
        expectCode(ErrorCode.ACCESS_DENIED, "list ohne Berechtigung") {
            run.port.list(run.caller.context(), OrderFilter(null, null, null), null, null)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "list mit der Berechtigung zum Entscheiden") {
            run.port.list(run.caller.context(DECIDE), OrderFilter(null, null, null), null, null)
        }
        val inB = run.port.list(
            run.caller.context(READ, ORDER_OBJECT_READ, tenant = TENANT_B), OrderFilter(null, null, null), null, null,
        )
        oracle(inB.items.isEmpty()) { "list im Mandanten B nennt Aufträge des Mandanten A: $inB" }
    }

    private fun listsForTheSharedSourceType(run: OrderRun) {
        val fixture = run.typeFixture()
        val member = run.cast.member("mixed-reader", "person-reader")
        val visible = run.cast.member("visible-source", "person-visible").identityId
        val hidden = uuid(0x73)
        val order = fixture.order(OrderSeed(uuid(0x71), "typed", visible, QUARANTINED), "identity")
        fixture.order(OrderSeed(uuid(0x72), "typed", hidden, QUARANTINED), "project")
        val actor = Actor(member.issuer, member.name)
        fixture.allow(actor, READ, ResourceRef.Object(visible))
        fixture.allow(actor, ORDER_OBJECT_READ, ResourceRef.Object(hidden))
        val filter = OrderFilter("typed", null, null)
        expectCode(ErrorCode.ACCESS_DENIED, "list mit Rechten an verschiedenen Quelltypen") {
            run.port.list(member.context(), filter, null, null)
        }
        fixture.allow(actor, ORDER_OBJECT_READ, ResourceRef.Object(visible))
        val page = run.port.list(member.context(), filter, null, null)
        oracle(page.items.map { it.orderId } == listOf(order.orderId) && page.restrictedToReadable) {
            "ANY_OF_TYPE am gemeinsamen Quelltyp und Objektfilter: $page"
        }
    }

    private fun listsWithoutAnOrderForTheSourceType(run: OrderRun) {
        val fixture = run.typeFixture()
        val orderReadable = uuid(0x74)
        val objectReadable = uuid(0x75)
        fixture.source(orderReadable, "project")
        fixture.source(objectReadable, "project")
        val caller = run.caller
        val actor = Actor(caller.issuer, caller.name)
        fixture.allow(actor, READ, ResourceRef.Object(orderReadable))
        fixture.allow(actor, ORDER_OBJECT_READ, ResourceRef.Object(objectReadable))
        val page = run.port.list(caller.context(), OrderFilter(null, null, null), null, null)
        oracle(page.items.isEmpty() && page.nextCursor == null && !page.restrictedToReadable) {
            "ANY_OF_TYPE mit den Rechten an verschiedenen Objekten desselben Quelltyps: $page"
        }
    }

    /** SPEC-483 Nr. 4, SPEC-288: `limit` zählt erlaubte Aufträge, `nextCursor` steht nur, wo ein erlaubter folgt. */
    private fun pagesTheList(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        val order = listOf(1L, 2L, 3L, 4L, 5L).map { UUID(0L, it) }
        val a = run.seed(id = order[0])
        run.seed(id = order[1], readable = false)
        val b = run.seed(id = order[2])
        val c = run.seed(id = order[3])
        run.seed(id = order[4], readable = false)
        val head = run.list(limit = 2)
        val firstTwo = head.items.map { it.orderId } == listOf(a.orderId, b.orderId)
        oracle(firstTwo && head.nextCursor == b.orderId.toString()) { "erste Seite, limit zählt erlaubte: $head" }
        oracle(head.restrictedToReadable) { "restrictedToReadable der Seite mit fehlendem Auftrag: $head" }
        val tail = run.list(cursor = head.nextCursor, limit = 2)
        val last = tail.items.map { it.orderId } == listOf(c.orderId)
        oracle(last && tail.nextCursor == null && tail.restrictedToReadable) {
            "zweite Seite, danach folgt nur ein nicht erlaubter: $tail"
        }
        checksListBeforeTheFilter(run)
        val exact = run.list(limit = 3)
        oracle(exact.items.size == 3 && exact.nextCursor == null) { "nextCursor bei genau limit erlaubten: $exact" }
        limitsTheList(run)
    }

    private fun checksListBeforeTheFilter(run: OrderRun) {
        val unknown = OrderFilter("absent-target", null, uuid(0x799))
        expectCode(ErrorCode.ACCESS_DENIED, "list prüft Berechtigung vor limit") {
            run.port.list(run.caller.context(), unknown, null, 0)
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list prüft limit vor der Filterauswertung") {
            run.list(unknown, limit = 0)
        }
        val empty = run.list(unknown, limit = 1)
        oracle(empty.items.isEmpty() && empty.nextCursor == null && !empty.restrictedToReadable) {
            "list liefert bei unbekannten Filterkennungen eine leere Seite: $empty"
        }
    }

    private fun limitsTheList(run: OrderRun) {
        repeat(DEFAULT_LIMIT + 5) { run.seed(target = "t-big", id = UUID(0x10L + it, 7L + 31 * it)) }
        val filter = OrderFilter("t-big", null, null)
        checksTheLimit("list von provisioning-order", DEFAULT_LIMIT + 5) { limit ->
            val page = run.list(filter, null, limit)
            page.items.size to (page.nextCursor != null)
        }
    }

    /** SPEC-483 Nr. 5, SPEC-119 Nr. 3: Wirkung von `RESUME`, `DISCARD`, `RENEW`; Berechtigung; Zustand. */
    private fun decides(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        val resumed = run.seed(attempts = 3, readRetries = 2)
        oracle(resumed.attempts == 3 && resumed.readRetries == 2) { "Aufbau der Fixture: $resumed" }
        run.decide(resumed, OrderDecision.RESUME)
        val after = run.view(resumed.orderId)
        oracle(after.state == RECONCILING && after.attempts == 0 && after.readRetries == 0 &&
            after.version == resumed.version + 1 && after.targetId == resumed.targetId &&
            after.subjectId == resumed.subjectId) { "RESUME: $after" }
        val discarded = run.seed(target = "t-2")
        run.decide(discarded, OrderDecision.DISCARD)
        val gone = run.view(discarded.orderId)
        oracle(gone.state == DISCARDED && gone.version == discarded.version + 1) { "DISCARD: $gone" }
        oracle(run.view(resumed.orderId) == after) { "DISCARD ändert einen anderen Auftrag" }
        val denied = ErrorCode.ACCESS_DENIED
        val kept = run.seed(target = "t-3")
        expectCode(denied, "decide einer unbekannten Kennung ohne Berechtigung") {
            run.port.decide(run.caller.context(READ), uuid(0x777), OrderDecision.RESUME, 1, run.cmd())
        }
        expectCode(denied, "decide ohne Berechtigung") {
            run.decide(kept, OrderDecision.RESUME, ctx = run.caller.context(READ))
        }
        expectCode(denied, "decide mit der Berechtigung zum Lesen") {
            run.decide(kept, OrderDecision.DISCARD, ctx = run.caller.context(READ))
        }
        oracle(run.view(kept.orderId) == kept) { "die Abweisungen ändern den Auftrag" }
        for (decision in listOf(OrderDecision.RESUME, OrderDecision.DISCARD)) {
            run.refused("$decision im Mandanten B", kept) {
                run.decide(kept, decision, ctx = run.caller.context(DECIDE, tenant = TENANT_B))
            }
        }
        decidesByState(run)
        renews(run)
    }

    /** `RESUME` und `DISCARD` allein aus `QUARANTINED`; `RENEW` allein aus `DISCARDED`; Auftrag mit Ursachencode. */
    private fun decidesByState(run: OrderRun) {
        for (state in listOf(PENDING, ProvisioningOrderState.IN_PROGRESS, ProvisioningOrderState.RETRYABLE,
            RECONCILING, VERIFIED, DISCARDED)) {
            val view = run.seed(state, "t-4", reason = null)
            for (decision in listOf(OrderDecision.RESUME, OrderDecision.DISCARD)) {
                run.refused("$decision eines Auftrags in $state", view) { run.decide(view, decision) }
            }
        }
        val quarantined = run.seed(QUARANTINED, "t-4")
        run.refused("RENEW eines Auftrags in QUARANTINED", quarantined) { run.decide(quarantined, OrderDecision.RENEW) }
        for (reason in listOf("PRIVILEGE_EXCEEDED", "SCOPE_VIOLATION")) {
            val barred = run.seed(QUARANTINED, "t-5", reason = reason)
            run.refused("RESUME mit dem Ursachencode $reason", barred) { run.decide(barred, OrderDecision.RESUME) }
            run.decide(barred, OrderDecision.DISCARD)
            oracle(run.view(barred.orderId).state == DISCARDED) { "DISCARD mit dem Ursachencode $reason" }
        }
        for (reason in listOf("VERIFICATION_MISMATCH", "MATCH_AMBIGUOUS", "CONNECTOR_PERMANENT_FAILURE")) {
            val open = run.seed(QUARANTINED, "t-8", reason = reason)
            run.decide(open, OrderDecision.RESUME)
            oracle(run.view(open.orderId).state == RECONCILING) { "RESUME mit dem Ursachencode $reason" }
        }
        val stale = run.seed(QUARANTINED, "t-5", superseded = true)
        run.refused("RESUME eines überholten Auftrags", stale) { run.decide(stale, OrderDecision.RESUME) }
        run.decide(stale, OrderDecision.DISCARD)
        oracle(run.view(stale.orderId).state == DISCARDED) { "DISCARD eines überholten Auftrags" }
    }

    /** SPEC-119 Nr. 3 f): `RENEW` stellt den jüngsten Auftrag seines Paars neu und legt einen in `PENDING` an. */
    private fun renews(run: OrderRun) {
        for (state in listOf(PENDING, ProvisioningOrderState.IN_PROGRESS, ProvisioningOrderState.RETRYABLE,
            RECONCILING, VERIFIED)) {
            val view = run.seed(state, "t-10", reason = null)
            run.refused("RENEW eines Auftrags in $state", view) { run.decide(view, OrderDecision.RENEW) }
        }
        val created = run.list(OrderFilter("t-10", PENDING, null)).items.size
        oracle(created == 1) { "RENEW aus einem anderen Zustand legt einen Auftrag an: $created" }
        val other = run.cast.third.identityId
        val older = run.seed(DISCARDED, "t-6", reason = null, createdAt = FIXED_NOW.minus(Duration.ofDays(3)))
        val newest = run.seed(DISCARDED, "t-6", reason = null, createdAt = FIXED_NOW.minus(Duration.ofDays(2)))
        run.refused("RENEW eines Auftrags, der nicht der jüngste seines Paars ist", older) {
            run.decide(older, OrderDecision.RENEW)
        }
        oracle(run.list(OrderFilter("t-6", PENDING, null)).items.isEmpty()) { "die Abweisung legt einen Auftrag an" }
        run.seed(DISCARDED, "t-6", other, null, createdAt = FIXED_NOW.minus(Duration.ofDays(1)))
        run.seed(DISCARDED, "t-11", reason = null, createdAt = FIXED_NOW.minus(Duration.ofDays(1)))
        run.decide(newest, OrderDecision.RENEW)
        val renewed = run.list(OrderFilter("t-6", PENDING, null)).items
        oracle(renewed.size == 1 && renewed[0].subjectId == newest.subjectId && renewed[0].attempts == 0 &&
            renewed[0].orderId != newest.orderId && renewed[0].version == 1L) { "RENEW: $renewed" }
        oracle(run.view(newest.orderId) == newest) { "RENEW ändert den verworfenen Auftrag" }
        val again = run.view(newest.orderId)
        run.refused("zweites RENEW desselben Auftrags", again) { run.decide(again, OrderDecision.RENEW) }
        oracle(run.list(OrderFilter("t-6", PENDING, null)).items.size == 1) { "das zweite RENEW legt einen Auftrag an" }
    }

    /** SPEC-483 Nr. 5: Berechtigung, Version, Zustand, dann Bedingung und eigene Person, zuletzt der Ursachencode. */
    private fun checksTheOrder(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        val order = run.seed()
        val conflict = ErrorCode.OBJECT_VERSION_CONFLICT
        expectCode(conflict, "decide mit falscher Version") { run.decide(order, OrderDecision.RESUME, version = 99) }
        expectCode(conflict, "decide mit falscher Version ohne Identität") {
            run.decide(order, OrderDecision.RESUME, ctx = run.caller.context(DECIDE, identified = false), version = 99)
        }
        val pending = run.seed(PENDING, "t-2", reason = null)
        val state = run.refused("RESUME eines Auftrags in PENDING ohne Identität", pending) {
            run.decide(pending, OrderDecision.RESUME, ctx = run.caller.context(DECIDE, identified = false))
        }
        oracle(state.code != ErrorCode.IDENTITY_CONTEXT_MISSING) { "der Zustand geht der Bedingung voraus" }
        val noIdentity = run.caller.context(DECIDE, identified = false)
        for (decision in listOf(OrderDecision.RESUME, OrderDecision.DISCARD)) {
            expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "$decision ohne Identität des Principals") {
                run.decide(order, decision, ctx = noIdentity)
            }
        }
        val blind = run.caller.context(identified = false)
        expectCode(ErrorCode.ACCESS_DENIED, "decide ohne Berechtigung und ohne Identität") {
            run.decide(order, OrderDecision.RESUME, ctx = blind)
        }
        checksDecisionPermissionOfTheOrder(run)
        conditions(run, order)
        ownPerson(run)
        ownServicePerson(run)
        conditionBeforePerson(run)
    }

    private fun checksDecisionPermissionOfTheOrder(run: OrderRun) {
        val noRight = run.seed(target = "t-8", decidable = false)
        expectCode(ErrorCode.ACCESS_DENIED, "decide ohne Erlaubnis am Auftrag vor der Version") {
            run.decide(noRight, OrderDecision.RESUME, version = -1)
        }
        run.unchanged("decide ohne Erlaubnis am Auftrag", noRight)
    }

    private fun ownServicePerson(run: OrderRun) {
        val service = run.cast.member("service-of-caller", run.caller.person, IdentityKind.SERVICE)
        val related = run.seed(target = "t-9", subject = service.identityId)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "decide über eine Dienstidentität der eigenen Person") {
            run.decide(related, OrderDecision.DISCARD)
        }
        run.unchanged("decide über eine Dienstidentität der eigenen Person", related)
    }

    private fun conditions(run: OrderRun, order: ProvisioningOrderView) {
        val service = run.cast.member("svc", "person-svc", IdentityKind.SERVICE)
        val left = run.cast.member("left", "person-left").also {
            run.fixture.identity(IdentitySeed(it.identityId, it.person, assignable = false))
        }
        val never = run.cast.member("never", "person-never").also {
            run.fixture.identity(IdentitySeed(it.identityId, it.person, everActive = false))
        }
        for ((label, m) in listOf("der Art SERVICE" to service, "in DISABLED mit LEFT" to left,
            "die nie ACTIVE war" to never)) {
            for (decision in listOf(OrderDecision.RESUME, OrderDecision.DISCARD)) {
                expectCode(ErrorCode.ACCESS_DENIED, "$decision durch eine Identität $label") {
                    run.decide(order, decision, ctx = m.context(DECIDE))
                }
            }
        }
        oracle(run.view(order.orderId) == order) { "die Abweisungen ändern den Auftrag" }
    }

    /** SPEC-119 Nr. 3 e): die eigene Person wird nach der Bedingung geprüft, auch bei fehlender Identität. */
    private fun conditionBeforePerson(run: OrderRun) {
        val service = run.cast.member("svc-own", "person-svc-own", IdentityKind.SERVICE)
        val own = run.seed(QUARANTINED, "t-12", subject = service.identityId)
        expectCode(ErrorCode.ACCESS_DENIED, "decide zur eigenen Identität der Art SERVICE") {
            run.decide(own, OrderDecision.RESUME, ctx = service.context(DECIDE))
        }
        val linked = run.seed(QUARANTINED, "t-12", subject = run.caller.identityId)
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "decide zur eigenen Identität ohne Identität im Kontext") {
            run.decide(linked, OrderDecision.RESUME, ctx = run.caller.context(DECIDE, identified = false))
        }
        oracle(run.view(own.orderId) == own && run.view(linked.orderId) == linked) { "die Abweisungen ändern Aufträge" }
    }

    /** SPEC-119 Nr. 3 e): kein Auftrag zur eigenen Person; die Prüfung geht dem Ursachencode voraus. */
    private fun ownPerson(run: OrderRun) {
        val own = run.seed(QUARANTINED, "t-7", subject = run.caller.identityId)
        val twin = Member("caller-twin", run.caller.identityId, run.caller.person)
        run.fixture.link(twin.actor, twin.identityId)
        for (decision in listOf(OrderDecision.RESUME, OrderDecision.DISCARD)) {
            expectCode(ErrorCode.FOUR_EYES_VIOLATION, "$decision eines Auftrags zur eigenen Person") {
                run.decide(own, decision)
            }
            expectCode(ErrorCode.FOUR_EYES_VIOLATION, "$decision zur Person durch einen anderen Principal") {
                run.decide(own, decision, ctx = twin.context(DECIDE))
            }
        }
        val barred = run.seed(QUARANTINED, "t-7", subject = run.caller.identityId, reason = "SCOPE_VIOLATION")
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "RESUME zur eigenen Person mit SCOPE_VIOLATION") {
            run.decide(barred, OrderDecision.RESUME)
        }
        oracle(run.view(own.orderId) == own && run.view(barred.orderId) == barred) { "die Abweisungen ändern Aufträge" }
        val foreign = run.seed(QUARANTINED, "t-7")
        run.decide(foreign, OrderDecision.RESUME)
        oracle(run.view(foreign.orderId).state == RECONCILING) { "RESUME eines Auftrags zu einer anderen Person" }
        resumesForUnlinkedPerson(run)
    }

    /** SPEC-348 Nr. 5, 6 und 13: Eine eigene PERSON-Kennung bleibt bei gleichem Fixture-Label getrennt. */
    private fun resumesForUnlinkedPerson(run: OrderRun) {
        val unlinked = run.cast.member("caller-unlinked", run.caller.person)
        val order = run.seed(QUARANTINED, "t-13", subject = unlinked.identityId)
        run.decide(order, OrderDecision.RESUME)
        val after = run.view(order.orderId)
        oracle(after.state == RECONCILING && after.version == order.version + 1) {
            "RESUME eines Auftrags für eine unabhängige PERSON-Kennung: $after"
        }
    }

    /** SPEC-443 Nr. 1 bis 4: Form, Wiederholung, anderer Inhalt, je Principal. */
    private fun repeatsByCommandId(subject: ProvisioningOrderSubject) {
        val run = OrderRun(subject)
        val order = run.seed()
        run.decide(order, OrderDecision.RESUME, commandId = "dup")
        val after = run.view(order.orderId)
        run.decide(order, OrderDecision.RESUME, commandId = "dup")
        oracle(run.view(order.orderId) == after) { "Wiederholung von decide wirkt erneut: ${run.view(order.orderId)}" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "decide mit anderem Inhalt") {
            run.decide(order, OrderDecision.DISCARD, commandId = "dup")
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "decide mit anderer Version") {
            run.decide(order, OrderDecision.RESUME, version = order.version + 5, commandId = "dup")
        }
        val without = run.caller.context(READ)
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von decide ohne Berechtigung") {
            run.decide(order, OrderDecision.RESUME, ctx = without, commandId = "dup")
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "decide mit anderem Inhalt ohne Berechtigung") {
            run.decide(order, OrderDecision.DISCARD, ctx = without, commandId = "dup")
        }
        val second = run.seed(target = "t-2")
        val other = run.cast.third.context(DECIDE)
        run.decide(second, OrderDecision.DISCARD, ctx = other, commandId = "dup")
        oracle(run.view(second.orderId).state == DISCARDED) { "dieselbe commandId eines anderen Principals" }
        val third = run.seed(target = "t-3")
        for (bad in listOf("", "a b", "x".repeat(129))) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "decide mit commandId der Länge ${bad.length}") {
                run.decide(third, OrderDecision.RESUME, commandId = bad)
            }
        }
        oracle(run.view(third.orderId) == third) { "die Abweisungen ändern den Auftrag" }
        for (good in listOf("x".repeat(128), "A-z_0.9:")) {
            val view = run.seed(target = "t-9")
            run.decide(view, OrderDecision.DISCARD, commandId = good)
        }
    }
}
