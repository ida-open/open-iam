package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags. Ein Double ohne [Defect] erfüllt ihn; mit einem [Defect] bricht es genau die
 * Zusage, die der Name nennt, und der Fall, der sie prüft, muss rot werden (ContractViolationTest).
 */
enum class Defect {
    STAND_CAUSE_CONSERVATIVE_READ,
    STAND_CAUSE_REFUSES_INSTALLATION,
    STAND_CAUSE_IGNORES_VERSION,
    STAND_CAUSE_ALL_ACTORS_CONFIRM,
    /** Neutrale Verzeichnis- und Layoutwerte der reinen Testkit-Sensorprobe. */
    MANIFEST_NEUTRAL_VALUES,
    /** Ignoriert eine offene Schreibbindung beim Austragen. */
    MODULE_USE_IGNORED,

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

    /** Ein Argument mit eigenem Mandanten (Eintrag des Löschprotokolls, Relation) darf von `tenantId` abweichen. */
    ARGUMENT_TENANT_IGNORED,

    /** `insert` prüft die Eindeutigkeit nicht. */
    UNIQUE_NOT_ENFORCED_ON_INSERT,

    /** `update` prüft die Eindeutigkeit nicht. */
    UNIQUE_NOT_ENFORCED_ON_UPDATE,

    /** Die Eindeutigkeit der Gleichheitsformen eines Attributs wird nicht geprüft. */
    FORM_UNIQUE_NOT_ENFORCED,

    /** Die Eindeutigkeit gilt über alle Mandanten statt je Mandant. */
    UNIQUE_ACROSS_TENANTS,

    /** Die Verletzung der Eindeutigkeit nennt den Wert, der sie auslöst. */
    UNIQUE_VIOLATION_LEAKS_VALUE,

    /** `update` schreibt keinen Eintrag der Historie. */
    HISTORY_NOT_WRITTEN_ON_UPDATE,

    /** `update` lässt allein die jüngste Version in der Historie. */
    HISTORY_KEEPS_LATEST_ONLY,

    /** `insert` und `update` schreiben keine Gleichheitsformen. */
    FORMS_DROPPED,

    /** `update` fügt die genannten Gleichheitsformen zu den alten, statt sie zu ersetzen. */
    FORMS_KEEP_OLD,

    /** `update` entfernt die Gleichheitsformen der Attribute, die es nicht nennt. */
    FORMS_CLEARED_BY_UNMENTIONED,

    /** `insert` und `update` legen keine Form je Wert ab. */
    VALUE_FORMS_DROPPED,

    /** Jede Form steht unter sich selbst statt unter der Form des Objektzustands. */
    VALUE_FORMS_UNDER_OWN_FORM,

    /** Ein neuer Wert entfernt die Formen der früheren Werte. */
    VALUE_FORMS_EARLIER_REMOVED,

    /** Derselbe Wert erneut ersetzt die unter ihm abgelegten Formen, statt sie zu ergänzen. */
    VALUE_FORMS_SAME_VALUE_REPLACED,

    /** Derselbe Wert erneut ergänzt keine Form; allein seine erste Mutation legt ab. */
    VALUE_FORMS_FIRST_MUTATION_ONLY,

    /** Eine leere Liste entfernt auch die Formen je Wert. */
    VALUE_FORMS_CLEARED_BY_EMPTY,

    /** `delete` prüft die Version nicht. */
    DELETE_STALE_VERSION_ACCEPTED,

    /** `delete` meldet `true` und entfernt nichts. */
    DELETE_NOTHING,

    /** `delete` lässt die Historie stehen. */
    DELETE_KEEPS_HISTORY,

    /** `delete` lässt die Gleichheitsformen stehen. */
    DELETE_KEEPS_FORMS,

    /** `insert` bemerkt Formen ohne Form im Objektzustand erst nach dem Schreiben des Objekts. */
    VALUE_FORMS_CHECKED_LATE,

    /** `update` bemerkt Formen ohne Form im Objektzustand erst nach dem Versionsvergleich. */
    VALUE_FORMS_CHECKED_AFTER_VERSION,

    /** `delete` lässt die Formen je Wert stehen. */
    DELETE_KEEPS_VALUE_FORMS,

    /** `delete` löscht ein Objekt mit eingehender Relation. */
    REFERENCED_DELETE_ALLOWED,
    SOURCE_REFERENCED_DELETE_ALLOWED,

    /** `page` und `pageByValue` ordnen nach der vorzeichenbehafteten statt der vorzeichenlosen Kennung. */
    PAGE_ORDER_SIGNED,

    /** Eine Seite beginnt bei `after` statt dahinter. */
    PAGE_AFTER_INCLUSIVE,

    /** Eine Seite beachtet `limit` nicht. */
    PAGE_IGNORES_LIMIT,

    /** `page` beachtet `after` nicht. */
    PAGE_IGNORES_AFTER,

    /** `pageByValue` beachtet `after` nicht. */
    PAGE_BY_VALUE_IGNORES_AFTER,

