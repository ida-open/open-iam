# Slice slice-783: Fremde Zeilen in der Neuberechnung verwerfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)

**Berührte Spec-Stellen:** `SPEC-300` Nr. 5 · `SPEC-441` Nr. 4 a) (2) und Nr. 6 — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-783.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Liefert `RecalculationStore` einen Auftrag, einen Vermerk oder einen offenen Urheber eines anderen Mandanten,
entsteht daraus keine Neuberechnung, und kein eigener Auftrag bleibt seinetwegen liegen.

**Herkunft:** Befund F-3 des [Planreviews zu slice-434](../../../reviews/2026-12-25-slice-434-plan-review.md).
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) verwirft solche
Zeilen auf den Objektpfaden; hier folgt die Neuberechnung.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-762-plan-review.md), F-1): aus
[slice-762](../done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md), der die Policy trägt.

**Ist, gelesen am 2026-12-25:** Die Leser von `RecalculationStore` in `blf-engine` übernehmen Aufträge, Vermerke und
offene Urheber, ohne ihren Mandanten zu prüfen. `due` hat keinen Cursor: Stehen vorn so viele fremde Aufträge, wie die
Gruppe groß ist, laufen die eigenen dahinter nie.

**Grenze:** `due` sperrt auch die fremden Zeilen bis zum Ende der Transaktion; das ist Sache des Adapters.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Objektpfade und keine Änderung an `MutationReadView` —
  [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md).
- Keine Anzahl, die der Adapter bildet (`countPending`, `countQuarantined`) — nicht erkennbar,
  Grenze in `SPEC-300` Nr. 5; die Isolationsfälle halten sie.
