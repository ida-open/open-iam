package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags der Driving Ports `BusinessLogicRuntime`, `AllowlistPort`,
 * `OperatorBindingPort` und `UndeterminedValuePort`. Ein Double ohne [DrivingDefect] erfüllt ihn; mit einem bricht es
 * genau die Zusage, die der Name nennt, und der Fall, der sie prüft, muss rot werden (DrivingViolationTest). Das
 * Präfix nennt den Port: `RT_`, `AL_`, `OB_`, `UV_`.
 */
enum class DrivingDefect {
    // AllowlistPort

    /** `apply` arbeitet vor `READY`. */
    AL_READY_UNCHECKED,

    /** `apply` fügt die Liste dem Stand hinzu, statt ihn zu ersetzen. */
    AL_MERGES_INSTEAD_OF_REPLACING,

    /** Die `version` steigt bei einer Änderung nicht. */
    AL_VERSION_NOT_INCREMENTED,

    /** Der ungespeicherte Anfangsstand meldet auf leere Übergabe Version 1. */
    AL_INITIAL_EMPTY_VERSION_ONE,

    /** Die erste gespeicherte Version ist 2. */
    AL_FIRST_VERSION_TWO,

    /** Eine gleiche Liste gilt als Änderung. */
    AL_EQUAL_LIST_CHANGES,

    /** Der Vergleich beachtet die Reihenfolge der Liste. */
    AL_COMPARE_ORDER_SENSITIVE,

    /** Der Vergleich übergeht `validFrom` und `validUntil`. */
    AL_COMPARE_IGNORES_VALIDITY,

    /** Der Vergleich übergeht `revokedAt`. */
    AL_COMPARE_IGNORES_REVOCATION,

    /** Der Vergleich übergeht `algorithm` und `publicKey`. */
    AL_COMPARE_IGNORES_KEY,

    /** Der Vergleich übergeht `principal`. */
    AL_COMPARE_IGNORES_PRINCIPAL,

    /** Eine Übernahme erfasst kein Ereignis. */
    AL_CHANGE_NOT_RECORDED,

    /** Der Urheber des Ereignisses ist stets `system/allowlist`, auch mit `changedBy`. */
    AL_EVENT_ACTOR_IGNORES_CHANGED_BY,

    /** Ohne `changedBy` ist der Urheber `system/operator-binding`. */
    AL_EVENT_DEFAULT_ACTOR_WRONG,

    /** Der Gegenstand des Ereignisses nennt nicht die `tenantId`. */
    AL_EVENT_OBJECT_WRONG,

    /** Das Ereignis trägt die `version` vor der Übernahme. */
    AL_EVENT_VERSION_STALE,

    /** Das Ereignis nennt hinzugefügte als entfernte Schlüssel und umgekehrt. */
    AL_EVENT_SWAPS_ADDED_AND_REMOVED,

    /** Das Ereignis nennt keinen geänderten Schlüssel. */
    AL_EVENT_OMITS_CHANGED,

    /** Ein Eintrag, dessen Principal sich allein ändert, zählt im Ereignis nicht als geändert. */
    AL_EVENT_PRINCIPAL_CHANGE_NOT_COUNTED,

    /** Eine doppelte `keyId` wird übernommen. */
    AL_DUPLICATE_KEY_ACCEPTED,

    /** Ein Schlüssel unter zwei verschiedenen Principals wird übernommen. */
    AL_KEY_PRINCIPAL_CONFLICT_ACCEPTED,

    /** Ein Schlüssel mit und ohne Principal wird übernommen. */
    AL_KEY_WITH_AND_WITHOUT_PRINCIPAL_ACCEPTED,

    /** Ein Schlüssel unter mehreren `keyId` wird stets abgewiesen, auch mit demselben Principal. */
    AL_SHARED_KEY_REJECTED,

    /** Die Kodierung des Schlüssels wird nicht geprüft. */
    AL_KEY_FORM_UNCHECKED,

    /** Die Kodierung wird allein an der Länge geprüft. */
    AL_KEY_FORM_LENGTH_ONLY,

    /** Die Kodierung wird allein an der Dekodierbarkeit geprüft. */
    AL_KEY_FORM_DECODES_ONLY,

    /** Kanonisches Base64 genügt auch ohne DER-SPKI. */
    AL_KEY_DER_UNCHECKED,

    /** Ein gültiger DER-SPKI mit einem zusätzlichen Nullbyte wird übernommen. */
    AL_KEY_TRAILING_DER_ACCEPTED,

    /** Der öffentliche Schlüssel darf einem anderen Algorithmus als der Angabe angehören. */
    AL_KEY_ALGORITHM_UNCHECKED,

    /** Eine beliebige EC-Kurve genügt für ECDSA_P256. */
    AL_KEY_CURVE_UNCHECKED,

    /** Auch ein gültiger Schlüssel auf P-256 wird abgewiesen. */
    AL_VALID_P256_REFUSED,

    /** Eine ungültige Liste wird übernommen, die Abweisung folgt trotzdem. */
    AL_INVALID_APPLIED,

    /** Eine Abweisung erfasst kein `REJECTED`. */
    AL_INVALID_NOT_RECORDED,

    /** Der Urheber einer Abweisung ist stets `system/allowlist`, auch mit `changedBy`. */
    AL_REJECTION_ACTOR_SYSTEM,

    /** Eine Übernahme nennt `changedBy` als Urheber, auch wenn die Angabe keinen handelnden Principal nennt. */
    AL_CHANGE_ACTOR_UNCHECKED,

    /** Eine Abweisung nennt `changedBy` als Urheber, auch wenn die Angabe keinen handelnden Principal nennt. */
    AL_REJECTION_ACTOR_UNCHECKED,

