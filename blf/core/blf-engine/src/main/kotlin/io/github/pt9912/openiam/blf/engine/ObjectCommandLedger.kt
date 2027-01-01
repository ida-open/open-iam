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
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/**
 * Führt den Kennungsvergleich und danach die erneute Berechtigung vor jeder Wiederholung aus (SPEC-443 Nr. 4). Die
 * Leserechte und `attribute.write` folgen aus Befehl und Hauptfrage der Aufzeichnung, nicht aus den dort geführten
 * Fragen dieser Art: Eine Aufzeichnung ohne sie erlaubt nichts.
 */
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
        val now = PresentResources(tx, caller, content, protected)
        val main = replay.questions.firstOrNull { it.action !in READS } ?: throw BlfException(ErrorCode.ACCESS_DENIED)
        if (main.resource.kind != ResourceKind.NEW) {
            authorization.requireReads(tx, caller, reads(replay.questions, main, content).map(now::of))
        }
        authorizeOthers(tx, caller, others(replay.questions, main, content).map { (question, added) ->
            now.of(question) to added
        })
        throw Replayed(replay.result)
    }

    /** Die Leserechte in der Folge nach SPEC-383 Nr. 4 a); ohne eine nötige Angabe `ACCESS_DENIED`. */
    private fun reads(recorded: List<Question>, main: Question, content: ObjectCommandContent): List<Question> {
        val source = main.resource.copy(attributeId = null, relationTypeId = null, targetId = null)
        val deletions = recorded.filter { it.action == RELATION_DELETE }
        if (deletions.size != content.removedRelations.size) throw BlfException(ErrorCode.ACCESS_DENIED)
        val targets = content.removedRelations.zip(deletions).sortedBy { (id, _) -> id.toString() }
            .map { (_, deletion) ->
                recorded.firstOrNull { it.isReadOf(deletion.resource.targetId) }
                    ?: throw BlfException(ErrorCode.ACCESS_DENIED)
            }
        return readQuestions(source, content.properties.keys) + targets
    }

    /** Die übrigen Fragen in ihrer Folge; die zweite Angabe kennzeichnet das Ziel einer angelegten Relation. */
    private fun others(
        recorded: List<Question>, main: Question, content: ObjectCommandContent,
    ): List<Pair<Question, Boolean>> = recorded.flatMapIndexed { index, question ->
        val next = recorded.getOrNull(index + 1)
        when {
            question === main && main.action in ATTRIBUTE_COMMANDS -> (listOf(main) +
                attributeQuestions(ATTRIBUTE_WRITE, main.resource, content.properties.keys)).map { it to false }
            question.action == ATTRIBUTE_READ || question.action == ATTRIBUTE_WRITE -> emptyList()
            question.action != ObjectComponent.OBJECT_READ -> listOf(question to false)
            next?.action == RELATION_CREATE && question.isReadOf(next.resource.targetId) -> listOf(question to true)
            else -> emptyList()
        }
    }

    private fun authorizeOthers(tx: Transaction, caller: Caller, questions: List<Pair<Question, Boolean>>) {
        for ((question, added) in questions) {
            try {
                authorization.requireAllowed(tx, caller, question)
            } catch (denied: BlfException) {
                if (added && denied.code == ErrorCode.ACCESS_DENIED) throw BlfException(ErrorCode.RELATION_INVALID)
                throw denied
            }
        }
    }

    private fun Question.isReadOf(objectId: UUID?) =
        action == ObjectComponent.OBJECT_READ && objectId != null && resource.objectId == objectId

    /** Ressourcen im Stand der Wiederholung: Vorschlag aus dem Aufruf, ein fehlendes Objekt auf Typebene (SPEC-126). */
    private inner class PresentResources(
        private val tx: Transaction, private val caller: Caller, private val content: ObjectCommandContent,
        private val protected: Set<String>,
    ) {
        private val present = mutableMapOf<Pair<String, UUID>, Boolean>()

        fun of(question: Question): Question = question.copy(resource = of(question.resource))

        private fun of(resource: Resource): Resource = when (resource.kind) {
            ResourceKind.NEW -> resource.copy(
                proposed = content.properties.filterValues { it != null }
                    .mapValues { checkNotNull(it.value) } - protected,
                proposedProtected = protected.intersect(content.properties.keys),
                proposedRelations = content.proposedRelations.takeIf { it.isNotEmpty() },
            )
            ResourceKind.OBJECT -> {
                val typeId = checkNotNull(resource.typeId)
                val id = checkNotNull(resource.objectId)
                val exists = present.getOrPut(typeId to id) {
                    objects.find(tx, caller.tenantId, typeId, id, false) != null
                }
                if (exists) resource else resource.copy(kind = ResourceKind.ALL_OF_TYPE, objectId = null)
            }
            else -> resource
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

    private companion object {
        val READS = setOf(ObjectComponent.OBJECT_READ, ATTRIBUTE_READ)
        const val RELATION_CREATE = "relation.create"
        const val RELATION_DELETE = "relation.delete"

        /** Befehle, die Attribute setzen und deren `attribute.write` fragen. */
        val ATTRIBUTE_COMMANDS = setOf(ObjectComponent.OBJECT_CREATE, ObjectComponent.OBJECT_UPDATE)
    }
}
