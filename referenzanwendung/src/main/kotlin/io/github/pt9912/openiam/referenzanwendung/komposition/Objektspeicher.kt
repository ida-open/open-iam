package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPseudonymVault
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import java.util.UUID

/**
 * Speicher der Objekte, Beziehungen, Urheberstände und Ereignisse eines Replikats und der Tresor. Ohne [registry] gelten
 * die Speicher des Bestandsaufbaus. Kopplung: Autorisierung und Regelkatalog entstehen nach diesen Speichern, weil die
 * Autorisierung mit Identität die Beziehungen liest.
 */
internal class Objektspeicher(private val registry: TypeRegistry?) {
    private val persistence = ObjectPersistence.of(registry)
    val objects: ObjectStore = persistence.store
    val versionProvenance: ObjectVersionProvenanceStore = persistence.versionProvenance
    val relations: RelationStore = PostgresRelationStore(registry?.snapshots)
    val standCauses = PostgresStandCauseStore(objects)
    val outbox = PostgresOutboxStore()
    val vault: PseudonymVault = PostgresPseudonymVault()

    /** Typ eines gespeicherten Objekts. Der Bestandsaufbau kennt allein [LEGACY_TYPE]. */
    fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? =
        if (registry != null) objects.typeOf(tx, tenantId, objectId)
        else objects.find(tx, tenantId, LEGACY_TYPE, objectId, forUpdate = false)?.typeId

    private companion object {
        const val LEGACY_TYPE = "identity"
    }
}
