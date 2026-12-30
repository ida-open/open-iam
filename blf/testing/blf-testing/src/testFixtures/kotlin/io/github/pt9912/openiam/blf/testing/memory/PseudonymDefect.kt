package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags der Ports von Pseudonymisierung und Ablage. Ein Double ohne
 * [PseudonymDefect] erfüllt ihn; mit einem bricht es genau die Zusage, die der Name nennt, und der Fall, der sie prüft,
 * muss rot werden (PseudonymViolationTest).
 */
enum class PseudonymDefect {
    /** `keys` lässt vernichtete Schlüssel aus. */
    KEYS_DROP_DESTROYED,

    /** `keys` nennt `retiredAt`, `revokedAt` und `compromisedFrom` nicht. */
    KEYS_DROP_STATE_TIMES,

    /** `keys` nennt die Schlüssel aller Mandanten. */
    KEYS_IGNORE_TENANT,

    /** `keyState` findet den Schlüssel eines anderen Mandanten. */
    KEY_STATE_IGNORES_TENANT,

    /** `mac`, `seal` und `open` nutzen den Schlüssel eines anderen Mandanten. */
    KEY_OPS_IGNORE_TENANT,

    /** Gleiche `keyId` bedeutet in jedem Mandanten dasselbe Schlüsselmaterial. */
    KEY_SHARED_ACROSS_TENANTS,

    /** `keys` liefert bei nicht erreichbarer Verwahrung eine leere Liste. */
    KEYS_EMPTY_ON_UNREACHABLE,

    /** `keys` endet bei ausgefallener Verwahrung mit `Error`. */
    KEYS_ERROR_ON_UNREACHABLE,

    /** `destroyKeys` liefert `DESTROYED` ohne Bestätigung des Betreibers. */
    DESTROY_IGNORES_CONFIRMATION,

    /** `destroyKeys` liefert `PENDING` und vernichtet schon. */
    DESTROY_PENDING_DESTROYS,

    /** Ein vernichteter Schlüssel bleibt für `mac`, `seal` und `open` nutzbar. */
    DESTROY_KEEPS_KEYS_USABLE,

    /** `destroyKeys` vernichtet auch die Schlüssel anderer Mandanten. */
    DESTROY_REACHES_OTHER_TENANT,

    /** Ein weiteres `destroyKeys` setzt `destroyedAt` neu. */
    DESTROY_NOT_IDEMPOTENT,

    /** `insert` des Tresors weist einen Eintrag mit gleichem Token nicht ab, er ersetzt den ersten. */
    VAULT_DUPLICATE_TOKEN_REPLACES,

    /** `insert` des Tresors weist einen gleichen Suchschlüssel nicht ab. */
    VAULT_DUPLICATE_LOOKUP_ACCEPTED,

    /** `insert` des Tresors ignoriert einen zweiten Eintrag ohne Ausnahme. */
    VAULT_DUPLICATE_SILENT,

    /** Token und Suchschlüssel sind über die Mandanten eindeutig. */
    VAULT_UNIQUE_ACROSS_TENANTS,

    /** Der Tresor nimmt den Mandanten aus dem Kontext statt aus dem Aufruf. */
    VAULT_CONTEXT_TENANT_WINS,

    VAULT_SCOPE_NOT_CHECKED,
    VAULT_INSERT_ACCEPTS_ZERO_REFS,
    VAULT_INSERT_ACCEPTS_NEGATIVE_REFS,
    VAULT_INSERT_REJECTS_ONE_REF,
    VAULT_ERASE_ACCEPTS_ZERO_LIMIT,
    VAULT_ERASE_ACCEPTS_NEGATIVE_LIMIT,
    VAULT_ERASE_REJECTS_LIMIT_ONE,

    /** `get` nimmt das Token ohne den Attributkontext. */
    VAULT_GET_IGNORES_ATTRIBUTE,

    /** `find` ignoriert die `keyId` des Suchschlüssels. */
    VAULT_FIND_IGNORES_KEY_ID,

    /** `insert` hält nur den ersten Suchschlüssel. */
    VAULT_KEEPS_FIRST_LOOKUP_ONLY,

    /** `addRef` erhöht `refCount` nicht. */
    VAULT_ADDREF_NO_INCREMENT,

    /** `release` entfernt den Eintrag bei `refCount` 0 nicht. */
    VAULT_RELEASE_KEEPS_AT_ZERO,

    /** `release` entfernt den Eintrag schon bei `refCount` 1. */
    VAULT_RELEASE_REMOVES_AT_ONE,

    /** `reseal` lässt die alten Suchschlüssel stehen. */
    VAULT_RESEAL_KEEPS_OLD_LOOKUPS,

