package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.DeliveryReturnReport
import io.github.pt9912.openiam.blf.api.DurabilityReport
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.FrameworkLifecycle
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationReport
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.ShutdownReport
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.blf.testing.InitializationHold
import io.github.pt9912.openiam.blf.testing.LifecycleConfigurationFixture
import java.time.Duration

/** `FrameworkLifecycle` im Speicher, mit beobachtbaren Schnittstellen und Haltepunkten der Fixture auf [clock]. */
class MemoryLifecycle(
    private val defect: EntryDefect?,
    private val clock: ContractClock = ContractClock.wall(),
) : FrameworkLifecycle, LifecycleConfigurationFixture {
    internal val participation = MemoryLifecycleParticipation(this, defect, clock)

    private var state = LifecycleState.CREATED
    private var firstRequest: InitializationRequest? = null
    private var firstReport: InitializationReport? = null
    private var injected: InitializationFailed? = null
    private var hold: LifecycleHold? = null
    private var open = 0
    private var reports = 0
    private var archiveConfiguration: ArchiveConfiguration? = null
    private var registeredConsumers: Set<String>? = null

    private class ArchiveConfiguration(val enabled: Boolean, val justification: String?)
    private var restored: List<TenantId> = emptyList()
    private val tampered = HashSet<TenantId?>()
    private val unloaded = HashSet<TenantId?>()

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
    override fun configureArchive(enabled: Boolean, justification: String?) {
        archiveConfiguration = ArchiveConfiguration(enabled, justification)
        participation.configureArchive(enabled, emptyList())
    }

    @Synchronized
    override fun configureBrokerConsumers(registered: Set<String>?) {
        registeredConsumers = registered?.toSet()
    }

    @Synchronized
    override fun leaveWorkOpen(count: Int) {
        open = count
    }

    @Synchronized
    override fun holdNextInitialization(): InitializationHold = LifecycleHold(clock).also { hold = it }

    @Synchronized
    override fun restoredTenants(tenants: List<TenantId>) {
        restored = tenants
    }

    @Synchronized
    override fun tamperChain(tenantId: TenantId?) {
        tampered += tenantId
    }

    @Synchronized
    override fun leaveKeysUnloaded(tenantId: TenantId?) {
        unloaded += tenantId
    }

    override fun initialize(request: InitializationRequest): InitializationReport {
        refuseActivity()
        val pause: LifecycleHold?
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
        pause?.awaitRelease()
        val report: InitializationReport
        val beforeStart: LifecycleHold?
        synchronized(this) {
            report = finish(request)
            beforeStart = participation.takeStartHold()
        }
        beforeStart?.awaitRelease()
        synchronized(this) {
            if (defect != EntryDefect.LIFE_PARTICIPANT_STARTS_EARLY) {
                participation.start(state == LifecycleState.READY)
            }
        }
        return report
    }

    private fun invalid(): Nothing {
        val code = ErrorCode.INITIALIZATION_STATE_INVALID
        if (defect == EntryDefect.LIFE_STATE_INVALID_AS_INITIALIZATION_FAILED) throw InitializationFailed(code)
        throw BlfException(code)
    }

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
        val read = try {
            checkConfiguration(request)
            participation.prepare(request)
        } catch (failure: InitializationFailed) {
            state = LifecycleState.CREATED
            throw failure
        }
        val report = buildReport(request).copy(tokenKeyDeviations = participation.deviations(read))
        val checked = report.auditVerification.orEmpty()
        val finding = checked.any { v -> v.findings.any { it.code == FindingCode.HASH_MISMATCH } }
        val notExecuted = checked.any { it.result == VerificationResult.NOT_EXECUTED }
        if (notExecuted && defect == EntryDefect.LIFE_NOT_EXECUTED_FAILS_INITIALIZATION) {
            state = LifecycleState.CREATED
            throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
        if (finding && defect == EntryDefect.LIFE_FINDING_FAILS_INITIALIZATION) {
            state = LifecycleState.CREATED
            throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
        firstRequest = request
        firstReport = report
        if (defect == EntryDefect.LIFE_PARTICIPANT_STARTS_EARLY) participation.start(inReady = false)
        state = if (finding && defect == EntryDefect.LIFE_FINDING_NOT_READY) {
            LifecycleState.INITIALIZING
        } else {
            LifecycleState.READY
        }
        if (defect != EntryDefect.LIFE_PARTICIPANT_ACKNOWLEDGES_EARLY) participation.acknowledge(read)
        return report
    }

    /**
     * Der Restore-Bericht nennt `FINDINGS` zu den Lücken und manipulierten Ketten (SPEC-222 Nr. 4 g)).
     */
    private fun verification(tenantId: TenantId?): ChainVerification {
        val mixes = defect == EntryDefect.LIFE_FINDING_MIXES_TENANTS
        val found = if (mixes) tampered.isNotEmpty() else tenantId in tampered
        val shownId = tenantId.takeIf { defect != EntryDefect.LIFE_VERIFICATION_TENANT_ID_MISSING }
        val mixesNotExecuted = defect == EntryDefect.LIFE_NOT_EXECUTED_MIXES
        val notLoaded = if (mixesNotExecuted) unloaded.isNotEmpty() else tenantId in unloaded
        if (notLoaded) {
            if (defect == EntryDefect.LIFE_NOT_EXECUTED_AS_OK) return ChainVerification(shownId, VerificationResult.OK)
            return ChainVerification(shownId, VerificationResult.NOT_EXECUTED)
        }
        val gapCode = FindingCode.CHAIN_BROKEN.takeIf { defect == EntryDefect.LIFE_RESTORE_GAP_AS_MANIPULATION }
            ?: FindingCode.RESTORE_GAP
        val findings = mutableListOf(Finding(gapCode))
        if (found && defect != EntryDefect.LIFE_FINDING_DROPPED) {
            findings += Finding(
                FindingCode.CHECKPOINT_OVERDUE.takeIf { defect == EntryDefect.LIFE_FINDING_WRONG_CODE }
                    ?: FindingCode.HASH_MISMATCH,
            )
        }
        val failing = findings.any { it.severity == FindingSeverity.MANIPULATION }
        val result = when {
            failing && defect == EntryDefect.LIFE_FINDING_RESULT_OK -> VerificationResult.OK
            else -> VerificationResult.FINDINGS
        }
        return ChainVerification(shownId, result, findings = findings)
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
        val ordered = if (defect == EntryDefect.LIFE_VERIFICATION_IN_RESTORE_ORDER) tenants
        else tenants.sortedBy { it.value }
        val chains = ordered.map(::verification) + listOfNotNull(if (installation) verification(null) else null)
        val dropped = if (defect == EntryDefect.LIFE_NOT_EXECUTED_DROPS_CHAIN) {
            chains.filter { it.result != VerificationResult.NOT_EXECUTED }
        } else {
            chains
        }
        return if (defect == EntryDefect.LIFE_VERIFICATION_DUPLICATES_CHAIN) dropped + dropped.take(1) else dropped
    }

    private fun invalidReference(config: ArchiveConfiguration): Boolean {
        val value = config.justification
        if (config.enabled) return value != null && defect != EntryDefect.LIFE_ARCHIVE_IGNORES_ENABLED_REFERENCE
        if (value == null) return true
        if (defect == EntryDefect.LIFE_ARCHIVE_INVALID_REFERENCE) return false
        if (defect == EntryDefect.LIFE_ARCHIVE_REJECTS_LONGEST_REFERENCE && value.length == 128) return true
        return !Regex("[A-Za-z0-9._:/-]{1,128}").matches(value)
    }

    private fun checkConfiguration(request: InitializationRequest) {
        val config = archiveConfiguration
        if (config != null && invalidReference(config)) {
            val code = if (defect == EntryDefect.LIFE_ARCHIVE_RETURNS_MESSAGING_CODE) {
                ErrorCode.MESSAGING_CONFIGURATION_INVALID
            } else ErrorCode.ARCHIVE_CONFIGURATION_INVALID
            throw InitializationFailed(code, parameter = "archive.disabledJustification")
        }
        val registered = registeredConsumers ?: return
        val declaration = request.brokerConsumers?.consumerIds
        if (declaration == null && registered.isEmpty()) return
        if (declaration != null && declaration.isNotEmpty() && declaration.toSet() == registered &&
            declaration.size == registered.size
        ) return
        val code = if (defect == EntryDefect.LIFE_CONSUMERS_RETURN_MESSAGING_CODE) {
            ErrorCode.MESSAGING_CONFIGURATION_INVALID
        } else ErrorCode.EVENT_CONFIGURATION_INVALID
        throw InitializationFailed(code, parameter = "brokerConsumers")
    }

    private fun buildReport(request: InitializationRequest): InitializationReport {
        val restoreId = request.restore?.restoreId.takeIf { defect != EntryDefect.LIFE_REPORT_DROPS_RESTORE_ID }
        val consumers = request.brokerConsumers?.consumerIds
            .takeIf { registeredConsumers != null || defect == EntryDefect.LIFE_REPORT_UNBOUND_CONSUMERS }
            .takeIf { defect != EntryDefect.LIFE_REPORT_DROPS_CONSUMERS }
        return InitializationReport(
            archive = archiveConfiguration?.takeUnless { it.enabled }?.justification?.let { ArchiveReport.Disabled(it) }
                ?: participation.archiveReport(),
            brokerDurability = registeredConsumers?.let { DurabilityReport.Required },
            pendingArchiveEntries = if (defect == EntryDefect.LIFE_REPORT_NOT_KEPT) reports++.toLong() else 0L,
            deliveryReturn = request.deliveryReturn?.let { DeliveryReturnReport.Returned(it.justification) },
            brokerConsumers = consumers,
            restoreId = restoreId,
            auditVerification = participation.verifyAudit { verifications(request) },
        )
    }

    override fun shutdown(timeout: Duration?): ShutdownReport {
        refuseActivity()
        val beforeStop: LifecycleHold?
        synchronized(this) {
            if (state == LifecycleState.CLOSED) {
                if (defect == EntryDefect.LIFE_SHUTDOWN_TWICE_THROWS) invalid()
                return ShutdownReport(0)
            }
            if (defect != EntryDefect.LIFE_SHUTDOWN_KEEPS_READY) state = LifecycleState.SHUTTING_DOWN
            participation.closeAdmission()
            beforeStop = participation.takeStopHold()
        }
        beforeStop?.awaitRelease()
        return synchronized(this) {
            participation.stop()
            val unfinished = when (defect) {
                EntryDefect.LIFE_UNFINISHED_ZERO -> 0
                EntryDefect.LIFE_UNFINISHED_OFF_BY_ONE -> open + 1
                else -> open
            }
            if (defect != EntryDefect.LIFE_SHUTDOWN_KEEPS_READY) state = LifecycleState.CLOSED
            ShutdownReport(unfinished)
        }
    }

    internal fun addOpenWork() {
        open += 1
    }
}
