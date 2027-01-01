package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags von `ObjectCommandPort` und `ObjectQueryPort` (SPEC-440). Ein Double ohne
 * [ObjectPortDefect] erfüllt ihn; mit einem bricht es genau die Zusage, die der Name nennt, und der Fall, der sie
 * prüft, muss rot werden (ObjectPortViolationTest). `CMD_` verletzt `ObjectCommandPort`, `QRY_` `ObjectQueryPort`.
 */
enum class ObjectPortDefect {
    /** Die Form der `commandId` wird nicht geprüft. */
    CMD_CID_UNCHECKED,

    /** Eine `commandId` mit 128 Zeichen wird abgewiesen. */
    CMD_CID_LENGTH_127,

    /** Eine `commandId` mit 129 Zeichen wird angenommen. */
    CMD_CID_LENGTH_129,

    /** Eine leere `commandId` wird angenommen. */
    CMD_CID_EMPTY_ACCEPTED,

    /** Eine `commandId` mit einem Zeichen wird abgewiesen. */
    CMD_CID_MIN_2,

    /** Die `commandId` eines Erfolgs wird nicht aufgezeichnet: Die Wiederholung wirkt noch einmal. */
    CMD_CID_NOT_RECORDED,

    /** Dieselbe `commandId` mit anderem Inhalt wird als Wiederholung behandelt. */
    CMD_CID_CONFLICT_IGNORED,

    /** Die Wiederholung mit gleichem Inhalt wirkt noch einmal und liefert ein neues Ergebnis. */
    CMD_CID_REPLAY_REAPPLIES,

    /** Eine `commandId` gilt für alle Operationen zugleich. */
    CMD_CID_SHARED_ACROSS_OPERATIONS,

    /** Eine `commandId` gilt für alle Principals zugleich. */
    CMD_CID_SHARED_ACROSS_PRINCIPALS,

    /** Eine `commandId` gilt über alle Aussteller. */
    CMD_CID_IGNORES_ISSUER,

    /** Eine `commandId` gilt über alle Mandanten. */
    CMD_CID_IGNORES_TENANT,

    /** Auch ein abgewiesener Aufruf zeichnet seine `commandId` auf. */
    CMD_CID_RECORDS_REJECTION,

    /** Der Inhalt eines `update` für den Vergleich nennt die erwartete Version nicht. */
    CMD_CID_CONTENT_WITHOUT_VERSION,

    /** Eine ändernde Operation wirkt vor `READY`. */
    CMD_READY_UNCHECKED,

    /** Eine ändernde Operation wirkt im gesperrten Mandanten. */
    CMD_SUSPENDED_ALLOWED,

    /** Ein gelöschter Mandant endet mit `TENANT_SUSPENDED`. */
    CMD_DELETED_AS_SUSPENDED,

    /** `create` prüft `object.create` nicht. */
    CMD_CREATE_RIGHT_UNCHECKED,

    /** `update` prüft `object.update` nicht. */
    CMD_UPDATE_RIGHT_UNCHECKED,

    /** `delete` prüft `object.delete` nicht. */
    CMD_DELETE_RIGHT_UNCHECKED,

    /** Das Anlegen einer Relation prüft `relation.create` nicht. */
    CMD_RELATION_CREATE_RIGHT_UNCHECKED,

    /** Das Entfernen einer Relation prüft `relation.delete` nicht. */
    CMD_RELATION_DELETE_RIGHT_UNCHECKED,

    /** Die Berechtigung wird nach der Existenz geprüft: Eine fehlende Kennung ist ohne Recht `OBJECT_NOT_FOUND`. */
    CMD_PERMISSION_AFTER_EXISTENCE,

    /** Die Berechtigung wird nach der erwarteten Version geprüft. */
    CMD_PERMISSION_AFTER_VERSION,

    /** Ein unbekannter Typ endet vor der Berechtigung mit `SCHEMA_VALIDATION_FAILED`. */
    CMD_UNKNOWN_TYPE_BEFORE_PERMISSION,

    /** Ein unbekanntes Attribut wird angenommen. */
    CMD_UNKNOWN_ATTRIBUTE_ACCEPTED,

    /** Ein berechnetes Attribut wird angenommen. */
    CMD_CALCULATED_ATTRIBUTE_ACCEPTED,

