# Review-Report: slice-562 — zweite Nachschau — 2026-12-30

**Review-Art:** Unabhängige Nachschau zum Code-Review gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** slice-562 ab `c329ab5252e225b9e4fe488e1c22a5902869a48a` auf `main`.
Geprüft sind die Korrekturen zu F-8 und F-9 und die unmittelbar betroffenen Regeln.
Auf dem Zweig `slice-562` folgen auf die erste Nachschau die Änderungen an `ContractCases.kt`,
`StandCauseConfirmationCases.kt`, `StandCauseProgramErrorTest.kt`, `ProcessStepReadCausesTest.kt` und
`ProzessHerkunftSpeicherTest.kt` mit Plan und Sensoren. Die letzte Übernahme umfasst Matrix und Stempel.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- slice-562 §3 B3, B4, B8 und B9, Erstbericht F-1 bis F-7, erste Nachschau F-8 und F-9,
  `nachschau-562-r2.md`, [Planreview](2026-12-25-slice-562-plan-review.md) und
  [Parallelstart](2026-12-30-slice-562-plan-review-parallel.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m).
  [Architektur](../../spec/architecture.md) ARC-004, ARC-072 und ARC-085 bis ARC-088.
  Schnitt zu slice-616, slice-621, slice-622, slice-750, slice-792 und slice-793.
