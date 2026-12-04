# Review-Report: slice-167 (Verifikation) — 2026-12-04

**Review-Art:** Code (Modul 11, Verifikation) — gegen DoD, Plan §1 bis §3, §6 und §8, die Spezifikation auf
`origin/main` (Stand `fe4316f0`: `SPEC-428` Nr. 2 a), `SPEC-443` Nr. 1 bis 7, `SPEC-484`, `SPEC-239` Nr. 2 bis 4,
`SPEC-236` Nr. 5, `SPEC-346` Nr. 3, `SPEC-348` Nr. 2) und `AGENTS.md`. Das ist keine Code-Review (der erste Lauf liegt
vor), sondern ein Abgleich der Zusagen mit dem Code und den Belegen.

**Gegenstand:** `slice-167`, Zweig `slice-167`, Spitze `efdc6ca5` (gleich `origin/slice-167`). `origin/main`
(`fe4316f0`) ist in die Spitze eingemerged; der letzte Merge brachte Code von `slice-197` in `open-iam-testing`.

**Skill:** `.harness/skills/reviewer.md` (Output-Schema) · **Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:**
2026-12-04

**Vorbehalt: gleiche Maschine, anderer Kontext** (frischer Lauf, eigener Kontext; Bau, Review und Verifikation laufen
auf derselben Maschine). Die DoD-Häkchen bleiben bis zur Closure bewusst offen.

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag + Pfad
> in Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- `slice-167` (§1 bis §3, §6, §8), `slice-168` (Änderung durch diesen Slice) und der Review-Bericht
  `2026-12-04-slice-167` (0 HIGH, 3 MEDIUM, 3 LOW, 3 INFO; der erste Lauf prüfte Spitze `54553424`, die Nacharbeit
  danach hat keinen zweiten Lauf)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `AGENTS.md` §3.2, §3.7, §3.8, §4 und §6 (Belege mit Commit)

**Läufe dieser Verifikation** (alle auf `efdc6ca5`; Gates und Durchstiche im Worktree `open-iam-slice-167`, die
Mutationen in einer Wegwerfkopie des committeten Stands außerhalb des Repos; kein Prozess eines anderen Worktrees wurde
beendet):

| Lauf | Ergebnis |
|---|---|
| `make gates` | Exit 0. `contract-test`: 395 Fälle PASS, 0 FAIL (`blf-testing` 338, `open-iam-testing` 57). Stempel von `blf-testing` und den übrigen Einheiten übernommen; zwei Stempel von `open-iam-testing` neu gelaufen (F-3). Kein `NoSuchFileException`. |
| `make durchstich` | Exit 0 |
| `make durchstich-keycloak` | Exit 0 |
| `make durchstich-ganzer-weg` | Exit 0 |
| Zeilenlänge, Konfliktmarker, Suppression, Commit-Nachrichten | Alle Kotlin-Zeilen des Diffs ≤ 120 Zeichen; Zeilen über 120 stehen allein in Tabellenzeilen von Markdown (`make docs-check` im Gate grün); kein Konfliktmarker; kein `@Suppress`, `@SuppressWarnings`, `noqa`, `nolint`; keine Commit-Nachricht des Slice nennt `SPEC-*` oder `ARC-*` |
| `harness/README.md`, `docs/developer/` | im Diff unverändert (Plan §3: „keine Änderung“); keine Zahl aus dem Bestand in einer Target-Zeile (`AGENTS.md` §4) |

**Mutationen** (Wegwerfkopie, je allein am vertragskonformen Double in `src/test`, nicht über die Verletzungsliste;
Lauf `tools/repo/gradle.sh contract`, also ohne Stempel). Rot heißt: `ContractGateTest` meldet Fälle FAIL.

