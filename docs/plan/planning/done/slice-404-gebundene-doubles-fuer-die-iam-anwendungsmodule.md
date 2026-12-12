# Slice slice-404: Gebundene Doubles für die IAM-Anwendungsmodule

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:**
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
(Ort A2, Satzspeicher S1, `Accepted`) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a)) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md).

**Berührte Spec-Stellen:** `SPEC-061`, `SPEC-107`, `SPEC-110`, `SPEC-111`, `SPEC-299` Nr. 2 f), `SPEC-441` Nr. 9,
`SPEC-446` Nr. 2 und Nr. 3 f), `SPEC-542` Anm. 10 Nr. 1 a) nach dem `Schärft:` der ADR, vom Architect geschrieben ·
`SPEC-082` (Beispiele) zieht der Slice nach (§3).

**Verantwortlich:** Claude (Zweig `slice-404`).

**Autor:** Claude (Implementer von `slice-394`, Rückführung „blockiert“). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die gebundenen Doubles liegen als Test-Fixtures von `blf-testing` und bestehen dort weiter die
Vertragsfälle; die Allowlist lässt die Testkante der vier IAM-Anwendungsmodule darauf zu; das Double von `RecordStore`
bedient jede deklarierte Tabelle der Schemaressourcen, gebunden über Probetabellen an den Vertrag, darunter die
IAM-Tabellen, die `open-iam-identity` und `open-iam-access` lesen und schreiben, nach
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 1 bis 6.
Damit wird `slice-394` startbar: Er setzt die Kante in die Build-Dateien der beiden Module, wenn er ihre Fälle umzieht
(Nr. 2 a)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Umzug von Durchstich-Fällen — den trägt `slice-394`; dieser Slice liefert nur die Doubles und ihren Ort.
- Keine Kante in einer Build-Datei eines IAM-Anwendungsmoduls — sie kommt nach der ADR (Nr. 2 a)) mit dem Slice, der
  die Fälle des Moduls umzieht; dieser Slice öffnet die Allowlist und belegt sie mit Beispielen.
- Kein Umzug der Prozessfälle — das Double bedient die Prozesstabellen aus ihrer Deklaration mit (Nr. 3); die Fälle
  zieht der Folge-Slice von `slice-392` um.
- Keine Fälle mit zwei Core-Modulen ohne gemeinsame Abhängigkeit — sie sind nach R-6 a) aus `slice-383` Unit von
  `referenzanwendung` und gehören zu `slice-395`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ort nach der ADR Nr. 1, 5 und 6: Doubles unter `src/testFixtures/` von `blf-testing`, nicht veröffentlicht;
      Allowlist in `.a-check.yml` für die vier IAM-Anwendungsmodule und `blf-testing` mit je einem Beispiel je
      geänderter Zeile, darunter `implementation(testFixtures(project(":blf-testing")))` als Befund; Zone von
      `SOLID-ZEIT-01` mit Beispiel in `src/testFixtures/`; `make architecture-check`, `make architecture-fixtures`,
      `make solid-fixtures` grün.
- [x] Satzspeicher nach der ADR Nr. 3 und 4: Das Double von `RecordStore` liest die Schemaressourcen und bedient die
      deklarierten Tabellen; die Fälle des `RecordStore` laufen über die Probetabellen gegen das Double in `make test`
      und gegen den Persistenzadapter in `make integration-test-blf-persistence-postgresql`; je Form eine Mutation
      (`Defect`), die einen Fall rot färbt; eine Deklaration mit einer Form ohne Probe scheitert beim Laden.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md), `spec/specification.md` | neu, update | Ort und Satzspeicher (Architect), erledigt |
