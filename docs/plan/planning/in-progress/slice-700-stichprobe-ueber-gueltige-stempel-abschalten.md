# Slice slice-700: Stichprobe über gültige Stempel abschalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle; Vorrang nach Entscheidung des Operators vom 2026-12-23).

**Bezug:** [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) Nr. 1 bis 4 ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (teilweise abgelöst) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 3 und Nr. 4

**Berührte Spec-Stellen:** `SPEC-513` Anm. 6 Nr. 3, 6, 9 und 10 · `SPEC-542` Anm. 10 Nr. 4, 6 und 7 — gelesen, nicht
geändert; den Text übernimmt der Architect mit der Annahme.

**Verantwortlich:** Claude (Implementer), Zweig slice-700.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make test` und damit `make gates` fahren nur Einheiten ohne passenden Stempel. Nach einer Änderung allein an
der Dokumentation fährt keine.

**Herkunft:** Der Operator hat am 2026-12-23 entschieden, die Stichprobe sofort und dauerhaft abzuschalten, und den Bau
freigegeben. Am selben Tag hielt sie einen Gate-Lauf nach einem reinen Doku-Merge mehr als sieben Minuten auf.

**Ist im Code:** `plan` in `tools/repo/stempel.sh` wählt ohne `STICHPROBE` bis zu zwei Einheiten mit passendem Stempel:
bei höchstens zwei alle, sonst zwei nach dem Hash des Arbeitsbaums. Beide Zweige und ihre Ausgabezeile entfallen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Ausbau von `STICHPROBE`: [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md)
  Nr. 2 behält den Schalter ohne Pflicht.
- Keine Änderung an der Auswahl von `make integration-test`:
  [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) Nr. 5 lässt sie offen; sie braucht
  `arbeitsbaum_hash` weiter.
- Kein eigener Weg für Änderungen allein an Dokumenten im Stop-Hook — ein eigener Slice, sobald der Architect ihn
  beschrieben hat.
- Keine Verkürzung langsamer Fixture-Sätze: Mit passendem Stempel fahren sie nicht mehr.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übernahme:** Ohne `STICHPROBE` nennt der Plan jede Einheit mit passendem Stempel `uebernommen`; P1 bis P3, P9
      und P10 sind grün, ihre Mutationen rot.
- [ ] **Handschalter:** `STICHPROBE` wirkt wie bisher, und ein späterer Lauf ohne ihn nennt keine Einheit; P4 bis P8
      sind grün, ihre Mutationen rot.
- [ ] **Texte:** `AGENTS.md` §3.8, die Sensor-Beschreibungen, `harness/README.md` und die Entwicklerdokumentation stehen
      im selben Commit wie das Skript im Wortlaut aus
      [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) §Texte außerhalb der Spezifikation.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in `make stempel-probe` und wird unter ihrer Mutation rot, in einer Wegwerfkopie
      auf committetem Stand.
- [ ] `grep` nach „Stichprobe“ und `STICHPROBE` über `AGENTS.md`, `harness/`, `docs/developer/`, `repo.mk`,
      `tools/repo/` und `.claude/` nennt keine Stelle mehr, die eine selbsttätige Stichprobe von `make test` beschreibt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `tools/repo/stempel.sh` und `tools/repo/gradle.sh`. Beide gehören zum Rahmen nach `SPEC-513`
      Anm. 6 Satz 3 und sind damit Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets
      nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün. Danach ein zweiter Lauf nach einer Änderung allein unter `docs/`: Die Ausgabe nennt jede
      stempelbare Einheit als übernommen; §7 nennt beide Dauern.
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
| `tools/repo/stempel.sh` | update | Wahl nach dem Hash und Zweig „bei höchstens zwei alle“ in `plan` entfallen, ebenso `STICHPROBE_ZAHL`, die Art `rotiert` und ihre Ausgabezeile |
| `tools/repo/stempel-probe.sh` | update | P1 bis P3 statt der Rotation; P5, P6, P9 und P10, soweit kein Fall sie schon hält; Kopfkommentar |
| `tools/repo/stempel-kernprobe.sh`, `tools/repo/e2e-report.sh`, `tools/repo/gradle.sh` | update | allein Kommentare |
| `AGENTS.md` §3.8 | update | Durchsetzung: „Einen von Hand geschriebenen Stempel mit passendem Hash findet kein Lauf von sich aus; hier und darüber hinaus hält der Reviewer die Regel.“ |
| `harness/README.md` §Sensors | update | Zeilen `make spec-abdeckung-selbsttest`, `make test`, `make stempel-probe` |
| `harness/sensors/stempel-check.md` §Grenze | update | Den von Hand geschriebenen Stempel findet kein Lauf von sich aus. Eine geänderte Messdatei mit nachgetragener Prüfsumme fällt allein auf, wenn `STICHPROBE` die Einheit nennt und ein Modul mit der frischen Messung unter seine Untergrenze fällt |
| `docs/plan/planning/observations/BEO-ALL/eingang-eines-stempels-fehlt/state.md` | update | Eine Einheit mit fehlendem Eingang gilt weiter als `PASS`, bis sich ein bekannter Eingang ändert; keine Stichprobe trifft sie mehr von selbst |
| `harness/sensors/test.md`, `coverage-check.md`, `contract-test.md`, `architecture-check.md`, `e2e-report.md`, `spec-abdeckung.md`, `integration-test.md` (nur §Beispiele) | update | Die Stichprobe gibt es allein mit `STICHPROBE` |
| `docs/developer/bauen-und-testen.md` §Stempel der Test-Tasks | update | Doku-Änderung fährt keine Einheit; `STICHPROBE` als freiwillige Wahl |
| `stempel/` | update | alle Stempel aus `make gates` und `make integration-test` (`AGENTS.md` §3.8) |

**Größe:** ein Skript, seine Probe, zehn Zellen, sonst Texte.

**Zustandsraum:** Zahl passender Stempel (keiner, einer, zwei, mindestens drei) × `STICHPROBE` (leer, passende Einheit,
Einheit ohne passenden Stempel) × Eingang (gleich, geändert, allein Datei unter `docs/` geändert) × Stempel (passt,
fehlt, ungültig) × Ausgang der Einheit (`PASS`, `FAIL`, `ERROR`, Bericht weicht ab). Rangfolge: Ein geänderter Eingang
oder ungültiger Stempel fährt immer, unabhängig von `STICHPROBE`.

Alle Zellen laufen in `make stempel-probe` und damit in `make gates`. P1 bis P8 sind die Fälle aus
[ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md).

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| P1 | Mindestens drei passende Stempel, darunter ein Fixture-Satz; `STICHPROBE` leer | Plan nennt jede `uebernommen`; Ausgabe ohne Stichprobe, übernommen ist die Zahl der stempelbaren; das Laufskript startet nicht | Wahl nach dem Hash des Arbeitsbaums wieder eingesetzt |
| P2 | Ein und zwei passende Stempel; `STICHPROBE` leer | wie P1 | der Zweig „bei höchstens zwei alle“ bleibt stehen |
| P3 | Zu P1 eine Datei unter `docs/` geändert, für mehrere Inhalte | Plan gleich wie davor | wie P1 |
| P4 | `STICHPROBE` nennt einen Satz mit passendem Stempel | allein er fährt; `PASS`, Stempel nicht neu geschrieben | die genannte Wahl wird übergangen |
| P5 | Nach P4 `make test` ohne `STICHPROBE`, danach der Satz | der Satz wird übernommen | der Abschluss lässt die alte Wahl in `build/stempel/saetze` stehen |
| P6 | `STICHPROBE` nennt eine Einheit ohne passenden Stempel | Exit 2, kein Lauf | die Prüfung der Kennung entfällt |
| P7 | Handschalter, Laufskript endet mit 1 und mit 2; Bericht einer Testkit-Einheit weicht ab | Exit 1, Stempel und Belege entfernt | `rote-stichprobe-endet-mit-0`; der Vergleich des Berichts entfällt |
| P8 | `make integration-test` mit lauter passenden Stempeln | genau eine Einheit fährt | auch dort entfällt die Wahl |
| P9 | Zu P1 ein Eingang einer Test-Einheit und eines Satzes geändert; `STICHPROBE` leer | genau die betroffenen Einheiten fahren | der Vergleich des Hashes entfällt |
| P10 | Zu P1 je ein Stempel fehlt, trägt kein `PASS`, hat ein fremdes Feld | genau diese Einheiten fahren | ein vorhandener Stempel zählt ohne Prüfung seiner Form als passend |

**Schnitt der Fälle in `tools/repo/stempel-probe.sh`** (verfeinert vor dem Bau):

- Eine eigene Funktion stellt einen Baum, in dem alle Fixture-Sätze und die Test-Einheit einen passenden Stempel haben,
  und hält P1, P3, P9 und P10 an der ganzen Liste der Entscheidungen, nicht an einer Einheit. P2 nimmt aus demselben
  Baum alle Stempel bis auf einen bzw. zwei. P9 hält auch die Rangfolge: Nennt `STICHPROBE` eine andere Einheit,
  fährt die mit geändertem Eingang trotzdem.
- P4, P5 und P7 stehen an jedem der fünf Sätze aus `ZELLEN_SAETZE`; der abweichende Bericht aus P7 ist Bestand.
- P6 nennt vier Formen: Satz ohne Stempel, Test-Einheit mit geändertem Eingang, unbekannte Kennung, eine passende neben
  einer unpassenden. Danach liegt kein Plan, und der Abschluss endet mit 2.
- P8 ist der Bestandsfall „Aggregat mit Stempeln“ in `tools/repo/integration-probe.sh`; das Skript ändert sich nicht.
- P10 braucht für den fehlenden Stempel eine zweite Mutation: Jede stempelbare Einheit gilt als passend.
- `plan_entscheidung` setzt `stichprobe` nicht mehr mit `uebernommen` gleich; jeder Bestandsfall mit einem Stempel hält
  damit P2.
- `<lauf>/stichprobe.art` entfällt mit der Art `rotiert`, weil nur noch eine Art übrig ist.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-513` Anm. 6 Nr. 6: passender Stempel übernommen, jede andere Einheit fährt; kein Lauf fährt von sich aus | P1 bis P3; P9, P10 |
| Nr. 6: `STICHPROBE`; ohne passenden Stempel Exit 2; Einheit der Integrationsstufe Exit 2 | P4; P6; bestehender Fall in `tools/repo/integration-probe.sh` |
| Nr. 6: Lauf ohne `STICHPROBE` nennt keinen Satz | P5 |
| Nr. 6: Ausgang der Stichprobe, Beleggruppe, abweichende Messung | P4, P7; bestehende Fälle zu „abschluss Stichprobe“ |
| Nr. 6: Reihenfolge der drei Selbsttests, Bericht je Einheit | unverändert, bestehende Fälle; Ausgabe P1 |
| Nr. 9 und Nr. 10: Grenzen | Ausnahme: nennen, was kein Lauf findet; Text in den Sensor-Beschreibungen |
| `SPEC-542` Anm. 10 Nr. 4: Auswahl der Integrationsstufe | P8 |
| Fitness Function [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md), P1 bis P8 | gleichnamige Zellen in `make stempel-probe`; P8 im Satz der Integrationsprobe |
| DoD Übernahme / Handschalter / Texte | P1 bis P3, P9, P10 / P4 bis P8 / Suchlauf nach §2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md)
steht auf `Accepted`, ihr Text steht gegengelesen in der Spezifikation, und beides liegt auf `main`. Kein Slice in
`in-progress/` nennt in §3 `tools/repo/stempel.sh` oder `tools/repo/stempel-probe.sh`. Der Operator hat den Bau am
2026-12-23 freigegeben. Der Slice hat Vorrang vor neuen Slices.

