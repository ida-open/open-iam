package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** @spec SPEC-366 Nr. 1 a) Wächter eines Prozessbefehls mit und ohne Delta und erneuter Standlesung */
internal class ProcessGuardTest : ProcessValidationFixture() {
    private val source = seed("article", 1, "blank" to no(), "score" to TypedValue.Integer(7), "code" to TypedValue.Text("alt"))
    private val target = seed("unit", 2)
    private val other = seed("unit", 3)
    private val offer = StandKey.Offers("reviewers")
    private val link = StandKey.Link(target.id)
    private val relation = relate("reviewers", source, target)
    private val update = update(source, "score" to TypedValue.Integer(8))
    private val same = update(source, "score" to TypedValue.Integer(7))
    private val reject = MutationVerdict.Reject(ErrorCode.ACCESS_DENIED)

    private fun denyActor(actor: ActorRecord) = testGuard { _, context, _ ->
        if (actor in context.actors) reject else MutationVerdict.Allow
    }

    /** @spec SPEC-402 Nr. 7 h) Eine Identität ohne eigene Verknüpfungszeile gibt ihre Anlageurheber weiter. */
    @Test
    fun `die leere Verknuepfungslage traegt die Anlage der Identitaet zum Waechter`() {
        wrote(StandKey.Position("identity", target.id), U)
        val declare = testGuard({ listOf(link) }) { _, _, _ -> MutationVerdict.Allow }
        val port = withGuards(listOf(declare, denyActor(U)))
        assertEquals("ACCESS_DENIED", assertThrows<CommandRejected> { run(update, port) }.reasonCode)
        assertEquals(source, source.current())
    }

    /** @spec SPEC-402 Nr. 7 f) Zwei getrennte Angaben, der dritte Wächter prüft den letzten Eintrag */
    @Test
    fun `jeder Waechter kennt vor der ersten Pruefung die Staende aller anderen`() {
        wrote(offer, V)
        wrote(link, U)
        val calls = mutableListOf<Set<ActorRecord>>()
        val guards = listOf(offer, link, null).map { key ->
            testGuard({ listOfNotNull(key) }) { _, context, _ ->
                calls += context.actors.toSet()
                if (key == null && U in context.actors) reject else MutationVerdict.Allow
            }
        }
        val port = component(guards = guards)
        for (command in listOf(update, relation, same)) {
            calls.clear()
            assertEquals("ACCESS_DENIED", assertThrows<CommandRejected> { run(command, port) }.reasonCode)
            assertEquals(List(3) { setOf(P, U, V) }, calls)
        }
        link("reviewers", source, target, 1)
        calls.clear()
        assertEquals("ACCESS_DENIED", assertThrows<CommandRejected> { run(relation, port) }.reasonCode)
        assertEquals(List(3) { setOf(P, U, V) }, calls)
        assertEquals(source, source.current())
        assertEquals(1, rows.size)
    }

    /** @spec SPEC-366 Nr. 1 a) Gleich bleibende und geänderte Felder, ohne ein drittes zu verlangen */
    @Test
    fun `verlangte Positionen tragen die Menge auch bei unveraendertem Wert`() {
        wrote(link, U)
        val port = component(guards = listOf(testGuard({ change ->
            val attrs = change.requestedAttributes.getValue(MutationObjectReference(source.typeId, source.id))
            assertEquals(setOf("blank", "score"), attrs)
            listOf(link)
        }) { _, _, _ -> MutationVerdict.Allow }))
        val result = run(update(source, "blank" to no(), "score" to TypedValue.Integer(7)), port)
        assertEquals(CommandResult.Outcome.NO_EFFECT, result.outcome)
        for (member in listOf("score", "blank")) assertEquals(setOf(P, U), causesOf(source.position(member)).actors)
        wrote(link, V)
        run(update(source, "blank" to no(), "score" to TypedValue.Integer(8)), port)
        for (member in listOf("score", "blank")) assertEquals(setOf(P, U, V), causesOf(source.position(member)).actors)
    }

    /** @spec SPEC-366 Nr. 1 a) Angeforderte Kanten auch bei NO_EFFECT */
    @Test
    fun `Anlage einer bestehenden und Entfernen einer fehlenden Kante nennen die Anfrage`() {
        link("reviewers", source, target, 1)
        wrote(offer, U)
        val requests = mutableListOf<MutationChange>()
        val port = component(guards = listOf(testGuard({ change ->
            requests += change
            listOf(offer)
        }) { _, _, _ -> MutationVerdict.Allow }))
        assertEquals(CommandResult.Outcome.NO_EFFECT, run(relation, port).outcome)
        assertEquals(listOf(RelationRef("reviewers", source.id, target.id)), requests.single().requestedAdditions)
        assertEquals(setOf(P, U), causesOf(source.edges("reviewers")).actors)
        wrote(offer, V)
        val absent = unrelate("reviewers", source, other)
        assertEquals(CommandResult.Outcome.NO_EFFECT, run(absent, port).outcome)
        assertEquals(listOf(RelationRef("reviewers", source.id, other.id)), requests.last().requestedRemovals)
        assertEquals(setOf(P, U, V), causesOf(source.edges("reviewers")).actors)
    }

