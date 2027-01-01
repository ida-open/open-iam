package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.loadRejection
import io.github.pt9912.openiam.blf.model.withoutStand
import io.github.pt9912.openiam.blf.model.PseudonymConflict
import io.github.pt9912.openiam.blf.model.checkTransactionAttempts
import java.util.UUID

/**
 * Prüft den Mandanten ohne Sperre vor der Wahl der Sperrart (SPEC-300 Nr. 3 e)).
 * [readUnitOfWork] kann den Rechtezähler bereits beim Transaktionsbeginn sperren.
 */
fun <T> prepareObjectMutation(
    tenantId: TenantId, tenants: TenantRegistry, unitOfWork: UnitOfWork, readUnitOfWork: UnitOfWork,
    prepare: (Transaction) -> T,
): T {
    val scope = TransactionScope.Tenant(tenantId)
    unitOfWork.execute(scope) { tx ->
        val tenant = tenants.find(tx, tenantId, LockMode.NONE)
        if (tenant != null && tenant.tenantId != tenantId) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        when (tenant?.state) {
            null, TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
            TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
            TenantState.ACTIVE -> Unit
        }
    }
    return readUnitOfWork.execute(scope, prepare)
}

/** Transaktionsgrenze, Wiederholung und Abweisungs-Audit der Objekt- und Relationsports. */
internal class ObjectTransactions(
    private val unitOfWork: UnitOfWork,
    private val counters: CounterStore,
    private val audit: AuditWriter,
    private val mutations: ObjectMutationHooks,
    private val maxAttempts: Int,
    private val clock: Clock,
    private val effectIds: () -> UUID,
) {
    init {
        checkTransactionAttempts(maxAttempts)
    }

    /**
     * Führt [work] aus. Eine Abweisung, die ein Audit verlangt, rollt die Transaktion zurück; danach schreibt eine neue
     * Transaktion allein ihr Ereignis, und erst nach deren Commit erreicht der Code den Aufrufer (SPEC-442 Nr. 1).
     * Gelingt das Schreiben nicht, ist die Antwort `PERSISTENCE_UNAVAILABLE` (SPEC-442 Nr. 3).
     *
     * Ein Ladeereignis mit Stand (SPEC-041 i)) entsteht allein aus einer Abweisung, die ein Ladevertrag im Vorgang
     * vermerkt hat ([LoadRejections]); beim Modell ist der Code dann `POLICY_UNAVAILABLE`. Dieselben Typen aus einem
     * anderen Vertrag erreichen den Aufrufer als `BlfException` mit ihrem Code, ohne Stand und ohne Ereignis.
     */
    fun <T> execute(
        tenantId: TenantId, correlationId: String, source: UnitOfWork = unitOfWork, work: (Transaction) -> T,
    ): T = executePrepared(tenantId, correlationId, source, { Unit }) { tx, _ -> work(tx) }

    fun <P, T> executePrepared(
        tenantId: TenantId, correlationId: String, source: UnitOfWork = unitOfWork,
        prepare: () -> P, work: (Transaction, P) -> T,
    ): T = LoadRejections.within {
        try {
            attempts(tenantId, source, prepare, work)
        } catch (failure: RejectedRulePackageLoad) {
            if (!LoadRejections.noted(failure)) throw withoutStand(failure)
            reject(tenantId, failure.code,
                failure.rejectedStand.loadRejection(tenantId, correlationId, failure.code, clock.now(), effectIds()))
        } catch (failure: RejectedModelLoad) {
            if (!LoadRejections.noted(failure)) throw withoutStand(failure)
            reject(tenantId, ErrorCode.POLICY_UNAVAILABLE,
                failure.stand.loadRejection(tenantId, correlationId, failure.code, clock.now(), effectIds()))
        } catch (rejection: AuditedAuthorizationRejection) {
            reject(tenantId, rejection.code, rejection.event)
        } catch (rejection: AuditedRejection) {
            reject(tenantId, rejection.code, rejection.event, rejection.failure)
        }
    }

    private fun reject(
        tenantId: TenantId, code: ErrorCode, event: AuditEventDraft, failure: BlfException = BlfException(code),
    ): Nothing {
        attempts(tenantId) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            audit.append(tx, TransactionScope.Tenant(tenantId), listOf(mutations.rejectionEvent(tx, tenantId, event)))
        }
        throw failure
    }

    private fun <T> attempts(
        tenantId: TenantId, source: UnitOfWork = unitOfWork, work: (Transaction) -> T,
    ): T = attempts(tenantId, source, { Unit }) { tx, _ -> work(tx) }

    /**
     * Wiederholt bei `CONFLICT` bis [maxAttempts] (SPEC-441 Nr. 2 e)). Ein Konflikt der Pseudonymisierung
     * ([PseudonymConflict]) wiederholt höchstens einmal: Der zweite, gleich welcher Ursache, endet mit
     * `PSEUDONYMIZATION_UNAVAILABLE` (SPEC-237 Nr. 4). Jeder Durchlauf zählt.
     */
    private fun <P, T> attempts(
        tenantId: TenantId, source: UnitOfWork, prepare: () -> P, work: (Transaction, P) -> T,
    ): T {
        var attempt = 1
        var pseudonymConflict = false
        while (true) {
            try {
                val prepared = prepare()
                return source.execute(TransactionScope.Tenant(tenantId)) { tx -> work(tx, prepared) }
            } catch (failed: TransactionFailed) {
                val pseudonym = failed.kind == TransactionFailed.Kind.CONFLICT && failed.cause is PseudonymConflict
                if (pseudonym && pseudonymConflict) throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
                if (failed.kind != TransactionFailed.Kind.CONFLICT || attempt >= maxAttempts) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                pseudonymConflict = pseudonymConflict || pseudonym
                attempt++
            }
        }
    }
}

