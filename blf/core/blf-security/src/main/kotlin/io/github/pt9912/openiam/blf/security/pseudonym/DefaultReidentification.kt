package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AuditReidentificationPhase
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.ReidentifiedValues
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Duration
import java.util.UUID

/** Produktive Rückführung. Eine Antwort mit Klartext verlässt den Port erst nach dem Commit. */
class DefaultReidentification(
    unitOfWork: UnitOfWork,
    authorization: AuthorizationStep,
    objects: ObjectStore,
    people: PrincipalIdentity?,
    counters: CounterStore,
    audit: AuditWriter,
    clock: Clock,
    ledger: CommandLedger,
    records: RecordStore,
    private val catalog: CatalogView,
    vault: PseudonymVault,
    keys: PseudonymKeyProvider?,
    initialized: () -> Boolean,
    correlationIds: CorrelationIdForm,
    metrics: ObservabilityPort?,
    ttl: Duration = GrantLifetime.DEFAULT,
) : ReidentificationPort {
    init {
        GrantLifetime.validate(ttl)
    }

    private val transactions = GrantTransactions(
        unitOfWork, authorization, objects, people, counters, audit, clock, ledger, GrantRecords(records), ttl,
        initialized, correlationIds, metrics,
    )
    private val recovery = GrantVault(vault, keys, RecordPseudonymKeyStore(records))

    override fun request(
        context: SecurityContext,
        typeId: String,
        objectId: UUID,
        attributeIds: List<String>,
        purpose: ReidentificationPurpose,
        commandId: String,
    ): UUID {
        val entry = transactions.enter("request", context)
        val attributes = attributeIds.toList()
        return transactions.run(entry, AuditReidentificationPhase.REQUESTED, commandId) { session ->
            val command = session.command("request", commandId, mapOf(
                "typeId" to typeId, "objectId" to objectId.toString(),
                "attributeIds" to attributes, "purpose" to purpose.name,
            ))
            validate(typeId, attributes)
            val ref = GrantObject(typeId, objectId)
            val grant = session.request(ref, attributes, purpose)
            if (command.previous != null) {
                UUID.fromString(JsonReader.read(command.previous) as String)
            } else {
                val current = session.rights.request(ref, attributes)
                if (current == null) throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
                checkAttributes(typeId, attributes)
                session.insert(grant)
                command.record(grant.grantId)
                grant.grantId
            }
        }
    }

    override fun read(context: SecurityContext, grantId: UUID): ReidentificationGrant =
        transactions.run(transactions.enter("read", context), null) { session ->
            val grant = session.requireGrant(grantId)
            session.rights.read(grant)
            session.current(grant)
        }

    override fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision, commandId: String) {
        val entry = transactions.enter("decide", context)
        val phase = if (decision == GrantDecision.APPROVE) AuditReidentificationPhase.APPROVED
        else AuditReidentificationPhase.REJECTED
        transactions.run(entry, phase, commandId) { session ->
            val command = session.command("decide", commandId, mapOf(
                "grantId" to grantId.toString(), "decision" to decision.name,
            ))
            val grant = session.requireGrant(grantId)
            if (command.previous == null) {
                session.rights.approve(grant.objectRef)
                session.decide(session.current(grant), decision)
                command.record(grantId)
            } else if (decision == GrantDecision.APPROVE) {
                session.rights.decisive()
            }
        }
    }

    override fun execute(context: SecurityContext, grantId: UUID): ReidentifiedValues =
        transactions.run(transactions.enter("execute", context), AuditReidentificationPhase.EXECUTED) { session ->
            val grant = session.requireGrant(grantId)
            val current = session.rights.request(grant.objectRef, grant.attributeIds)
            if (!session.rights.sameRequester(grant)) throw BlfException(ErrorCode.ACCESS_DENIED)
            if (session.current(grant).status != GrantStatus.APPROVED) {
                throw BlfException(ErrorCode.REIDENTIFICATION_GRANT_INVALID)
            }
            if (current == null) throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
            val result = recovery.recover(session.tx, grant, current)
            session.consume(grant)
            result
        }

    private fun validate(typeId: String, attributes: List<String>) {
        if (!TYPE.matches(typeId) || attributes.isEmpty() || attributes.any { !ATTRIBUTE.matches(it) } ||
            attributes.size != attributes.distinct().size) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    private fun checkAttributes(typeId: String, attributes: List<String>) {
        val properties = catalog.snapshot(typeId)?.propertyDefinitions.orEmpty().associateBy { it.attributeId }
        val modes = attributes.map {
            properties[it]?.pseudonymization ?: throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        if (modes.any { it != Pseudonymization.TOKENIZED }) {
            throw BlfException(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE)
        }
    }

    private companion object {
        val TYPE = Regex("[a-z][a-z0-9_]{0,39}")
        val ATTRIBUTE = Regex("[a-z][A-Za-z0-9_]{0,39}")
    }
}
