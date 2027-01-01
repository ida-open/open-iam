package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AuditApprovalSigner
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.PackageHold
import io.github.pt9912.openiam.blf.api.PackageLockAuthority
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyModelCompiler
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PublicationParticipation
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleCatalogPort
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.SubmitResult
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.ProcessStateFacts
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Lifecycle
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.PackageKind
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Receipt
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.StandKey
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.requireDepth

import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.Rule
import io.github.pt9912.openiam.blf.model.RulePackage
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.loadRejection
import io.github.pt9912.openiam.blf.model.checkTransactionAttempts
import io.github.pt9912.openiam.blf.rules.DeclaredEventCycles
import io.github.pt9912.openiam.blf.rules.RuleChecker
import io.github.pt9912.openiam.blf.rules.RuleDependency
import java.time.Instant
import java.util.UUID

/**
 * Mandantenkatalog für Regelpakete und signierte Berechtigungsmodelle (SPEC-041, SPEC-384).
 * Die Registry-Snapshots und aktiven Stände sind über die Katalogsicht lesbar. Empfang und Aktivierung
 * prüfen Installation, Geltungsbereich und den übernommenen Freigeberstand. Der Leseweg bindet den
 * gespeicherten Nachweis an die Schlüsselhistorie.
 *
 * `submit` prüft bei Regelpaketen `rulepackage.submit`. Bei einem Modell mit aktivem Vorgänger
 * prüft die Entgegennahme mit alleiniger Autorunterschrift dieselbe Berechtigung (SPEC-384 Nr. 6).
 * Nach der Inhalts- und Nachweisprüfung vergibt die Transaktion die `sequence` und speichert
 * kanonische Form, Signaturen und den Zustand `DRAFT`. Erneute Unterschriften ergänzen den Empfang
 * desselben Stands. Ein anderer Digest zu einer bereits aktivierten Version ist ein Integritätsfehler.
 *
 * `activate` prüft `rulepackage.activate` für Regelpakete. Für eine bekannte Modellkennung tragen
 * Unterschriften, Inhalt und Prüffälle die Aktivierung (SPEC-384 Nr. 5 und 6). Der Modellslot hält
 * die höchste Aktivierungssequenz des Mandanten über Paketkennungen. Ein aktivierter Stand erhält
 * `PUBLISHED`, der abgelöste Stand `RETIRED`. Ein unveränderter aktiver Stand bleibt bestehen.
 *
 * Die Aktivierung erhöht den Rechtezähler vor Mandant und Katalogschlüssel. Entwurfsannahme und
 * Abweisungsaudit nehmen die Sperre geteilt. Eine wiederholte Aktivierung rollt die Erhöhung zurück.
 * `standContent`, `activeModel` und `modelCandidate` prüfen Digest, Bindung und Signaturen beim Laden.
 *
 * Lädt der aktive Stand eines Regelpakets nicht, ersetzt ihn ein späterer Stand desselben Pakets; lädt der eines
 * anderen Pakets nicht, weist die Aktivierung mit dessen Code ab (SPEC-041 f) (4) und (5)).
 *
 * Modellannahme und Modellaktivierung führen `ruleApproval` im Ereignis, einschließlich abgewiesener
 * parsebarer Stände. Bei einem Ladefehler erhält der Transaktionseigner die verworfene Referenz und
 * den Grund für das Ablehnungsaudit nach SPEC-041 i) und SPEC-442.
 *
 * Die Freigebertrennung in der neutralen BLF-Komposition prüft öffentliche Schlüssel und Principals.
 * Grenze: Der allgemeine Personenvergleich und das Installationsmodell liegen bei der erweiterten
 * Komposition. Die Prozessdeklarationen sind bei gebundenem Prozesskern vorhanden. Ein Katalog ohne Prozesskern
 * prüft die Struktur eingehender Prozessdefinitionen und weist ihre Aktivierung ab (SPEC-457 Nr. 3, SPEC-440 Nr. 6 g)).
 */
