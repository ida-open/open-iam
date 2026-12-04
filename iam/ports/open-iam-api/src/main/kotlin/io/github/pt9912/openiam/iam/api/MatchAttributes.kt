package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction

/** Ein Attribut eines Typs, das ein Abgleichsmerkmal speist (SPEC-365 Nr. 4 a)). */
data class MatchAttributeRef(val typeId: String, val attributeId: String)

/** Die geschützten Attribute und Relationsarten eines Mandanten (SPEC-365 Nr. 4 b)). */
data class MatchProtection(val attributes: Set<MatchAttributeRef>, val relationTypeIds: Set<String>)

/**
 * Vertrag, über den `open-iam-identity` die geschützten Attribute und Relationsarten erfährt (SPEC-366 Nr. 1 b));
 * Umsetzung `open-iam-provisioning`. [protection] nennt die Quellattribute der Abgleichsmerkmale der aktuellen
 * Abbildungen aller Ziele und der Abbildungen nicht abgeschlossener Aufträge, bei berechneten Merkmalen ihre Eingaben
 * (SPEC-365 Nr. 4 b)). Ohne `open-iam-provisioning` ist die Menge leer.
 *
 * Grenze: Die Spezifikation nennt Gegenstand und Umsetzer, nicht Name, Parameter und Ergebnis der Operation
 *; der Aufruf läuft in der Transaktion des Aufrufers.
 */
fun interface MatchAttributeDirectory {
    fun protection(tx: Transaction, tenantId: TenantId): MatchProtection
}
