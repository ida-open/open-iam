# Slice slice-701: Doku-Weg am Ende eines Agentenlaufs

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle).

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)

**Berührte Spec-Stellen:** `SPEC-054` „Stufen vor dem Release“ — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Commit, der seit dem letzten grünen `make gates` allein Dokumentation ändert, hält das Ende eines
Agentenlaufs nicht mehr auf. Beim Push zählt der geprüfte Inhalt, auch wenn er beim Gate-Lauf noch nicht committet war.

**Herkunft:** Der Operator hat am 2026-12-23 verlangt, dass reine Doku-Änderungen kein `make gates` brauchen, und den
Bau freigegeben. Der Text steht in `SPEC-054`; eine ADR braucht es nicht.

**Ist im Code:** Der Push-Hook hat den Doku-Weg mit dem Stand von `main` auf dem Remote und dem gestempelten HEAD als
Basis. Der Stop-Hook kennt ihn nicht: Jeder neue HEAD mit abweichendem Hash blockiert. Der Nachweis hält den Hash und
den HEAD fest, nicht den geprüften Inhalt; nach einem Code-Commit hinter dem Gate-Lauf gilt deshalb auch ein folgender
Doku-Commit als Code.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an `tools/harness/working-tree-hash.sh`: Der Hash bleibt der erste Weg beider Hooks.
- Keine Änderung an `repo.mk`: Die Datei ist Eingang jeder gestempelten Einheit, und der Slice braucht sie nicht. Den
  Hilfetext von `make pre-push-probe` zieht `slice-702` nach, der sie ohnehin ändert.
- Keine weitere Dateiart im Doku-Weg: Die Menge steht in `SPEC-054`, und `make gates` liest die übrigen Dateien.
- Kein `make docs-check-host` im Stop-Hook: Nach `SPEC-054` läuft es erst beim Push.
- Kein Stempel für die Dokuprüfung — `slice-702`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Gemeinsame Prüfung:** `tools/repo/doku-weg.sh` trägt `modus_grund` und `basis_versuch`; beide Hooks rufen sie,
      keiner führt eine eigene Fassung. `record-gates.sh` hält den geprüften Inhalt als git-Tree fest.
- [ ] **Beide Hooks:** Der Stop-Hook lässt den Doku-Weg zu, der Push-Hook nimmt den geprüften Inhalt als Basis; S1 bis
      S11 sind grün, ihre Mutationen rot.
- [ ] **Texte:** Kopfkommentare der beiden Hooks und von `record-gates.sh`, `harness/README.md`,
      `.claude/commands/implement-slice.md` und `.claude/commands/close-welle.md` beschreiben beide Wege.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in `make pre-push-probe` und wird unter ihrer Mutation rot, in einer Wegwerfkopie
      auf committetem Stand. Das Target ist kein Gate: §7 nennt Exit und Commit des Laufs. Die bestehenden Fälle bleiben
      grün; allein die Fälle 13 und 15 stellen den Stand künftig ohne Tree.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Kein E2E: Keine Datei aus §3 ist Auslöser nach `SPEC-542` Anm. 10 Nr. 7, auch nicht über den Rahmen nach
      `SPEC-513` Anm. 6 Nr. 3. Kommt eine dazu, fährt die Closure alle E2E-Targets auf dem Stand für `main`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| `tools/repo/doku-weg.sh` | neu | `modus_grund` und `basis_versuch` aus dem Push-Hook; Basis ist ein Commit oder ein Tree |
| `tools/harness/record-gates.sh` | update | Tree des Arbeitsbaums samt neuer, nicht ignorierter Dateien nach `.harness/state/gates-passed.tree`, über einen eigenen Index; der Index des Aufrufers bleibt unberührt. Der alte Eintrag fällt vorher weg |
| `.claude/hooks/stop-require-gates.sh` | update | Vor dem Blockieren, außer im strengen Modus: Doku-Weg gegen den Tree, dann gegen den gestempelten HEAD |
| `.githooks/pre-push` | update | Funktionen aus `doku-weg.sh`; zweite Basis ist der Tree, ohne ihn der gestempelte HEAD |
| `tools/repo/pre-push-probe.sh` | update | S1 bis S11, für beide Hooks; der Nachweis kommt aus dem echten `record-gates.sh` |
| `harness/README.md` §Sensors | update | Zeile `make pre-push-probe` und der Absatz zum Push-Hook |
| `.claude/commands/implement-slice.md`, `.claude/commands/close-welle.md` | update | Absätze zu Gate-Nachweis und Stop-Hook: Ein Commit allein mit Doku geht frei |

**Rangfolge der Basen:**

- **Stop-Hook:** gleicher HEAD oder gleicher Hash frei; sonst Tree, dann gestempelter HEAD. Es genügt eine Basis, gegen
  die allein Doku geändert ist. Im strengen Modus gilt allein der Hash.
- **Push-Hook:** gleicher Hash; sonst Stand von `main` auf dem Remote, dann Tree. Der gestempelte HEAD zählt nur, wenn
  der Tree nicht vorliegt.

**Zustandsraum:** Hook (Stop, Push) × Änderung seit der Basis (Doku, anderes, gemischt, Modus) × Stand beim Gate-Lauf
(committet, nicht committet, vom Lauf geschriebene Stempel) × Tree (liegt, fehlt, unlesbar) × gestempelter HEAD (liegt,
ungültig) × Modus des Stop-Hooks (üblich, streng).

