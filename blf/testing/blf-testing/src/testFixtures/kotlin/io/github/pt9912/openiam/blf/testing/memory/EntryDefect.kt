package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags der Einstiegs-Ports des Kerns (`BackgroundWorkPort`, `RecalculationJobPort`,
 * `FrameworkLifecycle`). Ein Double ohne [EntryDefect] erfüllt ihn; mit einem bricht es genau die Zusage, die der Name
 * nennt, und der Fall, der sie prüft, muss rot werden (EntryViolationTest). Eigene Liste, damit die gemeinsame
 * [Defect] der Persistenz-Ports nicht wächst.
 */
enum class EntryDefect {
    /** `runDue` bearbeitet alle fälligen Einheiten, nicht eine Gruppe. */
    WORK_PROCESSES_ALL,

    /** Die Sammelarbeit meldet bearbeitete Zeilen, obwohl keine fällig ist. */
    WORK_ISSUER_EMPTY_PROCESSED,

    /** Die Sammelarbeit setzt einen vorhandenen Mandanten voraus. */
    WORK_ISSUER_REQUIRES_TENANT,

    /** Die Sammelarbeit überschreitet die Gruppengrenze der Installation. */
    WORK_ISSUER_OVER_LIMIT,

    /** Die Sammelarbeit meldet keinen Rest trotz weiterer fälliger Zeilen. */
    WORK_ISSUER_HIDES_REST,

    /** Die Sammelarbeit meldet die Gruppe, lässt deren Zeilen aber fällig. */
    WORK_ISSUER_REPORTS_WITHOUT_PROCESSING,

    /** Die Sammelarbeit akzeptiert den Geltungsraum TENANT. */
    WORK_ISSUER_ACCEPTS_TENANT,

    /** Die Sammelarbeit akzeptiert den Geltungsraum ALL_TENANTS. */
    WORK_ISSUER_ACCEPTS_ALL_TENANTS,

    /** Die Sammelarbeit bearbeitet eine Gruppe vor der Abweisung des Geltungsraums. */
    WORK_ISSUER_REJECTS_AFTER_PROCESSING,

    /** Eine fremde Umsetzung akzeptiert die Sammelarbeit im Geltungsraum INSTALLATION. */
    WORK_ISSUER_UNOWNED_INSTALLATION,

    /** `runDue` bearbeitet eine Einheit weniger als die Gruppe. */
    WORK_GROUP_SHORT,

    /** `runDue` bearbeitet eine Einheit mehr als die Gruppe. */
    WORK_GROUP_PLUS_ONE,

    /** `more` ist wahr, sobald eine ganze Gruppe bearbeitet wurde, auch ohne Rest. */
    WORK_MORE_AT_EXACT_GROUP,

    /** `more` ist immer wahr. */
    WORK_MORE_ALWAYS,

    /** `more` ist immer falsch. */
    WORK_MORE_NEVER,

    /** Zwei gleichzeitige Aufrufe nehmen dieselbe Gruppe. */
    WORK_NO_LEASE,

    /** `TENANT(a)` bearbeitet auch Einheiten anderer Mandanten. */
    WORK_TENANT_SCOPE_LEAKS,

    /** Die Neuberechnung ruht im gesperrten Mandanten nicht. */
    WORK_SUSPENDED_PROCESSES,

    /** `RECALCULATION_CATCHUP` ruht im gesperrten Mandanten nicht. */
    WORK_SUSPENDED_CATCHUP_RUNS,

    /** `RULE_ACTIVATION` ruht im gesperrten Mandanten nicht. */
    WORK_SUSPENDED_ACTIVATION_RUNS,

    /** `EVENT_PROCESSING` ruht im gesperrten Mandanten nicht. */
    WORK_SUSPENDED_EVENTS_RUN,

    /** `PSEUDONYMIZATION_RUN` ruht im gesperrten Mandanten nicht. */
    WORK_SUSPENDED_PSEUDONYMIZATION_RUNS,

    /** Meldet ruhende Einheiten als bearbeitbaren Rest. */
    WORK_RESTING_REPORTS_MORE,

    /** Lässt einen fälligen Abgleich des Schlüsselbestands unbearbeitet. */
    WORK_SKIPS_KEY_RECONCILIATION,

