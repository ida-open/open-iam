# Slice slice-312: Produktive Prozessausdrücke an den Schrittstand binden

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
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0021](../../adr/0021-workflow-engine.md).

**Berührte Spec-Stellen:** SPEC-186 · SPEC-401 Nr. 4 a) (2) · SPEC-457, auch Nr. 6 h) · SPEC-460 · SPEC-461 · SPEC-462.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Prozessdefinitionen verwenden die spezifizierten Ausdrücke am Schrittstand. Frühere
Regelergebnisse und Werte vom auslösenden Objekt liefern typgeprüfte Eingaben für spätere Schritte.

**Abgrenzung**

- [Slice 303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) liefert die Regelwirkungen
  und den gemeinsamen Compiler für betroffene Regeleffekte.
- [Slice 543](../done/slice-543-standwahl-ohne-eigenaenderungen.md) trägt die Auswahl der Prozessbasis,
  [Slice 545](../done/slice-545-eigenaenderungen-mit-positionsbelegen.md) ihre Ergänzung um Eigenänderungen.
  Dieser Slice bindet die Eingaben an den für den Schritt gewählten Stand.
- [Slice 297](slice-297-registrierte-prozess-activities-ausfuehren.md) trägt die Ausführung und
  die Laufzeitgrenze der Activity.
- [Slice 566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liefert die
  tatsächlich gebundene
  Relationspfad-Herkunft für die bereits ausführbare `DECIDE`- und Befehlsauswertung samt der dafür nötigen
  minimalen Paket-/Checker- und Auslöserbindung, persistierten Ergebnisursachen und ihrer Weitergabe am Weg.
  312 baut auf ihrem integrierten und verifizierten Stand den vollständigen Prozessausdrucks-/Compilervertrag
  einschließlich `result` und der vollständigen Typ-/Pfadabnahme. Die schon gelieferten Prozesslesungen und
  ihre Herkunft bleiben an sämtlichen hier tatsächlich angeschlossenen Schrittwerten wirksam.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der Prozesscompiler erlaubt `result` für einen früheren `EVALUATE_RULE` und die typisierten
      `resource`-Pfade aus SPEC-460. Eine falsche Schrittkennungsart, eine Vorwärtsreferenz und `result`
      außerhalb der Prozessdefinition liefern den spezifizierten Fehler mit Pfad. Die Prüfung pseudonymisierter
      Attribute aus
      [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md)
      gilt auch für Ausdrücke mit `result`.
- [ ] `EVALUATE_RULE` und `APPLY_COMMAND` verwenden dieselbe Typ- und Pfadsemantik. PostgreSQL belegt den
      Objektbezug am Schritt, einen tatsächlich gelesenen Relationswert und den beibehaltenen Eingabetyp
      bis zum regulären Befehlsaufruf. Ein vorhandenes `result` folgt dem gespeicherten Regelergebnis,
      auch bei der erneuten Auswertung gespeicherter Eingaben mit `evaluateRecorded` (R-1). `SEC-53` (n) läuft mit
      `result` im Feld (R-2).
- [ ] Ein noch nicht ausgeführter früherer Schritt liefert einen fehlenden Ausdruckswert. Ein verlangtes
      Befehlsfeld mit fehlendem Wert führt nach SPEC-462 Nr. 4 zu `EVALUATION_ERROR` ohne Fachwirkung.
      Der gültige Pfad unterscheidet ein weggelassenes optionales Feld und einen ausgewerteten Wert.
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
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Paketmodell, `RuleChecker`, `Evaluator` und `StepEvaluation` | Update | Prozessausdrücke und Schrittwerte. |
| `ProcessStepEvaluation.kt`, `RecordedFieldEvaluationTest.kt` (`blf-engine`, aus slice-617) | Update | `evaluateRecorded` wertet `result` aus den übergebenen `results` aus (R-1). |
| PostgreSQL-Durchstich | Update | Paketannahme, Regelergebnis, Relation und produktive Befehlsfelder. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

**Zelle zur erneuten Auswertung.**
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) hält je eigener
Schreibung die Eingaben fest und nennt diesen Slice als Träger für `results` in der Engine.

