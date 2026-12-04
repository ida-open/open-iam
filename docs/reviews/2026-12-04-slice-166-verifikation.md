# Review-Report: slice-166 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan und die Entscheidungen; Frage: Bauen wir es
richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-166 auf Zweigspitze `0f16fa03` (`origin/slice-166`, Merge von `origin/main` auf `fb2b1826`);
Review-Report `2026-12-04-slice-166-review`, Nacharbeit `5ee9e03c`, Stempel `351f8d9c`.

**Skill:** keiner (Verifier-Rolle) · Gleiche Maschine, anderer Kontext (frischer Verifier-Lauf; Worktree
`open-iam-slice-166` nur gelesen und gefahren, Mutationen in einer Wegwerfkopie des committeten Stands).
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-166`, `SPEC-239`,
> [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-166 (§1 bis §3, §6, §8), die Lücken G-4, G-5, G-6 und G-9a aus `slice-138`, die Träger `slice-167`
  und `slice-168` (beide `open/`)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- Spezifikation auf `origin/main` (nach `git fetch` gelesen): `SPEC-239` Nr. 3 und 4, `SPEC-241`, `SPEC-411` Nr. 1,
  4, 5, `SPEC-441` Nr. 4 e), `SPEC-484`, `SPEC-500`
- Review-Report `2026-12-04-slice-166-review`
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers:**

- `make gates` im Worktree auf `0f16fa03`: Exit 0 im ersten Lauf; `contract-test` 200 Fälle PASS, 0 FAIL; `stempel`:
  40 von 42 Einheiten übernommen, zwei Stichproben bestanden, `stempel-check` gültig; danach Arbeitsbaum sauber (der
  Lauf schrieb keinen Stempel um). `PseudonymViolationTest` 275 Fälle, `PseudonymTypesTest` 3, `KennungOrderTest` 3,
  jeweils 0 Fehler.
- Die Änderung berührt Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, die keine
  Markdown-Datei sind (`blf-api`, `blf-testing`). Beleg nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), auf `0f16fa03`
  gefahren: `make durchstich` Exit 0 (7 + 1 + 11 + 9 + 8 + 6 + 12 Tests, 0 Fehler),
  `make durchstich-keycloak` Exit 0 (13 Tests), `make durchstich-ganzer-weg` Exit 0 (1 Test); keine Übersprünge.
- Mutationsprobe in einer Wegwerfkopie (`git archive` des Stands, je ein Eingriff in ein Testdouble, `contract`-Lauf des
  Testkits, danach zurückgesetzt): fünf von fünf Eingriffen färben `ContractGateTest` rot (Tabelle unten).
- `make docs-check-host` auf den Stand mit diesem Report: 0 Befunde. Zeilenlänge der geänderten Kotlin-Zeilen: keine
  über 120 Zeichen; `@Suppress`, `@SuppressWarnings`, `noqa`, `nolint`: kein Treffer.
- Belegstand: `0f16fa03` liegt nicht auf `main`; sein Vorgänger auf `main` ist `fb2b1826`. `origin/main` steht
  inzwischen auf `0a0a1242`; seit `fb2b1826` kam keine Änderung an `SPEC-239`, `SPEC-241`, `SPEC-411`, `SPEC-484`,
  `SPEC-500` und an `SPEC-441` Nr. 4 hinzu (allein Nr. 5 und 6, Outbox und Neuberechnung), und keine Datei von
  slice-166 liegt unter den Dateien, die sich seitdem auf `main` ändern.

| Eingriff in ein Testdouble (Wegwerfkopie) | Ergebnis |
|---|---|
| `execute` ohne Mandantenprüfung (`MemoryReidentification`) | `ContractGateTest` rot |
| Frist zum Zeitpunkt `expiresAt` inklusive (`MemoryReidentification`) | `ContractGateTest` rot |
| Ordnung der Läufe nach `UUID.compareTo`, vorzeichenbehaftet (`MemoryPseudonymizationRuns`) | `ContractGateTest` rot |
| Ordnung der Ablage nach `UUID.compareTo` (`MemoryArchives`) | `ContractGateTest` rot |
| `request` nimmt ein stabiles Attribut hin (`MemoryReidentification`) | `ContractGateTest` rot |

---

## Findings

Keine Verletzung der DoD, des Plans oder einer Entscheidung. Die Befunde sind Anmerkungen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Die Nacharbeit zu den Befunden F-1 bis F-8 des Reviews ist nicht von einem zweiten Review-Lauf gelesen; ob F-1 bis F-8 behoben sind, prüft dieser Report am Quelltext und mit Läufen (Abschnitt „Befunde des Reviews“), er ersetzt kein Review. | `AGENTS.md` §6 (Rollenfolge) | `2026-12-04-slice-166-review.md` · „Merge-blockierend: ja — wegen F-1“ | ja — Lauf des Reviewers auf `0f16fa03` | Nacharbeit zu einem MEDIUM ohne zweiten Lauf |
| V-2 | INFO | Die Zelle „Gebaut“ der Zeile G-5 in §3 sagt „`APPROVE` bei Gleichheit, `REJECT` eine Millisekunde davor (`APPROVE` und `execute` taten es schon)“; die Klammer bezieht sich allein auf „eine Millisekunde davor“ und ist so nicht zu lesen. Der Code macht beides (`.3`: `late` und `rejectBefore`, `approveAtLimit`). | Plan §3 | `slice-166-…md` · „(`APPROVE` und `execute` taten es schon)“ | nein — Lesart der Zelle | Klammer der Zelle mehrdeutig |
| V-3 | INFO | `slice-168` (Plan in `open/`) bekommt einen Absatz, der die Umsetzung von `mixedObject` und `makeNotReidentifiable` im Kern als Gegenstand nennt. Der Eingriff ist additiv: Ziel, Abgrenzung, Trigger und DoD von `slice-168` bleiben; er legt den Träger fest, den der Plan von slice-166 nennt (F-7 des Reviews). Vertretbar, solange `slice-168` keinen Anspruch hat; er hat keinen (`open/`). | Plan §3 „Pflicht der Fixture“ | `slice-168-…md` · „Die Fixture von `ReidentificationScenarios` (`mixedObject`, `makeNotReidentifiable`, aus `slice-166`)“ | nein | Träger in fremdem Plan benannt |
| V-4 | INFO | Zwei Fragen an den Architect bleiben offen und sind im Plan benannt, nicht verdeckt: die Sortierfolge (Collation) des Textes von `entry_key` und `markId`, und ob eine Abweisung mit `ACCESS_DENIED` am Fristende den Übergang nach `EXPIRED` auslöst (am Port nicht von der Ableitung beim Lesen zu trennen). Der Code behauptet nichts darüber hinaus: die Szenarien lesen `EXPIRED` über `read`, `KennungOrderTest` beschränkt sich im KDoc auf die Ordnung der Java-Textform. | `SPEC-411` Nr. 5, `SPEC-239` Nr. 4 | `slice-166-…md` · „Fragen an den Architect (keine Fälle erfunden)“ | nein — Spec-Lücken | Lücke in der Spezifikation, im Plan benannt |

## Befunde des Reviews (F-1 bis F-8)

| Befund | Stand | Beleg |
|---|---|---|
| F-1 (MEDIUM, `execute` mit Principal eines anderen Mandanten) | behoben | `.12` ruft `execute` je Zustand (`REQUESTED`, `REJECTED`, `USED`, `APPROVED`, `EXPIRED`) mit anderem Principal, anderem Aussteller, gleichem Principal und Aussteller in Mandant B (mit `REQUEST` und `APPROVE`), ohne Berechtigung, ohne Leserecht; jeder `ACCESS_DENIED`, Zustand danach unverändert. Der Einbau `REID_EXECUTE_IGNORES_TENANT` färbt allein `.12` (`PseudonymViolationTest` grün); der Eingriff „`execute` ohne Mandantenprüfung“ im konformen Double färbt `ContractGateTest`. |
| F-2 (LOW, Zeilen über 120) | behoben | keine geänderte Kotlin-Zeile über 120 Zeichen. |
| F-3 (LOW, Rand der Ordnung in der Ablage) | behoben | `DLA-CT-01` führt `UUID(1L, 0x7f00…)` und `UUID(1L, Long.MIN_VALUE)` (gleicher erster Long, höchstes Bit im zweiten) neben `UUID(Long.MIN_VALUE, 1)` (höchstes Bit im ersten); Einbau `ARCHIVE_TIE_BY_LOW_BITS_SIGNED` färbt allein `DLA-CT-01`; der Eingriff „Ordnung nach `UUID.compareTo`“ färbt `ContractGateTest`. |
| F-4 (LOW, DoD-Zeile zu weit) | behoben | DoD Punkt 2 nennt „G-6 am Aufruf `request`“, führt „dass dabei keine Freigabe entsteht“ als in §3 nicht gebaut und nimmt `DLA-CT` und `DMA-CT` aus. |
| F-5, F-6 (INFO, Spec-Lücken) | im Plan §3 als Fragen an den Architect benannt | siehe V-4. |
| F-7 (INFO, Fixture-Pflicht ohne Träger) | behoben | Plan §3 „Pflicht der Fixture“ mit Träger `slice-168`, der Plan von `slice-168` führt sie (V-3). |
| F-8 (INFO, Prüfung trivial erfüllt) | behoben | die Zeile `assertTrue(ids.all { … lowercase() })` fehlt in `KennungOrderTest`; KDoc und Plan beschränken die Aussage auf die Java-Textform nach UTF-16-Einheiten. |

## DoD Punkt für Punkt

Kästchen setzt dieser Report nicht; „erfüllt“ heißt: am Code belegt.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1. Typen von `grantId`, `runId`, `cursor`, `markId`, `payload` | erfüllt | `PseudonymTypesTest` liest die Java-Signaturen von `ReidentificationPort`, `PseudonymizationRunPort`, `DeletionLogArchive`, `DurableMarkArchive` und die Felder gegen `SPEC-484` (Typen) und `SPEC-411` Nr. 1: `grantId`, `runId`, `objectId` UUID, `cursor`, `markId`, `payload`, `commandId` Text, `limit` ganze Zahl; keine Signatur im Diff geändert (`blf-api` allein KDoc). |
| 2. Szenarien `PSEUDO-E2E-006` mit festgelegten Abweisungen, Ordnung `PSEUDO-E2E-009` | erfüllt | G-5: `.3` hält `execute`, `APPROVE`, `REJECT` an `expiresAt` selbst rot und eine Millisekunde davor grün (Fristbeginn nach der Freigabe neu), danach Zustand `EXPIRED`; G-6: `.6` weist `request` ab (auch gemischt, ohne stabiles im Antrag lieferbar), `.13` lässt `request` und `decide` gelingen und weist `execute` zuletzt ab, ohne Teilergebnis, Zustand `APPROVED`; G-9a: `.12` Prüfreihenfolge und Zustand × Aufrufer, `.2`, `.5`, `.7`, `.10` mit festem Code statt `expectFailure`; Ordnung: `009.6` mit erstem Byte `0x00`, `0x7f`, `0x80`, `0xff` und gleichem ersten Long bei verschiedenem zweiten, in anderer Reihenfolge eingefügt, Seiten zu 1, 2, 3 und 6; grün gegen das konforme Double (`ContractGateTest`), rot gegen 23 neue Einbauten des Katalogs (`PseudonymViolationTest`: Mengen gleich, nicht Teilmenge). `DLA-CT` und `DMA-CT` unverändert in den Abweisungen, begründet (`SPEC-500`: „Ausnahme“; `SPEC-411` nennt keinen Code). |
| 3. `make gates` grün | erfüllt | Exit 0 auf `0f16fa03`, siehe Läufe. |
| 4. Review durchgeführt, Report liegt vor | erfüllt | `2026-12-04-slice-166-review` (0 HIGH, 1 MEDIUM, 3 LOW, 4 INFO); Nacharbeit siehe V-1. |
| 5. Doku-Update | offen bei Closure | kein öffentlicher Vertrag geändert (KDoc, Testkit); `harness/README.md` §Sensors nennt keine Zahl aus dem Bestand und ändert sich nicht; ob der Punkt „nicht berührt“ lautet, entscheidet die Closure-Notiz. |
| 6. Closure-Notiz mit Steering-Loop-Lerneintrag | offen | §7 steht auf „offen bis zur Closure“. |
| 7. Beobachtungs-Register fortgeschrieben | offen | kein Eintrag unter `docs/plan/planning/observations/` im Diff; die Klassen des Reviews (Mandantengrenze eines Pfads ohne Fall, Randwert der Ordnung nur an einer Stelle, DoD-Zeile ohne die Einschränkung des Plans u. a.) gehen mit der Closure in §7 und ins Register. |
| 8. Risiken aus §6 mit Ausgang | offen | beide Risiken stehen auf „bei Closure“; das erste ist gemessen (Plan §3, `KennungOrderTest`, `DLA-CT-01`), das zweite hält `BEO-ALL/tragende-stelle-ohne-fall` (die Mutationen oben färben je einen Fall). |
| 9. Paarungen (Anker · Folge-Slice · Register) | offen | Folge-Slices `slice-167` und `slice-168` benannt; Anker und Register bei der Closure. |

## Plan gegen Code

| Plan §3 | Code |
|---|---|
| `blf-api` allein KDoc, keine Signatur | stimmt: `Archives.kt`, `Reidentification.kt`, nur Kommentare. |
| `ReidentificationScenarios`: `.3`, `.5`, `.6`, `.7`, neu `.12`, `.13`; Fixture um `mixedObject`, `makeNotReidentifiable` | stimmt. |
| `PseudonymizationRunScenarios` neu `.6` | stimmt (`009.6`). |
| Doubles, Katalog, `PseudonymViolationTest`, `PseudonymContracts`, neu `PseudonymTypesTest`, `KennungOrderTest` | stimmt; `PseudonymContracts` führt `006.1` bis `006.13` und `009.1` bis `009.6`. |
| Plan §3 (Wortlaut DoD Punkt 2), Stempel | geändert, der Wortlaut von DoD Punkt 2 im Commit `2e69245d` vor dem Code; Stempel allein als Ergebnis von Läufen (`make stempel-check` grün). |
| Nicht im Plan, aber im Diff | allein der Absatz in `slice-168` (V-3) und der Review-Report. |
| „Ausdrücklich NICHT“ (Spezifikation, Tresor und Schlüsselsatz, `PrincipalIdentity`, Läufe in `blf-security`) | nichts davon im Diff; der Diff ändert keine Datei unter `spec/`. |
| „Benannt statt gebaut“ | nichts in der DoD zugesagt, was dort steht (keine Freigabe bei Abweisung, Antwort verrät nichts über das Bestehen): DoD Punkt 2 nennt es ausdrücklich als nicht gebaut. |

## Spezifikation gegen Code

`SPEC-239` Nr. 3 a), g) (Frist: verstrichen, sobald die Uhr `expiresAt` erreicht), Nr. 4 (Codes, Zustand
`EXPIRED`), Nr. 4 a) (`request` weist stabiles Attribut ab; Rückführbarkeit erst `execute`), Nr. 4 b) (Reihenfolge
Berechtigung und Leserecht, Anfordernder, Zustand und Frist, Rückführbarkeit); `SPEC-484` Nr. 1, 3, 5 (Mandant) und
Typen; `SPEC-411` Nr. 1 und 5; `SPEC-441` Nr. 4 e) (vorzeichenlose Folge der 16 Bytes, Textform in Kleinbuchstaben):
Szenarien, Doubles und KDoc stimmen überein; kein Widerspruch zwischen den Stellen gefunden.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund — in den geänderten Kotlin-Zeilen kein Konjunktiv über eine verworfene Alternative, kein Verweis auf Review-Befund oder Slice. |
| Suppression (`AGENTS.md` §3.2) | geprüft, ohne Befund. |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund — `make gates` ändert nach dem Lauf keine Datei unter `stempel/`; `make stempel-check` Exit 0. |
| Zahlen im Bestand (`AGENTS.md` §4) | geprüft, ohne Befund — keine Target-Zeile geändert; die Zahlen dieses Reports stammen aus den hier gefahrenen Läufen. |
| Zeilenlänge | geprüft, ohne Befund — Kotlin höchstens 120; `make docs-check-host` 0 Befunde. |
| Decken-Regel (`AGENTS.md` §3.4) | geprüft, ohne Befund — keine Commit-Nachricht des Zweigs gegenüber `origin/main` nennt eine `SPEC-*`- oder `ARC-*`-Kennung; der Diff ändert keine Spec-Datei. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Nacharbeit zu einem MEDIUM ohne zweiten Lauf · Klammer der Zelle
mehrdeutig · Träger in fremdem Plan benannt · Lücke in der Spezifikation, im Plan benannt

## Verdikt

**Merge-blockierend:** nein — Code und Plan stimmen mit der DoD (Punkte 1 bis 4) und der Spezifikation überein; die
Punkte 5 bis 9 sind Closure-Pflichten und stehen aus, sie sind keine Verletzung. Der Beleg gilt für `0f16fa03`; vor dem
Merge in den Hauptzweig bringt der Lauf `origin/main` (jetzt `0a0a1242`) in den Zweig und fährt `make gates` neu
(`AGENTS.md` §6, Belege mit Commit).

**Übergabe:** an den Planner; V-4 an den Architect (Spec-Lücken, keine Code-Befunde). Die Closure-Notiz nennt die
Klassen aus Review und Verifikation. Dieser Report ist ein Lauf-Beleg und setzt kein Kästchen der DoD.
