package io.github.pt9912.openiam.iam.types.identity

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Typen `identity` und `org_unit` des Typartefakts (SPEC-253 Nr. 7, Nr. 10 e), SPEC-337 Nr. 1). */
class IdentityTypesTest {
    @Test
    fun `der Provider ist über ServiceLoader der einzige und nennt identity und org_unit`() {
        assertEquals(listOf(listOf<Class<*>>(Identity::class.java, OrgUnit::class.java)), DeclarationReader.providers())
    }

    @Test
    fun `identity ist erweiterbar und trägt die drei Relationen`() {
        assertEquals("identity extensible participantRequired", DeclarationReader.header(Identity::class.java))
        assertEquals(
            listOf(
                "identity_unit -> org_unit 0..1 managed hidden",
                "identity_manager -> identity 0..1 managed removedWithTarget hidden",
                "identity_responsible -> identity 0..1 managed removedWithTarget hidden",
            ),
            DeclarationReader.relations(Identity::class.java),
        )
        assertEquals(emptyList<String>(), DeclarationReader.attributes(Identity::class.java, emptyList()))
    }

    @Test
    fun `org_unit hat den Namen als Pflichttext, ist nicht erweiterbar und hat eine übergeordnete Einheit`() {
        assertEquals("org_unit managed", DeclarationReader.header(OrgUnit::class.java))
        assertEquals(listOf("org_unit_parent -> org_unit 0..1 managed hidden"), DeclarationReader.relations(OrgUnit::class.java))
        assertEquals(
            listOf("name:String! @Size(1,255)"),
            DeclarationReader.attributes(OrgUnit::class.java, listOf("n")),
        )
    }
}
