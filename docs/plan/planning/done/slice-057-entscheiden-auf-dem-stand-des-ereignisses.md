# Slice slice-057: Instanzgrundlage für die Entscheidung auf dem Stand des Ereignisses

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Scope);
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0021](../../adr/0021-workflow-engine.md).

**Berührte Spec-Stellen:** `SPEC-124` · `SPEC-454` Nr. 11 · `SPEC-462` Nr. 2 · `SPEC-386` Nr. 6 · `SPEC-465` Nr. 1
und Nr. 4 · `SPEC-429` Nr. 6 · `ARC-004`

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-057`

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Die Bedrohung zu `SEC-53` und `THR-046` an der Grenze `ARC-004` mit `ARC-087` steht im Wortlaut in
[slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md), der sie mit
[slice-544](../open/slice-544-wegwechsel-mit-rueckwechselgrenze.md) und
[slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md) mindert. Dieser Slice legt die Grundlage, auf
der die Wahl entscheidet; er mindert die Bedrohung nicht selbst.

**Ziel:** Die Prozessinstanz führt die Ereignisgrundlage nach `SPEC-124` und
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1 als eigene Felder, ihre Anlage ist
über `start_key` nach `SPEC-454` Nr. 11 eindeutig, mit Upgrade der bestehenden Zeilen, und jeder Vorgang, der die
Instanz ändert, liest sie unter `EXCLUSIVE`
([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-15).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Standwahl ohne Eigenänderungen: O auf der Ereignisversion, N am gesperrten Stand, Wahl, `prepare` und `apply`, die
  Folgeinstanz, `processSelection` im Audit und `processBasis` im Trace, `PROVENANCE_MISSING`, die Sperrfolge zu R-16
  und das Beispiel mit `OWN_ADVANTAGE_REJECTED` —
  [slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md).
  Dieser Slice führt `followUpOf` und `processBasis` als Felder; befüllt werden sie erst mit der Standwahl.
- Wegwechsel mit Rückwechselgrenze und K-1 — [slice-544](../open/slice-544-wegwechsel-mit-rueckwechselgrenze.md).
  Dieser Slice führt `pathChanges` und `branchReturns`; fortgeschrieben werden sie erst mit dem Wegwechsel.
- Eigenänderungen mit Positionsbelegen, K-2 und Eigenwirkung —
  [slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md), nach dem Objektbefehl aus
  [slice-528](../open/slice-528-objektbefehle-eines-prozesses-anbinden.md).
- Der Ausdruck `result` — [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md).
- Objekte, die eine Regel über Relationen liest, und andere Auslöser als `ObjectChanged.v2` —
  [slice-061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md); bei anderen Auslösern bleibt
  `triggerObjectVersion` ohne Wert.
- Anlage der Instanzen über einen Vertrag für alle Schreiber — [ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5,
  `slice-071`.
- Ablage und Lesen der Versionsherkunft liefert
  [Slice 295](../done/slice-295-herkunft-von-objektversionen-bewahren.md); dieser Slice liest sie nicht.
- Die eigenständig lieferbare Katalogprüfung der Rückkehrbereiche trägt
  [Slice 313](../done/slice-313-rueckkehrbereiche-bei-der-paketzulassung-pruefen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Felder der Instanz in `make test`.** `ProcessInstance`, das Schema `blf-process.yaml` und der Datensatz nach
      `SPEC-454` Nr. 11 führen `triggerObjectVersion`, `triggerCauses`, `pathChanges`, `branchReturns`, `followUpOf`
      und `results[].processBasis` (`SPEC-124`). Die gewöhnliche Anlage aus `ObjectChanged.v2` bindet `aggregateVersion`
      und die ursprünglichen Urheber an die Triggerkennung; `pathChanges` beginnt bei 0, `branchReturns` ist leer,
      `followUpOf` fehlt. Die Grundlage bleibt nach jedem Schritt und nach einem Wiederanlauf erhalten, eine
      Bestandsinstanz ohne Wegwechselzahl liest sich als 0, und kein Prozessadapter liefert oder setzt die Felder.
- [x] **`start_key` mit Upgrade.** Der Kern bildet `start_key` nach `SPEC-454` Nr. 11 in kanonischer JSON-Textform,
      `(tenant_id, start_key)` ist eindeutig, und ein doppelt zugestelltes Ereignis legt keine zweite gewöhnliche
      Instanz an. Ein Migrationspaar nach dem Muster von `process-waiting-upgrade` bindet bestehende Zeilen an ihre
      gewöhnlichen Schlüssel, ersetzt die Eindeutigkeit über `definition_id` und `trigger_event_id` und ergänzt keine
      unbelegte Ereignisversion und keine Urheber. `make integration-test-blf-persistence-postgresql` belegt den alten
      gewöhnlichen Schlüssel, die Koexistenz beider Anlagearten für dieselbe Triggerkennung und die wiederholte
      Einfügung derselben Folgeanlage.
- [x] **Instanzlesezugriff unter `EXCLUSIVE`.** Die reguläre Lease-Übernahme und der Abschluss nach ausgeschöpften
      Versuchen in `claimOne` lesen die Instanz mit `lock` `EXCLUSIVE` in der Reihenfolge nach `SPEC-386` Nr. 6, wie
      der Wartezweig ([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-15). Je Weg wird ein
      Fall rot, wenn die Sperre fehlt.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor dem ersten Code-Commit jeden Satz von `SPEC-124` zu den genannten Feldern und von
      `SPEC-454` Nr. 11 zu Sperre, `start_key` und Upgrade mit Fall, Probe mit Träger oder Ausnahme mit Grund; Sätze,
      die erst die Standwahl, der Wegwechsel oder die Eigenänderungen ausführen, nennen slice-543, slice-544 oder
      slice-545 als Träger.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nach Nr. 1
      einmal, nacheinander, auf dem Stand, der nach `main` geht; Exit und Commit in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update:
      [`docs/referenzanwendung/registry-text-upgrade.md`](../../../referenzanwendung/registry-text-upgrade.md) nennt das
      Upgrade der Startschlüssel, `harness/sensors/integration-test.md` das neue Migrationspaar.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessInstances.kt` | update | Felder nach `SPEC-124` lesen und schreiben, `start_key` bilden |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | `accept` bindet `triggerObjectVersion` und `triggerCauses`; `claimOne`, `finishExpiredLease` und `enqueueCancellation` lesen unter `EXCLUSIVE` in der Folge nach `SPEC-386` Nr. 6 (R-15) |
