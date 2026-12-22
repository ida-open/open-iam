package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import java.util.UUID

/** Objektspeicher der Komposition: der registrierte, ohne Typregister der des Bestandsaufbaus. */
internal class ObjectPersistence private constructor(
    val store: ObjectStore, val versionProvenance: ObjectVersionProvenanceStore,
) {
    companion object {
        fun of(registry: TypeRegistry?): ObjectPersistence =
            if (registry == null) LegacyRoleObjectStore.over(PostgresObjectStore()).let { ObjectPersistence(it, it) }
            else PostgresRegisteredObjectStore(registry.snapshots).let { ObjectPersistence(it, it) }
    }
}

/**
 * Objektspeicher des Bestandsaufbaus: `permissions` der Rolle ist an der Schnittstelle eine Liste von Texten
 * (SPEC-308 Nr. 1 a)). Die Spalte in `schema/durchstich.sql` ist Text und führt die Liste als kanonisches JSON-Array.
 * Grenze: Ein Spaltentext, der kein JSON-Array aus Texten ist, bleibt beim Lesen ein Text; wer eine Liste verlangt,
 * weist ihn ab.
 */
internal class LegacyRoleObjectStore private constructor(
    private val objects: ObjectStore,
    private val provenance: ObjectVersionProvenanceStore,
) : ObjectStore by objects, ObjectVersionProvenanceStore by provenance {
    companion object {
        private const val ROLE = "role"
        private const val PERMISSIONS = "permissions"

        fun <S> over(store: S): LegacyRoleObjectStore where S : ObjectStore, S : ObjectVersionProvenanceStore =
            LegacyRoleObjectStore(store, store)
    }

    override fun find(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
    ): ObjectInstance? = objects.find(tx, tenantId, typeId, objectId, forUpdate)?.let(::loaded)

    override fun versions(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
    ): List<ObjectInstance> = objects.versions(tx, tenantId, typeId, objectId).map(::loaded)

    override fun read(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
    ): List<ObjectVersionWithProvenance> =
        provenance.read(tx, tenantId, typeId, objectId, fromVersion, throughVersion)
            .map { it.copy(instance = loaded(it.instance)) }

    override fun insert(
        tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>, causes: StandCauses,
    ) = objects.insert(tx, tenantId, stored(instance), equalityForms, causes)

    override fun update(
        tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>, writtenProperties: Map<String, ObjectValue?>,
        causes: StandCauses,
    ): Boolean {
        val written = if (instance.typeId != ROLE) writtenProperties
            else writtenProperties.mapValues { (name, value) -> value?.let { column(name, it) } }
        return objects.update(tx, tenantId, stored(instance), expectedVersion, equalityForms, written, causes)
    }

    private fun loaded(instance: ObjectInstance) = roleValues(instance) { name, value ->
        if (name == PERMISSIONS && value is TypedValue.Text) list(value) ?: value else value
    }

    private fun stored(instance: ObjectInstance) = roleValues(instance, ::column)

    private fun roleValues(instance: ObjectInstance, value: (String, ObjectValue) -> ObjectValue): ObjectInstance =
        if (instance.typeId != ROLE) instance
        else instance.copy(properties = instance.properties.mapValues { (name, current) -> value(name, current) })

    private fun column(name: String, value: ObjectValue): ObjectValue =
        if (name == PERMISSIONS && value is ObjectValue.TextList) TypedValue.Text(CanonicalJson.write(value.values))
        else value

    private fun list(text: TypedValue.Text): ObjectValue.TextList? {
        val parsed = try {
            JsonReader.read(text.value)
        } catch (_: IllegalArgumentException) {
            return null
        }
        val items = parsed as? List<*> ?: return null
        val texts = items.filterIsInstance<String>()
        return if (texts.size == items.size) ObjectValue.TextList(texts) else null
    }
}