    /** Eine fremde `schemaVersion` wird angenommen. */
    CMD_SCHEMA_VERSION_UNCHECKED,

    /** Eine fremde `schemaVersion` weist ab, nachdem `create` das Objekt geschrieben hat. */
    CMD_SCHEMA_VERSION_MUTATES,

    /** Das Ergebnis nennt keine `schemaVersion`. */
    CMD_RESULT_SCHEMA_VERSION_EMPTY,

    /** Ein angelegtes Objekt hat die `version` 0. */
    CMD_CREATE_STARTS_AT_ZERO,

    /** `create` legt die Relationen des Befehls nicht an. */
    CMD_CREATE_IGNORES_RELATIONS,

    /** Das Ergebnis von `create` nennt die angelegten Relationen nicht. */
    CMD_CREATE_RESULT_NO_RELATIONS,

    /** Eine Relation bei der Anlage erhöht die `version` des Objekts. */
    CMD_CREATE_RELATIONS_BUMP_VERSION,

    /** Eine Änderung erhöht die `version` nicht. */
    CMD_UPDATE_NO_VERSION_BUMP,

    /** Eine Änderung erhöht die `version` um 2. */
    CMD_UPDATE_BUMPS_BY_TWO,

    /** Eine Änderung ohne geänderten Wert erhöht die `version`. */
    CMD_UPDATE_NOOP_BUMPS,

    /** `null` für ein fehlendes Attribut gilt als Änderung. */
    CMD_UPDATE_NULL_ABSENT_BUMPS,

    /** `null` entfernt den Wert nicht. */
    CMD_UPDATE_NULL_KEEPS_VALUE,

    /** Ein nicht genanntes Attribut entfällt. */
    CMD_UPDATE_DROPS_UNNAMED,

    /** Relationen in einer Änderung erhöhen die `version` des Objekts. */
    CMD_UPDATE_RELATION_BUMPS_VERSION,

    /** Die Werte gelten, auch wenn eine Relation der Änderung abgewiesen wird. */
    CMD_UPDATE_RELATION_FAILURE_KEEPS_PROPERTIES,

    /** Die erwartete Version wird nicht geprüft. */
    CMD_VERSION_UNCHECKED,

    /** Allein eine zu kleine erwartete Version weist ab. */
    CMD_VERSION_ONLY_LOWER_REJECTED,

    /** Allein eine zu große erwartete Version weist ab. */
    CMD_VERSION_ONLY_HIGHER_REJECTED,

    /** Eine fehlende Kennung endet mit `OBJECT_VERSION_CONFLICT`. */
    CMD_MISSING_IS_VERSION_CONFLICT,

    /** Eine Änderung findet das Objekt eines anderen Mandanten. */
    CMD_OBJECT_IGNORES_TENANT,

    /** Die erwartete Version einer zu entfernenden Relation im `update` wird nicht geprüft. */
    CMD_RELATION_REMOVE_VERSION_UNCHECKED,

    /** `min` der Kardinalität wird nicht geprüft. */
    CMD_CARDINALITY_MIN_UNCHECKED,

    /** `min` gilt für den Stand ohne die angelegten Relationen der Änderung. */
    CMD_CARDINALITY_MIN_BEFORE_ADD,

    /** `max` der Kardinalität wird nicht geprüft. */
    CMD_CARDINALITY_MAX_UNCHECKED,

    /** `max` der Kardinalität lässt eine Relation mehr zu. */
    CMD_CARDINALITY_MAX_PLUS_ONE,

    /** `delete` prüft die erwartete Version nicht. */
    CMD_DELETE_VERSION_UNCHECKED,

    /** Die Version der Löschung ist die letzte, nicht die letzte plus 1. */
    CMD_DELETE_VERSION_UNCHANGED,

    /** `delete` entfernt das Objekt nicht. */
    CMD_DELETE_KEEPS_OBJECT,

    /** `delete` entfernt die ausgehenden Relationen nicht. */
    CMD_DELETE_KEEPS_OUTGOING,

    /** Eine Relation des Objekts auf sich selbst zählt als eingehende Referenz. */
    CMD_DELETE_SELF_REFERENCE_BLOCKS,

    /** `delete` weist ein Objekt mit eingehender Referenz nicht ab. */
    CMD_DELETE_IGNORES_REFERENCES,

