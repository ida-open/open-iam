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

    /** `find` mit `forUpdate` sperrt den Auftrag nicht. */
    FOR_UPDATE_NOT_LOCKED,

    /** `find` mit `forUpdate` sperrt den Auftrag, liefert aber den Stand von vor dem Warten auf die Sperre. */
    FOR_UPDATE_READS_BEFORE_LOCK,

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

    /** `due` ordnet nach der Kennung statt nach `nextRunAt`. */
    DUE_ORDER_BY_JOB_ID,

    /** `due` ordnet bei Gleichstand nach der vorzeichenbehafteten statt der vorzeichenlosen Kennung. */
    DUE_TIE_BY_SIGNED_ID,

    /** `find` eines Mandantensatzes im Geltungsraum eines anderen Mandanten liefert den Satz statt eines Fehlers. */
    REGISTRY_FIND_FOREIGN_SET,

    /** `insert` im Geltungsraum eines Mandanten nimmt den Satz eines anderen. */
    REGISTRY_INSERT_FOREIGN_SET,

    /** `list` läuft auch im Geltungsraum eines Mandanten. */
    REGISTRY_LIST_IN_TENANT,

    /** `find` im Geltungsraum der Installation weist Sätze ab, statt jeden zu liefern. */
    REGISTRY_FIND_NOT_IN_INSTALLATION,

    /** `list` ordnet ohne Beachtung der Schreibweise statt nach der Bytefolge. */
    REGISTRY_LIST_CASE_INSENSITIVE,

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

    /** `find` mit Sperre liest den Satz vor dem Warten auf die Sperre und liefert diesen Stand. */
    REGISTRY_READS_BEFORE_LOCK,

    /** Ein Fehler des Geltungsraums ist eine untypisierte Ausnahme statt `ScopeViolation`. */
    REGISTRY_SCOPE_ERROR_UNTYPED,

    /** `insert` und `update` speichern die Einträge von `locks` nicht. */
    REGISTRY_DROPS_LOCKS,

    /** `ADVANCE` erhöht den Zähler nicht. */
    COUNTER_NOT_ADVANCED,

    /** Der Zähler vergleicht `expected` nicht mit dem Stand. */
    COUNTER_EXPECTED_IGNORED,

    /** `lock` sperrt den Schlüssel einer Aufzeichnung allein, wenn eine besteht. */
    COMMAND_LOCK_ONLY_EXISTING,

    /** `purge` entfernt auch Aufzeichnungen einer Prozessinstanz und eines Quellenlaufs. */
    PURGE_REMOVES_ALL_CALLERS,

    /** `purge` beachtet `limit` nicht. */
    PURGE_IGNORES_LIMIT,

    /** `purge` entfernt auch Aufzeichnungen, die nicht älter sind als die Grenze. */
    PURGE_IGNORES_AGE,

    /** `dropDigests` lässt den Digest stehen. */
    DROP_DIGESTS_NOOP,

    /** `removeByCaller` entfernt die Aufzeichnungen aller Aufrufer des Mandanten. */
    REMOVE_BY_CALLER_ALL_CALLERS,

    /** `eraseTenant` nennt die Zahl der Datensätze nicht, die es entfernt hat, sondern `limit`. */
    ERASE_COUNT_IS_LIMIT,

    /** `records` beachtet `after` nicht. */
    RECORDS_IGNORE_AFTER,

    /** `records` beachtet `limit` nicht. */
    RECORDS_IGNORE_LIMIT,

    /** `archive` nimmt den Anfang aus der Kette, statt ihn im Archiv zu halten. */
    ARCHIVE_DROPS_RECORDS,

    /** `remove` entfernt den Anfang nicht. */
    REMOVE_NOTHING,

    /** `remove` entfernt ein Ereignis mehr als den Anfang bis einschließlich `throughAuditId`. */
    REMOVE_BEYOND,

    /** Ein Speicher prüft den Mandanten bzw. Geltungsraum einer Operation nicht gegen den der Transaktion. */
    SCOPE_NOT_CHECKED,

    /** `update` nimmt im Geltungsraum eines Mandanten den Satz eines anderen. */
    REGISTRY_UPDATE_FOREIGN_SET,

    /** `ADVANCE` liefert den Stand vor der Erhöhung. */
    COUNTER_ADVANCE_RETURNS_OLD,

    /** `expected` wird mit dem Stand nach der Erhöhung verglichen. */
    COUNTER_EXPECTED_AFTER_ADVANCE,

    /** Der Mandant im Schlüssel einer Aufzeichnung gilt, auch wo er von `tenantId` abweicht. */
    COMMAND_KEY_TENANT_IGNORED,

    /** `dropDigests` lässt `macKeyId` stehen. */
    DROP_DIGESTS_KEEPS_MAC_KEY,

    /** `checkpoints` liefert die Prüfpunkte in der Reihenfolge, in der sie gespeichert wurden. */
    CHECKPOINTS_IN_SAVE_ORDER,

    /** `checkpoints` ordnet `sequence` als Text statt als Zahl. */
    CHECKPOINTS_SORTED_AS_TEXT,

    /** `saveCheckpoint` nimmt einen Prüfpunkt, dessen `tenantId` nicht zum Geltungsraum passt. */
    CHECKPOINT_TENANT_NOT_CHECKED,

    /** `archive` und `remove` übergehen ein Ereignis, das die Kette nicht führt, ohne Fehler. */
    UNKNOWN_THROUGH_ACCEPTED,

    /** `remove` setzt den Kettenkopf auf den der verbleibenden Kette. */
    REMOVE_RESETS_HEAD,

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