    /** `pageByValue` nennt ein Objekt je gefundener Form. */
    PAGE_BY_VALUE_DUPLICATES,

    /** `pageByValue` mit `FORM_TABLE` sucht in der Spalte des Attributs. */
    FORM_TABLE_SEARCHES_COLUMN,

    /** `pageByValue` mit `COLUMN` sucht in der Formtabelle. */
    COLUMN_SEARCHES_FORM_TABLE,

    /** `removeForms` beachtet `limit` nicht. */
    REMOVE_FORMS_IGNORES_LIMIT,

    /** `removeForms` entfernt die Formen jedes Schlüssels. */
    REMOVE_FORMS_ALL_KEYS,

    /** `removeForms` lässt die Formen je Wert stehen und zählt sie nicht. */
    REMOVE_FORMS_SKIPS_VALUES,

    /** `removeForms` wendet `limit` je Ablage an statt auf beide zusammen. */
    REMOVE_FORMS_LIMIT_PER_STORE,

    /** `removeForms` wählt die Formen je Wert nach dem Schlüssel der Ablageform statt nach ihrem eigenen. */
    REMOVE_FORMS_BY_VALUE_FORM,

    /** `removeForms` nennt `limit` statt der Zahl der entfernten Formen. */
    REMOVE_FORMS_COUNT_IS_LIMIT,

    /** `recordDeletion` führt das Löschprotokoll, aber keinen ausstehenden Eintrag. */
    DELETION_NOT_PENDING,

    /** `pendingDeletions` nennt die jüngsten zuerst. */
    PENDING_NEWEST_FIRST,

    /** `pendingDeletions` beachtet `limit` nicht. */
    PENDING_IGNORES_LIMIT,

    /** `confirmArchived` lässt den ausstehenden Eintrag stehen. */
    CONFIRM_KEEPS_PENDING,

    /** `confirmArchived` entfernt jeden ausstehenden Eintrag des Mandanten. */
    CONFIRM_REMOVES_ALL,

    /** `eraseTenant` beachtet `limit` nicht. */
    ERASE_IGNORES_LIMIT,

    /** `eraseTenant` lässt die Historie stehen. */
    ERASE_KEEPS_HISTORY,

    /** `eraseTenant` lässt die Gleichheitsformen stehen. */
    ERASE_KEEPS_FORMS,

    /** `eraseTenant` lässt die Formen je Wert stehen. */
    ERASE_KEEPS_VALUE_FORMS,

    /** `eraseTenant` entfernt auch die ausstehenden Einträge des Löschprotokolls. */
    ERASE_REMOVES_PENDING,

    /** `eraseTenant` entfernt auch das Löschprotokoll; ein bestätigter Eintrag wird danach erneut ausstehend. */
    ERASE_REMOVES_LOG,

    /** `eraseTenant` nennt die Zahl der entfernten Versionen statt der der Objekte. */
    ERASE_COUNTS_VERSIONS,

    /** `eraseTenant` nennt die Zahl der entfernten Gleichheitsformen statt der der Objekte. */
    ERASE_COUNTS_FORMS,

    /** `versions` nennt die jüngste Version zuerst. */
    VERSIONS_NEWEST_FIRST,

    /** `versions` beachtet den Typ nicht. */
    VERSIONS_IGNORE_TYPE,

    /** `pageByValue` mit `FORM_TABLE` nennt bei einer `PseudonymizedValue` keine Form. */
    FORM_TABLE_IGNORES_PSEUDONYMIZED,

    /** `page` mit einem `after`, das kein Objekt trägt, liefert die leere Seite. */
    PAGE_AFTER_NEEDS_OBJECT,

    /** `pendingDeletions` ordnet bei gleichem `deletedAt` absteigend nach `objectId`. */
    PENDING_TIE_REVERSED,

    /** `pendingDeletions` ordnet bei gleichem `deletedAt` nach `objectId` mit Vorzeichen. */
    PENDING_TIE_SIGNED,

    /** `recordDeletion` eines geführten Eintrags ersetzt den ausstehenden Eintrag und damit `deletedAt`. */
    DELETION_RERECORD_OVERWRITES,

    /** `recordDeletion` eines bestätigten Eintrags macht ihn erneut ausstehend. */
    DELETION_REPENDS_CONFIRMED,

    /** `insert` einer Relation verlangt kein Ziel im Mandanten. */
    TARGET_NOT_REQUIRED,
    SOURCE_NOT_REQUIRED,

    /** `insert` einer Relation nimmt ein Ziel, das nur ein anderer Mandant trägt. */
    TARGET_IN_ANY_TENANT,

    /** `insert` einer Relation prüft `max` 1 nicht. */
    MAX_ONE_NOT_ENFORCED,

    /** `between` beachtet das Ziel nicht und nennt die erste Relation der Quelle. */
    BETWEEN_IGNORES_TARGET,

    /** `between` beachtet die Quelle nicht und nennt die erste Relation zum Ziel. */
    BETWEEN_IGNORES_SOURCE,

    /** `pageByValue` mit `COLUMN` vergleicht den Wert jedes Attributs, nicht den des genannten. */
    COLUMN_IGNORES_ATTRIBUTE,

