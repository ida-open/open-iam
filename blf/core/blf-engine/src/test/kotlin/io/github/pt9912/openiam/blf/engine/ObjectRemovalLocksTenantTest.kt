package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Die Sperren vor dem Löschen eines Objekts nennen Speicher und Teilnehmern den Mandanten des Aufrufs.
 *
 * Der Aufbau der Fälle: Das Objekt des Mandanten `a` trägt dieselbe Kennung wie ein Objekt des Mandanten `b` mit
 * anderem Stand. Der Speicher nimmt allein den Mandanten des Geltungsraums (`ScopeViolation` sonst) und liefert je
 * Mandant nur dessen Zeilen.
 */
internal class ObjectRemovalLocksTenantTest {
    private val own = TenantId("a")
    private val foreign = TenantId("b")
    private val state = InMemoryState().apply { tenants += own; tenants += foreign }
    private val id = UUID(0, 1)
    private val note = SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)), emptyList())
    private var declarations: DeletionDeclarations? = null
    private val catalog = object : CatalogView by StubCatalog(listOf(note)) {
        override fun deletionDeclarations(typeId: String) = declarations
    }
    private val lockedFor = mutableListOf<TenantId>()
    private val writer = ObjectRelationWriter(
        InMemoryObjects(state), catalog, PermissionAuthorization(state), null, { _, _ -> null }, UUID::randomUUID,
    ) { _, tenantId, _ -> lockedFor += tenantId }
    private val tx = object : Transaction {
        override val scope: TransactionScope = TransactionScope.Tenant(own)
    }

    init {
        state.objects[Triple(own, "note", id)] = ObjectInstance(own, id, "note", "", 1, emptyMap())
        state.objects[Triple(foreign, "note", id)] = ObjectInstance(foreign, id, "note", "", 7, emptyMap())
    }

    /**
     * Ein Typ ohne Löschdeklaration liest das Objekt im Mandanten des Aufrufs, nicht das gleicher Kennung des
     * Mandanten `b`.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 6
     */
    @Test
    fun `ein Typ ohne Loeschdeklaration liest das Objekt im Mandanten des Aufrufs`() {
        val locks = writer.prepareObjectRemoval(tx, own, id, note)
        assertEquals(1L, locks.stored?.version)
        assertNull(locks.declarations)
        assertEquals(emptyList<TenantId>(), lockedFor)
    }

    /**
     * Ein Typ mit Pflichtteilnehmer sperrt das Objekt im Mandanten des Aufrufs und nennt ihn dem Teilnehmer vor den
     * Objekten.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 2 b)
     */
    @Test
    fun `ein Typ mit Pflichtteilnehmer sperrt das Objekt im Mandanten des Aufrufs`() {
        declarations = DeletionDeclarations(true, emptyList())
        val locks = writer.prepareObjectRemoval(tx, own, id, note)
        assertEquals(1L, locks.stored?.version)
        assertEquals(listOf(own), lockedFor)
    }
}
