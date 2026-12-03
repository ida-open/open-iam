package io.github.pt9912.openiam.iam.types.provisioning

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Typ `account` des Typartefakts (SPEC-253 Nr. 10 b)). */
class ProvisioningTypesTest {
    @Test
    fun `der Provider ist über ServiceLoader der einzige und nennt account`() {
        assertEquals(listOf(listOf<Class<*>>(Account::class.java)), DeclarationReader.providers())
    }

    @Test
    fun `account trägt die Attribute des Kontos und die Relation zur Identität`() {
        val valid = listOf("t", "e", AccountState.ACTIVE, false, false, "s")

        assertEquals("account extensible managed", DeclarationReader.header(Account::class.java))
        assertEquals(listOf("account_of -> identity 1..1 managed"), DeclarationReader.relations(Account::class.java))
        assertEquals(
            listOf(
                "targetId:String!", "externalId:String!", "state:AccountState!", "activationPending:Boolean",
                "serviceAccount:boolean!", "stableId:String",
            ),
            DeclarationReader.attributes(Account::class.java, valid),
        )
    }

    @Test
    fun `der Zustand eines Kontos kennt ACTIVE und DISABLED`() {
        assertEquals(listOf("ACTIVE", "DISABLED"), AccountState.entries.map { it.name })
    }
}
