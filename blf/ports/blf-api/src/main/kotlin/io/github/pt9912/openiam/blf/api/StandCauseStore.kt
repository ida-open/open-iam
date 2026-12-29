package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Schlüssel der Urheberträger eines Stands (SPEC-402 Nr. 7 a)). */
sealed interface StandKey {
    /** Eine Attributposition, ohne [attributeId] die Position `$id`. */
    data class Position(val typeId: String, val objectId: UUID, val attributeId: String? = null) : StandKey

    data class Edges(val typeId: String, val sourceId: UUID, val relationTypeId: String) : StandKey

    data class Assignments(val identityId: UUID, val roleId: UUID) : StandKey

    /** Verknüpfungslage einer Identität. */
    data class Link(val identityId: UUID) : StandKey

    /** Angebotslage einer Beziehungsart des Mandanten, auch ohne bestehendes Angebot. */
    data class Offers(val relationTypeId: String) : StandKey

    /** Schutzlage eines Attributs oder einer Relationsart am Quelltyp, unabhängig von einzelnen Objekten. */
    data class Protection(val typeId: String, val memberId: String) : StandKey
}

/** Urheber der benannten Positionen, einschließlich `$id` bei Anlage (SPEC-441 Nr. 4 g)). */
typealias StandCauses = Map<String, CauseSet>

/**
 * Urhebermengen der Stände, gebunden an dieselbe Transaktion und denselben Adapter wie die Objektwerte
 * (SPEC-441 Nr. 4 g)). Die Bestätigung (slice-562) ist ein ergänzender Teil des Vertrags.
 */
interface StandCauseStore {
    /** Vereinigt [causes] mit dem gespeicherten Stand, bei erstmaligem Schreiben mit dessen Ersatzmenge. */
    fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet)

    /** Liefert die gespeicherte Menge oder die Ersatzmenge (SPEC-402 Nr. 7 h)), ohne zu schreiben. */
    fun read(tx: Transaction, tenantId: TenantId, stand: StandKey): CauseSet

    /** Kennzeichnet bestehende Objekte ohne `$id`-Träger und hält einmalig den Einrichtungsstand des Typs fest. */
    fun recordSetup(tx: Transaction, tenantId: TenantId, typeId: String, members: Set<String>)

    /** Entfernt höchstens [limit] Träger und Einrichtungsdatensätze des Mandanten und zählt sie. */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}
