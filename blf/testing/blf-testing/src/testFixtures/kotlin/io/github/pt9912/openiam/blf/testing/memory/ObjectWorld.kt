package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymFixture
import io.github.pt9912.openiam.blf.testing.ObjectRights
import io.github.pt9912.openiam.blf.testing.PseudonymOperation
import io.github.pt9912.openiam.blf.testing.RelationDeclaration
import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect.*
import java.time.Instant
import java.util.UUID

private const val MAX_COMMAND_ID = 128
private val COMMAND_ID = Regex("[A-Za-z0-9_.:-]+")
private val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")

/** Ein gespeichertes Objekt: Kennung, Typ, Version und Werte. */
internal class StoredObject(
    val id: UUID,
    val typeId: String,
    var version: Long,
    var properties: Map<String, ObjectValue>,
)

/** Ein verlangtes `object.read` am Objekt [objectId], ohne Kennung oder ohne Objekt am Typ (SPEC-383 Nr. 4 b)). */
internal class ReadRight(val typeId: String, val objectId: UUID?)

/**
 * Die Leserechte eines ändernden Aufrufs in der Folge nach SPEC-383 Nr. 4 a): Objekt bzw. Quelle, Attribute, Ziele der
 * entfernten Relationen. Eine Anlage verlangt keines ([none]).
 */
internal class RequiredReads(
    val source: ReadRight?, val attributes: Set<String> = emptySet(), val targets: List<ReadRight> = emptyList(),
) {
    companion object {
        val none = RequiredReads(null)
    }
}

/**
 * Die Rechte zum Ändern, die eine Wiederholung nach den Leserechten erneut verlangt (SPEC-443 Nr. 4): alles, was
 * [granted] prüft, `attribute.write` je [attributes], je Eintrag in [additions] das Leserecht am Ziel und
 * `relation.create`.
 */
internal class RequiredChanges(
    val attributes: Set<String> = emptySet(), val additions: List<AddedTarget> = emptyList(),
    val granted: (Grants) -> Boolean = { true },
)

/** Das Ziel [target] einer angelegten Relation der Art [relationTypeId]. */
internal class AddedTarget(val relationTypeId: String, val target: ReadRight)

/**
 * Der erste Aufruf einer `commandId`: Inhalt, Leserechte und Ergebnis, das die Wiederholung liefert (SPEC-443 Nr. 3 und
 * Nr. 4).
 */
internal class Recorded(
    val content: Any, val result: Any?, val macKeyId: String? = null, val reads: RequiredReads = RequiredReads.none,
)

/**
 * Der Zustand hinter den Objekt-Ports im Speicher und die Fixture, die ihn herstellt (SPEC-440, SPEC-125). Die Rechte
 * eines Principals trägt sein Sicherheitskontext als Zeichenketten, die [Grants] liest. Die Ports
 * [MemoryObjectCommands] und [MemoryObjectQueries] teilen diesen Zustand und tragen die Verletzung [defect].
 */
internal class ObjectWorld(val defect: ObjectPortDefect?) : ObjectPseudonymFixture {
    override val schemaVersion = "sha256:contract-schema"

    private val types = HashMap<String, Pair<Set<String>, Set<String>>>()
    private val states = HashMap<TenantId, TenantState>()
    private val ids = ArrayDeque<UUID>()
    private var generated = 0L
    private var ready = true

    /** Schlüsselsatz, Siegelzähler und Pseudonymisierung (SPEC-235, SPEC-236, SPEC-246). */
    val pseudonyms = MemoryObjectPseudonyms(defect)

    /** Die Wächter, die `create` und `update` nach der Formbildung rufen. */
    val guards = MemoryObjectGuards(this)

    val declarations = HashMap<String, RelationDeclaration>()
    val objects = HashMap<TenantId, MutableMap<UUID, StoredObject>>()
    val relations = HashMap<TenantId, MutableMap<UUID, RelationInstance>>()
    private val ledger = HashMap<List<String>, Recorded>()
    private val unavailable = HashMap<List<String>, BlfException>()

    fun d(candidate: ObjectPortDefect) = defect == candidate

    override fun declareType(
        typeId: String,
        attributes: Set<String>,
        calculated: Set<String>,
        pseudonymized: Map<String, PseudonymizationMode>,
    ) {
        types[typeId] = attributes to calculated
        pseudonyms.declare(typeId, pseudonymized)
    }