    /** `byTarget` beachtet `after` nicht. */
    BY_TARGET_IGNORES_AFTER,

    /** `bySource` beachtet `after` nicht. */
    BY_SOURCE_IGNORES_AFTER,
    RELATION_AFTER_NEEDS_ENTRY,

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

    /** Eine Wiederholung legt eine zweite Zeile für dieselbe Ursache an. */
    JOB_REPLAY_DUPLICATES,

    /** Eine Einfügung überschreibt einen Auftrag mit derselben Jobkennung und anderer Ursache. */
    JOB_ID_OVERWRITES_CAUSE,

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
    CHAIN_IDS_SKIP_CHECKPOINTS,
    RECORDS_IGNORE_AFTER,

    /** `records` liest beim unbekannten Cursor vom Anfang der Kette. */
    RECORDS_UNKNOWN_CURSOR_STARTS_OVER,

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

    /** Eine Verletzung oder ein Fehler der Datenhaltung bricht die Transaktion nicht ab; sie arbeitet weiter. */
    ABORT_NOT_KEPT,

    /** Bei `UNAVAILABLE` sind die Schreibvorgänge dennoch festgeschrieben. */
    COMMIT_APPLIED_ON_UNAVAILABLE,

    /** `UNAVAILABLE` wird als `CONFLICT` gemeldet. */
    COMMIT_WRONG_KIND,

    /** Der Fehler von `work` erreicht den Aufrufer in einer Hülle statt unverändert. */
    ABORT_ERROR_WRAPPED,

    /** `execute` führt `work` der Installation in einem eigenen Faden aus und wartet auf ihn. */
    WORK_IN_OTHER_THREAD,

    /** `execute` führt `work` eines Mandanten in einem eigenen Faden aus und wartet auf ihn. */
    TENANT_WORK_IN_OTHER_THREAD,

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

    /** `resolve` wirft bei Ausfall einen `Error`, dessen Meldung den Wert enthält. */
    SECRET_ERROR_ON_UNREACHABLE,

    /** Die Uhr liefert den zuerst gelesenen Zeitpunkt weiter. */
    CLOCK_CACHED,

    /** `markHandled` wirkt auf die älteste Zeile des Mandanten, gleich welche `eventId` es nennt. */
    OUTBOX_MARK_HANDLED_FIRST_ROW,

    /** `markSent` wirkt auf die älteste Zeile des Mandanten, gleich welche `eventId` es nennt. */
    OUTBOX_MARK_SENT_FIRST_ROW,

    /** `unhandled` beachtet `limit` nicht. */
    OUTBOX_UNHANDLED_IGNORES_LIMIT,

    /** `markHandled` meldet beim zweiten Aufruf `true`. */
    OUTBOX_HANDLED_AGAIN_TRUE,

    /** `markHandled` setzt `handledAt` beim zweiten Aufruf neu und meldet `false`. */
    OUTBOX_HANDLED_AGAIN_OVERWRITES,

    /** `markSent` meldet beim zweiten Aufruf `true`. */
    OUTBOX_SENT_AGAIN_TRUE,

    /** `markSent` setzt `sentAt` beim zweiten Aufruf neu und meldet `false`. */
    OUTBOX_SENT_AGAIN_OVERWRITES,

    /** `markSent` lässt den Nutzinhalt der Zeile stehen. */
    OUTBOX_SENT_KEEPS_CONTENT,

    /** `markSent` lässt `headers` der Zeile stehen. */
    OUTBOX_SENT_KEEPS_HEADERS,

    /** `markSent` lässt `traceContext` der Zeile stehen. */
    OUTBOX_SENT_KEEPS_TRACE_CONTEXT,

    /** `markSent` entfernt auch den Prüfwert der Zeile. */
    OUTBOX_SENT_DROPS_DIGEST,

    /** `markSent` entfernt auch die `causes` der Zeile. */
    OUTBOX_SENT_DROPS_CAUSES,

    /** `trace` liefert für eine Zeile ohne gültiges `CauseSet` keinen Eintrag. */
    OUTBOX_TRACE_NULL_WITHOUT_CAUSES,

    /** `unhandled` führt auch Zeilen mit `sentAt`. */
    OUTBOX_UNHANDLED_IGNORES_SENT,

    /** `unhandled` führt auch Zeilen mit `handledAt`. */
    OUTBOX_UNHANDLED_IGNORES_HANDLED,

    /** `unsent` führt allein Zeilen ohne `handledAt`. */
    OUTBOX_UNSENT_SKIPS_HANDLED,

    /** `unsent` lässt `handledAt` der Zeilen weg. */
    OUTBOX_UNSENT_DROPS_HANDLED_AT,

    /** `unsent` und `unhandled` nennen die jüngsten Zeilen zuerst. */
    OUTBOX_UNSENT_NEWEST_FIRST,

    /** `unsent` beginnt mit `after` hinter dem Zeitpunkt der Stelle und übergeht Zeilen mit gleichem `occurredAt`. */
    OUTBOX_UNSENT_AFTER_BY_TIME,

