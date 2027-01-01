package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Reaktionen der Objektports und Prozessbefehle auf Antworten ihrer Speicher: vertragswidrige Seiten und Objekte,
 * Verletzungen je Operation, Zeilen eines anderen Mandanten und Relationen ohne Ende. Die Doubles der Speicher führen
 * den Mandanten nicht; eine Zeile von [STRANGER] steht unter Kennung, Art und Typ des Aufrufs in ihrer Antwort.
 */
internal class StoreAnswersTest : ProcessValidationFixture() {
    private var commands = 0

    private fun commandId() = "befehl-${++commands}"

    private fun foreign(type: String, id: Long): ObjectInstance {
        val row = ObjectInstance(STRANGER, UUID(0, id), type, "", 1, emptyMap())
        state.objects[Triple(tenant, type, row.id)] = row
        return row
    }

    private fun foreignLink(type: String, source: ObjectInstance, target: ObjectInstance, id: Long) =
        RelationInstance(STRANGER, UUID(1, id), type, source.id, target.id, 1).also { rows[it.relationId] = it }

    private fun change(target: ObjectInstance, score: Long = 5, additions: List<RelationAddition> = emptyList(),
        removals: List<RelationToRemove> = emptyList()) = port.update(context, ObjectUpdate(commandId(), target.typeId,
        target.id, target.version, mapOf("score" to TypedValue.Integer(score)), addRelations = additions,
        removeRelations = removals))

    private fun remove(target: ObjectInstance) =
        port.delete(context, ObjectDeletion(commandId(), target.typeId, target.id, target.version))

    private fun list(source: ObjectInstance, limit: Int? = null, cursor: String? = null) =
        port.listRelations(context, RelationQuery("reviewers", sourceId = source.id, cursor = cursor, limit = limit))

    /** Drei Prüferinnen des Artikels; die Regel weist allein bei genau [denied] Prüferinnen ab. */
    private fun reviewed(denied: Int = 3): ObjectInstance {
        val article = seed("article", 1)
        for (id in 1L..3L) link("reviewers", article, seed("unit", 10 + id, "blank" to no()), id)
        activate("check", "1", call("eq", call("size", attr("blank", "reviewers")), integer(denied)))
        return article
    }

    private val brokenPages = mapOf<String, (List<RelationInstance>) -> List<RelationInstance>>(
        "falsche Ordnung" to { it.reversed() },
        "Kennung zweimal" to { it.take(1) + it },
        "andere Art" to { page -> page.map { it.copy(relationTypeId = "head") } },
        "anderes Ende" to { page -> page.map { it.copy(sourceId = UUID(7, 7), targetId = UUID(7, 7)) } },
    )

    /**
     * A1: Je vertragswidriger Seite endet der Befehl über den Pfad einer Validierung, die Liste und das Löschen, das
     * eingehende Relationen liest; eine Seite über `limit` belegt die Liste mit `limit` 2.
     *
     * @spec SPEC-441 Nr. 1 a) Seite über limit, außer der Ordnung, mit doppelter Kennung, anderer Art oder Quelle
     */
    @Test
    fun `eine vertragswidrige Seite ist PERSISTENCE_UNAVAILABLE ohne Wirkung`() {
        val article = reviewed()
        val unit = state.objects.values.first { it.typeId == "unit" }
        for (other in 2L..3L) link("reviewers", seed("article", other), unit, 10 + other)
        for ((name, reshaped) in brokenPages) {
            delivered = reshaped
            for (attempt in listOf<() -> Any>(
                { change(article) }, { list(article) }, { remove(article) }, { remove(unit) },
            )) {
                assertEquals(listOf(StoreAnswers.BROKEN), storeLog {
                    failed(ErrorCode.PERSISTENCE_UNAVAILABLE) { attempt() }
                }, name)
            }
        }
        delivered = { page -> page + page.last().copy(relationId = UUID(2, 1)) }
        failed(ErrorCode.PERSISTENCE_UNAVAILABLE) { list(article, limit = 2) }
        delivered = { it }
        assertEquals(3, list(article).items.size)
    }

