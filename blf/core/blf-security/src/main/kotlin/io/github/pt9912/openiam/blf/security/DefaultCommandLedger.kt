package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Duration
import java.util.UUID

/** Aufbewahrung und Inhaltsvergleich der Aufzeichnungen nach SPEC-443. */
class DefaultCommandLedger(
    private val store: CommandStore,
    private val clock: Clock,
    retentionDays: Int = DEFAULT_RETENTION_DAYS,
) : CommandLedger {
    private val retention = Duration.ofDays(retentionDays.toLong())

    init {
        if (retentionDays < 1) throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
    }

    override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?): CommandReplay? {
        val record = store.lock(tx, key.tenantId, key) ?: return null
        if (record.key.tenantId != key.tenantId) {
            LOG.log(System.Logger.Level.WARNING, "Die Datenhaltung lieferte eine fremde Kommandoaufzeichnung")
            return null
        }
        if (record.key != key) {
            LOG.log(System.Logger.Level.WARNING, "Die Datenhaltung antwortete vertragswidrig")
            throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
        if (key.caller is CommandCaller.Principal) {
            if (clock.now().isAfter(record.createdAt.plus(retention))) return null
            if (record.digest == null || requireNotNull(digest)(record.macKeyId) != record.digest) {
                throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
            }
        }
        return CommandReplay(record.questions, record.result)
    }

    override fun record(
        tx: Transaction,
        key: CommandKey,
        content: CommandDigest?,
        replay: CommandReplay,
        subjects: List<UUID>,
    ) {
        require((key.caller is CommandCaller.Principal) == (content != null)) { "Inhaltsdigest gehört zum Principal" }
        store.put(tx, key.tenantId, CommandRecord(
            key, clock.now(), content?.digest, content?.macKeyId, replay.questions, replay.result, subjects,
        ))
    }

    override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) =
        store.dropDigests(tx, tenantId, objectId)

    override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
        require(caller !is CommandCaller.Principal) { "Der Abschluss gehört einem Systemaufrufer" }
        store.removeByCaller(tx, tenantId, caller)
    }

    companion object {
        private val LOG = System.getLogger(DefaultCommandLedger::class.java.name)

        /** `COMMAND_ID_RETENTION` in ganzen Tagen (SPEC-444). */
        const val DEFAULT_RETENTION_DAYS = 7
    }
}
