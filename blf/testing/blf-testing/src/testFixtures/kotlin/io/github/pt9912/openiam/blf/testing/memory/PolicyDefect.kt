package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags der Policy-Ports, der Systemrollen und der Verträge nach SPEC-388 Nr. 1 mit
 * Daten. Ein Double ohne [PolicyDefect] erfüllt ihn; mit einem bricht es genau die Zusage, die der Name nennt, und der
 * Fall, der sie prüft, muss rot werden (PolicyViolationTest). Eigene Liste, damit die gemeinsame [Defect] der
 * Persistenz-Ports nicht wächst.
 */
enum class PolicyDefect {
    /** `find` ignoriert den Mandanten der Sicht. */
    VIEW_FIND_IGNORES_TENANT,

    /** `find` meldet Abwesenheit, obwohl der Datenspeicher nicht gelesen werden konnte. */
    VIEW_FIND_OUTAGE_AS_MISSING,

    /** `page` ignoriert den Mandanten der Sicht. */
    VIEW_PAGE_IGNORES_TENANT,

    /** `page` ordnet nach der vorzeichenbehafteten statt der vorzeichenlosen Kennung. */
    VIEW_PAGE_SIGNED_ORDER,

    /** `page` nennt die Kennung `after` noch einmal. */
    VIEW_PAGE_AFTER_INCLUSIVE,

    /** `page` beachtet `limit` nicht. */
    VIEW_PAGE_IGNORES_LIMIT,

    /** `relations` nennt die Beziehung `after` noch einmal. */
    VIEW_RELATIONS_AFTER_INCLUSIVE,

    /** `relations` überspringt hinter `after` die erste Beziehung. */
    VIEW_RELATIONS_SKIP,

    /** `relations` und `count` ignorieren den Mandanten der Sicht. */
    VIEW_RELATIONS_IGNORE_TENANT,

    /** `count` zählt eine Beziehung zu viel. */
    VIEW_COUNT_OFF_BY_ONE,

    /** `relations` und `count` nennen das Ende `TARGET` wie `SOURCE`. */
    VIEW_IGNORES_END,

    /** `dormant` ist auch mit Quelle immer falsch. */
    VIEW_DORMANT_IGNORED,

    /** `dormant` ist ohne Quelle wahr. */
    VIEW_DORMANT_WITHOUT_SOURCE,

    /** Ein unbestimmter Wert fehlt in der Sicht. */
    VIEW_UNDETERMINED_MISSING,

    /** Ein pseudonymisierter Wert steht in der Sicht als Text. */
    VIEW_PSEUDONYM_AS_TEXT,

    /** `equalityForms` ignoriert den Mandanten der Sicht. */
    VIEW_FORMS_IGNORE_TENANT,

    /** `equalityForms` nennt die Formen in der Reihenfolge ihrer Ablage statt aufsteigend nach `keyId`. */
    VIEW_FORMS_UNSORTED,

    /** `valueEqualityForms` nennt die Formen des geltenden Werts statt die unter der genannten Form abgelegten. */
    VIEW_VALUE_FORMS_OF_CURRENT,

    /** `valueEqualityForms` nennt die Formen in der Reihenfolge ihrer Ablage statt aufsteigend nach `keyId`. */
    VIEW_VALUE_FORMS_UNSORTED,

    /** `valueEqualityForms` nennt auch Formen anderer Objekte des Typs. */
    VIEW_VALUE_FORMS_IGNORE_OBJECT,

    /** `valueEqualityForms` nennt Formen eines Attributs auch zu jedem anderen. */
    VIEW_VALUE_FORMS_IGNORE_ATTRIBUTE,

    /** `valueEqualityForms` nennt zu einem Objekt des Mandanten auch Formen anderer Mandanten. */
    VIEW_VALUE_FORMS_IGNORE_TENANT,

    /** `valueEqualityForms` behandelt ein Objekt eines anderen Mandanten als bestehend. */
    VIEW_VALUE_FORMS_OBJECT_IGNORES_TENANT,

    /** `valueEqualityForms` prüft am Attribut ohne abgelegte Formen den Mandanten des Objekts nicht. */
    VIEW_VALUE_FORMS_PLAIN_ATTRIBUTE_IGNORES_TENANT,

    /** `valueEqualityForms` behandelt ein Objekt eines anderen Typs als bestehend. */
    VIEW_VALUE_FORMS_IGNORE_TYPE,

    /** `valueEqualityForms` nennt zu einem fehlenden Objekt die leere Liste. */
    VIEW_VALUE_FORMS_MISSING_AS_EMPTY,

