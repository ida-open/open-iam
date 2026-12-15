package io.github.pt9912.openiam.iam.types.access

import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import java.util.ServiceLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Der Provider des Zugriffstypartefakts. Die Referenzanwendung hält in `TypartefakteTest` die
 * Deklaration der Typen gegen die Typregistratur.
 */
class AccessTypesTest {
    /** @spec SPEC-253 Nr. 7 ServiceLoader-Registrierung mit role und access_offer */
    @Test
    fun `der Provider ist über ServiceLoader der einzige und nennt role und access_offer`() {
        assertEquals(
            listOf(listOf<Class<*>>(Role::class.java, AccessOffer::class.java)),
            ServiceLoader.load(TypeModuleProvider::class.java).map { it.types },
        )
    }
}
