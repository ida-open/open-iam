# Open IAM

[English](README.md) | **Deutsch**

Open IAM ist ein quelloffenes, fachlich und technisch erweiterbares IAM-/IGA-Framework in Entwicklung. Es dient dazu,
unternehmensspezifische Geschäftslogik auf Basis eines generischen Business Logic Frameworks zu modellieren,
auszuführen und zu integrieren. Es ist ein Library-Framework für Kotlin- und Java-Anwendungen: Man bettet es in die
eigene Anwendung ein; ein eigener IAM-Server ist dafür nicht nötig. Damit ist es nicht nur eine Bibliothek für
Softwarehersteller, sondern auch eine Grundlage individuell gestaltbarer Enterprise-IAM-Systeme.

> **Stand: in Entwicklung. Das erste Release steht aus.** Die Port-Verträge und ihr Signaturstand liegen vor.
> Das Repository enthält einen PostgreSQL-Persistenzadapter und eine ausführbare Referenzanwendung mit einem
> Provisionierungsszenario für Keycloak.

## Was es auszeichnet

- **Fachliche Erweiterbarkeit:** unternehmensspezifische Geschäftslogik lässt sich abbilden.
- **Deklaratives Geschäftslogikmodell:** Regeln bleiben kontrolliert und nachvollziehbar.
- **Einbettbarkeit:** Es lässt sich in bestehende Anwendungen integrieren.
- **Infrastrukturunabhängigkeit:** Betriebs- und Deployment-Architektur bleiben frei wählbar.
- **MIT-Lizenz:** Nutzung und Weiterentwicklung sind rechtlich frei.

Erweitern lässt es sich auf drei Ebenen:

- **Fachliche Struktur:** eigene Geschäftsobjekte, Attribute und Beziehungen, typisiert im Code deklariert.
- **Fachliches Verhalten:** eigene Regeln, Berechnungen und Prozesse, deklariert statt programmiert.
- **Technische Infrastruktur:** eigene Adapter, Connectoren und Integrationen.

## Was es können soll

- **Identitäten:** Lebenszyklus mit Eintritt, Sperre und Austritt, Übernahme aus führenden Quellen, nicht
  menschliche Identitäten, Organisationsstruktur mit Vorgesetzten
- **Autorisierung:** ein eigenes Berechtigungsmodell mit Berechtigungsabfragen
- **Governance:** Rollen- und Berechtigungskatalog, Zugriffsanfragen mit Genehmigung, Funktionstrennung, befristete
  Zuweisungen, Rezertifizierung, Berechtigungsberichte
- **Provisionierung:** Keycloak, SCIM 2.0, LDAP, Active Directory, PostgreSQL, AWS IAM, AWS IAM Identity Center,
  Google Workspace / Cloud Identity, Azure RBAC, Kubernetes RBAC, HashiCorp Vault
- **Betrieb:** Mandantenfähigkeit, fachliches Audit, Pseudonymisierung konfigurierter Attribute

Nicht dazu gehören Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on (die liefert ein externer Identity Provider,
angebunden über OIDC) und eine Benutzeroberfläche. Umfang und Grenzen legt das
[Lastenheft](spec/lastenheft.md) fest.

## Aufbau

Es gibt zwei Library-Familien:

- **BLF (`blf-*`):** ein generischer, fachdomänen- und frameworkunabhängiger Kotlin/JVM-Kern für Objekt- und
  Regelmodell, Berechnung, Prozesse, Katalog und Sicherheitskontext. Vorgesehen sind außerdem eine Zugriffsentscheidung
  und eine Provisionierung, die ohne die IAM-Libraries nutzbar sind.
- **Open IAM (`open-iam-*`):** die IAM-/IGA-Libraries auf den Ports des BLF. Die Abhängigkeit läuft nur von Open IAM
  zum BLF, nie zurück.

Grundsätze:

- **Typen im Code, Geschäftslogik deklarativ.** Objekttypen, Felder und Beziehungen werden typisiert im Code
  deklariert; ein neues Feld ist eine Codeänderung mit neuem Release. Deklarativ ist die Geschäftslogik der Kunden:
  Regeln, berechnete Werte, Prozesse und Berechtigungsmodell. Vom Kunden eingereichte Skripte, SQL-Fragmente oder
  Plugins werden nie ausgeführt.
- **Die Anwendung bildet die Komposition.** Das Framework liefert Bausteine, keine fertige Komposition. Es läuft in
  einem einzelnen JVM-Prozess ohne Messaging-Broker, Workflow-Server, Kubernetes, Spring oder Micronaut, ebenso
  verteilt mit ihnen. Der Kern ist ohne Netzwerk nutzbar.
- **Ports und Adapter.** Mitgeliefert werden sollen Adapter für PostgreSQL, OIDC, OpenTelemetry, Kafka, NATS und
  Temporal sowie Integrationen für Spring Boot und Micronaut. Keiner davon ist Pflicht; eigene Adapter sind gewöhnlicher
  Code. Manche Ports braucht jede Anwendung mit einer Umsetzung, etwa Persistenz, Policy und Audit-Schlüssel.
