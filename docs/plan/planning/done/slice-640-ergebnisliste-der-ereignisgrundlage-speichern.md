# Slice slice-640: Ergebnisliste der Ereignisgrundlage an der Instanz speichern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (zweiter Bauschritt) ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) (Speicherung)

**Berührte Spec-Stellen:** `SPEC-124` (`originalState`, `OriginalValue`, `blockWaits`, `startRevision`,
`ownWrites`, `results`) · `SPEC-401` Nr. 4 a) (6) · `SPEC-454`
Nr. 11
(Spalten `original_state`, `block_waits`, `start_revision`, `own_writes`) · `SPEC-256` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig `slice-640`

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Datenhaltung kann je Prozessinstanz die Liste `originalState` speichern und unverändert zurückgeben.
Dabei bleibt unterscheidbar, ob die Liste leer ist oder fehlt. Bestehende Instanzen bleiben ohne Liste.

Im selben Upgrade kommen die drei Felder aus [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) hinzu:
`startRevision`, `ownWrites` und
`blockWaits`. Ein festgehaltenes Regelresultat darf außerdem ohne `decisionId` stehen.

**Warum getrennt:** Der Kern bildet Einträge erst mit
[slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md). Bis dahin legt er die
Liste
an
keiner Instanz an, sonst gälte eine Instanz als vollständig belegt, an der frühere Schreibungen fehlen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Einträge und keine leere Liste an neuen Instanzen —
  [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md).
- Kein Befüllen der drei Felder: `startRevision` und `ownWrites` schreibt
  [slice-653](../open/slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md), `blockWaits`
  [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md). Ein Regelresultat ohne
  `decisionId` erzeugt zuerst [slice-648](../open/slice-648-entzug-im-zweifel.md).
- Keine Ausgabe der Liste über eine Schnittstelle: `SPEC-124` schließt sie aus.
- Kein Nachtragen an bestehenden Instanzen: `SPEC-124` sagt „niemand ergänzt sie“.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Speichern:** Spalten, Felder und ein Upgrade führen Einträge, leere Listen, Werte und deren Fehlen unverändert
      durch Schreiben, Lesen und Versionswechsel, ebenso ein Regelresultat ohne `decisionId`.
- [x] **Nicht nach außen:** Keine Abfrage, kein Ereignis und kein Protokoll nennt eines der vier Felder, und keine
      neue Instanz erhält sie.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-process/src/main/resources/META-INF/open-iam/schema/blf-process.yaml` | update | Spalten `original_state`, `block_waits`, `start_revision` und `own_writes` ohne Vorgabewert |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessInstances.kt`; neu `OriginalState.kt` mit den Typen und ihrer Textform | update / neu | Felder und Form, `decisionId` eines Regelresultats optional; die bisherigen JVM-Aufrufformen bleiben |
| `ProcessInstancesTest.kt`, `ProcessKernelGrundlageTest.kt`, `ProcessActivationTest.kt`, `StandwahlFixture.kt`, `ProcessInstanceQueryScenarioTest.kt`; neu `ProcessOriginalStateTest.kt`, `ProcessBelegfelderTest.kt` | update / neu | Zellen S1, S2 und S4 bis S9 |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/RecordStoreProbes.kt`; dazu `Defect.kt`, `MemoryRecordStore.kt`, `ContractViolationTest.kt`, neu `RecordGaps.kt` | update / neu | Zellen S2 und S7 am Vertrag des Satzspeichers, je mit eingespielter Verletzung |
| `NeutralesUpgradeIntegrationTest.kt`, `PostgresRecordMigrationIntegrationTest.kt` | update | Zellen S2, S3 und S7; Liste der Spalten, die am Bestand ohne Wert beginnen |
| `DdlFixtureQuellen.kt`; neu `upgrade-vorher/module/process-original-state-upgrade-before.yaml` (die Form von `blf-process.yaml` ohne die vier Spalten) und das Migrationspaar `process-original-state-upgrade/`; Kopie `referenzschema/module/blf-process.yaml` (alles unter `src/integration/fixtures/ddl/` der Persistenz) | update / neu | drittes Paar der Kette nach `process-waiting-upgrade` und `process-start-key-upgrade`; das zweite führt danach in den neuen Zwischenstand und bleibt im Ergebnis gleich |
| `referenzschema`, `berechnungsstand-vorher`, `urheberstaende-vorher`, `prozessaktivierung-vorher` (`schema.yaml`, `schema.sql`) | erzeugt | aus dem Referenzschema abgeleitet, führen die neuen Spalten mit; `upgrade-vorher` bleibt gleich |
| `tools/repo/process-proof/soll.tsv` | update | vier geänderte Methoden: `Claim.getTaken`, `encodeResults`, `decode`, `decodeResult`; keine Aufrufkante ändert sich |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | drittes Paar im Abschnitt „Prozesswartezeiten und Aufträge nachrüsten“: Tabelle der Bestände mit Paaren und Nachschritten; alle Prozesse anhalten, danach nur noch der neue Stand (`SPEC-454`) |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/contract-test.md`, `harness/sensors/integration-test.md`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 17 Kotlin-Dateien, davon 12 Testdateien. **Gemeinsame Dateien:** `blf-process.yaml`,
`ProcessInstances.kt` und das DDL-Paar
`referenzschema` mit
[slice-633](../open/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md);
`referenzschema`, `berechnungsstand-vorher`, `urheberstaende-vorher` und `prozessaktivierung-vorher` auch mit
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md), das in `done/`
liegt. Wer als Zweiter nach
`main` geht, erzeugt neu, statt den Konflikt von Hand zu lösen. Mit
[slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) gibt es keine gemeinsame
Kotlin-Datei, mit [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) allein die
Sollstände unter `tools/repo/process-proof/`; Matrix, Sensor-Beschreibungen und Stempel entstehen nach dem letzten
Merge von `main` neu.