    /** `valueEqualityForms` nennt die Formen im Stand der Bildung der Sicht. */
    VIEW_VALUE_FORMS_STALE,

    /** Eine neue Sicht liest den Stand der ersten. */
    VIEW_STALE_SNAPSHOT,

    /** Die Sicht der Installation führt die Objekte und Beziehungen der Mandanten. */
    VIEW_INSTALLATION_SEES_TENANTS,

    /** Der Entzug einer Zuteilung gilt in jedem Mandanten. */
    ROLE_REVOKE_ALL_TENANTS,

    /** Die Zuteilung gilt für jeden Aussteller. */
    ROLE_IGNORES_ISSUER,

    /** Die Zuteilung gilt in jedem Mandanten. */
    ROLE_IGNORES_TENANT,

    /** Eine einmal gelesene Menge bleibt im Zwischenspeicher. */
    ROLE_CACHED,

    /** Bei nicht erreichbarer Quelle liefert der Provider die Rolle. */
    ROLE_ON_OUTAGE,

    /** Bei nicht erreichbarer Quelle liefert der Provider die zuletzt gelesene Menge. */
    ROLE_STALE_ON_OUTAGE,

    /** Bei nicht erreichbarer Quelle wirft der Provider einen `java.lang.Error`. */
    ROLE_ERROR_ON_OUTAGE,

    /** Der aktuelle Schlüssel bleibt nach einem Wechsel der erste. */
    KEY_CURRENT_STALE,

    /** Ein früherer Schlüssel ist nach einem Wechsel nicht mehr abrufbar. */
    KEY_EARLIER_DROPPED,

    /** `byId` liefert den Schlüssel einer Kennung auch eines anderen Mandanten. */
    KEY_IGNORES_TENANT,

    /** `current` nennt den zuletzt abgelegten Schlüssel eines beliebigen Mandanten. */
    KEY_CURRENT_IGNORES_TENANT,

    /** `current` nennt für einen Mandanten ohne Schlüssel den Schlüssel eines anderen. */
    KEY_CURRENT_FOREIGN_WITHOUT_OWN,

    /** `current` meldet den fehlenden Schlüssel und legt dabei einen an. */
    KEY_PROVISIONS_WHEN_MISSING,

    /** `current` wirft bei fehlendem aktuellem Schlüssel einen Laufzeitfehler. */
    KEY_ERROR_WHEN_MISSING,

    /** `current` verrät bei fehlendem aktuellem Schlüssel fremdes Schlüsselmaterial in der Ausnahme. */
    KEY_EXPOSES_MATERIAL_WHEN_MISSING,

    /** Ein abgelegter Schlüssel ersetzt den Schlüssel gleicher `keyId` in jedem Mandanten. */
    KEY_PUT_REPLACES_IN_ALL_TENANTS,

    /** Der Schlüssel hat 128 statt 256 Bit. */
    KEY_SHORT,

    /** Bei nicht erreichbarer Verwahrung liefert `byId` einen früher gelesenen Schlüssel. */
    KEY_STALE_ON_OUTAGE,

    /** Bei nicht erreichbarer Verwahrung liefert `current` einen Ersatzschlüssel. */
    KEY_SUBSTITUTE_ON_OUTAGE,

    /** Bei nicht erreichbarer Verwahrung wirft der Provider einen `java.lang.Error`. */
    KEY_ERROR_ON_OUTAGE,

    /** Ohne Festlegung gilt `ALLOW`. */
    POLICY_ALLOW_BY_DEFAULT,

    /** Bei nicht auswertbaren Festlegungen gilt `ALLOW`. */
    POLICY_FAIL_OPEN,

    /** Bei nicht auswertbaren Festlegungen gilt `DENY` statt `FAILED`. */
    POLICY_UNAVAILABLE_AS_DENY,

    /** Bei nicht auswertbaren Festlegungen scheitert die Transaktion der `UnitOfWork` mit einer Ausnahme. */
    POLICY_TRANSACTION_FAILS_ON_OUTAGE,

    /** `decideBatch` liefert bei nicht auswertbaren Festlegungen eine Entscheidung zu wenig. */
    POLICY_BATCH_TOO_FEW_ON_OUTAGE,

    /** `decideBatch` liefert bei nicht auswertbaren Festlegungen jede Entscheidung doppelt. */
    POLICY_BATCH_TOO_MANY_ON_OUTAGE,

    /** Bei nicht auswertbaren Festlegungen wirft der Port einen `java.lang.Error`. */
    POLICY_UNAVAILABLE_AS_ERROR,