class RulePackageCatalog private constructor(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    private val authorization: AuthorizationStep,
    private val audit: AuditWriter,
    snapshots: Collection<SchemaSnapshot>,
    private val activationParticipant: ActivationParticipant?,
    private val clock: Clock,
    private val approvals: PackageApprovals,
    private val counters: CounterStore,
    private val ids: () -> UUID = UUID::randomUUID,
    private val maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
    private val modelCompiler: PolicyModelCompiler? = null,
    private val activationJobs: ActivationJobAccess? = null,
    registry: TypeRegistry? = null,
    private val correlationIds: CorrelationIdForm = CorrelationIdForm(),
    private val maxDepth: Int = RulePackageReader.MAX_EXPRESSION_DEPTH,
) : RuleCatalogPort, CatalogView {
    private val barrier = ActivityBarrier(FrameworkLog(null, clock, RulePackageCatalog::class.java.name))
    private val states = PackageStates(records)
    private val types = StaticCatalog(snapshots, registry)
    private val declarations: ProcessDeclarations? get() = activationParticipant?.declarations()
    private val content = PackageContentReader(approvals, maxDepth) { declarations }
    private val regularStands = RegularPackageStands(records, content)
    constructor(
        unitOfWork: UnitOfWork,
        records: RecordStore,
        authorization: AuthorizationStep,
        audit: AuditWriter,
        snapshots: Collection<SchemaSnapshot>,
        activationParticipant: ActivationParticipant?,
        clock: Clock,
        installationId: String,
        allowlist: (TenantId) -> List<AllowlistEntry>,
        counters: CounterStore,
        ids: () -> UUID = UUID::randomUUID,
        maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
        activationJobs: ActivationJobAccess? = null,
        correlationIds: CorrelationIdForm = CorrelationIdForm(),
        maxDepth: Int = RulePackageReader.MAX_EXPRESSION_DEPTH,
    ) : this(
        unitOfWork, records, authorization, audit, snapshots, activationParticipant, clock,
        PackageApprovals(installationId, allowlist), counters, ids, maxAttempts, activationJobs = activationJobs,
        correlationIds = correlationIds, maxDepth = maxDepth,
    )

    /** Verwendet den übernommenen Stand für Empfang und Aktivierung, [legacyKeys] für unversionierte Belege. */
    constructor(
        unitOfWork: UnitOfWork,
        records: RecordStore,
        authorization: AuthorizationStep,
        audit: AuditWriter,
        snapshots: Collection<SchemaSnapshot>,
        activationParticipant: ActivationParticipant?,
        clock: Clock,
        installationId: String,
        allowlist: TenantAllowlist,
        counters: CounterStore,
        legacyKeys: (TenantId) -> List<AllowlistEntry> = { emptyList() },
        modelCompiler: PolicyModelCompiler? = null,
        activationJobs: ActivationJobAccess? = null,
        registry: TypeRegistry? = null,
        correlationIds: CorrelationIdForm = CorrelationIdForm(),
        maxDepth: Int = RulePackageReader.MAX_EXPRESSION_DEPTH,
    ) : this(
        unitOfWork, records, authorization, audit, snapshots, activationParticipant, clock,
        PackageApprovals(installationId, legacyKeys, allowlist), counters, modelCompiler = modelCompiler,
        registry = registry,
        activationJobs = activationJobs,
        correlationIds = correlationIds, maxDepth = maxDepth,
    )

    init {
        checkTransactionAttempts(maxAttempts)
    }

    override fun snapshot(typeId: String): SchemaSnapshot? = types.snapshot(typeId)

    override fun relation(relationTypeId: String) = types.relation(relationTypeId)

    override fun deletionDeclarations(typeId: String) = types.deletionDeclarations(typeId)

    override fun submit(context: SecurityContext, packageFile: ByteArray, approval: PackageApproval): SubmitResult {
        approvals.requireReady()
        barrier.check("RuleCatalogPort.submit", context)
        val tenantId = checkForm(context)
        return transaction(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            val head = try {
                Result.success(PackageEnvelope.read(packageFile))
            } catch (failure: PackageFormatException) {
                Result.failure(failure)
            }
            val model = head.getOrNull()?.isModel == true
            val signed = approval.author != null && approval.approver != null
            if (!model || (!signed && states.activeModel(tx, tenantId) != null)) {
                authorization.authorize(tx, caller, listOf(Question(SUBMIT, Resource(ResourceKind.TENANT, null))))
            }
            val parsed = head.getOrNull()
            val packageId = parsed?.packageId ?: RulePackageReader.packageIdOf(packageFile)
            val rejection = Rejection(caller, packageId, version = null,
                parsed?.takeIf { it.isModel }?.let {
                    RuleApprovalChange(RuleApprovalTransition.RECEIVED, it.version, it.digest)
                },
            )
            if (model) rejection.requireActive()
            if (model) rejection.unless { approvals.checkForm(approval) } else approvals.checkForm(approval)
            val read = checkedPackage(head, rejection)
            val stand = receive(tx, tenantId, read, approval, rejection)
            audit.append(
                tx,
                TransactionScope.Tenant(tenantId),
                listOf(successEvent(tx, caller, stand, read.isModel, RuleApprovalTransition.RECEIVED)),
            )
            SubmitResult(stand)
        }
    }

    private fun checkedPackage(head: Result<PackageEnvelope>, rejection: Rejection): PackageEnvelope {
        try {
            val read = head.getOrThrow()
            if (!read.isModel) rejection.unless {
                val content = RulePackageReader.read(read, declarations).content.also { it.requireDepth(maxDepth) }
                RuleChecker.checkCreationPaths(content)
                RuleChecker.check(content, ::snapshot, declarations)
            }
            return read
        } catch (failure: PackageFormatException) {
            val code = if (failure.processDefinition) ErrorCode.PROCESS_DEFINITION_INVALID
                else ErrorCode.RULE_PACKAGE_REJECTED
            throw rejection.of(code, failure.message)
        }
    }

    private fun validateModel(
        tx: Transaction, tenantId: TenantId, ref: PackageRef, candidate: String? = null,
    ) {
        val compiler = modelCompiler ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        val scope = TransactionScope.Tenant(tenantId)
        val report = if (candidate == null) LoadRejections.model { compiler.check(tx, scope, ref) }
            ?: throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        else compiler.checkCandidate(tx, scope, ref, candidate)
        report.contentErrors.firstOrNull()?.let { error ->
            throw BlfException(error.code, listOfNotNull(error.ruleId, error.fieldPath).joinToString(" "))
        }
        val failed = report.testResults.filterNot { it.passed }
        if (report.testResults.isEmpty() || failed.isNotEmpty()) {
            throw BlfException(ErrorCode.POLICY_MODEL_TESTS_FAILED, failed.joinToString(", ") { it.caseId })
        }
    }

    /** Entfernt den aktiven Modellstand. Empfangsfolge und bisher höchste Aktivierungssequenz bleiben erhalten. */
    fun removeTenantModel(tenantId: TenantId, tenants: TenantRegistry) {
        transaction(tenantId, CounterMode.EXCLUSIVE) { tx ->
            if (tenants.find(tx, tenantId, LockMode.EXCLUSIVE) != null) states.clearModel(tx, tenantId)
        }
    }

    /** Die Sperre der Empfangssequenz schützt auch die dauerhafte Art einer Paketkennung. */
    private fun ensurePackageKind(tx: Transaction, tenantId: TenantId, read: PackageEnvelope, rejection: Rejection) {
        val counterKey = listOf(text(COUNTER))
        records.insertIfAbsent(tx, tenantId, SEQUENCE, Record(mapOf(
            "counter_id" to counterKey.single(), "last_sequence" to TypedValue.Integer(0),
        )))
        checkNotNull(records.get(tx, tenantId, SEQUENCE, counterKey, LockMode.EXCLUSIVE))
        val isModel = isModel(records, tx, tenantId, read.packageId)
        if (read.isModel == isModel) return
        val received = records.find(tx, tenantId, LIFECYCLE, RecordQuery(
            equals = listOf(text(read.packageId)), limit = 1,
        )).records.isNotEmpty()
        if (isModel || received) throw rejection.of(ErrorCode.RULE_PACKAGE_REJECTED, "Paketart wechselt")
        records.insert(tx, tenantId, STATE, Record(mapOf(
            "state_key" to text("model-kind:${read.packageId}"), "package_id" to text(read.packageId),
            "highest_sequence" to TypedValue.Integer(0), "revision" to TypedValue.Integer(1),
        )))
    }

    /**
     * Hält den Nachweis fest; ein neuer Stand bekommt `sequence`, Inhalt und Lifecycle `DRAFT` (SPEC-041 g) (1), (2)).
     */
    private fun receive(
        tx: Transaction,
        tenantId: TenantId,
        read: PackageEnvelope,
        approval: PackageApproval,
        rejection: Rejection,
    ): RuleStand {
        val packageId = read.packageId
        val version = read.version
        ensurePackageKind(tx, tenantId, read, rejection)
        val key = listOf(text(packageId), text(version), text(read.digest))
        val known = records.get(tx, tenantId, RECEIPT, key, LockMode.NONE)
        val signatures = rejection.unless { receiveSignatures(tx, tenantId, read, approval, known) }
        if (read.isModel) rejection.unless {
            validateModel(tx, tenantId, PackageRef(packageId, version, read.digest), read.canonical)
        }
        if (known != null) {
            extendReceipt(tx, tenantId, key, known, signatures)
            return RuleStand(packageId, version, read.digest, long(known, "sequence"))
        }
        if (regularStands.otherDigestActivated(tx, tenantId, packageId, version, read.digest)) {
            throw rejection.of(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "anderer Digest zu einer aktivierten Version")
        }
        val sequence = nextSequence(tx, tenantId)
        val receipt = Record(mapOf(
            "package_id" to text(packageId), "version" to text(version), "digest" to text(read.digest),
            "sequence" to TypedValue.Integer(sequence), "received_at" to text(clock.now().toString()),
            "content" to text(read.canonical), "signatures" to text(signatures),
        ))
        if (!records.insertIfAbsent(tx, tenantId, RECEIPT, receipt)) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        records.insert(
            tx, tenantId, LIFECYCLE,
            Record(
                mapOf(
                    "package_id" to text(packageId),
                    "version" to text(version),
                    "digest" to text(read.digest),
                    "status" to text(DRAFT),
                ),
            ),
        )
        return RuleStand(packageId, version, read.digest, sequence)
    }

    private fun receiveSignatures(
        tx: Transaction, tenantId: TenantId, read: PackageEnvelope, approval: PackageApproval, known: Record?,
    ): String {
        val now = clock.now()
        val previous = known?.let { ReceivedApproval.parse(text(it, "signatures")) }
        val received = approvals.receive(tx, tenantId, read, approval, previous, now)
        if (read.isModel && approval.author != null && approval.approver != null) {
            val stand = RuleStand(read.packageId, read.version, read.digest, 0)
            approvals.checkActivation(tx, tenantId, stand, received, now)
        }
        return received.json()
    }

    private fun successEvent(
        tx: Transaction, caller: Caller, stand: RuleStand, model: Boolean, transition: RuleApprovalTransition,
        occurredAt: Instant = clock.now(),
    ): AuditEventDraft {
        val event = event(caller, stand.packageId, stand.sequence, "EXECUTED", null, occurredAt)
        if (!model) return event
        val ref = PackageRef(stand.packageId, stand.version, stand.digest)
        val receipt = checkNotNull(modelReceipt(tx, caller.tenantId, ref))
        val received = ReceivedApproval.parse(text(receipt, "signatures"))
        fun signer(role: ApprovalRole) = received.signatures.lastOrNull { it.role == role }?.let {
            AuditApprovalSigner(it.principal.issuer, it.principal.principalId, it.keyId)
        }
        return event.copy(ruleApproval = RuleApprovalChange(transition, stand.version, stand.digest,
            signer(ApprovalRole.AUTHOR), signer(ApprovalRole.APPROVER)))
    }

    private fun extendReceipt(
        tx: Transaction, tenantId: TenantId, key: List<TypedValue>, known: Record, signatures: String,
    ) {
        if (signatures == text(known, "signatures")) return
        val expected = Record(mapOf("signatures" to known.fields.getValue("signatures")))
        if (!records.update(tx, tenantId, RECEIPT, key, expected, Record(mapOf("signatures" to text(signatures))))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    override fun activate(context: SecurityContext, packageId: String, version: String, digest: String): RuleStand {
        approvals.requireReady()
        barrier.check("RuleCatalogPort.activate", context)
        val tenantId = checkForm(context)
        return try {
            approvals.ordered(tenantId) {
                transaction(tenantId, CounterMode.ADVANCE) { tx ->
                    val caller = authorization.resolve(tx, context, LockMode.SHARED)
                    val ref = PackageRef(packageId, version, digest)
                    val valid = activationForm(ref)
                    if (!valid || !isModel(records, tx, tenantId, ref.packageId)) {
                        val question = Question(ACTIVATE, Resource(ResourceKind.TENANT, null))
                        authorization.authorize(tx, caller, listOf(question))
                    }
                    if (!valid) throw BlfException(
                        ErrorCode.SCHEMA_VALIDATION_FAILED, "Kennung hat nicht die Form nach SPEC-463 Nr. 1 a) und 4",
                    )
                    activate(tx, caller, packageId, version, digest)
                }
            }
        } catch (same: AlreadyActive) {
            same.stand
        }
    }

    private fun activationForm(ref: PackageRef): Boolean =
        RulePackageReader.isPackageId(ref.packageId) && RulePackageReader.isPackageId(ref.version) &&
            DIGEST.matches(ref.digest)

    private fun activate(
        tx: Transaction,
        caller: Caller,
        packageId: String,
        version: String,
        digest: String,
    ): RuleStand {
        val tenantId = caller.tenantId
        val model = isModel(records, tx, tenantId, packageId)
        val details = if (model) RuleApprovalChange(RuleApprovalTransition.ACTIVATED, version, digest) else null
        val unknown = Rejection(caller, packageId, version = null, ruleApproval = details)
        if (model) unknown.requireActive()
        val hold = PackageLockAuthority.exclusive(counters, tx, tenantId, packageId)
        records.get(tx, tenantId, SEQUENCE, listOf(text(COUNTER)), LockMode.EXCLUSIVE)
        val receipt =
            records.get(tx, tenantId, RECEIPT, listOf(text(packageId), text(version), text(digest)), LockMode.NONE)
            ?: throw unknown.of(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "kein entgegengenommener Stand")
        val sequence = long(receipt, "sequence")
        val stand = RuleStand(packageId, version, digest, sequence)
        val failure = Rejection(caller, packageId, sequence, details)
        failure.unless { approvals.requireActivationReady(tenantId) }
        val stateKey = listOf(text(if (model) MODEL_STATE else "package:$packageId"))
        val state = records.get(tx, tenantId, STATE, stateKey, LockMode.EXCLUSIVE)
        if (
            state != null &&
            state.fields["package_id"] == text(packageId) &&
            state.fields["active_digest"] == text(digest) &&
            state.fields["active_version"] == text(version)
        ) {
            throw AlreadyActive(stand)
        }
        val activatedAt = clock.now()
        val earlier = if (model || state == null) null else earlierJobs(tx, tenantId, stand)
        val checked = checkActivation(hold, caller, stand, receipt, state, earlier, failure, activatedAt)
        if (checked == null) {
            states.publishModel(hold, state, stand)
            audit.append(tx, TransactionScope.Tenant(tenantId),
                listOf(successEvent(tx, caller, stand, true, RuleApprovalTransition.ACTIVATED, activatedAt)))
            return stand
        }
        failure.keepTolerated { publishRegular(checked.publication, state, caller, failure, checked.superseded) }
        return checked.publication.stand.stand
    }

    /** Offene Aktivierungsaufträge früherer Stände des Pakets; `null` ohne gebundenen Zugang. */
    private fun earlierJobs(tx: Transaction, tenantId: TenantId, stand: RuleStand): List<ActivationJob>? =
        activationJobs?.open?.invoke(tx, tenantId)?.filter {
            it.tenantId == tenantId && it.packageId == stand.packageId && it.sequence < stand.sequence
        }

    private fun boundJobs(): ActivationJobAccess =
        activationJobs ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Aktivierungsaufträge")

    /** Schließt die Aufträge des nicht ladenden Stands und seiner Vorgänger ohne weitere Aufgaben (SPEC-041 f) (4)). */
    private fun completeSuperseded(publication: RegularPublication, superseded: Superseded) {
        val update = boundJobs().update
        superseded.jobs.orEmpty().forEach { job ->
            val completed = job.copy(completed = true, version = job.version + 1)
            if (!update(publication.tx, publication.tenantId, completed, job.version)) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
        }
    }

    private fun publishRegular(
        publication: RegularPublication, state: Record?, caller: Caller, failure: Rejection, superseded: Superseded?,
    ) {
        states.publish(publication, state)
        failure.unless { publication.participation?.participant?.activated(publication) }
        if (superseded != null) completeSuperseded(publication, superseded)
        if (publication.activationJobs.isNotEmpty()) {
            val insert = boundJobs().insert
            publication.activationJobs.forEach { insert(publication.tx, publication.tenantId, it) }
        }
        val stand = publication.stand.stand
        val event = event(caller, stand.packageId, stand.sequence, "EXECUTED", null, publication.activatedAt)
            .copy(tenantId = publication.tenantId, actor = publication.actor)
        audit.append(publication.tx, TransactionScope.Tenant(publication.tenantId), failure.toleratedEvents + event)
    }

    private class AlreadyActive(val stand: RuleStand) : RuntimeException()

    /** Der abgelöste Stand lädt nicht; [jobs] sind die offenen Aufträge bis zu ihm, `null` ohne gebundenen Zugang. */
    private class Superseded(val jobs: List<ActivationJob>?)

    /** Geprüfte Veröffentlichung; [superseded] steht, wenn der abgelöste Stand nicht lädt. */
    private class CheckedPublication(val publication: RegularPublication, val superseded: Superseded?)

    /** Prüfungen vor der Aktivierung nach dem schon aktiven Stand (SPEC-041 c) bis f), g) (3), SPEC-461 Nr. 2 a)). */
    private fun checkActivation(
        hold: PackageHold,
        caller: Caller,
        stand: RuleStand,
        receipt: Record,
        state: Record?,
        earlier: List<ActivationJob>?,
        rejected: Rejection,
        activatedAt: Instant,
    ): CheckedPublication? {
        val tx = hold.tx
        val tenantId = hold.tenantId
        if (regularStands.otherDigestActivated(tx, tenantId, stand.packageId, stand.version, stand.digest)) {
            throw rejected.of(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "anderer Digest zu einer aktivierten Version")
        }
        if (state != null && stand.sequence <= long(state, "highest_sequence")) {
            throw rejected.of(ErrorCode.RULE_PACKAGE_SUPERSEDED, "sequence nicht über der höchsten aktivierten")
        }
        return rejected.unless {
            val signers = approvals.checkActivation(
                tx, tenantId, stand, ReceivedApproval.parse(text(receipt, "signatures")), activatedAt,
            )
            if (isModel(records, tx, tenantId, stand.packageId)) {
                validateModel(tx, tenantId, PackageRef(stand.packageId, stand.version, stand.digest))
                return@unless null
            }
            val participation = PublicationParticipation.read(activationParticipant)
            val declared = participation?.declarations
            val others = regularStands.activeForPublication(tx, tenantId)
                .filter { it.packageId != stand.packageId }
                .map { regularStands.loadRegular(tx, tenantId, it, declared) }
            val graph = others.flatMap { otherGraph(it, declared) }
            val read = content.regular(tx, tenantId, stand, receipt, activating = true, declared = declared)
            RuleChecker.checkCreationPaths(read.content)
            CatalogPublicationProof.checkDefinitions(read, others, declared)
            DeclaredEventCycles.check(read.content, others)
            val witnesses = regularStands.abortWitnesses(
                tx, tenantId, stand, read.content.processAborts, rejected::tolerate,
            )
            val proof = CatalogPublicationProof.checked(stand, read, others, declared, witnesses)
            RuleChecker.checkTogether(graph + RuleChecker.check(read.content, ::snapshot, declared))
            val calculated = read.content.rules.filter { it.effect is Effect.SetCalculated }
            val compare = state != null && (calculated.isNotEmpty() || earlier == null || earlier.isNotEmpty())
            val replaced =
                if (compare) replacedRules(tx, tenantId, checkNotNull(state), declared, rejected) else emptySet()
            val causes = activationCauses(caller, signers)
            val affected = calculated.filterNot(replaced.orEmpty()::contains).mapTo(sortedSetOf()) { it.typeId }
            val jobs = affected.map { typeId ->
                ActivationJob(tenantId, stand.packageId, stand.sequence, typeId, causes, null, false, 1)
            }
            val publication = proof.publication(
                hold, activatedAt, Actor(caller.principal.issuer, caller.principal.principalId), causes, jobs, participation,
            )
            CheckedPublication(publication, if (replaced == null) Superseded(earlier) else null)
        }
    }

    /** Graph eines aktiven Stands eines anderen Pakets; ein nicht typprüfbarer ist nicht ladbar (SPEC-463 Nr. 5). */
    private fun otherGraph(other: RulePackage, declared: ProcessDeclarations?): List<RuleDependency> = try {
        RuleChecker.check(other, ::snapshot, declared)
    } catch (failure: BlfException) {
        throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.message ?: failure.code.name)
    }

    /**
     * Regeln des abgelösten Stands zum Vergleich; `null`, wenn er nicht lädt (SPEC-041 f) (4)). Dann steht das Ereignis
     * seiner gescheiterten Prüfung beim Laden in [rejected]; ein nicht ladbarer oder nicht typprüfbarer hat keines.
     */
    private fun replacedRules(
        tx: Transaction, tenantId: TenantId, state: Record, declared: ProcessDeclarations?, rejected: Rejection,
    ): Set<Rule>? {
        val stand = RuleStand(
            text(state, "package_id"), text(state, "active_version"), text(state, "active_digest"),
            long(state, "active_sequence"),
        )
        val old = try {
            regularStands.loadRegular(tx, tenantId, stand, declared)
        } catch (failure: BlfException) {
            if (!doesNotLoad(failure)) throw failure
            rejected.tolerate(failure)
            return null
        }
        return old.rules.toSet().takeIf { typeable(old, declared) }
    }

    /** Die Typprüfung liest allein den gelesenen Inhalt und die registrierten Snapshots. */
    private fun typeable(read: RulePackage, declared: ProcessDeclarations?): Boolean = try {
        RuleChecker.check(read, ::snapshot, declared)
        true
    } catch (_: BlfException) {
        false
    }

    override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> =
        regularStands.activeStands(tx, tenantId)

    override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String): RuleStandContent? =
        regularStands.standContent(tx, tenantId, packageId, version)

    override fun activatedSequence(
        tx: Transaction, tenantId: TenantId, packageId: String, version: String, digest: String,
    ): Long? = regularStands.activatedSequence(tx, tenantId, packageId, version, digest)

    /** Verifizierter veröffentlichter oder abgelöster Stand zur Sequenz eines Aktivierungsauftrags. */
    fun activationStand(tx: Transaction, tenantId: TenantId, packageId: String, sequence: Long): RuleStand? =

        regularStands.activationStand(tx, tenantId, packageId, sequence)

    override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent? {
        if (tx.scope != scope) throw ScopeViolation()
        val tenantId = (scope as? TransactionScope.Tenant)?.tenantId ?: return null
        val state = states.activeModel(tx, tenantId) ?: return null
        val stand = RuleStand(text(state, "package_id"), text(state, "active_version"),
            text(state, "active_digest"), long(state, "active_sequence"))
        val ref = RejectedStand(stand.packageId, stand.version, stand.digest)
        return checked({ RejectedModelLoad(ref, it) }) {
            val receipt = modelReceipt(tx, tenantId, PackageRef(stand.packageId, stand.version, stand.digest))
                ?: throw LoadCheckFailed(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: Inhalt fehlt")
            RuleStandContent(stand, content.canonical(tx, tenantId, stand, receipt))
        }
    }

    /**
     * Exakte kanonische Bytes eines entgegengenommenen Modellstands für den Compiler. Den Stand trägt wie in
     * [checked] allein eine Abweisung der Prüfung beim Laden.
     */
    fun modelCandidate(tx: Transaction, scope: TransactionScope, ref: PackageRef): String? {
        if (tx.scope != scope) throw ScopeViolation()
        val tenantId = (scope as? TransactionScope.Tenant)?.tenantId ?: return null
        if (!isModel(records, tx, tenantId, ref.packageId)) return null
        val receipt = modelReceipt(tx, tenantId, ref) ?: return null
        val stand = RuleStand(ref.packageId, ref.version, ref.digest, long(receipt, "sequence"))
        val key = listOf(text(ref.packageId), text(ref.version), text(ref.digest))
        return checked({ RejectedModelLoad(RejectedStand(ref.packageId, ref.version, ref.digest), it) }) {
            val state = records.get(tx, tenantId, LIFECYCLE, key, LockMode.NONE)
                ?: throw LoadCheckFailed(
                    ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${ref.packageId}: Lebenszyklus fehlt",
                )
            content.canonical(tx, tenantId, stand, receipt, requireApprover = text(state, "status") != DRAFT)
        }
    }

    private fun modelReceipt(tx: Transaction, tenantId: TenantId, ref: PackageRef): Record? {
        val key = listOf(text(ref.packageId), text(ref.version), text(ref.digest))
        return records.get(tx, tenantId, RECEIPT, key, LockMode.NONE)
    }

    private fun nextSequence(tx: Transaction, tenantId: TenantId): Long {
        val key = listOf(text(COUNTER))
        val counter = records.get(tx, tenantId, SEQUENCE, key, LockMode.EXCLUSIVE)
        if (counter == null) {
            val initial = Record(mapOf("counter_id" to text(COUNTER), "last_sequence" to TypedValue.Integer(1)))
            if (!records.insertIfAbsent(tx, tenantId, SEQUENCE, initial)) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            return 1
        }
        val next = long(counter, "last_sequence") + 1
        check(
            records.update(
                tx, tenantId, SEQUENCE, key,
                Record(mapOf("last_sequence" to counter.fields.getValue("last_sequence"))),
                Record(mapOf("last_sequence" to TypedValue.Integer(next))),
            ),
        ) { "Zähler ohne Sperre geändert" }
        return next
    }

    private fun checkForm(context: SecurityContext): TenantId {
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        correlationIds.check(context.correlationId)
        return TenantId(tenant)
    }

    private fun event(
        caller: Caller, packageId: String?, sequence: Long?, outcome: String, reasonCode: ErrorCode?,
        occurredAt: Instant = clock.now(),
    ) =
        AuditEventDraft(
            tenantId = caller.tenantId,
            auditId = ids(),
            actor = Actor(caller.principal.issuer, caller.principal.principalId),
            action = RULE_PACKAGE_CHANGE,
            objectRef = ObjectRef("RULE_PACKAGE", null, packageId.orEmpty(), sequence),
            occurredAt = occurredAt,
            correlationId = caller.call.correlationId,
            outcome = outcome,
            reasonCode = reasonCode?.name,
        )

    /** Abweisung nach der Berechtigung: Ereignis `REJECTED` mit dem Code (SPEC-041 e) und h)). */
    private inner class Rejection(
        private val caller: Caller,
        private val packageId: String?,
        private val version: Long?,
        private val ruleApproval: RuleApprovalChange? = null,
    ) {
        private val tolerated = linkedMapOf<RejectedStand, AuditEventDraft>()

        /** Je nicht ladendem Stand, den der Vorgang duldet, ein Ereignis in der Folge des Lesens (SPEC-041 i)). */
        val toleratedEvents: List<AuditEventDraft> get() = tolerated.values.toList()

        /** Merkt das Ereignis zur vermerkten Abweisung eines Stands vor, je Stand einmal. */
        fun tolerate(failure: BlfException) {
            if (!LoadRejections.noted(failure)) return
            val stand = (failure as RejectedRulePackageLoad).rejectedStand
            tolerated.getOrPut(stand) { stand.loadRejection(caller, failure.code, clock.now(), ids()) }
        }

        /** Die Modellfreigabe umgeht die Policy. Eine zugeordnete Identität muss auch dafür aktiv sein. */
        fun requireActive() {
            if (caller.identity?.active == false) {
                throw of(ErrorCode.ACCESS_DENIED, "Identität ist nicht aktiv")
            }
        }

        fun of(code: ErrorCode, message: String?): RuntimeException =
            AuditedRejection(
                BlfException(code, message ?: code.name),
                toleratedEvents + event(caller, packageId, version, "REJECTED", code).copy(ruleApproval = ruleApproval),
            )

        /**
         * [work], eine [BlfException] daraus als Abweisung mit ihrem Code. Eine Abweisung, die ein Ladevertrag in
         * [work] vermerkt hat ([LoadRejections]), ist der Ladevorgang ihres Stands (SPEC-041 i)); dieselben Typen aus
         * einem anderen Vertrag sind eine Abweisung mit ihrem Code ohne Stand (SPEC-041 e), h)).
         */
        fun <T> unless(work: () -> T): T = LoadRejections.within {
            try {
                work()
            } catch (failure: BlfException) {
                throw loaded(failure) ?: of(failure.code, failure.message)
            }
        }

        /**
         * [work] nach bestandener Prüfung. Steht ein Ereignis zu einem geduldeten Stand an, ist eine [BlfException]
         * daraus eine Abweisung, die es mit dem eigenen erfasst (SPEC-041 i)); sonst verlässt sie den Aufruf
         * unverändert.
         */
        fun <T> keepTolerated(work: () -> T): T = try {
            work()
        } catch (failure: BlfException) {
            throw if (tolerated.isEmpty()) failure else of(failure.code, failure.message)
        }

        private fun loaded(failure: BlfException): AuditedRejection? {
            if (!LoadRejections.noted(failure)) return null
            val stand = when (failure) {
                is RejectedRulePackageLoad -> failure.rejectedStand
                is RejectedModelLoad -> failure.stand
                else -> return null
            }
            if (stand in tolerated) return AuditedRejection(failure, toleratedEvents)
            val event = stand.loadRejection(caller, failure.code, clock.now(), ids())
            return AuditedRejection(failure, toleratedEvents + event)
        }
    }

    private class AuditedRejection(
        val failure: BlfException,
        val events: List<AuditEventDraft>,
    ) : RuntimeException(failure.code.name)

    /**
     * Wie die Object-Komponente: Abweisung zurückrollen, Ereignisse in neuer Transaktion, dann der Code (SPEC-442
     * Nr. 1).
     */
    private fun <T> transaction(
        tenantId: TenantId,
        mode: CounterMode = CounterMode.SHARED,
        work: (Transaction) -> T,
    ): T {
        val rejected = try {
            return attempts(tenantId) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, mode)
                work(tx)
            }
        } catch (rejection: AuditedAuthorizationRejection) {
            AuditedRejection(rejection, listOf(rejection.event))
        } catch (rejection: AuditedRejection) {
            rejection
        }
        attempts(tenantId) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            audit.append(tx, TransactionScope.Tenant(tenantId), rejected.events)
        }
        throw rejected.failure
    }

    /**
     * Führt [work] aus und bei `CONFLICT` erneut, insgesamt höchstens [maxAttempts] mal; danach, bei `UNAVAILABLE` und
     * bei `OUTCOME_UNKNOWN` ist das Ergebnis `PERSISTENCE_UNAVAILABLE` (SPEC-441 Nr. 2 e)).
     */
    private fun <T> attempts(tenantId: TenantId, work: (Transaction) -> T): T {
        var attempt = 1
        while (true) {
            try {
                return unitOfWork.execute(TransactionScope.Tenant(tenantId), work)
            } catch (failed: TransactionFailed) {
                if (failed.kind != TransactionFailed.Kind.CONFLICT || attempt >= maxAttempts) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                attempt++
            }
        }
    }

    companion object {
        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5

        const val SUBMIT = "rulepackage.submit"
        const val ACTIVATE = "rulepackage.activate"
        const val RULE_PACKAGE_CHANGE = "RULE_PACKAGE_CHANGE"

        const val RECEIPT = "blf_rule_package_receipt"
        const val RECEIPT_SEQUENCE = "ux_blf_rule_package_receipt_sequence"
        const val LIFECYCLE = "blf_rule_package_lifecycle"
        const val STATE = "blf_rule_package_state"
        const val SEQUENCE = "blf_rule_package_sequence"

        private const val COUNTER = "rule_package"
        private val DIGEST = Regex("sha256:[0-9a-f]{64}")
    }
}

