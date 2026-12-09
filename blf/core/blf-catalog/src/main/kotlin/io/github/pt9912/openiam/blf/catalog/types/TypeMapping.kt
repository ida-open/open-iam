package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.DataType
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.WildcardType
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** Datentyp eines Feldes nach SPEC-254; [enumClass] steht bei `ENUM`. */
internal class MappedType(val dataType: DataType, val elementType: DataType?, val enumClass: Class<*>?)

/** Abbildung der Kotlin- und Java-Typen auf die Datentypen des Snapshots (SPEC-254); jeder andere ist `null`. */
internal object TypeMapping {
    private val INTEGERS = setOf<Class<*>?>(
        Long::class.javaObjectType, Int::class.javaObjectType, Short::class.javaObjectType,
        Long::class.javaPrimitiveType, Int::class.javaPrimitiveType, Short::class.javaPrimitiveType,
    )
    private val BOOLEANS = setOf<Class<*>?>(Boolean::class.javaObjectType, Boolean::class.javaPrimitiveType)

    fun of(type: Type): MappedType? = when (type) {
        is Class<*> -> scalar(type)
        is ParameterizedType -> list(type)
        else -> null
    }

    private fun scalar(type: Class<*>): MappedType? {
        val dataType = when {
            type == String::class.java -> DataType.TEXT
            type in INTEGERS -> DataType.INTEGER
            type == BigDecimal::class.java -> DataType.DECIMAL
            type in BOOLEANS -> DataType.BOOLEAN
            type == LocalDate::class.java -> DataType.DATE
            type == Instant::class.java -> DataType.DATETIME
            type == UUID::class.java -> DataType.UUID
            type.isEnum -> DataType.ENUM
            else -> return null
        }
        return MappedType(dataType, null, type.takeIf { dataType == DataType.ENUM })
    }

    /** Portable Listen von Text und Zahlen. Kotlin verwendet bei `BigDecimal` auch `? extends`. */
    private fun list(type: ParameterizedType): MappedType? {
        if (type.rawType != java.util.List::class.java) return null
        val argument = type.actualTypeArguments.single().let { if (it is WildcardType) it.upperBounds.single() else it }
        val element = when (argument) {
            String::class.java -> DataType.TEXT
            Long::class.javaObjectType -> DataType.INTEGER
            BigDecimal::class.java -> DataType.DECIMAL
            else -> return null
        }
        return MappedType(DataType.LIST, element, null)
    }
}
