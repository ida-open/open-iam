package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags. Ein Double ohne [Defect] erfüllt ihn; mit einem [Defect] bricht es genau die
 * Zusage, die der Name nennt, und der Fall, der sie prüft, muss rot werden (ContractViolationTest).
 */
enum class Defect {
    /** Schreibvorgänge wirken sofort; ein Abbruch von `work` nimmt sie nicht zurück. */
    NO_ROLLBACK,

    /** Ein einzelnes Lesen nach Kennung ignoriert den Mandanten. */
    IGNORES_TENANT_READ,

    /** Eine Auswahl über mehrere Datensätze ignoriert den Mandanten. */
    IGNORES_TENANT_SELECTION,

    /** Ändern oder Löschen ignoriert den Mandanten. */
    IGNORES_TENANT_WRITE,

    /** Die Versionsprüfung (`expectedVersion`, `leaseVersion`, `expected`) entfällt. */
    STALE_VERSION_ACCEPTED,

    /** `update` auf einen Schlüssel ohne Datensatz legt ihn an. */
    UPDATE_CREATES_RECORD,

    /** Ein gespeicherter Wert weicht von dem ab, der geschrieben wurde. */
    CHANGES_VALUE,

    /** Eine Sperre wird erteilt, ohne zu halten. */
    LOCK_NOT_HELD,

    /** Eine geteilte Sperre geht an einer wartenden ausschließlichen vorbei. */
    LOCK_NO_PRIORITY,

    /** Die Transaktion, die geteilt hält, stellt sich mit der erneuten geteilten Sperre hinter die wartende. */
    LOCK_NO_REENTRY,

    /** Die Sperre gilt für alle Mandanten gemeinsam. */
    LOCK_IGNORES_TENANT,

    /** `due` nennt auch Aufträge, deren `nextRunAt` in der Zukunft liegt. */
    DUE_IGNORES_NEXT_RUN,

    /** `due` übergeht `IN_PROGRESS` mit abgelaufener Lease. */
    DUE_IGNORES_LEASE,

    /** `due` beachtet `limit` nicht. */
    DUE_IGNORES_LIMIT,

    /** `due` nennt Aufträge, die eine andere Transaktion hält. */
    DUE_IGNORES_LOCKS,

    /** `due` nennt Aufträge aller Mandanten. */
    DUE_IGNORES_TENANT,

    /** Fehlende Werte stehen in der Ordnung einer Abfrage zuerst. */
    NULLS_FIRST,

    /** `to` einer Abfrage begrenzt nicht. */
    IGNORES_TO_BOUND,

    /** Text wird ohne Beachtung der Schreibweise verglichen und als Schlüssel gehalten. */
    CASE_INSENSITIVE,

    /** `append` sperrt den Kettenkopf nicht. */
    HEAD_NOT_LOCKED,

    /** Alle Ketten teilen sich Kopf und Sperre. */
    CHAIN_SHARED,

    /** Der Commit scheitert, `execute` kehrt dennoch mit dem Ergebnis zurück. */
    COMMIT_FAILURE_SWALLOWED,

    /** Bei `UNAVAILABLE` sind die Schreibvorgänge dennoch festgeschrieben. */
    COMMIT_APPLIED_ON_UNAVAILABLE,

    /** `UNAVAILABLE` wird als `CONFLICT` gemeldet. */
    COMMIT_WRONG_KIND,

    /** Der Fehler von `work` erreicht den Aufrufer in einer Hülle statt unverändert. */
    ABORT_ERROR_WRAPPED,

    /** Der Name einer Referenz gilt ohne ihren `scope`. */
    SCOPE_IGNORED,

    /** Ein einmal gelesener Wert bleibt im Zwischenspeicher. */
    VALUE_CACHED,

    /** Eine unbekannte Referenz ergibt einen leeren Wert statt einer Ausnahme. */
    EMPTY_ON_UNKNOWN,

    /** Die Meldung zu einer unbekannten Referenz nennt Werte. */
    VALUE_IN_MESSAGE,

    /** Eine nicht erreichbare Verwahrung ergibt einen leeren Wert statt einer Ausnahme. */
    EMPTY_ON_UNREACHABLE,

    /** Die Meldung bei nicht erreichbarer Verwahrung nennt den Wert der Referenz. */
    UNREACHABLE_VALUE_IN_MESSAGE,

    /** Die Uhr liefert den zuerst gelesenen Zeitpunkt weiter. */
    CLOCK_CACHED,
}