private class PackageStates(private val records: RecordStore) {
    fun publish(publication: RegularPublication, state: Record?) {
        val stand = publication.stand.stand
        write(publication.tx, publication.tenantId, listOf(text("package:${stand.packageId}")), state, stand)
    }

    fun publishModel(hold: PackageHold, state: Record?, stand: RuleStand) {
        require(hold.mode == CounterMode.EXCLUSIVE && stand.packageId == hold.packageId)
        write(hold.tx, hold.tenantId, listOf(text(MODEL_STATE)), state, stand)
    }

    private fun write(tx: Transaction, tenantId: TenantId, stateKey: List<TypedValue>, state: Record?, stand: RuleStand) {
        val (packageId, version, digest, sequence) = stand
        val changes = Record(
            mapOf(
                "package_id" to text(packageId), "active_version" to text(version), "active_digest" to text(digest),
                "active_sequence" to TypedValue.Integer(sequence),
                "highest_sequence" to TypedValue.Integer(sequence),
                "revision" to TypedValue.Integer((state?.let { long(it, "revision") } ?: 0) + 1),
            ),
        )
        if (state == null) {
            records.insert(
                tx, tenantId, RulePackageCatalog.STATE, Record(mapOf("state_key" to stateKey.single()) + changes.fields),
            )
        } else {
            val expected = Record(mapOf("revision" to state.fields.getValue("revision")))
            check(records.update(tx, tenantId, RulePackageCatalog.STATE, stateKey, expected, changes)) {
                "Zustand ohne Sperre geändert"
            }
            retire(tx, tenantId, state)
        }
        lifecycle(tx, tenantId, packageId, version, digest, PUBLISHED)
    }

