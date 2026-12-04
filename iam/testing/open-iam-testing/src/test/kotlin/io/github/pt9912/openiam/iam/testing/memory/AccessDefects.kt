package io.github.pt9912.openiam.iam.testing.memory

/** Eingespielte Verletzung des Änderungsvorschlags von `RoleCatalogPort` und `AccessOfferPort`. */
enum class ChangeDefect {
    /** `propose` prüft die Berechtigung nicht. */
    PROPOSE_UNCHECKED,

    /** `decide` prüft die Berechtigung nicht. */
    DECIDE_UNCHECKED,

    /** `withdraw` prüft die Berechtigung nicht. */
    WITHDRAW_UNCHECKED,

    /** `get` prüft die Berechtigung nicht. */
    GET_UNCHECKED,

    /** `list` prüft die Berechtigung nicht. */
    LIST_UNCHECKED,

    /** Eine unbekannte Kennung beantwortet `get` vor der Prüfung der Berechtigung mit `OBJECT_NOT_FOUND`. */
    EXISTENCE_BEFORE_PERMISSION,

    /** Ein unbekanntes Objekt beantwortet `propose` (`UPDATE`, `DELETE`) ohne Berechtigung mit `OBJECT_NOT_FOUND`. */
    PROPOSE_EXISTENCE_BEFORE_PERMISSION,

    /** Ein unbekannter Vorschlag beantwortet `withdraw` ohne Berechtigung mit `OBJECT_NOT_FOUND`. */
    WITHDRAW_EXISTENCE_BEFORE_PERMISSION,

    /** `APPROVE` prüft die Vier-Augen-Regel vor dem Zustand. */
    DECIDE_FOUR_EYES_BEFORE_STATE,

    /** `list` ordnet nach der vorzeichenbehafteten Ordnung der Kennung. */
    LIST_SIGNED_ORDER,

    /** Ein unbekannter Vorschlag beantwortet `decide` ohne Berechtigung mit `OBJECT_NOT_FOUND`. */
    DECIDE_EXISTENCE_BEFORE_PERMISSION,

    /** Das Objekt eines `CREATE` ist mit dem Vorschlag lesbar. */
    CREATE_APPLIED_AT_PROPOSAL,

    /** Ein `UPDATE` wirkt mit dem Vorschlag. */
    UPDATE_APPLIED_AT_PROPOSAL,

    /** Ein `DELETE` wirkt mit dem Vorschlag. */
    DELETE_APPLIED_AT_PROPOSAL,

    /** Ein `REJECT` wendet den Vorschlag an. */
    REJECT_APPLIES,

    /** `APPROVE` eines `UPDATE` lässt die Definition unverändert. */
    APPROVE_KEEPS_OLD_DEFINITION,

    /** `APPROVE` eines `DELETE` lässt das Objekt bestehen. */
    APPROVE_KEEPS_DELETED,

    /** `APPROVE` eines `UPDATE` lässt die `version` des Objekts unverändert. */
    UPDATE_KEEPS_VERSION,

    /** `APPROVE` vergibt dem Objekt eines `CREATE` eine neue Kennung. */
    APPROVE_REASSIGNS_ID,

    /** `decidedBy` und `decidedAt` bleiben leer. */
    DECISION_UNSTAMPED,

    /** `requestedBy` nennt den Entscheidenden statt des Vorschlagenden. */
    REQUESTED_BY_IS_DECIDER,

    /** Die Vier-Augen-Regel gilt nicht: Der Vorschlagende gibt seinen Vorschlag selbst frei. */
    FOUR_EYES_UNCHECKED,

    /** Die Vier-Augen-Regel vergleicht allein den Principal: Ein anderer Principal derselben Person gibt frei. */
    SAME_PERSON_MAY_APPROVE,

    /** `APPROVE` verlangt keine Identität des Principals. */
    NO_IDENTITY_REQUIRED,

    /** Die Vier-Augen-Regel gilt auch für `REJECT`. */
    FOUR_EYES_ON_REJECT,

    /** `withdraw` nimmt jeder Principal zurück. */
    WITHDRAW_BY_ANYONE,

    /** `APPROVE` prüft den Zustand nicht. */
    APPROVE_IGNORES_STATE,

    /** `REJECT` prüft den Zustand nicht. */
    REJECT_IGNORES_STATE,

    /** `withdraw` prüft den Zustand nicht. */
    WITHDRAW_IGNORES_STATE,