    /** `delete` entfernt die eingehenden Relationen und weist nicht ab. */
    CMD_DELETE_CASCADES_INCOMING,

    /** Die eingehenden Referenzen werden vor der erwarteten Version geprüft. */
    CMD_DELETE_REFERENCED_BEFORE_VERSION,

    /** Die ausgehenden Relationen entfallen, bevor eine eingehende Referenz abweist. */
    CMD_DELETE_REMOVES_OUTGOING_BEFORE_CHECK,

    /** `OBJECT_REFERENCED` nennt die Kennungen der lesbaren Quellen. */
    CMD_DELETE_REFERENCED_NAMES_READABLE,

    /** `OBJECT_REFERENCED` nennt die Kennungen der verborgenen Quellen. */
    CMD_DELETE_REFERENCED_NAMES_HIDDEN,

    /** `OBJECT_REFERENCED` nennt die Kennungen aller Quellen. */
    CMD_DELETE_REFERENCED_NAMES_ALL,

    /** Eine angelegte Relation hat die `version` 0. */
    CMD_RELATION_STARTS_AT_ZERO,

    /** `createRelation` legt eine bestehende Relation ein zweites Mal an. */
    CMD_RELATION_EXISTING_DUPLICATES,

    /** Eine fehlende Quelle endet mit `RELATION_INVALID`. */
    CMD_RELATION_MISSING_SOURCE_INVALID,

    /** Ein fehlendes Ziel endet mit `OBJECT_NOT_FOUND`. */
    CMD_RELATION_TARGET_MISSING_NOT_FOUND,

    /** Ein Ziel, das der Principal nicht lesen darf, wird angenommen. */
    CMD_RELATION_TARGET_UNREADABLE_ACCEPTED,

    /** Ein nicht lesbares Ziel endet mit `ACCESS_DENIED`, nicht mit `RELATION_INVALID`. */
    CMD_RELATION_TARGET_UNREADABLE_DISTINGUISHABLE,

    /** Ein Ziel eines anderen Mandanten wird angenommen. */
    CMD_RELATION_TARGET_OTHER_TENANT_ACCEPTED,

    /** Das Anlegen oder Entfernen einer Relation erhöht die `version` der Quelle. */
    CMD_RELATION_BUMPS_OBJECT_VERSION,

    /** `deleteRelation` prüft die erwartete Version nicht. */
    CMD_RELATION_DELETE_VERSION_UNCHECKED,

    /** Die Version der Löschung einer Relation ist die letzte, nicht die letzte plus 1. */
    CMD_RELATION_DELETE_VERSION_UNCHANGED,

    /** `deleteRelation` entfernt die Relation nicht. */
    CMD_RELATION_DELETE_KEEPS_RELATION,

    /** Eine fehlende Relation endet mit `ACCESS_DENIED`, auch mit dem Recht. */
    CMD_RELATION_MISSING_DENIED,

    /** Eine lesende Operation wirkt vor `READY`. */
    QRY_READY_UNCHECKED,

    /** Eine lesende Operation wirkt im gesperrten Mandanten. */
    QRY_SUSPENDED_ALLOWED,

    /** `get` liefert ein Objekt eines anderen Mandanten. */
    QRY_GET_IGNORES_TENANT,

    /** `get` liefert ein Objekt, das der Principal nicht lesen darf. */
    QRY_GET_UNREADABLE_ACCEPTED,

    /** Ein Objekt, das der Principal nicht lesen darf, endet mit `OBJECT_NOT_FOUND`. */
    QRY_GET_UNREADABLE_NOT_FOUND,

    /** Eine fehlende Kennung endet ohne Leserecht am Typ mit `OBJECT_NOT_FOUND`. */
    QRY_GET_MISSING_UNPRIVILEGED_NOT_FOUND,

    /** Die gelesene Instanz trägt keine `schemaVersion`. */
    QRY_GET_SCHEMA_VERSION_EMPTY,

    /** Seiten und Listen sind nicht nach Kennung geordnet. */
    QRY_ORDER_UNSORTED,

    /** Seiten und Listen ordnen nach der vorzeichenbehafteten Kennung. */
    QRY_ORDER_SIGNED,

