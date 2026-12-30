package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AssignmentState
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.IdentityPersonChange
import io.github.pt9912.openiam.blf.api.PlannedAssignmentChange
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRecordChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PlannedRoleChange
import io.github.pt9912.openiam.blf.api.PrincipalIdentityChange
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.RecordLinks
import io.github.pt9912.openiam.blf.api.RecordState
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RightsAccessException
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleState
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.AT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.tx
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.document
import io.github.pt9912.openiam.blf.policy.GuardFixture.instance
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.OWN
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.THIRD
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.assignment
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Vertrag des Wächters gegen Änderungen zu eigenen Gunsten über `RightsChangeGuard.open` und `check` (SPEC-388 Nr. 1
 * a)): Ergebnis und Code nach SPEC-386 Nr. 5, Positionen der geprüften Einträge, Handle, Geltungsraum, Sperre nach
 * SPEC-386 Nr. 6, das Beenden von Zuweisungen nach SPEC-386 Nr. 7 b) und `POLICY_CHANGE_CHECK_EFFORT` (SPEC-392);
 * [LH-FA-50] g) und h), [LH-QA-07].
 *
 * Die Regel der Fälle erlaubt `object.read` an einem Dokument mit `name` gleich `frei` der Identität, die es über
 * `document_owner` hält und `doc.read` trägt. Die Identität des Handelnden [OWN] hält das Dokument, die des Dritten
 * [THIRD] nicht.
 */
class RightsChangeGuardTest {
    private val ownerPath = listOf(step("document_owner"))
    private val allowFree = rule("allow_free", "object.read") + mapOf(
        "permission" to PERMISSION, "path" to ownerPath,
        "condition" to op("eq", attr("resource", "name"), text("frei")),
    )

