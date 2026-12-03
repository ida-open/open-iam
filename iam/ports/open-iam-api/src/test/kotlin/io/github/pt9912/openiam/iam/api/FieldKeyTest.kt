package io.github.pt9912.openiam.iam.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import java.util.Locale
import org.junit.jupiter.api.Test

/** Vergleich der Feldschlüssel nach SPEC-509 Nr. 1. */
class FieldKeyTest {
    private val base = FieldKey("successfactors", "User.email")

    private fun assertSame(a: FieldKey, b: FieldKey) {
        assertTrue(a.sameAs(b), "$a gegen $b")
        assertTrue(b.sameAs(a), "$b gegen $a")
    }

    private fun assertDistinct(a: FieldKey, b: FieldKey) {
        assertFalse(a.sameAs(b), "$a gegen $b")
        assertFalse(b.sameAs(a), "$b gegen $a")
    }

    @Test
    fun `gleiches system und field ohne selector ist dieselbe Angabe`() {
        assertSame(base, FieldKey("successfactors", "User.email"))
    }

    @Test
    fun `system und field gelten ohne Gross- und Kleinschreibung`() {
        assertSame(base, FieldKey("SuccessFactors", "User.email"))
        assertSame(base, FieldKey("successfactors", "user.EMAIL"))
    }

    @Test
    fun `ein anderes system oder field ist eine andere Angabe`() {
        assertDistinct(base, FieldKey("ldap", "User.email"))
        assertDistinct(base, FieldKey("successfactors", "User.emailAddress"))
    }

    @Test
    fun `ein selector-Name mit verschiedenen Werten trennt die Angaben, auch wenn weitere Namen gleich sind`() {
        val home = base.copy(selector = mapOf("type" to "home"))
        assertDistinct(home, base.copy(selector = mapOf("type" to "business")))
        assertDistinct(home, base.copy(selector = mapOf("type" to "business", "primary" to "true")))
        assertDistinct(
            base.copy(selector = mapOf("primary" to "true", "type" to "home")),
            base.copy(selector = mapOf("primary" to "true", "type" to "business")),
        )
    }

    @Test
    fun `der Wert eines selector wird genau verglichen`() {
        assertDistinct(base.copy(selector = mapOf("type" to "Home")), base.copy(selector = mapOf("type" to "home")))
    }

    @Test
    fun `gleiche Werte, disjunkte Namen und ein leerer selector sind dieselbe Angabe`() {
        val home = base.copy(selector = mapOf("type" to "home"))
        assertSame(home, base.copy(selector = mapOf("type" to "home")))
        assertSame(home, base.copy(selector = mapOf("primary" to "true")))
        assertSame(home, base)
    }

    @Test
    fun `die Beziehung ist nicht transitiv`() {
        val home = base.copy(selector = mapOf("type" to "home"))
        val business = base.copy(selector = mapOf("type" to "business"))
        assertSame(home, base)
        assertSame(base, business)
        assertDistinct(home, business)
    }

    @Test
    fun `equals bleibt der genaue Vergleich der Werte`() {
        assertEquals(base, FieldKey("successfactors", "User.email", emptyMap()))
        assertFalse(base == FieldKey("SuccessFactors", "User.email"))
    }

    private fun system(name: String) = FieldKey(name, "f")

    @Test
    fun `der Vergleich haengt nicht von der Locale ab`() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertSame(FieldKey("SUCCESSFACTORS", "TITLE"), FieldKey("successfactors", "title"))
            assertSame(FieldKey("I", "I"), FieldKey("i", "i"))
        } finally {
            Locale.setDefault(before)
        }
    }

    @Test
    fun `die Abbildung geschieht je Zeichen, das dotlose i und das Kelvin-Zeichen gleichen ihr ASCII-Gegenstueck`() {
        assertSame(system("\u0131"), system("i"))
        assertSame(system("\u212A"), system("k"))
    }

    @Test
    fun `eine Zeichenfolge, die beim Abbilden ihre Laenge aendert, gleicht nicht`() {
        assertDistinct(system("stra\u00DFe"), system("STRASSE"))
        assertDistinct(system("\u00DF"), system("ss"))
    }

    @Test
    fun `NFC und NFD gleichen nicht, es wird nicht normalisiert`() {
        assertDistinct(system("\u00E9"), system("e\u0301"))
        assertSame(system("\u00E9"), system("\u00C9"))
    }

    private fun field(name: String) = FieldKey("successfactors", name)

    private fun typed(vararg entries: Pair<String, String>) = base.copy(selector = mapOf(*entries))

    @Test
    fun `die Randformen gelten fuer field wie fuer system`() {
        assertSame(field("User.Email"), field("user.email"))
        assertSame(field("Id"), field("\u0131d"))
        assertSame(field("Kelvin"), field("\u212Aelvin"))
        assertDistinct(field("Stra\u00DFe"), field("STRASSE"))
        assertDistinct(field("\u00E9"), field("e\u0301"))
    }

    @Test
    fun `die Randformen von field gelten auch unter tuerkischer Locale`() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertSame(field("User.Email"), field("user.email"))
            assertSame(field("Id"), field("\u0131d"))
        } finally {
            Locale.setDefault(before)
        }
    }

    @Test
    fun `selector-Namen und Werte zaehlen genau, eine leere Zeichenkette ist ein Wert`() {
        assertDistinct(typed("type" to "A"), typed("type" to "a"))
        assertDistinct(typed("type" to "A"), typed("type" to ""))
        assertSame(typed("type" to "A"), typed("kind" to "A"))
        assertSame(typed("type" to "A"), typed("Type" to "B"))
        assertSame(typed("type" to "A"), typed())
    }

    @Test
    fun `das Fehlen einer Eigenschaft ist kein Unterschied, verschiedene Werte der Eigenschaft sind einer`() {
        assertSame(typed("type" to "A"), typed())
        assertSame(typed(), typed("type" to "B"))
        assertDistinct(typed("type" to "A"), typed("type" to "B"))
    }
}
