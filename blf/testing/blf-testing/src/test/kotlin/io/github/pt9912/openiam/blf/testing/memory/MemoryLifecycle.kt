package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.DeliveryReturnReport
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FrameworkLifecycle
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationReport
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.ShutdownReport
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.testing.InitializationHold
import io.github.pt9912.openiam.blf.testing.LifecycleFixture
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** `FrameworkLifecycle` im Speicher mit der Fixture dahinter (SPEC-428). Der Haltepunkt liegt vor dem Bericht. */
class MemoryLifecycle(private val defect: EntryDefect?) : FrameworkLifecycle, LifecycleFixture {
    private class Hold : InitializationHold {
        @Volatile
        override var reached = false

        val released = CountDownLatch(1)

        override fun release() = released.countDown()
    }

    private var state = LifecycleState.CREATED
    private var firstRequest: InitializationRequest? = null
    private var firstReport: InitializationReport? = null
    private var injected: InitializationFailed? = null
    private var hold: Hold? = null
    private var open = 0
    private var reports = 0
    private var restored: List<TenantId> = emptyList()
    private val tampered = HashSet<TenantId?>()

    @Synchronized
    override fun state(): LifecycleState = state

    @Synchronized
    override fun probe() {
        if (state != LifecycleState.READY && defect != EntryDefect.LIFE_PROBE_OPEN) {
            throw BlfException(ErrorCode.NOT_INITIALIZED)
        }
    }

    @Synchronized
    override fun failNextInitialization(failure: InitializationFailed) {
        injected = failure
    }

    @Synchronized
    override fun leaveWorkOpen(count: Int) {
        open = count
    }

    @Synchronized
    override fun holdNextInitialization(): InitializationHold = Hold().also { hold = it }

    @Synchronized
    override fun restoredTenants(tenants: List<TenantId>) {
        restored = tenants
    }

    @Synchronized
    override fun tamperChain(tenantId: TenantId?) {
        tampered += tenantId
    }

    override fun initialize(request: InitializationRequest): InitializationReport {
        val pause: Hold?
        synchronized(this) {
            when (state) {
                LifecycleState.READY -> return again(request)
                LifecycleState.CREATED -> Unit
                LifecycleState.INITIALIZING ->
                    if (defect != EntryDefect.LIFE_DURING_INITIALIZING_ACCEPTED) invalid()
                    else return buildReport(request)
                LifecycleState.CLOSED ->
                    if (defect != EntryDefect.LIFE_REINIT_AFTER_CLOSED) invalid()
                LifecycleState.SHUTTING_DOWN -> invalid()
            }
            state = if (defect == EntryDefect.LIFE_READY_EARLY) LifecycleState.READY else LifecycleState.INITIALIZING
            pause = hold.also { hold = null }
        }
        pause?.let {
            it.reached = true
            it.released.await(HOLD_MILLIS, TimeUnit.MILLISECONDS)
        }
        return synchronized(this) { finish(request) }
    }

    private fun invalid(): Nothing = throw BlfException(ErrorCode.INITIALIZATION_STATE_INVALID)

    private fun again(request: InitializationRequest): InitializationReport {
        val sameRequest = request == firstRequest
        if (!sameRequest && defect != EntryDefect.LIFE_OTHER_REQUEST_ACCEPTED) invalid()
        if (sameRequest && defect == EntryDefect.LIFE_SAME_REQUEST_INVALID) invalid()
        return if (defect == EntryDefect.LIFE_REPORT_NOT_KEPT) buildReport(request) else firstReport!!
    }

