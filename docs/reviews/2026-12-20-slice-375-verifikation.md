# Verifikation von slice-375 am 2026-12-20

**Rolle** Verifier (GPT-6, unabhängiger Kontext). **Gegenstand** `ce7afe3fd..40a51b0de`, lokale Kopie von
`40a51b0de`. Prüfgrundlagen sind die DoD und Matrizen von slice-375,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-382 Nr. 1 c), h) und Nr. 8, SPEC-385 Nr.
4, SPEC-460 Nr. 7 und 10, SPEC-440 Nr. 2 c) und 4 e), [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Das Review vom 19. Dezember
und seine gezielte Nachschau vom 20. Dezember liegen vor.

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

## Lieferpunkte und Entscheidungen

| DoD | Beleg auf dem Prüfstand |
|---|---|
| Fehlende Argumente | `ModelConditionNestingTest` zählt alle 224 tatsächlich verglichenen Zellen. Die drei Hüllen der neu erfassten Fälle prüfen das Ergebnis von `isNull` und beide Argumentpositionen für `coalesce`. `ModelInputDecisionTest` und `ChangeEvaluationGuardTest` halten die Folgen für Entscheidung und Rechteänderung. §3 belegt E80 je Operator sowie LOG-ORDER und die Rangfolge fehlender und unbestimmter Argumente mit den rot gewordenen Fällen. |
| DECIMAL | `ModelInputDecisionTest` prüft den gelesenen Wert einschließlich exakten Vergleichs. `DecimalListEvaluationTest` und `NumericExpressionsTest` prüfen das Durchreichen in der Engine und den Fehler erst an einer Berechnung. §3 ordnet Q6, KNOTEN-STELLEN und die beiden EXTREMUM-Mutationen den Fällen zu. |
| Unvollständige Anfragen | `POL-CT-24` und `POL-CT-25` stehen im PASS-Bericht des Testkits. Das Verbraucher-Beispiel registriert beide. `TenantModelPolicyTest` prüft die Anfragen am Modell. `ModelInputDecisionTest` verweigert für dieselbe Kennung unter dem falschen Typ jeweils Identität und Relationsziel und belegt den positiven Ausgang unter dem richtigen Typ. `ModellRelationEntfernenTest` prüft beide indirekten Erzeuger beim Entfernen einer unbekannten Relation. Die Nachschau bestätigt F-1 bis F-4. |
| Öffentlicher Vertrag | `docs/developer/bauen-und-testen.md` beschreibt Typ, Mandant und Existenz der Identität und des Relationsziels sowie das Ergebnis beider Vertragsfälle. |

Die Rot-Belege stammen aus den benannten Arbeitsbäumen und Laufaufzeichnungen in §3 des Slice-Plans. Ein eigener
erneuter Mutationslauf war für diese Verifikation entbehrlich. Der Gate-Nachweis des Implementers nennt `40a51b0de`
als HEAD. E2E, Register, §7 und Risikenausgänge gehören zur Closure. Der ausstehende Träger der vollständigen
Testkit-Fixture gegen `blf-policy` bleibt dort nach [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) mit
Kennung zu verankern.

## Abgleich von Plan und Diff

- **V-1.** §1 schließt eine Änderung der Spezifikation aus, §3 listet `spec/specification.md` als `read`, §8 nennt
  sie nur gelesen. Der Kopf nennt den Architect-Commit `237921f63` und der Diff enthält dessen Änderung von
  SPEC-382. Außerdem deklariert §3 beim Ausgangsstand weiterhin, `Evaluator` und `NumericExpressions` blieben
  unberührt. Der Plan muss die tatsächlich gelieferte Ausnahme und die geänderten Module konsistent benennen.
- **V-2.** Die neuen Fälle ändern den Prüfumfang von `make test` und den Vertragsbericht. Im Diff gegen `ce7afe3fd`
  fehlen die entsprechenden Anpassungen des Sensor-Index und der Sensor-Beschreibung. `AGENTS.md` §4 verlangt diese
  Kopplung.
- **V-3.** Die nach dem letzten Merge in der DoD verlangte Matrix fehlt auf `40a51b0de`. Der eigene Lauf `make
  stempel-check spec-abdeckung` endete mit Exit 0 und meldete 2.777 Fälle mit Kennung und null Formbefunde. Gegen
  die eingecheckte Matrix ändert sich unter anderem SPEC-126 von einem auf drei und SPEC-460 von 135 auf 136
  Unit-Fälle. `make spec-abdeckung` ist nach dem Integrationslauf zu wiederholen, damit auch dessen Status sichtbar
  ist.
- **V-4.** `make stempel-check` meldete einzeln ungültige Integrationseinheiten für `blf-archive-postgresql`,
  `blf-persistence-postgresql` und `open-iam-connector-keycloak` (je JDK 21). Der Eingangshash der Archiveinheit
  wurde auch im ursprünglichen Worktree bestätigt. Die Selbstprobe bestand. Für den Verifier zählt jede Meldung
  einer ungültigen Einheit nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).
  Erforderlich sind die Läufe der Einheiten und die erneute Bestätigung ihrer Stempel.

## Verdikt

Die drei fachlichen Lieferpunkte sind auf dem Prüfstand bestätigt. Die DoD insgesamt bleibt für die dokumentierten
Punkte V-1 bis V-4 offen. An die Closure gehen außerdem der E2E-Auslöser, der benannte Träger für die offene
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md)-Fitness-Function und der Ausgang der Risiken. Der Bericht
bestätigt keine Freigabe des Spec-Entwurfs durch den Operator.
