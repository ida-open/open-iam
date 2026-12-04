package io.github.pt9912.openiam.blf.catalog.snapshot

import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RangeDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.catalog.snapshot.Classification.COMPATIBLE
import io.github.pt9912.openiam.blf.catalog.snapshot.Classification.INCOMPATIBLE
import java.math.BigDecimal

/**
 * Vergleich zweier Snapshots desselben Typs (SPEC-255 Nr. 3): eine reine Funktion ohne Initialisierung und
 * Sicherheitskontext, die weder Datenbank noch Bestand liest und nichts ändert.
 *
 * Ein fehlendes `previous` ist ein neuer, ein fehlendes `next` ein entfernter Typ; beide fehlend und zwei verschiedene
 * `typeId` sind ein Programmfehler ([IllegalArgumentException]). Zwei Snapshots mit gleicher `version` sind
 * kompatibel mit leerer Liste; ein Snapshot ohne Versionskennung (leer) wird nach seinem Inhalt verglichen. Die
 * Änderungen stehen in fester Reihenfolge: Attribute aufsteigend nach `attributeId`, dann Relationen aufsteigend nach
 * `relationId`; je Attribut und Relation steht jedes geänderte Merkmal für sich.
 *
 * Alles, was die Klassifikation nicht als kompatibel nennt, ist inkompatibel (SPEC-255 Nr. 3 d)).
 */
object SnapshotComparator {
    fun compare(previous: SchemaSnapshot?, next: SchemaSnapshot?): SnapshotComparison {
        require(previous != null || next != null) { "beide Snapshots fehlen" }
        require(previous == null || next == null || previous.typeId == next.typeId) { "verschiedene typeId" }
        val changes = when {
            previous == null -> listOf(typeChange(next!!, ChangeKind.TYPE_ADDED, COMPATIBLE))
            next == null -> listOf(typeChange(previous, ChangeKind.TYPE_REMOVED, INCOMPATIBLE))
            previous.version.isNotEmpty() && previous.version == next.version -> emptyList()
            else -> attributeChanges(previous, next) + relationChanges(previous, next)
        }
        return SnapshotComparison(
            if (changes.any { it.classification == INCOMPATIBLE }) INCOMPATIBLE else COMPATIBLE,
            changes,
        )
    }

    private fun typeChange(snapshot: SchemaSnapshot, kind: ChangeKind, classification: Classification) =
        SnapshotChange(snapshot.typeId, null, null, kind, null, classification)

    private fun attributeChanges(previous: SchemaSnapshot, next: SchemaSnapshot): List<SnapshotChange> {
        val before = previous.propertyDefinitions.associateBy { it.attributeId }
        val after = next.propertyDefinitions.associateBy { it.attributeId }
        return (before.keys + after.keys).sorted().flatMap { id ->
            val old = before[id]
            val new = after[id]
            fun change(kind: ChangeKind, property: String?, classification: Classification) =
                SnapshotChange(previous.typeId, id, null, kind, property, classification)
            when {
                old == null -> listOf(
                    change(
                        ChangeKind.ATTRIBUTE_ADDED, null, if (new!!.required) INCOMPATIBLE else COMPATIBLE,
                    ),
                )
                new == null -> listOf(change(ChangeKind.ATTRIBUTE_REMOVED, null, INCOMPATIBLE))
                else -> PropertyChanges.of(old, new).map { (property, classification) ->
                    change(ChangeKind.ATTRIBUTE_CHANGED, property, classification)
                }
            }
        }
    }

    private fun relationChanges(previous: SchemaSnapshot, next: SchemaSnapshot): List<SnapshotChange> {
        val before = previous.relationDefinitions.associateBy { it.relationId }
        val after = next.relationDefinitions.associateBy { it.relationId }
        return (before.keys + after.keys).sorted().flatMap { id ->
            val old = before[id]
            val new = after[id]
            fun change(kind: ChangeKind, property: String?, classification: Classification) =
                SnapshotChange(previous.typeId, null, id, kind, property, classification)
            when {
                old == null -> listOf(
                    change(ChangeKind.RELATION_ADDED, null, if (new!!.min > 0) INCOMPATIBLE else COMPATIBLE),
                )
                new == null -> listOf(change(ChangeKind.RELATION_REMOVED, null, INCOMPATIBLE))
                else -> RelationChanges.of(old, new).map { (property, classification) ->
                    change(ChangeKind.RELATION_CHANGED, property, classification)
                }
            }
        }
    }
}

