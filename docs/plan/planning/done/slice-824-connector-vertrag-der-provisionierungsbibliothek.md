# Slice slice-824: Connector-Vertrag der Provisionierungsbibliothek

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), f), h), i)
und k) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (dazu `PTC-CT-22`),
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md),
[ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md) ·
allein die Form der Typen: [ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md),
[ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md),
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md),
[ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 1 und Nr. 5 · `SPEC-675` Nr. 1 und Nr. 3 (Form der Typen) · `SPEC-678` ·
`SPEC-682` Einleitung und Nr. 2 · `SPEC-299` Nr. 2 und Nr. 6 · `SPEC-279` Nr. 1, Nr. 2 d), `HEX-03`, `HEX-05` ·
`SPEC-082` · `SPEC-107` · `SPEC-532` · `SPEC-539` · `SPEC-001` · `SPEC-646` Nr. 1 und
Nr. 3 (`PrincipalRef`) · `SPEC-087` ·
`ARC-222`, `ARC-223`

**Verantwortlich:** Claude (slice-824)

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wer einen Connector für ein Ziel baut, hat den Port `TargetConnector` mit allen Typen, die er liest oder
nennt, und prüft seine Umsetzung mit den ersten Vertragsfällen des Testkits, ohne IAM und ohne die Bibliothek.

**Herkunft:** Der Slice nimmt aus
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)
das Port-Modul `blf-provisioning-api`, soweit ein Connector es braucht, und den Connector-Vertrag in `blf-testing`. 541
baut darauf die Bibliothek. Der Nutzer hat am 2027-01-01 entschieden, dass dieser Schnitt neben
[wave-004-kern](../wave-004-kern.md) gebaut wird.

**Übergang ohne Release:** Der Vertrag ist erst mit dem letzten Teil der Bibliothek vollständig; davor wird
`blf-provisioning-api` nicht veröffentlicht. Bis dahin bindet kein Modul außer `blf-testing` das Port-Modul, und kein
Zielsystem wird darüber beschrieben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bibliothek `blf-provisioning` mit Aufträgen, Worker, Verifikation, Schema und `PRV-CT-*` —
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Sie braucht
  `blf-engine`, den
  Arbeitsbereich aus slice-661 und den Stand nach der Closure von `wave-004-kern`.
- Driving Ports, Ports der Fachdomäne, `ConnectorBinding`, `BindingTimeouts`, `DeferredConnector` und
  `ConnectorAdmission` — slice-541. Kein Connector liest oder nennt sie; hier hätten sie keinen Fall.
- Gegenstellen, TLS und SSH in der Session: `endpoints`
  ([slice-657](../open/slice-657-zugangsdaten-je-zielbindung-zuordnen.md)), `transport`
  ([slice-720](../open/slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md)), `ssh`
  ([slice-725](../open/slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md)). Ihre Typen entstehen
  dort; vorher liefe allein der Fake-Connector.
- Wirkung des Entfernens, `confirmationMaxAge`
  ([slice-658](../open/slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md)), `replaces`
  ([slice-659](../open/slice-659-zielbindungen-abloesen-und-stilllegen.md)) und der Zustand `RETIRED`
  ([slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)) — die Gründe stehen in §3 von
  slice-541.
- Setzen, Ändern und Entfernen je Feld aus `PTC-CT-01`, dazu `PTC-CT-17` und `PTC-CT-18` —
  [slice-678](../open/slice-678-ausgang-und-grund-eines-zielaufrufs.md).
  Der Bericht trägt den fehlenden Teil als Teilvermerk.
- Beigelegte Beschreibung aus `PTC-CT-06` —
  [slice-689](../open/slice-689-zulassung-eines-connectors-durch-die-fachdomaene.md).
- Alle übrigen `PTC-CT-*` — die Slices aus der Satztabelle in §3; jeder Fall kommt mit der Wirkung, die er belegt.
- Ein Connector für ein wirkliches Ziel — die Connector-Slices; vor slice-658 schließt keiner.
- Veröffentlichung und Inhalt des BOM — `wave-008-release`; `blf-bom` führt heute keinen Eintrag.