    /** `purgeSent` entfernt auch Zeilen ohne `sentAt`. */
    OUTBOX_PURGE_REMOVES_UNSENT,

    /** `purgeSent` nennt `limit` statt der Zahl der entfernten Zeilen. */
    PURGE_COUNT_IS_LIMIT,

    /** `list` beachtet `status` nicht. */
    LIST_IGNORES_STATUS,

    /** `list` beachtet `objectId` nicht. */
    LIST_IGNORES_OBJECT,

    /** `countPending` zählt Aufträge jedes Zustands. */
    COUNT_PENDING_COUNTS_ALL,

    /** `countQuarantined` zählt Aufträge jedes Zustands. */
    COUNT_QUARANTINED_COUNTS_ALL,

    /** `countPending` zählt alle Stände der Regeln unter einem. */
    COUNT_PENDING_MERGES_RULE_VERSIONS,

    /** `countQuarantined` zählt alle Stände der Regeln unter einem. */
    COUNT_QUARANTINED_MERGES_RULE_VERSIONS,

    /** `unfinished` nennt Aufträge aller Objekte des Mandanten. */
    UNFINISHED_IGNORES_OBJECTS,

    /** `unfinished` nennt auch abgeschlossene Aufträge. */
    UNFINISHED_INCLUDES_COMPLETED,

    /** `unfinished` übergeht Aufträge in `QUARANTINED`. */
    UNFINISHED_EXCLUDES_QUARANTINED,

    /** `unfinished` beachtet allein die erste der genannten Kennungen. */
    UNFINISHED_FIRST_OBJECT_ONLY,

    /** `openCauses` beachtet allein die erste der genannten Kennungen. */
    OPEN_CAUSES_FIRST_OBJECT_ONLY,

    /** `openCauses` nennt die Einträge aller Objekte des Mandanten. */
    OPEN_CAUSES_IGNORES_OBJECTS,

    /** `removeOpenCauses` entfernt die Einträge aller Objekte des Mandanten. */
    REMOVE_OPEN_CAUSES_ALL_OBJECTS,

    /** `unattachedCauses` nennt auch Einträge mit `jobs`. */
    UNATTACHED_INCLUDES_ATTACHED,

    /** `unattachedCauses` beachtet `after` nicht. */
    UNATTACHED_IGNORES_AFTER,

    /** `unattachedCauses` beginnt bei `after` statt dahinter. */
    UNATTACHED_AFTER_INCLUSIVE,

    /** `unattachedCauses` beachtet `limit` nicht. */
    UNATTACHED_IGNORES_LIMIT,

    /** `blocks` beachtet `after` nicht. */
    BLOCKS_IGNORES_AFTER,

    /** `blocks` beginnt bei `after` statt dahinter. */
    BLOCKS_AFTER_INCLUSIVE,

    /** `blocks` beachtet `limit` nicht. */
    BLOCKS_IGNORES_LIMIT,

    /** Der Schlüssel eines Aktivierungsauftrags führt die `packageId` nicht. */
    ACTIVATION_KEY_WITHOUT_PACKAGE,

    /** `updateActivation` prüft die `version` nicht. */
    ACTIVATION_STALE_ACCEPTED,

    /** `putBlock` prüft `expectedVersion` nicht. */
    BLOCK_PUT_STALE_ACCEPTED,

    /** `removeBlock` prüft `expectedVersion` nicht. */
    BLOCK_REMOVE_STALE_ACCEPTED,

    /** `completeJob` entfernt den Auftrag allein aus dem ersten Eintrag, der ihn führt. */
    COMPLETE_JOB_FIRST_ENTRY_ONLY,

    /** `completeJob` lässt einen Eintrag mit leerer Liste stehen. */
    COMPLETE_JOB_KEEPS_EMPTY_ENTRY,

    /** `completeJob` entfernt auch die übrigen Aufträge aus dem Eintrag. */
    COMPLETE_JOB_REMOVES_OTHER_JOBS,

    /** `attachJobs` setzt `jobs` an den Einträgen jeder Änderung des Mandanten. */
    ATTACH_IGNORES_CHANGE,

    /** `attachJobs` ersetzt `jobs`, auch wo es schon gesetzt ist. */
    ATTACH_OVERWRITES,

    /** `attachJobs` mit leerer Liste lässt den Eintrag stehen. */
    ATTACH_EMPTY_KEEPS_ENTRY,

    /** `insertActivation` ersetzt den Auftrag, den `(packageId, sequence, typeId)` schon führt. */
    ACTIVATION_DUPLICATE_OVERWRITES,

    /** `updateActivation` ändert die Aufträge aller Typen derselben `(packageId, sequence)`. */
    ACTIVATION_UPDATE_IGNORES_TYPE,

    /** `openActivations` nennt auch abgeschlossene Aufträge. */
    ACTIVATIONS_INCLUDE_COMPLETED,

    /** `findBlock` nennt den ersten Vermerk des Objekts, gleich welches Attribut. */
    BLOCK_FIND_IGNORES_ATTRIBUTE,

