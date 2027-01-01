package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OpenConditionReads
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandReadContribution
import io.github.pt9912.openiam.blf.api.StandReadContribution.Causes
import io.github.pt9912.openiam.blf.api.StandReadContribution.KnownEmpty
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.EvaluationBudgetExceeded
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.PeerUnitOfWork
import java.util.UUID
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Urheber der Lesungen am gespeicherten Objekt und am Kandidaten. Den Abbruch an einer offenen Position prüft
 * allein die Kandidatenauswertung. Jeder Träger führt einen eigenen Handelnden, der den gelesenen Stand benennt.
 *
 * @spec SPEC-457 Nr. 6
 */
internal class ProcessStepReadCausesTest {
    private val world = EngineWorld(TENANT)
    private val person = UUID(0, 1)
    private val department = UUID(0, 2)
    private val parent = UUID(0, 3)

    init {
        place(PERSON, person, mapOf("label" to TypedValue.Text("a")))
        place(DEPARTMENT, department, mapOf("name" to TypedValue.Text("vertrieb")))
        place(DEPARTMENT, parent, mapOf("name" to TypedValue.Text("zentrale")))
        unite(StandKey.Position(PERSON, person, "label"), "label")
        unite(StandKey.Position(DEPARTMENT, department, "name"), "dept-name")
        unite(StandKey.Position(DEPARTMENT, parent, "name"), "parent-name")
    }

    /**
     * @spec SPEC-460 Nr. 11 Beide Eingabepfade belasten dasselbe Konto des Schritts.
     * @spec SPEC-043 a) Ein Byte am Objekt, acht auf dem ersten und sechzehn auf dem zweiten Pfad.
     */
    @Test
    fun `zwei einzeln guenstige Pfade ueberziehen zusammen das Eingabekonto`() {
        connect(MEMBER, person, department, "member")
        connect(PARENT, department, parent, "parent-edge")
        val first = attr("name", MEMBER)
        val second = attr("name", MEMBER, PARENT)
        val step = command(first, second)
        both(step, limits = EngineLimits(maxInputBytes = 25)) { result, _ ->
            assertEquals(TypedValue.Text("vertrieb"), result.values["first"])
            assertEquals(TypedValue.Text("zentrale"), result.values["second"])
        }
        val short = EngineLimits(maxInputBytes = 24)
        both(command(first, text("fest")), limits = short) { result, _ ->
            assertEquals(TypedValue.Text("vertrieb"), result.values["first"])
        }
        both(command(text("fest"), second), limits = short) { result, _ ->
            assertEquals(TypedValue.Text("zentrale"), result.values["second"])
        }
        val failure = assertThrows<EvaluationBudgetExceeded> {
            both(step, limits = short) { _, _ -> error("Befehl vollständig ausgewertet") }
        }
        assertEquals("maxInputBytes", failure.limit)
    }

    /** @spec SPEC-402 Nr. 7 e) */
    @Test
    fun `direkte Lesung trägt die Menge ihrer Position, auch bei fehlendem Wert`() {
        unite(StandKey.Position(PERSON, person, "note"), "note")
        both(rule(equal(attr("label"), attr("note")))) { result, read ->
            assertEquals(false, result.matched)
            assertEquals(Causes(causes("person-id", "label", "note")), checkNotNull(read.rule).stands)
        }
    }

    /**
     * Beide Kantenmengen und die Endposition gehen ein; der Name der übersprungenen Abteilung ist nicht gelesen.
     *
     * @spec SPEC-402 Nr. 7 e)
     */
    @Test
    fun `Pfad trägt die Menge der Endposition und jeder durchlaufenen Kantenmenge`() {
        connect(MEMBER, person, department, "member")
        connect(PARENT, department, parent, "parent-edge")
        both(rule(equal(attr("name", MEMBER, PARENT), text("zentrale")))) { result, read ->
            assertEquals(true, result.matched)
            assertEquals(
                Causes(causes("person-id", "member", "dept-id", "parent-edge", "parent-id", "parent-name")),
                checkNotNull(read.rule).stands,
            )
        }
    }

    /** @spec SPEC-402 Nr. 7 e) */
    @Test
    fun `Pfad ohne Ziel trägt die Menge der leeren Kantenmenge`() {
        unite(StandKey.Edges(PERSON, person, MEMBER), "entfernt")
        both(rule(exists(attr("name", MEMBER)))) { result, read ->
            assertEquals(false, result.matched)
            assertEquals(Causes(causes("person-id", "entfernt")), checkNotNull(read.rule).stands)
        }
    }

