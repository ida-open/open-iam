package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags von `PolicyQueryPort` für `check`, `explain`, `objects`, `identities` und die
 * Vollständigkeit von `rightsRelevant`. Ein Double ohne [PolicyQueryAnswerDefect] erfüllt ihn; mit einem bricht es
 * genau die Zusage, die der Name nennt, und das Szenario, das sie prüft, muss rot werden
 * (PolicyQueryAnswerViolationTest). Eigene Liste neben [PolicyQueryDefect], die `checkModel` und `simulate` hält.
 */
enum class PolicyQueryAnswerDefect {
    /** `rightsRelevant` lässt das Attribut `owners` beim Schritt `roleOwner` aus. */
    RIGHTS_OWNERS_MISSING,

    /** `rightsRelevant` lässt die Relationsart `roleOwner` aus. */
    RIGHTS_ROLE_OWNER_MISSING,

    /** `rightsRelevant` lässt die Relationsart `reviewer` aus. */
    RIGHTS_REVIEWER_MISSING,

    /** `rightsRelevant` nennt `reviewer` auch als Attribut. */
    RIGHTS_REVIEWER_AS_ATTRIBUTE,

    /** `rightsRelevant` nennt von einem berechneten Attribut nur, was es selbst liest, nicht transitiv. */
    RIGHTS_CALCULATED_DIRECT_ONLY,

    /** `rightsRelevant` nennt von einem berechneten Attribut nichts, was seine Berechnung liest. */
    RIGHTS_CALCULATED_MISSING,

    /** `rightsRelevant` nennt auch, was ein berechnetes Attribut liest, das keine Regel nennt. */
    RIGHTS_UNREAD_CALCULATED,

    /** Die eigene Identität des Aufrufers wird wie eine abwesende ausgewertet. */
    ASK_OWN_AS_ABSENT,

    /** `SELF` wird wie eine abwesende Identität ausgewertet. */
    SELF_AS_ABSENT,

    /** Für eine abwesende Identität zählen Regeln mit `call.*` oder `principal.*` mit. */
    ABSENT_CALLER_RULES_CONSIDERED,

    /** Für eine abwesende Identität bleibt `ALLOW` statt `POSSIBLE`. */
    ABSENT_ALLOW_STAYS,

    /** `complete` ist für eine abwesende Identität wahr. */
    ABSENT_COMPLETE,

    /** `unconsidered` steht in der Reihenfolge der Regeln. */
    UNCONSIDERED_UNSORTED,

    /** `unconsidered` nennt auch Regeln anderer Aktionen. */
    UNCONSIDERED_OTHER_ACTIONS,

    /** `unconsidered` nennt auch Regeln anderer Typen. */
    UNCONSIDERED_OTHER_TYPES,

    /** Eine allein unberücksichtigte Erlaubnis ergibt `POSSIBLE` statt `DENY`. */
    UNCONSIDERED_ALLOWANCE_COUNTS,

    /** `unconsidered` lässt unberücksichtigte Verbote aus. */
    UNCONSIDERED_PROHIBITION_MISSING,

    /** Ein allein unberücksichtigtes Verbot lässt `complete` wahr und `ALLOW` stehen, `unconsidered` nennt es. */
    UNCONSIDERED_PROHIBITION_KEEPS_ALLOW,

    /** `HIDE` endet als `DENY`. */
    DECISION_HIDE_AS_DENY,

    /** Eine Erlaubnis sticht ein Verbot. */
    DECISION_ALLOWANCE_BEATS_PROHIBITION,

    /** Die Entscheidung nennt `model` nicht. */
    DECISION_WITHOUT_MODEL,

    /** `policy.query` wird nicht verlangt. */
    QUERY_UNCHECKED,

    /** `policy.query` wird auch für den Aufrufer selbst verlangt. */
    QUERY_FOR_SELF,

    /** Ein Verbot für `policy.query` zählt nicht. */
    QUERY_PROHIBITION_IGNORED,

    /** Ein Eintrag ohne `policy.query` bricht `check` als Ganzes ab. */
    QUERY_FAILS_THE_CALL,

    /** Eine nicht aktive Identität wird wie eine aktive entschieden. */
    INACTIVE_IGNORED,

    /** Die Erklärung nennt `identityStatus` nicht. */
    INACTIVE_STATUS_MISSING,

    /** Die Erklärung nennt `identityStatus` auch für eine aktive Identität. */
    INACTIVE_STATUS_ON_ACTIVE,

    /** Die Erklärung einer nicht aktiven Identität nennt `NO_PERMIT`. */
    INACTIVE_REASON,

