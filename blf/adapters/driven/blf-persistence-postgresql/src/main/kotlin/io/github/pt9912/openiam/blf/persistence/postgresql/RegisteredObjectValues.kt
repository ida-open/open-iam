package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.acceptsNumericConstraints
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.isWellFormedUtf16
import java.math.BigDecimal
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
    val tokenized: Boolean = definition.pseudonymization == Pseudonymization.TOKENIZED
    val equalityIndex: Boolean = definition.usesJsonText && (definition.indexed || unique)
    val forms: String? = if (definition.pseudonymization == Pseudonymization.DETERMINISTIC) {
        RegisteredTableNames.forms(typeId, attributeId)
    } else null

    /** Formtabelle der Werte; sie besteht genau dort, wo [forms] besteht. */
    val valueForms: String? = forms?.let { RegisteredTableNames.valueForms(typeId, attributeId) }

    /** Wertart, numerische Speicherform und Pseudonymisierungsmodus folgen der Deklaration. */
    fun requireWriteForm(value: ObjectValue) {
        require(definition.acceptsNumericConstraints(value)) { "Objektwert überschreitet die registrierte Wertform" }
        if (value is PseudonymizedValue) {
            require(when (definition.pseudonymization) {
                Pseudonymization.DETERMINISTIC -> value.form.startsWith("D1.")
                Pseudonymization.TOKENIZED -> value.form.startsWith("T1.")
                Pseudonymization.NONE -> false
            }) { "Objektwert hat keine Speicherform im registrierten Typ" }
        }
        if (value is TypedValue.Text && definition.dataType == DataType.ENUM) {
            require(value.value in definition.enumValues.orEmpty()) { "Objektwert ist kein registrierter Enum-Wert" }
        }
    }

    fun physical(value: ObjectValue): RecordValue? = when (value) {
        is TypedValue.Text -> physicalText(value)
        is TypedValue.Integer -> value.takeIf { definition.dataType == DataType.INTEGER }
        is TypedValue.Bool -> value.takeIf { definition.dataType == DataType.BOOLEAN }
        is PseudonymizedValue -> TypedValue.Text(value.form).takeIf { definition.pseudonymization != Pseudonymization.NONE }
        is ObjectValue.Decimal -> RecordValue.Decimal(value.value).takeIf { definition.dataType == DataType.DECIMAL }
        is ObjectValue.Date -> RecordValue.Date(value.value).takeIf { definition.dataType == DataType.DATE }
        is ObjectValue.DateTime -> RecordValue.DateTime(value.value).takeIf { definition.dataType == DataType.DATETIME }
        is ObjectValue.TextList -> listValue(value.values.map(::jsonText), DataType.TEXT)
        is ObjectValue.IntegerList -> listValue(value.values, DataType.INTEGER)
        is ObjectValue.DecimalList -> listValue(value.values.map(::decimalListText), DataType.DECIMAL)
        UndeterminedValue -> null
    }

    private fun physicalText(value: TypedValue.Text): RecordValue? = when (definition.dataType) {
        DataType.TEXT -> if (definition.usesJsonText) RecordValue.Json(recordJson(jsonText(value.value))) else null
        DataType.ENUM -> value.takeIf { definition.pseudonymization == Pseudonymization.NONE }
        DataType.UUID -> UUID.fromString(value.value).takeIf { it.toString() == value.value }?.let { RecordValue.Uuid(it) }
        else -> null
    }

    fun searchable(value: ObjectValue): RecordValue? = try {
        physical(value)
    } catch (_: IllegalArgumentException) {
        null
    }

    fun live(rows: RecordRows): ObjectValue? {
        val index = rows.index(column)
        return when (definition.dataType) {
            DataType.TEXT -> rows.text(index)?.let { stored ->
                if (definition.usesJsonText) TypedValue.Text(logicalText(JsonReader.read(stored))) else text(stored)
            }
            DataType.ENUM -> rows.text(index)?.let(::text)
            DataType.INTEGER -> rows.scalar(index, Long::class.javaObjectType) { TypedValue.Integer(it) }
            DataType.BOOLEAN -> rows.scalar(index, Boolean::class.javaObjectType) { TypedValue.Bool(it) }
            DataType.DECIMAL -> rows.decimal(index)?.let { ObjectValue.Decimal(it) }
            DataType.DATE -> rows.scalar(index, LocalDate::class.java) { ObjectValue.Date(it) }
            DataType.DATETIME -> rows.scalar(index, OffsetDateTime::class.java) { ObjectValue.DateTime(it.toInstant()) }
            DataType.UUID -> rows.scalar(index, UUID::class.java) { TypedValue.Text(it.toString()) }
            DataType.LIST -> rows.text(index)?.let { list(JsonReader.read(it) as List<*>) }
        }
    }

    private inline fun <T : Any> RecordRows.scalar(
        index: Int, type: Class<T>, convert: (T) -> ObjectValue,
    ): ObjectValue? = value(index, type)?.let(convert)

    fun fromHistory(value: Any): ObjectValue {
        if (value == undetermined) {
            check(calculated) { "historischer Wert hat keinen Zustand" }
            return UndeterminedValue
        }
        return knownHistoryValue(value)
    }

    private fun knownHistoryValue(value: Any): ObjectValue = when (definition.dataType) {
        DataType.TEXT -> if (definition.usesJsonText) TypedValue.Text(logicalText(value)) else text(value as String)
        DataType.ENUM, DataType.UUID -> text(value as String)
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
        DataType.TEXT -> ObjectValue.TextList(values.map(::logicalText))
        DataType.INTEGER -> ObjectValue.IntegerList(values.map { it as Long })
        DataType.DECIMAL -> ObjectValue.DecimalList(values.map(::logicalDecimalListElement))
        else -> error("unbekannter registrierter Listentyp")
    }

    private fun listValue(values: List<*>, element: DataType): RecordValue.Json? =
        if (definition.dataType == DataType.LIST && definition.elementType == element) RecordValue.Json(recordJson(values))
        else null
}