**Kein Auslöser der E2E:** Der Diff liegt außerhalb der Pfade nach `SPEC-542` Anm. 10 Nr. 7. Die Anwendungen der
Referenzanwendung richten ihr Schema aus `blf-process.yaml` ein; der Implementer fährt `make e2e-embedded` deshalb
einmal vor dem Review, und §7 nennt Exit und Commit.

**Form im Code** (verfeinert vor dem Bau):

- `ProcessInstance` trägt die vier Felder als letzte Parameter; `null` heißt „fehlt“, `0` und die leere Liste sind
  Werte. `ProcessInstance` behält seinen bisherigen Konstruktor und `copy` als verborgene JVM-Formen wie `StepResult`.
- Die Typen des Eintrags bilden die Alternativen aus `SPEC-124` je als eigene Klasse ab. In der Textform fehlt ein
  optionales Feld, statt `null` zu tragen; Zahlen sind JSON-Zahlen, ein `CauseSet` steht als Objekt wie in `results`.
- Das Lesen nimmt genau die geschriebenen Formen an: Eine unbekannte, doppeldeutige oder unvollständige Form, auch
  ein ungültiges `causes` eines Eintrags, ist eine Ausnahme wie bei der Spalte `causes`. Die Duldung nach `SPEC-457`
  Nr. 6 e) gilt dem gespeicherten Ergebnis und bleibt bei `results`.
- `expressionPath` speichert und liest der Slice als Text, ohne seine Form zu prüfen. `SPEC-124` legt sie fest (Weg über
  `args[<i>]`, leerer Text für den Ausdruck selbst); Bildung und Prüfung trägt
  [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md).
- `ContributionSite` entsteht in `blf-process`; `blf-api` ändert sich nicht.
  [slice-625](../open/slice-625-beitraege-eines-vermerks-speichern.md) braucht dieselbe Form am Vermerk.
- Das Migrationspaar vergleicht beide Seiten ohne `blf_process_abort` und `blf_process_effective` wie das zweite Paar;
  diese Tabellen richtet der eigene Installationsweg ein.

**Fälle je Zelle:**