    /** Die Seite beginnt mit dem Eintrag `cursor`. */
    QRY_CURSOR_INCLUSIVE,

    /** Ein `cursor` ohne die Form einer Kennung wird angenommen. */
    QRY_CURSOR_MALFORMED_ACCEPTED,

    /** `limit` wird nicht geprüft. */
    QRY_LIMIT_UNCHECKED,

    /** `limit` 1000 wird abgewiesen. */
    QRY_LIMIT_MAX_EXCLUSIVE,

    /** `limit` 1001 wird angenommen. */
    QRY_LIMIT_ABOVE_MAX_ACCEPTED,

    /** `limit` 0 wird angenommen. */
    QRY_LIMIT_ZERO_ACCEPTED,

    /** `limit` 1 wird abgewiesen. */
    QRY_LIMIT_ONE_REJECTED,

    /** Die Voreinstellung von `limit` ist 50. */
    QRY_LIST_DEFAULT_LIMIT_WRONG,

    /** `list` beachtet `limit` nicht. */
    QRY_LIST_IGNORES_LIMIT,

    /** `list` nennt Objekte aller Mandanten. */
    QRY_LIST_IGNORES_TENANT,

    /** `list` ohne Leserecht am Typ liefert eine leere Seite. */
    QRY_LIST_NO_PRECONDITION,

    /** `list` nennt auch Objekte, die der Principal nicht lesen darf. */
    QRY_LIST_SHOWS_UNREADABLE,

    /** Ein nicht lesbares Objekt zählt gegen `limit`. */
    QRY_LIST_UNREADABLE_COUNTS,

    /** Jede nicht leere Seite trägt `nextCursor`. */
    QRY_LIST_CURSOR_ALWAYS,

    /** `nextCursor` steht auch, wenn allein ein nicht lesbares Objekt folgt. */
    QRY_LIST_CURSOR_FOR_UNREADABLE,

    /** `nextCursor` nennt das erste Objekt der nächsten Seite. */
    QRY_LIST_CURSOR_IS_NEXT_ID,

    /** `getRelation` und `listRelations` nennen Relationen anderer Mandanten. */
    QRY_RELATION_IGNORES_TENANT,

    /** Eine Relation, deren Deklaration das Lesen über die Objekt-Ports ausschließt, ist lesbar. */
    QRY_RELATION_HIDDEN_READABLE,

    /** Eine fehlende Relation endet auch mit Leserecht am Quelltyp mit `ACCESS_DENIED`. */
    QRY_RELATION_MISSING_DENIED,

    /** Eine fehlende Relation endet ohne Leserecht am Quelltyp mit `OBJECT_NOT_FOUND`. */
    QRY_RELATION_MISSING_UNPRIVILEGED_NOT_FOUND,

    /** Eine Relation mit nicht lesbarer Quelle ist lesbar. */
    QRY_RELATION_SOURCE_UNREADABLE_ACCEPTED,

    /** Eine Relation mit nicht lesbarem Ziel ist lesbar. */
    QRY_RELATION_TARGET_UNREADABLE_ACCEPTED,

    /** `listRelations` nennt Einträge, deren anderes Ende nicht lesbar ist. */
    QRY_RELATION_OTHER_END_UNREADABLE_SHOWN,

    /** `listRelations` mit `sourceId` und `targetId` wird angenommen. */
    QRY_RELATIONS_BOTH_ENDS_ACCEPTED,

    /** `listRelations` ohne `sourceId` und `targetId` wird angenommen. */
    QRY_RELATIONS_NO_END_ACCEPTED,

    /** `listRelations` wählt nicht nach dem genannten Ende. */
    QRY_RELATIONS_END_IGNORED,

    /** `listRelations` nimmt ein Ende an, das der Principal nicht lesen darf. */
    QRY_RELATIONS_END_UNREADABLE_ACCEPTED,

    /** `create` legt eine doppelt genannte Relation zweimal an. */
    CMD_CREATE_DUPLICATE_TARGETS,

    /** Das Entfernen einer nicht deklarierten Relationsart endet auch mit Recht an der Kennung mit `ACCESS_DENIED`. */
    CMD_UNKNOWN_RELATION_TYPE_DENIED,

    /** Das Entfernen einer Relationsart ohne Deklaration fragt kein Leserecht an der genannten Kennung. */
    CMD_UNDECLARED_REMOVAL_READ_UNCHECKED,

