package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.FrameworkLog

/**
 * Prüfungen an den Objekt-Ports ohne Zugriff auf die Datenhaltung: Mandantenkontext und Form der Kennungen (SPEC-440
 * Nr. 5). Eine `typeId` oder `attributeId` außerhalb der Form nach SPEC-253 Nr. 2 weist ohne Audit-Ereignis ab; in ein
 * Ereignis gelangt damit allein eine Kennung dieser Form (SPEC-123 f)). Die Korrelationskennung folgt der installierten
 * Form (SPEC-042 h), SPEC-494); ihr Wert steht in keiner Fehlermeldung.
 */
internal class ObjectCallForm(
    private val initialized: () -> Boolean,
    private val correlationIds: CorrelationIdForm,
    clock: Clock,
) {
    private val barrier = ActivityBarrier(FrameworkLog(null, clock, ObjectComponent::class.java.name))

    /** Ein Befehl endet im Ausführungskontext einer Activity vor den Prüfungen der Form (SPEC-401 Nr. 3 d)). */
    fun command(
        operation: String, context: SecurityContext, commandId: String, typeId: String,
        attributeIds: Set<String> = emptySet(),
    ): TenantId {
        requireReady()
        barrier.check(operation, context)
        return check(context, commandId, typeId, attributeIds)
    }

    fun query(context: SecurityContext, typeId: String): TenantId {
        requireReady()
        return check(context, null, typeId, emptySet())
    }

    fun relationTypes(types: List<String>) {
        if (types.any { !IDENTIFIER.matches(it) }) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    private fun requireReady() {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
    }

    private fun check(
        context: SecurityContext, commandId: String?, typeId: String, attributeIds: Set<String>,
    ): TenantId {
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        correlationIds.check(context.correlationId)
        if (commandId != null && !COMMAND_ID.matches(commandId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "commandId hat nicht die Form nach SPEC-443 Nr. 1")
        }
        if (!IDENTIFIER.matches(typeId) || attributeIds.any { !ATTRIBUTE_ID.matches(it) }) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Kennung hat nicht die Form nach SPEC-253 Nr. 2")
        }
        return TenantId(tenant)
    }

    private companion object {
        /** Kennungen nach SPEC-253 Nr. 2 mit der Zeichengrenze nach SPEC-262. */
        val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")
        val COMMAND_ID = Regex("[A-Za-z0-9_.:-]{1,128}")
        val ATTRIBUTE_ID = Regex("[a-z][A-Za-z0-9_]{0,39}")
    }
}
