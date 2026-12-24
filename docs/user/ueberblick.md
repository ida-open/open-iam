# Überblick: Wie die Teile zusammenspielen

**Art dieses Dokuments:** Wegweiser. Er enthält keine Anforderungen und keine Festlegungen; verbindlich ist die
[Spezifikation](../../spec/specification.md) des Frameworks. Weicht dieser Wegweiser von ihr ab, gilt die
Spezifikation.

**Für wen:** für alle, die Open IAM kennenlernen und zuerst das Ganze sehen wollen.

Die Schaubilder zeigen, was gebaut ist. Was geplant ist, steht unter [Was noch fehlt](#was-noch-fehlt).

## Die Teile

Open IAM ist kein Server, sondern eine Sammlung von Bibliotheken. Ihre Anwendung bindet sie ein und verbindet sie
miteinander; diese Verbindung heißt Komposition. Alles läuft im Prozess Ihrer Anwendung.

```mermaid
flowchart TB
  subgraph APP["Ihre Anwendung (ein JVM-Prozess)"]
    KOMP["Ihre Komposition:<br/>Aufrufe, eigene Typen,<br/>Schlüssel und Zugangsdaten"]
    subgraph IAM["Fachdomäne IAM (open-iam-*)"]
      ID["Identitäten"]
      ACC["Rollen und Zuweisungen"]
      PROV["Provisionierung"]
    end
    subgraph BLF["Allgemeiner Kern (blf-*)"]
      OBJ["Objekte und Relationen"]
      RULE["Regeln und Neuberechnung"]
      PROC["Prozesse"]
      POL["Berechtigungsprüfung"]
      AUD["Audit"]
    end
    PERS["Adapter der Datenhaltung"]
    ARCH["Adapter der Ablage"]
    KC["Connector für Keycloak"]
  end
  DB[("PostgreSQL:<br/>Datenhaltung")]
  DB2[("PostgreSQL:<br/>getrennte Ablage")]
  KEY["Keycloak"]

  KOMP --> IAM
  KOMP --> BLF
  IAM -->|"baut auf"| BLF
  BLF --> PERS
  BLF --> ARCH
  IAM --> PERS
  IAM --> ARCH
  PROV --> KC
  PERS --> DB
  ARCH --> DB2
  KC --> KEY
```

- **Allgemeiner Kern:** Er kennt Objekte, Regeln, Prozesse, Berechtigungen und das Audit, aber nichts von IAM.
- **Fachdomäne IAM:** Sie bringt Identitäten, Rollen und die Provisionierung mit und baut auf dem Kern auf, nie
  umgekehrt.
- **Adapter:** Sie verbinden das Framework mit der Außenwelt. Kern und Fachdomäne kennen nur die Schnittstelle, den
  Port, nicht das Produkt dahinter.
- **Getrennte Ablage:** Eine zweite Datenbank hält fest, was auch nach dem Wiederherstellen einer alten Sicherung gelten
  muss, zum Beispiel Löschungen und dauerhafte Sperrvermerke. Kern und Fachdomäne schreiben beide dorthin.

## Was bei einer Änderung geschieht

Das Beispiel stammt aus der Referenzanwendung: Eine Person wechselt in die Abteilung „berichte“. Ein Prozess weist ihr
deshalb eine Rolle zu, und die Rechte dieser Rolle kommen in Keycloak an. Ändert sich zugleich der Name, berechnet eine
Regel den Anzeigenamen neu. Regeln und Prozesse stehen in einem [Regelpaket](regelpakete.md), das Sie freigegeben
haben.

```mermaid
sequenceDiagram
  autonumber
  participant A as Ihre Anwendung
  participant O as Objekte und<br/>Zuweisungen
  participant R as Neuberechnung
  participant P as Prozesse
  participant V as Provisionierung
  participant K as Keycloak

  A->>O: Name und Abteilung der Person ändern
  Note over O: in einer Transaktion:<br/>Berechtigung prüfen, dann Änderung,<br/>Audit und Folgearbeit speichern
  O-->>A: gespeichert
  O--)R: Auftrag zur Neuberechnung
  R->>O: neuer Anzeigename
  O--)P: Prozess für die geänderte Person
  P->>P: Regel prüfen: Abteilung „berichte“?
  P->>O: Rolle zuweisen
  Note over O,V: in einer Transaktion:<br/>Zuweisung, Audit und Auftrag für das Ziel
  O--)V: Auftrag für Keycloak
  V->>K: Stand lesen
  V->>K: Konto anlegen, falls es fehlt,<br/>und Rechte der Rolle eintragen
  V->>K: erneut lesen
  K-->>V: Konto und Rechte sind da
  Note over V: Auftrag bestätigt, Audit
```

Offene Pfeilspitzen an gestrichelten Linien stehen für Arbeit, die später im Hintergrund läuft.
Neuberechnung und Prozess laufen unabhängig voneinander; die Reihenfolge im Bild ist nur ein Beispiel.

- **Nichts geht verloren:** Die Folgearbeit steht in derselben Transaktion wie die Änderung, die sie auslöst. Fällt die
  Anwendung danach aus, läuft sie nach dem Neustart weiter, sobald Ihre Anwendung die Hintergrundarbeit wieder
  startet.
- **Die Anwendung wartet nicht auf Keycloak:** Ist das Ziel nicht erreichbar, wird der Auftrag mit wachsendem Abstand
  wiederholt. Nach einer begrenzten Zahl von Versuchen bleibt er liegen, bis jemand entscheidet.
- **Fertig heißt gelesen:** Ein Auftrag gilt erst als bestätigt, wenn der Stand im Ziel gelesen wurde und passt.
- **Nachvollziehbar:** Die Änderungen, die Zuweisungen und die Ausgänge der Aufträge an Zielsysteme stehen im
  [Audit](betrieb-audit.md) des Mandanten.

Welche Zustände Aufträge haben und was bei Gescheitertem zu tun ist, steht unter
[Aufträge und Warteschlangen](auftraege-und-warteschlangen.md).

## Was Sie mitbringen und was Sie tauschen können

| Teil | Mitgeliefert | Von Ihnen |
|---|---|---|
| Komposition und Aufrufe | Anleitung und Referenzanwendung als Beispiel | immer: [Ports verdrahten](komposition.md#ports-verdrahten) |
| Schlüssel und Zugangsdaten | die Schnittstellen | immer: [Besonderheiten je Port](eigenen-adapter-schreiben.md#nachschlagen-besonderheiten-je-port) |
| Regeln, Prozesse, Berechtigungsmodell | der Kern, der sie ausführt | [Regelpakete](regelpakete.md) und [Modell](autorisierung-einrichten.md) |
| Objekttypen | Typen für Identität, Organisationseinheit, Rolle, Zugriffsangebot und Konto | bei Bedarf ein eigenes [Typmodul](komposition.md#eine-erste-iam-anwendung-vom-leeren-projekt-aufbauen) |
| Berechtigungsprüfung | `blf-policy` | bei Bedarf eine eigene Umsetzung des Ports |
| Datenhaltung und Ablage | PostgreSQL | bei Bedarf ein [anderes Produkt](eigenen-adapter-schreiben.md#ein-anderes-datenbankprodukt-anbinden) |
| Zielsysteme | Keycloak | bei Bedarf ein [eigener Adapter](eigenen-adapter-schreiben.md) |

## Was noch fehlt

Die Anleitungen beschreiben auch, was noch nicht gebaut ist:

- **Bausteine:** Messaging mit Kafka und NATS, Prozessausführung mit Temporal, die Anbindung von OIDC und
  OpenTelemetry, die Integrationen für Spring Boot und Micronaut, die Connectoren außer Keycloak und die Adapter für
  führende Quellen.
- **Aufrufe der Verwaltung:** Die Schnittstellen stehen fest, die Umsetzung fehlt noch. Das betrifft Rollen anlegen und
  von Hand zuweisen, Zugriffsangebote, Zugriffsanfragen und Genehmigungen, Rezertifizierung und Berichte, Identitäten
  sperren und austreten lassen, Principals zuordnen, Mandanten verwalten, Ziele und Quellen pflegen, Aufträge einsehen
  und entscheiden, Berechtigungen abfragen und das Audit lesen.

Ein Release gibt es noch nicht. Den Stand der Arbeit zeigt die [Roadmap](../plan/planning/in-progress/roadmap.md).

## Weiter

- [Eine erste Anwendung aufbauen](komposition.md#eine-erste-iam-anwendung-vom-leeren-projekt-aufbauen)
- [Alle Aufgaben](README.md)
- [Architektur im Einzelnen](../../spec/architecture.md)