    fun activeModel(tx: Transaction, tenantId: TenantId, lock: LockMode = LockMode.NONE): Record? {
        val state = records.get(tx, tenantId, RulePackageCatalog.STATE, listOf(text(MODEL_STATE)), lock)
        return state?.takeUnless(::inactive)
    }

    fun clearModel(tx: Transaction, tenantId: TenantId) {
        val state = activeModel(tx, tenantId, LockMode.EXCLUSIVE) ?: return
        retire(tx, tenantId, state)
        val revision = long(state, "revision")
        val cleared = Record(mapOf("active_sequence" to null, "active_version" to null, "active_digest" to null,
            "revision" to TypedValue.Integer(revision + 1)))
        check(records.update(tx, tenantId, RulePackageCatalog.STATE, listOf(text(MODEL_STATE)),
            Record(mapOf("revision" to TypedValue.Integer(revision))), cleared))
    }

    fun retire(tx: Transaction, tenantId: TenantId, state: Record) {
        if (inactive(state)) return
        lifecycle(tx, tenantId, text(state, "package_id"), text(state, "active_version"),
            text(state, "active_digest"), RETIRED)
    }

    private fun inactive(state: Record) = state.fields["active_sequence"] == null &&
        state.fields["active_version"] == null && state.fields["active_digest"] == null

