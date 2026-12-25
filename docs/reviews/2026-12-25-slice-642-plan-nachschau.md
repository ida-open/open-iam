# Review-Report: slice-642, Nachschau — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-642 nach dem Schnitt (Urheber über berechnete Attribute zählen), Commit `9ad47a77f`; Code
am Zweig slice-296, Commit `24e32c67d`, und am Zweig slice-434, Commit `d37527cc3`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Planreview zu slice-642 vom selben Tag; SPEC-401 Nr. 4 a) (1) bis (4), SPEC-004 h), SPEC-1000, SPEC-128
- Plan zu slice-767, nur auf den Anschluss
- Code: `OriginalStateValues.kt`, `ProcessStandwahl.kt`, `ProcessKernel.kt`, `RecalculationRunner.kt`,
  `RecalculationPreparation.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | W8 lässt offen, wo der Leser steht. `ProcessStandwahl.candidate` zählt die Urheber der Einträge an zwei Stellen: am Regelresultat und an den Befehlsfeldern. Wird nur eine erweitert, bleibt W8 grün, und U erhält über einen `BRANCH` weiter eine Rolle. Ebenso fehlt der Weg über einen weiteren Eintrag und der über ein Zwischenattribut an einem anderen Objekt. | SPEC-401 Nr. 4 a) (3) und (4) | Plan §3, Zelle W8; `ProcessStandwahl.kt` · `candidate` | ja — Fälle unten | Zustand ohne Zelle |
| N-2 | LOW | W7 nennt den Durchlauf nicht, der nichts bucht: Geht die Lease verloren oder ruht der Mandant, wird der Auftrag nicht wiederholt und darf nicht zählen. | SPEC-004 h); SPEC-1000 | Plan §3, Zelle W7; `RecalculationRunner.kt` · `fail` | ja — Fall unten | Zustand ohne Zelle |
| N-3 | LOW | `ProcessKernel.kt` fehlt in der Dateitabelle, obwohl dort `StandwahlPorts` steht, über das eine neue Abfrage an die Standwahl kommt. | Maintainability | Plan §3, Dateitabelle | ja — Suche im Quelltext | Umfang fehlt im Plan |

Kein Befund aus dem Planreview ist für diesen Teil offen.

## Wortlaut

**N-1 und N-2, §3, Matrix, Spalte „Klasse“:**

| Zelle | Ersetzen durch | Rote Mutation, ergänzen |
|---|---|---|
| W7 | bisheriger Text, dazu: „; Lease vor der Buchung verloren; Mandant inzwischen gesperrt: beides zählt nicht“ | zählt ohne Buchung |
| W8 | allein O las die Angabe von U; ein daraus berechnetes Attribut liest a) ein Befehlsfeld, b) die Regel eines `BRANCH`, c) ein Feld, dessen Ergebnis als weiterer Eintrag in die Zuweisung eingeht; je ein- und zweistufig, die zweite Stufe auch über ein Attribut eines anderen Objekts; Neuberechnung offen bzw. fertig | allein Befehlsfelder zählen; allein Regeln zählen; Zwischenattribute eines anderen Typs übergangen |

In der Stufe E2E genügt a) zweistufig.

**N-3, §3, erste Zeile der Dateitabelle:** `ProcessKernel.kt` (`StandwahlPorts`) ergänzen.

**Hinweis zum Bau, ohne Planänderung:** `readDependencies` in `RecalculationPreparation.kt` schließt die Abhängigkeiten
schon über alle Stufen. Die neue Abfrage braucht keine zweite Berechnung.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Rückführung „Abhängigkeit über mehrere Stufen nicht ablesbar“ | tritt nicht ein: Der `dependencyGraph` der aktiven Stände reicht |
| W9 | stimmt: Die Einträge zählen allein für O |
| Startbedingung gegen slice-568, slice-569 und slice-762 | durch „ändert den Hauptquelltext von `blf-engine`“ abgedeckt |
| Anschluss von slice-767 | stimmt; W7 dort setzt den Zähler von hier voraus |
| Umbau von slice-434 am Lauf der Aufträge | trifft die Buchung ohne Versuch nicht |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Zustand ohne Zelle (2) · Umfang fehlt im Plan (1)

## Verdikt

**Baubar nach slice-296 und slice-434**, sobald N-1 bis N-3 eingearbeitet sind. Eine weitere Nachschau ist nicht nötig.

**Übergabe:** Der Planner arbeitet den Wortlaut ein.
