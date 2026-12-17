package io.github.pt9912.openiam.blf.testing.memory

/**
 * Eingespielte Verletzung des Vertrags in den Testdoubles von Prozess, Messaging und Observability. Ein Double ohne
 * [EngineDefect] erfüllt ihn; mit einem bricht es genau die Zusage, die der Name nennt, und der Fall, der sie prüft,
 * muss rot werden (EngineContractViolationTest).
 */
enum class EngineDefect {
    /** `advance` wird nach `DONE` weiter aufgerufen. */
    CALLS_AFTER_DONE,

    /** `WAIT` mit `delay` wirkt ohne Wartezeit: der nächste Aufruf folgt sofort. */
    IGNORES_DELAY,

    /** `WAIT` ohne `delay` bleibt bis zum nächsten `wake` stehen. */
    WAIT_WITHOUT_DELAY_AWAITS_WAKE,

    /** `cancel` einer unbekannten Ausführung beendet die anderen Ausführungen. */
    CANCEL_UNKNOWN_ENDS_OTHERS,

    /** `wake` während des Wartens wirkt erst mit Ablauf von `delay`. */
    WAKE_IGNORED_WHILE_WAITING,

    /** Nach zehn Ausnahmen von `advance` endet die Ausführung. */
    ABANDONS_AFTER_FAILURES,

    /** Ein Neustart verliert die angenommenen Ausführungen. */
    RESTART_LOSES_EXECUTIONS,

    /** `cancel` beendet die Ausführung nicht. */
    CANCEL_KEEPS_RUNNING,

    /** `cancel` einer unbekannten Ausführung wirft. */
    CANCEL_UNKNOWN_FAILS,

    /** `wake` bei nicht erreichbarer Engine kehrt ohne Ausnahme zurück. */
    WAKE_SWALLOWS_UNREACHABLE,

    /** `cancel` bei nicht erreichbarer Engine kehrt ohne Ausnahme zurück. */
    CANCEL_SWALLOWS_UNREACHABLE,

    /** `wake` endet bei nicht erreichbarer Engine mit `Error`. */
    WAKE_ERROR_ON_UNREACHABLE,

    /** `cancel` endet bei nicht erreichbarer Engine mit `Error`. */
    CANCEL_ERROR_ON_UNREACHABLE,

    /** `publish` kehrt zurück, bevor der Broker die Nachricht führt. */
    PUBLISH_BEFORE_STORED,

    /** `publish` gelingt bei vollem Speicher, ohne die Nachricht zu führen. */
    PUBLISH_OK_WHEN_FULL,

    /** `publish` gelingt bei nicht erreichbarem Broker, ohne die Nachricht zu führen. */
    PUBLISH_OK_WHEN_UNREACHABLE,

    /** `publish` bestätigt mit einer Kopie auf einem verfügbaren Knoten. */
    CONFIRMS_WITH_ONE_COPY,

    /** `publish` bestätigt mit drei verfügbaren Knoten, führt die Nachricht aber allein auf dem führenden Knoten. */
    LEADER_ONLY_COPY,

    /** Nach `RETRY` stellt der Broker nicht erneut zu. */
    NO_REDELIVERY_AFTER_RETRY,

    /** Nach einem Abbruch der Verarbeitung stellt der Broker nicht erneut zu. */
    NO_REDELIVERY_AFTER_ABORT,

    /** Nach 25 Zustellungen ohne Quittung legt der Broker die Nachricht ab. */
    DROPS_AFTER_MAX_DELIVERIES,

    /** Eine Nachricht geht nur an das erste Abonnement ihres Typs. */
    ONE_ROLE_ONLY,

    /** Die Quittung einer Rolle nimmt die Nachricht auch den anderen Rollen. */
    ACKNOWLEDGE_REMOVES_FOR_ALL_ROLES,

    /** Ein Abonnement führt `RelationChanged.v2` nicht. */
    IGNORES_RELATION_TYPE,

    /** Eine erneute Zustellung trägt einen leeren Inhalt. */
    EMPTIES_BODY_ON_REDELIVERY,

    /** Nachrichten, die bei angehaltenen Verbrauchern eintreffen, gehen den Abonnements verloren. */
    DROPS_WHILE_CONSUMERS_DOWN,

