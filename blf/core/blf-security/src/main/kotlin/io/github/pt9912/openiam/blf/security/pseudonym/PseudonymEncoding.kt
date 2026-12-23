package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AttributeContext
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.Base64

internal const val FORM_BYTES = 32

internal fun encodeForm(bytes: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

internal fun isCanonicalFormBytes(value: String): Boolean {
    if (value.length != FORM_LENGTH || !FORM_CHARS.matches(value)) return false
    val bytes = Base64.getUrlDecoder().decode(value)
    return bytes.size == FORM_BYTES && encodeForm(bytes) == value
}

/**
 * Persistente AAD-Kodierung des Tresors (SPEC-236 Nr. 2): LP(tenantId), LP(typeId), LP(attributeId), LP(token),
 * je Feld UTF-8 und eine vorangestellte 32-Bit-Bytelänge in Big Endian. Siegelung und Öffnung verwenden diese Folge.
 */
internal fun vaultAssociatedData(attribute: AttributeContext, token: String): ByteArray =
    lengthPrefixedUtf8(listOf(attribute.tenantId.value, attribute.typeId, attribute.attributeId, token))

internal fun lengthPrefixedUtf8(fields: List<String>): ByteArray {
    val bytes = ByteArrayOutputStream()
    DataOutputStream(bytes).use { output ->
        for (value in fields) {
            val field = value.toByteArray(Charsets.UTF_8)
            output.writeInt(field.size)
            output.write(field)
        }
    }
    return bytes.toByteArray()
}

private const val FORM_LENGTH = 43
private val FORM_CHARS = Regex("[A-Za-z0-9_-]+")
