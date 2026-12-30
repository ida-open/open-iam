# Review-Report: slice-789 mit slice-303 — 2026-12-30

**Review-Art:** Plan

**Gegenstand:** slice-789 auf `main` bei `99eba2592` mit dem Entwurf „Arbeitsteilung mit slice-303“ in §3,
„Parallelstart mit slice-303“ in §4 und dem gemeinsamen Nachweis als Abnahmepflicht in §2.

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

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  SPEC-123 „Ausgewertete Regeln“, SPEC-388 Nr. 1 a) und d),
  SPEC-401 Nr. 3 a), REG-E2E-013, ARC-056, ARC-085 und ARC-087.
  Suchbegriffe waren `evaluations`, `PreviewResult`, `RightsCheck`, `TimedOut` und `EVALUATION_TIMEOUT`.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) im geltenden Umfang,
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- AGENTS.md §§3 bis 6, `harness/README.md`, `v7.0.0` · `regelwerk/modul-05-planning-harness.md`
  §Trigger je Lifecycle-Übergang und WIP-Limit.
- wave-004-kern, Roadmap, Pläne von slice-303, slice-636, slice-787 und slice-795,
  die Planreviews zu slice-303 und slice-789 vom 25.12. und das gemeinsame Review zu slice-303 und
  slice-787 vom 29.12.2026.
- Lokale Zweige der laufenden Slices ab gemeinsamem Vorgänger mit `main`, Änderungen der Arbeitsbäume
  einschließlich der Prüfkopien zu slice-303 und slice-636 und der verbliebenen Arbeitsbäume von
  slice-448, slice-740 und slice-788. Sichtprüfung ohne Build oder Gate-Lauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Abbruchformen in V3 lassen `TimedOut` aus. Gehen allein beim Zeitablauf nach der ersten Auswertung alle Einträge verloren, bleiben der Fehlercode `POLICY_UNAVAILABLE` und die geplanten Fälle korrekt, das Ereignis ist unvollständig. | SPEC-388 Nr. 1 a) und d), SPEC-123 c) | slice-789 §3 „mit `LimitExceeded` bzw. `MissingInput`“, `RuleGraphCalculationPreview.kt` · „PreviewResult.TimedOut“ | ja, `make test` mit V3 für Zeitablauf und Mutation nur dieses Ausgangs | Zusage ohne Zelle |

Die Lücke betrifft den Ausgangsplan. V3 steht für „Abbruch“ in der Satztabelle. Der bestehende Fall in
`GuardPreviewTest` prüft die Abweisung. `CalculatedValuePreviewContract` und `RuleGraphCalculationPreviewTest`
vergleichen die bisherige Antwort mit `PreviewResult.TimedOut`. Keiner dieser Fälle erfasst, was nach
dem Zeitablauf im Ereignis steht. Die Klasse betrifft alle Abbrüche der Vorschau, einschließlich ihrer
Übernahme in die Antwort des Wächters und in das Ereignis.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | Die Arbeitsteilung ist möglich. Der Start bleibt unabhängig von der Lieferung von slice-303. Bei Parallelstart integriert slice-303 zuerst. Dessen §4 legt die Zusammenführung dem zweiten Lauf auf. Der Wellenplan nennt die unabhängigen Starts. Die übrigen Sperren von slice-789 gelten weiter. |
| `spec/` und `docs/plan/adr/` | Die vollständige Liste für Wirkung und Abweisung entspricht SPEC-123. Bei `ASSIGN_ROLE` bleiben die Regelschritte erhalten, ohne Modell aus dem Wächter. |
| `blf/ports/` und `blf/core/` | Die geänderten Antworttypen können unabhängig von `ProcessCommandContext` entstehen. Die Modellmenge in `EvaluatedStands` ist von den Listen der Regelschritte und Vorschau getrennt zu betrachten. Gleiche Vorschauergebnisse bleiben nach V2 mehrfach erhalten. |
| `blf/testing/` und `iam/application/` | `ProcessRuleAuditTest` beobachtet Regelschritte auch bei Abweisung wegen eigenen Vorteils. `AssignmentGateTest` speist zwei Regelschritte ein und beobachtet Wirkung und Abweisung von `END_ASSIGNMENT` mit einstellbarer Wächterantwort. Damit sind die gemeinsamen Unit-Fälle erreichbar. Für V1 löst die Abweisung nach der Vorschau den gemeinsamen Fall aus. Eine frühere Validierungsabweisung erreicht die Vorschau nicht. |
| Arbeitsbäume der aktiven Läufe | Gemeinsame Konstruktoren betreffen `AssignmentGateTest`, `ObjectCommandsFixture`, `RelationCommandsFixture`, `ProcessValidationFixture`, `ProcessPseudonymWorld` und `ProcessValidationKernelWorld`, darunter auch Referenzen auf `RightsCheck::Reject`. Bei slice-787 liest `ProtectedCalculationTest` lediglich die Werte. Die übrigen laufenden Pläne und Änderungen belegen keine weitere gesperrte Datei. |
| `tools/repo/`, `harness/`, `docs/user/` und `stempel/` | Die Auditanleitung bleibt bis zur Übernahme des gemeinsamen Stands bei slice-303. Der Abgleich auf diesem Stand umfasst auch die portübergreifende Signaturdatei. Stempel unterliegen AGENTS.md §3.8. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zusage ohne Zelle

## Verdikt

**Merge-blockierend:** ja, F-1 für den Bau nach dem Gesamtplan. Die parallele Aufteilung selbst ist tragfähig.

**Übergabe:** F-1 an den Planner zur gezielten Nachschau vor dem Parallelstart. Die Freigabe des Nutzers
und der erneute Abgleich unmittelbar vor dem Start bleiben erforderlich. Kein Bau und keine Verifikation.
