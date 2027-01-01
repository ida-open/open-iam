package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AppliedObjectWrite
import io.github.pt9912.openiam.blf.api.AppliedWrite
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.ObjectWriter
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WriteHandle
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.model.checked
import io.github.pt9912.openiam.blf.model.isStoredPseudonymForm
import java.util.UUID

/** Create/Update des Objektports. Modellrelevante Eingaben erfordern die produktive Vorschau und werden abgewiesen. */
class EngineObjectWriter(
    objects: ObjectStore,
    private val catalog: CatalogView,
    events: EventWriter,
    clock: Clock,
    private val ids: () -> UUID,
    private val recalculation: RecalculationScheduler?,
    eventIds: () -> UUID = ids,
    private val versionProvenance: ObjectVersionProvenanceStore? = objects as? ObjectVersionProvenanceStore,
    private val pseudonymEquality: PseudonymValueEquality? = null,
    private val vault: PseudonymVault? = null,
    private val rights: ObjectMutationRights? = null,
    private val standCauses: StandCauseStore? = null,
    private val pseudonymForms: PseudonymVersionForms? = null,
) : ObjectWriter {
    private val objects = objects.checked()
    internal val effects = ObjectWriteEffects(
        events, clock, eventIds, recalculation,
    )

    /** Jeder versionserzeugende Pfad bindet den Herkunftsport vor dem ersten Schreiben. */
    internal fun requiredProvenance() = versionProvenance ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)

    /** Vereinigt die tatsächlich geschriebenen Positionen auch ohne neue Objektversion. */
    internal fun unitePositions(tx: Transaction, instance: ObjectInstance, causes: StandCauses) {
        if (causes.isEmpty()) return
        val store = requiredStandCauses()
        for ((attribute, cause) in causes.toSortedMap()) {
            store.unite(tx, instance.tenantId, StandKey.Position(instance.typeId, instance.id, attribute), cause)
        }
    }

    internal fun requiredStandCauses() = standCauses ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)

    override fun prepare(tx: Transaction, tenantId: TenantId, changes: List<ObjectWriteChange>): CounterMode =
        prepareMutation(tx, tenantId, changes, emptySet())?.mode ?: CounterMode.SHARED

    internal fun prepareMutation(
        tx: Transaction, tenantId: TenantId, changes: List<ObjectWriteChange>, relations: Set<String>,
    ): ObjectMutationRights.Prepared? {
        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
        requireSingle(changes)
        return rights?.prepare(tx, tenantId, changes.single(), relations)
    }

    /** Die Relationsarten des Löschens sind die deklarierten des Typs, aus- und eingehend (SPEC-440 Nr. 6 i)). */
    internal fun prepareDeletion(tx: Transaction, tenantId: TenantId, typeId: String): ObjectMutationRights.Prepared? {
        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
        val outgoing = catalog.snapshot(typeId)?.relationDefinitions.orEmpty().map { it.relationId }
        val incoming = catalog.deletionDeclarations(typeId)?.incomingRelations.orEmpty()
            .map { it.definition.relationId }
        return rights?.prepareDeletion(tx, tenantId, typeId, (outgoing + incoming).toSet())
    }

    internal fun prepareRelation(
        tx: Transaction, tenantId: TenantId, relationTypeId: String,
    ): ObjectMutationRights.Prepared? {
        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
        return rights?.prepareRelation(tx, tenantId, relationTypeId)
    }

    /**
     * Der Objektbefehl schreibt eine genannte pseudonymisierte Position auch bei gleicher Form (SPEC-440 Nr. 2 d)).
     */
    override fun open(
        tx: Transaction, write: WriteContext, changes: List<ObjectWriteChange>,
    ): WriteHandle {
        if (tx.scope != TransactionScope.Tenant(write.tenantId)) throw ScopeViolation()
        requireSingle(changes)
        require(write.validations == WriteValidations.APPLY) { "Der Objektpfad wendet die Validierungen an" }
        require(write.actors.isNotEmpty()) { "Ein Schreibvorgang nennt mindestens einen Handelnden" }
        val change = when (val input = changes.single()) {
            is ObjectWriteChange.Create -> input.copy(properties = input.properties.mapValues { (_, value) ->
                checkNotNull(normalizeObjectValue(value))
            })
            is ObjectWriteChange.Update -> input.copy(properties = input.properties.mapValues { (_, value) ->
                normalizeObjectValue(value)
            })
        }
        val snapshot = catalog.snapshot(change.typeId)
        val before = if (snapshot != null && change is ObjectWriteChange.Update) {
            objects.find(tx, write.tenantId, change.typeId, change.objectId, forUpdate = true)
        } else null
        val context = write.copy(actors = write.actors.toList(), evaluations = write.evaluations?.toList())
        val namedPseudonyms = if (write.path == WritePath.OBJECT_COMMAND) {
            snapshot?.propertyDefinitions.orEmpty().filter {
                it.pseudonymization != Pseudonymization.NONE && it.attributeId in change.properties
            }.mapTo(mutableSetOf()) { it.attributeId }
        } else emptySet()
        return Handle(this, tx, context, change, snapshot, before, namedPseudonyms)
    }

    /** Versionsprüfung des Objekts vor der gemeinsamen Klartext- und Relationsprüfung (SPEC-440 Nr. 5 g)). */
    internal fun validateVersion(handle: WriteHandle) {
        val bound = owned(handle)
        val change = bound.change
        if (bound.snapshot != null && change is ObjectWriteChange.Update) currentObject(bound, change)
    }

    /** Führt die Prüfung für den Befehls-MAC vor der eigentlichen Schreibwirkung aus. */
    internal fun validate(handle: WriteHandle) {
        owned(handle).validated
    }

    /**
     * Die vorgesehene Änderung. Vor [formVersion] und [proposeVersion] trägt sie bestätigte unveränderte Quellwerte in
     * ihrer gespeicherten Form, danach jeden gesetzten Wert als Form samt Gleichheitsformen (SPEC-235 Nr. 4 letzter
     * Absatz).
     */
    internal fun plan(handle: WriteHandle): PlannedObjectChange = owned(handle).let { planned(it, it.after) }

    /**
     * Die vorgesehene Änderung für den `MutationGuard` nach [proposeVersion]: Ein Wert mit gleichem Klartext trägt die
     * gespeicherte Form, jeder andere gesetzte die vorgesehene (SPEC-366 Nr. 1 a)).
     */
    internal fun guardedPlan(handle: WriteHandle): PlannedObjectChange {
        val bound = owned(handle)
        val kept = bound.validated.unchangedPseudonyms
        return planned(bound, bound.formed?.applyTo(bound.proposed, kept) ?: bound.proposed)
    }

    /**
     * Trägt der Vorherstand dieselbe Form, gilt der Wert nicht als gesetzt und fehlt in den Gleichheitsformen
     * (SPEC-388 Nr. 1 b)).
     */
    private fun planned(bound: Handle, after: ObjectInstance): PlannedObjectChange {
        val set = bound.formed?.equalityForms.orEmpty().filterKeys {
            bound.before?.properties?.get(it) != after.properties[it]
        }
        return PlannedObjectChange(bound.before, after, set)
    }

    /**
     * Pseudonymisierung und Eindeutigkeit am Objektport (SPEC-440 Nr. 5 j)). Ohne gebundene Formbildung weist ein neuer
     * pseudonymisierter Wert ab. Den Prozessbefehl führen [proposeVersion] und [requireUnique].
     */
    internal fun formVersion(handle: WriteHandle) {
        val bound = owned(handle)
        if (pseudonymForms == null) requireFormed(bound)
        val version = pseudonymVersion(bound.validated.snapshot, bound.proposed, bound.change.properties)
        if (version != null) bound.formed = pseudonymForms?.form(bound.tx, version)?.let(version::formed)
        requireUnique(handle)
    }

    /**
     * Nennt die Formen, die [afterObjectWrite] schreibt, ohne etwas zu schreiben (SPEC-401 Nr. 3 b)). Ohne gebundene
     * Formbildung weist ein neuer pseudonymisierter Wert ab.
     */
    internal fun proposeVersion(handle: WriteHandle) {
        val bound = owned(handle)
        if (pseudonymForms == null) requireFormed(bound)
        val version = pseudonymVersion(bound.validated.snapshot, bound.proposed, bound.change.properties) ?: return
        bound.proposal = pseudonymForms?.propose(bound.tx, version)
        bound.formed = bound.proposal?.formed?.let(version::formed)
    }

    internal fun requireUnique(handle: WriteHandle) {
        val bound = owned(handle)
        val named = bound.change.properties.keys
        val forms = bound.formed?.equalityForms.orEmpty()
        objects.requireUnique(bound.tx, bound.validated.snapshot, bound.after, named, forms)
    }

    /** Ein neuer pseudonymisierter Wert ohne Form weist die Mutation ab (SPEC-235 Nr. 4). */
    private fun requireFormed(bound: Handle) {
        val resolved = unchangedPseudonyms(bound) + bound.formed?.values?.keys.orEmpty()
        val unresolved = bound.validated.snapshot.propertyDefinitions.any {
            it.pseudonymization != Pseudonymization.NONE && bound.change.properties[it.attributeId] != null &&
                it.attributeId !in resolved
        }
        if (unresolved) throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
    }

    internal fun comparedPseudonyms(handle: WriteHandle): Set<String> = owned(handle).validated.comparedPseudonyms

    internal fun unchangedPseudonyms(handle: WriteHandle): Set<String> = owned(handle).validated.unchangedPseudonyms

    override fun apply(handle: WriteHandle): AppliedWrite = afterObjectWrite(handle) { }.first

    /** Eingebettete Relationen stehen vor der Veröffentlichung des Objektereignisses in derselben Transaktion. */
    internal fun <T> afterObjectWrite(
        handle: WriteHandle, effectiveWrite: WriteContext? = null,
        auditRights: AuditRightsChange? = null, rightsChecked: Boolean = false,
        processWrite: ProcessWriteProvenance? = null, related: (UUID) -> T,
    ): Pair<AppliedWrite, T> {
        val bound = owned(handle)
        val snapshot = bound.validated.snapshot
        val values = bound.validated.values + bound.formed?.values.orEmpty()
        requireFormed(bound)
        bound.used = true
        val before = bound.before
        val write = effectiveWrite ?: bound.write
        val named = bound.change.properties.keys.associateWith { values[it] }
        if (before != null && before.properties == values && bound.namedPseudonyms.isEmpty()) {
            val persisted = objects.find(bound.tx, before.tenantId, before.typeId, before.id, forUpdate = false)
            if (persisted?.version != before.version) throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
            unitePositions(bound.tx, before, named.keys.associateWith { write.causes })
            return AppliedWrite(
                listOf(AppliedObjectWrite(false, objectWriteResult(before))),
                emptyList(), listOf(before.id), emptyList(),
            ) to related(before.id)
        }
        val after = bound.after
        if (!rightsChecked && recalculation?.changesModelInput(bound.tx, before, after) == true) {
            throw AuditableObjectWriteRejection(ErrorCode.POLICY_UNAVAILABLE)
        }
        val positions = changedPositions(before, after) + bound.namedPseudonyms
        val proof = processWrite?.let { supplied ->
            val fields = supplied.fields.filter { it.attributeId in positions }
            if (fields.map { it.attributeId }.toSet() != positions || fields.size != positions.size) {
                throw CommandRejected("PROVENANCE_MISSING")
            }
            supplied.copy(fields = fields)
        }
        val provenance = requiredProvenance()
        requirePseudonymForms(after)
        bound.proposal?.record(bound.tx)
        storeObject(bound, snapshot, after, named, write.causes)
        if (bound.formed == null) addTokenReferences(bound.tx, after)
        val relations = related(after.id)
        val event = effects.write(
            bound.tx, before, after, write.auditActor(),
            write.correlationId, write.causes, rightsChange = auditRights, evaluations = write.evaluations,
            processWrite = proof, changedAttributeIds = positions, versionProvenance = provenance,
        )
        return AppliedWrite(
            listOf(AppliedObjectWrite(true, objectWriteResult(after))), listOf(event), listOf(after.id),
            listOf(ObjectChange(before, after)),
        ) to relations
    }

    private fun proposed(handle: Handle): ObjectInstance {
        val (snapshot, values) = handle.validated
        val before = handle.before
        return when {
            before == null -> ObjectInstance(handle.write.tenantId, ids(), snapshot.typeId, snapshot.version, 1, values)
            before.properties == values && handle.namedPseudonyms.isEmpty() -> before
            else -> before.copy(schemaVersion = snapshot.version, version = before.version + 1, properties = values)
        }
    }

    private fun owned(handle: WriteHandle): Handle {
        require(handle is Handle && handle.owner === this) { "Schreibhandle gehört zum öffnenden Writer" }
        handle.requireOpeningThread()
        require(!handle.used) { "Schreibhandle wurde bereits verwendet" }
        return handle
    }

    private fun validated(handle: Handle): Validated {
        val snapshot = handle.snapshot ?: throw AuditableObjectWriteRejection(ErrorCode.SCHEMA_VALIDATION_FAILED)
        val change = handle.change
        val values = when (change) {
            is ObjectWriteChange.Create -> validateCreate(snapshot, change)
            is ObjectWriteChange.Update -> validateUpdate(snapshot, change, currentObject(handle, change))
        }
        val equality = pseudonymEquality
        val before = handle.before
        return if (equality == null || before == null) Validated(snapshot, values)
        else comparePseudonyms(handle, snapshot, before, values, equality)
    }

    private fun comparePseudonyms(
        handle: Handle, snapshot: SchemaSnapshot, before: ObjectInstance,
        values: Map<String, ObjectValue>, equality: PseudonymValueEquality,
    ): Validated {
        val compared = mutableSetOf<String>()
        val unchanged = mutableSetOf<String>()
        val effective = values.toMutableMap()
        for (property in snapshot.propertyDefinitions) {
            val id = property.attributeId
            if (property.pseudonymization == Pseudonymization.NONE || id !in handle.change.properties) continue
            val stored = before.properties[id] as? PseudonymizedValue ?: continue
            val proposed = values[id] as? TypedValue.Text ?: continue
            val attribute = AttributeContext(before.tenantId, before.typeId, id)
            val same = equality.matches(handle.tx, attribute, before.id, property.pseudonymization, stored, proposed)
                ?: continue
            compared += id
            if (same) {
                effective[id] = stored
                unchanged += id
            }
        }
        return Validated(snapshot, effective, compared, unchanged)
    }

    private fun validateCreate(snapshot: SchemaSnapshot, change: ObjectWriteChange.Create): Map<String, ObjectValue> {
        checkKnown(snapshot, change.properties.keys)
        checkCommandValues(change.properties)
        checkObjectWriteValues(snapshot, change.properties)
        checkSchemaVersion(snapshot, change.schemaVersion)
        return change.properties
    }

    private fun currentObject(handle: Handle, change: ObjectWriteChange.Update): ObjectInstance {
        val stored = handle.before ?: throw AuditableObjectWriteRejection(ErrorCode.OBJECT_NOT_FOUND)
        if (stored.version != change.expectedVersion) throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
        return stored
    }

    private fun validateUpdate(
        snapshot: SchemaSnapshot, change: ObjectWriteChange.Update, stored: ObjectInstance,
    ): Map<String, ObjectValue> {
        checkKnown(snapshot, change.properties.keys)
        checkSchemaVersion(snapshot, change.schemaVersion)
        checkCommandValues(change.properties)
        val merged = stored.properties.toMutableMap()
        change.properties.forEach { (id, value) -> if (value == null) merged.remove(id) else merged[id] = value }
        checkObjectWriteValues(snapshot, merged)
        return merged
    }

    private fun checkKnown(snapshot: SchemaSnapshot, ids: Set<String>) {
        val writable = snapshot.propertyDefinitions.filterNot { it.calculated }.map { it.attributeId }.toSet()
        if (!writable.containsAll(ids)) throw AuditableObjectWriteRejection(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    private fun checkSchemaVersion(snapshot: SchemaSnapshot, requested: String?) {
        if (requested != null && requested != snapshot.version) {
            throw AuditableObjectWriteRejection(ErrorCode.UNSUPPORTED_CONTRACT_VERSION)
        }
    }

    private fun checkCommandValues(values: Map<String, ObjectValue?>) {
        if (values.values.any { it is PseudonymizedValue || it is UndeterminedValue }) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    /** Der wirksame Objektzustand trägt gültige gespeicherte Formen vor der Übergabe an den Adapter. */
    internal fun requirePseudonymForms(after: ObjectInstance) {
        if (after.properties.values.filterIsInstance<PseudonymizedValue>().any { !isStoredPseudonymForm(it.form) }) {
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        }
    }

    /** Zählt die Token einer Version ohne gebildete Formen (SPEC-236 Nr. 2). */
    internal fun addTokenReferences(tx: Transaction, after: ObjectInstance) {
        if (tx.scope != TransactionScope.Tenant(after.tenantId)) throw ScopeViolation()
        val references = after.properties.mapNotNull { (attributeId, value) ->
            val form = (value as? PseudonymizedValue)?.form ?: return@mapNotNull null
            objectToken(form) { throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) }
                ?.let { attributeId to it }
        }
        for ((attributeId, token) in references.sortedBy { it.first }) {
            val store = vault ?: throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
            val context = AttributeContext(after.tenantId, after.typeId, attributeId)
            try {
                store.addRef(tx, after.tenantId, context, token)
            } catch (failure: RuntimeException) {
                if (failure is ScopeViolation || failure is TransactionFailed) throw failure
                throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
            }
        }
    }

    private fun storeObject(
        bound: Handle, snapshot: SchemaSnapshot, after: ObjectInstance,
        named: Map<String, ObjectValue?>, causes: CauseSet,
    ) {
        val tx = bound.tx
        val before = bound.before
        val forms = bound.formed?.equalityForms.orEmpty()
        try {
            if (before == null) objects.insert(tx, after.tenantId, after, forms,
                causes = (after.properties.keys + "\$id").associateWith { causes })
            else {
                val removedForms = snapshot.propertyDefinitions.filter {
                    it.pseudonymization == Pseudonymization.DETERMINISTIC &&
                        it.attributeId in before.properties && it.attributeId !in after.properties
                }.associate { it.attributeId to emptyList<EqualityForm>() }
                if (!objects.update(tx, after.tenantId, after, before.version, removedForms + forms,
                        named, named.keys.associateWith { causes })) {
                    throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
                }
            }
        } catch (failure: StoreViolation) {
            val code = ErrorCode.UNIQUENESS_VIOLATED
            val attribute = snapshot.propertyDefinitions.firstOrNull { it.attributeId == failure.attributeId }
            throw BlfException(code, attribute?.let { "properties.${it.attributeId}" } ?: code.name)
        }
    }

    private class Handle(
        val owner: EngineObjectWriter,
        val tx: Transaction,
        val write: WriteContext,
        val change: ObjectWriteChange,
        val snapshot: SchemaSnapshot?,
        private val stored: ObjectInstance?,
        val namedPseudonyms: Set<String>,
    ) : WriteHandle {
        private val openingThread = Thread.currentThread()
        var used = false
        val validated by lazy(LazyThreadSafetyMode.NONE) { owner.validated(this) }
        val proposed by lazy(LazyThreadSafetyMode.NONE) { owner.proposed(this) }

        /** Die Formen der gesetzten Werte, sobald eine der beiden Stufen sie gebildet hat. */
        var formed: FormedVersion? = null

        /** Die vorgesehenen Formen, die das Schreiben noch in den Tresor überträgt. */
        var proposal: ProposedVersionForms? = null
        val after: ObjectInstance get() = formed?.applyTo(proposed) ?: proposed
        override val before: ObjectInstance?
            get() {
                requireOpeningThread()
                return stored
            }

        fun requireOpeningThread() {
            require(Thread.currentThread() === openingThread) { "Schreibhandle gehört zum öffnenden Thread" }
        }
    }

    private data class Validated(
        val snapshot: SchemaSnapshot,
        val values: Map<String, ObjectValue>,
        val comparedPseudonyms: Set<String> = emptySet(),
        val unchangedPseudonyms: Set<String> = emptySet(),
    )
}

/** Der Aufrufer legt das Audit der Abweisung in seiner Folgetransaktion an (SPEC-442). */
internal class AuditableObjectWriteRejection(code: ErrorCode) : BlfException(code)

/** Der erste Handelnde stellt den `actor` jedes Audit-Ereignisses (SPEC-440 Nr. 6 b)). */
private fun WriteContext.auditActor() = actors.first().let { Actor(it.issuer, it.principalId) }

/**
 * Eine leere Änderungsmenge ist eine verletzte Vorbedingung. Dass der Schreiber auch mehrere Änderungen abweist, ist
 * Grenze des Baustands (Träger slice-770).
 */
private fun requireSingle(changes: List<ObjectWriteChange>) =
    require(changes.size == 1) { "Der Objektpfad schreibt je Aufruf genau eine Änderung" }

internal fun checkObjectWriteValues(snapshot: SchemaSnapshot, values: Map<String, ObjectValue>) {
    val finding = objectValueFindings(snapshot, values).firstOrNull() ?: return
    throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "${finding.path}: ${finding.code}")
}