    /** Im gesperrten Mandanten ruht jede Arbeit, auch Zustellung und Entfernen. */
    WORK_SUSPENDED_STOPS_ALL,

    /** Im gesperrten Mandanten endet `runDue` mit `TENANT_SUSPENDED`. */
    WORK_SUSPENDED_THROWS,

    /** Allein `SUSPENDED` ruht, nicht `DELETION_PENDING`. */
    WORK_DELETION_PENDING_PROCESSES,

    /** Eine fremde Arbeit liefert (0, falsch). */
    WORK_FOREIGN_ACCEPTED,

    /** `INSTALLATION` gilt für jede Arbeit. */
    WORK_SCOPE_UNCHECKED,

    /** `AUDIT_CHECKPOINT` weist `INSTALLATION` ab. */
    WORK_INSTALLATION_REFUSED,

    /** `ALL_TENANTS` bearbeitet auch einen gelöschten Mandanten. */
    WORK_ALL_PROCESSES_DELETED,

    /** `ALL_TENANTS` bearbeitet auch einen gesperrten Mandanten. */
    WORK_ALL_PROCESSES_SUSPENDED,

    /** `ALL_TENANTS` bearbeitet die Mandanten in der Reihenfolge ihrer Anlage. */
    WORK_ALL_UNORDERED,

    /** `ALL_TENANTS` bearbeitet insgesamt eine Gruppe, nicht eine je Mandant. */
    WORK_ALL_ONE_GROUP_TOTAL,

    /** `ALL_TENANTS` bearbeitet jede Einheit im Kontext des ersten Mandanten. */
    WORK_ALL_MIXES_TENANTS,

    /** `ALL_TENANTS` endet beim ersten ausgefallenen Mandanten, ohne die übrigen zu bearbeiten. */
    WORK_ALL_STOPS_AT_FAILURE,

    /** `ALL_TENANTS` meldet den Ausfall eines Mandanten nicht. */
    WORK_ALL_SWALLOWS_FAILURE,

    /** ALL_TENANTS hält bei einem anderen Fehler als dem Ausfall der Datenhaltung an. */
    WORK_ALL_ONLY_PERSISTENCE,

    /** TENANT gibt den Fehler der Gruppe unmittelbar weiter. */
    WORK_SINGLE_LEAKS_FAILURE,

    /** `ALL_TENANTS` meldet `processed` allein des letzten Mandanten. */
    WORK_ALL_PROCESSED_LAST_ONLY,

    /** `ALL_TENANTS` meldet `more` allein des letzten Mandanten. */
    WORK_ALL_MORE_LAST_ONLY,

    /** `runDue` bearbeitet vor `READY`. */
    WORK_READY_UNCHECKED,

    /** `runDue` prüft den Mandanten vor `READY`. */
    WORK_READY_AFTER_TENANT,

    /** `runDue` prüft die Arbeit vor `READY`. */
    WORK_READY_AFTER_WORK,

    /** Ein unbekannter Mandant liefert (0, falsch). */
    WORK_UNKNOWN_TENANT_SILENT,

    /** Ein gelöschter Mandant liefert (0, falsch). */
    WORK_DELETED_TENANT_SILENT,

    /** `list` lässt ohne Statusfilter `DISCARDED` aus. */
    JOB_LIST_OMITS_DISCARDED_WITHOUT_STATUS,

    /** `list` lässt bei Statusfilter `DISCARDED` verworfene Aufträge aus. */
    JOB_LIST_OMITS_DISCARDED_WITH_STATUS,

    /** `list` zeigt den alten Status nach einem im Speicher ausgeführten `discard`. */
    JOB_LIST_RETURNS_OLD_DISCARDED_STATUS,

    /** `list` nennt beim expliziten Statusfilter `DISCARDED` Aufträge aller Mandanten. */
    JOB_LIST_DISCARDED_IGNORES_TENANT,

    /** `list` verlangt beim expliziten Statusfilter `DISCARDED` allein `recalculation.resume`. */
    JOB_LIST_DISCARDED_RESUME_RIGHT_ONLY,

