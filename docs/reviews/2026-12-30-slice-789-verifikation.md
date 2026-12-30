# Review-Report: slice-789, Verifikation — 2026-12-30

**Review-Art:** Verifikation der Lieferpunkte und der Entscheidungen, Plan gegen Code.

**Gegenstand:** slice-789 in einer eigenen Archivkopie. Der Diff gegen `9e1945c8b` umfasst 134 Dateien.
Sein Prüfwert aus `git diff --binary` und `git hash-object --stdin` ist
`e70416c9e71eb23354ce21a8239ee26f277b9741`. Die Nachschau nennt denselben Stand.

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

- slice-789 §§1 bis 6, Übergabe und Ergänzung des Implementers, Code-Review und Nachschau,
  `AGENTS.md`, `harness/README.md`, `.claude/commands/implement-slice.md` Schritte 18 bis 22,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik).
  ARC-056, ARC-076 und ARC-085.
  SPEC-123 „Ausgewertete Regeln“, SPEC-304 Nr. 1, SPEC-309 Nr. 3 h), SPEC-382 Nr. 1 b),
  SPEC-386 Nr. 4 f), Nr. 5 und Nr. 9 a), SPEC-388 Nr. 1 a) und d), SPEC-404 Nr. 7,
  SPEC-542 Anm. 10 Nr. 6 und 7.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
  Die Abgrenzung umfasst slice-303, slice-304, slice-354, slice-391, slice-434, slice-509, slice-523 und slice-530.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Wirft die Lesesicht nach dem Vorherbild eine `java.io.IOException`, verlässt sie Vorschau und Wächter ohne `Reject(POLICY_UNAVAILABLE)` und ohne die ausgewerteten Stände. Vor der ersten Rechnung entkommt sie dem Wächter ebenfalls. | SPEC-388 Nr. 1 a) und d), SPEC-382 Nr. 1 b), V3 | `RuleGraphCalculationPreview.kt` · `catch (failure: RuntimeException)`, `ModelRightsChangeGuard.kt` · `outcome` · `catch (_: RuntimeException)` | ja, mit zusätzlichem Fall in `make test` | Ausgewertete Stände gehen beim Abbruch verloren |

### Reichweite von V-1

Der Befund ergibt sich aus dem Kontrollfluss. In `PendingValueRightsTest` führt
`afterCalculation { throw java.io.IOException() }` den Lesezugriff auf den zweiten Teil nach der
ersten Rechnung aus. Kotlin erlaubt das im überschriebenen `PolicyReadView.find`. Die Ausnahme ist
weder eine `BlfException` noch eine `RuntimeException`. Sie erreicht damit weder `PreviewRun.failed`
noch den Zweig für `POLICY_UNAVAILABLE` in `outcome`. Der reguläre Rückweg im Objektbefehl
über `decision.evaluations` entfällt. Der bestehende Fall verwendet `error("Lesefehler")`, also
`IllegalStateException`. Die Verifikation hat die Archivkopie nur gelesen und den zusätzlichen
Fall nicht ausgeführt.

