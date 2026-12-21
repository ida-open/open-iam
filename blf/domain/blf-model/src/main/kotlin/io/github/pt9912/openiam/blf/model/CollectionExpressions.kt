package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.Arrays

/** Typisierte Sammlung eines Ausdrucks (SPEC-460 Nr. 3 c), 4, 6). */
class ExpressionCollection(val elementType: DataType, elements: List<ObjectValue>) : ExpressionValue {
    val elements: List<ObjectValue> = java.util.List.copyOf(elements)

    init {
        require(elementType != DataType.LIST && this.elements.all(::isElement))
    }

    private fun isElement(value: ObjectValue): Boolean = when (elementType) {
        DataType.TEXT, DataType.UUID, DataType.ENUM -> value is TypedValue.Text
        DataType.INTEGER -> value is TypedValue.Integer
        DataType.DECIMAL -> value is ObjectValue.Decimal
        DataType.BOOLEAN -> value is TypedValue.Bool
        DataType.DATE -> value is ObjectValue.Date
        DataType.DATETIME -> value is ObjectValue.DateTime
        DataType.LIST -> false
    }

    override fun equals(other: Any?): Boolean = other is ExpressionCollection &&
        elementType == other.elementType && elements == other.elements

    override fun hashCode(): Int = 31 * elementType.hashCode() + elements.hashCode()
}

/** Interne Wertform eines Ausdrucks; die portablen Objektwerte tragen persistierbare Ergebnisse. */
sealed interface ExpressionValue {
    data class Portable(val value: ObjectValue) : ExpressionValue
}

fun ObjectValue?.expressionValue(): ExpressionValue? = this?.let { ExpressionValue.Portable(it) }

fun ExpressionValue?.objectValue(): ObjectValue? = when (this) {
    null -> null
    is ExpressionValue.Portable -> value
    is ExpressionCollection -> when (elementType) {
        DataType.TEXT -> ObjectValue.TextList(elements.map { (it as TypedValue.Text).value })
        DataType.INTEGER -> ObjectValue.IntegerList(elements.map { (it as TypedValue.Integer).value })
        DataType.DECIMAL -> ObjectValue.DecimalList(elements.map { (it as ObjectValue.Decimal).value })
        else -> throw BlfException(ErrorCode.EVALUATION_ERROR, "Keine portable Form des Sammlungstyps")
    }
}

/** Gemeinsame fachliche Mengenfunktionen für Regelevaluation und Policy (SPEC-460 Nr. 6). */
object CollectionExpressions {
    val operations = mapOf("in" to 2..2, "containsItem" to 2..2, "size" to 1..1,
        "isEmpty" to 1..1, "distinct" to 1..1)

    val scalarTypes: Set<DataType> = DataType.entries.filter { it != DataType.LIST }.toSet()

    fun collection(value: ExpressionValue): ExpressionCollection? = when (value) {
        is ExpressionCollection -> value
        is ExpressionValue.Portable -> when (val item = value.value) {
            is ObjectValue.TextList -> ExpressionCollection(DataType.TEXT, item.values.map { TypedValue.Text(it) })
            is ObjectValue.IntegerList -> ExpressionCollection(
                DataType.INTEGER, item.values.map { TypedValue.Integer(it) },
            )
            is ObjectValue.DecimalList -> ExpressionCollection(
                DataType.DECIMAL, item.values.map { ObjectValue.Decimal(it) },
            )
            else -> null
        }
    }

    fun evaluate(op: String, args: List<ExpressionValue>, step: (Int) -> Unit): ExpressionValue {
        val list = checkNotNull(collection(args[if (op == "in") 1 else 0]))
        step(list.elements.size)
        return when (op) {
            "in", "containsItem" -> membership(list, args[if (op == "in") 0 else 1])
            "size" -> ExpressionValue.Portable(TypedValue.Integer(list.elements.size.toLong()))
            "isEmpty" -> ExpressionValue.Portable(TypedValue.Bool(list.elements.isEmpty()))
            "distinct" -> ExpressionCollection(list.elementType, list.elements.distinct())
            else -> error("Operation ohne Typprüfung: $op")
        }
    }

    private fun membership(list: ExpressionCollection, item: ExpressionValue): ExpressionValue {
        val wanted = checkNotNull(item.objectValue())
        if (!matchesElement(list.elementType, wanted)) throw BlfException(ErrorCode.EVALUATION_ERROR)
        return ExpressionValue.Portable(TypedValue.Bool(list.elements.any { NumericExpressions.equal(it, wanted) }))
    }

    private fun matchesElement(type: DataType, value: ObjectValue): Boolean = when (type) {
        DataType.INTEGER, DataType.DECIMAL -> value is TypedValue.Integer || value is ObjectValue.Decimal
        DataType.TEXT, DataType.UUID, DataType.ENUM -> value is TypedValue.Text
        DataType.BOOLEAN -> value is TypedValue.Bool
        DataType.DATE -> value is ObjectValue.Date
        DataType.DATETIME -> value is ObjectValue.DateTime
        DataType.LIST -> false
    }

    /** Gleiche Werte bleiben je Weg erhalten; nach Zahlenwert bzw. kanonischer UTF-8-Folge geordnet. */
    fun sorted(type: DataType, elements: List<ObjectValue>): ExpressionCollection {
        val ordered = if (NumericExpressions.isNumber(type)) {
            elements.sortedWith { a, b -> checkNotNull(NumericExpressions.compare(a, b)) }
        } else {
            val encoded = elements.map { it to textBytes(it) }
            encoded.sortedWith { a, b -> Arrays.compareUnsigned(a.second, b.second) }.map { it.first }
        }
        return ExpressionCollection(type, ordered)
    }

    private fun textBytes(value: ObjectValue): ByteArray =
        (TextExpressions.evaluate("toText", listOf(value)) {} as TypedValue.Text).value.toByteArray(Charsets.UTF_8)

    fun sizeBytes(list: ExpressionCollection): Long = list.elements.sumOf { value ->
        when (list.elementType) {
            DataType.TEXT, DataType.ENUM -> (value as TypedValue.Text).value.toByteArray(Charsets.UTF_8).size.toLong()
            DataType.BOOLEAN -> 1L
            DataType.UUID -> 16L
            else -> 8L
        }
    }
}
