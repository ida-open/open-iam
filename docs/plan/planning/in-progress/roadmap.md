# Roadmap

**Format-Regel:** Die Roadmap ist eine Reihenfolge von **Wellen**,
keine Reihenfolge von Terminen (siehe
Baseline-Regelwerk `modul-06-roadmap.md`).
Termine werden — falls überhaupt — als Konsequenz der Wellen-Schätzung
gezeigt, nicht als Treiber.

---

## Offene Wellen

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte — *Offene Wellen* ist **derivativ**: Der
Zustand sind die flachen Welle-Dateien; woran gearbeitet wird, sagt das
`Welle:`-Feld der Slices in `in-progress/`. Ziel, Trigger und
Closure-Kriterien stehen in der Welle-Datei, nicht hier.


## Nächste Wellen

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte, Bullet *Nächste Wellen* — die geordnete
Vorschau: je Zeile Welle, Trigger als beobachtbare Bedingung, wichtigste Slices
und geschätzter Aufwand (S/M/L, kein Termin).

Jedes Release liefert alles Spezifizierte ([Lastenheft
§1](../../../../spec/lastenheft.md#1-zweck-und-geltungsbereich), Punkt e); die Wellen sind Zwischenstände, keine
Teil-Releases. Jeder Slice bringt die Tests seiner Zusagen mit. Welle-Dateien und Slices entstehen erst bei der
Eröffnung einer Welle.

| Welle | Trigger | Wichtigste Slices | Geschätzter Aufwand |
|---|---|---|---|
| `wave-002-ports` | `wave-001-geruest-und-gates` und `wave-010-durchstich` liegen in `done/`; die Spezifikation auf `main` führt zu jedem Driving und Driven Port Operationen und Datentypen, auch einen Persistenz-Port für jeden dauerhaft gespeicherten Datensatz (darunter die der IAM-Module und die Provisionierungsaufträge), und den Inhalt der Domain Events; [ADR-0002](../../adr/0002-code-first-objektmodell.md), [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), [ADR-0005](../../adr/0005-opentelemetry-collector.md), [ADR-0006](../../adr/0006-transaktionale-outbox.md), [ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md), [ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md), [ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md), [ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md), [ADR-0017](../../adr/0017-open-iam-library-first.md), [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), [ADR-0021](../../adr/0021-workflow-engine.md), [ADR-0022](../../adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md), [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md), [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md), [ADR-0030](../../adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md), [ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md), [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md), [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md), [ADR-0047](../../adr/0047-zielaenderungen-mit-zweiter-person.md), [ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md), [ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md), [ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md), [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md), [ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), [ADR-0053](../../adr/0053-genehmigungsstufen-und-vertretung.md), [ADR-0054](../../adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md), [ADR-0056](../../adr/0056-ausdrueckliche-initialisierung-und-integrationen.md), [ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md), [ADR-0059](../../adr/0059-sammelanfrage-als-gebuendelte-einzelanfragen.md), [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), [ADR-0062](../../adr/0062-zugangsdaten-ueber-secretprovider.md) stehen auf `Accepted` | Port- und Typdeklarationen (`blf-api`, `blf-model`, `open-iam-api`, die Ports der IAM-Module samt `ProvisioningTarget`); Typregistratur und Snapshot (`blf-catalog`); Typmodule; Port-Contract-Fixtures in `blf-testing` mit `make contract-test`; abgelegter Signaturstand der Ports; die Architektur-Fixtures und -Prüfungen, die Ports und Typen brauchen, darunter die Bindung der Worker an `BackgroundWorkPort` (`SPEC-279` Nr. 2 d)); darunter `slice-052`, `slice-055`, `slice-071` und `slice-072` | L |
| `wave-003-persistenz` | `wave-002-ports` liegt in `done/`; [ADR-0020](../../adr/0020-persistenz-und-messagingprodukt.md), [ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md), [ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) stehen auf `Accepted` | `blf-persistence-postgresql` (Transaktion, Speicher, Schemadatei, Mandantentrennung), `blf-archive-postgresql`, Audit-Kette und Autorisierungsschritt (`blf-security`), Objekt- und Relationsports (`blf-engine`); Skalierungsmessung am echten Adapter wiederholt; die Belegung der Zugangsdaten je Mandant (`SecretRef`, `workloadIdentity`, `location` in höchstens einem Mandanten, `SPEC-357` Nr. 2 a)); `byTarget` mit `after?`, sobald ein Aufrufer blättert; darunter `slice-053` und `slice-059` | L |
| `wave-004-kern` | `wave-003-persistenz` liegt in `done/`; die Spezifikation auf `main` führt die Form von Ausdrücken, Regeln, Prozessschritten und Paketdatei; [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) steht auf `Accepted` | Regelsprache (`blf-rules`), Neuberechnung und Lifecycle (`blf-engine`), Prozesse (`blf-process`), Regelkatalog (`blf-catalog`), Policy (`blf-policy`), lokale Auftragsverarbeitung; darunter `slice-062` und `slice-073`; Fall `revokedAt` gleich dem Zeitpunkt der Aktivierung (`SPEC-041` e)); Freigabenachweis der Regelpakete: Base64-Form, Vergleich, `signedAt` (`slice-110`); Übernahme der Allowlist der Freigeberschlüssel über `AllowlistPort` mit Prüfung der kanonischen Kodierung des `publicKey` (`ALLOWLIST_INVALID`); Pflichtfälle zu `SPEC-454` Nr. 7, benannt statt gebaut: Vormerken ohne wartende Instanz setzt nichts, eine Instanz in anderem Zustand als wartend wird nicht vorgezogen (`slice-093`) | L |
| `wave-005-iam` | `wave-004-kern` liegt in `done/` | `open-iam-identity`, `open-iam-access`, `open-iam-governance`, `open-iam-provisioning` (mit dem Eigentumsnachweis bei einem vorhandenen `account`: `MANAGED_TYPE_WRITE_REJECTED` und ein Fund über `EXTERNAL_ID` nur mit `account_of` und Kennzeichen, solange ein Weg `account` schreiben kann; der Prüfung der Liste der Zielkonfigurationen: doppelte `targetId` und Ziel ohne Eintrag, `CONNECTOR_CONFIGURATION_INVALID`, und der Bindung der Zugangsdaten an ihre Gegenstelle, [`LH-FA-05`](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i)), Pseudonymisierung; Reihenfolge Positivliste vor Lesen: slice-118 | L |
| `wave-006-adapter` | `wave-002-ports` liegt in `done/` (nicht erst 003 bis 005); [ADR-0024](../../adr/0024-testumgebungen-der-cloud-ziele.md), [ADR-0025](../../adr/0025-testinstanz-der-scim-integrations-e2e.md), [ADR-0036](../../adr/0036-kafka-als-produkt-des-broker-adapters.md), [ADR-0041](../../adr/0041-samba-ad-dc-als-testinstanz-fuer-active-directory.md), [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) stehen auf `Accepted` | je Artefakt ein Slice: `blf-messaging-kafka`, `blf-messaging-nats`, `blf-process-temporal`, `blf-observability-otel`, `blf-security-oidc`, `open-iam-source-csv`, `open-iam-source-successfactors`, die zwölf `open-iam-connector-*` mit ihren Testumgebungen; mit den Connectoren die Architektur-Fixture `ARCH-NEG-07` und je Connector das Lesen des `Retry-After` einer Drosselung (Zahl und HTTP-Datum, `SPEC-166`) und je Connector, der Entzüge ausführt, die Angabe `rejectedRevocations` (`SPEC-450` Nr. 2 h)) und mit gemeinsamen Zielobjekten `lockShared` mit dem Pflichtfall `TGT-CT-13`, und für das Keycloak-Ziel der Fall Weiterleitung mit zwei Verstößen (`SPEC-141` Nr. 5) und die Nachweise `KC-E2E-007` (d), (f), (h) je Release-Version mit Gegenprobe der Überschussrechte | L |
| `wave-007-kompositionen` | `wave-005-iam` und `wave-006-adapter` liegen in `done/`; [ADR-0015](../../adr/0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md), [ADR-0019](../../adr/0019-web-framework-referenzanwendung-betriebsadapter.md), [ADR-0034](../../adr/0034-migrationsschritt-generator-d-migrate.md), [ADR-0035](../../adr/0035-migrationsschritt-runner-flyway.md), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md), [ADR-0039](../../adr/0039-keycloak-als-identity-provider-der-referenzanwendung.md) stehen auf `Accepted` | `blf-spring-boot-starter`, `blf-micronaut`, Referenzanwendung mit Basiskomposition und weiterer Komposition, E2E, Konformität, Parität, Sicherheitsfälle, Ausfall- und Wiederanlauffälle (`SPEC-488`); Closure-Kriterium: `blf-micronaut` trägt eine Klasse und einen Test, der das Übersetzungsziel 25 aus `gradle/jvm-targets.properties` hält ([ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md), [LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)); die Konfiguration der Persistenz (`PersistenceSettings` aus Umgebung oder Datei, `SPEC-514`, `SPEC-515`, `SPEC-530`) | L |
| `wave-008-release` | `wave-007-kompositionen` liegt in `done/`; [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md), [ADR-0013](../../adr/0013-sbom-und-software-supply-chain-security.md), [ADR-0042](../../adr/0042-lizenzpruefung-der-images-und-keine-image-veroeffentlichung.md) stehen auf `Accepted` | Leistungs-, Skalierungs- und Wiederherstellungsmessung; BOMs, Publikation, ABI-Vergleich (mit der Pflicht der Genehmigungsfelder, `approvedBy` gegen `approvals` und dem Digest über mehrere Artefakte, `SPEC-079`; ob der Release-Nachweis `solid-check` ausweist, `SPEC-081`), SBOM und Lieferkette; Anwenderdokumentation und Quickstart | L |