    fun lifecycle(
        tx: Transaction,
        tenantId: TenantId,
        packageId: String,
        version: String,
        digest: String,
        status: String,
    ) {
        val key = listOf(text(packageId), text(version), text(digest))
        check(
            records.update(tx, tenantId, RulePackageCatalog.LIFECYCLE, key, Record(emptyMap()), Record(mapOf("status" to text(status)))),
        ) {
            "Lifecycle des Stands fehlt"
        }
    }
}

private fun isModel(records: RecordStore, tx: Transaction, tenantId: TenantId, packageId: String): Boolean =
    records.get(tx, tenantId, RulePackageCatalog.STATE, listOf(text("model-kind:$packageId")), LockMode.NONE) != null

/** Regelpaketstände und ihre Aktivierungshistorie unter der Sperre des Aufrufers. */
private class RegularPackageStands(private val records: RecordStore, private val content: PackageContentReader) {
    fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> =
        buildList {
            var after: RecordCursor? = null
            do {
                val page = records.find(tx, tenantId, RulePackageCatalog.STATE, RecordQuery(after = after, limit = LIMIT))
                page.records.filter(::activeRegularPackage).forEach { record ->
                    add(RuleStand(
                        text(record, "package_id"),
                        text(record, "active_version"),
                        text(record, "active_digest"),
                        long(record, "active_sequence"),
                    ))
                }
                after = page.next
            } while (after != null)
        }.sortedBy { it.packageId }