| `blf/testing/blf-testing/build.gradle.kts` | update | Plugin `java-test-fixtures`, `testFixturesImplementation(libs.snakeyaml.engine)`, Test-Fixtures aus der Komponente `java` heraus (Nr. 1, 3, 5) |
| `blf/testing/blf-testing/src/test/…/memory/` → `src/testFixtures/` | move, update | Doubles und `Defect`; Move und Inhalt in zwei Commits (`AGENTS.md` §3.3) |
| `blf/testing/blf-testing/src/testFixtures/` | update | Double von `RecordStore` über deklarierte Tabellen (Nr. 3) |
| `blf/testing/blf-testing/src/test/`, Probe-Deklaration als Ressource | neu, update | Probetabellen und Fälle des `RecordStore` (Nr. 4) |
| Integration von `blf-persistence-postgresql` | update | Probetabellen im Paar der DDL, Gleichheitsprüfung vor dem ersten Fall (Nr. 4) |
| `.a-check.yml`, `tools/repo/architecture/beispiele/` | update, neu | Allowlist und Beispiele (Nr. 6) |
| `tools/repo/solid/`, `tools/repo/solid/fixtures/` | update | Zone von `SOLID-ZEIT-01` und Beispiel (Nr. 5) |
| `spec/specification.md` `SPEC-082` | update | Spec-Stelle zieht der Slice nach: Beispiel der Testkante und Beispiel von `ARCH-NEG-32` in `src/testFixtures/` |
| `blf/testing/blf-testing/src/main/` (`RecordStoreContract.kt`, `RecordStoreProbes.kt`, `record-probe.yaml`) | update, neu | Probe-Deklaration als Ressource, Abschnitte der Fälle über die Probetabellen (Nr. 4) |
| `blf/testing/blf-testing/src/test/` (`ContractViolationTest`, `ContractGateTest`, `RecordDeclarationsTest`) | update, neu | Sollmengen der Verletzungen, Teilvermerk von `PERS-CT-14` entfällt, Abweisung einer Form ohne Probe |
| `spec/specification.md` `SPEC-441` Nr. 9 (`PERS-CT-14`), `SPEC-082` | update | Aufbau der Fälle über die Probetabellen; `ARCH-NEG-33` |
| `docs/user/eigenen-adapter-schreiben.md`, `harness/sensors/` (`architecture-check.md`, `solid-check.md`, `integration-test.md`), `harness/README.md` §Sensors | update | öffentlicher Vertrag von `record-store` (Probetabellen), Beispiele, Zone |
| `stempel/` | update | Stempel der Läufe |

Befund aus dem Lauf von `slice-394` (Stand `main` `c7473b645`), der diesen Slice trägt:

- **Ort.** Die gebundenen Doubles (`Memory*`, gefahren von `MemoryContracts`) liegen im Testquellsatz von
  `blf-testing` und sind nur in dessen Test-Task erreichbar. Die Allowlist in `.a-check.yml` lässt aus
  `open-iam-identity` und `open-iam-access` in jeder Konfiguration nur `open-iam-api`, `open-iam-domain`, `blf-api`
  und `blf-model` zu, aus `blf-testing` nur Projekte `blf-*`, aus `open-iam-testing` weder die beiden Module noch die
  Testausgabe von `blf-testing`. Allein `referenzanwendung` hat keine Zeile unter `shapes`; dort hinge der Fall an
  einer neuen Anweisung, die die Testausgabe von `blf-testing` in den Test-Klassenpfad legt, und wäre Unit von
  `referenzanwendung`. Entschieden in
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md):
  Test-Fixtures von `blf-testing` mit Testkante der IAM-Anwendungsmodule (A2), nicht `referenzanwendung`.
- **Satzspeicher.** `MemoryRecordStore` bedient allein die Tabellen des Vertrags (`id`, `(grp, rank)`, `code`) und
  weist jede andere mit „Tabelle nicht deklariert“ ab. Die Fälle von `slice-394` lesen und schreiben
  `iam_role_assignment`, `iam_access_grant`, `iam_principal_link`, `iam_principal_state`, `iam_dormant_link`,
  `iam_identity_lifecycle`, `iam_assignment_revision`, `iam_org_revision` und die Quelltabellen über Indizes nach
  `identity_id` und Schlüssel aus `Uuid`. Ein Fake im Testquellsatz eines Moduls wäre ein Fake eines Ports mit
  Vertragsfällen ohne Vertragslauf (Nr. 1 a)). Entschieden in der ADR: S1, Deklaration aus den Schemaressourcen,
  Formen über Probetabellen.

### Plan des Laufs (Implementer)

