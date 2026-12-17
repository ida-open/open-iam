# Slice slice-057: Entscheiden auf dem Stand des Ereignisses

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) (Scope);
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0021](../../adr/0021-workflow-engine.md).

**Berührte Spec-Stellen:** `SPEC-462` · `SPEC-457` · `SPEC-454` · `SPEC-401` · `SPEC-124` · `SPEC-386` · `SPEC-123` ·
`SPEC-309` · `ARC-004` · `ARC-087`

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

**Bedrohung, im Wortlaut** (Grenze `ARC-004` mit `ARC-087`; Eigenschaft, die sie verletzt: die Prüfung auf Vorteile
der auslösenden Person nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), Fall `SEC-53`
zu `THR-046`): Eine Prozessinstanz liest das auslösende Objekt beim Schritt, nicht beim Ereignis, und trägt dabei die
Urheber ihres Ereignisses. Beispiel: P1 setzt die Abteilung von P2 auf `vertrieb`, Instanz I1 entsteht mit den
Urhebern {P1}. Bevor I1 entscheidet oder wirkt, setzt P2 sich selbst zurück auf `berichte`; Instanz I2 entsteht mit
{P2}. I1 liest jetzt `berichte`, entscheidet „zutreffend“ und weist P2 die Rolle zu, geprüft allein gegen {P1}; I2
findet die Zuweisung vor und endet mit `NO_EFFECT` statt `OWN_ADVANTAGE_REJECTED`. Das Fenster reicht vom Ereignis bis
zum Befehl, über einen Warteschritt bis zu dessen Frist. Dazu kommt die Folge derselben Ursache ohne zweite Person:
Wirkt eine frühere Instanz nach einer späteren, bleibt eine Rolle stehen, deren Regel nicht mehr zutrifft.