- Keine Lesesicht der Policy — [slice-762](../done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Neuberechnung:** Fremde Aufträge, Vermerke und offene Urheber sind weder Kandidat noch Treffer, und die eigenen
      laufen (Q1 bis Q7).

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
| `blf/core/blf-engine/src/main/` (Leser von `RecalculationStore`: `RecalculationRunner.kt`, `RecalculationCatchup.kt`, `RecalculationBlockAccess.kt`, `RecalculationInputs.kt`, `RuleActivationWork.kt`, `RecalculationScheduler.kt`, `InitialCalculationProof.kt`, `RuleGraphCalculationPreview.kt`, `RecalculationRightCheck.kt`) | update | Eine Stelle vor dem Speicher verwirft fremde Aufträge, Vermerke und offene Urheber; sie behält den Zugang `PortableRecalculationBlocks` |
| `CheckedRecalculationStore.kt`, `CheckedStores.kt` in `blf-engine` | neu / update | Hülle um `RecalculationStore` neben denen aus slice-434; das Weiterlesen hinter fremden Zeilen steht einmal in `StoreAnswers` |
| `blf/core/blf-engine/src/test/`, `RuleActivationWorkTest.kt` in `blf-testing` | update / neu | Fälle zur Matrix mit einem Double, das die fremde Zeile einstreut |
| `harness/sensors/test.md` | update | Sensor-Beschreibung der neuen Fälle |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix; Stempel aus den Läufen |
| `docs/reviews/2026-12-25-slice-783-review.md` | neu | Bericht des Reviews |

**Zustandsraum:** Lesung (je Methode) × Zeile (eigene, fremde) × Stelle in der Seite (allein, gemischt, mehr fremde als
eine Gruppe).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Q1 | `due`, `find`, `findByCause` und `unfinished` liefern einen fremden Auftrag, allein und neben eigenen; bei `due` stehen vor dem ersten eigenen mehr fremde als eine Gruppe, auch bei jedem weiteren Aufruf | der fremde bleibt unberührt und unausgeführt; die eigenen laufen im selben Aufruf bis zur Gruppengröße; `more` stimmt für die eigenen | Unit | fremder Auftrag ausgeführt; allein gefiltert, die Grenze der Abfrage nicht verdoppelt; mehr eigene als die Gruppengröße geliefert; `more` nach fremden Zeilen bestimmt |
| Q2 | `findBlock`, `blocksOf` und `blocks` liefern einen fremden Vermerk | kein Vermerk; in der Seite kein Treffer und in keinem Cursor | Unit | fremder Vermerk hält die Berechnung auf |
| Q3 | `openCauses` und `unattachedCauses` liefern fremde offene Urheber; bei `unattachedCauses` zuerst eine volle Seite allein aus fremden, danach ein eigener, und eine volle Seite, deren letzte Zeile fremd ist | ihre Urheber gehen in keinen Auftrag ein; der eigene wird im selben Aufruf nachgeholt, jede Zeile genau einmal gelesen; kein `ScopeViolation` | Unit | fremder Urheber übernommen; Ende nach der Zahl der verbliebenen Zeilen; fremde Zeile unverändert als Cursor |
| Q4 | Log zu Q1 bis Q3 und Q6 | je Verstoß ein Eintrag ohne Kennung, Wert und Mandant | Unit | Eintrag fehlt; Kennung im Text |
| Q5 | Speicher mit `PortableRecalculationBlocks`: Vermerk mit einem Ausgangswert außerhalb von `TypedValue`, je beim Lesen, Schreiben und beim Nachweis der ersten Berechnung | wie ohne Prüfung vor dem Speicher | Unit | Hülle ohne diesen Zugang: `IllegalStateException` |
| Q6 | `openActivations` liefert einen fremden Aktivierungsauftrag, der vor dem eigenen an der Reihe wäre; je in `RULE_ACTIVATION` und in der Vorschau | der fremde bleibt unberührt, der eigene läuft; `more` stimmt; in der Vorschau gilt sein Typ nicht als ausstehend | Unit | fremder ausgeführt; Typ des fremden zählt in der Vorschau |
| Q7 | eine Seite oder `due` mit mehr Zeilen als verlangt; eine Seite, die zu einem schon gelesenen Cursor zurückkehrt, auch im Kreis über mehrere Seiten; derselbe Kreis aus eigenen Zeilen beim Nachholen (`RecalculationCatchup`) | `PERSISTENCE_UNAVAILABLE`, ein Logeintrag ohne Werte und Kennungen | Unit | je Verstoß nicht geprüft |

**Bauform** (Start, 2026-12-25): `MutationReadView`, die Hülle aus slice-762, umhüllt eine Lesesicht der Policy und
passt nicht auf `RecalculationStore`. Gemeinsam sind die Regeln in `StoreAnswers`: Verwerfen mit einem Logeintrag je
Lesung und das Weiterlesen einer Seite. Das Weiterlesen steht dort nun einmal (`ownPage`), auch für die Relationen aus
slice-434. Die Hülle steht in `CheckedRecalculationStore.kt`; jeder Leser umhüllt seinen Speicher im Konstruktor, wie
die Objektpfade. Es gibt sie in zwei Formen, mit und ohne `PortableRecalculationBlocks`. PostgreSQL bietet den Zugang,
deshalb hat jede Lesung eines Vermerks ihren Fall in beiden Formen.

**Beim Start gemessen:** Die Aufrufertabelle unten stimmt mit dem Stand `9fc83bcbd` überein. Dazu kommt
`RecalculationBlockNotes.kt`: Es schreibt mit `putPortableBlock` bzw. `putBlock` über `RecalculationBlockAccess` und
ruft `removeBlock`, liest aber nicht; es bekommt die Hülle von `RecalculationRightCheck`. `portableBlocks` hat keinen
Aufrufer; an der Hülle hält Q2 es. Q7 kommt hinzu: Das Weiterlesen hinter fremden Zeilen endete an einem Speicher, der
mehr Zeilen als verlangt liefert oder zu einem schon gelesenen Cursor zurückkehrt, zu früh oder nie; er gilt deshalb
nach `SPEC-441` Nr. 1 a) als ausgefallen. `ownPage` prüft das je Aufruf, `RecalculationCatchup` über seine Aufrufe.
Doppelte Kennungen, die Ordnung innerhalb einer Seite und eine eigene Zeile mit anderer Kennung als verlangt prüft die
Hülle nicht.
`BEO-ALL/benannt-statt-gebaut-ohne-traeger`: gesichtet, keine Zelle ohne Fall. Kein anderer Plan in `in-progress/`
ändert den Hauptquelltext von `blf-engine`.

