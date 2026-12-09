package io.github.pt9912.openiam.referenzanwendung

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
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.StoredAuditVerifier
import io.github.pt9912.openiam.blf.testing.FixtureAuditVerifier
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.sql.DriverManager
import java.time.Instant
import java.time.format.DateTimeFormatterBuilder
import java.util.Base64
import java.util.UUID

internal const val AUDIT_VERIFY_INSTALLATION = "contract-installation"
internal val auditVerifyTime: Instant = Instant.parse("2033-01-02T03:04:05.123456789Z")

internal class AuditVerifierPostgresFixture(val url: String) : FixtureAuditVerifier {
    val unit = PostgresUnitOfWork(::connect)
    val storage = PostgresAuditChainStore(AUDIT_VERIFY_INSTALLATION)
    private val tenants = PostgresTenantRegistry()
    private val log = PostgresAuditLog(AUDIT_VERIFY_INSTALLATION)
    private var next = 9_000_000L
    val keys = FixturePublicAuditKeys()

    fun connect() = DriverManager.getConnection(url)

    fun verifier(store: AuditChainStore = storage, initialized: Boolean = true) = StoredAuditVerifier(
        PostgresUnitOfWork.readOnlySnapshot(::connect), store, tenants, keys, AUDIT_VERIFY_INSTALLATION,
    ) { initialized }

    fun clear() {
        execute("TRUNCATE blf_tenant, blf_audit, blf_audit_head, blf_audit_checkpoint, " +
            "blf_installation_audit_event, blf_installation_audit_head, blf_installation_audit_checkpoint CASCADE")
        keys.clear()
    }

    override fun tenant(tenantId: TenantId, state: TenantState) {
        unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            tenants.insert(tx, Tenant(tenantId, state, 1, auditVerifyTime))
        }
        keys.enable(TransactionScope.Tenant(tenantId))
    }

    override fun append(draft: AuditEventDraft, committedAt: Instant, archived: Boolean): AuditRecord {
        val scope = draft.tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
        val writer = ChainedAuditWriter(log, AUDIT_VERIFY_INSTALLATION) { committedAt }
        unit.execute(scope) { tx ->
            writer.append(tx, scope, listOf(draft))
            if (archived) storage.archive(tx, scope, draft.auditId)
        }
        return chain(scope).last()
    }

    override fun chain(scope: TransactionScope): List<AuditRecord> =
        unit.execute(scope) { storage.records(it, scope, null, Int.MAX_VALUE) }

    override fun archive(scope: TransactionScope): List<AuditRecord> {
        val tenant = scope.auditTenant()
        require(tenant != null)
        val count = connect().use { connection ->
            connection.prepareStatement("SELECT archived_through FROM blf_audit_head WHERE tenant_id = ?").use {
                it.setString(1, tenant.value)
                it.executeQuery().use { rows -> if (rows.next()) rows.getInt(1) else 0 }
            }
        }
        return chain(scope).take(count)
    }

    override fun appendCheckpoint(
        scope: TransactionScope, signedAt: Instant, head: AuditHead?, archived: Boolean,
    ): AuditCheckpoint {
        val sequence = (checkpoints(scope).lastOrNull()?.sequence ?: 0L) + 1
        val key = keys.signers(scope).first()
        val cp = checkpoint(scope, sequence, signedAt, key, head)
        save(scope, cp)
        append(draft(scope, next++, signedAt).copy(action = "AUDIT_CHECKPOINT"), signedAt, archived)
        return cp
    }

    fun checkpoint(
        scope: TransactionScope,
        sequence: Long,
        at: Instant,
        signer: FixtureSigner,
        head: AuditHead? = null,
        gap: AuditGap? = null,
    ): AuditCheckpoint {
        val records = chain(scope)
        val resolvedHead = head ?: records.last().event.let { AuditHead(it.draft.auditId, it.eventHash) }
        return signer.sign(
            AuditCheckpoint(
                scope.auditTenant(), sequence, checkNotNull(resolvedHead.auditId), checkNotNull(resolvedHead.eventHash),
                records.first().event.previousHash, at, signer.publicKey.keyId, gap, "",
            ),
        )
    }

    fun save(scope: TransactionScope, checkpoint: AuditCheckpoint) =
        unit.execute(scope) { storage.saveCheckpoint(it, scope, checkpoint) }

    override fun checkpoints(scope: TransactionScope): List<AuditCheckpoint> =
        unit.execute(scope) { storage.checkpoints(it, scope) }

    override fun loseLatestCheckpointAndTail(scope: TransactionScope) {
        val tenant = requireNotNull(scope.auditTenant()).value
        val checkpoints = checkpoints(scope)
        val latest = checkpoints.last()
        val keptAudit = chain(scope).first { it.event.previousHash == latest.headHash }
        val keptIndex = chain(scope).indexOf(keptAudit)
        val kept = chain(scope)[keptIndex - 1].event
        connect().use { connection ->
            connection.autoCommit = false
            connection.prepareStatement("DELETE FROM blf_audit_checkpoint WHERE tenant_id = ? AND sequence = ?").use {
                it.setString(1, tenant)
                it.setLong(2, latest.sequence)
                it.executeUpdate()
            }
            connection.prepareStatement("DELETE FROM blf_audit WHERE tenant_id = ? AND sequence > ?").use {
                it.setString(1, tenant)
                it.setLong(2, keptIndex.toLong())
                it.executeUpdate()
            }
            connection.prepareStatement("UPDATE blf_audit_head SET sequence=?,audit_id=?,event_hash=? WHERE tenant_id=?")
                .use {
                    it.setLong(1, keptIndex.toLong())
                    it.setObject(2, kept.draft.auditId)
                    it.setString(3, kept.eventHash)
                    it.setString(4, tenant)
                    it.executeUpdate()
                }
            connection.commit()
        }
    }

    override fun setVerificationKeysLoaded(scope: TransactionScope, loaded: Boolean) {
        if (loaded) keys.enable(scope) else keys.missing += scope
    }

    fun execute(sql: String) {
        connect().use { connection -> connection.createStatement().use { it.execute(sql) } }
    }

    fun countHeads(): Int = connect().use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery(
                "SELECT (SELECT count(*) FROM blf_audit_head)+(SELECT count(*) FROM blf_installation_audit_head)",
            ).use { rows -> rows.next(); rows.getInt(1) }
        }
    }

    fun draft(scope: TransactionScope, sequence: Long, at: Instant = auditVerifyTime) = AuditEventDraft(
        tenantId = scope.auditTenant(), auditId = UUID(0, sequence), actor = Actor("fixture", "synthetic-operator"),
        action = "OBJECT_CREATE", objectRef = ObjectRef("OBJECT", "contract-object", "object-$sequence", 1),
        occurredAt = at, correlationId = "synthetic-canary-$sequence", outcome = "EXECUTED",
        installationId = AUDIT_VERIFY_INSTALLATION.takeIf { scope == TransactionScope.Installation },
    )
}

