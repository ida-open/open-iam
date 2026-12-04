package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags der Policy-Ports und der Systemrollen. Ein Double ohne [PolicyDefect] erfüllt
 * ihn; mit einem bricht es genau die Zusage, die der Name nennt, und der Fall, der sie prüft, muss rot werden
 * (PolicyViolationTest). Eigene Liste, damit die gemeinsame [Defect] der Persistenz-Ports nicht wächst.
 */
enum class PolicyDefect {
    /** `find` ignoriert den Mandanten der Sicht. */
    VIEW_FIND_IGNORES_TENANT,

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
}
