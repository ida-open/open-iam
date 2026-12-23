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
[ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (teilweise abgelöst) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 3 und Nr. 4

**Berührte Spec-Stellen:** `SPEC-513` Anm. 6 Nr. 3, 6, 9 und 10 · `SPEC-542` Anm. 10 Nr. 4, 6, 7 und 11 — gelesen, nicht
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

**Ziel:** `make test` und damit `make gates` fahren nur Einheiten ohne passenden Stempel, ebenso
`make integration-test`. Nach einer Änderung allein an der Dokumentation fährt keine.

**Herkunft:** Der Operator hat am 2026-12-23 entschieden, die Stichprobe sofort und dauerhaft abzuschalten, und den Bau
freigegeben. Am selben Tag hielt sie einen Gate-Lauf nach einem reinen Doku-Merge mehr als sieben Minuten auf.
Ebenfalls am 2026-12-23 hat er die Stichprobe von `make integration-test` dauerhaft abgeschafft
([ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md)).

**Ist im Code:** `plan` in `tools/repo/stempel.sh` wählt ohne `STICHPROBE` bis zu zwei Einheiten mit passendem Stempel:
bei höchstens zwei alle, sonst zwei nach dem Hash des Arbeitsbaums. Beide Zweige und ihre Ausgabezeile entfallen.
`integration` wählt ohne `STICHPROBE_INTEGRATION` eine Einheit nach demselben Hash; der Zweig und die Funktion
`arbeitsbaum_hash` entfallen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Ausbau von `STICHPROBE` und `STICHPROBE_INTEGRATION`:
  [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) Nr. 2 und
  [ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md) Nr. 2 behalten die Schalter ohne
  Pflicht.
- Kein eigener Weg für Änderungen allein an Dokumenten im Stop-Hook — ein eigener Slice, sobald der Architect ihn
  beschrieben hat.
- Keine Verkürzung langsamer Fixture-Sätze: Mit passendem Stempel fahren sie nicht mehr.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Übernahme:** Ohne `STICHPROBE` und ohne `STICHPROBE_INTEGRATION` wird jede Einheit mit passendem Stempel
      übernommen; P1 bis P3, P9, P10, I1 und I2 sind grün, ihre Mutationen rot.
- [x] **Handschalter:** `STICHPROBE` und `STICHPROBE_INTEGRATION` wirken wie bisher, und ein späterer Lauf ohne
      `STICHPROBE` nennt keine Einheit; P4 bis P7 und I3 bis I6 sind grün, ihre Mutationen rot.
- [x] **Texte:** `AGENTS.md` §3.8, die Sensor-Beschreibungen, `harness/README.md` und die Entwicklerdokumentation stehen
      im selben Commit wie das Skript im Wortlaut aus
      [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) und
      [ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md), je §Texte außerhalb der Spezifikation.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in `make stempel-probe` und wird unter ihrer Mutation rot, in einer Wegwerfkopie
      auf committetem Stand.
- [x] `grep` nach „Stichprobe“ und `STICHPROBE` über `AGENTS.md`, `harness/`, `docs/developer/`, `repo.mk`,
      `tools/repo/` und `.claude/` nennt keine Stelle mehr, die eine selbsttätige Stichprobe von `make test` oder
      `make integration-test` beschreibt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Ein zweiter Lauf danach nennt jede
      Einheit übernommen und fährt keine (I1 am echten Baum).
- [x] Der Diff ändert `tools/repo/stempel.sh` und `tools/repo/gradle.sh`. Beide gehören zum Rahmen nach `SPEC-513`
      Anm. 6 Satz 3 und sind damit Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets
      nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün (der Lauf auf `main` steht aus, siehe §7). Danach ein zweiter Lauf nach einer Änderung allein
      unter `docs/`: Die Ausgabe nennt jede stempelbare Einheit als übernommen; §7 nennt beide Dauern.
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
| `tools/repo/stempel.sh` | update | Wahl nach dem Hash und Zweig „bei höchstens zwei alle“ in `plan` entfallen, ebenso `STICHPROBE_ZAHL`, die Art `rotiert` und ihre Ausgabezeile |
| `tools/repo/stempel-probe.sh` | update | P1 bis P3 statt der Rotation; P5, P6, P9 und P10, soweit kein Fall sie schon hält; Kopfkommentar |
| `tools/repo/stempel.sh`, `integration` | update | Wahl nach dem Hash entfällt, mit ihr `arbeitsbaum_hash` |
| `tools/repo/integration-probe.sh` | update | I1 bis I6; Kopfkommentar |
| `repo.mk` | update | allein der Hilfetext von `integration-test` |
| `.claude/commands/close-welle.md` Schritt 1 | update | „mit Stempeln und Stichprobe“ wird „mit Stempeln“ |
| `tools/repo/stempel-kernprobe.sh`, `tools/repo/e2e-report.sh`, `tools/repo/gradle.sh` | update | allein Kommentare |
| `AGENTS.md` §3.8 | update | Durchsetzung: „Einen von Hand geschriebenen Stempel mit passendem Hash findet kein Lauf von sich aus; hier und darüber hinaus hält der Reviewer die Regel.“ |
| `harness/README.md` §Sensors | update | Zeilen `make spec-abdeckung-selbsttest`, `make test`, `make stempel-probe`, `make integration-test` |
| `harness/sensors/stempel-check.md` §Grenze | update | Den von Hand geschriebenen Stempel findet kein Lauf von sich aus. Eine geänderte Messdatei mit nachgetragener Prüfsumme fällt allein auf, wenn `STICHPROBE` die Einheit nennt und ein Modul mit der frischen Messung unter seine Untergrenze fällt |
| `docs/plan/planning/observations/BEO-ALL/eingang-eines-stempels-fehlt/state.md` | update | Eine Einheit mit fehlendem Eingang gilt weiter als `PASS`, bis sich ein bekannter Eingang ändert; keine Stichprobe trifft sie mehr von selbst |
| `harness/sensors/test.md`, `coverage-check.md`, `contract-test.md`, `architecture-check.md`, `e2e-report.md`, `spec-abdeckung.md`, `integration-test.md` (§Ablauf und §Beispiele) | update | Die Stichprobe gibt es allein mit `STICHPROBE` bzw. `STICHPROBE_INTEGRATION` |
| `docs/developer/bauen-und-testen.md` §Stempel der Test-Tasks und Zeile `make integration-test` | update | Doku-Änderung fährt keine Einheit; `STICHPROBE` als freiwillige Wahl; keine Einheit als Stichprobe im Aggregat |
| `stempel/` | update | alle Stempel aus `make gates` und `make integration-test` (`AGENTS.md` §3.8) |

**Größe:** ein Skript, seine zwei Proben, 15 Zellen, sonst Texte.

**Zustandsraum:** Zahl passender Stempel (keiner, einer, zwei, mindestens drei) × `STICHPROBE` (leer, passende Einheit,
Einheit ohne passenden Stempel) × Eingang (gleich, geändert, allein Datei unter `docs/` geändert) × Stempel (passt,
fehlt, ungültig) × Ausgang der Einheit (`PASS`, `FAIL`, `ERROR`, Bericht weicht ab). Rangfolge: Ein geänderter Eingang
oder ungültiger Stempel fährt immer, unabhängig von `STICHPROBE`.

Alle Zellen laufen in `make stempel-probe` und damit in `make gates`. P1 bis P7 sind die Fälle aus
[ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md), I1 bis I6 die aus
[ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md); I1 ersetzt P8.

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| P1 | Mindestens drei passende Stempel, darunter ein Fixture-Satz; `STICHPROBE` leer | Plan nennt jede `uebernommen`; Ausgabe ohne Stichprobe, übernommen ist die Zahl der stempelbaren; das Laufskript startet nicht | Wahl nach dem Hash des Arbeitsbaums wieder eingesetzt |
| P2 | Ein und zwei passende Stempel; `STICHPROBE` leer | wie P1 | der Zweig „bei höchstens zwei alle“ bleibt stehen |
| P3 | Zu P1 eine Datei unter `docs/` geändert, für mehrere Inhalte | Plan gleich wie davor | wie P1 |
| P4 | `STICHPROBE` nennt einen Satz mit passendem Stempel | allein er fährt; `PASS`, Stempel nicht neu geschrieben | die genannte Wahl wird übergangen |
| P5 | Nach P4 `make test` ohne `STICHPROBE`, danach der Satz | der Satz wird übernommen | der Abschluss lässt die alte Wahl in `build/stempel/saetze` stehen |
| P6 | `STICHPROBE` nennt eine Einheit ohne passenden Stempel | Exit 2, kein Lauf | die Prüfung der Kennung entfällt |
| P7 | Handschalter, Laufskript endet mit 1 und mit 2; Bericht einer Testkit-Einheit weicht ab | Exit 1, Stempel und Belege entfernt | `rote-stichprobe-endet-mit-0`; der Vergleich des Berichts entfällt |
| P9 | Zu P1 ein Eingang einer Test-Einheit und eines Satzes geändert; `STICHPROBE` leer | genau die betroffenen Einheiten fahren | der Vergleich des Hashes entfällt |
| P10 | Zu P1 je ein Stempel fehlt, trägt kein `PASS`, hat ein fremdes Feld | genau diese Einheiten fahren | ein vorhandener Stempel zählt ohne Prüfung seiner Form als passend |
| I1 | Aggregat von `make integration-test`, jeder Stempel passt | Exit 0, jede Einheit `uebernommen`, keine gefahren, Docker nicht gerufen, `stempel/` unverändert | Wahl nach dem Hash wieder eingesetzt |
| I2 | Aggregat, der Stempel einer Einheit passt nicht, der andere passt; je Art einmal | allein die eine fährt und bekommt ihren Stempel | wie I1 |
| I3 | `STICHPROBE_INTEGRATION` nennt eine Einheit mit passendem Stempel; je Art einmal | allein sie fährt; `PASS`, Stempel nicht neu geschrieben | die genannte Wahl wird übergangen |
| I4 | wie I3, das Laufskript endet mit 1 und mit 3 | Exit 1 und 2; ihr Stempel fällt weg, der andere bleibt | der Stempel bleibt nach rotem Lauf; der Exit wird verworfen |
| I5 | `STICHPROBE_INTEGRATION` nennt eine Einheit ohne passenden Stempel; je Art einmal | sie fährt und bekommt ihren Stempel | der Lauf behandelt sie als Stichprobe und schreibt keinen |
| I6 | `STICHPROBE_INTEGRATION` nennt eine fremde Kennung | Exit 2 vor Docker, kein Stempel geändert | die Prüfung der Kennung entfällt |

**Schnitt der Fälle in `tools/repo/stempel-probe.sh`** (verfeinert vor dem Bau):

- Eine eigene Funktion stellt einen Baum, in dem alle Fixture-Sätze und die Test-Einheit einen passenden Stempel haben,
  und hält P1, P3, P9 und P10 an der ganzen Liste der Entscheidungen, nicht an einer Einheit. P2 nimmt aus demselben
  Baum alle Stempel bis auf einen bzw. zwei. P9 hält auch die Rangfolge: Nennt `STICHPROBE` eine andere Einheit,
  fährt die mit geändertem Eingang trotzdem.
- P4, P5 und P7 stehen an jedem der fünf Sätze aus `ZELLEN_SAETZE`; der abweichende Bericht aus P7 ist Bestand.
- P6 nennt vier Formen: Satz ohne Stempel, Test-Einheit mit geändertem Eingang, unbekannte Kennung, eine passende neben
  einer unpassenden. Danach liegt kein Plan, und der Abschluss endet mit 2.
- I1 bis I6 stehen in `tools/repo/integration-probe.sh`; je Art heißt: Integrations- und Generator-Einheit. I2 ändert
  je Art einen Eingang, den allein sie hat; bei der Generator-Einheit ist das ihre Compose-Datei.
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
| `SPEC-542` Anm. 10 Nr. 4: Auswahl der Integrationsstufe, Wahl von Hand, fremde Kennung | I1, I2; I3 bis I5; I6 |
| `SPEC-542` Anm. 10 Nr. 11: Grenze | Ausnahme: nennt, was kein Lauf findet; kein prüfbarer Ausgang |
| Fitness Function [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md), P1 bis P7 | gleichnamige Zellen in `make stempel-probe` |
| Fitness Function [ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md), I1 bis I6 | gleichnamige Zellen im Satz der Integrationsprobe von `make stempel-probe` |
| DoD Übernahme / Handschalter / Texte | P1 bis P3, P9, P10, I1, I2 / P4 bis P7, I3 bis I6 / Suchlauf nach §2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0210](../../adr/0210-keine-stichprobe-ueber-gueltige-stempel.md)
steht auf `Accepted`, ihr Text steht gegengelesen in der Spezifikation, und beides liegt auf `main`. Für I1 bis I6
gilt dasselbe mit [ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md).
Kein Slice in `in-progress/` nennt in §3 `tools/repo/stempel.sh` oder `tools/repo/stempel-probe.sh`. Der Operator hat
den Bau am 2026-12-23 freigegeben. Der Slice hat Vorrang vor neuen Slices.

