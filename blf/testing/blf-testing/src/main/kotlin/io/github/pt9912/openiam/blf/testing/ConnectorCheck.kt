package io.github.pt9912.openiam.blf.testing

/**
 * Die Prüfungen des Connector-Vertrags: [fixtureId] ist der Fall, [label] die feste Bezeichnung der Zeile im Nachweis.
 * [mayLackSubject] sagt, ob es den Gegenstand an einem Ziel geben kann oder nicht (SPEC-682 Nr. 2 c)).
 */
enum class ConnectorCheck(val fixtureId: String, val label: String, val mayLackSubject: Boolean = false) {
    OPERATION("PTC-CT-01", "Lesen, Schreiben, Lesen"),
    ACTIVE_ABSENT("PTC-CT-01", "Aktivsein ohne DISABLE"),
    FIELD_READ("PTC-CT-01", "Feld lesen"),
    FIELD_ENTRIES("PTC-CT-01", "Zwei Einträge setzen, einen entfernen"),
    FIELD_CLEARED("PTC-CT-01", "Feld leeren"),
    FIELD_WHEN_EMPTY("PTC-CT-01", "Wirkung des leeren Felds"),
    DUPLICATE_ENTRY("PTC-CT-01", "Doppelter Eintrag"),
    ENTRY_LIMIT("PTC-CT-01", "Menge über der Höchstzahl"),
    ENTRY_PAGE("PTC-CT-01", "Zweite Seite der Einträge fällt aus"),
    LAST_MEMBER("PTC-CT-01", "Letztes Mitglied entfernen"),
    MEMBERS_WHEN_EMPTY("PTC-CT-01", "Wirkung der leeren Mitgliedermenge"),
    UNDESCRIBED("PTC-CT-02", "Nicht beschriebene Operation"),
    INVENTORY_PAGES("PTC-CT-04", "Vollständig erst mit der letzten Seite"),
    INVENTORY_INCOMPLETE("PTC-CT-04", "Unvollständiger Bestand", mayLackSubject = true),
    INVENTORY_UNREADABLE("PTC-CT-04", "Nicht lesbarer Bestand"),
    CREDENTIAL_READ("PTC-CT-05", "Zugangsdaten in der Antwort auf read", mayLackSubject = true),
    CREDENTIAL_LIST("PTC-CT-05", "Zugangsdaten in der Antwort auf list", mayLackSubject = true),
    CREDENTIAL_APPLY("PTC-CT-05", "Zugangsdaten in der Antwort auf apply", mayLackSubject = true),
    CREDENTIAL_ERROR("PTC-CT-05", "Zugangsdaten im Fehlertext des Ziels", mayLackSubject = true),
    SECRET_FIELD("PTC-CT-05", "Feld mit secret"),
    IDENTITY("PTC-CT-06", "Identität"),
    VERSION("PTC-CT-06", "Version nach SemVer 2.0"),
    TARGET_KIND("PTC-CT-06", "Zielart der Komposition"),
    CONTEXT("PTC-CT-07", "Kontext des Nachweises"),
    ADD_ONE_MEMBER("PTC-CT-12", "Ein Mitglied hinzufügen"),
    REMOVE_ONE_MEMBER("PTC-CT-12", "Ein Mitglied entfernen"),
    CHANGE_BETWEEN("PTC-CT-12", "Änderung zwischen Lesen und Schreiben"),
    KEPT_TOGETHER("PTC-CT-19", "Entfernen in einer Operation", mayLackSubject = true),
    KEPT_SEPARATE("PTC-CT-19", "Entfernen in zwei Operationen", mayLackSubject = true),
    KEPT_REPLACED("PTC-CT-19", "Ersetzen des Werts", mayLackSubject = true),
    CREATE_AFTER_READ("PTC-CT-22", "Objekt seit dem Lesen vorhanden", mayLackSubject = true),
    CREATE_BETWEEN("PTC-CT-22", "Objekt entsteht vor dem anlegenden Aufruf", mayLackSubject = true),
    CREATE_LATE("PTC-CT-22", "Anlage wirkt nach verlorener Antwort", mayLackSubject = true),
    UNLISTED_FIELD("PTC-CT-38", "Feld außerhalb des Deskriptors", mayLackSubject = true),
    STATE_NOT_SHOWN("PTC-CT-38", "Aktivsein nicht genannt", mayLackSubject = true),
}
