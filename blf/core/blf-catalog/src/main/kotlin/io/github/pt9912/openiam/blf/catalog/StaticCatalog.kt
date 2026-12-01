package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.SchemaSnapshot

/**
 * `CatalogView` aus den Snapshots, die die Komposition übergibt; je `typeId` höchstens einer.
 *
 * Grenze: ohne Typregistratur aus Typmodulen (SPEC-253), Regelpakete und Modelle.
 */
class StaticCatalog(snapshots: Collection<SchemaSnapshot>) : CatalogView {
    private val byType = snapshots.associateBy { it.typeId }

    init {
        require(byType.size == snapshots.size) { "ein Typ ist mehrfach registriert" }
    }

    override fun snapshot(typeId: String): SchemaSnapshot? = byType[typeId]
}
