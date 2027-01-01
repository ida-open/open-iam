package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.ExpiredLeaseSlot
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.TenantRun
import io.github.pt9912.openiam.blf.model.checked
import io.github.pt9912.openiam.blf.model.provisioningBackoff
import io.github.pt9912.openiam.blf.model.checkTransactionAttempts
import io.github.pt9912.openiam.blf.model.withoutStand
import io.github.pt9912.openiam.blf.model.WorkFailure
import java.time.Duration
import java.util.UUID
import kotlin.random.Random

/** Ausgang der Verarbeitung; `RESTING`: Der Mandant ist nicht `ACTIVE`, der Auftrag bleibt unverändert. */
enum class JobOutcome { COMPLETED, DISCARDED, RETRY, QUARANTINED, RESTING }

/**
 * Umsetzung von `BackgroundWorkPort` für `RECALCULATION` (SPEC-486, SPEC-004, SPEC-213), im Systemkontext.
 *
 * Je Mandant: [claim] übernimmt in einer Transaktion bis zu [claimSize] fällige Aufträge — je Auftrag `IN_PROGRESS`,
 * `attempts` + 1, `leaseVersion` + 1 und Lease bis jetzt plus [leaseDuration], per Compare-and-Set auf die
 * `leaseVersion` — und schreibt fest, bevor einer verarbeitet wird; ein Auftrag mit `attempts` ab [maxAttempts] geht
 * statt dessen nach `QUARANTINED`. Danach verarbeitet [process] jeden in eigener Transaktion: Er rechnet die
 * berechneten Attribute des Stands am Objekt, schreibt sie zurück und setzt `COMPLETED` per Compare-and-Set auf die
 * eigene `leaseVersion`. Scheitert das Compare-and-Set, rollt das Zurückschreiben mit zurück, und das Ergebnis ist
 * verworfen. Ein Fehler setzt den Auftrag nach `PENDING` mit Backoff nach `PROVISIONING_BACKOFF` bzw. ab [maxAttempts]
 * nach `QUARANTINED`. `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` stellen den Versuchszähler wieder her
 * (SPEC-382 Nr. 7), ihre Wartezeit folgt der `leaseVersion`; jeden so gebuchten Durchlauf melden nach dem Commit die
 * [RecalculationDeferralSignals]. In einem Mandanten, der nicht `ACTIVE` ist, ruht die Arbeit (SPEC-301 Nr. 6 a)):
 * Übernahme, Verarbeitung und Fehlerpfad sperren zuerst den Rechtezähler, dann den Mandantensatz. Die Verarbeitung gleicht
 * den vorbereiteten Stand nach den Sperren ab. Ein Konflikt beginnt mit frischer Vorbereitung. Jede Operation
 * versucht ihre Transaktion höchstens [transactionAttempts] mal (SPEC-441 Nr. 2 e)).
 *
 * Die Lease hat die bei Übernahme gesetzte Dauer. Der Abschluss schreibt Berechnungsstände fest und entfernt
 * die Auftragskennung aus offenen Ursachen vor der Sperre des Audit-Kettenkopfs.
 */
