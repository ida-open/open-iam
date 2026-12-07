package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationJobFilter
import io.github.pt9912.openiam.blf.api.RecalculationJobPage
import io.github.pt9912.openiam.blf.api.RecalculationJobPort
import io.github.pt9912.openiam.blf.api.RecalculationJobView
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: Aufträge und Principals mit Rechten je
 * Objekt. [statusOf] nennt den Zustand nach SPEC-004 a) als Namen.
 */
interface RecalculationJobFixture {
    /** Legt den Auftrag im Mandanten an, wie die Neuberechnung ihn führt (SPEC-004). */
    fun seed(tenantId: TenantId, job: RecalculationJobView)

    /** Stellt die Initialisierung auf `READY` (wahr) oder davor (falsch). */
    fun setReady(ready: Boolean)

    /** Setzt den Zustand des Mandanten (SPEC-301 Nr. 1); ein nicht genannter Mandant ist `ACTIVE`. */
    fun setTenantState(tenantId: TenantId, state: TenantState)

    /** Zustand des Auftrags nach SPEC-004 a) als Name; `null` für einen Auftrag, den der Mandant nicht führt. */
    fun statusOf(tenantId: TenantId, jobId: UUID): String?

    /**
     * Ein Principal `(issuer, principalId)` des Mandanten mit `recalculation.resume` an den Objekten [resumeOn] und
     * `object.read` an den Objekten [readOn] (SPEC-489 Nr. 1).
     */
    fun principal(
        tenantId: TenantId,
        principalId: String,
        resumeOn: Set<UUID>,
        readOn: Set<UUID>,
        issuer: String = "contract-issuer",
    ): SecurityContext
}

/** Aufbau der Szenarien von `RecalculationJobPort`: der Driving Port und die Fixture dahinter. */
class RecalculationJobSubject(val port: RecalculationJobPort, val fixture: RecalculationJobFixture)

/**
 * Szenarien des Driving Ports `RecalculationJobPort` (SPEC-489 Nr. 1 bis Nr. 3, SPEC-443 Nr. 1 bis Nr. 5), soweit
 * sie am Port sichtbar sind; `portId` [PORT_ID]. Die Fixture-Kennung `RJP-SC-nn` zählt die Szenarien des Abschnitts.
 */