| Gruppe | Mutation | Ergebnis |
|---|---|---|
| M1 Form | `decide` von `ReidentificationPort` lässt 129 Zeichen zu (allein diese Operation) | rot: `PSEUDO-E2E-006.17` |
| M2 Form | `resume` lässt 129 Zeichen zu | rot: `PSEUDO-E2E-009.8` |
| M3 Schlüssel | `decide` zeichnet ohne Mandanten im Schlüssel auf (allein diese Operation) | rot: `PSEUDO-E2E-006.18` |
| M4 Initialisierung | `execute` prüft die Berechtigung vor `NOT_INITIALIZED` (allein diese Operation) | rot: `PSEUDO-E2E-006.14` |
| M5 Wiederholung | `decide` fragt bei der Wiederholung die Berechtigung nicht | rot: `PSEUDO-E2E-006.18` |
| M6 Reihenfolge | `decide` prüft bei der Wiederholung die Berechtigung vor dem Vergleich des Inhalts (allein diese Operation; Review F-4) | rot: `PSEUDO-E2E-006.18` |

Gegenproben, **spezifikations-konforme** Umsetzungen, die grün bleiben müssen (das Orakel darf nicht enger sein als die
Spezifikation). Bei G1 und G2 färbt `PseudonymViolationTest` einzelne Katalogeinträge, weil die Änderung am Double auch
die Grundlage dieser Verletzungen verschiebt; `ContractGateTest` bleibt grün, und nur der zählt hier.

| Gruppe | Umsetzung | Ergebnis |
|---|---|---|
| G1 Form | `request` und `decide` prüfen die Berechtigung vor der Form der `commandId` (Lücke G-167-1; nur beim ersten Aufruf) | `ContractGateTest` grün |
| G2 Ausfall | `execute` meldet den Ausfall vor dem Zustand (Lesart G-167-4) | `ContractGateTest` grün |
| G3 Aufbewahrung | Aufzeichnung gilt bei Gleichheit am Ablauf noch (Lücke G-167-2) | alles grün |

Nicht gelaufen: die Prüfung der Berechtigung vor der Form an `resume`, eine Mutation je Katalogeintrag und alle
Einbauten für Ziffern, Punkt und Bindestrich (Plan §3 benennt sie als nicht gebaut). Die Erwartungsmengen der
Verletzungen habe ich am Quelltext der Doubles gegen die Wirkung nachgerechnet, nicht aus dem Ergebnis des Laufs
abgeleitet; sechs Stichproben:

| Einbau | Menge im Katalog | Nachrechnung aus der Wirkung |
|---|---|---|
| `REID_COMMAND_KEY_WITHOUT_OPERATION` | `006.18` | Dieselbe Kennung desselben Principals an `request` und `decide` kommt allein in `repeatsAcrossOperations` vor; die Hilfen der übrigen Szenarien zählen `cmd-<n>` über beide Operationen fort |
| `COMMAND_ID_NO_UNDERSCORE` | `006.17`, `009.8` | Ein `_` in einer Kennung steht allein in `CommandIdForm.valid`; kein Bestandsfall und kein anderes Szenario nutzt es |
| `REID_RETENTION_TOO_SHORT` | `006.18` | Nur `006.18` rückt die Uhr um Tage vor; die übrigen Szenarien rücken um die Frist der Freigabe (eine Stunde, unter dem einen Tag der Verletzung) |
| `REID_IDENTITY_ON_EXECUTE` | `006.15` | Nur `006.15` bindet die Identitätsverwaltung und führt dann ein `execute` des Anfordernden ohne Zuordnung aus; `006.18` bindet erst nach seinen Ausführungen |
| `REID_UNAVAILABLE_MARKS_USED` | `006.16` | Nur `006.16` lässt Tresor oder Provider ausfallen (`failResolution`); `006.13` baut „nicht rückführbar“ über `makeNotReidentifiable` |
| `RUN_READY_AFTER_LOOKUP` | `009.7` | Nur `009.7` ruft vor `READY` auf |

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Träger der benannten Punkte (Review F-3) stehen nur als Vorschlagstext im Plan; auf `origin/main` liegt in `open/` und `next/` kein Slice dafür. Nummeriert sind allein G-167-1 bis G-167-4; die zwei Punkte „Spezifikation entscheidet, Fixture fehlt“ und der Punkt „Aufbau nicht herstellbar“ tragen keine Kennung. G-167-2 bis G-167-4 verweisen auf „Gleicher Slice wie G-167-1“, den es nicht gibt. | Plan §3 „Benannt statt gebaut“; Review F-3; Klasse `uebergebener-befund-ohne-traeger` | `slice-167-…md` · „den der Planner anlegt; der Vorschlagstext steht hier“ | nein — Suche nach `commandId`, `Selbst-`, `Aufbewahrung` in `open/` und `next/` ohne Treffer, die zu diesen Punkten gehören | Lücke mit Träger-Vorschlag, aber ohne Slice |
| F-2 | LOW | Die Nacharbeit zum Review (`25080027` mit Code in sechs Dateien, `c17edec4`, `d2bad53b` mit dem Umbau von `CommandIdCheck`) liegt nach dem geprüften Stand `54553424`; ein zweiter Review-Lauf fehlt. Diese Verifikation deckt die Nacharbeit durch Läufe und Mutationen, nicht durch eine Code-Review. | `.harness/skills/reviewer.md`; `AGENTS.md` §6 (Rollenwechsel) | `docs/reviews/2026-12-04-slice-167-review.md` · „Spitze des Zweigs auf 54553424“ | ja — `git log 54553424..efdc6ca5` | Nacharbeit ohne Review-Lauf |
| F-3 | LOW | Auf der Spitze sind `stempel/test-open-iam-testing-jdk21` und `-jdk25` veraltet: `make gates` hat beide neu geschrieben (`gelaufen PASS`, anderer Hash), weil der letzte Merge Code von `slice-197` brachte. Ich habe die zwei Dateien zurückgesetzt und nicht committet; der Zweig trägt die alten Hashes. | `AGENTS.md` §3.8; [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | `stempel/test-open-iam-testing-jdk21` · „hash f948fb3e…“ | ja — `make gates` auf der Spitze, danach `git status` | Stempel nach Merge nicht nachgeführt |
| F-4 | LOW | `slice-168` trägt Aussagen, die zum Stand des Codes nicht passen: Die neue DoD-Zeile und der Absatz nennen `setReady`, `bindIdentityManagement`, `assign` und `failResolution`, die Fixtures tragen zusätzlich neu `commandIdRetention` (`ReidentificationFixture`) und `principal` (`PseudonymizationRunFixture`). §1 von `slice-168` lässt die am Port sichtbaren Szenarien „Fälle gegen Testdoubles“ bleiben, die neue DoD-Zeile lässt sie auch gegen den Kern laufen. Die Datei-Tabelle von `slice-167` sagt „kein anderer Inhalt“, der Diff ergänzt auch die DoD-Zeile. | Plan `slice-167` §3 (Datei-Tabelle); `slice-168` §1, §2 | `slice-168-…md` · „bleiben Fälle gegen Testdoubles“; `slice-167-…md` · „kein anderer Inhalt“ | nein — Lesart der beiden Pläne | Pflicht im Ziel und in der DoD gegeneinander unvollständig |
| F-5 | INFO | `SPEC-443` Nr. 4 nennt, dass ein nicht mehr vorhandenes Objekt bei der Wiederholung auf Typebene gefragt wird. Kein Fall prüft es (die Fixture löscht kein Objekt), und weder der Plan noch ein Teil-Vermerk benennt es. | `SPEC-443` Nr. 4; `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` | `ReidentificationCodeScenarios.kt` · „Wiederholung von request ohne Leserecht“ | nein | Festlegung der Spezifikation ohne Fall und ohne Benennung |
| F-6 | INFO | Rest von Review F-7: Es gibt Einbauten für `_`, `Z`, `z`, `:`, den Bereich, Unicode, das Zeilenende und das erste Zeichen, keinen für `A`, `a`, die Ziffern, Punkt und Bindestrich; der Plan benennt nur Ziffern, Punkt und Bindestrich. `foreignCharacters` führt `^` (neben `_`), `\` und `]` nicht, obwohl das KDoc „neben den Rändern der Zeichenarten“ sagt. Die Fälle `valid` und `invalid` führen die Zeichen, ein Bruch an ihnen färbt `006.17` und `009.8`. | Plan §3 „Einbauten einzelner Randzeichen“; `BEO-ALL/randwert-ohne-fall` | `CommandIdForm.kt` · „Zeichen neben den Rändern der Zeichenarten“ | ja — Mutation in der Wegwerfkopie: Regex ohne `A` oder mit `^` | Einbau je Rand nicht vollständig |
| F-7 | INFO | Review F-8 und F-9 bestehen fort: `REID_IDENTITY_CHECKED_UNBOUND` färbt 17 Szenarien und wächst mit jedem Szenario, das freigibt, von Hand; `PseudonymDefect.kt` hat 594 Zeilen bei Klassengrenze 600, der Plan benennt den Schnitt vor `slice-168`. | Review F-8, F-9; Plan §3 | `PseudonymViolationTest.kt` · „REID_IDENTITY_CHECKED_UNBOUND,“ | ja — `make solid-check` bei der nächsten Verletzung | Verletzung mit Kopplung an jedes Szenario · Dateigröße an der Klassengrenze |

## Abgleich der Findings des Reviews

| Review | Stand | Beleg |
|---|---|---|
| F-1 (`006.16` enger als die Spezifikation) | behoben | `006.16` nimmt für benutztes und nicht freigegebenes Grant `REIDENTIFICATION_GRANT_INVALID` oder `PSEUDONYMIZATION_UNAVAILABLE` hin; `REID_UNAVAILABLE_BEFORE_STATE` ist entfernt; Lesart als G-167-4 im Plan; Gegenprobe G2 grün |
| F-2 (Achse Operation ohne Fall) | behoben | `repeatsAcrossOperations` und `REID_COMMAND_KEY_WITHOUT_OPERATION` (`006.18`); `006.18` prüft jetzt Mandant, Aussteller, Principal und Operation |
| F-3 (Träger ohne Slice) | **offen** | Träger als Plan-Text, kein Slice (hier F-1) |
| F-4 (Reihenfolge an `decide`) | behoben | Fall „Wiederholung von decide mit anderem Inhalt ohne Berechtigung“; Mutation M6 rot |
| F-5 (Pflicht nicht in der DoD von `slice-168`) | teils behoben | DoD-Zeile ergänzt, aber unvollständig und gegen §1 gestellt (hier F-4) |
| F-6 (Plan beschreibt abwesenden Zustand) | behoben | der Absatz „Gelesen wurden“ nennt die Kopfzeile nicht mehr |
| F-7 (Einbauten der Randzeichen) | teils behoben | drei Einbauten ergänzt (`_`, `Z`, `z`), Rest benannt (hier F-6) |
| F-8 (Kopplung `IDENTITY_CHECKED_UNBOUND`) | unverändert, INFO | hier F-7 |
| F-9 (Dateigröße) | unverändert, im Plan benannt | hier F-7 |

Aufbewahrung am Rückführungsport: `COMMAND_ID_RETENTION` steht als `commandIdRetention` an `ReidentificationFixture`
(Standard sieben Tage im Double), `006.18` prüft sechs Tage danach (Ergebnis) und 14 Tage danach (Kennung gilt als neu,
auch mit anderem Inhalt); `REID_RETENTION_IGNORED` und `REID_RETENTION_TOO_SHORT` färben genau diesen Fall; die
Gleichheit am Ablauf prüft kein Fall, und G3 bleibt grün. Der Laufport hat keine Uhr, `009.9` trägt den Teil-Vermerk.

## Abgleich der DoD (Kästchen nicht gesetzt)

| DoD-Punkt | Befund |
|---|---|
| 1 Je Code ein Szenario, rot gegen ein Double mit Verletzung | belegt: `NOT_INITIALIZED` `006.14` und `009.7` (je Operation, fünf bzw. vier Aufrufer, `READY` vor und nach), `IDENTITY_CONTEXT_MISSING` `006.15`, `PSEUDONYMIZATION_UNAVAILABLE` `006.16` je Ursache; je Zusage Einbauten im Katalog, `PseudonymViolationTest` im Gate grün. Teil-Vermerk für den Ausfall ohne Rückführung in `006.16` |
| 2 Form der `commandId` an `request`, `decide`, `resume` | belegt: `006.17` (`request`, `decide`), `009.8` (`resume`); leer, 129, Zeichen neben jedem Rand, Nicht-ASCII, Zeilenende an drei Stellen und am Ende; 1 und 128 Zeichen gültig; das Double von `resume` prüft über dieselbe `CommandIdCheck` |
| 3 Wiederholung | belegt: Ergebnis aus der Aufzeichnung, fehlende Berechtigung und fehlendes Leserecht auch bei der Wiederholung, getrennt je Principal, Aussteller, Mandant und Operation; `006.18`, `009.9` |
| 4 `make gates` grün | belegt (eigener Lauf, Exit 0) |
| 5 Review durchgeführt, Report liegt vor | der Report liegt vor (erster Lauf); der zweite Lauf über die Nacharbeit fehlt (F-2); sein Verdikt war „blockierend“ wegen F-1 bis F-3, F-3 ist offen |
| 6 Doku-Update | nicht nötig (Plan §3: „keine Änderung“; die Zeilen von `make contract-test` in `harness/README.md` und `bauen-und-testen.md` nennen die Ports ohne Zahl und ohne Fehlercode) |
| 7 bis 10 Closure-Notiz, Beobachtungs-Register, Ausgänge der Risiken aus §6, drei Paarungen | offen: §7 trägt „offen bis zur Closure“, §6 führt zwei Risiken ohne Ausgang, kein `BEO-*` fortgeschrieben; das ist der Stand vor der Closure |

## Abgleich Plan und Code

Die Datei-Tabelle in §3 stimmt mit dem Diff überein (`CommandIdForm`, `ReidentificationCodeScenarios`, `CommandIdCheck`
neu; die Doubles, `PseudonymDefect`, `PseudonymViolationTest`, `PseudonymContracts`, beide Szenarien-Dateien geändert;
`harness/` und `docs/developer/` unberührt; `slice-168` geändert, dort mehr als die Tabelle sagt, F-4). Der Diff ändert
keine Datei unter `spec/`. Die Zeilen „Gebaut“ der Tabelle „Zusage“ finden ihren Fall im Code. Keine DoD-Zeile sagt zu,
was „Benannt statt gebaut“ ausschließt. Die Spezifikations-Stellen im Einzelnen:

- `SPEC-428` Nr. 2 a): `NOT_INITIALIZED` vor Mandantenkontext, Berechtigung, Form, Suche und `limit`; konform.
- `SPEC-443` Nr. 1 konform. Nr. 2 vier Achsen mit Fall. Nr. 3 `COMMAND_ID_CONFLICT` ohne Wirkung. Nr. 4 Reihenfolge
  Inhalt, Berechtigung (Aktion, Leserecht), Bedingung nach `SPEC-348` Nr. 2 bei `APPROVE`, kein erneutes Prüfen des
  Zustands; Mandantenzustand und nicht mehr vorhandenes Objekt ohne Fall (Plan bzw. F-5). Nr. 5 Fehler zeichnet nichts
  auf. Nr. 7 Aufbewahrung am Rückführungsport. Nr. 6 betrifft keinen dieser Ports.
- `SPEC-484` Nr. 1 und 4 (`REJECT` ohne Bedingung der Identität; Reihenfolge am `resume`) konform.
- `SPEC-239` Nr. 3 c) (Reihenfolge Berechtigung, Zustand und Frist, Identität, Vier-Augen) und Nr. 4 b); `SPEC-236`
  Nr. 5; `SPEC-346` Nr. 3 c), d); `SPEC-348` Nr. 2: konform. Nicht gebaut und im Plan benannt: dieselbe Person
  (`SPEC-348` Nr. 5), `IDENTITY_CONTEXT_MISMATCH` (`SPEC-346` Nr. 3 b)).
- Orakel gegen die Spezifikation: kein Fall setzt eine Reihenfolge, die die Spezifikation offen lässt (Gegenproben G1
  bis G3 grün). Die Reihenfolge Berechtigung vor Ausfall bei `execute` ist Wortlaut („In dieser Reihenfolge“ in
  `SPEC-239` Nr. 4 b), die Berechtigung steht an erster Stelle); der Plan führt sie als gegeben, nicht als Lesart.
- Kommentare (`AGENTS.md` §3.7): kein Konjunktiv über eine verworfene Alternative, kein abwesender Text in den
  geänderten KDocs und Kommentaren; die Kommentare der neuen Szenarien sagen, was der Fall prüft.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `CommandIdForm`, `CommandIdCheck` gegen `SPEC-443` Nr. 1 | geprüft, ohne Befund außer F-6 |
| `006.14`, `009.7` | geprüft, ohne Befund; Mutation M4 rot |
| `006.15` | geprüft, ohne Befund; Fälle stützen sich auf `SPEC-348` Nr. 2 und `SPEC-346` Nr. 3, nicht auf eine Reihenfolge außerhalb von `SPEC-239` Nr. 3 c) |
| `006.16` | geprüft, ohne Befund; Gegenprobe G2 grün |
| `006.17`, `009.8` | geprüft, ohne Befund; M1, M2 rot, Gegenprobe G1 grün |
| `006.18`, `009.9` | geprüft, ohne Befund außer F-5; M3, M5, M6 rot, G3 grün |
| `PseudonymDefect`, `PseudonymViolationTest` (Mengen) | geprüft, ohne Befund außer F-7; sechs Stichproben von Hand nachgerechnet |
| Drei Durchstiche | Exit 0 auf dem verifizierten Stand ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) |
| Suppression, `git mv`, Zeilenlänge, Konfliktmarker, Spec-Decke | geprüft, ohne Befund |
| Stempel, `harness/README.md` (`AGENTS.md` §3.8, §4) | Stempel nur durch Läufe geschrieben (Commits „Stempel des Laufs“); zwei Stempel auf der Spitze veraltet (F-3); keine Zahl in einer Target-Zeile |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Lücke mit Träger-Vorschlag, aber ohne Slice · Nacharbeit ohne Review-Lauf · Stempel
nach Merge nicht nachgeführt · Pflicht im Ziel und in der DoD gegeneinander unvollständig · Festlegung der Spezifikation
ohne Fall und ohne Benennung · Einbau je Rand nicht vollständig · Verletzung mit Kopplung an jedes Szenario

## Verdikt

**Merge-blockierend:** ja — wegen F-1 (MEDIUM), gemessen an der Bedingung, die der Review selbst nennt (jeder benannte
Punkt hat einen Slice in `open/`). Der Code ist konform: DoD-Punkte 1 bis 4 sind belegt, `make gates` und alle drei
Durchstiche laufen auf dem Stand grün, sechs Mutationen färben den erwarteten Fall, drei spezifikations-konforme
Umsetzungen bleiben grün. F-2 bis F-7 blockieren nicht.

**Offene DoD-Punkte:** 7 bis 10 (Closure-Notiz mit Lerneintrag, Beobachtungs-Register, Ausgänge der Risiken aus §6, drei
Paarungen); Punkt 5 formal erfüllt, der zweite Lauf über die Nacharbeit fehlt.

**Übergabe:** F-1 und F-4 an den Planner (Slices für G-167-1 bis G-167-4 und die drei weiteren Punkte anlegen, Kennungen
vergeben, `slice-168` angleichen), F-2, F-3, F-5 und F-6 an den Implementer (Stempel committen; F-5 und F-6 als Fall,
Einbau oder Teil-Vermerk), G-167-1 bis G-167-4 an den Architect. Die **Finding-Klassen** gehen in die Slice-Closure §7.
Dieser Report ist ein Lauf-Beleg.
