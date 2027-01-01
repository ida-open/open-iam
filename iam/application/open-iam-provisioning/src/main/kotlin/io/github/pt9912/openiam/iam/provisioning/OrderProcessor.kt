package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.TenantRun
import io.github.pt9912.openiam.blf.model.WorkFailure
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.api.WriteDecision
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.random.Random

/**
 * Bearbeitung fälliger Aufträge eines Mandanten (SPEC-119 Nr. 3, SPEC-094) gegen die Bindungen dieses Mandanten
 * (SPEC-453 Nr. 1): übernehmen, Istzustand lesen, bei Abweichung
 * `apply` mit derselben Command-ID, danach erneut lesen; `VERIFIED` erst nach dem Lesen ohne Differenz. Jeder Übergang
 * wird per Compare-and-Set auf `leaseVersion` und `version` geschrieben; scheitert er, verwirft der Lauf sein Ergebnis.
 * Aufrufe des Ziels liegen außerhalb jeder Transaktion. Jede ändernde Transaktion läuft über [OrderTransactions] und
 * sperrt nach dem Rechtezähler den Mandantensatz, das `account`, das Paar, den Auftrag und den Nachweis der Anlage
 * in dieser Folge (SPEC-386 Nr. 6, SPEC-301 Nr. 6 a)). Aufträge eines Paars laufen in der Reihenfolge ihrer
 * `desiredVersion`; ein überholter Auftrag geht ohne weiteren schreibenden Aufruf nach `DISCARDED`. Ein Aufruf von
 * `runDue` bearbeitet höchstens [groupSize] Aufträge (SPEC-531 Nr. 1); vor jedem schreibenden Aufruf gilt die Lease
 * noch mindestens das Schreibbudget aus den Zeitgrenzen der Bindung und wird verlängert (SPEC-119 Nr. 3). Mit
 * `VERIFIED` schreibt der Übergang in derselben Transaktion das Objekt `account` (SPEC-253 Nr. 10 c)) und führt die
 * Kennung des Paars nach; die externe Kennung für den nächsten Versuch liest der Auftrag aus dem Paar, nie aus dem
 * `account` (SPEC-365 Nr. 3 d)). Jeder Ausgang eines Auftrags steht in derselben
 * Transaktion als Ereignis in der Kette des Mandanten ([OrderWriter]). `Verification.assignments` führt allein gelesene
 * Zuordnungen der Positivliste; ob eine dazugehört, entscheidet `ProvisioningTarget.sameGrant`, auch für die Prüfung
 * vor dem Aufruf. Ein Objekt, das das Abgleichsmerkmal findet, ist verwaltet, wenn sein Kennzeichen dem gespeicherten
 * Nachweis der Anlage gleicht (SPEC-365 Nr. 2 b)); sonst endet der Auftrag mit `SCOPE_VIOLATION`. Bei einem Ziel mit
 * Sichtbarkeitsfenster liest ein Auftrag mit gesendetem schreibendem Aufruf bis zum Ende des Fensters nur und ruft
 * nicht erneut (SPEC-138 Nr. 5).
 * Ausnehmungen (SPEC-365 Nr. 2 a) und f) bis h)) prüft er vor der Übergabe der Zielvorgabe und in jedem `beforeWrite`:
 * An einem Objekt, das zur Kennung des Paars gehört, führt er bei ungeklärter Prüfung und bei einem Treffer allein über
 * den Abgleichswert allein die Entzüge aus; ein Treffer der Kennung hält jedes Schreiben auf. Ohne [lookupKeys] ist ein
 * Vergleich, der einen Suchschlüssel braucht, nicht ausführbar.
 * Grenze: Eine Erstübernahme und eine bestätigte Zuordnung führt er nicht; jeder andere Fund über das Abgleichsmerkmal
 * endet mit `SCOPE_VIOLATION` (SPEC-365 Nr. 2 e)), gleich welchen Ausgang die Prüfung hat.
 */
