package io.github.pt9912.openiam.iam.types.access

import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.Managed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.Unique

/**
 * Rolle des Rollenkatalogs (SPEC-253 Nr. 10 a), SPEC-308 Nr. 1); erweiterbar, verwaltet. `approvalStages` ist die
 * Textliste der Stufen in der Form nach SPEC-308 Nr. 1 c) (4), `maxAssignmentDays` eine ganze Zahl oder nicht
 * gesetzt; die Untergrenze 1 prüft der Anwendungsfall (SPEC-308 Nr. 1 d)). `role_assignment` ist die Zuweisung an
 * eine Identität.
 */
@ObjectType(id = "role")
@Extensible
@Managed
@Relation(id = "role_assignment", target = "identity", min = 0, managed = true, readableViaObjectPorts = false)
data class Role(
    @Unique @Size(min = 1, max = 255) val name: String,
    @Size(min = 1, max = 1024) val description: String,
    val permissions: List<String>,
    val owners: List<String>,
    val approvalRequired: Boolean,
    @Size(min = 1, max = 3) val approvalStages: List<String>,
    val identityKinds: List<String>,
    val maxAssignmentDays: Long?,
)

/** Zugriffsangebot (SPEC-253 Nr. 10 f), SPEC-423); erweiterbar, verwaltet, ohne Relationen des Typartefakts. */
@ObjectType(id = "access_offer")
@Extensible
@Managed
data class AccessOffer(
    @Size(min = 1, max = 255) val name: String,
    @Size(min = 1, max = 1024) val description: String,
    @Unique val relationTypeId: String,
    val approvalRequired: Boolean,
    @Size(min = 1, max = 3) val approvalStages: List<String>,
    val identityKinds: List<String>,
    val maxAccessDays: Long?,
    val responsibleRelationTypeId: String?,
    val displayAttributeId: String?,
)
