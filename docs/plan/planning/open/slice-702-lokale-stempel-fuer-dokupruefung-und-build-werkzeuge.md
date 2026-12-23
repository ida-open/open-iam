# Slice slice-702: Lokale Stempel für Dokuprüfung und Build-Werkzeuge

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle).

**Bezug:** [ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3 (teilweise abgelöst)

**Berührte Spec-Stellen:** `SPEC-513` Anm. 6 Nr. 1, 3 und 11 · `SPEC-487` Anm. 4 · `SPEC-542` Anm. 10 Nr. 6 und 7 —
gelesen, nicht geändert; den Text übernimmt der Architect mit der Annahme.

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

**Ziel:** `make docs-check-host` und `make build-tools-verify` übernehmen ihr letztes grünes Ergebnis, solange sich
nichts geändert hat, was sie lesen. Das spart Zeit in jedem `make gates`, vor jedem einzeln gerufenen Gate und beim
Push.

**Herkunft:** Der Operator hat am 2026-12-23 Stempel für die Werkzeug- und die Dokuprüfung verlangt.

**Ist im Code:** Beide Prüfungen fahren bei jedem Aufruf. Einen Stempel haben allein die Einheiten unter `stempel/`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Stempel für `solid-check`, `process-proof-check`, `contract-test` und `architecture-check`: Der Operator will sie
  vorerst nicht.
- Kein Stempel für die übrigen Prüfungen von Umgebung und Versionen: Das Feststellen einer Änderung dauert dort so lange
  wie die Prüfung ([ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) Nr. 1).
- Keine Änderung an `harness/mk/doc-gate.mk`: Die Datei gehört `ai-harness-init`.
- Keine Änderung an `make docs-check`: Es bleibt der Weg, die Dokuprüfung auf jeden Fall zu fahren.
- Keine Änderung an den Hooks — `slice-701`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Stempel:** Beide Prüfungen übernehmen bei gleichem Merkmal und fahren sonst; der Stempel liegt allein unter
      `.harness/state/`. L1 bis L13 sind grün, ihre Mutationen rot.
- [ ] **Verdrahtung:** `make lokaler-stempel-probe` steht in `GATE_CHECKS`; `docs-check-host` ruft den gestempelten
      Aufruf, jedes andere Target das abgelegte d-check.
- [ ] **Texte:** `harness/README.md` und die beiden Sensor-Beschreibungen nennen Übernahme und Grenze nach
      [ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in `make lokaler-stempel-probe` und wird unter ihrer Mutation rot, in einer
      Wegwerfkopie auf committetem Stand.
- [ ] Gemessen am Gebauten: Dauer beider Prüfungen gefahren und übernommen, je drei Läufe; §7 nennt die Werte neben der
      Erwartung der ADR (0,2 bis 0,4 s zusammen).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `repo.mk`. Die Datei gehört zum Rahmen nach `SPEC-513` Anm. 6 Nr. 3 und ist damit Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7: Alle E2E-Targets laufen nacheinander auf dem gemeinsamen Stand mit `slice-700` für
      `main` (§4), einmal für beide; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün, auf dem gemeinsamen Stand mit `slice-700`.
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
| `tools/repo/lokaler-stempel.sh` | neu | Merkmal bilden, vergleichen, schreiben |
| `tools/repo/d-check-gestempelt.sh` | neu | ruft das abgelegte d-check mit seinen Argumenten; ohne Argument über den Stempel |
| `tools/repo/build-tools-verify.sh` | update | fragt am Anfang den Stempel, schreibt ihn nach Exit 0 |
| `tools/repo/lokaler-stempel-probe.sh` | neu | L1 bis L13 im gestellten Repository, ohne Netz und Docker |
| `repo.mk` | update | `private DCHECK_CARRIER` an `docs-check-host`; Target `lokaler-stempel-probe` in `GATE_CHECKS`; Hilfetext und Kommentar von `make pre-push-probe` nennen auch den Stop-Hook, wenn `slice-701` auf `main` liegt |
| `harness/README.md` §Sensors, `harness/sensors/environment-check.md`, `harness/sensors/docs-check.md` | update | Übernahme, Grenze, Zeile der Probe |
| `stempel/` | update | alle Stempel aus den Läufen auf dem gemeinsamen Stand (`AGENTS.md` §3.8) |

**Zustandsraum:** Prüfung (Dokumente, Build-Werkzeuge) × Merkmal (gleich, geändert, nicht bildbar, während des Laufs
geändert) × Stempel (passt, fehlt, unlesbar, von der anderen Prüfung) × Exit der Prüfung (0, 1, 2) × Aufruf (Target, mit
Argument). Rangfolge: Ohne bildbares Merkmal fährt die Prüfung immer; ein Exit ungleich 0 hinterlässt nie einen Stempel.

Die Zellen sind die Fälle der [ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md), alle in
`make lokaler-stempel-probe` und damit in `make gates`. Ändert die Annahme einen Fall, zieht der Planner ihn vor
`next` → `in-progress` hier nach.

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| L1 | Beide Prüfungen zweimal ohne Änderung | Der zweite Lauf startet das Programm nicht, Exit 0, Ausgabe nennt die Übernahme | der Vergleich trifft nie zu |
| L2 | Werkzeug: Datei mit anderer Größe; mit gleicher Größe und anderer Zeit; Verweis zeigt auf ein anderes Verzeichnis; Datei fehlt | Die Prüfung fährt, je Fall | Größe, Zeit, aufgelöster Pfad oder Name entfällt aus dem Merkmal |
| L3 | Pin-Datei, Wrapper-Konfiguration oder Prüfskript geändert | Die Prüfung fährt, je Fall | die Datei entfällt aus dem Merkmal |
| L4 | Dokumente: Markdown geändert; `.d-check.yml` geändert; verlinkte Datei gelöscht; neue, noch nicht versionierte Datei; Datei umbenannt; Modus geändert | Die Prüfung fährt, je Fall | Merkmal allein aus HEAD; allein aus `*.md`; ohne Pfad; ohne Modus |
| L5 | Allein der Inhalt einer Datei unter `stempel/` geändert, danach dieselbe Datei gelöscht | Erst übernommen, dann gefahren | `stempel/` zählt mit Inhalt; `stempel/` entfällt ganz |
| L6 | Geänderte Datei wird committet, Inhalt gleich | übernommen | der Hash von HEAD geht in das Merkmal ein |
| L7 | Anderes Programm d-check bei gleichem Baum | Die Prüfung fährt | die Prüfsumme des Programms entfällt |
| L8 | Prüfung endet mit 1 und mit 2, danach noch einmal | Exit unverändert, kein Stempel, auch nicht der alte; der zweite Lauf fährt | Stempel vor dem Lauf geschrieben; Exit verworfen; alter Stempel bleibt |
| L9 | Eine Datei ändert sich, während die Prüfung läuft | Exit der Prüfung, kein Stempel | das Merkmal nach dem Lauf entfällt |
| L10 | Das Merkmal lässt sich nicht bilden | Die Prüfung fährt, ihr Exit gilt, kein Stempel | ein leeres Merkmal gilt als gleich |
| L11 | Stempel leer, abgeschnitten oder von der anderen Prüfung | Die Prüfung fährt | jeder vorhandene Stempel gilt |
| L12 | `make -n docs-check-host` und `make -n d-check-verify` im echten Baum | Das erste nennt den gestempelten Aufruf, das zweite das abgelegte Programm | `private` entfällt; die Zeile in `repo.mk` entfällt |
| L13 | d-check mit einem Argument über den gestempelten Aufruf | Das Programm läuft mit dem Argument, kein Stempel | Argumente werden verworfen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-513` Anm. 6 Nr. 11: Übernahme bei gleichem Merkmal, Exit 0, Ausgabe nennt sie | L1 |
| Merkmal der Build-Werkzeuge | L2, L3 |
| Merkmal der Dokumente; `stempel/` allein mit Pfad und Modus; Prüfsumme von d-check | L4, L5, L6, L7 |
| Stempel fällt vor dem Lauf, entsteht allein nach Exit 0 und bei gleichem Merkmal danach | L8, L9 |
| Merkmal nicht bildbar, Stempel nicht lesbar: Die Prüfung fährt | L10, L11 |
| `make docs-check` übernimmt nie | L12, L13 |
| Lokal, nie versioniert, keine Einheit nach Satz 1 | `git status` nach L1 ist leer; `make stempel-check` bleibt grün |
| Weitere Prüfungen mit lokalem Stempel gibt es nicht; Grenze | Ausnahme: Review; Text in den Sensor-Beschreibungen |
| `SPEC-487` Anm. 4 | L1 für `make build-tools-verify` |
| DoD Stempel / Verdrahtung / Texte | L1 bis L11 / L12, L13 / Review |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) steht auf
`Accepted`, ihr Text steht gegengelesen in der Spezifikation, und beides liegt auf `main`. Der Bau ist vom Operator
freigegeben. Ist `slice-700` dann schon in `done/`, entfällt der gemeinsame Merge und dieser Slice fährt seine Läufe
allein.

**Gemeinsamer Merge mit `slice-700`:** Beide machen jeden Stempel einmal ungültig. Nach Review und Verifikation beider
führt ein Zweig beide zusammen, mit dem letzten Stand von `main`. Dort laufen `make gates`, `make integration-test` und
alle E2E-Targets je einmal; dieser Stand geht in einem Merge nach `main`. Beide §7 nennen denselben Commit. Es gelten
auch die Bedingungen für den Merge aus `slice-700`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Merkmal einer der beiden Prüfungen verlangt einen Umbau der Prüfung; sie geht in
  einen eigenen Slice, die andere bleibt.
- `in-progress` → `open` (blockiert): Eine Prüfung liest etwas, das ihr Merkmal nach der Spezifikation nicht erfasst;
  der Architect entscheidet.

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

- Eine Prüfung übernimmt ein Ergebnis, das beim Fahren rot wäre. Der Trigger steht in der ADR, festgehalten wird unter
  `BEO-ALL/eingang-eines-stempels-fehlt` — **Ausgang:** bei der Closure.
- Wird die ADR spät angenommen oder zieht sich der Bau hin, wartet `slice-700` mit. Dann entscheidet der Operator, ob
  `slice-700` allein auf `main` geht und die einmaligen Läufe zweimal anfallen — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert zwei Prüfungen
der Entwicklungsumgebung und ihre Beschreibung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/eingang-eines-stempels-fehlt` und
`BEO-ALL/abschliessende-liste-unvollstaendig`.

Alle berührten Sub-Areas GF.
