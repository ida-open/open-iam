package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.math.BigDecimal
import java.sql.ResultSet
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit
import java.util.UUID

/** Der Snapshot trennt logische Objektwerte von ihrer physischen PostgreSQL-Darstellung. */
internal class RegisteredObjectProperty(private val definition: PropertyDefinition, typeId: String) {
    val attributeId: String = definition.attributeId
    val column: String = RegisteredTableNames.column(attributeId)
    val calculated: Boolean = definition.calculated
    val unique: Boolean = definition.unique
    val forms: String? = if (definition.pseudonymization == Pseudonymization.DETERMINISTIC) {
        RegisteredTableNames.forms(typeId, attributeId)
    } else null

    fun physical(value: ObjectValue): RecordValue? = when (value) {
        is TypedValue.Text -> when (definition.dataType) {
            DataType.TEXT, DataType.ENUM -> value.takeIf { definition.pseudonymization == Pseudonymization.NONE }
            DataType.UUID -> UUID.fromString(value.value).takeIf { it.toString() == value.value }?.let { RecordValue.Uuid(it) }
            else -> null
        }
        is TypedValue.Integer -> value.takeIf { definition.dataType == DataType.INTEGER }
        is TypedValue.Bool -> value.takeIf { definition.dataType == DataType.BOOLEAN }
        is PseudonymizedValue -> TypedValue.Text(value.form).takeIf { definition.pseudonymization != Pseudonymization.NONE }
        is ObjectValue.Decimal -> RecordValue.Decimal(value.value).takeIf { definition.dataType == DataType.DECIMAL }
        is ObjectValue.Date -> RecordValue.Date(value.value).takeIf { definition.dataType == DataType.DATE }
        is ObjectValue.DateTime -> RecordValue.DateTime(value.value).takeIf { definition.dataType == DataType.DATETIME }
        is ObjectValue.TextList -> listValue(value.values, DataType.TEXT)
        is ObjectValue.IntegerList -> listValue(value.values, DataType.INTEGER)
        UndeterminedValue -> null
    }

    fun searchable(value: ObjectValue): RecordValue? {
        if (definition.dataType == DataType.LIST) return null
        return try {
            physical(value)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    fun live(rows: ResultSet): ObjectValue? = when (definition.dataType) {
        DataType.TEXT, DataType.ENUM -> rows.getString(column)?.let(::text)
        DataType.INTEGER -> rows.getObject(column, Long::class.javaObjectType)?.let { TypedValue.Integer(it) }
        DataType.BOOLEAN -> rows.getObject(column, Boolean::class.javaObjectType)?.let { TypedValue.Bool(it) }
        DataType.DECIMAL -> rows.getBigDecimal(column)?.let { ObjectValue.Decimal(it) }
        DataType.DATE -> rows.getObject(column, LocalDate::class.java)?.let { ObjectValue.Date(it) }
        DataType.DATETIME -> rows.getObject(column, OffsetDateTime::class.java)?.toInstant()?.let { ObjectValue.DateTime(it) }
        DataType.UUID -> rows.getObject(column, UUID::class.java)?.toString()?.let { TypedValue.Text(it) }
        DataType.LIST -> rows.getString(column)?.let { list(JsonReader.read(it) as List<*>) }
    }

    fun fromHistory(value: Any): ObjectValue {
        if (value == undetermined) {
            check(calculated) { "historischer Wert hat keinen Zustand" }
            return UndeterminedValue
        }
        return knownHistoryValue(value)
    }

    private fun knownHistoryValue(value: Any): ObjectValue = when (definition.dataType) {
        DataType.TEXT, DataType.ENUM, DataType.UUID -> text(value as String)
        DataType.INTEGER -> TypedValue.Integer(value as Long)
        DataType.BOOLEAN -> TypedValue.Bool(value as Boolean)
        DataType.DECIMAL -> ObjectValue.Decimal(if (value is Long) BigDecimal.valueOf(value) else value as BigDecimal)
        DataType.DATE -> ObjectValue.Date(LocalDate.parse(value as String))
        DataType.DATETIME -> ObjectValue.DateTime(Instant.parse(value as String))
        DataType.LIST -> list(value as List<*>)
    }

    private fun text(value: String): TypedValue = if (definition.pseudonymization == Pseudonymization.NONE) {
        TypedValue.Text(value)
    } else {
        PseudonymizedValue(value)
    }

    private fun list(values: List<*>): ObjectValue = when (definition.elementType) {
        DataType.TEXT -> ObjectValue.TextList(values.map { it as String })
        DataType.INTEGER -> ObjectValue.IntegerList(values.map { it as Long })
        else -> error("unbekannter registrierter Listentyp")
    }

    private fun listValue(values: List<*>, element: DataType): RecordValue.Json? =
        if (definition.dataType == DataType.LIST && definition.elementType == element) RecordValue.Json(recordJson(values))
        else null
}

internal fun objectHistoryValue(value: ObjectValue): Any = when (value) {
    is TypedValue.Text -> value.value
    is TypedValue.Integer -> value.value
    is TypedValue.Bool -> value.value
    is PseudonymizedValue -> value.form
    is ObjectValue.Decimal -> value.value
    is ObjectValue.Date -> value.value.toString()
    is ObjectValue.DateTime -> value.value.truncatedTo(ChronoUnit.MICROS).toString()
    is ObjectValue.TextList -> value.values
    is ObjectValue.IntegerList -> value.values
    UndeterminedValue -> undetermined
}

private val undetermined = mapOf("undetermined" to true)
