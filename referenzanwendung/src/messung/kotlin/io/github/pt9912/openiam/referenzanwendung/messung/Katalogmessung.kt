package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.concurrent.ConcurrentLinkedQueue

/** Umschließt das produktive Lesen samt Digest-, Freigabe- und Signaturprüfung des Regelstands. */
internal class Katalogmessung {
    private val intervalle = ConcurrentLinkedQueue<Ladeintervall>()

    fun binden(katalog: CatalogView): CatalogView = object : CatalogView by katalog {
        override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String): RuleStandContent? {
            val beginn = Uhr.jetzt()
            var status = "ERROR"
            try {
                return katalog.standContent(tx, tenantId, packageId, version).also {
                    status = if (it == null) "ABSENT" else "LOADED"
                }
            } finally {
                intervalle += Ladeintervall(packageId, version, beginn, Uhr.jetzt(), status)
            }
        }
    }

    fun zeilen(replikat: Int): List<String> = listOf(KOPF) + intervalle.map {
        listOf(replikat, it.paket, it.version, it.beginn, it.ende, it.status).joinToString(",")
    }

    private data class Ladeintervall(val paket: String, val version: String, val beginn: Long, val ende: Long, val status: String)

    companion object {
        const val KOPF = "replikat,paket,version,beginn,ende,status"
    }
}
