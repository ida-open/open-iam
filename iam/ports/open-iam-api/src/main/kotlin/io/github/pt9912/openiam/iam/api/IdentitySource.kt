package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.LocalDate

/**
 * Anfrage an die Quelle (SPEC-358 Nr. 1): [columns] sind die Spalten der Konfiguration, [exitDateColumn] ist die davon,
 * die sie als Austrittsdatum nennt. [runDate] ist der Kalendertag des Laufs in der Zeitzone der Installation; der
 * Adapter liest keine eigene Uhr.
 */
data class SourceRequest(val columns: List<String>, val exitDateColumn: String?, val runDate: LocalDate)

/**
 * Ein Datensatz der Quelle. [defect] ist wahr bei einem Datensatz, dessen Werte der Adapter nicht eindeutig bestimmen
 * kann; die Spalte, deren Wert nicht eindeutig ist, bleibt in [fields] leer, außer der des Austrittsdatums
 * (SPEC-358 Nr. 1, SPEC-506 Nr. 5).
 */
data class SourceRecord(val position: Long, val fields: Map<String, String>, val defect: Boolean)

/**
 * Der vollständig gelesene Inhalt einer Quelle. [digest] ist SHA-256 über den gelesenen Inhalt (SPEC-358 Nr. 1); ein
 * Teilinhalt kommt nie als Snapshot zurück. Tritt beim Durchlaufen von [records] ein Fehler ein, wirft der Aufruf
 * `BlfException` mit `SOURCE_UNAVAILABLE`, `SOURCE_FORMAT_INVALID`, `SOURCE_LIMIT_EXCEEDED` oder
 * `SOURCE_COLUMN_MISSING`.
 */
interface SourceSnapshot {
    val digest: String
    val columns: List<String>

    fun records(): Sequence<SourceRecord>
}

/**
 * Driven Port der führenden Quelle (SPEC-358 Nr. 1; genutzt von `open-iam-identity`). [open] wirft `BlfException` mit
 * einem der vier `SOURCE_*`-Codes, statt ein Ergebnis mit Fehlerstatus zu liefern; die Meldung nennt keinen gelesenen
 * Wert und keinen Pfad. [fieldKeys] ist rein und bei CSV leer (SPEC-509). Die Daten sind unvertrauenswürdig: Typen und
 * Werte prüft das Framework, nicht der Adapter.
 */
interface IdentitySource {
    val adapterType: String

    fun fieldKeys(columns: List<String>): List<FieldKey>

    fun open(tenantId: TenantId, binding: OperatorBinding, request: SourceRequest): SourceSnapshot
}