internal fun objectWriteResult(stored: ObjectInstance) =
    ObjectWriteResult(stored.id, stored.version, stored.schemaVersion, emptyList(), emptyList())

/** Hält die gemeinsamen Outbox- und Aufgabenwirkungen mit dem Audit-Entwurf zusammen (SPEC-440 Nr. 5 l)). */
internal class ObjectWriteEffects(
    private val events: EventWriter,
    private val clock: Clock,
    private val ids: () -> UUID,
    private val recalculation: RecalculationScheduler?,
) {
    fun deletedObject(tx: Transaction, stored: ObjectInstance, write: WriteContext): AuditEventDraft {
        val version = stored.version + 1
        val now = clock.now()
        events.append(tx, stored.tenantId, EventDraft(
            eventId = ids(), type = ObjectComponent.OBJECT_CHANGED, aggregateId = stored.id, aggregateVersion = version,
            occurredAt = now, correlationId = write.correlationId, key = stored.id.toString(),
            payload = mapOf("typeId" to stored.typeId, "change" to "DELETED"), causes = write.causes,
        ))
        return draft(write, "OBJECT_DELETE", stored.typeId, stored.id, version, now)
    }

    fun beforeRelationDeletion(
        tx: Transaction, relation: RelationInstance, write: WriteContext, deletedObject: UUID?,
    ): UUID = ids().also { eventId ->
        recalculation?.relationChanged(tx, relation, relation.version + 1, eventId, write.causes, deletedObject)
    }

    /** [actor] nennt den Handelnden des Audits; ohne ihn ist es der erste Eintrag in `write.actors`. */
    fun relation(
        tx: Transaction, relation: RelationInstance, write: WriteContext, deletionEvent: UUID? = null,
        actor: Actor? = null,
    ): AuditEventDraft {
        val deleted = deletionEvent != null
        val version = if (deleted) relation.version + 1 else relation.version
        val eventId = deletionEvent ?: ids()
        val now = clock.now()
        events.append(tx, relation.tenantId, EventDraft(
            eventId = eventId, type = CalculationEvent.RELATION_CHANGED, aggregateId = relation.relationId,
            aggregateVersion = version,
            occurredAt = now, correlationId = write.correlationId, key = relation.sourceId.toString(),
            payload = mapOf(
                "relationId" to relation.relationId.toString(), "relationTypeId" to relation.relationTypeId,
                "sourceId" to relation.sourceId.toString(), "targetId" to relation.targetId.toString(),
                "version" to version, "change" to if (deleted) "DELETED" else "CREATED",
            ),
            causes = write.causes,
        ))
        if (!deleted) recalculation?.relationChanged(tx, relation, version, eventId, write.causes)
        val action = if (deleted) "RELATION_DELETE" else "RELATION_CREATE"
        return draft(write, action, relation.relationTypeId, relation.relationId, version, now, actor)
    }

    private fun draft(
        write: WriteContext, action: String, typeId: String, id: UUID, version: Long, now: java.time.Instant,
        actor: Actor? = null,
    ): AuditEventDraft {
        val audited = actor ?: write.auditActor()
        return AuditEventDraft(
            tenantId = write.tenantId, auditId = ids(), actor = audited, action = action,
            objectRef = ObjectRef("OBJECT", typeId, id.toString(), version), occurredAt = now,
            correlationId = write.correlationId, outcome = "EXECUTED", evaluations = write.evaluations,
        )
    }

    fun write(
        tx: Transaction, before: ObjectInstance?, after: ObjectInstance, actor: Actor, correlationId: String,
        causes: CauseSet, ruleVersion: RuleVersion? = null, rightsChange: AuditRightsChange? = null,
        evaluations: List<AuditEvaluation>? = null, processWrite: ProcessWriteProvenance? = null,
        changedAttributeIds: Set<String>, versionProvenance: ObjectVersionProvenanceStore,
    ): AuditEventDraft {
        val now = clock.now()
        val change = if (before == null) "CREATED" else "UPDATED"
        val event = EventDraft(
            eventId = ids(),
            type = ObjectComponent.OBJECT_CHANGED,
            aggregateId = after.id,
            aggregateVersion = after.version,
            occurredAt = now,
            correlationId = correlationId,
            key = after.id.toString(),
            payload = mapOf("typeId" to after.typeId, "change" to change),
            causes = causes,
        )
        events.append(tx, after.tenantId, event)
        versionProvenance.record(
            tx, after.tenantId, after.typeId, after.id, after.version,
            ObjectVersionProvenance(causes, ObjectVersionEvent(event.eventId, event.occurredAt, event.correlationId),
                processWrite, changedAttributeIds),
        )
        recalculation?.schedule(tx, after.tenantId, before, after, causes, event.eventId)
        return AuditEventDraft(
            tenantId = after.tenantId,
            auditId = ids(),
            actor = actor,
            action = if (before == null) ObjectComponent.AUDIT_CREATE else ObjectComponent.AUDIT_UPDATE,
            objectRef = ObjectRef("OBJECT", after.typeId, after.id.toString(), after.version),
            occurredAt = now,
            correlationId = correlationId,
            outcome = "EXECUTED",
            rulePackageId = ruleVersion?.packageId,
            rulePackageVersion = ruleVersion?.version,
            rightsChange = rightsChange,
            evaluations = evaluations,
        )
    }
}
