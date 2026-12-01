package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Wert eines Attributs; die Arten entsprechen den Attributtypen eines Snapshots. */
sealed interface TypedValue {
    data class Text(val value: String) : TypedValue

    data class Bool(val value: Boolean) : TypedValue

    data class Integer(val value: Long) : TypedValue
}

/** Stand eines Objekts in genau einer Version (SPEC-440 Nr. 2 a)). */
data class ObjectInstance(
    val typeId: String,
    val objectId: UUID,
    val version: Long,
    val properties: Map<String, TypedValue>,
)

/** Anlage eines Objekts (SPEC-440 Nr. 1, ohne `schemaVersion` und Relationen). */
data class ObjectCreation(
    val commandId: String,
    val typeId: String,
    val properties: Map<String, TypedValue>,
)

/** Änderung eines Objekts: ein nicht genanntes Attribut bleibt, `null` entfernt den Wert (SPEC-440 Nr. 2 c)). */
data class ObjectUpdate(
    val commandId: String,
    val typeId: String,
    val objectId: UUID,
    val expectedVersion: Long,
    val properties: Map<String, TypedValue?>,
)

data class ObjectWriteResult(val objectId: UUID, val version: Long)

/** Driving Port der Objektänderungen (SPEC-440 Nr. 1); Umsetzung in `blf-engine`. */
interface ObjectCommandPort {
    fun create(context: SecurityContext, command: ObjectCreation): ObjectWriteResult

    fun update(context: SecurityContext, command: ObjectUpdate): ObjectWriteResult
}

/** Driving Port des Lesens (SPEC-440 Nr. 1); Umsetzung in `blf-engine`. */
interface ObjectQueryPort {
    fun get(context: SecurityContext, typeId: String, objectId: UUID): ObjectInstance
}
