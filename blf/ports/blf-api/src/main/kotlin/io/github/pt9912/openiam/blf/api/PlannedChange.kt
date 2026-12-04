package io.github.pt9912.openiam.blf.api

/**
 * Vorgesehene Änderung, die `RightsChangeGuard` und `CalculatedValuePreview` vor dem Commit bekommen: die geänderten
 * Objekte und die hinzukommenden und entfallenden Beziehungen eines Befehls. Ein Objekt ohne `before` ist neu. Die
 * Form ist eine Lesart von SPEC-388 Nr. 1, die Zeilen nennen `change` ohne Aufbau.
 */
data class PlannedChange(
    val objects: List<ObjectChange> = emptyList(),
    val addedRelations: List<RelationInstance> = emptyList(),
    val removedRelations: List<RelationInstance> = emptyList(),
)