    /** `blocksOf` nennt die Vermerke aller Objekte des Mandanten. */
    BLOCKS_OF_IGNORES_OBJECT,

    /** `removeBlock` entfernt den ersten Vermerk des Objekts, gleich welches Attribut. */
    BLOCK_REMOVE_IGNORES_ATTRIBUTE,

    /** `unfinished` übergeht Aufträge in `IN_PROGRESS`. */
    UNFINISHED_EXCLUDES_IN_PROGRESS,

    /** `findBlock` nennt den ersten Vermerk mit dem Attribut, gleich welches Objekt. */
    BLOCK_FIND_IGNORES_OBJECT,

    /** `removeBlock` entfernt den ersten Vermerk mit dem Attribut, gleich welches Objekt. */
    BLOCK_REMOVE_IGNORES_OBJECT,

    /** `trace` nennt die älteste Zeile des Mandanten, gleich welche `eventId` es nennt. */
    OUTBOX_TRACE_IGNORES_EVENT,

    /** `updateActivation` ändert den ersten Auftrag desselben Typs, gleich welche `sequence` er trägt. */
    ACTIVATION_UPDATE_IGNORES_SEQUENCE,

    /** `eraseTenant` des Neuberechnungsspeichers entfernt allein Aufträge und lässt die übrigen Arten stehen. */
    ERASE_KEEPS_SIDE_RECORDS,

    /** `purgeSent` entfernt eine Zeile mit `sentAt` gleich `sentUntil` nicht. */
    OUTBOX_PURGE_EXCLUSIVE,

    /** `markHandled` und `markSent` einer unbekannten `eventId` enden mit einer Ausnahme. */
    OUTBOX_MARK_UNKNOWN_THROWS,

    /** `countPending` zählt auch Aufträge in `IN_PROGRESS`. */
    COUNT_PENDING_COUNTS_IN_PROGRESS,

    /** `unfinished` nennt auch verworfene Aufträge. */
    UNFINISHED_INCLUDES_DISCARDED,

    /** `list` ohne `status` übergeht Aufträge in `COMPLETED` und `DISCARDED`. */
    LIST_HIDES_FINISHED,

    /** `completeJob` setzt den Auftrag auf `COMPLETED`. */
    COMPLETE_JOB_SETS_COMPLETED,

    /** `completeJob` entfernt den Auftrag selbst. */
    COMPLETE_JOB_REMOVES_JOB,

    /** `eraseTenant` zählt die Kennungen in `jobs` und `inputs` mit. */
    ERASE_COUNTS_NESTED,

    /** `eraseTenant` zählt die Einträge in `jobs` eines Vermerks mit. */
    ERASE_COUNTS_BLOCK_JOBS,

    /** `eraseTenant` leert `jobs` und `inputs`, statt den Datensatz zu entfernen. */
    ERASE_LEAVES_HALF,

    /** Ein Text im Schlüssel ordnet nach UTF-16 statt nach der Bytefolge in UTF-8. */
    KEY_TEXT_ORDER_UTF16,

    /** Ein fehlendes Feld im Schlüssel steht hinter jedem Wert. */
    KEY_MISSING_LAST,

    /** `addOpenCause` ersetzt einen Eintrag, den der Speicher führt. */
    ADD_OPEN_CAUSE_OVERWRITES,

    /** `unattachedCauses` mit einem `after`, das nichts mehr trägt, liefert die leere Seite. */
    UNATTACHED_AFTER_NEEDS_ENTRY,

    /** `blocks` mit einem `after`, das nichts mehr trägt, liefert die leere Seite. */
    BLOCKS_AFTER_NEEDS_ENTRY,

    /** `putBlock` ohne `expectedVersion` ersetzt einen bestehenden Vermerk. */
    BLOCK_PUT_NULL_OVERWRITES,

    /** `putBlock` mit `expectedVersion` legt einen fehlenden Vermerk an. */
    BLOCK_PUT_EXPECTED_CREATES,

    /** `putBlock` ersetzt die `inputs` eines bestehenden Vermerks nicht. */
    BLOCK_PUT_KEEPS_INPUTS,

    /** `putPortableBlock` speichert einen Ausgangswert außerhalb von `TypedValue` als abwesend. */
    BLOCK_PORTABLE_DROPS_FORM,

    /** Der skalare Zugang liefert einen Vermerk mit einem Ausgangswert außerhalb von `TypedValue` ohne Ausgangswert. */
    BLOCK_SCALAR_HIDES_FORM,

    /** Ein Vermerk wird ohne seine `jobs` gespeichert. */
    BLOCK_DROPS_JOBS,

    /** Die `causes` der Einträge in `jobs` eines Vermerks sind vertauscht gespeichert. */
    BLOCK_SWAPS_JOB_CAUSES,

    /** Der Schlüssel eines offenen Eintrags führt die `changeId` nicht. */
    OPEN_CAUSE_KEY_WITHOUT_CHANGE,

