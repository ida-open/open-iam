package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.RelationWriteResult
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WrittenRelation
import io.github.pt9912.openiam.blf.testing.RelationDeclaration
import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect.*
import java.util.UUID

/**
 * `ObjectCommandPort` im Speicher (SPEC-440 Nr. 1 bis Nr. 3, SPEC-125, SPEC-443): Reihenfolge der Prüfungen nach
 * SPEC-440 Nr. 5 (Form, Mandant, `commandId`, Leserechte in der Folge nach SPEC-383 Nr. 4 a), übrige Berechtigung,
 * Relationsart, Existenz und Version, Schema, Kardinalität, Schreiben).
 * Ein Fehler verändert nichts: Jede Operation prüft vollständig, bevor sie schreibt.
 */
internal class MemoryObjectCommands(private val w: ObjectWorld) : ObjectCommandPort {
    private val d = w::d

    private data class MaskedContent(val content: Any, val macs: Map<String, String>)

    private class Added(val relationTypeId: String, val targetId: UUID, val existing: RelationInstance?)

    private fun form(typeId: String?, attributeIds: Set<String>, relationTypeIds: List<String>) {
        typeId?.let(w::requireIdentifier)
        attributeIds.forEach(w::requireIdentifier)
        relationTypeIds.forEach(w::requireIdentifier)
    }

    @Synchronized
    override fun create(context: SecurityContext, command: ObjectCreation): ObjectWriteResult {
        val tenantId = w.admit(context, changes = true)
        w.requireCommandId(command.commandId)
        form(command.typeId, command.properties.keys, command.relations.map { it.relationTypeId })
        w.requireActive(tenantId, write = true)
        val content = command.copy(commandId = "")
        val masked = commandContent(tenantId, content.typeId, content.properties) { properties ->
            content.copy(properties = properties)
        }
        val changes = RequiredChanges(command.properties.keys, command.relations.map(::addedTarget)) {
            it.creates(command.typeId)
        }
        return w.once(tenantId, context, "create", command.commandId, content, changes, { RequiredReads.none }, masked) {
            doCreate(tenantId, context, command)
        } as ObjectWriteResult
    }

    private fun doCreate(tenantId: TenantId, context: SecurityContext, command: ObjectCreation): ObjectWriteResult {
        val grants = Grants(context)
        w.pseudonyms.checkEarlyCommandMac(tenantId, command.typeId, command.properties)
        early(CMD_PSEUDO_BEFORE_PERMISSION, tenantId, command.typeId, command.properties)
        if (d(CMD_UNKNOWN_TYPE_BEFORE_PERMISSION)) requireKnown(command.typeId)
        requireCreateRights(grants, command)
        val id = w.newId()
        val version = if (d(CMD_CREATE_STARTS_AT_ZERO)) 0L else 1L
        if (mismatch(command.schemaVersion) && d(CMD_SCHEMA_VERSION_MUTATES)) {
            w.objectsOf(tenantId)[id] = StoredObject(id, command.typeId, version, emptyMap())
        }
        early(CMD_PSEUDO_BEFORE_SCHEMA, tenantId, command.typeId, command.properties)
        checkSchema(command.typeId, command.properties.keys, command.schemaVersion)
        early(CMD_PSEUDO_BEFORE_RELATIONS, tenantId, command.typeId, command.properties)
        val added = plan(tenantId, grants, command.typeId, null, command.relations)
        checkCardinality(command.typeId, added, emptyList(), emptyList())
        val properties = pseudonymized(tenantId, command.typeId, command.properties) {
            val kept = unnamed(command.typeId, command.properties)
            w.objectsOf(tenantId)[id] = StoredObject(id, command.typeId, version, kept)
            write(tenantId, id, added)
        }
        w.guards.check(null, w.instance(tenantId, StoredObject(id, command.typeId, version, properties)),
            command.properties)
        val bumped = if (d(CMD_CREATE_RELATIONS_BUMP_VERSION) && added.isNotEmpty()) 1 else 0
        w.objectsOf(tenantId)[id] = StoredObject(id, command.typeId, version + bumped, properties)
        val written = if (d(CMD_CREATE_IGNORES_RELATIONS)) emptyList() else write(tenantId, id, added)
        return result(id, version + bumped, if (d(CMD_CREATE_RESULT_NO_RELATIONS)) emptyList() else written)
    }

    /** Das Anlegen fragt kein Leserecht (SPEC-383 Nr. 4). */
    private fun requireCreateRights(grants: Grants, command: ObjectCreation) {
        if (d(CMD_CREATE_ASKS_READ) && !grants.reads(command.typeId)) denied()
        if (d(CMD_CREATE_ASKS_ATTRIBUTE_READ)) w.requireAttributeReads(grants, command.properties.keys)
        if (!grants.creates(command.typeId) && !d(CMD_CREATE_RIGHT_UNCHECKED)) denied()
        if (!grants.writes(command.properties.keys) && !d(CMD_CREATE_ATTRIBUTE_WRITE_UNCHECKED)) denied()
        command.relations.forEach { requireRelationRight(grants, it.relationTypeId) }
    }

