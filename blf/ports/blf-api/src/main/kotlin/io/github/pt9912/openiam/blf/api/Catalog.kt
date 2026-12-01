package io.github.pt9912.openiam.blf.api

enum class AttributeType { TEXT, BOOLEAN, INTEGER }

data class AttributeDeclaration(val attributeId: String, val type: AttributeType, val required: Boolean)

/** Snapshot eines Typs, soweit der Weg ihn prüft (SPEC-255). */
data class SchemaSnapshot(val typeId: String, val attributes: Map<String, AttributeDeclaration>)

/** Sicht auf den Katalog (SPEC-440 Nr. 6, Umsetzung `blf-catalog`). */
fun interface CatalogView {
    fun snapshot(typeId: String): SchemaSnapshot?
}

/** Eine Objektänderung, wie die Object-Komponente sie schreibt. */
data class ObjectChange(val before: ObjectInstance?, val after: ObjectInstance)

/**
 * Mitschreiben eines Moduls in der Transaktion einer Objektänderung (SPEC-341 Nr. 1 c)); gerufen nach dem Schreiben
 * des Objekts und vor dem Audit. Er weist keine Änderung ab.
 */
fun interface MutationParticipant {
    fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>)
}
