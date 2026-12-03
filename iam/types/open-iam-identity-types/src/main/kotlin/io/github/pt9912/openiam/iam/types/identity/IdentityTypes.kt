package io.github.pt9912.openiam.iam.types.identity

import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.Managed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ParticipantRequired
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size

/**
 * Identität (SPEC-253 Nr. 7, Nr. 10 d)); erweiterbar, teilnehmerpflichtig. Die Spezifikation legt am Typ keine
 * Attribute des Frameworks fest, die Art der Identität ist kein Attribut (SPEC-338 Nr. 1). Relationen: Zugehörigkeit,
 * Vorgesetzte und Verantwortliche (SPEC-337 Nr. 1, SPEC-338 Nr. 3).
 */
@ObjectType(id = "identity")
@Extensible
@ParticipantRequired
@Relation(
    id = "identity_unit", target = "org_unit", min = 0, max = 1, managed = true, readableViaObjectPorts = false,
)
@Relation(
    id = "identity_manager", target = "identity", min = 0, max = 1, managed = true, removedWithTarget = true,
    readableViaObjectPorts = false,
)
@Relation(
    id = "identity_responsible", target = "identity", min = 0, max = 1, managed = true, removedWithTarget = true,
    readableViaObjectPorts = false,
)
class Identity

/** Organisationseinheit (SPEC-337 Nr. 1); verwaltet, nicht erweiterbar, ein Name ist nicht eindeutig. */
@ObjectType(id = "org_unit")
@Managed
@Relation(
    id = "org_unit_parent", target = "org_unit", min = 0, max = 1, managed = true, readableViaObjectPorts = false,
)
data class OrgUnit(@Size(min = 1, max = 255) val name: String)
