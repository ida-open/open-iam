package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry

/**
 * `CatalogView` aus den Snapshots, die die Komposition übergibt; je `typeId` höchstens einer.
 *
 * Mit gebundener Typregistratur kommen die Löschdeklarationen aus demselben Typbestand.
 */
class StaticCatalog(
    snapshots: Collection<SchemaSnapshot>,
    registry: TypeRegistry? = null,
) : CatalogView {
    private val markings = registry?.markings

    private val byType = snapshots.associateBy { it.typeId }
    private val relationTypes = (registry?.snapshots ?: snapshots).flatMap { snapshot ->
        snapshot.relationDefinitions.map { declaration ->
            val marking = markings?.let {
                it.relation(snapshot.typeId, declaration.relationId) ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
            }
            RegisteredRelation(snapshot.typeId, declaration, removedWithTarget = marking?.removedWithTarget == true)
        }
    }
    private val byRelation = relationTypes.associateBy { it.definition.relationId }
    private val byTarget = relationTypes.groupBy { it.definition.targetTypeId }
        .mapValues { (_, incoming) -> java.util.List.copyOf(incoming) }

    init {
        require(byType.size == snapshots.size) { "ein Typ ist mehrfach registriert" }
        require(byRelation.size == relationTypes.size) { "eine Relationsart ist mehrfach registriert" }
        if (registry != null && snapshots.any { registry.snapshot(it.typeId) != it }) {
            throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        }
    }

    override fun snapshot(typeId: String): SchemaSnapshot? = byType[typeId]

    override fun relation(relationTypeId: String): RegisteredRelation? =
        byRelation[relationTypeId]?.takeIf { it.sourceTypeId in byType }

    override fun deletionDeclarations(typeId: String): DeletionDeclarations? {
        val known = markings ?: return null
        if (typeId !in byType) return null
        return DeletionDeclarations(known.isParticipantRequired(typeId), byTarget[typeId].orEmpty())
    }
}