/** Geänderte Merkmale einer Relation mit ihrer Einordnung, in der Reihenfolge `targetTypeId`, `min`, `max`. */
private object RelationChanges {
    fun of(old: RelationDefinition, new: RelationDefinition): List<Pair<String, Classification>> = buildList {
        if (old.targetTypeId != new.targetTypeId) add("targetTypeId" to INCOMPATIBLE)
        if (old.min != new.min) add("min" to if (new.min <= old.min) COMPATIBLE else INCOMPATIBLE)
        if (old.max != new.max) add("max" to if (upper(new.max) >= upper(old.max)) COMPATIBLE else INCOMPATIBLE)
    }

    /** Ein fehlendes `max` ist größer als jede Zahl. */
    private fun upper(max: Int?): Long = max?.toLong() ?: Long.MAX_VALUE
}

/**
 * Geänderte Merkmale eines Attributs mit ihrer Einordnung nach SPEC-255 Nr. 3 a) und b), in der Reihenfolge der
 * Felder von `PropertyDefinition`.
 */
private object PropertyChanges {
    fun of(old: PropertyDefinition, new: PropertyDefinition): List<Pair<String, Classification>> = buildList {
        if (old.dataType != new.dataType) add("dataType" to INCOMPATIBLE)
        if (old.elementType != new.elementType) add("elementType" to INCOMPATIBLE)
        if (old.required != new.required) add("required" to if (new.required) INCOMPATIBLE else COMPATIBLE)
        if (old.range != new.range) add("range" to range(old.range, new.range))
        if (old.size != new.size) add("size" to size(old.size, new.size))
        if (old.decimal != new.decimal) add("decimal" to decimal(old.decimal, new.decimal))
        if (old.enumValues != new.enumValues) add("enumValues" to enumValues(old.enumValues, new.enumValues))
        if (old.unique != new.unique) add("unique" to if (new.unique) INCOMPATIBLE else COMPATIBLE)
        if (old.indexed != new.indexed) add("indexed" to COMPATIBLE)
        if (old.calculated != new.calculated) add("calculated" to INCOMPATIBLE)
        if (old.pseudonymization != new.pseudonymization) add("pseudonymization" to INCOMPATIBLE)
    }

    /** Weiter ist kompatibel, eng oder verschoben nicht; ein neuer Wertebereich schränkt ein, ein entfallener nicht. */
    private fun range(old: RangeDefinition?, new: RangeDefinition?): Classification = when {
        new == null -> COMPATIBLE
        old == null -> INCOMPATIBLE
        BigDecimal(new.min) <= BigDecimal(old.min) && BigDecimal(new.max) >= BigDecimal(old.max) -> COMPATIBLE
        else -> INCOMPATIBLE
    }

    /** Kompatibel sind eine kleinere oder entfallene Mindestlänge und eine größere oder entfallene Höchstlänge. */
    private fun size(old: SizeDefinition?, new: SizeDefinition?): Classification {
        val oldMin = old?.min ?: 0
        val newMin = new?.min ?: 0
        val oldMax = old?.max?.toLong() ?: Long.MAX_VALUE
        val newMax = new?.max?.toLong() ?: Long.MAX_VALUE
        return if (newMin <= oldMin && newMax >= oldMax) COMPATIBLE else INCOMPATIBLE
    }

    /** Kompatibel ist `scale` nicht kleiner mit nicht weniger Stellen vor dem Komma, `precision` − `scale`. */
    private fun decimal(old: DecimalDefinition?, new: DecimalDefinition?): Classification {
        if (old == null || new == null) return INCOMPATIBLE
        val wider = new.scale >= old.scale && new.precision - new.scale >= old.precision - old.scale
        return if (wider) COMPATIBLE else INCOMPATIBLE
    }

    /** Kompatibel sind zusätzliche Werte und eine andere Reihenfolge; ein entfernter oder umbenannter Wert nicht. */
    private fun enumValues(old: List<String>?, new: List<String>?): Classification =
        if (old != null && new != null && new.containsAll(old)) COMPATIBLE else INCOMPATIBLE
}