**Merge nach `main`:** erst, wenn
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md),
[slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
[slice-546](../done/slice-546-zugangsdaten-aus-fehlern-der-upgrade-werkzeuge-heraushalten.md)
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
  (`BEO-ALL/eingang-eines-stempels-fehlt`, `BEO-ALL/flackernder-fall-unter-last`)
  — **Ausgang:** weiter offen, im Register unter
  [Eingang eines Stempels fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md). Der Trigger ist
  nicht eingetreten.
- Einmalig fahren alle Einheiten, auch die Integrations- und Generator-Einheiten, dazu die E2E-Targets. Das kostet
  einmal Laufzeit, auch in jedem Zweig, der `main` danach nachzieht — **Ausgang:** entfallen. Hier sind die Läufe
  gefahren (§7); in den anderen Zweigen fallen sie mit dem nächsten ohnehin nötigen Lauf zusammen (§4).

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

**Closure, 2026-12-23.** `make test`, `make gates` und `make integration-test` übernehmen jede Einheit mit passendem
Stempel. Von sich aus fährt keine mehr; `STICHPROBE` und `STICHPROBE_INTEGRATION` bleiben als Wahl von Hand.

- **Was hat funktioniert:** Nach einer Änderung allein unter `docs/` dauerte `make gates` 266 s statt 1259 s; alle 53
  Einheiten wurden übernommen. Die Probe hält die ganze Liste der Entscheidungen, nicht eine Einheit.
- **Was ging anders als geplant:**
  - Der Slice geht mit slice-702 in einem Merge nach `main`; beide nutzen dieselben Läufe.
  - `make integration-test` endete zuerst mit Exit 2, siehe Lerneintrag.
- **Berichte:** [Review](../../../reviews/2026-12-23-slice-700-stichprobe-ueber-gueltige-stempel-abschalten-review.md):
  1 INFO. Die dort genannte Abweichung mit einem fremden `rm` im `PATH` trat in `make gates` nicht auf.
  [Verifikation](../../../reviews/2026-12-23-slice-700-verifikation.md): keine Befunde; O-1 bis O-3 belegen die Läufe
  unten. Die Mutationen aller Zellen sind dort rot und in der
  [Verifikation von slice-702](../../../reviews/2026-12-23-slice-702-verifikation.md) erneut, mit dessen Änderungen.
- **Läufe, gemeinsam mit slice-702, ohne `STICHPROBE`:**

  | Target | Commit | Exit | Dauer (s) |
  |---|---|---|---|
  | `make test` | `7440c11f6` | 0 | 384 |
  | `make contract-test`; `make spec-abdeckung` | `7440c11f6` | 0; 0 | 40; 40 |
  | `make integration-test`, vor der Wiederholung von `make contract-test` | `7440c11f6` | 2 | 1 |
  | `make integration-test`, erster voller Lauf: alle fünf Einheiten gefahren | `7440c11f6` | 0 | 407 |
  | `make integration-test`, zweiter: alle fünf übernommen (I1) | `7440c11f6` | 0 | 4 |
  | `make gates`, erster: 44 von 53 übernommen, die neun Fixture-Sätze gefahren | `fc39b1dc2` | 0 | 1259 |
  | `make gates`, zweiter, nach einer Änderung allein unter `docs/`: 53 von 53 übernommen | `bbf8dfc73` | 0 | 266 |
  | `make e2e-embedded` (257 Fälle, keiner rot oder übersprungen) | `490c8e4b7` | 0 | 1082 |
  | `make keycloak-e2e-embedded` (14 Fälle, dazu einer im zweiten Testlauf) | `490c8e4b7` | 0 | 185 |

  Die Last lag zwischen 7 und 28; die Dauern sind damit keine Messung ohne Fremdlast.
  Die E2E-Läufe gelten weiter: Seit `490c8e4b7` kamen allein Dateien unter `docs/` und `spec/` und eine
  Sensor-Beschreibung in Markdown hinzu, auch mit dem Merge `85668d313` von `main` (`SPEC-542` Anm. 10 Nr. 6 b)).
  Danach nennt `tools/repo/stempel.sh check`, die Prüfung von `make stempel-check`, keine Einheit ohne gültigen Stempel.

  **Ausstehend:** `make gates` auf `main`, nach dem Merge und vor dem Push. Bringt `main` vorher eine Datei außerhalb
  der Ausnahme, laufen auch beide E2E-Targets erneut.
- **Lerneintrag, geschärfte Regel:** Jeder Lauf von `make test` räumt den Bericht von `make contract-test` ab, auch der
  in `make spec-abdeckung`. Vor `make integration-test` ist er danach neu zu bilden.
  liegt in `harness/sensors/integration-test.md §Vertrag` · seit slice-700
- **Beobachtungs-Register:** neu
  [Lauf räumt den Bericht eines anderen Targets
  ab](../observations/BEO-ALL/lauf-raeumt-bericht-eines-anderen-targets-ab/evidence/slice-700.md);
  Beleg zu [Eingang eines Stempels fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/evidence/slice-700.md)
  (offenes Risiko).
- **Folge-Slices:** keine.
- **Risiken aus §6:** eines weiter offen, eines entfallen; Begründung dort.

Die drei Paarungen prüft die nächste Wellen-Closure.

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
