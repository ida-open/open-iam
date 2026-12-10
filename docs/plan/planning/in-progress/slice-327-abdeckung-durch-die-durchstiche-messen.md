# Slice slice-327: Abdeckung durch die Durchstiche messen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9 ·
[ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts: Die Abdeckung ist
ein Werkzeug der Entwicklung, keine Zusage an den Auftraggeber.

**Berührte Spec-Stellen:** `specification.md` §7 (Festlegungen der Harness-Werkzeuge; neue `SPEC-<NNN>` neben
`SPEC-537`) · `SPEC-537` Anm. 8 (Adressierung) · `SPEC-024`.

**Verantwortlich:** Claude (Zweig `slice-327`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Lauf außerhalb von `make gates` misst mit dem gepinnten JaCoCo, wie viele Zeilen jedes Moduls die Tests
des Quellsatzes `durchstich` ausführen, allein und vereinigt mit den Messdateien aus `make test`, und berichtet es ohne
Schwelle ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9).

Der Bericht ist die Datengrundlage, auf der
[slice-328](../open/slice-328-abdeckungsziel-der-adapter-mit-durchstichen-entscheiden.md) entscheidet, wie
`blf-persistence-postgresql`, `blf-archive-postgresql` und `referenzanwendung` das Ziel von 80 % erreichen. Folge-Slice
von `slice-320` (Folgepflicht „eigener Bau“ der ADR).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Schwelle und kein Stempel — der Lauf berichtet nur,
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9; ob eine Messung der
  Durchstiche in das Gate eingeht, entscheidet
  [slice-328](../open/slice-328-abdeckungsziel-der-adapter-mit-durchstichen-entscheiden.md).
- Kein Lauf in `make gates` — die Durchstiche brauchen eine Testumgebung
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); `make gates` bleibt ohne
  Docker-Testumgebung.
- Keine neuen Fälle in `src/durchstich` und keine Tests ohne Testumgebung — der Slice misst den Bestand; Fälle für
  Lücken liefern die Adapter-Slices der Welle.
- Kein Mutationslauf — derselbe Ausschluss wie in `slice-320`, Grund in
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Alternative D.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein Target außerhalb von `make gates` fährt die Test-Tasks des Quellsatzes `durchstich` mit dem JaCoCo-Agent aus
      dem Versionskatalog und wertet die Messdaten mit der Auswertung von `make coverage-check` je Modul aus: Zeilen und
      Zweige allein aus den Durchstichen und vereinigt mit den Messdateien aus `make test`. Exit 0 mit Bericht, Exit 2
      bei einem Werkzeugfehler oder einem roten Durchstich, nie ein Bericht über einen roten Lauf.
- [ ] Die Spezifikation führt den Lauf mit eigener `SPEC-<NNN>` in §7 neben `SPEC-537`: Gegenstand, Messdaten und ihr
      Ort außerhalb von `stempel/`, Bericht, Exit-Codes, Grenze; `harness/README.md` nennt das Target unter den
      Werkzeugen, die kein Gate sind.
- [ ] Der erste Bericht auf einem Stand von `main` liegt als Beleg unter `docs/plan/adr/belege/` mit Commit, je Modul
      beide Werte; die Entscheidung des Architects liest ihn.
- [ ] Gezielte Mutationsproben: Je Liefer-Punkt ist mindestens eine Mutation in einem eigenen Arbeitsbaum des
      committeten Stands beobachtet, die den Lauf mit Exit 2 enden lässt; die Tabelle steht in §3.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `repo.mk`, Skript unter `tools/repo/` | neu | Target des Messlaufs neben `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` |
| `build-logic/` (`openiam.stempel`, `Abdeckung`) | update | Agent an den Tasks `durchstichTest`, `keycloakTest`, `ganzerWegTest` nur in diesem Lauf; Auswertung mit zweiter Datenquelle |
| `spec/specification.md` §7 und Historie | update | neue `SPEC-<NNN>`; die Adressierung in `SPEC-024` und `SPEC-513` Anm. 6 einheitlich „`SPEC-537` Anm. 8 Nr. …“ (Verifikation V-2 von `slice-320`) |
| `harness/README.md`, `harness/sensors/` | update | Zeile unter den Werkzeugen; Grenze und Ausgänge |
| `docs/plan/adr/belege/` | neu | erster Bericht mit Commit |

- Messdaten der Durchstiche liegen unter `build/`, nie unter `stempel/`; sie sind kein Eingang eines Hashes.
- Die Auswertung bleibt die Klasse aus `slice-320`; der Lauf liest die Messdateien aus `make test` nur, wenn ihr Stempel
  zum Stand passt, sonst nennt der Bericht allein die Durchstiche.
- Wählt der Bau etwas, das [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9
  offenlässt (Ort und Form der Messdaten, Vereinigung mit `make test`, ob die Testumgebung je Task neu startet), nennt
  §3 die Wahl vor dem Code; berührt sie eine Entscheidung der ADR, legt der Implementer sie dem Architect vor.
- Mutationsproben: Agent an den Tasks aus → Bericht mit 0 gedeckten Zeilen muss als Werkzeugfehler enden; ein roter
  Durchstich → Exit 2 ohne Bericht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-320` liegt in `done/`. Kein anderer Slice dieser Welle hält `in-progress/`.
Docker und die Images der Durchstiche liegen lokal.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Messung der Durchstiche verlangt eine Änderung am Format
  der Messdateien oder der Stempel; dann trägt ein vorgelagerter Slice diese Änderung.
- `in-progress` → `open` (blockiert): Ein Durchstich auf `main` ist rot; der Slice wartet auf dessen Korrektur, weil ein
  Bericht über einen roten Lauf nichts misst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, der Bericht liegt mit Commit vor, und die Closure-Notiz verankert
Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Durchstiche laufen mit Agent spürbar länger oder flackern unter der Messung.
- Die Vereinigung mit den Messdateien aus `make test` zählt eine Klasse doppelt, wenn die Durchstiche andere
  Klassendateien laden als `make test` übersetzt hat.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Build, ein Werkzeug
außerhalb der Gate-Kette und die Spezifikation.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/verhalten-erst-im-ganzen-weg` (1×) — ein Verhalten zeigt erst der ganze Weg; der Bericht macht sichtbar, welche
Zeilen allein `make durchstich-ganzer-weg` erreicht. `BEO-ALL/durchstich-nach-zusammenfuehrung-unbemerkt-rot` (1×) — der
Messlauf fährt die Durchstiche und zeigt einen solchen Bruch, ersetzt aber nicht den Lauf nach dem Zusammenführen.

Alle berührten Sub-Areas GF.