| Zelle | Aufbau | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R-1 Erneute Auswertung mit `result` | Ein Befehlsfeld wählt seinen Wert nach dem Ergebnis eines früheren `EVALUATE_RULE`. `evaluateRecorded` erhält `results` mit wahr, eigener Lauf mit falsch, eigener Lauf ohne den Eintrag; weitere Lesungen gibt es nicht | Der Wert folgt je Lauf dem übergebenen Ergebnis und gleicht dem des regulären Schritts mit demselben Ergebnis. Ohne Eintrag ist `result` ein fehlender Wert; ergibt das Feld so keinen Wert, `EVALUATION_ERROR` | Unit | `results` wird nicht übergeben; ein fehlendes Ergebnis gilt als falsch; die Regel wird am heutigen Stand neu ausgewertet |
| R-2 `SEC-53` (n), Feld | Aufbau von N1 aus [slice-644](slice-644-szenarien-zu-nicht-verwendeten-staenden-frueherer-schritte.md); ein Feld des zweiten Schritts liest das Regelresultat mit `result` | `OWN_ADVANTAGE_REJECTED`, keine Rolle; mit X statt U trägt U die Rolle | E2E | `result` im Feld ohne Urheber |

Die vollständige `result`-Semantik aus §2 übernimmt nach gemeinsamer Prüfung und Freigabe den in 566
integrierten neutralen Herkunftsvertrag nach
[ADR-0151](../../adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) und den gespeicherten
Ergebnisbezug nach SPEC-124.
Die regulären Unit- und PostgreSQL-Fälle der vorhandenen bzw. neuen Prozessausdrucksträger beobachten `result`
aus dem tatsächlich gespeicherten Ergebnis mit seiner vollständig gebundenen gültigen `CauseSet`-Menge. Die
neutrale Bindung trägt die tatsächlich ausgewerteten früheren Ergebnisbezüge; ein bekanntes oder unbekanntes
vorheriges Ergebnis gibt seine jeweils geschuldete Menge weiter. Ein belegbar noch nicht ausgeführter früherer
Schritt trägt keinen Ergebnisursachenbeitrag; die bereits zugesagte Fehlwertsemantik gilt. Eine tatsächlich
konstante Auswertung trägt ihren bekannten leeren Ausdrucksbeitrag samt der geltenden fachlichen Root-Lesung.
Die gemeinsame Ausdrucks-/Befehlsprüfung hält die vorhandenen Typ-, Pfad-, Entscheidungs- und Positionsbelege,
reguläre Fachwirkung und gespeicherte Ursachen am vollständigen integrierten Produktpfad. Die vollständigen
ursprünglichen Fälle in §2 bleiben verbindlich.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 278 und Slice 303 stellen den produktiven Schrittpfad und
seine Entscheidungsregeln bereit.
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) liegt in `done/`; R-1
braucht dessen `evaluateRecorded`. Die für die geprüften Feldtypen benötigten Ausdrucksfamilien sind angebunden. Der von
566 integrierte und unabhängig nachgewiesene Leser- und Herkunftsstand ist über 302/303 vorhanden. Nach 303 besitzt 312
zuerst die gemeinsamen Dateiänderungen an `Evaluator.kt`, dem Paket-/Regelchecker-Bestand und `StepEvaluation`. Die
vollständig angebundene `result`-Auswertung und die vollständige Typ-/Pfadprüfung verwenden die bestehende interne
Herkunftsübergabe und die gespeicherten Ergebnisursachen. Der integrierte Produktstand von 312 wird danach an 304
übergeben; die Runtime-Integration in diesen gemeinsamen Dateien folgt erst dieser Übergabe.

**Rückführungen**

- `in-progress` → `next`: Ein für den Nachweis erforderlicher Ausdruckstyp braucht seine vertikale Typanbindung.
- `in-progress` → `open`: Das frühere Regelergebnis oder dessen Objektstand ist aus dem Produktpfad nicht lesbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein fehlender Schrittwert könnte als falsche Bedingung oder als gültiges Befehlsfeld ankommen.
  **Ausgang:** bei Closure.
- Eine eigene Prozessauswertung könnte von der gemeinsamen Semantik für Relationspfade abweichen.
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
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
