package io.github.pt9912.openiam.iam.types.identity

import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import java.util.ServiceLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Der Provider des Identitätstypartefakts. Die Referenzanwendung hält in `TypartefakteTest` die
 * Deklaration der Typen gegen die Typregistratur.
 */
class IdentityTypesTest {
    /** @spec SPEC-253 Nr. 7 ServiceLoader-Registrierung mit identity und org_unit */
    @Test
    fun `der Provider ist über ServiceLoader der einzige und nennt identity und org_unit`() {
        assertEquals(
            listOf(listOf<Class<*>>(Identity::class.java, OrgUnit::class.java)),
            ServiceLoader.load(TypeModuleProvider::class.java).map { it.types },
        )
    }
}
