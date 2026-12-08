package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleCatalogPort
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.SubmitResult
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.ReadPackage
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.rules.RuleChecker
import io.github.pt9912.openiam.blf.rules.RuleDependency
import java.util.UUID

/**
 * Katalog der Regelpakete eines Mandanten (SPEC-041 g) und h), SPEC-027, SPEC-463) über `RecordStore` in den Tabellen
 * nach SPEC-446 Nr. 5, zugleich `CatalogView` mit den Snapshots der Komposition. Den Freigabenachweis (SPEC-041 a) bis
 * e)) prüft er gegen [installationId] und die Allowlist je Mandant, die [allowlist] liefert; sie ist zugleich die
 * Schlüsselhistorie beim Laden.
 *
 * `submit`: Form des Nachweises, Berechtigung `rulepackage.submit` (mandantenweit), dann Lesen (SPEC-463 Nr. 1 bis 4),
 * Typ- und Zyklusprüfung des Pakets samt Prozessdefinitionen (`PROCESS_DEFINITION_INVALID`, SPEC-457 Nr. 3) und der
 * Nachweis nach SPEC-463 Nr. 7 und SPEC-041 d) und g) (1); erst danach vergibt dieselbe Transaktion `sequence` und
 * speichert Entgegennahme mit kanonischer Form und Unterschriften samt Principal und Lifecycle `DRAFT`. Ein schon
 * entgegengenommener Stand behält seine `sequence`, neue Unterschriften kommen hinzu; ein anderer Digest zu einer je
 * aktivierten `(packageId, version)` ist `RULE_PACKAGE_INTEGRITY_FAILED`, bei der Übergabe wie bei der Aktivierung; zu
 * `(packageId, version)` ist so höchstens ein Stand je aktiviert.
 *
 * `activate`: Berechtigung `rulepackage.activate`, je Mandant serialisiert über die Sperre des Zählers. Ein unbekannter
 * Stand ist `RULE_PACKAGE_INTEGRITY_FAILED`, der schon aktive bleibt ohne Wirkung, eine `sequence` nicht über der
 * höchsten aktivierten ist `RULE_PACKAGE_SUPERSEDED`. Dann die Unterschriften (SPEC-041 c) bis e)), und die Regeln
 * aller aktiven Stände werden mit dem neuen zusammen geprüft (SPEC-461 Nr. 2 a)); dann wird er `PUBLISHED`, der bisher
 * aktive `RETIRED`.
 *
 * Die Aktivierung erhöht den Rechtezähler vor Mandant und Katalogschlüssel. Die Annahme eines Entwurfs und das
 * Audit einer Abweisung sperren ihn geteilt. Eine Wiederholung der aktiven Version rollt ihre Erhöhung zurück.
 * `standContent` ist das Laden: Digest der gespeicherten Form, Bindung und Unterschriften (SPEC-041 d)).
 *
 * Jede Abweisung nach der Berechtigung rollt zurück und erfasst danach `RULE_PACKAGE_CHANGE` mit `REJECTED` in eigener
 * Transaktion (SPEC-442); das Ereignis nennt `packageId` allein in der Form nach SPEC-463 Nr. 1 a), sonst keine
 * Kennung.
 *
 * Die Freigebertrennung prüft öffentliche Schlüssel und zugeordnete Principals (SPEC-041 c)).
 * Grenze: ohne Personenvergleich zugeordneter Identitäten (SPEC-041 c)), ohne `ruleApproval` im Ereignis
 * und ohne Ereignis beim Laden (SPEC-041 h), i)), ohne Pakete der Installation und Berechtigungsmodelle, ohne
 * Aktivierungsauftrag (LH-FA-03.a Nr. 4).
 */
