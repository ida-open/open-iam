package io.github.pt9912.openiam.blf.process

import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Einträge eines Befehls mit mehreren Feldern, von denen eines auf O offen ist. */
internal class OpenCommandCausesTest : CalculationInputsFixture() {
    private val known = "bekannt" to attr("marke")
    private val open = "offen" to attr("label")

    /** Woran die Angabe von U hängt: am gelesenen Stand oder am Eintrag der bekannten bzw. offenen Position. */
    private enum class Author { STAND, KNOWN, OPEN, CALCULATED }

    private fun written(fields: List<Pair<String, String>>, author: Author, reads: String): UUID {
        fresh()
        readBy = { step, version ->
            when {
                step == "merken" && (author == Author.STAND || version > 1) -> causes(p2)
                step == "vergeben" && reads == "offen" -> contexts.first().causes
                else -> null
            }
        }
        answer = {
            when {
                "gerechnet" in it -> it + "bekannt" + "offen"
                "marke" in it -> it + "angabe"
                else -> it
            }
        }
        val id = ownOpen(update("merken", *fields.toTypedArray()),
            assign("vergeben", identity, call("coalesce", attr(reads), attr("berechnet")), next = "halt"),
            author = if (author == Author.CALCULATED) causes(p1, p2) else causes(p1))
        val named = mapOf(Author.KNOWN to "marke", Author.OPEN to "label")[author]
        if (named != null) {
            val entry = entries(id).first()
            storeEntries(id, entries(id).filter { it.attributeId != named } +
                (entries(id).firstOrNull { it.attributeId == named }
                    ?: entry.copy(attributeId = named, value = OriginalValue.Version(1))).copy(causes = causes(p1, p2)))
        }
        steps(id)
        return id
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (3) Satz 1 die Urheber aller direkt gelesenen Positionen am Eintrag jedes Felds
     * @spec SPEC-402 Nr. 7 e) Feldursachen eines Befehls mit mehreren Feldern
     */
    @Test
    fun `jeder Eintrag traegt die Urheber aller gelesenen Positionen`() {
        for (fields in listOf(listOf(known, open), listOf(open, known))) {
            for (author in Author.entries) for (reads in listOf("bekannt", "offen", "gerechnet")) {
                val name = "${fields.map { it.first }}, $author, $reads"
                val id = written(fields, author, reads)
                val entries = entries(id).takeLast(2)
                assertEquals(setOf("bekannt", "offen"), entries.map { it.attributeId }.toSet(), name)
                assertEquals(OriginalValue.Open, entries.single { it.attributeId == "offen" }.value, name)
                entries.forEach { assertTrue(p2 in it.causes.actors, name) }
                applied.clear()
                assertEquals(StepOutcome.FAILED, stepAssign(id), name)
                assertEquals(emptyList<Any>(), applied, name)
            }
        }
    }

    /** @spec SPEC-401 Nr. 4 a) (3) ein Eintrag an einer ungelesenen Position bleibt außer Betracht */
    @Test
    fun `der Eintrag einer ungelesenen Position zaehlt nicht`() {
        fresh()
        answer = { it }
        val id = ownOpen(update("merken", known, open))
        steps(id)
        entries(id).takeLast(2).forEach { assertTrue(p2 !in it.causes.actors) }
    }
}
