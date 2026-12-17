# Slice slice-379: Ausgangswert eines Neuberechnungsvermerks in seiner Form führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 9 · `SPEC-388` Nr. 1 d) · `SPEC-001` · `SPEC-441` Nr. 6 i).

**Verantwortlich:** Claude (Zweig `slice-379`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Neuberechnungsvermerk trägt als `baseline` den letzten bestimmten Wert in seiner Form nach `SPEC-001`,
wie `SPEC-386` Nr. 9 es sagt, auch eine Liste. `RecalculationRightCheck.block` legt für einen blockierten Listenwert
einen Vermerk an, statt mit `POLICY_UNAVAILABLE` abzubrechen — für jeden Speicher mit `PortableRecalculationBlocks`;
für einen Speicher ohne ihn bleibt es bei `POLICY_UNAVAILABLE` (§3, Träger der Frage
[slice-417](
../open/slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md)) —,
und die Vorschau nach `SPEC-388` Nr. 1 d) liefert für
diesen Wert die `baseline` als Vorherwert.

Herkunft: [slice-326](../done/slice-326-vorschauvertrag-berechneter-objektwerte-festlegen.md) §7, Verifikation
H-2. Heute ist `RecalculationBlock.baseline` in `blf-api` (`Persistence.kt`) `TypedValue?`; `PortableRecalculationBlock`
führt denselben Ausgangswert schon als `ObjectValue?`. Ein blockierter Listenwert erreicht die Vorschau nie, weil der
Weg davor endet; die Zusage „auch eine Liste“ der Vorschau gilt für ihn nur deshalb.

Zuerst legt ein **Architect-Durchgang** fest, welcher der beiden Typen den Vermerk in `RecalculationRightCheck` trägt:
`RecalculationBlock.baseline` wird `ObjectValue?`, oder die Rechteprüfung schreibt und liest den portablen Vermerk.
Eine ADR nur, wenn der Weg Modulgrenzen oder Schichtung ändert.

**Zustandsraum:** Der Vorherwert des Attributs mit den Ständen abwesend, `UndeterminedValue`, Einzelwert, `IntegerList`,
`TextList`, `DecimalList`; je Stand ohne und mit bestehendem Vermerk. Erwartet nach `SPEC-386` Nr. 9: Ohne Vermerk ist
`baseline` der Vorherwert in seiner Form, `null` bei abwesend und bei `UndeterminedValue`; mit Vermerk bleibt dessen
`baseline`. Je Zelle zusätzlich die Vorschau: `before` ist die `baseline`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung der Bedingungen, unter denen ein Vermerk entsteht oder endet — `SPEC-386` Nr. 9 (1) bis (4) bleiben;
  der Slice ändert allein die Form des Ausgangswerts.
- Kein Ende des Vermerks des Verwerfens mit der nächsten Berechnung nach `SPEC-386` Nr. 9 a) (4) — die Engine behält
  ihn heute (Bedingung `block.inputs.isEmpty()` in `retained`), der Zweig ist Bestand und ein Erzeuger des Vermerks
  fehlt im Hauptcode; Träger
  [slice-417](
  ../open/slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md).
