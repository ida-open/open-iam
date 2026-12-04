package io.github.pt9912.openiam.blf.catalog.snapshot

/** Einordnung einer Änderung und des ganzen Vergleichs (SPEC-255 Nr. 3). */
enum class Classification { COMPATIBLE, INCOMPATIBLE }

/** Art einer Änderung (SPEC-255 Nr. 3). */
enum class ChangeKind {
    TYPE_ADDED, TYPE_REMOVED, ATTRIBUTE_ADDED, ATTRIBUTE_REMOVED, ATTRIBUTE_CHANGED,
    RELATION_ADDED, RELATION_REMOVED, RELATION_CHANGED,
}

/**
 * Eine Änderung; [attributeId] steht bei `ATTRIBUTE_*`, [relationId] bei `RELATION_*`, [property] bei `…_CHANGED` mit
 * dem Namen des geänderten Merkmals im Snapshot (`SchemaSnapshot`, `PropertyDefinition`, `RelationDefinition`).
 */
data class SnapshotChange(
    val typeId: String,
    val attributeId: String?,
    val relationId: String?,
    val kind: ChangeKind,
    val property: String?,
    val classification: Classification,
)

/** Ergebnis des Vergleichs; [classification] ist `INCOMPATIBLE`, wenn eine Änderung es ist. */
data class SnapshotComparison(val classification: Classification, val changes: List<SnapshotChange>)