Gelesen wurden: `SPEC-470` Nr. 1 bis 9, `SPEC-446` Nr. 2 und Nr. 3 a) bis j), `SPEC-441` Nr. 9 mit der Tabelle der
Fälle, `SPEC-107`, `SPEC-110`, `SPEC-061`, `SPEC-111` (`SOLID-ZEIT-01`), `SPEC-082`, `SPEC-299` Nr. 2 f),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1,
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) mit allen Kriterien; der
Speicher `PostgresRecordStore` und sein Leser der Schemaressourcen als Gegenseite der Fälle.

**Messung vorher** (Stempel auf `f9d4dd3ed`): `contract-test` führt 404 Fälle aus `blf-testing` und 152 aus
`open-iam-testing`, 556 `PASS`; `record-store` davon 9, `PERS-CT-14` mit dem Teilvermerk „ohne den Typ uuid“.

**Commits.** (1) dieser Plan; (2) Plugin, Herausnahme der Test-Fixtures aus der Komponente `java` und die Zeile von
`blf-testing` in `.a-check.yml`, damit der Move danach übersetzt; (3) der reine `git mv` von `memory/` nach
`src/testFixtures/`; (4) Satzspeicher, Probe-Deklaration, Fälle, Verletzungen; (5) Testkante der IAM-Module,
Beispiele, Zone von `SOLID-ZEIT-01`, `SPEC-082`, Doku; (6) Probetabellen in der Integration der Persistenz mit neu
geschriebenem DDL, Stempel.

**Probe-Deklaration.** `blf-testing` führt sie in den Hauptquellen unter
`io/github/pt9912/openiam/blf/testing/record-probe.yaml`, Format `1.1`; die Integration der Persistenz führt dieselbe
Datei als Modulkopie `ddl/satztabellen/module/record-contract.yaml` und prüft vor dem Fall die Bytegleichheit mit der
Ressource des Testkits. Die Tabellen des Vertrags heißen in Double und Adapter gleich
(`RecordContractTable.PROBE`, `blf_contract_record` …).

**Formen.** Das Double bestimmt je deklarierter Tabelle ihre Formen und weist beim Laden jede Form ab, die keine Tabelle
der Probe-Deklaration führt. Der Satz ist geschlossen. Die Tabelle nennt die geltende Fassung nach „Plan korrigiert
nach dem Review“ (Nachtrag aus V-3 der Verifikation): ohne Ordnung von `json`, mit der Form „Wert `json`“ und dem
Kürzen von `datetime`.