| `blf/core/blf-process/src/main/resources/META-INF/open-iam/schema/blf-process.yaml` | update | Spalten nach `SPEC-454` Nr. 11, Eindeutigkeit über `(tenant_id, start_key)` |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/` (neues Migrationspaar neben `process-waiting-upgrade`, `referenzschema` neu geschrieben mit `make integration-ddl-schreiben-blf-persistence-postgresql`) | neu / update | Upgrade der Bestandszeilen |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/DdlFixtureQuellen.kt` | update | Quelle des neuen Ausgangsschemas |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresRecordMigrationIntegrationTest.kt` | update | alter Schlüssel, Koexistenz beider Anlagearten, wiederholte Folgeanlage (`SPEC-454` Nr. 11) |
| `ProcessKernelGrundlageTest` unter `blf/core/blf-process/src/test/` | neu | Felder, Doppelzustellung, Grundlage über Schritt und neue Übernahme, Sperrfolge und Vergleich des gesperrten Stands je Weg (Matrix unten); eigener Speicher mit Sperrjournal, `ProcessKernelTest` bleibt unverändert |
| `docs/referenzanwendung/registry-text-upgrade.md`, `harness/sensors/integration-test.md` | update | Upgrade und Migrationspaar |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/EventTrigger.kt` | update | `aggregateVersion` aus dem Umschlag von `ObjectChanged.v2` lesen |
| Nachschritt `postgresql-process-start-key.sql` unter `META-INF/open-iam/` des Adapters `blf-persistence-postgresql` | neu | bindet Bestandszeilen ohne `start_key` an ihren gewöhnlichen Schlüssel, nach dem Hinweg in derselben Transaktion |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/upgrade-vorher/module/` | neu | Ausgangsmodul `process-start-key-upgrade-before` (Prozesstabellen vor diesem Slice); das Paar `process-waiting-upgrade` endet dort statt im aktuellen Modul und bleibt byte-gleich |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/referenzschema/module/blf-process.yaml` | update | Kopie der Modulressource |
| `ProcessInstancesTest` unter `blf/core/blf-process/src/test/` | neu | Lesen und Schreiben der Felder, Bestandszeile, `start_key` |
| `EventTriggerTest`, `Events.kt` unter `blf/core/blf-process/src/test/` | update | Ereignisversion aus `aggregateVersion`, Gegenfälle fehlend, 0, negativ, keine Ganzzahl; `Events` nimmt Version und Urheber als Parameter |
| `ProcessInstanceQueriesTest` unter `blf/testing/blf-testing/src/test/` | update | kopierte Instanzzeilen bekommen ihren eigenen gewöhnlichen Startschlüssel |
| Umschläge von `ObjectChanged.v2` in Testquellen, die den Prozesskern erreichen (`ProcessWorld`, Broker-Fälle in `blf-testing`, Durchstiche unter `referenzanwendung/src/durchstich/`) | update | tragen `aggregateVersion` ab 1, weil der Kern sie als Pflichtfeld liest; welche, sagt der erste `make test` nach der strengen Lesung |
| `UnreadableEvent` unter `blf/domain/blf-model/src/main/` | neu | Ausnahme für nicht lesbaren Ereignisinhalt, gemeinsam für `blf-process` und `blf-engine` |
| `EventTrigger.kt` (Prüfung je gelesenem Feld), `BrokerMessageIntake.kt` unter `blf/core/blf-engine/src/main/` | update | nicht lesbarer Inhalt am Prozesskern als `unreadable` abgewiesen (Nachschau N-2) |
| `BrokerIntakeBinding.kt` unter `blf/core/blf-engine/src/main/` | update | KDoc von `BrokerRoleHandler.receive` nennt `UnreadableEvent` (Nachschau N-2) |
| `CalculationEvent.kt` unter `blf/core/blf-engine/src/main/`, `CalculationEventTest` | update | `change` außerhalb des Katalogs als `unreadable` wie am Prozesskern (Verifikation V-3) |
| `PostgresRecordMigrationIntegrationTest` unter `blf-persistence-postgresql/src/integration/` | update | Fall des Startschlüssels trägt seine Kennung (Verifikation V-1) |
| `BrokerMessageIntakeTest` oder eigener Fall unter `blf/testing/blf-testing/src/test/` | update / neu | Brokerweg der Rolle `process` mit `ProcessKernel`: Abweisung, Zähler, keine Instanz |
| `ProzessTest` unter `referenzanwendung/src/durchstich/` | update | `processEvent` trägt `aggregateVersion` (Nachschau N-1) |
| `NeutralesUpgradeIntegrationTest` unter `blf-persistence-postgresql/src/integration/` | update | beide Paare nacheinander mit Nachschritt, beide Anlagearten nebeneinander |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/berechnungsstand-vorher/` | update | neu geschrieben, weil es das aktuelle Prozessmodul einschließt |
| [slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md) §1 und §2, [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | update | Rest der Instanzsperre mit Wortlaut beim Träger; R-15 löst sich mit diesem Slice auf, der Rest steht bei slice-543 |

### Abgleich und Satztabelle zu Teil a) (2026-12-17, Implementer)

Gemessen am Stand `9c1e9aa58`. Gelesen wurden SPEC-124, SPEC-454 Nr. 11, SPEC-386 Nr. 6, SPEC-456 Nr. 5 a)
(`ProcessDecisionBasis`), SPEC-462 Nr. 2, SPEC-465 Nr. 4 und
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-15. Kein Feld braucht eine Änderung an
`blf-api`: `ProcessInstance` liegt in `blf-process`, die Rückführung „zu groß“ aus §4 greift nicht.

| Satz | Fall, Probe oder Träger |
|---|---|
| SPEC-124: Felder `triggerObjectVersion?`, `triggerCauses?`, `pathChanges?`, `branchReturns[]`, `followUpOf?`, `results[].processBasis?` | Fall `ProcessInstancesTest` (Lesen und Schreiben jedes Felds, `processBasis` nach SPEC-456 Nr. 5 a)) |
| SPEC-124: Anlage aus `ObjectChanged.v2` bindet `aggregateVersion` und die ursprünglichen Urheber | Fall in `ProcessKernelGrundlageTest`; Gegenfall (Review F-7): Anlage aus `RoleAssignmentChanged.v1` ohne `trigger_causes` und `trigger_object_version` |
| SPEC-124: Diese Grundlage bleibt nach jedem Schritt erhalten | Fall in `ProcessKernelGrundlageTest`: Schritt und Verbrauch eines vorgemerkten Ereignisses (`causes` wächst, `triggerCauses` bleibt) |
| SPEC-124: `pathChanges` beginnt bei 0, `branchReturns` leer bis zum ersten Rückwechsel | Fall bei der Anlage; Fortschreibung slice-544 |
| SPEC-124: Beide Felder entstehen allein im Kern | Probe: `ProcessExecutionRef` und `ProcessAdvance` tragen keines der Felder (`make port-signaturen-check`); Fortschreibung slice-544 |
| SPEC-124: Bestandsinstanz ohne Wegwechselzahl gilt als 0 | Fall `ProcessInstancesTest` (Zeile ohne `path_changes`) |
| SPEC-124: Nach einem Absturz Fortsetzung mit Wegwechselzahl und Rückwechselgrenze | Fall in `ProcessKernelGrundlageTest`: abgelaufene Lease, neue Übernahme, Felder unverändert |
| SPEC-124: Gewöhnliche Anlage je `(definitionId, triggerEventId)` eindeutig, Doppelzustellung ohne zweite Instanz | Fall in `ProcessKernelGrundlageTest`; PostgreSQL im Integrationsfall |
| SPEC-124: Folgeinstanzen, `followUpOf`, Bezug nach SPEC-401 Nr. 4 f); fehlende Grundlage nach Nr. 4 g); `processBasis` befüllt | slice-543 |
| SPEC-454 Nr. 11: Spalten `trigger_object_version`, `trigger_causes`, `path_changes`, `branch_returns`, `follow_up_of` | Schema `blf-process.yaml`, Fall in `ProcessKernelGrundlageTest` gegen die Zeile, PostgreSQL im Katalogvergleich |
| SPEC-454 Nr. 11: Wer die Instanz ändert, liest sie unter `EXCLUSIVE` in der Reihenfolge nach SPEC-386 Nr. 6 | `claimOne` in allen drei Wegen, `finishExpiredLease` und `enqueueCancellation` (R-15): Matrix „Sperrfolge je Weg“ unten. Rest siehe unten |
| SPEC-454 Nr. 11: `start_key` als kanonisches JSON-Array, `ordinary` und `followUp` | Fall `ProcessInstancesTest` (beide Formen); Anlage `followUp` slice-543 |
| SPEC-454 Nr. 11: `(tenant_id, start_key)` eindeutig | Schema; Integrationsfall: wiederholte Einfügung derselben Folgeanlage und desselben gewöhnlichen Schlüssels mit `23505` |
| SPEC-454 Nr. 11: Upgrade bindet Bestandszeilen an gewöhnliche Schlüssel und ersetzt die Eindeutigkeit vor der Folgeanlage | Integrationsfall: Bestandszeile nach Hinweg und Nachschritt mit `["ordinary",definitionId,triggerEventId]`, Katalog gleich `referenzschema` |
| SPEC-454 Nr. 11: Upgrade ergänzt keine unbelegte Ereignisversion und keine Urheber | Integrationsfall: `trigger_object_version`, `trigger_causes` bleiben SQL-NULL |
| SPEC-454 Nr. 11: Koexistenz beider Anlagearten für dieselbe Triggerkennung | Integrationsfall |

**Lesart zum Weg des Upgrades** (SPEC-454 Nr. 11 nennt Pflicht und Weg der Bindung nicht): `start_key` ist im
neutralen Schema eine optionale Spalte, weil der erzeugte Hinweg sie an einer gefüllten Tabelle ergänzt. Jede Anlage
durch den Kern schreibt sie. Den Bestand bindet der Nachschritt des Adapters in derselben Transaktion, nach dem Muster
des Vorschritts `postgresql-record-types.sql`; ohne Nachschritt bliebe eine Bestandszeile ohne Schlüssel und die
gewöhnliche Eindeutigkeit für sie offen.

**Ereignisversion, streng gelesen** (Review F-2, Nachschau N-2): `aggregateVersion` ist nach SPEC-465 Nr. 1 eine
Ganzzahl ab 1 und Pflicht. Der Kern liest sie aus dem Umschlag von `ObjectChanged.v2`. Bei anderen Typen liest er sie
nicht, `triggerObjectVersion` und `triggerCauses` fehlen dort. Testumschläge, die den Kern erreichen, tragen das Feld,
auch die unter `src/durchstich/` (`ProzessTest`, `ProzessArbeitsTest`); die Quellen der E2E kompilieren in
`make test` mit.

**Nicht lesbarer Inhalt am Prozesskern** (Nachschau N-2): SPEC-429 Nr. 6 nennt für eine nicht lesbare Nachricht die
endgültige Abweisung mit `ACKNOWLEDGE`, gezählt in `blf.events.rejected` mit `unreadable`; die Rolle `recalculation`
hält das über `CalculationEvent.read`. Für die Rolle `process` gilt dasselbe, die Spezifikation bleibt unverändert.
`EventTrigger.read` prüft jedes Feld, das der Kern liest, und wirft bei einem fehlenden oder ungültigen
`UnreadableEvent`: Inhalt kein UTF-8-JSON-Objekt, `correlationId` kein Text, `payload` kein Objekt; bei
`ObjectChanged.v2` `aggregateId` keine UUID, `aggregateVersion` keine Ganzzahl ab 1, `typeId` kein Text, `change`
nicht `CREATED`, `UPDATED` oder `DELETED`; bei `RoleAssignmentChanged.v1` `identityId` keine UUID; bei
`RelationChanged.v2` `change` nicht `CREATED` oder `DELETED`. `UnreadableEvent` liegt in `blf-model`, das
`blf-process` und `blf-engine` beide einbinden, und ist eine `IllegalArgumentException`. `BrokerMessageIntake` weist
sie aus dem Handler einer Kernrolle als `unreadable` ab: Rollback der Empfangstransaktion, `ACKNOWLEDGE`, Zähler. Der
direkte Aufruf `processes.start` aus der Transaktion des Schreibers bricht weiter mit der Ausnahme ab; dort gibt es
keine Nachricht zu quittieren.

| Zelle | Erwartung (Spec-Stelle) | Fall | Mutation, die ihn rot macht |
|---|---|---|---|
| Inhalt kein JSON-Objekt | `UnreadableEvent` (SPEC-429 Nr. 6) | `EventTriggerTest`, parametrisiert je Feld | Prüfung entfernt |
| `correlationId` fehlt oder kein Text | dto. (SPEC-465 Nr. 1) | dto. | Prüfung entfernt |
| `payload` fehlt oder kein Objekt | dto. (SPEC-465 Nr. 1) | dto. | Prüfung entfernt |
| `aggregateId` keine UUID | dto. (SPEC-465 Nr. 4) | dto. | Prüfung entfernt |
| `aggregateVersion` fehlt, 0, −1, Text, Bruch | dto. (SPEC-465 Nr. 1) | dto. | Prüfung entfernt, Grenze entfernt |
| `typeId` fehlt oder kein Text | dto. (SPEC-465 Nr. 4) | dto. | Prüfung entfernt |
| `change` außerhalb der Menge des Typs | dto. (SPEC-465 Nr. 4) | dto., `ObjectChanged.v2` und `RelationChanged.v2` | Prüfung entfernt |
| `identityId` keine UUID | dto. (SPEC-465 Nr. 4) | dto. | Prüfung entfernt |
| Brokerweg der Rolle `process` | `ACKNOWLEDGE`, `blf.events.rejected` mit `unreadable`, keine Instanz (SPEC-429 Nr. 6) | Fall in `blf-testing` am `MessageIntakePort` mit `ProcessKernel` und einer Outbox-Zeile ohne `aggregateVersion` | Abweisung im Eingang entfernt (dann `RETRY`) |
| `aggregateId` in Großschreibung | dto. (SPEC-465 Nr. 4, gleich `CalculationEvent`) | dto. | Vergleich ohne Groß- und Kleinschreibung |
| `identityId` in Großschreibung | dto. (SPEC-465 Nr. 4) | dto. | dto. |
| `change` außerhalb des Katalogs bei der Rolle `recalculation` | `unreadable` (SPEC-429 Nr. 6, SPEC-421) | `CalculationEventTest` mit Grund je Zelle, `ObjectChanged.v2` und `RelationChanged.v2` | Grund `EVENT_MESSAGE_MISMATCH` |

**Abgleich der Prüfungen beider Rollen** (Verifikation V-3, Klasse „Fehlerweg am Eingang uneinheitlich“): Je Feld,
das der Prozesskern liest, gegen `CalculationEvent.read` am Stand `4d322b927`.

| Feld | Rolle `recalculation` | Rolle `process` | Ausgleich |
|---|---|---|---|
| Inhalt UTF-8-JSON-Objekt | `unreadable` | `unreadable` | gleich |
| `payload` Objekt | `unreadable` | `unreadable` | gleich |
| `aggregateId` UUID | `unreadable`, Schreibweise genau die kanonische | `unreadable`, Großschreibung angenommen | Prozesskern liest wie `CalculationEvent` |
| `aggregateVersion` Ganzzahl ab 1 | `unreadable` | `unreadable` | gleich |
| `typeId` Text | `unreadable`; bei `DELETED` liest sie es nicht und quittiert ohne Wirkung | `unreadable` | gleich, wo beide lesen |
| `change` außerhalb des Katalogs nach SPEC-465 Nr. 4 | `EVENT_MESSAGE_MISMATCH` | `unreadable` | `CalculationEvent` liest wie der Prozesskern: SPEC-402 Nr. 3 h) nennt für `EVENT_MESSAGE_MISMATCH` den abweichenden Prüfwert, ein Wert außerhalb des Katalogs ist nicht lesbar |
| `correlationId`, `identityId` | liest sie nicht | `unreadable` | keine gemeinsame Prüfung |

Die Rolle `recalculation` prüft darüber hinaus `eventId`, `tenantId` und `type` im Inhalt gegen die Nachricht und bei
`RelationChanged.v2` `relationId` und `version` gegen den Umschlag (`EVENT_MESSAGE_MISMATCH`); der Prozesskern liest
diese Felder nicht aus dem Inhalt.

**Kennung des Wiederübernahmefalls** (Verifikation V-5): Der Fall in `ProcessKernelGrundlageTest` belegt, dass die
gespeicherte Grundlage Schritt und neue Übernahme übersteht, und trägt allein `SPEC-124`; die Form nach SPEC-456
Nr. 5 a) belegt `ProcessInstancesTest`.

### Sperrfolge je Weg (Review F-1, F-8)

Folge nach SPEC-386 Nr. 6: Rechtezähler, Mandantensatz, Schlüssel der `commandId`, Prozessinstanzen aufsteigend nach
`instanceId`, Kettenkopf des Audits. `finishExpiredLease` liest die Instanz zuerst ohne Sperre, entfernt die
Befehlsschlüssel, sperrt dann `EXCLUSIVE` und vergleicht den gesperrten Stand mit dem gelesenen; eine Abweichung ist
`CONFLICT` mit Wiederholung. Das Journal des Testspeichers führt `SHARED`/`ADVANCE` (Zähler), `tenant`, `commands`
(`removeByCaller` und `lookup` des Ledgers), `instance` (`get` mit `EXCLUSIVE`) und `audit`.

| Weg | erwartete Folge | Fall in `ProcessKernelGrundlageTest` | Mutation, die ihn rot macht |
|---|---|---|---|
| `claimOne` regulär | `SHARED`, `tenant`, `instance` | reguläre Übernahme | Sperre auf `NONE` |
| `claimOne` erschöpft | `SHARED`, `tenant`, `commands`, `instance` | Übernahme einer erschöpften Instanz | `clearCommands` nach `claimOne` |
| `claimOne` Warteschritt | `SHARED`, `tenant`, `instance` | Übernahme eines Warteschritts | Sperre auf `NONE` |
| `claimDue` mit zwei Instanzen | Instanzsperren aufsteigend nach `instanceId` | zwei Instanzen, Speicher liefert absteigend | Sortierung entfernt |
| `finishExpiredLease` | `SHARED`, `tenant`, `commands`, `instance`, `audit` nach der abgewiesenen Übernahme | erschöpfte Instanz mit abgelaufener Lease | `clearCommands` nach der Sperre |
| `advance` erschöpft | `SHARED`, `tenant`, `commands`, `instance` | `advance` einer erschöpften Instanz | `clearCommands` nach `claimOne` |
| `enqueueCancellation` | `instance` | Vormerkung des Abbruchs | Sperre auf `NONE` |
| Vergleich regulär | gesperrter Stand mit erschöpften Versuchen: Wiederholung endet `FAILED` | nebenläufige Änderung an der Sperre | Vergleich entfernt |
| Vergleich erschöpft | gesperrter Stand mit Versuchen unter der Grenze: Wiederholung übernimmt | nebenläufige Änderung an der Sperre | Vergleich entfernt |
| Vergleich `finishExpiredLease` | gesperrter Stand mit verlängerter Lease: kein `FAILED` | nebenläufige Änderung an der Sperre | Vergleich entfernt |

Die nebenläufige Änderung schreibt der Testspeicher beim ersten `get` mit `EXCLUSIVE` in den Stand, auf den ein
Rollback zurücksetzt; sie trifft Felder außerhalb des Compare-and-Set (`step_attempts`, `lease_until`), sodass allein
der Vergleich sie erkennt.

**Nachgezogen im Lauf:** `ProcessInstanceQueriesTest` (blf-testing) kopiert eine Instanzzeile mit neuer
Triggerkennung und gibt der Kopie ihren eigenen gewöhnlichen Startschlüssel; `Events.kt` nimmt Ereignisversion und
Urheber als Parameter; `EventTriggerTest` und `NeutralesUpgradeIntegrationTest` tragen je einen neuen Fall. Die Fälle
am Kern stehen in `ProcessKernelGrundlageTest` mit eigenem Speicher samt Sperrjournal, weil `ProcessKernelTest` sonst
die Klassenlänge `MAX_LINES_PER_CLASS` überschreitet.

**Rest zu „Wer die Instanz ändert, liest sie unter `EXCLUSIVE`“:** `enqueueCancellation` sperrt in diesem Slice; es
nimmt allein die Instanz, und die Folge davor bestimmt der Aufrufer. Die Schrittausführung (`held` vor `applyStep`
und `fail`) und die Aufrufe des Prozess-Adapters (`ProcessDispatch`) schreiben weiter per Compare-and-Set ohne
vorherige Sperre. Im Schritt sperren Befehle Objektzeilen, die nach SPEC-386 Nr. 6 vor den Prozessinstanzen stehen;
eine frühe Instanzsperre verletzte diese Folge. Träger mit Wortlaut in §1 und §2:
[slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md), das die Objektsperre vor der Wahl setzt.
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) vermerkt R-15 als mit diesem Slice
aufgelöst und den Rest bei slice-543.

### Startabgleich vor dem Code (2026-12-17, Implementer)

Gemessen am Stand `9b2431cf8` gegen Spezifikation und Lastenheft 0.105.1. Gelesen wurden SPEC-401 Nr. 3 und Nr. 4,
SPEC-457 Nr. 1 und Nr. 5, SPEC-462, SPEC-124, SPEC-454 Nr. 11, SPEC-123 (`processSelection`),
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), der
[Review-Bericht vom 2026-12-09](../../../reviews/2026-12-09-slice-057-code.md), die Zeilen R-15, R-16 und R-23 von
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) sowie
[Slice 528](../open/slice-528-objektbefehle-eines-prozesses-anbinden.md) und
[Slice 312](../open/slice-312-produktive-prozessausdruecke-anbinden.md).

Was der Plan als vorhanden annimmt, im Code aber fehlt:

1. **Prozessschreibung von Attributen.** `CREATE_OBJECT` und `UPDATE_OBJECT` haben keinen Handler, und
   `RulePackage.commandStep` weist sie mit den Deklarationen der Komposition ab. Ohne sie gibt es keine Eigenänderung
   eines Prozesses an einer Attributposition des auslösenden Objekts. `ProcessWriteProvenance` hat damit keinen
   Erzeuger. Die Gegenfälle K-2 und Eigenwirkung aus Liefer-Punkt 1 und die Prozessbelege der eigenen Mutation sind ohne
   Objektbefehl nicht aufbaubar. Den Objektbefehl trägt
   [Slice 528](../open/slice-528-objektbefehle-eines-prozesses-anbinden.md) in `open/`. Dessen erster Liefer-Punkt ist
   eine offene Entscheidung des Architects, darunter d): ob ein Attribut von `properties` ein eigenes Feld nach
   SPEC-401 Nr. 4 und in `fieldDependencies` nach SPEC-457 Nr. 5 ist. Die Kandidatenauswertung dieses Slice hängt an
   genau dieser Antwort.
2. **Felder der Instanz und Startschlüssel.** `ProcessInstance` führt weder `triggerObjectVersion`, `triggerCauses`,
   `pathChanges`, `branchReturns`, `followUpOf` noch `results[].processBasis` (SPEC-124). `start_key` und das Upgrade
   der bestehenden Zeilen nach SPEC-454 Nr. 11 fehlen. Die Eindeutigkeit folgt heute allein aus der `instanceId`, die
   `ProcessKernel.accept` aus Mandant, Definition und Ereigniskennung bildet. Das ist ein eigener
   Lieferwert mit PostgreSQL-Nachweis. §3 nannte ihn nicht.
3. **Audit und Trace.** `processSelection` am Audit-Ereignis (SPEC-123) und `processBasis` im Decision Trace
   (SPEC-456 Nr. 5) fehlen im Code. Beide berühren die kanonische Form der Audit-Kette.
4. **Ausdruck `result`.** `Evaluator` wertet `{ "op": "result" }` nicht aus (Träger
   [Slice 312](../open/slice-312-produktive-prozessausdruecke-anbinden.md)); `resultSteps` in `CandidateDependencies`
   bleibt bis dahin leer.

**Halt vor dem Code.** Punkt 1 erfüllt die Rückführung `in-progress` → `open` aus §4 („lässt einen für die Auswahl
erforderlichen Beleg offen“): Der Positionsbeleg der Eigenwirkung entsteht erst mit dem Objektbefehl. Punkt 2 erfüllt
die Rückführung `in-progress` → `next` („ein zusätzlicher erforderlicher Portvertrag braucht einen eigenen
Lieferwert“). Der Lauf schreibt keinen Code und legt dem Planner die Zerlegung vor. Vorschlag, je Teil einzeln
lieferbar:

- a) Instanzgrundlage: Felder nach SPEC-124, `start_key` mit Upgrade nach SPEC-454 Nr. 11 und der Instanzlesezugriff
  unter `EXCLUSIVE` zu CO-008 R-15. Sofort baubar.
- b) Standwahl ohne Eigenänderungen nach a): O auf der Ereignisversion, N am gesperrten Stand, Wahl,
  `prepare`/`apply` der gebundenen Handler, Folgeinstanz, `processSelection`, Fehlerweg bei fehlender Herkunft, die
  Sperrfolge zu CO-008 R-16 und das Beispiel aus §1. Baubar, weil ohne Objektbefehl kein Prozess eine Attributposition
  des auslösenden Objekts schreibt.
- c) Wegwechsel mit Rückwechselgrenze und K-1 nach dem konsumierten Warteereignis, nach b).
- d) Eigenänderungen mit Feld- und Wegbelegen, K-2 und Eigenwirkung, nach Slice 528.

Die DoD bleibt bis zur Entscheidung des Planners unverändert; kein Liefer-Punkt ist gebaut.

- **Planänderung 2026-12-17** (Planner): Zerlegung nach dem Startabgleich, Rückführung „zu groß“. Dieser Slice behält
  Teil a) und bleibt in `in-progress/`; §1, §2, §3 (Tabelle oben), §4, §5 und §6 sind darauf zurückgezogen. Teil b)
  trägt [slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md), Teil c)
  [slice-544](../open/slice-544-wegwechsel-mit-rueckwechselgrenze.md), Teil d)
  [slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md), alle in `open/`. Die Kandidatenauswertung,
  der Vertrag nach `SPEC-457` Nr. 5 und die JVM-kompatible Bindung an `StepInputs` gehen an slice-543. Audit und Trace
  (`processSelection`, `processBasis`) entstehen in slice-543 und werden in slice-544 (Wegwechsel) und slice-545
  (ergänzte Ereignisgrundlage) fortgeschrieben; der Ausdruck `result` bleibt bei slice-312. Kein Fall entfällt oder
  zieht um: Der Slice hat noch keinen Code.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation nach
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) ist nachgezogen (`SPEC-124`,
`SPEC-454` Nr. 11). Eingetreten; der Slice liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein Feld nach `SPEC-124` lässt sich nicht führen, ohne einen Port in `blf-api` zu
  ändern; dieser Teil geht an slice-543.
- `in-progress` → `open` (blockiert): Der Datensatz nach `SPEC-446` Nr. 5 kann die Eindeutigkeit über `start_key`
  nicht ausdrücken; dann entscheidet der Architect vor dem Code.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der exklusive Lesezugriff bei der Lease-Übernahme erzeugt Konflikte zwischen parallelen Workern unter Last —
  **Ausgang: entfallen.** Ein Wert ist nicht gemessen; die Bedingung kann keine neuen Konflikte erzeugen. Die Sperre
  ist eine Zeilensperre je Instanz, zwei Worker treffen sich nur an derselben Instanz. Dort scheiterte schon vor dem
  Slice das Compare-and-Set auf `leaseVersion` des zweiten Workers mit `CONFLICT` und Wiederholung; jetzt wartet er auf
  die Sperre und scheitert am Vergleich des gesperrten Stands (`lockUnchanged`) mit demselben Ausgang. Die Folge nach
  `SPEC-386` Nr. 6 mit Instanzen aufsteigend nach `instanceId` schließt einen Deadlock zwischen zwei Übernahmen aus
  (Sortierfall, Verifikation M1). Eine Durchsatzzusage für Prozess-Worker führt das Lastenheft nicht;
  [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) misst Recalculation-Jobs.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang: entfallen**, gestützt durch die Mutationen. Code-Review F-1, F-7 und F-8 fanden drei solche Stellen; sie
  sind mit Sperrjournal je Weg, Gegenfall `RoleAssignmentChanged.v1` und drei Vergleichsfällen geschlossen. Die
  Nachschau rechnet die Vergleichsfälle ohne den Vergleich rot nach; die Verifikation fuhr M1 (Sortierung in
  `claimDue` entfernt) und M2 (Abweisung im Eingang umgelenkt) und sah je genau den erwarteten Fall rot. Belegt im
  Register (§7).
- Ein Pflichtfeld wird verschärft, und ein Erzeuger außerhalb von `make test` baut den Umschlag noch ohne das Feld
  (Nachschau N-1: `ProzessTest` unter `src/durchstich/`); die E2E an der Closure zeigt es erst dort —
  **Ausgang: eingetreten** (Nachschau N-1). Behoben im Slice: `ProzessArbeitsTest` in `56018629c`, `processEvent` in
  `ProzessTest` in `b153af3fe`; die übrigen Durchstiche bauen ihre Zeilen über `OutboxEventWriter` oder geben sie nicht
  an den Prozesskern (Verifikation, Negativbefund `aggregateVersion`). Den Beleg liefert der E2E-Lauf an der Closure,
  `make e2e-embedded` und `make keycloak-e2e-embedded` (DoD-Zeile in §2, offen bis dahin); ist einer rot, geht der
  Slice an den Implementer zurück. Kein Folge-Slice, die Ursache ist im Slice behoben; die Regel dazu steht im
  Steering-Loop-Eintrag (§7).
- Zwei Kernrollen lesen denselben Umschlag mit verschiedenem Fehlerweg (Nachschau N-2, Klasse „Fehlerweg am Eingang
  uneinheitlich zwischen zwei Rollen“); geschlossen für die Felder, die der Prozesskern liest —
  **Ausgang: entfallen.** Mit V-3 enden alle Prüfungen, die beide Rollen am selben Feld vornehmen, gleich (Tabelle
  „Abgleich der Prüfungen beider Rollen“ in §3): Die Prozessrolle nimmt eine UUID allein in kanonischer Schreibweise
  an, die Rolle `recalculation` weist `change` außerhalb des Katalogs als `unreadable` ab (`d5e3f0575`); der
  Brokerweg der Prozessrolle quittiert `unreadable` wie die Neuberechnung (N-2, `ProcessBrokerIntakeTest`). Es bleibt
  ein Unterschied, der keine Abweichung ist: *Ein `ObjectChanged.v2` mit `change` `DELETED` ohne `typeId` quittiert die
  Rolle `recalculation` ohne Wirkung, die Rolle `process` weist es als `unreadable` ab.* Grund: Die Neuberechnung liest
  bei einer Löschung kein Feld nach `change` (`CalculationEvent.read` endet vor `typeId`), der Prozesskern ordnet auch
  eine Löschung über `typeId` einem Auslöser zu (`EventTrigger.read`). „Nicht lesbar“ nach `SPEC-429` Nr. 6 bemisst
  sich an dem, was die Rolle liest; beide Rollen weisen ein Feld ab, das sie lesen und das fehlt, und keine nimmt ein
  solches Feld hin.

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

**Umfang.** Der Slice umfasst nach der Planänderung vom 2026-12-17 allein Teil a) (Instanzgrundlage); kein Teil bleibt
offen. Teil b) trägt [slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md), Teil c)
[slice-544](../open/slice-544-wegwechsel-mit-rueckwechselgrenze.md), Teil d)
[slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md), je mit eigenem Ziel und eigener DoD in
`open/`.

**Belege.** Review vom 2026-12-09 ([Report](../../../reviews/2026-12-09-slice-057-code.md), `b72560e8c`) zum ersten,
verworfenen Schnitt: F-1 (HIGH, Binärsignatur von `StepInputs`) trägt slice-543 in seiner DoD, F-2 (MEDIUM) ging mit
dem Katalogschnitt an Slice 313. Code-Review ([Report](../../../reviews/2026-12-17-slice-057-code-review.md),
`5475e740d`): drei MEDIUM (F-1 bis F-3), vier LOW, drei INFO. Nachschau
([Report](../../../reviews/2026-12-17-slice-057-code-review-2.md), `b0ebc3769`): F-1 bis F-8 geschlossen, N-1 und N-2
(MEDIUM), N-3 (LOW), N-4 (INFO); N-1 in `b153af3fe`, N-2 und N-3 in `c1dffeb4d`. Verifikation
([Bericht](../../../reviews/2026-12-17-slice-057-verifikation.md), `4d322b927` an `445c3296c`): DoD von Teil a)
bestätigt, kein HIGH und kein MEDIUM; M1 und M2 selbst gefahren, je genau der erwartete Fall rot. Nach der
Verifikation: V-1, V-3 und V-5 in `d5e3f0575` (Stempel der Persistenz-Integration in `5846f8a02`), V-4 in
`e227eeff7`, V-2 mit der Matrix nach dem Merge von `main` (`2fce734ee` in `e54d80686`) in `55bfe74b5` und nach
`make integration-test` in `571aa70cf`; V-6 ist der E2E-Lauf unten.

**DoD.** Die Liefer-Punkte, Satztabelle, Tags, Stempel, Review und Doku stützen sich auf das Verdikt der
Verifikation und die Commits danach. Offen bleiben die Zeile zum E2E-Lauf, bis der Lauf unten belegt ist, und die
Prüfung der drei Paarungen durch die Closure von [wave-004-kern](../wave-004-kern.md).

**Gates und Stempel.** `make gates` ist grün auf `571aa70cf`, nach dem letzten Merge von `main`
(`.harness/state/gates-passed.head`). `make stempel-check` läuft darin und nennt keine Integrations- oder
Generator-Einheit ohne gültigen Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); die
Integrationsstempel der Persistenz (`5846f8a02`) und des Keycloak-Connectors (`571aa70cf`) sind nach
`make integration-test` committet.

**E2E.** Der Diff ändert Dateien unter `referenzanwendung/src/durchstich/` (`ProzessTest.kt`, `ProzessArbeitsTest.kt`),
einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (Nachschau zu F-10, Verifikation V-6). Die Closure fährt deshalb
`make e2e-embedded` und `make keycloak-e2e-embedded` einmal, nacheinander, auf dem Stand, der nach `main` geht
([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)); Exit und Commit trägt die
Closure hier nach. Ist einer rot, geht der Slice an den Implementer zurück
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)).
**Beleg E2E** auf `d13352a56` (Merge von `main` `d2d8eee37`, `make gates` Exit 0): `make e2e-embedded` Exit 0
(`durchstichTest` 176 Fälle, 0 Fehler), danach `make keycloak-e2e-embedded` Exit 0 (`keycloakTest` 12 Fälle,
`ganzerWegTest` 1 Fall, 0 Fehler).

**Entscheidung zur Rolle `recalculation`.** Der Operator-Vertreter hat am 2026-12-17 bestätigt, dass
`CalculationEvent` eine Änderungsart außerhalb des Katalogs nach `SPEC-465` Nr. 4 als `unreadable` abweist statt mit
`EVENT_MESSAGE_MISMATCH` (`d5e3f0575`, `CalculationEventTest` mit Grund je Zelle). Grund: `SPEC-402` Nr. 3 h) und die
Zeile `EVENT_MESSAGE_MISMATCH` der Fehlertabelle geben diesen Code allein für einen Prüfwert, der von dem der
Outbox-Zeile abweicht, oder eine Zeile ohne Prüfwert; eine Änderungsart außerhalb des Katalogs ist eine nicht lesbare
Nachricht nach `SPEC-429` Nr. 6. Die Spezifikation bleibt unverändert. Die Abweisungen bei abweichendem `relationId`
oder `version` gegen den Umschlag bleiben `EVENT_MESSAGE_MISMATCH`.

**Rest der Instanzsperre.** Schrittausführung (`held` vor `applyStep` und `fail`) und Aufrufe des Prozess-Adapters
(`ProcessDispatch`) trägt [slice-543](../in-progress/slice-543-standwahl-ohne-eigenaenderungen.md) in §1 mit dem Satz
aus
`SPEC-454` Nr. 11 und in der DoD mit einem Fall je Weg (Verifikation, Negativbefund „Rest der Instanzsperre“).
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) führt R-15 mit dieser Closure als aufgelöst,
in Tabelle, Auflösungs-Trigger und Geschichte, und nennt den Rest bei Slice 543.

- **Was hat funktioniert:** Der Halt vor dem Code und die Zerlegung in vier Teile: Teil a) war ohne Objektbefehl und
  ohne Port in `blf-api` baubar, und Satztabelle und Sperrmatrix standen vor dem ersten Code-Commit. Die Sperrfolge je
  Weg mit Journal machte F-1 in drei Wegen prüfbar, und der Vergleich des gesperrten Stands hat je Weg einen Fall.
- **Was ging anders als geplant:** Die strenge Lesung von `aggregateVersion` brauchte drei Runden (F-2, N-2, V-3), bis
  beide Rollen am selben Feld gleich abweisen; erst der Abgleich je Feld schloss die Klasse. Die Umschläge der E2E
  fanden sich nicht über `make test`, das die Quellen unter `src/durchstich/` kompiliert, aber nicht fährt (N-1). Die
  Rolle `recalculation` änderte sich mit, obwohl der Slice sie nicht nannte (V-3, Entscheidung oben).
- **Steering-Loop-Eintrag:**
  - *Geschärfte Regel, Kandidat aus dem Register (3×):* Verschärft ein Slice die Lesung eines Eingangs (Pflichtfeld,
    Wertebereich, Schreibweise), nennt §3 vor dem Code jeden Erzeuger dieses Eingangs in allen Quellsätzen, auch unter
    `src/durchstich/` und `src/integration/`, gefunden durch Suche im Quelltext. „Welche, sagt der erste `make test`“
    ist kein Plan: `make test` kompiliert die Quellen der E2E, fährt sie aber nicht. Register
    `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand` erreicht mit diesem Slice drei
    Evidence-Dateien (slice-398, slice-400, slice-057); Träger der Verkörperung ist die Closure von
    [wave-004-kern](../wave-004-kern.md), die laufende Welle (`.claude/commands/implement-slice.md` Schritt 25).
  - *Neue Klasse, gezählt:* `BEO-ALL/fehlerweg-am-eingang-uneinheitlich-zwischen-rollen` — zwei Rollen lesen
    denselben Umschlag und weisen denselben Mangel verschieden ab; erst der Abgleich je Feld beider Leser schließt sie.
- **Beobachtungs-Register (`../observations/`):** je eine Datei `evidence/slice-057.md` in
  - `BEO-ALL/tragende-stelle-ohne-fall` (Review vom 2026-12-09 F-2; Code-Review F-1, F-7, F-8),
  - `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (F-2, N-2, V-3),
  - `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand` (N-1) — **erreicht mit diesem Slice genau
    drei Evidence-Dateien**, siehe Steering-Loop-Eintrag,
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-1, Sperrfolge bei der Auflösung von R-15 umgekehrt),
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-3),
  - `BEO-ALL/plan-tabelle-neben-dem-code` (F-5, V-4 Datei-Tabelle),
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-6, N-3),
  - `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (N-4, V-2),
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-4 Kopf),
  - `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (V-5);
  - neu, je mit erster Evidence-Datei: `BEO-ALL/fehlerweg-am-eingang-uneinheitlich-zwischen-rollen` (F-2, N-2, V-3),
    `BEO-ALL/geaenderter-fall-ohne-tag` (V-1), `BEO-ALL/anleitung-nennt-weg-ohne-fall` (F-4),
    `BEO-ALL/generierte-methoden-verlieren-binaersignatur` (Review vom 2026-12-09 F-1).
  - Keine Beobachtung: F-9 (bestätigt die Lesart zum Weg des Upgrades in §3), F-10, N-4 als Hinweis und V-6 (Hinweise
    an Verifier und Closure).
- **Folge-Slices:** keine neuen. Teil b) bis d) und der Rest der Instanzsperre liegen bei slice-543, slice-544 und
  slice-545 (oben).
- **Risiken aus §6:** (1) entfallen, (2) entfallen, (3) eingetreten und im Slice behoben, Beleg mit dem E2E-Lauf,
  (4) entfallen mit dem genannten Unterschied bei `DELETED` ohne `typeId`; je mit Begründung in §6.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
