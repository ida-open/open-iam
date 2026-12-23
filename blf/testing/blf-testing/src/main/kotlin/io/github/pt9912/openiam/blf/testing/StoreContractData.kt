package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ObjectStoreWrites
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.security.MessageDigest
import java.util.Base64
import java.util.UUID

/** Herkunft der aus dem Prüfaufbau geschriebenen Fachwerte. */
val fixtureOperationCauses = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

/** Fachobjekt des Prüfaufbaus mit einer angegebenen Anlageursache. */
fun ObjectStoreWrites.insertFixture(
    tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
    equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    causeSet: CauseSet = fixtureOperationCauses,
) = insert(tx, tenantId, instance, equalityForms,
    (instance.properties.keys + "\$id").associateWith { causeSet })

internal const val STORE_OBJECT_TYPE = "contract_object"

/** Attribut von [STORE_OBJECT_TYPE] mit `@Unique` auf der Spalte (SPEC-256 Nr. 4). */
internal const val CODE_ATTRIBUTE = "code"

/** Attribut von [STORE_OBJECT_TYPE] mit `DETERMINISTIC` und `@Unique` über die Formtabelle (SPEC-256 Nr. 9). */
internal const val FORM_ATTRIBUTE = "email"

/** Zweites Attribut von [STORE_OBJECT_TYPE] mit `DETERMINISTIC`, ohne `@Unique`, Gleichheitsformen in der Formtabelle. */
internal const val SECOND_FORM_ATTRIBUTE = "phone"

/** Attribut von [STORE_OBJECT_TYPE] mit `TOKENIZED`: Die Spalte trägt die Form (SPEC-256 Nr. 4). */
internal const val TOKEN_ATTRIBUTE = "token"

/** Ein Typ, den kein Objekt des Falls trägt; `versions` mit ihm liefert die leere Liste. */
internal const val OTHER_OBJECT_TYPE = "contract_other_object"

/** Relationsart von [STORE_OBJECT_TYPE] nach [STORE_OBJECT_TYPE] ohne `max`. */
internal const val RELATION_MANY = "contract_relation"

/** Relationsart von [STORE_OBJECT_TYPE] nach [STORE_OBJECT_TYPE] mit `max` 1 je Quelle. */
internal const val RELATION_SINGLE = "contract_relation_single"

internal const val KEY_ONE = "contract-key-1"
internal const val KEY_TWO = "contract-key-2"
internal const val KEY_THREE = "contract-key-3"

/** Eine Kennung, deren höchstes Bit gesetzt ist: nach der vorzeichenlosen Bytefolge hinter jeder `contractId`. */
internal fun highId(number: Long): UUID = UUID(Long.MIN_VALUE, number)

/** Eine Kennung, deren erstes Byte [first] ist, nach der vorzeichenlosen Bytefolge geordnet nach [first] und [low]. */
internal fun byteId(first: Int, low: Long): UUID = UUID(first.toLong() shl 56, low)

internal fun contractObjectWith(
    id: UUID,
    version: Long,
    name: String,
    code: String? = null,
    tenantId: TenantId = ContractTenants.A,
) = ObjectInstance(
    tenantId, id, STORE_OBJECT_TYPE, OBJECT_SCHEMA, version,
    buildMap {
        put("name", TypedValue.Text(name))
        code?.let { put(CODE_ATTRIBUTE, TypedValue.Text(it)) }
    },
)

/** Die Gleichheitsform des Klartexts [text] unter [keyId] in der Speicherform `D1` (SPEC-237 Nr. 3). */
internal fun contractForm(keyId: String, text: String): EqualityForm {
    val digest = MessageDigest.getInstance("SHA-256").digest(text.encodeToByteArray())
    return EqualityForm(keyId, "D1.$keyId." + Base64.getUrlEncoder().withoutPadding().encodeToString(digest))
}

/**
 * Der Datensatz mit der Form des Werts je Attribut aus [forms]: Die erste genannte ist die des aktiven Schlüssels
 * (SPEC-235 Nr. 7). Ein Attribut mit leerer Liste trägt keinen Wert.
 */
internal fun ObjectInstance.carrying(forms: Map<String, List<EqualityForm>>): ObjectInstance = copy(
    properties = properties - forms.keys +
        forms.filterValues { it.isNotEmpty() }.mapValues { (_, given) -> PseudonymizedValue(given.first().form) },
)

internal fun formsOf(vararg forms: EqualityForm): Map<String, List<EqualityForm>> =
    mapOf(FORM_ATTRIBUTE to forms.toList())

internal fun formsOf(attributeId: String, vararg forms: EqualityForm): Map<String, List<EqualityForm>> =
    mapOf(attributeId to forms.toList())

/**
 * Der Aufruf endet mit einer [StoreViolation] des Codes [code], die höchstens [typeId], [attributeId] und
 * [relationTypeId] nennt (SPEC-441 Nr. 4 c)): jede weitere Angabe ist ein Hinweis auf Werte oder fremde Kennungen.
 */
internal fun expectViolation(
    what: String,
    code: StoreViolationCode,
    typeId: String? = null,
    attributeId: String? = null,
    relationTypeId: String? = null,
    call: () -> Unit,
) {
    val failure = runCatching(call).exceptionOrNull()
    oracle(failure is StoreViolation) {
        "$what: " + (failure?.let { "Ausnahme ${it::class.java.simpleName}" } ?: "kein Fehler") +
            " statt StoreViolation $code"
    }
    val violation = failure as StoreViolation
    oracle(violation.code == code) { "$what: ${violation.code} statt $code" }
    oracle(
        violation.typeId in setOf(null, typeId) && violation.attributeId in setOf(null, attributeId) &&
            violation.relationTypeId in setOf(null, relationTypeId),
    ) { "$what: die Verletzung nennt mehr als Typ, Attribut und Art der Relation des Aufrufs" }
}

/** Der Prüfaufbau benennt die geschriebenen Werte und ausdrückliche Entfernungen. */
fun ObjectStoreWrites.updateFixture(
    tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
    equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    causeSet: CauseSet = fixtureOperationCauses,
    removedProperties: Set<String> = emptySet(),
): Boolean {
    val written = (instance.properties.keys + removedProperties).associateWith { instance.properties[it] }
    return update(tx, tenantId, instance, expectedVersion, equalityForms, written,
        written.keys.associateWith { causeSet })
}