internal fun TransactionScope.auditTenant(): TenantId? = (this as? TransactionScope.Tenant)?.tenantId

internal class FixturePublicAuditKeys : AuditKeyProvider {
    private val keysets = mutableMapOf<TransactionScope, MutableList<FixtureSigner>>()
    val missing = mutableSetOf<TransactionScope>()

    fun signers(scope: TransactionScope): List<FixtureSigner> = keysets.getOrPut(scope) {
        mutableListOf(FixtureSigner.create(scope, "Schlüssel-😀", AuditKeyAlgorithm.ED25519))
    }

    fun set(scope: TransactionScope, vararg signers: FixtureSigner) {
        keysets[scope] = signers.toMutableList()
    }

    fun enable(scope: TransactionScope) {
        missing -= scope
    }

    fun clear() {
        keysets.clear()
        missing.clear()
    }

    override fun keys(scope: TransactionScope): List<AuditSigningKey> {
        check(scope !in missing)
        return signers(scope).map { it.publicKey }
    }

    override fun sign(scope: TransactionScope, keyId: String, data: ByteArray): ByteArray =
        error("Der Prüfport ruft keine Signaturerzeugung")
}

internal class FixtureSigner(val publicKey: AuditSigningKey, private val pair: KeyPair) {
    fun sign(checkpoint: AuditCheckpoint): AuditCheckpoint {
        val name = if (publicKey.algorithm == AuditKeyAlgorithm.ED25519) "Ed25519" else "SHA256withECDSA"
        val signature = Signature.getInstance(name)
        signature.initSign(pair.private)
        signature.update(independentCheckpointBytes(checkpoint))
        return checkpoint.copy(signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signature.sign()))
    }

    fun compromised(at: Instant): FixtureSigner = FixtureSigner(publicKey.copy(compromisedFrom = at), pair)

    companion object {
        fun create(scope: TransactionScope, keyId: String, algorithm: AuditKeyAlgorithm): FixtureSigner {
            val generator = when (algorithm) {
                AuditKeyAlgorithm.ED25519 -> KeyPairGenerator.getInstance("Ed25519")
                AuditKeyAlgorithm.ECDSA_P256 -> KeyPairGenerator.getInstance("EC").apply {
                    initialize(ECGenParameterSpec("secp256r1"))
                }
            }
            val pair = generator.generateKeyPair()
            return FixtureSigner(AuditSigningKey(scope.auditTenant(), keyId, algorithm, pair.public, Instant.EPOCH), pair)
        }
    }
}

/** Erwartete ASCII-Feldreihenfolge und UTF-8 der synthetischen Signaturvektoren, unabhängig vom Produktschreiber. */
private fun independentCheckpointBytes(cp: AuditCheckpoint): ByteArray {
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
