package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.catalog.StaticCatalog
import io.github.pt9912.openiam.blf.catalog.assertImmutable
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Kennzeichnungen als eigene Sicht neben den Snapshots. */
class TypeMarkingsTest {
    private val registry = TypeRegistry.register(listOf(MarkedModule()))
    private val markings = registry.markings

    /** @spec SPEC-253 Nr. 12 d) */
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

    /** @spec SPEC-253 Nr. 12 d) */
    @Test
    fun `je Relation stehen managed, removedWithTarget und readableViaObjectPorts`() {
        fun marking(typeId: String, relationId: String) = markings.relation(typeId, relationId)
        assertEquals(RelationMarking(true, false, false), marking("identity", "identity_unit"))
        assertEquals(RelationMarking(true, true, false), marking("identity", "identity_manager"))
        assertEquals(RelationMarking(true, true, false), marking("identity", "identity_responsible"))
        assertEquals(RelationMarking(true, false, false), marking("org_unit", "org_unit_parent"))
        assertEquals(RelationMarking(true, false, false), marking("role", "role_assignment"))
        assertEquals(RelationMarking(true, false, true), marking("account", "account_of"))
        assertEquals(RelationMarking(false, false, true), marking("plain", "plain_to_identity"))
    }

    /** @spec SPEC-253 Nr. 12 d) */
    @Test
    fun `eine Relation, die der Typ nicht deklariert, hat keine Kennzeichnung`() {
        assertNull(markings.relation("role", "identity_unit"))
        assertNull(markings.relation("identity", "unknown"))
        assertNull(markings.relation("unknown", "identity_unit"))
    }

    /** @spec SPEC-253 Nr. 12 d) */
    @Test
    fun `die Kennzeichnungen gehen nicht in den Snapshot ein`() {
        val unmarked = TypeRegistry.register(listOf(UnmarkedModule()))
        assertEquals(registry.snapshot("role"), unmarked.snapshot("role"))
        assertTrue(registry.markings.isManaged("role"))
        assertFalse(unmarked.markings.isManaged("role"))
        assertEquals(RelationMarking(true, false, false), registry.markings.relation("role", "role_assignment"))
        assertEquals(RelationMarking(false, false, true), unmarked.markings.relation("role", "role_assignment"))
    }

    /** @spec SPEC-440 Nr. 6 i) */
    @Test
    fun `Löschdeklarationen enthalten eingehende Arten fremder und gleicher Quelltypen samt Markierungen`() {
        val catalog = StaticCatalog(registry.snapshots, registry)
        val identity = checkNotNull(catalog.deletionDeclarations("identity"))
        assertTrue(identity.participantRequired)
        val incoming = identity.incomingRelations.map { it.definition.relationId to it.sourceTypeId }
        assertEquals(mapOf(
            "identity_manager" to "identity", "identity_responsible" to "identity", "role_assignment" to "role",
            "account_of" to "account", "plain_to_identity" to "plain",
        ), incoming.toMap())
        assertEquals(incoming.map { it.first }.toSet().size, incoming.size)
        assertEquals(setOf("identity_manager", "identity_responsible"),
            identity.incomingRelations.filter { it.removedWithTarget }.map { it.definition.relationId }.toSet())
        val plain = checkNotNull(catalog.deletionDeclarations("plain"))
        assertFalse(plain.participantRequired)
        assertTrue(plain.incomingRelations.isEmpty())
    }

    /** @spec SPEC-440 Nr. 6 i) */
    @Test
    fun `ein veröffentlichter Teilausschnitt behält die vollständige Rückwärtssicht seiner Registry`() {
        val snapshots = listOf(checkNotNull(registry.snapshot("identity")))
        val scoped = StaticCatalog(snapshots, registry)
        val full = StaticCatalog(registry.snapshots, registry)
        assertEquals(full.deletionDeclarations("identity"), scoped.deletionDeclarations("identity"))
        assertNull(scoped.relation("role_assignment"))
        assertNull(scoped.deletionDeclarations("plain"))
        assertNull(StaticCatalog(snapshots).deletionDeclarations("identity"))
    }

    /** @spec SPEC-253 Nr. 12 d) */
    @Test
    fun `die Sicht ist unveränderlich`() {
        assertImmutable(markings.managedTypes)
        assertImmutable(markings.participantRequiredTypes)
    }
}