    /** `reseal` setzt `refCount` auf 1. */
    VAULT_RESEAL_RESETS_REF_COUNT,

    /** Schreibvorgänge des Tresors wirken schon vor dem Commit der Transaktion. */
    VAULT_WRITES_ESCAPE_TRANSACTION,

    /** `eraseTenant` entfernt die Einträge aller Mandanten. */
    VAULT_ERASE_ALL_TENANTS,

    /** `insert` des Tresors weist ein Duplikat mit einem anderen Code als `UNIQUENESS_VIOLATED` ab. */
    VAULT_DUPLICATE_WRONG_CODE,

    /** `insert` des Tresors weist ein Duplikat ohne `typeId` und `attributeId` des Kontexts ab. */
    VAULT_DUPLICATE_WITHOUT_CONTEXT,

    /** `addRef` für einen unbekannten Eintrag kehrt ohne Ausnahme zurück. */
    VAULT_ADDREF_UNKNOWN_SILENT,

    /** `reseal` für einen unbekannten Eintrag kehrt ohne Ausnahme zurück. */
    VAULT_RESEAL_UNKNOWN_SILENT,

    /** Die Meldung der Ausnahme für einen unbekannten Eintrag nennt die übergebene Siegelung. */
    VAULT_FAILURE_MESSAGE_LEAKS_SEALED,

    /** `release` für einen unbekannten Eintrag wirft. */
    VAULT_RELEASE_UNKNOWN_THROWS,

    /** `release` nimmt den Eintrag zum Token ohne den Attributkontext und senkt dessen `refCount`. */
    VAULT_RELEASE_IGNORES_ATTRIBUTE,

    /** `reseal` nimmt einen Suchschlüssel an, den ein anderer Eintrag des Kontexts trägt. */
    VAULT_RESEAL_ACCEPTS_FOREIGN_LOOKUP,

    /** `eraseTenant` entfernt alle Einträge, ohne `limit` zu beachten. */
    VAULT_ERASE_IGNORES_LIMIT,

    /** `eraseTenant` nennt immer `limit` statt der Zahl der entfernten Einträge. */
    VAULT_ERASE_COUNT_IS_LIMIT,

    /** `eraseTenant` entfernt einen Eintrag mehr als `limit`. */
    VAULT_ERASE_ONE_OVER_LIMIT,

    /** `eraseTenant` entfernt einen Eintrag weniger als `limit`. */
    VAULT_ERASE_ONE_UNDER_LIMIT,

    /** `activeKeyId` nennt auch einen widerrufenen oder kompromittierten Schlüssel als aktiven. */
    ACTIVE_KEY_IGNORES_REVOCATION,

    /** `activeKeyId` nennt auch einen ruhenden Schlüssel als aktiven. */
    ACTIVE_KEY_IGNORES_RETIREMENT,
    RETIRED_KEY_BECOMES_UNREADABLE,

    /** `activeKeyId` nennt auch einen vernichteten Schlüssel als aktiven. */
    ACTIVE_KEY_IGNORES_DESTRUCTION,

    /** `activeKeyId` meldet auch einen Schlüssel unter der Mindestlänge. */
    ACTIVE_KEY_IGNORES_SIZE,

    /** `activeKeyId` liefert einen leeren Text, wenn kein Schlüssel aktiv ist. */
    ACTIVE_KEY_EMPTY_WHEN_NONE,

    /** `keyState` liefert für einen unbekannten Schlüssel einen leeren Zustand statt einer Ausnahme. */
    KEY_STATE_UNKNOWN_EMPTY,

    /** `keyState` wirft für einen vernichteten Schlüssel, statt den Zustand mit `destroyedAt` zu nennen. */
    KEY_STATE_DESTROYED_THROWS,

    /** `get` wirft für einen unbekannten Eintrag. */
    VAULT_GET_THROWS_FOR_UNKNOWN,

    /** `get` liefert für einen unbekannten Eintrag einen leeren Eintrag statt `null`. */
    VAULT_GET_PLACEHOLDER_FOR_UNKNOWN,

    /** `find` wirft für einen unbekannten Eintrag. */
    VAULT_FIND_THROWS_FOR_UNKNOWN,

    /** `get` und `find` werfen, wenn Token oder Suchschlüssel einem anderen Mandanten oder Kontext gehören. */
    VAULT_READ_THROWS_FOR_FOREIGN,

    /** `reseal` weist einen Suchschlüssel ab, den der Eintrag selbst schon trägt. */
    VAULT_RESEAL_REJECTS_OWN_LOOKUP,

    /** `getForUpdate` nennt allein den ersten Suchschlüssel. */
    VAULT_BOUND_DROPS_LOOKUP,