internal fun objectHistoryValue(value: ObjectValue): Any = when (value) {
    is TypedValue.Text -> jsonText(value.value)
    is TypedValue.Integer -> value.value
    is TypedValue.Bool -> value.value
    is PseudonymizedValue -> value.form
    is ObjectValue.Decimal -> value.value
    is ObjectValue.Date -> value.value.toString()
    is ObjectValue.DateTime -> value.value.truncatedTo(ChronoUnit.MICROS).toString()
    is ObjectValue.TextList -> value.values.map(::jsonText)
    is ObjectValue.IntegerList -> value.values
    is ObjectValue.DecimalList -> value.values.map(::decimalListText)
    UndeterminedValue -> undetermined
}

private fun decimalListText(value: BigDecimal): String = value.stripTrailingZeros().toString()

private fun logicalDecimalListElement(value: Any?): BigDecimal {
    require(value is String) { "Dezimalliste enthält einen Wert außerhalb der String-Kodierung" }
    val number = BigDecimal(value)
    require(decimalListText(number) == value) { "Dezimalliste enthält eine nichtkanonische Zahl" }
    return number
}

/**
 * Zulässige Werte von `pageByValue` (SPEC-441 Nr. 4 a) (3)): bei `COLUMN` Formen allein und nur bei einem Attribut mit
 * `TOKENIZED` ([tokenized]); ein unbestimmter Wert nirgends.
 */
internal fun requireSearchForms(tokenized: Boolean, match: ValueMatch, values: List<ObjectValue>) {
    require(UndeterminedValue !in values) { "Suchwert ist unbestimmt" }
    require(match == ValueMatch.FORM_TABLE || values.all { (it is PseudonymizedValue) == tokenized }) {
        "Suchwert hat nicht die Speicherform des Attributs"
    }
}

private val undetermined = mapOf("undetermined" to true)

/** JSONB trägt U+0000 über ein Objekt aus den Textstücken zwischen Nullzeichen. */
private fun jsonText(value: String): Any {
    require(value.isWellFormedUtf16()) { "Objekttext enthält ein einzelnes UTF-16-Surrogat" }
    return if ('\u0000' in value) mapOf(TEXT_PARTS to value.split('\u0000')) else value
}

private fun logicalText(value: Any?): String {
    if (value is String) return value
    val encoded = value as Map<*, *>
    val parts = encoded[TEXT_PARTS] as List<*>
    check(encoded.size == 1 && parts.size >= 2)
    return parts.joinToString("\u0000") { it as String }
}

internal val PropertyDefinition.usesJsonText: Boolean
    get() = dataType == DataType.TEXT && pseudonymization == Pseudonymization.NONE

private const val TEXT_PARTS = "textParts"