class RecalculationRunner(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    jobs: RecalculationStore,
    objects: ObjectStore,
    stands: RuleStands,
    private val writer: ObjectComponent,
    private val clock: Clock,
    private val counters: CounterStore,
    rights: RecalculationRightsSource,
    private val claimSize: Int = RECALCULATION_CLAIM_SIZE,
    private val leaseDuration: Duration = ORDER_LEASE_DURATION,
    private val maxAttempts: Int = MAX_RECALC_ATTEMPTS,
    private val random: Random = Random.Default,
    private val transactionAttempts: Int = ObjectComponent.TRANSACTION_MAX_ATTEMPTS,
    provenanceOutbox: OutboxStore? = null,
    relations: RelationStore? = null,
    guard: RightsChangeGuard? = null,
    evaluation: PolicyDataSource? = null,
    observability: ObservabilityPort? = null,
) : BackgroundWorkPort {
    private val frameworkLog = FrameworkLog(observability, clock, RecalculationRunner::class.java.name)
    private val barrier = ActivityBarrier(frameworkLog)
    private val deferralSignals = RecalculationDeferralSignals(observability, clock)
    private val tenantRun = TenantRun(frameworkLog, clock, "blf.work.tenant.failed")

    private val jobs = jobs.checked()
    private val objects = objects.checked()
    private val expired = ExpiredLeaseSlot(clock)
    private val priority = RecalculationPriority(this.jobs)
    private val productiveRights = guard?.let { RecalculationRightCheck(it, this.jobs, clock) }
    private val preparation = RecalculationPreparation(
        stands, rights, writer, this.objects, relations?.checked(), priority, productiveRights != null, evaluation,
    )
    private val proof = provenanceOutbox?.let { InitialCalculationProof(this.jobs, it) }

    init {
        require(claimSize >= 1) { "claimSize ist mindestens 1 (SPEC-510)" }
        require(maxAttempts >= 1) { "maxAttempts ist mindestens 1" }
        checkTransactionAttempts(transactionAttempts)
    }

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        if (unitOfWork is ModuleWriteSession && !unitOfWork.ready) throw BlfException(ErrorCode.NOT_INITIALIZED)
        barrier.check(work.name, scope)
        if (work != BackgroundWork.RECALCULATION) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        return when (scope) {
            is WorkScope.Tenant -> tenantRun.one("RECALCULATION", scope.tenantId) {
                runTenant(it, unknownIsError = true)
            }
            WorkScope.AllTenants -> allTenants()
            WorkScope.Installation ->
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
    }

    /** SPEC-486 Nr. 1 a) und b): je Mandant eine Gruppe; ein Ausfall eines Mandanten hält die übrigen nicht auf. */
    private fun allTenants(): WorkResult {
        val listed = persistence {
            retrying(TransactionScope.Installation) { tx -> tenants.list(tx, TenantState.ACTIVE) }
        }
        return tenantRun.all("RECALCULATION", listed.map { it.tenantId }) { tenantId ->
            runTenant(tenantId, unknownIsError = false)
        }
    }

    private fun runTenant(tenantId: TenantId, unknownIsError: Boolean): WorkResult {
        val result = expired.during(worker = true) { attempt ->
            val batch = claimBatch(tenantId, unknownIsError, attempt) ?: return@during null
            val count = batch.claimed.count { job ->
                WorkFailure.counted { process(job) } !in setOf(JobOutcome.DISCARDED, JobOutcome.RESTING)
            }
            count to batch.deferred
        } ?: return WorkResult(0, false)
        return WorkResult(result.first, more = hasDueJobs(tenantId, result.second))
    }

    /** Sucht im aktiven Mandanten fällige, frei sperrbare Arbeit außer den gelesenen, unverändert gelassenen. */
    private fun hasDueJobs(tenantId: TenantId, deferred: Set<RecalculationJob>): Boolean = persistence {
        retrying(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            if (!active(tx, tenantId)) return@retrying false
            val skipped = deferred.toMutableSet()
            var candidates = jobs.due(tx, tenantId, clock.now(), limit = skipped.size + 1)
            while (candidates.any { it !in skipped }) {
                for (job in candidates) {
                    if (job in skipped) continue
                    if (job.status != RecalculationStatus.IN_PROGRESS || !expired.busy()) return@retrying true
                    skipped += job
                }
                candidates = jobs.due(tx, tenantId, clock.now(), limit = skipped.size + 1)
            }
            false
        }
    }

    /**
     * Übernimmt fällige Aufträge des Mandanten in einer Transaktion; `null`, wenn die Arbeit im Mandanten ruht.
     * Geliefert werden die übernommenen mit ihrer neuen `leaseVersion`.
     */
    fun claim(tenantId: TenantId, unknownIsError: Boolean = true): List<RecalculationJob>? =
        expired.during(worker = false) { claimBatch(tenantId, unknownIsError, it)?.claimed }

    private fun claimBatch(tenantId: TenantId, unknownIsError: Boolean, slot: ExpiredLeaseSlot.Attempt): ClaimBatch? =
        messmarke(EngineMarke.QUEUE_CLAIM, ergebnis = {
            when {
                it == null -> "SKIPPED"
                it.claimed.isEmpty() -> "EMPTY"
                else -> "OK"
            }
        }, anzahl = { it?.claimed?.size ?: -1 }) { claimJobs(tenantId, unknownIsError, slot) }

    private fun claimJobs(
        tenantId: TenantId, unknownIsError: Boolean, slot: ExpiredLeaseSlot.Attempt,
    ): ClaimBatch? = persistence {
        retrying(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            slot.release()
            val tenant = tenants.find(tx, tenantId, LockMode.SHARED)
            if (tenant == null || tenant.state == TenantState.DELETED) {
                if (unknownIsError) throw BlfException(ErrorCode.TENANT_UNKNOWN) else return@retrying null
            }
            if (tenant.state != TenantState.ACTIVE) return@retrying null
            claimDue(tx, tenantId, slot)
        }
    }?.also { batch -> batch.uncounted.forEach { (job, code) -> deferralSignals.deferred(job, code) } }

    /**
     * Liest fällige Aufträge in Runden, bis die Gruppe [claimSize] übernommene oder bei abgelaufener letzter Lease
     * geschriebene Aufträge hat oder eine Runde keinen neuen liefert. Ein gelesener Auftrag, den die Übernahme weder
     * übernimmt noch ändert, zählt nicht zur Gruppe; die nächste Runde liest hinter ihm weiter (SPEC-004 j), „Gelesen
     * und unverändert“). Ist die Gruppe voll, bleibt jeder weitere gelesene Auftrag unberührt fällig, gleich wie viele
     * neue das Fenster einer Runde enthält.
     */
    private fun claimDue(tx: Transaction, tenantId: TenantId, slot: ExpiredLeaseSlot.Attempt): ClaimBatch {
        val group = Group(tx, slot)
        val seen = mutableSetOf<UUID>()
        while (group.remaining > 0) {
            val limit = group.unchanged.size + group.remaining
            val fresh = jobs.due(tx, tenantId, group.now, limit).filter { it.jobId !in seen }
            if (fresh.isEmpty()) break
            for (job in fresh) {
                seen += job.jobId
                if (!group.add(job)) return group.batch()
            }
        }
        return group.batch()
    }

    private inner class Group(private val tx: Transaction, private val slot: ExpiredLeaseSlot.Attempt) {
        val now = clock.now()
        private val claimed = mutableListOf<RecalculationJob>()
        val unchanged = mutableSetOf<RecalculationJob>()
        private val uncounted = mutableListOf<Pair<RecalculationJob, ErrorCode>>()
        private var written = 0
        val remaining get() = claimSize - claimed.size - written

        fun batch() = ClaimBatch(claimed, unchanged, uncounted)

        /** Falsch beendet das Lesen an der Gruppengrenze (SPEC-486 Nr. 5 e)). */
        fun add(job: RecalculationJob): Boolean {
            val elapsed = job.status == RecalculationStatus.IN_PROGRESS
            if (elapsed && slot.busy()) return skip(job)
            if (job.attempts >= maxAttempts) return finish(job, elapsed)
            val alone = elapsed || job.attempts == maxAttempts - 1
            if (alone && claimed.isNotEmpty()) return false
            if (elapsed && !slot.reserve(now.plus(leaseDuration))) return skip(job)
            val taken = job.copy(
                status = RecalculationStatus.IN_PROGRESS, attempts = job.attempts + 1,
                leaseVersion = job.leaseVersion + 1, leaseUntil = now.plus(leaseDuration),
            )
            if (!jobs.update(tx, job.tenantId, taken, job.leaseVersion)) return skip(job)
            claimed += taken
            return !alone && remaining > 0
        }

        /** Beendet ohne Übernahme und ohne eigene Gruppe. Der Platz ist nach der Prüfung wieder frei. */
        private fun finish(job: RecalculationJob, elapsed: Boolean): Boolean {
            if (elapsed && !slot.reserveCheck(ORDER_LEASE_DURATION)) return skip(job)
            val recovered = recoverExhausted(tx, job, slot) ?: return skip(job)
            recovered.deferral?.let { uncounted += job to it }
            slot.release()
            written++
            return remaining > 0
        }

        private fun skip(job: RecalculationJob): Boolean {
            slot.release()
            unchanged += job
            return true
        }
    }

    /**
     * Die abgelaufene letzte Lease prüft den Ladevorgang erneut und erfasst dessen Ausgang (SPEC-442 Nr. 3). Liefert
     * den geschriebenen Ausgang; bleibt der Auftrag unverändert, `null`.
     */
    private fun recoverExhausted(tx: Transaction, job: RecalculationJob, slot: ExpiredLeaseSlot.Attempt): JobFailure? {
        val failure = if (job.status == RecalculationStatus.IN_PROGRESS) {
            slot.verify({ finishExpired(job) }) { expireFailure(tx, job) }
        } else JobFailure()
        return failure?.takeIf { recordFailure(tx, job, it) != JobOutcome.DISCARDED }
    }

    /** Die Folge-Transaktion prüft den gesperrten Stand ohne erneutes Laden der Regeln (SPEC-486 Nr. 5 f)). */
    private fun finishExpired(job: RecalculationJob) {
        retrying(TransactionScope.Tenant(job.tenantId)) { tx ->
            counters.lock(tx, job.tenantId, CounterKey.Rights, CounterMode.SHARED)
            if (!active(tx, job.tenantId)) return@retrying
            val current = jobs.find(tx, job.tenantId, job.jobId, forUpdate = true) ?: return@retrying
            val deadline = current.leaseUntil ?: return@retrying
            if (held(job, current) && current.attempts == job.attempts && deadline == job.leaseUntil &&
                deadline <= clock.now()
            ) recordFailure(tx, current, JobFailure())
        }
    }

    /**
     * Den Stand trägt allein eine Abweisung, die ein Ladevertrag vermerkt hat ([LoadRejections], SPEC-041 i)); jede
     * andere `BlfException` gilt nach ihrem Code, eine Ladeabweisung eines anderen Vertrags ohne Stand.
     */
    private fun expireFailure(tx: Transaction, job: RecalculationJob): JobFailure? = LoadRejections.within {
        try {
            preparation.checkReloads(tx, job)
            JobFailure()
        } catch (failure: BlfException) {
            loadFailure(failure) ?: when (failure.code) {
                ErrorCode.RULE_SNAPSHOT_UNAVAILABLE -> JobFailure()
                ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED -> null
                else -> throw withoutStand(failure)
            }
        }
    }

    /** Verarbeitet einen von [claim] übernommenen Auftrag. */
    fun process(job: RecalculationJob): JobOutcome =
        messmarke(EngineMarke.JOB, ergebnis = JobOutcome::name) { processJob(job) }

    /** Den Stand trägt allein eine Abweisung, die ein Ladevertrag vermerkt hat ([LoadRejections], SPEC-041 i)). */
    private fun processJob(job: RecalculationJob): JobOutcome = LoadRejections.within {
        try {
            val scope = TransactionScope.Tenant(job.tenantId)
            retryConflicts {
                messmarke(EngineMarke.JOB_ATTEMPT, ergebnis = JobOutcome::name) {
                    val prepared = unitOfWork.execute(scope) { tx -> prepare(tx, job) }
                    unitOfWork.execute(scope) { tx -> complete(tx, job, prepared) }
                }
            }.also { if (it == JobOutcome.RETRY) deferralSignals.deferred(job, ErrorCode.POLICY_LIMIT_EXCEEDED) }
        } catch (inactive: InactiveTenant) {
            JobOutcome.RESTING
        } catch (fenced: Fenced) {
            JobOutcome.DISCARDED
        } catch (failure: RuntimeException) {
            val load = (failure as? BlfException)?.let(::loadFailure)
            when {
                load != null -> fail(job, load)
                failure is TransactionFailed && failure.kind == TransactionFailed.Kind.OUTCOME_UNKNOWN ->
                    JobOutcome.DISCARDED
                else -> fail(job, JobFailure(deferral(failure)))
            }
        }
    }

    private fun prepare(tx: Transaction, job: RecalculationJob): RecalculationPreparation.Prepared? {
        val current = jobs.find(tx, job.tenantId, job.jobId, forUpdate = false) ?: return null
        if (!held(job, current)) return null
        val stored = objects.find(tx, current.tenantId, current.typeId, current.objectId, forUpdate = false)
        return preparation.prepare(tx, current, stored)
    }

    private fun complete(
        tx: Transaction,
        job: RecalculationJob,
        prepared: RecalculationPreparation.Prepared?,
    ): JobOutcome {
        val tenantId = job.tenantId
        counters.lock(tx, tenantId, CounterKey.Rights, prepared?.mode ?: CounterMode.SHARED)
        if (!active(tx, tenantId)) throw InactiveTenant()
        checkInputs(tx, tenantId, prepared)
        val current = jobs.find(tx, tenantId, job.jobId, forUpdate = true) ?: throw Fenced()
        if (!held(job, current)) throw Fenced()
        if (prepared == null) throw changed()
        return completeHeld(tx, current, prepared)
    }

    /** Die Eingaben der Vorbereitung gelten unter der Rechtezählersperre unverändert fort. */
    private fun checkInputs(tx: Transaction, tenantId: TenantId, prepared: RecalculationPreparation.Prepared?) {
        val inputs = prepared?.inputs ?: return
        if (inputs != preparation.current(tx, tenantId, verifyRights = inputs.rights != null)) throw changed()
    }

    private fun completeHeld(
        tx: Transaction,
        current: RecalculationJob,
        prepared: RecalculationPreparation.Prepared,
    ): JobOutcome {
        val check = productiveRights.takeIf { prepared.relevant.isNotEmpty() }
        val handles = check?.open(tx, current)
        val stored = lockBasis(tx, current, prepared)
        if (stored?.version != prepared.objectVersion) throw changed()
        val update = prepared.changed
        val held = if (stored == null) emptySet() else {
            val unchanged = prepared.attributes.filterTo(mutableSetOf()) {
                stored.properties[it] == (update ?: stored).properties[it]
            }
            productiveRights?.heldUnchanged(tx, current, stored, unchanged).orEmpty()
        }
        if (stored == null || update == null) {
            if (stored != null && prepared.attributes.isNotEmpty()) {
                val causes = writer.writeBack.causes(tx, current, prepared.attributes - held, prepared.standInputs,
                    prepared.pathFailures)
                writer.writeBack.confirm(tx, stored, causes)
            }
            recordStand(tx, current, prepared)
            finish(tx, current)
            if (stored != null && held.isNotEmpty()) {
                writer.writeBack.auditRejectedWrite(tx, current, stored, held, ErrorCode.OWN_ADVANTAGE_REJECTED,
                    prepared.evaluations)
            }
            return JobOutcome.COMPLETED
        }
        val decision = check?.check(tx, current, checkNotNull(handles), stored, update, prepared)
        recordStand(tx, current, prepared)
        if (decision != null) return writeCompared(tx, current, stored, prepared, decision, held)
        writeWithoutGuard(tx, current, stored, prepared, update, held)
        return JobOutcome.COMPLETED
    }

    /**
     * Jeder Ausgang, der Werte schreibt, bestätigt oder zurückhält, hält die Aktivierungsfolge für jedes gerechnete
     * Attribut fest, auch vor einer Wiederholung an der Grenze. `POLICY_UNAVAILABLE` hält keine fest.
     */
    private fun recordStand(tx: Transaction, current: RecalculationJob, prepared: RecalculationPreparation.Prepared) {
        prepared.standSequence?.let { priority.record(tx, current, it, prepared.attributes) }
    }

    private fun writeWithoutGuard(
        tx: Transaction, current: RecalculationJob, stored: ObjectInstance,
        prepared: RecalculationPreparation.Prepared, changed: ObjectInstance, held: Set<String>,
    ) {
        if (prepared.relevant.isNotEmpty()) proof?.check(tx, current, stored, prepared)
        val auditAttributes = (if (proof == null) emptySet() else prepared.relevant) + held
        val causes = writer.writeBack.causes(tx, current, prepared.attributes - held, prepared.standInputs,
            prepared.pathFailures)
        val reason = ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { held.isNotEmpty() }
        writer.writeBack.write(tx, current, stored, changed, causes, auditAttributes, prepared.evaluations, reason) {
            finish(tx, current)
        }
    }

    private fun writeCompared(
        tx: Transaction, current: RecalculationJob, stored: ObjectInstance,
        prepared: RecalculationPreparation.Prepared, decision: RecalculationRightCheck.Decision, held: Set<String>,
    ): JobOutcome {
        val retry = decision.reason == ErrorCode.POLICY_LIMIT_EXCEEDED
        val settle = {
            if (retry) {
                if (recordFailure(tx, current, JobFailure(decision.reason)) != JobOutcome.RETRY) throw Fenced()
            } else {
                finish(tx, current)
            }
        }
        val evaluations = (prepared.evaluations + decision.evaluations)
            .sortedWith(compareBy({ it.packageId }, { it.rulePackageVersion }))
        val update = decision.changed
        val causes = writer.writeBack.causes(tx, current, decision.written - held, prepared.standInputs,
            prepared.pathFailures) + decision.supplements
        val reason = decision.reason ?: ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { held.isNotEmpty() }
        val auditAttributes = prepared.relevant + held
        if (update == null) {
            writer.writeBack.confirm(tx, stored, causes)
            settle()
            reason?.let { writer.writeBack.auditRejectedWrite(tx, current, stored, auditAttributes, it, evaluations) }
        } else {
            writer.writeBack.write(tx, current.copy(causes = decision.causes), stored, update, causes,
                auditAttributes, evaluations, rejection = reason, finish = settle)
        }
        return if (retry) JobOutcome.RETRY else JobOutcome.COMPLETED
    }

    private fun lockBasis(
        tx: Transaction,
        job: RecalculationJob,
        prepared: RecalculationPreparation.Prepared,
    ): ObjectInstance? {
        if (prepared.pathObjects.isEmpty()) {
            return objects.find(tx, job.tenantId, job.typeId, job.objectId, forUpdate = true)
        }
        val root = ReadObject(job.typeId, job.objectId)
        val locked = prepared.pathObjects.sortedWith(compareBy({ it.typeId }, { it.id.toString() })).associateWith {
            objects.find(tx, job.tenantId, it.typeId, it.id, forUpdate = true) ?: throw changed()
        }
        val source = locked.getValue(root)
        if (preparation.prepare(tx, job, source) != prepared) throw changed()
        return source
    }

    private fun finish(tx: Transaction, current: RecalculationJob) {
        val done = current.copy(status = RecalculationStatus.COMPLETED, leaseUntil = null)
        if (!jobs.update(tx, current.tenantId, done, expectedLeaseVersion = current.leaseVersion)) throw Fenced()
        jobs.completeJob(tx, current.tenantId, current.jobId)
    }

    private fun held(job: RecalculationJob, current: RecalculationJob): Boolean =
        current.status == RecalculationStatus.IN_PROGRESS && current.leaseVersion == job.leaseVersion

    private fun changed() = TransactionFailed(TransactionFailed.Kind.CONFLICT)

    /** Der Code, wenn der Durchlauf nicht als Versuch zählt (SPEC-382 Nr. 7). */
    private fun deferral(failure: RuntimeException): ErrorCode? = (failure as? BlfException)?.code
        ?.takeIf { it == ErrorCode.POLICY_UNAVAILABLE || it == ErrorCode.POLICY_LIMIT_EXCEEDED }

    /** Mit [deferral] zählt der Durchlauf nicht als Versuch; es ist der Code an Zähler und Logeintrag. */
    private data class JobFailure(
        val deferral: ErrorCode? = null,
        val rejection: Pair<RejectedStand, ErrorCode>? = null,
    ) {
        val countsAttempt get() = deferral == null
    }

    private fun loadFailure(failure: BlfException): JobFailure? = when {
        !LoadRejections.noted(failure) -> null
        failure is RejectedModelLoad -> modelFailure(failure)
        failure is RejectedRulePackageLoad -> ruleFailure(failure)
        else -> null
    }

    private fun modelFailure(failure: RejectedModelLoad) =
        JobFailure(ErrorCode.POLICY_UNAVAILABLE, rejection = failure.stand to failure.code)

    private fun ruleFailure(failure: RejectedRulePackageLoad) =
        JobFailure(deferral(failure), failure.rejectedStand to failure.code)

    private fun fail(job: RecalculationJob, result: JobFailure): JobOutcome = try {
        retrying(TransactionScope.Tenant(job.tenantId)) { tx ->
            counters.lock(tx, job.tenantId, CounterKey.Rights, CounterMode.SHARED)
            if (!active(tx, job.tenantId)) return@retrying JobOutcome.RESTING
            val current = jobs.find(tx, job.tenantId, job.jobId, forUpdate = true)
            if (current == null || !held(job, current)) return@retrying JobOutcome.DISCARDED
            recordFailure(tx, current, result)
        }
    } catch (failure: RuntimeException) {
        JobOutcome.DISCARDED
    }.also { outcome -> if (outcome == JobOutcome.RETRY) result.deferral?.let { deferralSignals.deferred(job, it) } }

    /** Schreibt Status per Lease-CAS und Ladeaudit atomar. Ein ungezählter Fehler nimmt die Erhöhung zurück. */
    private fun recordFailure(tx: Transaction, current: RecalculationJob, result: JobFailure): JobOutcome {
        val next = if (result.countsAttempt && current.attempts >= maxAttempts) {
            current.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null)
        } else {
            current.copy(
                status = RecalculationStatus.PENDING,
                attempts = if (result.countsAttempt) current.attempts else current.attempts - 1,
                leaseUntil = null,
                nextRunAt = clock.now().plus(backoff(if (result.countsAttempt) current.attempts else takeovers(current))),
            )
        }
        if (!jobs.update(tx, current.tenantId, next, expectedLeaseVersion = current.leaseVersion)) {
            return JobOutcome.DISCARDED
        }
        result.rejection?.let { (stand, code) -> writer.writeBack.auditRejectedStand(tx, current, stand, code) }
        return if (next.status == RecalculationStatus.QUARANTINED) JobOutcome.QUARANTINED else JobOutcome.RETRY
    }

    /** Die Zahl der Übernahmen von [job]; sie wächst auch, wenn der Durchlauf nicht als Versuch zählt (SPEC-004 h)). */
    private fun takeovers(job: RecalculationJob): Int = job.leaseVersion.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    /** Wartezeit nach dem Versuch [attempt] bzw. der so vielten Übernahme ([provisioningBackoff]). */
    internal fun backoff(attempt: Int): Duration = provisioningBackoff(attempt, random)

    /** Der Mandant ist `ACTIVE`; sein Satz bleibt bis zum Ende der Transaktion geteilt gesperrt. */
    private fun active(tx: Transaction, tenantId: TenantId): Boolean =
        tenants.find(tx, tenantId, LockMode.SHARED)?.state == TenantState.ACTIVE

    /**
     * Führt [work] aus und bei `CONFLICT` erneut, insgesamt höchstens [transactionAttempts] mal (SPEC-441 Nr. 2 e)).
     */
    private fun <T> retrying(scope: TransactionScope, work: (Transaction) -> T): T =
        retryConflicts { unitOfWork.execute(scope, work) }

    private fun <T> retryConflicts(work: () -> T): T {
        var attempt = 1
        while (true) {
            try {
                return work()
            } catch (failed: TransactionFailed) {
                if (failed.kind != TransactionFailed.Kind.CONFLICT || attempt >= transactionAttempts) throw failed
                attempt++
            }
        }
    }

    private fun <T> persistence(block: () -> T): T = try {
        block()
    } catch (failure: TransactionFailed) {
        throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private class ClaimBatch(val claimed: List<RecalculationJob>, val deferred: Set<RecalculationJob>,
        val uncounted: List<Pair<RecalculationJob, ErrorCode>>)
    private class Fenced : RuntimeException("Lease nicht mehr gehalten")
    private class InactiveTenant : RuntimeException("Mandant ruht")

    companion object {
        /** `RECALCULATION_CLAIM_SIZE` (SPEC-510): Aufträge je Übernahme. */
        const val RECALCULATION_CLAIM_SIZE = 16

        /** `MAX_RECALC_ATTEMPTS` (SPEC-007). */
        const val MAX_RECALC_ATTEMPTS = 8

        /** Lease nach `JOB_RETRY_POLICY` (SPEC-213): `ORDER_LEASE_DURATION` (SPEC-164). */
        val ORDER_LEASE_DURATION: Duration = Duration.ofSeconds(300)
    }
}
