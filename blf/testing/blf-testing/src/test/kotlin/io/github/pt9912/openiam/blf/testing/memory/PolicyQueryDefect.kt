package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags von `PolicyQueryPort` für `checkModel` und `simulate`. Ein Double ohne
 * [PolicyQueryDefect] erfüllt ihn; mit einem bricht es genau die Zusage, die der Name nennt, und das Szenario, das sie
 * prüft, muss rot werden (PolicyQueryViolationTest). Eigene Liste, damit [PolicyDefect] nicht wächst.
 */
enum class PolicyQueryDefect {
    /** `rightsRelevant` nennt die Kennungen in der Reihenfolge der Regeln. */
    RIGHTS_UNSORTED,

    /** `rightsRelevant` nennt eine Kennung so oft, wie Regeln sie nennen. */
    RIGHTS_DUPLICATES,

    /** `rightsRelevant` lässt die Attribute aus. */
    RIGHTS_ATTRIBUTES_MISSING,

    /** `rightsRelevant` lässt die Relationsarten aus. */
    RIGHTS_RELATIONS_MISSING,

    /** `rightsRelevant` lässt die Berechtigungsnamen aus. */
    RIGHTS_PERMISSIONS_MISSING,

    /** `contentErrors` bleibt leer. */
    ERRORS_DROPPED,

    /** `contentErrors` nennt die `ruleId` nicht. */
    ERRORS_WITHOUT_RULE_ID,

    /** `contentErrors` nennt den Feldpfad nicht. */
    ERRORS_WITHOUT_FIELD_PATH,

    /** `contentErrors` nennt immer `RULE_PACKAGE_REJECTED`. */
    ERRORS_CODE_GENERIC,

    /** `contentErrors` nennt den Wert am Feld im Feldpfad. */
    ERRORS_LEAK_VALUE,

    /** `contentErrors` steht in der Reihenfolge der Verstöße des Modells. */
    ERRORS_UNSORTED,

    /** `contentErrors` steht absteigend. */
    ERRORS_DESCENDING,

    /** `contentErrors` nennt einen gleichen Eintrag so oft, wie das Modell ihn meldet. */
    ERRORS_DUPLICATES,

    /** `contentErrors` vergleicht Text nach UTF-16 statt nach der Bytefolge in UTF-8. */
    ERRORS_UTF16_ORDER,

    /** `contentErrors` stellt ein fehlendes `ruleId` bzw. `fieldPath` hinter die vorhandenen. */
    ERRORS_MISSING_LAST,

    /** `contentErrors` ordnet nach `ruleId`, `code`, `fieldPath`. */
    ERRORS_CODE_BEFORE_FIELD,

    /** `contentErrors` ordnet den `code` nach der Reihenfolge der Konstanten statt nach dem Namen. */
    ERRORS_CODE_BY_ORDINAL,

    /** `testResults` führt die Prüffälle auch bei einem Modell mit Inhaltsfehler aus. */
    RESULTS_WITH_CONTENT_ERRORS,

    /** `testResults` steht nach `caseId` geordnet statt in der Reihenfolge der Fälle. */
    RESULTS_SORTED,

    /** `passed` ist immer wahr. */
    RESULTS_PASSED_ALWAYS,

    /** `FAILED` besteht. */
    RESULTS_FAILED_PASSES,

    /** `actual` nennt das erwartete Ergebnis. */
    RESULTS_ACTUAL_IS_EXPECTED,

    /** Ein nicht auswertbarer Fall endet als `DENY` statt `FAILED`. */
    RESULTS_FAILED_AS_DENY,

    /** `HIDE` endet als `DENY`. */
    RESULTS_HIDE_AS_DENY,

    /** Ein Prüffall mit `actual` `HIDE` besteht immer. */
    RESULTS_HIDE_PASSES,

    /** `checkModel` verlangt keine Erlaubnis. */
    CHECK_PERMISSION_UNCHECKED,

    /** `checkModel` verlangt die Erlaubnis auch ohne aktives Modell. */
    CHECK_PERMISSION_WITHOUT_ACTIVE,

    /** `checkModel` löst die Referenz vor der Berechtigung auf. */
    CHECK_FORM_BEFORE_PERMISSION,

    /** Ein Verbot für `policy.model.simulate` zählt für `checkModel` und `simulate` nicht. */
    PERMISSION_PROHIBITION_IGNORED,

    /** Der `digest` der Referenz wird nicht verglichen. */
    REF_DIGEST_IGNORED,

    /** Die `version` der Referenz wird nicht verglichen. */
    REF_VERSION_IGNORED,

    /** Die Referenz findet Stände aller Geltungsräume. */
    REF_SCOPE_IGNORED,

    /** Ein Stand mit Regelpaket gilt als Modell ohne Regeln. */
    REF_RULE_PACKAGE_ACCEPTED,

    /** Ein unbekannter Stand gilt als Modell ohne Regeln. */
    REF_UNKNOWN_ACCEPTED,