    /**
     * Keine Verletzung: Bei nicht auswertbaren Festlegungen wirft die Lesesicht beim Bilden, eine nicht lesbare
     * Datenhaltung (SPEC-385 Nr. 6); kein Fall wird rot.
     */
    POLICY_VIEW_THROWS_ON_OUTAGE,

    /** Keine Verletzung: Bei nicht auswertbaren Festlegungen wirft der Port eine Ausnahme; kein Fall wird rot. */
    POLICY_THROWS_ON_OUTAGE,

    /** Die Entscheidung hält ein gelesenes Objekt je Kennung ohne den Mandanten der Sicht. */
    POLICY_READS_OBJECT_ACROSS_TENANTS,

    /** Eine Identität, die die Sicht des Mandanten nicht führt, entscheidet wie eine vorhandene. */
    POLICY_UNKNOWN_IDENTITY_ALLOWED,

    /** Eine Identität gilt als vorhanden, wenn irgendein Mandant sie führt. */
    POLICY_IDENTITY_ACROSS_TENANTS,

    /** Ein Ziel einer Frage `relation.*`, das die Sicht des Mandanten nicht führt, entscheidet wie ein vorhandenes. */
    POLICY_UNKNOWN_TARGET_ALLOWED,

    /** Ein Ziel einer Frage `relation.*` gilt als vorhanden, wenn irgendein Mandant es führt. */
    POLICY_TARGET_ACROSS_TENANTS,

    /** Ein gewöhnlicher Lesefehler liefert `DENY`. */
    POLICY_READ_FAILURE_AS_DENY,

    /** `TransactionFailed` beim Lesen liefert `POLICY_UNAVAILABLE`. */
    POLICY_SWALLOWS_READ_TRANSACTION,

    /** `ScopeViolation` beim Lesen liefert `POLICY_UNAVAILABLE`. */
    POLICY_SWALLOWS_READ_SCOPE,

    /** `Error` beim Lesen liefert `POLICY_UNAVAILABLE`. */
    POLICY_SWALLOWS_READ_ERROR,

    /** Das Objekt im anderen Mandanten ändert allein den Code von `DENY`. */
    POLICY_DENY_LEAKS_CODE,

    /** Das Objekt im anderen Mandanten ändert allein den Modellstand von `DENY`. */
    POLICY_DENY_LEAKS_MODEL,

    /** Jede `DENY`-Antwort nennt denselben fremden Modellstand statt des Stands des Mandanten. */
    POLICY_DENY_MODEL_FROM_OTHER_TENANT,

    /** Der Entzug einer Festlegung trifft die gleiche Festlegung in jedem Mandanten. */
    POLICY_REVOKE_ALL_TENANTS,

    /** Jede Instanz hält eine einmal getroffene Entscheidung. */
    POLICY_DECISION_CACHED,

    /** Die Festlegungen aller Mandanten gelten in jedem. */
    POLICY_IGNORES_TENANT,

    /** `identity.active` falsch wird nicht beachtet. */
    POLICY_INACTIVE_ALLOWED,

    /** `explicit` wird wie nicht gesetzt behandelt. */
    POLICY_EXPLICIT_IGNORED,

    /** Ein unbestimmter oder unbekannter Wert lässt eine Erlaubnis zutreffen. */
    POLICY_UNKNOWN_VALUE_ALLOWS,

    /** Ein unbekannter Wert (`proposedProtected`) lässt ein Verbot nicht zutreffen. */
    POLICY_UNKNOWN_VALUE_NOT_PROHIBITING,

    /** Eine Berechtigung des Aufrufs (`permissions`) gleich der Aktion erlaubt sie. */
    POLICY_PERMISSIONS_ALLOW,

    /** `decideBatch` liefert die Entscheidungen in umgekehrter Reihenfolge. */
    POLICY_BATCH_REVERSED,

    /** `decide` einer Frage mit `HIDE` liefert `DENY`. */
    POLICY_HIDE_AS_DENY,

    /** `attribute.read` ohne Festlegung und ohne `explicit` liefert `DENY`. */
    POLICY_ATTRIBUTE_DEFAULT_DENY,

    /** Die Erlaubnis `object.read` genügt auch für `attribute.read` mit `explicit`. */
    POLICY_EXPLICIT_FROM_OBJECT,

    /** `deleteTenant` entfernt die Festlegungen aller Mandanten. */
    POLICY_DELETE_ALL_TENANTS,

    /** `deleteTenant` entfernt nichts. */
    POLICY_DELETE_NOOP,

    /** Ein zweites `deleteTenant` desselben Mandanten wirft. */
    POLICY_DELETE_NOT_IDEMPOTENT,

    /** `decideInstallation` wertet die Festlegungen der Mandanten aus. */
    POLICY_INSTALLATION_FROM_TENANTS,