    /** Eine Angabe `changedBy`, die keinen handelnden Principal nennt, macht die Liste ungültig. */
    AL_ACTOR_INVALIDATES_LIST,

    /** Eine `keyId` mit einem ausgeschlossenen Zeichen wird angenommen. */
    AL_KEY_ID_CHARACTERS_UNCHECKED,

    /** Ein `principal` mit einem ausgeschlossenen Zeichen wird angenommen. */
    AL_PRINCIPAL_CHARACTERS_UNCHECKED,

    /** Eine Abweisung nennt die Schlüssel des geltenden Stands als hinzugefügt. */
    AL_REJECTION_NAMES_KEYS,

    /** Eine Abweisung vor der ersten Übernahme nennt Version 1 statt 0. */
    AL_REJECTION_INITIAL_VERSION_ONE,

    /** Eine Abweisung nach einer Übernahme nennt die nächste statt der geltenden Version. */
    AL_REJECTION_VERSION_NEXT,

    /** Eine Abweisung der Installation nennt eine feste Kennung statt der der Übernahme. */
    AL_REJECTION_INSTALLATION_ID_WRONG,

    /** Ein unbekannter Mandant nimmt die Liste an. */
    AL_UNKNOWN_TENANT_ADOPTS,

    /** Ein gesperrter Mandant nimmt die Liste an. */
    AL_SUSPENDED_ADOPTS,

    /** Ein Mandant in `DELETION_PENDING` nimmt die Liste an. */
    AL_DELETION_PENDING_ADOPTS,

    /** Ein gelöschter Mandant ist `TENANT_SUSPENDED`. */
    AL_DELETED_AS_SUSPENDED,

    /** Alle Geltungsräume teilen einen Stand. */
    AL_SCOPES_SHARE_STATE,

    /** Die Installation übernimmt auch ohne gültige Kennung. */
    AL_INSTALLATION_ID_UNCHECKED,

    /** Die Listenprüfung kommt vor der Prüfung der Installationskennung. */
    AL_INSTALLATION_VALIDATED_LATE,

    /** Das Ereignis der Installation nennt eine feste Kennung. */
    AL_INSTALLATION_EVENT_ID_WRONG,

    /** Eine gescheiterte Übernahme lässt den neuen Stand zurück. */
    AL_FAILURE_KEEPS_STATE,

    /** Eine gescheiterte Übernahme verbraucht eine `version`. */
    AL_FAILURE_CONSUMES_VERSION,

    /** Eine gescheiterte Übernahme erfasst ein Ereignis `EXECUTED`. */
    AL_FAILURE_RECORDS_EVENT,

    /** Ein Fehlschreiber meldet ALLOWLIST_INVALID. */
    AL_FAILURE_WRONG_CODE,

    /** Nach einem Fehlschreiber bleiben die alten Schlüssel auch bei erfolgreicher Wiederholung erhalten. */
    AL_FAILURE_RETRY_LEAVES_STAND,

    /** Die Pakete aller Mandanten gelten für jeden Mandanten. */
    RT_PACKAGES_ACROSS_TENANTS,

    /** `apply` meldet bei gleicher Liste `changed`, ohne `version` und Ereignis zu ändern. */
    AL_EQUAL_LIST_REPORTS_CHANGED,

    // OperatorBindingPort

    /** Der Vergleich übergeht `settings`. */
    OB_COMPARE_IGNORES_SETTINGS,

    /** Die Reihenfolge der Bindungen geht in den Vergleich ein. */
    OB_COMPARE_ORDER_SENSITIVE,

    /** Der Vergleich übergeht `endpoints`. */
    OB_COMPARE_IGNORES_ENDPOINTS,

    /** Der Vergleich übergeht `secretRefs`. */
    OB_COMPARE_IGNORES_SECRETS,

    /** Der Vergleich übergeht `referenceSecretRefs`. */
    OB_COMPARE_IGNORES_REFERENCES,

    /** Der Vergleich übergeht `singleHolder`. */
    OB_COMPARE_IGNORES_SINGLE_HOLDER,

    /** Der Vergleich übergeht `location`. */
    OB_COMPARE_IGNORES_LOCATION,

    /** Der Vergleich übergeht `adapterType`. */
    OB_COMPARE_IGNORES_ADAPTER_TYPE,

    /** Der Vergleich übergeht `targetId`. */
    OB_COMPARE_IGNORES_TARGET_ID,

    /** Der Vergleich übergeht `workloadIdentity`. */
    OB_COMPARE_IGNORES_WORKLOAD,

    /** Der Vergleich übergeht `technicalAccounts`. */
    OB_COMPARE_IGNORES_ACCOUNTS,

    /** Eine gleiche Liste erfasst ein Ereignis. */
    OB_EQUAL_LIST_RECORDED,

    /** Eine Übernahme erfasst kein Ereignis. */
    OB_CHANGE_NOT_RECORDED,

    /** Der Urheber des Ereignisses ist stets `system/operator-binding`, auch mit `changedBy`. */
    OB_EVENT_ACTOR_IGNORES_CHANGED_BY,

    /** Ohne `changedBy` ist der Urheber `system/allowlist`. */
    OB_EVENT_DEFAULT_ACTOR_WRONG,

    /** Das Ereignis nennt den Pfad `location`. */
    OB_EVENT_NAMES_LOCATION,

    /** Das Ereignis nennt die Adresse eines Endpunkts. */
    OB_EVENT_NAMES_HOST,

    /** Das Ereignis nennt den Namen eines Secrets. */
    OB_EVENT_NAMES_SECRET,

    /** Das Ereignis nennt keine geänderte Bindung. */
    OB_EVENT_OMITS_CHANGED,

    /** Ein `referenceSecretRef`, den ein Mandant hält, belegt den Wert nicht. */
    OB_CLAIM_REFERENCE_NOT_HELD,

