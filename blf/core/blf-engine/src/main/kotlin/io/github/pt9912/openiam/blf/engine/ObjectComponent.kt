package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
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
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TriggerEvent
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.util.UUID

/**
 * Object-Komponente: setzt `ObjectCommandPort` und `ObjectQueryPort` als Transaktionsskript um (SPEC-440 Nr. 5).
 * Reihenfolge eines ändernden Aufrufs: Form, Mandant und Principal, Berechtigung, Existenz und Version, Schema,
 * Schreiben von Objekt, Outbox und Mitschreibenden, Audit als letzter Schritt. Eine Abweisung wegen unbekannter Typ-
 * oder Attributkennung oder mit `OBJECT_NOT_FOUND` erfasst ein Ereignis `REJECTED` nach SPEC-442. Bei `CONFLICT` läuft
 * das Skript erneut, insgesamt höchstens [maxAttempts] mal (SPEC-441 Nr. 2 e)).
 *
 * Ein berechnetes Attribut setzt kein Command (SPEC-253 Nr. 3); ein Command, das eines nennt, weist ab wie eine
 * unbekannte Attributkennung. Mit [recalculation] legt jede Änderung in ihrer Transaktion die Neuberechnungsaufträge an
 * (SPEC-026), auch das Zurückschreiben ([writeBack]); mit [processes] entstehen dort ebenso die Prozessinstanzen zum
 * Ereignis der Outbox (SPEC-454 Nr. 7, SPEC-492 Nr. 3).
 *
 * Grenze: ohne `CommandLedger` (SPEC-443), Rechtezähler und Sperren nach SPEC-386 Nr. 6, Relationen, Validierungen,
 * Pseudonymisierung und Eindeutigkeit; `commandId` wird in der Form geprüft, nicht aufgezeichnet. Die Transaktion der
 * Abweisung nimmt den Rechtezähler nicht (SPEC-442 Nr. 1 c)).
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
    private val recalculation: RecalculationScheduler? = null,
    private val processes: ProcessStarter? = null,
) : ObjectCommandPort, ObjectQueryPort {
    init {
        require(maxAttempts >= 1) { "maxAttempts ist mindestens 1 (SPEC-445)" }
    }

    override fun create(context: SecurityContext, command: ObjectCreation): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, command.properties.keys)
        return transaction(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            authorization.authorize(
                tx,
                caller,
                listOf(Question(OBJECT_CREATE, Resource(ResourceKind.NEW, command.typeId))),
            )
            val rejection = RejectionTarget(caller, AUDIT_CREATE, command.typeId, objectId = null)
            val snapshot = catalog.snapshot(command.typeId) ?: throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
            checkKnown(snapshot, command.properties.keys, rejection)
            checkValues(snapshot, command.properties)
            val created = ObjectInstance(command.typeId, ids(), 1, command.properties)
            objects.insert(tx, tenantId, created)
            write(tx, Writer.of(caller), null, created)
        }
    }

    override fun update(context: SecurityContext, command: ObjectUpdate): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, command.properties.keys)
        return transaction(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            val snapshot = catalog.snapshot(command.typeId)
            val stored =
                snapshot?.let { objects.find(tx, tenantId, command.typeId, command.objectId, forUpdate = true) }
            authorization.authorize(tx, caller, listOf(Question(OBJECT_UPDATE, resourceOf(command.typeId, stored))))
            val rejection = RejectionTarget(caller, AUDIT_UPDATE, command.typeId, command.objectId)
            if (snapshot == null) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
            if (stored == null) throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            if (stored.version != command.expectedVersion) throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
            checkKnown(snapshot, command.properties.keys, rejection)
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
                write(tx, Writer.of(caller), stored, changed)
            }
        }
    }

    override fun get(context: SecurityContext, typeId: String, objectId: UUID): ObjectInstance {
        val tenantId = checkForm(context, commandId = null, typeId = typeId, attributeIds = emptySet())
        return transaction(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            val snapshot = catalog.snapshot(typeId)
            val stored = snapshot?.let { objects.find(tx, tenantId, typeId, objectId, forUpdate = false) }
            authorization.authorize(tx, caller, listOf(Question(OBJECT_READ, resourceOf(typeId, stored))))
            if (snapshot == null) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "unbekannter Typ")
            stored ?: throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
        }
    }

    /**
     * Prüft ohne Zugriff auf die Datenhaltung: Mandantenkontext und Form der Kennungen (SPEC-440 Nr. 5). Eine `typeId`
     * oder `attributeId` außerhalb der Form nach SPEC-253 Nr. 2 weist ohne Audit-Ereignis ab; in ein Ereignis gelangt
     * damit allein eine Kennung dieser Form (SPEC-123 f)). Die `correlationId` ist eine UUID in Kleinschreibung
     * (SPEC-042 h), SPEC-460 Nr. 4); eine andere Form weist ebenso ab, und ihr Wert steht in keiner Meldung.
     *
     * Grenze: ohne die Form nach `CORRELATION_ID_TOKEN_MAX_LENGTH` (SPEC-494).
     */
    private fun checkForm(
        context: SecurityContext,
        commandId: String?,
        typeId: String,
        attributeIds: Set<String>,
    ): TenantId {
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        if (!CORRELATION_ID.matches(context.correlationId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "correlationId hat nicht die Form nach SPEC-042 h)")
        }
        if (commandId != null && !COMMAND_ID.matches(commandId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "commandId hat nicht die Form nach SPEC-443 Nr. 1")
        }
        if (!IDENTIFIER.matches(typeId) || attributeIds.any { !IDENTIFIER.matches(it) }) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Kennung hat nicht die Form nach SPEC-253 Nr. 2")
        }
        return TenantId(tenant)
    }

    /** Ein vorhandenes Objekt wird im Stand vor dem Command gefragt, ein fehlendes auf Typebene (SPEC-126). */
    private fun resourceOf(typeId: String, stored: ObjectInstance?): Resource =
        if (stored == null) Resource(ResourceKind.ALL_OF_TYPE, typeId)
        else Resource(ResourceKind.OBJECT, typeId, stored.objectId)

    /**
     * Eine unbekannte Attributkennung und ein berechnetes Attribut weisen die Schreibanfrage mit Audit ab (SPEC-123 e),
     * SPEC-253 Nr. 3).
     */
    private fun checkKnown(snapshot: SchemaSnapshot, attributeIds: Set<String>, rejection: RejectionTarget) {
        if (attributeIds.any { snapshot.attributes[it]?.calculated != false }) {
            throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    /**
     * Schreibt die berechneten Werte [values] an [stored] zurück, in der Transaktion des Aufrufers, als neue Version
     * mit Outbox, Mitschreibenden, Aufträgen und Audit-Ereignis `OBJECT_UPDATE` mit dem Stand der Regel (SPEC-004,
     * SPEC-123 a)). Fragt die Policy nicht (SPEC-382 Nr. 5 f)) und wertet keine Validierung aus (SPEC-461 Nr. 3 e)).
     * Ein fehlender Wert entfernt das Attribut. Ohne Änderung schreibt sie nichts und liefert `false`.
     */
    internal fun writeBack(
        tx: Transaction,
        job: RecalculationJob,
        stored: ObjectInstance,
        values: Map<String, TypedValue?>,
    ): Boolean {
        val snapshot = catalog.snapshot(stored.typeId) ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
        check(values.keys.all { snapshot.attributes[it]?.calculated == true }) { "allein berechnete Attribute" }
        val merged = stored.properties.toMutableMap()
        values.forEach { (attributeId, value) ->
            if (value == null) merged.remove(attributeId) else merged[attributeId] = value
        }
        checkValues(snapshot, merged)
        if (merged == stored.properties) return false
        val changed = stored.copy(version = stored.version + 1, properties = merged)
        check(objects.update(tx, job.tenantId, changed, stored.version)) { "Objekt ohne Sperre geändert" }
        write(
            tx,
            Writer(job.tenantId, RECALCULATION_ACTOR, job.jobId.toString(), job.causes, job.ruleVersion),
            stored,
            changed,
        )
        return true
    }

    private fun checkValues(snapshot: SchemaSnapshot, values: Map<String, TypedValue>) {
        values.forEach { (attributeId, value) ->
            val declaration = checkNotNull(snapshot.attributes[attributeId]) { "Attribut ohne Prüfung nach checkKnown" }
            val fits = when (declaration.type) {
                AttributeType.TEXT -> value is TypedValue.Text
                AttributeType.BOOLEAN -> value is TypedValue.Bool
                AttributeType.INTEGER -> value is TypedValue.Integer
                AttributeType.UUID -> value is TypedValue.Text && UUID_FORM.matches(value.value)
            }
            if (!fits)
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Attribut $attributeId hat einen anderen Typ")
        }
        snapshot.attributes.values.firstOrNull { it.required && it.attributeId !in values }?.let {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Pflichtattribut ${it.attributeId} fehlt")
        }
    }

    /** Wer schreibt: Mandant, Handelnder, Korrelation, Urheber und bei einer Regel deren Stand. */
    private class Writer(
        val tenantId: TenantId,
        val actor: Actor,
        val correlationId: String,
        val causes: CauseSet,
        val ruleVersion: RuleVersion?,
    ) {
        companion object {
            fun of(caller: Caller) = Writer(
                caller.tenantId,
                Actor(caller.principal.issuer, caller.principal.principalId),
                caller.call.correlationId,
                CauseSet.of(
                    setOf(CauseOrigin.COMMAND),
                    setOf(ActorRecord(caller.principal.issuer, caller.principal.principalId)),
                ),
                ruleVersion = null,
            )
        }
    }

    /**
     * Outbox, Aufträge, Mitschreibende und zuletzt das Audit derselben Änderung (SPEC-440 Nr. 2 h), Nr. 5 l) und n),
     * SPEC-026).
     */
    private fun write(
        tx: Transaction,
        caller: Writer,
        before: ObjectInstance?,
        after: ObjectInstance,
    ): ObjectWriteResult {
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
                "correlationId" to caller.correlationId,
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
                causes = caller.causes,
            ),
        )
        recalculation?.schedule(tx, caller.tenantId, before, after, caller.causes)
        processes?.start(
            tx,
            caller.tenantId,
            TriggerEvent(
                eventId, OBJECT_CHANGED, after.typeId, change, after.objectId, now, caller.correlationId, caller.causes,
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
                    actor = caller.actor,
                    action = if (before == null) AUDIT_CREATE else AUDIT_UPDATE,
                    objectRef = ObjectRef("OBJECT", after.typeId, after.objectId.toString(), after.version),
                    occurredAt = now,
                    correlationId = caller.correlationId,
                    outcome = "EXECUTED",
                    rulePackageId = caller.ruleVersion?.packageId,
                    rulePackageVersion = caller.ruleVersion?.version,
                ),
            ),
        )
        return ObjectWriteResult(after.objectId, after.version)
    }

    /**
     * Führt [work] aus. Eine Abweisung, die ein Audit verlangt, rollt die Transaktion zurück; danach schreibt eine neue
     * Transaktion allein ihr Ereignis, und erst nach deren Commit erreicht der Code den Aufrufer (SPEC-442 Nr. 1).
     * Gelingt das Schreiben nicht, ist die Antwort `PERSISTENCE_UNAVAILABLE` (SPEC-442 Nr. 3).
     */
    private fun <T> transaction(tenantId: TenantId, work: (Transaction) -> T): T {
        val rejected = try {
            return attempts(tenantId, work)
        } catch (rejection: AuditedRejection) {
            rejection
        }
        attempts(tenantId) { tx -> audit.append(tx, TransactionScope.Tenant(tenantId), listOf(rejected.event)) }
        throw BlfException(rejected.code)
    }

    private fun <T> attempts(tenantId: TenantId, work: (Transaction) -> T): T {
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

    /** Abweisung einer Schreibanfrage, die ein Ereignis `REJECTED` verlangt (SPEC-123 e)). */
    private class AuditedRejection(val code: ErrorCode, val event: AuditEventDraft) : RuntimeException(code.name)

    /** Was ein Ereignis der Abweisung nennt: Aktion des Commands und Objektbezug, ohne Attributwerte. */
    private inner class RejectionTarget(
        private val caller: Caller,
        private val action: String,
        private val typeId: String,
        private val objectId: UUID?,
    ) {
        fun of(code: ErrorCode): RuntimeException = AuditedRejection(
            code,
            AuditEventDraft(
                tenantId = caller.tenantId,
                auditId = ids(),
                actor = Actor(caller.principal.issuer, caller.principal.principalId),
                action = action,
                objectRef = ObjectRef("OBJECT", typeId, objectId?.toString().orEmpty(), null),
                occurredAt = clock.now(),
                correlationId = caller.call.correlationId,
                outcome = "REJECTED",
                reasonCode = code.name,
            ),
        )
    }

    companion object {
        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5

        const val OBJECT_CHANGED = "ObjectChanged.v2"
        const val OBJECT_CREATE = "object.create"
        const val OBJECT_UPDATE = "object.update"
        const val OBJECT_READ = "object.read"
        const val AUDIT_CREATE = "OBJECT_CREATE"
        const val AUDIT_UPDATE = "OBJECT_UPDATE"

        /** Handelnder des Zurückschreibens im Systemkontext (SPEC-042 e)). */
        val RECALCULATION_ACTOR = Actor("system", "recalculation")

        private val UUID_FORM = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
        private val COMMAND_ID = Regex("[A-Za-z0-9_.:-]{1,128}")
        private val CORRELATION_ID = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")

        /**
         * `typeId` und `attributeId`: `[a-z][a-z0-9_]*` mit höchstens `IDENTIFIER_MAX_LENGTH` = 40 Zeichen (SPEC-262).
         */
        private val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")
    }
}
