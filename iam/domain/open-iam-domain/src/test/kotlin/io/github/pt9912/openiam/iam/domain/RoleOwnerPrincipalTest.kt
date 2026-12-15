package io.github.pt9912.openiam.iam.domain

import io.github.pt9912.openiam.blf.api.Actor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** `RoleOwnerPrincipal` liest die Aussteller- und Principal-Kennung aus einem kanonischen Owner-Eintrag. */
class RoleOwnerPrincipalTest {
    /** @spec SPEC-308 Nr. 1 b) Kanonisches Paar aus Aussteller und Principal */
    @Test
    fun `das kanonische Array nennt Aussteller und Principal`() {
        assertEquals(Actor("https://idp.example", "u-1"), RoleOwnerPrincipal.read("""["https://idp.example","u-1"]"""))
        assertEquals(Actor("i", "a\"b\\c"), RoleOwnerPrincipal.read("""["i","a\"b\\c"]"""))
    }

    /**
     * Leerraum und unnötige Maskierung bleiben bei der Auswertung ohne aufgelöstes Paar.
     *
     * @spec SPEC-308 Nr. 1 b) Nicht kanonische Schreibweisen des Owner-Paars
     */
    @Test
    fun `eine nicht kanonische Schreibweise desselben Arrays nennt keinen Principal`() {
        listOf("""[ "i","u"]""", """["i", "u"]""", """["i","u"] """, "[\"i\",\"\\u0075\"]").forEach { text ->
            assertNoPrincipal(text)
        }
    }

    /**
     * Ein Array hat genau zwei Elemente. Aussteller und Principal sind Zeichenketten.
     *
     * @spec SPEC-308 Nr. 1 b) Gestalt des Arrays aus zwei Zeichenketten
     */
    @Test
    fun `ein Array mit anderer Laenge, anderen Elementen oder kein Array nennt keinen Principal`() {
        listOf(
            """[]""", """["i"]""", """["i","u","x"]""", """[1,"u"]""", """["i",2]""", """[null,"u"]""", """["i",null]""",
            """{"issuer":"i","principalId":"u"}""", """"i"""",
        ).forEach { text ->
            assertNoPrincipal(text)
        }
    }

    /** @spec SPEC-308 Nr. 1 b) Ungültiger JSON-Text ergibt kein Owner-Paar */
    @Test
    fun `ein Text ohne JSON nennt keinen Principal`() {
        listOf("""["i","u"""", "", "i,u").forEach { text ->
            assertNoPrincipal(text)
        }
    }

    /**
     * Einzeln stehende Surrogate in Aussteller und Principal ergeben kein Owner-Paar. Ein Zeichen, das als gültiges
     * Surrogatpaar kodiert ist, gehört zum Aussteller. Die kanonische JSON-Form nach RFC 8785 gilt auch für
     * Paketdateien (SPEC-463 Nr. 3).
     *
     * @spec SPEC-308 Nr. 1 b) Wohlgeformte Zeichenketten im kanonischen Owner-Paar
     */
    @Test
    fun `ein einzelnes Surrogat in Aussteller oder Principal nennt keinen Principal`() {
        assertNoPrincipal("[\"i\uD800\",\"u\"]")
        assertNoPrincipal("[\"i\",\"u\uDC00\"]")
        assertEquals(Actor("i😀", "u"), RoleOwnerPrincipal.read("[\"i😀\",\"u\"]"))
    }

    /** Aus [text] wird kein Principal: `read` liefert `null` oder wirft. */
    private fun assertNoPrincipal(text: String) {
        assertNull(runCatching { RoleOwnerPrincipal.read(text) }.getOrNull(), text)
    }
}