**Merge nach `main`:** erst, wenn
[slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md),
[slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
[slice-546](../in-progress/slice-546-zugangsdaten-aus-fehlern-der-upgrade-werkzeuge-heraushalten.md)
in `done/` liegen, weil danach jeder Stempel einmal neu entsteht. Bau, Review und Verifikation warten darauf nicht.

**Bindung nach außen:** Mit dem Merge passt in keinem Zweig mehr ein Stempel. Jeder laufende Slice fährt nach seinem
nächsten Merge von `main` alle Einheiten einmal; er zieht `main` deshalb erst zu seinem nächsten ohnehin nötigen Lauf
nach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein Fall verlangt einen Umbau des Abschlusses oder der Übernahme; er geht in einen
  eigenen Slice, P1 bis P3 bleiben hier.
- `in-progress` → `open` (blockiert): Eine Einheit wird nach dem Wegfall mit passendem Stempel nicht übernommen, und der
  Wortlaut der Spezifikation trägt den Fall nicht; der Architect entscheidet.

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

- Ein verdeckter Eingang, ein wackliger Test oder ein von Hand geschriebener Stempel hält länger als bisher, bis sich
  ein bekannter Eingang ändert. Die Entscheidung nimmt das an; ihr Trigger steht im Beobachtungs-Register
  (`BEO-ALL/eingang-eines-stempels-fehlt`, `BEO-ALL/flackernder-fall-unter-last`) — **Ausgang:** bei der Closure.
- Einmalig fahren alle Einheiten, auch die Integrations- und Generator-Einheiten, dazu die E2E-Targets. Das kostet
  einmal Laufzeit, auch in jedem Zweig, der `main` danach nachzieht — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Übernahme
gestempelter Einheiten und ihre Beschreibung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/eingang-eines-stempels-fehlt`,
`BEO-ALL/flackernder-fall-unter-last` und `BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel`.

Alle berührten Sub-Areas GF.