    /** Vollständige State-Zuordnung unter der bei der Publikation gehaltenen Rechtesperre. */
    fun activeForPublication(tx: Transaction, tenantId: TenantId): List<RuleStand> {
        var query = RecordQuery(limit = LIMIT)
        val count = records.count(tx, tenantId, RulePackageCatalog.STATE, query)
        val states = mutableMapOf<String, Record>()
        val cursors = mutableSetOf<RecordCursor>()
        do {
            val page = records.find(tx, tenantId, RulePackageCatalog.STATE, query)
            page.records.forEach { row ->
                if (states.putIfAbsent(text(row, "state_key"), row) != null) unavailable()
            }
            if (states.size.toLong() > count) unavailable()
            page.next?.let { if (!cursors.add(it)) unavailable() }
            query = query.copy(after = page.next)
        } while (query.after != null)
        if (states.size.toLong() != count) unavailable()
        return states.values.filter(::activeRegularPackage).map { row ->
            val packageId = text(row, "package_id")
            if (text(row, "state_key") != "package:$packageId") unavailable()
            RuleStand(packageId, text(row, "active_version"), text(row, "active_digest"), long(row, "active_sequence"))
        }.sortedBy { it.packageId }
    }

    private fun activeRegularPackage(record: Record): Boolean =

