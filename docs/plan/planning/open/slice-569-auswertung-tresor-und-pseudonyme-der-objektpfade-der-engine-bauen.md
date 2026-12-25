# Slice slice-569: Auswertung, Tresor und Pseudonyme der Objektpfade der Engine bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-172` · `SPEC-388` Nr. 1 d) · `SPEC-235` Nr. 3 · `SPEC-461` Nr. 2 und Nr. 6 ·
`SPEC-240` Nr. 1 · `SPEC-236` Nr. 2, Nr. 5, 5 c) und Nr. 8 · `SPEC-441` Nr. 2 e) · `SPEC-385` Nr. 7 d) ·
`SPEC-440` Nr. 4 a) · `SPEC-460` Nr. 3 c) und Nr. 7 c).

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)). **Datum:**
2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Stellen **Nr. 1, 2, 10 und 12 bis 16** der Tabelle in §1 von
[slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md), geschnitten bei
der
Einsortierung
nach [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 434c). Frage, Ist bei Aufnahme
und Erwartung für den Bau stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Ein Fall belegt jede Reaktion der Stellen Nr. 1 (Aufwand der Vorschau), Nr. 2 (ungültige Form im
Tresorverweis), Nr. 10 und 16 (Fehler eines Pfads, unbekanntes Attribut, Sammlung je skalarem Elementtyp), Nr. 12
(Reihenfolge der Freigaben), Nr. 13 (Ausfall des Tresors), Nr. 14 (Reihenfolge der Fragen und Zählungen) und Nr. 15
(Ganzzahl für ein berechnetes `DECIMAL`); wo die Festlegung vom Ist abweicht, folgt der Code ihr. Nr. 1, 14 und 15
bestätigen das Ist; Nr. 10 und 16 ändern es.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Stellen der Tabelle —
  [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) (Nr. 3, 4, 5,
  7, 17)
  und
  [slice-568](slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) (Nr. 6, 8, 9, 11, 18).
- Die Fälle von [slice-446](slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md),
  Nr. 5 dort (ungebundener Tresor) — sie bleiben dort; beide folgen derselben Festlegung in `SPEC-236` Nr. 5, und
  keiner setzt den Code des anderen voraus.
- Keine Änderung der Spezifikation — eine Lücke geht als Frage an die Spezifikation (Rückführung in §4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Stelle Nr. 1, 2, 10 und 12 bis 16 folgt der Code der Spalte „Erwartung für den Bau“ in
      [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) §1; eine
      Zeile,
      die das Ist bestätigt, ändert ihn nicht.
- [ ] Je dieser Stellen ein Fall mit seiner Spezifikationsstelle im KDoc und eine rote Mutation, die in einem eigenen
      Arbeitsbaum läuft (`AGENTS.md` §6). Zu Nr. 16 je skalarem Elementtyp ein Fall der Ordnung und ein Fall, in dem
      die Typprüfung ein `LIST`-Attribut am Ende eines solchen Pfads abweist; zum unbekannten Attribut die Zellen UA-1
      bis UA-3 aus §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; der Slice ändert sie nicht |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt` | update | Fehler eines Pfads beim Lesen, fehlender vorbereiteter Pfad, unbekanntes Attribut, Sammlung je skalarem Elementtyp (Nr. 10, 16) |
| `blf/core/blf-engine/src/main/` (Löschen, Tresor, `ObjectComponent`) | update | Tresorverweis, Freigaben, Ausfall des Tresors (Nr. 2, 12, 13); Nr. 1, 14, 15 ohne Änderung |
| `blf/core/blf-engine/src/test/` | update | Fälle zu den neun Stellen |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Unbekanntes Attribut des Zieltyps (Nr. 16),** F-5 aus dem
Bericht zum Kern von slice-302 (2026-12-23): Bei einem Pfad mit höchstens
einem Ziel liefert der `Evaluator` heute einen fehlenden Wert statt `EVALUATION_ERROR` (`SPEC-461` Nr. 6). Die Prüfung
beim Laden weist ein solches Paket vorher ab; die Fälle stellen deshalb das Pfadbild.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| UA-1 | Pfad mit höchstens einem Ziel, ein Attribut, das der Zieltyp im gelesenen Stand nicht führt; je einmal mit einem und ohne Ziel | `EVALUATION_ERROR`; ebenso, wenn der Ausdruck einen fehlenden Wert auffinge (`coalesce`) | fehlender Wert statt Fehler (so der heutige Code); Prüfung allein, wenn ein Ziel besteht | Unit |
| UA-2 | derselbe Pfad, ein geführtes Attribut ohne Wert und `id`; dazu ein geführtes Attribut ohne Ziel | fehlender Wert bzw. Kennung, kein Fehler | jeder fehlende Wert ist ein Fehler; `id` gilt als unbekannt | Unit |
| UA-3 | Sammlung mit unbekanntem Attribut, auch ohne Ziel | `EVALUATION_ERROR` wie im Ist | Prüfung der Sammlung entfernt | Unit |

Vor `next → in-progress` nennt §3 je Stelle die Zustandsmatrix aus ihrem Wortlaut (etwa Nr. 13: Tresoroperation —
Zählen, Freigeben, Lesen — × Ausgang — Ausnahme, `UNAVAILABLE`, `OUTCOME_UNKNOWN`) mit Erwartung und Mutation je
Zelle und die Satztabelle der zitierten Stellen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-568](slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) liegt in `done/`; beide ändern
den Hauptquelltext von `blf-engine`. Kein Slice in `in-progress/` ändert ihn (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Sammlung je Elementtyp (Nr. 16) verlangt eine Änderung der Typprüfung im
  Regelpaket außerhalb von `blf-engine`; sie geht in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lücke an einer der Stellen; sie geht als Frage an die
  Spezifikation.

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

- Nr. 10 ändert den Code eines fehlenden vorbereiteten Pfads von `PORT_NOT_CONFIGURED` auf `EVALUATION_ERROR`; Fälle
  anderer Module, die den alten Code erwarten, ändern sich mit, und ein Lauf mit Testumgebung kann betroffen sein (aus
  [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) §6). —
  **Ausgang:** bei
  Closure.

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

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` — jede Zelle der Matrix in §3 trägt eine Mutation.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
