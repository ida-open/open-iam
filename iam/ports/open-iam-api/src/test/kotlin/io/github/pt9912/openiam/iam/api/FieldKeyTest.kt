package io.github.pt9912.openiam.iam.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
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
}
