package io.github.pt9912.openiam.iam.types.access

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Typen `role` und `access_offer` des Typartefakts (SPEC-253 Nr. 10 a) und f)). */
class AccessTypesTest {
    @Test
    fun `der Provider ist über ServiceLoader der einzige und nennt role und access_offer`() {
        assertEquals(listOf(listOf<Class<*>>(Role::class.java, AccessOffer::class.java)), DeclarationReader.providers())
    }

    @Test
    fun `role trägt die Attribute des Rollenkatalogs und die Zuweisung`() {
        val valid = listOf("n", "d", listOf("p"), listOf("o"), true, listOf("s"), listOf("PERSON"), 1L)

        assertEquals("role extensible managed", DeclarationReader.header(Role::class.java))
        assertEquals(listOf("role_assignment -> identity 0..* managed hidden"), DeclarationReader.relations(Role::class.java))
        assertEquals(
            listOf(
                "name:String! @Unique @Size(1,255)", "description:String! @Size(1,1024)", "permissions:List<String>!",
                "owners:List<String>!", "approvalRequired:boolean!", "approvalStages:List<String>! @Size(1,3)",
                "identityKinds:List<String>!", "maxAssignmentDays:Long",
            ),
            DeclarationReader.attributes(Role::class.java, valid),
        )
    }

    @Test
    fun `access_offer trägt die Attribute des Angebots und keine Relation`() {
        val valid = listOf("n", "d", "r", true, listOf("s"), listOf("PERSON"), 1L, "x", "y")

        assertEquals("access_offer extensible managed", DeclarationReader.header(AccessOffer::class.java))
        assertEquals(emptyList<String>(), DeclarationReader.relations(AccessOffer::class.java))
        assertEquals(
            listOf(
                "name:String! @Size(1,255)", "description:String! @Size(1,1024)", "relationTypeId:String! @Unique",
                "approvalRequired:boolean!", "approvalStages:List<String>! @Size(1,3)",
                "identityKinds:List<String>!",
                "maxAccessDays:Long", "responsibleRelationTypeId:String", "displayAttributeId:String",
            ),
            DeclarationReader.attributes(AccessOffer::class.java, valid),
        )
    }
}
