package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.model.storedObjectAfterWrite
import io.github.pt9912.openiam.blf.model.requireStoredObjectWrite
import io.github.pt9912.openiam.blf.model.requireStoredObjectValues
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.testing.CODE_ATTRIBUTE
import io.github.pt9912.openiam.blf.testing.FORM_ATTRIBUTE
import io.github.pt9912.openiam.blf.testing.STORE_OBJECT_TYPE
import io.github.pt9912.openiam.blf.testing.RELATION_MANY
import io.github.pt9912.openiam.blf.testing.RELATION_SINGLE
import java.util.UUID

private val signedUuidOrder = Comparator<UUID> { left, right -> left.compareTo(right) }

internal data class ObjectKey(val typeId: String, val objectId: UUID)

internal data class VersionKey(val typeId: String, val objectId: UUID, val version: Long)

internal data class FormsKey(val typeId: String, val objectId: UUID, val attributeId: String)

/**
 * `ObjectStore` im Speicher. `CODE_ATTRIBUTE` ist `@Unique` als Wert der Spalte, `FORM_ATTRIBUTE` über seine
 * Gleichheitsformen (SPEC-441 Nr. 4 a), c)); `OBJECT_REFERENCED` meldet ein Objekt mit eingehender Relation.
 * Jede genannte Form steht zusätzlich je Wert ([MemoryValueForms]). `eraseTenant` zählt Objekte samt Historie und
 * Formen. [tokenizedAttributes] nennt die Attribute mit `TOKENIZED`,
 * deren Spalte `pageByValue` mit Formen durchsucht.
 */
