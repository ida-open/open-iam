package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

/** Zielvorgabe allein der Entzüge für jeden Sollzustand eines Objekts mit Lebenszyklus. */
class RevocationsTest {
    private val mapping = TargetMapping(
        scope = mapOf("realm" to listOf("ziel")),
        objects = listOf(ObjectMapping("identity", "user", AccountRule(AccountRule.Mode.ENTITLED), Correlation("username", "email"))),
        entitlements = emptyList(),
        positiveList = listOf(TargetGrant("REALM_ROLE", "viewer")),
    )
    private val held = ObservedObject(
        externalId = "u-1",
        matchValue = TypedValue.Text("ada@example.org"),
        foundBy = FoundBy.EXTERNAL_ID,
        state = TargetObjectState.ACTIVE,
        assignments = listOf(TargetGrant("REALM_ROLE", "viewer")),
        differences = emptyList(),
    )

    private val equal: GrantEquality = { a, b -> a == b }

    private fun desired(state: TargetObjectState?, vararg roles: String) =
        TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), state = state, assignments = roles.map { TargetGrant("REALM_ROLE", it) })

    /**
     * @spec SPEC-137 Nr. 11 a)
     */
    @Test
    fun `DISABLED bleibt, ACTIVE und ein fehlender Zustand ergeben keinen`() {
        assertEquals(TargetObjectState.DISABLED, Revocations.goal(desired(TargetObjectState.DISABLED), held, mapping, equal).state)
        assertNull(Revocations.goal(desired(TargetObjectState.ACTIVE), held, mapping, equal).state)
        assertNull(Revocations.goal(desired(null), held, mapping, equal).state)
    }

    /**
     * @spec SPEC-137 Nr. 11 a)
     */
    @Test
    fun `DELETED allein, wenn die Abbildung Löschen zulässt`() {
        assertNull(Revocations.goal(desired(TargetObjectState.DELETED), held, mapping, equal).state)
        assertEquals(TargetObjectState.DELETED, Revocations.goal(desired(TargetObjectState.DELETED), held, mapping.copy(allowDelete = true), equal).state)
    }

    /**
     * @spec SPEC-137 Nr. 11 a)
     */
    @Test
    fun `Zuordnungen allein, die das Objekt trägt, ohne Angabe bleibt es ohne`() {
        assertEquals(listOf(TargetGrant("REALM_ROLE", "viewer")), Revocations.goal(desired(null, "viewer", "admin", "editor"), held, mapping, equal).assignments)
        assertNull(Revocations.goal(desired(null).copy(assignments = null), held, mapping, equal).assignments)
    }

    /**
     * @spec SPEC-137 Nr. 11 a)
     * @spec SPEC-138 Nr. 7
     */
    @Test
    fun `Zuordnungen gleichen Namens in anderer Art oder für anderen Client sind andere`() {
        val client = TargetGrant("CLIENT_ROLE", "viewer", "app")
        val observed = held.copy(assignments = listOf(client, TargetGrant("GROUP", "/viewer")))
        val goal = Revocations.goal(desired(null, "viewer").copy(assignments = listOf(TargetGrant("REALM_ROLE", "viewer"), TargetGrant("CLIENT_ROLE", "viewer", "anderer"))), observed, mapping, equal)
        assertEquals(emptyList<TargetGrant>(), goal.assignments)
        assertEquals(listOf(client), Revocations.goal(desired(null).copy(assignments = listOf(client)), observed, mapping, equal).assignments)
    }

    /**
     * @spec SPEC-137 Nr. 11 a)
     */
    @Test
    fun `ein Gruppenpfad in anderer Schreibweise ist eine andere Zuordnung`() {
        val observed = held.copy(assignments = listOf(TargetGrant("GROUP", "/Team/A")))
        val goal = Revocations.goal(desired(null).copy(assignments = listOf(TargetGrant("GROUP", "/team/a"))), observed, mapping, equal)
        assertEquals(emptyList<TargetGrant>(), goal.assignments)
    }

    @Test
    fun `die Zielvorgabe übernimmt Subjekt, Klasse, Abgleichsmerkmal und Kennung, und TargetObject hat acht Felder`() {
        val desired = desired(TargetObjectState.DISABLED, "viewer").copy(externalId = "u-1")
        val goal = Revocations.goal(desired, held, mapping, equal)
        assertEquals(listOf(desired.subjectId, desired.objectClass, desired.matchValue, desired.externalId), listOf(goal.subjectId, goal.objectClass, goal.matchValue, goal.externalId))
        val fields = TargetObject::class.java.methods.map { it.name }.filter { Regex("component[0-9]+").matches(it) }
        assertEquals(8, fields.size, "ein neues Feld von TargetObject entscheidet Revocations.goal ausdrücklich")
        assertEquals(emptyList<CreationProof>(), goal.creation, "den Nachweis der Anlage setzt der Aufrufer je Versuch")
        val pending = Revocations.goal(desired.copy(activationPending = true), held, mapping, equal)
        assertNull(pending.activationPending, "das ausstehende Aktivieren setzt der Aufrufer je Versuch")
    }

    /**
     * @spec SPEC-137 Nr. 11 a)
     */
    @Test
    fun `ein Entzug steht aus bei einer zu entziehenden Zuordnung oder einem anderen Zustand`() {
        val revoke = held.copy(differences = listOf(Difference(DifferenceKind.REVOKE, "viewer")))
        assertTrue(Revocations.pending(desired(null), revoke))
        assertTrue(Revocations.pending(desired(TargetObjectState.DISABLED), held))
        assertFalse(Revocations.pending(desired(TargetObjectState.DISABLED), held.copy(state = TargetObjectState.DISABLED)))
        assertFalse(Revocations.pending(desired(null), held.copy(differences = listOf(Difference(DifferenceKind.ASSIGN, "editor")))))
    }

    /**
     * @spec SPEC-137 Nr. 11 c) (3) allein die Hälfte: ein Wegfall aus einem Feld zählt als ausstehender Entzug
     */
    @Test
    fun `Grenze - ein Wert, der aus einem Feld fällt, ist ein Entzug nach outstanding, nicht nach pending`() {
        val shown = showing(Difference(DifferenceKind.ATTRIBUTE, "groups", old = listOf(TypedValue.Text("a"), TypedValue.Text("b")), new = listOf(TypedValue.Text("a"))))
        assertEquals(1, Revocations.outstanding(shown, emptyList(), equal).size)
        assertFalse(Revocations.pending(desired(null), shown), "die Vorgabe der Entzüge trägt keine Felder, ein apply sendet ihn nicht")
    }

    private fun showing(vararg differences: Difference) = held.copy(differences = differences.toList())

    /**
     * Die Entzüge, die das Lesen noch zeigt und das Ziel nicht abwies: Art und Name entscheiden.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     */
    @Test
    fun `ein sichtbarer Entzug, den das Ziel nicht abwies, steht aus, ein abgewiesener nicht`() {
        val observed = showing(Difference(DifferenceKind.REVOKE, "editor"), Difference(DifferenceKind.REVOKE, "viewer"))

        assertEquals(
            listOf(Difference(DifferenceKind.REVOKE, "viewer")),
            Revocations.outstanding(observed, listOf(RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS")), equal),
        )
        assertEquals(observed.differences, Revocations.outstanding(observed, emptyList(), equal), "die leere Liste weist keinen ab")
    }

    /**
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-138 Nr. 7
     */
    @Test
    fun `die Abweisung gilt für Art und Name, nicht für den Namen allein`() {
        val observed = showing(Difference(DifferenceKind.REVOKE, "enabled"), Difference(DifferenceKind.DEACTIVATE, "enabled"))

        assertEquals(
            listOf(Difference(DifferenceKind.REVOKE, "enabled")),
            Revocations.outstanding(observed, listOf(RejectedRevocation(DifferenceKind.DEACTIVATE, "enabled", "INSUFFICIENT_RIGHTS")), equal),
        )
    }

    /**
     * @spec SPEC-137 Nr. 11 c) (3) jede der vier Arten von Entzug zählt
     */
    @Test
    fun `Entzüge sind Entziehen, Deaktivieren und Löschen, Zuordnen und Aktivieren sind keine`() {
        val observed = showing(
            Difference(DifferenceKind.REVOKE, "a"),
            Difference(DifferenceKind.DEACTIVATE, "b"),
            Difference(DifferenceKind.DELETE, "c"),
            Difference(DifferenceKind.ASSIGN, "d"),
            Difference(DifferenceKind.ACTIVATE, "e"),
        )

        assertEquals(listOf("a", "b", "c"), Revocations.outstanding(observed, emptyList(), equal).map { it.name })
    }

    private val realmOps = TargetGrant("REALM_ROLE", "ops")
    private val clientOps = TargetGrant("CLIENT_ROLE", "ops", "app")
    private val otherClientOps = TargetGrant("CLIENT_ROLE", "ops", "other")

    /**
     * Gleichnamige Zuordnungen verschiedener Art oder verschiedenen Clients sind verschiedene Entzüge.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-138 Nr. 7
     */
    @Test
    fun `die Abweisung der Realm-Rolle ops weist den Entzug der gleichnamigen Client-Rolle nicht ab`() {
        val observed = showing(Difference(DifferenceKind.REVOKE, "ops", realmOps), Difference(DifferenceKind.REVOKE, "ops", clientOps), Difference(DifferenceKind.REVOKE, "ops", otherClientOps))

        assertEquals(
            listOf(clientOps, otherClientOps),
            Revocations.outstanding(observed, listOf(RejectedRevocation(DifferenceKind.REVOKE, "ops", "INSUFFICIENT_RIGHTS", realmOps)), equal).map { it.grant },
        )
        assertEquals(
            listOf(realmOps, otherClientOps),
            Revocations.outstanding(observed, listOf(RejectedRevocation(DifferenceKind.REVOKE, "ops", "INSUFFICIENT_RIGHTS", clientOps)), equal).map { it.grant },
        )
    }

    private fun attribute(old: List<String>?, new: List<String>?) = Difference(
        DifferenceKind.ATTRIBUTE,
        "groups",
        old = old?.map(TypedValue::Text),
        new = new?.map(TypedValue::Text),
    )

    /**
     * Das Entfernen eines Werts aus einem Feld ist ein Entzug; allein Hinzufügen ist keiner.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     */
    @Test
    fun `ein Wert aus old, der in new fehlt, macht die Differenz ATTRIBUTE zum Entzug, allein Hinzufügen nicht`() {
        fun outstanding(difference: Difference) = Revocations.outstanding(showing(difference), emptyList(), equal).size

        assertEquals(1, outstanding(attribute(listOf("a", "b"), listOf("a"))), "ein Wert fällt weg")
        assertEquals(1, outstanding(attribute(listOf("a", "b"), null)), "ohne new fallen alle Werte weg")
        assertEquals(1, outstanding(attribute(listOf("a"), listOf("b"))), "Wegfall und Zugang gilt als Entzug")
        assertEquals(0, outstanding(attribute(listOf("a"), listOf("a", "b"))), "allein Hinzufügen")
        assertEquals(0, outstanding(attribute(null, listOf("a"))), "ohne old nichts, das wegfällt")
        assertEquals(0, outstanding(attribute(listOf("a"), listOf("a"))), "kein Unterschied")
    }

    /**
     * Ein abgewiesener `ATTRIBUTE`-Entzug wird nach `kind` und `name` ausgenommen.
     *
     * @spec SPEC-137 Nr. 11 c) (3)
     * @spec SPEC-138 Nr. 7
     */
    @Test
    fun `ein abgewiesener Entzug eines Werts steht nicht aus`() {
        val observed = showing(attribute(listOf("a", "b"), listOf("a")))

        assertEquals(
            0,
            Revocations.outstanding(observed, listOf(RejectedRevocation(DifferenceKind.ATTRIBUTE, "groups", "INSUFFICIENT_RIGHTS")), equal).size,
        )
    }

    /**
     * @spec SPEC-138 Nr. 7
     */
    @Test
    fun `ein abgewiesener Entzug gilt nach dem Maß des Ziels, nicht nach Gleichheit`() {
        val ignoreCase: GrantEquality = { a, b -> a.kind == b.kind && a.qualifier == b.qualifier && a.name.equals(b.name, ignoreCase = true) }
        val shown = held.copy(differences = listOf(Difference(DifferenceKind.REVOKE, "editor", TargetGrant("REALM_ROLE", "editor"))))
        val rejected = listOf(RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", TargetGrant("REALM_ROLE", "editor")))
        val spelled = listOf(RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", TargetGrant("REALM_ROLE", "Editor")))

        assertEquals(emptyList<Difference>(), Revocations.outstanding(shown, spelled, ignoreCase))
        assertEquals(shown.differences, Revocations.outstanding(shown, spelled, equal))
        assertEquals(emptyList<Difference>(), Revocations.outstanding(shown, rejected, equal))
    }
}