        text(record, "state_key").startsWith("package:") && record.fields["active_digest"] != null

    /**
     * Allein ein je aktivierter Stand: zu `(packageId, version)` gibt es davon höchstens einen (SPEC-041 g) (3)).
     * Geladen wird er nach der Prüfung von Digest, Bindung und Unterschriften (SPEC-041 d)); sonst
     * `RULE_PACKAGE_INTEGRITY_FAILED` bzw. `RULE_PACKAGE_SCOPE_MISMATCH`.
     */
    fun standContent(
        tx: Transaction,
        tenantId: TenantId,
        packageId: String,
        version: String,
    ): RuleStandContent? {
        if (isModel(records, tx, tenantId, packageId)) return null
        val lifecycle = lifecycleOf(tx, tenantId, packageId, version)
            .singleOrNull { it.fields["status"] != text(DRAFT) } ?: return null
        val digest = text(lifecycle, "digest")
        val receipt = records.get(
            tx, tenantId, RulePackageCatalog.RECEIPT, listOf(text(packageId), text(version), text(digest)), LockMode.NONE,
        ) ?: throw RejectedRulePackageLoad(
            RejectedStand(packageId, version, digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
        )
        val stand = RuleStand(packageId, version, digest, long(receipt, "sequence"))
        return checkedLoad(stand) { RuleStandContent(stand, content.canonical(tx, tenantId, stand, receipt)) }
    }

    /** Exakte Metadaten eines aktivierten regulären Stands, für die Abbruchentscheidung ohne Inhaltsprüfung. */
    fun activatedSequence(
        tx: Transaction, tenantId: TenantId, packageId: String, version: String, digest: String,
    ): Long? {
        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
        if (isModel(records, tx, tenantId, packageId)) return null
        val requested = StandKey(tenantId.value, packageId, version, digest)
        val key = listOf(text(packageId), text(version), text(digest))
        val lifecycle = records.get(tx, tenantId, RulePackageCatalog.LIFECYCLE, key, LockMode.NONE) ?: return null
        val lifecycleKey = metadataKey(tenantId, lifecycle) ?: return null
        val status = (lifecycle.fields["status"] as? TypedValue.Text)?.value ?: return null
        val receipt = records.get(tx, tenantId, RulePackageCatalog.RECEIPT, key, LockMode.NONE) ?: return null
        val receiptKey = metadataKey(tenantId, receipt) ?: return null
        val sequence = (receipt.fields["sequence"] as? TypedValue.Integer)?.value ?: return null
        return ProcessStateFacts.activatedSequence(
            requested, PackageKind.REGULAR, Lifecycle(lifecycleKey, status), Receipt(receiptKey, sequence),
        )?.sequence()
    }

    private fun metadataKey(tenantId: TenantId, row: Record): StandKey? {
        val packageId = (row.fields["package_id"] as? TypedValue.Text)?.value ?: return null
        val version = (row.fields["version"] as? TypedValue.Text)?.value ?: return null
        val digest = (row.fields["digest"] as? TypedValue.Text)?.value ?: return null
        return StandKey(tenantId.value, packageId, version, digest)
    }

    /** Verifizierter veröffentlichter oder abgelöster Stand zur Sequenz eines Aktivierungsauftrags. */
    fun activationStand(tx: Transaction, tenantId: TenantId, packageId: String, sequence: Long): RuleStand? {

        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
        val query = RecordQuery(
            index = RulePackageCatalog.RECEIPT_SEQUENCE, equals = listOf(TypedValue.Integer(sequence)), limit = 2,
        )
        val receipt = records.find(tx, tenantId, RulePackageCatalog.RECEIPT, query).records.singleOrNull() ?: return null
        if (text(receipt, "package_id") != packageId || long(receipt, "sequence") != sequence) return null
        val stand = RuleStand(packageId, text(receipt, "version"), text(receipt, "digest"), sequence)
        val key = listOf(text(packageId), text(stand.version), text(stand.digest))
        val lifecycle = records.get(tx, tenantId, RulePackageCatalog.LIFECYCLE, key, LockMode.NONE) ?: return null
        if (text(lifecycle, "status") !in setOf(PUBLISHED, RETIRED)) return null
        checkedLoad(stand) { content.regular(tx, tenantId, stand, receipt) }
        return stand
    }

    /** SPEC-041 g) (3): Zu `(packageId, version)` ist schon ein Stand mit anderem Digest aktiviert worden. */
    fun otherDigestActivated(
        tx: Transaction,
        tenantId: TenantId,
        packageId: String,
        version: String,
        digest: String,
    ): Boolean =
        lifecycleOf(tx, tenantId, packageId, version)
            .any { it.fields["status"] != text(DRAFT) && it.fields["digest"] != text(digest) }

    private fun lifecycleOf(tx: Transaction, tenantId: TenantId, packageId: String, version: String): List<Record> =
        RecordQuery(equals = listOf(text(packageId), text(version)), limit = LIMIT)
            .let { records.find(tx, tenantId, RulePackageCatalog.LIFECYCLE, it).records }

    fun loadRegular(tx: Transaction, tenantId: TenantId, stand: RuleStand, declared: ProcessDeclarations?): RulePackage =
        checkedLoad(stand) {
            content.regular(tx, tenantId, stand, standReceipt(tx, tenantId, stand), declared = declared).content
        }

    /**
     * Ein Zeuge ist ein tatsächlich früher aktivierter und geprüfter Inhalt desselben Pakets. Ein Stand, der nicht
     * lädt, belegt nichts und geht an [unreadable]; bleibt eine Angabe unbelegt, gilt die Abweisung des ersten
     * (SPEC-005 Nr. 4).
     */
    fun abortWitnesses(
        tx: Transaction, tenantId: TenantId, stand: RuleStand, aborts: List<String>, unreadable: (BlfException) -> Unit,
    ): Map<String, HistoricalWitness> {
        val remaining = aborts.toMutableSet()
        if (remaining.isEmpty()) return emptyMap()
        val witnesses = mutableMapOf<String, HistoricalWitness>()
        var query = RecordQuery(equals = listOf(text(stand.packageId)), limit = LIMIT)
        val count = records.count(tx, tenantId, RulePackageCatalog.LIFECYCLE, query)
        val keys = mutableSetOf<StandKey>()
        val cursors = mutableSetOf<RecordCursor>()
        val failures = mutableListOf<BlfException>()
        do {
            val page = records.find(tx, tenantId, RulePackageCatalog.LIFECYCLE, query)
            for (record in page.records) {
                val key = metadataKey(tenantId, record) ?: unavailable()
                if (key.packageId() != stand.packageId || !keys.add(key)) unavailable()
                if (text(record, "status") !in setOf(PUBLISHED, RETIRED)) continue
                loadedWitness(tx, tenantId, stand, key) {
                    unreadable(it)
                    failures += it
                }?.prove(remaining, witnesses)
                if (remaining.isEmpty()) return witnesses.toMap()
            }
            if (keys.size.toLong() > count) unavailable()
            page.next?.let { if (!cursors.add(it)) unavailable() }
            query = query.copy(after = page.next)
        } while (query.after != null)
        if (keys.size.toLong() != count) unavailable()
        if (failures.isNotEmpty()) throw failures.first()
        return witnesses.toMap()
    }

    /** Trägt sich für jede offene Angabe ein, deren Definition der Stand führt. */
    private fun HistoricalWitness.prove(
        remaining: MutableSet<String>, witnesses: MutableMap<String, HistoricalWitness>,
    ) {
        read.content.processes.map { it.id }.filter(remaining::remove).forEach { witnesses[it] = this }
    }

    /** Der Zeuge zu [key]; `null`, wenn er nicht lädt, seine Abweisung geht dann an [unreadable]. */
    private fun loadedWitness(
        tx: Transaction, tenantId: TenantId, publishing: RuleStand, key: StandKey, unreadable: (BlfException) -> Unit,
    ): HistoricalWitness? = try {
        readHistorical(tx, tenantId, publishing, key)
    } catch (failure: BlfException) {
        if (!doesNotLoad(failure)) throw failure
        unreadable(failure)
        null
    }

    private fun readHistorical(
        tx: Transaction, tenantId: TenantId, publishing: RuleStand, key: StandKey,
    ): HistoricalWitness {
        val ref = RejectedStand(key.packageId(), key.version(), key.digest())
        return checkedLoad(ref) {
            val receipt = records.get(
                tx, tenantId, RulePackageCatalog.RECEIPT,
                listOf(text(ref.packageId), text(ref.version), text(ref.digest)), LockMode.NONE,
            ) ?: throw LoadCheckFailed(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${ref.packageId}: Inhalt fehlt")
            if (metadataKey(tenantId, receipt) != key) unavailable()
            val stand = RuleStand(ref.packageId, ref.version, ref.digest, long(receipt, "sequence"))
            if (stand.sequence >= publishing.sequence) unavailable()
            HistoricalWitness(stand, content.historical(tx, tenantId, stand, receipt))
        }
    }

    private fun unavailable(): Nothing = throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)

    fun standReceipt(tx: Transaction, tenantId: TenantId, stand: RuleStand): Record = records.get(
        tx, tenantId, RulePackageCatalog.RECEIPT, listOf(text(stand.packageId), text(stand.version), text(stand.digest)),
        LockMode.NONE,
    ) ?: throw LoadCheckFailed(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: Inhalt fehlt")
}

/** Ladevertrag eines Regelpakets: seine Abweisung mit Stand ist in [LoadRejections] vermerkt. */
private fun <T> checkedLoad(stand: RuleStand, load: () -> T): T =
    checkedLoad(RejectedStand(stand.packageId, stand.version, stand.digest), load)

private fun <T> checkedLoad(stand: RejectedStand, load: () -> T): T =
    LoadRejections.rules { checked({ RejectedRulePackageLoad(stand, it) }, load) }

/**
 * Wahr, wenn ein über [checkedLoad] gelesener Stand nicht lädt (SPEC-041 f) (4)): die vermerkte Abweisung der Prüfung
 * beim Laden oder die des Inhalts. Jede andere Ausnahme, auch mit demselben Code, ist falsch; ein Fehler der
 * Datenhaltung oder der Schlüsselquelle zählt so nie als nicht ladender Stand.
 */
private fun doesNotLoad(failure: BlfException): Boolean =
    failure is ContentNotLoadable || LoadRejections.noted(failure)

/**
 * Allein eine Abweisung der Prüfung beim Laden ([LoadCheckFailed]) bekommt den Stand für das Audit über [rejected]
 * (SPEC-041 i)). Jede andere Ausnahme erreicht den Aufrufer ohne Stand, auch `RULE_SNAPSHOT_UNAVAILABLE` (nicht
 * ladbar, SPEC-041 d)) und eine `IllegalArgumentException` aus `RecordStore` oder der Allowlist. Eine
 * Ladeabweisung eines anderen Vertrags verliert ihren Stand und behält ihren Code.
 */
private fun <T> checked(rejected: (ErrorCode) -> BlfException, load: () -> T): T = try {
    load()
} catch (failure: LoadCheckFailed) {
    throw rejected(failure.code)
} catch (failure: RejectedRulePackageLoad) {
    throw BlfException(failure.code, failure.message ?: failure.code.name)
} catch (failure: RejectedModelLoad) {
    throw BlfException(failure.code, failure.message ?: failure.code.name)
}

private const val MODEL_STATE = "tenant-policy-model"
private const val RETIRED = "RETIRED"
private const val DRAFT = "DRAFT"
private const val PUBLISHED = "PUBLISHED"
private const val LIMIT = 1000

private fun text(value: String): TypedValue = TypedValue.Text(value)

private fun text(record: Record, column: String): String = (record.fields[column] as TypedValue.Text).value

private fun long(record: Record, column: String): Long = (record.fields[column] as TypedValue.Integer).value

private fun activationCauses(caller: Caller, signers: Set<Actor>): CauseSet {
    val principal = caller.principal
    val identity = caller.identity?.identityId?.let { runCatching { UUID.fromString(it) }.getOrNull() }
    val activator = ActorRecord(principal.issuer, principal.principalId, identity)
    val actors = signers.filterNot { it.issuer == principal.issuer && it.principalId == principal.principalId }
        .mapTo(mutableSetOf(activator)) { ActorRecord(it.issuer, it.principalId) }
    return CauseSet.of(setOf(CauseOrigin.ACTIVATION), actors)
}