    /** `list` verlangt beim expliziten Statusfilter `DISCARDED` allein `object.read`. */
    JOB_LIST_DISCARDED_READ_RIGHT_ONLY,

    /** `list` nennt die Aufträge aller Mandanten. */
    JOB_LIST_IGNORES_TENANT,

    /** `list` ordnet nach der vorzeichenbehafteten Kennung. */
    JOB_LIST_SIGNED_ORDER,

    /** `list` ordnet nicht. */
    JOB_LIST_UNSORTED,

    /** `list` nennt den Auftrag `cursor` noch einmal. */
    JOB_LIST_CURSOR_INCLUSIVE,

    /** `list` beachtet `limit` nicht. */
    JOB_LIST_IGNORES_LIMIT,

    /** `list` prüft `limit` nicht. */
    JOB_LIST_LIMIT_UNCHECKED,

    /** `list` weist `limit` 1000 ab. */
    JOB_LIST_LIMIT_MAX_EXCLUSIVE,

    /** `list` nimmt `limit` 1001 an. */
    JOB_LIST_LIMIT_ABOVE_MAX_ACCEPTED,

    /** `list` nimmt `limit` 0 an. */
    JOB_LIST_LIMIT_ZERO_ACCEPTED,

    /** `list` weist `limit` 1 ab. */
    JOB_LIST_LIMIT_ONE_REJECTED,

    /** Die Voreinstellung von `limit` ist 50. */
    JOB_LIST_DEFAULT_LIMIT_WRONG,

    /** Jede nicht leere Seite trägt `nextCursor`. */
    JOB_LIST_CURSOR_ALWAYS,

    /** `nextCursor` steht auch, wenn allein ein nicht erlaubter Auftrag folgt. */
    JOB_LIST_CURSOR_FOR_FORBIDDEN,

    /** Der Filter nennt Aufträge, die eine der beiden Angaben erfüllen. */
    JOB_LIST_FILTER_EITHER,

    /** Der Filter `status` gilt nicht. */
    JOB_LIST_IGNORES_STATUS,

    /** Der Filter `objectId` gilt nicht. */
    JOB_LIST_IGNORES_OBJECT_FILTER,

    /** `list` nennt auch nicht erlaubte Aufträge. */
    JOB_LIST_SHOWS_FORBIDDEN,

    /** `list` verlangt allein `recalculation.resume`. */
    JOB_LIST_RESUME_RIGHT_ONLY,

    /** `list` verlangt allein `object.read`. */
    JOB_LIST_READ_RIGHT_ONLY,

    /** `restrictedToReadable` ist immer falsch. */
    JOB_LIST_RESTRICTED_NEVER,

    /** `restrictedToReadable` ist immer wahr. */
    JOB_LIST_RESTRICTED_ALWAYS,

    /** `resume` und `discard` prüfen den Zustand vor der Berechtigung. */
    JOB_ACT_STATE_BEFORE_PERMISSION,

    /** `resume` und `discard` verlangen allein `recalculation.resume`. */
    JOB_ACT_RESUME_RIGHT_ONLY,

    /** `resume` und `discard` verlangen allein `object.read`. */
    JOB_ACT_READ_RIGHT_ONLY,

    /** `resume` und `discard` genügt ein Recht an irgendeinem Objekt. */
    JOB_ACT_RIGHT_AT_ANY_OBJECT,

    /** `resume` und `discard` finden einen Auftrag eines anderen Mandanten. */
    JOB_ACT_IGNORES_TENANT,

    /** Eine unbekannte oder fremde Kennung ist `OBJECT_NOT_FOUND`. */
    JOB_ACT_UNKNOWN_IS_NOT_FOUND,

    /** Die Meldung von `ACCESS_DENIED` nennt, ob die Kennung unbekannt, fremd oder nicht erlaubt ist. */
    JOB_ACT_MESSAGE_REVEALS_REASON,

    /** `resume` nimmt jeden Zustand wieder auf. */
    JOB_RESUME_ANY_STATE,

    /** `discard` verwirft jeden Zustand. */
    JOB_DISCARD_ANY_STATE,

    /** `resume` setzt `attempts` nicht zurück. */
    JOB_RESUME_KEEPS_ATTEMPTS,

