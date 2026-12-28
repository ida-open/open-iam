package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Duration
import java.util.UUID

/** Ein Portaufruf. [grant] hält für das Audit auch nach einer Abweisung die fachlichen Kennungen. */
internal class GrantSession(
    val tx: Transaction,
    val rights: GrantRights,
    private val grants: GrantRecords,
    private val clock: Clock,
    private val ttl: Duration,
    private val ledger: CommandLedger,
) {

    var replay = false
        private set

    var grant: ReidentificationGrant? = null
        private set

    fun requireGrant(id: UUID): ReidentificationGrant {
        val found = grants.lock(tx, rights.tenant, id) ?: throw BlfException(ErrorCode.ACCESS_DENIED)
        grant = found
        return found
    }

    fun request(ref: GrantObject, attributes: List<String>, purpose: ReidentificationPurpose): ReidentificationGrant {
        val now = clock.now()
        return ReidentificationGrant(
            rights.tenant, UUID.randomUUID(), ref, attributes, purpose, rights.actor, null, GrantStatus.REQUESTED,
            now, null, now.plus(ttl), null,
        ).also { grant = it }
    }

    fun insert(value: ReidentificationGrant) = grants.insert(tx, value)

    fun current(value: ReidentificationGrant): ReidentificationGrant {
        val end = value.expiresAt ?: return value
        if (value.status != GrantStatus.REQUESTED && value.status != GrantStatus.APPROVED) return value
        if (clock.now() < end) return value
        return value.copy(status = GrantStatus.EXPIRED).also { grants.change(tx, value, it) }
    }

    fun decide(before: ReidentificationGrant, decision: GrantDecision) {
        if (before.status != GrantStatus.REQUESTED) throw BlfException(ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        val next = if (decision == GrantDecision.APPROVE) {
            rights.decisive()
            rights.separate(before)
            val now = clock.now()
            before.copy(
                status = GrantStatus.APPROVED, approvedBy = rights.actor, approvedAt = now, expiresAt = now.plus(ttl),
            )
        } else before.copy(status = GrantStatus.REJECTED)
        grants.change(tx, before, next)
    }

    fun consume(before: ReidentificationGrant) {
        grants.change(tx, before, before.copy(status = GrantStatus.USED, usedAt = clock.now()))
    }

    fun command(method: String, id: String, payload: Map<String, Any>): GrantCommand {
        val key = CommandKey(
            rights.tenant, CommandCaller.Principal(rights.principal.issuer, rights.principal.principalId),
            "ReidentificationPort.$method", id,
        )
        val digest = Sha256.hex(CanonicalJson.writeCommand(payload))
        val hit = ledger.lookup(tx, key) { digest }
        replay = hit != null
        if (hit != null) rights.replay(hit.questions)
        return GrantCommand(ledger, tx, key, digest, hit?.result, rights)
    }
}

/** Im Ledger steht allein die Kennung der Freigabe, auch wenn sie nach der Wiederholung abgelaufen ist. */
internal class GrantCommand(
    private val ledger: CommandLedger,
    private val tx: Transaction,
    private val key: CommandKey,
    private val digest: String,
    val previous: String?,
    private val rights: GrantRights,
) {
    fun record(id: UUID) {
        ledger.record(tx, key, CommandDigest(digest), CommandReplay(rights.allowed, CanonicalJson.write(id.toString())),
            emptyList())
    }
}
