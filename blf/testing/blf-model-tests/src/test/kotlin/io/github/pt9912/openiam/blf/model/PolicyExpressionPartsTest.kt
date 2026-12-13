package io.github.pt9912.openiam.blf.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Teile eines Ausdrucks der Policy ohne Verstoß der Form.
 *
 * @spec SPEC-387 Nr. 9 b) (4)
 */
class PolicyExpressionPartsTest {
    private val name = """{"op": "attr", "source": "resource", "name": "name"}"""
    private val text = """{"op": "literal", "type": "TEXT", "value": "x"}"""
    private val same = """{"op": "eq", "args": [$name, $text]}"""
    private val unknown = """{"op": "matches", "args": [$name, $text]}"""

    private fun parts(json: String): Pair<List<String>, List<String>> {
        val reported = mutableListOf<String>()
        val parts = RulePackageReader.readPolicyExpressionParts(PackageJson.parse(json.toByteArray()), "$") {
            reported += it.path
        }
        return parts.map { it.path } to reported
    }

    /** Ohne Verstoß der Form ist der Ausdruck selbst der einzige Teil, und nichts wird gemeldet. */
    @Test
    fun `ein Ausdruck ohne Verstoss ist ein Teil`() {
        assertEquals(listOf("$") to emptyList<String>(), parts(same))
    }

    /** Ein Teilbaum neben einem Verstoß der Form bleibt ein Teil; der Knoten mit dem Verstoß und die darüber nicht. */
    @Test
    fun `die Teile neben einem Verstoss bleiben`() {
        val nested = """{"op": "or", "args": [$same, $unknown]}"""
        assertEquals(
            listOf("$.args[0].args[0]", "$.args[1]") to listOf("$.args[0].args[1].op"),
            parts("""{"op": "and", "args": [$nested, $same]}"""),
        )
    }

    /** Ein Knoten mit gültiger Funktion und einem Verstoß an sich (unbekanntes Feld, falsche Argumentzahl) hat Teile. */
    @Test
    fun `unter einem Knoten mit Verstoss an sich gibt es Teile`() {
        val (found, reported) = parts("""{"op": "and", "x": "1", "args": [$same, $same]}""")
        assertEquals(listOf("$.args[0]", "$.args[1]"), found)
        assertEquals(1, reported.size)
        val (arityFound, arityReported) = parts("""{"op": "eq", "args": [$name, $name, $text]}""")
        assertEquals(listOf("$.args[0]", "$.args[1]", "$.args[2]"), arityFound)
        assertEquals(1, arityReported.size)
    }

    /** Unter einer unbekannten Funktion und ohne Verstoß am Knoten selbst gibt es keine Teile. */
    @Test
    fun `unter einer unbekannten Funktion gibt es keine Teile`() {
        assertEquals(
            emptyList<String>() to listOf("$.op"),
            parts("""{"op": "nope", "args": [$same]}"""),
        )
    }

    /** Jenseits von `MAX_EXPRESSION_DEPTH` liefert die Suche nichts, auch wenn der Teilbaum für sich gültig wäre. */
    @Test
    fun `jenseits der Tiefe gibt es keine Teile`() {
        var deep = text
        repeat(RulePackageReader.MAX_EXPRESSION_DEPTH) { deep = """{"op": "not", "args": [$deep]}""" }
        val (found, reported) = parts(deep)
        assertEquals(emptyList<String>(), found)
        assertEquals(1, reported.size)
    }
}
