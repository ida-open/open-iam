# Slice slice-762: Fremde Zeilen in Policy und Neuberechnung verwerfen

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
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)

**Berührte Spec-Stellen:** `SPEC-300` Nr. 5 und Nr. 6 · `SPEC-388` Nr. 1 · `SPEC-385` Nr. 5 · `SPEC-441` Nr. 1 b), Nr. 4
a) (2) und Nr. 6 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Liefert ein Speicher oder die Lesesicht eine Zeile eines anderen Mandanten, entsteht aus ihr weder ein Recht
noch eine Neuberechnung.

**Herkunft:** Befund F-3 des [Planreviews zu slice-434](../../../reviews/2026-12-25-slice-434-plan-review.md).
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) verwirft solche
Zeilen auf den
Objektpfaden; hier folgen die beiden Wege daneben.

**Ist, gelesen am 2026-12-25:** `ModelPath` und `ModelEvaluation` in `blf-policy` lesen Objekte und Beziehungen der
Lesesicht, ohne ihren Mandanten zu prüfen. Die Leser von `RecalculationStore` in `blf-engine` übernehmen Aufträge,
Vermerke und offene Urheber ebenso.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Objektpfade und keine Änderung an `MutationReadView` —
  [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md).
- Keine Anzahl, die der Adapter bildet (`count` der Lesesicht, `countPending`, `countQuarantined`) — nicht erkennbar,
  Grenze in `SPEC-300` Nr. 5; die Isolationsfälle halten sie.
- Kein `restrictedToReadable` und keine Prüfwerte — die Slices, die diese Ports bauen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Policy:** Die Entscheidung folgt keiner fremden Beziehung und verwendet keinen Wert eines fremden Objekts (P1
      bis P6).
- [ ] **Neuberechnung:** Fremde Aufträge, Vermerke und offene Urheber sind weder Kandidat noch Treffer (Q1 bis Q4).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/main/` (`ModelPath.kt`, `ModelEvaluation.kt`, `ModelRightsChangeGuard.kt`, `MutationModelComparison.kt`) | update | Eine Stelle vor der Lesesicht verwirft fremde Objekte und Beziehungen und liest die Seite weiter; `ModelPath` liest keine Zwischenobjekte; `MutationModelComparison` meldet ein erreichtes Objekt, dessen Attribut es braucht und das in beiden Bildern fehlt |
| `blf/core/blf-engine/src/main/` (Leser von `RecalculationStore`: `RecalculationRunner.kt`, `RecalculationCatchup.kt`, `RecalculationBlockAccess.kt`, `RecalculationInputs.kt`, `RuleActivationWork.kt`) | update | Eine Stelle vor dem Speicher verwirft fremde Aufträge, Vermerke und offene Urheber |
| `blf/core/blf-policy/src/test/`, `blf/core/blf-engine/src/test/` | update / neu | Fälle zur Matrix mit einem Double, das die fremde Zeile einstreut |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix; Stempel aus den Läufen |

**Zustandsraum:** Weg (Kennung, Seite) × Zeile (eigene, fremde) × Stelle in der Seite (allein, gemischt, volle Seite
fremder Zeilen).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | die einzige Beziehung eines Wegs ist fremd; daneben ein Weg mit eigener | der erste Weg gibt kein Recht, der zweite schon | Unit | fremde Beziehung verfolgt |
| P2 | Entscheidung über einen Weg aus zwei eigenen Beziehungen; das Zwischenobjekt ist a) fremd, b) nicht vorhanden; je mit einer Erlaubnis und einem Verbot über den Weg | wie mit vorhandenem Zwischenobjekt: Das Verbot trifft zu, die Erlaubnis auch; das Zwischenobjekt wird nicht gelesen | Unit | Weg endet am fehlenden Zwischenobjekt: Das Verbot läuft leer |
| P3 | Lesesicht liefert zur Kennung von Subjekt, Ressource bzw. Ziel ein fremdes Objekt | Entscheidung wie bei einer unbenutzten Kennung, nie `ALLOW` | Unit | je Lesung: Objekt verwendet |
| P4 | volle erste Seite allein aus fremden Beziehungen, danach eine eigene, die ein Verbot trägt | das Verbot trifft zu | Unit | gekürzte Seite gilt als Ende |
| P5 | Prüfung auf Vorteile mit fremder Beziehung | gleicher Ausgang wie ohne sie | Unit | fremde Beziehung zählt als Vorteil |
| P6 | Prüfung auf Vorteile: Eine geänderte Beziehung erreicht über einen Weg ein Objekt, dessen Attribut die Bedingung der Regel als `resource.*` oder `target.*` liest; es ist a) fremd, b) weder vorher noch nachher vorhanden; Gegenprobe: in derselben Änderung angelegt bzw. gelöscht | a) und b) `POLICY_UNAVAILABLE`, auditiert, nichts geschrieben, bei a) ein Logeintrag nach Q4; Gegenprobe: Ausgang nach `SPEC-386` Nr. 4, kein Ausfall | Unit | Attribut gilt als fehlender Wert: Der Befehl gelingt; angelegtes Objekt gilt als Verstoß |
| Q1 | `due`, `find`, `findByCause` und `unfinished` liefern einen fremden Auftrag, allein und neben eigenen | der fremde bleibt unberührt und unausgeführt, die eigenen laufen; die Gruppe endet nicht vor der letzten eigenen | Unit | fremder Auftrag ausgeführt; gekürzte Gruppe gilt als Ende |
| Q2 | `findBlock`, `blocksOf` und `blocks` liefern einen fremden Vermerk | kein Vermerk; in der Seite kein Treffer und in keinem Cursor | Unit | fremder Vermerk hält die Berechnung auf |
| Q3 | `openCauses`, `unattachedCauses` und `openActivations` liefern fremde Zeilen | ihre Urheber gehen in keinen Auftrag ein | Unit | fremder Urheber übernommen |
| Q4 | Log zu P1, P6 a) und Q1 | je Verstoß ein Eintrag ohne Kennung, Wert und Mandant | Unit | Eintrag fehlt; Kennung im Text |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 5: verwerfen, bevor etwas entsteht | P1 bis P6, Q1 bis Q3 |
| Nr. 5: Bestand, Seite und Cursor | P4, Q1, Q2 |
| Nr. 5: Log | Q4 |
| Nr. 5: Grenze | Ausnahme: nicht erkennbar (§1) |
| Nr. 6: Antwort wie für eine unbenutzte Kennung | P3 |
| `SPEC-441` Nr. 1 b) | P2, P6 |
| DoD Policy / Neuberechnung | P1 bis P6 / Q1 bis Q4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt in
`done/`; er legt die
Form des Verwerfens fest. `SPEC-441` Nr. 1 b) steht auf `main`. Kein Slice in `in-progress/` ändert den Hauptquelltext
von `blf-engine` oder `blf-policy` (Ort: die Pläne in `in-progress/`). Das Planreview liegt unter `docs/reviews/` und
ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Policy und Neuberechnung werden je ein Slice.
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

- **Aufwand:** Das Weiterlesen hinter fremden Zeilen kostet Lesungen; bei einem fehlerhaften Adapter kann die Policy an
  ihre Zeitgrenze stoßen und verweigert dann. — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-policy` und
`blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