| Zelle | Testklasse |
|---|---|
| S1, S6, S7, S8 (Unit) | neu `ProcessOriginalStateTest.kt`; S8 und JVM-Form von `ProcessInstance` in `ProcessInstancesTest.kt` |
| S4, S9 (Unit) | neu `ProcessBelegfelderTest.kt` auf `StandwahlFixture.kt` (dort ein Handler für `UPDATE_OBJECT`); S9 an Warten, Ereignis, Fristablauf, Vormerkung und Adapteraufruf in `ProcessKernelGrundlageTest.kt`, am Abbruch samt seinem Audit in `ProcessActivationTest.kt` |
| S5 | Abfrage und Audit in `ProcessInstanceQueryScenarioTest.kt`; Audit der Standwahl, Log und Befehlskontext, aus dem ein Befehl seine Ereignisse bildet, in `ProcessBelegfelderTest.kt`. Trace und Metrik gibt `blf-process` nicht aus |
| S2, S7 (Vertrag) | `PERS-CT-09` in `RecordStoreProbes.kt`: `json` und nullbares `biginteger` mit Wert, leer bzw. 0, ohne Wert; geschrieben mit `insert` und mit `update` von jedem Stand in jeden anderen, in `expected` von `update` und `delete` gegen jeden anderen Stand; je Verwechslung eine eingespielte Verletzung in `Defect.kt`, `RecordGaps.kt`, `MemoryRecordStore.kt`, `ContractViolationTest.kt` |
| S2, S3, S7, S9 (Integration) | `NeutralesUpgradeIntegrationTest.kt`; Spaltenliste und Katalog in `PostgresRecordMigrationIntegrationTest.kt` |

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | Einträge mit jeder Herkunftsart, mit und ohne `value`, mit `open`, mit und ohne `adoptedCauses`, mit `unknown` in `causes` | gelesen wie geschrieben, in Commit-Reihenfolge | Unit | je Feld: es geht verloren; Reihenfolge nach Kennung |
| S2 | Liste mit Eintrag, leere Liste, keine Liste | drei unterscheidbare Stände | Vertrag, Integration | Fehlen und Leere fallen zusammen |
| S3 | Upgrade eines Bestands ohne Spalte; danach Schreiben und Lesen | Bestand ohne Liste; Zeilen unverändert | Integration | Vorgabewert „leer“ in der Spalte |
| S4 | neue Instanz, Folgeinstanz, Instanz nach einem Schritt mit `UPDATE_OBJECT` | keine Liste und keines der drei Felder, Verhalten nach Nr. 4 a) (6) | Unit | leere Liste wird angelegt |
| S5 | Instanzabfrage; Audit, Ereignis, Log, Trace und Metrik eines Schritts an einer Instanz, an der alle vier Felder gestellt sind | keine nennt eines davon | Unit | ganze Instanz wird ausgegeben |
| S6 | beschädigte Textform, auch `causes` und `adoptedCauses` eines Eintrags | Fehler wie bei den übrigen Feldern der Instanz, keine leere Liste | Unit | Fehler wird als fehlende Liste gelesen |
| S7 | `startRevision`, `ownWrites` mit Attribut, Relation und Bestehen, `blockWaits`: je mit Wert, `ownWrites` leer, je fehlend; Upgrade eines Bestands ohne die Spalten | gelesen wie geschrieben; Fehlen, 0 und leer bleiben verschieden; Bestand ohne Wert | Unit, Vertrag, Integration | je Feld: es geht verloren; fehlend wird 0 oder leer |
| S8 | Regelresultat ohne `decisionId` und ohne `processBasis`; Regelresultat der bisherigen Form | gelesen wie geschrieben; unverändert | Unit | Lesen scheitert; eine Kennung wird erzeugt |
| S9 | Übergang des Schritts und Übernahme an einer Instanz, an der alle vier Felder gestellt sind | alle vier stehen danach unverändert | Unit, Integration | ein Übergang schreibt eine der Spalten |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-124`: Felder eines Eintrags und Commit-Reihenfolge | S1; ihre Bildung [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) |
| `SPEC-124`: kein Wert in der Liste | S1 an der Form; Bildung [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) |
| `SPEC-124`: kein Driving Port, Audit-Ereignis, Log, Trace, keine Metrik gibt sie aus | S5 |
| `SPEC-124`: fehlt die Liste, gilt (6); niemand ergänzt sie | S3, S4 |
| `SPEC-124`: Folgeinstanz beginnt mit leerer Liste; entfällt mit der Instanz | Ausnahme: [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md); Löschen der Zeile besteht |
| `SPEC-401` Nr. 4 a) (6) Satz 1: neue Instanz führt die Liste, sobald der Kern Einträge schreibt, nicht früher | S4 „nicht früher“; das Übrige [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) |
| (6) Satz 2 bis 5: Verhalten ohne Liste | gebaut mit [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md), bleibt grün |
| `SPEC-454`: Spalten `original_state` und `own_writes` (`json`), `block_waits`, `start_revision`, ohne Vorgabewert; bestehende Zeilen bleiben ohne Wert | S2, S3, S7 |
| `SPEC-454`: Spalte vor dem ersten Schritt eines Kerns, der sie kennt; danach kein Kern ohne sie | Ausnahme: Ablauf des Betriebs, steht in der Anleitung zum Upgrade; keine Probe |
| `SPEC-124`: `results[].causes` neuer und übernommener Ergebnisse | unverändert, bestehende Fälle bleiben grün; dazu S8 |
| `SPEC-454`: Spaltentypen und Bedeutung „ohne Wert gilt 0“ bei `block_waits` | S7 liest fehlend und 0 verschieden; die Gleichsetzung wendet erst [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) an |
| `SPEC-124`: `startRevision`, `ownWrites`, `blockWaits` speichern; fehlt eines im Bestand, ergänzt es niemand | S7, S4; Bilden: [slice-653](../open/slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) und [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| `SPEC-441` Nr. 9, `PERS-CT-09`: `json` und `biginteger` ohne `required` mit fehlendem Wert, leerer Liste bzw. 0 und anderem Wert, je mit `insert` und `update`; `expected` trifft allein den eigenen Stand | S2, S7 am Vertrag |
| `SPEC-124`: eine ungültige Form eines Eintrags, auch seiner `causes` oder `adoptedCauses`, ist ein Lesefehler der Instanz | S6; die Form von `expressionPath` [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) |
| `SPEC-454` Nr. 11: `start_revision` und `own_writes` fehlen allein an Instanzen aus der Zeit vor der Spalte | Zwischenstand: bis [slice-653](../open/slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) fehlen beide auch an jeder neuen Instanz (S4) |
| `SPEC-124`, `results[]`: `decisionId` optional | S8; Bilden: [slice-648](../open/slice-648-entzug-im-zweifel.md) |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Speichervertrag und Upgrade“ (`make contract-test`, `make integration-test`) | S7 |
| ebenda, übrige Zeilen | Ausnahme: Träger in §1 von [slice-651](../open/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Speichervertrag und Upgrade“ (`make contract-test`, `make integration-test`) | S2, S3 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Instanzabfrage“ (`make test`) | S5 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Instanz ohne Liste; Zwischenstand mit Spalte ohne Einträge“ (`make test`) | S4 |
| ebenda, übrige Zeilen, auch „Konstruktiver Nachweis“ | Ausnahme: Träger in §1 von [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) |
| DoD Speichern / Nicht nach außen | S1 bis S3, S6 bis S9 / S4, S5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt in `done/`, und kein
Slice in `in-progress/` nennt in §3 `blf-process.yaml` oder `ProcessInstances.kt`.
Der Operator hat den Bau am 2026-12-23 freigegeben, in der Reihenfolge nach
[slice-639](../done/slice-639-gemeinsamer-lesestand-beider-kandidaten.md); der Slice beginnt, sobald einer der
drei Plätze frei ist, auch neben slice-639.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Upgrade geht mit S3 in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Das dritte Migrationspaar lässt sich mit dem Schema-Generator nicht ohne Änderung
  bestehender Zeilen erzeugen; der Architect entscheidet über den Weg des Upgrades.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Kern ohne die Spalte arbeitet nach dem Upgrade weiter an derselben Datenhaltung; `SPEC-454` schließt das aus,
  aber kein Sensor hält es. Die Anleitung nennt das Anhalten vor dem Upgrade. Ein Release gibt es noch nicht —
  **Ausgang:** weiter offen, im Register als
  [Kern ohne neue Spalte](../observations/BEO-ALL/kern-ohne-neue-spalte-nach-dem-upgrade/observation.md).
  Mit diesem Slice schreibt noch kein Kern die Felder, ein alter lässt also nichts aus. Ab slice-617 ist das möglich.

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

**Closure, 2026-12-23.**

- **Was hat funktioniert:** Die Datenhaltung speichert je Prozessinstanz `originalState`, `startRevision`, `ownWrites`
  und `blockWaits` und gibt sie unverändert zurück; Fehlen, leere Liste und 0 bleiben verschieden. Das Upgrade ergänzt
  vier Spalten ohne Vorgabewert und lässt bestehende Zeilen unverändert. Keine neue Instanz erhält die Felder, keine
  Ausgabe nennt sie. Ein Regelresultat ohne `decisionId` ist lesbar.
- **Was ging anders als geplant:** Der Vertragsfall `PERS-CT-09` sagte mehr zu, als er prüfte (V-1). Es fehlten Lesungen
  nach `update` und die Gegenproben für `expected` ohne Wert. Double und PostgreSQL verhielten sich richtig, ein anderer
  Adapter hätte den Vertrag mit dem Fehler bestanden. Seit `db76e18a6` schreibt der Fall jeden Stand mit `insert` und
  mit `update` von jedem anderen aus und hält ihn in `expected` gegen jeden anderen. Derselbe Commit belegt ein
  beschädigtes `adoptedCauses` als Lesefehler (V-2) und zieht §3 an die Spezifikation nach (V-3).
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-640-review.md) mit Nachschau: 0 HIGH, 1 MEDIUM, 1 LOW, 1
  INFO. [Verifikation](../../../reviews/2026-12-23-slice-640-verifikation.md): 0 HIGH, 1 MEDIUM, 2 LOW; der Nachtrag
  bestätigt V-1 bis V-3 als behoben und den Endstand als nicht mehr blockierend.
- **Mutationen:** 79 in Unit und Szenario, 13 in der Integration, alle rot. Von 21 eigenen der Verifikation blieben
  sechs am zuständigen Fall grün (V-1, V-2); sie sind nach `db76e18a6` rot, ebenso drei weitere an PostgreSQL.
  Ein Versuch an `causes` ließ sich im Nachtrag nicht übersetzen und zählt nicht.
- **Läufe:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make process-proof-check` | `6f53f3a38` | 0 |
  | `make test`, `make contract-test` (599 Fälle), `make integration-test` (5 Einheiten) | `6f53f3a38` | je 0 |
  | `make spec-abdeckung` | `fae7e8287` | 0 |
  | `make e2e-embedded` (238 Fälle) | `0079035bd` | 0 |
  | `make keycloak-e2e-embedded` (14 Fälle, dazu einer im zweiten Testlauf) | `0079035bd` | 0 |
  | `make gates`, darin `make stempel-check` | `0079035bd` | 0 |

  `main` ist bis `f0aa70c70` eingearbeitet (`0aef7a405`). Der Diff des Slice enthält keinen Auslöser nach `SPEC-542`
  Anm. 10 Nr. 7; beide E2E-Targets liefen dennoch. Nach `0079035bd` ändern sich allein Dateien unter `docs/`.

  `make gates` auf `main` (§5) steht aus: Der Zweig geht ohne Squash nach `main`, und der Lauf erfolgt dort vor dem
  Push.