Alle Zellen laufen in `make pre-push-probe`. S1 bis S9 rufen den Stop-Hook, S9 bis S11 den Push-Hook.

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| S1 | Gate-Lauf, danach ein Doku-Commit | frei | der Doku-Weg entfällt im Stop-Hook |
| S2 | Statt Doku je Code, eine Datei unter `stempel/`, eine `.md` unter `.claude/`, eine `compose.yaml` unter `docs/`; allein und mit Doku gemischt | blockiert, je Fall | die Menge umfasst jede `.md`; jede Datei unter `docs/`; eine Doku-Datei genügt |
| S3 | An einer `.md` unter `docs/`: Dateimodus geändert, Symlink, Gitlink | blockiert, je Fall | der Aufruf von `modus_grund` entfällt |
| S4 | Gate-Lauf mit nicht committetem Code, Code-Commit, Doku-Commit | frei | Basis ist allein der gestempelte HEAD |
| S5 | Der Lauf schreibt einen Stempel; Stempel-Commit, Doku-Commit | frei | der Tree entsteht aus HEAD statt aus dem Arbeitsbaum |
| S6 | Gate-Lauf mit nicht committetem Code, danach allein ein Doku-Commit | frei | Basis ist allein der Tree |
| S7 | S1 im strengen Modus, über die Datei und über die Variable | blockiert, je Fall | der Doku-Weg gilt auch im strengen Modus |
| S8 | Tree fehlt; Tree unlesbar; dazu gestempelter HEAD ungültig | Mit gültigem HEAD: Doku frei, Code blockiert. Mit ungültigem HEAD: blockiert, auch bei Doku | ein fehlender Tree gilt als ohne Unterschied; ein Fehler von git gilt als leerer Unterschied |
| S9 | `doku-weg.sh` fehlt, Stand wie S1 | Stop-Hook Exit 2; Push abgewiesen | das Einbinden ist nachgiebig (`source … \|\| true`) |
| S10 | Push nach S4 und nach S5, der Stand auf dem Remote deckt nicht | durchgelassen; `make docs-check-host` genau einmal gerufen | zweite Basis ist der gestempelte HEAD; der Aufruf entfällt |
| S11 | Push nach S6, der Code ist danach verworfen, der Baum sauber | abgewiesen: Der geprüfte Inhalt enthält Code, den HEAD nicht trägt | der gestempelte HEAD zählt auch bei vorliegendem Tree |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| Am Ende eines Agentenlaufs deckt der Nachweis einen neuen HEAD, der gegenüber dem geprüften Inhalt oder dem gestempelten HEAD allein Doku ändert | S1, S4 bis S6; Gegenfall S2 |
| … und keinen Dateimodus, Symlink oder Gitlink | S3 |
| Geprüfter Inhalt ist der Arbeitsbaum des letzten grünen Laufs, auch nicht committet | S4, S5, S10 |
| Liegt er nicht vor, zählt beim Push der gestempelte HEAD | Fall 9a der Probe zusätzlich ohne Tree: durchgelassen; Fälle 13 und 15 ohne Tree: abgewiesen; Gegenfall S11 |
| Das Doku-Gate läuft erst beim Push | S1 ohne, S10 mit genau einem Aufruf |
| Stand von `main` auf dem Remote als erste Basis beim Push | bestehender Fall 25 |
| Hook ist ein Stolperdraht; Grenzen | Ausnahme: beschreibt, was kein Lauf verhindert; Kopfkommentare |
| DoD Gemeinsame Prüfung / Beide Hooks / Texte | S3, S5, S9 / S1 bis S11 / Review |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Text von `SPEC-054` ist gegengelesen und liegt auf `main`. Kein anderer Slice in
`in-progress/` nennt in §3 einen der beiden Hooks, `record-gates.sh` oder `pre-push-probe.sh`. Der Operator hat den Bau
am 2026-12-23 freigegeben.

**Bindung nach außen:** `slice-700` kann daneben laufen; gemeinsam ist allein `harness/README.md` mit verschiedenen
Zeilen. Der Slice hat einen eigenen Merge nach `main` und wartet auf keinen anderen, weil er keinen Stempel ungültig
macht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Push-Hook verlangt mehr als eine andere Basis; sein Teil (S10, S11) geht in
  einen eigenen Slice, der Stop-Hook bleibt hier.
- `in-progress` → `open` (blockiert): Ein Fall lässt sich nach dem Wortlaut von `SPEC-054` nicht entscheiden; der
  Architect entscheidet.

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

- Kein Commit hält den Tree fest; `git gc` kann ihn nach einiger Zeit entfernen. Dann gilt der gestempelte HEAD (S8),
  und schlimmstenfalls ist ein Gate-Lauf nötig — **Ausgang:** bei der Closure.
- Ein erneuter Lauf von `ai-harness-init` kann den Stop-Hook und `record-gates.sh` durch seine Fassung ersetzen. Dann
  blockiert der Hook wieder bei Doku-Commits; durchgelassen wird dadurch nichts — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die beiden Hooks
und den Gate-Nachweis.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (Menge der
Doku-Dateien).

Alle berührten Sub-Areas GF.
