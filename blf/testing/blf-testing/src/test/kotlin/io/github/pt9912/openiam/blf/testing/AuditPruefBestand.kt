package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.RestoreInitialization
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.StoredAuditRecovery
import io.github.pt9912.openiam.blf.security.StoredAuditVerifier
import io.github.pt9912.openiam.blf.testing.memory.AuditDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditChainStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryTransaction
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.auditKey
import java.time.Duration
import java.time.Instant
import java.time.format.DateTimeFormatterBuilder
import java.util.Base64
import java.util.UUID

internal const val PRUEF_INSTALLATION = "contract-installation"
internal val pruefZeit: Instant = Instant.parse("2033-01-02T03:04:05.123456789Z")

/**
 * Kette, Prüfpunkte, Mandanten und Schlüssel im Speicher über den Fakes, die die Vertragsfälle von `UnitOfWork`,
 * `AuditLog`, `AuditChainStore`, `TenantRegistry` und `AuditKeyProvider` (`MemoryAuditKeys`) bestehen
 * (`MemoryContracts`, `AuditMemoryContracts`). Ereignisse schreibt `ChainedAuditWriter`.
 * [change], [delete] und [replaceCheckpoints] schreiben an `AuditLog` vorbei in den Bestand, ohne Hash und Kopf
 * nachzuziehen; [forge] zieht den Hash des geänderten Glieds und, ist es das letzte, den Kopf nach, [setHead] setzt den
 * Kopf. [store] liefert dazu Sichten, die eine Zeile als beschädigt lesen oder das Lesen scheitern lassen. Die
 * Schlüssel verwahrt das gebundene Double `MemoryAuditKeys` ([custody], mit [defect]); der Prüfport liest sie über
 * [keys], eine Sicht, die allein einen nicht geladenen Bestand und fehlende Schlüssel einspielt.
 */
internal class AuditPruefBestand(defect: AuditDefect? = null) : IssuerKeyRecordFixture, FixtureAuditVerifier {
    private val database = MemoryDatabase()
    val unit = MemoryUnitOfWork(database)
    private val log = MemoryAuditLog(database, PRUEF_INSTALLATION)
    val chainStore = MemoryAuditChainStore(database)
    val tenants = MemoryTenantRegistry(null)
    val custody = MemoryAuditKeys(defect)
    val keys = PruefSchluesselSicht(custody)
    private val signing = mutableMapOf<TransactionScope, PruefSigner>()
    private var next = 9_000_000L
    private val damagedRecords = mutableSetOf<UUID>()
    private val damagedCheckpoints = mutableSetOf<Long>()
    private val unreadable = mutableSetOf<TransactionScope>()
    private val archived = mutableSetOf<UUID>()

    /** Die Prüfsicht liefert auch umgeschriebene Kennungen und beschädigte Zeilen an ihrer Position. */
    val store: AuditChainStore = object : AuditChainStore by chainStore {
        override fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord> {
            readable(scope)
            return chainStore.records(tx, scope, after, limit)
        }

        override fun verificationRecords(
            tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
        ): List<AuditVerificationRecord> {
            readable(scope)
            return chainStore.records(tx, scope, after, limit).map {
                val id = it.event.draft.auditId
                if (id in damagedRecords) AuditVerificationRecord.Damaged(id) else AuditVerificationRecord.Readable(it)
            }
        }

        override fun verificationCheckpoints(
            tx: Transaction, scope: TransactionScope,
        ): List<AuditVerificationCheckpoint> = chainStore.checkpoints(tx, scope).map {
            if (it.sequence in damagedCheckpoints) AuditVerificationCheckpoint.Damaged(it.sequence)
            else AuditVerificationCheckpoint.Readable(it)
        }
    }

    private fun readable(scope: TransactionScope) {
        if (scope in unreadable) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
    }

    fun verifier(
        chain: AuditChainStore = store,
        initialized: Boolean = true,
        signingInterval: Duration = StoredAuditVerifier.MAX_SIGNING_INTERVAL,
        registry: TenantRegistry = tenants,
    ) = StoredAuditVerifier(unit, chain, registry, keys, PRUEF_INSTALLATION, signingInterval) { initialized }