    override fun setKeys(tenantId: TenantId, keys: List<PseudonymKeyState>, active: Map<KeyPurpose, String>) =
        pseudonyms.setKeys(tenantId, keys, active)

    override fun recordKeys(tenantId: TenantId) = pseudonyms.recordKeys(tenantId)

    override fun limitSeals(tenantId: TenantId, remaining: Long) = pseudonyms.limitSeals(tenantId, remaining)

    override fun vaultFindCalls(tenantId: TenantId): Int = pseudonyms.vault.findCalls(tenantId)

    override fun failPseudonymization(
        tenantId: TenantId,
        operation: PseudonymOperation,
        attempts: Int,
        message: String,
    ) = pseudonyms.faults.fail(tenantId, operation, attempts, message)

    override fun conflictOnLookup(tenantId: TenantId, attempts: Int, winner: Boolean) =
        pseudonyms.vault.conflict(tenantId, attempts, winner)

    override fun guardedChanges(): List<List<MutationChange>> = guards.changes()

    override fun comparePseudonyms(enabled: Boolean) {
        guards.compares = enabled
    }

    /** Der Stand von [stored] als eigenständiger Wert. */
    fun instance(tenantId: TenantId, stored: StoredObject) =
        ObjectInstance(tenantId, stored.id, stored.typeId, schemaVersion, stored.version, stored.properties)

    override fun declareRelation(declaration: RelationDeclaration) {
        declarations[declaration.relationTypeId] = declaration
    }

    override fun nextIds(vararg ids: UUID) {
        this.ids.addAll(ids)
    }

    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    override fun setTenantState(tenantId: TenantId, state: TenantState) {
        states[tenantId] = state
    }

    override fun principal(tenantId: TenantId, principalId: String, rights: ObjectRights, issuer: String) =
        SecurityContext(principalId, "USER", issuer, tenantId.value, null, encode(rights), Instant.EPOCH, "corr")

    private fun encode(rights: ObjectRights): Set<String> =
        rights.readTypes.map { "read:$it" }.toSet() + rights.readObjects.map { "read-object:$it" } +
            rights.create.map { "create:$it" } + rights.update.map { "update:$it" } +
            rights.delete.map { "delete:$it" } + rights.createRelation.map { "create-relation:$it" } +
            rights.deleteRelation.map { "delete-relation:$it" } + rights.hiddenAttributes.map { "hide:$it" } +
            rights.deniedAttributes.map { "deny:$it" } + rights.unwritableAttributes.map { "no-write:$it" }

    fun newId(): UUID = ids.removeFirstOrNull() ?: UUID(1L, ++generated)

    fun attributes(typeId: String): Set<String>? = types[typeId]?.first

    fun calculated(typeId: String): Set<String> = types[typeId]?.second.orEmpty()

    fun objectsOf(tenantId: TenantId): MutableMap<UUID, StoredObject> = objects.getOrPut(tenantId) { LinkedHashMap() }

    fun relationsOf(tenantId: TenantId): MutableMap<UUID, RelationInstance> =
        relations.getOrPut(tenantId) { LinkedHashMap() }

    /** Das Objekt der Kennung im Mandanten, mit der Prüfung auf den Typ; ohne die Prüfung bei [ignoreType]. */
    fun find(tenantId: TenantId, typeId: String, id: UUID): StoredObject? =
        objectsOf(tenantId)[id]?.takeIf { it.typeId == typeId }

    fun findAnyTenant(id: UUID): StoredObject? = objects.values.firstNotNullOfOrNull { it[id] }

