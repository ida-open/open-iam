package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.BoundObjectCreator
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.IdentityWriteResult

/** Anlage einer Person ohne Organisation, Vorgesetzte oder Datierung (SPEC-338 Nr. 2). */
fun interface PersonCreationCommands {
    fun create(context: SecurityContext, commandId: String, properties: Map<String, TypedValue>): IdentityWriteResult
}

class PersonCreation : PersonCreationCommands {
    private lateinit var creator: BoundObjectCreator

    fun binding() = ModuleObjectCreation(
        typeId = "identity",
        operation = "IdentityPort.create",
        bind = {
            check(!::creator.isInitialized)
            creator = it
        },
    )

    override fun create(
        context: SecurityContext, commandId: String, properties: Map<String, TypedValue>,
    ): IdentityWriteResult {
        val result = creator.create(context, commandId, properties)
        return IdentityWriteResult(result.objectId, result.version)
    }
}
