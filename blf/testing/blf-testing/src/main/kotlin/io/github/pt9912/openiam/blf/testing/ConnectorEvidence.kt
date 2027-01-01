package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadAfterWrite
import io.github.pt9912.openiam.blf.provisioning.api.RetrySafety
import java.time.Duration

/**
 * Nachweis eines Connectors (SPEC-682 Nr. 2): was die Fälle in genau diesem [context] belegen. Eine fehlende Zeile
 * belegt nichts. Kein Text darin nennt Zugangsdaten, Werte von Feldern oder Texte des Ziels.
 */
data class ConnectorEvidence(
    val context: EvidenceContext,
    val guarantees: EvidenceGuarantees,
    val rows: List<EvidenceRow>,
)

/**
 * Der Kontext, für den ein Nachweis gilt. Unterscheiden sich zwei in einer Angabe, sind es verschiedene Kontexte; ein
 * leerer [configurationDigest] ist ein eigener Wert. Ohne [targetProduct] oder [targetProductVersion] ist der
 * Prüfaufbau fehlerhaft.
 */
data class EvidenceContext(
    val connectorId: String,
    val connectorVersion: String,
    val targetProduct: String,
    val targetProductVersion: String,
    val configurationDigest: String?,
) {
    init {
        requireProduct(targetProduct, targetProductVersion)
    }
}

internal fun requireProduct(product: String, version: String) {
    require(product.isNotBlank()) { "Der Prüfaufbau nennt kein Zielprodukt" }
    require(version.isNotBlank()) { "Der Prüfaufbau nennt keine Version des Zielprodukts" }
}

/** Garantien, die die Fälle belegen; ohne Beleg gelten `NONE` und keine Grenze, gleich was der Deskriptor nennt. */
data class EvidenceGuarantees(
    val retrySafety: RetrySafety,
    val lateEffectBound: Duration?,
    val readAfterWrite: ReadAfterWrite,
) {
    companion object {
        val UNPROVEN = EvidenceGuarantees(RetrySafety.NONE, null, ReadAfterWrite.NONE)
    }
}

/**
 * Ergebnis einer Prüfung, getrennt nach Klasse, Operation und Feld, soweit sie davon abhängt. [row] ist die feste
 * Bezeichnung der Prüfung. [whenEmpty] steht allein an den Zeilen, die feststellen, was ein leeres Feld oder, ohne
 * [field], eine leere Mitgliedermenge bewirkt.
 */
data class EvidenceRow(
    val fixtureId: String,
    val row: String,
    val resourceClass: String?,
    val operation: Operation?,
    val field: String?,
    val result: RowResult,
    val whenEmpty: EmptyObservation?,
    val detail: String?,
)

/**
 * `NOT_APPLICABLE`: Den Gegenstand gibt es am Ziel nicht. `OMITTED`: Eine Bedingung, die der Fall selbst nennt, trifft
 * nicht zu. Beide verlangen einen Grund in [EvidenceRow.detail].
 */
enum class RowResult { PASS, FAIL, ERROR, NOT_APPLICABLE, OMITTED }

/** Was ein leeres Feld oder eine leere Mitgliedermenge am Ziel bewirkt. */
enum class EmptyObservation { OPENS, OPENS_NOTHING, EMPTYING_REJECTED, IMMUTABLE }
