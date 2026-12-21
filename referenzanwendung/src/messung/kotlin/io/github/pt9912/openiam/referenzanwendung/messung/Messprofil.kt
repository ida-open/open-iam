package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.referenzanwendung.BlfModelComposition
import io.github.pt9912.openiam.referenzanwendung.BlfModelMeasurement

internal enum class Messprofil(
    val komposition: String,
    val typ: String,
    val spaltenpraefix: String,
    val regel: String,
    val modus: CounterMode,
    val modell: String?,
) {
    A("legacy", "identity", "", "anzeigename", CounterMode.SHARED, null),
    B("modell", BlfModelComposition.TYPE, "a_", BlfModelMeasurement.RULE_PACKAGE, CounterMode.ADVANCE, BlfModelMeasurement.MODEL_RUN);

    val tabelle get() = "obj_$typ"
    val historie get() = "${tabelle}_history"
    val urheber get() = if (this == A) ActorRecord("https://idp.example", "admin-1")
        else ActorRecord("https://messung.example", "steuerung")

    /** Die Messdaten bestehen aus einfachen Textwerten. Das Typregister speichert sie als JSON-Strings. */
    fun messtext(stored: String?): String? {
        if (stored == null || this == A) return stored
        return JsonReader.read(stored) as? String ?: error("Ungültiger Registry-Text im Messbestand")
    }

    fun rechteDelta(anzahl: Int): Long = if (this == B) anzahl.toLong() else 0
}
