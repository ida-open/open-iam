package io.github.pt9912.openiam.blf.persistence.postgresql

internal data class SchemaTable(
    val columns: Map<String, SchemaColumn>,
    val primaryKey: List<String>,
    val indices: List<SchemaIndex> = emptyList(),
    val constraints: List<SchemaConstraint> = emptyList(),
)

internal data class SchemaColumn(
    val type: SchemaColumnType,
    val required: Boolean = false,
    val maxLength: Int? = null,
    val decimal: SchemaDecimal? = null,
)

internal enum class SchemaColumnType { TEXT, BIGINTEGER, DECIMAL, BOOLEAN, DATE, DATETIME, UUID, JSON }

internal data class SchemaDecimal(val precision: Int, val scale: Int)

internal data class SchemaIndex(val name: String, val columns: List<String>, val unique: Boolean)

internal sealed interface SchemaConstraint {
    val name: String

    data class Check(override val name: String, val expression: String) : SchemaConstraint

    data class ForeignKey(
        override val name: String,
        val columns: List<String>,
        val table: String,
        val targetColumns: List<String>,
    ) : SchemaConstraint
}
