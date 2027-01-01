package io.github.pt9912.openiam.blf.api

import java.time.Instant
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

/** Gegenstand der Vorschau und Cursor der Suche (SPEC-994 Nr. 2). */
sealed interface CauseSubject {
    data class Object(val objectId: UUID) : CauseSubject
    data class Relation(val relationTypeId: String) : CauseSubject
    data class Member(val typeId: String, val memberId: String) : CauseSubject
}

/** Mitglieder, für die das Objekt auch ohne eigenen Träger einen Stand hat. */
sealed interface StandMember {
    data class Attribute(val attributeId: String) : StandMember
    data class Relation(val relationTypeId: String) : StandMember
}

sealed interface ConfirmedFrom {
    data class Version(val version: Long) : ConfirmedFrom
    data class Time(val time: Instant) : ConfirmedFrom
}

/** Urheber der benannten Positionen, einschließlich `$id` bei Anlage (SPEC-441 Nr. 4 g)). */
typealias StandCauses = Map<String, CauseSet>

/**
 * Urhebermengen der Stände, gebunden an dieselbe Transaktion und denselben Adapter wie die Objektwerte
 * (SPEC-441 Nr. 4 g)).
 */
interface StandCauseStore {
    /** Vereinigt [causes] mit dem gespeicherten Stand, bei erstmaligem Schreiben mit dessen Ersatzmenge. */
    fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet)

    /** Ältere Positionen als die bestätigte Version tragen zusätzlich unknown. null gilt für den aktuellen Stand. */
    fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet

    /** Liefert Gegenstände mit unknown nach dem exklusiven Cursor in der Ordnung nach SPEC-994 Nr. 2. */
    fun unknownSubjects(tx: Transaction, tenantId: TenantId, after: CauseSubject?, limit: Int): List<CauseSubject>

    /** Die Ersatzmenge gilt auch für fehlende Träger der genannten Attribute und Kantenmengen. */
    fun unknownStands(
        tx: Transaction, tenantId: TenantId, subject: CauseSubject, members: Set<StandMember>,
    ): List<StandKey>

    /** Sperrt in Schlüsselordnung bis zum Transaktionsende und legt fehlende Träger mit ihrer Ersatzmenge an. */
    fun lockForConfirm(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): Map<StandKey, CauseSet>

    /** Ersetzt unknown des gesperrten Trägers bei Übereinstimmung mit [expected] (SPEC-441 Nr. 4 g) (6)). */
    fun confirm(
        tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
        confirmedFrom: ConfirmedFrom, expected: CauseSet,
    )

    /** Bestätigende aller genannten Träger, je Eintrag einmal. */
    fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): List<ActorRecord>

    /** Kennzeichnet bestehende Objekte ohne `$id`-Träger und hält einmalig den Einrichtungsstand des Typs fest. */
    fun recordSetup(tx: Transaction, tenantId: TenantId, typeId: String, members: Set<String>)

    /** Entfernt höchstens [limit] Träger und Einrichtungsdatensätze des Mandanten und zählt sie. */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}
