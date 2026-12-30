# Review-Report: slice-789, Nachschau — 2026-12-30

**Review-Art:** Code, gezielte Nachschau zu F-1 bis F-3 des ersten Code-Reviews.

**Gegenstand:** slice-789 ab der Basis `9e1945c8b`. Die Nachschau umfasst die Schärfung des Plans, die
neuen Gegenfälle und die Übergabe der Stände bei einem Lesefehler. Der Prüfwert des Diffs ab der Basis vor
dem abschließenden Laufbeleg ist `08d796f4aafdf1f75fe15c9792b478246e7f6f73`
(`git diff --binary`, dann `git hash-object --stdin`).
Einschließlich Matrix und Stempeln ist der Prüfwert `e70416c9e71eb23354ce21a8239ee26f277b9741`.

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

- Erstes Code-Review zu slice-789, Übergabe des Implementers, isolierte Archivkopie des Korrekturstands,
  Plan §2 und §3, V3 und V6, `AGENTS.md` sowie `.claude/commands/implement-slice.md` Schritte 18 bis 22.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik).
  ARC-056 und ARC-085.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Suche in der Spezifikation nach `evaluations`, `PreviewResult`, `RightsCheck`, `POLICY_UNAVAILABLE`,
  `EVALUATION_TIMEOUT`, `ScopeViolation` und `TransactionFailed`. Maßgeblich sind SPEC-123 „Ausgewertete Regeln“,
  SPEC-386 Nr. 4 f) und Nr. 9 a) (3), SPEC-388 Nr. 1 a) und d) sowie SPEC-542 Anm. 10 Nr. 7.

---

## Findings

| ID | Kategorie im ersten Review | Ausgang | Beleg |
|---|---|---|---|
| F-1 | HIGH | geschlossen | `PreviewRun.failed` gibt den bisherigen Stand über `PreviewUnavailable` weiter. `ModelRightsChangeGuard.values` übernimmt ihn vor der Abweisung in `outcome`. |
| F-2 | MEDIUM | geschlossen | `BlockBaselineWorld` und `RecalculationBlockJobsTest` verwenden den Modellstand `modell` und das Paket `vermerk`. In der Eingabe kommt das Modell zuletzt. Das Ereignis muss es zuerst nennen. |
| F-3 | LOW | geschlossen | Der Kopf von slice-789 nennt SPEC-542 Anm. 10 Nr. 7, genau die in §2 zitierte Festlegung. |

### Belege zur Schärfe

`PendingValueRightsTest` bindet die echte Engine und den ausgelieferten Wächter. Für den späten Ausfall
fehlt der Vermerk. Das Vorherbild rechnet selbst. Die steuerbare Uhr markiert den Rechenbeginn.
Erst beim anschließenden Lesen des zweiten Teils liefert die Sicht eine andere Kennung oder wirft eine
Ausnahme. Erwartet ist in beiden Fällen `Reject(POLICY_UNAVAILABLE)` mit Modell und rechnender Regel.
Beim Ausfall bereits im ersten Regelaufruf bleibt der Eintrag des Regelpakets mit leeren `matchedRuleIds`.
Die Probe löst den Fehlercode über die Uhr aus und prüft die Weitergabe im Evaluator. Die drei
Sonderausgänge `TransactionFailed`, `ScopeViolation` und `Error` vergleicht der Test auf Instanzidentität.

`RecalculationBlockJobsTest` prüft die ganze Liste beim Schreiben, bei einem gehaltenen Wert und beim
Teilvermerk mit zwei Prüfungen. Ohne Sortierung greift die Prüfung der Reihenfolge im Ereigniskonstruktor.
Der Auftrag liefert `RETRY` anstelle des erwarteten `COMPLETED`.

Ich habe die Mutationsdiffs und die XML-Berichte der fokussierten Läufe des Implementers abgeglichen.
Die Gegenproben liefen in der separaten Kopie. Die unmutierte Kontrolle 6 bestand alle 25 Fälle der
beiden Testklassen. Jede der übrigen Proben endete mit Exit 2.

| Probe | Eingriff und beobachtete Folge |
|---|---|
| 1 | Vor der Produktionskorrektur fehlen der Stand nach dem Vorherbild und der des gescheiterten ersten Aufrufs. Ohne Sortierung scheitert die Neuberechnung. |
| 2 | Das Entfernen der Übernahme im Wächter und der Sortierung am korrigierten Stand trifft dieselben drei Fälle. |
| 3 | Eine leere Liste am Ausnahmeobjekt trifft beide Prüfungen der Stände. Das Verschlucken von `TransactionFailed` trifft dessen Identitätsprüfung. |
| 4 | Das Durchreichen einer gewöhnlichen `IllegalStateException` verliert die Regel im späten Lesefehler. Die zusätzliche Änderung der Behandlung von `ScopeViolation` bleibt durch das Durchreichen verdeckt und zählt hier nicht als Beleg. |
| 5 | Beim Fangen von `Throwable` bleibt der erwartete `AssertionError` aus. |
| 7 | Wird allein die Sonderbehandlung von `ScopeViolation` entfernt, fehlt die erwartete Ausnahme. |

Das Laufprotokoll des Implementers zum unveränderten Korrekturstand endet um 09:42:57 Uhr mit Exit 0.
Der Lauf umfasste `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung`,
`make stempel-check` und `make gates`. Die Vertragsprüfung meldet 626 bestandene Fälle. Zwei
Generatorstempel wurden übernommen, die beiden PostgreSQL-Prüfungen und die Keycloak-Prüfung liefen.
`make spec-abdeckung` erfasst 4792 Fälle mit Kennung und meldet weiterhin 576 Festlegungen ohne Nachweis.
Die Nachschau hat die Protokolle gelesen und die Archivstände separat verglichen. `git diff --check`
blieb ohne Befund.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api` und `tools/repo/ports` | geprüft, ohne Befund. Der ergänzte Ausnahmetyp trägt den bestehenden Ausfallcode. Alle vier Antwortformen bleiben erhalten. Die Signatur ist im selben Commit nachgezogen. |
| `blf/core/blf-engine` | geprüft, ohne Befund. Die Liste stammt aus demselben Lauf. Die getrennten Abbruchformen für fehlende Referenz, Aufwand und Zeit behalten ihre Bedeutung. |
| `blf/core/blf-policy` | geprüft, ohne Befund. Bei der Ausnahme werden die Einträge einmal übernommen und zusammen mit dem Modell zurückgegeben. |
| `blf/testing/blf-testing` | geprüft, ohne Befund. Fehlende Berechnung vor dem Lesen, begonnene und erfolgreiche Berechnung sind unterscheidbar. Die Reihenfolge für V6 folgt aus den Kennungen. |
| `docs/plan/planning`, `harness` und `harness/sensors` | geprüft, ohne Befund. Der Plan und die Beschreibung von `make test` erfassen die neuen Fälle. |
| `docs/developer` und `stempel` | geprüft, ohne Befund. Die zwei Archive unterscheiden sich allein in der Matrix und den Stempeln. Die drei neuen Tests erhöhen die Zahl der Unit-Fälle für SPEC-388 um drei und für SPEC-123 um einen. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind geschlossen.

**Übergabe:** Zur unabhängigen Verifikation. Die E2E-Nachweise bleiben Aufgabe der Closure.