    /** `requiresCall` wird nicht beachtet. */
    POLICY_REQUIRES_CALL_IGNORED,

    /** Ein Verbot für ein Objekt trifft `ALL_OF_TYPE` nicht. */
    POLICY_ALL_OF_IGNORES_OBJECT_PROHIBITION,

    /** Die Erlaubnis für ein Objekt genügt `ALL_OF_TYPE`. */
    POLICY_ALL_OF_FROM_OBJECT,

    /** `ANY_OF_TYPE` verlangt die Erlaubnis für den ganzen Typ. */
    POLICY_ANY_OF_NEEDS_TYPEWIDE,

    /** `NEW` ignoriert vorgeschlagene Werte und Ziele. */
    POLICY_PROPOSED_IGNORED,

    /** Die Frage eines Prozesses trifft auch Festlegungen eines anderen Prozesses. */
    POLICY_PROCESS_ANY,

    /** Die Frage eines Principals trifft auch Festlegungen eines Prozesses. */
    POLICY_PRINCIPAL_MATCHES_PROCESS,

    /** `effective` führt die Zuweisungen aller Mandanten einer Identität. */
    EFFECTIVE_IGNORES_TENANT,

    /** `effective` nimmt die Berechtigungen einer Rolle aus der zuletzt angelegten Rolle gleicher Kennung. */
    EFFECTIVE_PERMISSIONS_FROM_OTHER_TENANT,

    /** `effective` wirft für eine Identität, die allein ein anderer Mandant führt. */
    EFFECTIVE_FOREIGN_IDENTITY_REJECTED,

    /** `unended` führt die nicht beendeten Zuweisungen und offenen Anfragen aller Mandanten. */
    UNENDED_IGNORES_TENANT,

    /** `planned` führt die vorgemerkten Zugriffe aller Mandanten. */
    PLANNED_RESERVATIONS_IGNORE_TENANT,

    /** `planned` führt die offenen Anfragen aller Mandanten. */
    PLANNED_REQUESTS_IGNORE_TENANT,

    /** `planned` wirft für eine Identität, die allein ein anderer Mandant führt. */
    PLANNED_FOREIGN_IDENTITY_REJECTED,

    /** `ownersOf` führt die Verantwortlichen einer Rolle in allen Mandanten, die Zahl ist die Länge der Liste. */
    OWNERS_IGNORE_TENANT,

    /** `ownersOf` zählt die Verantwortlichen einer Rolle in allen Mandanten, die Liste ist die des Mandanten. */
    OWNERS_COUNT_IGNORES_TENANT,

    /** `ownersOf` nennt eine Beziehung ruhend, wenn sie in einem beliebigen Mandanten ruhend ist. */
    OWNERS_DORMANT_FROM_OTHER_TENANT,

    /** `ownersOf` wirft für eine Rolle, die allein ein anderer Mandant führt. */
    OWNERS_FOREIGN_ROLE_REJECTED,

    /** `rolesOf` führt die Rollen einer Identität in allen Mandanten, die Zahl ist die Länge der Liste. */
    ROLES_OF_IGNORE_TENANT,

    /** `rolesOf` zählt die Rollen einer Identität in allen Mandanten, die Liste ist die des Mandanten. */
    ROLES_OF_COUNT_IGNORES_TENANT,

    /** Der Guard wertet die Beziehungsarten der Modelle aller Mandanten aus. */
    GUARD_IGNORES_TENANT,

    /** Der Guard hält die Entscheidung zu Beziehungsart, Objekt und Identität ohne den Mandanten. */
    GUARD_CACHES_BY_CHANGE,

    /** `check` löst einen Stand allein nach `packageId` und Version in jedem Mandanten auf. */
    COMPILER_IGNORES_SCOPE,

    /** `check` löst einen Stand im Mandanten allein nach `packageId` und Version auf. */
    COMPILER_IGNORES_DIGEST,

    /** `check` wirft für einen Stand, den allein ein anderer Mandant führt. */
    COMPILER_FOREIGN_STAND_REJECTED,

    /** `rightsRelevant` vereinigt die Kennungen der Stände gleicher `packageId` aller Mandanten. */
    COMPILER_RIGHTS_FROM_OTHER_TENANT,

    /** `preview` rechnet mit dem zuletzt aktivierten Stand eines beliebigen Mandanten. */
    PREVIEW_STAND_FROM_OTHER_TENANT,

    /** `preview` nennt ein Objekt gleicher Kennung auch aus den anderen Mandanten. */
    PREVIEW_AFFECTED_ACROSS_TENANTS,

