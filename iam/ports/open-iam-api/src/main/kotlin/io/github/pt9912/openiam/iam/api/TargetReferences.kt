package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.SecurityContext

/**
 * Anfrage der Verweisfunktionen (SPEC-501 Nr. 1): `formerDn` oder wenigstens ein Name in `formerNames`, dazu Basen und
 * Attribute. Der Typ prüft nichts; Reihenfolge und Fehlercode der Abweisung legt SPEC-501 Nr. 4 für die Umsetzung fest.
 */
data class ReferenceQuery(
    val formerDn: String? = null,
    val formerNames: List<String> = emptyList(),
    val searchBaseDns: List<String> = emptyList(),
    val dnAttributes: List<String> = emptyList(),
    val nameAttributes: List<String> = emptyList(),
    val accountBaseDns: List<String> = emptyList(),
    val accountNameAttribute: String? = null,
)

/** Ein Verweis: der Wert `value` im Attribut `attribute` des Eintrags `entryDn`. */
data class Reference(val entryDn: String, val attribute: String, val value: String)

/** Ein Eintrag, der den gesuchten Namen trägt (SPEC-501 Nr. 5): sein Distinguished Name und der Wert. */
data class ReferenceHolder(val dn: String, val value: String)

/**
 * Funde von `find`. `findingsDigest` ist SHA-256 über das kanonische JSON von Anfrage, sortierten `references` und
 * sortierten `holders` (SPEC-501 Nr. 5). Bei einem Fehler ist `failure` gesetzt und beide Listen sind leer.
 */
data class ReferenceFindings(
    val references: List<Reference>,
    val holders: List<ReferenceHolder>,
    val findingsDigest: String,
    val failure: ConnectorFailure? = null,
)

enum class ReferenceOutcome { REMOVED, NOT_FOUND, KEPT }

/** Ausgang des Entfernens einer Reference; bei `KEPT` nennt `failure.reasonCode` den Grund (SPEC-501 Nr. 6). */
data class ReferenceResult(val outcome: ReferenceOutcome, val failure: ConnectorFailure? = null)

/** Eintrag von [ReferenceRemovalResult]: die Reference mit ihrem Ausgang und, bei `KEPT`, dem `reasonCode`. */
data class ReferenceRemovalEntry(
    val reference: Reference,
    val outcome: ReferenceOutcome,
    val reasonCode: String? = null,
)

data class ReferenceRemovalResult(val results: List<ReferenceRemovalEntry>)

/** Stellt das Framework je `remove` einer Reference bereit (SPEC-501 Nr. 1); `STOP` heißt: nicht mehr schreiben. */
fun interface ReferenceSession {
    fun lockShared(objectKeys: List<String>): WriteDecision
}

/**
 * Driving Port der Verweisfunktionen (SPEC-501 Nr. 1); Umsetzung `open-iam-provisioning`. Ohne Umsetzung des Driven
 * Ports für das Ziel sind beide Operationen `PORT_NOT_CONFIGURED`.
 */
interface TargetReferencePort {
    fun find(context: SecurityContext, targetId: String, query: ReferenceQuery): ReferenceFindings

    fun remove(
        context: SecurityContext,
        targetId: String,
        query: ReferenceQuery,
        references: List<Reference>,
        findingsDigest: String,
        includeHeld: Boolean,
    ): ReferenceRemovalResult
}

/**
 * Driven Port der Verweisfunktionen (SPEC-501 Nr. 1); von den mitgelieferten Connectoren setzt ihn allein
 * `open-iam-connector-ldap` um (`targetType` `ldap`). Beide Operationen verwenden allein die `referenceSecretRefs` der
 * Zielbindung (SPEC-501 Nr. 2); `access.secretRefs` führt allein sie.
 */
interface TargetReferences {
    val targetType: String

    /** Liest allein und schreibt nie (SPEC-501 Nr. 5). */
    fun find(access: TargetAccess, query: ReferenceQuery): ReferenceFindings

    /** Entfernt genau den Wert der Reference aus ihrem Eintrag; vor dem Schreiben ruft sie `session.lockShared`. */
    fun remove(access: TargetAccess, reference: Reference, session: ReferenceSession): ReferenceResult

    /** Rein, ohne Verbindung: wahr, wenn `dn` gleich `base` oder ihr untergeordnet ist (SPEC-501 Nr. 4 c)). */
    fun within(dn: String, base: String): Boolean
}
