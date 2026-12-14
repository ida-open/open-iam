# Verifikations-Report: slice-407 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und die Hard Rules
(`AGENTS.md` §3.7, §3.8). Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der
Diff-Review (Reviewer, Report `2026-12-14-slice-407-review.md`). Es folgt keine weitere Nachschau.

**Gegenstand:** slice-407, Zweig `slice-407`, Kopf `766c763b2`; Basis `c45e779a2`. `main` ist seitdem um fünf Commits
gewachsen, keiner berührt `spec/specification.md`, `blf/testing`, `iam/application/open-iam-access`,
`tools/repo/ports` oder die Matrix.

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, Diff `main...slice-407`, `spec/specification.md` (Stellen selbst geöffnet). Läufe unter
`systemd-run --scope` mit `MemoryMax` und `timeout`, vor Gradle `free -g` und `pgrep -ax make`; nie zwei schwere
Läufe von mir gleichzeitig. Kein `make gates` (siehe unten), kein E2E-Target, kein Docker, kein Push.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` (4 GB) | Exit 0, 2575 Dateien, 0 Befunde |
| `make umzugsbilanz` | PASS; Basis `c45e779a2`; Fälle der Basis 2309, des Arbeitsbaums 2311; bilanzpflichtig 0, Befunde 0 — kein Fall fällt weg |
| `bash tools/repo/spec-abdeckung.sh` | 1245 Fälle mit Kennung, 0 Befunde; erzeugt die Matrix byte-gleich zur committeten (`git status` sauber) |
| `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“ (ohne Docker) |
| `gates-passed.head` | nennt `766c763b2`, gleich dem Kopf; den Gate-Lauf habe ich nicht selbst wiederholt, nur den Nachweis gelesen |
| Grundlauf `:blf-testing:test --tests '*PolicyViolationTest*'` in Wegwerfkopie des Kopfes | grün (alle elf neuen und geänderten Sollmengen stimmen) |
| Änderung des Reports der Review (`git show 766c763b2 -- docs/reviews/...`) | allein die Kopfzeilen „Eingangs-Kontext“: ADR- und LH-Kennungen zu Links, Zeilenumbrüche; Befunde, Verdikt, Mutationstabelle unverändert |

---

## DoD, Zeile für Zeile

| Zeile | Befund |
|---|---|
| `SPEC-304` Nr. 1: je ein Zustandsfall mit Aufbau, Orakel nach `SPEC-388` Nr. 1 e) (1) bzw. (2), Gegenprobe | erfüllt. Zeilen `ERS-CT-01` und `PRS-CT-01` neben `CVP-CT-01`; der Satz nennt beide; Historienzeile 2026-12-14. Aufbau, Orakel und Gegenprobe der Zeilen stimmen mit den Rümpfen `assignmentState` und `accessState` überein (Zuweisungen `live`/`ended-open`/`ended-bounded`, Kennung unter B unbeendet; Zugriffe vorgemerkt/bestehend/beendet, unter B vertauscht). Kein ADR- und Slice-Verweis in der Spec |
| Fälle laufen im Katalog gegen Double und gegen die Quellen von `open-iam-access`; je Gegenprobe ein eingespielter Defekt mit Sollmenge | erfüllt. `module.tsv` führt `ISO-01 ERS-CT-01` und `ISO-01 PRS-CT-01`; die sechs Defekte stehen in `PolicyDefect` und in `PolicyViolationTest` mit Sollmenge allein des neuen Falls; die bestehenden Defekte, die auch den neuen Fall färben, tragen ihn zusätzlich (stimmt im Grundlauf). Die Läufe in `make test` und `make contract-test` habe ich nicht selbst gefahren; `make stempel-check` bestätigt gültige Stempel der Test-Tasks |
| Tags | erfüllt. Die beiden neuen Unit-Tests tragen `@spec SPEC-304 Nr. 1` und `SPEC-388 Nr. 1 e) (1)` bzw. `(2)`; die Matrix zählt `SPEC-304` 2→4, `SPEC-388` 27→29, `ERS-CT-01`/`PRS-CT-01` je ein Fall; Befund 0; die Matrix liegt vor, `main` hat seit der Basis keine Matrix-Eingänge geändert. Die Fälle des Katalogs (Hauptcode) tragen ihre Kennung im KDoc wie `CVP-CT-01`; eine Tag-Pflicht für Hauptcode nennt der Plan nicht |
| Doku bei öffentlichem Vertrag | erfüllt. `docs/user/eigenen-adapter-schreiben.md` nennt beide Fälle, die drei neuen Funktionen und die Voreinstellung |
| Review durchgeführt | Report liegt vor; F-1 durch Nr. 9 in slice-446 und Plan §3 geschlossen, F-2 (Mutationstabelle) ergänzt |
| `make gates`, Closure-Notiz, Register, §6-Ausgang, Paarungen | Sache der Closure; Haken setzt der Planner |

**Abgleich mit „Benannt statt gebaut“ und „Ausdrücklich NICHT“ (§1):** keine DoD-Zeile sagt zu, was §1 ausschließt.
`ResponsibilitySource` und `SPEC-388` bleiben unberührt (`git diff` nennt weder `ResponsibilitySource*` noch eine Zeile
von `SPEC-388`); die ausgelieferten Quellen in `src/main` von `open-iam-access` sind nicht geändert.

