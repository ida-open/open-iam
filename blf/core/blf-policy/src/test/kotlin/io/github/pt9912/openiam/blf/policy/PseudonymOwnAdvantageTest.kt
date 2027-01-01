package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.identity
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.OWN
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Prüfung auf eigene Vorteile mit pseudonymisierten Werten (SPEC-386 Nr. 4 a), SPEC-388 Nr. 1 b)): Die Regel erlaubt
 * das Lesen einer Identität, deren `alias` dem `alias` des Aufrufers gleicht. Der Handelnde [OWN] trägt [IDENTITY]
 * mit dem Wert `y` unter dem Schlüssel `k1`; die Änderung setzt den `alias` von [OTHER_IDENTITY] oder den eigenen.
 * Die gespeicherten Gleichheitsformen nennt die Sicht des Wächters, die der Änderung `afterEqualityForms`.
 */
class PseudonymOwnAdvantageTest {
    private val reject = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel)
    private val allowed = RightsCheck.Allow(setOf(0), guardModel)

    private fun d1(key: String, tag: String) = PseudonymizedValue("D1.$key.$tag")

    private fun form(key: String, tag: String) = EqualityForm(key, "D1.$key.$tag")

    private val sameAlias = rule("same_alias", "object.read", resource = typed("identity")) + mapOf(
        "permission" to PERMISSION, "condition" to op("eq", attr("resource", "alias"), attr("subject", "alias")),
    )

    private val byDepartment = rule("by_department", "object.read", resource = typed("identity")) + mapOf(
        "permission" to PERMISSION, "condition" to op("eq", attr("resource", "department"), text("it")),
    )

    /** Welt mit `alias` = [own] an [IDENTITY] und = [other] an [OTHER_IDENTITY], je mit den gespeicherten Formen. */
    private fun world(
        rules: List<Map<String, Any>>, own: Pair<ObjectValue, List<EqualityForm>>,
        other: Pair<ObjectValue, List<EqualityForm>>,
    ): GuardWorld {
        val state = DecisionFixture.state()
            .put("identity", IDENTITY, "alias" to own.first)
            .put("identity", OTHER_IDENTITY, "alias" to other.first)
        return GuardWorld(rules, state).apply {
            forms[Triple("identity", IDENTITY, "alias")] = own.second
            forms[Triple("identity", OTHER_IDENTITY, "alias")] = other.second
        }
    }

    private val ownY = d1("k1", "y") to listOf(form("k1", "y"))
    private val otherX = d1("k1", "x") to listOf(form("k1", "x"))

    /** Setzt den `alias` von [id] von [before] auf [after] mit [formsAfter] in `afterEqualityForms`; leer: keiner. */
    private fun setting(
        id: UUID, before: ObjectValue, after: ObjectValue, formsAfter: List<EqualityForm>?,
    ) = change(
        listOf(
            PlannedObjectChange(
                identity("alias" to before, id = id), identity("alias" to after, id = id),
                formsAfter?.let { mapOf("alias" to it) }.orEmpty(),
            ),
        ),
    )

    /**
     * P7v und `SEC-530` (b): Die Änderung setzt den gespeicherten Wert X der anderen Identität auf den Klartext Y der
     * eigenen; die neue Form liegt unter `k2`, `afterEqualityForms` nennt Y unter `k1` und `k2`. Nachher gleicht der
     * Wert dem eigenen, vorher nicht: `OWN_ADVANTAGE_REJECTED`. Dieselbe Änderung auf den Klartext einer anderen Person
     * gelingt.
     *
     * @spec SPEC-386 Nr. 4 a) nachher die Formen der Mutation
     * @spec SPEC-388 Nr. 1 b) `afterEqualityForms`
     * @spec SEC-530 (b)
     */
    @Test
    fun `P7v Wert zu eigenen Gunsten mit Formen der Mutation wird abgewiesen`() {
        val toOwn = setting(OTHER_IDENTITY, otherX.first, d1("k2", "y2"), listOf(form("k1", "y"), form("k2", "y2")))
        assertEquals(reject, world(listOf(sameAlias), ownY, otherX).check(toOwn, OWN))
        val toThird = setting(OTHER_IDENTITY, otherX.first, d1("k2", "z2"), listOf(form("k1", "z"), form("k2", "z2")))
        assertEquals(allowed, world(listOf(sameAlias), ownY, otherX).check(toThird, OWN))
    }

    /**
     * P7w: Dieselbe Änderung wie P7v, `afterEqualityForms` nennt `alias` nicht. Der Vergleich nachher ist offen, die
     * Erlaubnis möglich: `OWN_ADVANTAGE_REJECTED`. Dieselbe Änderung unter einer Regel, die `alias` nicht liest,
     * gelingt.
     *
     * @spec SPEC-386 Nr. 4 a) fehlende Formen nachher machen den Vergleich offen
     * @spec SPEC-388 Nr. 1 b) gesetztes Attribut ohne Eintrag
     */
    @Test
    fun `P7w fehlende Formen der Mutation machen den Vergleich offen`() {
        val unlisted = setting(OTHER_IDENTITY, otherX.first, d1("k2", "y2"), null)
        assertEquals(reject, world(listOf(sameAlias), ownY, otherX).check(unlisted, OWN))
        assertEquals(allowed, world(listOf(byDepartment), ownY, otherX).check(unlisted, OWN))
    }

    /**
     * P7n: Entfernt die Änderung den `alias` der anderen Identität, fehlt der Wert nachher; der Vergleich ist
     * unbekannt, nicht offen, und eine Erlaubnis nachher nicht möglich. Die Änderung gelingt. Die leere Liste des
     * Nachherbilds entscheidet für einen gesetzten Wert ohne Formen keinen Vergleich (P7w), für einen entfernten
     * Wert ist er fehlend.
     *
     * @spec SPEC-388 Nr. 1 b) leere Liste des Nachherbilds entscheidet keinen Vergleich
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `P7n entfernter Wert ist fehlend und nicht offen`() {
        val removed = change(
            listOf(
                PlannedObjectChange(
                    identity("alias" to otherX.first, id = OTHER_IDENTITY), identity(id = OTHER_IDENTITY), emptyMap(),
                ),
            ),
        )
        assertEquals(allowed, world(listOf(sameAlias), ownY, otherX).check(removed, OWN))
    }

    /**
     * P7t: `alias` ist `TOKENIZED` und hat keine Gleichheitsformen; `afterEqualityForms` nennt ihn nicht. Nachher
     * vergleicht der Wächter den gesetzten Wert über seine Form in `after`: Setzt die Änderung den `alias` der anderen
     * Identität auf die `T1`-Form der eigenen, ist die Erlaubnis nachher sicher und vorher nicht,
     * `OWN_ADVANTAGE_REJECTED`; auf eine andere `T1`-Form ist der Vergleich nachher bestimmt falsch, die Änderung
     * gelingt.
     *
     * @spec SPEC-386 Nr. 4 a) gesetzter `TOKENIZED`-Wert nachher über seine Form bestimmt
     * @spec SPEC-388 Nr. 1 b) `TOKENIZED`-Attribut fehlt in `afterEqualityForms`, Vergleich über die Form in `after`
     */
    @Test
    fun `P7t gesetzter rueckfuehrbarer Wert ist nachher ueber seine Form bestimmt`() {
        val snapshots = GuardFixture.snapshots.map { type ->
            if (type.typeId != "identity") type else type.copy(
                propertyDefinitions = type.propertyDefinitions.map {
                    if (it.attributeId == "alias") it.copy(pseudonymization = Pseudonymization.TOKENIZED) else it
                },
            )
        }
        val own = PseudonymizedValue("T1.own")
        val other = PseudonymizedValue("T1.other")
        fun tokenized() = GuardWorld(
            listOf(sameAlias),
            DecisionFixture.state().put("identity", IDENTITY, "alias" to own)
                .put("identity", OTHER_IDENTITY, "alias" to other),
            snapshots,
        )
        assertEquals(reject, tokenized().check(setting(OTHER_IDENTITY, other, own, null), OWN))
        val third = PseudonymizedValue("T1.third")
        assertEquals(allowed, tokenized().check(setting(OTHER_IDENTITY, other, third, null), OWN))
    }

    /**
     * P7 (ii) und `SEC-530` (c): Der Handelnde ändert seinen eigenen `alias`; `resource.*` ist dann offen, und der
     * Vergleich steht mit dem Wert im Restausdruck. Ein anderer Klartext nachher ist ein anderer Restausdruck:
     * `OWN_ADVANTAGE_REJECTED`. P7 (iii): Derselbe Klartext unter einem neuen Schlüssel mit gemeinsamer
     * Gleichheitsform unter `k1` ist derselbe Restausdruck, kein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 a) pseudonymisierter Wert neben offenem Teil
     * @spec SPEC-386 Nr. 4 b)
     * @spec SEC-530 (c)
     */
    @Test
    fun `P7 eigener Wert neben offenem Teil vergleicht den Restausdruck`() {
        val changed = setting(IDENTITY, ownY.first, d1("k2", "w2"), listOf(form("k1", "w"), form("k2", "w2")))
        assertEquals(reject, world(listOf(sameAlias), ownY, otherX).check(changed, OWN))
        val rekeyed = setting(IDENTITY, ownY.first, d1("k2", "y2"), listOf(form("k1", "y"), form("k2", "y2")))
        assertEquals(allowed, world(listOf(sameAlias), ownY, otherX).check(rekeyed, OWN))
    }

    /**
     * P3v und `SEC-530` (d) im Vergleich vorher und nachher: Wirft `equalityForms` (Ausfall von `keys` im Dekorator),
     * weist der Wächter mit `POLICY_UNAVAILABLE` ab, nie mit `OWN_ADVANTAGE_REJECTED` und nie mit `Allow`.
     *
     * @spec SPEC-388 Nr. 7 b) Vergleich vorher und nachher weist mit `POLICY_UNAVAILABLE` ab
     * @spec SEC-530 (d)
     */
    @Test
    fun `P3v Ausfall der Gleichheitsformen weist den Vergleich ab`() {
        val toThird = setting(OTHER_IDENTITY, otherX.first, d1("k2", "z2"), listOf(form("k1", "z"), form("k2", "z2")))
        val failing = world(listOf(sameAlias), ownY, otherX).apply {
            formsFailure = { BlfException(ErrorCode.POLICY_UNAVAILABLE) }
        }
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, guardModel), failing.check(toThird, OWN))
    }

    /**
     * Ein Konflikt oder Verbindungsverlust beim Lesen der Gleichheitsformen verlässt den Wächter unverändert.
     *
     * @spec SPEC-388 Nr. 1 a) TransactionFailed der Sicht
     */
    @Test
    fun `TransactionFailed der Gleichheitsformen erreicht den Aufrufer`() {
        val toThird = setting(OTHER_IDENTITY, otherX.first, d1("k2", "z2"), listOf(form("k1", "z"), form("k2", "z2")))
        for (kind in listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.UNAVAILABLE)) {
            val failure = TransactionFailed(kind)
            val world = world(listOf(sameAlias), ownY, otherX).apply { formsFailure = { failure } }
            assertSame(failure, assertThrows<Exception> { world.check(toThird, OWN) })
        }
    }
}