    /** Die Restore-Erfassung über demselben Bestand; [keys] ist der Prüfport oder eine Sicht darauf. */
    fun recovery(
        keys: AuditKeyProvider = this.keys,
        observer: ObservabilityPort? = null,
        installationId: String? = PRUEF_INSTALLATION,
        now: () -> Instant = { pruefZeit },
        unit: UnitOfWork = this.unit,
    ) = StoredAuditRecovery(
        unit, store, tenants, ChainedAuditWriter(log, installationId, now), keys, installationId, now, observer,
    )

    /** Die Schritte der Initialisierung mit Restore-Angabe über [recovery] und [verifier]. */
    fun restoreInitialization(
        recovery: StoredAuditRecovery, observer: ObservabilityPort? = null, unit: UnitOfWork = this.unit,
    ) = RestoreInitialization(unit, tenants, recovery, recovery::includesInstallation, verifier(), observer) { pruefZeit }

    override fun tenant(tenantId: TenantId, state: TenantState) = tenant(tenantId, state, pruefZeit)

    /** Legt den Mandanten mit dem Zeitpunkt [since] seines Zustands an, bei `DELETED` dem der Löschung. */
    fun tenant(tenantId: TenantId, state: TenantState, since: Instant) {
        unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            tenants.insert(tx, Tenant(tenantId, state, 1, since))
        }
    }

    override fun append(draft: AuditEventDraft, committedAt: Instant, archived: Boolean): AuditRecord {
        val scope = draft.tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
        val writer = ChainedAuditWriter(log, PRUEF_INSTALLATION) { committedAt }
        unit.execute(scope) { tx ->
            writer.append(tx, scope, listOf(draft))
            if (archived) chainStore.archive(tx, scope, draft.auditId)
        }
        if (archived) this.archived += chain(scope).map { it.event.draft.auditId }
        return chain(scope).last()
    }

    override fun chain(scope: TransactionScope): List<AuditRecord> =
        unit.execute(scope) { chainStore.records(it, scope, null, Int.MAX_VALUE) }

    /** Der Archivteil ist der Anfang der Kette bis zum zuletzt überführten Glied. */
    override fun archive(scope: TransactionScope): List<AuditRecord> =
        chain(scope).let { all -> all.take(all.indexOfLast { it.event.draft.auditId in archived } + 1) }

    override fun setChainReadable(tenantId: TenantId, readable: Boolean) {
        val scope = TransactionScope.Tenant(tenantId)
        if (readable) unreadable -= scope else unreadable += scope
    }

    fun setReadable(scope: TransactionScope, readable: Boolean) {
        if (readable) unreadable -= scope else unreadable += scope
    }

    override fun checkpoints(scope: TransactionScope): List<AuditCheckpoint> =
        unit.execute(scope) { chainStore.checkpoints(it, scope) }

    /**
     * Legt in der Verwahrung den Schlüssel [keyId] von [scope] an, gültig ab `EPOCH`; eine vorhandene Kennung bekommt
     * ein neues Schlüsselpaar.
     */
    fun introduce(scope: TransactionScope, keyId: String, algorithm: AuditKeyAlgorithm): PruefSigner {
        custody.introduce(scope, keyId, algorithm, Instant.EPOCH, null)
        return PruefSigner(custody, scope, keyId)
    }

    /** Der Schlüssel, mit dem [appendCheckpoint] in [scope] signiert; ohne [signWith] ein Ed25519-Schlüssel. */
    fun signer(scope: TransactionScope): PruefSigner =
        signing.getOrPut(scope) { introduce(scope, "Schlüssel-😀", AuditKeyAlgorithm.ED25519) }

    fun signWith(scope: TransactionScope, signer: PruefSigner) {
        signing[scope] = signer
    }

    /**
     * Signiert einen Prüfpunkt auf den Kopf, oder auf [head], mit [signer] des Geltungsraums und hängt sein Ereignis
     * `AUDIT_CHECKPOINT` an, wie es der Lauf tut.
     */
    override fun appendCheckpoint(
        scope: TransactionScope, signedAt: Instant, head: AuditHead?, archived: Boolean,
    ): AuditCheckpoint {
        val sequence = (checkpoints(scope).lastOrNull()?.sequence ?: 0L) + 1
        val cp = checkpoint(scope, sequence, signedAt, signer(scope), head)
        save(scope, cp)
        append(draft(scope, next++, signedAt).copy(action = "AUDIT_CHECKPOINT"), signedAt, archived)
        return cp
    }

    /** Entfernt den jüngsten Prüfpunkt und die Glieder hinter seinem Kopf; der Kettenkopf nennt danach diesen Kopf. */
    override fun loseLatestCheckpointAndTail(scope: TransactionScope) {
        val latest = checkpoints(scope).last()
        replaceCheckpoints(scope) { all -> all.filter { it.sequence != latest.sequence } }
        rewrite(scope) { chain -> chain.take(chain.indexOfFirst { it.event.draft.auditId == latest.headAuditId } + 1) }
        setHead(scope, AuditHead(latest.headAuditId, latest.headHash))
    }

    override fun setVerificationKeysLoaded(scope: TransactionScope, loaded: Boolean) {
        if (loaded) keys.missing -= scope else keys.missing += scope
    }

    /** Setzt den Kettenkopf von [scope] an `AuditLog` vorbei. */
    fun setHead(scope: TransactionScope, head: AuditHead) =
        unit.execute(scope) { tx -> (tx as MemoryTransaction).put(auditKey(null, scope, "audit-head"), head) }

    fun checkpoint(
        scope: TransactionScope,
        sequence: Long,
        at: Instant,
        signer: PruefSigner,
        head: AuditHead? = null,
        gap: AuditGap? = null,
    ): AuditCheckpoint {
        val records = chain(scope)
        val resolvedHead = head ?: records.last().event.let { AuditHead(it.draft.auditId, it.eventHash) }
        return signer.sign(
            AuditCheckpoint(
                scope.tenantOrNull(), sequence, checkNotNull(resolvedHead.auditId),
                checkNotNull(resolvedHead.eventHash), records.first().event.previousHash, at,
                signer.keyId, gap, "",
            ),
        )
    }

    fun save(scope: TransactionScope, checkpoint: AuditCheckpoint) =
        unit.execute(scope) { chainStore.saveCheckpoint(it, scope, checkpoint) }

    /** Ändert das gespeicherte Glied [auditId] wie eine Zeile der Datenbank; Hash und Kette bleiben, wie sie waren. */
    fun change(scope: TransactionScope, auditId: UUID, change: (AuditEventDraft) -> AuditEventDraft) =
        rewrite(scope) { chain ->
            chain.map {
                if (it.event.draft.auditId != auditId) it
                else it.copy(event = it.event.copy(draft = change(it.event.draft)))
            }
        }

    /**
     * Ändert das Glied [auditId] und bildet seinen `eventHash` neu, wie es ein Schreiber mit Zugriff auf die
     * Datenhaltung täte; ist es das letzte, nennt der Kopf danach den neuen Hash. Die Nachfolger bleiben, wie sie
     * waren.
     */
    fun forge(scope: TransactionScope, auditId: UUID, change: (AuditEventDraft) -> AuditEventDraft) {
        var forged: AuditRecord? = null
        rewrite(scope) { chain ->
            chain.map {
                if (it.event.draft.auditId != auditId) it else {
                    val draft = change(it.event.draft)
                    val hash = ChainedAuditWriter.eventHash(draft, it.event.previousHash)
                    it.copy(event = it.event.copy(draft = draft, eventHash = hash)).also { record -> forged = record }
                }
            }
        }
        val record = checkNotNull(forged)
        if (chain(scope).last().event.draft.auditId == auditId) {
            setHead(scope, AuditHead(auditId, record.event.eventHash))
        }
    }

    /** Entfernt das Glied [auditId] aus der Mitte der Kette; Kopf und Nachfolger bleiben. */
    fun delete(scope: TransactionScope, auditId: UUID) =
        rewrite(scope) { chain -> chain.filterNot { it.event.draft.auditId == auditId } }

    /** Entfernt alle Glieder und Prüfpunkte an `AuditLog` vorbei; der Kettenkopf bleibt stehen. */
    fun clear(scope: TransactionScope) {
        rewrite(scope) { emptyList() }
        replaceCheckpoints(scope) { emptyList() }
    }

    fun damageRecord(auditId: UUID) {
        damagedRecords += auditId
    }

    fun repairRecord(auditId: UUID) {
        damagedRecords -= auditId
    }

    fun damageCheckpoint(sequence: Long) {
        damagedCheckpoints += sequence
    }

    fun replaceCheckpoints(scope: TransactionScope, change: (List<AuditCheckpoint>) -> List<AuditCheckpoint>) {
        unit.execute(scope) { tx ->
            val replaced = change(chainStore.checkpoints(tx, scope))
            (tx as MemoryTransaction).put(auditKey(null, scope, "audit-checkpoint"), replaced)
        }
    }

    /** Die Zahl der angelegten Kettenköpfe beider Geltungsräume. */
    fun heads(): Int = database.committedEntries("audit-head").size

    private fun rewrite(scope: TransactionScope, change: (List<AuditRecord>) -> List<AuditRecord>) {
        unit.execute(scope) { tx ->
            val key = auditKey(null, scope)
            val stored = ((tx as MemoryTransaction).get(key) as List<*>).filterIsInstance<AuditRecord>()
            tx.put(key, change(stored))
        }
    }

    fun draft(scope: TransactionScope, sequence: Long, at: Instant = pruefZeit) = AuditEventDraft(
        tenantId = scope.tenantOrNull(), auditId = UUID(0, sequence), actor = Actor("fixture", "synthetic-operator"),
        action = "OBJECT_CREATE", objectRef = ObjectRef("OBJECT", "contract-object", "object-$sequence", 1),
        occurredAt = at, correlationId = "synthetic-canary-$sequence", outcome = "EXECUTED",
        installationId = PRUEF_INSTALLATION.takeIf { scope == TransactionScope.Installation },
    )
}