    /** Eine Relationsart ohne Deklaration folgt in `update` erst der Version. */
    CMD_UNDECLARED_REMOVAL_AFTER_VERSION,

    /** `relation.create` für eine Relationsart ohne Deklaration ist erlaubt, wenn das Recht sie nennt. */
    CMD_UNDECLARED_RELATION_CREATE_ALLOWED,

    /** `update` verlangt kein `object.read`. */
    CMD_UPDATE_READ_UNCHECKED,

    /** `delete` verlangt kein `object.read`. */
    CMD_DELETE_READ_UNCHECKED,

    /** `createRelation` verlangt kein `object.read` an der Quelle. */
    CMD_CREATE_RELATION_READ_UNCHECKED,

    /** `deleteRelation` verlangt kein `object.read` an der Quelle. */
    CMD_DELETE_RELATION_READ_UNCHECKED,

    /** `create` verlangt `object.read` am Typ. */
    CMD_CREATE_ASKS_READ,

    /** `create` verlangt `attribute.read` für die gesetzten Attribute. */
    CMD_CREATE_ASKS_ATTRIBUTE_READ,

    /** `update` verlangt kein `attribute.read` für die genannten Attribute. */
    CMD_UPDATE_ATTRIBUTE_READ_UNCHECKED,

    /** `update` nimmt `HIDE` für ein genanntes Attribut als Erlaubnis. */
    CMD_UPDATE_HIDE_ACCEPTED,

    /** `update` fragt `attribute.read` allein für gesetzte, nicht für entfernte Attribute. */
    CMD_UPDATE_REMOVED_ATTRIBUTE_UNCHECKED,

    /** `update` verlangt kein `attribute.write`. */
    CMD_UPDATE_ATTRIBUTE_WRITE_UNCHECKED,

    /** `create` verlangt kein `attribute.write`. */
    CMD_CREATE_ATTRIBUTE_WRITE_UNCHECKED,

    /** Die Wiederholung verlangt keine Leserechte. */
    CMD_CID_REPLAY_READ_UNCHECKED,

    /** Die Wiederholung verlangt weder das Recht zum Anlegen, Ändern oder Löschen noch die Rechte an Relationen. */
    CMD_CID_REPLAY_RIGHT_UNCHECKED,

    /** Die Wiederholung verlangt kein `attribute.write`. */
    CMD_CID_REPLAY_ATTRIBUTE_WRITE_UNCHECKED,

    /** Die Wiederholung verlangt kein Leserecht am Ziel einer angelegten Relation. */
    CMD_CID_REPLAY_TARGET_UNCHECKED,

    /** Eine zu entfernende Relation mit nicht lesbarem Ziel endet mit `RELATION_INVALID`. */
    CMD_REMOVE_HIDDEN_TARGET_INVALID,

    /** Das unlesbare Ziel einer entfernten Relation folgt erst dem Ziel einer angelegten. */
    CMD_REMOVE_TARGET_AFTER_ADDITION,

    /** Für eine fehlende Relation genügt beim Entfernen das Leserecht am Quelltyp. */
    CMD_MISSING_RELATION_ONLY_SOURCE_TYPE,

    /** `get` fragt `attribute.read` nicht. */
    QRY_GET_ATTRIBUTE_UNCHECKED,

    /** `get` weist bei `HIDE` für ein Attribut den ganzen Abruf ab. */
    QRY_GET_HIDE_DENIES,

    /** `getRelation` verlangt für eine fehlende Relation allein das Leserecht am Quelltyp. */
    QRY_RELATION_MISSING_ONLY_SOURCE_TYPE,

    /** `getRelation` fragt für eine Relationsart ohne Deklaration kein Leserecht an der genannten Kennung. */
    QRY_RELATION_UNDECLARED_UNCHECKED,

    /** `delete` verlangt `relation.delete` für die ausgehenden Relationen. */
    CMD_DELETE_ASKS_RELATION_RIGHT,

    /** `createRelation` prüft `max` vor der bestehenden Relation und weist sie an der Grenze ab. */
    CMD_RELATION_MAX_BEFORE_EXISTING,

    /** `get` liefert ein Objekt unter einem anderen Typ als dem genannten. */
    QRY_GET_IGNORES_TYPE,