## Meilensteine

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Welle ≠ Meilenstein ≠ Release.

| Meilenstein | Welle(n) | Trigger | Status |
|---|---|---|---|
| M1 Bauboden und Messentscheidung | wave-001 | `wave-001-geruest-und-gates` liegt in `done/` | erreicht: [Closure-Notiz](../done/wave-001-geruest-und-gates-results.md) |
| M2 Port-Stand für parallele Adapter-Sessions | wave-002 | `make contract-test` (das Target entsteht in wave-002) ist grün gegen Testdoubles, und der Signaturstand der Ports liegt auf `main` | offen |
| M3 Durchstich | wave-010 | Ein `make`-Target fährt in der Referenzanwendung gegen PostgreSQL und Keycloak: Identität anlegen, eigene Regel weist eine Rolle zu, Rolle anlegen und entziehen | erreicht: `make durchstich-ganzer-weg`, [Closure-Notiz](../done/wave-010-durchstich-results.md) |
| M4 Funktionsumfang | wave-004 bis wave-007 | E2E und Parität beider Kompositionen sind grün | offen |
| M5 Erstes Release | wave-008 | Alle Artefakte sind veröffentlicht und per Consumer-Lauf aufgelöst (`SPEC-064`); die Abnahme verlangt dazu die Quickstart-Läufe externer Entwickler (`SPEC-204`, bei Major- und Minor-Releases) und die bestandenen Ausfall- und Wiederanlauffälle (`SPEC-488`) | offen |