    /** `resume` nimmt einen verworfenen Auftrag wieder auf. */
    JOB_RESUME_DISCARDED,

    /** `discard` eines verworfenen Auftrags gelingt. */
    JOB_DISCARD_DISCARDED_SUCCEEDS,

    /** `discard` ändert den Zustand nicht. */
    JOB_DISCARD_NOT_APPLIED,

    /** Die Wiederholung einer `commandId` prüft den Zustand erneut. */
    JOB_CMD_NOT_RECORDED,

    /** Dieselbe `commandId` für einen anderen Auftrag wirkt. */
    JOB_CMD_CONFLICT_IGNORED,

    /** Eine `commandId` gilt über `resume` und `discard`. */
    JOB_CMD_SHARED_ACROSS_OPERATIONS,

    /** Eine `commandId` gilt über Principals. */
    JOB_CMD_SHARED_ACROSS_PRINCIPALS,

    /** Eine `commandId` gilt für dieselbe `principalId` verschiedener Aussteller. */
    JOB_CMD_IGNORES_ISSUER,

    /** Eine `commandId` gilt über Mandanten. */
    JOB_CMD_IGNORES_TENANT,

    /** Auch eine Abweisung zeichnet die `commandId` auf. */
    JOB_CMD_RECORDS_REJECTION,

    /** Die Form der `commandId` wird nicht geprüft. */
    JOB_CMD_FORM_UNCHECKED,

    /** Eine `commandId` hat höchstens 127 Zeichen. */
    JOB_CMD_LENGTH_127,

    /** Eine `commandId` hat höchstens 129 Zeichen. */
    JOB_CMD_LENGTH_129,

    /** Eine leere `commandId` gilt. */
    JOB_CMD_EMPTY_ACCEPTED,

    /** Eine `commandId` hat mindestens 2 Zeichen. */
    JOB_CMD_MIN_LENGTH_2,

    /** Aufrufe vor `READY` wirken. */
    JOB_READY_UNCHECKED,

    /** Aufrufe vor `READY` prüfen die Berechtigung zuerst. */
    JOB_READY_AFTER_PERMISSION,

    /** Im gesperrten Mandanten wirken die Aufrufe. */
    JOB_SUSPENDED_ALLOWED,

    /** Im gesperrten Mandanten wirkt `list`. */
    JOB_SUSPENDED_LIST_ALLOWED,

    /** Im gesperrten Mandanten prüft der Aufruf die Berechtigung vor dem Zustand des Mandanten. */
    JOB_SUSPENDED_AFTER_PERMISSION,

    /** Ein gelöschter Mandant ist `TENANT_SUSPENDED`. */
    JOB_DELETED_AS_SUSPENDED,

    /** Ein Aufruf eines anderen Ports ist vor `READY` möglich. */
    LIFE_PROBE_OPEN,

    /** Der zweite Aufruf liefert einen neuen Bericht. */
    LIFE_REPORT_NOT_KEPT,

    /** Der zweite Aufruf mit derselben Anfrage ist `INITIALIZATION_STATE_INVALID`. */
    LIFE_SAME_REQUEST_INVALID,

    /** Nach `READY` gelingt eine andere Anfrage. */
    LIFE_OTHER_REQUEST_ACCEPTED,

    /** Meldet einen Zustandsfehler als gescheiterten Initialisierungsschritt. */
    LIFE_STATE_INVALID_AS_INITIALIZATION_FAILED,

    /** Meldet eine ungültige Ablagekonfiguration mit dem Broker-Code. */
    LIFE_ARCHIVE_RETURNS_MESSAGING_CODE,
    LIFE_ARCHIVE_INVALID_REFERENCE,
    LIFE_ARCHIVE_IGNORES_ENABLED_REFERENCE,
    LIFE_ARCHIVE_REJECTS_LONGEST_REFERENCE,

    /** Meldet eine ungültige Verbrauchererklärung mit dem Broker-Code. */
    LIFE_CONSUMERS_RETURN_MESSAGING_CODE,

    /** Nach einem Fehler bleibt `state` `INITIALIZING`. */
    LIFE_FAILURE_KEEPS_INITIALIZING,

