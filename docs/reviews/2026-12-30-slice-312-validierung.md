# Validierung von slice-312 am 30.12.2026

**Review-Art:** Fachliche Validierung der Verwendung eines Regelergebnisses in einem Prozessbefehl.

**Gegenstand:** Hauptzweig ab `cce34c78c` mit der Lieferung von slice-312 einschließlich der Korrektur aus
slice-789 „Korrektur für Lesefehler aus 789 einbinden“ (Git-Baum `1b37ae6e74a274238479bb7756ea7d7884bd0dda`).

**Rolle:** Validator gemäß `.claude/agents/validator.md` und `v7.0.0` · `regelwerk/modul-08-agentenrollen.md`.
**Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-30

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

- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), besonders die Abgrenzung zwischen
  Beseitigung eines Hindernisses und Einfluss auf Inhalt oder Weg einer späteren Wirkung.
- SPEC-402 Nr. 7 e), SPEC-457 Nr. 6 c), SPEC-460 Nr. 10, SPEC-462 Nr. 3 und 4, SEC-53 (n), ARC-004,
  [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md) und
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md).
  Anleitung `docs/user/regelpakete.md` zu Befehlsfeldern, Urhebern und Standwahl.
- Übergaben, Erstbericht, Nachschau und Verifikation von slice-312. Fallliste, PostgreSQL-Ergebnis von
  `ProzessHindernisDurchstichTest` und beide Gegenproben. Gesonderte Validierung von slice-789.
- `AGENTS.md`, `harness/README.md`, `.claude/commands/implement-slice.md` Schritt 23.

---

## Findings

Kein offener Befund zum Nutzerbedarf. Wer ein Regelpaket erstellt, kann den Empfänger einer Rolle
vom Ergebnis eines früheren Regelschritts abhängig machen. Wer den Ablauf prüft, kann am Status und
am Audit erkennen, ob die Zuweisung gelang oder wegen eines eigenen Vorteils unterblieb.

## Negativbefunde

| Entscheidung | Belegtes Ergebnis |
|---|---|
| Welches Ziel bekommt die Rolle (P12)? | V löst den Prozess durch eine Beziehung aus. Setzt X den Teiler auf 1, erhält U die Rolle. Setzt U ihn auf 2, erhält die andere Identität die Rolle. Beide Instanzen enden mit `COMPLETED` und genau einer Zuweisung. Das Audit meldet jeweils `EXECUTED`. Die erste Zuweisung nennt V und X, die zweite auch U. Damit bleibt der Beitrag von U selbst beim negativen Ergebnis erhalten. |
| Darf U die eigene Rolle durch eine Änderung erlangen (R-2)? | Setzt U den Teiler auf 1 und wählt das Feld dadurch U, bleibt die Zuweisung aus. Das Audit nennt `OWN_ADVANTAGE_REJECTED`, die Instanz endet mit `FAILED`. Dieselbe Eingabe von X erlaubt die Rolle für U. Das gilt vor dem ersten Versuch und nach dem ersten Fehlversuch mit Teiler 0. |
| Was gilt bei einer unabhängigen Zuweisung? | Der Vergleichsfall aus slice-644 lässt U den Teiler korrigieren. Ohne Verwendung des Ergebnisses erhält U die Rolle und zählt bei der Zuweisung nicht als Urheber. Nutzt ein Zweig das Ergebnis für den Weg zur Rolle, greift der Ausschluss ebenso wie beim Feld. |
| Was geschieht bei einem übersprungenen Schritt? | Der direkte Zugriff ohne Wert löst `EVALUATION_ERROR` aus. Die Anleitung zeigt, wie ein ausdrückliches `coalesce` den Ersatz festlegt. Die Unit-Fälle unterscheiden das vom negativen Treffer und von einer verlorenen Eingabe beim späteren Lesen. |
| Kann ein späterer Stand die Entscheidung verfälschen? | Die Unit-Fälle belegen unterschiedliche Ergebnisse für Ereignisstand und aktuellen Stand. Jeder Stand verwendet sein eigenes Ergebnis. Ein späterer Entzug folgt der aus den gespeicherten Ergebnissen gebildeten Notiz. |

**Reichweite der Belege.** Der fokussierte PostgreSQL-Lauf vor der Nacharbeit meldet im JUnit-Bericht
acht erfolgreiche Fälle ohne Auslassung. Unter Wegfall der Ergebnisübergabe und separat bei fehlender
Urheberweitergabe scheiterten jeweils genau P12 und R-2 (`312-dbresults.log`, `312-dbcauses.log`).
Die Fallliste des zusammengeführten Zwischenstands weist die Unit-Fälle als bestanden und die beiden
Durchstiche als unbewertet aus. Die Nachschau und die Verifikation bestätigen die Nacharbeit.
Die Prüfung der Modell- und Paketstände im Audit liegt bei slice-789. Die beiden Durchstiche hier
belegen den Ausgang der Rollenänderung und die Urheber an der Zuweisung.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** Aus dieser Validierung ergibt sich kein Hindernis. Die belegten Fälle erfüllen den
Bedarf von Paketverantwortlichen und Betrieb. Grundlage sind Lastenheft, Anleitung und vorhandene Ergebnisse.
Eine Abnahme durch den Auftraggeber oder ein eigener Build fand in diesem Lauf nicht statt.

**Übergabe:** Der Planner hält die vollständigen E2E-Läufe am Lieferstand nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) sowie die
abschließenden Gate-, Matrix- und Stempelnachweise getrennt fest. Die fachliche Validierung entscheidet
nicht über die Closure.
