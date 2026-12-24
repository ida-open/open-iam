# Review-Report: slice-615 — Pseudonymisierte Attribute in Regeln über Gleichheitsformen vergleichen — 2026-12-24

**Review-Art:** Plan — Slice-Plan gegen Lastenheft, Spezifikation, ADRs und den Code, auf dem er baut.

**Gegenstand:** Plan von `slice-615`, Zweig `plan-start`, Commit `5432a628e`; Code dort gleich `main` (`b81b86a32`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-615` §1 bis §6, Plan von `slice-636` (Abgrenzung von `PSEUDO-E2E-005`)
- SPEC-004, SPEC-101, SPEC-235 Nr. 1, 3, 4 und 7, SPEC-238 Nr. 1, SPEC-242, SPEC-385 Nr. 4 und 8,
  SPEC-386 Nr. 4 f), SPEC-388 Nr. 1, SPEC-460 Nr. 10
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) mit ihren Fitness Functions
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- `AGENTS.md` §3

**Nicht gefahren.** Dieses Review liest allein. Aussagen über rote oder grüne Mutationen sind am Code hergeleitet, nicht
durch einen Lauf belegt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | **P4 und P5 sind so nicht erfüllbar und werden unter ihrer Mutation nicht rot.** Gegenprobe: Ohne das Attribut hat `eq` ein fehlendes neben einem pseudonymisierten Argument. Das ist unbekannt, und bei unbekannt trifft das Verbot zu; „Anlage ohne das Attribut gelingt“ tritt nicht ein. Mutation P4: Gilt das Attribut als fehlend, ist die Bedingung aus demselben Grund unbekannt. Mutation P5: Der Klartext steht dann in `proposed`; `eq` von Text und Pseudonym ist ebenfalls unbekannt. **Fehlerszenario:** Die Entscheidung bleibt in beiden Mutationen `ACCESS_DENIED`. Ein Verbot, das bei unbekannter Bedingung nicht mehr greift, fände keine der beiden Zellen als vorgesehene Mutation. | SPEC-385 Nr. 4 und 8 c), SPEC-242 (`PSEUDO-E2E-005`), [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | Plan §3, P4 und P5; `ModelEvaluation.kt` · `matches`, `operation`; `ExpressionValues.kt` · `operationValue` | ja — `make e2e-embedded` mit der Mutation | Mutation ohne Wirkung auf das Orakel |
| F-2 | HIGH | **C1 und C2 sind mit dem vorhandenen Tabellenbestand in `make test` nicht baubar, und C1 kann aus falschem Grund grün sein.** `TabellenDatenbank` kennt weder den Zeilenvergleich `ROW(…) <= ROW(…)` aus `due` noch die Anweisung aus `completeJob`; §3 führt die Datei nicht. C2 („gerechnet“) braucht den Abschluss. Der Code `EVALUATION_ERROR` steht zudem an keiner Stelle, die die gebaute Komposition zeigt: Der Runner fängt jeden Fehler und schreibt allein Status und Versuchszahl. **Fehlerszenario:** Ohne Dekorator rechnet C1 den Wert, der Abschluss scheitert an der nicht unterstützten Anweisung, und der Auftrag steht wie im richtigen Fall auf `PENDING` mit einem Versuch. | [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Fitness Function: gebaute Komposition in `make test`) | Plan §3, C1 und C2; `TabellenDatenbank.kt`, `TabellenSql.kt`; `PostgresRecalculationStore.kt` · `due`, `completeJob`; `RecalculationRunner.kt` · `processJob`, `recordFailure` | ja — `make test` | Orakel nicht beobachtbar |
| F-3 | MEDIUM | **W2 erwartet einen Fehlercode, den der Auftrag nicht führt.** `RecalculationJob` hat kein Feld dafür, und die Quarantäne trägt nach SPEC-004 e) `RECALCULATION_ATTEMPTS_EXHAUSTED`. **Fehlerszenario:** Der Implementer ergänzt für die Zelle ein Feld oder einen Code gegen die Spezifikation. | SPEC-004 e) und h), SPEC-007 | Plan §3, W2; `RecalculationRunner.kt` · `recordFailure` | ja — `make test` | Orakel nicht beobachtbar |
| F-4 | LOW | V9 verlangt ein Log mit Objekt und Attribut; §3 nennt keine Stelle, die es schreibt. V5 („Wert ohne Form“) und V9 („beschädigte Form“) sind nicht gegeneinander abgegrenzt, haben aber verschiedene Codes. | SPEC-235 Nr. 3, SPEC-238 Nr. 1 e) | Plan §3, V5 und V9 | ja — `make test` | Zelle ohne benannten Träger |
| F-5 | LOW | Die beschädigte Form fehlt in der Vorschau. Fiele sie dort unter den bisherigen Wert wie ein Auswertungsfehler, bliebe der Schaden unbemerkt. | SPEC-235 Nr. 3, SPEC-388 Nr. 1 a) | Plan §3, W4 | ja — `make test` | Fehlerweg ohne Zelle |
| F-6 | LOW | Die Szenarien laufen nach SPEC-242 mit einer Beispieldomäne ohne IAM-Bezug; ausgenommen ist allein `PSEUDO-E2E-007`. P4 bis P7 nehmen `identity`. Der Grund im Plan trägt nicht ganz: Ein Attribut des neuen Objekts lässt sich auch mit sich selbst vergleichen. | SPEC-242 | Plan §3, Absatz nach P7 | nein — Lesart am Plan | Umgebung des Szenarios |
| F-7 | LOW | Der neue Parameter soll neben der ausgelieferten Policy still ohne Wirkung bleiben. Bei `grants` ist das Bestand; eine eigene Policy, die niemand fragt, ist ein unbemerkter Ausfall der gewollten Prüfung. | SPEC-101 | Plan §3, Zeile `Basiskomposition.kt` | ja — `make test` | Bindung ohne Wirkung und ohne Meldung |
| F-8 | INFO | Die Satztabelle hat keine Zeile zu den Sätzen des Lastenhefts selbst und keine zum Verhalten bei zwei `D1`-Werten ohne gebundene Quelle. Beides ist gedeckt oder durch den Start ausgeschlossen, aber nicht genannt. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) „Boundary (Regeln)“ und „Negative (Wert für die Policy)“, [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | Plan §3, Satztabelle | nein — Lesart am Plan | Satztabelle ohne Zeile |

## Wortlaut für den Plan

**F-1, P4.** Erwartung: „`ACCESS_DENIED`, kein Objekt, keine Form. Gegenprobe: Dasselbe Verbot nennt auch
`object.read`; ein gespeichertes Objekt mit demselben anderen Wert ist lesbar“. Mutation: „`ModelEvaluation.matches`:
Eine unbekannte Bedingung eines Verbots gilt als nicht erfüllt“. **P5:** „wie P4, kein Tresoreintrag“, Mutation „wie
P4“. Die Mutation an `protectedAttributes` bleibt bei P2; dort ändert sie die aufgezeichnete Anfrage. Das gespeicherte
Objekt der Gegenprobe entsteht am Objektspeicher oder vor der Aktivierung des Modells.

**F-2, C1.** „Gebaute Komposition, ohne und mit `blf-policy`: Schlüssel vernichtet, Formen gespeichert, Regel mit `eq`
über einen Pfad. Erwartung: Auftrag `PENDING`, `attempts` 1, Objekt unverändert. Gegenprobe im selben Aufbau mit
lesbarem Schlüssel: `COMPLETED`, Wert geschrieben. Den Code belegt V3.“ **C2:** „Auftrag `COMPLETED`, Wert wahr bei
gleicher Form“. Neue Zeile in der Dateitabelle: „`TabellenDatenbank.kt`, `TabellenSql.kt` | update | Anweisungen für
Übernahme und Abschluss eines Auftrags und für das Lesen der Beziehungen, soweit C1 und C2 sie brauchen“. Die Gegenprobe
ist Pflicht: Ohne sie unterscheidet C1 den Auswertungsfehler nicht von einer fehlenden Anweisung.

**F-3, W2.** Erwartung: „jeder Durchlauf zählt einen Versuch; bei der Höchstzahl `QUARANTINED`, nichts geschrieben;
nach Behebung und Wiederaufnahme gerechnet. Den Code `PSEUDONYMIZATION_UNAVAILABLE` belegt V8 am Vergleich.“

**F-4.** V5: „Wert ohne Form (im Objektzustand kein `PseudonymizedValue`)“. V9: „beschädigte Form (`PseudonymizedValue`,
dessen Text keiner Form nach SPEC-235 Nr. 3 entspricht)“. Zeile der neuen Klasse: „Sie schreibt bei beschädigter Form
das Log mit Typ, Objekt und Attribut über `System.Logger`“.

**F-5, W4.** Ergänzen: „beschädigte Form: kein bisheriger Wert; die Prüfung auf eigene Vorteile endet mit
`POLICY_UNAVAILABLE`“, Mutation „beschädigte Form gilt als Auswertungsfehler“.

**F-6.** „P1 bis P3, Y1 und Y2 benutzen einen eigenen Typ ohne IAM-Bezug. **Grenze:** P4 bis P7 benutzen `identity`,
weil der Vergleich mit der handelnden Identität dasselbe Attribut auf beiden Seiten verlangt.“ Alternativ ohne
`identity`: Verbot mit `ne(x, x)`, Erlaubnis mit `eq(x, x)` am Attribut des neuen Objekts.

**F-7.** „Eine eigene Policy zusammen mit der ausgelieferten weist die Komposition vor der Datenhaltung ab“, mit einem
Fall in `make test`.

**F-8.** Drei Zeilen der Satztabelle:

| Satz | Ausgang |
|---|---|
| [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) „Boundary (Regeln)“ | U1 bis U4; Veröffentlichung mit `slice-636` |
| ebenda „Negative (Wert für die Policy)“ | P1 bis P7 |
| [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung): Änderung am Pfadende stößt die Neuberechnung an | U1 (Graph nennt Pfad und Attribut); Auslösung unverändert, bestehende Fälle |

## Entscheidungen zu den zwei Fragen

**1. Parameter für eine eigene Policy: in Ordnung.** SPEC-388 Nr. 1 und SPEC-101 sehen eine eigene Umsetzung des
Policy-Ports und ihre Bindung durch die Komposition vor. `PSEUDO-E2E-005` verlangt sie ausdrücklich, und SPEC-242 lässt
die Szenarien in der Basiskomposition laufen. Eine Objektkomponente, die der Test selbst baut, belegte das nicht. Die
Voreinstellung `GrantPolicy(grants)` lässt jeden bestehenden Aufruf unverändert. Die Rückfallzeile in §6 entfällt.

**2. Vorschau nicht abtrennen.** Etwa acht Dateien liegen im Hauptcode, und die Vorschau ist eine davon. Die Sperre der
Pfade darf erst fallen, wenn Neuberechnung und Vorschau gleich vergleichen; ein eigener Slice davor hätte bis dahin
keinen Nutzer. Die benannte Rückführung in §4 genügt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Eingrenzung von `PSEUDO-E2E-005` | geprüft, ohne Lücke: Pakete, Auswertung, Abweisung und Vergleich ohne gemeinsamen Schlüssel stehen in `slice-636`; Typdeklaration und Policy hier. Beide Pläne nennen einander |
| Verdrahtung von `PolicyQuellen.evaluation` | geprüft, ohne Befund: im Dekorator gebunden, auch ohne `blf-policy`; `RecalculationRunner` ist der richtige Empfänger. Die Vorschau behält `preview` |
| Y1, Y2 | geprüft, ohne Befund: Beide Prüfungen stehen in `AttributeReader.checkSupplements`, die Mutationen treffen sie |
| P1 bis P3 | geprüft, ohne Befund: Abzug in `ObjectComponent.create` und `ObjectCommandLedger.replay`, beide Mutationen ändern die Anfrage |
| P6, P7 | geprüft, ohne Befund: Bei erfüllter unbekannter Erlaubnis endet die Anlage nicht mehr mit `ACCESS_DENIED` |
| V1, V3 im E2E-Target | geprüft, ohne Befund: Keine Integrationseinheit kennt die Engine |
| V9, `null` aus der Quelle | geprüft, ohne Befund: `CONFLICT` löst die Wiederholung des Auftrags aus |
| W3, W4 gegen SPEC-388 Nr. 1 b) und d) | geprüft; außer F-5 ohne Befund |
| Satztabelle gegen SPEC-238 Nr. 1 a) bis f) | geprüft, ohne Befund: Jeder Satz hat eine Zelle oder einen Slice |
| Reihenfolge mit `slice-735`, `slice-296`, `slice-704`, `slice-635` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Mutation ohne Wirkung auf das Orakel · Orakel nicht beobachtbar · Zelle ohne benannten
Träger · Fehlerweg ohne Zelle · Umgebung des Szenarios · Bindung ohne Wirkung und ohne Meldung · Satztabelle ohne Zeile

## Verdikt

**Einplanung blockiert:** ja, durch F-1, F-2 und F-3. Alle drei sind Korrekturen am Wortlaut des Plans; Schnitt, Ziel
und Reihenfolge bleiben. F-4 bis F-8 blockieren nicht. Danach genügt eine Nachschau auf P4, P5, C1, C2 und W2.

**Übergabe:** Die Findings gehen an den Planner. Der Report ersetzt keine Verifikation.

## Nachschau — 2026-12-24

**Gegenstand:** Plan von `slice-615` auf `7e8b97885`, Diff `5432a628e..7e8b97885`. Gelesen, nicht gefahren; Aussagen zu
Mutationen sind am Code hergeleitet.

| Punkt | Ergebnis |
|---|---|
| F-1 (P4, P5) | Orakel und Mutation behoben: Gilt eine unbekannte Bedingung eines Verbots als nicht erfüllt, gelingt die Anlage. Die Fassung mit `identity` ersetzt der Wortlaut unter F-6 |
| F-2 (C1, C2) | behoben. Die Übernahme zählt den Versuch, der Fehler lässt ihn stehen: `PENDING` mit `attempts` 1. Ohne Dekorator endet der Auftrag mit `COMPLETED`; die Gegenprobe schließt eine fehlende Anweisung als Ursache aus |
| F-3 (W2) | behoben |
| F-4, F-5, F-7, F-8 | eingearbeitet |
| C3 | ohne Befund: Beide Angaben zusammen sind ein Aufruffehler, kein fehlender Port; `IllegalArgumentException` widerspricht SPEC-101 nicht. Die Prüfung gehört in den `init`-Block vor die übrigen Startprüfungen |
| F-6 (P4 bis P7) | zu ändern, siehe unten |

**F-6 entschieden: P4 bis P7 laufen ohne `identity`.** SPEC-242 nimmt allein `PSEUDO-E2E-007` aus, und das Szenario
verlangt nur eine Regel, die den Wert mit `eq` vergleicht. Das leistet der Vergleich des Attributs mit sich selbst:

- Die Modellprüfung lässt `eq` zweier gleicher Attribute zu, auch unter `not`.
- Bei der Anlage ist der Wert unbekannt, damit auch `eq(x, x)` und `not(eq(x, x))`. Das Verbot trifft zu, die Erlaubnis
  nicht; beide Male `ACCESS_DENIED`.
- Ein tatsächlicher Vergleich ergäbe das Gegenteil: `eq(x, x)` wahr, das Verbot also ohne Wirkung und die Erlaubnis
  erfüllt. Am gespeicherten Objekt ist genau das so; darauf beruht die Gegenprobe.
- Beide Mutationen an `ModelEvaluation.matches` lassen die Anlage zu und werden rot.
- Die handelnde Person braucht keine verknüpfte Identität; ohne sie wertet das Modell Regeln ohne `subject.*`, `path`
  und `permission` aus.

`identity` und `role` bleiben registriert, weil die Basiskomposition sie mit der ausgelieferten Policy verlangt. Kein
Objekt, keine Regel und kein Orakel der Fälle benutzt sie.

**Wortlaut:**

| Zelle | Teilfall | Erwartung | Rote Mutation |
|---|---|---|---|
| P4 | ausgelieferte Policy, eigener Typ mit `DETERMINISTIC`-Attribut `x`, handelnde Person ohne verknüpfte Identität; eine Erlaubnis ohne Bedingung und ein Verbot mit `not(eq(x, x))`, beide für `object.create` und `object.read`; Anlage mit Wert für `x` | `ACCESS_DENIED`, kein Objekt, keine Form. Gegenprobe unter demselben Modell: Ein gespeichertes Objekt mit Wert für `x` ist lesbar | `ModelEvaluation.matches`: Eine unbekannte Bedingung eines Verbots gilt als nicht erfüllt |
| P5 | wie P4 mit `TOKENIZED` | wie P4, kein Tresoreintrag | wie P4 |
| P6 | wie P4, statt beider Regeln allein eine Erlaubnis mit `eq(x, x)` für `object.create` und `object.read` | `ACCESS_DENIED`, kein Objekt, keine Form. Gegenprobe unter demselben Modell: Ein gespeichertes Objekt mit Wert für `x` ist lesbar | `ModelEvaluation.matches`: Eine unbekannte Bedingung einer Erlaubnis gilt als erfüllt |
| P7 | wie P6 mit `TOKENIZED` | wie P6, kein Tresoreintrag | wie P6 |

Der Absatz nach der Tabelle lautet: „Ein tatsächlicher Vergleich ergäbe in P4 bis P7 das Gegenteil, weil `x` sich selbst
gleich ist. Das gespeicherte Objekt der Gegenprobe entsteht mit seinen Gleichheitsformen am Objektspeicher. Alle Zellen
benutzen einen eigenen Typ ohne IAM-Bezug; `identity` und `role` sind allein registriert, weil die Basiskomposition sie
mit der ausgelieferten Policy verlangt. Y1 und Y2 enden vor jeder Verbindung zur Datenhaltung; sie laufen im E2E-Target,
weil das Szenario dort steht.“ Die Grenze zu `identity` entfällt. „Oder vor der Aktivierung des Modells“ entfällt
ebenfalls: Ohne aktives Modell erlaubt die ausgelieferte Policy die Anlage nicht. In der Dateitabelle entfällt für P4
bis P7 die verknüpfte Identität als Vorbild; `PseudonymAdvantageDurchstichTest.kt` bleibt Vorbild für das Modell.

**Verdikt der Nachschau:** nicht blockierend, sobald der Wortlaut zu P4 bis P7 übernommen ist. Eine weitere Nachschau
braucht es dafür nicht.