    /** `getForUpdate` nennt `refCount` 1 statt der gespeicherten Zahl. */
    VAULT_BOUND_DROPS_REF_COUNT,

    /** `getForUpdate` endet für einen unbekannten Eintrag mit einer Ausnahme. */
    VAULT_BOUND_THROWS_FOR_UNKNOWN,

    /** `getForUpdate` liefert für einen unbekannten Eintrag einen leeren. */
    VAULT_BOUND_PLACEHOLDER_FOR_UNKNOWN,

    /** `getForUpdate` hält eine Sperre für einen unbekannten Eintrag. */
    VAULT_BOUND_LOCKS_UNKNOWN,

    /** `getForUpdate` prüft Mandant und Kontext nicht. */
    VAULT_BOUND_SCOPE_NOT_CHECKED,

    /** `getForUpdate` liest ohne Sperre. */
    VAULT_BOUND_WITHOUT_LOCK,

    /** `getForUpdate` liefert den Stand von vor dem Warten auf die Sperre. */
    VAULT_BOUND_STALE,

    /** `addRef` übergeht die Sperre des gebundenen Eintrags. */
    VAULT_ADDREF_IGNORES_BINDING,

    /** `release` übergeht die Sperre des gebundenen Eintrags. */
    VAULT_RELEASE_IGNORES_BINDING,

    /** `reseal` übergeht die Sperre des gebundenen Eintrags. */
    VAULT_RESEAL_IGNORES_BINDING,

    /** `eraseTenant` übergeht die Sperre des gebundenen Eintrags. */
    VAULT_ERASE_IGNORES_BINDING,

    /** `get` wartet auf die Sperre des gebundenen Eintrags. */
    VAULT_GET_WAITS_FOR_BINDING,

    /** `find` wartet auf die Sperre des gebundenen Eintrags. */
    VAULT_FIND_WAITS_FOR_BINDING,

    /** `mac` ist nicht stabil. */
    LOOKUP_MAC_NOT_STABLE,

    /** `mac` hat weniger als 256 Bit. */
    LOOKUP_MAC_SHORT,

    /** `mac` hängt nicht von der Eingabe ab. */
    LOOKUP_MAC_IGNORES_INPUT,

    /** `readableKeyIds` nennt den aktiven Schlüssel nicht. */
    LOOKUP_ACTIVE_NOT_READABLE,

    /** Ein neuer aktiver Schlüssel macht den früheren unlesbar. */
    LOOKUP_ROTATION_DROPS_FORMER,

    /** Ein neuer aktiver Schlüssel ändert den `mac` des früheren. */
    LOOKUP_ROTATION_CHANGES_MAC,

    /** `readableKeyIds` und `mac` nutzen die Schlüssel eines anderen Mandanten. */
    LOOKUP_IGNORES_TENANT,

    /** Gleiche `keyId` bedeutet in jedem Mandanten dasselbe Schlüsselmaterial. */
    LOOKUP_SHARED_ACROSS_TENANTS,

    /** `readableKeyIds` liefert bei nicht erreichbarer Verwahrung eine leere Liste. */
    LOOKUP_EMPTY_ON_UNREACHABLE,

    /** `mac` arbeitet bei nicht erreichbarer Verwahrung weiter. */
    LOOKUP_MAC_WORKS_UNREACHABLE,

    /** `readableKeyIds` endet bei ausgefallener Verwahrung mit `Error`. */
    LOOKUP_LIST_ERROR_ON_UNREACHABLE,

    /** `mac` endet bei ausgefallener Verwahrung mit `Error`. */
    LOOKUP_MAC_ERROR_ON_UNREACHABLE,

    /** Ein zweites `append` desselben Schlüssels der Ablage ersetzt den ersten Eintrag. */
    ARCHIVE_LAST_WINS,

    /** Ein zweites `append` desselben Schlüssels der Ablage steht als weiterer Eintrag in `list`. */
    ARCHIVE_DUPLICATE_LISTED,

    /** Die Vermerke gleichen Schlüssels gelten ohne Beachtung der Nutzlast als derselbe. */
    ARCHIVE_PAYLOAD_IGNORED,

    /** `list` des Löschprotokolls nennt `since` selbst nicht. */
    ARCHIVE_SINCE_EXCLUSIVE,

    /** `list` ordnet bei gleichem Zeitpunkt nach der Reihenfolge des Schreibens statt nach dem Schlüssel. */
    ARCHIVE_TIE_BY_INSERTION,

    /** `list` der Vermerke nennt `SET` vor `CLEAR`. */
    ARCHIVE_SET_BEFORE_CLEAR,

