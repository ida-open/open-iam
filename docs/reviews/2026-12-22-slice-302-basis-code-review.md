# Review-Report: slice-302 — 2026-12-22

**Review-Art:** Code, disjunkter Bauabschnitt. Plan und Konventionen.

**Gegenstand:** `12cb70fb5..13d39d47d` (fester Commit im Zweig slice-302).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- slice-302 §1, §2 und §3, Runtime-Umplanung R2 mit freigegebenen Schreibübergaben, Basis `12cb70fb5`.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
- SPEC-043, SPEC-123 „Ausgewertete Regeln“, SPEC-238 Nr. 1, SPEC-253 Nr. 10 d) und Nr. 12 d), SPEC-340 Nr. 3 d),
  SPEC-460 Nr. 3 bis 5 und Nr. 10, SPEC-461 Nr. 1 bis 3 und Nr. 6.
- Architektur-Sicht und bestehender konstruktiver Nachweis aus slice-308 (Erhalt der tatsächlichen Reader- und
  Typbezüge); der Architect-Abgleich zur REJECT-Fehlwertabweisung; AGENTS.md §§3 und 6, Harness-Konventionen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die neue interne Auswertung verspricht, dem Abnehmer auch bis zu einem Fehler ausgewertete Stände zu übergeben. Mit der vorgesehenen Standardbelegung des Beobachters gehen diese bei einem abgebrochenen Aufruf verloren, da die Ergebnisliste nur bei normaler Rückkehr ausgegeben wird. | AGENTS.md §3.7, SPEC-123 „Ausgewertete Regeln“ c) | `ValidationRules.kt`: `onEvaluation: (AuditEvaluation) -> Unit = {}`; KDoc „Der Abnehmer von [evaluate] erhält auch die bis zum Fehler ausgewerteten Stände“ | nein, Quellprüfung; bestehende reguläre Fachfälle halten den expliziten Beobachtungsvertrag | Kommentar sagt mehr als der Code |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-model`, Reader-Fälle | geprüft, ohne Befund. REJECT trägt eine geprüfte Konstante, das optionale `when` nutzt den bestehenden Ausdrucksreader mit der geschuldeten Pfadform. DECIDE und SET_CALCULATED behalten ihre bisherige Reader- und Bedingungsform; bestehende Namensprüfung bleibt wirksam. |
| `blf-rules`, Checker-Fälle | geprüft, ohne Befund. Typprüfung eines REJECT-Bedingungsbaums sammelt Endtyp, Attribut und Relationsweg gesondert vom bisherigen Berechnungsgraphen; die geschlossene Menge verwalteter Typen stimmt mit SPEC-253 überein. Geschützte Werte sind statisch an die zulässigen Ausdrucksformen und den gleichen Attributbezug gebunden. Die übrigen Regeltypen behalten ihre bisherigen Typzweige. |
| `blf-engine`, direkte gewöhnliche Validierungsfälle | geprüft. Ohne V-1 keine weitere konkrete Abweichung im gelieferten Teil. Fehlender Wert und fehlendes `when` führen nach geltender Norm zur Abweisung, falsch zum leeren Regelbefund. Die gewöhnlichen Regelbeobachtungen nennen Stände mit und ohne zutreffende Regeln, ohne Werte. Das Ergebnis beider vorbereiteten Ruhesichten wird vereinigt. |
| Plan und reservierte Anschlüsse | geprüft. Die produktive `LoadedStand`-Übernahme der tatsächlich geprüften `validationReads`, die Fehlersemantik vorbereiteter Relationslesungen nach SPEC-461 Nr. 6, die geschützte Gleichheitsformsemantik, die einheitliche Managed-Typenquelle und der Schreib-/Auditpfad bleiben konkret zu bindende Anschlüsse vor Closure. Sie sind Gegenstand der vereinbarten Schreibübergabe. Der Implementer nimmt die ersten beiden ausdrücklich in §3 auf. |
| Erhalt früherer Nachweise | geprüft, statisch. Gemeinsame Ausdrucksoperationen und die Namensformbindung aus slice-308 tragen den neuen Reader-/Typzweig. Die tatsächliche JDK-Formprüfung des veränderten Bestands wird separat bei der noch laufenden Sensorprüfung nachgewiesen und benötigt die unabhängige Bestätigung des konkreten Formdeltas. |
| Testlauf | Laut festem vorhandenen R2-Log `/tmp/302-p1-test-r2.log` BUILD SUCCESSFUL, 3m01s. Tatsächliche JUnit-XMLs beider JDKs: Reader 3, Checker 5, Kern 4; jeweils 0 Fehler, Failures oder Skips (12/12). Teststempel im geprüften Commit. Kein eigener schwerer Lauf. |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

## Verdikt

V-1 im selben Slice beheben. Der Implementer hat die Korrektur zugesagt und führt sie nach dem festen
Sensorlauf aus. Der disjunkte Bauabschnitt ist statisch tragfähig. Die produktiven Anschlüsse, tatsächliche
Formprüfung, vollständige reguläre PG-/E2E-Abnahme und unabhängige Verifikation stehen weiter aus. Der Review
beurteilt den festen Teilcommit, nicht eine bereits geschlossene Slice-DoD.