---

## Abweichung Nr. 9 in slice-446

- Wortlaut gegen die Spezifikation: `SPEC-388` Nr. 1 e) (2) nennt kein Ende der Vormerkung und keinen Zeitpunkt;
  `SPEC-424` Nr. 4 nennt „Berichte, Katalog und Prüfungen“, nicht `planned`; `SPEC-315` Nr. 6 nennt Berichte,
  Prüfungen der Schranke und die Sollzustandsberechnung. Die Beschreibung trifft zu; Lesart A und B sind beide
  haltbar. Die Aussage zum Fall (`planned` liefert `SCHEDULED` mit `validTo` ≤ `now` nicht, > `now` und ohne Ende
  schon) stimmt mit dem Fall in `AccessSourcesContractTest` überein.
- Zählwörter und Nummernlage konsistent: Kopf („Nummer 9 aus slice-407“), Ziel (Nr. 9), DoD („Nummer 1 bis 9“),
  Closure-Trigger („neun Nummern“), Tabelle §3 (neue Zeile für `AccessSourcesContractTest` und `RecordPlannedAccess`),
  Bezug ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)), Berührte Spec-Stellen.
  „Nummern 1 bis 8“ in der Zeile der Testdateien in §3 ist richtig (Nr. 9
  hat eine eigene Zeile).
- Nr. 1 bis 8 unverändert: `git diff main...slice-407 -- docs/plan/planning/open/slice-446-*` berührt allein Kopf,
  Ziel, DoD, Tabelle §3, Closure-Trigger und fügt Nr. 9 hinzu; der Satz zu den KDocs von Nr. 5 bis 8 ist um die
  Klammer zu Nr. 9 ergänzt, im Sinn unverändert.

---

## Tags gegen Rümpfe

`Rollenquelle besteht den Zustandsfall …` ruft `EffectiveRoleSourceContract.run` und prüft den Fall `ERS-CT-01` auf
`PASS`; `Vormerkungsquelle besteht den Zustandsfall …` dasselbe für `PRS-CT-01`. Ihre Tags (`SPEC-304` Nr. 1,
`SPEC-388` Nr. 1 e) (1)/(2)) nennen nicht mehr, als der Katalogfall prüft; das Ende der Vormerkung steht nur im KDoc
der Klasse und im weiter ungetaggten Bestandsfall. Klasse „Tag nennt mehr als der Fall prüft“: kein Befund.

---

## Mutationsproben (eigener Lauf)

Wegwerfkopie `../open-iam-s407-ver` des Kopfes, Gradle mit gepinnten JDKs unter `systemd-run` 8 GB, danach mit
`git worktree remove` entfernt.

| Mutation | Lauf | Ergebnis |
|---|---|---|
| keine (Grundlauf) | `PolicyViolationTest` | grün |
| Double: `PLANNED_INCLUDES_ENDED` wirkt wie kein Defekt (`state == SCHEDULED`) | `PolicyViolationTest` | rot allein bei `planned-relation-source PLANNED_INCLUDES_ENDED` (entspricht Nr. 5) |
| `RecordPlannedAccess`: `== SCHEDULED` → `!= ENDED` | `:open-iam-access:test` | rot: Zustandsfall, „Vormerkungsquelle liefert allein geplante …“, ISO-01-Katalog der Vormerkungsquelle (drei Tests wie Nr. 9) |
| `RecordEffectiveRoles`: Filter auf `ENDED` entfernt | `:open-iam-access:test` | rot: Zustandsfall, „Rollenquelle übergeht beendete Zuweisungen“, ISO-01-Katalog der Rollenquelle (drei Tests, wie Nr. 7/8; der Filter ist für `effective` und `unended` einer) |

Die übrigen sieben Proben des Plans habe ich nicht nachgefahren; ihre Sollmengen sind im Grundlauf als exakt belegt.

## Restrisiko des Implementers: fremde Fixture

Probe: Testfixture mit gelöschten Überschreibungen von `assignEnded`, `reserveExisting`, `reserveEnded`. Es übersetzt;
`ERS-CT-01` und `PRS-CT-01` melden `FAIL … UnsupportedOperationException: RoleAssignments.assignEnded fehlt in der
Fixture` (bzw. `PlannedAccess.reserveExisting …`); `ISO-01` besteht als Fall. Die Behauptung des Plans stimmt.
Folge, die der Plan und die Doku schon nennen: Ein Aufrufer, der den ganzen Bericht auf `PASS` prüft, sieht nach dem
Wechsel rot, bis seine Fixture die Funktionen überschreibt.

---

## Befunde

Keine blockierenden.

- INFO: Nach dem nächsten Merge von `main` in den Zweig ist die Matrix erneut zu erzeugen, falls `main` sie bis dahin
  ändert (Plan §2, „nach dem letzten Merge“); Stand heute stimmt sie.
- INFO: `make gates` habe ich nicht selbst bestätigt; der Nachweis am Kopf liegt vor.

**Verdikt:** erfüllt.

**Auflagen:** keine.
