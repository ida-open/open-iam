package io.github.pt9912.openiam.iam.domain

import io.github.pt9912.openiam.blf.api.Actor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Einträge von `role.owners` nach SPEC-308 Nr. 1 b) (LH-FA-38): je Eintrag das kanonische JSON-Array
 * `[issuer, principalId]`, kanonisch in der Form nach RFC 8785 wie in SPEC-463 Nr. 3. Allein diese Form nennt einen
 * Principal.
 *
 * Für jede andere Form prüfen die Fälle, dass `read` `null` liefert und nicht wirft.
 *
 * Grenze: Was mit einem Eintrag in anderer Form geschieht, sagt SPEC-308 Nr. 1 b) nicht. Dass `read` dann `null`
 * liefert und nicht wirft, ist die Erwartung aus dem Ist, keine Zusage der Spezifikation.
 */
class RoleOwnerPrincipalTest {
    /** SPEC-308 Nr. 1 b): Das kanonische Array aus zwei Zeichenketten nennt Aussteller und Principal. */
    @Test
    fun `das kanonische Array nennt Aussteller und Principal`() {
        assertEquals(Actor("https://idp.example", "u-1"), RoleOwnerPrincipal.read("""["https://idp.example","u-1"]"""))
        assertEquals(Actor("i", "a\"b\\c"), RoleOwnerPrincipal.read("""["i","a\"b\\c"]"""))
    }

    /** SPEC-308 Nr. 1 b), RFC 8785: Leerraum und ein unnötig maskiertes Zeichen sind nicht die kanonische Form. */
    @Test
    fun `eine nicht kanonische Schreibweise desselben Arrays nennt keinen Principal`() {
        listOf("""[ "i","u"]""", """["i", "u"]""", """["i","u"] """, "[\"i\",\"\\u0075\"]").forEach { text ->
            assertNull(RoleOwnerPrincipal.read(text), text)
        }
    }

    /** SPEC-308 Nr. 1 b): genau zwei Elemente, beide Zeichenketten, in einem Array. */
    @Test
    fun `ein Array mit anderer Laenge, anderen Elementen oder kein Array nennt keinen Principal`() {
        listOf(
            """[]""", """["i"]""", """["i","u","x"]""", """[1,"u"]""", """["i",2]""", """[null,"u"]""", """["i",null]""",
            """{"issuer":"i","principalId":"u"}""", """"i"""",
        ).forEach { text ->
            assertNull(RoleOwnerPrincipal.read(text), text)
        }
    }

    /** SPEC-308 Nr. 1 b): Ein Text, der kein JSON ist, ist kein kanonisches JSON-Array und nennt keinen Principal. */
    @Test
    fun `ein Text ohne JSON nennt keinen Principal`() {
        listOf("""["i","u"""", "", "i,u").forEach { text ->
            assertNull(RoleOwnerPrincipal.read(text), text)
        }
    }

    /** RFC 8785 verlangt wohlgeformten Text: ein einzelnes Surrogat im Aussteller oder im Principal ist kein Eintrag. */
    @Test
    fun `ein einzelnes Surrogat in Aussteller oder Principal nennt keinen Principal`() {
        assertNull(RoleOwnerPrincipal.read("[\"i\uD800\",\"u\"]"))
        assertNull(RoleOwnerPrincipal.read("[\"i\",\"u\uDC00\"]"))
        assertEquals(Actor("i😀", "u"), RoleOwnerPrincipal.read("[\"i😀\",\"u\"]"))
    }
}