    /** Eine Kennung der Referenz darf höchstens 63 Zeichen lang sein. */
    REF_LENGTH_SHORT,

    /** Eine Kennung der Referenz darf allein Buchstaben und Ziffern tragen. */
    REF_PATTERN_NARROW,

    /** `simulate` liefert die Ergebnisse in umgekehrter Reihenfolge. */
    SIM_REVERSED,

    /** `simulate` lässt das Ergebnis des letzten Eintrags aus. */
    SIM_DROPS_LAST,

    /** `differs` ist immer falsch. */
    SIM_DIFFERS_NEVER,

    /** `differs` ist immer wahr. */
    SIM_DIFFERS_ALWAYS,

    /** `active` trägt die Entscheidung des Entwurfs. */
    SIM_ACTIVE_FROM_DRAFT,

    /** `active` nennt den Stand des aktiven Modells nicht. */
    SIM_ACTIVE_WITHOUT_MODEL,

    /** `simulate` macht den Entwurf zum aktiven Stand. */
    SIM_ACTIVATES_DRAFT,

    /** `active` steht auch, wenn die Auswertung gegen den aktiven Stand `FAILED` ist: als `DENY`. */
    SIM_ACTIVE_ALWAYS_PRESENT,

    /** `active` fehlt für einen Typ, den keine Regel des aktiven Stands nennt, statt `DENY` zu sein. */
    SIM_ACTIVE_ABSENT_WITHOUT_RULE,

    /** `draft` trägt kein `model`. */
    SIM_DRAFT_WITHOUT_MODEL,

    /** `draft` nennt den aktiven Stand als `model`. */
    SIM_DRAFT_MODEL_IS_ACTIVE,

    /** `differs` ist ohne `active` falsch, wenn der Entwurf `DENY` liefert. */
    SIM_ABSENT_NOT_DIFFERS,

    /** Eine Regel mit `process` gilt auch für die Frage eines Principals. */
    PROCESS_RULE_FOR_PRINCIPALS,

    /** Eine Erlaubnis mit `process` gilt für jeden Prozess. */
    PROCESS_ANY,

    /** Eine Erlaubnis ohne `process` gilt für einen Prozess. */
    PROCESS_PLAIN_ALLOWANCE,

    /** Ein Verbot gilt nie für die Frage eines Prozesses. */
    PROCESS_PROHIBITION_SKIPPED,

    /** Ein Verbot gilt für jeden Prozess, auch mit anderem `process`. */
    PROCESS_PROHIBITION_ANY,

    /** Der Eintrag eines Prozesses trägt `complete` falsch. */
    PROCESS_INCOMPLETE,

    /** Ein Eintrag, der sich nicht treffen lässt, bricht den Aufruf ab. */
    UNDECIDABLE_THROWS,

    /** Ein Eintrag, der sich nicht treffen lässt, ist `ALLOW`. */
    UNDECIDABLE_ALLOWS,

    /** Ein Eintrag, der sich nicht treffen lässt, trägt keinen Code. */
    UNDECIDABLE_CODE_LOST,

    /** Ein Eintrag, der sich nicht treffen lässt, trägt `ACCESS_DENIED`. */
    UNDECIDABLE_CODE_ACCESS_DENIED,

    /** Eine scheiternde Regel zählt nicht, solange eine nicht scheiternde Erlaubnis zutrifft. */
    UNDECIDABLE_BEHIND_ALLOWANCE,

    /** `simulate` ohne aktives Modell wertet aus. */
    SIMULATE_WITHOUT_ACTIVE,

    /** `simulate` mit aktivem Modell verlangt die Erlaubnis nicht. */
    SIMULATE_PERMISSION_UNCHECKED,

    /** `simulate` löst die Referenz vor der Berechtigung auf. */
    SIMULATE_FORM_BEFORE_PERMISSION,

    /** `simulate` prüft die Stapelgrenze vor der Berechtigung. */
    SIMULATE_BATCH_BEFORE_PERMISSION,

    /** `checkModel` ohne aktiven Stand im Geltungsraum verlangt die Erlaubnis, die ein anderer Stand nicht trägt. */
    CHECK_MODEL_FALLS_BACK,

    /** `simulate` ohne aktiven Stand im Geltungsraum wertet gegen den Stand eines anderen Geltungsraums aus. */
    SIMULATE_FALLS_BACK,

    /** `simulate` nimmt jede Zahl von Einträgen. */
    BATCH_UNLIMITED,

    /** `simulate` weist schon `POLICY_BATCH_MAX` Einträge ab. */
    BATCH_REJECTS_MAX,

    /** `simulate` nimmt einen Eintrag mehr als `POLICY_BATCH_MAX`. */
    BATCH_MAX_PLUS_ONE,

    /** `simulate` weist eine leere Liste ab. */
    BATCH_EMPTY_REJECTED,
}