    /** Der Schlüssel eines offenen Eintrags führt die `objectId` nicht. */
    OPEN_CAUSE_KEY_WITHOUT_OBJECT,

    /** Der Schlüssel eines offenen Eintrags führt die `attributeId` nicht. */
    OPEN_CAUSE_KEY_WITHOUT_ATTRIBUTE,

    /** Der Schlüssel eines offenen Eintrags führt die `relationTypeId` nicht. */
    OPEN_CAUSE_KEY_WITHOUT_RELATION,

    /** Der Schlüssel eines offenen Eintrags führt die `targetId` nicht. */
    OPEN_CAUSE_KEY_WITHOUT_TARGET,

    /** `insert` mit belegtem Primärschlüssel überschreibt den Datensatz, statt eine `RecordViolation` zu melden. */
    RECORD_PK_NOT_ENFORCED,

    /** `insert` und `insertIfAbsent` prüfen den eindeutigen Index nicht. */
    RECORD_UNIQUE_NOT_ENFORCED_ON_INSERT,

    /** `update` prüft den eindeutigen Index nicht. */
    RECORD_UNIQUE_NOT_ENFORCED_ON_UPDATE,

    /** Zwei Datensätze ohne Wert kollidieren im eindeutigen Index. */
    RECORD_UNIQUE_NULLS_COLLIDE,

    /** `update`, das den Wert des eindeutigen Index unverändert setzt, kollidiert mit dem eigenen Datensatz. */
    RECORD_UNIQUE_COLLIDES_WITH_SELF,

    /** Der eindeutige Index vergleicht Texte ohne Unterschied der Schreibweise. */
    RECORD_UNIQUE_CASE_INSENSITIVE,

    /** Die Verletzung des eindeutigen Index nennt `primary_key` statt des Index. */
    RECORD_VIOLATION_WRONG_CONSTRAINT,

    /** `insert` prüft `required` nicht. */
    RECORD_REQUIRED_NOT_ENFORCED_ON_INSERT,

    /** `update` prüft `required` nicht. */
    RECORD_REQUIRED_NOT_ENFORCED_ON_UPDATE,

    /** `insert` prüft den Fremdschlüssel nicht. */
    RECORD_FK_NOT_ENFORCED_ON_INSERT,

    /** `update` prüft den Fremdschlüssel nicht. */
    RECORD_FK_NOT_ENFORCED_ON_UPDATE,

    /** `delete` entfernt einen Datensatz, auf den ein anderer verweist. */
    RECORD_FK_NOT_ENFORCED_ON_DELETE,

    /** `insertIfAbsent` auf einen belegten Schlüssel meldet `false` und ersetzt den Datensatz. */
    RECORD_INSERT_IF_ABSENT_OVERWRITES,

    /** `insertIfAbsent` auf einen belegten Schlüssel meldet `true`, ohne zu schreiben. */
    RECORD_INSERT_IF_ABSENT_ALWAYS_TRUE,

    /** `insertIfAbsent` prüft den eindeutigen Index nicht. */
    RECORD_INSERT_IF_ABSENT_IGNORES_UNIQUE,

    /** `insertIfAbsent` hält den Schlüssel ohne Unterschied der Schreibweise für belegt. */
    RECORD_INSERT_IF_ABSENT_CASE_INSENSITIVE,

    /** `update` vergleicht allein die erste Spalte von `expected`. */
    RECORD_UPDATE_EXPECTED_FIRST_ONLY,

    /** `delete` vergleicht allein die erste Spalte von `expected`. */
    RECORD_DELETE_EXPECTED_FIRST_ONLY,

    /** `update` hält einen fehlenden Wert in `expected` nie für gleich dem fehlenden. */
    RECORD_UPDATE_MISSING_NEVER_MATCHES,

    /** `delete` hält einen fehlenden Wert in `expected` nie für gleich dem fehlenden. */
    RECORD_DELETE_MISSING_NEVER_MATCHES,

    /** `delete` auf einen Schlüssel ohne Datensatz meldet `true`. */
    RECORD_DELETE_ABSENT_TRUE,

    /** `find` beachtet `from` nicht. */
    RECORD_FROM_IGNORED,

    /** `from` schließt die Grenze stets ein. */
    RECORD_FROM_ALWAYS_INCLUSIVE,

    /** `from` schließt die Grenze stets aus. */
    RECORD_FROM_ALWAYS_EXCLUSIVE,

    /** `to` schließt die Grenze stets ein. */
    RECORD_TO_ALWAYS_INCLUSIVE,

    /** `to` schließt die Grenze stets aus. */
    RECORD_TO_ALWAYS_EXCLUSIVE,

    /** `from` lässt Datensätze ohne Wert in der Spalte zu. */
    RECORD_FROM_KEEPS_MISSING,

    /** `to` lässt Datensätze ohne Wert in der Spalte zu. */
    RECORD_TO_KEEPS_MISSING,

    /** `find` beachtet `limit` nicht. */
    RECORD_LIMIT_IGNORED,

    /** `find` beachtet `descending` nicht. */
    RECORD_DESCENDING_IGNORED,