    /** Die Erklärung einer nicht aktiven Identität nennt `ACCESS_DENIED`. */
    INACTIVE_CODE,

    /** `check` liefert die Ergebnisse in umgekehrter Reihenfolge. */
    CHECK_REVERSED,

    /** `check` lässt das Ergebnis des letzten Eintrags aus. */
    CHECK_DROPS_LAST,

    /** `check` nimmt jede Zahl von Einträgen. */
    CHECK_BATCH_UNLIMITED,

    /** `check` weist schon `POLICY_BATCH_MAX` Einträge ab. */
    CHECK_BATCH_REJECTS_MAX,

    /** `check` nimmt einen Eintrag mehr als `POLICY_BATCH_MAX`. */
    CHECK_BATCH_MAX_PLUS_ONE,

    /** `check` weist eine leere Liste ab. */
    CHECK_BATCH_EMPTY_REJECTED,

    /** `matched` nennt allein die Regeln der Art, die entscheidet. */
    MATCHED_ONLY_DECIDING,

    /** `matched` nennt allein die erste zutreffende Regel. */
    MATCHED_FIRST_ONLY,

    /** `matched` nennt Regeln, die auf andere Objekte zutreffen. */
    MATCHED_OBJECT_IGNORED,

    /** `reason` `NO_PERMIT` steht bei jedem `DENY`. */
    REASON_ALWAYS,

    /** `reason` `NO_PERMIT` fehlt. */
    REASON_NEVER,

    /** `reason` `NO_PERMIT` steht auch bei `ALLOW`. */
    REASON_ON_ALLOW,

    /** `limits.depth` ist immer 0. */
    DEPTH_ZERO,

    /** `limits.depth` zählt einen Schritt zu viel. */
    DEPTH_PLUS_ONE,

    /** Bei `POLICY_MAX_DEPTH` ist `limits.depth` die Grenze plus eins. */
    LIMIT_DEPTH_OFF_BY_ONE,

    /** Bei `POLICY_MAX_EFFORT` ist `limits.effort` die Grenze minus eins. */
    LIMIT_EFFORT_OFF_BY_ONE,

    /** Ein Ende mit `FAILED` trägt keinen Code. */
    LIMIT_CODE_LOST,

    /** Ein Ende mit `FAILED` ist `ALLOW`. */
    LIMIT_FAILED_ALLOWS,

    /** `matched` nennt `path` nie. */
    PATH_MISSING,

    /** Eine Regel ohne Beziehungsweg trägt einen leeren `path`. */
    PATH_ON_PLAIN,

    /** `path` beginnt bei der Identität statt beim Objekt. */
    PATH_FROM_IDENTITY,

    /** `path` nennt jeden Schritt als `FORWARD`. */
    PATH_DIRECTION_LOST,

    /** Eine Regel mit einem Weg, der nicht besteht, trifft zu. */
    PATH_NOT_REQUIRED,

    /** Eine Regel mit einem Weg, der besteht und nicht an der Identität endet, trifft zu. */
    PATH_END_NOT_CHECKED,

    /** Die Kandidaten stehen in der Reihenfolge ihrer Anlage. */
    LIST_UNSORTED,

    /** Die Kandidaten stehen absteigend. */
    LIST_DESCENDING,

    /** Ein nicht lesbarer Kandidat wird wie ein lesbarer behandelt. */
    LIST_UNREADABLE_LISTED,

    /** Ein Verbot gilt für die Auswahl der Kandidaten nicht. */
    LIST_PROHIBITION_IGNORED,

    /** `restrictedToReadable` ist falsch. */
    LIST_NOT_RESTRICTED,

    /** Die Liste nennt `model` nicht. */
    LIST_WITHOUT_MODEL,

    /** Ein Kandidat mit `POSSIBLE` wird nicht gelistet. */
    LIST_POSSIBLE_DROPPED,

    /** Die Liste über den Aufrufer selbst wertet wie über eine abwesende Identität. */
    LIST_SELF_AS_ABSENT,

    /** In `identities` wertet die Liste die Identität des Aufrufers wie eine abwesende aus. */
    LIST_CALLER_IDENTITY_AS_ABSENT,

    /** In `objects` wertet die Liste über die eigene Identität des Aufrufers wie über eine abwesende. */
    LIST_OWN_IDENTITY_AS_ABSENT,

    /** `nextCursor` fehlt immer. */
    PAGE_CURSOR_NEVER,

    /** `nextCursor` steht immer. */
    PAGE_CURSOR_ALWAYS,