    /** Vor `READY` ist jeder Aufruf `NOT_INITIALIZED`; ohne Mandant im Kontext `TENANT_CONTEXT_MISSING`. */
    fun admit(context: SecurityContext, changes: Boolean = false): TenantId {
        if (!ready && !d(CMD_READY_UNCHECKED) && !d(QRY_READY_UNCHECKED)) {
            throw BlfException(ErrorCode.NOT_INITIALIZED)
        }
        if (changes) refuseActivity()
        return TenantId(context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING))
    }

    /** `SUSPENDED` und `DELETION_PENDING` enden mit `TENANT_SUSPENDED`, `DELETED` mit `TENANT_UNKNOWN`. */
    fun requireActive(tenantId: TenantId, write: Boolean) {
        val suspended = if (write) CMD_SUSPENDED_ALLOWED else QRY_SUSPENDED_ALLOWED
        val deleted =
            if (d(CMD_DELETED_AS_SUSPENDED)) ErrorCode.TENANT_SUSPENDED else ErrorCode.TENANT_UNKNOWN
        when (states[tenantId] ?: TenantState.ACTIVE) {
            TenantState.ACTIVE -> Unit
            TenantState.DELETED -> throw BlfException(deleted)
            else -> if (!d(suspended)) throw BlfException(ErrorCode.TENANT_SUSPENDED)
        }
    }

    /** Form einer Kennung der Typdeklaration (SPEC-253 Nr. 2). */
    fun requireIdentifier(identifier: String) {
        if (!IDENTIFIER.matches(identifier)) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    /** `commandId`: 1 bis 128 Zeichen `[A-Za-z0-9_.:-]` (SPEC-443 Nr. 1). */
    fun requireCommandId(commandId: String) {
        val minLength = if (d(CMD_CID_MIN_2)) 2 else 1
        val maxLength = when {
            d(CMD_CID_LENGTH_127) -> MAX_COMMAND_ID - 1
            d(CMD_CID_LENGTH_129) -> MAX_COMMAND_ID + 1
            else -> MAX_COMMAND_ID
        }
        val empty = commandId.isEmpty() && d(CMD_CID_EMPTY_ACCEPTED)
        val valid = empty || (commandId.length in minLength..maxLength && COMMAND_ID.matches(commandId))
        if (!valid && !d(CMD_CID_UNCHECKED)) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    private fun ledgerKey(tenantId: TenantId, context: SecurityContext, operation: String, commandId: String) = listOf(
        if (d(CMD_CID_IGNORES_TENANT)) "" else tenantId.value,
        if (d(CMD_CID_IGNORES_ISSUER)) "" else context.issuer,
        if (d(CMD_CID_SHARED_ACROSS_PRINCIPALS)) "" else context.principalId,
        if (d(CMD_CID_SHARED_ACROSS_OPERATIONS)) "" else operation,
        commandId,
    )

    /**
     * Führt [work] einmal je `commandId` aus: Die Wiederholung mit gleichem [content] liefert das erste Ergebnis, mit
     * anderem `COMMAND_ID_CONFLICT` (SPEC-443 Nr. 3 bis Nr. 5). Pseudonymisierte Inhalte vergleicht die Wiederholung
     * mit der MAC-ID der Aufzeichnung. Ein nicht lesbarer MAC steht vor Ergebnis und Inhaltskonflikt.
     */
    fun once(
        tenantId: TenantId,
        context: SecurityContext,
        operation: String,
        commandId: String,
        content: Any,
        changes: RequiredChanges,
        reads: () -> RequiredReads,
        maskedContent: ((String) -> Any)? = null,
        work: (RequiredReads) -> Any,
    ): Any {
        val key = ledgerKey(tenantId, context, operation, commandId)
        unavailable[key]?.let { throw it }
        ledger[key]?.let { prior ->
            replay(tenantId, prior, content, maskedContent) { recorded ->
                requireRepeatable(tenantId, Grants(context), recorded, changes)
            }?.let { return it }
        }
        val required = reads()
        if (d(CMD_CID_RECORDS_REJECTION)) ledger[key] = Recorded(content, null)
        val result = try {
            work(required)
        } catch (failure: BlfException) {
            if (failure.code == ErrorCode.PSEUDONYMIZATION_UNAVAILABLE && d(CMD_PSEUDO_UNAVAILABLE_IS_REPLAYED)) {
                unavailable[key] = failure
            }
            throw failure
        }
        if (!d(CMD_CID_NOT_RECORDED)) {
            val macKeyId = maskedContent?.let { pseudonyms.activeMac(tenantId) }
            val comparable = macKeyId?.let { maskedContent.invoke(it) } ?: content
            ledger[key] = Recorded(comparable, result, macKeyId, required)
        }
        return result
    }

    private fun replay(
        tenantId: TenantId,
        previous: Recorded,
        content: Any,
        maskedContent: ((String) -> Any)?,
        authorize: (RequiredReads) -> Unit,
    ): Any? {
        val macKeyId = previous.macKeyId?.let { pseudonyms.replayMac(tenantId, it) }
        val comparable = macKeyId?.let { maskedContent?.invoke(it) } ?: content
        if (previous.content != comparable && !d(CMD_CID_CONFLICT_IGNORED)) {
            throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
        }
        authorize(previous.reads)
        return previous.result?.takeUnless { d(CMD_CID_REPLAY_REAPPLIES) }
    }

    /**
     * Die Berechtigung einer Wiederholung: Leserechte, dann die Rechte zum Ändern (SPEC-443 Nr. 4). Ein nicht lesbares
     * Ziel einer angelegten Relation endet wie beim ersten Aufruf mit `RELATION_INVALID`.
     */
    private fun requireRepeatable(tenantId: TenantId, grants: Grants, reads: RequiredReads, changes: RequiredChanges) {
        if (!d(CMD_CID_REPLAY_READ_UNCHECKED)) requireReads(tenantId, grants, reads)
        val unchecked = d(CMD_CID_REPLAY_RIGHT_UNCHECKED)
        val writable = grants.writes(changes.attributes) || d(CMD_CID_REPLAY_ATTRIBUTE_WRITE_UNCHECKED)
        if (!writable || !unchecked && !changes.granted(grants)) throw BlfException(ErrorCode.ACCESS_DENIED)
        for (added in changes.additions) {
            if (!readable(tenantId, grants, added.target) && !d(CMD_CID_REPLAY_TARGET_UNCHECKED)) {
                throw BlfException(ErrorCode.RELATION_INVALID)
            }
            if (!unchecked && !grants.createsRelation(added.relationTypeId)) throw BlfException(ErrorCode.ACCESS_DENIED)
        }
    }

    /** Die erste fehlende Erlaubnis endet mit `ACCESS_DENIED`; `HIDE` für ein Attribut gilt wie `DENY`. */
    fun requireReads(tenantId: TenantId, grants: Grants, reads: RequiredReads) {
        reads.source?.let { requireRead(tenantId, grants, it) }
        if (reads.source != null) requireAttributeReads(grants, reads.attributes)
        reads.targets.forEach { requireRead(tenantId, grants, it) }
    }

    fun requireRead(tenantId: TenantId, grants: Grants, read: ReadRight) {
        if (!readable(tenantId, grants, read)) throw BlfException(ErrorCode.ACCESS_DENIED)
    }

    private fun readable(tenantId: TenantId, grants: Grants, read: ReadRight): Boolean {
        val stored = read.objectId?.let { find(tenantId, read.typeId, it) }
        return if (stored == null) grants.reads(read.typeId) else grants.reads(stored)
    }

    fun requireAttributeReads(grants: Grants, attributes: Set<String>) {
        val refused = attributes.any { grants.denies(it) || grants.hides(it) && !d(CMD_UPDATE_HIDE_ACCEPTED) }
        if (refused && !d(CMD_UPDATE_ATTRIBUTE_READ_UNCHECKED)) throw BlfException(ErrorCode.ACCESS_DENIED)
    }

}

/** Die Rechte, die der Sicherheitskontext trägt (Gegenstück zu `ObjectWorld.principal`). */
internal class Grants(private val context: SecurityContext) {
    private fun has(grant: String) = grant in context.permissions

    fun reads(typeId: String) = has("read:$typeId")

    fun readsObject(objectId: UUID) = has("read-object:$objectId")

    fun reads(stored: StoredObject) = reads(stored.typeId) || readsObject(stored.id)

    /** `object.read` für mindestens ein Objekt des Typs (`ANY_OF_TYPE`, SPEC-383). */
    fun readsAny(typeId: String, objects: Collection<StoredObject>) =
        reads(typeId) || objects.any { it.typeId == typeId && readsObject(it.id) }

    fun creates(typeId: String) = has("create:$typeId")

    fun updates(typeId: String) = has("update:$typeId")

    fun deletes(typeId: String) = has("delete:$typeId")

    fun createsRelation(relationTypeId: String) = has("create-relation:$relationTypeId")

    fun deletesRelation(relationTypeId: String) = has("delete-relation:$relationTypeId")

    /** `attribute.read` ist `HIDE`. */
    fun hides(attributeId: String) = has("hide:$attributeId")

    /** `attribute.read` ist `DENY`. */
    fun denies(attributeId: String) = has("deny:$attributeId")

    fun writes(attributeIds: Set<String>) = attributeIds.none { has("no-write:$it") }
}