class RulePackageCatalog private constructor(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    private val authorization: AuthorizationStep,
    private val audit: AuditWriter,
    snapshots: Collection<SchemaSnapshot>,
    private val declarations: ProcessDeclarations,
    private val clock: Clock,
    private val approvals: PackageApprovals,
    private val counters: CounterStore,
    private val ids: () -> UUID = UUID::randomUUID,
    private val maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
) : RuleCatalogPort, CatalogView {
    private val types = StaticCatalog(snapshots)
    constructor(
        unitOfWork: UnitOfWork,
        records: RecordStore,
        authorization: AuthorizationStep,
        audit: AuditWriter,
        snapshots: Collection<SchemaSnapshot>,
        declarations: ProcessDeclarations,
        clock: Clock,
        installationId: String,
        allowlist: (TenantId) -> List<AllowlistEntry>,
        counters: CounterStore,
        ids: () -> UUID = UUID::randomUUID,
        maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
    ) : this(
        unitOfWork, records, authorization, audit, snapshots, declarations, clock,
        PackageApprovals(installationId, allowlist), counters, ids, maxAttempts,
    )

    /** Verwendet den übernommenen Stand für Empfang und Aktivierung, [legacyKeys] für unversionierte Belege. */
    constructor(
        unitOfWork: UnitOfWork,
        records: RecordStore,
        authorization: AuthorizationStep,
        audit: AuditWriter,
        snapshots: Collection<SchemaSnapshot>,
        declarations: ProcessDeclarations,
        clock: Clock,
        installationId: String,
        allowlist: TenantAllowlist,
        counters: CounterStore,
        legacyKeys: (TenantId) -> List<AllowlistEntry> = { emptyList() },
    ) : this(
        unitOfWork, records, authorization, audit, snapshots, declarations, clock,
        PackageApprovals(installationId, legacyKeys, allowlist), counters,
    )

    init {
        require(maxAttempts >= 1) { "maxAttempts ist mindestens 1 (SPEC-445)" }
    }

    override fun snapshot(typeId: String): SchemaSnapshot? = types.snapshot(typeId)

    override fun submit(context: SecurityContext, packageFile: ByteArray, approval: PackageApproval): SubmitResult {
        val tenantId = checkForm(context)
        return transaction(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            authorization.authorize(tx, caller, listOf(Question(SUBMIT, Resource(ResourceKind.TENANT, null))))
            approvals.checkForm(approval)
            val rejection = Rejection(caller, RulePackageReader.packageIdOf(packageFile), version = null)
            val read = try {
                RulePackageReader.read(packageFile, declarations)
            } catch (failure: PackageFormatException) {
                val code =
                    if (failure.processDefinition) ErrorCode.PROCESS_DEFINITION_INVALID
                    else ErrorCode.RULE_PACKAGE_REJECTED
                throw rejection.of(code, failure.message)
            }
            rejection.unless { RuleChecker.check(read.content, ::snapshot, declarations) }
            val stand = receive(tx, tenantId, read, approval, rejection)
            audit.append(
                tx,
                TransactionScope.Tenant(tenantId),
                listOf(event(caller, stand.packageId, stand.sequence, "EXECUTED", null)),
            )
            SubmitResult(stand)
        }
    }

    /**
     * Hält den Nachweis fest; ein neuer Stand bekommt `sequence`, Inhalt und Lifecycle `DRAFT` (SPEC-041 g) (1), (2)).
     */
    private fun receive(
        tx: Transaction,
        tenantId: TenantId,
        read: ReadPackage,
        approval: PackageApproval,
        rejection: Rejection,
    ): RuleStand {
        val packageId = read.content.packageId
        val version = read.content.version
        val key = listOf(text(packageId), text(version), text(read.digest))
        val known = records.get(tx, tenantId, RECEIPT, key, LockMode.NONE)
        val signatures = rejection.unless {
            approvals.receive(
                tx,
                tenantId,
                read,
                approval,
                known?.let { ReceivedApproval.parse(text(it, "signatures")) },
                clock.now(),
            ).json()
        }
        if (known != null) {
            if (signatures != text(known, "signatures")) {
                val expected = Record(mapOf("signatures" to known.fields.getValue("signatures")))
                if (
                    !records.update(
                        tx,
                        tenantId,
                        RECEIPT,
                        key,
                        expected,
                        Record(mapOf("signatures" to text(signatures))),
                    )
                ) {
                    throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                }
            }
            return RuleStand(packageId, version, read.digest, long(known, "sequence"))
        }
        if (otherDigestActivated(tx, tenantId, packageId, version, read.digest)) {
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

    override fun activate(context: SecurityContext, packageId: String, version: String, digest: String): RuleStand {
        val tenantId = checkForm(context)
        if (
            !RulePackageReader.isPackageId(packageId) ||
            !RulePackageReader.isPackageId(version) ||
            !DIGEST.matches(digest)
        ) {
            throw BlfException(
                ErrorCode.SCHEMA_VALIDATION_FAILED,
                "Kennung hat nicht die Form nach SPEC-463 Nr. 1 a) und 4",
            )
        }
        return try {
            approvals.ordered(tenantId) {
                transaction(tenantId, CounterMode.ADVANCE) { tx ->
                    val caller = authorization.resolve(tx, context, LockMode.SHARED)
                    authorization.authorize(tx, caller, listOf(Question(ACTIVATE, Resource(ResourceKind.TENANT, null))))
                    activate(tx, caller, packageId, version, digest)
                }
            }
        } catch (same: AlreadyActive) {
            same.stand
        }
    }

    private fun activate(
        tx: Transaction,
        caller: Caller,
        packageId: String,
        version: String,
        digest: String,
    ): RuleStand {
        val tenantId = caller.tenantId
        val rejection = Rejection(caller, packageId, version = null)
        rejection.unless { approvals.requireActivationReady(tenantId) }
        records.get(tx, tenantId, SEQUENCE, listOf(text(COUNTER)), LockMode.EXCLUSIVE)
        val receipt =
            records.get(tx, tenantId, RECEIPT, listOf(text(packageId), text(version), text(digest)), LockMode.NONE)
            ?: throw rejection.of(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "kein entgegengenommener Stand")
        val sequence = long(receipt, "sequence")
        val stand = RuleStand(packageId, version, digest, sequence)
        val stateKey = listOf(text("package:$packageId"))
        val state = records.get(tx, tenantId, STATE, stateKey, LockMode.EXCLUSIVE)
        if (
            state != null &&
            state.fields["active_digest"] == text(digest) &&
            state.fields["active_version"] == text(version)
        ) {
            throw AlreadyActive(stand)
        }
        checkActivation(tx, tenantId, stand, receipt, state, Rejection(caller, packageId, sequence))
        val changes = Record(
            mapOf(
                "package_id" to text(packageId), "active_version" to text(version), "active_digest" to text(digest),
                "active_sequence" to TypedValue.Integer(sequence),
                "highest_sequence" to TypedValue.Integer(sequence),
                "revision" to TypedValue.Integer((state?.let { long(it, "revision") } ?: 0) + 1),
            ),
        )
        if (state == null) {
            records.insert(tx, tenantId, STATE, Record(mapOf("state_key" to stateKey.single()) + changes.fields))
        } else {
            val expected = Record(mapOf("revision" to state.fields.getValue("revision")))
            check(records.update(tx, tenantId, STATE, stateKey, expected, changes)) {
                "Zustand ohne Sperre geändert"
            }
            lifecycle(tx, tenantId, packageId, text(state, "active_version"), text(state, "active_digest"), RETIRED)
        }
        lifecycle(tx, tenantId, packageId, version, digest, PUBLISHED)
        audit.append(
            tx,
            TransactionScope.Tenant(tenantId),
            listOf(event(caller, packageId, sequence, "EXECUTED", null)),
        )
        return stand
    }

    private class AlreadyActive(val stand: RuleStand) : RuntimeException()

    /** Prüfungen vor der Aktivierung nach dem schon aktiven Stand (SPEC-041 c) bis f), g) (3), SPEC-461 Nr. 2 a)). */
    private fun checkActivation(
        tx: Transaction,
        tenantId: TenantId,
        stand: RuleStand,
        receipt: Record,
        state: Record?,
        rejected: Rejection,
    ) {
        if (otherDigestActivated(tx, tenantId, stand.packageId, stand.version, stand.digest)) {
            throw rejected.of(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "anderer Digest zu einer aktivierten Version")
        }
        if (state != null && stand.sequence <= long(state, "highest_sequence")) {
            throw rejected.of(ErrorCode.RULE_PACKAGE_SUPERSEDED, "sequence nicht über der höchsten aktivierten")
        }
        rejected.unless {
            approvals.checkActivation(
                tx, tenantId, stand, ReceivedApproval.parse(text(receipt, "signatures")), clock.now(),
            )
            val others = activeStands(tx, tenantId)
                .filter { it.packageId != stand.packageId }
                .flatMap { graphOf(tx, tenantId, it) }
            RuleChecker.checkTogether(others + graphOf(tx, tenantId, stand))
        }
    }

    override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> =
        buildList {
            var after: RecordCursor? = null
            do {
                val page = records.find(tx, tenantId, STATE, RecordQuery(after = after, limit = LIMIT))
                page.records.filter { it.fields["active_digest"] != null }.forEach { record ->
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

    /**
     * Allein ein je aktivierter Stand: zu `(packageId, version)` gibt es davon höchstens einen (SPEC-041 g) (3)).
     * Geladen wird er nach der Prüfung von Digest, Bindung und Unterschriften (SPEC-041 d)); sonst
     * `RULE_PACKAGE_INTEGRITY_FAILED` bzw. `RULE_PACKAGE_SCOPE_MISMATCH`.
     */
    override fun standContent(
        tx: Transaction,
        tenantId: TenantId,
        packageId: String,
        version: String,
    ): RuleStandContent? {
        val digest = lifecycleOf(tx, tenantId, packageId, version)
            .singleOrNull { it.fields["status"] != text(DRAFT) }
            ?.let { text(it, "digest") } ?: return null
        val receipt =
            records.get(tx, tenantId, RECEIPT, listOf(text(packageId), text(version), text(digest)), LockMode.NONE)
            ?: return null
        val stand = RuleStand(packageId, version, digest, long(receipt, "sequence"))
        return RuleStandContent(stand, loaded(tx, tenantId, stand, receipt))
    }

    /** Kanonische Form eines gespeicherten Stands nach der Prüfung beim Laden (SPEC-041 d), SPEC-185 Anm. 2). */
    private fun loaded(tx: Transaction, tenantId: TenantId, stand: RuleStand, receipt: Record): String {
        val content = text(receipt, "content")
        if ("sha256:" + Sha256.hex(content) != stand.digest) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: Digest passt nicht")
        }
        approvals.checkLoad(tx, tenantId, stand, ReceivedApproval.parse(text(receipt, "signatures")))
        return content
    }

    /** SPEC-041 g) (3): Zu `(packageId, version)` ist schon ein Stand mit anderem Digest aktiviert worden. */
    private fun otherDigestActivated(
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
            .let { records.find(tx, tenantId, LIFECYCLE, it).records }

    private fun graphOf(tx: Transaction, tenantId: TenantId, stand: RuleStand): List<RuleDependency> {
        val receipt = records.get(
            tx,
            tenantId,
            RECEIPT,
            listOf(text(stand.packageId), text(stand.version), text(stand.digest)),
            LockMode.NONE,
        )
            ?: throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: Inhalt fehlt")
        val read = try {
            RulePackageReader.read(loaded(tx, tenantId, stand, receipt).toByteArray(Charsets.UTF_8), declarations)
        } catch (failure: PackageFormatException) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: ${failure.message}")
        }
        if (read.digest != stand.digest) throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, stand.packageId)
        return RuleChecker.check(read.content, ::snapshot, declarations)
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

    private fun lifecycle(
        tx: Transaction,
        tenantId: TenantId,
        packageId: String,
        version: String,
        digest: String,
        status: String,
    ) {
        val key = listOf(text(packageId), text(version), text(digest))
        check(
            records.update(tx, tenantId, LIFECYCLE, key, Record(emptyMap()), Record(mapOf("status" to text(status)))),
        ) {
            "Lifecycle des Stands fehlt"
        }
    }

    private fun checkForm(context: SecurityContext): TenantId {
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        if (!CORRELATION_ID.matches(context.correlationId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "correlationId hat nicht die Form nach SPEC-042 h)")
        }
        return TenantId(tenant)
    }

    private fun event(caller: Caller, packageId: String?, sequence: Long?, outcome: String, reasonCode: ErrorCode?) =
        AuditEventDraft(
            tenantId = caller.tenantId,
            auditId = ids(),
            actor = Actor(caller.principal.issuer, caller.principal.principalId),
            action = RULE_PACKAGE_CHANGE,
            objectRef = ObjectRef("RULE_PACKAGE", null, packageId.orEmpty(), sequence),
            occurredAt = clock.now(),
            correlationId = caller.call.correlationId,
            outcome = outcome,
            reasonCode = reasonCode?.name,
        )

    /** Abweisung nach der Berechtigung: Ereignis `REJECTED` mit dem Code (SPEC-041 e) und h)). */
    private inner class Rejection(
        private val caller: Caller,
        private val packageId: String?,
        private val version: Long?,
    ) {
        fun of(code: ErrorCode, message: String?): RuntimeException =
            AuditedRejection(
                BlfException(code, message ?: code.name),
                event(caller, packageId, version, "REJECTED", code),
            )

        /** [work], eine [BlfException] daraus als Abweisung mit ihrem Code. */
        fun <T> unless(work: () -> T): T = try {
            work()
        } catch (failure: BlfException) {
            throw of(failure.code, failure.message)
        }
    }

    private class AuditedRejection(
        val failure: BlfException,
        val event: AuditEventDraft,
    ) : RuntimeException(failure.code.name)

    /**
     * Wie die Object-Komponente: Abweisung zurückrollen, Ereignis in neuer Transaktion, dann der Code (SPEC-442 Nr. 1).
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
        } catch (rejection: AuditedRejection) {
            rejection
        }
        attempts(tenantId) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            audit.append(tx, TransactionScope.Tenant(tenantId), listOf(rejected.event))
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

    private fun text(value: String): TypedValue = TypedValue.Text(value)

    private fun text(record: Record, column: String): String = (record.fields[column] as TypedValue.Text).value

    private fun long(record: Record, column: String): Long = (record.fields[column] as TypedValue.Integer).value

    companion object {
        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5

        const val SUBMIT = "rulepackage.submit"
        const val ACTIVATE = "rulepackage.activate"
        const val RULE_PACKAGE_CHANGE = "RULE_PACKAGE_CHANGE"

        const val RECEIPT = "blf_rule_package_receipt"
        const val LIFECYCLE = "blf_rule_package_lifecycle"
        const val STATE = "blf_rule_package_state"
        const val SEQUENCE = "blf_rule_package_sequence"

        private const val COUNTER = "rule_package"
        private const val DRAFT = "DRAFT"
        private const val PUBLISHED = "PUBLISHED"
        private const val RETIRED = "RETIRED"
        private const val LIMIT = 1000
        private val DIGEST = Regex("sha256:[0-9a-f]{64}")
        private val CORRELATION_ID = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
    }
}