    /** `nextCursor` steht bei einer vollen Seite, auch wenn kein Kandidat folgt. */
    PAGE_CURSOR_ON_FULL_PAGE,

    /** Die nächste Seite beginnt bei dem Kandidaten, bei dem die vorige endete. */
    PAGE_REPEATS_LAST,

    /** Eine leere Liste trägt `nextCursor`. */
    PAGE_EMPTY_HAS_CURSOR,

    /** Ein `limit` von 0 wird angenommen. */
    LIMIT_ZERO_ACCEPTED,

    /** Ein negatives `limit` wird angenommen. */
    LIMIT_NEGATIVE_ACCEPTED,

    /** Ein `limit` über der Grenze wird angenommen. */
    LIMIT_ABOVE_MAX_ACCEPTED,

    /** Ein `limit` genau an der Grenze wird abgewiesen. */
    LIMIT_MAX_REJECTED,

    /** Ohne `limit` gilt keine Grenze. */
    LIMIT_DEFAULT_UNBOUNDED,

    /** Ohne `limit` gilt 101. */
    LIMIT_DEFAULT_PLUS_ONE,

    /** Eine Seite prüft jeden Kandidaten. */
    SCAN_UNBOUNDED,

    /** Eine Seite prüft einen Kandidaten mehr als `POLICY_QUERY_SCAN_SIZE`. */
    SCAN_PLUS_ONE,

    /** Eine Seite prüft einen Kandidaten weniger als `POLICY_QUERY_SCAN_SIZE`. */
    SCAN_MINUS_ONE,

    /** Eine leere Seite ohne gelisteten Kandidaten trägt kein `nextCursor`. */
    SCAN_EMPTY_PAGE_ENDS,

    /** Ein Kandidat, dessen Entscheidung scheitert, wird übergangen. */
    FAIL_PARTIAL,

    /** Der Abruf scheitert immer mit `POLICY_UNAVAILABLE`. */
    FAIL_CODE_GENERIC,

    /** Scheitert die Lesbarkeit, gilt der Kandidat als nicht lesbar. */
    FAIL_READABILITY_SKIPPED,

    /** Die Entscheidung eines nicht lesbaren Kandidaten wird gestellt und scheitert. */
    FAIL_UNREADABLE_DECIDED,

    /** `attribute.*` verlangt `attributeId` nicht. */
    FORM_ATTRIBUTE_UNCHECKED,

    /** `calculated.value.*` verlangt `attributeId` nicht. */
    FORM_CALCULATED_UNCHECKED,

    /** `relation.*` verlangt `relationTypeId` nicht. */
    FORM_RELATION_TYPE_UNCHECKED,

    /** `relation.*` verlangt `targetId` nicht. */
    FORM_TARGET_UNCHECKED,

    /** Ohne aktives Modell ist die Entscheidung `ALLOW`. */
    NO_MODEL_ALLOWS,

    /** Ohne aktives Modell nennt die Liste die Kandidaten. */
    NO_MODEL_LISTS,

    /** Ohne aktives Modell nennt die Antwort ein `model`. */
    NO_MODEL_NAMES_MODEL,

    /** Eine abwesende Identität gilt ohne Regel mit `call.*` oder `principal.*` als vollständig: `ALLOW` bleibt. */
    ABSENT_WITHOUT_RULE_COMPLETE,

    /** Ein Eintrag ohne `policy.query` trägt `complete` wahr. */
    REFUSED_COMPLETE,

    /** Bei `FAILED` ist `complete` wahr, auch über eine abwesende Identität. */
    FAILED_COMPLETE,

    /** Bei `FAILED` nennt die Erklärung `matched`. */
    FAILED_MATCHED,

    /** Bei `FAILED` nennt die Erklärung `reason` `NO_PERMIT`. */
    FAILED_REASON,

    /** Bei `FAILED` über eine abwesende Identität nennt die Entscheidung `unconsidered` nicht. */
    FAILED_UNCONSIDERED_EMPTY,

    /** Für eine nicht aktive Identität ist `complete` wahr. */
    INACTIVE_COMPLETE,

    /** Die Erklärung einer nicht aktiven Identität nennt `matched` der zutreffenden Regeln. */
    INACTIVE_MATCHED,

    /** Die Entscheidung einer nicht aktiven abwesenden Identität nennt `unconsidered` nicht. */
    INACTIVE_UNCONSIDERED_EMPTY,

    /** Die Erklärung einer nicht aktiven Identität zählt `limits`. */
    INACTIVE_LIMITS,

    /** `matched` steht in der Reihenfolge der Regeln. */
    MATCHED_UNSORTED,

