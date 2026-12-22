package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Base64

/** Gültige portable Speicherformen vor dem Vergleich der tatsächlichen Schreibmenge (SPEC-441 Nr. 4 g)). */
fun requireStoredObjectValues(values: Collection<ObjectValue?>) {
    values.forEach { value ->
        when (value) {
            is TypedValue.Text -> require(value.value.isWellFormedUtf16())
            is PseudonymizedValue -> require(isStoredPseudonymForm(value.form))
            is ObjectValue.TextList -> require(value.values.all { it.isWellFormedUtf16() })
            is ObjectValue.Decimal -> value.value.stripTrailingZeros()
            is ObjectValue.DecimalList -> value.values.forEach { it.stripTrailingZeros() }
            is ObjectValue.Date -> require(value.value.year in 1..9999)
            is ObjectValue.DateTime -> require(value.value >= firstInstant && value.value < endInstant)
            else -> Unit
        }
    }
}

/** Eine D1- oder T1-Speicherform enthält genau 32 kanonisch kodierte Bytes (SPEC-235 und SPEC-237). */
fun isStoredPseudonymForm(form: String): Boolean {
    val encoded = pseudonymForm.matchEntire(form)?.groupValues?.get(1) ?: return false
    val bytes = Base64.getUrlDecoder().decode(encoded)
    return bytes.size == 32 && Base64.getUrlEncoder().withoutPadding().encodeToString(bytes) == encoded
}

private val pseudonymForm = Regex("(?:D1\\.[A-Za-z0-9_-]{1,64}\\.|T1\\.)([A-Za-z0-9_-]{43})")

private val firstInstant = Instant.parse("0001-01-01T00:00:00Z")
private val endInstant = Instant.parse("+10000-01-01T00:00:00Z")

/** Die benannte Eingabe und ihre Urheber gehören zu genau denselben Attributpositionen. */
fun requireStoredObjectWrite(instance: ObjectInstance, writtenProperties: Map<String, ObjectValue?>, causes: StandCauses) {
    require(writtenProperties.keys == causes.keys && "\$id" !in writtenProperties) { "Abweichende Urheberzuordnung" }
    requireStoredObjectValues(instance.properties.values)
    requireStoredObjectValues(writtenProperties.values)
    require(writtenProperties.all { (attribute, value) -> storedValue(instance.properties[attribute]) == storedValue(value) }) {
        "Benannte Eigenschaft widerspricht dem vollständigen Nachzustand"
    }
}

/** Formt den Nachzustand aus dem gesperrt gelesenen Vorzustand und den tatsächlich benannten Eigenschaften. */
fun storedObjectAfterWrite(
    stored: ObjectInstance, expected: ObjectInstance, writtenProperties: Map<String, ObjectValue?>,
): ObjectInstance {
    val next = stored.properties.toMutableMap()
    for ((attribute, value) in writtenProperties) {
        if (value == null) next.remove(attribute) else next[attribute] = checkNotNull(storedValue(value))
    }
    require(next.mapValues { storedValue(it.value) } == expected.properties.mapValues { storedValue(it.value) }) {
        "Vollständiger Nachzustand widerspricht der benannten Schreibmenge"
    }
    return expected.copy(properties = next)
}

/** Mikrosekunden sind die gespeicherte Zeitform; Dezimalwerte und Listen sind im ObjectValue normalisiert. */
private fun storedValue(value: ObjectValue?): ObjectValue? =
    if (value is ObjectValue.DateTime) ObjectValue.DateTime(value.value.truncatedTo(ChronoUnit.MICROS)) else value
