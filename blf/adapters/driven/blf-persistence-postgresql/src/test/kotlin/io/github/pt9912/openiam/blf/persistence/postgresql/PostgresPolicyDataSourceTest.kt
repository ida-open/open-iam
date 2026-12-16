package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class PostgresPolicyDataSourceTest {
    private val source = PostgresPolicyDataSource(listOf(
        SchemaSnapshot("artikel", "", emptyList(), listOf(RelationDefinition("zubehoer", "artikel", 0, null))),
    ))
    private val objectId = UUID(0, 1)

    @Test
    fun `Installationssicht liefert für registrierte Typen keine Mandantendaten`() {
        val scope = TransactionScope.Installation
        val transaction = ProbeTransaction(scope)
        val view = source.view(transaction, scope, null)

        assertSame(transaction, view.transaction)
        assertEquals(scope, view.scope)
        assertEmpty(view, "artikel", "zubehoer")
    }

    @Test
    fun `Mandantensicht liefert für unregistrierte Typen leere Ergebnisse`() {
        val scope = TransactionScope.Tenant(TenantId("werkstatt"))
        val transaction = ProbeTransaction(scope)
        val view = source.view(transaction, scope, null)

        assertSame(transaction, view.transaction)
        assertEquals(scope, view.scope)
        assertEmpty(view, "notiz", "bezug")
    }

    private fun assertEmpty(view: PolicyReadView, typeId: String, relationTypeId: String) {
        assertNull(view.find(typeId, objectId))
        assertTrue(view.page(typeId, null, 2).isEmpty())
        for (end in listOf(RelationEnd.SOURCE, RelationEnd.TARGET)) {
            assertEquals(0L, view.count(relationTypeId, objectId, end))
            assertTrue(view.relations(relationTypeId, objectId, end, null, 2).isEmpty())
        }
    }
}