    /** Das Ereignis nennt hinzugefügte als entfernte Bindungen und umgekehrt. */
    OB_EVENT_SWAPS_ADDED_AND_REMOVED,

    /** Die Form der `bindingId` wird nicht geprüft. */
    OB_ID_FORM_UNCHECKED,

    /** Eine `bindingId` mit 65 Zeichen wird übernommen. */
    OB_ID_LENGTH_65_ACCEPTED,

    /** Eine `bindingId` mit 64 Zeichen wird abgewiesen. */
    OB_ID_LENGTH_64_REFUSED,

    /** Eine leere `bindingId` wird übernommen. */
    OB_ID_EMPTY_ACCEPTED,

    /** Ein Punkt in der `bindingId` wird übernommen. */
    OB_ID_DOT_ACCEPTED,

    /** Buchstaben außerhalb von ASCII in der `bindingId` werden übernommen. */
    OB_ID_UNICODE_ACCEPTED,

    /** Eine doppelte `bindingId` wird übernommen. */
    OB_ID_DUPLICATE_ACCEPTED,

    /** Eine Quelle ohne `location` wird übernommen. */
    OB_SOURCE_WITHOUT_LOCATION_ACCEPTED,

    /** Eine CSV-Quelle darf einen relativen Pfad nennen. */
    OB_CSV_RELATIVE_PATH_ACCEPTED,

    /** Die Location einer SuccessFactors-Quelle wird unabhängig von ihrer Form angenommen. */
    OB_SUCCESSFACTORS_LOCATION_UNCHECKED,

    /** In der Location einer SuccessFactors-Quelle ist ein Doppelpunkt ohne Port zulässig. */
    OB_SUCCESSFACTORS_EMPTY_PORT_ACCEPTED,

    /** Eine Netzquelle darf ohne Endpunkt gebunden werden. */
    OB_NETWORK_WITHOUT_ENDPOINT_ACCEPTED,

    /** Eine Netzquelle darf ohne secretRef gebunden werden. */
    OB_NETWORK_WITHOUT_SECRET_ACCEPTED,

    /** Auch registrierte eigene Quellenprofile werden abgewiesen. */
    OB_CUSTOM_TYPES_REFUSED,

    /** Ein Ziel ohne `targetId` wird übernommen. */
    OB_TARGET_WITHOUT_TARGET_ID_ACCEPTED,

    /** Ein Ziel ohne Endpunkt wird übernommen. */
    OB_TARGET_WITHOUT_ENDPOINT_ACCEPTED,

    /** Zwei Zielbindungen mit derselben `targetId` werden übernommen. */
    OB_TARGET_DUPLICATE_ACCEPTED,

    /** Ein Ziel ohne `secretRefs` wird abgewiesen. */
    OB_TARGET_REQUIRES_SECRET,

    /** Eine Quelle mit `referenceSecretRefs` wird übernommen. */
    OB_SOURCE_WITH_REFERENCES_ACCEPTED,

    /** Eine `referenceSecretRef`, die einer `secretRef` gleicht, wird übernommen. */
    OB_REFERENCE_EQUALS_SECRET_ACCEPTED,

    /** Eine `SecretRef`, die ein anderer Mandant bindet, wird übernommen. */
    OB_CLAIM_SECRET_UNCHECKED,

    /** Eine `workloadIdentity`, die ein anderer Mandant bindet, wird übernommen. */
    OB_CLAIM_WORKLOAD_UNCHECKED,

    /** Eine `location`, die ein anderer Mandant bindet, wird übernommen. */
    OB_CLAIM_LOCATION_UNCHECKED,

    /** Eine `referenceSecretRef`, die ein anderer Mandant als `secretRef` bindet, wird übernommen. */
    OB_CLAIM_REFERENCE_UNCHECKED,

    /** Die Abweisung nennt den Mandanten, der den Wert bindet. */
    OB_CLAIM_NAMES_HOLDER,

    /** Eine entfernte Bindung gibt ihre Werte nicht frei. */
    OB_CLAIM_NOT_RELEASED,

    /** Eine abgewiesene Übergabe belegt ihre Werte. */
    OB_CLAIM_HELD_BY_REJECTED,

    /** Eine ausgelassene Bindung gilt als entfernt, statt die Übergabe abzuweisen. */
    OB_OMITTED_BINDING_ACCEPTED,

    /** Eine Kennung in `bindings` und `removedBindingIds` wird übernommen. */
    OB_BOTH_LISTS_ACCEPTED,

    /** Eine ungültige Übergabe wird übernommen, die Abweisung folgt trotzdem. */
    OB_INVALID_APPLIED,

    /** Eine Abweisung erfasst kein `REJECTED`. */
    OB_INVALID_NOT_RECORDED,

    /** Das Entfernen einer Zielbindung ruft den Vertrag der Entfernung nicht. */
    OB_REMOVAL_NOT_PROPAGATED,

    /** Das Entfernen einer Quellbindung ruft den Vertrag der Entfernung. */
    OB_SOURCE_REMOVAL_PROPAGATED,

    /** Ein Ersatz mit derselben `targetId` ruft den Vertrag der Entfernung. */
    OB_REPLACEMENT_REMOVES_TARGET,

    /** Eine Kennung ohne Stand ruft den Vertrag der Entfernung nicht für die Ziele, die sie nennen. */
    OB_UNKNOWN_ID_IGNORED,

    /** Eine Kennung ohne Stand entfernt jedes Ziel. */
    OB_UNKNOWN_ID_REMOVES_ALL,

    /** Eine entfernte Kennung ohne Stand entfernt nur das erste Ziel, das sie nennt. */
    OB_UNKNOWN_ID_REMOVES_ONE,

    /** Eine Kennung ohne Stand und ohne Ziel erfasst ein Ereignis. */
    OB_UNKNOWN_ID_RECORDED,

