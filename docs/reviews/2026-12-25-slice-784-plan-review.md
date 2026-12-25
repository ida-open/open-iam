# Review-Report: slice-784 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-784 (Fäden, Abschalten und Mandantensperre im Prozess-Worker), Commit `c6d3ce14f`; Code am
Zweig slice-775, Commit `de35dbae9`, samt dessen noch nicht committetem Arbeitsstand.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-301 Nr. 1 f), SPEC-428 Nr. 2 und Nr. 7, SPEC-434, SPEC-454 Nr. 3 c) und Nr. 7, SPEC-486 Nr. 1 b), SPEC-1010
- [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md); zweites Planreview zu slice-297
- Pläne zu slice-297 (W5), slice-522, slice-775
- Code: `ProcessWorker.kt`, `WorkRounds.kt`, `ProcessClaimPlanner.kt`, `ProcessClaimBooking.kt`,
  `ProcessTransitions.kt`, `ProcessKernel.kt`, `Basiskomposition.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | F4 prüft nicht, was nach der Frist geschieht. Der Faden läuft weiter, und kehrt der Schritt später zurück, schreibt er noch fest. Verlangt ist, dass nach der Frist nichts mehr bestätigt wird. Der `ProcessKernel` kennt das Abschalten nicht; er prüft auch `NOT_INITIALIZED` nicht, anders als die übrigen Umsetzungen des Ports. slice-297 (W5) setzt diesen Bau hier voraus. | SPEC-428 Nr. 2 und Nr. 7 | Plan §3, Zelle F4; `ProcessKernel.kt` · `runDue`, `step` | ja — Fall unten | Erwartung unvollständig |
| F-2 | MEDIUM | `ProcessKernel.kt` fehlt in der Dateitabelle und in der Startbedingung. Die Übernahme braucht `locks` des Mandanten; der Kern liest den Satz und reicht davon nur weiter, ob er aktiv ist. Beide Wege, `claimDue` und `advance`, ändern sich. Auch `WorkRounds.kt` fehlt: Dort steht seit slice-775 der Takt, den die Fäden teilen sollen. | wave-004-kern §4 | Plan §3 und §4; `ProcessKernel.kt` · `active`, `claimPlan` | ja — Suche im Quelltext | Umfang fehlt im Plan |
| F-3 | LOW | Der Worker kann keine offenen Schritte zählen. Er ruft allein `runDue` und sieht nicht, wie viele Instanzen ein Aufruf hält. | SPEC-428 Nr. 7 | Plan §1, „nennt die Zahl der offenen Schritte“ | ja — Lesen | Angabe nicht verfügbar |

## Wortlaut

**F-1, §3, F4 ersetzen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| F4 | Abschalten mit Frist, während ein Schritt angehalten ist, dahinter eine weitere fällige Instanz; er kehrt nach der Frist zurück; Gegenlauf: Er endet vorher; ein wartender Faden ohne Arbeit | endet mit der Frist und nennt einen laufenden Aufruf; der späte Schritt schreibt nichts fest, seine Lease läuft ab; keine neue Übernahme nach Beginn des Abschaltens; der angehaltene Faden wird nicht unterbrochen; im Gegenlauf wirkt der Schritt; ohne Arbeit endet es sofort | Unit | Warten ohne Grenze; später Schritt schreibt fest; Unterbrechung des Fadens; Übernahme während des Abschaltens |
| F5 | `runDue` und `advance` vor dem Bereitsein und nach dem Abschalten | `NOT_INITIALIZED`, keine Übernahme | Unit | Prüfung fehlt an einer der beiden |

Unter der Matrix:

> Der `ProcessKernel` erhält den Zustand wie `RecalculationCatchup` und `EventProcessing` als Abfrage von der
> Komposition. Er prüft ihn zuerst in `runDue` und `advance` und noch einmal in jeder Transaktion eines Schritts vor dem
> Festschreiben. Bis zur Frist dürfen übernommene Schritte festschreiben; eine neue Übernahme beginnt schon vorher nicht
> mehr.

In der Satztabelle `SPEC-428` Nr. 2 mit F5 ergänzen, im Liefer-Punkt „Fäden“ F5.

**F-2, §3, Dateitabelle:**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessKernel.kt`, `ProcessClaimBooking.kt` | update | `locks` des Mandanten an die Planung der Übernahme, in `claimDue` und `advance`; Zustand der Komposition |
| `WorkRounds.kt` | update | Takt und Backoff für alle Fäden gemeinsam; `PROCESS_STEP` läuft in mehreren Fäden zugleich, `PROCESS_CLEANUP` in einem |

§4, Start: `ProcessKernel.kt` in die Liste der Dateien aufnehmen. „Berührungen“ ergänzen:

> - slice-642, slice-648, slice-652, slice-653, slice-699, slice-736 und slice-767 ändern `ProcessKernel.kt`; sie laufen
>   nicht neben diesem Slice.

**F-3, §1, zweiter Punkt unter „NICHT in diesem Slice“:** „nennt die Zahl der offenen Schritte“ ersetzen durch „nennt
die Zahl der noch laufenden Aufrufe“.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| F2 gegen den Code | tragfähig: Übernahme gleich `leaseUntil` abzüglich der Frist des Schritts; alle Werte stehen an Instanz, Definition und Mandantensatz |
| Nicht ladbare Instanz aus slice-775 | behält Lease und Versuche; die Sperre zählt danach richtig |
| F1 gegen den Lauf je Mandant | trägt: Der zweite Faden übergeht die laufende Lease von A und erreicht B |
| Gemeinsamer Zustand im Kern | Audit je Schritt und Ladeabweisungen hängen am Faden, `TenantRun` ist für mehrere Fäden gebaut |
| Mit Prozess-Adapter | ein Faden bleibt richtig |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Erwartung unvollständig (1) · Umfang fehlt im Plan (1) · Angabe nicht verfügbar (1)

## Verdikt

**Baubar nach slice-775**, sobald F-1 bis F-3 eingearbeitet sind. Eine Nachschau ist nicht nötig, wenn der Wortlaut
unverändert übernommen wird.

**Übergabe:** Der Planner arbeitet den Wortlaut ein.