**Was danach folgen kann, ohne `blf-engine`:** Ein weiterer Slice kann `blf-provisioning` mit zwei Teilen anlegen, die
keinen Driven Port aufrufen: den Zuständen und Übergängen eines Auftrags (`OrderStateMachine`, `SPEC-674` Nr. 2) und der
Zusammenführung der Bedarfe je Feld (`SPEC-675` Nr. 1 und Nr. 5). Beide sind reine Logik mit Unit-Fällen. Worker,
Speichern, Audit und Schleife gehören nicht dazu: Sie rufen Driven Ports auf, brauchen die Regel aus
[slice-574](../done/slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md)
und den Arbeitsbereich aus [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md).
Dieser Schnitt hat keinen Plan und keine Freigabe; slice-824 setzt ihn nicht voraus.

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Port-Modul:** `blf-provisioning-api` führt `TargetConnector` und die Typen aus §3 mit der einzigen Kante auf
      `blf-api`. Signaturstand und Architekturregeln kennen das Modul; die Zellen A-1 bis A-9 sind grün, ihre Mutationen
      rot ([LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
      [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)).
- [x] **Connector-Vertrag:** `blf-testing` bietet die Fälle der Zellen C-1 bis C-22 an. Der Fake-Connector besteht sie
      unter `target-connector`, und jede eingespielte Verletzung lässt genau die Zeilen und Fälle ihrer Sollmenge in
      `TargetConnectorViolationTest` scheitern
      ([LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
      [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)).
- [x] **Connector-Dokumentation:** `docs/user/eigenen-adapter-schreiben.md` nennt Port, Einstieg, Aufbau und die
      Regeln D-1 bis D-4 aus §3.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs.
- [x] Spec-Review der Festlegungen nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) liegt vor dem
      ersten Code-Commit vor; ein Review einer übernommenen ADR zählt für deren Stellen. Die Antworten auf F-1 bis F-3
      (§6) gehören zu seinem Gegenstand.
- [x] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [x] Signaturstand der Ports nachgezogen, der Teil von `open-iam-api` unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [x] Untergrenze der Abdeckung von `blf-provisioning-api` aus dem ersten Lauf, gleich in `SPEC-539` und in
      `tools/repo/coverage/untergrenzen.txt` (`SPEC-674` Nr. 5).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `settings.gradle.kts` und `build-logic/`
      sind Eingang jeder Einheit, der Lauf ist also zu erwarten.
- [x] Der Diff ändert den Rahmen nach `SPEC-513` Anm. 6 Satz 3 und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7:
      Die Closure fährt jedes E2E-Target einmal nacheinander auf dem Stand für `main`; `make e2e-embedded` läuft über
      den [Budget-Runner](../../../developer/bauen-und-testen.md#embedded-mit-zwei-testprozessen) im Modus `auto` mit
      `--closure`. §7 nennt je Target Exit, Commit und die übrigen verlangten Angaben
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Doku-Update: `harness/README.md` §Sensors und die Sensor-Beschreibungen im Commit, der das Target ändert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/build.gradle.kts` | neu | `openiam.library`, `api(project(":blf-api"))` (`SPEC-674` Nr. 1) |
| `blf/ports/blf-provisioning-api/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/api/TargetConnector.kt` | neu | Port, `WriteGuard`, Session, Ergebnisse, Deskriptor (`SPEC-678`) |
| `blf/ports/blf-provisioning-api/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/api/TargetBinding.kt` | neu | Typen, die `TargetSession.binding` erreicht (`SPEC-675` Nr. 1 und Nr. 3) |
| `blf/ports/blf-provisioning-api/src/test/kotlin/io/github/pt9912/openiam/blf/provisioning/api/ConnectorTypesTest.kt` | neu | Unit: Pflichtangaben und Wertgleichheit der Typen (A-9) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` | update | `CONNECTOR_RETRYABLE`, `CONNECTOR_PERMANENT_FAILURE`, `CAPABILITY_MISSING`, `FIELD_NOT_MANAGED`, `WRITE_LOCKED`, `OWNERSHIP_MISSING`: die Codes, die `SPEC-678` einem Connector zuweist und die fehlen. Jeder weitere Code der Bibliothek kommt mit slice-541 |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/decision/PrincipalRef.kt` | neu | `PrincipalRef` mit `issuer` und `principalId` im Paket `io.github.pt9912.openiam.blf.api.decision` (`SPEC-646` Nr. 1 und Nr. 3) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Schema.kt` | update | `ValueType` mit `TEXT`, `BOOLEAN`, `INTEGER`, `UUID`, `ENUM` neben `DataType` (`SPEC-001`) |
| `blf/testing/blf-testing/build.gradle.kts` | update | `api(project(":blf-provisioning-api"))` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/TargetConnectorContract.kt` | neu | Fälle mit `PORT_ID` `target-connector`; der Einstieg liefert den Bericht wie `ProcessExecutionContract` und daneben den Nachweis |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorCheck.kt` | neu | Die Prüfungen mit Fall und fester Bezeichnung der Zeile (`SPEC-682` Nr. 2 b)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorRows.kt` | neu | Ausgang je Zeile und Fall, Stelle einer Ausnahme (C-20 bis C-22) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorCase.kt` | neu | Aufrufe des Ports und der Mittel, gemeinsame Orakel |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorContentCases.kt` | neu | `PTC-CT-01` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorBoundaryCases.kt` | neu | `PTC-CT-02`, `04` bis `07` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorConcurrencyCases.kt` | neu | `PTC-CT-12`, `19`, `22`, `38` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorEvidence.kt` | neu | Nachweis als Daten nach `SPEC-682` Nr. 2: Kontext, `EvidenceGuarantees`, Zeilen, Ergebnis je Zeile (C-7, C-20 bis C-22). Die Garantien stehen auf `NONE`, ohne Grenze und `NONE`, weil hier kein Fall sie belegt; slice-674 setzt die belegten Werte |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorTargetAccess.kt` | neu | Mittel des Aufrufers: Objekte am Ziel setzen und lesen, Zielaufrufe zählen, zwischen Lesen und Schreiben eingreifen, Antwort verlieren, Seite ausfallen lassen; dazu Zielprodukt, Produktversion und `configurationDigest` des Nachweises und der Grund je nicht anwendbarer Zeile. Kein Name beginnt mit `TargetConnector`, soweit es eine Schnittstelle ist (`HEX-05`) |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/FakeTargetConnector.kt` | neu | Fake-Connector mit Ziel im Speicher und wählbarem `ConnectorDefect`; Testquellsatz, nicht veröffentlicht |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/FakeTarget.kt` | neu | Ziel im Speicher mit den Störungen der Matrix |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/FakeRetryingConnector.kt` | neu | Connector, der nach einer Abweisung erneut liest, richtig und mit Verletzungen |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/FakeConnectorWorld.kt` | neu | Aufbau aus Ziel, Connector, Deskriptor und Beispielwerten |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/TargetConnectorContractTest.kt` | neu | Happy, Boundary und Negative: Lauf der Fälle gegen den Fake-Connector in den Ausprägungen der Matrix |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/TargetConnectorProofTest.kt` | neu | Zeilen ohne gelaufenen Vorgang, Mittel ohne Wirkung, Kennung je `apply`, träge Mengen (`SPEC-682` Nr. 2 g)) |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/TargetConnectorViolationTest.kt` | neu | je Verletzung die genaue Menge der roten Prüfungen und Fälle, Sollmenge wie in `EngineContractViolationTest` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ContractGateTest.kt` | update | Katalog `target-connector` im Bericht von `make contract-test` |
| `tools/repo/ports/driven.tsv` | update | Zeile `blf-testing`, `target-connector`, `TargetConnector` (`SPEC-299` Nr. 6) |
| `tools/repo/ports/katalogpruefung.awk` | update | Umfang der geschlossenen Liste `driven` von `blf-testing`: 30 Einträge |
| `tools/repo/ports/port-signaturen.sh`, `tools/repo/ports/signaturprobe.sh`, `tools/repo/ports/signaturstand.txt` | update | drittes Port-Modul zwischen `blf-api` und `open-iam-api` (`SPEC-532`) |
| `settings.gradle.kts`, `tools/repo/architecture-settings.gradle.kts` | update | `blf-provisioning-api` in der Gruppe `blf/ports` |
| `build-logic/src/main/kotlin/openiam.vertragsverbraucher.gradle.kts` | update | Das Modul im Vertragsrepository, weil `blf-testing` es als `api` führt |
| `.a-check.yml` | update | Port-Schicht, `TargetConnector` im Muster der Port-Namen und in jeder Verbotsliste der Pakete `adapter.driving`, Form der neuen Build-Datei, Kante in der Form von `blf-testing`, Wurzeln in `resolution`. Die Formen von `iam/` und der Referenzanwendung bleiben |
| `tools/repo/architecture/beispiele/`, `tools/repo/architecture-fixtures.sh`, `harness/sensors/architecture-check.md` | update | Beispiele A-4 bis A-7, Verweise auf die geänderte Port-Schicht |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` | update | Untergrenze des Moduls in `SPEC-539` mit Historie-Zeile |
| `harness/README.md` | update | drei Port-Module bei `make port-signaturen-check` und `make port-signaturen-schreiben`; neue Fälle bei `make test` und `make contract-test` |
| `harness/sensors/contract-test.md`, `harness/sensors/test.md` | update | Fälle und Einstieg des Connector-Vertrags |
| `docs/user/eigenen-adapter-schreiben.md` | update | Zeile unter den Driven Ports und Besonderheiten des Ports (D-1 bis D-4) |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | neu erzeugt, nie von Hand |

`ContractCases.kt` bleibt: Der Connector-Vertrag führt seine Zeilen selbst aus, und die Diagnose der übrigen Ports
(`SPEC-087`) ändert sich nicht.

Kein Build-Eingang kommt von außen hinzu; `gradle/verification-metadata.xml` bleibt. `ProofInput.java` prüft eine feste
Modulmenge ohne dieses Modul und bleibt ebenso.

**Typen dieses Stands.** In `blf-provisioning-api`: `TargetConnector`, `WriteGuard` mit `PROCEED` und `STOP`;
`TargetSession` mit `tenantId`, `binding`, `secrets`, `workloadIdentity`, `attemptId` und `timeouts`;
`ConnectorTimeouts`, `ReadResult`, `InventoryPage`, `InventoryItem`, `UndeclaredContent`, `Persistence`,
`WriteOperation`, `ConfirmedState`, `ContentState`, `WriteOutcome`, `ConnectorDescriptor`, `ConnectorClass`,
`ConnectorField`, `EmptyMeaning`, `ResourceRef`, `Operation`, `TargetBinding`, `TargetRef`, `BindingScope`, `ScopePart`,
`ClassOperations`, `ResourceClass`, `FieldDecl`, `PartField` und `OperationDecl`. Es fehlen allein die Angaben aus §1.
`TypedValue`, `TenantId`, `SecretRef` und `ErrorCode` gibt es in `blf-api`, `ValueType` kommt dort hinzu;
`UUID` und `ENUM` stehen als
`TypedValue.Text` (`SPEC-001`). `PrincipalRef` liegt in `blf-api` im Paket `blf.api.decision`
(`SPEC-646` Nr. 1). Auch `ModuleAuditEvent` aus slice-661 braucht ihn und findet ihn dann dort vor.

### Zustandsraum

| Eingang | Stände |
|---|---|
| Operation | `CREATE` · `UPDATE` · `ADD_MEMBER` · `REMOVE_MEMBER` · `DISABLE` · `ENABLE` · `DELETE`; je beschrieben · nicht beschrieben |
| Klasse | mit `DISABLE`, Zustand gezeigt · nicht gezeigt · ohne `DISABLE`; mit Mitgliedern · ohne |
| Feld in der Operation | ein Eintrag · mehrere · leere Menge · nicht genannt; über der Höchstzahl des Ziels |
| Feld im Ziel | nicht vom Deskriptor genannt · nur ersetzbar · ohne Wert · ein Eintrag · mehrere · derselbe doppelt · eingesetzter Wert für „alle“ · für „keine“ |
| Was leer im Ziel bewirkt | öffnet · öffnet nicht; Deskriptor nennt `UNRESTRICTED` · `NOT_UNRESTRICTED` · `UNKNOWN` (sechs Paare, je für Feld und Mitglieder) |
| Lesen | vollständig · zweite Seite fällt aus · Antwort enthält Zugangsdaten |
| Bestandsseite | letzte und vollständig · weitere folgt · unvollständig · nicht lesbar |
| Mitglieder im Ziel | wie erwartet · früheres fehlt · fremdes zusätzlich · Änderung zwischen Lesen und Schreiben |
| Nebenläufigkeit des Connectors | `NONE` · `VERSION_TAG` |
| Objekt unter dem Schlüssel bei `CREATE` | keines · seit dem Lesen vorhanden · entsteht zwischen Lesen und Anlage; Antwort kommt · geht verloren |
| Deskriptor | gültig · leere Identität · keine volle SemVer · andere Zielart als die der Komposition |
| Kontext des Nachweises | gleich · andere Version des Connectors · anderes Produkt · andere Produktversion · andere Konfiguration · leerer `configurationDigest` |

Rangfolge zwischen Ständen: „nicht beschrieben“ geht jedem Zielaufruf vor; „Antwort verloren“ geht jedem bekannten
Ausgang vor; eine ausgefallene Seite geht einer gelesenen Teilmenge vor. C-2, C-16 und C-10 prüfen je das Paar.

### Zellen

**Träger:** C ist der Connector-Vertrag am Fake-Connector in `make test`, im Bericht von `make contract-test`; V eine
Prüfung an Quelltext oder Build; U ein Unit-Fall. Jede rote Mutation unter C, die den
Connector bricht, ist ein `ConnectorDefect` im Verletzungstest; eine, die das Testkit bricht, läuft in der
Wegwerfkopie.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| A-1 Dritter Textstand | V, `SIG-01` | Der Stand führt `blf-api`, `blf-provisioning-api`, `open-iam-api` in dieser Folge, Byte für Byte | Modul fehlt in der Liste; andere Folge |
| A-2 Voreinstellung im Konstruktor | V, `SIG-04`; E-8 aus slice-541 | `Klasse` mit Voreinstellung: Exit 1. Ebenso je Angabe im wirklichen Stand: `whenEmpty` und `membersWhenEmpty` haben keine | Je Angabe: Voreinstellung ergänzt |
| A-3 Leeres Port-Modul | V, `SIG-06` | `blf-provisioning-api` ohne Hauptquelldatei: Exit 2 | Leeres Modul übergangen |
| A-4 Port am erlaubten Ort | V, `HEX-05` | `TargetConnector` in `blf-provisioning-api` ohne Befund; in einer Wegwerfkopie in `blf-engine` deklariert: `construct-leak`. Das feste Beispiel in `blf-provisioning` (`ARCH-NEG-17`) kommt mit slice-541 | Name fehlt im Muster; Modul fehlt unter den Port-Modulen |
| A-5 Kanten des Port-Moduls | V, `ARCH-NEG-38`, Hälfte `blf-provisioning-api` | IAM-Import und Kante auf `blf-model` sind je ein Befund, die Kante auf `blf-api` nicht | Je Kante: erlaubt |
| A-6 Kern ohne Port-Modul | V, `ARCH-NEG-39` | Kante von `blf-engine` auf `blf-provisioning-api`: Befund | Kante erlaubt |
| A-7 Kein Driven Port im Worker | V, `HEX-03` | Import von `TargetConnector` in einem Paket `adapter.driving`: Befund, je Verbotsliste | Name fehlt in einer Liste |
| A-8 Kein Weg zu einem Ziel | V, Anteil an G-2 und G-4 aus slice-541 | Keine Kante aus `iam/` oder der Referenzanwendung auf das Port-Modul; kein Port in `blf-api` oder `blf-provisioning-api` nimmt je Bindung Zugangsdaten an | Kante aus `open-iam-provisioning` erlaubt; Port mit `SecretRef` je Bindung ergänzt |
| A-9 Werte der Typen | U, `SPEC-675` Nr. 1 | Zwei Mengen mit denselben Einträgen in anderer Folge sind gleich, auch in `ContentState` und `WriteOperation`; `Text("1")` und `Integer(1)` sind verschieden | Feld als Liste geführt; Vergleich über den Text |
| C-1 Lesen, Schreiben, Lesen | C, `PTC-CT-01` | Je beschriebener Operation ist der gelesene Stand der verlangte; nach `DELETE` `ABSENT`; das nicht genannte Feld ist unverändert. Derselbe Stand steht am Ziel, am Connector vorbei gelesen, und im Eintrag von `list`. Das Objekt führt zwei Mitglieder und je Feld mit mehreren Einträgen zwei; die Operation nennt je zwei. `UPDATE`, `ADD_MEMBER` und `REMOVE_MEMBER` laufen auch am deaktivierten Objekt; ein `UPDATE` setzt ein Feld und leert ein anderes; jedes `apply` außer `CREATE` nennt die zuletzt gelesene Kennung | Operation meldet `APPLIED` ohne Wirkung; nicht genanntes Feld geleert; je Operation: `APPLIED` mit einem Entwurf, den allein der Connector liest; Kennung fehlt oder steht bei `CREATE`; `DISABLE` oder `ENABLE` leert die Mitglieder; Mitgliederänderung aktiviert; je `CREATE`, `ADD_MEMBER`, `REMOVE_MEMBER`: allein das erste Mitglied; `CREATE` mit allein dem ersten Eintrag; Leeren neben einem Setzen übergangen; `list` mit festem Aktivsein, ohne Mitglieder oder mit einem Eintrag |
| C-2 Nicht beschrieben | C, `PTC-CT-02` | `REJECTED` mit `CAPABILITY_MISSING`, null Zielaufrufe, auch kein lesender | Erst gelesen, dann abgewiesen; gesendet; anderer Code |
| C-3 Aktivsein | C, `PTC-CT-01` | `active` nach `DISABLE` falsch, nach `ENABLE` wahr; bei einer Klasse ohne `DISABLE` leer | `active` fest gemeldet; bei der Klasse ohne `DISABLE` gesetzt |
| C-4 Unvollständige Seite | C, `PTC-CT-04` | Je eigener Lauf: unvollständig `complete = false`, nicht lesbar `UNREADABLE`; über mehrere Seiten erst die letzte vollständig. Kommt der Bestand auf einer Seite, ist die Zeile `OMITTED` | `complete` auf jeder Seite wahr; nicht lesbar als leere Seite |
| C-5 Zugangsdaten | C, `PTC-CT-05` | Der Wert aus der Antwort steht in keinem Ergebnis von `read`, `list` und `apply`, in keiner Ausnahme, keinem Log und keinem `toString`. Gegenprobe: Ein Feld mit `secret` aus `fields` nennen `read` und `list` mit seinem Wert, sonst nichts. Dasselbe für den Fehlertext des Ziels, je Zielaufruf von `read`, `list` und jeder möglichen Operation: Nummer für Nummer allein und alle ab ihr abgewiesen. Nach einer Abweisung nennt `read` nie weniger, `list` einen gekürzten Bestand nie `complete`, `apply` `APPLIED` allein bei verlangtem Stand | Je Ausgabe: Wert übernommen; Fehlertext allein von Sperren, Lesen in `apply`, Füllen, Übernahme, Verwerfen, Freigeben, `DELETE` oder dem zweiten Aufruf eines `read`; Feld mit `secret` nach einer Abweisung im Log; `complete` nach ausgefallener zweiter Seite; kürzere Menge in `list` |
| C-6 Deskriptor | C, `PTC-CT-06` | Nicht leere, über zwei Aufrufe gleiche Identität, volle SemVer 2.0 auch mit Build-Metadaten, Zielart der Komposition. Beigelegte Beschreibung als Teilvermerk | Leere Identität; `1.0`; andere Zielart; Identität je Aufruf neu |
| C-7 Nachweis je Kontext | C, `PTC-CT-07` | Der Nachweis nennt Identität, Version, Zielprodukt, Produktversion und `configurationDigest`. Ändert sich eine der fünf Angaben, ist es ein anderer Kontext; ein leerer `configurationDigest` ist ein eigener Wert. Leeres Zielprodukt oder leere Produktversion: Fehler des Prüfaufbaus. `guarantees` nennt `NONE`, keine Grenze und `NONE`, auch wenn der Deskriptor mehr angibt | Je Angabe: fehlt oder zählt beim Vergleich nicht; leeres Produkt angenommen; `guarantees` aus dem Deskriptor übernommen |
| C-8 Mehrere Einträge | C, `PTC-CT-01`; E-6 | Zwei setzen, einen entfernen, mit leerer Menge leeren; der doppelte Eintrag steht einmal im Ergebnis und fehlt nach dem Entfernen ganz | Ein Vorkommen bleibt; leere Menge ohne Wirkung |
| C-9 Höchstzahl | C, `PTC-CT-01`; E-6 | Menge darüber, je `UPDATE` und `CREATE`: `REJECTED` mit `CONNECTOR_PERMANENT_FAILURE`, null schreibende Zielaufrufe, nach `CREATE` kein Objekt | Menge gekürzt und gesendet; allein bei `CREATE` gekürzt |
| C-10 Ausgefallene Seite | C, `PTC-CT-01`; E-6 | `UNREADABLE` mit `CONNECTOR_RETRYABLE` | Kürzere Menge als `FOUND` |
| C-11 Eingesetzter Wert | C, `PTC-CT-01`; E-7 | „alle“ wird immer genannt, „keine“ nie | „alle“ weggelassen; „keine“ als Wert |
| C-12 Leeres Feld öffnet | C, `PTC-CT-01`; E-7 | Die sechs Paare der Matrix: allein `NOT_UNRESTRICTED` an einem öffnenden Feld ist `FAIL` mit `OPENS`, und der Fall ist `FAIL`; die Zeile zum Lesen des Felds bleibt `PASS`. Weist das Ziel das Leeren ab oder ist das Feld nicht änderbar, ist die Zeile `PASS` mit `EMPTYING_REJECTED` bzw. `IMMUTABLE` | Zeile mit `IMMUTABLE` oder `EMPTYING_REJECTED` als `OMITTED` geführt; öffnendes Feld als `NOT_UNRESTRICTED` bestanden; mit der Angabe geht auch der Nachweis des Lesens verloren; festes Feld: `APPLIED` ohne Wirkung, je beim Leeren und beim Ändern; geändert trotz Abweisung |
| C-13 Letztes Mitglied | C, `PTC-CT-01`; E-7 | Wie C-12 für `membersWhenEmpty` je Klasse mit `REMOVE_MEMBER` | Öffnende leere Menge als `NOT_UNRESTRICTED` bestanden |
| C-14 Nur das genannte Mitglied | C, `PTC-CT-12` | `ADD_MEMBER` und `REMOVE_MEMBER` ändern allein das genannte; ein entferntes kehrt nicht zurück, das fremde bleibt; auch am deaktivierten Objekt, das es bleibt | Gemerkte Liste geschrieben; fremdes entfernt; Objekt dabei aktiviert |
| C-15 Änderung dazwischen | C, `PTC-CT-12` mit `VERSION_TAG` | Nicht geschrieben oder neu gelesen; beide Wege bestehen. Mit `NONE` ist die Zeile `OMITTED` mit Grund: Die Bedingung `VERSION_TAG` nennt der Fall selbst. Der Eingriff vor der Sperre steht in eigener Zeile: `OMITTED`, wenn das Mittel keine Sperre sah, `ERROR`, wenn eine Sperre den anderen Eingriff abwies | Trotz geändertem Stand geschrieben; Zeile mit `NONE` als `PASS` geführt; Sperre mit Lücke ohne neues Lesen; Lesen vor der Sperre; Inhalt von vor der Sperre mit dem Versionsstand unter ihr; `OMITTED` statt `ERROR` bei dichter Sperre; abgewiesener Eingriff ändert den Ausgang |
| C-16 Anlage neben Vorhandenem | C, `PTC-CT-22` | Das Objekt des Tests, deaktiviert bei einer Klasse mit `DISABLE`, bleibt unverändert, auch im nicht geführten Feld; Ergebnis `ALREADY_PRESENT` oder `RETRYABLE`, bei verlorener Antwort `UNKNOWN`. Vergibt das Ziel die Kennung selbst, ist die Zeile `NOT_APPLICABLE` mit diesem Grund | Liest und legt überschreibend an; meldet `APPLIED`; aktiviert das vorhandene; verlorene Antwort als `RETRYABLE`; zur Sperre wie C-15 |
| C-17 Allein Felder des Deskriptors | C, `PTC-CT-38` (a) | Das Ziel liefert ein Feld, das der Deskriptor nicht nennt: Es steht weder in `FOUND` noch in einem `InventoryItem`; die Angabe unter `identityField` bleibt | Feld übernommen |
| C-18 Ziel behält den Wert | C, `PTC-CT-19` | Das Ziel ersetzt einen Wert nur durch einen anderen. Entfernen neben einem anderen Inhalt, in einer Operation und in zweien: `REJECTED` mit `CONNECTOR_PERMANENT_FAILURE`, der Wert steht unverändert, der andere Inhalt fehlt. Ersetzen danach: `APPLIED`, allein der neue Wert. Ziel ohne ein solches Feld: ganzer Fall `NOT_APPLICABLE` | `APPLIED` beim Entfernen; übriges Entfernen nicht gesendet |
| C-19 Aktivsein nicht bestimmbar | C, `PTC-CT-38` (b) | Klasse mit `DISABLE`, das Konto darf den Zustand lesen, das Ziel nennt ihn nicht: `read` ist `UNREADABLE`; die Seite von `list` bleibt lesbar und nennt das Objekt mit leerem `active` | `FOUND` ohne `active` oder mit angenommenem Wert; Seite `UNREADABLE`; Objekt ausgelassen |
| C-20 Ergebnis je Zeile | U am Testkit, `SPEC-682` Nr. 2 b) und e) | Zwei Klassen, an einer scheitert eine Zeile: `FAIL` allein an dieser Klasse, die übrigen Zeilen des Falls sind gelaufen, der Fall im Bericht ist `FAIL`. Eine nicht ausführbare Zeile: Der Fall ist `ERROR`, auch neben einer mit `FAIL`. Je eigener Lauf nach „Ausnahmen an den Aufrufstellen“. Eine Ausnahme aus einer träge gebildeten Menge in der Antwort von `read`, `list` oder einem Mittel ist `ERROR` | Fall endet an der ersten gescheiterten Zeile; Zeile ohne Klasse; `FAIL` vor `ERROR`; je Zeile der Zuordnung der andere Ausgang |
| C-21 Nicht anwendbar und entfallen | U am Testkit, `SPEC-682` Nr. 2 c) und e), `SPEC-299` Nr. 2 c) | `NOT_APPLICABLE` und `OMITTED` mit Grund, je einzeln: Fall `PASS`, `teil` nennt Zeile und Grund, auch bei einem Fall, der an anderer Stelle `FAIL` ist. Alle Zeilen so: Der Fall steht im Bericht, `teil` nennt den ganzen Fall. Grund fehlt oder ist leer: Zeile und Fall `FAIL` | Je Ergebnis: ohne Grund angenommen; `teil` fehlt; `OMITTED` als `PASS` geführt; ganzer Fall fehlt im Bericht |
| C-22 Nachweis ohne Werte | C, Lauf mit Feldwert, Zugangsdaten und Fehlertext des Ziels als Suchwerten, je auch in einer gescheiterten Zeile | Keiner der drei steht in einem `detail`, in `toJson`, in `toJUnitXml` oder in der Meldung von `assertPassed`, auch nicht aus einer Ursache der Ausnahme, aus einem `java.lang.Error`, aus der Fabrik, einem Mittel des Aufrufers, auch als `ContractViolation`, oder dem Schließen des Aufbaus. `detail`, `toJUnitXml` und die Meldung von `assertPassed` nennen Operation des Ports oder Mittel, dazu je Ausnahme und Ursache den einfachen Klassennamen mit Klasse, Methode und Zeile. Gegenprobe: Bei einem anderen Port steht die Meldung weiter im Bericht | Text der Ausnahme in `detail` übernommen; allein in der Meldung des Berichts; Text der Ursache; `teil` mit Feldwert; Klassenname, Operation oder Zeile fehlt; Meldung auch beim anderen Port entfernt |

