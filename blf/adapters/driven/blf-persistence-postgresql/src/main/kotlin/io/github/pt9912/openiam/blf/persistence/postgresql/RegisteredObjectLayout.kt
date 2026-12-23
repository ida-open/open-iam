package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.UUID

/** Formen eines Attributs: [table] führt den geltenden Stand, [valueTable] jeden Wert unter seiner [valueForm]. */
internal class WrittenForms(
    val table: String, val valueTable: String, val valueForm: String?, val forms: List<EqualityForm>,
)

/** Zuordnung zwischen unveränderlichen Snapshot-Deklarationen und den Spalten einer Objekttabelle. */
internal class RegisteredObjectLayout(snapshot: SchemaSnapshot) {
    val typeId: String = snapshot.typeId
    val table: String = RegisteredTableNames.objects(typeId)
    val history: String = RegisteredTableNames.history(typeId)
    val properties: List<RegisteredObjectProperty> = snapshot.propertyDefinitions.map { RegisteredObjectProperty(it, typeId) }
    val byAttribute: Map<String, RegisteredObjectProperty> = properties.associateBy { it.attributeId }
    val formTables: List<String> = properties.flatMap { listOfNotNull(it.forms, it.valueForms) }
    val uniqueAttributes: Map<String, String> = uniqueAttributes()
    val textExclusions: Map<String, String> = properties.filter { it.unique && it.equalityIndex }.associate {
        RegisteredTableNames.index(table, it.column, true) to it.attributeId
    }
    private val calculated = properties.any { it.calculated }
    val valueColumns: List<String> = properties.map { it.column } +
        if (calculated) listOf("undetermined_attributes") else emptyList()

    fun live(row: RecordRows, tenantId: TenantId): ObjectInstance = storedObject(row, tenantId) {
        val undetermined = if (calculated) {
            row.text(row.index("undetermined_attributes"))?.let { JsonReader.read(it) as List<*> }.orEmpty().toSet()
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

    /**
     * Je genanntem Attribut die Formen mit ihren Tabellen. Nennt [equalityForms] Formen, trägt [instance] die Form des
     * Werts, unter der sie stehen (SPEC-441 Nr. 4 a)).
     */
    fun writtenForms(instance: ObjectInstance, equalityForms: Map<String, List<EqualityForm>>): List<WrittenForms> =
        equalityForms.map { (attribute, forms) ->
            val property = byAttribute[attribute]
            val table = requireNotNull(property?.forms) { "Attribut trägt keine Gleichheitsformen" }
            val valueForm = (instance.properties[attribute] as? PseudonymizedValue)?.form
            require(forms.isEmpty() || valueForm != null) { "Gleichheitsformen ohne Form im Objektzustand" }
            WrittenForms(table, checkNotNull(property.valueForms), valueForm, forms)
        }

    fun historical(row: RecordRows, tenantId: TenantId): ObjectInstance = storedObject(row, tenantId) {
        val state = JsonReader.read(checkNotNull(row.text(row.index("state")))) as Map<*, *>
        state.entries.associate { (key, value) ->
            val attribute = key as String
            attribute to byAttribute.getValue(attribute).fromHistory(checkNotNull(value))
        }
    }

    fun parameters(instance: ObjectInstance): List<Any?> = buildList {
        require(instance.properties.keys.all { it in byAttribute }) { "Objekt enthält ein nicht registriertes Attribut" }
        properties.forEach { add(recordParameter(recordValue(instance, it))) }
        if (calculated) {
            val undetermined = instance.properties.filterValues { it == UndeterminedValue }.keys.sorted()
            val marker = undetermined.takeIf { it.isNotEmpty() }?.let { RecordValue.Json(recordJson(it)) }
            add(recordParameter(marker))
        }
    }

    private fun recordValue(instance: ObjectInstance, property: RegisteredObjectProperty): RecordValue? {
        val value = instance.properties[property.attributeId] ?: return null
        if (value == UndeterminedValue && property.calculated) return null
        property.requireWriteForm(value)
        return requireNotNull(property.physical(value)) { "Objektwert hat keine Speicherform im registrierten Typ" }
    }

    private inline fun storedObject(
        row: RecordRows,
        tenantId: TenantId,
        values: () -> Map<String, ObjectValue>,
    ): ObjectInstance = try {
        val id = checkNotNull(row.value(row.index("id"), UUID::class.java))
        val schemaVersion = checkNotNull(row.text(row.index("schema_version")))
        ObjectInstance(tenantId, id, typeId, schemaVersion, row.integer(row.index("version")) ?: 0L, values())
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
