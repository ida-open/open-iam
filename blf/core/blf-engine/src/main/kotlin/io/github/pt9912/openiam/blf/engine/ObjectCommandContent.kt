package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.DecisionRef
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationWriteResult
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.WrittenRelation
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.model.isWellFormedUtf16
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.text.Normalizer
import java.time.format.DateTimeFormatterBuilder
import java.util.Base64
import java.util.UUID

/**
 * Kanonischer Inhalt der Objektbefehle und Ergebnis ohne Attributwerte (SPEC-443 Nr. 3 und 5). [removedRelations]
 * nennt die zu entfernenden Relationen in der Folge des Befehls; sie stehen auch im Inhalt.
 */
internal class ObjectCommandContent(
    private val tenantId: TenantId,
    private val typeId: String,
    private val fields: Map<String, Any?>,
    val properties: Map<String, ObjectValue?>,
    val proposedRelations: List<ProposedRelation> = emptyList(),
    val removedRelations: List<UUID> = emptyList(),
) {
    fun fresh(protected: Set<String>, keys: PseudonymKeyProvider?): CommandDigest {
        val needed = properties.any { (name, value) -> name in protected && value != null }
        val key = if (needed) useKeys(keys) { activeKeyId(tenantId, KeyPurpose.MAC) } else null
        if (key != null) useKeys(keys) {
            val state = keyState(tenantId, key)
            check(state.retiredAt == null && state.revokedAt == null && state.compromisedFrom == null)
        }
        return CommandDigest(digest(protected, keys, key, ErrorCode.SCHEMA_VALIDATION_FAILED), key)
    }

    fun replay(protected: Set<String>, keys: PseudonymKeyProvider?, key: String?): String {
        if (key == null && properties.any { (name, value) -> name in protected && value != null }) {
            throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
        }
        return digest(protected, keys, key, ErrorCode.COMMAND_ID_CONFLICT)
    }

    private fun digest(
        protected: Set<String>,
        keys: PseudonymKeyProvider?,
        key: String?,
        encodingError: ErrorCode,
    ): String {
        val values = properties.mapValues { (name, value) ->
            when {
                name in protected && value != null -> {
                    val text = value as? TypedValue.Text ?: throw BlfException(encodingError)
                    mapOf("mac" to mac(keys, checkNotNull(key), name, text.value))
                }
                else -> canonicalValue(value, encodingError)
            }
        }
        return try {
            Sha256.hex(CanonicalJson.writeCommand(fields + ("properties" to values)))
        } catch (_: CanonicalJson.CommandDecimalTooLarge) {
            throw BlfException(encodingError)
        }
    }

    private fun mac(keys: PseudonymKeyProvider?, key: String, attribute: String, value: String): String = useKeys(keys) {
        val state = keyState(tenantId, key)
        check(state.purpose == KeyPurpose.MAC && state.destroyedAt == null && state.bits >= MIN_KEY_BITS)
        val text = Normalizer.normalize(value, Normalizer.Form.NFC)
        val input = ByteArrayOutputStream().also { bytes ->
            DataOutputStream(bytes).use { output ->
                for (field in listOf("open-iam/command/v1", tenantId.value, typeId, attribute, text)) {
                    val encoded = field.toByteArray(Charsets.UTF_8)
                    output.writeInt(encoded.size)
                    output.write(encoded)
                }
            }
        }.toByteArray()
        Base64.getUrlEncoder().withoutPadding().encodeToString(mac(tenantId, key, input))
    }

    private inline fun <T> useKeys(keys: PseudonymKeyProvider?, use: PseudonymKeyProvider.() -> T): T = try {
        checkNotNull(keys).use()
    } catch (_: Exception) {
        throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
    }

    private fun canonicalValue(value: ObjectValue?, encodingError: ErrorCode): Any? = when (value) {
        is TypedValue.Text -> {
            requireEncoding(value.value.isWellFormedUtf16(), encodingError)
            value.value
        }
        is TypedValue.Bool -> value.value
        is TypedValue.Integer -> value.value
        is ObjectValue.Decimal -> mapOf("decimal" to value.value)
        is ObjectValue.Date -> {
            requireEncoding(value.value.inObjectDateRange(), encodingError)
            mapOf("date" to value.value.toString())
        }
        is ObjectValue.DateTime -> {
            requireEncoding(value.value.inObjectDateTimeRange(), encodingError)
            mapOf("dateTime" to dateTime.format(value.value))
        }
        is ObjectValue.TextList -> {
            requireEncoding(value.values.all { it.isWellFormedUtf16() }, encodingError)
            mapOf("textList" to value.values)
        }
        is ObjectValue.IntegerList -> mapOf("integerList" to value.values)
        is ObjectValue.DecimalList -> mapOf("decimalList" to value.values)
        is PseudonymizedValue, UndeterminedValue -> throw BlfException(encodingError)
        null -> null
    }

    private fun requireEncoding(valid: Boolean, error: ErrorCode) {
        if (!valid) throw BlfException(error)
    }

    private companion object {
        const val MIN_KEY_BITS = 128
        val dateTime = DateTimeFormatterBuilder().appendInstant(6).toFormatter()
    }
}

internal object ObjectCommandResultJson {
    fun write(result: ObjectWriteResult): String = CanonicalJson.write(mapOf(
        "objectId" to result.objectId.toString(), "version" to result.version, "schemaVersion" to result.schemaVersion,
        "relations" to result.relations.map {
            mapOf("relationTypeId" to it.relationTypeId, "relationId" to it.relationId.toString(),
                "targetId" to it.targetId.toString())
        },
        "decisions" to result.decisions.map {
            mapOf("decisionId" to it.decisionId.toString(), "packageId" to it.packageId,
                "rulePackageVersion" to it.rulePackageVersion)
        },
    ))

    fun read(text: String): ObjectWriteResult {
        val result = JsonReader.read(text) as Map<*, *>
        return ObjectWriteResult(
            result.uuid("objectId"), (result["version"] as Number).toLong(), result["schemaVersion"] as String,
            result.entries("relations").map {
                WrittenRelation(it["relationTypeId"] as String, it.uuid("relationId"), it.uuid("targetId"))
            },
            result.entries("decisions").map {
                DecisionRef(it.uuid("decisionId"), it["packageId"] as String, it["rulePackageVersion"] as String)
            },
        )
    }

    fun writeRelation(result: RelationWriteResult): String =
        CanonicalJson.write(mapOf("relationId" to result.relationId.toString(), "version" to result.version))

    fun readRelation(text: String): RelationWriteResult {
        val result = JsonReader.read(text) as Map<*, *>
        return RelationWriteResult(result.uuid("relationId"), (result["version"] as Number).toLong())
    }

    private fun Map<*, *>.uuid(key: String) = UUID.fromString(this[key] as String)

    private fun Map<*, *>.entries(key: String) = (this[key] as List<*>).map { it as Map<*, *> }
}
