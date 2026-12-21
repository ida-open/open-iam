package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

/** Datums- und Zeitoperationen in UTC (SPEC-460 Nr. 8 und 9). */
object DateExpressions {
    val operations = mapOf("dateAdd" to 3..3, "dateDiff" to 3..3)
    private val dateUnits = setOf("DAYS", "WEEKS", "MONTHS", "YEARS")
    private val timeUnits = dateUnits + setOf("HOURS", "MINUTES", "SECONDS")
    private val dateForm = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")

    fun dateLiteral(text: String, path: String): ObjectValue.Date {
        if (!dateForm.matches(text) || text.startsWith("0000")) throw PackageFormatException(path, "kein Datum")
        return try {
            ObjectValue.Date(LocalDate.parse(text))
        } catch (_: DateTimeException) {
            throw PackageFormatException(path, "ungültiges Datum")
        }
    }

    fun resultType(call: Expr.Call, args: List<DataType>, fail: (String, String) -> Nothing): DataType {
        val first = args.first()
        if (first !in setOf(DataType.DATE, DataType.DATETIME)) fail(".args[0]", "Datum oder Zeitpunkt erwartet")
        val second = if (call.op == "dateAdd") DataType.INTEGER else first
        if (args[1] != second) fail(".args[1]", "erwartet $second")
        val literal = call.args[2] as? Expr.Literal
        val unit = (literal?.value as? TypedValue.Text)?.value
        val units = if (first == DataType.DATE) dateUnits else timeUnits
        if (literal?.type?.name != "TEXT" || unit !in units) fail(".args[2]", "ungültige literale Einheit")
        return if (call.op == "dateAdd") first else DataType.INTEGER
    }

    fun compare(left: ObjectValue, right: ObjectValue): Int? = when (left) {
        is ObjectValue.Date -> left.value.compareTo((right as ObjectValue.Date).value)
        is ObjectValue.DateTime -> left.value.compareTo((right as ObjectValue.DateTime).value)
        else -> null
    }

    fun evaluate(op: String, args: List<ObjectValue>): ObjectValue = try {
        val unit = ChronoUnit.valueOf((args[2] as TypedValue.Text).value)
        val left = args[0]
        if (op == "dateAdd") add(left, (args[1] as TypedValue.Integer).value, unit)
        else TypedValue.Integer(difference(left, args[1], unit))
    } catch (_: DateTimeException) {
        throw invalid()
    } catch (_: ArithmeticException) {
        throw invalid()
    }

    private fun add(value: ObjectValue, amount: Long, unit: ChronoUnit): ObjectValue = when (value) {
        is ObjectValue.Date -> ObjectValue.Date(value.value.plus(amount, unit).also { checkYear(it.year) })
        is ObjectValue.DateTime -> {
            val changed = value.value.atOffset(ZoneOffset.UTC).toLocalDateTime().plus(amount, unit)
            checkYear(changed.year)
            ObjectValue.DateTime(changed.toInstant(ZoneOffset.UTC))
        }
        else -> throw invalid()
    }

    private fun difference(left: ObjectValue, right: ObjectValue, unit: ChronoUnit): Long = when (left) {
        is ObjectValue.Date -> unit.between(left.value, (right as ObjectValue.Date).value)
        is ObjectValue.DateTime -> unit.between(
            left.value.atOffset(ZoneOffset.UTC).toLocalDateTime(),
            (right as ObjectValue.DateTime).value.atOffset(ZoneOffset.UTC).toLocalDateTime(),
        )
        else -> throw invalid()
    }

    private fun checkYear(year: Int) {
        if (year !in 1..9999) throw invalid()
    }

    private fun invalid() = BlfException(ErrorCode.EVALUATION_ERROR, "Datum außerhalb des darstellbaren Bereichs")
}