    /** `preview` nennt eine Neuberechnung ausstehend, wenn sie für die Kennung in einem Mandanten aussteht. */
    PREVIEW_PENDING_FROM_ANY_TENANT,

    /** `preview` nennt `before` bei ausstehender Neuberechnung aus dem gespeicherten Wert statt aus der Eingabe. */
    PREVIEW_PENDING_USES_STORED,

    /** `preview` schreibt den Wert nach der Änderung in das Objekt des eigenen Mandanten. */
    PREVIEW_WRITES_IN_OWN_TENANT,

    /** `preview` schreibt den Wert nach der Änderung in die Objekte gleicher Kennung anderer Mandanten. */
    PREVIEW_WRITES_IN_ALL_TENANTS,

    EFFECTIVE_END_INCLUSIVE,
    UNENDED_SKIPS_APPROVED,
    PLANNED_IGNORES_EXCLUSION,
    PLANNED_EXCLUDES_AFTER_UNION,

    /** `effective` liefert auch beendete Zuweisungen. */
    EFFECTIVE_INCLUDES_ENDED,

    /** `unended` liefert auch beendete Zuweisungen. */
    UNENDED_INCLUDES_ENDED,

    /** Eine Zuweisung gilt als beendet, wenn eine mit ihrer Kennung in irgendeinem Mandanten beendet ist. */
    ENDED_STATE_FROM_OTHER_TENANT,

    /** `planned` liefert auch bestehende Zugriffe. */
    PLANNED_INCLUDES_EXISTING,

    /** `planned` liefert auch beendete Zugriffe. */
    PLANNED_INCLUDES_ENDED,

    /** Ein Zugriff gilt als vorgemerkt, wenn er in keinem Mandanten bestehend oder beendet ist. */
    PLANNED_STATE_FROM_OTHER_TENANT,

    OWNERS_DORMANT_FROM_ANY_PRINCIPAL,

    GUARD_ACCEPTS_OTHER_INSTANCE,
    GUARD_ACCEPTS_OTHER_TRANSACTION,
    GUARD_REUSES_HANDLE,
    GUARD_READS_BEFORE_INSTANCE_REJECTION,
    GUARD_READS_BEFORE_TRANSACTION_REJECTION,
    GUARD_READS_BEFORE_REUSE_REJECTION,
    GUARD_HANDLE_DIAGNOSTIC_HAS_ID,
    GUARD_ACCEPTS_FOREIGN_REFERENCE,
    GUARD_REPORTS_ALL_ACTORS,
    GUARD_REPORTS_ACTORS_WITHOUT_MODEL,

    /** Der Guard wertet `unknown` nicht aus. */
    GUARD_IGNORES_UNKNOWN,

    /** Der Guard prüft neben bekannten Handelnden trotz `unknown` allein diese. */
    GUARD_UNKNOWN_KEEPS_TO_ACTORS,

    /** Ein Eintrag mit `onlyBy` nimmt seine Identität trotz `unknown` aus. */
    GUARD_ONLY_BY_DESPITE_UNKNOWN,

    /** Eine leere Liste der Handelnden gilt als unbekannt. */
    GUARD_EMPTY_ACTORS_UNKNOWN,

    /** `unknown` weist jede Änderung ab. */
    GUARD_UNKNOWN_ALWAYS_REJECTS,

    /** Die Suche bei `unknown` liest jeden Mandanten. */
    GUARD_UNKNOWN_SEARCHES_FOREIGN,

    /** Die Suche bei `unknown` lässt Regeln ohne Weg aus. */
    GUARD_UNKNOWN_SKIPS_PATHLESS,

    /** `unknown` gilt in jedem Kontext. */
    GUARD_UNKNOWN_ANYWHERE,

    COMPILER_REQUIRES_RECEIPT,
    COMPILER_PERSISTS_CANDIDATE,

    PREVIEW_ACCEPTS_FOREIGN_REFERENCE,
    PREVIEW_REUSES_DORMANT_VALUES,
    PREVIEW_LIMIT_EXCLUSIVE,
    PREVIEW_CHANGES_VERSION,
    PREVIEW_CREATES_JOB,
    PREVIEW_REMOVES_JOBS_IN_OWN_TENANT,
    PREVIEW_CREATES_EVENT,
    PREVIEW_CREATES_AUDIT,

    /** `preview` liefert `MissingInput`, sobald ein Eintrag eine Liste trägt. */
    PREVIEW_LIST_AS_MISSING,

    /** `preview` liefert für jede Liste `TypedValue.Integer` ihres ersten Elements. */
    PREVIEW_LIST_AS_SCALAR,
}