    /** `matched` steht nach `ruleId` ohne Unterschied von Groß- und Kleinschreibung. */
    MATCHED_CASE_INSENSITIVE,

    /** `matched` steht nach `ruleId` in der Reihenfolge der UTF-16-Einheiten statt der Bytefolge von UTF-8. */
    MATCHED_UTF16_ORDER,

    /** `matched` nennt `permission` nie. */
    MATCHED_PERMISSION_LOST,

    /** `matched` nennt `permission` auch bei einer Regel ohne Berechtigung. */
    MATCHED_PERMISSION_INVENTED,

    /** `matched` nennt `roleId` auch bei einer Regel ohne Berechtigung. */
    MATCHED_ROLE_ON_PLAIN,

    /** `matched` nennt je Berechtigung einen Eintrag statt je Regel. */
    MATCHED_PER_PERMISSION,

    /** `matched` nennt auch die Regeln, die für eine abwesende Identität unberücksichtigt bleiben. */
    MATCHED_UNCONSIDERED_LISTED,

    /** Bei `REVERSE` tauschen `fromId` und `toId`. */
    PATH_REVERSE_SWAPPED,

    /** `limits.depth` ist die Länge von `path`, nicht die Summe der Tiefen beider Seiten. */
    DEPTH_IS_PATH_LENGTH,

    /** Die Suche erweitert die Seite mit mehr Beziehungen am nächsten Schritt zuerst. */
    SIDE_WITH_MORE_RELATIONS,

    /** `check` prüft die Angaben `attributeId`, `relationTypeId` und `targetId` nicht. */
    CHECK_FORM_UNCHECKED,

    /** `explain` prüft die Angaben `attributeId`, `relationTypeId` und `targetId` nicht. */
    EXPLAIN_FORM_UNCHECKED,

    /** `check` entscheidet einen Eintrag mit fehlender Angabe als `DENY` mit `SCHEMA_VALIDATION_FAILED`. */
    CHECK_FORM_AS_ENTRY,

    /** `check` fragt `policy.query` je Eintrag vor der Form der folgenden Einträge und bricht ab. */
    CHECK_QUERY_BEFORE_FORM,

    /** `explain` prüft die Form vor `policy.query`. */
    EXPLAIN_FORM_BEFORE_QUERY,

    /** `objects` und `identities` prüfen Form und `limit` vor `policy.query`. */
    LIST_FORM_BEFORE_QUERY,

    /** `identities` ohne aktives Modell ist eine leere Liste. */
    NO_MODEL_IDENTITIES_EMPTY,

    /** `objects` über eine andere Identität ohne aktives Modell ist eine leere Liste. */
    NO_MODEL_OTHER_EMPTY,

    /** Eine nicht aktive Identität des Aufrufers wird zugelassen. */
    CALLER_INACTIVE_ALLOWED,

    /** Eine nicht aktive Identität des Aufrufers wird für `SELF` und die eigene Identität zugelassen. */
    CALLER_INACTIVE_OWN_ALLOWED,

    /** `check` und `explain` entscheiden für eine nicht aktive Identität des Aufrufers `DENY`. */
    CALLER_INACTIVE_AS_DENY,

    /** Eine nicht aktive Identität des Aufrufers wird erst nach der Form abgewiesen. */
    CALLER_INACTIVE_AFTER_FORM,

    /** `check` ohne aktives Modell im Geltungsraum entscheidet nach dem aktiven Stand eines anderen Geltungsraums. */
    ACTIVE_FALLS_BACK_CHECK,

    /** `explain` ohne aktives Modell im Geltungsraum erklärt nach dem aktiven Stand eines anderen Geltungsraums. */
    ACTIVE_FALLS_BACK_EXPLAIN,

    /** `objects` ohne aktives Modell im Geltungsraum liest den aktiven Stand eines anderen Geltungsraums. */
    ACTIVE_FALLS_BACK_OBJECTS,

    /** `identities` ohne aktives Modell im Geltungsraum liest den aktiven Stand eines anderen Geltungsraums. */
    ACTIVE_FALLS_BACK_IDENTITIES,

    /** `limits.depth` ist die Tiefe der Seite des Objekts allein, nicht die Summe beider Seiten. */
    DEPTH_OBJECT_SIDE_ONLY,

    /** `identities` mit dem Aufrufer als einzigem Kandidaten ist vollständig. */
    LIST_CALLER_ONLY_COMPLETE,

    /** `objects` und `identities` nennen Kandidaten aller Mandanten. */
    LIST_IGNORES_TENANT,
}
