package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

/** Zulässige Paare von Typ- und Objektkennung für jede Ressourcenart. */
class ResourceTest {
    private val id = UUID(0, 1)
    private val type = "identity"

    private fun checkForms(kind: ResourceKind, vararg accepted: Pair<String?, UUID?>) {
        val recordKind = if (kind == ResourceKind.RECORD) RecordKind.CAMPAIGN else null
        for (typeId in listOf(type, null)) {
            for (objectId in listOf(id, null)) {
                val form = typeId to objectId
                if (form in accepted) {
                    val resource = Resource(kind, typeId, objectId, recordKind = recordKind)
                    assertEquals(kind, resource.kind)
                    assertEquals(form, resource.typeId to resource.objectId)
                    assertEquals(recordKind, resource.recordKind)
                } else {
                    assertThrows<IllegalArgumentException>("$kind mit $form") {
                        Resource(kind, typeId, objectId, recordKind = recordKind)
                    }
                }
            }
        }
    }

    /** @spec SPEC-382 Nr. 1 h) Typ und Objekt der vier typgebundenen Arten */
    @Test
    fun `OBJECT, NEW, ALL_OF_TYPE und ANY_OF_TYPE fuehren einen Typ und fehlen ohne ihn`() {
        checkForms(ResourceKind.OBJECT, type to id)
        checkForms(ResourceKind.NEW, type to id, type to null)
        checkForms(ResourceKind.ALL_OF_TYPE, type to null)
        checkForms(ResourceKind.ANY_OF_TYPE, type to null)
    }

    /** @spec SPEC-382 Nr. 1 h) TENANT und RECORD ohne Typ und Objekt */
    @Test
    fun `TENANT und RECORD fuehren keinen Typ`() {
        checkForms(ResourceKind.TENANT, null to null)
        checkForms(ResourceKind.RECORD, null to null)
    }
}
