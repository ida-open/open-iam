package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.UUID

/**
 * Eintrag in `originalState` (SPEC-124): was der Befehl [commandId] an der Position [attributeId] auf der
 * Ereignisgrundlage ergab. [version] ist die Version des auslösenden Objekts nach dem Schritt. Fehlt [value], schrieb O
 * dort nichts. Kein Feld trägt einen Attributwert.
 */
data class OriginalStateEntry(
    val commandId: String,
    val attributeId: String,
    val version: Long,
    val value: OriginalValue?,
    val causes: CauseSet,
    val adoptedCauses: CauseSet? = null,
    val omitted: Boolean = false,
)

/** Herkunft des Werts eines Eintrags (SPEC-124, `OriginalValue`). */
sealed interface OriginalValue {
    /** Die Objektversion, die an derselben Position denselben Wert trägt. */
    data class Version(val version: Long) : OriginalValue

    /** Die Eingaben des Feldausdrucks. */
    data class Inputs(val inputs: List<OriginalInput>) : OriginalValue

    /** Eine Eingabe des Feldausdrucks ist offen. */
    data object Open : OriginalValue
}

/** Eingabe eines Feldausdrucks (SPEC-124, `OriginalInput`). */
sealed interface OriginalInput {
    /**
     * Lesungen des `attr`-Knotens unter [expressionPath]. Den Pfad bildet `attributeNodes`; ob er zur Definition passt,
     * prüft [OriginalStateValues] vor der erneuten Auswertung.
     */
    data class Expression(val expressionPath: String, val reads: List<OriginalRead>) : OriginalInput

    /** Ergebnis des Regelschritts [stepId]; ohne [matched] liegt keines vor. */
    data class Result(val stepId: String, val matched: Boolean?) : OriginalInput
}

/** Lesung eines Teilausdrucks (SPEC-124, `OriginalRead`). */
sealed interface OriginalRead {
    val attributeId: String

    /** Die Position [attributeId] eines Objekts in [version]. */
    data class Position(
        val typeId: String, val objectId: UUID, val version: Long, override val attributeId: String,
    ) : OriginalRead

    /** Der frühere Eintrag zu [commandId] und [attributeId]. */
    data class Entry(val commandId: String, override val attributeId: String) : OriginalRead
}

/**
 * Stelle einer Änderung (SPEC-386 Nr. 9 a)): ein Attribut ([objectId], [attributeId]), das Bestehen eines Objekts
 * (allein [objectId]), eine Relation ([objectId], [relationTypeId], [targetId]) oder eine Regel ([objectId],
 * [attributeId], [packageId]). Eine andere Verbindung der Felder ist ein Fehler.
 */
data class ContributionSite(
    val objectId: UUID,
    val attributeId: String? = null,
    val relationTypeId: String? = null,
    val targetId: UUID? = null,
    val packageId: String? = null,
) {
    init {
        val relation = relationTypeId != null && targetId != null && attributeId == null && packageId == null
        val position = relationTypeId == null && targetId == null && (packageId == null || attributeId != null)
        require(relation || position) { "Stelle ohne zulässige Form" }
    }
}

/** Eintrag in `ownWrites` (SPEC-124): der Stand [revision] des Rechtezählers der eigenen Schreibung an [site]. */
data class OwnWrite(val site: ContributionSite, val revision: Long)

/**
 * JSON-Form von `original_state` und `own_writes` (SPEC-454 Nr. 11). Ein optionales Feld ohne Wert fehlt im Objekt. Das
 * Lesen nimmt allein die Formen an, die das Schreiben bildet; jede andere ist eine Ausnahme.
 */
internal object ProcessEvidenceJson {
    fun encodeOriginalState(entries: List<OriginalStateEntry>): RecordValue.Json =
        RecordValue.Json(CanonicalJson.write(entries.map(::encodeEntry)))

    fun decodeOriginalState(json: RecordValue.Json): List<OriginalStateEntry> =
        list(JsonReader.read(json.value)).map(::decodeEntry)

    fun encodeOwnWrites(writes: List<OwnWrite>): RecordValue.Json =
        RecordValue.Json(CanonicalJson.write(writes.map { (site, revision) ->
            mapOf("site" to encodeSite(site), "revision" to revision)
        }))

    fun decodeOwnWrites(json: RecordValue.Json): List<OwnWrite> = list(JsonReader.read(json.value)).map {
        val write = fields(it, setOf("site", "revision"))
        OwnWrite(decodeSite(write["site"]), write["revision"] as Long)
    }

    private fun encodeEntry(entry: OriginalStateEntry) = present(
        "commandId" to entry.commandId,
        "attributeId" to entry.attributeId,
        "version" to entry.version,
        "value" to entry.value?.let(::encodeValue),
        "causes" to encodeCauses(entry.causes),
        "adoptedCauses" to entry.adoptedCauses?.let(::encodeCauses),
        "omitted" to true.takeIf { entry.omitted },
    )

