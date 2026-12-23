package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Aborts
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Clear
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.DefinitionKey
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.InvalidAbortList
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.KnownSequence
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Lifecycle
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Marked
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Marker
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.MarkerKey
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Origin
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.PackageKind
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Processing
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.PublicationProblem
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Publishable
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Receipt
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.StandKey
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Unresolved
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Endliche Teilrelationen der autoritativen Prozesszustände (SPEC-005 Nr. 7). */
class ProcessStateFactsTest {
    private val stand = StandKey("a", "frist", "1", "digest-1")
    private val otherStand = StandKey("a", "frist", "2", "digest-2")
    private val start = Instant.parse("2026-12-01T10:00:00Z")
    private val changed = start.plusSeconds(5)
    private val actor = Actor("issuer", "aktivator")
    private val origin = Origin(changed, actor, setOf(CauseOrigin.PROCESS_ABORT),
        setOf(ActorRecord("issuer", "aktivator"), ActorRecord("issuer", "freigeber")), false)
    private val definition = DefinitionKey(stand.tenant(), stand.packageId(), "a")

    /** @spec SPEC-463 Nr. 1 c) und Nr. 2 Abbruchliste und erster verletzter Eintrag. */
    @Test
    fun `Abbruchliste ist eine geordnete Liste und hakt die erste Formabweisung ein`() {
        fun read(value: String) = PackageJson.parse(value.toByteArray())
        assertEquals(Aborts(emptyList()), ProcessStateFacts.abortList(null))
        assertEquals(Aborts(listOf("a", "a", "b")), ProcessStateFacts.abortList(read(
            """[{"definitionId":"a"},{"definitionId":"a"},{"definitionId":"b"}]""")))
        val invalid = listOf(
            "false" to "$.processAborts",
            "[true]" to "$.processAborts[0]",
            "[{}]" to "$.processAborts[0].definitionId",
            """[{"definitionId":"a"},{"x":"b"},{"definitionId":false}]""" to "$.processAborts[1].x",
            """[{"definitionId":false}]""" to "$.processAborts[0].definitionId",
            """[{"definitionId":"A"}]""" to "$.processAborts[0].definitionId",
        )
        invalid.forEach { (text, path) ->
            val result = ProcessStateFacts.abortList(read(text)) as InvalidAbortList
            assertEquals(path, result.path())
            assertTrue(result.reason().isNotEmpty())
        }
    }

    /** @spec SPEC-005 Nr. 7 a) Eindeutigkeit, Fremddefinitionen, historische Zeugen und Teilnahme. */
    @Test
    fun `die Publikationsrelation prueft die vier unabhaengigen Eingabebedingungen`() {
        for (participant in listOf(false, true)) {
            for (duplicate in listOf(false, true)) {
                for (other in listOf(false, true)) {
                    for (historical in listOf(false, true)) {
                        val definitions = if (duplicate) listOf("a", "a") else listOf("a", "b")
                        val otherIds = if (other) setOf("a", "x") else setOf("x")
                        val history = if (historical) setOf("alt") else setOf("unbeteiligt")
                        val declarations = ProcessDeclarations(emptyList()).takeIf { participant }
                        val verdict = ProcessStateFacts.publication(definitions, otherIds, listOf("alt"), history, declarations)
                        assertEquals(participant && !duplicate && !other && historical, verdict is Publishable)
                        if (verdict is PublicationProblem) assertTrue(verdict.path().startsWith("$.process"))
                    }
                }
            }
        }
    }

    /** @spec SPEC-005 Nr. 7 a) Teilnahme für beide unabhängig belegten Prozesslisten. */
    @Test
    fun `die Teilnahme folgt beiden unabhaengigen Prozesslisten`() {
        for (participant in listOf(false, true)) {
            for (hasDefinitions in listOf(false, true)) {
                for (hasAborts in listOf(false, true)) {
                    val definitions = listOf("a").takeIf { hasDefinitions }.orEmpty()
                    val aborts = listOf("alt").takeIf { hasAborts }.orEmpty()
                    val declarations = ProcessDeclarations(emptyList()).takeIf { participant }
                    val result = ProcessStateFacts.publication(definitions, emptySet(), aborts, setOf("alt"), declarations)
                    val expected = participant || (!hasDefinitions && !hasAborts)
                    assertEquals(expected, result is Publishable)
                    if (result is PublicationProblem) {
                        assertEquals(if (hasDefinitions) "$.processes" else "$.processAborts", result.path())
                    }
                }
            }
        }
    }

