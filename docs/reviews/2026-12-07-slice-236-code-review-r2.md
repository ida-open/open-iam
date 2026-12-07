# Review-Report: slice-236, Code-Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 bis F-3.

**Gegenstand:** `slice-236`, Stand `8aee13c9cb68687966ce07ab111a84f4fe0f4026`, Basis `ba452238`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-236` §3 und F-1 bis F-3 der Erstprüfung.
- [SPEC-041, SPEC-123, SPEC-352 und SPEC-403](../../spec/specification.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Erledigt. Die gefüllte Bestätigungsgruppe setzt die richtige Aktion und die Mandantenkette voraus. Die Gegenprobe behält Aktion und Nutzlast bei und wechselt allein den Geltungsraum. Dieselbe Konstruktion ohne die Gruppe bleibt für alte Aufrufer verwendbar. |
| F-2 | Erledigt. Eine gefüllte Regelpaketgruppe verlangt bei `REJECTED` den Grund. Der Test ändert bei `RECEIVED` allein das Ergebnis auf `REJECTED`. Bei gültigem `LOADED` entfernt er allein die Fehlerkennung. |
| F-3 | Erledigt. Die neuen mandantenfähigen Felder `evaluations`, `decisionId`, `allowlistChange`, `ruleApproval`, `chainMaintenance` und `confirmation` stehen einzeln in typisierten Entwürfen. Der Test prüft für jeden Entwurf den direkten Hash-Aufruf und die Ablehnung nach einem gültigen ersten Batch-Eintrag, bevor irgendetwas angehängt wird. Die drei installationsgebundenen Feldgruppen liegen außerhalb der vom Bestandsschreiber akzeptierten Kettenform. |

### JVM-Signaturen

Der R2-Diff ändert keine Konstruktorform. Die bisherige Form mit 13 Parametern, die volle 17-Parameter-Form und ihr
synthetischer Konstruktor mit `int` und `DefaultConstructorMarker` bleiben im Slice erhalten. Die generierten
Kopiermethoden ändern sich durch die zusätzlichen Felder des Primärkonstruktors:

| Methode | Bisherige JVM-Parameter | Neue JVM-Parameter | Rückgabe |
|---|---|---|---|
| `copy` | 17 ursprüngliche Typen | 17 ursprüngliche Typen, dann die unten genannten neun Typen | `AuditEventDraft` |
| `copy$default` | `AuditEventDraft`, 17 ursprüngliche Typen, `int`, `Object` | `AuditEventDraft`, 17 ursprüngliche Typen, neun zusätzliche Typen, `int`, `Object` | `AuditEventDraft` |

Die neun zusätzlichen Typen sind in dieser Reihenfolge `java.util.List`, `java.util.UUID`, `AllowlistChange`,
`RuleApprovalChange`, zweimal `AuditDecisionJustification`, `AuditChainMaintenance`, `IssuerRejectionSummary`
und `CalculationConfirmation`. Dies beschreibt die lokalen Signaturen. Ein Vergleich gegen eine publizierte
Version war kein Teil der Nachschau.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind erledigt.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
Das vorgelegte Protokoll des geprüften Stands meldet für SOLID und Dokumentation keine Befunde.