    /** Ein wirksamer Apply erfasst auch wirkungslose entfernte Kennungen. */
    OB_UNKNOWN_ID_RECORDED_ON_CHANGE,

    /** Eine reine Zielentfernung bei gleicher Liste bleibt wirkungslos. */
    OB_REMOVAL_ONLY_IGNORED,

    /** Eine Kennung ohne Stand entfernt auch ein Ziel, das ein Ersatz derselben Übergabe trägt. */
    OB_UNKNOWN_ID_REMOVES_REPLACED,

    /** Alle Mandanten teilen einen Stand. */
    OB_TENANTS_SHARE_STATE,

    /** Übernimmt eine Bindung mit anderer Mandantenkennung. */
    OB_FOREIGN_TENANT_ACCEPTED,

    /** Nennt die Mandantenkennung der abgewiesenen Bindung in der Fehlermeldung. */
    OB_REJECT_ERROR_NAMES_FOREIGN_TENANT,

    /** Nennt die Mandantenkennung der abgewiesenen Bindung im Ereignis. */
    OB_REJECT_EVENT_NAMES_FOREIGN_TENANT,

    /** Eine gescheiterte Übernahme lässt den neuen Stand zurück. */
    OB_FAILURE_KEEPS_STATE,

    /** Eine gescheiterte Übernahme belegt ihre Werte. */
    OB_FAILURE_HOLDS_CLAIMS,

    /** Der Fehlschreiber gibt bestehende Belegungen frei. */
    OB_FAILURE_FREES_CLAIMS,

    /** Der fehlgeschlagene Schreibgang hängt ein EXECUTED an. */
    OB_FAILURE_RECORDS_EVENT,

    /** Zielentfernungen bleiben trotz fehlgeschlagenen Schreibgangs sichtbar. */
    OB_FAILURE_REMOVES_TARGET,

    /** Ein Fehlschreiber meldet OPERATOR_BINDING_INVALID. */
    OB_FAILURE_WRONG_CODE,

    /** Ein Ziel entfällt auch ohne handelnden Principal. */
    OB_REMOVAL_WITHOUT_ACTOR_ACCEPTED,

    /** Das Entfernen eines Ziels wird auch mit handelndem Principal abgewiesen. */
    OB_REMOVAL_ACTOR_NOT_READ,

    /** Das Entfernen ohne Principal meldet OPERATOR_BINDING_INVALID. */
    OB_ACTOR_MISSING_WRONG_CODE,

    /** Das Ereignis zum Entfernen ohne Principal nennt OPERATOR_BINDING_INVALID. */
    OB_ACTOR_MISSING_WRONG_REASON,

    /** Das Entfernen ohne Principal erfasst kein Ereignis. */
    OB_ACTOR_MISSING_NOT_RECORDED,

    /** Das Entfernen ohne Principal erfasst zwei Ereignisse. */
    OB_ACTOR_MISSING_RECORDED_TWICE,

    /** Das Entfernen ohne Principal übernimmt die übrige Liste. */
    OB_ACTOR_MISSING_APPLIES_REST,

    /** Das Entfernen ohne Principal belegt die Werte der übrigen Liste. */
    OB_ACTOR_MISSING_HOLDS_CLAIMS,

    /** Das Entfernen ohne Principal ruft den Vertrag der Entfernung trotz der Abweisung. */
    OB_ACTOR_MISSING_REMOVES_TARGET,

    /** Bei `EXECUTED` ist der Urheber die Angabe, auch wenn sie keinen handelnden Principal nennt. */
    OB_CHANGE_ACTOR_UNCHECKED,

    /** Bei `REJECTED` ist der Urheber die Angabe, auch wenn sie keinen handelnden Principal nennt. */
    OB_REJECT_ACTOR_UNCHECKED,

    /** Bei `REJECTED` ist der Urheber stets `system/operator-binding`. */
    OB_REJECT_ACTOR_IGNORES_CHANGED_BY,

    // UndeterminedValuePort

    /** `list` ordnet die Kennungen mit Vorzeichen. */
    UV_LIST_SIGNED_ORDER,

    /** Bei gleicher oberer UUID-Hälfte vergleicht die Liste die untere Hälfte mit Vorzeichen. */
    UV_LIST_SIGNED_LOW_BITS,

    /** `list` nennt die Einträge in der Reihenfolge ihrer Anlage. */
    UV_LIST_UNSORTED,

    /** `list` ordnet die Attribute eines Objekts absteigend. */
    UV_LIST_ATTRIBUTE_ORDER_DESCENDING,

    /** Die Liste sortiert Attributkennungen ohne Unterschied der Groß- und Kleinschreibung. */
    UV_LIST_ATTRIBUTE_ORDER_IGNORES_CASE,

    /** Der Eintrag des Cursors steht auch in der folgenden Seite. */
    UV_LIST_CURSOR_INCLUSIVE,

    /** `nextCursor` nennt allein die `objectId`. */
    UV_LIST_CURSOR_WITHOUT_ATTRIBUTE,

    /** Ein Cursor in anderer Form wird als Anfang gelesen. */
    UV_LIST_CURSOR_FORM_UNCHECKED,

    /** Der Cursor nimmt alle von Java lesbaren UUID-Schreibweisen an. */
    UV_LIST_CURSOR_UUID_LOOSE,

    /** Die Attributkennung des Cursors wird nicht geprüft. */
    UV_LIST_CURSOR_ATTRIBUTE_UNCHECKED,

    /** Ein Aufruf ohne Mandanten gelangt an den Bestand des Mandanten A. */
    UV_CONTEXT_TENANT_DEFAULTS,

    /** `list` nennt alle Einträge in einer Seite. */
    UV_LIST_IGNORES_LIMIT,