    /** Je Objekt sind beliebig viele Vorschläge `PENDING`. */
    PENDING_UNLIMITED,

    /** Ein Vorschlag `PENDING` sperrt nur ein `UPDATE`, nicht ein `DELETE`. */
    PENDING_BLOCKS_ONLY_UPDATE,

    /** Ein zurückgenommener Vorschlag sperrt das Objekt weiter. */
    PENDING_STAYS_AFTER_WITHDRAW,

    /** Ein offener `CREATE` sperrt jeden weiteren `CREATE`. */
    PENDING_BLOCKS_CREATE,

    /** `decide` prüft die Version des Vorschlags nicht. */
    DECIDE_VERSION_UNCHECKED,

    /** `decide` prüft Zustand und Vier-Augen-Regel vor der Version. */
    DECIDE_VERSION_AFTER_STATE,

    /** `decide` prüft die Vier-Augen-Regel vor der Version. */
    DECIDE_VERSION_AFTER_FOUR_EYES,

    /** Ein unbekannter Vorschlag beantwortet `decide` mit `ACCESS_DENIED`, auch mit uneingeschränktem Lesen. */
    DECIDE_UNKNOWN_AS_DENIED,

    /** Ein unbekannter Vorschlag beantwortet `decide` ohne uneingeschränktes Lesen mit `OBJECT_NOT_FOUND`. */
    DECIDE_UNKNOWN_WITHOUT_READ_NOT_FOUND,

    /** `propose` eines `UPDATE` prüft die Version des Objekts nicht. */
    UPDATE_VERSION_UNCHECKED,

    /** `propose` eines `DELETE` prüft die Version des Objekts nicht. */
    DELETE_VERSION_UNCHECKED,

    /** `list` prüft `limit` vor der Berechtigung. */
    LIST_LIMIT_BEFORE_PERMISSION,

    /** `list` prüft `limit` nach der Existenz bzw. dem Mandanten. */
    LIST_LIMIT_AFTER_EXISTENCE,

    /** `withdraw` prüft die Version des Vorschlags nicht. */
    WITHDRAW_VERSION_UNCHECKED,

    /** `list` ordnet nach der Reihenfolge des Anlegens. */
    LIST_UNSORTED,

    /** `list` ignoriert `limit`. */
    LIST_LIMIT_IGNORED,

    /** `nextCursor` steht auch bei genau `limit` verbleibenden Einträgen. */
    LIST_CURSOR_AT_LIMIT,

    /** `nextCursor` fehlt bei weiteren Einträgen. */
    LIST_NO_CURSOR,

    /** `list` nennt die Einträge des Mandanten A auch im Mandanten B. */
    LIST_FOREIGN_TENANT,

    /** `get` liefert ein Objekt des Mandanten A auch im Mandanten B. */
    GET_FOREIGN_TENANT,

    /** Eine Wiederholung mit gleicher `commandId` wirkt erneut. */
    COMMAND_NOT_REPLAYED,

    /** Dieselbe `commandId` mit anderem Inhalt wird angenommen. */
    COMMAND_CONFLICT_UNCHECKED,

    /** Die `commandId` gilt unabhängig vom Principal. */
    COMMAND_SHARED_BETWEEN_PRINCIPALS,

    /** Die leere `commandId` wird angenommen. */
    COMMAND_EMPTY_ACCEPTED,

    /** Eine `commandId` mit Leerzeichen wird angenommen. */
    COMMAND_ANY_CHARACTERS,

    /** Eine `commandId` über 128 Zeichen wird angenommen. */
    COMMAND_NO_MAXIMUM,

    /** Eine `commandId` mit genau 128 Zeichen wird abgewiesen. */
    COMMAND_MAXIMUM_TOO_SHORT,

    /** Die `commandId` gilt unabhängig von der Operation. */
    COMMAND_SHARED_BETWEEN_OPERATIONS,

    /** Ein abgelehnter Vorschlag sperrt das Objekt weiter. */
    PENDING_STAYS_AFTER_REJECT,

    /** Ein angewendeter Vorschlag sperrt das Objekt weiter. */
    PENDING_STAYS_AFTER_APPLY,

    /** Die Wiederholung einer Entscheidung prüft den Zustand erneut. */
    DECIDE_REPLAY_RECHECKS_STATE,

    /** `withdraw` durch einen anderen Principal ist nicht `ACCESS_DENIED`, sondern `FOUR_EYES_VIOLATION`. */
    WITHDRAW_OTHER_WRONG_CODE,

