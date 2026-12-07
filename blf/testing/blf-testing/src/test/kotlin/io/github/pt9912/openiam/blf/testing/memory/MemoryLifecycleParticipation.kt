package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IssuerKeyPolicy
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.PermittedTenants
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TokenKeyDeviation
import io.github.pt9912.openiam.blf.testing.InitializationHold
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationFixture
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationObservation
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationObservation.Phase
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Haltepunkt vor einem Schritt. Das eigentliche Teilnehmersignal läuft außerhalb des Haltepunkts. */
internal class LifecycleHold : InitializationHold {
    @Volatile
    override var reached = false
        private set

    private val released = CountDownLatch(1)

    fun awaitRelease() {
        reached = true
        released.await(20, TimeUnit.SECONDS)
    }

    override fun release() = released.countDown()
}

/** Teilnehmer und beobachtbare Anschlussstellen im Speicher, serialisiert über die Sperre von [lifecycle]. */
internal class MemoryLifecycleParticipation(
    private val lifecycle: MemoryLifecycle,
    private val defect: EntryDefect?,
) : LifecycleParticipationFixture {
    private var participants = emptyList<InitializationParticipant>()
    private var available = emptySet<String>()
    private var archiveEnabled = true
    private var tenants = emptyList<TenantId>()
    private var notify: (LifecycleParticipationObservation) -> Unit = {}
    private var nextAuditFails = false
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
        notify = listener
    }

    override fun failNextIssuerAudit() {
        nextAuditFails = true
    }

    override fun holdBeforeStartSignal(): InitializationHold = LifecycleHold().also { beforeStart = it }

    override fun holdBeforeStopSignal(): InitializationHold = LifecycleHold().also { beforeStop = it }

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
        val read = validate()
        if (defect == EntryDefect.LIFE_PARTICIPANT_STORED_EARLY) participants.forEach { it.checkStoredConfiguration() }
        notify(Phase.TYPES_REGISTERED)
        notify(Phase.PERSISTENCE_CHECKED)
        if (archiveEnabled) notify(Phase.ARCHIVE_CHECKED)
        if (defect != EntryDefect.LIFE_PARTICIPANT_STORED_EARLY) participants.forEach { it.checkStoredConfiguration() }
        applyRestore(request)
        participants.forEach { it.recordInstallationSettings() }
        recordIssuerPolicies(read)
        applyArchive()
        if (request.restore != null) notify(Phase.AUDIT_VERIFIED)
        return read
    }

    private fun validate(): List<ReadPolicies> {
        val ordered = if (defect == EntryDefect.LIFE_PARTICIPANT_REVERSES_BINDINGS) participants.reversed() else participants
        ordered.forEach { participant ->
            val missing = participant.requiredPorts().firstOrNull { it !in available }
            if (missing != null && defect != EntryDefect.LIFE_PARTICIPANT_IGNORES_REQUIRED) {
                val name = if (defect == EntryDefect.LIFE_PARTICIPANT_WRONG_REQUIRED_NAME) null else missing
                throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = name)
            }
        }
        ordered.forEach { it.validateConfiguration() }
        return ordered.map { ReadPolicies(it, it.issuerKeyPolicies().toList()) }
    }

    private fun applyRestore(request: InitializationRequest) {
        val notice = request.restore ?: return
        val early = defect == EntryDefect.LIFE_PARTICIPANT_RESTORES_BEFORE_AUDIT
        if (!early) notify(Phase.AUDIT_RESTORE_COMMITTED)
        participants.forEach { it.applyRestore(notice) }
        if (early) notify(Phase.AUDIT_RESTORE_COMMITTED)
    }

    private fun applyArchive() {
        if (!archiveEnabled && defect != EntryDefect.LIFE_PARTICIPANT_MARKS_WHEN_DISABLED) return
        val selected = if (defect == EntryDefect.LIFE_PARTICIPANT_MARKS_FIRST_TENANT) tenants.take(1) else tenants
        for (tenantId in selected) {
            val early = defect == EntryDefect.LIFE_PARTICIPANT_MARKS_BEFORE_DELETION
            if (!early) notify(LifecycleParticipationObservation.DeletionApplied(tenantId))
            participants.forEach { participant ->
                if (defect == EntryDefect.LIFE_PARTICIPANT_IGNORES_MARK_ERROR) {
                    try {
                        participant.applyArchivedMarks(tenantId)
                    } catch (_: InitializationFailed) {
                        Unit
                    }
                } else {
                    participant.applyArchivedMarks(tenantId)
                }
            }
            if (early) notify(LifecycleParticipationObservation.DeletionApplied(tenantId))
        }
    }

    private fun recordIssuerPolicies(read: List<ReadPolicies>) {
        val policies = if (defect == EntryDefect.LIFE_PARTICIPANT_READS_POLICIES_AGAIN) {
            read.flatMap { it.participant.issuerKeyPolicies() }
        } else {
            read.flatMap { it.policies }
        }
        if (policies.isEmpty()) return
        notify(LifecycleParticipationObservation.IssuerSettingsCommitted(policies))
        if (defect == EntryDefect.LIFE_PARTICIPANT_ACKNOWLEDGES_EARLY) acknowledge(read)
        for (policy in policies.filter { it.minBits != DEFAULT_BITS }) {
            if (nextAuditFails) {
                nextAuditFails = false
                throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE)
            }
            val scope = when (val permitted = policy.tenants) {
                PermittedTenants.All -> tenants
                is PermittedTenants.Only -> tenants.filter { it in permitted.tenantIds }
            }
            (scope + listOf(null)).forEach {
                notify(LifecycleParticipationObservation.IssuerDeviationAudited(
                    it, policy.issuer, policy.minBits, requireNotNull(policy.justification),
                ))
            }
        }
    }

    fun deviations(read: List<ReadPolicies>): List<TokenKeyDeviation> = read.flatMap { group ->
        group.policies.filter { it.minBits != DEFAULT_BITS }.map {
            TokenKeyDeviation(it.issuer, it.minBits, DEFAULT_BITS, requireNotNull(it.justification))
        }
    }

    fun acknowledge(read: List<ReadPolicies>) {
        read.filter { group -> group.policies.any { it.minBits != DEFAULT_BITS } }
            .forEach { it.participant.issuerKeyPoliciesRecorded() }
    }

    fun start(inReady: Boolean) {
        when {
            inReady -> {
                participants.forEach { it.startWorkers() }
                released = true
            }
            defect == EntryDefect.LIFE_PARTICIPANT_STARTS_EARLY -> participants.forEach { it.startWorkers() }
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
        const val DEFAULT_BITS = 3000
    }
}
