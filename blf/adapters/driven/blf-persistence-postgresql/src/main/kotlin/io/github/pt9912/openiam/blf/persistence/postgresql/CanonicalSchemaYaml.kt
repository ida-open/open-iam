package io.github.pt9912.openiam.blf.persistence.postgresql

/** Die kanonische Schreibweise der PostgreSQL-Schemadatei nach SPEC-470 Nr. 7. */
internal object CanonicalSchemaYaml {
    fun write(tables: Map<String, SchemaTable>): ByteArray = buildString {
        appendLine("name: \"open-iam\"")
        val format = if (tables.values.any { table -> table.indices.any(SchemaIndex::equality) }) "1.1" else "1.0"
        appendLine("schema_format: \"$format\"")
        appendLine("tables:")
        for ((name, table) in tables.toSortedMap()) {
            appendLine("  $name:")
            appendLine("    columns:")
            for ((column, definition) in table.columns.toSortedMap()) {
                appendLine("      $column: ${definition.yaml()}")
            }
            if (table.constraints.isNotEmpty()) {
                appendLine("    constraints:")
                for (constraint in table.constraints.sortedBy(SchemaConstraint::name)) {
                    appendLine("      - ${constraint.yaml()}")
                }
            }
            if (table.indices.isNotEmpty()) {
                appendLine("    indices:")
                for (index in table.indices.sortedBy(SchemaIndex::name)) {
                    appendLine("      - ${index.yaml()}")
                }
            }
            appendLine("    primary_key: ${table.primaryKey.yaml()}")
        }
        appendLine("version: \"1.0.0\"")
    }.toByteArray(Charsets.UTF_8)

    private fun SchemaColumn.yaml(): String = flow(
        "max_length" to maxLength?.toString(),
        "precision" to decimal?.precision?.toString(),
        "required" to "true".takeIf { required },
        "scale" to decimal?.scale?.toString(),
        "timezone" to "true".takeIf { type == SchemaColumnType.DATETIME },
        "type" to type.name.lowercase(),
    )

    private fun SchemaIndex.yaml(): String = flow(
        "columns" to columns.yaml(),
        "name" to name,
        "type" to "equality".takeIf { equality },
        "unique" to "true".takeIf { unique },
    )

    private fun SchemaConstraint.yaml(): String = when (this) {
        is SchemaConstraint.EnumValues -> {
            val names = values.joinToString(", ") { "'$it'" }
            checkExpression(name, "$column IN ($names)")
        }
        is SchemaConstraint.IsTrue -> checkExpression(name, "$column = TRUE")
        is SchemaConstraint.BigintRange -> checkExpression(name, "$column BETWEEN $minimum AND $maximum")
        is SchemaConstraint.ForeignKey -> flow(
            "columns" to columns.yaml(),
            "name" to name,
            "references" to flow("columns" to targetColumns.yaml(), "on_delete" to "restrict", "table" to table),
            "type" to "foreign_key",
        )
    }

    private fun checkExpression(name: String, expression: String): String =
        flow("expression" to "\"$expression\"", "name" to name, "type" to "check")

    private fun flow(vararg fields: Pair<String, String?>): String = fields
        .mapNotNull { (key, value) -> value?.let { "$key: $it" } }
        .joinToString(", ", "{ ", " }")

    private fun List<String>.yaml(): String = joinToString(", ", "[", "]")
}