    /** Ab der Folgeseite gilt die vorzeichenbehaftete UUID-Ordnung. */
    ARCHIVE_DELETION_CURSOR_SIGNED_UUID,

    /** Vermerke werden nach UTF-16-Einheiten, vorzeichenbehafteten Bytes oder normalisiertem Text geordnet. */
    ARCHIVE_MARK_UTF16_ORDER,
    ARCHIVE_MARK_SIGNED_BYTES,
    ARCHIVE_MARK_NORMALIZED,

    /** Der Cursor verwendet UTF-16, der erste Abruf UTF-8. */
    ARCHIVE_MARK_CURSOR_UTF16,

    /** Vermerke eines Schlüssels und einer Operation bleiben in Einfügereihenfolge. */
    ARCHIVE_MARK_IGNORES_DIGEST_ORDER,

    /** `list` nennt einen `nextCursor`, auch wenn keine weitere Seite folgt. */
    ARCHIVE_CURSOR_ALWAYS,

    /** `list` beachtet `limit` nicht. */
    ARCHIVE_IGNORES_LIMIT,

    /** `list` nennt die Einträge aller Mandanten. */
    ARCHIVE_IGNORES_TENANT,

    /** `list` der Vermerke nennt alle Kategorien. */
    ARCHIVE_IGNORES_CATEGORY,

    /** Ein scheiterndes `append` schreibt den Eintrag dennoch. */
    ARCHIVE_WRITES_ON_FAILURE,

    /** `list` liefert bei nicht lesbarer Ablage eine leere Seite. */
    ARCHIVE_EMPTY_ON_UNREADABLE,

    /** `append` endet beim eingespielten Schreibfehler mit `Error`. */
    ARCHIVE_APPEND_ERROR_ON_FAILURE,

    /** `list` endet bei nicht lesbarer Ablage mit `Error`. */
    ARCHIVE_LIST_ERROR_ON_UNREADABLE,

    /** `purge` entfernt die Vermerke aller Mandanten. */
    ARCHIVE_PURGE_ALL_TENANTS,

    /** `purge` entfernt allein die Kategorie `SOURCE_BLOCK`. */
    ARCHIVE_PURGE_ONE_CATEGORY,

    /** Ein zweites `purge` desselben Mandanten scheitert. */
    ARCHIVE_PURGE_NOT_IDEMPOTENT,

    /** Die Freigabe durch den Anfordernden selbst wird angenommen. */
    REID_SELF_APPROVAL,

    /** Das Double weist die Ablehnung durch den Anfordernden ab. */
    REID_SELF_REJECTED,

    /** Die Ablehnung durch einen anderen Principal derselben Person wird abgewiesen. */
    REID_SAME_PERSON_REJECTED,

    /** Der Anfordernde erhält ohne Identitätsverwaltung eine künstliche Identitätskennung. */
    REID_PLAIN_REQUESTED_IDENTITY,

    /** Der Freigebende erhält ohne Identitätsverwaltung eine künstliche Personenkennung. */
    REID_PLAIN_APPROVED_PERSON,

    /** Die Ausführung liefert alle rückführbaren Attribute des Objekts. */
    REID_EXECUTE_ALL_ATTRIBUTES,

    /** Die Ausführung bevorzugt eine andere Freigabe des Anfordernden. */
    REID_EXECUTE_BY_REQUESTER,

    /** Die Freigabe erweitert die angeforderten Attribute auf alle rückführbaren. */
    REID_APPROVE_ALL_ATTRIBUTES,

    /** Die Freigabe läuft ab `requestedAt` und beginnt mit der Freigabe nicht neu. */
    REID_EXPIRY_FROM_REQUEST,

    /** Eine abgelaufene Freigabe wird nicht als `EXPIRED` geführt. */
    REID_EXPIRED_NOT_MARKED,

    /** `EXPIRED` wird als Rückgabesicht berechnet; der Datensatz bleibt offen. */
    REID_EXPIRED_VIEW_ONLY,

    /** Der jeweilige Befehl erkennt den Ablauf, legt ihn aber nicht dauerhaft ab. */
    REID_DECIDE_EXPIRY_VIEW_ONLY,
    REID_EXECUTE_EXPIRY_VIEW_ONLY,

    /** Der Ablauf wird vor der jeweiligen Prüfung festgestellt, auch wenn sie abweist. */
    REID_READ_OBSERVES_EXPIRY_BEFORE_PERMISSION,
    REID_DECIDE_OBSERVES_EXPIRY_BEFORE_PERMISSION,
    REID_EXECUTE_OBSERVES_EXPIRY_BEFORE_PERMISSION,
    REID_EXECUTE_OBSERVES_EXPIRY_BEFORE_OWNER,