- **Lerneintrag, neuer Sensor:** `PERS-CT-09` hält in jedem Adapter Fehlen, leere Liste und 0 in beiden Schreibwegen und
  in `expected` auseinander. Je Verwechslung gibt es eine eingespielte Verletzung am Double (`RecordGaps.kt`);
  `ContractViolationTest` verlangt, dass genau dieser Vertragsfall sie meldet.
  Anlass: Der Fall entstand, bevor `e52435d80` die Zeile `PERS-CT-09` während des Baus präzisierte. Danach las ihn bis
  zur Verifikation niemand gegen den neuen Wortlaut, und auch das KDoc sagte mehr zu, als er prüfte. Wird eine zitierte
  Stelle während des Baus geändert, gehört sie vor der Übergabe Satz für Satz gegen Satztabelle und Fälle gelesen.
  Als Regel steht das noch nirgends; das Register führt es.
- **Beobachtungs-Register:** neu
  [Fall hinter der präzisierten
  Spezifikation](../observations/BEO-ALL/fall-hinter-der-im-bau-praezisierten-spezifikation/evidence/slice-640.md) und
  [Kern ohne neue Spalte](../observations/BEO-ALL/kern-ohne-neue-spalte-nach-dem-upgrade/evidence/slice-640.md); Belege
  zu [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-640.md) und
  [Kommentar](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-640.md).