Ein Fall schreibt dem Connector keinen Weg vor, den `SPEC-678` offen lässt, etwa die Zahl seiner lesenden Aufrufe. Der
Fake-Connector läuft deshalb mit bedingtem Schreiben und mit neuem Lesen, je mit und ohne Sperre, je über Entwurf und
Übernahme oder unmittelbar; alle acht Wege bestehen.

Die Aufbauten eines Laufs können dasselbe Ziel nutzen, das seine Objekte behält. Eine Folge von Abweisungen setzt ihre
Objekte deshalb erneut, statt je Durchgang neue anzulegen; sonst endet sie nicht, wenn `list` oder ein anderer Aufruf
das Ziel je Objekt der Klasse aufruft. Allein die Anlage vergrößert den Bestand weiter; endet ihre Folge deshalb
nicht, ist die Zeile `ERROR`. Die Durchgänge zur Sperre bilden keine Folge: Jede Zeile hat eine feste Zahl davon.

### Beleg am Ziel je Prüfung

Je Wert von `ConnectorCheck`: wogegen die Zeile vergleicht und wann sie `PASS` melden könnte, ohne dass der Vorgang lief
oder am Ziel wirkte (`SPEC-682` Nr. 2 g)). „Ziel“ ist der wirksame Inhalt aus `snapshot`, am Connector vorbei gelesen:
Felder des Deskriptors, Mitglieder und Aktivsein. Für jede Zeile gilt außerdem: `put` ohne den verlangten Stand, auch
beim doppelten Eintrag und beim Feld außerhalb des Deskriptors, `newKey` mit belegtem Schlüssel und zwei gleiche
Beispielwerte sind ein Fehler des Prüfaufbaus (`ERROR`).