    /** Nach einem Fehler ist `state` `CLOSED`. */
    LIFE_FAILURE_CLOSES,

    /** Der Fehler nennt allein den Code. */
    LIFE_FAILURE_DROPS_SUBJECT,

    /** Nach `shutdown` bleibt `state` `READY`. */
    LIFE_SHUTDOWN_KEEPS_READY,

    /** `unfinished` ist immer 0. */
    LIFE_UNFINISHED_ZERO,

    /** `unfinished` zählt eine Einheit zu viel. */
    LIFE_UNFINISHED_OFF_BY_ONE,

    /** Ein zweites `shutdown` endet mit einer Ausnahme. */
    LIFE_SHUTDOWN_TWICE_THROWS,

    /** `initialize` nach `CLOSED` gelingt. */
    LIFE_REINIT_AFTER_CLOSED,

    /** Ein zweiter Aufruf während `INITIALIZING` gelingt. */
    LIFE_DURING_INITIALIZING_ACCEPTED,

    /** `state` ist während der Initialisierung `READY`. */
    LIFE_READY_EARLY,

    /** Der Bericht nennt `restoreId` nicht. */
    LIFE_REPORT_DROPS_RESTORE_ID,

    /** Der Bericht nennt `brokerConsumers` nicht. */
    LIFE_REPORT_DROPS_CONSUMERS,

    /** Der Initialisierungsbericht übernimmt die Erklärung eines Prozesses ohne gebundenen Broker. */
    LIFE_REPORT_UNBOUND_CONSUMERS,

    /** Der Bericht nennt `auditVerification` auch ohne `RestoreNotice`. */
    LIFE_VERIFICATION_WITHOUT_RESTORE,

    /** Der Bericht nennt `auditVerification` mit `RestoreNotice` nicht. */
    LIFE_VERIFICATION_ABSENT,

    /** `auditVerification` nennt die Kette der Installation nicht. */
    LIFE_VERIFICATION_NO_INSTALLATION,

    /** `auditVerification` nennt die Kette der Installation allein mit `installationSequence`. */
    LIFE_VERIFICATION_INSTALLATION_NEEDS_SEQUENCE,

    /** `auditVerification` nennt allein die Mandanten, die `lastKnownSequences` nennt. */
    LIFE_VERIFICATION_NAMED_TENANTS_ONLY,

    /** Die Prüfung eines Mandanten nennt dessen `tenantId` nicht. */
    LIFE_VERIFICATION_TENANT_ID_MISSING,

    /** Ein geänderter Befund der Kette wird nicht gefunden: die Prüfung ist `OK`. */
    LIFE_FINDING_DROPPED,

    /** Die Prüfung nennt den Befund und ist `OK`. */
    LIFE_FINDING_RESULT_OK,

    /** Der Befund einer Kette steht in der Prüfung jeder Kette. */
    LIFE_FINDING_MIXES_TENANTS,

    /** Die Prüfung nennt einen anderen Code als `HASH_MISMATCH`. */
    LIFE_FINDING_WRONG_CODE,

    /** Ein Befund der Prüfung lässt `initialize` mit `InitializationFailed` enden. */
    LIFE_FINDING_FAILS_INITIALIZATION,

    /** Ein Befund der Prüfung lässt `state` auf `INITIALIZING`, obwohl `initialize` zurückkehrt. */
    LIFE_FINDING_NOT_READY,

    /** Eine unversehrte Kette trägt `CHAIN_BROKEN` statt `RESTORE_GAP` für die Lücke des Restore. */
    LIFE_RESTORE_GAP_AS_MANIPULATION,

    /** `auditVerification` nennt die Prüfung der ersten Kette zweimal. */
    LIFE_VERIFICATION_DUPLICATES_CHAIN,

    /** Die Restore-Prüfberichte folgen der Reihenfolge des übergebenen Mandantenbestands. */
    LIFE_VERIFICATION_IN_RESTORE_ORDER,

    /** Eine Kette ohne geladenen Schlüsselbestand ist `OK` statt `NOT_EXECUTED`. */
    LIFE_NOT_EXECUTED_AS_OK,

    /** Eine Kette ohne geladenen Schlüsselbestand fehlt in `auditVerification`. */
    LIFE_NOT_EXECUTED_DROPS_CHAIN,