- **Nur nutzen, was man braucht.** Je Familie hält ein BOM die Versionen konsistent.

Den Modulzuschnitt legt die [Spezifikation](spec/specification.md) fest, die Struktur zeigt die
[Architektur](spec/architecture.md). Der Build verwendet JDK 21 und 25. Standardziel für die Übersetzung ist JDK 21.
Abweichende Modulziele stehen in der [JDK-Konfiguration](gradle/jvm-targets.properties).

## Stand des Projekts

- Das Lastenheft ist ein Entwurf und nicht abgenommen.
- Den Stand der einzelnen Architekturentscheidungen führt der [ADR-Index](docs/plan/adr/README.md).
- Der [Port-Meilenstein](docs/plan/planning/done/wave-002-ports-results.md) belegt Port-Signaturen und Vertragstests.
- Getestet wird in drei Stufen: Unit-Tests ohne Testumgebung, Integrationstests gegen PostgreSQL und Keycloak und
  End-to-End-Läufe der Referenzanwendung.
- `make gates` prüft Dokumente, Werkzeuge, Module, Port-Verträge, Port-Signaturen, Architektur- und Entwurfsregeln, die
  Testabdeckung je Modul, wegfallende oder umziehende Testfälle und die Stempel der Prüfeinheiten. Das Gate zur
  API-Kompatibilität ist für das erste Release vorgesehen.
- Die Reihenfolge steht in der [Roadmap](docs/plan/planning/in-progress/roadmap.md).

## Anleitungen

Sie beschreiben das **geplante** Verhalten und treffen keine eigenen Festlegungen; maßgeblich ist die Spezifikation.

- Wegweiser nach Aufgaben: [Ich will …](docs/user/README.md)
- Einstieg: [Komposition, Initialisierung und Integrationen](docs/user/komposition.md),
  [Autorisierung einrichten](docs/user/autorisierung-einrichten.md),
  [Mandanten verwalten](docs/user/mandanten-verwalten.md)
- Fachbetrieb: [Zugriffe verwalten](docs/user/zugriffe-verwalten.md),
  [Identitäten verwalten](docs/user/identitaeten-verwalten.md),
  [Ziele und Quellen](docs/user/ziele-und-quellen.md),
  [Regelpakete](docs/user/regelpakete.md), [Pseudonymisierung](docs/user/pseudonymisierung.md)
- Betrieb: [Betreiber-Eingaben, Ablage und Restore](docs/user/betrieb-restore.md),
  [Audit und Signaturschlüssel](docs/user/betrieb-audit.md),
  [Messaging-Broker](docs/user/betrieb-messaging.md),
  [Rechte im Ziel begrenzen](docs/user/betrieb-rechte-im-ziel.md),
  [TLS-Verbindungen](docs/user/betrieb-transportabsicherung.md)
- Erweitern: [Einen eigenen Adapter schreiben](docs/user/eigenen-adapter-schreiben.md)

Beispiele der Referenzanwendung (keine Vorgaben):
[Kubernetes und Helm](docs/referenzanwendung/kubernetes-helm.md),
[Werkzeuge des Migrationsschritts](docs/referenzanwendung/schema-werkzeuge.md),
[Identity Provider und Active Directory](docs/referenzanwendung/identity-provider-und-active-directory.md)

## Mitarbeiten

Gebraucht werden `bash`, `git`, GNU `make`, `curl` und Docker mit Compose.

**Nur die Prüfungen der Dokumente:**

```bash
make dcheck-fetch   # legt das Doku-Werkzeug ab, braucht einmal Netz
make docs-check
```

**Vollständige Einrichtung,** nötig für `make gates`:

> **Achtung:** `.viper.sh` ist für einen Rechner gedacht, der diesem Projekt dient. Es läuft nur unter Linux x86_64,
> lädt mehrere hundert Megabyte und verknüpft `java`, `javac`, `jar`, `javadoc`, `mvn`, `shellcheck` und `bats` in
> `~/.local/bin`. Diese Versionen gelten dann **für alle Projekte** des Rechners.

```bash
./.viper.sh         # gepinnte Werkzeuge, Abhängigkeiten des Builds, Doku-Werkzeug und Git-Hooks
make gates          # läuft ohne Netz
```

`make e2e-embedded` prüft die Referenzanwendung gegen PostgreSQL. `make keycloak-e2e-embedded` prüft Identitätsanlage,
Regelauswertung, Rollenzuweisung, Provisionierung und Entzug gegen PostgreSQL und Keycloak. Beim ersten Lauf können
die gepinnten Container-Images geladen werden.

Wie gebaut und getestet wird: [`docs/developer/bauen-und-testen.md`](docs/developer/bauen-und-testen.md).

Jede Commit-Nachricht nennt eine Kennung; das prüft der `commit-msg`-Hook (`make hooks-install`). Regeln und
Arbeitsweise stehen in [`AGENTS.md`](AGENTS.md) und [`harness/README.md`](harness/README.md), alle Targets zeigt
`make help`.

## Lizenz

[MIT](LICENSE)
