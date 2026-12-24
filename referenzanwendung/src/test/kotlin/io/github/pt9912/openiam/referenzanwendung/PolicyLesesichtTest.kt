package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PolicyLesesichtTest {
    private val tenant = TenantId("werkstatt")
    private val scope = TransactionScope.Tenant(tenant)
    private val tx = LocalTransaction(scope)
    private val type = BlfModelComposition.TYPE
    private val first = person("a1000000-1b01-4199-8c11-000000000001", "Ada")
    private val second = person("a1000000-1b01-4199-8c11-000000000002", "Ida")
    private val absent = UUID.fromString("a1000000-1b01-4199-8c11-000000000003")
    private val objects = ObjectReads(listOf(first, second))
    private val policy = BlfObjectPolicyData(objects)

    /** @spec SPEC-388 Nr. 1 und 7 Eine Objektsicht übernimmt Mandant, Transaktion, Anker und Limit. */
    @Test
    fun `Objektsicht liest Treffer und Seite im selben Mandantenstand`() {
        val view = policy.view(tx, scope, null)

        assertEquals(scope, view.scope)
        assertSame(tx, view.transaction)
        assertEquals(first, view.find(type, first.id))
        assertNull(view.find(type, absent))
        assertEquals(listOf(second), view.page(type, first.id, 1))
        assertEquals(listOf(Page(tx, tenant, type, first.id, 1)), objects.pages)
        assertEquals(
            listOf(Find(tx, tenant, type, first.id, false), Find(tx, tenant, type, absent, false),
                Find(tx, tenant, type, second.id, false)),
            objects.finds,
        )
    }

    /**
     * @spec SPEC-388 Nr. 1 und 7 Abweichende Mandantengeltung endet vor dem Lesen.
     * Der installationsweite Parameter wird in diesem mandantengebundenen Adapter ebenfalls abgewiesen.
     */
    @Test
    fun `Abweichender oder installationsweiter Geltungsraum endet vor Objektabfragen`() {
        assertThrows<ScopeViolation> { policy.view(tx, TransactionScope.Tenant(TenantId("labor")), null) }
        assertThrows<ScopeViolation> {
            policy.view(LocalTransaction(TransactionScope.Installation), TransactionScope.Installation, null)
        }

        assertTrue(objects.finds.isEmpty())
        assertTrue(objects.pages.isEmpty())
    }

    /** Der Hilfsadapter des Referenzprofils meldet die fehlende Bindung für Relationen und für Formen je Wert. */
    @Test
    fun `Die begrenzte Objektsicht meldet den fehlenden Relationsport`() {
        val unused = RestrictedRelationSource { _, _, _ -> throw AssertionError("Kein Relationsport gebunden") }
        val view = policy.view(tx, scope, null)

        val failures = listOf(
            assertThrows<BlfException> { policy.view(tx, scope, unused) },
            assertThrows<BlfException> { view.count("team_mitglied", first.id, RelationEnd.TARGET) },
            assertThrows<BlfException> { view.relations("team_mitglied", first.id, RelationEnd.TARGET, null, 2) },
            assertThrows<BlfException> { view.valueEqualityForms(type, first.id, "x_alias", "D1.k1.A") },
        )

        assertEquals(List(4) { ErrorCode.PORT_NOT_CONFIGURED }, failures.map { it.code })
        assertTrue(objects.finds.isEmpty())
        assertTrue(objects.pages.isEmpty())
    }

    /** Die leere Sicht der festen Zuteilung führt die Transaktion und den Geltungsraum des Aufrufs. */
    @Test
    fun `Die feste Zuteilung erhält eine leere Aufrufsicht im Mandanten`() {
        val view = NoPolicyData.view(tx, scope, null)

        assertEquals(scope, view.scope)
        assertSame(tx, view.transaction)
        assertNull(view.find(type, absent))
        assertEquals(emptyList<ObjectInstance>(), view.page(type, null, 2))
        assertNull(view.valueEqualityForms(type, absent, "x_alias", "D1.k1.A"))
        assertEquals(0L, view.count("team_mitglied", absent, RelationEnd.TARGET))
        assertTrue(view.relations("team_mitglied", absent, RelationEnd.TARGET, null, 2).isEmpty())
    }

    private fun person(id: String, name: String) = ObjectInstance(
        tenant, UUID.fromString(id), type, BlfModelComposition.snapshot.version, 1,
        mapOf("x_given_name" to TypedValue.Text(name)),
    )

    private class LocalTransaction(override val scope: TransactionScope) : Transaction
    private data class Find(val tx: Transaction, val tenant: TenantId, val type: String, val id: UUID, val lock: Boolean)
    private data class Page(val tx: Transaction, val tenant: TenantId, val type: String, val after: UUID?, val limit: Int)

    private class ObjectReads(private val instances: List<ObjectInstance>) : ObjectStoreReads {
        val finds = mutableListOf<Find>()
        val pages = mutableListOf<Page>()

        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean):
            ObjectInstance? {
            finds += Find(tx, tenantId, typeId, objectId, forUpdate)
            return instances.singleOrNull { it.id == objectId }
        }

        override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int): List<ObjectEntry> {
            pages += Page(tx, tenantId, typeId, after, limit)
            return instances.filter { after == null || it.id > after }.take(limit).map { ObjectEntry(it.id, it.version) }
        }

        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): Nothing =
            throw AssertionError("Die Lesesicht erhält den Typ vom Aufrufer")

        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): Nothing =
            throw AssertionError("Die Sicht fragt aktuelle Objekte ab")

        override fun pageByValue(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, match: ValueMatch,
            values: List<ObjectValue>, after: UUID?, limit: Int,
        ): Nothing = throw AssertionError("Die Probe liest eine Objektseite")
    }
}