    /** Die Frist wird bei der Ausführung nicht geprüft. */
    REID_EXECUTE_IGNORES_EXPIRY,

    /** `execute` lässt die Freigabe `APPROVED` und liefert den Klartext wieder. */
    REID_EXECUTE_REPEATABLE,

    /** `execute` führt für jeden Principal mit der Berechtigung aus. */
    REID_EXECUTE_BY_ANY_PRINCIPAL,

    /** `decide` verlangt die Berechtigung zur Freigabe nicht. */
    REID_DECIDE_WITHOUT_PERMISSION,

    /** `request` verlangt die Berechtigung nicht. */
    REID_REQUEST_WITHOUT_PERMISSION,

    /** `APPROVE` gelingt auch aus `REJECTED`. */
    REID_APPROVE_AFTER_REJECT,

    /** `REJECT` gelingt auch aus `APPROVED`. */
    REID_REJECT_AFTER_APPROVE,

    /** Ein stabiles Attribut wird zurückgeführt. */
    REID_STABLE_REIDENTIFIED,

    /** Eine Kennung eines anderen Mandanten wird gefunden. */
    REID_IGNORES_TENANT,

    /** Die Frist gilt erst nach `expiresAt`, bei Gleichheit noch nicht. */
    REID_EXPIRY_INCLUSIVE,

    /** `request` und `execute` verlangen das Leserecht nicht. */
    REID_READ_NOT_REQUIRED,

    /** `request` findet das Objekt eines anderen Mandanten. */
    REID_OBJECT_TENANT_IGNORED,

    /** Anfordernder und Freigebender werden allein über die `principalId` verglichen. */
    REID_COMPARES_ID_ONLY,

    /** `request` und `decide` zeichnen die `commandId` nicht auf. */
    REID_COMMAND_ID_IGNORED,

    /** Eine Wiederholung mit anderem Inhalt liefert das frühere Ergebnis statt `COMMAND_ID_CONFLICT`. */
    REID_COMMAND_CONFLICT_IGNORED,

    /** Die Form der `commandId` wird nicht geprüft. */
    COMMAND_ID_FORM_UNCHECKED,

    /** `resume` zeichnet die `commandId` nicht auf. */
    RUN_COMMAND_ID_IGNORED,

    /** `resume` liefert bei anderem Inhalt der `commandId` das frühere Ergebnis. */
    RUN_COMMAND_CONFLICT_IGNORED,

    /** `list` ohne `limit` bildet Seiten zu 50 statt 100. */
    RUN_DEFAULT_LIMIT_WRONG,

    /** `list` des Löschprotokolls ordnet bei gleichem Zeitpunkt nach `UUID.compareTo` statt nach dem Text. */
    ARCHIVE_TIE_BY_SIGNED_UUID,

    /** `list` des Löschprotokolls ordnet bei gleichem Zeitpunkt den zweiten Long der Kennung vorzeichenbehaftet. */
    ARCHIVE_TIE_BY_LOW_BITS_SIGNED,

    /** `execute` findet die Freigabe eines anderen Mandanten. */
    REID_EXECUTE_IGNORES_TENANT,

    /** `read` ist jedem Principal erlaubt. */
    REID_READ_WITHOUT_PERMISSION,

    /** Die Frist verstreicht eine Millisekunde vor `expiresAt`. */
    REID_EXPIRES_EARLY,

    /** `decide` mit `APPROVE` lässt die Freigabe zum Zeitpunkt `expiresAt` selbst noch gelten. */
    REID_APPROVE_EXPIRY_INCLUSIVE,

    /** `decide` mit `REJECT` lässt die Freigabe zum Zeitpunkt `expiresAt` selbst noch gelten. */
    REID_REJECT_EXPIRY_INCLUSIVE,

    /** `request` lässt ein stabiles Attribut zu; erst `execute` weist es mit `REIDENTIFICATION_NOT_POSSIBLE` ab. */
    REID_STABLE_AT_EXECUTE,

    /** `request` weist ein stabiles Attribut mit `REIDENTIFICATION_DENIED` ab. */
    REID_STABLE_WRONG_CODE,

    /** `request` weist allein ab, wenn jedes angeforderte Attribut stabil ist. */
    REID_STABLE_ALL_ONLY,

    /** `request` weist jedes Objekt mit einem stabilen Attribut ab, auch wenn nur andere angefordert sind. */
    REID_STABLE_BY_OBJECT,

    /** `execute` weist einen anderen Principal als den Anfordernden mit `REIDENTIFICATION_DENIED` ab. */
    REID_EXECUTE_OTHER_PRINCIPAL_DENIED_CODE,