| Form | Probetabelle | Fall | Erwartung (Spec-Stelle) | Verletzung (`Defect`) |
|---|---|---|---|---|
| Schlüssel aus einer Spalte | `blf_contract_record` | `PERS-CT-09`, `-10` | Bestand (SPEC-446 Nr. 3 b), f), g)) | `RECORD_PK_NOT_ENFORCED` |
| Schlüssel aus mehreren Spalten | `blf_probe_composite` (`part` text, `seq` biginteger) | `PERS-CT-10` | `get`, `find` mit `equals` auf `part`, Grenzen auf `seq`, `insertIfAbsent` desselben Paars `false`, gleicher `part` mit anderem `seq` kein Konflikt (Nr. 3 b), f), g)) | `RECORD_KEY_FIRST_COLUMN_ONLY` |
| Installationstabelle | `blf_installation_record_contract` | `PERS-CT-18` | Bestand (Nr. 3 a)) | `RECORD_REJECTS_INSTALLATION` |
| Ordnung `text` | `blf_probe_composite` | `PERS-CT-10` | `B` vor `a`: Groß- und Kleinschreibung nicht vereint (Nr. 3 j)) | `RECORD_TEXT_ORDER_CASELESS` |
| Ordnung `biginteger` | `blf_probe_composite` | `PERS-CT-10` | `2` vor `10` (Nr. 3 f)) | `RECORD_INTEGER_ORDER_AS_TEXT` |
| Ordnung `uuid` | `blf_probe_uuid` | `PERS-CT-10`, `-14` | erstes Byte `0x00`, `0x7f`, `0x80`, `0xff` aufsteigend, Grenzen; dieselbe UUID in zwei Schreibweisen ein Datensatz (Nr. 3 f), j)) | `RECORD_UUID_SIGNED` |
| Ordnung `datetime` | `blf_probe_datetime` | `PERS-CT-10` | Mikrosekunden: Nanosekunden fallen beim Schreiben und in Grenzen weg, gekürzt, nicht gerundet (1500 ns → 1 µs, 999 ns → 0), Grenze ein- und ausschließlich (Nr. 3 c), f)) | `RECORD_DATETIME_NANOS`, `RECORD_DATETIME_ROUNDED` |
| Wert `json` | `blf_probe_json` | `PERS-CT-09` | geschrieben in anderer Schlüsselfolge und mit Leerraum, gelesen als kanonischer Text; ein Wert in anderer Schreibweise verletzt den Gleichheitsindex, `expected` in anderer Schreibweise trifft (Nr. 3 c), e)) | `RECORD_JSON_NOT_CANONICAL` |
| Index ohne Eindeutigkeit | `blf_contract_record` `(grp, rank)` | `PERS-CT-10` | Bestand | `RECORD_FIND_EQUALS_FIRST_ONLY` |
| Eindeutiger Index | `blf_contract_record` `code` | `PERS-CT-09` | Bestand | `RECORD_UNIQUE_NOT_ENFORCED_ON_INSERT` |
| Index `type: equality`, eindeutig | `blf_probe_json` `(tenant_id, doc)` | `PERS-CT-09` | gleicher Wert in anderer Schreibweise `RecordViolation` mit dem Namen der Regel, ohne Wert keine Kollision, in B kein Konflikt (SPEC-470 Nr. 6 a)) | `RECORD_EQUALITY_NOT_ENFORCED` |
| Fremdschlüssel aus einer Spalte | `blf_contract_record_child` | `PERS-CT-09`, `-10` | Bestand | `RECORD_FK_NOT_ENFORCED_ON_INSERT` |
| `required` außerhalb des Schlüssels | `blf_contract_record_child` | `PERS-CT-09` | Bestand | `RECORD_REQUIRED_NOT_ENFORCED_ON_INSERT` |
| `max_length` | `blf_probe_length` (`label` mit `max_length` 4) | `PERS-CT-09` | genau 4 Zeichen, darunter eines außerhalb der BMP, und leer gelingen; 5 Zeichen sind eine Ausnahme ohne `RecordViolation` und ohne Wirkung (SPEC-470 Nr. 4, SPEC-446 Nr. 3 h)) | `RECORD_MAX_LENGTH_NOT_ENFORCED`, `RECORD_MAX_LENGTH_EXCLUSIVE`, `RECORD_MAX_LENGTH_UTF16` |

`json` steht in keinem Schlüssel und keinem Index außer dem eindeutigen Index `type: equality` über
`(tenant_id, <json>)`; eine Deklaration mit `json` in einer anderen Form weist das Double beim Laden ab (drei Fälle in
`RecordProbeTest`). Werte der übrigen Typen (`decimal`, `date`, `boolean`) speichert das Double nach ihrem Typ
(`decimal` auf die Skala der Spalte); `blf_probe_length` führt je eine Spalte, `PERS-CT-10` liest sie unverändert
zurück. Eine Ordnung dieser drei Typen, ein Index `type: equality` ohne Eindeutigkeit und ein Fremdschlüssel aus
mehreren Spalten haben keine Probetabelle; eine Deklaration mit ihnen weist das Double beim Laden ab (Fall in
`make test`, Mutation: die Prüfung der Formen fällt weg). Die Probetabellen tragen keine Daten in den Schritt
`eraseTenant` von `PERS-CT-10`; ihre Abschnitte laufen danach. Ein Fall prüft, dass die Fälle von `record-store`
jede Probetabelle schreiben und lesen.

**Testkante und Beispiele** ([ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)).
Die vier Zeilen der IAM-Module lassen zusätzlich `testImplementation(testFixtures(project(":blf-testing")))` zu, die
Zeile von `blf-testing` das Plugin, `testFixturesImplementation(libs.snakeyaml.engine)` und die Herausnahme. Neuer
Fall `ARCH-NEG-33` (Kante auf die Test-Fixtures außerhalb von `testImplementation`) mit Beispiel `B37`: Build-Datei von
`open-iam-governance` mit `implementation(testFixtures(project(":blf-testing")))` (Befund) und Build-Datei von
`open-iam-identity` mit der zulässigen Testkante (Gegenprobe ohne Befund). Die Zeilen von `open-iam-access`,
`open-iam-provisioning` und `blf-testing` treffen weiter `B14`, `B12` und `B30`; je Pfad liegt eine Build-Datei im
Beispielbaum. `SOLID-ZEIT-01`: Zone `src/testFixtures/`, Beispiel `Z11` in `src/testFixtures/`.

