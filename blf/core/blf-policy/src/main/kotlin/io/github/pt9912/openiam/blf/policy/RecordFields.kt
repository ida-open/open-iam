package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TypedValue

/**
 * Felder in `fields` eines Datensatzes je Art mit ihrem Typ (SPEC-383 Nr. 2 und Nr. 2 a)): `offerId` `UUID`,
 * `relationTypeId` `TEXT`, `kind` und `state` `ENUM` mit den Konstanten des Datensatzes (`kind` nach SPEC-310 Nr. 1,
 * `state` bei `ACCESS_REQUEST` nach SPEC-310 Nr. 2, bei `CAMPAIGN` nach SPEC-312 Nr. 1). [snapshot] führt sie als
 * Attribute eines Typs, den allein die Typprüfung einer Bedingung über `resource.<field>` liest; sein `typeId` nennt
 * keinen Typ des Schemas.
 */
internal object RecordFields {
    private val offerId = PropertyDefinition("offerId", DataType.UUID)
    private val relationTypeId = PropertyDefinition("relationTypeId", DataType.TEXT)
    private val requestKind = PropertyDefinition("kind", DataType.ENUM, enumValues = listOf("ASSIGN", "REVOKE"))
    private val requestState = PropertyDefinition(
        "state", DataType.ENUM,
        enumValues = listOf("REQUESTED", "APPROVED", "REJECTED", "WITHDRAWN", "EXPIRED", "EXECUTED", "FAILED"),
    )
    private val campaignState = PropertyDefinition(
        "state", DataType.ENUM, enumValues = listOf("DRAFT", "PENDING", "RUNNING", "ESCALATED", "CLOSED"),
    )

    private val fields: Map<RecordKind, List<PropertyDefinition>> = mapOf(
        RecordKind.ASSIGNMENT to emptyList(),
        RecordKind.ACCESS_REQUEST to listOf(offerId, relationTypeId, requestKind, requestState),
        RecordKind.CAMPAIGN to listOf(campaignState),
    )

    private val snapshots: Map<RecordKind, SchemaSnapshot> = fields.mapValues { (kind, properties) ->
        SchemaSnapshot("record:${kind.name}", "", properties, emptyList())
    }

    private val uuidForm = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")

    /** Namen der Felder in `fields` je Art. */
    val names: Map<RecordKind, Set<String>> = fields.mapValues { (_, properties) ->
        properties.mapTo(linkedSetOf()) { it.attributeId }
    }

    fun snapshot(kind: RecordKind): SchemaSnapshot = snapshots.getValue(kind)

    /** Wahr, wenn [text] in der Textform des Felds [name] der Art [kind] steht (SPEC-460 Nr. 4). */
    fun accepts(kind: RecordKind, name: String, text: String): Boolean {
        val property = fields.getValue(kind).firstOrNull { it.attributeId == name } ?: return false
        return when (property.dataType) {
            DataType.UUID -> uuidForm.matches(text)
            DataType.ENUM -> text in property.enumValues.orEmpty()
            else -> true
        }
    }

    /**
     * Wert des Felds [name] in [values] eines Datensatzes der Art [kind], wie eine Bedingung ihn liest; ohne Eintrag
     * fehlt er. Ein Wert außerhalb der Textform seines Typs lässt die Auswertung mit `POLICY_UNAVAILABLE` scheitern
     * (SPEC-383 Nr. 2 b)).
     */
    fun read(kind: RecordKind, name: String, values: Map<String, String>?): TypedValue.Text? {
        val text = values?.get(name) ?: return null
        if (!accepts(kind, name, text)) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        return TypedValue.Text(text)
    }
}