    /** Ein `limit` außerhalb von 1 bis 1000 wird angenommen. */
    UV_LIST_LIMIT_UNCHECKED,

    /** `limit` 1000 wird abgewiesen. */
    UV_LIST_LIMIT_MAX_EXCLUSIVE,

    /** `limit` 1001 wird angenommen. */
    UV_LIST_LIMIT_ABOVE_MAX_ACCEPTED,

    /** `limit` 0 wird angenommen. */
    UV_LIST_LIMIT_ZERO_ACCEPTED,

    /** `limit` 1 wird abgewiesen. */
    UV_LIST_LIMIT_ONE_REFUSED,

    /** Die Voreinstellung von `limit` ist 50. */
    UV_LIST_DEFAULT_LIMIT_WRONG,

    /** `nextCursor` steht auch ohne folgenden Eintrag. */
    UV_LIST_CURSOR_ALWAYS,

    /** `nextCursor` steht auch, wenn allein ein nicht lesbarer Eintrag folgt. */
    UV_LIST_CURSOR_FOR_HIDDEN,

    /** `list` nennt auch die Einträge anderer Mandanten. */
    UV_LIST_IGNORES_TENANT,

    /** `list` übergeht die Leseerlaubnis der Policy. */
    UV_LIST_PERMISSION_ONLY,

    /** `list` übergeht die Berechtigung. */
    UV_LIST_POLICY_ONLY,

    /** `list` prüft die Berechtigung am Objekt, nicht am Attribut. */
    UV_LIST_PERMISSION_AT_OBJECT,

    /** `list` nennt jeden Eintrag. */
    UV_LIST_SHOWS_UNREADABLE,

    /** Ein nicht lesbarer Eintrag zählt gegen `limit`. */
    UV_LIST_HIDDEN_COUNTS_AGAINST_LIMIT,

    /** `restrictedToReadable` ist stets falsch. */
    UV_LIST_RESTRICTED_NEVER,

    /** `restrictedToReadable` ist stets wahr. */
    UV_LIST_RESTRICTED_ALWAYS,

    /** `preview` schreibt den Wert. */
    UV_PREVIEW_WRITES,

    /** `preview` entfernt den Vermerk. */
    UV_PREVIEW_REMOVES_MARK,

    /** `preview` nennt keinen Wert. */
    UV_PREVIEW_DROPS_VALUE,

    /** `preview` übergeht die Leseerlaubnis der Policy. */
    UV_PREVIEW_POLICY_IGNORED,

    /** `preview` prüft die Berechtigung am Objekt, nicht am Attribut. */
    UV_PREVIEW_PERMISSION_AT_OBJECT,

    /** `preview` genügt `calculated.value.confirm`. */
    UV_PREVIEW_ACCEPTS_CONFIRM_PERMISSION,

    /** `preview` prüft den Vermerk vor der Berechtigung. */
    UV_PREVIEW_MARK_BEFORE_PERMISSION,

    /** `preview` findet den Vermerk eines anderen Mandanten. */
    UV_PREVIEW_IGNORES_TENANT,

    /** `previewDigest` übergeht den Wert. */
    UV_DIGEST_IGNORES_VALUE,

    /** `previewDigest` übergeht den Regelstand. */
    UV_DIGEST_IGNORES_RULE_STAND,

    /** `previewDigest` übergeht die Versionen der gelesenen Objekte. */
    UV_DIGEST_IGNORES_READ_VERSION,

    /** `previewDigest` übergeht die `blockVersion`. */
    UV_DIGEST_IGNORES_BLOCK_VERSION,

    /** Zwei Vorschauen derselben Eingaben nennen verschiedene `previewDigest`. */
    UV_DIGEST_VARIES,

    /** Liefert den Vorschau-Digest mit großgeschriebenen Hexadezimalzeichen. */
    UV_DIGEST_UPPERCASE,

    /** Liefert den Vorschau-Digest um ein Zeichen gekürzt. */
    UV_DIGEST_TRUNCATED,

    /** `confirm` nimmt einen leeren `previewDigest` an. */
    UV_CONFIRM_DIGEST_OPTIONAL,

    /** `confirm` nimmt eine leere `commandId` an. */
    UV_CONFIRM_COMMAND_OPTIONAL,

    /** `confirm` prüft die Form der `commandId` nicht. */
    UV_CONFIRM_COMMAND_FORM_UNCHECKED,

    /** Eine `commandId` mit 128 Zeichen wird abgewiesen. */
    UV_CONFIRM_COMMAND_LENGTH_127,

    /** Eine `commandId` mit 129 Zeichen wird angenommen. */
    UV_CONFIRM_COMMAND_LENGTH_129,

    /** Die Pflichtangaben werden nach der Berechtigung geprüft. */
    UV_CONFIRM_INPUTS_AFTER_PERMISSION,

    /** `confirm` schreibt den Wert nicht. */
    UV_CONFIRM_NOT_WRITING_VALUE,

    /** `confirm` schreibt den Wert der Anlage, nicht den aktuellen. */
    UV_CONFIRM_WRITES_STALE_VALUE,

    /** `confirm` entfernt den Vermerk nicht. */
    UV_CONFIRM_KEEPS_MARK,

    /** `confirm` erfasst kein Ereignis. */
    UV_CONFIRM_NOT_RECORDED,

    /** Die Wiederholung einer `commandId` ohne Vermerk ist abgewiesen. */
    UV_CONFIRM_REPEAT_REFUSED,

    /** Die Wiederholung der Bestätigung verlangt zusätzlich die Aktion calculated.value.read. */
    UV_CONFIRM_REPLAY_REQUIRES_READ,

    /** Die Wiederholung einer `commandId` erfasst ein zweites Ereignis. */
    UV_CONFIRM_REPEAT_RECORDS_AGAIN,