**Ziel:** Der fällige Befehl wählt nach [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md)
zwischen dem gesperrten Stand mit belegter Fremdherkunft und der dauerhaften Ereignisgrundlage mit belegten
Eigenänderungen. Ein früher N-Schritt erhält seine Wirkung und lässt die Ereignisgrundlage für den nächsten
Befehl verfügbar. Die Wahl und ihre Sperren verhindern die Zuweisung aus dem Beispiel.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Objekte, die eine Regel über Relationen liest, und andere Auslöser als `ObjectChanged.v2` — `slice-061`.
- Prüfung auf Vorteile über den Weg hinaus, den die Instanz geht (`SPEC-386`, `SPEC-404`) — `wave-005-iam`.
- Anlage der Instanzen über einen Vertrag für alle Schreiber — [ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5,
  `slice-071`.
- Ablage und Lesen der Versionsherkunft liefert
  [Slice 295](../done/slice-295-herkunft-von-objektversionen-bewahren.md).
  Dieser Slice erzeugt Positions- und Wegbelege für Prozessschreibungen und verwendet sie bei der Kandidatenwahl.
- Die eigenständig lieferbare Katalogprüfung der Rückkehrbereiche trägt
  [Slice 313](../done/slice-313-rueckkehrbereiche-bei-der-paketzulassung-pruefen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `APPLY_COMMAND` bildet beide Kandidaten nach SPEC-401 mit dem Versionsherkunftsvertrag und schreibt
      Prozessbelege für die eigene Mutation. Das Beispiel aus §1 endet in beiden Reihenfolgen ohne Zuweisung
      an P2 und mit `OWN_ADVANTAGE_REJECTED` für I2. Gegenfälle trennen K-1 nach einem konsumierten Warteereignis,
      K-2 mit fremd beeinflusstem Wert oder Wegbedingung, die gültige Eigenwirkung und den N-Fallback.
- [ ] Wegwechsel, Folgeinstanz und Audit sind atomar mit den Sperren nach SPEC-386 Nr. 6. Die Fälle unterscheiden
      Replay, neue relevante Fremdänderung und unveränderte Rückwechselgrundlage. Herkunftslücke mit Endfehler
      und vorübergehender Lesefehler haben getrennte Ausgänge. Dies trägt den offenen Lesebeleg zu CO-008 R-15
      sowie die übergreifende Sperrfolge beim Rollenentzug zu R-16.
- [ ] Fälle mit erzwungener Reihenfolge laufen am produktiven `advance`, mit gezielten Gegenproben und
      `make e2e-embedded` sowie `make keycloak-e2e-embedded` nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Zwei Kandidaten und Wahl beim Befehl, Sperre, Wegwechsel |
| `blf-api`: neuer Vertrag `ProcessCandidateEvaluation` mit `CandidateSubject`, `CandidateStepInputs`, `CandidateDependencies`, `CandidateRead`; `ProcessCandidateCommandHandler` | ergänzen | Kandidaten-Auswertung mit Positionsbelegen nach SPEC-457 Nr. 5, Vorbereiten und Anwenden nach SPEC-401 Nr. 3 b) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriter.kt` | update | Versionsherkunft lesen und Feld- und Wegbelege der Prozessschreibung erzeugen (SPEC-441 Nr. 4 f)) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessRelationCommands.kt` | update | `prepare` und `apply` der Relationsbefehle |
| `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt` | update | Bindung des geschützten Rollenbefehls an die übergreifende Sperrfolge nach `SPEC-386` Nr. 6 |
| `referenzanwendung/src/durchstich/` | neu | Fälle aus §2 mit erzwungener Reihenfolge |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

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

Der Prozess liest die Herkunft über den Vertrag aus
[Slice 295](../done/slice-295-herkunft-von-objektversionen-bewahren.md).
Er unterscheidet regulär gelöschte Ereignisversionen, historisch fehlenden Herkunftsbeleg
und vorübergehende Lesefehler. Die gemeinsame Schrittausführung aus
[Slice 278](../done/slice-278-produktive-prozessports-anbinden.md) hält Lease und Command-ID.
K-1 und K-2 prüfen die tatsächlich gelesenen Positionen sowie die Wegbedingung. Die Sperrfolge
gilt vor der Kandidatenauswertung. Nur der gewählte Befehl erzeugt eine Fachwirkung.
Die Kandidatenauswertung verwendet den Vertrag aus SPEC-457 Nr. 5. Der bestehende Aufruf und der
JVM-Vertrag von `StepInputs` bleiben für bisherige Aufrufer erhalten.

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
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) ist nachgezogen. Der Start wartet
auf den abgeschlossenen
[Slice 295](../done/slice-295-herkunft-von-objektversionen-bewahren.md) für die Versionsherkunft.
Beim Startabgleich müssen der produktive Prozesspfad aus
[Slice 278](../done/slice-278-produktive-prozessports-anbinden.md) und der geschützte Einzelbefehl aus
[Slice 300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) aufrufbar sein.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein zusätzlicher erforderlicher Portvertrag braucht einen eigenen Lieferwert.
- `in-progress` → `open` (blockiert): Der nachgezogene Herkunftsvertrag lässt einen für die Auswahl erforderlichen
  Beleg offen oder der geschützte Rollenbefehl fehlt.

Die Katalogprüfung trägt Slice 313. Der
[Review-Bericht zur vorbereiteten Kandidaten-Lesesicht](../../../reviews/2026-12-09-slice-057-code.md)
benennt die noch ausstehende JVM-kompatible Ergebnisbindung dieses Prüfschnitts.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Für K-1 und K-2 steht der produktive Schritt- und Warteereignispfad aus
[Slice 278](../done/slice-278-produktive-prozessports-anbinden.md) bereit.
Die Paketzulassung aus [Slice 313](../done/slice-313-rueckkehrbereiche-bei-der-paketzulassung-pruefen.md)
und die echten geschützten Rollenbefehle aus
[Slice 300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) sind eingebunden.
DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Sperre des Objekts beim Befehl erzeugt Konflikte mit Mutationen desselben Objekts unter Last — **Ausgang:** bei
  Closure, mit dem beobachteten Wert.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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