class MemoryObjectStore(
    private val defect: Defect?, val registeredTypes: Set<String>? = null,
    private val standCauses: MemoryStandCauseStore = MemoryStandCauseStore(),
    private val tokenizedAttributes: Set<String> = emptySet(),
) : ObjectStore, ObjectVersionProvenanceStore by MemoryVersionProvenance {
    private val valueForms = MemoryValueForms(defect)

    private fun key(tenantId: TenantId, typeId: String, objectId: UUID) =
        Key("object", tenantId.value, ObjectKey(typeId, objectId))

    private fun check(tx: Transaction, tenantId: TenantId) {
        if (defect != Defect.SCOPE_NOT_CHECKED) tx.requireScope(tenantId)
    }

    /** Ein Datensatz mit `tenantId` eines anderen Mandanten als dem Argument: [ScopeViolation] (SPEC-441 Nr. 2 g)). */
    private fun checkInstance(tenantId: TenantId, instance: ObjectInstance) {
        if (defect != Defect.ARGUMENT_TENANT_IGNORED && instance.tenantId != tenantId) throw ScopeViolation()
    }

    private fun checkEntry(tenantId: TenantId, entry: DeletionEntry) {
        if (defect != Defect.ARGUMENT_TENANT_IGNORED && entry.tenantId != tenantId) throw ScopeViolation()
    }

    private fun lookup(
        tx: MemoryTransaction,
        tenantId: TenantId,
        typeId: String,
        objectId: UUID,
        ignoreTenant: Boolean,
    ) =
        if (!ignoreTenant) key(tenantId, typeId, objectId).let { it to tx.get(it) }
        else tx.entries("object").entries.firstOrNull { it.key.id == ObjectKey(typeId, objectId) }
            ?.let { it.key to it.value } ?: (key(tenantId, typeId, objectId) to null)

    private fun objectsOf(tx: Transaction, tenantId: TenantId, ignoreTenant: Boolean) =
        tx.memory().entries("object").filterKeys { ignoreTenant || it.tenant == tenantId.value }

    override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
        check(tx, tenantId)
        return objectsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_READ).keys
            .map { it.id as ObjectKey }.firstOrNull { it.objectId == objectId }?.typeId
    }

    override fun lockReplaySubject(tx: Transaction, tenantId: TenantId, objectId: UUID): ReplaySubject? {
        val typeId = typeOf(tx, tenantId, objectId) ?: return null
        val objectKey = key(tenantId, typeId, objectId)
        tx.memory().lock(objectKey, LockMode.EXCLUSIVE)
        if (tx.memory().get(objectKey) == null) return null
        val relations = tx.memory().entries("relation").values.asSequence().map { it as RelationInstance }
            .filter { it.tenantId == tenantId && (it.sourceId == objectId || it.targetId == objectId) }
            .map { it.relationTypeId }.toSet()
        return ReplaySubject(typeId, relations)
    }

    override fun find(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        objectId: UUID,
        forUpdate: Boolean,
    ): ObjectInstance? {
        check(tx, tenantId)
        require(registeredTypes == null || typeId in registeredTypes) { "Nicht registrierter Objekttyp" }
        val ignoreTenant = defect == Defect.IGNORES_TENANT_READ
        val (key, value) = lookup(tx.memory(), tenantId, typeId, objectId, ignoreTenant)
        if (!forUpdate) return value as ObjectInstance?
        tx.memory().lock(key, LockMode.EXCLUSIVE)
        return lookup(tx.memory(), tenantId, typeId, objectId, ignoreTenant).second as ObjectInstance?
    }

    override fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
        causes: StandCauses,
    ) {
        check(tx, tenantId)
        checkInstance(tenantId, instance)
        requireStoredObjectValues(instance.properties.values)
        valueForms.requireValues(instance, equalityForms, Defect.VALUE_FORMS_CHECKED_LATE)
        require(causes.keys == instance.properties.keys + "\$id") { "Abweichende Urheberzuordnung der Objektanlage" }
        insertStored(tx, tenantId, instance, equalityForms)
        standCauses.initialize(tx, tenantId, instance, causes)
    }

    /** Der historische Einrichtungs-Testbestand stammt aus dem Layout vor Einführung der Urheberträger. */
    internal fun insertLegacyFixture(tx: Transaction, tenantId: TenantId, instance: ObjectInstance) {
        check(tx, tenantId)
        checkInstance(tenantId, instance)
        insertStored(tx, tenantId, instance, emptyMap())
    }

    private fun insertStored(
        tx: Transaction, tenantId: TenantId, instance: ObjectInstance, equalityForms: Map<String, List<EqualityForm>>,
    ) {
        val key = key(tenantId, instance.typeId, instance.id)
        tx.memory().lock(key, LockMode.EXCLUSIVE)
        if (tx.memory().get(key) != null) {
            throw tx.aborting(StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, instance.typeId))
        }
        if (defect != Defect.UNIQUE_NOT_ENFORCED_ON_INSERT) requireUnique(tx, tenantId, instance, equalityForms)
        tx.memory().put(key, instance)
        writeVersion(tx, key.tenant, instance)
        writeForms(tx, key.tenant, instance, equalityForms, replace = false)
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>,
        writtenProperties: Map<String, ObjectValue?>,
        causes: StandCauses,
    ): Boolean {
        check(tx, tenantId)
        checkInstance(tenantId, instance)
        requireStoredObjectWrite(instance, writtenProperties, causes)
        valueForms.requireValues(instance, equalityForms, Defect.VALUE_FORMS_CHECKED_AFTER_VERSION)
        val (key, _) = lookup(
            tx.memory(), tenantId, instance.typeId, instance.id, defect == Defect.IGNORES_TENANT_WRITE,
        )
        tx.memory().lock(key, LockMode.EXCLUSIVE)
        val stored = tx.memory().get(key) as ObjectInstance? ?: return false
        if (stored.version != expectedVersion && defect != Defect.STALE_VERSION_ACCEPTED) return false
        val next = storedObjectAfterWrite(stored, instance, writtenProperties)
        if (defect != Defect.UNIQUE_NOT_ENFORCED_ON_UPDATE) requireUnique(tx, tenantId, next, equalityForms)
        tx.memory().put(key, next)
        if (defect == Defect.HISTORY_KEEPS_LATEST_ONLY) {
            versionsOf(tx, key.tenant, instance.typeId, instance.id).forEach { tx.memory().remove(it.first) }
        }
        if (defect != Defect.HISTORY_NOT_WRITTEN_ON_UPDATE) writeVersion(tx, key.tenant, next)
        if (defect == Defect.FORMS_CLEARED_BY_UNMENTIONED) {
            formsOf(tx, key.tenant, instance.typeId, instance.id).forEach { tx.memory().remove(it.first) }
        }
        writeForms(tx, key.tenant, next, equalityForms, replace = defect != Defect.FORMS_KEEP_OLD)
        causes.toSortedMap().forEach { (attribute, origin) ->
            standCauses.unite(tx, tenantId, StandKey.Position(next.typeId, next.id, attribute), origin)
        }
        return true
    }

    override fun delete(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        objectId: UUID,
        expectedVersion: Long,
    ): Boolean {
        check(tx, tenantId)
        val (key, _) = lookup(tx.memory(), tenantId, typeId, objectId, defect == Defect.IGNORES_TENANT_WRITE)
        tx.memory().lock(key, LockMode.EXCLUSIVE)
        val stored = tx.memory().get(key) as ObjectInstance? ?: return false
        if (stored.version != expectedVersion && defect != Defect.DELETE_STALE_VERSION_ACCEPTED) return false
        if (defect != Defect.REFERENCED_DELETE_ALLOWED && isReferenced(tx, key.tenant, objectId)) {
            throw tx.aborting(StoreViolation(StoreViolationCode.OBJECT_REFERENCED, typeId))
        }
        if (defect == Defect.DELETE_NOTHING) return true
        tx.memory().remove(key)
        standCauses.removeObject(tx, tenantId, typeId, objectId)
        if (defect != Defect.DELETE_KEEPS_HISTORY) {
            versionsOf(tx, key.tenant, typeId, objectId).forEach { tx.memory().remove(it.first) }
        }
        if (defect != Defect.DELETE_KEEPS_FORMS) {
            formsOf(tx, key.tenant, typeId, objectId).forEach { tx.memory().remove(it.first) }
        }
        valueForms.removeObject(tx.memory(), key.tenant, ObjectKey(typeId, objectId), Defect.DELETE_KEEPS_VALUE_FORMS)
        return true
    }

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance> {
        check(tx, tenantId)
        val tenant = if (defect == Defect.IGNORES_TENANT_READ) null else tenantId.value
        val stored = versionsOf(tx, tenant, typeId, objectId, defect == Defect.VERSIONS_IGNORE_TYPE).map { it.second }
        return if (defect == Defect.VERSIONS_NEWEST_FIRST) stored.reversed() else stored
    }

    override fun page(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        after: UUID?,
        limit: Int,
    ): List<ObjectEntry> {
        check(tx, tenantId)
        val entries = objectsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).entries
            .filter { (it.key.id as ObjectKey).typeId == typeId }
            .map { ObjectEntry((it.key.id as ObjectKey).objectId, (it.value as ObjectInstance).version) }
        return paged(entries, after, limit, Defect.PAGE_IGNORES_AFTER)
    }

    override fun pageByValue(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        match: ValueMatch,
        values: List<ObjectValue>,
        after: UUID?,
        limit: Int,
    ): List<ObjectEntry> {
        check(tx, tenantId)
        if (defect != Defect.PAGE_BY_VALUE_UNFIT_VALUE_EMPTY) requireSearchValues(attributeId, match, values)
        val ignoreTenant = defect == Defect.IGNORES_TENANT_SELECTION
        val inForms = when (match) {
            ValueMatch.FORM_TABLE -> defect != Defect.FORM_TABLE_SEARCHES_COLUMN
            ValueMatch.COLUMN -> defect == Defect.COLUMN_SEARCHES_FORM_TABLE
        }
        val entries = if (inForms) {
            val wanted = values.mapNotNull(::formText).toSet()
            val hits = tx.memory().entries("object-forms").flatMap { (key, value) ->
                val forms = key.id as FormsKey
                if (!(ignoreTenant || key.tenant == tenantId.value) || forms.typeId != typeId ||
                    forms.attributeId != attributeId
                ) {
                    emptyList()
                } else {
                    (value as List<*>).filter { (it as EqualityForm).form in wanted }
                        .map { key.tenant to forms.objectId }
                }
            }
            objectsOf(tx, tenantId, ignoreTenant).entries.filter { (it.key.id as ObjectKey).typeId == typeId }
                .flatMap { (key, value) ->
                    val own = (key.id as ObjectKey).objectId
                    List(hits.count { it == key.tenant to own }) { ObjectEntry(own, (value as ObjectInstance).version) }
                }
        } else {
            objectsOf(tx, tenantId, ignoreTenant).entries.filter { (key, value) ->
                (key.id as ObjectKey).typeId == typeId && (value as ObjectInstance).let { instance ->
                    if (defect == Defect.COLUMN_IGNORES_ATTRIBUTE) instance.properties.values.any { it in values }
                    else instance.properties[attributeId] in values
                }
            }.map { ObjectEntry((it.key.id as ObjectKey).objectId, (it.value as ObjectInstance).version) }
        }
        val distinct = if (defect == Defect.PAGE_BY_VALUE_DUPLICATES) entries else entries.distinct()
        return paged(distinct, after, limit, Defect.PAGE_BY_VALUE_IGNORES_AFTER)
    }

    private fun requireSearchValues(attributeId: String, match: ValueMatch, values: List<ObjectValue>) {
        require(UndeterminedValue !in values) { "Suchwert ist unbestimmt" }
        require(match == ValueMatch.FORM_TABLE ||
            values.all { (it is PseudonymizedValue) == (attributeId in tokenizedAttributes) }) {
            "Suchwert hat nicht die Speicherform des Attributs"
        }
    }

    override fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ): Int {
        check(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val ignoreTenant = defect == Defect.IGNORES_TENANT_WRITE
        var removed = 0
        val budget = if (defect == Defect.REMOVE_FORMS_IGNORES_LIMIT) Int.MAX_VALUE else limit
        val rows = tx.memory().entries("object-forms").filter { (key, _) ->
            val forms = key.id as FormsKey
            (ignoreTenant || key.tenant == tenantId.value) && forms.typeId == typeId && forms.attributeId == attributeId
        }
        for ((key, value) in rows) {
            val (gone, kept) = (value as List<*>).map { it as EqualityForm }.partition {
                (defect == Defect.REMOVE_FORMS_ALL_KEYS || it.keyId == keyId) &&
                    (removed < budget).also { room -> if (room) removed++ }
            }
            if (gone.isEmpty()) continue
            if (kept.isEmpty()) tx.memory().remove(key) else tx.memory().put(key, kept)
        }
        val rest = if (defect == Defect.REMOVE_FORMS_LIMIT_PER_STORE) limit else budget - removed
        val tenant = tenantId.value.takeUnless { ignoreTenant }
        val total = removed + valueForms.removeKey(tx.memory(), tenant, typeId, attributeId, keyId, rest)
        return if (defect == Defect.REMOVE_FORMS_COUNT_IS_LIMIT) limit else total
    }

    override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        check(tx, tenantId)
        checkEntry(tenantId, entry)
        val logKey = Key("deletion-log", tenantId.value, entryKey(entry))
        val pendingKey = Key("deletion-pending", tenantId.value, entryKey(entry))
        val logged = tx.memory().get(logKey) != null
        val repends = defect == Defect.DELETION_REPENDS_CONFIRMED && tx.memory().get(pendingKey) == null
        if (logged && defect != Defect.DELETION_RERECORD_OVERWRITES && !repends) return
        if (!logged || defect == Defect.DELETION_RERECORD_OVERWRITES) tx.memory().put(logKey, entry)
        if (defect != Defect.DELETION_NOT_PENDING) tx.memory().put(pendingKey, entry)
    }

    /** Die Ordnung bei gleichem `deletedAt`: nach `objectId` als Text, der Eintrag des Mandanten (leer) zuerst. */
    private fun tieOrder(): Comparator<DeletionEntry> = when (defect) {
        Defect.PENDING_TIE_REVERSED -> compareBy<DeletionEntry> { it.objectId?.toString().orEmpty() }.reversed()
        Defect.PENDING_TIE_SIGNED -> Comparator { left, right ->
            signedUuidOrder.compare(left.objectId ?: UUID(0, 0), right.objectId ?: UUID(0, 0))
        }
        else -> compareBy { it.objectId?.toString().orEmpty() }
    }

    override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int): List<DeletionEntry> {
        check(tx, tenantId)
        val ignoreTenant = defect == Defect.IGNORES_TENANT_SELECTION
        val oldestFirst = compareBy<DeletionEntry> { it.deletedAt }.then(tieOrder())
        val ordered = tx.memory().entries("deletion-pending").filterKeys { ignoreTenant || it.tenant == tenantId.value }
            .values.map { it as DeletionEntry }
            .sortedWith(if (defect == Defect.PENDING_NEWEST_FIRST) oldestFirst.reversed() else oldestFirst)
        return if (defect == Defect.PENDING_IGNORES_LIMIT) ordered else ordered.take(limit)
    }

    override fun countPendingDeletions(tx: Transaction, tenantId: TenantId): Long {
        check(tx, tenantId)
        return tx.memory().entries("deletion-pending").keys.count { it.tenant == tenantId.value }.toLong()
    }

    override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        check(tx, tenantId)
        checkEntry(tenantId, entry)
        if (defect == Defect.CONFIRM_KEEPS_PENDING) return
        val pending = tx.memory().entries("deletion-pending")
        val doomed = when (defect) {
            Defect.CONFIRM_REMOVES_ALL -> pending.filterKeys { it.tenant == tenantId.value }.keys
            Defect.IGNORES_TENANT_WRITE -> pending.filter { it.key.id == entryKey(entry) }.keys
            else -> setOf(Key("deletion-pending", tenantId.value, entryKey(entry)))
        }
        doomed.forEach { tx.memory().remove(it) }
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        check(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val own = objectsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE).keys
        val doomed = if (defect == Defect.ERASE_IGNORES_LIMIT) own else own.take(limit)
        var versionRows = 0
        var formRows = 0
        for (key in doomed) {
            tx.memory().lock(key, LockMode.EXCLUSIVE)
            val erased = key.id as ObjectKey
            tx.memory().remove(key)
            standCauses.removeObject(tx, tenantId, erased.typeId, erased.objectId)
            val versions = versionsOf(tx, key.tenant, erased.typeId, erased.objectId)
            versionRows += versions.size
            if (defect != Defect.ERASE_KEEPS_HISTORY) versions.forEach { tx.memory().remove(it.first) }
            val forms = formsOf(tx, key.tenant, erased.typeId, erased.objectId)
            formRows += forms.sumOf { (it.second as List<*>).size }
            if (defect != Defect.ERASE_KEEPS_FORMS) forms.forEach { tx.memory().remove(it.first) }
            valueForms.removeObject(tx.memory(), key.tenant, erased, Defect.ERASE_KEEPS_VALUE_FORMS)
        }
        if (defect == Defect.ERASE_REMOVES_LOG) {
            tx.memory().entries("deletion-log").keys.filter { it.tenant == tenantId.value }
                .forEach { tx.memory().remove(it) }
        }
        if (defect == Defect.ERASE_REMOVES_PENDING) {
            tx.memory().entries("deletion-pending").keys.filter { it.tenant == tenantId.value }
                .forEach { tx.memory().remove(it) }
        }
        return when (defect) {
            Defect.ERASE_COUNT_IS_LIMIT -> limit
            Defect.ERASE_COUNTS_VERSIONS -> versionRows
            Defect.ERASE_COUNTS_FORMS -> formRows
            else -> doomed.size
        }
    }

    private fun entryKey(entry: DeletionEntry) = entry.objectId?.toString().orEmpty()

    private fun formText(value: ObjectValue): String? = when (value) {
        is TypedValue.Text -> value.value
        is PseudonymizedValue -> if (defect == Defect.FORM_TABLE_IGNORES_PSEUDONYMIZED) null else value.form
        else -> null
    }

    /** Eine Seite nach der Ordnung der Kennung: vorzeichenlos, `after` ausgeschlossen, höchstens `limit`. */
    private fun paged(entries: List<ObjectEntry>, after: UUID?, limit: Int, ignoresAfter: Defect): List<ObjectEntry> {
        val order = if (defect == Defect.PAGE_ORDER_SIGNED) signedUuidOrder else unsignedUuidOrder
        val inclusive = defect == Defect.PAGE_AFTER_INCLUSIVE
        if (defect == Defect.PAGE_AFTER_NEEDS_OBJECT && after != null && entries.none { it.id == after }) {
            return emptyList()
        }
        val behind = entries.sortedWith { left, right -> order.compare(left.id, right.id) }.filter {
            after == null || defect == ignoresAfter ||
                order.compare(it.id, after).let { compared -> if (inclusive) compared >= 0 else compared > 0 }
        }
        return if (defect == Defect.PAGE_IGNORES_LIMIT) behind else behind.take(limit)
    }

    private fun versionsOf(
        tx: Transaction,
        tenant: String?,
        typeId: String,
        objectId: UUID,
        anyType: Boolean = false,
    ) =
        tx.memory().entries("object-version").filter { (key, _) ->
            val own = key.id as VersionKey
            (tenant == null || key.tenant == tenant) && (anyType || own.typeId == typeId) && own.objectId == objectId
        }.map { it.key to (it.value as ObjectVersionWithProvenance).instance }.sortedBy { it.second.version }

    private fun formsOf(tx: Transaction, tenant: String?, typeId: String, objectId: UUID) =
        tx.memory().entries("object-forms").filter { (key, _) ->
            val own = key.id as FormsKey
            (tenant == null || key.tenant == tenant) && own.typeId == typeId && own.objectId == objectId
        }.map { it.key to it.value }

    private fun writeVersion(tx: Transaction, tenant: String?, instance: ObjectInstance) {
        val key = Key("object-version", tenant, VersionKey(instance.typeId, instance.id, instance.version))
        tx.memory().put(key, ObjectVersionWithProvenance(instance, null))
    }

    private fun writeForms(
        tx: Transaction,
        tenant: String?,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
        replace: Boolean,
    ) {
        if (defect == Defect.FORMS_DROPPED) return
        for ((attributeId, forms) in equalityForms) {
            val key = Key("object-forms", tenant, FormsKey(instance.typeId, instance.id, attributeId))
            val old = (tx.memory().get(key) as List<*>?).orEmpty().map { it as EqualityForm }
            val merged = if (replace) forms else old + forms
            if (merged.isEmpty()) tx.memory().remove(key) else tx.memory().put(key, merged)
            valueForms.write(tx.memory(), tenant, instance, attributeId, forms)
        }
    }

    private fun isReferenced(tx: Transaction, tenant: String?, objectId: UUID) =
        tx.memory().entries("relation").any { (key, value) ->
            val relation = value as RelationInstance
            key.tenant == tenant &&
                (relation.targetId == objectId ||
                    (relation.sourceId == objectId && defect != Defect.SOURCE_REFERENCED_DELETE_ALLOWED))
        }

    private fun violation(attributeId: String, value: Any?) = StoreViolation(
        StoreViolationCode.UNIQUENESS_VIOLATED, STORE_OBJECT_TYPE,
        if (defect == Defect.UNIQUE_VIOLATION_LEAKS_VALUE) "$attributeId=$value" else attributeId,
    )

    /** Der Wert von `CODE_ATTRIBUTE` und jede Form von `FORM_ATTRIBUTE` gehört im Mandanten höchstens einem Objekt. */
    private fun requireUnique(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
    ) {
        val everyTenant = defect == Defect.UNIQUE_ACROSS_TENANTS
        val code = instance.properties[CODE_ATTRIBUTE]
        if (code != null) {
            val taken = tx.memory().entries("object").any { (key, value) ->
                val other = value as ObjectInstance
                (everyTenant || key.tenant == tenantId.value) && other.typeId == instance.typeId &&
                    other.id != instance.id && other.properties[CODE_ATTRIBUTE] == code
            }
            if (taken) throw tx.aborting(violation(CODE_ATTRIBUTE, code))
        }
        val forms = equalityForms[FORM_ATTRIBUTE].orEmpty()
        if (forms.isNotEmpty() && defect != Defect.FORM_UNIQUE_NOT_ENFORCED) {
            val taken = tx.memory().entries("object-forms").any { (key, value) ->
                val own = key.id as FormsKey
                (everyTenant || key.tenant == tenantId.value) && own.typeId == instance.typeId &&
                    own.attributeId == FORM_ATTRIBUTE && own.objectId != instance.id &&
                    (value as List<*>).any { it in forms }
            }
            if (taken) throw tx.aborting(violation(FORM_ATTRIBUTE, forms.first().form))
        }
    }
}

