package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzungen der Zusagen zur Wiederholung einer `commandId` bei Mandantenzustand, gelöschtem Objekt
 * und Aufbewahrung der Aufzeichnung (SPEC-443 Nr. 4, Nr. 5, Nr. 7; SPEC-300 Nr. 3). Wie [PseudonymDefect]: Das Double
 * bricht genau die Zusage, die der Name nennt, und der Fall, der sie prüft, muss rot werden (PseudonymViolationTest).
 */
enum class RepetitionDefect {
    /** `request` prüft den Mandantenzustand nicht. */
    REQUEST_STATE_UNCHECKED,

    /** `decide` prüft den Mandantenzustand nicht. */
    DECIDE_STATE_UNCHECKED,

    /** `read` prüft den Mandantenzustand nicht. */
    READ_STATE_UNCHECKED,

    /** `execute` prüft den Mandantenzustand nicht. */
    EXECUTE_STATE_UNCHECKED,

    /** `list` prüft den Mandantenzustand nicht. */
    LIST_STATE_UNCHECKED,

    /** `resume` prüft den Mandantenzustand nicht. */
    RESUME_STATE_UNCHECKED,

    /** Eine Wiederholung prüft den Mandantenzustand nicht; der erste Aufruf prüft ihn. */
    REPEAT_STATE_UNCHECKED,

    /** Die Wiederholung prüft den Mandantenzustand nach dem Vergleich des Inhalts. */
    REPEAT_STATE_AFTER_CONTENT,

    /** Die Wiederholung prüft den Mandantenzustand nach der Berechtigung. */
    REPEAT_STATE_AFTER_PERMISSION,

    /** Ein Mandant in `SUSPENDED` gilt als aktiv. */
    SUSPENDED_ACTIVE,

    /** Ein Mandant in `DELETION_PENDING` gilt als aktiv. */
    DELETION_PENDING_ACTIVE,

    /** Ein gelöschter Mandant endet mit `TENANT_SUSPENDED` statt `TENANT_UNKNOWN`. */
    DELETED_AS_SUSPENDED,

    /** Ein gesperrter Mandant endet mit `TENANT_UNKNOWN` statt `TENANT_SUSPENDED`. */
    SUSPENDED_WRONG_CODE,

    /** Die Sperre eines Mandanten weist die Aufrufe jedes Mandanten ab. */
    SUSPENSION_ALL_TENANTS,

    /** Die Sperre eines Mandanten verwirft die Aufzeichnungen der `commandId`. */
    SUSPENSION_DROPS_RECORDS,

    /** Ein wegen des Mandantenzustands abgewiesener Aufruf zeichnet seine `commandId` auf. */
    REFUSAL_RECORDED,

    /** Ein wegen des Mandantenzustands abgewiesenes `decide` gibt die Freigabe frei. */
    REFUSED_DECIDE_APPLIES,

    /** Ein wegen des Mandantenzustands abgewiesenes `execute` setzt die Freigabe auf `USED`. */
    REFUSED_EXECUTE_USES,

    /** Ein wegen des Mandantenzustands abgewiesenes `resume` setzt den Lauf auf `PENDING`. */
    REFUSED_RESUME_APPLIES,

    /** Ein abgewiesenes erstes `resume` ändert den Lauf und zeichnet die Kennung mit demselben Inhalt auf. */
    REFUSED_RESUME_APPLIES_AND_RECORDS,

    /** Die Lösch-Fixture lässt das Objekt stehen. */
    DELETE_KEEPS_OBJECT,

    /** Die Wiederholung von `request` prüft nach dem Löschen des Objekts, ob es noch vorhanden ist. */
    REQUEST_REPEAT_NEEDS_OBJECT,

    /** Die Wiederholung von `decide` prüft nach dem Löschen des Objekts der Freigabe, ob es noch vorhanden ist. */
    DECIDE_REPEAT_NEEDS_OBJECT,

    /** Die Wiederholung nach dem Löschen des Objekts fragt die Berechtigung nicht. */
    REPEAT_AFTER_DELETE_SKIPS_PERMISSION,

    /** Die Wiederholung von `request` nach dem Löschen des Objekts fragt das Leserecht nicht. */
    REPEAT_AFTER_DELETE_SKIPS_READ,

    /** Nach dem Löschen genügt das Leserecht an einem anderen Objekt. */
    REPEAT_AFTER_DELETE_OBJECT_LEVEL,

    /** Das Löschen eines Objekts verwirft die Aufzeichnungen, deren Inhalt seine Kennung nennt. */
    DELETE_DROPS_RECORD,

    /** Das Löschen eines Objekts entfernt den Digest der Aufzeichnungen, deren Inhalt seine Kennung nennt. */
    DELETE_DROPS_DIGEST,

    /** Die Aufzeichnung von `resume` läuft nie ab. */
    RUN_RETENTION_IGNORED,

    /** Die Aufzeichnung von `resume` gilt einen Tag statt `COMMAND_ID_RETENTION`. */
    RUN_RETENTION_TOO_SHORT,

    /** Die Aufzeichnung von `resume` gilt doppelt so lange wie `COMMAND_ID_RETENTION`. */
    RUN_RETENTION_TOO_LONG,

    /** Jede Wiederholung von `resume` beginnt die Frist der Aufzeichnung neu. */
    RUN_RETENTION_FROM_REPEAT,

    /** Die Frist aller Aufzeichnungen von `resume` beginnt mit der ersten Aufzeichnung des Doubles. */
    RUN_RETENTION_FROM_FIRST,

    /** Der erste Ablauf entfernt auch jüngere, noch gültige Aufzeichnungen. */
    RUN_RETENTION_PURGES_ALL,

    /** Die Aufzeichnung gilt bei `now == retainedUntil` bereits als abgelaufen. */
    RETENTION_EXCLUDES_EQUALITY,
}