    /** `list` nennt auch Objekte anderer Typen. */
    QRY_LIST_IGNORES_TYPE,

    /** `getRelation` liefert eine Relation unter einer anderen Relationsart als der genannten. */
    QRY_RELATION_TYPE_IGNORED,

    /** `listRelations` nennt auch Relationen anderer Arten. */
    QRY_RELATIONS_TYPE_IGNORED,

    /** Ein `cursor`, der keinen vorhandenen Eintrag nennt, wird abgewiesen. */
    QRY_CURSOR_MUST_EXIST,

    /** Eine Relation mit abweichendem Quelltyp wird angelegt. */
    CMD_RELATION_WRONG_SOURCE_ACCEPTED,

    /** Eine Relation mit abweichendem Zieltyp wird angelegt. */
    CMD_RELATION_WRONG_TARGET_ACCEPTED,

    /** Ein Update entfernt eine Relation einer anderen Quelle. */
    CMD_REMOVE_RELATION_WRONG_SOURCE_ACCEPTED,

    /** Eine fehlende Relation ist ohne Leserecht an beiden Typen `OBJECT_NOT_FOUND`. */
    CMD_MISSING_RELATION_DISCLOSED_WITHOUT_TYPE_READ,

    /** Beim ausdrücklichen Entfernen einer Relation genügt das Änderungsrecht auch bei unlesbarem Ziel. */
    CMD_REMOVE_TARGET_UNCHECKED,

    /** Das eingebettete Entfernen verlangt das Löschrecht auch für eine fehlende Relation. */
    CMD_REMOVE_ASKS_RELATION_RIGHT_FIRST,

    /** Das Entfernen per Relationsbefehl verlangt das Löschrecht auch für eine fehlende Relation. */
    CMD_DELETE_RELATION_ASKS_RIGHT_FIRST,

    /** Die Fehlermeldung zu einer fremden Relation gibt deren tatsächliche Quelle preis. */
    CMD_REMOVE_MESSAGE_REVEALS_OTHER_SOURCE,

    /** Das Ergebnis der Objektlöschung nennt die entfernten Relationen. */
    CMD_DELETE_NAMES_REMOVED_RELATIONS,

    /** Die Objektlöschung verlangt beim automatischen Entfernen einer Relation Leserecht am Ziel. */
    CMD_DELETE_ASKS_TARGET_READ,

    /** `list` prüft die Form der Typkennung nicht. */
    QRY_LIST_TYPE_FORM_UNCHECKED,

    /** `list` legt eine unbekannte Typdeklaration vor der Berechtigung offen. */
    QRY_LIST_UNKNOWN_TYPE_BEFORE_PERMISSION,

    /** `list` prüft Seiteneingaben vor der Berechtigung. */
    QRY_LIST_PAGE_BEFORE_PERMISSION,

    /** `listRelations` prüft die Form der Typkennung nicht. */
    QRY_RELATIONS_TYPE_FORM_UNCHECKED,

    /** `listRelations` legt eine unbekannte Typdeklaration vor der Berechtigung offen. */
    QRY_RELATIONS_UNKNOWN_TYPE_BEFORE_PERMISSION,

    /** `listRelations` prüft Seiteneingaben vor der Berechtigung. */
    QRY_RELATIONS_PAGE_BEFORE_PERMISSION,

    /** Eine Relation mit nicht lesbarem anderem Ende zählt gegen die Seitengröße. */
    QRY_RELATIONS_OTHER_END_UNREADABLE_COUNTS,

    /** Eine Relation mit nicht lesbarem anderem Ende begründet einen Folgecursor. */
    QRY_RELATIONS_CURSOR_FOR_UNREADABLE,

    /** Jeder Wächter erhält den Klartext der gesetzten pseudonymisierten Attribute. */
    CMD_GUARD_SEES_CLEAR_TEXT,

    /** Allein der erste Wächter erhält die Formen. */
    CMD_GUARD_SECOND_SEES_CLEAR_TEXT,

    /** Ein Wächter wird vor der Formbildung gerufen, auch wenn sie scheitert. */
    CMD_GUARD_BEFORE_PSEUDONYMIZATION,

    /** Bei gleichem Klartext erhält der Wächter die neue statt der gespeicherten Form. */
    CMD_GUARD_SEES_NEW_FORM_FOR_EQUAL,