    /** @spec SPEC-402 Nr. 7 h) */
    @Test
    fun `Position ohne Träger trägt die Menge von id ihres Objekts`() {
        both(rule(exists(attr("note")))) { _, read ->
            assertEquals(Causes(causes("person-id")), checkNotNull(read.rule).stands)
        }
        both(rule(exists(attr("name", MEMBER)))) { _, read ->
            assertEquals(Causes(causes("person-id")), checkNotNull(read.rule).stands)
        }
    }

    /** @spec SPEC-402 Nr. 7 h) */
    @Test
    fun `Position ohne Träger und ohne Träger von id ist unknown`() {
        in_ { tx -> world.standCauses.eraseTenant(tx, TENANT, Int.MAX_VALUE) }
        val unknown = Causes(CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true))
        both(rule(exists(attr("label")))) { _, read ->
            assertEquals(unknown, checkNotNull(read.rule).stands)
            assertEquals(unknown, read.subject)
        }
    }

    /**
     * Der Beitrag des auslösenden Objekts ist bei `EVALUATE_RULE` die Menge von `$id`, auch wenn die Regel allein eine
     * andere Position liest.
     *
     * @spec SPEC-457 Nr. 6 b)
     */
    @Test
    fun `Regel trägt die Menge des auslösenden Objekts`() {
        both(rule(exists(attr("${'$'}id")))) { _, read ->
            assertEquals(Causes(causes("person-id")), checkNotNull(read.rule).stands)
            assertEquals(Causes(causes("person-id")), read.subject)
            assertEquals(emptyMap<String, Any>(), read.fields)
        }
        both(rule(exists(attr("label")))) { _, read -> assertEquals(Causes(causes("person-id")), read.subject) }
    }

    /** @spec SPEC-457 Nr. 6 b) */
    @Test
    fun `Ausdruck aus Konstanten liest keinen Stand`() {
        both(rule(equal(text("a"), text("a")))) { result, read ->
            assertEquals(true, result.matched)
            assertEquals(KnownEmpty, checkNotNull(read.rule).stands)
            assertEquals(Causes(causes("person-id")), read.subject)
        }
        both(command(text("fest"), text("fest"))) { _, read ->
            assertEquals(null, read.rule)
            assertEquals(KnownEmpty, read.subject)
            assertEquals(mapOf("first" to KnownEmpty, "second" to KnownEmpty), read.fields.mapValues { it.value.stands })
        }
    }

    /** @spec SPEC-457 Nr. 6 b) */
    @Test
    fun `Befehl trägt je Feld die Mengen seiner Lesungen`() {
        connect(MEMBER, person, department, "member")
        both(command(attr("label"), attr("name", MEMBER))) { result, read ->
            assertEquals(mapOf("first" to TypedValue.Text("a"), "second" to TypedValue.Text("vertrieb")), result.values)
            assertEquals(Causes(causes("person-id")), read.subject)
            assertEquals(
                mapOf(
                    "first" to Causes(causes("person-id", "label")),
                    "second" to Causes(causes("person-id", "member", "dept-id", "dept-name")),
                ),
                read.fields.mapValues { it.value.stands },
            )
        }
    }

    /**
     * Zwischen dem Lesen der Kanten und dem ihres Trägers schreibt eine andere Transaktion an der Kantenmenge fest:
     * Die Menge nennt ihren Urheber.
     *
     * @spec SPEC-402 Nr. 7 d)
     */
    @Test
    fun `Träger liest nach den Kanten den neuesten Stand`() {
        var concurrent = {}
        val relations = object : RelationStore by world.relations {
            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
            ) = world.relations.bySource(tx, tenantId, relationTypeId, sourceId, after, limit).also { concurrent() }
        }
        concurrent = { unite(StandKey.Edges(PERSON, person, MEMBER), "gleichzeitig") }
        both(rule(exists(attr("name", MEMBER))), relations) { _, read ->
            assertEquals(Causes(causes("person-id", "gleichzeitig")), checkNotNull(read.rule).stands)
        }
    }

    /** @spec SPEC-461 Nr. 1 */
    @Test
    fun `Regel ohne when trifft zu und liest keinen Stand`() {
        both(rule(null)) { result, read ->
            assertEquals(true, result.matched)
            assertEquals(KnownEmpty, checkNotNull(read.rule).stands)
            assertEquals(Causes(causes("person-id")), read.subject)
        }
    }

    /**
     * Quelle und Ziel der Relationsart haben verschiedene Typen; `label` führt allein der Quelltyp.
     *
     * @spec SPEC-462 Nr. 2 b)
     */
    @Test
    fun `RelationChanged mit Relationsart liest die Quelle`() {
        val trigger = """{"eventType":"RelationChanged.v2","relationTypeId":"$MEMBER"}"""
        both(rule(equal(attr("label"), text("a"))), trigger = trigger) { result, read ->
            assertEquals(true, result.matched)
            assertEquals(Causes(causes("person-id")), read.subject)
            assertEquals(Causes(causes("person-id", "label")), checkNotNull(read.rule).stands)
        }
    }

    /**
     * @spec SPEC-340 Nr. 3 d) (3) Die unmittelbare Beziehung ruht, die Entscheidung braucht beide Sichten.
     * @spec SPEC-402 Nr. 7 e) Der Beitrag des Ziels bleibt auch beim Ausschluss der Kante in der zweiten Sicht.
     */
    @Test
    fun `nur in beiden Sichten zutreffende Aktionen gelten am Objekt und am Kandidaten`() {
        connect(MEMBER, person, department, "member")
        val present = exists(attr("name", MEMBER))
        val absent = """{"op":"isNull","args":[${attr("name", MEMBER)}]}"""
        val cases = listOf(present to false, absent to false, """{"op":"or","args":[$absent,$present]}""" to true,
            """{"op":"and","args":[$absent,$present]}""" to false)
        val resting = RestrictedRelationSource { _, tenant, edges ->
            assertEquals(TENANT, tenant)
            edges.map { it.sourceId == person && it.targetId == department }
        }
        for ((condition, matched) in cases) {
            val content = rule(condition, """"kind":"REQUEST_ACTION","action":"Send"""")
            both(content, restricted = resting) { result, read ->
                assertEquals(matched, result.matched, condition)
                assertEquals(Causes(causes("person-id", "member", "dept-id", "dept-name")),
                    checkNotNull(read.rule).stands)
            }
        }
        both(rule(present, """"kind":"REQUEST_ACTION","action":"Send""""),
            restricted = RestrictedRelationSource { _, _, edges -> edges.map { false } }) { result, _ ->
            assertEquals(true, result.matched)
        }
    }

    /**
     * @spec SPEC-340 Nr. 3 d) Die Sicht ohne die ruhende Beziehung zählt neu.
     * @spec SPEC-043 c) Drei Schritte mit Ziel und zwei ohne Ziel, Grenze drei je Durchlauf.
     */
    @Test
    fun `die Schrittgrenze gilt je Sicht der angeforderten Aktion`() {
        connect(MEMBER, person, department, "member")
        val request = rule(exists(attr("name", MEMBER)), """"kind":"REQUEST_ACTION","action":"Send"""")
        val resting = RestrictedRelationSource { _, _, edges -> edges.map { it.targetId == department } }
        both(request, limits = EngineLimits(maxSteps = 3), restricted = resting) { result, read ->
            assertEquals(false, result.matched)
            assertEquals(Causes(causes("person-id", "member", "dept-id", "dept-name")), checkNotNull(read.rule).stands)
        }
        val failure = assertThrows<EvaluationBudgetExceeded> {
            both(request, limits = EngineLimits(maxSteps = 2), restricted = resting) { _, _ -> error("Ziel gelesen") }
        }
        assertEquals("maxSteps", failure.limit)
    }

    /**
     * @spec SPEC-340 Nr. 3 d) Die Beziehung zum zweiten Ziel ruht.
     * @spec SPEC-043 a) Ein Byte am Objekt und acht pro Ziel, Grenze siebzehn je Durchlauf.
     */
    @Test
    fun `der gemeinsame Pfadanfang passt in jede Sicht der angeforderten Aktion`() {
        connect(MEMBER, person, department, "member")
        connect(PARENT, department, parent, "parent-edge")
        val request = rule(exists(attr("name", MEMBER, PARENT)), """"kind":"REQUEST_ACTION","action":"Send"""")
        val resting = RestrictedRelationSource { _, _, edges -> edges.map { it.targetId == parent } }
        both(request, limits = EngineLimits(maxInputBytes = 17), restricted = resting) { result, read ->
            assertEquals(false, result.matched)
            assertEquals(Causes(causes("person-id", "member", "dept-id", "parent-edge", "parent-id", "parent-name")),
                checkNotNull(read.rule).stands)
        }
    }

    /**
     * @spec SPEC-340 Nr. 3 d) Die zweite Sicht misst ihre eigene Dauer.
     * @spec SPEC-043 d) Eine Millisekunde je Takt der Testuhr, vier bis zum Ende der ersten Sicht.
     */
    @Test
    fun `die Zeitgrenze gilt je Sicht der angeforderten Aktion`() {
        connect(MEMBER, person, department, "member")
        val request = rule(exists(attr("name", MEMBER)), """"kind":"REQUEST_ACTION","action":"Send"""")
        val resting = RestrictedRelationSource { _, _, edges -> edges.map { it.targetId == department } }
        var millis = 0L
        val limits = EngineLimits(maxDuration = 4, nanoTime = { millis++ * 1_000_000L })
        both(request, limits = limits, restricted = resting) { result, read ->
            assertEquals(false, result.matched)
            assertEquals(Causes(causes("person-id", "member", "dept-id", "dept-name")), checkNotNull(read.rule).stands)
        }
    }

    /**
     * @spec SPEC-402 Nr. 7 d), e) Z8 Der neueste Stand zählt auch ohne neue Objektversion.
     * @spec SPEC-401 Nr. 4 a) (5) Z8 Die offene Position liegt vor oder hinter der anderen Lesung.
     */
    @Test
    fun `trotz offener Position zaehlen die direkte Eingabe sowie Kante und Ziel`() {
        connect(MEMBER, person, department, "member")
        unite(StandKey.Position(PERSON, person, "note"), "note")
        val requested = mapOf(
            attr("label") to causes("person-id", "label", "nachtrag", "note"),
            attr("name", MEMBER) to causes("person-id", "member", "dept-id", "dept-name", "note"),
        )
        unite(StandKey.Position(PERSON, person, "label"), "nachtrag")
        for ((other, expected) in requested) for (condition in listOf(
            equal(other, attr("note")), equal(attr("note"), other),
        )) {
            val reads = openReads(rule(condition))
            assertEquals(Causes(causes("person-id")), reads.subject)
            assertEquals(Causes(expected), checkNotNull(reads.rule).stands)
        }
    }

    /**
     * Die offene Position steht im ersten oder zweiten Feld, allein oder neben einer weiteren Lesung desselben Felds.
     *
     * @spec SPEC-401 Nr. 4 a) (3) Satz 1 Jedes Feld nennt seine Urheber, auch nach einem offenen.
     */
    @Test
    fun `ein offenes Feld laesst die Urheber der uebrigen Felder nicht aus`() {
        connect(MEMBER, person, department, "member")
        unite(StandKey.Position(PERSON, person, "note"), "note")
        val open = causes("person-id", "note")
        val label = causes("person-id", "label")
        val name = causes("person-id", "member", "dept-id", "dept-name")
        for ((known, expected) in listOf(attr("label") to label, attr("name", MEMBER) to name)) {
            for ((fields, order) in listOf(
                (attr("note") to known) to (open to expected), (known to attr("note")) to (expected to open),
            )) {
                val reads = openReads(command(fields.first, fields.second))
                assertEquals(Causes(order.first), reads.fields.getValue("first").stands)
                assertEquals(Causes(order.second), reads.fields.getValue("second").stands)
            }
        }
        val both = """{"op":"coalesce","args":[${attr("note")},${attr("label")}]}"""
        assertEquals(Causes(causes("person-id", "note", "label")),
            openReads(command(both, attr("note"))).fields.getValue("first").stands)
    }

    /** Ein Ausdruck [text], der auf dem Kandidaten mit [code] scheitert, und die Urheber seiner Lesungen. */
    private class Failing(
        val code: ErrorCode, val text: String, val causes: CauseSet, val ruleCode: ErrorCode = code,
        val label: ObjectValue = TypedValue.Text("a"), val limits: () -> EngineLimits = { EngineLimits() },
    ) {
        /** Die offene Position `note` und der scheiternde Ausdruck in beiden Reihenfolgen, als Felder und als Bedingung. */
        val commands = listOf(command(attr("note"), text) to ("first" to "second"), command(text, attr("note")) to ("second" to "first"))
        val rules = listOf(exists(attr("note")), equal(text, text("b"))).let { (open, failing) -> listOf(
            rule("""{"op":"and","args":[$open,$failing]}"""), rule("""{"op":"and","args":[$failing,$open]}"""),
        ) }
    }

    private fun failing(): List<Failing> {
        var nanos = 0L
        val late = { EngineLimits(maxDuration = 1, nanoTime = { nanos += 10_000_000L; nanos }) }
        val label = causes("person-id", "label")
        val path = causes("person-id", "member", "dept-id", "dept-name")
        return listOf(
            Failing(ErrorCode.EVALUATION_BUDGET_EXCEEDED, attr("name", MEMBER), path) { EngineLimits(maxInputBytes = 5) },
            Failing(ErrorCode.EVALUATION_BUDGET_EXCEEDED, attr("name", MEMBER), path) { EngineLimits(maxSteps = 1) },
            Failing(ErrorCode.EVALUATION_TIMEOUT, attr("name", MEMBER), path, limits = late),
            Failing(ErrorCode.EVALUATION_ERROR, NUMBER, label),
            Failing(ErrorCode.EVALUATION_ERROR, attr("label"), label, ErrorCode.EVALUATION_BASIS_DORMANT, UndeterminedValue),
        )
    }

    /**
     * Die offene Position steht vor und hinter dem scheiternden Ausdruck. Ohne sie gilt dessen Code.
     *
     * @spec SPEC-401 Nr. 4 a) (5) Vorrang der offenen Position, Urheber aller Eingänge
     * @spec SPEC-457 Nr. 2
     */
    @Test
    fun `die offene Position geht jedem Auswertungsfehler des Schritts vor`() {
        connect(MEMBER, person, department, "member")
        unite(StandKey.Position(PERSON, person, "note"), "note")
        val open = Causes(causes("person-id", "note"))
        for (case in failing()) {
            for ((definition, fields) in case.commands) {
                val reads = openReads(definition, case.limits(), mapOf("label" to case.label)).fields
                assertEquals(open to Causes(case.causes),
                    reads.getValue(fields.first).stands to reads.getValue(fields.second).stands, case.text)
                assertEquals(case.code, failure(definition, case))
            }
            for (definition in case.rules) {
                val reads = openReads(definition, case.limits(), mapOf("label" to case.label))
                assertEquals(Causes(causes("note") + case.causes), checkNotNull(reads.rule).stands, case.text)
                assertEquals(case.ruleCode, failure(definition, case))
            }
        }
    }

    private fun failure(definition: Pair<String, String>, case: Failing): ErrorCode = assertThrows<BlfException> {
        candidate(definition, case.limits(), mapOf("label" to case.label, "note" to TypedValue.Text("n")))
    }.code

    /**
     * Zwei Kanten an einer Beziehung mit höchstens einer: Die Lesung nennt beide Ziele.
     *
     * @spec SPEC-401 Nr. 4 a) (5) Urheber aller Eingänge bei EVALUATION_ERROR am Pfad
     */
    @Test
    fun `neben der offenen Position zaehlen alle Ziele eines unzulaessigen Pfads`() {
        connect(MEMBER, person, department, "member")
        connect(MEMBER, person, parent, "weitere")
        val expected = causes("person-id", "member", "weitere", "dept-id", "dept-name", "parent-id", "parent-name")
        val definition = command(attr("name", MEMBER), attr("note"))
        assertEquals(Causes(expected), openReads(definition).fields.getValue("first").stands)
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> {
            candidate(definition, changed = mapOf("note" to TypedValue.Text("n")))
        }.code)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) Ein Fehler der Datenhaltung behält seine Folge */
    @Test
    fun `ein Fehler der Datenhaltung geht der offenen Position vor`() {
        connect(MEMBER, person, department, "member")
        for (definition in listOf(command(attr("note"), attr("name", MEMBER)), command(attr("name", MEMBER), attr("note")))) {
            val failed = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            val relations = object : RelationStore by world.relations {
                override fun bySource(
                    tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
                ): List<RelationInstance> = throw failed
            }
            assertSame(failed, assertThrows<TransactionFailed> { candidate(definition, open = Open(), relations = relations) })
        }
    }

    /** @spec SPEC-401 Nr. 4 g) Der fehlende Beleg an `label` endet auch neben einer offenen Position */
    @Test
    fun `ein anderer Abbruch beim Lesen einer Position geht der offenen vor`() {
        for (definition in listOf(command(attr("note"), attr("label")), command(attr("label"), attr("note")))) {
            val open = Open()
            val missing = IllegalStateException("Beleg")
            assertSame(missing, assertThrows<IllegalStateException> { candidate(definition, open = open, label = missing) })
            assertEquals(emptyList<StepReadCauses>(), open.received)
        }
    }

    /**
     * Das Feld daneben liest das Ergebnis von `frage`; auch ein fehlendes nennt es.
     *
     * @spec SPEC-457 Nr. 6 Regelresultate je Feld neben einer offenen Position
     */
    @Test
    fun `neben der offenen Position nennt jedes Feld seine Regelresultate`() {
        val result = """{"op":"if","args":[{"op":"result","stepId":"frage"},${text("ja")},${text("nein")}]}"""
        val (_, step) = command(attr("note"), result)
        val (rules, asked) = rule(null)
        val reads = openReads(rules to asked.replace("\"step\"", "\"frage\"") + "," + step)
        assertEquals(emptyList<String>() to listOf("frage"),
            reads.fields.getValue("first").resultSteps to reads.fields.getValue("second").resultSteps)
    }

    /** @spec SPEC-457 Nr. 5 a) Der Pfad liest den gespeicherten Stand, auch am auslösenden Objekt */
    @Test
    fun `am Ziel eines zurueckfuehrenden Pfads ist keine Position offen`() {
        connect("zurueck", person, person, "kante")
        val value = """{"op":"coalesce","args":[${attr("note", "zurueck")},${text("leer")}]}"""
        candidate(command(attr("label"), value), open = Open())
        assertEquals(Causes(causes("person-id", "kante")),
            openReads(command(attr("note"), value)).fields.getValue("second").stands)
    }

    private class Open : RuntimeException(), OpenConditionReads {
        val received = mutableListOf<StepReadCauses>()

        override fun record(causes: StepReadCauses) { received += causes }
    }

    /** Urheberausgabe eines Schritts, dessen Auswertung an der offenen Position `note` endet. */
    private fun openReads(
        definition: Pair<String, String>, limits: EngineLimits = EngineLimits(),
        changed: Map<String, ObjectValue> = emptyMap(),
    ): StepReadCauses {
        val open = Open()
        assertSame(open, assertThrows<Open> { candidate(definition, limits, changed, open) })
        return open.received.single()
    }

    /**
     * Wertet den Schritt `step` am Kandidaten mit den Werten [changed] aus; mit [open] ist `note` offen, mit [label]
     * endet das Lesen von `label`.
     */
    private fun candidate(
        definition: Pair<String, String>, limits: EngineLimits = EngineLimits(),
        changed: Map<String, ObjectValue> = emptyMap(), open: Open? = null, relations: RelationStore = world.relations,
        label: RuntimeException? = null,
    ) {
        val catalog = PackageCatalog(SNAPSHOTS, DECLARATIONS)
        val (rules, step) = definition
        val stand = catalog.activate(TENANT, """{"formatVersion":"1","packageId":"lesungen","version":"1",
            "schemaRefs":["$PERSON","$DEPARTMENT"],"rules":[$rules],
            "processes":[{"id":"lesen","trigger":{"eventType":"ObjectChanged.v2","typeId":"$PERSON"},
              "steps":[$step]}]}""")
        val engine = ProcessStepEvaluation(
            RuleStands(catalog, DECLARATIONS, limits), world.objects, relations, world.standCauses,
        )
        val ref = StepRef(stand.packageId, stand.version, stand.digest, "lesen", "step")
        in_ { tx ->
            val instance = checkNotNull(world.objects.find(tx, TENANT, PERSON, person, forUpdate = false))
            val stored = instance.properties + changed
            val values = object : Map<String, ObjectValue> by stored {
                override fun get(key: String): ObjectValue? {
                    if (key == "label" && label != null) throw label
                    if (key == "note" && open != null) throw open
                    return stored[key]
                }
            }
            val candidate = CandidateSubject(instance.copy(properties = values), 1, evaluatedAttributes = emptySet())
            engine.evaluateWithCauses(tx, TENANT, ref, candidate, emptyMap(), "c")
        }
    }

    /**
     * @spec CNF-03 Der Pfad liest dieselbe Position aus der aktuellen Version. O liest die Ereignisversion 1,
     * N die bestätigte Version 2. Die Aufzeichnung beobachtet die Aufrufe am gebundenen Speicher.
     * @spec SPEC-441 Nr. 4 g) (7) Ein Stand mit zwei Versionen im selben Auswertungsschritt.
     */
    @Test
    fun `direkter Wert und zurückführender Pfad lesen ihre eigene Version`() {
        connect("zurueck", person, person, "kante")
        val key = StandKey.Position(PERSON, person, "label")
        val actors = CauseSet.of(setOf(CauseOrigin.CAUSES_CONFIRMATION),
            setOf(ActorRecord("iss", "V"), ActorRecord("iss", "F")))
        in_ { tx ->
            world.standCauses.unite(tx, TENANT, key, CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), true))
            assertEquals(true, world.standCauses.read(tx, TENANT, key, null).unknown)
        }
        in_ { tx ->
            val old = checkNotNull(world.objects.find(tx, TENANT, PERSON, person, true))
            val values = mapOf("label" to TypedValue.Text("b"))
            val current = old.copy(version = 2, properties = old.properties + values)
            check(world.objects.update(tx, TENANT, current, 1, emptyMap(), values, mapOf("label" to causes("W"))))
        }
        in_ { tx ->
            val expected = world.standCauses.lockForConfirm(tx, TENANT, listOf(key)).getValue(key)
            assertEquals(true, expected.unknown, "unbekannte Herkunft nach W")
            assertEquals(true, expected.actors.containsAll(causes("W").actors))
            world.standCauses.confirm(tx, TENANT, key, actors, ConfirmedFrom.Version(2), expected)
        }
        val catalog = PackageCatalog(SNAPSHOTS, DECLARATIONS)
        val step = command(attr("label"), attr("label", "zurueck")).second
        val stand = catalog.activate(TENANT, """{"formatVersion":"1","packageId":"lesungen","version":"1",
            "schemaRefs":["$PERSON","$DEPARTMENT"],"rules":[],
            "processes":[{"id":"lesen","trigger":{"eventType":"ObjectChanged.v2","typeId":"$PERSON"},
            "steps":[$step]}]}""")
        val forwarded = mutableListOf<Long?>()
        val recording = object : StandCauseStore by world.standCauses {
            override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet {
                if (stand == key && tenantId == TENANT) forwarded.add(usedVersion)
                return world.standCauses.read(tx, tenantId, stand, usedVersion)
            }
        }
        val engine = ProcessStepEvaluation(RuleStands(catalog, DECLARATIONS), world.objects, world.relations, recording)
        val ref = StepRef(stand.packageId, stand.version, stand.digest, "lesen", "step")
        for (order in listOf(listOf(1L, 2L), listOf(2L, 1L))) in_ { tx ->
            forwarded.clear()
            val versions = world.objects.versions(tx, TENANT, PERSON, person).associateBy { it.version }
            for (version in order + order) {
                val candidate = CandidateSubject(versions.getValue(version), version, evaluatedAttributes = emptySet())
                val result = engine.evaluateWithCauses(tx, TENANT, ref, candidate, emptyMap(), "c")
                val fields = result.readCauses.fields
                val direct = (fields.getValue("first").stands as Causes).causes
                val path = (fields.getValue("second").stands as Causes).causes
                assertEquals(version == 1L, direct.unknown)
                assertEquals(false, path.unknown)
                assertEquals(true, direct.actors.containsAll(actors.actors + causes("W").actors))
                assertEquals(direct.actors + causes("kante").actors, path.actors)
                assertEquals(version, result.fieldNodes.getValue("first").single().reads.single().version)
                assertEquals(2L, result.fieldNodes.getValue("second").single().reads.single().version)
            }
            assertEquals(listOf(1L, 2L), forwarded.map { checkNotNull(it) }.sorted())
            forwarded.clear()
            engine.evaluateWithCauses(tx, TENANT, ref, person, emptyMap(), "c")
            assertEquals(listOf<Long?>(null), forwarded)
        }
    }

    /** Wertet den Schritt `step` aus [content] am gespeicherten Objekt und als Kandidat aus. */
    private fun both(
        content: Pair<String, String>, relations: RelationStore = world.relations,
        trigger: String = """{"eventType":"ObjectChanged.v2","typeId":"$PERSON"}""",
        limits: EngineLimits = EngineLimits(),
        restricted: RestrictedRelationSource? = null,
        check: (StepInputs, StepReadCauses) -> Unit,
    ) {
        val catalog = PackageCatalog(SNAPSHOTS, DECLARATIONS)
        val (rules, step) = content
        val stand = catalog.activate(TENANT, """{"formatVersion":"1","packageId":"lesungen","version":"1",
            "schemaRefs":["$PERSON","$DEPARTMENT"],"rules":[$rules],
            "processes":[{"id":"lesen","trigger":$trigger,"steps":[$step]}]}""")
        val engine = ProcessStepEvaluation(
            RuleStands(catalog, DECLARATIONS, limits), world.objects, relations, world.standCauses, restricted = restricted,
        )
        val ref = StepRef(stand.packageId, stand.version, stand.digest, "lesen", "step")
        in_ { tx ->
            val stored = engine.evaluateWithCauses(tx, TENANT, ref, person, emptyMap(), "c")
            check(stored.result, stored.readCauses)
        }
        in_ { tx ->
            val instance = checkNotNull(world.objects.find(tx, TENANT, PERSON, person, forUpdate = false))
            val candidate = engine.evaluateWithCauses(tx, TENANT, ref, CandidateSubject(instance, 1, evaluatedAttributes = emptySet()), emptyMap(), "c")
            assertEquals(null, candidate.result)
            check(checkNotNull(candidate.observed).inputs.result, candidate.readCauses)
        }
    }

    private fun place(typeId: String, id: UUID, values: Map<String, TypedValue>) = in_ { tx ->
        val anchor = mapOf(person to "person-id", department to "dept-id", parent to "parent-id").getValue(id)
        val causes = (values.keys + "${'$'}id").associateWith { causes(anchor) }
        world.objects.insert(tx, TENANT, ObjectInstance(TENANT, id, typeId, "", 1, values), emptyMap(), causes)
    }

    private fun connect(relation: String, source: UUID, target: UUID, actor: String) = in_ { tx ->
        val edge = RelationInstance(TENANT, UUID.randomUUID(), relation, source, target, 1)
        world.relations.insert(tx, TENANT, edge, causes(actor))
    }

    private fun unite(stand: StandKey, actor: String) =
        in_ { tx -> world.standCauses.unite(tx, TENANT, stand, causes(actor)) }

    private fun <T> in_(work: (Transaction) -> T): T =
        PeerUnitOfWork(world.memoryUnitOfWork).execute(TransactionScope.Tenant(TENANT), work)

    private companion object {
        const val PERSON = "person"
        const val DEPARTMENT = "department"
        const val MEMBER = "member_of"
        const val PARENT = "part_of"
        val TENANT = TenantId("lesungen")
        val SNAPSHOTS = listOf(
            SchemaSnapshot(
                PERSON, "",
                listOf(PropertyDefinition("label", DataType.TEXT), PropertyDefinition("note", DataType.TEXT)),
                listOf(RelationDefinition(MEMBER, DEPARTMENT, 0, 1), RelationDefinition("zurueck", PERSON, 0, 1)),
            ),
            SchemaSnapshot(
                DEPARTMENT, "", listOf(PropertyDefinition("name", DataType.TEXT)),
                listOf(RelationDefinition(PARENT, DEPARTMENT, 0, 1)),
            ),
        )
        val DECLARATIONS = ProcessDeclarations(listOf(CommandDeclaration("NOTE", listOf(
            FieldDeclaration("first", AttributeType.TEXT, required = true),
            FieldDeclaration("second", AttributeType.TEXT, required = true),
        ), candidate = true)))

        fun causes(vararg actors: String): CauseSet =
            CauseSet.of(setOf(CauseOrigin.COMMAND), actors.map { ActorRecord("iss", it) }.toSet())

        fun attr(name: String, vararg path: String): String {
            val steps = if (path.isEmpty()) "" else path.joinToString(",", ",\"path\":[", "]") { "\"$it\"" }
            return """{"op":"attr","source":"resource","name":"$name"$steps}"""
        }

        fun text(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""

        fun equal(first: String, second: String) = """{"op":"eq","args":[$first,$second]}"""

        /** `label` als Zahl; der gespeicherte Text ist keine. */
        val NUMBER = """{"op":"toText","args":[{"op":"toNumber","args":[${attr("label")}]}]}"""

        operator fun CauseSet.plus(other: CauseSet): CauseSet =
            CauseSet.of(origins + other.origins, actors + other.actors, unknown || other.unknown)

        fun exists(value: String) = """{"op":"exists","args":[$value]}"""

        /** Regel mit [condition] und ihr Schritt. */
        fun rule(
            condition: String?, effect: String = """"kind":"DECIDE","decision":"JA","explanation":"geprüft"""",
        ): Pair<String, String> {
            val whenPart = condition?.let { "\"when\":$it," }.orEmpty()
            return """{"ruleId":"r","typeId":"$PERSON",$whenPart
                "effect":{$effect}}""" to
                """{"stepId":"step","type":"EVALUATE_RULE","ruleId":"r"}"""
        }

        /** Befehlsschritt mit zwei Textfeldern. */
        fun command(first: String, second: String): Pair<String, String> = "" to
            """{"stepId":"step","type":"APPLY_COMMAND","commandType":"NOTE",
                "fields":{"first":$first,"second":$second}}"""
    }
}
