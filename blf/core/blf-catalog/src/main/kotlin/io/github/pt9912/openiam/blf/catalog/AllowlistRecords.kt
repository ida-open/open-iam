package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Instant

internal data class AdoptedAllowlist(val version: Long, val entries: List<AllowlistEntry>)

/** Jede Version hält den vollständigen Bestand und ordnet ihre Einträge nach Schlüsselkennung. */
internal object AllowlistRecords {
    fun write(stand: AdoptedAllowlist): Record = Record(
        mapOf(
            "version" to TypedValue.Integer(stand.version),
            "entries" to TypedValue.Text(CanonicalJson.write(stand.entries.map(::fields))),
        ),
    )

    fun read(record: Record): AdoptedAllowlist {
        val version = (record.fields["version"] as TypedValue.Integer).value
        val entries = (record.fields["entries"] as TypedValue.Text).value
        return AdoptedAllowlist(version, (JsonReader.read(entries) as List<*>).map(::entry))
    }

    private fun fields(entry: AllowlistEntry): Map<String, Any?> = mapOf(
        "keyId" to entry.keyId,
        "algorithm" to entry.algorithm.name,
        "publicKey" to entry.publicKey,
        "principal" to entry.principal?.let { mapOf("issuer" to it.issuer, "principalId" to it.principalId) },
        "validFrom" to entry.validFrom.toString(),
        "validUntil" to entry.validUntil.toString(),
        "revokedAt" to entry.revokedAt?.toString(),
    )

    private fun entry(value: Any?): AllowlistEntry {
        val fields = value as Map<*, *>
        val principal = (fields["principal"] as Map<*, *>?)?.let {
            Actor(it["issuer"] as String, it["principalId"] as String)
        }
        return AllowlistEntry(
            fields["keyId"] as String,
            KeyAlgorithm.valueOf(fields["algorithm"] as String),
            fields["publicKey"] as String,
            principal,
            Instant.parse(fields["validFrom"] as String),
            Instant.parse(fields["validUntil"] as String),
            (fields["revokedAt"] as String?)?.let(Instant::parse),
        )
    }
}