    private fun world(vararg rules: Map<String, Any> = arrayOf(allowFree)) =
        GuardWorld(rules.toList(), DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY))

    /** Das Dokument wechselt `name` von `offen` auf `frei`: Die Erlaubnis wird für die haltende Identität möglich. */
    private val freeing = change(listOf(updated(document("name" to value("offen")), document("name" to value("frei")))))

    private fun value(text: String) = TypedValue.Text(text)

    /**
     * W1: SPEC-386 Nr. 3 bis 5 — die eigene Person gewinnt eine Erlaubnis, die Änderung ist abgewiesen.
     *
     * @spec SPEC-386 Nr. 4 und 5 Abweisung beim Gewinn einer Erlaubnis für die zugeordnete Identität
     * @spec LH-FA-50 h) Abweisung eines Vorteils
     */
    @Test
    fun `Aenderung zu Gunsten der eigenen Person ist OWN_ADVANTAGE_REJECTED`() {
        assertEquals(RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel), world().check(freeing, OWN))
    }

    /**
     * W2: SPEC-386 Nr. 3 und SPEC-388 Nr. 1 a) — dieselbe Änderung durch einen Dritten besteht, und seine Position ist
     * geprüft.
     *
     * @spec SPEC-386 Nr. 3 Vergleich für die dem Dritten zugeordnete Identität
     * @spec SPEC-388 Nr. 1 a)
     */
    @Test
    fun `dieselbe Aenderung durch einen Dritten besteht mit seiner Position`() {
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world().check(freeing, THIRD))
    }

    /**
     * W3: SPEC-388 Nr. 1 a) — zwei gleiche Einträge bleiben als zwei Positionen unterscheidbar; neben einem Dritten
     * weist der Eintrag der eigenen Person die ganze Änderung ab.
     *
     * @spec SPEC-388 Nr. 1 a)
     */
    @Test
    fun `gleiche Eintraege bleiben unterscheidbar und ein eigener Eintrag weist ab`() {
        assertEquals(RightsCheck.Allow(setOf(0, 1), guardModel), world().check(freeing, THIRD, THIRD))
        assertEquals(RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel), world().check(freeing, THIRD, OWN))
    }

    /**
     * W4: SPEC-386 Nr. 1 und SPEC-388 Nr. 1 a) — ohne aktives Modell ist nichts rechterelevant, die Menge leer.
     *
     * @spec SPEC-386 Nr. 1
     * @spec SPEC-388 Nr. 1 a)
     */
    @Test
    fun `ohne aktives Modell besteht die Aenderung mit leerer Menge`() {
        val world = GuardWorld(null, DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY))
        assertEquals(RightsCheck.Allow(emptySet(), emptyList()), world.check(freeing, OWN))
    }

    /**
     * W5: SPEC-388 Nr. 1 a) — ein Handle einer anderen Instanz, auch einer anderen Umsetzung, einer anderen
     * Transaktion desselben Mandanten und ein zweites Mal genutztes Handle weist der Wächter mit
     * `IllegalArgumentException` ohne Kennungen ab, ohne auf Identitäten, Rollen oder Vorschau zuzugreifen.
     *
     * @spec SPEC-388 Nr. 1 a)
     */
    @Test
    fun `fremdes oder verbrauchtes Handle ist IllegalArgumentException vor dem Datenzugriff`() {
        val world = world()
        val guard = world.guard()
        val tx = tx()
        val foreign = world.guard().open(tx, TENANT)
        val before = world.reads
        withoutIds<IllegalArgumentException>(freeing, listOf(OWN)) { c, a -> guard.check(tx, foreign, c, a) }
        val alien = object : RightsChangeHandle {}
        withoutIds<IllegalArgumentException>(freeing, listOf(OWN)) { c, a -> guard.check(tx, alien, c, a) }
        val other = guard.open(tx(), TENANT)
        withoutIds<IllegalArgumentException>(freeing, listOf(OWN)) { c, a -> guard.check(tx, other, c, a) }
        assertEquals(before + 1, world.reads, "allein die Sicht von open")
        val handle = guard.open(tx, TENANT)
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), guard.check(tx, handle, freeing, listOf(THIRD)))
        val used = world.reads
        withoutIds<IllegalArgumentException>(freeing, listOf(THIRD)) { c, a -> guard.check(tx, handle, c, a) }
        assertEquals(used, world.reads)
    }

    /**
     * Dieselbe Kennung zweimal und ein Eintrag ohne Seite sind je Art des Deltas, für Objekte, Beziehungen, Rollen,
     * Zuweisungen und Vermerke, mit und ohne aktives Modell `IllegalArgumentException` ohne Kennungen, ohne Zugriff
     * nach `open` und ohne `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-388 Nr. 1 a) Form der Änderung vor dem Datenzugriff
     */
    @Test
    fun `doppelte Kennung und Eintrag ohne Seite sind je Art IllegalArgumentException vor dem Datenzugriff`() {
        val created = PlannedObjectChange(null, instance("document", DOCUMENT), emptyMap())
        val owning = PlannedRelationChange(RelationRef("document_owner", DOCUMENT, OTHER_IDENTITY), null,
            RelationState(dormant = false))
        val role = PlannedRoleChange("rolle", null, RoleState(setOf("x"), emptyList()))
        val assignment = PlannedAssignmentChange("zuweisung", null,
            AssignmentState(OTHER_IDENTITY, "rolle", from, null, ended = false))
        val record = PlannedRecordChange(RecordKind.ASSIGNMENT, "vermerk", null, RecordState(emptyMap(), RecordLinks()))
        val base = change()
        val malformed = mapOf(
            "Objekt doppelt" to change(objects = listOf(created, created)),
            "Objekt ohne Seite" to change(objects = listOf(PlannedObjectChange(null, null, emptyMap()))),
            "Beziehung doppelt" to change(relations = listOf(owning, owning)),
            "Beziehung ohne Seite" to change(relations = listOf(owning.copy(after = null))),
            "Rolle doppelt" to base.copy(roles = listOf(role, role)),
            "Rolle ohne Seite" to base.copy(roles = listOf(role.copy(after = null))),
            "Zuweisung doppelt" to change(assignments = listOf(assignment, assignment)),
            "Zuweisung ohne Seite" to change(assignments = listOf(assignment.copy(after = null))),
            "Vermerk doppelt" to base.copy(records = listOf(record, record)),
            "Vermerk ohne Seite" to base.copy(records = listOf(record.copy(after = null))),
        )
        for (world in listOf(world(), GuardWorld(null, DecisionFixture.state()))) {
            for ((name, delta) in malformed) {
                val guard = world.guard()
                val tx = tx()
                val handle = guard.open(tx, TENANT)
                val opened = world.reads
                withoutIds<IllegalArgumentException>(delta, listOf(THIRD)) { c, a -> guard.check(tx, handle, c, a) }
                assertEquals(opened, world.reads, name)
            }
        }
    }

    /**
     * W6: SPEC-388 Nr. 1 — `open` und `check` in der Transaktion eines anderen Mandanten und ein Objekt eines anderen
     * Mandanten im Delta, vorher oder allein nachher, sind `ScopeViolation` ohne Kennungen, ohne Sperre und ohne
     * Zugriff auf die Daten.
     *
     * @spec SPEC-388 Nr. 1 und Nr. 1 a)
     * @spec LH-QA-07 Abwehr mandantenfremder Deltas
     */
    @Test
    fun `fremder Mandant ist ScopeViolation vor dem Datenzugriff`() {
        val world = world()
        val guard = world.guard()
        withoutIds<ScopeViolation>(freeing, listOf(OWN, THIRD)) { _, _ -> guard.open(tx(OTHER_TENANT), TENANT) }
        assertEquals(0, world.reads)
        assertEquals(emptyList<Any>(), world.locks)
        val tx = tx()
        val handle = guard.open(tx, TENANT)
        val opened = world.reads
        withoutIds<ScopeViolation>(freeing, listOf(OWN)) { c, a -> guard.check(tx(OTHER_TENANT), handle, c, a) }
        val foreign = instance("document", DOCUMENT, "name" to value("offen"), tenant = OTHER_TENANT)
        val crossing = change(listOf(updated(foreign, foreign.copy(properties = mapOf("name" to value("frei"))))))
        val second = guard.open(tx, TENANT)
        withoutIds<ScopeViolation>(crossing, listOf(OWN)) { c, a -> guard.check(tx, second, c, a) }
        val moving = change(listOf(updated(document("name" to value("offen")), foreign)))
        val third = guard.open(tx, TENANT)
        withoutIds<ScopeViolation>(moving, listOf(OWN)) { c, a -> guard.check(tx, third, c, a) }
        assertEquals(opened + 2, world.reads, "allein die Sichten des zweiten und dritten open")
    }

    /**
     * W7: SPEC-386 Nr. 6 — die Prüfung nimmt den Zähler der Zuordnungen des Mandanten in ihrer Transaktion.
     *
     * @spec SPEC-386 Nr. 6 Zähler der Zuordnungen
     */
    @Test
    fun `open nimmt den Zaehler der Zuordnungen des Mandanten`() {
        val world = world()
        val tx = tx()
        world.guard().open(tx, TENANT)
        assertEquals(listOf(tx to TENANT), world.locks)
    }

    /**
     * W8: SPEC-386 Nr. 5 — braucht die Prüfung mehr als die Grenze, ist das Ergebnis `POLICY_LIMIT_EXCEEDED`.
     *
     * @spec SPEC-386 Nr. 5
     * @spec LH-FA-50 g) Aufwandgrenze
     */
    @Test
    fun `Pruefung ueber der Grenze ist POLICY_LIMIT_EXCEEDED`() {
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, guardModel), world().check(freeing, OWN, limit = 0))
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, guardModel), world().check(freeing, THIRD, limit = 0))
    }

    private val secret = "doc.secret"
    private val prohibitSecret = rule("deny_secret", "object.read", effect = "PROHIBITION") + ("permission" to secret)
    private val from = Instant.parse("2026-01-01T00:00:00Z")

    private fun ending(identity: java.util.UUID) = change(
        context = RightsCheckContext.PROCESSING,
        assignments = listOf(
            PlannedAssignmentChange(
                "a1", AssignmentState(identity, "role", from, null, false),
                AssignmentState(identity, "role", from, null, true),
            ),
        ),
    )

    /**
     * W9: SPEC-386 Nr. 7 b) — beendet die Verarbeitung eine Zuweisung einer Identität aus `P`, wirkt es zu Gunsten,
     * wenn dadurch ein Name entfällt, den ein Verbot nennt. Dieselbe Änderung an der Identität eines anderen und das
     * Ende eines Namens ohne Verbot bestehen.
     *
     * @spec SPEC-386 Nr. 7 b)
     * @spec LH-FA-50 h) Vorteil durch Beenden einer Zuweisung
     */
    @Test
    fun `Beenden einer Zuweisung mit dem Namen eines Verbots weist allein an der eigenen Identitaet ab`() {
        val world = world(allowFree, prohibitSecret)
        world.assignments[IDENTITY] = listOf(assignment(secret, id = "a1"))
        world.assignments[OTHER_IDENTITY] = listOf(assignment(secret, id = "a1"))
        assertEquals(RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel), world.check(ending(IDENTITY), OWN))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world.check(ending(IDENTITY), THIRD))
        world.assignments[IDENTITY] = listOf(assignment(PERMISSION, id = "a1"))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world.check(ending(IDENTITY), OWN))
    }

    /**
     * SPEC-388 Nr. 1 a): Wirft die Sperre der Zuweisungen oder das Bilden der Mandantensicht in `open` eine Ausnahme,
     * ist das `POLICY_UNAVAILABLE` ohne fremden Code und ohne Stand: eine `RejectedModelLoad`, `OWN_ADVANTAGE_REJECTED`
     * und eine `IllegalStateException`. `TransactionFailed` und `ScopeViolation` erreichen den Aufrufer unverändert.
     *
     * @spec SPEC-388 Nr. 1 a) Ausnahme der Sicht oder der übrigen Verträge ist POLICY_UNAVAILABLE
     */
    @Test
    fun `Ausnahme beim Bilden der Sicht ist POLICY_UNAVAILABLE ohne Stand`() {
        val foreign = RejectedModelLoad(RejectedStand("fremd", "9", "sha256:" + "1".repeat(64)),
            ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        val failures = listOf(foreign, BlfException(ErrorCode.OWN_ADVANTAGE_REJECTED), IllegalStateException("Sicht"))
        val hooks = listOf<(GuardWorld, () -> Throwable) -> Unit>(
            { world, failure -> world.viewFailure = failure }, { world, failure -> world.lockFailure = failure },
        )
        for ((index, hook) in hooks.withIndex()) {
            for (failure in failures) {
                val world = world().also { hook(it, { failure }) }
                val thrown = assertThrows<BlfException> { world.guard().open(tx(), TENANT) }
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, thrown.code, "$index $failure")
                assertTrue(thrown !is RejectedModelLoad, "$index $failure")
            }
            for (passing in listOf(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE), ScopeViolation())) {
                val world = world().also { hook(it, { passing }) }
                assertSame(passing, assertThrows<RuntimeException> { world.guard().open(tx(), TENANT) }, "$index")
            }
        }
    }

    /**
     * W13: SPEC-386 Nr. 3 und 7 b) — `P` umfasst die Identitäten vor oder nach der Änderung: Eine Identität, die der
     * Person allein vorher zugeordnet ist, zählt beim Beenden einer Zuweisung wie eine bestehende.
     *
     * @spec SPEC-386 Nr. 3 und 7 b)
     */
    @Test
    fun `Beenden zaehlt auch fuer eine Identitaet allein vor der Aenderung`() {
        val world = world(allowFree, prohibitSecret)
        world.assignments[IDENTITY] = listOf(assignment(secret, id = "a1"))
        world.identities[OWN] = emptySet()
        world.identitiesBefore[OWN] = setOf(IDENTITY)
        assertEquals(RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel), world.check(ending(IDENTITY), OWN))
    }

    /** @spec SPEC-388 Nr. 1 a) Beenden ohne aktives Modell oder ohne Identität vor und nach der Änderung */
    @Test
    fun `beim Beenden nennt der Vergleich nur das angewandte Modell`() {
        val noIdentity = world().apply { identities[OWN] = emptySet() }
        for (case in listOf(GuardWorld(null), noIdentity)) {
            assertEquals(RightsCheck.Allow(emptySet(), emptyList()), case.check(ending(IDENTITY), OWN))
        }
        val failing = world().apply { roleFailure = { IllegalStateException("Rollen") } }
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, guardModel), failing.check(ending(IDENTITY), OWN))
    }

    /**
     * W14: SPEC-386 Nr. 7 — für das Entfallen eines Namens zählen allein Zuweisungen: Eine offene Anfrage `ASSIGN`
     * mit dem Namen des Verbots hält ihn beim Beenden der Zuweisung nicht.
     *
     * @spec SPEC-386 Nr. 7
     */
    @Test
    fun `eine offene Anfrage haelt den Namen beim Beenden nicht`() {
        val world = world(allowFree, prohibitSecret)
        world.assignments[IDENTITY] = listOf(
            assignment(secret, id = "a1"),
            RoleAssignmentCandidate.OpenAssignRequest("request", "role", setOf(secret), null, null),
        )
        assertEquals(RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel), world.check(ending(IDENTITY), OWN))
    }

    /**
     * W15: SPEC-386 Nr. 3 — ein Principal ohne zugeordnete Identität hat keine: Dieselbe Änderung, die für die eigene
     * Identität ein Vorteil ist, weist der Guard für einen Eintrag ohne Identität vorher und nachher nicht ab. Welche
     * Positionen `Allow` dabei nennt, prüft der Fall nicht.
     *
     * @spec SPEC-386 Nr. 3 ausbleibender Vorteil bei vom Double leer gelieferter Zuordnung
     */
    @Test
    fun `ein Principal ohne Identitaet hat keinen Vorteil`() {
        val world = world()
        world.identities[OWN] = emptySet()
        assertTrue(world.check(freeing, OWN) is RightsCheck.Allow)
    }

    /**
     * W16: SPEC-388 Nr. 1 b) und SPEC-386 Nr. 4 — das Zurückschreiben berechneter Werte wird wie ein Befehl
     * verglichen: Steigt `score` am Dokument der eigenen Identität über 3, ist es ein Vorteil; sinkt er, keiner.
     *
     * @spec SPEC-388 Nr. 1 b) Auswertung eines geplanten Deltas mit RECALCULATION_WRITE
     * @spec SPEC-386 Nr. 4
     */
    @Test
    fun `Zurueckschreiben eines berechneten Werts zu Gunsten weist ab`() {
        val scored = rule("allow_score", "object.read") + mapOf(
            "permission" to PERMISSION, "path" to ownerPath,
            "condition" to op("gt", attr("resource", "score"), integer("3")),
        )
        fun writing(from: Long, to: Long) = change(
            listOf(updated(document("score" to TypedValue.Integer(from)), document("score" to TypedValue.Integer(to)))),
            context = RightsCheckContext.RECALCULATION_WRITE,
        )
        assertEquals(RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel), world(scored).check(writing(1, 5), OWN))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world(scored).check(writing(5, 1), OWN))
    }

    /**
     * W11: SPEC-392 — ohne Angabe ist die Grenze `POLICY_CHANGE_CHECK_EFFORT` 100000. Beobachtet über den Rest, den die
     * Vorschau erhält: Er ist die Grenze minus den Verbrauch davor (SPEC-388 Nr. 1 d)), dieser hängt nicht von der
     * Grenze ab.
     *
     * @spec SPEC-392 POLICY_CHANGE_CHECK_EFFORT
     * @spec SPEC-388 Nr. 1 d)
     */
    @Test
    fun `ohne Angabe ist die Grenze POLICY_CHANGE_CHECK_EFFORT`() {
        val scored = rule("allow_score", "object.read") + mapOf(
            "permission" to PERMISSION, "path" to ownerPath,
            "condition" to op("gt", attr("resource", "score"), integer("3")),
        )
        val world = world(scored)
        world.check(freeing, OWN)
        world.check(freeing, OWN, limit = 500)
        val (default, bounded) = world.selections.map { it.remainingEffort }
        assertEquals(100_000L - 500L, default - bounded)
        assertTrue(bounded in 0..500)
    }

    /**
     * W12: SPEC-388 und SPEC-441 Nr. 2 — scheitert die umschließende Transaktion beim Lesen durch die Sicht, erreicht
     * `TransactionFailed` den Aufrufer; der Wächter macht daraus kein Ergebnis.
     *
     * @spec SPEC-388 Nr. 1 Ausnahme aus der Transaktion
     * @spec SPEC-441 Nr. 2 Durchreichen von TransactionFailed
     */
    @Test
    fun `TransactionFailed beim Lesen erreicht den Aufrufer`() {
        val world = world()
        val guard = world.guard()
        val tx = tx()
        val handle = guard.open(tx, TENANT)
        world.failure = { TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) }
        val failed = assertThrows<TransactionFailed> { guard.check(tx, handle, freeing, listOf(OWN)) }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, failed.kind)
    }

    /**
     * W13: SPEC-388 Nr. 1 a) — eine Ausnahme beim Lesen durch die Mandantensicht oder durch einen übrigen Vertrag
     * (`EffectiveRoleSource.unended`) ist `POLICY_UNAVAILABLE`, auch eine `BlfException` mit `POLICY_LIMIT_EXCEEDED`
     * oder `OWN_ADVANTAGE_REJECTED`. Diese Codes kommen allein aus der eigenen Grenze und dem eigenen Vergleich.
     *
     * @spec SPEC-388 Nr. 1 a) Ausnahme der Sicht oder der übrigen Verträge ist POLICY_UNAVAILABLE
     * @spec LH-FA-50 g) sicherer Fehler statt Erlaubnis
     */
    @Test
    fun `Grenz- und Vorteilscode aus Sicht oder Rollen ist POLICY_UNAVAILABLE`() {
        val unavailable = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList())
        for (code in listOf(ErrorCode.POLICY_LIMIT_EXCEEDED, ErrorCode.OWN_ADVANTAGE_REJECTED)) {
            val viewFailing = world().apply { failure = { BlfException(code) } }
            assertEquals(unavailable, viewFailing.check(freeing, THIRD), "Sicht $code")
            val rolesFailing = world().apply { roleFailure = { BlfException(code) } }
            assertEquals(unavailable, rolesFailing.check(freeing, THIRD), "Rollen $code")
        }
    }

    /**
     * SPEC-386 Nr. 7 b) und SPEC-388 Nr. 1 a): Im Kontext `PROCESSING` ist das Verlängern einer Zuweisung kein
     * Beenden und damit `POLICY_UNAVAILABLE`; das Beenden derselben Zuweisung an der eigenen Identität, deren Rolle
     * allein einen Namen ohne Verbot trägt, besteht mit der Position des Handelnden.
     *
     * @spec SPEC-386 Nr. 7 b) Abgrenzung einer Verlängerung gegenüber dem Beenden
     */
    @Test
    fun `im Kontext PROCESSING ist das Verlaengern einer Zuweisung mit erlaubtem Berechtigungsnamen kein Beenden`() {
        val world = world(allowFree, prohibitSecret)
        world.assignments[IDENTITY] = listOf(assignment(PERMISSION, id = "verlaengern"))
        val before = AssignmentState(IDENTITY, "role", from, from.plus(Duration.ofDays(1)), ended = false)
        val longer = before.copy(validTo = from.plus(Duration.ofDays(30)))
        fun planned(after: AssignmentState) = change(
            context = RightsCheckContext.PROCESSING,
            assignments = listOf(PlannedAssignmentChange("verlaengern", before, after)),
        )
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList()), world.check(planned(longer), OWN))
        val ending = planned(before.copy(ended = true))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world.check(ending, OWN), "Beenden allein")
    }

    /**
     * Die Probe mit `PROCESSING` besteht beim reinen Beenden mit leerer Menge geprüfter Handelnder. Mit weiteren
     * Delta-Bestandteilen oder einer schon beendeten Zuweisung gibt der Guard `POLICY_UNAVAILABLE` zurück.
     */
    @Test
    fun `im Kontext PROCESSING laesst der Rechtevergleich allein das Beenden zu`() {
        val world = world(allowFree, prohibitSecret)
        val identity = UUID.randomUUID()
        val before = AssignmentState(identity, "role", from, null, ended = false)
        val end = PlannedAssignmentChange("beenden", before, before.copy(ended = true))
        val relation = RelationRef("document_owner", DOCUMENT, identity)
        val base = RightsChange(
            AT, RightsCheckContext.PROCESSING, false, PlannedChange(emptyList(), emptyList()), emptyList(), listOf(end),
            emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null,
        )
        assertEquals(RightsCheck.Allow(emptySet(), emptyList()), world.check(base))

        val variants = mapOf(
            "Relation" to base.copy(planned = PlannedChange(emptyList(),
                listOf(PlannedRelationChange(relation, null, RelationState(dormant = false))))),
            "Objekt" to base.copy(planned = PlannedChange(
                listOf(PlannedObjectChange(null, instance("identity", identity), emptyMap())), emptyList())),
            "Rolle" to base.copy(roles = listOf(PlannedRoleChange("rolle", null, RoleState(setOf("x"), emptyList())))),
            "Vermerk" to base.copy(records = listOf(PlannedRecordChange(RecordKind.ASSIGNMENT, "vermerk", null,
                RecordState(emptyMap(), RecordLinks())))),
            "neue Zuweisung" to base.copy(assignments = listOf(end, PlannedAssignmentChange("neu", null, before))),
            "Zuordnung" to base.copy(identityMembership = IdentityMembershipChange(
                listOf(IdentityPersonChange(identity, null, GuardWorld.PERSON)), emptyList())),
            "Principal-Zuordnung" to base.copy(identityMembership = IdentityMembershipChange(emptyList(),
                listOf(PrincipalIdentityChange(Actor(OWN.issuer, "dritter"), null, identity)))),
            "schon beendet" to base.copy(assignments = listOf(
                PlannedAssignmentChange("beendet", before.copy(ended = true), before.copy(ended = true)))),
            "Anfrage" to base.copy(excludedRequestId = "anfrage"),
            "Ausnahme" to base.copy(accessException = RightsAccessException(identity, relation, emptySet())),
        )
        for ((name, change) in variants) {
            assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList()), world.check(change), name)
        }
    }

    /**
     * Im Kontext `PROCESSING` vergleicht der Guard eine neue Beziehung ohne Zuweisung wie einen Befehl: Hält die
     * Identität des Urhebers [OWN] danach das freie Dokument über `document_owner`, ist es ein Vorteil; mit dem Dritten
     * als Urheber besteht dieselbe Beziehung mit seiner Position.
     *
     * @spec SPEC-388 Nr. 1 b) Kontext der Verarbeitung mit Beziehungsdelta
     * @spec SPEC-386 Nr. 4 d) neue Beziehung zu einer Identität des Urhebers
     */
    @Test
    fun `im Kontext PROCESSING vergleicht der Guard eine neue Beziehung wie einen Befehl`() {
        val free = DecisionFixture.state().put("document", DOCUMENT, "name" to value("frei"))
        val world = GuardWorld(listOf(allowFree), free)
        val owning = change(
            relations = listOf(PlannedRelationChange(RelationRef("document_owner", DOCUMENT, IDENTITY), null,
                RelationState(dormant = false))),
            context = RightsCheckContext.PROCESSING,
        )
        assertEquals(RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel), world.check(owning, OWN))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world.check(owning, THIRD))
    }

    /**
     * [call] wirft [T] mit einem Text ohne eine Kennung aus der Eingabe von `open` und `check` (SPEC-388 Nr. 1,
     * Nr. 1 a)): ohne die Mandanten beider Transaktionen, Issuer, `principalId`, Identität und Person jedes
     * Handelnden, Kennung, Typ und Mandant jedes Objekts und Art und Enden jeder Relation im Delta und ohne eine
     * Zeichenfolge in der Form einer UUID.
     */
    private inline fun <reified T : Throwable> withoutIds(
        change: RightsChange, actors: List<ActorRecord>, call: (RightsChange, List<ActorRecord>) -> Unit,
    ) {
        val failure = assertThrows<T> { call(change, actors) }
        val objects = change.planned.objects.flatMap { listOfNotNull(it.before, it.after) }
        val ids = listOf(TENANT.value, OTHER_TENANT.value) +
            actors.flatMap { listOfNotNull(it.issuer, it.principalId, it.identityId, it.personId).map(Any::toString) } +
            objects.flatMap { listOf(it.id.toString(), it.typeId, it.tenantId.value) } +
            change.planned.relations.flatMap {
                listOf(it.relation.relationTypeId, it.relation.sourceId.toString(), it.relation.targetId.toString())
            }
        val text = failure.toString()
        assertTrue(ids.none { it in text } && !UUID_TEXT.containsMatchIn(text), text)
    }

    private companion object {
        val UUID_TEXT = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}")
    }
}