class OrderProcessor(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    objects: ObjectStore,
    relations: RelationStore,
    bindings: List<ProvisioningTargetBinding>,
    private val clock: Clock,
    audit: AuditWriter,
    private val tenants: TenantRegistry,
    counters: CounterStore,
    private val groupSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE,
    private val random: Random = Random.Default,
    private val log: System.Logger = System.getLogger("open-iam.provisioning"),
    ids: () -> UUID = UUID::randomUUID,
    transactionAttempts: Int,
    standCauses: StandCauseStore? = null,
    lookupKeys: LookupKeyProvider? = null,
    observability: ObservabilityPort? = null,
) : IamBackgroundWorkPort {
    private val frameworkLog = FrameworkLog(observability, clock, OrderProcessor::class.java.name)
    private val barrier = ActivityBarrier(frameworkLog)
    private val tenantRun = TenantRun(frameworkLog, clock, "iam.work.tenant.failed")

    /** Verwendet die Standardanzahl lokaler Transaktionsausführungen nach SPEC-445. */
    constructor(
        unitOfWork: UnitOfWork, records: RecordStore, objects: ObjectStore, relations: RelationStore,
        bindings: List<ProvisioningTargetBinding>, clock: Clock, audit: AuditWriter, tenants: TenantRegistry,
        counters: CounterStore, groupSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE, random: Random = Random.Default,
        log: System.Logger = System.getLogger("open-iam.provisioning"), ids: () -> UUID = UUID::randomUUID,
        standCauses: StandCauseStore? = null, lookupKeys: LookupKeyProvider? = null,
        observability: ObservabilityPort? = null,
    ) : this(unitOfWork, records, objects, relations, bindings, clock, audit, tenants, counters, groupSize, random, log,
        ids, TRANSACTION_MAX_ATTEMPTS, standCauses, lookupKeys, observability)

    private val bindings = bindings.associateBy { it.tenantId to it.targetId }
    private val transactions = OrderTransactions(unitOfWork, counters, tenants, clock, transactionAttempts)
    private val orders = OrderWriter(records, audit, clock, ids)
    private val accounts = Accounts(objects, relations, records, clock, standCauses)
    private val exemptions = ExemptionGuard(unitOfWork, records, lookupKeys)
    private val references = AccountReferences(lookupKeys)

    init {
        require(groupSize >= 1) { "Gruppengröße mindestens 1" }
    }

    /**
     * `PROVISIONING_ORDER` mit `TENANT` und `ALL_TENANTS` (SPEC-531, SPEC-486 Nr. 1); jede Arbeit der übrigen Module
     * und `INSTALLATION` ist `SCHEMA_VALIDATION_FAILED`. Auch die vier eigenen Arbeiten `TARGET_DERIVATION`,
     * `INVENTORY_RUN`, `DRIFT_CHECK` und `EXEMPTION_EXPIRY` führt diese Umsetzung nicht (Träger `wave-005-iam`); sie
     * lehnt sie mit demselben Code ab. `TENANT_UNKNOWN` für einen Mandanten, den es nicht gibt oder in `DELETED`; ein
     * gesperrter Mandant und einer in `DELETION_PENDING` sind kein Fehler, `processed` ist dort 0 (SPEC-301 Nr. 6 a)).
     */
    override fun runDue(work: IamBackgroundWork, scope: WorkScope): WorkResult {
        barrier.check(work.name, scope)
        if (work != IamBackgroundWork.PROVISIONING_ORDER) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        }
        return when (scope) {
            is WorkScope.Tenant -> tenantRun.one("PROVISIONING_ORDER", scope.tenantId) {
                runTenant(it, unknownIsError = true)
            }
            WorkScope.AllTenants -> allTenants()
            WorkScope.Installation ->
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
    }

    /** SPEC-486 Nr. 1 a) und b): je Mandant eine Gruppe, aufsteigend; ein Ausfall hält die übrigen nicht auf. */
    private fun allTenants(): WorkResult {
        val listed = persistence {
            unitOfWork.execute(TransactionScope.Installation) { tx -> tenants.list(tx, TenantState.ACTIVE) }
        }
        return tenantRun.all("PROVISIONING_ORDER", listed.map { it.tenantId }) { tenantId ->
            runTenant(tenantId, unknownIsError = false)
        }
    }

    private fun runTenant(tenantId: TenantId, unknownIsError: Boolean): WorkResult {
        val now = clock.now()
        val due = persistence {
            unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
                val tenant = tenants.find(tx, tenantId, LockMode.SHARED)
                if (tenant == null || tenant.state == TenantState.DELETED) {
                    if (unknownIsError) throw BlfException(ErrorCode.TENANT_UNKNOWN) else return@execute emptyList()
                }
                if (tenant.state != TenantState.ACTIVE) return@execute emptyList()
                OrderStateMachine.DUE_STATES.flatMap { state ->
                    records.find(
                        tx,
                        tenantId,
                        ProvisioningRecords.ORDER_TABLE,
                        RecordQuery(
                            index = ProvisioningRecords.DUE_INDEX,
                            equals = listOf(TypedValue.Text(state.name)),
                            to = Bound(RecordValue.DateTime(now), inclusive = true),
                            limit = groupSize,
                        ),
                    ).records
                }.map { ProvisioningRecords.order(tenantId, it) }.sortedBy { it.nextRunAt }.take(groupSize)
            }
        }
        val processed = due.count { process(it) }
        return WorkResult(processed, more = due.size == groupSize)
    }

    private fun <T> persistence(block: () -> T): T = try {
        block()
    } catch (failure: TransactionFailed) {
        throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private fun process(candidate: ProvisioningOrder): Boolean {
        val claimed = try {
            claim(candidate)
        } catch (failure: TransactionFailed) {
            null
        } ?: return false
        WorkFailure.counted {
            val binding = bindings[claimed.order.tenantId to claimed.order.targetId]
            if (binding == null) releaseUnbound(claimed.order) else Attempt(claimed, binding).run()
        }
        return true
    }

    /**
     * Der Mandant bindet das Ziel des Auftrags nicht (SPEC-357 Nr. 5): Der Auftrag ist ohne Zielwirkung `RETRYABLE` mit
     * dem Backoff `PROVISIONING_BACKOFF`, zählt gegen `PROVISIONING_MAX_READ_RETRIES` und nicht als Versuch (SPEC-139,
     * SPEC-210); kein Aufruf des Ziels. Das Log nennt Mandant und Ziel.
     */
    private fun releaseUnbound(order: ProvisioningOrder) {
        log.log(
            System.Logger.Level.WARNING,
            "Auftrag ${order.orderId} im Mandanten ${order.tenantId.value}: Ziel ${order.targetId} ist nicht gebunden",
        )
        try {
            transactions.changing(order.tenantId) { tx, now, _ ->
                val failure = ConnectorFailure(ErrorClass.RETRYABLE)
                orders.write(tx, order.tenantId, order, OrderStateMachine.readFailed(order, failure, now, random))
            }
        } catch (failure: TransactionFailed) {
            return
        }
    }

    /**
     * Übernahme in eigener Transaktion; `null`, wenn der Auftrag nicht mehr fällig ist, wartet oder verworfen wurde
     * oder der Mandant nicht mehr `ACTIVE` ist (SPEC-301 Nr. 6 a)). Der geteilt gesperrte Mandantensatz hält eine
     * Sperre des Mandanten auf, bis die Übernahme festgeschrieben ist.
     */
    private fun claim(candidate: ProvisioningOrder): Claimed? =
        transactions.changing(candidate.tenantId) { tx, now, tenant ->
            val tenantId = candidate.tenantId
            val locked = records.get(
                tx,
                tenantId,
                ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.pairKey(candidate.targetId, candidate.subjectId),
                LockMode.SHARED,
            )
                ?.let(ProvisioningRecords::pair)
            val order = records.get(
                tx,
                tenantId,
                ProvisioningRecords.ORDER_TABLE,
                ProvisioningRecords.orderKey(candidate.orderId),
                LockMode.EXCLUSIVE,
            )
                ?.let { ProvisioningRecords.order(tenantId, it) }
                ?.takeIf { OrderStateMachine.isDue(it, now) }
                ?: return@changing null
            val pair = locked ?: error("Auftrag ohne Paar")
            if (
                pair.desiredVersion > order.desiredVersion &&
                !order.outcomeUnknown &&
                order.state != OrderState.RECONCILING
            ) {
                orders.write(tx, tenantId, order, OrderStateMachine.discard(order))
                return@changing null
            }
            if (earlierOpen(tx, order)) return@changing null
            val next = OrderStateMachine.claim(order, now, tenant.locks)
            if (!orders.write(tx, tenantId, order, next)) return@changing null
            if (next.state == OrderState.QUARANTINED) {
                null
            } else {
                Claimed(
                    next,
                    pair.externalId,
                    pair.stableId,
                    accounts.evidence(tx, tenantId, order.targetId, order.subjectId),
                )
            }
        }

    private fun earlierOpen(tx: Transaction, order: ProvisioningOrder): Boolean {
        var version = order.desiredVersion - 1
        while (version >= 1) {
            val id = ProvisioningOrder.orderId(ProvisioningOrder.commandId(order.targetId, order.subjectId, version))
            val earlier = records.get(
                tx,
                order.tenantId,
                ProvisioningRecords.ORDER_TABLE,
                ProvisioningRecords.orderKey(id),
                LockMode.NONE,
            )
                ?.let { ProvisioningRecords.order(order.tenantId, it) }
            if (earlier != null && earlier.state == OrderState.VERIFIED) return false
            if (earlier != null && !earlier.state.terminalForPair) return true
            version--
        }
        return false
    }

    private data class Claimed(
        val order: ProvisioningOrder,
        val pairExternalId: String?,
        val pairStableId: String?,
        val evidence: CreationEvidence,
    )

    /** Der Grund, aus dem ein Auftrag allein seine Entzüge ausführt; [byExemption] nach SPEC-365 Nr. 2 h). */
    private class Blocked(val failure: ConnectorFailure, val byExemption: Boolean)

    /**
     * Ein Übergang aus dem geltenden Stand und dem Zeitpunkt nach der Sperre des Rechtezählers; `null` von [next]
     * schreibt nichts und lässt die Lease bestehen. [verifies] kennzeichnet den Übergang nach `VERIFIED`.
     */
    private class Transition(
        val verifies: Boolean = false,
        val next: (ProvisioningOrder, Instant) -> ProvisioningOrder?,
    )

    /** Der vorbereitete Suchwert eines ersetzten Kontos; [value] fehlt ohne lesbaren Suchschlüssel. */
    private class AccountReference(val value: String?)

    /** Das Objekt des laufenden `apply`, bei einer Anlage `null`, und ob seine Vorgabe allein Entzüge nennt. */
    private class Writing(val match: ObservedObject?, val revocationsOnly: Boolean)

    /** Ein Versuch eines übernommenen Auftrags; [current] ist der zuletzt geschriebene Stand. */
    private inner class Attempt(
        private val claimed: Claimed,
        private val binding: ProvisioningTargetBinding,
    ) : ApplySession {
        private var current = claimed.order
        private val desired = checkNotNull(claimed.order.desired) { "offener Auftrag ohne Zielvorgabe" }
        private val ref = binding.ref()
        private var evidence = claimed.evidence
        private val known get() = current.externalId ?: claimed.pairExternalId ?: evidence.deliveredId
        private val creations get() = evidence.proofs
        private val activationPending get() = true.takeIf { evidence.activationPending }
        private var writeSent = false
        private var lost = false

        /** Die gelieferte Kennung, die beim anlegenden Aufruf schon eingetragen war. */
        private var deliveredBefore: String? = null

        /** Das Schreiben, das [beforeWrite] prüft, und die Prüfung, an der es endete. */
        private var writing: Writing? = null
        private var stoppedBy: ExemptionVerdict? = null

        /** Das verschwundene Konto, das der Übergang nach `VERIFIED` meldet. */
        private var missing: MissingAccount? = null

        fun run() {
            refreshEvidence()
            val state = read(desired) ?: return
            val failure = state.failure
            if (failure != null) return finish(readFailed(failure))
            val match = state.matches.singleOrNull()
            if (match != null && !holdActivation(match)) return
            if (superseded()) return finish(settleSuperseded(match))
            if (state.matches.size > 1)
                return finish(quarantine(OrderStateMachine.MATCH_AMBIGUOUS, null))
            val other = match != null && !managed(match)
            if ((match == null || other) && vanished()) return endVanished(match)
            if (other) return finish(if (waitsForVisibility()) visibilityWait() else scopeViolation())
            plan(match)
        }

        /** Die Antwort einer Anlage trifft auch nach der Übernahme ein (SPEC-365 Nr. 3 a)). */
        private fun refreshEvidence() {
            evidence = transactions.reading(current.tenantId) { tx ->
                accounts.evidence(tx, current.tenantId, current.targetId, current.subjectId)
            }
        }

        /**
         * Der Sollzustand verlangt kein Konto, und das Paar führt eines; ohne Treffer zu dessen Kennung ist es
         * verschwunden (SPEC-450 Nr. 2 g) (1)).
         */
        private fun vanished(): Boolean =
            claimed.pairExternalId != null && desired.state in setOf(TargetObjectState.DISABLED,
                TargetObjectState.DELETED)

        /**
         * Der Auftrag endet ohne Schreiben `VERIFIED`, gleich was die Ausnehmungsprüfung über das andere Objekt [other]
         * sagt, und meldet das verschwundene Konto; bei `DELETED` allein, wenn [other] an seiner Stelle liegt. Die
         * Suchwerte entstehen vor der Transaktion.
         */
        private fun endVanished(other: ObservedObject?) {
            if (other != null || desired.state == TargetObjectState.DISABLED) {
                val ids = listOfNotNull(claimed.pairExternalId, other?.externalId)
                val refs = references.of(current.tenantId, current.targetId, ids)
                missing = MissingAccount(other != null, refs?.first(), if (other == null) null else refs?.last())
            }
            finish(verified(null))
        }

        /** Entscheidet nach dem Lesen, ob der Auftrag verifiziert, wartet, abgewiesen wird oder `apply` ruft. */
        private fun plan(match: ObservedObject?) {
            val forbidden = desired.assignments.orEmpty().filter { !inPositiveList(it) }
            val blocked = blockedReason(forbidden)?.let {
                Blocked(ConnectorFailure(ErrorClass.PERMANENT, it), byExemption = false)
            }
            if (match == null) planCreation(blocked) else planManaged(match, blocked)
        }

        /** Ohne Objekt im Ziel: verifiziert, wenn der Sollzustand keines verlangt, sonst die Anlage. */
        private fun planCreation(blocked: Blocked?) {
            if (blocked == null && !DesiredStateRecorder.needsAccount(ref.mapping, desired))
                return finish(verified(null))
            if (waitsForVisibility()) return finish(visibilityWait())
            if (blocked != null) return finish(settle(blocked.failure))
            val failure = verdict(null).failure
            if (failure != null) return finish(settle(failure))
            execute(desired, match = null, blocked = null)
        }

        /**
         * Ein Objekt des Paars; [static] ist ein Grund des Auftrags selbst und geht dem der Ausnehmung vor. Der
         * unbekannte Ausgang eines gesendeten Aufrufs geht beiden vor: Zeigt das Lesen den Sollzustand, ist der Auftrag
         * verifiziert; weicht es im offenen Sichtbarkeitsfenster ab, wartet er (SPEC-365 Nr. 2, SPEC-138 Nr. 5).
         */
        private fun planManaged(match: ObservedObject, static: Blocked?) {
            val reached = match.differences.isEmpty()
            if (reached && static == null && current.outcomeUnknown) return finish(verified(match))
            if (!reached && waitsForVisibility()) return finish(visibilityWait())
            val verdict = verdict(match)
            verdict.managedFailure?.let { failure -> return finish(settle(failure)) }
            val blocked = static ?: verdict.failure?.let { Blocked(it, byExemption = true) }
            if (static == null && reached) return finish(verified(match))
            val goal = if (blocked == null) desired
                else Revocations.goal(permitted(), match, ref.mapping, binding.target::sameGrant)
            if (blocked != null && !Revocations.pending(goal, match)) return finish(settle(blocked.failure))
            execute(goal, match, blocked)
        }

        /** Die Ausnehmungsprüfung am geltenden Bestand für [match], ohne Objekt mit dem Abgleichswert der Vorgabe. */
        private fun verdict(match: ObservedObject?): ExemptionVerdict = exemptions.verdict(
            current,
            ExemptionSubject(
                listOfNotNull(match?.externalId, current.externalId, claimed.pairExternalId, evidence.deliveredId)
                .toSet(),
                if (match == null) desired.matchValue else match.matchValue,
                match?.matchValueUndetermined == true,
            ),
        ) { value ->
            val mapping = ref.mapping.objects.firstOrNull { it.sourceTypeId == current.subjectTypeId }
            try {
                if (mapping == null) ExemptionGuard.NO_MAPPING else binding.target.matchKey(ref, mapping, value)
            } catch (failure: Exception) {
                targetThrew(failure)
                MatchKeyResult.Unavailable(ConnectorFailure(ErrorClass.RETRYABLE))
            }
        }

        /**
         * Der Grund, aus dem der Auftrag nach den verlangten Entzügen endet: eine verlangte Zuordnung außerhalb der
         * Positivliste (SPEC-137 Nr. 8) oder ein Sollzustand `ACTIVE`, dessen Abgleichsmerkmal keinen Wert hat
         * (SPEC-340 Nr. 7 d)); sonst `null`.
         */
        private fun blockedReason(forbidden: List<*>): String? = when {
            forbidden.isNotEmpty() -> OrderStateMachine.PRIVILEGE_EXCEEDED
            desired.matchValue == null && desired.state == TargetObjectState.ACTIVE ->
                OrderStateMachine.MAPPING_VIOLATION
            else -> null
        }

        /**
         * Ruft `apply` mit [goal]; [blocked] ist der Grund, aus dem [goal] allein die Entzüge nennt, nach dem Lesen
         * danach endet der Auftrag mit ihm.
         */
        private fun execute(goal: TargetObject, match: ObservedObject?, blocked: Blocked?) {
            if (current.attempts >= ProvisioningLimits.MAX_ATTEMPTS && !current.retryAfterSuspension) {
                return finish(mismatch(readable = true))
            }
            writing = Writing(match, revocationsOnly = blocked != null)
            val command = ProvisioningCommand(
                current.commandId,
                current.correlationId,
                ref,
                goal.copy(externalId = match?.externalId, creation = creations, activationPending = activationPending),
            )
            val revoking = match != null &&
                Revocations.pending(Revocations.goal(permitted(), match, ref.mapping, binding.target::sameGrant), match)
            val result = try {
                binding.target.apply(command, this)
            } catch (failure: Exception) {
                targetThrew(failure)
                val errorClass = if (writeSent) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE
                ProvisioningResult(ProvisioningResult.Outcome.FAILED, failure = ConnectorFailure(errorClass))
            }
            if (lost) return
            if (writeSent) openVisibilityWindow()
            when (result.outcome) {
                ProvisioningResult.Outcome.STOPPED -> finish(stopped(match))
                ProvisioningResult.Outcome.ALREADY_PRESENT -> alreadyPresent(goal)
                ProvisioningResult.Outcome.FAILED -> settleFailed(goal, match, result, revoking)
                ProvisioningResult.Outcome.ACCEPTED ->
                    verify(
                        goal.copy(
                            externalId = result.externalId ?: current.externalId ?: match?.externalId,
                            creation = creations,
                        ),
                        blocked,
                    )
            }
        }

        /**
         * `apply` endete mit `STOPPED`. Hielt die Ausnehmungsprüfung den ersten schreibenden Aufruf auf und lässt sie
         * auch Entzüge nicht zu, endet der Auftrag mit ihrem Grund; sonst liest der nächste Versuch zuerst und
         * entscheidet neu (SPEC-365 Nr. 2 h)).
         */
        private fun stopped(match: ObservedObject?): Transition {
            val failure = stoppedBy?.takeUnless { writeSent }
                ?.let { if (match == null) it.failure else it.managedFailure }
            return if (failure != null) settle(failure)
                else Transition { order, now -> OrderStateMachine.stopped(order, now) }
        }

        /** `apply` endete mit `FAILED` ([result]); [revoking] sagt, ob der Auftrag einen Entzug verlangt. */
        private fun settleFailed(
            goal: TargetObject,
            match: ObservedObject?,
            result: ProvisioningResult,
            revoking: Boolean,
        ) {
            val failure = result.failure ?: ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN)
            if (revoking && writeSent && failure.errorClass == ErrorClass.PERMANENT) {
                readBeforeEnd(
                    goal.copy(externalId = current.externalId ?: match?.externalId, creation = creations),
                    failure,
                    result.rejectedRevocations,
                )
            } else {
                finish(settle(failure))
            }
        }

        /**
         * Ein dauerhaft abgewiesener Teil eines `apply`, das Entzüge sendete, beendet den Auftrag erst nach einem Lesen
         * (SPEC-137 Nr. 11 c)): Ein dauerhaft gescheitertes Lesen beendet ihn mit dessen Grund, ein vorübergehend
         * gescheitertes oder ohne Treffer hält ihn offen; ein Lesen mit einem Treffer wertet [afterRead] nach der Liste
         * [rejected] der abgewiesenen Entzüge. Das Lesen zählt als Versuch des Auftrags, nicht gegen
         * `PROVISIONING_MAX_READ_RETRIES` (SPEC-210).
         */
        private fun readBeforeEnd(
            goal: TargetObject,
            rejection: ConnectorFailure,
            rejected: List<RejectedRevocation>?,
        ) {
            val state = read(goal) ?: return
            val failure = state.failure
            val match = state.matches.singleOrNull()
            finish(
                when {
                    failure != null && failure.errorClass == ErrorClass.OUTCOME_UNKNOWN ->
                        unsettled(failure.copy(errorClass = ErrorClass.RETRYABLE))
                    failure != null -> unsettled(failure)
                    state.matches.isEmpty() -> unsettled(ConnectorFailure(ErrorClass.RETRYABLE))
                    match == null -> unsettled(ConnectorFailure(ErrorClass.AMBIGUOUS))
                    else -> afterRead(match, rejection, rejected)
                },
            )
        }

        /** Übergang nach `apply` mit gesendetem schreibendem Aufruf und dem Fehler [failure]. */
        private fun unsettled(failure: ConnectorFailure) = Transition { order, now ->
            OrderStateMachine.applyFailed(order, failure, writeSent = true, now, random)
        }

        /**
         * Das Lesen zeigt genau ein Objekt (SPEC-137 Nr. 11 c) (3)). Ohne Angabe des Ziels ([rejected] ist `null`)
         * endet der Auftrag mit dem Grund [rejection]. Mit Angabe hält ein Entzug, den das Lesen noch zeigt und der
         * nicht abgewiesen ist, den Auftrag offen: im laufenden Sichtbarkeitsfenster ohne neuen Versuch bis zu dessen
         * Ende, sonst als Versuch `RETRYABLE`. Sonst endet er mit dem `reasonCode` der ersten Abweisung, bei leerer
         * Liste mit dem von [rejection].
         */
        private fun afterRead(
            match: ObservedObject,
            rejection: ConnectorFailure,
            rejected: List<RejectedRevocation>?,
        ): Transition =
            when {
                rejected == null -> unsettled(rejection)
                Revocations.outstanding(match, rejected, binding.target::sameGrant).isEmpty() ->
                    unsettled(rejection.copy(reasonCode = rejected.firstOrNull()?.reasonCode ?: rejection.reasonCode))
                waitsForVisibility() -> visibilityWait()
                else -> unsettled(ConnectorFailure(ErrorClass.RETRYABLE))
            }

        /**
         * Das Ziel meldet, ein Objekt bestehe schon (SPEC-139): Ist es nachweislich vom Paar angelegt, liest der
         * nächste Lauf es mit seiner Kennung, sonst endet der Auftrag mit `SCOPE_VIOLATION` (SPEC-365 Nr. 2).
         */
        private fun alreadyPresent(goal: TargetObject) {
            val state = read(goal.copy(creation = creations)) ?: return
            val match = state.matches.singleOrNull()
            if (match != null && !holdActivation(match)) return
            if (match != null && managed(match)) {
                finish(mismatch(readable = true))
            } else {
                finish(scopeViolation())
            }
        }

        /**
         * Liest nach `ACCEPTED`, nach Entzügen neben einer Ausnehmung mit dem ganzen Sollzustand, und wertet den
         * Treffer mit [found]. Scheitert das Lesen dauerhaft, endet der Auftrag mit dessen `reasonCode` (SPEC-139),
         * sonst gilt der Zustand als nicht lesbar.
         */
        private fun verify(goal: TargetObject, blocked: Blocked?) {
            val state =
                read(if (blocked?.byExemption == true) desired.copy(externalId = goal.externalId) else goal)
                    ?: return
            val match = state.matches.singleOrNull()
            val failure = state.failure
            when {
                failure != null && failure.errorClass == ErrorClass.PERMANENT ->
                    finish(readFailed(failure))
                failure != null -> finish(mismatch(readable = false, failure.retryAfter))
                match != null && markerMissing(match) -> finish(
                    quarantine(
                        OrderStateMachine.TARGET_DEFINITION_MISSING,
                        OrderStateMachine.CONNECTOR_PERMANENT_FAILURE,
                    ),
                )
                match != null && match.foundBy == FoundBy.EXTERNAL_ID -> finish(found(goal, match, blocked))
                else -> finish(mismatch(readable = true))
            }
        }

        /**
         * Ohne Differenz `VERIFIED`, neben einem Grund des Auftrags selbst dieser. Neben einer Ausnehmung endet der
         * Auftrag mit ihrem Grund, sobald kein Entzug mehr aussteht (SPEC-365 Nr. 2 h)).
         */
        private fun found(goal: TargetObject, match: ObservedObject, blocked: Blocked?): Transition {
            val byExemption = blocked?.byExemption == true
            val complete = match.differences.isEmpty()
            return when {
                complete && (blocked == null || byExemption) -> verified(match)
                blocked != null && (complete || byExemption && !Revocations.pending(goal, match)) ->
                    settle(blocked.failure)
                else -> mismatch(readable = true)
            }
        }

        /**
         * Zeigt das Lesen nach einer beantworteten Anlage dieses Auftrags (die Kennung kam mit `recordDelivered`) das
         * Kennzeichen nicht, fehlt dem Ziel das Feld dafür (SPEC-365 Nr. 3 c)).
         */
        private fun markerMissing(match: ObservedObject): Boolean =
            current.externalId != null && creations.isNotEmpty() && creations.none { it.marker == match.marker }

        /**
         * Ein Objekt, das das Abgleichsmerkmal findet, ist verwaltet, wenn sein Kennzeichen dem Nachweis der Anlage
         * oder seine Kennung der gelieferten gleicht. Eines zur Kennung des Paars ist es nicht, wenn das Paar eine
         * andere `stableId` führt (SPEC-365 Nr. 2 f) (1)).
         */
        private fun managed(match: ObservedObject): Boolean {
            if (match.foundBy != FoundBy.MATCH_VALUE && !otherStableId(match) || created(match)) return true
            refreshEvidence()
            return created(match)
        }

        private fun created(match: ObservedObject): Boolean =
            match.externalId == evidence.deliveredId && !otherStableId(match) ||
                match.marker != null && creations.any { it.marker == match.marker }

        /**
         * Weist erst das Kennzeichen die Anlage nach, hält der Versuch an Active Directory `activationPending` vor
         * jedem weiteren schreibenden Aufruf und vor dem Ende des Auftrags fest (SPEC-319 Nr. 6); falsch, wenn die
         * Lease verloren ist. Ein Objekt zur Kennung des Paars weist nicht erst das Kennzeichen nach.
         */
        private fun holdActivation(match: ObservedObject): Boolean {
            val byMarker = match.marker != null && creations.any { it.marker == match.marker } &&
                match.externalId != claimed.pairExternalId
            if (!byMarker || evidence.activationPending ||
                binding.target.targetType != Accounts.ACTIVE_DIRECTORY) return true
            if (!whileLeased { tx, pair -> accounts.foundByMarker(tx, current, pair) }) return false
            refreshEvidence()
            return true
        }

        /**
         * Schreibt in einer Transaktion, die nach dem Paar den Auftrag sperrt und seine `leaseVersion` prüft; falsch
         * und ohne Wirkung, wenn sie fehlt. [write] erhält das gesperrte Paar.
         */
        private fun whileLeased(write: (Transaction, TargetPair?) -> Unit): Boolean {
            val held = !lost && transactions.changing(current.tenantId) { tx, _, _ ->
                val pair = accounts.lockPair(tx, current)
                (orders.leased(tx, current) != null).also { if (it) write(tx, pair) }
            } == true
            if (!held) lost = true
            return held
        }

        private fun otherStableId(match: ObservedObject): Boolean =
            claimed.pairStableId != null && match.externalId == claimed.pairExternalId &&
                match.stableId != claimed.pairStableId

        private fun scopeViolation() = settle(ExemptionVerdict.EXEMPTED)

        private fun readFailed(failure: ConnectorFailure) = Transition { order, now ->
            OrderStateMachine.readFailed(order, failure, now, random)
        }

        private fun mismatch(readable: Boolean, retryAfter: Duration? = null) = Transition { order, now ->
            OrderStateMachine.mismatch(order, readable, now, random, retryAfter)
        }

        private fun quarantine(reasonCode: String, errorCode: String?) = Transition { order, _ ->
            OrderStateMachine.quarantine(order, reasonCode, errorCode)
        }

        /**
         * Der Auftrag endet mit dem dauerhaften Grund des Teils, der unterbleibt (Rechtegrenze SPEC-137 Nr. 8,
         * Abgleichsmerkmal ohne Wert SPEC-340 Nr. 7 d), Ausnehmung SPEC-365 Nr. 2); ein vorübergehender zählt ohne
         * schreibenden Aufruf als Lesen, sonst als Versuch (SPEC-239 Nr. 2 c)).
         */
        private fun settle(failure: ConnectorFailure) = Transition { order, now ->
            OrderStateMachine.applyFailed(order, failure, writeSent, now, random)
        }

        /** Der Zeitpunkt der Verifikation ist der der Auswertung des Lesens, vor der Transaktion. */
        private fun verified(match: ObservedObject?): Transition {
            val verification = Verification(
                clock.now(),
                match?.externalId,
                match?.assignments.orEmpty().filter(::inPositiveList),
                match?.state,
                match?.stableId,
            )
            return Transition(verifies = true) { order, _ -> OrderStateMachine.verified(order, verification) }
        }

        /**
         * Die Zuordnung gehört zur Positivliste der Abbildung nach den Vergleichsregeln des Ziels (SPEC-452 Nr. 2 e)).
         */
        private fun inPositiveList(grant: TargetGrant): Boolean =
            ref.mapping.positiveList.any { binding.target.sameGrant(it, grant) }

        /**
         * Die Vorgabe des Auftrags ohne die Zuordnungen außerhalb der Positivliste: Was gegen die Rechtegrenze
         * verstößt, wird nie aufgerufen (SPEC-137 Nr. 8), auch nicht zum Lesen; [blockedReason] und [plan] rechnen mit
         * der vollständigen Vorgabe.
         */
        private fun permitted(obj: TargetObject = desired): TargetObject =
            obj.copy(assignments = obj.assignments?.filter(::inPositiveList))

        /** Ohne aktiven Mandanten endet der Versuch vor dem Zielaufruf (SPEC-301 Nr. 6 a)). */
        private fun read(obj: TargetObject): TargetState? {
            if (!transactions.permitsRead(current.tenantId)) return null
            return readTarget(obj)
        }

        private fun readTarget(obj: TargetObject): TargetState = try {
            binding.target.readState(
                ref,
                permitted(obj).copy(externalId = obj.externalId ?: known, creation = creations,
                    activationPending = activationPending),
            )
        } catch (failure: Exception) {
            targetThrew(failure)
            TargetState(emptyList(), ConnectorFailure(ErrorClass.RETRYABLE))
        }

        /**
         * Eine Ausnahme aus dem Ziel, etwa weil sein `SecretProvider` keinen Wert lieferte, endet den Aufruf als
         * `RETRYABLE`, nach einem gesendeten schreibenden Aufruf als `OUTCOME_UNKNOWN` (ADR-0037 Nr. 9 a)); das Log
         * (Stufe `WARNING`) nennt Auftrag, Mandant, Ziel und die Klasse der Ausnahme, nie ihre Meldung.
         */
        private fun targetThrew(failure: Exception) {
            val where = "Auftrag ${current.orderId} im Mandanten ${current.tenantId.value}: Ziel ${current.targetId}"
            log.log(System.Logger.Level.WARNING, "$where: Aufruf endete mit ${failure::class.java.name}")
        }

        /**
         * Ein Auftrag mit gesendetem schreibendem Aufruf, dessen Ausgang das Lesen noch nicht klärt, solange das
         * Sichtbarkeitsfenster läuft (SPEC-138 Nr. 5, SPEC-451 Nr. 3).
         */
        private fun waitsForVisibility(now: Instant = clock.now()): Boolean = current.outcomeUnknown &&
            current.visibleUntil?.isAfter(now) == true

        /**
         * Ein überholter Auftrag geht nach `DISCARDED`, sobald das Lesen den Ausgang seines gesendeten Aufrufs geklärt
         * hat (SPEC-225 Nr. 3 b) (3)): ohne offenes Fenster mit dem Lesen, sonst, wenn das Ziel seine Wirkung zeigt.
         */
        private fun settleSuperseded(match: ObservedObject?): Transition =
            if (waitsForVisibility() && !(match != null && match.differences.isEmpty())) {
                visibilityWait()
            } else {
                Transition { order, _ -> OrderStateMachine.discard(order) }
            }

        private fun visibilityWait() = Transition { order, now ->
            OrderStateMachine.visibilityWait(order, now, random)
        }

        private fun openVisibilityWindow() {
            binding.visibilityWindow?.let { current = current.copy(visibleUntil = clock.now().plus(it)) }
        }

        /**
         * Fencing (SPEC-119 Nr. 3): Lease mit Rest für ein Schreiben, nicht überholt; der erste Aufruf zählt den
         * Versuch. Mit der Zusage verlängert der Versuch die Lease per Compare-and-Set; vor einer Anlage besteht mit
         * ihr der Satz `AccountCreation`. Eine Ausnehmung, die das
         * laufende Schreiben nicht zulässt, ist `STOP`; ihr Grund bleibt in [stoppedBy] (SPEC-450 Nr. 6 b)). Rest und
         * Verlängerung der Lease misst er nach der Ausnehmungsprüfung, die auf die Schlüsselverwahrung wartet, und nach
         * der Sperre des Rechtezählers.
         */
        override fun beforeWrite(): WriteDecision {
            if (lost) return WriteDecision.STOP
            val leaseUntil = current.leaseUntil ?: return WriteDecision.STOP
            if (exempted() || superseded()) return WriteDecision.STOP
            val creates = !writeSent && writing?.match == null
            val renewal = Transition { order, now ->
                val started = if (writeSent) order else OrderStateMachine.writeStarted(order)
                OrderStateMachine.renewed(started, now)
                    .takeUnless { leaseUntil.isBefore(now.plus(binding.timeouts.writeBudget)) }
            }
            val held = store(renewal) { tx ->
                if (creates) deliveredBefore = accounts.prepareCreation(tx, current)
            }
            if (!held) return WriteDecision.STOP
            writeSent = true
            return WriteDecision.PROCEED
        }

        private fun exempted(): Boolean {
            val planned = checkNotNull(writing) { "beforeWrite außerhalb von apply" }
            val verdict = verdict(planned.match)
            val allowed = verdict.failure == null || planned.revocationsOnly && verdict.allowsRevocations
            if (!allowed) stoppedBy = verdict
            return !allowed
        }

        /**
         * Speichert die gelieferte Kennung am Nachweis in eigener Transaktion, auch nach einer Übernahme oder Sperre,
         * solange das Paar besteht (SPEC-365 Nr. 3 a)). Nur im aktiven Mandanten folgt der Auftrag. Die Lease
         * gilt hier bis zur Übernahme, auch nach ihrem Ablauf.
         */
        override fun recordDelivered(externalId: String) {
            val active = transactions.delivered(current.tenantId) { tx ->
                val pair = accounts.lockPair(tx, current)
                val leased = orders.leased(tx, current) != null
                accounts.delivered(tx, current, pair, externalId, deliveredBefore, leased)
            }
            if (!active) {
                lost = true
                return
            }
            refreshEvidence()
            store(Transition { order, _ -> order.copy(externalId = externalId, version = order.version + 1) })
        }

        /**
         * Speichert den Nachweis der Anlage vor dem Senden (SPEC-365 Nr. 3 c)); ohne die `leaseVersion` dieses Laufs
         * speichert die Methode nichts und endet mit einer Ausnahme, sodass kein anlegender Aufruf folgt.
         */
        override fun recordCreation(proof: CreationProof) {
            check(whileLeased { tx, _ ->
                accounts.recordCreation(tx, current.tenantId, current.targetId, current.subjectId, proof)
            }) { "Lease verloren" }
            evidence = evidence.copy(proofs = listOf(proof))
        }

        private fun superseded(): Boolean = transactions.reading(current.tenantId) { tx ->
            val pair = records.get(
                tx,
                current.tenantId,
                ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.pairKey(current.targetId, current.subjectId),
                LockMode.NONE,
            )?.let(ProvisioningRecords::pair)
            pair == null || pair.desiredVersion > current.desiredVersion
        }

        private fun finish(transition: Transition) {
            store(transition)
        }

        /**
         * Schreibt [transition] mit [alongside] in einer Transaktion; falsch ohne Schreiben. `VERIFIED` und Konto
         * stehen in einer Transaktion. Nach dem Rollback setzt eine Folgetransaktion den Wiederholzustand mit
         * derselben Lease und Version. Ein gescheiterter Compare-and-Set beendet den Versuch.
         */
        private fun store(transition: Transition, alongside: (Transaction) -> Unit = {}): Boolean {
            if (lost) return false
            return try {
                if (transition.verifies) writeVerified(transition) else writeTransition(transition, alongside)
            } catch (failure: TransactionFailed) {
                if (!transition.verifies) {
                    lost = true
                    return false
                }
                if (failure.kind != TransactionFailed.Kind.OUTCOME_UNKNOWN) verifiedNotWritten(failure)
                throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
            } catch (failure: RuntimeException) {
                if (!transition.verifies) throw failure
                verifiedNotWritten(failure)
                false
            }
        }

        private fun writeTransition(transition: Transition, alongside: (Transaction) -> Unit = {}): Boolean {
            var written: ProvisioningOrder? = null
            val held = transactions.changing(current.tenantId) { tx, now, _ ->
                val next = transition.next(current, now)
                written = next
                next == null || orders.write(tx, next.tenantId, current, next) { alongside(tx) }
            }
            if (held != true) {
                lost = true
                return false
            }
            current = written ?: return false
            return true
        }

        /**
         * Schreibt `VERIFIED` samt Konto. Vorab liest es Konto und Paar ohne Sperre; danach sperrt es den Rechtezähler
         * erhöhend, wenn sich `account` oder `account_of` ändert, sonst geteilt (SPEC-386 Nr. 6). Zeigt erst der
         * gesperrte Stand eine Änderung oder ein Ersetzen, beginnt es neu, erhöhend und mit dem Suchwert des Kontos.
         */
        private fun writeVerified(transition: Transition): Boolean {
            val next = checkNotNull(transition.next(current, clock.now()))
            var complete = false
            val written = transactions.retrying {
                val seen = if (complete) null
                    else transactions.reading(next.tenantId) { tx -> accounts.change(tx, next, forUpdate = false) }
                val reference = if (complete || seen?.replaced == true) replacedAccount(next) else null
                verifiedUnder(next, complete || seen?.changesAccount == true, reference) ?: run {
                    complete = true
                    checkNotNull(verifiedUnder(next, advance = true, replacedAccount(next)))
                }
            }
            if (written) current = next else lost = true
            return written
        }

        /**
         * Sperrt Rechtezähler, Mandant, `account`, Paar, Auftrag und Nachweis in dieser Folge. `null` ohne
         * Schreiben, wenn der gesperrte Stand ohne [advance] das Konto ändert oder es ohne [reference] ersetzt.
         */
        private fun verifiedUnder(next: ProvisioningOrder, advance: Boolean, reference: AccountReference?): Boolean? =
            transactions.once(
                next.tenantId, if (advance) CounterMode.ADVANCE else CounterMode.SHARED, inactive = false,
            ) { tx, _, _ ->
                val change = accounts.change(tx, next, forUpdate = true)
                val unprepared = change != null &&
                    (change.changesAccount && !advance || change.replaced && reference == null)
                if (unprepared) null else orders.write(tx, next.tenantId, current, next) {
                    change?.let { accounts.write(tx, it) }
                    if (change?.replaced == true) orders.accountReplaced(tx, next, reference?.value)
                    missing?.let { orders.accountMissing(tx, next, it) }
                }
            }

        /** Der Suchwert des ersetzten Kontos; er entsteht vor der Transaktion, die ihn meldet. */
        private fun replacedAccount(order: ProvisioningOrder): AccountReference {
            val id = listOfNotNull(order.verification?.externalId ?: claimed.pairExternalId)
            return AccountReference(references.of(order.tenantId, order.targetId, id)?.firstOrNull())
        }

        private fun verifiedNotWritten(failure: RuntimeException) {
            log.log(
                System.Logger.Level.ERROR,
                "Auftrag ${current.orderId} im Mandanten ${current.tenantId.value}: " +
                    "VERIFIED nicht geschrieben (${failure::class.java.name})",
                failure,
            )
            persistence {
                writeTransition(Transition { order, now ->
                    OrderStateMachine.verifiedNotWritten(order, writeSent, now, random)
                })
            }
        }
    }

    companion object {
        /** Standard von `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5

        /** `EVENT_CAUSES_CLEANUP_BATCH_SIZE` (SPEC-420): Voreinstellung von [groupSize]. */
        const val EVENT_CAUSES_CLEANUP_BATCH_SIZE = 500
    }
}