**Abhängigkeiten:** keine neue Zeile in `gradle/verification-metadata.xml` — `snakeyaml-engine` 2.10 steht im Katalog
und in der Prüfsummendatei (genutzt vom Persistenzadapter), `java-test-fixtures` ist ein Plugin von Gradle selbst.

**Benannt statt gebaut:** Ordnung von `decimal`, `date`, `boolean` und `json`, nicht eindeutiger Index `type: equality`
und Fremdschlüssel aus mehreren Spalten (abgewiesen, Trigger der ADR „drittes Mal“); eine Gegenprobe der zulässigen
Testkante für `open-iam-access` und `open-iam-provisioning` (ein Pfad, eine Build-Datei im Beispielbaum: ihre Zeilen
belegen `B14` und `B12`, die Kante selbst belegt erst `slice-394` am echten Build); die Kante in den Build-Dateien der
IAM-Module (Abgrenzung §1). Die Ordnung von `text` folgt der Sortierfolge der Datenbank der Integration (`en_US.utf8`
auf musl, Bytefolge), wie die Fälle des Bestands.

**Plan verfeinert (5→4, im Lauf).**

- *(Aufgehoben durch F-1 unten; die Formtabelle nennt die geltende Fassung.)* Die Zeile „Wert `json`“ entfällt samt
  `RECORD_JSON_NOT_CANONICAL`. Die Speicherform von `json` ist kanonisch, und der
  Gleichheitsindex prüft genau diese Form. Eine nicht kanonische Speicherform fiele deshalb schon unter
  `RECORD_EQUALITY_NOT_ENFORCED`: Der Fall „gleicher Wert in anderer Schreibweise“ wird rot, sobald der Gleichheitsindex
  schweigt. Ein eigener Defekt hätte keine eigene Zelle.
- Das Zurücklesen von `decimal` (Skala der Spalte), `date` und `boolean` läuft in `PERS-CT-09` (Abschnitt
  `blf_probe_length`), nicht in `PERS-CT-10`.
- `make test` bestätigt das: Drei bestehende Verletzungen treffen über die neuen Abschnitte einen Fall mehr.
  `UNIQUE_ACROSS_TENANTS` trifft zusätzlich `PERS-CT-09` (Gleichheitsindex in B), `INSERT_IF_ABSENT_OVERWRITES`
  zusätzlich `PERS-CT-14` (UUID in zwei Schreibweisen) und `INSERT_IF_ABSENT_ALWAYS_TRUE` zusätzlich `PERS-CT-10`
  (zusammengesetzter Schlüssel).
- Die Sollmengen in `ContractViolationTest` sind genau nachgezogen.
- Das Beispiel `B30` trägt die zwei Plugins der neuen Zeile von `blf-testing`. Sein Befund rückt deshalb auf Zeile 6.

**Plan korrigiert nach dem Review (Befunde F-1 bis F-5, F-7).**

- **F-1:** Die Begründung oben für den Wegfall von `RECORD_JSON_NOT_CANONICAL` trug kein Fall. `PERS-CT-09` schreibt
  `json` jetzt in anderer Schlüsselfolge und mit Leerraum. Gelesen wird der kanonische Text. Ein Wert in anderer
  Schreibweise verletzt den Gleichheitsindex, und `expected` in anderer Schreibweise trifft. Die Verletzung
  `RECORD_JSON_NOT_CANONICAL` (Speicherform ohne Normalisierung) färbt `PERS-CT-09`.
- **F-2:** `json` steht nicht mehr in `ORDERED`. Ein Schlüssel oder ein anderer Index über `json` wird beim Laden
  abgewiesen, mit drei Fällen in `RecordProbeTest`; nur der eindeutige Index `type: equality` bleibt. Damit entfallen
  die Ordnung von `json` im Double, `RECORD_JSON_ORDER_AS_TEXT`, der Index `blf_probe_json_by_doc` und der Abschnitt
  `jsons` von `PERS-CT-10`.
