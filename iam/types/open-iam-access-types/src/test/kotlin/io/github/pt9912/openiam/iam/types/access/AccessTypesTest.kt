package io.github.pt9912.openiam.iam.types.access

import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import java.util.ServiceLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Typen `role` und `access_offer` des Typartefakts (SPEC-253 Nr. 7). Die Deklaration der Typen hält `TypartefakteTest` der Referenzanwendung gegen die
 * Typregistratur: Die Build-Datei eines Typartefakts kennt allein `blf-api`.
 */
class AccessTypesTest {
    @Test
    fun `der Provider ist über ServiceLoader der einzige und nennt role und access_offer`() {
        assertEquals(
            listOf(listOf<Class<*>>(Role::class.java, AccessOffer::class.java)),
            ServiceLoader.load(TypeModuleProvider::class.java).map { it.types },
        )
    }
}