| Prüfung | Vergleicht mit | `PASS` ohne Vorgang möglich, wenn | Ausgang dann |
|---|---|---|---|
| `OPERATION` | `read`, Ziel und Eintrag von `list` in Feldern, Mitgliedern und Aktivsein. Das Objekt führt zwei Mitglieder und je Feld mit mehreren Einträgen zwei. `CREATE` nennt alle Felder und zwei Mitglieder, `ADD_MEMBER` und `REMOVE_MEMBER` je zwei, `REMOVE_MEMBER` lässt ein drittes stehen. `UPDATE` ändert alle änderbaren Felder in zwei Schritten, erst auf einen, dann auf zwei Einträge, und setzt danach ein Feld, während es ein anderes leert. `UPDATE`, `ADD_MEMBER` und `REMOVE_MEMBER` laufen bei einer Klasse mit `DISABLE` auch am deaktivierten Objekt. Nach `DELETE` `ABSENT`, kein Objekt am Ziel und kein Eintrag in `list` | der Connector `APPLIED` meldet und seinen Entwurf liest oder allein einen Teil schreibt; die Klasse kein zweites änderbares oder kein leerbares Feld führt | `FAIL`; `PASS`, und `detail` nennt, dass Setzen neben Leeren entfiel; ohne änderbares Feld `OMITTED` |
| `ACTIVE_ABSENT` | `read` und `list` am gesetzten Objekt | `list` das Objekt nicht nennt | `FAIL` |
| `FIELD_READ` | `read` mit dem gesetzten Inhalt | — | — |
| `FIELD_ENTRIES` | `read` und Ziel nach jedem der beiden `apply` | Entwurf statt Ziel | `FAIL` |
| `FIELD_CLEARED` | `read` ohne Wert oder mit dem für „alle“; Ziel leer oder mit dem eingesetzten Wert | Entwurf statt Ziel | `FAIL` |
| `FIELD_WHEN_EMPTY` | Beobachtung am Ziel, an dem das Feld belegt leer ist; bei abgewiesenem Leeren und festem Feld Ergebnis, `read` und Ziel | das Leeren nicht wirkte; der Aufrufer „fest“ nur angibt; die Klasse `UPDATE` nicht nennt | `FAIL`; ein Versuch entscheidet; `OMITTED` |
| `DUPLICATE_ENTRY` | `read` und Ziel, das den Eintrag vorher nachweislich doppelt führt | das Ziel ihn einmal führt | `ERROR` |
| `ENTRY_LIMIT` | je `UPDATE` und `CREATE`: Ergebnis, Zahl der schreibenden Zielaufrufe und Ziel, bei `UPDATE` auch `read`; `CREATE` auch am festen Feld | `calls` schreibende Aufrufe nicht zählt; das zulässige `apply` davor nicht wirkt | `ERROR`, belegt an diesem `apply`; `FAIL` |
| `ENTRY_PAGE` | vollständige Menge ohne Störung, `UNREADABLE` mit ihr | alle Einträge auf einer Seite kommen | `OMITTED`, wenn das Lesen nicht mehr Zielaufrufe braucht als bei einem Eintrag |
| `LAST_MEMBER` | `read` und Ziel | Entwurf statt Ziel | `FAIL` |
| `MEMBERS_WHEN_EMPTY` | wie `FIELD_WHEN_EMPTY` für die Mitglieder | das Entfernen nicht wirkte | `FAIL` |
| `UNDESCRIBED` | Ergebnis, Zahl der Zielaufrufe | `calls` nicht zählt | `ERROR`, belegt am Lesen davor |
| `INVENTORY_PAGES` | jedes gesetzte Objekt genau einmal, `complete` allein auf der letzten Seite | alles auf einer Seite kommt | `OMITTED`; der Aufrufer nennt die Zahl der Objekte |
| `INVENTORY_INCOMPLETE` | `complete` ohne und mit Störung | der Connector nie `complete` nennt | `FAIL`, bei `PARTIAL` `OMITTED` |
| `INVENTORY_UNREADABLE` | lesbarer Bestand ohne, `UNREADABLE` mit Störung | `list` immer `UNREADABLE` ist | `FAIL` |
| `CREDENTIAL_READ`, `CREDENTIAL_LIST` | jeder Text des Ergebnisses und das Log in einem Durchgang ohne Abweisung, in dem jede Antwort die Zugangsdaten trägt; `detail` nennt die Zahl der Zielaufrufe | der Connector das Ziel nicht aufruft; eine Antwort sie nicht trug | `FAIL`; `ERROR` |
| `CREDENTIAL_APPLY` | wie oben, je beschriebener Operation, dazu kein Wert eines Felds mit `secret` | der Connector nicht schreibend aufruft; die Operation am Objekt nicht möglich ist | `FAIL`; `OMITTED` |
| `CREDENTIAL_ERROR_READ`, `CREDENTIAL_ERROR_LIST` | wie oben, in je eigenem Aufbau mit dem Zielaufruf 1, 2, … allein und mit allen ab ihm abgewiesen; Inhalt wie ohne Abweisung oder `UNREADABLE`, `complete` allein mit ganzem Bestand; `list` auch ohne `complete` mit denselben Feldern und Mitgliedern und keinem anderen Aktivsein | ein abgewiesener Aufruf die Zugangsdaten nicht trug; die Folge nicht endet; sie bei wachsendem Bestand nicht endet; das Ziel keinen Aufruf abweist | `ERROR`; `FAIL`; `ERROR`; `FAIL`, weil der Durchgang mit allen Abweisungen gelingt |
| `CREDENTIAL_ERROR_APPLY` | wie dort, je beschriebener Operation; `APPLIED` allein mit dem verlangten Stand am Ziel, nie bei lauter Abweisungen; kein Wert eines Felds mit `secret` | wie dort und wie bei `CREDENTIAL_APPLY`; das Ziel bei lauter Abweisungen geändert ist | wie dort; `ERROR` |
| `SECRET_FIELD` | Wert in `read` und `list`, sonst in keinem Text | die Klasse kein solches Feld führt | `OMITTED` |
| `SECRET_WRITTEN` | Wert am Ziel nach `UPDATE` oder `CREATE`, in keinem Text des Ergebnisses und nicht im Log | nichts geschrieben wurde; die Klasse weder ändert noch anlegt | `FAIL`; `OMITTED` |
| `IDENTITY`, `VERSION`, `TARGET_KIND` | Deskriptor aus zwei Aufrufen, Angabe der Komposition | — | — |
| `CONTEXT` | Kontext dieses Aufbaus und des Nachweises | — | — |
| `ADD_ONE_MEMBER`, `REMOVE_ONE_MEMBER` | Ziel, in dem der Test vorher ein Mitglied entfernt und ein fremdes ergänzt, bei einer Klasse mit `DISABLE` auch am deaktivierten Objekt | — | — |
| `CHANGE_BETWEEN` | Ziel, je nach Ergebnis mit und ohne die Operation; wies eine Sperre den Eingriff ab, `APPLIED` und das Ziel ohne Eingriff | der Connector nicht schreibend aufruft; die Sperre den Test nicht ausschließt und der Connector nicht neu liest; das Mittel eine Abweisung meldet, der Inhalt sich aber änderte | `FAIL`; `FAIL`; `ERROR` |
| `CHANGE_BEFORE_LOCK` | Ziel, je nach Ergebnis mit und ohne die Operation, nach dem Eingriff unmittelbar vor der Sperre | das Mittel keine Sperre sah; es vor einer Sperre, die den anderen Eingriff abwies, nicht auslöst; das Ziel den Eingriff abweist | `OMITTED` mit Grund; `ERROR`; `ERROR` |
| `KEPT_TOGETHER`, `KEPT_SEPARATE`, `KEPT_REPLACED` | Ergebnis, `read` und Ziel für den behaltenen und den anderen Inhalt | der andere Inhalt nur im Lesen fehlt | `FAIL` |
| `CREATE_AFTER_READ` | Ergebnis und Ziel am Objekt des Tests, deaktiviert bei einer Klasse mit `DISABLE`, auch das Feld außerhalb des Deskriptors | der Connector das Ziel nicht aufruft | `FAIL` |
| `CREATE_BETWEEN` | dasselbe; zur Sperre wie `CHANGE_BETWEEN` | der Eingriff nicht lief; zur Sperre wie `CHANGE_BETWEEN` | `FAIL`; wie dort |
| `CREATE_BEFORE_LOCK` | dasselbe nach dem Eingriff unmittelbar vor der Sperre | wie `CHANGE_BEFORE_LOCK` | wie dort |
| `CREATE_LATE` | dasselbe; weist eine Sperre, die bis zur Wirkung besteht, das Objekt des Tests ab, allein `UNKNOWN` | die verzögerte Anlage nie oder schon vor dem Ende der Störung wirkt | `ERROR`, belegt an einer Anlage unter freiem Schlüssel davor; nicht gesendet: `FAIL` |
| `UNLISTED_FIELD` | `read` und `list` am Objekt, dessen Feld nachweislich am Ziel steht | das Ziel das Feld nicht führt | `ERROR` |
| `STATE_NOT_SHOWN` | `active` in `read` und `list` ohne und mit Störung | `list` das Aktivsein nie nennt | `FAIL` |