    /** `NOT_EXECUTED` einer Kette trifft jede Kette. */
    LIFE_NOT_EXECUTED_MIXES,

    /** `NOT_EXECUTED` einer Kette lässt `initialize` mit `InitializationFailed` enden. */
    LIFE_NOT_EXECUTED_FAILS_INITIALIZATION,

    /** Die Bindung ruft schon die Konfigurationsprüfung auf. */
    LIFE_PARTICIPANT_BINDS_EAGERLY,

    /** Die Konfigurationsaufrufe laufen in umgekehrter Bindungsreihenfolge. */
    LIFE_PARTICIPANT_REVERSES_BINDINGS,

    /** Die Initialisierung lässt einen verlangten ungebundenen Vertrag zu. */
    LIFE_PARTICIPANT_IGNORES_REQUIRED,

    /** Der Fehler eines fehlenden Vertrags enthält dessen Namen nicht. */
    LIFE_PARTICIPANT_WRONG_REQUIRED_NAME,

    /** Der Teilnehmer liest den Bestand vor der Verbindungsprüfung. */
    LIFE_PARTICIPANT_STORED_EARLY,

    /** Der Teilnehmer wendet Restore vor der Audit-Erfassung an. */
    LIFE_PARTICIPANT_RESTORES_BEFORE_AUDIT,

    /** Nur der erste Mandant erhält die archivierten Vermerke. */
    LIFE_PARTICIPANT_MARKS_FIRST_TENANT,

    /** Die Vermerke werden vor dem Löschprotokoll angewendet. */
    LIFE_PARTICIPANT_MARKS_BEFORE_DELETION,

    /** Vermerke werden auch bei abgeschalteter Ablage angewendet. */
    LIFE_PARTICIPANT_MARKS_WHEN_DISABLED,

    /** Die Initialisierung setzt ihren Ablauf nach dem Ablage-Lesefehler fort. */
    LIFE_PARTICIPANT_IGNORES_MARK_ERROR,

    /** Die Erfassung liest die Ausstellerangaben erneut. */
    LIFE_PARTICIPANT_READS_POLICIES_AGAIN,

    /** Die Quittierung kommt vor der Audit-Erfassung und READY. */
    LIFE_PARTICIPANT_ACKNOWLEDGES_EARLY,

    /** Das Startsignal wird vor READY übermittelt. */
    LIFE_PARTICIPANT_STARTS_EARLY,

    /** Ein ausstehendes Startsignal lässt in SHUTTING_DOWN neue Arbeit zu. */
    LIFE_PARTICIPANT_LATE_START,

    /** Ein gestarteter Worker übernimmt Arbeit zwischen Zustandswechsel und Stopp. */
    LIFE_PARTICIPANT_ADMISSION_UNTIL_STOP,

    /** Der Lebenszyklus übermittelt kein Stoppsignal. */
    LIFE_PARTICIPANT_OMITS_STOP,

    /** Die Initialisierung überspringt den Audit-Restore. */
    LIFE_PARTICIPANT_SKIPS_AUDIT_RESTORE,

    /** Archivierte Vermerke werden ohne vorherige Wiedergabe des Löschprotokolls angewendet. */
    LIFE_PARTICIPANT_SKIPS_DELETION_REPLAY,

    /** Die Aussteller-Einstellungen werden nicht festgeschrieben. */
    LIFE_PARTICIPANT_SKIPS_ISSUER_SETTINGS,

    /** Die Abweichung wird ohne Audit als erfasst behandelt. */
    LIFE_PARTICIPANT_SKIPS_ISSUER_AUDIT,

    /** Die einzige Aussteller-Lesung findet erst in der Erfassungsphase statt. */
    LIFE_PARTICIPANT_READS_POLICIES_LATE,

    /** Unzulässige Ausstellerwerte erreichen die nachfolgenden Phasen. */
    LIFE_PARTICIPANT_SKIPS_ISSUER_VALIDATION,

    /** Ein ausstehendes Startsignal wird trotz gesperrter Aufnahme übermittelt. */
    LIFE_PARTICIPANT_DELIVERS_LATE_START,

}
