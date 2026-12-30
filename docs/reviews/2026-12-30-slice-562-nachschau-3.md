# Review-Report: slice-562 — dritte Nachschau — 2026-12-30

**Review-Art:** Unabhängige Nachschau zum Code-Review gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** slice-562 ab `c329ab5252e225b9e4fe488e1c22a5902869a48a` auf `main`.
Die Nachschau betrifft F-10 und die unmittelbar betroffenen Regeln. Der geprüfte Zweigstand umfasst
„Ausfälle der Transaktion bis zum Vertragsbericht erhalten“ sowie „Nachweis der Transaktionsausfälle
und Laufstempel abgleichen“. Die spätere Übernahme von `main` liegt außerhalb dieses Laufs.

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

- slice-562 §3 B3, B4, B8 und B10, erste Nachschau F-8 und F-9, zweite Nachschau F-10,
  Übergabe `nachschau-562-r3.md` mit Entwurf, [Planreview](2026-12-25-slice-562-plan-review.md)
  und [Parallelstart](2026-12-30-slice-562-plan-review-parallel.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) „eigener Adapter“,
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m),
  [Architektur](../../spec/architecture.md) ARC-034, ARC-072 und ARC-086.
- [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md),
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) zu PERS-CT-29 und
  [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/agents/reviewer.md` und
  `.claude/commands/implement-slice.md` Schritte 18 und 21.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-11 | MEDIUM | Fällt das Öffnen mit einer gewöhnlichen Ausnahme aus, kann PERS-CT-29 ohne Sperrvergleich bestehen. | SPEC-087, SPEC-299 Nr. 2 c), B4 | `StandCauseConfirmationCases.kt` · `expectProgramError("Commit nach abgefangenem Konflikt")` | nein, OPEN prüft nur `TransactionFailed` | Erwartete Ausnahme der falschen Operation zugerechnet |

### Ausgang zu F-10

**F-10 behoben.** `ContractCases.kt` Z. 146–176 reicht über `observedFailure` die beiden Ausfallanzeigen
`UNAVAILABLE` und `OUTCOME_UNKNOWN` vor dem Vergleich mit dem erwarteten Fehler weiter.
`observe` meldet sie als `ERROR`. Die Trennung von `ContractViolation` und `ContractError` bleibt erhalten.
`CONFLICT` muss am abweichenden Vergleich oder bei der gleichzeitigen Anlage eintreten.
Ein `CONFLICT` beim Öffnen ergibt `FAIL`.

`StandCauseConfirmationFixture.kt` Z. 16–24 liest den Ausgang einer früh beendeten Arbeit.
Bei Erfolg vor Ablauf des Beobachtungsfensters meldet der Fall eine verletzte Wartepflicht.
Die zweite Fabrik und das Einspielen des Altbestands laufen über `fixtureCall`.
Die Prüfung der Löschgrenze verlangt weiterhin `IllegalArgumentException`. Die Prüfungen der Urheberangaben
erlauben die eigene Ausnahme des Adapters ohne Fehlercode.

### Reichweite von F-11

Am Punkt `OPEN` aus `StandCauseOutageTest.kt` genügt eine einmalige `IllegalStateException` vor dem Eintritt
in `work`. Der vorige Aufruf ohne Sperre ist bereits abgewiesen. In `StandCauseConfirmationCases.kt` Z. 133–138
umfasst das Orakel für den Abschluss die ganze Transaktion. `expectProgramError` akzeptiert diese Ausnahme.
Der Vergleich mit veraltetem `expected` und beide Abfragen nach dem Konflikt entfallen. Die Nachprüfung sieht
die unveränderte Menge und die leere Liste der Bestätigenden. Ein sonst korrekter Adapter erhält `PASS`.
Nach SPEC-087 Z. 16266–16268 ist die unerwartete Ausnahme des Adapters ein `FAIL`.

Das gilt auch für eine solche Ausnahme beim gültigen `lockForConfirm` vor dem Vergleich.
Die Zuordnung zum falschen Aufruf betrifft in diesem Vertrag außerdem folgende Stellen.

- `StandCauseConfirmationCases.kt` Z. 130–132 umfasst auch das Öffnen vor dem Aufruf ohne Sperre.
- `StandCauseStoreContract.kt` Z. 462–466 umfasst das Öffnen vor dem widersprüchlichen `update`.
- In derselben Datei Z. 545–550 kann eine `ScopeViolation` ohne fremde Kennung vom gültigen `unite` in A
  die fremde Operation ersetzen. Ein Abbruch vor dem Schreiben lässt auch hier den geprüften Bestand unverändert.

Der Befund umfasst die Zuordnung zur erwarteten Operation an allen genannten Stellen. Die Folgeabfragen
in `expectConflict` haben jeweils ein eigenes Orakel. Beim Nebenlauf macht `expectStandWait` den vorzeitigen
Ausgang vor dem Eintritt in den Auftrag sichtbar.

### Prüfweg und Laufbelege

Die Suche in der [Spezifikation](../../spec/specification.md) umfasste `PERS-CT-29`, `PERS-CT-18`,
`StandCauseStore`, `TransactionFailed`, `UNAVAILABLE`, `OUTCOME_UNKNOWN`, „nicht erreichbare Infrastruktur“,
„Mittel des Aufrufers“, „Programmfehler“ und „Ausnahme ohne Fehlercode“. Gelesen wurden SPEC-087,
SPEC-299 Nr. 2 c) bis f), SPEC-441 Nr. 2 a), d), g) und h), Nr. 4 g) und Nr. 9 sowie SPEC-446 Nr. 3 h).

Eigene Archivkopie des Lieferstands. `r3-pfade.txt` und `r3-vor-main.txt` stimmen mit den Diffs überein.
`git diff --check` blieb ohne Befund. F-11 folgt aus dem Kontrollfluss. In der Nachschau liefen keine Tests.
Die folgenden Laufbelege stammen vom Implementer.

- `r3-extra.txt` und `r3-extra-details.txt` zeigen auf JDK 21 und 25 vor der Korrektur an allen dreizehn
  Eingriffen beide Ausfallarten als `FAIL`. Auch beide Fehler des Aufbaus wurden so eingestuft.
- `r3-green.txt` zeigt auf beiden JDKs alle drei Fälle in `StandCauseOutageTest` und die Gegenproben
  zur eigenen Ausnahme, zur Berichterstattung und zum Rollenwechsel ohne Fehler.
- `r3-full.log` Z. 1, 19, 846, 1044, 1145–1146 und 1205–1207 belegt `make gates` und `make stempel-check`
  mit Exit 0. Die 637 Vertragsfälle bestehen. Matrix, Umzugsbilanz und Prozessnachweis melden keine Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/testing/blf-testing/src/main` | geprüft, abgesehen von F-11 ohne Befund |
| `blf/testing/blf-testing/src/test` | geprüft, abgesehen von der Gegenprobe zu F-11 ohne Befund |
| `docs/plan/planning` | geprüft, ohne Befund am Nachtrag |
| `docs/developer` | geprüft, ohne Befund am Umfang der Matrix |
| `harness` | geprüft, ohne Befund an den geänderten Sensorzeilen |
| `harness/sensors` | geprüft, ohne Befund an den Angaben zum Ausfall der Transaktion |
| `stempel` | geprüft, ohne Befund am Umfang der Übernahme |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Erwartete Ausnahme der falschen Operation zugerechnet

## Verdikt

**Merge-blockierend:** ja. F-10 ist behoben. F-11 lässt einen Vertragsfall ohne den geforderten Vergleich bestehen.

**Übergabe:** F-11 geht an den Implementer. Die Klasse geht in die Closure. Die Verifikation bleibt der
nächsten Rolle vorbehalten.