    /** `execute` weist eine Freigabe in `REQUESTED` und `REJECTED` mit `ACCESS_DENIED` ab. */
    REID_EXECUTE_UNAPPROVED_ACCESS_DENIED,

    /** `execute` prüft den Zustand vor Berechtigung und Leserecht. */
    REID_EXECUTE_STATE_BEFORE_PERMISSION,

    /** `execute` prüft den Zustand vor dem Anfordernden. */
    REID_EXECUTE_STATE_BEFORE_OWNER,

    /** `execute` prüft die Rückführbarkeit vor dem Anfordernden und vor dem Zustand. */
    REID_EXECUTE_LOST_BEFORE_OWNER,

    /** `execute` prüft die Rückführbarkeit vor dem Zustand. */
    REID_EXECUTE_LOST_BEFORE_STATE,

    /** `request` weist ein nicht rückführbares Attribut ab. */
    REID_REQUEST_REJECTS_LOST,

    /** `decide` weist die Freigabe eines nicht rückführbaren Attributs ab. */
    REID_DECIDE_REJECTS_LOST,

    /** `execute` liefert für ein nicht rückführbares Attribut kein Ergebnis und weist nicht ab. */
    REID_EXECUTE_LOST_PARTIAL,

    /** `execute` setzt die Freigabe auf `USED`, obwohl es ein nicht rückführbares Attribut abweist. */
    REID_EXECUTE_LOST_MARKS_USED,

    /** `execute` weist ein nicht rückführbares Attribut mit `REIDENTIFICATION_GRANT_INVALID` ab. */
    REID_EXECUTE_LOST_WRONG_CODE,

    /** `list` nennt die Läufe nach `UUID.compareTo` statt als vorzeichenlose Folge der 16 Bytes. */
    RUN_LIST_SIGNED_ORDER,

    /** `list` ordnet den zweiten Long der Kennung vorzeichenbehaftet. */
    RUN_LIST_LOW_BITS_SIGNED,

    /** `list` setzt nach dem `nextCursor` mit dem vorzeichenbehafteten Vergleich der Kennung fort. */
    RUN_CURSOR_SIGNED,

    /** `list` nennt die Läufe in der Reihenfolge ihrer Anlage. */
    RUN_LIST_UNSORTED,

    /** `list` nennt einen `nextCursor`, auch wenn kein weiterer Lauf folgt. */
    RUN_CURSOR_ALWAYS,

    /** `list` prüft `limit` nicht. */
    RUN_LIMIT_UNCHECKED,

    /** `list` und `read` zeigen die Läufe aller Mandanten. */
    RUN_IGNORES_TENANT,

    /** `resume` sucht den Lauf, bevor es die Berechtigung prüft. */
    RUN_LOOKUP_BEFORE_PERMISSION,

    /** `resume` genügt die Berechtigung zum Lesen. */
    RUN_RESUME_WITH_READ_PERMISSION,

    /** `resume` setzt jeden Zustand auf `PENDING`. */
    RUN_RESUME_ANY_STATE,

    /** `resume` setzt `processed` auf 0 zurück. */
    RUN_RESUME_RESETS_PROCESSED,
    RUN_RESUME_RESETS_UNREADABLE,

    /** Die Form der `commandId` lässt 129 Zeichen zu. */
    COMMAND_ID_MAX_129,

    /** Die Form der `commandId` weist 128 Zeichen ab. */
    COMMAND_ID_MAX_127,

    /** Die Form der `commandId` lässt die leere Kennung zu. */
    COMMAND_ID_EMPTY_ACCEPTED,

    /** Die Form der `commandId` weist ein Zeichen ab. */
    COMMAND_ID_MIN_TWO,

    /** Die Form der `commandId` lässt jeden Buchstaben und jede Ziffer zu, auch außerhalb von ASCII. */
    COMMAND_ID_UNICODE_WORD,

    /** Die Form der `commandId` lässt den Bereich `A` bis `z` zu, auch `[`, `\` und die Zeichen dazwischen. */
    COMMAND_ID_WIDE_RANGE,

    /** Die Form der `commandId` weist den Doppelpunkt ab. */
    COMMAND_ID_NO_COLON,

    /** Die Form der `commandId` lässt ein Zeilenende am Ende zu. */
    COMMAND_ID_LINE_END_ACCEPTED,

    /** Die Form der `commandId` prüft allein das erste Zeichen. */
    COMMAND_ID_FIRST_CHAR_ONLY,

    /** `request` prüft die Form der `commandId` nicht. */
    REID_REQUEST_FORM_UNCHECKED,