- **F-3:** In der Zeile von `blf-testing` stehen die Konfigurationen einzeln aufgezählt statt `\w+`. `testFixtures*`
  ist nur auf `blf-api`, `blf-testing` und `snakeyaml-engine` zugelassen. Neuer Fall `ARCH-NEG-34` mit Beispiel `B38`.
- **F-4:** Die Zeile von `blf-testing` führt `unused: fail`, also muss die Herausnahme der Varianten in der
  Build-Datei stehen. Neuer Fall `ARCH-NEG-35` mit Beispiel `B39`: Der Befund `shape-unused` steht an der Zeile in
  `.a-check.yml`. Rückt diese Zeile, ist `erwartet.txt` nachzuziehen.
- **F-5:** Die langen Zeilen in `RecordStoreProbes` sind umgebrochen.
- **F-7:** Der Abschnitt `datetimes` misst Kürzen gegen Runden mit 1500 ns und 999 ns. Die Integration gegen
  PostgreSQL ist grün, der Adapter kürzt also. Die Verletzung `RECORD_DATETIME_ROUNDED` färbt `PERS-CT-10`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Architect hat den Ort entschieden (ADR `Accepted`), und kein Slice, der
`MemoryRecordStore` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ort und Satzspeicher passen nicht in einen Lauf; dann zuerst
  der Satzspeicher im Test-Task von `blf-testing`, der Ort danach.
- `in-progress` → `open` (blockiert): Die ADR lässt keinen der Wege zu; dann bleiben die Fälle von `slice-394` im
  Durchstich, und die Inventur von `slice-383` stuft sie neu.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert ADR, Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Double weicht in Vergleich oder Reihenfolge von PostgreSQL ab (etwa UUID-Ordnung mit Vorzeichen), und ein Fall
  hält das Verhalten des Doubles statt der Zusage; die Vertragsfälle sehen es nur, wenn sie die Ordnung prüfen.
- Ein Weg über `referenzanwendung` stuft die Fälle von `slice-394` zu Unit von `referenzanwendung` um; dann gehen sie
  an `slice-395`, und `slice-394` entfällt. Die ADR wählt A2; Ausgang an der Closure.
- Die Kante auf die Test-Fixtures löst Gradle erst in `slice-394` aus einem IAM-Modul auf; dieser Slice belegt allein
  die Allowlist. Scheitert die Auflösung dort, geht sie an den Architect zurück.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** Die gebundenen Doubles liegen als nicht veröffentlichte Test-Fixtures von `blf-testing`,
  der Vertragslauf blieb, wo er war (`make contract-test` 556 Fälle `PASS`, 404 aus `blf-testing`, 152 aus
  `open-iam-testing`, wie vor dem Slice). Das Double des `RecordStore` liest die Schemaressourcen und bedient jede
  deklarierte Tabelle; die Probetabellen binden jede seiner Formen an dieselben Fälle gegen Double und Adapter, und die
  Integration der Persistenz prüft vor dem ersten Fall die Bytegleichheit der Probe-Deklaration. Die Umzugsbilanz
  (slice-405) zählt 0 bilanzpflichtige Fälle.
- **Was ging anders als geplant:** Das Review fand zwei Formen, deren Mutation grün blieb oder deren Ordnung vom
  Adapter abwich: `json` als Wert (F-1) und die Ordnung von `json` (F-2). Die erste bekam ihren Fall zurück, die zweite
  wurde nicht nachgebaut, sondern abgewiesen: `json` steht allein im eindeutigen Index `type: equality`. Die
  Formtabelle in §3 nennt die geltende Fassung (Nachtrag V-3).
- **DoD-Belege:**
  - Ort (DoD 1): `.a-check.yml` Zeile von `blf-testing` mit `unused: fail` und einzeln aufgezählten Konfigurationen,
    vier IAM-Zeilen mit allein `testImplementation(testFixtures(project(":blf-testing")))`; Beispiele B37
    (`ARCH-NEG-33`, Befund und Gegenprobe), B38 (`ARCH-NEG-34`), B39 (`ARCH-NEG-35`), B30, B14, B12; `Z11` in
    `src/testFixtures/`. `make architecture-check`, `make architecture-fixtures` und `make solid-fixtures` grün im
    Lauf von `make gates` unten; Mutationen V-M1 bis V-M4 der Verifikation.
  - Satzspeicher (DoD 2): Fälle des `RecordStore` über die Probetabellen gegen das Double in `make test`
    (`test-blf-testing-jdk21` gelaufen `PASS`) und gegen den Adapter in der Integration der Persistenz (unten); je Form
    eine Verletzung mit Sollmenge in `ContractViolationTest`, darunter `RECORD_JSON_NOT_CANONICAL` und
    `RECORD_DATETIME_ROUNDED`; Abweisung einer Form ohne Probe in `RecordProbeTest`; Mutationen V-M5 bis V-M7.
  - `make gates`: unten.