/**
 * Abweisung einer Schreibanfrage, die ein Ereignis `REJECTED` verlangt (SPEC-123 e)). [failure] erreicht nach dessen
 * Commit den Aufrufer.
 */
internal class AuditedRejection(
    val code: ErrorCode, val event: AuditEventDraft, val failure: BlfException = BlfException(code),
) : RuntimeException(code.name)

/**
 * Was ein Ereignis der Abweisung nennt: Aktion des Commands, Objektbezug und die bis dahin in [evaluated] aufgenommenen
 * Stände (SPEC-123, „Ausgewertete Regeln“ c)), ohne Attributwerte.
 */
internal class ObjectRejectionTarget(
    private val tenantId: TenantId,
    private val actor: Actor,
    private val correlationId: String,
    private val clock: Clock,
    private val effectIds: () -> UUID,
    private val action: String,
    private val typeId: String,
    private val objectId: UUID?,
    val evaluated: EvaluatedStands = EvaluatedStands(),
    private val auditDraft: ((AuditEventDraft) -> AuditEventDraft)? = null,
) {
    /** Handelnder ist der Principal von [caller], die Korrelation die seines Aufrufs. */
    constructor(
        caller: Caller, clock: Clock, effectIds: () -> UUID, action: String, typeId: String, objectId: UUID?,
        auditDraft: ((AuditEventDraft) -> AuditEventDraft)? = null, evaluated: EvaluatedStands = EvaluatedStands(),
    ) : this(
        caller.tenantId, Actor(caller.principal.issuer, caller.principal.principalId), caller.call.correlationId,
        clock, effectIds, action, typeId, objectId, evaluated, auditDraft,
    )

    fun of(
        code: ErrorCode, managedRelationType: String? = null, rightsChange: AuditRightsChange? = null,
        failure: BlfException = BlfException(code),
    ): RuntimeException {
        val event = AuditEventDraft(
            tenantId = tenantId,
            auditId = effectIds(),
            actor = actor,
            action = action,
            objectRef = ObjectRef("OBJECT", managedRelationType ?: typeId,
                objectId?.takeIf { managedRelationType == null || managedRelationType == typeId }
                    ?.toString().orEmpty(),
                null),
            occurredAt = clock.now(),
            correlationId = correlationId,
            outcome = "REJECTED",
            reasonCode = code.name,
            rightsChange = rightsChange,
            evaluations = evaluated.entries(),
        )
        return AuditedRejection(code, auditDraft?.invoke(event) ?: event, failure)
    }
}