    /** Dieselbe `commandId` mit anderem Inhalt wird ausgeführt. */
    UV_CONFIRM_COMMAND_CONFLICT_IGNORED,

    /** Eine `commandId` gilt über Mandanten hinweg. */
    UV_CONFIRM_COMMAND_IGNORES_TENANT,

    /** Eine `commandId` gilt für den Aussteller `issuer` nicht gesondert. */
    UV_CONFIRM_COMMAND_IGNORES_ISSUER,

    /** Derselbe `commandId` mit anderem Digest, sonst gleichen Eingaben, ist kein Konflikt. */
    UV_CONFIRM_CONFLICT_IGNORES_DIGEST,

    /** Derselbe `commandId` mit anderer `objectId`, sonst gleichen Eingaben, ist kein Konflikt. */
    UV_CONFIRM_CONFLICT_IGNORES_OBJECT,

    /** Derselbe `commandId` mit anderer `attributeId`, sonst gleichen Eingaben, ist kein Konflikt. */
    UV_CONFIRM_CONFLICT_IGNORES_ATTRIBUTE,

    /** Die Pflichtangaben werden nach der Prüfung des Vermerks geprüft. */
    UV_CONFIRM_INPUTS_AFTER_MARK,

    /** Der Vergleich der Urheber nimmt allein die `principalId`. */
    UV_CAUSE_COMPARES_PRINCIPAL_ID_ONLY,

    /** Eine `commandId` gilt für alle Principals. */
    UV_CONFIRM_COMMAND_SHARED_ACROSS_PRINCIPALS,

    /** `confirm` genügt `calculated.value.read`. */
    UV_CONFIRM_READ_PERMISSION_ONLY,

    /** Die Bestätigung verlangt zusätzlich die Aktion calculated.value.read. */
    UV_CONFIRM_REQUIRES_READ,

    /** `confirm` übergeht die Leseerlaubnis der Policy. */
    UV_CONFIRM_POLICY_IGNORED,

    /** `confirm` prüft die Berechtigung am Objekt, nicht am Attribut. */
    UV_CONFIRM_PERMISSION_AT_OBJECT,

    /** `confirm` prüft den Vermerk vor der Berechtigung. */
    UV_CONFIRM_MARK_BEFORE_PERMISSION,

    /** `confirm` vergleicht den Digest vor der Prüfung des Vermerks. */
    UV_CONFIRM_DIGEST_BEFORE_MARK,

    /** `confirm` vergleicht den Digest vor der Prüfung der Urheber. */
    UV_CONFIRM_DIGEST_BEFORE_CAUSES,

    /** `confirm` vergleicht den Digest nicht. */
    UV_CONFIRM_DIGEST_UNCHECKED,

    /** Eine Abweisung wegen geänderten Werts entfernt den Vermerk. */
    UV_CONFIRM_REFUSAL_REMOVES_MARK,

    /** `confirm` findet den Vermerk eines anderen Mandanten. */
    UV_CONFIRM_IGNORES_TENANT,

    /** Ein Urheber bestätigt selbst. */
    UV_CAUSE_SELF_ALLOWED,

    /** `unknown` unter den Urhebern verbietet die Bestätigung nicht. */
    UV_CAUSE_UNKNOWN_ALLOWED,

    /** Jeder Vermerk mit Urhebern ist nicht zu bestätigen. */
    UV_CAUSE_ANY_REFUSED,

    // BusinessLogicRuntime

    /** Eine Operation arbeitet vor `READY`. */
    RT_READY_UNCHECKED,

    /** Die Mandantenprüfung meldet ihren eigenen Fehler vor der Initialisierungsprüfung. */
    RT_TENANT_BEFORE_READY,

    /** Ohne `tenantId` im Kontext gilt die der Eingabe. */
    RT_TENANT_FROM_REQUEST,

    /** `validate` nimmt eine Eingabe mit anderem Mandanten als der Kontext. */
    RT_VALIDATE_TENANT_MISMATCH_ACCEPTED,

    /** `evaluate` nimmt eine Eingabe mit anderem Mandanten als der Kontext. */
    RT_EVALUATE_TENANT_MISMATCH_ACCEPTED,

    /** `analyzeDependencies` nimmt eine Eingabe mit anderem Mandanten als der Kontext. */
    RT_ANALYZE_TENANT_MISMATCH_ACCEPTED,

    /** `findByAttribute` nimmt eine Eingabe mit anderem Mandanten als der Kontext. */
    RT_FIND_TENANT_MISMATCH_ACCEPTED,

    /** Verschiedene Mandanten in Kontext und Eingabe sind `TENANT_CONTEXT_MISSING`. */
    RT_TENANT_MISMATCH_AS_MISSING,

    /** Ein Principal ohne Rechte erhält bei verschiedenen Mandanten `ACCESS_DENIED`: Berechtigung vor dem Mandanten. */
    RT_TENANT_MISMATCH_AFTER_ACCESS,

    /** `evaluate` ohne `ruleId` wertet auch `REJECT` und `SET_CALCULATED_ATTRIBUTE` aus. */
    RT_EVALUATE_ALL_KINDS,

    /** `evaluate` übergeht `ruleId`. */
    RT_EVALUATE_IGNORES_RULE_ID,

    /** Der Trace nennt keine `effects`. */
    RT_EFFECTS_DROPPED,

    /** Der Trace sortiert die zutreffenden Regelkennungen lexikografisch. */
    RT_TRACE_MATCHED_RULES_SORTED,

    /** Der Trace sortiert die Wirkungen nach Regelkennung. */
    RT_TRACE_EFFECTS_SORTED,

    /** Eine Wirkung nennt weder Entscheidung noch Erklärung noch Aktion. */
    RT_EFFECT_FIELDS_DROPPED,