    /** Ein Attribut ohne Ergebnis des Vergleichs ist als verglichen genannt. */
    CMD_GUARD_NAMES_UNCOMPARED,

    /** Ein abweichender Klartext ist nicht als verglichen genannt. */
    CMD_GUARD_OMITS_DIFFERENT,

    /** Dem Nachher fehlen die pseudonymisierten Attribute, die der Aufruf nicht nennt. */
    CMD_GUARD_OMITS_UNNAMED,

    /** Ohne verfügbaren Schlüsselstand speichert die Mutation den Klartext statt zu scheitern. */
    CMD_PSEUDO_PROVIDER_FAILURE_UNMAPPED,
    CMD_PSEUDO_VAULT_FAILURE_UNMAPPED,
    CMD_PSEUDO_FAILURE_EXPOSES_ADAPTER_MESSAGE,
    CMD_PSEUDO_SEAL_ROW_IGNORED,
    CMD_PSEUDO_VAULT_FIND_BEFORE_SEAL_ROW,
    CMD_PSEUDO_SEAL_ROW_END_IGNORED,
    CMD_PSEUDO_REUSE_WITHOUT_VAULT,
    CMD_PSEUDO_SEAL_BUDGET_ROLLED_BACK,
    CMD_PSEUDO_SEAL_ROW_ESCAPES_TRANSACTION,
    CMD_PSEUDO_LOOKUP_CONFLICT_NOT_RETRIED,
    CMD_PSEUDO_LOOKUP_CONFLICT_RETRIED_TWICE,
    CMD_PSEUDO_REPLAY_WITHOUT_RECORDED_MAC,
    CMD_PSEUDO_REPLAY_WITH_CURRENT_MAC,
    CMD_PSEUDO_FALLS_BACK_TO_CLEAR_TEXT,

    /** Eine Mutation, die mit `PSEUDONYMIZATION_UNAVAILABLE` endet, lässt Objekt und Relationen zurück. */
    CMD_PSEUDO_FAILURE_KEEPS_PARTIAL_STATE,

    /** Die `commandId` einer Mutation mit `PSEUDONYMIZATION_UNAVAILABLE` gilt: Die Wiederholung endet wieder so. */
    CMD_PSEUDO_UNAVAILABLE_IS_REPLAYED,

    /** Die Meldung von `PSEUDONYMIZATION_UNAVAILABLE` nennt den Klartext. */
    CMD_PSEUDO_MESSAGE_NAMES_CLEAR_TEXT,

    /** Die Pseudonymisierung geht der Berechtigung voraus. */
    CMD_PSEUDO_BEFORE_PERMISSION,

    /** Die Pseudonymisierung geht der Prüfung von Existenz und Version voraus. */
    CMD_PSEUDO_BEFORE_VERSION,

    /** Die Pseudonymisierung geht der Prüfung des Schemas voraus. */
    CMD_PSEUDO_BEFORE_SCHEMA,

    /** Die Pseudonymisierung geht der Prüfung der Relationen voraus. */
    CMD_PSEUDO_BEFORE_RELATIONS,

    /** Nur der MAC des neuen Befehlsinhalts geht vor den fachlichen Prüfungen in die Schlüsselprüfung. */
    CMD_PSEUDO_COMMAND_MAC_BEFORE_CHECKS,

    /** Fortführung eines vorhandenen Pseudonyms fordert einen aktiven Schlüssel an. */
    CMD_PSEUDO_REQUIRES_KEY_FOR_RETAINED,

    /** Das Entfernen eines vorhandenen Pseudonyms fordert einen aktiven Schlüssel an. */
    CMD_PSEUDO_REQUIRES_KEY_FOR_REMOVAL,

    /** Ein neuer stabiler Wert verlangt einen aktiven Siegelschlüssel. */
    CMD_PSEUDO_STABLE_NEEDS_VAULT,

    /** Ein fehlender früherer VAULT-Schlüssel hält neue Mutationen mit Klartext an. */
    CMD_PSEUDO_MISSING_OLD_VAULT_BLOCKS,

    /** Die aktive Provider-Angabe eines ruhenden Schlüssels wird akzeptiert. */
    CMD_PSEUDO_RETIRED_KEY_ACCEPTED,

