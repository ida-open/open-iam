package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.Sha256
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

/** Unabhängiges Orakel über die Byteform der tatsächlich gespeicherten Hülle. */
internal fun independentBrokerDigest(type: String, tenant: String, eventId: String, body: ByteArray): String {
    val bytes = ByteArrayOutputStream()
    DataOutputStream(bytes).use { output ->
        for (field in listOf(type.encodeToByteArray(), tenant.encodeToByteArray(), eventId.encodeToByteArray(), body)) {
            output.writeLong(field.size.toLong())
            output.write(field)
        }
    }
    return Sha256.hex(bytes.toByteArray())
}
