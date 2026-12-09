package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.RelationPortAccess

/**
 * Die Kennzeichnungen der Typen und Relationen als eigene unveränderliche Sicht neben den Snapshots (SPEC-253
 * Nr. 12 d)): Sie gehen nicht in Snapshot, kanonische Form und Version ein und gelten für die Installation, nicht je
 * Mandant. Eine Relation steht mit ihren Werten, auch wenn sie keine Kennzeichnung trägt.
 */
class TypeMarkings internal constructor(
    managedTypes: Set<String>,
    participantRequiredTypes: Set<String>,
    relations: Map<Pair<String, String>, RelationPortAccess>,
) {
    val managedTypes: Set<String> = java.util.Set.copyOf(managedTypes)
    val participantRequiredTypes: Set<String> = java.util.Set.copyOf(participantRequiredTypes)
    private val relations: Map<Pair<String, String>, RelationPortAccess> = java.util.Map.copyOf(relations)

    fun isManaged(typeId: String): Boolean = typeId in managedTypes

    fun isParticipantRequired(typeId: String): Boolean = typeId in participantRequiredTypes

    /** Die Kennzeichnungen der Relation [relationId] am Typ [typeId]; `null`, wenn der Typ sie nicht deklariert. */
    fun relation(typeId: String, relationId: String): RelationPortAccess? = relations[typeId to relationId]
}