/** Form einer Relationsart, wie der Adapter sie deklariert: der Zieltyp, bei [single] höchstens eine je Quelle. */
private class RelationShape(val sourceType: String, val targetType: String, val single: Boolean)

/**
 * `RelationStore` im Speicher; die Ordnung der Kennung ist die vorzeichenlose Bytefolge. Die Arten `RELATION_MANY` und
 * `RELATION_SINGLE` (`max` 1) verbinden Objekte von `STORE_OBJECT_TYPE`; für sie prüft `insert` das Ziel im Mandanten
 * (SPEC-441 Nr. 4 c)), jede andere Art ohne Deklaration prüft es nicht.
 */
class MemoryRelationStore(
    private val defect: Defect?, registeredRelations: Set<String>? = null,
    private val declaredSourceTypes: Map<String, String> = emptyMap(),
) : RelationStore {
    private val standCauses = MemoryStandCauseStore()
    private val shapes = mapOf(
        RELATION_MANY to RelationShape(STORE_OBJECT_TYPE, STORE_OBJECT_TYPE, single = false),
        RELATION_SINGLE to RelationShape(STORE_OBJECT_TYPE, STORE_OBJECT_TYPE, single = true),
    ).filterKeys { registeredRelations == null || it in registeredRelations }
    val registeredKinds: Set<String> get() = shapes.keys

    private fun key(tenantId: TenantId, relationId: UUID) = Key("relation", tenantId.value, relationId)

    private fun check(tx: Transaction, tenantId: TenantId) {
        if (defect != Defect.SCOPE_NOT_CHECKED) tx.requireScope(tenantId)
    }

    private fun visible(tx: Transaction, tenantId: TenantId, typeId: String, ignoreTenant: Boolean) =
        tx.memory().entries("relation").values.map { it as RelationInstance }
            .filter { it.relationTypeId == typeId && (ignoreTenant || it.tenantId == tenantId) }

    private val byId = Comparator<RelationInstance> { left, right ->
        unsignedUuidOrder.compare(left.relationId, right.relationId)
    }

    private val bySignedId = Comparator<RelationInstance> { left, right -> left.relationId.compareTo(right.relationId) }

    private fun paged(
        relations: List<RelationInstance>,
        after: UUID?,
        limit: Int,
        signed: Defect,
        ignoresAfter: Defect,
        inclusive: Defect,
        ignoresLimit: Defect,
    ): List<RelationInstance> {
        if (defect == Defect.RELATION_AFTER_NEEDS_ENTRY && after != null && relations.none { it.relationId == after }) {
            return emptyList()
        }
        val order = if (defect == signed) bySignedId else byId
        val behind = relations.sortedWith(order).filter {
            after == null || defect == ignoresAfter || order.compare(it, it.copy(relationId = after)).let { compared ->
                if (defect == inclusive) compared >= 0 else compared > 0
            }
        }
        return if (defect == ignoresLimit) behind else behind.take(limit)
    }

    override fun find(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        relationId: UUID,
    ): RelationInstance? {
        check(tx, tenantId)
        return visible(tx, tenantId, relationTypeId, defect == Defect.IGNORES_TENANT_READ)
            .firstOrNull { it.relationId == relationId }
    }

    override fun between(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID,
        targetId: UUID,
    ): RelationInstance? {
        check(tx, tenantId)
        return visible(tx, tenantId, relationTypeId, defect == Defect.IGNORES_TENANT_SELECTION)
            .firstOrNull {
                (it.sourceId == sourceId || defect == Defect.BETWEEN_IGNORES_SOURCE) &&
                    (it.targetId == targetId || defect == Defect.BETWEEN_IGNORES_TARGET)
            }
    }

    override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
        check(tx, tenantId)
        if (defect != Defect.ARGUMENT_TENANT_IGNORED && relation.tenantId != tenantId) throw ScopeViolation()
        val shape = shapes[relation.relationTypeId]
        if (shape != null) {
            requireBothEnds(tx, tenantId, shape, relation)
            val second = shape.single && visible(tx, tenantId, relation.relationTypeId, false)
                .any { it.sourceId == relation.sourceId && it.relationId != relation.relationId }
            if (second && defect != Defect.MAX_ONE_NOT_ENFORCED) {
                throw tx.aborting(
                    StoreViolation(StoreViolationCode.RELATION_INVALID, relationTypeId = relation.relationTypeId),
                )
            }
        }
        val own = key(tenantId, relation.relationId)
        if (tx.memory().get(own) != null) {
            throw tx.aborting(
                StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, relationTypeId = relation.relationTypeId),
            )
        }
        tx.memory().put(own, relation)
        standCauses.unite(tx, tenantId, edge(tx, tenantId, relation), causes)
    }

    private fun edge(tx: Transaction, tenantId: TenantId, relation: RelationInstance): StandKey.Edges {
        val typeId = shapes[relation.relationTypeId]?.sourceType ?: declaredSourceTypes[relation.relationTypeId]
            ?: tx.memory().entries("object").values.map { it as ObjectInstance }
                .singleOrNull { it.tenantId == tenantId && it.id == relation.sourceId }?.typeId
        return StandKey.Edges(checkNotNull(typeId) { "Typ der Relationsquelle fehlt im Testaufbau" },
            relation.sourceId, relation.relationTypeId)
    }

    private fun requireBothEnds(tx: Transaction, tenantId: TenantId, shape: RelationShape, relation: RelationInstance) {
        val source = ObjectKey(shape.sourceType, relation.sourceId)
        val target = ObjectKey(shape.targetType, relation.targetId)
        val objects = tx.memory().entries("object").keys
        val hasSource = defect == Defect.SOURCE_NOT_REQUIRED || objects.any {
            it.id == source && it.tenant == tenantId.value
        }
        val hasTarget = defect == Defect.TARGET_NOT_REQUIRED || objects.any {
            it.id == target && (defect == Defect.TARGET_IN_ANY_TENANT || it.tenant == tenantId.value)
        }
        if (!hasSource || !hasTarget) {
            throw tx.aborting(
                StoreViolation(StoreViolationCode.RELATION_INVALID, relationTypeId = relation.relationTypeId),
            )
        }
    }

    override fun delete(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        relationId: UUID,
        expectedVersion: Long,
        causes: CauseSet,
    ): Boolean {
        check(tx, tenantId)
        val own = key(tenantId, relationId)
        val foreign = tx.memory().entries("relation").keys.firstOrNull { it.id == relationId }
        val key = if (defect == Defect.IGNORES_TENANT_WRITE) foreign ?: own else own
        val stored = tx.memory().get(key) as RelationInstance? ?: return false
        if (stored.version != expectedVersion && defect != Defect.STALE_VERSION_ACCEPTED) return false
        tx.memory().remove(key)
        standCauses.unite(tx, tenantId, edge(tx, tenantId, stored), causes)
        return true
    }

    override fun byTarget(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        targetId: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance> {
        check(tx, tenantId)
        val matching = visible(tx, tenantId, relationTypeId, defect == Defect.IGNORES_TENANT_SELECTION)
            .filter { it.targetId == targetId }
        return paged(
            matching, after, limit, Defect.PAGE_ORDER_SIGNED, Defect.BY_TARGET_IGNORES_AFTER,
            Defect.PAGE_AFTER_INCLUSIVE, Defect.PAGE_IGNORES_LIMIT,
        )
    }

    override fun bySource(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance> {
        check(tx, tenantId)
        val matching = visible(tx, tenantId, relationTypeId, defect == Defect.IGNORES_TENANT_SELECTION)
            .filter { it.sourceId == sourceId }
        return paged(
            matching, after, limit, Defect.PAGE_ORDER_SIGNED, Defect.BY_SOURCE_IGNORES_AFTER,
            Defect.PAGE_AFTER_INCLUSIVE, Defect.PAGE_IGNORES_LIMIT,
        )
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        check(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val own = tx.memory().entries("relation")
            .filterKeys { defect == Defect.IGNORES_TENANT_WRITE || it.tenant == tenantId.value }.keys
        val doomed = if (defect == Defect.ERASE_IGNORES_LIMIT) own else own.take(limit)
        doomed.forEach { tx.memory().remove(it) }
        return if (defect == Defect.ERASE_COUNT_IS_LIMIT) limit else doomed.size
    }
}
