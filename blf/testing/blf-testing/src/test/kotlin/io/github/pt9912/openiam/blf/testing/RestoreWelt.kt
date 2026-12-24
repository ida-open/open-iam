package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditChainMaintenance
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Instant

internal val restoreTenant = TenantId("restored")
internal val restoreScope = TransactionScope.Tenant(restoreTenant)

/** Zeitpunkt des Restores, nach allen Ereignissen aus [RestoreWelt.history] und vor `pruefZeit`. */
internal val restoreAt: Instant = pruefZeit.minusSeconds(3_600)

/**
 * Bestand vor dem Restore: Ketten mit Prüfpunkten und je ein Schlüssel. Die Erfassung läuft über [signer], der jeden
 * Aufruf von `sign` festhält und Ausfälle einspielt, und meldet an [signals].
 */
internal class RestoreWelt(vararg tenants: TenantId = arrayOf(restoreTenant)) {
    val db = AuditPruefBestand()
    val signer = ZaehlenderSigner(db.keys)
    val signals = Meldungen()
    private var next = 1L

    init {
        tenants.forEach { db.tenant(it, TenantState.ACTIVE) }
    }

    fun recovery(observer: ObservabilityPort? = signals, installationId: String? = PRUEF_INSTALLATION) =
        db.recovery(signer, observer, installationId)

    /** [checkpoints] Paare aus Ereignis und Prüfpunkt, danach ein Ereignis; ohne Prüfpunkt allein das Ereignis. */
    fun history(scope: TransactionScope = restoreScope, checkpoints: Int = 0) {
        db.signer(scope)
        val start = restoreAt.minusSeconds(1_000)
        repeat(checkpoints) {
            event(scope, start.plusSeconds(it * 10L))
            db.appendCheckpoint(scope, start.plusSeconds(it * 10L + 1))
        }
        event(scope, start.plusSeconds(500))
    }

    fun event(scope: TransactionScope, at: Instant): AuditEvent = db.append(db.draft(scope, next++, at), at).event

    /**
     * Entfernt das erste Glied; der jüngste Prüfpunkt trägt danach dessen Hash als Anker und eine gültige Signatur.
     * Liefert den Anker.
     */
    fun shorten(scope: TransactionScope = restoreScope): String {
        val removed = db.chain(scope).first().event
        db.delete(scope, removed.draft.auditId)
        val newest = db.checkpoints(scope).last()
        db.replaceCheckpoints(scope) { all ->
            all.dropLast(1) + db.signer(scope).sign(newest.copy(anchorHash = removed.eventHash, signature = ""))
        }
        return removed.eventHash
    }

    /** Der jüngste Prüfpunkt von [scope] trägt die beschädigte Nummer [sequence]. */
    fun damageNumber(sequence: Long, scope: TransactionScope = restoreScope) =
        db.replaceCheckpoints(scope) { all -> all.dropLast(1) + all.last().copy(sequence = sequence) }

    fun record(
        restoreId: String = "restore-1", lastKnown: Long? = null, at: Instant = restoreAt,
        tenantId: TenantId = restoreTenant,
    ): Boolean = recovery().recordRestore(tenantId, restoreId, at, lastKnown)

    fun restores(scope: TransactionScope = restoreScope): List<AuditEvent> =
        db.chain(scope).map { it.event }.filter { it.draft.action == "AUDIT_RESTORE" }

    fun gapCheckpoints(scope: TransactionScope = restoreScope): List<AuditCheckpoint> =
        db.checkpoints(scope).filter { it.gap != null }

    fun verify(lastKnown: Long? = null): ChainVerification = db.verifier().verifyChain(restoreTenant, lastKnown)

    fun head(scope: TransactionScope = restoreScope) = db.unit.execute(scope) { db.chainStore.readHead(it, scope) }
}

internal fun AuditEvent.restoreData(): AuditChainMaintenance = checkNotNull(draft.chainMaintenance)

internal fun ChainVerification.findingCodes(): List<FindingCode> = findings.map(Finding::code)

internal fun ChainVerification.manipulations(): List<FindingCode> =
    findings.filter { it.severity == FindingSeverity.MANIPULATION }.map(Finding::code)

/**
 * Prüfport, der die Aufrufe in ihrer Folge festhält; für einen Geltungsraum in [failing] scheitert `sign`, und `keys`
 * nennt zusätzlich die Schlüssel in [added].
 */
internal class ZaehlenderSigner(private val inner: AuditKeyProvider) : AuditKeyProvider {
    val calls = mutableListOf<String>()
    val signed = mutableListOf<Pair<TransactionScope, String>>()
    val failing = mutableSetOf<TransactionScope>()
    val added = mutableListOf<AuditSigningKey>()

    override fun keys(scope: TransactionScope): List<AuditSigningKey> {
        calls += "keys"
        return inner.keys(scope) + added
    }

    override fun sign(scope: TransactionScope, keyId: String, data: ByteArray): ByteArray {
        calls += "sign"
        signed += scope to keyId
        check(scope !in failing) { GEHEIMNIS }
        return inner.sign(scope, keyId, data)
    }

    companion object {
        const val GEHEIMNIS = "geheimer Text der Ausnahme"
    }
}

/** `ObservabilityPort`, der Zähler und Logeinträge festhält. */
internal class Meldungen : ObservabilityPort {
    val counts = mutableListOf<Pair<String, Map<String, String>>>()
    val logs = mutableListOf<LogEntry>()

    override fun startSpan(span: SpanStart): Span = error("kein Span")

    override fun count(name: String, delta: Long, attributes: Map<String, String>) {
        check(delta == 1L)
        counts += name to attributes
    }

    override fun record(name: String, value: Double, attributes: Map<String, String>) = error("keine Verteilung")

    override fun gauge(name: String, read: () -> List<Sample>): Registration = error("kein Momentwert")

    override fun log(entry: LogEntry) {
        logs += entry
    }

    override fun currentTraceContext(): TraceContext? = null
}

/** Legt den Schlüssel [keyId] von [scope] mit seiner Gültigkeit an. */
internal fun AuditPruefBestand.key(scope: TransactionScope, keyId: String, from: Instant, until: Instant? = null) =
    custody.introduce(scope, keyId, AuditKeyAlgorithm.ED25519, from, until)