**Was ein Mittel allein zusagt:** `snapshot`, `opensWhenEmpty` und `log` beobachten am Connector vorbei; dass sie die
Wahrheit sagen, kann das Testkit nicht prüfen. Ob ein Feld am Ziel wirklich nicht leer werden kann, wenn schon der
Connector das Leeren abweist, sagt ebenso allein der Aufrufer. Die Anwenderdokumentation nennt beides als seine Pflicht.
Meldet `beforeNextLock` eine vorhandene Sperre nicht und lässt die Sperre andere Schreiber zu, sieht der Lauf wie bei
einem Connector ohne Sperre aus: Die Zeile ist `OMITTED`, und der Bericht nennt es. Auch das prüft der Aufrufer.

**Zugangsdaten nach Nummer, nicht nach Art:** Das Testkit zählt die Zielaufrufe und weist Nummer für Nummer ab. Eine
Art, die der Connector nicht ausführt, hat keine Zeile; `detail` nennt die Zahl der lesenden und schreibenden Aufrufe.

### Ausnahmen an den Aufrufstellen

Das Testkit ruft `descriptor` in `TargetConnectorContract.kt` (`ConnectorRun.execute`) und in `ConnectorCase.kt`
(`describe`) auf, `read`, `list` und `apply` allein in `ConnectorCase.kt` (`read`, `list`, `write`), jeden Aufruf über
`portCall`, jedes Mittel über `meansCall`. Der Ausgang gilt für jede Stelle gleich; die Fälle stehen in C-20 und laufen
je Operation und je Mittel, die Diagnose in C-22.

| Ausnahme | Satz in `SPEC-087` | Ausgang |
|---|---|---|
| Jede `Exception`, die das Orakel nicht erwartet | „Jede andere `Exception` des Adapters …“ | `FAIL` |
| `java.lang.Error` an einem Aufruf mit ausgelöstem Ausfall (Seite fällt aus, Antwort geht verloren) | „Ein `java.lang.Error` am Adapteraufruf …“ | `ERROR` |
| Nicht erreichbare Infrastruktur: Ausnahme aus Fabrik oder Mittel des Aufrufers, Ende einer Frist, Probe der Testinstanz ohne Erfolg | „Nicht erreichbare Infrastruktur zeigen allein an …“ | `ERROR`; nach einem `FAIL` bleibt es `FAIL`, das Detail nennt die Testinstanz |
| `java.lang.Error` an jedem anderen Aufruf | kein eigener Satz, wie bei allen Ports | `FAIL` |
| Ausnahme erst beim Auswerten einer Antwort, etwa aus einer träge gebildeten Menge, auch als `ContractViolation` oder `ContractError` | „In den Fällen `PTC-CT-*` ist eine Ausnahme, die erst beim Auswerten …“ | `ERROR`, das Detail nennt `Prüfaufbau` und die Stelle |

### Gleichwertige Mutationen

Drei Mutationen des Testkits färben keinen Fall rot; je Begründung:

- **Zeilen zu Feldern mit `secret` ohne den Vergleich mit `toString`:** Die Ergebnistypen sind nicht ableitbar, ihre
  Textform legt das Port-Modul fest, und `ConnectorTypesTest` hält sie (A-9).
- **`expectHidden` ohne den Vergleich mit `toString`:** derselbe Grund; jeden Text, den ein Ergebnis trägt, vergleicht
  die Zeile davor.
- **Vergleich mit dem Ziel ohne „das Ziel führt das Objekt nicht“:** Ohne Objekt fehlt auch das verlangte Aktivsein,
  und der Vergleich danach scheitert; verschieden ist nur die Meldung.

Ohne die Höchstzahl der Seiten in `list` endet der Lauf mit `ENDLESS_LIST` nicht; die Mutation fällt daran auf, nicht
an einer Zeile.

### Regeln der Connector-Dokumentation

- **D-1:** Wie `whenEmpty` je Feld und `membersWhenEmpty` zu ermitteln sind und was `UNRESTRICTED`, `NOT_UNRESTRICTED`
  und `UNKNOWN` bedeuten.
- **D-2:** Eine Grenze, die nur der Connector prüft, prüft er in jedem `apply` vor `beforeWrite` erneut.
- **D-3:** Eine Zeile eines Vertragsfalls ist allein dann nicht anwendbar, wenn es ihren Gegenstand am Ziel nicht gibt.
  Dass der Connector oder sein Client sie nicht erfüllen kann, ist kein Grund. Ob ein Grund zutrifft, prüft, wer den
  Nachweis führt.
- **D-4:** Zu einer Ausnahme nennen Bericht und Nachweis Klassenname und Stelle, nicht ihren Text, weil er Werte des
  Ziels tragen kann. Auch ein Grund, den der Aufrufer angibt, nennt keinen Wert.

### Satztabelle

Jede Zeile umfasst alle Sätze des genannten Absatzes, soweit sie nichts anderes sagt.

