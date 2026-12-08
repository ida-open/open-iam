package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode

/**
 * Die Form der `commandId` an einem Driving Port: 1 bis 128 Zeichen aus `[A-Za-z0-9_.:-]`, sonst
 * `SCHEMA_VALIDATION_FAILED` (SPEC-443 Nr. 1). [valid] und [invalid] führen die Ränder der Länge und jeder Zeichenart.
 */
internal object CommandIdForm {
    const val MAX_LENGTH = 128
    private const val ALLOWED = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_.:-"

    /** Das erste und das letzte Zeichen jeder Art `A-Z`, `a-z`, `0-9` und die vier Einzelzeichen. */
    private val edges = listOf("A", "Z", "a", "z", "0", "9", "_", ".", ":", "-")

    /** Gültig: 1 Zeichen, 128 Zeichen, jedes Randzeichen allein und alle Zeichenarten in 128 Zeichen. */
    val valid: List<String> = edges + "x".repeat(MAX_LENGTH) + ALLOWED.repeat(2).take(MAX_LENGTH)

    /** Zeichen neben den Rändern der Zeichenarten, Nicht-ASCII und Steuerzeichen, je ein Zeichen allein. */
    private val foreignCharacters = listOf(
        " ", "/", ";", "@", "[", "`", "{", ",", "^", "\\", "]", "ä", "é", "٣", "ß", "−", "\t", "\n", "\u0000",
    )

    /** Ungültig: leer, 129 Zeichen, ein fremdes Zeichen allein, am Anfang, in der Mitte und am Ende von 128 Zeichen. */
    val invalid: List<String> = buildList {
        add("")
        add("x".repeat(MAX_LENGTH + 1))
        addAll(foreignCharacters)
        for (foreign in foreignCharacters) {
            add(foreign + "x".repeat(MAX_LENGTH - 1))
            add("x".repeat(MAX_LENGTH / 2) + foreign + "x".repeat(MAX_LENGTH / 2 - 1))
            add("x".repeat(MAX_LENGTH - 1) + foreign)
        }
        add("ok\n")
        add("ok\r\n")
    }

    /** Bezeichnet die Kennung für eine Meldung: Länge und Anfang, Steuerzeichen als Code. */
    fun describe(commandId: String): String {
        val start = commandId.take(4).map { if (it.code < ' '.code) "<${it.code}>" else it.toString() }
        return "Länge ${commandId.length}, Anfang '${start.joinToString("")}'"
    }

    /** Die Formprüfung geht der fachlichen Berechtigung vor (SPEC-484 Nr. 8). */
    fun checkBeforePermission(what: String, allowed: (String) -> Unit, denied: (String) -> Unit) {
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "$what mit Formfehler und Berechtigung") {
            allowed("invalid id")
        }
        expectCode(ErrorCode.ACCESS_DENIED, "$what ohne Berechtigung bei gültiger Kennung") { denied("valid-id") }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "$what mit Formfehler und ohne Berechtigung") {
            denied("invalid id")
        }
    }

    /** Jede gültige Kennung gelingt mit [accept], jede ungültige endet in [refuse] mit `SCHEMA_VALIDATION_FAILED`. */
    fun check(what: String, accept: (String) -> Unit, refuse: (String) -> Unit) {
        for (commandId in invalid) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "$what mit der commandId (${describe(commandId)})") {
                refuse(commandId)
            }
        }
        valid.forEach(accept)
    }
}