- Kein `toString` der Listenwerte — `BEO-ALL/fehlermeldung-ohne-werte`, ohne Träger unter der Schwelle.
- Keine Fälle am Guard über die Vorschau —
  [slice-331](../done/wave-011-testabdeckung/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Festlegung: Der Vermerk der Rechteprüfung trägt `baseline` als `ObjectValue?` nach der Entscheidung des
      Architects (§3: portabler Zugang, `blf-api` bleibt); der Signaturstand (`make port-signaturen-check`) bleibt.
- [x] Vermerk: Fälle zu `RecalculationRightCheck` je Zelle der Matrix aus §1, Erwartungen aus `SPEC-386` Nr. 9; die
      Speicher-Umsetzungen schreiben und lesen einen Listenwert in seiner Form, mit Vertragsfall. Die Verzweigung nach
      der Wertform in `block` ist mutiert und rot, in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [x] Vorschau: Ein Fall in `RecalculationBlockBaselineTest` (`blf-testing`, Ort nach §3) liefert für einen blockierten
      Listenwert die `baseline` als `before`, in beiden Sichten.
- [x] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b): Der Diff gegen `main` löst nach
      `SPEC-542` Anm. 10 Nr. 7 nichts aus, kein E2E-Lauf (§7).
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
| `blf/core/blf-engine/src/main/` (neu `RecalculationBlockAccess`, `RecalculationRightCheck`, `RuleGraphCalculationPreview`) | update | Vermerk über den portablen Zugang, wenn der Speicher ihn bietet |
| `blf/core/blf-engine/src/test/` (`RecalculationRightCheckTest`) | update | Zugang ohne portablen Speicher: Schreiben und Fortschreiben mit allen Feldern |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryRecalculationStoreBlocks`, `MemoryStores`, `MemoryRecalculationStoreInputs`, `Defect`, `MemoryPersistence`; neu `TypedOnlyRecalculationStore`) | update | Speicher führt `PortableRecalculationBlocks`; zwei Verletzungen; ein Aufbau ohne den Zugang, der den Vertragslauf besteht |
| `blf/testing/blf-testing/src/main/` (neu `RecalculationStorePortableCases`, `RecalculationStoreContract`) | update | Vertragsfall `PERS-CT-25` für den portablen Zugang |
| `blf/testing/blf-testing/src/test/` (neu `BlockBaselineWorld`, `RecalculationBlockBaselineTest`; `ContractViolationTest`, `ObjectPortKernelState`, `MutationRightsWorld`, `ObjectPortKernelFixture`, `ModelRecalculationTest`; neu `ObjectPortBlockDeletionTest`, `TypedOnlyStoreContractTest`) | update | Fälle je Zelle der Matrix; Verletzungen im Vertragsfall; die Zweige ohne portablen Zugang in Löschen und Nachweis der Erstbestimmung |
| `spec/specification.md` (`SPEC-441` Nr. 6 i), Historie) | update | Zugang der Engine zu den Vermerken |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

`blf-api` und `tools/repo/ports/signaturstand.txt` bleiben: `make port-signaturen-schreiben` ändert den Stand nicht.

- Aufrufer von `RecalculationBlock.baseline` außerhalb von `blf-engine` (`git grep`): in den Hauptquellen allein
  `PostgresRecalculationBlocks` (`blf-persistence-postgresql`: Abbild nach `PortableRecalculationBlock` und zurück); in
  `blf-testing` die Vertragsfälle (`recalcBlock`) und das Double; dazu zwei Integrationsfälle der Persistenz.
  `referenzanwendung/` liest `findBlock` allein auf Anwesenheit.

**Entscheidung des Architects** (keine ADR: weder Modulgrenze noch Schichtung ändert sich, und `SPEC-441` Nr. 6 i) legt
den Weg fest): `RecalculationBlock.baseline` bleibt `TypedValue?`. Die Rechteprüfung und die Vorschau führen den Vermerk
über `PortableRecalculationBlocks`, wenn der Speicher ihn bietet (`RecalculationBlockAccess`, dasselbe Muster wie
`RecalculationScheduler` und `InitialCalculationProof`). Die andere Wahl, `baseline` als `ObjectValue?` im
skalaren Vermerk, widerspräche Nr. 6 i) („Treffen `findBlock` … auf einen Vermerk mit einem Ausgangswert außerhalb von
`TypedValue`, endet der Aufruf mit `IllegalStateException`“) und machte den portablen Zugang überflüssig. Ohne den
portablen Zugang bleibt es beim Schreiben eines Vermerks mit einem Ausgangswert außerhalb von `TypedValue` bei
`POLICY_UNAVAILABLE` (bisheriges Verhalten); die Spezifikation hielt das nicht fest, Nr. 6 i) nennt es jetzt.

**Ort der Fälle:** Die Fälle zu `RecalculationRightCheck` und zur Vorschau laufen in `blf-testing/src/test/`, nicht in
`blf-engine/src/test/`: Sie brauchen den Speicher von `RecalculationBlock` als gebundenes Double
([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)),
und die Build-Datei von `blf-engine` lässt keine Kante dorthin zu (`.a-check.yml`). Der Fall zum Speicher ohne
portablen Zugang bleibt in `blf-engine/src/test/` (`RecalculationRightCheckTest`), weil das Double den portablen
Zugang führt. `RuleGraphCalculationPreviewTest` bleibt unverändert.

**Matrix der Stände** (Erwartung aus der Spec, nicht aus dem Ist; `RecalculationBlockBaselineTest`, je Zelle ein Fall):

| Zelle | Stand des Vorherwerts | Erwartung | Stelle |
|---|---|---|---|
| A1 | abwesend, kein Vermerk, Vorteil abgewiesen | Vermerk, `baseline` `null`; Attribut `UndeterminedValue` | `SPEC-386` Nr. 9 a), (3) |
| A2 | `UndeterminedValue`, kein Vermerk | `baseline` `null` | `SPEC-386` Nr. 9 a) |
| A3 bis A8 | Einzelwert `Text`, `Decimal`, `IntegerList`, leere `IntegerList`, `TextList`, `DecimalList` | `baseline` gleich dem Vorherwert in seiner Form | `SPEC-386` Nr. 9 a), `SPEC-001` |
| A9 | je Form A3 bis A8 mit `POLICY_LIMIT_EXCEEDED` | Vermerk wie A3 bis A8, Auftrag `RETRY` | `SPEC-386` Nr. 9 a), (3) |
| B1 | je Form A1 bis A8, bestehender Vermerk, Vorteil abgewiesen | `baseline` des Vermerks bleibt, `version` + 1 | `SPEC-386` Nr. 9 a), (2) |
| B2 | je Form A1 bis A8, bestehender Vermerk, Vergleich erlaubt, Berechnung ungleich `baseline` | Vermerk unverändert, Attribut bleibt `UndeterminedValue` | `SPEC-386` Nr. 9 a), (2) |
| B3 | je Form A3 bis A8, bestehender Vermerk, Berechnung gleich `baseline` | Vermerk endet, Attribut trägt die Berechnung | `SPEC-386` Nr. 9 a), (2) |
| B4 | `Decimal` und `DecimalList`, Berechnung mit anderer Kodierung desselben Werts | Vermerk endet | `SPEC-001`, `AGENTS.md` §3.9 |
| V1 | je Form A1 bis A8 mit Vermerk, Vorschau | `all` und `withoutDormant`: `before` gleich `baseline`, `after` die Berechnung | `SPEC-388` Nr. 1 d) |
| S1 | Speicher ohne portablen Zugang: `Text`, `IntegerList` | Vermerk mit `Text`; bei `IntegerList` `POLICY_UNAVAILABLE`, kein Vermerk | `SPEC-441` Nr. 6 i) |
| S2 | Speicher ohne portablen Zugang, bestehender Vermerk mit `Text`, `inputs`, `causes`, `since`, `version` 3 | Fortschreiben mit allen Feldern des Vermerks, `version` 4 gegen `expectedVersion` 3; Schreiben eines neuen Vermerks mit `inputs`, `causes`, `since`, `version` 1 und ohne `expectedVersion` | `SPEC-441` Nr. 6 i), `SPEC-386` Nr. 9 a) |
| D1 | Löschen eines Objekts mit Vermerk: ohne portablen Zugang `Text`; mit ihm `IntegerList` | Vermerk entfernt, kein Vermerk bleibt | `SPEC-441` Nr. 6 i) |
| D2 | Erstbestimmung der Anlage: ohne Vermerk; mit Vermerk des Attributs, mit und ohne portablen Zugang | gelingt; mit Vermerk abgewiesen (Wiederholung) | `SPEC-386` Nr. 4 e) |
| T1 | Vertragslauf `RecalculationStore` über den Aufbau ohne portablen Zugang | alle Fälle `PASS`; die Fälle des portablen Zugangs entfallen, weil er fehlt | `SPEC-441` Nr. 6 i) |
| P1 | Vertragsfall `PERS-CT-25`: je Form mit `Date`, `DateTime`, abwesend | portabler Zugang erhält den Wert; skalarer Zugang endet bei Nicht-`TypedValue` mit `IllegalStateException` | `SPEC-441` Nr. 6 i) |

`Date` und `DateTime` stehen nur in P1: Keine Regel wertet ein Attribut dieser Typen aus („Attributtyp wird nicht
ausgewertet“), also entsteht kein Vermerk dafür. B1 bis B3 und V1 teilen den Aufbau der Zellen A1 bis A8; Boundary- und
Negative-Kriterien von
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
und [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) zu diesem Weg: keines nennt die Form der
`baseline`.

**Benannt statt gebaut:** Der Speicher ohne portablen Zugang führt weiter allein `TypedValue` (S1 hält das Verhalten,
`SPEC-441` Nr. 6 i) nennt es); ob diese Ausnahme der Zusage „auch eine Liste“ genügt, entscheidet die Spezifikation
nicht, und die Frage trägt
[slice-417](
../open/slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md).
Ebenso der Vermerk des Verwerfens (§1).
`PostgresRecalculationBlocks` bleibt unverändert: Der portable
Zugang trägt die Form schon, und der Vertragsfall P1 läuft in `PersistenzVertragsfaelleTest` gegen ihn.

**Mutationen am Zugang ohne portablen Speicher und an den Zweigen ohne ihn** (Wegwerfbaum des committeten Stands; je
Lauf `RecalculationRightCheckTest`, `ObjectPortBlockDeletionTest`, `ModelRecalculationTest`):

| Stelle | Mutation | Ergebnis |
|---|---|---|
| `portableOf` | `inputs` leer · `since` `EPOCH` · `version` + 1 · `baseline` `null` · `attributeId` fremd · `causes` leer | je rot (S2) |
| `portableOf` | `objectId` oder Mandant des Schlüssels fremd | grün, begründet: Die Engine liest an einem Vermerk allein `key.attributeId`; Mandant und Objekt wählt schon die Abfrage des Speichers (`blocksOf` je Objekt) |
| `scalarOf` | `version` 99 · `inputs` leer · `since` `EPOCH` · `causes` leer · `baseline` `null` · `attributeId`, `objectId`, Mandant fremd | je rot (S2, S1) |
| `put` ohne portablen Zugang | `expectedVersion` entfällt | rot (S2) |
| `removeDeletedObjectData` | Zweig ohne Zugang leer · Version `0` · Zweig mit Zugang leer | je rot (D1) |
| `InitialCalculationProof.hasBlock` | Zweig ohne Zugang `false` · Zweig mit Zugang `false` | je rot (D2) |

Gelesen wurden: `SPEC-386` Nr. 4 a), f), g) und Nr. 9, `SPEC-388` Nr. 1 d), `SPEC-441` Nr. 6, `SPEC-001`, und
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und l).

**E2E:** Der Diff berührt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (nichts unter `referenzanwendung/`, kein Skript
der E2E-Targets, `spec/` löst nicht aus); die Closure fährt die E2E-Targets nicht, die Zeile der DoD gilt für den
Fall eines späteren Auslösers.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-326](../done/slice-326-vorschauvertrag-berechneter-objektwerte-festlegen.md) liegt in `done/`;
kein Slice, der `RecalculationRightCheck` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die gespeicherten Vermerke in PostgreSQL brauchen eine
  Migration ihrer Kodierung; dann trägt ein eigener Slice sie.
- `in-progress` → `open` (blockiert): Der Architect verlangt eine Entscheidung, die eine Accepted-ADR ablöst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bestehende Vermerke tragen eine Kodierung, die die neue Form nicht liest; die Umstellung braucht dann einen Weg für
  den Bestand.
  **Ausgang: entfallen.** `PostgresRecalculationBlocks` blieb unverändert, der portable Zugang trug die Form schon;
  der Vertragsfall `PERS-CT-25` läuft gegen ihn und steht im Stempel der Integrationseinheit
  `integration-blf-persistence-postgresql-jdk21` mit `PASS`. Eine Migration der Kodierung entfällt.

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

**Belege.** Review mit Nachschau:
[Report](../../../reviews/2026-12-13-slice-379-review.md), F-1 bis F-6 geschlossen (F-1 und F-5 mit Träger
slice-417). Verifikation: [Bericht](../../../reviews/2026-12-13-slice-379-verifikation.md), bestanden; V-1 (LOW)
ist in der Spezifikation behoben: `SPEC-441` Nr. 6 i) nennt je Glied, was über den portablen Zugang läuft (Lesen in
Rückschreiben, Vorschau, Löschen, Nachweis der Erstbestimmung; Schreiben im Rückschreiben) und dass das Entfernen
allein `removeBlock` je Attribut und Version ist. Dieser Spec-Commit liegt nach dem Review und braucht den Nachreview
eines unabhängigen Reviewers (`.claude/commands/implement-slice.md` Schritt 21). Der Nachreview ist gelaufen,
[Bericht](../../../reviews/2026-12-13-slice-379-nachreview-spec.md), ohne Befund; er nennt den Hash `91a5ccdd7`.
`main` ist nach der Verifikation in den Zweig gemerged (zwei mechanische Konflikte: Zeile `SPEC-539` samt
`tools/repo/coverage/untergrenzen.txt` und Ende der Historie, beide Seiten übernommen); `make stempel-check` meldet
danach gültige Stempel, `make test`, `make contract-test` (alle Fälle `PASS`) und `make integration-test` (fünf
Einheiten `PASS`) liefen auf dem gemergten Stand. E2E: kein Lauf, der Diff gegen `main` berührt nichts unter
`referenzanwendung/` und kein Skript eines E2E-Targets (`SPEC-542` Anm. 10 Nr. 7).

**Ausgang der Risiken.** §6: Kodierung bestehender Vermerke, entfallen (Beleg dort). Weiter offen allein, was
slice-417 trägt (unten).

**Lerneintrag.**
- *Geschärfte Beobachtung, neu:* Die Prüfdichte eines Falls hängt an der Wahl des Doubles. Als das gebundene Double
  `PortableRecalculationBlocks` bekam, liefen die Zweige ohne diesen Zugang in `make test` in keinem Fall mehr; der
  Befund F-3 fiel erst im Review auf, weil die Mutation an der Basis rot und am Kopf grün war. Register:
  `BEO-ALL/wechsel-des-doubles-nimmt-zweigen-den-fall` (neu, offen, ein Beleg; Abgrenzung zu
  `BEO-ALL/tragende-stelle-ohne-fall`: dort fehlt der Fall von Beginn an, hier nimmt ihn die Änderung des Doubles). Die
  Regel, die der Beobachtung folgt, wäre: Ändert ein Lauf, was das gebundene Double führt, vergleicht er die Mutationen
  der Zweige der Aufrufer mit der Basis, bevor er übergibt. Sie steht noch nicht in Schritt 18 des Commands; sie wartet
  auf die Schwelle von drei Belegen.
- *Wiederkehr bestehender Klassen, je eine Evidence-Datei:* F-2, ein Zugang mit einem Fall, der ein Feld prüft
  (`BEO-ALL/tragende-stelle-ohne-fall`); V-1, ein Satz, der weiter quantifiziert, als der Code trägt
  (`BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger`; das Review hatte den Satz ohne Befund gelesen, erst
  die Verifikation fand das Entfernen und den Nachweis). F-1 und F-5 sind keine
  eigene Klasse: Beide hält slice-417 als Träger.
- *Benannte Spec-Lücke mit Träger:* Ob die Ausnahme des Speichers ohne portablen Zugang der Zusage „auch eine Liste“
  genügt, legt die Spezifikation nicht fest (`SPEC-441` Nr. 6 i) nennt das Verhalten, nicht die Genügung);
  Träger slice-417.

Träger der offenen Punkte:
[slice-417](
../open/slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) —
das Ende des Vermerks des Verwerfens nach `SPEC-386` Nr. 9 a)
(4) und die Frage, ob die Ausnahme des Speichers ohne portablen Zugang der Zusage „auch eine Liste“ genügt.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-api`, `blf-engine`
und die Speicher-Umsetzungen.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen) — der Befund selbst; `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert) — die Verzweigung nach der Wertform braucht einen roten Fall je Zelle.

Alle berührten Sub-Areas GF.
