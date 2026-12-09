package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.AuditOrganisationChange
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.BoundObjectCreator
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.UnitWriteResult
import java.util.UUID

/** Anlage einer wurzelständigen Organisationseinheit (SPEC-337 Nr. 1 bis 4). */
fun interface OrganisationRootCommands {
    fun create(context: SecurityContext, commandId: String, name: String): UnitWriteResult
}

class OrganisationRootCreation : OrganisationRootCommands {
    private lateinit var creator: BoundObjectCreator

    fun binding() = ModuleObjectCreation(
        typeId = "org_unit",
        operation = "OrganisationPort.createUnit",
        managedPermission = "organisation.manage",
        auditDraft = { event ->
            val unitId = event.objectRef.id.takeIf { event.outcome == "EXECUTED" }?.let(UUID::fromString)
            event.copy(action = "ORGANISATION_CHANGE", organisation = AuditOrganisationChange("CREATE_UNIT", unitId = unitId))
        },
        bind = {
            check(!::creator.isInitialized)
            creator = it
        },
    )

    override fun create(context: SecurityContext, commandId: String, name: String): UnitWriteResult {
        val result = creator.create(context, commandId, mapOf("name" to TypedValue.Text(name)))
        return UnitWriteResult(result.objectId, result.version)
    }
}
