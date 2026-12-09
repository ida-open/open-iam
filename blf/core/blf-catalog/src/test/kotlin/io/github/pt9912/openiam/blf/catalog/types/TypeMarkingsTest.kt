package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.catalog.assertImmutable
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Kennzeichnungen als eigene Sicht neben den Snapshots (SPEC-253 Nr. 12 d)). */
class TypeMarkingsTest {
    private val registry = TypeRegistry.register(listOf(MarkedModule()))
    private val markings = registry.markings

    @Test
    fun `die gesetzten Kennzeichnungen der Typen stehen in der Sicht`() {
        assertEquals(setOf("role", "account", "org_unit", "access_offer"), markings.managedTypes)
        assertEquals(setOf("identity"), markings.participantRequiredTypes)
        assertTrue(markings.isManaged("org_unit"))
        assertFalse(markings.isManaged("identity"))
        assertFalse(markings.isManaged("plain"))
        assertTrue(markings.isParticipantRequired("identity"))
        assertFalse(markings.isParticipantRequired("role"))
    }

    @Test
    fun `je Relation stehen managed, removedWithTarget und readableViaObjectPorts`() {
        fun marking(typeId: String, relationId: String) = markings.relation(typeId, relationId)
        assertEquals(RelationPortAccess(true, false, false), marking("identity", "identity_unit"))
        assertEquals(RelationPortAccess(true, true, false), marking("identity", "identity_manager"))
        assertEquals(RelationPortAccess(true, true, false), marking("identity", "identity_responsible"))
        assertEquals(RelationPortAccess(true, false, false), marking("org_unit", "org_unit_parent"))
        assertEquals(RelationPortAccess(true, false, false), marking("role", "role_assignment"))
        assertEquals(RelationPortAccess(true, false, true), marking("account", "account_of"))
        assertEquals(RelationPortAccess(false, false, true), marking("plain", "plain_to_identity"))
    }

    @Test
    fun `eine Relation, die der Typ nicht deklariert, hat keine Kennzeichnung`() {
        assertNull(markings.relation("role", "identity_unit"))
        assertNull(markings.relation("identity", "unknown"))
        assertNull(markings.relation("unknown", "identity_unit"))
    }

    @Test
    fun `die Kennzeichnungen gehen nicht in den Snapshot ein`() {
        val unmarked = TypeRegistry.register(listOf(UnmarkedModule()))
        assertEquals(registry.snapshot("role"), unmarked.snapshot("role"))
        assertTrue(registry.markings.isManaged("role"))
        assertFalse(unmarked.markings.isManaged("role"))
        assertEquals(RelationPortAccess(true, false, false), registry.markings.relation("role", "role_assignment"))
        assertEquals(RelationPortAccess(false, false, true), unmarked.markings.relation("role", "role_assignment"))
    }

    @Test
    fun `die Sicht ist unveränderlich`() {
        assertImmutable(markings.managedTypes)
        assertImmutable(markings.participantRequiredTypes)
    }
}
