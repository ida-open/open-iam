package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.SchemaSnapshot

/**
 * `CatalogView` aus den Snapshots, die die Komposition übergibt; je `typeId` höchstens einer.
 *
 * Grenze: ohne Typregistratur aus Typmodulen (SPEC-253), Regelpakete und Modelle.
 */
class StaticCatalog(snapshots: Collection<SchemaSnapshot>) : CatalogView {
    private val byType = snapshots.associateBy { it.typeId }
    private val relationTypes = snapshots.flatMap { snapshot ->
        snapshot.relationDefinitions.map { RegisteredRelation(snapshot.typeId, it) }
    }
    private val byRelation = relationTypes.associateBy { it.definition.relationId }
    private val byTarget = relationTypes.groupBy { it.definition.targetTypeId }

    init {
        require(byType.size == snapshots.size) { "ein Typ ist mehrfach registriert" }
        require(byRelation.size == relationTypes.size) { "eine Relationsart ist mehrfach registriert" }
    }

    override fun snapshot(typeId: String): SchemaSnapshot? = byType[typeId]

    override fun relation(relationTypeId: String): RegisteredRelation? = byRelation[relationTypeId]

    override fun relationsTo(targetTypeId: String): List<RegisteredRelation> = byTarget[targetTypeId].orEmpty()
}