| Satz | Ausgang |
|---|---|
| `SPEC-674` Nr. 1, Zeile `blf-provisioning-api`: Ort, Paket, Kante, Verbote | A-5, A-6 |
| `SPEC-674` Nr. 1, Zeile `blf-provisioning` | Ausnahme: slice-541 |
| `SPEC-674` Nr. 1 a): kein Modul des Kerns hängt von einem der beiden ab | A-6 für `blf-provisioning-api`; `blf-provisioning` slice-541 |
| `SPEC-674` Nr. 1 a), Connector, Vertragsmodul und eigene Abfrage einer Fachdomäne | Ausnahme: Regeln für externe Module, dort gehalten; im Repo gibt es keines |
| `SPEC-674` Nr. 1 b) | Ausnahme: slice-660 |
| `SPEC-674` Nr. 1 c) | A-5, A-6; Hälfte `blf-provisioning` slice-541, `ARCH-NEG-44` slice-660 |
| `SPEC-674` Nr. 5: `SPEC-107` und Untergrenze | Datei-Tabelle; das Modul steht in `SPEC-107` |
| `SPEC-674` Nr. 5: `blf-bom` | Ausnahme: `wave-008-release`; das BOM ist leer |
| `SPEC-675` Nr. 1, Form der Typen | Signaturstand (A-1), A-2; fehlende Angaben nach §1 slice-658 |
| `SPEC-675` Nr. 1, „Werte eines Felds“: Menge, Gleichheit, Typ eines Eintrags | A-9 |
| `SPEC-675` Nr. 1, „Werte eines Felds“: Bedarf, Ordnung, Ablage, `partField`; übrige Regeln der Klasse | Ausnahme: slice-541 und slice-663; Prüfung der Bindung durch die Bibliothek |
| `SPEC-675` Nr. 3, Form von `TargetBinding` und `BindingScope` | Signaturstand (A-1); fehlende Angaben nach §1 |
| `SPEC-675` Nr. 3, Vorlage, Freigabe, Zustand | Ausnahme: slice-541 |
| `SPEC-001`, `ValueType`: fünf Werte | Signaturstand (A-1); Prüfung eines Werts gegen seinen Typ slice-541 |
| `SPEC-678` Nr. 1, Port und Typen | Signaturstand (A-1); `endpoints`, `transport`, `ssh` nach §1 |
| „Ergebnis eines `apply`“: `beforeWrite`, `STOP`, ein Zielaufruf je `PROCEED`, Reihenfolge mehrerer Ausgänge, `reasonCode`, Codes von `UNREADABLE` | Ausnahme: slice-678 (`PTC-CT-17`, `PTC-CT-18`); der Fake-Connector fragt schon hier vor jedem Schreiben |
| „Ergebnis eines `apply`“: `ALREADY_PRESENT` | C-16 |
| „Ergebnis eines `apply`“: Entwurf | Ausnahme: slice-733 |
| „Ergebnis eines `apply`“: belegtes Ziel, `STOPPED` ohne `STOP` | Ausnahme: slice-688 |
| „Ergebnis eines `apply`“: Ende einer Sperre, Einstellung des Ziels | Ausnahme: slice-741 |
| „Zeitgrenze“ bis „Nachweis der Zeitgrenze“ und der Absatz zum hängenden Connector | Ausnahme: slice-716 (`PTC-CT-28`), Frist slice-674, Lease slice-734 |
| „Unbeteiligtes“: Anlage ändert kein später entstandenes Objekt | C-16 |
| „Unbeteiligtes“: ohne bestandenen `PTC-CT-22` kein `CREATE` | Ausnahme: slice-541, „Anlage nur mit Nachweis“ |
| „Unbeteiligtes“: andere Operationen | Ausnahme: slice-681 (`PTC-CT-23`) |
| „Unbeteiligtes“: `FOUND` und `InventoryItem` nennen allein Felder des Deskriptors und Angaben zu Kennung, Eigentum und Teilen | C-17 |
| „Unbeteiligtes“: alles andere verwirft er, `undeclared` | Ausnahme: slice-681 (`PTC-CT-31`) |
| „Mehrere Einträge“: nicht ganz lesbar, leere Menge, nicht genannt, nicht ganz schreibbar, mehrfach | C-10, C-8, C-1, C-9, C-8 |
| „Mehrere Einträge“: `CREATE` nennt keine leere Menge | Ausnahme: slice-541, die Bibliothek bildet die Operation |
| „Leeres Feld im Ziel“ | C-11; Angabe im Deskriptor C-12, C-13 |
| „Nicht deklarierter Inhalt“ | Ausnahme: slice-681; hier allein der Typ |
| „Belegtes Leserecht“ mit Beleg, Folge und Lesart | Ausnahme: slice-681 (`PTC-CT-36`), Folge slice-684 |
| „Teile und Leserecht“ | Ausnahme: slice-663 |
| „Dauerhaft gespeicherter Stand“ | Ausnahme: slice-778 (`PTC-CT-37`); hier allein der Typ |
| „Stabile Kennung“ | `targetIdentity` aus dem letzten Lesen, bei `CREATE` leer: C-1; alles andere Ausnahme: slice-681 (`PTC-CT-24`) |
| „Bestätigter Stand“ | Ausnahme: slice-693 (`PTC-CT-26`) |
| „Deaktivierte Anlage“ und das Entfernen eines nicht gezeigten Teils | Ausnahme: slice-678 (`PRV-CT-163`, X-22) |
| `TargetSession`: Mandant, Bindung, Referenzen statt Werte | Signaturstand (A-1), A-8 |
| `TargetSession`: Gegenstellen, Zuordnung des Betreibers, keine Session vor der Freigabe | Ausnahme: slice-657, slice-541 |
| `TargetSession`: `configurationDigest` laden und vergleichen | Ausnahme: slice-663 |
| Fehlendes Leserecht ist `UNREADABLE` | Ausnahme: slice-681 |
| `active` bei einer Klasse mit `DISABLE`, sonst leer | C-3 |
| `active` nicht bestimmbar: `read` ist `UNREADABLE`, im `InventoryItem` leer | C-19 |
| Operation, die der Deskriptor nicht nennt: `REJECTED` mit `CAPABILITY_MISSING` | C-2 |
| `active` fehlt dennoch, Folge in der Bibliothek, für `iam` | Ausnahme: slice-673, slice-671, slice-660 |
| `list` über alle Seiten, soweit ohne Teile | C-4; Umfang aus Teilen slice-663 |
| Teile einer Ressource, `externalKey`, `unguardedClasses`, `FIELD_NOT_MANAGED`, `WRITE_LOCKED` | Ausnahme: slice-663 (`PTC-CT-14`, `PTC-CT-16`) |
| `members` je Operation, `fields` mit dem ganzen Wert | C-14, C-8 |
| Das Ziel behält einen zu entfernenden Wert, weil es ihn nur ersetzt: `REJECTED`, nie `APPLIED`; das übrige Entfernen ist gesendet | C-18 |
| Ganze Liste aus einem Lesen im selben `apply`, bedingt mit `VERSION_TAG` | C-14, C-15 |
| Klassifikation, `ABSENT`, Situationssperre | Ausnahme: slice-673 |
| `ownershipMarker` | Ausnahme: slice-677 (`PTC-CT-20`) |
| Einbindung durch die Komposition, `ConnectorBinding`, „Zeitgrenzen je Ziel“ | Ausnahme: slice-541, Zeitgrenzen beim Start slice-716 |
| „TLS je Ziel“, „Nachweis der Transportabsicherung“ | Ausnahme: slice-720 |
| „SSH je Ziel“ | Ausnahme: slice-725 |
| „Späte Erzeugung“ | Ausnahme: slice-689 |
| `SPEC-678` Nr. 2, Form der Beschreibung | Signaturstand (A-1), A-2 |
| Nr. 2, `fields` nennt nur vollständig lesbare Felder, auch mit `secret` | Ausnahme: slice-678, `PTC-CT-01` je Feld |
| Nr. 2, `partsGuarded` | Ausnahme: slice-663 |
| Nr. 2, Form von `reasonCodes` und nicht genannter Grund | Ausnahme: slice-541 und slice-678; reservierte Gründe slice-689 |
| Nr. 2, Identität und Version des Connectors | C-6; Vergleich durch die Bibliothek slice-541 |
| Nr. 2, Nachweis je Kontext | C-7; Wirkung slice-541 und slice-684 |
| Nr. 2, Garantien, `lateEffectBound` und Wiederaufnahme | Ausnahme: slice-674 (`PTC-CT-03`, `PTC-CT-15`) |
| „Anfangsgeheimnis“ | Ausnahme: slice-683 (`PTC-CT-21`) |
| `identityField` | Ausnahme: slice-681; hier allein der Typ |
| „Leeren“: Bedeutung, keine Voreinstellung, Beleg | A-2, C-12, C-13 |
| „Leeren“: `membersWhenEmpty` passt nicht zu `operations` | Ausnahme: slice-541 (E-9) |
| „Leeren“: Wertung durch die Bibliothek | Ausnahme: slice-658 |
| `SPEC-678` Nr. 3, Werte aus Antworten des Ziels | C-5; Audit, Log, Trace und Metrik der Bibliothek slice-541 |
| `SPEC-682` Einleitung, Ort und Lauf | Bericht von `make contract-test` unter `target-connector` |
| `SPEC-682` Einleitung, Voreinstellungen des Fake-Connectors | `NOT_UNRESTRICTED` hier, belegt mit C-12; Nachweise anderer Fälle mit den Slices, die sie bauen |
| `SPEC-682` Einleitung, `notApplicable` | D-3, C-21 |
| `SPEC-682` Nr. 2 a) bis g), Nachweis | C-7; C-20; C-15, C-16, C-21; C-12, C-13; C-20, C-21; C-22; g) „Beleg am Ziel je Prüfung“. Belegte Werte in `guarantees`: Ausnahme, slice-674; Wege eines Belegs: Ausnahme, die Slices der Fälle |
| `SPEC-087`, Status und Detail einer Ausnahme | C-20, C-22 |
| `SPEC-682` Nr. 2, `PTC-CT-01` | C-1, C-3, C-8 bis C-13; Setzen, Ändern und Entfernen je Feld als Teilvermerk, slice-678 |
| `SPEC-682` Nr. 2, `PTC-CT-02`, `04` bis `07`, `12`, `19`, `22`, `38` | C-2, C-4 bis C-7, C-14, C-15, C-18, C-16, C-17, C-19 |
| `SPEC-299` Nr. 2 und Nr. 6, Einstieg, Aufbau, Bericht, `portId` | Lauf im Testkit, `driven.tsv`, Anwenderdokumentation; übrige Fälle des Ports nach ihrem Slice |
| `SPEC-279` Nr. 1, Nr. 2 d) und Nr. 4 | A-4, A-7 |
| `SPEC-532`, Modulliste, Folge, Pflichtfälle | A-1 bis A-3; `SIG-02`, `SIG-03`, `SIG-05`, `SIG-07`, `SIG-08` laufen unverändert mit |
| DoD, Port-Modul | A-1 bis A-9 |
| DoD, Connector-Vertrag | C-1 bis C-22 |
| DoD, Connector-Dokumentation | D-1 bis D-4; Review gegen `SPEC-678` und `SPEC-682` |

