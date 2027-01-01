package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandReadContribution
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RuleStands
import java.time.Instant
import io.github.pt9912.openiam.blf.testing.memory.PeerUnitOfWork
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Gemeinsamer Lesestand der Kandidaten O und N in einer Transaktion: Zwischen beiden Auswertungen schreibt eine andere
 * Transaktion am Zielobjekt, an der Kantenmenge oder an einer Urhebermenge fest. O ist die Version 1 der Person mit
 * `label` = `alt`, N die Version 2 mit `label` = `neu`.
 *
 * @spec SPEC-457 Nr. 5 a)
 */
internal class CandidateReadStandTest {
    private val world = EngineWorld(TENANT)
    private val person = UUID(0, 1)
    private val department = UUID(0, 2)
    private val parent = UUID(0, 3)
    private val catalog = PackageCatalog(SNAPSHOTS, DECLARATIONS)
    private val stand = catalog.activate(TENANT, PACKAGE)
    private val stands = RuleStands(catalog, DECLARATIONS)
    private val engine = engine()

    init {
        place(PERSON, person, mapOf("label" to text("neu")))
        place(DEPARTMENT, department, mapOf("name" to text("vertrieb")))
        place(DEPARTMENT, parent, mapOf("name" to text("zentrale")))
        connect(MEMBER, person, department)
        connect(PARENT, department, parent)
    }

    private fun engine(
        objects: ObjectStore = world.objects, relations: RelationStore = world.relations,
        standCauses: StandCauseStore = world.standCauses,
    ) = ProcessStepEvaluation(stands, objects, relations, standCauses)

    private class Read(val result: StepInputs, val causes: StepReadCauses) {
        fun actors(field: String? = null): Set<String> =
            actors((if (field == null) checkNotNull(causes.rule) else causes.fields.getValue(field)).stands)

        /** Handelnde des auslösenden Objekts, der Regel und jedes Felds. */
        fun everyActor(): Set<String> =
            (listOfNotNull(causes.subject, causes.rule?.stands) + causes.fields.values.map { it.stands })
                .flatMap(::actors).toSet()

        private fun actors(read: StandReadContribution): Set<String> =
            (read as StandReadContribution.Causes).causes.actors.map { it.principalId }.toSet()
    }

    private fun ProcessStepEvaluation.candidate(tx: Transaction, step: String, version: Long): Read {
        val label = if (version == 1L) "alt" else "neu"
        val instance = ObjectInstance(TENANT, person, PERSON, "", version, mapOf("label" to text(label)))
        val read = evaluateWithCauses(tx, TENANT, ref(step), CandidateSubject(instance, version, evaluatedAttributes = emptySet()), emptyMap(), "c")
        return Read(checkNotNull(read.observed).inputs.result, read.readCauses)
    }

    private fun ProcessStepEvaluation.stored(tx: Transaction, step: String): Read =
        evaluateWithCauses(tx, TENANT, ref(step), person, emptyMap(), "c").let { Read(it.result, it.readCauses) }

    private fun ref(step: String) = StepRef(stand.packageId, stand.version, stand.digest, "lesen", step)

    /** Regel und Feld lesen denselben Namen; das direkt gelesene `label` bleibt das des Kandidaten. */
    @Test
    fun `ein dazwischen geändertes Zielobjekt hat für beide Kandidaten denselben Wert`() = in_ { tx ->
        val rule = engine.candidate(tx, "abteilung", 1)
        val o = engine.candidate(tx, "felder", 1)
        rename("einkauf")
        val n = engine.candidate(tx, "felder", 2)
        assertEquals(true, rule.result.matched)
        assertEquals(true, engine.candidate(tx, "abteilung", 2).result.matched)
        assertEquals(mapOf("first" to text("alt"), "second" to text("vertrieb")), o.result.values)
        assertEquals(mapOf("first" to text("neu"), "second" to text("vertrieb")), n.result.values)
    }

