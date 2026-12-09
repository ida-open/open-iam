package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.UUID

/** Zuordnung zwischen unveränderlichen Snapshot-Deklarationen und den Spalten einer Objekttabelle. */
internal class RegisteredObjectLayout(snapshot: SchemaSnapshot) {
    val typeId: String = snapshot.typeId
    val table: String = RegisteredTableNames.objects(typeId)
    val history: String = RegisteredTableNames.history(typeId)
    val properties: List<RegisteredObjectProperty> = snapshot.propertyDefinitions.map { RegisteredObjectProperty(it, typeId) }
    val byAttribute: Map<String, RegisteredObjectProperty> = properties.associateBy { it.attributeId }
    val formTables: List<String> = properties.mapNotNull { it.forms }
    val uniqueAttributes: Map<String, String> = uniqueAttributes()
    val textExclusions: Map<String, String> = properties.filter { it.unique && it.equalityIndex }.associate {
        RegisteredTableNames.index(table, it.column, true) to it.attributeId
    }
    private val calculated = properties.any { it.calculated }
    val valueColumns: List<String> = properties.map { it.column } +
        if (calculated) listOf("undetermined_attributes") else emptyList()

    fun live(row: ResultSet, tenantId: TenantId): ObjectInstance = storedObject(row, tenantId) {
        val undetermined = if (calculated) {
            row.getString("undetermined_attributes")?.let { JsonReader.read(it) as List<*> }.orEmpty().toSet()
        } else emptySet<Any>()
        check(undetermined.all { it is String && byAttribute[it]?.calculated == true })
        buildMap {
            for (property in properties) {
                val value = property.live(row)
                if (property.attributeId in undetermined) {
                    check(value == null)
                    put(property.attributeId, UndeterminedValue)
                } else if (value != null) {
                    put(property.attributeId, value)
                }
            }
        }
    }

    fun historical(row: ResultSet, tenantId: TenantId): ObjectInstance = storedObject(row, tenantId) {
        val state = JsonReader.read(row.getString("state")) as Map<*, *>
        state.entries.associate { (key, value) ->
            val attribute = key as String
            attribute to byAttribute.getValue(attribute).fromHistory(checkNotNull(value))
        }
    }

    fun bindValues(statement: PreparedStatement, start: Int, instance: ObjectInstance): Int {
        require(instance.properties.keys.all { it in byAttribute }) { "Objekt enthält ein nicht registriertes Attribut" }
        var index = start
        for (property in properties) {
            statement.bindRecord(index++, recordValue(instance, property))
        }
        if (calculated) {
            val undetermined = instance.properties.filterValues { it == UndeterminedValue }.keys.sorted()
            val marker = undetermined.takeIf { it.isNotEmpty() }?.let { RecordValue.Json(recordJson(it)) }
            statement.bindRecord(index++, marker)
        }
        return index
    }

    private fun recordValue(instance: ObjectInstance, property: RegisteredObjectProperty): RecordValue? {
        val value = instance.properties[property.attributeId] ?: return null
        if (value == UndeterminedValue && property.calculated) return null
        return requireNotNull(property.physical(value)) { "Objektwert hat keine Speicherform im registrierten Typ" }
    }

    private inline fun storedObject(
        row: ResultSet,
        tenantId: TenantId,
        values: () -> Map<String, ObjectValue>,
    ): ObjectInstance = try {
        ObjectInstance(tenantId, row.getObject("id", UUID::class.java), typeId, row.getString("schema_version"),
            row.getLong("version"), values())
    } catch (_: RuntimeException) {
        error("gespeicherter Objektstand passt nicht zum registrierten Typ")
    }

    private fun uniqueAttributes(): Map<String, String> = buildMap {
        for (property in properties.filter { it.unique }) {
            put(RegisteredTableNames.index(table, property.column, true), property.attributeId)
            property.forms?.let { put(RegisteredTableNames.index(it, "form", true), property.attributeId) }
        }
    }
}