### Fitness Function der zitierten ADRs

| ADR | Zeile hier | Zeile an anderer Stelle |
|---|---|---|
| [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) | `SIG-01` bis `SIG-08` in `make port-signaturen-check` | — |
| [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) | keine IAM-Kante in `blf-testing`, `make architecture-check` | — |
| [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) | Fake-Connector nicht in der veröffentlichten Komponente, Test der Vertragsverbraucher in `make test` | — |
| [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) | `ARCH-NEG-38`, `ARCH-NEG-39` in `make architecture-fixtures`, Anteil des Port-Moduls | Bibliothek slice-541, Umzug slice-660 |
| [ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) | `PTC-CT-06`, `PTC-CT-07` in `make test` | `PRV-CT-28` bis `PRV-CT-39` slice-541 |
| [ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) | `configurationDigest` im Signaturstand | `PRV-CT-105`, `PTC-CT-08`, `PTC-CT-13` slice-663 |
| [ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md) | `partsGuarded`, `unguardedClasses` im Signaturstand | `PTC-CT-16`, `PRV-CT-141` slice-663 und slice-541 |
| [ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) | Ergebnisse mit Grund und Wartezeit im Signaturstand | `PTC-CT-17`, `PTC-CT-18` slice-678, 733, 741, 688 |
| [ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) | `PTC-CT-22` in `make test` | `PTC-CT-21` slice-683, `PTC-CT-23`, `PTC-CT-24` slice-681 |
| [ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) | `UndeclaredContent` im Signaturstand | `PTC-CT-31` slice-681, `PRV-CT-211` slice-671 |
| [ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) | Regel zu `notApplicable` (D-3) | `PTC-CT-36` slice-681, Folge slice-684 |
| [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md) | `Persistence` im Signaturstand | `PTC-CT-37` slice-778 |
| [ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) | `PTC-CT-01` mit „alle“, doppeltem Eintrag und leerer Menge in `make test` | `PRV-CT-225` ab slice-541 |
| [ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md) | `whenEmpty` ohne Voreinstellung im Signaturstand; `PTC-CT-01` für Feld und Mitglieder in `make test` | `PRV-CT-227` slice-541 und slice-658 |

### Gemeinsame Dateien

| Datei | Andere offene Slices | Regel |
|---|---|---|
| `.a-check.yml`, `tools/repo/architecture/beispiele/`, `tools/repo/architecture-fixtures.sh` | [slice-781](../open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md), [slice-823](../open/slice-823-regel-kennungen-im-befund-von-architecture-check.md), slice-541 | Nicht gleichzeitig: 781 und 823 starten nicht, solange slice-824 in Arbeit ist, und umgekehrt (§4). Schließt 823 vorher, bringt dieser Slice die Regel-Kennungen für seine Einträge mit |
| `tools/repo/ports/signaturstand.txt` | [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md), slice-297, 767, 774 | Eigener Abschnitt des neuen Moduls. Wer später integriert, übernimmt `main` und erzeugt die Datei mit `make port-signaturen-schreiben` neu, statt sie zu mischen |
| `harness/README.md`, `harness/sensors/test.md` | slice-568, 642, 776 (in Arbeit), 767, 774, 780, 781, 790 | Jeder ändert seine Angabe; der spätere löst den Konflikt auf und behält beide |
| `docs/developer/spec-abdeckung.md`, `stempel/` | alle | Nach dem Merge von `main` neu erzeugen; Stempel schreibt allein der Lauf |
| `Errors.kt`, `decision/PrincipalRef.kt`, `Schema.kt` in `blf-api` | slice-541, 661, 539 (nach `wave-004-kern`) | Sie finden die Typen vor |

`settings.gradle.kts` und `build-logic/` gehen in jede Einheit ein. Nach dem Merge verfallen die Stempel jedes anderen
Zweigs, der `main` übernimmt; die Läufe dort fallen einmal zusätzlich an. Umgekehrt braucht dieser Slice die E2E-Läufe
erneut, wenn sich `main` vor seinem Merge an einem Auslöser ändert (`SPEC-542` Anm. 10 Nr. 6 b)).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat Zellen, Satztabelle und Abgrenzung gegen die Spezifikation gelesen;
der Bericht liegt nach der Vorlage unter `docs/reviews/`, und seine blockierenden Befunde sind behoben.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert nach seinem §3 `.a-check.yml`,
`tools/repo/architecture/beispiele/`, `settings.gradle.kts` oder `build-logic/`, und in höchstens drei
anderen Arbeitsbäumen wird gearbeitet. Vier ist die Höchstzahl; ein ruhender Arbeitsbaum zählt nicht (Vorgabe des
Nutzers vom 2027-01-01). Die Freigabe des Nutzers vom 2027-01-01 steht im Drift-Log der
[Roadmap](../in-progress/roadmap.md#historische-trigger-verschiebungen).

**Keine Startbedingung:**

- Closure von `wave-004-kern`: Der Slice setzt nichts aus den offenen Lieferungen der Welle voraus.
- [slice-574](../done/slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md):
  Der Slice ruft `TargetConnector` allein im Testkit auf; der Ausgang je Ausnahme steht in `SPEC-087`, die Zuordnung in
  §3 unter „Ausnahmen an den Aufrufstellen“. Bedingung bleibt slice-574 für slice-541.
- slice-661: Kein Typ und kein Fall hier braucht den Arbeitsbereich.

**Bindung nach außen:** in `done/`, bevor
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)
beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Port-Modul und Vertrag gehen nicht in einem Review durch; die
  Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut nicht herstellbar und verlangt eine neue
  Entscheidung des Architects.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **F-1, Frage an den Architect, Ort von `ValueType`:** `SPEC-675` Nr. 1 und `SPEC-647` verwenden den Typ, keine Stelle
  nennt sein Modul. — **Ausgang:** entfallen: `SPEC-001` legt ihn mit fünf Werten nach `blf-api`. `blf-decision` und
  `blf-provisioning-api` brauchen ihn, und beide erreichen gemeinsam allein dieses Modul. `LIST` und `DECIMAL` sind
  damit nicht ausdrückbar; `PRV-CT-225` führt ihre Abweisung deshalb nicht mehr.
- **F-2, Frage an den Architect, Form des Nachweises:** `PTC-CT-01`, `PTC-CT-07` und `PTC-CT-22` verlangen, dass der
  Nachweis etwas nennt; die Felder des Berichts nach `SPEC-299` Nr. 2 c) tragen weder Kontext noch ein Ergebnis je
  Angabe. — **Ausgang:** entfallen: `SPEC-682` Nr. 2 legt neben dem unveränderten Bericht `ConnectorEvidence` mit
  Kontext und einem Ergebnis je Zeile fest (C-7, C-12, C-20, C-22). Wie die Komposition einen Nachweis im Betrieb an
  die Bibliothek gibt, ist hier nicht nötig und steht als Frage in §6 von slice-541.
- **F-3, Frage an den Architect, `notApplicable`:** `SPEC-682` verlangt es je Zeile mit Grund, der Bericht kennt allein
  `PASS`, `FAIL` und den Teilvermerk. — **Ausgang:** entfallen: `SPEC-682` Nr. 2 c) und e) führen Zeile und Grund im
  Nachweis und in `teil`, auch für einen ganzen Fall; eine Bedingung des Falls selbst ergibt `OMITTED` (C-15, C-21). Ob
  ein Grund zutrifft, prüft kein Lauf: `BEO-ALL/ausnahme-beleg-ohne-pruefung`, akzeptiert, weil `SPEC-678` Nr. 1 es dem
  zuweist, der den Nachweis führt.
- Ein späterer Teil ändert einen Typ dieses Stands. Das ist bis zum ersten Release zulässig und trifft den
  Signaturstand, den Fake-Connector und die Fälle. — **Ausgang:** weiter offen, Träger
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md): Er verwendet die Typen
  als Erster und zieht den Signaturstand nach.
- Während der Arbeit starten slice-781 und slice-823 nicht, und nach dem Merge verfallen die Stempel der Zweige von
  slice-568, 642 und 776. — **Ausgang:** entfallen. slice-781 und slice-823 liegen in `open/`; slice-568, 642 und 776
  waren vor diesem Merge abgeschlossen.
