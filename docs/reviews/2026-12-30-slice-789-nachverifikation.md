# Review-Report: slice-789, Nachverifikation V-1 — 2026-12-30

**Review-Art:** Gezielte Nachverifikation der Lieferpunkte Prüfung und Ereignis für V3.

**Gegenstand:** Die Änderung an Vorschau, Wächter, `PendingValueRightsTest` und beiden Sensorbeschreibungen
auf dem zusammengeführten Stand von slice-789. Der Prüfwert des isolierten Korrekturdiffs aus
`git diff --binary` und `git hash-object --stdin` lautet `9406d6d1cf0bebfa9400781b1829f33a87591b25`.
Für den gesamten Diff gegen `f0f58b843` lautet er `351197af8fa7308137742b6882d06915634fd968`.

**Skill:** `.claude/agents/verifier.md`, Berichtsform nach `.harness/skills/reviewer.md` Version 18 ·
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Erstverifikation von slice-789, V-1, Lieferpunkte und Matrix V3, Korrekturbericht des Implementers,
  separate Archivkopie des korrigierten Stands, Mutationsdiffs und XML-Ergebnisse.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  ARC-056 und ARC-085, SPEC-123 „Ausgewertete Regeln“ a) bis c),
  SPEC-382 Nr. 1 b), SPEC-388 Nr. 1 a) und d), [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md`, `.claude/commands/implement-slice.md` Schritte 18 bis 22,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

---

## Findings

**V-1 ist geschlossen.** Der Wächter weist eine `IOException` während der Prüfung mit
`POLICY_UNAVAILABLE` ab. Vor dem Anwenden des Modells ist die Sammlung leer. Vor der ersten Rechnung
nach Anwendung des Modells enthält sie das Modell. Ab Regelbeginn liefert die Vorschau über
`PreviewUnavailable` die bisher ausgewerteten Stände mit. Der Wächter übernimmt diese vor der
Abweisung. Damit stehen sie dem Objektbefehl auf dem bereits geprüften Ereignisweg zur Verfügung.

### Gegenproben und Kontrolllauf

Ich habe die Eingriffe aus der Wegwerfkopie des Implementers mit den XML-Berichten und dem Code
der Archivkopie abgeglichen. Der ursprüngliche Testfall hieß in der Negativprobe anders.
Seine drei Prüfungen entsprechen denen des ausgelieferten Falls. Im Vorzustand entwich dreimal
eine `IOException`. Die drei betroffenen Quelldateien waren dort und im direkten Vorgänger der
Korrektur identisch.

| Eingriff | Beobachtete Folge in `PendingValueRightsTest` |
|---|---|
| 8. Nur `outcome` wieder auf `RuntimeException` begrenzt | Beim Lesen vor der ersten Rechnung entweicht eine `IOException`. |
| 9. Nur die Vorschau wieder auf `RuntimeException` begrenzt | Zweimal steht allein das Modell in der Abweisung. Beim ersten Regelaufruf fehlt der Stand mit leerer Trefferliste und nach erfolgreichem Vorherbild der Stand mit der Regel `stufe`. |
| 10. Die Vorschau kapselt `TransactionFailed` | Die erwartete Ausnahme der Transaktion erreicht den Aufrufer nicht. |
| 11. Die Vorschau kapselt `ScopeViolation` | Die Prüfung auf dieselbe Instanz von `ScopeViolation` scheitert. |
| 12. Die Vorschau fängt `Throwable` | Der erwartete `AssertionError` fehlt. |

Im unveränderten Kontrolllauf von `make test` mit Auswahl dieser Klasse und
`RecalculationBlockJobsTest` bestanden alle 26 Fälle ohne Auslassungen, Exit 0.
Die erste Klasse prüft das Ergebnis von `check`. Die Übernahme in die Audit-Ereignisse
ist durch die Befehlsfälle der Erstverifikation belegt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `RuleGraphCalculationPreview` und `PreviewRun` | Der Stand entsteht weiterhin vor der Rechnung. Erfolg ergänzt die Regelkennung. Zeitablauf, fehlende Referenz und Aufwandsgrenze behalten ihre Ausgänge. |
| `ModelRightsChangeGuard` | Die Prüfung der Vorbedingungen bleibt vor `outcome`. Vorteil und eigene Grenze behalten ihre Codes. `TransactionFailed` und `ScopeViolation` gehen unverändert weiter. `Error` fällt außerhalb der Fangstellen. |
| Test und Sensoren | Der Tag zu SPEC-388 Nr. 1 a) und d) passt zu den drei Zeitpunkten. Beide Sensorbeschreibungen nennen die neue Prüfung. `git diff --check` blieb ohne Befund. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** Aus V-1 bleibt kein Hindernis. Die beiden fachlichen Lieferpunkte sind
zusammen mit den übrigen Belegen der Erstverifikation bestätigt.

**Übergabe:** Zur Koordination. Repo-weite Gates, aktualisierte Matrix, Integrations- und Generatorstempel
am korrigierten Stand sowie die vollständigen E2E-Läufe der Closure sind separat nachzuweisen.
Die Nachverifikation bestätigt ausschließlich die fachliche Korrektur.