    /** `descending` kehrt die Spalten vor dem Primärschlüssel um, nicht aber ihn selbst. */
    RECORD_DESCENDING_TIE_ASCENDING,

    /** `descending` nimmt `limit` Datensätze aufsteigend und kehrt dann die Seite um. */
    RECORD_DESCENDING_LIMIT_BEFORE_REVERSE,

    /** `after` gilt auch bei `descending` in aufsteigender Ordnung. */
    RECORD_DESCENDING_AFTER_ASCENDING,

    /** `find` beachtet `after` nicht. */
    RECORD_AFTER_IGNORED,

    /** `find` beginnt bei `after` statt dahinter. */
    RECORD_AFTER_INCLUSIVE,

    /** `find` nennt nie ein `next`. */
    RECORD_NEXT_NEVER,

    /** `find` nennt `next`, sobald die Seite voll ist, auch wenn nichts folgt. */
    RECORD_NEXT_WHEN_FULL,

    /** `next` steht hinter dem ersten Datensatz der nächsten Seite statt hinter dem letzten dieser. */
    RECORD_NEXT_SKIPS_ONE,

    /** `count` beachtet `equals` nicht. */
    RECORD_COUNT_IGNORES_EQUALS,

    /** `count` beachtet `from` nicht. */
    RECORD_COUNT_IGNORES_FROM,

    /** `count` beachtet `to` nicht. */
    RECORD_COUNT_IGNORES_TO,

    /** `count` zählt höchstens `limit`. */
    RECORD_COUNT_LIMITED,

    /** `count` zählt allein hinter `after`. */
    RECORD_COUNT_AFTER,

    /** `count` sperrt die gezählten Datensätze mit `lock`. */
    RECORD_COUNT_LOCKS,

    /** `count` zählt keinen Datensatz ohne Wert in der ersten Spalte der Abfrage. */
    RECORD_COUNT_SKIPS_MISSING,

    /** `eraseTenant` entfernt die Datensätze, auf die verwiesen wird, vor den verweisenden. */
    RECORD_ERASE_PARENTS_FIRST,

    /** `eraseTenant` lässt die Datensätze der verweisenden Tabelle stehen. */
    RECORD_ERASE_SKIPS_CHILD_TABLE,

    /** `eraseTenant` entfernt die Datensätze aller Mandanten. */
    RECORD_ERASE_IGNORES_TENANT,

    /** `get` und `find` sperren, bevor sie den Geltungsraum prüfen. */
    RECORD_SCOPE_CHECK_AFTER_LOCK,

    /** Weist die Datensatzoperationen der Installation auch mit korrektem Geltungsraum ab. */
    RECORD_REJECTS_INSTALLATION,

    /** `insert` und `update` speichern `since` nicht. */
    REGISTRY_DROPS_SINCE,

    /** `insert` und `update` speichern `deletionDueAt` nicht. */
    REGISTRY_DROPS_DELETION_DUE_AT,

    /** `insert` und `update` speichern `erasureStartedAt` nicht. */
    REGISTRY_DROPS_ERASURE_STARTED_AT,

    /** `insert` und `update` speichern `keyDestructionPending` nicht. */
    REGISTRY_DROPS_KEY_DESTRUCTION_PENDING,

    /** `insert` und `update` speichern `recordedDestroyedKeys` nicht. */
    REGISTRY_DROPS_DESTROYED_KEYS,

    /** `update` behält ein optionales Feld, das der neue Satz nicht trägt. */
    REGISTRY_UPDATE_KEEPS_OPTIONALS,

    /** `insert` und `update` speichern `recordedDestroyedKeys` aufsteigend sortiert. */
    REGISTRY_SORTS_DESTROYED_KEYS,

    /** `insert` überschreibt den vorhandenen Mandantensatz statt `CONFLICT` zu melden. */
    REGISTRY_INSERT_OVERWRITES,

    /** `append` nimmt ein Ereignis, das nicht zur Kette des Geltungsraums gehört. */
    APPEND_FOREIGN_EVENT,

    /** In der Kette der Installation genügt irgendeine Installationskennung. */
    APPEND_FOREIGN_INSTALLATION,

    /** `pageByValue` findet zu einem unzulässigen Suchwert nichts, statt mit einem Programmfehler zu enden. */
    PAGE_BY_VALUE_UNFIT_VALUE_EMPTY,

    /** `append`, `markHandled` und `markSent` kürzen Zeitpunkte auf Mikrosekunden. */
    OUTBOX_TIMES_IN_MICROS,

    /** `find` beachtet `equals` allein für die erste Spalte des Index. */
    RECORD_FIND_EQUALS_FIRST_ONLY,

    /** `count` beachtet `equals` allein für die erste Spalte des Index. */
    RECORD_COUNT_EQUALS_FIRST_ONLY,

    /** Zwei Datensätze ohne Wert kollidieren im eindeutigen Index, wenn dieselbe Transaktion beide schreibt. */
    RECORD_UNIQUE_NULLS_COLLIDE_IN_BATCH,

