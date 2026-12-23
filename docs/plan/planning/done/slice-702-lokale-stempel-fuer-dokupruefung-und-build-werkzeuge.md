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

**Berührte Spec-Stellen:** `SPEC-513` Anm. 6 Nr. 1, 3, 10 und 11 · `SPEC-487` Anm. 4 · `SPEC-542` Anm. 10 Nr. 6 und 7 —
gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-702.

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

**Herkunft:** Der Operator hat am 2026-12-23 Stempel für die Werkzeug- und die Dokuprüfung verlangt, die ADR
angenommen und den Bau freigegeben.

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

- [x] **Stempel:** Beide Prüfungen übernehmen bei gleichem Merkmal und fahren sonst; der Stempel liegt allein unter
      `.harness/state/`. L1 bis L13 sind grün, ihre Mutationen rot.
- [x] **Verdrahtung:** `make stempel-probe` fährt die Probe als dritten Satz `fixtures-lokaler-stempel-probe`;
      `docs-check-host` ruft den gestempelten Aufruf, jedes andere Target das abgelegte d-check.
- [x] **Texte:** `harness/README.md` und die beiden Sensor-Beschreibungen nennen Übernahme und Grenze nach
      [ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall im Satz `fixtures-lokaler-stempel-probe` und wird unter ihrer Mutation rot, in
      einer Wegwerfkopie auf committetem Stand.
- [x] Gemessen am Gebauten: Dauer beider Prüfungen gefahren und übernommen, je drei Läufe, und Dauer der Probe; §7 nennt
      die Werte neben der Erwartung der ADR (0,2 bis 0,4 s zusammen, Probe 3 bis 5 s).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert `repo.mk` und `tools/repo/stempel.sh`. Beide gehören zum Rahmen nach `SPEC-513` Anm. 6 Nr. 3 und
      sind damit Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets nacheinander auf dem Stand
      für `main`, bei gemeinsamem Merge mit `slice-700` (§4) einmal für beide; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün: Exit 0 auf `fc39b1dc2` und `bbf8dfc73`; der Lauf auf `main` steht aus, siehe §7.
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
| `tools/repo/lokaler-stempel.sh` | neu | Merkmal bilden, vergleichen, schreiben |
| `tools/repo/d-check-gestempelt.sh` | neu | ruft das abgelegte d-check mit seinen Argumenten; ohne Argument über den Stempel |
| `tools/repo/build-tools-verify.sh` | update | fragt am Anfang den Stempel, schreibt ihn nach Exit 0 |
| `tools/repo/lokaler-stempel-probe.sh` | neu | L1 bis L13, Laufskript des Satzes; ohne Netz und Docker, außer L12 im gestellten Repository. Vor `make -n` in L12 löscht es `MAKEFLAGS` und `MAKELEVEL`, weil es selbst aus `make` läuft |
| `tools/repo/stempel.sh`, `tools/repo/stempel-probe.sh` | update | Eintrag des Satzes `fixtures-lokaler-stempel-probe` mit Laufskript und Eingängen nach `SPEC-513` Anm. 6 Nr. 3; seine Zeile in den Fällen je Satz |
| `repo.mk` | update | `private DCHECK_CARRIER` an `docs-check-host`; `make stempel-probe` ruft den dritten Satz; Hilfetext und Kommentar von `make pre-push-probe` nennen auch den Stop-Hook, wenn `slice-701` auf `main` liegt |
| `harness/README.md` §Sensors, `harness/sensors/environment-check.md`, `harness/sensors/docs-check.md` | update | Übernahme, Grenze; Zeile `make stempel-probe` nennt den dritten Stempel |
| `docs/developer/bauen-und-testen.md` | update | Zeilen `make build-tools-verify` und `make stempel-probe`: Übernahme, dritter Satz |
| `tools/repo/environment-inventory.txt` | update | `find`, `stat` und `touch`: genutztes GNU-Verhalten der neuen Skripte |
| `stempel/` | update | neu `fixtures-lokaler-stempel-probe`, dazu alle übrigen aus den Läufen (`AGENTS.md` §3.8) |

**Zustandsraum:** Prüfung (Dokumente, Build-Werkzeuge) × Merkmal (gleich, geändert, nicht bildbar, während des Laufs
geändert) × Stempel (passt, fehlt, unlesbar, von der anderen Prüfung) × Exit der Prüfung (0, 1, 2) × Aufruf (Target, mit
Argument). Rangfolge: Ohne bildbares Merkmal fährt die Prüfung immer; ein Exit ungleich 0 hinterlässt nie einen Stempel.

Die Zellen sind die Fälle der [ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md), alle im Satz
`fixtures-lokaler-stempel-probe` von `make stempel-probe` und damit in `make gates`. Jede Mutation in L2 zu Größe,
Änderungszeit, Rechten und Art streicht zugleich die Zeit der Statusänderung, sonst hielte diese den Fall allein.

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| L1 | Beide Prüfungen zweimal ohne Änderung | Der zweite Lauf startet das Programm nicht, Exit 0, Ausgabe nennt die Übernahme | der Vergleich trifft nie zu |
| L2 | Werkzeug: Datei mit anderer Größe; mit gleicher Größe und anderer Änderungszeit; mit gleicher Größe und zurückgesetzter Änderungszeit; Verweis zeigt auf ein anderes Verzeichnis; Datei fehlt; Programm ohne Ausführbit; Datei durch einen Verweis ersetzt | Die Prüfung fährt, je Fall | Größe, Änderungszeit, Zeit der Statusänderung, aufgelöster Pfad, Name, Rechte oder Art entfällt aus dem Merkmal |
| L3 | Je Repo-Datei der Liste ein geänderter Inhalt; `gradlew` ohne Ausführbit; in `.cache-gradle/` je ein Init-Skript und eine `gradle.properties`; `.cache-gradle` ist ein Verweis | Die Prüfung fährt, je Fall | je Eintrag: er entfällt aus dem Merkmal |
| L4 | Dokumente: Markdown geändert; `.d-check.yml` geändert; verlinkte Datei gelöscht; neue, noch nicht versionierte Datei; Datei umbenannt; Modus geändert | Die Prüfung fährt, je Fall | Merkmal allein aus HEAD; allein aus `*.md`; ohne Pfad; ohne Modus |
| L5 | Allein der Inhalt einer Datei unter `stempel/` geändert, danach dieselbe Datei gelöscht | Erst übernommen, dann gefahren | `stempel/` zählt mit Inhalt; `stempel/` entfällt ganz |
| L6 | Geänderte Datei wird committet, Inhalt gleich | übernommen | der Hash von HEAD geht in das Merkmal ein |
| L7 | Anderes Programm d-check bei gleichem Baum | Die Prüfung fährt | die Prüfsumme des Programms entfällt |
| L8 | Prüfung endet mit 1 und mit 2, danach noch einmal | Exit unverändert, kein Stempel, auch nicht der alte; der zweite Lauf fährt | Stempel vor dem Lauf geschrieben; Exit verworfen; alter Stempel bleibt |
| L9 | Eine Datei ändert sich, während die Prüfung läuft | Exit der Prüfung, kein Stempel | das Merkmal nach dem Lauf entfällt |
| L10 | Das Merkmal lässt sich nicht bilden | Die Prüfung fährt, ihr Exit gilt, kein Stempel | ein leeres Merkmal gilt als gleich |
| L11 | Stempel leer, abgeschnitten oder von der anderen Prüfung | Die Prüfung fährt | jeder vorhandene Stempel gilt |
| L12 | `make -n docs-check-host` im echten Baum | Die Ausgabe nennt für die Dokuprüfung den gestempelten Aufruf und für `d-check-verify`, das davor läuft, das abgelegte Programm | `private` entfällt; die Zeile in `repo.mk` entfällt |
| L13 | d-check mit einem Argument über den gestempelten Aufruf | Das Programm läuft mit dem Argument, kein Stempel | Argumente werden verworfen |

**Schnitt der Probe:** Je Gruppe ein eigener gestellter git-Baum, alle Gruppen nebeneinander. Jeder Fall einer Änderung
hält zuerst, dass der Stand davor übernommen wird, danach, dass die Prüfung fährt; so belegt er allein seine Änderung.
L8 bis L11 fahren je Prüfung. Dazu zwei Fälle ohne eigene Zelle: Ein fremder Git-Kontext des Aufrufers (Push-Hook)
ändert das Merkmal der Dokumente nicht (Mutation: Git-Umgebung bleibt), und `make docs-check` ruft den gestempelten
Aufruf nicht (L12).

**Befund beim Bau:** `gradlew --version` liest `gradle/gradle-daemon-jvm.properties`, wenn es die
Datei gibt, und endet mit einem ungültigen Wert darin rot. `SPEC-513` Anm. 6 Nr. 11 führt sie seither in der Liste,
das Merkmal ebenso (Fälle in L3). Heute gibt es die Datei nicht.

**Nach dem Review:** F-1 (eigenes git-Repository im Arbeitsbaum) schließt L4: Das Merkmal ist nicht bildbar, die Prüfung
fährt ohne Stempel. F-2 (Verweis ins Leere unter `.cache-gradle/init.d/`) schließt L3. Mutationen: Die Prüfung auf ein
Verzeichnis entfällt, und in den Inhalt gehen allein reguläre Dateien ein; die Prüfung auf einen Verweis entfällt.

**Nach der Verifikation:** V-1: Die Stellvertreter in `tools/repo/stempel-probe.sh` vermerken ihren Namen, und jeder
Fall eines gefahrenen Satzes hält ihn gegen das erwartete Laufskript, für alle Fixture-Sätze. Mutation: Der Eintrag
eines Satzes in `SATZ_LAUF` zeigt auf ein anderes Laufskript.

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
| Nr. 1 und Nr. 3: Satz `fixtures-lokaler-stempel-probe` und seine Eingänge | Fälle je Satz in `tools/repo/stempel-probe.sh`: Übernahme bei gleichem Eingang, Lauf nach jedem geänderten |
| Nr. 10: Kernprobe läuft vor den Sätzen | bestehende Fälle der Rezeptzeile |
| Ein übernommenes Ergebnis ist `PASS`, kein `SKIPPED` | L1: Exit 0 und Herkunft in der Ausgabe |
| `SPEC-487` Anm. 4 | L1 für `make build-tools-verify` |
| DoD Stempel / Verdrahtung / Texte | L1 bis L11 / L12, L13 / Review |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0211](../../adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) steht auf
`Accepted`, ihr Text steht gegengelesen in der Spezifikation, und beides liegt auf `main`. Die ADR ist am 2026-12-23
angenommen, und der Operator hat den Bau am selben Tag freigegeben. Der Zweig baut auf dem von `slice-700` auf, oder auf
`main`, wenn `slice-700` dort schon liegt: Beide ändern `tools/repo/stempel.sh` und `tools/repo/stempel-probe.sh`.