- [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 6 bis 8 und CNF-03,
  [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6,
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) und
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md).
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/agents/reviewer.md` und
  `.claude/commands/implement-slice.md` Schritt 18.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-10 | MEDIUM | Fällt die Datenhaltung schon beim Öffnen der Transaktion für den Sperrvergleich mit `UNAVAILABLE` aus, meldet PERS-CT-29 einen Vertragsbruch (`FAIL`). Die Bestätigung kam nicht zum Aufruf, der Bericht müsste `ERROR` ausweisen. | SPEC-087 Z. 16254–16266, SPEC-299 Nr. 2 e) | `ContractCases.kt` Z. 168 · `val failure = AbortedTransactions.catching(call)`, `StandCauseConfirmationCases.kt` Z. 133 · `expectProgramError("Commit nach abgefangenem Konflikt")` | nein, die Gegenprobe zum Ausfall wirft allein `ContractError` | Ausfall der Transaktion gilt als Vertragsbruch |

### Ausgang je Befund der ersten Nachschau

**F-8 behoben.** Bei fehlender Sperre, Versionsangabe an einer Kante und Zugriff nach Abbruch
verlangt `StandCauseConfirmationCases.kt` Z. 127–151, 222 und 290–299 keine konkrete Ausnahmeklasse.
Das gilt auch für den Commit nach abgefangenem Konflikt, sowohl beim Vergleich als auch bei der Anlage
des Trägers und des Objekts. Der ursprüngliche Konflikt bleibt auf `CONFLICT` geprüft. Die Lesart zur
fehlenden Sperre steht in §3 und am Fall. Eine neue Transaktion liest die unveränderte Menge und prüft,
dass die Liste der Bestätigenden leer ist.

`StandCauseProgramErrorTest.kt` Z. 18–66 spielt die Antworten über den öffentlichen Einstieg und
`MemoryPersistence` ein. Die eigene Ausnahme besteht. Eine erfolgreiche Lesung und ein weiterer
`CONFLICT` nach Abbruch ergeben jeweils `FAIL`, ein direkter `ContractError` ergibt `ERROR`.
F-10 betrifft die übrigen Ausfallanzeigen der Transaktion.

**F-9 behoben.** `ProzessHerkunftSpeicherTest.kt` Z. 110–141, 383–425 und 556–570 setzt `unknown`
am Attribut der Version 1 vor der Änderung durch W. Der Träger unter der Sperre enthält bei Version 2
W und `unknown`, bevor V und F bestätigen. Mit und ohne Rückpfad bleibt O ohne Zuweisung
(`CAUSES_MISSING`). N erhält die neue Rolle mit W, V und F und allein beim Rückpfad auch K.
`ProcessStepReadCausesTest.kt` Z. 381–432 trennt die Schreibschritte in Transaktionen und prüft die
Versionsübergabe am gebundenen Speicher. Die Zusatzvariante mit berechnetem Wert bleibt getrennt.

### Reichweite von F-10

`AbortedTransactions.kt` Z. 25–27 reicht `ContractError` und `ContractViolation` weiter.
Ein `TransactionFailed` kommt als Wert zurück. Für `UNAVAILABLE` und `OUTCOME_UNKNOWN` verwirft
`expectProgramError` den Wert mit einer neuen `ContractViolation` ohne Ursache. Dasselbe geschieht
in `expectConflict` Z. 145–147, etwa bei einem Verbindungsverlust während der konkurrierenden Anlage.
`observe` in `ContractCases.kt` Z. 115–150 sieht nur noch die verletzte Testaussage.
Auch die nachträgliche Probe der Testinstanz lässt `FAIL` bestehen.

Die Klasse betrifft im geänderten Ablauf den Aufruf ohne Sperre, den Vergleich unter der Sperre,
die Versionsangabe an der Kante sowie beide konkurrierenden Anlagen samt Folgeabfragen und Abschluss.
`ContractReportTest.kt` Z. 95–114 belegt die allgemeine Einstufung für beide Ausfallarten und den
gewöhnlichen Konflikt. Dort erreichen die Ausnahmen den gemeinsamen Ablauf direkt.

### Prüfweg und Laufbelege

Die Suche in der [Spezifikation](../../spec/specification.md) umfasste `PERS-CT-29`, `CNF-03`,
`StandCauseStore`, `lockForConfirm`, `usedVersion`, `positionVersions`, `confirmedFrom`, `TransactionFailed`,
`UNAVAILABLE`, `OUTCOME_UNKNOWN`, „Ausnahme ohne Fehlercode“ und „nicht erreichbare Infrastruktur“.
Gelesen wurden SPEC-087, SPEC-299 Nr. 2 c) bis f), SPEC-441 Nr. 2 a) und d), Nr. 4 g) und Nr. 9,
SPEC-446 Nr. 3 h), SPEC-402 Nr. 7 d), SPEC-457 Nr. 5 a), SPEC-542 Anm. 10 Nr. 1 a) und
SPEC-994 Nr. 6 bis 8 und 11.

Eigene Archivkopie des Lieferstands. `r2-pfade.txt` und `r2-gesamt.txt` stimmen mit den Diffs überein.
`git diff --check` gegen die Basis blieb ohne Befund. F-10 folgt aus dem Fehlerpfad im Code.
Die folgenden Laufbelege stammen vom Implementer. In der Nachschau liefen keine Tests.

- `r2-green.txt` zeigt die drei neuen Fälle, den Vertragslauf sowie die Versions- und Rollenfälle
  auf JDK 21 und 25 ohne Fehler.
- `r2-mut.patch` und `r2-red.txt` Z. 10–41 und 45–76 zeigen die roten Gegenproben zu den
  Ausnahmeklassen und zur Weitergabe von Orakelbruch und `ContractError`. Der Verlust von `unknown`
  beim Schreiben durch W fällt im Feldfall und in beiden Rollenvarianten vor der Bestätigung auf.
- `r2-full.log` Z. 1, 10, 835, 1032–1033, 1134–1135 und 1194–1196 belegt den Lauf mit `make gates`
  und `make stempel-check` mit Exit 0. Die 637 Vertragsfälle und fünf Integrationseinheiten bestehen.
  Matrix und Prozessnachweis melden keine Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/testing/blf-testing/src/main` | geprüft, abgesehen von F-10 ohne Befund |
| `blf/testing/blf-testing/src/test` | geprüft, abgesehen von den Ausfallarten aus F-10 ohne Befund |
| `referenzanwendung/src/test` | geprüft, ohne Befund |
| `docs/plan/planning`, `docs/developer` | geprüft, ohne Befund an Nachtrag und Matrix |
| `harness`, `harness/sensors` | geprüft, ohne Befund an den geänderten Sensorangaben |
| `stempel` | geprüft, ohne Befund am Umfang der Übernahme |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ausfall der Transaktion gilt als Vertragsbruch

## Verdikt

**Merge-blockierend:** ja. F-8 und F-9 sind behoben. F-10 meldet einen Ausfall der Datenhaltung als
Fehler eines möglicherweise vertragskonformen Adapters.

**Übergabe:** F-10 geht an den Implementer und anschließend in die unabhängige Nachschau.
Die Klasse geht in die Closure. Die Verifikation bleibt der nächsten Rolle vorbehalten.
