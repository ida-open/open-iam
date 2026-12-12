package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.persistence.postgresql.Principalpaar
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Testtyp `Principalpaar` der Persistenz gegen das Modul `open-iam-identity`: Für kurze, lange und mit
 * Anführungszeichen, Rückstrich und U+0000 belegte Paare gleichen seine Felder denen von `PrincipalPair.records`.
 */
class PrincipalpaarKopplungTest {
    @Test
    fun `die Felder des Testtyps gleichen denen des Moduls`() {
        val long = (0 until 900).joinToString("") { String(Character.toChars(0x10000 + it * 31)) }
        val actors = listOf(
            Actor("https://idp.example", "user-1"),
            Actor(long, long.dropLast(2) + "ändern"),
            Actor("i\"ss\\uer", "p\u0000[x]"),
        )
        for (actor in actors) {
            assertEquals(PrincipalPair.records(actor), Principalpaar.records(actor.issuer, actor.principalId))
        }
    }
}
