package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.model.Sha256

/** Namen der Ableitung nach SPEC-256, gemeinsam für DDL und Datenzugriff. */
internal object RegisteredTableNames {
    fun objects(typeId: String): String = identifier("obj_$typeId")

    fun history(typeId: String): String = identifier("${objects(typeId)}_history")

    fun relations(relationId: String): String = identifier("rel_$relationId")

    fun column(attributeId: String): String = identifier("a_${attributeId.lowercase()}")

    fun forms(typeId: String, attributeId: String): String = "pfm_${digest("$typeId.$attributeId")}"

    /** Formtabelle der Werte desselben Attributs; sie führt dieselben Hexziffern wie [forms] (SPEC-256 Nr. 9 e)). */
    fun valueForms(typeId: String, attributeId: String): String = "pfv_${digest("$typeId.$attributeId")}"

    fun index(table: String, column: String, unique: Boolean): String {
        val prefix = if (unique) "ux" else "ix"
        return "${prefix}_${digest("$table.$column")}"
    }

    private fun digest(value: String): String = Sha256.hex(value).take(16)
}
