package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import java.util.UUID
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger

/** Logeinträge der geprüften Lesesicht: eine Antwort mit fremden Zeilen und eine vertragswidrige. */
internal const val FOREIGN_ROW = "Die Datenhaltung lieferte Zeilen eines anderen Mandanten; sie sind verworfen"
internal const val BROKEN = "Die Datenhaltung antwortete vertragswidrig"

/**
 * Sicht außerhalb eines Prüffalls über [inner]: Objekte und Beziehungen mit einer Kennung aus [foreign] tragen
 * [OTHER_TENANT]. [found] und [rows] ändern die Antwort von `find` und die erste Seite von `relations`; [asked] hält
 * jedes gelesene Objekt fest.
 */
internal class MixedView(
    private val inner: PolicyReadView,
    private val foreign: Set<UUID> = emptySet(),
    private val found: (ObjectInstance) -> ObjectInstance = { it },
    private val rows: (List<ViewRelation>) -> List<ViewRelation> = { it },
) : PolicyReadView by inner {
    val asked = mutableListOf<UUID>()

    override fun find(typeId: String, objectId: UUID): ObjectInstance? {
        asked += objectId
        return inner.find(typeId, objectId)?.let(::mixed)?.let(found)
    }

    override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> =
        inner.page(typeId, after, limit).map(::mixed)

    override fun relations(
        relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
    ): List<ViewRelation> {
        val page = inner.relations(relationTypeId, nodeId, end, after, limit).map { row ->
            if (row.relation.relationId in foreign) row.copy(relation = row.relation.copy(tenantId = OTHER_TENANT))
            else row
        }
        return if (after == null) rows(page) else page
    }

    private fun mixed(row: ObjectInstance) = if (row.id in foreign) row.copy(tenantId = OTHER_TENANT) else row
}

/** Meldungen der geprüften Lesesicht während [work], in ihrer Folge; sie tragen weder Parameter noch Ausnahme. */
internal fun viewLog(work: () -> Unit): List<String> {
    val logger = Logger.getLogger("io.github.pt9912.openiam.blf.engine.StoreAnswers")
    val messages = mutableListOf<String>()
    val handler = object : Handler() {
        override fun publish(record: LogRecord) {
            check(record.parameters.isNullOrEmpty() && record.thrown == null)
            messages += record.message
        }

        override fun flush() = Unit

        override fun close() = Unit
    }
    val parents = logger.useParentHandlers
    logger.useParentHandlers = false
    logger.addHandler(handler)
    try {
        work()
    } finally {
        logger.removeHandler(handler)
        logger.useParentHandlers = parents
    }
    return messages
}
