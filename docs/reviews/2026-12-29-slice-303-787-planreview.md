# Review-Report: slice-303 und slice-787 — 2026-12-29

**Review-Art:** Plan

**Gegenstand:** Gemeinsamer Start von slice-303 und slice-787. Geprüft sind die Änderungen der §§2 bis 4
zwischen „Gemeinsame Datei“ und „Zusammenführung“ einschließlich der neuen Pflicht in §2. Codebasis ist
`38ddbe1bb`, ergänzt um die Entwürfe der beiden Pläne und die zugehörigen Einträge in Welle und Roadmap.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-29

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

- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz).
- SPEC-123 „Ausgewertete Regeln“, SPEC-238 Nr. 1, SPEC-340 Nr. 3 d), SPEC-401 Nr. 3 a) und Nr. 4 a), c) bis e),
  SPEC-457 Nr. 1, Nr. 5 a) und Nr. 6 h), SPEC-461 Nr. 4, SPEC-462 Nr. 3, REG-E2E-013, PSEUDO-E2E-024 (f),
  ARC-004 und ARC-061.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) im geltenden Umfang,
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) und
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) im geltenden Umfang.
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `v7.0.0` · `regelwerk/modul-05-planning-harness.md`
  §Trigger je Lifecycle-Übergang und WIP-Limit.
- Planreviews zu slice-303 und slice-787, Reviews zu slice-635, slice-641, slice-704 und slice-738,
  einschließlich der Aufteilung und Zusammenführung von slice-704.
- wave-004-kern und die Startbedingungen von slice-312, slice-616, slice-621, slice-622, slice-699 und slice-750.
  Laufende Pläne von slice-448, slice-740 und slice-788 sowie deren Änderungen ab gemeinsamem Vorgänger
  mit der Codebasis, einschließlich der Arbeitsbäume.

---

## Findings

Keine Befunde zur Aufteilung.

### Gemeinsamer Fall R3/O6

`REQUEST_ACTION`, `EVALUATE_RULE` und `evaluations` führen von SPEC-461 und SPEC-462 über SPEC-401 Nr. 3 a)
zu SPEC-123. `evaluatedAttributes` und `evaluateRecorded` verbinden SPEC-457 mit SPEC-238 Nr. 1 c) und d).
Die Zweige treffen sich bei der Bedingung, die ein Ergebnis für den jeweiligen Kandidaten liefert.
Beide Einzellieferungen sind möglich. Eine bestehende Regel `DECIDE` kann die Herkunft auf O belegen.
`REQUEST_ACTION` kann mit den bisherigen Eingaben ausgewertet werden.

Der Rückgriff auf O bei abweichenden Zweigzielen hat zwei beobachtbare Schritte.
Wenn N denselben Weg wie die Instanz nimmt und seine Vorbereitung mit `OWN_ADVANTAGE_REJECTED` endet,
hält der Wegwechsel den Zweig von O und die Auswahl fest. Der verworfene Versuch hinterlässt kein
Befehlsereignis. Ohne neue relevante Fremdänderung sperrt die Rückwechselgrenze das verlassene Ziel von N.
Erst der Befehl auf dem neuen Weg liefert das Ereignis. Seine `decisionId` stammt aus dem für diesen Befehl
gewählten Resultat. Die getrennten Verläufe in `ProcessStandwahlTest` und `ProcessWegwechselTest` zeigen,
dass beide Schritte im Unit-Aufbau erreichbar sind.

### Sichten für R3a bei unmittelbar gelesenen Beziehungen

`RestrictedRelationSource` und `REQUEST_ACTION` verbinden SPEC-457 Nr. 1 mit SPEC-340 Nr. 3 d).
Die Basiskomposition bindet die Quelle ruhender Beziehungen bereits an die Validierungen.
Für R3a bindet der Plan die Quelle an den Regelschritt. Der Vergleich von O mit einem Pfadziel
erfordert in beiden Durchläufen die Herkunft aus slice-787. Die Quelle der Gleichheitsformen
und die Quelle ruhender Beziehungen erfüllen verschiedene Aufgaben. Je Regelschritt gelten beide
Sichten zusammen als ein Resultat. Die Lesungen beider Sichten gehören zum selben Schritt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | geprüft, ohne Befund. Die Ausnahme von der Startsperre gilt allein für `ProcessStepEvaluation.kt` zwischen diesen beiden Slices. Die übrigen Sperren gelten weiter. |
| `docs/plan/adr/` und `spec/` | geprüft, ohne Befund. Der Fall unterscheidet den Treffer, das gewählte Resultat und einen Ausfall der Formenquelle. |
| `blf/ports/blf-api/` | geprüft, ohne Befund. Die drei betroffenen Typen liegen in getrennten Dateien. |
| `blf/core/blf-engine/` | geprüft, ohne Befund. In `inputs` nutzt der Regelzweig die lokale Auswertung. Die Aufteilung nach Aufgaben gilt auch für beide Pfadsichten im selben Ausdruck. |
| `blf/core/blf-process/` | geprüft, ohne Befund. Der Befehl liest die gewählten Resultate bei `prepare`. Die Herkunft für O und der Vergleich in `OpenRoutes.uncertain` und `OriginalStateRecording` lassen sich über die Standwahl anbinden. |
| `blf/core/blf-security/` | geprüft, ohne Befund. `PseudonymEqualityForms.forms` lässt sich für O nutzen. Die Weitergabe eines Abbruchs in `pseudonymOperation` und die Suchschlüssel beim Umsiegeln gehören zu slice-740. |
| `referenzanwendung/` | geprüft, ohne Befund. Die Bindung des Tresors am Hintergrundlauf und die Auswertung am Prozesskern liegen an getrennten Stellen der Basiskomposition. |
| `tools/repo/` und `harness/` | geprüft, ohne Befund. Der spätere Lauf gleicht Signaturstand, JVM-Formen für beide JDKs, Matrix und Sensoren am zusammengeführten Stand ab. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die abgegrenzte parallele Arbeit ist mit jeweils eigenem Zweig und Arbeitsbaum möglich.

**Übergabe:** Der später integrierende Lauf trägt R3/O6 samt Gegenproben und die gemeinsamen Nachweise nach §4.
Beide Slices prüfen ihre Verdrahtung zusätzlich vor dem jeweiligen Review mit `make e2e-embedded`.
Dieses Planreview umfasst weder einen Build noch die Verifikation der späteren Implementierung.
