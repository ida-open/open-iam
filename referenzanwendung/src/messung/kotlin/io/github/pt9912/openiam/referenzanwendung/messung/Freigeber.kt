package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import java.io.File
import java.time.Instant

/**
 * Allowlist der Messung als Datei: die öffentlichen Schlüssel der `Freigabe`, mit der `laden` das Paket unterschreibt, je
 * Eintrag eine Zeile mit Tabulatoren. Die Replikate übergeben sie ihrer Komposition, damit sie das Paket laden. Ort ist
 * `MESSUNG_FREIGEBER`, sonst `/arbeit/freigeber.tsv`.
 */
internal object Freigeber {
    val datei = File(System.getenv("MESSUNG_FREIGEBER")?.takeIf { it.isNotBlank() } ?: "/arbeit/freigeber.tsv")

    fun schreiben(eintraege: List<AllowlistEntry>) {
        datei.writeText(
            eintraege.joinToString("") {
                val principal = checkNotNull(it.principal) { "Eintrag ohne Principal" }
                listOf(
                    it.keyId, it.algorithm.name, it.publicKey, principal.issuer, principal.principalId,
                    it.validFrom.toString(), it.validUntil.toString(),
                ).joinToString("\t", postfix = "\n")
            },
        )
    }

    fun lesen(): List<AllowlistEntry> = datei.readLines().filter { it.isNotBlank() }.map { zeile ->
        val f = zeile.split('\t')
        AllowlistEntry(f[0], KeyAlgorithm.valueOf(f[1]), f[2], Actor(f[3], f[4]), Instant.parse(f[5]), Instant.parse(f[6]))
    }
}
