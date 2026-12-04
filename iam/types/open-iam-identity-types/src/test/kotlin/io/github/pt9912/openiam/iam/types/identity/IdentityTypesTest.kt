package io.github.pt9912.openiam.iam.types.identity

import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import java.util.ServiceLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Typen `identity` und `org_unit` des Typartefakts (SPEC-253 Nr. 7). Die Deklaration der Typen hält `TypartefakteTest` der Referenzanwendung gegen die
 * Typregistratur: Die Build-Datei eines Typartefakts kennt allein `blf-api`.
 */
class IdentityTypesTest {
    @Test
    fun `der Provider ist über ServiceLoader der einzige und nennt identity und org_unit`() {
        assertEquals(
            listOf(listOf<Class<*>>(Identity::class.java, OrgUnit::class.java)),
            ServiceLoader.load(TypeModuleProvider::class.java).map { it.types },
        )
    }
}