- **Übrige Befunde, je mit Träger:**
  - F-1 (zwei Aussagen der Anleitung zu den Nachschritten): behoben mit `bbd9e3c6d`, in der Nachschau bestätigt.
  - F-2 (`ContributionSite` zweimal geplant):
    [slice-625](../open/slice-625-beitraege-eines-vermerks-speichern.md) §3 zieht den Typ nach `blf-api`; eine zweite
    Fassung bleibt nicht.
  - F-3 (Regelresultat ohne `decisionId` lesbar, aber noch nicht verwendbar):
    [slice-648](../open/slice-648-entzug-im-zweifel.md), Zelle Z11. Bis dahin erzeugt kein Weg ein solches Resultat.
  - Bildung und Prüfung von `expressionPath`:
    [slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md). `startRevision`
    und
    `ownWrites` fehlen an neuen Instanzen bis
    [slice-653](../open/slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md), `blockWaits` füllt
    [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process` mit seinem
Schema, die Persistenz und das Testkit.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen und beim Start am 2026-12-23 gegen das
[Register](../observations/README.md) gesichtet: `BEO-ALL/double-und-adapter-weichen-an-randform-ab`. Deshalb steht
die Unterscheidung von fehlend, 0 und leer als Vertragsfall, den Double und PostgreSQL gleich bestehen.

Alle berührten Sub-Areas GF.