    /** Ein Abonnement liest erst ab dem ersten Empfang. */
    SUBSCRIPTION_STARTS_AT_FIRST_RECEIVE,

    /** Header erreichen die Verarbeitung nur mit `tenantId` und `messageId`. */
    DROPS_HEADERS,

    /** Der Schlüssel wird beim Broker in Kleinschreibung geführt. */
    CHANGES_KEY,

    /** Der Inhalt läuft über eine UTF-8-Zeichenkette. */
    CHANGES_BODY,

    /** Der Typ erreicht die Verarbeitung in Kleinschreibung. */
    CHANGES_TYPE,

    /** Die Umsetzung des Eingangs prüft den Prüfwert mit dem Typ aus der Outbox statt mit dem der Nachricht. */
    INTAKE_IGNORES_TYPE,

    /** Die Umsetzung des Eingangs prüft den Prüfwert mit dem Inhalt aus der Outbox statt mit dem der Nachricht. */
    INTAKE_IGNORES_BODY,

    /** Der Name des Abonnements erreicht die Verarbeitung in Kleinschreibung. */
    RENAMES_SUBSCRIPTION,

    /** `verify` besteht mit einem verletzenden Ziel. */
    ACCEPTS_VIOLATING_TARGET,

    /** `verify` prüft die Ziele auch mit `DEVIATION`. */
    DEVIATION_STILL_CHECKED,

    /** `verify` besteht ohne Leserecht auf die Ziele. */
    IGNORES_MISSING_READ_RIGHT,

    /** `verify` legt die Abonnements an, bevor es eine verletzte Einstellung meldet. */
    CREATES_BEFORE_REJECTING,

    /** Der Fehler von `verify` nennt die Einstellung nicht. */
    ERROR_WITHOUT_SETTING,

    /** Der Fehler von `verify` nennt das Ziel nicht. */
    ERROR_WITHOUT_TARGET,

    /** `verify` meldet einen nicht erreichbaren Broker als `MESSAGING_CONFIGURATION_INVALID`. */
    UNREACHABLE_AS_INVALID,

    /** `verify` meldet nach der Wiederkehr des Brokers `VERIFIED`, auch bei verletzter Einstellung. */
    UNREACHABLE_THEN_UNCHECKED,

    /** Ein Signal trägt am Empfänger ein Attribut, das der Aufrufer nicht nannte. */
    ADDS_ATTRIBUTE,

    /** Der Name eines Signals trägt am Empfänger ein Präfix. */
    CHANGES_NAME,

    /** Ein Zähler erreicht den Empfänger um eins erhöht. */
    CHANGES_VALUE,

    /** Ein Logeintrag erreicht den Empfänger ohne Felder. */
    DROPS_LOG_FIELDS,

    /** Ein Span mit `parent` beginnt einen neuen Trace. */
    PARENT_IGNORED,

    /** Ein Span ohne `parent` beginnt einen neuen Trace statt im laufenden Kontext zu liegen. */
    CURRENT_IGNORED,

    /** Eine Operation wirft, wenn der Empfänger nicht erreichbar ist. */
    THROWS_WHEN_UNREACHABLE,

    /** Eine Operation wartet bei vollem Puffer, bis Platz ist. */
    BLOCKS_WHEN_FULL,

    /** Ein Logeintrag trägt am Empfänger den Zeitpunkt des Exports statt den des Eintrags. */
    LOG_TIMESTAMP_AT_EXPORT,

    /** `end` überträgt stets dasselbe Ergebnis statt des übergebenen. */
    END_RESULT_CONSTANT,

    /** `unregister` beendet das Abrufen nicht. */
    UNREGISTER_KEEPS_READING,

    /** Das zweite `unregister` wirft. */
    UNREGISTER_TWICE_THROWS,

    /** Ein Span ohne `parent` und ohne laufenden Kontext liegt im Trace des zuletzt begonnenen Spans. */
    FRESH_SPAN_JOINS_LAST_TRACE,

    /** `read` eines Momentwerts wird einmal bei der Anmeldung aufgerufen. */
    GAUGE_READ_ONCE,

    /** Wirft ein `read`, entfallen alle Momentwerte dieses Zyklus. */
    GAUGE_FAILURE_DROPS_ALL,
}