    /** `decide` prüft die Form der `commandId` nicht. */
    REID_DECIDE_FORM_UNCHECKED,

    /** Bei fehlerhafter Kennung prüft die jeweilige Operation zuerst die fachliche Erlaubnis. */
    REID_REQUEST_PERMISSION_BEFORE_FORM,
    REID_DECIDE_PERMISSION_BEFORE_FORM,
    RUN_RESUME_PERMISSION_BEFORE_FORM,

    /** Nach READY prüft `resume` die Form vor dem Vorhandensein des Mandantenkontexts. */
    RUN_RESUME_FORM_BEFORE_CONTEXT,

    /** `request` prüft die Initialisierung nicht. */
    REID_REQUEST_READY_UNCHECKED,

    /** `read` prüft die Initialisierung nicht. */
    REID_READ_READY_UNCHECKED,

    /** `decide` prüft die Initialisierung nicht. */
    REID_DECIDE_READY_UNCHECKED,

    /** `execute` prüft die Initialisierung nicht. */
    REID_EXECUTE_READY_UNCHECKED,

    /** Vor `READY` weist ein Aufrufer ohne Berechtigung mit `ACCESS_DENIED` ab, nicht mit `NOT_INITIALIZED`. */
    REID_READY_AFTER_PERMISSION,

    /** Vor `READY` weist ein Aufruf ohne Mandanten mit `TENANT_CONTEXT_MISSING` ab. */
    REID_READY_AFTER_TENANT,

    /** Vor `READY` weist eine `commandId` falscher Form mit `SCHEMA_VALIDATION_FAILED` ab. */
    REID_READY_AFTER_FORM,

    /** Vor `READY` weist eine unbekannte oder fremde `grantId` mit `ACCESS_DENIED` ab. */
    REID_READY_AFTER_LOOKUP,

    /** `decide` prüft die zugeordnete Identität bei eingebundener Identitätsverwaltung nicht. */
    REID_IDENTITY_UNCHECKED,

    /** `decide` verlangt die zugeordnete Identität auch ohne eingebundene Identitätsverwaltung. */
    REID_IDENTITY_CHECKED_UNBOUND,

    /** `REJECT` verlangt die zugeordnete Identität. */
    REID_IDENTITY_ON_REJECT,

    /** `request` verlangt bei eingebundener Identitätsverwaltung die zugeordnete Identität. */
    REID_IDENTITY_ON_REQUEST,

    /** `execute` verlangt bei eingebundener Identitätsverwaltung die zugeordnete Identität. */
    REID_IDENTITY_ON_EXECUTE,

    /** Die Bedingung der Identität geht der Berechtigung von `decide` vor. */
    REID_IDENTITY_BEFORE_PERMISSION,

    /** Die Bedingung der Identität geht dem Zustand und der Frist von `decide` vor. */
    REID_IDENTITY_BEFORE_STATE,

    /** Die Vier-Augen-Regel geht der Bedingung der Identität vor. */
    REID_IDENTITY_AFTER_FOUR_EYES,

    /** Eine Zuordnung, die die Bedingung nicht erfüllt, ist `IDENTITY_CONTEXT_MISSING` statt `ACCESS_DENIED`. */
    REID_IDENTITY_INACTIVE_MISSING_CODE,

    /** Eine Identität, die nicht `ACTIVE` ist, erfüllt die Bedingung. */
    REID_IDENTITY_INACTIVE_ACCEPTED,

    /** Eine Identität mit fälligem Austritt erfüllt die Bedingung. */
    REID_IDENTITY_LEAVING_ACCEPTED,

    /** Eine Identität einer anderen Art als `PERSON` erfüllt die Bedingung. */
    REID_IDENTITY_ANY_KIND,

    /** Eine Identität, die der Mandant nicht führt, erfüllt die Bedingung. */
    REID_IDENTITY_ABSENT_ACCEPTED,

    /** Die Wiederholung von `APPROVE` prüft die Bedingung der Identität nicht erneut. */
    REID_REPEAT_SKIPS_IDENTITY,

    /** `execute` liefert bei nicht verfügbarem Tresor den Klartext. */
    REID_UNAVAILABLE_IGNORED,

    /** `execute` liefert bei nicht verfügbarem Provider den Klartext. */
    REID_PROVIDER_DOWN_IGNORED,

    /** `execute` weist bei Ausfall mit `REIDENTIFICATION_NOT_POSSIBLE` ab. */
    REID_UNAVAILABLE_WRONG_CODE,

    /** `execute` setzt die Freigabe bei Ausfall auf `USED`. */
    REID_UNAVAILABLE_MARKS_USED,

