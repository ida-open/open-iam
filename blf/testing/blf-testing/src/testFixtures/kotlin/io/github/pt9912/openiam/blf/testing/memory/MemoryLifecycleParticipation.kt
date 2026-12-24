package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IssuerKeyPolicy
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.PermittedTenants
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TokenKeyDeviation
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.blf.testing.InitializationHold
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationFixture
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationObservation
import java.time.Duration

/**
 * Haltepunkt vor einem Schritt, gehalten auf [clock] bis zur Freigabe oder bis [HOLD]. Das eigentliche Teilnehmersignal
 * läuft außerhalb des Haltepunkts.
 */
internal class LifecycleHold(private val clock: ContractClock) : InitializationHold {
    @Volatile
    override var reached = false
        private set

    @Volatile
    private var released = false

    fun awaitRelease() {
        reached = true
        clock.changed()
        clock.awaitUntil(HOLD) { released }
    }

    override fun release() {
        released = true
        clock.changed()
    }

    private companion object {
        val HOLD: Duration = Duration.ofSeconds(20)
    }
}

/** Teilnehmer und beobachtbare Anschlussstellen im Speicher, serialisiert über die Sperre von [lifecycle]. */
internal class MemoryLifecycleParticipation(
    private val lifecycle: MemoryLifecycle,
    private val defect: EntryDefect?,
    private val clock: ContractClock,
) : LifecycleParticipationFixture {
    private var participants = emptyList<InitializationParticipant>()
    private var available = emptySet<String>()
    private var archiveEnabled = true
    private var tenants = emptyList<TenantId>()
    private val effects = MemoryLifecycleEffects()
    private var beforeStart: LifecycleHold? = null
    private var beforeStop: LifecycleHold? = null
    private var released = false
    private var lateRelease = false

    override fun bind(participants: List<InitializationParticipant>, availablePorts: Set<String>) {
        this.participants = participants.toList()
        available = availablePorts.toSet()
        if (defect == EntryDefect.LIFE_PARTICIPANT_BINDS_EAGERLY) participants.forEach { it.validateConfiguration() }
    }

    override fun configureArchive(enabled: Boolean, tenants: List<TenantId>) {
        archiveEnabled = enabled
        this.tenants = tenants.toList()
    }

    override fun observe(listener: (LifecycleParticipationObservation) -> Unit) {
        effects.observe = listener
    }

    override fun readEffects() = synchronized(lifecycle) { effects.snapshot() }

    override fun failNextIssuerAudit() {
        effects.nextIssuerAuditFails = true
    }

    override fun holdBeforeStartSignal(): InitializationHold = LifecycleHold(clock).also { beforeStart = it }

    override fun holdBeforeStopSignal(): InitializationHold = LifecycleHold(clock).also { beforeStop = it }

    override fun tryTakeWork(): Boolean = synchronized(lifecycle) {
        val state = lifecycle.state()
        val open = (state == LifecycleState.READY && released) ||
            (state == LifecycleState.SHUTTING_DOWN &&
                (lateRelease || defect == EntryDefect.LIFE_PARTICIPANT_ADMISSION_UNTIL_STOP && released))
        if (open) lifecycle.addOpenWork()
        open
    }

    fun takeStartHold(): LifecycleHold? = beforeStart.also { beforeStart = null }

    fun takeStopHold(): LifecycleHold? = beforeStop.also { beforeStop = null }

    fun closeAdmission() {
        if (defect != EntryDefect.LIFE_PARTICIPANT_ADMISSION_UNTIL_STOP) released = false
    }

    fun archiveReport(): ArchiveReport =
        if (archiveEnabled) ArchiveReport.Enabled(false) else ArchiveReport.Disabled("fixture-archive-disabled")

    fun prepare(request: InitializationRequest): List<ReadPolicies> {
        validateConfiguration()
        val policies = if (defect == EntryDefect.LIFE_PARTICIPANT_READS_POLICIES_LATE) null else readPolicies()
        if (defect == EntryDefect.LIFE_PARTICIPANT_STORED_EARLY) participants.forEach { it.checkStoredConfiguration() }
        effects.registerTypes()
        effects.checkPersistence()
        if (archiveEnabled) effects.checkArchive()
        if (defect != EntryDefect.LIFE_PARTICIPANT_STORED_EARLY) participants.forEach { it.checkStoredConfiguration() }
        applyRestore(request)
        val read = policies ?: readPolicies()
        participants.forEach { it.recordInstallationSettings() }
        recordIssuerPolicies(read)
        applyArchive()
        return read
    }

    private fun inConfigurationOrder(): List<InitializationParticipant> =
        if (defect == EntryDefect.LIFE_PARTICIPANT_REVERSES_BINDINGS) participants.reversed() else participants

    private fun validateConfiguration() {
        val ordered = inConfigurationOrder()
        ordered.forEach { participant ->
            val missing = participant.requiredPorts().firstOrNull { it !in available }
            if (missing != null && defect != EntryDefect.LIFE_PARTICIPANT_IGNORES_REQUIRED) {
                val name = if (defect == EntryDefect.LIFE_PARTICIPANT_WRONG_REQUIRED_NAME) null else missing
                throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = name)
            }
        }
        ordered.forEach { it.validateConfiguration() }
    }

    private fun readPolicies(): List<ReadPolicies> = inConfigurationOrder().map { participant ->
        val policies = participant.issuerKeyPolicies().toList()
        if (defect != EntryDefect.LIFE_PARTICIPANT_SKIPS_ISSUER_VALIDATION) policies.forEach(::validatePolicy)
        ReadPolicies(participant, policies)
    }

    private fun validatePolicy(policy: IssuerKeyPolicy) {
        val parameter = when {
            policy.minBits !in MIN_RSA_BITS..MAX_RSA_BITS -> "rsaMinBits"
            policy.minBits == DEFAULT_RSA_BITS && policy.justification != null -> "rsaMinBitsJustification"
            policy.minBits != DEFAULT_RSA_BITS &&
                policy.justification?.matches(JUSTIFICATION) != true -> "rsaMinBitsJustification"
            else -> return
        }
        throw InitializationFailed(ErrorCode.OIDC_CONFIGURATION_INVALID, parameter = parameter)
    }

    private fun applyRestore(request: InitializationRequest) {
        val notice = request.restore ?: return
        val early = defect == EntryDefect.LIFE_PARTICIPANT_RESTORES_BEFORE_AUDIT
        if (!early && defect != EntryDefect.LIFE_PARTICIPANT_SKIPS_AUDIT_RESTORE) effects.restoreAudit(notice)
        participants.forEach { it.applyRestore(notice, tenants.toSet()) }
        if (early) effects.restoreAudit(notice)
    }

    private fun applyArchive() {
        if (!archiveEnabled && defect != EntryDefect.LIFE_PARTICIPANT_MARKS_WHEN_DISABLED) return
        val selected = if (defect == EntryDefect.LIFE_PARTICIPANT_MARKS_FIRST_TENANT) tenants.take(1) else tenants
        for (tenantId in selected) {
            val early = defect == EntryDefect.LIFE_PARTICIPANT_MARKS_BEFORE_DELETION
            if (!early && defect != EntryDefect.LIFE_PARTICIPANT_SKIPS_DELETION_REPLAY) {
                effects.replayDeletionLog(tenantId)
            }
            participants.forEach { participant ->
                try {
                    participant.applyArchivedMarks(tenantId)
                } catch (failure: InitializationFailed) {
                    if (defect != EntryDefect.LIFE_PARTICIPANT_IGNORES_MARK_ERROR) throw failure
                }
            }
            if (early) effects.replayDeletionLog(tenantId)
        }
    }

    private fun recordIssuerPolicies(read: List<ReadPolicies>) {
        val policies = if (defect == EntryDefect.LIFE_PARTICIPANT_READS_POLICIES_AGAIN) {
            read.flatMap { it.participant.issuerKeyPolicies() }
        } else {
            read.flatMap { it.policies }
        }
        if (policies.isEmpty()) return
        if (defect != EntryDefect.LIFE_PARTICIPANT_SKIPS_ISSUER_SETTINGS) effects.commitIssuerPolicies(policies)
        if (defect == EntryDefect.LIFE_PARTICIPANT_ACKNOWLEDGES_EARLY) acknowledge(read)
        if (defect != EntryDefect.LIFE_PARTICIPANT_SKIPS_ISSUER_AUDIT) {
            policies.filter { it.minBits != DEFAULT_RSA_BITS }.forEach(::appendIssuerAudit)
        }
    }

    private fun appendIssuerAudit(policy: IssuerKeyPolicy) {
        val scope = when (val permitted = policy.tenants) {
            PermittedTenants.All -> tenants
            is PermittedTenants.Only -> tenants.filter { it in permitted.tenantIds }
        }
        (scope + listOf(null)).forEach { effects.appendIssuerAudit(it, policy) }
    }

    fun verifyAudit(verification: () -> List<ChainVerification>?): List<ChainVerification>? =
        effects.verifyAudit(verification)

    fun deviations(read: List<ReadPolicies>): List<TokenKeyDeviation> = read.flatMap { group ->
        group.policies.filter { it.minBits != DEFAULT_RSA_BITS }.map {
            TokenKeyDeviation(it.issuer, it.minBits, DEFAULT_RSA_BITS, requireNotNull(it.justification))
        }
    }

    fun acknowledge(read: List<ReadPolicies>) {
        read.filter { group -> group.policies.any { it.minBits != DEFAULT_RSA_BITS } }
            .forEach { it.participant.issuerKeyPoliciesRecorded() }
    }

    fun start(inReady: Boolean) {
        when {
            inReady -> {
                participants.forEach { it.startWorkers() }
                released = true
            }
            defect == EntryDefect.LIFE_PARTICIPANT_STARTS_EARLY ||
                defect == EntryDefect.LIFE_PARTICIPANT_DELIVERS_LATE_START -> participants.forEach { it.startWorkers() }
            defect == EntryDefect.LIFE_PARTICIPANT_LATE_START -> lateRelease = true
        }
    }

    fun stop() {
        if (defect != EntryDefect.LIFE_PARTICIPANT_OMITS_STOP) participants.forEach { it.stopWorkers() }
        released = false
        lateRelease = false
    }

    data class ReadPolicies(val participant: InitializationParticipant, val policies: List<IssuerKeyPolicy>)

    private companion object {
        const val MIN_RSA_BITS = 2048
        const val MAX_RSA_BITS = 4096
        val JUSTIFICATION = Regex("[A-Za-z0-9._:/-]{1,128}")
    }
}
