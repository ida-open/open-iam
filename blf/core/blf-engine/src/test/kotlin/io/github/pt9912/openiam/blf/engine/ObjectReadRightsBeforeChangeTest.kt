package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPage
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Leserechte vor dem Ändern am Objektport: [answer] beantwortet jede Frage, [asked] hält jeden Aufruf des
 * Autorisierungsschritts mit seinen Fragen fest. `item` führt die Attribute `a`, `b`, `c` und das berechnete `sum`;
 * `link` führt von `item` zu `target`, `ghost` deklariert kein Typ. An [source] hängen [first] und [second].
 */
internal class ObjectReadRightsBeforeChangeTest : RelationCommandsFixture() {
    private val asked = mutableListOf<List<Question>>()
    private var answer: (Question) -> PolicyDecision = { ALLOW }
    private val calls = mutableListOf<String>()

    /** Gesperrte Objekte, und je Aufruf des Autorisierungsschritts die davor gesperrten. */
    private val lockedRows = mutableSetOf<UUID>()
    private val lockedBefore = mutableListOf<Set<UUID>>()

    private val authorization = object : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
            calls += "Mandant $lock"
            return Caller(TenantId(checkNotNull(context.tenantId)),
                Principal(context.issuer, context.principalId, context.principalType),
                Call(Instant.EPOCH, context.permissions, context.correlationId))
        }

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
            if (questions.isNotEmpty()) {
                asked += questions
                lockedBefore += lockedRows.toSet()
            }
            return questions.map(answer).onEach {
                if (it.outcome == Outcome.DENY) throw BlfException(ErrorCode.ACCESS_DENIED)
                if (it.outcome == Outcome.FAILED) throw BlfException(checkNotNull(it.code))
            }
        }
    }
    private val lockedCounters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?):
            Long {
            calls += "$counter $mode"
            return 0
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

    /** `c` ist eindeutig: Der Wert `vergeben` gehört einem anderen Objekt. */
    private val observed = object : ObjectStore by objects {
        override fun find(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
        ): ObjectInstance? = objects.find(tx, tenantId, typeId, objectId, forUpdate).also {
            if (forUpdate) lockedRows += objectId
            calls += if (forUpdate) "Objektzeile" else "Objekt"
        }

        override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) = Unit

        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
            listOf(checkNotNull(state.objects[Triple(tenantId, typeId, objectId)]))

        override fun delete(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
        ) = state.objects.remove(Triple(tenantId, typeId, objectId)) != null

        override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) =
            state.objects.values.filter { it.typeId == typeId && after == null }
                .map { ObjectEntry(it.id, it.version) }.also { calls += "Objekt" }

        override fun update(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
            equalityForms: Map<String, List<EqualityForm>>,
            writtenProperties: Map<String, ObjectValue?>, causes: StandCauses,
        ): Boolean {
            if (instance.properties["c"] == TAKEN) {
                throw StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, instance.typeId, "c")
            }
            return objects.update(tx, tenantId, instance, expectedVersion, equalityForms, writtenProperties, causes)
        }
    }
    private val relationType = RegisteredRelation(ITEM, RelationDefinition(LINK, TARGET, 0, null))
    private val types = StubCatalog(listOf(
        SchemaSnapshot(ITEM, "", listOf("a", "b", "c").map { PropertyDefinition(it, DataType.TEXT) } +
            PropertyDefinition("sum", DataType.TEXT, calculated = true), listOf(relationType.definition)),
        SchemaSnapshot(TARGET, "", emptyList(), emptyList()),
    ))
    private val declared = object : CatalogView by types {
        override fun relation(relationTypeId: String) = relationType.takeIf { relationTypeId == LINK }

        override fun deletionDeclarations(typeId: String) = DeletionDeclarations(false,
            listOf(relationType.copy(removedWithTarget = true)).filter { it.definition.targetTypeId == typeId })
    }
    private val ledger = object : CommandLedger by InMemoryLedger(state) {
        override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = Unit
    }
    private var managed: String? = null
    private val port = ObjectComponent(
        unitOfWork, observed, OutboxEventWriter(InMemoryOutbox(state)), authorization, InMemoryAudit(state), declared,
        emptyList(), { Instant.EPOCH }, ledger = ledger, counters = lockedCounters,
        isManagedType = { it == managed }, guards = listOf(guard), relations = relationStore,
        relationAccess = { _, _ -> RelationPortAccess() }, tenants = state.activeTenants(),
        standCauses = InMemoryStandCauses(state), versionProvenance = memory,
        readUnitOfWork = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                calls += "Lesestand"
                return unitOfWork.execute(scope, work)
            }
        },
    )
    private val context = SecurityContext("p", "USER", "iss", tenant.value, null, emptySet(), Instant.EPOCH,
        UUID(0, 1).toString())

    private val source = item(UUID(1, 1))
    private val firstTarget = seed(TARGET, UUID(2, 1)).id
    private val secondTarget = seed(TARGET, UUID(2, 2)).id

    /** In der Bytefolge der Textform steht [first] vor [second], im vorzeichenbehafteten Vergleich danach. */
    private val first = relation(LINK, source, firstTarget, UUID(1, 9)).relationId
    private val second = relation(LINK, source, secondTarget, UUID(Long.MIN_VALUE, 9)).relationId

    private fun item(id: UUID) =
        state.seed(ObjectInstance(tenant, id, ITEM, "", 1, mapOf("a" to text("alt"), "b" to text("alt")))).id

    private fun update(
        id: UUID = source, version: Long = 1, values: Map<String, ObjectValue?> = mapOf("a" to text("neu")),
        command: String = "u", add: List<UUID> = emptyList(), remove: List<RelationToRemove> = emptyList(),
    ) = port.update(context, ObjectUpdate(command, ITEM, id, version, values,
        addRelations = add.map { RelationAddition(LINK, it) }, removeRelations = remove))

    private fun delete(id: UUID = source, version: Long = 1) =
        port.delete(context, ObjectDeletion("d", ITEM, id, version))

    private fun connect(from: UUID = source, to: UUID = firstTarget) =
        port.createRelation(context, RelationCreation("c", LINK, from, to))

    private fun disconnect(id: UUID = first, version: Long = 1, type: String = LINK) =
        port.deleteRelation(context, RelationDeletion("r", type, id, version))

    private fun questions() = asked.flatten().map { it.short() }

    private fun Question.short() = listOfNotNull(action, resource.typeId,
        resource.objectId?.let { ids[it] } ?: resource.kind.takeIf { it != ResourceKind.OBJECT }, resource.attributeId)
        .joinToString(" ")

    private val ids = mapOf(source to "O", firstTarget to "Z1", secondTarget to "Z2")

    private fun refuse(action: String, outcome: Outcome, of: (Question) -> Boolean = { true }) {
        answer = { if (it.action == action && of(it)) PolicyDecision(outcome) else ALLOW }
    }

    /** Bestand, Ereignisse, Aufträge und Aufzeichnungen, ohne das Audit einer Abweisung. */
    private fun stored() = state.snapshot().let {
        listOf(it.objects, it.history, it.outbox, it.jobs, it.commands, it.participated, relationRows.toMap())
    }

    /** [call] endet mit [code] ohne Wirkung; der Rückgabewert ist die Meldung der Ausnahme. */
    private fun rejected(code: ErrorCode, what: String = "", call: () -> Any): String? {
        asked.clear()
        guarded.clear()
        val before = stored()
        val failure = assertThrows<BlfException>(what) { call() }
        assertEquals(code, failure.code, what)
        assertEquals(before, stored(), what)
        return failure.message
    }

    private val removals = listOf(RelationToRemove(LINK, second, 1), RelationToRemove(LINK, first, 1))
    private val changed = linkedMapOf("c" to text("neu"), "a" to null, "b" to text("neu"))
    private val reads = listOf("object.read item O", "attribute.read item O a", "attribute.read item O b",
        "attribute.read item O c", "object.read target Z1", "object.read target Z2")

    /**
     * L11, L12 und L18: Die Folge hängt nicht an der Reihenfolge der Eingabe. Jede Frage steht für sich; an der ersten
     * Antwort ohne `ALLOW` endet sie. `HIDE` und `DENY` sind `ACCESS_DENIED`, `FAILED` behält seinen Code. Berechnete
     * Attribute, die aus den genannten folgen, fragt der Port nicht (L17).
     *
     * @spec SPEC-383 Nr. 4 a) Folge, erste Antwort ohne ALLOW, FAILED
     * @spec SPEC-385 Nr. 7 d)
     */
    @Test
    fun `update fragt Objekt, Attribute und entfernte Ziele einzeln in fester Folge`() {
        for (place in reads.indices) for (outcome in listOf(Outcome.HIDE, Outcome.DENY)) {
            answer = { if (it.short() == reads[place]) PolicyDecision(outcome) else ALLOW }
            rejected(ErrorCode.ACCESS_DENIED, "$place $outcome") { update(values = changed, remove = removals) }
            assertEquals(reads.take(place + 1).map { listOf(it) }, asked.map { call -> call.map { it.short() } })
        }
        val failures = listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)
        for (place in reads.indices) for (code in failures) {
            answer = { if (it.short() == reads[place]) PolicyDecision(Outcome.FAILED, code) else ALLOW }
            rejected(code, "$place $code") { update(values = changed, remove = removals) }
            assertEquals(reads.take(place + 1), questions())
        }
        answer = { ALLOW }
        asked.clear()
        assertEquals(2L, update(values = changed, remove = removals).version)
        assertEquals(reads + listOf("object.update item O", "attribute.write item O a", "attribute.write item O b",
            "attribute.write item O c", "relation.delete item O", "relation.delete item O"), questions())
        assertTrue(asked.flatten().none { it.resource.explicit })
    }

    /**
     * L1, L2, L3 und L18: Ohne Leserecht am Objekt bzw. an der Quelle ist jede Antwort gleich, was auch immer der Befehl
     * sonst verletzt; die einzige Frage ist `object.read`, an einer nicht vorhandenen Kennung am ganzen Typ.
     *
     * @spec SPEC-383 Nr. 4 a) und b)
     * @spec SPEC-440 Nr. 5 e) und f)
     */
    @Test
    fun `ohne Leserecht am Objekt antwortet jeder Befehl gleich und fragt nur object_read`() {
        val missing = UUID(9, 9)
        val calls = mapOf<String, Pair<Boolean, () -> Any>>(
            "update" to (true to { update() }), "update veraltet" to (true to { update(version = 7) }),
            "update eindeutig" to (true to { update(values = mapOf("c" to TAKEN)) }),
            "update fehlt" to (false to { update(id = missing) }),
            "delete" to (true to { delete() }), "delete veraltet" to (true to { delete(version = 7) }),
            "delete fehlt" to (false to { delete(id = missing) }),
            "createRelation" to (true to { connect(to = secondTarget) }),
            "createRelation Ziel fehlt" to (true to { connect(to = missing) }),
            "createRelation Quelle fehlt" to (false to { connect(from = missing) }),
            "deleteRelation" to (true to { disconnect() }),
            "deleteRelation veraltet" to (true to { disconnect(version = 7) }),
            "deleteRelation fehlt" to (false to { disconnect(missing) }),
        )
        for (outcome in listOf(Outcome.HIDE, Outcome.DENY)) for (type in listOf(null, ITEM)) {
            managed = type
            refuse("object.read", outcome)
            val messages = calls.map { (name, call) ->
                val (present, action) = call
                rejected(ErrorCode.ACCESS_DENIED, name, action).also {
                    val expected = if (present) "object.read item O" else "object.read item ALL_OF_TYPE"
                    assertEquals(listOf(expected), questions(), "$name $outcome $type")
                }
            }
            assertEquals(1, messages.toSet().size, "$messages")
        }
        managed = null
        answer = { ALLOW }
        relation(LINK, source, firstTarget, UUID(1, 10))
        rejected(ErrorCode.OBJECT_VERSION_CONFLICT) { update(version = 7) }
        rejected(ErrorCode.OBJECT_NOT_FOUND) { update(id = missing) }
        rejected(ErrorCode.OBJECT_VERSION_CONFLICT) { delete(version = 7) }
        rejected(ErrorCode.OBJECT_NOT_FOUND) { delete(id = missing) }
        rejected(ErrorCode.OBJECT_NOT_FOUND) { disconnect(missing) }
        rejected(ErrorCode.OBJECT_VERSION_CONFLICT) { disconnect(version = 7) }
        assertEquals(1L, connect(to = secondTarget).version)
    }

    /**
     * Eine Kennung ohne Objekt fragt in `listRelations` den ganzen Typ ihres Endes; mit dem
     * Recht daran ist die Seite leer.
     *
     * @spec SPEC-383 Nr. 4 b)
     */
    @Test
    fun `eine Liste nach einem nicht vorhandenen Ende fragt den ganzen Typ`() {
        val missing = UUID(9, 9)
        val calls = mapOf<String, () -> Any>(
            ITEM to { port.listRelations(context, RelationQuery(LINK, sourceId = missing)) },
            TARGET to { port.listRelations(context, RelationQuery(LINK, targetId = missing)) },
        )
        for ((type, call) in calls) {
            for (outcome in listOf(Outcome.HIDE, Outcome.DENY)) {
                refuse("object.read", outcome)
                rejected(ErrorCode.ACCESS_DENIED, type, call)
                assertEquals(listOf("object.read $type ALL_OF_TYPE"), questions())
            }
            answer = { ALLOW }
            assertEquals(RelationPage(emptyList()), call())
        }
    }

    /**
     * L7: Mit Leserecht am Objekt, nicht aber am Ziel, antworten eine bestehende und eine unbekannte Relation gleich;
     * die unbekannte fragt beide Typen und nie `relation.delete`. Das Entfernen steht vor der Anlage zu einem nicht
     * vorhandenen Ziel.
     *
     * @spec SPEC-383 Nr. 3 und Nr. 4 b) (1)
     * @spec SPEC-440 Nr. 4 e)
     */
    @Test
    fun `eine unbekannte und eine bestehende Relation zu einem verborgenen Ziel antworten gleich`() {
        val unknown = UUID(9, 9)
        fun removing(id: UUID, add: List<UUID> = emptyList()) =
            { update(values = emptyMap(), add = add, remove = listOf(RelationToRemove(LINK, id, 1))) }
        for (outcome in listOf(Outcome.HIDE, Outcome.DENY)) {
            refuse("object.read", outcome) { it.resource.typeId == TARGET }
            val answers = listOf(
                { port.getRelation(context, LINK, first) }, { port.getRelation(context, LINK, unknown) },
                { disconnect() }, { disconnect(unknown) }, removing(first), removing(unknown),
                removing(first, listOf(unknown))).map { rejected(ErrorCode.ACCESS_DENIED, "$outcome", it) }
            assertEquals(1, answers.toSet().size, "$answers")
        }
        answer = { ALLOW }
        for (call in listOf({ disconnect(unknown) }, { port.getRelation(context, LINK, unknown) }, removing(unknown))) {
            rejected(ErrorCode.OBJECT_NOT_FOUND, call = call)
            assertTrue(questions().containsAll(listOf("object.read target ALL_OF_TYPE")), "${questions()}")
            assertTrue(asked.flatten().none { it.action == "relation.delete" }, "${questions()}")
        }
    }

    /**
     * L20: Entsteht die Relation zwischen der ersten Lesung und der Lesung nach der Sperre, läuft der Befehl ein
     * zweites Mal und sperrt Quelle und Ziel vor der ersten Frage. Ohne Leserecht am Objekt oder am Ziel antwortet er
     * wie bei einer Relation, die dauerhaft fehlt, ohne Wirkung.
     *
     * @spec SPEC-383 Nr. 4 b)
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `eine waehrend des Aufrufs entstandene Relation antwortet ohne Leserecht wie eine fehlende`() {
        val unknown = UUID(9, 9)
        val commands = listOf<(UUID) -> Any>({ disconnect(it) },
            { update(values = emptyMap(), remove = listOf(RelationToRemove(LINK, it, 1))) })
        for (command in commands) for (types in listOf(setOf(ITEM, TARGET), setOf(TARGET))) {
            refuse("object.read", Outcome.HIDE) { it.resource.typeId in types }
            val missing = rejected(ErrorCode.ACCESS_DENIED, "$types") { command(unknown) }
            val attempts = attempts(UNSEEN) {
                assertEquals(missing, rejected(ErrorCode.ACCESS_DENIED, "$types") { command(first) })
            }
            assertEquals(2, attempts, "$types")
            assertEquals(setOf(source, firstTarget), lockedBefore.first(), "$types")
        }
    }

    /** Die Zahl der Versuche von [call], je Versuch eine Auflösung des Aufrufers; dessen erste Lesungen von Relationen [views] sehen. */
    private fun attempts(vararg views: (RelationInstance) -> RelationInstance?, call: () -> Unit): Int {
        listOf(calls, lockedRows, lockedBefore).forEach { it.clear() }
        sights.clear()
        sights += views
        call()
        assertTrue(sights.isEmpty(), "jede gestellte Lesung findet statt")
        return calls.count { it == "Mandant SHARED" }
    }

    /**
     * L20: Ist die Relation bei der Lesung nach der Sperre eine andere als bei der ersten, läuft der Befehl ein zweites
     * Mal und wirkt dann. Ist sie dort nicht mehr vorhanden, zählt diese Lesung: Der Befehl fragt beide Typen und endet
     * im selben Versuch mit `OBJECT_NOT_FOUND`.
     *
     * @spec SPEC-383 Nr. 4 b)
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `nach der Sperre zaehlt die zweite Lesung einer entfernten Relation`() {
        val types = listOf("object.read item ALL_OF_TYPE", "object.read target ALL_OF_TYPE")
        val commands = listOf<(UUID) -> Any>({ disconnect(it) },
            { update(values = emptyMap(), remove = listOf(RelationToRemove(LINK, it, 1))) })
        for ((command, id) in commands.zip(listOf(first, second))) {
            assertEquals(1, attempts(SEEN, UNSEEN) { rejected(ErrorCode.OBJECT_NOT_FOUND) { command(id) } })
            assertTrue(questions().containsAll(types), "${questions()}")
            assertTrue(asked.flatten().none { it.action == "relation.delete" }, "${questions()}")
            val other: (RelationInstance) -> RelationInstance? = { it.copy(targetId = UUID(2, 3)) }
            assertEquals(2, attempts(other) { command(id) })
            assertTrue(id !in relationRows)
        }
    }

    /**
     * L20: Entsteht beim Löschen eine ausgehende oder eine mit dem Ziel entfernte eingehende Relation nach der ersten
     * Lesung, läuft das Löschen ein zweites Mal und sperrt auch ihr anderes Ende vor der ersten Frage.
     *
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `eine waehrend des Loeschens entstandene Relation wiederholt den Befehl mit ihrem anderen Ende`() {
        val incoming = { port.delete(context, ObjectDeletion("t", TARGET, firstTarget, 1)) }
        for ((ends, command) in listOf(setOf(source, firstTarget) to incoming,
            setOf(source, secondTarget) to { delete() })) {
            assertEquals(2, attempts(UNSEEN) { command() }, "$ends")
            assertEquals(ends, lockedBefore.last(), "$ends")
            assertTrue(relationRows.values.none { it.sourceId in ends && it.targetId in ends }, "$ends")
        }
    }

    /**
     * L19: Eine nicht deklarierte Relationsart stellt eine Typfrage mit der genannten Kennung. Mit ihr endet der Befehl
     * mit `SCHEMA_VALIDATION_FAILED` vor der Version, ohne sie mit `ACCESS_DENIED`.
     *
     * @spec SPEC-383 Nr. 4 b) (2) und (3)
     * @spec SPEC-440 Nr. 5 f)
     */
    @Test
    fun `eine nicht deklarierte Relationsart fragt die genannte Kennung und endet vor der Version`() {
        val calls = listOf(
            { port.getRelation(context, GHOST, first) } to emptyList(),
            { disconnect(type = GHOST) } to emptyList(), { disconnect(type = GHOST, version = 7) } to emptyList(),
            { update(values = emptyMap(), remove = listOf(RelationToRemove(GHOST, first, 1))) } to
                listOf("object.read item O"),
            { update(version = 7, values = emptyMap(), remove = listOf(RelationToRemove(GHOST, first, 7))) } to
                listOf("object.read item O"),
        )
        for ((call, before) in calls) {
            refuse("object.read", Outcome.DENY) { it.resource.typeId == GHOST }
            rejected(ErrorCode.ACCESS_DENIED, call = call)
            assertEquals(before + "object.read ghost ALL_OF_TYPE", questions())
            answer = { ALLOW }
            rejected(ErrorCode.SCHEMA_VALIDATION_FAILED, call = call)
            assertEquals(1, questions().count { it == "object.read ghost ALL_OF_TYPE" })
            assertTrue(asked.flatten().none { it.action == "relation.delete" })
        }
    }

    /**
     * L8, P2 und P3: Ohne `attribute.read` für ein genanntes Attribut endet das Setzen und das Entfernen gleich, ob der
     * Wert gleich, anders oder vergeben, die Version veraltet oder ein Ziel nicht vorhanden ist; `attribute.write`
     * folgt nicht.
     *
     * @spec SPEC-383 Nr. 4 d)
     */
    @Test
    fun `ohne Leserecht am Attribut endet das Setzen vor jeder anderen Aussage`() {
        val calls = listOf(
            { update(values = mapOf("c" to text("alt"))) }, { update(values = mapOf("c" to null)) },
            { update(values = mapOf("c" to TAKEN)) }, { update(version = 7, values = mapOf("c" to text("neu"))) },
            { update(values = mapOf("c" to text("neu")), add = listOf(UUID(9, 9))) },
        )
        for (outcome in listOf(Outcome.HIDE, Outcome.DENY)) {
            refuse("attribute.read", outcome) { it.resource.attributeId == "c" }
            val messages = calls.map { call ->
                rejected(ErrorCode.ACCESS_DENIED, call = call).also {
                    assertEquals(listOf("object.read item O", "attribute.read item O c"), questions())
                }
            }
            assertEquals(1, messages.toSet().size)
            assertEquals(emptyList<Any>(), guarded)
        }
        answer = { ALLOW }
        rejected(ErrorCode.UNIQUENESS_VIOLATED) { update(values = mapOf("c" to TAKEN)) }
        refuse("attribute.write", Outcome.DENY)
        rejected(ErrorCode.ACCESS_DENIED) { update() }
    }

    /**
     * L10, L6 und P4: `update` fragt allein die genannten Attribute. `create` fragt kein Leserecht.
     *
     * @spec SPEC-383 Nr. 4 e)
     */
    @Test
    fun `nicht genannte Attribute und eine Anlage brauchen kein Leserecht`() {
        refuse("attribute.read", Outcome.HIDE) { it.resource.attributeId != "b" }
        assertEquals(2L, update(values = mapOf("b" to text("neu"))).version)
        assertEquals(listOf("b"), asked.flatten().mapNotNull { it.resource.attributeId }.distinct())
        asked.clear()
        answer = { if (it.action.endsWith(".read")) PolicyDecision(Outcome.DENY) else ALLOW }
        port.create(context, ObjectCreation("neu", ITEM, mapOf("b" to text("x"), "a" to text("x"))))
        assertEquals(listOf("object.create item NEW", "attribute.write item NEW a", "attribute.write item NEW b"),
            questions())
    }

    /**
     * L13: Ein `MutationGuard`, der ein geführtes Attribut abweist, entscheidet erst nach dem Leserecht.
     *
     * @spec SPEC-383 Nr. 4 d) (2)
     */
    @Test
    fun `der MutationGuard entscheidet erst nach dem Leserecht am Attribut`() {
        verdict = MutationVerdict.Reject(ErrorCode.ATTRIBUTE_SOURCE_MANAGED)
        for (value in listOf("alt", "neu")) {
            refuse("attribute.read", Outcome.HIDE)
            rejected(ErrorCode.ACCESS_DENIED) { update(values = mapOf("a" to text(value))) }
            assertEquals(emptyList<Any>(), guarded)
        }
        answer = { ALLOW }
        rejected(ErrorCode.ATTRIBUTE_SOURCE_MANAGED) { update() }
        assertEquals(1, guarded.size)
    }

    /**
     * L4 und L9: Die Wiederholung vergleicht zuerst den Inhalt und fragt dann jedes Leserecht neu, auch wenn die
     * Aufzeichnung allein die Fragen vor dieser Regel führt.
     *
     * @spec SPEC-383 Nr. 4 c)
     * @spec SPEC-443 Nr. 4
     */
    @Test
    fun `eine Wiederholung fragt die Leserechte neu, auch ohne sie in der Aufzeichnung`() {
        val result = update(values = changed, remove = removals)
        for (former in listOf(false, true)) {
            if (former) state.commands.replaceAll { _, (digest, replay) ->
                digest to replay.copy(questions = replay.questions.filter {
                    !it.action.startsWith("attribute.") && (it.action != "object.read" || it.resource.typeId == TARGET)
                })
            }
            answer = { ALLOW }
            asked.clear()
            assertEquals(result, update(values = changed, remove = removals), "$former")
            assertEquals(reads, questions().take(reads.size), "$former")
            for (place in reads.indices) for (outcome in listOf(Outcome.HIDE, Outcome.DENY)) {
                answer = { if (it.short() == reads[place]) PolicyDecision(outcome) else ALLOW }
                rejected(ErrorCode.ACCESS_DENIED, "$former $place") { update(values = changed, remove = removals) }
            }
            answer = { PolicyDecision(Outcome.DENY) }
            rejected(ErrorCode.COMMAND_ID_CONFLICT) { update(values = mapOf("a" to text("fremd"))) }
            assertEquals(emptyList<Any>(), asked)
        }
    }

    /**
     * L4 für die übrigen Befehle: Auch `delete`, `createRelation` und `deleteRelation` geben ihr gespeichertes Ergebnis
     * nur mit dem Leserecht heraus.
     *
     * @spec SPEC-383 Nr. 4 c)
     */
    @Test
    fun `die Wiederholung jedes Befehls braucht das Leserecht`() {
        val lone = item(UUID(1, 2))
        val gone = item(UUID(1, 3))
        for (command in listOf({ connect(from = lone) }, { disconnect() }, { delete(gone) })) {
            answer = { ALLOW }
            val result = command()
            assertEquals(result, command())
            refuse("object.read", Outcome.HIDE)
            assertThrows<BlfException> { command() }.let { assertEquals(ErrorCode.ACCESS_DENIED, it.code) }
        }
    }

    /**
     * Nach dem Löschen fragt die Wiederholung zu Objekt, Attributen und Ziel auf Typebene. Das Leserecht allein am
     * einzelnen Objekt gibt das gespeicherte Ergebnis nicht heraus.
     *
     * @spec SPEC-443 Nr. 4
     * @spec SPEC-383 Nr. 4 b)
     */
    @Test
    fun `die Wiederholung zu einem geloeschten Objekt fragt auf Typebene`() {
        val change = { update(values = changed, remove = removals) }
        val result = change()
        val gone = item(UUID(1, 3))
        val removed = delete(gone)
        state.objects.keys.removeAll { it.third == source || it.third == firstTarget }
        asked.clear()
        assertEquals(result, change())
        assertEquals(listOf("object.read item ALL_OF_TYPE", "attribute.read item ALL_OF_TYPE a",
            "attribute.read item ALL_OF_TYPE b", "attribute.read item ALL_OF_TYPE c",
            "object.read target ALL_OF_TYPE", "object.read target Z2"), questions().take(reads.size))
        assertEquals(removed, delete(gone))
        for (action in listOf("object.read", "attribute.read")) {
            refuse(action, Outcome.HIDE) { it.resource.typeId == ITEM && it.resource.kind == ResourceKind.ALL_OF_TYPE }
            rejected(ErrorCode.ACCESS_DENIED, action) { change() }
        }
        refuse("object.read", Outcome.HIDE) { it.resource.kind == ResourceKind.ALL_OF_TYPE }
        rejected(ErrorCode.ACCESS_DENIED) { delete(gone) }
        refuse("object.read", Outcome.HIDE) { it.resource.typeId == TARGET && it.resource.objectId == null }
        rejected(ErrorCode.ACCESS_DENIED, "Ziel") { change() }
    }

    /**
     * Z6: Jeder Lesezugriff öffnet die Transaktion des Lesewegs, sperrt den Rechtezähler geteilt, dann den
     * Mandantensatz, und danach keine Objektzeile.
     *
     * @spec SPEC-382 Nr. 10 b)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `ein lesender Aufruf sperrt Rechtezaehler und Mandant und keine Objektzeile`() {
        val lesend = listOf(
            { port.get(context, ITEM, source) }, { port.list(context, ITEM, null, null) },
            { port.getRelation(context, LINK, first) },
            { port.listRelations(context, RelationQuery(LINK, sourceId = source)) },
        )
        for (call in lesend) {
            calls.clear()
            call()
            val opening = listOf("Lesestand", "Rights SHARED", "Mandant SHARED")
            assertEquals(opening, calls.filter { !it.startsWith("Objekt") })
            assertEquals(opening, calls.take(opening.size))
            assertTrue("Objektzeile" !in calls, "$calls")
        }
    }

    private companion object {
        const val ITEM = "item"
        const val TARGET = "target"
        const val GHOST = "ghost"
        val ALLOW = PolicyDecision(Outcome.ALLOW)
        val TAKEN = text("vergeben")

        fun text(value: String) = TypedValue.Text(value)
    }
}