    @Test
    fun `ein dazwischen gelöschtes Zielobjekt bleibt für den zweiten Kandidaten bestehen`() = in_ { tx ->
        val o = engine.candidate(tx, "felder", 1)
        in_ { other -> check(world.relations.delete(other, TENANT, PARENT, edge(department, parent), 1, causes("x"))) }
        in_ { other -> check(world.relations.delete(other, TENANT, MEMBER, edge(person, department), 1, causes("x"))) }
        in_ { other -> check(world.objects.delete(other, TENANT, DEPARTMENT, department, 1)) }
        assertEquals(o.result.values.getValue("second"), engine.candidate(tx, "felder", 2).result.values["second"])
    }

    @Test
    fun `eine dazwischen entfernte Kante gilt für beide Kandidaten`() = in_ { tx ->
        val o = engine.candidate(tx, "zugeordnet", 1)
        in_ { other -> check(world.relations.delete(other, TENANT, MEMBER, edge(person, department), 1, causes("x"))) }
        assertEquals(true, o.result.matched)
        assertEquals(true, engine.candidate(tx, "zugeordnet", 2).result.matched)
    }

    @Test
    fun `eine dazwischen angelegte Kante gilt für keinen Kandidaten`() {
        in_ { tx -> check(world.relations.delete(tx, TENANT, MEMBER, edge(person, department), 1, causes("x"))) }
        in_ { tx ->
            val o = engine.candidate(tx, "zugeordnet", 1)
            connect(MEMBER, person, department)
            assertEquals(false, o.result.matched)
            assertEquals(false, engine.candidate(tx, "zugeordnet", 2).result.matched)
        }
    }

    /** Die Kantenmenge füllt mehr als eine Seite des Lesers; das zuletzt angelegte Team liegt auf der zweiten. */
    @Test
    fun `eine Kantenmenge über mehrere Seiten bleibt für den zweiten Kandidaten vollständig`() {
        repeat(130) { index -> team(index, "team-$index") }
        in_ { tx ->
            assertEquals(true, engine.candidate(tx, "letztes_team", 1).result.matched)
            assertEquals(false, engine.candidate(tx, "neues_team", 1).result.matched)
            team(130, "team-neu")
            assertEquals(true, engine.candidate(tx, "letztes_team", 2).result.matched)
            assertEquals(false, engine.candidate(tx, "neues_team", 2).result.matched)
        }
    }

    /**
     * Nur die Kennungsposition wechselt mit dem Kandidaten die verwendete Version. Ziel und Kante bleiben gleich.
     *
     * @spec SPEC-402 Nr. 7 d)
     */
    @Test
    fun `eine dazwischen gewachsene Urhebermenge gilt ab der nächsten gelesenen Version`() {
        val grown = listOf(
            StandKey.Position(DEPARTMENT, department, "name"), StandKey.Position(PERSON, person),
            StandKey.Edges(PERSON, person, MEMBER),
        )
        for ((index, stand) in grown.withIndex()) {
            val late = "nachtrag-$index"
            in_ { tx ->
                assertFalse(late in engine.candidate(tx, "abteilung", 1).everyActor())
                val o = engine.candidate(tx, "felder", 1)
                unite(stand, late)
                assertEquals(o.everyActor(), engine.candidate(tx, "felder", 1).everyActor(), late)
                val n = engine.candidate(tx, "felder", 2)
                val changed = stand == StandKey.Position(PERSON, person)
                assertEquals(if (changed) o.everyActor() + late else o.everyActor(), n.everyActor(), late)
                assertEquals(changed, late in engine.candidate(tx, "abteilung", 2).everyActor(), late)
            }
            in_ { tx -> assertTrue(late in engine.candidate(tx, "felder", 1).everyActor()) }
        }
    }

    @Test
    fun `der nächste Schritt und die Wiederholung nach einem Rollback lesen neu`() {
        in_ { tx -> assertEquals(text("vertrieb"), second(engine, tx, 1)) }
        rename("einkauf")
        in_ { tx -> assertEquals(text("einkauf"), second(engine, tx, 1)) }
        assertThrows<IllegalStateException> {
            in_ { tx ->
                assertEquals(text("einkauf"), second(engine, tx, 1))
                error("Rollback")
            }
        }
        rename("lager")
        unite(StandKey.Position(DEPARTMENT, department, "name"), "nachtrag")
        in_ { tx ->
            assertEquals(text("lager"), second(engine, tx, 1))
            assertTrue("nachtrag" in engine.candidate(tx, "felder", 1).actors("second"))
        }
    }

