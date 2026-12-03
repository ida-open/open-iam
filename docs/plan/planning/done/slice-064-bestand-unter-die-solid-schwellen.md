# Slice slice-064: Bestand unter die Schwellen von solid-check

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)
(Scope); [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** `SPEC-077` · `SPEC-080` · `SPEC-178` · `SPEC-179`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-064`)

**Autor:** Claude Code (Implementer von slice-005). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die sieben Funktionen, die `make solid-check` heute nur über befristete Ausnahmen besteht, liegen unter den
Schwellen; die Ausnahmen `AUS-001` bis `AUS-007` sind aus `tools/repo/solid/ausnahmen.txt` entfernt, und das Gate
bleibt grün.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung der Schwellen in `tools/repo/solid/detekt.yml` — jede Lockerung braucht eine ADR (`AGENTS.md` §3.6);
  ein anderer Vorgang.
- Fachliches Verhalten der umgebauten Funktionen — der Umbau ändert Struktur, nicht Ergebnis; die vorhandenen Tests
  der Module halten es.
- Neue Befunde außerhalb der sechs Dateien mit Ausnahme — sie hält `make solid-check` selbst. In diesen sechs Dateien
  deckt eine Ausnahme jeden Befund ihrer Regel, auch einen neuen, bis sie entfällt (§6).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Befunde der Ausnahmen `AUS-001` bis `AUS-007` sind behoben: `make solid-check` ohne diese Zeilen in
      `tools/repo/solid/ausnahmen.txt` endet mit Exit 0
      ([LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)).
- [x] `make test` grün mit gefahrenen Einheiten der umgebauten Module; kein Test geändert, der Verhalten festhält.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die nächste Welle-Closure.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresStores.kt` (`append`) | refactor | `AUS-001`, Länge |
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` (`typeOf`) | refactor | `AUS-002`, Komplexität 28 |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/JsonReader.kt` (`number`) | refactor | `AUS-003`, Komplexität 22 |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt` (`rule`, `process`) | refactor | `AUS-004`, Komplexität 16 und 18 |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt` (`run`) | unverändert | `AUS-005` deckte keinen Befund, Zeile entfernt |
| `referenzanwendung/src/messung/kotlin/io/github/pt9912/openiam/referenzanwendung/messung/Steuerung.kt` (`messen`) | refactor | `AUS-006` und `AUS-007`, Komplexität 17, Länge 89 |
| `tools/repo/solid/ausnahmen.txt` | update | die sieben Zeilen entfallen |

- Je Funktion Teilfunktionen oder eine Tabelle statt verzweigter `when`-Kaskaden; Befund und Messwert stehen in
  `make solid-check` (Bericht unter `build/reports/solid-check/`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): frei; spätestens so, dass der Slice vor dem Ablauf der Ausnahmen am 2027-03-31
in `done/` liegt. Danach ist `make gates` rot (`ARCH-NEG-06`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Umbau braucht mehr als einen Lauf; dann je Modul ein
  Slice.
- `in-progress` → `open` (blockiert): Ein Umbau verlangt eine Änderung an einem Port oder an der Spezifikation.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, `tools/repo/solid/ausnahmen.txt` führt keine der sieben Zeilen, Review-Report und Closure-Notiz liegen
vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Funktion lässt sich nicht sinnvoll teilen. Dann braucht sie eine neue Ausnahme mit neuer Genehmigung durch den
  Menschen, keine Lockerung der Schwelle (`AGENTS.md` §3.6). — **Ausgang:** entfallen; jede der sechs Funktionen ließ
  sich teilen, keine neue Ausnahme.
- Der Umbau ändert Verhalten, das kein Test hält. — **Ausgang:** weiter offen für `Steuerung.messen` (nur `make
  skalierungsmessung` fährt sie, kein Gate, kein Unit-Test); entfallen für `PostgresAuditLog.append`,
  `JsonReader.number` und `RuleChecker`, ihre neuen Fälle sind unter Mutation rot.
- Der Slice liegt am 2027-03-31 nicht in `done/`; dann ist `make gates` rot. — **Ausgang:** entfallen; der Slice liegt
  vor dem 2027-03-31 in `done/`.
- Bis die Ausnahmen entfallen, deckt jede die ganze Datei für ihre Regel: Ein neuer Befund derselben Regel in einer der
  sechs Dateien bleibt ohne Meldung (`PASS` mit `exceptionId`). Der Bericht nennt ihn mit Zeile; das Review des
  ändernden Slice hält ihn. — **Ausgang:** entfallen; `solid-check` meldet 0 Befunde ohne Ausnahme, auch keinen neuen
  in den sechs Dateien.
- `AUS-005` (`OrderProcessor.kt`, Komplexität) erscheint im Bericht von `solid-check` auf dem Stand der Verifikation von
  `slice-113` nicht (`befunde.txt` nennt `AUS-001` bis `AUS-004`, `AUS-006`, `AUS-007`); `run` blieb dort unverändert,
  die Ursache ist nicht geklärt. Der Slice prüft vor dem Umbau, ob die Ausnahme noch einen Befund deckt. —
  **Ausgang:** entfallen; `run` liegt unter der Schwelle, `solid-check` meldet auch nach Änderungen anderer Slices
  keinen Befund; die Ursache der früheren Ausnahme blieb ungeklärt und trägt nichts.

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

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext. Die Fälle zu
  `PostgresAuditLog.append`, `JsonReader` und `RuleChecker` sind unter Mutation rot (19 von 20; die 20. ist
  äquivalent). Die drei Durchstich-Targets enden auf `main` (41a416fa) mit Exit 0, `make gates` mit Exit 0.
- **Was ging anders als geplant:** `AUS-005` deckte keinen Befund; `OrderProcessor.run` blieb unverändert, die Zeile
  entfiel in einem eigenen Commit. Der Review fand M-1 (kein Fall zu Reihenfolge und Folgenummer von `append`) und
  L-2 (Lücken bei Exponent und Typprüfung); die Fälle stehen. M-2 (`Steuerung.messen` ohne Unit-Test) bleibt offen.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-064-review.md); die Verifikation (Subagent) fand als
  MEDIUM den fehlenden Beleg der Durchstiche auf `main`, hier geliefert, und als LOW die §3-Zeile und die
  DoD-Häkchen, hier nachgezogen.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Umbau ohne
  Verhaltensänderung braucht vor dem Umbau je Funktion einen Fall, der unter Mutation der Reihenfolge rot wird; bei
  `append` fehlte er und wurde erst vom Review verlangt. Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`.
- **Beobachtungs-Register (`../observations/`):** keine neue Beobachtung; `BEO-ALL/tragende-stelle-ohne-fall` traf
  M-1 und ist im Slice geschlossen.
- **Folge-Slices:** keine; M-2 hat als Trigger „ein Slice ändert `Steuerung.messen`“ und trägt dann einen Fall.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/waechter-vor-dem-bestand` ist der Anlass dieses Slice;
`BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