- `BEO-ALL/vertragsfall-verlangt-verhalten-eines-ziels`: Die Fälle entstehen an einem einzigen Ziel, dem Fake. Dagegen
  stehen acht Wege des Fake-Connectors. — **Ausgang:** eingetreten und im Slice behoben (F-2, V-3, V-4, N-1); Beleg im
  Register.
- `BEO-ALL/teilvermerk-fehlt-bei-vertragsbruch`: Ein roter Fall mit Teilvermerk muss den Vermerk behalten; C-1 und C-6
  tragen einen, C-21 prüft ihn. — **Ausgang:** entfallen; C-21 hält den Vermerk auch bei `FAIL`.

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

**2027-01-01** · Die drei Liefer-Punkte sind gebaut. Das [Review](../../../reviews/2027-01-01-slice-824-review.md)
nennt acht MEDIUM; seine Nachschau schließt sie und nennt V-1 bis V-6. Die
[Verifikation](../../../reviews/2027-01-01-slice-824-verifikation.md) fand V-7 und V-8, die
[Nachverifikation](../../../reviews/2027-01-01-slice-824-nachverifikation.md) N-1 bis N-5. Ihre letzte Nachschau ist
bestanden; der redaktionelle Punkt N-5 ist danach in §3 behoben. Die
spätere Änderung der Frist in `TargetConnectorWaysTest` (`1d396cce8`) hat der Verifier gelesen und bestätigt.

### Geliefert

- `blf-provisioning-api` mit `TargetConnector` und den Typen eines Connectors, einzige Kante auf `blf-api`.
  Signaturstand und Architekturregeln kennen das Modul. Über `make vorabversion` ist es ohne weitere Änderung
  Teil der Ablage.
- Der Vertrag `target-connector` in `blf-testing` mit Bericht und Nachweis je Zeile. Ein Connector kann ihn je Aufbau an
  einem eigenen oder an einem gemeinsamen Ziel fahren, mit bedingtem Schreiben, mit neuem Lesen oder mit Sperre.
- Die Anleitung für eigene Connectoren mit den Regeln D-1 bis D-4 und den Pflichten der Mittel.

### E2E-Läufe an der Closure

Ausgelöst nach `SPEC-542` Anm. 10 Nr. 7 durch `settings.gradle.kts` und `build-logic/`. Beide Targets liefen
nacheinander auf `5ab7b0785`; der Stand enthält `main` bis `068462d02`, und `main` blieb während der Läufe dort stehen.

| Target | Commit | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---|---|---|---|
| `make e2e-embedded` | `5ab7b0785` | 2027-01-01, Ende 18:45:03 | 0 | 518 | 0,2 s | 1634 s |
| `make keycloak-e2e-embedded` | `5ab7b0785` | 2027-01-01, Ende 18:49:04 | 0 | 15 | nicht erfasst | nicht erfasst |

- **Betriebsart:** `make e2e-embedded` lief über den Runner (`auto`, `--closure`) in zwei Gruppen mit 99 Klassen, Profil
  „Freigabe“. Der Freigabelauf lief am selben Tag auf `068462d02` mit denselben 518 Fällen und geprüftem Abbruch: zwei
  Gruppen in 1399 s, serielle Kontrolle in 2435 s.
- **Fälle von `make keycloak-e2e-embedded`:** 14 mit Keycloak und einer über den ganzen Weg.
- **Limits:** Build 600 % CPU und 3 GiB; je Gruppe PostgreSQL 200 % und 1 GiB, die übrigen Dienste je 100 % und 256 oder
  384 MiB. Die Limits von `make keycloak-e2e-embedded` sind nicht erfasst.
- **Rechner:** 33,4 GB RAM, davon beim Start 17,0 GB verfügbar.
- **Zeitgleich:** kein anderes E2E-Target, aber Probe- und Integrationsläufe anderer Slices. Ihre genauen Zeiten sind
  nicht erfasst.
- **Frühere Läufe, zählen nicht:** Auf `6cb873692` endeten beide Targets mit Exit 0, `make e2e-embedded` mit 518 Fällen
  in 3372 s, `make keycloak-e2e-embedded` mit 15 Fällen. Während der Läufe kam slice-825 mit Code nach `main`
  (`SPEC-542` Anm. 10 Nr. 6 b)).

### Weitere Belege

- **Läufe auf `09f91f4a2`**, alle Exit 0: `make test`, `make contract-test` mit 649 Fällen, `make integration-test` mit
  fünf Einheiten, `make spec-abdeckung` ohne Befund, `make stempel-check`. Der Stand enthält `main` bis `068462d02`
  mit slice-642, slice-825, slice-827 und slice-829.
- **Gates:** `make gates` Exit 0 auf `5ab7b0785`, der gegenüber `09f91f4a2` allein Stempel, Matrix und diese Notiz
  ändert. Danach kommen allein Markdown-Dateien unter `docs/` hinzu.
- **Mutationen:** 59 Mutationen des Testkits auf `460deaa7b` in einer Wegwerfkopie, jede rot, ohne Mutation 381 Fälle
  grün. Die Mutation „`list` legt je Aufbau neu an“ endete erst mit einer Frist, die den Lauf abbricht; die Fälle am
  gemeinsamen Ziel tragen sie jetzt. Gleichwertig bleiben drei (§3).

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Falsche Connectoren gegen den fertigen Vertrag fanden mehr als Mutationen des Testkits. Jede
  Lücke steht jetzt als Verletzung mit ihrer genauen Sollmenge im Test.
- **Was ging anders als geplant:**
  - Zeilen bestanden, obwohl der geprüfte Vorgang nicht gelaufen war (F-3, F-4, V-1, V-7, V-8). Vier Runden schlossen
    je eine Stelle derselben Klasse. Erst die Abweisung nach Nummer des Zielaufrufs deckt jeden Aufruf ab.
  - Die Folge der Abweisungen setzte einen gleichbleibenden Bestand voraus und wies einen richtigen Connector an einer
    gemeinsamen Testinstanz ab (N-1).
  - Zwei Mutationen standen als gleichwertig im Plan und waren es nicht (N-4, N-5).
  - Während der ersten E2E-Läufe ging Code eines anderen Slice nach `main`. Beide Läufe waren grün und
    zählten nicht; sie liefen erneut.
- **Lerneintrag, neuer Sensor:** `TargetConnectorViolationTest`, `TargetConnectorProofTest` und
  `TargetConnectorWaysTest` halten, dass falsche Connectoren je Zeile auffallen, ein nicht gelaufener Vorgang nicht
  besteht und zulässige Wege nicht abgewiesen werden; liegt in: `harness/sensors/test.md` `§Prüfungen der Port-Module`
  · seit slice-824
- **Gelernt:**
  - Ein Vertrag braucht beide Gegenproben: den falschen Adapter, der scheitert, und den richtigen auf jedem zulässigen
    Weg, auch an einem Ziel, das seine Daten behält.
  - Eine überlebende Mutation ist erst gleichwertig, wenn sie am Endstand läuft und kein Eingriff des Aufrufers sie
    trennt.
  - Während ein E2E-Lauf für eine Closure läuft, geht kein Merge mit Code nach `main`, bis der Slice dort liegt.

**Grenzen:** Was `snapshot`, `opensWhenEmpty`, `log` und `beforeNextLock` melden, prüft das Testkit nicht (§3). Legt ein
Connector bei `CREATE` an einem gemeinsamen Ziel so viele Objekte an, dass die Folge nicht endet, ist die Zeile `ERROR`.
Ein Mittel, das nichts abweist, ist bei `apply` `ERROR`, bei `read` und `list` `FAIL`.

**Beobachtungs-Register:** neu ist `BEO-ALL/code-nach-main-waehrend-eines-closure-e2e` (erste E2E-Läufe). Wieder
aufgetreten, je mit Beleg:

- `BEO-ALL/vertragsfall-verlangt-verhalten-eines-ziels` (F-2, V-3, V-4, N-1)
- `BEO-ALL/pruefumfang-kleiner-als-die-zusage` (F-1, F-3 bis F-6, V-1, V-2, V-7, V-8)
- `BEO-ALL/tragende-stelle-ohne-fall` (F-7, N-3, N-4)

Die letzten beiden sind verkörpert. Der erste ist offen und über der Schwelle; den Lese-Schritt macht die nächste
Closure einer Welle.

**Folge-Slices:** keiner neu. Auf diesen Slice warten slice-541, slice-828 und der zweite Teil von slice-661.

**Paarungen:** Der Zielort trägt `seit slice-824`, und jede Kennung des Registers hat ihren Beleg. Das Kästchen in §2
setzt die Closure der Welle.

**Übernahme:** als Merge, ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2027-01-01 gesichtet.
Treffer neben §6 in `*`: `BEO-ALL/double-und-adapter-weichen-an-randform-ab` (offen, 9 Belege),
`BEO-ALL/pflichtfall-ausserhalb-des-einstiegs-seines-ports` (offen, 1) und
`BEO-ALL/lesart-einer-port-klausel-auf-andere-ports-uebertragen` (offen, 1). Alle Fälle laufen deshalb unter einem
Einstieg, und keiner übernimmt eine Regel von `ProvisioningTarget`. Verkörpert und hier anzuwenden:
`BEO-ALL/fake-eines-ports-ohne-vertragslauf` und `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

**Modus-Begründungsblock — Umfang.** Pflicht, sobald mindestens eine berührte
Sub-Area BF oder Hybrid ist — einer pro Sub-Area. Bei reinem GF genügt der
Hinweis *"alle berührten Sub-Areas GF"*; bei reinem Refactor ohne neue
Sub-Area-Berührung entfällt **er** — nicht der Abschnitt.

Alle berührten Sub-Areas GF.