object RecalculationJobScenarios {
    const val PORT_ID = "recalculation-job"
    private const val MAX_LIMIT = 1000
    private const val DEFAULT_LIMIT = 100
    private const val MAX_COMMAND_ID = 128
    private const val SEEN = "ohne Audit-Ereignis, Metrik und Neuberechnung; die Berechtigung bei der Wiederholung " +
        "einer commandId (SPEC-443 Nr. 4) und POLICY_UNAVAILABLE, " +
        "POLICY_LIMIT_EXCEEDED und PERSISTENCE_UNAVAILABLE (SPEC-489 Nr. 4) bleiben ungeprüft"
    private val rule = RuleVersion("contract-package", "1")
    private val Q = RecalculationStatus.QUARANTINED
    private val P = RecalculationStatus.PENDING
    private val D = RecalculationStatus.DISCARDED
    private val unknownJob = UUID(0L, 777L)

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RecalculationJobSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("RJP-SC-01", SEEN, ::listsAscendingInPages),
        ContractCase("RJP-SC-02", SEEN, ::limitsThePage),
        ContractCase("RJP-SC-03", SEEN, ::appliesTheFilterAtOnce),
        ContractCase("RJP-SC-04", SEEN, ::omitsJobsThatAreNotAllowed),
        ContractCase("RJP-SC-05", SEEN, ::checksThePermissionBeforeTheState),
        ContractCase("RJP-SC-06", SEEN, ::treatsForeignAndUnknownJobsAlike),
        ContractCase("RJP-SC-07", SEEN, ::changesAQuarantinedJobOnly),
        ContractCase("RJP-SC-08", SEEN, ::repeatsByCommandId),
        ContractCase("RJP-SC-09", SEEN, ::checksTheFormOfTheCommandId),
        ContractCase("RJP-SC-10", SEEN, ::refusesBeforeReady),
        ContractCase("RJP-SC-11", SEEN, ::refusesInASuspendedTenant),
    )

    private fun objectId(number: Long) = UUID(0L, 1000L + number)

    private fun job(
        number: Long,
        objectNumber: Long,
        status: RecalculationStatus,
        attempts: Int = 0,
        jobId: UUID = UUID(0L, number),
    ) = RecalculationJobView(jobId, objectId(objectNumber), rule, status, attempts, null)

    private fun RecalculationJobSubject.seed(tenantId: TenantId, vararg jobs: RecalculationJobView) =
        jobs.forEach { fixture.seed(tenantId, it) }

    private fun RecalculationJobSubject.full(tenantId: TenantId = A, id: String = "operator"): SecurityContext {
        val objects = (0L..20L).map { objectId(it) }.toSet()
        return fixture.principal(tenantId, id, objects, objects)
    }

    private fun RecalculationJobSubject.pages(
        context: SecurityContext,
        limit: Int?,
        filter: RecalculationJobFilter = RecalculationJobFilter(),
    ): List<RecalculationJobPage> {
        val pages = ArrayList<RecalculationJobPage>()
        var cursor: String? = null
        do {
            val page = port.list(context, filter, cursor, limit)
            pages += page
            cursor = page.nextCursor
            oracle(pages.size <= MAX_LIMIT + 2) { "die Seiten von list enden nicht" }
        } while (cursor != null)
        return pages
    }

    /** `list` aufsteigend nach `jobId` (vorzeichenlos), Seiten mit `nextCursor` allein, solange ein weiterer folgt. */
    private fun listsAscendingInPages(subject: RecalculationJobSubject) = with(subject) {
        val high = job(0, 1, D, jobId = UUID(Long.MIN_VALUE, 1L))
        val jobs = listOf(job(1, 1, Q), job(2, 2, P, 1), job(3, 1, RecalculationStatus.COMPLETED), high)
        seed(A, jobs[3], jobs[1], jobs[0], jobs[2])
        seed(B, job(9, 1, D))
        val context = full()
        oracle(pages(context, 2).map { it.items } == listOf(jobs.take(2), jobs.drop(2))) {
            "list mit limit 2 bildet nicht die Seiten [1, 2] und [3, hohe Kennung] (vorzeichenlose Ordnung)"
        }
        oracle(pages(context, 4).map { it.items } == listOf(jobs)) {
            "list mit limit gleich der Zahl der Aufträge bildet nicht genau eine Seite ohne nextCursor"
        }
        oracle(pages(context, null).map { it.items } == listOf(jobs)) { "list ohne limit nennt nicht alle Aufträge" }
        oracle(pages(context, 1).map { it.items.size } == listOf(1, 1, 1, 1)) {
            "list mit limit 1 bildet nicht vier Seiten"
        }
        oracle(pages(context, 2).none { it.restrictedToReadable }) {
            "list meldet restrictedToReadable ohne fehlenden Auftrag"
        }
    }

    /** `limit` nach SPEC-288: 1 und 1000 gelten, 0, 1001 und -1 sind `SCHEMA_VALIDATION_FAILED`, Voreinstellung 100. */
    private fun limitsThePage(subject: RecalculationJobSubject) = with(subject) {
        seed(A, job(1, 1, Q), job(2, 1, P))
        val context = full()
        oracle(pages(context, 1).map { it.items.size } == listOf(1, 1)) { "list mit limit 1 bildet nicht zwei Seiten" }
        oracle(pages(context, MAX_LIMIT).single().items.size == 2) {
            "list mit limit $MAX_LIMIT weist ab oder verkürzt"
        }
        for (limit in listOf(0, MAX_LIMIT + 1, -1)) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list mit limit $limit") {
                port.list(context, RecalculationJobFilter(), null, limit)
            }
        }
        (3L..DEFAULT_LIMIT + 1L).forEach { seed(A, job(it, 1, P)) }
        oracle(pages(context, null).map { it.items.size } == listOf(DEFAULT_LIMIT, 1)) {
            "list ohne limit bildet nicht die Seiten zu 100 und 1 Auftrag (Voreinstellung 100, SPEC-288)"
        }
    }

    /** Alle genannten Angaben des Filters gelten zugleich. */
    private fun appliesTheFilterAtOnce(subject: RecalculationJobSubject) = with(subject) {
        val jobs = listOf(job(1, 1, Q), job(2, 1, P), job(3, 2, Q), job(4, 2, P))
        val discardedHere = job(5, 1, D)
        val discardedElsewhere = job(6, 2, D)
        seed(A, *jobs.toTypedArray(), discardedHere, discardedElsewhere)
        val context = full()
        fun items(filter: RecalculationJobFilter) = pages(context, null, filter).flatMap { it.items }
        fun ids(filter: RecalculationJobFilter) = items(filter).map { it.jobId }
        oracle(ids(RecalculationJobFilter(status = Q)) == listOf(jobs[0].jobId, jobs[2].jobId)) {
            "Filter status allein"
        }
        val atFirstObject = RecalculationJobFilter(objectId = objectId(1))
        oracle(items(atFirstObject) == listOf(jobs[0], jobs[1], discardedHere)) {
            "Filter objectId allein"
        }
        oracle(ids(RecalculationJobFilter(status = Q, objectId = objectId(2))) == listOf(jobs[2].jobId)) {
            "Filter status und objectId zugleich nennt nicht allein den Auftrag, der beides erfüllt"
        }
        val discarded = RecalculationJobFilter(status = D)
        oracle(items(discarded) == listOf(discardedHere, discardedElsewhere)) {
            "Filter DISCARDED nennt nicht alle und ausschließlich verworfene Aufträge"
        }
        oracle(items(atFirstObject.copy(status = D)) == listOf(discardedHere)) {
            "Filter DISCARDED und objectId nennt nicht ausschließlich verworfene Aufträge dieses Objekts"
        }
        oracle(ids(RecalculationJobFilter(status = RecalculationStatus.COMPLETED)).isEmpty()) {
            "Filter ohne Treffer nennt einen Auftrag"
        }
        appliesTenantAndRightsToDiscarded(discarded, discardedHere, discardedElsewhere)
    }

    /** Der explizite Statusfilter hält die Mandantengrenze und beide Rechte auch im kombinierten Filter. */
    private fun RecalculationJobSubject.appliesTenantAndRightsToDiscarded(
        filter: RecalculationJobFilter,
        allowed: RecalculationJobView,
        conditional: RecalculationJobView,
    ) {
        val foreign = job(7, 1, D)
        seed(B, foreign)
        val bothObjects = setOf(allowed.objectId, conditional.objectId)
        val firstObject = setOf(allowed.objectId)
        val contexts = listOf(
            fixture.principal(A, "resume-only-at-second", bothObjects, firstObject),
            fixture.principal(A, "read-only-at-second", firstObject, bothObjects),
        )
        for (context in contexts) {
            val all = port.list(context, filter, null, null)
            oracle(all.items == listOf(allowed) && all.restrictedToReadable) {
                "Filter DISCARDED lässt bei ${context.principalId} einen fremden oder nicht erlaubten Auftrag durch"
            }
            val own = port.list(context, filter.copy(objectId = allowed.objectId), null, null)
            oracle(own.items == listOf(allowed) && !own.restrictedToReadable) {
                "Filter DISCARDED und erlaubte objectId nennt nicht genau den zugehörigen Auftrag des Mandanten"
            }
            val denied = port.list(context, filter.copy(objectId = conditional.objectId), null, null)
            oracle(denied.items.isEmpty() && denied.restrictedToReadable) {
                "Filter DISCARDED und objectId lässt bei ${context.principalId} einen nicht erlaubten Auftrag durch"
            }
        }
        val inB = port.list(full(B), filter.copy(objectId = foreign.objectId), null, null)
        oracle(inB.items == listOf(foreign) && !inB.restrictedToReadable) {
            "Filter DISCARDED und objectId im anderen Mandanten findet dessen Auftrag nicht eindeutig"
        }
    }

    /**
     * Ein Auftrag ohne `recalculation.resume` oder ohne `object.read` am Objekt fehlt; `restrictedToReadable` ist
     * wahr; `nextCursor` steht allein, wenn ein weiterer erlaubter Auftrag folgt, und nennt keinen nicht erlaubten.
     */
    private fun omitsJobsThatAreNotAllowed(subject: RecalculationJobSubject) = with(subject) {
        val jobs = listOf(job(1, 2, D), job(2, 1, Q), job(3, 3, D), job(4, 1, P), job(5, 2, Q))
        seed(A, *jobs.toTypedArray())
        val context = fixture.principal(
            A, "partial", resumeOn = setOf(objectId(1), objectId(3)), readOn = setOf(objectId(1), objectId(2)),
        )
        val allowed = listOf(jobs[1], jobs[3])
        oracle(pages(context, 2).map { it.items } == listOf(allowed)) {
            "list nennt nicht genau die erlaubten Aufträge"
        }
        oracle(pages(context, 2).single().restrictedToReadable) {
            "list mit fehlenden Aufträgen meldet restrictedToReadable nicht"
        }
        val single = pages(context, 1)
        oracle(single.map { it.items } == listOf(listOf(allowed[0]), listOf(allowed[1]))) {
            "list mit limit 1 bildet nicht je eine Seite zu den erlaubten Aufträgen"
        }
        oracle(single.map { it.nextCursor != null } == listOf(true, false)) {
            "nextCursor steht nicht genau, wo ein weiterer erlaubter Auftrag folgt"
        }
        oracle(single.all { it.restrictedToReadable }) {
            "eine Seite, an der ein nicht erlaubter Auftrag fehlt, meldet es nicht"
        }
        val everything = pages(full(), null).single()
        oracle(everything.items == jobs && !everything.restrictedToReadable) {
            "list für einen Principal mit allen Rechten nennt nicht alle Aufträge ohne restrictedToReadable"
        }
    }

    /** Berechtigung vor Zustand: Ohne Recht ist auch ein Auftrag in `PENDING` `ACCESS_DENIED`, nie `STATE_INVALID`. */
    private fun checksThePermissionBeforeTheState(subject: RecalculationJobSubject) = with(subject) {
        val quarantined = job(1, 1, Q)
        val pending = job(2, 2, P)
        seed(A, quarantined, pending)
        fun someone(id: String, resumeOn: Set<UUID>, readOn: Set<UUID>) = fixture.principal(A, id, resumeOn, readOn)
        val denied = listOf(
            someone("outsider", emptySet(), emptySet()),
            someone("resume-only", setOf(objectId(1), objectId(2)), emptySet()),
            someone("read-only", emptySet(), setOf(objectId(1), objectId(2))),
            someone("elsewhere", setOf(objectId(3)), setOf(objectId(3))),
        )
        val calls = listOf<Pair<String, (SecurityContext, UUID, String) -> Unit>>(
            "resume" to port::resume, "discard" to port::discard,
        )
        for ((name, call) in calls) {
            for ((number, context) in denied.withIndex()) {
                for (target in listOf(quarantined, pending)) {
                    expectCode(ErrorCode.ACCESS_DENIED, "$name von ${target.jobId} durch ${context.principalId}") {
                        call(context, target.jobId, "$name-$number-${target.jobId.leastSignificantBits}")
                    }
                }
            }
            expectCode(ErrorCode.RECALCULATION_JOB_STATE_INVALID, "$name eines Auftrags in PENDING mit allen Rechten") {
                call(full(), pending.jobId, "$name-ok")
            }
        }
        val unchanged = fixture.statusOf(A, quarantined.jobId) == "QUARANTINED" &&
            fixture.statusOf(A, pending.jobId) == "PENDING"
        oracle(unchanged) { "ein abgewiesener Aufruf ändert einen Auftrag" }
    }

    /**
     * Eine unbekannte Kennung, die eines anderen Mandanten und ein nicht erlaubter Auftrag sind `ACCESS_DENIED` und
     * nicht unterscheidbar: auch die Meldung ist dieselbe.
     */
    private fun treatsForeignAndUnknownJobsAlike(subject: RecalculationJobSubject) = with(subject) {
        val own = job(1, 1, Q)
        val foreign = job(2, 1, Q)
        seed(A, own)
        seed(B, foreign)
        val context = full()
        for (target in listOf(unknownJob, foreign.jobId)) {
            expectCode(ErrorCode.ACCESS_DENIED, "resume von $target") {
                port.resume(context, target, "resume-$target")
            }
            expectCode(ErrorCode.ACCESS_DENIED, "discard von $target") {
                port.discard(context, target, "discard-$target")
            }
        }
        val outsider = fixture.principal(A, "outsider", emptySet(), emptySet())
        val messages = listOf(unknownJob to context, foreign.jobId to context, own.jobId to outsider).map { (id, who) ->
            runCatching { port.resume(who, id, "message-$id") }.exceptionOrNull()?.message
        }
        oracle(messages.toSet().size == 1) {
            "die Meldungen für unbekannt, fremd und nicht erlaubt unterscheiden sich: $messages"
        }
        oracle(fixture.statusOf(B, foreign.jobId) == "QUARANTINED") { "der Aufruf in A ändert den Auftrag von B" }
        oracle(pages(context, null).flatMap { it.items } == listOf(own)) { "list in A nennt den Auftrag von B" }
        val inB = full(B)
        expectCode(ErrorCode.ACCESS_DENIED, "resume des Auftrags von A in B") {
            port.resume(inB, own.jobId, "resume-in-b")
        }
    }

    /** Allein `QUARANTINED` ist wiederaufnehmbar und verwerfbar; ein verworfener Auftrag bleibt es. */
    private fun changesAQuarantinedJobOnly(subject: RecalculationJobSubject) = with(subject) {
        val resumable = job(1, 1, Q, attempts = 5)
        val discardable = job(2, 1, Q, attempts = 5)
        val others = listOf(
            job(3, 1, P), job(4, 1, RecalculationStatus.IN_PROGRESS), job(5, 1, RecalculationStatus.COMPLETED),
        )
        seed(A, resumable, discardable, *others.toTypedArray())
        val context = full()
        port.resume(context, resumable.jobId, "resume-1")
        val after = pages(context, null).flatMap { it.items }.single { it.jobId == resumable.jobId }
        oracle(after.status == P && after.attempts == 0) {
            "resume nimmt den Auftrag nicht als PENDING mit attempts 0 wieder auf: $after"
        }
        expectCode(ErrorCode.RECALCULATION_JOB_STATE_INVALID, "resume eines wiederaufgenommenen Auftrags") {
            port.resume(context, resumable.jobId, "resume-2")
        }
        for (target in others) {
            expectCode(ErrorCode.RECALCULATION_JOB_STATE_INVALID, "resume von ${target.status}") {
                port.resume(context, target.jobId, "resume-${target.jobId}")
            }
            expectCode(ErrorCode.RECALCULATION_JOB_STATE_INVALID, "discard von ${target.status}") {
                port.discard(context, target.jobId, "discard-${target.jobId}")
            }
            oracle(fixture.statusOf(A, target.jobId) == target.status.name) {
                "die Abweisung ändert den Auftrag in ${target.status}"
            }
        }
        port.discard(context, discardable.jobId, "discard-1")
        oracle(fixture.statusOf(A, discardable.jobId) == D.name) {
            "discard setzt den Auftrag nicht auf DISCARDED"
        }
        val discarded = pages(context, null).flatMap { it.items }.singleOrNull { it.jobId == discardable.jobId }
        oracle(discarded?.status == D) { "list liefert den verworfenen Auftrag nicht mit status DISCARDED" }
        expectCode(ErrorCode.RECALCULATION_JOB_STATE_INVALID, "resume eines verworfenen Auftrags") {
            port.resume(context, discardable.jobId, "resume-3")
        }
        expectCode(ErrorCode.RECALCULATION_JOB_STATE_INVALID, "discard eines verworfenen Auftrags") {
            port.discard(context, discardable.jobId, "discard-2")
        }
        oracle(fixture.statusOf(A, discardable.jobId) == "DISCARDED") { "ein verworfener Auftrag ändert den Zustand" }
    }

    /**
     * Dieselbe `commandId` mit gleichem Inhalt liefert nach Erfolg das erste Ergebnis, mit anderem Inhalt
     * `COMMAND_ID_CONFLICT`; ein Fehler wird nicht aufgezeichnet; je Operation und Principal gilt sie unabhängig.
     */
    private fun repeatsByCommandId(subject: RecalculationJobSubject) = with(subject) {
        seed(A, job(1, 1, Q), job(2, 1, Q), job(3, 1, Q), job(4, 1, Q), job(5, 1, Q))
        seed(B, job(6, 1, Q))
        val context = full()
        port.resume(context, UUID(0L, 1L), "same.id")
        port.resume(context, UUID(0L, 1L), "same.id")
        oracle(fixture.statusOf(A, UUID(0L, 1L)) == "PENDING") { "die Wiederholung von resume ändert den Auftrag" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "resume mit derselben commandId für einen anderen Auftrag") {
            port.resume(context, UUID(0L, 2L), "same.id")
        }
        oracle(fixture.statusOf(A, UUID(0L, 2L)) == "QUARANTINED") {
            "resume mit COMMAND_ID_CONFLICT ändert den Auftrag"
        }
        port.discard(context, UUID(0L, 2L), "same.id")
        oracle(fixture.statusOf(A, UUID(0L, 2L)) == "DISCARDED") {
            "dieselbe commandId gilt für discard nicht unabhängig von resume"
        }
        port.resume(full(id = "other-operator"), UUID(0L, 3L), "same.id")
        oracle(fixture.statusOf(A, UUID(0L, 3L)) == "PENDING") {
            "dieselbe commandId eines anderen Principals ist nicht unabhängig"
        }
        val objects = (0L..20L).map { objectId(it) }.toSet()
        port.resume(fixture.principal(A, "operator", objects, objects, "other-issuer"), UUID(0L, 5L), "same.id")
        oracle(fixture.statusOf(A, UUID(0L, 5L)) == "PENDING") {
            "dieselbe commandId derselben principalId eines anderen Ausstellers ist nicht unabhängig"
        }
        port.resume(full(B), UUID(0L, 6L), "same.id")
        oracle(fixture.statusOf(B, UUID(0L, 6L)) == "PENDING") {
            "dieselbe commandId in einem anderen Mandanten ist nicht unabhängig"
        }
        val outsider = fixture.principal(A, "late-operator", emptySet(), emptySet())
        expectCode(ErrorCode.ACCESS_DENIED, "resume ohne Recht") { port.resume(outsider, UUID(0L, 4L), "later.id") }
        port.resume(full(id = "late-operator"), UUID(0L, 4L), "later.id")
        oracle(fixture.statusOf(A, UUID(0L, 4L)) == "PENDING") {
            "die commandId eines abgewiesenen Aufrufs ist für den Principal mit Recht nicht verwendbar"
        }
    }

    /** `commandId` hat 1 bis 128 Zeichen `[A-Za-z0-9_.:-]`, sonst `SCHEMA_VALIDATION_FAILED` ohne Wirkung. */
    private fun checksTheFormOfTheCommandId(subject: RecalculationJobSubject) = with(subject) {
        seed(A, job(1, 1, Q), job(2, 1, Q))
        val context = full()
        val invalid = listOf("", "a".repeat(MAX_COMMAND_ID + 1), "a b", "a/b", "ä", "a;b")
        for (commandId in invalid) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "resume mit commandId '${commandId.take(8)}…'") {
                port.resume(context, UUID(0L, 1L), commandId)
            }
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "discard mit commandId '${commandId.take(8)}…'") {
                port.discard(context, UUID(0L, 1L), commandId)
            }
        }
        oracle(fixture.statusOf(A, UUID(0L, 1L)) == "QUARANTINED") {
            "eine commandId falscher Form ändert den Auftrag"
        }
        port.resume(context, UUID(0L, 1L), "a".repeat(MAX_COMMAND_ID))
        port.discard(context, UUID(0L, 2L), "A0_.:-")
        oracle(fixture.statusOf(A, UUID(0L, 1L)) == "PENDING" && fixture.statusOf(A, UUID(0L, 2L)) == "DISCARDED") {
            "eine commandId mit 128 Zeichen oder aus allen erlaubten Zeichenarten wird abgewiesen"
        }
        seed(A, job(3, 1, Q))
        port.resume(context, UUID(0L, 3L), "x")
        oracle(fixture.statusOf(A, UUID(0L, 3L)) == "PENDING") { "eine commandId mit einem Zeichen wird abgewiesen" }
    }

    /** Vor `READY` ist jeder Aufruf `NOT_INITIALIZED`, vor Berechtigung und Auftrag (SPEC-428 Nr. 2). */
    private fun refusesBeforeReady(subject: RecalculationJobSubject) = with(subject) {
        seed(A, job(1, 1, Q))
        val outsider = fixture.principal(A, "outsider", emptySet(), emptySet())
        fixture.setReady(false)
        for (context in listOf(full(), outsider)) {
            expectCode(ErrorCode.NOT_INITIALIZED, "list vor READY") {
                port.list(context, RecalculationJobFilter(), null, null)
            }
            expectCode(ErrorCode.NOT_INITIALIZED, "resume vor READY") { port.resume(context, UUID(0L, 1L), "c-1") }
            expectCode(ErrorCode.NOT_INITIALIZED, "discard eines unbekannten Auftrags vor READY") {
                port.discard(context, unknownJob, "c-2")
            }
        }
        oracle(fixture.statusOf(A, UUID(0L, 1L)) == "QUARANTINED") { "ein Aufruf vor READY ändert den Auftrag" }
        fixture.setReady(true)
        port.resume(full(), UUID(0L, 1L), "c-1")
        oracle(fixture.statusOf(A, UUID(0L, 1L)) == "PENDING") { "resume nach READY wirkt nicht" }
    }

    /**
     * In `SUSPENDED` und `DELETION_PENDING` ist jeder Aufruf `TENANT_SUSPENDED`, auch `list`, vor der Berechtigung; in
     * `DELETED` ist er `TENANT_UNKNOWN` (SPEC-301 Nr. 6, SPEC-300 Nr. 3).
     */
    private fun refusesInASuspendedTenant(subject: RecalculationJobSubject) = with(subject) {
        seed(A, job(1, 1, Q))
        val outsider = fixture.principal(A, "outsider", emptySet(), emptySet())
        val states = mapOf(
            TenantState.SUSPENDED to ErrorCode.TENANT_SUSPENDED,
            TenantState.DELETION_PENDING to ErrorCode.TENANT_SUSPENDED,
            TenantState.DELETED to ErrorCode.TENANT_UNKNOWN,
        )
        for ((state, code) in states) {
            fixture.setTenantState(A, state)
            for (context in listOf(full(), outsider)) {
                expectCode(code, "list im Zustand $state") { port.list(context, RecalculationJobFilter(), null, null) }
                expectCode(code, "resume im Zustand $state") { port.resume(context, UUID(0L, 1L), "c-$state") }
                expectCode(code, "discard im Zustand $state") { port.discard(context, UUID(0L, 1L), "d-$state") }
            }
        }
        oracle(fixture.statusOf(A, UUID(0L, 1L)) == "QUARANTINED") {
            "ein Aufruf im gesperrten Mandanten ändert den Auftrag"
        }
        fixture.setTenantState(A, TenantState.ACTIVE)
        port.resume(full(), UUID(0L, 1L), "c-active")
        oracle(fixture.statusOf(A, UUID(0L, 1L)) == "PENDING") { "resume im entsperrten Mandanten wirkt nicht" }
    }
}