    /** Der Ausfall geht der Berechtigung von `execute` vor. */
    REID_UNAVAILABLE_BEFORE_PERMISSION,

    /** Die Auflösung läuft vor der Zustandsprüfung; die anschließende Abweisung behält ihren Fehlercode. */
    REID_RESOLUTION_BEFORE_STATE_WITH_SAME_CODE,


    /** Die Wiederholung liefert das Ergebnis ohne die Berechtigung der Wiederholung. */
    REID_REPEAT_SKIPS_PERMISSION,

    /** Die Wiederholung von `request` prüft das Leserecht nicht. */
    REID_REPEAT_SKIPS_READ_RIGHT,

    /** Die Berechtigung der Wiederholung geht dem Vergleich des Inhalts vor. */
    REID_REPEAT_PERMISSION_BEFORE_CONTENT,

    /** Die Wiederholung von `decide` prüft den Zustand der Freigabe erneut. */
    REID_REPEAT_REVALIDATES_STATE,

    /** Die Aufzeichnung gilt ohne die `principalId` des Aufrufers. */
    REID_COMMAND_KEY_WITHOUT_PRINCIPAL,

    /** Die Aufzeichnung gilt ohne den Aussteller des Aufrufers. */
    REID_COMMAND_KEY_WITHOUT_ISSUER,

    /** Die Aufzeichnung gilt ohne den Mandanten des Aufrufers. */
    REID_COMMAND_KEY_WITHOUT_TENANT,

    /** Ein Aufruf, der mit einem Fehler endet, zeichnet seine `commandId` auf. */
    REID_ERROR_RECORDED,

    /** `list` prüft die Initialisierung nicht. */
    RUN_LIST_READY_UNCHECKED,

    /** `read` prüft die Initialisierung nicht. */
    RUN_READ_READY_UNCHECKED,

    /** `resume` prüft die Initialisierung nicht. */
    RUN_RESUME_READY_UNCHECKED,

    /** Vor `READY` weist ein Aufrufer ohne Berechtigung mit `ACCESS_DENIED` ab, nicht mit `NOT_INITIALIZED`. */
    RUN_READY_AFTER_PERMISSION,

    /** Vor `READY` weist ein Aufruf ohne Mandanten mit `TENANT_CONTEXT_MISSING` ab. */
    RUN_READY_AFTER_TENANT,

    /** Vor `READY` weist eine `commandId` falscher Form oder ein falsches `limit` mit `SCHEMA_VALIDATION_FAILED` ab. */
    RUN_READY_AFTER_FORM,

    /** Vor `READY` weist ein unbekannter oder fremder Lauf mit `OBJECT_NOT_FOUND` ab. */
    RUN_READY_AFTER_LOOKUP,

    /** Die Wiederholung von `resume` liefert das Ergebnis ohne die Berechtigung der Wiederholung. */
    RUN_REPEAT_SKIPS_PERMISSION,

    /** Die Berechtigung der Wiederholung von `resume` geht dem Vergleich des Inhalts vor. */
    RUN_REPEAT_PERMISSION_BEFORE_CONTENT,

    /** Die Aufzeichnung von `resume` gilt ohne die `principalId` des Aufrufers. */
    RUN_COMMAND_KEY_WITHOUT_PRINCIPAL,

    /** Die Aufzeichnung von `resume` gilt ohne den Aussteller des Aufrufers. */
    RUN_COMMAND_KEY_WITHOUT_ISSUER,

    /** Die Aufzeichnung von `resume` gilt ohne den Mandanten des Aufrufers. */
    RUN_COMMAND_KEY_WITHOUT_TENANT,

    /** Ein `resume`, das mit einem Fehler endet, zeichnet seine `commandId` auf. */
    RUN_ERROR_RECORDED,

    /** Die Aufzeichnung gilt ohne die Operation: dieselbe `commandId` an `request` und `decide` ist eine. */
    REID_COMMAND_KEY_WITHOUT_OPERATION,

    /** Die Aufzeichnung einer `commandId` gilt ohne Ende. */
    REID_RETENTION_IGNORED,

    /** Die Aufzeichnung einer `commandId` gilt einen Tag statt `COMMAND_ID_RETENTION`. */
    REID_RETENTION_TOO_SHORT,

    /** Die Form der `commandId` weist den Unterstrich ab. */
    COMMAND_ID_NO_UNDERSCORE,

    /** Die Form der `commandId` weist `Z` ab. */
    COMMAND_ID_NO_UPPER_Z,

    /** Die Form der `commandId` weist `z` ab. */
    COMMAND_ID_NO_LOWER_Z,

    /** Die Form der `commandId` weist `A` ab. */
    COMMAND_ID_NO_UPPER_A,
}
