# Review-Report: slice-777, Nachschau — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-777 (gestörten Mandanten in den übrigen Läufen überspringen), Commit `e163a0c1a`; Code auf
den Zweigen slice-434 (`f0326f939`), slice-280 (`2607c6921`) und slice-775 (`de35dbae9`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Planreview zu slice-775 vom selben Tag, Abschnitt „Folge-Slice“; Plan zu slice-775 mit `TenantRun`
- SPEC-486 Nr. 1 bis 5, SPEC-531, SPEC-1011, SPEC-1012
- Code: `RecalculationCatchup.kt`, `RecalculationRunner.kt`, `RuleActivationWork.kt`, `EventProcessing.kt`,
  `RecalculationWorker.kt`, `OrderProcessor.kt`, `ProvisioningWorker.kt`, `PseudonymKeyWork.kt`,
  `PseudonymizationRunWorker.kt`, `BackgroundWorkScenarios.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Bei `RULE_ACTIVATION` nennt die Meldung den falschen Code. `runTenant` macht aus einem nicht ladbaren Stand selbst `PERSISTENCE_UNAVAILABLE`. `TenantRun` sieht nur diesen Code; der Betreiber sucht dann einen Ausfall der Datenbank statt eines defekten Regelpakets. Verlangt ist der Fehlercode des Mandanten, nicht der des Aufrufs. | SPEC-486 Nr. 1 c) | Plan §1, „an `RULE_ACTIVATION` … ändert sich allein der Lauf“; `RuleActivationWork.kt` · `runTenant`, `verifiedStand` | ja — Fall unten | Code des Aufrufs statt des Mandanten |
| N-2 | LOW | `RecalculationWorker` kann mehrere Fäden führen. Führt jeder sein eigenes Backoff, ruft ein zweiter die gescheiterte Arbeit währenddessen erneut auf. M15 kommt aus dem `ProcessWorker` mit einem Faden und prüft das nicht. | SPEC-486 Nr. 1 b) | Plan §3, Zelle M15; `RecalculationWorker.kt` · „threads“ | ja — Fall unten | Zustand ohne Zelle |
| N-3 | LOW | Unter „Berührungen“ fehlt slice-776: Er setzt an den Anfang derselben Operationen `runDue` eine Prüfung. In der Dateitabelle fehlt `EntryViolationTest.kt`, das die eingespielten Verletzungen zu M13 führt. | wave-004-kern §4 | Plan §4 und §3 | ja — Vergleich der Pläne | Berührung nicht genannt |

Die Befunde F-5 bis F-7 aus dem Planreview zu slice-775 sind eingearbeitet. Der Ort der gemeinsamen Klasse
(`TenantRun` in `blf-model`) ist festgelegt und von allen vier Modulen erreichbar.

## Wortlaut

**N-1, §1, dritter Punkt unter „NICHT in diesem Slice“ ersetzen:**

> - An `RULE_ACTIVATION` und `PROVISIONING_ORDER` ändert sich allein der Lauf über alle Mandanten und die Meldung; ihre
>   Buchung je Einheit bleibt. `RuleActivationWork` reicht dafür den Code des nicht ladbaren Stands an `TenantRun` statt
>   ihn selbst in `PERSISTENCE_UNAVAILABLE` umzusetzen; das Ereignis der Abweisung bleibt.

**§3, Matrix, neue Zeile nach M8 (Zusatz):**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M8 (Code) | `RULE_ACTIVATION`: Der Stand eines Aktivierungsauftrags von B lädt nicht, je mit abgewiesenem Inhalt und ohne Stand | Zähler und Logeintrag nennen den Code der Abweisung; der Aufruf endet mit `PERSISTENCE_UNAVAILABLE`; genau ein Ereignis der Abweisung je Durchlauf bei abgewiesenem Inhalt | Unit | Code vor `TenantRun` umgesetzt; Ereignis fehlt |

Fehlt der Stand, ist der Code `RULE_SNAPSHOT_UNAVAILABLE`. In der Satztabelle bei `SPEC-486` Nr. 1 c) diese Zelle
ergänzen.

**N-2, M15, Spalte „Klasse“ ergänzen:**

> dazu `RecalculationWorker` mit zwei Fäden: Zwischen zwei Aufrufen der gescheiterten Arbeit liegt das Backoff, gleich
> welcher Faden sie ruft

Rote Mutation dazu: „jeder Faden führt sein eigenes Backoff“.

**N-3, §4, „Berührungen“ ergänzen:**

> slice-776 prüft am Anfang jeder Operation `runDue` den Kontext einer Activity. Beide laufen nacheinander, gleich in
> welcher Folge; die Prüfung steht vor `TenantRun`.

In der Dateitabelle bei `BackgroundWorkScenarios.kt` und `MemoryBackgroundWork.kt` ergänzen: „`EntryViolationTest.kt`“.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Übrige Läufe | Prüfung von `work` und `scope` und das Lesen der Mandantenliste liegen vor der Schleife; `TenantRun` passt an jeden |
| `PSEUDONYMIZATION_RUN` | wählt auch gesperrte Mandanten; `TenantRun` erhält die Liste vom Aufrufer und schließt das nicht aus |
| Vertragsfall | `BGW-SC-07` besteht; M13 erweitert ihn |
| `ProvisioningWorker` | M17 trifft die Stelle; eine eigene Zeitsteuerung hat er nicht |
| Umzug von `provisioningBackoff` | nötig; genutzt allein in `blf-engine` |
| Start | slice-775, slice-434 und slice-280 sind richtig genannt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Code des Aufrufs statt des Mandanten (1) · Zustand ohne Zelle (1) · Berührung nicht genannt (1)

## Verdikt

**Baubar nach slice-775, slice-434 und slice-280**, sobald N-1 bis N-3 eingearbeitet sind. Eine weitere Nachschau ist
nicht nötig.

**Übergabe:** Der Planner arbeitet den Wortlaut ein.