- **Doku-Update:** `docs/user/eigenen-adapter-schreiben.md` (Probetabellen), `harness/sensors/architecture-check.md`,
  `solid-check.md`, `integration-test.md`, `harness/README.md` §Sensors; `SPEC-082`, `SPEC-441` Nr. 9, `SPEC-446`
  Nr. 3 c) und f) mit Historie.
- **Review:** [Review](../../../reviews/2026-12-12-slice-404-review.md), nachgearbeitet in `334270dc0` und
  `20f719318`, Plan in `0024c1105`.
  - F-1 (MEDIUM, Wegfall einer Mutation mit einer Begründung, die kein Fall trägt): behoben, `PERS-CT-09` schreibt
    `json` in anderer Schlüsselfolge, `RECORD_JSON_NOT_CANONICAL` zurück.
  - F-2 (MEDIUM, Ordnung von `json` weicht vom Adapter ab): behoben über die Abweisung, drei Fälle in
    `RecordProbeTest`.
  - F-3 (MEDIUM, `testFixtures*` auf Kern-Module ungeprüft): behoben, `ARCH-NEG-34` mit B38.
  - F-4 (MEDIUM, Herausnahme der Varianten ohne Fall): behoben, soweit ein Gate es hält, `ARCH-NEG-35` mit B39; ob
    Gradle die Varianten auslässt, prüft weiter kein Lauf.
  - F-5 (LOW, Zeilen über 120 Zeichen): behoben.
  - F-6 (INFO, UUID-Schreibweise ohne eigene Wirkung): offen, vertretbar nach der Verifikation.
  - F-7 (INFO, Kürzen gegen Runden): behoben, `RECORD_DATETIME_ROUNDED`.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-404-verifikation.md), DoD am Code erfüllt.
  - V-1 (zwei Integrationseinheiten ohne gültigen Stempel): behoben, `make integration-test` unten.
  - V-2 (Wortlaut von
    [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
    Nr. 3 „`json` als Wert“ gegen die Abweisung; `SPEC-446` Nr. 3 c) „kürzt, rundet nicht“ ohne ADR im `Schärft:`):
    vom Menschen bestätigt, **keine Folge-ADR**. Die Abweisung einer `json`-Ordnung decken Nr. 4 der ADR (eine Form
    ohne Probetabelle wird abgewiesen) und `SPEC-446` Nr. 3 f), die im Rang über der ADR steht; kein deklarierter Index
    braucht die Ordnung. „Kürzt, rundet nicht“ beschreibt das gemessene Verhalten des PostgreSQL-Adapters
    (Integration grün mit 1500 ns → 1 µs) und ist eine Präzisierung der Spezifikation, keine neue Entscheidung.
  - V-3 (Formtabelle in §3 liest sich falsch): Nachtrag in §3, die Tabelle nennt die geltende Fassung ohne Ordnung von
    `json`; der aufgehobene Punkt unter „Plan verfeinert“ ist markiert.
  - Der Hinweis der Verifikation zu `blf_record_values` (Index über `json` ohne `type: equality` in
    `referenzanwendung/src/durchstich/`) steht als zu klärender Punkt in §3 von
    [slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md): Der Slice, der den
    Durchstich-Fall umzieht, klärt ihn.
