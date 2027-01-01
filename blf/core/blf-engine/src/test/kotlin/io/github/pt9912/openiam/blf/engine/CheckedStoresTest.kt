package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.model.StoreAnswers
import io.github.pt9912.openiam.blf.model.checked
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die geprüften Speicher über Doubles, die ihre Antwort je Lesung festhalten. */
internal class CheckedStoresTest {
    private val own = TenantId("eigen")
    private val stranger = TenantId("fremd")
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(own) }
    private val rows = mutableListOf<RelationInstance>()
    private val fetched = mutableListOf<Pair<UUID?, Int>>()
    private var delivered: (List<RelationInstance>) -> List<RelationInstance> = { it }

    private val store = object : RelationStore by UnusedRelations {
        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ) = page(after, limit) { it.sourceId == sourceId }

        override fun byTarget(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
        ) = page(after, limit) { it.targetId == targetId }

        private fun page(after: UUID?, limit: Int, end: (RelationInstance) -> Boolean): List<RelationInstance> {
            fetched += after to limit
            return delivered(rows.filter(end).sortedBy { it.relationId.toString() }
                .filter { after == null || it.relationId.toString() > after.toString() }.take(limit))
        }
    }

    private fun relation(id: UUID, tenant: TenantId = own) = RelationInstance(tenant, id, NEXT, START, END, 1)

    private val directions = listOf<(UUID?, Int) -> List<RelationInstance>>(
        { after, limit -> store.checked().bySource(tx, own, NEXT, START, after, limit) },
        { after, limit -> store.checked().byTarget(tx, own, NEXT, END, after, limit) },
    )

    private fun broken(work: () -> Any?) =
        assertBare(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { work() })

    /** Die Abweisung trägt allein [code]: kein eigener Text, keine Ursache, keine Unterklasse mit weiteren Feldern. */
    private fun assertBare(code: ErrorCode, failure: BlfException) = assertEquals(
        listOf(BlfException::class.java, code, code.name, null),
        listOf(failure.javaClass, failure.code, failure.message, failure.cause),
    )

    /**
     * R4 in beiden Richtungen: Sechs Zeilen `fremd, fremd, eigen, fremd, eigen, eigen` mit Seiten zu zwei. Jede eigene
     * kommt genau einmal, die zweite Seite ist die letzte, und keine Zeile wird zweimal gelesen: Die Folgelesung
     * beginnt hinter der letzten gelieferten, auch einer fremden, und verlangt allein die fehlenden.
     *
     * @spec SPEC-300 Nr. 5 die Seite liest hinter der fremden Zeile weiter
     * @spec SPEC-441 Nr. 4 a) (2)
     */
    @Test
    fun `eine Seite fuellt sich hinter fremden Zeilen bis limit`() {
        val ids = (1L..6L).map { UUID(0, it) }
        ids.forEachIndexed { index, id -> rows += relation(id, if (index in setOf(0, 1, 3)) stranger else own) }
        for (read in directions) {
            fetched.clear()
            val log = storeLog {
                assertEquals(listOf(ids[2], ids[4]), read(null, 2).map { it.relationId })
                assertEquals(listOf(ids[5]), read(ids[4], 2).map { it.relationId })
            }
            assertEquals(listOf(null to 2, ids[1] to 2, ids[3] to 1, ids[4] to 2), fetched)
            assertEquals(List(2) { StoreAnswers.FOREIGN_ROW }, log)
        }
    }

    /**
     * Die Ordnung ist die vorzeichenlose Folge der Bytes, auch über das oberste Bit beider Hälften.
     *
     * @spec SPEC-441 Nr. 4 e)
     */
    @Test
    fun `die Ordnung der Kennungen ist vorzeichenlos`() {
        val ids = listOf(UUID(1, 1), UUID(1, -1), UUID(2, 0), UUID(-1, 1), UUID(-1, -1))
        ids.forEach { rows += relation(it) }
        for (read in directions) assertEquals(ids, read(null, 10).map { it.relationId })
        delivered = { it.reversed() }
        for (read in directions) broken { read(null, 10) }
    }

    /**
     * A1: Je Verletzung der Seite, vorwärts und rückwärts und hinter einer schon gelesenen Kennung.
     *
     * @spec SPEC-441 Nr. 1 a)
     */
    @Test
    fun `eine Seite ausserhalb ihres Vertrags ist PERSISTENCE_UNAVAILABLE`() {
        listOf(1L, 2L, 3L).forEach { rows += relation(UUID(0, it)) }
        val answers = listOf<(List<RelationInstance>) -> List<RelationInstance>>(
            { page -> page + relation(UUID(0, 9)) }, { it.reversed() }, { listOf(it.first(), it.first()) },
            { listOf(relation(UUID(0, 1))) }, { page -> page.map { it.copy(relationTypeId = "andere") } },
            { page -> page.map { it.copy(sourceId = END, targetId = START) } },
        )
        for (answer in answers) for (read in directions) {
            delivered = answer
            broken { read(UUID(0, 1), 2) }
        }
        delivered = { it }
        for (read in directions) assertEquals(2, read(UUID(0, 1), 2).size)
    }

    /**
     * Seiten der Objekte und Versionen: über `limit`, außer der Ordnung und doppelt; eine Version mit falscher Folge
     * oder an einem anderen Objekt.
     *
     * @spec SPEC-441 Nr. 1 a) und Nr. 4 e) (1) und (2)
     */
    @Test
    fun `Objektseiten und Versionen ausserhalb ihres Vertrags sind PERSISTENCE_UNAVAILABLE`() {
        var entries = emptyList<ObjectEntry>()
        var versions = emptyList<ObjectInstance>()
        val reads = object : ObjectStoreReads by InMemoryObjects(InMemoryState()) {
            override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) = entries

            override fun pageByValue(
                tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, match: ValueMatch,
                values: List<ObjectValue>, after: UUID?, limit: Int,
            ) = entries

            override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) = versions
        }.checked()
        val pages = listOf<() -> List<ObjectEntry>>(
            { reads.page(tx, own, "note", UUID(0, 1), 2) },
            { reads.pageByValue(tx, own, "note", "name", ValueMatch.COLUMN, emptyList(), UUID(0, 1), 2) },
        )
        for (wrong in listOf(listOf(2L, 3L, 4L), listOf(3L, 2L), listOf(2L, 2L), listOf(1L, 2L))) {
            entries = wrong.map { ObjectEntry(UUID(0, it), 1) }
            for (page in pages) broken(page)
        }
        entries = listOf(2L, 3L).map { ObjectEntry(UUID(0, it), 1) }
        for (page in pages) assertEquals(entries, page())

        fun version(number: Long, id: UUID = START) = ObjectInstance(own, id, "note", "", number, emptyMap())
        for (wrong in listOf(listOf(version(2), version(1)), listOf(version(1), version(1)),
            listOf(version(1), version(2, END)))) {
            versions = wrong
            broken { reads.versions(tx, own, "note", START) }
        }
        versions = listOf(version(1), version(3))
        assertEquals(versions, reads.versions(tx, own, "note", START))
    }

    /**
     * Ein Objekt nach Kennung und die Versionen eines Objekts an beiden Eingängen der Hülle: Eine fremde Zeile fehlt
     * mit einer Meldung, allein, mit anderer Kennung und neben eigenen.
     *
     * @spec SPEC-300 Nr. 5 Objekt nach Kennung und Versionen
     */
    @Test
    fun `fremde Objekte und Versionen sind verworfen`() {
        fun row(number: Long, tenant: TenantId = own, id: UUID = START) =
            ObjectInstance(tenant, id, "note", "", number, emptyMap())
        var found: ObjectInstance? = null
        var versions = emptyList<ObjectInstance>()
        val unchecked = object : ObjectStore by InMemoryObjects(InMemoryState()) {
            override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
                found

            override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) = versions
        }
        for (reads in listOf(unchecked.checked(), (unchecked as ObjectStoreReads).checked())) {
            for (strange in listOf(row(1, stranger), row(1, stranger, END))) {
                found = strange
                assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeLog {
                    assertEquals(null, reads.find(tx, own, "note", START, false))
                })
                for (kept in listOf(emptyList(), listOf(row(1), row(3)))) {
                    versions = listOf(strange) + kept + strange.copy(version = 2)
                    assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeLog {
                        assertEquals(kept, reads.versions(tx, own, "note", START))
                    })
                }
            }
            found = row(1)
            assertEquals(found, reads.find(tx, own, "note", START, false))
        }
    }

    /** Ein geprüfter Speicher bleibt derselbe; keine Zeile durchläuft die Prüfung zweimal. */
    @Test
    fun `ein geprüfter Speicher wird nicht erneut umhuellt`() {
        val relations = store.checked()
        assertSame(relations, relations.checked())
        val unchecked: ObjectStore = InMemoryObjects(InMemoryState())
        val objects = unchecked.checked()
        assertSame(objects, objects.checked())
        assertSame(objects, (objects as ObjectStoreReads).checked())
    }

    /**
     * A4: Zwei Regeln lesen je einen von zwei vorbereiteten Pfaden. Der Pfad der einen trägt eine vertragswidrige
     * Seite, eine Relation ohne Ende bzw. ein Ziel über der Grenze der Eingabe. Vor wie nach dem anderen Pfad gelesen
     * bleibt er für die zweite Regel ohne Wirkung, für die erste wirkt sein Fehler.
     *
     * @spec SPEC-461 Nr. 6 ein nicht gelesener Pfad bleibt ohne Wirkung
     * @spec SPEC-441 Nr. 1 a) und b)
     * @spec SPEC-172
     */
    @Test
    fun `der Fehler eines Pfads wirkt erst beim Lesen dieses Pfads`() {
        val state = InMemoryState().apply { tenants += own }
        val start = ObjectInstance(own, START, "note", "", 1, emptyMap())
        state.objects[Triple(own, "note", END)] =
            ObjectInstance(own, END, "note", "", 1, mapOf("name" to TypedValue.Text("Ziel")))
        val stands = RuleStands(StubCatalog(listOf(SchemaSnapshot("note", "",
            listOf(PropertyDefinition("name", DataType.TEXT)),
            listOf(NEXT, FAULTY).map { RelationDefinition(it, "note", 0, 1) },
        ))), ProcessDeclarations(emptyList()))
        state.objects[Triple(own, "note", LARGE)] =
            ObjectInstance(own, LARGE, "note", "", 1, mapOf("name" to TypedValue.Text("x".repeat(1_100_000))))
        val edge = RelationInstance(own, UUID(0, 1), FAULTY, START, END, 1)
        val objects: ObjectStore = InMemoryObjects(state)
        val faults = mapOf<List<RelationInstance>, Any>(
            listOf(edge, edge) to ErrorCode.PERSISTENCE_UNAVAILABLE,
            listOf(edge.copy(targetId = UUID(0, 99))) to TransactionFailed.Kind.CONFLICT,
            listOf(edge.copy(targetId = LARGE)) to ErrorCode.EVALUATION_BUDGET_EXCEEDED,
        )
        for ((faulty, expected) in faults) {
            val links = object : RelationStore by UnusedRelations {
                override fun bySource(
                    tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?,
                    limit: Int,
                ) = if (relationTypeId == NEXT) listOf(edge.copy(relationTypeId = NEXT)) else faulty
            }
            for (paths in listOf(listOf(listOf(NEXT), listOf(FAULTY)), listOf(listOf(FAULTY), listOf(NEXT)))) {
                val image = RelationExpressionReads(tx, stands, objects.checked(), links.checked())
                    .resolve(start, paths)
                assertEquals(TypedValue.Text("Ziel"), Evaluator.evaluate(Expr.Attr("name", listOf(NEXT)), start, image))
                val failure = assertThrows<RuntimeException> {
                    Evaluator.evaluate(Expr.Attr("name", listOf(FAULTY)), start, image)
                }
                if (expected == ErrorCode.EVALUATION_BUDGET_EXCEEDED) assertEquals(
                    listOf(EvaluationBudgetExceeded::class.java, expected, "limit=maxInputBytes", null),
                    listOf(failure.javaClass, (failure as BlfException).code, failure.message, failure.cause),
                )
                else if (expected is ErrorCode) assertBare(expected, failure as BlfException)
                else assertEquals(listOf(expected, null), listOf((failure as TransactionFailed).kind, failure.cause))
            }
        }
    }

    private companion object {
        const val NEXT = "next"
        const val FAULTY = "faulty"
        val START = UUID(3, 1)
        val END = UUID(3, 2)
        val LARGE = UUID(3, 3)
    }
}