    private fun finish(request: InitializationRequest): InitializationReport {
        injected?.let { failure ->
            injected = null
            state = when (defect) {
                EntryDefect.LIFE_FAILURE_KEEPS_INITIALIZING -> LifecycleState.INITIALIZING
                EntryDefect.LIFE_FAILURE_CLOSES -> LifecycleState.CLOSED
                else -> LifecycleState.CREATED
            }
            throw if (defect == EntryDefect.LIFE_FAILURE_DROPS_SUBJECT) InitializationFailed(failure.code) else failure
        }
        val report = buildReport(request)
        val finding = report.auditVerification.orEmpty().any { it.findings.isNotEmpty() }
        if (finding && defect == EntryDefect.LIFE_FINDING_FAILS_INITIALIZATION) {
            state = LifecycleState.CREATED
            throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
        firstRequest = request
        firstReport = report
        state = if (finding && defect == EntryDefect.LIFE_FINDING_NOT_READY) {
            LifecycleState.INITIALIZING
        } else {
            LifecycleState.READY
        }
        return report
    }

    private fun verification(tenantId: TenantId?): ChainVerification {
        val mixes = defect == EntryDefect.LIFE_FINDING_MIXES_TENANTS
        val found = if (mixes) tampered.isNotEmpty() else tenantId in tampered
        val shownId = tenantId.takeIf { defect != EntryDefect.LIFE_VERIFICATION_TENANT_ID_MISSING }
        if (!found || defect == EntryDefect.LIFE_FINDING_DROPPED) {
            return ChainVerification(shownId, VerificationResult.OK)
        }
        val code = FindingCode.RESTORE_GAP.takeIf { defect == EntryDefect.LIFE_FINDING_WRONG_CODE }
            ?: FindingCode.HASH_MISMATCH
        val result = VerificationResult.OK.takeIf { defect == EntryDefect.LIFE_FINDING_RESULT_OK }
            ?: VerificationResult.FINDINGS
        return ChainVerification(shownId, result, findings = listOf(Finding(code)))
    }

    private fun verifications(request: InitializationRequest): List<ChainVerification>? {
        val restore = request.restore
        if (restore == null) {
            return if (defect == EntryDefect.LIFE_VERIFICATION_WITHOUT_RESTORE) listOf(verification(null)) else null
        }
        if (defect == EntryDefect.LIFE_VERIFICATION_ABSENT) return null
        val tenants = restored.filter {
            defect != EntryDefect.LIFE_VERIFICATION_NAMED_TENANTS_ONLY || it.value in restore.lastKnownSequences
        }
        val needsSequence = defect == EntryDefect.LIFE_VERIFICATION_INSTALLATION_NEEDS_SEQUENCE
        val installation = defect != EntryDefect.LIFE_VERIFICATION_NO_INSTALLATION &&
            (!needsSequence || restore.installationSequence != null)
        return tenants.map(::verification) + listOfNotNull(if (installation) verification(null) else null)
    }

    private fun buildReport(request: InitializationRequest): InitializationReport {
        val restoreId = request.restore?.restoreId.takeIf { defect != EntryDefect.LIFE_REPORT_DROPS_RESTORE_ID }
        val consumers = request.brokerConsumers?.consumerIds
            .takeIf { defect != EntryDefect.LIFE_REPORT_DROPS_CONSUMERS }
        return InitializationReport(
            archive = ArchiveReport.Enabled(false),
            pendingArchiveEntries = if (defect == EntryDefect.LIFE_REPORT_NOT_KEPT) reports++.toLong() else 0L,
            deliveryReturn = request.deliveryReturn?.let { DeliveryReturnReport.Returned(it.justification) },
            brokerConsumers = consumers,
            restoreId = restoreId,
            auditVerification = verifications(request),
        )
    }

    @Synchronized
    override fun shutdown(timeout: Duration?): ShutdownReport {
        if (state == LifecycleState.CLOSED) {
            if (defect == EntryDefect.LIFE_SHUTDOWN_TWICE_THROWS) invalid()
            return ShutdownReport(0)
        }
        val unfinished = when (defect) {
            EntryDefect.LIFE_UNFINISHED_ZERO -> 0
            EntryDefect.LIFE_UNFINISHED_OFF_BY_ONE -> open + 1
            else -> open
        }
        if (defect != EntryDefect.LIFE_SHUTDOWN_KEEPS_READY) state = LifecycleState.CLOSED
        return ShutdownReport(unfinished)
    }

    private companion object {
        const val HOLD_MILLIS = 20_000L
    }
}
