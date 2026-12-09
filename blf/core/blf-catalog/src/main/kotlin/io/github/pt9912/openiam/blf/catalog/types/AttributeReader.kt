package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.Attribute
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.Range
import io.github.pt9912.openiam.blf.api.RangeDefinition
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.Unique
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Liest ein Konstruktorfeld als Attribut (SPEC-253 Nr. 2 und Nr. 3, SPEC-254 Nr. 1, SPEC-253 Nr. 8 c)): Jeder Fehler
 * steht mit dem Pfad `typeId.attributeId` in [findings], ohne Wert.
 */
internal class AttributeReader(private val findings: Findings, private val typeId: String, private val origin: Origin) {
    /** Das Attribut des Feldes [member] oder `null`, wenn die Deklaration einen Fehler hat. */
    fun read(member: Member, required: Boolean): PropertyDefinition? {
        val attributeId = member.find<Attribute>()?.id ?: member.name
        if (!TypeRules.ATTRIBUTE_ID.matches(attributeId)) {
            findings.add("$typeId.$attributeId", "attributeId nicht [a-z][A-Za-z0-9_]* mit höchstens 40 Zeichen")
            return null
        }
        val path = "$typeId.$attributeId"
        val mapped = TypeMapping.of(member.type)
        if (mapped == null) {
            findings.add(path, "Typ des Feldes ist kein Datentyp nach SPEC-254")
            return null
        }
        val before = findings.count
        checkOrigin(path, attributeId, required)
        val enumValues = enumValues(path, mapped)
        val range = range(path, mapped, member)
        val size = size(path, mapped, member)
        val decimal = decimal(path, mapped, member)
        val pseudonymization = checkSupplements(path, mapped, member, required)
        if (findings.count != before) return null
        return PropertyDefinition(
            attributeId, mapped.dataType, mapped.elementType, required, range, size, decimal, enumValues,
            member.find<Unique>() != null, member.find<Indexed>() != null, member.find<Calculated>() != null,
            pseudonymization,
        )
    }

    private fun checkOrigin(path: String, attributeId: String, required: Boolean) {
        if (origin != Origin.EXTENSION) return
        if (!attributeId.startsWith(TypeRules.EXTENSION_PREFIX)) {
            findings.add(path, "attributeId einer Erweiterung beginnt nicht mit x_")
        }
        if (required) findings.add(path, "Erweiterungsattribut ist Pflicht")
    }

    private fun enumValues(path: String, mapped: MappedType): List<String>? {
        val constants = mapped.enumClass?.enumConstants ?: return null
        if (constants.isEmpty() || constants.any { !TypeRules.CONSTANT_NAME.matches((it as Enum<*>).name) }) {
            findings.add(path, "Konstanten des ENUM fehlen oder haben keine Form nach SPEC-253 Nr. 2")
        }
        return constants.map { (it as Enum<*>).name }
    }

    private fun range(path: String, mapped: MappedType, member: Member): RangeDefinition? {
        val annotation = member.find<Range>() ?: return null
        if (mapped.dataType != DataType.INTEGER && mapped.dataType != DataType.DECIMAL) {
            findings.add(path, "@Range an einem Datentyp außer INTEGER und DECIMAL")
            return null
        }
        val bounds = listOf(annotation.min, annotation.max)
        val whole = mapped.dataType == DataType.INTEGER
        if (bounds.any { !TypeRules.DECIMAL_TEXT.matches(it) || (whole && it.contains('.')) }) {
            findings.add(path, "Grenze von @Range ist kein Dezimaltext des Datentyps")
        } else if (BigDecimal(annotation.min) > BigDecimal(annotation.max)) {
            findings.add(path, "@Range mit min über max")
        }
        return RangeDefinition(annotation.min, annotation.max)
    }

    private fun size(path: String, mapped: MappedType, member: Member): SizeDefinition? {
        val annotation = member.find<Size>() ?: return null
        if (mapped.dataType != DataType.TEXT && mapped.dataType != DataType.LIST) {
            findings.add(path, "@Size an einem Datentyp außer TEXT und LIST")
            return null
        }
        if (mapped.dataType == DataType.TEXT && annotation.max < 1) findings.add(path, "@Size(max) unter 1 an TEXT")
        if (annotation.min > annotation.max) findings.add(path, "@Size mit min über max")
        val min = annotation.min.takeIf { it > 0 }
        val max = annotation.max.takeIf { it != Int.MAX_VALUE }
        return if (min == null && max == null) null else SizeDefinition(min, max)
    }

    private fun decimal(path: String, mapped: MappedType, member: Member): DecimalDefinition? {
        val annotation = member.find<Decimal>()
        val isDecimal = mapped.dataType == DataType.DECIMAL || mapped.elementType == DataType.DECIMAL
        if (annotation == null) {
            if (isDecimal) findings.add(path, "@Decimal fehlt an DECIMAL oder LIST<DECIMAL>")
            return null
        }
        if (!isDecimal) {
            findings.add(path, "@Decimal an einem Datentyp außer DECIMAL und LIST<DECIMAL>")
        } else if (annotation.precision < 1 || annotation.scale < 0 || annotation.scale > annotation.precision) {
            findings.add(path, "@Decimal mit precision unter 1 oder scale außerhalb von 0 bis precision")
        }
        return DecimalDefinition(annotation.precision, annotation.scale)
    }

    /** Prüft die Ergänzungen nach SPEC-254 Nr. 1 und liefert die Pseudonymisierung. */
    private fun checkSupplements(
        path: String,
        mapped: MappedType,
        member: Member,
        required: Boolean,
    ): Pseudonymization {
        val list = mapped.dataType == DataType.LIST
        if (list && (member.find<Unique>() != null || member.find<Indexed>() != null)) {
            findings.add(path, "@Unique oder @Indexed an einer LIST")
        }
        val pseudonymized = member.find<Pseudonymized>()
        if (pseudonymized != null && mapped.dataType != DataType.TEXT) {
            findings.add(path, "@Pseudonymized an einem Datentyp außer TEXT")
        }
        if (member.find<Calculated>() != null && (required || pseudonymized != null)) {
            findings.add(path, "@Calculated an einem Pflichtattribut oder pseudonymisierten Attribut")
        }
        return when (pseudonymized?.value) {
            null -> Pseudonymization.NONE
            PseudonymizationMode.DETERMINISTIC -> Pseudonymization.DETERMINISTIC
            PseudonymizationMode.TOKENIZED -> Pseudonymization.TOKENIZED
        }
    }

    companion object {
        /** Ein gültiger Wert je Datentyp, mit dem der Konstruktor baut. */
        fun dummy(member: Member, mapped: MappedType): Any? = when (mapped.dataType) {
            DataType.TEXT -> "x"
            DataType.INTEGER -> when (member.rawType) {
                Int::class.javaObjectType, Int::class.javaPrimitiveType -> 0
                Short::class.javaObjectType, Short::class.javaPrimitiveType -> 0.toShort()
                else -> 0L
            }
            DataType.DECIMAL -> BigDecimal.ZERO
            DataType.BOOLEAN -> false
            DataType.DATE -> LocalDate.EPOCH
            DataType.DATETIME -> Instant.EPOCH
            DataType.UUID -> UUID(0L, 0L)
            DataType.ENUM -> mapped.enumClass!!.enumConstants.firstOrNull()
            DataType.LIST -> emptyList<Any>()
        }
    }
}