    /** Die Eigenschaften nach der Pseudonymisierung; [partial] ist die Wirkung der Verletzung, die sie hinterlässt. */
    private fun pseudonymized(
        tenantId: TenantId,
        typeId: String,
        properties: Map<String, ObjectValue>,
        retained: (Map<String, ObjectValue>) -> Map<String, ObjectValue> = { emptyMap() },
        partial: () -> Unit,
    ): Map<String, ObjectValue> = try {
        w.guards.checkUnformed()
        w.pseudonyms.pseudonymize(tenantId, typeId, properties, retained)
    } catch (failure: BlfException) {
        if (failure.code == ErrorCode.PSEUDONYMIZATION_UNAVAILABLE && d(CMD_PSEUDO_FAILURE_KEEPS_PARTIAL_STATE)) {
            partial()
        }
        throw failure
    }

    /** Die Eigenschaften ohne die pseudonymisierten Attribute des Typs. */
    private fun <V> unnamed(typeId: String, properties: Map<String, V>): Map<String, V> =
        properties.filterKeys { it !in w.pseudonyms.modes(typeId) }

    /** Die Verletzung [candidate] pseudonymisiert vor ihrer Stelle; das Ergebnis entfällt. */
    private fun early(
        candidate: ObjectPortDefect,
        tenantId: TenantId,
        typeId: String,
        props: Map<String, ObjectValue?>,
    ) {
        if (d(candidate)) w.pseudonyms.pseudonymize(tenantId, typeId, named(props))
    }

    private fun result(id: UUID, version: Long, relations: List<WrittenRelation>) = ObjectWriteResult(
        id, version, if (d(CMD_RESULT_SCHEMA_VERSION_EMPTY)) "" else w.schemaVersion, relations,
        emptyList(),
    )

    private fun denied(): Nothing = throw BlfException(ErrorCode.ACCESS_DENIED)

