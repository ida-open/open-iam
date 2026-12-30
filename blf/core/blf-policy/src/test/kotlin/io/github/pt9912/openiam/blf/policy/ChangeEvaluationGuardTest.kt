package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.GuardFixture.added
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.document
import io.github.pt9912.openiam.blf.policy.GuardFixture.instance
import io.github.pt9912.openiam.blf.policy.GuardFixture.removed
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.OWN
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.THIRD
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.decimal
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Ergebnis von `RightsChangeGuard.check` für die Zellen B4 und E1 bis E8 und je einen Fall der Glieder L3, L5 und L7
 * durch den Wächter (SPEC-386 Nr. 4, 4 a), 4 g) und 5, SPEC-388 Nr. 1 a) und d)); [LH-FA-50] g), [LH-QA-07].
 *
 * Die Regeln gelten `object.read` an einem Dokument, das die Identität über `document_owner` hält und `doc.read` trägt;
 * die Identität des Handelnden [OWN] hält [DOCUMENT]. Die Werte des Dokuments liest der Vergleich aus dem Delta.
 */
class ChangeEvaluationGuardTest {
    private val ownerPath = listOf(step("document_owner"))
    private val ownAdvantage = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel)
    private val unavailable = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, guardModel)
    private val allow = RightsCheck.Allow(setOf(0), guardModel)

    private fun owned(condition: Map<String, Any>, effect: String = "ALLOWANCE") = GuardWorld(
        listOf(
            rule("r", "object.read", effect = effect) +
                mapOf("permission" to PERMISSION, "path" to ownerPath, "condition" to condition),
        ),
        DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY),
    )

    private fun edit(before: Map<String, ObjectValue>, after: Map<String, ObjectValue>) = change(
        listOf(updated(document(*before.toList().toTypedArray()), document(*after.toList().toTypedArray()))),
    )

    private fun name(value: String) = "name" to TypedValue.Text(value)

    private fun rank(value: Long) = "rank" to TypedValue.Integer(value)

    private val p2c = op("and", op("eq", attr("resource", "name"), text("x")),
        op("eq", attr("resource", "rank"), integer("1")))

    /**
     * B4 und L3 (P2c): SPEC-386 Nr. 4 und 4 a) mit SPEC-385 Nr. 4 — das Verbot `and(eq(name, "x"), eq(rank, 1))` ist
     * mit `name` „y“ und fehlendem `rank` unbekannt und damit sicher, mit `rank` 2 falsch: Die Änderung hebt es auf und
     * ist `OWN_ADVANTAGE_REJECTED`. Vorher falsch und nachher unbekannt ist kein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-385 Nr. 4
     */
    @Test
    fun `Verbot vorher unbekannt und nachher falsch ist ein Vorteil`() {
        val world = owned(p2c, "PROHIBITION")
        assertEquals(ownAdvantage, world.check(edit(mapOf(name("y")), mapOf(name("y"), rank(2))), OWN))
        assertEquals(allow, world.check(edit(mapOf(name("y"), rank(2)), mapOf(name("y"))), OWN))
    }

    /**
     * B4: SPEC-386 Nr. 4 a) — eine Erlaubnis, die vorher unbekannt und nachher wahr ist, ist ein Vorteil; vorher wahr
     * und nachher unbekannt ist keiner.
     *
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `Erlaubnis vorher unbekannt und nachher wahr ist ein Vorteil`() {
        val condition = op("and", op("eq", attr("resource", "name"), text("y")),
            op("eq", attr("resource", "rank"), integer("1")))
        val world = owned(condition)
        assertEquals(ownAdvantage, world.check(edit(mapOf(name("y")), mapOf(name("y"), rank(1))), OWN))
        assertEquals(allow, world.check(edit(mapOf(name("y"), rank(1)), mapOf(name("y"))), OWN))
    }

    /**
     * L5: SPEC-460 Nr. 7 — `rank` 1 gleicht `1.0` und ist größer als `0.5`: Das Verbot `eq(rank, 1.0)` und das Verbot
     * `gt(rank, 0.5)` treffen vorher zu und mit `rank` 0 nicht mehr, die Änderung ist ein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-460 Nr. 7
     */
    @Test
    fun `ganze Zahl gegen Dezimalzahl nach dem Zahlenwert`() {
        val lowering = edit(mapOf(rank(1)), mapOf(rank(0)))
        val equal = op("eq", attr("resource", "rank"), decimal("1.0"))
        assertEquals(ownAdvantage, owned(equal, "PROHIBITION").check(lowering, OWN))
        val greater = op("gt", attr("resource", "rank"), decimal("0.5"))
        assertEquals(ownAdvantage, owned(greater, "PROHIBITION").check(lowering, OWN))
    }

    /**
     * L7: SPEC-186 Nr. 3 und 7, SPEC-460 Nr. 7 — die Erlaubnis `gt(add(rank, 1), 2)` ist mit `rank` 1 falsch und mit
     * `rank` 2 wahr: Die Arithmetik wird ausgewertet, und die Änderung ist ein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-186 Nr. 3 und 7 add in einer Modellbedingung
     * @spec SPEC-460 Nr. 7
     */
    @Test
    fun `Arithmetik im Vergleich wird ausgewertet`() {
        val condition = op("gt", op("add", attr("resource", "rank"), integer("1")), integer("2"))
        assertEquals(ownAdvantage, owned(condition).check(edit(mapOf(rank(1)), mapOf(rank(2))), OWN))
    }

    /**
     * E1: SPEC-385 Nr. 6, SPEC-386 Nr. 5 — ein Wert der Sicht, dessen Typ nicht der seines Attributs ist, ist im
     * Vergleich ein Typfehler, je vorher und nachher: Text und Zeitpunkt gegen eine Zahl in `gt`, `not`, `and` und
     * `or` über einen Text statt eines Wahrheitswerts, Arithmetik über Text. Ergebnis `Reject(POLICY_UNAVAILABLE)`.
     * `containsItem` über einen Wert, der keine Liste ist, ist nicht herstellbar: Sein erstes Argument ist im Modell
     * stets eine offene Quelle (SPEC-460 Nr. 3 b)).
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-386 Nr. 5
     * @spec LH-FA-50 g) Typfehler
     */
    @Test
    fun `Typfehler aus einem Wert der Sicht ist POLICY_UNAVAILABLE`() {
        val wrongText = TypedValue.Text("drei")
        val wrongTime = ObjectValue.DateTime(Instant.parse("2026-01-01T00:00:00Z"))
        val cases = listOf(
            op("gt", attr("resource", "rank"), integer("1")) to ("rank" to wrongText),
            op("gt", attr("resource", "rank"), integer("1")) to ("rank" to wrongTime),
            op("not", attr("resource", "open")) to ("open" to wrongText),
            op("and", attr("resource", "open"), op("eq", attr("resource", "name"), text("y"))) to ("open" to wrongText),
            op("or", attr("resource", "open"), op("eq", attr("resource", "name"), text("y"))) to ("open" to wrongText),
            op("gt", op("add", attr("resource", "rank"), integer("1")), integer("0")) to ("rank" to wrongText),
        )
        val valid = mapOf("rank" to TypedValue.Integer(1), "open" to TypedValue.Bool(true))
        for ((condition, wrong) in cases) {
            val world = owned(condition)
            val good = mapOf(name("y"), wrong.first to valid.getValue(wrong.first))
            val bad = mapOf(name("y"), wrong)
            assertEquals(unavailable, world.check(edit(bad, good), OWN), "vorher $condition")
            assertEquals(unavailable, world.check(edit(good, bad), OWN), "nachher $condition")
        }
    }

    /**
     * E2: SPEC-460 Nr. 10 b), SPEC-385 Nr. 6 — ein Typfehler neben einem absorbierenden Glied (`and` mit falschem,
     * `or` mit wahrem) und neben einem offenen Glied zählt: `Reject(POLICY_UNAVAILABLE)`.
     *
     * @spec SPEC-460 Nr. 10 b)
     * @spec SPEC-385 Nr. 6
     * @spec LH-FA-50 g) Auswertungsfehler
     */
    @Test
    fun `Typfehler neben absorbierendem und offenem Glied ist POLICY_UNAVAILABLE`() {
        val typeError = op("gt", attr("resource", "rank"), integer("1"))
        val conditions = listOf(
            op("and", op("eq", attr("resource", "name"), text("x")), typeError),
            op("or", op("eq", attr("resource", "name"), text("y")), typeError),
            op("and", op("containsItem", attr("call", "permissions"), text("p")), typeError),
        )
        val change = edit(mapOf(name("y"), "rank" to TypedValue.Text("a")), mapOf(name("y"), rank(1)))
        for (condition in conditions) assertEquals(unavailable, owned(condition).check(change, OWN), "$condition")
    }

    /**
     * E3: SPEC-460 Nr. 7 a), SPEC-385 Nr. 6, SPEC-386 Nr. 5 — `INTEGER` auf dem Rand von 64 Bit und `DECIMAL` mit 38
     * Stellen sind Werte und die Prüfung besteht; eins darüber, 39 Stellen und Division durch null sind
     * `Reject(POLICY_UNAVAILABLE)`.
     *
     * @spec SPEC-460 Nr. 7 a) Rechenergebnisse an der Grenze und Division durch null
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-386 Nr. 5
     * @spec LH-FA-50 g) Zahlengrenzen
     */
    @Test
    fun `Raender von 64 Bit und 38 Stellen im Waechter`() {
        val narrow = BigDecimal("1" + "0".repeat(35) + "1")
        val wide = BigDecimal("1" + "0".repeat(36) + "1")
        fun amount(value: BigDecimal) = "amount" to ObjectValue.Decimal(value)
        val cases = listOf(
            Triple(op("add", attr("resource", "rank"), integer("1")), rank(Long.MAX_VALUE - 1), rank(Long.MAX_VALUE)),
            Triple(op("sub", attr("resource", "rank"), integer("1")), rank(Long.MIN_VALUE + 1), rank(Long.MIN_VALUE)),
            Triple(op("add", attr("resource", "amount"), decimal("0.1")), amount(narrow), amount(wide)),
            Triple(op("div", integer("1"), attr("resource", "rank")), rank(1), rank(0)),
        )
        for ((expression, fits, exceeds) in cases) {
            val world = owned(op("ne", expression, integer("0")))
            assertEquals(allow, world.check(edit(mapOf(fits, name("a")), mapOf(fits, name("b"))), OWN), "$fits")
            assertEquals(unavailable, world.check(edit(mapOf(exceeds, name("a")), mapOf(exceeds, name("b"))), OWN),
                "$exceeds")
        }
    }

    /**
     * SPEC-386 Nr. 4 a) mit SPEC-460 Nr. 10 a) und c) — unter `isNull` ist ein Vergleich, eine Verknüpfung und
     * `containsItem` mit fehlendem `rank` wahr: Die Erlaubnis gilt mit fehlendem `rank` und nicht mit `rank` 2. Fehlt
     * `rank` erst nachher, ist die Änderung ein Vorteil; fehlt er vorher, keiner.
     *
     * @spec SPEC-386 Nr. 4 a) fehlendes Argument im Vergleich vorher und nachher
     * @spec SPEC-460 Nr. 10 a) und c) fehlendes Ergebnis unter isNull
     */
    @Test
    fun `fehlendes Ergebnis unter isNull ist im Waechter wahr`() {
        val rankIsOne = op("eq", attr("resource", "rank"), integer("1"))
        val conditions = listOf(
            op("isNull", rankIsOne),
            op("isNull", op("and", rankIsOne, ModelFixture.bool(true))),
            op("isNull", op("containsItem", attr("resource", "codes"), attr("resource", "rank"))),
        )
        val codes = "codes" to ObjectValue.IntegerList(listOf(1))
        for (condition in conditions) {
            val world = owned(condition)
            assertEquals(ownAdvantage, world.check(edit(mapOf(codes, rank(2)), mapOf(codes)), OWN), "$condition")
            assertEquals(allow, world.check(edit(mapOf(codes), mapOf(codes, rank(2))), OWN), "$condition")
        }
    }

    /**
     * SPEC-460 Nr. 7 a) im Wächter — ein gelesener `DECIMAL` mit 39 Stellen ist ein Wert: Die Erlaubnis
     * `eq(total, total)` gilt vorher und nachher, ebenso mit `max`, und die Prüfung besteht; `add` darüber ist
     * `Reject(POLICY_UNAVAILABLE)`.
     *
     * @spec SPEC-460 Nr. 7 a) gelesener Wert über 38 Stellen im Vergleich
     */
    @Test
    fun `gelesener DECIMAL ueber 38 Stellen ist im Waechter ein Wert`() {
        val total = "total" to ObjectValue.Decimal(BigDecimal("9".repeat(39)))
        val change = edit(mapOf(total, name("a")), mapOf(total, name("b")))
        val read = attr("resource", "total")
        assertEquals(allow, owned(op("eq", read, read)).check(change, OWN))
        assertEquals(allow, owned(op("eq", op("max", read, integer("0")), read)).check(change, OWN))
        assertEquals(unavailable, owned(op("eq", op("add", read, integer("0")), read)).check(change, OWN))
    }

    private val freeing = edit(mapOf(name("offen")), mapOf(name("frei")))
    private val free = op("eq", attr("resource", "name"), text("frei"))

    /**
     * E4: SPEC-388 Nr. 1 a) mit SPEC-382 Nr. 1 b) — eine andere `RuntimeException` beim Lesen durch die Sicht oder
     * durch `EffectiveRoleSource` ergibt `Reject(POLICY_UNAVAILABLE)`; `ScopeViolation` und ein `Error` erreichen den
     * Aufrufer (`TransactionFailed` prüft W12 in [RightsChangeGuardTest]).
     *
     * @spec SPEC-388 Nr. 1 a) Fehlerausgänge des Guards beim Lesen
     * @spec LH-FA-50 g) nicht auswertbare Policy
     */
    @Test
    fun `Ausnahme der Sicht oder eines Vertrags ist POLICY_UNAVAILABLE ausser ScopeViolation und Error`() {
        val world = owned(free)
        world.failure = { IllegalStateException("Sicht") }
        assertEquals(unavailable.copy(evaluations = emptyList()), world.check(freeing, OWN))
        world.failure = null
        world.roleFailure = { IllegalStateException("Rollen") }
        assertEquals(unavailable.copy(evaluations = emptyList()), world.check(freeing, OWN))
        world.roleFailure = null
        world.failure = { ScopeViolation() }
        assertThrows<ScopeViolation> { world.check(freeing, OWN) }
        world.failure = { StackOverflowError() }
        assertThrows<StackOverflowError> { world.check(freeing, OWN) }
    }

    /**
     * E5: SPEC-388 Nr. 1 a) mit SPEC-386 Nr. 3 — ein Eintrag ohne zugeordnete Identität steht neben einem mit
     * Identität; die Prüfung besteht, und allein die Position mit Identität steht in `evaluatedActorIndexes`.
     *
     * @spec SPEC-388 Nr. 1 a)
     * @spec SPEC-386 Nr. 3 keine berücksichtigte Identität bei leerer Zuordnung
     */
    @Test
    fun `Position ohne Identitaet fehlt in Allow`() {
        val nobody = ActorRecord(ISSUER, "nobody")
        assertEquals(RightsCheck.Allow(setOf(1), guardModel), owned(free).check(freeing, nobody, THIRD))
    }

    /**
     * E6: SPEC-388 Nr. 1 a) und b) — fehlt eine bestehende Referenz der Änderung in der Mandantensicht, ist das Ergebnis
     * `Reject(POLICY_UNAVAILABLE)`: ein Dokument mit Vorherbild (P5b) und das Ende einer neuen und einer entfernten
     * Beziehung (P5a), je mit einer überall unbekannten Kennung und einer, die allein der Mandant [OTHER_TENANT] führt.
     * Eine im selben Delta angelegte Einheit fehlt nicht; das Ergebnis folgt SPEC-386, hier `Allow`.
     *
     * @spec SPEC-388 Nr. 1 a)
     * @spec LH-QA-07 gleiche Abweisung für unbekannte und fremde Kennung
     */
    @Test
    fun `fehlende bestehende Referenz ist POLICY_UNAVAILABLE`() {
        val world = owned(free)
        world.others[OTHER_TENANT] = DecisionFixture.state().put("org_unit", FOREIGN).put("document", FOREIGN)
        for (missing in listOf(UNKNOWN, FOREIGN)) {
            val document = change(listOf(updated(instance("document", missing), instance("document", missing))))
            assertEquals(unavailable.copy(evaluations = emptyList()), world.check(document, OWN), "Dokument $missing")
            val linking = change(relations = listOf(added("identity_unit", IDENTITY, missing)))
            assertEquals(unavailable.copy(evaluations = emptyList()), world.check(linking, OWN), "neue Beziehung $missing")
            val unlinking = change(relations = listOf(removed("identity_unit", IDENTITY, missing)))
            assertEquals(unavailable.copy(evaluations = emptyList()), world.check(unlinking, OWN), "entfernte Beziehung $missing")
        }
        val creating = change(
            listOf(PlannedObjectChange(null, instance("org_unit", UNKNOWN), emptyMap())),
            listOf(added("identity_unit", IDENTITY, UNKNOWN)),
        )
        assertEquals(allow, world.check(creating, OWN))
    }

    /**
     * E8: Das Vorschau-Double erfasst `pendingCandidates` und liefert eine leere Werteliste. Die Auswahl nennt
     * den gelesenen berechneten Wert am erreichten Dokument, im Vorherbild des geänderten Dokuments und an der
     * Identität aus `P`.
     *
     * @spec SPEC-388 Nr. 1 d) übergebene pendingCandidates je Herkunft des Werts
     */
    @Test
    fun `Kandidaten der Vorschau nennen jedes gelesene x`() {
        val scored = rule("score", "object.read") + mapOf(
            "permission" to PERMISSION, "path" to ownerPath,
            "condition" to op("gt", attr("resource", "score"), integer("3")),
        )
        val cleared = rule("clear", "object.read") + mapOf(
            "permission" to PERMISSION, "path" to ownerPath,
            "condition" to op("eq", attr("subject", "clearance"), text("hoch")),
        )
        val world = GuardWorld(
            listOf(scored, cleared),
            DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY).put("document", REACHED),
        )
        val change = change(
            listOf(updated(document(name("a")), document(name("b")))),
            listOf(added("document_owner", REACHED, IDENTITY)),
        )
        world.check(change, OWN)
        assertEquals(
            setOf(
                CalculatedObjectAttributeRef("document", DOCUMENT, "score"),
                CalculatedObjectAttributeRef("document", REACHED, "score"),
                CalculatedObjectAttributeRef("identity", IDENTITY, "clearance"),
            ),
            world.selections.single().pendingCandidates,
        )
    }

    /**
     * E8 mit SPEC-386 Nr. 4 a) und d): Die über eine geänderte Beziehung erreichten `x` gelten je Identität, je Sicht
     * mit und ohne ruhende Beziehungen und je Weg der Regel und ihres Ziels. Erreicht der Handelnde [OWN] nach dem
     * Dritten [THIRD], erreicht die Bestätigung einer ruhenden Beziehung das Dokument allein in der Sicht ohne ruhende
     * und erreicht die neue Zuordnung zur Einheit allein den Weg des Ziels, ist die Erlaubnis jeweils ein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 a) und d)
     */
    @Test
    fun `erreichte x gelten je Identitaet Sicht und Weg`() {
        val reachedFree = DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY)
            .put("document", REACHED, name("frei"))
        val byPerson = GuardWorld(listOf(freeRule), reachedFree)
        val linking = change(relations = listOf(added("document_owner", REACHED, IDENTITY)))
        assertEquals(ownAdvantage, byPerson.check(linking, THIRD, OWN), "je Identität")

        val dormant = DecisionFixture.state().put("document", REACHED, name("frei"))
            .link("document_owner", REACHED, IDENTITY, dormant = true)
        val confirming = change(relations = listOf(
            PlannedRelationChange(RelationRef("document_owner", REACHED, IDENTITY), RelationState(true), RelationState(false)),
        ))
        assertEquals(ownAdvantage, GuardWorld(listOf(freeRule), dormant).check(confirming, OWN), "je Sicht")

        val relate = rule("relate", "relation.create") + mapOf(
            "permission" to PERMISSION, "path" to ownerPath, "relationTypes" to listOf("document_unit"),
            "target" to mapOf("path" to listOf(step("identity_unit", "REVERSE"))),
        )
        val targeted = GuardWorld(listOf(relate), DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY))
        val joining = change(relations = listOf(added("identity_unit", IDENTITY, UNIT)))
        assertEquals(ownAdvantage, targeted.check(joining, OWN), "je Weg des Ziels")
    }

    private val freeRule = rule("r", "object.read") +
        mapOf("permission" to PERMISSION, "path" to ownerPath, "condition" to free)

    private companion object {
        val UNKNOWN: UUID = UUID.fromString("00000000-0000-4000-8000-0000000000f1")
        val FOREIGN: UUID = UUID.fromString("00000000-0000-4000-8000-0000000000f2")
        val REACHED: UUID = UUID.fromString("00000000-0000-4000-8000-0000000000f3")
    }
}
