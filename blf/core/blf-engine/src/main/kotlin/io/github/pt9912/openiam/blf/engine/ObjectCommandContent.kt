package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.DecisionRef
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.WrittenRelation
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.text.Normalizer
import java.time.format.DateTimeFormatterBuilder
import java.util.Base64
import java.util.UUID

/** Kanonischer Inhalt der Objektbefehle und Ergebnis ohne Attributwerte (SPEC-443 Nr. 3 und 5). */
internal class ObjectCommandContent(
    private val tenantId: TenantId,
    private val typeId: String,
    private val fields: Map<String, Any?>,
    val properties: Map<String, ObjectValue?>,
) {
    fun fresh(protected: Set<String>, keys: PseudonymKeyProvider?): CommandDigest {
        val needed = properties.any { (name, value) -> name in protected && value != null }
        val key = if (needed) useKeys(keys) { activeKeyId(tenantId, KeyPurpose.MAC) } else null
        if (key != null) useKeys(keys) {
            val state = keyState(tenantId, key)
            check(state.retiredAt == null && state.revokedAt == null && state.compromisedFrom == null)
        }
        return CommandDigest(digest(protected, keys, key), key)
    }

    fun replay(protected: Set<String>, keys: PseudonymKeyProvider?, key: String?): String {
        if (key == null && properties.any { (name, value) -> name in protected && value != null }) {
            throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
        }
        return digest(protected, keys, key)
    }

    private fun digest(protected: Set<String>, keys: PseudonymKeyProvider?, key: String?): String {
        val values = properties.mapValues { (name, value) ->
            when {
                name in protected && value != null -> mapOf("mac" to mac(keys, checkNotNull(key), name, value))
                else -> canonicalValue(value)
            }
        }
        return Sha256.hex(CanonicalJson.write(fields + ("properties" to values)))
    }

    private fun mac(keys: PseudonymKeyProvider?, key: String, attribute: String, value: ObjectValue): String = useKeys(keys) {
        val state = keyState(tenantId, key)
        check(state.purpose == KeyPurpose.MAC && state.destroyedAt == null && state.bits >= MIN_KEY_BITS)
        val text = Normalizer.normalize((value as TypedValue.Text).value, Normalizer.Form.NFC)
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

    private fun canonicalValue(value: ObjectValue?): Any? = when (value) {
        is TypedValue.Text -> value.value
        is TypedValue.Bool -> value.value
        is TypedValue.Integer -> value.value
        is ObjectValue.Decimal -> value.value
        is ObjectValue.Date -> value.value.toString()
        is ObjectValue.DateTime -> dateTime.format(value.value)
        is ObjectValue.TextList -> value.values
        is ObjectValue.IntegerList -> value.values
        is PseudonymizedValue, UndeterminedValue -> throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        null -> null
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

    private fun Map<*, *>.uuid(key: String) = UUID.fromString(this[key] as String)

    private fun Map<*, *>.entries(key: String) = (this[key] as List<*>).map { it as Map<*, *> }
}