    /** @spec SPEC-440 Nr. 6 g) Aktivierte Sequenz allein aus exakt zugeordneten Metadaten. */
    @Test
    fun `Sequenzrelation ist ueber alle Schluesselfelder und Lebenszyklus geschlossen`() {
        val mismatches = listOf(
            StandKey("b", stand.packageId(), stand.version(), stand.digest()),
            StandKey(stand.tenant(), "anderes", stand.version(), stand.digest()),
            StandKey(stand.tenant(), stand.packageId(), "2", stand.digest()),
            StandKey(stand.tenant(), stand.packageId(), stand.version(), "anderer-digest"),
        )
        for (kind in PackageKind.values()) {
            for (status in listOf("DRAFT", "PUBLISHED", "RETIRED")) {
                for (sequence in listOf(0L, 2L)) {
                    val lifecycle = Lifecycle(stand, status)
                    val receipt = Receipt(stand, sequence)
                    val expected = KnownSequence(stand, sequence).takeIf {
                        kind == PackageKind.REGULAR && status != "DRAFT" && sequence > 0
                    }
                    assertEquals(expected, ProcessStateFacts.activatedSequence(stand, kind, lifecycle, receipt))
                }
            }
        }
        for (key in mismatches) {
            assertEquals(null, ProcessStateFacts.activatedSequence(stand, PackageKind.REGULAR,
                Lifecycle(key, "PUBLISHED"), Receipt(stand, 2)))
            assertEquals(null, ProcessStateFacts.activatedSequence(stand, PackageKind.REGULAR,
                Lifecycle(stand, "PUBLISHED"), Receipt(key, 2)))
        }
        assertEquals(null, ProcessStateFacts.activatedSequence(stand, PackageKind.REGULAR, null, Receipt(stand, 2)))
        assertEquals(null, ProcessStateFacts.activatedSequence(stand, PackageKind.REGULAR, Lifecycle(stand, "PUBLISHED"), null))
    }

    /** @spec SPEC-005 Nr. 7 b) Domäne, kontinuierlicher Beginn und Ursprung jeder neuen Festlegung. */
    @Test
    fun `Wirkbeginn und Festlegungsbestand behalten genau ihre normativen Werte`() {
        val previous = mapOf("a" to start, "entfernt" to start)
        assertEquals(mapOf("a" to start, "neu" to changed), ProcessStateFacts.effectiveAfter(previous,
            listOf("a", "neu"), changed))
        assertEquals(emptyMap<String, Instant>(), ProcessStateFacts.effectiveAfter(previous, emptyList(), changed))
        val old = marker(2, Origin(start, Actor("issuer", "frueher"), origin.origins(), origin.actors(), false), Processing.DRAINED)
        val newer = marker(3, origin, Processing.PENDING)
        val other = Marker(MarkerKey(DefinitionKey(stand.tenant(), stand.packageId(), "b"), 3), origin, Processing.PENDING)
        val next = ProcessStateFacts.markersAfter(mapOf(old.key() to old), otherStand, 3, listOf("a", "b", "a"), origin)
        assertEquals(mapOf(old.key() to old, newer.key() to newer, other.key() to other), next)
    }

    /** @spec SPEC-005 Nr. 7 c) Die disjunkten Abbruchentscheidungen benutzen die erste passende Zeile. */
    @Test
    fun `Abbruchentscheidung folgt wirklich zugeordnetem Bereich und Sequenz`() {
        val first = marker(2, origin, Processing.DRAINED)
        val second = marker(4, origin, Processing.PENDING)
        assertEquals(Clear(), ProcessStateFacts.disposition(stand, "a", null, null, null))
        assertEquals(Unresolved(), ProcessStateFacts.disposition(stand, "a", first, null, null))
        val markers = listOf(first, second)
        for (sequence in 1L..5L) {
            val firstAbove = markers.firstOrNull { it.key().belowSequence() > sequence }
            val expected = firstAbove?.let(::Marked) ?: Clear()
            assertEquals(expected, ProcessStateFacts.disposition(stand, "a", first,
                KnownSequence(stand, sequence), firstAbove))
        }
    }

    /** @spec SPEC-005 Nr. 7 d) Gebundener Stand, Trigger, Ereigniszeit und Clear-Zuordnung. */
    @Test
    fun `Startzeit und fachliche Fortsetzung werden aus den wirklichen Werten bestimmt`() {
        val trigger = Trigger("ObjectChanged.v2", "identity", "CREATED")
        val times = listOf(start.minusNanos(1), start, start.plusNanos(1))
        assertEquals(listOf(false, true, true), times.map { time ->
            ProcessStateFacts.startMatches(stand, stand, trigger, "ObjectChanged.v2", "identity", null, "CREATED", time, start)
        })
        assertFalse(ProcessStateFacts.startMatches(otherStand, stand, trigger, "ObjectChanged.v2", "identity", null, "CREATED", start, start))
        assertFalse(ProcessStateFacts.startMatches(stand, stand, trigger, "ObjectChanged.v2", "identity", null, "UPDATED", start, start))
        assertFalse(ProcessStateFacts.startMatches(stand, stand, trigger, "ObjectChanged.v2", "other", null, "CREATED", start, start))
        assertTrue(ProcessStateFacts.continues(stand, stand, Clear()))
        assertFalse(ProcessStateFacts.continues(stand, otherStand, Clear()))
        assertFalse(ProcessStateFacts.continues(stand, stand, Unresolved()))
        assertFalse(ProcessStateFacts.continues(stand, stand, Marked(marker(2, origin, Processing.PENDING))))
    }

    /**
     * Ein Auslöser `RelationChanged.v2` mit Relationsart passt allein zu ihr, einer ohne Relationsart zu jeder.
     *
     * @spec SPEC-462 Nr. 2 b)
     */
    @Test
    fun `die Relationsart des Auslösers bestimmt den Start`() {
        fun matches(relation: String?, event: String) = ProcessStateFacts.startMatches(stand, stand,
            Trigger("RelationChanged.v2", null, null, relation), "RelationChanged.v2", null, event, "CREATED", start, start)

        assertTrue(matches("member_of", "member_of"))
        assertFalse(matches("member_of", "part_of"))
        assertTrue(matches(null, "part_of"))
    }

    private fun marker(sequence: Long, origin: Origin, processing: Processing) =
        Marker(MarkerKey(definition, sequence), origin, processing)
}
