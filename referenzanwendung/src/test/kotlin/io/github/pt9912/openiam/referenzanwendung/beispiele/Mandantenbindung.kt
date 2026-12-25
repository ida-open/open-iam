package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IssuerRejectionPort
import io.github.pt9912.openiam.blf.api.TenantId

/** Für welche Mandanten ein Aussteller gilt: genau eine der beiden Angaben, ohne Voreinstellung. */
sealed interface Geltung {
    class Mandanten(val kennungen: Set<TenantId>) : Geltung {
        init { require(kennungen.isNotEmpty()) { "Der Aussteller nennt keinen Mandanten" } }
    }

    class AlleMandanten(val begruendung: String) : Geltung {
        init { require(begruendung.isNotBlank()) { "Die Begründung fehlt" } }
    }
}

/** Geprüfte Angaben der Anmeldung; [mandanten] sind die, für die sie den Principal ausweist. */
class Angemeldet(val issuer: String, val principalId: String, val mandanten: Set<String>)

/** Beispiel: lässt einen Aufruf nur für einen Mandanten zu, für den Principal und Aussteller gelten. */
class Mandantenbindung(
    private val aussteller: Map<String, Geltung>,
    private val abweisungen: IssuerRejectionPort,
) {
    fun pruefen(wer: Angemeldet, mandant: String, correlationId: String) {
        if (mandant !in wer.mandanten) throw BlfException(ErrorCode.ACCESS_DENIED)
        if (!gilt(wer.issuer, mandant)) {
            val kennung = mandant.takeIf(TenantId::isValid)?.let(::TenantId)
            abweisungen.record(wer.issuer, wer.principalId, kennung, correlationId)
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
    }

    private fun gilt(issuer: String, mandant: String): Boolean = when (val geltung = aussteller[issuer]) {
        null -> false
        is Geltung.AlleMandanten -> true
        is Geltung.Mandanten -> geltung.kennungen.any { it.value == mandant }
    }
}