**Merge nach `main`:** `slice-700` wartet nicht auf diesen Slice.

- Ist dieser Slice reviewt und verifiziert, bevor `slice-700` abschließt, gehen beide in einem Merge nach `main`. Auf
  dem gemeinsamen Stand laufen `make gates`, `make integration-test` und alle E2E-Targets je einmal; beide §7 nennen
  denselben Commit.
- Sonst geht `slice-700` allein. Dieser Slice geht danach mit eigenen Läufen nach `main`; sie fallen dann ein zweites
  Mal an.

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
  `BEO-ALL/eingang-eines-stempels-fehlt` — **Ausgang:** weiter offen, im Register unter
  [Eingang eines Stempels fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md). F-1 und F-2 waren
  gestellte Fälle vor dem Merge und sind behoben; der Trigger der ADR ist nicht eingetreten.
- Geht `slice-700` allein, fahren alle Einheiten und die E2E-Targets ein zweites Mal, und jeder laufende Zweig fährt
  nach dem Nachziehen von `main` erneut alle Einheiten — **Ausgang:** entfallen. Beide Slices gehen in einem Merge nach
  `main`.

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

**Closure, 2026-12-23.** `make docs-check-host` und `make build-tools-verify` übernehmen ihr letztes grünes Ergebnis,
solange ihr Merkmal gleich ist. Die Stempel liegen allein unter `.harness/state/`.

