# Anwenderdokumentation: Ich will …

**Art dieses Dokuments:** Wegweiser. Er enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks.

Versionsnummern in den Beispielen sind Platzhalter.

Neu hier? Der [Überblick](ueberblick.md) zeigt mit zwei Schaubildern, wie die Teile zusammenspielen.

## Eine Anwendung bauen (Entwickler/Integrator)

- [Eine erste IAM-Anwendung vom leeren Projekt
  aufbauen](komposition.md#eine-erste-iam-anwendung-vom-leeren-projekt-aufbauen)
- [Bausteine auswählen und Java-Version prüfen](komposition.md#bausteine-auswählen-und-einbinden)
- [Ports verdrahten](komposition.md#ports-verdrahten) und
  [das Datenbankschema aktuell halten](komposition.md#das-datenbankschema-aktuell-halten)
- [Das Framework initialisieren](komposition.md#das-framework-initialisieren) und
  [abschalten](komposition.md#das-framework-abschalten)
- [Mit Spring Boot oder Micronaut verdrahten](komposition.md#mit-spring-boot-oder-micronaut-verdrahten)
- [In einem JVM-Prozess betreiben](komposition.md#alles-in-einem-jvm-prozess-betreiben) oder
  [auf mehrere Services verteilen](komposition.md#auf-mehrere-services-verteilen)
- [Access Tokens eines Identity Providers annehmen](komposition.md#access-tokens-eines-identity-providers-annehmen)
- [Den Mandanten eines Aufrufs bestimmen](komposition.md#den-mandanten-eines-aufrufs-bestimmen)
- [Zielsysteme in die Komposition aufnehmen](komposition.md#zielsysteme-in-die-komposition-aufnehmen),
  [Prozesse ausführen](komposition.md#prozesse-ausführen) und
  [Telemetrie anbinden](komposition.md#telemetrie-und-protokoll-anbinden)
- [Wiederholungen sicher machen](komposition.md#wiederholungen-sicher-machen)
- [Attribute pseudonymisieren](pseudonymisierung.md#die-pseudonymisierung-einrichten),
  [nach einem Wert suchen](pseudonymisierung.md#nach-einem-pseudonymisierten-wert-suchen),
  [Klartext zurückführen](pseudonymisierung.md#einen-klartext-zurückführen) und
  [Läufe wiederaufnehmen](pseudonymisierung.md#die-läufe-verfolgen-und-wiederaufnehmen)
- [Meine Komposition prüfen](komposition.md#die-komposition-prüfen)
- [Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md)

## Mandanten und Berechtigungen einrichten

- [Mandanten anlegen](mandanten-verwalten.md#einen-mandanten-anlegen),
  [sperren](mandanten-verwalten.md#einen-mandanten-sperren) oder
  [löschen](mandanten-verwalten.md#einen-mandanten-löschen)
- [Einen neuen Mandanten in Betrieb nehmen](autorisierung-einrichten.md#einen-neuen-mandanten-in-betrieb-nehmen)
- [Principals zuordnen](autorisierung-einrichten.md#principals-identitäten-zuordnen)
- [Ein Regelpaket schreiben](regelpakete.md#eine-paketdatei-schreiben) und
  [unterschreiben](regelpakete.md#einen-stand-unterschreiben)
- [Prüfen, was Regeln zu einer Änderung
  sagen](regelpakete.md#prüfen-was-regeln-zu-einer-änderung-sagen)
- [Nachvollziehen, welche Regeln eine Änderung ausgewertet
  hat](regelpakete.md#nachvollziehen-welche-regeln-eine-änderung-ausgewertet-hat)
- [Ein Modell oder Regelpaket
  freigeben](autorisierung-einrichten.md#ein-regelpaket-oder-modell-freigeben-und-aktivieren)
- [Prüfen, wer was darf](autorisierung-einrichten.md#berechtigungen-prüfen-und-erklären)
- [Eine Aussperrung beheben](autorisierung-einrichten.md#eine-aussperrung-beheben)

## Zugriffe verwalten (fachlich Verantwortliche)

- [Eine Rolle anlegen](zugriffe-verwalten.md#eine-rolle-anlegen-oder-ändern) und
  [freigeben](zugriffe-verwalten.md#eine-rollenänderung-freigeben)
- [Zugriff beantragen](zugriffe-verwalten.md#zugriff-beantragen) und
  [genehmigen](zugriffe-verwalten.md#eine-anfrage-genehmigen-oder-ablehnen)
- [Mehrere Zugriffe auf einmal beantragen](zugriffe-verwalten.md#mehrere-zugriffe-auf-einmal-beantragen)
- [Mich vertreten lassen](zugriffe-verwalten.md#eine-vertretung-festlegen-und-beenden)
- [Zugriff auf einzelne Objekte anbieten](zugriffe-verwalten.md#ein-zugriffsangebot-anlegen)
- [Funktionstrennung festlegen](zugriffe-verwalten.md#eine-funktionstrennungsregel-festlegen)
- [Rezertifizieren](zugriffe-verwalten.md#eine-rezertifizierungskampagne-anlegen) und
  [Berichte abrufen](zugriffe-verwalten.md#berechtigungsberichte-abrufen)
- [Dem Start einer Kampagne mit automatischem Entzug
  zustimmen](zugriffe-verwalten.md#dem-start-einer-kampagne-mit-automatischem-entzug-zustimmen),
  [fehlende Prüfende beheben](zugriffe-verwalten.md#wenn-für-den-umfang-ein-prüfender-fehlt) und
  [überfällige Positionen von Hand entscheiden, wenn der automatische Entzug
  entfällt](zugriffe-verwalten.md#wenn-der-automatische-entzug-entfällt)
- [Eine Zuweisung direkt vornehmen oder
  entziehen](zugriffe-verwalten.md#eine-direkte-zuweisung-oder-einen-entzug-vornehmen)

## Identitäten verwalten

- [Eine Identität anlegen](identitaeten-verwalten.md#eine-identität-anlegen)
- [**Sofort sperren** (Sicherheitsvorfall)](identitaeten-verwalten.md#eine-identität-sofort-sperren) und
  [Sperre aufheben](identitaeten-verwalten.md#eine-sicherheitssperre-aufheben)
- [Verantwortete Dienstidentitäten nach Sperre oder Austritt
  absichern](identitaeten-verwalten.md#verantwortete-dienstidentitäten-nach-sperre-oder-austritt-absichern)
- [Beurlaubung](identitaeten-verwalten.md#eine-beurlaubung-eintragen-oder-beenden),
  [sofortiger Austritt](identitaeten-verwalten.md#eine-person-sofort-austreten-lassen),
  [Reaktivierung](identitaeten-verwalten.md#eine-ausgetretene-identität-reaktivieren) und
  [Löschen](identitaeten-verwalten.md#eine-identität-löschen), auch
  [ohne bestätigtes Konto](identitaeten-verwalten.md#das-löschen-ohne-bestätigtes-konto-freigeben)
- [Eintritt und Austritt datieren](identitaeten-verwalten.md#eintritt-austritt-und-wiedereintritt-datieren) oder
  [absagen](identitaeten-verwalten.md#einen-datierten-übergang-absagen-oder-verschieben)
- [Organisation und Vorgesetzte](identitaeten-verwalten.md#organisation-und-vorgesetzte-pflegen),
  [Dienstidentitäten](identitaeten-verwalten.md#eine-dienstidentität-führen)

## Zielsysteme und Quellen anbinden

- [Ein Ziel einrichten](ziele-und-quellen.md#ein-ziel-einrichten-und-ändern) und
  [entfernen](ziele-und-quellen.md#ein-ziel-entfernen)
- [Eine Gruppe, Rolle oder Policy entfernen](ziele-und-quellen.md#eine-gruppe-rolle-oder-policy-aus-dem-ziel-entfernen)
- [Leere Gruppen im Ziel aufräumen](ziele-und-quellen.md#leere-gruppen-im-ziel-aufräumen)
- [Ein gesperrtes Feld freischalten](ziele-und-quellen.md#ein-gesperrtes-feld-freischalten)
- [Neuen LDAP-Einträgen Hilfsklassen mitgeben](ziele-und-quellen.md#neuen-ldap-einträgen-hilfsklassen-mitgeben)
- [Verweise auf gelöschte LDAP-Konten entfernen](ziele-und-quellen.md#verweise-auf-gelöschte-ldap-konten-entfernen)
- [Vorhandene Konten übernehmen](ziele-und-quellen.md#vorhandene-konten-übernehmen)
- [Einem Programm Rechte in Keycloak geben](ziele-und-quellen.md#einem-programm-rechte-in-keycloak-geben)
- [Rechte an Gruppen, Rollen und
  Dienstkonten](ziele-und-quellen.md#rechte-an-gruppen-rollen-und-dienstkonten-eines-ziels-vergeben); als Betreiber
  [eindeutige Benutzer und Entities erklären](ziele-und-quellen.md#eindeutige-benutzer-und-entities-erklären)
- [Eine führende Quelle anbinden](ziele-und-quellen.md#eine-führende-quelle-anbinden)
- [SAP SuccessFactors als Quelle anbinden](ziele-und-quellen.md#sap-successfactors-als-führende-quelle-anbinden) und
  [Angaben dorthin zurückschreiben](ziele-und-quellen.md#angaben-nach-sap-successfactors-zurückschreiben)
- [Active Directory anbinden](ziele-und-quellen.md#active-directory-anbinden)
- [Aufträge überwachen und entscheiden](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden) und
  [einen verworfenen neu stellen](ziele-und-quellen.md#einen-verworfenen-auftrag-neu-stellen)
- [Änderungen im Ziel (Drift) behandeln](ziele-und-quellen.md#abweichungen-im-ziel-drift-behandeln)

## Die Installation betreiben (Betreiber)

- [Eingaben des Betreibers festlegen](betrieb-restore.md#die-eingaben-des-betreibers-festlegen)
- [Die Ablage einrichten](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) oder
  [ohne sie betreiben](betrieb-restore.md#ohne-ablage-betreiben)
- [Die Datenhaltung wiederherstellen](betrieb-restore.md#datenhaltung-wiederherstellen)
- [Signaturschlüssel des Audits anlegen](betrieb-audit.md#die-signaturschlüssel-anlegen-und-wechseln),
  [Prüfpunkte überwachen](betrieb-audit.md#die-prüfpunkte-überwachen),
  [die Kette prüfen](betrieb-audit.md#die-audit-kette-prüfen),
  [das Aufbewahrungsverfahren ausführen](betrieb-audit.md#das-aufbewahrungsverfahren-ausführen) und
  [die Aufbewahrungsfrist benennen](betrieb-audit.md#die-aufbewahrungsfrist-benennen)
- [Das Audit eines Mandanten lesen](betrieb-audit.md#das-audit-eines-mandanten-lesen)
- [Die Auslöser des Betreibers absichern](betrieb-restore.md#auslöser-des-betreibers-absichern) und nach einem Restore
  [die Befunde auswerten](betrieb-restore.md#die-befunde-der-audit-prüfung-nach-einem-restore-auswerten)
- [Den Messaging-Broker einrichten](betrieb-messaging.md#dauerhaftigkeit-im-messaging-broker) und
  [abgewiesene Zustellungen untersuchen](betrieb-messaging.md#abgewiesene-zustellungen-untersuchen)
- [Rechte im Ziel begrenzen](betrieb-rechte-im-ziel.md), bei Keycloak auch
  [Verwalterkonten schützen](betrieb-rechte-im-ziel.md#keycloak-verwalterkonten-schützen)
- [Aufträge und Warteschlangen überblicken](auftraege-und-warteschlangen.md): Zustände je Auftragsart und wohin bei
  Gescheitertem
- [Eine TLS-Verbindung reparieren](betrieb-transportabsicherung.md#eine-gescheiterte-verbindung-beheben)
