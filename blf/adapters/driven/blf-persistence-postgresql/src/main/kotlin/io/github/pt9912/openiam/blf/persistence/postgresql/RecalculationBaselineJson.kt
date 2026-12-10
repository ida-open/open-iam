package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.isWellFormedUtf16
import java.math.BigDecimal
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate

/** Ausgangswerte in der vorhandenen Textspalte. Skalare behalten ihre gespeicherte JSON-Form. */
internal object RecalculationBaselineJson {
    fun write(value: ObjectValue?): String? = value?.let { CanonicalJson.write(fields(it)) }

    fun read(text: String?): ObjectValue? = text?.let {
        when (val value = JsonReader.read(it)) {
            is Boolean -> TypedValue.Bool(value)
            is Long -> TypedValue.Integer(value)
            is String -> TypedValue.Text(objectText(value))
            is Map<*, *> -> tagged(value)
            else -> invalid()
        }
    }

    private fun fields(value: ObjectValue): Any = when (value) {
        is TypedValue.Bool -> value.value
        is TypedValue.Integer -> value.value
        is TypedValue.Text -> value.value.also {
            require(it.isWellFormedUtf16()) { "Ausgangswert enthält ein einzelnes UTF-16-Surrogat" }
        }
        is PseudonymizedValue -> mapOf(PSEUDONYM_FORM to value.form)
        is ObjectValue.Decimal -> portable("decimal", value.value.toString())
        is ObjectValue.Date -> portable("date", value.value.toString())
        is ObjectValue.DateTime -> portable("dateTime", value.value.toString())
        is ObjectValue.TextList -> {
            require(value.values.all(String::isWellFormedUtf16)) { "Textliste enthält ungültiges UTF-16" }
            portable("textList", value.values)
        }
        is ObjectValue.IntegerList -> portable("integerList", value.values)
        is ObjectValue.DecimalList -> portable("decimalList", value.values.map(BigDecimal::toString))
        UndeterminedValue -> throw IllegalArgumentException("Der Ausgangswert muss bestimmt sein")
    }

    private fun portable(type: String, value: Any) = mapOf(PORTABLE_V1 to type, "value" to value)

    private fun tagged(fields: Map<*, *>): ObjectValue {
        if (fields.size == 1 && PSEUDONYM_FORM in fields) return PseudonymizedValue(text(fields[PSEUDONYM_FORM]))
        if (fields.size != 2 || "value" !in fields) invalid()
        val value = fields["value"]
        return when (fields[PORTABLE_V1]) {
            "decimal" -> ObjectValue.Decimal(decimal(value))
            "date" -> ObjectValue.Date(readTemporal { LocalDate.parse(text(value)) })
            "dateTime" -> ObjectValue.DateTime(readTemporal { Instant.parse(text(value)) })
            "textList" -> ObjectValue.TextList(list(value).map(::objectText))
            "integerList" -> ObjectValue.IntegerList(list(value).map { it as? Long ?: invalid() })
            "decimalList" -> ObjectValue.DecimalList(list(value).map(::decimal))
            else -> invalid()
        }
    }

    private fun decimal(value: Any?): BigDecimal = text(value).toBigDecimalOrNull() ?: invalid()

    private inline fun <T> readTemporal(parse: () -> T): T = try {
        parse()
    } catch (_: DateTimeException) {
        invalid()
    }

    private fun text(value: Any?): String = value as? String ?: invalid()

    private fun objectText(value: Any?): String = text(value).takeIf(String::isWellFormedUtf16) ?: invalid()

    private fun list(value: Any?): List<*> = value as? List<*> ?: invalid()

    private fun invalid(): Nothing = error("Ungültige Form des Ausgangswerts der Neuberechnung")

    private const val PSEUDONYM_FORM = "pseudonymForm"
    private const val PORTABLE_V1 = "portableBaselineV1"
}
