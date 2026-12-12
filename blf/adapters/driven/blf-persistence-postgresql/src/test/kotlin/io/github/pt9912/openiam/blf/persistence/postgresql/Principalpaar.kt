package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256

/**
 * Testtyp der Spalten `principal_pair` und `principal_pair_lookup` von `iam_principal_link` für die Integrationsfälle
 * der Persistenz: das Paar aus Aussteller und Principal als kanonisches JSON-Array, gespeichert als kanonischer
 * JSON-Text, und SHA-256 des Arrays als Suchschlüssel. Die Felder gleichen denen von `PrincipalPair.records` im Modul
 * `open-iam-identity`; `PrincipalpaarKopplungTest` der Referenzanwendung hält das in `make test`.
 */
object Principalpaar {
    fun records(issuer: String, principalId: String): Record {
        val pair = CanonicalJson.write(listOf(issuer, principalId))
        return Record(mapOf(
            "principal_pair" to RecordValue.Json(CanonicalJson.write(pair)),
            "principal_pair_lookup" to TypedValue.Text(Sha256.hex(pair)),
        ))
    }
}