    /** @spec SPEC-366 Nr. 1 a) Ein unbekannter oder neuer Urheber desselben Schlüssels führt zum Konflikt */
    @Test
    fun `zweite Lesung verhindert Wirkung auch wenn der Urheber anderswo schon bekannt ist`() {
        for (command in listOf(update, relation)) for (unknown in listOf(false, true)) {
            wrote(offer, V)
            val port = component(guards = listOf(
                testGuard({ listOf(offer) }) { _, _, _ ->
                    if (unknown) wrote(offer, V, unknown = true) else wrote(offer, V, U)
                    MutationVerdict.Allow
                },
                denyActor(U),
            ))
            val conflict = assertThrows<TransactionFailed> { run(command, port) }
            assertEquals(TransactionFailed.Kind.CONFLICT, conflict.kind)
            assertEquals(source, source.current())
            assertEquals(0, rows.size)
            if (unknown) wrote(offer, V, unknown = true) else wrote(offer, V, U)
            val rejected = assertThrows<CommandRejected> { run(command, port) }
            assertEquals(if (unknown) "CAUSES_MISSING" else "ACCESS_DENIED", rejected.reasonCode)
        }
    }

    /** @spec SPEC-402 Nr. 8 unknown begleitet den Entzug und verhindert die Anlage */
    @Test
    fun `nur das Entfernen darf unknown aus dem Waechter oder einer Validierung mitnehmen`() {
        link("reviewers", source, target, 1)
        wrote(offer, unknown = true)
        val port = component(guards = listOf(testGuard({ listOf(offer) }) { _, _, _ -> MutationVerdict.Allow }))
        run(unrelate("reviewers", source, target), port)
        assertEquals(true, causesOf(source.edges("reviewers")).unknown)
        assertEquals(0, rows.size)
        wrote(source.edges("reviewers"), P)
        assertEquals("CAUSES_MISSING", assertThrows<CommandRejected> { run(relation, port) }.reasonCode)
        link("reviewers", source, target, 2)
        wrote(source.position("blank"), unknown = true)
        activate("check", "1", attr("blank"))
        run(unrelate("reviewers", source, target))
        assertEquals(0, rows.size)
        assertEquals(true, causesOf(source.edges("reviewers")).unknown)
        wrote(source.edges("reviewers"), P)
        rejected(relation, ErrorCode.CAUSES_MISSING)
    }

    /** @spec SPEC-366 Nr. 1 a) Zielposition vor dem ersten Wächter, auch vor der Meldung eines Fehlers */
    @Test
    fun `alle Pruefwege kennen den Urheber der Validierung vor dem Waechter`() {
        val unit = seed("unit", 4, "blank" to yes())
        link("department", source, unit, 1)
        wrote(unit.position("blank"), U)
        activate("check", "1", attr("blank", "department"))
        val port = withGuards(listOf(denyActor(U)))
        for (command in listOf(update, relation)) {
            judged.clear()
            val failure = assertThrows<CommandRejected> { run(command, port) }
            assertEquals("ACCESS_DENIED", failure.reasonCode)
            assertEquals(0, judged.size)
            rejected(command, ErrorCode.VALIDATION_RULE_REJECTED)
            wrote(source.edges("department"), U)
            beneficiary = P
            afterFind = { if (it.id == unit.id) throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) }
            assertEquals("ACCESS_DENIED", assertThrows<CommandRejected> { run(command, port) }.reasonCode)
            rejected(command, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
            afterFind = {}
            beneficiary = null
            wrote(source.edges("department"), P)
        }
    }

    /** @spec SPEC-402 Nr. 7 f) Das nicht geschriebene Attribut liefert die Menge auch vor dem Auswertungsfehler. */
    @Test
    fun `Werte und Fehler der Rechnung bleiben hinter der Ausloeserpruefung`() {
        wrote(source.position("blank"), U)
        activate("check", "1", attr("blank"))
        val port = withGuards(listOf(denyActor(U)))
        for (command in listOf(update, relation)) {
            assertEquals("ACCESS_DENIED", assertThrows<CommandRejected> { run(command, port) }.reasonCode)
        }
    }

    /** @spec SPEC-402 Nr. 7 f) Auch beim Abbruch der Auswertung bleiben die gelesenen Stände erhalten. */
    @Test
    fun `der Waechter kennt Urheber auch hinter einem Fehler der Rechnung`() {
        val port = withGuards(listOf(denyActor(U)))
        val failed = seed("article", 8, "blank" to no(), "score" to TypedValue.Integer(0))
        wrote(failed.position("blank"), U)
        activate("second", "1", call("eq", call("div", integer(1), attr("score")), integer(1)), attr("blank"))
        val write = update(failed, "code" to TypedValue.Text("c"))
        for (command in listOf(write, relate("reviewers", failed, target))) {
            assertEquals("ACCESS_DENIED", assertThrows<CommandRejected> { run(command, port) }.reasonCode)
            broken(command, ErrorCode.EVALUATION_ERROR)
        }
    }
}
