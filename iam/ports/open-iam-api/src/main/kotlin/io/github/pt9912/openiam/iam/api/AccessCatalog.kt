package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

/** Art eines Eintrags des Bestellkatalogs, geschlossene Menge (SPEC-413 Nr. 1). */
enum class CatalogEntryKind { ROLE, OFFER }

/** Filter des Katalogs auf ein Erweiterungsattribut `x_`; alle Filter eines Aufrufs gelten (SPEC-413 Nr. 6). */
data class CatalogFilter(val attributeId: String, val value: TypedValue)

/** Stufe einer Genehmigung im Katalog: nur Art und Zahl, nie Principals (SPEC-413 Nr. 1 und Nr. 8). */
data class CatalogStage(val kind: ApprovalStageKind, val approvals: Int)

/**
 * Eintrag des Bestellkatalogs (SPEC-413 Nr. 1). [held] und [open] stehen bei Rollen, nicht bei Angeboten; ein Feld, das
 * der Aufrufer nicht lesen darf, fehlt (SPEC-413 Nr. 8).
 */
data class CatalogEntry(
    val id: UUID,
    val kind: CatalogEntryKind,
    val name: String?,
    val description: String?,
    val extensions: Map<String, TypedValue>,
    val maxDays: Int?,
    val stages: List<CatalogStage>?,
    val held: Boolean?,
    val open: Boolean?,
)

/** Zielobjekt eines Angebots im Katalog (SPEC-413 Nr. 1): [display] ist die Anzeigeangabe des Angebots. */
data class CatalogTarget(val targetId: UUID, val display: String?, val held: Boolean, val open: Boolean)
