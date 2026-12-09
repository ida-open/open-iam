package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/** Führt den Kennungsvergleich und die erneute Berechtigung vor jeder Wiederholung aus (SPEC-443 Nr. 4). */
internal class ObjectCommandLedger(
    private val ledger: CommandLedger,
    private val objects: ObjectStore,
    private val authorization: AuthorizationStep,
    private val pseudonymKeys: PseudonymKeyProvider?,
) {
    fun replay(
        tx: Transaction,
        key: CommandKey,
        content: ObjectCommandContent,
        protected: Set<String>,
        callerAfterLock: () -> Caller,
    ) {
        val replay = try {
            ledger.lookup(tx, key) {
                callerAfterLock()
                content.replay(protected, pseudonymKeys, it)
            }
        } catch (failure: BlfException) {
            // Entzogene Inhaltsdigests können den Abgleich vor dem Callback beenden.
            if (failure.code == ErrorCode.COMMAND_ID_CONFLICT) callerAfterLock()
            throw failure
        } ?: return
        val caller = callerAfterLock()
        val questions = replay.questions.map { question ->
            val resource = question.resource
            val now = when (resource.kind) {
                ResourceKind.NEW -> resource.copy(
                    proposed = content.properties.filterValues { it != null }
                        .mapValues { checkNotNull(it.value) } - protected,
                    proposedProtected = protected.intersect(content.properties.keys),
                    proposedRelations = content.proposedRelations.takeIf { it.isNotEmpty() },
                )
                ResourceKind.OBJECT -> {
                    val typeId = checkNotNull(resource.typeId)
                    val exists = objects.find(tx, caller.tenantId, typeId, checkNotNull(resource.objectId), false)
                    if (exists == null) resource.copy(kind = ResourceKind.ALL_OF_TYPE, objectId = null) else resource
                }
                else -> resource
            }
            question.copy(resource = now)
        }
        authorize(tx, caller, questions)
        throw Replayed(replay.result)
    }

    private fun authorize(tx: Transaction, caller: Caller, questions: List<Question>) {
        if (questions.none { it.action == ObjectComponent.OBJECT_READ }) {
            authorization.authorize(tx, caller, questions)
            return
        }
        for (question in questions) {
            try {
                authorization.authorize(tx, caller, listOf(question))
            } catch (denied: BlfException) {
                if (question.action == ObjectComponent.OBJECT_READ && denied.code == ErrorCode.ACCESS_DENIED) {
                    throw BlfException(ErrorCode.RELATION_INVALID)
                }
                throw denied
            }
        }
    }

    fun record(
        tx: Transaction, key: CommandKey, digest: CommandDigest, questions: List<Question>,
        result: String, subjects: List<UUID>,
    ) {
        ledger.record(tx, key, digest, CommandReplay(questions, result), subjects)
    }

    fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) =
        ledger.dropDigests(tx, tenantId, objectId)

    /** Die Wiederholung rollt ihre Transaktion zurück und gibt das gespeicherte Ergebnis an den Aufrufer. */
    class Replayed(val result: String) : RuntimeException()
}
