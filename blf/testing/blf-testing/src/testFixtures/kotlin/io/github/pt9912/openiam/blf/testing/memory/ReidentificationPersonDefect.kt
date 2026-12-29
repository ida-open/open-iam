package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung der Zusagen von `ReidentificationPort` zu Person und genannter Identität (SPEC-348 Nr. 4 und
 * Nr. 5, SPEC-346 Nr. 3). Wie [PseudonymDefect]: Das Double bricht genau die Zusage, die der Name nennt, und der Fall,
 * der sie prüft, muss rot werden (PseudonymViolationTest).
 */
enum class ReidentificationPersonDefect {
    /** Die Freigabe prüft allein den Principal, nicht die Person. */
    PERSON_UNCHECKED,

    /** Die Freigabe vergleicht Personen schon vor der Einbindung. */
    PERSON_CHECKED_UNBOUND,

    /** Die Freigabe vergleicht Identitäten, nicht ihre Personen. */
    PERSON_BY_IDENTITY,

    /** Die Personen des Anfordernden lassen die beim Anfordern festgehaltene aus. */
    PERSON_NOT_RECORDED,

    /** Die Personen des Anfordernden lassen die heutige Person der festgehaltenen Identität aus. */
    PERSON_NO_IDENTITY_TODAY,

    /** Die Personen des Anfordernden lassen die heutige Person der heutigen Zuordnung aus. */
    PERSON_NO_PRINCIPAL_TODAY,

    /** Zwei Principals mit je einer Zuordnung sind dieselbe Person, gleich welche. */
    PERSON_ANY_ASSIGNED_DENIED,

    /** Dieselbe Person endet mit `ACCESS_DENIED`. */
    PERSON_WRONG_CODE,

    /** Die Person wird vor der Bedingung entscheidender Handlungen verglichen. */
    PERSON_BEFORE_CONDITION,

    /** Der Stand des Handelnden trägt nur Aussteller und `principalId`. */
    ACTOR_RECORD_PLAIN,

    /** Der Stand des Handelnden nennt die Kennung der Identität als Person. */
    ACTOR_PERSON_IS_IDENTITY,

    /** Eine genannte Identität wird nie geprüft. */
    MISMATCH_UNCHECKED,

    /** `request` prüft die genannte Identität nicht. */
    MISMATCH_REQUEST_UNCHECKED,

    /** `read` prüft die genannte Identität nicht. */
    MISMATCH_READ_UNCHECKED,

    /** `decide` prüft die genannte Identität nicht. */
    MISMATCH_DECIDE_UNCHECKED,

    /** `execute` prüft die genannte Identität nicht. */
    MISMATCH_EXECUTE_UNCHECKED,

    /** Ohne eingebundene Identitätsverwaltung gilt jede genannte Identität. */
    MISMATCH_UNBOUND_ACCEPTED,

    /** Ein Principal ohne Zuordnung darf jede Identität nennen. */
    MISMATCH_NO_ROW_ACCEPTED,

    /** Eine Identität derselben Person wie die der Zuordnung gilt als die zugeordnete. */
    MISMATCH_BY_PERSON,

    /** Auch die genannte, zugeordnete Identität wird abgewiesen. */
    MISMATCH_REJECTS_ASSIGNED,

    /** Der fehlende bzw. inaktive Identitätsdatensatz wird vor der genannten Kennung geprüft. */
    ABSENT_BEFORE_NAMED,
    INACTIVE_BEFORE_NAMED,

    /** Der Zustand der fehlenden bzw. inaktiven Identität wird im Autorisierungsschritt übergangen. */
    ABSENT_STATUS_UNCHECKED,
    INACTIVE_STATUS_UNCHECKED,

    /** Die Operation erreicht Berechtigungs- und Formprüfung auch ohne Mandantenkontext. */
    MISSING_TENANT_LATE,

    /** Liest bei fehlendem Mandanten eine Principal-Zuordnung und weist danach mit dem regulären Code ab. */
    LOOKUP_BEFORE_MISSING_TENANT,

    /** Die Abweisung endet mit `ACCESS_DENIED`. */
    MISMATCH_WRONG_CODE,

    /** Die Berechtigung geht der Auflösung der Identität vor. */
    MISMATCH_AFTER_PERMISSION,

    /** Die Auflösung der Identität geht `NOT_INITIALIZED` vor. */
    MISMATCH_BEFORE_READY,

    /** `read` prüft die Berechtigung vor der Auflösung der Identität. */
    MISMATCH_READ_AFTER_PERMISSION,

    /** `execute` prüft die Berechtigung vor der Auflösung der Identität. */
    MISMATCH_EXECUTE_AFTER_PERMISSION,

    /** `read` löst die Identität vor `NOT_INITIALIZED` auf. */
    MISMATCH_READ_BEFORE_READY,

    /** `execute` löst die Identität vor `NOT_INITIALIZED` auf. */
    MISMATCH_EXECUTE_BEFORE_READY,

    /** Eine abgewiesene `request` zeichnet ihre `commandId` auf. */
    MISMATCH_REQUEST_RECORDED,

    /** Eine abgewiesene `decide` gibt die Freigabe frei. */
    MISMATCH_DECIDE_APPLIES,

    /** Ein abgewiesenes `execute` setzt die Freigabe auf `USED`. */
    MISMATCH_EXECUTE_USES,
}
