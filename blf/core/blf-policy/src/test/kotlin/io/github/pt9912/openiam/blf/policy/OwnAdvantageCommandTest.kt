package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.GuardFixture.added
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.instance
import io.github.pt9912.openiam.blf.policy.GuardFixture.removed
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.ACTOR
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.LINK
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.OPERATOR
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.OTHER
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.OTHER_LINK
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.PROBE
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.TYPE
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Objekt- und Relationsbefehle am Prüftyp im Wächter (SPEC-386 Nr. 4 und 5): Anlegen, Ändern mit eingebetteter
 * Relation, Anlegen und Entfernen einer Relation und Löschen, je mit der Änderung in der Form, in der die Engine den
 * Befehl an den Wächter gibt, und mit `operator` als Handelndem.
 *
 * @spec SPEC-386 Nr. 4 Vorteilsvergleich
 */
class OwnAdvantageCommandTest {
    private val reject = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel)
    private val allow = RightsCheck.Allow(setOf(0), guardModel)

    /**
     * Die Leseregel verlangt `summary` = `nachher`; `summary` folgt aus `x_given_name` der Identität hinter
     * `rights_probe_identity`. Die Vorschau meldet vorher keinen Wert und nachher `nachher`.
     */
    @Test
    fun `Objektbefehl, dessen Leserecht erst der Wert nachher gibt, wird abgewiesen`() {
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(readAllowedAfter = true), OwnAdvantageModel.state())
        val summary = CalculatedObjectAttributeRef(TYPE, PROBE, "summary")
        val values = PreviewValues(null, TypedValue.Text("nachher"))
        world.preview = { PreviewResult.Values(listOf(PreviewedValue(summary, values, values, false)), 0, emptyList()) }
        val update = change(listOf(updated(probe("vorher"), probe("nachher"))), listOf(added(LINK, PROBE, ACTOR)))
        assertEquals(reject, check(world, update))
    }

    /**
     * Ein in der Änderung angelegtes Objekt zählt nicht als Gegenstand eines Vorteils (SPEC-386 Nr. 4 e) Satz 1).
     *
     * @spec SPEC-386 Nr. 4 e)
     */
    @Test
    fun `Anlegen mit eingebetteter Relation, das allein am neuen Objekt ein Recht gibt, gelingt`() {
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(plainRead = true), OwnAdvantageModel.state())
        val create = change(
            listOf(PlannedObjectChange(null, created("neu"), emptyMap())), listOf(added(LINK, CREATED, ACTOR)),
        )
        assertEquals(allow, check(world, create))
    }

    /**
     * Ein bestehendes Objekt hinter dem angelegten zählt als Gegenstand (SPEC-386 Nr. 4 d), e)).
     *
     * @spec SPEC-386 Nr. 4 d) und e)
     */
    @Test
    fun `Anlegen mit Relationen, das über das neue Objekt ein Recht an einer Identität gibt, wird abgewiesen`() {
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(group = true), OwnAdvantageModel.state())
        val create = change(listOf(PlannedObjectChange(null, created("gruppe"), emptyMap())),
            listOf(added(LINK, CREATED, OTHER), added(OTHER_LINK, CREATED, ACTOR)))
        assertEquals(reject, check(world, create))
    }

    /**
     * Eine Relation an eine andere Identität gibt dem Handelnden über die Leseregel nichts (SPEC-386 Nr. 4 d)).
     *
     * @spec SPEC-386 Nr. 4 d)
     */
    @Test
    fun `Anlegen einer Relation an eine andere Identität gelingt`() {
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(plainRead = true), OwnAdvantageModel.state())
        assertEquals(allow, check(world, change(relations = listOf(added(LINK, PROBE, OTHER)))))
    }

    /**
     * Die Leseregel über `rights_probe_identity` gibt dem Handelnden mit der Relation an sich ein Recht (Nr. 4, 5).
     *
     * @spec SPEC-386 Nr. 4 d) und Nr. 5
     */
    @Test
    fun `Anlegen einer Relation an die eigene Identität wird abgewiesen`() {
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(plainRead = true), OwnAdvantageModel.state())
        assertEquals(reject, check(world, change(relations = listOf(added(LINK, PROBE, ACTOR)))))
    }

    /** Das Verbot über `rights_probe_identity` trifft eine andere Identität; ihr Entfallen ist kein Vorteil. */
    @Test
    fun `Entfernen einer Relation an eine andere Identität gelingt`() {
        val state = OwnAdvantageModel.state().link(LINK, PROBE, OTHER)
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(prohibitions = true), state)
        assertEquals(allow, check(world, change(relations = listOf(removed(LINK, PROBE, OTHER)))))
    }

    /**
     * Ohne die Relation entfällt das Verbot, das Objekt zu lesen, für den Handelnden (SPEC-386 Nr. 4).
     *
     * @spec SPEC-386 Nr. 4 und 5
     */
    @Test
    fun `Entfernen einer Relation, das ein Verbot des Handelnden entfallen lässt, wird abgewiesen`() {
        val state = OwnAdvantageModel.state().link(LINK, PROBE, ACTOR)
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(prohibitions = true), state)
        assertEquals(reject, check(world, change(relations = listOf(removed(LINK, PROBE, ACTOR)))))
    }

    /** Das gelöschte Objekt zeigt über `rights_probe_identity` auf die andere Person; das Verbot trifft sie. */
    @Test
    fun `Löschen eines Objekts ohne Weg zum Handelnden gelingt`() {
        val state = OwnAdvantageModel.state().put(TYPE, CREATED, "name" to TypedValue.Text("weg"))
            .link(LINK, CREATED, OTHER)
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(prohibitions = true), state)
        val delete = change(
            listOf(PlannedObjectChange(created("weg"), null, emptyMap())), listOf(removed(LINK, CREATED, OTHER)),
        )
        assertEquals(allow, check(world, delete))
    }

    /**
     * Das gelöschte Objekt zeigt über `rights_probe_identity` auf die andere Person und über `rights_probe_other` auf
     * den Handelnden; mit ihm entfällt das Verbot, die andere Person zu ändern (SPEC-386 Nr. 4 d)).
     *
     * @spec SPEC-386 Nr. 4 d)
     */
    @Test
    fun `Löschen eines Objekts, das ein Verbot des Handelnden trägt, wird abgewiesen`() {
        val state = OwnAdvantageModel.state().put(TYPE, CREATED, "name" to TypedValue.Text("gruppe"))
            .link(LINK, CREATED, OTHER).link(OTHER_LINK, CREATED, ACTOR)
        val world = OwnAdvantageModel.world(OwnAdvantageModel.rules(prohibitions = true), state)
        val delete = change(listOf(PlannedObjectChange(created("gruppe"), null, emptyMap())),
            listOf(removed(LINK, CREATED, OTHER), removed(OTHER_LINK, CREATED, ACTOR)))
        assertEquals(reject, check(world, delete))
    }

    private fun check(world: GuardWorld, change: RightsChange) = world.check(change, OPERATOR)

    private fun probe(name: String) = instance(TYPE, PROBE, "name" to TypedValue.Text(name))

    private fun created(name: String) = instance(TYPE, CREATED, "name" to TypedValue.Text(name))

    private companion object {
        val CREATED: UUID = UUID.fromString("00000000-0000-4000-8000-000000000321")
    }
}