    /** Der Primärschlüssel aus mehreren Spalten gilt allein mit seiner ersten Spalte. */
    RECORD_KEY_FIRST_COLUMN_ONLY,

    /** `text` ordnet Groß- und Kleinschreibung vereint. */
    RECORD_TEXT_ORDER_CASELESS,

    /** `biginteger` ordnet nach der Dezimalschreibweise als Text. */
    RECORD_INTEGER_ORDER_AS_TEXT,

    /** `uuid` ordnet nach den beiden Hälften mit Vorzeichen. */
    RECORD_UUID_SIGNED,

    /** `datetime` hält Nanosekunden, statt auf Mikrosekunden zu kürzen. */
    RECORD_DATETIME_NANOS,

    /** `datetime` rundet Nanosekunden auf die nächste Mikrosekunde, statt zu kürzen. */
    RECORD_DATETIME_ROUNDED,

    /** `json` speichert den geschriebenen Text, statt ihn kanonisch zu schreiben. */
    RECORD_JSON_NOT_CANONICAL,

    /** Ein eindeutiger Index `type: equality` lässt denselben Wert zweimal zu. */
    RECORD_EQUALITY_NOT_ENFORCED,

    /** `max_length` lässt einen längeren Wert zu. */
    RECORD_MAX_LENGTH_NOT_ENFORCED,

    /** `max_length` weist schon einen Wert genau dieser Länge ab. */
    RECORD_MAX_LENGTH_EXCLUSIVE,

    /** `max_length` zählt UTF-16-Einheiten statt Zeichen. */
    RECORD_MAX_LENGTH_UTF16,

    /** Mit Schlüssel allein aus `tenant_id` ersetzt ein zweiter Satz desselben Mandanten den ersten. */
    RECORD_SINGLE_SECOND_ACCEPTED,

    /** Mit Schlüssel allein aus `tenant_id` liefert `get` ohne eigenen Satz den eines anderen Mandanten. */
    RECORD_SINGLE_READS_OTHER_TENANT,

    /** `get` liest eine `json`-Spalte ohne Wert als leere Liste. */
    RECORD_JSON_ABSENT_READS_EMPTY,

    /** `get` liest eine leere Liste einer `json`-Spalte als fehlend. */
    RECORD_JSON_EMPTY_READS_ABSENT,

    /** `get` liest eine `biginteger`-Spalte ohne Wert als 0. */
    RECORD_INTEGER_ABSENT_READS_ZERO,

    /** `get` liest 0 einer `biginteger`-Spalte als fehlend. */
    RECORD_INTEGER_ZERO_READS_ABSENT,

    /** `expected` ohne Wert trifft bei `update` eine leere Liste. */
    RECORD_UPDATE_ABSENT_MATCHES_EMPTY,

    /** `expected` ohne Wert trifft bei `update` die 0. */
    RECORD_UPDATE_ABSENT_MATCHES_ZERO,

    /** `expected` ohne Wert trifft bei `update` jeden Wert außer der leeren Liste und 0. */
    RECORD_UPDATE_ABSENT_MATCHES_VALUE,

    /** `expected` mit leerer Liste trifft bei `update` das Fehlen. */
    RECORD_UPDATE_EMPTY_MATCHES_ABSENT,

    /** `expected` mit 0 trifft bei `update` das Fehlen. */
    RECORD_UPDATE_ZERO_MATCHES_ABSENT,

    /** `expected` ohne Wert trifft bei `delete` eine leere Liste. */
    RECORD_DELETE_ABSENT_MATCHES_EMPTY,

    /** `expected` ohne Wert trifft bei `delete` die 0. */
    RECORD_DELETE_ABSENT_MATCHES_ZERO,

    /** `expected` ohne Wert trifft bei `delete` jeden Wert außer der leeren Liste und 0. */
    RECORD_DELETE_ABSENT_MATCHES_VALUE,

    /** `expected` mit leerer Liste trifft bei `delete` das Fehlen. */
    RECORD_DELETE_EMPTY_MATCHES_ABSENT,

    /** `expected` mit 0 trifft bei `delete` das Fehlen. */
    RECORD_DELETE_ZERO_MATCHES_ABSENT,

    /** `update` auf eine leere Liste entfernt den Wert. */
    RECORD_UPDATE_EMPTY_WRITES_ABSENT,

    /** `update` auf 0 entfernt den Wert. */
    RECORD_UPDATE_ZERO_WRITES_ABSENT,

    /** `update` einer `json`-Spalte auf keinen Wert schreibt eine leere Liste. */
    RECORD_UPDATE_ABSENT_WRITES_EMPTY,

    /** `update` einer `biginteger`-Spalte auf keinen Wert schreibt 0. */
    RECORD_UPDATE_ABSENT_WRITES_ZERO,

    /** `update` auf eine Liste mit Eintrag schreibt eine leere Liste. */
    RECORD_UPDATE_LIST_WRITES_EMPTY,

    /** `update` einer `biginteger`-Spalte ohne `required` auf eine Zahl schreibt 0. */
    RECORD_UPDATE_NUMBER_WRITES_ZERO,
}
