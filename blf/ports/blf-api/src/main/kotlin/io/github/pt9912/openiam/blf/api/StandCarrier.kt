package io.github.pt9912.openiam.blf.api

/** Wert eines Trägers einschließlich der Angaben zur Bestätigung (SPEC-441 Nr. 4 g)). */
data class StandCarrier(
    val causes: CauseSet,
    val setup: Boolean = false,
    val confirmedFrom: ConfirmedFrom? = null,
    val confirmedBy: Set<ActorRecord> = emptySet(),
) {
    fun read(stand: StandKey, usedVersion: Long?): CauseSet {
        require(usedVersion == null || stand is StandKey.Position)
        val version = (confirmedFrom as? ConfirmedFrom.Version)?.version
        return if (version != null && usedVersion != null && usedVersion < version)
            CauseSet.of(causes.origins, causes.actors, unknown = true)
        else causes
    }

    fun united(other: CauseSet): StandCarrier = copy(causes = CauseSet.of(
        java.util.Set.copyOf(causes.origins + other.origins), java.util.Set.copyOf(causes.actors + other.actors),
        causes.unknown || other.unknown,
    ))

    fun confirmed(stand: StandKey, actors: CauseSet, from: ConfirmedFrom): StandCarrier {
        require((stand is StandKey.Position) == (from is ConfirmedFrom.Version))
        require(actors.origins == setOf(CauseOrigin.CAUSES_CONFIRMATION) && !actors.unknown)
        require(actors.actors.all { it.onlyBy == null && !it.checked && it.exemptAt == null })
        return copy(
            causes = CauseSet.of(causes.origins + actors.origins, causes.actors + actors.actors),
            confirmedFrom = from,
            confirmedBy = confirmedBy + actors.actors,
        )
    }

    /** Die Versionsgrenze von `$id` gilt für abgeleitete Positionen. Bestätigende gehören zum eigenen Träger. */
    fun inherited(stand: StandKey) = StandCarrier(
        causes, confirmedFrom = if (stand is StandKey.Position) confirmedFrom else null,
    )
}

fun StandKey.subject(): CauseSubject = when (this) {
    is StandKey.Position -> CauseSubject.Object(objectId)
    is StandKey.Edges -> CauseSubject.Object(sourceId)
    is StandKey.Assignments -> CauseSubject.Object(identityId)
    is StandKey.Link -> CauseSubject.Object(identityId)
    is StandKey.Offers -> CauseSubject.Relation(relationTypeId)
    is StandKey.Protection -> CauseSubject.Member(typeId, memberId)
}

/** Träger eines Gegenstands, ergänzt um die Positionen und Kantenmengen seines Typs (SPEC-441 Nr. 4 g) (7)). */
fun CauseSubject.stands(own: Set<StandKey>, members: Set<StandMember>): Set<StandKey> {
    if (this !is CauseSubject.Object) {
        require(members.isEmpty())
        return own
    }
    val anchor = own.filterIsInstance<StandKey.Position>().firstOrNull { it.attributeId == null } ?: return own
    return own + members.map {
        when (it) {
            is StandMember.Attribute -> StandKey.Position(anchor.typeId, objectId, it.attributeId)
            is StandMember.Relation -> StandKey.Edges(anchor.typeId, objectId, it.relationTypeId)
        }
    }
}