- **Was hat funktioniert:** Die Verifikation hielt das Merkmal mit `strace` gegen die Dateien, die beide Prüfungen
  wirklich öffnen, und fand im Baum keine fehlende.
- **Was ging anders als geplant:**
  - Die Übernahme dauert länger als erwartet, siehe Tabelle. Die meiste Zeit kostet laut Review die Schleife je Datei in
    der Shell; sein Entwurf ohne Schleife brauchte 0,31 bis 0,35 s. Er ist nicht gebaut.
  - F-1 und F-2: Ein eigenes git-Repository im Arbeitsbaum und ein Verweis ins Leere unter `.cache-gradle/init.d/`
    fehlten im Merkmal. Beides ist mit `e3df5a4ef` behoben, F-3 steht als Grenze in `SPEC-513` Anm. 6 Nr. 11.
  - V-1: Kein Fall hielt, welches Laufskript ein Satz startet. `e5b372784` schließt das für alle Fixture-Sätze und
    berichtigt die Mutation aus V-2 in §3.
- **Berichte:**
  [Review](../../../reviews/2026-12-23-slice-702-lokale-stempel-fuer-dokupruefung-und-build-werkzeuge-review.md): 2 LOW,
  1 INFO. [Verifikation](../../../reviews/2026-12-23-slice-702-verifikation.md): 2 LOW, die Liefer-Punkte erfüllt. Die
  Nacharbeit zu V-1 kam danach; die Closure hat ihre Mutation in einer Wegwerfkopie von `85668d313` gefahren: Der
  Eintrag von `fixtures-lokaler-stempel-probe` zeigt auf `stempel-probe.sh`, 17 von 1826 Fällen weichen ab, Exit 1.