    private fun requireKnown(typeId: String) {
        if (w.attributes(typeId) == null) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    /** Eine Relationsart ohne Deklaration verweigert auch ein Recht, das sie nennt (SPEC-382 Nr. 1 h)). */
    private fun requireRelationRight(grants: Grants, relationTypeId: String) {
        if (relationTypeId !in w.declarations && !d(CMD_UNDECLARED_RELATION_CREATE_ALLOWED)) denied()
        if (!grants.createsRelation(relationTypeId) && !d(CMD_RELATION_CREATE_RIGHT_UNCHECKED)) denied()
    }

    private fun requireRelationDeleteRight(grants: Grants, relationTypeId: String) {
        if (!grants.deletesRelation(relationTypeId) && !d(CMD_RELATION_DELETE_RIGHT_UNCHECKED)) denied()
    }

    private fun mismatch(schemaVersion: String?) = schemaVersion != null && schemaVersion != w.schemaVersion

    /** Unbekannter Typ, unbekanntes oder berechnetes Attribut und fremde `schemaVersion` (SPEC-440 Nr. 2 g)). */
    private fun checkSchema(typeId: String, attributeIds: Set<String>, schemaVersion: String?) {
        val attributes = w.attributes(typeId) ?: throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        if (!attributes.containsAll(attributeIds) && !d(CMD_UNKNOWN_ATTRIBUTE_ACCEPTED)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        if (attributeIds.any { it in w.calculated(typeId) } && !d(CMD_CALCULATED_ATTRIBUTE_ACCEPTED)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        if (mismatch(schemaVersion) && !d(CMD_SCHEMA_VERSION_UNCHECKED)) {
            throw BlfException(ErrorCode.UNSUPPORTED_CONTRACT_VERSION)
        }
    }

    /**
     * Die Relationen, die ein Aufruf anlegt: Art deklariert, Quelle vom Typ der Deklaration, Ziel im Mandanten, lesbar
     * und vom Zieltyp, sonst `RELATION_INVALID` (SPEC-125 a), SPEC-383 Nr. 3); eine bestehende legt keine zweite an
     * (SPEC-440 Nr. 2 e)).
     */
    private fun plan(
        tenantId: TenantId,
        grants: Grants,
        sourceTypeId: String,
        sourceId: UUID?,
        additions: List<RelationAddition>,
    ): List<Added> = (if (d(CMD_CREATE_DUPLICATE_TARGETS)) additions else additions.distinct()).map { addition ->
        val declaration = declaration(addition.relationTypeId)
        requireSourceType(declaration, sourceTypeId)
        val target = target(tenantId, grants, addition.targetId)
        requireTargetType(declaration, target.typeId)
        val present = existing(tenantId, addition.relationTypeId, sourceId, target.id)
        Added(addition.relationTypeId, addition.targetId, present.takeUnless { d(CMD_RELATION_EXISTING_DUPLICATES) })
    }

    /** Die Deklaration der Relationsart; eine unbekannte ist nach der Berechtigung `SCHEMA_VALIDATION_FAILED`. */
    private fun declaration(relationTypeId: String): RelationDeclaration {
        val code = if (d(CMD_UNKNOWN_RELATION_TYPE_DENIED)) ErrorCode.ACCESS_DENIED
        else ErrorCode.SCHEMA_VALIDATION_FAILED
        return w.declarations[relationTypeId] ?: throw BlfException(code)
    }

    /** Ein nicht vorhandenes und ein nicht lesbares Ziel sind nicht unterscheidbar (SPEC-126). */
    private fun target(tenantId: TenantId, grants: Grants, targetId: UUID): StoredObject {
        val own = w.objectsOf(tenantId)[targetId]
        val found = if (d(CMD_RELATION_TARGET_OTHER_TENANT_ACCEPTED)) own ?: w.findAnyTenant(targetId) else own
        if (found == null) {
            val code = if (d(CMD_RELATION_TARGET_MISSING_NOT_FOUND)) ErrorCode.OBJECT_NOT_FOUND
            else ErrorCode.RELATION_INVALID
            throw BlfException(code)
        }
        if (!grants.reads(found) && !d(CMD_RELATION_TARGET_UNREADABLE_ACCEPTED)) {
            val code = if (d(CMD_RELATION_TARGET_UNREADABLE_DISTINGUISHABLE)) ErrorCode.ACCESS_DENIED
            else ErrorCode.RELATION_INVALID
            throw BlfException(code)
        }
        return found
    }

    private fun existing(
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID?,
        targetId: UUID,
    ): RelationInstance? =
        sourceId?.let { source ->
            w.relationsOf(tenantId).values.firstOrNull {
                it.relationTypeId == relationTypeId && it.sourceId == source && it.targetId == targetId
            }
        }

    /** Kardinalität der Relationsarten des Typs für den Stand nach der Änderung, auch `min` (SPEC-440 Nr. 2 c)). */
    private fun checkCardinality(
        typeId: String,
        added: List<Added>,
        existing: List<RelationInstance>,
        removed: List<RelationInstance>,
    ) {
        for (declaration in w.declarations.values.filter { it.sourceTypeId == typeId }) {
            val kept = existing.count { it.relationTypeId == declaration.relationTypeId } -
                removed.count { it.relationTypeId == declaration.relationTypeId }
            val fresh = added.count { it.relationTypeId == declaration.relationTypeId && it.existing == null }
            val withoutFresh = !d(CMD_CARDINALITY_MIN_BEFORE_ADD)
            val minCount = kept + if (withoutFresh) fresh else 0
            val extra = if (d(CMD_CARDINALITY_MAX_PLUS_ONE)) 1 else 0
            val maxAllowed = declaration.max?.plus(extra) ?: Int.MAX_VALUE
            val minOk = minCount >= declaration.min || d(CMD_CARDINALITY_MIN_UNCHECKED)
            val maxOk = kept + fresh <= maxAllowed || d(CMD_CARDINALITY_MAX_UNCHECKED)
            if (!minOk || !maxOk) throw BlfException(ErrorCode.RELATION_INVALID)
        }
    }

    private fun write(tenantId: TenantId, sourceId: UUID, added: List<Added>): List<WrittenRelation> =
        added.map { plan ->
            val stored = plan.existing ?: RelationInstance(
                tenantId, w.newId(), plan.relationTypeId, sourceId, plan.targetId,
                if (d(CMD_RELATION_STARTS_AT_ZERO)) 0 else 1,
            ).also { w.relationsOf(tenantId)[it.relationId] = it }
            WrittenRelation(plan.relationTypeId, stored.relationId, plan.targetId)
        }

    @Synchronized
    override fun update(context: SecurityContext, command: ObjectUpdate): ObjectWriteResult {
        val tenantId = w.admit(context, changes = true)
        w.requireCommandId(command.commandId)
        form(
            command.typeId, command.properties.keys,
            command.addRelations.map { it.relationTypeId } + command.removeRelations.map { it.relationTypeId },
        )
        w.requireActive(tenantId, write = true)
        val content = if (d(CMD_CID_CONTENT_WITHOUT_VERSION)) {
            command.copy(commandId = "", expectedVersion = 0)
        } else {
            command.copy(commandId = "")
        }
        val masked = commandContent(tenantId, content.typeId, content.properties) { content.copy(properties = it) }
        val reads = { updateReads(tenantId, command) }
        val changes = RequiredChanges(command.properties.keys, command.addRelations.map(::addedTarget)) { grants ->
            grants.updates(command.typeId) && command.removeRelations.all { grants.deletesRelation(it.relationTypeId) }
        }
        return w.once(tenantId, context, "update", command.commandId, content, changes, reads, masked) {
            doUpdate(tenantId, context, command, it)
        } as ObjectWriteResult
    }

    private fun <V : ObjectValue?> commandContent(
        tenantId: TenantId,
        typeId: String,
        properties: Map<String, V>,
        withProperties: (Map<String, V>) -> Any,
    ): ((String) -> Any)? {
        val modes = w.pseudonyms.modes(typeId)
        val clear = properties.mapNotNull { (name, value) ->
            if (name in modes && value is TypedValue.Text) name to value.value else null
        }.toMap()
        if (clear.isEmpty()) return null
        val remaining = withProperties(properties - clear.keys)
        return { keyId ->
            val macs = clear.mapValues { (name, value) -> w.pseudonyms.commandMac(tenantId, typeId, name, keyId, value) }
            MaskedContent(remaining, macs)
        }
    }

    private fun updateReads(tenantId: TenantId, command: ObjectUpdate): RequiredReads {
        val attributes = command.properties.filterValues { it != null || !d(CMD_UPDATE_REMOVED_ATTRIBUTE_UNCHECKED) }
        val targets = command.removeRelations.sortedBy { it.relationId.toString() }.flatMap { removal ->
            removalReads(removal.relationTypeId, w.relationsOf(tenantId)[removal.relationId]?.takeIf {
                it.relationTypeId == removal.relationTypeId &&
                    (it.sourceId == command.objectId || d(CMD_REMOVE_RELATION_WRONG_SOURCE_ACCEPTED))
            })
        }
        return RequiredReads(ReadRight(command.typeId, command.objectId), attributes.keys, targets)
    }

    /**
     * Das Ziel einer vorhandenen, sonst beide Typen der Deklaration, ohne sie die genannte Kennung (SPEC-383 Nr. 4 a)
     * und b)).
     */
    private fun removalReads(relationTypeId: String, found: RelationInstance?): List<ReadRight> {
        val declaration = w.declarations[relationTypeId]
            ?: return listOf(ReadRight(relationTypeId, null)).filterNot { d(CMD_UNDECLARED_REMOVAL_READ_UNCHECKED) }
        if (found != null) return listOf(ReadRight(declaration.targetTypeId, found.targetId))
        if (d(CMD_MISSING_RELATION_DISCLOSED_WITHOUT_TYPE_READ)) return emptyList()
        val target = ReadRight(declaration.targetTypeId, null).takeUnless { d(CMD_MISSING_RELATION_ONLY_SOURCE_TYPE) }
        return listOfNotNull(ReadRight(declaration.sourceTypeId, null), target)
    }

    /** Die Leserechte der entfernten Ziele; [found] nennt, ob die Verletzungen ein vorhandenes Ziel betreffen. */
    private fun requireTargetReads(tenantId: TenantId, grants: Grants, reads: RequiredReads, found: Boolean) {
        if (found && d(CMD_REMOVE_TARGET_UNCHECKED)) return
        try {
            reads.targets.forEach { w.requireRead(tenantId, grants, it) }
        } catch (denied: BlfException) {
            if (found && d(CMD_REMOVE_HIDDEN_TARGET_INVALID)) throw BlfException(ErrorCode.RELATION_INVALID)
            throw denied
        }
    }

    private fun doUpdate(
        tenantId: TenantId, context: SecurityContext, command: ObjectUpdate, reads: RequiredReads,
    ): ObjectWriteResult {
        val grants = Grants(context)
        w.pseudonyms.checkEarlyCommandMac(tenantId, command.typeId, named(command.properties))
        early(CMD_PSEUDO_BEFORE_PERMISSION, tenantId, command.typeId, command.properties)
        if (!d(CMD_UPDATE_READ_UNCHECKED)) w.requireRead(tenantId, grants, checkNotNull(reads.source))
        w.requireAttributeReads(grants, reads.attributes)
        val removesFound = command.removeRelations.any { it.relationId in w.relationsOf(tenantId) }
        val late = d(CMD_REMOVE_TARGET_AFTER_ADDITION)
        if (!late) requireTargetReads(tenantId, grants, reads, removesFound)
        val right = updateRight(grants, command)
        if (right) early(CMD_PSEUDO_BEFORE_VERSION, tenantId, command.typeId, command.properties)
        val stored = locate(tenantId, command.typeId, command.objectId, right, command.expectedVersion)
        val before = w.instance(tenantId, stored)
        early(CMD_PSEUDO_BEFORE_SCHEMA, tenantId, command.typeId, command.properties)
        checkSchema(command.typeId, command.properties.keys, command.schemaVersion)
        val kept = merge(stored.properties, unnamed(command.typeId, command.properties))
        val bumpsEarly = d(CMD_UPDATE_RELATION_FAILURE_KEEPS_PROPERTIES)
        if (bumpsEarly) apply(stored, kept, changed(stored, kept, command))
        command.addRelations.forEach { requireRelationRight(grants, it.relationTypeId) }
        early(CMD_PSEUDO_BEFORE_RELATIONS, tenantId, command.typeId, command.properties)
        val added = plan(tenantId, grants, command.typeId, stored.id, command.addRelations)
        if (late) requireTargetReads(tenantId, grants, reads, removesFound)
        val removed = removals(tenantId, grants, stored.id, command.removeRelations)
        val existing = w.relationsOf(tenantId).values.filter { it.sourceId == stored.id }
        checkCardinality(command.typeId, added, existing, removed)
        w.pseudonyms.checkUnchangedOrRemoved(tenantId, command.typeId, stored.properties.keys, command.properties)
        val retained = retainedTokens(stored, command)
        val formed = pseudonymized(tenantId, command.typeId, named(command.properties), retained) {
            apply(stored, kept, true)
            write(tenantId, stored.id, added)
        }
        val merged = merge(stored.properties, command.properties + formed)
        w.guards.check(before, before.copy(version = before.version + 1, properties = merged), command.properties)
        if (!bumpsEarly) apply(stored, merged, changed(stored, merged, command))
        removed.forEach { w.relationsOf(tenantId).remove(it.relationId) }
        val written = write(tenantId, stored.id, added)
        val relationBump = d(CMD_UPDATE_RELATION_BUMPS_VERSION) && (added.isNotEmpty() || removed.isNotEmpty())
        if (relationBump) stored.version++
        return result(stored.id, stored.version, written)
    }

    /** Das Recht zum Ändern, danach `attribute.write` und die Deklaration jeder entfernten Relationsart. */
    private fun updateRight(grants: Grants, command: ObjectUpdate): Boolean {
        val right = grants.updates(command.typeId) || d(CMD_UPDATE_RIGHT_UNCHECKED)
        if (right && !grants.writes(command.properties.keys) && !d(CMD_UPDATE_ATTRIBUTE_WRITE_UNCHECKED)) denied()
        if (right && !d(CMD_UNDECLARED_REMOVAL_AFTER_VERSION)) {
            command.removeRelations.forEach { declaration(it.relationTypeId) }
        }
        return right
    }

    private fun retainedTokens(
        stored: StoredObject,
        command: ObjectUpdate,
    ): (Map<String, ObjectValue>) -> Map<String, ObjectValue> {
        val modes = w.pseudonyms.modes(command.typeId)
        val retained = stored.properties.filterKeys {
            it !in command.properties && modes[it] == PseudonymizationMode.TOKENIZED
        }
        return { formed ->
            val merged = merge(stored.properties, command.properties + formed)
            if (changed(stored, merged, command)) retained else emptyMap()
        }
    }

    private fun named(properties: Map<String, ObjectValue?>): Map<String, ObjectValue> =
        properties.mapNotNull { (name, value) -> value?.let { name to it } }.toMap()

    private fun changed(stored: StoredObject, merged: Map<String, ObjectValue>, command: ObjectUpdate) =
        merged != stored.properties || (d(CMD_UPDATE_NULL_ABSENT_BUMPS) && nullsAbsent(stored, command))

    private fun nullsAbsent(stored: StoredObject, command: ObjectUpdate) =
        command.properties.any { (name, value) -> value == null && name !in stored.properties }

    private fun merge(stored: Map<String, ObjectValue>, update: Map<String, ObjectValue?>): Map<String, ObjectValue> {
        if (update.isEmpty()) return stored
        val replaced = if (d(CMD_UPDATE_DROPS_UNNAMED)) emptyMap() else stored
        val merged = replaced.toMutableMap()
        update.forEach { (name, value) ->
            if (value == null) {
                if (!d(CMD_UPDATE_NULL_KEEPS_VALUE)) merged.remove(name)
            } else {
                merged[name] = value
            }
        }
        return merged
    }

    private fun apply(stored: StoredObject, merged: Map<String, ObjectValue>, changed: Boolean) {
        val bump = d(CMD_UPDATE_NOOP_BUMPS) || (changed && !d(CMD_UPDATE_NO_VERSION_BUMP))
        stored.properties = merged
        if (bump) stored.version += if (d(CMD_UPDATE_BUMPS_BY_TWO)) 2 else 1
    }

    /**
     * Berechtigung, Existenz und erwartete Version (SPEC-440 Nr. 5 e) und g), SPEC-126): Für eine nicht vorhandene
     * Kennung entscheidet die Berechtigung für den Typ; ohne Recht ist die Antwort `ACCESS_DENIED`.
     */
    private fun locate(
        tenantId: TenantId,
        typeId: String,
        objectId: UUID,
        right: Boolean,
        expected: Long,
    ): StoredObject {
        val before = !d(CMD_PERMISSION_AFTER_EXISTENCE) && !d(CMD_PERMISSION_AFTER_VERSION)
        if (before && !right) denied()
        if (before) requireKnown(typeId)
        val found = if (d(CMD_OBJECT_IGNORES_TENANT)) w.findAnyTenant(objectId) else w.find(tenantId, typeId, objectId)
        val missing = if (d(CMD_MISSING_IS_VERSION_CONFLICT)) ErrorCode.OBJECT_VERSION_CONFLICT
        else ErrorCode.OBJECT_NOT_FOUND
        val stored = found ?: throw BlfException(missing)
        if (!before && d(CMD_PERMISSION_AFTER_EXISTENCE) && !right) denied()
        checkVersion(stored, expected)
        if (d(CMD_PERMISSION_AFTER_VERSION) && !right) denied()
        return stored
    }

    private fun checkVersion(stored: StoredObject, expected: Long) {
        val conflict = when {
            d(CMD_VERSION_UNCHECKED) -> false
            d(CMD_VERSION_ONLY_LOWER_REJECTED) -> expected < stored.version
            d(CMD_VERSION_ONLY_HIGHER_REJECTED) -> expected > stored.version
            else -> expected != stored.version
        }
        if (conflict) throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
    }

    private fun removals(
        tenantId: TenantId,
        grants: Grants,
        sourceId: UUID,
        removals: List<RelationToRemove>,
    ): List<RelationInstance> = removals.map { removal ->
        val stored = w.relationsOf(tenantId)[removal.relationId]
        val relation = stored?.takeIf {
            it.relationTypeId == removal.relationTypeId &&
                (it.sourceId == sourceId || d(CMD_REMOVE_RELATION_WRONG_SOURCE_ACCEPTED))
        } ?: rejectEmbeddedRemoval(grants, removal, stored)
        requireRelationDeleteRight(grants, relation.relationTypeId)
        if (relation.version != removal.expectedVersion && !d(CMD_RELATION_REMOVE_VERSION_UNCHECKED)) {
            throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
        }
        relation
    }

    /**
     * Eine fehlende oder fremde Relation ist nach den Leserechten an beiden Typen `OBJECT_NOT_FOUND` (SPEC-440 Nr. 4
     * e), SPEC-126); eine Frage `relation.delete` ohne Ziel gibt es nicht (SPEC-382 Nr. 1 h)).
     */
    private fun rejectEmbeddedRemoval(grants: Grants, removal: RelationToRemove, stored: RelationInstance?): Nothing {
        declaration(removal.relationTypeId)
        if (d(CMD_REMOVE_ASKS_RELATION_RIGHT_FIRST)) requireRelationDeleteRight(grants, removal.relationTypeId)
        val detail = if (stored != null && d(CMD_REMOVE_MESSAGE_REVEALS_OTHER_SOURCE)) {
            "${removal.relationId} (${stored.sourceId})"
        } else {
            removal.relationId.toString()
        }
        throw BlfException(ErrorCode.OBJECT_NOT_FOUND, "${ErrorCode.OBJECT_NOT_FOUND.name}: $detail")
    }

    private fun requireSourceType(declaration: RelationDeclaration, actual: String) {
        if (declaration.sourceTypeId != actual && !d(CMD_RELATION_WRONG_SOURCE_ACCEPTED)) {
            throw BlfException(ErrorCode.RELATION_INVALID)
        }
    }

    private fun requireTargetType(declaration: RelationDeclaration, actual: String) {
        if (declaration.targetTypeId != actual && !d(CMD_RELATION_WRONG_TARGET_ACCEPTED)) {
            throw BlfException(ErrorCode.RELATION_INVALID)
        }
    }

    @Synchronized
    override fun delete(context: SecurityContext, command: ObjectDeletion): ObjectWriteResult {
        val tenantId = w.admit(context, changes = true)
        w.requireCommandId(command.commandId)
        form(command.typeId, emptySet(), emptyList())
        w.requireActive(tenantId, write = true)
        val reads = { RequiredReads(ReadRight(command.typeId, command.objectId)) }
        val content = command.copy(commandId = "")
        val changes = RequiredChanges { it.deletes(command.typeId) }
        return w.once(tenantId, context, "delete", command.commandId, content, changes, reads) {
            if (!d(CMD_DELETE_READ_UNCHECKED)) w.requireReads(tenantId, Grants(context), it)
            doDelete(tenantId, context, command)
        } as ObjectWriteResult
    }

    private fun doDelete(tenantId: TenantId, context: SecurityContext, command: ObjectDeletion): ObjectWriteResult {
        val grants = Grants(context)
        val right = grants.deletes(command.typeId) || d(CMD_DELETE_RIGHT_UNCHECKED)
        val expected = if (d(CMD_DELETE_VERSION_UNCHECKED)) -1L else command.expectedVersion
        val stored = if (d(CMD_DELETE_REFERENCED_BEFORE_VERSION)) {
            locate(tenantId, command.typeId, command.objectId, right, expected = Long.MIN_VALUE).also {
                checkReferences(tenantId, grants, it)
            }
        } else {
            locate(tenantId, command.typeId, command.objectId, right, expected)
        }
        val outgoing = w.relationsOf(tenantId).values.filter { it.sourceId == stored.id }
        injectRelationChecksOnObjectDeletion(tenantId, grants, outgoing)
        if (d(CMD_DELETE_REMOVES_OUTGOING_BEFORE_CHECK)) removeAll(tenantId, outgoing)
        if (!d(CMD_DELETE_REFERENCED_BEFORE_VERSION)) checkReferences(tenantId, grants, stored)
        if (!d(CMD_DELETE_KEEPS_OUTGOING)) removeAll(tenantId, outgoing)
        if (d(CMD_DELETE_CASCADES_INCOMING)) removeAll(tenantId, incoming(tenantId, stored))
        if (!d(CMD_DELETE_KEEPS_OBJECT)) w.objectsOf(tenantId).remove(stored.id)
        val version = if (d(CMD_DELETE_VERSION_UNCHANGED)) stored.version else stored.version + 1
        val returned = if (d(CMD_DELETE_NAMES_REMOVED_RELATIONS)) {
            outgoing.map { WrittenRelation(it.relationTypeId, it.relationId, it.targetId) }
        } else {
            emptyList()
        }
        return result(stored.id, version, returned)
    }

    private fun injectRelationChecksOnObjectDeletion(
        tenantId: TenantId,
        grants: Grants,
        outgoing: List<RelationInstance>,
    ) {
        if (d(CMD_DELETE_ASKS_RELATION_RIGHT)) {
            outgoing.forEach { if (!grants.deletesRelation(it.relationTypeId)) denied() }
        }
        if (d(CMD_DELETE_ASKS_TARGET_READ)) {
            outgoing.forEach { if (!grants.reads(w.objectsOf(tenantId).getValue(it.targetId))) denied() }
        }
    }

    private fun removeAll(tenantId: TenantId, relations: List<RelationInstance>) =
        relations.forEach { w.relationsOf(tenantId).remove(it.relationId) }

    private fun incoming(tenantId: TenantId, stored: StoredObject): List<RelationInstance> {
        val selfCounts = d(CMD_DELETE_SELF_REFERENCE_BLOCKS)
        return w.relationsOf(tenantId).values.filter {
            it.targetId == stored.id && (selfCounts || it.sourceId != stored.id)
        }
    }

    /** Regulär enthält `OBJECT_REFERENCED` keine Angaben zu den Referenzierern (SPEC-126). */
    private fun checkReferences(tenantId: TenantId, grants: Grants, stored: StoredObject) {
        val referencing = incoming(tenantId, stored)
        if (referencing.isEmpty() || d(CMD_DELETE_IGNORES_REFERENCES)) return
        if (d(CMD_DELETE_CASCADES_INCOMING)) return
        fun readable(relation: RelationInstance) = grants.reads(w.objectsOf(tenantId).getValue(relation.sourceId))
        val disclosed = when (w.defect) {
            CMD_DELETE_REFERENCED_NAMES_READABLE -> referencing.filter(::readable)
            CMD_DELETE_REFERENCED_NAMES_HIDDEN -> referencing.filterNot(::readable)
            CMD_DELETE_REFERENCED_NAMES_ALL -> referencing
            else -> throw BlfException(ErrorCode.OBJECT_REFERENCED)
        }
        throw BlfException(ErrorCode.OBJECT_REFERENCED, "OBJECT_REFERENCED: ${disclosed.map { it.sourceId }}")
    }

    @Synchronized
    override fun createRelation(context: SecurityContext, command: RelationCreation): RelationWriteResult {
        val tenantId = w.admit(context, changes = true)
        w.requireCommandId(command.commandId)
        w.requireIdentifier(command.relationTypeId)
        w.requireActive(tenantId, write = true)
        val reads = { RequiredReads(sourceRead(tenantId, command.relationTypeId, command.sourceId)) }
        val content = command.copy(commandId = "")
        val added = addedTarget(RelationAddition(command.relationTypeId, command.targetId))
        val changes = RequiredChanges(additions = listOf(added))
        return w.once(tenantId, context, "createRelation", command.commandId, content, changes, reads) {
            if (!d(CMD_CREATE_RELATION_READ_UNCHECKED)) w.requireReads(tenantId, Grants(context), it)
            doCreateRelation(tenantId, context, command)
        } as RelationWriteResult
    }

    private fun addedTarget(addition: RelationAddition): AddedTarget {
        val typeId = w.declarations[addition.relationTypeId]?.targetTypeId ?: addition.relationTypeId
        return AddedTarget(addition.relationTypeId, ReadRight(typeId, addition.targetId))
    }

    /** Die Quelle, ohne sie der Quelltyp der Deklaration, ohne diese die genannte Kennung (SPEC-383 Nr. 4 b)). */
    private fun sourceRead(tenantId: TenantId, relationTypeId: String, sourceId: UUID): ReadRight {
        val stored = w.objectsOf(tenantId)[sourceId]
        return ReadRight(stored?.typeId ?: w.declarations[relationTypeId]?.sourceTypeId ?: relationTypeId, stored?.id)
    }

    private fun doCreateRelation(
        tenantId: TenantId,
        context: SecurityContext,
        command: RelationCreation,
    ): RelationWriteResult {
        val grants = Grants(context)
        requireRelationRight(grants, command.relationTypeId)
        val declaration = declaration(command.relationTypeId)
        val missing = if (d(CMD_RELATION_MISSING_SOURCE_INVALID)) ErrorCode.RELATION_INVALID
        else ErrorCode.OBJECT_NOT_FOUND
        val source = w.objectsOf(tenantId)[command.sourceId] ?: throw BlfException(missing)
        requireSourceType(declaration, source.typeId)
        val target = target(tenantId, grants, command.targetId)
        requireTargetType(declaration, target.typeId)
        val duplicate = existing(tenantId, command.relationTypeId, source.id, target.id)
        val added = listOf(Added(command.relationTypeId, target.id, null))
        val own = w.relationsOf(tenantId).values.filter { it.sourceId == source.id }
        if (d(CMD_RELATION_MAX_BEFORE_EXISTING)) checkCardinality(source.typeId, added, own, emptyList())
        if (duplicate != null && !d(CMD_RELATION_EXISTING_DUPLICATES)) {
            return RelationWriteResult(duplicate.relationId, duplicate.version)
        }
        checkCardinality(source.typeId, added, own, emptyList())
        val relation = write(tenantId, source.id, added).single()
        if (d(CMD_RELATION_BUMPS_OBJECT_VERSION)) source.version++
        return RelationWriteResult(relation.relationId, w.relationsOf(tenantId).getValue(relation.relationId).version)
    }

    @Synchronized
    override fun deleteRelation(context: SecurityContext, command: RelationDeletion): RelationWriteResult {
        val tenantId = w.admit(context, changes = true)
        w.requireCommandId(command.commandId)
        w.requireIdentifier(command.relationTypeId)
        w.requireActive(tenantId, write = true)
        val content = command.copy(commandId = "")
        val reads = { relationDeletionReads(tenantId, command) }
        val changes = RequiredChanges { it.deletesRelation(command.relationTypeId) }
        return w.once(tenantId, context, "deleteRelation", command.commandId, content, changes, reads) {
            doDeleteRelation(tenantId, context, command, it)
        } as RelationWriteResult
    }

    private fun relationDeletionReads(tenantId: TenantId, command: RelationDeletion): RequiredReads {
        val found = w.relationsOf(tenantId)[command.relationId]?.takeIf { it.relationTypeId == command.relationTypeId }
        val source = found?.let { sourceRead(tenantId, it.relationTypeId, it.sourceId) }
        return RequiredReads(source, targets = removalReads(command.relationTypeId, found))
    }

    private fun doDeleteRelation(
        tenantId: TenantId,
        context: SecurityContext,
        command: RelationDeletion,
        reads: RequiredReads,
    ): RelationWriteResult {
        val grants = Grants(context)
        reads.source?.takeUnless { d(CMD_DELETE_RELATION_READ_UNCHECKED) }?.let { w.requireRead(tenantId, grants, it) }
        requireTargetReads(tenantId, grants, reads, reads.source != null)
        declaration(command.relationTypeId)
        val relation = w.relationsOf(tenantId)[command.relationId]
            ?.takeIf { it.relationTypeId == command.relationTypeId }
        if (relation == null) {
            if (d(CMD_DELETE_RELATION_ASKS_RIGHT_FIRST)) requireRelationDeleteRight(grants, command.relationTypeId)
            if (d(CMD_RELATION_MISSING_DENIED)) denied()
            throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
        }
        requireRelationDeleteRight(grants, relation.relationTypeId)
        if (relation.version != command.expectedVersion && !d(CMD_RELATION_DELETE_VERSION_UNCHECKED)) {
            throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
        }
        val own = w.relationsOf(tenantId).values.filter { it.sourceId == relation.sourceId }
        val source = w.objectsOf(tenantId).getValue(relation.sourceId)
        checkCardinality(source.typeId, emptyList(), own, listOf(relation))
        if (!d(CMD_RELATION_DELETE_KEEPS_RELATION)) w.relationsOf(tenantId).remove(relation.relationId)
        if (d(CMD_RELATION_BUMPS_OBJECT_VERSION)) source.version++
        val version = if (d(CMD_RELATION_DELETE_VERSION_UNCHANGED)) relation.version else relation.version + 1
        return RelationWriteResult(relation.relationId, version)
    }
}