internal fun TransactionScope.tenantOrNull(): TenantId? = (this as? TransactionScope.Tenant)?.tenantId

/**
 * Prüfport über dem gebundenen Double: reicht `keys` und `sign` an [inner] weiter und spielt allein Fehler ein. Für
 * einen Geltungsraum in [missing] endet `keys` mit einer Ausnahme (Bestand nicht geladen); ein Schlüssel, dessen
 * `tenantId` und `keyId` in [hidden] stehen, fehlt in der Antwort, einer in [doubled] steht darin zweimal.
 */
internal class PruefSchluesselSicht(private val inner: AuditKeyProvider) : AuditKeyProvider by inner {
    val missing = mutableSetOf<TransactionScope>()
    val hidden = mutableSetOf<Pair<TenantId?, String>>()
    val doubled = mutableSetOf<Pair<TenantId?, String>>()

    override fun keys(scope: TransactionScope): List<AuditSigningKey> {
        check(scope !in missing) { "Schlüsselbestand nicht geladen" }
        return inner.keys(scope).filterNot { (it.tenantId to it.keyId) in hidden }
            .flatMap { if ((it.tenantId to it.keyId) in doubled) listOf(it, it) else listOf(it) }
    }
}

/**
 * Signiert Prüfpunkte über `sign` des gebundenen Doubles mit dem Schlüssel [keyId] von [scope]; die signierten Bytes
 * bildet [checkpointBytes] unabhängig vom Produktschreiber (`SPEC-222` Nr. 2).
 */
