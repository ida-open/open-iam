package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertInstanceOf

/** Die Objekt- und Relationsbefehle eines Prozesses werten die Validierungen am vorgesehenen Stand aus. */
internal class ProcessValidationTest : ProcessValidationFixture() {
    private val present = call("exists", attr("blank", "department"))
    private val divided = call("eq", call("div", integer(1), attr("score")), integer(1))

    private fun count(value: Int) = call("eq", call("size", attr("blank", "reviewers")), integer(value))

    private fun score(value: Long) = "score" to TypedValue.Integer(value)

    /**
     * Die erste Regel liest den geschriebenen Wert, die beiden anderen eine leere Position und eine leere Kantenmenge.
     * Die Positionen der Anlage tragen den Auslöser des Befehls und die Ersatzmenge der Schutzlage.
     *
     * @spec SPEC-461 Nr. 3 a) und b) Anlegen und Ändern durch einen Prozess am neuen Stand
     * @spec SPEC-401 Nr. 3 e) Abweisung mit Ereignis
     * @spec SPEC-402 Nr. 7 f) und h) (5) Anlage ohne Objektstand, mit Schutzlage des Attributs
     */
    @Test
    fun `Objektbefehle schreiben am zugelassenen neuen Wert und weisen am verletzten ab`() {
        val stored = seed("article", 1, "blank" to yes())
        activate("check", "1", attr("blank"), call("exists", attr("score")), present)
        val denied = listOf(entry("check", "r0"), entry("check"), entry("check"), POLICY)

        assertEvent(rejected(create("blank" to yes()), ErrorCode.VALIDATION_RULE_REJECTED).event, "OBJECT_CREATE",
            ErrorCode.VALIDATION_RULE_REJECTED, denied)
        val created = checkNotNull(applied(create("blank" to no())).resourceId)
        val expected = CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.OPERATION), setOf(P))
        assertEquals(setOf(expected), listOf("blank", null).map {
            causesOf(StandKey.Position("article", created, it))
        }.toSet())

        applied(update(stored, "blank" to no()))
        assertEquals(no(), stored.current().properties["blank"])
        assertEvent(rejected(update(stored, "blank" to yes()), ErrorCode.VALIDATION_RULE_REJECTED).event,
            "OBJECT_UPDATE", ErrorCode.VALIDATION_RULE_REJECTED, denied)
    }

    /**
     * Verboten ist genau eine Prüferin. Von keiner zu einer und von zweien zu einer weist ab, von einer zu zweien und
     * von einer zu keiner wirkt.
     *
     * @spec SPEC-461 Nr. 3 a) und d) Anlegen und Entfernen durch einen Prozess am neuen Stand
     */
    @Test
    fun `Relationsbefehle zaehlen die neue Beziehung mit und die entfernte nicht`() {
        val stored = seed("article", 1)
        val (one, two) = listOf(2L, 3L).map { seed("unit", it, "blank" to no()) }
        activate("check", "1", count(1))
        val denied = listOf(entry("check", "r0"), POLICY)

        assertEvent(rejected(relate("reviewers", stored, one), ErrorCode.VALIDATION_RULE_REJECTED).event,
            "RELATION_CREATE", ErrorCode.VALIDATION_RULE_REJECTED, denied)
        val first = link("reviewers", stored, one, 1)
        applied(relate("reviewers", stored, two))
        assertEquals(setOf(one.id, two.id), rows.values.map { it.targetId }.toSet())
        assertEvent(rejected(unrelate("reviewers", stored, two), ErrorCode.VALIDATION_RULE_REJECTED).event,
            "RELATION_DELETE", ErrorCode.VALIDATION_RULE_REJECTED, denied)
        rows.values.retainAll(setOf(first))
        applied(unrelate("reviewers", stored, one))
        assertEquals(emptyMap<Any, Any>(), rows)
    }

    /**
     * Verlangt ist eine Abteilung, die nicht `blank` ist. Zwischen Entfernen und Anlegen fehlt sie; allein der Endstand
     * zählt.
     *
     * @spec SPEC-461 Nr. 3 a) und d) `REPLACE_RELATION`
     */
    @Test
    fun `REPLACE_RELATION wertet je Regel einmal den Endstand aus`() {
        val stored = seed("article", 1)
        val (old, good) = listOf(2L, 3L).map { seed("unit", it, "blank" to no()) }
        val bad = seed("unit", 4, "blank" to yes())
        val edge = link("department", stored, old, 1)
        activate("check", "1", call("not", present), attr("blank", "department"))

        rejected(replace("department", stored, old, bad), ErrorCode.VALIDATION_RULE_REJECTED)
        assertEquals(edge, rows.values.single())
        applied(replace("department", stored, old, good))
        assertEquals(good.id, rows.values.single().targetId)
        assertEquals(listOf("RELATION_DELETE", "RELATION_CREATE"), state.audit.map { it.action })
        for (event in state.audit) {
            assertEvent(event, event.action, null, listOf(entry("check"), entry("check"), POLICY))
        }
    }

    /**
     * Das spätere Paket ist zuerst aktiv, und das frühere nennt seine Regeln in umgekehrter Folge.
     *
     * @spec SPEC-461 Nr. 3 b) alle Validierungen, `when` wahr oder fehlend, Folge nach Paket und Regel
     */
    @Test
    fun `alle Validierungen sind ausgewertet, auch nach einer Abweisung und ohne when`() {
        val stored = seed("article", 1, "blank" to no())
        activate("z", "1", attr("blank"))
        val reject = """"effect":{"kind":"REJECT","code":"Denied"}"""
        stub.activate(tenant, """{"formatVersion":"1","packageId":"a","version":"1","schemaRefs":["article"],"rules":[
            {"ruleId":"r2","typeId":"article",$reject},
            {"ruleId":"r1","typeId":"article","when":${call("isNull", attr("blank"))},$reject},
            {"ruleId":"r0","typeId":"article","when":${attr("blank")},$reject}]}""")

        for (command in listOf(create("blank" to yes()), update(stored, "blank" to yes()))) {
            assertEquals(listOf(entry("a", "r0"), entry("a"), entry("a", "r2"), POLICY, entry("z", "r0")),
                rejected(command, ErrorCode.VALIDATION_RULE_REJECTED).event?.evaluations)
        }
    }

    /**
     * Das Objekt verletzt die Validierung, und U schrieb den Wert der Abteilung, den sie liest.
     *
     * @spec SPEC-461 Nr. 3 a) Änderung ohne Wirkung
     * @spec SPEC-402 Nr. 7 b) `NO_EFFECT` vereinigt allein die Urheber des Befehls
     */
    @Test
    fun `ein Befehl ohne Wirkung wertet nichts aus und nimmt keine Urheber der Validierung auf`() {
        val stored = seed("article", 1, "blank" to yes())
        val (unit, other) = listOf(2L, 3L).map { seed("unit", it, "blank" to yes()) }
        link("department", stored, unit, 1)
        wrote(unit.position("blank"), U)
        activate("check", "1", attr("blank"), attr("blank", "department"))

        for (command in listOf(
            update(stored, "blank" to yes()), relate("department", stored, unit), unrelate("department", stored, other),
            replace("department", stored, unit, unit),
        )) assertEquals(CommandResult.Outcome.NO_EFFECT, run(command).outcome, "$command")
        assertEquals(emptyList<Any>(), state.audit)
        assertEquals(emptyList<Any>(), state.outbox)
        for (stand in listOf(stored.position("blank"), stored.edges("department"))) {
            assertEquals(setOf(P), causesOf(stand).actors, "$stand")
        }
    }

    /**
     * Die Abteilung ruht. `r0` verbietet sie und trifft allein mit ihr zu, `r0` des zweiten Laufs verlangt sie und
     * trifft allein ohne sie zu.
     *
     * @spec SPEC-340 Nr. 3 d) (2)
     * @spec SPEC-461 Nr. 3 b) und d)
     */
    @Test
    fun `an einer ruhenden Beziehung genuegt die Abweisung in einer der beiden Sichten`() {
        for (condition in listOf(present, call("not", present))) {
            stub.active.clear()
            for (command in dormantCommands()) {
                activate("check", "1", condition)
                rejected(command, ErrorCode.VALIDATION_RULE_REJECTED)
                stub.active.clear()
            }
        }
    }

    private fun dormantCommands(): List<Command> {
        val stored = seed("article", 1, "blank" to no())
        val unit = seed("unit", 2, "blank" to yes())
        link("department", stored, unit, 1)
        link("reviewers", stored, unit, 2)
        dormant += RelationRef("department", stored.id, unit.id)
        return listOf(update(stored, score(1)), unrelate("reviewers", stored, unit))
    }

    /**
     * `1 / score` scheitert am gespeicherten bzw. geschriebenen `0`, auch neben einer verletzten Validierung.
     *
     * @spec SPEC-461 Nr. 6 der Fehler der Auswertung behält seinen Code
     * @spec SPEC-123 Ausgewertete Regeln c) kein Ereignis bei einem Auswertungsfehler
     */
    @Test
    fun `ein Auswertungsfehler laesst keinen Befehl wirken`() {
        val stored = seed("article", 1, "blank" to yes(), score(0))
        val unit = seed("unit", 2)
        link("reviewers", stored, unit, 1)
        activate("check", "1", attr("blank"), divided)

        for (command in listOf(
            create("blank" to yes(), score(0)), update(stored, "code" to TypedValue.Text("c")),
            relate("department", stored, unit), unrelate("reviewers", stored, unit),
        )) broken(command, ErrorCode.EVALUATION_ERROR)
        assertEquals(4, judged.size)
    }

    /**
     * Die Lesung der Abteilung endet mit dem Ausfall der Pseudonymisierung: Jeder Befehl weist ohne Ereignis ab, bevor
     * der Rechtevergleich fragt.
     *
     * @spec SPEC-401 Nr. 3 e) (3) Abweisung mit `PSEUDONYMIZATION_UNAVAILABLE`
     * @spec SPEC-401 Nr. 4 d) der Ausfall der Pseudonymisierung geht dem eigenen Vorteil vor
     */
    @Test
    fun `der Ausfall der Pseudonymisierung ist an jedem Befehl eine Abweisung ohne Ereignis`() {
        val stored = seed("article", 1)
        val (unit, linked, other) = listOf(2L, 3L, 4L).map { seed("unit", it, "blank" to no()) }
        link("department", stored, unit, 1)
        link("reviewers", stored, linked, 2)
        activate("check", "1", attr("blank", "department"))
        beneficiary = P
        afterFind = { if (it.id == unit.id) throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) }

        for (command in listOf(
            update(stored, score(1)), relate("reviewers", stored, other), unrelate("reviewers", stored, linked),
            replace("reviewers", stored, linked, other),
        )) assertEquals(null, rejected(command, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE).event, "$command")
        assertEquals(emptyList<Any>(), judged)
    }

    /**
     * Der Stand lädt nicht, und der Befehl nützte P: Er endet mit der Ladeabweisung, bevor der Rechtevergleich fragt.
     * Ohne gebundenen Rechtevergleich lädt allein die Validierung den Stand; auch dann endet er so.
     *
     * @spec SPEC-041 i)
     * @spec SPEC-401 Nr. 3 e) eine Ladeabweisung ist keine Abweisung des Befehls
     */
    @Test
    fun `ein nicht ladbarer Regelstand endet vor dem eigenen Vorteil`() {
        val stored = seed("article", 1, "blank" to no())
        val unit = seed("unit", 2)
        val stand = activate("check", "1", attr("blank"))
        val active = stub.active.getValue(tenant)
        active[0] = active[0].copy(canonical = active[0].canonical.replace("Denied", "Passed"))
        beneficiary = P

        for (command in listOf(update(stored, score(1)), relate("reviewers", stored, unit))) {
            for (component in listOf(process, port)) {
                val failure = assertInstanceOf<RejectedRulePackageLoad>(
                    broken(command, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, component))
                assertEquals(stand.packageId, failure.rejectedStand.packageId)
            }
        }
        assertEquals(emptyList<Any>(), judged)
    }

    /**
     * Allein das Ziel verletzt eine Validierung seines Typs.
     *
     * @spec SPEC-461 Nr. 3 c) eine Relation, die nicht beim Objekt beginnt
     */
    @Test
    fun `das Ziel eines Relationsbefehls bleibt ungeprueft`() {
        val stored = seed("article", 1)
        val unit = seed("unit", 2, "blank" to yes())
        stub.activate(tenant, """{"formatVersion":"1","packageId":"unit","version":"1","schemaRefs":["unit"],"rules":[
            {"ruleId":"r0","typeId":"unit","when":${attr("blank")},"effect":{"kind":"REJECT","code":"Denied"}}]}""")

        applied(relate("reviewers", stored, unit))
        assertEvent(state.audit.single(), "RELATION_CREATE", null, listOf(POLICY))
    }

    /**
     * Der Wert von `code` ist vergeben; die Validierung ist im ersten Lauf verletzt, im zweiten scheitert sie.
     *
     * @spec SPEC-461 Nr. 3 b) Eindeutigkeit vor Validierung
     */
    @Test
    fun `ein vergebener Wert geht Abweisung und Fehler der Validierung vor`() {
        val taken = "code" to TypedValue.Text("A")
        seed("article", 1, taken)
        val stored = seed("article", 2)
        for (condition in listOf(attr("blank"), divided)) {
            stub.active.clear()
            activate("check", "1", condition)
            for (command in listOf(create(taken, "blank" to yes(), score(0)),
                update(stored, taken, "blank" to yes(), score(0)))) {
                assertEquals(null, rejected(command, ErrorCode.UNIQUENESS_VIOLATED).event)
            }
        }
    }

    /**
     * Der Rechtevergleich weist einen Befehl ab, dessen Validierung verletzt ist: Das Ereignis nennt allein das Modell.
     * Ohne Vorteil nennt es Validierung und Modell, bei Erfolg ebenso ohne Treffer. Kein Ereignis und kein Fehler
     * trägt den gelesenen Wert.
     *
     * @spec SPEC-123 Ausgewertete Regeln a) bis c)
     * @spec SPEC-401 Nr. 4 d) der eigene Vorteil geht der Validierung vor
     */
    @Test
    fun `das Ereignis nennt die Auswertungen des Befehls und keinen Attributwert`() {
        val stored = seed("article", 1)
        val unit = seed("unit", 2, "blank" to no())
        val secret = "code" to TypedValue.Text("wert-4711")
        activate("check", "1", call("exists", attr("code")), call("exists", attr("blank", "reviewers")))
        val commands = mapOf<String, Command>("OBJECT_UPDATE" to update(stored, secret),
            "RELATION_CREATE" to relate("reviewers", stored, unit))
        for ((action, command) in commands) {
            beneficiary = P
            assertEvent(rejected(command, ErrorCode.OWN_ADVANTAGE_REJECTED).event, action,
                ErrorCode.OWN_ADVANTAGE_REJECTED, listOf(POLICY))
            beneficiary = null
            val rule = if (action == "OBJECT_UPDATE") 0 else 1
            val evaluated = List(2) { if (it == rule) entry("check", "r$it") else entry("check") } + POLICY
            val rejection = rejected(command, ErrorCode.VALIDATION_RULE_REJECTED)
            assertEvent(rejection.event, action, ErrorCode.VALIDATION_RULE_REJECTED, evaluated)
            assertFalse("4711" in "${rejection.event} ${rejection.stackTraceToString()}")
        }
        applied(update(stored, score(1)))
        assertEvent(state.audit.single(), "OBJECT_UPDATE", null, listOf(entry("check"), entry("check"), POLICY))
    }

    /** @spec SPEC-123 Ausgewertete Regeln a) und c) im Prozess */
    @Test
    fun `der Prozess nennt Vorschau und Modell bei Abweisung und neben der Validierung bei Erfolg`() {
        val stored = seed("article", 1)
        activate("check", "1", call("exists", attr("code")))
        val preview = entry("derived", "r0")
        previewEvaluations = listOf(preview)
        beneficiary = P
        val command = update(stored, score(1))
        assertEvent(rejected(command, ErrorCode.OWN_ADVANTAGE_REJECTED).event, "OBJECT_UPDATE",
            ErrorCode.OWN_ADVANTAGE_REJECTED, listOf(preview, POLICY))
        beneficiary = null
        applied(command)
        assertEvent(state.audit.single(), "OBJECT_UPDATE", null, listOf(entry("check"), preview, POLICY))
    }
}