    private fun decodeEntry(value: Any?): OriginalStateEntry {
        val entry = fields(
            value, setOf("commandId", "attributeId", "version", "causes"), setOf("value", "adoptedCauses", "omitted"),
        )
        return OriginalStateEntry(
            entry["commandId"] as String,
            entry["attributeId"] as String,
            entry["version"] as Long,
            entry["value"]?.let(::decodeValue),
            decodeCauses(entry["causes"]),
            entry["adoptedCauses"]?.let(::decodeCauses),
            entry["omitted"]?.also { require(it == true) } == true,
        )
    }

    private fun encodeValue(value: OriginalValue): Map<String, Any> = when (value) {
        is OriginalValue.Version -> mapOf("version" to value.version)
        is OriginalValue.Inputs -> mapOf("inputs" to value.inputs.map(::encodeInput))
        OriginalValue.Open -> mapOf("open" to true)
    }

    private fun decodeValue(value: Any): OriginalValue {
        val source = value as Map<*, *>
        return when (source.keys.single()) {
            "version" -> OriginalValue.Version(source["version"] as Long)
            "inputs" -> OriginalValue.Inputs(list(source["inputs"]).map(::decodeInput))
            "open" -> OriginalValue.Open.also { require(source["open"] == true) { "open ohne den Wert true" } }
            else -> throw IllegalArgumentException("Herkunft eines Werts ohne zulässige Form")
        }
    }

    private fun encodeInput(input: OriginalInput): Map<String, Any> = when (input) {
        is OriginalInput.Expression ->
            mapOf("expressionPath" to input.expressionPath, "reads" to input.reads.map(::encodeRead))
        is OriginalInput.Result -> present("stepId" to input.stepId, "matched" to input.matched)
    }

    private fun decodeInput(value: Any?): OriginalInput =
        if ("expressionPath" in value as Map<*, *>) {
            val input = fields(value, setOf("expressionPath", "reads"))
            OriginalInput.Expression(input["expressionPath"] as String, list(input["reads"]).map(::decodeRead))
        } else {
            val input = fields(value, setOf("stepId"), setOf("matched"))
            OriginalInput.Result(input["stepId"] as String, input["matched"] as Boolean?)
        }

    private fun encodeRead(read: OriginalRead): Map<String, Any> = when (read) {
        is OriginalRead.Position -> mapOf(
            "typeId" to read.typeId, "objectId" to read.objectId.toString(), "version" to read.version,
            "attributeId" to read.attributeId,
        )
        is OriginalRead.Entry -> mapOf("commandId" to read.commandId, "attributeId" to read.attributeId)
    }

    private fun decodeRead(value: Any?): OriginalRead =
        if ("commandId" in value as Map<*, *>) {
            val read = fields(value, setOf("commandId", "attributeId"))
            OriginalRead.Entry(read["commandId"] as String, read["attributeId"] as String)
        } else {
            val read = fields(value, setOf("typeId", "objectId", "version", "attributeId"))
            OriginalRead.Position(
                read["typeId"] as String, UUID.fromString(read["objectId"] as String), read["version"] as Long,
                read["attributeId"] as String,
            )
        }

    private fun encodeSite(site: ContributionSite) = present(
        "objectId" to site.objectId.toString(),
        "attributeId" to site.attributeId,
        "relationTypeId" to site.relationTypeId,
        "targetId" to site.targetId?.toString(),
        "packageId" to site.packageId,
    )

    private fun decodeSite(value: Any?): ContributionSite {
        val site = fields(value, setOf("objectId"), setOf("attributeId", "relationTypeId", "targetId", "packageId"))
        return ContributionSite(
            UUID.fromString(site["objectId"] as String),
            site["attributeId"] as String?,
            site["relationTypeId"] as String?,
            (site["targetId"] as String?)?.let(UUID::fromString),
            site["packageId"] as String?,
        )
    }

    private fun encodeCauses(causes: CauseSet): Any = checkNotNull(JsonReader.read(CauseSetCodec.write(causes)))

    private fun decodeCauses(value: Any?): CauseSet = CauseSetCodec.read(CanonicalJson.write(value))

    /** Die Felder mit Wert. */
    private fun present(vararg fields: Pair<String, Any?>): Map<String, Any> =
        fields.mapNotNull { (name, value) -> value?.let { name to it } }.toMap()

    private fun list(value: Any?): List<*> = value as List<*>

    /** [value] als Objekt mit genau den Feldern [required] und höchstens [optional], jedes mit Wert. */
    private fun fields(value: Any?, required: Set<String>, optional: Set<String> = emptySet()): Map<*, *> {
        val fields = value as Map<*, *>
        require(fields.keys.containsAll(required) && (required + optional).containsAll(fields.keys)) {
            "Beleg mit fehlenden oder fremden Feldern"
        }
        require(fields.values.none { it == null }) { "Beleg mit einem Feld ohne Wert" }
        return fields
    }
}