- **Dauer, gemessen auf `bbf8dfc73`, je drei Läufe bei Load 22 bis 25:** Bei `make docs-check-host` ohne Stempel fehlte
  auch der Stempel der Build-Werkzeuge, die davor laufen.

  | Aufruf | ohne Stempel (s) | mit Stempel (s) | Erwartung der ADR |
  |---|---|---|---|
  | `make docs-check-host` | 10,8 / 9,2 / 8,5 | 0,94 / 0,75 / 0,80 | beide zusammen übernommen 0,2 bis 0,4 s |
  | `make build-tools-verify` | 1,3 / 1,4 / 1,6 | 0,10 / 0,09 / 0,09 | wie oben |
  | `tools/repo/lokaler-stempel-probe.sh` | 3,2 / 3,5 / 4,3 | — | 3 bis 5 s |

  Die Übernahme liegt mit 0,75 bis 0,94 s über der Erwartung. Gemessen ist sie unter hoher Last; ein Wert ohne Last
  fehlt. Die Erwartung ist keine Schwelle, die Probe liegt in ihrem Rahmen.
- **Läufe, gemeinsam mit slice-700:**

  | Target | Commit | Exit | Dauer (s) |
  |---|---|---|---|
  | `make test`, `make contract-test`, `make spec-abdeckung`, `make integration-test` | `7440c11f6` | 0 | siehe slice-700 §7 |
  | `make gates`, beide lokalen Stempel fehlten, die neun Fixture-Sätze fuhren | `fc39b1dc2` | 0 | 1259 |
  | `make gates` nach einer Änderung allein unter `docs/`: Build-Werkzeuge und 53 Einheiten übernommen, Dokuprüfung gefahren | `bbf8dfc73` | 0 | 266 |
  | `make e2e-embedded` (257 Fälle, keiner rot oder übersprungen) | `490c8e4b7` | 0 | 1082 |
  | `make keycloak-e2e-embedded` (14 Fälle, dazu einer im zweiten Testlauf) | `490c8e4b7` | 0 | 185 |

  Die E2E-Läufe gelten weiter: Seit `490c8e4b7` kamen allein Dateien unter `docs/` und `spec/` und eine
  Sensor-Beschreibung in Markdown hinzu, auch mit dem Merge `85668d313` von `main` (`SPEC-542` Anm. 10 Nr. 6 b)).
  Danach nennt `tools/repo/stempel.sh check`, die Prüfung von `make stempel-check`, keine Einheit ohne gültigen Stempel.

  **Ausstehend:** `make gates` auf `main`, nach dem Merge und vor dem Push. Bringt `main` vorher eine Datei außerhalb
  der Ausnahme, laufen auch beide E2E-Targets erneut.
- **Lerneintrag, neuer Sensor:** Ein Stellvertreter, der nur eine Marke setzt, belegt, dass etwas lief, nicht was. Die
  Stellvertreter in `tools/repo/stempel-probe.sh` vermerken jetzt ihren Namen, und jeder Fall eines gefahrenen Satzes
  hält ihn gegen das erwartete Laufskript. Ein vertauschter Eintrag in `SATZ_LAUF` wird damit in `make gates` rot.
- **Beobachtungs-Register:** Belege zu
  [Eingang eines Stempels fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/evidence/slice-702.md)
  (F-1, F-2, offenes Risiko),
  [abschließende Liste unvollständig](../observations/BEO-ALL/abschliessende-liste-unvollstaendig/evidence/slice-702.md)
  (`gradle/gradle-daemon-jvm.properties`) und
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-702.md) (V-1, V-2).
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert zwei Prüfungen
der Entwicklungsumgebung und ihre Beschreibung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/eingang-eines-stempels-fehlt` und
`BEO-ALL/abschliessende-liste-unvollstaendig`.

Alle berührten Sub-Areas GF.
