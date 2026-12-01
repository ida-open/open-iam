package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.util.UUID

/**
 * Object-Komponente: setzt `ObjectCommandPort` und `ObjectQueryPort` als Transaktionsskript um (SPEC-440 Nr. 5).
 * Reihenfolge eines ändernden Aufrufs: Form, Mandant und Principal, Berechtigung, Existenz und Version, Schema,
 * Schreiben von Objekt, Outbox und Mitschreibenden, Audit als letzter Schritt. Bei `CONFLICT` läuft das Skript erneut,
 * insgesamt höchstens [maxAttempts] mal (SPEC-441 Nr. 2 e)).
 *
 * Grenze: ohne `CommandLedger` (SPEC-443), Rechtezähler und Sperren nach SPEC-386 Nr. 6, Relationen, Regeln,
 * Pseudonymisierung und Eindeutigkeit; `commandId` wird in der Form geprüft, nicht aufgezeichnet.
 */
class ObjectComponent(
    private val unitOfWork: UnitOfWork,
    private val objects: ObjectStore,
    private val outbox: OutboxStore,
    private val authorization: AuthorizationStep,
    private val audit: AuditWriter,
    private val catalog: CatalogView,
    private val participants: List<MutationParticipant>,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
    private val maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
) : ObjectCommandPort, ObjectQueryPort {
    init {
        require(maxAttempts >= 1) { "maxAttempts ist mindestens 1 (SPEC-445)" }
    }

    override fun create(context: SecurityContext, command: ObjectCreation): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId)
        return transaction(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            authorization.authorize(tx, caller, listOf(Question(OBJECT_CREATE, Resource(ResourceKind.NEW, command.typeId))))
            val snapshot = snapshotOf(command.typeId)
            checkValues(snapshot, command.properties)
            val created = ObjectInstance(command.typeId, ids(), 1, command.properties)
            objects.insert(tx, tenantId, created)
            write(tx, caller, null, created)
        }
    }

    override fun update(context: SecurityContext, command: ObjectUpdate): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId)
        return transaction(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            val snapshot = catalog.snapshot(command.typeId)
            val stored = snapshot?.let { objects.find(tx, tenantId, command.typeId, command.objectId, forUpdate = true) }
            authorization.authorize(tx, caller, listOf(Question(OBJECT_UPDATE, resourceOf(command.typeId, stored))))
            if (snapshot == null) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "unbekannter Typ")
            if (stored == null) throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
            if (stored.version != command.expectedVersion) throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
            val merged = stored.properties.toMutableMap()
            command.properties.forEach { (attributeId, value) ->
                if (value == null) merged.remove(attributeId) else merged[attributeId] = value
            }
            checkValues(snapshot, merged)
            if (merged == stored.properties) {
                ObjectWriteResult(stored.objectId, stored.version)
            } else {
                val changed = stored.copy(version = stored.version + 1, properties = merged)
                if (!objects.update(tx, tenantId, changed, command.expectedVersion)) {
                    throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
                }
                write(tx, caller, stored, changed)
            }
        }
    }

    override fun get(context: SecurityContext, typeId: String, objectId: UUID): ObjectInstance {
        val tenantId = checkForm(context, commandId = null)
        return transaction(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            val snapshot = catalog.snapshot(typeId)
            val stored = snapshot?.let { objects.find(tx, tenantId, typeId, objectId, forUpdate = false) }
            authorization.authorize(tx, caller, listOf(Question(OBJECT_READ, resourceOf(typeId, stored))))
            if (snapshot == null) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "unbekannter Typ")
            stored ?: throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
        }
    }

    /** Prüft ohne Zugriff auf die Datenhaltung: Mandantenkontext und Form der Kennungen (SPEC-440 Nr. 5). */
    private fun checkForm(context: SecurityContext, commandId: String?): TenantId {
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        if (commandId != null && !COMMAND_ID.matches(commandId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "commandId hat nicht die Form nach SPEC-443 Nr. 1")
        }
        return TenantId(tenant)
    }

    /** Ein vorhandenes Objekt wird im Stand vor dem Command gefragt, ein fehlendes auf Typebene (SPEC-126). */
    private fun resourceOf(typeId: String, stored: ObjectInstance?): Resource =
        if (stored == null) Resource(ResourceKind.ALL_OF_TYPE, typeId) else Resource(ResourceKind.OBJECT, typeId, stored.objectId)

    private fun snapshotOf(typeId: String): SchemaSnapshot =
        catalog.snapshot(typeId) ?: throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "unbekannter Typ")

    private fun checkValues(snapshot: SchemaSnapshot, values: Map<String, TypedValue>) {
        values.forEach { (attributeId, value) ->
            val declaration = snapshot.attributes[attributeId]
                ?: throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "unbekanntes Attribut $attributeId")
            val fits = when (declaration.type) {
                AttributeType.TEXT -> value is TypedValue.Text
                AttributeType.BOOLEAN -> value is TypedValue.Bool
                AttributeType.INTEGER -> value is TypedValue.Integer
            }
            if (!fits) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Attribut $attributeId hat einen anderen Typ")
        }
        snapshot.attributes.values.firstOrNull { it.required && it.attributeId !in values }?.let {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Pflichtattribut ${it.attributeId} fehlt")
        }
    }

    /** Outbox, Mitschreibende und zuletzt das Audit derselben Änderung (SPEC-440 Nr. 2 h), Nr. 5 l) und n)). */
    private fun write(tx: Transaction, caller: Caller, before: ObjectInstance?, after: ObjectInstance): ObjectWriteResult {
        val now = clock.now()
        val eventId = ids()
        val change = if (before == null) "CREATED" else "UPDATED"
        val body = CanonicalJson.bytes(
            mapOf(
                "eventId" to eventId.toString(),
                "tenantId" to caller.tenantId.value,
                "typeId" to after.typeId,
                "objectId" to after.objectId.toString(),
                "version" to after.version,
                "change" to change,
                "occurredAt" to now.toString(),
                "correlationId" to caller.call.correlationId,
            ),
        )
        outbox.append(
            tx,
            caller.tenantId,
            OutboxEntry(
                eventId = eventId,
                aggregateId = after.objectId,
                occurredAt = now,
                type = OBJECT_CHANGED,
                key = after.objectId.toString(),
                headers = mapOf("tenantId" to caller.tenantId.value),
                body = body,
                messageDigest = Sha256.hex(body),
                causes = CauseSet.of(
                    CauseSet.Cause("PRINCIPAL", "${caller.principal.issuer}|${caller.principal.principalId}"),
                ),
            ),
        )
        participants.forEach { it.apply(tx, caller.tenantId, listOf(ObjectChange(before, after))) }
        audit.append(
            tx,
            TransactionScope.Tenant(caller.tenantId),
            listOf(
                AuditEventDraft(
                    tenantId = caller.tenantId,
                    auditId = ids(),
                    actor = Actor(caller.principal.issuer, caller.principal.principalId),
                    action = if (before == null) "OBJECT_CREATE" else "OBJECT_UPDATE",
                    objectRef = ObjectRef("OBJECT", after.typeId, after.objectId.toString(), after.version),
                    occurredAt = now,
                    correlationId = caller.call.correlationId,
                    outcome = "EXECUTED",
                ),
            ),
        )
        return ObjectWriteResult(after.objectId, after.version)
    }

    private fun <T> transaction(tenantId: TenantId, work: (Transaction) -> T): T {
        var attempt = 1
        while (true) {
            try {
                return unitOfWork.execute(TransactionScope.Tenant(tenantId), work)
            } catch (failed: TransactionFailed) {
                if (failed.kind != TransactionFailed.Kind.CONFLICT || attempt >= maxAttempts) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                attempt++
            }
        }
    }

    companion object {
        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5

        const val OBJECT_CHANGED = "ObjectChanged.v2"
        const val OBJECT_CREATE = "object.create"
        const val OBJECT_UPDATE = "object.update"
        const val OBJECT_READ = "object.read"

        private val COMMAND_ID = Regex("[A-Za-z0-9_.:-]{1,128}")
    }
}