## Abhängigkeitsgraph

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte, Bullet *Nächste Wellen* — die Abhängigkeit
steht als beobachtbare Bedingung in der `Trigger`-Spalte **und** als gerichtete
Kante hier; eine Welle, die ohne fertige Vorgängerin nicht starten kann, ist
eine Phantom-Welle.

```mermaid
flowchart LR
    W1[wave-001 Gerüst und Gates] --> W2[wave-002 Ports]
    W2 --> W3[wave-003 Persistenz, Audit, Mandant]
    W3 --> W4[wave-004 Kern]
    W4 --> W5[wave-005 IAM-Module]
    W2 --> W6[wave-006 Adapter]
    W5 --> W7[wave-007 Kompositionen]
    W6 --> W7
    W7 --> W8[wave-008 Release]
    W9[wave-009 Spec-Review]
    W1 --> W10[wave-010 Durchstich]
    W10 --> W2
```

Parallele Sessions:

- Ab M2 läuft `wave-006-adapter` neben `wave-003-persistenz` bis `wave-005-iam`.
- Jede Session beansprucht einen Slice durch den `git mv` auf `main` und nennt in `Verantwortlich:` ihren Zweig.
- Eine Änderung an einem Port nach M2 ist ein eigener Slice, der den Signaturstand und die betroffenen Adapter nennt.

## Abgeschlossene Wellen

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

