# Review-Report: slice-783, Nachschau — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-783 (fremde Zeilen in der Neuberechnung verwerfen), Commit `c6d3ce14f`, vor allem die
Liste der Aufrufer; Code am Zweig slice-434, Commit `9a57481d9`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Planreview zu slice-762 vom selben Tag, F-1; SPEC-300 Nr. 5, SPEC-441 Nr. 6 e) und i)
- Code: jede Datei in `blf-engine`, die `RecalculationStore` oder `PortableRecalculationBlocks` nennt;
  `CheckedStores.kt`; `PostgresRecalculationInputs.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Ergebnis zur Liste der Aufrufer

**Vollständig.** Jeder lesende und schreibende Aufruf in `blf-engine` steht darin, die Zahlen je Datei stimmen.
Außerhalb von `blf-engine` liest kein Hauptquelltext den Speicher.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Das Weiterlesen hinter einer fremden Zeile scheitert bei `unattachedCauses`. Der Cursor ist hier kein `UUID`, sondern der ganze Eintrag mit seinem Mandanten. Reicht die Hülle die fremde Zeile weiter, wirft der Adapter `ScopeViolation`, und das Nachholen des Mandanten endet bei jedem Lauf. Reicht sie die letzte eigene weiter, liest sie dieselbe fremde Seite ohne Ende. Dasselbe gilt für `blocks` und `portableBlocks`. | SPEC-441 Nr. 6 e): allein der Schlüssel zählt | Plan §3, Zelle Q3; `PostgresRecalculationInputs.kt` · `unattachedCauses` | ja — Fall unten | Zustand ohne Zelle |
| N-2 | MEDIUM | Q3 erwartet für alle drei Lesungen „Urheber gehen in keinen Auftrag ein“. Bei `openActivations` geht es um einen fremden Aktivierungsauftrag: `RuleActivationWork` nimmt den mit der kleinsten Version und bearbeitete ihn vor jedem eigenen. In der Vorschau hielte er zudem Werte als ausstehend fest. Beides prüft keine Zelle. | SPEC-300 Nr. 5 | Plan §3, Zelle Q3; `RuleActivationWork.kt` · `runTenant`; `RuleGraphCalculationPreview.kt` · `pendingInputs` | ja — Fall unten | Erwartung passt nicht zum Zustand |
| N-3 | LOW | Die Datei, in der die Hülle stehen soll, fehlt in der Dateitabelle. | Maintainability | Plan §3 | ja — Lesen | Umfang fehlt im Plan |

## Wortlaut

**N-1 und N-2, §3, Q3 ersetzen und Q6 ergänzen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Q3 | `openCauses` und `unattachedCauses` liefern fremde offene Urheber; bei `unattachedCauses` zuerst eine volle Seite allein aus fremden, danach ein eigener, und eine volle Seite, deren letzte Zeile fremd ist | ihre Urheber gehen in keinen Auftrag ein; der eigene wird im selben Aufruf nachgeholt, jede Zeile genau einmal gelesen; kein `ScopeViolation` | Unit | fremder Urheber übernommen; Ende nach der Zahl der verbliebenen Zeilen; fremde Zeile unverändert als Cursor |
| Q6 | `openActivations` liefert einen fremden Aktivierungsauftrag, der vor dem eigenen an der Reihe wäre; je in `RULE_ACTIVATION` und in der Vorschau | der fremde bleibt unberührt, der eigene läuft; `more` stimmt; in der Vorschau gilt sein Typ nicht als ausstehend | Unit | fremder ausgeführt; Typ des fremden zählt in der Vorschau |

Das Double prüft den Mandanten des Cursors wie der Adapter. Unter der Matrix:

> Der Cursor für die nächste Lesung trägt den Schlüssel der letzten gelieferten Zeile, auch einer fremden, und den
> eigenen Mandanten. Der Vertrag erlaubt das: Allein der Schlüssel zählt, und die Position braucht keinen Eintrag.

In der Liste der Aufrufer bei `RuleActivationWork.kt` und in der Vorschau `openActivations` auf Q6 stellen; in
Satztabelle, Liefer-Punkt und DoD Q6 ergänzen. In der Rückführung „zu groß“ Q6 bei Q1 lassen.

**N-3, §3, Dateitabelle:** `CheckedStores.kt` ergänzen, mit der Begründung „Hülle um `RecalculationStore` neben denen
aus slice-434“.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| `due` ohne Cursor | Q1 deckt das Erhöhen der Grenze; die schon gesperrten Zeilen liefert dieselbe Transaktion erneut |
| Zugang `PortableRecalculationBlocks` | drei Stellen fragen ihn ab, alle in der Liste; Q5 deckt sie |
| `RecalculationBlockNotes.kt` | schreibt allein über den Zugang und mit `removeBlock`; richtig ausgenommen |
| Schreibende Operationen | tragen den eigenen Mandanten; richtig ausgenommen |
| Start | nach slice-434, nicht neben einem Slice an `blf-engine`; richtig |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Zustand ohne Zelle (1) · Erwartung passt nicht zum Zustand (1) · Umfang fehlt im Plan (1)

## Verdikt

**Baubar nach slice-434**, sobald N-1 bis N-3 eingearbeitet sind. Eine weitere Nachschau ist nicht nötig.

**Übergabe:** Der Planner arbeitet den Wortlaut ein.
