package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch

/**
 * Bildet die Formen einer neuen Objektversion in der Transaktion des Schreibers (SPEC-236 Nr. 1). Die Komposition
 * bindet die Umsetzung aus `blf-security`, die dieses Modul nicht kennt. Beide Wege nennen jedes gesetzte Attribut.
 */
interface PseudonymVersionForms {
    /** Der Objektport: Jeder Verweis der Version auf ein Token ist danach gezählt, auch der eines fortgeführten. */
    fun form(tx: Transaction, version: PseudonymVersion): Map<String, FormedPseudonym>

    /** Der Prozessbefehl: die vorgesehenen Formen, ohne etwas zu schreiben. */
    fun propose(tx: Transaction, version: PseudonymVersion): ProposedVersionForms
}

/** Vorgesehene Formen einer Version; sie gelten allein in der Transaktion, in der sie entstanden. */
interface ProposedVersionForms {
    val formed: Map<String, FormedPseudonym>

    /** Schreibt genau [formed] in den Tresor und zählt jeden Verweis der Version, auch den eines fortgeführten. */
    fun record(tx: Transaction)
}

/** Die gesetzten Klartexte und die unverändert fortgeführten `T1`-Formen einer Version, je `attributeId`. */
class PseudonymVersion(
    val tenantId: TenantId,
    val typeId: String,
    val set: Map<String, ClearPseudonymValue>,
    val carriedTokens: Map<String, PseudonymizedValue>,
)

/** Klartext eines gesetzten Werts und das Verfahren seines Attributs. */
class ClearPseudonymValue(val mode: Pseudonymization, val clear: TypedValue.Text)

/** Speicherform und, bei `DETERMINISTIC`, die Gleichheitsformen aus demselben Schlüsselbestand (SPEC-235 Nr. 7). */
class FormedPseudonym(val value: PseudonymizedValue, val equalityForms: List<EqualityForm>)

/** Die gebildeten Formen einer Version, die Gleichheitsformen aufsteigend nach `keyId` (SPEC-388 Nr. 1 b)). */
internal class FormedVersion(formed: Map<String, FormedPseudonym>) {
    val values: Map<String, PseudonymizedValue> = formed.mapValues { it.value.value }
    val equalityForms: Map<String, List<EqualityForm>> =
        formed.filterValues { it.equalityForms.isNotEmpty() }
            .mapValues { (_, form) -> form.equalityForms.sortedBy { it.keyId } }

    /** [proposed] mit den gebildeten Formen; die Attribute in [kept] behalten ihren Wert. */
    fun applyTo(proposed: ObjectInstance, kept: Set<String> = emptySet()): ObjectInstance =
        proposed.copy(properties = proposed.properties + (values - kept))
}

/**
 * Die im Befehl [named] gesetzten Werte und die übrigen Token von [proposed]; `null`, wenn er keinen pseudonymisierten
 * Wert setzt.
 */
internal fun pseudonymVersion(
    snapshot: SchemaSnapshot, proposed: ObjectInstance, named: Map<String, ObjectValue?>,
): PseudonymVersion? {
    val set = snapshot.propertyDefinitions.filter { it.pseudonymization != Pseudonymization.NONE }
        .mapNotNull { property ->
            (named[property.attributeId] as? TypedValue.Text)
                ?.let { property.attributeId to ClearPseudonymValue(property.pseudonymization, it) }
        }.toMap()
    if (set.isEmpty()) return null
    val unavailable = { throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) }
    val carried = (proposed.properties - set.keys).mapNotNull { (id, value) ->
        (value as? PseudonymizedValue)?.takeIf { objectToken(it.form, unavailable) != null }?.let { id to it }
    }.toMap()
    return PseudonymVersion(proposed.tenantId, proposed.typeId, set, carried)
}

/** Die gebildeten Formen genau der gesetzten Werte dieser Version. */
internal fun PseudonymVersion.formed(forms: Map<String, FormedPseudonym>): FormedVersion {
    check(forms.keys == set.keys) { "Formbildung nennt andere Attribute" }
    return FormedVersion(forms)
}

/**
 * Eindeutigkeit der im Befehl [named] gesetzten Werte von [after] (SPEC-253 Nr. 6): ein `DETERMINISTIC`-Wert über alle
 * [equalityForms], jeder andere über die Spalte. Das eigene Objekt und ein fehlender Wert zählen nicht. Grenze: Eine
 * gleichzeitige Transaktion hält allein der Index der Datenhaltung.
 */
internal fun ObjectStoreReads.requireUnique(
    tx: Transaction, snapshot: SchemaSnapshot, after: ObjectInstance, named: Set<String>,
    equalityForms: Map<String, List<EqualityForm>>,
) {
    for (property in snapshot.propertyDefinitions) {
        val id = property.attributeId
        val value = after.properties[id]
        if (!property.unique || id !in named || value == null) continue
        val forms = equalityForms[id]
        val found = if (forms == null) {
            pageByValue(tx, after.tenantId, after.typeId, id, ValueMatch.COLUMN, listOf(value), null, OWN_AND_OTHER)
        } else {
            val searched = forms.map { PseudonymizedValue(it.form) }
            pageByValue(tx, after.tenantId, after.typeId, id, ValueMatch.FORM_TABLE, searched, null, OWN_AND_OTHER)
        }
        if (found.any { it.id != after.id }) throw BlfException(ErrorCode.UNIQUENESS_VIOLATED, "properties.$id")
    }
}

/** Zwei Treffer genügen: Neben dem eigenen Objekt trägt höchstens ein weiteres den Wert. */
private const val OWN_AND_OTHER = 2