**Mutationen gemessen** am Stand `931a4879c` in einer Wegwerfkopie (2026-12-25), mit den Test-Tasks von
`blf-engine` und, bei Q5 und Q6, `blf-testing`; ohne Mutation grün, jede Zeile rot:

| Zelle | Mutationen |
|---|---|
| Q1 | je für sich ungefiltert: `find`, `findByCause`, `due`, `unfinished`, `list`; Grenze von `due` nicht erhöht; `more` am Speicher ohne Hülle |
| Q2 | je für sich ungefiltert: `findBlock`, `blocksOf`, `blocks`, `findPortableBlock`, `portableBlocksOf`, `portableBlocks`; fremder Cursor bei `blocks` und `portableBlocks` |
| Q3 | `openCauses` und `unattachedCauses` ungefiltert; Ende nach den eigenen Zeilen; fremder Cursor |
| Q4 | Eintrag fehlt; Kennung im Text |
| Q5 | Hülle ohne `PortableRecalculationBlocks` |
| Q6 | `openActivations` ungefiltert, rot in `RULE_ACTIVATION` und in der Vorschau |
| Q7 | Zahl der Zeilen ungeprüft, bei Seiten und bei `due`; stehender Cursor endet still |
| Leser | je Klasse ohne Hülle: `RecalculationRunner`, `RecalculationCatchup`, `RecalculationScheduler`, `RuleActivationWork`, `RuleGraphCalculationPreview`, `InitialCalculationProof`, `RecalculationRightCheck` |

Das Double prüft den Mandanten des Cursors wie der Adapter.

**Nach dem [Review](../../../reviews/2026-12-25-slice-783-review.md)** verdoppelt `due` die Grenze der Abfrage, bis die
eigenen Aufträge die Gruppe füllen oder der Speicher weniger als verlangt liefert, und gibt höchstens die Gruppengröße
zurück. Mutationen gemessen am Stand `570bf7bf0` in einer Wegwerfkopie mit dem Test-Task von `blf-engine`; ohne
Mutation grün, jede rot:

| Zelle | Mutationen |
|---|---|
| Q1 | Grenze um eins oder um die Zahl der fremden erhöht; Grenze fest; fremde zählen für die Gruppe mit; Ergebnis ungefiltert; Ergebnis ohne Höchstzahl |
| Q7 | allein der letzte Cursor geprüft; Cursor ungeprüft; Zahl der Zeilen ungeprüft, bei Seiten und bei `due`; Cursor beim Nachholen ungeprüft |

Der Cursor für die nächste Lesung trägt den Schlüssel der letzten gelieferten Zeile, auch einer fremden, und den
eigenen Mandanten. Der Vertrag erlaubt das: Allein der Schlüssel zählt, und die Position braucht keinen Eintrag.

**Aufrufer von `RecalculationStore` in `blf-engine`** (Suche am 2026-12-25; beim Start zu wiederholen):

