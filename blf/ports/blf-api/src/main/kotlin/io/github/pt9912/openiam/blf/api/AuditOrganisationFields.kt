package io.github.pt9912.openiam.blf.api

import kotlin.reflect.KProperty1

/** Bindet die Organisationsgruppe an die Felder des ausgeführten oder abgewiesenen Befehls (SPEC-341 Nr. 3). */
internal fun AuditOrganisationChange.checkEvent(event: AuditEventDraft) {
    val operation = organisationOperations[transition]
        ?: throw IllegalArgumentException("organisation bezeichnet einen Übergang nach SPEC-341 Nr. 3")
    require(matchesAction(event, operation.action) && event.objectRef.kind == "OBJECT") {
        "organisation gehört zur passenden Organisationsaktion mit Objektbezug"
    }
    val referenceId = if (transition in UNIT_TRANSITIONS) unitId else identityId
    require(referenceId == null || event.objectRef.id == referenceId.toString()) {
        "Die Organisationsgruppe nennt die betroffene Einheit oder Identität"
    }
    require(sourceId == null || event.source?.sourceId == sourceId) {
        "Die Quellenkennung der Organisationsgruppe gehört zum bezeichneten Quellenlauf"
    }
    val present = organisationFields.filterTo(mutableSetOf()) { it.get(this) != null }
    when (event.outcome) {
        "EXECUTED" -> require(operation.matches(present) && transition != "MANAGED_WRITE") {
            "Die ausgeführte Organisationsaktion trägt die Felder ihres Übergangs"
        }
        "REJECTED" -> require(!event.reasonCode.isNullOrBlank() && present.all { it in operation.known }) {
            "Eine Organisationsabweisung trägt ihren Fehlercode und die bereits bekannten Kennungen"
        }
        else -> throw IllegalArgumentException("Die Organisationsaktion wird ausgeführt oder mit Grund abgewiesen")
    }
    if (transition == "MANAGED_WRITE") require(event.reasonCode == "MANAGED_TYPE_WRITE_REJECTED") {
        "MANAGED_WRITE erfasst den abgewiesenen direkten Schreibversuch auf einen verwalteten Typ"
    }
    require(transition != "CONFIRM" || matchesDormantLink(event.outcome == "EXECUTED")) {
        "Die ruhende Relation hat drei Kennungen, eine ruhende Stellung nur ihre Referenz"
    }
}

private fun AuditOrganisationChange.matchesAction(event: AuditEventDraft, expected: String): Boolean {
    if (transition != "MANAGED_WRITE") return event.action == expected
    if (event.action !in MANAGED_RELATION_ACTIONS.values) return false
    val typeId = event.objectRef.typeId
    val relationInReference = typeId?.takeIf(MANAGED_RELATION_ACTIONS::containsKey)
    if (relationInReference != null && relationTypeId != null && relationInReference != relationTypeId) return false
    if (event.action == "RESPONSIBLE_CHANGE" && (typeId == "org_unit" || unitId != null)) return false
    val relation = relationTypeId ?: relationInReference
    return relation == null || MANAGED_RELATION_ACTIONS[relation] == event.action
}

private fun AuditOrganisationChange.matchesDormantLink(executed: Boolean): Boolean {
    val relationParts = listOf(relationTypeId, linkSourceId, linkTargetId)
    return when (linkKind) {
        AuditDormantLinkKind.RELATION -> linkRef == null && (!executed || relationParts.all { it != null })
        null -> !executed && linkRef == null && relationParts.all { it == null }
        else -> relationParts.all { it == null } && (linkRef?.isUuidText() ?: !executed)
    }
}

private typealias OrganisationField = KProperty1<AuditOrganisationChange, Any?>

private data class OrganisationOperation(
    val action: String,
    val required: Set<OrganisationField> = emptySet(),
    val optional: Set<OrganisationField> = emptySet(),
    val known: Set<OrganisationField> = required + optional,
) {
    private val allowed = required + optional

    fun matches(fields: Set<OrganisationField>): Boolean = fields.containsAll(required) && fields.all { it in allowed }
}

private val identity = AuditOrganisationChange::identityId
private val unit = AuditOrganisationChange::unitId
private val parent = AuditOrganisationChange::parentUnitId
private val formerParent = AuditOrganisationChange::previousParentUnitId
private val manager = AuditOrganisationChange::managerId
private val formerManager = AuditOrganisationChange::previousManagerId
private val responsible = AuditOrganisationChange::responsibleId
private val formerResponsible = AuditOrganisationChange::previousResponsibleId
private val linkKind = AuditOrganisationChange::linkKind
private val linkRef = AuditOrganisationChange::linkRef
private val relation = setOf(AuditOrganisationChange::relationTypeId, AuditOrganisationChange::linkSourceId,
    AuditOrganisationChange::linkTargetId)
private val organisationFields = setOf(identity, unit, parent, formerParent, manager, formerManager, responsible,
    formerResponsible, linkKind, linkRef) + relation
private const val ORGANISATION_CHANGE = "ORGANISATION_CHANGE"
private val MANAGED_RELATION_ACTIONS = mapOf(
    "org_unit_parent" to ORGANISATION_CHANGE,
    "identity_unit" to ORGANISATION_CHANGE,
    "identity_manager" to ORGANISATION_CHANGE,
    "identity_responsible" to "RESPONSIBLE_CHANGE",
)
private val UNIT_TRANSITIONS = setOf("CREATE_UNIT", "RENAME_UNIT", "MOVE_UNIT", "DELETE_UNIT")
private val organisationOperations = mapOf(
    "CREATE_UNIT" to OrganisationOperation(ORGANISATION_CHANGE, setOf(unit), setOf(parent), emptySet()),
    "RENAME_UNIT" to OrganisationOperation(ORGANISATION_CHANGE, setOf(unit)),
    "MOVE_UNIT" to OrganisationOperation(ORGANISATION_CHANGE, setOf(unit), setOf(parent, formerParent),
        setOf(unit, formerParent)),
    "DELETE_UNIT" to OrganisationOperation(ORGANISATION_CHANGE, setOf(unit), setOf(formerParent)),
    "SET_UNIT" to OrganisationOperation(ORGANISATION_CHANGE, setOf(identity), setOf(unit), setOf(identity)),
    "SET_MANAGER" to OrganisationOperation(ORGANISATION_CHANGE, setOf(identity), setOf(manager, formerManager),
        setOf(identity, formerManager)),
    "REMOVE_RELATION" to OrganisationOperation(ORGANISATION_CHANGE, relation),
    "ASSIGN_RESPONSIBLE" to OrganisationOperation("RESPONSIBLE_CHANGE", setOf(identity, responsible),
        setOf(formerResponsible), setOf(identity, formerResponsible)),
    "RESPONSIBILITY_LOST" to OrganisationOperation("RESPONSIBLE_LOST", setOf(identity, formerResponsible)),
    "CONFIRM" to OrganisationOperation("DORMANT_LINK_CHANGE", setOf(identity, linkKind), relation + linkRef),
    "MANAGED_WRITE" to OrganisationOperation(ORGANISATION_CHANGE, known = setOf(identity, unit) + relation),
)
