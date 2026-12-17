package io.github.pt9912.openiam.blf.model

/**
 * Inhalt eines Ereignisses, dem ein Feld fehlt, das sein Leser braucht, oder dessen Feld die Form nach SPEC-465
 * verletzt. Auf dem Brokerweg ist die Nachricht damit nicht lesbar (SPEC-429 Nr. 6); [field] nennt das Feld.
 */
class UnreadableEvent(val field: String) : IllegalArgumentException("Ereignisinhalt nicht lesbar: $field")