| Aufrufer | Ausgang |
|---|---|
| `RecalculationRunner.kt`: `due` beim Übernehmen und bei der Prüfung auf weitere Arbeit | Q1 |
| `RecalculationRunner.kt`: `find` an drei Stellen | Q1 |
| `RecalculationScheduler.kt`: `findByCause` | Q1 |
| `RecalculationScheduler.kt`: `blocksOf`, `portableBlocksOf` | Q2, Q5 |
| `RecalculationScheduler.kt`: `openCauses` an zwei Stellen | Q3 |
| `RecalculationInputs.kt`: `openCauses` | Q3 |
| `RecalculationCatchup.kt`: `unattachedCauses` | Q3 |
| `RuleActivationWork.kt`: `openActivations` | Q6 |
| `RuleGraphCalculationPreview.kt`: `unfinished`; `openCauses`; `openActivations`; Vermerk über `RecalculationBlockAccess` | Q1; Q3; Q6; Q2 |
| `InitialCalculationProof.kt`: `findBlock`, `findPortableBlock`; `openCauses` | Q2, Q5; Q3 |
| `RecalculationBlockAccess.kt`: `findBlock`, `blocksOf`, `findPortableBlock`, `portableBlocksOf`, `putPortableBlock`, `putBlock` | Q2, Q5 |
| `RecalculationRightCheck.kt`: Vermerke über `RecalculationBlockAccess` | Q2 |
| `RecalculationPriority.kt`: `completedSequences`, `recordCompletedSequence` | Ausnahme: Zahlen je Attribut ohne Mandant, nicht erkennbar (§1) |
| `insert`, `update`, `completeJob`, `removeBlock`, `addOpenCause`, `attachJobs`, `removeOpenCauses`, `updateActivation` | Ausnahme: Schreiben unter dem eigenen Mandanten; der Eingang stammt aus den geprüften Lesungen darüber |
| `blocks`, `portableBlocks`, `list`, `countPending`, `countQuarantined` | kein Aufrufer in `blf-engine`; `blocks` und `portableBlocks` an der Hülle: Q2; `list` ebenso: Q1 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 5: verwerfen, bevor etwas entsteht | Q1 bis Q3, Q6 |
| Nr. 5: Bestand, Seite und Cursor | Q1, Q2, Q3 |
| Nr. 5: Log | Q4 |
| Nr. 5: Grenze | Ausnahme: nicht erkennbar (§1) |
| `SPEC-441` Nr. 6 i): Vermerke mit jedem bestimmten Wert | Q5 |
| `SPEC-441` Nr. 1 a): vertragswidrige Antwort beim Weiterlesen | Q7 |
| DoD Neuberechnung | Q1 bis Q7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt in
`done/`; er legt mit `CheckedStores.kt` die Form fest. Kein Slice in `in-progress/` ändert den Hauptquelltext von
`blf-engine` (Ort: die Pläne in `in-progress/`), auch nicht
[slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
[slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) oder
[slice-777](../open/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md). Der Nutzer hat den Bau
nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-434. Das
[Planreview](../../../reviews/2026-12-25-slice-762-plan-review.md) und die
[Nachschau](../../../reviews/2026-12-25-slice-783-plan-nachschau.md) auf die Liste der Aufrufer sind eingearbeitet.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Vermerke und Urheber (Q2, Q3, Q5) gehen als eigener Slice direkt danach; Q6 bleibt
  bei Q1.
- `in-progress` → `open` (blockiert): Eine Zeile trägt an einer genannten Lesung keinen Mandanten; der Architect
  entscheidet, ob der Port ihn liefert.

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

- **Aufwand:** Bei einem fehlerhaften Adapter liest `due` hinter fremden Aufträgen mehrfach und sperrt sie bis zum
  Ende der Transaktion; die Aufträge anderer Mandanten warten so lange. Beim Verdoppeln sperrt `due` ebenso eigene
  Aufträge über die Gruppengröße hinaus, ohne sie zu liefern; sie bleiben unverändert fällig, und andere Worker
  überspringen sie bis zum Ende der Transaktion. — **Ausgang:** weiter offen und akzeptiert. Es setzt einen Adapter
  voraus, der fremde Zeilen liefert; der mitgelieferte tut das nicht. Die Übernahme ist eine kurze Transaktion ohne
  Berechnung, kein Auftrag geht verloren, und die Zahl der Lesungen wächst nur noch mit dem Logarithmus.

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

**Closure am 2026-12-25.** Die Neuberechnung verwirft Aufträge, Vermerke, offene Urheber und Aktivierungsaufträge eines
anderen Mandanten, bevor daraus etwas entsteht, und liest hinter ihnen weiter, sodass die eigenen laufen. Eine
vertragswidrige Seite ergibt `PERSISTENCE_UNAVAILABLE`.

- **E2E und Matrix:** Kein E2E-Lauf: Der Zweig ändert gegenüber `main` keine Datei nach `SPEC-542` Anm. 10 Nr. 7, die
  [Verifikation](../../../reviews/2026-12-25-slice-783-verifikation.md) bestätigt es. Die Matrix ist mit
  `make spec-abdeckung` neu erzeugt, 0 Befunde. Von `main` kamen danach allein Pläne.
- **Was hat funktioniert:** Eine Hülle im Konstruktor jedes Lesers genügt; die Klassen dahinter blieben unverändert. Das
  Weiterlesen steht mit `ownPage` einmal, auch für die Relationen aus
  [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md). Die Liste der
  Aufrufer aus der Nachschau des Plans stimmte beim Start.
- **Was ging anders als geplant:**
  - `MutationReadView` passte nicht auf `RecalculationStore`; gemeinsam sind allein die Regeln in `StoreAnswers`.
  - Das Weiterlesen selbst hatte Fehler. Ein Kreis aus fremden Seiten endete nie (Review F-1), und `due` erhöhte seine
    Grenze um die Zahl der fremden: 5000 fremde Aufträge kosteten bei Gruppengröße 1 5001 Lesungen (F-2). Jetzt endet
    jeder Kreis mit `PERSISTENCE_UNAVAILABLE`, und `due` verdoppelt die Grenze.
- **Review und Verifikation:** [Nachschau des Plans](../../../reviews/2026-12-25-slice-783-plan-nachschau.md)
  eingearbeitet, [Review](../../../reviews/2026-12-25-slice-783-review.md) frei,
  [Verifikation](../../../reviews/2026-12-25-slice-783-verifikation.md) frei. F-1 bis F-3 sind umgesetzt, V-1 steht in
  §6.
- **Lerneintrag, benannte Lücke:** Der Plan sagte, dass hinter verworfenen Zeilen weitergelesen wird, nicht, wann das
  endet und was es kostet. Eine Abwehr gegen einen fehlerhaften Adapter darf sich auf dessen übrigen Vertrag nicht
  verlassen; sie braucht ihre eigene Grenze.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Liest Code hinter vertragswidrigen Antworten weiter, nennt §3
  die Abbruchbedingung und die Zahl der Lesungen als eigene Zellen; ein Fall lässt den Speicher im Kreis antworten.
- **Verkörpert:** nichts.
- **Beobachtungs-Register:** neu
  [Weiterlesen ohne eigene Grenze](../observations/BEO-ALL/weiterlesen-ohne-eigene-grenze/evidence/slice-783.md) (F-1,
  F-2). `BEO-ALL/benannt-statt-gebaut-ohne-traeger` ohne Beleg: keine Zelle ohne Fall. F-3 und V-1 ohne Eintrag: im
  Slice genannt.
- **Folge-Slices:** keiner neu. Eine neue Lesung am Port geht ungeprüft durch die Hülle, bis diese sie nennt. Die Pläne,
  die solche Lesungen bauen, sind ergänzt:
  [slice-625](../open/slice-625-beitraege-eines-vermerks-speichern.md) und
  [slice-626](../open/slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md). Ebenso nennen
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md),
  [slice-637](../open/slice-637-portablen-zugang-zu-vermerken-verlangen.md) und
  [slice-777](../open/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md) die Hülle.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Der Beleg im Register liegt vor. Die Prüfung der
  Wellen-Closure steht aus.
- **Risiko aus §6:** weiter offen und akzeptiert; Ausgang dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make integration-test`; die Stempel gelten auf `678e64b24` weiter | `2215d411b` | 0 |
| `make process-proof-check`, `make test`, `make contract-test`, `make spec-abdeckung` | `7f7ebb0e9` | 0 |
| `make stempel-check`, `make gates` | `678e64b24` | 0 |
| `make gates` auf `main` | folgt nach dem Merge | folgt nach dem Merge |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
