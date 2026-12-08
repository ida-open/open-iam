package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags der Ports von Audit-Prüfpunkten und Ausstellern. Ein Double ohne [AuditDefect]
 * erfüllt ihn; mit einem bricht es genau die Zusage, die der Name nennt, und der Fall, der sie prüft, muss rot werden
 * (AuditViolationTest).
 */
enum class AuditDefect {
    /** `keys` nennt die Schlüssel aller Geltungsräume. */
    KEYS_IGNORE_SCOPE,

    /** `sign` nimmt den ersten Schlüssel der `keyId`, gleich in welchem Geltungsraum. */
    SIGN_IGNORES_SCOPE,

    /** `keys` liefert bei nicht erreichbarer Schlüsselverwaltung eine leere Liste. */
    KEYS_EMPTY_ON_UNREACHABLE,

    /** `sign` liefert bei nicht erreichbarer Schlüsselverwaltung eine leere Signatur. */
    SIGN_SILENT_ON_UNREACHABLE,

    /** `keys` des Mandanten endet bei ausgefallener Verwahrung mit `Error`. */
    TENANT_KEYS_ERROR_ON_UNREACHABLE,

    /** `keys` der Installation endet bei ausgefallener Verwahrung mit `Error`. */
    INSTALLATION_KEYS_ERROR_ON_UNREACHABLE,

    /** `sign` des Mandanten endet bei ausgefallener Verwahrung mit `Error`. */
    TENANT_SIGN_ERROR_ON_UNREACHABLE,

    /** `sign` der Installation endet bei ausgefallener Verwahrung mit `Error`. */
    INSTALLATION_SIGN_ERROR_ON_UNREACHABLE,

    /** `sign` liefert für einen unbekannten Schlüssel eine leere Signatur. */
    SIGN_UNKNOWN_KEY_EMPTY,

    /** `sign` signiert andere Daten als die übergebenen. */
    SIGN_OTHER_DATA,

    /** `keys` lässt abgelaufene, widerrufene und kompromittierte Schlüssel aus. */
    KEYS_DROP_INACTIVE,

    /** `keys` nennt `revokedAt` und `compromisedFrom` nicht. */
    KEYS_DROP_STATE_TIMES,

    /** `keys` nennt `revokedAt` als `compromisedFrom` und umgekehrt. */
    KEYS_SWAP_REVOKED_COMPROMISED,

    /** `keys` nennt `validUntil` nicht. */
    KEYS_DROP_VALID_UNTIL,

    /** `keys` nennt `validFrom` nicht. */
    KEYS_DROP_VALID_FROM,

    /** `keys` nennt bei einem Schlüssel eines Mandanten keine `tenantId`. */
    KEYS_TENANT_ID_MISSING,

    /** `keys` nennt bei einem Schlüssel der Installation eine `tenantId`. */
    KEYS_INSTALLATION_TENANT_ID_SET,

    /** `keys` nennt je Schlüssel das jeweils andere Verfahren. */
    KEYS_WRONG_ALGORITHM,

    /** Gleiche `keyId` bedeutet in jedem Geltungsraum dasselbe Schlüsselpaar. */
    KEY_SHARED_ACROSS_SCOPES,

    /** `sign` weist leere Daten ab. */
    SIGN_EMPTY_DATA,

    /** `keys` wirft für einen Geltungsraum ohne angelegten Schlüssel. */
    KEYS_THROW_WITHOUT_KEYS,

    /** `sign` mit einem Schlüssel `ECDSA_P256` der Installation signiert mit einem fremden Schlüssel. */
    SIGN_INSTALLATION_ECDSA_FOREIGN,

    /** `sign` liefert für ECDSA der Installation das Format aus zwei festen Ganzzahlen. */
    SIGN_INSTALLATION_ECDSA_RAW,

    /** Der öffentliche ECDSA-Schlüssel der Installation hat eine ungültige SPKI-Kodierung. */
    KEY_INSTALLATION_INVALID_SPKI,

    /** Der öffentliche ECDSA-Schlüssel der Installation bezeichnet P-384. */
    KEY_INSTALLATION_WRONG_CURVE,

    /** Die Abweisung eines fremden Schlüssels unterscheidet ihn von einer unbekannten Kennung. */
    SIGN_DISTINGUISHES_FOREIGN,

    /** Beobachteter Laufzeitfehler statt der neutralen Abweisung eines fehlenden Schlüssels. */
    SIGN_UNKNOWN_KEY_ERROR,
}