    @Test
    fun `zwei zugleich offene Transaktionen haben je ihren eigenen Lesestand`() = in_ { first ->
        assertEquals(text("vertrieb"), second(engine, first, 1))
        rename("einkauf")
        in_ { other ->
            assertEquals(text("einkauf"), second(engine, other, 1))
            assertEquals(text("vertrieb"), second(engine, first, 2))
            assertEquals(text("einkauf"), second(engine, other, 2))
        }
    }

    /** O wertet einen Schritt aus, dessen Pfad ein Anfang des Pfads von N ist. */
    @Test
    fun `verschiedene Pfade der Kandidaten werden beide gelesen`() = in_ { tx ->
        val o = engine.candidate(tx, "abteilung", 1)
        val n = engine.candidate(tx, "bereich", 2)
        assertEquals(true, o.result.matched)
        assertEquals(setOf("person", "department", "edge"), o.actors())
        assertEquals(mapOf("first" to text("zentrale"), "second" to text("neu")), n.result.values)
        assertEquals(setOf("person", "department", "edge", "parent"), n.actors("first"))
    }

    /**
     * Je Leseart scheitert die erste Lesung. Der zweite Kandidat hat danach Wert und Urheber wie in einer Transaktion
     * ohne Fehler; jeder gelesene Stand trägt dafür einen eigenen Handelnden.
     *
     * @spec SPEC-457 Nr. 5 b) Fehler nach Nr. 2
     */
    @Test
    fun `eine gescheiterte Lesung bleibt ein Fehler und hinterlässt keinen Stand`() {
        unite(StandKey.Position(PERSON, person), "nur-person")
        unite(StandKey.Position(DEPARTMENT, department, "name"), "nur-name")
        unite(StandKey.Edges(PERSON, person, MEMBER), "nur-kante")
        val expected = in_ { tx -> engine.candidate(tx, "abteilung", 2).everyActor() }
        assertTrue(expected.containsAll(setOf("nur-person", "nur-name", "nur-kante")))
        for (failing in listOf("Ziel", "Kanten", "Urheber")) {
            var armed = true
            fun fail(kind: String) {
                if (armed && kind == failing) {
                    armed = false
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE, kind)
                }
            }
            val broken = engine(
                object : ObjectStore by world.objects {
                    override fun find(
                        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
                    ) = fail("Ziel").let { world.objects.find(tx, tenantId, typeId, objectId, forUpdate) }
                },
                object : RelationStore by world.relations {
                    override fun bySource(
                        tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?,
                        limit: Int,
                    ) = fail("Kanten").let {
                        world.relations.bySource(tx, tenantId, relationTypeId, sourceId, after, limit)
                    }
                },
                object : StandCauseStore by world.standCauses {
                    override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?) =
                        fail("Urheber").let { world.standCauses.read(tx, tenantId, stand, usedVersion) }
                },
            )
            in_ { tx ->
                val failure = assertThrows<BlfException>(failing) { broken.candidate(tx, "abteilung", 1) }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
                val n = broken.candidate(tx, "abteilung", 2)
                assertEquals(true, n.result.matched, failing)
                assertEquals(expected, n.everyActor(), failing)
            }
        }
    }

    /**
     * R11: Der Speicher antwortet dem Prozessschritt vertragswidrig, je am Kandidaten und am gespeicherten Objekt. Eine
     * fremde Kante wirkt wie keine; ein fremdes und ein fehlendes Ende beenden den Versuch mit `CONFLICT`; eine doppelte
     * Kante und ein Objekt anderer Kennung sind ein Ausfall. Ein fremdes auslösendes Objekt gilt als fehlend.
     *
     * @spec SPEC-300 Nr. 5
     * @spec SPEC-441 Nr. 1 a) vertragswidrige Antwort im Prozessschritt
     * @spec SPEC-441 Nr. 1 b) Relation ohne Ende im Prozessschritt
     */
    @Test
    fun `ein Prozessschritt verwirft fremde Zeilen und beendet vertragswidrige Antworten`() {
        assertEquals(listOf(true, true), assigned(engine()).map { it.getOrThrow() })
        val foreignEdge = answering(edges = { page -> page.map { it.copy(tenantId = FOREIGN) } })
        assertEquals(listOf(false, false), assigned(foreignEdge).map { it.getOrThrow() })
        for (end in listOf<(ObjectInstance) -> ObjectInstance?>({ it.copy(tenantId = FOREIGN) }, { null })) {
            assertEquals(List(2) { TransactionFailed.Kind.CONFLICT }, assigned(answering(DEPARTMENT, end)).map {
                (it.exceptionOrNull() as? TransactionFailed)?.kind
            })
        }
        val broken = listOf(answering(edges = { it + it }), answering(DEPARTMENT, { it.copy(id = parent) }))
        for (engine in broken) assertEquals(List(2) { ErrorCode.PERSISTENCE_UNAVAILABLE }, assigned(engine).map(::code))
        val foreignSubject = answering(PERSON, { it.copy(tenantId = FOREIGN) })
        assertEquals(ErrorCode.EVALUATION_ERROR, code(assigned(foreignSubject).last()))
    }

    /** Ergebnis von `zugeordnet` am Kandidaten und danach am gespeicherten Objekt, je in eigener Transaktion. */
    private fun assigned(engine: ProcessStepEvaluation): List<Result<Boolean?>> = listOf(
        runCatching { in_ { tx -> engine.candidate(tx, "zugeordnet", 1).result.matched } },
        runCatching { in_ { tx -> engine.stored(tx, "zugeordnet").result.matched } },
    )

    private fun code(result: Result<Boolean?>) = (result.exceptionOrNull() as? BlfException)?.code

    /** Auswertung über Speicher, die ein Objekt von [answered] als [found] und jede Kantenseite als [edges] liefern. */
    private fun answering(
        answered: String = DEPARTMENT, found: (ObjectInstance) -> ObjectInstance? = { it },
        edges: (List<RelationInstance>) -> List<RelationInstance> = { it },
    ) = engine(
        object : ObjectStore by world.objects {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ) = world.objects.find(tx, tenantId, typeId, objectId, forUpdate)
                ?.let { if (typeId == answered) found(it) else it }
        },
        object : RelationStore by world.relations {
            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
            ) = edges(world.relations.bySource(tx, tenantId, relationTypeId, sourceId, after, limit))
        },
    )

    /**
     * Ein Schritt ändert nach den Auswertungen in derselben Transaktion das Zielobjekt bzw. entfernt die Kante; der
     * Läufer berechnet `area` danach in dieser Transaktion.
     */
    @Test
    fun `die Berechnung nach der eigenen Schreibung liest deren Stand`() {
        val writes = mapOf<Any?, (Transaction) -> Unit>(
            text("einkauf") to { tx -> rename(tx, "einkauf") },
            null to { tx ->
                check(world.relations.delete(tx, TENANT, MEMBER, edge(person, department), 1, causes("x")))
            },
        )
        for ((expected, write) in writes) in_ { tx ->
            assertEquals(true, engine.candidate(tx, "zugeordnet", 1).result.matched)
            assertEquals(true, engine.candidate(tx, "zugeordnet", 2).result.matched)
            write(tx)
            assertEquals(JobOutcome.COMPLETED, calculate(tx))
            val calculated = checkNotNull(world.objects.find(tx, TENANT, PERSON, person, forUpdate = false))
            assertEquals(expected, calculated.properties["area"])
        }
    }

    /** @spec SPEC-457 Nr. 1 */
    @Test
    fun `die Auswertung am gespeicherten Objekt liest in einer Transaktion jedes Mal neu`() = in_ { tx ->
        assertEquals(true, engine.candidate(tx, "abteilung", 1).result.matched)
        assertEquals(true, engine.stored(tx, "abteilung").result.matched)
        rename("einkauf")
        unite(StandKey.Edges(PERSON, person, MEMBER), "nachtrag")
        val again = engine.stored(tx, "abteilung")
        assertEquals(false, again.result.matched)
        assertTrue("nachtrag" in again.actors())
        in_ { other -> check(world.relations.delete(other, TENANT, MEMBER, edge(person, department), 1, causes("x"))) }
        assertEquals(false, engine.stored(tx, "zugeordnet").result.matched)
        assertEquals(true, engine.candidate(tx, "zugeordnet", 2).result.matched)
    }

    /**
     * Person und Abteilung füllen `maxInputBytes` genau bzw. überschreiten sie um ein Byte; `note` der Abteilung liest
     * der Schritt nicht.
     *
     * @spec SPEC-457 Nr. 5 b) Auswertungsgrenzen
     * @spec SPEC-174
     */
    @Test
    fun `der zweite Kandidat zählt gemerkte Lesungen voll zum Aufwand`() {
        val rest = MAX_INPUT_BYTES - "alt".length - "vertrieb".length
        fill(rest)
        in_ { tx -> for (version in 1L..2L) assertEquals(true, engine.candidate(tx, "abteilung", version).result.matched) }
        fill(rest + 1)
        in_ { tx ->
            for (version in 1L..2L) {
                val failure = assertThrows<BlfException> { engine.candidate(tx, "abteilung", version) }
                assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure.code)
                assertEquals("limit=maxInputBytes", failure.message)
            }
        }
    }

    private fun second(engine: ProcessStepEvaluation, tx: Transaction, version: Long) =
        engine.candidate(tx, "felder", version).result.values.getValue("second")

    /** Berechnet den Auftrag der Person über den Läufer innerhalb von [tx]. */
    private fun calculate(tx: Transaction): JobOutcome {
        val now = Instant.EPOCH
        val joined = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = work(tx)
        }
        val component = ObjectComponent(
            joined, world.objects, OutboxEventWriter(world.outbox), world.authorization, world.audit, catalog,
            emptyList(), { now }, ledger = world.ledger { now }, counters = world.counters,
            relations = world.relations, standCauses = world.standCauses,
        )
        val runner = RecalculationRunner(
            joined, world.tenants, world.jobs, world.objects, stands, component, { now }, world.counters,
            { _, _ -> RecalculationRights(null, emptyMap()) }, relations = world.relations,
        )
        val job = UUID.randomUUID()
        world.jobs.insert(tx, TENANT, RecalculationJob(
            TENANT, job, person, PERSON, RuleVersion(stand.packageId, stand.version), job, 1, causes("auftrag"),
            RecalculationStatus.PENDING, 0, now, 0, null,
        ))
        return runner.process(checkNotNull(runner.claim(TENANT)).single { it.jobId == job })
    }

    private fun rename(name: String) = in_ { tx -> rename(tx, name) }

    private fun rename(tx: Transaction, name: String) = change(tx, mapOf("name" to text(name)))

    private fun fill(bytes: Int) = in_ { tx -> change(tx, mapOf("note" to text("x".repeat(bytes)))) }

    private fun change(tx: Transaction, values: Map<String, ObjectValue>) {
        val old = checkNotNull(world.objects.find(tx, TENANT, DEPARTMENT, department, forUpdate = true))
        val changed = old.copy(version = old.version + 1, properties = old.properties + values)
        check(world.objects.updateFixture(tx, TENANT, changed, old.version))
    }

    private fun team(index: Int, name: String) {
        val id = UUID(1, index.toLong())
        place(DEPARTMENT, id, mapOf("name" to text(name)))
        connect(TEAMS, person, id)
    }

    private fun place(typeId: String, id: UUID, values: Map<String, ObjectValue>) = in_ { tx ->
        val actor = mapOf(person to "person", department to "department", parent to "parent")[id] ?: "team"
        val written = (values.keys + "${'$'}id").associateWith { causes(actor) }
        world.objects.insert(tx, TENANT, ObjectInstance(TENANT, id, typeId, "", 1, values), emptyMap(), written)
    }

    /** Kennung der Kante zwischen [source] und [target]; Kanten zu Teams sortieren nach deren Nummer. */
    private fun edge(source: UUID, target: UUID) =
        UUID(source.leastSignificantBits + 16, target.mostSignificantBits * 1024 + target.leastSignificantBits)

    private fun connect(relation: String, source: UUID, target: UUID) = in_ { tx ->
        val instance = RelationInstance(TENANT, edge(source, target), relation, source, target, 1)
        world.relations.insert(tx, TENANT, instance, causes("edge"))
    }

    private fun unite(stand: StandKey, actor: String) =
        in_ { tx -> world.standCauses.unite(tx, TENANT, stand, causes(actor)) }

    private fun <T> in_(work: (Transaction) -> T): T =
        PeerUnitOfWork(world.memoryUnitOfWork).execute(TransactionScope.Tenant(TENANT), work)

    private companion object {
        const val PERSON = "person"
        const val DEPARTMENT = "department"
        const val MEMBER = "member_of"
        const val TEAMS = "teams"
        const val PARENT = "part_of"
        const val MAX_INPUT_BYTES = 1_048_576
        val TENANT = TenantId("lesestand")
        val FOREIGN = TenantId("fremd")
        val SNAPSHOTS = listOf(
            SchemaSnapshot(
                PERSON, "",
                listOf(PropertyDefinition("label", DataType.TEXT),
                    PropertyDefinition("area", DataType.TEXT, calculated = true)),
                listOf(RelationDefinition(MEMBER, DEPARTMENT, 0, 1), RelationDefinition(TEAMS, DEPARTMENT, 0, null)),
            ),
            SchemaSnapshot(
                DEPARTMENT, "",
                listOf(PropertyDefinition("name", DataType.TEXT), PropertyDefinition("note", DataType.TEXT)),
                listOf(RelationDefinition(PARENT, DEPARTMENT, 0, 1)),
            ),
        )
        val DECLARATIONS = ProcessDeclarations(listOf(CommandDeclaration("NOTE", listOf(
            FieldDeclaration("first", AttributeType.TEXT, required = true),
            FieldDeclaration("second", AttributeType.TEXT, required = true),
        ), candidate = true)))

        fun text(value: String) = TypedValue.Text(value)

        fun causes(actor: String) = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("iss", actor)))

        fun attr(name: String, vararg path: String): String {
            val steps = if (path.isEmpty()) "" else path.joinToString(",", ",\"path\":[", "]") { "\"$it\"" }
            return """{"op":"attr","source":"resource","name":"$name"$steps}"""
        }

        fun literal(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""

        fun decide(id: String, condition: String) = """{"ruleId":"$id","typeId":"$PERSON","when":$condition,
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"geprüft"}}"""

        fun hasTeam(name: String) = """{"op":"containsItem","args":[${attr("name", TEAMS)},${literal(name)}]}"""

        fun note(id: String, first: String, second: String) = """{"stepId":"$id","type":"APPLY_COMMAND",
            "commandType":"NOTE","fields":{"first":$first,"second":$second}}"""

        val RULES = mapOf(
            "abteilung" to """{"op":"eq","args":[${attr("name", MEMBER)},${literal("vertrieb")}]}""",
            "zugeordnet" to """{"op":"exists","args":[${attr("name", MEMBER)}]}""",
            "letztes_team" to hasTeam("team-129"),
            "neues_team" to hasTeam("team-neu"),
        )
        val AREA = """{"ruleId":"area","typeId":"$PERSON","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"area","value":${attr("name", MEMBER)}}}"""
        val STEPS = RULES.keys.map { """{"stepId":"$it","type":"EVALUATE_RULE","ruleId":"$it"}""" } +
            note("felder", attr("label"), attr("name", MEMBER)) +
            note("bereich", attr("name", MEMBER, PARENT), attr("label"))
        val PACKAGE = """{"formatVersion":"1","packageId":"lesestand","version":"1",
            "schemaRefs":["$PERSON","$DEPARTMENT"],
            "rules":[${(RULES.map { (id, condition) -> decide(id, condition) } + AREA).joinToString(",")}],
            "processes":[{"id":"lesen","trigger":{"eventType":"ObjectChanged.v2","typeId":"$PERSON"},
              "steps":[${STEPS.joinToString(",")}]}]}"""
    }
}
