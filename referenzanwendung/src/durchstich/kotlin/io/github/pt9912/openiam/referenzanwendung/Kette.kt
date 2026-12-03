package io.github.pt9912.openiam.referenzanwendung

/** Die Felder von `drift` in der Form von `PostgresAuditLog`: je Zeile `schluessel=wert`, leer ohne Angabe. */
internal fun driftFelder(text: String?): Map<String, String> =
    text.orEmpty().lines().filter { it.isNotEmpty() }.associate { it.substringBefore("=") to it.substringAfter("=") }
