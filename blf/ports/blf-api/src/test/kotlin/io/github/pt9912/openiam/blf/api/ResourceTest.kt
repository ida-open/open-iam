package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

/** Welche Arten von `Resource` einen Typ führen. */
class ResourceTest {
    /**
     * Dass eine Art ohne Typ mit `IllegalArgumentException` abgewiesen wird, gilt so im Code; die Spezifikation nennt
     * sie nicht.
     *
     * @spec SPEC-382 Nr. 1 h)
     */
    @Test
    fun `OBJECT, NEW, ALL_OF_TYPE und ANY_OF_TYPE fuehren einen Typ und fehlen ohne ihn`() {
        val typed = listOf(ResourceKind.OBJECT, ResourceKind.NEW, ResourceKind.ALL_OF_TYPE, ResourceKind.ANY_OF_TYPE)
        for (kind in typed) {
            assertEquals("identity", Resource(kind, "identity").typeId)
            assertThrows<IllegalArgumentException> { Resource(kind, null) }
        }
    }

    /**
     * Dass `TENANT` und `RECORD` mit Typ oder Objekt mit `IllegalArgumentException` abgewiesen werden, gilt so im Code;
     * die Spezifikation nennt es nicht.
     *
     * @spec SPEC-383
     */
    @Test
    fun `TENANT und RECORD fuehren keinen Typ`() {
        assertEquals(ResourceKind.TENANT, Resource(ResourceKind.TENANT, null).kind)
        val record = Resource(ResourceKind.RECORD, null, recordKind = RecordKind.CAMPAIGN)
        assertEquals(RecordKind.CAMPAIGN, record.recordKind)
        for (kind in listOf(ResourceKind.TENANT, ResourceKind.RECORD)) {
            assertThrows<IllegalArgumentException> { Resource(kind, "identity", UUID(0, 1)) }
        }
    }
}
