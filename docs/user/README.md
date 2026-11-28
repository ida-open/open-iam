# Anwenderdokumentation: Ich will …

**Art dieses Dokuments:** Wegweiser. Er enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks.

## Eine Anwendung bauen (Entwickler/Integrator)

- [Bausteine auswählen und Java-Version prüfen](komposition.md#bausteine-auswählen-und-einbinden)
- [Ports verdrahten](komposition.md#ports-verdrahten) und
  [das Datenbankschema aktuell halten](komposition.md#das-datenbankschema-aktuell-halten)
- [Das Framework initialisieren](komposition.md#das-framework-initialisieren) und
  [abschalten](komposition.md#das-framework-abschalten)
- [Mit Spring Boot oder Micronaut verdrahten](komposition.md#mit-spring-boot-oder-micronaut-verdrahten)
- [In einem JVM-Prozess betreiben](komposition.md#alles-in-einem-jvm-prozess-betreiben) oder
  [auf mehrere Services verteilen](komposition.md#auf-mehrere-services-verteilen)
- [Den Mandanten eines Aufrufs bestimmen](komposition.md#den-mandanten-eines-aufrufs-bestimmen)
- [Meine Komposition prüfen](komposition.md#die-komposition-prüfen)
- [Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md)

## Mandanten und Berechtigungen einrichten

- [Mandanten anlegen](mandanten-verwalten.md#einen-mandanten-anlegen),
  [sperren](mandanten-verwalten.md#einen-mandanten-sperren) oder
  [löschen](mandanten-verwalten.md#einen-mandanten-löschen)
- [Einen neuen Mandanten in Betrieb nehmen](autorisierung-einrichten.md#einen-neuen-mandanten-in-betrieb-nehmen)
- [Principals zuordnen](autorisierung-einrichten.md#principals-identitäten-zuordnen)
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
- [Organisation und Dienstidentitäten pflegen](zugriffe-verwalten.md#organisation-und-vorgesetzte-pflegen)

## Zielsysteme und Quellen anbinden

- [Ein Ziel einrichten](ziele-und-quellen.md#ein-ziel-einrichten-und-ändern)
- [Eine Gruppe, Rolle oder Policy entfernen](ziele-und-quellen.md#eine-gruppe-rolle-oder-policy-aus-dem-ziel-entfernen)
- [Vorhandene Konten übernehmen](ziele-und-quellen.md#vorhandene-konten-übernehmen)
- [Eine führende Quelle anbinden](ziele-und-quellen.md#eine-führende-quelle-anbinden)
- [Active Directory anbinden](ziele-und-quellen.md#active-directory-anbinden)

## Die Installation betreiben (Betreiber)

- [Eingaben des Betreibers festlegen](betrieb-restore.md#die-eingaben-des-betreibers-festlegen)
- [Die Ablage einrichten](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) oder
  [ohne sie betreiben](betrieb-restore.md#ohne-ablage-betreiben)
- [Die Datenhaltung wiederherstellen](betrieb-restore.md#datenhaltung-wiederherstellen)
- [Den Messaging-Broker einrichten](betrieb-messaging.md#dauerhaftigkeit-im-messaging-broker)
- [Rechte im Ziel begrenzen](betrieb-rechte-im-ziel.md)
- [Eine TLS-Verbindung reparieren](betrieb-transportabsicherung.md#eine-gescheiterte-verbindung-beheben)