internal class PruefSigner(private val custody: AuditKeyProvider, val scope: TransactionScope, val keyId: String) {
    fun sign(checkpoint: AuditCheckpoint): AuditCheckpoint {
        val signature = custody.sign(scope, keyId, checkpointBytes(checkpoint))
        return checkpoint.copy(signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signature))
    }
}

/** ASCII-Feldreihenfolge und UTF-8 der signierten Bytes eines Prüfpunkts, Zeit mit neun Nachkommastellen. */
private fun checkpointBytes(cp: AuditCheckpoint): ByteArray {
    val time = DateTimeFormatterBuilder().appendInstant(9).toFormatter()
    val fields = mutableListOf("\"anchorHash\":\"${cp.anchorHash}\"")
    cp.gap?.let {
        fields += "\"gap\":{\"from\":\"${time.format(it.from)}\",\"fromSequence\":\"${it.fromSequence}\"," +
            "\"to\":\"${time.format(it.to)}\",\"toSequence\":\"${it.toSequence}\"}"
    }
    fields += "\"headAuditId\":\"${cp.headAuditId}\""
    fields += "\"headHash\":\"${cp.headHash}\""
    fields += "\"keyId\":\"${cp.keyId}\""
    fields += "\"sequence\":\"${cp.sequence}\""
    fields += "\"signedAt\":\"${time.format(cp.signedAt)}\""
    cp.tenantId?.let { fields += "\"tenantId\":\"${it.value}\"" }
    return fields.joinToString(",", "{", "}").encodeToByteArray()
}