    /** `withdraw` nimmt jeder Principal der Person des Vorschlagenden zurück. */
    WITHDRAW_BY_SAME_PERSON,

    /** `withdraw` prüft den Zustand vor der Urheberschaft. */
    WITHDRAW_STATE_BEFORE_AUTHOR,

    /** `withdraw` prüft die Version vor der Urheberschaft. */
    WITHDRAW_VERSION_BEFORE_AUTHOR,

    /** `withdraw` prüft den Zustand vor der Version. */
    WITHDRAW_STATE_BEFORE_VERSION,

    /** Ein unbekannter Vorschlag beantwortet `withdraw` mit `ACCESS_DENIED`, auch mit uneingeschränktem Lesen. */
    WITHDRAW_UNKNOWN_AS_DENIED,

    /** Ein unbekannter Vorschlag beantwortet `withdraw` ohne uneingeschränktes Lesen mit `OBJECT_NOT_FOUND`. */
    WITHDRAW_UNKNOWN_WITHOUT_READ_NOT_FOUND,

    /** Die Urheberschaft von `withdraw` vergleicht allein die `principalId`, nicht den `issuer`. */
    WITHDRAW_AUTHOR_IGNORES_ISSUER,

    /** Die falsche Version von `withdraw` ist kein `OBJECT_VERSION_CONFLICT`. */
    WITHDRAW_VERSION_WRONG_CODE,

    /** Die falsche Version von `propose` ist kein `OBJECT_VERSION_CONFLICT`. */
    PROPOSE_VERSION_WRONG_CODE,

    /** `propose` prüft die Version des Objekts vor der Berechtigung. */
    PROPOSE_VERSION_BEFORE_PERMISSION,

    /** `propose` prüft den offenen Vorschlag vor der Version. */
    PROPOSE_PENDING_BEFORE_VERSION,

    /** `propose` prüft die Definition vor der Version. */
    PROPOSE_DEFINITION_BEFORE_VERSION,

    /** Ein unbekanntes Objekt beantwortet `propose` (`UPDATE`, `DELETE`) mit `OBJECT_VERSION_CONFLICT`. */
    PROPOSE_UNKNOWN_AS_VERSION_CONFLICT,

    /** `baseVersion` eines `UPDATE` und `DELETE` ist 0. */
    BASE_VERSION_ZERO,

    /** `baseVersion` eines `UPDATE` und `DELETE` ist immer 1. */
    BASE_VERSION_FIXED_ONE,

    /** `baseVersion` eines `CREATE` nennt die erwartete Version. */
    CREATE_CARRIES_BASE_VERSION,

    /** `propose` weist die Form nicht ab, bevor es die Berechtigung prüft. */
    FORM_AFTER_PERMISSION,

    /** Ein `CREATE` mit Kennung des Objekts wird angenommen. */
    FORM_CREATE_ID_IGNORED,

    /** Ein `CREATE` mit erwarteter Version wird angenommen. */
    FORM_CREATE_VERSION_IGNORED,

    /** Ein `UPDATE` oder `DELETE` ohne Kennung des Objekts wird nicht als Form abgewiesen. */
    FORM_ID_MISSING_ACCEPTED,

    /** Ein `UPDATE` oder `DELETE` ohne erwartete Version wird nicht als Form abgewiesen. */
    FORM_VERSION_MISSING_ACCEPTED,

    /** Ein `CREATE` oder `UPDATE` ohne Definition wird angenommen. */
    FORM_PROPOSAL_MISSING_ACCEPTED,

    /** Ein `DELETE` mit Definition wird angenommen. */
    FORM_DELETE_PROPOSAL_IGNORED,

    /** `list` ohne `limit` liefert alle Einträge. */
    LIMIT_DEFAULT_UNBOUNDED,

    /** `limit` 0 wird angenommen. */
    LIMIT_ZERO_ACCEPTED,

    /** Ein negatives `limit` wird angenommen. */
    LIMIT_NEGATIVE_ACCEPTED,

    /** Ein `limit` über 1000 wird angenommen. */
    LIMIT_ABOVE_MAX_ACCEPTED,

    /** `limit` 1000 wird abgewiesen. */
    LIMIT_MAX_REJECTED,

    /** `limit` 1 wird abgewiesen. */
    LIMIT_ONE_REJECTED,
}
