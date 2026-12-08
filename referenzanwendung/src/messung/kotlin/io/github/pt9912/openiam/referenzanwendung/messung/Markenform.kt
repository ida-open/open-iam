package io.github.pt9912.openiam.referenzanwendung.messung

internal object Markenform {
    private val allgemein = setOf("OK", "FAILED", "INTERRUPTED")
    private val auftragsende = setOf("COMPLETED", "DISCARDED", "RESTING", "RETRY", "QUARANTINED")
    private val engine = mapOf(
        "QUEUE_CLAIM" to setOf("OK", "EMPTY", "FAILED", "SKIPPED", "INTERRUPTED"),
        "JOB" to auftragsende + allgemein,
        "JOB_ATTEMPT" to auftragsende + allgemein,
        "RULE_LOAD" to allgemein + "MISSING",
        "RULE_EVALUATE" to allgemein,
    )
    private val postgres = mapOf(
        "POOL_WAIT" to allgemein + "TIMEOUT",
        "POOL_VALIDATE" to allgemein + "INVALID",
        "POOL_OPEN" to allgemein,
        "TX" to allgemein,
        "JDBC_COMMIT" to allgemein,
        "JDBC_ROLLBACK" to allgemein,
        "RIGHTS_LOCK" to allgemein,
        "RIGHTS_WRITE" to allgemein,
        "AUDIT_HEAD_LOCK" to allgemein,
        "AUDIT_INSERT" to allgemein,
        "AUDIT_HEAD_UPDATE" to allgemein,
        "OUTBOX_INSERT" to allgemein,
    )

    fun pruefen(marke: Marke) {
        val typen = if (marke.quelle == "Engine") engine else postgres
        check(marke.status in typen[marke.operation].orEmpty()) { "Unbekannte Markierung oder unbekannter Status" }
        val angaben = when (marke.operation) {
            "RULE_LOAD" -> setOf("REFERENCE", "ACTIVE")
            "RIGHTS_LOCK" -> setOf("SHARED", "ADVANCE", "EXCLUSIVE")
            "RIGHTS_WRITE" -> setOf("ADVANCE")
            else -> setOf("")
        }
        check(marke.detail in angaben) { "Ungültiges Merkmal" }
        val anzahlPasst = when {
            marke.operation != "QUEUE_CLAIM" -> marke.anzahl == -1
            marke.status == "OK" -> marke.anzahl > 0
            marke.status == "EMPTY" -> marke.anzahl == 0
            else -> marke.anzahl == -1
        }
        check(anzahlPasst) { "Ungültige Übernahmezahl" }
    }
}