    /** Eine Mutation ohne pseudonymisierten Wert endet bei fehlendem Schlüssel ebenso. */
    CMD_PSEUDO_BLOCKS_PLAIN_MUTATIONS,

    /** Ohne aktiven `MAC`-Schlüssel gelingt die Mutation eines stabilen Attributs. */
    CMD_PSEUDO_NO_ACTIVE_MAC_ACCEPTED,

    /** Ein rückführbares Attribut braucht keinen aktiven `MAC`-Schlüssel. */
    CMD_PSEUDO_TOKENIZED_WITHOUT_MAC,

    /** Ein neuer Tresoreintrag braucht keinen aktiven `VAULT`-Schlüssel. */
    CMD_PSEUDO_VAULT_NOT_NEEDED,

    /** Ein Schlüssel mit `revokedAt`, den der Provider als aktiv nennt, wird genutzt. */
    CMD_PSEUDO_REVOKED_KEY_ACCEPTED,

    /** Ein Schlüssel mit `compromisedFrom`, den der Provider als aktiv nennt, wird genutzt. */
    CMD_PSEUDO_COMPROMISED_KEY_ACCEPTED,

    /** Ein Schlüssel mit `destroyedAt`, den der Provider als aktiv nennt, wird genutzt. */
    CMD_PSEUDO_DESTROYED_KEY_ACCEPTED,

    /** Ein Schlüssel unter 128 Bit, den der Provider als aktiv nennt, wird genutzt. */
    CMD_PSEUDO_SHORT_KEY_ACCEPTED,

    /** Ein Schlüssel mit genau 128 Bit gilt als zu kurz. */
    CMD_PSEUDO_SHORT_KEY_BOUNDARY,

    /** Die Siegelungsgrenze wird nicht geprüft. */
    CMD_PSEUDO_LIMIT_UNCHECKED,

    /** Die letzte erlaubte Siegelung wird verweigert. */
    CMD_PSEUDO_LIMIT_ONE_EARLY,

    /** Eine Siegelung über der Grenze gelingt. */
    CMD_PSEUDO_LIMIT_ONE_LATE,

    /** Die Wiederverwendung eines Tresoreintrags zählt als Siegelung. */
    CMD_PSEUDO_LIMIT_ALSO_ON_REUSE,

    /** Ein stabiles Attribut zählt als Siegelung. */
    CMD_PSEUDO_LIMIT_ALSO_DETERMINISTIC,

    /** Die Siegelungen aller Mandanten zählen gegen dieselbe Grenze. */
    CMD_PSEUDO_LIMIT_SHARED_ACROSS_TENANTS,

    /** Ein neuer aktiver `VAULT`-Schlüssel erbt den Zähler des bisherigen. */
    CMD_PSEUDO_NEW_KEY_KEEPS_LIMIT,

    /** Ein fehlender erfasster Schlüssel mit `retiredAt` hält die Mutation nicht an. */
    CMD_PSEUDO_MISSING_RETIRED_IGNORED,

    /** Ein fehlender erfasster Schlüssel mit `revokedAt` hält die Mutation nicht an. */
    CMD_PSEUDO_MISSING_REVOKED_IGNORED,

    /** Ein fehlender erfasster Schlüssel mit `compromisedFrom` hält die Mutation nicht an. */
    CMD_PSEUDO_MISSING_COMPROMISED_IGNORED,

    /** Ein fehlender, einst aktiver Schlüssel ohne weiteren Zustand hält die Mutation nicht an. */
    CMD_PSEUDO_MISSING_ACTIVATED_IGNORED,

    /** Ein fehlender, erfasster, nie aktiver Schlüssel hält die Mutation an. */
    CMD_PSEUDO_MISSING_UNUSED_COUNTS,

    /** Ein fehlender, nie erfasster Schlüssel hält die Mutation an. */
    CMD_PSEUDO_MISSING_UNRECORDED_COUNTS,

    /** Ein fehlender, erfasst vernichteter Schlüssel hält die Mutation an. */
    CMD_PSEUDO_MISSING_DESTROYED_COUNTS,

    /** Ein fehlender Schlüssel hält nur die Mutation eines stabilen Attributs an. */
    CMD_PSEUDO_MISSING_ONLY_STABLE,
}