    /** Der Trace nennt den ersten Stand des Pakets statt des ausgewerteten. */
    RT_TRACE_VERSION_FIRST,

    /** Der Trace nennt die Objektversion 0. */
    RT_TRACE_INPUT_VERSION_ZERO,

    /** Die Antwort von `evaluate` nennt `processBasis`. */
    RT_TRACE_PROCESS_BASIS,

    /** Der Trace nennt die `correlationId` nicht. */
    RT_TRACE_CORRELATION_DROPPED,

    /** `persisted` ist in jeder Antwort von `evaluate` wahr. */
    RT_TRACE_PERSISTED,

    /** `evaluate` übergeht `rulePackageVersion`. */
    RT_STAND_IGNORES_VERSION,

    /** Ein früher aktivierter Stand ist nicht verfügbar. */
    RT_STAND_ACTIVE_ONLY,

    /** Ein nie aktiver Stand wird ausgewertet. */
    RT_STAND_UNKNOWN_ACCEPTED,

    /** Eine formungültige Versionskennung gelangt in die Suche der Paketstände. */
    RT_STAND_FORM_UNCHECKED,

    /** Die Suche nach dem Paket geht der Prüfung der Versionskennung voraus. */
    RT_PACKAGE_LOOKUP_BEFORE_STAND_FORM,

    /** `validate` prüft die `schemaVersion` nicht. */
    RT_VALIDATE_SCHEMA_VERSION_UNCHECKED,

    /** `evaluate` prüft die `schemaVersion` nicht. */
    RT_EVALUATE_SCHEMA_VERSION_UNCHECKED,

    /** Ohne `schemaVersion` ist `UNSUPPORTED_CONTRACT_VERSION`. */
    RT_SCHEMA_VERSION_NULL_REFUSED,

    /** Die Schemaversion wird geprüft, bevor der Aufrufer berechtigt ist. */
    RT_SCHEMA_BEFORE_ACCESS,

    /** Die Existenz des Objekts wird vor dem Recht geprüft. */
    RT_EXISTENCE_BEFORE_ACCESS,

    /** Bei bestehendem Recht wird die Existenz vor der Schemaversion geprüft. */
    RT_EXISTENCE_BEFORE_SCHEMA,

    /** `change` ohne `simulate` wird angenommen. */
    RT_CHANGE_WITHOUT_SIMULATE_ACCEPTED,

    /** Die Simulation wertet den gespeicherten Stand aus. */
    RT_SIMULATE_IGNORES_CHANGE,

    /** Die Simulation nennt keine Abweisungen. */
    RT_SIMULATE_REJECTIONS_DROPPED,

    /** Die Auswertung nennt Abweisungen auch ohne Simulation. */
    RT_REJECTIONS_WITHOUT_SIMULATION,

    /** Die Simulation nennt keine betroffenen Objekte. */
    RT_SIMULATE_AFFECTED_EMPTY,

    /** Die Simulation meldet `restrictedToReadable`. */
    RT_SIMULATE_RESTRICTED,

    /** Die Simulation schreibt. */
    RT_SIMULATE_WRITES,

    /** Die Simulation übernimmt die Änderung in das Objekt. */
    RT_SIMULATE_CHANGES_STATE,

    /** `validate` lässt ein unbekanntes Attribut zu. */
    RT_VALIDATE_ACCEPTS_UNKNOWN_ATTRIBUTE,

    /** `validate` lässt einen Wert falschen Typs zu. */
    RT_VALIDATE_ACCEPTS_WRONG_TYPE,

    /** Meldet Schema-Befunde mit einem falschen Code. */
    RT_VALIDATE_WRONG_VIOLATION_CODE,

    /** Meldet Schema-Befunde ohne den vollständigen Attributpfad. */
    RT_VALIDATE_WRONG_VIOLATION_PATH,

    /** `validate` prüft die Eindeutigkeit. */
    RT_VALIDATE_CHECKS_UNIQUENESS,

    /** `validate` wertet die Regeln `REJECT` nicht aus. */
    RT_VALIDATE_IGNORES_RULES,

    /** `validate` wertet auch früher aktivierte Stände aus. */
    RT_VALIDATE_EARLIER_STANDS,

    /** Eine Abweisung einer Regel lässt `valid` wahr. */
    RT_VALIDATE_REJECTIONS_KEEP_VALID,

    /** `validate` mit `objectId` prüft wie ein neues Objekt. */
    RT_VALIDATE_IGNORES_OBJECT,

    /** Ein entfernendes `null` ist ungültig. */
    RT_VALIDATE_REMOVAL_INVALID,

    /** `validate` schreibt. */
    RT_VALIDATE_WRITES,

    /** Das Validierungsergebnis nennt eine Entscheidung. */
    RT_VALIDATE_RETURNS_DECISIONS,

    /** `evaluate` prüft `object.read` nicht. */
    RT_EVALUATE_ACCESS_UNCHECKED,

    /** `evaluate` genügt `schema.read`. */
    RT_EVALUATE_SCHEMA_READ_SUFFICES,

    /** `validate` mit `objectId` prüft `object.read` nicht. */
    RT_VALIDATE_READ_UNCHECKED,

    /** `validate` mit `objectId` genügt `object.create`. */
    RT_VALIDATE_CREATE_SUFFICES_FOR_OBJECT,

    /** `validate` ohne `objectId` prüft `object.create` nicht. */
    RT_VALIDATE_CREATE_UNCHECKED,

    /** `analyzeDependencies` prüft `schema.read` nicht. */
    RT_ANALYZE_ACCESS_UNCHECKED,

    /** Ein nicht vorhandenes Objekt ist `ACCESS_DENIED`. */
    RT_OBJECT_MISSING_AS_DENIED,

