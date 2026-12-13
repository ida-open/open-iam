package io.github.pt9912.openiam.iam.types.provisioning

import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import java.util.ServiceLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Typ `account` des Typartefakts. Die Deklaration der Typen hält `TypartefakteTest` der Referenzanwendung gegen die
 * Typregistratur: Die Build-Datei eines Typartefakts kennt allein `blf-api`.
 */
class ProvisioningTypesTest {
    /**
     * @spec SPEC-253 Nr. 7
     */
    @Test
    fun `der Provider ist über ServiceLoader der einzige und nennt account`() {
        assertEquals(
            listOf(listOf<Class<*>>(Account::class.java)),
            ServiceLoader.load(TypeModuleProvider::class.java).map { it.types },
        )
    }

    /**
     * @spec SPEC-253 Nr. 10 b)
     */
    @Test
    fun `der Zustand eines Kontos kennt ACTIVE und DISABLED`() {
        assertEquals(listOf("ACTIVE", "DISABLED"), AccountState.entries.map { it.name })
    }
}