| Welle | Abschluss | Closure-Notiz |
|---|---|---|
| wave-001-geruest-und-gates | 2026-12-02 | [Closure-Notiz](../done/wave-001-geruest-und-gates-results.md) |
| wave-009-spec-review | 2026-11-30 | [Closure-Notiz](../done/wave-009-spec-review-results.md) |
| wave-010-durchstich | 2026-12-02 | [Closure-Notiz](../done/wave-010-durchstich-results.md) |

## Historische Trigger-Verschiebungen

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte, Bullet *Historische Trigger-Verschiebungen*
— das Drift-Log: jede Umplanung mit Datum, Änderung, Grund. Leer heißt starre
Roadmap, jede Zeile voll heißt treibende.

| Datum | Was wurde geändert? | Warum? |
|---|---|---|
| 2026-11-28 | `slice-001` von „ohne Welle“ nach `welle-001-geruest-und-gates` umgehängt; Gegenstand um seriellen Anteil der Audit-Kette, Skalierung mit zwei Workern und Messbestand über die Driving Ports erweitert | Die Antworten können Ports und Audit-Kette ändern und müssen deshalb vor deren Bau vorliegen |
| 2026-11-28 | Annahme der ADRs, die Ports entscheiden, aus `welle-003` bis `welle-006` an den Start von `welle-002-ports` vorgezogen | `welle-002-ports` legt alle Ports und den Signaturstand fest; eine spätere Annahme könnte sie ändern |
| 2026-11-29 | Annahme von [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), [ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md) und [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) aus `welle-004` und von [ADR-0029](../../adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) und [ADR-0030](../../adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) aus `welle-003` an den Start von `welle-002-ports`, von [ADR-0008](../../adr/0008-generischer-framework-kern.md) an `welle-001` vorgezogen | Typen, Ports und Gerüst entstehen auf ihnen, und `welle-006-adapter` hängt allein an `welle-002-ports` |
| 2026-11-29 | Start-Bedingung der ADR-Annahmen von `welle-001-geruest-und-gates` nach `slice-003` verlegt; die Welle startet mit dem Stand des Lastenhefts | `slice-001` misst ohne diese Annahmen; sie tragen allein das Gerüst |
| 2026-11-29 | Annahme von [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) in den Start von `slice-003` aufgenommen; Kennungen der Wellen beginnen mit `wave-` | Das Gerüst baut auf gepinnten Werkzeugen; die adoptierte Baseline v7.0.0 führt das Präfix |
| 2026-11-29 | Probebetrieb als Abnahmebedingung von M5 gestrichen; Ausfall- und Wiederanlauffälle (`SPEC-488`) in `wave-007-kompositionen` und M5 aufgenommen | Lastenheft 0.78.0: statt einer Verfügbarkeit je Kalendermonat sind Ausfall- und Wiederanlauftests zugesagt |
| 2026-11-29 | `wave-009-spec-review` mit `slice-011` bis `slice-017` eröffnet | Die Spec-Dokumente werden einmal je Gebiet geprüft, mit festem Abschluss |
| 2026-11-30 | `wave-009-spec-review`: `slice-014` bis `slice-017` prüfen nur noch und laufen gleichzeitig; neuer `slice-031` für die Korrekturen; festes Budget je Gebiet | Der Aufwand je Slice war nicht begrenzt, und Korrekturen derselben Dateien ließen sich nicht gleichzeitig führen |
| 2026-12-01 | `wave-010-durchstich` mit `slice-039` bis `slice-041` vor `wave-002-ports` eingeschoben und Meilenstein M3 aus `wave-003-persistenz` dorthin verlegt; sie startet schon mit `slice-003` in `done/` | Ob die Spezifikation stimmig ist, zeigt erst ein durchgehender Weg in der Referenzanwendung; spätere Ports und das Schema bauen darauf auf |
| 2026-12-01 | Start von `slice-041` von „`slice-040` in `done/`“ auf „`slice-039` in `done/`“ vorgezogen; die Closure von `slice-041` wartet auf `slice-040` | Die Provisionierung braucht nur `ProvisioningTarget` aus `slice-039` und eine zugewiesene Rolle, nicht die Regel; so laufen `slice-040` und `slice-041` nebeneinander |
| 2026-12-01 | `wave-010-durchstich`: `slice-040` auf Regelpaket, berechnetes Attribut und dauerhafte Neuberechnung geschnitten; neu `slice-042` (Zuweisung und Entzug über einen dünnen Prozess), `slice-043` (Skalierungsmessung, Start erst mit festgelegter Messung in der Spezifikation; dazu der Bau der Messung von Haltezeit und Wartezeit am Rechtezähler nach `SPEC-203` Nr. 1; ob ein Lauf mit der Zahl 0 das Gate besteht, legt die Welle fest) und `slice-044` (Target für den ganzen Weg); Out-of-Scope der Welle lässt einen dünnen Prozess ohne Engine und Broker zu | Eine Regel weist keine Rolle zu, das tut nach der Spezifikation allein ein Prozess desselben Pakets (`SPEC-186` Nr. 4, `SPEC-225` Nr. 7 a)); die Welle schloss Prozesse aus, und die Messung nach `SPEC-203` Nr. 2 legt Mandanten und Arbeit je Auftrag nicht fest |
| 2026-12-01 | `slice-041`: Eingang ist die Meldung der Zuweisungsschranke statt einer direkten Zuweisung; die Closure wartet nicht mehr auf `slice-040`, das Target für den ganzen Weg geht an `slice-044` | Die direkte Zuweisung gehört zu `open-iam-access`, das auf diesem Weg allein `slice-042` baut; so laufen `slice-041` und `slice-042` bis zur Closure nebeneinander |
| 2026-12-01 | `slice-047` in `wave-001-geruest-und-gates` aufgenommen: statt der sieben Einzelpunkte, die die Closure von `slice-004` für einen Folge-Slice „Rest des Architektur-Gates“ reserviert hat, die Umstellung von `make architecture-check` auf a-check allein; F-9, F-10 und V-10 entfallen mit dem Gradle-Teil; der Closure-Trigger der Welle verlangt `make architecture-fixtures` wieder in `make gates` | [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) (Vorgabe „Framework vor Gates“); [CO-001](../../carveouts/done/CO-001-architecture-fixtures-ausserhalb-der-gates.md) braucht seinen Folge-Slice |
| 2026-12-01 | `slice-045` und `slice-046` in `wave-001-geruest-und-gates` aufgenommen | Auftrag des Operators: Tests sollen nicht unnötig laufen; [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) stempelt Test-Tasks und Fixture-Sätze, mit einer rotierenden Stichprobe statt eines Volllaufs; die Welle führt Gates und Gerüst, und beide Slices warten auf die Annahme der ADR |
| 2026-12-02 | `slice-052` in den Umfang von `wave-002-ports`, `slice-053` in den von `wave-003-persistenz` aufgenommen; beide bleiben bis zur Eröffnung ohne Welle | Folge-Slices der Carveouts zum dritten Closure-Punkt von `wave-010-durchstich`; ohne Nennung hier nimmt die Eröffnung sie nicht auf |
| 2026-12-02 | `slice-055` in den Umfang von `wave-002-ports` aufgenommen; Start bei deren Eröffnung statt mit der Closure von `wave-010-durchstich` | Er ändert `AuditEventDraft` in `blf-api`, das zum Signaturstand der Welle gehört; als wellenloser Slice lief er mit ihr um die Wette |
| 2026-12-02 | Reihenfolge der wellenlosen Folge-Slices nach `wave-010-durchstich`: `slice-054` zuerst, danach `slice-048` und `slice-058`, nach `slice-048` dann `slice-051` und `slice-056`; `slice-050` läuft daneben | Sie ändern dieselben Dateien (`OrderProcessor.kt`, `KeycloakTarget.kt`, Basiskomposition, Durchstich-Tests); der Entzug allein in `slice-054` bricht heute [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) |
| 2026-12-02 | `slice-059` in den Umfang von `wave-003-persistenz`, `slice-062` in den von `wave-004-kern` aufgenommen; beide bis zur Eröffnung ohne Welle | Folge-Slices des Sammel-Carveouts; `slice-062` braucht die Regelsprache der Welle |
| 2026-12-02 | Reihenfolge der wellenlosen Folge-Slices: `slice-060` zwischen `slice-054` und `slice-048` | `slice-060` hält den Sollzustand nach dem Lebenszyklus; ohne ihn bliebe ein Konto nach dem Austritt aktiv |
| 2026-12-02 | Reihenfolge der wellenlosen Folge-Slices: `slice-065` und `slice-066` nach `slice-054`, vor `slice-060` | Review der Closure von `wave-010-durchstich`: Ein Entzug anderer Art als `REALM_ROLE` endet `VERIFIED`, und ein Paket ohne Freigabenachweis wird aktiviert; beide Schutzwirkungen fallen still aus |
| 2026-12-02 | `slice-066` läuft parallel zu `slice-054` statt nach ihm | Beide teilen keine Datei; Freigabe des Operators zur Verteilung nach der Closure von `wave-010-durchstich` |
| 2026-12-02 | Annahme von [ADR-0029](../../adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) und [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) aus dem Trigger von `wave-002-ports` an ihre Folge-Slices gebunden (`slice-030` bzw. `slice-019`, `slice-020`, `slice-022`) | Durchsicht vor der Annahme-Runde: beide brauchen eine inhaltliche Änderung, die diese Slices erst klären; Freigabe des Operators |
| 2026-12-02 | `slice-071` und `slice-072` in den Umfang von `wave-002-ports`, `slice-073` in den von `wave-004-kern` aufgenommen | Gebaute Abweichungen gegen [ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5, [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7 und [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 4 brauchen vor der Eröffnung einen Träger |
| 2026-12-02 | Reihenfolge der wellenlosen Folge-Slices: `slice-064` nach den sicherheitsrelevanten Slices (`slice-054`, `slice-065`, `slice-066`, `slice-060`, `slice-048`, `slice-058`, `slice-051`, `slice-056`, `slice-050`) und vor der Sicht (`slice-076`); Frist: `slice-064` liegt am 2027-03-31 in `done/` | Freigabe des Operators zur Closure von `wave-001-geruest-und-gates`: Die Ausnahmen `AUS-001` bis `AUS-007` laufen am 2027-03-31 ab; ab 2027-04-01 ist `make gates` rot, solange sie stehen |
| 2026-12-02 | `slice-024` bis `slice-027` in `slice-076` aufgegangen (wellenlos, kein Welle-Plan betroffen) | Dieselbe Ursache, dieselbe Datei (`spec/architecture.md`); Freigabe des Operators zur Closure von `wave-001-geruest-und-gates`, ein Slice mit drei Liefer-Punkten statt vier einzelner |
| 2026-12-02 | [`slice-077`](../done/slice-077-sicht-verlinkung-der-kennungen.md) aus [`slice-076`](../done/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md) abgeschnitten (Verlinkung der Kennungen der Sicht); Reihenfolge der wellenlosen Folge-Slices: `slice-077` hinter `slice-076`, Start erst mit `slice-076` in `done/` | Zählregel nach dem Review des Umschnitts: zehn Akzeptanzkriterien standen in drei Zeilen, die mechanische Verlinkung von rund 590 Zeilen verdeckte den Diff der Diagramme; `slice-076` behält drei Liefer-Punkte |
| 2026-12-02 | Reihenfolge der wellenlosen Folge-Slices: [`slice-083`](../in-progress/slice-083-rueckrufpruefung-des-keycloak-ziels.md) nach `slice-065`, vor `slice-060`; Start erst mit `slice-054` und `slice-065` in `done/` | Review von `slice-054` F-2: Der Connector nimmt ein zurückgerufenes Zertifikat an, die Schutzwirkung fällt still aus; beide Slices ändern `KeycloakTarget.kt` |
| 2026-12-02 | `slice-100` bis `slice-103` neu, wellenlos; Reihenfolge: `slice-100` bis `slice-102` ohne feste Folge, `slice-103` erst mit `slice-101` und `slice-102` in `done/` | Nachverifikation von `slice-034`, `slice-035`, `slice-037`, `slice-038`: Befunde ohne Träger (Nachtrag in der Closure-Notiz von `wave-010-durchstich`); `slice-103` liest die Schlussfassung der Spec-Slices einmal |
| 2026-12-03 | `slice-119` bis `slice-121` neu, wellenlos, ohne feste Folge | Inventur der Nacharbeits-Befunde (`docs/reviews/2026-12-03-nacharbeit-inventur.md`): Zuordnung der Teile und Gates zu Wellen, Folgepflicht von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md), Trigger-Audit von [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) und [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) hatten keinen Träger |
