package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningWorkPort
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.api.WorkResult
import io.github.pt9912.openiam.iam.api.WriteDecision

/**
 * Bearbeitung fälliger Aufträge eines Mandanten (SPEC-119 Nr. 3, SPEC-094): übernehmen, Istzustand lesen, bei Abweichung
 * `apply` mit derselben Command-ID, danach erneut lesen; `VERIFIED` erst nach dem Lesen ohne Differenz. Jeder Übergang
 * wird per Compare-and-Set auf `leaseVersion` und `version` geschrieben; scheitert er, verwirft der Lauf sein Ergebnis.
 * Aufrufe des Ziels liegen außerhalb jeder Transaktion. Aufträge eines Paars laufen in der Reihenfolge ihrer
 * `desiredVersion`; ein überholter Auftrag geht ohne weiteren schreibenden Aufruf nach `DISCARDED`. Ein Aufruf von
 * `runDue` bearbeitet höchstens [groupSize] Aufträge (SPEC-531 Nr. 1); vor jedem schreibenden Aufruf gilt die Lease noch
 * mindestens das Schreibbudget aus den Zeitgrenzen der Bindung und wird verlängert (SPEC-119 Nr. 3).
 */
class OrderProcessor(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    bindings: List<ProvisioningTargetBinding>,
    private val clock: Clock,
    private val groupSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE,
) : ProvisioningWorkPort {
    private val bindings = bindings.associateBy { it.targetId }

    init {
        require(groupSize >= 1) { "Gruppengröße mindestens 1" }
    }

    override fun runDue(tenantId: TenantId): WorkResult {
        val now = clock.now()
        val due = unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
            OrderStateMachine.DUE_STATES.flatMap { state ->
                records.find(
                    tx,
                    tenantId,
                    ProvisioningRecords.ORDER_TABLE,
                    RecordQuery(
                        index = ProvisioningRecords.DUE_INDEX,
                        equals = listOf(TypedValue.Text(state.name)),
                        to = Bound(TypedValue.Integer(now.toEpochMilli()), inclusive = true),
                        limit = groupSize,
                    ),
                ).records
            }.map { ProvisioningRecords.order(tenantId, it) }.sortedBy { it.nextRunAt }.take(groupSize)
        }
        val processed = due.count { process(it) }
        return WorkResult(processed, more = due.size == groupSize)
    }

    private fun process(candidate: ProvisioningOrder): Boolean {
        val claimed = try {
            claim(candidate)
        } catch (failure: TransactionFailed) {
            null
        } ?: return false
        Attempt(claimed).run()
        return true
    }

    /** Übernahme in eigener Transaktion; `null`, wenn der Auftrag nicht mehr fällig ist, wartet oder verworfen wurde. */
    private fun claim(candidate: ProvisioningOrder): Claimed? = unitOfWork.execute(TransactionScope.Tenant(candidate.tenantId)) { tx ->
        val tenantId = candidate.tenantId
        val now = clock.now()
        val order = records.get(tx, tenantId, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(candidate.orderId), LockMode.EXCLUSIVE)
            ?.let { ProvisioningRecords.order(tenantId, it) }
            ?.takeIf { OrderStateMachine.isDue(it, now) }
            ?: return@execute null
        val pair = records.get(tx, tenantId, ProvisioningRecords.PAIR_TABLE, ProvisioningRecords.pairKey(order.targetId, order.subjectId), LockMode.SHARED)
            ?.let(ProvisioningRecords::pair)
            ?: error("Auftrag ohne Paar")
        if (pair.desiredVersion > order.desiredVersion && !order.outcomeUnknown && order.state != OrderState.RECONCILING) {
            DesiredStateRecorder.write(tx, tenantId, order, OrderStateMachine.discard(order), records)
            return@execute null
        }
        if (earlierOpen(tx, order)) return@execute null
        val next = OrderStateMachine.claim(order, now)
        if (!DesiredStateRecorder.write(tx, tenantId, order, next, records)) return@execute null
        if (next.state == OrderState.QUARANTINED) null else Claimed(next, pair.externalId)
    }

    private fun earlierOpen(tx: Transaction, order: ProvisioningOrder): Boolean {
        var version = order.desiredVersion - 1
        while (version >= 1) {
            val id = ProvisioningOrder.orderId(ProvisioningOrder.commandId(order.targetId, order.subjectId, version))
            val earlier = records.get(tx, order.tenantId, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(id), LockMode.NONE)
                ?.let { ProvisioningRecords.order(order.tenantId, it) }
            if (earlier != null && earlier.state == OrderState.VERIFIED) return false
            if (earlier != null && !earlier.state.terminalForPair) return true
            version--
        }
        return false
    }

    private data class Claimed(val order: ProvisioningOrder, val pairExternalId: String?)

    /** Ein Versuch eines übernommenen Auftrags; [current] ist der zuletzt geschriebene Stand. */
    private inner class Attempt(claimed: Claimed) : ApplySession {
        private var current = claimed.order
        private val binding = bindings[current.targetId] ?: error("Ziel ${current.targetId} ist nicht gebunden")
        private val ref = binding.ref(current.tenantId)
        private val known = current.externalId ?: claimed.pairExternalId
        private var writeSent = false
        private var lost = false

        fun run() {
            val state = read(current.desired.copy(externalId = known))
            if (lost) return
            val failure = state.failure
            if (failure != null) return finish { OrderStateMachine.readFailed(it, failure, clock.now()) }
            if (superseded()) return finish(OrderStateMachine::discard)
            val match = state.matches.singleOrNull()
            if (state.matches.size > 1) return finish { OrderStateMachine.quarantine(it, OrderStateMachine.MATCH_AMBIGUOUS, null) }
            if (match != null && match.foundBy == FoundBy.MATCH_VALUE) {
                return finish { OrderStateMachine.quarantine(it, OrderStateMachine.SCOPE_VIOLATION, OrderStateMachine.CONNECTOR_PERMANENT_FAILURE) }
            }
            val forbidden = current.desired.assignments.orEmpty().filter { it !in ref.mapping.positiveList }
            val goal = if (forbidden.isEmpty()) {
                if (match != null && match.differences.isEmpty()) return finish { verified(it, match.externalId, match.assignments) }
                if (match == null && !DesiredStateRecorder.needsAccount(ref.mapping, current.desired)) {
                    return finish { verified(it, null, emptyList()) }
                }
                current.desired
            } else {
                if (match == null) return finish(::privilegeExceeded)
                val revocations = Revocations.goal(current.desired, match, ref.mapping)
                if (!Revocations.pending(revocations, match)) return finish(::privilegeExceeded)
                revocations
            }
            val command = ProvisioningCommand(current.commandId, current.correlationId, ref, goal.copy(externalId = match?.externalId))
            val result = try {
                binding.target.apply(command, this)
            } catch (failure: Exception) {
                val errorClass = if (writeSent) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE
                ProvisioningResult(ProvisioningResult.Outcome.FAILED, failure = ConnectorFailure(errorClass))
            }
            if (lost) return
            when (result.outcome) {
                ProvisioningResult.Outcome.STOPPED -> finish { OrderStateMachine.stopped(it, clock.now()) }
                ProvisioningResult.Outcome.ALREADY_PRESENT ->
                    finish { OrderStateMachine.quarantine(it, OrderStateMachine.SCOPE_VIOLATION, OrderStateMachine.CONNECTOR_PERMANENT_FAILURE) }
                ProvisioningResult.Outcome.FAILED -> {
                    val failure = result.failure ?: ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN)
                    finish { OrderStateMachine.applyFailed(it, failure, writeSent, clock.now()) }
                }
                ProvisioningResult.Outcome.ACCEPTED ->
                    verify(goal.copy(externalId = result.externalId ?: current.externalId ?: match?.externalId), forbidden.isEmpty())
            }
        }

        /**
         * Liest nach `ACCEPTED`; ohne Differenz `VERIFIED`, mit [complete] falsch statt dessen `PRIVILEGE_EXCEEDED`. Scheitert
         * das Lesen dauerhaft, endet der Auftrag mit dessen `reasonCode` (SPEC-139), sonst gilt der Zustand als nicht lesbar.
         */
        private fun verify(goal: TargetObject, complete: Boolean) {
            val state = read(goal)
            val match = state.matches.singleOrNull()
            val failure = state.failure
            when {
                failure != null && failure.errorClass == ErrorClass.PERMANENT -> finish { OrderStateMachine.readFailed(it, failure, clock.now()) }
                failure != null -> finish { OrderStateMachine.mismatch(it, readable = false, clock.now()) }
                match != null && match.foundBy == FoundBy.EXTERNAL_ID && match.differences.isEmpty() ->
                    finish { if (complete) verified(it, match.externalId, match.assignments) else privilegeExceeded(it) }
                else -> finish { OrderStateMachine.mismatch(it, readable = true, clock.now()) }
            }
        }

        /**
         * Rechtegrenze (SPEC-137 Nr. 8): Eine verlangte Zuordnung außerhalb der Positivliste wird nie aufgerufen; nach den
         * verlangten Entzügen endet der Auftrag dauerhaft.
         */
        private fun privilegeExceeded(order: ProvisioningOrder) =
            OrderStateMachine.quarantine(order, OrderStateMachine.PRIVILEGE_EXCEEDED, OrderStateMachine.CONNECTOR_PERMANENT_FAILURE)

        private fun verified(order: ProvisioningOrder, externalId: String?, assignments: List<TargetGrant>) =
            OrderStateMachine.verified(order, Verification(clock.now(), externalId, assignments))

        private fun read(obj: TargetObject): TargetState = try {
            binding.target.readState(ref, obj)
        } catch (failure: Exception) {
            TargetState(emptyList(), ConnectorFailure(ErrorClass.RETRYABLE))
        }

        /**
         * Fencing (SPEC-119 Nr. 3): Lease mit Rest für ein Schreiben, nicht überholt; der erste Aufruf zählt den Versuch.
         * Mit der Zusage verlängert der Versuch die Lease per Compare-and-Set.
         */
        override fun beforeWrite(): WriteDecision {
            if (lost) return WriteDecision.STOP
            val now = clock.now()
            val leaseUntil = current.leaseUntil ?: return WriteDecision.STOP
            if (leaseUntil.isBefore(now.plus(binding.timeouts.writeBudget)) || superseded()) return WriteDecision.STOP
            val started = if (writeSent) current else OrderStateMachine.writeStarted(current)
            if (!store(OrderStateMachine.renewed(started, now))) return WriteDecision.STOP
            writeSent = true
            return WriteDecision.PROCEED
        }

        override fun recordDelivered(externalId: String) {
            store(current.copy(externalId = externalId, version = current.version + 1))
        }

        private fun superseded(): Boolean = unitOfWork.execute(TransactionScope.Tenant(current.tenantId)) { tx ->
            val pair = records.get(
                tx,
                current.tenantId,
                ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.pairKey(current.targetId, current.subjectId),
                LockMode.NONE,
            )?.let(ProvisioningRecords::pair)
            pair == null || pair.desiredVersion > current.desiredVersion
        }

        private fun finish(transition: (ProvisioningOrder) -> ProvisioningOrder) {
            val next = transition(current)
            if (!store(next) || next.state != OrderState.VERIFIED) return
            val externalId = next.externalId ?: return
            unitOfWork.execute(TransactionScope.Tenant(next.tenantId)) { tx ->
                val key = ProvisioningRecords.pairKey(next.targetId, next.subjectId)
                val pair = records.get(tx, next.tenantId, ProvisioningRecords.PAIR_TABLE, key, LockMode.EXCLUSIVE)
                    ?.let(ProvisioningRecords::pair) ?: return@execute
                if (pair.externalId == externalId) return@execute
                records.update(
                    tx,
                    next.tenantId,
                    ProvisioningRecords.PAIR_TABLE,
                    key,
                    Record(mapOf("version" to TypedValue.Integer(pair.version))),
                    Record(
                        mapOf("external_id" to TypedValue.Text(externalId), "version" to TypedValue.Integer(pair.version + 1)),
                    ),
                )
            }
        }

        /** Compare-and-Set in eigener Transaktion; scheitert er, ist die Lease verloren, und der Versuch schreibt nichts mehr. */
        private fun store(next: ProvisioningOrder): Boolean {
            if (lost) return false
            val written = try {
                unitOfWork.execute(TransactionScope.Tenant(next.tenantId)) { tx ->
                    DesiredStateRecorder.write(tx, next.tenantId, current, next, records)
                }
            } catch (failure: TransactionFailed) {
                false
            }
            if (written) current = next else lost = true
            return written
        }
    }

    companion object {
        /** `EVENT_CAUSES_CLEANUP_BATCH_SIZE` (SPEC-420): Voreinstellung von [groupSize]. */
        const val EVENT_CAUSES_CLEANUP_BATCH_SIZE = 500
    }
}