    /**
     * A2: Zur Kennung des Artikels liefert der Speicher ein Objekt anderer Kennung bzw. anderen Typs.
     *
     * @spec SPEC-441 Nr. 1 a) Objekt anderer Kennung oder anderen Typs
     */
    @Test
    fun `ein Objekt anderer Kennung oder anderen Typs ist PERSISTENCE_UNAVAILABLE`() {
        val article = seed("article", 1)
        val key = Triple(tenant, "article", article.id)
        for (answer in listOf(article.copy(id = UUID(0, 99)), article.copy(typeId = "unit"))) {
            state.objects[key] = answer
            for (attempt in listOf<() -> Any>(
                { port.get(context, "article", article.id) }, { change(article) }, { remove(article) },
            )) failed(ErrorCode.PERSISTENCE_UNAVAILABLE) { attempt() }
            broken(update(article, "score" to TypedValue.Integer(5)), ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
        state.objects[key] = article
        assertEquals(article, port.get(context, "article", article.id))
    }

    /** Je Operation der Codes, die sie nach ihrem Vertrag meldet. */
    private val own = mapOf(
        Write.OBJECT_INSERT to setOf(StoreViolationCode.UNIQUENESS_VIOLATED),
        Write.OBJECT_UPDATE to setOf(StoreViolationCode.UNIQUENESS_VIOLATED),
        Write.OBJECT_DELETE to setOf(StoreViolationCode.OBJECT_REFERENCED),
        Write.RELATION_INSERT to setOf(StoreViolationCode.RELATION_INVALID, StoreViolationCode.UNIQUENESS_VIOLATED),
        Write.RELATION_DELETE to emptySet(),
    )

    private fun eachViolation(work: (Write, ErrorCode?) -> Unit) {
        for ((operation, codes) in own) for (code in StoreViolationCode.entries) {
            violations.clear()
            violations[operation] = code
            work(operation, ErrorCode.valueOf(code.name).takeIf { code in codes })
        }
        violations.clear()
    }

    /**
     * S1: Jede schreibende Operation meldet jeden der drei Codes. Den eigenen gibt der Objektport weiter, jeder andere
     * ist eine vertragswidrige Antwort.
     *
     * @spec SPEC-441 Nr. 4 c) Code der meldenden Operation am Objektport
     * @spec SPEC-440 Nr. 3
     */
    @Test
    fun `eine Verletzung gilt am Objektport mit ihrem Code allein an ihrer Operation`() {
        val article = seed("article", 1)
        val (one, two) = listOf(2L, 3L).map { seed("unit", it, "blank" to no()) }
        val linked = link("reviewers", article, one, 1)
        val attempts = mapOf<Write, List<() -> Any>>(
            Write.OBJECT_INSERT to listOf { port.create(context, ObjectCreation(commandId(), "article",
                mapOf("score" to TypedValue.Integer(1)))) },
            Write.OBJECT_UPDATE to listOf { change(article) },
            Write.OBJECT_DELETE to listOf { remove(two) },
            Write.RELATION_INSERT to listOf {
                port.createRelation(context, RelationCreation(commandId(), "reviewers", article.id, two.id))
            },
            Write.RELATION_DELETE to listOf {
                port.deleteRelation(context, RelationDeletion(commandId(), "reviewers", linked.relationId, 1))
            },
        )
        eachViolation { operation, code ->
            for (attempt in attempts.getValue(operation)) {
                failed(code ?: ErrorCode.PERSISTENCE_UNAVAILABLE) { attempt() }
            }
        }
    }

    /**
     * S2: Dieselben Paare an den Befehlen eines Prozesses. Der eigene Code ist eine Abweisung, jeder andere ein
     * Ausfall und keine Abweisung. Ein Prozessbefehl löscht kein Objekt.
     *
     * @spec SPEC-441 Nr. 4 c) Code der meldenden Operation am Prozessbefehl
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `eine Verletzung weist einen Prozessbefehl allein an ihrer Operation ab`() {
        val article = seed("article", 1)
        val (one, two) = listOf(2L, 3L).map { seed("unit", it, "blank" to no()) }
        link("reviewers", article, one, 1)
        val commands = mapOf(
            Write.OBJECT_INSERT to create("score" to TypedValue.Integer(1)),
            Write.OBJECT_UPDATE to update(article, "score" to TypedValue.Integer(5)),
            Write.RELATION_INSERT to relate("reviewers", article, two),
            Write.RELATION_DELETE to unrelate("reviewers", article, one),
        )
        eachViolation { operation, code ->
            val command = commands[operation] ?: return@eachViolation
            if (code == null) broken(command, ErrorCode.PERSISTENCE_UNAVAILABLE) else rejected(command, code)
        }
    }

    /**
     * L1: `update` und `delete` lesen ihr Objekt mit `forUpdate`, mit Relationen an seinem Platz zwischen den Zielen
     * nach `typeId` und Kennung. Die Version ist veraltet: Die Sperren liegen vor ihrer Prüfung.
     *
     * @spec SPEC-440 Nr. 5 d)
     * @spec SPEC-441 Nr. 4 b)
     */
    @Test
    fun `update und delete sperren ihr Objekt in der Ordnung vor der Pruefung der Version`() {
        val (low, middle, high) = listOf(1L, 5L, 9L).map { seed("article", it) }
        val unit = seed("unit", 3)
        link("head", unit, low, 1)
        fun locked(work: () -> Unit): List<Pair<String, UUID>> {
            finds.clear()
            failed(ErrorCode.OBJECT_VERSION_CONFLICT) { work() }
            return finds.filter { it.forUpdate }.map { it.typeId to it.id }.distinct()
        }
        val stale = middle.copy(version = 9)
        assertEquals(listOf("article" to middle.id), locked { change(stale) })
        assertEquals(listOf("article" to middle.id), locked { remove(stale) })

        val units = listOf(2L, 4L).map { seed("unit", it) }
        val targets = units.map { RelationAddition("reviewers", it.id) }
        assertEquals(listOf("article" to middle.id) + units.map { "unit" to it.id },
            locked { change(stale, additions = targets.reversed()) })

        // `unit` steht nach `typeId` hinter jedem Artikel: Ziele von `head` liegen vor dem Objekt.
        val staleUnit = units.last().copy(version = 9)
        link("head", units.last(), high, 2)
        link("reviewers", middle, units.last(), 3)
        assertEquals(listOf("article" to middle.id, "article" to high.id, "unit" to units.last().id),
            locked { remove(staleUnit) })
        val swap = port.let { { it.update(context, ObjectUpdate(commandId(), "unit", staleUnit.id, staleUnit.version,
            mapOf("blank" to no()), removeRelations = listOf(RelationToRemove("head", UUID(1, 2), 1)),
            addRelations = listOf(RelationAddition("head", low.id)))) } }
        assertEquals(listOf("article" to low.id, "article" to high.id, "unit" to units.last().id), locked { swap() })
    }

    /**
     * R1 und R8: Die Zeile zur Kennung gehört einem anderen Mandanten. Jeder Aufruf antwortet wie zu einer unbenutzten
     * Kennung und fragt keinen Rechtevergleich; das Log nennt den Verstoß ohne Kennung, die Antwort nicht.
     *
     * @spec SPEC-300 Nr. 5 Antwort und Logeintrag zu einer fremden Zeile
     * @spec SPEC-300 Nr. 6 wie eine nicht vorhandene Kennung
     */
    @Test
    fun `ein Objekt eines anderen Mandanten antwortet wie eine unbenutzte Kennung`() {
        val unit = seed("unit", 2)
        fun answers(article: ObjectInstance): List<Pair<Any, String?>> {
            val attempts = listOf<Pair<Int, () -> Any>>(
                0 to { port.get(context, "article", article.id) }, 1 to { change(article) }, 1 to { remove(article) },
                1 to { port.createRelation(context, RelationCreation(commandId(), "reviewers", article.id, unit.id)) },
            )
            val ports = attempts.map { (events, attempt) ->
                failed(ErrorCode.OBJECT_NOT_FOUND, events) { attempt() }.let { it.code to it.message }
            }
            val commands = listOf(update(article, "score" to TypedValue.Integer(5)), relate("reviewers", article, unit))
            return ports + commands.map { rejected(it, ErrorCode.OBJECT_NOT_FOUND) }.map { it.reasonCode to it.message }
        }
        val unused = answers(ObjectInstance(tenant, UUID(0, 1), "article", "", 1, emptyMap()))
        val row = foreign("article", 1)
        val log = storeLog { assertEquals(unused, answers(row)) }
        assertEquals(setOf(StoreAnswers.FOREIGN_ROW), log.toSet())
        assertEquals(1, storeLog { failed(ErrorCode.OBJECT_NOT_FOUND) { port.get(context, "article", row.id) } }.size)
        assertTrue(judged.isEmpty())
    }

    /**
     * R2: Fremde Relation bei `getRelation`, beim Entfernen einzeln und eingebettet, und ein fremdes Ziel einer neuen.
     *
     * @spec SPEC-300 Nr. 6 Relation eines anderen Mandanten und fremdes Ziel
     */
    @Test
    fun `eine Relation oder ein Ziel eines anderen Mandanten antwortet wie eine unbenutzte Kennung`() {
        val article = seed("article", 1)
        val unit = seed("unit", 2)
        val relationId = UUID(1, 1)
        fun relationAnswers(): List<ErrorCode> = listOf<() -> Any>(
            { port.getRelation(context, "reviewers", relationId) },
            { port.deleteRelation(context, RelationDeletion(commandId(), "reviewers", relationId, 1)) },
            { change(article, removals = listOf(RelationToRemove("reviewers", relationId, 1))) },
        ).map { attempt -> assertThrows<BlfException> { attempt() }.code }
        val unused = relationAnswers()
        assertEquals(List(3) { ErrorCode.OBJECT_NOT_FOUND }, unused)
        val row = foreignLink("reviewers", article, unit, 1)
        assertEquals(unused, relationAnswers())
        assertEquals(row, rows[relationId])

        for (target in listOf(ObjectInstance(tenant, UUID(0, 3), "unit", "", 1, emptyMap()), foreign("unit", 4))) {
            for (attempt in listOf<() -> Any>(
                { port.createRelation(context, RelationCreation(commandId(), "reviewers", article.id, target.id)) },
                { change(article, additions = listOf(RelationAddition("reviewers", target.id))) },
                { port.create(context, ObjectCreation(commandId(), "article", emptyMap(),
                    relations = listOf(RelationAddition("reviewers", target.id)))) },
            )) failed(ErrorCode.RELATION_INVALID) { attempt() }
            rejected(relate("reviewers", article, target), ErrorCode.RELATION_INVALID)
        }
    }

    /**
     * R2: Eine eigene Relation, deren Quelle fehlt bzw. einem anderen Mandanten gehört, lässt sich nicht entfernen.
     *
     * @spec SPEC-300 Nr. 6 Quelle eines anderen Mandanten
     */
    @Test
    fun `eine Relation ohne eigene Quelle entfernt der Objektport nicht`() {
        val unit = seed("unit", 2)
        val row = link("reviewers", ObjectInstance(tenant, UUID(0, 1), "article", "", 1, emptyMap()), unit, 1)
        for (stored in listOf(false, true)) {
            if (stored) foreign("article", 1)
            failed(ErrorCode.OBJECT_NOT_FOUND, events = 1) {
                port.deleteRelation(context, RelationDeletion(commandId(), "reviewers", row.relationId, 1))
            }
        }
        assertEquals(row, rows[row.relationId])
    }

    /**
     * R3: Zwischen den eigenen Zeilen und am Ende der Seite steht eine fremde. Einträge und `nextCursor` gleichen der
     * Liste ohne sie, auf jeder Seite.
     *
     * @spec SPEC-300 Nr. 5 limit und nextCursor
     * @spec SPEC-441 Nr. 4 a) (2)
     */
    @Test
    fun `eine fremde Relation aendert weder Eintraege noch Folgecursor der Liste`() {
        val article = seed("article", 1)
        val unit = seed("unit", 2)
        fun pages(): List<Any?> = buildList {
            var cursor: String? = null
            do {
                val page = list(article, limit = 2, cursor = cursor)
                add(page)
                cursor = page.nextCursor
            } while (cursor != null)
        }
        for (foreignAt in listOf(setOf(2L), setOf(1L, 2L), setOf(3L), setOf(2L, 3L, 4L, 5L, 9L))) {
            rows.clear()
            (1L..9L).filter { it !in foreignAt }.take(4).forEach { link("reviewers", article, unit, it) }
            val expected = pages()
            foreignAt.forEach { foreignLink("reviewers", article, unit, it) }
            assertEquals(expected, pages(), "$foreignAt")
        }
    }

    /**
     * R4: Vor der eigenen Relation füllen fremde mehr als eine Seite, und eine volle Seite endet mit einer fremden.
     * Die Validierung zählt jede eigene Relation genau einmal, das Löschen entfernt genau die eigenen.
     *
     * @spec SPEC-300 Nr. 5 die Seite liest hinter der fremden weiter
     */
    @Test
    fun `fremde Relationen verdecken keine eigene`() {
        val article = seed("article", 1)
        val unit = seed("unit", 2, "blank" to no())
        (1L..300L).forEach { foreignLink("reviewers", article, unit, it) }
        link("reviewers", article, unit, 301)
        activate("check", "1", call("eq", call("size", attr("blank", "reviewers")), integer(1)))
        rejected("OBJECT_UPDATE", listOf(entry("check", "r0"))) { change(article) }

        rows.clear()
        (1L..130L).forEach { id ->
            if (id == 100L || id == 128L) foreignLink("reviewers", article, unit, id)
            else link("reviewers", article, unit, id)
        }
        activate("check", "2", call("eq", call("size", attr("blank", "reviewers")), integer(128)))
        rejected("OBJECT_UPDATE", listOf(entry("check"), entry("check", "r0", version = "2"))) { change(article) }

        remove(unit)
        assertEquals(setOf(UUID(1, 100), UUID(1, 128)), rows.keys)
    }

    /**
     * R5: `department` erlaubt eine Relation. Drei fremde vor der eigenen, mehr als eine Seite des Pfads, zählen nicht:
     * Der Pfad liest die eigene. Ohne eigene gelingt das Anlegen.
     *
     * @spec SPEC-300 Nr. 5 eine fremde Relation zählt nicht gegen eine Höchstzahl
     */
    @Test
    fun `fremde Relationen zaehlen nicht gegen die Hoechstzahl`() {
        val article = seed("article", 1)
        val unit = seed("unit", 2, "blank" to yes())
        (1L..3L).forEach { foreignLink("department", article, unit, it) }
        val added = port.createRelation(context, RelationCreation(commandId(), "department", article.id, unit.id))
        rows[added.relationId] = checkNotNull(rows.remove(added.relationId)).copy(relationId = UUID(1, 4))
        val second = seed("unit", 3)
        failed(ErrorCode.RELATION_INVALID) {
            port.createRelation(context, RelationCreation(commandId(), "department", article.id, second.id))
        }
        activate("check", "1", attr("blank", "department"))
        rejected("OBJECT_UPDATE", listOf(entry("check", "r0"))) { change(article) }
    }

    /**
     * R6 und R8: Eine von zwei Relationen des Pfads führt zu einem fremden bzw. fehlenden Objekt. Der Befehl versucht
     * es bis zur Höchstzahl und endet ohne Wirkung; das Ergebnis aus der gültigen allein wäre eine Annahme. Ein
     * Prozessschritt erhält den Konflikt zur Wiederholung.
     *
     * @spec SPEC-441 Nr. 1 b) Relation ohne Ende bei einer Validierung
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `eine Relation ohne Ende wird wiederholt und endet mit PERSISTENCE_UNAVAILABLE`() {
        val article = seed("article", 1)
        link("reviewers", article, seed("unit", 2, "blank" to no()), 1)
        val lost = ObjectInstance(tenant, UUID(0, 3), "unit", "", 1, emptyMap())
        link("reviewers", article, lost, 2)
        activate("check", "1", call("eq", call("size", attr("blank", "reviewers")), integer(7)))
        for (stored in listOf(false, true)) {
            if (stored) foreign("unit", 3)
            finds.clear()
            val log = storeLog { failed(ErrorCode.PERSISTENCE_UNAVAILABLE) { change(article) } }
            assertEquals(ATTEMPTS, finds.count { it.id == lost.id })
            assertEquals(if (stored) List(ATTEMPTS) { StoreAnswers.FOREIGN_ROW } else emptyList(), log)
            val before = remains()
            val conflict = assertThrows<TransactionFailed> { run(update(article, "score" to TypedValue.Integer(5))) }
            assertEquals(TransactionFailed.Kind.CONFLICT, conflict.kind)
            assertEquals(before, remains())
        }
    }

    /**
     * R9: Beim ersten Versuch fehlt das Ziel, beim zweiten auch die Relation, wie nach einer Löschung zwischen zwei
     * Lesungen.
     *
     * @spec SPEC-441 Nr. 1 b) Wiederholung nach gleichzeitigem Entfernen
     */
    @Test
    fun `eine mit ihrem Ziel entfernte Relation laesst die Wiederholung gelingen`() {
        val article = seed("article", 1)
        link("reviewers", article, seed("unit", 2, "blank" to no()), 1)
        val gone = link("reviewers", article, ObjectInstance(tenant, UUID(0, 3), "unit", "", 1, emptyMap()), 2)
        activate("check", "1", call("eq", call("size", attr("blank", "reviewers")), integer(2)))
        beforeFind = { if (it.id == gone.targetId) rows.remove(gone.relationId) }
        assertEquals(2, change(article).version)
        assertEquals(1, finds.count { it.id == gone.targetId })
        assertEquals(TypedValue.Integer(5), article.current().properties["score"])
    }

    private companion object {
        val STRANGER = TenantId("fremd")
        const val ATTEMPTS = ObjectComponent.TRANSACTION_MAX_ATTEMPTS
    }
}
