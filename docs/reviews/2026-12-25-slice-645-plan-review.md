# Review-Report: Planreview slice-645 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-645 auf `main` `2e2a37650`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-466 (`REG-E2E-003`, `-004`, `-007`), SPEC-460 Nr. 7 bis 9, SPEC-123 „Ausgewertete Regeln“;
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md); `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** Prüfung, Auswertung, Zyklusprüfung und Sperre der Aktivierung, je mit Unit-Fällen. Im E2E gibt es zu
den drei Szenarien nur Teile: Zyklus im selben Paket und `substring` in `NeuberechnungTest`, dezimale Sammlungen in
`MultiRelationPathDurchstichTest`. Neuer Hauptcode ist nicht nötig, außer zu F-2.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | A3 erwartet `EVALUATION_ERROR`. Die Neuberechnung gibt den Code nirgends aus: Der Auftrag geht mit einem Versuch nach `PENDING`. Der Fall sähe jeden anderen Fehler ebenso, auch einen des Aufbaus. | SPEC-466, `REG-E2E-004` | Plan §3 · A3; `RecalculationRunner.kt` · „recordFailure“ | ja — A3 | Erwartung nicht beobachtbar |
| F-2 | MEDIUM | A9 wird am heutigen Code rot. `evaluations` der Änderung nennt allein Validierungen und das Berechtigungsmodell. Berechnet das Framework die Attribute erst danach, wertet die Änderung selbst keine Regel aus. | SPEC-123 „Ausgewertete Regeln“ a) | Plan §3 · A9; `EvaluatedStands.kt` · „je Auswertung einer Validierung ein Eintrag“ | ja — A9 | Aufbau trifft den Satz nicht |
| F-3 | LOW | Das genannte Vorbild trägt A2 bis A5 nicht: Der Typ `identity` der Referenz hat weder ein berechnetes `DECIMAL` noch ein berechnetes `DATE`. Nötig ist ein eigenes Typverzeichnis wie in `MultiRelationPathDurchstichTest`. | — | Plan §3, Dateitabelle | nein — Review | Vorbild ungeeignet |
| F-4 | LOW | Die Startbedingung zu `NeuberechnungTest.kt` hält den Slice grundlos auf: Er legt neue Klassen an und ändert die Datei nicht. slice-742 ändert sie gerade. | Plan §3 | Plan §4 | ja — `git diff main...slice-742` | Unnötige Bedingung |
| F-5 | LOW | A8 sagt nicht, wie die Gleichzeitigkeit entsteht. Ohne Haltepunkt laufen beide Aktivierungen meist nacheinander, und der Fall gleicht A7. | SPEC-087 | Plan §3 · A8 | ja — A8 | Gleichzeitigkeit nicht gestellt |

## Wortlaute

**§3, Matrix:** A3, A8 und A9 ersetzen

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A3 | 004: `add` an der 64-Bit-Grenze; `DECIMAL` mit mehr als 38 Stellen; Wert über `scale`; je als berechnetes Attribut. Die ersten beiden dazu im `when` einer Validierung. Gegenprobe im selben Aufbau: Werte genau an der Grenze | Auftrag `PENDING`, `attempts` 1, Objekt, Version und Outbox unverändert, auch kein anderes Attribut des Pakets; an der Validierung `EVALUATION_ERROR` am Objektbefehl; Gegenprobe `COMPLETED`, Wert geschrieben | E2E; Code zu `scale`: Unit | Überlauf läuft um; Wert wird gekürzt; ein Attribut des Pakets bleibt geschrieben |
| A8 | A7 gleichzeitig: Eine Verbindung hält den Rechtezähler, bis beide Aktivierungen in der Datenbank darauf warten, und gibt ihn dann frei; aus zwei Kompositionen | genau eine aktiv, die andere `RULE_CYCLE_DETECTED`; kein Deadlock | E2E | Zyklus vor der Sperre geprüft |
| A9 | 007: zwei Pakete mit je einem berechneten Attribut desselben Typs und je einer erfüllten Validierung, die dessen Eingabe liest; eine Änderung beider Eingaben | je Paket ein Auftrag und ein Auditereignis mit seiner `rulePackageId`; das der Änderung ohne `rulePackageId`, mit beiden Paketen in `evaluations`, aufsteigend | E2E | ein gemeinsames Ereignis; `evaluations` nennt eines; `rulePackageId` an der Änderung |

**§3, unter der Matrix:**

> A9 trägt je Paket eine Validierung: Die Änderung selbst wertet allein Validierungen und das Berechtigungsmodell aus;
> die berechneten Attribute folgen im Auftrag. Bestimmt das Framework sie schon vor dem Schreiben
> (`SPEC-123`, „Ausgewertete Regeln“ a)), nennt `evaluations` ihre Stände heute nicht; das trägt slice-303.

**§3, Dateitabelle:** „Pakete in `NeuberechnungTest.kt` als Vorbild“ ersetzen durch „eigener Typ mit berechneten
Attributen `DECIMAL`, `INTEGER`, `TEXT` und `DATE`; Aufbau wie `MultiRelationPathDurchstichTest.kt`“.

**§1, dritter Ausschluss:** „weil `REJECT` und `DECIDE` noch nicht angebunden sind“ ersetzen durch „der auf slice-303
wartet“.

**§4, Start:**

> Keine offene Bedingung; slice-614 liegt in `done/`. Der Nutzer gibt den Bau frei. Der Slice legt neue Testklassen an
> und läuft neben jedem anderen; wer später auf `main` geht, erzeugt die Matrix neu.

## Offener Punkt für den Planner

`evaluations` der Änderung nennt die Stände nicht, die die Vorschau vor dem Schreiben rechnet (SPEC-123 „Ausgewertete
Regeln“ a), SPEC-386 Nr. 4 f)). slice-303
verlangt in §2 „alle für die Änderung ausgewerteten Stände“, nennt die Vorschau aber nicht. Vorschlag: slice-303 führt
dafür eine eigene Zelle: „Änderung einer Eingabe eines berechneten Attributs bei aktivem Berechtigungsmodell, das es
liest; `evaluations` nennt Stand und Regel“. Das hält slice-645 nicht auf.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| A1, A2, A4 bis A7 | geprüft gegen SPEC-460 Nr. 7 bis 9 und SPEC-466, ohne Befund |
| Abgrenzung zu slice-512, slice-646, slice-706 | stimmt |
| Laufende Zweige | keine gemeinsame Datei |
| Größe | 3 bis 4 Testklassen, ein Lauf |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen:** Erwartung nicht beobachtbar · Aufbau trifft den Satz nicht · Vorbild ungeeignet · Unnötige
Bedingung · Gleichzeitigkeit nicht gestellt

## Verdikt

**Baubar:** ja, sofort, sobald F-1 und F-2 eingearbeitet sind und der Nutzer den Bau freigibt. Eine Nachschau ist nicht
nötig, wenn die Wortlaute unverändert übernommen werden.
