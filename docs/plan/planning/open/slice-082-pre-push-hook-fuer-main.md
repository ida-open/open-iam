# Slice slice-082: pre-push-Hook für den Hauptzweig

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
(Scope: „blockieren die Übernahme einer Änderung in den Hauptzweig“).

**Berührte Spec-Stellen:** `SPEC-054` (Absatz „Stufen vor dem Release“, Satz „Grenze“).

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-082`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Push auf `refs/heads/main` geht nach `make hooks-install` nur durch, wenn der gepushte Stand HEAD ist,
der Arbeitsbaum sauber ist und sein Inhalt dem Nachweis des letzten grünen `make gates` entspricht; Kein Nachweis,
ein anderer Inhalt oder ein anderer Stand als HEAD weist den Push ab. Heute hält allein der Stop-Hook eines
Agentenlaufs diesen Nachweis, ein Push von Hand nicht
([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
Ein zweiter Weg erspart den vollen Gate-Lauf, wenn ein Rebase nach einem verlorenen Wettlauf um `main` allein
Dokumentation anderer Läufe dazuholt: Der Hook fährt dann `make docs-check-host` selbst.

Der Hook ist ein Stolperdraht, keine Sandbox: `git push --no-verify` umgeht ihn, wie `git commit --no-verify` den
`commit-msg`-Hook. Das sagen `harness/README.md` und der Hook selbst.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ein Gate in `make gates`, das den Hook prüft — die Zusage ist ein Stolperdraht; seine Proben laufen als
  `make pre-push-probe` ohne Gate-Wirkung, wie die Durchstich-Targets.
- Ein Hook für `commit`, `merge` oder `pre-merge-commit` und ein Schutz vor `git update-ref` — der lokale Hauptzweig
  bleibt beschreibbar; die Übernahme in den *geteilten* Hauptzweig ist der Push, und allein ihn sperrt der Slice.
- Eine Prüfung, *welche* Gates liefen — der Nachweis sagt „`make gates` war grün über diesen Inhalt“, mehr nicht
  (`tools/harness/record-gates.sh`).
- CI oder ein Server-Hook am Remote — das Repo führt keinen, und der Slice baut keinen.
- Ein Hauptzweig mit anderem Namen als `main` — `harness/README.md` und der Stop-Hook nennen keinen anderen; die Menge
  der geschützten Refs ist eine Zeile des Hooks, kein Parameter.
- Die Änderung der Spezifikation und des Lastenhefts durch den Lauf selbst — der Satz steht in §3; seine Fassung
  braucht ein eigenes Review.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `.githooks/pre-push` ist ausführbar und lässt einen Push auf `refs/heads/main` nur durch, wenn gilt: gepusht
      wird HEAD, der Arbeitsbaum ist sauber, und der Inhalts-Hash gleicht `gates-passed.diffsha`; oder die Änderungen
      seit `gates-passed.head` berühren allein Dokumentation und `make docs-check-host` ist grün. Andere Refs und das
      Löschen von `main` passieren ohne Prüfung; jeder Fehler des Hooks auf `main` ist Exit 1. Je Prüfung ein Fall,
      der unter ihrer Entfernung rot wird.
- [ ] `make pre-push-probe` fährt die Fälle gegen ein echtes temporäres Repo, ohne Netz und Docker, mit dem Nachweis
      des echten `record-gates.sh` und mit einem echten `git push`; `make hooks-install` stellt die Ausführbarkeit
      des Hooks her.
- [ ] `harness/README.md` nennt den Hook mit seinen Grenzen. Der Satz zur Spezifikation (§3) liegt als eigener Commit
      vor, sein Review steht aus.
- [ ] `make gates` grün; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` mit Exit 0
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): der Diff berührt
      `.githooks/`, `tools/` und `harness/`).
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
| `.githooks/pre-push` | neu | der Hook |
| `tools/repo/pre-push-probe.sh` | neu | die Fälle unten |
| `repo.mk` | update | `pre-push-probe`, `pre-push-traeger` (Teil von `hooks-install`) |
| `harness/README.md` | update | „Nicht behauptet“, Zeilen in §Sensors |
| `spec/specification.md` | update, eigener Commit | der Satz unten; Review ausstehend |

Der Plan wird vor dem ersten Code gegen den Bestand gemessen und im Lauf fortgeschrieben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Freigabe des Operators vom 2026-12-02, einen kleinen pre-push-Hook zu bauen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der zweite Weg (Doku) braucht mehr als einen Baumvergleich und
  einen Aufruf von `make docs-check-host`; dann geht er in einen eigenen Slice, und dieser liefert den ersten Weg.
- `in-progress` → `open` (blockiert — Carveout?): Der Operator entscheidet, dass eine ADR vor dem Hook steht (§6).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Spec-Änderung ist reviewt und die Closure-Notiz
nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Offen bis zum Ende des Laufs; die Risiken stehen im Bericht an den Reviewer und wandern bei der Closure hierher —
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`,
`BEO-ALL/tragende-stelle-ohne-fall` und `BEO-ALL/zusage-ohne-prueffall` betreffen jeden neuen Wächter; ihr Gegenmittel
ist die Fall-Liste in §3.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
