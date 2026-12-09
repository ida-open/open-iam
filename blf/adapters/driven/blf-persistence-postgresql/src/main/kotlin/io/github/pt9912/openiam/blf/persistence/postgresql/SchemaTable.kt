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

internal data class SchemaIndex(
    val name: String,
    val columns: List<String>,
    val unique: Boolean,
    val equality: Boolean = false,
)

internal sealed interface SchemaConstraint {
    val name: String

    sealed interface Check : SchemaConstraint {
        val column: String
        val columnType: SchemaColumnType
    }

    data class EnumValues(
        override val name: String,
        override val column: String,
        val values: List<String>,
    ) : Check {
        override val columnType = SchemaColumnType.TEXT
    }

    data class IsTrue(override val name: String, override val column: String) : Check {
        override val columnType = SchemaColumnType.BOOLEAN
    }

    data class BigintRange(
        override val name: String,
        override val column: String,
        val minimum: Long,
        val maximum: Long,
    ) : Check {
        init {
            require(minimum <= maximum) { "$name: Untergrenze liegt über der Obergrenze" }
        }

        override val columnType = SchemaColumnType.BIGINTEGER
    }

    data class ForeignKey(
        override val name: String,
        val columns: List<String>,
        val table: String,
        val targetColumns: List<String>,
    ) : SchemaConstraint
}
