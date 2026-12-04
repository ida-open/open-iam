package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.Defect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** `OSR-CT-01` besteht gegen das Double und wird rot, wenn der Speicher den Mandanten des Datensatzes nicht prüft. */
class ObjectStoreRecordTenantTest {
    @Test
    fun `der Fall besteht gegen den vertragskonformen Speicher`() {
        ObjectPortMemoryContracts.runRecordTenant(null).assertPassed()
    }

    @Test
    fun `ein Speicher ohne Pruefung des Mandanten im Datensatz faerbt den Fall rot`() {
        val report = ObjectPortMemoryContracts.runRecordTenant(Defect.ARGUMENT_TENANT_IGNORED)
        assertEquals(listOf("OSR-CT-01"), report.failures.map { it.fixtureId })
        assertEquals(emptyList<String>(), report.errors.map { it.fixtureId })
    }
}
