package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot

/** Bildet die physischen Tabellen der registrierten Typen nach SPEC-254 und SPEC-256. */
internal object SnapshotSchemaTables {
    fun derive(snapshots: Collection<SchemaSnapshot>): Map<String, SchemaTable> = buildMap {
        for (snapshot in snapshots) {
            val name = RegisteredTableNames.objects(snapshot.typeId)
            addTable(name, objectTable(name, snapshot.propertyDefinitions))
            addTable(RegisteredTableNames.history(snapshot.typeId), historyTable())
            for (relation in snapshot.relationDefinitions) {
                addTable(RegisteredTableNames.relations(relation.relationId), relationTable(name, relation))
            }
            for (property in snapshot.propertyDefinitions) {
                if (property.pseudonymization == Pseudonymization.DETERMINISTIC) {
                    val formName = RegisteredTableNames.forms(snapshot.typeId, property.attributeId)
                    addTable(formName, formTable(formName, name, property.unique))
                    val valueName = RegisteredTableNames.valueForms(snapshot.typeId, property.attributeId)
                    addTable(valueName, valueFormTable(valueName, name))
                }
            }
        }
    }

    private fun MutableMap<String, SchemaTable>.addTable(name: String, table: SchemaTable) {
        require(putIfAbsent(name, table) == null) { "Schema enthält mehrere Tabellen mit dem Namen $name" }
    }

    private fun objectTable(name: String, properties: List<PropertyDefinition>): SchemaTable {
        val columns = objectColumns.toMutableMap()
        val indices = mutableListOf<SchemaIndex>()
        val checks = mutableListOf<SchemaConstraint.Check>()
        if (properties.any(PropertyDefinition::calculated)) {
            columns["undetermined_attributes"] = SchemaColumn(SchemaColumnType.JSON)
        }
        for (property in properties) {
            val column = RegisteredTableNames.column(property.attributeId)
            require(columns.putIfAbsent(column, property.columnDefinition()) == null) {
                "Schema enthält mehrere Spalten mit dem Namen $name.$column"
            }
            if (property.unique || property.indexed || property.pseudonymization != Pseudonymization.NONE) {
                indices += index(name, column, property.unique, property.usesJsonText)
            }
            if (property.dataType == DataType.ENUM) checks += enumCheck(column, checkNotNull(property.enumValues))
        }
        return SchemaTable(columns, objectKey, indices, checks)
    }

    private fun historyTable(): SchemaTable = SchemaTable(
        objectColumns + mapOf(
            "state" to SchemaColumn(SchemaColumnType.JSON, required = true),
            "provenance" to SchemaColumn(SchemaColumnType.JSON),
        ),
        objectKey + "version",
    )

    private fun relationTable(source: String, relation: RelationDefinition): SchemaTable {
        val name = RegisteredTableNames.relations(relation.relationId)
        return SchemaTable(
            columns = mapOf(
                TENANT to tenantColumn,
                "relation_id" to uuidColumn,
                "source_id" to uuidColumn,
                "target_id" to uuidColumn,
                "version" to versionColumn,
            ),
            primaryKey = listOf(TENANT, "relation_id"),
            indices = listOf(index(name, "source_id", relation.max == 1), index(name, "target_id", false)),
            constraints = listOf(
                foreignKey("fk_${name}_source", "source_id", source),
                foreignKey("fk_${name}_target", "target_id", RegisteredTableNames.objects(relation.targetTypeId)),
            ),
        )
    }

    private fun formTable(name: String, target: String, unique: Boolean): SchemaTable = SchemaTable(
        columns = mapOf(
            TENANT to tenantColumn,
            "id" to uuidColumn,
            "key_id" to formKeyColumn,
            "form" to formColumn,
        ),
        primaryKey = objectKey + "key_id",
        indices = listOf(index(name, "form", unique)),
        constraints = listOf(foreignKey("fk_${name}_id", "id", target)),
    )

    /** Formen je Wert unter der Form des Objektzustands; der Index trägt `removeForms` (SPEC-256 Nr. 9 e)). */
    private fun valueFormTable(name: String, target: String): SchemaTable = SchemaTable(
        columns = mapOf(
            TENANT to tenantColumn,
            "id" to uuidColumn,
            "value_form" to formColumn,
            "key_id" to formKeyColumn,
            "form" to formColumn,
        ),
        primaryKey = objectKey + listOf("value_form", "key_id"),
        indices = listOf(index(name, "key_id", unique = false)),
        constraints = listOf(foreignKey("fk_${name}_id", "id", target)),
    )

    private fun foreignKey(name: String, column: String, table: String): SchemaConstraint.ForeignKey =
        SchemaConstraint.ForeignKey(name, listOf(TENANT, column), table, objectKey)

    private fun enumCheck(column: String, values: List<String>): SchemaConstraint.Check {
        require(values.isNotEmpty() && values.all(enumValueName::matches) && values.toSet().size == values.size) {
            "$column enthält keine eindeutige Liste zulässiger ENUM-Namen"
        }
        return SchemaConstraint.EnumValues("ck_$column", column, values.sorted())
    }

    private val enumValueName = Regex("[A-Za-z][A-Za-z0-9_]*")

    private fun index(table: String, column: String, unique: Boolean, equality: Boolean = false): SchemaIndex =
        SchemaIndex(RegisteredTableNames.index(table, column, unique), listOf(TENANT, column), unique, equality)

    private fun PropertyDefinition.columnDefinition(): SchemaColumn = when (dataType) {
        DataType.TEXT -> SchemaColumn(if (usesJsonText) SchemaColumnType.JSON else SchemaColumnType.TEXT, required)
        DataType.ENUM -> SchemaColumn(SchemaColumnType.TEXT, required)
        DataType.INTEGER -> SchemaColumn(SchemaColumnType.BIGINTEGER, required)
        DataType.DECIMAL -> checkNotNull(decimal).let {
            SchemaColumn(SchemaColumnType.DECIMAL, required, decimal = SchemaDecimal(it.precision, it.scale))
        }
        DataType.BOOLEAN -> SchemaColumn(SchemaColumnType.BOOLEAN, required)
        DataType.DATE -> SchemaColumn(SchemaColumnType.DATE, required)
        DataType.DATETIME -> SchemaColumn(SchemaColumnType.DATETIME, required)
        DataType.UUID -> SchemaColumn(SchemaColumnType.UUID, required)
        DataType.LIST -> SchemaColumn(SchemaColumnType.JSON, required)
    }

    private const val TENANT = "tenant_id"
    private val tenantColumn = SchemaColumn(SchemaColumnType.TEXT, required = true, maxLength = 64)
    private val uuidColumn = SchemaColumn(SchemaColumnType.UUID, required = true)
    private val versionColumn = SchemaColumn(SchemaColumnType.BIGINTEGER, required = true)
    private val formKeyColumn = SchemaColumn(SchemaColumnType.TEXT, required = true, maxLength = 64)
    private val formColumn = SchemaColumn(SchemaColumnType.TEXT, required = true, maxLength = 128)
    private val objectKey = listOf(TENANT, "id")
    private val objectColumns = mapOf(
        TENANT to tenantColumn,
        "id" to uuidColumn,
        "schema_version" to SchemaColumn(SchemaColumnType.TEXT, required = true),
        "version" to versionColumn,
    )
}
