# Nachschau zu slice-820 und dem Lesestand am 31.12.2026

**Review-Art:** Design (Teil A) und Plan (Teile B und C)

**Gegenstand:** Stand `a2994d193`, Änderungen seit `e84e90a29`: `spec/specification.md` in `2dc0a0fc8` und
`7a7e1b08f`, die Pläne slice-820, slice-510, slice-512 und slice-513 in `37691ffac` und `a2994d193`.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** Claude Opus 5.6 · **Datum:** 2026-12-31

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

- [ADR-0243](../plan/adr/0243-attributfragen-an-jede-policy.md),
  [ADR-0244](../plan/adr/0244-leserecht-vor-dem-aendern.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- SPEC-057, SPEC-203, SPEC-238, SPEC-300, SPEC-301, SPEC-382, SPEC-383, SPEC-385, SPEC-386, SPEC-440, SPEC-441,
  SPEC-456, je in den betroffenen Teilen.
- Vorgänger: `2026-12-31-slice-820-plan-review.md`.

## Stand der Befunde der Vorrunde

| Befund | Stand |
|---|---|
| A-1 | behoben: SPEC-203 Nr. 1 verlangt die Dauer der Attributfragen gesondert, `PERF-GATE-03` weist eine fehlende Angabe ab. |
| B-1 | behoben: SPEC-382 Nr. 10 legt Lesestand und Sperren für jede Umsetzung fest; Auswahl und Laufzeit sind einbezogen; Z1 bis Z9 und SEC-132 prüfen es. |
| B-2 | behoben: Keines der drei Kriterien trifft auf `main` zu; siehe Negativbefunde und N-6. |
| B-3 | behoben mit V10; es folgt aus SPEC-382 Nr. 1 h). |
| B-4 | behoben: Satztabelle nennt die Ausnahme, slice-510 F-4 prüft `explicit`. |
| B-5 | behoben: slice-513 nennt Angaben, Gate und `skalierungsmessung.md`. |
| B-6 | behoben mit V11 und V12, je mit roter Mutation. |
| B-7 | entschieden durch die Koordination; keine Prüfung. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Nr. 10 b) sagt, auf jede andere Änderung als eine Erhöhung des Rechtezählers warte der Aufruf nicht und sie nicht auf ihn. Für Übergänge des Mandanten stimmt das nicht: Sie nehmen den Rechtezähler nur geteilt und den Mandantensatz ausschließlich, der Leser hält ihn geteilt. Beide warten aufeinander. Ebenso sperrt die Nacharbeit der Neuberechnung den Satz ausschließlich. Die Wirkung ist richtig (nach einer Sperre folgt `CONFLICT`, die Wiederholung ergibt `TENANT_SUSPENDED`), der Satz ist es nicht. | SPEC-301 Nr. 2, SPEC-300 Nr. 3 e) | `spec/specification.md` SPEC-382 Nr. 10 b); `RecalculationCatchup.kt` (`runTenant`) | ja | Allaussage mit Ausnahme |
| N-2 | LOW | „Er kann deshalb in keinem Kreis stehen“ gilt nicht für einen lesenden Aufruf aus einer offenen Transaktion desselben Fadens. Die Spezifikation verbietet ihn, doch der Code erkennt ihn je Instanz von `PostgresUnitOfWork`. Heute teilt `get` bei eigener Policy die Instanz mit dem Schreibweg und bricht sofort ab; mit `rightsSnapshot` ist es eine andere. Szenario: Ein Modul erhöht in `work` den Rechtezähler und ruft `get`. Der Aufruf wartet auf einer zweiten Verbindung auf die eigene Transaktion; PostgreSQL sieht keinen Kreis, eine Sperrzeitgrenze ist nicht gesetzt. Beim Mandantenmodell besteht das schon. Ein Aufrufer im Produktcode ist nicht gefunden. | SPEC-441 Nr. 2 b) und h) | Plan §3 Fachliche Bindungen; `PostgresUnitOfWork.kt` (`active`), `Basiskomposition.kt` (`rightsReads`) | ja | Allaussage mit Ausnahme |
| N-3 | LOW | Der Risikoeintrag nennt nur, dass eine Erhöhung auf laufende Leser wartet. Weil eine wartende Erhöhung Vorrang vor späteren geteilten Sperren hat, warten in dieser Zeit auch alle später beginnenden lesenden und ändernden Aufrufe des Mandanten. Die Dauer bestimmt der längste laufende Leser. Bei Gleichheitsauswahl und Laufzeit gilt das mit eigener Policy schon auf `main`; neu sind `get`, `list`, `getRelation` und `listRelations`. | SPEC-386 Nr. 6 | Plan §6 | ja | Folge unvollständig genannt |
| N-4 | LOW | SEC-132 (c) und Z9 sind mit dem Mandantenmodell nur in einer Lage herstellbar. Hält die Wiederholung den Rechtezähler schon, kann die Änderung des rechterelevanten S nicht vor ihrer ersten Frage bestätigt werden; ein Fall, der an der ersten Frage anhält, läuft in die Frist. Der Text nennt nicht, dass die Änderung vor der Sperre bestätigt sein muss. | SPEC-386 Nr. 6 | `spec/specification.md` SEC-132 (c); Plan §3 Z9 | ja | Zelle je Umsetzung nicht trennscharf |
| N-5 | LOW | Zwei Mutationen treffen nicht für jede Umsetzung. Z8: Ohne `forUpdate` wartet die zweite Transaktion beim Modell weiter, am Rechtezähler; rot wird nur die eigene Policy. Z5: Entfällt allein `counters.lock` im Kern, hält `rightsSnapshot` die Sperre weiter; rot wird nur, wenn sie dort entfällt. Außerdem nennt keine Zelle, woran der Fall das Warten erkennt; eine abgelaufene Frist allein belegt es nicht, wenn die zweite Transaktion noch nicht begonnen hat. | `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen | Plan §3 Z5, Z8 | ja | Zelle je Umsetzung nicht trennscharf |
| N-6 | INFO | Die Steigung „Anweisungen je Frage“ schließt bei `update` Anweisungen je Attribut ein, die keine Frage auslöst. Weil der Zweig je Attribut zwei Fragen stellt und `main` eine, verteilt sich dieser Anteil auf mehr Fragen und kann eine kleine Verteuerung der einzelnen Frage verdecken. Für `get` trifft das nicht zu, und eine deutliche Verteuerung fällt auf. | Plan §3 Messung | Plan §3 Messung, zweites Kriterium | ja | Messgröße gemischt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lastenheft und ADRs | Kein Widerspruch. [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) verlangt den Lesestand je Seite, Nr. 10 ebenso. [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) legt keine Isolationsstufe fest. [ADR-0243](../plan/adr/0243-attributfragen-an-jede-policy.md) und [ADR-0244](../plan/adr/0244-leserecht-vor-dem-aendern.md) sagen zum Lesestand nichts. |
| Folge-ADR | Nicht nötig: Keine angenommene Entscheidung ändert sich. Sperrfolge und Lesestand sind Festlegungen der Spezifikation, und der Leseweg besteht für das Mandantenmodell schon. Nr. 10 war bei der Annahme der ADRs nicht Teil der Texte und braucht eine eigene Annahme. |
| Verweisende Sätze | SPEC-238, SPEC-300, SPEC-385, SPEC-386, SPEC-440 und SPEC-456 stimmen mit Nr. 10 überein, außer N-1. |
| Sperrfolge | Der Leser nimmt Rechtezähler und Mandantensatz in der Reihenfolge der ändernden Transaktionen. Zwischen getrennten Aufrufen entsteht kein neuer Kreis; für verschachtelte siehe N-2. |
| Beginn des Lesestands | `rightsSnapshot` nimmt die Sperre als Sitzungssperre vor Beginn der Transaktion. Das Lesebild entsteht mit der ersten Abfrage danach und enthält jede vorher bestätigte Erhöhung. |
| Serialisierungsfehler | Ohne `forUpdate` in `get` bleibt als Quelle allein die Zeilensperre am Mandantensatz. `40001` wird `CONFLICT` und bis zur Höchstzahl wiederholt, je mit neuem Lesebild. |
| Offene Transaktion | Die Vorprüfung ändernder Aufrufe endet vor der ändernden Transaktion. Ein Prozess oder ein Port, der in seiner Transaktion einen lesenden Port ruft, ist nicht gefunden. |
| Haltekriterium | `get` stellt auf `main` höchstens 1 + n, `update` höchstens 1 + m Fragen. Bei der eigenen Policy, die nichts liest, kostet eine Frage keine Anweisung, weil das Bilden der Sicht keine sendet und allein eine lesende Umsetzung das Budget öffnet. Mehr Fragen, teurere Fragen und ein verfehlter Zielwert fallen je unter ein Kriterium. |
| Z1 bis Z4, Z6, Z7 | Rot aus eigenem Grund. Die Lesesicht hält nichts zwischen, die letzte Frage liest unter `READ COMMITTED` den neuen Stand. Anhalten an der Policy ist deterministisch. |
| Decken-Regel und Prüfform | Die neuen Texte nennen weder ADR noch Slice. SEC-132 ist die Prüfform und steht in der Nachweistabelle. |

**Klasse der Vorrunde.** B-1 war eine unvollständige Behauptung über Sperren. N-1 und N-2 sind wieder Allaussagen
über Sperren mit einer Ausnahme. Verlangt ist deshalb, jede Aussage „wartet nicht“ und „in keinem Kreis“ in Nr. 10,
SPEC-386 Nr. 6 und Plan §3 gegen alle Halter von Rechtezähler und Mandantensatz abzugleichen.

**Abgleich.** Suchausdrücke: `rightsSnapshot`, `rightsReads`, `policyReads`, `modelAttributeChecks`, `LockMode`,
`counters.lock`, `forUpdate`, `FOR UPDATE`, `FOR SHARE`, `withinPolicyBudget`, `lock_timeout`, `pg_locks`,
`verschachtel`, `Lesestand`, `REPEATABLE`. Gelesen: `PostgresUnitOfWork`, `PostgresCounterStore`,
`PostgresPolicyBudget`, `PostgresPolicyDataSource`, `PostgresTenantRegistry`, `ObjectTransactions`,
`AttributeSelection`, `RuleRuntime`, `DefaultAuthorizationStep`, `ModuleWriteSession`; in Teilen `ObjectComponent`,
`ObjectListings`, `DependencyAnalysis`, `RuleStands`, `RecalculationCatchup` und `Basiskomposition`.

**Prüfgrenze.** Kein Test- und kein Messlauf. Aussagen zu Sperren, Lesebild und Mutationen folgen aus dem Lesen des
Codes.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 5 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Allaussage mit Ausnahme (2), Folge unvollständig genannt, Zelle je Umsetzung nicht
trennscharf (2), Messgröße gemischt.

## Verdikt

**Blockierend:** nein, in allen drei Teilen. Teil A (Lesestand) trägt; N-1 und N-4 gehen an den Verfasser der
Spezifikation. Teil B (Haltekriterium) und Teil C (Zellen) tragen; N-2, N-3, N-5 und N-6 gehen an den Planner.

**Übergabe:** Spezifikationstext zu SPEC-382 Nr. 10 und SEC-132 an den Auftraggeber zur Annahme. Keine weitere
Nachschau.
