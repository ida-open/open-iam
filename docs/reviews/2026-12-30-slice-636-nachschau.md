# Review-Report: slice-636 — Nachschau vom 2026-12-30

**Review-Art:** Gezielte Nachschau zum Code-Review, F-1 bis F-4.

**Gegenstand:** Die fünf Commits von „Plan um Tokenfolge und Signalprüfung am Pufferrand ergänzen“ bis
„Prüfläufe nach der Nacharbeit auf beiden JDKs belegen“ des Zweigs für slice-636. Die Nachschau lief in einer
eigenen Wegwerfkopie des letzten Commits.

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

- Ausgangsbericht zu slice-636 vom 2026-12-30, F-1 bis F-4, Übergabe der Korrekturen und aktualisierter Plan §3.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) und AGENTS.md §3.7.
- Erneut abgeglichen wurden die Stellen zu `Zufallsstrom`, `Payload-Scanner`, `PSEUDO-E2E-024` (d) und (e)
  in SPEC-242, `Fehlt ein Argument` in SPEC-460 Nr. 10 a), die Aufzeichnung am `ObservabilityPort` und die
  Wartezeit nach SPEC-166.

## Findings

| Ausgangsbefund | Ausgang | Nachweis |
|---|---|---|
| F-1 MEDIUM | Behoben | `GestellteSchluessel.tokens` startet je Aufbau mit `Random(242)`. `writePartner` nutzt denselben Provider wie der Schritt. E9 prüft die vier Ziehungen gegen einen unabhängigen Strom mit gleichem Startwert, E10 die erste Form nach der Störung. Ein Wechsel zu `keys.material` beim Partner lässt E9 an dessen gespeicherter Form scheitern. |
| F-2 MEDIUM | Behoben | `ProzessPseudonymDurchstichTest` legt den Partner mit eigenem Y an. Im ersten Durchlauf sind beide Operanden vorhanden und verschieden. Die Gegenprobe, die verschiedene Token bei der Änderung gleichsetzt, scheitert allein in E9 an Partnerversion 1 statt 2. |
| F-3 MEDIUM | Behoben | `PseudonymSignals` hält Eingaben an den Beobachtungsport vor der Pufferung fest, auch Spanbeginn und Ergebnis sowie die abgerufenen Momentwerte. Beide Aufbauten prüfen diese Eingaben und die zugestellten Signale. Nach gezieltem Füllen des Puffers erkannte der Scanner die Form als Spanattribut im Regelaufbau und als Ergebnis im Prozessaufbau. |
| F-4 MEDIUM | Behoben | Das KDoc zu `ProzessPseudonymFixture.deferred` benennt den Prüfzeitpunkt nach dem Durchlauf. Auf `drain()` folgen die Prüfungen von Status, Versuchen, Rückstellungen, Zähler und Fälligkeit. Erst danach setzt `now = next` die Uhr auf den nächsten Termin. |

**Abgleich von E9.** Der alte Wert des Partners und der unveränderte Zielwert belegen die ersten beiden Token.
Der Schritt schlägt das dritte vor. Der konkurrierende Schreiber legt das vierte an. Bei der Wiederholung sind
die beiden verglichenen Formen gleich, die Validierung weist ab. Am Ende prüft der Fall die drei Tresoreinträge
für die historische Partnerfassung, das Ziel und die neue Partnerfassung mit jeweils einem Verweis. Damit bleibt
kein Eintrag des verworfenen Vorschlags. Der Scanner erhält auch den zusätzlichen Klartext der ersten Partnerfassung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/durchstich` | geprüft, ohne Befund. Die gemeinsame Datei `PseudonymSignals.kt` ist inhaltsgleich mit der geprüften Übernahme aus slice-795. |
| `blf/ports` und `blf/testing` als Kontext | geprüft, ohne Befund. Die Aufzeichnung umfasst die Eingaben aller signalgebenden Portmethoden. |
| `docs/plan/planning` | geprüft, ohne Befund. Plan und Gegenproben beschreiben die beiden Schreiber und die Ausgabe bei vollem Puffer. |
| `harness` und `harness/sensors` | geprüft, ohne Befund |
| `stempel` | geprüft, ohne Befund. Die Eingangskennungen beider JDKs stimmen mit den übergebenen Läufen überein. |

**Laufbelege.** `git diff --check` blieb ohne Befund. Der Vergleich der Referenzanwendung mit dem gefilterten
Kontrolllauf war leer. Die vorgelegten Protokolle von `make test`, `make spec-abdeckung` und `make gates`
zeigen Exit 0. Die JUnit-Berichte zu `make e2e-embedded` zeigen im Kontrolllauf 20 bestandene Fälle. Bei der
gemeinsamen Mutation zu F-1 und F-3 meldete E9 den abweichenden Partnerwert, neun Fälle meldeten
„Geschützter Wert in Ausgabe“. Die gesonderte Mutation zu F-2 traf nur E9. Die Nachschau hat die Patches und
Berichte abgeglichen und keinen eigenen Build gestartet.

## Summary

| Kategorie | Neue Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-4 sind behoben.

**Übergabe:** An die unabhängige Verifikation. Die vollständigen E2E-Läufe bleiben Aufgabe der Closure.
