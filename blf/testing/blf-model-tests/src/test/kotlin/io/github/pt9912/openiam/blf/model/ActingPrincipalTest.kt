package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class ActingPrincipalTest {
    /**
     * Leer, allein Leerraum, einzelnes Surrogat und Nichtzeichen nennen in `issuer` wie in `principalId` nichts,
     * U+0000 allein in `issuer` nichts; der Aussteller `system` nennt mit keiner `principalId` einen Principal.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `eine Angabe ohne Aussteller oder Person und der Aussteller system nennen keinen Principal`() {
        val leerraum = listOf("", " ", "\u0009\u000D", "\u001C\u001F", "\u00A0", "\u2003", "\u2028", "\u2029")
        val zeichen = listOf("a\uD800", "\uDC00a", "a\uFDD0", "a\uFDEF", "a\uFFFE", "a\uFFFF", "a\uD83F\uDFFE")
        val angaben = (leerraum + zeichen).flatMap { listOf(Actor(it, "person"), Actor("aussteller", it)) } +
            Actor("a\u0000", "person") + Actor("system", "operator-binding") + Actor("system", "person")
        assertAll(angaben.map { { assertNull(ActingPrincipal.of(it), "$it") } } +
            { assertNull(ActingPrincipal.of(null)) })
    }

    /** @spec SPEC-357 Nr. 2 */
    @Test
    fun `jede andere Angabe nennt den Principal unveraendert`() {
        val angaben = listOf(
            Actor("https://issuer.example", "person"),
            Actor("aussteller", "a\u0000"),
            Actor("aussteller", "\u0000"),
            Actor("\u0085", "\u0085"),
            Actor(" system", "person"),
            Actor("System", "person"),
            Actor("aussteller", "system"),
            Actor("\uFDCF", "\uFDF0"),
            Actor("aussteller", "person-\uD83D\uDE00"),
        )
        assertAll(angaben.map { { assertEquals(it, ActingPrincipal.of(it)) } })
    }

    /**
     * Ausgeschlossen sind in beiden Feldern ein einzelnes Surrogat und ein Nichtzeichen, in `issuer` auch U+0000; leere
     * Felder, Leerraum, der Aussteller `system` und U+0000 in `principalId` tragen kein ausgeschlossenes Zeichen.
     *
     * @spec SPEC-382 Nr. 4
     */
    @Test
    fun `ausgeschlossen sind allein Zeichen und nicht leere Felder oder der Aussteller system`() {
        val zeichen = listOf("a\uD800", "\uDC00a", "a\uFDD0", "a\uFDEF", "a\uFFFE", "a\uFFFF", "a\uD83F\uDFFE")
        val ausgeschlossen = zeichen.flatMap { listOf(Actor(it, "person"), Actor("aussteller", it)) } +
            Actor("a\u0000", "person")
        val zulaessig = listOf(
            Actor("", ""), Actor(" ", "\u2003"), Actor("system", "person"), Actor("aussteller", "a\u0000"),
            Actor("\uFDCF", "\uD83D\uDE00"),
        )
        assertAll(ausgeschlossen.map { { assertFalse(ActingPrincipal.hasPermittedCharacters(it), "$it") } } +
            zulaessig.map { { assertTrue(ActingPrincipal.hasPermittedCharacters(it), "$it") } })
    }
}