- **Belege mit Commit:** `git merge main` (`a6c2c5268`) als `e14714a3a`, Konflikt allein in der Historie von
  `spec/specification.md`, beide Blöcke behalten. Darauf `make gates` mit 12G Exit 0 in 210 s (contract-test 556 Fälle
  `PASS`, umzugsbilanz 1969 → 1975 Fälle, bilanzpflichtig 0), Stempel in `a84629498`. Auf `a84629498` mit 8G
  `make durchstich` Exit 0 in 267 s (217 Fälle, 0 rot). Danach `git merge main` erneut (`117f13a86`, main brachte
  allein Planungsdokumente; `git diff a84629498 117f13a86` berührt nichts außerhalb von `docs/`). Auf `117f13a86`
  nacheinander mit 8G: `make durchstich-keycloak` Exit 0 in 66 s (12 Fälle, 0 rot), `make durchstich-ganzer-weg`
  Exit 0 in 56 s (1 Fall), `make contract-test` Exit 0 in 19 s (556 Fälle `PASS`, übernommen),
  `make integration-test` Exit 0 in 223 s (DDL der Persistenz und Integration von Archiv 6, Persistenz 139 und
  Keycloak-Connector 6 Fälle gelaufen `PASS`, DDL des Archivs als Stichprobe `PASS`). Die Stempel stehen in
  `4080f43a9`, der gegenüber `117f13a86` allein diese vier ändert; darauf `make stempel-check` Exit 0 in 33 s ohne
  ungültigen Stempel.
- **Risiken aus §6:**
  - Double weicht in Vergleich oder Reihenfolge von PostgreSQL ab: **eingetreten** für `json` (F-2) und durch
    Abweisung behoben; für `uuid` und `datetime` über Probetabellen und Integration gemindert.
  - Weg über `referenzanwendung` stuft die Fälle von `slice-394` um: **entfallen** — die ADR wählt A2.
  - Kante auf die Test-Fixtures löst Gradle erst in `slice-394` auf: **weiter offen** bis
    [slice-394](../done/slice-394-logik-von-identity-und-access-aus-dem-durchstich-ziehen.md);
    scheitert sie dort, geht sie an den Architect.
- **Lerneintrag (neuer Sensor):** Ein Double eines Ports mit Vertragsfällen bedient eine Form nur, wenn eine
  Probetabelle sie an dieselben Fälle gegen Double und Adapter bindet; eine Deklaration mit einer anderen Form scheitert
  beim Laden, statt still eine Ordnung zu raten. Liegt in `RecordProbeTest` von `blf-testing` (`make test`) und der
  Gleichheitsprüfung der Probe-Deklaration in `make integration-test-blf-persistence-postgresql` · seit slice-404.
- **Lerneintrag (benannte Spec-Lücke):** Für den Adapter nennt `SPEC-446` keine Ordnung von `json` in einem Index ohne
  `type: equality`; den einzigen solchen Index deklariert `blf_record_values` im Durchstich. Träger der Klärung:
  [slice-395](../in-progress/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md) §3.
- **Beobachtungs-Register:**
  - `BEO-ALL/fake-eines-ports-ohne-vertragslauf`
    ([Eintrag](../observations/BEO-ALL/fake-eines-ports-ohne-vertragslauf/observation.md)): geprüft, nicht verkörpert.
    [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) gibt
    den gebundenen Doubles einen Ort, und die Zeilen der Allowlist lassen die Testkante zu; einen eigenen Fake im
    Testquellsatz eines Moduls weist kein Wächter ab, a-check nimmt Testquellen aus. Ein Beleg, Stand bleibt
    `offen`, mit diesem Grund in `state.md`.
  - Evidenz `slice-405` zu `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing`
    ([Eintrag](../observations/BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing/observation.md)): auf `main` nach dem
    Merge von slice-405 kippte zwischen zwei Läufen von `make gates` ein Bit der Klasse `WallContractClock` in
    `stempel/test-blf-testing-jdk21.abdeckung`; behalten wurde die committete Messung. Zwei Belege, unter der
    Schwelle.
  - `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (Sichtung §8): kein Beleg, die Umzugsbilanz zählt 0
    bilanzpflichtige Fälle.
  - Kein offener Eintrag erreicht mit diesem Slice die Schwelle 3.
- **Start von slice-394:** frei; Vermerk in dessen §4.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Architekturregel, Build-Dateien und Testquellen dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-12 durchgegangen. Treffer:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen) — das Double ist die Bedingung dafür, dass der Umzug in
`slice-394` nichts verliert.

Alle berührten Sub-Areas GF.
