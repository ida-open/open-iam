# Überblick: Wie die Teile zusammenspielen

**Art dieses Dokuments:** Wegweiser. Er enthält keine Anforderungen und keine Festlegungen; verbindlich ist die
[Spezifikation](../../spec/specification.md) des Frameworks. Weicht dieser Wegweiser von ihr ab, gilt die
Spezifikation.

**Für wen:** für alle, die Open IAM kennenlernen und zuerst das Ganze sehen wollen.

Die Seite zeigt das ganze Bild. Was davon noch nicht gebaut ist, ist im Schaubild der Teile gestrichelt umrandet und
steht in der Tabelle der [Bibliotheken](#die-bibliotheken) in der Spalte „Stand“.

## Die Teile

Open IAM ist kein Server, sondern eine Sammlung von Bibliotheken. Ihre Anwendung bindet sie ein und verbindet sie
miteinander; diese Verbindung heißt Komposition. Alles läuft im Prozess Ihrer Anwendung.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    subgraph APP["Ihre Anwendung (ein JVM-Prozess)"]
      KOMP["Ihre Komposition:<br/>Aufrufe, eigene Typen,<br/>Schlüssel und Zugangsdaten"]
      subgraph IAM["Fachdomäne IAM (open-iam-*)"]
        ID["Identitäten<br/>open-iam-identity"]
        ACC["Rollen und Zuweisungen<br/>open-iam-access"]
        PROV["Provisionierung<br/>open-iam-provisioning"]
        GOV["Anfragen, Genehmigungen, Berichte<br/>open-iam-governance"]
      end
      subgraph BLF["Allgemeiner Teil (blf-*)"]
        OBJ["Objekte, Regeln, Neuberechnung<br/>blf-engine, blf-rules"]
        CAT["Typen und Regelpakete<br/>blf-catalog"]
        PROC["Prozesse<br/>blf-process"]
        POL["Berechtigungsprüfung<br/>blf-policy"]
        AUD["Audit und Sicherheit<br/>blf-security"]
        BPROV["Provisionierung für jede Fachdomäne<br/>blf-provisioning"]
        DEC["Externe Zugriffsentscheidungen<br/>blf-decision"]
      end
      PERS["Adapter der Datenhaltung<br/>blf-persistence-postgresql"]
      ARCH["Adapter der Ablage<br/>blf-archive-postgresql"]
      KC["Connector für Keycloak<br/>open-iam-connector-keycloak"]
      KX["Weitere Connectoren<br/>LDAP, SCIM, Cloud und andere"]
      AX["Weitere Adapter<br/>Messaging, Temporal, OIDC, Telemetrie"]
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
    PROV --> KX
    BLF --> AX
    PERS --> DB
    ARCH --> DB2
    KC --> KEY
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
  style APP fill:#ffffff,stroke:#3730a3,color:#0b1220
  style IAM fill:#fff7d6,stroke:#3730a3,color:#0b1220
  style BLF fill:#fff7d6,stroke:#3730a3,color:#0b1220
  classDef offen fill:#f8fafc,stroke:#64748b,stroke-dasharray:6 4,color:#0b1220
  class GOV,BPROV,DEC,KX,AX offen
```

- **Allgemeiner Teil:** Sein Kern kennt Objekte, Regeln, Prozesse, Berechtigungen und das Audit, aber nichts von IAM.
  Dazu kommen Bibliotheken, die Sie nur bei Bedarf einbinden, zum Beispiel die
  [Provisionierung für jede Fachdomäne](#provisionierung-für-jede-fachdomäne).
- **Fachdomäne IAM:** Sie bringt Identitäten, Rollen und die Provisionierung von Konten mit und baut auf dem
  allgemeinen Teil auf, nie umgekehrt.
- **Adapter:** Sie verbinden das Framework mit der Außenwelt. Kern und Fachdomäne kennen nur die Schnittstelle, den
  Port, nicht das Produkt dahinter.
- **Getrennte Ablage:** Eine zweite Datenbank hält fest, was auch nach dem Wiederherstellen einer alten Sicherung gelten
  muss, zum Beispiel Löschungen und dauerhafte Sperrvermerke. Kern und Fachdomäne schreiben beide dorthin.

### Die Bibliotheken

Das sind die Namen, unter denen die Teile ausgeliefert werden. Alle haben die Group-ID `io.github.pt9912.openiam`. Wie
Sie sie einbinden, steht unter [Bausteine auswählen](komposition.md#bausteine-auswählen-und-einbinden).

| Bibliothek | Aufgabe | Stand |
|---|---|---|
| `blf-api` | Schnittstellen (Ports) des Kerns | gebaut |
| `blf-model` | Datenmodell der Regelpakete, Ausdrücke, Audit-Formate | gebaut |
| `blf-rules` | Prüfung der Regeln | gebaut |
| `blf-engine` | Objekte und Relationen, Auswertung der Regeln, Neuberechnung | gebaut |
| `blf-catalog` | Typen, Regelpakete und ihre Freigabe | gebaut |
| `blf-process` | Prozesse | gebaut |
| `blf-security` | Audit, Prüfschritt vor jeder Handlung, Pseudonymisierung | gebaut |
| `blf-policy` | mitgelieferte Berechtigungsprüfung mit Berechtigungsmodell | gebaut |
| `blf-persistence-postgresql` | Datenhaltung in PostgreSQL | gebaut |
| `blf-archive-postgresql` | getrennte Ablage in PostgreSQL | gebaut |
| `blf-testing` | Testkit für eigene Adapter | gebaut |
| `open-iam-api` | Schnittstellen (Ports) der Fachdomäne IAM | gebaut |
| `open-iam-identity` | Identitäten und Organisation | teilweise gebaut |
| `open-iam-access` | Rollen und Zuweisungen | teilweise gebaut |
| `open-iam-provisioning` | Aufträge an Zielsysteme | teilweise gebaut |
| `open-iam-identity-types`, `open-iam-access-types`, `open-iam-provisioning-types` | mitgelieferte Objekttypen | gebaut |
| `open-iam-connector-keycloak` | Zielsystem Keycloak | gebaut |
| `open-iam-governance` | Anfragen, Genehmigungen, Rezertifizierung, Berichte | erst begonnen |
| `blf-provisioning`, `blf-provisioning-api` | [Provisionierung für jede Fachdomäne](#provisionierung-für-jede-fachdomäne) | noch nicht gebaut |
| `blf-decision` | externe Zugriffsentscheidungen | noch nicht gebaut |
| `blf-messaging-kafka`, `blf-messaging-nats` | Messaging mit Kafka und NATS | noch nicht gebaut |
| `blf-process-temporal` | Prozessausführung mit Temporal | noch nicht gebaut |
| `blf-security-oidc` | Access Tokens eines Identity Providers | noch nicht gebaut |
| `blf-observability-otel` | Telemetrie mit OpenTelemetry | noch nicht gebaut |
| `blf-spring-boot-starter`, `blf-micronaut` | Integrationen für Spring Boot und Micronaut | noch nicht gebaut |
| `open-iam-connector-scim`, `-ldap`, `-active-directory`, `-jdbc`, `-aws-iam`, `-aws-identity-center`, `-azure`, `-google`, `-kubernetes`, `-vault`, `-successfactors` | weitere Zielsysteme | noch nicht gebaut |
| `open-iam-source-csv`, `open-iam-source-successfactors` | führende Quellen | noch nicht gebaut |
| `blf-bom`, `open-iam-bom` | aufeinander abgestimmte Versionen je Familie | noch nicht veröffentlicht |

„Teilweise gebaut“ heißt: Der Weg aus dem Beispiel unten läuft, viele [Aufrufe der Verwaltung](#was-noch-fehlt) fehlen
noch. Veröffentlicht ist noch keine Bibliothek.

### Provisionierung für jede Fachdomäne

`blf-provisioning` bringt Zielsysteme auf den gewünschten Stand, ohne etwas von IAM zu wissen. Darauf bauen
`open-iam-provisioning` für Konten und Rechte und andere Fachdomänen auf, zum Beispiel für Netze oder für
privilegierte Zugriffe. Bis die Bibliothek gebaut ist, steckt dieser Teil in `open-iam-provisioning`.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    IAMP["open-iam-provisioning:<br/>Konten und Rechte"]
    DOM["Andere Fachdomäne:<br/>eigene Ressourcen"]
    LIB["blf-provisioning:<br/>Aufträge, Prüfungen, Sperren, Worker"]
    API["blf-provisioning-api:<br/>Schnittstellen"]
    CON["Connector der<br/>anderen Fachdomäne"]
    ZIEL["Zielsystem"]

    IAMP -->|"nutzt"| LIB
    DOM -->|"nutzt"| LIB
    LIB -->|"baut auf"| API
    CON -->|"setzt um"| API
    CON -->|"liest und schreibt"| ZIEL
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

- **`blf-provisioning`** führt die Aufträge aus: lesen, prüfen, schreiben, erneut lesen. Eine Fachdomäne baut dafür
  keinen eigenen Worker.
- **`blf-provisioning-api`** enthält nur die Schnittstellen. Vom Framework braucht ein Connector einer anderen
  Fachdomäne nur dieses Modul und `blf-api`, das es mitbringt.
- **Die Fachdomäne** legt fest, was ins Ziel gehört. Sie bringt ihre Connectoren selbst mit.

## Was bei einer Änderung geschieht

Das Beispiel stammt aus der Referenzanwendung: Eine Person wechselt in die Abteilung „berichte“. Ein Prozess weist ihr
deshalb eine Rolle zu, und die Rechte dieser Rolle kommen in Keycloak an. Ändert sich zugleich der Name, berechnet eine
Regel den Anzeigenamen neu. Regeln und Prozesse stehen in einem [Regelpaket](regelpakete.md), das Sie freigegeben
haben.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","lineColor":"#1e293b","textColor":"#0b1220","signalColor":"#1e293b","signalTextColor":"#0b1220","actorBkg":"#ffffff","actorTextColor":"#0b1220","actorBorder":"#3730a3","actorLineColor":"#334155","noteBkgColor":"#fff7d6","noteTextColor":"#0b1220","noteBorderColor":"#d4a72c","labelBoxBkgColor":"#ffffff","labelBoxBorderColor":"#3730a3","labelTextColor":"#0b1220","loopTextColor":"#0b1220","activationBkgColor":"#e0e7ff","activationBorderColor":"#3730a3"}}}%%
sequenceDiagram
  autonumber
  participant A as Ihre Anwendung
  participant O as Objekte und<br/>Zuweisungen
  participant R as Neuberechnung
  participant P as Prozesse
  participant V as Provisionierung
  participant K as Keycloak

  rect rgb(241,245,255)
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
  end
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

Welche Bibliotheken noch nicht gebaut sind, steht in der [Tabelle](#die-bibliotheken). Die Anleitungen beschreiben sie
schon. Auch in den gebauten Bibliotheken fehlt noch etwas:

- **Aufrufe der Verwaltung:** Die Schnittstellen stehen fest, die Umsetzung fehlt noch. Das betrifft Rollen anlegen und
  von Hand zuweisen, Zugriffsangebote, Zugriffsanfragen und Genehmigungen, Rezertifizierung und Berichte, Identitäten
  sperren und austreten lassen, Principals zuordnen, Mandanten verwalten, Ziele und Quellen pflegen, Aufträge einsehen
  und entscheiden, Berechtigungen abfragen und das Audit lesen.

Ein Release gibt es noch nicht. Den Stand der Arbeit zeigt die [Roadmap](../plan/planning/in-progress/roadmap.md).

## Weiter

- [Eine erste Anwendung aufbauen](komposition.md#eine-erste-iam-anwendung-vom-leeren-projekt-aufbauen)
- [Alle Aufgaben](README.md)
- [Architektur im Einzelnen](../../spec/architecture.md)