    /** Die objektbezogene Erlaubnis gibt die Abwesenheit des Objekts preis. */
    RT_OBJECT_SCOPE_DISCLOSES_MISSING,

    /** Ein Objekt eines anderen Mandanten wird gefunden. */
    RT_OBJECT_OF_OTHER_TENANT_VISIBLE,

    /** `analyzeDependencies` nennt die Regeln in der Reihenfolge ihrer Anlage. */
    RT_ANALYZE_UNSORTED,

    /** `analyzeDependencies` nennt die Regeln aller Stände. */
    RT_ANALYZE_ALL_STANDS,

    /** `analyzeDependencies` übergeht `packageId`. */
    RT_ANALYZE_PACKAGE_FILTER_IGNORED,

    /** `rulePackageVersion` ohne `packageId` wird angenommen. */
    RT_ANALYZE_VERSION_WITHOUT_PACKAGE_ACCEPTED,

    /** `analyzeDependencies` wertet einen nie aktiven Stand aus. */
    RT_ANALYZE_VERSION_UNCHECKED,

    /** `analyzeDependencies` übergeht `rulePackageVersion`. */
    RT_ANALYZE_VERSION_IGNORED,

    /** Jede Regel nennt `writes`. */
    RT_ANALYZE_WRITES_ALWAYS,

    /** Keine Regel nennt `writes`. */
    RT_ANALYZE_WRITES_DROPPED,

    /** Keine Regel nennt `reads`. */
    RT_ANALYZE_READS_DROPPED,

    /** `analyzeDependencies` schreibt. */
    RT_ANALYZE_WRITES,

    /** `findByAttribute` schreibt. */
    RT_FIND_WRITES,

    /** `findByAttribute` nennt auch Objekte anderer Mandanten. */
    RT_FIND_IGNORES_TENANT,

    /** `findByAttribute` nennt auch nicht lesbare Objekte. */
    RT_FIND_SHOWS_UNREADABLE,

    /** `findByAttribute` ordnet die Kennungen mit Vorzeichen. */
    RT_FIND_SIGNED_ORDER,

    /** `findByAttribute` nennt die Treffer in der Reihenfolge ihrer Anlage. */
    RT_FIND_UNSORTED,

    /** Der Treffer des Cursors steht auch in der folgenden Seite. */
    RT_FIND_CURSOR_INCLUSIVE,

    /** `findByAttribute` nennt alle Treffer in einer Seite. */
    RT_FIND_IGNORES_LIMIT,

    /** Ein `limit` außerhalb von 1 bis 1000 wird angenommen. */
    RT_FIND_LIMIT_UNCHECKED,

    /** `limit` 1000 wird abgewiesen. */
    RT_FIND_LIMIT_MAX_EXCLUSIVE,

    /** `limit` 1001 wird angenommen. */
    RT_FIND_LIMIT_ABOVE_MAX_ACCEPTED,

    /** `limit` 0 wird angenommen. */
    RT_FIND_LIMIT_ZERO_ACCEPTED,

    /** `limit` 1 wird abgewiesen. */
    RT_FIND_LIMIT_ONE_REFUSED,

    /** Die Voreinstellung von `limit` ist 50. */
    RT_FIND_DEFAULT_LIMIT_WRONG,

    /** Ein nicht lesbarer Treffer zählt gegen `limit`. */
    RT_FIND_HIDDEN_COUNTS,

    /** `nextCursor` steht auch, wenn allein ein nicht lesbarer Treffer folgt. */
    RT_FIND_CURSOR_FOR_HIDDEN,

    /** `nextCursor` steht auch ohne folgenden Treffer. */
    RT_FIND_CURSOR_ALWAYS,

    /** Ein Cursor ohne Kennung wird als Anfang gelesen. */
    RT_FIND_CURSOR_UNCHECKED,

    /** Ein `value` falschen Typs wird angenommen. */
    RT_FIND_VALUE_TYPE_UNCHECKED,

    /** `addressUse` `OTHER` wird angenommen. */
    RT_FIND_OTHER_ADDRESS_ACCEPTED,

    /** Die Indexprüfung meldet vor der Adressverwendung ihren eigenen Fehler. */
    RT_FIND_INDEX_BEFORE_ADDRESS,

    /** Die Eingabe wird vor der Berechtigung geprüft. */
    RT_FIND_ACCESS_AFTER_INPUT,

    /** `findByAttribute` prüft die Leseberechtigung für den Typ nicht. */
    RT_FIND_TYPE_READ_UNCHECKED,

    /** Ein nicht deklariertes Attribut ist nicht `ACCESS_DENIED`. */
    RT_FIND_UNDECLARED_ATTRIBUTE_ALLOWED,

    /** Ein Treffer nennt die `version` 0. */
    RT_FIND_VERSION_ZERO,

    /** Die Auswahl nach einem Attribut ohne Index wird angenommen. */
    RT_FIND_NOT_INDEXED_ACCEPTED,

    /** Die Auswahl nach einem Attribut ohne Index ist `SCHEMA_VALIDATION_FAILED`. */
    RT_FIND_NOT_INDEXED_AS_INVALID,

    /** Der Index eines deklarierten Attributs wird vor der Leseberechtigung für den Typ geprüft. */
    RT_FIND_INDEX_BEFORE_TYPE_READ,

    /** Der Index wird vor der Deklaration des Attributs geprüft. */
    RT_FIND_INDEX_BEFORE_DECLARATION,

    /** `limit` wird vor dem Index geprüft. */
    RT_FIND_INDEX_AFTER_LIMIT,

    /** Der Cursor wird vor dem Index geprüft. */
    RT_FIND_INDEX_AFTER_CURSOR,

    /** Der Typ des Werts wird vor dem Index geprüft. */
    RT_FIND_INDEX_AFTER_VALUE_TYPE,
}
