# Open IAM

## Was ist Open IAM?

Open IAM ist als quelloffenes IAM-/IGA-Library-Framework für Kotlin- und
Java-Anwendungen geplant. Es baut auf einem deploymentunabhängigen
Kotlin/JVM-Business-Logic-Framework auf, das Objektmodell, Identitätslebenszyklus,
Governance, ereignisgesteuerte Prozesse, Berechnungen und Provisionierung
abdeckt. Kundenspezifische Fachlogik ist ausschließlich deklarativ
anpassbar. Den Umfang und seine Grenzen legt das
[Lastenheft](spec/lastenheft.md) fest (§1 Zweck und Geltungsbereich).
Zur Governance gehören Rollenkatalog, Zugriffsanfragen mit Genehmigung, Funktionstrennung, befristete
Zuweisungen, Rezertifizierung und Berechtigungsberichte ([Zugriffe verwalten](docs/user/zugriffe-verwalten.md)).
Anmeldung, Mehr-Faktor-Anmeldung und Single Sign-on gehören nicht dazu; sie liefert ein externer Identity Provider.

## Was kann ich heute tun?

Das Repo enthält die Spezifikation und den Harness, noch keinen Code.

- `make gates` prüft die vendored Baseline und die Referenzen in der Dokumentation (`make docs-check-host`).
- `make help` listet alle Targets.
- `make hooks-install` aktiviert den `commit-msg`-Hook, der in jeder Commit-Message eine Kennung verlangt.
- Voraussetzung sind `bash`, `git`, GNU `make` und Docker mit Compose. `./.viper.sh` richtet die gepinnten Werkzeuge
  ein (Linux x86_64); `make dcheck-fetch` legt das Doku-Werkzeug ab (braucht einmal Netz).

## Anleitungen

Für Anwender des Frameworks, alle ohne eigene Festlegungen (maßgeblich ist die Spezifikation):

- Wegweiser nach Aufgaben: [Ich will …](docs/user/README.md)
- Einstieg: [Komposition, Initialisierung und Integrationen](docs/user/komposition.md),
  [Autorisierung einrichten](docs/user/autorisierung-einrichten.md),
  [Mandanten verwalten](docs/user/mandanten-verwalten.md)
- Fachbetrieb: [Zugriffe verwalten](docs/user/zugriffe-verwalten.md),
  [Identitäten verwalten](docs/user/identitaeten-verwalten.md),
  [Ziele und Quellen](docs/user/ziele-und-quellen.md),
  [Regelpakete](docs/user/regelpakete.md), [Pseudonymisierung](docs/user/pseudonymisierung.md)
- Betreiber: [Betreiber-Eingaben, Ablage und Restore](docs/user/betrieb-restore.md),
  [Audit und Signaturschlüssel](docs/user/betrieb-audit.md),
  [Messaging-Broker](docs/user/betrieb-messaging.md),
  [Rechte im Ziel begrenzen](docs/user/betrieb-rechte-im-ziel.md),
  [TLS-Verbindungen](docs/user/betrieb-transportabsicherung.md)
- Erweitern: [Einen eigenen Adapter schreiben](docs/user/eigenen-adapter-schreiben.md)

Beispiele der Referenzanwendung (keine Vorgaben):
[Kubernetes und Helm](docs/referenzanwendung/kubernetes-helm.md),
[Werkzeuge des Migrationsschritts](docs/referenzanwendung/schema-werkzeuge.md),
[Identity Provider und Active Directory](docs/referenzanwendung/identity-provider-und-active-directory.md)

## Warum Open IAM?

Eine IAM-/IGA-Lösung soll sich in eine bestehende Anwendung einbetten lassen,
statt einen eigenen Server vorauszusetzen. Dieselbe fachliche Engine läuft als
modularer Monolith (Embedded) oder als Microservices (Distributed); Keycloak,
Kafka, Kubernetes und Spring sind keine Pflichtbestandteile.

## Kerngedanke

Open IAM besteht aus Libraries, die eine Anwendung einbettet, nicht aus einem
Server. Bootstrap, Lebenszyklus, Transaktionsgrenzen und Dependency Injection
gibt das Framework nicht vor; es bezieht sie über dokumentierte Ports. Für den
Einstieg ist kein Netzwerkzugriff nötig. Es gibt zwei Library-Familien:

- **BLF (`blf-*`):** Das Business-Logic-Framework ist ein generischer,
  IAM-unabhängiger Kotlin/JVM-Kern für Objekt- und Regelmodell,
  Berechnung, Prozesse, Katalog und Sicherheitskontext. Kunden passen das
  Verhalten deklarativ über Metadaten und Regeln an, nicht über
  ausführbaren Code.
- **Open IAM (`open-iam-*`):** Die IAM-/IGA-Libraries für Identität, Zugriff,
  Governance und Provisionierung setzen auf den generischen BLF-Ports auf.
  Die Abhängigkeit läuft nur von Open IAM zu BLF, nie zurück.

Beide Familien teilen drei Prinzipien:

- **Eine Engine, zwei Betriebsarten:** Embedded (modularer Monolith) und
  Distributed (Microservices) komponieren dieselbe fachliche Engine. Die
  Betriebsart ändert die Komposition, nicht die Geschäftsregeln.
- **Ports und Adapter:** Persistenz, Messaging, Authentisierung (OIDC) und
  Provisionierungsziele wie Keycloak sind austauschbare Adapter hinter
  versionierten Ports. Ihre Einbindung ist für eine Anwendung optional.
- **Einzeln nutzbar:** Wer nur einen Teil braucht, bindet nur diese Module
  ein; ein BOM hält die Versionen je Familie konsistent.

Den Zuschnitt der Module und ihre Namen legt die Spezifikation fest
([`spec/specification.md`](spec/specification.md)). Die Struktur zeigt
[`spec/architecture.md`](spec/architecture.md).

## Was macht es vertrauenswürdig?

- **Prozess:** [`AGENTS.md`](AGENTS.md) (Hard Rules), [`harness/README.md`](harness/README.md) (Source Precedence,
  Gates).
- **Verträge:** [`spec/lastenheft.md`](spec/lastenheft.md) (`LH-*`-IDs mit Akzeptanzkriterien),
  [`spec/specification.md`](spec/specification.md) (`SPEC-*`), [`spec/architecture.md`](spec/architecture.md)
  (`ARC-*`).
- **Gates:** Umgebungsprüfung, `make baseline-verify` und `make docs-check-host`,
  alle in `make gates`; weitere Gates stehen in
  [`harness/README.md`](harness/README.md) §Sensors.
- **Auditierbarkeit:** Entscheidungen in [`docs/plan/adr/`](docs/plan/adr/), Planung in
  [`docs/plan/planning/`](docs/plan/planning/).