Der Plan von slice-391 nennt für diesen Weg `RuntimeException`. Die geltende Spezifikation und das KDoc
von `RightsChangeGuard.check` nennen eine Ausnahme beim Lesen. Explizit ausgenommen sind
`TransactionFailed`, `ScopeViolation` und `java.lang.Error`. Eine Einschränkung auf
`RuntimeException` steht dort auch für die gebundene Lesesicht nicht. Zur Bestätigung von V3 fehlen
die Fälle vor und nach Regelbeginn mit einer Ausnahme außerhalb dieser Klasse. Vor dem Modell gilt
die leere Liste, nach seiner Anwendung allein das Modell und nach dem erfolgreichen Vorherbild
zusätzlich die Regel. Die Rücknahme jeder betroffenen Fangstelle muss ihren Fall rot machen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan und Abgrenzungen | Beide Lieferpunkte betreffen ausschließlich die Herkunft im Audit. Die Grenzen der Vorarbeiten zu Regelschritten und Leseantworten bleiben erhalten. V4 bleibt bei slice-523, Funktionstrennung bei slice-509. `ASSIGN_ROLE` vergleicht Personen. Der Plankopf nennt den Auslöser der E2E-Läufe. |
| Ports und Aufteilung | Vier Formen der Vorschau und beide Antworten des Wächters tragen Pflichtlisten. Der Ausnahmetyp übergibt die bisherigen Einträge. Engine und Policy bleiben getrennt. Der Signaturstand enthält die Änderungen. |
| V1 und V2 | `ObjectMutationRightsOrderTest` und `ProcessValidationTest` prüfen die zusammengeführte Folge. In `RuleGraphCalculationPreviewTest` bleiben zwei gleiche leere Einträge getrennt. Die erfolgreiche Teilrechnung, fehlender Wert, Zwischenwert und die Auswahl ohne Rechnung sind unterscheidbar. |
| V3 im geprüften Bereich | Die drei Antworten für Aufwand, fehlende Referenz und Zeit führen die bisherigen Stände. `PendingValueRightsTest` prüft die fehlerhafte Kennung, `IllegalStateException`, Ausfall im ersten Aufruf und die Identität aller drei durchgereichten Fehler. V-1 bleibt offen. |
| V5 | `AssignmentGateTest` prüft die Einträge des Prozesskontexts mit dem Modell bei Ausführung und Abweisung, die leere Wächterantwort sowie die Zuweisung. `RightsChangeGuardTest` trennt die Anwendung des Modells von seiner Verfügbarkeit. |
| V6 | `RecalculationBlockJobsTest` fordert das Modell vor dem Paket auch bei abgewiesenen und teilweise gehaltenen Werten. Mehrere Prüfungen zählen es einmal. `RecalculationRunnerClaimTest` verlangt am unveränderten Vermerk allein die Regeln. Ein fremder Code führt zum Abbruch und erneuten Versuch. |
| V7 | Vertragsfälle prüfen Vorschau und Modellstand getrennt von der Entscheidung. Der eigene Wächter darf die Liste leer lassen. Ein fremder Stand verletzt den Vertrag. Die bekannte Abweichung in RCG-CT-01 (f) trägt slice-530, RCG-CT-02 trägt slice-354. |
| Anleitung und Sensoren | Die Benutzertexte beschreiben Abbruch und bisherige Stände. Die Sensoren und Testkit-Fälle sind mitgezogen. Die Reichweite des Textes zum Abbruch hängt an V-1. |

### Belege

Die sechs Reihen der Eingriffe vor dem Review zeigen unter anderem rote Fälle für das Zusammenlegen
gleicher Einträge, das Zählen je Rechnung, die bloße Auswahl, das Auslassen eines Zwischenwerts,
die fehlende Übernahme bei Abweisung, das doppelte Modell und die Weitergabe eines fremden Codes.
Das Weglassen der Regeln am unveränderten Vermerk blieb zunächst grün. Erst der Folgeauftrag in
`RecalculationRunnerClaimTest` traf den Fehler in den Reihen 5 und 6.

Die Diffs und XML-Berichte nach dem Review belegen das fehlende Paket beim Ausfall sowie
`RETRY` anstelle von `COMPLETED` ohne Sortierung. Die Proben 3, 5 und 7 treffen jeweils die fehlende
Weitergabe von `TransactionFailed`, `AssertionError` und `ScopeViolation`. Probe 4 trifft den Verlust
der Regel bei `IllegalStateException`. Kontrolle 6 besteht alle 25 Fälle der zwei Klassen.

Die Verifikation hat die Laufprotokolle gelesen und die Stempel mit den protokollierten Eingängen
verglichen. Der letzte Commit enthält ausschließlich Stempel und Matrix. Der Lauf von `make test`,
`make contract-test`, `make integration-test`, `make spec-abdeckung`, `make stempel-check` und
`make gates` endete um 09:42:57 Uhr mit Exit 0. Die Vertragsprüfung meldet 626 PASS und 0 FAIL.
Alle drei Integrationsstempel und beide übernommenen Generatorstempel stimmen mit den Hashes des
Laufs überein. `make stempel-check` nennt keine fehlende oder ungültige Einheit. Die Matrix meldet
4792 Fälle mit Kennung, 576 Festlegungen ohne Nachweis und 0 Befunde. Portprüfung und
`make solid-check` waren grün. `git diff --check` blieb ohne Befund.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ausgewertete Stände gehen beim Abbruch verloren.

## Verdikt

**Merge-blockierend:** ja. Lieferpunkt Prüfung bleibt für V3 offen. Die Übernahme vorhandener
Antworten im Ereignis ist bestätigt. Bei V-1 fehlt bereits die Antwort.

**Übergabe:** Zurück an den Implementer für V-1 und danach zur Nachverifikation.
Die gemeinsame Integration mit `main` und die vollständigen E2E-Läufe sind separat ausstehend.
Die neue Probe in `ValidierungDurchstichTest` prüft drei betroffene Objekte, eine ruhende Beziehung
und beide Befehlswege. Die Closure trägt den Lauf auf dem Stand für `main` gemäß
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
Offen bleiben außerdem die Ablage der Berichte, der Ausgang des Größenrisikos, der Lerneintrag,
das Register und die spätere Prüfung der Paarungen an der Wellen-Closure.
